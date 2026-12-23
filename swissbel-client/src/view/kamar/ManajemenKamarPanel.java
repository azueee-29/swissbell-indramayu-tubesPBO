package view.kamar;

import api.KamarApiClient;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kamar;
import view.theme.SwissBelTheme;

public class ManajemenKamarPanel extends JPanel {
    private final KamarApiClient apiClient;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(22);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua Status", "Tersedia", "Terisi", "Dibersihkan", "Maintenance"});
    private final JLabel lblTotal = new JLabel("50");
    private final JLabel lblReady = new JLabel("11");
    private final JLabel lblOccupied = new JLabel("34");
    private final JLabel lblCleaning = new JLabel("5");
    private final JButton btnRefresh;
    private final List<Kamar> cache = new ArrayList<>();

    public ManajemenKamarPanel() {
        this(new KamarApiClient());
    }

    public ManajemenKamarPanel(KamarApiClient apiClient) {
        this.apiClient = apiClient;
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xF9, 0xF5, 0xEE));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel topWrap = new JPanel();
        topWrap.setOpaque(false);
        topWrap.setLayout(new BoxLayout(topWrap, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Manajemen Kamar");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel live = new JLabel("\u25CF Status Live");
        live.setFont(new Font("SansSerif", Font.BOLD, 11));
        live.setForeground(new Color(0x15, 0x80, 0x3D));
        live.setBackground(new Color(0xDC, 0xFC, 0xE7));
        live.setOpaque(true);
        live.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        titleRow.add(title);
        titleRow.add(live);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(0xE8, 0xF8, 0xEE));
        banner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBB, 0xF7, 0xD0)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel bText = new JLabel("<html><b>Notifikasi Housekeeping Live:</b> Kamar 204 (Superior Twin) dan 305 (Deluxe King) baru selesai dibersihkan dan siap untuk check-in.<br><span style='color:#15803D;font-size:11px'>Baru saja</span></html>");
        banner.add(bText, BorderLayout.CENTER);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(makeKpi("Total Kamar", lblTotal, "3 Tipe Kamar Aktif", new Color(0x18, 0x18, 0x1B)));
        kpiGrid.add(makeKpi("Tersedia (Ready)", lblReady, "Siap dipesan tamu", new Color(0x15, 0x80, 0x3D)));
        kpiGrid.add(makeKpi("Terisi (Occupied)", lblOccupied, "Okupansi aktif", new Color(0x85, 0x4D, 0x0E)));
        kpiGrid.add(makeKpi("Dibersihkan / Perbaikan", lblCleaning, "Cleaning & Maintenance", new Color(0xC2, 0x41, 0x0C)));
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);
        JPanel leftF = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftF.setOpaque(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nomor atau tipe kamar...");
        txtSearch.addActionListener(e -> renderTable());
        cmbStatus.addActionListener(e -> renderTable());
        leftF.add(txtSearch);
        leftF.add(cmbStatus);

        btnRefresh = view.common.RefreshButtonHelper.create("Refresh", e -> refreshRoomsAsync());

        JButton btnAdd = new JButton("+ Tambah Kamar");
        btnAdd.setBackground(new Color(0x17, 0x17, 0x17));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> JOptionPane.showMessageDialog(this, "Gunakan endpoint/form tambah kamar sesuai backend."));

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(btnRefresh);
        rightActions.add(btnAdd);

        filterRow.add(leftF, BorderLayout.WEST);
        filterRow.add(rightActions, BorderLayout.EAST);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        topWrap.add(titleRow);
        topWrap.add(Box.createVerticalStrut(10));
        topWrap.add(banner);
        topWrap.add(Box.createVerticalStrut(12));
        topWrap.add(kpiGrid);
        topWrap.add(Box.createVerticalStrut(12));
        topWrap.add(filterRow);
        add(topWrap, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"No. Kamar", "Tipe Kamar", "Lantai", "Harga / Malam", "Status Kamar", "Aksi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(42);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) changeStatusSelected();
            }
        });

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadRooms();
    }

    private JPanel makeKpi(String heading, JLabel val, String sub, Color color) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE7, 0xE0, 0xD5)),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        JLabel h = new JLabel(heading);
        h.setFont(new Font("SansSerif", Font.PLAIN, 12));
        val.setFont(new Font("SansSerif", Font.BOLD, 24));
        val.setForeground(color);
        JLabel s = new JLabel(sub);
        s.setFont(new Font("SansSerif", Font.PLAIN, 11));
        s.setForeground(new Color(0x71, 0x71, 0x7A));
        p.add(h); p.add(Box.createVerticalStrut(4)); p.add(val); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }

    public void refreshRoomsAsync() {
        btnRefresh.setEnabled(false);
        String oldText = btnRefresh.getText();
        btnRefresh.setText("Memuat...");

        new SwingWorker<List<Kamar>, Void>() {
            @Override
            protected List<Kamar> doInBackground() throws Exception {
                if (apiClient == null) return List.of();
                List<Kamar> list = apiClient.getAllKamar();
                return list != null ? list : List.of();
            }

            @Override
            protected void done() {
                try {
                    cache.clear();
                    cache.addAll(get());
                    renderTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ManajemenKamarPanel.this, "Gagal memuat kamar: " + ex.getMessage());
                } finally {
                    btnRefresh.setText(oldText);
                    btnRefresh.setEnabled(true);
                }
            }
        }.execute();
    }

    public void loadRooms() {
        cache.clear();
        if (apiClient != null) {
            try {
                List<Kamar> list = apiClient.getAllKamar();
                if (list != null) cache.addAll(list);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memuat kamar: " + ex.getMessage());
            }
        }
        renderTable();
    }

    private void renderTable() {
        String q = txtSearch.getText().trim().toLowerCase();
        String filter = String.valueOf(cmbStatus.getSelectedItem());
        model.setRowCount(0);
        int ready = 0, occupied = 0, cleaning = 0;

        for (Kamar k : cache) {
            String st = k.getStatus() == null ? "Tersedia" : k.getStatus();
            if ("Tersedia".equalsIgnoreCase(st)) ready++;
            else if ("Terisi".equalsIgnoreCase(st)) occupied++;
            else cleaning++;

            boolean matchStatus = "Semua Status".equals(filter) || st.equalsIgnoreCase(filter);
            boolean matchQuery = q.isEmpty()
                || String.valueOf(k.getNomorKamar()).toLowerCase().contains(q)
                || String.valueOf(callStr(k, "getTipeKamar", "getTipe", "getJenisKamar", "getKategori")).toLowerCase().contains(q);

            if (matchStatus && matchQuery) {
                model.addRow(new Object[]{
                    k.getNomorKamar(), callStr(k, "getTipeKamar", "getTipe", "getJenisKamar", "getKategori"), "Lantai " + k.getLantai(),
                    (callStr(k, "getHarga", "getHargaPerMalam", "getTarif").isBlank() ? "-" : "Rp " + callStr(k, "getHarga", "getHargaPerMalam", "getTarif")), st, "Klik 2x: Ubah Status"
                });
            }
        }
        lblTotal.setText(String.valueOf(cache.size()));
        lblReady.setText(String.valueOf(ready));
        lblOccupied.setText(String.valueOf(occupied));
        lblCleaning.setText(String.valueOf(cleaning));
    }

    private String callStr(Object obj, String... names) {
        if (obj == null) return "";
        for (String n : names) {
            try {
                java.lang.reflect.Method m = obj.getClass().getMethod(n);
                Object v = m.invoke(obj);
                if (v != null) return String.valueOf(v);
            } catch (Exception ignored) {}
        }
        return "";
    }

    private int callInt(Object obj, String... names) {
        String s = callStr(obj, names);
        try { return Integer.parseInt(s.replaceAll("[^0-9-]", "")); } catch (Exception e) { return 0; }
    }

    private void invokeUpdateStatus(Kamar k, String status) throws Exception {
        for (String name : new String[]{"updateStatusKamar", "updateKamarStatus", "setStatusKamar"}) {
            try {
                java.lang.reflect.Method m = apiClient.getClass().getMethod(name, int.class, String.class);
                m.invoke(apiClient, callInt(k, "getId", "getIdKamar", "getKamarId"), status);
                return;
            } catch (NoSuchMethodException ignored) {}
            try {
                java.lang.reflect.Method m = apiClient.getClass().getMethod(name, String.class, String.class);
                m.invoke(apiClient, callStr(k, "getNomorKamar", "getId", "getIdKamar"), status);
                return;
            } catch (NoSuchMethodException ignored) {}
        }
    }

    private void changeStatusSelected() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        String nomor = String.valueOf(model.getValueAt(r, 0));
        String next = JOptionPane.showInputDialog(this, "Status baru untuk kamar " + nomor + ":", model.getValueAt(r, 4));
        if (next != null && !next.isBlank()) {
            for (Kamar k : cache) {
                if (String.valueOf(k.getNomorKamar()).equals(nomor)) {
                    try {
                        if (apiClient != null) invokeUpdateStatus(k, next.trim());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Gagal update status: " + ex.getMessage());
                        return;
                    }
                    k.setStatus(next.trim());
                    break;
                }
            }
            renderTable();
        }
    }
}