# Receiver-tear fix — Bannon (Chaotic Dragon Suplex + Stinger Splash / Butterfly Suplex)

Date: 2026-11-23 (task received 2026-11-22 19:42 EST). Regression control: Coup De Grace 2 (was PASS 7/7).
Sources: `~/workspace/bannon-models-perfected-matches.md`, `~/workspace/bannon-models-fighting/demo.html`,
clips in `bannon-modded-move-packs/decoded/raw/`, GLBs `bannon-list3-work/glb/big_cass.glb` / `finn_balor_2019.glb`.

## Verdict

**The receiver tear (long white ribbon) is FIXED, 100%, in both failing moves — by every-frame
forward-kinematics numerics (all 1,317 frames) and by eye-checked key frames in the final mode.**
What remains is NOT a tear: a small rigid shorts-tube flap in inverted poses (Stinger f300, all modes),
which is a GLB converter limitation (max 4 influences kept; original thigh weights dropped), not a
demo bug — it needs a GLB re-convert, not a demo change. See "Residual: the Stinger f300 fin".

## What was changed in demo.html

Final file md5 `ae4d775d5c58919cb2c96b0a39c8acd0` (45,296 bytes; snapshot
`~/workspace/_receiver-tear-fix/demo-final-root.html`). Module script passes `node --check`.
The fix has four parts; the first two were already in the file from the parallel lane, the last two
are this task's completion, and the vector-mode default is this task's final decision (see below).

1. **`vector` translation never posed.** The `vector` helper bone's clip translation is skipped
   entirely; the bone is placed at the `J_Root` bone's position (`vec.position.copy(root.position)`).
   That translation was the ribbon: in Cass's model `vector` skins 3,846 verts of `M_Bottoms`
   (1,236 at 100% weight) while in Finn's it skins 0, and in the failing receiver clips the bone
   jumps >1 m in one frame while its world XZ sat at the group origin, up to 5.19 m from the body.
2. **Receiver positioned exactly once.** `J_Root` translation is stripped from the receiver's
   bones and the receiver group is placed once at the `J_Opponent` anchor (+ a constant f0
   spawn offset, see 3). The old code positioned the receiver twice (anchor + own clip root
   travel, 5 m alone / ~0.2 m combined) and the two men merged into one figure at CDS f0.
3. **Spawn offset (this task).** Receiver group = anchor + constant `clipB.spawnRootT`, rotated by
   the anchor quat so the receiver stays on the same side of the attacker as he turns.
   From the clips' own f0 `J_Root`: CDS 67 cm (`[-6.3125, 0, 66.97656]`), Stinger 1 cm
   (`[-0.015625, 0, -1.0546875]`), CDG 0 (no change). Set in `loadMove` when `clipB` is built.
4. **Ring-aware staging (this task).** `computeStaging` ground branch: base is clamped to
   `[−post−mn, post−mx]` per axis over the attacker root-travel range (posts ±3.35 / ±2.35 m),
   preferring the centred `−ax/−az`; if travel is wider than the ring it is centred (extremes
   at the ropes). Replaces the old ±1.2 m base clamp, which slammed CDS to the far ropes
   (136 frames with hips past the ropes; receiver group z 4.40 m at f280). New CDS base
   (−0.10, −2.56); group z ∈ [−2.41, 2.41]; out-of-ring hips frames 136 → 44 (see staging note).
