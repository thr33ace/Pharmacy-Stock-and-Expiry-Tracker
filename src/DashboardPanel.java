import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private InventoryManager inventory;

    public DashboardPanel(InventoryManager inventory) {
        this.inventory = inventory;
        buildUI();
    }

    public void refreshUI() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 24));
        setBackground(PharmacyTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Overview of your pharmacy inventory - " + LocalDate.now());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(PharmacyTheme.TEXT_SECONDARY);
        header.add(subtitle, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
        centerWrapper.setOpaque(false);

        centerWrapper.add(createStatusBanner());
        centerWrapper.add(Box.createVerticalStrut(24));

        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsGrid.setOpaque(false);
        cardsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardsGrid.add(createStatCard("Total Batches",
                String.valueOf(inventory.getStock().size()), "B", PharmacyTheme.PRIMARY, "All tracked batches"));
        cardsGrid.add(createStatCard("Safe Stock",
                String.valueOf(countByStatus("safe")), "S", PharmacyTheme.SAFE, "> 90 days until expiry"));
        cardsGrid.add(createStatCard("Expiring Soon",
                String.valueOf(countByStatus("critical") + countByStatus("warning")), "W", PharmacyTheme.WARNING, "< 90 days until expiry"));
        cardsGrid.add(createStatCard("Low Stock Alert",
                String.valueOf(inventory.getLowStockCount()), "L", PharmacyTheme.CRITICAL, "< 10 units remaining"));
        centerWrapper.add(cardsGrid);

        centerWrapper.add(Box.createVerticalStrut(24));
        centerWrapper.add(createChart());
        centerWrapper.add(Box.createVerticalStrut(24));
        JLabel barTitle = new JLabel("Units dispensed - last 6 months");
        barTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        barTitle.setForeground(PharmacyTheme.TEXT_PRIMARY);
        barTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerWrapper.add(barTitle);
        centerWrapper.add(Box.createVerticalStrut(8));
        centerWrapper.add(createBarChart());

        JScrollPane scroll = new JScrollPane(centerWrapper);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private PieChartPanel createChart() {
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

        PieChartPanel chart = new PieChartPanel(data, colors);
        chart.setPreferredSize(new Dimension(400, 200));
        chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        chart.setMinimumSize(new Dimension(400, 200));
        chart.setAlignmentX(Component.LEFT_ALIGNMENT);
        return chart;
    }

    private JPanel createStatusBanner() {
        int expired = countByStatus("expired");
        int critical = countByStatus("critical");
        int lowStock = inventory.getLowStockCount();

        JPanel banner = new JPanel(new BorderLayout());
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        if (expired > 0 || critical > 0 || lowStock > 0) {
            banner.setBackground(PharmacyTheme.BANNER_WARN_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PharmacyTheme.WARNING, 1),
                    BorderFactory.createEmptyBorder(16, 20, 16, 20)));
            StringBuilder msg = new StringBuilder("<html><b>Action Required:</b><br>");
            if (expired > 0) msg.append("- ").append(expired).append(" expired batches detected. Remove immediately.<br>");
            if (critical > 0) msg.append("- ").append(critical).append(" batches expiring in less than 30 days.<br>");
            if (lowStock > 0) msg.append("- ").append(lowStock).append(" items are running low on stock.");
            msg.append("</html>");
            JLabel msgLabel = new JLabel(msg.toString());
            msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            msgLabel.setForeground(PharmacyTheme.BANNER_WARN_FG);
            banner.add(msgLabel, BorderLayout.CENTER);
        } else {
            banner.setBackground(PharmacyTheme.BANNER_OK_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PharmacyTheme.SAFE, 1),
                    BorderFactory.createEmptyBorder(16, 20, 16, 20)));
            JLabel msgLabel = new JLabel("<html><b>All Clear:</b> Inventory is up to date. No immediate actions required.</html>");
            msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            msgLabel.setForeground(PharmacyTheme.BANNER_OK_FG);
            banner.add(msgLabel, BorderLayout.CENTER);
        }
        return banner;
    }

    private JPanel createStatCard(String label, String value, String icon, Color accent, String description) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(PharmacyTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        iconLabel.setForeground(accent);
        top.add(iconLabel, BorderLayout.WEST);
        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(PharmacyTheme.TEXT_SECONDARY);
        top.add(titleLabel, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        valueLabel.setForeground(PharmacyTheme.TEXT_PRIMARY);
        card.add(valueLabel, BorderLayout.CENTER);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(PharmacyTheme.TEXT_SECONDARY);
        card.add(descLabel, BorderLayout.SOUTH);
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

    private BarChartPanel createBarChart() {
        BarChartPanel bar = new BarChartPanel(inventory.getMonthlyDispensed());
        bar.setPreferredSize(new Dimension(400, 220));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        bar.setMinimumSize(new Dimension(400, 220));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        return bar;
    }
}