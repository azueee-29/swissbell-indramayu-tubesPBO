package dao;

import config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kamar;

public class KamarDao {
    public List<Kamar> findAll(String search, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT id, no_kamar, tipe_kamar, lantai, harga_malam, status_kamar FROM kamars WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (no_kamar LIKE ? OR tipe_kamar LIKE ? OR lantai LIKE ?)");
            String q = "%" + search.trim() + "%";
            params.add(q);
            params.add(q);
            params.add(q);
        }
        if (status != null && !status.isBlank() && !"Semua Status".equalsIgnoreCase(status)) {
            sql.append(" AND status_kamar = ?");
            params.add(status.trim());
        }
        sql.append(" ORDER BY id ASC");

        List<Kamar> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Kamar(
                        rs.getInt("id"),
                        rs.getString("no_kamar"),
                        rs.getString("tipe_kamar"),
                        rs.getString("lantai"),
                        rs.getDouble("harga_malam"),
                        rs.getString("status_kamar")
                    ));
                }
            }
        }
        return result;
    }

    public int insert(Kamar kamar) throws SQLException {
        String sql = "INSERT INTO kamars (no_kamar, tipe_kamar, lantai, harga_malam, status_kamar) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kamar.getNoKamar());
            ps.setString(2, kamar.getTipeKamar());
            ps.setString(3, kamar.getLantai());
            ps.setDouble(4, kamar.getHargaMalam());
            ps.setString(5, kamar.getStatusKamar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean update(Kamar kamar) throws SQLException {
        String sql = "UPDATE kamars SET no_kamar = ?, tipe_kamar = ?, lantai = ?, harga_malam = ?, status_kamar = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kamar.getNoKamar());
            ps.setString(2, kamar.getTipeKamar());
            ps.setString(3, kamar.getLantai());
            ps.setDouble(4, kamar.getHargaMalam());
            ps.setString(5, kamar.getStatusKamar());
            ps.setInt(6, kamar.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String statusKamar) throws SQLException {
        String sql = "UPDATE kamars SET status_kamar = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusKamar);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kamars WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}