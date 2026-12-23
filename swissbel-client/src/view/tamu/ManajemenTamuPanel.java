package view.tamu;

import api.TamuApiClient;
import java.awt.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Tamu;
import view.common.RefreshButtonHelper;
import view.theme.SwissBelTheme;

public class ManajemenTamuPanel extends JPanel {
    private static final String[] GENDER_OPTIONS = {"Laki-laki", "Perempuan"};

    private final TamuApiClient apiClient;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(24);
    private final JLabel lblTotalTamu = new JLabel("0");
    private final JLabel lblDetailNama = new JLabel("Pilih tamu");
    private final JTextArea txtDetailInfo = new JTextArea("Klik baris tamu untuk melihat ringkasan dan riwayat menginap.");
    private final JButton btnRefresh;
    private final JButton btnAdd;
    private final JButton btnEdit;
    private final JButton btnDelete;
    private final List<Tamu> cache = new ArrayList<>();
    private final List<Tamu> filteredCache = new ArrayList<>();

    public ManajemenTamuPanel() {
        this(new TamuApiClient());
    }

    public ManajemenTamuPanel(TamuApiClient apiClient) {
        this.apiClient = apiClient;
        setLayout(new BorderLayout(14, 14));
        setBackground(new Color(0xF9, 0xF5, 0xEE));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header & Filter
        JPanel topWrap = new JPanel();
        topWrap.setOpaque(false);
        topWrap.setLayout(new BoxLayout(topWrap, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Manajemen Tamu");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel badge = new JLabel("\u25CF Status Live");
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(new Color(0x15, 0x80, 0x3D));
        badge.setBackground(new Color(0xDC, 0xFC, 0xE7));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        titleRow.add(title);
        titleRow.add(badge);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);
        JPanel leftF = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftF.setOpaque(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama tamu, NIK, atau no. telepon...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderTable(); }
            @Override public void removeUpdate(DocumentEvent e) { renderTable(); }
            @Override public void changedUpdate(DocumentEvent e) { renderTable(); }
        });
        lblTotalTamu.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTotalTamu.setForeground(new Color(0x52, 0x52, 0x5B));
        leftF.add(txtSearch);
        leftF.add(lblTotalTamu);

        btnRefresh = RefreshButtonHelper.create("Refresh", e -> refreshTamuAsync());

