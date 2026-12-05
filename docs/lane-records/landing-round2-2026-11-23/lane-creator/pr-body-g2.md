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
