# WMXIX animations (YANM) — format + how a clip maps onto the 70-bone skeleton

**Bannon locations:** `assets/moves/wmxix-samples/` (7 decoded sample
clips), `assets/moves/wmxix-clip-index.json` (full 170-clip index),
`assets/moves/wmxix-yanm-track-joint-map.json` (29-track × 3-clip map),
`assets/moves/wmxix-atr-events.json` (per-clip `.atr` event records).
Landed 2026-11-19 by the wrestling full-pull wiring lane.

**Reference only — do NOT copy these JSONs into `assets/moves/clips/`.**
Bannon's clip format is `{dur, keys: [{t, pose, bones}]}` on the Mixamo
rig; YANM clips are hinge tracks on the ycg rig — a different animal.
Consuming them needs a retarget build (YANM → ycg FK → Bannon Mixamo rig
→ Bannon clip JSON), following the proven YANM→Tekken3 v2 pipeline as a
template. That build is not this lane. Their natural home is Bannon's
future entrance system (QUEUED — see `docs/CREATION_SUITE.md`), not the
moveset editor.

---


## Files

| File | What it is |
|---|---|
| `samples/` | 7 decoded clip JSONs (see below). The full set is 170 clips / 33.5 MB in `western-heart/teardown/wmxix/animations/` — NOT copied wholesale; this dir stages samples + the index. |
| `CLIP-INDEX.json` | Full 170-clip index (copy of WH `moveset-library/animations/WMXIX-CLIP-INDEX.json`): canon ID (`ML-<CLIP>`), bank, size, SHA, decode status. |
| `yanm-track-joint-map.json` | 29-track table × 3 clips: hashes, kinds, key counts, tick totals, seconds, anatomy (copy of `teardown/wwe-wrestlemania-xix/docs/yanm-track-joint-map.json`). |
| `atr_all_events.json` | Per-clip `.atr` companion event records (167 clips). |
| `../skeleton/ycg-groups.json` | The ycg joint-group map — the other half of the mapping (which hinge group each track drives). |

## The samples (why these 7)

| Clip | EMotName | What it is | Length | Keys |
|---|---|---|---|---|
| `a001_0a.json` | TRIPLE H | Triple H's single entrance (A-series) | 57.4 s | 4,170 |
| `a002_0a.json` | ROCK | The Rock's single entrance | 33.9 s | 4,441 |
| `c000_0a.json` | ROCK | The Rock's trio/stable entrance (C-series) | 173.2 s | 10,330 |
| `c400_0a.json` | TRIPLE H | Triple H win motion | 83.7 s | 12,677 |
| `d000_0a.json` | NEUTRAL | Neutral/idle base motion (D-series) | 0.25 s | 551 |
| `d100_0a.json` | WALK_01 | Walk cycle | 12.3 s | 572 |
| `c138_0a.json` | (blank) | **The stub** — 72-byte file, wrong magic, no track directory. The one clip (of 170) that does not decode. Staged so the wiring lane knows it exists and skips it. | — | 0 |

## What these clips ARE (and are not)

**They are entrance / taunt / win motions — NOT gameplay grapples.**
The A/B/C/D `ringmotion/*.yag` set is the entrance system (provenance:
`ringmotion/cnv.bat` — Nyujo = entrance). Banks: A = single-wrestler
entrances + generic taunts (35 clips), B = tag-team entrances (24),
C000–C017 = trio/stable entrances, C100–C147 = 48 unmapped clips (no
EMotName entries — identity open), C200–C228 + C400–C403 = win/taunt
motions, D = base motions (NEUTRAL, WALK, RUN) + wrestler-named D-motions
(most with no `ringmotion` file). 115 of 170 are name-mapped via EMotName
(see `../moves/emotname-clip-map.json`).

WH's `WMXIX-MOVES.json` originally labeled all 169 as grapples; that was
wrong and has been corrected with provenance notes. Do not repeat it.

**Gameplay move animations are NOT in this set.** They live inside
`//motion/move.mpc` (870 motion IDs → 1,905 YANM clips, indexed in
`../moves/WMXIX-MPC-INDEX.json`) on the ISO — not extracted, not
name-mapped.

## Clip JSON format (decoded YANM)

Each JSON (produced by `teardown/wmxix/extract_yanm.py` from the `.yag`):

```json
{
  "file": "ringmotion/a001_0a.yag",
  "size": 31088,
  "header": { "payload_size": ..., "sec_per_tick": 0.0398, "params": [f32 x3] },
  "n_tracks": 29,
  "est_seconds": 57.411,
  "tracks": [
    { "hash": "347D3654", "dir_off": 80, "anatomy": "...", "confidence": "LOW|MED|HIGH",
      "kind": "single", "nkeys": 1,
      "keys": [[dt, ch1_s16, ch2_s16, asin_deg1, asin_deg2], ...],
      "ticks": 70, "static": false },
    { "hash": "...", "kind": "dual", "ca": 26, "cb": 581,
      "a_head_hex": "c13fc13f00000000",
      "a_keys": [[dt, flags, value_s16, value_deg], ...],
      "keys": [[dt, ch1, ch2, deg1, deg2], ...] }
  ],
  "atr": { ... raw 16-byte .atr records ... }
}
```

- **Header (56 bytes, big-endian):** `YANM` magic; payload size; `sec_per_tick`
  (f32 @0x3C — clip seconds = tick_total × this; 0.0 in some files, e.g.
  `a.yag`, so not always valid); f32 ×3 anim params @0x40–0x48 (root-motion /
  blend candidates, semantics open).
