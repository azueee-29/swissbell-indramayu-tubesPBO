package view.dashboard;

import view.theme.SwissBelTheme;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Operasional");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        header.add(SwissBelTheme.statusBadge("Status Live"), BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 12));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiCard("Total Kamar", "50", "3 Tipe Kamar Aktif", "Aktif"));
        kpiGrid.add(kpiCard("Tersedia (Ready)", "11", "Siap check-in", "Tersedia"));
        kpiGrid.add(kpiCard("Terisi (Occupied)", "34", "Okupansi 76,4%", "Terisi"));
        kpiGrid.add(kpiCard("Dibersihkan / Perbaikan", "5", "4 Cleaning • 1 Maintenance", "Pending"));

        JPanel infoCard = SwissBelTheme.createCard();
        infoCard.setLayout(new BorderLayout(0, 8));
        JLabel infoTitle = new JLabel("Ringkasan Modul DB Swiss-Belhotel Indramayu");
        infoTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        JTextArea infoText = new JTextArea(
            "• kamar (nomor_kamar, id_tipe, lantai, status, view, connecting_room)\n" +
            "• tipe_kamar (id_tipe, nama_tipe, harga_malam)\n" +
            "• fasilitas (id_fasilitas, nama_fasilitas, kategori, jam_operasional, kapasitas)\n" +
            "• layanan_tambahan (id_layanan, nama_layanan, kategori, harga, satuan)\n" +
            "• pembayaran (id_pembayaran, id_reservasi, jumlah_bayar, metode_bayar, status_bayar, no_referensi)"
        );
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoCard.add(infoTitle, BorderLayout.NORTH);
        infoCard.add(infoText, BorderLayout.CENTER);

        JPanel topWrap = new JPanel(new BorderLayout(0, 12));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(kpiGrid, BorderLayout.CENTER);

        add(topWrap, BorderLayout.NORTH);
        add(infoCard, BorderLayout.CENTER);
    }

    private JPanel kpiCard(String label, String value, String sub, String badge) {
        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout(0, 4));
        JLabel l1 = new JLabel(label);
        l1.setForeground(SwissBelTheme.TEXT_MUTED);
        l1.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel l2 = new JLabel(value);
        l2.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel l3 = new JLabel(sub);
        l3.setForeground(SwissBelTheme.TEXT_MUTED);
        l3.setFont(new Font("SansSerif", Font.PLAIN, 11));

        card.add(l1, BorderLayout.NORTH);
        card.add(l2, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(l3, BorderLayout.WEST);
        bottom.add(SwissBelTheme.statusBadge(badge), BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }
}