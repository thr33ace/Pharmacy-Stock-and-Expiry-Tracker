import javax.swing.*;
import java.awt.*;

public class Toast {
    public enum Kind { OK, WARN, ERROR, INFO }
    private static JWindow active;

    public static void show(Window owner, String msg, Kind kind) { show(owner, msg, kind, null, null); }

    public static void show(Window owner, String msg, Kind kind, String actionLabel, Runnable action) {
        if (owner == null) return;
        if (active != null) { active.dispose(); active = null; }
        Color accent = kind == Kind.OK ? PharmacyTheme.SAFE : kind == Kind.WARN ? PharmacyTheme.WARNING
                : kind == Kind.ERROR ? PharmacyTheme.DANGER : PharmacyTheme.INFO;
        String icon = kind == Kind.OK ? "check" : kind == Kind.ERROR ? "x" : "warn";

        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(PharmacyTheme.SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JPanel strip = new JPanel();
        strip.setPreferredSize(new Dimension(4, 0));
        strip.setBackground(accent);
        p.add(strip, BorderLayout.WEST);
        JLabel l = new JLabel(msg, Icons.get(icon, 16, accent), SwingConstants.LEFT);
        l.setFont(UiUtil.font(13, Font.PLAIN));
        l.setForeground(PharmacyTheme.TEXT_PRIMARY);
        p.add(l, BorderLayout.CENTER);
        if (actionLabel != null && action != null) {
            JButton a = new JButton(actionLabel);
            a.setFont(UiUtil.font(12, Font.BOLD));
            a.setForeground(PharmacyTheme.PRIMARY);
            a.setContentAreaFilled(false);
            a.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 2));
            a.setFocusPainted(false);
            a.addActionListener(e -> { action.run(); if (active != null) { active.dispose(); active = null; } });
            p.add(a, BorderLayout.EAST);
        }

        JWindow w = new JWindow(owner);
        w.setFocusableWindowState(false);
        w.setContentPane(p);
        w.pack();
        w.setLocation(owner.getX() + owner.getWidth() - w.getWidth() - 28,
                owner.getY() + owner.getHeight() - w.getHeight() - 56);
        try { w.setOpacity(0f); } catch (Exception ignored) {}
        w.setVisible(true);
        active = w;

        final float[] o = {0};
        Timer in = new Timer(16, e -> {
            o[0] = Math.min(1, o[0] + 0.12f);
            try { w.setOpacity(o[0]); } catch (Exception ignored) {}
            if (o[0] >= 1) ((Timer) e.getSource()).stop();
        });
        in.start();
        int hold = actionLabel != null ? 6000 : 3200;
        Timer out = new Timer(hold, e -> {
            Timer fade = new Timer(16, ev -> {
                o[0] = Math.max(0, o[0] - 0.1f);
                try { w.setOpacity(o[0]); } catch (Exception ignored) {}
                if (o[0] <= 0) { ((Timer) ev.getSource()).stop(); w.dispose(); if (active == w) active = null; }
            });
            fade.start();
        });
        out.setRepeats(false);
        out.start();
    }
}