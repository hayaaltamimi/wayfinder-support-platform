package wayfinder.util;

import java.awt.*;

public class Theme {
    public static final Color PRIMARY        = new Color(0x2D6A4F);
    public static final Color PRIMARY_DARK   = new Color(0x1B4332);
    public static final Color PRIMARY_LIGHT  = new Color(0x52B788);
    public static final Color PRIMARY_XLIGHT = new Color(0xD1FAE5);
    public static final Color ACCENT         = new Color(0xD4A017);

    public static final Color BG_MAIN         = new Color(0xF4F6F4);
    public static final Color BG_CARD         = new Color(0xFFFFFF);
    public static final Color BG_SIDEBAR      = new Color(0x1B4332);
    public static final Color BG_INPUT        = new Color(0xFAFBFA);

    public static final Color TEXT_PRIMARY   = new Color(0x111827);
    public static final Color TEXT_SECONDARY = new Color(0x6B7280);
    public static final Color TEXT_LIGHT     = new Color(0xFFFFFF);

    public static final Color BORDER       = new Color(0xE5E7EB);
    public static final Color BORDER_FOCUS = new Color(0x52B788);

    public static final Color SUCCESS = new Color(0x059669);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color DANGER  = new Color(0xDC2626);
    public static final Color INFO    = new Color(0x2563EB);

    public static final Color PENDING_BG   = new Color(0xFEF3C7);
    public static final Color PENDING_FG   = new Color(0x92400E);
    public static final Color PUBLISHED_BG = new Color(0xD1FAE5);
    public static final Color PUBLISHED_FG = new Color(0x065F46);
    public static final Color REJECTED_BG  = new Color(0xFEE2E2);
    public static final Color REJECTED_FG  = new Color(0x991B1B);
    public static final Color MODIFIED_BG  = new Color(0xE0E7FF);
    public static final Color MODIFIED_FG  = new Color(0x3730A3);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_LOGO    = new Font("Segoe UI", Font.BOLD,  19);

    public static final int SIDEBAR_WIDTH = 260;
    public static final int CORNER_RADIUS = 12;
    public static final int PADDING       = 16;
    public static final Dimension WINDOW_SIZE = new Dimension(1140, 740);

    public static void applyGlobalDefaults() {
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        javax.swing.UIManager.put("Panel.background",       BG_MAIN);
        javax.swing.UIManager.put("Button.font",            FONT_BODY);
        javax.swing.UIManager.put("Label.font",             FONT_BODY);
        javax.swing.UIManager.put("TextField.font",         FONT_BODY);
        javax.swing.UIManager.put("TextArea.font",          FONT_BODY);
        javax.swing.UIManager.put("ComboBox.font",          FONT_BODY);
        javax.swing.UIManager.put("List.font",              FONT_BODY);
        javax.swing.UIManager.put("TabbedPane.font",        FONT_BOLD);
        javax.swing.UIManager.put("TabbedPane.selected",    BG_CARD);
        javax.swing.UIManager.put("TabbedPane.background",  BG_MAIN);
        javax.swing.UIManager.put("OptionPane.background",  BG_CARD);
        javax.swing.UIManager.put("OptionPane.messageFont", FONT_BODY);
    }
}
