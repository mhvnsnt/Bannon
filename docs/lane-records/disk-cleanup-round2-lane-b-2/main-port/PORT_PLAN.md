# MAIN → WEB-UPGRADE PORT — PLAN

**Ordered by Mars 2026-11-21 ~19:00.** Coordinator workdir: `~/workspace/bannon-main-port/`.
**Snapshot:** 2026-11-21 ~19:10 EST. `main` head `a27baf73`, `muse/web-upgrade` head
`e8e42a7a` (moves as the merge coordinator works — lanes MUST re-check the head at
start), merge base `d47ebc26`. Web-upgrade is 51 ahead / 268 behind main.

## The key finding — the port is 3,728 files, not 17,767

A 3-way tree diff (base `d47ebc26` vs `main` `a27baf73` vs web-upgrade `e8e42a7a`,
all via the GitHub API, no local clone) shows:

| Class | Count | Meaning |
|---|---|---|
| SAME | 24,031 | Identical on both branches — nothing to do |
| ADD (main-only, all new since base) | 3,616 | Pure additions — no conflicts possible |
| MOD clean (main changed, web-upgrade didn't) | 110 | Take main's version |
| MOD conflict (BOTH changed) | **2** | `BANNON_v150.html`, `BANNON_v150.src.html` — the engine; needs a real 3-way merge |
| MOD web-upgrade-only | 8 | Nothing to port |
| DEL (web-upgrade-only files) | 3,619 | All added BY web-upgrade; **main deleted NOTHING** |

**Port surface = 3,728 files.** Most of #238's 17,767 files were already on
web-upgrade via #220's integration. Evidence: `tree-main.json`, `tree-webupgrade.json`,
`tree-base.json`, `PORT_SURFACE.json` in this workdir.

## The 37 stranded PRs — verdicts

Full inventory: `prs-37.json`. Per-PR file lists: `pr-files.json` + `pr-files/<n>.json`.

- **NO PORT NEEDED (already on web-upgrade, verified by tree diff):**
  - #108 CI workflows (9/9 files already on web-upgrade)
  - #141 A1 2K19 arenas (38/38 files already on web-upgrade)
- **PORT (all other 35):** see lane assignments below. #149 is 16/17 (1 file already
  on web-upgrade); #245 is 300/554 (254 already on web-upgrade — the folded-in PRs).
- **NOT in the 37 (open PRs, merge coordinator owns — do NOT port here):**
  #198 redundant via #220, #177 superseded by #266, #121 likely redundant (verify
  before any merge — coordinator's call).

## Lane assignments (exact, verified: union = 3,728, pairwise disjoint, nothing missing)

File lists: `lane-files/<lane>.json`. Every lane: branch from CURRENT web-upgrade
head (re-check at start), PR vs `muse/web-upgrade`, via the Git Data API.

| Lane | Branch | Files | Content |
|---|---|---|---|
| p-engine | `muse/port-238-engine` | 2 | The engine 3-way merge (see below). HIGHEST VALUE — the phone playtest fixes. |
| p-moves-a | `muse/port-main-movesets` | 410 | #115, #126, #127, #128, #175, #176 + #245's docs/moveset-fill + moveset-creator files |
| p-moves-b | `muse/port-main-studies` | 1,340 | #136, #137, #139, #142 + #245's remaining non-engine files |
| p-bios | `muse/port-main-bios-canon` | 504 | #110–#114, #122, #124, #125, #132–#134, #138, #143, #145, #146, #164, #167, #223, #249 |
| p-systems | `muse/port-main-systems` | 55 | #117, #119, #149, #247 |
| p-residual | `muse/port-238-residual` | 1,417 | #238-unique files (in no other PR): docs/godwithin-sources (989), moveset-creator/app (216), assets/reference, unreal/Source, arcade/*, tools/move-viewer, docs/playtest, + 45 MOD-clean files |

**Overlap rules (each file has exactly ONE owner):**
- `AGENTS.md` → p-bios ONLY (p-moves-b skips it; it's in #245's list too).
- `docs/HANDOFF_CURRENT_WORK.md` → p-bios ONLY (p-systems skips it).
- `native/CMakeLists.txt` (#117/#119/#149) and `unreal/Tools/convert_moveset_to_ue.py`
  (#115/#127) overlap only WITHIN one lane each — no action needed.

## P-ENGINE: the 3-way merge (read carefully)

`BANNON_v150.html` + `BANNON_v150.src.html` changed on BOTH branches since base.
Main's engine carries #238's phone playtest fixes (real-time match, phone-sized
crowd, START reachable, deploy main to the playable link) + #245's combat clip fit
(twist 23→1, crowd out of the camera, harnesses launch again). Web-upgrade's engine
carries the waves, bricks, and systems merged since. The merge must take MAIN's
playtest-fix hunks and keep WEB-UPGRADE's bricks/waves — never clobber either side.

Method (API-only, no local git clone):
1. Fetch all three versions of both files via the API (base `d47ebc26`, main
   `a27baf73`, web-upgrade CURRENT head) into workdir scratch.
2. Line-based 3-way merge (python difflib or equivalent). Non-overlapping hunks
   merge automatically; overlapping hunks get hand-resolved with BOTH sides'
   intent preserved. Log every hand-resolved hunk.
3. Merge BOTH files consistently (src is the source, dist is the build output).
4. Verify: reconstruct the minimal build input from API-fetched files in scratch
   (`BANNON_v150.src.html` + `src/modules/*` + `scripts/build_web.cjs` + manifest)
   and run `node scripts/build_web.cjs --check`. Report the result honestly.
   `node --check` the merged files' inline JS if separable.
5. Land via the Data API as one PR. If the head moves mid-merge, re-base the merge
   on the new head — do NOT land a merge against a stale head.

## Rules for ALL lanes (non-negotiable)

- **API-ONLY. Do NOT `git clone` / checkout the Bannon repo.** A local-clone attempt
  by the coordinator was stopped by an execution-risk flag. Read via the GitHub API
  (contents API / git blob API, ref `main` @ `a27baf73` for source content, current
  web-upgrade head for the base). Write via the Git Data API (blobs → tree → commit
  → branch ref → PR). Processing API-fetched file content with local scripts in
  your workdir scratch is the established safe pattern.
- **Auth:** `export GH_TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-)` — NEVER print the token.
- **NO-SPARSE-COMMIT:** verify the new tree against the branch tree SHA before
  pushing; never force-push / rebase pushed work.
- **Blobs:** the blob API rejects ~99MB blobs — keep individual blobs ≤25MB. Split
  a bigger file into numbered pieces with a reassembly note + sha256 (repo-in-pieces
  rule). Snapshot-push transport 413s above ~3.5MB escaped — use the raw Data API,
  not the snapshot tool, for big payloads.
- **Gitleaks before push.** If gitleaks isn't installed, say so and grep for the
  standard secret patterns instead.
- **Verify every blob on origin** after pushing (contents API SHA match); verify
  the PR exists, is open, targets `muse/web-upgrade`, and lists the expected files.
- **Never silently drop main's content.** If a file can't be ported, report it
  (path + reason) — don't skip quietly.
- **Report back to the coordinator:** PR number + URL, files ported (count),
  verification evidence, anything dropped/blocked and why.

## Merge coordination

The merge coordinator (agent 7a416336, running) owns merging. Port PRs join its
queue; **p-engine first** (the playtest fixes are the highest-value stranded item —
Mars's phone playtest depends on them). Port lanes keep their branches current until
handoff; the coordinator owns conflict resolution at merge time if the head moves.
