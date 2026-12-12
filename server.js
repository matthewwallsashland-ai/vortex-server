// MMO RPG Vortex - online relay server (v7.52).
//
// Friends join a room with a room code. Each phone sends its
// hero's position about 10 times a second; the server passes it
// on to everyone else in the same room, relays chat, and tells
// the room when someone joins or leaves.
//
// v7.50 shared battles (host-authoritative):
// - Each room has a HOST, normally the first player in. If the
//   host leaves or times out, the next player becomes host.
// - Only the host's phone runs the monsters. It sends monster
//   state ("ms") to everyone else, and "hurt" to a player a
//   monster hit.
// - Other phones send their hits on monsters ("hit"), the
//   effects they put on them ("fx") and catch-up requests
//   ("sync") to the host only.
// - Spell/skill casts ("cast") and weapon swings ("sw") go to
//   everyone else, so all phones can show them.
//
// v7.51 shared summons, sentry guns, walls and zones:
// - Each phone owns its own summons, sentry gun, Force Wall
//   and ground zones and sends their state ("ob", a few times
//   a second) to everyone else, so all phones can draw them.
// - The host's monsters fight those objects; when one is hit
//   the host tells its owner ("oh", host only, to one player).
//
// v7.52 everything visible:
// - "vx": a phone's visual events (bursts, rings, sparks, each
//   spell's and skill's own effect, floating text), about 10 a
//   second while something happens - everyone else replays them.
// - "ov": the phone's hero look (weapon, shield, swing, buffs) and
//   its short-lived visuals (shots in flight, trails, the hook...),
//   up to 10 a second while they change - everyone else draws them.
// The server never runs game logic; it only routes messages.

const http = require("http");
const { WebSocketServer } = require("ws");

const PORT = process.env.PORT || 8080;
const PROTOCOL = 4;
const MAX_ROOM_PLAYERS = 16;
const MAX_NAME = 12;
const MAX_ROOM_CODE = 16;
const MAX_CHAT = 120;
const CHAT_BURST = 5;          // up to 5 chat lines at once...
const CHAT_REFILL_MS = 2000;   // ...then 1 more every 2 seconds
const IDLE_DROP_MS = 15000;    // drop a player silent for 15 s
const MAX_MESSAGE_BYTES = 16384;
// Messages per second, per player, per type. Extra ones are ignored.
const RATE = { st: 30, ms: 20, hurt: 100, hit: 40, fx: 20, sync: 2, cast: 10, sw: 10, ob: 12, oh: 40, ov: 12, vx: 12, info: 5, ping: 5, all: 200 };

// rooms: code -> { players: Map(id -> player), host: id | null }
const rooms = new Map();
let nextId = 1;

const server = http.createServer((req, res) => {
  // Health check: Render (and you) can open the URL in a browser.
  let players = 0;
  for (const r of rooms.values()) players += r.players.size;
  res.writeHead(200, { "Content-Type": "text/plain" });
  res.end(`Vortex server OK - ${rooms.size} room(s), ${players} player(s)\n`);
});

const wss = new WebSocketServer({ server, maxPayload: MAX_MESSAGE_BYTES });

function clean(s, max) {
  return String(s ?? "").replace(/[\u0000-\u001f\u007f]/g, "").trim().slice(0, max);
}
function num(v, def = 0) {
  const n = Number(v);
  return Number.isFinite(n) ? n : def;
}
function send(ws, msg) {
  if (ws.readyState === ws.OPEN) ws.send(typeof msg === "string" ? msg : JSON.stringify(msg));
}
function broadcast(room, msg, exceptId) {
  const text = typeof msg === "string" ? msg : JSON.stringify(msg);
  for (const p of room.players.values()) {
    if (p.id !== exceptId && p.ws.readyState === p.ws.OPEN) p.ws.send(text);
  }
}
// The public view of a player, as other phones see it.
function info(p) {
  return { id: p.id, name: p.name, cls: p.cls, lv: p.lv, main: p.main, trim: p.trim,
           x: p.x, y: p.y, f: p.f, a: p.a, dd: p.dd, hp: p.hp };
}
// Rate limit: at most `RATE[type]` per second (and RATE.all overall).
function allow(p, type) {
  const now = Date.now();
  for (const k of [type, "all"]) {
    const lim = RATE[k];
    if (!lim) continue;
    let r = p.rates[k];
    if (!r || now - r.t >= 1000) r = p.rates[k] = { t: now, n: 0 };
    if (++r.n > lim) return false;
  }
  return true;
}
// A new host: someone in the arena if possible, else whoever is first.
function pickHost(room) {
  let first = null;
  for (const p of room.players.values()) {
    if (!first) first = p;
    if (p.a === "arena") return p.id;
  }
  return first ? first.id : null;
}

function leave(p, reason) {
  if (!p.room) return;
  const code = p.room;
  const room = rooms.get(code);
  p.room = null;
  if (!room || !room.players.delete(p.id)) return;
  broadcast(room, { t: "left", id: p.id, name: p.name, why: reason });
  if (room.players.size === 0) {
    rooms.delete(code);
  } else if (room.host === p.id) {
    room.host = pickHost(room);
    broadcast(room, { t: "host", id: room.host });
    console.log(`  host of ${code} is now ${room.players.get(room.host).name}`);
  }
  console.log(`- ${p.name} left room ${code} (${reason})`);
}