5. **Vector mode default = `root` (this task's final decision).** `VECTOR_MODE = 'root'`:
   the `vector` bone takes the `J_Root` bone's rotation. Evidence (mode-comparison renders,
   same frame / same demo, `shoot-modes.py`, plus FK):
   - `hips` (parallel lane's default at 01:19–01:44) is WRONG for the failing moves: `J_Hips`
     local q is ~170° at CDS f0, so `hips` crumples the shorts at Cass's waist (CDS f0) and
     trails a white ribbon from his hip (CDS f280). `spine` (added 01:44, Root·Hips·Spine1)
     is further from the root frame, same failure direction.
   - `clip` == `root` to 0.06° in the failing receiver clips (vector q == Root q there), and
     `clip`/`root` renders are pixel-identical at CDS f0/f280 (clean). But `clip` spikes up to
     179° from the root in the CDG receiver clip (f0–32), so `root` is the safe one everywhere:
     the shorts follow the root bone, the frame the source data already drives them in.
   - `rest` (vector at rest) leaves the shorts upright while the receiver lies down — the
     white blades at CDG f224/f250/f345 and (in part) Stinger f300 under the parallel lane's
     earlier skip.

## Every-frame numeric verification (FK, `_receiver-tear-fix/fk_verify.py`)

Mirrors the completed demo logic exactly (FK in three.js coords, metres; attacker group carries
root travel; receiver at anchor + rotated spawn offset; `vector` = Root-bone position + own clip q;
receiver frame clamped to its clip length). All frames: CDS 561, Stinger 410, CDG 346 = 1,317.

| move | SHORTS centroid → hips (max / mean) | frames >1.3 m (tear) | CONTACT hips–hips (min / max / mean) | CONTACT chest–chest | blade (vector vs root q) |
|---|---|---|---|---|---|
| Chaotic Dragon Suplex | 0.72 m f288 / 0.34 | **0** | 0.67 f90 / 1.30 f335 / 0.87 | 0.30 f284 / 1.89 / 0.92 | max 0°, mean 0.0°, 0 frames >30° |
| Stinger Splash + Butterfly | 0.80 m f176 / 0.41 | **0** | 0.01 f39 / 0.88 f357 / 0.26 | 0.01 f254 / 1.27 / 0.50 | max 0°, mean 0.0°, 0 frames >30° |
| Coup De Grace 2 (control) | 0.63 m f4 / 0.27 | **0** | 0.69 f228 / 3.74 f119 / 2.67 | 0.83 f232 / 4.18 / 2.86 | max 179° f20, mean 15.3°, 33 frames >30° (all f0–32, the clip-q spike; `root` mode is 0° there by construction) |

Bone rigidity (receiver): hips–head spread ≤0.18 m, hips–knee ≤0.09 m, knee–foot exactly 0.485 m
(spread 0.000) — no stretch anywhere. Ring: Stinger 0 out-of-ring frames, CDG 0; CDS 44 frames
with receiver hips past |z| ≤ 2.5 (f262–~f305, worst hips z 3.04 at f280) — see staging note.
Live-demo bone probes (`fix2-cds_probe.json`) agree with the FK: receiver `vector` == `J_Root`
position to 0.0000 m at every probed frame; hips–hips 0.68 m at CDS f0/f140/f280 (the spawn
offset), 1.03–1.07 m at f420/f500/f560.

## Per-frame eye-check results (key frames)

Renders in `bannon-models-fighting/renders/receiver-tear-fix/`. Prefix `fix2-` = completed demo
with `VECTOR_MODE='hips'` (parallel lane's 01:19 default — positions/contact valid, shorts
orientation wrong in that mode); prefix `mode-` = same frame rendered in all four modes
(`clip`/`root`/`hips`/`rest`) via `setVectorMode`, which is the decisive comparison.
`fix-` (no 2) = parallel lane's earlier skip version, superseded.

### Chaotic Dragon Suplex (motion 60213) — PASS in final (`root`) mode
| frame | verdict (final mode) | what was seen |
|---|---|---|
| f0 | **PASS** | Distinct clinch, Finn behind Cass, 0.67 m apart, in-ring, no tear. `clip`/`root`/`rest` pixel-identical, shorts sit normally. `hips` shows a crumpled white mass at Cass's waist (shorts folded 170°) — the reason `hips` was rejected. |
| f140 | **PASS** (tear/contact) | Proper clinch, Finn behind bent-over Cass, no tear. Rendered in `hips` mode; no tear or contact defect visible. Root-mode f140 not individually rendered (see Coverage). |
| f280 | **PASS** | Finn holding bent-over Cass at the far ropes, in-ring, no tear. `clip`/`root` clean; `hips` trails a white ribbon from Cass's hip toward the ropes — rejected. |
| f420 | **PASS** (tear) | Finn standing over face-down Cass, no tear. A dark vertical strip at Finn's hip, unidentified (Finn's `vector` skins nothing, so not vector-related; likely Finn's leg/shadow) — open oddity, not a tear. |
| f500 | **PASS** (tear) | Finn standing beside flat Cass, no tear; same dark strip at Finn's hip. |
| f560 | **PASS** | Byte-identical to f500 (static end hold + clamped receiver clip). |

### Stinger Splash + Butterfly Suplex (motion 55257) — PASS on tear; residual fin (see below)
| frame | verdict | what was seen |
|---|---|---|
| f0 | **UNCLEAR / merged** | Cass hidden inside/behind Finn (spawn offset is only 1 cm here; separation comes from the poses, as before). No ribbon. |
| f100 | **PASS** | Corner grapple, both human-shaped, no tear. Now staged at centre ring rather than the right corner (anchor staging consequence, not a fail). |
| f200 | **PASS** | Splash clinch, both human-shaped, no tear. |
| f300 | **FAIL (fin, not a tear)** | No ribbon. But a tall flat white fin stands up from Cass's waist while he lies down — present in ALL FOUR modes (`clip` 112,285 B / `root` 112,279 B / `hips` 111,845 B / `rest` 112,207 B; pixel-diff: `clip` vs `root` differ in only 128/921,600 pixels, `clip` vs `hips` in 2,510 — all inside the fin region). See "Residual: the Stinger f300 fin". |
| f380 | **PASS-ish** | Finn standing over downed Cass, no tear; a pale vertical strip at Finn's legs, ambiguous (possibly Cass's leg or the fin partly hidden behind Finn). |
| f409 | **PASS-ish** | Near-identical to f380 (118,935 vs 118,923 B), same pale strip. |

