## What this is

The full AnimIT conversion run Mars ordered (~08:50): **5,277 clips decoded from all 11 `.clips` banks in hand, 5,263 landed**. The 97-clip set from PR #231 was the first batch; this is the rest of everything the in-hand files hold — every convertible clip, no sampling. 97 was way too few; this is the full bank from files in hand.

## What's in here

12 commits, 5,171 files, 3.35 GB:

- **11 per-bank commits** — one per `.clips` bank with new clips, each independently reviewable (494 + 324 + 337 + 30 + 208 + 38 + 114 + 44 + 120 + 1,271 + 2,186 clips)
- **1 manifest commit** — `clips-manifest.json` (5,263 entries), `decode-report.json` (5,277 decoded with per-bank + per-motion breakdown), `docs/2K26-CLIPS-ANIMIT.md` (full-bank section + proof), and the decode driver (`tools/2k26-clips-animit/decode_all_banks.py` + `process_bank.js`, resumable per bank)

All clips are rounded JSON (`t:4dp q:6dp`), same format as the 97. The 97 files from PR #231 are untouched — all 97 hashes reproduce exactly in this decode.

## Conversion counts

| | Count |
|---|---|
| Entries decoded (11 banks) | 5,277 |
| Skeleton clips landed | 5,263 |
| Non-skeleton (0 named joints — facial/camera/object) | 5 |
| Partial (exactly 1 named joint — prop/IK-driven) | 9 |
| Duplicates / failures | 0 / 0 |
| Motions covered | 1,436 |

The 14 unlanded clips are listed in `decode-report.json` with reasons. The 5 non-skeleton clips resolve 0 tracks (three are the 1008407 ambient door-slam set, motion 65535; one spear reversal, motion 938; one motion 100). The 9 partials resolve exactly 1 track each — single-joint clips, not body animation.

## Verification

- All 11 banks pass `--clipbankcheck` (`ok:true`, `exactBitConsumption:true`)
- All samples finite; quaternions unit-norm (rounding drift ≤ 8.8e-07, same as PR #231)
- **Retargeter proof:** 4 clips (Powerbomb 50013, Suplex Cutter 50209, Double Palm Strike 4793, German Suplex 15409) run through the merged retargeter onto a real 2K26 GLB and FK-verified — **0 joints lost, 0 degraded** (fingers, wrists, clavicles, spine segments all move), bone rigidity 0% deviation, rendered poses eye-checked on the fixed upright rig. The only joints the canonical map drops are the non-body ones (`vector`, `J_Root`, `J_Dock`, `J_Opponent`, `J_anim_origin`).
- Gitleaks 8.21.2: no leaks in the manifest/report/docs/driver (the clip JSONs are machine-generated numerics — hashes, floats, ints — no secret surface).

## Sequencing

This PR lands the decoded archive. It was held until the working-game combat lane's 97-clip batch proved the pipeline plays in-browser (per Mars's sequencing order); the bake of these clips to studio clips follows with the proven pipeline + lane (h)'s mapping table (clip → move/moveset/character).

## Scope note

This is the full bank **from the files in hand** (11 banks). The catalogued set is 151 `.clips` files / 11,343 records and the full 2K26 set is 393 MotionArea files — the rest is extraction-gated (Tier 4 files, DODI download) and owned by the extraction lanes.
