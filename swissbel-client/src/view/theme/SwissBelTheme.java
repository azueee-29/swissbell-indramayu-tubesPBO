package view.theme;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class SwissBelTheme {
    public static final Color BG_CANVAS      = new Color(0xF7, 0xF4, 0xEF);
    public static final Color SURFACE        = Color.WHITE;
    public static final Color SIDEBAR_BG     = new Color(0x11, 0x11, 0x11);
    public static final Color SIDEBAR_HOVER  = new Color(0x23, 0x20, 0x1C);
    public static final Color SIDEBAR_ACTIVE = new Color(0x3A, 0x2E, 0x1E);
    public static final Color ACCENT_GOLD    = new Color(0xB8, 0x8A, 0x44);
    public static final Color TEXT_DARK      = new Color(0x1E, 0x1E, 0x1E);
    public static final Color TEXT_MUTED     = new Color(0x6E, 0x6A, 0x63);
    public static final Color BORDER_SOFT    = new Color(0xE8, 0xE2, 0xD8);

    public static JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 1, 1, 1, BORDER_SOFT),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return p;
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SIDEBAR_BG);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JButton createGoldButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JLabel statusBadge(String status) {
        String text = (status == null || status.isBlank()) ? "-" : status.trim();
        String low = text.toLowerCase();

        Color bg, fg;
        if (low.contains("tersedia") || low.contains("lunas") || low.contains("aktif") || low.contains("selesai")) {
            bg = new Color(0xE6, 0xF4, 0xEA);
            fg = new Color(0x13, 0x73, 0x33);
        } else if (low.contains("terisi") || low.contains("menginap") || low.contains("checkin")) {
            bg = new Color(0xE8, 0xF0, 0xFE);
            fg = new Color(0x19, 0x67, 0xD2);
        } else if (low.contains("dibersihkan") || low.contains("menunggu") || low.contains("pending")) {
            bg = new Color(0xFE, 0xF7, 0xE0);
            fg = new Color(0xB0, 0x60, 0x00);
        } else if (low.contains("maintenance") || low.contains("batal") || low.contains("logout")) {
            bg = new Color(0xFC, 0xE8, 0xE6);
            fg = new Color(0xC5, 0x22, 0x1F);
        } else {
            bg = new Color(0xF1, 0xEF, 0xEA);
            fg = TEXT_DARK;
        }

        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setForeground(fg);
        badge.setOpaque(false);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return badge;
    }
}