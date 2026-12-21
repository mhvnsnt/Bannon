# Bigger-than-standard machine, free — research + chosen route (2026-12-14)

Problem: Overgrowth parts are 8,148.6 MB in `alt-sources/overgrowth`
(REPO_UNPACKED_AUDIT.md), extracted tree ~16 GB. The old
`extract-retail.yml` path held parts + reassembled zip + extracted tree
at once: ~8.1 + 8.1 + 16 = **~32 GB peak** on a runner whose
*guaranteed* disk is 14 GB. Boss law: free routes only.

## CHOSEN (implemented in workflows/extract-retail.yml)

**Streaming / matrix slice extraction on the standard runner. No bigger
machine needed.**

1. **Plan job** — sparse-fetch only `alt-sources/overgrowth`, move parts
   out, delete the clone (parts exist exactly once), stream-reassemble
   the zip **deleting each part as it is consumed** (peak ≈ zip size,
   never parts+zip), read the zip central directory only
   (`zipfile.infolist()`, the `unzip -l` equivalent — no member data
   touched), bin-pack members first-fit-decreasing into slices of
   ≤ `slice_mb` (default 2,000 MB) uncompressed. Outputs `plan.json` +
   member manifest as a small artifact. This job alone is also the
   `list`-mode deliverable.
2. **Slice jobs** — one matrix job per slice (`max-parallel: 2`, matrix
   built from the plan job's output; GitHub caps a matrix at 256 jobs,
   we need ~8). Each leg re-fetches parts, stream-reassembles the same
   way, verifies the zip sha256 against the plan, extracts **only its
   slice's members** streamed in 1 MB chunks (sha256 while writing, CRC
   verified by zipfile on read-to-EOF, path-traversal guard), deletes
   the zip, publishes that slice, runner discarded.
3. **Oversize member** (> slice_mb) gets its own slice and is streamed
   straight into 95 MB `.partNNN` chunks — never materialised whole.
4. **Publish per slice**: artifact per slice
   (`extract-overgrowth-slice-NNN-files`, retention default **1 day**)
   or sibling-repo chunked commit (`extracted/overgrowth/slice-NNN/`,
   files >95 MB split, push-race rebase-retry ×5). The full extracted
   tree never exists on any one machine.

Peak disk per slice job: zip 8.1 GB + slice 2.0 GB + ~1 GB margin
≈ **11.1 GB < 14 GB guaranteed**. Preflight checks *measured* free disk
and fails loudly; a bonus step deletes unused preinstalled toolchains
(Android/.NET/GHC/toolcache) but that reclaim is **not** counted in the
budget. Trade-off, stated plainly: each slice leg re-downloads the
8.1 GB parts (~8 legs ≈ 65 GB transfer for ~16 GB extracted) and legs
run 2 at a time. Compute is free on standard runners in a public repo;
see cost caveats below.

Local proof (2026-12-14): embedded plan/slice Python extracted from the
YAML and run against a synthetic split-zip (5 members incl. one 3 MB
oversize member at 1 MB slice cap): 3 slices planned, parts deleted as
consumed, zip deleted after extract, all member bytes recovered exactly
(oversize member via chunk reassembly). YAML parses; no actionlint on
this VM, and no live GitHub run yet — first real run is the on-screen
proof still owed.

## Evidence — routes considered

### 1. GitHub standard runner (the chosen base)
- `ubuntu-latest`: public repo 4 vCPU / 16 GB RAM, private 2 vCPU /
  8 GB RAM, **14 GB SSD either way** (GitHub-hosted runners reference).
  Standard runners are **free in public repositories**; private repos
  draw on the plan allowance ($12/mo Free ≈ 2,000 Linux minutes at
  $0.006/min since the Jan 2026 price cut).
- Reality vs guarantee: public runners often sit on a 150 GB disk
  (~90 GB free), private on 75 GB (~14 GB free), but GitHub guarantees
  only 14 GB and public jobs have been seen starting with ~19 GB free.
  Design to 14 GB; treat anything more as luck.
- Deleting preinstalled toolchains (Android SDK ~11 GiB, .NET ~5.4,
  toolcache ~5.3, Haskell ~3.6) frees 10–30+ GB — used as bonus only.
- **Artifact storage is the one meter**: $0.25/GB-month past a 500 MB
  account allowance (Free), billed hourly, minimum retention 1 day.
  16 GB of slice artifacts kept 1 day ≈ $0.13 past allowance; kept
  30 days ≈ $4. Without a payment method uploads can *block* once the
  500 MB quota is hit instead of billing. Hence retention-days=1
  default, download-and-delete same day, or `publish=sibling` for $0
  storage (needs `ARCHIVE_REPO_TOKEN` secret; sibling repo will hold
  ~16 GB chunked — watch GitHub repo-size guidance).
- Sources: https://docs.github.com/actions/reference/runners/github-hosted-runners ·
  https://latchkey.dev/learn/cost/github-actions-pricing-explained ·
  https://www.lesstep.com/github-actions/errors/no-space-left-on-device/ ·
  https://leanopstech.com/blog/github-actions-storage-billing/ ·
  https://docs.github.com/en/actions/reference/limits (256-job matrix cap)

### 2. GitHub larger runners — REJECTED (never free)
- 2-core/75 GB SSD $0.006/min, 4-core/150 GB $0.012/min, up to
  96-core/2,040 GB $0.252/min (Linux x64; arm64 cheaper).
