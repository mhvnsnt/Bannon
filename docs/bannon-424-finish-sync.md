# Bannon — PR #424 finish sync: full record

Date: 2026-11-23, checks run 05:36–06:14 EST (10:36–11:14 UTC)
Record: ~/workspace/bannon-424-finish-sync.md
Supporting files: ~/workspace/bannon-424-reconcile/ (conflict-inventory.md, handoff-reconciled.md, checkpoint-reconciled.md, resolution-notes.md, append-check.md, redeploy-checklist.md, plus raw main/web copies of HANDOFF and CHECKPOINT)

## Headline — NOT 100%

Nothing new plays in a real Bannon match from this run. The only clip live in a real match is still the 2K26 chop, clip 4662 "Reach - Chop", plus the ring kit. Everything below is prepared, reconciled, or simulation-verified only. No merge, push, or redeploy happened in this run. No GitHub write was attempted by any lane.

## PR #424 state (re-verified)

- PR #424, mhvnsnt/Bannon, muse/web-upgrade -> main, OPEN, NOT merged.
- Head: muse/web-upgrade @ 09eb8c9982a7b93b1dfa8dc6396513e318b147c7
- Base: main @ 158a088f0c45cc78914ff378804498ea0cf179e0 (unchanged during the checks)
- Merge-base: b44ef25d ("Merge PR #224", 2026-11-22 01:35 UTC), confirmed as a real commit.
- mergeable_state: DIRTY (parent-provided; the conflict-inventory lane could not re-verify it with the approved read tools — pull_request_read is rejected by call-read-tool and list_pull_requests does not return mergeable_state).
- Commit count: 466 as stated in the PR (not independently confirmable with approved read tools; date-filtered list_commits on web-upgrade returns 390 commits after the merge-base, most plausibly because older-dated commits merged in via constituent PRs #406–#419, #409 are missed by a date filter).

## Conflict inventory (lane 1)

Method: no PR file endpoint is available via the approved read tools, so the list was reconstructed by recursive tree comparison at merge-base / main / web-upgrade (579 listings, zero errors). Path-level coverage is complete; 206 add-only directories are shown at directory level only (leaf enumeration stopped — MCP throttles under sustained load; alt-sources/ alone holds thousands of add-only files, 2,956 counted part-way). All 206 are add-only with zero conflict impact, and all 11 conflict directories were fully enumerated on both sides.

| Scope | Count |
|---|---|
| PR #424 files changed, path-level (web-upgrade vs merge-base) | 1,401 |
| Changed on main since merge-base | 590 |
| Both sides | 414 |
| — identical resulting blob (same change landed twice, no conflict) | 272 |
| — different blob (conflict candidates) | 142 |
| Web-only (clean PR files) | 987 |
| Main-only (not in PR) | 176 |

Status mix: web 929 added / 322 modified / 150 deleted; main 305 added / 285 modified / 0 deleted. No delete/modify pairs exist.

Notable conflict detail:
- BANNON_v150.html: main 5,614,597 B vs web 8,589,008 B; .src.html 5,603,412 vs 7,589,203 B — cannot be resolved by taking either side. This is the engine file the append run must be done on; the merged engine has to be rebuilt, not picked.
- 122 of the 142 conflict candidates are under assets/, mostly assets/models/2k26/*/…glb re-landed differently per side (e.g. all 8 CM Punk GLBs: ~3.4–4.0 MB on main vs ~10.1–10.8 MB on web).
- assets/branding/: main 164 files in per-brand subdirs vs web 22 flat files — zero overlap, disjoint trees.
- tools/show-mode-wiring/: main 28 vs web 2 — zero overlap, disjoint trees.
- assets/moves/2k26/clips-animit/: 98 files byte-identical, clips-manifest.json differs, 135 web-only — the concrete #409-vs-Batch-5 overlap. A clip-manifest diff is still owed before merge.

## HANDOFF / CHECKPOINT reconciliation (lane 2)

Raw copies fetched from both refs via get_file_contents and saved in ~/workspace/bannon-424-reconcile/ (main-handoff.md, web-handoff.md, main-checkpoint.md, web-checkpoint.md).

| File | Lines | Chars | Blob SHA |
|---|---|---|---|
| main-handoff.md | 476 | 101,414 | ba46564e (matches brief) |
| web-handoff.md | 550 | 115,919 | c1741242 (brief said ~97,684 / 766e8362 — STALE, branch moved) |
| main-checkpoint.md | 37 | 3,692 | fbbe5d66 |
| web-checkpoint.md | 64 | 9,475 | 0ad8a874 |
| handoff-reconciled.md | 568 | 118,162 | — |
| checkpoint-reconciled.md | 153 | 16,205 | — |

HANDOFF: shared head verified, not assumed — first 288 lines byte-identical (288/288). The main tail (188 lines) is a strict subsequence of the web tail in order, with only two web insertions (a blank line + 73 lines). Zero lines exist only on main; 74 lines exist only on web. The reconciled file keeps the head once, then the tail in web order with provenance markers (2 SHARED blocks, 2 WEB-ONLY blocks: PR #266 crowd, arena systems, push/merge-all #394, evening consolidation). Nothing was dropped. The web tail's own note claiming a 91,203-char base is stale.

CHECKPOINT: the two files are different documents, sharing zero non-empty lines — web is the standing save-point ("CHECKPOINT — Bannon"), main is a one-batch land-all record. Both are kept verbatim in full (Part 1 web, Part 2 main), with a CONFLICT-TO-RESOLVE section. No silent pick was made.

Verification: PASS for both outputs — multiset line check confirms 0 unique lines missing from either input in either output, and the reconciled handoff's first 288 lines are byte-identical to the shared head.

Unresolved contradictions (flagged in checkpoint-reconciled.md, none resolved silently):
1. Appended/live 0% (web) vs A0 append IS live on main @ eb352e4 (main, which calls the 0% line stale).
2. Sdb encrypted / 0 decoded (web Blockers) vs Sdb ENG.strings.json already on main; decoded 2026-11-21, PR #227, 714,104 strings (main + web handoff consolidation).
3. Structure 12/28 ≈ 43% (both checkpoints) vs 17/28 ≈ 61% (web handoff consolidation).
4. "Main = muse/web-upgrade at the same head eb352e4" (web) — stale at reconcile time (PR #424 head 09eb8c99, main 158a088f).
5. Which CHECKPOINT.md is canonical (save-point vs batch record); plus a stale HANDOFF.md pointer in the web checkpoint.
6. docs/CHECKPOINT.md, root HANDOFF.md, docs/HANDOFF_2K26_100_PERCENT.md, docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md, docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md — referenced but not fetched; noted as NEEDS-FETCH in resolution-notes.md, with no guesses made. The Batch 1 vs #401 and Batch 5/mod-clips vs #409 overlaps were likewise not independently verified (no clip/manifest files fetched) — a clip-manifest diff is still owed before merge.

## Append simulation (lane 3)

The sim's engines were already post-append, so the lane rebuilt a fresh copy from the real live engine (5,614,597 B, sha256 cb20104b…) plus the real bricks, then ran append_all.py in /tmp/bannon-sim-fresh.

- --check: 14 would append, 1 would replace, 8 present — per engine, exactly as the runbook expects. Clips guard passed (233 *.json ≥ 200). MOVESET/HIDDEN/RING correctly SKIP (not landed).
- Run 1 (real, sim only): appended 14, replaced 1 (CLIPS v1.0.0 → v1.1.0), skipped 8 — per engine. Engine grew 5,614,597 → 6,139,515 B, sha256 8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca (both engines identical).
- Idempotency: PASS. Runs 2 and 3 both report "no changes (23 already present)" with byte-identical size and SHA.
- Exact markers: all 23 markers x1, CLIPS v1.1.0 x1 / v1.0.0 x0, bare "module.exports = {" 0, order TIER0 < SHOWMODE < BRAWL < CHOOSABLE < CAW INFINITE < </html> holds, nothing after </html>. node --check clean on both generated fragments.

Tier 0 JSON deploy-tree finding — covered by the PR, with two open notes:
- The TIER0 brick has zero fetch() calls (data inlined); the fetchers are SHOW MODE WIRING and CHOOSABLE 2K26 (same 5 TIER0_URLS), plus CHOOSABLE CREATION (entrance-assignments) and CHOOSABLE CATALOGS (BANNON_HIDDEN_PROPS_REGISTRY.json).
- The sim fixture's assets/ holds only clips-animit — all five Tier 0 JSONs are missing there. But the PR's verified build_deploy_tree.py does carry them: whole dirs assets/modes, assets/matchtypes, assets/creation + assets/data/wwe2k26-tier23-tables.json as an extra file — provided the tree is built after the append.
- Open notes: (1) BANNON_HIDDEN_PROPS_REGISTRY.json (relative path) is named nowhere in the deploy script — needs a ship-confirm; (2) only 2 of the 5 Tier 0 JSONs exist as files in the verified snapshot, so the real checkout must be confirmed before redeploy.
- Caveat: the CDG2 clip is named in the sim manifest's entries, but the sim only holds stand-in CLIPxxxx.json files, so its on-disk presence could not be verified from the sim.

## Live build re-verified (lane 3, ~05:38 EST, full curl fetch)

Still stale — every new-brick check FAILs:
- HTTP 200, 5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT, sha256 cb20104b…
- TIER0 / SHOWMODE / BRAWL / CHOOSABLE x3 / CAW INFINITE / CLIPS v1.1.0: all 0 hits; CLIPS v1.0.0 still x1.
- Tier 0 JSON 404; clips manifest 200 but 97 clips (old); CDG2 clip 3F4D42E950B75DE4.json 404.
- Only old live content present: "Reach - Chop" x1 (the literal 4662 string does not occur in the HTML) and ring-kit markers.

## Redeploy checklist

Full checklist in ~/workspace/bannon-424-reconcile/redeploy-checklist.md. Exact steps: git checkout, --check (expect 14/1/8), real append run, rerun no-op, marker + node --check verification, commit, build_deploy_tree.py AFTER the append, deploy, live verification (HTML 200 + new SHA 8405236a…, Tier 0 JSON 200, manifest 234 rows, CDG2 clip 200, brawl/choosable/CAW markers x1), fresh phone census vs baseline 617,185 tris / 77 skinned / 75 shader programs.

## The blockers — exact

Note added 2026-11-23 ~06:15 EST from a MEMORY.md update that arrived during this run (outside this task, from the main chat): the owner has set the work focus to animations until all animations are done/decoded/live/working, and a separate lane has since built an anim-live wire — BANNON_ANIM_LIVE shim + 8 bricks spliced into the appended engine at ~/workspace/bannon-animations-live/BANNON_v150.animlive.html, 6,447,335 B, sha256 ea566b3e…, headless chain test ALL PASSED (27/27 mod moves registered, CDG2 Finn->Cass attacker+receiver played, 8 defs-only refused). That shim was NOT part of this run's append simulation (which produced the 6,139,515 B / 8405236a… engine); the deploy target, if the shim is used, is the 6,447,335 B animlive file instead, and its deploy block is the same SSH block below. The missing link it found: clips brick v1.1.0 loads clips but toBannonClip() still returns 'retarget-pending', the seam brick was never called by anything, and the engine plays clips via Fighter.playAnimClip from window.ANIM_LIB (that's how the chop works).

1. **PR #424 cannot merge as-is (gating blocker).** mergeable_state DIRTY, with 142 conflict candidates. The two that matter most: BANNON_v150.html (5,614,597 B main vs 8,589,008 B web — neither side can be taken; the merged engine must be rebuilt and the append re-run on it) and CHECKPOINT.md (true add/add, both sides added it independently with disjoint content). The remaining 140 include 122 assets/ GLB re-landings (e.g. CM Punk GLBs at different sizes per side) and two disjoint trees (assets/branding/, tools/show-mode-wiring/). What unblocks it: a manual merge resolution — reconciled HANDOFF and CHECKPOINT are ready in ~/workspace/bannon-424-reconcile/, but the engine file, the 122 asset conflicts, the clips-manifest diff, and the 6 flagged contradictions still need per-file decisions, then a fresh merge attempt in the main chat (subagent GitHub writes time out; do not retry the previously 500'd merge blindly).
2. **Real append / redeploy / census cannot run from this sandbox (second blocker).** Verified just now: `which oci` → not found, ~/.oci/ does not exist, SSH to 132.145.194.139 is reset by the egress proxy (Connection reset by 198.19.0.1 port 3128, exit 255). HTTP(S) to the VM works; SSH does not. What unblocks it: a machine with SSH/OCI access to the VM (the VM lane) running the redeploy checklist.

## What is ready to land (prepared, not landed)

- Reconciled HANDOFF (568 lines) and CHECKPOINT (153 lines), verification PASS.
- Conflict inventory (1,401 files, 142 conflict candidates, per-file side/shas/sizes) in conflict-inventory.md.
- Append simulation proven (14 append / 1 replace / 8 skip, idempotent, expected post-append SHA 8405236a…).
- Redeploy checklist with exact verification gates.
