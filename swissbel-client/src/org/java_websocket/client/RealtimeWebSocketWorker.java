package worker;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import javax.swing.*;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;

public class RealtimeWebSocketWorker extends SwingWorker<Void, String> {
    private static final String WS_URI = "ws://localhost:8081/ws/kamar";
    private final Consumer<String> onMessageCallback;
    private WebSocketClient client;

    public RealtimeWebSocketWorker() {
        this(msg -> {});
    }

    public RealtimeWebSocketWorker(Consumer<String> onMessageCallback) {
        this.onMessageCallback = onMessageCallback;
    }

    @Override
    protected Void doInBackground() {
        try {
            client = new WebSocketClient(new URI(WS_URI)) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    publish("CONNECTED");
                    send("{\"event\":\"REQUEST_SNAPSHOT\"}");
                }

                @Override
                public void onMessage(String message) {
                    publish(message);
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    publish("CLOSED:" + code);
                }

                @Override
                public void onError(Exception ex) {
                    publish("ERROR:" + ex.getMessage());
                }
            };

            client.connectBlocking();
            while (!isCancelled()) {
                Thread.sleep(1000);
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            publish("ERROR:" + ex.getMessage());
        }
        return null;
    }

    @Override
    protected void process(List<String> chunks) {
        for (String msg : chunks) {
            onMessageCallback.accept(msg);
        }
    }

    public void sendMessage(String jsonPayload) {
        if (client != null && client.isOpen()) {
            client.send(jsonPayload);
        }
    }

    public void closeConnection() {
        cancel(true);
        if (client != null && client.isOpen()) {
            client.close();
        }
    }
}