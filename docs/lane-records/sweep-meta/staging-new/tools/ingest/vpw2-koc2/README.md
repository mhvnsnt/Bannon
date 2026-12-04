# VPW2 + KoC2 move ingest

`ingest.py` is the script that built Bannon's VPW2 + KoC2 move library
batch: 1,515 distinct moves (560 VPW2 + 955 KoC2) from 8,482 per-wrestler
instances across the 47 wrestlers in both games. Outputs landed as
[Bannon PR #165](https://github.com/mhvnsnt/Bannon/pull/165) (open, vs
`muse/web-upgrade`): `assets/moves/vpw2-koc2/`.

## Inputs (NOT in this repo)

The script reads lane workdirs that live outside git:

- `~/workspace/koc2-vpw2-moveside/side-by-side.json` — the 44-wrestler
  move-by-move comparison + 3 Pancrase guys (VPW2 only). Arcade lane's
  data dir; the arcade-side sweep owns landing it.
- VPW2 clip data: `decoded_movesets.json` + PR #128
  `moveset_sources_vpw2.json`, joined by file ID; clips live in
  western-heart (`teardown/virtual-pro-wrestling-2/animations/clips/`).
- Bannon's existing library / clip map / variant / 2K / XIX names (for
  the zero-collision assert).

## Naming

Collisions by source game — "KoC2 Elbow" / "VPW2 Elbow", numbered
"KoC2 Elbow 2" if still needed (Mars, 2026-11-20 ~08:58). This prefix form
governs this batch only; the earlier parenthetical scheme
("Chokeslam 1 (No Mercy)") was NOT rewritten — unifying them is Mars's call.

## Gaps (see `assets/moves/vpw2-koc2/gaps.md` in PR #165)

KoC2 motion clips need MVS bitstream RE; VPW2 finishers live in unmapped
params fields; Funaki / Suzuki / Takahashi have no KoC2 moveset; 193
real-but-unnamed VPW2 moves; KoC2 variant movesets + the other 108 KoC2
wrestlers are follow-ups.

Source workdir: `~/workspace/bannon-allmoves/` (script lived ONLY there
until this sweep).
