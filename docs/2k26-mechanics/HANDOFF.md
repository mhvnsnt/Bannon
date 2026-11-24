# HANDOFF — Lane D: mechanics-data spec (arcade fight/move program)

**Lane:** D (mechanics spec), session `54aab261`. **Date:** 2026-11-23 ~19:39–20:15 EST.
**Order:** Mars 2026-11-23 ~19:35 — arcade side works the fight/move program
from the already-decoded 2K26 files; Bannon owns in-engine combat/physics.

## Deliverable

**`2k26-mechanics-data-spec.md`** (this workdir, 841 lines / ~8,300 words) —
a SPEC DOC, not engine code. Lands as-is under the repo home Bannon
confirmed 2026-11-23 ~19:43:

**Proposed landing path: `docs/2k26-mechanics/2k26-mechanics-data-spec.md`**

No other file in this workdir is for landing (`gh_read.py`, `jsfb_walk.py`,
`api-reads/`, `LOG.md` are lane working files; keep or discard at the
coordinator's discretion).

## What it covers (all file-grounded, FILE / INFERENCE / BANNON-ALREADY labeled)

- **§1 Source inventory** — 17 sources with measured counts (14,999 CAM
  records, 8,167 motion IDs, 673×358 movesets / 156,905 assignments, 922
  profiles, 118 combo linkers, 393 MotionAreas, 11,343 clip records,
  97 landed AnimIT clips → 150 baked).
- **§2 What Bannon already had** — cited, not duplicated (controls spec,
  physics study DI-01–27, web-upgrade physics, biomech spec, moveset-fill
  program, clip maps, K26 bake pipeline).
- **§3 Grapple positions** — the full 358-slot situation map (SLOT_RANGES +
  SYSTEM_RANGES), finisher block 38–47 (positional, no finisher vector),
  50 system slots with modal moves, the 153-move Reach subsystem, chain
  slots 189–190, pins 177–178, Bannon's 36 engine positions.
- **§4 Timing windows** — 60 fps everywhere; clip durations by role
  (ATK ~5.0 s, VIC ~6.4 s, REV ~1.85 s median); contact phases for the 5
  verified strikes; release phases for 11 grapples (0.0987–0.4232);
  LIFT/DLV segmentation + opponent-track constants (dock 1.28 m → 0.759 m,
  25% blend).
- **§5 Move sequencing** — combo linkers (names only; sequences
  unrecovered — hashes match no CAM record), f2 36-vector, reversals as a
  data class (575 named, 2,353 clip records, 2,211 unidentified), the
  phase/outcome suffix vocabulary (Sync/Miss/Transition/Escape/Loop),
  ATK/VIC/REV pairing, one complete file-grounded sequence.
- **§6 Weight-shift/damage audit** — headline: **no damage, weight,
  momentum, or stamina values exist in any decoded file**. Height found
  (profile f6, 153–222 cm, INFERENCE); all candidate numeric fields
  (CAM f2/f54/f14/f10/f15/f18, profile fields) measured and marked
  unresolved; kinematic weight-shift (hips tracks, root travel, LIFT
  segments) is what the files actually carry.
- **§7 Gaps (G1–G20)** — what the files don't say + 3 HANDOFF NEEDS.
- **§8 Discrepancies (D1–D8)** — flagged, not resolved.
- **§9 Evidence index** — every source with API branch + blob SHA.
- **Appendices** — 358-slot quick table, all 118 linker names, clip-bank
  numbers at a glance.

## Read method (per the API-first correction)

All repo reads went through the GitHub API on origin via
`gh_read.py` (read-only pattern from
`~/workspace/landing-round2-2026-11-23/gh_check.py`; token from the
MPersona `.env`, never printed). Origin at read time:
`Bannon@main 74d6a41cabd8`, `muse/web-upgrade 022ff2359989`,
`muse/wrestling-arcade 177078e1b8b2`. The local clone (`945cd4235`,
2026-11-21) was used only to diff: the 10 listed mechanics docs are
byte-identical to origin main, but the two clip maps are stale there
(move map 241 vs 256 entries; combat map 119 vs 133 + 11 changed) —
**the spec uses the API versions throughout**. Nothing in the spec rests
on the stale clone alone.

Local decoding used the pre-made `~/workspace/2k26-extraction/jsfb_fields.py`
plus a recursive extension written this lane (`jsfb_walk.py`) — the
extension was a genuine gap (no existing decoder for the nested
CharMoveSet/CharProfile tables arcade-side). No `bannon-*` workdir was
touched (no reads, no writes, no copies).

## What's blocked / open (for the coordinator + Phase 2)

1. **Landing only** — this lane did not push (round-2 coordinator active).
   The spec is ready to land at the path above.
2. **H1 — `bannon-2k26-movesets/out/movesets_raw.json`** (673 real movesets
   as slot→move-ID arrays): the per-slot move-ID attachment lives there;
   this lane did not copy from that workdir. Phase 2 can proceed from the
   repo's derived products (`animit-move-slots.json`, `system_slots.json`,
   `real2k26_movesets.json`); the raw file is needed only to re-derive.
3. **H2 — `moveset-library-2k/SPEC.md` ("the 2K26 file truth") is
   unrecoverable from the repo** — absent locally, branch doesn't exist,
   path 404s on main/web-upgrade/wrestling-arcade. Its slot table survives
   in `fill_movesets.py` SLOT_RANGES (quoted in the spec §3.1); the full
   SPEC + `slot_topmoves.json` + `cam_move_names.json` + `moveset2k.ts`
   are missing. If any lane holds a copy, land it under
   `docs/2k26-mechanics/` with this spec.
4. **H3 — clip handoff location** was still open at write time (parent
   coordinator holds it). Spec home is answered (`docs/2k26-mechanics/`).
5. **Nothing else blocked.** No browser work was needed; no approvals were
   triggered by this lane.

## For the Bannon Phase 2 wiring lane (one paragraph)

Implement from §3.1 (slot map) + §4.3 (contact/release phases) + §4.5
(opponent tracks) + §5.4 (clip naming/pairing) — those four sections are
the directly implementable contract. Do not go hunting for damage or
weight numbers in the 2K26 files (§6: they aren't there); use Bannon's
own models. Reversal windows, stun/daze/pin/submission durations, and
the slot→engine-position bridge are Bannon decisions (§7 G4/G5/G8).
