package ws;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WsIndexClient {
    public static void main(String[] args) throws Exception {
        String wsUrl = "ws://localhost:8081/ws/kamar";
        WebSocketClient client = new WebSocketClient(new URI(wsUrl)) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                System.out.println("Terhubung ke " + wsUrl);
                send("{\"event\":\"REQUEST_SNAPSHOT\"}");
            }

            @Override
            public void onMessage(String message) {
                System.out.println("Pesan realtime: " + message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("Koneksi ditutup (" + code + "): " + reason);
            }

            @Override
            public void onError(Exception ex) {
                System.err.println("Error WebSocket: " + ex.getMessage());
            }
        };

        client.connectBlocking();
        Thread.sleep(3000);
        client.close();
    }
}