package view.dashboard;

import api.KamarApiClient;
import model.Kamar;
import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {
    private final KamarApiClient apiClient;
    private final DefaultTableModel queueModel;
    private final JTable queueTable;

    private JLabel lblOccupancySub;
    private JLabel lblReadyVal;
    private JLabel lblReadySub;
    private JLabel lblBannerText;

    public DashboardPanel() {
        this(null);
    }

    public DashboardPanel(KamarApiClient apiClient) {
        this.apiClient = apiClient;
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xF9, 0xF5, 0xEE));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Header
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTitle.setOpaque(false);
        JLabel title = new JLabel("Dashboard Admin");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x18, 0x18, 0x1B));

        JLabel live = new JLabel("\u25CF Operasional Live");
        live.setFont(new Font("SansSerif", Font.BOLD, 11));
        live.setForeground(new Color(0x15, 0x80, 0x3D));
        live.setBackground(new Color(0xDC, 0xFC, 0xE7));
        live.setOpaque(true);
        live.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        leftTitle.add(title);
        leftTitle.add(live);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID")));
        JLabel lblDate = new JLabel(today);
        lblDate.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblDate.setForeground(new Color(0x52, 0x52, 0x5B));

        JButton btnBook = new JButton("+ Buat Reservasi");
        btnBook.setBackground(new Color(0x17, 0x17, 0x17));
        btnBook.setForeground(new Color(0xE8, 0xC5, 0x6B));
        btnBook.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBook.setFocusPainted(false);
        btnBook.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        btnBook.addActionListener(e -> triggerNav("Reservasi"));

        rightHeader.add(lblDate);
        rightHeader.add(btnBook);

        header.add(leftTitle, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        // Banner Status Kamar Live
        JPanel banner = new JPanel(new BorderLayout(10, 0));
        banner.setBackground(new Color(0xE8, 0xF8, 0xEE));
        banner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBB, 0xF7, 0xD0)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        lblBannerText = new JLabel("<html><b>Status Kamar Live:</b> 11 kamar siap huni hari ini. Kamar 204 dan 305 baru selesai dibersihkan.</html>");
        lblBannerText.setForeground(new Color(0x14, 0x53, 0x2D));
        lblBannerText.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton btnKelola = new JButton("Kelola Kamar");
        btnKelola.setContentAreaFilled(false);
        JButton btnRefresh = view.common.RefreshButtonHelper.create("Refresh", e -> refreshFromApi());
        btnKelola.setBorderPainted(false);
        btnKelola.setForeground(new Color(0x15, 0x80, 0x3D));
        btnKelola.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnKelola.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnKelola.addActionListener(e -> triggerNav("Manajemen Kamar"));

        banner.add(lblBannerText, BorderLayout.CENTER);
        banner.add(btnKelola, BorderLayout.EAST);

        // 4 KPI Cards
        lblOccupancySub = new JLabel("34 dari 50 kamar terisi");
        lblReadyVal = new JLabel("11");
        lblReadySub = new JLabel("5 kamar proses cleaning");

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(makeKpi("Okupansi Hari Ini", new JLabel("68%"), lblOccupancySub, new Color(0xA1, 0x62, 0x07)));
        kpiRow.add(makeKpi("Kamar Ready", lblReadyVal, lblReadySub, new Color(0x15, 0x80, 0x3D)));
        kpiRow.add(makeKpi("Check-in / Check-Out", new JLabel("5 / 4"), new JLabel("Jadwal tamu hari ini"), new Color(0x18, 0x18, 0x1B)));
        kpiRow.add(makeKpi("Pendapatan Hari Ini", new JLabel("Rp 18,4 Jt"), new JLabel("+12% dari kemarin"), new Color(0x18, 0x18, 0x1B)));

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        topStack.add(header);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(banner);
        topStack.add(Box.createVerticalStrut(14));
        topStack.add(kpiRow);
        add(topStack, BorderLayout.NORTH);

        // Bottom Split: Antrean Check-In/Out + Ketersediaan per Tipe Kamar
        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomGrid.setOpaque(false);
        bottomGrid.setPreferredSize(new Dimension(0, 320));

        // Left Card: Antrean Check-In & Check-Out
        JPanel queueCard = SwissBelTheme.createCard();
        queueCard.setLayout(new BorderLayout(0, 10));
        queueCard.setBackground(Color.WHITE);
        queueCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel qHead = new JPanel(new BorderLayout());
        qHead.setOpaque(false);
        JLabel qTitle = new JLabel("Antrean Check-In & Check-Out Hari Ini");
        qTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton btnSeeAll = new JButton("Lihat Semua");
        btnSeeAll.setContentAreaFilled(false);
        btnSeeAll.setBorderPainted(false);
        btnSeeAll.setForeground(new Color(0x9A, 0x76, 0x3A));
        btnSeeAll.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnSeeAll.addActionListener(e -> triggerNav("Reservasi"));
        qHead.add(qTitle, BorderLayout.WEST);
        qHead.add(btnSeeAll, BorderLayout.EAST);

        String[] cols = {"Tamu & Booking", "Kamar", "Status", "Aksi"};
        queueModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        queueModel.addRow(new Object[]{"Rina Kusuma (SBI-2026-0841)", "Deluxe 304", "Siap Check-In", "Check-In"});
        queueModel.addRow(new Object[]{"Hendra Wijaya (SBI-2026-0835)", "Suite 502", "Menginap", "Check-Out"});

        queueTable = new JTable(queueModel);
        queueTable.setRowHeight(52);
        queueTable.setShowVerticalLines(false);
        queueTable.getTableHeader().setReorderingAllowed(false);
        queueTable.getTableHeader().setBackground(new Color(0xF5, 0xF0, 0xE6));
        queueTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                String st = String.valueOf(v);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                if ("Menginap".equalsIgnoreCase(st)) {
                    l.setBackground(new Color(0xDC, 0xFC, 0xE7));
                    l.setForeground(new Color(0x15, 0x80, 0x3D));
                } else {
                    l.setBackground(new Color(0xFE, 0xF3, 0xC7));
                    l.setForeground(new Color(0x92, 0x40, 0x0E));
                }
                l.setOpaque(true);
                return l;
            }
        });
        queueTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = queueTable.rowAtPoint(e.getPoint());
                    if (r >= 0) toggleQueueRow(r);
                }
            }
        });

        queueCard.add(qHead, BorderLayout.NORTH);
        queueCard.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        // Right Card: Ketersediaan per Tipe Kamar
        JPanel typeCard = SwissBelTheme.createCard();
        typeCard.setLayout(new BorderLayout(0, 10));
        typeCard.setBackground(Color.WHITE);
        typeCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel tHead = new JPanel(new BorderLayout());
        tHead.setOpaque(false);
        JLabel tTitle = new JLabel("Ketersediaan per Tipe Kamar");
        tTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton btnDetail = new JButton("Detail");
        btnDetail.setContentAreaFilled(false);
        btnDetail.setBorderPainted(false);
        btnDetail.setForeground(new Color(0x9A, 0x76, 0x3A));
        btnDetail.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnDetail.addActionListener(e -> triggerNav("Manajemen Kamar"));
        tHead.add(tTitle, BorderLayout.WEST);
        tHead.add(btnDetail, BorderLayout.EAST);

        JPanel typeList = new JPanel(new GridLayout(3, 1, 8, 8));
        typeList.setOpaque(false);
        typeList.add(makeRoomTypeRow("Superior Twin Room", "Rp 525.000 / malam", "6 Ready", true));
        typeList.add(makeRoomTypeRow("Deluxe King Room", "Rp 685.000 / malam", "3 Ready", false));
        typeList.add(makeRoomTypeRow("Executive Suite", "Rp 1.150.000 / malam", "2 Ready", true));

        typeCard.add(tHead, BorderLayout.NORTH);
        typeCard.add(typeList, BorderLayout.CENTER);

        bottomGrid.add(queueCard);
        bottomGrid.add(typeCard);
        add(bottomGrid, BorderLayout.CENTER);

        refreshFromApi();
    }

    private JPanel makeKpi(String label, JLabel value, JLabel sub, Color valueColor) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(new Color(0x52, 0x52, 0x5B));

        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        value.setForeground(valueColor);

        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(0x71, 0x71, 0x7A));

        p.add(l);
        p.add(Box.createVerticalStrut(6));
        p.add(value);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        return p;
    }

    private JPanel makeRoomTypeRow(String name, String price, String badgeText, boolean greenBadge) {
        JPanel row = new JPanel(new BorderLayout(8, 2));
        row.setBackground(new Color(0xF9, 0xF5, 0xEE));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel n = new JLabel(name);
        n.setFont(new Font("SansSerif", Font.BOLD, 13));
        JLabel pr = new JLabel(price);
        pr.setFont(new Font("SansSerif", Font.PLAIN, 11));
        pr.setForeground(new Color(0x71, 0x71, 0x7A));
        info.add(n);
        info.add(pr);

        JLabel badge = new JLabel(badgeText);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        if (greenBadge) {
            badge.setBackground(new Color(0xDC, 0xFC, 0xE7));
            badge.setForeground(new Color(0x15, 0x80, 0x3D));
        } else {
            badge.setBackground(new Color(0xFE, 0xF3, 0xC7));
            badge.setForeground(new Color(0x92, 0x40, 0x0E));
        }

        row.add(info, BorderLayout.CENTER);
        row.add(badge, BorderLayout.EAST);
        return row;
    }

    private void toggleQueueRow(int row) {
        String status = String.valueOf(queueModel.getValueAt(row, 2));
        if ("Siap Check-In".equalsIgnoreCase(status)) {
            queueModel.setValueAt("Menginap", row, 2);
            queueModel.setValueAt("Check-Out", row, 3);
        } else {
            queueModel.setValueAt("Selesai", row, 2);
            queueModel.setValueAt("Detail", row, 3);
        }
    }

    private void triggerNav(String targetMenu) {
        Window win = SwingUtilities.getWindowAncestor(this);
        if (win != null) {
            for (String method : new String[]{"selectMenu", "navigateTo", "showPanel"}) {
                try {
                    var m = win.getClass().getMethod(method, String.class);
                    m.invoke(win, targetMenu);
                    return;
                } catch (Exception ignored) {}
            }
        }
        JOptionPane.showMessageDialog(this, "Buka menu '" + targetMenu + "' dari sidebar kiri.");
    }

    public void refreshFromApi() {
        if (apiClient == null) return;
        try {
            List<Kamar> rooms = apiClient.getAllKamar();
            if (rooms != null && !rooms.isEmpty()) {
                int total = rooms.size();
                int ready = 0;
                for (Kamar k : rooms) {
                    if ("Tersedia".equalsIgnoreCase(String.valueOf(k.getStatus()))) ready++;
                }
                int occupied = Math.max(0, total - ready);
                int pct = (int) Math.round((occupied * 100.0) / total);
                lblReadyVal.setText(String.valueOf(ready));
                lblOccupancySub.setText(occupied + " dari " + total + " kamar terisi (" + pct + "%)");
                lblBannerText.setText("<html><b>Status Kamar Live:</b> " + ready + " kamar siap huni dari total " + total + " kamar.</html>");
            }
        } catch (Exception ignored) {}
    }
}
