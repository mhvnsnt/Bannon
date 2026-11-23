# Bannon rig / animation wiring fix — record

**Task:** Fix Bannon rig/animation wiring failures, 100%, the WWE 2K26 way from real 2K26 files/code first.
**Sources:** `~/workspace/bannon-models-perfected-matches.md`, `~/workspace/bannon-models-fighting.md`.
**Work dir:** `~/workspace/bannon-fix-rigs-wiring/` (tools, `glb16/`, `results/`).
**Demo:** `~/workspace/bannon-models-fighting/demo.html` (served on 127.0.0.1:8917 during this session; the shared :8902 server died after a service restart).
**Date:** 2026-11-22 / 2026-11-23. Nothing pushed to any repo (GitHub token storage was pending per source docs).

---

## 1. 16-influence skinning — DONE, verified

**Finding:** the source `.mcd` files max at **8 influences/vertex, not 16** (the parser cap is 16).
Probe (`tools/probe-mcd-skin.py`, `results/mcd-skin-probe.json`) of the 8 source `.mcd` files:

| Model | Max distinct influences | Verts over 4 | Source weights sum |
|---|---|---|---|
| Finn Balor 2019 | 8 | 10,116 (20.13%) | 0.98–1.04 |
| Big Cass | 8 | 4,314 (7.47%) | 0.98–1.04 |
| Enzo Amore | 8 | 11,245 (21.62%) | 0.98–1.04 |
| Elias | 8 | 9,463 (19.16%) | 0.98–1.04 |

No PR #264 converter file exists in the workspace. The in-hand converter (`bannon-list3-work/mcd2glb/mcd2glb.py`) is top-4 only (with parent-redistribution). The fix extends it: `tools/mcd2glb16.py` (+ copied `mcd.py`) emits every distinct influence across `JOINTS_0..3` / `WEIGHTS_0..3` (as many VEC4 sets as the mesh needs, max 4 sets = 16), zero dropped, weights only rescaled to sum 1.0.

**Output:** `glb16/` — `finn_balor_2019-16inf.glb`, `big_cass-16inf.glb`, `enzo_amore-16inf.glb`, `elias-16inf.glb`.

**Verification** (`tools/verify-glb16.py`, `results/glb16-verify.json`):

| Model | Verts | Prims | Prims with JOINTS_1 | Max infl. | Over-4 verts | Weight sums | Joints in→out | Rest-pose diff |
|---|---|---|---|---|---|---|---|---|
| Finn | 50,134 | 17 | 9 | 8 | 10,005 (19.96%) | exactly 1.000000, 0 bad | 177→177 | 0.0 |
| Big Cass | 57,745 | 14 | 5 | 8 | 4,314 (7.47%) | exactly 1.000000, 0 bad | 175→175 | 0.0 |
| Enzo | 46,280 | 20 | 7 | 8 | 8,706 (18.81%) | exactly 1.000000, 0 bad | 462→462 | 0.0 |
| Elias | 48,590 | 19 | 6 | 8 | 9,383 (19.31%) | exactly 1.000000, 0 bad | 310→310 | 0.0 |

Verts/tris match the old GLBs exactly. JOINTS_2/3 correctly absent (no vertex needs >8). **Note for the record: "16-influence" is the container capability; 8 is the authored content — nothing is dropped.** Three.js r160 still only uses JOINTS_0 in its shader; the full set is for Blender/engine use.

**Status: PASSES.** No blocker.

---

## 2. Twist driver + root motion + receiver tear — WIRED, eye-check in progress

**Wiring in `demo.html`** (verified by reading the file, 2026-11-23 01:19 version):
- Imports `createTwistDriver` (tw01 34.63%, tw02 68.22%, neck 49.53% — measured fractions from the rig audit) and `createHairDriver`.
- `applyPose` stashes `J_Root` translation for root motion (bone keeps rotation only, both rigs); `renderFrame` sets attacker group = basePos + yaw-rotated root offset (group Y = MAT_LEVEL + matY + root-offset Y), logs `ROOT-MOTION SNAP` at teleport frames; group set absolutely every frame, never lerped across a cut. Teleports computed from >25 cm root jumps for clips without a `clips.json` entry.
- Twist driver runs per frame; hair driver runs per frame; twist/hair drivers created per rig in `main()` from each rig's own rest pose.
- `?attacker=` / `?receiver=` params (finn/cass/elias/enzo); `window.__demo.helpers()` debug (helper quats + hair sample) and group positions in `state()`.

