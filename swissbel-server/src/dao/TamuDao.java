package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Tamu;

public class TamuDao {
    public List<Tamu> search(Connection conn, String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Tamu> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(Query.SELECT_TAMU_SEARCH)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tamu t = new Tamu();
                    t.setId(rs.getInt("id_tamu"));
                    t.setNamaLengkap(rs.getString("nama_lengkap"));
                    t.setNik(rs.getString("nik"));
                    t.setNoTelp(rs.getString("no_telp"));
                    t.setEmail(rs.getString("email"));
                    t.setAlamat(rs.getString("alamat"));
                    t.setJenisKelamin(rs.getString("jenis_kelamin"));
                    t.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public Tamu insert(Connection conn, Tamu t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Query.INSERT_TAMU, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNamaLengkap());
            ps.setString(2, t.getNik());
            ps.setString(3, t.getNoTelp());
            ps.setString(4, t.getEmail());
            ps.setString(5, t.getAlamat());
            ps.setString(6, t.getJenisKelamin());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
        }
        return t;
    }

    public Tamu update(Connection conn, Tamu t) throws SQLException {
        if (t == null || t.getId() <= 0) {
            throw new SQLException("ID tamu tidak valid untuk update");
        }
        String sql = "UPDATE tamu SET nama_lengkap = ?, nik = ?, no_telp = ?, email = ?, alamat = ?, jenis_kelamin = ? WHERE id_tamu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNamaLengkap());
            ps.setString(2, t.getNik());
            ps.setString(3, t.getNoTelp());
            ps.setString(4, t.getEmail());
            ps.setString(5, t.getAlamat());
            ps.setString(6, t.getJenisKelamin());
            ps.setInt(7, t.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Tamu dengan id_tamu=" + t.getId() + " tidak ditemukan di database");
            }
        }
        return t;
    }

    public int delete(Connection conn, int idTamu) throws SQLException {
        String sql = "DELETE FROM tamu WHERE id_tamu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTamu);
            return ps.executeUpdate();
        }
    }
}