# Bannon — live playable build + append readiness audit

Fresh audit, 2026-11-23 01:56–02:08 UTC (2026-11-22 20:56–21:08 EST).
No stale numbers reused: every figure below was re-fetched / re-run in this audit.
Live build was never written to — all append work ran on a workspace copy only.

## 1. Live build facts

- URL fetched: `http://132.145.194.139/bannon/BANNON_v150.html`
- Fetch time: 2026-11-23 01:56:20 UTC, curl, 4.59 s
- HTTP: **200 OK**, Server `nginx/1.24.0 (Ubuntu)`, `Content-Type: text/html`
- Size: **5,614,597 bytes** (Content-Length matches download)
- SHA-256: `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
- Last-Modified: `Sun, 22 Nov 2026 16:49:46 GMT`
- ETag: `"6b031d2a-55ac05"`
- Headers also set: `Cross-Origin-Embedder-Policy: require-corp`,
  `Cross-Origin-Opener-Policy: same-origin`, `Accept-Ranges: bytes`
- Saved copy: `~/workspace/bannon-audit-live/BANNON_v150.live.html`
  (re-verified SHA `cb20104b…` at 02:08 UTC, after the sim — live untouched)
- Version confusion inside the file (not a fetch error):
  filename is v150, but `VERSION = (window.BANNON_VERSION = 'v160')` (1 occurrence),
  and the AI orientation block header still says `BANNON ENGINE — AI ORIENTATION
  BLOCK v116`, `File: BANNON_v116_FIXED__6_.html`. Do not trust the filename
  or the orientation header as the version; the in-file source of truth is v160.

## 2. Marker census in the live engine (occurrence counts, not line counts)

Counts below are substring occurrences. Where line counts differ they are noted,
because `grep -c` counts lines: CLIPS2K26 7 occurrences / 6 lines,
BANNON_RING_2K 8 occurrences / 7 lines, chop hash 2 occurrences / 1 line.

| Marker | Live occurrences |
|---|---|
| `<!-- BANNON_2K26_TIER0` | 0 |
| `<!-- BANNON · 2K26_TIER0` (space form) | 0 |
| `<!-- BANNON · 2K26 SDB STRINGS` | 1 |
| `<!-- BANNON · 2K26 ENTRANCE` | 1 |
| `<!-- BANNON · 2K26 CHAMPIONSHIPS` | 1 |
| `<!-- BANNON · 2K26 MATCH TYPES` | 1 |
| `<!-- BANNON · 2K26 CREATION SUITE EXTENDED` | 1 |
| `<!-- BANNON · 2K26 MODES` | 1 |
| `<!-- BANNON · 2K26 RENAMES` | 0 |
| `<!-- BANNON · 2K26 MODE SCREENS` | 0 |
| `<!-- BANNON · 2K26 SETTINGS` | 0 |
| `<!-- BANNON · 2K26 HUDS` | 0 |
| `<!-- BANNON · 2K26 CREATION —` (em-dash) | 0 |
| `<!-- BANNON · 2K26 CREATION` (bare, prefix of EXT header) | 1 |
| `<!-- BANNON · SHOW MODE WIRING` | 0 |
| `<!-- BANNON · HIDDEN ASSETS` | 0 |
| `BANNON_RING_NSIDED — six-sided and eight-sided ring GLBs` | 0 |
| `<!-- BANNON · CHOOSABLE 2K26` | 0 |
| `<!-- BANNON · CHOOSABLE CREATION` | 0 |
| `<!-- BANNON · CHOOSABLE CATALOGS` | 0 |
| `BANNON_MOVESET_CREATOR — moveset-creator wiring` | 0 |
| `BANNON_BRAWL_ARENAS` | 0 |
| `BANNON_CHOOSABLE_2K26` | 0 |
| `CAW-INFINITE` | 0 |
| `BANNON_CLIPS2K26` | 7 |
| `17926A6CD2694320` (chop/Stance hash) | 2 |
| `window.BANNON_2K26_CREATION =` | 0 |
| `BANNON_CAW2K26_PARTS` | 7 |
| `BANNON_ISLAND_CONTENT` | 7 |
| `BANNON_SDB2K26` | 9 |
| `BANNON_RING_2K` (any) | 8 |
| `TIER0` / `tier0` (any) | 0 / 0 |
| `CHOOSABLE` (any) | 0 |
| `BRAWL` (any word) | 68 occurrences / 60 lines, but no `BANNON_BRAWL_ARENAS` object |

### What is live now

- **6 of the 19 fixed-list bricks are live, exactly x1 each:** SDB STRINGS,
  ENTRANCE, CHAMPIONSHIPS, MATCH TYPES, CREATION SUITE EXTENDED, MODES.
- **CLIPS brick is live, v1.0.0:** header
  `BANNON_CLIPS2K26 v1.0.0 — runtime lookup over the decoded WWE 2K26 animation
  clips (PR #231: 97 clips landed, 26 motions, 71.1 MB — strikes, chokeslams,
  ground reversals, powerbombs, suplexes, clotheslines, chop, 1 entrance)`.
  It is a lookup-only brick: `toBannonClip()` returns
  `{ok:false, reason:'retarget-pending'}` — no retarget onto Bannon's rig,
  never touches `loadClipFor` or `STUDIO.clips`. Kill switch
  `window.BANNON_CLIPS2K26_ENABLED = false`.
- **Real 2K26 ring kit is live:** `BANNON_RING_2K` — loads the real 2K26
  ring-kit GLBs as the default ring, with `setMode` / `setEnabled` /
  `setApron` / `setBarricade` / `setPosts`, kill switch
  `BANNON_RING_2K.setEnabled(false)` restoring the procedural path.
  (This is the ring *kit*, not the N-sided ring brick — see §5.)
- **Chop / stance is live:** `var STANCE = '17926A6CD2694320',
  STRIKE = '17926A6CD2694320';` — the same hash for both, on one line,
  i.e. 2 occurrences. Context: "fighting stance 12.8 deg from bind …
  an attack plays the 2K26 strike", clip 4662 'Reach - Chop' per prior work.
- CAW parts brick (`BANNON_CAW2K26_PARTS`, 7 occ.) and Island content brick
  (`BANNON_ISLAND_CONTENT`, 7 occ.) are also present in the live engine.
  Neither is in the 19-brick append list.

### What is NOT live

- TIER0 brick: 0. The words `TIER0` / `tier0` occur **nowhere** in the live file.
- Modes x4 (RENAMES, MODE SCREENS, SETTINGS, HUDS): 0 each.
- CREATION brick: 0. The single bare-`CREATION` hit is the EXT header itself;
  `window.BANNON_2K26_CREATION =` is 0, confirming the brick is genuinely absent
  (the EXT brick only holds defensive references to it).
- SHOW MODE WIRING, HIDDEN ASSETS, RING_NSIDED, CHOOSABLE x3,
  MOVESET_CREATOR: 0 each.
- BRAWL_ARENAS: 0 (`BRAWL` appears 68 times in other contexts, no brawl-arenas object).
- CHOOSABLE_2K26 object, CAW-INFINITE: 0 each.

## 3. Tier 0 JSON paths — probe verdict: NOT live as a set

Probed 2026-11-23 02:03 UTC against `http://132.145.194.139/bannon/…`.
All 404 bodies are identical nginx 162-byte pages
(SHA-256 `766c1d6bcb81d3e9…`).

