# Bannon — live main menu: why it kills match-entry load, and what it costs on a phone

Date: 2026-11-23. Owner direction 2026-11-23: Bannon's main menu should be
like the 2K game — play/practice from the menu itself — because it would
help beat the loading speeds and load times of getting into matches.

Source of every number below: `~/workspace/bannon-performance-fix.md`
(2026-11-23, measured from the live build + the Wave 5 phone_play census).
Labels used here match that record: **measured** (counted from a file /
the live code), **stated** (prose in a handoff doc, no file behind it),
**arithmetic** (calculation from measured rates), **target** (a number to
hit, not yet measured).

Streaming record status: `~/workspace/bannon-2k26-streaming/` exists but
was **empty** when checked 2026-11-23 ~08:09 EST, and there is no
`bannon-2k26-streaming.md` in the workspace. Nothing in this note is
borrowed from the streaming lane — the streaming fit in §3 is derived
from the performance record alone, and the streaming lane should check
it against its own design when it lands.

Menu-structure grounding: the 2K menu is tile-based in the files — 48
`MM_Tile_*` tiles, Bannon's `K26_MAIN_MENU` maps 31 of them (HOME /
CREATE / EXTRAS / ONLINE), and the engine already has `#mainMenu`,
`#playMenu`, `#pauseMenu`, `#winnerMenu` plus mode doors
(`pmExhibition` / `pmTraining` / `pmCareer` / `pmUniverse` /
`pmGodWithin` / `pmFreeRoam`) — see
`bannon-weapons-cages-matchtypes-menus-part-menus.md` §1A. The live-menu
work is wiring + resident-set discipline, not a new menu design.

Correction (2026-11-23 08:10 EST, from the 2K23 teardown lane): **2K23
is NOT torn down in the repos** — only scattered mentions in records +
one 2K23 attire (Hawk); 2K22–25 Showcase files are not in hand and UI
screen-file extraction is 1/83 parsed. So the owner's "main menu like
the 2K game with John Cena on the cover (2K23)" is a **visual/layout
reference, not a decoded file source**: the menu is built from the 2K26
files (tile list, screen catalog) + Bannon's existing menus. Deep 2K23
files would come from the owner's own install + the same CAK tooling
as 2K26, if ever needed — nothing in this note depends on them.

---

## (a) Today's match-entry cost vs live-menu match-entry cost

### What happens today when the owner taps FIGHT

Measured steps in `startFight()` (performance record §1, L4):

| Step at match entry | Cost (measured) |
|---|---|
| Both fighters rebuilt from scratch; GLBs re-requested | First successful bind **62.9 s** in-file (L1 — duplicate GLB requests at the identical millisecond, stale-load guard discards the finished parse) |
| `renderer.compile()` at the bell, + watchers at 300/900/2000/4000 ms | Shader programs drift **28 → 43 over 30 s** of play; each mid-match compile is a **50–500 ms main-thread stall** on mobile |
| Clip warm fetches fire at the bell | **240 fetches / 30 s** of play; **71.1 MB** clip corpus; **~4 s per clip serial** in harness |
| Roster preload still running in the background (started 3 s after load) | **105 GLBs / 1,023.6 MB serial-parsed on the main thread**, 500 ms gaps — a 33 MB GLB parse is a multi-second main-thread block on a phone |
| Engine already paid for by then, but late | 5.6 MB single-file HTML; `DOMContentLoaded` **26,435 ms** vs engine ready 3,966 ms; ~22.5 s staring at nothing |
| **Owner-observed total** | **~5 min before he can move**; <1–2 FPS once running |

The heaviest work in the whole game lands at the exact moment he taps
FIGHT. That is the whole problem: match entry is a cold load, not a
transition.

### What happens with a live menu

The arena + the two fighters + the base clips are **already resident**
when the menu is up. Picking a match is then a state change — menu
overlay off, HUD on — not a load. Steps that disappear at match entry:

| Load step today | With a live menu |
|---|---|
| Rebuild both fighters from scratch (62.9 s first bind) | **Gone.** Both fighters are bound during menu idle. A cached URL binds in milliseconds — the one thing the record says already works (P0-2). |
| GLB re-requests for both fighters | **Gone** for the menu pair. One GLB streams only if the picked opponent is not the menu pair (see "what remains"). |
| `renderer.compile()` at the bell (+50–500 ms stalls) | **Gone from the bell.** Compile happens during menu idle / the entrance, when a stall costs nothing. |
| Clip warm of the base set at the bell (240 fetches / 30 s) | **Gone for base clips.** Idle / walk / basic strikes / grapple entries for the two menu fighters are resident. Only opponent- or move-specific clips stream lazily. |
| Roster preload (1,023.6 MB) competing with the match | **Gone entirely.** Killed by P0-2 — preload at most the menu pair + the next match's two fighters, never the 105. The live menu is what makes that rule safe: the pair is already there. |
| 2.8 MB eager JSON at script evaluation | **Gone from the entry path** (deferred to first open of the moveset editor / move browser, P1-11). |

