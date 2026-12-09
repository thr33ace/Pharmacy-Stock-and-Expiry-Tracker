import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final InventoryManager inventory;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebar;
    private JLabel statusRight;
    private String currentCard = "DASHBOARD";
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private DashboardPanel dashboardPanel;
    private StockPanel stockPanel;
    private DispensePanel dispensePanel;
    private AlertsPanel alertsPanel;
    private HistoryPanel historyPanel;

    public MainFrame(InventoryManager inventory) {
        this.inventory = inventory;
        setTitle("MediStock — Pharmacy Expiry Management");
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { inventory.saveAllData(); System.exit(0); }
        });
        buildLayout();
        registerShortcuts();
        Timer statusTimer = new Timer(2000, e -> updateStatus());
        statusTimer.start();
        SwingUtilities.invokeLater(() -> {
            if (UserManager.isUsingDefaultPassword(Session.getUsername())) {
                int r = JOptionPane.showConfirmDialog(this,
                        "You are still using the default password for \"" + Session.getUsername() + "\".\nChange it now?",
                        "Security reminder", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (r == JOptionPane.YES_OPTION)
                    new ChangePasswordDialog(this, Session.getUsername()).setVisible(true);
            }
        });
    }

    private void buildLayout() {
        navItems.clear();
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(PharmacyTheme.BACKGROUND);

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

        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        cardLayout.show(contentPanel, currentCard);
        syncNav();
        updateStatus();
        revalidate();
        repaint();
    }

    private void registerShortcuts() {
        String[] cards = {"DASHBOARD", "STOCK", "DISPENSE", "ALERTS", "HISTORY"};
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();
        for (int i = 0; i < cards.length; i++) {
            final String card = cards[i];
            im.put(KeyStroke.getKeyStroke("control " + (i + 1)), "nav" + i);
            am.put("nav" + i, new AbstractAction() {
                public void actionPerformed(ActionEvent e) { showCard(card); }
            });
        }
        im.put(KeyStroke.getKeyStroke("F5"), "refresh");
        am.put("refresh", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { refreshAllViews(); }
        });
    }

    private void showCard(String name) {
        currentCard = name;
        cardLayout.show(contentPanel, name);
        syncNav();
        updateStatus();
    }

    private void syncNav() {
        for (Map.Entry<String, NavItem> e : navItems.entrySet())
            e.getValue().setActive(e.getKey().equals(currentCard));
    }

    private void refreshAllViews() {
        dashboardPanel.refreshUI();
        stockPanel.refreshTable();
        alertsPanel.refreshAlerts();
        historyPanel.refreshTable();
        dispensePanel.refreshMedicineList();
        updateStatus();
    }

    private void updateStatus() {
        if (statusRight != null)
            statusRight.setText(inventory.getStock().size() + " batches   •   "
                    + inventory.getTransactions().size() + " transactions");
    }

    private void toggleTheme() {
        PharmacyTheme.setDark(!PharmacyTheme.isDark());
        SwingUtilities.updateComponentTreeUI(this);
        buildLayout();
        Toast.show(this, PharmacyTheme.isDark() ? "Dark mode on" : "Light mode on", Toast.Kind.INFO);
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PharmacyTheme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, PharmacyTheme.BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        JLabel left = new JLabel("Data: " + System.getProperty("user.home") + "\\MediStockData",
                Icons.get("box", 13, PharmacyTheme.TEXT_SECONDARY), SwingConstants.LEFT);
        left.setFont(UiUtil.font(11, Font.PLAIN));
        left.setForeground(PharmacyTheme.TEXT_SECONDARY);
        statusRight = new JLabel("", SwingConstants.RIGHT);
        statusRight.setFont(UiUtil.font(11, Font.PLAIN));
        statusRight.setForeground(PharmacyTheme.TEXT_SECONDARY);
        bar.add(left, BorderLayout.WEST);
        bar.add(statusRight, BorderLayout.EAST);
        return bar;
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, PharmacyTheme.SIDEBAR_TOP, 0, getHeight(), PharmacyTheme.SIDEBAR_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        side.setPreferredSize(new Dimension(236, 0));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 20));
        brand.setOpaque(false);
        JLabel mark = new JLabel(Icons.get("pill", 26, PharmacyTheme.PRIMARY_LIGHT));
        JLabel name = new JLabel("MediStock");
        name.setFont(UiUtil.font(20, Font.BOLD));
        name.setForeground(Color.WHITE);
        brand.add(mark); brand.add(name);
        side.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));

        menu.add(sectionLabel("WORKSPACE"));
        menu.add(nav("Dashboard", "dashboard", "DASHBOARD"));
        menu.add(nav("Stock Inventory", "stock", "STOCK"));
        menu.add(nav("Dispense", "dispense", "DISPENSE"));
        menu.add(nav("Expiry Alerts", "alerts", "ALERTS"));
        menu.add(nav("History", "history", "HISTORY"));
        menu.add(Box.createVerticalStrut(14));
        menu.add(sectionLabel("OPERATIONS"));
        menu.add(action("Refresh All Data", "refresh", e -> refreshAllViews(), true));
        menu.add(action(PharmacyTheme.isDark() ? "Light Mode" : "Dark Mode",
                PharmacyTheme.isDark() ? "sun" : "moon", e -> toggleTheme(), true));
        menu.add(action("Backup Data", "backup", e -> BackupManager.backup(this), Session.isManager()));
        menu.add(action("Restore Data", "restore", e -> {
            if (BackupManager.restore(this)) {
                inventory.loadAllData();
                UserManager.load();
                refreshAllViews();
                Toast.show(this, "Backup restored", Toast.Kind.OK);
            }
        }, Session.isManager()));
        menu.add(Box.createVerticalStrut(14));
        menu.add(sectionLabel("ACCOUNT"));
        menu.add(createAccountCard());
        side.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 12));
        footer.setOpaque(false);
        JLabel v = new JLabel("v1.1 • Student Project");
        v.setFont(UiUtil.font(10, Font.PLAIN));
        v.setForeground(PharmacyTheme.SIDEBAR_MUTED);
        footer.add(v);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiUtil.font(10, Font.BOLD));
        l.setForeground(PharmacyTheme.SIDEBAR_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private NavItem nav(String text, String icon, String card) {
        NavItem item = new NavItem(text, icon, () -> showCard(card));
        navItems.put(card, item);
        return item;
    }

    private NavItem action(String text, String icon, ActionListener al, boolean enabled) {
        NavItem item = new NavItem(text, icon, () -> al.actionPerformed(new ActionEvent(this, 0, text)));
        item.setEnabled(enabled);
        return item;
    }

    private JPanel createAccountCard() {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PharmacyTheme.PRIMARY_LIGHT);
                g2.fillOval(0, 0, 34, 34);
                g2.setColor(PharmacyTheme.SIDEBAR_BOTTOM);
                g2.setFont(UiUtil.font(13, Font.BOLD));
                String in = UiUtil.initials(Session.getUsername());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(in, (34 - fm.stringWidth(in)) / 2, (34 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(34, 34));
        JPanel who = new JPanel();
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        who.setOpaque(false);
        JLabel u = new JLabel(Session.getUsername());
        u.setFont(UiUtil.font(13, Font.BOLD));
        u.setForeground(Color.WHITE);
        JLabel r = new JLabel(Session.getRole());
        r.setFont(UiUtil.font(11, Font.PLAIN));
        r.setForeground(PharmacyTheme.SIDEBAR_MUTED);
        who.add(u); who.add(r);
        top.add(avatar, BorderLayout.WEST);
        top.add(who, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        NavItem change = new NavItem("Change password", "key",
                () -> new ChangePasswordDialog(this, Session.getUsername()).setVisible(true));
        card.add(change, BorderLayout.SOUTH);
        return card;
    }

    private class NavItem extends JPanel {
        private boolean active = false;
        private boolean hover = false;
        private float progress = 0;
        private Timer timer = null;
        private final JLabel label;
        private final Runnable onClick;

        NavItem(String text, String icon, Runnable onClick) {
            this.onClick = onClick;
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            JLabel ic = new JLabel(Icons.get(icon, 16, PharmacyTheme.SIDEBAR_TEXT));
            label = new JLabel(text);
            label.setFont(UiUtil.font(13, Font.PLAIN));
            label.setForeground(PharmacyTheme.SIDEBAR_TEXT);
            add(ic, BorderLayout.WEST);
            add(label, BorderLayout.CENTER);
            timer = new Timer(15, e -> {
                float target = hover ? 1 : 0;
                progress += (target - progress) * 0.35f;
                if (Math.abs(target - progress) < 0.02f) { progress = target; timer.stop(); }
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { if (isEnabled()) { hover = true; timer.start(); } }
                public void mouseExited(MouseEvent e) { hover = false; timer.start(); }
                public void mouseClicked(MouseEvent e) { if (isEnabled()) onClick.run(); }
            });
            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (isEnabled() && (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE)) onClick.run();
                }
            });
        }

        void setActive(boolean a) {
            active = a;
            label.setFont(UiUtil.font(13, a ? Font.BOLD : Font.PLAIN));
            label.setForeground(a ? Color.WHITE : PharmacyTheme.SIDEBAR_TEXT);
            repaint();
        }

        public void setEnabled(boolean en) {
            super.setEnabled(en);
            label.setForeground(en ? PharmacyTheme.SIDEBAR_TEXT : PharmacyTheme.SIDEBAR_MUTED);
            setCursor(Cursor.getPredefinedCursor(en ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(PharmacyTheme.SIDEBAR_ACTIVE);
                g2.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 10, 10));
                g2.setColor(PharmacyTheme.PRIMARY_LIGHT);
                g2.fillRoundRect(2, 8, 3, getHeight() - 16, 3, 3);
            } else if (progress > 0.01f) {
                Color c = PharmacyTheme.SIDEBAR_HOVER;
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.round(200 * progress)));
                g2.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 10, 10));
            }
            g2.dispose();
        }
    }
}