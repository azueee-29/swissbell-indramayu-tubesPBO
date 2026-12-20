apackage view.kamar;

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

        JLabel title = new JLabel("Manajemen Data Kamar - Swiss-Belhotel Indramayu");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        String[] cols = {
            "ID", "No. Kamar", "ID Tipe", "Tipe Kamar",
            "Harga/Malam", "Lantai", "Status", "View", "Connecting"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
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

            int idKamar = toInt(tableModel.getValueAt(row, 0));
            String nomorKamar = toStr(tableModel.getValueAt(row, 1));
            int idTipe = toInt(tableModel.getValueAt(row, 2));
            String namaTipe = toStr(tableModel.getValueAt(row, 3));
            double hargaMalam = toDouble(tableModel.getValueAt(row, 4));
            int lantai = toInt(tableModel.getValueAt(row, 5));
            String status = toStr(tableModel.getValueAt(row, 6));
            String view = toStr(tableModel.getValueAt(row, 7));
            boolean connecting = "Ya".equalsIgnoreCase(toStr(tableModel.getValueAt(row, 8)))
                || Boolean.parseBoolean(toStr(tableModel.getValueAt(row, 8)));

            Kamar existing = new Kamar(
                idKamar, nomorKamar, idTipe, namaTipe,
                lantai, status, view, connecting, hargaMalam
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
            int id = toInt(tableModel.getValueAt(row, 0));
            int confirm = JOptionPane.showConfirmDialog(
                this, "Yakin ingin menghapus kamar ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION
            );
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

    private static String toStr(Object v) {
        return v == null ? "" : v.toString();
    }

    private static int toInt(Object v) {
        if (v instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(toStr(v).trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static double toDouble(Object v) {
        if (v instanceof Number n) return n.doubleValue();
        try {
            String cleaned = toStr(v).replaceAll("[^0-9.,]", "").replace(",", ".");
            return cleaned.isBlank() ? 0.0 : Double.parseDouble(cleaned);
        } catch (Exception e) {
            return 0.0;
        }
    }
}