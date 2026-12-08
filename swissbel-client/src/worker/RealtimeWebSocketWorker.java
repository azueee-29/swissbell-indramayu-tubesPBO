package worker;

import java.net.URI;
import java.util.function.Consumer;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class RealtimeWebSocketWorker {
    private static final String WS_URL = "ws://localhost:3000";
    private final Consumer<String> onEventReceived;
    private WebSocketClient client;

    public RealtimeWebSocketWorker(Consumer<String> onEventReceived) {
        this.onEventReceived = onEventReceived;
    }

    public void connect() {
        client = new WebSocketClient(URI.create(WS_URL)) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                System.out.println("WebSocket connected");
            }

            @Override
            public void onMessage(String message) {
                if (onEventReceived != null) {
                    onEventReceived.accept(message);
                }
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("WebSocket closed: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                System.err.println("WebSocket error: " + ex.getMessage());
            }
        };
        client.connect();
    }
}