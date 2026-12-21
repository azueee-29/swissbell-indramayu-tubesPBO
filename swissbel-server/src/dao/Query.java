package dao;

public final class Query {
    private Query() {}

    public static final String SELECT_KAMAR_JOIN =
        "SELECT k.id_kamar, k.nomor_kamar, k.id_tipe, t.nama_tipe, t.harga_per_malam, " +
        "k.lantai, k.status, k.view, k.connecting_room " +
        "FROM kamar k JOIN tipe_kamar t ON k.id_tipe = t.id_tipe ORDER BY k.nomor_kamar ASC";

    public static final String INSERT_KAMAR =
        "INSERT INTO kamar (nomor_kamar, id_tipe, lantai, status, view, connecting_room) VALUES (?, ?, ?, ?, ?, ?)";

    public static final String UPDATE_STATUS_KAMAR =
        "UPDATE kamar SET status = ? WHERE id_kamar = ?";

    public static final String SELECT_TAMU_SEARCH =
        "SELECT id_tamu, nama_lengkap, nik, no_telp, email, alamat, jenis_kelamin, created_at " +
        "FROM tamu WHERE nama_lengkap LIKE ? OR nik LIKE ? OR no_telp LIKE ? ORDER BY id_tamu DESC";

    public static final String INSERT_TAMU =
        "INSERT INTO tamu (nama_lengkap, nik, no_telp, email, alamat, jenis_kelamin) VALUES (?, ?, ?, ?, ?, ?)";

    public static final String UPDATE_TAMU =
        "UPDATE tamu SET nama_lengkap = ?, nik = ?, no_telp = ?, email = ?, alamat = ?, jenis_kelamin = ? WHERE id_tamu = ?";
}