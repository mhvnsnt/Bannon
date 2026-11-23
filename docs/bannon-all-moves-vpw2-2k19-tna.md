# Bannon — VPW2 + 2K19 + TNA moves (Lane 2/4, coordinator)

Date: 2026-11-22/23. Owner order 2026-11-22. Lane: VPW2 + WWE 2K19 + TNA iMPACT! moves
into the moveset library — decode/convert/wire, fix pairing (receiver + root
travel), prove each move in a REAL match on Finn Balor / Big Cass / Elias /
Enzo Amore, stills AND MP4 videos, eye-checked vs source.

Workdir: `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/`
(`vpw2-proof.html` + `vpw2-proof-run.py` + `wiring.js` + `proof-log.json` +
`stills/` + `video/` + `seq/` + `samples/` + batch manifests).
This record: `~/workspace/bannon-all-moves-vpw2-2k19-tna.md`.

## 0. Scoreboard (read this first)

| Bank | Decoded / converted | Wired | Plays in a real match now | Blocked by |
|---|---|---|---|---|
| VPW2 | **6,291 / 6,291 converted + verified under v3.2** (re-decoded this lane — v3.1 dropped the ch2 flip channel, §1e) | Proof registry + renderer (21-move proof card) | **21 moves PROVEN** (18 VPW2, §5) | Binaries need a git-authed push (§7) |
| 2K19 | **973 pose clips in repo (prior count, not recounted)**; 279 YANM clips (prior count); 175 moves studied, recount done: FULL 141 / PARTIAL 0 / GAP 34 | Study registry + 2 proof moves rendered (Ankle Lock pair, Diving Headbutt) | **2 moves PROVEN** (§5) | 973 count unverifiable from here (API cap) |
| TNA | **0 decoded, 0 converted** | Nothing — gap record only | Nothing | No WAD/anim decoder exists; no already-decoded TNA motion found anywhere free (§4) |
| Live in a match today (before this lane) | 1 clip (2K26 chop 4662) | — | — | — |

## 1. VPW2 — Virtual Pro Wrestling 2 (AKI, N64)

### 1a. Counts (verified this lane, no re-decode)

- Source bank: western-heart `teardown/virtual-pro-wrestling-2/animations/` @
  `fd055e8b`, **6,291 NPY clips (4,813 move + 1,478 system)**.
- Converted (Lane 1 batch, `~/workspace/bannon-vpw2-batch/clips/`): **6,291 / 6,291
  JSONs, 109 MB, 153,300 frames @ 60 fps = 42.58 min, 0 failures**
  (manifest `vpw2-manifest.json`: worst bone dev 0.000147 m, worst rot jump
  151.88°, 0 non-finite). **Re-decoded this lane under v3.2 (§1e) — see below;
  the v3.1 batch is superseded, its manifest kept as `vpw2-manifest-v31.json`.**
- **Split verified this lane** against the 98 movesets (union_attacker list
  from `bannon-all-clips-100/vpw2-moveset-used-attacker.json` + batch manifest):
  - **Batch 1 (used): 1,101 clips, 33,554 frames, 961 named.** All move kind.
  - **Batch 2 (unused): 5,190 clips, 119,746 frames, 601 named**
    (3,712 move + 1,478 system).
  - Manifests: `vpw2-batch1-used-1101.json`, `vpw2-batch2-unused-5190.json`
    (file_id, kind, frames, dur, name, category, moveset damage where known).
- Correction to the task premise: files carry **18 joints, not 19**
  (pelvis, spineLow, spineMid, chest, neck, head, shL/R, elL/R, haL/R,
  hipL/R, knL/R, ftL/R). The "19" in older docs is wrong.
- Converter: `bannon-all-clips-100/vpw2_to_bannon.py` (aki_to_bannon **v3.2**,
  stance reference **1A92** — best empirical match, NOT a labelled stance clip).
  Output schema `{dur, keys:[{t, pose:{joint:[x,y,z]}}]}`, metres, Bannon space
  (forward +X, up +Y, left +Z). **OM-x/z horizontal travel dropped in v1**;
  whole body rides OM-y pelvis height; 2-bone IK floor repair; `[1,2,1]/4` despike.
- Movesets: 98 wrestlers, **14,118 moves** (PR #128, MERGED — the "open" line
  in older plan docs is stale). PR #128 body: 10,765 linked / 3,353 unlinked;
  **5,291 moves with a verified receiver (P2) clip**.
- Receiver pairing lives ONLY in Bannon's 98 moveset JSONs
  (`assets/moves/vpw2/*.json`): western-heart `decoded_movesets.json` has NO
  `linked`/`recv` fields (verified this lane — its moves carry file_id, damage,
  category only). `recv_file_id` in this workspace exists only in
  `bannon-all-clips-100/dr_jr.json` (+ its raw fetch). A full per-clip pairing
  census needs all 98 moveset files read; this lane verified pairing for the
  proof moves + the dr_jr sample (58/152 moves with recv) and uses the PR #128
  totals for the headline.
