// Quick test of the v8.00 lobby on a server it starts itself. Usage: node test-lobby.js
// Covers: lobby join, chat, history (cap 50), player + room lists, sanitising, rate limit,
// leave / join of rooms, and an old (protocol 4, no lobby) client that must keep working.
const { spawn } = require("child_process");
const path = require("path");
const WebSocket = require("ws");
const PORT = 18000 + Math.floor(Math.random() * 1000);
const URL = "ws://localhost:" + PORT;
let fails = 0;
const ok = (cond, what) => { console.log((cond ? "PASS " : "FAIL ") + what); if (!cond) fails++; };
const wait = (ms) => new Promise((r) => setTimeout(r, ms));

function client(opts = {}) {
  return new Promise((resolve) => {
    const ws = new WebSocket(URL);
    const c = { ws, inbox: [], send: (o) => ws.send(JSON.stringify(o)) };
    ws.on("message", (d) => c.inbox.push(JSON.parse(d.toString())));
    ws.on("open", () => resolve(c));
  });
}
const of = (c, t) => c.inbox.filter((m) => m.t === t);
const last = (c, t) => of(c, t).slice(-1)[0];
async function until(fn, ms = 4000) { const end = Date.now() + ms; while (Date.now() < end) { if (fn()) return true; await wait(25); } return false; }

