package view.akun;

import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AkunSesiPanel extends JPanel {
    public AkunSesiPanel(String activeUser) {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Akun Staf & Sesi Login");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JButton btnAdd = SwissBelTheme.createPrimaryButton("+ Tambah Akun Staf");
        top.add(title, BorderLayout.WEST);
        top.add(btnAdd, BorderLayout.EAST);

        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nama Staf", "Jabatan", "Login Terakhir", "Status Sesi"}, 0
        );
        model.addRow(new Object[]{activeUser, "Admin / Front Office", "2026-12-20 20:56 WIB", "Aktif"});
        model.addRow(new Object[]{"Dian Permata", "Resepsionis Pagi", "2026-12-17 07:02 WIB", "Aktif"});
        model.addRow(new Object[]{"Nadia Putri", "Resepsionis Malam", "2026-12-16 22:00 WIB", "Logout"});

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BorderLayout());
        JTable table = new JTable(model);
        table.setRowHeight(28);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }
}