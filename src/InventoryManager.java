import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventoryManager {
    private final List<Batch> stock = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();

    // --- BATCH METHODS ---
    public void addBatch(String name, String batchNum, int qty, LocalDate expiry) {
        stock.add(new Batch(name, batchNum, qty, expiry));
    }

    public void removeBatch(String batchNumber) {
        stock.removeIf(batch -> batch.getBatchNumber().equalsIgnoreCase(batchNumber));
    }

    public List<Batch> getStock() { return stock; }

    public int getLowStockCount() {
        int count = 0;
        for (Batch batch : stock) {
            if (!batch.isExpired() && batch.getQuantity() < 10) count++;
        }
        return count;
    }

    public boolean updateBatch(String batchNumber, String newName, int newQty, LocalDate newExpiry) {
        for (int i = 0; i < stock.size(); i++) {
            if (stock.get(i).getBatchNumber().equalsIgnoreCase(batchNumber)) {
                stock.set(i, new Batch(newName, batchNumber, newQty, newExpiry));
                return true;
            }
        }
        return false;
    }

    // --- TRANSACTION METHODS ---
    public List<Transaction> getTransactions() { return transactions; }

    // --- SAVE & LOAD (everything pinned to ~/MediStockData) ---
    public void loadAllData() {
        migrateLegacyData();
        loadFromFile("stock.csv");
        loadTransactions("transactions.csv");
    }

    public void saveAllData() {
        saveToFile("stock.csv");
        saveTransactions("transactions.csv");
    }

    private String dataPath(String filename) {
        Path dir = Paths.get(System.getProperty("user.home"), "MediStockData");
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
        return dir.resolve(filename).toString();
    }

    // One-time migration: older builds saved CSVs to the working directory.
    // Copies them into ~/MediStockData only if no file exists there yet.
    private void migrateLegacyData() {
        for (String name : new String[]{"stock.csv", "transactions.csv"}) {
            Path legacy = Paths.get(name);
            Path target = Paths.get(dataPath(name));
            try {
                if (Files.exists(legacy) && !Files.exists(target)) {
                    Files.copy(legacy, target);
                    System.out.println("Migrated legacy " + name + " to " + target);
                }
            } catch (IOException e) {
                System.out.println("Could not migrate " + name + ": " + e.getMessage());
            }
        }
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(dataPath(filename)))) {
            writer.println("medicineName,batchNumber,quantity,expiryDate");
            for (Batch batch : stock) {
                writer.println(CsvUtil.escape(batch.getMedicineName()) + ","
                        + CsvUtil.escape(batch.getBatchNumber()) + ","
                        + batch.getQuantity() + "," + batch.getExpiryDate());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadFromFile(String filename) {
        stock.clear();
        File file = new File(dataPath(filename));
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = CsvUtil.split(line);
                if (parts.length == 4) {
                    stock.add(new Batch(parts[0], parts[1],
                            Integer.parseInt(parts[2].trim()), LocalDate.parse(parts[3].trim())));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void saveTransactions(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(dataPath(filename)))) {
            writer.println("TransactionID,MedicineName,BatchNumber,Quantity,Timestamp");
            for (Transaction t : transactions) {
                writer.println(t.getId() + "," + CsvUtil.escape(t.getMedicineName()) + ","
                        + CsvUtil.escape(t.getBatchNumber()) + "," + t.getQuantity() + "," + t.getTimestamp());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadTransactions(String filename) {
        transactions.clear();
        File file = new File(dataPath(filename));
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = CsvUtil.split(line);
                if (parts.length == 5) {
                    transactions.add(new Transaction(parts[0], parts[1], parts[2],
                            Integer.parseInt(parts[3].trim()), LocalDateTime.parse(parts[4].trim())));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Export stays as-is: writes to the absolute path chosen in the Save dialog.
    public void exportTransactions(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("TransactionID,MedicineName,BatchNumber,Quantity,Timestamp");
            for (Transaction t : transactions) {
                writer.println(t.getId() + "," + CsvUtil.escape(t.getMedicineName()) + ","
                        + CsvUtil.escape(t.getBatchNumber()) + "," + t.getQuantity() + "," + t.getTimestamp());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    // --- DISPENSING (FEFO) ---
    public String dispenseMedicineGUI(String medicineName, int quantityRequested) {
        if (quantityRequested <= 0) return "Error: Quantity must be greater than zero.";

        List<Batch> matchingBatches = new ArrayList<>();
        for (Batch batch : stock) {
            if (batch.getMedicineName().equalsIgnoreCase(medicineName)) matchingBatches.add(batch);
        }
        if (matchingBatches.isEmpty()) return "Error: Medicine '" + medicineName + "' not found.";

        matchingBatches.sort((b1, b2) -> b1.getExpiryDate().compareTo(b2.getExpiryDate()));
        int remaining = quantityRequested;
        int totalDispensed = 0;

        for (Batch batch : matchingBatches) {
            if (remaining <= 0) break;
            if (batch.isExpired() || batch.getQuantity() <= 0) continue;

            int take = Math.min(batch.getQuantity(), remaining);
            batch.reduceQuantity(take);
            remaining -= take;
            totalDispensed += take;
            // One audit record per batch ACTUALLY consumed, with the real quantity.
            transactions.add(new Transaction(batch.getMedicineName(), batch.getBatchNumber(), take));
        }

        if (totalDispensed == 0)
            return "Error: No usable stock for '" + medicineName + "' (all batches expired or empty).";
        if (remaining > 0)
            return "Warning: Only dispensed " + totalDispensed + " out of " + quantityRequested + ".";
        return "Successfully dispensed " + totalDispensed + " units of " + medicineName + ".";
    }

    public String previewDispense(String medicineName, int quantityRequested) {
        if (quantityRequested <= 0) return "Error: Quantity must be greater than zero.";
        List<Batch> matching = new ArrayList<>();
        for (Batch b : stock) {
            if (b.getMedicineName().equalsIgnoreCase(medicineName) && !b.isExpired() && b.getQuantity() > 0)
                matching.add(b);
        }
        if (matching.isEmpty())
            return "No usable stock for '" + medicineName + "' (not found, all expired, or zero quantity).";

        matching.sort((a, b) -> a.getExpiryDate().compareTo(b.getExpiryDate()));
        StringBuilder sb = new StringBuilder("FEFO preview for " + quantityRequested + " unit(s) of " + medicineName + ":\n\n");
        int remaining = quantityRequested;
        for (Batch b : matching) {
            if (remaining <= 0) break;
            int take = Math.min(b.getQuantity(), remaining);
            sb.append("  Batch ").append(b.getBatchNumber())
                    .append("   expires ").append(b.getExpiryDate())
                    .append("   ->   ").append(take).append(" unit(s)\n");
            remaining -= take;
        }
        if (remaining > 0) sb.append("\nShortfall: ").append(remaining).append(" unit(s) unavailable.");
        else sb.append("\nFull quantity available. Click Dispense to confirm.");
        return sb.toString();
    }

    public Map<String, Integer> getMonthlyDispensed() {
        Map<String, Integer> map = new LinkedHashMap<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            map.put(now.minusMonths(i).toString(), 0);
        }
        for (Transaction t : transactions) {
            String key = YearMonth.from(t.getTimestamp()).toString();
            if (map.containsKey(key)) map.put(key, map.get(key) + t.getQuantity());
        }
        return map;
    }
}