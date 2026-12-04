import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class BarChartPanel extends JPanel {
    private final Map<String, Integer> data;

    public BarChartPanel(Map<String, Integer> data) {
        this.data = data;
        setBackground(PharmacyTheme.SURFACE);
        setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 40, bottom = getHeight() - 30, top = 20, right = getWidth() - 20;
        int chartH = bottom - top;
        int chartW = right - left;
        int max = 1;
        for (int v : data.values()) max = Math.max(max, v);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int i = 0; i <= 4; i++) {
            int y = bottom - (chartH * i / 4);
            g2.setColor(PharmacyTheme.BORDER);
            g2.drawLine(left, y, right, y);
            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            String lbl = String.valueOf(max * i / 4);
            g2.drawString(lbl, left - 8 - g2.getFontMetrics().stringWidth(lbl), y + 4);
        }

        int n = data.size();
        if (n == 0) return;
        int slot = chartW / n;
        int barW = Math.max(10, slot / 2);
        int x = left + (slot - barW) / 2;

        for (Map.Entry<String, Integer> e : data.entrySet()) {
            int h = (int) ((e.getValue() / (double) max) * chartH);
            g2.setColor(PharmacyTheme.PRIMARY);
            g2.fillRect(x, bottom - h, barW, h);

            g2.setColor(PharmacyTheme.TEXT_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String val = String.valueOf(e.getValue());
            g2.drawString(val, x + (barW - g2.getFontMetrics().stringWidth(val)) / 2, bottom - h - 5);

            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String key = e.getKey();
            String lbl = key.substring(5) + "/" + key.substring(2, 4);
            g2.drawString(lbl, x + (barW - g2.getFontMetrics().stringWidth(lbl)) / 2, bottom + 16);
            x += slot;
        }
    }
}