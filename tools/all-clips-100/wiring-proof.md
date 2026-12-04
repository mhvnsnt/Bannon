# Bannon all-clips-100% — lane 4 record: WIRING + PLAYABLE PROOF

**Lane:** 4 of 4 (wire decoded clips into the moveset creator + move-execution
seam + playable proof renders). **Date:** 2026-11-22/23 UTC.
**Work dir:** `~/workspace/` — mod-pack work under
`bannon-modded-move-packs/`, this lane's outputs under
`bannon-all-clips-100/`.

**Headline counts**

| Thing | Count |
|---|---|
| Moves choosable in the creator (decoded, assignable) | **27 of 35** |
| Moves defs-only (no clips — listed, never faked) | **8 of 35** |
| Decoded clip files landed (`decoded/<hash>.json` + manifest) | **135 unique, 137 rows** |
| Move families with playable proof (eye-checked renders) | **6 of 6 attempted** (see §4) |
| Moves with FK-evidenced paired (attacker + receiver) proof | **1** (Coup De Grace 2) |
| Seam brick headless tests | **20/20 PASS** (engines + comebacks + diving + seam, real bricks) |
| Creator headless harness | **20/20 PASS** |
| `node --check` | clean on creator, demo (v2), seam |

Owner rules honoured throughout: never fake a move; finisher slot stays empty
until a real decoded move is assigned; never default to a generic; never
present bind pose as a move.

## 1. Moveset creator wiring — DONE

- `MOVESET_CREATOR_MOVES.json` rebuilt via
  `build_moveset_creator_moves.py --decoded=<id>=<path>` for all 27 moves
  with clips, then patched with per-move `primary_clip`
  {bracket, clip_hash, adef_slot, adef_sub, adef_frames, frames, basis},
  `decoded_clip_hashes`, `decoded_clip_count`, `missing_segments`,
  `orphan_clips`, and top-level `wiring_updated: 2026-11-22`,
  `wiring_note`, `known_discrepancies`.
- Counts now: **decoded 27, staged-undecoded 0, in-hand-undecoded 0,
  defs-only 8**; 35 total (Dexter 10, Golden 25); clip files 137.
  Categories: finisher 11 / signature 14 / regular 10.
- `BANNON_MOVESET_CREATOR.html`: embedded `MOVES_DATA` re-embedded from the
  patched JSON; `node --check` clean; headless harness **20/20 PASS**,
  including: finisher slot starts EMPTY (null); defs-only Middle Rope Bomaye
  refused with "needs decode" and the slot stays empty; decoded Coup De
  Grace 2 assigns to finisher; category must match slot; 1 finisher + 2
  signatures + 4 regulars fill and export; `resolveFinisher` from `top_rope`
  OK for CDG2, from `ladder` refused with `fallback: 'none'`; all 11 decoded
  finishers resolve from their own launch spot.
- **The 8 defs-only moves (no clips — do not fake):** Middle Rope Bomaye,
  Military Press GTS, Project Angle, Sacred Silence, Saiba Express,
  Sandie Driver 3, Standing Lawn Dart, Switchblade Combo.

### Primary-clip mapping (`bannon-modded-move-packs/adef-clip-map.json`)

- Primary = lowest Adef slot whose clip is in hand. Adef bracket id is
  `states[0].node.kv["3196319741"]`; Adef value `2027243719` = frame count
  (decoded frames = Adef + 1, verified across all refs except one — see §6).
- Golden long-number filename brackets (e.g. `10559500793084656627`) are the
  **decimal FNV-1a-64 hashes of the 9-hex bracket ids** — matching must be
  done by hash, not by filename string.
- **26 of 27 moves with clips have a slot-0 primary.** Rope Walking Coup De
  Grace has none by hash (see §6).
- Payload-identity verified sample-by-sample: `[40944a001] == [45139a000]`
  (CDG2 main) and `[40944a040] == [45139a040]`. The Rope Walk stomp clip is
  payload-identical to the CDG2 main clip — it is not a second, distinct
  proof.
