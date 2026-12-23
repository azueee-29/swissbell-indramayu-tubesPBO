package model;

public class Reservasi {
    private int id;
    private int idTamu;
    private int idKamar;
    private String namaTamu;
    private String nomorKamar;
    private String tglMasuk;
    private String tglKeluar;
    private String status;
    private String catatan;
    private double total;
    private double dibayar;

    public Reservasi() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTamu() { return idTamu; }
    public void setIdTamu(int idTamu) { this.idTamu = idTamu; }
    public int getIdKamar() { return idKamar; }
    public void setIdKamar(int idKamar) { this.idKamar = idKamar; }
    public String getNamaTamu() { return namaTamu; }
    public void setNamaTamu(String namaTamu) { this.namaTamu = namaTamu; }
    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }
    public String getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(String tglMasuk) { this.tglMasuk = tglMasuk; }
    public String getTglKeluar() { return tglKeluar; }
    public void setTglKeluar(String tglKeluar) { this.tglKeluar = tglKeluar; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public double getDibayar() { return dibayar; }
    public void setDibayar(double dibayar) { this.dibayar = dibayar; }
}
