# 16-Influence Skinning (JOINTS_0..3)

**Lane (j2), 2026-11-22.** The canonical 2K converter (`tools/mcd2glb/mcd2glb.py`)
and gate (`tools/mcd2glb/verify_gate.py`) now handle skins with up to 16
influences per vertex, losslessly. This doc records the fix, why it was
needed, what the verification showed, and what is still open.

## The problem

2K26 `.mcd` skins carry up to 16 influences per vertex (`N` in the skin
block, parser cap already 16 in `mcd.py::_parse_skin`). The converter's
`_skin_arrays` emitted only JOINTS_0/WEIGHTS_0 (top 4), redistributing the
dropped influences' weight to kept ancestors (PR #264's parent
redistribution). That redistribution is an approximation: it preserves the
weight SUM but moves weight between bones, and on verts whose dropped
influences had no kept ancestor it renormalized, silently changing the
deformation. The 8-influence lesson (Brodie Lee pants: 135/7,395 triangles
flipping under pose) was exactly this class — repairs processing only
JOINTS_0 leave hidden moving-bone weight.

## The fix (converter)

`mcd2glb.py::_skin_arrays` now emits **all** influences across JOINTS_0..3
(4 per set), strongest first, so JOINTS_0 always holds the top 4. Only the
sets actually needed are emitted (a mesh with max N=8 gets JOINTS_0+1; a
mesh with max N=3 gets JOINTS_0 only). Kept from the old path:

- `vector` (joint 0, static bone at the origin) weight is stripped and
  redistributed proportionally to the vertex's other influences; vector-only
  verts fall back to foot joints (unchanged behavior, now applied before
  the split so it covers all sets).
- Duplicate joint indices on a vertex are merged (summed, strongest first).
- Zero-weight influences are dropped.
- Parent redistribution survives ONLY as the >16 fallback (unreachable:
  the parser caps N at 16).
- Degenerate all-zero verts are pinned to their first source influence.

The same generalization was applied to the repair scripts, which had the
same hardcoded 2-set shape:

- `tools/mcd2glb/strip_vector_weights_8inf.py` — now discovers all
  JOINTS_* sets present instead of hardcoding sets 0+1 (filename kept:
  other lanes reference it; the name is historical).
- `tools/yobj2glb/repair_yobj_skin.py` pass 3 — combine/split-back now
  covers all sets present.

## The fix (gate)

`verify_gate.py` gained **A11 `check_influence_complete`** (also added to
`verify_gate_jboy.py`; `verify_gate_a5a6.py` is a legacy A1/A5/A6 subset
and got the generic A1 only):

- (a) Per-vertex weights summed across EVERY WEIGHTS_* set must total
  1.0 ± 0.01 on ≥ 99% of verts (a weight-sum check the gate did not have).
- (b) With source files available, the GLB must carry
  ceil(max source N / 4) influence sets — a truncated file fails even if
  its weights sum to 1.0.

A1 in `verify_gate_jboy.py` / `verify_gate_a5a6.py` was made generic over
all sets (canonical `verify_gate.py` A1 and A10 already were). A10's
docstring was stale (said JOINTS_0+1); it already scanned all sets.

**A7 does not catch joint-0 weight** (the vector-strip lesson stands):
A7 only requires the body mesh to be skinned. A10 is the check that
catches `vector` weight, and it is generic over all sets.

## The engine is safe with 16 influences

