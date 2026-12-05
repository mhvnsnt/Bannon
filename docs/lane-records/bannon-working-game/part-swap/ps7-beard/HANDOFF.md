# PS-7 Handoff — Beard via Head/Face

**Status: DONE. PR #517 OPEN + MERGEABLE** (https://github.com/mhvnsnt/Bannon/pull/517,
branch `muse/partswap-ps7-beard` @ `557224f0a0c5`, base main @ `3efde87e`,
1 commit, 25 files, +1190/−19). Parent merges after verification.
Do not re-push — `api_push.py` is idempotent (skips when the branch
already carries this commit).

## What landed

`BANNON_CUSTOMIZE.addBeard(f, style, { color, opacity, url })`
(CUSTOMIZE v1.5.0). Four styles cut from CM Punk's real 2K26 face
texture, tinted at runtime. Gray full beard on Nash (Big Cash) is
the acceptance case and it works — front, 3/4, posed, all
eye-checked. Same call works on Albert unchanged (shared UV
template). The mesh path is ruled OUT with evidence: 2K26 has no
beard mesh; the only facial-hair-adjacent mesh is the
`M_Combinations` hair-shader card, which `addBeard` hides while a
beard is on (it renders flat white without the hair shader and
covers the chin).

## For the next lane / parent

- **Use it:** `await B.addBeard(f, 'full', { color: '#8a8378' })`
  for Big Cash's gray. Default tint (no color) is Punk's brown
  `#ad715f`. `getBeard` / `removeBeard` / `listBeardStyles`
  mirror the paint API. State round-trips through
  `saveCustomization` / `applyCustomization`.
- **Layer order:** base → beard → face paint → logos. Paint wins
  overlaps.
- **New beard styles** = new extractor runs, not new code:
  `python3 tools/customize/extract_beard.py --src <JPG-or-GLB>
  --out <dir>`, then add the PNG + rect to `B.beardStyles`. The
  region polygons live in the script (read off a gridded crop by
  eye — do not "improve" them with programmatic RGB profiling; it
  fails on hairy textures).
- **Re-running the proof:** `node tools/customize/harness.cjs`
  (expect 230/9 — the 9 are the PS-2 catalog baseline) and
  `node proof/shoot-ps7.cjs --batch=all` (expect 5/5, 0 failures).
  The proof needs `node_modules` (symlink to PS-6's) + the cached
  Playwright Chromium.
- **Re-running the push scripts:** `fetch_base.py` → `splice.py` →
  `api_push.py` → `create_pr.py`, with `GH_TOKEN` exported from
  `~/workspace/mpersona-scaffold/.env` (never print it). The base
  guard aborts if main moved — re-run fetch + splice.
- **Do not push `node_modules`** (symlink), `api_tree/`, `work/`,
  `assets/glb/`, or `proof/` — none of those are in the PR file
  list (only the 25 files in `api_push.py`'s FILES + renders).

## Open questions for Mars (none blocking)

- None from PS-7. The gray tint `#8a8378` is the lane's pick (warm
  gray reads as real gray hair; neutral `#808080` read blue) —
  Mars may prefer a different gray; it is a one-argument change.