### What remains at match entry (honest list — it is not zero)

1. **Opponent-specific clips.** The base set covers idle/walk/basics.
   The picked opponent's signature/finisher clips, and any move clips
   outside the base set, stream on pick / lazily per move, from the
   service-worker cache if already fetched. This is the one remaining
   network cost, and it is bounded: a handful of clips, not the 71.1 MB
   corpus.
2. **Match-type setup.** Rules / win conditions / minigames for the
   picked type (33 types, 15 win conditions, 16 rule settings in the
   registry). `applyToMatch` sets only values that follow from the
   type's definition — cheap table work, no asset load. **Target: <100 ms.**
3. **HUD on, menu overlay off.** DOM state change. Cheap — but only if
   the menu overlay is hidden, not destroyed and rebuilt (see §2).
4. **Referee.** The ref is not part of the menu pair. He streams in
   with the match (one 18k-tri GLB at the P1-9 target) or is pre-bound
   during menu idle if the ref slot is fixed. Either way: one fighter,
   not two.
5. **A different opponent than the menu pair.** If the owner picks
   someone else at character select, that fighter's GLB streams in —
   one GLB (up to 33 MB raw, ~2–7 MB meshopt-compressed at the −80%
   VIPER precedent), parsed once, then bound. The fighter he replaces
   unloads. This is the only case where match entry still contains a
   real GLB load, and it is one file, not 105.
6. **New shader programs for a new opponent's materials.** Each new
   program is a 50–500 ms stall if compiled at the bell. Mitigation:
   compile during character select (the pick screen is idle time too),
   never at the bell.

### The saving, quantified

| | Today (measured) | Live menu (target, derived) |
|---|---|---|
| Fighter bind at entry | 62.9 s first bind (in-file); re-request + multi-second parse per GLB | 0 s for menu pair (already bound); ~1 GLB parse only on opponent change |
| Shader compile at entry | At the bell, 50–500 ms stalls, programs 28 → 43 mid-match | 0 at the bell (done in menu idle / select) |
| Clip fetches at entry | 240 fetches / 30 s, 71.1 MB corpus | Base set resident; opponent clips only, lazy |
| Background load competing | 1,023.6 MB roster preload | 0 — killed outright |
| **Match entry, menu pair** | **Minutes (part of the ~5 min to first input)** | **Target <5 s, see §(d)** |
| **Match entry, new opponent** | Same minutes | **Target <10 s (one GLB stream)** |

Two honest caveats:

- **The live menu does not by itself fix the ~5-minute cold boot.**
  Boot still parses the 5.6 MB engine (`DOMContentLoaded` 26.4 s) and
  must fetch the menu set. What the menu kills is the *match-entry*
  load — the second, repeated load that today re-pays the fighter +
  shader + clip cost at the bell. The boot load itself is killed by
  the P0 fixes (P0-1 dedupe, P0-2 kill roster preload, P0-5 gzip,
  P2-12 service worker). The menu and the P0 fixes are one system:
  the menu is only cheap because P0-2 stops the roster preload from
  fighting it for the main thread.
- **Match entry is not free of the FPS problem.** A state change into
  a 617k-tri frame at FULL tier is still <1 FPS. The menu must run at
  the settled LOW/POTATO tier (§2) and the P1 geometry fixes must have
  landed, or entering the match fast just means arriving fast at a
  frozen frame. Load time and frame rate are separate failures (§0 of
  the performance record) and the menu fixes the first one.

---

## (b) The menu resident set — tri / memory budget

### What must stay loaded while the menu is up

