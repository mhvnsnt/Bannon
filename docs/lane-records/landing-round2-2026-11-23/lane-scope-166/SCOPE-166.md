# SCOPE — Bannon PR #166 (`muse/wrestling-arcade` → `main`)

**Date:** 2026-11-24 ~02:2x–02:5x EST · **Lane:** lane-scope-166 · **READ-ONLY** — no merges, closes, rebases, splits, or pushes were performed.
**Method:** GitHub Data API only (~41 calls total; rate 4,901 remaining at end). Full recursive trees fetched for the arcade head and the true merge-base (both `truncated:false`); main + web-upgrade compared via per-subtree fetches for the 7 touched top-level dirs (main's full recursive tree 500s; web-upgrade's full recursive tree returns `truncated:true` at 53,162 entries — neither was trusted). All classification is local blob-SHA comparison of those trees. No local clone was used.

## HEADLINE

- **#166 is NOT superseded and NOT unmergeable in any real sense.** Of its live diff of **20,571 files / 2,380 MB, 20,549 files (99.9%, 2,379.5 MB) exist NOWHERE else** — not on main, not on web-upgrade. Only 6 files are already on main, 0 are on web-upgrade-only.
- **The entire conflict is ONE 777-byte README** (`docs/evidence/vm-sweep-2026-11-22-round2/README.md`, both-added, different content). There are zero both-modified conflicts, zero file-vs-directory conflicts, and the 15 other modified files apply cleanly (main never touched them since the merge-base).
- **The PR's displayed numbers are stale** (22,090 files / 224 commits / +13.1M lines were computed against the Nov-19 base). The live diff vs the true merge-base (Nov 21) is 20,571 files / 123 commits. The +13.1M lines are dominated by pretty-printed moveset JSONs — and ~7M of those lines already landed on main via the Nov 19–21 sweeps; the 1.43 GB of minified preview JSONs contribute ~0 lines.
- **Recommendation: (d) MERGE AS-IS via a manual Data-API merge commit** with the single README hand-resolved to the union of both versions (details + fallback in §5). Do not close, do not rebase, do not split. Merge it LAST, after the remaining arcade-side landings (handoff-docs phase, B2/Lane-A follow-ups) are in, so they ride along instead of needing their own PRs to main.

## 1. Current state (verified via API 2026-11-24 ~02:2x EST)