- The fill-gaps "by elimination" mapping was **disproved**: file
  `[40944a000]` (491 frames) is NOT the rope-walk segment clip `61000a000`
  (Adef 200 frames); it is an unreferenced orphan. `61000a000` is genuinely
  missing.

### Known discrepancies (also recorded in the JSON)

- Clip `40949b002` (Rainmaker + Rainmaker 4, slot 2 sub 1): Adef frames 230
  vs verified decode 243 — decode wins, Adef treated as stale.
- `61000a000` missing; `[40944a000]` orphan, not the rope-walk segment.
- Shared landed files `1145318C3C435AC2` / `5C87C5834969F791` (Powerbomb
  H-Bomb 1/2) carry `move_name` = H-Bomb 1 but `motion_id` = 55252 (H-Bomb 2)
  in the file; per-row `motion_id` is correct in `clips-manifest.json`.
  Consumers must key off the manifest row, not the file's `motion_id`.

## 2. Move-execution seam — DRAFT BRICK, TESTED, NOT LANDED

File: `bannon-all-clips-100/BANNON_MOVE_EXECUTION_SEAM.html`
(`node --check` clean; headless test **20/20 PASS**).

- **Clip resolver** (`resolve()`): refuses unless the clip hash is in the
  move's decoded set AND in the verified set (135/135). Paired play
  (`needReceiver`) refuses unless the receiver clip is FK-evidenced —
  currently only Coup De Grace 2 (`44702D8ACFA6B6F9`). A receiver role is
  NEVER assigned by the a/b variant name.
- **Creator → engine** (`fighterFromMoveset()`): builds a fighter's
  finisher wiring from a moveset-creator export; refuses on an empty
  finisher slot or an undecoded finisher (no generic).
- **Finisher trigger** (`triggerFinisher()`): the diving brick's call order
  — `resolveFinisher` → launch-spot gate (creator's rule: a non-standing
  move fires only from its own launch spot) → clip resolve → `selectTarget`
  → `tableBreakCheck` → `playClip` → `impact` → `afterDiveWinCheck`. Any
  refusal holds the trigger; nothing falls back to a generic dive.
- **`playMatch` tick hook** (`createPlayMatchHook()`): drives the comebacks
  brick's `matchTick` (clock, comeback cooldowns, entry queue), finisher
  triggers, pin breakups and run-in checks. Tested end-to-end against the
  REAL diving, comebacks and match-engines bricks: a fatal-4-way live match
  was created, Finn's CDG2 triggered from `top_rope` (clip
  `3F4D42E950B75DE4`, receiver `44702D8ACFA6B6F9`, target Cass), and refusals
  verified for wrong spot (`ladder`), empty finisher slot, and zero stock.
  The tick advances the clock (`elapsedSec === 1`) and processes triggers.
- **Status / exact blocker** (also in `status()`): PR #130 (move-execution
  seam, OPEN, stacked on #117) is not merged; **there is no
  mhvnsnt/Bannon checkout in this VM and no git auth**, so the seam cannot
  be appended to `BANNON_v150.html`, the engine, or any PR from here. Landing
  needs a checkout + git auth + the #130 review. The live `playMatch` tick
  hook does not exist in the engine yet — this file IS the hook draft.
  Damage / impact frame / pin window / table-break threshold are NOT in this
  brick: they live in the undecoded `MatchCreatorTables.jsfb` (Batch A1) and
  are recorded as pending, never invented.

## 3. Demo viewer — PARALLEL-LANE v2 VERIFIED (my rewrite was replaced)

`bannon-modded-move-packs/demo.html` is now the parallel lane's **v2
("decoded clips live")**, which replaced my rewrite. I did not re-rewrite it
(that would just re-create the race). I verified the v2 headlessly instead:

