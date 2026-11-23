# Bannon "get everything wired 100%" — GitHub route check

Checked live 2026-11-22 ~22:10 EST via the GitHub connector (`/opt/hatch/bin/github`).
Repo: `mhvnsnt/Bannon` (private). **Nothing was merged, no branch was created, no
file was pushed** — this is a verification + preparation report only.

## 1. Connection & read access — VERIFIED

- `github status`: `authenticated: true`, `auth_status: connected`, MCP server reachable.
- Read access proven: `get_file_contents` on `README.md` @ main `eb352e4`
  (SHA `d3db23be…`, returned the real README text).
- **Branch heads — correction to the task brief:** `main` is `eb352e4` (as briefed),
  but `muse/web-upgrade` head is **`2ce41ce0`** (merge PR #390, Cody Callahan,
  2026-11-22 21:52 UTC), **not** `3e65f2a`. `3e65f2ab` is merge PR #385 (21:10 UTC)
  and is now one merge behind head. All base SHAs below are judged against live head `2ce41ce0`.

## 2. PRs — current state (all open, all author `mhvnsnt`, zero reviews on all eight)

| PR | Title (short) | Head → Base | Size | mergeable_state | Blocker |
|---|---|---|---|---|---|
| #391 | rings: wire six/eight-sided rings | `muse/rings-wiring-2k` 5dcbff89 → `muse/web-upgrade` @2ce41ce0 | +1930/−7, 12 files, 6 commits | unstable | **Mars review** (task brief; body does not say it explicitly — see note). 7 ring GLBs (~1.2 MB) NOT in PR — need VM git push. Append of the new brick to the 7.9 MB engine HTMLs is a VM follow-up. Owner decisions open: LUCHA rebrand, roped-octagon brand, cage fence 2.40 m vs spec 1.753 m, octagon mat 106.7 vs 91.4 cm, one vs two staircases. |
| #389 | rings: wire six/eight-sided rings (same work, earlier cut) | `muse/rings-nsided-wiring` 0ca9b326 → `muse/web-upgrade` @3e65f2ab | +2450/−7, 13 files, 1 commit | unknown | **Duplicate of #391** (same file set + a plan doc). Body ends "Mars reviews before merge." Same GLB gap. **One of #389/#391 must be closed** — #391 is the fresher rebase (base = current head, 6 commits, hex-scale owner decision applied, x1.75 variant removed); #389's base is stale. Closing is Mars/owner's call. |
| #387 | Commentary desk: normalize JSON seat fields | `muse/working-game-commentary-desk-fix` 8edd486d → `muse/web-upgrade` @3e65f2ab | +18/−2, 2 files, 1 commit | unstable | Tiny fix, base one merge behind head (rebase/refresh owed). No review. Live probe (`probe_desk.cjs`) owed after merge/deploy. Ash Lane + Brutal Fist seats still pending Mars. |
| #388 | Roster + movesets for all 591 audit people | `muse/audit-roster-591` f28312e1 → `muse/web-upgrade` @3e65f2ab | +47714/−18, 7 files, 1 commit | **dirty = CONFLICTS** | Merge conflicts vs current head — must be resolved on a git-authed machine (touches `BANNON_v150.html`, `roster.json`, `model_sources.json`, all of which moved in #385/#390). Also open owner items: FINXSSE fold ruling, Brock Lesnar '01 fold question, canon names Mars-only. |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods | `muse/joemashups-2k26` 5a4c89fe → `muse/web-upgrade` @2bf2c80e | +6737/−1309, 49 files, 3 commits | **dirty = CONFLICTS** | Merge conflicts vs current head (base is days old). 31 binary GLBs (~227 MB) are already in the PR. Mars already rejected the first render batch; this is the re-converted batch. |
| #148 | J_Hips root motion — 138 PARTIAL → FULL | `muse/jhips-root-motion` 0fac5cd8 → `muse/k2-2k-move-study` @1e4898e7 | +40103/−967, 138 files, 1 commit | unstable | **Not on web-upgrade.** Stacked on #142 / base branch `muse/k2-2k-move-study`. Body: "No merges — Mars reviews first." That base branch's own merge status was not verified here. |
| #130 | M5: move-execution seam | `muse/m5-physics-seam` 0a3ab68a → `muse/w5-northstars-wiring` @7c2bc81c | +1780/−7, 14 files, 3 commits | unstable | **Not on web-upgrade.** Stacked on #117 (`muse/w5-northstars-wiring`). Body: "No merge until Mars reviews. Retarget to main after #117 merges." Native test written, **not run**; UE side structural-only. |
| #147 | Side-by-side move viewer + Gore proof | `muse/side-by-side-viewer` 770b19f8 → `muse/k2-2k-move-study` @1e4898e7 | +7534/−0, 15 files, 1 commit | unstable | **Not on web-upgrade.** Stacked on #142. Body: "No merge — Mars reviews first." Review tool; Bannon side is only a 0.43 s impact fragment. |

