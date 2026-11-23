# Bannon missing-list lane 6 — art assets audit

**Date:** 2026-11-22 · **Lane:** missing-list 6 (branding surfaces, arenas/textures, characters/renders, audio, videos)
**Owner:** Marquis Whitacre · **Repo:** `mhvnsnt/Bannon` (private) · **main** `eb352e4` · **web-upgrade** `2ce41ce0`
**Method:** PIL measurement of every branding PNG; structural GLB parse (my own code — mesh/material/image/texture counts from the JSON chunk, no lane scripts run); read-only GitHub MCP checks (`get_file_contents` on main, plus `sha: 2ce41ce0` for web-upgrade). No repo clone. No scripts from prior lane files were executed — one prior lane doc (`bannon-stages-textured-complete.md`) carries an execution-risk flag, so its scripts were not run; only plain reads plus independent inspection were used.

## ⚠️ Correction to the task's prior status (branding)

The prior status in the task brief (127 PNGs, 26 keep, 71 re-make, 243 missing, 0 at target px) is **stale — it predates the gap-5 run**. Verified on disk at the start of this lane:

| | Task brief (stale) | Verified at audit start |
|---|---|---|
| Unique brand/surface files | 127 | **137 / 340** |
| At target px | 0 | **62** |
| Keep (right aspect, resize only) | 26 | **26** (target-px copies already in `resized/`) |
| Re-make (wrong aspect) | 71 | **49** |
| Missing entirely | 243 | **203** |

The gap-5 run completed NETFED / PROVING / SANDLOT 09–20 plus re-makes, which accounts for the difference. `~/workspace/bannon-branding/INDEX.md` ("137/340 files on disk, 62 at target size") matches this audit exactly.

## 1. Branding surfaces — 20 surfaces × 17 brands = 340

**Location (workspace only, NOT in the repo):** `~/workspace/bannon-branding/`
**Target px** per `~/workspace/bannon-branding-measurements.md` §4: 01 logo 512×512 · 02 wordmark 2048×512 · 03 mat 1024×1024 · 04/05/06 aprons 1024×256 · 07 pads 512×512 · 08/09 announce 1024×256 · 10 floor 1024×1024 · 11 titantron 1024×512 · 12 LED apron 1024×256 · 13 stage-ramp 1024×512 · 14 barricade 1024×768 · 15 banner-arena 1024×512 · 16 light-rig 1024×768 · 17/18 posters 1024×1536 · 19/20 crowd signs 1024×1280. Apron is 1024×256 (ruling C1), not 1024×128.

### Counts after this lane's batch (PIL-verified)

| | Files |
|---|---|
| Unique brand/surface files in brand dirs | **137 / 340** |
| At target px | **66** (62 before this lane + 4 generated, §1.1) |
| Keep-resize (right aspect, wrong px; target-px copy already in `resized/`) | **26** |
| Re-make (wrong aspect) | **45** |
| Missing entirely | **203** |
| Superseded wrong-aspect files (moved, not deleted) | **26** in `<brand>/superseded-wrong-aspect/` |
| Mechanical resizes in `resized/<brand>/` (all at target px) | **26** |

### Per-brand (brand dirs only)

