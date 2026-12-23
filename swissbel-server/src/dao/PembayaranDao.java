package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

public class PembayaranDao {
    public List<Pembayaran> findAll(Connection c) throws SQLException {
        String sql = "SELECT p.*, t.nama_lengkap FROM pembayaran p " +
                     "JOIN reservasi r ON p.id_reservasi = r.id_reservasi " +
                     "JOIN tamu t ON r.id_tamu = t.id_tamu ORDER BY p.id_pembayaran DESC LIMIT 50";
        List<Pembayaran> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pembayaran p = new Pembayaran();
                p.setId(rs.getInt("id_pembayaran"));
                p.setIdReservasi(rs.getInt("id_reservasi"));
                p.setNamaTamu(rs.getString("nama_lengkap"));
                p.setJumlah(rs.getDouble("jumlah_bayar"));
                p.setMetode(rs.getString("metode_bayar"));
                p.setTanggal(rs.getString("tgl_bayar"));
                p.setStatus(rs.getString("status_bayar"));
                list.add(p);
            }
        }
        return list;
    }

    public void insert(Connection c, Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_reservasi, jumlah_bayar, metode_bayar, tgl_bayar, status_bayar) " +
                     "VALUES (?, ?, ?, CURDATE(), ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getIdReservasi());
            ps.setDouble(2, p.getJumlah());
            ps.setString(3, p.getMetode());
            ps.setString(4, p.getStatus());
            ps.executeUpdate();
        }
    }

    public void delete(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pembayaran WHERE id_pembayaran = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Data tidak ditemukan");
        }
    }
}
