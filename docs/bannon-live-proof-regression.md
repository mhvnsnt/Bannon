# Bannon live proof + regression — 2026-11-23 (Lane E)

Run: Sun 2026-11-22 ~20:21–21:50 EST / Mon 2026-11-23 01:21–02:50 UTC.
All checks from this sandbox (curl + headless Playwright). No git checkout used.
No result below is faked: every number is from a fetch or a harness run done
in this turn; where a run failed, that is stated, not smoothed over.

## 1. Live build — http://132.145.194.139/bannon/BANNON_v150.html

- HTTP: **200 OK**, nginx/1.24.0 (Ubuntu)
- Size: **5,614,597 B** (Content-Length header agrees)
- SHA256: `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
- Last-Modified: **Sun, 22 Nov 2026 16:49:46 GMT**
- ETag: `"6b031d2a-55ac05"` (0x55ac05 = 5,614,597)
- **Byte-identical to the 2026-11-23 00:07 and 00:39 UTC checks** (same SHA256).
  The build has NOT changed since 2026-11-22 16:49:46 GMT. **No redeploy has
  happened since then — nothing new landed live in this window.**
- "Domain blocked by policy" was **NOT observed** in this run: plain curl
  from this sandbox reached the host fine (multiple fetches, 200s throughout).
  That failure mode did not reproduce here.
- Quirk, twice observed: a first curl download truncated (once 0 B, once the
  host dropped mid-download). Re-fetch with resume completed to the exact
  byte count and SHA above. Do not trust a single curl of this host; verify
  size + SHA.
- Note: the served file's own `<title>` says **"BANNON v151 (combat-freeze
  fix: angle-wrap infinite loop)"** although the URL is `BANNON_v150.html`.
  The file at the v150 URL is v151 content. (Version strings inside the file
  are mixed — v103–v160 fragments from appended bricks — so the title is the
  only version signal; treat "v150 URL serves v151" as the live identity.)
- Local copies: `~/workspace/_live-proof-scratch/BANNON_v150_live.html`,
  `clips-manifest.json`, `move-clip-linkage.json`.

## 2. Per-feature live proof (in-file grep on the 5,614,597 B download + live URL probes)

| Feature | Verdict | Evidence |
|---|---|---|
| BANNON_2K26_TIER0 | **NOT live (0 hits)** | 0× in live HTML; Tier 0 JSON 404 at both `assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` and `assets/creation/wwe2k26-tier0-teams.json`; `tools/bricks-2k26/BANNON_2K26_TIER0.html` 404 live |
| Tier 0 JSON | **404** | Both candidate paths 404 (162 B nginx error body) |
| Clips manifest | **LIVE** | `assets/moves/2k26/clips-animit/clips-manifest.json` → 200, 35,662 B, valid JSON, 97 entries, `total_bytes` 71,066,320; engine fetches it as `BANNON_K26` `MANIFEST` path (in-file, 2 refs) |
| Chop 4662 ("Reach - Chop") | **LIVE** | Manifest entry: motion_id 4662, hash `17926A6CD2694320`, 138 frames, 479,180 B; clip file → 200, exactly 479,180 B; `move-clip-linkage.json` (200, 3,500,441 B = Content-Length, valid JSON, 8,167 entries) lists 4662 "Reach - Chop", status `file-known` |
| CDG2 clip `3F4D42E950B75DE4.json` | **NOT live** | 404 at `assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json`; 0 hits in the live 97-clip manifest; 0 hits in the live 8,167-entry move-clip-linkage.json; 0 hits in live HTML. It is a mod-pack decoded clip (workspace `bannon-modded-move-packs/decoded/`); no deployed mod-pack clip path exists under /bannon in any doc checked, so there is no other live URL to probe — the clip simply has no live home yet |
| BANNON_BRAWL_ARENAS brick | **NOT live (0 hits)** | Brick marker 0×. Note: generic brawl content IS in the build (66× "Brawl", BRAWLER, BrawlBtn, BrawlTeams) — that is the pre-existing brawl mode, not the arenas brick |
| BANNON_CHOOSABLE_2K26 | **NOT live (0 hits)** | 0× case-insensitive in live HTML; choosable bricks are workspace-only |
| CAW-infinite | **NOT live** | `infinite` 0× in live HTML (only hit is the v151 title's "infinite loop" phrase); the `bannon-caw-infinite.js` draft is workspace-only, no `BANNON_` marker. Existing CAW IS live (80× CAW, `CAW_SLOTS` 7×, `BANNON_CAW2K26_PARTS` 5×/10×) — finite slots, not infinite |
| Ring kit + chop | **Ring kit LIVE, chop LIVE** | `BANNON_RING_2K_KIT` 1× (kitGroup named in code), `BANNON_RING_GLB` 13×, `assets/ring/bannon_ring.glb` referenced in-file and → 200 live (817,952 B); `bannon_kaykit.js` → 200 (20,904 B); `turnbuckle` 61×; chop per row above |
| Already-live (unchanged) | LIVE | `BANNON_SDB2K26` 9×, `BANNON_CREATE_SHOW_2K26` 10×, `BANNON_2K26_MODES` 4×, `BANNON_GODWITHIN_ISLAND` 13×, `BANNON_UNIVERSE` 156×, `BANNON_STORY` 82×, `BANNON_GODWITHIN` 93×, `BANNON_2K26_CREATION` 12×; `BANNON_v150.src.html` still 404 (only the built file is served) |
| Still absent (unchanged) | NOT live | `BANNON_HIDDEN_PROPS` 0, `BANNON_DIVING_FINISHERS` 0, `BANNON_MOVESET_CREATOR` 0, `BANNON_COMEBACKS` 0, `BANNON_SHOW_MODE_WIRING` 0, `BANNON_2K26_RENAMES` 0 |
| Arcade | NOT live at this path | `BANNON_ARCADE` 0×; `arcade/index.html` → 404 (link `href="arcade/index.html"` exists in-file, 2×, but the target is not served) |
| Supporting JSONs live | LIVE | `assets/mocap/drive_manifest.json` 200 (4,113 B); `assets/moves/bannon_move_library.json` 200 (46,656 B); `assets/moves/combat_clip_map.json` 200 (16,215 B); `assets/moves/2k26/nonmove-motion-clips.json` 200 (353,187 B); `assets/moves/2k26/clip-joint-hashes.json` 200 (7,104 B); `manifest.json` 200 (370,136 B) |

Net vs the 00:07 UTC check: **zero change**. Same SHA, same marker counts
(within ±2 on SDB/GODWITHIN counts from counting-method differences), same
404s. Nothing regressed in the static build because nothing changed.

## 3. Regression + performance — phone_play harness

Baseline (from `bannon-617k-tris-plan.md`, Wave 5 census): **617,185 tris /
77 skinned meshes**, hosted census **75 shader programs** (budget <60),
phone budget **~150k tris** — i.e. 4.1× over budget before any fix.

### Run 1 — 01:25–01:37 UTC (INVALIDATED by my own timeout, not by the game)

`node phone_play.cjs --out …/phone-play --url …/BANNON_v150.html --seconds 30
--skip --port 8941`, killed by my `timeout 420` at harness-time ~409 s
(exit 124). What it did establish before being killed:

- Menu tappable via real touch tap at **117.33 s**, select screen at
  **143.69 s**, `gameState = fight` at **385.8 s** (start tap 375.71 s,
  start→fight 10.1 s). **These times are sandbox SwiftShader artifacts, NOT
  phone performance**: headless Chromium here has no GPU
  (`--enable-unsafe-swiftshader`, software rasterizer, 1.5 shared CPUs);
  every screenshot took >60 s and timed out. Do NOT compare 117 s / 143 s
  against any phone number.
- **0 page errors** (JS exceptions) across the whole run.
- The browser-close at t≈409 s, the "FAIL: the stick never moved the player
  within 120s of START", the 0 attacks tapped, and the empty scene census
  are all consequences of my timeout killing node — the page was already dead
  when those checks ran. **They are not findings about the game.**
- First failure: port 8931 was already in use (another lane's
  `python3 -m http.server 8931`, bannon-big-batch, pid 2454, started 01:05).
  Not killed — reran on port 8941/8942 instead.
- HTTP 404s seen in run 1 (11 distinct URLs): `assets/images/shows/buc/
  titantron.jpg` (×1), `/health` (×5), `/api/forge/characters` (×1),
  `assets/moves/clips/MADE_PANTERA_{BATTLE_ITSELF,HONEST_HOLD,
  TAIL_TIP_LUNGE}.json.jgz` + `.json` (×1 each), `assets/moves/clips/
  DIVING_HEADBUTT_GABLE__RECV.json.jgz` + `.json` (×1 each); plus 5
  `failedLocal` (raw.githubusercontent.com `clips_available.json` + the 4
  clip JSONs — unauthenticated GitHub fetch from the sandbox, expected).
  Console also showed 2× `net::ERR_CERT_AUTHORITY_INVALID` (external HTTPS
  fetch through the relay) and a COOP-over-HTTP notice (cosmetic).
- Pantera MADE clips 404 live at both `.json` and `.json.jgz` — the Pantera
  paired-throw work has no live clip files at the paths the engine requests.

### Run 2 — full phone_play rerun, timeout 1150, --seconds 15, port 8942 (FAILED: OOM + timeout, no census)

- Menu tappable 160.3 s, select shown 394.1 s (slower than run 1 — sandbox
  contention varies run to run). Screenshots again timed out at 60 s each.
- The run then died: `HARNESS ERROR cdpSession.send: Target page, context or
  browser has been closed` at the START tap, and the runtime reported
  **subprocess.oom_killed (oomKills: 1)** — a Chromium process was killed for
  memory exhaustion. `timeout 1150` then fired (exit 124). **No fight state,
  no attacks, no census.** Log: `…/phone-play2.log` (no report.json written).

### Run 3 — mini-census.cjs (lean: no screenshots, no fight loop, exit right after census)

- Navigated 4.3 s, menu tappable 142.5 s, QUICK FIGHT tapped 172.1 s, select
  shown 174 s, START tapped 316.3 s — then the `gameState === 'fight'` poll
  never returned in ~15 min of wall time (each CDP evaluate hangs for minutes
  while the main thread is saturated loading the match under SwiftShader).
  Killed by hand after ~1,230 s. **No census.** Script + log:
  `~/workspace/_live-proof-scratch/mini-census.cjs` / `mini-census.log`.

### Regression / performance verdict (honest)

- **No fresh tris / shader-program census exists.** The baseline stands
  uncompared: 617,185 tris / 77 skinned / 75 programs vs budget ~150k tris /
  <60 programs. I did NOT invent a new number, and a static GLB file-size
  sum is not a substitute for the live-scene census, so none is reported.
- **What the runs did prove:** run 1 reached `gameState = fight` with **0
  page errors** — the live build loads, menus, selects and starts a match
  under real touch taps. That is a no-regression signal for boot/playability
  (in the sandbox's slow-motion sense), not a performance measurement.
- **What the runs also surfaced (new 404s in a live match):** Pantera MADE
  clips 404 at both `.json` and `.json.jgz` under
  `assets/moves/clips/` (BATTLE_ITSELF, HONEST_HOLD, TAIL_TIP_LUNGE) and
  `DIVING_HEADBUTT_GABLE__RECV`; `assets/images/shows/buc/titantron.jpg`
  404; `/health` 404 (×5); `/api/forge/characters` 404. The Pantera 404s
  mean the Pantera paired-throw work has no live clip files at the paths
  the engine requests — that is a live content gap, not a harness artifact.
- **Timings from these runs are sandbox artifacts, not phone numbers:**
  menu 117–160 s, select 143–394 s, start→fight 10.1 s (run 1 only). All
  under SwiftShader software rendering on 1.5 shared CPUs. Do not quote
  them as the game's speed on a phone.

## 4. What is still blocked (exact blockers, plain words)

1. **No redeploy has happened.** The live build is byte-identical since
   2026-11-22 16:49:46 GMT. Tier 0, brawl arenas, choosable, CAW-infinite,
   CDG2 and the other pending bricks cannot be proven live until someone
   deploys a new build to 132.145.194.139. This is not a sandbox failure —
   the host answers fine; there is simply nothing new on it.
2. **No git checkout / no GitHub auth in this sandbox.** Private repo
   mhvnsnt/Bannon is not fetchable here (no `gh` login; raw/API return 404
   unauthenticated — confirmed again by the prior lane and by the 5
   failedLocal raw.githubusercontent fetches in the harness run). So no
   branch, PR, merge, or redeploy can be done from here.
3. **Phone census needs a real GPU or a patient VM lane — and it cannot be
   done in this sandbox.** Three attempts in this turn: (a) full phone_play
   killed by my own 420 s timeout after reaching a fight; (b) full phone_play
   rerun OOM-killed (a Chromium process died for memory; 6 GB shared limit)
   and then hit its 1150 s timeout before fight state; (c) a lean
   no-screenshot census script stuck ~15 min polling for `gameState =
   'fight'` because each CDP evaluate hangs for minutes under SwiftShader.
   Contributing causes: software rendering only (no GPU), 1.5 shared CPUs,
   /tmp 100% full (512M tmpfs — another lane's 492 MB `/tmp/rartest` is the
   bulk of it; do not delete another lane's file). For timings the owner
   trusts, the same `phone_play.cjs --url …` run must happen on a machine
   with a real GPU or on the owner's phone.
4. **CDG2 has no live home.** The mod-pack decoded clips were never given a
   deployed URL under /bannon. Landing them needs a repo-side decision on
   the path (e.g. under `assets/moves/2k26/clips-animit/` or a modded
   sibling dir) plus a redeploy — a VM/browser lane with repo access.
5. **Pantera MADE clips 404 live.** `assets/moves/clips/MADE_PANTERA_*`
   (`.json` and `.json.jgz`) and `DIVING_HEADBUTT_GABLE__RECV` are requested
   by the live engine during a match and return 404. Whoever owns the
   Pantera paired-throw work needs to land those clip files (or fix the
   request paths) and redeploy.

## 5. Runbook for the VM/browser lane (go straight, no re-discovery)

```sh
# 0. Machine: git checkout of mhvnsnt/Bannon (branch muse/web-upgrade or the
#    landing branch), gh authed, node 24 + playwright chromium installed.
# 1. Land the pending bricks per ~/workspace/bannon-tier0-landing-pack/README.md
#    (append_bricks_FIXED.py --check, then run, grep markers x1 in both
#    BANNON_v150.html and BANNON_v150.src.html, harness gates, ONE PR, merge).
# 2. Redeploy to 132.145.194.139:/bannon/ (nginx). Verify immediately:
curl -sI http://132.145.194.139/bannon/BANNON_v150.html   # expect 200, new Last-Modified
curl -s http://132.145.194.139/bannon/BANNON_v150.html | sha256sum
#    SHA must DIFFER from cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c.
#    If the first curl truncates, re-fetch with curl -C - until size = Content-Length.
# 3. Static census (fast, no browser):
grep -o -F 'BANNON_2K26_TIER0' BANNON_v150_live.html | wc -l   # expect 1
#    + same for BANNON_BRAWL_ARENAS, BANNON_CHOOSABLE_2K26, BANNON_HIDDEN_PROPS,
#      BANNON_DIVING_FINISHERS, BANNON_MOVESET_CREATOR, BANNON_COMEBACKS
#    Probe: assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json (was 404),
#    assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json (was 404),
#    assets/moves/2k26/clips-animit/17926A6CD2694320.json (chop, was 200).
# 4. Phone census (needs GPU machine; allow ~10 min wall for the hosted build):
cd <repo>/tools/harness   # or ~/workspace/bannon-list5-opt/phone-play in sandbox
node phone_play.cjs --out /tmp/phone-play --url http://132.145.194.139/bannon/BANNON_v150.html --seconds 30 --skip
#    Do NOT wrap in `timeout 420` — the hosted build needs ~400 s to reach a
#    fight under SwiftShader, ~less on GPU. Use timeout 1200.
#    Do NOT reuse port 8931 if another lane's http.server holds it (check `ss -ltnp`).
#    Read report.json: census.tris / census.skinned / census.renderer.programs
#    vs baseline 617,185 tris / 77 skinned / 75 programs; budget 150k tris / <60 programs.
#    Screenshots time out under SwiftShader — that is expected there, not a game bug.
# 5. Phone check by hand (owner's phone): menu → Quick Fight → select →
#    START → joystick moves the player, each attack button changes state and
#    hurts the opponent. That is the only timing proof that counts.
```

## Appendix — probe log (this turn)

- `curl -I BANNON_v150.html`: 200, 5,614,597 B, Last-Modified Sun, 22 Nov
  2026 16:49:46 GMT, ETag "6b031d2a-55ac05", nginx/1.24.0.
- Full download SHA256 cb20104b… (matches 00:07 and 00:39 UTC checks).
- 404s (162 B bodies): Tier 0 JSON ×2 paths, CDG2 clip, nm clips-manifest,
  BANNON_v150.src.html, tools/bricks-2k26/BANNON_2K26_TIER0.html,
  arcade/index.html.
- 200s: clips-manifest.json (35,662 B, 97 entries), chop clip
  17926A6CD2694320.json (479,180 B), move-clip-linkage.json (3,500,441 B,
  8,167 entries, CDG2 hash 0×), ring GLB (817,952 B), kaykit.js (20,904 B),
  drive_manifest.json (4,113 B), bannon_move_library.json (46,656 B),
  combat_clip_map.json (16,215 B), nonmove-motion-clips.json (353,187 B),
  clip-joint-hashes.json (7,104 B), manifest.json (370,136 B).
- Harness run 1: `~/workspace/_live-proof-scratch/phone-play/report.json`,
  log `~/workspace/_live-proof-scratch/phone-play.log` (exit 124, my timeout;
  reached fight, 0 page errors, no census).
- Harness run 2: `~/workspace/_live-proof-scratch/phone-play2.log` (exit 124
  + OOM kill, died at START tap, no report.json, no census).
- Mini census: `~/workspace/_live-proof-scratch/mini-census.cjs`,
  `mini-census.log` (killed by hand ~1,230 s, stuck polling for fight state,
  no census.json).
- /tmp 100% full at end of runs (512M tmpfs; bulk is another lane's
  `/tmp/rartest`, 492 MB — left alone).