three.js r128 (the web engine, `GLTFLoader.js` lines 1439–1440) reads
ONLY JOINTS_0/WEIGHTS_0 and calls `normalizeSkinWeights()` at load. The
engine has zero references to JOINTS_1. So a 16-influence GLB loads in
the engine exactly as a 4-influence one (top 4, renormalized) — the extra
sets are inert there, and serve Blender / UE5 / universal-rig retargets,
which read all sets. The only cost: the engine loses #264's in-engine
redistribution benefit (sub-visual per #264's own measurement).

## BIN-padding root cause (texture step)

`texture_glbs.py` declared `buffers[0].byteLength` from the *unpadded*
`new_bin` while `write_glb` pads the BIN chunk to 4 bytes — a 1–3 byte
mismatch on every textured file (cactus −1, torrie −2). Fixed: the tail
is padded BEFORE the declaration, so the declared length equals the BIN
chunk exactly. `mcd2glb.py`'s own writer was already exact.

## Verification (this lane)

Re-converted through the fixed converter + fixed texture step:

| file | source max N | sets | gate | notes |
|---|---|---|---|---|
| `cactus_jack_default` | 8 | JOINTS_0+1 | **PASS** (all 12 checks) | A11: weight sums 100.0%, 2 sets |
| `torrie_wilson_default` | 8 | JOINTS_0+1 | **PASS** (all 12 checks) | A11: weight sums 100.0%, 2 sets |

Negative controls (new gate on the OLD repo GLBs):

- Old cactus: FAILS **only A11** (1 set vs needed 2 — truncated).
- Old torrie: FAILS **A1 + A8 + A9 + A10 + A11** — it is a pre-#264
  conversion: 11/20 meshes unskinned (the old `pal > 512` guard dropped
  every skin with palette > 512 — belt, bra, shorts, shoes, kneepads…),
  skeleton INVERTED (J_Head y=0.398 m, pre-#264 XYZ Euler), 1,216 verts
  on `vector` in M_Hair. The re-conversion fixes all five classes.

Vert counts old vs new are identical (cactus 57,162; torrie 106,959).
Posed renders (real 2K26 idle pose, Entrance 8407 frame 1355) eye-checked
— see the PR description.

### Premise corrections (verified this session)

1. The "four done" GLBs (Cody/Punk/AJ/Flair, PR #264) are **4-influence**,
   not 16 — #264 fixed Euler order, the `pal > 512` guard, and top-4
   truncation via parent redistribution. They need re-converting under
   the fixed converter too.
2. The cactus/torrie "BIN overrun — fails in any loader" claim does **not**
   reproduce on current copies: both files pass the v2.1 validity checker
   and import cleanly in Blender 4.0.2. The only anomaly was the 1–2 byte
   BIN-padding mismatch (fixed at source, above). The re-conversion was
   still warranted: torrie's old file carried five defect classes.
3. The wired bank (430 files, INVENTORY.json) contains **zero**
   16-influence files: 366 × 4-influence, 39 × 8-influence (all YOBJ-path),
   25 unskinned. No 16-influence source has been converted yet — the
   first true 16-influence conversion is still owed (a source with
   max N in 9..16).

## Audit follow-up list (for the follow-up wave)

True BIN overruns (declared `buffers[0].byteLength` stale/short;
accessors extend past the declared buffer but stay within the BIN
chunk). All five LOAD in Blender 4.0.2 and three.js (both ignore the
declared length for GLB) but FAIL the v2.1 validity checker. Fix is a
`byteLength` declaration update (or re-run through a writer that
declares it correctly):

- `assets/characters/cyborg_stick_up/cyborg_stick_up_attire01.glb`
  (declared 846,024 vs BIN 1,201,908)
- `assets/characters/cyborg_stick_up/cyborg_stick_up_attire02.glb`
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb`
  (declared 4,121,116 vs BIN 4,694,236; 14 bufferViews overrun)
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb`
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb`

Padding anomaly, no accessor overrun:

- `assets/models/2k26/john_ford/john_ford_default.glb` (524 KB gap
  between declared buffer and BIN chunk)

39 eight-influence files (all YOBJ-path; re-convert under the fixed
converter when their sources are next touched): Brodie Lee ×4, Edge ×22,
Ospreay ×4, Skip Sheffield ×2, Gangrel ×2, plus 2K26
`agent_canuck_gedo`, `billy_gunn`, `machine_tiger_kawada`.

Full audit data (430 files): `docs/2k-skinning/16-influence-audit.json`
in this PR (per-file sizes, influence counts, overrun flags).
