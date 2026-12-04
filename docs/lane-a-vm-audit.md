# Bannon hosting — Lane A: audit of the current host (Oracle VM)

Date: 2026-11-23, ~08:22 EST (13:22 UTC). Auditor: hosting lane 1 of 3.
Scope: audit only. No repo writes, no pushes, no merges, no purchases, no sign-ups.
Sources read first: `bannon-424-merge-prep/merge-machine-route.md`,
`bannon-2k26-streaming.md`, `bannon-performance-fix.md`, `bannon-424-merge-prep.md`.
Plus, verified fresh this session: `.github/workflows/deploy-vm.yml` read in full
from `mhvnsnt/Bannon` main (head `4f02c164`, file SHA `e16e6bc07df1bdefaed2f2863f595b8dd91ea726`),
and live `curl` measurements of the game link (Section 5).
Scope note (recorded 2026-11-23 08:21 EST, after this lane started): the owner
redirected the hosting lane — free host + website + continuous updates now,
phone app LAST, PWA as design-only, no PWA build yet. This audit does not build PWA pieces.

## 1. VM identity + cost state

### 1a. What is verified

| Fact | Evidence |
|---|---|
| Public IP | `132.145.194.139` — live link answers on it (Section 5) |
| Live URL | `http://132.145.194.139/bannon/BANNON_v150.html` (plain HTTP, no TLS) |
| Web root | `/var/www/bannon/` (stated in `deploy-vm.yml` header and publish step; rsync target) |
| Web server | `nginx/1.24.0 (Ubuntu)` — from live response headers, measured 2026-11-23 |
| Machine name | `bannon-oracle-vm` — from a deploy job log, run `44594145306`, 2026-11-19 (quoted in `deploy-vm.yml` header) |
| Runner | Self-hosted GitHub runner `oracle-bannon`, runs ON this VM (`runs-on: [self-hosted]` in `deploy-vm.yml`) |
| Last known good deploy run | Run `44594145306`, 2026-11-19 (per `deploy-vm.yml` header). Live `runtime-version.json` says the currently served build came from run `45045586806`, commit `eb352e4`, generated `2026-11-22T16:49:46Z` (Section 5) |
| Deploy inventory | 3,861 files, 4,476,098,083 bytes — from the live `manifest.json` itself, measured 2026-11-23 (Section 2) |
| GitHub Pages | Recorded as frozen at run #213 (2026-10-14). NOT re-verified from the sandbox in this lane — taken from the task brief / prior records |

### 1b. Cost state — UNVERIFIED, and the records contain no evidence either way

The task brief's cost line — `"$300 Oracle credit unverified, $0 spent"` — is
still unverified after this audit, and it cannot be upgraded from the sandbox:

- A grep of all four source records plus the whole `bannon-424-merge-prep/`
  directory found **zero** mentions of `$300`, trial credit, Always Free,
  free tier, tenancy, shape, OCPU, region, or billing for the Oracle account.
  The `$300` figure appears nowhere in the workspace records I could search;
  there is no invoice, console screenshot, tenancy ID, shape, or spend figure
  on file. It is a claim with no source attached, not a measured fact.
- From the sandbox I cannot check it: SSH to `132.145.194.139` is reset by the
  egress proxy (re-verified in prior records, exit 255 via `198.19.0.1:3128`);
  there is no `oci` CLI in the sandbox (`which oci` returns nothing) and no
  `~/.oci` config directory. There is no Oracle credential or console access
  in this lane, and none was requested.
- The VM's shape, OCPU/RAM, boot-volume size, region / availability domain,
  tenancy type (Free Trial vs Always Free vs Pay As You Go), sign-up date,
  credit balance, and expiry date are all **unknown**.

### 1c. What Oracle's own rules say happens when the $300 credit runs out

