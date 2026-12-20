const http = require("http");
const { WebSocketServer } = require("ws");

const PORT = 8081;
const WS_PATH = "/ws/kamar";


const server = http.createServer((req, res) => {
  if (req.method === "GET" && req.url === "/health") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ status: "ok", ws: `ws://localhost:${PORT}${WS_PATH}` }));
    return;
  }

  
  if (req.method === "POST" && req.url === "/broadcast") {
    let body = "";
    req.on("data", (chunk) => (body += chunk));
    req.on("end", () => {
      try {
        const payload = JSON.parse(body || "{}");
        broadcast(payload);
        res.writeHead(200, { "Content-Type": "application/json" });
        res.end(JSON.stringify({ broadcasted: true, clients: wss.clients.size }));
      } catch (err) {
        res.writeHead(400, { "Content-Type": "application/json" });
        res.end(JSON.stringify({ error: "Invalid JSON" }));
      }
    });
    return;
  }

  res.writeHead(404);
  res.end("Not Found");
});

const wss = new WebSocketServer({ server, path: WS_PATH });

function broadcast(data, excludeSocket = null) {
  const message = typeof data === "string" ? data : JSON.stringify(data);
  for (const client of wss.clients) {
    if (client.readyState === 1 && client !== excludeSocket) {
      client.send(message);
    }
  }
}

wss.on("connection", (ws) => {
  console.log(`[WS] Client terhubung. Total: ${wss.clients.size}`);

  ws.send(
    JSON.stringify({
      event: "CONNECTED",
      message: "Terhubung ke realtime-websocket Swiss-Belhotel Indramayu",
    })
  );

  ws.on("message", (raw) => {
    const text = raw.toString();
    console.log("[WS] Pesan masuk:", text);

    try {
      const msg = JSON.parse(text);

      if (msg.event === "REQUEST_SNAPSHOT") {
        ws.send(
          JSON.stringify({
            event: "KAMAR_SNAPSHOT",
            items: [
              { id_kamar: 1, nomor_kamar: "204", status: "Tersedia" },
              { id_kamar: 2, nomor_kamar: "304", status: "Terisi" },
              { id_kamar: 3, nomor_kamar: "305", status: "Dibersihkan" },
              { id_kamar: 4, nomor_kamar: "501", status: "Maintenance" },
            ],
          })
        );
        return;
      }

      broadcast(msg, ws);
    } catch {
      broadcast({ event: "RAW_MESSAGE", data: text }, ws);
    }
  });

  ws.on("close", () => {
    console.log(`[WS] Client terputus. Sisa: ${wss.clients.size}`);
  });

  ws.on("error", (err) => {
    console.error("[WS] Error:", err.message);
  });
});

server.listen(PORT, () => {
  console.log(`Realtime WebSocket aktif di ws://localhost:${PORT}${WS_PATH}`);
  console.log(`Health check: http://localhost:${PORT}/health`);
});