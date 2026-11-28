# Lane (h) ANIMAP — Summary (DONE 2026-11-22 ~09:46 EST)

**PR #340 MERGED** (merge commit `dafa8b1c`, head was `c1ad11da` at push; branch
commit `a7625c80`). 7 files, all blob-SHAs verified on origin post-merge.

## Delivered (repo, muse/web-upgrade)
- `assets/moves/2k26/animit-move-map.json` — 8,321 library moves → motion, clip
  file, clip hashes, slots, signature chars. Confirmed 7,394 (88.9%);
  unmapped 927 (sentinel/out-of-range).
- `assets/moves/2k26/animit-motion-map.json` — 8,459 motions (8,167 CAM + 292
  non-move), incl. 1,375 TBD/unnamed motions with no library entry.
- `assets/moves/2k26/animit-clip-map.json` — 11,372 distinct clips, lane (c)'s
  conversion input: 5,263 convertible now, 9 partial, 6,100 blocked.
- `assets/moves/2k26/animit-move-slots.json` — 156,905 moveset assignments.
- `assets/moves/2k26/animit-coverage.json` + `docs/moves/ANIMIT_MAPPING_COVERAGE.md`
- `tools/moves/build_animit_map.py` — reproducible builder.

## Key findings
- **8,321 is a MOVE count, not a clip count; 1,952 is a VPW2/KoC2 preview
  count, not AnimIT-mapped clips.** Real clip universe: 11,372 parsed/decoded
  in hand; full bank estimated ~74k–84k distinct clips (MA ~43k, two methods
  agree within 3.4%).
- FNV-1a-64 path hash verified 799/799 on .clips files; CAE names 707/707;
  MotionArea census 393/393 in bf01/bf03; reversals 221/2,432 identified.
- Clips are NOT Tier 4/DODI-gated (all MA files in bf01/bf03). The gate is
  VM extraction of 350 MA + 40 animbank files (disk-gated).
- Handoff for lane (c): `mapping/HANDOFF.md`. Blockers: `mapping/BLOCKED.md`.
