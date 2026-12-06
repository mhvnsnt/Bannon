# NOT-YET-STORED — inventory verification (read-only, Step 1)

**Verified:** 2026-12-06 ~02:30 UTC (2026-12-05 ~20:30 CST). Read-only: no deletes,
pushes, merges, or modifications. Methods: GitHub API via `./gh.sh`
(`~/workspace/bannon-merge-coordinator/`), read-only SSH to the Oracle VM,
local `du --apparent-size` (quota is logical, ~143 GB — never `df`).

**Baseline:** `~/workspace/bannon-merge-coordinator/inventory-2026-12-05/2K26-INVENTORY-REPORT.md`
(measured 2026-12-06 00:37–01:52 UTC) + task-brief accounting figures (coordinator
6a72f3e6; the accounting final report file itself was **not located** in the
workspace — searched by name and for the coordinator id; figures below that come
only from the brief are marked `[brief]`).

## 0. Live state — verified this pass

| Check | Result |
|---|---|
| Bannon main | `ae5c21efb341a0287bf5228f5489a39378bbdd06` — Merge PR #688, "Lane 5: land KoC2/VPW2 verdict report", 2026-12-06T02:11:06Z. **Confirmed — matches expected `ae5c21ef`.** |
| WWE-2k-repo main | `8aeacbadc57b2699aca1cecc56cadac26b050ed5` — Merge PR #113, "Land 890 pair move previews (stage 5)", 2026-12-06T02:05:38Z. **Confirmed — matches expected `8aeacbad`.** |
| Oracle VM disk | `/dev/sda1` **290G total, 285G used, 5.4G free, 99%**. **Expansion NOT landed — still the 300 GB volume, not 500 GB.** (Browser task blocked on the Oracle password per coordinator log / MEMORY.md.) |
| VM du | `/data/2k/downloads` 110G; `/data/2k/extracted` 58G; `/home/ubuntu/2k22-lane3b` 40G; `/var/www` 49G (bannon 30G, bannon-v3 13G, bannon-v2 4.2G, arcade 3.5G); `/tmp` 9.7G |
| Workspace disk | **82G logical total** (`du --apparent-size`); quota ~143G → **~61G headroom** |

## 1. Summary — not-yet-stored (unique content)

