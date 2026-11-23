# Bannon landed-show record

Date: 2026-11-22 late evening EST / 2026-11-23 UTC. Lane: landed-show proof.
Show folder: `~/workspace/bannon-landed-show/` (INDEX.md inside it is the
per-feature record). This file is the lane's work record.

## 1. Live build check (2026-11-23 01:17 UTC)

URL: http://132.145.194.139/bannon/BANNON_v150.html
Result: HTTP 200, nginx/1.24.0, Content-Length 5,614,597 B,
Last-Modified Sun, 22 Nov 2026 16:49:46 GMT, ETag "6b031d2a-55ac05",
sha256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c,
80,092 lines. Title tag says v151 ("combat-freeze fix: angle-wrap infinite
loop") though the file is named v150.

Marker grep (exact counts over the downloaded file):
- BANNON_BRAWL_ARENAS 0 — NOT in live build.
- BANNON_CHOOSABLE 0 — NOT in live build ("choosable" 0 anywhere, any case).
- BANNON_2K26_TIER0 0 — NOT in live build.
- BANNON_CAS_SWAP 0, BANNON_HAIR 0, BANNON_BRAWL 0 — NOT in live build.
- CAW_INFINITE / BANNON_CAW_INFINITE 0 — NOT in live build. The 9
  "infinite" hits are CSS animations, the match time-limit default, and
  body-type text.
- BANNON_CLIPS2K26 6 — IN live build, v1.0.0, PR #231 (97 clips, 26 motions,
  71.1 MB), lazy lookup over assets/moves/2k26/clips-animit/clips-manifest.json
  and move-clip-linkage.json (8,167 moves). Lookup code, not proof of playback.
- "4662" 0 — chop clip id not present as a string.
- "Reach - Chop" 1 — IN live build by name + clip hash 17926A6CD2694320, used
  for BOTH stance (frame 0, 12.8 deg from bind) and strike.
- BANNON_RING_2K 27 hits, BANNON_RING_GLB 13 — IN live build ("real 2K26 ring
  kit as the default ring").
- BANNON_STORY 82 — IN live build as logic only (relationships/turns etc.).
- "brawl" 329 hits, all generic (guard styles, backstage-brawl escalation,
  boss stages) — NOT the arena picker brick.
- No #408 / #411 / #412 markers found. Consistent with the brief: stale,
  not redeployed since those PRs merged to web-upgrade.

Conclusion: live in a real match is still ring kit + chop (hash
17926A6CD2694320). Nothing else in this show folder is live. No faking.

## 2. What was built

`~/workspace/bannon-landed-show/` with story/ (6 files copied, md5-verified),
moves/ (6 files copied, md5-verified), cas/ (6 new stills + 4 diagnostics),
brawl/ (3 new stills), render/ (2 render pages), INDEX.md.

New renders (all 1280x720, three.js r128 vendored, Playwright/SwiftShader
headless Chromium, served from ~/workspace on 127.0.0.1:8901, server stopped
afterwards):
- CAS: render/cas-show.html — bind-pose mesh-overlay method (both GLBs at
  same origin/scale, visibility toggles only; NOT a skinned rebind, NOT a
  CAS UI). Shots: Finn hair on Enzo (+ Enzo baseline control), Elias tops on
  Finn (+ Finn baseline control), Enzo head full-beard + clean-shaven.
- Brawl: render/brawl-show.html — brick's own buildStandInStage() primitives
  embedded verbatim (floor + 4 walls + 1.2 m prop cubes + markers). Shots:
  backstage, warehouse, oval-office. First camera attempt failed eye-check
  (wall exteriors only); re-shot from a steep high angle.
- Beard diagnostics (4 shots) proved facial hair lives on M_Combinations on
  both Finn (goatee) and Enzo (full beard): hiding M_Combinations removes it;
  hiding M_Head leaves it floating; hiding M_Hair leaves it. No separate
  M_Beard mesh exists on any GLB (also verified by GLB JSON parse: 0 images,
  0 animations per GLB).

Eye-check verdicts (all stills viewed by eye this lane): see INDEX.md §1–§4.
Passes: B1-01 apex + impact; B1-04 hold + slam (partial); Kamigoye setup +
press (best paired shots); CDG2 impact + f207 (motion proof only); Rainmaker
f169 + f304 (attacker motion only, receiver in bind pose); CAS hair swap +
both baselines + Elias tops + both beard heads; all 3 brawl stand-ins.
Rejects: stinger-splash f205 (receiver out of frame), powerbomb-h-bomb-1 f203
(weak; B1-04 better), 00-bind-pose (never a move), first brawl camera angle,
first enzo-head label ("clean-shaven" while bearded) and second label
("baked into the head mesh" — disproved by the M_Head diagnostic).

Corrections found by verification (not hidden):
- b1-04-powerbomb_PARTIAL_23frames_1.5s.mp4 contains 1 frame / 0.067 s per
  ffprobe -count_frames, not 23 frames / 1.5 s as its name claims.
- B1-01/B1-04 stills carry the known white-spike artifact on the lying
  receiver (also in source SHOW-RECORD.md).
- The mod-move paired placement is NOT proven (spliced clip origins; Finn
  ends 4.2 m away in -Z, 133 cm below mat in raw decode).
- Beard stages stubble/short/medium/long are NOT renderable: beard is
  all-or-nothing on M_Combinations; no intermediate geometry, 0 textures.
  Clean-vs-full is the only renderable beard comparison.
- No picker UI exists for brawl arenas (headless brick only); no mock UI was
  rendered. Weapons/props are text only; the "Resolute Desk" is a 1.2 m cube.

## 3. Phone census — attempted, NOT possible

`device.list` returned `{"devices":[]}` — zero paired devices. No phone
could be asked to load the live build. No census exists; none was invented.
Subagent lanes also have no live browser; the live-build check above is a
plain HTTP fetch + grep, not a browser visit.

## 4. Incidents / environment notes

- /tmp is a 512M tmpfs and was 100% full during this lane (492M held by
  /tmp/rartest, another lane's files — not touched). Three diagnostic
  screenshots first failed with "OSError: No space left on device" writing
  0-byte PNGs to /tmp; re-ran with outputs in ~/workspace and they succeeded.
  The live-build download (/tmp/bannon_v150.html) was deleted afterwards;
  its numbers are recorded in §1 above and in INDEX.md §0.
- The render server (python http.server 8901) was started for this lane and
  stopped at the end (curl confirms port closed). Other lanes' servers
  (8931, 8791) were left running.
- A `pkill -f "http.server 8901"` also SIGTERM'd its own exec shell (pattern
  matched the command line); the server was confirmed stopped afterwards.

## 5. Open items for the parent / owner

- Redeploy is the blocker for everything being "live": PRs #408 (brawl
  arenas), #411 (choosable), #412 (CAW infinite) are merged to web-upgrade
  but have zero trace in the live HTML.
- Beard stages need a separate beard mesh per stage or a head texture;
  nothing in the 4 GLBs in hand can show stubble/short/medium/long.
- Brawl arenas need real geometry (all 48 glb: null) and a picker UI before
  there is anything in-game to screenshot.
- The 1-frame powerbomb "video" should be re-encoded or renamed upstream;
  its filename overclaims 23 frames / 1.5 s.
