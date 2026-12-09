import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class HistoryPanel extends JPanel {
    private final InventoryManager inventory;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JLabel countChip;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    public HistoryPanel(InventoryManager inventory) {
        this.inventory = inventory;
        setLayout(new BorderLayout(0, 14));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JButton refreshBtn = UiUtil.outline("Refresh", Icons.get("refresh", 14, PharmacyTheme.TEXT_PRIMARY));
        refreshBtn.setPreferredSize(new Dimension(110, 38));
        refreshBtn.addActionListener(e -> refreshTable());
        JButton exportBtn = UiUtil.primary("Export CSV", Icons.get("export", 14, PharmacyTheme.TEXT_ON_PRIMARY));
        exportBtn.setPreferredSize(new Dimension(135, 38));
        exportBtn.setEnabled(Session.isManager());
        exportBtn.addActionListener(e -> exportData());
        add(UiUtil.header("Transaction History", "Persistent audit trail of every dispense", refreshBtn, exportBtn), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JPanel searchBox = new JPanel(new BorderLayout(6, 0));
        searchBox.setOpaque(false);
        searchBox.add(new JLabel(Icons.get("search", 15, PharmacyTheme.TEXT_SECONDARY)), BorderLayout.WEST);
        searchField = new JTextField();
        searchField.setFont(UiUtil.font(13, Font.PLAIN));
        UiUtil.placeholder(searchField, "Search by medicine, batch or ID…");
        searchBox.add(searchField, BorderLayout.CENTER);
        toolbar.add(searchBox, BorderLayout.CENTER);
        countChip = UiUtil.chip("0 records", PharmacyTheme.TEXT_SECONDARY, PharmacyTheme.SURFACE_HOVER);
        toolbar.add(countChip, BorderLayout.EAST);

        JPanel tableCard = UiUtil.card(0);
        String[] columns = {"Transaction ID", "Medicine", "Batch", "Qty", "Date & Time"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(UiUtil.font(13, Font.PLAIN));
        table.getTableHeader().setFont(UiUtil.font(12, Font.BOLD));
        table.setShowGrid(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? PharmacyTheme.SURFACE : PharmacyTheme.SURFACE_HOVER);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        tableCard.add(sp, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refreshTable();
    }

    private void filter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
        countChip.setText(table.getRowCount() + " of " + inventory.getTransactions().size() + " records");
    }

    public void refreshTable() {
        model.setRowCount(0);
        for (Transaction t : inventory.getTransactions()) {
            model.addRow(new Object[]{t.getId(), t.getMedicineName(), t.getBatchNumber(), t.getQuantity(),
                    t.getTimestamp().format(FMT)});
        }
        countChip.setText(table.getRowCount() + " of " + inventory.getTransactions().size() + " records");
    }

    private void exportData() {
        if (!Session.isManager()) {
            JOptionPane.showMessageDialog(this, "Manager role required for this action.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Transaction History");
        chooser.setSelectedFile(new java.io.File("transaction_history.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) file = new java.io.File(file.getAbsolutePath() + ".csv");
            inventory.exportTransactions(file.getAbsolutePath());
            Toast.show(SwingUtilities.getWindowAncestor(this), "History exported", Toast.Kind.OK);
        }
    }
}