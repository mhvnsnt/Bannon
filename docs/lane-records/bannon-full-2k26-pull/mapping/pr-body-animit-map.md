Lane (h) ANIMAP — full-bank AnimIT clip mapping (Mars's order ~08:59).

Every 2K26 move resolved to its motion ID, clip file, moveset slots, and signature character; every parsed/decoded clip resolved to its move. Lane (c)'s conversion input.

## What lands

- `assets/moves/2k26/animit-move-map.json` — 8,321 library moves: confirmed 7,394 (88.9%), unmapped 927 (sentinel/out-of-range, no MotionArea file)
- `assets/moves/2k26/animit-motion-map.json` — 8,459 motions (8,167 CAM + 292 non-move), incl. the 1,375 TBD/unnamed motions with clips but no library entry
- `assets/moves/2k26/animit-clip-map.json` — 11,372 distinct clips: 5,263 convertible now (decoded skeleton), 9 partial, 6,100 blocked (5,890 bank-not-extracted, 131 facial, 79 camera)
- `assets/moves/2k26/animit-move-slots.json` — all 156,905 moveset assignments
- `assets/moves/2k26/animit-coverage.json` + `docs/moves/ANIMIT_MAPPING_COVERAGE.md` — honest coverage + bank reconciliation
- `tools/moves/build_animit_map.py` — reproducible builder

## Bank reconciliation (important)

8,321 is the library MOVE count, not a clip count; 1,952 is the VPW2/KoC2 preview-equivalence count, not AnimIT-mapped clips. Real clip universe: 11,372 parsed/decoded in hand; full bank estimated ~74k–84k distinct clips (MotionArea ~43k, two methods agree within 3.4%).

## Joins verified

FNV-1a-64 path hash 799/799; CaeAdvanced names 707/707 hashes; MotionArea census 393/393 in bf01/bf03; reversals 221/2,432 identified via hash-twins (2,211 genuinely unidentified — no header motion ID, SDB outer-encrypted).

## Blocked

350/393 MotionArea + 40/41 animbank files unextracted (VM pull, disk-gated — NOT Tier 4/DODI-gated); reversals identity; 1,375 TBD/unnamed motions; 927 sentinel moves; 15th CAK uncatalogued. Details in the coverage report §4 and the lane's BLOCKED.md.
