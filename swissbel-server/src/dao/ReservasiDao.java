package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Reservasi;

public class ReservasiDao {
    private static final String SELECT =
        "SELECT r.*, t.nama_lengkap, k.nomor_kamar, " +
        "(SELECT COALESCE(SUM(p.jumlah_bayar),0) FROM pembayaran p WHERE p.id_reservasi = r.id_reservasi) dibayar " +
        "FROM reservasi r JOIN tamu t ON r.id_tamu = t.id_tamu JOIN kamar k ON r.id_kamar = k.id_kamar ";

    public List<Reservasi> findAll(Connection c, String status, int id) throws SQLException {
        String sql = SELECT + "WHERE (? = '' OR r.status = ?) AND (? = 0 OR r.id_reservasi = ?) " +
                     "ORDER BY r.id_reservasi DESC LIMIT 50";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setInt(3, id);
            ps.setInt(4, id);
            List<Reservasi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }
    }

    public Reservasi findById(Connection c, int id) throws SQLException {
        List<Reservasi> list = findAll(c, "", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean isBentrok(Connection c, Reservasi r) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservasi WHERE id_kamar = ? AND id_reservasi <> ? " +
                     "AND status IN ('AKTIF','CHECKIN') AND tgl_masuk < ? AND tgl_keluar > ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getIdKamar());
            ps.setInt(2, r.getId());
            ps.setString(3, r.getTglKeluar());
            ps.setString(4, r.getTglMasuk());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Create: total dihitung dari harga tipe kamar
    public void insert(Connection c, Reservasi r, int malam) throws SQLException {
        String sql = "INSERT INTO reservasi (id_tamu, id_kamar, id_user, tgl_masuk, tgl_keluar, jumlah_malam, " +
                     "total_kamar, total_tagihan, status, catatan) " +
                     "SELECT ?, k.id_kamar, 1, ?, ?, ?, t.harga_per_malam * ?, t.harga_per_malam * ?, 'AKTIF', ? " +
                     "FROM kamar k JOIN tipe_kamar t ON k.id_tipe = t.id_tipe WHERE k.id_kamar = ?";
        execute(c, sql, r.getIdTamu(), r.getTglMasuk(), r.getTglKeluar(), malam, malam, malam,
                r.getCatatan(), r.getIdKamar());
    }

    // Update jadwal dan catatan
    public void update(Connection c, Reservasi r, int malam) throws SQLException {
        String sql = "UPDATE reservasi r JOIN kamar k ON r.id_kamar = k.id_kamar " +
                     "JOIN tipe_kamar t ON k.id_tipe = t.id_tipe SET r.tgl_masuk = ?, r.tgl_keluar = ?, " +
                     "r.jumlah_malam = ?, r.total_kamar = t.harga_per_malam * ?, " +
                     "r.total_tagihan = t.harga_per_malam * ? + r.biaya_tambahan, r.catatan = ? " +
                     "WHERE r.id_reservasi = ?";
        execute(c, sql, r.getTglMasuk(), r.getTglKeluar(), malam, malam, malam, r.getCatatan(), r.getId());
    }

    public void updateStatus(Connection c, int id, String status) throws SQLException {
        execute(c, "UPDATE reservasi SET status = ? WHERE id_reservasi = ?", status, id);
    }

    // Delete: data pembayaran terkait ikut terhapus (ON DELETE CASCADE)
    public void delete(Connection c, int id) throws SQLException {
        execute(c, "DELETE FROM reservasi WHERE id_reservasi = ?", id);
    }

    private void execute(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            if (ps.executeUpdate() == 0) throw new SQLException("Data tidak ditemukan");
        }
    }

    private Reservasi map(ResultSet rs) throws SQLException {
        Reservasi r = new Reservasi();
        r.setId(rs.getInt("id_reservasi"));
        r.setIdTamu(rs.getInt("id_tamu"));
        r.setIdKamar(rs.getInt("id_kamar"));
        r.setNamaTamu(rs.getString("nama_lengkap"));
        r.setNomorKamar(rs.getString("nomor_kamar"));
        r.setTglMasuk(rs.getString("tgl_masuk"));
        r.setTglKeluar(rs.getString("tgl_keluar"));
        r.setStatus(rs.getString("status"));
        r.setCatatan(rs.getString("catatan"));
        r.setTotal(rs.getDouble("total_tagihan"));
        r.setDibayar(rs.getDouble("dibayar"));
        return r;
    }
}
