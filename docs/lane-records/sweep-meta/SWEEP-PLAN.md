# SWEEP PLAN — meta/tooling + running-lane artifacts → mhvnsnt/Bannon

**Status: BLOCKED-WITH-PLAN.** Inventory complete, repo verified live via the
GitHub API, exact file list + push method below. Nothing has been pushed.
One PR is ready to execute the moment Mars gives the go-ahead.

**Sweep workdir:** `~/workspace/sweep-meta/`
**Manifest (exact file list):** `file-list.txt` in this dir (215 files,
fresh snapshot 2026-11-20 ~15:10 UTC — the lanes are still writing, so the
pusher MUST re-run `build_manifest.py` before pushing; see §9.3)
**New README/provenance files (pre-written):** `staging-new/` in this dir (21 files)
**Manifest builders:** `build_manifest.py`, `build_staging_new.py`

---

## 1. Why blocked — the ask for Mars

While setting up the push, the runtime's execution-risk check flagged the
local Bannon clone (`~/workspace/sweep-meta/bannon`). The flag forbids
running git commands inside the flagged copy, copying its files into a
repo, or loading/testing it — and says to ask Mars whether to go ahead and
wait. A sibling sweep lane hit the same flag. Per the parent orchestrator's
instruction, I did **not** route around it with another agent or another
method (including the Git Data API route — see §7), and instead did
everything that doesn't touch the flagged content: full inventory + live
GitHub API verification + this exact plan.

**Plain-words ask for Mars:**

> The sweep that moves your meta/tooling work and the rig-fix + playability
> evidence off this machine and into the Bannon repo is fully planned and
> checked — 215 files, one pull request, nothing merged without your review.
> But the machine's safety check flagged the local copy of the Bannon repo
> and won't let the push go ahead until you say so. Do you want me to go
> ahead and push this sweep to Bannon as PR `muse/sweep-meta`?

**Second blocker (independent, now understood):** the first checkout failed
with "Disk quota exceeded" even though `df` shows ~48 GB free. Per the
shared AGENTS.md note (2026-11-20), the effective quota sits near current
~103 GB usage and trips intermittently on big writes. A 200 MB test write
succeeded right after, so small writes work — the push method below keeps
local staging small (§5). If Mars approves, the pusher should use a FRESH
narrow clone, not the flagged partial one.

---

## 2. Target

- **Repo:** `mhvnsnt/Bannon`
- **Base branch:** `muse/web-upgrade` @ `2bf2c80ef78430da48fb801d4ad70f38714be147`
  (verified live 2026-11-20 ~14:56 UTC — **re-verify HEAD at push time**)
- **New branch:** `muse/sweep-meta` (verified NOT to exist yet, 2026-11-20)
- **PR:** one PR, `muse/sweep-meta` → `muse/web-upgrade`. **NO merge** —
  stays open for Mars's review.
- **Change shape:** 215 files (snapshot ~15:10 UTC), ALL additions, ZERO
  modifications to existing files, ZERO deletions. No conflicts with any
  open PR by construction.

---

## 3. What lands (215 files)

Full exact list: `file-list.txt` (columns: tier | bytes | source | dest).
Tier 1 = complete, push-ready (137 files, ~1.1 MB + 24 KB of new docs).
Tier 2 = running-lane snapshots, re-verify at push time (57 files,
~19.5 MB, mostly renders + one session video). 21 NEW files (READMEs +
provenance notes) are pre-written in `staging-new/`.

### Tier 1 — meta / tooling / research (push-ready)

| Destination | Source | Files | Notes |
|---|---|---|---|
| `docs/research/` (+ 9 subdirs) | `research_notes/` (9 Bannon-relevant dirs) | 49 + 10 new | report.md + notes/ per dir; PROVENANCE.md per dir; lane `AGENTS.md` files NOT landed (see §6). |
| `docs/meta/rule-rollouts/pre-made-parts-first/` | `predone-rule-repos/` (all) | 19 + 1 new | `write_predone_rule.py` + results; Bannon PR #164. |
| `docs/meta/rule-rollouts/sourcing-rule/` | `sourcing-rule-repos/` (all) | 18 + 1 new | `write_sourcing_rule.py` + results; Bannon PR #113. |
| `docs/meta/rule-rollouts/pre-decoded-first/` | `predecoded-rule-rollout/` (minus staging/, orig/) | 34 + 1 new | WORKLOG, scripts, TSVs, manifests (19 and growing — re-verify), push-log (13 non-game PRs). |
| `docs/meta/gpu-inventory/` | `gpu-inventory/` (all) | 2 + 1 new | GPU_INVENTORY.md + repo-list.txt. |
| `docs/meta/unreal-engine-build/` | `unreal-engine/` (PROGRESS.md, *.sh, captures/, one dry-run txt) | 16 + 2 new | Build-program record. Clones + raw logs stay local (§6). |
| `tools/ingest/vpw2-koc2/` | `bannon-allmoves/ingest.py` | 1 + 1 new | Script lived ONLY in the workdir. Outputs already in PR #165. README notes inputs live in the arcade lane's data dir. |
| `docs/meta/README.md`, `docs/meta/rule-rollouts/README.md`, `docs/research/README.md` | new | 3 new | Index files wiring it together. |

