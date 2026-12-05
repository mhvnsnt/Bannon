# PR bodies — L3 creator lane (round 2)

## G1 — PR #499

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

## G2 — PR #500

# Land moveset variants + run4 (round 2, G2): 465 files

Round 2 landing, survey lane S1 (creator). Lands the moveset-variants work
product — 465 files, 111.0 MB, pure additions, no existing file modified.
Base `muse/wrestling-arcade` @ 91df67d142. New directory
`moveset-creator/variants/`; nothing in this group exists in the repo under
any name.

- `moveset-creator/variants/movesets-run4/movesets/` — 209 JSONs, 108.2 MB
  (max 0.63 MB/file): the run-4 moveset fill output (209 wrestlers).
- `moveset-creator/variants/creator-v5/` — 217 files / 2.0 MB
  (`wrestlers-all/` 209 + `wrestlers/` 7 + `roster.json`).
- `moveset-creator/variants/` top-level work files — 28 files
  (`VARIANTS-REPORT.md`, `PUSH-README.md`, `mapping.json`,
  `2k26-mapping.json`, audit/fill/map scripts + outputs).
- `moveset-creator/variants/staging/` — 11 files.

7 commits (run4 x4 / v5 x2 / work+staging).
Every dest was re-verified absent from the FRESH `muse/wrestling-arcade`
tree @ 91df67d142 before pushing (survey-time head was 020c0a67; re-fetched
2026-11-23 ~13:0x EST); every local file re-validated (size + sha256);
blob SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-creator/`, `gitshas.json` + `verify.log`).

**Do not merge here** — handoff to the landing coordinator (wrestling-arcade
PRs merge after verify, per round-1 precedent).

## G3 — PR #503

# Land KoC2 renders (round 2, G3): 2,946 files

Round 2 landing, survey lane S1 (creator). Lands the King of Colosseum II
render work product — 2,946 files, 153.8 MB, pure additions, no existing
file modified. Base `muse/wrestling-arcade`. New directory
`moveset-creator/koc2-renders/`; zero basename hits in any repo tree at
survey time (all local-only).

- `glb/` — 155 rigged GLBs, 43.3 MB (the headline product)
- `glb_fullcolor/` — 142 GLBs, 56.1 MB; `glb_tex/` — 67 GLBs, 20.3 MB
- `mdl/` — 238 source models, 13.1 MB; `tex/` — 1,631 textures, 8.9 MB
- `headshots/` + `headshots_color/` + `portraits/` + `portraits_color/` —
  620 JPGs, 4.7 MB
- Scripts/reports/manifests (~93 files): `assemble_all.py`,
  `build_pose_render*.py`, `run_chunks*.py`, `download_mdl.py`,
  `fetch_*_tex.py`, `manifest.json`, `assembly_report.json`, `WORKLOG.md`,
  `PART-A.md`, `SOURCE_PROPORTIONS.md`, deploy lists, `sheets*/`,
  `verify*/`, `probe_mdl/`, `oldscale/`, `part-b/`, `reference/`
- `DRIVE-MANIFEST.tsv` (generated) — manifest of the 973 G5 Drive-bound
  files (290.5 MB: `renders/` 764 PNGs + `obj/` 155 OBJs + the KoC2 game
  ELF), with sha256 for every file. The binaries themselves go to the 5TB
  Google Drive (separate job); `renders/` + `obj/` are regenerable from
  the landed `glb/` + `mdl/` + scripts.

27 commits (glb x2 / glb_fullcolor x2 / glb_tex / mdl x2 / tex x11 /
headshots x2 / headshots_color x2 / portraits x2 / portraits_color x2 /
misc incl. the Drive manifest).
Every dest was re-verified absent from the FRESH `muse/wrestling-arcade`
tree before pushing; every local file re-validated (size + sha256); blob
SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-creator/`, `gitshas.json` + `verify.log`).

Dependency note: `assemble_all.py` / `build_pose_render*.py` import
`koc2_mdl_parse`, which is landed by PR #491 at
`docs/evidence/nakamura-sbs/work/koc2-model/koc2_mdl_parse.py` (open,
web-upgrade base) — deliberately NOT duplicated here per the coordinator's
decision; the G5 regenerability claim rests on #491 merging.

**Do not merge here** — handoff to the landing coordinator (wrestling-arcade
PRs merge after verify, per round-1 precedent).
