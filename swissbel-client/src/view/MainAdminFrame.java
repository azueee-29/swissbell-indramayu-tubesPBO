package view;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import view.akun.AkunSesiPanel;
import view.auth.LoginFrame;
import view.dashboard.DashboardPanel;
import view.kamar.ManajemenKamarPanel;

import view.laporan.LaporanPanel;
import view.pembayaran.PembayaranPanel;
import view.reservasi.ReservasiPanel;
import view.tamu.ManajemenTamuPanel;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

public class MainAdminFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final String username;
    private final String role;

    public MainAdminFrame(String username) {
        this(username, "Admin");
    }

    public MainAdminFrame(String username, String role) {
        this.username = (username == null || username.isBlank()) ? "admin" : username;
        this.role = (role == null || role.isBlank()) ? "Admin" : role;

        setTitle("Swiss-Belinn Indramayu - Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SwissBelTheme.PAGE_BG);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(SwissBelTheme.SIDEBAR_BG);

        // Brand
        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);
        brandBox.setBorder(new EmptyBorder(22, 20, 18, 20));

        JLabel brand = new JLabel("Swiss-Belinn");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subBrand = new JLabel("Indramayu · " + this.role);
        subBrand.setForeground(new Color(0x9C, 0x95, 0x8B));
        subBrand.setFont(new Font("SansSerif", Font.PLAIN, 12));

        brandBox.add(brand);
        brandBox.add(Box.createVerticalStrut(2));
        brandBox.add(subBrand);
        sidebar.add(brandBox, BorderLayout.NORTH);

        // Nav list
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(4, 12, 12, 12));

        addNav(navList, "Dashboard", new DashboardPanel());
        addNav(navList, "Manajemen Kamar", new ManajemenKamarPanel());
        addNav(navList, "Manajemen Tamu", new ManajemenTamuPanel());
        addNav(navList, "Reservasi", new ReservasiPanel());
        addNav(navList, "Pembayaran", new PembayaranPanel());
        addNav(navList, "Laporan", new LaporanPanel());
        addNav(navList, "Akun & Sesi", new AkunSesiPanel(this.username));

        sidebar.add(navList, BorderLayout.CENTER);

        // Footer profile + Keluar Sesi
        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2B, 0x27, 0x23)),
            new EmptyBorder(14, 16, 16, 16)
        ));

        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setOpaque(false);

        String initials = this.username.length() >= 2
            ? this.username.substring(0, 2).toUpperCase()
            : this.username.toUpperCase();
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setOpaque(true);
        avatar.setBackground(SwissBelTheme.SIDEBAR_ACTIVE);
        avatar.setForeground(new Color(0xD6, 0xB2, 0x5E));
        avatar.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setOpaque(false);
        JLabel nameLbl = new JLabel(this.username);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel roleLbl = new JLabel(this.role + " · Sesi Aktif");
        roleLbl.setForeground(new Color(0x9C, 0x95, 0x8B));
        roleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        meta.add(nameLbl);
        meta.add(roleLbl);

        profile.add(avatar, BorderLayout.WEST);
        profile.add(meta, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Keluar Sesi");
        btnLogout.setFocusPainted(false);
        btnLogout.setBackground(SwissBelTheme.SIDEBAR_BG);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A, 0x35, 0x30), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        footer.add(profile, BorderLayout.NORTH);
        footer.add(btnLogout, BorderLayout.SOUTH);
        sidebar.add(footer, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        showNav("Dashboard");

        try {
            new RealtimeWebSocketWorker().execute();
        } catch (Exception ignored) {
        }
    }

    private void addNav(JPanel navList, String key, JComponent panel) {
        contentPanel.add(panel, key);

        JButton btn = new JButton(key);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showNav(key));

        navButtons.put(key, btn);
        navList.add(btn);
        navList.add(Box.createVerticalStrut(4));
    }

    private void showNav(String key) {
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            btn.setBackground(active ? SwissBelTheme.SIDEBAR_ACTIVE : SwissBelTheme.SIDEBAR_BG);
            btn.setForeground(active ? new Color(0xD6, 0xB2, 0x5E) : new Color(0xD6, 0xD1, 0xC7));
            btn.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 13));
        }
    }
}