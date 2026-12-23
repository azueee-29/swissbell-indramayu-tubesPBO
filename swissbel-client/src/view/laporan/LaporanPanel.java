package view.laporan;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LaporanPanel extends JPanel {

    private final Color BG = new Color(253, 248, 241);
    private final Color DARK = new Color(17, 16, 13);
    private final Color GOLD = new Color(130, 105, 0);
    private final Color BORDER = new Color(218, 210, 194);
    private final Color TEXT = new Color(45, 44, 40);
    private final Color GREEN = new Color(35, 135, 83);

    private JTable reportTable;
    private JButton pendapatanTab;
    private JButton reservasiTab;

    public LaporanPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
    }


    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(275, 0));
        sidebar.setBackground(DARK);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(DARK);
        menu.setBorder(new EmptyBorder(25, 20, 10, 20));

        JLabel brand = new JLabel("Swiss-Belinn");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel location = new JLabel("Indramayu · Admin");
        location.setForeground(new Color(190, 183, 166));
        location.setFont(new Font("SansSerif", Font.PLAIN, 13));

        menu.add(brand);
        menu.add(Box.createVerticalStrut(5));
        menu.add(location);
        menu.add(Box.createVerticalStrut(32));

        String[] menus = {
            "▦   Dashboard",
            "▤   Manajemen Kamar",
            "♙   Manajemen Tamu",
            "▦   Reservasi",
            "▣   Pembayaran",
            "▣   Laporan",
            "♧   Akun & Sesi"
        };

        for (String item : menus) {
            boolean selected = item.contains("Laporan");

            JButton button = new JButton(item);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFont(new Font("SansSerif", Font.BOLD, 14));
            button.setForeground(selected
                    ? new Color(235, 195, 55)
                    : new Color(215, 208, 190));

            button.setBackground(selected
                    ? new Color(38, 37, 33)
                    : DARK);

            button.setFocusPainted(false);
            button.setBorder(new EmptyBorder(13, 12, 13, 8));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            menu.add(button);
            menu.add(Box.createVerticalStrut(5));
        }

        sidebar.add(menu, BorderLayout.NORTH);

        JPanel profile = new JPanel(new BorderLayout(10, 5));
        profile.setBackground(DARK);
        profile.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel profileInfo = new JPanel(new GridLayout(2, 1));
        profileInfo.setBackground(DARK);

        JLabel name = new JLabel("Dian Permata");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel role = new JLabel("Admin · Sesi Aktif");
        role.setForeground(new Color(190, 183, 166));
        role.setFont(new Font("SansSerif", Font.PLAIN, 12));

        profileInfo.add(name);
        profileInfo.add(role);

        JButton logout = new JButton("⇥   Keluar Sesi");
        logout.setForeground(Color.WHITE);
        logout.setBackground(DARK);
        logout.setBorder(new LineBorder(new Color(85, 80, 65)));
        logout.setFocusPainted(false);
        logout.setPreferredSize(new Dimension(220, 40));

        logout.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Silakan hubungi proses logout aplikasi.")
        );

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setBackground(DARK);
        bottom.add(profileInfo, BorderLayout.NORTH);
        bottom.add(logout, BorderLayout.SOUTH);

        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(17, 32, 17, 30)
        ));

        JLabel title = new JLabel("Laporan");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(TEXT);

        JLabel live = new JLabel("● Status Live");
        live.setForeground(GREEN);
        live.setFont(new Font("SansSerif", Font.BOLD, 12));
        live.setOpaque(true);
        live.setBackground(new Color(222, 250, 231));
        live.setBorder(new EmptyBorder(7, 12, 7, 12));

        JPanel titleArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        titleArea.setBackground(Color.WHITE);
        titleArea.add(title);
        titleArea.add(live);

        header.add(titleArea, BorderLayout.WEST);

        main.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(25, 32, 30, 32));


        JPanel filter = new JPanel(new BorderLayout());
        filter.setBackground(BG);
        filter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterLeft.setBackground(BG);

        JComboBox<String> month = new JComboBox<>(new String[]{
            "Desember 2026",
            "November 2026",
            "Oktober 2026",
            "September 2026"
        });

        JComboBox<String> roomType = new JComboBox<>(new String[]{
            "Semua Tipe Kamar",
            "Superior Twin Room",
            "Deluxe King Room",
            "Executive Suite"
        });

        styleCombo(month);
        styleCombo(roomType);

        filterLeft.add(month);
        filterLeft.add(roomType);

        JPanel export = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        export.setBackground(BG);

        JButton csv = new JButton("▤  Ekspor CSV");
        JButton pdf = new JButton("▣  Ekspor PDF");

        styleButton(csv, false);
        styleButton(pdf, true);

        csv.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                    "Fitur ekspor CSV perlu dihubungkan dengan data laporan.")
        );

        pdf.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                    "Fitur ekspor PDF perlu dihubungkan dengan OpenPDF.")
        );

        export.add(csv);
        export.add(pdf);

        filter.add(filterLeft, BorderLayout.WEST);
        filter.add(export, BorderLayout.EAST);

        content.add(filter);
        content.add(Box.createVerticalStrut(20));


        JPanel statistics = new JPanel(new GridLayout(1, 3, 16, 0));
        statistics.setBackground(BG);
        statistics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        statistics.add(createStatCard(
                "Okupansi Harian Rata-rata",
                "76,4%",
                "+4,2% dibanding minggu lalu",
                GOLD
        ));

        statistics.add(createStatCard(
                "Total Pendapatan (01–07 Des)",
                "Rp 148.650.000",
                "Dari 186 malam kamar terjual",
                TEXT
        ));

        statistics.add(createStatCard(
                "Total Reservasi Masuk",
                "94",
                "91 Terkonfirmasi · 3 Dibatalkan",
                TEXT
        ));

        content.add(statistics);
        content.add(Box.createVerticalStrut(25));

        // OCCUPANCY CHART

        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 25, 15, 25)
        ));
        chartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
        chartPanel.setPreferredSize(new Dimension(800, 290));

        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setBackground(Color.WHITE);

        JLabel chartTitle = new JLabel("Okupansi Harian (01–07 Des 2026)");
        chartTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel capacity = new JLabel("Kapasitas: 50 Kamar");
        capacity.setForeground(new Color(100, 97, 87));

        chartHeader.add(chartTitle, BorderLayout.WEST);
        chartHeader.add(capacity, BorderLayout.EAST);

        chartPanel.add(chartHeader, BorderLayout.NORTH);
        chartPanel.add(new OccupancyChart(), BorderLayout.CENTER);

        content.add(chartPanel);
        content.add(Box.createVerticalStrut(25));

        // REPORT TABLE

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new LineBorder(BORDER, 1, true));
        tablePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(Color.WHITE);
        tableHeader.setBorder(new EmptyBorder(17, 20, 17, 20));

        JLabel tableTitle = new JLabel(
                "Ringkasan Laporan Pendapatan & Reservasi"
        );
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 19));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        tabs.setBackground(new Color(247, 243, 236));

        pendapatanTab = new JButton("Laporan Pendapatan");
        reservasiTab = new JButton("Laporan Reservasi");

        styleTab(pendapatanTab, true);
        styleTab(reservasiTab, false);

        pendapatanTab.addActionListener(e -> {
            styleTab(pendapatanTab, true);
            styleTab(reservasiTab, false);
            showRevenueTable();
        });

        reservasiTab.addActionListener(e -> {
            styleTab(pendapatanTab, false);
            styleTab(reservasiTab, true);
            showReservationTable();
        });

        tabs.add(pendapatanTab);
        tabs.add(reservasiTab);

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(tabs, BorderLayout.EAST);

        tablePanel.add(tableHeader, BorderLayout.NORTH);

        reportTable = new JTable();
        reportTable.setRowHeight(48);
        reportTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        reportTable.setForeground(TEXT);
        reportTable.setGridColor(BORDER);
        reportTable.setShowVerticalLines(false);
        reportTable.setSelectionBackground(new Color(250, 245, 230));

        showRevenueTable();

        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(scroll, BorderLayout.CENTER);

        content.add(tablePanel);

        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getViewport().setBackground(BG);

        main.add(pageScroll, BorderLayout.CENTER);

        return main;
    }


    private JPanel createStatCard(
            String title,
            String value,
            String description,
            Color valueColor) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(18, 20, 15, 15)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(new Color(90, 87, 77));

        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.BOLD, 29));
        number.setForeground(valueColor);

        JLabel detail = new JLabel(description);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detail.setForeground(GREEN);

        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(number);
        card.add(Box.createVerticalStrut(5));
        card.add(detail);

        return card;
    }


    private class OccupancyChart extends JPanel {

        private final int[] values = {64, 70, 74, 82, 92, 84, 68};
        private final String[] days = {
            "01 Des", "02 Des", "03 Des", "04 Des",
            "05 Des", "06 Des", "07 Des"
        };

        public OccupancyChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(800, 200));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            int chartHeight = height - 65;
            int barWidth = Math.min(48, width / 15);
            int gap = width / 7;

            for (int i = 0; i < values.length; i++) {

                int barHeight = chartHeight * values[i] / 100;
                int x = gap * i + gap / 2 - barWidth / 2;
                int y = 35 + chartHeight - barHeight;

                Color barColor = i == 6
                        ? new Color(145, 125, 48)
                        : new Color(139, 116, 30);

                g2.setColor(barColor);

                g2.fillRoundRect(
                        x, y, barWidth, barHeight,
                        10, 10
                );

                g2.setColor(new Color(70, 68, 60));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));

                String percentage = values[i] + "%";

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        percentage,
                        x + (barWidth - fm.stringWidth(percentage)) / 2,
                        y - 12
                );

                g2.setFont(new Font("SansSerif", Font.BOLD, 12));

                g2.drawString(
                        days[i],
                        x - 3,
                        height - 12
                );
            }

            g2.dispose();
        }
    }


    private void showRevenueTable() {

        String[] columns = {
            "Tipe Kamar",
            "Reservasi",
            "Malam Terjual",
            "Okupansi",
            "Pendapatan"
        };

        Object[][] data = {
            {
                "Superior Twin Room",
                "44",
                "86 malam",
                "78%",
                "Rp 45.150.000"
            },
            {
                "Deluxe King Room",
                "36",
                "74 malam",
                "79%",
                "Rp 50.690.000"
            },
            {
                "Executive Suite",
                "14",
                "26 malam",
                "65%",
                "Rp 52.810.000"
            }
        };

        updateTable(columns, data);
    }


    private void showReservationTable() {

        String[] columns = {
            "Kode Booking",
            "Nama Tamu",
            "Tipe Kamar",
            "Tanggal",
            "Status"
        };

        Object[][] data = {
            {
                "SBI-2026-0841",
                "Rina Kusuma",
                "Deluxe King Room",
                "08-10 Des 2026",
                "Terkonfirmasi"
            },
            {
                "SBI-2026-0838",
                "Hendra Wijaya",
                "Executive Suite",
                "05-07 Des 2026",
                "Menginap"
            },
            {
                "SBI-2026-0835",
                "Siti Rahmawati",
                "Superior Twin",
                "06-07 Des 2026",
                "Selesai"
            },
            {
                "SBI-2026-0832",
                "Bagus Prakoso",
                "Superior Twin",
                "07-08 Des 2026",
                "Dibatalkan"
            }
        };

        updateTable(columns, data);
    }

    private void updateTable(String[] columns, Object[][] data) {

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable.setModel(model);

        reportTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        reportTable.getTableHeader().setBackground(
                new Color(247, 243, 236)
        );

        reportTable.getTableHeader().setForeground(
                new Color(85, 80, 67)
        );

        reportTable.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
        combo.setPreferredSize(new Dimension(190, 42));
    }

    private void styleButton(JButton button, boolean primary) {

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(140, 42));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (primary) {
            button.setBackground(DARK);
            button.setForeground(new Color(235, 195, 55));
            button.setBorder(new LineBorder(GOLD, 1, true));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(TEXT);
            button.setBorder(new LineBorder(BORDER, 1, true));
        }
    }

    private void styleTab(JButton button, boolean selected) {

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 12, 8, 12));

        if (selected) {
            button.setBackground(DARK);
            button.setForeground(new Color(235, 195, 55));
        } else {
            button.setBackground(new Color(247, 243, 236));
            button.setForeground(TEXT);
        }
    }
}