| Live path | HTTP | Size (B) | SHA-256 (first 16) | Note |
|---|---|---|---|---|
| `assets/moves/2k26/clips-animit/clips-manifest.json` | 200 | 35,662 | `5cf910dcde5c5349` | 97 entries, see §4 |
| `assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json` | **404** | 162 | `766c1d6bcb81d3e9` | CDG2 clip, see §4 |
| `assets/moves/2k26/clips-animit/5CD13FDCA555CD75.json` | 200 | 61,743 | `e9b1f99cacc40336` | stock clip, control probe |
| `assets/moves/2k26/clip-joint-hashes.json` | 200 | 7,104 | `9f8abbfb0f3afa75` | 175 joints |
| `assets/moves/2k26/move-clip-linkage.json` | 200 | 3,500,441 | `8a35d28ccd9739c9` | 8,167 moves |
| `assets/moves/2k26/nonmove-motion-clips.json` | 200 | 353,187 | `ef0a06c0f1d43a8c` | 292 entries |
| `assets/creation/wwe2k26-tier0-teams.json` | **404** | 162 | `766c1d6bcb81d3e9` | Tier 0 |
| `assets/creation/wwe2k26-tier0-entrance-assignments.json` | **404** | 162 | `766c1d6bcb81d3e9` | Tier 0, 631 sets in repo |
| `assets/modes/wwe2k26-universe-data.json` | **404** | 162 | `766c1d6bcb81d3e9` | Tier 0 |
| `assets/modes/wwe2k26-mygm-stars.json` | 200 | 45,868 | `072fdd9d8b15e125` | 479 stars, 63 phrases — the one Tier 0 file that IS live |
| `assets/matchtypes/wwe2k26-match-creator-tables.json` | **404** | 162 | `766c1d6bcb81d3e9` | Tier 0 |
| `assets/data/wwe2k26-tier23-tables.json` | **404** | 162 | `766c1d6bcb81d3e9` | Tier 0/2-3 |
| `assets/creation/wwe2k26-caw-parts.json` | 200 | 2,286,759 | `9c1117520821c697` | 14,440 parts, 54 categories |
| `assets/data/wwe2k26-sdb/_manifest.json` | 200 | 6,564 | `04cde16a2a00abea` | 12 files, 714,104 strings |

