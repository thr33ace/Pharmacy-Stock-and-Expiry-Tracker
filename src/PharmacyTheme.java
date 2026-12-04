import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import java.awt.*;

public class PharmacyTheme {
    private static boolean dark = false;

    public static Color PRIMARY, PRIMARY_DARK, PRIMARY_LIGHT, BACKGROUND, SURFACE, SURFACE_HOVER,
            TEXT_PRIMARY, TEXT_SECONDARY, TEXT_ON_PRIMARY, SAFE, WARNING, CRITICAL, DANGER, BORDER, SHADOW,
            BANNER_WARN_BG, BANNER_WARN_FG, BANNER_OK_BG, BANNER_OK_FG;

    static { loadLight(); }

    private static void loadLight() {
        PRIMARY = new Color(10, 110, 124);
        PRIMARY_DARK = new Color(7, 82, 92);
        PRIMARY_LIGHT = new Color(168, 218, 220);
        BACKGROUND = new Color(248, 249, 250);
        SURFACE = Color.WHITE;
        SURFACE_HOVER = new Color(241, 243, 245);
        TEXT_PRIMARY = new Color(29, 53, 87);
        TEXT_SECONDARY = new Color(108, 117, 125);
        TEXT_ON_PRIMARY = Color.WHITE;
        SAFE = new Color(82, 183, 136);
        WARNING = new Color(244, 162, 97);
        CRITICAL = new Color(231, 111, 81);
        DANGER = new Color(214, 40, 40);
        BORDER = new Color(222, 226, 230);
        SHADOW = new Color(0, 0, 0, 20);
        BANNER_WARN_BG = new Color(255, 243, 224);
        BANNER_WARN_FG = new Color(102, 60, 0);
        BANNER_OK_BG = new Color(232, 245, 233);
        BANNER_OK_FG = new Color(27, 94, 32);
    }

    private static void loadDark() {
        PRIMARY = new Color(38, 140, 155);
        PRIMARY_DARK = new Color(13, 35, 40);
        PRIMARY_LIGHT = new Color(70, 130, 140);
        BACKGROUND = new Color(24, 28, 32);
        SURFACE = new Color(32, 37, 42);
        SURFACE_HOVER = new Color(40, 46, 52);
        TEXT_PRIMARY = new Color(230, 235, 240);
        TEXT_SECONDARY = new Color(150, 158, 166);
        TEXT_ON_PRIMARY = Color.WHITE;
        SAFE = new Color(102, 203, 156);
        WARNING = new Color(244, 162, 97);
        CRITICAL = new Color(231, 111, 81);
        DANGER = new Color(239, 83, 80);
        BORDER = new Color(55, 62, 70);
        SHADOW = new Color(0, 0, 0, 80);
        BANNER_WARN_BG = new Color(62, 48, 28);
        BANNER_WARN_FG = new Color(255, 204, 128);
        BANNER_OK_BG = new Color(28, 52, 38);
        BANNER_OK_FG = new Color(140, 220, 170);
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

            UIManager.put("Background", BACKGROUND);
            UIManager.put("Panel.background", BACKGROUND);
            UIManager.put("Component.background", BACKGROUND);
            UIManager.put("TextForeground", TEXT_PRIMARY);
            UIManager.put("Label.foreground", TEXT_PRIMARY);

            UIManager.put("Button.background", PRIMARY);
            UIManager.put("Button.foreground", TEXT_ON_PRIMARY);
            UIManager.put("Button.hoverBackground", PRIMARY_DARK);
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);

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
            UIManager.put("ComboBox.background", SURFACE);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ScrollPane.background", BACKGROUND);
            UIManager.put("Viewport.background", BACKGROUND);
            UIManager.put("OptionPane.background", BACKGROUND);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}