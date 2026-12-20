package service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dao.KamarDao;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

public class KamarService extends WebSocketServer {
    private final Set<WebSocket> clients = Collections.synchronizedSet(new HashSet<>());
    private final KamarDao kamarDao = new KamarDao();
    private final Gson gson = new Gson();

    public KamarService(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        clients.add(conn);
        System.out.println("Client terhubung: " + conn.getRemoteSocketAddress());

        JsonObject welcome = new JsonObject();
        welcome.addProperty("event", "CONNECTED");
        welcome.addProperty("message", "WebSocket realtime aktif");
        conn.send(gson.toJson(welcome));
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        clients.remove(conn);
        System.out.println("Client terputus: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        kamarDao.catatEvent(message);
        broadcastEvent(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("WebSocket error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("Realtime WebSocket Server berjalan di ws://localhost:" + getPort());
    }

    public void broadcastEvent(String payload) {
        synchronized (clients) {
            for (WebSocket client : clients) {
                if (client.isOpen()) {
                    client.send(payload);
                }
            }
        }
    }
}