| Field | Value |
|---|---|
| Number / state | #166, **open**, not a draft |
| Title | "Universal console: VPW2 Complete default + Plus V3 fix + cheats" |
| Opened by / when | mhvnsnt, 2026-11-20T15:06:08Z |
| Last updated | 2026-11-24T05:37:58Z (the #544 merge into arcade) |
| Head | `muse/wrestling-arcade` @ `4c182554f5ffb3b3e4d71ee69fd4951bbf1d4ad3` (= current arcade head) |
| Base | `main` — PR object caches base SHA `e3f2d4b0…` (main's head at PR creation, 2026-11-19T19:47Z, "Merge PR #109"); current main head is `435ef503c7` |
| Mergeable | `false`, `mergeable_state: dirty` |
| Displayed counts (STALE) | 224 commits, 22,090 changed files, +13,118,847 / −67 |
| **Live counts (compare API)** | **123 commits ahead, 1,371 behind, status diverged**; merge-base `e8ba2804ca79…` (2026-11-21T14:24:06Z, "Sweep: godwithin follow-up"); **live diff = 20,571 files** (20,555 added, 16 modified, 0 deleted) |
| Body | Describes the ORIGINAL 4-file console batch (games.json / play.html / cheats / README) and says "Do not merge — Mars reviews first." — stale; the branch has since become the arcade landing branch holding all of rounds 2+3. Head commit named in the body (`8ec5300240…`) is long superseded. |

**Why the displayed counts are stale:** the PR object's counters were computed against the Nov-19 base. A fresh diff of that old base vs the current arcade head gives 22,132 files (≈ the displayed 22,090; the 42-file gap is likely the counters being computed at a slightly earlier head). Between Nov 19 and Nov 21 the merge-base advanced: **1,561 files** of the old diff reached main via the Nov 19–21 sweeps (docs/godwithin-sources 993, docs/moveset-fill 243, moveset-creator/app 205, unreal/Source 33, arcade/research 24, …) and are no longer in the live diff. The live diff (20,571) is the only number that matters for the merge decision.

## 2. What's in it

### 2.1 Diff vs the true merge-base (20,571 files, 2,380 MB)

| Top-level dir | Added | Modified | Bytes | What it is |
|---|---|---|---|---|
| moveset-creator/ | 14,766 | 12 | ~1,180 MB | VPW2 renders 9,933 (#525), KoC2 renders 2,946 (#503), app 1,051+11 (#499 + earlier), variants 465 (#500), shots 242, archive/refs/sources |
| arcade/ | 5,019 | 4 | ~1,190 MB | moveset previews 4,831 (#520), emulatorjs 157+1, research 23, covers/cheats/guides |
| tools/ | 380 | 0 | ~52 MB | preview-clips tooling (#544) |
| ts-spaces/ | 242 | 0 | ~5 MB | spaces content (#541) |
| space-versions/ | 80 | 0 | ~0.5 MB | space versions (#541) |
| docs/ | 65 | 0 | ~0.5 MB | sweep-staging 30 (#533), evidence 20, handoff docs |
| voices/ | 3 | 0 | ~0 MB | voices (#541) |
| **Total** | **20,555** | **16** | **2,380 MB** | 0 deletions |

**Round-2/3 arcade merges reconcile exactly** (counts from HANDOFF.md + LANDING-LOG.md): #525 VPW2 9,933 = vpw2-renders 9,933 ✓; #520 moveset 4,831 = arcade/moveset 4,831 ✓; #503 KoC2 2,946 = koc2-renders 2,946 ✓; #500 variants 465 = variants 465 ✓; #544 tools 380 = tools/preview-clips 380 ✓; #541 spaces 325 = ts-spaces 242 + space-versions 80 + voices 3 ✓; #533 sweep-staging 30 = docs/sweep-staging 30 ✓. The round-2/3 arcade PRs (#496/#499/#500/#503/#508/#520/#525, #526/#527/#532/#533, #538/#541/#544) total 19,500 files; the remaining 1,071 files are pre-round-2 arcade content (original console batch, emulatorjs cores, earlier creator-app work, research, covers). **Every round-2/3 arcade merge is inside #166's diff — #166 is the vehicle that carries all of it to main.**

### 2.2 By type (added files)

| Ext | Files | Bytes | Notes |
|---|---|---|---|
| .json | 6,231 | 1,604 MB | 1,433 MB is minified single-line preview JSON (#520); the rest is pretty-printed moveset data |
| .png | 6,643 | 247 MB | renders, screenshots |
| .data | 141 | 233 MB | EmulatorJS wasm cores (binary) |
| .glb | 528 | 226 MB | arena/character GLBs |
| .jpg | 854 | 11 MB | renders |
| .obj | 2,568 | 8 MB | VPW2 model geometry (text) |
| .bin | 251 | 14 MB | KoC2 binaries |
| .00 | 427 | 10 MB | base64-split headshots (.jpg.b64.00) |
| .vc | 2,470 | 0.6 MB | VPW2 model data (text) |
| .py/.js/.md/.html/.txt/.log/.mtl | ~270 | ~6 MB | code + docs |
| .pyc | 8 | 0.1 MB | stray bytecode (cosmetic; could be dropped in a cleanup, not a merge blocker) |

Largest single file: 14.1 MB (`moveset-creator/app/arena/glb/arena2k26.glb`). **No file over 50 MB; nothing near GitHub's 100 MB limit.** Secrets-name scan over all diff paths (`.env`, credentials, secret, `.pem`, `.key`, `id_rsa`, token): **0 hits**.

### 2.3 Top 30 files by size (all ARCADE-ONLY)

| # | Size | Path |
|---|---|---|
| 1 | 14,067,680 | moveset-creator/app/arena/glb/arena2k26.glb |
| 2 | 10,873,836 | arcade/emulatorjs/data/cores/ppsspp-assets.zip |
| 3 | 8,273,551 | arcade/emulatorjs/data/cores/fbneo-wasm.data |
| 4 | 8,272,960 | arcade/emulatorjs/data/cores/fbneo-legacy-wasm.data |
| 5 | 8,183,085 | arcade/emulatorjs/data/cores/fbneo-thread-legacy-wasm.data |
| 6 | 8,182,154 | arcade/emulatorjs/data/cores/fbneo-thread-wasm.data |
| 7 | 7,894,348 | moveset-creator/app/arena/glb/arstadium00029.glb |
| 8 | 5,391,355 | arcade/emulatorjs/data/cores/mame2003_plus-wasm.data |
| 9 | 5,388,568 | arcade/emulatorjs/data/cores/mame2003_plus-legacy-wasm.data |
| 10 | 5,302,802 | arcade/emulatorjs/data/cores/mame2003_plus-thread-legacy-wasm.data |
| 11 | 5,300,486 | arcade/emulatorjs/data/cores/mame2003_plus-thread-wasm.data |
| 12 | 5,230,920 | moveset-creator/sources/decode/CharMoveSetDataTable.jsfb |
| 13 | 5,031,434 | arcade/emulatorjs/data/cores/mame2003-wasm.data |
| 14 | 5,030,690 | arcade/emulatorjs/data/cores/mame2003-legacy-wasm.data |
| 15 | 4,955,024 | arcade/emulatorjs/data/cores/mame2003-thread-wasm.data |
| 16 | 4,954,461 | arcade/emulatorjs/data/cores/mame2003-thread-legacy-wasm.data |
| 17 | 4,581,537 | arcade/emulatorjs/data/cores/ppsspp-thread-wasm.data |
| 18 | 4,181,684 | arcade/emulatorjs/data/cores/puae-thread-wasm.data |
| 19 | 4,171,684 | arcade/emulatorjs/data/cores/puae-thread-legacy-wasm.data |
| 20 | 4,140,232 | arcade/emulatorjs/data/cores/puae-wasm.data |
| 21 | 4,138,844 | arcade/emulatorjs/data/cores/puae-legacy-wasm.data |
| 22 | 3,625,064 | moveset-creator/app/arena/glb/arfloor00062.glb |
| 23 | 3,599,996 | arcade/emulatorjs/data/cores/same_cdi-thread-legacy-wasm.data |
| 24 | 3,492,136 | ts-spaces/forge3d-vs-tripo3d/audits/2026-11-18T16-49-03Z-199870754/screenshot-full.png |
| 25 | 3,485,046 | arcade/emulatorjs/data/cores/same_cdi-legacy-wasm.data |
| 26 | 3,479,780 | ts-spaces/forge3d-vs-tripo3d/audits/2026-11-18T16-03-38Z-176789020/screenshot-full.png |
| 27 | 2,978,416 | moveset-creator/app/arena/glb/barricade2k26.glb |
| 28 | 2,918,800 | arcade/moveset/data/previews/koc2_bow_entry.json |
| 29 | 2,794,284 | arcade/moveset/data/previews/koc2_koc2_hands_on_hips.json |
| 30 | 2,731,208 | moveset-creator/app/arena/glb/ring2k26_cloth.glb |

### 2.4 What the +13.1M lines are (sampled, not guessed)

Blob samples fetched raw and line-counted (11 samples):

- **The 1.43 GB of preview JSONs contribute ~0 lines** — they are minified single-line JSON (top 3 files: 2.9 MB / 0 lines each). Byte size ≠ line count here.
- **~7M of the 13.1M lines already landed on main** and are NOT in the live diff: the pooled-library JSONs (`docs/moveset-fill/pooled_library/*.json`, pretty-printed at ~26 B/line; 157.2 MB ≈ 6.0M lines) plus godwithin-sources Pascal/BlitzBasic (`.pas` 11.6 MB ≈ 350k, `.bb` 25.1 MB ≈ 520k). These are inside the PR's stale +13.1M counter only.
- **The live diff's lines (~6–7M) are dominated by:** variants moveset JSONs (116.2 MB pretty-printed @ ~26 B/line ≈ 4.5M lines — e.g. `moveset-creator/variants/movesets-run4/movesets/koji_kanemoto.json`, 658,800 B / 25,242 lines), preview-clips maps (51.6 MB; `tools/preview-clips/maps/k26-equivalence.json` 1,908,180 B / 57,739 lines ≈ 1.5M), VPW2 `.obj` geometry (8.2 MB @ ~23 B/line ≈ 355k), `.vc` (~50k), base64 `.00` splits (~125k), code/docs (~200k).
- Reconciliation: ~7.3M (already-landed) + ~6.7M (live) ≈ 14M vs the displayed 13,118,847 — within sampling error. **The +13.1M is real text (pretty-printed JSON + source), not an artifact — but over half of it is already on main, and the live merge adds roughly 6–7M lines, nearly all of it the variants moveset library.**

## 3. What's already landed elsewhere

Classification of all 20,571 diff files by blob SHA vs current main (`435ef503c7`) and web-upgrade (`d572784cff`):

| Class | Files | Bytes | Meaning |
|---|---|---|---|
| **ARCADE-ONLY** | **20,549** | **2,379.5 MB** | On no other branch — genuinely unlanded |
| CLEAN-APPLY | 15 | 0.4 MB | Modified on arcade; main untouched since merge-base — git auto-merges |
| ALREADY-ON-MAIN | 6 | 0.1 MB | Same blob SHA already on main (no-op at merge) |
| CONFLICTING | 1 | 777 B | Same path, different blob on main (see §4) |
| ON-WEB-UPGRADE-ONLY | **0** | 0 | Nothing in #166's diff is waiting on web-upgrade |
| WEBUP-DIFFERS | 0 | 0 | No file where web-upgrade holds a different version |
| **Total** | **20,571** | **2,380.0 MB** | |

Key structural facts:
- **Web-upgrade is byte-identical to main for the two biggest dirs**: `arcade/` tree `a0418e72ab9c` and `moveset-creator/` tree `592ffc3abce7` are the SAME SHA on main and web-upgrade. Web-upgrade's `docs/` (18,314 blobs vs main's 17,550) and `tools/` (2,049 vs 1,839) differ, but **none** of web-upgrade's extra files share a path with #166's diff. Consequence: **the sweep's final web-upgrade→main merge lands ZERO of #166's content, and #166's merge lands zero of web-upgrade's — the two merges are fully independent and can go in either order.**
- Main's `arcade/` has only 53 blobs (the old console) vs the arcade branch's 5,000+; main's `moveset-creator/` has 737 blobs vs 15,000+. Main has NO `ts-spaces/`, `space-versions/`, or `voices/` at all.
- **ALREADY-ON-MAIN (6 files, all moveset-creator/):** `MEASURED_GEOMETRY.md`, `MEASURED_GEOMETRY_V8.md`, `WORKLOG.md` (modified), `make_sbs8.py`, `shot8.js`, `shots/v8-measure.json` — landed on main via Bannon-side work with identical bytes.
- **CLEAN-APPLY (15 files):** `arcade/README.md`, `arcade/emulatorjs/VERSION.md`, `arcade/games.json`, `arcade/play-ps2.html`, `moveset-creator/app/app.js`, `app/data/roster.json`, 7 wrestler JSONs (akira, d-lo-brown, great-muta, jamal, keiji-mutoh, shinsuke-nakamura, vader), `app/index.html`, `app/styles.css`. Main's copy of each is byte-identical to the merge-base — no main-side change to collide with.
- Cross-check vs HANDOFF.md/LANDING-LOG.md: all round-2/3 **arcade**-base merges (#496/#499/#500/#503/#508/#520/#525, #526/#527/#532/#533, #538/#541/#544) are inside #166's diff (see §2.1 exact reconciliations); all round-2/3 **web-upgrade**-base PRs (#490/#491/#493/#495/#507/#509/#515, #528/#529/#535/#539/#545) are outside it — consistent with ON-WEB-UPGRADE-ONLY = 0.

## 4. The conflicts

**Exactly one file conflicts: `docs/evidence/vm-sweep-2026-11-22-round2/README.md`** (both-added, different blob). That single file is the entire reason `mergeable_state` is `dirty`.

- **Arcade version** (771 B, blob `d237a79d…`): "VM sweep round 2 — arcade verify-harness evidence (Lane C)". Documents `preview-clips-harness/` (4,831-clip preview-bank verify) and `v91-verify/` (creator v9.1 verify). Full text saved as `conflict-readme-arcade.md`.
- **Main version** (3,353 B, blob `44f573a4…`): "VM sweep round 2 — finished-lane harness evidence (Lane C)". Documents seven OTHER subdirs (`movement-probe/`, `showcase-match/`, `model-deform-fix/`, `v3-deploy/`, `physics-reconcile/`, `scale-probe/`, `skinning-harness/`) plus "Also in this PR" and "Held on the VM" sections. Full text saved as `conflict-readme-main.md`.
- **Why it happened:** two Disk Cleanup Lane C re-runs (arcade side + Bannon side) landed different harness sets into the same new directory on 2026-11-22, each writing its own README. **Neither version is a subset of the other.**
- **The subdirectories do NOT overlap** (arcade: `preview-clips-harness/`, `v91-verify/`; main: the 7 listed above), so the merge unions the directory contents cleanly — only the README needs a hand resolution.
- **Correct resolution: the UNION text** — main's version (title adjusted to cover both) + arcade's two sections (`preview-clips-harness/`, `v91-verify/`) added under "What's here". No content is dropped either way.
- **Everything else is clean:** 0 both-modified files (all 15 modified files are untouched on main since the merge-base), 0 file-vs-directory conflicts (checked all diff paths + all arcade tree entries under the touched dirs against main), 0 modify/delete conflicts (0 deletions in the diff; all 16 modified files exist on main).

## 5. Recommended plan: (d) MERGE AS-IS via a manual Data-API merge commit

### Why not the other options
- **(b) CLOSE — refuted by the evidence.** 20,549/20,571 files (99.9%) exist nowhere else. Closing strands the entire round-2/3 arcade landing (VPW2 + KoC2 renders, the 4,831-clip moveset bank, the creator app, spaces, tools). Only 6 files are already on main.
- **(c) REBASE — unnecessary and forbidden.** The branch is 1,371 commits behind main, but the actual content conflict is one 777-byte README. Rebasing would replay 123 commits (including 15+ merged PRs) and rewrite all that history for zero content benefit — and the standing rules forbid rebase/force-push. A merge commit handles this cleanly.
- **(a) SPLIT — wasteful.** The content decomposes cleanly (VPW2 9,933; moveset 4,831; KoC2 2,946; app ~1,062; variants 465; tools 380; spaces 325; docs 65; emulatorjs 158; …), but splitting means re-creating ~20,549 tree entries across ~8–10 new Data-API PRs — thousands of API calls over multiple rate windows, days of lane time — to land content that is already on a branch one merge away. Splitting is justified by merge risk or reviewability; the merge risk here is one trivial README, and the content was already reviewed + verified PR-by-PR when it merged into arcade.

### Recommended mechanics (manual merge commit, established pattern)
GitHub's merge API will refuse while `mergeable=false`, and changing the arcade side's README to anything but main's exact blob does NOT clear a both-added conflict — so the clean path is the sweep's established manual merge (`api_merge.py` pattern):
1. Build the merged tree: main's tree + #166's diff (20,549 ARCADE-ONLY files added, 15 CLEAN-APPLY files take arcade's version, 6 ALREADY-ON-MAIN no-ops). Most additions are whole new subtrees — reuse arcade's subtree SHAs wholesale (e.g. `moveset-creator/vpw2-renders/` is one subtree entry); only 4 top-level subtrees (`arcade/`, `docs/`, `moveset-creator/`, `tools/`) need merging, 3 (`ts-spaces/`, `space-versions/`, `voices/`) are pure additions.
2. Create the union README blob (main's text + arcade's two sections) and place it at `docs/evidence/vm-sweep-2026-11-22-round2/README.md`.
3. Create a merge commit with parents (current main head, arcade head `4c182554f5`), update `main`, verify the merged tree blob-by-blob against this scope's classification (the manifest is the expected set), then close #166 as merged.
4. **Fallback if the coordinator prefers standard tooling:** PR into arcade setting the README to main's exact blob (temporarily drops arcade's two sections) → #166 becomes mergeable → merge via the API → immediate 1-file follow-up PR to main restoring the two arcade sections. Same end state, more moving parts, brief content loss in between — the manual merge is one step with no loss.

### Effort estimate
- **API calls:** ~100–300 (tree construction reuses existing subtree SHAs; verification is subtree fetches + blob checks against the manifest — no per-file calls needed beyond the README blob). Well within one rate window.
- **PRs:** 0 new PRs (manual merge) or 2 tiny PRs (fallback path).
- **Risks:** low. The merge is 99.9% additive; the single conflict is a doc with an obvious union resolution. Main grows by **2.38 GB / ~6–7M lines** — the sweep should expect the repo size jump (deploy/checkout weight), but nothing in the diff is near GitHub's file-size limit and the secrets scan is clean. Standard risk: re-check both heads at merge time (main moves every ~20 min; arcade moves when lanes land).

### What must happen FIRST / sequencing
- **Nothing blocks the merge** — the sweep's final web-upgrade→main merge is independent (zero path/blob overlap) and can go before or after #166.
- **But #166 should merge LAST among arcade-side work:** the handoff-docs phase still plans to land fresh docs onto `muse/wrestling-arcade`, and the B2 retargeter / Lane A follow-ups may land clips on arcade too. Anything that lands on arcade before the merge rides along in #166 for free; anything after needs its own PR to main. So: finish arcade-side landing first, then merge #166 once.
- **Stale-body note:** the PR body says "Do not merge — Mars reviews first" (Nov 20, when #166 was a 4-file console PR). That predates Mars's land-everything order and the branch's transformation into the arcade landing branch — the parent/coordinator should treat it as superseded by the land-everything order, and the merge commit message should say so.

## Appendix — method, files, reproducibility

- API calls used: ~41 (PR + compare + 2 commits + 10 tree fetches + 15 blob fetches + rate checks). All tree fetches verified `truncated:false` except web-upgrade full-tree (`truncated:true`, discarded) and main full-tree (HTTP 500, replaced by 4 subtree fetches).
- Workdir files: `SCOPE-166.md` (this file), `manifest.tsv` (20,571 rows: path, size, kind, class, notes), `classification.json`, `diffset.json`, `pr166-state.json`, `compare-summary.json`, `tree-{arcade,mergebase,oldbase,main-root,main-*,webup-root,webup-*}.json`, `conflict-readme-{arcade,main}.md`, `pr166.py`, `fetch_trees.py`, `diffset.py`, `classify.py`.
- Caveat: line counts in §2.4 are sample-based extrapolations (11 blobs counted exactly; group totals estimated from bytes ÷ sampled bytes/line). The file/byte/blob classifications are exact (full-tree comparison, no sampling).
