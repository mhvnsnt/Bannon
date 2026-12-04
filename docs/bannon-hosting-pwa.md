# Bannon — Hosting: free host server + playable website + continuous updates

Date: 2026-11-23. Coordinator synthesis of lane A (VM audit) and lane B
(free-host comparison). Lane records in `~/workspace/bannon-hosting-pwa/`:
`lane-a-vm-audit.md`, `lane-b-host-comparison.md`.

Owner's ask (2026-11-23): get a server — a host server that's free — that
can hold the full game, and get it where this can be a phone app, and where
the playable website can hold everything from the game and continue to be
worked on and updated.

**Owner redirect (2026-11-23 08:21 EST): the phone app comes LAST** — after
everything else is perfected, after everything works perfectly. So this
record settles the free host + website + continuous updates now. The PWA is
**design-only** in §6 — what it will look like when the time comes. No PWA
files were built, and the phone app does not hold up the hosting work.

**Owner question answered in here too (2026-11-23): does everything need to
be up on the Oracle server so the whole full game loads faster?** Short
answer: the full game is ALREADY on the Oracle VM — the live link serves
from it. Hosting alone does not make it faster. Speed comes from the phone
pulling only the match's pieces and keeping them saved (streaming + cache),
not from where the files sit. §5 explains it in full.

## 1. What the host is today — the audit

The game lives on an **Oracle VM at 132.145.194.139**, served by
**nginx/1.24.0 (Ubuntu)** from `/var/www/bannon/`. Live link:
`http://132.145.194.139/bannon/BANNON_v150.html` (plain HTTP, no TLS).
A self-hosted GitHub runner, **oracle-bannon**, lives on that same VM and
deploys every push to main by local rsync — no SSH needed.

### What it holds (measured from the live server, 2026-11-23)

- **3,861 files, 4,476,098,083 bytes (~4.48 GB)** — the deploy inventory,
  read from the live `manifest.json` itself.
- GLB 2,330.9 MB (327 files) · FBX 1,670.8 MB (202 files) · JSON 379.5 MB
  (1,606) · `.jgz` 28.2 MB (1,446) · PNG 20.0 MB · audio 35.7 MB (15) ·
  engine HTML + rest ~61 MB.
- **The FBX bulk is suspect: 1.67 GB — 37% of the deploy — and nothing in
  the records establishes the live game ever fetches those FBXs** (vs the
  GLBs). If they are never fetched, that is ~37% of the deploy doing
  nothing for the phone while still costing disk and deploy time.
