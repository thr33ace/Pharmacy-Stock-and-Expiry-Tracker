import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private List<Batch> stock;
    private List<Transaction> transactions;

    public InventoryManager() {
        this.stock = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    // --- BATCH METHODS ---
    public void addBatch(String name, String batchNum, int qty, LocalDate expiry) {
        stock.add(new Batch(name, batchNum, qty, expiry));
    }

    public void removeBatch(String batchNumber) {
        stock.removeIf(batch -> batch.getBatchNumber().equals(batchNumber));
    }

    public List<Batch> getStock() {
        return stock;
    }

    public int getLowStockCount() {
        int count = 0;
        for (Batch batch : stock) {
            if (!batch.isExpired() && batch.getQuantity() < 10) count++;
        }
        return count;
    }

    // --- TRANSACTION METHODS ---
    public void recordTransaction(String medName, String batchNum, int qty) {
        transactions.add(new Transaction(medName, batchNum, qty));
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    // --- SAVE & LOAD (FIXES MULTIPLICATION) ---
    public void loadAllData() {
        loadFromFile("stock.csv");
        loadTransactions("transactions.csv");
    }

    public void saveAllData() {
        saveToFile("stock.csv");
        saveTransactions("transactions.csv");
    }

    private String dataPath(String filename) {
        java.nio.file.Path dir = java.nio.file.Paths.get(
                System.getProperty("user.home"), "MediStockData");
        try {
            java.nio.file.Files.createDirectories(dir);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
        return dir.resolve(filename).toString();
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("medicineName,batchNumber,quantity,expiryDate");
            for (Batch batch : stock) {
                writer.println(batch.getMedicineName() + "," + batch.getBatchNumber() + "," + batch.getQuantity() + "," + batch.getExpiryDate());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadFromFile(String filename) {
        stock.clear(); // <--- THIS STOPS MULTIPLICATION
        File file = new File(filename);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    stock.add(new Batch(parts[0], parts[1], Integer.parseInt(parts[2]), LocalDate.parse(parts[3])));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void saveTransactions(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("TransactionID,MedicineName,BatchNumber,Quantity,Timestamp");
            for (Transaction t : transactions) {
                writer.println(t.getId() + "," + t.getMedicineName() + "," + t.getBatchNumber() + "," + t.getQuantity() + "," + t.getTimestamp().toString());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadTransactions(String filename) {
        transactions.clear();
        File file = new File(dataPath(filename));
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    transactions.add(new Transaction(parts[0], parts[1], parts[2],
                            Integer.parseInt(parts[3]), java.time.LocalDateTime.parse(parts[4])));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- DISPENSING LOGIC ---
    public String dispenseMedicineGUI(String medicineName, int quantityRequested) {
        StringBuilder result = new StringBuilder();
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
            if (batch.isExpired()) continue;

            int available = batch.getQuantity();
            if (available <= remaining) {
                batch.reduceQuantity(available);
                remaining -= available;
                totalDispensed += available;
            } else {
                batch.reduceQuantity(remaining);
                totalDispensed += remaining;
                remaining = 0;
            }
        }

        if (remaining > 0) return "Warning: Only dispensed " + totalDispensed + " out of " + quantityRequested + ".";
        return "Successfully dispensed " + totalDispensed + " units of " + medicineName + ".";
    }
    public void exportTransactions(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("TransactionID,MedicineName,BatchNumber,Quantity,Timestamp");
            for (Transaction t : transactions) {
                writer.println(t.getId() + "," + t.getMedicineName() + "," +
                        t.getBatchNumber() + "," + t.getQuantity() + "," + t.getTimestamp());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String previewDispense(String medicineName, int quantityRequested) {
        if (quantityRequested <= 0) return "Error: Quantity must be greater than zero.";
        java.util.List<Batch> matching = new java.util.ArrayList<>();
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

    public java.util.Map<String, Integer> getMonthlyDispensed() {
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        java.time.YearMonth now = java.time.YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            map.put(now.minusMonths(i).toString(), 0);
        }
        for (Transaction t : transactions) {
            String key = java.time.YearMonth.from(t.getTimestamp()).toString();
            if (map.containsKey(key)) map.put(key, map.get(key) + t.getQuantity());
        }
        return map;
    }

    public boolean updateBatch(String batchNumber, String newName, int newQty, java.time.LocalDate newExpiry) {
        for (int i = 0; i < stock.size(); i++) {
            if (stock.get(i).getBatchNumber().equals(batchNumber)) {
                stock.set(i, new Batch(newName, batchNumber, newQty, newExpiry));
                return true;
            }
        }
        return false;
    }
}