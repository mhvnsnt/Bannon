# Bannon — Cluster A unblock: access / repo / build

**Date:** 2026-11-22, verified ~22:21–22:40 UTC. **Repo:** `mhvnsnt/Bannon` (private).
**Rule followed:** no purchases, no credentials created, no merges, no force-pushes, no PR closes.
**Method:** live checks from this sandbox (curl, GitHub connector read tools, `gh`/`git`/`ssh`/`pip`/`apt`),
repo docs read via the GitHub connector, plus web research (Oracle docs, GitHub docs, LFS/Releases guides).

## 0. Corrections to the task premises (verified live — these change the queue)

| Premise in task | Verified reality (2026-11-22 ~22:30 UTC) |
|---|---|
| `#391 rings` needs Mars review | **#391 is MERGED** — `merged_at 2026-11-22T22:23:35Z`, merge commit `39413de` on `muse/web-upgrade`. No review action left. |
| `#389` near-duplicate, open | **#389 is CLOSED, unmerged** — `closed_at 2026-11-22T22:24:42Z`, `mergeable_state: dirty`, 1 commit `0ca9b32`, 2,450+/7-, 13 files. Closed ~1 min after #391 merged: superseded by #391. Do not re-open; its GLB-push commands must be re-targeted (see B5). |
| `muse/web-upgrade` head `2ce41ce0` | Stale. Head is now **`39413de`** (merge of #391, 2026-11-22T22:23:34Z). `2ce41ce0` was the head when #394 was pushed (#390 merged 21:52 UTC). |
| `main` head `eb352e4` | **Confirmed** — latest main commit `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1`, "Merge pull request #357", 2026-11-22T16:45:15Z. Main is ~20+ merges behind web-upgrade. |
| VM `BANNON_v150.html` 5.6 MB at root | Path was wrong. Root `/BANNON_v150.html` → **404**. Correct URL is **`http://132.145.194.139/bannon/BANNON_v150.html` → HTTP 200, 5,614,597 bytes, 5.3 s** (verified 22:21 UTC). The `/bannon/` landing page links `./BANNON_v150.html`. |
| 27 open PRs | **Confirmed: 27 open PRs** (list_pull_requests, 2026-11-22 ~22:25 UTC). Full census in §B3. |
| Hidden systems 16 score-0, 12 score-1 | **Confirmed via repo doc** — `docs/HIDDEN_SYSTEMS_CATALOGUE.md` on PR #394's branch (87,140 chars): A1 Tier-0 bf02 decodes move +5 systems to score 2; A3 = 30 MyGM tables (see B6). Note: the catalogue is **not on `muse/web-upgrade` yet** — it lands only when #394 merges. |

## 0b. What was actually executed / verified today (evidence)

| Check | Result (UTC 2026-11-22) |
|---|---|
| VM root `curl http://132.145.194.139/` | **200, 6,335 B, 0.20 s** — Bannon Arcade / Universal Console (EmulatorJS) index |
| VM game `curl http://132.145.194.139/bannon/BANNON_v150.html` | **200, 5,614,597 B, 5.29 s** — the hosted build is UP; earlier `curl 000` timeouts do not reproduce |
| VM `/bannon/` landing | **200, 1,971 B** — links `./BANNON_v150.html` (PLAY) and `/` |
| VM `https://132.145.194.139/` | **000 / exit 52** — no TLS; HTTP only |
| VM `/roms/` | 403; `/arcade/`, `/games/` 404 — no directory listing |
| GitHub connector `status` | **connected, authenticated: true**, account `mhvnsnt` (id 197314870, 56 public repos) via `get_me` |
| `gh` CLI | **2.102.0 installed, NOT logged in** — `gh auth status`: "You are not logged into any GitHub hosts" |
| `git` | 2.43.0; `git lfs` **not installed** (apt candidate `git-lfs 3.4.1-1ubuntu0.4` available, free) |
| `oci` CLI | **Not installed, no `~/.oci`** — but installable: `pip3 download oci-cli` fetched wheel **`oci-cli 3.96.3` (5.7 MB)** cleanly |
| SSH | OpenSSH 9.6p1; sandbox key exists (`SHA256:K+qFGFrbEjsf2t2UtFIUaDoghebxVvZWelc7OJSil4M`, hatch-generated — **not the VM key**); **no `~/.ssh/known_hosts`** |
| SSH to VM from sandbox | **Blocked by sandbox egress proxy** — `kex_exchange_identification: read: Connection reset by 198.19.0.1 port 3128`. Direct SSH from this sandbox is not possible; this is a sandbox-network limit, not proof the VM refuses SSH. (Port probes via `/dev/tcp` reported 22/80/443/8000/3000 "open" but are unreliable through the proxy — treat as inconclusive.) |
| Repo read via connector | `list_pull_requests` (27 open), `list_commits` main + web-upgrade, `pull_request_read` #391/#389/#387/#388/#198, `get_file_contents` #394 handoff + `.gitattributes`, `search_code` phone_play / A3 |
| `.gitattributes` on web-upgrade | Exists, **one rule only**: `docs/HANDOFF_CURRENT_WORK.md merge=union` (measured 2026-11-21: 40 of 44 PR conflicts were that file). **No LFS tracking configured.** |

---

## B1. VM access — Oracle Cloud (OCI): the VM is UP; the blocker is auth, not power

**Industry-standard unblock:** Oracle Cloud Console + OCI CLI + SSH key / Bastion. The VM is already Running, so no Start is needed right now; the missing pieces are (a) an OCI API key (`~/.oci/config`) for CLI control and (b) an SSH path into the instance.

**Exact console path (Oracle docs, "Stopping, Starting, and Resetting an Instance"):**
Console `https://cloud.oracle.com/` → hamburger menu → **Compute → Instances** → pick compartment → instance row → **Actions (⋯) → Start / Stop / Reset**, or open the instance → **Controls → Start**. Confirm under **Resources → Work Request(s)**. If the public IP ever changes after a stop/start, re-copy it from the instance details page.
Source: https://docs.oracle.com/en-us/iaas/private-cloud-appliance/cmn/compute/stopping-starting-and-resetting-an-instance.htm

**Exact CLI path (once, on the owner machine or any trusted machine):**
```bash
pip install oci-cli            # verified: oci-cli 3.96.3 wheel downloads cleanly (5.7 MB)
oci setup config               # interactive: tenancy OCID, user OCID, region, generates ~/.oci/config + API key pair
oci compute instance list --compartment-id "$OCI_COMPARTMENT_ID" --all
oci compute instance action --instance-id "$INSTANCE_ID" --action START --wait-for-state RUNNING
oci compute instance action --instance-id "$INSTANCE_ID" --action SOFTSTOP --wait-for-state STOPPED
```
`oci setup config` needs the API public key uploaded first: Console → user avatar → **User Settings → API Keys → Add API Key** (paste the generated public key, or let the setup generate the pair). The config file holds tenancy/user/fingerprint/region/key path — no password.

**SSH path (industry standard, in order of preference):**
1. **OCI Bastion (free on all tiers)** — Console → **Identity & Security → Bastion → Create bastion**, then a session to the instance's private IP. Reaches the VM over OCI's own network; needs no public SSH port at all. Best when port 22 is unreachable from outside.
2. **Direct SSH** — needs the VM's `opc`/`ubuntu` user key: the private key created when the instance was made (or a key added via the serial console). `ssh -i <key> ubuntu@132.145.194.139`. If port 22 is closed, check Console → **Networking → VCN → Default Security List → ingress 0.0.0.0/0 TCP 22**.
3. **Serial console** — instance details → **Console connection → Create** (needs a fresh SSH key pair made in the console). Works with no network at all; also the way to read boot/cloud-init failures (`oci compute console-history capture`).
4. **Cloud Shell** (in-console, free) — runs `oci` CLI inside OCI with auth already handled; good for start/stop without any local setup.

**Cost / licence:** $0. Always Free tier (VM.Standard.E2.1.Micro / A1.Flex shapes); `oci` CLI is free open-source from Oracle; Bastion, serial console and Cloud Shell are free. No purchase needed. (Idle-reclamation note: Oracle may reclaim Always Free instances idle 7+ days at <20% p95 CPU — keep a keepalive or accept the risk; the VM is currently active.)

**Owner action needed (Marquis, mhvnsnt):**
- Do **not** paste any private key or API key into chat. Either (a) run the VM-side git work yourself from the machine that already has the VM key, or (b) share the VM's SSH private key / create a new API key via the **Secure Vault** flow, or (c) add this sandbox's public key to the VM — but the sandbox cannot SSH out through its proxy anyway (see evidence), so (c) alone does not unblock this sandbox; the work must run on the VM itself or on the owner's git-authed machine.
- Confirm which user the VM expects (`ubuntu` vs `opc`) and where the 2K26 data lives (`/data/2k` paths are VM-only; the sandbox has no such paths).

## B2. Git auth — the missing `gh` login

**Industry-standard unblock:** GitHub CLI `gh auth login` with a **fine-grained PAT** (recommended) or a **repo deploy key** (least privilege, git-only). The GitHub connector already proves identity (connected as `mhvnsnt`), but it cannot run `git clone/push/rebase` or push binaries — it is an MCP API bridge with per-call approval, not a git credential. Local git auth is still required for everything in B3–B5.

**Exact steps (fine-grained PAT — the recommended route for an agent on a server):**
1. GitHub → **Settings → Developer settings → Personal access tokens → Fine-grained tokens → Generate new token**.
2. Name: e.g. `bannon-vm-agent`; expiry **90 days** (rotate quarterly); resource owner `mhvnsnt`; **Repository access → Only select repositories → `Bannon`**.
3. Permissions: **Contents: Read and write** (push/branches), **Pull requests: Read and write** (create/merge PRs), **Workflows: Read and write** (only if pushing `.github/workflows` changes), **Metadata: Read-only** (auto-required). Leave Administration off (it can edit branch rulesets).
4. On the git-authed machine (VM or owner machine — **not** in chat):
```bash
gh auth login -h github.com --with-token    # paste token when prompted (never in shell history)
gh auth setup-git                            # makes git use the same token for push
gh auth status                               # verify: "Logged in to github.com as mhvnsnt"
git clone https://github.com/mhvnsnt/Bannon.git   # or: git remote set-url origin https://github.com/mhvnsnt/Bannon.git
git checkout muse/web-upgrade && git pull
```
Classic-token equivalent (broader, simpler, less safe): scopes **`repo` + `workflow`** — `repo` is full code access to every repo the account can reach, so prefer fine-grained.

**Deploy-key alternative (least privilege, git-only, no API):** on the VM `ssh-keygen -t ed25519 -f ~/.ssh/bannon-deploy`; repo → **Settings → Deploy keys → Add deploy key**, paste the `.pub`, tick **Allow write access**; clone via `git@github.com:mhvnsnt/Bannon.git`. Cannot open/merge PRs via API — pair with the connector for that.

**Cost / licence:** $0. `gh` 2.102.0 is already installed in the sandbox; PATs and deploy keys are free; `gh` is MIT-licensed.

**Owner action needed:** create the fine-grained PAT (browser-only step — there is no API to mint one) on the VM/owner machine and run `gh auth login --with-token` there. Do not send the token value to any agent in chat; the Secure Vault capture flow is the route if an agent must hold it.

## B3. Merge queue + PR conflicts (#387/#388/#198/#148/#147/#130, #389, #392/#394/#395)

**Current open-PR census (27 open, verified 2026-11-22 ~22:25 UTC):**

| PR | Branch → base | State now |
|---|---|---|
| #395 hidden-props registry wired | `muse/hidden-props-registry-wired` → web-upgrade | open |
| #394 push-merge-all (docs) | `muse/push-merge-all-2026-11-22` → web-upgrade | open |
| #393 audio v5 | `muse/audio-2k26-v5` → web-upgrade | open |
| #392 gap-5 rebrands | `muse/gap5-rebrands` → web-upgrade | open |
| #391 rings wiring | `muse/rings-wiring-2k` → web-upgrade | **MERGED 22:23:35Z** |
| #389 rings (duplicate of #391) | `muse/rings-nsided-wiring` → web-upgrade | **CLOSED unmerged 22:24:42Z, mergeable_state dirty** |
| #388 audit roster 591 | `muse/audit-roster-591` → web-upgrade | open, mergeable_state **unknown** (not yet computed), 1 commit, **47,714+/18-, 7 files** |
| #387 commentary desk seat fix | `muse/working-game-commentary-desk-fix` → web-upgrade | open, mergeable_state **unknown**, 1 commit, 18+/2-, 2 files — smallest, closest to mergeable |
| #386 Tripo #1 | `muse/tripo-wireup-2` → web-upgrade | open |
| #382 TNA Impact PS2 (draft) | `muse/tna-impact-ps2` → web-upgrade | open **draft** — pieces pending VM git push |
| #359 / #272 / #270 / #241 / #237 / #229 | various → `muse/wrestling-arcade`, `main`, `muse/claude-pickup-integration` | open, older bases |
| #198 JOEMASHUPS 2K26 mods | `muse/joemashups-2k26` → web-upgrade | open, mergeable_state **unknown**, 3 commits, 6,737+/1,309-, 49 files |
| #166 / #144 / #140 / #130 / #123 / #121 / #120 / #118 / #116 | stacked chains | open; **#130 base is `muse/w5-northstars-wiring`, #147 base is `muse/k2-2k-move-study`, #148 base is `muse/k2-2k-move-study`** — they are stacked on non-web-upgrade bases and must land bottom-up (#130 → #147 → #148 order is base-dependent, not free) |
| #148 J_Hips root motion, #147 side-by-side viewer | → `muse/k2-2k-move-study` | open, stacked |

**Industry-standard unblock — two parts:**

**(a) Native GitHub merge queue is NOT available for this repo.** Per GitHub docs, merge queues exist only for public repos owned by an organization, or private repos owned by organizations on **GitHub Enterprise Cloud**. `mhvnsnt/Bannon` is a **private repo under a personal account** — no setting can turn the native queue on. Do not plan around it.
Sources: https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue

**(b) What the industry uses instead for a repo like this:**
- **Manual ordered queue (current standing rule, keep it):** branch → PR → Mars review → merge, one at a time, in dependency order. The handoff's order still stands with #391/#389 resolved: **#387 → #388 → #198 → #148 → #130 → #147** (then #392/#393/#394/#395 in review order; #382 stays draft until its VM push lands). Each merge re-bases the next; never batch-merge.
- **Free third-party queue (only if the manual queue becomes the bottleneck):** **Mergify** (free for private teams up to 5 users) or **Trunk Merge** (free up to 5 committers). Both install as a GitHub App, queue PRs, test each against latest base, and merge serially. Cost $0 at this team size; $21/seat/mo (Mergify Max) / $18/committer/mo (Trunk Team) only above the free tier. Aviator ($20/dev/mo, no free queue) and Graphite ($40/user/mo Team) are not worth it here.
- **Conflict resolution (exact, per GitHub docs — "Keeping your pull request in sync" / "Resolving a merge conflict"):**
  - No-conflict + behind: PR page → **Update branch** (merge) or dropdown → **Update with rebase → Rebase branch**. CLI equivalent: `gh pr update-branch --rebase` (or `gh api repos/mhvnsnt/Bannon/pulls/<n>/update-branch -f update_method=rebase`).
  - With conflicts: local rebase on the git-authed machine (never force-push without `--force-with-lease`):
```bash
git checkout <pr-branch> && git fetch origin
git rebase origin/muse/web-upgrade
# resolve each conflicted file: edit out <<<<<<< / ======= / >>>>>>> markers, then:
git add <file> && git rebase --continue
git push --force-with-lease origin <pr-branch>   # never bare --force
```
  - Simple line conflicts can also use the PR page **Resolve conflicts** editor → **Mark as resolved** → **Commit merge**.
  - `.gitattributes` already has `docs/HANDOFF_CURRENT_WORK.md merge=union` — the measured fix for 40/44 conflicts (2026-11-21). Keep it; add more `merge=union` lines only for other append-only logs if they start conflicting.
  - `mergeable_state: unknown` on #387/#388/#198 means GitHub had not finished computing mergeability at read time — **not** "clean" and **not** "conflicted". Re-check on the PR page (or `gh pr view <n> --json mergeStateStatus`) from a logged-in `gh` before claiming any of them mergeable.

**Cost:** $0 for the manual queue; $0 for Mergify/Trunk free tiers. **Owner action:** none for the queue itself, except Mars review per PR (standing rule). If a third-party queue is wanted, the owner (repo admin) installs the GitHub App — a 2-minute console step, no purchase at this size.

## B4. A3 append + phone_play census (the "merged ≠ live" blocker)

**Industry-standard unblock:** run the repo's own documented VM runbook on a git-authed checkout — there is no SaaS to buy here; the append is a local script run + PR, and the census is the repo's own Playwright/CDP harness (`tools/harness/phone_play.cjs`).

**Exact command sequence (verbatim from `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md`, PR #394 branch — "Still VM-only"):**
```bash
# 1. On a muse/web-upgrade checkout (NOT main):
git checkout muse/web-upgrade && git pull
# 2. Batch A1 Tier 0 bf02 decodes (8 files, ~1.1 MB) — branch muse/tier0-bf02-decodes
#    run sheet in bannon-batch-A1-prep.md / bannon-wired-append-a1.md
# 3. A3 append — branch muse/append-2k26-bricks, CHECKPOINT first, 3 scripts in order,
#    then grep-count verification + harness gates, PR vs web-upgrade
# 4. Fresh phone_play census:
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html
#    baseline: 617,185 tris / 77 skinned / 75 shader programs — report.json must show the new census
# 5. GLB/binary pushes (see B5)
# 6. .cak extraction: Aurora CAK Foundry (Windows/VM) … unrar first (RARv5 unreadable by 7z 23.01)
# 7. Stages texturing embed: resume PNG download (66 left, retry fleet_roof1_n.png) …
# 8. Sync web-upgrade → main (after append + census pass), so the hosted build gets it.
```

**Gap found:** step 3 says "3 scripts in order" but **the script names are not in the repo** — they live in workspace run sheets (`bannon-batch-A1-prep.md`, `bannon-wired-append-a1.md`) that this sandbox does not have, and `search_code` for `append-2k26-bricks` returns 0 hits in the repo. Before the VM run, someone must paste the three script paths + order into the handoff or the branch. Do not guess them.

**What A3 actually is (from `docs/hidden-assets/HIDDEN_SYSTEMS_CATALOGUE.md`, PR #394 branch):** §A3 = 30 MyGM tables (brands, booking, Dramas 358 KB, PowerCards, etc.) whose values sit in undecoded `.jsfb` inside unextracted `.cak`/bf02 on the VM; wiring them moves MyGM 1 → 2 (with A1.7). A1 (Tier-0 bf02, 8 files ~1.1 MB) moves up to +5 systems to score 2 (Universe, Match types, Stables, MyGM, +1). The decode tool is the repo's own walker (`tools/mcd2glb`-style lane scripts / jsfb walker), run on the VM where the data lives.

**phone_play census:** `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html` — real CDP touches on the real controls ("play it like the owner plays it: a phone, a thumb"). Baseline to beat/compare: **617,185 tris / 77 skinned / 75 shader programs**. Needs Node + Playwright/Chromium on the VM (or any machine that can reach the VM URL).

**Cost:** $0 (own VM + Node + repo scripts). **Owner action:** run steps 1–4 on the VM/owner machine, or provide the VM SSH path (B1) + the three A3 script names (gap above). No purchase, no new service.

## B5. GLB / binary pushes — LFS vs Releases vs plain git

**Industry-standard unblock:** Git LFS for versioned binaries that must stay in lockstep with code; GitHub Releases for shipped/distribution binaries; plain git only for small files. GitHub's hard limits (verified against GitHub docs via research): **plain git blocks any file >100 MB** (warns >50 MB); browser upload caps at 25 MB; **LFS allows 2 GB/file on Free/Pro** (4 GB Team, 5 GB Enterprise); **Release assets up to 2 GB/file** with no total release-size limit; repo should stay ideally <1 GB, strongly <5 GB.

**Current repo state:** **No LFS configured** (`.gitattributes` has only the `merge=union` rule). Binaries to date go in as plain git blobs. That is fine for the small ones and wrong for the big ones.

**Exact per-batch recommendation:**

| Batch | Size | Industry-standard route | Exact commands (git-authed machine, web-upgrade checkout) |
|---|---|---|---|
| 7 ring GLBs (#389/#391 follow-up) | ~1.2 MB total (~99 KB hex / ~129 KB roped oct / ~77 KB cage / 621 KB Face Club) | **Plain git** — small enough; matches repo practice. LFS would add pointer overhead for no benefit | **Re-targeted** — #389's branch is closed, so do NOT push to `muse/rings-nsided-wiring`. Fresh branch from current head `39413de`: `git checkout -b muse/rings-glb-followup origin/muse/web-upgrade`, then #389's commands with the new paths: `cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage,faceclub_ring,faceclub_arena}.glb assets/reference/modhunt/glb/rings/` → `git add …/*.glb` → commit `rings: six/eight-sided + Face Club GLBs` → `git push origin muse/rings-glb-followup` → PR vs web-upgrade. Until then the N-sided brick 404s on deploy (deploy lists are in, files are not). |
| 13 weapon GLBs + 64 WebPs | 24.5 MB deduped | **Plain git** (under the 100 MB/file and 50 MB-warning thresholds per file; total is fine) | Per `bannon-wired-weapons-cages-mitb.md` W2 (workspace run sheet) |
| Face Club textured GLBs | ~621 KB | **Plain git** — `cp bannon-rings-6-8/glb/faceclub_arena.textured.glb` over `faceclub_arena.glb` (parallel lane overwrote the untextured file 21:43 — verify which copy is current before overwriting) | As above, same branch/PR |
| TNA Impact PS2 (#382, draft) | **3.5 GB rar, split** | **NOT git, NOT LFS** — exceeds sensible repo size and LFS free bandwidth (10 GiB/mo). Industry route: **GitHub Release with split <2 GB assets** (`split -b 1900M`), or keep on the VM and serve via the existing nginx host. The 18-batched-commit staging script (`~/workspace/bannon-tna-impact-ps2/staging/push-batches.sh`) must be re-examined before use — pushing 3.5 GB through git history is the wrong shape even split across commits | Decide Release-vs-VM-hosted with owner; do not push as-is |
| Future large binaries (2K26 .pck, .cak, videos) | GB-scale | **Releases or VM/Object storage, never git history** | Same rule |

**If LFS is ever wanted (opt-in, one-time setup on the git-authed machine):**
```bash
sudo apt install git-lfs        # verified available: git-lfs 3.4.1-1ubuntu0.4 (or: brew install git-lfs / git-lfs install)
git lfs install
git lfs track "*.glb" "*.pck"   # writes .gitattributes — COMMIT it so clones share the rules
git add .gitattributes && git commit -m "chore: track GLB/pck via Git LFS"
git lfs push --all origin muse/web-upgrade
```
Notes: tracking does **not** rewrite history — files already committed as plain blobs stay plain blobs until `git lfs migrate import` (history rewrite → new SHAs, all open PRs break, needs force-push — do not do casually). LFS free quota is **10 GiB storage + 10 GiB bandwidth/month** on Free/Pro; every clone/pull counts against bandwidth. LFS cannot be used with GitHub Pages. Clones without LFS installed get pointer files instead of content (`GIT_LFS_SKIP_SMUDGE=1 git clone` to skip; `git lfs pull` later).

**Cost:** $0 for plain git + Releases + LFS free tier at current sizes. **Owner action:** confirm the TNA route (Release split vs VM-hosted); confirm the Face Club textured-vs-untextured overwrite; otherwise just the git-authed machine (B2).

## B6. Hidden systems 16× score-0 / 12× score-1 → score 2 (A0–A3)

**Industry-standard unblock:** the same VM runbook as B4 — there is no external service; the "append" is the repo's own decode→JSON→wire pipeline, and the blocker is that merged code is not live until the append + deploy run.

**Verified chain (from `docs/HIDDEN_SYSTEMS_CATALOGUE.md`, PR #394 branch, and the #394 handoff):**
- 28 systems total: **16 at score 0, 12 at score 1, 0 at score 2** (handoff headline; catalogue §A1 exit: Tier-0 bf02 decodes move up to +5 systems to 2 — Universe, Match types, Stables, MyGM, +1).
- **A0–A3 = append batches**, not products: A1 = Tier-0 bf02 decodes (8 files, ~1.1 MB, branch `muse/tier0-bf02-decodes`); A2 = done (PRs #369/#352/#356/#358/#371/#372/#374/#375/#376/#385 merged to web-upgrade); **A3 = `muse/append-2k26-bricks`** (3 scripts, CHECKPOINT first, grep-count verification + harness gates, PR vs web-upgrade). "Merged ≠ live is the biggest blocker" (handoff's own words).
- The decode tooling is repo-native (jsfb walker → JSON → wire into Universe/roster/GM system); data lives only on the VM (bf02, `.cak` packs, 7 unknown CAKs ~95.94 GB + 15th Steam CAK ~12 GB, 8 arena `.cak`s ~3.36 GB).
- **`.cak` extraction standard:** Aurora CAK Foundry (Windows/VM) in order Rev → HIAC → TLC → WM42/20/30 → Colosseum; `unrar` first (RARv5 packs unreadable by 7z 23.01); never extract into `/tmp` (512 MB tmpfs filled twice); ERAS resume ~1.06 GB with `curl -C -`.

**Cost:** $0. **Owner action:** same as B4 — VM run + the three A3 script names (B4 gap).

## B7. web-upgrade → main sync + deploy (the last mile)

**Industry-standard unblock:** ordinary GitHub flow — a sync PR (or local merge + push) from `muse/web-upgrade` into `main`, then the repo's own deploy script rebuilds the hosted build.

**Exact sequence (after append + census pass, per handoff step 8):**
```bash
git checkout main && git pull
git merge muse/web-upgrade        # or: gh pr create --base main --head muse/web-upgrade, Mars review, merge
git push origin main
# then deploy from the repo's tooling:
python3 tools/hosting/build_deploy_tree.py   # staging dist-bannon/ (reproducible; deleted after deploy for quota)
# tools/hosting/deploy.sh pushes to /var/www/bannon/ (3,297 files, 3,427.5 MB last deploy; nginx /bannon/ on both vhosts 80 + 8443, COOP/COEP)
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html  # re-census the live build
```
Notes: main is ~20+ merges behind; the hosted build still runs the old engine until this lands. Do **not** push to main directly outside this sequence (standing rule: branch → PR → Mars review → merge). The deploy needs the VM (files live at `/var/www/bannon/`).

**Cost:** $0. **Owner action:** Mars review of the sync PR; nothing to buy.

---

## Owner action checklist (Marquis — everything in one place)

1. **VM/git machine:** run the VM-side work from the machine that already has the VM SSH key, **or** create a fine-grained PAT (Settings → Developer settings → Fine-grained tokens; repos: `Bannon` only; Contents + Pull requests read/write; 90-day expiry) and run `gh auth login --with-token && gh auth setup-git` on the VM. Never paste the token in chat.
2. **A3 script names:** paste the 3 script paths + order for `muse/append-2k26-bricks` (from `bannon-wired-append-a1.md` / `bannon-batch-A1-prep.md`) — they are not in the repo.
3. **TNA decision:** Release-split vs VM-hosted for the 3.5 GB TNA rar (#382) — do not push it through git as-is.
4. **Face Club:** confirm the textured `faceclub_arena.glb` overwrite (parallel lane overwrote the untextured file 21:43).
5. **Merge queue:** no action — native queue is unavailable for a private personal repo; the manual ordered queue stands (#387 → #388 → #198 → #148 → #130 → #147), Mars review per PR. Mergify free (≤5 users) is the $0 fallback if the manual queue stalls.
6. **Nothing to buy.** Every unblock above is $0: Always Free VM, `gh`, PATs, deploy keys, plain git, Releases, LFS free tier, Mergify/Trunk free tiers.

## What was NOT done (per task constraints)

- No purchases, no credentials created, no tokens/keys generated or stored.
- No merges, no force-pushes, no PR closes (the #389 close at 22:24:42Z and #391 merge at 22:23:35Z happened independently of this run — this lane only observed them).
- No `call-tool` write calls to the GitHub connector (list_branches is not in the connector's reviewed read set; branch state was established via `list_commits`/`pull_request_read` instead).
- No SSH into the VM (sandbox proxy blocks it; no VM key in sandbox), no local Bannon checkout created (no git auth in sandbox), no files pushed.
- The three A3 script names, the VM's SSH user/key, and the TNA hosting decision remain open — flagged above, not guessed.
