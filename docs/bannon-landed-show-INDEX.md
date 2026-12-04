# Bannon — Landed Show Proof (eye-checked)

Date: 2026-11-22 late evening EST / 2026-11-23 UTC. Lane: landed-show proof.
Folder: `~/workspace/bannon-landed-show/`

## The one rule for everything below

- **LIVE** = in the live build at `http://132.145.194.139/bannon/BANNON_v150.html`
  (checked 2026-11-23 01:17 UTC, see §0). Almost nothing here is LIVE.
- **WORKSPACE** = proven in the workspace only (headless brick, demo renderer,
  or mesh-overlay render). Never shown as live, never shown as finished.
- **UNTEXTURED-STANDIN** = the wrestler models render white/untextured in every
  still (the GLBs carry 0 embedded textures/images). Hair/beard show as dark
  geometry only. Below the "as good as 2K files" bar — never present as finished.
- A bind pose is never presented as a move. `00-bind-pose.png` was deliberately
  NOT copied in. The CAS full-body shots ARE bind poses — they are labelled
  "bind-pose mesh overlay", i.e. a parts check, not a move.
- Every still below was looked at by eye in this lane. Verdicts are per-file.

## §0 — What is in the live build NOW (proven 2026-11-23 01:17 UTC)

Fetch: HTTP 200, nginx/1.24.0, `Content-Length: 5614597` (5,614,597 B),
`Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`, ETag `"6b031d2a-55ac05"`,
sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`.
Title tag says **v151** ("combat-freeze fix: angle-wrap infinite loop") while the
file is named `BANNON_v150.html` — version-name mismatch, recorded as found.

Marker grep over the downloaded 5,614,597 B / 80,092 lines:

| Marker | Count | Verdict |
|---|---|---|
| `BANNON_BRAWL_ARENAS` | 0 | NOT in live build |
| `BANNON_CHOOSABLE` | 0 | NOT in live build (`choosable` 0 anywhere, any case) |
| `BANNON_2K26_TIER0` | 0 | NOT in live build |
| `BANNON_CAS_SWAP` | 0 | NOT in live build |
| `BANNON_HAIR` | 0 | NOT in live build |
| `BANNON_BRAWL` | 0 | NOT in live build |
| `CAW_INFINITE` / `BANNON_CAW_INFINITE` | 0 | NOT in live build. The 9 `infinite` hits are CSS animations, the match time-limit default ("time limit defaults to INFINITE"), and body-type text — none of them is CAW slots. |
| `BANNON_CLIPS2K26` | 6 | IN live build — v1.0.0 lookup brick, PR #231: 97 clips, 26 motions, 71.1 MB; lazy-loads `assets/moves/2k26/clips-animit/clips-manifest.json` + `move-clip-linkage.json` (8,167 moves). Lookup code only — not proof the clips play in a match. |
| `4662` (chop clip id) | 0 | NOT in live build as a string. |
| `Reach - Chop` | 1 | IN live build — by NAME + clip hash `17926A6CD2694320`, used for BOTH stance (frame 0, "a measured fighting stance 12.8 deg from bind") and strike (`STANCE = '17926A6CD2694320', STRIKE = '17926A6CD2694320'`). The live chop is real by name/hash, not by the id 4662. |
| `BANNON_RING_2K` / `BANNON_RING_GLB` | 27 / 13 | IN live build — "the REAL WWE 2K26 ring kit as the default ring" (mat, aprons, posts, turnbuckles, skinned ropes, barricades, floor, Titantron); procedural ring stays as fallback. |
| `BANNON_STORY` | 82 | IN live build as LOGIC (relationships/turns, booking, career aging). The B1-01/B1-04 rendered cutscenes in §1 are NOT in the live build — they are workspace demo-renderer frames. |
| `brawl` (any case) | 329 | Generic word only (brawler guard styles, backstage-brawl escalation, boss stages). NOT the brawl-arena picker brick — that marker is 0 (see above). |
| `#408` / `#411` / `#412` markers | — | No PR-number markers found in the file. The three merged PRs (brawl arenas, choosable, CAW infinite) have no trace in the live HTML, consistent with "stale — not redeployed since they merged to web-upgrade". |

