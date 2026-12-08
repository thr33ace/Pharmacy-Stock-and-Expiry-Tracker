import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoryPanel extends JPanel {
    private InventoryManager inventory;
    private JTable table;
    private DefaultTableModel model;

    public HistoryPanel(InventoryManager inventory) {
        this.inventory = inventory;
        setLayout(new BorderLayout(0, 16));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshBtn.setBackground(PharmacyTheme.PRIMARY);
        refreshBtn.setForeground(PharmacyTheme.TEXT_ON_PRIMARY);
        refreshBtn.setPreferredSize(new Dimension(100, 40));
        refreshBtn.addActionListener(e -> refreshTable());


        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportBtn.setBackground(PharmacyTheme.PRIMARY);
        exportBtn.setForeground(PharmacyTheme.TEXT_ON_PRIMARY);
        exportBtn.setPreferredSize(new Dimension(150, 40));
        exportBtn.addActionListener(e -> exportData());
        exportBtn.setEnabled(Session.isManager());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);
        header.add(buttonPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(PharmacyTheme.SURFACE);
        tableCard.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));

        String[] columns = {"Transaction ID", "Medicine", "Batch", "Qty", "Date & Time"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setShowGrid(false);

        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshTable() {
        model.setRowCount(0);
        for (Transaction t : inventory.getTransactions()) {
            model.addRow(new Object[]{
                    t.getId(), t.getMedicineName(), t.getBatchNumber(), t.getQuantity(),
                    t.getTimestamp().toString().replace("T", " ")
            });
        }
    }

        private void exportData() {
            if (!Session.isManager()) {
                JOptionPane.showMessageDialog(this, "Manager role required for this action.",
                        "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // ... rest unchanged
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Transaction History");
        chooser.setSelectedFile(new java.io.File("transaction_history.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            inventory.exportTransactions(file.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "History exported to:\n" + file.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}