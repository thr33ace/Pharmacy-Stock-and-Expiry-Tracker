import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;

public class StockPanel extends JPanel {
    private InventoryManager inventory;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public StockPanel(InventoryManager inventory) {
        this.inventory = inventory;
        setLayout(new BorderLayout(0, 16));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Stock Inventory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JButton addBtn = new JButton("Add Batch");
        styleButton(addBtn, PharmacyTheme.PRIMARY, PharmacyTheme.TEXT_ON_PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton editBtn = new JButton("Edit Selected");
        styleButton(editBtn, PharmacyTheme.SURFACE, PharmacyTheme.TEXT_PRIMARY);
        editBtn.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));
        editBtn.addActionListener(e -> showEditDialog());

        JButton deleteBtn = new JButton("Delete Selected");
        styleButton(deleteBtn, PharmacyTheme.DANGER, PharmacyTheme.TEXT_ON_PRIMARY);
        deleteBtn.addActionListener(e -> deleteSelectedBatch());

        addBtn.setEnabled(Session.isManager());
        editBtn.setEnabled(Session.isManager());
        deleteBtn.setEnabled(Session.isManager());

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtons.setOpaque(false);
        rightButtons.add(editBtn);
        rightButtons.add(deleteBtn);
        rightButtons.add(addBtn);
        header.add(rightButtons, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchLabel.setForeground(PharmacyTheme.TEXT_SECONDARY);
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchBar.add(searchLabel, BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(PharmacyTheme.SURFACE);
        tableCard.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));

        String[] columns = {"Medicine", "Batch Number", "Quantity", "Expiry Date", "Days Left", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setToolTipText("Double-click a row to edit");

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showEditDialog();
            }
        });

        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(searchBar, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refreshTable();
    }

    private void styleButton(JButton b, Color bg, Color fg) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setPreferredSize(new Dimension(140, 40));
        b.setFocusPainted(false);
    }

    private void filter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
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
            model.addRow(new Object[]{
                    b.getMedicineName(), b.getBatchNumber(), b.getQuantity(),
                    b.getExpiryDate().toString(), days, status
            });
        }
    }

    private void deny() {
        JOptionPane.showMessageDialog(this, "Manager role required for this action.",
                "Access Denied", JOptionPane.WARNING_MESSAGE);
    }

    private void showAddDialog() {
        if (!Session.isManager()) { deny(); return; }
        JTextField nameField = new JTextField();
        JTextField batchField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField expiryField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel("Medicine Name:")); panel.add(nameField);
        panel.add(new JLabel("Batch Number:")); panel.add(batchField);
        panel.add(new JLabel("Quantity:")); panel.add(qtyField);
        panel.add(new JLabel("Expiry Date (YYYY-MM-DD):")); panel.add(expiryField);

        if (JOptionPane.showConfirmDialog(this, panel, "Add New Batch",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String name = nameField.getText().trim();
            String batchNo = batchField.getText().trim();
            int qty = Integer.parseInt(qtyField.getText().trim());
            LocalDate exp = LocalDate.parse(expiryField.getText().trim());
            if (name.isEmpty() || batchNo.isEmpty() || qty < 0) {
                JOptionPane.showMessageDialog(this, "Name and batch required; quantity must be zero or more.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            for (Batch existing : inventory.getStock()) {
                if (existing.getBatchNumber().equalsIgnoreCase(batchNo)) {
                    JOptionPane.showMessageDialog(this, "Batch number already exists: " + batchNo,
                            "Duplicate Batch", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            inventory.addBatch(name, batchNo, qty, exp);
            inventory.saveAllData();
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditDialog() {
        if (!Session.isManager()) { deny(); return; }
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a batch to edit.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String oldName = (String) model.getValueAt(modelRow, 0);
        String batchNo = (String) model.getValueAt(modelRow, 1);
        int oldQty = (Integer) model.getValueAt(modelRow, 2);
        String oldExpiry = (String) model.getValueAt(modelRow, 3);

        JTextField nameField = new JTextField(oldName);
        JTextField qtyField = new JTextField(String.valueOf(oldQty));
        JTextField expiryField = new JTextField(oldExpiry);
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel("Medicine Name:")); panel.add(nameField);
        panel.add(new JLabel("Batch Number (locked):")); panel.add(new JLabel(batchNo));
        panel.add(new JLabel("Quantity:")); panel.add(qtyField);
        panel.add(new JLabel("Expiry Date (YYYY-MM-DD):")); panel.add(expiryField);

        if (JOptionPane.showConfirmDialog(this, panel, "Edit Batch " + batchNo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String newName = nameField.getText().trim();
            int newQty = Integer.parseInt(qtyField.getText().trim());
            LocalDate newExpiry = LocalDate.parse(expiryField.getText().trim());
            if (newName.isEmpty() || newQty < 0) {
                JOptionPane.showMessageDialog(this, "Name required; quantity must be zero or more.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            inventory.updateBatch(batchNo, newName, newQty, newExpiry);
            inventory.saveAllData();
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a whole number.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedBatch() {
        if (!Session.isManager()) { deny(); return; }
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a batch to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String batchNo = (String) model.getValueAt(modelRow, 1);
        String medName = (String) model.getValueAt(modelRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete " + medName + " (Batch: " + batchNo + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            inventory.removeBatch(batchNo);
            inventory.saveAllData();
            refreshTable();
        }
    }

    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, foc, row, col);
            String s = String.valueOf(value);
            Color bg;
            if (s.equals("Expired")) bg = PharmacyTheme.DANGER;
            else if (s.equals("Critical")) bg = PharmacyTheme.CRITICAL;
            else if (s.equals("Warning")) bg = PharmacyTheme.WARNING;
            else bg = PharmacyTheme.SAFE;
            if (!sel) {
                c.setBackground(bg);
                c.setForeground(Color.WHITE);
            }
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            return c;
        }
    }
}