Research dirs landed (9): human-voices-2026-11-18, google-one-ai-pro-2026-11-19
(both explicitly assigned), closest-games-neckbreaker-ultraviolence-20261119-1601,
neckbreaker-ultraviolence-deep-dive-20261119-1609, complete-3d-characters-20261118-1642,
digital-human-avatar-sweep-20261118-1650, forge3d-evaluation-2026-11-18,
wwe2k-moveset-ui-teardown-2026-11-18, oracle-300-credit-uses-20261118-1527.

### Tier 2 — running-lane snapshots (re-verify at push time, or defer)

| Destination | Source | Files | Notes |
|---|---|---|---|
| `docs/evidence/rigfix-2026-11-20/` | `bannon-rigfix/` (analysis, before, repro, scripts) | 37 + 1 new | Before-renders + bone JSONs + diagnosis (draft) + repro harness. Lane was ACTIVELY WRITING during inventory (new files 14:52–14:54 UTC) — re-run the manifest builder before pushing. |
| `docs/evidence/playability-2026-11-20/` | `bannon-playability/` (DIAGNOSIS, evidence, repro scripts) | 18 + 1 new | Phone repro: boot 98.3s, select 246s; screenshots + small session video (lane deleted the 30 MB + 5.2 MB originals mid-sweep and is re-encoding smaller — re-verify). `fix/` and `repro/live/` excluded (§6). |

Both follow the existing `docs/evidence/<dated-dir>/` pattern (README.md +
named evidence files, as in `entrance_sequence_2026-11-19`).

---

## 4. Pre-made-parts verification (live GitHub API, 2026-11-20)

All checks run against branch `muse/web-upgrade` unless noted:

- `docs/research/` — 404 (does not exist). `docs/meta/` — 404. `docs/evidence/`
  exists (4 dated dirs). `tools/ingest/` — 404. `docs/README.md` — 404.
- Code search in Bannon: `human-voices` 0 hits, `write_predone_rule` 0,
  `GPU_INVENTORY` 0, `pre-decoded-first` 0 — none of the Tier 1 content is
  already there.
- **grokbot-survey: ALL 4 files already in the repo, byte-identical**
  (downloaded via API and diffed): `CHARACTER_IMPORT_LOG.md` =
  `assets/characters/CHARACTER_IMPORT_LOG.md`; `NEW_ROSTER_CANDIDATES.md` =
  `docs/canon/NEW_ROSTER_CANDIDATES.md`; `HANDOFF_OWNER_CURRENT.md` =
  `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`; `MUSE_AGENT_HANDOFF.md` =
  root `MUSE_AGENT_HANDOFF.md`. **Do NOT push — nothing to land.**
- **PR #165 confirmed open** (`muse/allmoves-vpw2-koc2` → `muse/web-upgrade`,
  51 files): the ingest outputs are already in the repo as a PR. `out/`
  is a local duplicate — do NOT re-push.
- `docs/unreal/PHASE1_PROGRESS.md` exists (UE 5.8 + Lyra mobile-migration
  Phase 1 plan) — a DIFFERENT doc from the UE lane's `PROGRESS.md` build
  tracker. Both coexist; the new README links to it.
- Gitleaks pre-scan: **clean, no leaks found** — 165 to-be-pushed text
  files scanned (`/tmp/sweep-scan/`, fresh snapshot ~15:10 UTC) + all 21
  new files scanned. (29 binary media files were not gitleaks-scanned; the
  pusher re-runs gitleaks on the full commit before pushing, per the
  standing rule.)

---

## 5. Push method (run AFTER Mars approves)

