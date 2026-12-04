# Bannon — finish-everything-doable-here (2026-11-22)

**Scope of this run:** every unfinished item in the files listed below that can be finished in this workspace — no VM, no browser login, no purchase. Read-only GitHub except text PRs via the GitHub MCP push-files route.
Files read: `bannon-rings-6-8/ADAPTED.md`, `bannon-rings-6-8/wiring/WIRING_PLAN.md`, `bannon-rings-6-8/INVENTORY.md`, `bannon-branding-measurements.md`, `bannon-2k26-announce-table/announce-table-measurements.md`, `bannon-weapons-cages-matchtypes-menus.md` (+ 3 part files), `bannon-HANDOFF-2K26-100-percent.md`, `bannon-batch-A1-prep.md`, `bannon-tna-impact-ps2.md`.

## 1. FINISHED — rings wiring PR (the headline item)

### PR #389 — OPEN, awaiting Mars review + the GLB push
- **URL:** https://github.com/mhvnsnt/Bannon/pull/389
- **Branch:** `muse/rings-nsided-wiring` (from `muse/web-upgrade` @ `3e65f2ab`) · **Commit:** `0ca9b326ae7cd9f3ea7933467052ea26756affa8` — verified on origin (commit list shows it on top of `3e65f2ab`).
- **Base:** `muse/web-upgrade` (NOT main). Add-only, no force. CHECKPOINT.md updated in the PR.
- **Head moved:** the wiring plan was written against `eb352e4`; head is now `3e65f2ab` (PR #385 merged 2026-11-22 21:10 UTC, model audit wave 2). **All 7 patches were re-verified against the new head: dry-run clean, applied clean in a sandbox, zero drift.** `py_compile` clean, `node --check` clean (brick + `bundle_apk_assets.cjs`), patched `octagon.json` + both arena specs parse, braces/parens balanced on all patched TSX/TS/CPP. The brick JS passes `node --check`.
- **13 text files in the PR:** new brick `tools/ring/BANNON_RING_NSIDED.html`; patched `src/components/ArenaCustomizer.tsx` (Size/Shape/Variant picker), `src/data/arena_parts_2k.ts` (`18ft-hex` + `octagon-rope` rows, octagon mat 91.4 → 106.7, `RING_SHAPES`/`RING_VARIANTS`), `src/data/arena_spec_bridge.ts` (`ringVariantId`), `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp` (N-gon `BuildRing` + cage steps), `tools/hosting/build_deploy_tree.py` + `scripts/bundle_apk_assets.cjs` (both add `assets/reference/modhunt/glb/rings`), `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` (steps-order fix), `unreal/Content/Data/Arenas/octagon.json` (props → `eightsided_cage.glb`); new `unreal/Content/Data/Arenas/lucha_six_sided.json` + `octagon_roped.json`; `docs/rings-nsided-wiring-plan.md`; `CHECKPOINT.md`.
- **One fix applied on landing (not in the drafts):** `octagon_roped.json` `matHeightCm` 91.4 → **106.7**, to match the octagon GLB mat top (1.067 m) and the patched `RING_SIZES` octagon row — WIRING_PLAN §7.5 recommends 106.7 everywhere. Recorded in the file's `_comment` and the PR body.
- **NOT in the PR (binaries cannot go through text push):** the 7 GLBs (~1.2 MB). They are the VM git-push follow-up — exact commands in §5.1 below. **Do not merge past the GLB push without noting it** — the brick 404s on deploy until the files land (deploy lists are in, files are not).
- **Still unverified in this lane (no `tsc`, no UE compile, no browser):** in-browser test, `tsc`, UE compile, live-match camera (`BANNON_v150.html` 7.97 MB, unread here), `phone_play` census — all VM work, §5.

## 2. FINISHED — branding resize pass + first re-make batch

- **Resize pass DONE** (`bannon-branding-measurements.md` §7.1): the 26 keepers verified by PIL (size histogram matches the doc exactly: 1600²×27, 1920×1280×28, 1280×1920×1, 2736×912×39, 2240×1120×2 = 97) — **15 logos 1600² → 512×512, 11 mat-centres 1600² → 1024×1024**, LANCZOS, into `~/workspace/bannon-branding/resized/<brand>/`, same filenames. Originals untouched (97 PNGs still in place). 0 verification failures.
- **Re-make batch 1 DONE (4/71, at exact target px, PIL-verified):** STICKUP 05 apron-side → 1024×256 (was portrait 1280×1920 — the worst file in the set), RISING 01 logo → 512×512, BUC 03 mat-centre → 1024×1024, MAPLE 03 mat-centre → 1024×1024. The 4 new files were generated at right aspect then downscaled to exact target px (generator outputs 1600² / 3200×800 natively). The 4 old wrong-aspect files were moved (not deleted) to `<brand>/superseded-wrong-aspect/`. **No rate-limit hit in this batch** (the earlier 429s have cleared for now). Noted in `bannon-branding/INDEX.md`.
- **Also fixed:** `bannon-branded-rings-rebrand.md` §2.3 — floor/wall art exists for **6 brands (BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA)**, not the 3 v1 flagships (ruling C5; gap is now 11 brands, not 14).

## 3. FINISHED — all 13 weapon meshes converted to GLB

- **13/13 GLBs in `~/workspace/bannon-weapons-glb/glb/` (20,543,216 B total), inventory in `INVENTORY.md`.** Converted with the repo's own `tools/mcd2glb/mcd2glb.py` + `mcd.py` (fetched from `mhvnsnt/Bannon` @ `3e65f2ab`), from the free mod packs already on disk. Every GLB verified: glTF magic + declared length == actual length, verts/tris match the `.mcd` parse totals exactly.
- Table: 0005 table 40,989 tris · 0046 safety cone 142,433 · 4112 kendo 3,728 · 4124 icepick 1,312 · 4128 crowbar 272 · 4125 clown shoe 4,126 · 4328 RR chair 13,922 · 4412 large door 146,073 · 6333 guitar 70,703 · 9299 casket 46,054 · 9426 thumbtack 109 · 9431 pouch 596 · 7962 microphone 412.
- **Real defect found and fixed:** the casket `.mcd` carries two models both named `Casket_b` (45,024-tri main + 910-tri low); the stock tool's last-wins name dedup silently dropped the main mesh (first GLB was 1,030 tris vs 46,054 in the file). Fixed with a local converter copy (`mcd2glb_dup.py`, repo tool untouched) that keeps same-file duplicates as `Casket_b_dup2` — rebuilt GLB is 12 meshes / 64,600 verts / 46,054 tris, exact match. **Upstream gap to file:** same-file duplicate mesh names must not last-win; the 10 `*_Col` collision boxes are also in the GLB as meshes.
- **Not done for weapons (needs VM / follow-up):** `.dds` → WebP textures, `.hkt` → Rapier colliders, decimation for phone (0046 cone 142k tris and 4412 door 146k tris are each ~23% of the 617k live-build tri budget), mapping onto the 10 `BANNON_WEAPONS` entries, VM git-push of the GLBs + append + `phone_play`. Variants not converted: 0005 with-Legos, light-tube table/door, 4328 blue/brown chairs, 4112 v2 darker, 6333 light-tube crutch — same pipeline, same command.

## 4. PREPARED — actual-arenas artifact handoff (not built here)

- **Package file:** `~/workspace/bannon-rings-6-8/artifact-handoff-actual-arenas.md` — the artifact builder owns the page; this is the package only.
- **Contents:** 7 GLBs (1,221,368 B; tri counts recomputed from GLB index accessors 2026-11-22: 864/864/864/864 hex + Face Club ring, 1,140 roped oct, 660 cage, 7,719 Face Club arena), **14 renders** (1280×720, `renders/`), viewer path `viewer/render.html` + `viewer/glb/` + scenes `six_aaa`/`six_impact`/`six_bannon`/`eight_ring`/`eight_cage`/`faceclub_arena`/`faceclub_ring`.
- **Builder instructions in the package:** replace/extend the artifact's existing `id="sixsided"` section (old procedural render — do not leave both claiming to be the six-sided ring); label AAA/IMPACT as mod replicas, not canon; flag the cage fence 2.40 m vs 1.753 m spec mismatch; Face Club textures unmapped; correct `bannon-actual-arenas/INVENTORY.md` §4, which is now stale ("NO six-sided GLB exists").

## 5. HEX-SCALE DECISION — checked options for the owner (WIRING_PLAN §7.1)

The brick defaults to true 18 ft and does **not** choose. All numbers below were recomputed 2026-11-22 (not copied): gameplay rect 7×5 m, rect corner (3.5, 2.5) = **4.301 m** from centre at 35.54°. Hex boundary in the corner direction = apothem / cos(5.54°) = **2.387 × scale**. The 0.42 m rope-catch inset is the practical tolerance (the octagon passes the same test: its boundary in the corner direction is 4.336 m vs the 4.301 m rect corner — clears by ~0.035 m).

| Option | Scale | Corner-to-corner | Apothem | Hex boundary in corner direction | Rect corner 4.301 m | Verdict |
|---|---|---|---|---|---|---|
| **A. Scale GLB ×1.75** (TNA scale, procedural hex precedent) | ×1.75 | **31.5 ft** (9.60 m) | 4.158 m | 4.178 m | Short by **0.123 m — inside the 0.42 m rope-catch inset** | ✅ Works in practice. Costs: a 31.5 ft ring (not a real 18 ft ring); the 14–20 ft validator cap must be lifted for this case; camera ×1.302 (RING ≈ [8.5, 4.2, 8.5]); post diameter scales ×1.75 in the brick (use per-size GLBs to avoid that) |
| **B. Scale GLB ×1.20** (DJV scale) | ×1.20 | 21.6 ft (6.58 m) | 2.851 m | 2.865 m | Short by **1.436 m — far outside the inset** | ❌ **Does NOT work on the TNA hex.** ⚠️ The ×1.20 figure only works on the **Face Club ring** (base apothem 3.5 m → 4.20 m; boundary 4.220 m, short by 0.081 m, inside the inset). If the owner picks "×1.20", clarify: Face Club ring only, not the TNA/AAA/IMPACT hex |
| **C. Shrink the gameplay rect** | 1.0 (true 18 ft) | 18 ft | 2.376 m | 2.387 m | Rect becomes **5.486 × 4.752 m** (hex bbox half-extents 2.743 × 2.376), area 26.07 m² vs 35 m² (**−25.5%**) | ✅ Ring stays real-size. Costs: the fight area shrinks a quarter; moves tuned for the 7×5 rect need re-checking; camera ×0.744 (RING ≈ [4.8, 2.4, 4.8]) |

- **Not recommended (from the plan, confirmed by the numbers):** keep true scale and let the rope catch do the work — rect corners stick out 1.9 m past the ropes; fighters would clip through at the corners.
- **Octagon needs no decision:** true 30 ft scale is fine (see the boundary check above); camera ×1.178 (RING ≈ [7.7, 3.8, 7.7]).
- **Other owner decisions still open (do not ship past without a call):** LUCHA rebrand + roped-octagon brand (RISING vs IRONDOJO — only LUCHA six-sided is owner-confirmed); cage fence 2.40 m (GLB) vs 1.753 m spec (recommend rebuilding the GLB); octagon mat 106.7 cm everywhere (recommended — matches the 2K kit; the PR already moves the catalog row, `octagon.json` itself still says 91.4); one vs two staircases (GLBs bake one centred set; square default is two).

## 6. EVERY OTHER UNFINISHED ITEM — doable here vs VM-only

### 6.1 Doable here — NOT done in this run (exact next command each)

| Item | Source | Exact next step |
|---|---|---|
| Branding re-makes, remaining **67** | `bannon-branding-measurements.md` §7.2 | Generate in batches of 4, target px in every prompt, PIL-verify before counting done. Next batch (worst-first): NETFED 03 mat-centre 1024×1024, SANDLOT 03 mat-centre 1024×1024, SHINOBI 03 mat-centre 1024×1024, one 02 wordmark-lockup 2048×512 (any brand). Then all 02/04/06/07/08. Old wrong files → `<brand>/superseded-wrong-aspect/`. |
| Branding new images, **243** missing (surfaces 09–20) | §7.3 | Same batches-of-4 pattern, §4 targets from the start. |
| Registry apron fix (17 PNGs at 1024×128 vs ruled 1024×256) | §3 C1, §7.4 | Either re-make 17 aprons at 1024×256 (generation, batches of 4) **or** file a correction to the registry note with a cited source (repo text edit via a small PR). Do NOT stretch 1024×128 → 1024×256 — that distorts the art. |
| Weapons `.dds` → WebP textures (13 props) | `bannon-weapons-cages-matchtypes-menus.md` §1.2 | Extract the `Textures/*.dds` beside each converted `.mcd` from the same zips, decode (DXT) and write WebP next to the GLBs. No DDS decoder was exercised in this lane — prove it on `tac_color.dds` (699,192 B) first. |
| Weapons variants (0005 with-Legos, light-tube table/door, 4328 blue/brown, 4112 v2, 6333 crutch) | §1.2 | Same pipeline as §3: `python3 tools/mcd2glb/mcd2glb.py <out.glb> <name> <file.mcd>`, verify totals match `mcd.py`. |
| Casket upstream gap | §3 above | File against the repo tool: same-file duplicate mesh names must not last-win (`tools/mcd2glb/mcd2glb.py`, `seen` dict). Local fix exists in `/tmp/rings-verify/weapons/mcd2glb_dup.py` — that file is in /tmp and will NOT persist; re-derive it from the note in `bannon-weapons-glb/INVENTORY.md` if needed. |
| `bannon-wiring-weapons-cages-mitb/` bricks (`BANNON_WEAPONS_2K26.html`, `BANNON_CAGES.html`, `BANNON_MITB.html`) | weapons/menus file §4 | Review against the 13 new GLBs + cage CAK plan; the append itself is VM-only (§6.2). |

### 6.2 VM-only (exact next command each — nothing here can run these)

| Item | Why VM-only | Exact next command |
|---|---|---|
| **Push the 7 ring GLBs for PR #389** | Binaries; no git auth in shell; text push cannot carry them | On the VM, from a `mhvnsnt/Bannon` checkout on `muse/rings-nsided-wiring`: `cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage,faceclub_ring,faceclub_arena}.glb assets/reference/modhunt/glb/rings/ && git add assets/reference/modhunt/glb/rings/*.glb && git commit -m "rings: six/eight-sided + Face Club GLBs" && git push origin muse/rings-nsided-wiring` (~1.2 MB, no LFS needed). Then verify on origin and mark PR #389 ready. |
| **Push the 13 weapon GLBs** | Binaries, 20.5 MB | New branch from `muse/web-upgrade` (do NOT stack on the rings branch — different review), same `cp` + `git add/commit/push` pattern into `assets/reference/weapons/` (or the path `BANNON_WEAPONS` expects). Decimate 0046/4412 first (see §3). |
| **TNA Impact! 36 pieces → Bannon PR #382** | 99 MB binary pieces; same shape as WH #1818 | On the VM: copy `~/workspace/bannon-tna-impact-ps2/staging/teardown/` in, run `teardown/tna-impact/push-batches.sh` (18 batched commits), verify all 36 pieces + reassembled hash vs MANIFEST, mark PR #382 ready. Do NOT delete the Western Heart source until #382 is merged AND verified. |
| **TNA PHM vertex decode** | Needs Ghidra + `TNAPOV.ELF` (PS2 MIPS) on the VM | Install Ghidra, load `extracted/iso/TNAPOV.ELF`, find the PHM loader (chunk-magic compare + `0x80000000` fixups), recover the vertex record layout, decode `phm/ORLANDO1_ORLANDO.phm` → `glb/tna_sixsided_ring.glb` (mat top 1.067 m, 18 ft, 3 ropes at 20/38/56 in as cylinders — ropes are procedural capsules in-game). Fallback: PCSX2 + Ninja Ripper frame capture on a GPU host. |
| **Batch A1 — Tier 0 bf02 decodes** | Inputs + walker lib live on the Oracle VM only | On the VM: `git checkout -b muse/tier0-bf02-decodes muse/web-upgrade`, then per file `node tools/2k26-pull-tiers/jsfb-walk.js <file.jsfb> <out.json>` for the 8 files in `bannon-batch-A1-prep.md` (base `/data/2k/extracted/2k26-subsets/bakedfile02/`), summarise + `analyze-tier0.js`, land compact JSONs, PR vs `muse/web-upgrade`. |
| **Batch A2 — merges #369 → #352 → #356** | Mars review required on each; merge order matters | Merge #369 (steps) first, then #352 (150 clips), then #356 (bf02+bf50 CAKs), CHECKPOINT.md first each time, no force. Then #358, #371, #372, #198, #374, #375 in dependency order. |
| **Batch A3 — the append (first batch that moves live % off 0%)** | Needs a checkout + hosted build + Playwright | On the VM: `tools/bricks-2k26/append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py` (idempotent), deploy-tree check in BOTH lists, fresh `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, save `report.json`. |
| **PR #389 verification (tsc, UE compile, in-browser, live camera)** | No `tsc`/UE toolchain/browser here | `tsc` on the patched TSX/TS; UE compile of the patched `BannonArenaBuilder.cpp`; headless-browser run of `BANNON_RING_NSIDED.html` (`ring_2k_truth.cjs` pattern + `arena_catalog_capture.cjs` with the new variants + `phone_play` census); read the live-match camera in `BANNON_v150.html` (7.97 MB) and apply the §5 preset factors (oct ×1.178, hex ×0.744, hex×1.75 ×1.302). |
| **Announce-table .mcd measurement** | Files inside bakedfile01 on the owner's 2K26 install | Extract `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` + `Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd` (+ 4407–4409 '22 set) with Aurora CAK Foundry; `python3 tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb`; `python3 tools/scale/measure_glb.py <file>.glb`; DDS-header read for cover px. Until then quote 240×75×76 cm as "Bannon UE slot default", never as "2K26 mesh measured". |
| **CAK extraction lane — cages first** | VM disk + `unarc` + Aurora | Rev Free Pack `.cak` (Chamber) → HIAC 2009 `.cak` → TLC 2009 `.cak` → WM42/20/30 + Colosseum → ERAS resume (`curl -C -`, ~1.06 GB left). YOBJ→GLB, per-mesh tri dump, decimate, re-skin to Bannon canon. Do not commit raw `.cak`s. Do NOT re-attempt the dead OG Chamber zip (1,652 B HTML, Drive 404). |
| **DUST Weapons Pack** | Needs logged-in browser fetch (Patreon, free attachment) | Browser task with Patreon login: pull the DUST pack (SMashZ) — only the Unreal Table/Dominik's Hammer/Flash Grenade matter (table/ladder are stock; hammer/grenade have no stock equivalent). Parent to arrange. |
| **Mega batch (Chair Variants, Lightsaber, JCW, Tribute)** | Needs a Mega client set up | Set up Mega client on the VM, pull the free packs, convert `.mcd` → GLB with the §3 pipeline. |
| **ChucketCharls64 six-sided mod (actual file)** | Paywalled $5/mo Patreon + Discord; owner call, not bought | Owner decision only. Do NOT bypass the paywall. |
| **Sdb decryption** | 12 + 6 Orion `.sdb` extracted, 0 decoded (encrypted) | Check the sibling SDB lane's result first — do not start a fresh crack. Blocks move names, belt names, UI strings, Island dialogue. |
| **Batches A4–A8 (shows, Universe, Island, remaining modes/extraction)** | All depend on A1–A3 + VM resources | Follow `bannon-HANDOFF-2K26-100-percent.md` §4 in order; do not skip ahead. |

### 6.3 Owner-gated (no command runs until the owner calls it)

- Hex scale (§5) · LUCHA rebrand + roped-octagon brand (RISING vs IRONDOJO) · cage fence 2.40 m vs 1.753 m · one vs two staircases · ChucketCharls64 $5/mo · weekly show names for the 10 brands without one · BANNON + SHINOBI six-sided (proposed) · Chamber → OCTAGON or BUC · ragdoll dial A/B · escape system (pick exactly one) · Showcase canon subject · repo public vs self-hosted runner (CI/Pages frozen) · Cascadeur $96/yr · CPW $14.99 Steam.
- Standing owner directions (do not re-litigate): proprietary code is fine to use (this is a mod); "cracked" = already cracked/decoded, not leaked SDKs; get closed/closed-source/unbuyable stuff anyway possible via the closest equivalent; $0 spent where a free version exists; Bannon Arcade is NOT abandoned (live at 132.145.194.139, 30 games).

## 7. Files produced / changed in this run

- `~/workspace/bannon-finish-here.md` (this file)
- PR #389: https://github.com/mhvnsnt/Bannon/pull/389 (branch `muse/rings-nsided-wiring`, commit `0ca9b326ae7cd9f3ea7933467052ea26756affa8`)
- `~/workspace/bannon-rings-6-8/artifact-handoff-actual-arenas.md`
- `~/workspace/bannon-weapons-glb/glb/` (13 GLBs) + `~/workspace/bannon-weapons-glb/INVENTORY.md`
- `~/workspace/bannon-branding/resized/` (26 files) + 4 re-made images at exact target px + 4 old files retired to `<brand>/superseded-wrong-aspect/` + `bannon-branding/INDEX.md` note
- `~/workspace/bannon-branded-rings-rebrand.md` §2.3 corrected (6 brands with floor/wall, not 3)
- Scratch (not deliverables, in /tmp): `/tmp/rings-verify/` — head files, sandbox patch test, PR snapshot source, weapons conversion workdir. The local converter fix `mcd2glb_dup.py` lives there and will NOT persist — see §6.1.

## 8. Observed, not part of this task

- `~/MEMORY.md` changed during this run from outside this conversation (Western Heart: King `.tkmvst` now recorded as living ONLY as a GitHub Actions artifact, run 44858568891, expires ~2027-02-19 — not in the repo or a release). No action taken here; flagging so the parent knows the injected context moved.
- PR #376 (2K26 100% handoff) is open; the open-PR list has grown past 28 since the handoff was written (PR #389 is now the newest). The handoff's §2 percents (content ~10%, structure 43%, code 0/28, appended/live 0%) were not re-audited in this lane.