**Bottom line for the owner:** the live build in a real match is still the ring
kit + the chop (stance + strike both from decoded clip `17926A6CD2694320`,
"Reach - Chop"). Everything in §1–§3 below is WORKSPACE proof, not live.

## §1 — Story Mode cutscenes (WORKSPACE — demo renderer, NOT live)

Source: `~/workspace/bannon-story-mode-cutscenes/show/` (renderer:
`bannon-models-fighting/demo.html`, three.js r160, Playwright/SwiftShader;
ring: `bannon-actual-arenas/glb/bannon_ring.glb` — the ring IS textured,
the wrestlers are not). Stand-ins only: Finn Bálor 2019 is NOT Finxsse,
Big Cass is NOT Tightrope/Jayda or any book character.

### B1-01 — Coup De Grace proof reel — PASS
- Video: `story/b1-01-cdg-proof-reel.mp4` — 1280x720, h264, 15 fps,
  **87 frames read back, 5.8 s**, 312,747 B. Real decoded clip
  `3F4D42E950B75DE4` (346 f @ 60 fps) played in the ring. It is a PROOF REEL,
  not the scripted chapter beat (the scripted beat — empty arena, mask
  sketching — is NOT-RENDERABLE, no set in hand).
- Still: `story/b1-01-cdg_f190_apex.png` (1280x720) — Finn mid-air diving
  double-foot-stomp above Cass lying flat. Reads clearly. PASS.
- Still: `story/b1-01-cdg_f224_impact.png` (1280x720) — Finn landing on Cass.
  Reads as the impact. PASS.
- Labels: UNTEXTURED-STANDIN (white models, dark hair only). Known artifact,
  visible in both stills and named, not hidden: a jagged white mesh spike
  protrudes vertically from the lying receiver around the hip/torso
  (also noted in the source SHOW-RECORD.md). Cause undiagnosed; does not break
  pose readability, is below the quality bar.
- Caveat carried from the source report: the mod clips are spliced composites
  whose segments do not share one origin — Finn ends 4.2 m away in −Z and
  133 cm below the mat plane in the raw decode; paired placement is NOT proven.

### B1-04 — Powerbomb (B1-M7) — PARTIAL, PASS as partial
- Video: `story/b1-04-powerbomb_PARTIAL_23frames_1.5s.mp4` — 33,545 B.
  **FILE-NAME WARNING, verified this lane:** the name claims 23 frames /
  1.5 s, but `ffprobe -count_frames` reads back **1 frame, 0.067 s**.
  Treat as a single-frame clip, not a 1.5 s video. Kept under its original
  name so nothing is silently renamed; do not quote "1.5 s" for it.
- Still: `story/b1-04-powerbomb_f039_hold.png` (1280x720) — lift/hold.
  PASS as a partial-beat still.
- Still: `story/b1-04-powerbomb_f054_slam.png` (1280x720) — attacker inverted
  over the receiver at the slam. Reads as a slam; receiver partly obscured.
  PASS as partial.
- Labels: UNTEXTURED-STANDIN; same white-spike artifact watch as B1-01.
  Clip: Powerbomb H-Bomb 1, attacker `86AD64B016B7A4BB` (464 f) + paired
  receiver `26706CA997A9D488` (464 f). RTR engine `playCutscene('B1-M7')`
  reports `plays` / live / standIn — the engine plan, not the live build.

## §2 — Modded moves, 27 decoded (WORKSPACE — demo renderer, NOT live)

Source: `~/workspace/bannon-modded-move-packs/renders/` (108 PNGs, 27 moves;
renderer `demo.html`, three.js r128 vendored; Finn + Big Cass GLBs).
FK-verified per the source RENDER_REPORT.md: bone world positions match an
independent Python FK computation to 0.000 m worst deviation (6 frame checks).
Paired placement NOT proven (spliced origins — see §1 caveat). Two cleanest
per move, eye-checked this lane:

### Kamigoye (Standing Shooting Star Press Kamigoye) — BEST PAIRED SHOTS, PASS
- Still: `moves/kamigoye-f180-setup.png` — both men in the ring (blue mat,
  red ropes), attacker holding the receiver's head/arms in a setup grapple.
  Contact visible. PASS.
