package view.reservasi;

import controller.TransaksiController;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Reservasi;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

public class ReservasiPanel extends JPanel {
    private static final Color CREAM_BG = Color.decode("#FAF7F2");
    private static final Color CARD_BORDER = Color.decode("#E6DEC8");
    private static final Color SOFT_BG = Color.decode("#F6EFE6");
    private static final Color INK_DARK = Color.decode("#1B1815");
    private static final Color OLIVE_ACCENT = Color.decode("#7A7426");
    private static final Color LIVE_BG = Color.decode("#E6F4EA");
    private static final Color LIVE_FG = Color.decode("#1E6B3A");

    private final TransaksiController controller = new TransaksiController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID RESERVASI", "NAMA TAMU", "KAMAR", "CHECK-IN", "CHECK-OUT", "TOTAL TAGIHAN", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"SEMUA", "AKTIF", "CHECKIN", "SELESAI", "BATAL"});
    private final Map<String, JToggleButton> filterChips = new LinkedHashMap<>();
    private final JLabel info = new JLabel("Memuat data reservasi...");
    private final JTextField pencarian = new JTextField(18);
    private List<Reservasi> data = new ArrayList<>();

    public ReservasiPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(CREAM_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header + Status Live + CTA kanan
        JLabel title = new JLabel("Reservasi");
        title.setFont(SwissBelTheme.FONT_TITLE);
        title.setForeground(INK_DARK);

        JLabel liveBadge = new JLabel("• Status Live");
        liveBadge.setFont(SwissBelTheme.FONT_BODY_BOLD);
        liveBadge.setForeground(LIVE_FG);
        liveBadge.setBackground(LIVE_BG);
        liveBadge.setOpaque(true);
        liveBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(title);
        titleLeft.add(liveBadge);

        JButton btnBuat = SwissBelTheme.createPrimaryButton("+ Buat Reservasi Baru");
        btnBuat.addActionListener(e -> form(null));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(titleLeft, BorderLayout.WEST);
        headerRow.add(btnBuat, BorderLayout.EAST);

        // Baris filter chip (sinkron dengan JComboBox filter) + pencarian + aksi operasional
        JPanel toolbar = new JPanel(new BorderLayout(10, 8));
        toolbar.setOpaque(false);

        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chipsPanel.setOpaque(false);
        ButtonGroup chipGroup = new ButtonGroup();
        Map<String, String> labelChip = Map.of(
                "SEMUA", "Semua",
                "AKTIF", "Siap Check-In",
                "CHECKIN", "Sedang Menginap",
                "SELESAI", "Selesai",
                "BATAL", "Dibatalkan"
        );
        for (int i = 0; i < filter.getItemCount(); i++) {
            String key = filter.getItemAt(i);
            JToggleButton chip = new JToggleButton(labelChip.getOrDefault(key, key));
            chip.setFocusPainted(false);
            chip.setFont(SwissBelTheme.FONT_BODY);
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> {
                filter.setSelectedItem(key);
                refreshChipStyles();
                muat();
            });
            chipGroup.add(chip);
            filterChips.put(key, chip);
            chipsPanel.add(chip);
        }

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightControls.setOpaque(false);
        pencarian.setPreferredSize(new Dimension(210, 34));
        pencarian.setToolTipText("Cari nama tamu, ID reservasi, atau nomor kamar");
        pencarian.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
        rightControls.add(pencarian);

        JButton btnReload = SwissBelTheme.createOutlineButton("Muat Ulang");
        btnReload.addActionListener(e -> muat());
        rightControls.add(btnReload);

        toolbar.add(chipsPanel, BorderLayout.WEST);
        toolbar.add(rightControls, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(headerRow, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        pencarian.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { tampilkan(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { tampilkan(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { tampilkan(); }
        });

        // Tabel
        table.setRowHeight(44);
        table.setFont(SwissBelTheme.FONT_BODY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(SwissBelTheme.FONT_BODY_BOLD);
        table.getTableHeader().setBackground(SOFT_BG);
        table.getTableHeader().setForeground(SwissBelTheme.TEXT_MUTED);
        table.setGridColor(CARD_BORDER);
        table.setSelectionBackground(new Color(246, 238, 220));
        table.setSelectionForeground(INK_DARK);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StatusCellRenderer());

        add(top, BorderLayout.NORTH);

        JPanel tableCard = SwissBelTheme.createCard();
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(16, 16, 14, 16)
        ));
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Daftar Reservasi");
        tableTitle.setFont(SwissBelTheme.FONT_SUBTITLE);
        tableTitle.setForeground(INK_DARK);
        cardHeader.add(tableTitle, BorderLayout.WEST);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionBar.setOpaque(false);
        tombol(actionBar, "Check-In", () -> status("CHECKIN"));
        tombol(actionBar, "Check-Out", () -> status("SELESAI"));
        tombol(actionBar, "Ubah Jadwal", () -> { if (pilih() != null) form(pilih()); });
        tombol(actionBar, "Batalkan", () -> status("BATAL"));
        tombol(actionBar, "Hapus", this::hapus);
        cardHeader.add(actionBar, BorderLayout.EAST);

        tableCard.add(cardHeader, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        info.setFont(SwissBelTheme.FONT_SMALL);
        info.setForeground(SwissBelTheme.TEXT_MUTED);
        tableCard.add(info, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);

        sinkronChipDariFilter();
        muat();

        new RealtimeWebSocketWorker(msg -> {
            if (msg.contains("\"RESERVASI\"") || msg.contains("\"PEMBAYARAN\"")) muat();
        }).execute();
    }

    private void sinkronChipDariFilter() {
        Object selected = filter.getSelectedItem();
        if (selected != null && filterChips.containsKey(selected.toString())) {
            filterChips.get(selected.toString()).setSelected(true);
        }
        refreshChipStyles();
    }

    private void refreshChipStyles() {
        for (Map.Entry<String, JToggleButton> entry : filterChips.entrySet()) {
            boolean active = entry.getValue().isSelected();
            JToggleButton chip = entry.getValue();
            chip.setBackground(active ? INK_DARK : Color.WHITE);
            chip.setForeground(active ? Color.WHITE : INK_DARK);
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(active ? INK_DARK : CARD_BORDER, 1),
                    new EmptyBorder(6, 12, 6, 12)
            ));
        }
    }

