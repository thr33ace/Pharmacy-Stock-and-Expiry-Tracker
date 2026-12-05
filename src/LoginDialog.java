import javax.swing.*;
import java.awt.*;

public class LoginDialog {
    public static boolean show() {
        UserManager.load();
        JTextField user = new JTextField(16);
        JPasswordField pass = new JPasswordField(16);
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel("Username:")); panel.add(user);
        panel.add(new JLabel("Password:")); panel.add(pass);

        while (true) {
            int ok = JOptionPane.showConfirmDialog(null, panel, "MediStock Sign In",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return false;
            String role = UserManager.authenticate(user.getText().trim(), new String(pass.getPassword()));
            if (role != null) { Session.set(user.getText().trim(), role); return true; }
            JOptionPane.showMessageDialog(null, "Invalid username or password.",
                    "Sign In Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}