This is general Oracle policy (Oracle Free Tier FAQ and "What Happens When the
Promotion Expires", docs.oracle.com, read via web search 2026-11-23) — it
describes the rules, it does **not** tell us which bucket this VM sits in:

- The $300 Free Trial credit lasts **30 days or until the credits are used up,
  whichever comes first**. After that there is a **30-day grace period** to
  upgrade. During grace you can keep using paid resources but cannot create
  new paid ones.
- **Always Free resources survive trial expiry** — if they are within the
  Always Free limits, the account stays active and they keep running with no
  interruption. Paid resources provisioned with trial credit are **reclaimed
  (deleted)** if you do not upgrade during the grace period.
- The Always Free compute allowance (as of Oracle's June 2026 cut, per Oracle
  docs and 2026 reviews) is **2 OCPUs / 12 GB RAM total on Ampere A1 Flex**
  (1,500 OCPU-hours + 9,000 GB-hours/month), plus 2 AMD micro instances,
  200 GB block volume, and 10 TB/month outbound data transfer.
- **The A1 trap — the dangerous case:** if the tenancy has **more than 2 OCPUs
  / 12 GB total across all Ampere A1 instances** when the trial ends, Oracle
  says **all existing A1 instances are disabled and then deleted after
  30 days unless you upgrade** — not just the excess, all of them. So the
  life-or-death question for this VM is a single number: is it at or under
  2 OCPU / 12 GB?
- **Idle reclamation (separate risk, applies to Always Free too):** Oracle may
  reclaim an Always Free instance it deems idle — roughly, CPU and network
  under 20% at the 95th percentile over 7 days, and memory under 20% on A1
  shapes. A game server that is only hit occasionally could look idle by that
  measure. Converting to Pay As You Go stops idle reclamation, and costs $0
  while usage stays inside Always Free limits (per Oracle docs / community
  guides) — but that is an owner decision, not something this lane can do.
- Free accounts stay active only if used within the past 60 days (per Oracle
  docs); accounts idle 30+ days may be deemed abandoned and become eligible
  for suspension/termination.

Applied to Bannon, honestly: **if** the VM is an A1 instance at ≤2 OCPU /
12 GB, the most likely outcome at credit expiry is *nothing happens to the
game* — it keeps running on Always Free. **If** it is bigger than that, or
is a paid shape, or the boot volume exceeds 200 GB, the VM is disabled at
trial end and deleted 30 days later unless the owner upgrades. **If** it is
idle for long stretches, it can be reclaimed even as Always Free. None of
those three branches can be resolved without the console. Do not assume the
safe branch.

### 1d. Exact open questions — need the VM itself or the owner's Oracle console

1. Tenancy type right now: Free Trial, Always Free, or Pay As You Go? Sign-up date? Trial expiry date / credit remaining?
2. Instance shape and size: A1 Flex or AMD? How many OCPUs / how much RAM? (The ≤2 OCPU / ≤12 GB question decides the A1 trap.)
3. Boot volume size (≤200 GB Always Free?) and total block storage; region / availability domain / home region.
4. Is the runner `oracle-bannon` online/idle right now? (Browser check: GitHub → mhvnsnt/Bannon → Settings → Actions → Runners. Last known good run was 2026-11-19; the live build is from 2026-11-22, so *something* deployed on 2026-11-22 — but that does not prove the runner is up today.)
5. Current disk free on the VM (`df -h`): the only recorded figure is "~15 GB free on 2026-11-20" in `deploy-vm.yml`. Nothing current exists.
6. Is there a backup/snapshot of `/var/www/bannon/` or of the VM anywhere? No backup is mentioned in any record read. (If the VM is deleted, the 4.48 GB deploy is recoverable from the repo only if the repo holds every deployed file — the deploy tree is built from the repo, but the merged GLB picks and clips are not all on main yet; see Section 2.)
7. Who owns the Oracle account / whose card is on file, and does the owner have console access handy? (Needed for Q1–Q3 and for any upgrade decision.)

## 2. What the VM holds — inventory + disk picture

### 2a. Deploy inventory (measured from the live server, 2026-11-23)

Live `manifest.json` (200, 370,136 bytes, `application/json`) reports:

- **3,861 files, 4,476,098,083 bytes (~4.48 GB)** — matches the "~4.48 GB"
  figure in the records exactly.
- Engine: `BANNON_v150.html`, 5,614,597 bytes, sha256
  `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`.
- `missing_referenced` (files the deploy references but does not contain):
  `assets/BANNON_mocap_full_data.json` and `assets/audio/dbz.m4a` — 2 files.
  (The streaming record additionally lists 2 dead arena FBXs and
  `buc/titantron.jpg` as dead references; those were not re-checked live here.)

Breakdown by type (from `bannon-2k26-streaming.md` §3b, which measured the
deployed tree — not re-measured live in this lane, no per-file listing was
pulled):

| Type | Size | Files |
|---|---|---|
| GLB | 2,330.9 MB | 327 |
| FBX | 1,670.8 MB | 202 |
| JSON | 379.5 MB | 1,606 |
| `.jgz` | 28.2 MB | 1,446 |
| PNG | 20.0 MB | — |
| Audio | 35.7 MB | 15 |
| Engine HTML + rest | ~61 MB | — |

Note the FBX bulk: 1.67 GB of FBX ships in the deploy. Whether the live game
ever fetches those FBXs (vs the GLBs) is not established in the records —
if they are never fetched, that is ~37% of the deploy doing nothing for the
phone, but it still costs disk and deploy time.

### 2b. Growth — how fast is it growing?

No time series exists in the records, so no growth *rate* can be stated.
What can be said:

- The last deploy (2026-11-22) is the 4.48 GB figure. The merge-prep record
  says the repo's full clone is ~6.26–9.6 GB and a full checkout ~8 GB, so
  the repo is substantially bigger than the deploy tree.
- **The PR #424 merge will grow the deploy.** Merge-prep G4: the 124 conflict
  GLBs total 488.8 MB on main vs 661.1 MB on web; keeping the recommended
  sides lands at ~655.9 MB — a **net +~167 MB** on the GLB set. G5: the
  merged clips manifest is 234 rows / 232 unique files, 217.5 MB unique
  bytes; main has only 97 rows, so roughly **+135 clip files** land
  (the streaming record notes 137 mod clip files still 404 on the live
  server — they ride the merge). Combined, expect the post-merge deploy to
  be roughly **4.48 GB + ~0.17 GB (GLBs) + ~0.1–0.2 GB (new clips) ≈
  4.7–4.9 GB**, before any P1 decimation cuts (which would shrink GLBs) or
  new content. That is an estimate from the merge tables, not a measurement.
- The `manifest.json` on the live server is itself the deploy inventory
  (3,861 files) and is wrongly linked as the Web App Manifest (see §2c) —
  it must stop being the manifest link, but it is a useful inventory source.
- No record gives a disk-growth trend (e.g. weekly deploy sizes), so there
  is no date at which the disk fills. That trend needs the VM (`df` history
  does not exist; at minimum record `df -h` at each deploy — the deploy job
  already prints it, but nobody is collecting it).

### 2c. Disk headroom — the thinnest number in the whole audit

- Only figure on record: **~15 GB free on 2026-11-20** (`deploy-vm.yml`
  header). No current figure exists anywhere I could read, and the sandbox
  cannot run `df` on the VM.
- The deploy job's own arithmetic (in `deploy-vm.yml` env comments): sparse
  checkout + git objects peak at ~7.5 GB (3.7 GB tree measured 2026-11-21),
  job deletes them at the end. The 12 GB guard leaves >4 GB for everything
  else at peak. So the job is *designed* to need 12 GB free and will refuse
  below that — but if the disk has drifted below 12 GB since 2026-11-20
  (e.g. a leftover checkout, which already filled the disk once on
  2026-11-21), deploys stop (see failure table, F1).
- The VM "also serves the arcade site" (per `deploy-vm.yml` header) — the
  disk is shared with at least one other site, whose size is not recorded.
- **Bottom line:** headroom is unknown today. The next deploy's guard output
  (`free on workspace filesystem: X GB`) is the cheapest true reading, and
  it is only visible in the Actions run log.

### 2d. The live engine file — stale, confirmed again

- Served: **5,614,597 bytes**, sha256 `cb20104b…5c` (full hash in §5),
  **Last-Modified Sun, 22 Nov 2026 16:49:46 GMT**, ETag `"6b031d2a-55ac05"`.
  Identical to the "stale" figure in every prior record — the live build has
  not changed since 2026-11-22. It is the pre-merge, pre-anim-live engine
  (ring kit + chop only; CLIPS v1.0.0; 27 mod moves and CDG2 not live).
- `runtime-version.json` confirms the provenance: repository `mhvnsnt/Bannon`,
  branch `main`, commit `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1`, run
  `45045586806`, generated `2026-11-22T16:49:46Z`, surface `oracle-vm`.
  Note: main has since moved to `4f02c164` (PR #427) and beyond, so the live
  build is at least 2+ commits behind main even before PR #424 lands.
- The anim-live engine (`BANNON_v150.animlive.html`, 6,447,335 B, sha
  `ea566b3e…`) exists only as a file on branch `muse/web-upgrade` (commit
  `73c7a8a`) and in the workspace — it is NOT on the VM and NOT live.
- Extra flag from live measurement: served `index.html` is only **1,971
  bytes** (200, Last-Modified same 2026-11-22 16:49:46 GMT). The integrity
  script (`scripts/verify_integrity.cjs`, per the merge-machine record)
  requires `index.html` to be ≥39,000 lines carrying `BANNON_DNA` — a
  1,971-byte file cannot be that. Either the live `index.html` is a stub/
  redirect page (likely — the directory listing at `/bannon/` also returns
  a 1,971-byte page), or the integrity requirement reads a different
  `index.html` than the one served. This needs one look at the served
  bytes to resolve; it is noted here, not concluded. It is consistent with
  the "BANNON Integrity" check failing, but it is not proof of the cause.

## 3. Deploy pipeline — step by step (from the actual workflow file)

File: `.github/workflows/deploy-vm.yml`, 7,098 B, read from main
(`4f02c164`) via the GitHub connector this session. Header comment is quoted
in substance below; steps are the file's own steps.

- **Trigger:** `push` to branch `main` only, plus `workflow_dispatch`
  (manual run button — works because the file is on the default branch).
- **Concurrency:** group `deploy-vm`, `cancel-in-progress: true` — a second
  push cancels a running deploy.
- **Permissions:** `contents: read`. **Runner:** `runs-on: [self-hosted]`
  (i.e. `oracle-bannon` on the VM). **Timeout:** 90 minutes.
- **Guard constant:** `MIN_FREE_GB: '12'`.

Steps, in order:

1. **Remove any checkout a previous run left behind.** Wipes
   `$GITHUB_WORKSPACE` contents and `$RUNNER_TEMP/bannon-site`. (Added after
   the 2026-11-21 incident: the first version left a ~7 GB sparse checkout
   behind and the VM ran out of disk — "No space left on device", the runner
   could not even write its own log.)
2. **Disk guard — never fill the VM.** `df --output=avail -B1G` on the
   workspace filesystem. Below 12 GB: prints a warning, sets `go=0`, and
   the job **exits green (success) with a warning** — a skipped deploy
   looks like a pass. At/above 12 GB: `go=1`, job proceeds.
3. **Sparse, blob-less checkout** (`actions/checkout@v4`, `fetch-depth: 1`,
   `filter: blob:none`, cone mode off). Initial sparse set is only:
   `/BANNON_v150.html`, `/BANNON_v150.src.html`, `/manifest.json`, `/src/`,
   `/scripts/`, `/tools/hosting/`, `/.gitattributes`. No full clone — a full
   clone pulls ~6.26–9.6 GB and is explicitly forbidden by the design.
4. **Setup Node 20** (`actions/setup-node@v4`).
5. **Gates the deploy must not skip.** `node scripts/build_web.cjs --check`
   — the "dist must be the build of its source" check (the landmine that
   broke main for 2.5 months). If this fails, the deploy stops here.
6. **Check out exactly what ships.** Runs
   `python3 tools/hosting/build_deploy_tree.py --repo $GITHUB_WORKSPACE --list`
   to get the deploy path list, then `git sparse-checkout add --stdin` to
   widen the checkout to exactly those paths. `du -sh` printed.
7. **Build the deploy tree (hard links — no second copy).** Runs
   `build_deploy_tree.py --repo … --out $RUNNER_TEMP/bannon-site --link`,
   then verifies: `$OUT/BANNON_v150.html` is non-empty, `cmp` says it is
   byte-identical to the repo file, `assets/vendor/three.min.js` is
   non-empty. Writes `$OUT/runtime-version.json` with repository, branch,
   commit SHA, run ID, timestamp, surface `oracle-vm`.
8. **Publish to `/var/www/bannon` (local rsync on the VM).** 
   `rsync -a --delete --chmod=Du+rwx,go+rx,Fu+rw,go+r $OUT/ /var/www/bannon/`
   — local rsync, **no SSH key, no secret in the repo**. Uses `sudo -n`
   only if `/var/www/bannon` is not writable by the runner user. `--delete`
   means files removed from the deploy tree are deleted from the live site.
   Then deletes the staging tree and prints `df -h /var/www/bannon`.
9. **Smoke-check what nginx actually serves.** Computes sha256 of the repo
   engine and of `curl http://127.0.0.1/bannon/BANNON_v150.html` — they
   **must be equal** or the job fails. Checks `runtime-version.json`
   contains the pushed SHA. Checks `assets/vendor/three.min.js` and
   `assets/ring/bannon_ring.glb` return HTTP 200 from localhost. Prints
   `LIVE: http://132.145.194.139/bannon/ @ <SHA>`.
10. **Delete this run's checkout (always).** `if: always()` — removes the
    staging tree and the whole workspace checkout whatever happened, then
    prints `df -h`. This is the step that prevents a repeat of the
    2026-11-21 disk-full incident.

What the pipeline does **not** do: it does not run the integrity check
(`integrity.yml` is a separate workflow, on GitHub-hosted runners — see §4,
F5); it does not gzip or set cache headers (nginx config, P0-5, is a VM
change outside this workflow); it does not back anything up; it does not
notify anyone on a skipped (guard) deploy, because the guard exit is green.

## 4. Failure table — what breaks, what the owner sees, fix

| # | Failure | What the owner sees | Fix |
|---|---|---|---|
| F1 | **Disk fills / drops below 12 GB free.** Causes: leftover checkout (already happened 2026-11-21), deploy tree growth (post-merge ~4.7–4.9 GB), arcade site growth, logs. | **Game still plays — but on a stale build, silently.** The guard exits green with a warning, so GitHub shows a green deploy run and no deploy happens. The owner sees nothing change after a merge; the live link keeps serving the old engine. No error page, no alert. | Free space on the VM (`df -h`, clear old checkouts in the runner workspace, prune logs / arcade files) or grow the volume, then re-run the workflow (workflow_dispatch). Long-term: collect the guard's free-GB number from every run; alert on it; consider moving the runner workspace off the same volume as `/var/www/bannon`. |
| F2 | **Disk actually full (0 bytes) mid-deploy.** | **Game down or half-deployed.** rsync fails partway; nginx may serve a mix of old/new files or fail to write; the runner cannot even write its own log (as on 2026-11-21). Worst case the site 500s. | Same as F1, plus re-run the deploy to completion once space exists (`--delete` rsync makes a re-run converge to the right tree). The `always()` cleanup step is the standing guard — do not remove it. |
| F3 | **Bandwidth / egress.** Always Free gives 10 TB/month outbound; the deploy is 4.48 GB server-side (egress is per-download, not per-deploy — deploys are local rsync, $0 network). A phone cold load pulls ~5.6 MB engine + fighters/clips on demand; the roster preload bug pulls 1,023 MB. | Owner sees slow loads (already the case: ~5 min to first input, <1 FPS — but that is the engine/load bugs, not the VM's bandwidth). No bandwidth cap has been observed; no record of egress metering. | No VM fix needed at this scale. If egress ever approached 10 TB/month (it would take ~2M full cold loads), the fix is the streaming design (fetch only the match's pieces) — already the plan — not a bigger pipe. **Unverified:** actual monthly egress is not measured anywhere. |
| F4 | **Runner `oracle-bannon` goes offline** (VM rebooted, runner process dead, runner updated/removed, GitHub token expired). | **Game still plays — on whatever build is already deployed — but nothing new ever lands.** Pushes to main trigger `deploy-vm.yml`, the job sits queued ("waiting for a runner") forever, then times out. No error on the live site; the owner only notices when a merged fix never appears. The merge-424 job (which also runs on this runner) cannot run either — the whole merge route dies with it. | Restart the runner service on the VM (`systemctl` / runner `run.sh` — exact unit name needs the VM; not recorded here), or check the runner in GitHub Settings → Actions → Runners. Fallback if the runner cannot be revived: Codespaces for the merge (120 core-hours/month free, check quota first) and a manual deploy from another machine with SSH — both need the owner/browser. **Detection gap:** nothing watches the runner; the only signal is a deploy that never completes. |
| F5 | **GitHub billing/spending-limit block.** Message: "recent account payments have failed or your spending limit needs to be increased." Blocks **GitHub-hosted** runners: the "BANNON Integrity" check (run #6353, commit `73c7a8a`) fails in ~3 s with no steps run. | **Deploys: unaffected.** Self-hosted jobs kept running through the 2026-10 billing block (Nov 19 run succeeded) and the live build is from a 2026-11-22 self-hosted run. The owner sees: the game deploys fine, but PR #424 shows a failing/red Integrity check, and the merge button may be blocked if that check is required. Two different systems, two different fates — do not conflate them. | Fix the GitHub billing/spending limit (owner: payment method / spending limit in GitHub Settings → Billing), **or** move the Integrity check onto the self-hosted runner so it no longer needs hosted minutes. Either is an owner decision; the deploy path needs neither. Note: GitHub Pages is separately frozen at run #213 (2026-10-14) — same billing era, same cause family, not re-verified here. |
| F6 | **VM stopped / terminated.** Stopped (owner/Oracle stops it): game down entirely — connection refused/timeout on the live link, nothing loads. Terminated/deleted (trial-expiry reclaim, idle reclaim, or manual delete): same, plus **the deployed 4.48 GB and any VM-only state are gone**. | **Game down.** Phone PWA shows nothing (no service worker, no offline shell — sw.js 404s today). The owner sees a dead link. | If stopped: restart the instance from the Oracle console (or `oci` CLI), then check the runner comes back and re-run a deploy to confirm. If deleted: re-provision a VM in the home region (Always Free capacity is often unavailable — may need retries/off-peak), reinstall nginx + runner, re-deploy from main. **Prevention:** confirm the VM is inside Always Free limits (Section 1d Q2) before the trial ends; keep the runner/deploy healthy so the instance does not look idle; keep a copy of the deploy off the VM (the repo is the copy, once PR #424 lands — until then, web-side files exist only on the branch). |
| F7 | **nginx down / misconfigured, VM up.** | Game down (connection refused / 502) while the VM itself is fine; deploys may still "succeed" (rsync lands files, smoke check via `127.0.0.1` fails, so the job goes red — this one at least is visible). | Restart/reload nginx on the VM; check `nginx -t` and the site config. Note P0-5 (gzip for `.js`/`.json` + Cache-Control) is still an unapplied nginx change — the config is edited on the VM, not in the repo. |
| F8 | **Deploy job fails at the `build_web.cjs --check` gate or the smoke check.** | Game still plays on the previous build; the deploy run goes red in Actions. Owner sees the merged change never arrive. | Fix the source/dist mismatch (do not bypass the gate — it exists because a stale dist broke main for 2.5 months), or fix the served-vs-repo sha mismatch (usually a stale nginx cache or a partial rsync), then re-run. |
| F9 | **No TLS (plain HTTP).** The live link is `http://`, not `https://`. | Works today, but: no service worker can ever register on a plain-HTTP origin except localhost (SW requires a secure context), browsers may warn, and "Add to Home Screen"/PWA install is impossible over HTTP. This is a hard blocker for any future PWA, and a soft trust issue now. | Add TLS (Let's Encrypt via certbot on the VM, or Cloudflare in front). Needs the VM/console. Not urgent for play, blocking for PWA — and the owner has put the phone app last, so this is a "before PWA" item, not a "now" item. |
| F10 | **No backup.** No backup/snapshot of the VM or `/var/www/bannon/` is mentioned in any record. | Nothing visible until F6 happens — then the loss is total for anything VM-only. | Decide what is VM-only (nginx config, runner config, any files deployed outside the repo tree) and copy it into the repo or an off-VM backup. The deploy tree itself is rebuildable from main once PR #424 is merged; before that, the web branch is the only copy of the anim-live engine. |

## 5. Live-link measurements (this session, from the sandbox)

Measured 2026-11-23 13:20–13:22 GMT (08:20–08:22 EST) with `curl` from this
sandbox. All times GMT unless noted.

| Check | Result |
|---|---|
| `GET /bannon/BANNON_v150.html` (HEAD) | **200 OK**, `nginx/1.24.0 (Ubuntu)`, `Content-Type: text/html`, `Content-Length: 5614597`, `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`, `ETag: "6b031d2a-55ac05"`, `Accept-Ranges: bytes`, `Cross-Origin-Embedder-Policy: require-corp`, `Cross-Origin-Opener-Policy: same-origin`, `Connection: close`. **No `Cache-Control` header.** |
| `GET /bannon/BANNON_v150.html` (full) | **200, 5,614,597 bytes in 3.39 s** from the sandbox. sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c` — matches the recorded stale build exactly. |
| Same URL with `Accept-Encoding: gzip` | **200, `Content-Encoding: gzip`**, ETag becomes weak `W/"6b031d2a-55ac05"`, no `Content-Length` (chunked). **HTML does gzip.** (Perf record says 5.6 MB → 2.09 MB gzipped.) |
| `GET /bannon/assets/vendor/three.min.js` with gzip | **200, 603,445 bytes, `Content-Length: 603445`, NO `Content-Encoding`** — `.js` does **not** gzip, confirming P0-5. `Last-Modified: Sun, 22 Nov 2026 16:49:13 GMT`, ETag `"6b031d09-93535"`. No `Cache-Control`. |
| `GET /bannon/roster_movesets.json` | **404** (path as probed; the file may live under a different path in the deploy — not chased further). |
| `GET /bannon/manifest.json` | **200, 370,136 bytes, `application/json`** — the deploy inventory: 3,861 files, 4,476,098,083 bytes, engine sha `cb20104b…`, `missing_referenced: ["assets/BANNON_mocap_full_data.json", "assets/audio/dbz.m4a"]`. No `Cache-Control` noted. |
| `GET /bannon/runtime-version.json` | **200**: `{"repository":"mhvnsnt/Bannon","branch":"main","commit":"eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1","run":"45045586806","generatedAt":"2026-11-22T16:49:46Z","surface":"oracle-vm"}` |
| `GET /bannon/` | **200, 1,971 bytes** (same size as `index.html`, same Last-Modified) — the directory root serves a small page, not the game. |
| `GET /bannon/index.html` | **200, 1,971 bytes** — see the flag in §2d: far too small to be the ≥39,000-line file the integrity script requires. Needs one look at its bytes to resolve. |
| `GET /bannon/sw.js` | **404** — no service worker (confirms L6 / P2-12). |
| `GET /bannon/clips-manifest.json` | **404** — the merged 234-row manifest is not live (rides PR #424). |
| `GET /bannon/3F4D42E950B75DE4.json` (CDG2 attacker clip) | **404** — not live (rides PR #424). |

Summary of the live state: the server is up, nginx answers fast, the engine
is byte-identical to the 2026-11-22 stale build, HTML gzips but `.js`/`.json`
do not, nothing carries a `Cache-Control` header, there is no service worker,
and the post-merge files (clips manifest, CDG2 clip) are still 404 as expected
before the merge.

## 6. What this audit could not verify (recap for the coordinator)

1. VM shape/size/region/tenancy, trial expiry, credit balance, spend — needs the Oracle console (Section 1d).
2. Current disk free, disk size, and what else shares the volume (arcade site size) — needs the VM or the next deploy run's guard output.
3. Runner `oracle-bannon` online status right now — needs the browser (GitHub Settings → Actions → Runners).
4. Why the Integrity check fails (which sentinel / index.html) — needs the browser (latest Integrity run log) or the runner; run #6353's failure is the billing block, not a file error, per the corrected record — do not re-diagnose it as a code failure.
5. Monthly egress / bandwidth use — no measurement exists anywhere.
6. Whether the served 1,971-byte `index.html` is a stub or the integrity script reads a different file — needs one read of the served bytes.
7. GitHub Pages frozen at run #213 — taken from the brief, not re-verified here.

## 7. Bottom line for the coordinator

- The host is real, up, and deploying by itself on every push to main — the
  self-hosted runner on the VM is the whole deploy story, and it is
  **immune to the GitHub billing block** that kills hosted checks.
- The one thing that can silently kill the game is the **Oracle account
  state**: nobody has verified whether this VM is inside the Always Free
  limits (≤2 OCPU / 12 GB A1). If it is not, it is disabled at trial end
  and deleted 30 days later. That is the single highest-value check in
  this lane, and it can only be answered in the Oracle console.
- The second silent killer is **disk**: ~15 GB free was true on 2026-11-20,
  nothing current exists, and a below-12 GB disk makes deploys fail green
  (look successful, deploy nothing).
- The live build is confirmed stale again today (5,614,597 B, 2026-11-22
  16:49:46 GMT, sha `cb20104b…`), HTML gzips, `.js` does not, no cache
  headers, no service worker, clips manifest + CDG2 still 404 — all as the
  prior records said. Nothing in the live measurements contradicts them;
  the only new flag is the 1,971-byte served `index.html`.
