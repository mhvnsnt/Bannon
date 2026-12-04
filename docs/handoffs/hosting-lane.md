# Handoff — Hosting lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner rule: phone app comes LAST — after everything else is perfected
(PWA is design-only until then).

## What this lane did
- Answered which free host holds the full game: **only the Oracle VM the game
  already lives on.** No single free static host can hold the whole 4.48 GB game.
  GitHub Pages fails (1 GB site cap; repo private; Pages frozen at run #213).
  Netlify's 300 free credits die in a few loads (one full game load ≈ 90 credits).
  Render 5 GB/month. Firebase 360 MB/day. Vercel 100 GB/month but personal
  non-commercial only + bills storage past 10 GB. Cloudflare R2 can hold the files
  (10 GB free, 45% used by the game, unlimited free downloads, 5 TB per file) but
  is not a website host by itself.
- Recommended: keep the Oracle VM as primary host + origin of truth (updates flow
  push-to-main → `oracle-bannon` runner on the same box → live site) — and mirror
  to Cloudflare: small shell (engine ~5.6 MB + UI, under 100 MB) on Cloudflare
  Pages + ~4.4 GB of models/clips/textures/audio on R2, behind one asset address.
  ~5.5 GB headroom in R2 before the first billable GB ($0.015/GB-mo; at 15 GB total
  that's $0.08/mo). The split needs the engine to load big assets from an
  asset-base URL with CORS, versioned filenames, changed-files-only sync.
- VM audit (live curl 2026-11-23 08:20–08:22 EST): nginx serving `/var/www/bannon/`,
  runner deploying on every push to main, deploy path immune to the GitHub billing
  block; live build confirmed stale. HTML gzips but `.js` does NOT (three.min.js
  served 603,445 bytes raw); nothing carries Cache-Control; no service worker;
  clips manifest + CDG2 clip still 404 (expected pre-merge).
- Flags: served `index.html` is only 1,971 bytes — far too small to be the file
  the Integrity check expects, needs one look at the served bytes; **1.67 GB of
  FBX (37% of the deploy) may never be fetched by the live game — unverified.**
- Two silent killers: (1) **Oracle account state is unverified** — zero evidence
  for the $300 credit, the VM's shape, or whether it's inside Always Free limits
  (≤2 OCPU / 12 GB); if bigger, Oracle disables all A1 instances at trial end and
  deletes them 30 days later — answerable only in the owner's Oracle console.
  (2) **Disk** — only "~15 GB free on 2026-11-20" on record, nothing current;
  below 12 GB free, deploys stop but exit green, so the game silently stays on
  the old build.
- **Putting everything on the server does NOT make it load faster** — the full
  game is already on the VM; speed comes from streaming + cache.
- Phone app (design only, LAST): hard prerequisite is TLS (a service worker cannot
  register on the plain-HTTP link today), then a real manifest + a service worker
  that caches only the resident set — never the whole 4.48 GB — + nginx gzip/cache
  config. **No PWA files were built by the hosting lane** (the fixes bucket carries
  sw.js + the manifest).

## What is landed vs what is still workspace-only
- Workspace record: `~/workspace/bannon-hosting-pwa.md` — staged as a doc by the
  land-everything sweep. No hosting files were built by this lane.
- Owner steps still blocked (only he can do these):
  1. Oracle console check (highest value): tenancy type, trial expiry/credit, VM
     shape, boot volume, region, Object Storage under 20 GB.
  2. Cloudflare account: Pages + R2, custom domain for the R2 bucket (`r2.dev`
     is test-only); decide at sign-up whether to add a payment method for overage
     protection or stay card-free with a hard stop at the free allowance.
- Order: Oracle console check first → VM hygiene (collect `df -h` at every deploy,
  confirm runner online, apply nginx gzip/cache headers, back up anything VM-only)
  → file inventory → Cloudflare mirror — with the PR #424 merge route continuing
  independently, phone app last.

## Next step
Owner does the Oracle console check. Then VM hygiene + nginx config via the merge
route. Cloudflare mirror after the merge lands.

## Owner rules that apply
- Phone app comes LAST. Do not build the app before the game itself is right.
- Do not add a payment method or budget without the owner (GitHub billing question
  is still open with him — fix the billing/spending limit, or move the Integrity
  check onto the self-hosted runner).
- The live link is the truth — done means he opens it and it works.
