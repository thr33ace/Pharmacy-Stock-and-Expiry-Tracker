import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BarChartPanel extends JPanel {
    private final Map<String, Integer> data;
    private final List<String> keys = new ArrayList<>();
    private float progress = 0;
    private Timer anim;
    private int left = 40, slot = 0, chartW = 0;

    public BarChartPanel(Map<String, Integer> data) {
        this.data = data;
        keys.addAll(data.keySet());
        setOpaque(false);
        anim = new Timer(16, e -> {
            progress = Math.min(1, progress + 0.05f);
            if (progress >= 1) anim.stop();
            repaint();
        });
        anim.start();
    }

    public void removeNotify() { if (anim != null) anim.stop(); super.removeNotify(); }

    public String getToolTipText(MouseEvent e) {
        if (slot <= 0 || keys.isEmpty()) return null;
        int i = (e.getX() - left) / slot;
        if (i < 0 || i >= keys.size()) return null;
        String k = keys.get(i);
        return k + " • " + data.get(k) + " units dispensed";
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) {
            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            g2.setFont(UiUtil.font(12, Font.PLAIN));
            g2.drawString("No dispensing data in the last 6 months", 16, getHeight() / 2);
            g2.dispose();
            return;
        }
        int bottom = getHeight() - 28, top = 18, right = getWidth() - 12;
        int chartH = bottom - top;
        chartW = right - left;
        int max = 1;
        for (int v : data.values()) max = Math.max(max, v);
        g2.setFont(UiUtil.font(10, Font.PLAIN));
        for (int i = 0; i <= 4; i++) {
            int y = bottom - (chartH * i / 4);
            g2.setColor(PharmacyTheme.BORDER);
            g2.drawLine(left, y, right, y);
            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            String lbl = String.valueOf(max * i / 4);
            g2.drawString(lbl, left - 6 - g2.getFontMetrics().stringWidth(lbl), y + 4);
        }
        int n = data.size();
        if (n == 0) { g2.dispose(); return; }
        slot = chartW / n;
        int barW = Math.max(12, slot / 2);
        int x = left + (slot - barW) / 2;
        float eased = UiUtil.ease(progress);
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            int h = (int) ((e.getValue() / (double) max) * chartH * eased);
            g2.setColor(PharmacyTheme.PRIMARY);
            g2.fill(new RoundRectangle2D.Double(x, bottom - h, barW, Math.max(h, 1), 6, 6));
            if (progress > 0.6f) {
                g2.setColor(PharmacyTheme.TEXT_PRIMARY);
                g2.setFont(UiUtil.font(11, Font.BOLD));
                String val = String.valueOf(e.getValue());
                g2.drawString(val, x + (barW - g2.getFontMetrics().stringWidth(val)) / 2, bottom - h - 5);
            }
            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            g2.setFont(UiUtil.font(10, Font.PLAIN));
            String key = e.getKey();
            String lbl = key.substring(5) + "/" + key.substring(2, 4);
            g2.drawString(lbl, x + (barW - g2.getFontMetrics().stringWidth(lbl)) / 2, bottom + 16);
            x += slot;
        }
        g2.dispose();
    }
}