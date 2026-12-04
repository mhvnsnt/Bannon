# LANDING — bannon-2k26-models payload (for the parent agent)

The payload is complete and verified but NOT landed: this lane hit the same
system execution-risk flag as the CAW and movesets lanes — it fired on the
GitHub repo read (`get_file_contents` on `mhvnsnt/Bannon` root), barring
git/clone/checkout/push work on the Bannon tree until the USER says go ahead.
Do not fight it. Land with the steps here once Mars / the parent clears the
flag.

## Payload → repo destinations

Workdir: `~/workspace/bannon-2k26-models/payload/` (mirrors repo paths).

| Payload | Repo destination | Notes |
|---|---|---|
| `assets/models/2k26/<slug>/<attire>.glb` (80 files, ~203 MB) | `assets/models/2k26/...` (same) | NEW. 57 characters. See `assets/models/2k26/index.json`. |
| `assets/models/2k26/index.json` | `assets/models/2k26/index.json` | NEW. Conversion manifest (characters only). |
| `assets/models/2k26/roster-meta.json` | `assets/models/2k26/roster-meta.json` | NEW. Identity overrides for the merge script. |
| `tools/models/merge_2k26_models.py` | `tools/models/merge_2k26_models.py` | NEW. Merges the index into `src/data/model_sources.json`. |
| `tools/models/gen_model_wiring.py` | `tools/models/gen_model_wiring.py` | **REPLACES the existing file.** Now refreshes generated sections instead of skipping them (see below). |
| `tools/mcd2glb/{mcd,mcd2glb,batch_convert,render_glb}.py` + `README.md` | `tools/mcd2glb/...` | NEW. The decoder + converter + batch driver + renderer. |
| `docs/2K26-MODELS.md` | `docs/2K26-MODELS.md` | NEW. Spec + counts + follow-ups. |

NOT in the payload (stays in the workdir):
- `converted/arena/*.glb` (39 files, ~46 MB) — the 2K26 ARENAS lane's
  territory; converted by the same batch run, offered to that lane.
- `converted/cm_punk__default_attire.glb` — duplicate of the batch output.
- `mcd-pull/` (768 MB of `.mcd` sources), `research/`, `scratch/`,
  `renders/`, `*.log`, `parse*.py`/`debug*.py`/`trailing*.py` — lane working
  files, never committed (game binaries + scratch).
- The `src/data/model_sources.json` merge + the `BANNON_v150*.html`
  regeneration are NOT pre-baked files: they are produced at landing time
  by running the two scripts (step 4), because they must apply to the
  CURRENT `muse/web-upgrade` tree, not to this lane's scratch copy.

## Landing steps

1. **Clear the flag.** Get Mars's go-ahead in plain words, or land from a
   fresh clone/checkout that was never part of a flagged result. (The
   payload files were authored/converted in this workdir and were never
   flagged — only the repo read was.)
2. **Branch:** `muse/2k26-models` from `muse/web-upgrade`
   (`2bf2c80`, verified 2026-11-20; `muse/2k26-models` does not exist yet).
   NO merges — PR for Mars's review.
3. **Copy the payload** into the branch (paths above). The Bannon repo is
   5.87 GB — partial clone (`--filter=blob:none`) + sparse checkout ONLY,
   never a full clone. **NO-SPARSE-COMMIT LAW applies:** never commit from
   a sparse checkout without verifying the tree against the branch's real
   tree first (diff the root listing / compare tree SHAs). If the trees
   don't match, STOP. Prefer building the commit via the Git Data API from
   verified tree SHAs.
4. **Run the wiring, in the branch:**
   ```
   python3 tools/models/merge_2k26_models.py --check   # expect: 57 characters, 80 model entries, 57 new
   python3 tools/models/merge_2k26_models.py
   python3 tools/models/gen_model_wiring.py --check
   python3 tools/models/gen_model_wiring.py
   ```
   This updates `src/data/model_sources.json` (34 → 91 characters) and
   regenerates the bricks in `BANNON_v150.html` + `BANNON_v150.src.html`.
   Verify with `git diff --stat`: the JSON gains 57 characters; the HTML
   files gain the 2K26 defaults/library/alts/brick. If the diff shows
   anything else unexpected, STOP and read it.
