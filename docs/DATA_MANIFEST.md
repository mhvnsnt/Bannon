# Tier 0 data manifest — staging copies only

Authoritative Tier 0 outputs are ALREADY in the repo on main (verified
2026-11-22, `bannon-missing-tier0-sdb.md`). The JSONs in `data/` are
workspace staging copies from `bannon-show-mode-wiring/fixtures/`.
The landing run MUST verify blob SHAs against the repo before deploying.

| Repo path | Blob SHA (verified 2026-11-22) | Staging copy here |
|---|---|---|
| `assets/creation/wwe2k26-tier0-teams.json` | `1fc851b92c4dd07286e7f66e97ed7b74a39f160e` | `wwe2k26-tier0-teams.json` (9,341 B, 40 teams — matches doc: 9,329 chars / 40 teams) |
| `assets/creation/wwe2k26-tier0-entrance-assignments.json` | `738199d8d512f8333068693b5366e067856bf32d` | NOT in workspace fixtures (408,878 chars in repo; entrance_sets 631, victory 606, hash_registry 2,080) — pull from repo |
| `assets/matchtypes/wwe2k26-match-creator-tables.json` | `5218a65f1dee247e936741de334d25d98001f0a5` | `wwe2k26-match-creator-tables.json` (6,803 B staging copy) |
| `assets/modes/wwe2k26-universe-data.json` | `acb23bbbbd85cd0d42bb54a6f8799c2b05f9dc16` | `wwe2k26-universe-data.json` (216,319 B staging copy) |
| `assets/modes/wwe2k26-mygm-stars.json` | `5db159114371d5f5a33d6c038029036210f73202` | `wwe2k26-mygm-stars.json` (45,868 B staging copy) |
| `assets/data/wwe2k26-tier23-tables.json` | `b86a5bb5bc76ad37667002c6fae625421837acea` | `wwe2k26-tier23-tables.json` (81,570 B staging copy) |
| `tools/bricks-2k26/BANNON_2K26_TIER0.html` | `b3912ad9f534744d2a3b75eaf0f40282ec1e662d` | NOT in workspace — pull from repo at landing time (146,239 chars) |

Extra staging files (not Tier 0 outputs, included for the modes run):
`wwe2k26-championship-registry.json`, `wwe2k26-match-types.json`,
`wwe2k26-modes-registry.json`.

## Open deploy-path question
Live probe 2026-11-23: `http://132.145.194.139/bannon/assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` → **404** (and the directory itself 404s).
Repo path is `assets/creation/wwe2k26-tier0-teams.json`. The Tier 0 brick
embeds its data inline (`__DATA_JSON__`), so the 404 may belong to a
different consumer. The VM lane must confirm which URL path the deployed
build is supposed to serve these JSONs at before declaring Tier 0 "live".
Do not invent a deploy mapping — check the brick / deploy tree.
