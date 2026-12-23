package view.pembayaran;

import controller.TransaksiController;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

public class PembayaranPanel extends JPanel {
    private static final Color CREAM_BG = Color.decode("#FAF7F2");
    private static final Color CARD_BORDER = Color.decode("#E6DEC8");
    private static final Color SUMMARY_BG = Color.decode("#F6EFE6");
    private static final Color INK_DARK = Color.decode("#1B1815");
    private static final Color OLIVE_ACCENT = Color.decode("#7A7426");
    private static final Color LIVE_BG = Color.decode("#E6F4EA");
    private static final Color LIVE_FG = Color.decode("#1E6B3A");

    private final TransaksiController controller = new TransaksiController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID TRANSAKSI", "ID RESERVASI", "NAMA TAMU", "METODE", "JUMLAH BAYAR", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField txtReservasi = new JTextField();
    private final JTextField txtJumlah = new JTextField();
    private final JComboBox<String> cbMetode = new JComboBox<>(
            new String[]{"QRIS", "Transfer Bank", "Kartu Debit", "Kartu Kredit", "Tunai"});
    private final Map<String, JToggleButton> metodeButtons = new LinkedHashMap<>();
    private final JLabel lblRingkasanNominal = new JLabel("Rp 0");
    private final JLabel lblRingkasanPajak = new JLabel("Rp 0");
    private final JLabel lblRingkasanTotal = new JLabel("Rp 0");
    private List<Pembayaran> data = new ArrayList<>();

    public PembayaranPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(CREAM_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // Heading + Status Live badge (mengikuti referensi)
        JLabel title = new JLabel("Pembayaran");
        title.setFont(SwissBelTheme.FONT_TITLE);
        title.setForeground(INK_DARK);

        JLabel liveBadge = new JLabel("• Status Live");
        liveBadge.setFont(SwissBelTheme.FONT_BODY_BOLD);
        liveBadge.setForeground(LIVE_FG);
        liveBadge.setBackground(LIVE_BG);
        liveBadge.setOpaque(true);
        liveBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.add(title);
        titleRow.add(liveBadge);

        JLabel subtitle = new JLabel("Catat pelunasan kamar, deposit, atau tagihan tambahan dan pantau riwayat transaksi.");
        subtitle.setFont(SwissBelTheme.FONT_BODY);
        subtitle.setForeground(SwissBelTheme.TEXT_MUTED);

        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        heading.add(titleRow, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        // Form kiri (tetap memakai txtReservasi, cbMetode, txtJumlah agar tidak mengubah logika)
        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);

        JLabel formTitle = new JLabel("Input Pembayaran Tamu");
        formTitle.setFont(SwissBelTheme.FONT_SUBTITLE);
        formTitle.setForeground(INK_DARK);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel formSub = new JLabel("Catat pelunasan kamar, deposit, atau tagihan tambahan.");
        formSub.setFont(SwissBelTheme.FONT_BODY);
        formSub.setForeground(SwissBelTheme.TEXT_MUTED);
        formSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        formContent.add(formTitle);
        formContent.add(Box.createVerticalStrut(2));
        formContent.add(formSub);
        formContent.add(Box.createVerticalStrut(14));

        formContent.add(createFieldLabel("ID Reservasi"));
        styleInput(txtReservasi);
        formContent.add(txtReservasi);
        formContent.add(Box.createVerticalStrut(12));

        formContent.add(createRingkasanCard());
        formContent.add(Box.createVerticalStrut(12));

        formContent.add(createFieldLabel("Pilih Metode Bayar"));
        formContent.add(Box.createVerticalStrut(6));
        formContent.add(createMetodeTiles());
        formContent.add(Box.createVerticalStrut(12));

        formContent.add(createFieldLabel("Nominal Dibayarkan (Rp)"));
        styleInput(txtJumlah);
        txtJumlah.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updateRingkasan(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updateRingkasan(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updateRingkasan(); }
        });
        formContent.add(txtJumlah);
        formContent.add(Box.createVerticalStrut(14));

