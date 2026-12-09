import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import java.awt.*;

public class PharmacyTheme {
    private static boolean dark = false;

    public static Color PRIMARY, PRIMARY_DARK, PRIMARY_LIGHT, BACKGROUND, SURFACE, SURFACE_HOVER,
            TEXT_PRIMARY, TEXT_SECONDARY, TEXT_ON_PRIMARY, SAFE, WARNING, CRITICAL, DANGER, BORDER, SHADOW,
            BANNER_WARN_BG, BANNER_WARN_FG, BANNER_OK_BG, BANNER_OK_FG,
            INFO, SIDEBAR_TOP, SIDEBAR_BOTTOM, SIDEBAR_HOVER, SIDEBAR_ACTIVE, SIDEBAR_TEXT, SIDEBAR_MUTED;

    static { loadLight(); }

    private static void loadLight() {
        PRIMARY = new Color(12, 110, 122);
        PRIMARY_DARK = new Color(8, 74, 84);
        PRIMARY_LIGHT = new Color(150, 210, 214);
        BACKGROUND = new Color(243, 246, 248);
        SURFACE = Color.WHITE;
        SURFACE_HOVER = new Color(240, 244, 246);
        TEXT_PRIMARY = new Color(24, 44, 60);
        TEXT_SECONDARY = new Color(104, 116, 128);
        TEXT_ON_PRIMARY = Color.WHITE;
        SAFE = new Color(38, 152, 102);
        WARNING = new Color(224, 148, 38);
        CRITICAL = new Color(222, 100, 58);
        DANGER = new Color(198, 44, 44);
        INFO = new Color(42, 106, 196);
        BORDER = new Color(220, 227, 232);
        SHADOW = new Color(20, 40, 50, 18);
        BANNER_WARN_BG = new Color(255, 244, 226);
        BANNER_WARN_FG = new Color(120, 70, 8);
        BANNER_OK_BG = new Color(231, 245, 236);
        BANNER_OK_FG = new Color(22, 96, 52);
        SIDEBAR_TOP = new Color(10, 62, 72);
        SIDEBAR_BOTTOM = new Color(6, 38, 46);
        SIDEBAR_HOVER = new Color(22, 84, 95);
        SIDEBAR_ACTIVE = new Color(18, 118, 130);
        SIDEBAR_TEXT = new Color(235, 244, 246);
        SIDEBAR_MUTED = new Color(140, 168, 176);
    }

    private static void loadDark() {
        PRIMARY = new Color(46, 150, 162);
        PRIMARY_DARK = new Color(16, 44, 52);
        PRIMARY_LIGHT = new Color(70, 130, 140);
        BACKGROUND = new Color(22, 27, 32);
        SURFACE = new Color(31, 37, 43);
        SURFACE_HOVER = new Color(38, 45, 52);
        TEXT_PRIMARY = new Color(228, 235, 240);
        TEXT_SECONDARY = new Color(146, 158, 168);
        TEXT_ON_PRIMARY = Color.WHITE;
        SAFE = new Color(88, 196, 144);
        WARNING = new Color(238, 170, 70);
        CRITICAL = new Color(235, 120, 78);
        DANGER = new Color(232, 84, 84);
        INFO = new Color(96, 156, 235);
        BORDER = new Color(52, 61, 70);
        SHADOW = new Color(0, 0, 0, 70);
        BANNER_WARN_BG = new Color(62, 48, 26);
        BANNER_WARN_FG = new Color(255, 206, 130);
        BANNER_OK_BG = new Color(26, 52, 38);
        BANNER_OK_FG = new Color(140, 220, 170);
        SIDEBAR_TOP = new Color(14, 36, 44);
        SIDEBAR_BOTTOM = new Color(9, 24, 30);
        SIDEBAR_HOVER = new Color(26, 54, 64);
        SIDEBAR_ACTIVE = new Color(24, 96, 108);
        SIDEBAR_TEXT = new Color(226, 238, 241);
        SIDEBAR_MUTED = new Color(120, 146, 155);
    }

    public static boolean isDark() { return dark; }

    public static void setDark(boolean d) {
        dark = d;
        if (d) loadDark(); else loadLight();
        apply();
    }

    public static void apply() {
        try {
            if (dark) FlatDarkLaf.setup(); else FlatLightLaf.setup();
            UIManager.put("Panel.background", BACKGROUND);
            UIManager.put("Label.foreground", TEXT_PRIMARY);
            UIManager.put("Button.background", PRIMARY);
            UIManager.put("Button.foreground", TEXT_ON_PRIMARY);
            UIManager.put("Button.hoverBackground", PRIMARY_DARK);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", PRIMARY_LIGHT);
            UIManager.put("Table.background", SURFACE);
            UIManager.put("Table.foreground", TEXT_PRIMARY);
            UIManager.put("TableHeader.background", SURFACE);
            UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
            UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("TextArea.background", SURFACE);
            UIManager.put("TextArea.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.background", SURFACE);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);
            UIManager.put("PasswordField.background", SURFACE);
            UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.background", SURFACE);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("Spinner.background", SURFACE);
            UIManager.put("ScrollPane.background", BACKGROUND);
            UIManager.put("Viewport.background", BACKGROUND);
            UIManager.put("OptionPane.background", BACKGROUND);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.track", BACKGROUND);
            UIManager.put("ScrollBar.thumb", BORDER);
            UIManager.put("ScrollBar.hoverThumbColor", TEXT_SECONDARY);
            UIManager.put("ScrollBar.thumbArc", 8);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception e) { e.printStackTrace(); }
    }
}