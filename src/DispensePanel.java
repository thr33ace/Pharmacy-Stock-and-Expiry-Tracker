import javax.swing.*;
import java.awt.*;
import java.util.TreeSet;

public class DispensePanel extends JPanel {
    private InventoryManager inventory;
    private JComboBox<String> nameBox;
    private JTextField qtyField;
    private JTextArea resultArea;
    private final Runnable onDataChanged;

    public DispensePanel(InventoryManager inventory, Runnable onDataChanged) {
        this.inventory = inventory;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 24));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dispense Medicine");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel inputCard = new JPanel(new GridBagLayout());
        inputCard.setBackground(PharmacyTheme.SURFACE);
        inputCard.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        inputCard.add(new JLabel("Medicine:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        nameBox = new JComboBox<>();
        nameBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputCard.add(nameBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputCard.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        qtyField = new JTextField(20);
        qtyField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputCard.add(qtyField, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);

        JButton previewBtn = new JButton("Preview");
        previewBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        previewBtn.setBackground(PharmacyTheme.SURFACE);
        previewBtn.setForeground(PharmacyTheme.TEXT_PRIMARY);
        previewBtn.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));
        previewBtn.setPreferredSize(new Dimension(120, 45));
        previewBtn.addActionListener(e -> performPreview());

        JButton dispenseBtn = new JButton("Dispense");
        dispenseBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dispenseBtn.setBackground(PharmacyTheme.PRIMARY);
        dispenseBtn.setForeground(PharmacyTheme.TEXT_ON_PRIMARY);
        dispenseBtn.setPreferredSize(new Dimension(140, 45));
        dispenseBtn.addActionListener(e -> performDispense());

        buttons.add(previewBtn);
        buttons.add(dispenseBtn);
        inputCard.add(buttons, gbc);

        add(inputCard, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setBackground(PharmacyTheme.SURFACE);
        resultArea.setForeground(PharmacyTheme.TEXT_PRIMARY);
        resultArea.setMargin(new Insets(20, 20, 20, 20));
        resultArea.setText("Select a medicine and quantity, then Preview or Dispense.");
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));
        add(scrollPane, BorderLayout.CENTER);

        refreshMedicineList();
    }

    public void refreshMedicineList() {
        String selected = (String) nameBox.getSelectedItem();
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Batch b : inventory.getStock()) names.add(b.getMedicineName());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String n : names) model.addElement(n);
        nameBox.setModel(model);
        if (selected != null) nameBox.setSelectedItem(selected);
    }

    private int parseQty() throws NumberFormatException {
        return Integer.parseInt(qtyField.getText().trim());
    }

    private void performPreview() {
        String name = (String) nameBox.getSelectedItem();
        if (name == null) { resultArea.setText("Error: no medicine selected."); return; }
        try {
            resultArea.setText(inventory.previewDispense(name, parseQty()));
        } catch (NumberFormatException e) {
            resultArea.setText("Error: please enter a valid whole number for quantity.");
        }
    }

    private void performDispense() {
        String name = (String) nameBox.getSelectedItem();
        if (name == null) { resultArea.setText("Error: no medicine selected."); return; }
        try {
            int qty = parseQty();
            String result = inventory.dispenseMedicineGUI(name, qty);
            resultArea.setText(result);
            if (!result.startsWith("Error")) {
                inventory.saveAllData();
                if (onDataChanged != null) onDataChanged.run();
            }
            qtyField.setText("");
            refreshMedicineList();
        } catch (NumberFormatException e) {
            resultArea.setText("Error: please enter a valid whole number for quantity.");
        }
    }
}