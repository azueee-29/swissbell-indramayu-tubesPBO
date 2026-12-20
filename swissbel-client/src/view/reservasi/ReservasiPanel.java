package view.reservasi;

import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReservasiPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"id_reservasi", "nomor_kamar", "tgl_checkin", "tgl_checkout", "total_tagihan", "status_reservasi"}, 0
    );

    public ReservasiPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Reservasi");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JButton btnNew = SwissBelTheme.createPrimaryButton("+ Buat Reservasi Baru");
        top.add(title, BorderLayout.WEST);
        top.add(btnNew, BorderLayout.EAST);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tabs.setOpaque(false);
        for (String t : new String[]{"Semua", "Siap Check-In", "Sedang Menginap", "Check-Out Hari Ini", "Dibatalkan"}) {
            tabs.add(new JButton(t));
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        model.addRow(new Object[]{"SBI-2026-0841", "304", "2026-12-05", "2026-12-10", "Rp 1.370.000", "Menunggu Check-In"});
        model.addRow(new Object[]{"SBI-2026-0838", "204", "2026-12-05", "2026-12-07", "Rp 2.530.000", "Sedang Menginap"});

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout());
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(tabs, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }
}