| Resident item | Tris (target) | Notes |
|---|---|---|
| Menu UI (2K tile menu, DOM/React) | ~0 GPU | DOM overlay, not scene geometry. Engine JS already parsed once at boot (5.6 MB file, gz 2.09 MB). |
| Arena, LOW tier | **~30,000** | P1-8 target (shell → ~20k, floor → ~10k, 0 skinned). Menu runs the *simplified* arena, never the 233,531-tri raw arena. |
| Ring kit | **~40,000** | P1-7 target (barricade 48,448 → ~8k, ropes 12 × 4,064 → ~12k). |
| 2 wrestlers (menu pair) | **≤36,000** (18k each) | P1-9 target. Locomotive today is 61,277 — the menu pair must be decimated bodies or the budget breaks. KOBRA at 18,000 / 1 mesh is the proof the target works. |
| Crowd | **~3,000** | **Impostors only in the menu.** Far fans are 2-tri billboards: 1,500 fans × 2 tris = 3,000. No articulated fans, no KayKit front row, no per-frame bob re-upload (that upload is ~570 KB/frame today, F4). |
| Idle / practice clips (base set) | 0 tris | Animation data, not geometry. Base set = idle + walk + basic strikes + grapple entries for the two menu fighters. Full corpus is 71.1 MB — the base set is a small slice of it; exact MB is **not measured** in the performance record and must be measured when the base set is defined (clip inventory per fighter). |
| **Menu total** | **≈109,000 tris** | Arena 30k + ring 40k + fighters 36k + crowd impostors 3k. |

### Against the phone budget

- Phone budget from the performance record: census **≈154k tris**
  (fighters+ref 54k + ring 40k + arena 30k + crowd 30k with impostors),
  programs **<60**, sustained **≥30 FPS at LOW/POTATO**.
- Menu total ≈109k leaves **~45k headroom** under the 154k census
  target — headroom that the match then spends on the ref (18k) and
  the articulated near crowd (impostor → articulated upgrade on match
  start, crowd 3k → ~30k at the P1-6 impostor target).
- Match frame at entry: menu 109k − menu-only items + ref 18k +
  crowd upgrade ~27k ≈ **~154k** — exactly the census target, no
  slack. That is the point: the menu set is sized so that *entering
  the match adds almost nothing*.
- Programs: menu runs the same <60 budget. The LOW/POTATO Lambert
  swap (P0-3) must apply to map-carrying non-fighter materials in the
  menu too — fighters stay PBR, everything else goes Lambert. Without
  P0-3 the menu still carries ~815 MeshStandardMaterial instances and
  the tier system never touches the shader (F1).

### What tier the menu arena runs at

- **LOW on phones, always — never FULL.** Phones start at LOW
  (P0-4: pixel ratio ≤1.25, bloom off, cheapMaterials on, shadows
  off). The menu is the first thing the owner sees; if it opens at
  FULL tier (pixel ratio 2.0, bloom on, composer up to 2.5× linear =
  6.25× screen pixels) it burns the same fill-rate budget that makes
  the match <1 FPS (F2: FULL → POTATO is 82% fewer post-process
  pixels and 6.7× frame rate). The tier may climb only after FPS
  holds >48 for 6 windows, and never above 1.25 pixel ratio on a
  phone.
- The broadcast-grade pass (one fullscreen shader — the WWE/UFC look)
  stays on; it is cheap and it is the look. Bloom stays off on phones,
  permanently.

### What happens to the crowd in the menu

- **Impostors only.** Every fan is a 2-tri billboard; no articulated
  arms/signs/phones, no bob, no `needsUpdate` on any instance buffer
  every frame. The ~570 KB/frame crowd upload (F4) does not exist in
  the menu.
- The 32 KayKit front-row fans and the articulated near bands are
  **match-time detail**: they load/upgrade when the match starts, not
  in the menu. The bowl must not read as empty from the menu camera —
  impostors cover the bowl; articulation is a close-up detail the menu
  camera never sees. (Look-check required: wide shot from the menu
  camera, impostors must not read as flat cards.)
- If the P1-6 impostor work has not landed, the menu crowd fallback
  is: crowd **off** in the menu (0 tris) rather than the 203,355-tri
  touch-low crowd. A 203k crowd in the menu alone breaks the 154k
  budget before a single wrestler loads. Do not ship a live menu on
  top of the un-impostored crowd.

### What unloads the moment a match starts vs what stays

| Stays (already resident, zero entry cost) | Unloads / swaps at match start |
|---|---|
| Arena + ring (same meshes, same tier) | Menu UI overlay — **hidden, not destroyed**. Destroying and rebuilding the DOM on every match exit/entry re-pays parse + layout; hide it and it comes back free. Tile textures / menu-only images freed if memory pressure demands it. |
| Both menu-pair fighters + their base clips | The replaced fighter, only if the picked opponent differs from the menu pair (one unload, one stream-in). |
| Engine, vendor scripts, service-worker cache | Menu camera framing → fight camera (camera move, not a load). |
| Base clip set | Impostor-only crowd → impostor + articulated near bands (crowd 3k → ~30k). This is the biggest *added* cost at entry and it is geometry already budgeted in the 154k census target. |

