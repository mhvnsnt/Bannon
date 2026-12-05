# G4 — VPW2 renders (Landing Round 2)

Lands the VPW2 renders set from the creator-lane survey (Round 2, arcade half)
as pure additions under `moveset-creator/vpw2-renders/` (new directory).

- **Files:** 9,933 · **Size:** 92.0 MB · **Base:** `muse/wrestling-arcade`
- **Contents:**
  - `models/` — 4,941 files (2,470 `.obj` + 2,470 `.vc` vertex-color files
    across ~60 part/arena dirs + `manifest.json`)
  - `assembled/` — 2,564 files (98 `.obj`+`.mtl` + 2,368 textures)
  - `textures/` — 1,906 PNGs
  - `work/` — 308 files incl. `work/png/` 196 extracted PNGs (75.0 MB —
    extracted source art, not regenerable without the game disc, so GitHub
    not Drive)
  - `renders/` — 197 files / 2.7 MB
  - `tools/` — 17 files incl. 8 orphan `.pyc` files (no `.py` source exists —
    they are the only copy of that code)
- **Verification:** every file's git blob SHA checked against the survey
  manifest (local sha256 + size re-validated at batch build; 0 already in
  repo, 0 skipped, 0 excluded). Branch-subtree verification 9,933/9,933
  (see lane workdir `lane-vpw2/`).
- **Commits:** 24 batches, one commit per batch, via the Data API
  (`api_push.py`, `--resume`, `--blob-state`).

Pure additions only — no modifications, no deletions, no other directories
touched.
