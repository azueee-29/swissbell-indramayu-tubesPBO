package api;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.Kamar;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class KamarApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private final Gson gson = new Gson();
    private String authToken;

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String login(String username, String password) throws IOException, InterruptedException {
        String body = gson.toJson(Map.of("username", username, "password", password));
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/auth/login"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            Map<?, ?> map = gson.fromJson(res.body(), Map.class);
            Object token = map != null ? map.get("token") : null;
            this.authToken = token != null ? token.toString() : "SESSION_OK";
            return this.authToken;
        }
        throw new IOException("Login gagal (HTTP " + res.statusCode() + "): " + res.body());
    }

    public List<Kamar> getAllKamar() throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/kamar"))
            .GET();
        if (authToken != null && !authToken.isBlank()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            Type listType = new TypeToken<List<Kamar>>() {}.getType();
            List<Kamar> list = gson.fromJson(res.body(), listType);
            return list != null ? list : Collections.emptyList();
        }
        throw new IOException("Gagal memuat kamar (HTTP " + res.statusCode() + "): " + res.body());
    }

    public Kamar createKamar(Kamar kamar) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/kamar"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(kamar)));
        if (authToken != null && !authToken.isBlank()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            if (res.body() == null || res.body().isBlank()) {
                return kamar;
            }
            return gson.fromJson(res.body(), Kamar.class);
        }
        throw new IOException("Gagal menambah kamar (HTTP " + res.statusCode() + "): " + res.body());
    }

    public Kamar updateKamar(int idKamar, Kamar kamar) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/kamar/" + idKamar))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(gson.toJson(kamar)));
        if (authToken != null && !authToken.isBlank()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            if (res.body() == null || res.body().isBlank()) {
                return kamar;
            }
            return gson.fromJson(res.body(), Kamar.class);
        }
        throw new IOException("Gagal mengupdate kamar (HTTP " + res.statusCode() + "): " + res.body());
    }

    public void updateStatusKamar(int idKamar, String status) throws IOException, InterruptedException {
        String body = gson.toJson(Map.of("status", status));
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/kamar/" + idKamar + "/status"))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body));
        if (authToken != null && !authToken.isBlank()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new IOException("Gagal ubah status kamar (HTTP " + res.statusCode() + "): " + res.body());
        }
    }

    public void deleteKamar(int idKamar) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/kamar/" + idKamar))
            .DELETE();
        if (authToken != null && !authToken.isBlank()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new IOException("Gagal menghapus kamar (HTTP " + res.statusCode() + "): " + res.body());
        }
    }
}