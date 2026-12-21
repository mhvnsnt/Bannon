# Bannon Live Builder — our own Spawn-style builder, built into Bannon

Boss order 2026-12-14: "We find a way to reverse engineer our own version of
spawn into Bannon too." This plan takes the public feature ideas only —
build by talking, edit the world while playing in it, instant share link,
friends drop in — and builds Bannon's own version on Bannon's own game,
models, and arena. No Spawn code, assets, or text. Nothing here needs
Spawn's permission or platform, and the game stays ours.

## What Bannon already has (checked in the shipped game file)

The builder is not starting from zero. The game already contains:

- **Menus:** PLAY / QUICK FIGHT / CREATION SUITE / UNIVERSE / ROSTER /
  OPTIONS, plus `openStudio()`, `openEditor()`, `openPanel()`,
  `showScreen()` — places a BUILD button can live.
- **Arena building:** `buildArena()`, `buildArenaStage()`, `applyArena()`,
  `arenaGroup()`, `blankArena()`, `generateArena()`, `buildRing()`,
  `buildHexRing()` — the arena is already assembled from parts in code.
- **Prop spawning:** `_spawnProp()`, `dropProp()`, `_dropProp()`,
  `allProps()`, `heldProp()`, `breakProp()` — props already spawn, get
  carried, and break in a match.
- **Model loading:** `loadGLB()` + GLTFLoader — any packed model file can
  be placed in the world by name.
- **Saving:** localStorage is already used for settings, arenas
  (`bannon_2k_arena`, `bannon_arena_sys`), crowd (`bannon_crowd_place`),
  created wrestlers (`bannon_caw_list`), shows, and more.
- **Export:** `exportArenaProfile()` already exports an arena as a file.
- **Link-start:** the game already reads the link address
  (`location.search`, e.g. `?showcase=...&demo=1` auto-starts a match,
  `?perf` shows the performance readout). A share link is the same trick.
- **Packed assets to build with:** 92 wrestler models, 60-piece arena kit
  (ropes, posts, barricades, titantron, desks, lights), 25 arena props
  (tables, barrels, stairs, walls, torches…), crowd models, ring,
  portraits, entrance video. More packs still landing (images, creation,
  modes, clips).

## Feature map: Spawn idea -> Bannon version

| Spawn idea (public concept) | Bannon version |
|---|---|
| Build by talking to the builder | Talk box in the match: type or tap plain orders ("put a table by the ring", "add Viper", "purple lights") and the game does it |
| Builder inside the world with you | BUILD button inside a live match — pause nothing, place props and wrestlers while the fight is on screen |
| World appears around you | Arena parts, props, crowd, and wrestlers spawn from Bannon's own packed kits |
| Instant share link | One tap copies a link; opening it loads your exact arena layout and match |
| Friends walk in while you build | Later slice: second player joins by link (see multiplayer options) |
| Places / rooms | Arena presets: ring arena, six-sided ring, octagon, backstage, street — each a saved layout |
| Publish and earn | Publish = share link + layout file; money stays boss's call, no platform cut |
| Tools grow as needed | New builder tools added as plain buttons/cards, same as game menus |

## Build slices, in order

### Slice 1 — In-match builder panel (smallest playable)

The first thing the boss can touch and judge on screen.

- **BUILD button** on the match HUD (next to existing touch controls).
  Tapping it opens a picture-card panel — no word lists, per house rule.
- **Cards:** Tables / Barrels / Stairs / Walls / Torches / Barricades /
  Lights / Wrestlers / Crowd / Clear. Cards use the packed prop and
  model files (arena_props kit, arena kit, 92 wrestlers).
- **Place:** tap a card, prop appears in front of the camera / at ring
  side; drag to move, two buttons to turn it, one to delete it.
  Uses existing `_spawnProp()` / `dropProp()` / `loadGLB()` paths.
- **Wrestlers:** tap a wrestler card, they walk in as an extra fighter
  (existing fighter loading), tap again to remove.
