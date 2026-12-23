package server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import config.Database;
import dao.KamarDao;
import dao.TamuDao;
import model.Kamar;
import model.Tamu;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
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
            try (Connection conn = Database.getConnection()) {
                if ("GET".equalsIgnoreCase(method)) {
                    String rawQuery = exchange.getRequestURI().getRawQuery();
                    String q = extractParam(rawQuery, "q");
                    List<Tamu> rows = tamuDao.search(conn, q);
                    sendJson(exchange, 200, gson.toJson(rows));
                } else if ("POST".equalsIgnoreCase(method)) {
                    Tamu body = gson.fromJson(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8), Tamu.class);
                    Tamu saved = tamuDao.insert(conn, body);
                    sendJson(exchange, 201, gson.toJson(saved));
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
            } catch (Exception ex) {
                sendJson(exchange, 500, "{\"error\":\"" + safeError(ex) + "\"}");
            }
        });

        server.createContext("/api/kamar", exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            try (Connection conn = Database.getConnection()) {
                if ("GET".equalsIgnoreCase(method) && "/api/kamar".equals(path)) {
                    List<Kamar> rows = kamarDao.findAll(conn);
                    sendJson(exchange, 200, gson.toJson(rows));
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
                    kamarDao.updateStatus(conn, idKamar, payload.status.trim());
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else {
                    sendJson(exchange, 404, "{\"error\":\"Endpoint kamar tidak ditemukan\"}");
                }
            } catch (Exception ex) {
                sendJson(exchange, 500, "{\"error\":\"" + safeError(ex) + "\"}");
            }
        });

        server.start();
        System.out.println("ApiServer berjalan di http://localhost:8080/api");
    }

    private static String safeError(Exception ex) {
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

    private static void sendJson(com.sun.net.httpserver.HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}