package api;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.Tamu;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class TamuApiClient {
    private static final String BASE_URL = "http://localhost:8080/api/tamu";
    private final HttpClient httpClient;
    private final Gson gson;

    public TamuApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public List<Tamu> getAll() throws Exception {
        return search("");
    }

    public List<Tamu> findAll() throws Exception {
        return search("");
    }

    public List<Tamu> search(String keyword) throws Exception {
        String q = keyword == null ? "" : URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "?q=" + q))
            .GET()
            .build();

        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        ensureSuccess(res, "Mengambil data tamu gagal");

        Type listType = new TypeToken<List<Tamu>>() {}.getType();
        List<Tamu> data = gson.fromJson(res.body(), listType);
        return data != null ? data : Collections.emptyList();
    }

    public Tamu createTamu(Tamu tamu) throws Exception {
        return insert(tamu);
    }

    public Tamu insert(Tamu tamu) throws Exception {
        String json = gson.toJson(tamu);
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL))
            .header("Content-Type", "application/json; charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
            .build();

        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        ensureSuccess(res, "Menambah tamu gagal");
        return gson.fromJson(res.body(), Tamu.class);
    }

    public Tamu updateTamu(Tamu tamu) throws Exception {
        return update(tamu);
    }

    public Tamu update(Tamu tamu) throws Exception {
        if (tamu == null) {
            throw new IllegalArgumentException("Data tamu kosong");
        }

        int id = tamu.getIdTamu();
        if (id <= 0) {
            id = extractIdFallback(tamu);
        }
        if (id <= 0) {
            id = resolveIdFromServer(tamu);
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ID tamu tidak valid (0) saat update");
        }
        tamu.setIdTamu(id);

        String json = gson.toJson(tamu);
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/" + id))
            .header("Content-Type", "application/json; charset=UTF-8")
            .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
            .build();

        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        ensureSuccess(res, "Mengubah tamu gagal");

        Tamu updated = gson.fromJson(res.body(), Tamu.class);
        if (updated != null) {
            if (updated.getIdTamu() <= 0) updated.setIdTamu(id);
            return updated;
        }
        return tamu;
    }

    public void deleteTamu(int idTamu) throws Exception {
        delete(idTamu);
    }

    public void delete(int idTamu) throws Exception {
        if (idTamu <= 0) {
            throw new IllegalArgumentException("ID tamu tidak valid");
        }
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/" + idTamu))
            .DELETE()
            .build();

        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        ensureSuccess(res, "Menghapus tamu gagal");
    }

    private int resolveIdFromServer(Tamu tamu) {
        try {
            if (tamu.getNik() != null && !tamu.getNik().isBlank()) {
                String nik = tamu.getNik().trim();
                for (Tamu row : search(nik)) {
                    if (nik.equals(row.getNik()) && row.getIdTamu() > 0) {
                        return row.getIdTamu();
                    }
                }
            }
            if (tamu.getEmail() != null && !tamu.getEmail().isBlank()) {
                String email = tamu.getEmail().trim();
                for (Tamu row : search(email)) {
                    if (email.equalsIgnoreCase(row.getEmail()) && row.getIdTamu() > 0) {
                        return row.getIdTamu();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static int extractIdFallback(Tamu tamu) {
        for (String name : new String[]{"getId", "getId_tamu"}) {
            try {
                Method m = tamu.getClass().getMethod(name);
                Object v = m.invoke(tamu);
                if (v instanceof Number) {
                    int val = ((Number) v).intValue();
                    if (val > 0) return val;
                }
            } catch (Exception ignored) {
            }
        }
        for (String fieldName : new String[]{"idTamu", "id", "id_tamu"}) {
            try {
                Field f = tamu.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object v = f.get(tamu);
                if (v instanceof Number) {
                    int val = ((Number) v).intValue();
                    if (val > 0) return val;
                }
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    private static void ensureSuccess(HttpResponse<String> res, String prefix) {
        int code = res.statusCode();
        if (code < 200 || code >= 300) {
            throw new RuntimeException(prefix + " (HTTP " + code + "): " + res.body());
        }
    }
}