(async () => {
  const srv = spawn(process.execPath, [path.join(__dirname, "server.js")], { env: { ...process.env, PORT: String(PORT) }, stdio: ["ignore", "pipe", "inherit"] });
  await new Promise((res) => srv.stdout.on("data", (d) => { if (String(d).includes("listening")) res(); }));
  try {
    const health = await (await fetch("http://localhost:" + PORT + "/")).text();
    ok(health.startsWith("Vortex server OK") && health.includes("in the lobby"), "health check still says Vortex server OK (and counts the lobby)");

    // --- two new clients join the lobby without any room ---
    const a = await client(); a.send({ t: "lobby", name: "Alice", cls: "MAGE", lv: 12 });
    ok(await until(() => last(a, "lobby")), "A gets the lobby message on hello");
    const la = last(a, "lobby");
    ok(la.v === 4 && la.id && la.history.length === 0 && la.players.length === 1 && la.players[0].name === "Alice" && la.players[0].room === "", "lobby: protocol 4, empty history, A listed with no room");
    const b = await client(); b.send({ t: "lobby", name: "Bob", cls: "WARRIOR", lv: 3 });
    await until(() => last(b, "lobby"));
    ok(last(b, "lobby").players.map((p) => p.name).sort().join() === "Alice,Bob", "B sees both players");
    ok(await until(() => { const s = last(a, "lstate"); return s && s.players.length === 2 && s.online === 2; }, 4500), "A is told about B (lstate within the push interval)");

    // --- chat ---
    b.send({ t: "lchat", text: "  hi   everyone \u0007 " });
    ok(await until(() => of(a, "lchat").length === 1 && of(b, "lchat").length === 1), "chat reaches everyone in the lobby, sender included");
    const line = of(a, "lchat")[0];
    ok(line.text === "hi everyone" && line.name === "Bob" && line.id === la.id.replace(/\d+$/, "") + (Number(la.id.slice(1)) + 1) && line.ts > 0, "text trimmed, whitespace collapsed, control chars removed; name and id attached");
    const long = await (async () => { a.send({ t: "lchat", text: "x".repeat(500) }); await until(() => of(b, "lchat").length === 2); return last(b, "lchat"); })();
    ok(long.text.length === 120, "long message cut to 120");
    const before = of(b, "lchat").length;
    b.send({ t: "lchat", text: "   " }); b.send({ t: "lchat" }); b.send({ t: "lchat", text: 42 });
    await wait(200);
    ok(of(b, "lchat").length === before + 1, "empty lines ignored, a number is taken as text");   // "42" goes through
    a.send({ t: "lchat", text: "what the fuck is this shit" });
    await until(() => of(b, "lchat").length === before + 2);
    ok(last(b, "lchat").text === "what the **** is this ****", "bad words masked");
    b.send({ t: "lchat", text: "Bob again" }); b.send({ t: "lchat", text: "Bob again" });
    await wait(150);
    ok(of(b, "lsys").some((m) => /just said that/.test(m.text)), "the same line twice is refused");

    // --- chat needs the hello; late joiner gets history ---
    const lurker = await client(); lurker.send({ t: "lchat", text: "sneaky" }); await wait(150);
    ok(of(a, "lchat").every((m) => m.text !== "sneaky"), "chat before hello is ignored");
    lurker.send({ t: "lobby", name: "Lena", cls: "CLERIC", lv: 5 });
    await until(() => last(lurker, "lobby"));
    ok(last(lurker, "lobby").history.length === of(a, "lchat").length && last(lurker, "lobby").history[0].text === "hi everyone", "newcomer gets the recent history, oldest first");

    // --- rate limit ---
    const spam = await client(); spam.send({ t: "lobby", name: "Spam" });
    await until(() => last(spam, "lobby"));
    for (let i = 0; i < 12; i++) spam.send({ t: "lchat", text: "spam " + i });
    await wait(400);
    const got = of(a, "lchat").filter((m) => m.name === "Spam").length;
    ok(got === 5 && of(spam, "lsys").some((m) => /Slow down/.test(m.text)), "burst of 12 -> 5 delivered, then 'Slow down' (got " + got + ")");

    // --- history is capped at 50 ---
    const bots = [];
    for (let i = 0; i < 12; i++) { const c = await client(); c.send({ t: "lobby", name: "Bot" + i }); bots.push(c); }
    await wait(200);
    for (let k = 0; k < 5; k++) for (const c of bots) c.send({ t: "lchat", text: "bot line " + k + " " + Math.random() });
    await wait(600);
    const late = await client(); late.send({ t: "lobby", name: "Late" });
    await until(() => last(late, "lobby"));
    ok(last(late, "lobby").history.length === 50, "history capped at 50 (got " + last(late, "lobby").history.length + ")");
    ok(last(late, "lobby").history.every((m) => m.text !== "hi everyone"), "the oldest lines were dropped");
    for (const c of bots) c.ws.close();
    late.ws.close(); spam.ws.close();

    // --- ping outside a room ---
    a.send({ t: "ping" });
    ok(await until(() => of(a, "pong").length === 1), "ping answered with pong outside a room");

    // --- rooms and the player list ---
    b.send({ t: "join", room: "fun", name: "Bob", cls: "WARRIOR", lv: 3, a: "town" });
    ok(await until(() => last(b, "welcome")), "B joins room FUN through the same socket (welcome as before)");
    ok(last(b, "welcome").room === "FUN" && last(b, "welcome").v === 4, "welcome unchanged: room upper-cased, v 4");
    ok(await until(() => { const s = last(a, "lstate"); return s && s.rooms.some((r) => r.code === "FUN" && r.n === 1 && r.host === "Bob") && s.players.find((p) => p.name === "Bob").room === "FUN"; }, 4500), "A sees room FUN (1 player, host Bob) and Bob's room in the list");
    b.send({ t: "lchat", text: "from inside the room" });
    ok(await until(() => of(a, "lchat").some((m) => m.text === "from inside the room" && m.rm === "FUN")), "lobby chat still works from inside a room (tagged with the room)");
    b.send({ t: "chat", text: "room only" }); await wait(150);
    ok(of(a, "chat").length === 0 && of(b, "chat").length === 1, "room chat stays in the room");

    // --- an old client: join only, never says lobby ---
    const old = await client();
    old.send({ t: "join", room: "fun", name: "OldTimer", cls: "ROGUE", lv: 9, x: 1, y: 2, f: 0, a: "arena" });
    ok(await until(() => last(old, "welcome")), "old client joins a room without the lobby");
    ok(last(old, "welcome").players.length === 1 && last(old, "welcome").players[0].name === "Bob", "old client sees the room's players");
    old.send({ t: "st", x: 5, y: 6, f: 1, a: "arena", dd: 0, hp: 90 });
    old.send({ t: "chat", text: "hello room" });
    ok(await until(() => of(b, "chat").some((m) => m.text === "hello room")) && of(b, "st").length === 1, "old client: positions and room chat still relayed");
    ok(of(old, "lchat").length === 0 && of(old, "lobby").length === 0 && of(old, "lstate").length === 0, "old client never receives a lobby message");
    old.send({ t: "lchat", text: "i should be ignored" }); old.send({ t: "totally-new-type" });
    await wait(150);
    ok(!of(a, "lchat").some((m) => m.text === "i should be ignored"), "old client cannot chat in the lobby (never said hello)");
    ok(await until(() => { const s = last(a, "lstate"); return s && s.players.some((p) => p.name === "OldTimer" && p.room === "FUN") && s.rooms.find((r) => r.code === "FUN").n === 2; }, 4500), "old client appears in the player list and the room count");
    // a new client that says hello to a server and ignores unknown replies is fine; old client's unknown types are ignored too
    old.send({ t: "ping" }); ok(await until(() => of(old, "pong").length === 1), "old client ping still works in a room");

    // --- leave the room, keep the lobby ---
    b.send({ t: "leave" });
    ok(await until(() => of(b, "rleft").length === 1 && last(b, "lstate")), "leave: B gets rleft and fresh lists");
    ok(of(old, "left").some((m) => m.name === "Bob"), "the room is told B left");
    b.send({ t: "lchat", text: "back in the lobby" });
    ok(await until(() => of(a, "lchat").some((m) => m.text === "back in the lobby" && m.rm === "")), "B still chats in the lobby after leaving the room");
    old.ws.close(); await wait(2600);
    ok((() => { const s = last(a, "lstate"); return s && !s.rooms.some((r) => r.code === "FUN") && !s.players.some((p) => p.name === "OldTimer"); })(), "room and player disappear when the last one leaves (lstate)");

    // --- bad input must not crash it ---
    const junk = await client(); junk.ws.send("not json"); junk.ws.send("{}"); junk.ws.send(JSON.stringify({ t: "lobby", name: { x: 1 }, lv: "abc" }));
    junk.send({ t: "lchat", text: { a: 1 } });
    await wait(200);
    ok(of(junk, "lobby").length === 1 && (await fetch("http://localhost:" + PORT + "/")).status === 200, "junk input handled, server still up");
    for (const c of [a, b, lurker, junk]) c.ws.close();
  } finally {
    srv.kill();
  }
  console.log(fails ? fails + " FAILED" : "ALL PASSED");
  process.exit(fails ? 1 : 0);
})();
