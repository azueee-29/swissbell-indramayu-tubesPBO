package view.pembayaran;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import view.theme.SwissBelTheme;

public class PembayaranPanel extends JPanel {
    private final DefaultTableModel trxModel;
    private int nextTrxId = 9043;

    public PembayaranPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(SwissBelTheme.PAGE_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Pembayaran");
        title.setFont(SwissBelTheme.FONT_TITLE);
        title.setForeground(SwissBelTheme.TEXT_PRIMARY);
        header.add(title);
        header.add(SwissBelTheme.createBadge("● Status Live", SwissBelTheme.GREEN_BG, SwissBelTheme.GREEN_TEXT));
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setOpaque(false);

        trxModel = new DefaultTableModel(
            new String[]{"ID Transaksi", "Tamu & Booking", "Metode", "Total", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        trxModel.addRow(new Object[]{"TRX-9042", "Rina Kusuma (SBI-2026-0841)", "QRIS", "Rp 1.370.000", "Lunas"});
        trxModel.addRow(new Object[]{"TRX-9041", "Siti Rahmawati (SBI-2026-0835)", "Transfer BCA", "Rp 525.000", "Lunas"});
        trxModel.addRow(new Object[]{"TRX-9039", "Hendra Wijaya (SBI-2026-0838)", "Kartu Kredit", "Rp 2.530.000", "Menunggu Pelunasan"});

        JScrollPane formScroll = new JScrollPane(buildFormCard());
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(SwissBelTheme.PAGE_BG);

        body.add(formScroll);
        body.add(buildHistoryCard());
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildFormCard() {
        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel h1 = new JLabel("Input Pembayaran Tamu");
        h1.setFont(SwissBelTheme.FONT_SUBTITLE);
        h1.setForeground(SwissBelTheme.TEXT_PRIMARY);
        h1.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Catat pelunasan kamar, deposit, atau tagihan tambahan.");
        sub.setFont(SwissBelTheme.FONT_SMALL);
        sub.setForeground(SwissBelTheme.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lKode = new JLabel("Pilih Kode Reservasi");
        lKode.setFont(SwissBelTheme.FONT_BODY_BOLD);
        lKode.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> cbReservasi = new JComboBox<>(new String[]{
            "SBI-2026-0838 — Hendra Wijaya (Kamar 502)",
            "SBI-2026-0841 — Rina Kusuma (Kamar 304)"
        });
        lockHeight(cbReservasi, 38);
        cbReservasi.setBackground(Color.WHITE);
        cbReservasi.setAlignmentX(LEFT_ALIGNMENT);

        JPanel summary = new JPanel(new GridLayout(3, 2, 0, 6));
        summary.setBackground(SwissBelTheme.SUMMARY_BG);
        summary.setBorder(new EmptyBorder(12, 14, 12, 14));
        lockHeight(summary, 96);
        summary.setAlignmentX(LEFT_ALIGNMENT);

        summary.add(new JLabel("Executive Suite (2 Malam)"));
        summary.add(new JLabel("Rp 2.300.000", SwingConstants.RIGHT));

        summary.add(new JLabel("Pajak & Layanan (10%)"));
        summary.add(new JLabel("Rp 230.000", SwingConstants.RIGHT));

        JLabel lTotal = new JLabel("Total Tagihan");
        lTotal.setFont(SwissBelTheme.FONT_BODY_BOLD);
        JLabel vTotal = new JLabel("Rp 2.530.000", SwingConstants.RIGHT);
        vTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        vTotal.setForeground(SwissBelTheme.GOLD_TEXT);
        summary.add(lTotal);
        summary.add(vTotal);

        JLabel lMetode = new JLabel("Pilih Metode Bayar");
        lMetode.setFont(SwissBelTheme.FONT_BODY_BOLD);
        lMetode.setAlignmentX(LEFT_ALIGNMENT);

        JRadioButton rbQris = createMetodeRadio("QRIS", true);
        JRadioButton rbTf   = createMetodeRadio("Transfer Bank", false);
        JRadioButton rbCC   = createMetodeRadio("Kartu Debit/Kredit", false);
        JRadioButton rbCash = createMetodeRadio("Tunai", false);

        ButtonGroup bg = new ButtonGroup();
        bg.add(rbQris);
        bg.add(rbTf);
        bg.add(rbCC);
        bg.add(rbCash);

        JPanel pMetode = new JPanel(new GridLayout(2, 2, 10, 10));
        pMetode.setOpaque(false);
        lockHeight(pMetode, 84);
        pMetode.setAlignmentX(LEFT_ALIGNMENT);
        pMetode.add(rbQris);
        pMetode.add(rbTf);
        pMetode.add(rbCC);
        pMetode.add(rbCash);

        JLabel lNom = new JLabel("Nominal Dibayarkan");
        lNom.setFont(SwissBelTheme.FONT_BODY_BOLD);
        lNom.setAlignmentX(LEFT_ALIGNMENT);

        JTextField txtNominal = new JTextField("Rp 2.530.000");
        lockHeight(txtNominal, 38);
        txtNominal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SwissBelTheme.BORDER_LIGHT, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        txtNominal.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnKonfirmasi = SwissBelTheme.createPrimaryButton("Konfirmasi Pembayaran");
        lockHeight(btnKonfirmasi, 42);
        btnKonfirmasi.setAlignmentX(LEFT_ALIGNMENT);
        btnKonfirmasi.addActionListener(e -> {
            String nominal = txtNominal.getText().trim();
            if (nominal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nominal pembayaran tidak boleh kosong.");
                return;
            }
            String metode = rbQris.isSelected() ? "QRIS"
                : rbTf.isSelected() ? "Transfer Bank"
                : rbCC.isSelected() ? "Kartu Kredit" : "Tunai";
            Object selected = cbReservasi.getSelectedItem();
            String tamu = selected != null ? selected.toString() : "-";

            trxModel.insertRow(0, new Object[]{"TRX-" + (nextTrxId++), tamu, metode, nominal, "Lunas"});
            JOptionPane.showMessageDialog(this, "Pembayaran berhasil dikonfirmasi!");
        });

        card.add(h1);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(16));
        card.add(lKode);
        card.add(Box.createVerticalStrut(6));
        card.add(cbReservasi);
        card.add(Box.createVerticalStrut(14));
        card.add(summary);
        card.add(Box.createVerticalStrut(16));
        card.add(lMetode);
        card.add(Box.createVerticalStrut(8));
        card.add(pMetode);
        card.add(Box.createVerticalStrut(14));
        card.add(lNom);
        card.add(Box.createVerticalStrut(6));
        card.add(txtNominal);
        card.add(Box.createVerticalStrut(18));
        card.add(btnKonfirmasi);
        return card;
    }

    private JRadioButton createMetodeRadio(String text, boolean selected) {
        JRadioButton rb = new JRadioButton(text, selected);
        rb.setBackground(Color.WHITE);
        rb.setFont(SwissBelTheme.FONT_BODY);
        rb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SwissBelTheme.BORDER_LIGHT, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        rb.setBorderPainted(true);
        return rb;
    }

    private static void lockHeight(JComponent comp, int height) {
        comp.setPreferredSize(new Dimension(320, height));
        comp.setMinimumSize(new Dimension(180, height));
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private JPanel buildHistoryCard() {
        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel h2 = new JLabel("Riwayat Transaksi");
        h2.setFont(SwissBelTheme.FONT_SUBTITLE);
        h2.setForeground(SwissBelTheme.TEXT_PRIMARY);
        JLabel tgl = new JLabel("Hari ini • 07 Des 2026");
        tgl.setFont(SwissBelTheme.FONT_SMALL);
        tgl.setForeground(SwissBelTheme.TEXT_MUTED);
        top.add(h2, BorderLayout.WEST);
        top.add(tgl, BorderLayout.EAST);

        JTable table = new JTable(trxModel);
        table.setRowHeight(42);
        table.setFont(SwissBelTheme.FONT_BODY);
        table.getTableHeader().setFont(SwissBelTheme.FONT_BODY_BOLD);
        table.getTableHeader().setBackground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                String status = val != null ? val.toString() : "";
                lbl.setHorizontalAlignment(CENTER);
                lbl.setOpaque(true);
                lbl.setFont(SwissBelTheme.FONT_SMALL);
                if ("Lunas".equalsIgnoreCase(status)) {
                    lbl.setBackground(SwissBelTheme.GREEN_BG);
                    lbl.setForeground(SwissBelTheme.GREEN_TEXT);
                } else {
                    lbl.setBackground(SwissBelTheme.YELLOW_BG);
                    lbl.setForeground(SwissBelTheme.YELLOW_TEXT);
                }
                return lbl;
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(SwissBelTheme.BORDER_LIGHT, 1, true));
        tableScroll.getViewport().setBackground(Color.WHITE);

        card.add(top, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        return card;
    }
}