Notes on the mergeability columns:

- `mergeable` is `null` for **all eight** (GitHub has not computed/stale) — do not
  treat any of them as confirmed-clean from this field alone.
- `mergeable_state`: `unstable` = no conflicts reported but checks failing/unknown;
  `unknown` = not computed yet; `dirty` = conflicts (#388, #198 only).
- **CI/checks are unverifiable through this connector:** `get_status` and
  `get_check_runs` both return `403 Resource not accessible by integration` for
  every PR head commit. No review, comment, or check data could be read — the
  "Mars reviews" gates above come from the PR bodies and the task brief, not from
  live review records.
- Also open and not in the task list: #392 (Gap 5 rebrands, `muse/gap5-rebrands` →
  `muse/web-upgrade`, opened 22:06 UTC) and #386, #382 (draft, TNA Impact).

## 3. Append bricks in `BANNON_v150.html` on `muse/web-upgrade` — NOT THERE

- `BANNON_CREATE_SHOW_2K26` and `BANNON_2K26_MODES` exist **only as standalone
  brick files** (`tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html`,
  `tools/bricks-2k26/BANNON_2K26_MODES.html`) plus docs/harness references.
  GitHub code search (default branch) returns **zero** hits inside
  `BANNON_v150.html` for either name.
- The repo's own save point says so outright — `CHECKPOINT.md` on
  `muse/web-upgrade` (SHA `27cbd818…`): *"7 show/mode PRs merged
  (#169/#170/#174/#178/#186/#188/#196) but bricks only under `tools/` — **not**
  appended to `BANNON_v150.html`. The append (Batch A3) is the headline gap."*
  Baseline: *"appended/live 0%"*, next step Batch A1 → A2 → **A3 (the append —
  first batch that moves live % off 0%)**.
- The append tooling exists but has not been run: `tools/bricks-2k26/append_bricks.py`
  on `muse/web-upgrade` lists 5 bricks **including `BANNON_2K26_MODES.html`**
  (idempotent, marker-based) and says to run it on the landing branch as a
  follow-up commit *"AFTER the execution-risk flag is cleared"*. It does **not**
  list `BANNON_CREATE_SHOW_2K26` (different folder, no append entry) — that brick
  needs its own append entry/splice as part of A3.
- Size context only: `BANNON_v150.html` is 7,967,036 B @ `3e65f2ab` and 7,969,022 B
  @ `2ce41ce0`, vs 5,614,597 B on main — the ~2.35 MB growth is other merged work
  (roster/models/etc.), not these appends. A direct grep of the 8 MB engine file
  for the brick markers still needs a git-authed machine; the CHECKPOINT record
  + search results are the evidence available here.

## 4. Hidden-assets push — PREPARED, not executed

### Files (verified in `~/workspace/bannon-wiring-hidden-assets/`)

| File | Size | Check |
|---|---|---|
| `BANNON_HIDDEN_ASSETS.json` | 5,798 B | UTF-8 JSON, **parses OK**. Draft registry v0.1.0-draft: 2K26 hidden-asset picks (821 dirs, 4,992 files source), wire-up steps, "loader skips missing GLBs with a warning, never a 404". |
| `BANNON_HIDDEN_ASSETS.html` | 1,614 B | UTF-8 HTML, draft brick, not wired into the engine yet. Header comment: *"Registry: BANNON_HIDDEN_ASSETS.json (same dir)"* — **both files must land in the same directory**. |
| `BANNON_HIDDEN_PROPS_REGISTRY.json` | 399,048 B | UTF-8 JSON. **Not named in the task** — present in the same workspace dir. Include-or-exclude decision still needed (see below). |
| `bannon-everything-wired-100.md` | — | **Does not exist** in `~/workspace/` (checked 22:07 EST). Nothing to push for it. |

`push_files` **can** carry the two named text files (small UTF-8, far under the
16 MiB / 2,000-file snapshot limits; no binaries). The 399 KB registry is also
text and would fit, but it was not requested — do not include it without a call.

### Exact branch / PR spec (ready to execute once approved)

- **New branch:** `muse/hidden-assets-wiring` — confirmed **does not exist**
  (ref resolution fails on the live repo).
- **Base:** `muse/web-upgrade` @ live head `2ce41ce0` (not the stale `3e65f2ab`).
- **Target paths** (proposed; no `HIDDEN_ASSETS` path exists in the repo today —
  code search returns 0 hits):
  - `tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.html`
  - `tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.json`
  
  (Same directory, per the HTML's own "same dir" registry note; sibling of the
  `BANNON_CREATE_SHOW_2K26` brick. Alternative: `tools/bricks-2k26/` — same
  reasoning, either is fine, pick one before pushing.)
- **CHECKPOINT first (per repo standing rule + the JSON's own step 7):** the same
  commit must carry an add-only `CHECKPOINT.md` entry, e.g.:
  > `- **Hidden assets registry (draft, 2026-11-22):** tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.{html,json} — 2K26 hidden-asset picks registry + draft loader brick (skips missing GLBs, never 404s). NOT wired into the engine; extraction (.cak → Aurora, VM) → .mcd → GLB → register → picker → BOTH deploy lists is still owed. PR #___ vs muse/web-upgrade.`
  
  The CHECKPOINT.md content for the snapshot must be prepared from the live
  head copy (SHA `27cbd818…` on `muse/web-upgrade`) — append, don't rewrite.
- **Suggested commit message:** `hidden-assets: draft 2K26 hidden-asset registry + loader brick`
- **Suggested PR title:** `Hidden assets: draft registry + loader brick (2K26 props, not wired yet)`
- **Suggested PR base:** `muse/web-upgrade`. Body should state: draft only, no
  engine change, no GLBs in this PR, extraction + picker + deploy-list steps owed.
- **Execution path:** `github push-files --owner mhvnsnt --repo Bannon --branch muse/hidden-assets-wiring --message "<above>" --source-dir <staging dir> --paths-file <manifest>` (per `snapshot-push.md`: manifest NUL-delimited, ≤1 MiB, sync-metadata exclusions apply), after creating the branch from `2ce41ce0`; then `create_pull_request` vs `muse/web-upgrade`. Each write call needs fresh approval in this connector.

### What still needs approval / a git-authed machine

1. **Approval to run the write calls** (create branch, push-files snapshot,
   create PR) — none was given in this task; nothing was attempted.
2. **Registry file call:** include `BANNON_HIDDEN_PROPS_REGISTRY.json` (399 KB) or
   leave it in the workspace.
3. **Target directory call:** `tools/wwe2k26/bricks/` (proposed) vs `tools/bricks-2k26/`.
4. **Mars review** before merging #391 (rings) — and a close-or-keep call on
   duplicate #389. #387 is the closest to mergeable (tiny, no conflicts reported).
5. **Git-authed machine (VM) needed for:** resolving #388 / #198 conflicts;
   pushing the 7 ring GLBs for #391/#389; running `append_bricks.py` (Batch A3);
   the `phone_play` / harness runs the PR bodies owe.
6. **CI status for all eight PRs** cannot be read via this connector (403 on
   checks/statuses) — verify in the GitHub web UI before merging anything.

## Raw evidence saved

Per-PR `get` / `get_files` / `get_reviews` / `get_comments` / `get_check_runs`
JSON dumps: `~/workspace/bannon-100-github-route/pr-<n>-*.json` (n = 391, 387,
389, 388, 198, 148, 130, 147). This report: `~/workspace/bannon-100-github-route.md`.
