package dao;

import model.Kamar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KamarDao {
    public List<Kamar> findAll(Connection conn) throws SQLException {
        List<Kamar> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(Query.SELECT_KAMAR_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kamar k = new Kamar();
                k.setIdKamar(rs.getInt("id_kamar"));
                k.setNomorKamar(rs.getString("nomor_kamar"));
                k.setIdTipe(rs.getInt("id_tipe"));
                k.setNamaTipe(rs.getString("nama_tipe"));
                k.setHargaPerMalam(rs.getDouble("harga_per_malam"));
                k.setLantai(rs.getInt("lantai"));
                k.setStatus(rs.getString("status"));
                k.setView(rs.getString("view"));
                k.setConnectingRoom(rs.getString("connecting_room"));
                list.add(k);
            }
        }
        return list;
    }

    public void updateStatus(Connection conn, int idKamar, String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Query.UPDATE_STATUS_KAMAR)) {
            ps.setString(1, status);
            ps.setInt(2, idKamar);
            ps.executeUpdate();
        }
    }
}