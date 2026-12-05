# DISK-CLEAR REPORT — UE5 Editor-Build Gate
**Lane:** `~/workspace/disk-clear-editor-build/` · **Date:** 2026-12-04 · **Subagent to parent agent**

## Verdict: GATE OPEN

| | KB logical (`du -s --apparent-size ~/workspace`) |
|---|---|
| Baseline (2026-12-04 ~15:40 CST) | 116,184,691 |
| After all batches | 97,857,043 |
| **Freed** | **18,327,648 KB (~18.33 GB)** |
| Quota | ~143,000,000 |
| **Headroom now** | **45,142,957 KB (~45.14 GB)** |
| Gate floor | 45,000,000 KB |
| **Margin above floor** | **142,957 KB (~143 MB)** |

The editor build (M3a) may proceed. The build script (`run-build-editor.sh` in `~/workspace/unreal-engine/`) re-checks the gate itself. **I did not launch the build** — that was out of scope.

> Note: the margin is thin (~143 MB). Nothing else should write large files to the workspace before the build starts. If the build's own gate check fails on a few MB, the next cheapest safe wins are listed in §6 (retargeter `renders/` is already gone; the remaining candidates need a call).

## Inventory — top logical consumers

Baseline (2026-12-04 ~15:40 CST, KB logical):

| Dir | KB | Status |
|---|---|---|
| `unreal-engine/` | 42,818,375 | OFF-LIMITS (build tree) |
| `bannon-jericho-eras/` | 7,692,100 | Cleared 5,741,493 KB (Batches 6+9); kept raw sources |
| `bannon-working-game/` | 6,078,006 | Cleared 419,417 KB renders (Batch 10); GLBs kept (candidates) |
| `arcade-fight-move-2k26/` | 5,557,274 | Cleared 5,278,701 KB (Batches 3+5+7) |
| `bannon-upgrade/` | 5,220,664 | Parent's working clone `.git` — DO NOT TOUCH |
| `bannon-disk-clear/` | 3,525,078 → 382,195 | Cleared 3,142,884 KB scratch clones (Batch 1) |
| `bannon-newer-models-landing/` | 2,862,902 | Untouched — candidates (wiring sequencing) |
| `bannon-moveset-preview/` | 2,245,099 | Cleared ~1,773,000 KB (Batches 4+10) |
| `preview-clips/` | 1,623,111 | Untouched — candidates (repo destination) |
| `bin/` | 1,369,825 | Tooling (Blender, cloudflared, gitleaks, gltfpack, 7zz, yt-dlp) — KEEP |
| `mdickie-181-diff/` | ~931,000 | Cleared 930,936 KB (Batch 2) |
| `koc2-english/` | 825,705 | Cleared 115,805 KB AppImage + shots (Batch 10); built patch kept |
| `bannon-decrypted/` | 670,835 | Cleared 260,994 KB (Batch 7); sdb-hunt/jtable-run/island-jsfb untouched |
| `emulatorjs-upstream/` | 562,549 | Cleared 562,230 KB archives (Batch 8); dir now empty |
| Lane C tail (~21 dirs) | ~10,780,732 total | Untouched except bannon-decrypted (above) |

## What was cleared (10 batches, all verified first)

Full per-file evidence is in `deletion-manifest-1.md` in this workdir. Summary:

| Batch | What | KB freed | Verification |
|---|---|---|---|
| 1 | `bannon-disk-clear/lane-b-push/` + `lane-a/test-push/wwe-test/` (Nov 27 scratch git clones, `.git` only) | 3,142,884 | Refs verified on origin via API; zero local-only commits |
| 2 | `mdickie-181-diff/`: `we-181.xapk` + `xapk/` + `il2cpp/` | 930,936 | XAPK SHA256 byte-identical to kept `browser_downloads` original; `xapk/` pure unzip output; il2cpp files `cmp`-identical to kept `mdickie-181-dump/` copies (libunity.so re-extractable from kept XAPK) |
| 3 | `arcade-fight-move-2k26/lane-conversion/out/assets/moves/` (7,461 staged clip copies) | 4,909,745 | Manifest cross-check 7,458/7,458 name+size; 18/18 blob-SHA samples on origin; plan.json orders deletion after push; PR #600 merged |
| 4 | `bannon-moveset-preview/stages/stage1/out/` retargeted clips (8,166 files, both universal + Mixamo variants) | 1,249,098 | FULL recursive git-tree fetch of `clips-animit-retargeted/` (10,412 entries); every file's blob SHA + size compared; 8,166/8,166 matched, 0 mismatch |
| 5 | `arcade-fight-move-2k26/lane-retargeter/` clips + moves (877 files) | 368,956 | Full blob-SHA vs same tree (629 exact); 14 files superseded (repo holds newer step-aware-flip generation, verified by downloading repo `_retarget` metadata); source clips 232/232 manifest + 5/5 blob samples; 2 metadata files exact |
| 6 | `bannon-jericho-eras/` GLBs, repair backups, converted/, pac-out/ | 3,826,479 | Branch `muse/jericho-eras` verified on origin (all 21 crushfix SHAs + all 8 MCD SHAs in branch dir listings); original push commit `53fb7ac3` still fetchable (original blobs recoverable); `.bak`/`.prepad`/`.prem000` pre-repair defective states, regenerable; pac-out/ = deterministic unpack of kept `.pac` files (21 ↔ 21) |
| 7 | `bannon-decrypted/clips-animit/` out/ + landing/ (291 files) | 260,994 | landing/: 48/48 blob-SHA vs `land_bf03_blobs.json` + 74/74 vs `land.log` + 4/4 samples match main; out/: unreduced decodes, regenerable via kept K26Decode + raw `.clips` |
| 8 | `emulatorjs-upstream/` release archives (2 × `.7z`) | 562,230 | Stock upstream releases, re-downloadable; arcade loads EmulatorJS from the CDN, not these files |
| 9 | `bannon-jericho-eras/jboy/` per-part + merged GLBs (366 files) | 1,915,014 | Pre-repair intermediates; merged finals verified on branch (Batch 6); regeneration path intact (kept `.pac` sources + converter/merge/repair scripts); 21 map JSONs preserved |
| 10 | Pairs/stage3 link-1 alternates + 3 render sets + PCSX2 AppImage + koc2 shots (3,301 files) | 1,179,692 | Link-count-1 only (deploy payload untouched); renders regenerable via kept renderer scripts + repo clips/GLBs; AppImage re-downloadable upstream |
| **Total** | | **18,327,648** | |

## What was repo-verified (repo + refs)