Tier 0 path verdict: **5 of the 6 Tier 0-family JSONs probed are 404**
(teams, entrance-assignments, universe-data, match-creator-tables,
tier23-tables). Only `wwe2k26-mygm-stars.json` is live (200).
The TIER0 brick itself (`BANNON_2K26_TIER0.html`, 146,246 B, verified copy)
contains **zero `fetch()` calls** — its decoded tables are embedded inline
as `DATA` — but its header lists exactly those JSON registries
(`assets/creation/wwe2k26-tier0-*.json`,
`assets/matchtypes/wwe2k26-match-creator-tables.json`,
`assets/modes/wwe2k26-universe-data.json` + `wwe2k26-mygm-stars.json`,
`assets/data/wwe2k26-tier23-tables.json`), and its consumers
(choosable `loadTier0`) fetch them at runtime. So the brick being absent
*and* its JSONs being 404 are two separate, both-true gaps: appending the
brick alone does not make the Tier 0 JSONs live — the deploy tree must also
carry `assets/creation`, `assets/modes`, `assets/matchtypes`, `assets/data`
Tier 0 files.

## 4. Clips manifest + CDG2 clip

- **Live manifest** (`clips-manifest.json`, 35,662 B, SHA
  `5cf910dcde5c5349f1b5e5586d5976c57589677971fb8a1956505f214d787f9d`):
  97 entries, `clips: 97`, `total_bytes: 71,066,320`. First entry
  `5CD13FDCA555CD75` (motion 23, Ground Reversal), last entry
  `C67E01B1A3514C52` (motion 65535, Entrance 8407 body). **CDG2 absent.**
