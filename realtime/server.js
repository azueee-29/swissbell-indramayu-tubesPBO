const http = require("http");
const WebSocket = require("ws");

const PORT = 3000;

const server = http.createServer((req, res) => {
  if (req.method === "POST" && req.url === "/notify") {
    let body = "";
    req.on("data", (chunk) => { body += chunk.toString(); });
    req.on("end", () => {
      const payload = body || JSON.stringify({ event: "kamar_updated" });
      let count = 0;
      wss.clients.forEach((client) => {
        if (client.readyState === WebSocket.OPEN) {
          client.send(payload);
          count++;
        }
      });
      res.writeHead(200, { "Content-Type": "application/json" });
      res.end(JSON.stringify({ ok: true, broadcasted_to: count }));
    });
    return;
  }
  res.writeHead(404, { "Content-Type": "application/json" });
  res.end(JSON.stringify({ ok: false, message: "Endpoint not found" }));
});

const wss = new WebSocket.Server({ server });

wss.on("connection", (ws) => {
  console.log("Client terhubung ke WebSocket.");
  ws.send(JSON.stringify({ event: "connected", message: "WebSocket connected" }));
});

server.listen(PORT, () => {
  console.log(`Pure WebSocket server running on ws://localhost:${PORT}`);
  console.log(`HTTP notify endpoint: http://localhost:${PORT}/notify`);
});