import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private DashboardPanel dashboardPanel;
    private StockPanel stockPanel;
    private DispensePanel dispensePanel;
    private AlertsPanel alertsPanel;
    private HistoryPanel historyPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private InventoryManager inventory;


    private void refreshAllViews() {
        dashboardPanel.refreshUI();
        stockPanel.refreshTable();
        alertsPanel.refreshAlerts();
        historyPanel.refreshTable();
        dispensePanel.refreshMedicineList();
    }


    public MainFrame(InventoryManager inventory) {
        this.inventory = inventory;
        setTitle("MediStock - Pharmacy Expiry Management");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                inventory.saveAllData();
                System.exit(0);
            }
        });

        setLayout(new BorderLayout());
        getContentPane().setBackground(PharmacyTheme.BACKGROUND);

        // MAIN CONTENT (CardLayout switches between panels)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(PharmacyTheme.BACKGROUND);

        dashboardPanel = new DashboardPanel(inventory);
        stockPanel = new StockPanel(inventory);
        dispensePanel = new DispensePanel(inventory, this::refreshAllViews);
        alertsPanel = new AlertsPanel(inventory);
        historyPanel = new HistoryPanel(inventory);

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(stockPanel, "STOCK");
        contentPanel.add(dispensePanel, "DISPENSE");
        contentPanel.add(alertsPanel, "ALERTS");
        contentPanel.add(historyPanel, "HISTORY");

        // SIDEBAR (full height, west edge)
        add(createSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "DASHBOARD");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(PharmacyTheme.PRIMARY_DARK);

        // Brand (plain text, no missing-glyph symbol)
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 28));
        brandPanel.setOpaque(false);
        JLabel logo = new JLabel("MediStock");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(PharmacyTheme.TEXT_ON_PRIMARY);
        brandPanel.add(logo);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        menuPanel.add(createMenuItem("Dashboard", "DASHBOARD"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createMenuItem("Stock Inventory", "STOCK"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createMenuItem("Dispense", "DISPENSE"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createMenuItem("Expiry Alerts", "ALERTS"));
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(createMenuItem("History", "HISTORY"));
        menuPanel.add(Box.createVerticalStrut(24));

        // Global refresh lives in the sidebar, not a floating strip
        JButton refreshAllBtn = new JButton("Refresh All Data");
        refreshAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshAllBtn.setForeground(Color.WHITE);
        refreshAllBtn.setBackground(new Color(255, 255, 255, 30));
        refreshAllBtn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        refreshAllBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        refreshAllBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshAllBtn.setFocusPainted(false);
        refreshAllBtn.addActionListener(e -> refreshAllViews());
        menuPanel.add(refreshAllBtn);

        menuPanel.add(Box.createVerticalStrut(8));
        JButton darkBtn = new JButton(PharmacyTheme.isDark() ? "Light Mode" : "Dark Mode");
        darkBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        darkBtn.setForeground(Color.WHITE);
        darkBtn.setBackground(new Color(255, 255, 255, 30));
        darkBtn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        darkBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        darkBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        darkBtn.setFocusPainted(false);
        darkBtn.addActionListener(e -> {
            PharmacyTheme.setDark(!PharmacyTheme.isDark());
            SwingUtilities.invokeLater(() -> {
                dispose();
                MainFrame fresh = new MainFrame(inventory);
                fresh.setVisible(true);
            });
        });
        menuPanel.add(darkBtn);

        menuPanel.add(Box.createVerticalStrut(8));
        JButton backupBtn = new JButton("Backup Data");
        backupBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backupBtn.setForeground(Color.WHITE);
        backupBtn.setBackground(new Color(255, 255, 255, 30));
        backupBtn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        backupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        backupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backupBtn.setFocusPainted(false);
        backupBtn.setEnabled(Session.isManager());
        backupBtn.addActionListener(e -> BackupManager.backup(this));
        menuPanel.add(backupBtn);

        menuPanel.add(Box.createVerticalStrut(8));
        JButton restoreBtn = new JButton("Restore Data");
        restoreBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        restoreBtn.setForeground(Color.WHITE);
        restoreBtn.setBackground(new Color(255, 255, 255, 30));
        restoreBtn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        restoreBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        restoreBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        restoreBtn.setFocusPainted(false);
        restoreBtn.setEnabled(Session.isManager());
        restoreBtn.addActionListener(e -> {
            if (BackupManager.restore(this)) {
                inventory.loadAllData();
                UserManager.load();
                dashboardPanel.refreshUI();
                stockPanel.refreshTable();
                alertsPanel.refreshAlerts();
                historyPanel.refreshTable();
                dispensePanel.refreshMedicineList();
            }
        });
        menuPanel.add(restoreBtn);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 20));
        footer.setOpaque(false);
        JLabel version = new JLabel("v1.0 - Student Project");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(255, 255, 255, 120));
        JLabel who = new JLabel("Signed in: " + Session.getUsername() + " (" + Session.getRole() + ")");
        who.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        who.setForeground(new Color(255, 255, 255, 160));
        footer.add(who);
        footer.add(version);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createMenuItem(String text, String panelName) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        // Opaque TRUE so the hover highlight actually paints
        item.setOpaque(true);
        item.setBackground(PharmacyTheme.PRIMARY_DARK);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(255, 255, 255, 200));
        item.add(label);

        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(255, 255, 255, 25));
                label.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(PharmacyTheme.PRIMARY_DARK);
                label.setForeground(new Color(255, 255, 255, 200));
            }
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cardLayout.show(contentPanel, panelName);
            }
        });

        return item;
    }
}