| # | Item | Size (unique content) | Location | In a repo? |
|---|---|---|---|---|
| 1 | bf100 wave 2 (CAS/Arena/UI/MaterialLibrary/rest) | **~63 GB expanded** (inside 22.26 GB CAK) | VM: `/data/2k/extracted/2k26/bakedfile100.cak` (22,262,508,919 B) | NO |
| 2 | bf100 wave-1 remainder | **~9.18 GB** (Bannon chunks 5–25, 15,247 files); WWE full 11.37 GB / 26 chunks | VM: `/data/2k/extracted/2k26-subsets/bakedfile100-wave1/` (11G) + local incomplete copy (§8) | PARTLY — Bannon chunks 0–4 only (3,629 files); WWE: nothing |
| 3 | 124 staged videos ≥25 MB + bf100 3 clips | **8.5 GB + 146 MB** | VM: `2k26-subsets/bakedfile{90,56,57}/` + `bakedfile100-wave1/Animation/animbanks/` | NO |
| 4 | bf52 remainder | **6.52 GB expanded** (1.84 GB stored); 2,151 entries | NOT on disk anywhere — source is a sparse torrent copy (§4) | NO |
| 5 | bf01/bf03 full-extraction remainder | On-disk subsets 9.6G total; exact unlanded share **TBD by catalog-vs-repo diff** | VM: `2k26-subsets/bakedfile01/` 2.9G, `bakedfile03/` 4.2G, `bakedfile03-jsfb-decoded/` 2.5G | PARTLY — targeted subsets landed (§5) |
| 6 | Pair move previews — Bannon side | **314.58 MB** (890 files) | Local payload copy in `~/workspace/pair-previews-push/wwe2k/` | NO (WWE only, PR #113 merged) |
| 7 | MDickie Android APKs + SWF decompiles | **~672 MB** (APKs 294 MB + decompiled 15 MB + ffdec 50M + reports) | `~/workspace/mdickie-android-pulls/` (706M) | NO (no landing record found) |
| 8 | MINA decoder outputs | **37 MB** | `~/workspace/mina-decoder/` | NO (no landing record found) |
| 9 | YANM converter | **715 KB** | `~/workspace/yanm-converter/` | NO (no landing record found) |
| 10 | Snap German rebuild output | **376 KB** JSON (+ 29M workdir) | `~/workspace/snap-german-51396/` | NO — lane still active (§10) |
| 11 | unlock-2k26 lane residuals | **198 MB** total workdirs | `~/workspace/unlock-2k26/lane*/` | Payloads YES (PRs merged); residuals NO (§9) |
| 12 | Inventory / accounting reports themselves | <5 MB | `~/workspace/bannon-merge-coordinator/inventory-2026-12-05/`, `~/workspace/bf52-handoff.md` (copy), this file | NO (workspace-only; bf52 handoff itself IS in Bannon, see §4) |

**Total not-yet-stored, unique content: ~95–98 GB**, dominated by bf100 wave 2
(~63 GB expanded) + wave-1 remainder (~9.2 GB) + staged videos (~8.6 GB) +
bf52 remainder (6.5 GB) + bf01/bf03 on-disk subsets (up to ~9.6 GB, exact
unlanded share TBD). Non-file gaps (no bytes to land): reversals 2,195
unidentified of 2,432; CAMMoveData 5,596 TBD of 14,999 [brief]; bf51 good copy
+ bf60/61/80 + bf58 (see §4).

## 2. bf100 wave 2 — ~63 GB expanded, blocked on disk

- **Size/location:** full CAK 109,297 files / 74,399,151,870 B expanded; wave 2 =
  CAS 44.75 GB, Arena 8.11 GB, UI 4.23 GB, MaterialLibrary 3.79 GB, Pedestrians,
  Logo, rest (~63 GB expanded) [brief + VM handoff]. Still **inside the CAK**
  at `/data/2k/extracted/2k26/bakedfile100.cak` (22,262,508,919 B, SHA256 in
  `bf100-wave1-handoff.md`); nothing of wave 2 extracted yet.
- **In a repo?** NO.
- **Blocker:** VM disk (5.4G free). Unblock = land wave 1, then delete the bf100
  CAK (~21G) + the pushed wave-1 files (~11G) → ~32G free, then extract wave 2
  from the CAK **before** deleting it. (Knock-on ownership: the bf51 driver
  watch owns the trigger; see §11.)
- **Priority:** 2 — immediately after wave-1 remainder (§3).

## 3. bf100 wave 1 — remainder (Bannon chunks 5–25 + all of WWE)

- **Size/location:** wave-1 source on VM:
  `/data/2k/extracted/2k26-subsets/bakedfile100-wave1/` = **11G**
  (Animation 1.6G, Characters 9.3G, Belts 4.7M, `_textures.tdb` 2.2M) —
  18,877 files, 11,514,020,210 B expanded. Catalog gz
  `bakedfile100-catalog.json.gz` 5,776,799 B; handoff
  `bf100-wave1-handoff.md` (both in `/data/2k/extracted/`).
- **In a repo?** PARTLY. Bannon branch `muse/lane1-bf100-wave1` @
  `f0ce9992a4b62aa63d53a6e78fe130bc88926752` (chunk 4/25, 2026-12-06T00:51:25Z):
  **5 chunk commits (0–4), 3,629 files**. Chunk 5 partial: 600/727 blobs
  uploaded per push log, **no commit**. Chunks 6–25 untouched (14,520 files,
  ~8.74 GB). **Remaining for Bannon: 15,247 files, ~9.18 GB.** WWE-2k-repo:
  branch does **not exist**, nothing pushed, no PR in either repo.
- **Status (read-only, §10):** the API push lane is verified stopped; the
  git-protocol takeover lane is **STOPPED at an execution-risk gate**
  (2026-12-06 01:09 UTC, per `~/workspace/bf100-wave1-git/STATUS.md`).
  No pusher process, no tmux session for it on the VM; push log
  `/data/2k/extracted/lane1-bf100-wave1-bannon-push.log` last wrote
  00:55:41 UTC (checked 02:19 UTC — ~84 min silent, last lines are
  rate-budget sleeps). The bf51 watch cron is alive and reports
  `bannon=NONE wwe=NONE` (no wave-1 PR open) as of 02:14 UTC.
- **Local copy:** `~/workspace/bf100-wave1-git/` 9.6G apparent — **INCOMPLETE**:
  local `vm/bakedfile100-wave1/` holds **18,360 / 18,877 files (517 short)**;
  the rsync log ends in broken pipe / SIGINT at ~86%. Do not treat the local
  copy as a complete source; the VM dir is the source of truth.
- **Blockers:** (a) execution-risk go-ahead (or approved alternate route) for
  processing the cloned content; (b) GitHub API rate budget on the old route
  (Data API 5,000/hr; pusher self-throttles with long sleeps).
- **Priority:** **1 — first.** It unblocks the ~32 GB free that unlocks
  wave 2, bf51, and bf52-remainder work.

## 4. bf51 / bf52 / bf58 / bf60-61-80 — the corrupt-CAK chain

### bf52 remainder — 2,151 entries / 6.52 GB expanded — NOT stored, NOT on disk
- **Pulled set: LANDED.** Verified live: `assets/reference/wwe2k26/bakedfile52/`
  exists in **both** repo mains (Characters / Global / Props / `_textures.tdb`);
  the catalog `bakedfile52-catalog.json.gz` (169,275 B) **and** the handoff
  `bakedfile52-handoff.md` are in Bannon `assets/reference/wwe2k26/`. The
  364 pulled files (971 MiB) are stored.
- **Remainder (NOT in any repo): 2,151 entries, 6,516,705,592 B expanded
  (1,844,129,515 B stored)** — Characters 1,442 (3.92 GB), UI 670 (2.16 GB),
  MaterialLibrary 20 (0.34 GB), Particle 19 (0.09 GB). Textures only (no
  models/clips/moves); no Street Fighter / Jeff Hardy content.
- **Source state (re-verified live):** the only other CAK copy on the VM is the
  torrent copy at `/data/2k/downloads/2k26/WWE 2K26/bakedfile52.cak` —
  **sparse, 281 MB real** (`stat` Blocks 573704) **of 2,204,629,526 B
  apparent**. Its torrent (`WWE 2K26`, gamedrive) is **PAUSED at 191/16,429
  pieces (1.16%) since 2026-11-21**; the remainder's data is in the holes.
  `fg-01.bin` extraction fails (FreeArc "archive data corrupted", twice);
  the file is bit-perfect vs FitGirl's published MD5, so the corruption is in
  the release. Not in `fg-02.bin` / `fg-03.bin`; no other copy on the VM.
- **Blockers:** resume the gamedrive torrent with bf52-only priority (~1.9 GB
  to fetch) — needs go-ahead + WebUI access + seeds — then a pull-push-delete
  cycle (VM is 99% full; the 6.52 GB expanded remainder needs staging room).
- **Priority:** 3 — after wave 1 lands and frees disk. Same remedy class as bf51.

### bf51 good copy — NOT on disk anywhere (0 bytes)
- **Size:** `bakedfile51.cak` = **12,886,159,034 B (12.89 GB)**. Torrent hash
  `941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6` ("WWE 2K26", installed-game
  torrent, DHT-only, no trackers). Needs **≥15 GB free** before starting.
- **Swarm (per `~/workspace/bf51-torrent/PREP-REPORT.md`, 2026-12-05): razor-thin
  — DHT found 2 peers (same IP), 0 confirmed seeders, neither served metadata
  in 90 s.** qBittorrent-nox 4.6.3 both instances alive (PIDs 111901, 119774);
  WebUI auth-locked (admin password not recorded). Torrent already loaded in
  the `-2k` instance, PAUSED since Nov 21. Fallback if stalled: backup torrent
  ("Monday Night War Edition FULL UNLOCKED PORTABLE", 128.3 GB, 2 seeders /
  5 leechers) or Steam purchase (Mars picked torrent, not Steam).
- **In a repo?** NO — nothing to land yet; the file does not exist anywhere held.
- **Priority:** 4 — gated on disk freed by wave-1 landing (+ expansion, if it lands).

### bf60 / bf61 / bf80 — unreachable behind corrupt bf51
- No good copy held; unblock = a good bf51. Same priority as bf51 (§4 above).

### bf58 (Patch 1.10) — Steam-only, 940.48 MiB
- Not in FitGirl v1.06 or either torrent; not on disk anywhere. Steam-only
  source. Priority 5 (with the DLC hunt: Street Fighter DLC + retro Jeff Hardy
  ~2000 live in bf60 / bf58 / bf52 / Steam DLC depots — none found in
  bf90/56/57/100).

## 5. bf01 / bf03 full-extraction remainder — partly landed, remainder TBD

- **On disk (VM):** `2k26-subsets/bakedfile01/` **2.9G**, `bakedfile03/` **4.2G**,
  `bakedfile03-jsfb-decoded/` **2.5G**, plus small `-req-*` selection dirs
  (~2.5M total). Also `bakedfile02/` 27M on disk (bf02/bf50 catalogs +
  `bakedfile02.cak` 5.30 MB landed in Bannon `2k26-raw/extracted/2k26/`).
- **Landed (verified in the Dec 6 inventory):** `bf03-jsfb/` 4,457 files /
  3,084.35 MB in **both** repos; targeted subsets landed as converted content
  (bf01: 1,237 `.mcd`s staged per `bf01-mcd-handoff.md`; bf03: 290 `.clips`
  per `bf03-clips-handoff.md`; arenadefs 33 files in Bannon; clips converted
  into `assets/moves/2k26/`). Handoff docs `bf01-mcd-handoff.md`,
  `bf03-clips-handoff.md`, `bf03-mcd-handoff.md`, `bf90-handoff.md`,
  `bf56/bf57-handoff.md` are in Bannon `assets/reference/wwe2k26/`.
- **Remainder:** the full bf01/bf03 catalogs minus the landed targeted subsets
  (Cutscene / Logo / UI bulk pending per brief). **Exact unlanded file list and
  size NOT established in this pass** — it needs a catalog-vs-repo diff, which
  is a landing-lane job, not an inventory guess. On-disk ceiling for the
  remainder is the ~9.6G of subset dirs above (minus already-landed subsets).
- **Blocker:** VM disk (full extraction pending disk).
- **Priority:** 3 (with bf52 remainder) — after wave-1 frees disk; diff first,
  then extract-and-land the remainder.

## 6. Staged videos ≥25 MB + bf100 clips — 8.5 GB + 146 MB, landable by git push only

- **124 files ≥25 MB, 8.5 GB total** (verified live by `find -size +25M`):
  in `/data/2k/extracted/2k26-subsets/bakedfile90/` (dir 5.1G),
  `bakedfile56/` (3.1G), `bakedfile57/` (1.5G) — bf90 47 + bf56 48 + bf57 29
  files per lane counts. (Staged dirs total 9.7G; the <25 MB videos in them
  are already landed via the bf90/56/57 PRs.)
- **bf100's 3 staged clips, 146 MB total** (verified live):
  - `bakedfile100-wave1/Animation/animbanks/DCS/myrise_facial_story_blockB.clips`
  - `bakedfile100-wave1/Animation/animbanks/DCS/myrise_facial_story_blockC.clips`
  - `bakedfile100-wave1/Animation/animbanks/orion/orion_story_facial.clips`
- **In a repo?** NO — all 127 files. They are on the never-delete list.
- **Landable?** YES, via **git push in ≤500 MB batches** — the GitHub Data API
  cannot take ≥25 MB files, so the git-protocol route is the only one. Same
  execution-risk gate as wave 1 (§3) currently blocks that route pending a
  decision.
- **Priority:** 2 (with wave 2, right after the wave-1 remainder) — they are
  the largest single landable batch after wave 1, and landing them frees
  ~8.6 GB on the VM.

## 7. Pair move previews — Bannon side (890 files / 314.58 MB) — NOT landed

- **WWE-2k-repo: LANDED.** PR #113 merged 2026-12-06 02:05 UTC (main
  `8aeacbad`): 890 pair files verified blob-by-blob on origin, completing the
  1,027-preview set in WWE (136 solos were already there).
