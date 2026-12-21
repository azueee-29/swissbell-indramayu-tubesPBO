package model;

import com.google.gson.annotations.SerializedName;

public class RiwayatTamu {
    @SerializedName("id_reservasi")
    private int idReservasi;

    @SerializedName("kode_booking")
    private String kodeBooking;

    @SerializedName("nomor_kamar")
    private String nomorKamar;

    @SerializedName("nama_tipe")
    private String namaTipe;

    @SerializedName("tgl_checkin")
    private String tglCheckin;

    @SerializedName("tgl_checkout")
    private String tglCheckout;

    @SerializedName("status_reservasi")
    private String statusReservasi;

    @SerializedName("total_tagihan")
    private double totalTagihan;

    public int getIdReservasi() { return idReservasi; }
    public void setIdReservasi(int idReservasi) { this.idReservasi = idReservasi; }

    public String getKodeBooking() { return kodeBooking; }
    public void setKodeBooking(String kodeBooking) { this.kodeBooking = kodeBooking; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public String getNamaTipe() { return namaTipe; }
    public void setNamaTipe(String namaTipe) { this.namaTipe = namaTipe; }

    public String getTglCheckin() { return tglCheckin; }
    public void setTglCheckin(String tglCheckin) { this.tglCheckin = tglCheckin; }

    public String getTglCheckout() { return tglCheckout; }
    public void setTglCheckout(String tglCheckout) { this.tglCheckout = tglCheckout; }

    public String getStatusReservasi() { return statusReservasi; }
    public void setStatusReservasi(String statusReservasi) { this.statusReservasi = statusReservasi; }

    public double getTotalTagihan() { return totalTagihan; }
    public void setTotalTagihan(double totalTagihan) { this.totalTagihan = totalTagihan; }
}