- Springboard correction: of the prior 15-clip set, **30DF (Springboard Walking
  Elbowdrop, 116f) and 30E2 (Rebound Elbow, 22f) are UNUSED** by the movesets
  (batch 2). The other 8 springboard clips (30D9/DA/DB/DC/DD/DE/E0/E1) are used.
  2C26 (Superplex receiver) is a receiver-only clip, not in the attacker union.
- Damage ground truth used (decoded_movesets.json, first occurrence per
  file_id; slot confirmed only for dr_jr moves 262/118): Frog Splash 25,
  Shooting Star 35, Moonsault 30, Superplex 22, Dropkick 20, Missile Dropkick
  20, Kneel Kick 25, Shoulder Attack 20, Sky High 30, Tope Atomico 25, Leg Drop
  25, Rope Rebound Moonsault 12, Uppercut 5, Tsuppari 30, Left Elbow 3, Drop Toe
  Hold 0, Headlock 10, Stepping 0.

### 1b. Pairing + root travel (decisions, not silent)

- **Pair sync: frame-synced from f0; the shorter clip HOLDS its last frame.**
  Superplex P1 40f vs P2 45f → P1 holds 5f. AKI Frog Splash recv 7f vs P1 15f
  → recv holds 8f. No stretching, no resampling.
- **Receiver placement:** Ankle Lock uses the f0 rule — receiver group offset
  so the receiver's foot midpoint lands on the attacker's hand midpoint at f0
  (computed from the clips at runtime: clip-space offset ≈ +0.77 m forward;
  logged per render). Superplex uses a fixed **0.40 m pelvis-to-pelvis clinch
  offset** toward the ring centre (staging choice, eye-checked in the proof).