- **Bannon: NOT landed.** Bannon holds only the preview manifests/logs
  (~9.5 MB) plus the source clips (`clips-animit-retargeted/`, 10,409 files /
  1.97 GB). The 890 pair files (314.58 MB) have no Bannon PR.
- **Count discrepancy (carried):** the accounting counted **891** pairs
  (314.96 MB); the local payload holds **890** (314.58 MB). One file of
  ~0.38 MB is missing from the local payload and its filename is
  **unidentified** (no full 1,027-name manifest found locally). The 890 that
  exist are stored in WWE; the missing one needs the accounting lane's
  manifest to name.
- **Priority:** 5 — small, cheap, after the big CAK batches. Local payload copy
  (454M in `~/workspace/pair-previews-push/wwe2k/`) is a duplicate of stored
  content, not unstored content.

## 8. MINA decoder + YANM converter — local-only tools

### MINA decoder — 37 MB — NO
- `~/workspace/mina-decoder/`: `mina.py`, `DECODER.md`, `samples/` 25M
  (2K22 `.anims` samples), `out/small/` 181K, `out/reversals/` 12M
  (decoded reversal entries), `auroraforge/` (clips-codec + tbuf probes).
  **No landing record found** in the workdir docs; not in either repo per the
  Dec 6 inventory (no mina paths listed). This is the follow-up decode for the
  2K22 MINA gap named by lane 3b (entry framing has a 280 B unaccounted tail
  in the sampled bank; CAM/skill → MINA mapping not decoded).
