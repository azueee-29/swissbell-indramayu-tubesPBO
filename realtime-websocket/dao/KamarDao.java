package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KamarDao {
    public List<String> listNomorDanStatus(Connection conn) throws SQLException {
        String sql = "SELECT id_kamar, nomor_kamar, status FROM kamar ORDER BY nomor_kamar ASC";
        List<String> rows = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(rs.getInt("id_kamar") + "|" + rs.getString("nomor_kamar") + "|" + rs.getString("status"));
            }
        }
        return rows;
    }
}