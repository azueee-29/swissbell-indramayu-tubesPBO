package api;

import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.http.HttpRequest;
import java.util.List;
import model.Pembayaran;
import model.Reservasi;

public class TransaksiApiClient extends ApiClient {
    public TransaksiApiClient() {
        super("http://localhost:8082/api");
    }

    public List<Reservasi> getReservasi(String status) throws IOException, InterruptedException {
        return get("/reservasi?status=" + status, new TypeToken<List<Reservasi>>() {}.getType());
    }

    public List<Pembayaran> getPembayaran() throws IOException, InterruptedException {
        return get("/pembayaran", new TypeToken<List<Pembayaran>>() {}.getType());
    }

    // method: POST, PUT, atau DELETE
    public String kirim(String method, String path, Object data) throws IOException, InterruptedException {
        HttpRequest.BodyPublisher body = data == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(gson.toJson(data));
        HttpRequest req = requestBuilder(path).header("Content-Type", "application/json")
                .method(method, body).build();
        return sendAndRequireOk(req, "Proses data");
    }

    private <T> T get(String path, Type type) throws IOException, InterruptedException {
        return gson.fromJson(sendAndRequireOk(requestBuilder(path).GET().build(), "Memuat data"), type);
    }
}
