
package api;

import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpRequest;
import java.util.List;

import model.Pembayaran;
import model.Reservasi;

public class TransaksiApiClient extends ApiClient {

    public TransaksiApiClient() {
        super("http://localhost:8082/api");
    }

  
    public List<Reservasi> getReservasi(String status)
            throws IOException, InterruptedException {

        String parameterStatus = "";

        if (status != null && !status.isBlank()) {
            parameterStatus = "?status=" +
                    URLEncoder.encode(status, StandardCharsets.UTF_8);
        }

        Type tipeData = new TypeToken<List<Reservasi>>() {}.getType();

        return get("/reservasi" + parameterStatus, tipeData);
    }

   
    public List<Pembayaran> getPembayaran()
            throws IOException, InterruptedException {

        Type tipeData = new TypeToken<List<Pembayaran>>() {}.getType();

        return get("/pembayaran", tipeData);
    }

    public String kirim(String method, String path, Object data)
            throws IOException, InterruptedException {

        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("Method HTTP tidak boleh kosong.");
        }

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path API tidak boleh kosong.");
        }

        HttpRequest.BodyPublisher body;

        if (data == null || method.equalsIgnoreCase("DELETE")) {
            body = HttpRequest.BodyPublishers.noBody();
        } else {
            body = HttpRequest.BodyPublishers.ofString(gson.toJson(data));
        }

        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "application/json")
                .method(method.toUpperCase(), body)
                .build();

        return sendAndRequireOk(request, "Proses data");
    }


    private <T> T get(String path, Type type)
            throws IOException, InterruptedException {

        HttpRequest request = requestBuilder(path)
                .GET()
                .build();

        String response = sendAndRequireOk(request, "Memuat data");

        return gson.fromJson(response, type);
    }
}
