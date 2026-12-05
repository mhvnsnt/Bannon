# Land creator app (round 2, G1): 342 files

Round 2 landing, survey lane S1 (creator). Lands the moveset-creator app
work product — 342 files, 111.0 MB, pure additions, no existing file
modified. Base `muse/wrestling-arcade` @ 91df67d142.

- `moveset-creator/app/arena/` — 48 arena binaries, 37.9 MB (Mars's order):
  6 GLBs (`arena2k26.glb` 13.42 MB, `arstadium00029.glb`, `arfloor00062.glb`,
  `barricade2k26.glb`, `ring2k26_cloth.glb`, `ring2k26_led.glb`) + 42 PNG
  textures. Landed once from v2; the byte-identical features/v91 copies
  were skipped as dupes.
- `moveset-creator/` scripts + sources — 19 top-level v2 scripts
  (`assemble_arena2k26.py`, `assemble_ring2k26.py`, `render_ring2k26.py`,
  `make_sbs6/7/ring.py`, `shot7/ring.js`, `verify-*.js`, `diag*.js`, …),
  `sources/decode/` incl. the 2K26 moveset table
  `CharMoveSetDataTable.jsfb` (4.99 MB) + `parse_charmoveset.py`, features
  `make_sbs9.py`/`shot9.js`/`swap9.js`/`check-*.js`, v1 `build_data.py`,
  switcher `data/` (2K26 moveset indexes) + `live/` snapshot.
- `moveset-creator/shots/` (new) + `refs/` — 183 shot files / ~58 MB
  (v2 130, features 35, switcher 12, v91 4, v1 8) and 23 refs / 6.3 MB.
- `moveset-creator/archive/<v1|v2|features|switcher|v91>/` — 17 files:
  each variant's `app.js`/`index.html`/`styles.css`/`WORKLOG.md` that
  differs from the repo live app, preserved under archive/ so the live app
  is never regressed (the repo live `app.js`+`index.html` match the
  switcher variant and `styles.css` matches v91). Includes v2's `shot6.js`
  and v91's `pr-paths.txt` (rerouted here — the features `pr-paths.txt`
  keeps the top-level dest; both are distinct PR path-lists).

8 commits (code / sources / arena x2 / shots x2 / refs / archive).
Every dest was re-verified absent from the FRESH `muse/wrestling-arcade`
tree @ 91df67d142 before pushing (survey-time head was 020c0a67; re-fetched
2026-11-23 ~13:0x EST); every local file re-validated (size + sha256);
blob SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-creator/`, `gitshas.json` + `verify.log`).

NOT landed here, by coordinator decision:
- The 8 "agreed data files" (`app/data/roster.json` + 7 wrestler JSONs):
  field-diffed against the repo copies — local has ZERO fields the repo
  lacks in any file; the repo is strictly newer (built 2026-11-21 vs local
  2026-11-20, post-pin #433 re-fill). Landing them would REGRESS #433.
  Full diff in the lane workdir (`data8_diff.md`).
- `make_sbs8.py` / `shot8.js` / `shots/v8-measure.json`: already on
  `muse/wrestling-arcade` via merged PR #229 (re-verified against the
  current head).
- The 418 raw headshot/portrait JPGs: repo holds better copies (S1 proof —
  196 byte-identical, 222 lower-quality re-encodes).
- The byte-identical arena/refs copies in features/v91 (dupes of v2).

**Do not merge here** — handoff to the landing coordinator (wrestling-arcade
PRs merge after verify, per round-1 precedent).