- Still: `moves/kamigoye-f240-press.png` — attacker pressing down on the
  supine receiver, contact visible, both in frame. The cleanest paired shot
  in the whole set. PASS.
- Clip: attacker `E19FE150CC7A0B29`, receiver `420C6D574BB0479A`, f180/f240 of 411.

### Coup De Grace 2 — PASS (motion proof; paired landing not proven)
- Still: `moves/cdg2-f213-impact.png` — wide ring shot, attacker mid-air above
  the prone receiver, blue mat, red ropes. Best CDG2 frame. PASS.
- Still: `moves/coup-de-grace-2-f207.png` — attacker crouched, receiver flat,
  figures ~4 m apart on a grid floor, no ring. Motion poses read; the gap is
  the spliced-origin artifact. PASS as attacker/receiver motion proof ONLY.
- Clip: Finn `3F4D42E950B75DE4` f207/f213 of 346; Cass `44702D8ACFA6B6F9`.

### Rainmaker — PASS (attacker motion ONLY; receiver is bind pose)
- Still: `moves/rainmaker-f169.png` — attacker mid-Rainmaker (arm up, finger
  point) reads clearly; receiver stands in BIND POSE, figures apart, no ring.
  PASS as attacker-motion proof ONLY. Never present as a paired move.
- Still: `moves/rainmaker-f304.png` — same: attacker mid-pose, receiver in
  bind pose. PASS as attacker-motion proof ONLY.
- Clip: Finn `9968BB8990212A39E` f169/f304 of 338. No paired receiver clip
  exists for this move (label burned into both frames).

### NOT picked (eye-checked, rejected as show stills)
- `stinger-splash-butterfly-suplex-f205.png` — receiver mostly out of frame
  (bottom edge), attacker crouched far away, no contact. FAIL as a show still.
- `powerbomb-h-bomb-1-f203.png` — attacker crouched, receiver bent head-down,
  figures apart, no ring. Weak; the B1-04 stills in §1 are the better
  powerbomb proof. Not copied.
- `00-bind-pose.png` — bind pose. Never a move. Not copied.

The other 24 moves' renders (108 PNGs total) and 29 contact sheets were NOT
individually eye-checked in this lane; they live in the source folder, not here.

## §3 — CAS part-swap + beard (WORKSPACE — NEW renders this lane, NOT live)

