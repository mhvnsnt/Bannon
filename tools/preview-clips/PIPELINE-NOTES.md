# Preview-clips pipeline notes

Workdir `~/workspace/preview-clips/`. Clip contract:
`~/workspace/moveset-creator-features/app/PREVIEW_CLIPS.md`.

## Proven converters (real-model lane eec9cdbe, REPORT.md 2026-11-21 ~16:40)

Use ONLY these (copies in `export/` — verified byte-identical to the
lane's final files 2026-11-21 ~16:41, except the noted MVS_DIR patch):

- VPW2 converter **v1.3** (`vpw2_to_bannon_v13.py`) — 26 joints, per-rig
  REST, pair lift. Wrist bend measured 80–158° in the German.
- KoC2 converter **v1.2** — the CONVERTER IS THE WRAPPER
  `koc2_to_bannon_v12w.py`, NOT `koc2_to_bannon_v12.py` directly:
  v12.py DROPS the root channel; v12w restores it (per-key `root`).
  28 joints (adds clavL/R), per-rig REST, pop fix v1.2, chain prep
  v1.2. Wrist 22–81°, ankle 22–48°. v12w's MVS_DIR already defaults
  to the surviving `v11_mvs` (no patch needed). **Always use
  `--move <2011idx>` mode for pairs** (shared origin: P1 starts at
  [0,0], P2 at the grapple offset [0.318, 0.009]); single-motion
  mode is solo-only (P2 would start at [0,0]). Validated 2026-11-21:
  v12w --move 3491 reproduces the lane's phase1 P1 clip EXACTLY
  (0.0000 m). Chain: `v12_chain_prep.py` (German-specific 3-phase —
  generalize for other slot counts); popfix:
  `fix_koc2_pops_v12.py --rig mixamo`. The v12.py copy's MVS_DIR is
  patched to `v11_mvs` (the lane's
  `grok-declined-items/lane-koc2/extract/kc2firemvs` is DELETED).
- Driver **v3** (`render_clip_blender_v3.py`) — multi-rig auto-detect,
  S=1.0 (NO bone scaling), IK ends at wrist/ankle + hand/foot/toe
  swing + finger curl, shared-dz pair bake. Basis solve verified
  EXACT (all 52 driven bones, 0.00° error) by the lane AND by this
  pipeline's own cross-check (`CALIB q_clip vs apply()`).
- REST: `rest_mixamo.json` (the BANNON preview model is Mixamo-rigged).

## No-bone-limiting, honest scope (per the lane's REPORT)

- EVERY joint the source drives moves: wrists, fingers, ankles, feet,
  toes, all spine segments. The driver maps them; the exporter uses
  the driver's own `pose_frame_for_key` + `grounding_dz`, so the clips
  inherit exactly what the proven renders show.
- The source has NO clavicle joint and only 2 spine joints — the
  model's 3 spine bones share the 2 source orientations, and the
  clavicles move with the torso, as the source dictates. NOT invented.
- Finger motion in the source is genuinely tiny (VPW2 1–5°, KoC2 0°
  in the German) — fingers move, curl is NOT invented.

## 2K26-rig facts (for the per-wrestler preview follow-up — NOT the
## current Mixamo pipeline, which needs none of this)

- ALL 2K26 GLB skeletons ship UPSIDE-DOWN — flip right-side-up first
  (`flip_2k26.py` in `~/workspace/anim-real-models/`). Suffix-match
  rule: use `endswith("_R")`, NOT `"_R" in name` (misfires on
  `_Ring`/`_RBF`).
- 2K26 costume weights carry stray weights to a static bone named
  `vector` + the hip bone — strip them or they stretch into blades.
- 2K26 fingers stay RIGID with the hand (bone heads 0.26 m from the
  fingertips — posing them makes wires; source finger motion ~0–5°
  anyway). Mixamo/GTA fingers ARE driven (well-formed heads).

## Pipeline architecture (this lane)

1. **Convert** (VPW2 v1.3 via `convert_pair` / `fk_clip`+`author_clip`
   with Mixamo REST — NEVER the `--batch` CLI — / KoC2 v1.2
   single+chain+popfix) → clip JSONs `{dur, keys: [{t, root, pose}]}`.
2. **Export** (Blender, `export/export_preview.py`): runs driver v3's
   own math, writes INTERMEDIATE JSONs (q tracks for all 52 driven
   bones + `pelvis_blender` per performer per key). Calibration
   checks: R_bt exact, R_cm = I to 1e-6, q_clip vs apply() 0.0000°.
   Resume-safe (skips existing intermediates unless --force).
   Decimate 60fps → 30fps. Quaternion continuity enforced.
3. **Assemble** (pure Python, `export/assemble_preview.py`): computes
   the Hips `p` track from the pelvis data. Parameters are assembly
   inputs (attacker home, receiver home, receiver yaw, feet 0.94,
   bind hips) — an app staging change costs a re-assembly, NOT a
   Blender re-run. (Proven 2026-11-21: the v9.1 faceTarget yaw change
   was handled by re-assembly alone.)

## Gotchas found the hard way (2026-11-21)

- **mathutils `Quaternion * Quaternion` is COMPONENT-WISE**, not the
  Hamilton product (q * q^-1 != identity, norm 0.66). Use `@`.
- **three.js GLTFLoader sanitizes bone names** (`PropertyBinding.
  sanitizeNodeName`: whitespace → `_`, strip `[ ] . : /`). The GLB's
  `mixamorig:Hips` loads as `mixamorigHips` — clip track names MUST
  use the sanitized form or the player finds no bones and the body
  never moves (harness runs 1–2: bind pose, hasHips false).
- **CDP-created tabs start HIDDEN**: the app's animate loop returns
  early on `document.hidden` and rAF never fires. The harness must
  `Page.bringToFront` after navigation.
- **v9.1 tap = play, double-tap = select**: the app counts two `click`
  events <300 ms apart (`isDoubleTap`) — a synthetic `dblclick`
  event does NOT trigger it. The harness must dispatch two clicks.
- **Receiver yaw = v9.1 faceTarget**: lookAt + rotateY(-π/2), i.e.
  θ_r = atan2(1,2) − π/2 ≈ −1.1071 rad (the GLB faces +X, lookAt
  points +Z). The v9 bare-lookAt yaw (atan2(1,2)) is WRONG for the
  live app.
- **Hips `p` formula**: `p = pelvis_clip − bind_hips − (0, 0.94, 0)`
  (attacker); receiver adds the home-spot offset + RotY(−θ_r).
  The 0.94 = −(mesh bbox min y); bannonBaseY = s_fit × 0.94 = 1.15.
  Harness-proven: feet land exactly on the mat (bbox min.y = matY).
- **Clip space IS model space**: R_cm = R_BT @ R = identity (verified
  numerically). Clip (x=fwd, y=up, z=left) == GLB/three.js space.
- **Renders are L/R-mirrored vs the real games** (driver does NOT swap
  L/R) — Mars hasn't ruled (widget unanswered). Do NOT flip.

## Maps (in `maps/`)

- `vpw2-map.json` — all 973 vpw2 moves → (P1 fid, P2 fid). 650 have
  bank clips; 323 have verified fids but the .npy isn't in the bank
  yet (ROM extraction follow-up). `vpw2-name-index.json` (1,377 keys).
- `koc2-map.json` — all 2,933 koc2 moves → P1/P2 MVS lists + phases.
  2,929 mapped; 4 have no motions in MoveBase (honest gaps).
  28 placeholder-flagged (2 fully generic — do NOT ship as previews).
  `koc2-name-index.json` (3,594 keys).
- `pinned-193.json` — the 111 unique pinned 2K26 move ids.
- `first-batch.json` — naive name match on the pins (20/111). The
  equivalence lane (b720f7fc) is building the real 2K26→VPW2/KoC2 map.

## Children (this lane)

- VPW2 mapping (eaa79489) DONE; KoC2 mapping (b580fe44) DONE.
- 2K26/nm equivalence (b720f7fc) RUNNING.
- Urban Reign wiring (960d2f31) RUNNING — priority #1 expansion.
- AKI N64 family (d799ac05) RUNNING — priority #2 expansion.
- Expanded survey: Def Jam/Toukon/KoC1/2K-other (34496f93) RUNNING.

## Live harness — Chrome on THIS VM cannot load external URLs (2026-11-21 ~17:30)
- Both headless Chromes here (9223 shared, 9225 mine with --proxy-server) fail EVERY
  external navigation with `net::ERR_BLOCKED_BY_CLIENT`, blockedReason "other"
  (proven by diag-live.js: live VM URL AND example.com both fail; localhost
  127.0.0.1:8944 loads fine, title + 63KB DOM + 11 responses). The managed policy
  only blocklists Google update hosts — NOT the cause. Mechanism unknown; it is
  environmental and stable, NOT the proxy and NOT the product.
- Consequence: live-site verification CANNOT run from this VM's Chrome. The live
  harness runs ON THE ORACLE VM instead, where the live site is localhost:
  - Harness: check-clips-vm.js (BASE http://127.0.0.1/moveset/index.html,
    CDP 9226, SHOTS /home/ubuntu/preview-clips-harness/shots), rsynced to
    /home/ubuntu/preview-clips-harness/ on the VM.
  - VM Chrome: /home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome
    (Chrome/143), node v22.23.5 at /usr/bin/node. Launch headless with CDP 9226 +
    SwiftShader flags; run node in tmux session `preview-harness` so it survives
    disconnects; fetch harness-vm.log + shots/ back when DONE appears.
- SSH to the VM failed once this session with "Host key verification failed" —
  known_hosts was wiped by a VM replacement; re-added with
  StrictHostKeyChecking=accept-new after verifying hostname bannon-oracle-vm +
  tmux sessions (AGENTS.md lesson).
- pkill self-match, again: `pkill -f "remote-debugging-port=9226"` inside an SSH
  command that ALSO launches Chrome with --remote-debugging-port=9226 killed my
  own remote shell (exit 255, twice). The bracket trick alone does NOT save it
  when the literal text appears elsewhere in the same command — split cleanup
  and launch into separate SSH calls, or skip the pkill.

## Live verification — FULL PASS (2026-11-21 ~17:58, VM harness run 2)
- KoC2 German Suplex Hold plays on the LIVE site (2nd confirmation): chip
  PREVIEWING, grounding exact (1.07 = matY), poses move through the suplex.
- Negative control correct (2k26_2k26_german_suplex_7 → honest pending chip).
- UI TAP TEST PASSES: double-click opens the browser, search finds 7 rows,
  target row (data-id=koc2_german_suplex_hold) found, SINGLE TAP on it plays
  the clip (chip PREVIEWING, previewMove set, opponent visible). Tap = play
  is proven end to end on the live site.
- Harness fix that made it work: navigate to cat=standing&sub=rear (the
  German is grapple_back) and click the row by data-id, not the first row.
- Evidence: shots-vm/ (run 1) + shots-vm2/ (run 2, incl. ui-tap-german.png
  showing the clip playing after the tap).

## Harness corrections (2026-11-21 ~19:0x, 3-pin live run)
- CORRECTION — attMinY does NOT measure posed grounding. Box3.setFromObject
  on a skinned mesh uses BIND-pose geometry bounds, so attMinY=1.07 only proves
  the model's root placement (feet at mat in bind pose), not that posed feet
  touch the mat. Earlier "grounding exact" claims overstated what the number
  proves. Real grounding evidence is VISUAL (German t12: both bodies' feet
  planted; KoC2 German t25 bridge) + hips trajectories. A rigorous posed check
  would read foot-bone world Y (LeftFoot/RightFoot getWorldPosition).
- Short clips look FROZEN in the harness, and that is a HARNESS artifact, not a
  clip defect: rAF crawls in headless SwiftShader (~1 frame per 1.5s+), and the
  player's loop restart (t >= dur -> preview.start=now, t=0) means every
  rendered frame samples near the clip START for 0.35s/0.22s clips. On a phone
  at 60fps these loop rapidly. Whether sub-second VPW2 clips should loop as-is
  is a product question for the features lane; the clip data is honest source
  timing (VPW2 German 0.35s, moonsault 0.22s).
- Kinshasa run-up: the attacker travels 3.25m (x 0.5 -> 3.75), ending at the
  far ropes; reads fine in the screenshot (running knee). Running moves travel
  far in the small preview stage — staging note, not a defect.
- The harness's hardcoded negative control (2k26_2k26_german_suplex_7) now HAS
  a clip — it plays instead of pending. Next runs need a new negative control
  (a genuine gap pin, e.g. a taunt from the 32 equivalence gaps).

## CORRECTION — VPW2 v1.3 `--batch` CLI is WRONG for pairs (2026-11-21 ~19:2x)
- The `--batch` branch (v13.py ~1589) NEVER calls `apply_pair_lift` and
  builds its StanceRef WITHOUT the `--rest` argument (default/Bannon-REST
  stance) — it ignores `--rest` entirely. It also fits the grapple offset
  ONLY for bases containing 'german_suplex'; every other P2 gets
  DEFAULT_GRAPPLE_M.
- Measured on the German (batch vs --pair-convert + Mixamo REST): mean joint
  diff 0.19-0.20 m, median ~0.18-0.20 m, p90 ~0.30 m, max 0.46 m (P1) /
  0.62 m (P2) — SYSTEMATIC across all joints (pelvis mean 0.16-0.18 m), not
  just chain ends. The pair lift itself is only 1.2 mm for the German but
  0.247 m max for Death Valley Driver — the REST is the big term.
- CORRECT modes: pairs -> `convert_pair()` (pair lift + fitted grapple
  offset + per-rig RESTs); solos -> `fk_clip()` + `author_clip()` with a
  StanceRef built with rest=rest_mixamo. Single-fid CLI mode DOES pass rest
  (line ~1667) but applies no pair lift — solo-only.
- All three VPW2-converting children (batch, pin, AKI) independently used
  the correct mode — verified: batch-child German vs lane clip 0.0000 m;
  pin-child Death Valley Driver vs pair-convert 0.0000 m; AKI WM2K German
  preview vs main-lane VPW2 German preview 0.0 Hips diff. NO built clip is
  affected. The error was in MY earlier note ("batch mode applies the pair
  lift") — corrected here so no future lane follows it.
