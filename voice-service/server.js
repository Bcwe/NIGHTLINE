const http = require("node:http");
const { URL } = require("node:url");

const PORT = Number(process.env.PORT || 3000);
const API_KEY = process.env.ELEVENLABS_API_KEY || "";
const VOICE_ID = process.env.ELEVENLABS_VOICE_ID || "TGYKmwHXOb9GvkZOKPC9";
const WINDOW_MS = 60_000;
const MAX_REQUESTS = 12;
const requests = new Map();

function send(res, status, body, type = "application/json") {
  res.writeHead(status, { "content-type": type, "cache-control": "no-store" });
  res.end(type === "application/json" ? JSON.stringify(body) : body);
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, "http://localhost");
  if (req.method === "GET" && url.pathname === "/health") {
    return send(res, 200, {
      ok: true,
      narratorConfigured: Boolean(API_KEY),
      voiceIdConfigured: Boolean(VOICE_ID)
    });
  }

  if (req.method !== "GET" || url.pathname !== "/api/narrate") {
    return send(res, 404, { error: "Not found" });
  }
  if (!API_KEY) return send(res, 503, { error: "Narrator service is not configured" });

  const text = (url.searchParams.get("text") || "").trim();
  if (!text || text.length > 2000) {
    return send(res, 400, { error: "Text must contain 1 to 2000 characters" });
  }

  const ip = req.headers["x-forwarded-for"]?.split(",")[0]?.trim() || req.socket.remoteAddress || "unknown";
  const now = Date.now();
  const recent = (requests.get(ip) || []).filter(time => now - time < WINDOW_MS);
  if (recent.length >= MAX_REQUESTS) return send(res, 429, { error: "Narration rate limit reached" });
  recent.push(now);
  requests.set(ip, recent);

  try {
    const response = await fetch(
      `https://api.elevenlabs.io/v1/text-to-speech/${encodeURIComponent(VOICE_ID)}/stream`,
      {
        method: "POST",
        headers: {
          "xi-api-key": API_KEY,
          "accept": "audio/mpeg",
          "content-type": "application/json"
        },
        body: JSON.stringify({
          text,
          model_id: "eleven_multilingual_v2",
          voice_settings: { stability: 0.58, similarity_boost: 0.82, style: 0.18, use_speaker_boost: true }
        })
      }
    );
    if (!response.ok) {
      const detail = await response.text();
      console.error("ElevenLabs request failed:", response.status, detail.slice(0, 500));
      return send(res, 502, { error: "AI narrator could not generate audio" });
    }
    const audio = Buffer.from(await response.arrayBuffer());
    res.writeHead(200, {
      "content-type": "audio/mpeg",
      "content-length": audio.length,
      "cache-control": "private, max-age=300"
    });
    return res.end(audio);
  } catch (error) {
    console.error("Narration request failed:", error);
    return send(res, 502, { error: "AI narrator temporarily unavailable" });
  }
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`NIGHTLINE voice service listening on ${PORT}`);
});