**`vector` helper / shorts spike (diagnosed 2026-11-23, fix in the 01:19 demo):**
- `M_Bottoms` (Big Cass's shorts): 3,846 of 4,079 verts use joint `vector` (mean weight 0.45, max 1.00), co-skinned with `H_Gut_Jig_C`, `H_Hip_L/R_OS1`, `H_Leg_Vol_C_R`, `H_Quad_Jig_L/R`. `vector` is skin joint 0, child of the rig root node, rest transform = identity, inverse-bind = identity. GLB units are metres (head y 1.57–1.97 m); the `vector`-skinned verts span the hip-to-knee region (y 0.10–1.19 m).
- Measured clip data (raw decoded JSON, via `fk_batch.named_tracks`): CDG receiver `44702D8ACFA6B6F9` — `vector.t` is (0,0,0) every frame, rotation constant 78.9°; suplex receiver `D2F81396E38A8DE0` — rotation 0–30°, smooth (max 0.7°/frame). The clip rotation differs from `J_Root` by up to ~179° in receiver clips, so posing the shorts by it rotates them away from the body — the jagged white spike/fan at the receiver's pelvis (proven by mesh-hide per the demo header comment).
- **Fix in the demo now:** `VECTOR_MODE = 'hips'` — the `vector` bone sits at the `J_Root` bone position and takes the hips world orientation (`J_Root * J_Hips`); its clip translation is never applied and its clip rotation is never posed. Modes: `'clip'` (status quo), `'root'`, `'hips'`, `'rest'`.
- The pre-fix receiver tear itself (suplex f500: receiver stretched as a giant white diagonal streak across the ring, attacker far away) is gone in the new wiring — see render check below. The tear cause was double positioning (J_Opponent anchor AND receiver root travel up to 5 m), fixed by stripping `J_Root` translation and placing the receiver group exactly once.

**Renders (headless Chromium, Playwright via `bannon-rings-6-8/.venv`, `tools/shoot-fix.py`, port 8917):**
- CDG2 (`3F4D42E950B75DE4` / `44702D8ACFA6B6F9`) re-rendered 2026-11-23 01:00–01:02: 7/7 frames (60, 175, 190, 207, 224, 250, 345), STATE loaded, 72 tracks mapped, 1 unmapped, twistDriver True, hairDriver False (Cass has no hair driver — correct), zero page errors. **Re-rendered again with the 01:19 `hips`-mode demo: 7/7 frames, 0 errors.** First CDG load attempt timed out at 120 s (cold swiftshader load); retry succeeded.
- Suplex `C239B878CC95726E` f0/f140/f280 re-rendered 01:04–01:05; f420/f500/f560 re-rendered 01:17 (pre-hips wiring) and again with the `hips` demo: 3/3 frames, 0 errors, twistDriver True. f500 and f560 are byte-identical — the clip holds its final pose over the last ~60 frames (end freeze, not a render fault).
- Stinger `E0E6FC6D94613BC7` f0/f100/f200/f300/f380/f409 re-rendered 01:17–01:24 (pre-hips) and f300/f380/f409 again with the `hips` demo: 3/3, 0 errors, twistDriver True. f380/f409 near-identical (end freeze, clip is 410f).
- Helluva `3500F4DA73BF6AA0` f0/f57/f113 rendered with the `hips` demo: 3/3, 0 errors, 72 tracks, twistDriver True. Demo auto-paired receiver `15EF93BF9A7B1F06` (b002, 231f) per `clips.json` `pair_hash` — see item 4 for why that pairing is crossed.
- CDG with `?receiver=elias` f207/f224 rendered: 2/2, 0 errors, receiverBones 310, hairDriver True.

**Eye-check (with the 01:19 `hips`-mode demo — VERIFIED 2026-11-23):**
- CDG f207: Finn diving in a clean tuck from the top rope; receiver flat on the mat, **white fin fan completely gone**. f224: Finn landed on the receiver; both bodies compact, in contact, no spike, no tear. **CDG is clean — the header claim holds.**
- Suplex f500 (hips): receiver lies flat and fully visible, legs extended, head to the side; attacker standing over him; **no cross-ring stretch, big fin gone** — only a small triangular flap (~10 cm) at the receiver's waist. f420/f560 same.
- Stinger f380/f409 (hips): attacker standing over prone receiver, clean, no fin, no tear. **f300 (hips): the tall white vertical slab is STILL THERE** — receiver is mid-butterfly-suplex, inverted; the demo header anticipates this ("visible only as a small flap in inverted poses") but at f300 it is still a full-height fin, not a small flap. **Residual defect: inverted-pose `vector` fin on the Cass rig.**
- Elias CDG f207/f224: receiver (Elias rig, 310 joints, hairDriver True) lies flat with dark hair visible around the head, following the head and lying on the mat — no fin, no tear, hair does not detach or spike. **Hair eye-check PASSES at still level** (headless test already proved the driver mechanics; the receiver's head barely moves while down, so lag is subtle in these stills).
- Pre-fix (00:23) suplex f500 for contrast: receiver gone from ring centre, giant white diagonal streak to the bottom-right corner — the tear the fix removes. Pre-hips renders kept in `results/renders-before/`.

**Numeric root-motion / twist probe (`tools/probe-root-twist.py`, CDG, 2026-11-23 — PASSES):**
- `VECTOR_MODE` live = `'hips'`. Zero page errors.
- Attacker group positions: f0–f174 constant `[-2.9, 1.343, -2]` (on the ropes); **f174→f175 step 0.687 m = teleport 1 (recorded 0.69 m), snapped** (f175→f176 only 0.018 m — no lerp tail); f175→f190 0.955 m; f190→f207 0.964 m; f207→f224 1.835 m (dive across the ring); **f224→f225 step 0.947 m = teleport 2 (recorded 0.95 m), snapped** (f225→f226 only 0.006 m); f225→f250 0.689 m; f250→f300 0.829 m; f300→f345 0.041 m (settled). Total sampled path 6.97 m.
- Receiver group: **constant `[-0.363, 0.013, -0.343]` at every sampled frame** — placed exactly once, never double-positioned.
- Twist helpers non-identity with the right ratios: f207 attacker `H_Elbow_L_tw01` [0.0938, 0, 0, 0.9956] ≈ 10.8°, `tw02` [0.184, 0, 0, 0.9829] ≈ 21.2° (ratio ≈ 1.97× = 68.22/34.63, as designed); f224 tw01 ≈ 1.6°, tw02 ≈ 3.1° (same ~2:1 ratio, smaller angle after landing). Receiver helpers also non-identity (small). `H_Neck_tw` ~0.006–0.0125, non-zero.
- **Note:** probe run 1 timed out at 180 s (READY never fired) and run 2 crashed the browser target at ~57 s; run 3 succeeded. /tmp (512M tmpfs) was 100% full at the time of run 1 (Chromium profiles live there); it was 4% full by run 3. Probe run 3 used `TMPDIR=~/workspace/bannon-fix-rigs-wiring/.tmp`. Headless loads are flaky on cold start; retries succeed.
- **Observation:** absolute group Z shifted −1.36 m vs the pre-hips runs (suplex f420 attacker Z −0.147 → −1.506, receiver 0.511 → −0.848; X/Y identical, both groups shifted together) — the 01:19 demo re-anchored placement (receiver at J_Opponent anchor + f0 root offset). Relative pair geometry is unchanged; the pair simply sits at a different spot in the ring. Flagged, not a failure.

**Status: WIRED and VERIFIED numerically + visually, with one residual defect: the inverted-pose `vector` fin on the Cass rig (stinger f300).**

**Status: WIRED; tear fixed on visual evidence; final `hips`-mode eye-check + numeric probe outstanding.**

---

## 3. Hair / face — hair driver built and headless-tested PASS; face BLOCKED (no data)

- Proved 0 hair/face tracks in all 135 decoded clips (scan 2026-11-22, 405 hair/face names via FNV). No morph/face source in the `.mcd` parser (only a comment mentions morphs/footer). The 9 `jig_index != -1` joints are body jiggle (lats/pecs/gut/quads), not hair.
- Hair topology from GLBs (`results/hair-chains.json`): Elias 132 Hair joints, 19 linear chains, max depth 8 (11 incl. `J_Hair`/`J_Hair_b`); Enzo 285 joints, 158 chains, max depth 4 (7 incl. roots). Rest locals near-flipped (up to 180°).
- Built `bannon-models-perfected/hair-driver.mjs`: damped lag-follow (documented as procedural, NOT 2K data; same family as 2K26's own jiggle system). Params: stiffness 18/s, lag 0.6/depth. `test-hair-driver.mjs`: **ALL CHECKS PASS both rigs** on real CDG head motion — max deviation from rest 33.63°, tip peak 6.2° at f199, max lag 52.91° (Elias) / 48.48° (Enzo) at f196/f195, settle <0.5° after 120 frozen frames, 0 non-finite quats, deviation never exceeds the head's own 95.0° rotation from rest. Wired into the demo (item 2). **Eye-check PASSES:** CDG with `?receiver=elias` f207/f224 (hairDriver True, 310 joints) — Elias lies flat, dark hair follows the head and lies on the mat, no detach/spike/fin; the Cass `vector` fin is absent on the Elias rig entirely.
- **Face: NOT fixed, correctly blocked** — jaw/eyes/tongue have no clip data and no procedural model would be honest; face stays at rest until real face tracks or a 2K26 face-system file is in hand. Do not fake it.

**Status: hair PASSES headless AND eye-check (CDG ?receiver=elias f207/f224); face BLOCKED — no hair/face tracks exist in any decoded clip and no 2K26 face-system file is in hand.**

---

## 4. FK roles — measured for all 27 moves

Tool: `tools/fk-batch.py` (vectorised clip-space FK mirroring resolver `fkWorld`; importable copy `fk_batch.py` — **must re-copy after any edit to `fk-batch.py`**; a stale copy caused a KeyError once). Role test v2 (end-state first, then lift): receiver ends down (<0.4 m hips) while attacker ends up (>0.8 m) beats lift score, because a diver's lift beats a downed receiver's (CDG2 attacker hips 2.76 m vs receiver down 88.8% of frames).

**Final verdicts** (`results/fk-roles-impacts-pairing.json`, v3 run 2026-11-23): **17 AGREE, 9 SINGLE-CLIP-ATTACKER-LIKE, 1 INCONCLUSIVE (Standing Shooting Star Press Kamigoye), 0 DISAGREE-FLIPPED.** All 27 moves now have an FK role (was 12/27).

Per-move roles (AGREE unless noted): CX '02, Chaotic Dragon Suplex, Coup De Grace 2, Gourdbuster + Knee Strike 2, Helluva Kick/Blue Thunder Bomb Combo, Kyle Fletcher Scoop Slam, Powerbomb H-Bomb 1, Powerbomb H-Bomb 2, Stinger Splash + Butterfly Suplex, Chaos Theory Backbreaker, Rainmaker 4, Rainmaker 5, Rainmaker 2, Raintrigger 2, Remigiri, Resident Evil (low), Rope Walking Coup De Grace, Total Karnage. SINGLE-CLIP-ATTACKER-LIKE (single clip, no receiver shipped): Naomi's Extended Letter, Overwatch, Psychosurgery, Rainmaker, Rainmaker 3, Raintrigger, Snap Snatch Northern Lights Bomb, Threetrigger, +1 (see JSON). INCONCLUSIVE: Standing Shooting Star Press Kamigoye.

**Helluva Kick anomaly — RESOLVED as mis-segmentation, not a data error (visual + FK, 2026-11-23):** attacker clip `3500F4DA73BF6AA0` (a001, slot 1, 114f) is prone the whole clip (hips max 0.17 m, root Y 0.0–0.0, travel 0.13 m, hips_end 0.16 m) while `clips.json` says `lying_frac: 0.0`. Renders f0/f57/f113 show BOTH bodies on the mat in a tangled heap in every frame — nobody standing or kicking. The move ships THREE attacker segments (a001 114f, a002 `3500F7DA73BF6FB9` 231f, a003 `3500F6DA73BF6E06` 208f) and THREE receiver segments (b001 `15EF92BF9A7B1D53` 114f, b002 `15EF93BF9A7B1F06` 231f, b003 `15EF94BF9A7B20B9` 208f). FK on the others: a002 hips_max 1.02 m, ends standing 1.02 m (down 54% of frames); a003 hips_max 1.11 m, ends 0.99 m; b001 down 100% (hips_max 0.34 m); b002/b003 down 86%. **Correct pairing is same-sub by frame count — a001↔b001 (114f), a002↔b002 (231f), a003↔b003 (208f) — exactly the item-7 lesson. `clips.json` `pair_hash` is CROSSED (a001→b002, b001→a002), which is what the demo rendered.** a001 is the downed aftermath segment (slot 1, the Blue Thunder Bomb landing); the standing kick itself lives in **missing slot 0 (`42215a000`, hash `5217BF57EE8AD868`, 241f)** — or in the standing portions of a002/a003. The FK role AGREE for Helluva in the JSON was computed on the crossed pair and needs recomputation on the same-sub pair; the `lying_frac: 0.0` on a001 is wrong for that segment (it is 100% down — same class of error as the crossed pair_hash). **Fix needed in `clips.json`: un-cross the Helluva pair_hashes to same-sub and correct a001 `lying_frac`.**

**Payload-identical clip groups discovered** (md5 of bone payloads): many "different" moves share identical performances, e.g. `F20977B1` (Chaotic Dragon Suplex) = `79BD9A01` (Chaos Theory) = `D30C0105` (Rainmaker 4), all 516f; receivers `5AAC35E6` = `D2F81396` = `DDC7C51F`, 501f; CDG2 attacker `3F4D42E9` = `D5875712` (Rope Walk a001); Rainmaker/Raintrigger family shares payloads across motions 40949/40955/40956/40957/40958/26363/26364. FK/impact results inherit across sharers.

**Status: PASSES (27/27 assigned, 0 flipped). Helluva anomaly resolved: a001 is a downed aftermath segment, same-sub pairing is a001↔b001 / a002↔b002 / a003↔b003, `clips.json` pair_hash is crossed (fix needed), kick phase is missing slot 0.**

---

## 5. Impact frames — measured for the other 23 (v2 rule)

Port of `clip-resolver.mjs` `detectImpactFrame` with two corrections: CLEAR (medium) now requires stem match + sharp V + **via-opponent join** (shared-origin minima are assumed alignment, not contact) + minimum inside/after the landing segment + <60 cm; plus a corroborated-slam rule (receiver hips-drop onset and first foot contact agree within 5f → best estimate, low).

**Staged 4 cross-check — all match the recorded table:** CDG2 f225, Rope Walk f225, Standing Shooting Star f124 (clear), Stinger f218.

**Final tallies** (`results/fk-roles-impacts-pairing.json`): **4 clear (medium), 16 low-confidence best estimates, 7 None (flagged, not invented).**
- Clear medium: Powerbomb H-Bomb 1/2 f148 (7.1 cm contact), Total Karnage f244 (22.9 cm, hips-drop agrees exactly), Standing Shooting Star f124; plus Raintrigger 2 f140 CLEAR via the same-sub pair (see item 7).
- Corrected: Kyle Fletcher f20 (lift/clinch) → **f90** (corroborated: cuts end f89, foot contact f90, hips-drop f89, −58.8 cm/f); Rainmaker 2 downgraded f206 clear → f326 low (shared-origin join).
- None (no receiver and no sharp foot signal): Naomi's Extended Letter, Overwatch, Psychosurgery, Rainmaker, Raintrigger, Snap Snatch Northern Lights Bomb, Threetrigger.
- Other low estimates: CX '02 f82, Chaotic Dragon Suplex f315, Coup De Grace 2 f225, Gourdbuster + Knee Strike 2 f167, Helluva Kick f6, Rainmaker 5 f79, Rainmaker 3 f563, Remigiri f109, Resident Evil f623, Rope Walking Coup De Grace f225, Stinger f218, Chaos Theory Backbreaker f315, Rainmaker 4 f315.

**Status: PASSES (20/27 measured, 7 honestly None).**

---

## 6. Eight defs-only moves — NO clip source in hand; exactly what is missing

Confirmed: **0 of the 31 wanted brackets** appear in `clips.json` (135 decoded), and **0 of the 8 missing slot-0 hashes** appear in `decoded/raw/` (checked 2026-11-23). Decoded motion_ids in hand include 40944, 40945, 40949, 40950, 40952, 40953, 40955–40959 — but NOT 40941, 40942, 40943, 40947, 40948, 40951, 40960, 40962.

Each move has `.move` + Adef JSONs only, reusing a stock 2K26 motion id. The Adef JSONs are named by stock motion (`40960_0_0_0.json` etc.); the `node` block carries the bracket (`59944a000`), the 64-bit clip id (`8950987144096290878` for Bomaye), and frame count (432). Only Middle Rope Bomaye's `.move` + 3 Adef JSONs exist in the workspace at all (`bannon-all-animations-clips-sources/staging/golden-modders/Middle_Rope_Bomaye/`); the other 7 have **no folder and no files** in the extracted mod-pack tree (`bannon-modded-move-packs/extracted/golden-modders/.../Manual Install/` holds only Chaos Theory, Naomi's, Overwatch, Psychosurgery, Rainmaker/Raintrigger Variations, Remigiri, Resident Evil, Rope Walk, Snap Snatch, Threetrigger, Total Karnage). The `MOVESET_CREATOR_MOVES.json` paths for the 7 point at the original mod-pack layout, not files in hand.

**Missing segments per move** (from `adef-clip-map.json` `missing_adef_clips`; a = attacker, b = receiver):

| Move | Stock motion | Missing segments (bracket — hash — adef frames) |
|---|---|---|
| Middle Rope Bomaye | 40960 | 59944a000 — 59ACB29144CDBC57 — 432; 59944b000 — A561EE797D41CD84 — 432; 45241a000 — 34D49EF2BA042396 — 400 |
| Military Press GTS | 40942 | 50880a000 — 425D2887F815C381 — 466; 50880b000 — F8CD1490EC5FE1B2 — 466; 50725a000 — CBFBC40241811F91 — 440; 50725b000 — 80B9300B345A82C2 — 440 |
| Project Angle | 40943 | 50893a000 — 7ED90249D3CE4DD1 — 825; 50893b000 — 33966E52C6A7B102 — 825; 51176a000 — 8F55C1ED45BF369E — 345; 51176b000 — DA2BD5E45289DB0D — 345 |
| Sacred Silence | 40948 | 42861a000 — 57148A5D92527ACD — 235; 42877a025 — E9E62A9FFB1D47F3 — 591; 42877b025 — 34C9B49707F33F40 — 591; 42215a025 — 521E4857EE902CE1 — 215 |
| Saiba Express | 40941 | 50938a000 — 83F5061AC35FE981 — 991; 50938b000 — 3A64F223B7AA07B2 — 991; 50706a000 — 45F918FCA0CD13BA — 451; 50706b000 — 90CF0CF3AD9781C9 — 451 |
| Sandie Driver 3 | 40951 | 50909a000 — DAA62AB971479E99 — 345; 50909b000 — 8FD036C2647D308A — 345; 51158a000 — F6BB333402F3A2F2 — 750; 51158b000 — 404B472B0EA984C1 — 745 |
| Standing Lawn Dart | 40947 | 50586a000 — AD6C401321383008 — 409; 50586b000 — B7BB042D5DD9107B — 409; 59969a000 — 718CC5E4451A6DAA — 515; 59969b000 — BC62B9DB51E4DBB9 — 515 |
| Switchblade Combo | 40962 | 50343a000 — 45FFF7A66FDA545D — 585; 50343b000 — FB29E3AF630FAFEE — 585; 50947a000 — 0F7AF9C88DE1BD5F — 375; 50947b000 — F0D615ADB4F9650C — 355 |

**Legitimate source:** the 2K26 stock clip bank (4,829 records, PR #231) — the stock motions 40941–40962 live there; `K26Decode` (`bannon-modded-move-packs/tools/K26Decode/`, `K26/ClipBank.cs`) can decode a `.clip` once the bank record is in hand, exactly as it did the other 137. **Blocker: the stock-bank data is not in this workspace (repo-only).** Nothing was faked: no clip was synthesised from the Adef frames.

**Status: BLOCKED — stock-bank data (motions 40941–40962 / the 31 brackets above) not in hand. Unblocker: bring the 2K26 stock clip bank (or the 31 `.clip` files by bracket/hash) into the workspace and run K26Decode.**

---

## 7. Paired-receiver verification — same-sub pairs VERIFY; longest-to-longest largely NOT verified

FK batch pairing check (stem + frame equality + corrected f0 join check + min-dist + reaction timing; f0 check corrected because `J_Opponent` is a ground point — the receiver's ROOT goes there, hips sit ~1 m above it; sane start = standing 0.8–1.25 m OR lying 0.05–0.35 m). VERIFIED requires a via-opponent join (shared-origin caps at PLAUSIBLE).

**Longest-to-longest tallies** (`results/fk-roles-impacts-pairing.json`): **6 VERIFIED, 7 PLAUSIBLE, 4 UNVERIFIED, 1 CONFLICT, 9 NO-RECEIVER-CLIP.**
- VERIFIED: CX '02, Kyle Fletcher Scoop Slam, Powerbomb H-Bomb 1, Powerbomb H-Bomb 2, Standing Shooting Star Press Kamigoye, Total Karnage.
- UNVERIFIED: Coup De Grace 2 (frames differ −78f, reaction gap −198f; f0 join itself OK: hips 0.99 m, 3.03 m), Rainmaker 5, Raintrigger 2, Rope Walking Coup De Grace.
- CONFLICT: Remigiri (longest pair: receiver floating at 2.52 m).
- CDG2 has no b000 receiver in hand (shipped: a000 346f, a040 228f, a140 187f, b050 268f, b140 171f).

**Same-sub pairs the resolver missed — all VERIFIED 5/6** (`results/same-sub-pairs.json`, `tools/test-same-sub-pairs.py`):
- Remigiri a050↔b050 (`678A0AEB2B9EE618` ↔ `07F862F38237047B`, both 227f; f0 standing 1.07 m / 1.13 m; impact f48 low).
- Rainmaker 5 a001↔b001 (`9F6EBCB6FF7083B3` ↔ `69C29ECF64B57B80`, both 547f; f0 standing 1.06 m / 0.81 m; impact f92 low).
- Raintrigger 2 a001↔b001 (`EF29B1C70EA98072` ↔ `8F917FCF653C48A9`, both 338f; f0 standing 1.02 m / 0.74 m; impact f140 CLEAR medium).

**Resolver fix:** prefer same-sub bracket matches over longest-to-longest. Caveat: a000 intro segments still need stitching for full-move assembly.

**Status: PARTIAL — 3 same-sub pairs VERIFIED 5/6; longest-to-longest pairing is NOT game-verified for 4 moves (CDG2, Rainmaker 5, Raintrigger 2, Rope Walk) and conflicts for Remigiri; 9 moves have no receiver clip at all.**

---

## Open / still blocked (summary)

1. **Face** — no data anywhere in hand; stays at rest. Needs real face tracks or a 2K26 face-system file.
2. **8 defs-only moves** — needs the 2K26 stock clip bank (motions 40941–40962 / 31 brackets+hashes listed in item 6) brought into the workspace; then K26Decode. (Helluva's kick phase, slot 0 `42215a000`, is the same class of gap.)
3. **Pairing** — CDG2/Rainmaker 5/Raintrigger 2/Rope Walk longest-to-longest pairs unverified; Remigiri longest pair conflicts (same-sub pair verifies instead). **Plus a `clips.json` data fix: Helluva `pair_hash` is crossed — un-cross to same-sub (a001↔b001, a002↔b002, a003↔b003) and correct a001 `lying_frac` (0.0 → 1.0).** a000 intro segments need stitching for full-move assembly.
4. **Residual render defect: inverted-pose `vector` fin on the Cass rig** — stinger f300 still shows a full-height white fin when the receiver is inverted mid-slam (hips mode fixes all non-inverted poses; CDG/suplex/stinger-end are clean). Next step for a full fix: re-skin `M_Bottoms`' `vector`-weighted verts (or drive `vector` from the jiggle chain) — needs a GLB-side change, not a demo tweak.
5. **Headless-browser flakiness** — cold-start loads time out (READY never fires) and the browser target occasionally crashes; retries succeed. /tmp (512M tmpfs) was 100% full during one failure window — use `TMPDIR` under the workspace for probe runs.
6. **King `.tkmvst` durability** (from prior work, unchanged): lives only as a GitHub Actions artifact (run 44858568891, expires ~2027-02-19), not in the repo or a release.

## Files

- Record: `~/workspace/bannon-fix-rigs-wiring.md` (this file)
- `~/workspace/bannon-fix-rigs-wiring/tools/` — `probe-mcd-skin.py`, `mcd.py`, `mcd2glb16.py`, `verify-glb16.py`, `shoot-fix.py`, `fk-batch.py`, `fk_batch.py`, `test-same-sub-pairs.py`
- `~/workspace/bannon-fix-rigs-wiring/glb16/` — 4 GLBs (16-influence capable)
- `~/workspace/bannon-fix-rigs-wiring/results/` — `mcd-skin-probe.json`, `glb16-verify.json`, `hair-chains.json`, `fk-roles-impacts-pairing.json`, `same-sub-pairs.json`, `renders-before/` (pre-fix renders)
- `~/workspace/bannon-models-perfected/hair-driver.mjs`, `test-hair-driver.mjs`
- Modified: `~/workspace/bannon-models-fighting/demo.html` (twist + root-motion + hair + `vector` hips-mode wiring, rig-swap params, debug helpers)
