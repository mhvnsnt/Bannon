# Finn Bálor 2019 — Coup De Grace 2 on Big Cass (render record)

Date: 2026-11-22. Work dir `~/workspace/`. Renders are eye-checked stills from
decoded clips, not bind pose, not faked frames.

## What rendered

### Coup De Grace 2 (main move) — 4 frames, all eye-checked PASS

| File | Frame | Eye-check |
|---|---|---|
| `bannon-modded-move-packs/renders/cdg2-f150-launch.png` | f150/346, wide | Finn standing tall at the corner, Cass flat on his back. PASS. Caveat: the clip authors the climb in place at mat level — Finn is NOT up on the turnbuckle; the render shows the clip as decoded. |
| `bannon-modded-move-packs/renders/cdg2-f178-crouch.png` | f178/346, wide | Finn crouched low at the corner, leaning forward, arms forward — the takeoff crouch. Cass flat. PASS. |
| `bannon-modded-move-packs/renders/cdg2-f200-midair.png` | f200/346, wide | Finn tucked in a forward dive above Cass, head down, knees tucked, arms reaching down. PASS. Note: the decoded mid-air pose is a tucked forward dive, NOT the classic upright double-foot-stomp pose — that is what the clip data says. |
| `bannon-modded-move-packs/renders/cdg2-f213-impact.png` | f213/346, wide | Finn crouched over Cass, feet on Cass's torso, one arm out for balance. PASS — reads as the Coup de Grace landing. |

All at 1280x720, wide camera. Caption burned into each PNG names the move,
clip hash, frame, conversion (`conv=x180`) and camera.

### Standing Shooting Star Press Kamigoye (second move) — 4 frames

Attacker `55155a000` (hash `E19FE150CC7A0B29`, 411f, 64 tracks) + receiver
`55155b000` (hash `420C6D574BB0479A`, 411f, 64 tracks) — the Adef-confirmed
pair (`55256_1_0_0` / `55256_1_1_0`). Both clips are clean: max root step
7.6 cm (attacker) / 3.9 cm (receiver), no teleports, nothing below ground.

| File | Frame | Eye-check |
|---|---|---|
| `bannon-modded-move-packs/renders/kamigoye-f060-crouch.png` | f60/411, close | Finn crouched over the downed Cass, hands reaching down. PASS as setup. |
| `bannon-modded-move-packs/renders/kamigoye-f180-setup.png` | f180/411, close | Finn standing, holding the kneeling Cass up by the head/shoulders — the grapple setup. Best frame of the set. PASS. |
| `bannon-modded-move-packs/renders/kamigoye-f240-press.png` | f240/411, close | Finn on hands and knees beside Cass, whose legs kick up as he is laid back down. Technically correct per the clip data. HONEST LIMIT: the clip has NO airborne phase — feet never leave the mat (max feet height 0.24 m) — so this reads as a ground roll-through landing, not a shooting star press. The name promises a flip; the decoded clip does not contain one. |
| `bannon-modded-move-packs/renders/kamigoye-f300-recover.png` | f300/411, close | Finn rising on one knee beside the flat-lying Cass. PASS as aftermath. |

### Rope Walking Coup De Grace (bonus frame) — 1 frame

Attacker `40944a000` (hash `D58758125E448C49`, 491f). Only f0–~189 is usable
(see "Broken tails" below).

| File | Frame | Eye-check |
|---|---|---|
| `bannon-modded-move-packs/renders/ropewalk-f120-walk.png` | f120/491, wide | Finn at the corner, both arms spread wide in the balance-beam pose, one leg forward — reads as a rope walk in progress. PASS with the mat-level caveat (below). No receiver: no decoded receiver pair exists for this clip (see below). |

## Models (verified)

- Attacker: `~/workspace/bannon-list3-work/glb/finn_balor_2019.glb` — 3,551,084 B, 177 skin joints.
- Receiver: `~/workspace/bannon-list3-work/glb/big_cass.glb` — 4,040,840 B, 175 skin joints.

## Clips (verified)

- Coup De Grace 2 attacker: `45139a000`, hash `3F4D42E950B75DE4`, 346f @ 60fps,
  73 tracks, `~/workspace/bannon-modded-move-packs/decoded/3F4D42E950B75DE4.json`
  (`ok=true`, `finite=true`, `reduced=true`).
- Coup De Grace 2 receiver: `45000b050`, hash `44702D8ACFA6B6F9`, 268f, 73 tracks.
  Pairing inferred from the Adef actor index (`54889_0_0_0` = attacker `_0`,
  `54889_50_1_0` = receiver `_1`); the receiver plays on the same frame index
  and is lying flat from ~f120, so it is flat during Finn's dive.
