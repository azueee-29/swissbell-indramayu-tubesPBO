package view.akun;

import api.KamarApiClient;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import view.auth.LoginFrame;
import view.theme.SwissBelTheme;

public class AkunSesiPanel extends JPanel {
    private final KamarApiClient apiClient;
    private final String username;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AkunSesiPanel() { this("Admin", null); }
    public AkunSesiPanel(String username) { this(username, null); }
    public AkunSesiPanel(KamarApiClient apiClient) { this("Admin", apiClient); }

    public AkunSesiPanel(String username, KamarApiClient apiClient) {
        this.username = (username == null || username.isBlank()) ? "Admin" : username;
        this.apiClient = apiClient;

        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(0xF9, 0xF5, 0xEE));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout(12, 8));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Akun Staf & Sesi Login");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x18, 0x18, 0x1B));

        JLabel badge = new JLabel("\u25CF Sesi Terenkripsi");
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(new Color(0x15, 0x80, 0x3D));
        badge.setBackground(new Color(0xDC, 0xFC, 0xE7));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        titleRow.add(title);
        titleRow.add(badge);

        JLabel subtitle = new JLabel("Kelola akun staf resepsionis, shift aktif (" + this.username + "), dan riwayat login operasional Swiss-Belinn Indramayu.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(0x52, 0x52, 0x5B));

        JPanel leftHeader = new JPanel();
        leftHeader.setOpaque(false);
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftHeader.add(titleRow);
        leftHeader.add(Box.createVerticalStrut(4));
        leftHeader.add(subtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);

        JButton btnAdd = new JButton("+ Tambah Akun Staf");
        btnAdd.setBackground(new Color(0x17, 0x17, 0x17));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnAdd.addActionListener(e -> showAddStaffDialog());

        JButton btnLogout = SwissBelTheme.createGoldButton("Logout");
        btnLogout.addActionListener(e -> {
            if (this.apiClient != null) {
                try { this.apiClient.setAuthToken(null); } catch (Exception ignored) {}
            }
            Window win = SwingUtilities.getWindowAncestor(this);
            if (win != null) win.dispose();
            new LoginFrame().setVisible(true);
        });

        JButton btnExit = new JButton("Keluar Aplikasi");
        JButton btnRefresh = view.common.RefreshButtonHelper.create("Refresh", e -> refreshSession());
        btnExit.addActionListener(e -> System.exit(0));

        rightHeader.add(btnAdd);
        rightHeader.add(btnLogout);
        rightHeader.add(btnExit);

        top.add(leftHeader, BorderLayout.CENTER);
        top.add(rightHeader, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        String[] cols = {"Nama Staf", "Jabatan", "Login Terakhir", "Status Sesi", "Aksi"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tableModel.addRow(new Object[]{"Dian Permata", "Resepsionis Pagi", "07 Des 2026 \u2022 07:02 WIB", "Aktif", "Akhiri Sesi"});
        tableModel.addRow(new Object[]{"Rizky Pratama", "Front Office Manager", "07 Des 2026 \u2022 06:45 WIB", "Aktif", "Akhiri Sesi"});
        tableModel.addRow(new Object[]{"Nadia Putri", "Resepsionis Malam", "06 Des 2026 \u2022 22:00 WIB", "Logout", "Reset Sandi"});

        table = new JTable(tableModel);
        table.setRowHeight(46);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(0xF5, 0xF0, 0xE6));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                String st = String.valueOf(v);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                if ("Aktif".equalsIgnoreCase(st)) {
                    l.setBackground(new Color(0xDC, 0xFC, 0xE7));
                    l.setForeground(new Color(0x15, 0x80, 0x3D));
                } else {
                    l.setBackground(new Color(0xF3, 0xE8, 0xDF));
                    l.setForeground(new Color(0x78, 0x55, 0x3A));
                }
                l.setOpaque(true);
                return l;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r >= 0) handleRowAction(r);
                }
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        card.add(sp, BorderLayout.CENTER);

        JLabel hint = new JLabel("Klik dua kali baris untuk menjalankan aksi (Akhiri Sesi / Reset Sandi).");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hint.setForeground(new Color(0x71, 0x71, 0x7A));
        card.add(hint, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private void showAddStaffDialog() {
        JTextField nama = new JTextField();
        JTextField jabatan = new JTextField("Resepsionis");
        Object[] fields = {"Nama Staf:", nama, "Jabatan:", jabatan};
        int res = JOptionPane.showConfirmDialog(this, fields, "Tambah Akun Staf", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && !nama.getText().isBlank()) {
            tableModel.addRow(new Object[]{nama.getText().trim(), jabatan.getText().trim(), "Baru saja", "Aktif", "Akhiri Sesi"});
        }
    }

    private void handleRowAction(int row) {
        String status = String.valueOf(tableModel.getValueAt(row, 3));
        if ("Aktif".equalsIgnoreCase(status)) {
            tableModel.setValueAt("Logout", row, 3);
            tableModel.setValueAt("Reset Sandi", row, 4);
        } else {
            JOptionPane.showMessageDialog(this, "Sandi untuk " + tableModel.getValueAt(row, 0) + " direset (lokal/preview).");
        }
    }
    public void refreshSession() {
    if (tableModel != null) {
        tableModel.fireTableDataChanged();
    }
    revalidate();
    repaint();
}
}