Method: **bind-pose mesh overlay**. Target GLB + donor GLB both loaded in bind
pose at the same origin/scale; only mesh visibility toggled (donor mesh shown,
target's same mesh hidden). This is NOT a skinned rebind, NOT a CAS UI, NOT
in-game, NOT in the live build. Renderer: `render/cas-show.html`
(three.js r128 vendored, Playwright/SwiftShader, served from `~/workspace`
on 127.0.0.1:8901, since stopped). All models UNTEXTURED-STANDIN.
The CAS swap brick itself (`bannon-cas-swap/`, 27 headless tests passing) and
the hair-growth brick (`bannon-hair-growth-bricks/`) are headless-only — no
engine/render integration, no UI, no repo landing.

### Finn hair on Enzo — PASS, swap visibly works
- Still: `cas/cas-enzo-finn-hair.png` — Enzo's body with Finn's SHORT dark
  scalp hair. Status line: target shown 19 / hidden 1 (`M_Hair`); donor shown
  1 (`M_Hair`) / hidden 16. PASS.
- Control: `cas/cas-enzo-baseline.png` — Enzo as-is, tall BLONDE hair.
  Same camera. The hair change is unmistakable side by side. PASS.
- Note: Enzo's full black beard stays in BOTH shots — the beard is not
  `M_Hair` (see beard diagnostics below).

### Elias tops on Finn — PASS with a caveat
- Still: `cas/cas-finn-elias-tops.png` — Finn with `M_Jacket` +
  `M_Combinations` hidden, Elias `M_Tops` shown. Jacket gone, arms bare,
  white top on torso. Status line: donor shown 1 / hidden 18; target shown
  15 / hidden 2. PASS.
- Control: `cas/cas-finn-baseline.png` — Finn as-is, jacket on. PASS.
- Caveat: the top reads as a plain white top — untextured, no logo/colour —
  so "Elias" is proven only by the mesh name + visibility log, not by anything
  visible in the image. Also: hiding `M_Combinations` removed Finn's goatee
  (see diagnostics) — the goatee rides on that mesh.

### Beard stages — clean-vs-full ONLY; stubble/short/medium/long NOT renderable
- Still: `cas/cas-enzo-head.png` — head close-up, FULL beard. PASS.
- Still: `cas/cas-enzo-head-clean.png` — same close-up, `M_Combinations`
  hidden: beard gone, face clean, blonde scalp hair untouched. PASS.
  Together they are a REAL clean-vs-full comparison.
- **Stubble / short-beard / medium-beard / long-beard: NOT renderable.**
  There is no separate `M_Beard`/`M_FacialHair` mesh on any of the 4 GLBs
  (verified in `bannon-cas-swap/src/inventory.js` and by GLB parse), and the
  beard is all-or-nothing on `M_Combinations`. No intermediate geometry, no
  head texture (0 embedded images in every GLB) to tint into stubble.
  What is needed: a separate beard mesh per stage, or a head texture.
- Diagnostics that proved where facial hair lives (kept in `cas/`):
  - `cas/diag-finn-nocomb.png` — Finn minus `M_Combinations`: goatee GONE.
  - `cas/diag-finn-nojacket.png` — Finn minus `M_Jacket`: goatee PRESENT.
    → Finn's goatee/moustache is on `M_Combinations`.
  - `cas/diag-enzo-nohead.png` — Enzo minus `M_Head`: head skin gone (black
    void, eyes/teeth floating), beard STILL THERE. → not on `M_Head`.
  - `cas/diag-enzo-nocomb.png` — Enzo minus `M_Combinations`: beard GONE,
    face clean. → Enzo's full beard is on `M_Combinations`.
- Two label errors were caught by eye-check and fixed during this lane
  (recorded, not hidden): (1) the head shot was first labelled "clean-shaven"
  while the image plainly showed a full beard; (2) the corrected label then
  said the beard was "baked into the head mesh" until the `M_Head` diagnostic
  proved otherwise. The final labels say `M_Combinations`.
- The hair-growth brick's beard lengths (clean 0 mm → stubble 1 → short 10 →
  medium 30 → long 80 → very-long 150 mm) are NUMERIC ONLY — Bannon-defined
  game rates (beard 1.2 mm/day), not geometry. Nothing in the GLBs can show them.

## §4 — Brawl arenas (WORKSPACE — NEW renders this lane, NOT live, NOT in-game)

Method: the `BANNON_BRAWL_ARENAS` brick's OWN `buildStandInStage()` output
(floor + 4 bounds walls + 1.2 m prop cubes + floor markers), embedded verbatim
in `render/brawl-show.html` (three.js r128, Playwright/SwiftShader).
48 arenas choosable headless, 0 refused, 22 headless tests passing — but every
entry is `isStandIn: true`, `glb: null`, `realGeometry: false`. No 2K26 arena
GLB exists for any of them. Weapons and prop names are TEXT ONLY in these
renders — no chair/case/desk models exist. First camera attempt (level shot)
FAILED eye-check on all three (only wall exteriors visible); re-shot from a
steep high angle looking down into the room.

### Backstage — PASS
- Still: `brawl/brawl-backstage.png` — 24x10 m corridor, 4 m ceiling, cool
  fluorescent tint, 3 orange prop cubes on a grey floor, walls visible.
  geometryKind `transition-only` (only the 2K26 backstage → parking lot →
  crowd transition system is recorded as existing; no arena file in hand).
  Weapons (text only): steel chair, equipment case, cable spool.
  Props (names only, rendered as cubes): road cases, cable runs, water tank
  set piece. Source: Book 1 / Book 3, B1-N4; B3-N5.

