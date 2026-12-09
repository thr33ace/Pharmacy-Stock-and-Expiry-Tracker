import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;

public class StockPanel extends JPanel {
    private final InventoryManager inventory;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JLabel countChip;

    public StockPanel(InventoryManager inventory) {
        this.inventory = inventory;
        setLayout(new BorderLayout(0, 14));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JButton addBtn = UiUtil.primary("Add Batch", Icons.get("add", 14, PharmacyTheme.TEXT_ON_PRIMARY));
        addBtn.addActionListener(e -> showAddDialog());
        JButton editBtn = UiUtil.outline("Edit", Icons.get("edit", 14, PharmacyTheme.TEXT_PRIMARY));
        editBtn.setPreferredSize(new Dimension(100, 38));
        editBtn.addActionListener(e -> showEditDialog());
        JButton deleteBtn = UiUtil.danger("Delete", Icons.get("delete", 14, PharmacyTheme.DANGER));
        deleteBtn.setPreferredSize(new Dimension(110, 38));
        deleteBtn.addActionListener(e -> deleteSelectedBatch());
        addBtn.setEnabled(Session.isManager());
        editBtn.setEnabled(Session.isManager());
        deleteBtn.setEnabled(Session.isManager());
        add(UiUtil.header("Stock Inventory", "Batch-level stock with live expiry status", editBtn, deleteBtn, addBtn), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JPanel searchBox = new JPanel(new BorderLayout(6, 0));
        searchBox.setOpaque(false);
        searchBox.add(new JLabel(Icons.get("search", 15, PharmacyTheme.TEXT_SECONDARY)), BorderLayout.WEST);
        searchField = new JTextField();
        searchField.setFont(UiUtil.font(13, Font.PLAIN));
        UiUtil.placeholder(searchField, "Search medicine, batch, status…");
        searchBox.add(searchField, BorderLayout.CENTER);
        toolbar.add(searchBox, BorderLayout.CENTER);
        countChip = UiUtil.chip("0 batches", PharmacyTheme.TEXT_SECONDARY, PharmacyTheme.SURFACE_HOVER);
        toolbar.add(countChip, BorderLayout.EAST);

        JPanel tableCard = UiUtil.card(0);
        String[] columns = {"Medicine", "Batch Number", "Quantity", "Expiry Date", "Days Left", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(UiUtil.font(13, Font.PLAIN));
        table.getTableHeader().setFont(UiUtil.font(12, Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setToolTipText("Double-click a row to edit");
        table.setDefaultRenderer(Object.class, new ZebraRenderer());
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) showEditDialog(); }
        });
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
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
        updateCount();
    }

    private void updateCount() {
        countChip.setText(table.getRowCount() + " of " + inventory.getStock().size() + " batches");
    }

    public void refreshTable() {
        model.setRowCount(0);
        for (Batch b : inventory.getStock()) {
            long days = b.getDaysUntilExpiry();
            String status;
            if (b.isExpired()) status = "Expired";
            else if (days < 30) status = "Critical";
            else if (days < 90) status = "Warning";
            else status = "Safe";
            model.addRow(new Object[]{b.getMedicineName(), b.getBatchNumber(), b.getQuantity(),
                    b.getExpiryDate().toString(), days, status});
        }
        updateCount();
    }

