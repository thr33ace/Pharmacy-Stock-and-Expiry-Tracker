import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.*;

public class BackupManager {
    private static final String[] FILES = {"stock.csv", "transactions.csv", "users.csv"};

    private static Path dataDir() {
        return Paths.get(System.getProperty("user.home"), "MediStockData");
    }

    public static void backup(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Backup");
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        chooser.setSelectedFile(new File("MediStockBackup-" + stamp + ".zip"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File out = chooser.getSelectedFile();
        if (!out.getName().toLowerCase().endsWith(".zip")) out = new File(out.getAbsolutePath() + ".zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(out))) {
            for (String name : FILES) {
                Path p = dataDir().resolve(name);
                if (!Files.exists(p)) continue;
                zos.putNextEntry(new ZipEntry(name));
                Files.copy(p, zos);
                zos.closeEntry();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Backup failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(parent, "Backup saved to:\n" + out.getAbsolutePath(),
                "Backup Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean restore(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose Backup to Restore");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Zip backups", "zip"));
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) return false;

        int confirm = JOptionPane.showConfirmDialog(parent,
                "Restoring will REPLACE all current stock, history and users.\nContinue?",
                "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return false;

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(chooser.getSelectedFile()))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                boolean allowed = false;
                for (String f : FILES) if (f.equals(name)) allowed = true;
                if (!allowed) continue;
                Files.createDirectories(dataDir());
                Files.copy(zis, dataDir().resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Restore failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        JOptionPane.showMessageDialog(parent, "Restore complete. Data reloaded.",
                "Restore Complete", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }
}