        JButton bayar = SwissBelTheme.createPrimaryButton("Konfirmasi Pembayaran");
        bayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bayar.addActionListener(e -> bayar());
        formContent.add(bayar);
        formContent.add(Box.createVerticalStrut(8));

        JButton hapus = SwissBelTheme.createOutlineButton("Hapus Transaksi Terpilih");
        hapus.setAlignmentX(Component.LEFT_ALIGNMENT);
        hapus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        hapus.addActionListener(e -> hapus());
        formContent.add(hapus);

        // Tabel kanan
        table.setRowHeight(44);
        table.setFont(SwissBelTheme.FONT_BODY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(SwissBelTheme.FONT_BODY_BOLD);
        table.getTableHeader().setBackground(SUMMARY_BG);
        table.getTableHeader().setForeground(SwissBelTheme.TEXT_MUTED);
        table.setGridColor(CARD_BORDER);
        table.setSelectionBackground(new Color(246, 238, 220));
        table.setSelectionForeground(INK_DARK);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new StatusCellRenderer());

        GridLayout layout = new GridLayout(1, 2, 18, 18);
        JPanel body = new JPanel(layout);
        body.setOpaque(false);

        JPanel formCard = createStyledCard();
        formCard.setLayout(new BorderLayout());
        formCard.add(formContent, BorderLayout.NORTH);

        JPanel historyCard = createStyledCard();
        historyCard.setLayout(new BorderLayout(0, 10));
        JLabel historyTitle = new JLabel("Riwayat Transaksi");
        historyTitle.setFont(SwissBelTheme.FONT_SUBTITLE);
        historyTitle.setForeground(INK_DARK);
        historyCard.add(historyTitle, BorderLayout.NORTH);

        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        scrollTable.getViewport().setBackground(Color.WHITE);
        historyCard.add(scrollTable, BorderLayout.CENTER);