wss.on("connection", (ws) => {
  const p = {
    id: "p" + nextId++, ws, room: null, name: "Hero", cls: "APPRENTICE",
    lv: 1, main: 0, trim: 0, x: 0, y: 0, f: 0, a: "", dd: 0, hp: 100,
    lastSeen: Date.now(), chatTokens: CHAT_BURST, chatT: Date.now(), rates: {},
  };

  ws.on("message", (data) => {
    p.lastSeen = Date.now();
    const raw = data.toString();
    let m;
    try { m = JSON.parse(raw); } catch { return; }
    if (!m || typeof m.t !== "string") return;

    if (m.t === "join") {
      if (p.room) leave(p, "rejoin");
      const code = clean(m.room, MAX_ROOM_CODE).toUpperCase();
      if (!code) return send(ws, { t: "err", text: "Room code is empty" });
      const room = rooms.get(code) || { players: new Map(), host: null };
      if (room.players.size >= MAX_ROOM_PLAYERS) return send(ws, { t: "err", text: "Room is full" });
      p.name = clean(m.name, MAX_NAME) || "Hero";
      p.cls = clean(m.cls, 16) || "APPRENTICE";
      p.lv = Math.max(1, Math.floor(num(m.lv, 1)));
      p.main = Math.floor(num(m.main)) | 0;
      p.trim = Math.floor(num(m.trim)) | 0;
      p.x = num(m.x); p.y = num(m.y); p.f = num(m.f); p.a = clean(m.a, 24);
      p.room = code;
      rooms.set(code, room);
      if (!room.host) room.host = p.id;
      // Tell the newcomer who is already here, then tell the room.
      send(ws, { t: "welcome", id: p.id, room: code, v: PROTOCOL, host: room.host,
                 players: [...room.players.values()].map(info) });
      room.players.set(p.id, p);
      broadcast(room, { t: "joined", p: info(p) }, p.id);
      console.log(`+ ${p.name} (${p.cls} Lv${p.lv}) joined room ${code} [${room.players.size}]` +
                  (room.host === p.id ? " as host" : ""));
      return;
    }

    if (!p.room) return;            // everything below needs a room
    const room = rooms.get(p.room);
    if (!room) return;
    if (!allow(p, m.t)) return;
    const isHost = room.host === p.id;

    switch (m.t) {
      case "st": {
        // Position: relayed to the rest of the room.
        p.x = num(m.x); p.y = num(m.y); p.f = num(m.f); p.a = clean(m.a, 24);
        p.dd = m.dd ? 1 : 0; p.hp = Math.max(0, Math.min(100, Math.round(num(m.hp, 100))));
        broadcast(room, { t: "st", id: p.id, x: p.x, y: p.y, f: p.f, a: p.a, dd: p.dd, hp: p.hp }, p.id);
        break;
      }
      case "info": {
        // Level, class or outfit changed.
        if (m.name !== undefined) p.name = clean(m.name, MAX_NAME) || p.name;
        if (m.cls !== undefined) p.cls = clean(m.cls, 16) || p.cls;
        if (m.lv !== undefined) p.lv = Math.max(1, Math.floor(num(m.lv, p.lv)));
        if (m.main !== undefined) p.main = Math.floor(num(m.main)) | 0;
        if (m.trim !== undefined) p.trim = Math.floor(num(m.trim)) | 0;
        broadcast(room, { t: "info", p: info(p) }, p.id);
        break;
      }
      case "chat": {
        const text = clean(m.text, MAX_CHAT);
        if (!text) return;
        const now = Date.now();
        p.chatTokens = Math.min(CHAT_BURST, p.chatTokens + (now - p.chatT) / CHAT_REFILL_MS);
        p.chatT = now;
        if (p.chatTokens < 1) return send(ws, { t: "sys", text: "Slow down - chat is rate limited" });
        p.chatTokens -= 1;
        // Sent to everyone, the sender included, so all see one order.
        broadcast(room, { t: "chat", id: p.id, name: p.name, text });
        break;
      }
      case "ms":
        // Monster state: only the host's counts. Passed on untouched.
        if (isHost) broadcast(room, raw, p.id);
        break;
      case "hurt": {
        // A monster hit another player: only the host sends these.
        const to = isHost && room.players.get(String(m.to));
        if (to) send(to.ws, raw);
        break;
      }
      case "hit": case "fx": case "sync": {
        // Hits, effects and catch-up requests go to the host only.
        if (isHost) break;
        const host = room.players.get(room.host);
        if (host) { m.from = p.id; send(host.ws, m); }
        break;
      }
      case "oh": {
        // v7.51: a monster hit someone's summon, gun or wall - host only, to the owner.
        const to = isHost && room.players.get(String(m.to));
        if (to) send(to.ws, raw);
        break;
      }
      case "ob":
        // v7.51: our summons, gun, wall and zones - everyone else draws them.
      case "ov": case "vx":
        // v7.52: our hero's look and our visuals - everyone else draws them.
      case "cast": case "sw":
        // A spell, skill or weapon swing: everyone else shows it.
        m.id = p.id;
        broadcast(room, m, p.id);
        break;
      case "ping":
        send(ws, { t: "pong" });
        break;
    }
  });

  ws.on("close", () => leave(p, "quit"));
  ws.on("error", () => {});
  ws.player = p;
});

// Drop players who stop sending, and ping sockets so proxies keep them open.
setInterval(() => {
  const now = Date.now();
  for (const ws of wss.clients) {
    const p = ws.player;
    if (p && now - p.lastSeen > IDLE_DROP_MS) {
      leave(p, "timeout");
      ws.terminate();
    } else if (ws.readyState === ws.OPEN) {
      ws.ping();
    }
  }
}, 5000);

server.listen(PORT, () => console.log(`Vortex server listening on port ${PORT}`));