- Kamigoye pair and Rope Walk clip as above. All JSONs are the landed Bannon
  format: `{bones:[{hash, t:[[x,y,z]…], q:[[w,x,y,z]…]}]}` with bone hashes =
  FNV-1a 64 of the joint name (72/73 hashes map; one unmatched hash
  `9A7CE19BAA54C278` is identity throughout and is skipped).

## Axis conversion (proven, not guessed)

2K → glTF is M = diag(1,−1,−1) = RotX(180°). Translations agree to 0.01 cm and
rest quaternions match to 0.0° for all bones checked. `p_glb = (x, −y, −z)/100` m;
`q_glb = (w, x, −y, −z)` from 2K `[w,x,y,z]`. Root motion is applied to the
model root node (the actor placement), not to the J_Root bone.

## Staging (computed from FK, not eyeballed)

- Ring: procedural stand-in (labelled as such), centre (0, 0, 2.65), mat
  6.1×6.1 m, top y=0, posts at ±2.95 m, ropes at y 0.46/0.91/1.37, red.
  NOT 2K geometry.
- CDG2: Finn group (−2.9, 0, 0.3), yaw 51° (near-left turnbuckle corner,
  diving diagonally); Cass group (−0.29, −0.02, 2.23), yaw 51° (hips under
  Finn's feet at impact f213). Cameras: wide (0.5, 2.4, 9.0) → (−1.4, 0.8, 1.2);
  side (7.5, 2.0, 2.2) → (−1.2, 0.9, 1.8); close (2.2, 1.6, 5.4) → (−0.9, 0.35, 1.9).
- Kamigoye: both groups at (0, 0, 2.0), yaw 0 — the clips carry the relative
  positions (Finn stands beside the downed Cass; at the f240 press Finn's
  head is over Cass's head). Close camera.
- Rope Walk: Finn only, group (−2.9, 0, 0.3), yaw 51°, wide camera.

## Frame picks (from FK analysis)

- CDG2: f0–~150 climb in place at origin (root t = 0; body pose only — the
  climb is authored in place at mat level, NOT on the ropes). f175 root jump
  (68.7 cm step). f200 mid-air, feet ~98 cm high, feet ahead of hips.
  **Impact f213–214** (feet cross mat level; f212 feet 20–24 cm, f214 feet
  −4/+1 cm). Launch f150 (standing tall, head 1.71 m) / f178 (takeoff crouch,
  head 1.09 m).
- Kamigoye: f60 deep crouch (head 0.84 m), f180 setup (receiver lifted to
  head 1.08 m), f240–260 press (attacker head 0.62 m, prone), f300+ recover
  (standing, head 1.25→1.70 m).
- Rope Walk: f0–180 walk (standing tall, head ~1.62 m, root drifts +Z 1.55 m,
  feet at mat level); f190 teleport (90.6 cm root step).

## Broken tails — do NOT render past these frames

- CDG2 attacker: f220 onward is broken — feet go below the mat, and at f225
  root Y jumps +38.6 → +133.3 cm (94.7 cm single-frame teleport) and stays
  exactly 133.3 while x/z keep drifting; the body sits ~1.2 m under the floor
  for f225–345. Do not render frames ≥ f215 as the move.
- Rope Walk attacker: same signature — at f190 a 90.6 cm root step, then root
  Y constant −1.31 m (body ~1.3 m under the mat, near-frozen) for f190–491.
  Only f0–189 is usable, and the dive portion of the move is not in this clip
  at all (its Adefs reuse the CDG2 dive clip `45139a000`).
- Kamigoye attacker variants `55144a100` (418f) and `55144a080` (108f) are
  worse: root Y range −1.40..0.00, max head height 0.27 m / −0.34 m — the body
  is prone/inverted or below ground for the whole clip. Not used.
- The Adef sfx event `Play_sfx_kick_body_heavy` at value1 274 is on a
  different timeline and does not match the FK impact (f213).

## Big Cass pants defect + fix (GLB, not clip data)

Big Cass's `M_Bottoms` mesh (4,079 verts, bind Y 0.10–1.19 m) has 3,846 verts
with SOME weight on skin joint 0, `'vector'` (up to 1.00; 1,351 verts > 0.5),
spread over the whole pants. `'vector'` is a leaf node, sibling of `J_Root`,
child of the model node — it never follows the pelvis, so waistband verts
stay at standing height while the body falls, and the pants explode into a
tall white/grey fin (~1.2 m) plus a black starburst at the waist. No other
mesh in either GLB has real `'vector'` weight (all 0.00) — that is why Finn
renders clean.

Fixes tried: (1) applying J_Root root motion to the model root node instead
of the J_Root bone — did NOT fix it. (2) **Pose `'vector'` as the pelvis
delta `J_Root(clip) · H(hips posed) · H0(hips bind)^-1`** — WORKS. Verified
eye-checked: Cass solo f60 (falling, legs out) and f150 (lying flat) both
show the pants intact, no fin, no starburst. The render page
(`render-coup-de-grace.html`) and `demo.html` both use this fix now, and
`M_Bottoms` is shown again (the earlier hide was the fallback; re-hide with
`BANNON_MOD_DEMO.hideMesh('receiver','M_Bottoms',true)`).

## Render harness

- `~/workspace/bannon-modded-move-packs/render-coup-de-grace.html` — headless
  render page, local three r160 module from `bannon-rings-6-8/viewer/vendor/three/`
  (NOT the CDN r128 in demo.html). Query params: `clip`, `frame`, `recv`,
  `recvframe`, `conv` (x180 default | direct), `cam` (wide | side | close),
  `fig` (both | att | recv), `hide`, `finnx/finnz/finnyaw`,
  `cassx/cassy/cassz/cassyaw`. Caption overlay burns the render status into
  each screenshot.
- `~/workspace/bannon-modded-move-packs/shot.py` — Python Playwright +
  headless Chromium (SwiftShader). HTTP server on `127.0.0.1:8765` serving
  `~/workspace`.
- Two render bugs found and fixed during eye-checks: (a) the shadow camera
  was centred on the origin, not the ring — enlarged to ±9 around the ring
  centre with a 2048 shadow map; (b) the black jagged region covering part of
  the mat was z-fighting between the apron top and the mat top (both at y=0) —
  apron lowered so its top is at y=−0.02. Both fixed; the final frames have a
  clean blue mat.

## demo.html update (task 1) — DONE, verified headless

`demo.html` already had a decoded-clip intake from a sibling lane (hash→name
FNV-1a 64 mapping, x180 retarget, `fetchClip`/`loadMove`, manifest check,
shot mode). This session verified it end-to-end and made these changes:

- **Play buttons now enable only when the decoded JSON files actually exist:**
  `checkManifest()` HEAD-checks each move's primary (+receiver) JSON in
  `decoded/`; the manifest supplies counts/labels only. Verified headless:
  banner `27/27 moves decoded and playable (135 clip files in decoded/)`,
  **27/27 Play buttons enabled, 0 disabled, 0 problem tags**; log confirms
  manifest 137 rows / 135 unique files.
- **`applyDecoded` intake added** (`window.BANNON_MOD_DEMO.applyDecoded`):
  `applyDecoded(moveId, primaryHash[, recvHash])` — moveId is a motion_id
  number or move name; either clip arg may be a decoded-clip JSON object.
  Fetches + validates, caches so Play is instant, enables the button, tags it
  `decoded ✓ (intake: <hash>, <n>f)`. Verified: `applyDecoded(55256,
  'E19FE150CC7A0B29', '420C6D574BB0479A')` → true; `applyDecoded('Coup De
  Grace 2', '3F4D42E950B75DE4', '44702D8ACFA6B6F9')` → true; bad hash →
  false; unknown move → false.
- **Play verified:** clicking Play on Coup De Grace 2 sets the banner to
  `PLAYING DECODED Coup De Grace 2 — clip 3F4D42E950B75DE4 [Coup De Grace 2,
  346f @ 60fps, 73 tracks] on Finn Balor 2019; receiver: clip
  44702D8ACFA6B6F9 [268f, 73 tracks] on Big Cass.` (headless screenshot
  `/tmp/demo_play_cdg2.png` shows both figures in clip poses, not bind).
  Note: under headless SwiftShader each rendered frame takes ~1 s, so the
  60fps playback advances only a few frames per wall-clock second — a
  headless-performance artifact, not a playback bug.
- **Kamigoye row corrected:** the old primary `55144b000` was the _0_1_0
  RECEIVER clip (Finn would have done the receiver's motion). Now primary
  `55155a000` (`E19FE150CC7A0B29`, 411f, 64tr) + receiver `55155b000`
  (`420C6D574BB0479A`, 411f, 64tr) — the Adef-confirmed pair.
- **Stinger row corrected:** the old receiver `42208b025` (287f) was from a
  different variant than the primary `50200a000` (410f). Now receiver
  `50200b000` (`2AE93855CB63B874`, 410f, 64tr) — the Adef-confirmed pair
  (`55257_1_0_0` / `55257_1_1_0`).
- **Pelvis-delta pants fix ported into `demo.html`** (`applyClipFrame`) and
  `M_Bottoms` un-hidden. Shot-mode verification: PENDING — see below.
- `node --check` on the extracted inline script: **clean**.
- `demo.html` shot mode: `?shot=1&clip=<hash>&frame=<n>[&recv=<hash>&recvframe=<n>]`
  applies exact frames, fits the camera, sets `window.__rendered=true`.

### demo.html shot-mode eye-check — DONE, PASS (2026-11-22, ~00:45)

Shot mode `?shot=1&clip=3F4D42E950B75DE4&frame=213&recv=44702D8ACFA6B6F9&recvframe=213`
rendered headless (`renders/demo-shot-f213.png`, 1280x720). Status:
`ok shot 3F4D42E950B75DE4 f213 applied=61 missing=0 skipped=12 | recv
44702D8ACFA6B6F9 f213 applied=61 missing=0 skipped=12` (61 = 73 tracks − 12
skipped marker/unknown tracks; 0 missing). Eye-check: Finn crouched in the
impact pose (head down, body folded, arms out) and Cass lying flat with his
**pants visible and intact — no fin, no starburst**. The pelvis-delta
`vector` fix works inside demo.html too. Caveats, as designed: the demo has
no ring (grid floor only) and the two figures stand at x −1.1 / +1.1 rather
than staged attacker-over-receiver — each clip plays in place, with no adef
placement, per the header. The poses themselves are correct.

Two environment snags hit during this check and are worth knowing: (1) `/tmp`
is a 512 MB tmpfs and is 100% full (other lanes' `weapons-src` 361 MB,
`mcd-inspect` 70 MB, `portpacks` 23 MB — not deleted, not mine), which made
Chromium hang/fail until the Playwright temp dir was redirected with
`TMPDIR=~/workspace/.tmp-pw`; (2) the `127.0.0.1:8765` HTTP server had died
and was restarted (`python3 -m http.server 8765 --directory ~/workspace`,
PID 18839 at the time).

## What failed / what is missing

- **Kamigoye primary clip `55144a000` and Stinger primary `42208a000` were
  never shipped in the packs** — they appear in no registry clip list, no
  extracted/staging file, and no decoded JSON; their Adefs reference clips
  the packs don't contain. The available variants were used instead (Kamigoye
  `55155a000`/`55155b000`; Stinger `50200a000`/`50200b000`).
- **Rope Walk has no decoded receiver pair:** its Adefs reference
  `45139b030`/`45139b040` (not decoded) and reuse the CDG2 dive clip; the
  shipped `40944b030`/`40944b040` pair with `40944a000` only by filename
  parallel, not by Adef. Rendered Finn-only.
- **CDG2 and Rope Walk clips have broken below-ground tails** (see above) —
  the moves are only renderable up to f214 / f189 respectively.
- **Kamigoye `55155a000` has no airborne phase** — the "shooting star" in
  the name is not in the decoded data (see the f240 verdict).
- **The climb / rope walk are authored at mat level** — Finn is not on the
  turnbuckle or the top rope in the clip data; the renders show the clips as
  decoded, with the caveat stated, rather than faking the height.
- **The ring is a procedural stand-in**, not 2K geometry; the mat is flat
  blue, no branding/textures.
- A sibling lane is working in parallel in `renders/` (files `00-bind-pose.png`,
  `cdg2-f000.png`, `cdg2-f086.png`, `cdg2-f190.png`, timestamped 00:29) and in
  `demo.html` (the v2 intake). The files claimed above are only the ones this
  lane rendered and eye-checked; the sibling's files were not touched or
  claimed.

## Files

- Renders: `~/workspace/bannon-modded-move-packs/renders/cdg2-f150-launch.png`,
  `cdg2-f178-crouch.png`, `cdg2-f200-midair.png`, `cdg2-f213-impact.png`,
  `kamigoye-f060-crouch.png`, `kamigoye-f180-setup.png`,
  `kamigoye-f240-press.png`, `kamigoye-f300-recover.png`,
  `ropewalk-f120-walk.png` (all 1280x720).
- Render page: `~/workspace/bannon-modded-move-packs/render-coup-de-grace.html`
- Driver: `~/workspace/bannon-modded-move-packs/shot.py`
- Demo: `~/workspace/bannon-modded-move-packs/demo.html` (updated; `node --check` clean)
- Test: `/tmp/demo_test.py` (headless demo verification); screenshots
  `/tmp/demo_play_cdg2.png`, `/tmp/demo_shot_f213.png`.
