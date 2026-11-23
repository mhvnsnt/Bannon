# Held-Items Landing — REPORT (Sweep 5, lane H1)

**Lane:** held-items landing, sweep 5 (Mars's order 2026-11-23 10:57:
everything pushed + merged, nothing held back).
**Workdir:** `~/workspace/bannon-sweep5-merge/held/`
**Branches:** `muse/sweep5-held-landing` (held items, PR #497) and
`muse/sweep5-held-landing-sweep` (workdir sweep, PR #502) — both vs
`muse/web-upgrade`, both left OPEN + mergeable, NOT merged (coordinator merges).
**Bases:** held branch rebased onto `2953d9d2` (was `46db04dc`); sweep
branch rebased onto `8b6a6d7e` (was `8c50607f`). Web-upgrade moved 5 times
during this lane (cc12d566 → b7b60a18 → 46db04dc → cb87fb8b → 8c50607f →
2953d9d2 → 8b6a6d7e); the held branch sits one merge behind the latest
head because M1 merged during the rebase window — both PRs are mergeable
(pure additions, no conflicts possible) and the coordinator merges them
as-is.

## Landing summary

| Batch | Contents | Files | Bytes | Commit (rebased) |
|---|---|---|---|---|
| b1 | Tier-0 AKI N64 five + UR + decode scripts | 441 | 56.4 MB | `6eb47bde` |
| b2 | Benoit + Kiko (split) + 10 map sidecars | 16 | 81.7 MB | `ef2c8cf3` |
| b3 | Arenas-shows evidence (PPMs → PNG) | 278 | 76.5 MB | `8bca03e5` |
| b4 | Real-crowd-arena (DDS + JSFB + docs) | 406 | 235.8 MB | `1fa25fba` |
| b5 | Creator-KoC2 + bodytex-map | 664 | 65.9 MB | `7b282097` |
| b6 | Tripo-wireup + John Ford + hunt-72 manifests | 49 | 11.3 MB | `35398fa4` |
| b7 | JSFB decoded tables (MotionParameter minified) | 27 | 60.7 MB | `65618656` |
| b8 | Sweep GLBs (Theory split + 13) | 19 | 140.4 MB | `cdd58e10` |
| b9 | Sweep records (~70 lanes) | 2,147 | 243.9 MB | `96a3a04f` |
| b10 | Creator-VPW2 portraits/headshots + tools | 205 | 3.6 MB | `3b17eefe` |
| report | HELD-REPORT.md (this file) | 1 | — | |
| **Total** | | **4,253** | **~976 MB** | |

Original (pre-rebase) commits: b1 `a245c6f6`, b2 `0da651bf`, b3 `efb4bdc1`,
b4 `6165314c`, b5 `cd1fb79a`, b6 `acb3aadf`, b7 `1570b640`, b8 `2ba9220a`,
b9 `05e312d0`, b10 `8792e674`. The rebase replayed the same manifests with
the same blob SHAs (0 re-uploads) onto the new bases; only the commit SHAs
changed.

## Rebase

PR #497 rebased from `46db04dc` onto `2953d9d2` (7 commits replayed,
branch force-updated, temp branch deleted). PR #502 rebased from
`8c50607f` onto `8b6a6d7e` (3 commits replayed, branch force-updated,
temp branch deleted). Both PRs verified mergeable after the rebase via
the PR API, and verified via the PR files endpoint (see § Verification).

## Verification (post-rebase, via PR files endpoint — paginated)

- PR #497: **1,881 files, ALL "added"** (0 modified, 0 removed) — exactly
  the manifest total (441+16+278+406+664+49+27). No rebase overwrite.
- PR #502: **2,371 files, ALL "added"** (0 modified, 0 removed) — exactly
  the manifest total (19+2,147+205).
- Both PRs: mergeable=true, mergeable_state "unstable" (pre-existing CI
  breakage — same as the other sweep PRs; not caused by this lane).
- The compare API caps its file list at 300, so the paginated PR files
  endpoint was used instead (the compare's commit counts — 7 and 3 —
  match).
- Split-file integrity: Kiko (4 parts) + Theory (5 parts) reassembled +
  SHA-256-verified before landing; READMEs sit next to the parts.
- Blob-level: every file's git blob SHA is recorded in the lane's
  `logs/b*-blobs.jsonl` files (4,252 entries); the rebase replays
  resumed 100% of blobs (0 re-uploads), proving the content is identical.

Verification: paginated PR files endpoint on both PRs (see § Verification;
the compare API caps at 300 files and the tree API truncates on this repo —
neither was trusted for counts). Blob SHAs verified per batch via the push
driver's blob-state files. Secrets-grepped clean (see § Secrets).

## Held items — disposition

### 1. Arenas-shows remainder (229 MB) — LANDED (b3)
279 files were blobcheck-missing in round 3; all alive on disk. Landed
278 (76.5 MB): the 29 vertplot PPMs (146.2 MB) were losslessly converted
to `_rgb.png` (0.2 MB total, pixel-identical verified) and land as PNGs;
the `tools/gitleaks` binary (7 MB) does NOT land (downloadable tool).
Destinations: `docs/lane-records/arenas-shows/{arenas,logos}/`.

### 2. Real-crowd-arena remainder (285 MB) — LANDED (b4)
415 files blobcheck-missing, all alive. Landed 406 (235.8 MB):
296 DDS (6 community packs — SHA-compared across packs: 54 of 85 shared
paths differ, so all 6 packs land; only 14 paths are byte-identical),
53 audience-2k26 JSFB, 5 decoded JSFB JSONs, 2 C_00 GLBs, 2 crowd tools,
48 docs/logs/evidence. NOT landed: AudienceLab_1.1.0.zip (41.6 MB,
third-party tool → Drive/archive), Crowd_Signs_MiniPack zip (7 MB,
unextracted mod archive → Drive/archive), 2 `.pyc`, 5 `.api-tmp/` temp
JSONs. DDS → `assets/models/crowd/textures/community-textures/` (no DDS
existed anywhere under `assets/models/` before — this introduces the
format there, next to the crowd models + the `tools/crowd/` DDS tooling).

### 3. Creator-KoC2 workbench (174 MB) — LANDED, canonical set only (b5)
- `glb_fullcolor/` (142 GLBs, 58.8 MB) → `assets/models/koc2/creator-fullcolor/`.
  The 13 missing from 155 (black-tiger, nakamura, misawa, kobashi,
  hashimoto, tenryu, hase, nakajima, nakanishi, inoue, sasaki, gedo,
  hashif-khan) have NO fullcolor GLB on disk despite DONE log lines with
  export times — the exports are gone; most are covered by other (better)
  repo KoC2 models. Their fullcolor renders DO exist (155/155).
- `portraits_color/` + `headshots_color/` (155 JPGs each) →
  `moveset-creator/app/data/koc2/{portraits,headshots}/`.
- Pipeline scripts → `tools/koc2-creator/`; docs + sheets + verify →
  `docs/lane-records/creator-koc2-renders/`; `koc2-bodytex-map/` (mapping
  + REPORT + scripts + sample models/textures, 1.9 MB, blobcheck-missing)
  → `docs/lane-records/koc2-bodytex-map/`.
- NOT landed: `glb/` gray (superseded by fullcolor), `glb_tex/` face-only
  (PART-A.md: explicitly superseded), `obj/` (regenerable from mdl +
  `assemble_all.py`), `tex/`/`mdl/`/`elf/` (re-downloadable from
  western-heart), render PNGs (intermediates; JPGs land).

### 4. Tier-0 AKI decode (56 + 67 MB) — LANDED 56 MB (b1); 67 MB judged
- The 56 MB `output/aki-n64-five/` (427 files) lands per PR-ASSEMBLY.md
  to `assets/moves/aki-n64-five/` (move_library.json 15.1 MB is the
  biggest single blob — under the 25 MB cap). UR files land to
  `tools/moves/` (4 files; `ur_bank_to_bannon.py` lands as
  `ur_bank_to_bannon_tier0.py` because the repo already has a DIFFERENT
  211-line `ur_bank_to_bannon.py` — the local 603-line tier-0 converter
  must not overwrite it). The 7 N64 decode scripts land to
  `tools/aki/n64-five/`; PR-ASSEMBLY.md to lane-records.
- `per-wrestler-all.json` (66 MB) does NOT land: it is a superseded
  aggregate. Its entries lack the `counts`/`source`/`source_game` fields
  the canonical per-wrestler files carry, and hold raw slot-level moves
  (412 slots vs 313 distinct for ali_baba) whose only unique fields are
  `anim_offset` + `bone_sha256` — re-decodable from the ROMs + the
  decode scripts landing here. PR-ASSEMBLY.md never staged it.
- N64 ROMs (2 × .z64, 66 MB) do NOT land (game ROMs → Drive/archive).

### 5. Wave3d Benoit GLB (4.8 MB) — LANDED (b2)
`chris_benoit_2006_attire1_2007base.glb` → `assets/models/2k26/chris_benoit_2006/`
as a working file (no ruling exists; the repo's `chris_benoit_2006_attire1.glb`
is 99.8% the size but a different blob — NOT deleted, NOT overwritten).

### 6. Tripo-wireup-2 Kiko GLB (76.8 MB) — LANDED, split (b2)
Confirmed the full-fidelity original: it is the meshopt-DECOMPRESSED
version of the repo's 26.9 MB `kiko_tanaka_attire02.glb`
(tripo-wireup-2 REPORT.md + `decompress_meshopt.py`). Split into 4 parts
(≤25 MB each) + README with reassembly + SHA-256
(`23d870d0…bf8293`, reassembly verified before landing).

### 7. 47 v2 AKI clip mismatches — NOT LANDED (superseded)
Direction resolved by diffing against the repo: local copies are
**converter-v1** output (`tools/aki/aki_to_bannon.py v1, rotation-only
FK`); the repo holds **v2/v3.1** output (pelvis ride + floor IK, and
v3.1 relativized yaw-capable hinges) for the same clips — all 42
keyframes differ, repo's are the newer conversion. The 47th file is the
v2-era `index.json` (202 keys, 34,787 B) vs the repo's newer one
(38,844 B). Landing these would DOWNGRADE the clips. Local files stay
on disk; a cleanup lane may delete them as superseded.

### 8. Downloads (~3.9 GB claimed, ~8.1 GB measured) — NOT LANDED
Re-surveyed: dlc-hunt 2.39 GB, nxt 1.10 GB, preextracted 2.73 GB,
batch-a 0.41 GB, hunt-72 batches 1.68 GB. Contents are mod/game archives
(.rar/.zip/.7z, extensionless RAR/ZIP), raw game files (.dds/.mdl/.pac),
and 2 installers (.exe) — none belongs in git. Destination: Drive/archive
(the 5TB Google Drive is the project's big-file store). Small text
records inside were checked individually: HUNT_REPORT.md already in repo
(blobcheck FOUND); SHA256SUMS.txt (batch-d1) + entrance_direct_url.txt
(batch-u5) blobcheck-missing → landed in b6 as records.

### 9. Binary-retry (~84 MB) — NOT RUN (needs Mars)
Per the brief: 30 staged batches, ~30–35 approval cards, needs Mars
present. Untouched. Plan in round-2 `lane-d-retry/REPORT.md` §1.
(Note: round-2's STATE.md head `798f3ef1` is stale — lane D's arcade
commit advanced `muse/wrestling-arcade` to `1fc8a211`; the driver reads
the head live, so the resume is unaffected.)

### 10. preview-clips (7.2 GB) — NOT TOUCHED (arcade side)

## Round-2 held items — disposition

- **Decoded JSFB tables (~78 MB)** — LANDED (b7, `docs/2k26-decoded-tables/`).
  26 files; 3 sampled blobchecks all MISSING. MotionParameter minified
  (32.3 → 13.9 MB, data-identical, verified by re-parse).
- **Physics evidence + Morpheme mirror** — NOT landed, needs Mars's decision
  (round-2 hold stands; evidence + a GitHub-404 runtime mirror).
- **moveset-variants run4 (108 MB)** — NOT landed, needs Mars (push
  approval-blocked since 2026-11-21).
- **showcase-match (~275 MB)** — NOT landed, flag-blocked lane.
- **2k-skinning extracted/ + play/ + scale/ (~472 MB)** — NOT landed
  (round-2 hold stands; extracted sources not in any repo).
- **decrypted/ (0.64 GB)** — NOT touched (active decode work).
- **koc2-english (826 MB)** — arcade side, untouched.
- **bannon-verify-and-complete/lanes/ (265 MB)** — NOT swept in this lane
  (live verify program; the repo has `docs/verify-program/` — a subtree
  hash-compare would resolve it in a follow-up).
- **version-gallery renders-src/ + previews/ (105 MB)** — NOT landed
  (source renders for the landed sheets-v2; regenerable from repo GLBs
  at real Blender cost; kept as evidence on disk).
- **nakamura-side-by-side/ (306 MB)** — NOT landed (frames + video evidence).
- **bannon-movement/evidence/ (73 MB)** — NOT touched (off-limits with `fix/`).
- **bannon-hidden-wireup/brock-mod-hunt/ (52 MB)** — NOT touched (live
  central-wiring lane converting it now).
- **v11_mvs (40.7 MB) + concretedragon-itch/** — NOT touched (do-not-delete).

## Workdir sweep — method + results

Surveyed 187 Bannon workdirs (Nov 19–23). Excluded: live lanes (LOD
Animal, crush program + 4 crush dirs, Brock/Mil + mil-*, Minotaur/Pablo,
menu, central-wiring, newer-models-landing, default-upgrades, main-port-2,
canon-matching, teams-factions, wizard-gang, model-gap, era-fix,
crowd-arena-program, camera-fix, v3-deploy(-2), jericho-eras,
animal-entrance-graft, 2k26-part-swap, fg04-exe, working-game,
full-2k26-pull, merge-coordinator, roster-738, sting-rig, hidden-wireup,
goldust-showme, nakamura-noah-swap, partfit-decode, tripo-wireup-2,
bannon-upgrade/, bannon-movement/), held-covered dirs (landed in b1–b7),
arcade dirs, and round-2/3 decided holds (above).

Method: per-subtree recursive tree fetches (full-tree fetch truncates) →
60,733 repo basenames; local files compared by basename → 13,375
basename-absent files (2.39 GB) across 104 dirs; then per-dir triage +
per-file git-blob-SHA checks for all 122 GLB candidates.

### Sweep GLBs (122 blobchecked; 64 already in repo, 58 missing, 15 landed)
- **Already in repo under other names (64 SHAs, 314.6 MB) — skipped:**
  every idle-rig `rigged/` GLB, all 3 Nakamura 2K23 era GLBs, Raja v6,
  Melissa hairswap, C_00 head textured, Neville flipped, all KoC2-celeb
  rigged GLBs, stick_up donor, cubist_vader_base, cody probe.
- **Missing but judged intermediates (43 SHAs) — skipped, on disk:**
  anim-perfect-rigs clean/aligned/base/tpose variants (~150 MB;
  intermediates of the landed `_flipped` finals; derivation scripts land
  in b9), idle-rig A-pose variants (11 × 0.4 MB), hunt-72 plain/prepped
  VPW2 (6 × 0.1 MB), converter-fix verify GLBs (gable_new, gable_base_new,
  C_00_new_lod0), preextracted-hunt check GLBs (eddie/goldust), noah
  unversioned hairfix (superseded by v6), black-tiger raw/clean/base
  (pipeline stages of the landed black_tiger_2k22).
- **Landed (b8, 15 GLBs, ~140 MB):** Theory rigged plain (88.8 MB, split
  in 5 + README), Cactus Jack posed ×2, Mangle parts ×3, Noah hairfix v6,
  Auditor blends ×2, Eddie 2K22 textured + Dimma mask, Melissa bakes ×2,
  CODY skinned-fixed. Full blobcheck table: `blobcheck_sweep_glb.json`.

### Sweep records (b9, 2,147 files, 243.9 MB)
`docs/lane-records/<lane>/` for ~70 finished lanes (reports, audits,
catalogs, scripts, manifests, curated proof renders) + a few direct
placements (`tools/aki/aki_to_bannon_v3.py`,
`tools/2k26-clip-link/clip-catalog-v2.json`,
`tools/arenas/profiles_table.js`, `docs/CONTROLS_SPEC.md`,
`docs/PROCEDURAL_LAST_RULE.md`, `docs/WE_NEED_IT_ALL.md`).
Skipped classes (with counts in `sweep_raw2.txt`): API tree snapshots,
BANNON_v150.html copies (~300 MB), bulk render evidence (~1,500 frames),
upstream tool sources (aurora, OpenTK), third-party sources, saved
listing pages (.htm), unused textures, superseded/ + render_in/ dupes.
License-rule + community-cracked-rule AGENTS files NOT landed (rule
proposals needing Mars's ruling; cf. PR #237).

### Creator-VPW2 (b10, 205 files, 3.6 MB)
196 JPG portraits/headshots (98 wrestlers) → `moveset-creator/app/data/vpw2/`;
7 pipeline scripts + 2 txt → `tools/vpw2-creator/`. The 4,449 work PNGs,
4,941 extracted models, 2,564 assembled files, 1,906 textures are
workbench/intermediates — not landed.

### Anim-perfect-rigs re-verification (round-3 casualty)
Round 3's tier-5 blobcheck died on the rate limit. Re-run here as part of
the sweep GLB blobcheck (26 GLBs): 11 SHAs found in repo, 15 missing —
all 15 missing are workbench variants judged above (scripts + JSON
reports land in b9; GLBs stay on disk as re-derivable intermediates).

## Oracle VM survey (one probe, read-only, 2026-11-23 ~11:05 EST)

SSH worked on the first attempt (contrast round-2 lane C: 12 failed
attempts). `/data/steam` does NOT exist. `~/bannon-*` dirs (26):

| Dir | Size | Note |
|---|---|---|
| bannon-movement-probe | 2.2 G | largest; content not surveyed (one probe only) |
| bannon-k26-test | 2.0 G | |
| bannon-physics-reconcile | 579 M | |
| bannon-attire-test | 199 M | |
| bannon-v3-deploy | 164 M | live deploy dir |
| bannon-euphoria | 153 M | |
| bannon-other-games | 121 M | |
| bannon-dyn-defects | 78 M | |
| bannon-showcase-match | 38 M | |
| bannon-g2-verify | 33 M | |
| bannon-redeploy-mirror | 32 M | |
| bannon-v3-deploy-2 | 24 M | |
| bannon-camera-fix | 21 M | |
| bannon-scale-probe | 13 M | |
| bannon-og-test | 34 M | |
| bannon-charaction-test | 8.1 M | |
| bannon-desk-verify-tmp | 7.1 M | |
| bannon-quarantine | 4.9 M | |
| bannon-quarantine4 | 3.5 M | |
| bannon-desk-verify | 760 K | |
| bannon-push-src | 140 K | |
| bannon-quarantine5 | 56 K | |
| bannon-v2-playtest | 40 K | |
| bannon-model-deform-fix | 8.0 K | empty |
| bannon-skinning-harness | 4.0 K | empty |

Whether any of this is unpushed work cannot be determined from sizes
alone — a follow-up lane with SSH access needs to survey contents
(esp. movement-probe, k26-test, physics-reconcile). No second probe was
made (one-probe rule).

## Secrets

No gitleaks binary on this VM. All 4,252 staged files were grepped for
`ghp_` / `github_pat_` / `gho_` / `sk-` / `AKIA` / `xox*` / private-key
blocks / `Authorization: Bearer` / `access_token=` / password assignments:
**clean**. 17 cookie files (`cookies*.txt`, Netscape format — one
contained a live Google NID session cookie) found in the sweep manifests
were **stripped before push** and are listed here, not landed.

## Rate discipline

Rate checked before each push phase (`gh api rate_limit` — free). Peak
usage stayed inside the hourly window; the window reset mid-push
(remaining 3,168 → fresh 5,000). No 403 hit. Pushes ran sequentially
(workers ≤ 2) so the arcade side + merge lane keep their share.

## Open / needs a decision

1. **Binary-retry** — needs Mars present + ~30–35 approval cards.
2. **Physics evidence + Morpheme mirror, moveset-variants run4,
   showcase-match** — need Mars/coordinator rulings (round-2 holds).
3. **License-rule AGENTS files** — need Mars's ruling (cf. PR #237).
4. **Oracle VM contents** — follow-up survey lane (see above).
5. **13 missing KoC2 fullcolor GLBs** — exports lost; re-export from the
   lane's pipeline or accept the repo's other KoC2 models for those 13.
6. **Benoit `_2007base` + Kiko full-fidelity + Theory plain** — landed as
   working/archive files; wiring them into roster/model_sources is a
   follow-up decision (no wiring done here — this lane lands files only).
7. **verify-and-complete/lanes/** — subtree hash-compare follow-up.
8. **Per-wrestler-all.json + 47 v1 clips + anim-perfect variants** — judged
   superseded/intermediate; a cleanup lane may delete them (this lane
   deletes nothing).
