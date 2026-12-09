import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiUtil {
    private UiUtil() {}

    public static Font font(int size, int style) { return new Font("Segoe UI", style, size); }

    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color soft(Color c) { return mix(c, PharmacyTheme.SURFACE, 0.86f); }
    public static float ease(float t) { return 1 - (float) Math.pow(1 - t, 3); }

    public static JButton primary(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        b.setFont(font(13, Font.BOLD));
        b.setBackground(PharmacyTheme.PRIMARY);
        b.setForeground(PharmacyTheme.TEXT_ON_PRIMARY);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(150, 38));
        return b;
    }

    public static JButton outline(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        b.setFont(font(13, Font.BOLD));
        b.setBackground(PharmacyTheme.SURFACE);
        b.setForeground(PharmacyTheme.TEXT_PRIMARY);
        b.setBorder(BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1, true));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(140, 38));
        return b;
    }

    public static JButton danger(String text, Icon icon) {
        JButton b = outline(text, icon);
        b.setForeground(PharmacyTheme.DANGER);
        b.setBorder(BorderFactory.createLineBorder(mix(PharmacyTheme.DANGER, PharmacyTheme.SURFACE, 0.5f), 1, true));
        return b;
    }

    public static JPanel card(int pad) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PharmacyTheme.SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PharmacyTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(pad, pad, pad, pad)));
        return p;
    }

    public static JPanel header(String title, String subtitle, JComponent... actions) {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(font(24, Font.BOLD));
        t.setForeground(PharmacyTheme.TEXT_PRIMARY);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(t);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(font(12, Font.PLAIN));
            s.setForeground(PharmacyTheme.TEXT_SECONDARY);
            s.setAlignmentX(Component.LEFT_ALIGNMENT);
            left.add(Box.createVerticalStrut(3));
            left.add(s);
        }
        h.add(left, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        for (JComponent a : actions) right.add(a);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    public static JLabel chip(String text, Color fg, Color bg) {
        JLabel l = new JLabel(text);
        l.setFont(font(11, Font.BOLD));
        l.setForeground(fg);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        return l;
    }

    public static void placeholder(JTextField f, String s) {
        f.putClientProperty("JTextField.placeholderText", s);
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] p = name.trim().split("\\s+");
        String s = p[0].substring(0, 1);
        if (p.length > 1) s += p[p.length - 1].substring(0, 1);
        return s.toUpperCase();
    }

    public static void hover(JComponent c, Color base, Color target) {
        final float[] p = {0};
        final Timer[] t = {null};
        c.addMouseListener(new MouseAdapter() {
            private void anim(int dir) {
                if (t[0] != null) t[0].stop();
                t[0] = new Timer(15, e -> {
                    p[0] = Math.max(0, Math.min(1, p[0] + dir * 0.22f));
                    c.setBackground(mix(base, target, ease(p[0])));
                    if (p[0] == 0 || p[0] == 1) t[0].stop();
                });
                t[0].start();
            }
            public void mouseEntered(MouseEvent e) { anim(1); }
            public void mouseExited(MouseEvent e) { anim(0); }
        });
    }
}