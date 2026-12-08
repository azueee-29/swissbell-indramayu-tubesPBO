package service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class KamarService {
    private static final String API_URL =
        "http://localhost/swissbell-indramayu-tubesPBO/realtime-websocket/public/index.php";
    private static final String WS_URL = "ws://localhost:3000";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public String fetchKamarsJson(String search, String status) throws Exception {
        String qSearch = search == null ? "" : search;
        String qStatus = status == null ? "Semua Status" : status;
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(API_URL + "?search=" + qSearch + "&status=" + qStatus))
            .GET()
            .build();
        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        return res.body();
    }

    public void notifyRealtime(String eventName, int kamarId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("event", eventName);
        obj.addProperty("kamar_id", kamarId);
        String payload = gson.toJson(obj);

        try {
            WebSocketClient ws = new WebSocketClient(URI.create(WS_URL)) {
                @Override public void onOpen(ServerHandshake handshakedata) { send(payload); close(); }
                @Override public void onMessage(String message) {}
                @Override public void onClose(int code, String reason, boolean remote) {}
                @Override public void onError(Exception ex) {}
            };
            ws.connectBlocking();
        } catch (Exception ignored) {
        }
    }
}