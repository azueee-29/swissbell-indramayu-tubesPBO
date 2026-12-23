
package model;

public class Kamar {
    private int idKamar;
    private String nomorKamar;
    private int idTipe;
    private String namaTipe;
    private double hargaPerMalam;
    private int lantai;
    private String status;
    private String view;
    private String connectingRoom;

    public Kamar() {}

    public Kamar(int idKamar, String nomorKamar, int idTipe, int lantai, String status, String view, String connectingRoom) {
        this.idKamar = idKamar;
        this.nomorKamar = nomorKamar;
        this.idTipe = idTipe;
        this.lantai = lantai;
        this.status = status;
        this.view = view;
        this.connectingRoom = connectingRoom;
    }

    public Kamar(int idKamar, String nomorKamar, int idTipe, String namaTipe, double hargaPerMalam, int lantai, String status, String view, String connectingRoom) {
        this.idKamar = idKamar;
        this.nomorKamar = nomorKamar;
        this.idTipe = idTipe;
        this.namaTipe = namaTipe;
        this.hargaPerMalam = hargaPerMalam;
        this.lantai = lantai;
        this.status = status;
        this.view = view;
        this.connectingRoom = connectingRoom;
    }

    public int getIdKamar() { return idKamar; }
    public void setIdKamar(int idKamar) { this.idKamar = idKamar; }
    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }
    public int getIdTipe() { return idTipe; }
    public void setIdTipe(int idTipe) { this.idTipe = idTipe; }
    public String getNamaTipe() { return namaTipe; }
    public void setNamaTipe(String namaTipe) { this.namaTipe = namaTipe; }
    public double getHargaPerMalam() { return hargaPerMalam; }
    public void setHargaPerMalam(double hargaPerMalam) { this.hargaPerMalam = hargaPerMalam; }
    public int getLantai() { return lantai; }
    public void setLantai(int lantai) { this.lantai = lantai; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getView() { return view; }
    public void setView(String view) { this.view = view; }
    public String getConnectingRoom() { return connectingRoom; }
    public void setConnectingRoom(String connectingRoom) { this.connectingRoom = connectingRoom; }
}