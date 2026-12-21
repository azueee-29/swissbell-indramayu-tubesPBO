package api;

import com.google.gson.reflect.TypeToken;
import model.RiwayatTamu;
import model.Tamu;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class TamuApiClient extends ApiClient {
    public List<Tamu> getAll(String query) throws IOException, InterruptedException {
        String encoded = query == null ? "" : URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String path = encoded.isEmpty() ? "/tamu" : "/tamu?q=" + encoded;
        HttpRequest req = requestBuilder(path).GET().build();
        String body = sendAndRequireOk(req, "Memuat tamu");
        Type listType = new TypeToken<List<Tamu>>() {}.getType();
        List<Tamu> list = gson.fromJson(body, listType);
        return list != null ? list : Collections.emptyList();
    }

    public Tamu create(Tamu tamu) throws IOException, InterruptedException {
        HttpRequest req = requestBuilder("/tamu")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(tamu)))
            .build();
        String body = sendAndRequireOk(req, "Menambah tamu");
        return gson.fromJson(body, Tamu.class);
    }

    public Tamu update(int idTamu, Tamu tamu) throws IOException, InterruptedException {
        HttpRequest req = requestBuilder("/tamu/" + idTamu)
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(gson.toJson(tamu)))
            .build();
        String body = sendAndRequireOk(req, "Mengubah tamu");
        return gson.fromJson(body, Tamu.class);
    }

    public List<RiwayatTamu> getRiwayat(int idTamu) throws IOException, InterruptedException {
        HttpRequest req = requestBuilder("/tamu/" + idTamu + "/riwayat").GET().build();
        String body = sendAndRequireOk(req, "Memuat riwayat tamu");
        Type listType = new TypeToken<List<RiwayatTamu>>() {}.getType();
        List<RiwayatTamu> list = gson.fromJson(body, listType);
        return list != null ? list : Collections.emptyList();
    }
}