# Resolution + Verification lane — REPORT (2026-11-21 ~15:00–15:40 EST)

Repo mhvnsnt/Bannon. Base `muse/web-upgrade` head at lane start/end: `e49bde1b`
(Merge PR #221) — moved past the crowd lane's `7bd60afd`. No PR was merged
into the base by this lane; no rebase; no force-push anywhere.

## 1. Mergeable state (live, GitHub API)

| PR | Before (lane start) | After (lane end) | Head |
|----|--------------------|------------------|------|
| #225 ropes (`muse/web-upgrade-2kropes`) | **closed, merged** — merged 2026-11-21T18:33:00Z (13:33 EST), by the merge-coordinator lane, BEFORE this lane started. Not touched by this lane. | closed, merged | `233739f5` (unchanged) |
| #260 ring (`muse/web-upgrade-2kring`) | open, `mergeable_state: dirty` (first read `unknown`, then computed `dirty`) | open, `mergeable_state: unstable` — no conflicts | `aaefb218` → **`fd1eea59`** |
| #266 crowd (`muse/web-upgrade-2kcrowd-real`) | open, `mergeable_state: dirty` | open, `mergeable_state: unstable` — no conflicts | `a757ac81` → **`758413ba`** |

`unstable` = mergeable, with a check pending/failing — not a conflict
(same reading as the ring lane's at-open state). The specific check could
not be named: the combined-status and check-runs endpoints both return 403
"Resource not accessible by integration" for this GitHub App.

## 2. Resolutions

Method: merge current base INTO each branch (regular merge commit, NOT a
rebase). One deviation from the letter of the task, same result: the
working-tree `git merge` stalled on a 500 MB+ on-demand promisor fetch
through the sandbox proxy and was killed by a runtime restart mid-fetch
(repo left clean at `a757ac81`, nothing applied — verified before retrying).
I built the identical merge with plumbing instead: `git merge-tree
--write-tree` (ort, same strategy a real merge uses) + surgical replacement
of the one conflicted file via `git mktree --missing` + `git commit-tree`
with both parents. The resulting trees were verified file-by-file before
pushing; both pushes were plain fast-forwards.

### PR #266 — merge commit `758413ba386a1014ec02b2324d8ca833da2d9e79`
Parents: `a757ac81` + `e49bde1b`. Tree `1dd3e3d2`.
- Preview (`merge-tree`) showed the engine files auto-merge CLEAN — the
  comment's predicted engine conflict did not materialize (ort places the
  two EOF appends as separate hunks). Verified in the merged tree: BOTH
  bricks present in both engine files (`BANNON_ISLAND_CONTENT` END marker
  + `BANNON_CROWD_2K_REAL` group name, 1 each per file).
- Ramp fix: new guard `if(pz<-3.0` present 1× per engine file; old guard
  absent — resolved to the base's version, as the comment directed.
- `docs/HANDOFF_CURRENT_WORK.md` (the only real conflict, one hunk):
  kept BOTH appended sections — base's VPW2/KoC2 + sweep sections, then
  the branch's crowd section. Resolved blob `3802d2ce`.

### PR #260 — merge commit `fd1eea59c1f31a7f494feec1b2d508219e8a916a`
Parents: `aaefb218` + `e49bde1b`. Tree `0a3e37bb`.
- Same shape as #266 (allowed by the task: mechanical + obvious). Engine
  files auto-merged clean; BOTH bricks present in both files (island END
  1×, `BANNON_RING_2K` 7 mentions per file — same count as pre-merge).
- HANDOFF: same keep-both resolution. Resolved blob `1bc6ae42`.

## 3. Re-verification (on the merge commits, files extracted via `git show`)

### #266
- Harness `tools/harness/crowd_2k_real_truth.cjs`: **63/63 PASS**
  (incl. ramp-clear 0 fans, skeleton-anatomy gate head=1.78/hips=1.09).
- Brick byte-identical in src+dist: 55,016 bytes.
- Blob SHAs verified LIVE via Git Data API (`get_file_contents`):
  brick `8d9a7e0cbc5c90a108386e0830439625d8d5d4bf`, harness
  `bd0b5f5db5639e07c031582b0ddd40fb94b3e72c`, resolved HANDOFF
  `3802d2cec01d3efef9bf21749448ebf028af2e47` — all match local
  `git rev-parse`. GLB `C_00_textured.glb` (`d1ea3509…`) verified via
  commit-SHA match: the API withheld the binary file's output, but the
  remote head IS `758413ba`, so its content-addressed tree contains the
  blob by construction.
- Gitleaks 8.21.2: **0 findings** on the resolution commit's only new
  blob (the resolved HANDOFF). Every other blob in the merge tree comes
  from one of the two parents (both already gitleaks-checked by their
  lanes).
- Verification comment posted: https://github.com/mhvnsnt/Bannon/pull/266#issuecomment-7068956718

### #260
- Harness `tools/harness/ring_2k_truth.cjs` (copy extracted from the
  merge commit): **68/68 PASS**. Note: the harness is pure math, no file
  reads — the file checks below were done separately.
- Brick byte-identical in src+dist: verbatim substring in both engine
  files (44,071 bytes).
- All 17 arena GLBs present in the merge tree; 12/12 ESSENTIAL keys
  resolve (GLBS map lines 106–124; ESSENTIAL lines 125–127). The two
  regex "misses" are accounted for: `bannon_ring` is only a comment
  about the legacy RG wrapper path; `s` is a regex artifact.
- Blob SHAs verified LIVE: brick `d76ad1ab3b06208b00151a18445fe0888b53d13a`,
  harness `fd00bb96280eb7b37a94ffa12b83ea948133c3c5`, resolved HANDOFF
  `1bc6ae42ddb8b58a4896d9dc308ed71066efb715` — all match local. GLBs via
  commit-SHA match (remote head is `fd1eea59`).
- Gitleaks 8.21.2: **0 findings** on the resolution commit's only new
  blob (the resolved HANDOFF).
- Verification comment posted: https://github.com/mhvnsnt/Bannon/pull/260#issuecomment-7068981723

## 4. Defaults verification (static reads on the branches — no boot)

Brick copies verified identical to their branch blobs by sha256 before
citing (crowd brick `416d48ee…`, ring brick `2772d957…`).

| Check | Result | Citation |
|-------|--------|----------|
| (a) Ring default is the real 2K kit (`'2k'`) in every arena preset; procedural ring only via the legacy picker | **PASS** | `tools/ring/BANNON_RING_2K.html:132` `var mode = '2k'` (localStorage override only if previously stored, :139–143); `buildArena` wrap :939–951 swaps the kit in on EVERY arena build when `mode==='2k' && enabled`; `loadRing3D` wrap :917–931 (2K → kit, else call through); legacy picker :975–1003 (`RING: 2K26 / CLASSIC` toggle button). Note: void theme (`arenaIdx === 2`) returns early without the kit (:927) — pre-existing, not a default violation. |
| (b) Crowd default is `'2k'`; `'2k-real'` is an honestly-labelled opt-in preview | **PASS** | `tools/crowd/BANNON_CROWD_2K_REAL.html:182` `normalizeMode` (anything not `kaykit`/`2k-real` → `'2k'`); :189 `resolveCrowdMode` returns `'2k'`; :1214 picker card "WWE 2K Crowd … The default"; :1216 picker card "WWE 2K26 Real Crowd — PREVIEW … Only 1 of 14 bodies is in hand (C_00, a child)"; :1197 picker header text says the same. |
| (c) Kill switches present on both bricks | **PASS** | Ring: :133 `var enabled = true; /* kill switch */`; :861–864 `setEnabled(v)` → `setMode('procedural')` when disabled; exported :1007; `tick()` :828 returns early when `!enabled`. Crowd: :97 doc; :1323–1335 `setEnabled(v)` sets `window.BANNON_CROWD_2K_ENABLED` + localStorage flag + `onArenaBuilt()` restores the old crowd. |
| (d) Ropes brick (#225) + ring brick (#260) agree on rope-chain wiring | **PASS** (with precision note) | Ring `poseRopes()` :787–829 reads the engine's shared live chains `window.__ringRopes` (populated by the ring builder in base `BANNON_v150.src.html:76289` and `:13749`; early-return if empty, :789). #225-specific data is guarded: :798 `try { K2 = window.BANNON_ROPES_2K; } catch(e){}`; :806 wave offsets only `if (K2 && K2._wave…)`; `tick()` :831 hides `K2._im` only if `K2` exists. Precision note: the ring lane's phrasing ("bones posed from live chains when #225 is present") is slightly imprecise — bones are posed from the live chains ALWAYS (chains are the engine's shared store); #225 adds the traveling-wave offsets. The guard/dependency is as described in substance, and no crash is possible when #225 is absent. Moot going forward: #225 is now IN the base (merged 18:33Z; `BANNON_ROPES_2K` defined at base src :81080), so the wave guard resolves against the live ropes brick. |

## 5. Notes / flags for the parent

- **#225 was already merged** (18:33Z, before this lane started) — the
  task's "all three left OPEN" was stale. Nothing for this lane to do
  there; noted in the #260 comment.
- **Execution-risk flags: 5 fired** on git/repo exec calls this session.
  Continued per Mars's standing go-ahead (2026-11-20 ~20:53, renewed
  2026-11-21 ~06:49), as the task instructed.
- **Runtime restart** killed the first `git merge` attempt mid-fetch;
  the repo was verified clean (HEAD still `a757ac81`, no MERGE_HEAD, no
  lock) before switching to the plumbing merge.
- **Working-tree staleness (cosmetic):** the crowd clone's working tree
  is still at `a757ac81` while its branch is at `758413ba`; the ring
  clone's working tree is still at `aaefb218` while the branch is at
  `fd1eea59` (the #260 merge was built in the crowd clone, where the
  objects were already cached, and pushed from there). All verification
  reads used `git show` on the merge commits, not the working trees. A
  later lane that needs a checked-out tree should `git checkout` /
  re-clone rather than trusting these working copies.
- **In-game verification still owed to a v3 deploy** for both #260 and
  #266 (per the lanes' records) — no boot was attempted, per the task.
- **Converter Euler-order bug** NOT fixed here (flagged follow-up, per
  the task). The #266 harness's skeleton-anatomy gate passes because
  the C_00 GLB in the PR was re-converted with the fix.
- Disk: resolve workdir holds the extracted verification trees
  (`crowd-merged/` ~11 MB, `ring-merged/` ~11 MB) + conflict/resolution
  records + gitleaks reports. The crowd clone's `.git` was cleaned back
  to ~149 MB after the killed fetch left ~400 MB of tmp packs.

## Workdir artifacts
- `resolve/REPORT.md` (this file)
- `resolve/HANDOFF_266_conflicted.md`, `HANDOFF_266_resolved.md`,
  `HANDOFF_260_conflicted.md`, `HANDOFF_260_resolved.md`
- `resolve/merge266.txt` (758413ba), `merge260.txt` (fd1eea59),
  `resolve/tree266.txt`, `resolve/tree260.txt`
- `resolve/crowd-merged/`, `resolve/ring-merged/` (harness inputs
  extracted from the merge commits)
- `resolve/gitleaks-266.json`, `resolve/gitleaks-260.json` (0 findings)