- **Track directory:** 29 × 32-byte records: joint hash, A-stream offset
  (0 = single track), B/key-stream offset, f32 ×3 (nonzero ⟺ dual),
  key count / packed (ca, cb). Track hash sets DIFFER per clip.
- **Single track — 5-byte keys** `(s16 ch1, u8 dt, s16 ch2)`: dt is the
  middle byte and is a DELTA (0–255). Channel = 32767·sin(hinge angle) →
  angle = asin(s16/32767); saturates ±90°.
- **Dual track — A: 4-byte keys** `(s16 value, u8 flags, u8 dt)`, **B:
  5-byte keys**: A = bilateral COMMON-MODE hinge angle (same asin
  encoding), B = per-side trims; `rec_i(t) = A(t) + B_i(t)` on the
  group's hinge axis. Duals exist ONLY for symmetric-motion 2-record
  groups. (A-stream first 8 bytes: header-vs-2-keys interpretation open;
  stored raw as `a_head_hex`.)
- **Per-track durations vary up to 2× within a clip** (large-dt hold-key
  authoring variance); retarget handling: hold-last + clip.

## How a clip maps onto the 70-bone skeleton

The mapping is two-stage — YANM tracks do NOT drive the 70 bones directly:

```
YANM clip (29 tracks)
  → 21 tracks ↔ 21 .ycg joint-groups 1:1 (hash match; see ycg-groups.json)
  → each group = 1-DOF hinge(s) on the 70-bone skeleton
  → 8 remaining tracks = hand/foot detail poses + ECD (see below)
```

1. **Track → ycg group.** 21 of the 29 track hashes match `.ycg` group
   hashes. The `.ycg` rig is 42 records = 8 singles + 5 L/R pairs + 8
   3-chains; every record is a 1-DOF hinge with a uniform axis per group
   (local X for 13 groups: limbs/torso/pelvis; local Z for 6: head/neck +
   accessory chains; local Y for 2).
2. **Channel → hinge.** Each 5-byte channel drives one hinge: pairs
   ch1→L / ch2→R; 3-chains ch1→rec1 (hip/shoulder), ch2→rec2 (knee/elbow);
   **rec3 = −(rec1+rec2)** (measured ≤0.03° end-effector stability —
   holds foot/hand world orientation).
3. **Leg tracks use half-angle encoding:** (c1,c2) lies on a circle of
   radius 32767; hinge = 2·unwrap(atan2(c2,c1)), ±180°. The c1 sign-flip
   "spikes" are the quaternion-style half-angle wrap, not glitches. Leg
   hips swing −13°..+36° (sane walk). Arm tracks use small-regime asin
   (shoulder = asin(c1/32767), elbow = asin(c2/32767)).
4. **Detail tracks (8 hashes in no `.ycg`):**
   - Fingers `A4955E6E`/`BA955E6E` (L/R): ch1 = proximal curl, ch2 =
     distal curl (independent).
   - Thumbs `579B89D0`/`579B8E50` (L/R): default (0°, 80°) = rest
     abduction; (80°, 0°) = wrapped grip; (0°, 0°) = flat.
   - Toes `007FD58C`/`1E7FD58C` (L/R): static per clip, 30 poses.
   - `0C5BF279`: NOT a track — Type-B static detail/attachment record
     (per-wrestler, bound via the ymg ID block).
   - `ECD28978`: 8th detail track, identity OPEN — leading hypothesis is
     a per-move camera-framing preset (yaw/pitch); 87 static poses,
     variant-specific, engine-consumed. Face-driver hypothesis
     downgraded (FACE.yag is fully static). Do not drive bones from it.
5. **No root motion.** YANM has no root track — entrances stay in place.
   Root translation must come from elsewhere (or the clip plays in place).
6. **L/R:** ycg y+ = R (Yukes authoring convention; high-confidence but
   absolute proof needs an in-game pose). Map side-bits consistently —
   result is correct up to a global mirror.

## Retarget path (proven — Tekken 3, adapt for Bannon)

YANM → Tekken 3 v2 is proven and render-verified
(`teardown/wwe-wrestlemania-xix/docs/YANM-TEKKEN3-RETARGET.md`,
tools `yanm_to_tekken3_v2.py` + `fk_ycg.py`):

1. Decode YANM → hinge angles (asin / half-angle for legs).
2. Resample each mapped group to a 30 fps uniform grid.
3. FK the ycg chains in ycg space → ankle/wrist trajectories → map to
   the target skeleton's IK targets (legs: hip = the YANM DOF, knee
   solved by 2-bone IK; arms: pure IK, no double-drive).
4. FK Euler joints (pelvis/chest/head) driven on the sagittal-pitch
   channel; overlay on the target's stance (`target(t) = stance0 +
   (yanm(t) − mean(yanm))`) so the target keeps its stance and gains the
   wrestling motion.

For Bannon, the same pipeline applies with Bannon's rig as the target
instead of Tekken 3's: YANM → ycg FK → Bannon IK/FK. That retarget is
**not built** — the v2 tools are the template, not a Bannon integration.
Bannon's entrance system is also QUEUED (entrance hub tile present but
marked "soon" per `docs/CREATION_SUITE.md`) — these clips have no live
consumer in Bannon yet.

## Full format spec

`teardown/wwe-wrestlemania-xix/YANM-FORMAT.md` (56-byte header, track
directory, key formats, track→joint mapping, open items). Companion docs:
`YANM-ITEM5/6/7/8/9/10-CYCLE.md` (detail-track cycles),
`docs/YANM-TEKKEN3-RETARGET.md` (retarget v1/v2).