- **Save:** layout auto-saves to localStorage (`bannon_builder_layout`)
  — reopen the game, your arena is still built.
- **Share state:** layout also packs into the link address
  (`?build=<packed layout>`), read on boot the same way `?showcase=`
  already is. Copy-link button in the panel.
- **Proof gate:** screenshot/video of a match where a table, barricade,
  and extra wrestler were placed live, then the link reopened showing
  the same layout. Not done until seen on screen.

Integration points: HUD/touch controls + `openPanel()` for the panel;
`_spawnProp()`/`allProps()` for props; `loadGLB()` for models;
`applyArena()`/`arenaGroup()` for where things attach; localStorage
pattern from `bannon_crowd_place`; link reading pattern from
`maybeAutostart()`.

### Slice 2 — Talk-to-build

- **Talk box** at the top of the builder panel: type plain words, game
  acts. First version needs no outside AI — a built-in word matcher:
  - Things: table, barrel, stairs, wall, torch, barricade, light,
    crowd, ring, wrestler names (Bannon, Viper, …)
  - Actions: put/add, move, turn, remove/delete, clear, bigger, smaller
  - Places: by the ring, in the ring, on the stage, left, right,
    behind, entrance
  - Looks: purple/red/blue lights, dark, bright, fog
- Examples that must work: "put two tables by the ring",
  "add Viper", "barricades around the ring", "make it dark",
  "remove the stairs", "crowd on both sides".
- Every order shows what it did on screen immediately; unknown words
  get a plain "I don't know that one yet" plus the closest cards.
- Later option (boss's call): connect a real AI talker for free-form
  orders. The word matcher stays as the offline fallback.

### Slice 3 — Publish / share

- **Copy link** (slice 1) becomes **Publish**: name your arena, get a
  clean link, layout also exportable as a file (extends existing
  `exportArenaProfile()`).
- **My Arenas** shelf in CREATION SUITE: saved layouts as picture
  cards, tap to load, tap to share.
- **Arena presets** shipped built-in: Monday Night arena, six-sided
  ring (defjam kit), octagon (props kit), backstage brawl, street.
- Opening a shared link goes straight into the match in that arena —
  same instant feel as Spawn, on our own link.

### Slice 4 — Multiplayer (honest options for a static Pages game)

The backup home is a static site: it can serve the game, it cannot run
a game server. Options, cheapest first:

1. **Free, no server — link rooms (peer-to-peer):** players connect
   directly to each other using free public connection helpers
   (WebRTC with public STUN; a free signaling relay is still needed to
   introduce players). Works for 2 players, host's phone runs the
   match. Risk: free relays can be flaky; some networks block direct
   connections without a paid relay (TURN).
2. **Free tier server:** a small free-tier realtime service (e.g.
   free plans of hosted websocket/pub-sub services) carries join
   codes and moves. Enough for build-together + 2-player matches;
   limits apply, account needed.
3. **Boss's own server:** the Oracle machine (or its free replacement)
   runs the room server — full control, no platform cut, but it must
   stay online and sign-in is currently blocked.
4. **Not possible on static Pages alone:** always-on lobbies, thousands
   of players, saved online worlds. That needs option 2 or 3.

Recommended order: slice 1–3 first (single-player builder + share
links prove the feel), then option 1 as a 2-player test, then decide
on a server with proof in hand.

## Rules for every slice

- Picture cards and buttons, no text dumps. Plain words everywhere.
- Proof on screen after each slice; partial labeled partial, first.
- Build on packed Bannon assets only; placeholders get replaced, not
  decorated.
- Source and shipped game file move together; builder code goes in as
  its own module so it can grow without breaking matches.
- No taps, no codes, no money without boss's explicit say.

## Order of work

1. Slice 1 builder panel + save + share-state link → proof video.
2. Slice 2 talk box → proof video of spoken-style orders working.
3. Slice 3 My Arenas + presets + publish → proof link opened fresh.
4. Slice 4 two-player link room test → boss decides on server.
