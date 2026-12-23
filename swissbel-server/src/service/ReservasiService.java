package service;

import dao.KamarDao;
import dao.ReservasiDao;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import model.Reservasi;

public class ReservasiService {
    private final ReservasiDao dao;
    private final KamarDao kamarDao = new KamarDao();

    public ReservasiService(ReservasiDao dao) {
        this.dao = dao;
    }

    public List<Reservasi> daftar(Connection c, String status) throws SQLException {
        return dao.findAll(c, status, 0);
    }

    public void buat(Connection c, Reservasi r) throws SQLException {
        r.setId(0);
        int malam = validasi(c, r);
        dao.insert(c, r, malam);
    }

    public void ubah(Connection c, int id, Reservasi r) throws SQLException {
        Reservasi lama = cari(c, id);
        if (!"AKTIF".equals(lama.getStatus())) {
            throw new IllegalArgumentException("Hanya reservasi AKTIF yang bisa diubah");
        }
        r.setId(id);
        r.setIdKamar(lama.getIdKamar());
        dao.update(c, r, validasi(c, r));
    }

    public void ubahStatus(Connection c, int id, String baru) throws SQLException {
        Reservasi r = cari(c, id);
        boolean boleh = ("AKTIF".equals(r.getStatus()) && ("CHECKIN".equals(baru) || "BATAL".equals(baru)))
                || ("CHECKIN".equals(r.getStatus()) && "SELESAI".equals(baru));
        if (!boleh) throw new IllegalArgumentException("Perubahan status tidak diperbolehkan");

        c.setAutoCommit(false);
        try {
            dao.updateStatus(c, id, baru);
            if ("CHECKIN".equals(baru)) kamarDao.updateStatus(c, r.getIdKamar(), "TERISI");
            if ("SELESAI".equals(baru)) kamarDao.updateStatus(c, r.getIdKamar(), "TERSEDIA");
            c.commit();
        } catch (SQLException ex) {
            c.rollback();
            throw ex;
        }
    }

    public void hapus(Connection c, int id) throws SQLException {
        if ("CHECKIN".equals(cari(c, id).getStatus())) {
            throw new IllegalArgumentException("Tamu masih menginap, check-out dahulu");
        }
        dao.delete(c, id);
    }

    private Reservasi cari(Connection c, int id) throws SQLException {
        Reservasi r = dao.findById(c, id);
        if (r == null) throw new IllegalArgumentException("Reservasi tidak ditemukan");
        return r;
    }

    private int validasi(Connection c, Reservasi r) throws SQLException {
        LocalDate masuk = LocalDate.parse(r.getTglMasuk());
        LocalDate keluar = LocalDate.parse(r.getTglKeluar());
        int malam = (int) ChronoUnit.DAYS.between(masuk, keluar);
        if (malam < 1) throw new IllegalArgumentException("Tanggal keluar harus setelah tanggal masuk");
        if (dao.isBentrok(c, r)) throw new IllegalArgumentException("Kamar sudah dipesan pada tanggal tersebut");
        return malam;
    }
}
