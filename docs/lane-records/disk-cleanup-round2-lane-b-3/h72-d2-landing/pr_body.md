# Hunt-72 batch D2: wire 5 KoC2 characters

Lands the 5 wired-ready D2 characters (all 481 matches Mars-confirmed
2026-11-21; style+look verified; gates A0/A1/A5/A7 PASS; renders
eye-checked PASS). Full-color KoC2 GLBs, 55 joints, 19/19 textured mats.
First KoC2 models in `assets/models/koc2/` (directory is new).

| Key | Model | 481 match | GLB | sha256 (first 16) |
|---|---|---|---|---|
| RAJA_ASCENDANT | KoC2 Nakamura, blue Krishna re-skin | #297 Nakamura | 433,624 B | `481915fbeba1e0a9` |
| RYUJI_TATSU | KoC2 Tenryu, full color | #6 Tenryu | 412,828 B | `87e99c3d9ed2e9a5` |
| SHAOLIN_SHADOW | KoC2 Nakajima, full color | #295 Nakajima | 415,768 B | `62753c7d8c916958` |
| SLICK_WILLY | KoC2 Inoue, full color | #299 Inoue | 412,252 B | `903c0f150e3f8e04` |
| MASATO_IIDA | KoC2 Hashimoto (alt), full color | #19 Maeda via #18 alt | 412,192 B | `24460e97f8ffc93c` |

## What changed (9 files)

- 5 GLBs under `assets/models/koc2/` (new directory)
- `src/data/model_sources.json`: 86 → 91 characters, append-only
  (parsed diff verified: 0 existing characters changed)
- `tools/models/gen_model_wiring.py`: 5 keys appended to NEW_CANON
  (after `DAMIAN_PRIEST`)
- `BANNON_v150.html` + `BANNON_v150.src.html`: regenerated with
  `gen_model_wiring.py` — 5 CHAR_MODEL_DEFAULTS rows + 5 MODEL_LIBRARY
  rows each, brick at 91 characters, target heights set

## Notes / caveats

- **Raja re-skin:** skin pixels only; boots/tights/hair untouched. The
  red finger tape went dark blue in the re-skin (tape lives in the hand
  textures) — reads as blue tape, fine.
- **Shaolin Shadow:** book look is bald + black/gold; this model has hair
  + white trunks. Noted in the entry bio as a re-skin follow-up; not
  blocking the wire.
- **Iida:** Hashimoto is the 481 ALTERNATE. Maeda (primary) exists only
  as unassembled VPW2 parts; if the VPW2 assembly lands, Maeda becomes
  the MAIN.
- **Source-truth check (done before landing):** the KoC2 source-truth
  proportion lane found the 13.2% head rule MATCHES the game (no change)
  and its shoulder fix is render-pose-only (bind-pose mesh untouched).
  The on-disk `glb_fullcolor/` sources hash identically to the 5 staged
  GLBs, so no re-stage/re-gate/re-render was needed — landed as built.
- **Generator side effects (stale-head corrections, not D2 content):**
  the MODEL_LIBRARY rows are reordered into JSON character order; 4
  RICOCHET library rows are relabeled WILL OSPREAY → RICOCHET (the
  JSON name is Ricochet; the HTML labels were stale); the brick's
  registration-count comment is corrected (23/19/4 → 36/31/5, the old
  hardcoded counts). No rows dropped, no alts changed, nothing outside
  the generated sections touched (verified by masked diff).
- **Not in this PR:** the other 12 D2 characters (Grit/Fuego need the
  VPW2 assembly job or a 2K mod; the thin/MAKE 10 need the browser
  queue). Separate follow-ups.

## Verification

- All 5 GLB sha256 match the hunt-lane manifest; gates A0/A1/A5/A7 PASS
  (hunt lane); 13 renders eye-checked PASS (hunt lane).
- Defaults + library rows for all 5 keys verified in both HTMLs;
  brick parses to 91 characters with correct target heights.
- Gitleaks before push: 0 new findings (64 total, all pre-existing
  `generic-api-key` false positives on engine `brickNN.*` identifiers
  and `K26_*` arena constants already on the base).
- All blobs verified on origin after push (see below).
