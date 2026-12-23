package view.reservasi;

import controller.TransaksiController;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Reservasi;
import view.theme.SwissBelTheme;
import worker.RealtimeWebSocketWorker;

public class ReservasiPanel extends JPanel {
    private final TransaksiController controller = new TransaksiController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Tamu", "Kamar", "Masuk", "Keluar", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"SEMUA", "AKTIF", "CHECKIN", "SELESAI", "BATAL"});
    private final JLabel info = new JLabel(" ");
    private List<Reservasi> data = new ArrayList<>();

    public ReservasiPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.PAGE_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Reservasi");
        title.setFont(SwissBelTheme.FONT_TITLE);

        // tombol disusun 4 kolom, jumlah baris mengikuti
        JPanel bar = new JPanel(new GridLayout(0, 4, 8, 8));
        bar.setOpaque(false);
        bar.add(filter);
        tombol(bar, "Buat Reservasi", () -> form(null));
        tombol(bar, "Ubah Jadwal", () -> { if (pilih() != null) form(pilih()); });
        tombol(bar, "Hapus", this::hapus);
        tombol(bar, "Check-In", () -> status("CHECKIN"));
        tombol(bar, "Check-Out", () -> status("SELESAI"));
        tombol(bar, "Batalkan", () -> status("BATAL"));
        tombol(bar, "Muat Ulang", this::muat);
        filter.addActionListener(e -> muat());

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);

        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(info, BorderLayout.SOUTH);
        muat();

        // realtime: muat ulang saat ada siaran dari server
        new RealtimeWebSocketWorker(msg -> {
            if (msg.contains("\"RESERVASI\"") || msg.contains("\"PEMBAYARAN\"")) muat();
        }).execute();
    }

    public void muat() {
        String s = (String) filter.getSelectedItem();
        info.setText("Memuat...");
        controller.muatReservasi("SEMUA".equals(s) ? "" : s, list -> {
            data = list;
            model.setRowCount(0);
            for (Reservasi r : list) {
                model.addRow(new Object[]{r.getId(), r.getNamaTamu(), r.getNomorKamar(), r.getTglMasuk(),
                        r.getTglKeluar(), String.format("Rp %,.0f", r.getTotal()), r.getStatus()});
            }
            info.setText(list.size() + " reservasi terbaru ditampilkan");
        }, info::setText);
    }

    private void tombol(JPanel bar, String teks, Runnable aksi) {
        JButton b = SwissBelTheme.createOutlineButton(teks);
        b.addActionListener(e -> aksi.run());
        bar.add(b);
    }

    private Reservasi pilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi terlebih dahulu.");
            return null;
        }
        return data.get(row);
    }

    private void form(Reservasi lama) {
        JTextField tamu = new JTextField(), kamar = new JTextField();
        JTextField masuk = new JTextField(), keluar = new JTextField(), catatan = new JTextField();
        List<Object> isi = new ArrayList<>();
        if (lama == null) {
            isi.addAll(List.of("ID Tamu", tamu, "ID Kamar", kamar));
        } else {
            masuk.setText(lama.getTglMasuk());
            keluar.setText(lama.getTglKeluar());
            catatan.setText(lama.getCatatan());
        }
        isi.addAll(List.of("Tanggal Masuk (yyyy-mm-dd)", masuk, "Tanggal Keluar (yyyy-mm-dd)", keluar, "Catatan", catatan));
        int ok = JOptionPane.showConfirmDialog(this, isi.toArray(), "Form Reservasi", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            Reservasi r = new Reservasi();
            if (lama == null) {
                r.setIdTamu(Integer.parseInt(tamu.getText().trim()));
                r.setIdKamar(Integer.parseInt(kamar.getText().trim()));
            }
            r.setTglMasuk(masuk.getText().trim());
            r.setTglKeluar(keluar.getText().trim());
            r.setCatatan(catatan.getText().trim());
            kirim(lama == null ? "POST" : "PUT", lama == null ? "/reservasi" : "/reservasi/" + lama.getId(), r);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Tamu dan ID Kamar harus angka.");
        }
    }

    private void status(String baru) {
        Reservasi r = pilih();
        if (r == null) return;
        Reservasi data = new Reservasi();
        data.setStatus(baru);
        kirim("PUT", "/reservasi/" + r.getId() + "/status", data);
    }

    private void hapus() {
        Reservasi r = pilih();
        if (r != null && JOptionPane.showConfirmDialog(this, "Hapus reservasi " + r.getId()
                + " beserta pembayarannya?", "Hapus", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            kirim("DELETE", "/reservasi/" + r.getId(), null);
        }
    }

    private void kirim(String method, String path, Object body) {
        controller.kirim(method, path, body, this::muat,
                err -> JOptionPane.showMessageDialog(this, err));
    }
}
