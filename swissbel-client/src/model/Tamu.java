package model;

public class Tamu {
    private int id;
    private String namaLengkap;
    private String nik;
    private String noTelp;
    private String email;
    private String alamat;
    private String jenisKelamin;
    private String createdAt;

    public Tamu() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdTamu() { return id; }
    public void setIdTamu(int idTamu) { this.id = idTamu; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNama() { return namaLengkap; }
    public void setNama(String nama) { this.namaLengkap = nama; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }

    public String getNoTelepon() { return noTelp; }
    public void setNoTelepon(String noTelepon) { this.noTelp = noTelepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}