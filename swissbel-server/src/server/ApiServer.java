package server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import config.Database;
import dao.KamarDao;
import dao.Query;
import dao.TamuDao;
import model.Kamar;
import model.Tamu;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class ApiServer {
    private static class StatusPayload {
        String status;
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        Gson gson = new Gson();
        TamuDao tamuDao = new TamuDao();
        KamarDao kamarDao = new KamarDao();

        server.createContext("/api/tamu", exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            try (Connection conn = Database.getConnection()) {
                if ("GET".equalsIgnoreCase(method)) {
                    String rawQuery = exchange.getRequestURI().getRawQuery();
                    String q = extractParam(rawQuery, "q");
                    List<Tamu> rows = tamuDao.search(conn, q);
                    sendJson(exchange, 200, gson.toJson(rows));
                } else if ("POST".equalsIgnoreCase(method)) {
                    Tamu body = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        Tamu.class
                    );
                    if (body == null) {
                        sendJson(exchange, 400, "{\"error\":\"Body tamu wajib diisi\"}");
                        return;
                    }
                    Tamu saved = tamuDao.insert(conn, body);
                    sendJson(exchange, 201, gson.toJson(saved));
                } else if ("PUT".equalsIgnoreCase(method)) {
                    int idTamu = extractTrailingId(path);
                    Tamu body = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        Tamu.class
                    );
                    if (body == null) {
                        sendJson(exchange, 400, "{\"error\":\"Body tamu wajib diisi\"}");
                        return;
                    }
                    if (idTamu > 0) {
                        setTamuIdIfPresent(body, idTamu);
                    }
                    Tamu updated = updateTamuSafe(tamuDao, conn, body, idTamu);
                    sendJson(exchange, 200, gson.toJson(updated));
                } else if ("DELETE".equalsIgnoreCase(method)) {
                    int idTamu = extractTrailingId(path);
                    if (idTamu <= 0) {
                        sendJson(exchange, 400, "{\"error\":\"ID tamu tidak valid\"}");
                        return;
                    }
                    int deleted = deleteTamuSafe(tamuDao, conn, idTamu);
                    if (deleted == 0) {
                        sendJson(exchange, 404, "{\"error\":\"Tamu tidak ditemukan\"}");
                        return;
                    }
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
            } catch (Exception ex) {
                sendJson(exchange, 500, "{\"error\":\"" + safeError(unwrap(ex)) + "\"}");
            } finally {
                exchange.close();
            }
        });

        server.createContext("/api/kamar", exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            try (Connection conn = Database.getConnection()) {
                if ("GET".equalsIgnoreCase(method) && "/api/kamar".equals(path)) {
                    List<Kamar> rows = kamarDao.findAll(conn);
                    sendJson(exchange, 200, gson.toJson(rows));
                } else if ("POST".equalsIgnoreCase(method) && "/api/kamar".equals(path)) {
                    Kamar body = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        Kamar.class
                    );
                    if (body == null || body.getNomorKamar() == null || body.getNomorKamar().isBlank()) {
                        sendJson(exchange, 400, "{\"error\":\"Nomor kamar wajib diisi\"}");
                        return;
                    }

                    int idTipe = body.getIdTipe() > 0 ? body.getIdTipe() : 1;
                    int lantai = body.getLantai() > 0 ? body.getLantai() : 1;
                    String status = (body.getStatus() == null || body.getStatus().isBlank())
                        ? "TERSEDIA"
                        : body.getStatus().trim().toUpperCase();
                    String view = (body.getView() == null || body.getView().isBlank())
                        ? "City View"
                        : body.getView().trim();
                    String connectingRoom = (body.getConnectingRoom() == null || body.getConnectingRoom().isBlank())
                        ? "Tidak"
                        : body.getConnectingRoom().trim();

                    try (PreparedStatement ps = conn.prepareStatement(
                        Query.INSERT_KAMAR,
                        Statement.RETURN_GENERATED_KEYS
                    )) {
                        ps.setString(1, body.getNomorKamar().trim());
                        ps.setInt(2, idTipe);
                        ps.setInt(3, lantai);
                        ps.setString(4, status);
                        ps.setString(5, view);
                        ps.setString(6, connectingRoom);
                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                body.setIdKamar(keys.getInt(1));
                            }
                        }
                    }
                    body.setStatus(status);
                    body.setView(view);
                    body.setConnectingRoom(connectingRoom);
                    sendJson(exchange, 201, gson.toJson(body));
                } else if ("PUT".equalsIgnoreCase(method) && path.matches("/api/kamar/\\d+")) {
                    int idKamar = extractTrailingId(path);
                    Kamar body = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        Kamar.class
                    );
                    if (body == null || body.getNomorKamar() == null || body.getNomorKamar().isBlank()) {
                        sendJson(exchange, 400, "{\"error\":\"Nomor kamar wajib diisi\"}");
                        return;
                    }

                    int idTipe = body.getIdTipe() > 0 ? body.getIdTipe() : 1;
                    int lantai = body.getLantai() > 0 ? body.getLantai() : 1;
                    String status = (body.getStatus() == null || body.getStatus().isBlank())
                        ? "TERSEDIA"
                        : body.getStatus().trim().toUpperCase();
                    String view = (body.getView() == null || body.getView().isBlank())
                        ? "City View"
                        : body.getView().trim();
                    String connectingRoom = (body.getConnectingRoom() == null || body.getConnectingRoom().isBlank())
                        ? "Tidak"
                        : body.getConnectingRoom().trim();

                    String sql = "UPDATE kamar SET nomor_kamar = ?, id_tipe = ?, lantai = ?, status = ?, view = ?, connecting_room = ? WHERE id_kamar = ?";
                    int updated;
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, body.getNomorKamar().trim());
                        ps.setInt(2, idTipe);
                        ps.setInt(3, lantai);
                        ps.setString(4, status);
                        ps.setString(5, view);
                        ps.setString(6, connectingRoom);
                        ps.setInt(7, idKamar);
                        updated = ps.executeUpdate();
                    }
                    if (updated == 0) {
                        sendJson(exchange, 404, "{\"error\":\"Kamar tidak ditemukan\"}");
                        return;
                    }
                    body.setIdKamar(idKamar);
                    body.setStatus(status);
                    body.setView(view);
                    body.setConnectingRoom(connectingRoom);
                    sendJson(exchange, 200, gson.toJson(body));
                } else if ("PUT".equalsIgnoreCase(method) && path.matches("/api/kamar/\\d+/status")) {
                    String[] parts = path.split("/");
                    int idKamar = Integer.parseInt(parts[3]);
                    StatusPayload payload = gson.fromJson(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                        StatusPayload.class
                    );
                    if (payload == null || payload.status == null || payload.status.isBlank()) {
                        sendJson(exchange, 400, "{\"error\":\"Status wajib diisi\"}");
                        return;
                    }
                    kamarDao.updateStatus(conn, idKamar, payload.status.trim().toUpperCase());
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else if ("DELETE".equalsIgnoreCase(method) && path.matches("/api/kamar/\\d+")) {
                    int idKamar = extractTrailingId(path);
                    int deleted;
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kamar WHERE id_kamar = ?")) {
                        ps.setInt(1, idKamar);
                        deleted = ps.executeUpdate();
                    }
                    if (deleted == 0) {
                        sendJson(exchange, 404, "{\"error\":\"Kamar tidak ditemukan\"}");
                        return;
                    }
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else {
                    sendJson(exchange, 404, "{\"error\":\"Endpoint kamar tidak ditemukan\"}");
                }
            } catch (Exception ex) {
                sendJson(exchange, 500, "{\"error\":\"" + safeError(unwrap(ex)) + "\"}");
            } finally {
                exchange.close();
            }
        });

        server.start();
        System.out.println("ApiServer berjalan di http://localhost:8080/api");
    }

    private static Tamu updateTamuSafe(TamuDao tamuDao, Connection conn, Tamu body, int pathId) throws Exception {
        for (String name : new String[]{"update", "updateById"}) {
            try {
                Method m = tamuDao.getClass().getMethod(name, Connection.class, Tamu.class);
                Object res = m.invoke(tamuDao, conn, body);
                return (res instanceof Tamu) ? (Tamu) res : body;
            } catch (NoSuchMethodException ignored) {}
        }

        int id = pathId > 0 ? pathId : extractTamuId(body);
        String nama = readString(body, "getNamaLengkap", "getNama");
        String jk = readString(body, "getJenisKelamin");
        String nik = readString(body, "getNik");
        String telp = readString(body, "getNoTelepon", "getTelepon");
        String email = readString(body, "getEmail");
        String alamat = readString(body, "getAlamat");

        String sql = "UPDATE tamu SET nama_lengkap = ?, jenis_kelamin = ?, nik = ?, no_telepon = ?, email = ?, alamat = ? WHERE id_tamu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jk);
            ps.setString(3, nik);
            ps.setString(4, telp);
            ps.setString(5, email);
            ps.setString(6, alamat);
            ps.setInt(7, id);
            ps.executeUpdate();
        }
        return body;
    }

    private static int deleteTamuSafe(TamuDao tamuDao, Connection conn, int idTamu) throws Exception {
        for (String name : new String[]{"delete", "deleteById"}) {
            try {
                Method m = tamuDao.getClass().getMethod(name, Connection.class, int.class);
                Object res = m.invoke(tamuDao, conn, idTamu);
                return (res instanceof Integer) ? (Integer) res : 1;
            } catch (NoSuchMethodException ignored) {}
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM tamu WHERE id_tamu = ?")) {
            ps.setInt(1, idTamu);
            return ps.executeUpdate();
        }
    }

    private static int extractTrailingId(String path) {
        if (path == null) return 0;
        String[] parts = path.split("/");
        if (parts.length == 0) return 0;
        String last = parts[parts.length - 1];
        return last.matches("\\d+") ? Integer.parseInt(last) : 0;
    }

    private static void setTamuIdIfPresent(Tamu body, int id) {
        for (String name : new String[]{"setIdTamu", "setId"}) {
            try {
                Method m = body.getClass().getMethod(name, int.class);
                m.invoke(body, id);
                return;
            } catch (Exception ignored) {}
        }
    }

    private static int extractTamuId(Tamu body) {
        for (String name : new String[]{"getIdTamu", "getId"}) {
            try {
                Method m = body.getClass().getMethod(name);
                Object v = m.invoke(body);
                if (v instanceof Integer) return (Integer) v;
            } catch (Exception ignored) {}
        }
        return 0;
    }

    private static String readString(Tamu body, String... getters) {
        for (String name : getters) {
            try {
                Method m = body.getClass().getMethod(name);
                Object v = m.invoke(body);
                if (v != null) return String.valueOf(v);
            } catch (Exception ignored) {}
        }
        return "";
    }

    private static Throwable unwrap(Throwable ex) {
        Throwable cur = ex;
        while (cur instanceof InvocationTargetException && cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur;
    }

    private static String safeError(Throwable ex) {
        String msg = ex.getMessage();
        return msg == null ? ex.getClass().getSimpleName() : msg.replace("\"", "'");
    }

    private static String extractParam(String rawQuery, String key) {
        if (rawQuery == null) return "";
        for (String pair : rawQuery.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && key.equals(kv[0])) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}