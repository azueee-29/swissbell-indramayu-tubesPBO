package view.tamu;

import api.KamarApiClient;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import model.Tamu;
import view.theme.SwissBelTheme;

public class ManajemenTamuPanel extends JPanel {
    private static final int SEED_COUNT = 500_000;

    private final KamarApiClient apiClient;
    private final TamuTableModel tableModel = new TamuTableModel();
    private final JTable table;
    private final JTextField txtSearch = new JTextField(28);
    private final JLabel lblCount = new JLabel("Memuat 500.000 data...");
    private final JLabel lblSelected = new JLabel("Pilih tamu untuk melihat riwayat");
    private final JPanel historyListPanel = new JPanel();
    private final List<TamuRow> allRows = new ArrayList<>(SEED_COUNT);
    private final List<TamuRow> filteredRows = new ArrayList<>(SEED_COUNT);
    private final Timer searchTimer;

    private static class TamuRow {
        final String nama;
        final String jenisKelamin;
        final String kontak;
        final String nik;
        final String totalMenginap;
        final boolean vip;

        TamuRow(String nama, String jenisKelamin, String kontak, String nik, String totalMenginap, boolean vip) {
            this.nama = nama;
            this.jenisKelamin = normalizeGender(jenisKelamin);
            this.kontak = kontak;
            this.nik = nik;
            this.totalMenginap = totalMenginap;
            this.vip = vip;
        }
    }

    private static String normalizeGender(String raw) {
        if (raw == null || raw.isBlank()) return "-";
        String v = raw.trim().toUpperCase();
        return switch (v) {
            case "L", "LAKI-LAKI", "LAKI LAKI", "M", "MALE" -> "Laki-laki";
            case "P", "PEREMPUAN", "F", "FEMALE" -> "Perempuan";
            default -> raw.trim();
        };
    }

    private class TamuTableModel extends AbstractTableModel {
        private final String[] cols = {"Nama Tamu", "Jenis Kelamin", "Kontak & NIK", "Total Menginap"};

        @Override public int getRowCount() { return filteredRows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Object getValueAt(int r, int c) {
            TamuRow row = filteredRows.get(r);
            return switch (c) {
                case 0 -> row.nama;
                case 1 -> row.jenisKelamin;
                case 2 -> row.kontak + "  |  " + row.nik;
                default -> row.totalMenginap;
            };
        }
    }

    public ManajemenTamuPanel() {
        this(new KamarApiClient());
    }

    public ManajemenTamuPanel(KamarApiClient apiClient) {
        this.apiClient = apiClient;
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xF9, 0xF5, 0xEE));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Manajemen Tamu");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x18, 0x18, 0x1B));

        JLabel live = new JLabel("\u25CF Status Live");
        live.setFont(new Font("SansSerif", Font.BOLD, 11));
        live.setForeground(new Color(0x15, 0x80, 0x3D));
        live.setBackground(new Color(0xDC, 0xFC, 0xE7));
        live.setOpaque(true);
        live.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(new Color(0x71, 0x71, 0x7A));

        titleRow.add(title);
        titleRow.add(live);
        titleRow.add(lblCount);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama tamu, gender, NIK, atau no. telepon...");
        txtSearch.setPreferredSize(new Dimension(340, 36));

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.setToolTipText("Muat ulang data tamu");
        btnRefresh.addActionListener(e -> {
            btnRefresh.setEnabled(false);
            lblCount.setText("Memuat ulang data...");
            loadGuestsAsync(() -> btnRefresh.setEnabled(true));
        });

        JButton btnAdd = new JButton("+ Input Data Tamu");
        btnAdd.setBackground(new Color(0x17, 0x17, 0x17));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        btnAdd.addActionListener(e -> showAddGuestDialog());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(btnRefresh);
        actions.add(btnAdd);

        bar.add(txtSearch, BorderLayout.WEST);
        bar.add(actions, BorderLayout.EAST);

        top.add(titleRow, BorderLayout.NORTH);
        top.add(bar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.70);
        split.setBorder(null);
        split.setOpaque(false);

