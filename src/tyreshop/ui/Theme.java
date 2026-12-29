package tyreshop.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;

final class Theme {
    static final Color BACKGROUND = new Color(0xF1F5F9);
    static final Color NAVY = new Color(0x111827);
    static final Color BLUE = new Color(0x2563EB);
    static final Color GREEN = new Color(0x15803D);
    static final Color RED = new Color(0xDC2626);
    static final Color AMBER = new Color(0xB45309);
    static final Color ORANGE = new Color(0xF97316);
    static final Color ROW_ALT = new Color(0xE2E8F0);
    static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 18);

    static JButton button(String text, Color colour) {
        JButton b = new JButton(text);
        b.setBackground(colour);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private Theme() { }
}
