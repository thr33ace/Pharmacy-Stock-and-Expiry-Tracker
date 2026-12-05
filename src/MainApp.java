import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        PharmacyTheme.apply();
        InventoryManager inventory = new InventoryManager();
        inventory.loadAllData();

        SwingUtilities.invokeLater(() -> {
            if (!LoginDialog.show()) System.exit(0);
            MainFrame frame = new MainFrame(inventory);
            frame.setVisible(true);
        });
    }
}