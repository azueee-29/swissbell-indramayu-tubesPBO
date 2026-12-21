package dao;

import model.Tamu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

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
}