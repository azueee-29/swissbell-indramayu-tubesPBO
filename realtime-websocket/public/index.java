import service.KamarService;

public class Index {
    public static void main(String[] args) {
        int port = 3000;
        KamarService wsServer = new KamarService(port);
        wsServer.start();
        System.out.println("Menjalankan WebSocket Server pada port " + port + "...");
    }
}