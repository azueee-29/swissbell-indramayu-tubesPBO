package model;

import com.google.gson.annotations.SerializedName;

public class Tamu {
    @SerializedName(value = "idTamu", alternate = {"id", "id_tamu"})
    private int idTamu;
    private String namaLengkap;
    private String nik;
    private String noTelp;
    private String email;
    private String alamat;
    private String jenisKelamin;
    private int totalMenginap;

    public Tamu() {}

    public Tamu(int idTamu, String namaLengkap, String nik, String noTelp, String email, String alamat, String jenisKelamin) {
        this.idTamu = idTamu;
        this.namaLengkap = namaLengkap;
        this.nik = nik;
        this.noTelp = noTelp;
        this.email = email;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
    }

    public int getIdTamu() { return idTamu; }
    public void setIdTamu(int idTamu) { this.idTamu = idTamu; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }
    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }
    public int getTotalMenginap() { return totalMenginap; }
    public void setTotalMenginap(int totalMenginap) { this.totalMenginap = totalMenginap; }
}