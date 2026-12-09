import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final InventoryManager inventory;
    private final List<Timer> timers = new ArrayList<>();

    public DashboardPanel(InventoryManager inventory) {
        this.inventory = inventory;
        buildUI();
    }

    public void refreshUI() {
        stopTimers();
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private void stopTimers() { for (Timer t : timers) t.stop(); timers.clear(); }
    public void removeNotify() { stopTimers(); super.removeNotify(); }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JButton refresh = UiUtil.outline("Refresh", Icons.get("refresh", 14, PharmacyTheme.TEXT_PRIMARY));
        refresh.setPreferredSize(new Dimension(110, 36));
        refresh.addActionListener(e -> refreshUI());
        add(UiUtil.header("Dashboard",
                "Overview of your pharmacy inventory — " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")),
                refresh), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(createStatusBanner());
        center.add(Box.createVerticalStrut(16));

        JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        cards.add(statCard("Total Batches", inventory.getStock().size(), "box", PharmacyTheme.PRIMARY, "All tracked batches"));
        cards.add(statCard("Safe Stock", countByStatus("safe"), "check", PharmacyTheme.SAFE, "90+ days until expiry"));
        cards.add(statCard("Expiring Soon", countByStatus("critical") + countByStatus("warning"), "clock", PharmacyTheme.WARNING, "Under 90 days remaining"));
        cards.add(statCard("Low Stock", inventory.getLowStockCount(), "warn", PharmacyTheme.CRITICAL, "Under 10 units per batch"));
        center.add(cards);
        center.add(Box.createVerticalStrut(16));

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
        charts.setOpaque(false);
        charts.setAlignmentX(Component.LEFT_ALIGNMENT);
        charts.add(chartCard("Expiry status distribution", createPie()));
        charts.add(chartCard("Units dispensed — last 6 months", createBar()));
        center.add(charts);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel chartCard(String title, JComponent chart) {
        JPanel card = UiUtil.card(16);
        JLabel t = new JLabel(title);
        t.setFont(UiUtil.font(13, Font.BOLD));
        t.setForeground(PharmacyTheme.TEXT_PRIMARY);
        card.add(t, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JComponent createPie() {
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("Safe", countByStatus("safe"));
        data.put("Warning", countByStatus("warning"));
        data.put("Critical", countByStatus("critical"));
        data.put("Expired", countByStatus("expired"));
        Map<String, Color> colors = new LinkedHashMap<>();
        colors.put("Safe", PharmacyTheme.SAFE);
        colors.put("Warning", PharmacyTheme.WARNING);
        colors.put("Critical", PharmacyTheme.CRITICAL);
        colors.put("Expired", PharmacyTheme.DANGER);
        PieChartPanel p = new PieChartPanel(data, colors);
        p.setPreferredSize(new Dimension(300, 210));
        return p;
    }

    private JComponent createBar() {
        BarChartPanel b = new BarChartPanel(inventory.getMonthlyDispensed());
        b.setPreferredSize(new Dimension(300, 210));
        return b;
    }

    private JPanel createStatusBanner() {
        int expired = countByStatus("expired"), critical = countByStatus("critical"), low = inventory.getLowStockCount();
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        boolean warn = expired > 0 || critical > 0 || low > 0;
        banner.setBackground(warn ? PharmacyTheme.BANNER_WARN_BG : PharmacyTheme.BANNER_OK_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warn ? PharmacyTheme.WARNING : PharmacyTheme.SAFE, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel icon = new JLabel(Icons.get(warn ? "warn" : "check", 20, warn ? PharmacyTheme.BANNER_WARN_FG : PharmacyTheme.BANNER_OK_FG));
        banner.add(icon, BorderLayout.WEST);
        StringBuilder msg = new StringBuilder("<html>");
        if (warn) {
            msg.append("<b>Action required</b><br>");
            if (expired > 0) msg.append(expired).append(" expired batch(es) — remove immediately. ");
            if (critical > 0) msg.append(critical).append(" expiring within 30 days. ");
            if (low > 0) msg.append(low).append(" batch(es) running low.");
        } else {
            msg.append("<b>All clear</b> — inventory is up to date. No immediate actions required.");
        }
        msg.append("</html>");
        JLabel l = new JLabel(msg.toString());
        l.setFont(UiUtil.font(12, Font.PLAIN));
        l.setForeground(warn ? PharmacyTheme.BANNER_WARN_FG : PharmacyTheme.BANNER_OK_FG);
        banner.add(l, BorderLayout.CENTER);
        return banner;
    }

    private JPanel statCard(String label, int value, String icon, Color accent, String desc) {
        JPanel card = UiUtil.card(16);
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel ic = new JLabel(Icons.get(icon, 18, accent));
        ic.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        ic.setOpaque(true);
        ic.setBackground(UiUtil.soft(accent));
        top.add(ic, BorderLayout.WEST);
        JLabel t = new JLabel(label, SwingConstants.RIGHT);
        t.setFont(UiUtil.font(12, Font.PLAIN));
        t.setForeground(PharmacyTheme.TEXT_SECONDARY);
        top.add(t, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JLabel v = new JLabel("0");
        v.setFont(UiUtil.font(34, Font.BOLD));
        v.setForeground(PharmacyTheme.TEXT_PRIMARY);
        card.add(v, BorderLayout.CENTER);
        final int[] shown = {0};
        Timer t2 = new Timer(16, e -> {
            shown[0] = Math.min(value, shown[0] + Math.max(1, value / 22));
            v.setText(String.valueOf(shown[0]));
            if (shown[0] >= value) ((Timer) e.getSource()).stop();
        });
        if (value > 0) { timers.add(t2); t2.start(); } else v.setText("0");

        JLabel d = new JLabel(desc);
        d.setFont(UiUtil.font(11, Font.PLAIN));
        d.setForeground(PharmacyTheme.TEXT_SECONDARY);
        card.add(d, BorderLayout.SOUTH);
        return card;
    }

    private int countByStatus(String status) {
        int count = 0;
        for (Batch b : inventory.getStock()) {
            if (status.equals("expired") && b.isExpired()) count++;
            else if (status.equals("critical") && !b.isExpired() && b.getDaysUntilExpiry() < 30) count++;
            else if (status.equals("warning") && !b.isExpired() && b.getDaysUntilExpiry() >= 30 && b.getDaysUntilExpiry() < 90) count++;
            else if (status.equals("safe") && !b.isExpired() && b.getDaysUntilExpiry() >= 90) count++;
        }
        return count;
    }
}