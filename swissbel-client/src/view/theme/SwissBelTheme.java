package view.theme;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SwissBelTheme {
    
    public static final Color SIDEBAR_BG     = new Color(17, 17, 17);
    public static final Color SIDEBAR_ACTIVE = new Color(36, 33, 25);
    public static final Color PAGE_BG        = new Color(250, 247, 242);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color SUMMARY_BG     = new Color(247, 240, 232);
    public static final Color BORDER_LIGHT   = new Color(230, 222, 210);

    public static final Color GOLD           = new Color(184, 146, 70);
    public static final Color GOLD_TEXT      = new Color(156, 118, 38);
    public static final Color DARK_BTN       = new Color(22, 20, 15);
    public static final Color TEXT_PRIMARY   = new Color(28, 25, 20);
    public static final Color TEXT_MUTED     = new Color(115, 108, 98);

   
    public static final Color BG_CANVAS      = PAGE_BG;
    public static final Color TEXT_DARK      = TEXT_PRIMARY;
    public static final Color ACCENT_GOLD    = GOLD;

    public static final Color GREEN_BG       = new Color(220, 247, 228);
    public static final Color GREEN_TEXT     = new Color(22, 128, 60);
    public static final Color YELLOW_BG      = new Color(254, 243, 199);
    public static final Color YELLOW_TEXT    = new Color(146, 94, 10);
    public static final Color RED_BG         = new Color(254, 226, 226);
    public static final Color RED_TEXT       = new Color(185, 28, 28);
    public static final Color GRAY_BG        = new Color(238, 236, 232);
    public static final Color GRAY_TEXT      = new Color(90, 85, 78);

    public static final Font FONT_TITLE      = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE   = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_BODY       = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD  = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("SansSerif", Font.PLAIN, 11);

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(fg);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
        return lbl;
    }

    public static JLabel statusBadge(String status) {
        String s = status == null ? "" : status.trim();
        if (s.equalsIgnoreCase("LUNAS") || s.equalsIgnoreCase("TERSEDIA") || s.equalsIgnoreCase("AKTIF")) {
            return createBadge(s, GREEN_BG, GREEN_TEXT);
        }
        if (s.equalsIgnoreCase("DP") || s.equalsIgnoreCase("MENUNGGU") || s.equalsIgnoreCase("MAINTENANCE")) {
            return createBadge(s, YELLOW_BG, YELLOW_TEXT);
        }
        if (s.equalsIgnoreCase("BATAL") || s.equalsIgnoreCase("DIBATALKAN")) {
            return createBadge(s, RED_BG, RED_TEXT);
        }
        return createBadge(s.isEmpty() ? "-" : s, GRAY_BG, GRAY_TEXT);
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DARK_BTN);
        btn.setForeground(new Color(235, 200, 115));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DARK_BTN, 1, true),
            new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }
    
    public static JButton createGoldButton(String text) {
        JButton btn = createPrimaryButton(text);
        btn.setBackground(GOLD);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD, 1, true),
            new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    public static JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }
}