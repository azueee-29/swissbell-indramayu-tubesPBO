package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public final class UiTheme {
    public static final Color SIDEBAR_BG      = new Color(0x14, 0x12, 0x10);
    public static final Color SIDEBAR_ACTIVE  = new Color(0x26, 0x22, 0x1E);
    public static final Color SIDEBAR_TEXT    = new Color(0xD6, 0xD1, 0xC7);
    public static final Color GOLD_ACCENT     = new Color(0xD6, 0xB2, 0x5E);

    public static final Color CONTENT_BG      = new Color(0xFB, 0xF8, 0xF3);
    public static final Color CARD_BG         = Color.WHITE;
    public static final Color BORDER_SOFT     = new Color(0xE8, 0xE1, 0xD5);
    public static final Color TEXT_PRIMARY    = new Color(0x1F, 0x1D, 0x1A);
    public static final Color TEXT_MUTED      = new Color(0x6E, 0x67, 0x5F);

    public static final Color BTN_DARK_BG     = new Color(0x19, 0x17, 0x15);
    public static final Color LIVE_BG         = new Color(0xDC, 0xFC, 0xE7);
    public static final Color LIVE_FG         = new Color(0x15, 0x80, 0x3D);

    private UiTheme() {}

    public static JPanel createCardPanel(int pad) {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(pad, pad, pad, pad)
        ));
        return p;
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BTN_DARK_BG);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JLabel createLiveBadge() {
        JLabel lbl = new JLabel("• Status Live");
        lbl.setOpaque(true);
        lbl.setBackground(LIVE_BG);
        lbl.setForeground(LIVE_FG);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }
}