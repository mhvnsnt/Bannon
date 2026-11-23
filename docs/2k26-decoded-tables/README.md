# 2K26 decoded JSFB tables (raw)

Raw decoded 2K26 data tables (JSFB → JSON), produced by the boltin /
entrance-victory lanes. The merged PRs landed only the *processed*
registries derived from these; the raw tables are the re-processing
source and were held by disk-cleanup round 2 ("land or re-decode").
Landed by the sweep-5 held-items lane, 2026-11-23.

## Layout

- `pull-tiers/` — 15 tables from `bannon-2k26-boltin/pull-tiers/decoded/`:
  MotionParameter (32 MB pretty → **minified to 13.9 MB** on landing, see
  below), EntranceListData, GameplayGroup, UniverseData, MatchCreator,
  SDB strings, teams, tag finishers, referees, weight classes, locations,
  GM-mode stars/phrases, tron setup, victory list.
- `entrance-victory/` — 11 files from
  `bannon-2k26-boltin/entrance-victory/decoded/`: entrance-list,
  entrance-rows, victory-list, victory-rows, adefs-states, sdh-entrances,
  tron-setup, wwemods-index (+ stdout captures).

## Notes

- `Gameplay_MotionParameter_MotionParameterGroup.jsfb.json` was minified
  (`json.dumps` with `separators=(',', ':')`) to fit the 25 MB single-blob
  landing cap: 32.3 MB pretty-printed → 13.9 MB minified. The JSON data is
  byte-identical in content (verified by re-parse comparison); the
  pretty-printed form is regenerable with `json.dump(..., indent=1)`.
- All other files land byte-identical to the workdir originals.
- Provenance: decoded from 2K26 JSFB sources; see the boltin lane's
  tooling under `tools/2k26-boltin-creation/` and `tools/2k26-entrance-victory/`.