### Warehouse (Sector 3 Warehouse) — PASS
- Still: `brawl/brawl-warehouse.png` — 40x30 m, 9 m ceiling, sodium-orange
  tint, 4 orange prop cubes. geometryKind `stand-in`.
  Weapons (text only): wooden pallet, steel pipe, crate lid, forklift pallet.
  Props (names only): racking, crates, pallets, forklift.
  Source: Book 5, B5-A04; B5-A05; B5-A37. Hazard: shelving collapse zones.

### Oval Office — PASS
- Still: `brawl/brawl-oval-office.png` — 16x12 m, 5 m ceiling, warm
  presidential tint, 4 orange prop cubes. geometryKind `stand-in`.
  Weapons (text only): Resolute Desk (fixed), desk lamp, flagpole, chair.
  Props (names only): Resolute Desk, flags, portraits, rug. NO desk is
  modelled — the "Resolute Desk" prop is a 1.2 m orange cube like the rest.
  Source: Book 5, B5-A35. Hazard: Resolute Desk (solid, breakable in Story).

## §5 — What is NOT shown here (and why)

- **Live gameplay of any of this:** nothing in §1–§4 is in the live build
  (§0). No phone video, no in-game screenshots exist.
- **CAW infinite slots / choosable pickers as a UI:** headless bricks only.
  No picker UI exists to screenshot; the task asked for a picker UI still for
  brawl arenas and there is none — the brawl stills are the procedural stages,
  not a UI. Rendering a mock UI would be fabrication.
- **Beard stubble/short/medium/long stages:** no geometry (§3).
- **B1-02 / B1-03 and the rest of Book 1:** NOT-RENDERABLE per the source
  SHOW-RECORD.md (tag engine missing, DQ trigger unstated, no Jester model).
  Nothing faked in their place.
- **Phone census:** attempted, not possible. `device.list` returned
  `{"devices":[]}` — zero paired devices, so no phone could be asked to load
  the live build. No phone census exists; none was invented. (Subagent lanes
  also have no live browser; the live-build check above is a plain HTTP fetch
  + grep, not a browser visit.)

## File inventory

- `story/` — b1-01-cdg-proof-reel.mp4 (87 f, 5.8 s), b1-01-cdg_f190_apex.png,
  b1-01-cdg_f224_impact.png, b1-04-powerbomb_PARTIAL_23frames_1.5s.mp4
  (1 frame — see §1 warning), b1-04-powerbomb_f039_hold.png,
  b1-04-powerbomb_f054_slam.png
- `moves/` — kamigoye-f180-setup.png, kamigoye-f240-press.png,
  cdg2-f213-impact.png, coup-de-grace-2-f207.png, rainmaker-f169.png,
  rainmaker-f304.png (all 1280x720, md5-verified identical to sources)
- `cas/` — cas-enzo-finn-hair.png, cas-enzo-baseline.png,
  cas-finn-elias-tops.png, cas-finn-baseline.png, cas-enzo-head.png,
  cas-enzo-head-clean.png, diag-finn-nocomb.png, diag-finn-nojacket.png,
  diag-enzo-nohead.png, diag-enzo-nocomb.png (all 1280x720, new this lane)
- `brawl/` — brawl-backstage.png, brawl-warehouse.png, brawl-oval-office.png
  (all 1280x720, new this lane)
- `render/` — cas-show.html, brawl-show.html (the render pages; re-runnable
  against `~/workspace` on 127.0.0.1 with `shot.py` from
  `bannon-modded-move-packs/`)

## Sources

- Live build: `http://132.145.194.139/bannon/BANNON_v150.html`
- Story source: `~/workspace/bannon-story-mode-cutscenes/show/` (+ SHOW-RECORD.md)
- Moves source: `~/workspace/bannon-modded-move-packs/renders/` (+ RENDER_REPORT.md)
- CAS brick: `~/workspace/bannon-cas-swap/` (+ BANNON_CAS_SWAP.md, inventory.js)
- Hair brick: `~/workspace/bannon-hair-growth-bricks/`
- Brawl brick: `~/workspace/bannon-brawl-arenas/BANNON_BRAWL_ARENAS.js`
- GLBs: `~/workspace/bannon-list3-work/glb/` (finn_balor_2019, big_cass,
  elias, enzo_amore — 0 embedded images, 0 embedded animations each)
