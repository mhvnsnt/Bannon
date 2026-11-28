# Hunt-72 batch ZH: Zenith (Misawa) + Hammer (Kobashi) — first KoC2 wiring

Lands the two 481-matched, Mars-confirmed book characters as full-color rigged
King of Colosseum II GLBs. First KoC2 models wired into the game
(`assets/models/koc2/` is new here; 0 KoC2 entries existed before).

## The two

| Character | Canon name | GLB | SHA-256 |
|---|---|---|---|
| ZENITH (Mitsuharu Misawa, KoC2 id 51) | Emerald Ace (#13) | `assets/models/koc2/zenith/zenith_misawa_koc2.glb` (413,900 B) | `5e7f8dc4c8f38ad5e2aba1149fdd617a7ed7556df6eab2c50db3ee7ebe34d711` |
| HAMMER (Kenta Kobashi, KoC2 id 52) | The Hammer (#12) | `assets/models/koc2/hammer/hammer_kobashi_koc2.glb` (416,800 B) | `943efbb4e8f6a030125ae3bcf83b33accb474aa6b41da78b8557c028afd95b24` |

Both: 55 joints (53 used), 19 mats / 19 images, 1.922 m, weight sums exactly
1.0, 0 zero-weight verts. ZENITH 4,823 verts / 3,380 tris; HAMMER 4,849 verts /
3,384 tris. Gate A7 skin-complete PASS (re-run on the rebuilt files); renders
eye-checked PASS (emerald-green tights / white boots / black elbow pad / red
wrist tape; black trunks with blue flames / black kneepads and boots).
Source-truth check clean: the 13.2% head rule matches the game and the
on-disk `glb_fullcolor/` sources hash identically to these staged GLBs.

## Wiring (wave-3h pattern)

- `assets/models/koc2/hunt72-zh-index.json` + `roster-meta-hunt72-zh.json`
- `tools/models/merge_hunt72_zh_models.py` (adapted from merge_wave3c;
  `--check` + full run both proven, adds both as new entries)
- `tools/models/gen_model_wiring.py`: NEW_CANON tail now
  `... 'SHANE_MCMAHON', 'DAMIAN_PRIEST', 'ZENITH', 'HAMMER'`
- `src/data/model_sources.json`: 86 → 88 characters, **+2 only** (verified:
  0 removed lines, 92 added, all existing entries byte-identical)
- `BANNON_v150.html` + `BANNON_v150.src.html`: CHAR_MODEL_DEFAULTS +2 rows,
  MODEL_LIBRARY +2 rows, BANNON_MODEL_SOURCES brick 86 → 88 chars,
  CHAR_TARGET_HEIGHT +2 keys (1.922 each); alts unchanged (single attire =
  default). No other lines changed in either file.

Faction is null for both (book faction unknown — deliberately not invented).
Numerology/astrology null (book characters).

## Notes for the coordinator

- **No deletions.** 5 files added, 4 modified, 0 removed.
- Gitleaks run on the payload: 0 new findings (65 pre-existing
  `generic-api-key` false positives in game data in the HTML files, on lines
  this PR does not touch).
- Deliberately NOT touched (pre-existing staleness, out of scope): the
  RICOCHET library rows still say WILL OSPREAY (JSON renamed the character),
  and the brick comment still says "23 new characters" (JSON has 36). A
  full generator re-run would fix both but would also reorder ~80 generated
  rows (the head JSON is insertion-ordered; the head HTML sections were
  generated from a sorted JSON) — this PR splices the generator's exact
  output rows in place instead, so the diff is only the ZH additions.
- **Batch A coordination:** Batch A (8 more characters, incl. 2 KoC2 GLBs)
  has not landed yet; when it wires, it appends its NEW_CANON keys after
  ZENITH/HAMMER and adds its dirs under the `assets/models/koc2/` created
  here.
- Based on web-upgrade head `d9c00a1b`. Pushed via the Git Data API only
  (no local clone); every blob verified on origin after push.
