[... earlier output omitted: 84 lines, 3464 characters dropped from the start ...]
  for the doorway to the next room on the shortest path
  to you (breadth-first search on the room graph, redone
  every frame), instead of beelining into a wall. In your
  room it fights exactly as before — weave, strafe, flee,
  sneak, all of it. A hurt Customs Crawler only flees
  when it can see you.
- **Spawns** are the centre of a random open tile, so
  nobody spawns inside a wall. Wandering monsters drift
  inside their own room.
- **Knockback, the whip yank and shoves** never push a
  monster through a wall.
- **The 8 pillars are gone** — the rooms and passages
  are the structure now. The hound's Resonant Howl speed
  surge now applies to hounds too (it was only reaching
  the crawlers).

## v4.0 — you respawn when you die

No more tapping to try again. Two seconds after you
fall, you come back on your own at a new random spot,
at least 400 from every monster, at full HP. The arena
keeps going — your kills, coins and XP stay, and the
monsters are still where they were. The "YOU FELL"
screen now says "Respawning..." while you wait.

## v3.9 — random spawns

You no longer start dead-centre every time. You spawn
at a random spot in the arena each run — and at a new
random spot each time you fall and tap to retry — facing
the middle of the arena. Monsters already spawned at
random spots; they still do, at least 400 from you so
nothing spawns on top of you, and now neither you nor
they can spawn stuck inside a pillar. Every run starts
different.

## v3.8 — the Shard Hound joins the pack

The Shard Hound is in the arena now, straight from the
book: level 3, HP 35, AC 14, +5 crystal fangs 1d8+3,
300 XP, faster than the crawlers (220), and drawn as a
gold crystal diamond. Spawns are 2-in-4 Customs, 1-in-4
Shard, 1-in-4 Hound. It brings the pack tactics:

- **Resonant Pack-Scream** (every 6s): every ally within
  30 ft gains advantage on its next attack — and Shard
  Crawlers answer with a **Howl-Lit Ambush** dash. That
  is the move v3.1 left out for want of a hound.
- **Pack Bleed-Chase**: when a crawler draws your blood,
  a hound within 60 ft sprints for the wound at double
  speed.
- **Shard-Harmonic Howl**: when you hit a Shard Crawler
  and a hound is near, the crawler dashes.
- **Pincer Tripwire** already counts hounds as pack
  allies — a hound and a crawler on you at once can trip
  you.

Its own moves: **Prism-Snarl Scatter** (hit it in melee
— CON save DC 13 or blinded 3s; the screen darkens and
your attacks roll at disadvantage), **Light-Split Feint**
(next attack against it at disadvantage), **Resonant
Howl** (once — allies within 60 ft surge), **Shard-Chime
Dissonance** (once — Arcana DC 13 or stunned 2s),
**Crystal-Bait Limp** (it plays wounded — come close and
it springs with advantage), **Prism Break** (once, when
first bloodied — DEX save DC 13 or 9 damage and blinded;
its AC drops by 2 after). Hounds drop 4–7 gold like
Shard Crawlers.

The book gives the hound no ability literally named
Pack Tactics — its pack play is these moves.
Leash-Cutting Bite is out (no healing in the arena)
and its force resistance never comes up.

## v3.7 — monsters drop gold

Every kill now drops gold. The dead crawler leaves a
glowing coin pile where it fell — a Customs Crawler
drops 2–4 coins, a Shard Crawler 4–7 — plus any coins
that one stole from you. Walk over the pile to pick it
up. That is how you earn coins for the shop now: fight,
collect, spend.

## v3.6.1 — one-comma fix

v3.6 would not compile: v3.3's movement fields dropped
the comma after `orbitDir` in the Crawler list. Fixed;
nothing else changed.

## v3.6 — every weapon attacks differently

Each weapon kind now has its own attack — its own hit
shape, its own effect, and its own look. Damage stays
the book's; the difference is how the hit lands:

- **Blades** — the wide arc sweep, 120°.
- **Daggers** — a quick double-stab: two hits at half
  damage each, so the total stays the book's. Two
  attack rolls, so two chances to hit and to crit.
- **Axes** — a chop in a narrow 60° arc that knocks
  the target back twice as far.
- **Blunt weapons** — a smash that shoves 2.5× as far.
- **Polearms** — a thrust in a straight 25° line.
- **Whip** — a 20° line that yanks its target toward you.
- **Shield** — the wide bash, and the block, as before.
- **Bows** — a single arrow, as before.
- **Crossbows** — a heavy bolt that pierces one extra
  target.
- **Staffs and wands** — a homing orb that steers toward
  the nearest crawler.
- **Slings** — a spread of two small stones at slight
  angles, half damage each.
- **Blowgun** — a dart half again as fast.
- **Chakram** — a boomerang: it flies out, then comes
  back to you, and can hit on the way home too.

The shop shows the style on every weapon row, so you
can pick by feel, not just damage.

## v3.5 — LOAD CHARACTER button on the start menu

When the game starts, the menu now shows a LOAD
CHARACTER button under BEGIN whenever a saved character
exists (a weapon is equipped). Tap it and you jump
straight into the arena with your saved name, gear,
coins, level, XP and stats — no name screen, no shop.
BEGIN still goes through the name and shop, for a fresh
start or a gear change. The button only appears once you
have a character saved; on a first install it is just
BEGIN.

## v3.4 — the character auto-saves

The character saves itself now, so nothing is lost if
the app closes or the phone dies mid-run:

- Every kill's XP is written at once. Before, XP only
  saved when you levelled up — kill four crawlers and
  close the app, and that XP was gone.
- The whole character (name, gear, coins, level, XP,
  stats) saves every 5 seconds mid-run.
- It saves again whenever the app is backgrounded, the
  phone locks, or the game closes.

The run itself restarts at full HP — the character is
what persists. Coins already saved on every change, and
stat points and shop purchases save the moment you
make them.

## v3.3 — crawlers move different by state

No more straight-line beelines. Each crawler moves its
own way, and differently depending on what it is doing:

- **Sneaking (invisible):** a spiral stalk — it circles
  you while closing in for the strike.
- **Attacking (in bite range):** it strafes around you
  instead of standing still, flipping direction every
  second or two. The bite still fires on cooldown.
- **Running away:** a hurt Customs Crawler (below half
  HP) turns and runs at 1.3× speed for 2.5 seconds, then
  comes back. The Shard Crawler stands and fights — it
  has the Feint instead.
- **Wandering (far off):** beyond 450 units it drifts
  toward a random point pulled a third of the way toward
  you, retargeting every 3 seconds or on arrival.
- **Closing in:** a beeline with a weave, so no two
  crawlers take the same line. Every crawler is born
  with its own random weave phase, orbit direction and
  strafe direction.

## v3.2 — sneaky crawlers: invisibility + automatic Perception

The crawlers go invisible now. The Shard Crawler's
Prism-Shadow Vanish is true invisibility for 4 seconds
(the v3.1 Stealth-check version is gone), and the Customs
Crawler has a new Slip Away sneak for 2.5 seconds. While
unseen you cannot target them at all, and their bites roll
at advantage. The Shed-Shell Feint's hide works the same
way. Your Perception rolls automatically every second
while one is invisible — d20 + WIS vs DC 13 for a Shard
Crawler (the book's Vanish DC) or DC 11 for a Customs
Crawler (ruling — a clumsy sewer sorter is easier to
spot). Spot one and it is revealed with a SPOTTED!
banner. Raising WIS spots them faster — WIS finally has
a live arena job. When one vanishes, keep moving: you
outrun it, and it has to close the gap to bite.

## v3.1 — crawler moves: skills, actions, reactions

The crawlers now fight like the book's foes, with their
own moves, each announced by a banner across the arena:

**Customs Crawler**
- Sort and Steal (Skill-Check Move, Sleight of Hand DC 12,
  rolled d20+1 — ruling, the book prints no DEX modifier,
  only Saves +1): in bite range it lifts 5 of your coins.
  Success carries them off — kill it to get them back.
  Failure drops them in a glowing pile at its feet.
- Read the Refuse (Alternate Move, Perception DC 10):
  success quickens it (+50% speed 3s, next bite advantage);
  failure leaves it staring at something shiny for 2s.

**Shard Crawler**
- Prism-Leg Tripwire (reaction): step within 70 and it
  trips you — DEX save DC 12 or held 1s (can't move or
  attack, bites at advantage).
- Pincer Tripwire (Pack Play): two crawlers on you at once
  — DEX save DC 12 or held 1s.
- Lattice Snare (bonus action, recharge 5-6): a violet
  lattice across your path; first to enter saves DEX DC 12
  or is restrained 2s.
- Caltrop Molt (action, once per fight): a razor-crystal
  patch where it stands; first to enter saves DEX DC 12
  or speed halved 3s.
- Ceiling Skitter (reaction): your ranged attacks against
  it roll at disadvantage.
- The Ceiling Gives Way (Special, once per fight): it rears
  up with a 1-second warning ring — get clear, or DEX save
  DC 13 or take 2d8 (9) damage within 150.
- Shed-Shell Feint (bonus action, once per fight): at half
  HP it slips out of its shell, hides 3s, leaves a husk.
- Prism-Shadow Vanish (Skill-Check Move): your Stealth
  check DC 13 — melt into cover and its next bite misses,
  or it gains advantage on it.
- Prism Decoy (Alternate Move): your Investigation check
  DC 14 — see through it, or your next attack against it
  is at disadvantage.

Left out: Ceiling-Drop Ambush needs a ceiling to drop from,
and Howl-Lit Ambush needs a Shard Hound ally — neither
exists in the flat arena.

## v3.0 — monsters with stats

The arena crawlers are now the book's two crawlers, with
their printed stats (Foes and Monsters): Customs Crawler
(level 2 — HP 21, AC 12, +4 claws for 1d6, 200 XP) and
Shard Crawler (level 3 — HP 31, AC 15, +5 crystal legs for
1d8+2, 300 XP). Spawns are two Customs in three, one Shard
in three. Your attacks now roll d20 + attack stat + Luck
against the monster's AC (nat 20 always crits, nat 1
always misses) instead of always hitting, and bites roll
the crawler's own bonus against your AC. Hurt monsters
show their name and HP bar. Leveling is faster now —
200/300 XP a kill instead of 100 — and Shard Crawlers hit
hard at level 1, so kiting matters.

## v2.9 — class weapons removed

The seven class weapons are gone: Scattergun, Boarding
pistol, Cutlass, Lance, Cestus, Dueling cane, Thorned club.
72 book weapons remain, plus the Shield. The Parrying dagger
stays — it's an off-hand item, not a class weapon. If you'd
bought one of the removed weapons, its coins come back.

## v2.8 — character creation with a shop: buy starter weapons and armor

