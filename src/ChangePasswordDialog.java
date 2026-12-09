import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {
    private final JPasswordField current = new JPasswordField();
    private final JPasswordField next = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JLabel error = new JLabel(" ");
    private final StrengthBar strength = new StrengthBar();
    private final JLabel reqLen = req("At least 8 characters");
    private final JLabel reqMix = req("Contains a letter and a number");
    private final JLabel reqMatch = req("Both new fields match");
    private final String username;

    private static JLabel req(String text) {
        JLabel l = new JLabel(text, Icons.get("dot", 8, PharmacyTheme.TEXT_SECONDARY), SwingConstants.LEFT);
        l.setFont(UiUtil.font(12, Font.PLAIN));
        l.setForeground(PharmacyTheme.TEXT_SECONDARY);
        return l;
    }

    public ChangePasswordDialog(Window owner, String username) {
        super(owner, "Change Password", ModalityType.APPLICATION_MODAL);
        this.username = username;
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(PharmacyTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JLabel title = new JLabel("Change password");
        title.setFont(UiUtil.font(19, Font.BOLD));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Signed in as " + username + " (" + Session.getRole() + ")");
        sub.setFont(UiUtil.font(12, Font.PLAIN));
        sub.setForeground(PharmacyTheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(sub);
        root.add(Box.createVerticalStrut(18));

        root.add(fieldBlock("Current password", current));
        root.add(Box.createVerticalStrut(12));
        root.add(fieldBlock("New password", next));
        root.add(Box.createVerticalStrut(12));
        root.add(fieldBlock("Confirm new password", confirm));
        root.add(Box.createVerticalStrut(10));

        JCheckBox show = new JCheckBox("Show passwords");
        show.setFont(UiUtil.font(12, Font.PLAIN));
        show.setForeground(PharmacyTheme.TEXT_SECONDARY);
        show.setOpaque(false);
        show.setAlignmentX(Component.LEFT_ALIGNMENT);
        char echo = next.getEchoChar();
        show.addActionListener(e -> {
            char c = show.isSelected() ? (char) 0 : echo;
            current.setEchoChar(c); next.setEchoChar(c); confirm.setEchoChar(c);
        });
        root.add(show);
        root.add(Box.createVerticalStrut(12));

        strength.setAlignmentX(Component.LEFT_ALIGNMENT);
        strength.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        root.add(strength);
        root.add(Box.createVerticalStrut(10));
        reqLen.setAlignmentX(Component.LEFT_ALIGNMENT);
        reqMix.setAlignmentX(Component.LEFT_ALIGNMENT);
        reqMatch.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(reqLen); root.add(Box.createVerticalStrut(4));
        root.add(reqMix); root.add(Box.createVerticalStrut(4));
        root.add(reqMatch);
        root.add(Box.createVerticalStrut(10));

        error.setFont(UiUtil.font(12, Font.PLAIN));
        error.setForeground(PharmacyTheme.DANGER);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(error);
        root.add(Box.createVerticalStrut(12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton cancel = UiUtil.outline("Cancel", null);
        cancel.setPreferredSize(new Dimension(100, 38));
        cancel.addActionListener(e -> dispose());
        JButton update = UiUtil.primary("Update password", Icons.get("check", 15, PharmacyTheme.TEXT_ON_PRIMARY));
        update.setPreferredSize(new Dimension(170, 38));
        update.addActionListener(e -> submit());
        buttons.add(cancel); buttons.add(update);
        root.add(buttons);

        DocumentListener live = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateLive(); }
            public void removeUpdate(DocumentEvent e) { validateLive(); }
            public void changedUpdate(DocumentEvent e) { validateLive(); }
        };
        next.getDocument().addDocumentListener(live);
        confirm.getDocument().addDocumentListener(live);
        getRootPane().setDefaultButton(update);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setContentPane(root);
        setSize(440, 560);
        setLocationRelativeTo(owner);
        validateLive();
    }

    private JPanel fieldBlock(String label, JPasswordField field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        JLabel l = new JLabel(label);
        l.setFont(UiUtil.font(12, Font.BOLD));
        l.setForeground(PharmacyTheme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setFont(UiUtil.font(14, Font.PLAIN));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(field);
        return p;
    }

    private void setReq(JLabel l, boolean ok, String text) {
        l.setText(text);
        l.setIcon(Icons.get(ok ? "check" : "dot", ok ? 12 : 8, ok ? PharmacyTheme.SAFE : PharmacyTheme.TEXT_SECONDARY));
        l.setForeground(ok ? PharmacyTheme.SAFE : PharmacyTheme.TEXT_SECONDARY);
    }

    private void validateLive() {
        String n = new String(next.getPassword());
        String c = new String(confirm.getPassword());
        setReq(reqLen, n.length() >= 8, "At least 8 characters");
        boolean letter = false, digit = false;
        for (char ch : n.toCharArray()) { if (Character.isLetter(ch)) letter = true; if (Character.isDigit(ch)) digit = true; }
        setReq(reqMix, letter && digit, "Contains a letter and a number");
        setReq(reqMatch, !n.isEmpty() && n.equals(c), "Both new fields match");
        strength.setScore(score(n));
    }

    private int score(String p) {
        if (p.isEmpty()) return 0;
        int s = 0;
        if (p.length() >= 8) s++;
        if (p.length() >= 12) s++;
        boolean letter = false, digit = false, upper = false, lower = false, symbol = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
            if (Character.isUpperCase(c)) upper = true;
            if (Character.isLowerCase(c)) lower = true;
            if (!Character.isLetterOrDigit(c)) symbol = true;
        }
        if (letter && digit) s++;
        if (upper && lower) s++;
        if (symbol) s++;
        return Math.min(4, s);
    }

    private void submit() {
        String cur = new String(current.getPassword());
        String n = new String(next.getPassword());
        String c = new String(confirm.getPassword());
        if (cur.isEmpty()) { error.setText("Enter your current password."); return; }
        String policy = UserManager.validatePassword(n);
        if (policy != null) { error.setText(policy); return; }
        if (n.equals(cur)) { error.setText("New password must be different from the current one."); return; }
        if (!n.equals(c)) { error.setText("New passwords do not match."); return; }
        if (!UserManager.changePassword(username, cur, n)) {
            error.setText("Current password is incorrect.");
            current.setText("");
            current.requestFocusInWindow();
            return;
        }
        Toast.show(getOwner(), "Password updated for " + username, Toast.Kind.OK);
        dispose();
    }

    private static class StrengthBar extends JPanel {
        private int score = 0;
        private final String[] labels = {"", "Weak", "Fair", "Good", "Strong"};
        private final Color[] colors = {null, PharmacyTheme.DANGER, PharmacyTheme.WARNING, PharmacyTheme.INFO, PharmacyTheme.SAFE};
        StrengthBar() { setOpaque(false); }
        void setScore(int s) { score = s; repaint(); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int gap = 5, segW = (getWidth() - 70 - gap * 3) / 4, h = 6, y = 4;
            for (int i = 0; i < 4; i++) {
                g2.setColor(i < score ? colors[score] : PharmacyTheme.BORDER);
                g2.fillRoundRect(i * (segW + gap), y, segW, h, 6, 6);
            }
            g2.setFont(UiUtil.font(11, Font.BOLD));
            g2.setColor(score == 0 ? PharmacyTheme.TEXT_SECONDARY : colors[score]);
            g2.drawString(score == 0 ? "Strength" : labels[score], getWidth() - 52, y + h);
            g2.dispose();
        }
    }
}