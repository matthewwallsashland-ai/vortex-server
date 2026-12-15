# Vortex server (online mode + shared battles, v7.52)

A tiny relay server so friends can play MMO RPG Vortex together: see
each other, chat, and fight the same monsters. Node.js + the `ws`
package. The server runs no game logic. Each room has a **host**
(normally the first player in). The host's phone runs the monsters,
and the server just routes messages between the phones. If the host
leaves, the next player becomes host and carries on with the same
monsters.

**Updating to v7.52:** upload the new `server.js` (in your GitHub repo,
replace the file and commit; Render redeploys by itself). An older
server simply drops the new `ov`/`vx` messages, so v7.52 phones still
play together but won't see each other's spell and skill animations.
(A v7.50 server also drops v7.51's `ob`/`oh`.) Everyone in a room
should use the same game version.

## Host it free on Render (no card needed)

1. Make a free **GitHub** account (github.com) if you don't have one.
2. Create a new **public** repository, e.g. `vortex-server`.
3. Upload the files in this folder to the repository **root**:
   `server.js`, `package.json`, `render.yaml`, `README.md`
   (on a phone: open the repo in Chrome > **Add file** > **Upload files**).
   Do not upload `node_modules`.
4. Sign up at **render.com** with **Sign in with GitHub**.
5. In the Render Dashboard: **New** > **Web Service** > pick the
   `vortex-server` repository (or paste its public URL).
6. Settings: Runtime **Node**, Build command `npm install`,
   Start command `npm start`, Instance type **Free**. Click **Deploy**.
   (Or choose **New > Blueprint** and Render reads `render.yaml`.)
7. When it says **Live**, open `https://<your-name>.onrender.com` in a
   browser. You should see `Vortex server OK - 0 room(s), 0 player(s)`.
8. In the game tap **ONLINE**, set the server to
   `wss://<your-name>.onrender.com`, pick a room code (everyone uses the
   same one), and tap **CONNECT**.

Free plan notes: the server sleeps after 15 minutes with nobody
connected and takes about a minute to wake. The game keeps retrying,
so the first friend in may see "OFFLINE · retry in Ns" for up to a
minute. 750 free hours a month is enough for one server running all
month.

## Run it on a computer

    npm install
    npm start          # listens on PORT, default 8080
    npm test           # in a second terminal: simulated players

## Protocol (JSON over WebSocket)

Phone to server:

| t | fields | who | goes to |
|---|---|---|---|
| `join` | `room, name, cls, lv, main, trim, x, y, f, a` | anyone | (joins the room) |
| `st` | `x, y, f, a, dd, hp` (position, facing, area, down?, HP %) | anyone | room |
| `info` | `name, cls, lv, main, trim` | anyone | room |
| `chat` | `text` | anyone | room, sender included |
| `ms` | monster state: `n` new `[id,type]`, `m` `[id,x,y,hp,{effects}]`, `g` gone ids, `k` kills `[id,x,y,killer]`, `fb` monster shots, `v` visuals, `f:1` full | host only | room |
| `hurt` | `to`, `h: [[dmg,kind,monsterId]]`, `held/slow/blind/glow`, `px/py` | host only | that player |
| `hit` | `h: [[monsterId,dmg,crit,area,fromX,fromY,knock*10]]` | guests | host (with `from`) |
| `fx` | `e: [[monsterId,{st,rt,fe,sl,...}]]` | guests | host (with `from`) |
| `sync` | (asks for a full `ms`) | guests | host |
| `cast` | `ab` (ability name), `sp`, `lv`, `x, y, f`, `ti/tx/ty` target | anyone | room (with `id`) |
| `sw` | `w` (weapon name), `f` | anyone | room (with `id`) |
| `ob` | (v7.51) the sender's summons/gun/wall/zones: `s` `[id,kind,x,y,hp,maxHp,face*100,lv,ac,life,maxLife,swing(,type)]`, `g` gun, `w` wall, `sa` `bh` `wp` `dc` `ha` `bz` `pc` `v7` `bp` `bt` `ca` `np` `pm` `sk` zones; just `{t:"ob"}` = none left | anyone | room (with `id`) |
| `oh` | (v7.51) `to`, `h: [[kind ("s" summon, "g" gun, "w" wall), id, dmg, x, y]]` - a monster hit that player's thing | host only | that player |
| `ov` | (v7.52) the sender's look: `h` hero look values by index, `l0`..`l20` its moving things (shots, beams, marks...), `hk` hook, `qk` quake, `md` poison/rot/plague marks `[monsterId,p,s,pl]`, `lv` skill/spell levels; just `{t:"ov"}` = nothing to show | anyone | room (with `id`) |
| `vx` | (v7.52) `e`: visual events just drawn - `[0..5, ...]` burst, ring, big burst, spark, effect, floating number | anyone | room (with `id`) |
| `ping` | | anyone | answered with `pong` |

Server to phone: `welcome` (`id`, `room`, `host`, `players`), `joined`,
`left` (`quit`, `timeout`, `rejoin`), `host` (`id` of the new host),
plus the messages above.

Limits: room codes 16 chars (upper-cased), names 12, chat 120 chars;
chat 5 lines in a burst then 1 every 2 s; per player per second:
30 `st`, 20 `ms`, 100 `hurt`, 40 `hit`, 20 `fx`, 2 `sync`, 10 `cast`,
10 `sw`, 12 `ob`, 40 `oh`, 12 `ov`, 12 `vx`, 200 messages in all; 16 players per room; a player silent
for 15 s is dropped (a host too - the next player takes over);
messages over 16 KB are refused.

## v8.00 - online lobby (protocol still 4)

Every phone that sends a lobby hello is in one global lobby, in or out of a game room. Everything is in memory (no database), and all of it is additive: an older phone never sends these messages, so it never gets one and works exactly as before.

**Updating to v8.00:** replace `server.js` in your GitHub repo and commit to `main`; Render redeploys by itself (about a minute). Old and new phones both keep working. A new phone talking to an older server shows "Lobby unavailable - update the server" and falls back to the room-code screen.

| Type | Fields | From | To |
|---|---|---|---|
| `lobby` | `name`, `cls`, `lv` (hello: join the lobby) | phone | answered with the full lobby below |
| `lobby` | `v` 4, `lobby` 1, `id`, `online`, `history` (last 50 chat lines), `players`, `rooms` | server | that phone |
| `lchat` | `text` | lobby member | everyone in the lobby: `{id,name,text,ts,rm}` (`rm` = the sender's room code or empty) |
| `lstate` | `online`, `players` `[{id,name,cls,lv,room}]` (up to 100), `rooms` `[{code,n,max,host}]` (up to 30) | server | the lobby, at most every 2 s and only if something changed |
| `lsys` | `text` ("Slow down", "You just said that") | server | that phone |
| `leave` | | phone | leaves the game room, stays in the lobby; answered with `rleft` and a fresh `lstate` |
| `ping` | | phone | `pong`, now also outside a room |

Lobby chat is cleaned (control and invisible characters removed, whitespace collapsed, trimmed), cut to 120 characters, a small word list is masked, the same line twice within 10 s is refused, and a phone gets a burst of 5 lines then 1 every 2 s. Players who joined a room with an older phone are listed too (with their room), but cannot read or write lobby chat.

Test: `node test-lobby.js` starts its own server and checks all of this.
