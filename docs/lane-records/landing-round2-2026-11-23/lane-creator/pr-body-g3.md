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
