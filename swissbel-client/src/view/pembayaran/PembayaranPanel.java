package view.pembayaran;

import controller.TransaksiController;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

public class PembayaranPanel extends JPanel {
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
    private List<Pembayaran> data = new ArrayList<>();

    public PembayaranPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.PAGE_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Pembayaran");
        title.setFont(SwissBelTheme.FONT_TITLE);
        JLabel subtitle = new JLabel("Catat pembayaran tamu dan pantau riwayat transaksi hotel.");
        subtitle.setFont(SwissBelTheme.FONT_BODY);
        subtitle.setForeground(SwissBelTheme.TEXT_MUTED);
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        JPanel form = SwissBelTheme.createCard();
        form.setLayout(new GridLayout(0, 1, 0, 8));
        JLabel formTitle = new JLabel("Input Pembayaran Tamu");
        formTitle.setFont(SwissBelTheme.FONT_SUBTITLE);
        form.add(formTitle);
        form.add(new JLabel("ID Reservasi"));
        form.add(txtReservasi);
        form.add(new JLabel("Metode Bayar"));
        form.add(cbMetode);
        form.add(new JLabel("Jumlah Pembayaran (Rp)"));
        form.add(txtJumlah);
        JButton bayar = SwissBelTheme.createPrimaryButton("Konfirmasi Pembayaran");
        bayar.addActionListener(e -> bayar());
        form.add(bayar);
        JButton hapus = SwissBelTheme.createOutlineButton("Hapus Transaksi Terpilih");
        hapus.addActionListener(e -> hapus());
        form.add(hapus);

        table.setRowHeight(38);
        table.setFont(SwissBelTheme.FONT_BODY);
        table.getTableHeader().setFont(SwissBelTheme.FONT_BODY_BOLD);
        table.getTableHeader().setBackground(new Color(247, 244, 238));
        table.setGridColor(SwissBelTheme.BORDER_LIGHT);
        table.setSelectionBackground(new Color(246, 238, 220));
        table.setAutoCreateRowSorter(true);
        GridLayout layout = new GridLayout(1, 2, 16, 16);
        JPanel body = new JPanel(layout);
        body.setOpaque(false);
        JPanel formCard = SwissBelTheme.createCard();
        formCard.setLayout(new BorderLayout());
        formCard.add(form, BorderLayout.NORTH);
        JPanel historyCard = SwissBelTheme.createCard();
        historyCard.setLayout(new BorderLayout(0, 8));
        JLabel historyTitle = new JLabel("Riwayat Transaksi");
        historyTitle.setFont(SwissBelTheme.FONT_SUBTITLE);
        historyCard.add(historyTitle, BorderLayout.NORTH);
        historyCard.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(formCard);
        body.add(historyCard);
        add(body, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean sempit = getWidth() < 900;
                layout.setRows(sempit ? 2 : 1);
                layout.setColumns(sempit ? 1 : 2);
                body.revalidate();
            }
        });
        muat();

        new RealtimeWebSocketWorker(msg -> {
            if (msg.contains("\"PEMBAYARAN\"") || msg.contains("\"RESERVASI\"")) muat();
        }).execute();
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
}
