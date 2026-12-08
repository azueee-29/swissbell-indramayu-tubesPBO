
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

public class Index {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8080;

    private static final String DB_URL =
        "jdbc:mysql://127.0.0.1:3306/db_swissbel_indramayu";

    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final String WS_URL =
        "http://127.0.0.1:3000/notify";

    private static final Gson gson = new Gson();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(HOST, PORT), 0
        );

        server.createContext("/kamar", Index::handleRequest);

        server.setExecutor(null);
        server.start();

        System.out.println(
            "Server berjalan di http://" + HOST + ":" + PORT
        );
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            DB_URL, DB_USER, DB_PASS
        );
    }

    private static void sendResponse(
        HttpExchange exchange,
        int status,
        Object data
    ) throws IOException {

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        byte[] response = gson.toJson(data)
            .getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    private static JsonObject readInput(
        HttpExchange exchange
    ) throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        return body.isEmpty()
            ? new JsonObject()
            : JsonParser.parseString(body).getAsJsonObject();
    }

    private static Map<String, String> getParams(
        String query
    ) throws UnsupportedEncodingException {

        Map<String, String> params = new HashMap<>();

        if (query == null) return params;

        for (String item : query.split("&")) {
            String[] pair = item.split("=", 2);

            if (pair.length == 2) {
                params.put(
                    URLDecoder.decode(pair[0], "UTF-8"),
                    URLDecoder.decode(pair[1], "UTF-8")
                );
            }
        }

        return params;
    }

    private static void notifyWs(String event, int id) {

        try {
            URL url = new URL(WS_URL);
            HttpURLConnection conn =
                (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty(
                "Content-Type", "application/json"
            );
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);

            Map<String, Object> payload = new HashMap<>();
            payload.put("event", event);
            payload.put("id", id);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(gson.toJson(payload)
                    .getBytes(StandardCharsets.UTF_8));
            }

            conn.getResponseCode();
            conn.disconnect();

        } catch (Exception e) {
            System.out.println(
                "Notifikasi WebSocket gagal: " + e.getMessage()
            );
        }
    }

    private static void handleRequest(
        HttpExchange exchange
    ) throws IOException {

        String method = exchange.getRequestMethod();

        if (method.equals("OPTIONS")) {
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS"
            );
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        try {
            Map<String, String> params =
                getParams(exchange.getRequestURI().getQuery());

            JsonObject input = readInput(exchange);

            switch (method) {

                case "GET": {
                    String search = params.getOrDefault("search", "");
                    String status = params.getOrDefault("status", "");

                    String sql = """
                        SELECT * FROM kamar
                        WHERE no_kamar LIKE ?
                        AND status_kamar LIKE ?
                        """;

                    List<Map<String, Object>> result =
                        new ArrayList<>();

                    try (Connection conn = getConnection();
                         PreparedStatement ps =
                             conn.prepareStatement(sql)) {

                        ps.setString(1, "%" + search + "%");
                        ps.setString(2, "%" + status + "%");

                        ResultSet rs = ps.executeQuery();

                        while (rs.next()) {
                            Map<String, Object> row =
                                new HashMap<>();

                            row.put("id", rs.getInt("id"));
                            row.put("no_kamar",
                                rs.getString("no_kamar"));
                            row.put("tipe_kamar",
                                rs.getString("tipe_kamar"));
                            row.put("lantai",
                                rs.getString("lantai"));
                            row.put("harga_malam",
                                rs.getDouble("harga_malam"));
                            row.put("status_kamar",
                                rs.getString("status_kamar"));

                            result.add(row);
                        }
                    }

                    sendResponse(exchange, 200,
                        Map.of("ok", true, "data", result));
                    break;
                }

                case "POST": {
                    String sql = """
                        INSERT INTO kamar
                        (no_kamar, tipe_kamar, lantai,
                         harga_malam, status_kamar)
                        VALUES (?, ?, ?, ?, ?)
                        """;

                    try (Connection conn = getConnection();
                         PreparedStatement ps =
                             conn.prepareStatement(
                                 sql, Statement.RETURN_GENERATED_KEYS
                             )) {

                        ps.setString(1,
                            input.get("no_kamar").getAsString());
                        ps.setString(2,
                            input.get("tipe_kamar").getAsString());
                        ps.setString(3,
                            input.has("lantai")
                                ? input.get("lantai").getAsString()
                                : "Lantai 1");
                        ps.setDouble(4,
                            input.has("harga_malam")
                                ? input.get("harga_malam").getAsDouble()
                                : 0);
                        ps.setString(5,
                            input.has("status_kamar")
                                ? input.get("status_kamar").getAsString()
                                : "Tersedia");

                        ps.executeUpdate();

                        ResultSet keys = ps.getGeneratedKeys();
                        keys.next();

                        int id = keys.getInt(1);

                        notifyWs("kamar_created", id);

                        sendResponse(exchange, 201,
                            Map.of("ok", true, "id", id));
                    }
                    break;
                }

                case "PUT": {
                    int id = input.has("id")
                        ? input.get("id").getAsInt()
                        : Integer.parseInt(
                            params.getOrDefault("id", "0")
                        );

                    if (id <= 0) {
                        sendResponse(exchange, 400,
                            Map.of("ok", false,
                                "error", "ID kamar tidak valid."));
                        break;
                    }

                    String sql = """
                        UPDATE kamar SET
                        no_kamar = ?,
                        tipe_kamar = ?,
                        lantai = ?,
                        harga_malam = ?,
                        status_kamar = ?
                        WHERE id = ?
                        """;

                    try (Connection conn = getConnection();
                         PreparedStatement ps =
                             conn.prepareStatement(sql)) {

                        ps.setString(1,
                            input.get("no_kamar").getAsString());
                        ps.setString(2,
                            input.get("tipe_kamar").getAsString());
                        ps.setString(3,
                            input.get("lantai").getAsString());
                        ps.setDouble(4,
                            input.get("harga_malam").getAsDouble());
                        ps.setString(5,
                            input.get("status_kamar").getAsString());
                        ps.setInt(6, id);

                        ps.executeUpdate();
                    }

                    notifyWs("kamar_updated", id);

                    sendResponse(exchange, 200,
                        Map.of("ok", true));
                    break;
                }

                case "DELETE": {
                    int id = Integer.parseInt(
                        params.getOrDefault(
                            "id",
                            input.has("id")
                                ? input.get("id").getAsString()
                                : "0"
                        )
                    );

                    if (id <= 0) {
                        sendResponse(exchange, 400,
                            Map.of("ok", false,
                                "error", "ID kamar tidak valid."));
                        break;
                    }

                    try (Connection conn = getConnection();
                         PreparedStatement ps =
                             conn.prepareStatement(
                                 "DELETE FROM kamar WHERE id = ?"
                             )) {

                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }

                    notifyWs("kamar_deleted", id);

                    sendResponse(exchange, 200,
                        Map.of("ok", true));
                    break;
                }

                default:
                    sendResponse(exchange, 405,
                        Map.of("ok", false,
                            "error", "Method tidak diizinkan"));
            }

        } catch (Exception e) {
            sendResponse(exchange, 500,
                Map.of("ok", false,
                    "error", e.getMessage()));
        }
    }
}
