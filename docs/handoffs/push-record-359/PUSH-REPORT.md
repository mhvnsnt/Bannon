# Push Report — Arcade-Side Handoffs (2026-11-22)

**Status at last update (2026-11-22 ~11:50 EST): ALL 4 BATCHES PUSHED +
VERIFIED ON ORIGIN (842/842 blob SHAs OK). PR creation pending on one
approval card.** Branch `muse/creator-renders-switcher` exists at head
`78a24f83` (4 commits). Nothing has been merged (merging is the
Bannon-side merge coordinator's job).

## What landed on origin

| Batch | Commit | Files | Verification |
|---|---|---|---|
| text (app.js v10, index.html, priority JSON, decode scripts, RENDERS.md) | `97bbb51bc472dd35790117f48eebaa91de640773` | 6 | 6/6 blob SHAs OK (recovered after the driver exec was stopped mid-run — the push had landed anyway) |
| img-1 (portraits + headshots, part 1/3) | `be1820029c267dcbfb6f3288a34f2fdad6bb0a49` | 302 | 302/302 blob SHAs OK (recovered — one of two session-timeout execs had run the push anyway) |
| img-2 (part 2/3) | `2000dad49a4d162b0645c11068fe3134ee08a292` | 304 | 304/304 blob SHAs OK |
| img-3 (part 3/3) | `78a24f83fb75f5952c3ea0c6e64277c30d9c23ba` | 230 | 230/230 blob SHAs OK |

Branch: `muse/creator-renders-switcher`, off `muse/creator-v91-fixes` @
`a03bf3ea`, head `78a24f83`. Sync records:
`push-staging.muse-github-snapshot-sync.json`; state `push-state.json`;
log `push-progress.log`.

**PR:** the `create_pull_request` call (base `muse/wrestling-arcade`,
head `muse/creator-renders-switcher`, title "Creator renders (418) +
2K26-first switcher (live v10)") timed out at dispatch while its
approval card waited (requested 2026-11-22 11:46 EST,
`connector-attempt-a1284bb2…`). **If the card is approved, the PR is
created — check the branch's open PRs before re-firing. If the card
expires, re-run the create_pull_request call with the same title/body
(the body text is in the lane's command history; the key points are all
in this report). Do NOT merge — the merge coordinator owns that.**

**Branch-card history:** the first `create_branch` card (requested
10:49 EST) expired unanswered after ~30 min (branch still 404; the
permissions history was unavailable so expiry vs denial could not be
distinguished). A re-fire at ~11:24 EST was approved within ~40 s and
the branch was created. The text-batch driver exec was stopped by the
runtime ("completion could not be verified") but the push had landed;
the driver was then run one batch at a time in the foreground, which
worked.

## What is staged (ready to push)

**Target branch:** `muse/creator-renders-switcher`, off
`muse/creator-v91-fixes` @ `a03bf3ea8c937d0d70cd98a9b92f2478835f09b8`
(the v9.1 head; the PR will follow the #270/#272 stacked pattern with
base `muse/wrestling-arcade` @ `798f3ef1`).

**Contents** (repo-relative under `moveset-creator/app/` — note: the
creator repo path is `moveset-creator/app/`, NOT `arcade/moveset`, which
does not exist in the repo):

| File(s) | Size | Note |
|---|---|---|
| `app.js` | 174,258 B, md5 `ce047da8a0d8340f504da4f319068d34` | Live switcher version (v10) |
| `index.html` | 4,326 B, md5 `56bfaf0dcf3fce68324a226e7667cac8` | Only change vs repo: `app.js?v=9` → `?v=10` |
| `data/moveset_priority_209.json` | 34,047 B, md5 `ad0431537e373f51dfebd6eb99d4dd28` | NEW — the 2K26-first switcher data |
| `portraits/*.jpg.b64.00` + `.manifest.json` | 209 × 2 | Base64 chunks + SHA-256 manifests |
| `headshots/*.jpg.b64.00` + `.manifest.json` | 209 × 2 | Base64 chunks + SHA-256 manifests |
| `portraits/decode-all.py`, `headshots/decode-all.py` | ~1.5 KB each | Rebuilds + SHA-verifies the JPGs |
| `RENDERS.md` | ~1.9 KB | Explains the chunking + decode step |

**The image set is the LIVE set, reconstructed from the deploy sources:**
the switcher workdir's pre-color set (copied from the VM 2026-11-21
21:02, after the renders deploy) + the 111 KoC2-only full-color overlays
from `creator-koc2-renders/portraits_color/` + `headshots_color/`, per
`deploy_111.json` (`koc2_only_111`). Verified: 209/209 each side; all 222
overlaid files differ from the gray originals; the 44 overlap files are
untouched (still VPW2 versions). Combined md5 of the live set (VM form):
`1a85988493a98ef6ad40be8d101e6c99`.

**Why chunked:** the GitHub connector cannot push binaries
(`create_or_update_file` double-base64-encodes; there is no blob API in
the MCP catalog; git CLI in a fresh clone is blocked by the execution-risk
flag). The chunk pattern is the proven one from the sweep-binary-retry
lane (per-file `.b64.00` + `.manifest.json`, `decode-all.py` rebuilds +
SHA-verifies). Each JPG is one chunk (files are ~12 KB).

**Batches** (each ≤ ~2.5 MB escaped — the snapshot-push transport 413s
above ~3.5 MB):

| Batch | Files | Bytes | Paths file |
|---|---|---|---|
| text | 6 | 216,999 | `batch-text.paths` |
| img-1 | 302 | 2,494,651 | `batch-img-1.paths` |
| img-2 | 304 | 2,491,335 | `batch-img-2.paths` |
| img-3 | 230 | 1,784,598 | `batch-img-3.paths` |

**Staging locations (all under `~/workspace/arcade-handoffs-2026-11-22/`):**
`live-images/` (the reconstructed live JPG set), `push-staging/`
(chunked + text files, repo layout), `batch-*.paths` (NUL-delimited),
`stage_push.py` (the staging script), `stage-report.json` (counts, sizes,
md5s), `push_driver.py` (the push driver — adapted from the retry lane's
`retry_driver.py`; pushes all 4 batches in order, verifies head advance +
every blob SHA per batch, writes the sync record + `push-state.json` /
`push-progress.log`), `chunk.py`, `decode-all.py` (copies of the retry
lane's tools).

## What is blocked and why

### 1. The PR — PENDING on the create_pull_request approval card
**Approval card requested 2026-11-22 11:46 EST**
(`connector-attempt-a1284bb2bb3fbd58ce4a20348a04f6de366eb4bfd31ddfa16f16e18721e05a32`):
"open a GitHub pull request for the staged Arcade-Side Handoffs + Push
Pass changes." The `create_pull_request` call timed out at dispatch
(180 s) while the card waited. **Check whether the PR exists before
re-firing** (a timed-out exec sometimes ran anyway) — list open PRs and
look for head `muse/creator-renders-switcher`. If the card expires,
re-run `create_pull_request` with base `muse/wrestling-arcade`, head
`muse/creator-renders-switcher`, title "Creator renders (418) +
2K26-first switcher (live v10)", body covering: the 418 chunked images
+ decode scripts, app.js `ce047da8`, index.html `?v=10`,
`moveset_priority_209.json`, the `styles.css` exclusion note below, the
VM cross-check caveat, and the 4 commit SHAs. **Do NOT merge** — the
merge coordinator owns that.

### 2. `styles.css` — DELIBERATELY EXCLUDED from the push
The live file (30,825 B) carries a STALE `.np-init` comment ("no usable
headshots exist for the roster yet"); the repo version at `a03bf3ea`
(30,779 B) already has the v9.1 fix ("Headshots now exist for all 209").
Pushing the live copy would REGRESS the v9.1 fix. The repo copy is
correct; the only divergence is that one comment (cosmetic). The next
styles.css deploy should take the repo version. No action needed.

### 3. Move-variants push — BLOCKED on Mars (3 approval cards, needs him watching)
Staged in `~/workspace/moveset-variants/` (post-pin totals 55,438 /
68,306 / 34,924). Per the task brief, do NOT attempt unprompted. Resume
from `~/workspace/moveset-creator-features/VARIANTS-PUSH-STATUS.md`.

### 4. Ring GLBs (~22 MB, 4 files) — BLOCKED on the execution-risk flag + Mars's go-ahead
The fresh clone `~/workspace/bannon-creator-ring/` tripped the flag; the
ring PR also needs Mars's visual confirmation. Do not push through the
flag. See handoff 01.

### 5. KoC2 full-color GLBs (62 MB, 155 files) — connector-infeasible
Would be ~28 push-files batches; needs the git-CLI route (flag-blocked
in fresh clones). Not attempted. See handoff 02.

### 6. Preview clips (1.4 GB) — connector-infeasible
Not pushable via the connector at any sane batch size. Not attempted.
See handoff 03.

## Caveats

- **VM cross-check unconfirmed (SSH outage):** the SSH path to the VM
  was unreachable during this pass (banner-exchange timeout, twice,
  2026-11-22 ~10:40 EST; an earlier attempt hung ~25 min with no
  output). The image set was therefore verified against the DEPLOY
  SOURCES (see above), not against the live VM files. Before merging,
  the coordinator should re-run the VM check once SSH recovers:
  `cd /var/www/arcade/moveset && find portraits headshots -type f |
  sort | xargs md5sum | md5sum` — it should print
  `1a85988493a98ef6ad40be8d101e6c99`, and `md5sum app.js` should print
  `ce047da8a0d8340f504da4f319068d34`.
- **Direct HTTP to the VM is blocked** (curl returns 000) — SSH is the
  only VM path from this sandbox.
- **PR #272 verified** via GitHub API during this pass (open, head
  `a03bf3ea`, base `muse/wrestling-arcade`, 6 files, 3 commits,
  mergeable_state `unstable`). **PR #288 verified MERGED.** **PR #263
  verified closed-unmerged.** These corrections are already applied to
  handoff docs 01 and 04.
