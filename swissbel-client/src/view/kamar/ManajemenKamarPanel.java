package view.kamar;

import controller.KamarController;
import model.Kamar;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManajemenKamarPanel extends JPanel {
    private final KamarController controller = new KamarController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ManajemenKamarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Manajemen Data Kamar - Swiss-Belinn Indramayu");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "No. Kamar", "ID Tipe", "Tipe Kamar", "Harga/Malam", "Lantai", "Status", "View", "Connecting"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnTambah = new JButton("Tambah Kamar");
        JButton btnEdit = new JButton("Edit / Ubah Status");
        JButton btnHapus = new JButton("Hapus");

        btnRefresh.addActionListener(e -> refreshTable());

        btnTambah.addActionListener(e -> {
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            KamarFormDialog dialog = new KamarFormDialog(parent, "Tambah Kamar Baru", null);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                controller.tambahKamar(dialog.getKamar(), this::refreshTable);
            }
        });

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris kamar terlebih dahulu!");
                return;
            }
            Kamar existing = new Kamar(
                (int) tableModel.getValueAt(row, 0),
                tableModel.getValueAt(row, 1).toString(),
                (int) tableModel.getValueAt(row, 2),
                (int) tableModel.getValueAt(row, 5),
                tableModel.getValueAt(row, 6).toString(),
                tableModel.getValueAt(row, 7).toString(),
                tableModel.getValueAt(row, 8).toString()
            );
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            KamarFormDialog dialog = new KamarFormDialog(parent, "Edit Data Kamar", existing);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                controller.ubahKamar(dialog.getKamar(), this::refreshTable);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris kamar yang ingin dihapus!");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus kamar ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                controller.hapusKamar(id, this::refreshTable);
            }
        });

        btnPanel.add(btnRefresh);
        btnPanel.add(btnTambah);
        btnPanel.add(btnEdit);
        btnPanel.add(btnHapus);
        add(btnPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshTable() {
        controller.loadData(tableModel);
    }
}