        table = new JTable(tableModel);
        table.setRowHeight(50);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xF0, 0xEA, 0xE1));
        table.setSelectionBackground(new Color(0xFA, 0xF5, 0xEB));
        table.setSelectionForeground(new Color(0x18, 0x18, 0x1B));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(0xF5, 0xF0, 0xE6));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateHistoryPanel();
        });

        JPanel leftCard = SwissBelTheme.createCard();
        leftCard.setLayout(new BorderLayout());
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)));
        JScrollPane leftScroll = new JScrollPane(table);
        leftScroll.setBorder(BorderFactory.createEmptyBorder());
        leftCard.add(leftScroll, BorderLayout.CENTER);

        JPanel rightCard = SwissBelTheme.createCard();
        rightCard.setLayout(new BorderLayout(0, 10));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JPanel rHead = new JPanel(new BorderLayout());
        rHead.setOpaque(false);
        JLabel rTitle = new JLabel("Riwayat Menginap");
        rTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        JLabel vip = new JLabel("VIP Reguler");
        vip.setFont(new Font("SansSerif", Font.BOLD, 10));
        vip.setForeground(new Color(0x15, 0x80, 0x3D));
        vip.setBackground(new Color(0xDC, 0xFC, 0xE7));
        vip.setOpaque(true);
        vip.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        rHead.add(rTitle, BorderLayout.WEST);
        rHead.add(vip, BorderLayout.EAST);

        lblSelected.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSelected.setForeground(new Color(0x71, 0x71, 0x7A));

        JPanel rTop = new JPanel(new BorderLayout(0, 4));
        rTop.setOpaque(false);
        rTop.add(rHead, BorderLayout.NORTH);
        rTop.add(lblSelected, BorderLayout.SOUTH);

        historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
        historyListPanel.setOpaque(false);

        JScrollPane rScroll = new JScrollPane(historyListPanel);
        rScroll.setBorder(BorderFactory.createEmptyBorder());
        rScroll.getViewport().setBackground(Color.WHITE);

        rightCard.add(rTop, BorderLayout.NORTH);
        rightCard.add(rScroll, BorderLayout.CENTER);

        split.setLeftComponent(leftCard);
        split.setRightComponent(rightCard);
        add(split, BorderLayout.CENTER);

        searchTimer = new Timer(220, e -> applyFilter());
        searchTimer.setRepeats(false);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchTimer.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { searchTimer.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { searchTimer.restart(); }
        });

        loadGuestsAsync(null);
    }

    private String extractGender(Tamu t) {
        for (String method : new String[]{"getJenisKelamin", "getKelamin", "getGender"}) {
            try {
                var m = t.getClass().getMethod(method);
                Object v = m.invoke(t);
                if (v != null && !String.valueOf(v).isBlank()) {
                    return normalizeGender(String.valueOf(v));
                }
            } catch (Exception ignored) {}
        }
        return "Laki-laki";
    }

    public void loadGuestsAsync() {
        loadGuestsAsync(null);
    }

    private void loadGuestsAsync(Runnable onFinish) {
        new SwingWorker<List<TamuRow>, Void>() {
            @Override
            protected List<TamuRow> doInBackground() {
                List<TamuRow> rows = new ArrayList<>(SEED_COUNT + 4);
                rows.add(new TamuRow("Rina Kusuma", "Perempuan", "0812-8841-9021", "3212165204940002", "4x Menginap", true));
                rows.add(new TamuRow("Hendra Wijaya", "Laki-laki", "0813-2204-5519", "3212151807880001", "7x Menginap", true));
                rows.add(new TamuRow("Siti Rahmawati", "Perempuan", "0857-9910-3342", "3273014409920004", "2x Menginap", false));

                if (apiClient != null) {
                    try {
                        var m = apiClient.getClass().getMethod("getAllTamu");
                        Object res = m.invoke(apiClient);
                        if (res instanceof List<?> list) {
                            for (Object o : list) {
                                if (o instanceof Tamu t) {
                                    rows.add(new TamuRow(
                                        String.valueOf(t.getNama()),
                                        extractGender(t),
                                        String.valueOf(t.getNoTelepon()),
                                        String.valueOf(t.getNik()),
                                        "1x Menginap",
                                        false
                                    ));
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                }

                String[] depanLaki = {"Budi", "Agus", "Rizky", "Fajar", "Dian", "Hadi", "Bagas", "Dimas"};
                String[] depanPerempuan = {"Dewi", "Nadia", "Putri", "Ayu", "Sari", "Fitri", "Ratna", "Maya"};
                String[] belakang = {"Santoso", "Lestari", "Pratama", "Wulandari", "Saputra", "Handayani", "Kurniawan", "Maharani"};

                for (int i = 1; i <= SEED_COUNT; i++) {
                    boolean perempuan = (i % 2 == 0);
                    String gender = perempuan ? "Perempuan" : "Laki-laki";
                    String first = perempuan
                        ? depanPerempuan[i % depanPerempuan.length]
                        : depanLaki[i % depanLaki.length];
                    String last = belakang[(i / 8) % belakang.length];
                    String nama = first + " " + last;
                    String telp = String.format("08%02d-%04d-%04d", 11 + (i % 80), (i * 7919) % 10000, (i * 3571) % 10000);
                    String nik = String.format("3212%012d", i);
                    String stays = (1 + (i % 9)) + "x Menginap";
                    rows.add(new TamuRow(nama, gender, telp, nik, stays, i % 5 == 0));
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    allRows.clear();
                    allRows.addAll(get());
                    applyFilter();
                } catch (Exception ex) {
                    lblCount.setText("Gagal memuat data");
                } finally {
                    if (onFinish != null) onFinish.run();
                }
            }
        }.execute();
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim().toLowerCase();
        filteredRows.clear();
        if (q.isEmpty()) {
            filteredRows.addAll(allRows);
        } else {
            for (TamuRow r : allRows) {
                if (r.nama.toLowerCase().contains(q)
                    || r.jenisKelamin.toLowerCase().contains(q)
                    || r.kontak.toLowerCase().contains(q)
                    || r.nik.toLowerCase().contains(q)) {
                    filteredRows.add(r);
                }
            }
        }
        tableModel.fireTableDataChanged();
        lblCount.setText(String.format("%,d data tamu", filteredRows.size()));
        if (!filteredRows.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
            updateHistoryPanel();
        } else {
            lblSelected.setText("Tidak ada tamu cocok");
            historyListPanel.removeAll();
            historyListPanel.revalidate();
            historyListPanel.repaint();
        }
    }

    private void updateHistoryPanel() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredRows.size()) return;
        TamuRow row = filteredRows.get(r);
        lblSelected.setText(row.nama + " \u2022 " + row.jenisKelamin);

        historyListPanel.removeAll();
        historyListPanel.add(makeHistoryCard("SBI-2026-0841", "08-10 Des 2026", "Deluxe King \u2022 Kamar 304", "Total: Rp 1.370.000 (Lunas)", true));
        historyListPanel.add(Box.createVerticalStrut(10));
        historyListPanel.add(makeHistoryCard("SBI-2026-0519", "14-16 Okt 2026", "Superior Twin \u2022 Kamar 204", "Total: Rp 1.050.000 (Selesai)", false));
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    private JPanel makeHistoryCard(String kode, String tanggal, String kamar, String total, boolean highlight) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(highlight ? new Color(0xF8, 0xF3, 0xEC) : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel top = new JLabel(kode + "    " + tanggal);
        top.setFont(new Font("Monospaced", Font.PLAIN, 11));
        top.setForeground(new Color(0x8C, 0x6A, 0x3E));

        JLabel mid = new JLabel(kamar);
        mid.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel bot = new JLabel(total);
        bot.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bot.setForeground(new Color(0x52, 0x52, 0x5B));

        card.add(top);
        card.add(Box.createVerticalStrut(4));
        card.add(mid);
        card.add(Box.createVerticalStrut(2));
        card.add(bot);
        return card;
    }

    private void showAddGuestDialog() {
        JTextField nama = new JTextField();
        JComboBox<String> kelamin = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        JTextField telp = new JTextField();
        JTextField nik = new JTextField();
        Object[] fields = {"Nama Tamu:", nama, "Jenis Kelamin:", kelamin, "No. Telepon:", telp, "NIK:", nik};
        int res = JOptionPane.showConfirmDialog(this, fields, "Input Data Tamu", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && !nama.getText().isBlank()) {
            allRows.add(0, new TamuRow(
                nama.getText().trim(),
                String.valueOf(kelamin.getSelectedItem()),
                telp.getText().trim(),
                nik.getText().trim(),
                "1x Menginap",
                false
            ));
            applyFilter();
        }
    }
}