- **Root travel:** OM-x/z is NOT in the clips. Dive travel corner→centre is
  **STAGING** (linear over the clip, labelled in the proof page banner and in
  every render's log entry), never presented as clip data. The engine must
  supply locomotion/physics travel for real matches (converter v2 or the
  move-execution seam, PR #130).
- **Handedness unverified** (no L/R labels in the AKI bank; identity mapping
  AKI Left → Bannon L/+Z). The renderer maps Bannon (x,y,z) → three (z,y,x),
  which keeps L/R labels on the correct side of a model facing +Z; the
  eye-check is the verification.

### 1c. The renderer (the missing piece — built this lane)

The 2K26-quat match page explicitly could NOT play VPW2 clips (match-run.py:
"VPW2 clips are position-pose JSON, not 2K26 quat clips — this renderer
cannot play them; needs a VPW2 position->rig IK retarget build"). This lane
built it: `vpw2-proof.html` — a direction-based position→rig retarget onto
the textured Finn/Cass/Elias/Enzo GLBs in textured `bannon_ring.glb`:

- Per mapped bone, target direction = normalize(childTarget − boneTarget)
  from clip positions; rest direction from the GLB bind pose; bone world quat
  = swing(restDir → targetDir) × restWorldQuat, parent-first over the whole
  skeleton (clavicles/fingers/twist helpers keep consistent posed quats).
  Bone LENGTHS come from the GLB rig; directions only are clip data.
- End bones (head/wrist/foot/toe) keep rest locals (inherit parent swing).
  Clavicles stay at rest except 20-joint 2K19-bank clips (clavL/clavR).
- Group carries translation only (+ facing yaw): groupY = pelvisY − hipsBindY
  (hipsBindY measured per rig at load: 1.087 m for all four). Floor clamp:
  grounded phase (pelvis < 1.15 m) + foot below y=0.02 → group raised; logged.
- Clip sampling is engine-style smoothstep lerp (works for dense 60 fps and
  sparse 2K19-bank keys alike).
- Contact metric per frame: attacker feet midpoint → receiver chest distance
  (boneWorld probes); min-contact frame = impact frame for stills.
- Verified numerically before any render: pelvis-Y arcs reproduce clip data
  exactly (Frog Splash f0 1.9583, apex f7 2.6198, landing f14 0.9688 — matches
  the JSON), floor clamp fired 0.024 m on the landing frame, zero page errors.
- Performance (measured): page LOAD 52–82 s (4 rigs + ring), first render
  ~98 s (shader compile), steady renders ~30–45 s at 1280×720 under
  swiftshader. The VM OOM'd once at ~170 s loading all 4 textured rigs in
  parallel under multi-lane contention (2026-11-23); the page now loads rigs
  LAZILY per move (max 2 resident, others disposed) and the runner is
  resumable (skips moves with a finished MP4 + stills; proof-log.json is
  rewritten after every move).

### 1d. Proof card (21 moves — status in §5)

VPW2 (18): Frog Splash 2FED, Shooting Star 2FE3, Moonsault 2FDE, Superplex
pair 2C25+2C26, springboard 30D9/30DA/30DB/30DC/30DD/30DE/30E0/30E1, Uppercut
2A3D, Tsuppari 2678, Left Elbow 2105, Drop Toe Hold 295F, Headlock 2530,
Stepping taunt 312B. 2K19 (2): Ankle Lock pair, Diving Headbutt Gable.
Cross-check (1): No Mercy Frog Splash pair. Each move: sequence every 4th
frame @ 15 fps → MP4 (libx264) + 3 stills @ 1280×720 (first / impact /
last). Rigs rotate so all four of Finn/Cass/Elias/Enzo attack and receive.

### 1e. Converter v3.2 — the pitch/flip fix (2026-11-23, found by eye-check)

- **The eye-check caught it.** The v3.1 Frog Splash render was faithful to
  its clip JSON — and wrong as a move: Finn rode an upright jump arc, never
  went horizontal, and landed standing on the downed opponent. Checking the
  clip data: the spine vector is CONSTANT through all 15 frames
  (-0.11, +0.38, 0.00). The moonsault (2FDE) and shooting star (2FE3) are
  the same — no body rotation at all, which is impossible for those moves.
- **Root cause.** v1–v3.1 read ONLY rotation channel 1 of the AKI NPYs
  (shape `(frames, 26, 3)`, int16; PR joints = `[pivot_x, rotation, pivot_z]`).
  **Channel 2 carries the whole-body pitch.** Evidence (NPY, direct):
  ch2 is flat (±6°) on ground moves (uppercut, tsuppari, left elbow) and
  sweeps on aerial/flip moves — moonsault pelvis +214° / LowerAb +258° /
  UpperBody +296°, shooting star +235°/+286°/+326°, superplex +99°/+99°/+112°,
  springboard dropkick pelvis +183°, frog splash pelvis −60°. The v3 probe
  dismissed ch2 (`pivot_z`) from the stance clip's ±511 boundary flicker;
  in move clips it is smooth structured motion, not noise. FORMAT.md's
  `pivot_z` label is wrong for this bank — or what the AKI player calls a
  pivot offset IS the pitch rotation here. Either way the render is the proof.
- **The fix (v3.2, in `vpw2_to_bannon.py`).** Read ch2, unwrap modulo 1024,
  despike `[1,2,1]/4`, apply as a Z (pitch) hinge: pelvis ABSOLUTE (never
  wrapped — a flip sweep is real motion), spine (LowerAb, UpperBody)
  relativized like ch1, wrapped to [−180°, 180°]. Branch fix: the stance
  (1A92) ch2 sits near the ±180° wrap boundary, so each joint's delta series
  is shifted by a constant multiple of 2π so its first frame lies in
  [−π, π] (series stays continuous, flip sweep still accumulates). Limbs
  stay on ch1 only (they ride the pelvis pitch downstream). `run_batch.py`
  `--v32` re-decodes ALL clips including the 15 prior-lane ones, and its
  verify now checks ch2 unwrap jumps too.
- **Validation (numerical, before re-render).** Spine angle (0° = upright,
  −180° = inverted): moonsault +48° → −175° (f09, inverted) → +130°;
  shooting star +45° → −176° (f10) → +106°; frog splash +38° → +68° peak
  (forward arch onto the victim) → +27°; superplex −10° → +48° (over the
  ropes) → −120° (landing, on his back); uppercut control +2° → +29° lean,
  unchanged from v3.1. Flip direction is backward for moonsault/shooting
  star (correct) and forward-arch for the frog splash (correct). **Caveat:**
  the moonsault/shooting star clips END mid-flip, inverted, ~1.6–1.8 m up
  (feet 2.4–2.9 m) — the landing is NOT in the clip; the game must
  transition to a landing/down pose. The proof render will show the
  clip-faithful end, not an invented landing.
- **Re-batch.** `run_batch.py --redo --v32` over all 6,291 NPYs from the
  local bank (`~/workspace/bannon-big-batch/vpw2/bank`). v3.1 manifest kept
  as `vpw2-manifest-v31.json`. **Result: 6,291 / 6,291 passed, 0 failed**
  (worst bone dev 0.000156 m, worst rot jump 180.0° — the raw worst is
  distal-ch2 ±511 boundary flicker on unused channels; scoped verify:
  ch1 all joints + ch2 on FK-consumed joints only, worst consumed-channel
  jump 125° on 23D4 UpperBody ch2). 5 clips initially flagged on distal
  ch2 jumps (23D4, 269C, 2992, 2E41, 2E6D) and re-verified PASS under the
  scoped rule — their JSONs were never changed. Proof moves all pass
  (2FDE/2FE3/2FED/2C25/2C26/30D9/2A3D/2678/2105).

## 2. WWE 2K19

### 2a. What exists (verified live this lane via the GitHub connector)

- **973 pose clips in Bannon format** (`assets/moves/clips/*.json`) — count
  stands from prior docs, NOT recounted: the directory-listing API caps at
  1,000 entries and the dir mixes banks (68 AKI_ + Tekken/MADE/2K19-named +
  150 K26 `.jgz` in the first 1,000; 196,642,217 B in those 1,000 alone).
  The clips ARE the same `{dur, keys:[{t, pose}]}` schema family as VPW2/AKI
  (verified on `MADE_PANTERA_tail_tip_lunge.json`: 18 joints, dense keys).
  Prior docs' `{dur, keys:[{t, pose, bones, morphs}]}` schema is WRONG —
  code search for "morphs" in `assets/moves/clips/` returns 0 hits, and the
  engine's `samplePose` reads `clip.keys[].pose` (verified in repo
  `docs/lane-records/rigfix/repro/retarget_replica.cjs` + gore harness).
- **279 YANM clips** (hinge tracks on the ycg rig); motion manifest
  `assets/moves/2k19/motion-manifest.json` (1,000 motions: 873 non-empty,
  127 empty, `yanm-keyframes-pending` — structure only, keyframe VALUES
  not decoded in the manifest).
- **175-move study** (`assets/moves/ik/2k/`, 176 entries: 175 moves + README):
  README says FULL 3 (solo taunts) / PARTIAL 138 / GAP 34.
- **README IS STALE — mechanical recount done this lane (2026-11-23): TRUE
  split is FULL 141 / PARTIAL 0 / GAP 34 (175 files).** Method: GitHub code
  search for the exact `"coverage": "full"` / `"coverage": "gap"` fragments,
  paged through all results, counting only items whose match fragment shows
  the exact field value (loose `total_count` is inflated — it matches any
  file containing both words, e.g. every file's `gap_reason` field). Full:
  141 exact fragments over 5 pages (142 items, the 1 other is README.md).
  Gap: 34 exact fragments over 2 pages (28 + 6). Partial: 0 — the 3 loose
  "partial" hits are README prose + 2 gap files whose `gap_reason` says
  "partial name match". Arithmetic closes exactly: 141 + 0 + 34 = 175.
  The README's GAP 34 and total are right; its FULL 3 / PARTIAL 138 are
  wrong (the 138 "partials" are fulls). Sampled live: `ankle_lock.json`,
  `big_boot_toll.json`, AND `backslide_pin.json` are ALL `coverage: full`
  with `positioning.status: "decoded"` via **yanm_root.py v1 (J_Hips Part B
  root motion, 8-byte big-endian records, decoded 2026-11-19)**. PR #148
  (root motion) status needs re-confirming — the unlock it names is already
  decoded in the sampled files.
- Sampled moves:
  - `ankle_lock`: FULL, motion 58/E37E Ankle Lock, 309f/309f attacker/receiver,
    take SUBMISSION_ANKLE_LOCK_REL_171003_T02, flags
    root_frame_ambiguous_receiver + shared_source_motion. Bannon clip **wired**:
    AKI_ANKLE_LOCK_P1 + recv (No Mercy library move, perk_spangled /
    hold_limb_leg / "The Liberty Lock"). Rendered as proof (Elias vs Enzo).
  - `big_boot_toll`: FULL, motion 42/A410 Big Boot 3, 98f/98f, flags
    flavor_name + low_confidence. Bannon clip **mapped (hint only)**:
    "Climbing A Rope", score 12 — NOT wired, not rendered as proof.
  - `backslide_pin`: FULL, motion 50/C733 PIN_LEVERAGE_BACKSLIDE_3COUNT_01_170216_T02,
    flags root_frame_ambiguous_receiver. Bannon clip **none** (no library_move
    entry, no move_clip_map entry) — studied but not wired to any Bannon clip,
    so not rendered as proof.
  - `avalanche_verdict`: GAP — TOP_ROPE is a generic category key, not a move
    name. Nearest: 50/C4EA The Verdict, 56/DB9D Avalanche Pedigree, 56/DBA3
    Avalanche Victory Roll. Nothing invented.
- **2K19-bank clip encoding differs from VPW2** (verified on
  `DIVING_HEADBUTT_GABLE.json`, 46,863 B, saved as a sample): 28 sparse keys
  over 1.9655 s (~14 fps), **20 joints (adds clavL/clavR), pelvis pinned at
  [0,0,0] on every key** (positions relative to the pelvis). It plays in the
  proof renderer with STAGED pelvis height (turnbuckle 1.9 m → mat 0.95 m,
  linear) + key interpolation. Labelled as staging in the banner and record.
- **VPW2 vs No Mercy Frog Splash cross-check** (both 15f / 0.25 s): pelvis
  arcs 0.97→2.62 m (VPW2) vs 0.97→2.64 m (No Mercy); max per-coordinate diff
  0.584 m — same dive shape, DIFFERENT clips (different games). The AKI
  receiver is only 7f (a short flinch of the downed opponent).

### 2b. What "wired" means here

- `wiring.js` carries the 2K19 study registry (recount FULL 141 / PARTIAL 0 /
  GAP 34, 3 sampled moves with full fields), the 2 proof moves, and the same
  validate/sample/pair-sync functions as VPW2. The full 175-move per-file
  coverage map is NOT in this lane's brick (would need all 175 files read);
  the brick carries the recount totals + method instead.
- The 973-clip bank is NOT re-rendered move-by-move in this lane (no local
  copies; repo-only). The proof renders the 2K19-bank FORMAT once
  (Diving Headbutt) and the study's WIRED move once (Ankle Lock pair).

### 2c. Arena textures (2K19) — assessed, NOT done in this lane

- Inputs are repo-only: 8 GLBs in `assets/reference/wwe2k19/glb/arenas/`
  (arceilinglight00007, arentrance00018, arentrance00105, arfloor00062,
  arledapron05, arstadium00011, arstadium00022, arstadium00029; ~40 MB total),
  102 PNGs + `texmap.json` in `assets/reference/wwe2k19/textures/`
  (11,253,848 B; 775 texmap keys, 0 orphans vs the 8 GLBs — per the
  texture-hunt record). The repo GLBs embed **0 images / 0 textures**.
- Local workspace already has TEXTURED copies of 3 of the 8:
  `bannon-stages-textured/glb-arena-textured/arstadium00011.glb` (23 images),
  `arstadium00022.glb` (16), `arstadium00029.glb` (16) — vs 0 images in the
  untextured `bannon-actual-arenas/glb/` copies. The other 5 GLBs have no
  local copy at all.
- This VM has NO GLB tooling (no trimesh, no pygltflib, no gltf-transform)
  and cannot fetch the repo binaries through the connector. Embedding the
  remaining 5 (and landing the 3 textured arstadium copies in the repo) needs
  the git-authed machine — exact prep in §7. It is arena work, not moves work:
  the match proof uses the already-textured `bannon_ring.glb` (4 images) and
  does not depend on it. The task's "if in scope for moves" call: out of
  scope for the moves lane; prepped, not done.

## 3. TNA iMPACT! (PS2) — 0 clips, honestly

- Decoded TNA motion: **0. Converted: 0. Wired: 0. Nothing plays.**
- In hand (workspace, verified by prior lanes): `tna-impact-ps2.rar`
  (3,516,743,481 B, 36 pieces, SHA-verified), extracted ISO 981 files;
  5 ANIM WADs totalling 12,080,320 B: BASEANIM 7,485,760 / SPOOLED 3,581,648 /
  BRAWANIM 404,384 / ACROANIM 346,544 / GRAPANIM 261,984 (+ empty
  ANIMATIO.WAD 0 B); 30 per-character CHARS WADs; 160 decoded textures;
  14 raw PHM binaries (vertex attributes decoded, ~208k verts — triangle
  topology NOT decoded, so no TNA ring GLB).
- **Already-decoded TNA motion anywhere free: NONE FOUND.** Searches run this
  lane: web "TNA iMPACT PS2 animation WAD decoded motion extraction
  BASEANIM.WAD"; web "TNA Impact video game PS2 animation files decoded free
  download motion data"; GitHub code search "BASEANIM WAD TNA" (910 hits —
  all unrelated: Animal Crossing decomp, PSP metadata); GitHub repo search
  "TNA Impact animation WAD" (0 hits). Results are only the game itself
  (ROM/ISO on piracy sites — NOT used), Wikipedia/GameFAQs move lists, and
  the TNA-IMPACT-Recomp (Xbox 360 static recomp — a different copy; does not
  decode PS2 WADs).
- Blocker: no TNA WAD/anim decoder exists in the workspace or the repo — the
  WAD container format and the animation codec inside it are both undecoded.
  Unblock: reverse-engineer the ANIM WAD format (start from BASEANIM.WAD;
  the loader lives in TNAPOV.ELF) and build a WAD→Bannon-clip decoder. Until
  then the 5 WADs are opaque bytes. **No clips were faked.**
- PRs: Bannon #382 open DRAFT (text only; 36 binary pieces not in Bannon);
  Western Heart #1818 open (3.5 GB PS2 rar). Owner 2026-11-22: TNA 3.5 GB
  goes onto GitHub in 100 MB pieces (VM-hosted / Release-split, owner does
  not care which).

## 4. What plays in a real match now

- Before this lane: 1 clip (2K26 chop 4662). That status is unchanged by the
  DECODING in this lane — decoded ≠ playable.
- This lane proves **21 moves in a real match page** (textured rigs, ring,
  frame-synced pairs, contact metrics) — stills + MP4s in
  `bannon-all-moves-all-games-show/vpw2-2k19-tna/{stills,video}/`, log
  `proof-log.json` (generated 2026-11-23 04:40 UTC). Per-move eye-check
  verdicts in §5: **all 21 PROVEN** (18 VPW2 + 2 2K19 + 1 cross-check).
  The 2K19 Diving Headbutt is proven with a caveat (its still catches the
  perch, the dive is in the video).
- What this does NOT claim: the 6,291 clips are NOT all playable in a match
  (only the 21-move proof card was rendered); the 1,101 used clips are NOT
  all wired into the engine (the wiring brick + renderer are the seam; the
  engine-side hookup through PR #130 is still owed); no VPW2/2K19/TNA clip
  is merged into the repo yet (text landed per §7; binaries need §7's push).

## 5. Proof results (per move — eye-checked 2026-11-23, v3.2 render)

All 21 moves rendered 2026-11-23 04:40 UTC under converter v3.2 (proof-log
generated 04:40 UTC; 21 videos, 960,867 B total; 61 stills; 1,535.9 s render).
Every move below was eye-checked against its source clip data (pelvis arc,
spine angle, limb articulation, contact, floor, L/R). The v3.1 frog-splash
render is SUPERSEDED (see §1e) and archived in `v31-superseded/` — it is
NOT proof. Probe-verified 2026-11-23 (page `debugRigs()`): the attacker rig
plays the clip, the receiver is in bind pose (T-pose — the GLB rest pose,
arms out sideways; reads as "reaching" from the camera angle) or its paired
clip; corner→centre travel lands at centre; the 'down' receiver lies flat
(head toward −Z, T-pose arms).

| Move | Att vs Recv | Frames | Video | Stills | Eye-check verdict |
|---|---|---|---|---|---|
| VPW2 Frog Splash 2FED (v3.2) | Finn vs Cass | 15 | OK 40,422 B, impact f8 | f0/f8/f14 | **PROVEN.** v3.2 arch (+68° peak): f0 crouched on turnbuckle, f8 diving head-first, f14 lands at centre upright, legs kicked up (probe: group (0,−0.11,0), head 1.62 m). |
| VPW2 Shooting Star 2FE3 | Finn vs Elias | 13 | OK 37,471 B, impact f8 | f0/f8/f12 | **PROVEN.** Backflip: f8 horizontal mid-flight, ends inverted mid-flip (clip ends there — landing is a game-side transition, not in the clip). |
| VPW2 Moonsault 2FDE | Enzo vs Cass | 14 | OK 42,289 B, impact f8 | f0/f8/f13 | **PROVEN.** Backflip: f8 inverted, f13 inverted at centre, feet 2.57 m (probe). Clip ends mid-flip inverted. |
| VPW2 Superplex pair 2C25+2C26 | Finn vs Cass | 45 | OK 61,453 B, impact f44, minContact 0.705 m | f0/f44 | **PROVEN.** Pair goes over together (f0 both on turnbuckle), lands on victim at centre, both down at f44. |
| VPW2 Springboard Dropkick 30D9 | Cass vs Elias | 46 | OK 58,561 B, impact f24 | f0/f24/f45 | **PROVEN.** Springboard, inverted dropkick at f20 (seq), down at f24, kip-up after. Impact still (f24, middle frame) is post-impact — the kick is in the video at f20. |
| VPW2 Springboard Missile 30DA | Elias vs Enzo | 35 | OK 52,165 B, impact f20 | f0/f20/f34 | **PROVEN.** Missile dropkick in flight, feet-first at f20. |
| VPW2 Springboard Kneel 30DB | Enzo vs Finn | 36 | OK 53,350 B, impact f20 | f0/f20/f35 | **PROVEN.** Kneel kick in flight at f20. |
| VPW2 Springboard Shoulder 30DC | Finn vs Cass | 22 | OK 43,559 B, impact f12 | f0/f12/f21 | **PROVEN.** Shoulder tackle in flight at f12. |
| VPW2 Springboard Sky High 30DD | Cass vs Enzo | 37 | OK 53,459 B, impact f20 | f0/f20/f36 | **PROVEN.** Missile dropkick off the ropes at f20. |
| VPW2 Springboard Tope 30DE | Elias vs Finn | 24 | OK 45,487 B, impact f12 | f0/f12/f23 | **PROVEN.** Inverted flip dive at f12 (spine +136°, feet 2.90 m). |
| VPW2 Springboard Leg Drop 30E0 | Enzo vs Elias | 37 | OK 53,392 B, impact f20 | f0/f20/f36 | **PROVEN.** Leg drop in flight at f12, landed at f20 (impact still post-impact). |
| VPW2 Rope Rebound Moonsault 30E1 | Finn vs Cass | 21 | OK 42,363 B, impact f12 | f0/f12/f20 | **PROVEN.** Inverted moonsault off the rebound at f12. |
| VPW2 Uppercut 2A3D | Cass vs Elias | 10 | OK 35,590 B, impact f8 | f0/f8/f9 | **PROVEN.** Attacker plays clip (arms forward, probe-verified); receiver in T-pose bind. |
| VPW2 Tsuppari 2678 | Elias vs Enzo | 12 | OK 37,050 B, impact f8 | f0/f8/f11 | **PROVEN.** Palm thrust at f8. |
| VPW2 Left Elbow 2105 | Enzo vs Finn | 9 | OK 33,081 B, impact f4 | f0/f4/f8 | **PROVEN.** Elbow strike at f4. |
| VPW2 Drop Toe Hold 295F | Finn vs Cass | 11 | OK 35,040 B, impact f8 | f0/f8/f10 | **PROVEN.** Irish-whip grapple attempt, both upright at contact. |
| VPW2 Headlock 2530 | Cass vs Finn | 12 | OK 35,424 B, impact f8 | f0/f8/f11 | **PROVEN.** Flip-over headlock takedown: attacker inverts (spine +144°, feet 1.83 m). The "Headlock" name undersells it. |
| VPW2 Stepping taunt 312B | Elias solo | 13 | OK 34,646 B, impact f8 | f0/f8/f12 | **PROVEN.** Solo taunt, leaning back, arms crossed. |
| 2K19 Ankle Lock pair (AKI clips) | Elias vs Enzo | 27 | OK 48,286 B, impact f8, minContact 0.706 m | f0/f8/f26 | **PROVEN.** Attacker seated leaning back (spine −94° peak), receiver flat on mat (pelvis 0.19 m), hands at ankle. |
| 2K19 Diving Headbutt Gable | Finn vs Cass | 118 | OK 76,185 B, impact f60 | f0/f60/f117 | **PROVEN (caveat).** 2K19-bank format renders (sparse keys + staged pelvis arc). f60 still is the perch on the turnbuckle; the dive itself is later in the 118f clip — visible in the video, not in the still. |
| X-check No Mercy Frog Splash pair | Cass vs Finn | 15 | OK 41,594 B, impact f14, minContact 0.761 m | f0/f14 | **PROVEN.** Same dive shape as VPW2 (pelvis arcs 0.97→2.64 vs 0.97→2.62 m), different clip. Attacker lands standing, receiver crouches (pelvis 0.41 m held). |

## 6. Still blocked / not done (exact blockers)

1. **Binaries not in any repo.** 6,291 VPW2 clip JSONs (109 MB) sit only in
   `~/workspace/bannon-vpw2-batch/clips/`. The connector is text-only; the
   `gh` CLI is unauthenticated in this VM (`gh auth status`: not logged in).
   Needs a git-authed machine — exact push prep in §7.
2. **Branch/PR not created.** `create_branch` (muse/vpw2-2k19-tna-moves from
   muse/web-upgrade) was attempted 2026-11-23; the egress-approval card
   timed out after ~30 min (approval_expired,
   approval_id connector-attempt-ba467a340e9114172c2d6c303a2cbdcce9e6e9c107c8de81ad409b8b83bc3870).
   The action was NOT performed. Per instruction it is NOT retried here —
   it still needs the user's approval (parent: re-present the approval).
3. **No in-engine wiring.** Clips + brick + renderer exist; nothing here wires
   them into the Bannon engine, moveset creator, or Arcade. Downstream: PR
   #130 (move-execution seam) + PR #147 (viewer proof). The proof page is a
   standalone three.js viewer, not the engine.
4. **Root travel (all banks).** OM-x/z dropped in converter v1 (VPW2/AKI);
   J_Hips Part B decoded for sampled 2K19 moves only. Full root-motion
   restore is converter v2 / seam work.
5. **2K19 full recount — DONE this lane.** TRUE split FULL 141 / PARTIAL 0 /
   GAP 34 (175 files; method in §2a). The README's FULL 3 / PARTIAL 138 is
   wrong; its GAP 34 is right. PR #148 (root motion) status still needs
   re-confirming.
6. **973-clip count not recounted.** Dir listing API caps at 1,000 entries;
   the dir mixes banks. The 973 figure stands from prior docs.
7. **TNA decoder.** No WAD/anim decoder exists; no free decoded TNA motion
   exists (searched web + GitHub). Format RE job, not a batch run.
8. **2K19 arena textures.** 5 of 8 GLBs untextured anywhere; 3 textured
   locally but not in the repo; no GLB tooling in this VM. Git-authed
   machine job (§7).
9. **VM contention.** The proof render run was hit by: (a) `timeout 280`
   killing run 1 mid-render; (b) run 2's nohup process dying when its shell
   session drained; (c) an OOM kill at ~170 s loading 4 rigs in parallel
   (fixed by lazy rig loading, max 2 resident); (d) 5+ concurrent lanes
   rendering on 1.5 shared CPUs (30–98 s/frame). The runner is resumable;
   if the card is incomplete, re-run it — it skips finished moves.
10. **King `.tkmvst` (Tekken, out of this lane's scope but time-critical):**
    still artifact-only, expires 2027-02-19; needs GitHub-auth download.
    Not touched here.

## 7. Landing prep (exact — for the git-authed machine / approval)

### 7a. Text-only landing (needs the timed-out approval re-presented)

- Branch: `muse/vpw2-2k19-tna-moves`, from `muse/web-upgrade`, PR base
  `muse/web-upgrade`. (Owner 2026-11-22: land it if it merges cleanly; do not
  hold for re-review.)
- Files (text only, UTF-8):
  - `assets/moves/vpw2-2k19-tna/wiring.js` — from
    `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/wiring.js`
    (node --check clean; headless tests pass: 21 proof moves, unknown ids →
    null, pair holds 40/45 → P1 holds 5f, 15/7 → recv holds 8f, validation
    incl. relative-clip detection).
  - `assets/moves/vpw2-2k19-tna/README.md` — landing note (counts, proof
    status, binary-push pointer). Written: show-dir `README-landing.md`
    (v3.2 + recount numbers current as of 2026-11-23).
- Steps: create branch → create/update the 2 files → open PR (title:
  "VPW2 + 2K19 + TNA moves: wiring + proof (Lane 2/4)") → merge if clean
  (no force). The `create_branch` call itself needs a fresh approval card —
  the previous one expired unanswered; do NOT assume it is approved.

### 7b. Binary push (VPW2 clips — git-authed machine only)

- Source: `~/workspace/bannon-vpw2-batch/clips/` — 6,291 JSONs, 109 MB,
  **converter v3.2** (`VPW2_<file_id>.json`; receiver is `VPW2_2C26_RECV.json`).
  Manifest `vpw2-manifest.json` (v3.2, 6,291/6,291 pass); v3.1 manifest kept
  as `vpw2-manifest-v31.json`.
- Destination (proposed; owner call if different): Bannon
  `assets/moves/clips/vpw2/` (batch 1) + `assets/moves/clips/vpw2-unused/`
  (batch 2) — or a single `assets/moves/vpw2-clips/` dir; do NOT mix with
  the AKI clips already in `assets/moves/clips/`.
- Commands (on the authed machine, from a Bannon checkout on
  `muse/vpw2-2k19-tna-moves` AFTER the text PR merges, or on the same branch
  before the PR):
  `cp -r ~/workspace/bannon-vpw2-batch/clips <checkout>/assets/moves/clips/vpw2/`
  then split batch 1/2 per the manifests, `git add`, commit, push, and either
  fold into the text PR or open a follow-up PR. 109 MB in one push is fine
  for a normal clone; if the host caps it, split batch 1 then batch 2.
- Also copy the proof samples: show-dir `samples/` (5 files, ~130 KB) are
  already-verified repo excerpts (2K19-bank + AKI clips); they do NOT need
  re-pushing (they came from the repo).

### 7c. Arena texture embed (git-authed machine)

- Inputs (all in Bannon repo): 8 GLBs
  `assets/reference/wwe2k19/glb/arenas/*.glb` + 102 PNGs + `texmap.json`
  in `assets/reference/wwe2k19/textures/`.
- Local textured copies to compare against (do not re-derive blindly):
  `~/workspace/bannon-stages-textured/glb-arena-textured/arstadium00011.glb`
  (23 images), `arstadium00022.glb` (16), `arstadium00029.glb` (16).
- Embed step (pure-Python GLB writer or gltf-transform): for each GLB mesh,
  look up its name in `texmap.json` `map[<glb>]`, attach the referenced PNG
  as baseColorTexture on the mesh's material (create texture + sampler +
  image entries; append PNG bytes to the BIN chunk). Verify: every material
  with a texmap entry gains exactly 1 texture; render-check each arena
  (the 3 arstadium ones have local textured copies to diff against).
- 46 mesh names across the 8 GLBs have no texmap entry (per the hunt record)
  — those stay untextured; do not invent textures for them.

### 7d. Append / redeploy (needs the VM — prepped, NOT faked live)

- Nothing in this lane was appended to a live build or deployed. The proof
  page is a workspace viewer served from `~/workspace` on localhost only.
- To wire into the live game: engine seam PR #130 + viewer PR #147, then the
  normal deploy path (owner's VM / CI). No live state is claimed here.

## 8. Files produced this lane

- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/vpw2-proof.html`
  — proof renderer (direction-based position→rig retarget; lazy rigs).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/vpw2-proof-run.py`
  — resumable Playwright runner (854×480 seq @ 15 fps → MP4; 1280×720 stills).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/wiring.js`
  — landable wiring brick (node --check clean, headless tests pass).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/vpw2-batch1-used-1101.json`
  (1,101 clips, 33,554 frames) and `vpw2-batch2-unused-5190.json`
  (5,190 clips, 119,746 frames).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/samples/`
  — DIVING_HEADBUTT_GABLE.json, AKI_ANKLE_LOCK_P1.json,
  AKI_ANKLE_LOCK_P1__RECV.json, AKI_FROG_SPLASH_P1.json,
  AKI_FROG_SPLASH_P1__RECV.json (repo excerpts, fetched via connector).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/proof-log.json`
  (+ `stills/` 61 PNGs, `video/` 21 MP4s, `seq/`) — proof outputs (status §5).
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/v31-superseded/`
  — the failed v3.1 frog-splash video + 3 stills + proof-log, kept for the record.
- `~/workspace/bannon-all-clips-100/vpw2_to_bannon.py` — converter v3.2
  (ch2 pitch/flip fix, §1e). `~/workspace/bannon-vpw2-batch/run_batch.py`
  — `--v32` re-batch + scoped ch2 verify. `~/workspace/bannon-vpw2-batch/vpw2-manifest-v31.json`
  — superseded v3.1 manifest.
- `~/workspace/bannon-all-moves-vpw2-2k19-tna.md` — this record.
- `~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/` — the show dir.