        btnAdd = new JButton("+ Input Data Tamu");
        btnAdd.setBackground(new Color(0x17, 0x17, 0x17));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addTamuDialog());

        btnEdit = new JButton("Edit Tamu");
        btnEdit.addActionListener(e -> editSelectedTamu());

        btnDelete = new JButton("Hapus");
        btnDelete.addActionListener(e -> deleteSelectedTamu());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(btnRefresh);
        rightActions.add(btnEdit);
        rightActions.add(btnDelete);
        rightActions.add(btnAdd);

        filterRow.add(leftF, BorderLayout.WEST);
        filterRow.add(rightActions, BorderLayout.EAST);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        topWrap.add(titleRow);
        topWrap.add(Box.createVerticalStrut(12));
        topWrap.add(filterRow);
        add(topWrap, BorderLayout.NORTH);

        // Tabel Tamu
        model = new DefaultTableModel(
            new String[]{"Nama Tamu", "Jenis Kelamin", "NIK", "No. Telepon", "Email", "Total Menginap"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetailCardAsync();
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editSelectedTamu();
            }
        });

        JPanel tableCard = SwissBelTheme.createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // Panel Ringkasan & Riwayat
        JPanel detailCard = SwissBelTheme.createCard();
        detailCard.setLayout(new BorderLayout(0, 8));
        detailCard.setBackground(Color.WHITE);
        detailCard.setPreferredSize(new Dimension(290, 0));
        detailCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel detailHeader = new JPanel();
        detailHeader.setOpaque(false);
        detailHeader.setLayout(new BoxLayout(detailHeader, BoxLayout.Y_AXIS));
        JLabel detailHeading = new JLabel("Ringkasan & Riwayat Tamu");
        detailHeading.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblDetailNama.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblDetailNama.setForeground(new Color(0x18, 0x18, 0x1B));
        detailHeader.add(detailHeading);
        detailHeader.add(Box.createVerticalStrut(8));
        detailHeader.add(lblDetailNama);

        txtDetailInfo.setEditable(false);
        txtDetailInfo.setLineWrap(true);
        txtDetailInfo.setWrapStyleWord(true);
        txtDetailInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtDetailInfo.setForeground(new Color(0x52, 0x52, 0x5B));
        txtDetailInfo.setBackground(Color.WHITE);

        detailCard.add(detailHeader, BorderLayout.NORTH);
        detailCard.add(new JScrollPane(txtDetailInfo), BorderLayout.CENTER);
        add(detailCard, BorderLayout.EAST);

        refreshTamuAsync();
    }

    private void setActionsEnabled(boolean enabled) {
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled);
        btnEdit.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
    }

    // Read
    public void refreshTamuAsync() {
        setActionsEnabled(false);
        String oldText = btnRefresh.getText();
        btnRefresh.setText("Memuat...");
        final String querySnapshot = txtSearch.getText().trim();

        new SwingWorker<List<Tamu>, Void>() {
            @Override
            protected List<Tamu> doInBackground() throws Exception {
                if (apiClient == null) return List.of();
                List<Tamu> list = invokeGetAllTamu(querySnapshot);
                return list != null ? list : List.of();
            }

            @Override
            protected void done() {
                try {
                    cache.clear();
                    cache.addAll(get());
                    renderTable();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                        ManajemenTamuPanel.this,
                        "Gagal memuat tamu: " + cause.getMessage()
                    );
                } finally {
                    btnRefresh.setText(oldText);
                    setActionsEnabled(true);
                }
            }
        }.execute();
    }

    private void renderTable() {
        String q = txtSearch.getText().trim().toLowerCase();
        model.setRowCount(0);
        filteredCache.clear();

        for (Tamu t : cache) {
            String nama = safeStr(t.getNamaLengkap());
            String gender = normalizeGenderLabel(t.getJenisKelamin());
            String nik = safeStr(t.getNik());
            String telp = safeStr(t.getNoTelp());
            String email = safeStr(t.getEmail());

            boolean match = q.isEmpty()
                || nama.toLowerCase().contains(q)
                || gender.toLowerCase().contains(q)
                || nik.toLowerCase().contains(q)
                || telp.toLowerCase().contains(q)
                || email.toLowerCase().contains(q);

            if (match) {
                filteredCache.add(t);
                model.addRow(new Object[]{
                    nama,
                    gender,
                    nik,
                    telp,
                    email,
                    t.getTotalMenginap() + "x Menginap"
                });
            }
        }
        lblTotalTamu.setText("Total: " + filteredCache.size() + " tamu");
        updateDetailCardAsync();
    }

    private void updateDetailCardAsync() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            lblDetailNama.setText("Pilih tamu");
            txtDetailInfo.setText("Klik baris tamu untuk melihat ringkasan dan riwayat menginap.");
            return;
        }
        Tamu t = filteredCache.get(r);
        lblDetailNama.setText(safeStr(t.getNamaLengkap()));

        String baseInfo =
            "Jenis Kelamin : " + normalizeGenderLabel(t.getJenisKelamin()) + "\n"
            + "NIK           : " + safeStr(t.getNik()) + "\n"
            + "Telepon       : " + safeStr(t.getNoTelp()) + "\n"
            + "Email         : " + safeStr(t.getEmail()) + "\n"
            + "Alamat        : " + safeStr(t.getAlamat()) + "\n"
            + "Total Menginap: " + t.getTotalMenginap() + "x\n\n"
            + "Riwayat Menginap:\n";

        txtDetailInfo.setText(baseInfo + "Memuat riwayat...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return loadRiwayatText(t.getIdTamu());
            }

            @Override
            protected void done() {
                try {
                    if (table.getSelectedRow() == r) {
                        txtDetailInfo.setText(baseInfo + get());
                    }
                } catch (Exception ignored) {
                    txtDetailInfo.setText(baseInfo + "- Tidak dapat memuat riwayat.");
                }
            }
        }.execute();
    }

    private String loadRiwayatText(int idTamu) {
        if (apiClient == null || idTamu <= 0) return "- Belum ada riwayat.";
        try {
            Method m = apiClient.getClass().getMethod("getRiwayat", int.class);
            Object res = m.invoke(apiClient, idTamu);
            if (!(res instanceof List<?> list) || list.isEmpty()) {
                return "- Belum ada riwayat menginap.";
            }
            StringBuilder sb = new StringBuilder();
            for (Object item : list) {
                sb.append("- ").append(item).append("\n");
            }
            return sb.toString().trim();
        } catch (Exception ex) {
            return "- Riwayat belum tersedia.";
        }
    }

    // Create
    private void addTamuDialog() {
        Tamu form = openTamuForm(null);
        if (form == null) return;
        saveTamuAsync(form, false);
    }

    // Update
    private void editSelectedTamu() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris tamu terlebih dahulu.");
            return;
        }
        Tamu existing = filteredCache.get(r);
        Tamu updated = openTamuForm(existing);
        if (updated == null) return;
        saveTamuAsync(updated, true);
    }

    // Delete
    private void deleteSelectedTamu() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= filteredCache.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris tamu terlebih dahulu.");
            return;
        }
        Tamu target = filteredCache.get(r);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data tamu \"" + safeStr(target.getNamaLengkap()) + "\"?",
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
                    return invokeDeleteTamu(target);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    errorMsg = cause.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                setActionsEnabled(true);
                if (Boolean.TRUE.equals(safeGet(this))) {
                    cache.remove(target);
                    renderTable();
                    JOptionPane.showMessageDialog(ManajemenTamuPanel.this, "Data tamu berhasil dihapus.");
                } else {
                    JOptionPane.showMessageDialog(
                        ManajemenTamuPanel.this,
                        "Gagal menghapus tamu" + (errorMsg != null ? ": " + errorMsg : "."),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    // Save Create / Update
    private void saveTamuAsync(Tamu tamu, boolean isEdit) {
        setActionsEnabled(false);
        new SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    if (apiClient == null) return true;
                    return isEdit ? invokeUpdateTamu(tamu) : invokeCreateTamu(tamu);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    errorMsg = cause.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                setActionsEnabled(true);
                if (Boolean.TRUE.equals(safeGet(this))) {
                    if (isEdit) {
                        for (int i = 0; i < cache.size(); i++) {
                            if (cache.get(i) == tamu || (tamu.getIdTamu() > 0 && cache.get(i).getIdTamu() == tamu.getIdTamu())) {
                                cache.set(i, tamu);
                                break;
                            }
                        }
                    } else {
                        cache.add(0, tamu);
                    }
                    renderTable();
                    JOptionPane.showMessageDialog(
                        ManajemenTamuPanel.this,
                        isEdit ? "Data tamu berhasil diperbarui." : "Data tamu baru berhasil ditambahkan."
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        ManajemenTamuPanel.this,
                        "Gagal menyimpan tamu" + (errorMsg != null ? ": " + errorMsg : "."),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    // Form Dialog
    private Tamu openTamuForm(Tamu existing) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Input Data Tamu" : "Edit Data Tamu", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(430, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextField txtNama = new JTextField(existing != null ? safeStr(existing.getNamaLengkap()) : "");
        JTextField txtNik = new JTextField(existing != null ? safeStr(existing.getNik()) : "");
        JTextField txtTelp = new JTextField(existing != null ? safeStr(existing.getNoTelp()) : "");
        JTextField txtEmail = new JTextField(existing != null ? safeStr(existing.getEmail()) : "");
        JComboBox<String> cmbGender = new JComboBox<>(GENDER_OPTIONS);
        JTextArea txtAlamat = new JTextArea(existing != null ? safeStr(existing.getAlamat()) : "", 3, 20);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        if (existing != null) {
            cmbGender.setSelectedItem(normalizeGenderLabel(existing.getJenisKelamin()));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 6, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Nama Lengkap:", txtNama);
        addFormRow(form, gbc, 1, "NIK:", txtNik);
        addFormRow(form, gbc, 2, "No. Telepon:", txtTelp);
        addFormRow(form, gbc, 3, "Email:", txtEmail);
        addFormRow(form, gbc, 4, "Jenis Kelamin:", cmbGender);
        addFormRow(form, gbc, 5, "Alamat:", new JScrollPane(txtAlamat));

        final Tamu[] result = new Tamu[1];
        JButton btnSave = new JButton("Simpan");
        JButton btnCancel = new JButton("Batal");

        btnSave.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String nik = txtNik.getText().trim();
            if (nama.isEmpty() || nik.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama lengkap dan NIK wajib diisi.");
                return;
            }
            Tamu t = existing != null ? copyTamu(existing) : new Tamu();
            t.setNamaLengkap(nama);
            t.setNik(nik);
            t.setNoTelp(txtTelp.getText().trim());
            t.setEmail(txtEmail.getText().trim());
            t.setJenisKelamin("Perempuan".equals(String.valueOf(cmbGender.getSelectedItem())) ? "P" : "L");
            t.setAlamat(txtAlamat.getText().trim());
            result[0] = t;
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

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        form.add(comp, gbc);
    }

    // Helpers
    private Tamu copyTamu(Tamu src) {
        Tamu copy = new Tamu();
        copy.setIdTamu(src.getIdTamu());
        copy.setNamaLengkap(src.getNamaLengkap());
        copy.setNik(src.getNik());
        copy.setNoTelp(src.getNoTelp());
        copy.setEmail(src.getEmail());
        copy.setAlamat(src.getAlamat());
        copy.setJenisKelamin(src.getJenisKelamin());
        copy.setTotalMenginap(src.getTotalMenginap());
        return copy;
    }

    private String normalizeGenderLabel(String raw) {
        if (raw == null) return "Laki-laki";
        String g = raw.trim().toUpperCase();
        if (g.equals("P") || g.equals("F") || g.contains("PEREMPUAN") || g.contains("WANITA")) {
            return "Perempuan";
        }
        return "Laki-laki";
    }

    private String safeStr(String s) {
        return s == null ? "" : s;
    }

    private Boolean safeGet(SwingWorker<Boolean, Void> worker) {
        try { return worker.get(); } catch (Exception e) { return false; }
    }

    @SuppressWarnings("unchecked")
    private List<Tamu> invokeGetAllTamu(String query) throws Exception {
        try {
            Method m = apiClient.getClass().getMethod("getAll", String.class);
            return (List<Tamu>) m.invoke(apiClient, query);
        } catch (NoSuchMethodException ignored) {}
        try {
            Method m = apiClient.getClass().getMethod("getAllTamu");
            return (List<Tamu>) m.invoke(apiClient);
        } catch (NoSuchMethodException ignored) {}
        Method m = apiClient.getClass().getMethod("getAll");
        return (List<Tamu>) m.invoke(apiClient);
    }

    private int resolveTamuId(Tamu t) {
        if (t == null) return 0;
        if (t.getIdTamu() > 0) return t.getIdTamu();

        try {
            List<Tamu> candidates = new ArrayList<>();
            for (String key : new String[]{t.getNik(), t.getEmail(), t.getNamaLengkap()}) {
                if (key == null || key.isBlank()) continue;
                try {
                    List<Tamu> found = invokeGetAllTamu(key.trim());
                    if (found != null) candidates.addAll(found);
                } catch (Exception ignored) {}
            }
            for (Tamu c : candidates) {
                if (c == null || c.getIdTamu() <= 0) continue;
                if (t.getNik() != null && !t.getNik().isBlank() && t.getNik().trim().equals(safeStr(c.getNik()).trim())) {
                    return c.getIdTamu();
                }
                if (t.getEmail() != null && !t.getEmail().isBlank() && t.getEmail().trim().equalsIgnoreCase(safeStr(c.getEmail()).trim())) {
                    return c.getIdTamu();
                }
            }
            for (Tamu c : candidates) {
                if (c != null && c.getIdTamu() > 0
                    && t.getNamaLengkap() != null && !t.getNamaLengkap().isBlank()
                    && t.getNamaLengkap().trim().equalsIgnoreCase(safeStr(c.getNamaLengkap()).trim())) {
                    return c.getIdTamu();
                }
            }
        } catch (Exception ignored) {}
        return 0;
    }

    private boolean invokeCreateTamu(Tamu t) throws Exception {
        try {
            Method m = apiClient.getClass().getMethod("create", Tamu.class);
            Object res = m.invoke(apiClient, t);
            if (res instanceof Tamu created) {
                if (created.getIdTamu() > 0) t.setIdTamu(created.getIdTamu());
                return true;
            }
            return !(res instanceof Boolean) || (Boolean) res;
        } catch (NoSuchMethodException ignored) {}
        Method m = apiClient.getClass().getMethod("createTamu", Tamu.class);
        Object res = m.invoke(apiClient, t);
        if (res instanceof Tamu created && created.getIdTamu() > 0) {
            t.setIdTamu(created.getIdTamu());
        }
        return !(res instanceof Boolean) || (Boolean) res;
    }

    private boolean invokeUpdateTamu(Tamu t) throws Exception {
        int id = resolveTamuId(t);
        if (id <= 0) {
            throw new IllegalArgumentException("ID tamu tidak valid (0) saat update");
        }
        t.setIdTamu(id);

        try {
            Method m = apiClient.getClass().getMethod("update", int.class, Tamu.class);
            Object res = m.invoke(apiClient, id, t);
            if (res instanceof Tamu updated) {
                if (updated.getIdTamu() > 0) t.setIdTamu(updated.getIdTamu());
                return true;
            }
            return !(res instanceof Boolean) || (Boolean) res;
        } catch (NoSuchMethodException ignored) {}
        Method m = apiClient.getClass().getMethod("updateTamu", Tamu.class);
        Object res = m.invoke(apiClient, t);
        if (res instanceof Tamu updated && updated.getIdTamu() > 0) {
            t.setIdTamu(updated.getIdTamu());
        }
        return !(res instanceof Boolean) || (Boolean) res;
    }

    private boolean invokeDeleteTamu(Tamu t) throws Exception {
        int id = resolveTamuId(t);
        if (id <= 0) {
            throw new IllegalArgumentException("ID tamu tidak valid");
        }
        t.setIdTamu(id);

        for (String name : new String[]{"delete", "deleteTamu"}) {
            try {
                Method m = apiClient.getClass().getMethod(name, int.class);
                Object res = m.invoke(apiClient, id);
                return !(res instanceof Boolean) || (Boolean) res;
            } catch (NoSuchMethodException ignored) {}
        }
        throw new UnsupportedOperationException("Endpoint/method delete belum tersedia di TamuApiClient.");
    }
}