| Brand | Done | At target | Keep-resize | Re-make | Missing |
|---|---|---|---|---|---|
| awe | 4/20 | 1 (02) | 2 (01, 03) | 1 (04) | 16 (05–20) |
| bannon | 8/20 | 1 (02) | 2 (01, 03) | 5 (04–08) | 12 (09–20) |
| buc | 8/20 | 2 (02, 03) | 1 (01) | 5 (04–08) | 12 (09–20) |
| hollywood | 4/20 | 1 (02) | 2 (01, 03) | 1 (04) | 16 (05–20) |
| irondojo | 4/20 | 1 (02) | 2 (01, 03) | 1 (04) | 16 (05–20) |
| jpcw | 8/20 | 0 | 2 (01, 03) | 6 (02, 04–08) | 12 (09–20) |
| legacy | 8/20 | 0 | 2 (01, 03) | 6 (02, 04–08) | 12 (09–20) |
| lucha | 4/20 | 0 | 2 (01, 03) | 2 (02, 04) | 16 (05–20) |
| maple | 4/20 | 1 (03) | 1 (01) | 2 (02, 04) | 16 (05–20) |
| netfed | **20/20** | 19 | 1 (01) | 0 | 0 |
| nwc | 4/20 | 0 | 2 (01, 03) | 2 (02, 04) | 16 (05–20) |
| octagon | 8/20 | 0 | 2 (01, 03) | 6 (02, 04–08) | 12 (09–20) |
| proving | **20/20** | 18 | 2 (01, 03) | 0 | 0 |
| rising | 8/20 | 1 (01) | 1 (03) | 6 (02, 04–08) | 12 (09–20) |
| sandlot | **20/20** | 19 | 1 (01) | 0 | 0 |
| shinobi | 4/20 | 1 (03) | 1 (01) | 2 (02, 04) | 16 (05–20) |
| stickup | 1/20 | 1 (05) | 0 | 0 | 19 (01–04, 06–20) |

Size histogram (brand dirs, 137 files): 1600×1600 ×27 · 2736×912 ×30 · 1920×1280 ×16 · 2048×512 ×4 · 1024×1024 ×8 · 1280×1920 ×1 (BUC 05, portrait — worst file, still on disk) · 1024×256 ×19 · 512×512 ×4 · 1024×512 ×9 · 1024×768 ×6 · 1024×1536 ×6 · 1024×1280 ×6 · 2240×1120 ×1.
Surfaces with a target-px file anywhere (brand dirs + `resized/`): 66 + 26 = **88 / 340**.

**Wired? NO.** The PNGs live only in the workspace; no branding PNG from this pack is in the repo. The repo registry `assets/images/bannon_show_images.json` v1.0.0 **does exist on main** (73 slots used of a 2,000 cap) but it points at its own logo/apron/titantron art, not these files. The 17 registry aprons at 1024×128 (wrong height per ruling C1) were **not** re-checked in this lane — that claim is per the measurements doc only. Landing step still owed: push the pack to the repo + wire the registry.

### 1.1 Generated this lane — re-make batch 3 (4/4, PIL-verified AT-TARGET)

Media tool **was** available. No rate-limit hit (no HTTP 429). All four arrived at generator-native 3200×800 (correct 4:1 aspect) and were LANCZOS-downscaled in place to **2048×512**, then PIL-verified. Old wrong-aspect files moved (not deleted) to `<brand>/superseded-wrong-aspect/`. The media tool also wrote small `.json` sidecars next to each PNG (metadata, harmless).

| Brand / surface | Colour / tagline | New file | Size after verify |
|---|---|---|---|
| AWE 02 wordmark-lockup | #ffcc33 / GLOBAL SPECTACLE | `bannon-branding/awe/media-generation-02-wordmark-lockup-0-bb5a3158-cfc7-4311-9feb-0f6bbb9d62d3.png` | 2048×512 ✓ |
| BANNON 02 wordmark-lockup | #ff7a1a / THE ARCHITECT | `bannon-branding/bannon/media-generation-02-wordmark-lockup-0-67a2e3de-f2ab-4d6b-8686-d818d3bbbe74.png` | 2048×512 ✓ |
| HOLLYWOOD 02 wordmark-lockup | #d4af37 / BOX OFFICE | `bannon-branding/hollywood/media-generation-02-wordmark-lockup-0-25c44a06-8d5a-43bc-a23e-feea753b87f3.png` | 2048×512 ✓ |
| IRONDOJO 02 wordmark-lockup | #8895a5 / SHOOT-STYLE | `bannon-branding/irondojo/media-generation-02-wordmark-lockup-0-b6303cc9-79b0-4792-8def-55c93c994165.png` | 2048×512 ✓ |

Prompt pattern used (per brand): "Wide horizontal wordmark lockup for \<brand\>, tagline \<TAGLINE\>, primary colour \<hex\> on black, bold condensed wrestling-promotion lettering, flat vector graphic style, no wrestlers, no WWE branding. Output exactly 2048 pixels wide by 512 pixels tall, 4:1 aspect ratio."

