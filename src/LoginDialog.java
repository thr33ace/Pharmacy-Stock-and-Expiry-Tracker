import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class LoginDialog {
    public static boolean show() {
        UserManager.load();
        final boolean[] ok = {false};

        JDialog d = new JDialog((Frame) null, "MediStock — Sign In", true);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PharmacyTheme.SURFACE);

        JPanel brand = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, PharmacyTheme.SIDEBAR_TOP, 0, getHeight(), PharmacyTheme.SIDEBAR_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(250, 0));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(36, 28, 28, 28));
        JLabel mark = new JLabel(Icons.get("pill", 34, PharmacyTheme.PRIMARY_LIGHT));
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(mark);
        brand.add(Box.createVerticalStrut(16));
        JLabel name = new JLabel("MediStock");
        name.setFont(UiUtil.font(26, Font.BOLD));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(name);
        brand.add(Box.createVerticalStrut(6));
        JLabel tag = new JLabel("<html>Pharmacy stock &amp; expiry control.<br>Batch-level. FEFO. Offline.</html>");
        tag.setFont(UiUtil.font(12, Font.PLAIN));
        tag.setForeground(PharmacyTheme.SIDEBAR_MUTED);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(tag);
        brand.add(Box.createVerticalGlue());
        JLabel ver = new JLabel("v1.1 • Student Project");
        ver.setFont(UiUtil.font(11, Font.PLAIN));
        ver.setForeground(PharmacyTheme.SIDEBAR_MUTED);
        ver.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(ver);
        root.add(brand, BorderLayout.WEST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(PharmacyTheme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(36, 32, 28, 32));
        JLabel title = new JLabel("Welcome back");
        title.setFont(UiUtil.font(20, Font.BOLD));
        title.setForeground(PharmacyTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Sign in to continue");
        sub.setFont(UiUtil.font(12, Font.PLAIN));
        sub.setForeground(PharmacyTheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(22));

        JLabel uLab = new JLabel("Username");
        uLab.setFont(UiUtil.font(12, Font.BOLD));
        uLab.setForeground(PharmacyTheme.TEXT_SECONDARY);
        uLab.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(uLab);
        form.add(Box.createVerticalStrut(5));
        JTextField user = new JTextField();
        user.setFont(UiUtil.font(14, Font.PLAIN));
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        user.setAlignmentX(Component.LEFT_ALIGNMENT);
        UiUtil.placeholder(user, "e.g. manager");
        form.add(user);
        form.add(Box.createVerticalStrut(14));

        JLabel pLab = new JLabel("Password");
        pLab.setFont(UiUtil.font(12, Font.BOLD));
        pLab.setForeground(PharmacyTheme.TEXT_SECONDARY);
        pLab.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(pLab);
        form.add(Box.createVerticalStrut(5));
        JPasswordField pass = new JPasswordField();
        pass.setFont(UiUtil.font(14, Font.PLAIN));
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pass.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(pass);
        form.add(Box.createVerticalStrut(8));

        JCheckBox showPw = new JCheckBox("Show password");
        showPw.setFont(UiUtil.font(12, Font.PLAIN));
        showPw.setForeground(PharmacyTheme.TEXT_SECONDARY);
        showPw.setOpaque(false);
        showPw.setAlignmentX(Component.LEFT_ALIGNMENT);
        char echo = pass.getEchoChar();
        showPw.addActionListener(e -> pass.setEchoChar(showPw.isSelected() ? (char) 0 : echo));
        form.add(showPw);
        form.add(Box.createVerticalStrut(10));

        JLabel error = new JLabel(" ");
        error.setFont(UiUtil.font(12, Font.PLAIN));
        error.setForeground(PharmacyTheme.DANGER);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(error);
        form.add(Box.createVerticalStrut(8));

        JButton signIn = UiUtil.primary("Sign in", Icons.get("lock", 15, PharmacyTheme.TEXT_ON_PRIMARY));
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(signIn);
        root.add(form, BorderLayout.CENTER);

        Runnable attempt = () -> {
            String u = user.getText().trim();
            String role = UserManager.authenticate(u, new String(pass.getPassword()));
            if (role != null) { Session.set(u, role); ok[0] = true; d.dispose(); }
            else {
                error.setText("Invalid username or password.");
                pass.setText("");
                pass.requestFocusInWindow();
            }
        };
        signIn.addActionListener(e -> attempt.run());
        pass.addActionListener(e -> attempt.run());
        user.addActionListener(e -> pass.requestFocusInWindow());
        d.getRootPane().setDefaultButton(signIn);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        d.setContentPane(root);
        d.setSize(640, 380);
        d.setLocationRelativeTo(null);
        d.setVisible(true);
        return ok[0];
    }
}