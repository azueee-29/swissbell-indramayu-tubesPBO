package view;

import view.akun.AkunSesiPanel;
import view.auth.LoginFrame;
import view.dashboard.DashboardPanel;
import view.kamar.ManajemenKamarPanel;
import view.laporan.LaporanPanel;
import view.pembayaran.PembayaranPanel;
import view.reservasi.ReservasiPanel;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainAdminFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MainAdminFrame(String username) {
        setTitle("Swiss-Belhotel Indramayu - Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(SwissBelTheme.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel brand = new JLabel("Swiss-Belhotel");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 16));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subBrand = new JLabel("Indramayu • Admin");
        subBrand.setForeground(SwissBelTheme.ACCENT_GOLD);
        subBrand.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(subBrand);
        sidebar.add(Box.createVerticalStrut(20));

        addNav(sidebar, "Dashboard", new DashboardPanel());
        addNav(sidebar, "Manajemen Kamar", new ManajemenKamarPanel());
        addNav(sidebar, "Reservasi", new ReservasiPanel());
        addNav(sidebar, "Pembayaran", new PembayaranPanel());
        addNav(sidebar, "Laporan", new LaporanPanel());
        addNav(sidebar, "Akun & Sesi", new AkunSesiPanel(username));

        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = new JButton("Keluar Sesi");
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(btnLogout);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        showPage("Dashboard");

        // Opsional: aktifkan jika WebSocket server sudah berjalan
        new RealtimeWebSocketWorker().execute();
    }

    private void addNav(JPanel sidebar, String key, JComponent panel) {
        contentPanel.add(panel, key);
        JButton btn = new JButton(key);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBackground(SwissBelTheme.SIDEBAR_BG);
        btn.setForeground(Color.WHITE);
        btn.addActionListener(e -> showPage(key));
        navButtons.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void showPage(String key) {
        cardLayout.show(contentPanel, key);
        navButtons.forEach((k, b) -> b.setBackground(
            k.equals(key) ? SwissBelTheme.SIDEBAR_ACTIVE : SwissBelTheme.SIDEBAR_BG
        ));
    }
}