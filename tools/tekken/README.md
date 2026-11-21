# tools/tekken — the Tekken (King) retarget

Workstream 3 (PHYSICS MOVES), 2026-11-19. Converts Tekken motion (T3/T7/T5
Devil Within) from western-heart into Bannon clip JSONs, the same way as the
AKI converter: clips set per-frame POSITION targets, Rapier motors chase
them. Pantera + Yukihyō's King movesets.

## Files

- `whanim_to_bannon.py` — the converter. Direction retarget: source full
  per-bone local quaternions + root track → FK on the source rig → bone
  DIRECTIONS → re-FK on Bannon REST with Bannon bone lengths. Handles three
  input formats (wh-anim-pack/1, wh-anim/1, wh-t7-moves/1 + wh-dw-moves/1).
  Coordinate swap glTF (x,y,z) → Bannon (z,y,x). See the module docstring
  for the segment map, the slerp-upsampling decision (30→60fps via
  delta-quaternion axis-angle, NOT the classic sin-weighted formula), and
  the per-format notes.
- `skeletons/` — the three source rigs: `t3_leoman.json` (22-joint leoman),
  `t7_king.json` (21-joint T7 King), `t5_dw.json` (21-joint Devil Within).
- `t3_rows_union.txt` — the 230 T3 rows Pantera + Yukihyō's movesets use
  (union of both movesets' t3_row references).
- `tekken_manifest.json` — the 383-clip batch: every clip's bank/row/frames/
  dur + the 5 documented spike-check exceptions.

## Inputs (western-heart, public repo)

Fetch with `git cat-file` from western-heart main (the files are not in the
sparse clones — see `tools/moves/build_moveset_sources.py` for the fetch list):

- `game/assets/anim/t3/king_on_pantera_leoman/rows.pack.json` (T3 leoman pack)
- `game/assets/anim/t3/king_on_pantera_leoman/hit_frames.json`
- `game/assets/anim/t7/king/moves.pack.json` (T7 King pack)
- `game/assets/anim/dw/moves.pantera.pack.json` (DW Pantera pack)
- `game/assets/anim/made/pantera/*.json` (3 MADE adaptations)
- `game/assets/movesets/pantera.json`, `game/assets/movesets/yukihyo.json`
- `game/data/t7-frame-data/t7-king-lp-rp-lk-rk.json` (T7 frame data)

```bash
# example fetch (from a western-heart clone):
git cat-file blob main:game/assets/anim/t7/king/moves.pack.json > t7_king_moves.pack.json
```

## Re-running

```bash
# verify the converter (gates T1–T5)
python3 tools/tekken/whanim_to_bannon.py --pack <t3-pack> --skel tools/tekken/skeletons/t3_leoman.json \
  --t7pack <t7-pack> --t7skel tools/tekken/skeletons/t7_king.json --verify

# convert a batch (see --help for the pack flags)
python3 tools/tekken/whanim_to_bannon.py --pack <t3-pack> --skel tools/tekken/skeletons/t3_leoman.json \
  --outdir assets/moves/clips
```

## Gates T1–T5 (all PASS 2026-11-19)

- T1 neutral row 0 (bouncing idle — bars revised to the measured bounce
  envelope: pelvis 0.70–0.97, feet 0–0.20, head 1.45–1.75).
- T2 temporal (spike check + teleport bar 1.25 m, not AKI's 1.0 — T7's
  stylized kicks reach 1.11 m/frame at 60fps IN THE SOURCE).
- T3 row 230 = King f+2 diving attack (pelvis ends ≤0.30, head ends ≤0.50).
- T4 samplePose round-trip (worst err 0.00005 m).
- T5 handedness VERIFIED with labeled ground truth (Tekken 1 = left punch,
  2 = right punch): LP clip moves haL +0.505 m forward vs haR +0.055; RP
  clip moves haR +0.507 vs haL +0.147. The coordinate swap and L/R mapping
  are CORRECT — the one thing the AKI bank couldn't verify.

## The batch (383 clips, ~17.2 MB, 25,239 frames)

- 230 T3 (`T3_KING_R<row>`) — the union of Pantera + Yukihyō's T3 rows.
- 96 T7 (`T7_KING_<clip>`) — King T7 moves (166 moves → 96 clips).
- 54 DW (`T5DW_PANTERA_<clip>`) — Tekken 5 Devil Within, Pantera pack.
- 3 MADE (`MADE_PANTERA_<move>`) — ADAPTATIONS, not decoded motion (see below).

378/383 clean on the spike check; the 5 exceptions are documented in
`tekken_manifest.json` (MADE Battle Itself splice seams — a defect in the
western-heart MADE file; T3 R257/R264 genuine whips; 2 marginal DW/T7 snaps).

## MADE — read this before wiring

The three Pantera MADE clips are ADAPTATIONS of decoded T3 King clips, NOT
decoded motion. Every MADE entry carries `made: true` + the adaptation note
(clip metadata, registry, catalog). Western-heart's own game has a wiring
precondition (its `game/js/t3anims.js` hardcodes `clip.userData.source =
'REAL T3 decoded motion'`) — that precondition applies to western-heart's
game, not Bannon: Bannon's engine does not stamp a source label on clips at
runtime, and the MADE label is carried in the clip metadata instead. Never
describe a MADE clip as decoded motion.

## Not converted (deliberately)

- The Armor King T3 pack — neither moveset references it.
- T8 — western-heart holds T8 clip-MAPS only, no T8 clip data packs.
- Yukihyō has no DW pack and no MADE files — his canon moves (Storm
  Shadow's Lesson, Whiteout) are recorded in the registry without clips.