- **27/27 Play buttons enable** via `decoded/clips-manifest.json`
  (`checkManifest()` counts rows per `motion_id`; CDG2 tagged
  "decoded ✓ (5 clips in decoded/)"). Verified with a stubbed DOM +
  `fetch` returning the real manifest.
- Applies the D-conjugation correctly (`q → (x,-y,-z,w)`,
  `t → (x,-y,-z)/100`), skips marker/camera/IK joints, drives `vector`
  from `J_Root`, uses locally vendored three r128, and has a `?shot=1`
  still mode (that is how the sibling's `cass_solo_f150.png` was made).
- The v2 lists **only the 27 decoded moves**; the 8 defs-only moves are not
  shown at all (not even as disabled rows). No undecoded move can be played.
- **Divergence to flag (not silently fixed):** the v2 assigns a paired
  receiver as the move's **first 'b'-bracket clip** — a naming heuristic,
  not FK evidence. That contradicts this lane's seam rule and the FK
  profiles in §4: e.g. its Helluva "receiver" `50653b001` is a crouched
  figure (hips 0.32 m, spine vertical), not a downed receiver, and its
  Chaotic Dragon Suplex "receiver" `33980b010` is unprofiled. Only CDG2's
  pairing is FK-evidenced. The demo's paired playback and the seam's paired
  refusal disagree by design decision — the parent/owner should pick one
  rule (recommendation: the seam's FK-only rule).
- The v2's header also records a GLB defect this lane did not see: Big Cass
  `M_Bottoms` is "broken in the GLB (1,372 verts fallback-weighted to
  `vector` — stretches into a fin off bind pose)", so the v2 hides that
  mesh. **This lane's render page does NOT hide it, and this lane's renders
  show no fin** (Cass's lower body reads clean in all 31 stills). Open
  discrepancy: either the fin only appears in poses/frames this lane did
  not render, or the v2's claim is frame-specific. Not blocking the proof.

## 4. Playable proof renders — DONE (eye-checked)

Renderer: `bannon-all-clips-100/render-proof.html` + `render-shots.py`
(Playwright + Chromium, vendored three r128 under `vendor/`, HTTP-served
from `~/workspace`). Full FK per frame: rotations D-conjugated, positions
bind + `D @ t_offset / 100`. Renders in `bannon-all-clips-100/renders/`
(31 PNGs, 1280×720, 3.5 MB).

### Basis fix (proven, not assumed)

`R_glb = D @ R_skel @ D` with `D = diag(1,-1,-1)` (180° about X); max
rotation-matrix error 8.6e-05; translations exact. A clip quaternion maps as
`q_glb = (x,-y,-z,w)`. The original `demo.html` applied raw clip
quaternions — a wrong pose. Frame 0 of every render shows Finn standing
upright, not twisted, which is the empirical check. Conversion verified
headlessly: CDG2 converts to 346 frames, 72 named joints at frame 0, 1
unknown bone skipped, D-conjugation exact for `J_Hips`.

### Re-base (measured from the clips, not guessed)

The CDG2 clip is three segments spliced in different local spaces. Frames
0–173 stand on the turnbuckle (feet +0.05–0.09 m above group origin);
frames 225–345 stand on the mat, whose level in clip space is glTF
y = −1.3332 (root y −1.3332, feet −1.23, hips −0.31…−0.39). So the figure
group sits at **+1.3332 m** above the mat: phase 1 stands on the top
turnbuckle (1.33 m — the top rope), phase 3 lands on the mat. The splice
between f213 (feet +0.09) and f224 (feet −1.25) drops the figure 1.1 m in
one frame — authored segment splice, not a decode error (world pose stays
continuous across it; lane 1 measured world joint steps of 1.4–9.9 cm at
the re-basing jumps in 9/27 moves). The same re-base rule (median root Y
over the last 20 frames) was computed for every family primary: all are
0.0000 m except CDG2 (+1.3332 m) — the method reproduces the CDG2 value
exactly, which validates it.

Cass's staging comes from the clip's own `J_Opponent` track: opponent at
clip-space (x=0.076 m, y=−1.33 m, z=3.029 m) — 3.03 m along Finn's dive on
the mat. With Finn at the near-left corner (−2.9, 0.3) yawed 51° to dive
diagonally, Cass lands at (−0.52, 0, 2.17), yaw 51°. The receiver clip
(`44702D8ACFA6B6F9`) has NO re-base (root y = 0.00 all frames); Cass's
group sits on the mat.

### Family proofs (6 families, all eye-checked)

| Family | Move (clip) | Renders | What the eye-check shows |
|---|---|---|---|
| Diving / top-rope finisher | Coup De Grace 2 (`3F4D42E950B75DE4`, 346f) + receiver (`44702D8ACFA6B6F9`, 268f) | `cdg-f000`, `cdg-f174`, `cdg-f200`, `cdg-f213`, `cdg-f230`, `cdg-f230-close`, `cdg-f345` | Finn perched on the top turnbuckle (f174) → airborne tucked at apex (f200, feet 1.0 m up) → descending over Cass (f213) → feet-first landing ON Cass's torso (f230) → standing recovery (f345). Cass lies flat (receiver f150–267). Finn's feet land ~0.3 m past Cass's centre, on his lower torso/hips — the clip's own geometry, not a staging error. |
| Standing suplex finisher | Chaotic Dragon Suplex (`F20977B1BCCEDE93`, 516f, 26 tracks) | `suplex-f000`, `suplex-f244-side`, `suplex-f515` (+ `suplex-f244` centre view, superseded) | f244 from the side is an unmistakable dragon-suplex bridge: body horizontal, arched backward, head near the mat, legs extended. Only 25 bones apply (26-track clip); arms/legs are J-bones so the pose still reads. |
| Standing lariat finisher | Rainmaker (`9968B8990212A39E`, 338f) | `rainmaker-f000`, `rainmaker-f097`, `rainmaker-f337` | f97 = max right-arm forward reach (0.66 m, wrist 1.21 m): lariat arm extended toward the opponent in a wide lunge stance. f140 (hips apex) was the run-up, not the impact — re-picked by reach. |
| Standing signature (scoop slam) | Kyle Fletcher Scoop Slam (`FBE583E116C07231`, 296f) | `scoop-f000`, `scoop-f071`, `scoop-f295` | f71: the lift — both arms raised high above the head, body upright, one leg raised. Reads as a scoop-slam lift. |
| Corner finisher | Helluva Kick/Blue Thunder Bomb Combo (`3500F6DA73BF6E06`, 208f) | `helluva-a003-f000`, `helluva-a003-f104`, `helluva-a003-f207` | **Not the primary.** The primary `3500F4DA73BF6AA0` is a VICTIM clip (FK: hips 0.14 m, 100% below 30 cm — lying down). The attacker proof uses slot-3 `50653a003` (upright, hips max 1.11 m): crouch (f0) → kneeling over the drop point (f104) → standing, arms up (f207). The slot-0 Helluva Kick clip `42215a000` is missing. |
| Top-rope finisher #2 | Standing Shooting Star Press Kamigoye — Kamigoye segment (`E19FE150CC7A0B29`, 411f) + SSP landing segment (`F6AD6707E6152A23`, 418f) | `ssp-55155-f000`, `ssp-55155-f205`, `ssp-55155-f410`, `ssp-b100-f209` | **Not the primary.** The primary `ED974C07E0D0FCB8` is a VICTIM clip (FK: spine horizontal 100%, hips 0.12 m — lying flat for all 273f). The attacker proof uses the Kamigoye segment `55155a000` (upright throughout, hips never below 30 cm): f205 is a running knee-strike lunge, arms spread. `55144b100` f209 shows the SSP landing/recovery (flat → rising → standing). The flight segment `55144a000` is missing. |

Role-evidence renders (kept in `renders/`, NOT presented as attacker
proofs): `helluva-f000/f057/f113` (the victim clip — Finn lying down),
`ssp-f000/f128/f272` (the victim clip — Finn lying flat). These are what
proved the primaries are victim segments; presenting them as the attacker
doing the move would be false.

### Caveats on the proofs (read before showing these)

- **Pairing sync is approximate.** Attacker and receiver are separate move
  segments, not one synced timeline. In the CDG2 stills both clips are
  shown at the same frame number, so Cass is already down while Finn is
  still climbing (his fall happens ~f53 of his clip; Finn jumps ~f174 of
  his). A real paired timeline would delay the receiver's fall until
  impact. The stills prove each clip's pose is real, not that the two
  timelines are synced.
- **Solo family proofs have no opponent.** The suplex/rainmaker/scoop/
  helluva/ssp renders are Finn alone doing the attacker segment; the
  receiver clips for those moves are not FK-assigned, so no receiver is
  shown rather than a guessed one.
- **The GLBs carry no textures** (0 images, 1 white material
  `2k26_default`, baseColorFactor white). The white look is the asset's
  real state — texturing is a separate workstream (there is a Bannon PR
  stream for texturing the stock GLBs) — not a render bug. The proof is
  about pose/motion, which the renders show clearly. (See also the
  `M_Bottoms` note in §3.)
- **The ring is a procedural stand-in** (mat/posts/ropes), not 2K geometry;
  the turnbuckle platform under Finn's feet is a stand-in slab. The
  figures, clips and staging geometry are the real decoded data.
- **Receiver end pose:** at the end of `44702D8ACFA6B6F9` Cass is lying on
  his back with his legs still raised — that is the clip's real end pose
  (the segment ends mid-recoil), not a retargeting error (rigid bones
  0.000 cm spread; pose coherent).

## 5. Verification — DONE (final pass, 2026-11-23 ~00:35 UTC)

- `MOVESET_CREATOR_MOVES.json` + embedded `BANNON_MOVESET_CREATOR.html`
  still consistent (27 decoded / 8 defs-only, `wiring_updated:
  2026-11-22`, `primary_clip` present) — the parallel lane did not clobber
  them after the last re-embed.
- `node --check` clean: creator script, demo v2 script, seam script.
- Creator harness **20/20 PASS** on the current files.
- Demo v2 headless: **27/27 Play buttons enabled** via the real manifest.
- Seam headless: **20/20 PASS** (real engines + comebacks + diving bricks).
- Demo conversion (this lane's rewrite, before it was replaced): CDG2
  346 frames, 72 joints, 1 unknown bone, D-conjugation exact — the v2
  implements the same conversion (verified by reading its source; its
  `applyClipFrame` uses the identical `(x,-y,-z,w)` / `(x,-y,-z)/100` map).

## 6. Still blocked — and why

| Blocked item | Why |
|---|---|
| 8 defs-only moves (listed in §1) | No clips exist for them in either pack. Nothing to decode, wire or render. Do not fake. |
| Rope Walking Coup De Grace (full move) | Rope-walk segment `61000a000` missing; `[40944a000]` is an orphan, not that segment. The stomp part is payload-identical to CDG2, so it has no distinct proof. The move is incomplete until `61000a000` (and `45139a030`/`45139b030`/`45139b040`) are found or re-decoded from the source. |
| Missing slot-0 segments | Helluva Kick `42215a000` (+ `50653a000`/`50653b000`, `42233a025`/`42233b025`, `50653b080`); Standing SSP `55144a000` (the flight); Stinger Splash `42208a000`; Rainmaker 2 `42008b010`; Remigiri `39963b010`; plus all defs-only clips (3–4 each). The family proofs above use the best available attacker segment and say so. |
| Paired play for 26/27 decoded moves | FK receiver roles assigned for 1 move only (CDG2). The seam refuses paired play for the rest; the demo v2's 'b'-bracket heuristic is not evidence. FK-profiling the remaining 'b' clips is the next step. |
| Seam landing (PR #130) | No Bannon repo checkout in this VM, no git auth; PR #130 open, stacked on #117. The brick is delivered standalone + tested; landing is a repo-side step. |
| Damage / impact / pin / table-break | `MatchCreatorTables.jsfb` undecoded (Batch A1). Null/refused, never invented. |
| FK "0/27 PASS" | Checker artifact, not a decode failure (lane 1, `fk/fk-diagnosis-lane1.json`): rigid bones spread exactly 0.000 cm on all 27 moves; the only WARN is `J_Root→J_Hips`, an animated translation segment, not a rigid bone. The §8 step-4 criterion needs amending to exclude that pair. |
| `40949b002` frame discrepancy | Adef says 230 frames, decode says 243. Decode wins; Adef treated as stale. |
| Textures | The GLBs have no texture maps (see §4). Renders are white by asset state, not by render error. |

## 7. Files produced / changed by this lane

- `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json` — rebuilt + patched (27 decoded, primaries, missing/orphan/discrepancy fields).
- `bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html` — snapshot re-embedded (27 decoded).
- `bannon-modded-move-packs/adef-clip-map.json` — per-move Adef→clip map with primaries, orphans, missing segments, frame mismatches.
- `bannon-modded-move-packs/decoded/` — 135 landed clip JSONs + `clips-manifest.json` (146.5 MB; built with the decode lane's own `tools/build_mod_landing.py`, deterministic — the parallel lane's run produces identical output).
- `bannon-all-clips-100/BANNON_MOVE_EXECUTION_SEAM.html` — the seam brick (resolver + tick hook + finisher triggers), 20/20 headless.
- `bannon-all-clips-100/render-proof.html` + `render-shots.py` + `vendor/three.min.js` + `vendor/GLTFLoader.js` (three r128, vendored locally) — the proof renderer.
- `bannon-all-clips-100/renders/` — 31 PNGs (23 proof stills + 6 victim-segment role-evidence stills + 2 superseded centre views).
- `bannon-all-clips-100/wiring-proof.md` — this record.
- `bannon-modded-move-packs/demo.html` — this lane rewrote it (manifest-driven Play, landed-format conversion, D-conjugation fix, headless-verified); the parallel lane later replaced it with v2, which this lane verified instead (see §3). The v2 satisfies the task's demo requirement.
- Scratch (ephemeral, `/tmp/`): `creator-harness.js`, `creator-script.js`, `demo-script.js`, `seam-script.js`, `diving-script.js`, `engines-script.js`, `comebacks-script.js`, `fk_side.py`, `*-side.png` FK plots, `cdg-shots.json`, `family-shots.json`, `family-shots2.json`.

## 8. Recommended next steps (for the parent / owner)

1. **FK-profile the remaining 'b' clips** (same method as §4: hips height,
   spine-horizontal fraction, travel) to assign receiver roles for the
   other 26 moves — that unblocks paired play in the seam and lets the demo
   v2's receiver assignments be replaced with evidence.
2. **Decide the receiver rule** (seam's FK-only vs demo's 'b'-bracket
   heuristic) so the two stop disagreeing.
3. **Land the seam**: Bannon checkout + git auth, append to
   `BANNON_v150.html`, PR #130 review (Mars), both deploy lists, phone_play
   census.
4. **Hunt the missing slot-0 segments** (`61000a000`, `42215a000`,
   `55144a000`, `42208a000`, `42008b010`, `39963b010`) in the source packs —
   they are the difference between the Helluva/SSP/Rope-Walk proofs being
   segment proofs and full-move proofs.
5. **Amend the FK criterion** to exclude `J_Root→J_Hips` (lane 1's
   recommendation), and **texture the stock GLBs** (separate PR stream) so
   future proofs are not white.