- **Verified (workspace) manifest**
  (`bannon-append-wire/verified/assets/moves/2k26/clips-animit/clips-manifest.json`,
  104 KB, SHA `71eba07f96e5c6adabc8c2d8f7276941623f0376a3a5e058dba96e63363769e2`):
  **234 entries** (97 stock PR #231 + 137 mod-pack rows / 135 files),
  `unique_files: 232`, `total_bytes: 217,554,436`. Live ≠ verified.
- **CDG2 clip** `3F4D42E950B75DE4.json`: **404 live** (162 B nginx body).
  Verified manifest entry: `clip_hash 3F4D42E950B75DE4`, motion 54889,
  move `Coup De Grace 2`, pack `dexter`, 346 frames, 60 fps, 5.767 s,
  73 tracks, `file: 3F4D42E950B75DE4.json`, expected **1,216,131 bytes**,
  source `Debut Pack - South and Dex/Coup De Grace 2/…/Clip #54889
  [45139a000].clip` (archive `dexter-move-pack.zip`).
  The 404 is consistent, not a stray failure: CDG2 is a mod-pack clip,
  and the live manifest is the 97-stock set only, so no mod-pack clip
  file is expected to be deployed yet.
- Control probe: stock clip `5CD13FDCA555CD75.json` is **200, 61,743 B**,
  matching its manifest `bytes: 61743` — the clips dir itself is deployed,
  only the mod-pack files are missing.

## 5. Fixed 19-brick append simulation (fresh copy, live untouched)

- Script: `append_bricks_choosable.py` (unified FIXED script, 19 bricks,
  exact-marker table, standalone-doc guard, `--check` dry run) — copy in
  `~/workspace/bannon-audit-live/sim/append_bricks_choosable.py`.
- Sim dir: `~/workspace/bannon-audit-live/sim/` (NOT /tmp — /tmp was full).
  Engine under test: fresh copy of the live download
  (`BANNON_v150.html`, SHA `cb20104b…` before the run).
  `BANNON_v150.src.html` was **not** present in the sim, so the script
  reported `SKIP (missing): BANNON_v150.src.html` on every run — the real
  run must be applied to both engine files; this sim only proves the
  v150 file.
- Brick sources used (real files, not the /tmp stubs — see §6):
  15 from `bannon-append-wire/verified/tools/bricks-2k26/` (TIER0, SDB,
  ENTRANCE, CHAMPIONSHIPS, MATCHTYPES, CREATION_EXT, MODES, RENAMES,
  MODE_SCREENS, SETTINGS, HUDS, CREATION, CHOOSABLE x3);
  SHOW_MODE_WIRING 42,566 B from
  `bannon-append-wire/verified/tools/show-mode-wiring/`;
  HIDDEN_ASSETS fragment 2,214 B from `bannon-show-mode-wiring/`;
  RING_NSIDED 36,086 B from `bannon-rings-6-8/wiring/`;
  MOVESET_CREATOR standalone doc 91,710 B from
  `bannon-land-all/tools/moveset-creator/`.
- `--check` (dry run, exit 0, engine byte-identical afterwards):
  already-has x6, WOULD append x12, moveset creator refused as standalone x1.
  Matches the choosable lane's TEST_RESULTS (141/141) exactly in structure.
- **Run 1 (real, exit 0):** already-has x6 (the 6 live bricks),
  **appended 12 bricks**, SHA `9ae2a0e478879580…` (full:
  `9ae2a0e47887958078dc21bb8ef40235d89892082dd75e04e7d82b0b69a19bd3`).
  Size **5,614,597 → 6,063,532 bytes, delta +448,935** — exactly the sum
  of the 12 appended brick files (TIER0 146,246 + RENAMES 7,997 +
  MODE_SCREENS 47,124 + SETTINGS 21,674 + HUDS 13,229 + CREATION 45,941 +
  SHOW_MODE_WIRING 42,566 + HIDDEN_ASSETS 2,214 + RING_NSIDED 36,086 +
  CHOOSABLE_2K26 43,619 + CHOOSABLE_CREATION 23,093 + CHOOSABLE_CATALOGS
  19,146 = 448,935; no extra bytes).
  Appended, in order: TIER0, RENAMES, MODE_SCREENS, SETTINGS, HUDS,
  CREATION, SHOW_MODE_WIRING, HIDDEN_ASSETS, RING_NSIDED,
  CHOOSABLE_2K26, CHOOSABLE_CREATION, CHOOSABLE_CATALOGS.
- **Run 2 (idempotency, exit 0):** already-has x18, **no changes**,
  size still 6,063,532, SHA unchanged `9ae2a0e478879580…`.
- Marker counts, run-0 (live copy) → after run 1 + run 2:

| Marker | Before | After |
|---|---|---|
| TIER0 | 0 | 1 |
| SDB / ENTRANCE / CHAMPIONSHIPS / MATCH TYPES / CREATION_EXT / MODES | 1 each | 1 each |
| RENAMES / MODE_SCREENS / SETTINGS / HUDS | 0 each | 1 each |
| CREATION (em-dash) | 0 | 1 |
| SHOW MODE WIRING / HIDDEN ASSETS / RING_NSIDED | 0 each | 1 each |
| CHOOSABLE 2K26 / CREATION / CATALOGS | 0 each | 1 each |
| MOVESET_CREATOR | 0 | **0** |

- **Moveset creator is the only brick that does not land:** the script
  refuses it every run — `SKIP (standalone doc, never appended
  byte-identically) … extract <script> body into an append fragment first`.
  Its marker stays x0. (A 132,184 B fragment copy exists in
  `bannon-big-batch/BANNON_MOVESET_CREATOR.html`, but its header is
  `<!-- BANNON · MOVESET CREATOR — …`, not the script's marker
  `BANNON_MOVESET_CREATOR — moveset-creator wiring`, so the script's
  marker guard would abort if that file were substituted — conversion
  of the standalone doc into a fragment carrying the script's marker
  is still owed.)
- Logs: `sim/check.log`, `sim/run1.log`, `sim/run2.log`;
  post-run engine `sim/BANNON_v150.html`, pre-run copy `sim/BANNON_v150.run0.html`.
- Not verified in this sim: `node --check` on the extracted appended
  scripts, and any browser / play test of the appended engine.

## 6. Stubs vs real repo files

### The 19 bricks in the sim

| Brick | Size (B) | SHA-256 (first 12) | Classification |
|---|---|---|---|
| BANNON_2K26_TIER0.html | 146,246 | `88ae1b15e265` | real, verified/tools/bricks-2k26/ |
| BANNON_SDB2K26.html | 9,484 | `87eba5175686` | real, verified/tools/bricks-2k26/ (already live) |
| BANNON_2K26_ENTRANCE.html | 88,692 | `67af6dd0f414` | real, verified (already live) |
| BANNON_2K26_CHAMPIONSHIPS.html | 12,358 | `f9ca78612526` | real, verified (already live) |
| BANNON_2K26_MATCHTYPES.html | 9,619 | `27274ac6a40c` | real, verified (already live) |
| BANNON_2K26_CREATION_EXT.html | 9,036 | `f41ad175a648` | real, verified (already live) |
| BANNON_2K26_MODES.html | 13,632 | `64d3b7f37c5e` | real, verified (already live) |
| BANNON_2K26_RENAMES.html | 7,997 | `3d0a7ef06b82` | real, verified |
| BANNON_2K26_MODE_SCREENS.html | 47,124 | `335c298007d7` | real, verified |
| BANNON_2K26_SETTINGS.html | 21,674 | `2aeb81a3f5b3` | real, verified |
| BANNON_2K26_HUDS.html | 13,229 | `d02443a4617f` | real, verified |
| BANNON_2K26_CREATION.html | 45,941 | `acc942a8fb86` | real, verified |
| BANNON_SHOW_MODE_WIRING.html | 42,566 | `de93b9a8d005` | real fragment, verified/tools/show-mode-wiring/ (NOT in tools/bricks-2k26/) — DRAFT per its header |
| BANNON_HIDDEN_ASSETS.html | 2,214 | `772f1f53374c` | real fragment (show-mode-wiring / tier0-landing-pack copies, identical) — NOT in tools/bricks-2k26/. Note: a *different* 1,614 B `<!DOCTYPE html>` draft of the same name exists (land-all / push-staging / wiring-hidden-assets) and was NOT used; it fails the marker guard (marker absent) and is standalone. |
| BANNON_RING_NSIDED.html | 36,086 | `5538cbb77fd9` | real fragment, 6 identical workspace copies (rings-6-8/wiring used) — NOT in tools/bricks-2k26/ |
| BANNON_CHOOSABLE_2K26.html | 43,619 | `2d982d3ada64` | real, verified (identical in choosable-bricks dir) |
| BANNON_CHOOSABLE_CREATION.html | 23,093 | `aea14db5326a` | real, verified (identical in choosable-bricks dir) |
| BANNON_CHOOSABLE_CATALOGS.html | 19,146 | `d40a8f639116` | real, verified (identical in choosable-bricks dir) |
| BANNON_MOVESET_CREATOR.html | 91,710 | `eb11797e0f8d` | real file but a **standalone document** (`<!DOCTYPE html>`), refused by the script — conversion owed, not a fragment |

So: **18 of 19 are real appendable fragments; 1 (moveset creator) is a real
file in the wrong shape.** None of the 19 in this sim is a stub.

### The /tmp/bsmw fixtures — stubs, NOT used in the sim

`/tmp/bsmw/` held 7 files (`brick_*.src`, 235–413 B each), created
2026-11-23 01:35 UTC: TIER0, CHAMPIONSHIPS, CREATION, CREATION_EXT,
ENTRANCE, MATCHTYPES, MODES. Each contains only a header comment plus a
`<script>` note saying it is a "reconstructed fixture" — no brick body.
They are header-only stubs, not sources. They were **copied** to
`~/workspace/bannon-audit-live/bsmw-fixtures/` (7 files, contents verified
identical) and the originals left in `/tmp/bsmw/` untouched. The sim above
used the real brick files listed in the table, not these stubs. If anyone
ran the append with the .src files as bricks, 7 near-empty stubs would be
appended — do not do that.

## 7. /tmp state

- At audit start (01:56 UTC): **100% full** — tmpfs 512M, 512M used,
  204K avail (308K avail at ~02:06). The bsmw fixtures are only 28K and
  are not the cause.
- Dominant occupant at start: `/tmp/rartest/CleanSuds.cak`,
  1,191,773,322 bytes on disk (`du` 492M). Next: `/tmp/bannon-sync-sim`
  12M (two 5,781,902 B engine copies), `/tmp/spike-diag*` ~3M combined,
  many ~280K `jarvis-tool-output-*.txt` files, ~70 `bankcheck-*.json` files.
- At 02:08 UTC, without any deletion by this lane: **4% used** — 20M used,
  493M avail. `/tmp/rartest/` no longer exists; the 1.19 GB .cak is gone.
  Something external (another lane / system cleanup) freed it between
  02:06 and 02:08. This lane deleted nothing in /tmp.
- Consequence for this audit: the sim and all probe outputs were written
  to `~/workspace/bannon-audit-live/` (home disk 150G, 29% used, 107G avail),
  not /tmp, so the earlier fullness did not affect the results — except
  that the live-fetch header file briefly lived in /tmp
  (`/tmp/bannon-v150-headers.txt`, 334 B) and a copy is now at
  `~/workspace/bannon-audit-live/live-headers.txt`.

## 8. Bottom line for the unblock

1. Live engine is the 6-brick + clips + ring-kit + CAW-parts + island build
   (v160 inside a v150 filename). TIER0, the 4 modes bricks, CREATION,
   show-mode wiring, hidden assets, N-sided ring, choosable x3, moveset
   creator, and brawl arenas are all absent.
2. Tier 0 is doubly blocked: brick absent AND 5/6 of its JSONs 404 live
   (mygm-stars is the sole live exception). Appending the brick alone is
   not enough; the deploy tree must carry the Tier 0 JSONs too.
3. Clips: live manifest is the 97-stock set only; CDG2 (mod-pack, motion
   54889, expected 1,216,131 B) 404s live, as do — by the same logic — the
   other 137 mod-pack rows in the verified 234-entry manifest.
4. The fixed 19-brick append is proven idempotent on a fresh live copy:
   run 1 appends exactly 12 bricks (+448,935 B, marker x1 each), run 2
   appends nothing, SHA stable. The only non-landing brick is the
   moveset creator (standalone doc — fragment conversion owed).
5. The real run still needs: the moveset-creator fragment conversion, the
   `.src.html` engine applied alongside v150, the Tier 0 JSONs in the
   deploy tree, `node --check` + a play-test of the appended engine,
   and the actual repo PR / redeploy (none of that was done here).
