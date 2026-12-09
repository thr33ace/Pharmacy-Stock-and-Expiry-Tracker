import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.TreeSet;

public class DispensePanel extends JPanel {
    private final InventoryManager inventory;
    private final Runnable onDataChanged;
    private JComboBox<String> nameBox;
    private JSpinner qtySpinner;
    private JTextArea resultArea;
    private JLabel availability;
    private JPanel resultCard;

    public DispensePanel(InventoryManager inventory, Runnable onDataChanged) {
        this.inventory = inventory;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        add(UiUtil.header("Dispense Medicine", "FEFO — earliest expiry first, expired batches never dispensed"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);

        JPanel inputCard = UiUtil.card(18);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel medLab = new JLabel("Medicine");
        medLab.setFont(UiUtil.font(12, Font.BOLD));
        medLab.setForeground(PharmacyTheme.TEXT_SECONDARY);
        form.add(medLab, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        nameBox = new JComboBox<>();
        nameBox.setFont(UiUtil.font(14, Font.PLAIN));
        nameBox.addActionListener(e -> updateAvailability());
        form.add(nameBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel qtyLab = new JLabel("Quantity");
        qtyLab.setFont(UiUtil.font(12, Font.BOLD));
        qtyLab.setForeground(PharmacyTheme.TEXT_SECONDARY);
        form.add(qtyLab, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        qtySpinner.setFont(UiUtil.font(14, Font.PLAIN));
        form.add(qtySpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        availability = new JLabel(" ");
        availability.setFont(UiUtil.font(12, Font.PLAIN));
        availability.setForeground(PharmacyTheme.TEXT_SECONDARY);
        form.add(availability, gbc);

        gbc.gridy = 3;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton previewBtn = UiUtil.outline("Preview", Icons.get("search", 14, PharmacyTheme.TEXT_PRIMARY));
        previewBtn.setPreferredSize(new Dimension(115, 40));
        previewBtn.addActionListener(e -> performPreview());
        JButton dispenseBtn = UiUtil.primary("Dispense", Icons.get("pill", 15, PharmacyTheme.TEXT_ON_PRIMARY));
        dispenseBtn.setPreferredSize(new Dimension(135, 40));
        dispenseBtn.addActionListener(e -> performDispense());
        buttons.add(previewBtn); buttons.add(dispenseBtn);
        form.add(buttons, gbc);
        inputCard.add(form, BorderLayout.NORTH);
        grid.add(inputCard);

        resultCard = UiUtil.card(18);
        JLabel resTitle = new JLabel("Allocation preview");
        resTitle.setFont(UiUtil.font(13, Font.BOLD));
        resTitle.setForeground(PharmacyTheme.TEXT_PRIMARY);
        resultCard.add(resTitle, BorderLayout.NORTH);
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setBackground(PharmacyTheme.SURFACE);
        resultArea.setForeground(PharmacyTheme.TEXT_PRIMARY);
        resultArea.setMargin(new Insets(12, 8, 8, 8));
        resultArea.setText("Select a medicine and quantity,\nthen Preview to inspect the FEFO allocation\nor Dispense to commit.");
        JScrollPane sp = new JScrollPane(resultArea);
        sp.setBorder(null);
        resultCard.add(sp, BorderLayout.CENTER);
        grid.add(resultCard);

        add(grid, BorderLayout.CENTER);
        refreshMedicineList();
    }

    public void refreshMedicineList() {
        String selected = (String) nameBox.getSelectedItem();
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Batch b : inventory.getStock()) names.add(b.getMedicineName());
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        for (String n : names) m.addElement(n);
        nameBox.setModel(m);
        if (selected != null) nameBox.setSelectedItem(selected);
        updateAvailability();
    }

    private void updateAvailability() {
        String name = (String) nameBox.getSelectedItem();
        if (name == null) { availability.setText("No stock available."); return; }
        int units = 0, batches = 0;
        LocalDate earliest = null;
        for (Batch b : inventory.getStock()) {
            if (b.getMedicineName().equalsIgnoreCase(name) && !b.isExpired() && b.getQuantity() > 0) {
                units += b.getQuantity(); batches++;
                if (earliest == null || b.getExpiryDate().isBefore(earliest)) earliest = b.getExpiryDate();
            }
        }
        if (batches == 0) availability.setText("No usable stock (expired or empty).");
        else availability.setText(units + " usable units across " + batches + " batch(es) • earliest expiry " + earliest);
    }

    private void setResult(String text, String kind) {
        resultArea.setText(text);
        Color border = kind.equals("ok") ? PharmacyTheme.SAFE : kind.equals("warn") ? PharmacyTheme.WARNING
                : kind.equals("error") ? PharmacyTheme.DANGER : PharmacyTheme.BORDER;
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
    }

    private void performPreview() {
        String name = (String) nameBox.getSelectedItem();
        if (name == null) { setResult("Error: no medicine selected.", "error"); return; }
        int qty = (Integer) qtySpinner.getValue();
        String r = inventory.previewDispense(name, qty);
        setResult(r, r.startsWith("Error") || r.startsWith("No usable") ? "error" : r.contains("Shortfall") ? "warn" : "info");
    }

    private void performDispense() {
        String name = (String) nameBox.getSelectedItem();
        if (name == null) { setResult("Error: no medicine selected.", "error"); return; }
        int qty = (Integer) qtySpinner.getValue();
        String result = inventory.dispenseMedicineGUI(name, qty);
        if (result.startsWith("Error")) {
            setResult(result, "error");
        } else {
            setResult(result + "\n\nTransaction(s) recorded. Stock updated.", result.startsWith("Warning") ? "warn" : "ok");
            inventory.saveAllData();
            if (onDataChanged != null) onDataChanged.run();
            Toast.show(SwingUtilities.getWindowAncestor(this),
                    result.startsWith("Warning") ? result : "Dispensed " + qty + " unit(s) of " + name,
                    result.startsWith("Warning") ? Toast.Kind.WARN : Toast.Kind.OK);
        }
        refreshMedicineList();
    }
}