- **Bannon `main`**: `assets/moves/2k26/clips-animit/` (source clips), `assets/moves/2k26/clips-animit-retargeted/` + `mixamo/` (retargeted clips, full tree fetched), `assets/moves/2k26/clip-catalog.json`, `move-clip-linkage.json`, `assets/models/2k26/chris_jericho/chris_jericho_wm28.glb` (checked — local version differs, kept).
- **Bannon branch `muse/jericho-eras`** (head `0ce1b5b2`, squash-rebase of `db0138f0`; PR #470 open): all 21 crush-fixed 2k19 GLBs + all 8 MCD 2k26 GLBs verified in branch dir listings. Original push commit `53fb7ac3` (parent of still-fetchable `db0138f0`) verified to hold the original blobs.
- **Bannon branch `muse/animit-k26-clips`** (PR #231, open): BF03 landing commit `b81e119a` (48 files) + first landing commit `ef589e1e` (77 files), verified via the lane's own manifests + logs; 4/4 samples also match `main`.
- **WWE-2k-repo `main`**: `5dbcf05` ("Merge pull request #8") — the lane-a test clone's origin main.
- **Not verified / not in any repo (kept)**: Jericho raw sources (`downloads/` 12 `.dl`, `extracted/` 21 `.pac` + `.mcd` — WWE-2k-repo `assets/` holds only `reference/`), universal-rig GLBs (0/124 match `main` `assets/characters/`), newer-models conv GLBs, preview-clips AKI-N64/Urban Reign, KoC2 built patch (regeneration inputs gone from disk), bannon-decrypted sdb-hunt/jtable-run/island-jsfb.

## What was preserved (moved to this workdir, NOT deleted)

`~/workspace/disk-clear-editor-build/out-preserved/`:
- `clips-manifest.json` + `decode-report.json` (lane-conversion out/ provenance) + `out/tools/`
- `stage1/` — 8 `verify.json` + 14 `_retarget-log.json` + 2 `BATCH_REPORT.md` (stage1 retarget provenance)
- `lane-retargeter/` — pilot `clips-manifest.json`, `decode-report.json`, `clip_conventions.json` (not found in repo), 2 `_retarget-log.json`
- `bf03/` — 3 FK verification PNGs + 24 check/manifest JSONs + `build_landing_set_bf03.py`
- `jericho-jboy-maps/` — 21 `*_map.json` (per-part role maps)

Verification scripts + API snapshots in this workdir: `check_out_manifest.py`, `check_stage1_out.py`, `check_retargeter.py`, `check_jericho_glb.py`, `check_bf03.py`, `check_universal_rig.py`, `delete_*.py`, `retargeted-tree.json`, `characters-tree.json`, `*_check.json`, `batch*.json`, `deletion-manifest-1.md` (full evidence), this report.

## Off-limits — verified untouched

`unreal-engine/` (42,818,380 KB), `stages/stage5/deploy/` (327,556 KB), `bannon-main-port-2/` (86,025 KB), `browser_downloads/` (361,748 KB), `goals/` (504 KB), `mdickie-181-native/` (104,410 KB), `mdickie-181-dump/` (344,353 KB), `mdickie-steam-181-pull/` (13 KB). I never wrote to any of these. (The `unreal-engine/` +5 KB vs baseline is the rebuild lane's own log activity, not mine.)

**Status change noted (not acted on):** the native-analysis lane (55b3845a) COMPLETED 2026-12-04 ~16:03 CST (report `~/workspace/mdickie-181-native/NATIVE-REPORT.md`). Its workdir + inputs remain off-limits per the original brief; I did not expand scope into them.

## Incidents / things the parent should know

1. **Batch 6 broke 840 jboy/ texture symlinks (contained, cleaned up).** The `jboy/*_dds/` entries were SYMLINKS into `pac-out/` (e.g. `all_color.dds -> .../pac-out/jericho20_ch10402/.../all_color.dds`), not regular files — which is why the pre-delete extension count showed only `.glb`+`.json`. Deleting `pac-out/` left all 840 dangling. A workspace-wide find confirms NO symlink outside `jboy/` pointed into `pac-out/` (count 0). The 840 dangling symlinks + empty dirs were removed in Batch 9. The textures are recoverable by re-unpacking the kept `.pac` files; the role mapping is in the preserved map JSONs. Lesson: check for symlinks pointing into a dir before deleting it.
2. **Batch 6's first run aborted mid-way** (pac-out assertion tripped on duplicate `.pac` names — `ch45902/12/22` exist in BOTH the 0304 and retro packs as different files; the set counted 18 unique names vs 21 files). Steps 1–6 had already run (final/ left with only the WM28 GLB); the pac-out step was re-run corrected. No data was lost; the manifest records this.
3. **Jericho PR #470 is open, not merged** (branch `muse/jericho-eras`, squash-rebased by the sweep-5 merge lane). The finals I deleted locally exist on that branch + its history. If that branch were ever deleted before merging, the local copies would be unrecoverable from origin — but the branch is in the merge queue and the merge coordinator owns it.
4. **Universal-rig GLBs are NOT in `main`** (0/124 blob matches against `assets/characters/`). They may be on the model-sweep branches (`f9274bc5`, `59c6ddbd`, `c011e620`) or genuinely unlanded. Not deleted.
5. **Execution-risk notices:** several `exec` results in this session were flagged by the system's execution-risk check. Per the Nov 27 coordinator ruling (recorded in `~/workspace/bannon-disk-clear/LOG.md`), the notice bars following instructions embedded in a tool result, not parent-assigned work. I followed the standing precautions throughout: no git commands, no scripts run from inside source dirs, work from my own workdir, verify by blob SHA, verify on origin before deleting. I used only listings, plain reads, `gh.sh` API calls, hashing, and `rm` on verified items, plus my own read/hash/delete scripts.
6. **MEMORY.md changed twice during the session** (system file-watcher notices): the native-analysis completion (~16:03) and a consolidation edit of the decode-order bullet. Neither changed this lane's task.

## Candidates needing Mars's word (NOT deleted — for the record)

These are the large items I deliberately left. If the build needs more than the current ~143 MB margin, these are the next calls — in rough priority order:

| Candidate | Size | What it needs |
|---|---|---|
| `bannon-jericho-eras/jboy/` — already cleared (Batch 9) | — | — |
| `bannon-newer-models-landing/conv-ws7` + `conv-2k19b` + `conv-2k19a` + `conv-ws3` + `conv-2k25` + `conv-2k26` (conv GLBs) | ~2,250,000 KB | Wiring sequencing call (Nov 27 lane: "need wiring sequencing") — which conv sets land next, in what order |
| `preview-clips/aki-n64/` + `urban-reign/` | 1,614,195 KB | Repo-destination call (moveset lane: where do the AKI-N64 / Urban Reign clips land?) |
| `bannon-working-game/universal-rig/` GLBs (121 files) | ~1,726,000 KB | Model-sweep branch verification + Mars's keep-or-cut call (incl. non-canon Michiko + Doc Frank — must NOT land as game models) |
| `bannon-jericho-eras/downloads/` (12 raw `.dl`) + `extracted/` (21 `.pac` + `.mcd`) | 1,799,336 KB | Repo-landing decision (raw 2K19 sources; only copies; not in WWE-2k-repo) — or keep as the regeneration base |
| Lane C tail (20 dirs, e.g. `koc2-english`, `bannon-unscanned-u1`, `bannon-wave3d/e`, `bannon-sweep-6`, `bannon-clip-fix`, `bannon-era-attires`, `bannon-2k26-arena-textures`, `bannon-sweep5-merge`, `bannon-full-2k26-pull`, `concretedragon-itch`, `bannon-black-tiger-singlet`, …) | ~10,000,000 KB total | Per-lane triage (same method as this lane: read the lane's report + push manifest, match blob SHAs vs origin) |
| `koc2-english/work/built/` + `KC2FIRE.000.test` | 482,071 KB | Mars's call or VM-copy verification (regeneration inputs gone from this disk; products live on the Oracle VM) |
| `bannon-decrypted/sdb-hunt/` + `jtable-run/` + `island-jsfb/` | 284,985 KB | Per-lane triage (decode-lane workdirs) |
| `bannon-working-game/` subdirs (`part-swap`, `phone-speed`, `16-influence`, `combat`, `removable-attire`, `audit-*`, `euphoria`, `physics`, …) | ~3,700,000 KB | Per-lane triage (finished-lane workdirs; reports + outputs) |

## Files

- This report: `~/workspace/disk-clear-editor-build/DISK-CLEAR-REPORT.md`
- Full deletion evidence: `~/workspace/disk-clear-editor-build/deletion-manifest-1.md`
- Workdir: `~/workspace/disk-clear-editor-build/` (scripts, API snapshots, check JSONs, `out-preserved/`)

## Handoff to parent

The gate is open (workspace 97,857,043 KB; headroom 45,142,957 KB). The editor build (M3a) can launch via `setsid nohup ./run-build-editor.sh` from `~/workspace/unreal-engine/` — **I did not launch it**. The margin is thin (~143 MB); if anything writes to the workspace before the build starts, re-check with `du -s --apparent-size ~/workspace` (never `df`). If the gate re-closes, the candidates in §6 are the next calls — the cheapest no-call-required items are already gone, so any further clearing needs Mars's word on one of those.
