# VM sweep Lane C1 — round 3 report (2026-11-21 ~12:00 EST / ~17:00Z)

## Step 1 — prior lane's deletions VERIFIED

### bannon-capture (8.3G) — VERIFIED, NOTHING LOST
The coordinator's "visuals LOST" concern was wrong: the capture branch has THREE
commits, not two. The missed middle commit **2733023a** (14:52:11Z, "Evidence: gore
capture frames + harness for mocap retarget fix (VM sweep C1)") landed 88 files:
- All 81 visuals under `docs/evidence/gore_capture_retargetfix_2026-11-20/frames/`
  — filename sets match the VM `cap-visuals.files` EXACTLY (comm: zero diff both ways).
  The 11 "unique" files (gore-gate 5 + probe-gore 6) are all there.
- Harness: `probe_gore.cjs`, `run_captures.sh`, `capture_before_after.cjs`,
  `capture_gore.cjs`, `capture_gore_retargetfix.cjs`, `package.json` + README.md.
- 5c224fd2 landed all 7 unique logs + sparse.log (8 files).
- Only unaccounted item: `package-lock.json` (generated lockfile, trivial/regenerable).
- Local workspace + full VM filesystem searched: no other copies needed — repo holds them.
- Branch tip on origin: 5c224fd29e0c8dd80a12e2d4a47eaedf5e3ca60d. PR #236 open.

### bannon-redeploy (608M) — VERIFIED except staged kaykit change (UNACCOUNTED, superseded)
- 29331f3b EXISTS on origin (API): full SHA 29331f3b87f57a08dee001ddcf2ba53f39520a3a,
  "deploy-2026-11-20: merge muse/web-upgrade-loadorder", parents 2bf2c80e + 1c17f1b3e364,
  2026-11-20T23:12:27Z. (Plain `git fetch <sha>` fails on GitHub for it — API was the route.)
- Deploy tip 9cfb506e confirmed on origin.
- Kaykit: at 29331f3b = blob 17982fb3 (8,988 B, same as web-upgrade tip); at 9cfb506e =
  blob ec7a4432 (20,452 B). Compare API: 29331f3b vs 9cfb506e DIVERGED (ahead 2, behind 2)
  — the deploy branch was rebuilt past the local line (7f5c83f7, single parent 2bf2c80e).
- The staged merge-resolution kaykit change is UNACCOUNTED at byte level (content died
  with the dir), BUT: both merge sides are on origin (29331f3b + parents), so the merge
  is reproducible; and the deploy rebuild superseded it (newer 20KB kaykit at the tip).
- Note: live /var/www/bannon kaykit (hash 64f40797, 20,904 B, mtime Nov 21 15:57Z) matches
  NEITHER tip — the live deploy is not a clean copy of deploy/web-upgrade/capture tips
  (live BANNON_v150.html 828d4efa also matches none). Not C1's call to reconcile.

### bannon-push-vm (153M) — VERIFIED
- d7a4ab44 == tip of origin/muse/web-upgrade-hosting. Deletion correct.

### A/B trees (46M) — VERIFIED except one staging HTML
- ab-ropefix: unique list EMPTY — every file matched repo blobs. VERIFIED.
- ab-old / ab-neweng 46 .jgz clips: content VERIFIED — all 46 names present as .jgz in
  live /var/www/bannon/assets/moves/clips/, and gunzipped content matches the landed
  JSONs in 64fe871e 46/46. (.jgz never lived in the repo: 0/46 blobs in all-blobs.txt;
  it is a gzip build artifact of the landed JSONs, regenerable.)
- ab-neweng BANNON_v150.html: UNACCOUNTED — unique vs 14:19 repo blobs, no hash recorded,
  cannot match to any commit. Staging variant only; canonical HTMLs exist on origin
  (web-upgrade 593e7966, deploy 0914dcf7, capture cdcca330).

## Step 2 — remaining dirs (all LANDED + DELETED)

Landing: branch **muse/vm-sweep-c1-evidence-2026-11-21** @
**9fa66ceb37b374fe2b32e0c680cd1677dc8bc3f9**, base muse/web-upgrade @ 2bf2c80e.
183 files, +67,283 lines, pure add. Gitleaks clean (0 findings, v8.21.2).
Push verified on origin (ls-remote tip == commit); 7 sample blobs hash-matched
on-disk sources vs the pushed branch. Largest file 517 KB; no splitting needed.
PR vs muse/web-upgrade: creation requested via GitHub connector at ~17:00Z;
approval card EXPIRED (~17:30Z, approval_expired, action not performed) — NO PR
EXISTS. Re-create from branch muse/vm-sweep-c1-evidence-2026-11-21
(head 9fa66ceb) vs muse/web-upgrade with the title/body used in this lane
(title: "VM sweep C1: land easymoves handoff + gamefeel/playtest evidence
(2026-11-21)").

Triage method: prior lane's 14:19 .unique lists re-checked per-blob against CURRENT
origin via promisor `git cat-file --batch-check` (lazy fetch proves origin existence;
sanity-tested with a known blob + a bogus hash). No files added to the 3 dirs since 14:19.

| Dir | Size | Unlanded found | Landed | Deleted |
|---|---|---|---|---|
| bannon-easymoves | 398M | 1 file: docs/handoff/web-upgrade-easymoves.md (60KB). Other 12/14 unique (both HTMLs, 4 move maps, all tools/bricks) already on origin. 1 .pyc = bytecode trash, not landed. | handoff doc @ docs/handoff/ | YES |
| gamefeel | 78M | 9 dist evidence files (1.06MB). Brick/gate/injector already on origin. package.json/lock trivial (rapier+playwright deps), not landed. | docs/evidence/vm-sweep-c1-2026-11-21/gamefeel/ | YES |
| bannon-playtest | 386M | 68 logs/JSONs + 8 probe tools (1.19MB); 96 PNGs + 10 JSONs in dist (40MB). gore-ropefix/ 0 unique (all on origin). | logs @ .../playtest-ropefix/logs/, tools @ tools/harness/, PNGs+JSONs @ .../playtest-hosting/ | YES |
| sweep-c2r-bannon | 3.3G | None. 3 local branches == origin tips (research d87457c6, web-upgrade 2bf2c80e, c1-evidence 9fa66ceb). 0 untracked, 0 stash. | n/a (working clone) | YES |
| sweep-c2r-ppp | 3.5G | None. 2b28570b == origin probe-branch tip; local main behind origin (nothing unique). 0 untracked, 0 stash. | n/a | YES |
| ppp-c2 | 2M | None. main @ 05572f6, behind origin/main 7d71890b. 0 untracked, 0 stash. | n/a | YES |

Intentionally NOT landed (documented in the pushed README):
- 23 .webm Playwright captures (~326 MB) from the hosting playtest runs — same runs
  as the landed PNGs/JSONs; regenerable by re-running the harness.
- package.json/lock scaffolding, node_modules, dist build output, __pycache__.

## Freed this round
~7.7G by my deletions (3.5G ppp clone + 3.3G bannon clone + 398M + 386M + 78M + 42M
staging + 2M). VM disk: 7.6G free before deletions → 20G free after (other lanes
also freed space in the same window; disk swung 3.7G→14G→8.5G→20G during the lane).

## Evidence / scripts
- VM: /home/ubuntu/sweep-work/c1r3-verify.txt, c1r3-verify2.txt, c1r3-verify3.txt,
  c1r3-verify4.txt, c1r3-triage2.txt, c1r3-triage3.txt, c1r3-stage.txt,
  c1r3-push.txt, c1r3-delete.txt, c1r3-*.landed/unlanded, c1r3-manifest.tsv,
  c1r3-gitleaks.json (0 findings).
- Local: ~/workspace/bannon-vm-sweep/bannon-git/c1r3-*.sh, lost-file-search.txt (empty).

## Untouched (per brief)
bannon-v2-playtest, sweep-land, /data/2k, /var/www, qBittorrent, FitGirl bins.
