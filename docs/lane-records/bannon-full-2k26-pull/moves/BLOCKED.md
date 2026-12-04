# Lane (c) MOVESETS + ANIMATIONS — BLOCKED.md

Live list; coordinator aggregates. Updated as the lane runs.

## Status at a glance (2026-11-22 ~14:55 UTC)

- **Movesets: DONE + MERGED.** PR #329 merged 13:29 UTC (merge 31aded41):
  all 673 movesets × 358 slots + MoveSetPatch decoded (38 slot changes).
- **Full decode: DONE.** 5,277 entries / 5,263 skeleton clips staged (3.4 GB).
- **Clips PR: PREPPED, HELD.** 12-commit manifest ready (5,171 files);
  push gated on the combat lane's in-browser playtest (see blocker 2).
- **Proof: DONE.** FK 0 lost/degraded; 20 renders on the fixed rig, all
  4 clips eye-checked PASS.
- **Lane (h) mapping: PR #340 OPEN.** Convertible sets match exactly.

## Open blockers

1. **Full AnimIT bank beyond the 11 in-hand banks is extraction-gated.**
   Only 11 MotionArea `.clips` banks are in hand locally (5,277 entries).
   350/393 MotionArea files + 40/41 animbank files are unextracted; the
   pull needs the VM unarc/Wine pipeline + disk headroom. NOTE (lane (h),
   2026-11-22 ~14:40): Tier 4 / DODI does NOT gate clips — all 393 MA
   files live in bf01/bf03. Reversals identity (2,211 clips) + TBD
   motions (1,375) need SDB-outer decrypt or content matching — decode
   work, not a pull. This lane converts everything in hand.
2. **Clips landing GATED on the working-game combat lane's in-browser
   playtest (Mars's sequencing order, ~08:50).** Combat lane state as of
   ~14:55 UTC: 150 baked clips verified 150/150 offline (Node FK, worst
   key error 0.06 cm) + 25/25 Python cross-check; engine brick staged;
   Playwright playtest harness (`playtest_k26.cjs`) written 14:09;
   data+engine PR bodies staged in `combat/land/` (14:43) but NO PR
   open yet and NO playtest evidence recorded. The pipeline is NOT
   yet proven playing in-browser. This lane's clips push stays on hold
   until it is. If lane (h)'s table isn't merged when the pipeline is
   proven, this lane starts with the 1,952 equivalence-mapped set and
   extends as the table lands — no stalling.
3. **Lane (h) mapping table: PR #340 OPEN (unmerged as of ~14:55 UTC).**
   The bake step (AnimIT JSON → studio clips) consumes its table
   (clip → move name, moveset slot, signature character) once merged.
   The JSON landing itself does not depend on the table. The handoff
   (`mapping/HANDOFF.md`) confirms this lane's convertible set matches
   theirs exactly (5,263 skeleton + 9 partial, symmetric diff 0).

## Resolved / not blocked

- MoveSetPatch.jsfb IS in hand locally (536 bytes, md5 f568d7fe...,
  identical copies in moveset-library-2k/work/vm-data/ and
  moveset-creator-v2/sources/decode/) — decoded + folded in (PR #329).
- Full 673-moveset library landed (PR #329, merged 13:29 UTC).
- K26Decode binary works locally (dotnet 8.0.134 user-local at
  ~/.dotnet-extract/); all 11 banks pass --clipbankcheck with exact
  bit consumption. Full decode DONE 13:34 UTC: 5,277 entries, 5,263
  skeleton, 5 non-skeleton, 9 partial, 0 dup, 0 failed.
- Retargeter merged (PR #307); Toxin 166↔175 mapping resolved.
- Retargeter proof done on the fixed rig: 4 clips, 0 joints lost,
  0 degraded, rigidity 0%; 20 renders eye-checked PASS. The 77.5° FK
  direction error on the OLD (inverted) AJ Styles rig was the inverted
  skeleton, not the retargeter — the bone-twist lane's fixed rigs
  (PR #330, merged) are upright and the render proof uses them.
- "8,321 / 1,952" figures RESOLVED by lane (h) (~14:40): 8,321 is the
  library MOVE count, 1,952 the VPW2/KoC2 preview-equivalence count —
  neither was ever a clip count. Real clip universe: 11,372 parsed/
  decoded in hand; ~74k–84k estimated full bank. Lane (h)'s
  convertible=yes set matches this lane's skeleton set exactly.
- No true standing idle in the converted set (checked 2026-11-22
  ~14:55): 0 idle-like clips among the 5,263; the only "idle" motions
  in the names map are top-rope/cell-specific (23101, 45200, 60560),
  not in hand. The idle lane's Entrance 8407 stand-in stands until
  more banks are extracted.
- Disk: decode staging is 3.4 GB; workspace headroom was ~8.8G at
  06:05 — staging cleared after landing.
