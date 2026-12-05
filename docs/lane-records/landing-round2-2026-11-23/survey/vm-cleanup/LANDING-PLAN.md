# Landing plan — Survey Lane 5: Oracle VM + disk-cleanup held items

**Surveyed:** 2026-11-23 ~11:10–11:45 EST. **Read-only** — no pushes, merges, repo writes,
deletions, downloads to the VM, or VM writes (one 28-line temp file written to /tmp on the
VM for the missing-files list; the Drive-evidence pull was a read streamed off the VM).
**Companion file:** `manifest.tsv` (same dir). Evidence: `drive-transfer-evidence/`
(tarball + `drive-missing-28.txt`), `repo-emulatorjs-files.tsv`, `gh_survey.py`,
`tree-wrestling-arcade.json` (full tree at head 5be20e52, NOT truncated).

**Repo heads moved during the survey** (merges landing in real time): Bannon main stayed
4f02c16435; muse/web-upgrade cc12d56668 → **a40f4e1a** (#479 NWC branding merged);
muse/wrestling-arcade 020c0a6779 → **5be20e52** (#229 creator v8 merged; #399 also merged
11:13 EST). **Landing lanes must re-check heads at push time** (per AGENTS.md).

**VM state:** disk 193G, 191G used, **2.5G avail, 99% full**. qBittorrent PIDs 111901 +
119774 alive (3d16h elapsed, seeding/downloading) — untouched. No transfer process running.

---

## 1. Drive transfer status — NOT complete (the headline finding)

**Transfer:** `/data/2k` → Google Drive `Bannon/2K26-source` (Mars's 5TB account),
script `run_all_drive.sh`, run 2026-11-21 15:03Z → 2026-11-22 00:58Z (~9.9 h).
**Ended with `phase1 exit 2`. Nothing has run since; no rclone process is alive.**

What is on Drive now (`rclone size` at end of run): **9,319 objects, 304.283 GiB.**

| Phase | Result |
|---|---|
| Phase 1 copy | 398.225 GiB sent (includes retried bytes), 9,390 files, **5 errors, COPY EXIT 1**. Errors were Drive API **403 quota** (per-minute request rate) — directory-modtime/list failures — plus one transient fg-03 "source file is being updated" (qBittorrent was still writing it; it succeeded on retry). |
| Phase 1 check | **CHECK EXIT 1 — failed with 46 errors after 24.5 min**, aborted early on the same 403 quota. **28 files confirmed missing on Drive** (list: `drive-missing-28.txt` — 27 small extracted `.jsfb`/`.mcd`/`.hkt`/`.dds` + `tools/animation-converter-src/.../animation-converter.html`). **28 is a lower bound** — the check died before finishing. |
| Big files fg-01/02/03 | **PRESENT on Drive at byte-exact sizes** (verified by read-only `rclone ls`): fg-01 61,895,801,021; fg-02 27,859,156,815; fg-03 25,617,425,603. The log's "CHECK FAILED" for all three is a **script bug**: `bigfiles_copy_drive.sh` runs `rclone check <file> <remote-dir>/<file>` and rclone rejects a file path as a filesystem ("is a file not a directory"). The copy step transferred 0 B for each — they were already up (uploaded during phase 1 because the excludes didn't match — see bug below). fg-04 (321,982,431 B) is also on Drive. |
| Shortfall | 9,390 files sent + MANIFEST.md vs 9,319 objects stored ≈ **72 objects short**. 28 confirmed missing; the rest is unaccounted — the re-check must enumerate it. |
| Stale remote file | `extracted/2k26/bakedfile01.cak` exists on Drive but was deleted locally mid-run. Only copy now — **do not delete until the unpack lane confirms it's unneeded** (re-extractable from the fg .bins). |

### Bug found: the exclude patterns with `[FitGirl ...]` never matched

rclone filter patterns treat `[...]` as a glob character class, so
`/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin` etc. matched nothing.
Consequences, all confirmed in the logs / by read-only `rclone ls`:

- The three big 2K26 fg files were uploaded **during phase 1** (one error line proves
  rclone attempted fg-03 there). That's why phase 2 found them already present.
- **The 2K25 sparse files were uploaded as full files**: `fg-01.bin` 74,853,014,154 B
  and `fg-02.bin` 19,464,535,941 B are on Drive — ~94 GB of mostly-zero data (the
  torrents are at 0.4%; only ~2 GB is real). The remote MANIFEST.md's claim that the
  7 sparse files were "NOT here" is **wrong for the 2K25 pair** (right for the 4
  bakedfile `.cak`s, whose patterns have no brackets and matched).
- The remote MANIFEST.md is also wrong on its headline numbers ("8,655 files,
  3.43 GB" for a 328 GB-apparent tree).

### What remains for the Drive lane

1. **Re-copy the 28 missing files** (small; minutes).
2. **Full re-check with quota-friendly settings** (`--checkers 2–4`, `--tpslimit`,
   or `--drive-pacer-min-sleep`) to enumerate any additional missing files — the
   first check died on quota, so the true missing set is unknown.
3. **Fix `bigfiles_copy_drive.sh`**: check the parent dir (`rclone check <file>
   <remote-dir>`), then re-verify fg-01/02/03 **by hash** against `bigfiles.sha256`
   (sizes match; hashes unconfirmed).
4. **Fix the excludes** (escape brackets or use a filter file) before any re-run.
5. **Decide the 94 GB of 2K25 zeros on Drive**: delete (frees Drive space; the
   torrents are still at 0.4% and re-downloadable — rehunt found 37 seeds) or keep.
   Mars's/coordinator's call.
6. **Rewrite the remote MANIFEST.md** with true numbers (9,319 objects / 304.283 GiB
   at end of run 1; update after the re-check).
7. **Do NOT delete `/data/2k` from the VM** — the manifest itself says so, and the
   transfer is unverified. Note `/data/2k` is 328G apparent but **128G physical**
   (sparse files) — the disk-full story is physical bytes.

**DODI repack (Mars's 06:23 order): NOT started.** No DODI directory exists anywhere
in `/data` or `/home/ubuntu`, no `.!qB` partials. Per `downloads-rehunt/REPORT.md`
it's staged/paused in qB (10–13 peers available). It cannot start until the disk
expands (2.5G free vs a ~100G+ repack) — blocked on the Oracle console sign-in.
That is a DODI-lane / main-chat item, not this survey's.

---

## 2. /data/alt-sources — LANDED, VM correctly cleared

`/data/alt-sources` is **empty (1.2K)**. The ~22 GB of game sources are **on
muse/web-upgrade** (verified via contents API: 15 top-level entries — all 10 game
dirs + MANIFEST.tsv, PIECES.sha256, README.md, reassemble.py/sh). NOT on main, NOT
on wrestling-arcade, NOT on western-heart. The VM deletion happened under the
disk-clear lane's clear-after-verified. **No action for the arcade half.**
Owed: a spot-check of per-game interior counts vs `disk-clear/INVENTORY.md`
(e.g. wwe2k22 11,931 files, overgrowth 49 pieces); and the web-upgrade→main merge
is the Bannon merge coordinator's sequencing.

---

## 3. /var/www/arcade — what's live-only (vs muse/wrestling-arcade @ 5be20e52)

Full-tree comparison (tree NOT truncated). The live deploy is a **copy of
`moveset-creator/app/`** in the repo — most of it is already landed. Verified
by blob SHA: `app.js`, `moveset/index.html`, `library.json`,
`moveset_priority_209.json`, `button-inputs.json`, `combos.json`,
`PREVIEW_CLIPS.md`, `arcade/index.html`, `play.html`, `play-ps2.html` all MATCH.
Also in repo: 209 wrestler JSONs, headshots/portraits (as `.b64` splits),
fonts, vendor, cheats (repo is a superset — 10 files vs live 2), guides 5/5,
covers + `Play.wasm` (as `.b64` splits), `tools/pull-emulatorjs.sh`.

**Live-only / differs — the landing set:**

| Item | Size | Destination | Notes |
|---|---|---|---|
| `moveset/data/previews/` | 1.4G, 4,831 files | GitHub `arcade/moveset/data/previews/` | **Land LAST.** Kit ready: `disk-cleanup-round2/lane-b-local/preview-clips-kit/` (13 batches, ~5,000 API calls). Count matches live exactly. PR #399 (merged 11:13 EST) holds only harness evidence, NOT the clips. |
| `roms/` | 1.7G, 14 files | **Drive+manifest, NEVER GitHub** | Copyrighted ROMs/ISOs/CHDs + >100MB files: tekken6.iso 816M, tekken3.chd 439M, sfex2plus.chd 219M, 11 N64 zips (vpw2 ×5, no-mercy ×3, revenge, wm2000, vpw64 ×2). |
| `moveset/models/koc2/` | ~61M | GitHub `moveset-creator/app/models/koc2/` | Repo has only the 2 root GLBs (1.89M). |
| `moveset/arena/glb/` + `textures/` | ~38M | GitHub `moveset-creator/app/arena/` | Repo has only `texmap2k.json`. |
| `moveset/data/roster.json` | 64,677 B | **DIFF FIRST** | Repo is 64,734 B (sha be0678c0) vs live 96a294b4. Repo copy changed since Nov 21 (was 96a294b4 then) — **repo is likely NEWER; live may need a redeploy, not a landing.** |
| `moveset/styles.css` | 30,825 B | **DIFF FIRST** | Repo 30,779 B; 46-byte diff, direction unknown. |
| `games.json` | 17,619 B | GitHub `arcade/games.json` (after diff) | Repo 16,575 B; live likely newer (1,044 B more). Diff, don't blind-overwrite. |
| `README.md` | 6,791 B | **DIFF FIRST** | Repo 6,868 B; 77-byte diff. |
| `play-ps2-repo.html`, `play-ps2-vmfile.html` | 47.6K | GitHub `arcade/` | Live-only. |
| `games.json.bak-toukon-test` | 17K | HOLD | Backup file; don't land. |
| `emulatorjs/` delta | ~51M, ~123 files | **NO-LAND** | Live = full upstream v4.2.3 (281 files, 296M); repo = 158-file subset (245M). Re-pullable from upstream (SHA-256 in VERSION.md; script at `arcade/tools/pull-emulatorjs.sh`). Landing lane: verify the 158 repo files match live shas (list: `repo-emulatorjs-files.tsv`). |

**Not arcade scope:** `/var/www/bannon` 4.2G, `bannon-v2` 4.1G, `bannon-v3` 11G,
`bannon-k26-test` 55M, `bannon-toxin-test` 40M — Bannon half.

---

## 4. Disk-cleanup held items — resolutions

| Item (round-2 size) | Found at | Size now | Recommendation |
|---|---|---|---|
| crowd/bannon-repo/ (~2.4 GB) | `~/workspace/bannon-decrypted/sdb-hunt/bannon-repo/` | 34M (`.git` only) | **RESOLVED — no landing.** Round 3 verified PASS vs HEAD 758413ba + 28/28 blobs on origin, then deleted the worktree. `.git` removal is a cleanup decision. |
| ~/Downloads (~3.9 GB) | **Does not exist** on either VM | — | The held "Downloads" is the hunt `downloads/` dirs (below), now **~8.1G**: dlc-personas/hunt 2.3G, nxt-hunt/downloads 1.1G, 2k26-preextracted/downloads 2.6G, pull-batch-a/downloads 392M, hunt-72/*/downloads 1.68G. Needs a modhunt-style landing lane (GitHub small + Drive+manifest big); DLC aj-2002 1.4G pack held as a unit. **Bannon half.** |
| physics/evidence/ (198.5 MB) | `~/workspace/bannon-weapons-physics/physics/evidence/` | 190M | **Bannon half** — GitHub docs/evidence or Drive+manifest. Needs Mars/coordinator decision (Endorphin evidence). |
| Morpheme runtime mirror (131 MB) | `.../physics/refs/CoolMiddleware_MorphemeRuntime-5.2` | 125M | **Bannon half** — GitHub (**private repo only** — licensed NaturalMotion middleware) or Drive+manifest. Local copy unique (GitHub 404s). |
| Decoded JSFB tables (~78 MB) | `~/workspace/bannon-2k26-boltin/pull-tiers/` + `entrance-victory/` | 57M + 19M | **Bannon half** — GitHub 2k26-raw or Drive+manifest. Processed registries already landed; these are the raw tables. |
| showcase-match/ (~275 MB) | `~/workspace/bannon-showcase-match/` + VM `~/bannon-showcase-match/` (38M evidence subset) | 284M + 38M | **Bannon half** — GitHub (build/overlay/deploy-assets) + Drive+manifest (evidence). Still flag-blocked; needs the flag cleared. overlay 112M, deploy-assets 101M, evidence 28M, evidence_finish 23M, build/build2 22M. |
| moveset-variants/movesets-run4/ (108 MB) | **LOCAL** `~/workspace/moveset-variants/` (not VM-side) | 109M working output; **11 files / 204 KB staged** | **ARCADE HALF — GitHub** `muse/wrestling-arcade`, dests per `push-manifest.txt` (NUL-delimited): 7 pinned wrestler JSONs + roster.json under `moveset-creator/app/data/`, 3 docs under `docs/moveset-fill/`. Branch `muse/move-variants-pin` — **existence UNVERIFIED** (create card expired 2026-11-21). **MUST re-verify all 8 SHAs vs head 5be20e52** — roster.json moved since Nov 21 (96a294b4 → be0678c0). Use Data API (`api_push.py`), NOT the README's MCP route, per round-2 rules. **Overlap: S1 creator lane is also scoping moveset-variants — coordinate so it lands once.** Mars's round-2 order may supersede the expired card — coordinator confirms. The 109M full run output (209 files) is working output: HOLD. |
| .webm captures (~330 MB) | VM 71 files + local 18 files | **2.9G VM** + 229M local | **Bannon half** — Drive+manifest for the proof videos (k26-test 1.8G dominates: proof/ + proof10/ + evidence2/), else hold as evidence. The ~330 MB figure understated it ~9×. |
| test-root/ | VM ×3: bannon-movement-probe, bannon-euphoria, bannon-physics-reconcile | 2.2G + 55M + 14M | **Bannon half** — lane test workspaces; owner ruling. The movement-probe test-root (2.2G) is the bulk of that workdir. |
| playtest_toxin.cjs | VM `~/toxin-test/` (stale) + local `bannon-toxin-perfected/gates/` | 75,165 B current | **RESOLVED — in repo.** PR #315 **MERGED** 2026-11-22 08:24Z to web-upgrade; local copy == lane-C repo copy (md5 b4757914…). VM copy is an older version (74,104 B, Nov 22 05:32). No landing; VM stale copy deletable after confirm. |

---

## 5. VM /home/ubuntu (26G) — the rest

- **Never touch / never land:** `actions-runner-ppp/` 12G + `actions-runner-bannon/`
  821M (live runner infra); caches/runtimes ~4.3G (`.cache` 2.0G, `.wine` 1.3G,
  `.npm`, `.nuget`, `.local`, `node20/`, `bin/`, `.dotnet`, VM `depotdownloader/`
  76M).
- **Bannon-half lane workdirs** (owner ruling; list with sizes in `manifest.tsv`):
  `bannon-movement-probe/` 2.2G, `wk/` 2.1G (PS2 extracts WK1 SLPM_664.01 /
  WK2 SLPM_667.14 + GLBs already landed via PR #461 — raw extracts are
  Drive+manifest candidates), `bannon-k26-test/` 2.0G, `bannon-physics-reconcile/`
  578M, `bannon-attire-test/` 199M, `bannon-v3-deploy/` 164M, `bannon-euphoria/`
  135M, `bannon-other-games/` 120M, `toxin-test/` 102M, `bannon-dyn-defects/` 78M,
  `audio2/` 67M, `a1/` 47M, `bannon-showcase-match/` 38M, `bannon-g2-verify/` 32M,
  `bannon-redeploy-mirror/` 32M, `bannon-og-test/` 33M, `bannon-v3-deploy-2/` 24M,
  `bannon-camera-fix/` 21M, `cawtpl/` 11M, `bannon-charaction-test/` 8.1M,
  `cawtpl-full/` 7.8M, `bannon-scale-probe/` 12M, plus small dirs.
- **`sweep-land/` 683M — HOLD pending blob-check.** Off-limits per lane C.
  Top-level files match repo-root filenames (Bannon docs, Off The Top Rope book
  txt, zips) — verify blob SHAs before concluding duplication. Unverified bulk:
  `assets/moves/` 394M (move library: `clips/`, `fbx/`, `bannon_move_library.json`,
  `mdickie_*.json`, `def-jam/`) + `tools/` 38M + zips.
- **Empty husks (0 B, 7 dirs):** `bannon-model-deform-fix/`, `bannon-skinning-harness/`,
  `mega-downloads/`, `preview-clips-harness/`, `sourcing/`, `v91-verify/`,
  `workspace/` — contents landed + deleted by earlier lanes; prune in a later cleanup.
- **`/dev/shm/tbtools/` (RAM):** transfer kit. Key logs pulled to
  `drive-transfer-evidence/tbtools-evidence.tar.gz` (103 KB). `rclone.conf`
  holds the Drive OAuth token — **never land**. Scripts already local in
  `~/workspace/terabox-2k-move/`. `/dev/shm/rehunt-probe/` likewise RAM-only;
  local copies exist in `downloads-rehunt/`.

---

## 6. Local tool/report dirs

| Dir | Size | Destination |
|---|---|---|
| `disk-cleanup-round2` | 68M | GitHub docs (REPORTs + kit manifests). Holds the preview-clips kit. |
| `disk-cleanup-round3` | 2.4M | GitHub docs (REPORT.md + blobcheck logs). |
| `disk-clear` | 22M | GitHub docs (INVENTORY.md, READMEs, c-manifests, c-packs-kit). `api_push.py` is the canonical push tool — recommend a repo `tools/` home (coordinator decision). Delete scripts: HOLD (destructive tooling). |
| `disk-relief-2` | 0 | Empty — nothing to land. |
| `downloads-finish` | 8.4K | GitHub docs (REPORT.md — 2K26 FitGirl completion record). |
| `downloads-rehunt` | 3.8M | GitHub docs (REPORT.md + probes + 33 `.torrent` metainfo). |
| `terabox-2k-move` | 73K | GitHub docs (runbooks/scripts/WORKLOG). **EXCLUDE `qr-login.png`** (login QR — never land). |
| `oracle-vm` | 87 B | HOLD (`ssh-key.pub` only). |
| `depotdownloader` | 108M | HOLD (tool binary, upstream-available). |
| `steamcmd` | 6.0M | HOLD (dead on this VM, re-downloadable). |

---

## 7. Recommended landing sequence (arcade half)

1. **Diff-and-land small arcade files** (games.json, roster/styles/README diffs,
   play-ps2-*.html, models/koc2, arena glb/textures) — small, fast, unblocks the
   "live == repo" goal.
2. **movesets-run4 11 files** (after SHA re-verify vs current head; coordinate
   with S1).
3. **Docs**: disk-cleanup round 2/3 + disk-clear + downloads-finish/rehunt +
   terabox-2k-move reports → GitHub docs.
4. **Drive completion**: re-copy 28 missing files → quota-friendly full re-check
   → fix fg check script + hash-verify big 3 → rewrite remote MANIFEST.md →
   decide the 94 GB of 2K25 zeros. (Needs a VM lane with rclone; read the
   evidence tarball first.)
5. **roms/ → Drive+manifest** (1.7G; needs Drive space check + a manifest in
   the repo — never GitHub).
6. **Preview clips LAST** (4,831 files, ~5,000 API calls; run when the rate
   limit is healthy — it reset to 5,000/5,000 during this survey).
7. **Hand off to Bannon half**: all bannon-* workdirs, `/var/www/bannon*`,
   physics/evidence, Morpheme, JSFB tables, showcase-match, hunt Downloads,
   .webm evidence, test-roots, `wk/` raw extracts, `sweep-land/` blob-check.

## 8. Blockers & risks

- **VM disk 99% full (2.5G avail).** Any lane pulling from the VM must stream,
  not stage. The disk expansion still needs the Oracle console sign-in (2FA —
  main chat owns it).
- **Drive re-check will hit the same 403 quota** unless throttled
  (`--checkers`, `--tpslimit`, `--drive-pacer-min-sleep`). The first check died
  on it.
- **Branch heads are moving fast** (both arcade branches moved during this
  35-minute survey). Re-check heads + SHAs at push time, every time.
- **qBittorrent is mid-download** (2K25 FitGirl 0.4%, 2K26 bakedfiles ~11–13%).
  Do not touch it; its sparse files are the reason `/data/2k` reads 328G
  apparent vs 128G physical.
- **Mars's "everything merged" order vs branch reality:** alt-sources,
  playtest_toxin (#315), and lane-C #398 all sit on **muse/web-upgrade, NOT
  main**. The web-upgrade→main merge is the Bannon coordinator's job — flag it,
  don't assume it.
- **Mars's call still needed:** 94 GB of 2K25 zeros on Drive (delete vs keep);
  Morpheme mirror landing (licensed middleware); physics/evidence landing;
  showcase-match flag; movesets-run4 (expired card vs round-2 order).
- **Rate limit:** healthy — 5,000/5,000 after reset at end of survey.
  (Used ~1,269 calls before the reset, mostly the full-tree fetch.)