- **Priority:** 6 — land as a tools/docs PR (small).

### YANM converter — 715 KB — NO
- `~/workspace/yanm-converter/`: `yanm_to_bannon.py`, `README.md`,
  `FINDINGS.md`, `check_converted.py`, `converted/` 12 clips (12/12 pass
  validation vs a real 2K26 preview). Built 2026-12-05 from 2K19 YANM
  material held in western-heart (`tools/wwe/`) + Bannon catalogs
  (`tools/2k19-pac/`). **The converter itself + the 12 converted clips are
  local-only; no landing record found.** Still missing (not files): 2K20/2K18
  clips for lane 3's 14 removed moves (owner-install-only; 2K24 delisted
  2026-02-02, also owner-install-only).
- **Priority:** 6 — land as a tools/docs PR (tiny).

## 9. Other recent lane workdirs — what is NOT in a repo

| Workdir (size) | Payload landed? | NOT in a repo (residual) |
|---|---|---|
| `~/workspace/unlock-2k26/` (198M) | YES — all lane PRs merged (#679–686 Bannon, #105–111 WWE) | Scripts, local payload copies, renders, intermediate data: lane5 84M (renders 5.4M, 6 side-by-side PNGs, fresh conversions `out/` 6.1M, `prior/` 16M, `bannon-docs/` 14M); lane2 50M (`prior/` 36M, local `decoded-eng-sdb/` 14M — content landed in WWE #107); lane4 22M (`decompiled-180/` 6.4M full fresh decompile — 43 files landed in Bannon #681; `src/` 2.9M fetched repo files); lane3b 24M (`bakery-src/` cloned Bakery repo source — NOT built/run, NOT in any PR); lane3 12M (name-set check files + fetched repo docs); lane1 8.3M (catalog gz files + build scripts). Priority 7 — mostly intermediates; the lane5 renders + lane4 full decompile are the only residuals with possible reuse value. |
| `~/workspace/bf51-torrent/` (18K) | n/a (docs + scripts) | `PREP-REPORT.md`, `DRIVER-LOG.md`, `dht_probe.py`, `wave1-check.sh`, `wave1-watch.log` (watch cron alive, last run 02:14 UTC). Priority 6 — land the prep report with the bf51 docs. |
| `~/workspace/bf100-wave1-git/` (9.6G) | Partly (chunks 0–4 in Bannon) | Incomplete local copy of wave-1 files (18,360/18,877) + manifests/logs/`STATUS.md`. This is a **working copy, not a landing payload** — the VM dir is the source. Do not delete until wave 1 is fully landed and verified. |
| `~/workspace/pair-previews-push/` (468M) | YES (WWE #113 merged; Bannon verdict doc via #688) | `wwe2k/` 454M payload copy = **duplicate of stored content** (clearable after verification); `bannon/` 15M flagged clone — untouched, under the execution-risk gate, do not touch. |
| `~/workspace/verdict-doc-push/` (11M) | YES (PR #688 merged) | Bare clone + build scripts + manifests = **duplicate/tooling** (content stored). |
| `~/workspace/mdickie-android-pulls/` (706M) | NO | APKs 146,624,460 B (WR3D 1.750.64) + 147,142,090 B (WR2D 2.150.64), SHA-verified; `wr3d/decompiled/` 7.6M + `wr2d/decompiled/` 7.3M (393 + 761 AS3 scripts, 0 failures); `tools/ffdec_26.6.0/` 50M. No landing record in `SWF-REPORT.md` or the Dec 6 inventory. Priority 6 — decompiled sources are small; the APKs (294 MB) need a git-protocol batch decision. |
| `~/workspace/mdickie-steam-181-pull/` (2.8M) | YES (DLL in WWE #106) | Local DLL copy = duplicate of stored content. |
| `~/workspace/mdickie-181-native/` (0) | YES (Bannon `docs/mdickie-181-native/`) | Empty dir — nothing here. |
| `~/workspace/western-heart-model-quality/` (19M) | YES (verdict doc via Bannon #688) | Renders / report working files — residual, priority 7. |
| `~/workspace/bannon-merge-coordinator/` (18M) | n/a | This inventory report + walker scripts — **workspace-only, not in a repo**. Priority 6 — land the inventory/accounting reports as docs. |
| `~/workspace/bannon-moveset-preview/` (320M) | Previews now in WWE (#113) | Local staging (`stages/stage5/deploy/previews/` 1,026 files) — **likely duplicate of stored content; NOT verified file-by-file in this pass** — flag for the landing lane to verify before clearing. |
| `~/workspace/snap-german-51396/` (29M) | NO | See §10. |

**Not examined in this pass (size only, storage status unknown):**
`unreal-engine/` 52G (OFF-LIMITS — editor build running, do not touch),
`repo-everything-followup/` 8.2G, `bannon-upgrade/` 5.0G, `ci-cascade/` 2.5G,
`bin/` 1.4G, `western-heart-sourcing-rule/` 155M, `depotdownloader/` 108M,
`bannon-main-port-2/` 104M, `western-heart-full-sweep/` 59M.
These need their own storage check before any clear decision — **do not assume
anything in them is (or isn't) stored.**

## 10. In-flight status — READ-ONLY (do not interfere)

### bf100 wave-1 git push (takeover lane)
- Branch `muse/lane1-bf100-wave1` @ `f0ce9992` (chunk 4/25). **No PR exists**
  in either repo. WWE branch does not exist.
- **The lane is STOPPED, not running:** no pusher process and no tmux session
  on the VM; push log last wrote 00:55:41 UTC; the git-protocol takeover
  stopped at the execution-risk gate 01:09 UTC. Chunk 5 is 600/727 blobs
  uploaded with no commit — resumption must re-verify blob state before
  committing (see `STATUS.md`; do not re-run blind).
- The bf51 driver watch cron is alive (`wave1-watch.log`, last 02:14 UTC:
  `bannon=NONE wwe=NONE`).

### Snap German rebuild (lane 75c8deb4) — ACTIVE
- `~/workspace/snap-german-51396/2k26_snap_german_suplex.bannon-main.json`
  (376,309 B) — a rebuilt Bannon preview clip (`2k26_snap_german_suplex`,
  60 fps, 5.0833 s, attacker + receiver tracks) — **modified 2026-12-06
  02:13 UTC**, minutes before this check. The workdir also holds a
  `wwe2k-repo/` clone (29M total workdir, `.git` + repo `AGENTS.md` /
  `HANDOFF.md` / `README.md`, modified 02:17 UTC).
- **No landing record in the workdir; no PR found from this lane; content is
  local-only.** Do not touch — the lane is mid-flight.

## 11. Expansion status + the wave-1 knock-on

- **Expansion: NOT landed.** Boot volume is still 290G total / 5.4G free.
  The 300→500 GB expansion is a separate browser task, blocked on the Oracle
  password (saved login rejected; secure card sent for the current password).
- **Knock-on (whose job):** once wave 1 is fully landed and verified on
  origin, deleting the bf100 CAK (~21G: 22,262,508,919 B) + the pushed
  wave-1 files (~11G) frees **~32G**. Per the task brief, **the bf51 driver
  watch owns the trigger** for that deletion/free — this inventory lane does
  not authorize or perform it. The freed space is what unblocks wave-2
  extraction, the bf51 download (needs ≥15 GB free), and the bf52-remainder
  pull-push-delete cycle. Until the expansion lands, this ~32G is the only
  near-term disk relief on the VM.

## 12. Prioritized landing order (Step 2)

1. **bf100 wave-1 remainder** — Bannon chunks 5–25 (~9.18 GB), then WWE
   26 chunks (11.37 GB). Needs the execution-risk decision first. Unblocks
   everything else via the ~32G free.
2. **Staged videos (124 × ≥25 MB, 8.5 GB) + bf100 3 clips (146 MB)** —
   git-protocol batches ≤500 MB. Same gate as (1). Frees ~8.6 GB on the VM.
3. **bf100 wave 2 (~63 GB expanded)** — extract from the CAK once (1) frees
   disk, land in ≤500 MB git batches (or Data API for <25 MB files), then
   the CAK can go.
4. **bf52 remainder (6.52 GB expanded)** — resume torrent (bf52-only,
   ~1.9 GB fetch) once disk allows; pull-push-delete cycle.
   **bf01/bf03 remainder** — catalog-vs-repo diff first, then extract +
   land the remainder. (Both need the disk freed by (1)–(2).)
5. **bf51 good copy (12.89 GB)** → bf60/61/80 + DLC hunt (Street Fighter,
   retro Jeff Hardy, bf58 Steam-only). Gated on ≥15 GB free + swarm.
6. **Small docs/tools** (cheap, any order): MINA decoder (37M), YANM
   converter (715K), bf51 prep report, inventory/accounting reports,
   Android SWF decompiles (15M sources; APKs 294M need a batch decision),
   Bannon-side pair previews (890 files / 314.58 MB) + identify the 1
   missing preview file (~0.38 MB) from the accounting manifest.
7. **Lane residuals** (unlock-2k26 intermediates, lane5 renders, lane4 full
   decompile, western-heart-model-quality working files) — keep-or-land call
   per item; nothing here blocks the game.

## 13. What this pass could NOT verify (do not guess)

- **Exact bf01/bf03 unlanded remainder** (file list + size) — needs a
  catalog-vs-repo diff; the on-disk 9.6G is a ceiling, not the remainder.
- **Whether the Android APKs / SWF decompiles exist anywhere in either repo
  under a path not listed in the Dec 6 inventory** — no landing record was
  found in the workdir docs or the inventory; a landing lane should check
  the repo paths before re-landing.
- **`/tmp/repoM2` (6.3G) on the VM** — contents not enumerated in this pass
  (directory listing came back empty); `dump-cam22.json` (1.2G) and
  `dump-moveset.json` (281M) in `/tmp` are lane scratch whose stored status
  was not verified. Do not clear on this report's say-so.
- **The accounting final report file (coordinator 6a72f3e6)** — not located in
  the workspace; its figures are cited from the task brief and marked
  `[brief]` where used.
- **`~/workspace/bannon-moveset-preview/` (320M)** — likely duplicate of
  stored previews, not verified file-by-file.
- **Big unexamined dirs** (§9, bottom) — storage status unknown.
- **GitHub API rate budget** was not exhausted by this pass (all calls above
  succeeded), but the token is shared — the inventory report notes it hit
  0/5000 twice during its own run.
