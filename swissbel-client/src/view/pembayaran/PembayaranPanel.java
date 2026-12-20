package view.pembayaran;

import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PembayaranPanel extends JPanel {
    private final DefaultTableModel historyModel = new DefaultTableModel(
        new Object[]{"id_pembayaran", "id_reservasi", "no_referensi", "metode_bayar", "jumlah_bayar", "status_bayar"}, 0
    );

    public PembayaranPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Pembayaran");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Kiri: Input Pembayaran
        JPanel formCard = SwissBelTheme.createCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setPreferredSize(new Dimension(360, 0));

        JComboBox<String> cmbReservasi = new JComboBox<>(new String[]{
            "SBI-2026-0838 - Kamar 204", "SBI-2026-0841 - Kamar 304"
        });
        JTextField txtRef = new JTextField("REF-" + System.currentTimeMillis());
        JTextField txtNominal = new JTextField("2530000");

        ButtonGroup metodeGroup = new ButtonGroup();
        JPanel radioPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        radioPanel.setOpaque(false);
        String[] methods = {"QRIS", "Transfer Bank", "Kartu Debit/Kredit", "Tunai"};
        JRadioButton[] radios = new JRadioButton[methods.length];
        for (int i = 0; i < methods.length; i++) {
            radios[i] = new JRadioButton(methods[i], i == 0);
            radios[i].setOpaque(false);
            metodeGroup.add(radios[i]);
            radioPanel.add(radios[i]);
        }

        JButton btnConfirm = SwissBelTheme.createPrimaryButton("Konfirmasi Pembayaran");
        btnConfirm.addActionListener(e -> {
            String selectedMethod = "QRIS";
            for (JRadioButton r : radios) {
                if (r.isSelected()) { selectedMethod = r.getText(); break; }
            }
            historyModel.addRow(new Object[]{
                historyModel.getRowCount() + 1,
                cmbReservasi.getSelectedItem(),
                txtRef.getText().trim(),
                selectedMethod,
                "Rp " + txtNominal.getText().trim(),
                "Lunas"
            });
        });

        formCard.add(new JLabel("Input Pembayaran Tamu"));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(new JLabel("Pilih Kode Reservasi (id_reservasi)"));
        formCard.add(cmbReservasi);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(new JLabel("No. Referensi (no_referensi)"));
        formCard.add(txtRef);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(new JLabel("Metode Bayar (metode_bayar)"));
        formCard.add(radioPanel);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(new JLabel("Nominal (jumlah_bayar)"));
        formCard.add(txtNominal);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(btnConfirm);

        // Kanan: Riwayat Transaksi
        JPanel tableCard = SwissBelTheme.createCard();
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.add(new JLabel("Riwayat Transaksi"), BorderLayout.NORTH);
        historyModel.addRow(new Object[]{1, "SBI-2026-0841", "REF-9042", "QRIS", "Rp 1.370.000", "Lunas"});
        historyModel.addRow(new Object[]{2, "SBI-2026-0838", "REF-9039", "Kartu Kredit", "Rp 2.530.000", "Menunggu"});
        JTable table = new JTable(historyModel);
        table.setRowHeight(28);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
        split.setDividerLocation(370);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }
}