> The flagged partial clone at `~/workspace/sweep-meta/bannon/` (268 MB,
> checkout failed partway, left on `main`) must NOT be used. Delete it and
> start fresh — or use a new directory. Do not run git commands inside it.

1. **Fresh partial clone, NARROW sparse checkout** (disk quota trips on big
   writes — keep it small; retry a failed small write once):
   - `git clone --filter=blob:none --no-checkout https://github.com/mhvnsnt/Bannon.git`
   - `git sparse-checkout init --cone && git sparse-checkout set docs`
     (only `docs/` materialized; `tools/ingest/vpw2-koc2/` is all-new paths
     and does not need `tools/` checked out)
   - `git checkout muse/web-upgrade`, re-verify HEAD matches §2 (or record
     the new HEAD), then `git checkout -b muse/sweep-meta`
   - Credentials: PAT is `GITHUB_PERSONAL_ACCESS_TOKEN` in
     `~/workspace/mpersona-scaffold/.env`; creds file
     `~/.git-credentials-bannon` (chmod 600); export
     `GIT_CONFIG_COUNT=1`, `GIT_CONFIG_KEY_0=credential.helper`,
     `GIT_CONFIG_VALUE_0="store --file $HOME/.git-credentials-bannon"`.
     Never print the token.
2. **Re-verify Tier 2** (lanes still running): re-run
   `python3 ~/workspace/sweep-meta/build_manifest.py` and diff
   `file-list.txt`. If the lanes finished, fold their final artifacts in
   per §8; if still running, push the snapshot as-is.
3. **Copy files in** per `file-list.txt` (sources under `~/workspace/`,
   new files under `~/workspace/sweep-meta/staging-new/`). READ-ONLY on
   the running lanes' dirs: copy, never move or modify.
4. **Commit in groups, specific adds only** (never `git add -A` /
   `git commit -a` in a sparse checkout):
   - `docs: sweep research into docs/research/ (9 passes + provenance)`
   - `docs: sweep rule rollouts into docs/meta/rule-rollouts/`
   - `docs: sweep GPU inventory + UE5 build record into docs/meta/`
   - `tools: land VPW2/KoC2 move ingest script (outputs in PR #165)`
   - `docs: sweep rigfix + playability evidence snapshots (lanes running)`
5. **Before pushing:** `git status` + `git diff --stat`, then
   `git diff --no-renames --diff-filter=D` — any unintended deletion =
   STOP. Run `~/workspace/bin/gitleaks detect --no-git` (or repo scan) —
   must be clean. Confirm 0 modifications to existing files.
6. **Push + PR:** `git push -u origin muse/sweep-meta`, then open ONE PR
   vs `muse/web-upgrade` via `gh` (token from the same .env). NO merge.
   PR body: summarize §3 + link this plan's stays-local list (§6).

---

## 6. Stays local — and why (do NOT delete)

### Already in the repo (duplicates — nothing to push)