- **"Larger runners are not free for public repositories"** — billed
  even there. Only for **organizations on Team/Enterprise Cloud**,
  payment method required, Actions spending limit must be > $0.
  Personal/Free account cannot use them at all. Dead end under boss law.
- Sources: https://superci.dev/blog/github-actions-larger-runners ·
  https://runs-on.com/github-actions/larger-runners/ ·
  https://latchkey.dev/learn/cost/github-actions-larger-runners-pricing

### 3. GitHub Codespaces — viable manual fallback, not the route
- Personal Free: **120 core-hours + 15 GB-month storage/month**
  (60 h on 2-core); Pro 180 / 20. Machines 2-core/8 GB/**32 GB disk**
  up to 32-core/128 GB/128 GB. Storage metered $0.07/GB-month past
  quota; a 32 GB codespace deleted after a day costs ~1 GB-month.
- Killers for direct use: a codespace clones its repo — Bannon is
  ~101 GB, far over the 32 GB smallest disk (a prior Codespace on it
  sat building >21 min). Workaround: create the codespace from a tiny
  empty repo, then sparse-clone only `alt-sources/overgrowth` inside.
  32 GB fits parts+zip+extracted only with the same streaming deletes.
  Interactive/manual, idle timeout 30 min default, 12 h session cap —
  a hand tool, not an automated pipeline. No-tap law also weighs
  against it as the primary route.
- Sources: https://docs.github.com/en/billing/concepts/product-billing/github-codespaces ·
  https://appstackinsider.com/insights/github-codespaces-pricing/

### 4. Oracle Always Free A1 — best true bigger machine, long-term
- Ampere A1 Flex + **200 GB total block storage** (boot+data) + 10 TB/mo
  egress, $0 indefinitely within limits. As a **self-hosted Actions
  runner** GitHub charges nothing, and 200 GB swallows Overgrowth
  whole with room to spare. This is the right permanent home for
  big extractions *once provisioned*.
- Caveats found 2026: Oracle halved the Free-Tier A1 allowance in
  June 2026 (2 OCPU / 12 GB on Free Tier; 4 OCPU / 24 GB allowance
  reported on Pay-As-You-Go tenancies) — sources conflict, verify on
  the tenancy before resizing. A1 capacity is often "out of host
  capacity" in busy regions; idle Always-Free instances can be
  reclaimed; ARM64 only. Boss's current Oracle box is the paid E5
  trial ending Dec 17 with the A1 migration still unresolved — so this
  route is **not available today without provisioning work**, which is
  exactly why slicing ships now and Oracle is the follow-up.
- Sources: https://leanopstech.com/blog/oracle-cloud-always-free-limits/ ·
  https://www.paramdrishti.com/blog/oracle-cloud-free-tier-explained/ ·
  https://vinhthang.dev/posts/upgrade-oracle-always-free-arm-4-ocpu-24gb-payg-zero-cost/

### 5. Kaggle / Colab — REJECTED for this job
- Kaggle: CPU session 4 cores / ~30 GB RAM, 12 h sessions, **20 GB
  saved output** (`/kaggle/working`) + larger ephemeral scratch,
  ~30 GPU-h/week. Colab free: ~12–13 GB RAM, ~70–100 GB ephemeral
  disk (unpublished, varies), ≤12 h sessions, nothing persists.
- Both could physically hold the extraction in scratch, but: manual
  notebook babysitting, ephemeral disks, 20 GB Kaggle output cap is
  tight against 16 GB extracted + archive, getting 8.1 GB of parts in
  and 16 GB out means uploading retail game data to a third-party
  notebook service (Colab terms disallow file-hosting-style use), and
  none of it automates or lands output in the repos. Wrong tool.
- Sources: https://omniai.blog/en/google-colab-vs-kaggle ·
  https://fastero.com/blog/kaggle-vs-colab ·
  https://github.com/shubhampandey567/ascent/blob/HEAD/docs/research/2026-09/notes/free-compute-apis.md

### 6. Streaming extraction techniques (used in the chosen route)
- List without extracting: zip central directory (`unzip -l` /
  `zipinfo -1` / Python `zipfile.infolist()`) — instant, no member
  data read. Selective extract: only named members
  (`unzip -p`, `7z e -so`, or `zipfile.open()` streamed) inflate.
- Split parts across matrix jobs + artifact-per-slice (above) is what
  turns one 32 GB-peak job into ~8 jobs of ~11 GB peak each.

## Caveats / open items (headline, not footnote)

- **Repo visibility**: task brief said "Bannon public repo"; workspace
  memory says Bannon is private and Bannon-play is the public one.
  Slicing fits the 14 GB disk either way. Cost differs: public =
  standard-runner compute free/unlimited; private = minutes draw on
  the $12/mo Free allowance (~2,000 Linux min; ~8 slice legs + plan
  should fit easily, but it is not unlimited) and the runner is
  2 vCPU / 8 GB RAM. Confirm which repo this workflow lands in.
- **Artifact meter**: see §1. Default retention 1 day; sibling publish
  is the true-$0 storage route once `ARCHIVE_REPO_TOKEN` exists.
- **Not yet run live**: synthetic local proof only. First real dispatch
  (`set=overgrowth, mode=list` first, then `mode=extract`) is the proof.
- **Oracle follow-up**: provision A1 (verify 2/12 vs 4/24 on the actual
  tenancy), register as self-hosted runner, then big sets can extract
  whole in one job. Slicing remains the fallback that needs nothing.