You start with 50 coins (the book's starting coins) and buy
your gear in the shop: WEAPONS tab (all 79 + Shield, book
prices) and ARMOR tab (all 26: 7 light, 7 medium, 5 heavy, 7
shields, book prices + AC). Tap to buy and equip; owned gear
re-equips free; the START button needs a weapon picked. Armor
now protects you: crawlers roll d20 + 2 against your AC, so
a higher AC means fewer bites land (leather AC 11 vs plate
AC 18 is a real difference). The Vortex Shield (weapon) and
the book's shields (armor) can't be worn together — picking
one up puts the other down. Your old weapon carries over as
already owned, and you start with 50 fresh coins to spend on
armor. Also fixed: half your Luck modifier, rounded up, now
uses floor division, so a negative Luck mod lowers AC
properly (v2.6 truncated it to 0).

## v2.7 — all the weapons from Veyra

79 book weapons + the Shield, in one scrolling list (drag
to scroll, tap to pick). Simple, martial, expanded, shard-
forged, plus the class-item and off-hand weapons (Parrying
dagger, Scattergun, Boarding pistol, Cutlass, Lance, Cestus,
Dueling cane, Thorned club). Damage is the book die's
average, rounded down (1d4=2, 1d6=3, 1d8=4, 1d10=5, 1d12=6,
2d6=7; brutal +1). Cooldown grows with the die; reload adds
0.25s. Heavy weapons need STR 13 (the book's rule) and stay
locked until then. Finesse uses Grace, Channel uses CHA,
both together use the higher of the two; the rest use STR.
The Double sword lands its bonus 1d4 second hit; the
Parrying dagger gives +1 AC while wielded. Old saves map
over (Sword→Longsword, Battle-Axe→Battleaxe, 2H Sword→
Greatsword, Bow→Shortbow, Staff→Focus staff). Left out on
purpose: shields-as-armor (the Vortex Shield already covers
the bash), single-use consumables, ammo, schematics,
enchantments, mounts. Rulings: the hand crossbow has no
range printed, so it got a short 420; thrown weapons that
live in the ranged sections throw, melee-section ones swing.

## v2.6 — Veyra's stats, exact rules (verified live from the book)

Every number is the book's now. Modifier: (score − 10) ÷ 2,
rounded down (10–11 +0, 12–13 +1, 14–15 +2, 16–17 +3,
18–19 +4, 20 +5). HP: d10 max + full CON score, then roll
the d10 + CON mod on each level (hero's die is a d10 — no
class, middle die). XP: next level costs level × 1,000; a
foe is worth level × 100 (crawler = 100, so level 2 is 20
kills). Level-up: 2 points, max +1 to any one stat per
level, no stat above 20. Crit: (21 − Luck mod) or higher;
dice roll twice, flat mods once. Speed: 30 ft + 5 × Grace
mod. AC: 8 + DEX mod + CON mod + half Luck mod (rounded
up). Power (STR+DEX+CON) ÷ 3; Magic (INT+WIS+CHA) ÷ 3.
Damage: weapon + stat mod — STR by default, CHA for the
staff (Channel); the bow uses STR too, the book gives bows
no DEX property. The panel shows score + modifier per stat
and the Power/Magic/AC line. Scores and max HP carry over
from v2.5 (no HP lost). Not yet live: no d20 hit rolls in
real time, so AC, Power and Magic are sheet-only for now;
Power Strike (spend Power for +damage) is a book ability,
not wired in yet.

## v2.5 — Veyra's stats

The five invented stats are gone; the panel now shows the
rulebook's eight, each doing its rulebook job: STR +1 melee
damage, DEX +1 bow damage and +5% move speed, CON +5 max
HP, INT +1 staff damage, WIS +1 HP regen per 5 seconds,
CHA +10% XP, Luck +5% crit chance, Grace attacks 5%
faster. Scores start at 10, cap 16, every point is a real
gain. v2.4 points migrate over automatically (Power->STR,
Health->CON, Speed->DEX, Swiftness->Grace, Luck->Luck).

## v2.4 — XP, levels, stat upgrades

Every crawler is 50 XP. Level 2 at 100, then 200 more,
300 more, and so on (level cap 20); each level banks 1
stat point and opens the stats panel. Five stats, 10 max
each: Power (+1 damage), Health (+5 max HP, heals 5 when
taken), Speed (+5% move), Swiftness (attack 5% faster),
Luck (+5% crit chance, crits hit double and knock farther).
The STATS button at the top opens the panel any time. All
progress saves — level, XP and stats carry between runs,
and the menu greets you back by name and level.

## v2.3 — the shield blocks, and crawlers come to test it

The shield is a real guard now: TAP ATTACK to bash, HOLD
ATTACK to raise it — bites from the front do 1 damage
instead of 4, but you walk at half speed while it's up.
Three crawlers hunt you in the arena (6 HP each, bite for
4, one bite a second); kill one and another wanders in a
few seconds later. You have 20 HP, shown top-right with
your kill count; fall and you get a YOU FELL screen, tap
to run it back. Damage: sword/bow/staff/shield 2, axe 3,
2H sword 4.

## v2.2 — name, weapon choice, attack button

Flow: menu -> name (type it, DONE) -> weapon (tap one of
six) -> arena. Weapons: Sword (quick slash), Shield
(bash), Staff (arcane bolt), Bow (arrow), Battle-Axe (wide
swing), 2H Sword (huge cut). Each has its own cooldown,
reach and swing; bow and staff fire a projectile. The gold
ATTACK button is bottom-right. Name and weapon are saved,
so next launch the name is already filled in. Nothing to
fight yet — PvM is the next step.

## v2.1 — the Vortex in the middle is gone

Removed at Matthew's word: no Vortex drawn in the centre,
no collision around it — the hero walks straight through
the middle now. Everything else is the v2.0 arena.

## v2.0 — rebuilt in 2D (the 3D build kept crashing)

The libGDX 3D build (v1.0–1.0.3) built clean but crashed on
launch every time, with nothing in the build log and no error
screen even after the app was taught to show one. So Vortex
is rebuilt on plain Android Canvas — zero dependencies, the
same route Stella and Shard Hunter already prove on this
phone. Same arena (stone floor, walls, 8 pillars, the Vortex
at the centre, now a swirling purple disc that breathes),
same hero (blue armour, sword, gold crest showing the way he
faces), top-down camera that follows him. Left thumb is the
joystick to walk. The 3D code is parked, not deleted, at
`~/workspace/vortex-game-3d/` if 3D ever gets another shot.

## v1.0.3 — edge-to-edge warning fixed, version on screen

The targetSdk 36 edge-to-edge warning is handled the way it
prescribes: `WindowCompat.setDecorFitsSystemWindows(window,
false)` in MainActivity (new AndroidX Core dependency), since
the game draws fullscreen and hides the bars itself. The HUD
now shows the version (v1.0.3) so it's visible which build is
actually running. The startup-error screen from v1.0.2 is
still in here.

## v1.0.2 — the crash shows itself (diagnostic)

v1.0 builds clean but crashes on launch with nothing in the
build log — CodeAssist's build panel doesn't show runtime
crashes. So the app now catches a startup failure and puts
the reason on screen instead of dying silently: if it fails,
screenshot the error text and send it, and the real cause
gets fixed next.

## v1.0.1 — deprecation warning cleaned up

The hero was built with libGDX's old `MeshPartBuilder.box()`,
which 1.14.2 flags as deprecated. He is now one box model per
part, the same `createBox` call the arena uses — the warning
is gone and he looks exactly the same.

## v1.0 — first arena, first hero (3D)

One arena (40×40 stone floor, four walls, 8 pillars, the
glowing Vortex at the centre), one hero (built from boxes —
blue armour, sword, gold crest so you can see which way he
faces). Third-person camera behind the hero; the Vortex slowly
breathes, its glow swelling and fading.

Controls:
- **Left thumb:** virtual joystick — push to walk.
- **Right thumb:** drag to look around.

How to build: unzip, open the `vortex-game` folder in
CodeAssist (Open project, not Clone), build and run. This is
the first build with libGDX, so it is the test — if CodeAssist
throws an error, paste it over and it gets fixed.

## What's next

- **v1.1 — PvM:** monsters in the arena to fight.
- **More maps:** new arenas, one at a time.
- **PvP:** rooms over Firebase, like Shard Hunter's co-op.

## v7.89 — Weapon choice works again for a new character (versionCode 160)

Bug: "When I start a new character berserker class it won't let me select a weapon and start the game".

Cause: since v7.86 a tap on a weapon or armor row in the shop before the arena opens a detail card, and the card takes every touch. The card was only drawn inside the arena menu, so in the shop before the arena it was invisible: the tap seemed to do nothing, and the hidden card then swallowed the next taps. This affected every class, not only Berserker.

Fix: the shop before the arena now draws the open card on top, like the arena menu does. BUY / EQUIP, CLOSE and tap-outside work as designed. Server protocol still 4, saves unchanged.

## v7.88 — Top-left title removed (versionCode 159)

The "MMO RPG VORTEX  v7.87" text in the top-left corner of the arena HUD is removed, as asked. The other HUD lines (name, gear, hint, level and XP) stay where they were. The centred title on the main menu and the launcher name are unchanged. Server protocol still 4, saves unchanged.

## v7.87 — No more walking off after a respawn (versionCode 158)

Bug: "when the players respawn they automatically move in one direction".

Cause: while you were down, the death screen swallowed every touch, including the lift of the finger that held the joystick. The joystick kept its pointer and its direction, so after the respawn the hero walked off in that direction. A new touch could not take the joystick back, because it only starts when no pointer holds it. The same could happen when the menu opened while the joystick was held.

Fix: the joystick is cleared on death, on respawn, when the menu or another screen takes over and when the app pauses. A finger that was already down before that is ignored until it is lifted, and a lift is no longer lost while you are down or in the menu. Dashes, leaps and pulls were already reset on respawn. Server protocol still 4, saves unchanged.

## v7.86 — Detail cards for weapons, armor, items, shops, spells and skills (versionCode 157)

You said there was no way to see which weapon a class should use or what weapon a skill needs. v7.85 gave runes a compact row plus a tap-to-open detail panel; v7.86 does the same for every other list.

- **Compact rows.** Backpack WEAPONS / ARMOR / ITEMS, the Armory (weapons, armor, enchant, smith), the Magic Shop, the pre-arena Shop, SPELLS, SKILLS and the Mastery rows now show the name, one short line and an arrow (›). Skill rows add a small coloured hint when your weapon is not the best one ("best: ranged weapon" amber, "needs melee weapon" red); weapon rows get a star when your class gets a bonus from them.
- **Tap a row to open its card** (scrollable, word-wrapped, same panel as the runes). Buttons do what the row used to do (EQUIP, TAKE OFF, USE, BUY, LEARN, UPGRADE, SPEND, APPLY, REMOVE, SELL, DISCARD) plus CLOSE; tapping outside closes. SELL, DISCARD and REMOVE still need a second tap. Spells and skills keep the direct LEARN/UPGRADE zone on the right of the row.
- **Weapon card:** type, damage, reach/arc, speed, which stat it attacks with, class bonuses, the skills and spells it boosts, and the ones that are weaker with it.
- **Skill / spell card:** what it does, cost, cooldown, level and cap, and a "Needs: ... You have: ..." line (green = fine, amber = works without the bonus, red = no effect), plus which of your owned weapons satisfy it.
- **Armor / item / shop cards:** full stats, STR requirement, comparison with what you wear, price.
- **Class picker** shows one line of weapon advice for the class you tap.
- Nothing about the rules changed. The game has no hard class or weapon locks; the cards only show the soft rules that already exist. Server protocol still 4, saves unchanged.

## v7.85 — Reading runes: compact rune rows and a rune detail panel

The Backpack RUNES tab used to put a rune's name and its whole description on one line each, cut off with "...", so runes with several bonuses could not be read.
- **Compact rows:** each rune in the bag shows a small rune disc (kind colour, tier-coloured rim), its name and one short line (tier, kind, number of bonuses, EQUIPPED). SELL and DISCARD stay on the row. Equipped-slot rows show a short line too.
- **Tap a rune to read it.** Tapping a bag rune, or an equipped rune in its slot, opens a large centred panel: icon, full name (wrapped), rarity, kind, slot, total bonus, sell price and salvage dust, Mythic power, class restriction, and every bonus line with its level cap. If another rune is equipped in the same slot, the panel also lists that rune for comparison.
- Text is word-wrapped and sized from the screen density. If it is longer than the panel, drag to scroll; a gold scroll bar and "scroll for more" show when there is more.
- Buttons: EQUIP / UNEQUIP, SELL (tap twice to confirm), DISCARD (tap twice), CLOSE. Tapping outside the panel closes it. Works in portrait and landscape and on small phones (buttons stack on narrow panels).
- Tapping a rune no longer equips it directly; use EQUIP in the panel. The forge and runeword book are unchanged.
- Saves and the server protocol (4) are unchanged.

## v7.84 — Five more medium monsters: Crypt Spider, Ghoul Hound, Bog Toad, Rotting Scarecrow, Tomb Beetle

Five new medium monsters (1.5-1.75x a regular monster, 1.2-1.5x the HP of a regular monster of its level, a kit of their own, bigger drops), built on the v7.83 Graveyard Rat plumbing (Med783 specs).
Each unlocks one hero level below its own level and turns up in rooms that suit it:
- **Crypt Spider** (Lv4, 54 HP, fast): skull crypt, bell tower, a little in the dragon's tomb. **Web Spit** (a slow shot that slows you 2.5 s) and **Ceiling Drop** (it climbs out of sight, a shadow and its thread show where it will land, then it drops for 7 and a slow).
- **Ghoul Hound** (Lv6, 62 HP): graveyard, dragon's tomb, vortex gate. Always a pack of 2-3. **Lunge** along a lane, and a **Howl** that gives every hound within 650 px +50% speed for 6 s.
- **Bog Toad** (Lv7, 80 HP, hops): swamp, witch's garden, soul fountain. **Tongue Lash** (4 damage and it yanks you 230 px toward it) and a **Belly-flop Slam** (it leaps to where you stood: a ring marks the 135 px blast, 10 damage and a slow).
- **Rotting Scarecrow** (Lv9, 88 HP): witch's garden, village, vortex gate. **Scythe Sweep** (140 px all round) and **Call Crows** (up to 3 at a time, 4 about).
- **Tomb Beetle** (Lv11, 100 HP, AC 17): dragon's tomb, skull crypt, vortex gate. A **shell**: hits from the front do 40%, from the side or behind full damage (it turns slowly, so circle it). **Roll**: it curls up (a lane shows its line), rolls 730 px at you, then lies **flipped** for 2.6 s (3.4 s after a crash into a wall), taking 150%.
- **Spawning:** at most max(3, 30% of the target) medium monsters alive at once, so the regular monsters still fill the rooms.
- **Online:** nothing new on the wire (protocol 4): guests build them from the monster name, see the casts and tells through the usual cast sync, and get the web slow and the tongue pull as hurt/slow and "px/py".
- Enum is append-only (after GRAVEYARD_RAT); saves and the server are unchanged.

## v7.83 — Bosses that rise at random, a shout-out and a pointer, more monsters, and the Graveyard Rat

**The eight set-piece bosses now spawn at random.** Walking into a room no longer wakes them. The host (or a solo game) runs one timer:
- the first boss comes after a random **60–150 s**, and never before **90 s** of the run;
- when the timer runs out, a boss is picked at random among those your highest hero level unlocks (Witch Lv 5, Necromancer 7, Serpent 9, Reaper 11, Lich King 13, Bat Queen 15, Bone Dragon 17, Void Horror 20), never the same boss twice in a row, and never one whose spot is within 360 px of a hero. It appears at its own set piece with a burst and ring;
- one boss at a time (any boss, including Thornmaw and the kill-roll ones): the timer waits while a boss is alive;
- after a kill the next timer is a random **90–180 s** (it was a fixed 240 s respawn);
- a boss nobody fights fades away after **6 minutes**, but only when no hero is within 900 px (it never vanishes mid-fight); no loot, then the next timer starts.
Scaling (+2 levels above the hero, +50% HP per extra guest), leashes, tells and loot are unchanged. Thornmaw and the four kill-roll bosses still come from kill rolls.

**Shout-out.** A big centred banner for about 4 s in the boss's colour ("THE BAT QUEEN HAS RISEN / AT THE BELL TOWER!"), the same line plus a tip in the chat log, and a howl and thunder. Every phone builds it from the boss showing up in its monster list, so guests get it too with no new online messages (protocol 4 and the server are unchanged). A guest who joins while a boss is up gets the pointer but not a replayed banner.

**Pointer.** An arrow on the screen edge toward every living boss that is off screen, with its name and distance (e.g. "BAT QUEEN 53 m"). It pulses for the first 5 s after the spawn and disappears when the boss is on screen. It sits inside insets that keep it clear of the top bars, the buttons and the chat in every orientation. Guests see it too.

**More normal monsters.** (Set-piece bosses and what bosses summon never count toward the cap.)
- cap: 5–8 → **9 / 11 / 13 / 14** (about 1.75x), still rising with your level; for the first 90 s of a run the old cap applies, then the full one;
- guests: +2 each (max +6) → +3 each (max +9), hard maximum 24 monsters;
- refill: one pack every 4 s → every 3 s, or every 2 s when 4 or more are missing;
- packs: a pack monster brings 1 or 2 Feral Dogs (was 1); Bone Hounds come 3 or 4 together (was 2 or 3);
- spawns go to the emptiest room first so they spread over all eight rooms, never within 400 px of you;
- phone cost: monsters well off screen are no longer drawn, and bosses are always drawn.

**New: medium monsters, starting with the Graveyard Rat.** A hulking mangy giant rat, drawn 1.65x a regular monster: matted grey-brown fur with mange and grave dirt, a scarred bald tail, glowing eyes and yellow gnawing teeth. Lv 3, 40 HP, fast. It scurries in bursts (fast, then a short sniff and pause), bites, has **Plague Bite** (a small poison over time on some bites) and **Tunnel Charge** (it digs under with a trail of dirt mounds, follows you, then commits to a spot shown by a ring and bursts up under it for area damage: step out of the ring). It turns up alone or in pairs in the graveyard and the crypt (rarely the dragon's tomb), from hero Lv 2, counts toward the normal monster population and drops medium loot (extra coins and a better gear chance). `MonsterType.GRAVEYARD_RAT` is appended; online it travels by name like the v7.79 monsters. Medium monsters share `Med783` (Medium783Rules.kt) so more can be added with a small spec each.

Tests: Spawn783Test (random spawns, announcement, pointer, population, rat). Set779Test and Set780Test now test the timer rules instead of room-entry waking.

## v7.82 — The death scream, higher and twice as fast

- The death scream now plays at twice the speed of v7.81: about 0.68 s long
  and a full octave higher (about 660 Hz rising to about 1370 Hz, then
  falling to about 600 Hz). The change is baked into res/raw/sfx_scream.ogg
  (a straight 2x resample of the v7.81 scream), not done with the playback
  rate. The class and random pitch variation is unchanged and small, so the
  final rate stays well inside 0.5..2.0. Same triggers as v7.81.

## v7.81 — A scream when a hero dies

- When a hero dies, a 1.35 s scream plays: the local hero's own death, and
  another online hero's death in the same area within 1300 px (full volume up
  to 250 px, quieter farther away). Remote deaths are spotted from the "dead"
  flag the game already shares, so the server is unchanged (protocol 4).
- The scream is synthesized (voice source with a rising-then-falling pitch and
  vibrato, vowel formants, breath noise), bundled as res/raw/sfx_scream.ogg.
  Its pitch shifts a little per class and per play.
- Monster deaths don't scream. SOUND OFF silences it like every other effect.

## v7.80 — The five remaining set-piece bosses

Every set piece now has its boss, on the v7.79 pattern: a boss wakes when a
high-enough hero walks into its room (3 s warning, never in the first 90 s of a
run, never within 360 px of a hero, never while another boss is up, 240 s
respawn), with a name banner, a boss bar, a tell before every attack, themed
loot, a tether to its room and v7.79 boss scaling.

- **Grim Reaper** (reaper statue, room 1; hero Lv 11+). The statue cracks and
  comes alive (the statue is gone while he walks, back when he dies). Scythe
  sweep (wide arc), Soul Harvest (pulls nearby heroes in, then reaps), a short
  blink behind you (marked spot, stays in the room), lantern wisps. Runs start
  (and respawns land) at least 400 px from every set-piece boss spawn.
- **Lich King** (skull throne, room 2; Lv 13+). A new crowned blue-white boss,
  apart from the old Lich. Raises 2-3 skeleton guards, ice spike lines,
  slowing frost nova; at 66% and 33% HP he walks back to his throne for a 4 s
  ice shield (75% less damage).
- **Bat Queen** (bell tower, room 4; Lv 15+). Swoops along a marked lane,
  calls Bell-Tower Bat Swarms, screech cone (slows), and the Bell Toll: the bell
  swings and a gold ring warns for 2 s, then everyone inside is stunned.
- **Bone Dragon** (dragon skeleton, room 5; Lv 17+). The skeleton (and its
  tail) is gone while it is up. Necrotic breath cone, tail sweep, wing gust
  (knock-back), bone rain on marked circles. The biggest sprite.
- **Void Horror** (vortex portal, room 8; Lv 20+, the toughest). Anchored in
  the portal, never moves. Tentacle slams on marked spots, Void Pull toward the
  portal for 3 s (slower than walking: walk away), void orbs, 2 void spawn.
  The portal spins faster and glows while it is up.

MonsterType is append-only (GRIM_REAPER, LICH_KING, BAT_QUEEN, BONE_DRAGON,
VOID_HORROR, VOID_SPAWN after IMP), so saves and the online messages (names)
still work. Server unchanged, protocol 4. Older phones skip the new types.

## v7.79 — Set-piece monsters and three set-piece bosses

**Gravedigger Ghoul** replaces the old tavern bruiser (same save slot, so old
saves load): a hunched grey-green undead with a rusty shovel and glowing eyes.
Shovel Swipe in melee, and Grave Lunge — it crouches, a green lane shows where
it will leap, then it lunges 180 px. Level 1, 15 HP.

**Four new monsters** in the normal spawn mix, appearing in the rooms that fit
them:
- **Cultist** (Lv 2, 16 HP, from hero Lv 2) — hooded caster near the
  necromancer's circle; keeps its distance and casts purple bolts (a short
  aim line first).
- **Gargoyle** (Lv 3, 44 HP, stone skin takes 80% damage, from hero Lv 4) —
  winged stone brute by the bell tower and the skull throne; Dive-Slam lands
  on a marked circle.
- **Will-o'-Wisp** (Lv 1, 8 HP) — fast floating blue flame at the fountain and
  the reaper's graveyard; blinks aside when hit or when you get close.
- **Bone Hound** (Lv 2, 15 HP, from hero Lv 3) — fast skeletal dogs in packs of
  2-3 around the dragon skeleton.

**Three set-piece bosses.** They never come from kill rolls: each stirs (a
3-second warning) when a hero of high enough level walks into its room, at
least 90 s into the run, never within 360 px of a hero, and only when no other
boss is up; 240 s respawn after a kill. Boss tiers set their level (hero
Lv 5 → boss Lv 7). Each has a name banner, its bar and arrow, its own loot
(themed scroll, two gear drops, coins) and telegraphs for every move.
- **The Great Witch** (witch's hut, from hero Lv 5): Poison and Frost Flasks
  (green pools hurt, blue pools slow), Hex (slow + drains 30% Magic), summons
  2-3 Imps, Broom Dash down a marked lane. Stays in her yard (340 px leash);
  her spawn is south-east of the hut, apart from Thornmaw's garden.
- **The Necromancer** (necromancer's circle, from hero Lv 7): Raise Dead on the
  circle's edge, purple Bolt Volley, Soul Drain beam (heals him). Inside the
  circle the runes blaze, he takes half damage and casts/recovers faster
  ("He draws power from the circle!"). Pull him more than 440 px away and he
  flees back to the circle to mend 12%.
- **The Giant Spectral Serpent** (cursed fountain, from hero Lv 9): rises out of
  the fountain at one of 8 spots around it; Water Jet (a long lane), Coil
  Sweep (the ring around the fountain), Lunge Bite (marked circle),
  Submerge-and-Resurface (ripples show where it comes up).

Online: v7.79 hosts send the new monsters, casts (with their aim), witch pools
("wp") and the hex Magic drain ("mag"); the server is unchanged (protocol 4).
Older v7.78 phones skip the new monster types and keys.

## v7.78 — Eight room set pieces, small clutter halved

- **Room 1, reaper's graveyard**: the big dead tree is now a towering stone Grim Reaper statue on a mossy plinth (hooded, scythe,
  a glowing green lantern with a flicker and a soft green glow on the ground). Tombstones, graves and the start spot unchanged.
- **Room 2, skull throne crypt**: the mausoleum is now the Skull Throne of a fallen king: stacked skulls and ribs, a rusted crown
  on the seat, six melting candles with flames, a tattered banner, glowing eyes.
- **Room 3, necromancer's circle**: the moonlit pond is a flat, walkable ritual circle: pulsing purple rune rings, a pentagram, 12
  glyphs, six black candles, drifting purple sparks and a faint ground glow, with a small stone altar (skull and open tome) on the
  north edge (blocks 1 tile).
- **Room 4, haunted bell tower**: the ruined chapel is a tall crumbling stone tower with a broken top, an open belfry with a cracked
  bronze bell and rope, moss, ivy, fallen stones and bats circling the top (blocks 2x2).
- **Room 5, dragon skeleton**: the weeping angel is a huge horned dragon skull and an arching ribcage half buried in the ground, with
  a tail of vertebrae curling away. Only the skull and first ribs block (2x2); the tail is flat and walkable.
- **Room 6, cursed soul fountain**: the well is a tiered stone fountain with glowing spectral blue water, falling streams, rising and
  fading wisps and a blue ground glow (blocks 2x2).
- **Room 7, witch's hut**: the garden is a crooked wooden hut with a pointed patched roof, lit window, chimney smoke, hanging herbs,
  shelves of glowing potion bottles and a bubbling green cauldron with steam outside. The hut blocks 2x2; Thornmaw still blooms on
  the first free garden tile.
- **Room 8, vortex portal**: the iron gate is a ring of six rune-carved standing stones around a swirling purple and blue vortex
  with glowing runes. Decorative only (no teleport); the centre is walkable and only the two big side stones block.
- Everything is drawn in the same pseudo-3D style, baked once, with cheap live animation from the frame time, and sorted by depth
  with the hero and monsters (you can walk behind the tall parts). All old art, solid tiles and the pond/chapel/angel/well/crypt
  collision are removed. No prop moved: the old features stay reserved while props, graves and walls are placed, so v7.77's layout
  is reproduced exactly; props that touch a set piece would be dropped (none did). Theme names are renamed (reaper's graveyard,
  skull throne crypt, necromancer's circle, haunted bell tower, dragon skeleton, cursed soul fountain, witch's hut, vortex portal).
- **Less clutter**: every other small prop is dropped (grass/bush tufts, thorns, rocks, bones, skulls, rib piles, cracks, scorch marks,
  wisps), 276 to 140; no prop moved. The per-tile ground detail is halved too: grass tufts 789 to 393, dirt 317 to 150, flowers
  289 to 138, mushrooms 178 to 86, pebbles 162 to 83, fireflies 422 to 212, bones 108 to 54 (the kept ones are in the same places).
- Walls, graves, large props, server and protocol 4 are unchanged. Players on v7.77 still have the old solid chapel/pond/etc. tiles, so
  those players can disagree about walking through those spots.

## v7.77 — Continuous vertical cobblestone walls, corners opened, gateway

- **Vertical walls look like walls**: each cobblestone segment is drawn as one connected piece, using its
  neighbouring wall tiles. A vertical run is one continuous top surface along its length, with cobbles and moss and no
  seams between tiles; the darker front face is drawn only on its bottom tile. Shaded east and west side edges make it
  read as a raised wall, and the top end has a clean cap. Horizontal runs keep their look, with a continuous front face
  and capped ends. At L-corners the tops join, and a front face appears only where the tile below is open. Crumbled
  ends and rubble only show at the open ends of a run. Each wall tile is baked into a bitmap once.
- **Depth**: wall tiles are drawn sorted with the monsters and the hero by the bottom edge of the tile, so someone
  behind a wall is hidden by it and someone in front of its base is drawn in front.
- **Top-right corner opened**: the L-shaped segment at (64,15) (64,16) (64,17) (65,17) (66,17) is removed.
- **Bottom-left opened**: the bottom tile (52,25) of the long vertical segment at x=52 is removed.
- **Border gap**: segments keep at least 3 open tiles from the border. Segment (4,6) (5,6) (4,7) is removed, and the
  bottom tiles (22,43) (23,43) and (38,43) (39,43) of two segments near the bottom border are removed.
- **Gateway**: a ruined cobblestone gateway at row 14, columns 61-66: two wall pieces (61-62 and 65-66) with a
  walkable 2-tile opening (63-64) under a stone arch with a broken crown and ivy, taller end pillars, a banner on the
  west pillar and a torch on the east one. Four props that collided with it are dropped: (60,14), (65,14), (63,15) and
  the boulder at (66,15).
- Everything else is exactly as in v7.76. Server and protocol 4 unchanged.

## v7.76 — Props spaced out, cobblestone walls, monsters chase straight

- **Props spread out**: scenery is placed on a jittered grid (64 px cells, some cells get a second nearby prop for a
  natural cluster). Each prop has a footprint taken from its drawn size (tall trees include the canopy), and every
  pair of footprints keeps at least 10 px between them (6 px gap + 4 px margin). Ground marks (mist, cracks, scorch)
  keep the same distance too. Props never overlap graves, room features or plot boxes, and now stand on the former
  wall tiles as well. About 513-548 props, 23 of them blockers. Still zero crystals.
- **Cobblestone wall segments**: 36 short ruined walls (130 tiles), seeded so every phone gets the same ones. Runs of
  2-6 tiles, straight or L-shaped, some with crumbled ends, rubble and a little moss, drawn with the same pseudo-3D
  stone look (light top, darker front). They are placed before the scenery: several in each former room area and some
  on the old wall lines. They stay off features, graves, passages, doorway roads, the border and spawn points, keep
  3 tiles from other segments and 2 tiles from other walls, and never seal or enclose anything. Every open tile stays
  reachable and no tile is squeezed to one exit. They are solid for walking and block line of sight, like the border.
- **Monsters chase straight**: the old room-by-room doorway pathing is removed. A monster heads straight for its
  target. If a wall, boulder or cobblestone blocks it, it slides along the wall (x and y tried separately); if it is
  still blocked it sidesteps to one side; if it has made no progress for about 1 s, a small search (within 20 tiles)
  finds a route to a nearby tile that can see the target, and it follows that route. No room or doorway graph is used.
  Aggro, leash, packs and bosses behave as before. The host runs the monsters online; no protocol change (protocol 4).

## v7.75 — No crystals on the map

- Every glowing vortex crystal (all 4 colours) is gone from the scenery in every room and passage. There were 25:
  17 in the weeping angel room, 3 in the ruined chapel, 2 at the iron gate, and 1 each in the crypt, pond and garden.
- Their spots are left bare; nothing is put in their place. Every other prop is exactly where v7.74 put it, and the
  blockers are unchanged. The crystal kind number is kept (append-only) but never placed.
- Rune stones are a different prop and stay.
- **Open map**: the interior walls between rooms and passages (600 tiles) are now grass you can walk on. Only the
  outer border (2 tiles) stays solid, and the room features (crypt, pond, chapel, angel, well, garden, gate,
  graveyard plot, graves) are unchanged. Graves and scenery are still placed on the old walled map, so they stay
  where they were, and the opened tiles stay bare.
- Monsters still steer room by room through the old doorways when you are in another room; that still works, it is
  just not the shortest way. A monster standing on a former wall tile walks straight at you.
- Tests: zero crystals anywhere (also with 40 other seeds), determinism, density per room in range (the angel room
  minimum is lowered to 0.22 because it lost 17 of its 80 props), and every non-crystal prop matches the v7.74 layout.

## v7.74 — Scenery: the map is filled in

The eight rooms used to be wide, empty grass. Now each one has its own themed scenery, drawn in the same dark
fantasy style as the rest (and tinted by the same moonlight).

- **23 kinds of props**: dead trees (4 shapes, some with a crow perched on them), great hollow dead trees, stumps,
  fallen logs, dead bushes, thorn brambles, rocks, boulders, bones, skull piles, giant ribcages, gravestones
  (round, cross, broken, obelisk), broken pillars, ruined walls, glowing vortex crystals (4 colours, soft pulse),
  rune stones (glowing runes), drifting ground mist, wisps, cracked ground (one with a faint vortex glow), scorch
  marks with embers, burnt-out campfires, a broken cart and tattered banners that sway.
- **Each room has its own mix**: graveyard (dead trees, gravestones, bones, ribcages, mist), crypt (pillars, ruins,
  graves, skulls, a few rune stones), moonlit pond (dead trees, logs, stumps, mist, wisps), ruined chapel (ruins,
  banners, graves, rune stones), weeping angel (vortex crystals, rune stones, wisps), old well (a ruined camp:
  cart, campfire, banners, logs), wildflower garden (thorns, dead brush, wisps), iron gate (scorched ground, burnt
  camps, banners, skulls, ribcages). The passages only get a few flat marks.
- **Same on every phone**: placement comes from a fixed seed and the fixed map. There is nothing to sync, saves are
  unchanged, and older and newer versions can play online together (the server and protocol 4 are untouched).
- **Kept clear**: the crypt, pond, chapel, angel, well, garden, gate and the graveyard plot, every grave and its
  neighbours, the passages (and one tile around them), and a "road" from each room's centre to each doorway.
- **Walking**: almost everything is decoration you walk over. Only three kinds block you and monsters: a great dead
  tree, a boulder and a broken pillar, 3 per room at most 5. They are placed on a tile with a free 5x5 around it, at
  least 3 tiles apart, away from doors, roads, graves and the hero start, so they can never wall anything in.
  Monsters and heroes never spawn inside one.
- **Depth**: tall props are sorted with monsters by their feet, and again with you, so you walk behind a tree and in
  front of one correctly. Flat marks lie under everything.
- **Speed**: only props on screen are drawn, static ones are drawn once into a small bitmap and then blitted, and
  only mist, wisps, crystals, rune stones, scorch, campfires and banners animate.
- **SCENERY FULL / LITE** button in the menu (left of CLOSE; saved): LITE keeps about half the props (all blockers
  stay) and drops mist and wisps.
- Rules and tests: SceneryRules.kt, SceneryArt.kt, Scenery774Test (determinism, protected zones, density,
  blockers never sealing a spawn or a path, art inside its box).

## v7.73 — Update check on start

- When the game starts it asks GitHub, in the background, for the latest release of
  matthewwallsashland-ai/vortex-server (https://api.github.com/repos/matthewwallsashland-ai/vortex-server/releases/latest,
  8 second timeout). If the phone is offline, the request times out, or GitHub rate-limits it, nothing is shown.
- Versions are compared as numbers ("v" ignored, 7.100 is newer than 7.99). If the latest release is newer
  than the installed version, a dialog says "Update available: v7.XX (you have v7.YY)" with:
  - **UPDATE**: opens the release's APK download in the browser (or the release page if it has no APK).
    If no browser can open it, a message shows the address instead.
  - **LATER**: closes the dialog; it asks again next start.
  - **SKIP THIS VERSION**: remembers that release tag, so it isn't offered again. A newer release still is.
- Rules and tests are in UpdateRules.kt / UpdateRules773Test.

## v7.72 — Built-in online server

- The online server is built in: **wss://vortex-server-wxh2.onrender.com**. Tap ONLINE, pick a
  room code (and the name others see) and tap CONNECT. No server address to type.
- On load, a saved server address that is empty, the old placeholder
  (wss://your-server.onrender.com), or a localhost/LAN address is replaced by the built-in one.
  Any other address a player typed is kept.
- "Change server (advanced)" in the online box still lets you use your own server, with a
  "USE BUILT-IN SERVER" button to go back.
- The free server may take about a minute to wake up on the first connect. The dialog and the
  chat say so, the status shows "WAKING SERVER..." for the first 90 seconds, and a connection
  attempt may wait up to 75 seconds (was 15) before it counts as failed.
- Server and protocol unchanged (protocol 4).

## v7.71 — Rune power: runes give less at high hero levels

- **Rune power** is 100% up to Lv19. From Lv20 it drops 2% every 2 hero levels (Lv20 98%,
  Lv22 96%, Lv24 94% ... Lv30 88%, Lv40 78%, Lv50 68%, Lv56 62%) and stops at a 60% floor
  from Lv58. It is worked out from your level, so nothing is saved and it changes as you level.
- **Applies to everything runes give:** ability level cap bonuses, weapon +hit and +damage,
  Armor, Element and Class rune stats, Mythic effects and runeword effects. Values are
  rounded and never fall to zero (a +1 stays +1; a runeword's numbers shrink but it still
  wakes). Rune bonuses still add up to +20 first, then the power is applied.
- **Learned levels are kept:** an ability above its (now lower) cap just works at the cap;
  the points you spent stay, and it works at the full level again if the cap comes back.
  Max HP drops with the power; your HP is clamped to it, never above.
- **Shown** on the rune screen, the forge and the runeword book ("Rune power NN%"), in the
  Backpack header, and per slot as "+5 [now +3]" with the effective ability cap.
- Server and online unchanged (protocol 4); older phones are not affected by it.

## v7.70 — Better runes: limit up to +10 (drops and fusion), forge stays at +5

- **Per-slot limit by hero level** (drops, Legendary fusions, Mythics): +1 per 4 levels up to +5
  at Lv16 as before, then +1 per 8 levels: +6 Lv24, +7 Lv32, +8 Lv40, +9 Lv48, +10 Lv56.
  Mythic slots stay 2 above: up to +12 at Lv56. The odds for +1..+5 are exactly as before;
  +6 to +10 are each about half as rare as the one below (about 4% of slots at Lv56+).
- **Forge rule:** "+1" can never take a slot past +5, on any rune including Mythics
  ("Max forge level +5 - find a better rune"). Reroll keeps a slot's bonus, even above +5.
  A Legendary fusion may push a slot that rolled +5 past it (15% each, up to the level's limit).
- **Stacking cap** on one ability or weapon across equipped runes: +20 (was +12). Spell and
  skill level caps follow it (class 20 + 20); weapon +hit counts in full, weapon damage counts
  in full to +10 and half above (a +20 stack is +15 damage).
- **Tiers** still follow the total (Common 1 to Legendary 11+); Mythic is still a flag.
  Sell price and salvage dust add per bonus point above +5 (Mythic 60c / others 40c; 4 dust).
- Old saves and runes load unchanged (their bonuses are all inside the new range). Protocol 4
  unchanged. Runes above +5 are not understood by v7.69 and older (see the report).

## v7.69 — Rune Forge, Runewords, new rune kinds, Mythic runes, more slots

- **Rune Forge** (Backpack → RUNES → FORGE): SALVAGE a rune for Rune Dust
  (Common 2, Uncommon 5, Rare 12, Epic 30, Legendary 75, Mythic 200). PICK three runes
  of one tier and FUSE them into one random rune of the next tier (same kind if all
  three share it). Fusing Legendaries gives a top Legendary (total 13+) with a 5%
  chance of a Mythic instead; Mythics can't be fused. Fusion needs a hero level whose
  bonus limit can reach the next tier. Tap a rune to work on it: REROLL one slot's
  ability (keeps its bonus; 4/8/16/35/80/150 dust by tier) or raise one slot by +1
  (3 × new bonus × (tier+1) dust) up to your level's limit (+7 for a Mythic). Dust is
  saved ("rune_dust").
- **Runewords** (RUNES → BOOK): 14 hidden set bonuses woken by equipped slots together.
  Found ones are saved ("runewords_found") and listed with their combo; the others show
  as ??? with a hint. Tempest, Warlord, Nightblade, Gravecaller, Sanctum, Crusade,
  Wildheart, Hunter's Creed, Iron Fist, Grand Chorus, Bloodbath, Elemental Lord,
  Juggernaut, Arcanist (see RuneForgeRules.WORDS).
- **New rune kinds** (appended after Weapon), each with its own slot: **Armor** (Guard
  +1 AC per 3 points, Vitality +0.6% max HP, Warding -0.4% damage taken, Evasion +0.5%
  dodge per point), **Element** (Fire, Frost, Poison, Lightning, Holy, Shadow: +0.5%
  weapon damage per point; Frost may slow, Holy hits the undead twice, Shadow heals a
  little) and **Class** (names a class; Might +0.6% damage, Vigor +0.8% max HP, Focus
  +1 Magic and +2.5% Magic regen per point; does nothing for other classes).
- **Mythic tier** (appended after Legendary): 6% per boss kill, bonuses up to +7, one
  effect: Lifesteal (1% of weapon damage), Echo (10% double-cast), Thorns (25% back to
  melee attackers), Savage (+50% crit damage), Swiftness (+10% attack, +8% move speed)
  or Aegis (-5% damage taken). The same effect twice counts once. Crimson glow on the
  ground, on you and (look key 66) on other players' screens. Sells for 1200.
- **Slots by level:** Combo II at Lv25, a Spell/Skill II slot at Lv50. Locked slots say
  when they open. Bonuses on one ability or weapon add up but cap at +12. Saved as
  "equipped_runes_x". Bag size 40 (was 30).
- Old saves and old rune strings load unchanged; protocol 4 unchanged; older phones
  ignore key 66.

## v7.68 — Everyone sees the new classes' moves; guest curses count for real

- **Shown on every screen:** the new classes' arrows and bolts (Aimed Shot, Multi-Shot,
  Piercing Arrow, Wrath, Dissonance, Avenger's Shield...), traps (Frost, Snare,
  Explosive) and ground zones (Holy Ground, Hurricane, Insect Swarm and the rest).
  They travel in each player's look snapshot as three short lists
  ("ks" shots, "kt" traps, "kz" zones). The lists are capped at 16/8/6 entries
  and every number is clamped when it is read.
- **Bubbles and auras:** each hero now sends its own Divine Bubble time (look key 64)
  and the auras and songs it has on (key 65). Paladin auras show as rings and
  songs as orbiting notes around the hero, on every screen. A bubble on a friend
  shows from three sources: the friend's own word, the caster's key 63, and the
  caster's own phone.
- **Guest curses are real:** Hunter's Mark, Judgment, Savage Roar, Dirge
  weakening and bleeds/swarms cast by a guest now reach the host's monsters
  (appended keys in the existing "fx" message). The host shares every mark
  in its monster state, and monsters show a red sight (vulnerable), a violet
  chevron (weakened) or drips (bleeding). Stuns, roots, slows and fear from
  guests already reached the host. Dirge now refreshes in 1-second pulses so it
  holds on the host's monsters too. Marks are never counted twice: the host skips
  the vulnerable bonus on hits from v7.68 guests, which already added it.
- **Mixed versions:** v7.67 phones ignore every new key, and a v7.68 phone
  under a v7.67 host keeps its own marks as before. The server is unchanged
  (protocol 4) and saves are unchanged. Snapshot size is capped by a shared,
  tested function: a busy player is about 4.9k characters, and the absolute
  worst case is cut to under 12k.

## v7.67 — Six new hero classes: Paladin, Druid, Ranger, Monk, Bard, Berserker

The class picker now has 12 classes in a two-column grid that fits a phone.
Each new class has 18 abilities of its own (13 actives and 5 passives), a class
bonus, and starter abilities that are granted once the first time you pick the class.
New-class abilities level to 20 on their own class, 5 off-class, and 10 for the Apprentice.
They use the gear, focus, mastery and class-power systems like the other classes do.

- **Paladin:** a holy tank. Bonus: +5 HP, and landing a hit heals 1 HP (once every 3 s).
- **Druid:** a nature caster. Bonus: +4 Magic, +4 HP (+6%), and Earth/Venom spells hit harder.
- **Ranger:** a bow user with a pet. Bonus: +1 to hit with a bow or crossbow, and companions are stronger.
- **Monk:** fast melee. Bonus: 25% dodge and +10 HP (+6%).
- **Bard:** songs and party buffs. Bonus: +4 Magic and +4 HP (+6%).
- **Berserker:** melee that heals itself. Bonus: +11 HP and 2% life leech.

The Shadow Twin copies all six classes, with 1/2/3 moves by tier.
Saves stay compatible: every enum is only appended to. Online play still uses
protocol 4 with an unchanged server. Party buffs and the Bubble go over two new
online look keys (62 and 63).

## v7.66 — Boss tiers: every boss from Lv5, stronger every 5 levels

- **Gate:** all five bosses (Lich, Thornmaw, Grave Colossus, Storm Wyrm, Shadow Twin) can appear once your highest hero is Lv5. The per-kill chances, "one boss at a time", host-only rolls and random locations are unchanged.
- **Tier:** tier = highest hero level rounded down to a multiple of 5 (5, 10, 15 … no cap). The boss's level is **tier + 2** (Lv5-9 -> boss Lv7, Lv10-14 -> Lv12, Lv20-24 -> Lv22, Lv50-54 -> Lv52). It sets HP, damage, XP, coins and the level of the gear it drops. The boss bar shows "Tier N".
- **Higher tiers act faster:** +2% cooldown speed per tier above the first, at most +20%.
- **Gentler first tiers:** boss HP and damage are ramped down at the lowest boss levels (full strength from boss Lv20), the Lich and Thornmaw/Colossus/Twin call one fewer add below boss Lv10, and the Shadow Twin starts with 1 move at tier 5, 2 at tiers 10-15, all 3 from tier 20.
- **Lich rebalanced:** its HP was 160 (a pushover); it is now balanced like the others.
- **Balance:** BossBalance (BossTierRules.kt) solves every boss x class at Lv5/9/10/14/20/24/50/54; the weakest solo class needs potions and dodging at the bottom of each tier (margin 1.15-2.2) and still has to work at the top (margin 1.5-3). Tests: work766/Boss766Test.kt, tables in work766/table766.txt.
- Saves, online protocol (4) and enum order are unchanged; older versions just see a boss with a different level.



## v7.90 — Basic attacks hit more often and reach further; 2 starting ability points (versionCode 161)

Request: "Can you make the basic attacks hit easier because it is very difficult to hit monsters maybe lower their armor class a bit and increase the basic attack range by about 40% on weapons", and "Also add 2 skill points to every class when they start so they can pick spells and skills to use in the beginning" / "Give those 2 skill points to every character that is already created too".

- Monster AC: every monster, boss and scaled monster level has 2 less AC (MonsterLevelRules.ac, AC_EASE = 2). The floor of 8 stays. Spells and skills that ignore AC are unchanged, so weapon users gain a little more than casters.
- Basic attack reach: every weapon reaches 40% further (Weapon.range = book range x 1.4). Melee hits, bolts and thrown weapons, the swing drawing, Blade Flurry, Cleave, melee class strikes and the weapon detail cards all use it. Ranged class strikes keep their 750 cap.
- Ability points: every character gets 2 extra ability points, once. A new character of any class starts with 2 (an Apprentice 6, with its own +4). A saved character gets +2 the first time it is loaded in v7.90; the save flag "bonus790" is written with the points, so it never happens twice. A missing flag means not yet granted.
- The shop before the arena has a SPELLS / SKILLS button (top right) that opens the same menu as in the arena, so the starting points can be spent before the first fight.
- Level-up points are unchanged (2 per level). Server protocol still 4, server unchanged.

## v7.91 — Monster armor lowered by 1 more (versionCode 162)

Request: "Reduce armor by 1".

- Monster AC: every monster, boss and scaled monster level has 1 less AC than in v7.90, so 3 less than in v7.89 (MonsterLevelRules.ac, AC_EASE = 3). The floor of 8 stays. Nothing else changed.
- Server protocol still 4, server unchanged, saves unchanged.

## v7.92 — Spell damage raised by 30% (versionCode 163)

Request: "Bump spell DMG".

- Damaging spells deal 30% more (CasterRules.SPELL_DMG_BOOST = 1.3). It is applied once, where damage lands, to any hit tagged with a spell school. Weapon attacks, skills that roll the weapon, summons, heals, shields and reflected damage (Thorns) are unchanged.
- The balance models use the same boost for spell damage (Mage, Cleric's Consecrate, Necromancer's Shadow Bolt, Druid and Bard spells).
- Spell detail cards show the boosted damage. The classic spells (Magic Missile, Fireball, Frost Nova, Chain Lightning, Life Drain, Force Wall), whose cards had no level line, now show one.
- In the models the Mage is back at 1.03x the Warrior, the Cleric at 1.00, Druid 0.96-1.01 and Bard 0.97-1.01, as in v7.89. The Necromancer reaches 0.88 (0.96 in v7.89), because most of its damage comes from skeletons, which are summons.
- Server protocol still 4, server unchanged, saves unchanged.


## v7.93 — Skeletons, spell shields and healing spells boosted (versionCode 164)

Requests: "Boost the skeletons and shields", then "Heals too".

- Skeletons: the Necromancer's own skeletons (melee, archer and mage) deal 12% more (CasterRules.SUMMON_DMG_BOOST = 1.12). In the models the Necromancer is back at 0.96x the Warrior, as in v7.89 (0.88 in v7.92). The Ranger companion, Spirit Wolves and Charmed monsters use the same attack code but are not boosted, so no other class changes.
- Spell shields soak 30% more (CasterRules.SHIELD_BOOST = 1.3): Bone Armor (bones), Mana Shield (share sent to Magic, capped at 95%), Barrier, the Cleanse ward, Spirit Ward and Force Wall HP. Shield items and shield weapon skills are unchanged. Divine Shield, Divine Bubble and Guardian Angel have no amount (they are timed) and are unchanged.
- Healing spells heal 30% more (CasterRules.HEAL_BOOST = 1.3): Radiant Mend, Renew, Holy Nova, Halo, Consecrate (fraction kept, since it heals 1 a second), Soul Harvest, Death Coil, Sanctuary (fractional), and kit spells marked as spells (Lay on Hands, Regrowth, Inspire, Rejuvenation, Holy Ground). Party auras Aura of Renewal and Song of Rest give 30% more HP a second (KitRules.HEAL_CARD_BOOST = 1.3). Life Drain heals half its damage, which already rose 30% in v7.92, so it is not boosted again. Potions, regeneration, skill heals and leech are unchanged.
- Spell detail cards show the new shield and heal numbers.
- Server protocol still 4, server unchanged, saves unchanged. Online, shield and heal values are computed on each player's own device; skeleton damage is applied by the owner.


## v7.94 — Boost pass, melee hits everything in reach, wider melee arc (versionCode 165)

Requests: "Boost everything that needs it"; "basic attacks with melee weapons should hit multiple monsters within their range"; "melee weapons need a wider arc so they hit easier".

Class power (no nerfs; class DPS / Warrior DPS in the balance model, before -> after):
- Ranger: companion damage and HP 50% -> 80% (KitRules.RANGER_PET_PM 500 -> 800). Lv20 0.94 -> 0.99, Lv35+ 0.95 -> 1.00, Lv5 0.92 -> 0.98.
- Mage: starting Magic 3 -> 6 (CasterRules.MAGE_MAGIC, shared by ClassRules and both models). Lv5 0.80 -> 0.87, Lv10 0.86 -> 0.92; Lv20+ stays 1.03 (it was already capped by spell cooldowns).
- Druid: Magic 4 -> 5 (KitRules.DRUID_MAGIC). Lv20 0.96 -> 0.98, Lv35+ 1.01 -> 1.03. A trough at Lv10-15 (0.76-0.86) remains; raising it more would put the Lv35+ Druid over the 1.08 ceiling.
- Berserker: attack speed with an empty off hand +15% -> +20% (KitRules.BERSERKER_NOSHIELD_PM 150 -> 200). Lv5 0.88 -> 0.91, Lv20 0.99 -> 1.02, Lv35+ 1.01 -> 1.03.
- Unchanged and judged fine: Warrior 1.00, Cleric 1.00, Necromancer 0.96, Paladin 1.00, Monk 1.00, Bard 0.97-1.01 (BARD_MAGIC tried at 5, no gain at Lv20+, left at 4), Rogue 1.07-1.08, Apprentice about 1.00.

Abilities:
- Holy Smite x1.4 (CasterRules.SMITE_BOOST): Lv1 5 -> 7, Lv20 15 -> 21.
- Earthquake x1.5 (QUAKE_BOOST): Lv1 4 -> 6, Lv20 14 -> 21.
- Life Drain x1.3 (LIFE_DRAIN_BOOST), still heals half the damage; the card says so.
- Regeneration: heals 1 HP, +1 for every 25 hero levels (REGEN_LEVELS); Lv25 2, Lv50 3. The card shows the number.
- Potion of Might: +2 damage, +1 for every 4 levels (MIGHT_LEVELS); Lv20 +7. The card shows the current number.
- Spirit Wolves: bite damage scales with the hero's level (wolfGearMult) like the Ranger companion; unchanged at Lv20 and below, wolf Lv14 bite 5 at hero Lv20, 9 at Lv50, 15 at Lv100.
- Weapons: Blowgun 1 -> 2 damage; Light crossbow cooldown 0.70 -> 0.55 s.
- Judged fine, not changed: Charm (utility), Divine Shield / Bubble spells, Thunderstrike, the other kit abilities (tuned by class power), Healing potion (scales with max HP), Swiftness, Stoneskin, armor and weapon prices vs AC (ArmorRules and GearRules byte-identical to v7.93).

Melee:
- A melee basic attack now hits every monster inside the weapon's reach and the frontal sweep. Each monster rolls its own hit or miss against its own AC and takes full damage, with its own on-hit effects (Dagger double stab, Axe and Mace knockback, Whip yank, Shield bash) and its own feedback. Reach is unchanged: 252 for melee weapons, 364 for the Whip, 196 for the Shield.
- Ranged weapons (Sling, Chakram, Blowgun, Shortbow, Crossbow, Focus staff) and spells are unchanged and still hit a single target.
- Arc: the melee sweep is 220 degrees (110 to each side of where you face), up from 20-150 by weapon (Dagger 60, Mace 60, Spear 25, Battleaxe 60, Longsword 120, Whip 20, Shield 150). It is CasterRules.MELEE_ARC_DEG. A plain 180 would have missed a monster 100 degrees off the facing, so the half-angle is 110. A monster directly behind is not hit. The basic attack has no separate auto-aim cone: you face the way you move, so the sweep is the only cone. The weapon card, the swing arc drawn on screen and the arc other players see all use the new sweep (Weapon.sweepDeg).
- Boss fights are single target in the balance models, so boss kill times and margins are unchanged by this; boss adds are the only extra hits.

Tests: Boost794Test (98 checks). Existing suites were kept; their changed limits are listed in the v7.94 report (Boss766 kill-time, margin and weakest-class limits, the Ranger companion assertion, three enum-text exemptions, version asserts).
Server protocol still 4, server unchanged (identical to v7.84), saves unchanged, enums append-only.


## v7.95 — Bigger, half-transparent, vertical attack / spell / skill buttons (versionCode 166)

Request: "I need the attack button and spells and skills buttons bigger and 50% transparent so I can push them easier and stack them vertical."

- Size: the ATTACK button grows from radius 90 to 135 and each spell / skill button from radius 32 to 48 (1.5x). The touch hitboxes use the same radii, so they match the drawn size. Labels grow 1.5x too.
- Transparency: the buttons, their outlines, labels, cost / cooldown text and the cooldown sweep are drawn at 50% opacity (alpha 128) through one layer, so overlapping parts of a button stay even.
- Layout: one vertical column on the right edge, ATTACK at the bottom. The spells and skills stack upward above it in their existing order (spells first, then skills). At 1.5x only 6 spell / skill buttons fit above ATTACK on a 1080 px tall screen, and up to 8 can be equipped, so the 7th and 8th start a second column just left of the first, again from the bottom. Buttons do not overlap each other, the joystick side, the HP bar, MENU, CHAT or the chat log.
- Old layout: ATTACK centre (w-130, h-130); spells / skills in a 3-column grid above it.
- Behaviour, cooldowns and hold-to-block are unchanged. New file HudButtonRules.kt holds the layout math.
- Server protocol still 4, server unchanged, saves unchanged.


## v7.96 — Spell and skill buttons as ring segments around ATTACK, 5 spells + 5 skills (versionCode 167)

Requests: "Make the spells and skills buttons around the attack button", "Can you resize the layout for 5 spells and 5 skills, 10 buttons", "Those buttons don't have to be round", "Fill those buttons so they fill the gaps between them".

- Loadout: you can now equip 5 spells and 5 skills (was 4 and 4) (LoadoutRules.MAX_SPELLS / MAX_SKILLS). The menu and shop cards show N/5. Old saves load as they were, with the 5th spell slot and 5th skill slot empty; a pre-loadout save still equips its first four learned. The loadout is never sent online (casts go out one by one), so the wire format and the server are unchanged (protocol 4, server dir identical to v7.84).
- Shape: ATTACK stays round (r135, bottom-right corner). The spell and skill buttons are ring segments (annular sectors) tiling a quarter ring around it, from directly left (180 degrees) to directly above (90 degrees): the inner band holds the 5 spell slots, the outer band the 5 skill slots, 18 degrees each, slot 1 at the left. Only 5 px separators sit between segments, between the two bands and between the inner band and ATTACK. Empty slots are faint segments. Labels and costs are centred in each segment, the cooldown sweep is clipped to the segment, everything is drawn at 50% opacity (alpha 128).
- Size: at 1920x1080 the inner band runs from radius 140 to 265 and the outer band from 270 to 395 (about 125 px thick each), with the outer edge 395 px from ATTACK's centre. On other screen heights the bands scale with the screen height relative to 1080, and they never cross the screen midline or reach the HP and kills text.
- Touch: a tap hits a segment when its distance from ATTACK's centre is inside the band and its angle is inside the slot's range, so the touch area is exactly the drawn shape. Behaviour, cooldowns and hold-to-block are unchanged.
- Server protocol still 4, server unchanged, saves compatible.


## v7.97 — Round spell and skill buttons wrapped around ATTACK (versionCode 168)

Request: "Those buttons could be wrapped around the attack button better and make them round again."

- The spell and skill buttons are circles again (radius 44), wrapped around the round ATTACK button (radius 135, bottom-right corner) in two arcs over 90-180 degrees.
- Split 4 inner + 6 outer: inner arc radius 189 (10 px gap from ATTACK's edge), buttons at 180, 150, 120 and 90 degrees, 9.8 px apart; outer arc radius 312, buttons at 180, 162, 144, 126, 108 and 90 degrees, about 9.6 px apart. The outer buttons are staggered against the inner ones (162, 144 and 126 sit between inner buttons); the two ends line up radially because six outer buttons need the whole span.
- Order: spells first, then skills, from bottom-left to top. Empty slots are faint circles at fixed positions. Alpha 128, cooldown sweep clipped to the circle, hitboxes equal to the drawn circles, behaviour and the 5+5 loadout unchanged.
- Server protocol still 4, server unchanged, saves compatible.

## v7.98 - 10 generic button slots (any mix of spells and skills)

- The 10 round HUD buttons from v7.97 (4 inner arc + 6 outer arc, same size and positions) are now 10 generic slots. Each slot holds a spell, a skill, or nothing, in any mix: 10 spells + 0 skills up to 0 spells + 10 skills.
- One combined limit of 10 slots (LoadoutRules.SLOTS) replaces the old 5 spells / 5 skills limits.
- Slot order: slots 1-4 are the inner arc (bottom-left up to the top), slots 5-10 the outer arc, in the same angle order as v7.97.
- A spell button has a blue border and shows its Magic cost; a skill button has an orange border and shows its Power cost. Cooldown sweep, cost dimming and tap-to-use work the same for both, in any slot. Empty slots are faint circles.
- Menu (Spells / Skills tabs): a learned ability's card has EQUIP (first free slot), UNEQUIP (clears its slot) and, once on the bar, "< SLOT" / "SLOT >" to move it one slot (swapping with what is there; wraps). The card also shows which slot it is in and the whole bar. Headers read "N/10 slots used".
- Learning a new ability, and a new class's starter kit, still equip into the first free slot.
- Saves: new pref "loadout" (10 codes: -1 empty, spell ordinal, or 1000 + skill ordinal). If it is missing, the old "equipped_spells" + "equipped_skills" lists (5 + 5) are moved in, spells first then skills, packed from slot 1. A save from before any loadout keeps the old default (first four learned of each kind). The old keys are still written. Enums unchanged. No server or protocol change (protocol 4); the loadout is not synced.


## v7.99 - slot picker

- Each learned spell or skill card now has one "PICK SLOT" button (it replaces EQUIP / UNEQUIP and the "< SLOT" / "SLOT >" buttons). It works even when all 10 slots are full.
- PICK SLOT opens an overlay with the 10 slots laid out like the HUD ring: 4 inner and 6 outer round buttons around a centre circle that shows the ability being placed. Each slot shows its contents (short name, "spell"/"skill", blue border for spells, orange for skills) or an empty circle, with a small gold number badge. The slot the ability is in now has a gold ring.
- Tap a slot: if the ability is not on the bar it goes there, and whatever was there comes off the bar. If it is already on the bar, the two slots swap (an empty slot just moves it). Tapping its own slot takes it off the bar.
- CLEAR (take off bar) unequips the ability. CANCEL closes the picker without changing anything. The picker closes after any choice.
- Save format is the same as v7.98 ("loadout"). No server or protocol change.

## v8.00 - online lobby chatroom

- Tapping ONLINE (title or shop) now connects to the server with no room code and opens the LOBBY screen: everyone online is in one global lobby automatically.
- Lobby screen (full-screen dialog, landscape friendly): chat list on the right with a message box and SEND; ROOMS (tap one to join, shows count and FULL) and PLAYERS ONLINE (name, level, class, room) on the left; a room code box with JOIN / NEW; ROOM / SERVER (the old room dialog), DISCONNECT and CLOSE. When the soft keyboard opens, the side lists and top bar fold away so the message box is never hidden.
- Joining a room from the lobby keeps you in the lobby chat; the arena HUD has a LOBBY button (and CHAT with no room opens the lobby). LEAVE ROOM returns to lobby-only.
- Server: new messages lobby / lchat / leave / ping (client to server) and lobby / lchat / lstate / lsys / rleft (server to client), additive, protocol stays 4. History of the last 50 lines, 120 characters, rate limit, trimmed and cleaned text, basic word filter. In memory only.
- An older server never answers the lobby hello; after 5 s the game shows "Lobby unavailable - update the server. Using room codes instead." and opens the old room dialog.
- Deploy: replace server.js (plus README.md, test-lobby.js, package.json if wanted) in the GitHub repo vortex-server on main; Render redeploys. Copies are in the server/ folder. No save changes.

## v8.55 - Armory ENCHANT tab dark-fantasy overhaul

- The Armory ENCHANT tab no longer uses the generic shop rows. Every row is now an
  obsidian card with an antique-gold rim and a glowing arcane medallion (weapon /
  armor / shield / focus glyph, or the enchantment's initial in its own colour).
- Gear rows show enchant slot pips (filled violet diamonds, hollow empty sockets),
  an EQUIPPED tag, and an OPEN pill. The scroll bag row shows the scroll artwork.
- Opening a piece of gear shows an ornate banner with its slot pips, then section
  ribbons: SOCKETED, YOUR SCROLLS, BUY ENCHANTMENTS.
- Socketed enchantments show rank gems (I-III), the current effect and the next
  rank's effect, an upgrade pill, and a crimson-outlined REMOVE button.
- Empty sockets are a slowly turning dashed arcane circle. Scroll rows use the
  scroll artwork and rank gems. Buy rows show the I -> II -> III rank ladder.
- Drawing only: same rows, taps, prices, scrolls, slots and save format.

## v8.56 - Armory SMITH tab dark-fantasy forge overhaul

- The Blacksmith tab now matches the ENCHANT overhaul: obsidian cards with gold
  rims, glowing forge medallions with a +level badge, and WEAPONS / ARMOR
  section ribbons.
- Each item shows a 10-segment forge progress bar to +10 (the next segment pulses
  ember-orange; violet diamonds mark the +3 / +6 / +9 enchant-slot unlocks),
  enchant slot pips, the exact effect of the next level, a "+1 enchant slot!"
  callout when the next forge opens a socket, and a FORGE price pill (crimson
  when you cannot afford it, violet MAXED at the cap).
- Drawing only: same items, taps, costs, levels and save format.

## v8.57 - Backpack WEAPONS tab dark-fantasy overhaul

- Weapon rows are now obsidian cards with a glowing rarity medallion (weapon-kind
  glyph), a +level badge, five rarity gems, the rarity and kind in the rarity
  colour, rolled affixes and enchantments, enchant slot pips, a DMG readout that
  includes the Blacksmith level, and an EQUIPPED / SELL pill. Epic and Legendary
  weapons get a pulsing rarity aura. A YOUR WEAPONS ribbon tops the list.
- Drawing only: same rows, taps, equip/sell flow and save format. The ARMOR tab
  keeps its current rows for now.

## v8.58 - Backpack ARMOR tab dark-fantasy overhaul

- Armor rows match the WEAPONS overhaul: obsidian cards, glowing rarity medallion
  with the slot glyph, +level badge, five rarity gems, rarity / slot / weight in
  the rarity colour, affixes and enchantments, enchant slot pips, an AC / block /
  FOCUS readout, and an EQUIPPED / SELL pill. Set pieces glow green and show
  their set progress (n/6); Epic and Legendary pieces get a pulsing aura.
- The slot chips (CHEST..SHIELD) now show how many pieces you own in each slot,
  with a gold diamond marking the slot you have equipped.
- Drawing only: same rows, chips, taps, equip/sell flow and save format.

## v8.59 - Shop POTIONS and RUNES tabs dark-fantasy overhaul

- POTIONS: obsidian cards with the glowing potion vial, an owned-count badge,
  tier gems (Tier 1-4) on the newer potions, OWNED readout and a BUY pill
  (crimson when unaffordable, FULL at capacity, LV lock on un-unlocked tiers).
- RUNES: arcane medallions in each rune kind's colour, a pulsing violet aura on
  the any-type random rune, bag count readout and BUY pills.
- The POTIONS / RUNES sub-tabs now show your potion and rune bag counts.
- Drawing only: same rows, taps, prices and save format.

## v8.60 - SPELLS and SKILLS tabs dark-fantasy overhaul

- Ability rows are now obsidian cards with a glowing medallion in the class /
  ability colour, a Lv badge (violet when a rune is boosting it), EQUIPPED and
  PASSIVE tags, and a level bar showing spent points up to the cap with the
  next point pulsing gold when you can afford it and "+N rune" past the cap.
- School / class, Magic or Power cost and cooldown sit under the bar, with the
  description below and a LEARN / UPGRADE / MAX pill on the right.
- Drawing only: same rows, taps, costs, caps and save format.

## v8.61 - VOTE tab dark-fantasy overhaul

- The Game Mode Vote card now shows a live tally bar for every mode
  (filled/empty blocks with count), a countdown bar that turns red in the
  last 5 seconds, a check mark on your vote, each mode in its own colour
  with its map pool, and vote counts on the buttons. The MAP VOTE button
  shows the map-vote countdown when one is running.
- The Next Map Vote card gets the same treatment: per-map tally bars,
  your-vote and current-map markers, and counts on the map buttons.
- Presentation only: same votes, timers, outcomes and network messages.

## v8.62 - HUD buttons dark-fantasy overhaul

- ATTACK is now an obsidian ember disc with a pulsing glow, slowly turning
  rune ticks, crossed swords over the core and a shadowed label; the weapon
  rune bonus sits under the word.
- Spell and skill slots are obsidian discs glowing in each ability's colour
  (blue spell ring, orange skill ring kept), with rune ticks, gloss, a
  shadowed label and the cost / cooldown in a small pill. Ready buttons
  pulse; empty slots are slowly turning dashed gold circles.
- Potion belt buttons pulse in the potion's colour when ready and the stack
  count sits in a rimmed badge.
- Drawing only: same button positions, sizes, taps and cooldowns.

## v8.63 — character creation fix
- Buying your first weapon in the creation shop now equips it automatically, so ENTER THE ARENA unlocks (before, the bought copy went to the bag unequipped and creation was stuck on PICK A WEAPON).
- Buying armor for an empty slot wears it right away.
- Weapon/armor detail cards gain an EQUIP button when you own the item but aren't wearing it (equips your best copy).

## v8.64 — character creation overhaul
- Step banner across creation: 1 NAME, 2 CLASS, 3 OUTFIT, 4 GEAR, with completed steps checked off.
- Class picker: the picked class gets a pulsing gold ring and a SELECTED marker.
- Gear step renamed CREATE YOUR HERO, with live guidance (tap a weapon and BUY, it equips automatically) and an equipped weapon/armor summary once chosen.
- Weapon and armor rows get the dark-fantasy card treatment: glowing kind/slot medallions, BUY price pills (crimson when unaffordable), EQUIPPED ribbon, lock reasons in red.
- ENTER THE ARENA pulses gold once a weapon is equipped.

## v8.65 — stable signing key
- Every GitHub build now signs with the same key (vortex-signing.p12.b64, decoded at build time), so new versions install as updates over the old one instead of "conflicts with an existing package".
- One-time: uninstall the old CodeAssist-signed copy first (different key), then install v8.65. After that, updates just work. Note: uninstalling clears the local character save.

## v8.66 — Mend Ally
New Radiant spell **Mend Ally** (Cleric, Paladin and Druid class spell, 4 Magic, 8s cooldown): heals your most wounded friendly player within 750 units for 10 + 3/level + CHA (Divine Favor and heal boosts apply). Online, the heal is sent to that player's phone and applied there; in PvP it never targets enemies. Alone or with no wounded ally nearby, it heals you instead, and it refuses to cast when nobody needs healing.

## v8.67 — Invasion wave failsafe timer
An Invasion wave can no longer stall forever if monsters fail to spawn or get stuck: a normal wave ends after **3 minutes** and a boss wave after **5 minutes**, clearing any stuck monsters and moving on to the next wave (wave-clear rewards and the intermission still apply).

## v8.68 — Slower leveling (3x)
Leveling now takes **3 times as much XP**: the cost to reach the next level is level × 3,000 (was level × 1,000). Lv1→2 is 3,000 XP, Lv9→10 is 27,000, Lv19→20 is 57,000. Existing heroes keep their level and banked XP; only the road ahead got longer.

## v8.69 — Invasion scaling + waves pile on
Invasion monsters now start at the **median level of all players** in the room and gain **+1 level every wave** (was: highest player's level, +1 every two waves). The wave failsafe timer (3 min / 5 min boss) no longer clears the current wave — when time runs out, the next wave simply spawns on top of whatever is still alive.

## v8.70 — Super rare 4-slot and mega rare 5-slot runes
Dropped runes can now roll **4 slots** (super rare, about 1 in 200 runes) and **5 slots** (mega rare, about 1 in 1,000). The usual rolls are unchanged: about 70% 1 slot, 25% 2 slots, 5% 3 slots.

## v8.71 — Shared loot for every player
Ground drops are no longer host-only: whenever coins, a rune, an enchant scroll or a piece of gear drops for anyone in the room, every other player gets their own copy at the same spot to see and pick up. Picking yours up doesn't take anyone else's.

## v8.72 — In-game patcher
Updating no longer sends you to the browser: when a new version is out, the update dialog's UPDATE button downloads the APK inside the game (with a progress %) and hands it to Android's installer — just tap Install when Android asks. (Android always asks once; no app can install silently.) If the download fails, it falls back to opening the release page.

## v8.73 — One pickup per drop
Shared drops are now single items: everyone in the room sees the same coins/rune/scroll/gear, the first player to walk over it picks it up, and it disappears for everyone else.

## v8.74 — Three new PvP/PvM maps
The map vote for PvM, PvP and FFA now has five arenas: Graveyard and Dark Forest, plus **Ashen Wastes** (volcanic crater, obsidian pillars), **Frozen Hollow** (ice spires, frozen lanes) and **Sunken Ruins** (drowned colonnades). The new layouts are mirror-symmetric so neither PvP team gets a terrain advantage.
Plus **Haunted Manor** — creaking halls and ghost-lit rooms, with wall runs, door gaps, a grand staircase block and long dining tables, mirrored wing to wing.

## v8.75 — New-map scenery fix
The Graveyard's rocks and trees were being drawn on the four new maps even though they aren't solid there — walk-through rocks. They no longer appear on Ashen Wastes, Frozen Hollow, Sunken Ruins or Haunted Manor; everything you see on those maps (pillars, spikes, walls, tables) is solid.

## v8.76 — New maps polished + their own bosses
Ashen Wastes, Frozen Hollow, Sunken Ruins and Haunted Manor got a visual pass: glowing lava cracks, ice sheen and sparkle, water ripples, manor floorboards with drifting ghost wisps, bevelled pillars with pulsing glow runes, and a pulsing centre emblem on each. Each map also has its own boss (about 1 in 90 kills, centre spawn, telegraphed slam + bolt spread, enrages under half HP, boss loot): **Pyre Tyrant** (Ashen Wastes), **Rime Queen** (Frozen Hollow), **Drowned King** (Sunken Ruins) and **Lady Hollow** (Haunted Manor).

## v8.77 — New boss tier tuning
The four new map bosses got their tier-balance entries (HP/damage ramps), so they scale with hero level like the other bosses.

## v8.78 — Build fix
Fixed a bad boss reference that stopped v8.76/v8.77 from building; the polished maps and four new bosses now ship.

## v8.79 — Equip/unequip clarity
Gear cards now show a weapon's stat requirements (armor already did), the EQUIP button says why it's blocked (e.g. "EQUIP — needs STR 6") instead of failing silently, and equipped gear has an UNEQUIP button. Note: equipping a new weapon always replaced the old one — if EQUIP did nothing, the new weapon's stat requirement wasn't met yet.

## v8.80 — Boss bar names fixed
The four new map bosses (and the Dark Forest bosses) were falling through to the default boss-bar title, so the Rime Queen showed as "THE WIZARD BOSS". Every boss now shows its own name on the bar, with (ENRAGED) under half HP, and its own bar colour.

## v8.81 — New bosses look like themselves
The four new-map bosses were generic coloured blobs. Each now has hand-drawn art: Pyre Tyrant (horned obsidian demon, flame crown, lava cracks, molten core), Rime Queen (ice gown, white hair, ice-spike crown), Drowned King (tilted tarnished crown, seaweed beard, trident, dripping robe), Lady Hollow (translucent tattered gown, dark hair, hollow eyes and mouth, veil wisps).

## v8.82 — New boss art overhaul (terrifyingly evil)
The v8.81 boss art was too plain. All four redrawn bigger (1.45x) with gradients, auras and detail: Pyre Tyrant (curved ridged horns, three-layer flame mane, spiked shoulder plates, glowing lava cracks, ember sparks), Rime Queen (layered jagged-hem gown, fur collar, frost orbs, swirling snow, towering ice crown, cold angled brows), Drowned King (layered tattered robe, gold trim, barnacles, starfish, bubbles, great trident, seaweed hair and beard, tilted jeweled crown), Lady Hollow (layered torn gown, flowing hair, tear streaks, screaming mouth, orbiting soul wisps).

## v8.83 — Painted boss sprites
The four new-map bosses now use generated painted sprites (terrifying evil versions: Pyre Tyrant, Rime Queen, Drowned King, Lady Hollow) with themed glow auras, bobbing, and white hit-flash. The hand-drawn art remains as a fallback if a sprite fails to load.

## v8.84 — Every monster painted
All 68 monsters and bosses now use generated painted sprites through a general MonsterSprites system, with the hand-drawn art as fallback. Bosses draw large with a glow aura; regular monsters draw smaller.

## v8.85 — Animated sprites
Painted monsters now animate procedurally: hop cycle with squash-and-stretch while moving, lean into movement, flip to face their direction, breathing and bobbing while idle, a lunge when they bite, and a ground shadow that shrinks mid-hop.

## v8.86 — Painted arena floors
All six arenas (Graveyard, Dark Forest, Ashen Wastes, Frozen Hollow, Sunken Ruins, Haunted Manor) now have generated painted floors, mirror-tiled under the existing walls, pillars, trees and props. Collision is unchanged.

## v8.87 — Painted hero classes
All 12 hero classes now use generated painted sprites in the arena, animated like the monsters (hop, squash, breathing, facing flip, hit flash). The equipped weapon still draws over the sprite; the drawn figure is the fallback.

## v8.88 — Painted Invasion floors
All six Invasion maps now have generated painted floors under their existing walls, lanes, gates and base. Collision unchanged.

## v8.89 — Painted item icons
Weapon kinds, armor slots, potions and rune kinds now use generated painted icons in the backpack and rune lists, with the drawn medallions/vials/stones as fallback.

## v8.90 — Painted scenery
All 23 scenery kinds now use generated painted props, with the drawn scenery as fallback and live effects (mist, wisps, crows) still drawn over them.

## v8.91 — Painted spell school icons
All 12 schools (Force, Radiant, Necrotic, Ember, Frost, Storm, Arcane, Venom, Earth, Void, Summoning, Martial) now have generated painted icons on the spell and skill rows.

## v8.92 — Solid sprites
Hero and monster sprites were see-through where the art was dark; their alpha is now solidified so players and monsters render fully opaque.

## v8.93 — Filled sprite holes
Dark parts inside hero/monster/prop/icon art had been cut out as transparent holes; interior holes are now filled with the nearest art color and every non-background pixel is fully opaque.

## v8.94 — Map cleanup + brighter sprites
Old drawn leftovers removed from every map: floor-polish rune/detail overlays (Graveyard, Dark Forest, Invasion), drawn tombstones/bones, undead ground marks, room centrepieces/set pieces, and the new-map centre emblems/accents over the painted floors. Walls, pillars, base, gates and collision unchanged. Hero and monster sprites are brightened 75%.


## v8.95 — Brighter maps
Painted map floors and scenery props are brightened 25%.

## v8.96 — Painted Graveyard set pieces
The old set pieces and room features are back as painted art: reaper statue, skull throne, altar, bell tower, dragon skeleton, soul fountain, witch's hut, cauldron, portal stones, gravestones, well, weeping angel, crypt, chapel, toppled bell and iron gate — brightened 25% to match the map.

## v8.97 — Rune stones removed
The old scenery rune stones are no longer placed or drawn on the Graveyard.

## v8.98 — Painted Dark Forest
All 7 Dark Forest landmarks (World Tree Shrine, Spider Cavern, Wolf Crag, Bramble Throne, Hydra Mire, Fallen Knight's Keep, Mushroom Ring) and all 8 prop kinds (pine, oak, pillar, boulder, log, fern, mushrooms, rune ring) are painted art, brightened 25% to match the map. Old drawn landmark grounds removed.

## v8.99 — Painted arena obstacles
Ashen obsidian pillars, Frozen ice spires, Sunken colonnades and Manor fireplaces/staircases/tables/bookshelves/armor are painted art on the same solid tiles, brightened 25%. Border walls unchanged.

## v9.00 — Manor pieces sized properly
Painted arena obstacles now draw once per feature at large size (Manor staircase/tables/fireplaces/bookshelves/armor at their actual spots) instead of overlapping on every wall tile.

## v9.01 — Manor decor, walls restored
Arena obstacle walls are back to the old blocks. The Manor instead gets painted decor scattered through its rooms: multiple bookshelves, fireplaces, staircases, master beds, dining tables, armor statues, grandfather clocks, grand pianos and baths.

## v9.02 — Manor decor is solid
Every Manor decoration now blocks movement like a wall (2x2 solid tiles at its base).

## v9.03 — Manor decor no longer solid
Removed the solid tiles from Manor decorations at Matthew's request; decor is visual only again, walls unchanged.

## v9.04 — Map decor + map-exclusive monsters
Painted decor on Ashen Wastes (obsidian thrones, dragon skeletons, forges, charred trees), Frozen Hollow (ice thrones, mammoth skeletons, crystals, pines) and Sunken Ruins (altars, giant clams, sea-god statues, treasure chests). 12 new monsters: Ember Imp, Ash Wraith, Magma Brute (Ashen); Frost Wolf, Snow Golem, Blizzard Banshee (Frozen); Drowned Sailor, Coral Crab, Angler Horror (Sunken); Haunted Armor, Porcelain Doll, Headless Butler (Manor). Every monster now spawns on one map only — Graveyard undead, Dark Forest beasts, Ashen fire, Frozen ice, Sunken drowned, Manor haunts.

## v9.05 — v9.04 build fix
Roster code moved into spawnWeight (v9.04 failed to compile).

## v9.06 — 12 more monsters + boss spawn fix
Grave Warden, Tomb Banshee (Graveyard); Thornback Boar, Swamp Lurker (Dark Forest); Cinder Hound, Obsidian Golem (Ashen); Yeti, Ice Wraith (Frozen); Tidecaller, Pearl Siren (Sunken); Clock Horror, Mirror Ghost (Manor). Bosses no longer spawn in the regular roll on the new arenas.

## v9.07 — Every monster has a special ability
Named telegraphed specials for all monsters: slams/quakes, wails/roars/songs (slow+weaken), dashes/charges/blinks, and bolt volleys — Ember Burst, Magma Slam, Blizzard Wail, Yeti Roar, Siren Song, Mirror Blink, Time Stop Chime and more, each on a 6-10s cooldown.

## v9.08 — More monsters and a new boss per map
New monsters: Crypt Keeper, Bone Chimera, Soul Reaper (Graveyard); Dire Stag, Mossback Turtle, Nightmare Unicorn (Dark Forest); Lava Serpent (Ashen); Frost Giant (Frozen); Kraken Horror (Sunken); Haunted Bride (Manor). New bosses: Grave Titan, Ancient Treant, Phoenix, Glacier Dragon, Leviathan, Vampire Lord — each in its map's boss roll with boss loot.


## v9.09 — Dark Forest spawn fix
Thornback Boar, Swamp Lurker, Dire Stag, Mossback Turtle and Nightmare Unicorn added to the Dark Forest spawn table.

## v9.10 — Imp/Void Blob spawn fix
Imp and Void Blob no longer spawn as regular Ashen monsters; boss summons only.

## v9.11 — No death penalties
Dying no longer drops coins (PvM) or applies the 30s Weakness debuff (all modes).

## v9.12 — XP sharing rules
PvM and Invasion kill XP is shared by every player in the room (host and guests). FFA kill XP goes only to the player who got the kill.

## v9.13 — PvP XP killer-only
PvP kill XP goes only to the player who got the kill, like FFA. PvM/Invasion stay shared.

## v9.14 — Early monsters weaker, late monsters stronger
Monster HP and damage scale by monster level: Lv1 55%, Lv2 65%, Lv3 75%, Lv4 85%, Lv5 92%, Lv6-9 normal, then 105%/110%/115% at higher levels.

## v9.15 — Monster levels around the median
PvM/FFA monsters spawn from 5 below to 5 above the median player level in the room. When the median is level 1-5 (new players), monsters spawn level 1 up to the median only — easy kills while learning.

## v9.16 — XP scales harder with monster level
Higher-level monsters give much more XP (+25% per level above you, up to 3x), lower-level monsters give less.

## v9.17 — Weapon system overhaul
- Weapon mastery per weapon kind (13 kinds), persisted: +1 XP per attack, +5 per kill, levels to 20 give +1 damage per 2 levels and +1.5% attack speed per level, with level-up announcements.
- Special attack every 5th attack, unique per kind: Spin Cleave (Blade), Dash-Stab (Dagger), Executioner Chop (Axe), Quake Smash (Blunt), Impaling Lunge (Polearm), Piercing Volley (Bow), Siege Bolt (Crossbow), Arcane Nova (Staff), Shield Charge (Shield), Whip Vortex pull (Whip), Stone Rain (Sling), Venom Burst (Blowgun), Chakram Storm (Ring). Special hits deal bonus damage scaling with mastery.
- Combo: consecutive attacks within 1.4s build a combo; every 3rd hit deals 1.5x damage with +30% reach, wider arc and 1.8x knockback.
- Elemental weapons: every weapon carries a shard-affinity element (Ember/Frost/Storm/Venom/Radiant/Void/Thunder/Necrotic/Blood/Glass/Ash/Tide/Thorn/Shadow/Time/Luck) shown on equip, with colored on-hit effects (burn, slow, chain lightning, poison, radiant vs undead + heal, weaken, drain, bleed, root, stun, lucky double-strike, etc.) and floating text.
- Dual wield: an off-hand one-handed melee weapon auto-hits struck targets at half damage with no stat modifier. It auto-picks an owned weapon, and equipping a new main weapon moves the old one to the off-hand. Heavy weapons and shields can't dual wield. Persisted.
- Named legendary weapons: rare (0.4% per weapon kill) chance your weapon becomes a named legendary (Stormcaller, Soulreaper, Dawnbreaker, Voidmaw, Kingsbane, Winterheart, Emberlord, Luckbringer) with a unique crit effect. Persisted and announced in chat.

## v9.18 — Weapon fixes
Off-hand hits deal half damage (was quarter — halved twice). A legendary is bound to the weapon that earned it, only works while that weapon is equipped, and is never overwritten by a later proc. Weapon mastery +5 and the legendary roll now credit only actual weapon kills, not spell or ally kills.

## v9.19 — Armor overhaul
Armor mastery per weight (Light/Medium/Heavy, 0-20, from taking hits and kills): Light +dodge/+move speed, Medium +block, Heavy +damage reduction and hold/slow resist. Set powers at 2/4/6 matching pieces: Leather Shadow Step (negate + blink aside), Chain Thorns Aura, Plate Unbreakable (absorb a killing blow). Elemental chest armor (shard affinities): matching-element resist plus attacker effects (burn, slow, zap, poison, radiant heal, weaken, knockback, drain, bleed, shards, blind, root, stun, luck coins). Reactive armor: 15% on hit — spike burst, shockwave, Aegis Pulse invulnerability, or mending heal. Overcharge meter builds on hits; full = Armor Nova AoE + knockback. Legendary armor (8 named, bound to its piece, never overwritten): Aegis of the Hollow King, Phoenix Mantle (revive at half HP), Winterheart Aegis, Emberlord Plate, Stormcaller Mail, Soulreaper Shroud, Dawnbreaker Vestments, Voidmaw Carapace. No durability.

## v9.20 — Balance pass: mastery capped by hero level, late monsters stronger
Weapon and armor mastery still gain XP and levels, but their power (damage/speed/special scaling; dodge/block/damage reduction/move speed) is capped at your hero level and unlocks as you level. Monster HP/damage scaling: Lv1-5 unchanged (55%/65%/75%/85%/92%), Lv6-9 normal, Lv10-14 115%, Lv15-19 130%, Lv20+ 145%. Bosses get +25% HP and damage once heroes reach Lv15.

## v9.21 — Player-to-player trade
MENU > TRADE (new tab): pick a player in your online room, they accept, both build offers (up to 4 unequipped bag gear pieces with rarity/level/affixes/enchants/set, potions, coins), both must CONFIRM the final offers — any change resets confirmations, cancel anytime, nothing moves until both confirm. Runs over the existing room relay, no server change.

## v9.22 — Runes and scrolls tradable
Trade offers can now include up to 4 unequipped runes (full slots/tier/mythic/class transfer; received runes get a fresh id on collision) and up to 20 enchant scrolls (id + rank, tap to add copies). Shown in YOU GIVE / YOU GET, re-validated at execution, any change resets confirmations like the rest of the offer.

## v9.23 — Trade duplication / rune overflow fixes
Trading away your last copy of a weapon/armor now removes it from your owned list (same as selling), clears it as your off-hand, and clears a legendary bound to it — no free re-equip or gear duplication. A trade that would put your rune bag over the 100-rune cap is blocked at confirm and at execution with a chat message; nothing moves.

## v9.24 — Boss pity timer
Boss chance grows after 40 kills without a boss; a boss from the current map's pool is guaranteed by 75 kills.

## v9.25 — Shards + infusion
Raw shards drop ~1% from monsters and ~35% from bosses, each with one of the 20 Veyra affinities (Ember, Frost, Storm, Venom, Radiant, Force, Void, Thunder, Necrotic, Psychic, Shadow, Time, Blood, Glass, Ash, Tide, Thorn, Oath, Luck, Unbound), glowing on the ground in their affinity color. Walk over to collect; counts per affinity are saved. New ARMORY > SHARDS tab: tap a shard to infuse it into your equipped weapon or chest armor for a permanent affinity effect (weapon on-hit / armor on-hit-taken, distinct per affinity; Unbound rolls a random other affinity each hit). One infusion per item — re-infusing replaces it and the old shard is lost. Stripping an infusion costs 250 coins and destroys the shard (rulebook). Infusions are saved per weapon/armor piece.

## v9.26 — New map: The Scar
Endgame crater arena (PvM/PvP/FFA, in map vote): dark violet crater floor, shard-crystal decor, crater pillar obstacles. Shard-twisted roster (Crystal Crawlers, Cultists, Gargoyles, Ash Wraiths, Obsidian Golems, Magma Brutes, Soul Reapers, Bone Chimeras and more). Monsters and bosses spawn 5-10 levels above the median player level. Boss pool: Grave Titan, Storm Wyrm, Stone Colossus, Mirror Twin (Void Horror can also arrive via the set-boss timer).

## v9.27 — Killing spree monster scaling
In PvM and FFA, every 5 monster kills on a spree raises newly spawned monster levels by +1. Dying resets the spree.

## v9.28 — Spree loot scaling
As your killing spree rises in PvM/FFA (every 5 kills = 1 step, uncapped): gear drop chance 3% +0.5%/step (cap 15%), gear level bonus up to +5, rarity tier +1 at 50 kills and +2 at 125; rune chance 6.66% +0.75%/step (cap 25%) with bigger bonuses and best-of rerolls; scroll chance 2.5% +0.5%/step (cap 12%), rank II up to 60%, rank III chance up to 20%; shard chance 1% +0.2%/step (cap 10%), boss shards 35% +2%/step (cap 75%).

## v9.29 — Shards tradable
Raw shards can be offered in player trade: ADD SHARD picker by affinity with owned counts, up to 20 shards per offer, shown in YOU GIVE / YOU GET, counts re-validated before execution, transferred on both-confirm. Any change resets confirmations, same as other items.

## v9.30 — Guest spree fix
Online guests now build killing sprees too, so spree monster levels and loot scaling apply for everyone in the room.

## v9.31 — Spree reset fix
Killing spree resets at run start and only counts in PvM/FFA.

## v9.32 — Bone Pup crash fix
Killing Bone Pups (clustered packs, multi-kill frames) could crash the game: loops iterated the live monster list while kill/spawn code mutated it. All 75 monster-list loops now iterate a snapshot, the separation pass uses a snapshot list, and damageCrawler ignores already-dead/removed targets.

## v9.33 — Guest XP fix
Guests now process kill events before monster cleanup, so shared PvM XP and loot arrive immediately.

## v9.34 — Monster damage balance (one-hit fix)
Found it: boss/special damage was level-scaled TWICE (mdmg() into hurtHero(), which scales again), so damage grew quadratically — a Lv22 boss hit a Lv20 hero for ~750 (335% of HP). All pre-scaled damage now goes through hurtHeroPre (24 sites + ability AoE + 8 fireball types + guest relay). Also: gentler late-game damage ease (1.45 -> 1.10 at Lv20+, HP ease unchanged), damage curve soft-caps past monster Lv30 (square-root growth, so huge sprees stay dangerous but can't delete a full-HP hero), and the generic special is mdmg x1.25+4 instead of mdmg+4+level. Monster identities unchanged: brutes/bosses still hit hardest, rats weakest.

## v9.35 — CON HP regen
+0.15 HP/s per Constitution point.

## v9.36 — WIS Magic regen, CHA spell cooldowns
Wisdom regens +0.1 Magic/s per point. Charisma reduces spell cooldowns 1.5% per point, capped at -30% (skills unchanged).

## v9.37 — Stat gap fixes
STR +0.05 Power regen/s/pt; DEX +0.4% dodge/pt (cap +8%); Grace -1.5% skill cooldown/pt (cap -30%) and move-speed cap raised; INT -1% spell Magic cost/pt (cap -20%); Luck +0.5% gear/rune/scroll/shard drop chance/pt; stat card text corrected.

## v9.38 — Critical audit fixes
Boss crash fix: Grave Titan, Ancient Treant, Phoenix, Glacier Dragon, Leviathan and Vampire Lord (boss ids 18-23) crashed the game when they spawned — the boss tune tables only covered ids up to 17. Tables extended, and boss HP/damage lookups can no longer crash on an untuned id. Those six bosses also had no boss AI (no slam/volley/enrage, bite suppressed) — they now fight like the other new-map bosses. Graveyard set-piece bosses and cracking graves no longer leak onto Ashen/Frozen/Sunken/Manor/Scar/Invasion maps — Graveyard only. Potion persistence: the autosave now saves potions and the potion bar/mixes (counts used to revert when the app closed), and trade, potion upgrade/sell, buying and drinking all save both potion stores. Guest rewards: online guests now earn weapon mastery (+5 on their own weapon kills) and the legendary weapon roll, armor mastery and the legendary armor roll, and potion drops on kills — all of which only the host got before. Guest coin piles also include coins the monster stole.

## v9.39 — Medium audit fixes
Guest weapon builds count online: elemental, shard-infusion and legendary-crit bonus damage is computed on the guest and rides in the hit (heal/coin procs apply at once; slow/stun/root/weak sync to the host). Off-hand hits use the off-hand weapon's own enchantments, element, infusion and legendary instead of the main hand's. Ability points now save together with spell/skill levels, so learning/resetting cannot dupe or lose points. The removed School Mastery can no longer eat a point. Boss pity timer persists between sessions. Selling/trading your last copy of a weapon/armor also clears its shard infusion, legendary binding and off-hand slot. Trade hardening: received potions/gear/coins are validated and clamped (real potion ids only, gear level/affixes/enchantments/set checked, coin cap), gear/scroll/potion bag caps block a trade like the rune cap, and both sides swap an ack before executing (with resends and a fallback for older clients) so a dropped message cannot leave one side traded and the other not; visual sync slows while a trade is open to leave relay headroom. The host broadcasts the room killing spree and guests adopt it for loot scaling. XP/kill credit requires being in the arena for host and guests alike. Raw shards can be sold from the SHARDS tab (100c, Unbound 250c). Warlord/Juggernaut runewords are reachable again through armor-piece rune stats (Defense/Vitality/Resistance/Agility), and armor-piece runes no longer grant Guard/Vitality/Warding/Evasion by accident. Auto-bought potions refund if they cannot be drunk. Invasion waves use real monsters instead of 13 invented names that fell back to zombies. Wild Dog packmates only spawn in the Dark Forest where Wild Dogs live, and unreachable Dark Forest spawn weights were removed.

## v9.40 — Balance/text audit fixes (final batch)
Every monster type now has a proper named special ability (no more "<name> SPECIAL" placeholders). Monster HP recalibrated: the model hero's gear factor is the real +5% per weapon level (was +10%), so late monsters are less tanky (~11% less HP at Lv20, ~20% at Lv40), and the HP/damage ease steps at Lv10/15/20 now ramp smoothly. New-map loot: gear/rune/scroll/shard drop chances are x1.75 on Ashen/Frozen/Sunken/Manor and x1.5 on The Scar (their monsters carry ~3x HP/XP), with sensible caps. Fast weapons: flat per-hit bonuses (stat, mastery, enchant/element/infusion riders, affixes) now scale with weapon cooldown against a 0.45s reference, so their DPS is roughly speed-neutral — slow weapons hit harder per swing, fast weapons no longer dominate on flat bonuses. Killing-spree loot caps raised (gear/scroll/rune/shard chances, rarity tier, gear level and rune rolls keep growing to ~250 kills; monster levels still uncapped). Armor text now says medium takes 70% Dex and heavy 40% Dex to AC. Missing text separators fixed throughout (run-together words in cards, rows and banners). Named armor pieces (Shadow/Assassin/Stalker/Dragonscale/Crown/Titan/Vortex and friends) now grant the small effects their descriptions promise. Weapon cards no longer promise thrown/versatile/reload/concealable, state the 220° melee sweep floor, and show estimated damage including stat + mastery. Tapping an empty potion-bar "+" slot opens the potion belt. AGILITY readout shows the real +0.3% speed / +0.6% dodge per level with caps. Stat cards show CHA spell damage, CON Power pool and WIS/CHA Magic pool. Scroll-combine, auto-buy and Glass infusion text corrected. Borrowed bosses announce the current map, and the Stone Colossus spawns on a valid spot of the current map. Over-cap rune saves keep equipped runes and warn instead of silently unequipping; buffs, potion cooldowns and combo reset between runs. All-maxed stat points convert to 100 coins, base potions can be sold, and potion drops with a full bag convert to coins. Some dead code removed.

## v9.41 — Scaling stat labels
Spell and skill cards and list rows now show what stat they scale with (e.g. "Scales: INT + CHA (higher full, lower half)", "Scales: CHA (healing)", "Scales: weapon stat (STR, Grace finesse, CHA channel)", or "Scales: ability level only"), audited against the actual cast/use code for all 101 spells and 119 skills.

## v9.42 — Healing scales with WIS
Radiant Mend, Renew and Mend Ally scale with WIS + CHA (higher full, lower half, like INT/CHA spell damage). Labels updated.

## v9.43 — 12 new spells + 12 new skills
Spells: Void Rift, Shard Storm, Hollow King's Grasp, Starfall, Blood Nova, Time Fracture, Phoenix Rebirth, Glacier Prison, Thorn Maze, Storm Crown, Oathbreaker, Glass Shatter. Skills: Titan Leap, Arrow Rain, Soul Cleave, Shadow Execution, Aegis Charge, Crimson Rush, Storm Dance, Earthshatter, Viper Dance, Phalanx Wall, Hunter's Volley, Void Step Strike. All with scaling labels.

## v9.44 — New spells/skills in runes
The 12 v9.43 spells and 12 skills are in the rune pools (Spell/Skill/Combo drops, forge reroll, fuse and Mythic rolls all draw from the full spell/skill lists), so runes can raise their levels like any other ability. Eight new runewords (Riftcaller, Shardfall, Hollow Crown, Star Oath, Phoenix Thorn, Frost Crown, Titan Wall, Viper Hunt) cover all 24 new abilities, three to a word.

## v9.45 — 12 more runewords
Ashfall, Winter's Grasp, Plaguebringer, Grave Tithe, Dawnbreaker, Thornward, Stormchaser, Trapmaster, Executioner, Mindreaver, Bulwark of Stars and Song of Ending join the runeword book (now 34), built from spell/skill/weapon/armor/element tokens no earlier word used.

## v9.46 — Veyra-inspired names everywhere
Display names renamed across the game to Veyra/shard/Hollow King themes: spells (Magic Missile -> Shardbolt, Fireball -> Emberfall), skills, weapons (Longsword -> Shardblade), armor, enchantments, potions (now draughts), classes (Warrior -> Hullguard, Mage -> Shardcaster, Cleric -> Lanternbearer, Paladin -> Oathkeeper, Druid -> Thornwarden, Ranger -> Scarstrider, Monk -> Glassfist, Bard -> Dirgesinger, Berserker -> Bloodbound), generic monsters, and menu tabs (SPELLBOOK / TECHNIQUES / BAZAAR / BARTER / COUNCIL). Display labels only — enum/internal names, saves, runes and trade are untouched.

## v9.47 — Rename leftovers
Messages now point to COUNCIL/BARTER/SATCHEL/FORGE/BAZAAR.

## v9.48 — Movement fix
Base move speed restored (v9.37 comment swallowed it, speed ~1). Speed floor, run start clears movement locks and spawns out of walls.

## v9.49 — Unequip refunds upgrade points free
Unequipping a weapon automatically resets its Weapon Upgrade Points back to the pool, free — no coins. Same for every armor piece (chest, shield/focus, helm, gloves, legs, boots, cloak): taking a piece off or swapping it for another refunds its Armor Upgrade Points. Manual RESET on the upgrade cards is labelled RESET FREE.
Selling a weapon/armor piece also refunds its spent upgrade points free (gear has no discard button; trading away the last copy refunds too).

## v9.50 — Spree spawns more monsters
In PvM/FFA, every +10 killing-spree kills raises the monster cap by 1 (spree kills / 10, uncapped like spree monster levels, added past the old hard cap). Chat and a float note announce each cap rise with the new total. Online the host's spree drives spawning; guests adopt it and see the same cap. Dying resets the spree and the cap with it (monsters already up stay until killed).

## v9.51 — No weapon glow / move popups
Removed upgraded/enchanted weapon glow and COMBO/special-move/legendary-proc popup text. Damage numbers and announcements stay.

## v9.52 — Stuck rescue
Once a second, a player or monster in a wall, outside the walls or outside the map is put back on open floor (nearest valid open spot; shallow clips just slide free). Hero rescued on their own phone, monsters by host/solo. Dash/leap and wall-passing monsters (burrow, faded ghost, bat form, hidden) are not interrupted.

## v9.53 — Refund overreach fix
Upgrade points refund only when a weapon leaves both hands, armor leaves its slot, or the last copy is sold/traded. Main-to-off-hand swaps and spare-copy sales keep points.

## v9.54 — Off-hand promotion
Unequipping your main weapon while dual-wielding promotes the off-hand weapon to main hand (its upgrade points stay), clears the off-hand, and refunds the unequipped weapon's points free.

## v9.55 — Outfit colours tint the class art
The clothes/trim colours picked at creation (or later) now tint the painted hero sprite in the arena, not just the old drawn figure: a subtle per-channel shift from the class default colours, main stronger than trim. Picking the class defaults leaves the art exactly as painted. The outfit screen previews the tinted sprite, and other players' colours show online too.

## v9.56 — Ambient music per map
Every arena now has its own synthesized 32s ambient loop instead of the graveyard track everywhere: Dark Forest (low strings, owl hoots), Ashen Wastes (drone, ember crackle, rumble), Frozen Hollow (glassy chimes), Sunken Ruins (deep watery pads, droplets), Haunted Manor (music-box minor), The Scar (dissonant shard hum, glass pings). Music switches when the map changes; Invasion maps borrow the closest themed loop. Wind ambience unchanged.

## v9.57 — Invasion map music
The six Invasion maps no longer borrow PvM themes — each has its own synthesized 32s defense loop: Bastion Siege (war drums, horn calls), Crossroads Citadel (four bell tolls, heartbeat drum), Frostpeak Pass (icy chimes, wind, slow drum), Sunken Temple (tribal drums, watery pads, droplets), Volcanic Foundry (anvil hammers, bellows, ember crackle), Moonlit Sanctum (elven harp arpeggio, soft pulse). Music switches when the map changes, same as v9.56.

## v9.58 — Music follows the map
Periodic check re-asserts the current arena's track every 2s; no map-change path can leave the graveyard loop playing elsewhere.

## v9.59 — Scenery decor removed
The extra rocks/trees/crystals/scenery layer is gone from every map for lag: Graveyard scenery props, set pieces, painted room features and floor scatter (grass, flowers, mushrooms, rubble, fireflies, bones, dead trees, mist); Dark Forest trees/props, boss landmarks and wisps; Ashen/Frozen/Sunken/Scar painted decor and Manor furniture; biome atmosphere particles. Painted floors, real walls (border, cobble, Manor walls, arena pillars, Invasion terrain), functional graves, and the Invasion core/gates stay. Decor collision removed with it — prop tiles, set-piece tiles, tombstones and landmark cores are open floor, no invisible walls; NewMaps walls/pillars still block.

## v9.60 — Scenery cleanup
Removed the dead SCENERY FULL/LITE pause-menu button and its saved setting (it toggled nothing after v9.59), and the game no longer generates the unused scenery prop list at startup.

## v9.61 — Transformation forms
New transformation spells (Shard Golem, Hollow Wraith, Dragon) and skills (Dire Wolf, Scar Bear, Vampire) turn the hero into the creature (painted monster sprite) for a time, with form speed/HP/damage-reduction/hit bonuses, wraith phasing, vampire life-drink, wolf crits and a dragon burning aura, then revert. Polymorph's chicken now takes +50% damage. New abilities are appended to the enums, so runes include them.

## v9.62 — Forms visible online
Transformation forms are broadcast in the existing "ov" owner-visuals channel as "fm": [form code, whole seconds left] (kit bear/wolf toggles send 0 seconds and last until absent), so other players see the creature sprite and it reverts on expiry; older clients ignore the unknown key. Kit Bear/Wolf forms now wear the bear/wolf sprites locally too.

## v9.63 — Organize sigils
SIGILS (enchantments) tab gains an ORGANIZE button: identical sigils are grouped together in the bag with ready 3-of-a-kind triples first, glowing and badged "★ TRIPLE 3→1" (button shows ★ ORGANIZE ×N when triples are ready); a new TRIPLES sort keeps that order. The combine picker lists sigils in the same organized order with ★ and stack counts, and has its own ORGANIZE button.

## v9.64 — Sparse props back, low count
Some rocks/trees/props return at a low count after the v9.59 scenery removal for lag: exactly 10 precomputed painted props per arena map (all 13 maps, Invasion included), themed per map (dead trees/graves in the Graveyard, pines/bushes in the Dark Forest, crystals in Frozen Hollow/The Scar, pillars/ruins in Sunken Ruins, banners in the Manor/Bastion, and so on). No per-tile scatter, no particles, no startup generation, viewport-culled. Props are solid, matching the drawn prop's base footprint: players and monsters are blocked like walls, spawns avoid prop tiles, and the stuck rescue still rescues anyone inside a prop. Props whose base tile is already solid (walls/Manor rooms/Invasion terrain) are dropped so none sit inside a wall.

## v9.65 — Visible, larger props
Only tall visible prop kinds (flat ground marks excluded — they blocked
movement but read as invisible), art larger (200/140) and brighter
(1.9x + offset), ground shadows, code-drawn fallback, collision
footprint scaled to match.

## v9.66 — Props away from walls, no overlap
Sparse props are relocated to the nearest open tile with at least 180px
clearance from any wall/border and 320px from every other prop, so the
larger art never overlaps walls or other props; cramped maps relax the
clearance stepwise instead of dropping props. Still 10 solid props/map.

## v9.67 — No props on Invasion maps
Sparse props removed from the 6 Invasion maps (Bastion Siege, Crossroads
Citadel, Frostpeak Pass, Sunken Temple, Volcanic Foundry, Moonlit
Sanctum) — no prop art and no prop collision there. The 7 PvM maps keep
their 10 solid, larger, wall-clear props each.

## v9.68 — One form at a time, death clears form
Casting a Thornwarden kit form (Thorn Bear / Shard-Wolf) now clears any
timed transformation (Dragon, Shard Golem, etc.) instead of stacking both
forms' stats — one creature shape at a time in either cast order, matching
how timed forms already cleared kit form. Death also clears the form
(timed or kit), so you respawn human and a dead Dragon's burning aura stops.

## v9.69 — XP requirement doubles every 20 levels
Leveling slows down as heroes climb: XP to reach the next level is now
level x 3,000 x 2^floor((level - 1) / 20). Levels 1-20 use the old cost,
21-40 cost double, 41-60 cost 4x, 61-80 cost 8x, and so on (for example,
Lv20->21 is 60,000 XP, Lv21->22 is 126,000, Lv40->41 is 240,000, and
Lv41->42 is 492,000). Existing heroes keep their level and banked XP; the
HUD progress bar/text uses the new requirement immediately.

## v9.71 — Monsters scale in every stat
Matthew hit a 1000 killing spree and got bored: attack capped past Lv20,
AC gains cancelled out, damage square-rooted past Lv30. Now every monster
stat grows per level past Lv5 (Lv1-5 unchanged, early game stays easy),
all capped so extreme levels stay dangerous, not impossible: HP and
damage +1% per level (cap +100%), accuracy +1 per 5 levels (cap +10),
armor class +1 per 6 levels (cap +8), move speed +0.6% per level
(cap +60%), attack rate up to ~50% faster, bites crit on 19/18/17/16
as levels rise (x1.5 damage, CRIT! popup), toughness cuts damage taken
up to 40%, HP regen up to 1% max HP/s, and magic defense grows too
(cap 24 -> 30). Enemy spell accuracy now uses the full scaled attack.
Example Shard Crawler: Lv20 HP95 dmg16 atk+13 AC15; Lv50 HP329 dmg44
atk+23 AC23; Lv100 HP1321 dmg85 atk+24 AC29, crits on 16+, 38% damage
cut, 0.95%/s regen. A 1000 spree (+200 monster levels) is lethal again.

## v9.70 — Forge artifacts
Raw shards can now forge named artifacts in MENU > ARMORY > ARTIFACT:
one artifact weapon and one artifact armor for each of the 20 shard
affinities (40 total, e.g. Pyreheart, Blade of the First Ember and
the Aegis of the Fallen Star). Forging costs 3 matching shards plus
1,000 coins; Unbound shards count for any affinity and matching
shards are spent first. You can own many artifacts but attune only
one artifact weapon and one artifact armor at a time (a first forge
auto-attunes into an empty slot). An attuned artifact gives its
affinity's infusion effect at double strength and stacks with a
normal shard infusion. Artifacts are permanent, saved with your
hero, and are not tradable.

## v9.72 — Six new maps
Six new PvM/PvP/FFA arenas join the map vote (13 PvM maps now; the vote
card uses a denser button grid so all 13 fit): The Hull (the survivors'
ship-hull base on the Rimward Shelf — warm wood deck, bulkheads and mess
tables; shard crawlers, scrap hounds and cultists), Crystal Caverns
(glowing shard caves; crystal crawlers and hounds), Blood Mire (poison
swamp of red pools; plague bearers, swamp lurkers and a vampire), Sky
Ruins (floating islands and broken colonnades; grave crows, gargoyles
and a nightmare unicorn), Ember Depths (lava caves beneath the Scar;
ember imps, cinder hounds and magma brutes), and Frost King's Tomb
(undead ice crypt; skeletons, ice wraiths and a frost giant). Each map
has its own painted floor (tinted variants of existing floor art with
themed overlays), its own synthesized 32-second music loop (ship hum
and creaks, glassy chimes, swamp frogs, airy harp, forge rumble, cold
choir and bells), 10 solid themed props, mirror-symmetric obstacle
layouts, a themed monster roster borrowed Scar-style so no existing
map loses its monsters, and a themed boss pool from existing bosses
(e.g. Mire Hydra / Fungal Colossus / Vampire Lord in the Mire; Rime
Queen / Glacier Dragon / Lich in the Tomb). New-map loot matches the
other new maps (1.75x). Map ordinals are append-only, so saves and
votes stay valid; an older client in a room that votes a new map falls
back to the Graveyard instead of crashing (update to play the new maps
together). The Hull is a fighting arena with a hub feel — no NPC crew
yet.

## v9.73 — The Hull is the starting map
The game now starts on The Hull instead of the Graveyard: new heroes
enter the arena on the Hull deck (its floor, obstacle grids, solid
props and ship-hum music from the first frame), switching back to a
PvM/PvP/FFA mode from Invasion lands on The Hull, and unknown or
empty map fallbacks resolve to The Hull. Map votes still move you
anywhere, and a voted map stays until the next vote or mode switch.

## v9.74 — Gear organized by rarity
Owned weapons and armor are now organized by rarity everywhere they are
listed: Satchel BLADES and ARMOR tabs, and the Armory Forge/Enchant
lists. Legendary gear sits at the top, then Epic, Rare, Uncommon and
Common; inside each rarity group equipped copies come first, then
higher forge level and more rolled affixes. The Satchel header notes
"by rarity". (Trade's gear picker already sorted this way; shop/crate
catalogs have no rolled rarity, so they keep their catalog order.)

## v9.75 — Runes organized by rarity
Runes are now organized by rarity everywhere they are listed, like gear
in v9.74: the Satchel RUNES tab (its default sort is now labelled
"RARITY ↓"), the Armory rune bag and Rune Forge lists (previously raw
acquisition order), and the trade ADD RUNE picker (previously total
bonus only, which could sink a Mythic). Mythic runes sit at the top,
then Legendary, Epic, Rare, Uncommon and Common; inside each rarity
group equipped runes come first, then more slots (a 5-slot rune leads
its group), then higher total bonus. The Satchel header notes
"by rarity". Display order only — the saved rune list is untouched.

## v9.76 — Salvage + craft gear
Weapons and armor can now be salvaged for materials and new gear
crafted to order. Salvage any unequipped copy from its gear card
(Satchel, or Armory FORGE) with an arm-to-confirm SALVAGE button —
equipped gear must be unequipped first, and like selling, upgrade
points refund free when the last copy of a kind goes. Yield is Shard
Dust by rarity (Common 2, Uncommon 4, Rare 7, Epic 12, Legendary 20)
plus 1 per 2 forge levels, 1 per affix, 2 per enchantment and 4 for a
named-set piece; Rare-or-better also gives Essence (Rare 1, Epic 2,
Legendary 3, +1 per 5 forge levels). Materials persist in the save.

New MENU > ARMORY > CRAFT tab lists every weapon kind and armor slot
piece. Pick one and craft at three grades — rarity rolls by grade,
with affixes for that rarity and a forge level near half your hero
level: STANDARD (8 dust + half the item's price in coins; Common 60%,
Uncommon 30%, Rare 9%, Epic 1%), FINE (20 dust + 2 essence + full
price; Uncommon 40%, Rare 40%, Epic 17%, Legendary 3%), MASTERWORK
(45 dust + 8 essence + double price; Rare 30%, Epic 45%, Legendary
25%). Crafting respects the 100-piece weapon/armor bag caps.

## v9.77 — Salvage loop fix
Shop-bought weapon/armor copies are now marked with the price paid
(saved with the copy, and the marker travels through trade). A
shop-bought copy salvages for no Shard Dust and resells for no more
than it cost, closing the buy-cheap/salvage/craft loop; dropped,
crafted and crate gear keep the full v9.76 salvage yield and sell
value. Gear and FORGE cards say when a copy is shop-bought. Salvaging
the last copy of a kind that carries a shard infusion and/or a
legendary binding now warns on the card, and the confirm button
names what will be lost (SALVAGE? LOSES INFUSION / LEGENDARY)
instead of silently wiping it.

## v9.79 — Dirgesinger spells work on allies
The Bard's supportive kit now reaches the party online. Songs
(Song of the Tide / Redhold / the Hull) and Oath Countersong
already buffed nearby allies; now Lantern Inspiration heals the
Bard and every hurt friendly player within song range (675, the
Bard's 1.5x party range), and Starfall Crescendo gives nearby
allies the same +% spell damage it gives the Bard, for its full
duration, through the same party-aura sync as the songs. Inspire
can be cast when only an ally is hurt. Solo play is unchanged,
and older clients simply ignore the new effects.

## v9.80 — World boss audit fixes
Healer contribution now credits HP that actually landed (the healed
ally's phone reports it; Mend Ally / Lantern Inspiration no longer
credit the full cast on a nearly-full ally), and only once the boss
has been damaged — no farming credit before the fight starts. Kit
heals count too: Inspire's self-heal, Lay on Hands and other kit
heals, Druid HoTs, song regen and kit leech/hit-heals. The six
periodic-shield world bosses (Hollow King, Crystal Colossus, Grave
Sovereign, Cinder Maw, Drowned God, Manor Devourer) now actually
raise their shields, and the Frost King's Ice Shield reforms after
it breaks. Songs, Starfall Crescendo and party auras no longer buff
enemies in FFA/PvP. Guests see their real contribution % (host syncs
the table every 2s), late joiners learn the active boss and their
healing counts, and if the host leaves the contribution table is
preserved for the new host. A world boss that takes no damage for
5 minutes despawns and the ~15-minute spawn timer resumes, instead
of one ignored boss blocking all future world bosses.

## v9.81 — Map-matched props, properly sized
The sparse prop layer (10 solid props per PvM map, none on Invasion)
now uses 39 new painted props made for each map — three per map:
gothic tombs/dead tree/lantern in the Graveyard, pine/moss boulder/
mushrooms in the Dark Forest, charred tree/ash spire/ember crystal
in the Ashen Wastes, ice spire/snow pine/frozen boulder in Frozen
Hollow, coral pillar/drowned statue/shells in Sunken Ruins, clock/
haunted armor/candelabra in the Manor, shard/crater rock/ribcage
in The Scar, mast/cargo/engine pillar in The Hull, crystal cluster/
geode/pillars in Crystal Caverns, cypress/blood reeds/idol in Blood
Mire, marble pillar/floating ruin/banner in Sky Ruins, lava spire/
anvil/ember crystal in Ember Depths, sarcophagus/frost grave/frozen
statue in Frost King's Tomb. Each prop has its own assigned height
(trees, pillars and masts tall at ~270px; boulders, shells and
anvils low and wide at ~200-220px), repeats are flipped and lightly
rescaled, and the solid footprint is derived from each sprite's
real content width so collision matches the drawn base. Wall
clearance and prop spacing were widened for the larger art.

## v9.82 — Prop art covers its collision exactly
Prop collision is now an ellipse footprint whose width is exactly
each sprite's measured drawn base width (alpha in the bottom band
of all 39 prop sprites) and whose height is 0.42x that width. The
ground shadow is that exact ellipse, the art base is centred on it
(per-sprite base-centre offsets, flip-aware) with the base bottom
on its south edge, and movement collides with the ellipse itself
instead of coarse 60px blocked tiles — so nothing invisible blocks
you and no drawn base is walk-through. Props are drawn lower than
v9.81 as a result (base bottom moved from the footprint centre to
its south edge). Placement, count and sizing are unchanged; no
props on Invasion maps.

## v9.83 — Props are cover, pathing and depth fixed
Prop footprints now block shots and sight: bolts, fireballs, gun
bullets, skill/mystic/summon shots and homing shots burst on a prop,
line-of-sight and bite/aggro checks stop at the footprint ellipse,
so a tree is real cover (kit shots already behaved this way).
Monsters path around props — chase sliding, sidesteps and the
short-range BFS all test the footprint, instead of grinding into
the art. Prop art is depth-sorted with bodies by feet: monsters and
the hero behind a tall prop are hidden by it, bodies in front draw
over it, shadows stay on the ground, and the culling margin covers
tall art so props no longer pop in at the bottom of the screen.
Spawns (random, room-balanced, Dark Forest pool) avoid footprints,
stuck rescue sees them, and Blink (plus shoves and leap landings)
stops at props instead of crossing them. Alignment, placement,
count and sizing are unchanged; no props on Invasion maps.

## v9.84 — Graphics for every spell and skill, existing FX upgraded
Every one of the 250 abilities (116 spells, 134 skills) now has a
distinct cast signature. The 199 active abilities draw a layered
motif at the caster — flames, snowflake shards, lightning spokes,
sun rays, necrotic wisps, venom bubbles, arcane rune diamonds, a
void spiral, thorn petals, glass shards, earth chunks, slash arcs,
musical notes, arrowheads, chi orbs, blood droplets, oath crosses,
shadow crescents, clock ticks or a star polygon, by school or class
— with point count, rotation and spark pattern seeded by the ability
name, so no two look quite alike. Targeted abilities also mark the
target with a smaller signature and a beam. The 51 passives breathe
a few themed motes around you, one passive at a time. Existing
effects were upgraded too: every live effect sheds themed sparks,
particles and glow sparks gained soft halos with white hearts, and
the v9.43 abilities' name popups are gone — the signature graphic
replaces them. Everything runs through the existing capped pools
(48 effects, 360 pooled sparks), signatures ride the normal visual
sync so other players see them, and older clients simply skip the
new effect type.


## v9.85 — Magic damage up
Weapons had pulled way ahead of spells (mastery, combos, elemental, dual wield,
infusion, artifacts) while the spell damage boost sat at x1.0 since v8.41.
Damaging spells now use a level-ramped boost: x1.32 at Lv1, x1.40 Lv5, x1.50
Lv10, x1.70 Lv20, x1.90 Lv40, capped x2.20 at Lv70+. INT/CHA scaling is
stronger too (spell stat bonus cap +7 -> +9 at 5/5, unchanged early), and
summons deal x1.30 (was x1.12). Spell cards show damage at your hero level.
Monster HP is up too: regular monsters x3, bosses x2, world bosses x1.5.


## v9.86 — Spell & skill DPS balance audit
All 116 spells and 134 skills were modelled at Lv20 (cooldown, Magic/Power
cost, AoE single vs 3-target, DoTs, summons) against weapon DPS and the v9.85
monster HP (regular x3, bosses x2). Outliers retuned, cards match:
- Spells up: long-cooldown ultimates (Fallen Star, Void Maw, Void Rift, Shard
  Storm, Starfall x1.8; Time Fracture x2.0; Storm Crown x1.7; Glacier Prison
  and Phoenix nova x1.6), Emberfall x1.4, Rimeburst x1.5, Stormlash x1.3,
  Scar Tremor x1.8, Oath Smite x1.3, Star Halo x2.0, Lantern Aura and Rebuke
  x1.6, Covenant Hex x1.5, Ember Soul x1.5, Glasswall/Thunder Oath/Rime Spear/
  Grave Cage/Dawnburst/Oath Hammer/Oathbreaker/Noxious direct x1.2-1.3,
  Hollow King's Grasp x1.5, Blood Nova x1.4, Thorn Maze x1.3, Golem/Wraith
  form riders x1.4/x1.3. Venom Shard and Sinking Mire Cloud got their missing
  cooldowns (5s/7s).
- Spells down: Shardbolt x0.75 (was 1.7x weapon DPS), Grave Burst corpse
  fraction x0.7 (it double-dipped the tripled monster HP), Covenant Frenzy
  rider x0.75, Hallow the Scar and Starbeam x0.9, Shard-Wolf Pack x0.9,
  Ash Wither x0.85.
- Skills up (they never got the v9.85 spell boost): flat and v9.43 skills
  x1.3-2.0 (Hull Hook, Scar Slam, Thorn Trap, Hull Shield Bash, Shard Fan,
  Glass Fan, Titan Leap, Arrow Rain, Storm Dance, Earthshatter, Aegis Charge
  and friends), weapon-swing bonuses raised (Whirlwind, Scar Leap, Hollow
  Execution, Hull Cleave, Shard Shot), form riders Golem/Wraith up.
- Skills down: Scar Rage rider x0.7, Shard Sentry x0.7, Glass Flurry x0.8,
  Mire Strike/Venom Blades poison x0.7, Viper Dance x0.8, Dire Wolf/Vampire
  riders x0.8/x0.9, Shard Caltrops x0.9, Shard Sunder debuff trimmed
  (-5 AC permanent -> -3, shorter).
- Kit abilities: Glassblade Dance x0.35, Glass Note x0.5, Covenant Mockery
  x0.55, Shard Dissonance x0.72, Mire Swarm x0.68, Wolf Rake DoT x0.8,
  Oath Shield x0.85; Ranger traps x2.5-3.0, Shard Burst x1.9, Grave Splitter
  x1.7, Ash Axes x1.5, Scar Reckless Leap x1.4, Thorn Palm x1.35, Gallowglass
  Roots x1.35, Thorn Swipe x1.3, Hollow Thirst x1.25. Stacking trimmed:
  Oath Judgment/Scar Mark vulnerability x0.6, Starfall Crescendo x0.5,
  companion passives/buffs x0.5-0.6, healing passives x0.5 and Druid HoTs x0.55.


## v9.87 — Quests
New MENU > QUESTS contract board: 3 daily + 2 weekly quests, regenerated
from the date so the board is the same all day/week. Objectives: slay
monsters (anywhere or on a named map), pick up raw shards or coins,
scout/visit maps, slay bosses, and a weekly Kingslayer world-boss
contract in the rotation. Accept up to 5 at once, abandon with a
confirm tap, progress tracks solo and online (host and guests both
count shared PvM kills), and a tracker under the vitals plate shows
your active quests with progress bars. Rewards claim themselves on
completion — coins, XP, raw shards, Essence, Shard Dust and forced
gear drops on the bigger contracts — scaled with hero level.
Unfinished contracts expire when their day/week rolls over.

## v9.88 — Pets
26 pets, two themed to each PvM map (Bone Pup and Grave Bat in the
Graveyard through Frost Dragon Whelp and Snow Owl in the Frost
King's Tomb), each with painted art and a rarity (Common to
Legendary). MENU > PETS lists them all: Common/Rare pets can be
bought with coins, every pet can drop from monsters on its home map
(0.5% regular, 10% boss, 30% world boss, bosses favour the rarer
pet), and quest completions can award one (15% daily, 40% weekly).
Duplicates convert to Essence and pet XP. The equipped pet follows
you, earns XP from kills and levels to 20. Pet stats are 75% of
yours — HP from your max HP, damage from your weapon/level/stats,
defense from your AC — all scaling as you and the pet level; pets
can be bitten, go down for 20s, and regenerate. Each pet has 5
skills/spells auto-cast by an AI rotation (heals when you are hurt,
area spells on packs, chains, stuns, executes, ultimates on
bosses), unlocking at pet Lv1/5/10/15/20 with their own cooldowns.
Other players see your pet online.
Each pet also has its own stat profile by type — Tank, Bruiser,
Fast, Caster, Healer, Sniper, Assassin or Guardian — trading HP,
damage, defense, speed and cooldowns around that 75% baseline
(tanks are tougher and weaker, snipers fragile and hard-hitting,
fast pets cast more often), shown in MENU > PETS.

## v9.89 — More Pets
26 more pets, 52 total — four themed to each PvM map. New: Crypt
Spider, Ghost Ferret, Briar Boar, Moon Moth, Cinder Scorpion, Smoke
Serpent, Ice Penguin, Glacier Yak Calf, Pearl Octopus, Lantern Eel,
Clockwork Mouse, Gargoyle Pup, Crater Lizard, Star Shardling, Bilge
Rat, Rope Monkey, Quartz Bunny, Prism Moth, Thorn Turtle, Leech
Whelp, Zephyr Hawk, Thunder Foal, Cinder Bat, Forge Golem Mini,
Tomb Yeti Cub and Aurora Fox. Each has painted art, a rarity, its
own type stat profile at 75% of the owner, and 5 auto-cast
skills/spells unlocking at pet Lv1/5/10/15/20. Common/Rare pets can
be bought in MENU > PETS; all can drop on their home map or come
from quest rewards.

## v9.90 — Endless Random Quests
The daily/weekly quest board is gone. MENU > QUESTS now has 3 quest
slots that are always filled with random quests and always tracked —
no accepting, no expiry. Finish a quest and its reward claims itself
and a brand-new random quest immediately takes that slot; abandon a
quest (tap ABANDON twice) and it rerolls into a new random quest the
same way. Quests are kill / collect shards or coins / scout or visit
maps / slay bosses / world boss contracts with varied targets, never
duplicated across the three slots, rewards scaling with hero level.
Quests accepted under the old board migrate into the slots with their
progress and refill as random quests when they finish or expire.

## v9.91 — Quest & Pet Audit Fixes
- Pets in PvP/FFA are fair now: heal/shield spells never cast in PvP or
  FFA, while damage pets fight monsters in FFA (never players, never
  in PvP) instead of idling.
- Swapping pets preserves each pet's own HP, downed timer and skill
  cooldowns (persisted across relaunch) — no swap ult spam, and a
  newly bought pet never spawns already downed.
- Pet power is capped around the 75%-of-owner baseline: rarity,
  profile, pet level and power no longer stack past the owner
  (HP ≤95% of owner, basic hit ≤90% of the owner estimate, AC ≤95%,
  heal ult ≤18% of max HP).
- Explore quests can't be vote-hopped: a map only counts after
  staying 45 seconds and slaying 5 monsters there, and explore
  rewards are trimmed.
- The world-boss timer is a persisted deadline: it counts down in
  every mode and across closing the app, holding due until you enter
  a PvM arena instead of resetting every session.
- Invasion/PvP kills no longer eat PvM boss pity, and world-boss
  kills now give Kill/Boss quest progress and pet XP.

## v9.92 — Corruption
Gathering raw shards raises Corruption 0–20 (boss shards worse, world-boss
shards worst, hoarding 10+ whispers every minute; infusing may nudge it,
forging artifacts marks you). Thresholds grant warping traits, benefit and
cost: 5 Whispers (+10% damage; healing -10%, prices +5%), 10 Marked (+20%
damage, +5% speed, violet aura and eyes; healing -20%, prices +15%),
15 Claimed (+35% damage, +8% speed, 2% lifesteal; healing -35%, prices
+30%, the Hollow King hunts you), 20 Lost (+50% damage, +12% speed, 4%
lifesteal; healing -50%, prices +50%, hunts twice as often). HUD pill and
MENU > CORRUPT show the meter and traits; other players see your aura.
Cleanse it slowly: Lanternbearer rite (-3, coins + Essence), destroy a raw
shard (-1, in CORRUPT or ARMORY > SHARDS; stripping an infusion counts),
finish quests (-1), slay a world boss (-2), or buy and drink a Lantern
Draught (-2). Corruption and draughts persist.

## v9.93 — The Shard Trader
Vesskar, the Shard Trader, opens in MENU > TRADER (12th tab): trade raw
shards for 25 Shard Dust (1◆), 350 coins (2◆), 3 Essence (2◆), a Lantern
Draught (1◆), a boss-tier gear drop (3◆), a random unowned pet — Epic and
Legendary included (4◆), two great gear drops (5◆), or the King's Hoard
(10◆: 3 great gear drops, a pet, 5 Essence, 50 Dust). Rates beat selling,
but every trade boosts Corruption (+1 small, +2 gear/pet, +3 hoard),
itemised on each offer; tap twice to deal. He spends your most plentiful
affinity first and saves Unbound shards for last.

## v9.94 — Corrupted shard-carriers
A regular monster's shard drop is now rolled when it spawns (same chance:
~1% base, spree/Luck/map loot included). If it will drop a shard, the shard
has already warped it into a CORRUPTED carrier: HP x2.5, damage x1.75,
+3 attack, +3 AC, +2 magic defense, 15% faster, attacks ~33% faster, takes
20% less damage — with a pulsing violet aura, an orbiting shard in its
affinity colour, a ☠ CORRUPTED name and violet HP bar, and a chat warning
when one prowls nearby. Killing it guarantees the shard (and double XP and
coins). Bosses are never carriers; they keep their ~35% on-death roll.
Guests see carriers too (affinity synced from the host).
Regular monsters also fight in 8 styles by type — Brute (slam), Skirmisher
(darting strike, in-and-out), Caster (triple bolt, kites), Sniper (aimed
shot, keeps long range), Assassin (orbits, shadowsteps behind you),
Guardian (wards/heals allies, stays near the wounded), Swarm (pack frenzy
haste), Trickster (illusion decoy, blinds/slows) — layered over each
monster's named ability and spells/skills, and shown in its name label.
Monster spells/skills get the really-cool treatment too: layered rotating
signatures with themed sparks, ground rings and beams to the hero on every
monster cast (named ability, spells, skills and style abilities; bigger for
bosses and corrupted carriers), plus haloed projectiles with long tapering
trails, orbiting sparks and glowing arrow trails.

## v9.95 — The Vault
MENU > VAULT (13th tab) stores up to 100 items — gear copies, runes,
enchantment scrolls, raw shards and potions (Mixed Elixirs and Lantern
Draughts included). Every single item takes one slot, stackables
included; grouped rows deposit or withdraw one per tap, or ten with the
x10 button. DEPOSIT / WITHDRAW modes with ALL / GEAR / RUNES / SCROLLS /
SHARDS / POTIONS filters. Equipped gear and runes must be unequipped
first, and withdrawing respects every bag cap (weapon/armor, rune,
scroll and potion bags). Stored copies keep rarity, affixes, Blacksmith
level, enchantments, set and shop cost exactly, and the vault persists
with the character. Stored shards are not carried, so they do not feed
the hoarding Corruption roll; taking your own shard back out is not
gathering and never rolls Corruption.

## v9.96 — Shardfall Storm
Every 1-3 minutes in PvM/FFA arena the sky darkens for 3 seconds —
violet shard-rain, lightning, a SHARDFALL STORM banner — and 1-3 raw
shards blast down onto the map near you, each with a telegraph ring,
a falling crystal with a glowing trail, and a blast crater with
glowing cracks and a light pillar. Each fallen shard is guarded by
3 formidable Shard Guardians (Obsidian Golem, Gargoyle, Crystal
Crawler at your level +3: HP x4, damage x1.6, +4 attack/AC, takes
25% less damage, triple XP/coins) wearing an affinity aura with
orbiting crystals and a ◆ SHARD GUARDIAN name. Online the host rolls
the storm and spawns the guardians (mirrored to guests); every player
gets their own fallen shard to pick up, and gathering it rolls
Corruption like a boss shard.

## v9.97 — monsters move twice as fast
Every monster's movement speed is doubled: regular monsters, bosses,
world bosses, Shard Guardians, Hollow hunters, corrupted shard-carriers
and Invasion marchers (all through the central monster-speed function,
so level/corrupted/guardian multipliers stack on top as before), plus
the special movement paths that bypass it — burrowing/tunnelling, the
tomb beetle's roll, Great Witch/Necromancer/Lich King/Shadow Twin
kiting, Storm Wyrm and Sky Tyrant orbits, and the polymorph chicken.
Rooted/stationary bosses (Thornmaw, Spectral Serpent, Void Horror)
stay rooted. Player and pet speed are unchanged.

## v9.98 — UI overhaul: two-row menu, quest/corruption/vault tabs
The quest tracker bubble and corruption pill are gone from the HUD
(quests and Corruption live in the menu now; the corruption aura on
the hero stays). The 13 menu tabs move into two roomy rows (7 + 6)
with full labels, per-tab accent colours, glyphs and accent
underlines, and all menu content shifts down to fit. The QUESTS tab
is now a gilded quest board: banner, three big contract cards with
kind medallions (kill / shard / coin / explore / boss / world boss),
reward lines, glossy progress bars with counts and reroll buttons.
The CORRUPT tab is a violet shrine: banner with stage and balances,
a 20-segment corruption meter with threshold notches, stat chips
(damage / healing / prices / speed / lifesteal / the hunt), the four
warping traits as 2x2 cards showing ACTIVE or how far to go, and the
four cleansing actions in one row. The VAULT tab gets a gilded
banner with a capacity bar, big DEPOSIT / WITHDRAW pills, accented
kind filters, kind medallions on every row and a proper empty state.

## v9.99 — summons and Shard-Wolf Pack buffed
Summons were not keeping up after spell damage, monster HP and monster
speed all went up: they hit soft, died fast and could not catch
anything. Summon damage now shares the level-ramped spell boost
(x1.32 at Lv1 to x1.70 at Lv20, cap x2.20) instead of the old flat
x1.30, in PvP too. Skeletons get roughly double HP (Lv20 warrior
58 -> 136, archer 30 -> 84, mage 28 -> 80 before summon-power and
class multipliers), +3 AC, +3 attack, a little more damage, faster
attacks, much faster movement (150-170 -> 340-365), longer range,
a wider leash/aggro and a bigger warrior taunt. Shard-Wolf Pack now
calls 3-5 wolves (was 2-4) for longer (Lv20 25s -> 32s), with HP
82 -> 154, AC 19 -> 22, +2 attack, faster bites and speed
270 -> 445 so the pack actually reaches doubled-speed monsters;
the wolf card now shows the real scaled HP and damage. The Ranger
companion (same wolf speed) gets more HP, AC, attack and bite
damage on a faster bite. Charm lasts longer and hits harder, Mirror
Images take more hits and taunt wider, and the Shard Sentry shoots
harder and faster (Lv20 10 dmg/1.0s -> 16 dmg/0.75s) with more
HP/AC and longer range.
Weak flat-value gaps elsewhere got the same treatment: Poison Cloud,
Decay Aura and Plague ticks, Bone Armor shards, Soul Harvest, Renew,
Holy Nova/Halo/Sanctuary healing, Barrier/Cleanse/Fortify/Spirit Ward
soaks, Bless's mage bonus, Haste, Blink and Mana Shield; Blade
Flurry, War Cry, Poison Blade, Leap splash, Counterattack, Battle
Shout, Ambush, Sunder, Berserker and Napalm riders; Toughness,
Vampiric Strikes, Thick Hide and Regeneration passives; transformation
form HP/damage (Dragon aura and Vampire heal included); and kit thorns,
Bear Form HP, Mend Shard-Wolf and regen. Percent-based abilities that
were already keeping up were left alone.

## v10.00 — quest board: daily and weekly slots
The info line under the QUEST BOARD banner is deleted (the title
centres in the banner instead). The daily and weekly quests return
as new slots in the same list, alongside the endless random ones:
3 RANDOM + 3 DAILY + 2 WEEKLY = 8 quest slots, all always filled,
always tracked and progressing at the same time, in a scrollable
board with RANDOM/DAILY/WEEKLY slot labels. Random quests work as
before — finish or abandon one and a new random quest takes its
place at once. Daily/weekly quests are the same deterministic
contracts for every phone (kill/collect/scout/boss dailies; big
kill, Kingslayer, Trophy Wall or Chart the Shardfall weeklies):
finishing one claims its reward and the slot stays DONE until the
day/week rolls over, then the new period's quest takes the slot.
Daily/weekly slots cannot be rerolled by abandoning. Existing
saves keep their 3 random quests and progress exactly, with the
daily/weekly slots appended. The Pets tab also drops its
"Pets n/52" count text (subtitle and tab label). The Corruption
tab now scrolls under its fixed banner (meter, stat chips, trait
cards and cleansing buttons at fixed heights, clipped above the
CLOSE button, with a scrollbar), and the cleansing buttons move
from four squeezed across one row to a roomy 2x2 grid — rite /
buy draught on top, drink draught / destroy shard below — so the
rite and draught buttons no longer overlap the trait cards or
each other on shorter screens. Drag to scroll, tap to cleanse.
Armor Overcharge no longer spams chat when it fills (the
ARMOR NOVA float text and sound stay). Other repetitive chat
spam is gone too, keeping the important alerts: no killing-spree
chat every 5 kills (monster-cap float stays), no quest
halfway/one-left progress lines, no Corruption gain/cleanse/
whisper lines (warping-trait and Hollow-hunt alerts stay), no
chat per shard/potion pickup, no weapon/armor/dual-wield info
line on every equip, no pet-back-on-its-feet line, and no second
hint/kit line under boss, world-boss and Shardfall Storm alerts
(the alerts themselves stay). Combat text popups are gone too:
damage/heal numbers, "miss" and all-caps skill/effect labels
(SLAM!, STUNNED, OVERCHARGE %, ARMOR NOVA!, spell/skill names)
no longer pop up, locally or from other players. Important
float alerts and rewards still show (boss/world-boss/wave/match,
quest complete, mastery, legendary, Corruption stage/trait/hunt,
death saves, shard fallen, pickups).

## v10.01 — guardian HP down, Hollow hunters up

Shard Guardians (Shardfall Storm) have less HP: HP multiplier
x4 -> x2.5 (their damage, attack, AC, speed and triple
XP/coins are unchanged). The Hollow King's hunters — the
Wraith and Void Spawns sent at Claimed/Lost Corruption — are
much stronger than plain monsters of their level: HP x3,
damage x1.75, +4 attack, +4 AC, +3 magic defense, 15% faster,
attacks 20% faster, take 20% less damage, double XP/coins.
Hunt count and levels are unchanged (3 at hero level +1 when
Claimed, 4 at +3 when Lost), and hunters never carry a shard.

## v10.02 — no pickup text

Picking things up no longer pops text on screen: gear, runes,
enchant scrolls, raw shards, potions (including bag-full coin
conversions), and recovered death-pile coins are all silent —
just the pickup sound and spark burst/ring. The one
exception is Legendary-or-higher rarity: Legendary gear and
Legendary/Mythic runes still announce themselves. Bag-full pickup
notes are gone too; the item stays on the ground and the error
sound still plays.

Runes can now be forged past +5 with no limit. Up to +5 the
cost is unchanged (and still gated by hero level); past +5 it
gets really expensive — 100 x (tier + 1) Rune Dust to reach
+6, doubling every step after. Legendary: +6 = 500 dust,
+7 = 1,000, +8 = 2,000, +9 = 4,000, +10 = 8,000,
+11 = 16,000, +12 = 32,000, +13 = 64,000, +14 = 128,000,
+15 = 256,000, +16 = 512,000, and so on. Mythic costs 6/5
of that (+6 = 600, +10 = 9,600, +15 = 307,200); Common 1/5
(+6 = 100, +10 = 1,600, +15 = 51,200). The dust wallet cap
rose to 99,999,999 so it does not cap forging.

4- and 5-slot runes are golden: the rune stone, its ground
disc/glow/rim, and its name/accent colours in lists, vault,
forge and detail cards all use gold instead of kind/tier
colour, so a rare many-slot rune stands out at a glance.

There is now a God rune: 6 slots, about 1 in 5,000 rune
drops (4-slot about 1 in 200 and 5-slot about 1 in 1,000 are
unchanged). Its name reads "God ..." and it has its own
special colour — radiant violet — on the stone, on the
ground, and in every list, distinct from golden 4/5-slot
runes and pink Mythics.

## v10.03 — monster skills/spells hit harder; black God rune

Monster skill and spell damage now ramps with monster
level, because at higher levels it was not doing enough:
no bonus at Lv1-5 (early game stays easy), then +4% per
level to Lv20 (x1.60), +2% per level after that, capped
at x2.20 from Lv50. Lv10 abilities hit x1.20, Lv15 x1.40,
Lv30 x1.80, Lv40 x2.00. This covers every monster's two
attack spells and two attack skills, named moves, fighting
styles, boss and world-boss kits, projectiles and monster
area damage. Bites are unchanged.

Their accuracy is up too: monster spells roll with an
extra +1 per 5 levels past Lv5 against Wisdom Defense
(+1 at Lv10, +3 at Lv20, capped +6 at Lv35), and monster
projectiles fly 1% faster per level past Lv5, capped
+35% at Lv40, so they are harder to dodge. Melee skills
already auto-hit in range. Online, the host applies the
buff once and guests receive the buffed hit.

The God rune (6 slots, about 1 in 5,000) is now black:
black stone, ground disc, glow and rim, with a pale
silver sigil and name text so it stays readable.

Menu tabs overhauled so they no longer block tab
contents: the two tab rows are slimmer, tab contents are
clipped below the tab band (scrolled rows can never slide
under or over the tabs), and the tabs draw last on an
opaque band with the gold divider under them.

## v10.04 — Corruption 0-100, and it only weakens you

Corruption is now 0-100 instead of 0-20. Old saves migrate
x5 (a hero at 12/20 wakes at 60/100), and every gain and
cleanse amount is x5 too, so the pace is unchanged:
gathering/hoarding/infusing/forging +5 per mark, Shard
Trader trades +5/+10/+15, Lanternbearer rite -15, Lantern
Draught -10, destroying a shard -5, finishing a quest -5,
slaying a world boss -10. The thresholds move to
25/50/75/100 (Whispers / Marked / Claimed / Lost), the
Hollow hunt still starts at Claimed (3 hunters every 180s,
4 stronger ones every 90s at Lost), and rite costs are the
same coins/Essence as before at the same depth.

Corruption no longer makes you stronger. The damage,
speed and lifesteal buffs are gone; instead every point
weakens you, scaling smoothly from the first point to
100: damage dealt down to x0.70 (-30%), move speed down
to x0.85 (-15%), damage taken up to x1.20 (+20%),
healing received down to x0.50 (-50%) and prices up to
x1.50 (+50%). At the thresholds that is -7.5%/-15%/
-22.5%/-30% damage, with the violet aura and eyes from
Marked on — a warning now, not a reward. The Corruption
tab shows /100, the meter cells are 5 points each, and
the LIFESTEAL chip is now TAKEN.

On top of that, Corruption debuffs ALL stats by 1% per
point: effective STR/DEX/CON/INT/WIS/CHA/Luck/Grace is
raw x (1 - Corruption/100), so 25 Corruption is -25% to
every stat, 50 is -50%, and at 100 every stat is worth
nothing. That flows through stat modifiers, max HP,
Power/Magic pools, regen, AC, crit, dodge, loot,
spell/skill cooldowns and Magic cost. Gear requirements
still check your raw stats, so corruption never strips
your equipment — it just makes you frail in it. Stat
cards show effective (raw) values while corrupted, and
the Corruption tab's STATS chip shows the debuff.

## v10.05 — Brightness up 50%

Everything in the game is 50% brighter so it is easier
to see. The whole frame — maps, monsters, heroes, pets,
props, spell and skill effects, HUD and every menu tab —
is drawn through a x1.50 brightness lift (red, green and
blue scaled, transparency untouched), so dark floors and
dim sprites read clearly while colours stay true. Bright
whites and glows clip to white sooner, which is the
trade-off of a lift this strong.

## v10.06 — Corruption draws runes

The one thing Corruption gives back: the deeper it goes,
the more often runes drop and the rarer they roll — best
at 100, where every stat is worth nothing. Rune drop
chance rises +2% per Corruption point (x1.5 at 25, x2 at
50, x2.5 at 75, x3 at 100), so a plain kill goes from
6.66% clean to about 20% at 100 before spree, Luck and
map loot (the overall cap rises 55% -> 75% so the bonus
still shows on a spree). Boss Mythic runes scale the
same way, 6% clean to 18% at 100. PvP kill runes too.
Guests roll with their own Corruption, like their other
loot. Shop-bought runes are not drops and get none of it.

Rarity tilts with it: each extra slot's weight is
multiplied by (1 + Corruption/100) per slot past the
first, so at 100 the weights are 2-slot x2, 3-slot x4,
4-slot golden x8, 5-slot x16 and 6-slot God x32. A
dropped rune at 100 Corruption is 4+ slots (golden or
God) about 4.27% of the time instead of 0.62%, and a
God rune is about 1 in 228 rune drops instead of about
1 in 5,031. Slot bonuses tilt too: each +1 past +1
multiplies its weight by the square root of
(1 + Corruption/100), so at 100 (with +10 unlocked) the
average slot bonus rises from about +2.12 to +3.40 and
+5-or-better slots go from 8.0% to 27.9%. The Corruption
tab gains a RUNES chip showing the drop multiplier.

## v10.07 — Golden/God runes can't slip by silent

Pickup text still only shows for Legendary-or-higher rarity,
but a rune's tier comes from its total bonus — so a 4/5-slot
golden rune, or even a 6-slot God rune, could total as low
as Rare and be picked up in total silence. Now any 4+ slot
rune announces on pickup regardless of tier: GOLDEN RUNE
for 4/5 slots, GOD RUNE for 6, with a gold/silver burst.

Golden and God runes also get a value floor so they are
never treated as plain Rares: 4/5-slot runes sell and
salvage for at least Legendary value (400 coins / 75 dust),
God runes for at least Mythic value (1,200 coins / 200
dust), plus the usual bonus for points above +5. Sorting
floors the same way everywhere runes are listed (bag, forge,
trade picker, vault): 4 slots sort with Legendaries, 5
slots between Legendary and Mythic, and a God rune above
Mythic. The rune's real tier still drives fusing and
forge/reroll costs.

## v10.08 — Dungeons

MENU > DUNGEON opens level-scaled dungeons in eight tiers,
each starting at a different level: I Shallow Lv10, II Deep
Lv25, III Dread Lv45, IV Abyssal Lv60, V Hollow Lv80,
VI Kingfall Lv100, VII Starfall Lv125, VIII The End Lv150.
The tab suggests the tier for your level; any tier can be
entered.

Each floor is a seeded set of rooms and corridors themed on
the map you entered from: monsters at the tier level (+2 per
floor deeper), a boss at floor level +3 with HP growing 25%
a floor, and a locked chest and stairs down in the boss
room. Clear the floor to open the chest (coins, XP, raw
shards, Essence, Shard Dust and forced gear drops, better
the deeper you go — every player loots their own) and take
the stairs to the next, harder floor. An exit portal by the
entrance leaves; death respawns at the entrance. Deepest
floor reached is remembered.

Online, the host opens the dungeon (guests can request a
tier from the tab) and the whole room descends together:
the layout is generated from the same seed on every phone,
the host runs the monsters, and floor clears, stairs and
leaving stay in sync. No Shardfall Storm, world boss or
wandering monsters underground.

## v10.09 — Corruption weakness capped, hunt scales

Corruption weakness is now capped at 10% total instead of
zeroing your stats. Every penalty scales at 0.1% per point
and reaches its maximum only at 100 Corruption: -10% all
stats, -10% damage dealt, -10% move speed, +10% damage
taken, -10% healing received and +10% prices (2.5% at 25,
5% at 50, 7.5% at 75). The Corruption tab chips and trait
cards show the new numbers.

In exchange the Hollow King hunts earlier and harder. The
hunt now starts at Whispers instead of Claimed, and the
Wraith/Void Spawn pack scales with depth: 1 hunter every
240s at 25 Corruption, 2 every 210s at 50, 4 every 180s
at 75, and 6 every 90s at 100 (was 3 at Claimed and 4 at
Lost, none before). Hunter levels are unchanged where
they existed (hero level +1 at Marked/Claimed, +3 at Lost;
the lone Whispers hunter is at hero level), and hunters
keep their v10.01 strength (HP x3, damage x1.75, +4
attack/AC, double XP/coins, never carrying a shard).

Corruption also moves 1 point per shard now instead of 5:
gathering, hoarding, infusing and forging each mark +1
(forging still has a 50% chance of a second +1), and the
Shard Trader boosts +1/+2/+3 by bargain size. Cleanses
scale the same way: Lanternbearer rite -3, Lantern
Draught -2, destroying a shard (or stripping an infusion)
-1, finishing a quest -1, slaying a world boss -2.

The Corruption rune rarity bonus is halved: slot and
bonus weight tilts keep only half their excess over x1,
so at 100 Corruption the weights are 2-slot x1.5, 3-slot
x2.5, 4-slot golden x4.5, 5-slot x8.5 and God x16.5
(was x2/x4/x8/x16/x32) — a God rune is about 1 in 374
rune drops at 100 instead of about 1 in 228. The rune
drop-rate bonus itself is unchanged (x3 at 100).

## v10.10 — Dungeon graphics, confirm stairs, chest overhaul

Dungeons look the part now: dressed stone-slab floors with
grout, cracks and speckles, brick rock walls with lit faces
and accent trim themed on the map you entered from, torch
corners with flickering light, glowing crystal clusters and
rubble in every room, a teal ritual circle at the entrance
and a red one in the boss room, and a dark violet vignette
over the whole floor.

The exit portal is gone — in its place are grand exit
stairs with pillars, flame orbs and animated chevrons.
Leaving takes a confirm: step on the exit stairs to arm
them, step off and back on to actually leave (the menu
LEAVE button likewise asks for a second tap). The stairs
down work the same way: step on, step off, step back on
to descend, so nobody falls a floor by accident.

The dungeon chest is overhauled. It is now a graded chest
— Iron on the shallow floors, climbing through Gilded and
Obsidian to Vortex deep down or on high tiers — drawn with
the ornate crate art, a pulsing ring, an opening light
beam and spilled coins. Rewards are richer: more coins,
XP, Essence and Dust, plus guaranteed rune drops at floor
level, enchantment scrolls (rank climbing with depth),
potions, Lantern Draughts from floor 3 (two from floor 7),
the forced gear drops as before, and a restorative light
that returns a quarter of your HP and Magic. Each player
still loots their own chest.

## v10.11 — Dungeon theme tiles

Dungeons now wear the tiles of the map you entered from.
Every entry map has its own dungeon theme — palette and a
motif stamped into the floor slabs: Crypt Tiles with
bone-white crosses under the Graveyard, Rootwood root veins
in the Dark Forest, Obsidian and Magma lava cracks in the
Ashen Wastes and Ember Depths, Glacier and Rime Crypt ice
cracks in the Frozen Hollow and Frost King's Tomb, Drowned
Mosaic pools in the Sunken Ruins, Manor checker marble with
gold diamonds, Shardfall and Crystal shard inlay on the
Scar and in the Crystal Caverns, riveted Star-Iron Plates
under the Hull, Mire pools and reeds in the Blood Mire, and
Sky Marble with gold trim in the Sky Ruins. Walls, brick
courses, lit faces, grout, room-border inlay, corridor
runner dots, torches, crystals and rubble all follow the
theme, and the boss room is tinted red over it.

The tier deepens the theme: higher tiers darken the stone,
brighten the accent trim, stamp the motif into more slabs,
and from Tier V the inlay turns gilded gold. The HUD pill
names the theme, and the dungeon tab tells you which tiles
the map you are standing on will give you.
Walls and paths got the same treatment: lit wall faces
with brick joints and inlay studs, darker side faces with
accent edges, corner pillars with pulsing cores where faces
meet, and corridors laid with a runner carpet that follows
the passage direction — inlay borders, stepping-stone
medallions with glowing centres, and a soft accent glow
where path meets wall.

## v10.12 — Dungeon chest fixes

Two dungeon chest bugs fixed. First, someone joining the
room while you were underground re-sent the dungeon to
everyone: guests were sent back to the entrance (revived
if dead) and the chest was marked unopened again, so it
could be looted over and over with zero kills. Now a
re-send of the floor you are already on is ignored, and
every chest you loot is remembered (saved), so leaving
and rejoining can never re-loot it.

Second, chest gear and runes dropped on the ground shared
with the whole room — a pickup race instead of each
player looting their own — and the ground-gear cap (6)
silently deleted the oldest drops, so three players
opening a deep chest could watch gear vanish. Chest gear
and runes are now private to the player who opened the
chest, are never deleted by the ground caps, and last
ten times longer on the ground so a full bag cannot make
them disappear.

## v10.13 — Dungeon chest and stairs in the corners

The dungeon chest and stairs no longer sit in the middle of
their rooms. The exit stairs sit flush in a corner of the
entrance room, and the chest and stairs down sit in opposite
corners of the boss room, lined up along the same wall where
the layout allows (bottom corners first, then the top wall,
then the sides). Each is a solid 3x2-tile footprint backed
against both corner walls, so you cannot walk over the chest
or either set of stairs — they block movement, monster
pathing and shots like a wall, and monsters never spawn
inside them. Placement never seals a corridor mouth or
disconnects the floor, and it is seeded, so every phone in
the room puts them in the same corners.

Interaction is walking up to them now instead of stepping
on them: walk up to the exit or down stairs to arm them,
step back and return to confirm leaving or descending. The
chest opens when you walk up to it after clearing the
floor, and its loot — gear and runes — spills out onto the
open floor in front of the chest in rows, with the spilled
coins there too, instead of dropping under or behind it.

## v10.14 — Dropped items pushed out of walls

Any dropped item that lands in a wall is now pushed out
onto the nearest open floor instead of staying buried
where nobody can walk over it. That covers coin piles,
gear, runes, enchantment scrolls, raw shards and your
death-pile coins — from monsters, bosses, dungeon
chests, or shared loot arriving from another phone —
and it includes solid props and the dungeon chest and
stairs footprints, not just map walls. A drop that only
clips a wall face slides out along it; one buried deep
in solid rock moves to the nearest open tile. It runs
continuously, so a drop left standing where a map or
dungeon floor change put a wall under it is pushed out
too, and every phone in the room pushes a shared drop
to the same spot.

## v10.15 — Whole menu scrolls

The whole menu now scrolls. Dragging anywhere in a tab's
contents scrolls the entire tab — header, sub-tabs and
list together — up under the fixed tab rows, so more of
the contents are on screen at once and the bottom of
every tab can be brought up clear of the CLOSE row.
That includes the tabs that never scrolled before:
HERO, TRADER and DUNGEON (the dungeon tab's ENTER
button and notes included, even on shorter screens).
Once the header has scrolled away, the same drag chains
into the tab's own list scroll, and dragging back down
unwinds the list first, then brings the header back.
The tab rows, CLOSE, SOUND, OUTFIT and RESET POINTS
stay fixed, contents clip above them, and a gold
scrollbar on the panel's right edge shows the whole
tab's scroll position. Taps still land on the row or
button drawn under your finger at any scroll position,
and switching tabs or sub-tabs starts back at the top.


## v10.16 — Backpack and vault expanded to 150

The backpack and the vault now hold 150 items. Each
backpack bag holds 150 — weapons, armor, runes,
enchantment scrolls and potions (each was 100) — and
MENU > VAULT stores 150 items (was 100), with every
single item still taking one slot. Existing saves keep
everything they had; the extra room is just there.

Also new in v10.16 — MENU > LEGACY (15th tab):

Achievements: 19 milestones (kills, bosses, dungeon
chests, gathering, crafting, hero level, guild level,
vault size) with progress bars; tap a finished one to
claim coins and XP.

Guilds: join the Lanternbearers, Hullguard,
Shardrunners or Hollowcallers. Guild XP from kills,
bosses, dungeon chests, gathering, crafting and
achievements; guild level 1-20 with a perk per guild
(gather yield, craft bonus copies, +XP%, +achievement
coins%).

Gathering: 12 glowing resource nodes on every surface
map — Timber, Star Ore, Moon Herb and Shard Crystal.
Walk up to gather 2-4; nodes regrow in 45 seconds.

Crafting: 8 recipes turning gathered resources into
potions, enchantment scrolls (rank I/II), Shard Dust,
Essence, Lantern Draughts and trade goods, on top of
the existing salvage/gear crafting in the Armory.

## v10.17 — Menu CLOSE fixed, three rows of tabs

The menu CLOSE button now works on every tab, every
time. The fixed bottom row (CLOSE, SOUND, OUTFIT,
RESET POINTS) is handled before anything else in the
menu, with a slightly larger hit area than drawn, so
a tap on CLOSE can no longer be captured by the
whole-menu scroll and replayed onto whatever row was
scrolled underneath it, and no tab's own tap handler
can swallow it first (the LEGACY tab never reached
its CLOSE check, and on HERO the stat buttons sat
under CLOSE once scrolled). Taps in the gaps around
the tab rows or beside CLOSE are swallowed instead
of clicking through to the contents underneath.

The 15 menu tabs now sit in three rows of five
instead of two cramped rows, so every tab is wider
with its full label. Tab contents start below the
taller tab band and the whole-menu scroll range grew
to match, so the bottom of every tab can still be
scrolled up clear of the CLOSE row.

The whole menu got a visual overhaul with it: each
tab row sits on its own backplate with a coloured
edge (gear row, abilities/social row, world row),
the open tab wears a gilded halo, inactive tabs get
an accent stripe and underline, COUNCIL/BARTER pulse
when they want attention, and labels are bigger.
Tab contents scroll inside a framed viewport with
soft shadows at its edges while scrolling, the
scrollbar is chunkier and easier to read, and CLOSE /
SOUND / OUTFIT / RESET sit on their own divided
bottom bar, clearly separate from the contents.

Backpack and vault capacities are back to 100 (the
v10.16 raise to 150 is reversed): weapons, armor,
runes, enchantment scrolls and potions each hold 100,
and MENU > VAULT stores 100 items. The Dragon's Hoard
achievement now asks for a full 100-slot vault.

## v10.18 — Overflow-safe vault and rune bag

Dropping the caps back to 100 in v10.17 could eat
items filled under v10.16's 150 cap: the vault kept
only its first 100 entries and excess unequipped
runes were dropped on load. Now both load and
re-save in full, however far over 100 they are, and
nothing is silently lost. While over the cap, new
deposits and new runes (pickups, shop, trade, vault
withdrawals) stay blocked until you withdraw, sell
or discard back under 100. A one-time chat notice
explains the overflow when you start over the cap.

Map gathering resources got a graphics overhaul:
Timber is a layered tree with roots and cut logs,
Star Ore a faceted rock with glowing star crystals,
Moon Herb a flowered herb patch, and Shard Crystal
a violet cluster with orbiting fragments — each over
a ground shadow and glow pool, with a rotating ring,
rising sparkles and a label pill. Gathered nodes no
longer vanish: they stay as a dim regrowing marker
with a progress ring and seconds left until ready.

Gathering a resource node now takes a 3-second
channel standing at the node, with a progress ring
and countdown; stepping away restarts it.

Crafted potions are findable: the craft note names
the backpack row and count, crafted Healing/Might
draughts save immediately, and Lantern Draughts
(crafted or bought) now appear in Backpack >
ELIXIRS with a drink card instead of hiding in the
Corruption tab only.

## v10.19 — More crafting, forge crafting included

MENU > LEGACY > CRAFT grows from 8 recipes to 21.
New: Swift and Stone draughts, a rank III Supreme
Scroll, Rune Dust for the Rune Forge, Greater
Essence, a Forged Rune rolled at your level, a Raw
Shard of random affinity (gathering it raises
Corruption by 1, like any shard), a Hero Feast for
1,000 XP and Grand Trade Goods for 900 coins.

Forge crafting joins the resource recipes: Forge
Weapon and Forge Armor make a random Fine piece
(Uncommon to Legendary), and Masterwork Weapon and
Masterwork Armor make a random Masterwork piece
(Rare to Legendary), using the same rarity odds as
the Armory craft grades. Rare crafts cost notably
more gathered resources than common ones —
Masterwork pieces are the priciest recipes in the
book. Forged gear, runes and potions respect their
bag caps before any resources are spent, and the
craft note names what you made and where it went.

## v10.20 — God weapons and the forge remake

Four new gear tiers above Legendary: Mythic,
Super Rare, Mega Rare and God. They carry more
and stronger affixes (Mega Rare and God roll all
six affix kinds at up to x8 strength), sort above
Legendary everywhere, sell and salvage for far
more, and survive saves, the vault and trading.
Drops can roll them only vanishingly rarely (God
roughly 1 in 10,000+ gear drops even from the
best sources) and top crates can roll up to Mega
Rare — the forge is the real road to God gear.

The forge is remade, items and prices: ARMORY >
CRAFT now has seven grades — STANDARD, FINE,
MASTERWORK, MYTHIC, SUPER RARE, MEGA RARE and
GOD. Each grade rolls its tier or the ones just
below it (GOD: Super Rare 30%, Mega Rare 45%,
God 25%) at steep prices: GOD costs 500 Shard
Dust, 110 Essence and 32x the item's coin price.
Resource crafting gains Mythic, Super Rare, Mega
Rare and God weapon and armor recipes at steep
gathered-resource prices to match (God Weapon:
130 Timber, 180 Star Ore, 70 Moon Herb, 120 Shard
Crystal; God Armor the same mountain, reshuffled).

Blacksmith upgrade prices now scale with rarity
too: raising a Mythic piece costs 5x a Common
one, Super Rare 8x, Mega Rare 12x and God 20x.

## v10.21 — Enchantments to God rank, slots by rarity

Enchantments get the same treatment as gear:
ranks now run I to VII — IV Mythic, V Super
Rare, VI Mega Rare and VII God, in the gear
tier colours. All 38 enchantments scale to God
(Glass Keen VII crits on 13+, Ember Cinder VII
+16 fire, Hull Fortified VII +7 AC, Shardweave
VII +42% spell damage, and so on), with rank
gems, badges and labels to match. Buying ranks
climbs steeply — Mythic costs 12x the rank I
price in all, Super Rare 30x, Mega Rare 75x and
God 200x (50,000-100,000 coins). Scrolls follow:
combining 3 of a rank makes the next (3 rank VI
become a God scroll), resource crafting gains
Mythic, Super Rare, Mega Rare and God scroll
recipes at steep gathered prices, dungeon chests
reach God rank from floor 18, boss scrolls roll
2% Mythic, and monster scroll drops can roll
Mythic and above only vanishingly rarely (God
about 3 in 10,000 scrolls). Same enchantment on
several armor pieces still adds up, now to VII.

Enchant slots increase by rarity on top of the
+level slots (1, +1 at +3/+6/+9): Rare and Epic
+1, Legendary and Mythic +2, Super Rare and Mega
Rare +3, God +4 — a God piece holds 5 slots at
+0 and 8 at +9. Backpack, Armory, Blacksmith
and trading all read the same count.
The same enchantment can now sit in several
slots of one item — buy or scroll another copy
and the copies stack, ranks adding together up
to VII God. Removing takes out only the tapped
copy, and duplicates survive trading.

## v10.22 — Enchant slots by rarity alone

Weapon and armor enchantment slots now come
from rarity alone — the Blacksmith forge level
adds none. Common holds 1 slot, Uncommon 2,
Rare 3, Epic 4, Legendary 5, Mythic 6, Super
Rare 7, Mega Rare 8 and God gear the most at 9,
at any forge level. Backpack, Armory, Blacksmith
and trading all read the same count, and the
forge no longer promises slot unlocks. Copies
already socketed past a piece's new rarity cap
are kept and keep working; no new copy can be
added until the piece is back under its cap.

Weapon upgrades, all of them, in the new
ARMORY > UPGRADE tab for your equipped weapon:
+levels at the forge (+5% damage a level);
infusion tiers I-V (infuse the same affinity
again, costing 2/3/4/5 shards, effect up to x3);
weapon sets (weapons roll named sets from drops
and crates and count toward 2/4/6 bonuses);
mastery to Lv30 with ranks Novice to
Grandmaster, trainable for coins; gem sockets
by rarity (Common 0 to God 5, each socketed
shard +2 damage a hit, unsocket returns it);
and Awakened — a +10 weapon with mastery 10
and infusion tier III awakens for 250 dust and
50 Essence, +25% weapon damage forever.

Balance pass, weapon/armor DPS against
monsters and players at low, mid and high
levels: high-level monsters were stacking HP
ease, power and toughness into 13-second kills,
so ease caps at x1.30, monster HP growth caps
at +60% (damage still +100%) and toughness
caps at 25% — same-level kills now run about
2.6s at Lv1, 4s at Lv10, 6s at Lv20 and under
9s at Lv80. Damage against players is 65%, so
PvP no longer ends in 2-5 seconds. Outlier
weapons were nudged (dagger, whip, sling and
shield bash faster; spellblade, katana, rapier
and storm wand slower), armor block now grows
faster on heavier pieces (light ~32%, medium
~44%, heavy 50% cap at +10), and mastery
attack speed caps at +30% while its damage
keeps growing to Lv30.

## v10.23 — Eight more weapon stats to upgrade

Weapon upgrade points (2 per hero level, cap
15 a stat, free reset) now buy fourteen stats
instead of six. The eight new ones: Lifesteal
(heal 0.4% of weapon-hit damage a level),
Elemental (+2% elemental bonus damage a
level), Armor Pen (ignore 5% of monster
toughness a level), Execute (+3% damage vs
foes below 30% HP a level), Chain Lightning
(2% chance a level to zap a nearby foe for
25%+ of the hit), Cooldown (skills and spells
recharge 1.5% faster a level), Fortune (+1.5%
XP and loot drop chance a level) and Thorns
(melee attackers take 1 damage a level).
Every effect is capped, weapon runes can roll
the new stats too, and old saves keep their
spent points with the new stats at zero.

## v10.24 — Weapon rebalance, overpowered stats audited

Weapon base DPS compressed by cooldown only
(damage dice and prices unchanged). Premium
melee was 10.3-11.9 base DPS against 8.9 for a
longsword; it now sits at about 10.0 (spellblade
10.4, greataxe 10.3, halberd 9.7 for its reach,
twin daggers 10.0 counting the second strike).
Weak starter ranged weapons were buffed (chakram
5.7 -> 6.9, staff 6.0 -> 6.7, sling/blowgun/
shortbow to 7.1) and shield bash 4.4 -> 5.3;
premium ranged sits at 8.8-9.6, the safety tax
for range. Dagger, whip, mace, spear, battleaxe
and longsword are unchanged.

Weapon upgrade stats audited at the 15-point cap
(reachable at hero Lv8): Damage and Bleed were
overpowered by an order of magnitude. Damage's
+1 flat per 2 levels was not speed-scaled, so it
quintupled a dagger's base damage (2 -> 10, about
+30 DPS) while maxed Speed gave +22.5%. Damage is
now +1.5% of the whole weapon hit per level, max
+22.5%, speed-neutral. Bleed ticked 24 damage
every 0.75s at 3 stacks — 32 flat DPS at any hero
level; it now procs 2.5% a level and ticks 6, for
8 DPS maxed. The other strong stats were trimmed
to sit near the Speed benchmark: Elemental +1%
a level (was +2%), Armor Pen ignores 3% of
toughness a level (was 5%), Chain Lightning 1.5%
chance for 20%+ a level (was 2% for 25%+2%),
Accuracy +0.5% crit a level, Crit Power +4% a
level, Lifesteal 0.3% a level, Cooldown and
Fortune +1% a level, Range +3% a level and Thorns
1 damage per 2 levels. Speed and Execute were
already in line and are unchanged. Spent points
and saves are untouched — only the values change,
and free resets still refund in full.

## v10.25 — Rune salvage dust scales with rarity and points

Grinding a rune down in the Rune Forge used to
pay a flat amount by tier (Common 2, Uncommon
5, Rare 12, Epic 30, Legendary 75, Mythic 200)
plus 4 dust per point past +5, so two runes of
the same tier paid nearly the same however many
points they carried. Salvage now pays the tier
base plus every bonus point on the rune at a
per-point rate that climbs with rarity: Common
1, Uncommon 2, Rare 4, Epic 7, Legendary 12,
Mythic 20 dust a point, still plus 4 per point
past +5. Examples: Common +1 grinds to 3 dust,
Rare +5 to 32, Epic +8 to 86, Legendary +11 to
207, and a Mythic with three +10 slots to 860.
The golden/God slot floor sets the rate, so a
4-slot golden rune grinds at Legendary rates
(a +4 total pays 123) and a 6-slot God rune at
Mythic rates (a +6 total pays 320), whatever
their total. Fusing low runes before salvaging
pays a little more than salvaging them raw.
One guard: a forged point that crosses a tier
reprices every point on the rune (Epic +10
salvages for 100, Legendary +11 for 207), so
that point costs the salvage increase + 1 dust
instead of its usual price — forging a rune up
and grinding it back always loses dust, never
prints it. Points that do not cross a tier keep
their old price.

## v10.26 — Backpack auto combine and auto salvage

Cleaning up the backpack no longer means tapping
through every stack. Each backpack tab that piles
up now has a cleanup bar, and the limits you pick
are remembered between sessions. Bulk actions
only run when you tap their AUTO button, and
every auto salvage shows its count and yield
first, then asks for a second CONFIRM tap.

SIGILS gains AUTO COMBINE with two modes. EXACT
combines every triple of the identical scroll
into one of the next rank, cascading upward, so
nine rank I copies become one rank III. ANY RANK
combines every same-rank triple the way the
manual picker does — majority category kept,
random enchantment, 15% chance of a bonus rank —
and stops below rank VII so God scrolls are
never fed back in.

RUNES gains AUTO FUSE and AUTO SALVAGE, each
with a tier limit you tap to cycle (fuse up to
Epic, salvage up to Epic). Auto fuse repeatedly
fuses the weakest unequipped triples, lowest
tier first, preferring three of a kind, and
respects the hero-level gate for the target
tier. Auto salvage grinds every unequipped rune
at or below the limit for its v10.25 dust value.

BLADES and ARMOR gain AUTO SALVAGE with a rarity
limit (Common up to Legendary, default
Uncommon). It salvages unequipped gear at or
below the limit for Shard Dust and Essence.

Protection rules everywhere: equipped items are
never touched. Gear that is a set piece,
enchanted, blacksmith-forged, shop-bought, or
the last copy carrying a shard infusion or
legendary binding is kept, and Mythic-and-above
gear is always kept. Golden (4-5 slot) and God
(6-slot) runes and Mythic runes are never auto
fused or auto salvaged. Each run reports what
it did in chat.

## v10.27 — Auto salvage infusion protection fix

Auto salvage now keeps every copy of a weapon or
armor kind carrying a shard infusion or legendary
binding, not just a lone last copy. Before, owning
two or more unequipped copies let a bulk cleanup
remove them all and silently erase the infusion
and legendary binding. Manual salvage still warns
only when the last copy goes.

The whole UI is now black and gold with silver
outlines: black menu panel, rows, tabs and every
button within the menu tabs, plus title/creation,
lobby and HUD plates/buttons/pills — gold text and
accents, silver borders throughout. Gameplay
semantics keep their colours (HP/magic/power bars,
rarity and element colours) so they stay readable.

## v10.28 — Menu tabs scroll past the end

Every tab in the menu now scrolls a little past
its end, so the bottom row can be brought clear
of the fixed CLOSE/SOUND bar instead of stopping
tucked behind it. The whole-tab scroll gained
96px of overscroll on every tab, and the list
viewport's bottom edge now matches the real
contents clip above the bar — it sat 42px too
low, so every list's max scroll stopped with its
last row still hidden behind the sound button
area. Spells, Techniques and Corrupt also gained
the same 20px end pad the other lists already
had. The last row now ends clear above the bar
on every tab.

## v10.29 — Price balance pass

Weapons were 1-60 coins while armor ran to 950c
and enchantment rank I cost 250-500c; they are
now 15-330c (dagger 25c, longsword 90c,
spellblade 330c), and the cheapest armor pieces
and shields were lifted off the floor (leather
35c, Hull Shield 75c — it was cheaper than the
weaker buckler). Gear sell values gained the
rarity premium Rare..Legendary were missing
(+25/+75/+200, Mythic 500, God 4,500) and set
pieces sell for +50 (was +8).

Enchantments: rank totals are now base x1/x2/
x3.5/x6/x10/x16/x25, so a God rank totals
6,250-12,500c instead of 50,000-100,000c.
Scroll scrap rose to 80..2,200c (was 40..4,500).

Rune forge: raising a slot past +5 was 100 x
(tier+1) dust doubling every step (Legendary
+10 = 8,000, +15 = 256,000); now 40 x (tier+1)
growing x1.5 a step (Legendary +6 = 200,
+10 = 1,012, +15 = 7,683; Mythic +10 = 1,215).
Up to +5 is 2 x bonus x (tier+1), rerolls are
3/6/12/24/48/90, the Rune Dust recipe yields
40, and shop runes cost 75 + 8/level (was
100 + 20/level). The v10.25 tier-jump guard
still stops forge-then-grind printing dust.

Crates are 75/125/225/400/750c (was 40/100/250/
600/1,400 — armor crates sold for more than
they cost on average), with two new gear grades
above Vortex: Starfall (1,200c, Legendary-Mega
Rare, pre-forge +1..4) and Hollow King (2,000c,
Mythic-Mega Rare, pre-forge +2..5, set 75%).
Seven specialty crate types join both crate
lists: Rune (3 runes, scales with level), Scroll
(450c, 3 scrolls to rank IV), Shard (450c,
2 shards), Materials (300c, dust/Essence/rune
dust), Potion (250c, 5 draughts), Pet (1,800c,
random unowned pet) and Treasure (1,200c,
600-1,300 coins + a shard). Bag room is checked
before coins move. Crafting coins are a
flat grade fee plus a small price share (God
2,600 + 3x price: dagger 2,675c, plate 5,450c;
was price x32: 1,920c vs 30,400c for the same
odds). Blacksmith +0..+10 totals base x55 x
rarity (Common spellblade 1,100c, God plate
9,900c; was up to ~242,000c).

Also: potion tiers price x1/x1.8/x3/x4.5,
classic draughts 30-45c, reset points
25/level + level^2/2, mastery training
50 + 25/mastery level (was flat 100c), shard
sell 150c / Unbound 400c, artifact forge
1,500c, Awakened 200 dust + 35 Essence,
Lantern Draught 250c, pets 400-1,350c, and
trade-goods crafting pays 150/600c (was
250/900).

## v10.30 — Potion Crate price scales with level

The Potion Crate was a flat 250c, but its pool
grows as draught tiers unlock at Lv8/18/30:
at Lv1 the 5 draughts average ~182c of shop
value (a bad deal), at Lv30+ ~446c (about 44%
under shop). It now scales like the Rune Crate:
90% of the average shop value of the draughts
it can roll at your level — Lv1 165c, Lv8 220c,
Lv18 300c, Lv30+ 400c.

## v10.31 — Rune tiers above Mythic: Super Rare, Mega Rare, God

Runes now have the full tier ladder: Common,
Uncommon, Rare, Epic, Legendary, Mythic, Super
Rare, Mega Rare, God. The fusion chain runs all
the way up — 3 Mythic fuse into a Super Rare
(4 slots), 3 Super Rare into a Mega Rare
(5 slots), 3 Mega Rare into a God rune (6 slots),
guaranteed at each step, so God runes can be
obtained from fusion (27 Mythics end to end).
Each fused tier keeps a Mythic power inherited
from its inputs (majority wins) and rolls every
slot near the Mythic limit, like a Mythic's.
Super Rare is teal, Mega Rare gold, God black
with pale silver, matching the gear ladder.
Sell/salvage/reroll/forge prices extend to the
new tiers (God sells for 4,500c base), sorting
puts them above Mythic, and a dropped 6-slot
rune now counts as the God tier it was already
named. Auto fuse/salvage still never touch
Mythic-and-above runes — the top chain is
manual only. Older clients reading a fused
Super/Mega/God rune see it as a Mythic.

## v10.32 — Rune fusion chances scale by tier

Fusion above Mythic is no longer guaranteed.
Each tier is rarer than the one below it:
3 Mythic fuse into a Super Rare at 80%,
3 Super Rare into a Mega Rare at 65%, and
3 Mega Rare into a God rune at 50%. A failed
fusion consumes the 3 inputs and gives 1 fresh
rune of the same tier back (keeping a Mythic
power from the inputs), like a Legendary fusion
that misses its Mythic roll. Fusion below Mythic
is unchanged: guaranteed up to Legendary, and
3 Legendary still roll 5% for a Mythic. The
fuse row shows the chance before you commit.
Expected cost of a God rune is about 71 Mythics
(was 27 guaranteed); auto fuse still never
touches Mythic-and-above runes.

## v10.33 — Legendary fusion joins the ladder

3 Legendary now roll 95% for a Mythic (was
5%), so the whole fusion ladder scales by
tier: Legendary 95%, Mythic 80%, Super Rare
65%, Mega Rare 50%. A miss still gives a top
Legendary back. Expected cost of a God rune
via fusion alone drops from about 2,925
Legendaries to about 222 (about 71 Mythics);
auto fuse still never touches Mythic-and-above
runes, and its tier limit stops at Epic inputs,
so Legendary triples stay a manual fuse.

## v10.34 — Gold MENU button text

The MENU button at the top of the arena is a
black pill with a silver outline (since the
v10.27 black/gold/silver UI), but its label
was still near-black and hard to read. The
MENU text is now gold, matching the CHAT and
LOBBY buttons and the rest of the menu.

## v10.35 — Spree reset on death + healing audit

Death now truly ends the killing spree.
The counter already reset, but monsters
already alive kept their spree-inflated
levels (+1 level per 5 spree kills,
uncapped — a 1,000-kill spree is +200
monster levels) and the arena kept its
inflated population (+1 cap per 10 kills),
so you respawned into the same high-level
crowd. On death (solo/host, PvM/FFA):
living normal monsters are capped back to
the baseline spawn ceiling (median hero
level +5, The Scar +10, median when the
median is 5 or under) keeping their HP
fraction, and excess normals past the
normal target despawn (non-aggroed,
farthest first, no loot/XP). Bosses, boss
adds, world bosses, Shard Guardians,
Hollow hunters, dungeon monsters and
Invasion units are untouched; dungeon
levels never change. Online, a guest death
now asks the host to reset the room spree
the same way (an older host ignores the
request), and rescaled monster level/max
HP sync to guests.

Healing audit (every healing spell/skill
checked): Hallowed Scar (Holy Ground)
zone healing never landed — its fractional
heal was wiped every frame unless a regen
or heal-over-time was also running; fixed.
Holy Nova (Dawnburst), Star Halo and Mend
Ally on yourself applied Corruption's
healing weakness twice; now once. Mend
Ally / Lantern Inspiration sent to an ally
no longer carry the caster's Corruption —
the receiver's applies once on their
phone. Scar Meditation and Thorn Renewal
no longer spend cost/cooldown at full HP,
and Mend Shard-Wolf is blocked when both
pet and hero are full. Kit heal numbers
now show HP that actually landed.

## v10.36 — Shard-carriers survive the spree reset

Fixes a flaw in v10.35's spree reset:
a corrupted shard-carrier above the
level cap lost its 2.5x HP when you
died (the rescale recomputed max HP
without the carrier multiplier), so
dying made the guaranteed-shard monster
much easier, and after a big spree the
excess despawn could remove carriers
entirely once non-carriers ran out,
taking the guaranteed shard with them.
Carriers now keep their 2.5x HP through
the rescale (HP fraction preserved) and
never despawn in the reset; the arena
can sit above its population target
until carriers are killed normally.
Everything else in the reset is
unchanged.

## v10.37 — Stolen coins survive the spree reset

Fixes a flaw in v10.35/v10.36's spree
reset: a Customs Crawler that had
stolen your coins (5c per steal, only
returned when you kill it) could be
despawned by the death reset after a
big spree, and its stolen coins
vanished with it. A despawned Customs
now drops its stolen coins as a pile
where it stood, like killing it, so
you can walk over and take them back.
Everything else in the reset is
unchanged.
