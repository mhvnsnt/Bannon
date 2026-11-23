# Bannon show/mode wiring — exact VM run sheet

Status: PREPARED FOR VM — cannot run here. Blocker (exact): no local
Bannon checkout in this sandbox (`gh` not logged in, private repo,
`git clone https://github.com/mhvnsnt/Bannon.git` fails "could not read
Username") and no git-authed machine here. The GitHub connector CAN read
the repo (all source files in this directory were fetched live through it
on 2026-11-23), but it cannot run the append, push, or deploy. A VM lane
(or the parent arranging one) executes this sheet.

Heads at preparation (2026-11-23 ~00:10 EST): main `eb352e4`, `muse/web-upgrade`
`2ce41ce0` (PR #390). VERIFY both at run time — the queue moves daily.

Standing rules throughout: branch → PR, CHECKPOINT.md first, no force,
never push to main directly, Mars review where required.

## 0. Get this lane's files onto the VM

The deliverables live in `~/workspace/bannon-show-mode-wiring/` in this
sandbox (and the record at `~/workspace/bannon-show-mode-wiring.md`).
Copy the whole directory to the VM (scp/rsync — it is ~500 KB including
fixtures). Files the VM lane needs from it:

- `append_bricks.py`, `append_bricks_modes.py`,
  `append_bricks_creation.py`, `append_bricks_showmode.py` (patched/new)
- `build_deploy_tree.py`, `bundle_apk_assets.cjs` (patched)
- `patches/*.patch` (unified diffs, repo-relative paths — alternative to
  copying the full files; `patch -p1` from the repo root)
- `BANNON_SHOW_MODE_WIRING.html`, `BANNON_HIDDEN_ASSETS.html` (new bricks)
- `test_show_mode_wiring.cjs`, `test_append_simulation.py`, `fixtures/`
- `DIFF_SUMMARY.md` (this sheet's companion — read it first)

## 1. Checkout + branch

```bash
git fetch origin && git checkout muse/web-upgrade && git pull --ff-only
# record the head SHA (expect 2ce41ce0 or later) in CHECKPOINT.md + PR body
git checkout -b muse/append-show-mode-wiring muse/web-upgrade
# CHECKPOINT.md FIRST — add-only entry: branch, head SHA, "append modes +
# creation + Tier 0 + show-mode wiring bricks follows; deploy lists in the
# same PR". Update it again after the run and after the census.
```

## 2. Verify what is already in the web-upgrade engine (do this FIRST)

The sandbox cannot verify the web-upgrade copy of `BANNON_v150.html`
(search index is main-only, connector refuses the 7.9 MB file). Main's
live build HAS the five A0 bricks; web-upgrade's copy may differ. Grep it
directly before running any append script:

```bash
grep -c "BANNON_2K26_MODES" BANNON_v150.html BANNON_v150.src.html
grep -c "BANNON_CREATE_SHOW_2K26" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 RENAMES\|2K26 MODE SCREENS\|2K26 SETTINGS\|2K26 HUDS" BANNON_v150.html BANNON_v150.src.html
grep -c "BANNON_2K26_TIER0" BANNON_v150.html BANNON_v150.src.html
grep -c "BANNON_SDB2K26" BANNON_v150.html BANNON_v150.src.html
grep -c "BANNON_2K26_CREATION" BANNON_v150.html BANNON_v150.src.html
# NOTE on the last grep: "2K26 CREATION" also matches the CREATION_EXT
# header. Use the exact checks in step 4 instead — the scripts print
# "already has" per brick, which is the authoritative signal.
```

## 3. Land the patches + new bricks in the checkout

```bash
# Option A — copy the patched files over the repo files:
cp <lane>/append_bricks.py tools/bricks-2k26/append_bricks.py
cp <lane>/append_bricks_modes.py tools/bricks-2k26/append_bricks_modes.py
cp <lane>/append_bricks_creation.py tools/bricks-2k26/append_bricks_creation.py
cp <lane>/append_bricks_showmode.py tools/bricks-2k26/append_bricks_showmode.py
cp <lane>/build_deploy_tree.py tools/hosting/build_deploy_tree.py
cp <lane>/bundle_apk_assets.cjs scripts/bundle_apk_assets.cjs
# Option B — apply the patches instead (same result):
#   patch -p1 < <lane>/patches/append_bricks.py.patch   (etc. — 4 patches)
# New bricks:
cp <lane>/BANNON_SHOW_MODE_WIRING.html tools/bricks-2k26/BANNON_SHOW_MODE_WIRING.html
cp <lane>/BANNON_HIDDEN_ASSETS.html tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html
# NOTE: lane 7 §6's target dir for the hidden-assets brick is
# tools/wwe2k26/bricks/ (sibling of the CREATE_SHOW brick). This lane puts
# the append copy in tools/bricks-2k26/ so the append script finds it.
# Keep the two copies in sync; if the hidden-assets PR (#394 or its
# successor) lands the brick in tools/wwe2k26/bricks/ first, point the
# append script's path at that copy instead of duplicating the file.
git diff --stat   # expect: 6 modified files + 3 new files (4 scripts, 2 deploy, 2 bricks + showmode script)
```

## 4. Dry-run first (--check), then run in order

```bash
python3 tools/bricks-2k26/append_bricks.py --check
# EXPECT per engine file: "already has" x6 (5 live bricks + SDB),
# "WOULD append" x1 (TIER0 only). If it shows WOULD append for any of the
# five, STOP — the web-upgrade engine differs from main's live engine.
# Do NOT run the ORIGINAL unpatched script — it would double-append.
python3 tools/bricks-2k26/append_bricks_modes.py --check 2>/dev/null || true
# (modes script has no --check flag; it runs for real in step 5. Its exact
# markers were verified — it cannot double-append.)
python3 tools/bricks-2k26/append_bricks_creation.py --check
# EXPECT: WOULD append CREATION (x2 engines) even though the CREATION_EXT
# header is present — that is the prefix-collision fix working.
python3 tools/bricks-2k26/append_bricks_showmode.py --check
# EXPECT: WOULD append SHOW_MODE_WIRING (x2); SKIP hidden-assets + ring
# (not landed yet); standalone docs listed as never appended.

# Real runs, in this order (append order matters; later bricks wrap/use earlier ones):
python3 tools/bricks-2k26/append_bricks.py
python3 tools/bricks-2k26/append_bricks_modes.py
python3 tools/bricks-2k26/append_bricks_creation.py
python3 tools/bricks-2k26/append_bricks_showmode.py
```

## 5. Verify the append landed (must be ≥1 in EACH engine file)

```bash
for m in "BANNON_2K26_TIER0" "2K26 RENAMES" "2K26 MODE SCREENS" "2K26 SETTINGS" "2K26 HUDS" "SHOW MODE WIRING" "HIDDEN ASSETS"; do
  echo "== $m"; grep -c "$m" BANNON_v150.html BANNON_v150.src.html
done
grep -c "BANNON_2K26_CREATION —" BANNON_v150.html BANNON_v150.src.html
# ^ the em-dash form distinguishes the CREATION brick from CREATION_EXT.
# If any marker is absent, STOP and record which script skipped it and why
# — do not hand-edit the engine files.
# Also verify idempotency: re-run all four scripts; every brick must now
# report "already has" and the engine files must be byte-identical
# (sha256 before/after the re-run must match).
```

## 6. Harness gates on the checkout

```bash
node tools/harness/test_show_logic.cjs        # 48 checks must stay green
node tools/harness/test_brick_logic.cjs        # (path per repo; adjust if it lives elsewhere)
node tools/harness/island*.cjs                # Island BFS 127/127 must stay green
# New lane harness (copy test_show_mode_wiring.cjs + fixtures/ to the
# checkout, or run it from the lane dir — it is self-contained):
node <lane>/test_show_mode_wiring.cjs         # 119 checks, must be 119/119
python3 <lane>/test_append_simulation.py      # 15 checks (uses /tmp/bsmw fixtures if present; skip if absent)
```

## 7. Deploy-tree check (same PR — already in the patch)

```bash
python3 tools/hosting/build_deploy_tree.py --list | grep -E "clips-animit|wwe2k26|wwe2k19|godwithin|creation|matchtypes|modes|shows|wwe2k26-sdb|props/2k26"
node scripts/bundle_apk_assets.cjs --report   # eyeball the new dirs in the bundle
# Coordination: if PR #391 merged first, rebase this deploy diff onto it
# (it also touches both lists). If this lands first, #391 rebases.
```

## 8. Commit + PR vs muse/web-upgrade

```bash
git add tools/bricks-2k26/append_bricks.py tools/bricks-2k26/append_bricks_modes.py \
  tools/bricks-2k26/append_bricks_creation.py tools/bricks-2k26/append_bricks_showmode.py \
  tools/bricks-2k26/BANNON_SHOW_MODE_WIRING.html tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html \
  tools/hosting/build_deploy_tree.py scripts/bundle_apk_assets.cjs CHECKPOINT.md
git commit -m "show-mode wiring: fix append markers, append Tier 0 + modes + creation + wiring bricks, deploy lists"
# Open PR vs muse/web-upgrade (never main directly). Body must list:
# head SHA, which bricks appended (with grep counts from step 5),
# deploy-tree diff, harness results (step 6), the two bug fixes with their
# proof (simulation results in DIFF_SUMMARY.md §8), and the TBDs below.
# Mars review where required.
```

## 9. TBDs / follow-ups for later lanes (do NOT block this PR on them)

- **RING_NSIDED marker TBD** — after PR #391 merges, fill the marker in
  `append_bricks_showmode.py` from the brick's first line, then run the
  showmode script again. The 7 ring GLBs (~1.2 MB) must be VM-pushed to
  `muse/rings-wiring-2k` BEFORE #391 merges (see lane 7 §4.3).
- **Hidden-assets glbDir conflict** — registry says `assets/props/2k26`,
  brick says `assets/reference/wwe2k26/glb/props`. Both dirs are in the
  deploy patch; the lane reconciles them (pick one, fix the other).
- **Standalone-doc conversion** — the ten workspace drafts need their
  `<script>` bodies extracted into append fragments before any append.
- **#389 vs #391** — near-duplicates; one must close (Mars/owner call).
  #391 is the fresher cut.

## 10. After merge: web-upgrade → main sync, redeploy, census

```bash
# Sync PR: muse/web-upgrade -> main. Title: "sync: web-upgrade to main
# (append + merge queue + census)". CHECKPOINT first (add-only entry: sync
# head SHA, PRs included, append grep counts, phone_play summary).
# No force. Mars review. After merge, redeploy the hosted build, then:
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html
# Save report.json and attach it to the re-score. report.json must show:
# total tris, skinned count, census.groups + heaviest group, draws/frame,
# shader programs, fan count + quality, fighter/ref GLBs loaded,
# stick-control time, attacks landing, page errors (must be 0).
# Baseline to beat (Wave 5, stated — no report.json in repo): 617,185 tris /
# 77 skinned / 75 shader programs. Targets: total ≤ ~150k tris, skinned =
# wrestlers + ref only, <60 shader programs, fighters+ref 54k tris.
# Also verify in the same census run: FIX 3 crowd tessellation (230→110/fan,
# UNVERIFIED), #369 steps placement (two staircases at (+3.044, 0, ±3.044) m,
# yaw 45°/135°, tall end toward ring centre), #387 desk fix, and the newly
# appended bricks actually boot (window.BANNON_2K26_RENAMES, MODE_SCREENS,
# SETTINGS, HUDS, 2K26_CREATION, 2K26_TIER0, SHOW_MODE_WIRING all
# typeof === 'object'; Tier 0 JSONs no longer 404).
# Only after the census may any system score be re-scored. Do not claim
# score 2 for any system before then.
```

## 11. What this run does NOT do

- No Tier 0 re-decodes (already decoded, in repo — do not re-run the
  walker; see `bannon-missing-tier0-sdb.md` §6).
- No Sdb re-decode (decoded 2026-11-21, PR #227, live).
- No merges of #387/#388/#389/#391/#392/#393/#394/#198/#148/#130/#147 —
  that is the merge queue (lane 7 §3), separate PRs, Mars review each.
- No CAK extraction, no GLB pushes except the #391 ring GLBs (separate step).