### The pre-fix warning (do not skip)

The ≈109k menu total above assumes the P1 geometry fixes have landed
(P1-6 impostors, P1-7 ring, P1-8 arena, P1-9 fighters). At **today's
un-fixed geometry** the menu set would be arena 233,531 + ring 119,360
+ fighters ~79,277 (Locomotive 61,277 + KOBRA 18,000) + crowd 203,355
= **~635k tris** — four times the budget, and the menu would run as
badly as the match does today. The live menu is only shippable on the
fixed geometry, or on a cut-down menu arena (shell only, no crowd
articulation, one fighter) as an interim. The geometry fixes and the
live menu land together; neither alone is enough.

### Memory (download bytes, where measured — the rest is to-measure)

| Item | Bytes (measured) | Notes |
|---|---|---|
| Engine HTML | 5,614,597 B (gz 2.09 MB) | Paid once at boot; re-parsed every load today (no cache headers, L6). Service worker fixes the repeat-visit cost. |
| Vendor JS | three.min.js 603,445 B (no gzip today) | P0-5. |
| Eager JSON | ~2.80 MB (roster_movesets.json 2.08 MB + move tables ~0.7 MB) | Deferred out of the boot path by P1-11. |
| Roster preload (today) | **1,023.6 MB / 105 GLBs** | Killed by P0-2. This is the single biggest memory/network number in the game. |
| Menu set (2 fighters + arena + ring + base clips) | **Not fully measured.** Fighter GLBs average ~9.7 MB (1,023.6 MB / 105, arithmetic), max 33 MB raw; meshopt precedent −80% (VIPER 5.63 → 1.11 MB). Arena/ring GLB byte sizes are **not in the performance record** — measure from the deployed files before quoting them. | Menu download ≈ engine + 2 fighters + arena/ring + base clips. Order of magnitude: tens of MB, not 1 GB. The honest statement is the ratio: the menu set is roughly **1–3% of the roster preload it replaces**. |
| GPU memory (textures, geometry buffers) | **Not measured** in the performance record. | Settle with the fresh phone_play census + `BANNON_PERF.report()` after the menu set is defined. Do not quote a GPU-memory number until then. |

---

## (c) Streaming fit — the menu resident set IS the hot set

The streaming architecture (lane running in parallel; its record was
not present at write time — see header) and the live menu are the same
design stated twice:

- **Files live on the server. The phone pulls only what is in play.
  Nothing is pulled in or rendered all at once.** That is the owner's
  standing rule (2026-11-23): load/render/store the cloud/server way
  like 2K26.
- The menu resident set (§b, ≈109k tris) **is** the streaming "hot
  set": the smallest set that must be resident for the game to feel
  instant. Everything else streams on demand.

### Boot — menu set only, never the roster

1. Engine shell + vendor scripts (service-worker precache; see below).
2. Menu arena + ring at LOW tier (simplified GLBs).
3. The two menu-pair fighters (decimated, ≤18k each).
4. Base clip set (idle / walk / basics for the pair).
5. Menu UI tiles.

**Never at boot:** the 105-character roster (P0-2 kills it), the
71.1 MB clip corpus, the moveset-editor JSONs (2.8 MB, deferred),
the creation suite / AI / God Within JS (P2-14 defers ~650 KB of
non-boot JS). Boot pulls the hot set and stops. First input target
<30 s (performance record §3) is a *boot* target; the menu is what
makes the time *after* boot feel instant.

### On a menu pick — what streams

| Pick | Streams | Does not stream |
|---|---|---|
| Play / practice with the menu pair (the common case) | Nothing. Opponent-specific clips lazily per move, from cache if present. | No GLB, no arena, no recompile. |
| Pick a different opponent | That one fighter's GLB + their base clips. Compile during select. | Not the other 103 fighters. Not the corpus. |
| Pick a different arena / match type | That arena's simplified GLB + the match-type rule values (KBs of JSON). | Not every arena. |
| Pick a mode (Universe / Career / Island / creation) | That mode's JS brick, on demand (P2-14 split). | Not all modes at boot. |

### Service worker — what it caches for next time

- **Precache (install, versioned):** engine shell + vendor scripts +
  the menu-set GLBs + base clips. Repeat visits skip re-download +
  re-parse of the shell (P2-12). This is what turns the second boot
  from ~30 s into seconds.
- **Cache-first, on first fetch (never precached):** any fighter GLB
  the owner actually picks, any arena he actually plays, any clip
  actually used. The cache grows by *use*, not by roster. A fighter
  he never picks never costs a byte of cache.
