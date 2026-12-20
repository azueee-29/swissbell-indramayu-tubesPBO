package org.java_websocket.client;

import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;

public abstract class WebSocketClient {
    public WebSocketClient(URI serverUri) {}
    public abstract void onOpen(ServerHandshake handshakedata);
    public abstract void onMessage(String message);
    public abstract void onClose(int code, String reason, boolean remote);
    public abstract void onError(Exception ex);
    public void send(String text) {}
    public boolean connectBlocking() throws InterruptedException { return true; }
    public boolean isOpen() { return false; }
    public void close() {}
}