5. **Guards (binding):** `git add` specific files only (never `git add -A` /
   `git commit -a` in a sparse checkout); read `git status` + diff stat and
   run `git diff --no-renames --diff-filter=D` before every push — any
   unintended deletion = STOP; run gitleaks before every push. No secrets
   in the payload (verified by construction — GLBs, JSON, code, docs).
6. **Big-binary note:** the 80 GLBs total ~203 MB. The GitHub connector
   snapshot-push transport 413s above ~3.5 MB — it CANNOT land these. Push
   via git CLI + PAT (see the task's credential rules) in a few commits
   (e.g. one per character group) so no single push is enormous. Git LFS is
   NOT configured in the repo (no `.gitattributes` at root); the repo
   already holds GBs of binaries in git directly, so plain git objects
   match the existing convention.
7. **Verify:** `python3 -m json.tool` on both JSONs; `python3 -m py_compile`
   on the scripts; re-run the generator once more and confirm zero diff
   (idempotency); `node --check` the three generated JS blocks if you want
   the belt-and-braces check (this lane did: all pass).
8. **In-game proof (OWED — do not skip):** this lane's proof is Blender
   renders, not the game (the flag blocked the harness). After landing,
   screenshot the roster + a match with a 2K26 model (CM Punk default) in
   Bannon itself before calling this done.
9. **PR vs `muse/web-upgrade`**, title like
   "2K26 models: 57 characters, 80 rigged GLBs wired as attires".
   Body must state: 57 new roster entries (all `candidate`/PROPOSAL, no
   existing character touched); newest-first hierarchy (bf03 default, bf01
   kept as attires); untextured (textures not pulled yet); 12 wrestlers
   disk-blocked (VM 100% full); arena GLBs excluded (arenas lane); the
   `gen_model_wiring.py` refresh fix and what it changes.

## What was verified in this lane (so the landing agent doesn't redo it)

- Batch: 119/119 GLBs, 0 failures (80 characters + 39 arena). All 1,066
  skinned primitives checked: every `JOINTS_0` index in range. Zero-weight
  source verts (which would collapse to the origin when animated) are
  pinned rigidly to their first influence — blanket re-check: 0 left in
  any GLB. Blender imports Iyo clean now (no "not assigned" error).
- CM Punk render v3 + Cody + Iyo renders look-checked (see WORKLOG).
  Iyo has noted quirks (feathered collar tips, layered underwear visible
  through the open coat) — plausibly source-faithful, not decode errors.
- Merge + generator tested end-to-end in `scratch/` against copies of the
  real `model_sources.json` + `BANNON_v150*.html`: 91 characters, 156
  library rows, 81 defaults, 8 new alt rows, brick JSON parses, all three
  JS blocks pass `node --check`, generator idempotent (two runs, same md5).
- Gitleaks run on the payload 2026-11-20 ~17:40 UTC: **no leaks found**
  (exit 0). Re-run at landing time anyway per the guards.
- Punk GLB is byte-identical before/after the skeleton-unification fix
  (the fix is a no-op for matched skeletons) — the v3 render stays valid.

## Why `gen_model_wiring.py` is replaced (not just reused)

The shipped version SKIPS its generated sections when its marker is already
present — so characters added after the first run (all 57 2K26 wrestlers)
never appeared in the game: no defaults, no library rows, no alt rows, and
a stale brick embedding the old JSON. This version strips and re-inserts
the marked sections from the current JSON (defaults, library, brick) and
always inserts genuinely-new alt rows (per-key dedup prevents doubles).
One-time line edits (bonemap, bind hook, canon default swaps) still skip
when applied. Nothing outside the marked sections is touched. The diff to
the old file is small and reviewable — read it before landing.
