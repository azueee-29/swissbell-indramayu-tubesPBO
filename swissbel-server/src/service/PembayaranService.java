package service;

import dao.PembayaranDao;
import dao.ReservasiDao;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import model.Pembayaran;
import model.Reservasi;

public class PembayaranService {
    private final PembayaranDao dao;
    private final ReservasiDao reservasiDao;

    public PembayaranService(PembayaranDao dao, ReservasiDao reservasiDao) {
        this.dao = dao;
        this.reservasiDao = reservasiDao;
    }

    public List<Pembayaran> daftar(Connection c) throws SQLException {
        return dao.findAll(c);
    }

    public void bayar(Connection c, Pembayaran p) throws SQLException {
        Reservasi r = reservasiDao.findById(c, p.getIdReservasi());
        if (r == null) throw new IllegalArgumentException("Reservasi tidak ditemukan");
        if ("BATAL".equals(r.getStatus())) throw new IllegalArgumentException("Reservasi sudah dibatalkan");
        double sisa = r.getTotal() - r.getDibayar();
        if (p.getJumlah() <= 0 || p.getJumlah() > sisa) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0 dan maksimal " + (long) sisa);
        }
        p.setStatus(p.getJumlah() >= sisa ? "LUNAS" : "DP");
        dao.insert(c, p);
    }

    public void hapus(Connection c, int id) throws SQLException {
        dao.delete(c, id);
    }
}