- Engine served today: **5,614,597 bytes, sha256 `cb20104b…`, Last-Modified
  2026-11-22 16:49:46 GMT — stale, unchanged**, pre-merge, pre-anim-live
  (ring kit + chop only). Live `runtime-version.json` says it came from
  run `45045586806`, commit `eb352e4`, branch `main`. Main has since moved
  on (PR #427, `4f02c164`), so the live build is 2+ commits behind main
  even before PR #424 lands.
- Post-merge the deploy grows: ~+167 MB GLBs + ~0.1–0.2 GB new clips →
  **~4.7–4.9 GB** (estimate from the merge tables, before any decimation
  cuts that would shrink GLBs).
- Live measurements this session: HTML gzips (5.6 MB → ~2.09 MB), but
  **`.js` does not gzip** (`three.min.js` served 603,445 bytes raw) and
  **nothing carries a `Cache-Control` header**. No service worker
  (`sw.js` 404). Clips manifest + CDG2 clip still 404, as expected before
  the merge. Two files the deploy references are missing:
  `assets/BANNON_mocap_full_data.json` and `assets/audio/dbz.m4a`.
- **New flag:** the served `index.html` is only **1,971 bytes** — far too
  small to be the ≥39,000-line file the Integrity check expects. Either
  it is a stub/redirect page or the check reads a different file. Needs
  one look at the served bytes; noted, not concluded.

### The deploy pipeline (from the real `.github/workflows/deploy-vm.yml`)

Push to `main` only (plus a manual run button). Self-hosted runner,
90-minute timeout, concurrency group `deploy-vm`:

1. Wipe any checkout a previous run left behind (after the 2026-11-21
   incident, when a leftover ~7 GB checkout filled the disk and the runner
   could not even write its own log).
2. **Disk guard: refuse below 12 GB free** — but it **exits green
   (success) with a warning**, so a skipped deploy looks like a pass.
3. Sparse, blob-less checkout (only the engine, `.src`, `manifest.json`,
   `src/`, `scripts/`, `tools/hosting/` — no full clone; a full clone is
   ~6.26–9.6 GB and explicitly forbidden).
4. Node 20. Gate: `node scripts/build_web.cjs --check` (the "dist must be
   the build of its source" check — the landmine that broke main for
   2.5 months; never bypass it).
5. Widen the checkout to exactly the deploy-tree paths, build the tree
   with hard links (no second copy), verify the engine byte-identical,
   write `runtime-version.json`.
6. Publish with **local rsync `--delete`** to `/var/www/bannon/`.
7. Smoke-check: sha256 of the repo engine must equal sha256 of
   `curl http://127.0.0.1/bannon/BANNON_v150.html`, or the job fails.
8. Delete the checkout, always.

What it does **not** do: no integrity check (separate workflow, hosted
runners), no gzip/cache headers (nginx config — a VM change), no backup,
no alert on a skipped (guard) deploy.

### Cost state — UNVERIFIED, and this is the biggest open question

The "$300 Oracle credit, $0 spent" line has **zero evidence anywhere in
the records** — no invoice, console screenshot, tenancy ID, shape, or
spend figure. The VM's shape, OCPU/RAM, boot-volume size, region, tenancy
type, sign-up date, credit balance, and expiry are all **unknown**, and
the sandbox cannot check them (no SSH — reset by the egress proxy; no
`oci` CLI; no Oracle credential).

Oracle's own rules (docs.oracle.com, read 2026-11-23):

- The $300 trial lasts **30 days or until used up**; then a 30-day grace
  period. **Always Free resources survive trial expiry** if they are
  inside the Always Free limits. Paid resources are **reclaimed
  (deleted)** if you do not upgrade during grace.
- Always Free compute: **2 OCPUs / 12 GB RAM total on Ampere A1 Flex**,
  plus 2 AMD micro instances, **200 GB block volume**, **10 TB/month
  outbound**.
- **The A1 trap:** if the tenancy has **more than 2 OCPUs / 12 GB total
  across all A1 instances** when the trial ends, Oracle disables **all**
  A1 instances — not just the excess — and deletes them after 30 days
  unless you upgrade. So the life-or-death question is one number: is
  this VM at or under 2 OCPU / 12 GB?
- **Idle reclamation (applies to Always Free too):** Oracle may reclaim an
  instance it deems idle — roughly CPU and network under 20% at the 95th
  percentile over 7 days, memory under 20% on A1. A game server hit only
  occasionally could look idle. Converting to Pay As You Go stops idle
  reclamation and costs $0 while usage stays inside Always Free limits —
  but that is an owner decision.
- Free accounts stay active only if used within the past 60 days.

Honest reading: **if** the VM is an A1 at ≤2 OCPU / 12 GB, the most
likely outcome at credit expiry is *nothing happens* — it keeps running
on Always Free. **If** it is bigger, or a paid shape, or the boot volume
exceeds 200 GB, it is disabled at trial end and deleted 30 days later.
**If** it sits idle, it can be reclaimed even as Always Free. None of the
three branches can be resolved without the Oracle console.

### Disk — the second quiet risk

Only figure on record: **~15 GB free on 2026-11-20**. Nothing current
exists. If free space drops below 12 GB, deploys stop — and because the
guard exits green, **the game keeps playing the old build silently and
GitHub shows a green deploy run**. The next deploy's guard output
("free on workspace filesystem: X GB") is the cheapest true reading, and
it is only visible in the Actions run log. The VM also serves the arcade
site — the disk is shared with at least one other site, size unrecorded.

### Failure table (what breaks, what the owner sees, fix)

| # | Failure | What the owner sees | Fix |
|---|---|---|---|
| F1 | Disk fills / drops below 12 GB free | Game still plays — on a **stale build, silently**. Green run, no deploy, nothing changes after a merge. | Free space on the VM, re-run the workflow. Long-term: collect the guard's free-GB number from every run; alert on it. |
| F2 | Disk actually full (0 bytes) mid-deploy | Game down or half-deployed; rsync fails partway. | Same as F1, then re-run the deploy (rsync `--delete` converges). |
| F3 | Bandwidth / egress | Nothing observed. Always Free gives 10 TB/mo (~2,232 full loads/mo); deploys are local rsync, $0 network. Monthly egress is not measured anywhere. | Streaming design (fetch only the match's pieces) if it ever mattered — already the plan. |
| F4 | Runner `oracle-bannon` goes offline | Game still plays on the deployed build, **but nothing new ever lands**. Pushes queue "waiting for a runner" forever. The whole merge route dies with it. | Restart the runner on the VM; check GitHub Settings → Actions → Runners. Fallback: Codespaces for the merge (check quota first). **Detection gap:** nothing watches the runner. |
| F5 | GitHub billing/spending-limit block | **Deploys: unaffected.** Self-hosted jobs kept running through the Oct 2026 billing block (Nov 19 run succeeded; live build is from a Nov 22 self-hosted run). What the owner sees: the game deploys fine, but PR #424 shows a failing/red Integrity check. | Fix the GitHub billing/spending limit, **or** move the Integrity check onto the self-hosted runner. Owner decision; the deploy path needs neither. |
| F6 | VM stopped / terminated | **Game down** — dead link. If deleted, the deployed 4.48 GB and any VM-only state are gone. | Restart from the Oracle console; if deleted, re-provision (Always Free A1 capacity is often unavailable — may need retries/off-peak), reinstall nginx + runner, re-deploy from main. **Prevention:** confirm the VM is inside Always Free limits before the trial ends; keep a copy of the deploy off the VM (the repo is the copy, once PR #424 lands). |
| F7 | nginx down / misconfigured, VM up | Game down (refused/502); deploy goes red at the smoke check — at least this one is visible. | Restart/reload nginx on the VM. P0-5 (gzip for `.js`/`.json` + Cache-Control) is still an unapplied nginx change. |
| F8 | Deploy fails at the `build_web.cjs --check` gate or smoke check | Game plays on the previous build; run goes red; the merged change never arrives. | Fix the source/dist mismatch (do not bypass the gate), or the served-vs-repo sha mismatch, then re-run. |
| F9 | **No TLS (plain HTTP)** | Works today, but: **no service worker can ever register on plain HTTP** (SW requires a secure context), browsers may warn, PWA install impossible over HTTP. Hard blocker for any future PWA. | Add TLS (Let's Encrypt via certbot on the VM, or Cloudflare in front). "Before PWA" item, not a "now" item — the owner put the phone app last. |
| F10 | No backup | Nothing visible until F6 happens — then the loss is total for anything VM-only. | Decide what is VM-only (nginx config, runner config, files deployed outside the repo tree) and copy it into the repo or an off-VM backup. |

## 2. Free hosts compared — real limits, checked 2026-11-23

Limits below are from the official docs/pricing pages read 2026-11-23
(GitHub Pages, Cloudflare Pages, Cloudflare R2 — read directly). Netlify,
Vercel, Render, Firebase, Backblaze, Bunny rows are from their official
pages as quoted in secondary summaries dated Oct–Nov 2026 — re-check on
the official page before any money or migration decision. Nothing is
guessed. **Correction to the brief: Cloudflare Pages allows 20,000 files
per site on Free, not 25,000** (official limits page, updated
2026-11-19).

| Host (free tier) | Max site / storage | Max single file | Bandwidth / month | Builds / deploys | File-count limit | HTTPS |
|---|---|---|---|---|---|---|
| GitHub Pages (Free) | Published site **≤ 1 GB** | Git blocks > 100 MB | **100 GB/mo, soft** | 10 builds/hr, soft; deploy timeout 10 min | No published cap | Yes |
| Cloudflare Pages (Free) | No total-GB cap published | **25 MiB per file, all plans** | **Unlimited** static requests | **500 builds/mo**, 1 at a time, 20-min timeout | **20,000 files/site** | Yes |
| Cloudflare R2 (free tier — object storage, **not a website host**) | No bucket-size cap; **free allowance 10 GB-month/mo** | **5 TiB per object** | **Egress free, unlimited** | n/a | Unlimited objects | Yes (via custom domain) |
| Netlify (Free, credit-based) | No total-GB cap published | No per-file cap published; a directory fails past 54,000 files | **300 credits/mo total, 20 credits/GB** | Production deploy 15 credits each; **when credits run out, all sites pause until next cycle** | 54,000 files/directory | Yes |
| Oracle VM (Always Free — current host) | **200 GB block storage** | **No file-size cap** | **10 TB/mo outbound** | n/a — deploys are whatever you run on the box | None | Yes (own cert) |
| Oracle Object Storage (Always Free) | **20 GB combined**; 50,000 API req/mo | No cap published | Counts against 10 TB/mo | n/a | No published cap | Yes |
| Vercel (Hobby, $0) | Blob 1 GB; deployment storage billed $0.10/GB-mo **above 10 GB** | No cap published | **100 GB/mo**; 1M requests/mo | 100 deployments/day | No published cap | Yes |
| Render (Hobby, $0) | Static sites "always free" | No cap published | **5 GB/mo**, then $0.15/GB — or free services **suspended for the month if no payment method is on file** | 500 build min/mo | No published cap | Yes |
| Firebase Hosting (Spark) | **10 GB stored** | No cap published | **360 MB/day** (~10.8 GB/mo) | No cap published | No published cap | Yes |
| Backblaze B2 (first 10 GB free) | No bucket cap; free allowance first 10 GB | Multi-TB objects supported | **Egress free up to 3× stored/mo**, then $0.01/GB | n/a | Unlimited | Yes (via CDN) |
| Bunny (bunny.net) | **NO free tier — disqualified.** 14-day trial only, then pay-as-you-go, $1/mo minimum | n/a | $0.01/GB EU/NA | n/a | — | Yes |
| GitHub Releases (asset-delivery fallback only, **not a website host**) | No total size / bandwidth limit (per GitHub docs) | **< 2 GiB per asset**; max 1,000 assets/release | Unlimited | n/a | 1,000 assets/release | Yes |

### Gotchas that matter for Bannon

- **GitHub Pages + a private repo is disqualified twice over.** Pages is
  available in *public* repos on GitHub Free, and in private repos only on
  Pro / Team / Enterprise. Bannon is private. On Free, Pages is not even an
  option unless the repo is made public (owner decision, not taken) or the
  account pays for Pro. Pages is also **frozen at run #213
  (2026-10-14)** for this repo — cause not yet found; until it is cleared,
  Pages is not a live option regardless of limits.
- **Cloudflare Pages / Workers 25 MiB cap is per file on every plan,
  including paid.** Any single GLB, clip pack, texture, or audio file over
  25 MiB cannot live on Pages at any price. Whether any Bannon file exceeds
  that is **unknown** — needs the file inventory (largest-file list).
- **R2's free tier is an allowance, not a cap.** R2 will happily store
  more than 10 GB — it bills $0.015/GB-mo above 10 GB. There is no hard
  stop; the bill is the stop. A card on the Cloudflare account is what
  decides whether overage is possible at all.
- **Netlify's 300 credits are a hard pause, not a bill.** Free cannot buy
  more credits. A heavy month ends with *every* site on the account
  paused until the next cycle.
- **Vercel Hobby is personal, non-commercial only**, and caps are hard
  stops. If Bannon ever earns money, Hobby is out by its own terms.
- **Render's free web services sleep after 15 min idle** (~1 min cold
  start); Render's own docs say do not use free instances for production.
- **Oracle trial vs Always Free.** The $300 / 30-day trial credit is
  separate and expires; Always Free resources have no time limit. If the
  tenancy ever held > 20 GB in Object Storage when a trial ends, Oracle's
  own terms say *all* objects are deleted, not just the excess — keep
  Object Storage under 20 GB unless the account is upgraded.

## 3. Single-host verdict — with arithmetic

Game = 4.48 GB (4,480 MB). Question: can ANY single free host hold the
whole game as a website?

| Host | Test | Arithmetic | Verdict |
|---|---|---|---|
| GitHub Pages | Site ≤ 1 GB | 4.48 ÷ 1 = **4.48× over**; shortfall **3.48 GB** | **FAIL** — and blocked twice over anyway (private repo on Free; frozen at run #213). |
| Cloudflare Pages | 20,000 files; 25 MiB/file; no total-GB cap | Total GB does not fail on paper. But: (a) any file > 25 MiB fails — unknown; (b) file count > 20,000 fails — unknown (clip JSONs alone may be in the thousands); (c) a 4.48 GB deploy re-uploaded on every push risks the 20-min build timeout. | **NOT PROVEN** — cannot certify without the file inventory. Likely fail on file size and/or count. |
| Netlify Free | 300 credits/mo | 300 ÷ 20 credits/GB = **15 GB/mo max** = **3.3 full 4.48 GB loads/mo** if zero deploys happened. One deploy = 15 credits, so 20 deploys alone = the whole month. One full game load ≈ **90 credits**. | **FAIL in practice** — a few loads/deploys eat the month, then the site pauses. |
| Vercel Hobby | 100 GB transfer; storage billed above 10 GB | 100 ÷ 4.48 = **22 full loads/mo** max. Storage is 4.48 GB today (under 10 GB), but growth past 10 GB is not free. | **FAIL as a durable single host** — survives a quiet month, breaks on real use and growth; also non-commercial-only. |
| Render Hobby | 5 GB bandwidth/mo | 5 ÷ 4.48 = **1.1 full loads/mo**. One full download nearly exhausts the month. | **FAIL.** |
| Firebase Spark | 10 GB storage; 360 MB/day | Storage passes (4.48 < 10 GB). Bandwidth: 0.36 ÷ 4.48 = **0.08 full loads/day** — less than one full load per day. | **FAIL on bandwidth.** |
| Oracle VM (Always Free) | 200 GB block; 10 TB outbound | Storage: 4.48 ÷ 200 = **2.2% used**, 195.5 GB headroom. Bandwidth: 10,000 ÷ 4.48 = **~2,232 full loads/mo**. No file-size or file-count cap. | **PASS — the only website host that passes as-is.** This is why the game already lives there. |
| Oracle Object Storage | 20 GB; 50k req/mo | Storage: 4.48 ÷ 20 = 22% used. But object storage, not a website host, and 50k requests/mo is tight if the game fetches hundreds of files per session. | **PASS on size, FAIL as a standalone website host.** |
| Cloudflare R2 free tier | 10 GB-month free; unlimited egress; 5 TiB/object | Storage: 4.48 ÷ 10 = **44.8% of the free allowance**, **5.52 GB headroom** before the first billable GB. Egress unlimited — bandwidth never binds. | **PASS on storage — but R2 is not a website host.** It needs Pages / Workers / a VM in front to serve HTML. |
| Backblaze B2 free | First 10 GB free; egress free to 3× stored | Storage: same 44.8% of free 10 GB. Egress: 3 × 4.48 = **13.4 GB/mo**, i.e. **~3 full loads/mo** before $0.01/GB. | **PASS on storage, FAIL on egress for real use** — worse than R2. Backup option only. |
| GitHub Releases | < 2 GiB/asset; 1,000 assets/release; no total/bandwidth cap | 4.48 GB fits easily split into ≤ 2 GiB assets. | **PASS on capacity — but not a website host**, and using Releases as a game CDN is off-label; emergency fallback, not the plan. |

**Bottom line: no single free static host holds the whole game as a
website. The two things that *can* hold the bytes — the Oracle VM's disk
and R2 — are one website host (the VM) and one object store (R2). That is
why the answer has to be a split, with the VM as the anchor.**

## 4. Recommended arrangement

**Keep the Oracle VM as the primary host and origin of truth** — the full
game stays on its disk, updates flow push-to-main → the `oracle-bannon`
self-hosted runner on the same box → nginx serves the live site, and the
phone picks up each new version on next load with no reinstall — **and
mirror it to Cloudflare as the CDN front: the shell (engine ~5.6 MB plus
UI, well under 100 MB) on Cloudflare Pages and the ~4.4 GB of GLB / clip /
texture / audio assets on Cloudflare R2 (45% of its 10 GB free tier,
egress free), behind one asset-base URL**, so that if the VM ever goes
down or needs to move, the Pages + R2 copy is already live and can be
promoted to primary by flipping that URL, while until then the VM remains
the single place merges land and the runner runs.

Why this order, not Pages + R2 as primary today: the VM already holds the
whole game, already serves the live link, already runs the merge/deploy
runner the whole PR #424 route depends on, and has no file caps to trip
over. Moving primary hosting now would mean rewriting asset URLs, CORS,
cache, and the deploy pipeline before the file inventory (largest file,
file count) has even proven Pages can hold the shell — and the owner has
just said the phone app comes last, so there is no deadline forcing a
migration. The Pages + R2 mirror buys the CDN bandwidth and the fallback
without risking the working live site, and it is free today on both halves.

### The split, with sizes

Design principle: **small, fast-changing shell on the CDN static host;
big, slow-changing bulk on the object store / VM; one asset-base URL the
engine reads, so the split is a config change, not a rewrite.**

| Part | Lives on | Size | Why there |
|---|---|---|---|
| **Shell** — `index.html`, engine HTML (~5.6 MB), UI/CSS/JS, small icons and UI textures (PWA manifest + service worker join this later, §6) | **Cloudflare Pages** (Free) | **~5.6 MB engine + shell files; estimate < 100 MB total** — engine is the only measured piece; the rest of the shell is unmeasured and must be confirmed by the file inventory. Even at 100 MB it is far under any cap, *provided* the shell file count is in the hundreds and no shell file exceeds 25 MiB (both need confirmation). | Unlimited bandwidth, 500 builds/mo (~16/day — far more than merge cadence), global CDN, custom domain + HTTPS free, deploys straight from git. The shell is what changes on every push, so it belongs where deploys are cheapest. |
| **Big assets** — all GLB models, clip JSONs, textures, audio (everything that makes the game 4.48 GB) | **Cloudflare R2** (Standard, free tier) as the CDN copy; **Oracle VM disk as the origin of truth** | **~4.38–4.47 GB** (4.48 GB total minus a < 100 MB shell). **44–45% of R2's 10 GB free allowance**, leaving **~5.5 GB headroom** before any storage bill. | R2 is the only free object store here with unlimited free egress *and* a 5 TiB per-object cap — no GLB can outgrow it, and players downloading gigabytes never incur a bandwidth bill. B2's 3× egress cap (~3 full loads/mo) rules B2 out as primary. Oracle Object Storage (20 GB) is too small as the game grows and its 50k req/mo cap is tight. |
| **Overflow / growth** | If R2 passes 10 GB: first billable GB costs $0.015/mo (Standard). At 15 GB total the bill is (15 − 10) × $0.015 = **$0.08/mo**; at 20 GB, **$0.15/mo**; at 50 GB, **$0.60/mo** — tiny, but *not $0*. Under the free-only rule, decide in advance: either cap R2 at 10 GB and keep the overflow on the VM (200 GB disk), or accept the small bill. Do **not** open a second R2 bucket/account to chase a second free 10 GB — the free tier is per account, not per bucket. | — | Keeps the free-only promise honest: the split is free *today* (4.48 GB < 10 GB), with a named tripwire at 10 GB. |

**What the split requires (work, not money):** the engine must load big
assets from an asset-base URL (R2 custom domain) instead of relative
paths next to the engine, with CORS set on the R2 bucket, long cache
headers + content-hash/versioned filenames so the phone picks up new clips
without a reinstall, and a deploy step that uploads *only changed* assets
to R2 (Class A ops: 1M free/mo — a full re-upload of thousands of files
on every push would burn this; changed-files-only sync is required). The
shell deploy (Pages) and the asset sync (R2) must be **one pipeline, not
two manual steps**, or updates will drift.

**What is NOT yet proven for this split:** (1) exact shell size and file
count; (2) largest single asset file; (3) total file count — if the
*shell alone* is > 20,000 files, Pages fails even for the shell and the
shell stays on the VM; (4) whether the engine's asset paths are already
base-URL-driven or hard-coded relative (determines the size of the
rewrite).

### Split vs keeping everything on the Oracle VM

| | Oracle VM alone (today) | Cloudflare Pages shell + R2 assets (split) |
|---|---|---|
| Holds the whole game? | Yes — 4.48 GB is 2.2% of 200 GB disk; no file-size/count caps. | Yes, as a pair — shell < 100 MB on Pages, ~4.4 GB on R2 (45% of free 10 GB). Neither half alone holds it as a website. |
| Bandwidth | 10 TB/mo free (~2,232 full loads/mo). Single region — no CDN; a phone far from the region downloads slowly. | Pages bandwidth unlimited; R2 egress free/unlimited; global CDN edge. Best bandwidth story of any free option here. |
| Continuous updates | Push to main → self-hosted runner on the same box → deploy. One machine, one path, no extra accounts. The merge route already depends on this runner. | Push to main → Pages build (500/mo) + R2 changed-files sync. Two destinations, one pipeline to build and keep in sync. Faster global propagation once built, more moving parts. |
| Control | Full nginx control, headers, caching, MIME types, redirects, the runner, cron, logs — everything on one box. | Pages/Workers give header/redirect files and Workers for edge logic, but no shell, no cron on the box, no direct log access at free tier depth. R2 gives bucket CORS/cache config only. |
| What can break it | Single point of failure; idle-reclaim risk; home-region-only; if the VM dies or the account has a payment problem, the live site dies with it. No CDN means no edge cushion. | R2 free headroom is only ~5.5 GB — growth past 10 GB starts a (small) bill; Pages 20,000-file / 25 MiB caps; two services to keep in sync; a Cloudflare account problem would take down both halves at once (same vendor). |
| Cost today / at 2× size | $0 at 4.48 GB and at 8.96 GB (still 4.5% of disk). | $0 at 4.48 GB; $0 at 8.96 GB (still under R2's 10 GB free); first bill only past 10 GB in R2. |

## 5. Does putting everything on the server make the game load faster?

Owner's question (2026-11-23): does everything need to be up on the
Oracle server so the whole full game loads faster?

**The full game is already on the Oracle VM.** The live link serves the
whole 4.48 GB deploy from that box. Nothing is missing from the server
except the 137 mod clip files, which still return 404 — they ride the
PR #424 merge, not a hosting change.

So no — hosting alone does not make it faster, and "put everything up
there" is already done. The ~5-minute load and <1 FPS come from what the
phone is asked to do, measured in the performance record:

- The phone downloads + parses **all 105 characters (1,023.6 MB)** on the
  menu before anything is picked (roster preload) — and requests each
  wrestler's model twice at the same millisecond, throwing one parse away.
- The engine is one 5.6 MB HTML file that re-parses every load (no
  service worker, no cache headers, `.js` not gzipped).
- Match start rebuilds both fighters, compiles shaders at the bell, and
  fires 240 clip fetches / 71 MB in 30 seconds.
- At <1 FPS the problem is fill-rate (full PBR, bloom, 16 lights, 2048²
  shadows), not triangles or the server.

Speed comes from the streaming design (already written in
`bannon-2k26-streaming.md`): the VM is the disk, the phone cache is the
install, the live menu is the resident layer (arena + two wrestlers +
base clips, ~109k tris after geometry fixes), and a match is a handoff,
not a rebuild — clips load one at a time when a move is first thrown,
never the whole 71.1 MB corpus. Targets: first input <30 s, sustained
≥30 FPS at LOW/POTATO, match census ≈154k. The mirror in §4 helps the
*bandwidth* half of that (CDN edge, free egress); the *speed* half is the
streaming + cache work, and the PWA in §6 is the last piece of it.

## 6. Phone app — DESIGN ONLY (owner: last step)

No PWA files were built in this lane. This section is the design for when
the time comes — after everything else is perfected and works perfectly.

**What the phone app will be:** the same playable website, installed like
an app. A real PWA: installable from the browser ("Add to Home Screen"),
an offline shell, a service worker that caches the resident set, and a
manifest with real icons. It is **not** a store app and not a second
codebase — one website, installed.

**What it looks like on the phone:**

- Icon on the home screen (Bannon branding, 192×192 and 512×512 + a
  maskable icon, derived from the repo's branding images — 141/340 on
  disk; the exact source file is picked at build time).
- Opens full-screen (display: standalone), no browser bar, straight into
  the live menu — arena + two wrestlers already there.
- First open after an update: the new version, with no reinstall and no
  re-download of everything — only what changed.
- Offline: the shell + resident set still open (the game needs its files;
  a match needs its two fighters' clips, which the service worker has
  cached from the last session).

**How it works (design):**

- **Manifest (real, not the deploy inventory):** `manifest.webmanifest`
  with name/short_name, `start_url` the live game URL, `display:
  standalone`, theme/background colors from the game's branding, and the
  icon set above. Today the manifest link wrongly points at the 4.48 GB
  deploy inventory (`manifest.json`, 370,136 B) — that link must be
  replaced, not fixed in place.
- **Service worker:** precaches the app shell (engine HTML + vendor JS +
  manifest) on install; cache-first versioned GLB/clip URLs for the
  resident set (menu arena + two fighters + base clips); network-first
  for the engine HTML so updates flow; **never precaches the whole
  4.48 GB inventory**; evicts old caches on a version change (one
  `CACHE_VERSION` string the deploy updates).
- **Update flow:** push to main → merge job → deploy (VM, §1) → service
  worker sees the new engine version on the next load → new files cached,
  old caches evicted → the owner opens the game and plays the new build.
  No reinstall, no manual update step.
- **Server pieces:** gzip/Brotli for `.js`/`.json`/`.html` and
  `Cache-Control` headers on the VM's nginx (P0-5 — a VM config change,
  not a repo file): immutable for versioned assets, no-cache for the
  engine HTML and manifest, correct MIME for `.webmanifest` and `.glb`.
- **Hard prerequisite — TLS.** The live link is plain HTTP today, and a
  service worker cannot register on a plain-HTTP origin. Before any PWA
  work: TLS via Let's Encrypt (certbot on the VM) or Cloudflare in front
  (which the §4 mirror already brings — another reason the mirror is
  worth building first).

**What the owner gets to DO differently once it lands:** install the
game on his phone like an app, open it from the home screen, play the
live build, and get every update automatically — no reinstall, no
re-download of the whole game, and the game still opens when the
connection is bad because the shell and the resident set are cached.

## 7. What is still blocked / open questions

Owner steps (none done by this lane — no sign-ups, no purchases):

1. **Oracle console (owner, highest value):** tenancy type right now
   (Free Trial / Always Free / Pay As You Go)? Sign-up date, trial
   expiry, credit remaining? VM shape — A1 Flex or AMD, how many OCPUs /
   how much RAM (the ≤2 OCPU / ≤12 GB question decides the A1 trap)?
   Boot volume size (≤200 GB?), region, home region. Object Storage
   under 20 GB? This one check decides whether the game can die at trial
   end.
2. **Cloudflare account (owner):** create / use the owner's Cloudflare
   account, enable Pages + R2, connect a custom domain to the R2 bucket
   for production asset serving (`r2.dev` is test-only and throttled).
   At sign-up, check whether Cloudflare asks for a payment method for R2
   overage protection — the owner decides whether to add one (with a $0
   spend cap / billing alert if available) or leave the account card-free
   and accept a hard stop at the free allowance. That choice decides what
   happens the day R2 passes 10 GB.
3. **Custom domain / DNS (owner, only if a domain is wanted):** Pages and
   R2 custom domains need DNS changes on the owner's domain; no domain
   was chosen here.
4. **Repo decision (owner, only if Pages is ever wanted as more than a
   mirror):** GitHub Pages on Free requires a public repo; Bannon is
   private. Making it public, or paying for Pro, is an owner decision —
   not needed for the VM-primary + Pages-mirror plan.

Things no lane could verify from the sandbox (need the VM, the console,
or the browser):

- Current disk free on the VM (only "~15 GB free on 2026-11-20" on
  record); what else shares the volume (arcade site size).
- Runner `oracle-bannon` online status right now (GitHub → Settings →
  Actions → Runners). Last known good run 2026-11-19; the live build is
  from 2026-11-22, so something deployed then — but that does not prove
  the runner is up today.
- Exact deploy inventory: total file count (live manifest says 3,861),
  largest single file, shell-only size and file count. These three
  numbers decide whether Pages can hold even the shell.
- Are engine asset paths already base-URL-driven, or hard-coded relative?
  (Size of the split rewrite.)
- Why GitHub Pages is frozen at run #213 (2026-10-14) — cause not found.
- Monthly egress / bandwidth use — no measurement exists anywhere.
- Why the served `index.html` is 1,971 bytes (stub, or the integrity
  script reads a different file).
- Whether the owner already has a Cloudflare account, and whether a
  custom domain exists for the game.
- The 1.67 GB of FBX in the deploy: does the live game ever fetch them?

## 8. Order of work (what happens next, in order)

1. **Owner checks the Oracle console** (§7.1) — the one check that
   decides whether the game can die at trial end. Everything else can
   wait; this cannot.
2. **VM hygiene now (no owner needed):** record `df -h` at every deploy
   (the job already prints it — start collecting it); confirm the
   runner is online; apply P0-5 nginx gzip/cache headers on the VM;
   decide what is VM-only and copy it into the repo or an off-VM backup.
3. **File inventory** (total count, largest file, shell size/count) —
   decides whether Pages can hold the shell and whether any file breaks
   the 25 MiB cap.
4. **Build the Cloudflare mirror** (Pages shell + R2 assets, changed-
   files-only sync, one pipeline) — free today, fallback if the VM dies.
   Needs the owner's Cloudflare account + custom domain (§7.2).
5. **PR #424 merge route continues independently** — the merge job runs
   on the same runner and the same VM; the hosting work does not block
   it and it does not block the hosting work. Buckets A and C are pushed;
   Bucket B + `model_sources.json` + the workflow file are still to go.
6. **Phone app (PWA) — LAST.** TLS first (§1, F9), then the manifest +
   service worker + nginx cache config per §6, after everything else is
   perfected and works perfectly.

## Sources

- Lane A record: `~/workspace/bannon-hosting-pwa/lane-a-vm-audit.md`
  (deploy-vm.yml read from main `4f02c164`; live curl measurements
  2026-11-23 08:20–08:22 EST; Oracle Free Tier FAQ / "What Happens When
  the Promotion Expires", docs.oracle.com).
- Lane B record: `~/workspace/bannon-hosting-pwa/lane-b-host-comparison.md`
  (GitHub Pages limits — docs.github.com; Cloudflare Pages limits —
  developers.cloudflare.com/pages/platform/limits, updated 2026-11-19;
  Cloudflare R2 pricing + limits — developers.cloudflare.com/r2, updated
  2026-10-30; Netlify, Vercel, Render, Firebase, Backblaze, Bunny via
  official pages as quoted in secondary summaries Oct–Nov 2026).
- `~/workspace/bannon-performance-fix.md` (PWA work as P2; load/FPS
  measurements; budgets).
- `~/workspace/bannon-2k26-streaming.md` (VM = disk, phone cache =
  install, live menu = resident layer).
- `~/workspace/bannon-424-merge-prep/merge-machine-route.md` (merge route,
  runner, billing block).
