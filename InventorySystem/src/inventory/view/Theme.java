package inventory.view;

import inventory.model.Product;
import java.awt.Color;
import java.awt.Font;

/** One place for the whole design system: colours, type scale and number formats. */
public final class Theme {
    private Theme() {}

    public static final Color PRIMARY      = new Color(0x7B45E8);
    public static final Color PRIMARY_DARK = new Color(0x5F2FC9);
    public static final Color PRIMARY_SOFT = new Color(0xEFE8FD);
    public static final Color PRIMARY_LIGHT= new Color(0xCDB9F6);
    public static final Color BG           = new Color(0xF6F4FD);
    public static final Color CARD         = Color.WHITE;
    public static final Color TEXT         = new Color(0x1F2033);
    public static final Color MUTED        = new Color(0x7A7F93);
    public static final Color BORDER       = new Color(0xE8E5F3);

    public static final Color GREEN = new Color(0x16A34A), GREEN_BG = new Color(0xDCFCE7);
    public static final Color AMBER = new Color(0xB45309), AMBER_BG = new Color(0xFEF3C7);
    public static final Color RED   = new Color(0xDC2626), RED_BG   = new Color(0xFEE2E2);

    private static final String FAMILY = "Segoe UI";
    public static final Font H1    = new Font(FAMILY, Font.BOLD, 24);
    public static final Font H2    = new Font(FAMILY, Font.BOLD, 16);
    public static final Font BODY  = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BOLD  = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font TINY_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font BIG   = new Font(FAMILY, Font.BOLD, 28);

    public static Color statusFg(Product.Status s) {
        return s == Product.Status.HEALTHY ? GREEN : s == Product.Status.LOW ? AMBER : RED;
    }
    public static Color statusBg(Product.Status s) {
        return s == Product.Status.HEALTHY ? GREEN_BG : s == Product.Status.LOW ? AMBER_BG : RED_BG;
    }

    public static String money(double v) { return String.format("Rs. %,.2f", v); }
}
