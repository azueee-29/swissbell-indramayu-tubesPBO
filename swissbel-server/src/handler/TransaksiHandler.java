package handler;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import config.Database;
import dao.*;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Map;
import model.Pembayaran;
import model.Reservasi;
import service.PembayaranService;
import service.ReservasiService;

public class TransaksiHandler {
    private final Gson gson = new Gson();
    private final ReservasiService reservasi = new ReservasiService(new ReservasiDao());
    private final PembayaranService pembayaran = new PembayaranService(new PembayaranDao(), new ReservasiDao());
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        // contoh path: /api/reservasi/10/status
        String[] p = ex.getRequestURI().getPath().split("/");
        String query = ex.getRequestURI().getQuery();
        try (Connection c = Database.getConnection()) {
            Object hasil = Map.of("ok", true);
            int id = p.length > 3 ? Integer.parseInt(p[3]) : 0;
            switch (p[2]) {
                case "reservasi" -> {
                    if (method.equals("GET")) hasil = reservasi.daftar(c, param(query, "status"));
                    else if (method.equals("POST")) reservasi.buat(c, body(ex, Reservasi.class));
                    else if (method.equals("PUT") && p.length == 5) {
                        reservasi.ubahStatus(c, id, body(ex, Reservasi.class).getStatus());
                    } else if (method.equals("PUT")) reservasi.ubah(c, id, body(ex, Reservasi.class));
                    else if (method.equals("DELETE")) reservasi.hapus(c, id);
                    if (!method.equals("GET")) siarkan("RESERVASI");
                }
                case "pembayaran" -> {
                    if (method.equals("GET")) hasil = pembayaran.daftar(c);
                    else if (method.equals("POST")) pembayaran.bayar(c, body(ex, Pembayaran.class));
                    else if (method.equals("DELETE")) pembayaran.hapus(c, id);
                    if (!method.equals("GET")) siarkan("PEMBAYARAN");
                }
                default -> throw new IllegalArgumentException("Endpoint tidak dikenal");
            }
            kirim(ex, 200, gson.toJson(hasil));
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            kirim(ex, 400, gson.toJson(Map.of("error", e.getMessage())));
        } catch (Exception e) {
            kirim(ex, 500, gson.toJson(Map.of("error", String.valueOf(e.getMessage()))));
        }
    }

    // Meminta server.js menyiarkan event ke semua client
    private void siarkan(String event) {
        HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:8081/broadcast"))
                .POST(HttpRequest.BodyPublishers.ofString("{\"event\":\"" + event + "\"}"))
                .build();
        http.sendAsync(req, HttpResponse.BodyHandlers.discarding());
    }

    private <T> T body(HttpExchange ex, Class<T> type) {
        return gson.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), type);
    }

    private String param(String query, String key) {
        if (query == null) return "";
        for (String s : query.split("&")) {
            if (s.startsWith(key + "=")) return s.substring(key.length() + 1);
        }
        return "";
    }

    private void kirim(HttpExchange ex, int code, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(code, b.length);
        try (var os = ex.getResponseBody()) { os.write(b); }
    }
}