        body.add(formCard);
        body.add(historyCard);
        add(body, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean sempit = getWidth() < 960;
                layout.setRows(sempit ? 2 : 1);
                layout.setColumns(sempit ? 1 : 2);
                body.revalidate();
            }
        });

        sinkronMetodeKeTombol();
        muat();

        new RealtimeWebSocketWorker(msg -> {
            if (msg.contains("\"PEMBAYARAN\"") || msg.contains("\"RESERVASI\"")) muat();
        }).execute();
    }

    private JPanel createStyledCard() {
        JPanel card = SwissBelTheme.createCard();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(SwissBelTheme.FONT_BODY_BOLD);
        lbl.setForeground(INK_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void styleInput(JTextField field) {
        field.setFont(SwissBelTheme.FONT_BODY);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private JPanel createRingkasanCard() {
        JPanel box = new JPanel(new GridLayout(3, 2, 4, 4));
        box.setBackground(SUMMARY_BG);
        box.setBorder(new EmptyBorder(12, 14, 12, 14));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        JLabel l1 = new JLabel("Nominal Dasar");
        JLabel l2 = new JLabel("Estimasi Pajak & Layanan (10%)");
        JLabel l3 = new JLabel("Total Estimasi");
        for (JLabel l : List.of(l1, l2)) {
            l.setFont(SwissBelTheme.FONT_BODY);
            l.setForeground(SwissBelTheme.TEXT_MUTED);
        }
        l3.setFont(SwissBelTheme.FONT_BODY_BOLD);
        l3.setForeground(INK_DARK);

        lblRingkasanNominal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblRingkasanPajak.setHorizontalAlignment(SwingConstants.RIGHT);
        lblRingkasanTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        lblRingkasanNominal.setFont(SwissBelTheme.FONT_BODY);
        lblRingkasanPajak.setFont(SwissBelTheme.FONT_BODY);
        lblRingkasanTotal.setFont(SwissBelTheme.FONT_SUBTITLE);
        lblRingkasanTotal.setForeground(OLIVE_ACCENT);

        box.add(l1); box.add(lblRingkasanNominal);
        box.add(l2); box.add(lblRingkasanPajak);
        box.add(l3); box.add(lblRingkasanTotal);
        return box;
    }

    private JPanel createMetodeTiles() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < cbMetode.getItemCount(); i++) {
            String metode = cbMetode.getItemAt(i);
            JToggleButton btn = new JToggleButton("○  " + metode);
            btn.setFocusPainted(false);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFont(SwissBelTheme.FONT_BODY);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                cbMetode.setSelectedItem(metode);
                refreshMetodeStyles();
            });
            group.add(btn);
            metodeButtons.put(metode, btn);
            grid.add(btn);
        }
        return grid;
    }

    private void sinkronMetodeKeTombol() {
        Object selected = cbMetode.getSelectedItem();
        if (selected != null && metodeButtons.containsKey(selected.toString())) {
            metodeButtons.get(selected.toString()).setSelected(true);
        }
        refreshMetodeStyles();
    }

    private void refreshMetodeStyles() {
        for (Map.Entry<String, JToggleButton> entry : metodeButtons.entrySet()) {
            boolean active = entry.getValue().isSelected();
            JToggleButton btn = entry.getValue();
            btn.setText((active ? "●  " : "○  ") + entry.getKey());
            btn.setBackground(active ? SUMMARY_BG : Color.WHITE);
            btn.setForeground(INK_DARK);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(active ? OLIVE_ACCENT : CARD_BORDER, active ? 2 : 1),
                    new EmptyBorder(8, 10, 8, 10)
            ));
        }
    }

    private void updateRingkasan() {
        try {
            double nominal = Double.parseDouble(txtJumlah.getText().trim());
            if (nominal < 0) nominal = 0;
            double pajak = nominal * 0.10;
            lblRingkasanNominal.setText(String.format("Rp %,.0f", nominal));
            lblRingkasanPajak.setText(String.format("Rp %,.0f", pajak));
            lblRingkasanTotal.setText(String.format("Rp %,.0f", nominal + pajak));
        } catch (NumberFormatException ex) {
            lblRingkasanNominal.setText("Rp 0");
            lblRingkasanPajak.setText("Rp 0");
            lblRingkasanTotal.setText("Rp 0");
        }
    }

    public void muat() {
        controller.muatPembayaran(list -> {
            data = list;
            model.setRowCount(0);
            for (Pembayaran p : list) {
                model.addRow(new Object[]{p.getId(), p.getIdReservasi(), p.getNamaTamu(), p.getMetode(),
                        String.format("Rp %,.0f", p.getJumlah()), p.getStatus()});
            }
        }, err -> table.setToolTipText(err));
    }

    private void bayar() {
        try {
            Pembayaran p = new Pembayaran();
            p.setIdReservasi(Integer.parseInt(txtReservasi.getText().trim()));
            p.setJumlah(Double.parseDouble(txtJumlah.getText().trim()));
            p.setMetode((String) cbMetode.getSelectedItem());
            controller.kirim("POST", "/pembayaran", p, () -> {
                txtJumlah.setText("");
                updateRingkasan();
                muat();
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan.");
            }, err -> JOptionPane.showMessageDialog(this, err));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Reservasi dan Nominal harus angka.");
        }
    }

    private void hapus() {
        int row = table.getSelectedRow();
        if (row < 0 || JOptionPane.showConfirmDialog(this, "Hapus transaksi ini?", "Hapus",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        controller.kirim("DELETE", "/pembayaran/" + data.get(table.convertRowIndexToModel(row)).getId(), null, this::muat,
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
                if (col == 5) {
                    String lower = text.toLowerCase();
                    if (lower.contains("lunas") || lower.contains("berhasil") || lower.contains("paid")) {
                        lbl.setBackground(LIVE_BG);
                        lbl.setForeground(LIVE_FG);
                    } else if (lower.contains("menunggu") || lower.contains("pending")) {
                        lbl.setBackground(Color.decode("#FEF3C7"));
                        lbl.setForeground(Color.decode("#92400E"));
                    }
                }
            }
            return lbl;
        }
    }
}