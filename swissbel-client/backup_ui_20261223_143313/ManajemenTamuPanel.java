package view.tamu;

import api.TamuApiClient;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import model.Tamu;
import view.theme.SwissBelTheme;

public class ManajemenTamuPanel extends JPanel {
    private final TamuApiClient apiClient = new TamuApiClient();
    private final List<Tamu> allTamu = new ArrayList<>();

    private final JTextField txtSearch = new JTextField();
    private final JLabel lblCountInfo = new JLabel("Memuat data tamu...");
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JLabel lblSelectedName = new JLabel("Pilih tamu untuk melihat riwayat");
    private final JLabel lblSelectedMeta = new JLabel("Belum ada tamu terpilih");
    private final JPanel historyList = new JPanel();

    private Timer autoRefreshTimer;
    private volatile boolean isLoading = false;

    public ManajemenTamuPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xFB, 0xF8, 0xF3));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleWrap.setOpaque(false);
        JLabel title = new JLabel("Manajemen Tamu");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x1F, 0x1D, 0x1A));

        JLabel live = new JLabel("• Status Live");
        live.setOpaque(true);
        live.setBackground(new Color(0xDC, 0xFC, 0xE7));
        live.setForeground(new Color(0x15, 0x80, 0x3D));
        live.setFont(new Font("SansSerif", Font.BOLD, 12));
        live.setBorder(new EmptyBorder(4, 10, 4, 10));

        titleWrap.add(title);
        titleWrap.add(live);
        header.add(titleWrap, BorderLayout.WEST);

        lblCountInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCountInfo.setForeground(new Color(0x6E, 0x67, 0x5F));
        header.add(lblCountInfo, BorderLayout.EAST);

        top.add(header);
        top.add(Box.createVerticalStrut(14));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchWrap.setOpaque(false);

        txtSearch.setPreferredSize(new Dimension(340, 38));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        txtSearch.addActionListener(e -> loadData());

        JButton btnCari = new JButton("Cari");
        btnCari.setBackground(Color.WHITE);
        btnCari.setFocusPainted(false);
        btnCari.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(8, 14, 8, 14)
        ));
        btnCari.addActionListener(e -> loadData());

        searchWrap.add(txtSearch);
        searchWrap.add(btnCari);

        JButton btnAdd = new JButton("+ Input Data Tamu");
        btnAdd.setBackground(SwissBelTheme.SIDEBAR_BG);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(new EmptyBorder(9, 16, 9, 16));
        btnAdd.addActionListener(e -> onTambahTamu());

        toolbar.add(searchWrap, BorderLayout.WEST);
        toolbar.add(btnAdd, BorderLayout.EAST);
        top.add(toolbar);

        add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Tamu", "Kontak & NIK", "Jenis Kelamin"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(52);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xF5, 0xF0, 0xE6));
        table.setSelectionForeground(new Color(0x1F, 0x1D, 0x1A));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(0xF3, 0xEE, 0xE5));
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateHistoryPanel();
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel rightCard = new JPanel(new BorderLayout(0, 10));
        rightCard.setPreferredSize(new Dimension(330, 0));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JPanel cardHead = new JPanel();
        cardHead.setLayout(new BoxLayout(cardHead, BoxLayout.Y_AXIS));
        cardHead.setOpaque(false);

        JPanel titleLine = new JPanel(new BorderLayout());
        titleLine.setOpaque(false);
        JLabel hTitle = new JLabel("Detail Tamu");
        hTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        JLabel badge = new JLabel("DB Tamu");
        badge.setOpaque(true);
        badge.setBackground(new Color(0xDC, 0xFC, 0xE7));
        badge.setForeground(new Color(0x15, 0x80, 0x3D));
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));
        titleLine.add(hTitle, BorderLayout.WEST);
        titleLine.add(badge, BorderLayout.EAST);

        lblSelectedName.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSelectedMeta.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSelectedMeta.setForeground(new Color(0x6E, 0x67, 0x5F));

        cardHead.add(titleLine);
        cardHead.add(Box.createVerticalStrut(6));
        cardHead.add(lblSelectedName);
        cardHead.add(lblSelectedMeta);
        rightCard.add(cardHead, BorderLayout.NORTH);

        historyList.setLayout(new BoxLayout(historyList, BoxLayout.Y_AXIS));
        historyList.setBackground(Color.WHITE);

        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBorder(BorderFactory.createLineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true));
        historyScroll.getViewport().setBackground(Color.WHITE);
        rightCard.add(historyScroll, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(tableScroll, BorderLayout.CENTER);
        body.add(rightCard, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        loadData();
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        if (autoRefreshTimer != null) return;
        autoRefreshTimer = new Timer(8000, e -> {
            if (isShowing() && txtSearch.getText().trim().isEmpty()) {
                loadData();
            }
        });
        autoRefreshTimer.start();
    }

    @Override
    public void removeNotify() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.stop();
            autoRefreshTimer = null;
        }
        super.removeNotify();
    }

    public void loadData() {
        if (isLoading) return;
        isLoading = true;

        String q = txtSearch.getText().trim();
        lblCountInfo.setText("Memuat...");

        new SwingWorker<List<Tamu>, Void>() {
            @Override
            protected List<Tamu> doInBackground() throws Exception {
                return apiClient.getAll(q);
            }

            @Override
            protected void done() {
                try {
                    allTamu.clear();
                    allTamu.addAll(get());
                    renderTable();
                    lblCountInfo.setText("Ditampilkan: " + allTamu.size() + " baris");
                } catch (Exception ex) {
                    lblCountInfo.setText("Gagal memuat tamu");
                    lblSelectedMeta.setText(ex.getMessage());
                    lblSelectedMeta.setToolTipText(ex.getMessage());
                } finally {
                    isLoading = false;
                }
            }
        }.execute();
    }

    private void renderTable() {
        int prevSelectedId = -1;
        int prevRow = table.getSelectedRow();
        if (prevRow >= 0 && prevRow < allTamu.size()) {
            prevSelectedId = allTamu.get(prevRow).getId();
        }

        tableModel.setRowCount(0);
        int rowToSelect = -1;

        for (int i = 0; i < allTamu.size(); i++) {
            Tamu t = allTamu.get(i);
            if (t.getId() == prevSelectedId) {
                rowToSelect = i;
            }

            String nama = (t.getNamaLengkap() == null || t.getNamaLengkap().isBlank()) ? "-" : escapeHtml(t.getNamaLengkap());
            String email = (t.getEmail() == null || t.getEmail().isBlank()) ? "-" : escapeHtml(t.getEmail());
            String nik = (t.getNik() == null || t.getNik().isBlank()) ? "-" : escapeHtml(t.getNik());
            String hp = (t.getNoTelp() == null || t.getNoTelp().isBlank()) ? "-" : escapeHtml(t.getNoTelp());
            String jk = (t.getJenisKelamin() == null || t.getJenisKelamin().isBlank()) ? "-" : t.getJenisKelamin();

            tableModel.addRow(new Object[]{
                t.getId(),
                "<html><b>" + nama + "</b><br><font color='#6E675F'>" + email + "</font></html>",
                "<html>" + hp + "<br><font color='#6E675F'>" + nik + "</font></html>",
                jk
            });
        }

        if (rowToSelect >= 0) {
            table.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else if (tableModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void updateHistoryPanel() {
        int row = table.getSelectedRow();
        historyList.removeAll();
        if (row < 0 || row >= allTamu.size()) {
            historyList.revalidate();
            historyList.repaint();
            return;
        }

        Tamu selected = allTamu.get(row);
        lblSelectedName.setText(selected.getNamaLengkap() == null || selected.getNamaLengkap().isBlank() ? "-" : selected.getNamaLengkap());
        String hp = selected.getNoTelp() == null || selected.getNoTelp().isBlank() ? "-" : selected.getNoTelp();
        lblSelectedMeta.setText(hp + " · Tamu Terpilih");
        lblSelectedMeta.setToolTipText(lblSelectedMeta.getText());

        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBackground(new Color(0xFB, 0xF8, 0xF3));
        item.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));
        item.add(new JLabel("ID Tamu: #" + selected.getId()));
        item.add(Box.createVerticalStrut(4));
        item.add(new JLabel("NIK: " + (selected.getNik() == null ? "-" : selected.getNik())));
        item.add(Box.createVerticalStrut(4));
        item.add(new JLabel("Email: " + (selected.getEmail() == null ? "-" : selected.getEmail())));
        item.add(Box.createVerticalStrut(4));
        item.add(new JLabel("Alamat: " + (selected.getAlamat() == null ? "-" : selected.getAlamat())));
        item.add(Box.createVerticalStrut(4));
        item.add(new JLabel("Terdaftar: " + (selected.getCreatedAt() == null ? "-" : selected.getCreatedAt())));
        historyList.add(item);

        historyList.revalidate();
        historyList.repaint();
    }

    private void onTambahTamu() {
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        JTextField txtNama = new JTextField();
        JTextField txtNik = new JTextField();
        JTextField txtHp = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAlamat = new JTextField();
        JComboBox<String> cmbJk = new JComboBox<>(new String[]{"L", "P"});

        form.add(new JLabel("Nama Lengkap:")); form.add(txtNama);
        form.add(new JLabel("NIK:")); form.add(txtNik);
        form.add(new JLabel("No. Telepon:")); form.add(txtHp);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Alamat:")); form.add(txtAlamat);
        form.add(new JLabel("Jenis Kelamin:")); form.add(cmbJk);

        int opt = JOptionPane.showConfirmDialog(
            this, form, "Input Data Tamu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (opt != JOptionPane.OK_OPTION) return;

        try {
            Tamu t = new Tamu();
            t.setNamaLengkap(txtNama.getText().trim());
            t.setNik(txtNik.getText().trim());
            t.setNoTelp(txtHp.getText().trim());
            t.setEmail(txtEmail.getText().trim());
            t.setAlamat(txtAlamat.getText().trim());
            t.setJenisKelamin(String.valueOf(cmbJk.getSelectedItem()));
            apiClient.create(t);
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan tamu: " + ex.getMessage());
        }
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}