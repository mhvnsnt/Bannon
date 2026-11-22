# C2 landing record — PPP + M-Hero physics (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/300 (open, mergeable=true)
Branch: muse/ppp-mhero-physics vs muse/web-upgrade
Base at branch creation: b740b8b46efdb1f2914d2aeb47769cbcdb80be89
  (moved from 60a89fbc @ ~23:01 and d9c00a1b @ wave-3i; re-verified
  via API immediately before branching)
Head: 916fbe9cb83271c30d595732ee0c72497caa1a73

## Commits (5, all via api_push.py, Data API only)
1. 7a4176be0aa8 — modules (10) + re-derived manifest + docs + tools (16 files, 0.64 MB)
2. be117098ddda — ppp assets + mhero non-GLB data (18 files, 0.29 MB)
3. 15ddb962ddc4 — accessories + hoods GLBs (6 files, 2.72 MB)
4. a39dbb4b5b3f — hair + footwear + gloves + wristbands GLBs (27 files, 2.58 MB)
5. 916fbe9cb832 — masks GLBs (7 files, 2.78 MB)

## Totals
74 files: 74 added, 0 modified, 0 deleted. ~9.0 MB.
13,653 additions, 0 deletions (per PR). 40 accessory GLBs (the
package doc says "33" in two places — its own per-slot breakdown
sums to 40: 4 chains, 8 footwear, 8 gloves, 5 hair, 2 hoods,
7 masks, 6 wristbands; the PR body flags this).
Blob verification: 74/74 match on origin (0 missing, 0 mismatch) —
verify_blobs.py recomputes git blob SHAs from local files and
compares against the branch tree on origin.

## Manifest re-derivation
Package manifest was built on the #291-merge base. Current head's
manifest still held the same 7 base entries (parsed-identical), but
the package file had been re-serialized (literal UTF-8 em-dashes vs
the current file's mixed \u2014 escapes), so pushing it as-is would
have rewritten the whole file. Instead: textual splice — current
base bytes kept untouched, the 10 new entries spliced in verbatim
from the package manifest's raw text. Verified: parses, 17 modules,
parsed == package manifest, base bytes untouched.

## Pre-flight verification
- Harness re-run: 123/123 pass.
- node --check on all 10 modules: clean.
- Collision check vs origin tree (33,161 blobs): no collisions
  (no BANNON_PPP_*/BANNON_MHERO_* in src/modules/, no
  assets/physics/ppp|mhero/).
- Secret scan (gitleaks not installed; manual patterns over all
  text + strings over all GLBs): 0 findings.
- REAL BUILD run in a Data-API-assembled scratch tree (no clone):
  fetched BANNON_v150.src.html + the 7 existing modules from base,
  added the 10 new modules + re-derived manifest —
  `node scripts/build_web.cjs` exits 0, 17 modules inlined, all 10
  present in the built HTML at the <!--@BANNON_MODULES@--> splice
  point. (The 2 remaining marker-text matches in the built file are
  a module comment and a pre-existing regex line, not the marker.)
- No live browser / device run (per package gaps); headless smoke
  of the built HTML not run (no clone, no browser in this lane).

## Notes
- No git commands of any kind were run. Branch created via the
  refs API; base guard aborted-on-move (base did not move).
- NM .npy clip pack untouched (not part of this package).
- Scratch build tree kept at buildcheck/ (src.html + modules);
  built HTML + stamp removed after verification.
