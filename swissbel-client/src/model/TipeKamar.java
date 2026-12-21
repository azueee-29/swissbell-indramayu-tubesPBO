package model;

import com.google.gson.annotations.SerializedName;

public class TipeKamar {
    @SerializedName("id_tipe")
    private int idTipe;

    @SerializedName("nama_tipe")
    private String namaTipe;

    @SerializedName("harga_per_malam")
    private double hargaPerMalam;

    private int kapasitas;

    @SerializedName("view_tersedia")
    private String viewTersedia;

    @SerializedName("fasilitas_kamar")
    private String fasilitasKamar;

    public int getIdTipe() { return idTipe; }
    public void setIdTipe(int idTipe) { this.idTipe = idTipe; }

    public String getNamaTipe() { return namaTipe; }
    public void setNamaTipe(String namaTipe) { this.namaTipe = namaTipe; }

    public double getHargaPerMalam() { return hargaPerMalam; }
    public void setHargaPerMalam(double hargaPerMalam) { this.hargaPerMalam = hargaPerMalam; }

    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }

    public String getViewTersedia() { return viewTersedia; }
    public void setViewTersedia(String viewTersedia) { this.viewTersedia = viewTersedia; }

    public String getFasilitasKamar() { return fasilitasKamar; }
    public void setFasilitasKamar(String fasilitasKamar) { this.fasilitasKamar = fasilitasKamar; }
}