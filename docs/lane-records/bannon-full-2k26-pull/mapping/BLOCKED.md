# Lane (h) ANIMAP — BLOCKED.md

Live list; coordinator aggregates. Updated as the lane runs.

## Open blockers

1. **Extraction-gated: 350/393 MotionArea files + 40/41 animbank files unextracted.**
   The mapping table covers what is parsed/decoded (11,372 distinct clips);
   the remaining ~62k–73k estimated clips cannot be mapped until the banks are
   pulled. Needs the VM unarc/Wine pipeline + disk headroom (VM ~12G free;
   bf01 re-extract needs a ~7GB gate). Pull job, not a decode problem.
   NOT gated on Tier 4 / DODI — all 393 MotionArea files live in bf01/bf03.
2. **Reversals identity: 2,211/2,432 reversals.clips records unidentified.**
   File parsed; no header motion IDs; names unknown (SDB outer-encrypted).
   Needs SDB outer decrypt or content-based motion matching. Decode work.
3. **TBD/unnamed motions: 1,375 CAM motions mapped by motion ID but nameless.**
   Same SDB root cause as (2). They are in the motion table; they have no
   library entry and no display name anywhere in hand.
4. **Sentinel moves: 927 library moves (65535/68214/100000) have no MotionArea
   file.** Resolvable only once the animbank files / reversals are attributed.
5. **15th CAK (Patch 1.10, ~4 GiB) uncatalogued** — may add clips; census
   covers v1.06's 14 CAKs as catalogued.

## Resolved / not blocked

- 8,321 / 1,952 reconciliation: 8,321 is the library MOVE count and 1,952 is
  the VPW2/KoC2 preview-equivalence count — neither is a clip count. The real
  clip universe (11,372 parsed/decoded; ~74k–84k estimated full bank) is
  counted in animit-coverage.json + the coverage report. (Confirms lane (c)'s
  BLOCKED.md item 2 — neither figure reproduced in the catalog/linkage
  because they were never clip figures.)
- FNV-1a-64 path-hash key verified on clip files: 799/799 .clips catalog entries.
- CaeAdvanced name join: 1,040/1,040 records, 707/707 distinct hashes resolve
  to .adefs names.
- Character names for signature chars: assembly table covers 533/673 moveset
  charIds; 140 unnamed (CAW/test slots) — recorded as null names, not blocking.
- Disk: outputs ~15MB total; no big writes; headroom was ~8G at 06:05.