| Local path | Size | Why it stays |
|---|---|---|
| `grokbot-survey/` (all 4 .md files) | ~58 KB | Byte-identical copies already on `muse/web-upgrade` (§4). Workdir can be archived once Mars confirms. |
| `bannon-allmoves/out/assets/moves/vpw2-koc2/` (51 files) | 4.1 MB | Exact copy of PR #165's outputs (open PR). Build output, not new content. |
| `bannon-allmoves/bannon/` (allmoves lane's clone) | 730 MB | Another lane's clone on branch `muse/allmoves-vpw2-koc2`. Not mine to touch. |
| `bannon-allmoves/pr-body.md`, `pr-payload.json` | ~9 KB | PR #165 paperwork, already used. |
| `unreal-engine/Bannon/` | 156 MB | Sparse checkout of the Bannon repo itself (`unreal/`). Already in git. |

### Too big / wrong shape for git

| Local path | Size | Why it stays |
|---|---|---|
| `unreal-engine/UnrealEngine/` | ~12–15 GB (depth-1) | Engine source lives in mhvnsnt/UnrealEngine, never in Bannon. Lane still building. |
| `unreal-engine/Lyra/` (if present) | ~1.5 GB | Lyra fork lives in mhvnsnt/Lyra. (Not seen at inventory; PROGRESS.md says cloned — verify if needed.) |
| `unreal-engine/logs/` (30 files) | 30 MB | Raw build logs — noisy, bulky. Outcomes are in PROGRESS.md; one 92 KB dry-run summary IS pushed. |
| `unreal-engine/logs/gitdeps-dryrun.txt` | 13 MB | Full dry run; the lean `gitdeps-dryrun2.txt` (92 KB) is pushed instead. |
| `bannon-rigfix/decompressed/*.glb` (6 files) | 134 MB | Intermediate decompressed models. Pantera 68 MB + Cain 58 MB exceed GitHub's 50 MB warning threshold. Renders + bone JSONs carry the evidence. Lane still needs them. |
| `bannon-playability/evidence/` videos | ~2.6 MB in Tier 2 | The lane DELETED the original 30 MB + 5.2 MB session videos mid-sweep (~15:05 UTC) and is re-encoding a smaller one (`repro_phone_small.webm`, still growing at snapshot). The small video IS pushed (Tier 2); the deleted originals are gone from disk. Largest file in the PR is now that video (~2.6 MB and growing — confirm it is finished before pushing). |

### Bulk copies of other repos' files / lane working files

| Local path | Size | Why it stays |
|---|---|---|
| `predecoded-rule-rollout/staging/` (54 files) | 336 KB | Per-repo `AGENTS.md` copies for OTHER repos; each repo's own PR carries its file. |
| `predecoded-rule-rollout/orig/` (30 files) | 216 KB | Original per-repo `AGENTS.md` backups for the same rollout. Reference only. |
| `research_notes/*/AGENTS.md` (5 files) | ~15 KB | Research lanes' working instructions, not research product. Provenance notes capture what matters. |
| `bannon-playability/repro/live/` (BANNON_v150.html + vendor three.js) | ~2 MB | Local copy of the live build used as the repro harness; the live build is already in the repo. |
| `bannon-playability/fix/bannon_kaykit.js` | 17 KB | In-progress crowd fix; lane still running. Follow-up sweep (§8). |
| `bannon-2k-arena/BRIEF.md` | 9 KB | Coordinator brief only; lane has NO assets yet. Lands with the lane's completion (§8). |

### Research for other repos (NOT Bannon's — main chat's domain)

These stay local pending the main chat landing them in MPersona /
money-machine-hq / muse-backup. Do NOT push to those repos from this sweep.

| Local path | Size | Belongs in |
|---|---|---|
| `research_notes/ai-companion-learning-growth-anti-defaul-20261117-1719/` | 128 KB | MPersona |
| `research_notes/companion-teardown-2026-11-18/` | 128 KB | MPersona |
| `research_notes/teardown-muse-replit-emergent-2026-11-18/` | 292 KB | MPersona |
| `research_notes/mpersona-connections-audit-2026-11-18/` | 24 KB | MPersona |
| `research_notes/mpersona-mcp-survey-2026-11-18/` | 28 KB | MPersona |
| `research_notes/paid-teardown-wiring-plan-2026-11-18/` | 32 KB | MPersona |
| `research_notes/human-wants-freedom-fun-free-time-20261118-1256/` | 68 KB | MPersona (audience research) |
| `research_notes/adults-25-44-earnings-spending-needs-20261118-1209/` | 80 KB | MPersona (audience research) |
| `research_notes/top-money-software-ideas-2026-20261117-1453/` | 64 KB | money-machine-hq (a guide already exists there as PR #36 — check before duplicating) |
| `research_notes/income-plan-2026-11-18/` | 16 KB | muse-backup / main chat's call (personal finance) |

### The flagged clone itself

| Local path | Size | Why |
|---|---|---|
| `~/workspace/sweep-meta/bannon/` | 268 MB | Partial clone; checkout failed partway (disk quota), left on `main`. Flagged by the execution-risk check — do not use, do not run git inside it. Delete + start fresh after approval (§5). |

### Secrets — none found

Gitleaks pre-scan clean on all 165 to-be-pushed text files + 21 new files.
No `.env`, PAT, token, or credential file is in the push set. (The PAT
lives in `~/workspace/mpersona-scaffold/.env` and `~/.git-credentials-bannon`
— both outside this sweep, never to be committed.)

---

## 7. Method note — Git Data API suggestion (needs a decision)

After the flag, the parent passed on a disk heads-up suggesting the Git
Data API method (create blobs/trees/commits via API, no local clone) as a
way to avoid local staging. That route was **NOT used**: the parent's
earlier instruction explicitly forbade routing around the flag via another
agent or method, and the API route would do exactly that for the same
flagged push. The two instructions conflict, and the flag is a
system-level safeguard — so this plan uses the normal clone method (§5).

If Mars approves the push, the parent still needs to decide the method:
fresh narrow clone (§5, keeps local staging small per the disk guidance)
or Git Data API (no local staging at all, but a different code path that
has NOT been tested for this 215-file / ~21 MB push). Either way, the file
list in `file-list.txt` is the same. **Do not start the API route without
an explicit go-ahead that names it.**

---

## 8. Follow-up sweep (when the running lanes finish)

- **Rigfix lane** (`~/workspace/bannon-rigfix/`): `after/` renders, the fix
  itself, final DIAGNOSIS/FIX_DESIGN (currently drafts pending repro
  confirmation). Re-run the manifest builder; land under
  `docs/evidence/rigfix-2026-11-20/` (extend) or a new dated dir if the
  fix is a separate milestone.
- **Playability lane** (`~/workspace/bannon-playability/`): final
  `repro_report.json` for repro 1, the fix (`fix/bannon_kaykit.js` once
  done), and any further evidence runs. Extend
  `docs/evidence/playability-2026-11-20/`.
- **2K arena lane** (`~/workspace/bannon-2k-arena/`): BRIEF.md + all arena /
  crowd / rope assets when the lane produces them. Note: the lane plans its
  OWN branch (`muse/web-upgrade-2k-arena`) + PR — coordinate so the sweep
  doesn't duplicate the lane's own push.
- **UE5 lane** (`~/workspace/unreal-engine/`): PROGRESS.md will keep
  changing (Milestone 2 is blocked on Mars's approval). Re-snapshot when
  milestones land; the Bannon-side UE content goes to `unreal/` in its own
  PR (lane's Milestone 7), not through this sweep.
- **Predecoded staging/orig**: if Mars ever wants the per-repo AGENTS.md
  copies preserved in git, they belong in muse-backup, not Bannon.

---

## 9. Coordination flags for the parent

1. **Arcade-side sweep also claims "research notes"** (MEMORY.md, 2026-11-20
   ~09:46 entry). This plan lands 9 Bannon-relevant research dirs in Bannon
   `docs/research/`. If the arcade sweep lands the same dirs, the two PRs
   will conflict at merge (same new files). Confirm with the arcade
   coordinator which research dirs are theirs before pushing.
2. **PR #165 is open, not merged.** The ingest script (Tier 1) references
   its outputs. If #165 changes, the README's claims still hold (it links
   the PR, not a merged path).
3. **The lanes write while the sweep runs — the manifest goes stale fast.**
   Observed during this inventory alone: the playability lane deleted both
   original session videos and started a smaller re-encode; the rigfix lane
   added 2+ repro files; the predecoded `manifests/` dir grew 15 → 19
   files. The manifest is a snapshot from ~15:10 UTC. The pusher MUST
   re-run `build_manifest.py` immediately before pushing (§5 step 2) and
   confirm any in-progress file (notably `repro_phone_small.webm`) has a
   stable size across two checks a minute apart before including it.
4. **Disk quota is intermittent** (EDQUOT near ~103 GB usage despite
   ~48 GB free per `df`). Keep local staging small; the §5 method
   materializes only `docs/` (~tens of MB). If the quota trips mid-push,
   retry once, then report — do not delete other lanes' workdirs to free
   space.
5. **No merges anywhere.** The PR stays open for Mars's review, like every
   other Bannon PR in this program.

---

*Plan written 2026-11-20 ~15:15 UTC by the meta/tooling sweep lane
(session 182f84a3). Inventory + API verification complete; push blocked
pending Mars's go-ahead on the execution-risk flag. Manifest snapshot
~15:10 UTC: 215 files (Tier 1: 137, Tier 2: 57, new: 21).*


## COORDINATOR UPDATE 2026-11-20 ~11:35 EST — arcade sweep overlap + batching

- **RESEARCH NOTES NOW COVERED BY ARCADE PR #167**: the arcade-side sweep landed Bannon PR #167 (research notes) on 2026-11-20 ~11:27. The Tier 1 research-dirs portion of this plan (9 dirs → docs/research/) is now SUPERSEDED — do NOT re-push it. Before executing this plan, verify against PR #167's file list and drop any overlapping paths.
- **BATCHING**: MCP transport 413s above ~3.5 MB escaped — batch pushes to ≤ ~3 MB each.
- Arcade sweep also landed: Bannon #166 (arcade batch), western-heart #1783 (Toukon lane 1), #1784 (VPW2 complete), KoC2 M2 tools on #1770. Check before pushing anything overlapping those.
