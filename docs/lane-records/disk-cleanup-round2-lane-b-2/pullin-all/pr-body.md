# Wrestling Empire decompile — JS port (creation/editing + career logic)

Ports the readable Wrestling Empire decompile (ilspycmd 8.2,
`game-reverse-engineering` `teardown/wrestling-empire/decompiled/`,
commit `a27f6f1e30`) into pure-logic JS bricks. Append-only, kill
switches, never-throws `{ok, reason}` contract, no DOM / no THREE /
no Unity. 21-check smoke harness, all passing (`node
tools/we-decompile/test/smoke.js`).

## What ported

| File | C# source | Covers |
|---|---|---|
| `we-character.js` | Character.cs | Schema, rating, stats, training, injury, relationships, contracts, movesets, name generator |
| `we-costume.js` | Costume.cs | 33-slot schema, copy/mirror, skin/coverage/protection, bounded setters (clamp to slot max) |
| `we-editor.js` | Scene_Editor.cs | Field ranges, stat-sum cap 280 (trim, not refuse), ApplyChanges, player-edit news |
| `we-roster.js` | Roster.cs | All 11 fed defaults verbatim, payroll, crown, pickers |
| `we-match-setup.js` | Scene_Match_Setup.cs + FFCEGMEAIBP.cs | All 26 match-type presets, option ranges, verbatim summary text |
| `we-progress.js` | Progress.cs (3,129 lines) | 48-week calendar, schedule gen, pickers (match/gimmick/opponent), missions, trophies/HOF, career start, week advance, promo assignment (**partial** — see below) |
| `we-world.js` | World.cs | Locations, weather, crowd/attendance, drawing power, ring geometry (Chebyshev), arena gen |
| `we-atlas.js` | Atlas.cs | 46 territories, 203-pair adjacency table (asymmetric, faithful), likes/dislikes, map reset |
| `we-savedata.js` | SaveData.cs | Full save schema, options save/load, roster snapshot/restore + validation, migrations 1.02→1.76 |
| `we-select.js` | Scene_Roster_Editor.cs + Scene_Select_Char.cs | Fed cycling, roster-editor ranges, clone shortcuts/agendas, relationship picks, pick outcomes |

## What wired

- **`we-customize-bridge.js`** — registers WE face/hair/body/parts
  providers into `BANNON_CUSTOMIZE` (`registerProvider`). Writes go
  through the ported WE rules onto `f._weCostumes[1..3]` /
  `f._weChar`. No mesh claims: `apply()` returns `visual:false` until
  a mesh adapter is registered (`registerMeshAdapter` hook);
  `install()` no-ops honestly (`engine-absent` / `we-absent`) when the
  engine isn't landed yet.
- **`we-godwithin-bridge.js`** — `window.BANNON_GODWITHIN_WE` career
  sessions (startCareer / bookShow / advanceWeek / showSummary /
  careerSummary / recordResult, save under
  `bannon_godwithin_we_v1`). Complements the WE_DW brick (#186/#199)
  — does not duplicate its contracts/hub/rooms/camera. WE fed names
  are the display default; `setFedMap` re-skins them.

## Faithful quirks (kept on purpose)

Money rounds to the nearest million ($1.5M → "$2,000,000"); atlas
adjacency is asymmetric in 5 pairs; the format −2 summary sentence is
overwritten by the surprise-entrants line; `optLight`/`optSigns`/
`optExpressions` are saved but never restored; distances are
Chebyshev, not Euclidean; "Scandanavia" spelling kept verbatim.

## NOT ported (follow-ups)

- **`DFOGOCNBECG.cs` (2.6 MB) — the match engine.** Obfuscated
  throughout; explicitly out of scope for this lane.
- **`NEGAFEHECNL.cs` (1.17 MB) — promo/news system.** Holds all promo
  text, so `assignPromo()` ports only the opening branches
  (Progress.cs ~377–560) and reports `partial: true`; the remaining
  promo table (ids 1004–1124) needs it.
- Unity GUI, live-match sync, Card/segment booking, `World.cs` scene
  construction + terrain, `Atlas.cs` map UI, costume mesh placement
  (constants preserved in the doc for the mesh lane).

Full per-file report, obfuscated-C# → JS method map, mesh-placement
constants, and the inference flags (editor roles 1/2/3, adjacency
"sea route", `ODONMLDCHHF` params) are in `docs/WE-PORT.md`.

## Verification

- `node tools/we-decompile/test/smoke.js` — **21/21 PASS**
- `node --check` clean on all 12 JS files
- Gitleaks v8.21.2 — no leaks found
- Every blob SHA verified locally (git blob hash) and on origin
  before this PR was opened