### 1.2 Next batch (listed, not generated — batch of 4 per the standing rule)

Worst-first order is wordmarks, then apron-fronts. **8 wordmarks remain** (all 2048×512, same prompt pattern as §1.1):

| # | Brand / surface | Colour / tagline |
|---|---|---|
| 1 | JPCW 02 wordmark-lockup | #33ccff / STRONG STYLE |
| 2 | LEGACY 02 wordmark-lockup | #b8912f / TERRITORY DAYS |
| 3 | LUCHA 02 wordmark-lockup | #e67e22 / #ffd24a / LUCHA ETERNAL |
| 4 | MAPLE 02 wordmark-lockup | #16a085 / THE DUNGEON |
| 5 | NWC 02 wordmark-lockup | #22ff88 / HOSTILE TAKEOVER |
| 6 | OCTAGON 02 wordmark-lockup | #11cfff / NO ESCAPE |
| 7 | RISING 02 wordmark-lockup | #ff3b3b / KING'S ROAD |
| 8 | SHINOBI 02 wordmark-lockup | #39ff14 / LEVEL 99 |

Suggested next batch of 4: JPCW, LEGACY, LUCHA, MAPLE. After wordmarks: all 04 apron-fronts (16 remain, 1024×256), then 05/06/07/08 re-makes (29 remain), then 203 new surfaces 09–20 (STICKUP also needs 01–04, 06–08). STICKUP is the least complete brand (1/20) and its 01–04 previously failed with a `privsep transport failed … Broken pipe` error — retry in a fresh run only.

## 2. Arenas / textures

### 2.1 2K19 arenas — textured GLBs exist, NOT eye-checked

**Location:** `~/workspace/bannon-stages-textured/glb-arena-textured/` — 8 GLBs, 53 MB total, plus `embed-report.json` (5,295 B). Timestamps Nov 22 22:10 — the outputs **do exist**, so the "embed blocked" note in `bannon-stages-textured-complete.md` is stale relative to on-disk state. Structurally verified in this lane (mesh counts and embedded-image counts from the GLB JSON chunks match `embed-report.json` exactly; all images embedded, 0 external):

| GLB | Meshes | Textured | Procedural screens | Unmapped | Images embedded |
|---|---|---|---|---|---|
| arstadium00029 (RAW_2K) | 216 | 216 | 0 | 0 | 16 |
| arstadium00022 (SmackDown) | 215 | 215 | 0 | 0 | 16 |
| arstadium00011 (WrestleMania) | 148 | 119 | 0 | **29** | 23 |
| arentrance00105 (WM entrance) | 77 | 55 | 18 | 4 | 29 |
| arentrance00018 (NXT entrance) | 74 | 62 | 11 | 1 | 18 |
| arfloor00062 | 75 | 61 | 8 | 6 | 26 |
| arceilinglight00007 | 57 | 51 | 0 | 6 | 13 |
| arledapron05 | 4 | 2 | 2 | 0 | 2 |
| **TOTAL** | **866** | **781** | **39** | **46** | **143** |

- **781/866 textured confirmed** (820/866 counting the 39 procedural screens). The 46 unmapped meshes (worst: arstadium00011, 29) still have no texmap entry and need a re-harvest or flat-PBR fallback — do not leave grey.
- **Texmap closure verified:** `texmap-full.json` = 775 entries across the 8 GLBs; 102 distinct PNGs referenced; **all 102 on disk** in `textures-2k19/` (11 MB), 0 missing, 0 unreferenced. (Prior "36 of 102 downloaded" is stale — the download completed.)
- **Renders / eye-check: NOT DONE for these 8.** `renders/` holds 16 PNGs (1280×720, Nov 22 22:11) but only for `bannon_ring`, `eightsided_cage`, `eightsided_ring`, `faceclub_arena`, `faceclub_ring`, `sixsided_aaa`, `sixsided_bannon`, `sixsided_impact` (wide + close each). **Zero renders of any `arstadium` / `arentrance` / `arfloor` / `arceilinglight` / `arledapron` textured GLB.** Eye-check is the open step.
- **Wired? NO.** Workspace outputs only; not rendered, not eye-checked, no landing in the repo found in this lane.
- Other texture sources (per prior doc, not re-counted except where noted): 2K26 ring-kit textures `textures-2k26/` — **56 images + `_index.csv` verified** (26 MB); TNA TIM `~/workspace/bannon-rings-6-8/tim/` — **168 PNGs counted** (prior doc said 160 — corrected); WMXIX 1,167 PNGs in repo `assets/stages/wmxix/textures/` (not on local disk, not re-counted).

