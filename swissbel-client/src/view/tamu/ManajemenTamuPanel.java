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
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JLabel lblSelectedName = new JLabel("Pilih tamu untuk melihat riwayat");
    private final JLabel lblSelectedMeta = new JLabel("Belum ada tamu terpilih");
    private final JPanel historyList = new JPanel();

    public ManajemenTamuPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(0xFB, 0xF8, 0xF3));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Manajemen Tamu");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(0x1F, 0x1D, 0x1A));

        JLabel live = new JLabel("• Status Live");
        live.setOpaque(true);
        live.setBackground(new Color(0xDC, 0xFC, 0xE7));
        live.setForeground(new Color(0x15, 0x80, 0x3D));
        live.setFont(new Font("SansSerif", Font.BOLD, 12));
        live.setBorder(new EmptyBorder(4, 10, 4, 10));

        header.add(title);
        header.add(live);
        top.add(header);
        top.add(Box.createVerticalStrut(14));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        txtSearch.setPreferredSize(new Dimension(340, 36));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        txtSearch.addActionListener(e -> loadData());

        JButton btnAdd = new JButton("+ Input Data Tamu");
        btnAdd.setBackground(SwissBelTheme.SIDEBAR_BG);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(new EmptyBorder(9, 16, 9, 16));
        btnAdd.addActionListener(e -> onTambahTamu());

        toolbar.add(txtSearch, BorderLayout.WEST);
        toolbar.add(btnAdd, BorderLayout.EAST);
        top.add(toolbar);

        add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Tamu", "Kontak & NIK", "Total Menginap"};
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
        JLabel hTitle = new JLabel("Riwayat Menginap");
        hTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        JLabel badge = new JLabel("VIP Reguler");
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
        historyList.setOpaque(false);
        rightCard.add(new JScrollPane(historyList), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(tableScroll, BorderLayout.CENTER);
        body.add(rightCard, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        loadData();
    }

    public void loadData() {
        String q = txtSearch.getText().trim();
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
                } catch (Exception ex) {
                    lblSelectedMeta.setText("Gagal memuat tamu: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void renderTable() {
        tableModel.setRowCount(0);
        for (Tamu t : allTamu) {
            String nama = t.getNama() == null ? "" : t.getNama();
            String nik = t.getNik() == null ? "" : t.getNik();
            String hp = t.getNoTelepon() == null ? "" : t.getNoTelepon();
            tableModel.addRow(new Object[]{
                t.getIdTamu(),
                "<html><b>" + nama + "</b><br><font color='#6E675F'>" + (t.getEmail() == null ? "-" : t.getEmail()) + "</font></html>",
                "<html>" + hp + "<br><font color='#6E675F'>" + nik + "</font></html>",
                "Tamu Terdaftar"
            });
        }
        if (tableModel.getRowCount() > 0) {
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
        lblSelectedName.setText(selected.getNama() == null ? "-" : selected.getNama());
        lblSelectedMeta.setText((selected.getNoTelepon() == null ? "-" : selected.getNoTelepon()) + " · Tamu Terpilih");

        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBackground(new Color(0xFB, 0xF8, 0xF3));
        item.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8, 0xE1, 0xD5), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        item.add(new JLabel("ID Tamu: #" + selected.getIdTamu()));
        item.add(new JLabel("NIK: " + (selected.getNik() == null ? "-" : selected.getNik())));
        item.add(new JLabel("Alamat: " + (selected.getAlamat() == null ? "-" : selected.getAlamat())));
        historyList.add(item);

        historyList.revalidate();
        historyList.repaint();
    }

    private void onTambahTamu() {
        JTextField txtNama = new JTextField();
        JTextField txtNik = new JTextField();
        JTextField txtHp = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAlamat = new JTextField();

        Object[] fields = {
            "Nama Lengkap:", txtNama,
            "NIK:", txtNik,
            "No. Telepon:", txtHp,
            "Email:", txtEmail,
            "Alamat:", txtAlamat
        };
        int opt = JOptionPane.showConfirmDialog(this, fields, "Input Data Tamu", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        try {
            Tamu t = new Tamu();
            t.setNama(txtNama.getText().trim());
            t.setNik(txtNik.getText().trim());
            t.setNoTelepon(txtHp.getText().trim());
            t.setEmail(txtEmail.getText().trim());
            t.setAlamat(txtAlamat.getText().trim());
            apiClient.create(t);
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan tamu: " + ex.getMessage());
        }
    }
}