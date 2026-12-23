package view.kamar;

import api.KamarApiClient;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kamar;
import view.theme.SwissBelTheme;

public class ManajemenKamarPanel extends JPanel {
    private static final String[] TIPE_OPTIONS = {
        "1 - Superior",
        "2 - Deluxe",
        "3 - Grand Deluxe",
        "4 - Premier",
        "5 - Junior Suite",
        "6 - Executive Suite"
    };
    private static final String[] STATUS_OPTIONS = {
        "Tersedia",
        "Terisi",
        "Dibersihkan",
        "Maintenance"
    };
    private static final String[] VIEW_OPTIONS = {
        "City View",
        "Street View",
        "Pool View",
        "Garden View"
    };
    private static final String[] CONNECTING_OPTIONS = {
        "Tidak",
        "Ya"
    };

    private final KamarApiClient apiClient;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(22);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{
        "Semua Status", "Tersedia", "Terisi", "Dibersihkan", "Maintenance"
    });
    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblReady = new JLabel("0");
    private final JLabel lblOccupied = new JLabel("0");
    private final JLabel lblCleaning = new JLabel("0");
    private final JButton btnRefresh;
    private final JButton btnAdd;
    private final JButton btnEdit;
    private final JButton btnStatus;
    private final JButton btnDelete;
    private final List<Kamar> cache = new ArrayList<>();
    private final List<Kamar> filteredCache = new ArrayList<>();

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
        kpiGrid.add(makeKpi("Total Kamar", lblTotal, "Tipe Kamar Aktif", new Color(0x18, 0x18, 0x1B)));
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

        btnAdd = new JButton("+ Tambah Kamar");
        btnAdd.setBackground(new Color(0x17, 0x17, 0x17));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addRoomDialog());

        btnEdit = new JButton("Edit Kamar");
        btnEdit.addActionListener(e -> editSelectedRoom());

        btnStatus = new JButton("Ubah Status");
        btnStatus.addActionListener(e -> changeStatusSelected());

        btnDelete = new JButton("Hapus");
        btnDelete.addActionListener(e -> deleteSelectedRoom());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(btnRefresh);
        rightActions.add(btnStatus);
        rightActions.add(btnEdit);
        rightActions.add(btnDelete);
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

        model = new DefaultTableModel(
            new String[]{"No. Kamar", "Tipe Kamar", "Lantai", "Harga / Malam", "View", "Connecting", "Status Kamar", "Aksi"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(42);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editSelectedRoom();
            }
        });

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refreshRoomsAsync();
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

    private void setActionsEnabled(boolean enabled) {
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled);
        btnEdit.setEnabled(enabled);
        btnStatus.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
    }

    public void refreshRoomsAsync() {
        setActionsEnabled(false);
        String oldText = btnRefresh.getText();
        btnRefresh.setText("Memuat...");

        new SwingWorker<List<Kamar>, Void>() {
            @Override
            protected List<Kamar> doInBackground() throws Exception {
                if (apiClient == null) return List.of();
                List<Kamar> list = invokeGetAllKamar();
                return list != null ? list : List.of();
            }

            @Override
            protected void done() {
                try {
                    cache.clear();
                    cache.addAll(get());
                    renderTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        ManajemenKamarPanel.this,
                        "Gagal memuat kamar: " + rootMessage(ex)
                    );
                } finally {
                    btnRefresh.setText(oldText);
                    setActionsEnabled(true);
                }
            }
        }.execute();
    }

    public void loadRooms() {
        cache.clear();
        if (apiClient != null) {
            try {
                List<Kamar> list = invokeGetAllKamar();
                if (list != null) cache.addAll(list);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memuat kamar: " + rootMessage(ex));
            }
        }
        renderTable();
    }

    private void renderTable() {
        String q = txtSearch.getText().trim().toLowerCase();
        String filter = String.valueOf(cmbStatus.getSelectedItem());
        model.setRowCount(0);
        filteredCache.clear();
        int ready = 0, occupied = 0, cleaning = 0;

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        rupiah.setMaximumFractionDigits(0);

        for (Kamar k : cache) {
            String st = k.getStatus() == null || k.getStatus().isBlank() ? "Tersedia" : k.getStatus();
            if ("Tersedia".equalsIgnoreCase(st) || "TERSEDIA".equalsIgnoreCase(st)) ready++;
            else if ("Terisi".equalsIgnoreCase(st) || "TERISI".equalsIgnoreCase(st)) occupied++;
            else cleaning++;

            String tipe = resolveTipeLabel(k);
            String viewStr = k.getView() == null || k.getView().isBlank() ? "-" : k.getView();
            String connStr = k.getConnectingRoom() == null || k.getConnectingRoom().isBlank() ? "Tidak" : k.getConnectingRoom();
            double harga = resolveHarga(k);

            boolean matchStatus = "Semua Status".equals(filter) || st.equalsIgnoreCase(filter);
            boolean matchQuery = q.isEmpty()
                || String.valueOf(k.getNomorKamar()).toLowerCase().contains(q)
                || tipe.toLowerCase().contains(q)
                || viewStr.toLowerCase().contains(q);

            if (matchStatus && matchQuery) {
                filteredCache.add(k);
                model.addRow(new Object[]{
                    k.getNomorKamar(),
                    tipe,
                    "Lantai " + k.getLantai(),
                    harga > 0 ? rupiah.format(harga) : "-",
                    viewStr,
                    connStr,
                    st,
                    "Klik 2x: Edit"
                });
            }
        }
        lblTotal.setText(String.valueOf(cache.size()));
        lblReady.setText(String.valueOf(ready));
        lblOccupied.setText(String.valueOf(occupied));
        lblCleaning.setText(String.valueOf(cleaning));
    }

    private void addRoomDialog() {
        Kamar form = openKamarForm(null);
        if (form == null) return;
        saveRoomAsync(form, false);
    }

    private void editSelectedRoom() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kamar terlebih dahulu.");
            return;
        }
        Kamar existing = filteredCache.get(r);
        Kamar updated = openKamarForm(existing);
        if (updated == null) return;
        saveRoomAsync(updated, true);
    }

    private void changeStatusSelected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kamar terlebih dahulu.");
            return;
        }
        Kamar target = filteredCache.get(r);
        String current = target.getStatus() == null ? "Tersedia" : target.getStatus();
        Object chosen = JOptionPane.showInputDialog(
            this,
            "Pilih status baru untuk kamar " + target.getNomorKamar() + ":",
            "Ubah Status Kamar",
            JOptionPane.PLAIN_MESSAGE,
            null,
            STATUS_OPTIONS,
            current
        );
        if (chosen == null) return;

        String nextStatus = chosen.toString().trim();
        Kamar copy = copyKamar(target);
        copy.setStatus(nextStatus);

        setActionsEnabled(false);
        new SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    if (apiClient == null) return true;
                    return invokeUpdateStatusOrRoom(copy, nextStatus);
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                    return false;
                }
            }

            @Override
            protected void done() {
                setActionsEnabled(true);
                boolean ok = false;
                try {
                    ok = Boolean.TRUE.equals(get());
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                }
                if (ok) {
                    target.setStatus(nextStatus);
                    renderTable();
                    JOptionPane.showMessageDialog(ManajemenKamarPanel.this, "Status kamar berhasil diperbarui.");
                } else {
                    JOptionPane.showMessageDialog(
                        ManajemenKamarPanel.this,
                        "Gagal update status" + (errorMsg != null ? ": " + errorMsg : "."),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void deleteSelectedRoom() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kamar terlebih dahulu.");
            return;
        }
        Kamar target = filteredCache.get(r);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus kamar " + target.getNomorKamar() + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        setActionsEnabled(false);
        new SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    if (apiClient == null) return true;
                    return invokeDeleteKamar(target);
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                    return false;
                }
            }

            @Override
            protected void done() {
                setActionsEnabled(true);
                boolean ok = false;
                try {
                    ok = Boolean.TRUE.equals(get());
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                }
                if (ok) {
                    cache.remove(target);
                    renderTable();
                    JOptionPane.showMessageDialog(ManajemenKamarPanel.this, "Kamar berhasil dihapus.");
                } else {
                    JOptionPane.showMessageDialog(
                        ManajemenKamarPanel.this,
                        "Gagal menghapus kamar" + (errorMsg != null ? ": " + errorMsg : "."),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void saveRoomAsync(Kamar kamar, boolean isEdit) {
        setActionsEnabled(false);
        new SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    if (apiClient == null) return true;
                    return isEdit ? invokeUpdateKamar(kamar) : invokeCreateKamar(kamar);
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                    return false;
                }
            }

            @Override
            protected void done() {
                setActionsEnabled(true);
                boolean ok = false;
                try {
                    ok = Boolean.TRUE.equals(get());
                } catch (Exception ex) {
                    errorMsg = rootMessage(ex);
                }
                if (ok) {
                    JOptionPane.showMessageDialog(
                        ManajemenKamarPanel.this,
                        isEdit ? "Data kamar berhasil diperbarui." : "Kamar baru berhasil ditambahkan."
                    );
                    refreshRoomsAsync();
                } else {
                    JOptionPane.showMessageDialog(
                        ManajemenKamarPanel.this,
                        "Gagal menyimpan kamar" + (errorMsg != null ? ": " + errorMsg : "."),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private Kamar openKamarForm(Kamar existing) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Tambah Kamar" : "Edit Data Kamar", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 390);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextField txtNomor = new JTextField(existing != null && existing.getNomorKamar() != null ? existing.getNomorKamar() : "");
        JComboBox<String> cmbTipe = new JComboBox<>(TIPE_OPTIONS);
        JSpinner spLantai = new JSpinner(new SpinnerNumberModel(existing != null && existing.getLantai() > 0 ? existing.getLantai() : 1, 1, 30, 1));
        JTextField txtHarga = new JTextField(existing != null && resolveHarga(existing) > 0 ? String.valueOf((long) resolveHarga(existing)) : "525000");
        JComboBox<String> cmbViewForm = new JComboBox<>(VIEW_OPTIONS);
        JComboBox<String> cmbConnForm = new JComboBox<>(CONNECTING_OPTIONS);
        JComboBox<String> cmbStatusForm = new JComboBox<>(STATUS_OPTIONS);

        if (existing != null) {
            int tipeIdx = Math.max(0, Math.min(TIPE_OPTIONS.length - 1, existing.getIdTipe() - 1));
            cmbTipe.setSelectedIndex(tipeIdx);
            if (existing.getView() != null) cmbViewForm.setSelectedItem(existing.getView());
            if (existing.getConnectingRoom() != null) cmbConnForm.setSelectedItem(existing.getConnectingRoom());
            if (existing.getStatus() != null) cmbStatusForm.setSelectedItem(existing.getStatus());
        }

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 6, 16));
        form.add(new JLabel("Nomor Kamar:"));
        form.add(txtNomor);
        form.add(new JLabel("Tipe Kamar:"));
        form.add(cmbTipe);
        form.add(new JLabel("Lantai:"));
        form.add(spLantai);
        form.add(new JLabel("Harga / Malam (Rp):"));
        form.add(txtHarga);
        form.add(new JLabel("View:"));
        form.add(cmbViewForm);
        form.add(new JLabel("Connecting Room:"));
        form.add(cmbConnForm);
        form.add(new JLabel("Status:"));
        form.add(cmbStatusForm);

        final Kamar[] result = new Kamar[1];
        JButton btnSave = new JButton("Simpan");
        JButton btnCancel = new JButton("Batal");

        btnSave.addActionListener(e -> {
            String nomor = txtNomor.getText().trim();
            if (nomor.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nomor kamar wajib diisi.");
                return;
            }
            double harga;
            try {
                harga = Double.parseDouble(txtHarga.getText().trim().replaceAll("[^0-9.]", ""));
                if (harga < 0) throw new NumberFormatException();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Harga per malam tidak valid.");
                return;
            }

            int idx = cmbTipe.getSelectedIndex();
            String tipeText = TIPE_OPTIONS[idx];
            String namaTipe = tipeText.contains(" - ") ? tipeText.substring(tipeText.indexOf(" - ") + 3) : tipeText;

            Kamar k = existing != null ? copyKamar(existing) : new Kamar();
            k.setNomorKamar(nomor);
            k.setIdTipe(idx + 1);
            k.setNamaTipe(namaTipe);
            k.setLantai((Integer) spLantai.getValue());
            k.setHargaPerMalam(harga);
            k.setView(String.valueOf(cmbViewForm.getSelectedItem()));
            k.setConnectingRoom(String.valueOf(cmbConnForm.getSelectedItem()));
            k.setStatus(String.valueOf(cmbStatusForm.getSelectedItem()));

            result[0] = k;
            dialog.dispose();
        });
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.add(btnCancel);
        actions.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
        return result[0];
    }

    private Kamar copyKamar(Kamar src) {
        Kamar copy = new Kamar();
        copy.setIdKamar(src.getIdKamar());
        copy.setNomorKamar(src.getNomorKamar());
        copy.setIdTipe(src.getIdTipe());
        copy.setNamaTipe(resolveTipeLabel(src));
        copy.setHargaPerMalam(resolveHarga(src));
        copy.setLantai(src.getLantai());
        copy.setStatus(src.getStatus());
        copy.setView(src.getView());
        copy.setConnectingRoom(src.getConnectingRoom());
        return copy;
    }

    private String resolveTipeLabel(Kamar k) {
        if (k.getNamaTipe() != null && !k.getNamaTipe().isBlank()) return k.getNamaTipe();
        String alt = callStr(k, "getTipeKamar", "getTipe", "getJenisKamar", "getKategori");
        return alt.isBlank() ? "Tipe " + Math.max(1, k.getIdTipe()) : alt;
    }

    private double resolveHarga(Kamar k) {
        if (k.getHargaPerMalam() > 0) return k.getHargaPerMalam();
        String alt = callStr(k, "getHarga", "getTarif");
        try { return Double.parseDouble(alt.replaceAll("[^0-9.]", "")); } catch (Exception e) { return 0; }
    }

    private String rootMessage(Throwable ex) {
        Throwable cur = ex;
        while (cur != null) {
            if (cur instanceof InvocationTargetException ite && ite.getTargetException() != null) {
                cur = ite.getTargetException();
                continue;
            }
            if (cur.getCause() != null && (cur.getMessage() == null || cur.getMessage().isBlank())) {
                cur = cur.getCause();
                continue;
            }
            if (cur.getMessage() != null && !cur.getMessage().isBlank()) {
                return cur.getMessage();
            }
            cur = cur.getCause();
        }
        return ex != null ? ex.toString() : "Kesalahan tidak diketahui";
    }

    @SuppressWarnings("unchecked")
    private List<Kamar> invokeGetAllKamar() throws Exception {
        for (String name : new String[]{"getAllKamar", "getAll"}) {
            try {
                Method m = apiClient.getClass().getMethod(name);
                Object res = m.invoke(apiClient);
                return (List<Kamar>) res;
            } catch (NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException("Method getAllKamar/getAll tidak ditemukan di KamarApiClient");
    }

    private boolean invokeCreateKamar(Kamar k) throws Exception {
        for (String name : new String[]{"createKamar", "create", "addKamar"}) {
            try {
                Method m = apiClient.getClass().getMethod(name, Kamar.class);
                Object res = m.invoke(apiClient, k);
                if (res instanceof Kamar created && created.getIdKamar() > 0) {
                    k.setIdKamar(created.getIdKamar());
                }
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException("Method createKamar/create tidak ditemukan di KamarApiClient");
    }

    private boolean invokeUpdateKamar(Kamar k) throws Exception {
        int id = k.getIdKamar() > 0 ? k.getIdKamar() : callInt(k, "getId", "getKamarId");
        if (id > 0) {
            try {
                Method m = apiClient.getClass().getMethod("updateKamar", int.class, Kamar.class);
                Object res = m.invoke(apiClient, id, k);
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
        }
        for (String name : new String[]{"updateKamar", "update"}) {
            try {
                Method m = apiClient.getClass().getMethod(name, Kamar.class);
                Object res = m.invoke(apiClient, k);
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException("Method updateKamar tidak ditemukan di KamarApiClient");
    }

    private boolean invokeDeleteKamar(Kamar k) throws Exception {
        int id = k.getIdKamar() > 0 ? k.getIdKamar() : callInt(k, "getId", "getKamarId");
        for (String name : new String[]{"deleteKamar", "delete"}) {
            try {
                Method m = apiClient.getClass().getMethod(name, int.class);
                Object res = m.invoke(apiClient, id);
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
            try {
                Method m = apiClient.getClass().getMethod(name, String.class);
                Object res = m.invoke(apiClient, String.valueOf(k.getNomorKamar()));
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException("Method deleteKamar/delete tidak ditemukan di KamarApiClient");
    }

    private boolean invokeUpdateStatusOrRoom(Kamar k, String status) throws Exception {
        for (String name : new String[]{"updateStatusKamar", "updateKamarStatus", "setStatusKamar"}) {
            try {
                Method m = apiClient.getClass().getMethod(name, int.class, String.class);
                m.invoke(apiClient, k.getIdKamar(), status);
                return true;
            } catch (NoSuchMethodException ignored) {}
            try {
                Method m = apiClient.getClass().getMethod(name, String.class, String.class);
                m.invoke(apiClient, String.valueOf(k.getNomorKamar()), status);
                return true;
            } catch (NoSuchMethodException ignored) {}
        }
        return invokeUpdateKamar(k);
    }

    private String callStr(Object obj, String... names) {
        if (obj == null) return "";
        for (String n : names) {
            try {
                Method m = obj.getClass().getMethod(n);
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
}