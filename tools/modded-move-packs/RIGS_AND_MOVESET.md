# Rigs + Moveset-Creator Wiring — Modded Move Packs (WWE 2K26)

Date: 2026-11-22. Bannon project. Sources measured this run unless noted.

## 1. Rig ranking — measured from the GLB files in hand

Parsed with node: read the GLB JSON chunk of each file in
`~/workspace/bannon-list3-work/glb/`. No joint count is invented; "skin
joints" = `skins[0].joints.length`. All four files are glTF 2.0, 1 skin,
0 embedded animations, 1 material, 0 embedded textures/images.

| Rank | Rig | File bytes | Nodes | Skin joints | J_ nodes | H_ (twist/helper) | Hair joints | Distinct JOINTS_0 indices weighted | Meshes / prims | Tris | Verts | Influence sets |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **1 — best** | **Finn Balor 2019** | 3,551,084 | 195 | **177** | 100 | 74 | 0 | 125 | 17 / 17 | 71,927 | 50,134 | JOINTS_0 only (VEC4) |
| **2 — next-best** | **Big Cass** | 4,040,840 | 190 | **175** | 100 | 74 | 0 | 121 | 14 / 14 | 90,344 | 57,745 | JOINTS_0 only (VEC4) |
| 3 | Elias | 3,706,116 | 330 | **310** | 102 | 74 | 132 | 250 | 19 / 19 | 72,333 | 48,590 | JOINTS_0 only (VEC4) |
| 4 | Enzo Amore | 3,580,532 | 483 | **462** | 102 | 74 | 285 | 409 | 20 / 20 | 72,224 | 46,280 | JOINTS_0 only (VEC4) |

### Why this order

- **Finn Balor 2019 is best.** 177 skin joints — this **confirms** the prior
  note that Finn is a 177-joint rig (it is not a repeat of the note; the file
  itself says 177). Cleanest rig in hand: same core skeleton as the others
  (100 `J_` nodes + 74 `H_` twist/helper nodes + `vector` + 2 `YCL` nodes),
  no hair rig, lowest triangle count (71,927), fewest nodes (195).
- **Big Cass is next-best.** 175 skin joints — the same core skeleton
  (100 `J_` + 74 `H_` + `vector`), no hair rig, closest to Finn. Its only
  downside is the heaviest mesh: 90,344 tris / 57,745 verts (largest body).
  Rig-wise it is the cleanest after Finn, which is why it is the demo
  receiver.
- **Elias is third.** Same core skeleton (102 `J_` + 74 `H_`) plus a
  132-joint hair rig (`Hair_*` nodes, plus 1 `FA_Comb01`). The hair joints
  are really weighted (250 distinct joint indices used), so a clip retarget
  has to drive ~2× the joints of Finn for the same body. Usable, but the
  hair rig is dead weight for a demo.
- **Enzo Amore is last.** Same core skeleton plus a 285-joint hair rig —
  462 skin joints, 409 distinct weighted indices. Heaviest rig to retarget
  by a wide margin; nothing in the file justifies it as a demo attacker or
  receiver.

### What the files say about the 16-influence note