### 2.2 Rings / Face Club / Shinobi Island — textured + rendered

**Location:** `~/workspace/bannon-stages-textured/glb-textured/` — 10 GLBs, all with embedded images (verified structurally):

| GLB | Meshes | Images embedded |
|---|---|---|
| bannon_ring.glb | 60 | 4 |
| eightsided_cage.glb / eightsided_ring.glb | 7 / 7 | 6 / 6 |
| faceclub_arena.glb / faceclub_ring.glb | 10 / 8 | 2 / 1 (the 2 Face Club PNGs @22BE/@23F7) |
| shinobi_island_arena.glb / shinobi_island_ring.glb | 11 / 8 | 6 / 2 |
| sixsided_aaa / sixsided_bannon / sixsided_impact.glb | 7 each | 6 each |

- **Shinobi Island reskin: DONE, eye-checked in a prior lane (no grey).** Copies also at `~/workspace/bannon-rings-6-8/glb/shinobi_island_arena.glb`, `shinobi_island_ring.glb` and `viewer/glb/`. Renders: 9 PNGs in `~/workspace/bannon-rings-6-8/renders/` (`shinobi_*`, 1280×520, incl. `_lit` variants). Engine wiring not re-verified in this lane.
- Face Club arena/ring renders exist in both `bannon-stages-textured/renders/` and `bannon-rings-6-8/renders/` (textured wide/close, 1280×720).
- Ring kit: live per prior status (PR #351) — **not re-verified in this lane**.
- Untextured originals still on disk: `~/workspace/bannon-actual-arenas/glb/` (25 GLBs incl. the 2K26 ring-kit pieces) — the pre-texture sources.

## 3. Characters / renders

- **936 charIds audited** (per `bannon-2k-art-replacement-map.md` — waves 1+2 merged to web-upgrade #358/#385). Registry verified in repo: `assets/data/wwe2k26-charid-names.json` exists on main (255 charIds, 225 named, 40 with_model).
- **Stock 2K26 character GLBs: IN REPO, texture state NOT verified per file.** `assets/models/2k26/` on main = 116 entries: **99 wrestler dirs** + 17 files (incl. `index.json` 62,698 B, `joemashups-index.json`, README). Samples verified: `cody_rhodes/` 4 GLBs (`default_attire`, `default_attire__bakedfile01`, `suit`, `suit__bakedfile01`); `cm_punk/` 15 GLBs; `aj_styles/` 1 GLB (`aj_styles_default.glb`, 6,674,324 B). The "**80 stock GLBs to texture**" queue (PRs #359–#367) was **not re-verified** — no per-GLB texture check was run in this lane.
- **Only Cody/Punk/AJ/Flair re-converted to 16 influences** — per the map, **not re-verified** in this lane. Twist helpers undriven (per map).
- **Bannon canon cast: IN REPO.** `assets/characters/` on main = 35 entries: `CHARACTER_IMPORT_LOG.md` (37,041 B) + **34 character dirs** (awa_pop, bruno, buffalo_bill, cain_elias, cornerstone, cyborg_stick_up, doc_frank, edwin_kennedy, jager, kevin, kiko_tanaka, king_tyrant, kinpo, kray_z, kronos, master_sensei, michiko, pablo, pantera, purple_rain, ronye, scimitar, silvertongue, skull, star, tarzanian_devil, theory, titan, trap_shinobi, vain_abel, wreck_patterson, yukihyo, zui). Sample: `pantera/` holds `pantera_attire01.glb` (23,645,536 B), `pantera_attire02.glb` (4,249,888 B) + `moveset/` subdir. Contact-sheet renders live in `assets/characters/_contact_sheets/` (per the log; not listed in this lane).
- **Zero character GLBs on local workspace disk** (90 GLBs found workspace-wide, all arenas/rings/weapons/props).
- **Wired? PARTIAL.** Registries + GLBs are in the repo; which of the 99 stock dirs are textured / rigged / playable in-engine was not established in this lane — that is the open per-file check (queue #359–#367).

## 4. Audio

| Location | Verified state | Wired? |
|---|---|---|
| `assets/audio/2k26/` — **web-upgrade only** (`sha 2ce41ce0`) | **75 entries, 35,637,111 B** (74 `.ogg` + `clips-manifest.json`): `theme_2k26_01–20`, `vo_1–6`, `comm_1–28`, `chant_*`, `pop_*`, `hit_*`, `bed_*`, `bell_1` | **NO** — study/reference, per the map; engine has `BANNON_JUKEBOX` but no wiring of these clips |
| `assets/audio/2k26/` — **main** (`eb352e4`) | **DOES NOT EXIST** | — |
| `assets/audio/` — **main** | **44 audio files, 412.31 MB** (Bannon original music: `.wav` / `.m4a` / `.mp3` / `.ogg`, incl. `bannon_theme.m4a`, `mars_*` tracks) + `wwe2k26-audio-registry.json` (7,498 B) + `sfx/` subdir | Not wired as a jukebox track list (see below) |
| `assets/audio/sfx/kenney/` — main | Present (licence + `.ogg` SFX, e.g. `impactBell_heavy_000.ogg`); full inventory not counted in this lane | Not verified |
| `assets/audio/bannon/` (ship target for Bannon audio) | **DOES NOT EXIST on main** (not checked on web-upgrade) | — |
| `assets/audio/wwe2k26-audio-registry.json` — main | Exists. A **catalog of 2K26 audio references, not files**: `MusicList.jsfb` 64,392 B, `AudioMoveData.jsfb`, 10 commentary `LINES_*` banks, crowd `.pck`s, ring-announcer banks, `superstar_vo`, pyro/creation/Havok/ACM/Voltage jsfb paths, **89 `sound/*.pck` banks in bakedfile50** (`sound_bank_count: 89`), `bannon_hook: BANNON_JUKEBOX + BANNON_TRON` | Catalog only — the `.pck` audio itself (~24.9 GB expanded) is not in the repo; `MusicList.jsfb` still unextracted |

**Bottom line:** the "75 entries / 35.6 MB" figure is exact, but it lives on **web-upgrade, not main**. Nothing in `assets/audio/` is wired into a playable jukebox/entrance/commentary path yet; `BANNON_JUKEBOX` exists in the engine (per prior docs) with no track list. Voiceover: no `assets/story/audio/VOICES.json` (absent on main; story audio is a plan, not files).

## 5. Videos

| Item | Verified state | Wired? |
|---|---|---|
| 219 `.bk2` videos, 5.45 GB | **0 `.bk2` files on local disk** (workspace-wide search). Location per the hidden-assets inventory is the VM / 2K26 install, study only — never ship (Bink 2, no browser playback) | **NO** — study only |
| `assets/story/cutscenes/CUTSCENES.json` | **DOES NOT EXIST on main — and does not exist on web-upgrade either** (checked both) | Registry does not exist yet |
| `assets/story/` | **DOES NOT EXIST on main** | — |
| Generated MP4 cutscenes / voiceovers | None on disk, none in repo (checked locations above) | **NO** — plan only (Flow/Veo, Kokoro/TTSMaker, ElevenLabs-hero per the BK2 lane) |
| Story Mode video plan | `bannon-story-mode-cutscene-videos.md` + `bannon-bk2-videos-voiceovers-all-modes.md` (219 BK2s → generated MP4s + voiceovers, registry `CUTSCENES.json`) | Plan only |

## 6. Wired / not-wired summary

| Area | On disk / in repo | Wired into the game? |
|---|---|---|
| Branding pack (340) | 137 files workspace-only; 66 at target px; 3 brands complete | **NOT WIRED** — no repo landing, no registry wiring |
| 2K19 textured arenas (8 GLBs) | 781/866 meshes textured, 143 images embedded, texmap closed (102/102) | **NOT WIRED** — not rendered / not eye-checked, workspace only |
| Rings / Face Club / Shinobi (10 GLBs) | Textured, embedded images, 16 + 9 renders | **PARTLY** — textured + eye-checked (Shinobi); engine wiring not verified |
| Ring kit | Live per prior status (PR #351) | Stated live, **not re-verified** this lane |
| Characters — 936 charIds | Registry in repo; 99 stock dirs + 34 canon dirs in repo; 0 GLBs local | **PARTIAL** — data in repo; per-file texture/rig/playable state unverified |
| Audio — 75 2k26 clips | Web-upgrade only, 35,637,111 B | **NOT WIRED** |
| Audio — Bannon music (44 files, 412 MB) | Main, `assets/audio/` | **NOT WIRED** (no track list; `MusicList.jsfb` unextracted) |
| Audio registry | `wwe2k26-audio-registry.json` on main | Catalog only, not playable audio |
| Videos — 219 `.bk2` | VM only, 0 local | **NOT WIRED** (study only, must be replaced by MP4s) |
| Videos — `CUTSCENES.json` | Does not exist on main or web-upgrade | **NOT WIRED** — registry missing |

## 7. Exact paths (audit sources)

- Branding: `~/workspace/bannon-branding/` (+ `resized/`, `superseded-wrong-aspect/` per brand); index `~/workspace/bannon-branding/INDEX.md`; spec `~/workspace/bannon-branding-measurements.md`
- Arenas textured: `~/workspace/bannon-stages-textured/glb-arena-textured/` + `embed-report.json`; `~/workspace/bannon-stages-textured/glb-textured/`; renders `~/workspace/bannon-stages-textured/renders/`; texmap `~/workspace/bannon-stages-textured/texmap-full.json`; textures `~/workspace/bannon-stages-textured/textures-2k19/` (102) and `textures-2k26/` (56 + `_index.csv`)
- Shinobi/Face Club: `~/workspace/bannon-rings-6-8/glb/`, `viewer/glb/`, `renders/`
- Characters (repo): `assets/models/2k26/` (99 dirs), `assets/characters/` (34 dirs + `CHARACTER_IMPORT_LOG.md`), `assets/data/wwe2k26-charid-names.json`
- Audio (repo): main `assets/audio/` (+ `sfx/kenney/`, `wwe2k26-audio-registry.json`); web-upgrade `assets/audio/2k26/` (75 entries)
- Videos: no local path — VM/hidden-assets inventory; registry target `assets/story/cutscenes/CUTSCENES.json` (absent both branches)

## 8. Open next steps (in order)

1. **Branding:** next batch of 4 wordmarks (JPCW, LEGACY, LUCHA, MAPLE — §1.2), then remaining 4 wordmarks, then 16 apron-fronts, then 29 remaining 05–08 re-makes, then 203 new surfaces. Batches of 4, target px in every prompt, PIL-verify before counting.
2. **Arenas:** render the 8 textured 2K19 GLBs at 1280×720 and eye-check (zero renders exist); resolve the 46 unmapped meshes (29 in arstadium00011).
3. **Branding landing:** push the pack to the repo and wire `bannon_show_images.json` (incl. the 1024×128 → 1024×256 apron correction).
4. **Characters:** per-file texture/rig check of the 80 stock GLBs (queue #359–#367); verify the Cody/Punk/AJ/Flair 16-influence claim by opening the GLBs.
5. **Audio:** land `assets/audio/2k26/` on main or document why it stays web-upgrade-only; decode `MusicList.jsfb` → `BANNON_JUKEBOX` track list; create `assets/audio/bannon/`.
6. **Videos:** create `assets/story/cutscenes/CUTSCENES.json` + first generated MP4s (Book 1); the 219 `.bk2`s stay study-only.
