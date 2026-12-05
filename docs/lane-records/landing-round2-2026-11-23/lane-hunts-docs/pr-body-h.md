# Land hunts + joemashups docs (round 2): 316 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the model/attire hunt
work product and the joemashups-pull docs — 316 files, ~68.7 MB, pure
additions, no existing file modified. Base `muse/web-upgrade`.

- `docs/hunts/hall-nash-hunt/` (new) — 63 files: Hall/Nash hunt
  (references for Scott Hall, Kevin Nash, Razor Ramon, nash-tna; 3 `.webp`
  reference images). The 3 media-generation `.json` sidecars are skipped
  (runtime artifacts with upload handles).
- `docs/hunts/keychain-liger-hunt/` (new) — 8 files: keychain/Liger hunt
  (7 PWM evidence JSONs + REPORT.md).
- `docs/hunts/newer-models-round2/` (new) — 228 files: newer-models round-2
  hunt (REPORT.md, ws1–ws7 workspaces, references for 10+ wrestlers, 93
  JSONs, 80 JPGs, incl. the WWE2K26-Backporter tool).
- `docs/joemashups-pull/` — 15 small hunt docs (REFRESH md, hunt logs /
  results / scripts / `.sha256` manifests) joining the 4 files already there.
- `docs/joemashups-pull/pwm-free-manifest.tsv` (new, generated) — manifest
  of the 614 pwm-free files (10.34 GiB) + perry-saturn RAR with sha256 for
  every file. The binaries themselves go to the 5TB Google Drive (separate
  job); 21 files exceed GitHub's 100 MB limit.
- `docs/gta-mods-manifest.tsv` (new, generated) — manifest of the 2 GTA5
  ped-mod RARs (27.4 MiB), also Drive-bound.

6 commits (hall-nash / keychain / joemashups+manifests / newer-models x3).
Every dest was re-verified absent from the fresh `muse/web-upgrade` tree
before pushing (heads moved during the survey; re-run 2026-11-23 ~12:2x EST);
blob SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`).

Not landed here: the pwm-free / perry-saturn / gta-mods binaries (Drive +
manifest, separate job); the 418 raw headshot/portrait JPGs (repo already
holds better copies — S1 proof); the 8 media-generation `.json` sidecars.

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).
