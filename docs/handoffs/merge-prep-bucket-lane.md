# Handoff — Merge-prep / bucket lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
This doc is for the lane that stages the push buckets and the merge machine. Plain words.

## What this lane did
- Reconciled PR #424 (1,401 files, 142 conflict candidates) and wrote the pick rules:
  textured / perfected model copies win (web side), plain re-saves keep main.
- Built the merge machine: the game server's own runner (`oracle-bannon`) does the
  merge itself — it merges main in, rebuilds the engine on the merged tree, runs
  the tests and the integrity check, then pushes. The owner only clicks Merge once.
- Wrote the transient workflow file `.github/workflows/merge-424.yml` (goes out LAST —
  its push fires the merge job, and the job deletes the file before pushing).
- Staged the push buckets in `~/workspace/bannon-424-merge-prep/buckets/` and the
  push-stage dirs in `~/workspace/bannon-424-merge-prep/`.

## What is landed vs what is still workspace-only
- LANDED (on branch `muse/web-upgrade`, verified by commit):
  - Bucket A — head `20ded942` — reconciled handoff + checkpoint + direction doc.
  - Bucket C — head `cc12d566` — anim-live kit (13 files under
    `tools/bricks-2k26/anim-live/`) + GLB pick list + 150-file restore list.
  - The anim-live engine file `BANNON_v150.animlive.html` (6,447,335 B) was uploaded
    to the repo root on `muse/web-upgrade` via the browser, commit `73c7a8a` — it is
    a reference/rebuild input, NOT the deployable engine (the merged engine gets
    rebuilt on the merged tree).
- STAGED, READY FOR THE PARENT TO PUSH (in order):
  1. Bucket B — `push-stage-B/` + `push-B-paths.txt` — 9 merged text files,
     259,546 B (scripts/bundle_apk_assets.cjs, src/data/arena_parts_2k.ts,
     src/data/arena_spec_bridge.ts, tools/hosting/build_deploy_tree.py,
     tools/mcd2glb/mcd.py, mcd2glb.py, texture_glbs.py, verify_gate.py,
     tools/models/gen_model_wiring.py). All syntax-checked, zero conflict markers.
     NOTE: the `_merge/*/merged` intermediates still contain conflict markers —
     they are working files, NEVER push them. The push-ready copies live in
     `buckets/B/src|tools|scripts/`.
  2. model_sources.json — OWN push call — `buckets/B/src/data/model_sources.json`,
     1,089,120 B, sha256 `f202a1f6…`, 738 characters, 131 Tripo tags, valid JSON.
  3. Bucket D — `buckets/D/` — Tripo inventory + attire order rule (2 files, 56,817 B).
  4. Bucket E — `buckets/E/` — CANON_MODELS.md with Tripo labels (1 file, 9,196 B).
  5. FIXES bucket — `buckets/FIXES/` + `push-FIXES-paths.txt` — 35 files, 397,830 B
     (6 playability bricks + 9 performance patches + tests + PWA files).
  6. Bucket F — `buckets/F/` + `push-F-paths.txt` — 17 files, 160,388 B
     (13 audit fix fragments + splice + test + RECORD + SPECS, at
     `tools/bricks-2k26/fixes/audit/`). CHOSEN over the old AUDIT bucket (same 17
     files at `tools/bricks-2k26/audit/` — dropped as a duplicate, manifest deleted).
  7. PLAYTEST bucket — `buckets/PLAYTEST/` + `push-PLAYTEST-paths.txt` — 29 files,
     528,757 B (fix coordinator lanes A–F: match-start, clips match-load,
     skeleton, root motion, camera, branding/HUD + synthesis doc + combined splice).
  8. Bucket G — `buckets/G/` + `push-G-paths.txt` — 317 files, 8,113,926 B
     (docs + code + records; all 124 root records, 14 of 15 d2-cas files, 5
     audit-all top-level records, 3 Tekken clip JSONs at `tools/tekken/clips/`,
     13 legitimate updates to already-pushed paths).
  9. Buckets H–Q — clip JSONs (`assets/moves/2k26/clips-animit/`) — 363 files,
     110,774,960 B, 10 pushes (H 14, I 16, J 14, K 14, L 14, M 13, N 245, O 16,
     P 13, Q 4).
  10. `merge-424.yml` — LAST. Its push fires the merge job.
- Pre-flight (2026-11-23, full report in
  `~/workspace/bannon-everything-landed/work/preflight.md`):
  - PASS: branch head is `cc12d566`; clip-joint-hashes.json is 175 entries in the
    repo vs 166 in the workspace skeleton (expected — universal rig vs AnimIT).
  - FAIL (expected): PR #424 still dirty (469 commits, head `cc12d566`, base
    `158a088f`); main is at `4f02c164`. The API cannot list conflicting files —
    the 25-file UI count and the 142-candidate count stand as last recorded.
  - OWED before the workflow push: (a) re-confirm runner `oracle-bannon` is
    online/idle (browser: repo Settings → Actions → Runners); (b) confirm
    `optimize_gltf` is on PATH as the runner user — or update the workflow check
    to the repo script `tools/assets/optimize_gltf.cjs` (exists on the branch).
    The two `.cjs` tools the workflow needs ARE in the repo on the branch.
  - OWED in the workflow file itself: the audit splice step is NOT folded in yet
    (only anim-live + fixes splices). The fix coordinator owns adding it.

## Next step
Parent pushes the buckets in the order above, then the workflow file last.
After the merge job runs: verify the new head sha, PR #424 checks, owner clicks
Merge once, deploy is automatic on push to main — then verify live (new size/sha,
Tier 0 JSONs return 200, manifest 234 rows, CDG2 clip returns 200) and prove a
real match plays on the phone build.

## Owner rules that apply
- Everything merges cleanly into main. Always. Never push to main, no force, add-only.
- Branch → PR → merge always. Done means the owner can open the live game link
  and SEE it — never report workspace-only work as done.
- Do not ask the owner to decide things he cannot see or does not have words for.
- Never redo work from scratch — fix what is broken, keep what is right.
- The rejected referee FIXED GLBs must NEVER land anywhere.
- `.cak` files and the 2.24 GB JCW zip NEVER commit to the repo.
