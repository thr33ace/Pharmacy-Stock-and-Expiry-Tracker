import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.Map;

public class PieChartPanel extends JPanel {
    private final Map<String, Integer> data;
    private final Map<String, Color> colors;
    private float progress = 0;
    private Timer anim;

    public PieChartPanel(Map<String, Integer> data, Map<String, Color> colors) {
        this.data = data;
        this.colors = colors;
        setOpaque(false);
        anim = new Timer(16, e -> {
            progress = Math.min(1, progress + 0.045f);
            if (progress >= 1) anim.stop();
            repaint();
        });
        anim.start();
    }

    public void removeNotify() { if (anim != null) anim.stop(); super.removeNotify(); }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) {
            g2.setColor(PharmacyTheme.TEXT_SECONDARY);
            g2.setFont(UiUtil.font(12, Font.PLAIN));
            g2.drawString("No stock data yet", 16, getHeight() / 2);
            g2.dispose();
            return;
        }
        int diameter = Math.max(60, Math.min(getWidth() - 150, getHeight() - 16));
        int x = 8, y = (getHeight() - diameter) / 2;
        double angle = 0;
        float eased = UiUtil.ease(progress);
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            double sweep = (e.getValue() / (double) total) * 360 * eased;
            g2.setColor(colors.get(e.getKey()));
            g2.fill(new Arc2D.Double(x, y, diameter, diameter, angle, sweep, Arc2D.PIE));
            angle += (e.getValue() / (double) total) * 360;
        }
        int hole = (int) (diameter * 0.58);
        g2.setColor(PharmacyTheme.SURFACE);
        g2.fill(new Ellipse2D.Double(x + (diameter - hole) / 2.0, y + (diameter - hole) / 2.0, hole, hole));
        g2.setColor(PharmacyTheme.TEXT_PRIMARY);
        g2.setFont(UiUtil.font(20, Font.BOLD));
        String t = String.valueOf(total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(t, x + (diameter - fm.stringWidth(t)) / 2, y + diameter / 2 + 2);
        g2.setFont(UiUtil.font(10, Font.PLAIN));
        g2.setColor(PharmacyTheme.TEXT_SECONDARY);
        String sub = "batches";
        g2.drawString(sub, x + (diameter - g2.getFontMetrics().stringWidth(sub)) / 2, y + diameter / 2 + 16);

        int lx = x + diameter + 18, ly = y + 8;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            g2.setColor(colors.get(e.getKey()));
            g2.fillRoundRect(lx, ly, 10, 10, 4, 4);
            g2.setColor(PharmacyTheme.TEXT_PRIMARY);
            g2.setFont(UiUtil.font(12, Font.PLAIN));
            int pct = Math.round(100f * e.getValue() / total);
            g2.drawString(e.getKey() + "  " + e.getValue() + " (" + pct + "%)", lx + 16, ly + 10);
            ly += 22;
        }
        g2.dispose();
    }
}