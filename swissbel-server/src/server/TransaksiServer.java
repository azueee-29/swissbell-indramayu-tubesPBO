package server;

import com.sun.net.httpserver.HttpServer;
import handler.TransaksiHandler;
import java.io.IOException;
import java.net.InetSocketAddress;


public class TransaksiServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8082), 0);
        TransaksiHandler handler = new TransaksiHandler();
        server.createContext("/api/reservasi", handler::handle);
        server.createContext("/api/pembayaran", handler::handle);
        server.start();
        System.out.println("TransaksiServer berjalan di http://localhost:8082/api");
    }
}
