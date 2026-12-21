package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Consumer<String> onNavigate;
    private String activeKey;

    public SidebarPanel(String userName, String role, Consumer<String> onNavigate, Runnable onLogout) {
        this.onNavigate = onNavigate;

        setLayout(new BorderLayout());
        setBackground(UiTheme.SIDEBAR_BG);
        setPreferredSize(new Dimension(235, 0));
        setMinimumSize(new Dimension(235, 0));
        setMaximumSize(new Dimension(235, Integer.MAX_VALUE));

        // Brand Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(22, 20, 20, 20));

        JLabel brand = new JLabel("Swiss-Belinn");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel sub = new JLabel("Indramayu · " + role);
        sub.setForeground(new Color(0x9C, 0x95, 0x8B));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        header.add(brand);
        header.add(Box.createVerticalStrut(2));
        header.add(sub);
        add(header, BorderLayout.NORTH);

        // Nav Items
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(4, 12, 12, 12));

        String[][] items = {
            {"dashboard", "Dashboard"},
            {"kamar", "Manajemen Kamar"},
            {"tamu", "Manajemen Tamu"},
            {"reservasi", "Reservasi"},
            {"pembayaran", "Pembayaran"},
            {"laporan", "Laporan"},
            {"akun", "Akun & Sesi"}
        };

        for (String[] item : items) {
            JButton btn = createNavButton(item[0], item[1]);
            navButtons.put(item[0], btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(4));
        }

        JScrollPane navScroll = new JScrollPane(navList);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(navScroll, BorderLayout.CENTER);

        // Footer Session
        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2B, 0x27, 0x23)),
            new EmptyBorder(14, 16, 16, 16)
        ));

        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setOpaque(false);

        String initials = buildInitials(userName);
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setOpaque(true);
        avatar.setBackground(UiTheme.SIDEBAR_ACTIVE);
        avatar.setForeground(UiTheme.GOLD_ACCENT);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setOpaque(false);
        JLabel nameLbl = new JLabel(userName);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel roleLbl = new JLabel(role + " · Sesi Aktif");
        roleLbl.setForeground(new Color(0x9C, 0x95, 0x8B));
        roleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        meta.add(nameLbl);
        meta.add(roleLbl);

        profile.add(avatar, BorderLayout.WEST);
        profile.add(meta, BorderLayout.CENTER);

        JButton logoutBtn = UiTheme.createOutlineButton("Keluar Sesi");
        logoutBtn.setBackground(UiTheme.SIDEBAR_BG);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A, 0x35, 0x30), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        logoutBtn.addActionListener(e -> onLogout.run());

        footer.add(profile, BorderLayout.NORTH);
        footer.add(logoutBtn, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    private JButton createNavButton(String key, String label) {
        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            setActiveKey(key);
            onNavigate.accept(key);
        });
        return btn;
    }

    public void setActiveKey(String key) {
        this.activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(activeKey);
            JButton btn = entry.getValue();
            btn.setOpaque(active);
            btn.setContentAreaFilled(active);
            btn.setBackground(active ? UiTheme.SIDEBAR_ACTIVE : UiTheme.SIDEBAR_BG);
            btn.setForeground(active ? UiTheme.GOLD_ACCENT : UiTheme.SIDEBAR_TEXT);
            btn.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 13));
        }
        revalidate();
        repaint();
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) return "US";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}