    public void muat() {
        String s = (String) filter.getSelectedItem();
        info.setText("Memuat...");
        controller.muatReservasi("SEMUA".equals(s) ? "" : s, list -> {
            data = list;
            tampilkan();
            info.setText(model.getRowCount() + " reservasi ditampilkan");
        }, info::setText);
    }

    private void tampilkan() {
        String q = pencarian.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (Reservasi r : data) {
            String gabung = (r.getId() + " " + r.getNamaTamu() + " " + r.getNomorKamar()).toLowerCase();
            if (!gabung.contains(q)) continue;
            model.addRow(new Object[]{r.getId(), r.getNamaTamu(), r.getNomorKamar(), r.getTglMasuk(),
                    r.getTglKeluar(), String.format("Rp %,.0f", r.getTotal()), r.getStatus()});
        }
    }

    private void tombol(JPanel bar, String teks, Runnable aksi) {
        JButton b = SwissBelTheme.createOutlineButton(teks);
        b.addActionListener(e -> aksi.run());
        bar.add(b);
    }

    private Reservasi pilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi terlebih dahulu.");
            return null;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
        for (Reservasi r : data) if (r.getId() == id) return r;
        return null;
    }

    private void form(Reservasi lama) {
        JTextField tamu = new JTextField(), kamar = new JTextField();
        JTextField masuk = new JTextField(), keluar = new JTextField(), catatan = new JTextField();
        List<Object> isi = new ArrayList<>();
        if (lama == null) {
            isi.addAll(List.of("ID Tamu", tamu, "ID Kamar", kamar));
        } else {
            masuk.setText(lama.getTglMasuk());
            keluar.setText(lama.getTglKeluar());
            catatan.setText(lama.getCatatan());
        }
        isi.addAll(List.of("Tanggal Masuk (yyyy-mm-dd)", masuk, "Tanggal Keluar (yyyy-mm-dd)", keluar, "Catatan", catatan));
        int ok = JOptionPane.showConfirmDialog(this, isi.toArray(), "Form Reservasi", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            Reservasi r = new Reservasi();
            if (lama == null) {
                r.setIdTamu(Integer.parseInt(tamu.getText().trim()));
                r.setIdKamar(Integer.parseInt(kamar.getText().trim()));
            }
            r.setTglMasuk(masuk.getText().trim());
            r.setTglKeluar(keluar.getText().trim());
            r.setCatatan(catatan.getText().trim());
            kirim(lama == null ? "POST" : "PUT", lama == null ? "/reservasi" : "/reservasi/" + lama.getId(), r);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Tamu dan ID Kamar harus angka.");
        }
    }

    private void status(String baru) {
        Reservasi r = pilih();
        if (r == null) return;
        Reservasi data = new Reservasi();
        data.setStatus(baru);
        kirim("PUT", "/reservasi/" + r.getId() + "/status", data);
    }

    private void hapus() {
        Reservasi r = pilih();
        if (r != null && JOptionPane.showConfirmDialog(this, "Hapus reservasi " + r.getId()
                + " beserta pembayarannya?", "Hapus", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            kirim("DELETE", "/reservasi/" + r.getId(), null);
        }
    }

    private void kirim(String method, String path, Object body) {
        controller.kirim(method, path, body, this::muat,
                err -> JOptionPane.showMessageDialog(this, err));
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
            lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
            String text = val == null ? "" : val.toString();

            if (!isSelected) {
                lbl.setBackground(Color.WHITE);
                lbl.setForeground(INK_DARK);
                if (col == 0) {
                    lbl.setForeground(OLIVE_ACCENT);
                } else if (col == 6) {
                    String upper = text.toUpperCase();
                    if (upper.contains("CHECKIN") || upper.contains("MENGINAP")) {
                        lbl.setBackground(LIVE_BG);
                        lbl.setForeground(LIVE_FG);
                    } else if (upper.contains("AKTIF") || upper.contains("MENUNGGU")) {
                        lbl.setBackground(Color.decode("#FEF3C7"));
                        lbl.setForeground(Color.decode("#92400E"));
                    } else if (upper.contains("BATAL")) {
                        lbl.setBackground(Color.decode("#FEE2E2"));
                        lbl.setForeground(Color.decode("#991B1B"));
                    } else {
                        lbl.setBackground(SOFT_BG);
                        lbl.setForeground(SwissBelTheme.TEXT_MUTED);
                    }
                }
            }
            return lbl;
        }
    }
}