- **Never cached as a set:** the 105-roster preload, the 71.1 MB
  corpus, the 4.48 GB deploy inventory. The old `manifest.json`
  (a deploy inventory of 3,861 files, not a Web App Manifest) is
  replaced by a real manifest (name, start_url, display, icons) so
  the PWA is installable (P2-12).
- **Invalidation:** versioned precache (engine version in the cache
  name); GLB/clip entries keyed by URL + content hash where the
  deploy provides one. Stale-while-revalidate for the engine shell
  only if the merge lane confirms the deploy stamps versions on it —
  otherwise cache-first with an explicit version bump per release.

### What the streaming lane still owes this design

- The per-fighter GLB byte sizes and the base-clip-set byte size
  (measure from the deployed files; §b table marks them to-measure).
- The exact hot-set manifest (which two fighters are the default
  menu pair — owner call, not assumed here).
- Confirmation that the VM host serves the SW scope + gzip/Brotli
  for `.js`/`.json` (P0-5, deploy/VM lane, not a repo merge).

---

## (d) Target — entering a match from the menu, in seconds

### The target

| Case | Target | What it contains |
|---|---|---|
| Menu pair → match (tap FIGHT / pick match with the two fighters already on screen) | **<5 s** from tap to first input accepted in the ring | Overlay off + HUD on + ref bind (or ref pre-bound in menu idle) + match-type setup (<100 ms) + crowd upgrade. No GLB load, no compile, no clip warm. |
| New opponent picked at select → match | **<10 s** from tap to first input | Above + one fighter GLB stream + parse + bind + compile during select. |
| Cold boot → first input (whole-game target, performance record §3) | **<30 s** (from ~5 min today) | Engine + hot set only. The menu then makes every *subsequent* match entry <5 s. |

Stretch goal once the targets hold on the owner's phone: menu-pair
entry **<2 s** (pure state change — the overlay/HUD swap with
everything already resident and the ref pre-bound during menu idle).
Do not promise <2 s until the ref pre-bind and the crowd upgrade are
measured; <5 s is the committed target.

### How it is measured (no measurement, no "done")

Match-entry time is defined as: **tap on FIGHT (or on the match pick)
→ first input accepted in the ring** (bell rung, controls live, owner
can move). Measured two ways, both required:

1. **Owner's phone, `?boottime` + `?perf`:** copy
   `BANNON_LOAD_GATE.stats()`, `BANNON_PREWARM.stats()`,
   `BANNON_PERF.report()` (fpsNow / fpsMedian / fpsWorst / tier /
   hardStalls / worstFrameMs / scene census). Log the wall-clock time
   of the FIGHT tap and the time of first accepted input; the
   difference is the entry time. Repeat 3× per case (menu pair, new
   opponent) and report median + worst.
2. **Fresh `phone_play` census on the VM** (the performance record's
   §3 verification): `node tools/harness/phone_play.cjs --out <dir>
   --url http://132.145.194.139/bannon/BANNON_v150.html`, read
   `report.json` — total tris, skinned count, `census.groups`,
   `renderer.programs`, draws/frame median/p90, fighters list, fan
   count + quality. Confirms the menu resident set actually lands at
   ≈109k tris and the match frame at ≈154k, and that programs stay
   <60. The census cannot measure the owner's tap-to-input time — the
   phone measurement is the authority for the seconds target; the
   census is the authority for the tri/program budget.

Pass criteria (all must hold together): menu-pair entry <5 s median
on the phone; new-opponent entry <10 s median; sustained ≥30 FPS at
settled LOW/POTATO in the match entered; census ≈154k; programs <60;
repeat-visit boot uses the service-worker cache. A fast entry into a
<1 FPS match is not a pass.

### Dependencies (what must land first, in order)

1. P0-1 (dedupe GLB requests) + P0-2 (kill roster preload) — without
   these the menu cannot be resident without the roster preload
   fighting it for the main thread.
2. P1-6/7/8/9 (impostors + ring + arena + fighter decimation) —
   without these the menu set is ~635k tris and the budget in §(b)
   is fiction.
3. P0-3 (Lambert swap applies to map-carrying materials) + P0-4
   (phones start at LOW) — without these the menu frame is still
   full-PBR at FULL tier.
4. P1-11 (compile + clip warm off the bell) — this *is* the live-menu
   entry behaviour, stated as an engine fix.
5. P2-12 (service worker + real manifest) — turns the second boot
   into seconds and makes the cache-first streaming in §(c) real.
