package view.kamar;

import api.KamarApiClient;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Kamar;
import view.theme.SwissBelTheme;

public class ManajemenKamarPanel extends JPanel {

    private final KamarApiClient apiClient = new KamarApiClient();
    private final List<Kamar> allKamar = new ArrayList<>();

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblReady = new JLabel("0");
    private final JLabel lblOccupied = new JLabel("0");
    private final JLabel lblCleaning = new JLabel("0");

    private final JLabel lblSubTotal = new JLabel("0 Tipe Kamar Aktif");
    private final JLabel lblSubOccupied = new JLabel("Okupansi 0%");
    private final JLabel lblSubCleaning =
            new JLabel("0 Cleaning · 0 Maintenance");

    private final JLabel lblBanner = new JLabel(
            "Notifikasi Housekeeping Live: Sinkronisasi status kamar siap digunakan."
    );

    private final JTextField txtSearch = new JTextField();

    private final JComboBox<String> cmbStatus =
            new JComboBox<>(new String[]{
                    "Semua Status",
                    "Tersedia",
                    "Terisi",
                    "Dibersihkan",
                    "Maintenance"
            });

    private final DefaultTableModel tableModel;
    private final JTable table;

    public ManajemenKamarPanel() {

        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xFB, 0xF8, 0xF3));
        setBorder(new EmptyBorder(22, 24, 22, 24));

    
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel titleWrap = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );
        titleWrap.setOpaque(false);

        JLabel title = new JLabel("Manajemen Kamar");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x1F, 0x1D, 0x1A));

        JLabel liveBadge = new JLabel("• Status Live");
        liveBadge.setOpaque(true);
        liveBadge.setBackground(new Color(0xDC, 0xFC, 0xE7));
        liveBadge.setForeground(new Color(0x15, 0x80, 0x3D));
        liveBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        liveBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        titleWrap.add(title);
        titleWrap.add(liveBadge);

        headerRow.add(titleWrap, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBackground(Color.WHITE);

        btnRefresh.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(0xE8, 0xE1, 0xD5),
                                1,
                                true
                        ),
                        new EmptyBorder(7, 14, 7, 14)
                )
        );

        btnRefresh.addActionListener(e -> loadData());
        headerRow.add(btnRefresh, BorderLayout.EAST);

        topStack.add(headerRow);
        topStack.add(Box.createVerticalStrut(12));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(0xE9, 0xF9, 0xEF));

        banner.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(0xB8, 0xE8, 0xC8),
                                1,
                                true
                        ),
                        new EmptyBorder(10, 14, 10, 14)
                )
        );

        lblBanner.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblBanner.setForeground(new Color(0x14, 0x53, 0x2D));

        banner.add(lblBanner, BorderLayout.WEST);

        topStack.add(banner);
        topStack.add(Box.createVerticalStrut(14));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);

        kpiGrid.add(createKpiCard(
                "Total Kamar",
                lblTotal,
                lblSubTotal,
                new Color(0x1F, 0x1D, 0x1A)
        ));

        kpiGrid.add(createKpiCard(
                "Tersedia (Ready)",
                lblReady,
                new JLabel("Siap dipesan tamu"),
                new Color(0x15, 0x80, 0x3D)
        ));

        kpiGrid.add(createKpiCard(
                "Terisi (Occupied)",
                lblOccupied,
                lblSubOccupied,
                new Color(0x9A, 0x6B, 0x12)
        ));

        kpiGrid.add(createKpiCard(
                "Dibersihkan / Perbaikan",
                lblCleaning,
                lblSubCleaning,
                new Color(0xC2, 0x41, 0x0C)
        ));

        topStack.add(kpiGrid);
        topStack.add(Box.createVerticalStrut(14));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel leftFilter = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        leftFilter.setOpaque(false);

        txtSearch.setPreferredSize(new Dimension(260, 36));

        txtSearch.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(0xE8, 0xE1, 0xD5),
                                1,
                                true
                        ),
                        new EmptyBorder(6, 10, 6, 10)
                )
        );

        txtSearch.addActionListener(e -> applyFilter());

        cmbStatus.setPreferredSize(new Dimension(160, 36));
        cmbStatus.setBackground(Color.WHITE);
        cmbStatus.addActionListener(e -> applyFilter());

        leftFilter.add(txtSearch);
        leftFilter.add(cmbStatus);

        JButton btnAdd = new JButton("+ Tambah Kamar");
        btnAdd.setBackground(SwissBelTheme.SIDEBAR_BG);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(new EmptyBorder(9, 16, 9, 16));
        btnAdd.addActionListener(e -> onTambahKamar());

        toolbar.add(leftFilter, BorderLayout.WEST);
        toolbar.add(btnAdd, BorderLayout.EAST);

        topStack.add(toolbar);

        add(topStack, BorderLayout.NORTH);


        String[] cols = {
                "ID",
                "No. Kamar",
                "Tipe Kamar",
                "Lantai",
                "Harga / Malam",
                "Status Kamar"
        };

        tableModel = new DefaultTableModel(cols, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.setSelectionBackground(
                new Color(0xF5, 0xF0, 0xE6)
        );

        table.setSelectionForeground(
                new Color(0x1F, 0x1D, 0x1A)
        );

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        table.getTableHeader().setBackground(
                new Color(0xF3, 0xEE, 0xE5)
        );

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );


        table.getColumnModel().getColumn(5)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {

                JLabel lbl = (JLabel)
                        super.getTableCellRendererComponent(
                                tbl,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                String status = value == null
                        ? ""
                        : value.toString();

                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                lbl.setOpaque(true);

                String lower = status.toLowerCase(Locale.ROOT);

                if (lower.contains("tersedia")
                        || lower.contains("ready")) {

                    lbl.setBackground(
                            new Color(0xDC, 0xFC, 0xE7)
                    );

                    lbl.setForeground(
                            new Color(0x15, 0x80, 0x3D)
                    );

                } else if (lower.contains("terisi")
                        || lower.contains("occupied")) {

                    lbl.setBackground(
                            new Color(0xFE, 0xF3, 0xC7)
                    );

                    lbl.setForeground(
                            new Color(0x92, 0x40, 0x0E)
                    );

                } else if (lower.contains("bersih")
                        || lower.contains("clean")) {

                    lbl.setBackground(
                            new Color(0xE0, 0xF2, 0xFE)
                    );

                    lbl.setForeground(
                            new Color(0x03, 0x69, 0xA1)
                    );

                } else {

                    lbl.setBackground(
                            new Color(0xFE, 0xE2, 0xE2)
                    );

                    lbl.setForeground(
                            new Color(0xB9, 0x1C, 0x1C)
                    );
                }

                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
                new LineBorder(
                        new Color(0xE8, 0xE1, 0xD5),
                        1,
                        true
                )
        );

        scroll.getViewport().setBackground(Color.WHITE);


        JPanel actionBar = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 8)
        );
        actionBar.setOpaque(false);

        JButton btnStatus = new JButton("Ubah Status");
        btnStatus.addActionListener(e -> onUbahStatus());

        JButton btnDelete = new JButton("Hapus");
        btnDelete.addActionListener(e -> onHapusKamar());

        actionBar.add(btnStatus);
        actionBar.add(btnDelete);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);

        centerWrap.add(scroll, BorderLayout.CENTER);
        centerWrap.add(actionBar, BorderLayout.SOUTH);

        add(centerWrap, BorderLayout.CENTER);

        loadData();
    }

    private JPanel createKpiCard(
            String title,
            JLabel valueLbl,
            JLabel subLbl,
            Color valueColor
    ) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(0xE8, 0xE1, 0xD5),
                                1,
                                true
                        ),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setForeground(new Color(0x6E, 0x67, 0x5F));

        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLbl.setForeground(valueColor);

        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLbl.setForeground(new Color(0x6E, 0x67, 0x5F));

        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);

        return card;
    }

    public void loadData() {

        new SwingWorker<List<Kamar>, Void>() {

            @Override
            protected List<Kamar> doInBackground()
                    throws Exception {

                return apiClient.getAllKamar();
            }

            @Override
            protected void done() {

                try {

                    List<Kamar> hasil = get();

                    allKamar.clear();
                    allKamar.addAll(hasil);

                    updateKpi();
                    applyFilter();

                    lblBanner.setText(
                            "Notifikasi Housekeeping Live: "
                            + "Data kamar tersinkron ("
                            + allKamar.size()
                            + " unit)."
                    );

                } catch (Exception ex) {

                    lblBanner.setText(
                            "Notifikasi Housekeeping Live: "
                            + "Gagal memuat data kamar ("
                            + ex.getMessage()
                            + ")."
                    );
                }
            }

        }.execute();
    }


    private void updateKpi() {

        int total = allKamar.size();

        int ready = 0;
        int occupied = 0;
        int cleaning = 0;
        int maintenance = 0;

        List<String> types = new ArrayList<>();

        for (Kamar k : allKamar) {

            String st = k.getStatus() == null
                    ? ""
                    : k.getStatus().toLowerCase(Locale.ROOT);

            if (st.contains("tersedia") || st.contains("ready")) {

                ready++;

            } else if (st.contains("terisi")
                    || st.contains("occupied")) {

                occupied++;

            } else if (st.contains("bersih")
                    || st.contains("clean")) {

                cleaning++;

            } else {

                maintenance++;
            }

            String namaTipe = k.getNamaTipe();

            if (namaTipe != null
                    && !namaTipe.isBlank()
                    && !types.contains(namaTipe)) {

                types.add(namaTipe);
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblReady.setText(String.valueOf(ready));
        lblOccupied.setText(String.valueOf(occupied));
        lblCleaning.setText(String.valueOf(cleaning + maintenance));

        lblSubTotal.setText(types.size() + " Tipe Kamar Aktif");

        int occPct = total == 0
                ? 0
                : Math.round((occupied * 100f) / total);

        lblSubOccupied.setText("Okupansi " + occPct + "%");

        lblSubCleaning.setText(
                cleaning + " Cleaning · "
                + maintenance + " Maintenance"
        );
    }

    private void applyFilter() {

        String q = txtSearch.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedStatus =
                String.valueOf(cmbStatus.getSelectedItem());

        NumberFormat nf = NumberFormat.getCurrencyInstance(
                Locale.of("id", "ID")
        );

        nf.setMaximumFractionDigits(0);

        tableModel.setRowCount(0);

        for (Kamar k : allKamar) {

            String st = k.getStatus() == null
                    ? ""
                    : k.getStatus();

            boolean matchStatus =
                    "Semua Status".equals(selectedStatus)
                    || st.equalsIgnoreCase(selectedStatus);

            String no = k.getNomorKamar() == null
                    ? ""
                    : k.getNomorKamar();

            String tipe = k.getNamaTipe() == null
                    ? ""
                    : k.getNamaTipe();

            boolean matchQuery = q.isEmpty()
                    || no.toLowerCase(Locale.ROOT).contains(q)
                    || tipe.toLowerCase(Locale.ROOT).contains(q);

            if (matchStatus && matchQuery) {

                tableModel.addRow(new Object[]{
                        k.getIdKamar(),
                        no,
                        tipe,
                        "Lantai " + k.getLantai(),
                        nf.format(k.getHargaPerMalam()),
                        st
                });
            }
        }
    }

    private void onTambahKamar() {

        JTextField txtNo = new JTextField();
        JTextField txtTipe = new JTextField("Deluxe King");
        JTextField txtLantai = new JTextField("2");
        JTextField txtHarga = new JTextField("650000");

        Object[] fields = {
                "No. Kamar:", txtNo,
                "Tipe Kamar:", txtTipe,
                "Lantai:", txtLantai,
                "Harga / Malam:", txtHarga
        };

        int opt = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Tambah Kamar",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (opt != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            if (txtNo.getText().trim().isEmpty()
                    || txtTipe.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Nomor dan tipe kamar wajib diisi."
                );

                return;
            }

            Kamar k = new Kamar();

            k.setNomorKamar(txtNo.getText().trim());
            k.setNamaTipe(txtTipe.getText().trim());

            k.setLantai(
                    Integer.parseInt(
                            txtLantai.getText().trim()
                    )
            );

            k.setHargaPerMalam(
                    Double.parseDouble(
                            txtHarga.getText().trim()
                    )
            );

            k.setStatus("Tersedia");

            apiClient.createKamar(k);

            loadData();

            JOptionPane.showMessageDialog(
                    this,
                    "Kamar berhasil ditambahkan."
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lantai dan harga harus berupa angka."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menambah kamar: " + ex.getMessage()
            );
        }
    }

    private void onUbahStatus() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih baris kamar terlebih dahulu."
            );

            return;
        }

        int idKamar = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String[] options = {
                "Tersedia",
                "Terisi",
                "Dibersihkan",
                "Maintenance"
        };

        String nextStatus = (String) JOptionPane.showInputDialog(
                this,
                "Pilih status baru:",
                "Ubah Status Kamar",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                tableModel.getValueAt(row, 5)
        );

        if (nextStatus == null) {
            return;
        }

        try {

            apiClient.updateStatusKamar(idKamar, nextStatus);

            loadData();

            JOptionPane.showMessageDialog(
                    this,
                    "Status kamar berhasil diubah."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal ubah status: " + ex.getMessage()
            );
        }
    }

    // =========================
    // HAPUS KAMAR
    // =========================

    private void onHapusKamar() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih baris kamar terlebih dahulu."
            );

            return;
        }

        int idKamar = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int ok = JOptionPane.showConfirmDialog(
                this,
                "Hapus kamar ID " + idKamar + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            apiClient.deleteKamar(idKamar);

            loadData();

            JOptionPane.showMessageDialog(
                    this,
                    "Kamar berhasil dihapus."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus kamar: " + ex.getMessage()
            );
        }
    }
}