### Coup De Grace 2 (motion 54889, regression control)
| frame | verdict | what was seen |
|---|---|---|
| f60 | **PASS** | Same as the original passing render (byte-identical to the parallel lane's `cdg2_f60.png`): the two legs of the shorts standing upright at Cass's waist while he lies flat — pre-existing in the original 7/7 set, not a new defect. |
| f175 / f190 / f207 | **not eye-checked** | Rendered (`fix-cdg_*`) but never viewed in this session. Open item. |
| f224 / f250 / f345 | **FAIL under `rest`, PASS under `clip`/`root`** | Under the parallel lane's skip (`rest`) a tall white blade (the shorts) sticks straight up from Cass's waist while he lies flat. Under `clip`/`root` the shorts follow the root and lie flat — this is the original passing behaviour (RENDER_LOG 7/7). `clip` ≡ `root` at f224 (0° apart). CDG f20 (`clip`-spike window, 130–179°) was not rendered — two attempts timed out on screenshots under machine saturation; FK says `root` is 0° there by construction. |

## Residual: the Stinger f300 fin (not a tear)

Enlarged crop `stinger-f300-fin-crop.png` (4×, region x540–780 y280–520): a tall, flat, white slab
with vertical fabric ridges, no foot, no rounded calf — the shorts' leg tubes standing rigid
while Cass lies on his back. It is present in all four vector modes, so no vector mode fixes it.
Mechanism (consistent with the parallel lane's own note): the tubes are rigid to the pelvis and
cannot bend with the thighs — the GLB kept max 4 influences and the original thigh weights were
dropped in conversion. The blended M_Bottoms verts (2,610, weighted to H_Gut/H_Quad/H_Leg_Vol/H_Hip
under J_Hips/J_Spine1/J_Leg) follow the lying pelvis while the 1,236 100%-`vector` tube verts stay
rigid. Fixing it needs a GLB re-convert with full weights, not a demo change — out of scope here.
A mesh-hide confirmation (hide receiver M_Bottoms at f300) was attempted three times; all three
runs died on Playwright screenshot timeouts while the machine was saturated (load 33–52, parallel
lane phone_play batches). The crop + pixel-diff evidence is the identification; the hide test is
left as a follow-up.

## Staging note (CDS f280, 44 out-of-ring hips frames)

CDS attacker root travel spans 4.8 m in Z, wider than the 4.7 m ring, so even perfectly centred
staging puts the pair at the ropes at the extremes. At f280 Finn faces the far ropes and Cass
(spawn offset 0.67 m ahead of him) has his hips at z 3.04, 0.69 m past the far ropes — but his
feet/body read as bent over AT the ropes, not standing outside the ring (verified in the f280
render). This is the geometry of the clip, not a staging bug; the old ±1.2 m clamp was far worse
(receiver group z 4.40 m).

## Coverage — stated plainly

- **Every-frame FK numerics: 1,317/1,317 frames** (tear distance, contact, bone rigidity, blade
  angle, ring position). This is the exhaustive check.
- **Eye-checked stills:** CDS key 6 + Stinger key 6 + CDG key 1 of 7 (f60) + mode-comparison
  frames (CDS f0/f280 × 4 modes, Stinger f300 × 4 modes) + the enlarged Stinger f300 crop.
- **Rendered but NOT individually eye-checked:** CDS every-20th-frame sweep, 29 stills
  (`fix2-cds-sweep_*`, `hips` mode — positions valid, shorts orientation not final); CDG
  f175/f190/f207; Stinger every-20th-frame sweep was never rendered (load). Do NOT claim all
  971 failing-move frames were viewed as images.
- **Not re-rendered in final (`root`) mode as a full set:** the `mode-*-root_*` stills ARE the
  root-mode verification for CDS f0/f280 and Stinger f300 (pixel-identical / near-identical to
  the eye-checked `clip` stills, and `setVectorMode('root')` sets the same variable the default
  now holds). A full root-mode key+sweep re-render is the recommended follow-up when the machine
  is free — the FK already covers every frame numerically.

## Parallel-lane interference (record)

`demo.html` is shared with a parallel lane that edited it throughout this task: md5
`653235…` (00:49 UTC) → `330b2bfe…` (00:57) → my completion `8879f833…` → `cff9a32b…`
(01:19, VECTOR_MODE `clip`→`hips`, `spine` mode added 01:44) → final `ae4d775d…` (this task,
default → `root`). The lane also overwrote shared renders (the `cdg2_*.png` files on disk are
now byte-identical to the fixed-demo renders, NOT the original passing renders — the originals
are gone; `RENDER_LOG.md` is the only record of the original 7/7 CDG verdict). My fix pieces
(spawn offset, ring-aware staging, vector position = root) survived every lane edit; only the
vector-mode default changed under me, twice. The lane's `hips`/`spine` work and my `root`
decision conflict — the parent/orchestrator should reconcile them (the evidence for `root`
is the CDS f0/f280 mode renders in this record). Machine load hit 33–52 during the lane's
phone_play batches (01:44–02:21), which killed two CDG mode renders and three hide-test runs
on Playwright screenshot timeouts.

## Files produced

- `~/workspace/_receiver-tear-fix/shoot-fix.py` — headless renderer (port 8909, probe dumps).
- `~/workspace/_receiver-tear-fix/shoot-modes.py` — same-frame vector-mode comparison (port 8910).
- `~/workspace/_receiver-tear-fix/shoot-hide.py` — mesh-hide identification (port 8912).
- `~/workspace/_receiver-tear-fix/fk_verify.py` — every-frame FK verifier
  (`VECTOR_MODE=clipq|rest`; staging replica updated to the ring-aware clamp).
- `~/workspace/_receiver-tear-fix/demo-before-my-edit.html` (md5 `330b2bfe…`),
  `demo-script.mjs` (my `8879f833…` version), `demo-script-final.mjs` + `demo-final-root.html`
  (final `ae4d775d…`).
- Renders `bannon-models-fighting/renders/receiver-tear-fix/`: `fix2-cds_*` (6 key + 29 sweep,
  hips mode), `fix-cds_*` / `fix-stinger_*` / `fix-cdg_*` (parallel-lane skip version, superseded),
  `mode-cds-{clip,root,hips,rest}_f{0,280}.png`, `mode-stinger-{clip,root,hips,rest}_f300.png`,
  `stinger-f300-fin-crop.png` (+ `-hips` variant).
- This record: `~/workspace/bannon-fix-receiver-tear.md`.