Prior note: Cody / Punk / AJ / Flair were the only 4 re-converted to
16-influence skinning (PR #264). **Verified as consistent with the files in
hand:** all four rigs here carry **only `JOINTS_0` / `WEIGHTS_0`** on every
primitive — `JOINTS_0` is `VEC4` (5121 unsigned byte for Finn/Big Cass,
5123 unsigned short for Elias/Enzo), i.e. max **4 influences per vertex**.
None of these four is a 16-influence rig (that would need `JOINTS_0`–
`JOINTS_3`). None of the four is Cody, Punk, AJ, or Flair, so there is no
contradiction — but the 16-influence claim itself could **not** be verified
from the files in hand (no Cody/Punk/AJ/Flair GLB was in
`bannon-list3-work/glb/`).

### Other measured facts

- All four GLBs contain a `J_Opponent` node — the paired-opponent root.
  That is a node name, not a second skeleton and not clip data.
- All four have 0 embedded animations: no motion lives in these files.
- Finn's `JOINTS_0` accessor is unsigned byte, Elias/Enzo's unsigned
  short — a format difference, not a quality ranking factor.

## 2. Moveset-creator wiring

### Files

- `MOVESET_CREATOR_MOVES.json` — registry for the creator (35 moves).
  Built by `build_moveset_creator_moves.py` from
  `~/workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json`
  (clip files / bytes / sha256 copied programmatically, not hand-typed).
  Re-run the script after the decode lane lands clips
  (`--decoded=<move-id>=<clip-json-path>`).
- `BANNON_MOVESET_CREATOR.html` — working creator brick. `node --check`
  clean; logic exercised headlessly (see §2.3). Loads
  `MOVESET_CREATOR_MOVES.json` when served over http, otherwise uses the
  embedded snapshot of the same data (stamped at build time).
- `demo.html` — demo viewer (§3).

### Counts — reconciled against the registry

| | Moves | Clip files |
|---|---|---|
| Dexter | 10 | 60 |
| Golden Modders | 25 | 77 |
| **Total** | **35** | **137** |

Status at build time (2026-11-22): **decoded 0 · staged-undecoded 4 ·
in-hand-undecoded 23 · defs-only 8.**

- **Staged-undecoded (4)** — the first batch in
  `bannon-all-animations-clips-sources/staging/` (24 `.clip` files):
  Coup De Grace 2 (#54889, 5 clips), Rope Walking Coup De Grace (#40944,
  6 clips), Standing Shooting Star Press Kamigoye (#55256, 9 clips),
  Stinger Splash + Butterfly Suplex (#55257, 4 clips). Staging also holds
  Middle Rope Bomaye's `.move` + 3 adefs (defs-only, no clips) — not
  counted in the 24. A sibling lane is decoding the 24 right now; this
  wiring does not depend on decoded clips existing.
- **Defs-only (8) — CORRECTION.** The brief said 7 Golden defs-only moves.
  The registry verifies **8**: Middle Rope Bomaye (40960), Military Press
  GTS (40942), Project Angle (40943), Sacred Silence (40948), Saiba Express
  (40941), Sandie Driver 3 (40951), Standing Lawn Dart (40947), Switchblade
  Combo (40962). 25 Golden = 17 with clips (77 files) + 8 defs-only (0
  files). Defs-only moves have NO `.clip` files and are **not** counted as
  clips in hand; they ship `.move` + adefs only and reuse stock 2K26 clips
  by ID. All 8 are listed as `defs-only` in the JSON and in the creator UI.
- **In-hand-undecoded (23)** — clip files in the packs, not staged, not
  decoded.

### Category / launch spot / target state — inferred, not decoded

Every move in the JSON carries `category` (finisher / signature /
regular), `launch_spot`, and `target_state`, but **all three are inferred
from the move NAME ONLY** (`category_source` /
`launch_spot_source` / `target_state_source` =
`inferred-from-move-name-only`, with a per-move confidence). The `.move`
bytes and the hashed-key adef JSONs do not encode category, launch spot,
or target state, and no decoded clip exists to check against. The rule is
documented in the JSON (`category_rule`): finisher = flagship named
finisher; signature = named variant/combo of a finisher; regular =
everything else. Result: 11 finisher / 14 signature / 10 regular.
**Owner must confirm these before they become canon** — in particular the
low-confidence ones (CX '02, Overwatch, Remigiri, Resident Evil, Sacred
Silence, Saiba Express, Threetrigger, Naomi's Extended Letter, Project
Angle) and Sandie Driver 3 (marked regular, flagged "owner to confirm
finisher vs regular"). Launch-spot ids reuse the
`BANNON_DIVING_FINISHERS` registry where they apply (`top_rope`,
`middle_rope`, `corner`); `standing` = no launch spot, move starts on the
mat.

### Creator rules (same refusal rule as `BANNON_DIVING_FINISHERS.html`)

- Slots: 1 finisher, 2 signature, 4 regular. A move only goes in a slot
  whose category matches.
- **The finisher slot starts EMPTY (null) and is never defaulted to a
  generic move.** There is no generic move in the data at all.
- `assignMove(slot, move)` **refuses** (returns `{ok:false, reason}` and
  leaves the slot untouched) when: the move's category does not match the
  slot; or the move's status is not `decoded`. The UI shows
  "needs decode" — it never silently assigns a generic.
- `resolveFinisher(attacker, spotId)` mirrors the diving-finishers brick:
  resolves only the move in the finisher slot, refuses with
  `fallback:'none'` when the slot is empty, the clip is undecoded, or the
  launch spot does not match.
- `applyDecoded(moveId, clipJsonPath)` is the decode-lane intake: flips
  one move to `decoded` without editing logic. (Or rebuild the JSON with
  the build script's `--decoded=` flag.)

### 2.3 Headless verification (node, DOM stubbed)

All of these were run and passed against the shipped HTML's script:

- Finisher slot at load: `null` (empty, never generic).
- Assign undecoded Coup De Grace 2 → finisher: refused —
  "needs decode — clip 54889 has no decoded clip JSON yet (status:
  staged-undecoded). NOT assigned; slot left as it was." Slot still null.
- Assign finisher-category move to a regular slot: refused (category
  mismatch).
- `resolveFinisher` with empty slot: refused, `fallback:'none'`.
- Assign defs-only Middle Rope Bomaye → signature: refused (defs-only).
- `applyDecoded` unknown id: refused.
- After `applyDecoded('coup-de-grace-2', 'decoded/54889.json')`: assign
  succeeds; `resolveFinisher` from `top_rope` succeeds;
  `resolveFinisher` from `ladder` refuses (wrong launch spot, not a
  generic); export shows the move; clear returns the finisher slot to
  null.

## 3. Demo viewer — `demo.html`

- Attacker: Finn Balor 2019 (best rig). Receiver: Big Cass (next-best).
  Loads `../bannon-list3-work/glb/finn_balor_2019.glb` and `big_cass.glb`
  with `THREE.GLTFLoader` (r128, host-supplied THREE — same pattern as
  `BANNON_RING_2K.html`). `node --check` clean.
- Clip playback: joint-name-mapped, rotation-only. Expected clip JSON
  format is documented in the page:
  `{clip_id, move, fps, frames:[{attacker:{JointName:[x,y,z,w]}, receiver:{...}}]}`.
  Frames naming a joint the rig does not have are skipped and counted,
  never silently retargeted onto a different joint. Receiver without
  paired data holds bind pose and is labelled as such.
- **No decoded clip existed when this was built** (0 of 35 decoded; the
  staging folder holds only raw `.clip` + adef JSONs + `.move` files).
  So the viewer **says so plainly in its banner and shows both rigs in
  bind pose only. That bind pose is NOT a Coup De Grace, NOT a Shooting
  Star, NOT any staged move.** The four staged moves are listed with Play
  disabled and "needs decode".
- **The chop (4662) is NOT faked.** The only 2K26 clip live in a match
  today is the chop (4662, PR #353), and stance is frame 0 of that chop —
  but its frame data is not a JSON file anywhere in this workspace (the
  only mentions found are in `pr-pack/*.md`, which state the live state,
  not frame data). This page therefore cannot play the chop, and does not
  pretend the bind pose is the chop. When the decode lane drops a clip
  JSON into `decoded/<clipId>.json` next to `demo.html` (or the user picks
  one with the file input), that move's Play button enables and the clip
  plays for real.
- The wh-mocap-viewer (`mhvnsnt/wh-mocap-viewer`) is a GitHub repo, not a
  file in this workspace — its playback code could not be found or copied
  here. This viewer follows the same approach it is described as using
  (two figures, clip applied to both by joint name), reconstructed from
  that description, not copied.

## 4. Open items / what is NOT done

1. **0 of 35 moves decoded.** Nothing can be assigned in the creator or
   played in the demo until the decode lane lands a clip JSON. That is the
   sibling lane's work; this wiring is ready for it (`applyDecoded` /
   `--decoded=` / `decoded/<clipId>.json`).
2. **Category / launch spot / target state need owner confirmation**
   (§2, low-confidence moves listed there).
3. **16-influence verification is open** — no Cody/Punk/AJ/Flair GLB was
   in `bannon-list3-work/glb/` to check PR #264 against.
4. **Demo has not been rendered in a browser** (no live-browser run in
   this lane). The Three.js scene code is `node --check` clean and the
   GLB paths are relative to the page's location, but a visual pass is
   still owed once it is served.
5. **Defs-only count correction (7 → 8)** needs to reach whoever wrote
   the brief — the 8th is in the list in §2.
