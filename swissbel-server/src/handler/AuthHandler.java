package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import config.Database;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthHandler implements HttpHandler {
    private static final Pattern USERNAME_PATTERN =
        Pattern.compile("\"username\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("\"password\"\\s*:\\s*\"([^\"]*)\"");

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"message\":\"Method tidak diizinkan.\"}");
            return;
        }

        String body;
        try (InputStream is = exchange.getRequestBody()) {
            body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        String username = extractJsonString(USERNAME_PATTERN, body).trim();
        String password = extractJsonString(PASSWORD_PATTERN, body);

        if (username.isEmpty() || password.isEmpty()) {
            sendJson(exchange, 400, "{\"message\":\"Username dan kata sandi wajib diisi.\"}");
            return;
        }

        String sql = "SELECT id_user, username, nama_lengkap, role " +
                     "FROM `user` " +
                     "WHERE username = ? AND password = ? AND aktif = 'Ya' " +
                     "LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    sendJson(exchange, 401, "{\"message\":\"Username atau kata sandi salah.\"}");
                    return;
                }

                int idUser = rs.getInt("id_user");
                String dbUser = rs.getString("username");
                String namaLengkap = rs.getString("nama_lengkap");
                String role = rs.getString("role");
                String token = "SB-" + UUID.randomUUID();

                String json = String.format(
                    "{\"token\":\"%s\",\"id_user\":%d,\"username\":\"%s\",\"nama_lengkap\":\"%s\",\"role\":\"%s\"}",
                    escapeJson(token),
                    idUser,
                    escapeJson(dbUser),
                    escapeJson(namaLengkap),
                    escapeJson(role)
                );
                sendJson(exchange, 200, json);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"message\":\"Kesalahan server saat autentikasi.\"}");
        }
    }

    private String extractJsonString(Pattern pattern, String json) {
        Matcher m = pattern.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
