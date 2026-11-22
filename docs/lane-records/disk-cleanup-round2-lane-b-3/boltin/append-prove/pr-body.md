Appends the PR #174 2K26-everything bricks into the live game file — they landed as files under `tools/bricks-2k26/` in #174 but were not wired into the engine yet. This commit runs `append_bricks.py` so both engine mirrors carry them.

## Bricks appended (byte-identical to #174 @ 45daad5f, verified by blob SHA)

| Brick | Window API | Contents |
|---|---|---|
| ENTRANCE | `BANNON_2K26_ENTRANCE` | 80 motions, 225 titantrons, 1,179 chases (+1,202 chase files) |
| CHAMPIONSHIPS | `BANNON_2K26_CHAMPIONSHIPS` | 99 belts, 12 logo groups, Create-A-Championship |
| MATCHTYPES | `BANNON_2K26_MATCHTYPES` | 33 types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames |
| CREATION_EXT | `BANNON_2K26_CREATION_EXT` | 17 CAS-adjacent systems, 6 editors, suite limits |
| MODES | `BANNON_2K26_MODES` | Universe 167 actions, MyGM 30 tables, MyRISE 2,451 files, Showcase 89, Island/Orion 127 worlds + 21 quests, 13 drills |

## Registries (data sources — full JSON rides on PR #174; bricks embed compact copies)

- `assets/creation/wwe2k26-entrance-registry.json` — 80 motions, 225 titantrons, 1,179 chases
- `assets/creation/wwe2k26-championship-registry.json` — 99 belts, 12 logo groups
- `assets/creation/wwe2k26-creation-suite-extended.json` — 17 systems, 6 editors
- `assets/matchtypes/wwe2k26-match-types.json` — 33 types, 15 win conditions, 16 rule settings
- `assets/modes/wwe2k26-modes-registry.json` — Universe/MyGM/MyRISE/Island
- `assets/audio/wwe2k26-audio-registry.json` — music, commentary banks, 89 sound banks
- `assets/data/wwe2k26-charid-names.json` — 255 charIds, 225 named

## What changed

- `BANNON_v150.html` + `BANNON_v150.src.html`: +728 lines each, the 5 bricks appended byte-identically to both mirrors (appended regions verified byte-identical).
- `tools/bricks-2k26/` (5 bricks + `append_bricks.py` + README) and `tools/2k26-everything-sweep/test_bricks.cjs` land in this branch so it is self-contained. Identical blobs to #174 — clean add/add on merge either way.

## Verification

- `node --check` on all 5 brick scripts: PASS
- `node tools/2k26-everything-sweep/test_bricks.cjs`: **58/58 PASS**
- gitleaks: **0 new** (52 pre-existing generic-api-key hits in the base engine files, all above line 40030; 0 in the appended region, 0 in the new files)
- src/dist: `build_web.cjs --check` was already red at base `2bf2c80e` (pre-existing dist-only work, first diff line 466). The dist-vs-fresh-build delta after this append is **byte-identical** to the base delta (sha256 `3658d2ce…`) — no dist-only work touched, nothing rebuilt.
- Deletions: none. 10 files, +2466.

## In-game proof

Playwright screenshots at phone viewport (412×915) of the wired editors/hubs are being captured in the append-prove lane and will be attached here. Each brick has a localStorage kill switch (`bannon_2k26_*`) and menu-only editor panels — no in-play text (presentation standard).

NO MERGE without the owner's visual check, per standing rule.