    private void deny() {
        JOptionPane.showMessageDialog(this, "Manager role required for this action.", "Access Denied", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel formPanel(JComponent... rows) {
        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (JComponent r : rows) p.add(r);
        return p;
    }

    private void showAddDialog() {
        if (!Session.isManager()) { deny(); return; }
        JTextField nameField = new JTextField();
        JTextField batchField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField expiryField = new JTextField();
        UiUtil.placeholder(expiryField, "YYYY-MM-DD");
        JPanel panel = formPanel(new JLabel("Medicine Name:"), nameField, new JLabel("Batch Number:"), batchField,
                new JLabel("Quantity:"), qtyField, new JLabel("Expiry Date (YYYY-MM-DD):"), expiryField);
        if (JOptionPane.showConfirmDialog(this, panel, "Add New Batch",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String name = nameField.getText().trim();
            String batchNo = batchField.getText().trim();
            int qty = Integer.parseInt(qtyField.getText().trim());
            LocalDate exp = LocalDate.parse(expiryField.getText().trim());
            if (name.isEmpty() || batchNo.isEmpty() || qty < 0) {
                JOptionPane.showMessageDialog(this, "Name and batch required; quantity must be zero or more.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            for (Batch existing : inventory.getStock()) {
                if (existing.getBatchNumber().equalsIgnoreCase(batchNo)) {
                    JOptionPane.showMessageDialog(this, "Batch number already exists: " + batchNo, "Duplicate Batch", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            inventory.addBatch(name, batchNo, qty, exp);
            inventory.saveAllData();
            refreshTable();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Batch " + batchNo + " added", Toast.Kind.OK);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditDialog() {
        if (!Session.isManager()) { deny(); return; }
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Select a batch to edit.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String oldName = (String) model.getValueAt(modelRow, 0);
        String batchNo = (String) model.getValueAt(modelRow, 1);
        int oldQty = (Integer) model.getValueAt(modelRow, 2);
        String oldExpiry = (String) model.getValueAt(modelRow, 3);
        JTextField nameField = new JTextField(oldName);
        JTextField qtyField = new JTextField(String.valueOf(oldQty));
        JTextField expiryField = new JTextField(oldExpiry);
        JPanel panel = formPanel(new JLabel("Medicine Name:"), nameField, new JLabel("Batch Number (locked):"),
                new JLabel(batchNo), new JLabel("Quantity:"), qtyField, new JLabel("Expiry Date (YYYY-MM-DD):"), expiryField);
        if (JOptionPane.showConfirmDialog(this, panel, "Edit Batch " + batchNo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String newName = nameField.getText().trim();
            int newQty = Integer.parseInt(qtyField.getText().trim());
            LocalDate newExpiry = LocalDate.parse(expiryField.getText().trim());
            if (newName.isEmpty() || newQty < 0) {
                JOptionPane.showMessageDialog(this, "Name required; quantity must be zero or more.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            inventory.updateBatch(batchNo, newName, newQty, newExpiry);
            inventory.saveAllData();
            refreshTable();
            Toast.show(SwingUtilities.getWindowAncestor(this), "Batch " + batchNo + " updated", Toast.Kind.OK);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedBatch() {
        if (!Session.isManager()) { deny(); return; }
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Select a batch to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String batchNo = (String) model.getValueAt(modelRow, 1);
        String medName = (String) model.getValueAt(modelRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete " + medName + " (Batch: " + batchNo + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        Batch removed = null;
        for (Batch b : inventory.getStock()) if (b.getBatchNumber().equalsIgnoreCase(batchNo)) { removed = b; break; }
        final Batch snapshot = removed;
        inventory.removeBatch(batchNo);
        inventory.saveAllData();
        refreshTable();
        Window win = SwingUtilities.getWindowAncestor(this);
        if (snapshot != null) {
            Toast.show(win, "Batch " + batchNo + " deleted", Toast.Kind.WARN, "Undo", () -> {
                inventory.addBatch(snapshot.getMedicineName(), snapshot.getBatchNumber(), snapshot.getQuantity(), snapshot.getExpiryDate());
                inventory.saveAllData();
                refreshTable();
                Toast.show(win, "Batch " + batchNo + " restored", Toast.Kind.OK);
            });
        } else {
            Toast.show(win, "Batch " + batchNo + " deleted", Toast.Kind.WARN);
        }
    }

    private class ZebraRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, foc, row, col);
            if (!sel) c.setBackground(row % 2 == 0 ? PharmacyTheme.SURFACE : PharmacyTheme.SURFACE_HOVER);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return c;
        }
    }

    private class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, foc, row, col);
            String s = String.valueOf(value);
            Color accent = s.equals("Expired") ? PharmacyTheme.DANGER : s.equals("Critical") ? PharmacyTheme.CRITICAL
                    : s.equals("Warning") ? PharmacyTheme.WARNING : PharmacyTheme.SAFE;
            if (!sel) {
                c.setBackground(UiUtil.soft(accent));
                c.setForeground(accent);
            }
            setIcon(Icons.get("dot", 8, sel ? PharmacyTheme.TEXT_PRIMARY : accent));
            setHorizontalAlignment(CENTER);
            setFont(UiUtil.font(12, Font.BOLD));
            return c;
        }
    }
}