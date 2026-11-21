# Other Wrestling Games — Full Inventory

**Lane:** other-games (wrestling full-pull) · **Date:** 2026-11-19 ·
**Owner approval:** Mars approved the full-pull job; this lane inventories
and stages only — nothing pushed, nothing merged.
**Sources verified live via GitHub API** (tree API counts, contents API
sizes). No Mercy and WrestleMania XIX are sibling lanes' territory and are
NOT covered here except where a doc references them.

**Staging root:** `~/workspace/wrestling-full-pull/other-games/`
(683 staged files, 141.6 MB, manifest `STAGED-MANIFEST.json`, pull script
`stage_pull.py` — re-runnable, idempotent).
**Plus:** 13 index CSVs (everything NOT staged, with path + size + sha256
where available) and 5 notes files under `notes/`.

---

## 1. WWE 2K19 extracted — `western-heart/teardown/wwe2k19/` (mirrored in GRE)

**1,678 files, 719.0 MB.** Batch 1 landed 2026-11-01 (PRs #1480/#1481/#1483).
Source: Steam app 817130 / depot 817131 (owner license), 42 PACs, unpacked
with `tools/wwe/pac_unpack.py` — **that tool is MISSING from every mhvnsnt
repo** (code-search verified 2026-11-19: zero hits for `pac_unpack`,
`yuke_bpe`, `HSPC`). Until it is re-ported from WrestleMINUS or recovered,
no further 2K19 PAC can be unpacked and the motion `.bin` blocks cannot be
decoded. This is the single biggest tooling gap in this lane.

| Subdir | Files | Contents |
|---|---|---|
| `extracted/ch/ch10002/78A17BDD2410BB2D/` | 16 | Character 1: `0000.yobj` 19.1 MB (main model), `001A/001B.yobj` 56 KB each, `4E22.yobj` 1.4 MB, `0014.onet` (OneT), 11 `.bin` blocks. Wrestler identity unknown — names are hash IDs. |
| `extracted/ch/ch10102/E756DB10EFDAB71E/` | 16 | Character 2: `0000.yobj` 19.3 MB, `000A.bin` 19.1 MB, `000C.bin` 7.0 MB, `4E22.yobj` 1.4 MB, 12 `.bin` blocks. Identity unknown. |
| `extracted/edit/ch/` (48202, 50102, 50202, 50302, 50402) | 607 | CAW character parts: **597 DDS textures** + 5× `0000.cnpc` + 5× `F423F.cnct` (CAW part data pairs). ~120 files per part dir; DDS up to 1.4 MB each. |
| `extracted/edit/fullbody_type/` (28 dirs) | 28 | One large `.bin` per body type (e.g. `fullbody_type_00001` = 10.1 MB). Unidentified Yuke's sub-blocks — geometry/morph data, not yet decoded. |
| `extracted/edit/body/` (2) | 2 | `body_00000` = 22.8 MB single `.bin`; `body_10000` similar. Undecoded. |
| `extracted/edit/head/` (2) | 2 | `head_00000` = 6.7 MB single `.bin`. Undecoded. |
| `extracted/edit/hair/` (2) | 2 | `hair_00000` = 5.6 MB single `.bin`. Undecoded. |
| `extracted/ingame/motion/body/50_mpc/` (4 hash dirs) | 1,000 | Motion data: 1,000 `.bin` blocks (many 0-byte; non-empty 17–26 KB). YANM decode owed. |
| Root docs | 5 | `PULL.md`, `README.md`, `batch1.txt` (42 PACs), `FILES-SHA256.txt` (1,673 entries), `SOURCE-SHA256.txt`. |

**By extension:** 1,059 `.bin`, 597 `.dds`, 6 `.yobj`, 5 `.cnpc`, 5 `.cnct`,
1 `.onet`, 3 `.txt`, 2 `.md`.

**What it is:** real extracted 2K19 content — 2 full character models
(YOBJ, needs YOBJ→glTF converter — does not exist yet), 597 CAW textures
(DDS, standard format, convertible), 5 CAW part-data pairs (CNPC/CNCT),
1,000 motion blocks (needs YANM decode), 34 undecoded body/head/hair blobs.

**Staged:** `wwe2k19/` — all 5 docs, both `ch/` dirs in full (32 files),
all 10 CNPC/CNCT files, full `INDEX.csv` (1,673 rows: path, size, sha256).
**Not staged:** DDS textures + motion `.bin` + body/head/hair blobs —
indexed in `INDEX.csv`; they need the converter/decoder first.

## 2. WWE 2K docs — `western-heart/teardown/wwe-2k/` (6 files, docs only)

| Doc | Says |
|---|---|
| `CATALOG.md` | Archive.org catalog (verified live 2026-10-13): 2K14–2K23 full games, ~412 GB total; two ported animation packs (0.69 GB combined) rated highest value-per-MB. Nothing downloaded at catalog time. |
| `WWE2K-PULL-STATUS.md` | Owner authorization (verbatim): owns EVERY 2K game incl. 2K25/2K26. Availability 2026-10-23: 2K24–2K26 not on archives; 2K17–2K22 delisted from Steam; 2K14 partial (DLCs only). Work from 2K19 data now. |
| `WWE2K-SELECTIVE-EXTRACTION.md` | Owner directive: do NOT pull full 50–60 GB games — extract creation-suite files only (`pac/edit/`, CAW, face scan, tattoos, UI). Methods: file-list download, partial 7z extract, selective torrent, range requests. |
| `WWE2K-TERABOX-SPEC.md` | Browser-lane spec: Batch A (3 release assets → TeraBox `/WesternHeart/teardowns/wwe2k/`), Batch B (full games 2K15–2K23 via browser, NOT the VM). |
| `WWE2K14-DLC-CATALOG.md` | 12 PS3 DLC packs (Kevin Nash, Scott Hall, n.W.o, Ultimate Warrior, …) — all ~3.7 MB unlock stubs, NOT full character data; wrestlers shipped on-disc. Needs the full 2K14 game + PS3 toolchain. |
| `WWE2K15-23-ACQUISITION.md` | Priority order + exact Archive.org URLs: 2K19 CSF 51 GB first, 2K15 CSF 33 GB second, 2K23 84 GB third … 2K20 last (buggiest). Notes the moves/entrance packs are ALREADY secured (see §7). |

**Staged:** all 6 docs at `notes/wwe-2k/` (5) + `wwe2k19/` (PULL.md etc.).
**Available vs still to get:** available now = 2K19 batch 1 (above) + the
two animation packs on release (§7) + 2K14 DLC stubs. Still to get = every
full game (2K15–2K23, ~412 GB, TeraBox/browser lane) and 2K20/2K22 Steam
depot pulls (delisted, Oracle VM only).

## 3. Def Jam: Fight for NY — `western-heart/teardown/def-jam-fight-for-ny/` + `wrestling-game/teardown/def-jam-fight-for-ny/`

EA Chicago 2004, PS2 (SLUS_210.04) — **built on the AKI wrestling-engine
lineage** (`AKI_CFG.XML` ships on-disc; motion bank is literally
`WRES_ALL.VIV`). The proof that a full wrestling grappling system runs
inside a Tekken-style 3D fighter engine. Five fighting styles share ONE
grappling core.

### ISO status — NOT available (verified 2026-11-19)

- Full ISO (4,694,573,056 bytes) is **not on TeraBox**: the manifest lists
  `/western-heart/def-jam-fight-for-ny/` as **PLANNED**, never uploaded.
- The 2026-10-16 partial download (31.5%) is gone — `~/workspace/terabox-staging/def-jam`
  does not exist on this VM.
- No GitHub release holds it. The dedicated repo `mhvnsnt/def-jam-fight-for-ny`
  exists but holds only AGENTS.md + lane-logs (no game data).
- Full detail: `notes/def-jam-iso-status.md`.

### What exists without the ISO — surgical extraction (2026-10-13, ~450 MB via HTTP Range)

**western-heart side — 271 files, 30.2 MB:**

| Subdir | Contents |
|---|---|
| Root docs (5) | `TEARDOWN.md`, `ANIMATION-FINDINGS.md` (grappling-system analysis — the design doc that matters most for Bannon), `EAGL-FORMAT-SPEC.md` (41 KB), `EAGL-FORMAT-ANALYSIS.md`, `ISO-MANIFEST.md`. |
| `surgical/xml/` (10) | All data XMLs: FIGHTER.XML (142 fighters → 78 models, 5 styles), VENUE.XML (48 venues), COMBS.XML (combo chains as skill-ID sequences), ENTITY.XML, GAMEDATA/GCONFIG/AKI_CFG/CHARS/TAUNT.XML. |
| `surgical/motion/` (2) | MAIN_ALL.DAT (283 KB, WAZA move DB — **676 named moves in plaintext**), CAMERA.XML (143 KB). |
| `surgical/audio/` (2) | ANIMTAGS.DAT (475 KB, 1,919 animation tags — the tag-indirection layer), TV.TXT. |
| `surgical/chars/v2ip_extracted/` (234) | 78 fighter model sets: `.ssh` mesh (~200 KB) + `.o` rig (~5–170 KB) + `_F.o` face (~1.5 KB). SHPS mesh decode is OPEN RE work — no GLB conversion yet. |
| `tools/` (8) | bigf_extract.py, eabig_extract.py, iso_tree.py, assemble.py, resilient_fetch(.py/.sh), w5c_vertex_analysis.py, w5e_microcode_census.py. |
| `lane-logs/` (6) | curl resume logs (1.3 MB) + resume-defjam.sh — download archaeology, not game data. |
| `sample-renders/` (3) | V2CP point-cloud renders (2 OK, 1 STRIP_FAILED). |
| `rigging-reference/` (1) | def-jam-hand-arm.md. |

**wrestling-game side — 10,734 files, 475.6 MB** (the bulk home):

| Subdir | Files | Size | Contents |
|---|---|---|---|
| `models/caw-parts/` | 7,948 | 208.3 MB | Create-a-fighter parts (~1,900 entries × .ssh/.o variants). SHPS-blocked. |
| `models/venues/` | 858 | 48.3 MB | 48 venues' geometry. SHPS-blocked. |
| `models/fighters/` | 234 | 26.9 MB | Same 78 fighter sets as western-heart surgical. |
| `models/v2bg_cin/` | 27 | 51.7 MB | Cinematic venue data. |
| `models/v2ip_cin/` | 56 | 31.4 MB | Cinematic fighter data. |
| `models/shops/` | 52 | 23.2 MB | Shop data. |
| `models/props/` | 41 | 11.6 MB | Props. |
| `models/v2ta/` `v2wp/` `v2cm/` `v2ga/` `feposes/` `trophies/` `blingfx/` `decalfx/` | 736 | ~7.3 MB | Taunts, weapons, misc. |
| `motion/wres/` | 423 | 61.2 MB | 141 wresNNN triplets (`.mnl` header + `.ord` EAGL payload + `.orl` bone tracks). |
| `motion/blazin/` | 329 | 2.7 MB | Blazin'-finisher triplets (separate bank — finishers are authored apart from normals). |
| `motion/base00/` | 3 | 2.3 MB | Base skeleton + shared animations. |
| `motion/` root | 4 | 0.9 MB | MAIN_ALL.DAT, ANIMTAGS.DAT, CAMERA.XML, waza_names.txt (675 lines). |
| `data/` | 9 | 0.2 MB | Same 9 XMLs as western-heart surgical. |
| `tools/` | 7 | 0.02 MB | bigf_extract, extract_chunk, ia_fetch, iso_range_census, iso_tree, microcode_census, seize_window. |
| Root docs | 7 | — | TEARDOWN.md, COUNT-RECONCILIATION-2026-10-21.md, REMAINDER.json, W5B-*.md/json (W5B microcode hunt). |

**Staged:** `def-jam/` (501 files, 8.4 MB) — all docs + tools (both repos),
all XMLs, MAIN_ALL.DAT + ANIMTAGS.DAT + CAMERA.XML + waza_names.txt, all
306 `.orl` bone-track files + all 143 `.mnl` headers (+ base00's 3 files),
1 fighter sample trio (V2IP_001A), sample renders. Indexes:
`INDEX-models.csv` (9,952 rows), `INDEX-motion.csv` (759 rows).
**Not staged:** `.ord` payloads (306, ~60 MB — need EAGL decode), all SHPS
models/CAW/venues (need SHPS decode) — indexed, not copied.

## 4. Urban Reign — `western-heart/teardown/urban-reign/` (3,981 files, 1.49 GB)

Namco 2005, PS2 (SLUS-21209) — the Tekken team's street brawler with
wrestling moves, weapons, 4-player mayhem, double-team slams. The deepest
teardown in this lane: Phases 1–6 complete. ISO verified on GitHub Release
`urban-reign-iso-v1` (8×500 MB parts, 4.14 GB).

| Subdir | Files | Size | Contents |
|---|---|---|---|
| `textured-models/` | 79 | 31.2 MB | **72 textured GLBs** (`charNNN_textured.glb`, ~450 KB each, 733 embedded images) — the CANONICAL fighter model set (Phase 3–4, MANIFEST.json verified). + renders/. |
| `models/` | 361 | 36.1 MB | 72 char dirs: phase-1 untextured GLB + normals/pos/uv OBJs + vmanifest.json each + ROSTER.json. Provenance record for the textured set. |
| `motion/` | 6 | 3.7 MB | 3 general `.gyu` banks (normal 1.5 MB, 30frame 1.8 MB, weapon 0.6 MB) + gyu_debug + gyuindex(.bin + _ppk). **`.gyu` format CRACKED** (`tools/ur_gyu.py`). |
| `motion-names/` | 36 | 1.0 MB | Name bridge: 27 `name-bridge-charNNN-proven.json` (**484 own-bank named moves proven**, gate ≤0.10 mm), BANK-INVENTORY-PHASE6.json, DVD001-HEADER-CENSUS.json, PHASE5/6 summaries + rerun results. |
| `animations/motion-packs/` | 46 | 20.3 MB | 31 pmot PPKs (per-fighter native banks) + 10 tmot + main/main_in/mainx/select/weapon PPKs. |
| `ppks/chars/` + `ppks/stages/` | 79 | 73.9 MB | 72 char PPKs (~600 KB each) + 7 stage PPKs (3.5–7.0 MB each). |
| `stages/` | 22 | 1.3 MB | **Decoded stage JSONs** for all 7 stages (stageNNN.json + .mesh.json + .vmd.json). Stage geometry decode landed after the old TEARDOWN.md was written. |
| `missions/` | 766 | 795.1 MB | 100 mission PPKs (783 MB) + census/ (404 JSONs: fighters/mesh/posset/ppk per mission) + definitions/ (256 `.bin`) + layout JSONs. |
| `sound/` | 1,133 | 472.2 MB | ADX audio (998 `.adx` + banks). |
| `audio/` | 1,034 | 12.4 MB | `.p3d`/`.pbd` sound-bank pairs (~517 pairs). |
| `textures/` | 341 | 5.1 MB | 72 char texture dirs + char001 tail-census files. |
| `cutscenes/` | 35 | 11.7 MB | 35 demo_data PPKs. |
| `tools/` | 36 | ~0.2 MB | Full toolchain: ur_gyu.py, ur_decode.py (51 KB), ur_bank_convert.py, ur_name_bridge.py, ur_embed.py, ur_batch_embed.py, ur_build_textured.py, stage decoders, vgs decoders, mission census, etc. |
| `ui/` | 5 | — | README + character-select/menus/screens/title-screens dirs. |
| `vgs/` | 88 | ~10 MB | 48 raw VGS + 38 decoded PNGs (menus, stages, title screens) + inventory CSV. |
| `iso/` | 2 | 22.7 MB | slus_text.asm (23.8 MB disassembly) + disassemble_slus.py. |
| `afs-map/` | 2 | 0.3 MB | dvd000_afs_map.json (all 2,431 DVD000 entries with offsets). |
| `docs/` + `redux/` + `rigging-reference/` | 18 | 0.2 MB | URBAN-REIGN-TEARDOWN.md, redux reports + extraction tools, rigging note. |
| Root docs (17) | 17 | 0.1 MB | WIRING-INVENTORY.md, PHASE3/4/5/6-STATE.md, BANK-COMPLETION.md, PPK-FORMAT.md, PPK-GEOMETRY.md, TEARDOWN.md, TEARDOWN-ISO-20261013.md, UI-SYSTEM.md, CANON-CONVERSION.md, VGS-FORMAT.md, dvd000/dvd001-contents.txt, iso-file-listing.txt. |

**Game-side wired assets (western-heart `game/`, already converted):**

| Path | Contents |
|---|---|
| `game/assets/anim/ur-general-normal/` | clips.json + rows.pack.json (6.7 MB) + skeleton.json — **342 clips**, wh-anim/1, 21 bones, 60 fps. |
| `game/assets/anim/ur-general-30frame/` | Same shape — **373 clips** (11.4 MB rows.pack). |
| `game/assets/anim/ur-general-weapon/` | Same shape — **114 clips** (2.3 MB rows.pack). |
| `game/assets/models/street-reign/` | 72 GLBs (59.6 MB); 31 with embedded native animation clips (`ur_m*` + Idle). Untextured phase-1 copies — textured swap is a named follow-up, NOT done. |
| `game/assets/movesets/ur-charNNN.json` | 31 movesets with `motdatName` annotations (484 total). |
| `teardown/brutal-fist/ur-banks.json` | 31 fighters, 1,151 clips, 484 named — the UR bank index built for Bannon/Brutal-Fist. + bannonRoster.ts + donor-map.json. |

**Totals that matter:** 285 motion banks / 3,357 motions searchable (Phase 6
census — definitive for shipped data); 829 general-pool motions decoded;
31/72 fighters natively animated (41 proxy fighters are PCSX2-capture-gated);
5 P1 records have no identity in any shipped bank (definitive negative).

**Staged:** `urban-reign/` (112 files, 27 MB) — all 3 packed anim banks
(9 files), all 6 motion banks, all 36 motion-names files, all 22 stage
JSONs, 11 tools, 17 docs, MANIFEST.json + ROSTER.json, brutal-fist trio.
Indexes: textured-models, motion-packs, ppks, models, street-reign GLBs,
missions PPKs.
**Not staged:** the 72 textured GLBs (WH fighters, owner-pending identities
— Bannon wants the ANIMATIONS, not UR's roster), mission PPKs (783 MB),
audio (484 MB), char/stage PPKs (73.9 MB) — all indexed.

## 5. README-only dirs — confirmed nothing extracted in western-heart

| Dir | README | Game | Note |
|---|---|---|---|
| `teardown/wrestling-empire/` | 998 B | Wrestling Empire (Steam 1620340) | NOTHING here — but GRE has the full depot decompile (§8). |
| `teardown/firepro/` | 1,922 B | Fire Pro Wrestling World (Steam 564230) | NOTHING here — but GRE has the full decompile + data (§8). |
| `teardown/gang-beasts/` | 1,328 B | Gang Beasts (Steam 285900) | NOTHING here — but GRE has the IL2CPP dump (§8). |
| `teardown/wwe2k20/` | 1,022 B | WWE 2K20 (Steam 1015500, delisted) | NOTHING anywhere. Steam/Oracle VM target. |
| `teardown/wwe2k22/` | 1,824 B | WWE 2K22 (Steam 1255630, delisted) | NOTHING anywhere. Steam/Oracle VM target. |

Detail: `notes/steam-blocked.md`.

## 6. models/wrestler-hunt — `teardown/models/wrestler-hunt/HUNT-RESULTS.md` only

One 6.3 KB report (2026-10-13), no models. Web hunt across SFMLab/Open3DLab,
rigmodels.com, DeviantArt: confirmed EXISTING (login-gated, nothing
downloaded): Zangief (5 variants), R. Mika, Bass Armstrong (4 variants,
T-pose, FBX/OBJ), Tina Armstrong (2 attires), Mila, Ayane, Nyotengu,
Marie Rose, Naotora Ii. NOT found: Hugo, El Fuerte, Tizoc, Raiden/Big Bear,
Craig Marduk, all 10 VF targets (VF5FS game pull is the recommended path).
**Browser-task queue, not a pull** — needs Open3DLab signup / rigmodels /
DeviantArt logins. Other `models/` dirs (king-variants, pharaohillusion,
soulcalibur-hunt, tekken7) are not wrestling — not inventoried.

## 7. wrestling-game repo extras — the FBX wrestling moves

`mhvnsnt/wrestling-game/moves/wrestling/` — **6 finished wrestling-move
animations, FBX + JSON each** (42.5 MB FBX + 0.9 MB JSON):

| Move | FBX | JSON clip | dur | frames |
|---|---|---|---|---|
| BrainBuster | 7.25 MB | wrestling_brainbuster.json | 7.47 s | 179 |
| Chokeslam | 7.95 MB | wrestling_chokeslam.json | 5.67 s | 135 |
| DDT | 8.31 MB | wrestling_ddt.json | 5.73 s | 137 |
| GermanSuplex | 6.59 MB | wrestling_german.json | 7.83 s | 188 |
| Suplex | 6.51 MB | wrestling-suplex.json | 6.00 s | 144 |
| Tombstone | 6.87 MB | wrestling_tombstone.json | 8.00 s | 192 |

JSON format: `{"clips": {"wrestling_suplex": {"dur", "times": [...],
"atk": {bone: [quats...]}, "vic": {bone: [quats...]}}}}` — **two-performer**
(attacker + victim), quaternion tracks, Mixamo-style bone names (hips,
spine, chest, head, upperArmL…). Bannon's existing 973 clips are
single-performer Euler keys (`J_Hips`, `J_Spine1`…) — conversion + the
atk/vic question are wiring-lane work (see WIRING-SPEC.md). Provenance of
the FBXs is not stated in-repo; the matching release is
`wrestling-moves-local-20261023.tar.gz` (26.2 MB, 2026-10-24).
**Staged in full:** `wrestling-moves-fbx/` (13 files incl.
WRESTLING-ANIMATION-PIPELINE.md).

## 8. game-reverse-engineering (GRE) — canonical working-copy home

`mhvnsnt/game-reverse-engineering/teardown/` (19 entries). The three
README-only games' real data lives here. Detail + file indexes:
`notes/gre-decompiles.md`.

| GRE dir | Contents |
|---|---|
| `teardown/firepro/` | **4,681 files, 47.5 MB.** 1,792 decompiled C# (ilspycmd 8.2, DepotDownloader pull 2026-10-23): CPU AI (PlayerController_AI, AIParam, AIPriorityAct, Cpu_Fight), match logic (MatchMain, Referee, Ring), edit mode (PartsList, StatusList, WazaCraft move craft). + 2,886 data files (MonoBehaviour, TextAsset, 51 CSVs). Index CSVs staged. |
| `teardown/wrestling-empire/` | **93 files, 9.4 MB.** 88 decompiled C# (mostly obfuscated; readable: World, Character, Scene_Match_Setup, Scene_Editor, Progress) + official Manual.pdf + 2 Modding Guides (BepInEx). Index CSV staged. |
| `teardown/gang-beasts/` | **1,439 files + dumps.** dump.cs (27 MB), il2cpp.h (43 MB), script.json (81 MB Ghidra symbols), stringliteral.json, 1,430 decompiled-signature .cs (signatures/offsets only, NO bodies — IL2CPP). Asset-bundle export NOT done. Index CSV staged. |
| `teardown/wwe2k19/` | Mirror of western-heart batch 1 (same FILES-SHA256). Do not pull twice. |
| `teardown/def-jam-fight-for-ny/` | INVENTORY.md + SYSTEMS.md + data/ pointers only. Staged under `notes/gre-def-jam/`. |
| `teardown/urban-reign-prototype/` | INVENTORY.md + SYSTEMS.md + DVD listings + prototype-7z-listing.txt. Staged under `notes/gre-urban-reign-prototype/`. |
| Others (not wrestling) | castle-crashers, double-dragon-gaiden, dragon-ball-gt-transformation, dragons-crown, marvel-cosmic-invasion, nioh, pakchunk0, tekken7-steam, tkdata, tmnt-shredders-revenge, yakuza-0, yakuza-kiwami — not inventoried. |

## 9. Other repos — summary (detail: `notes/other-repos.md`)

182 repos visible. Wrestling/fighting matches: `wrestling-game` (private,
383 MB — the wrestling teardown home), `wwe-wrestler-models` (XIX/No Mercy
— sibling lanes), `ragdoll-wrestler` (public, playable ragdoll app +
partposer/tripo-pull tools — physics reference), `def-jam-fight-for-ny`
(public, nearly empty), `wrestlemania-xix-mod` (XIX lane), `Wrestli6game-3`
(stub scaffold), `URBAN-MAYHEM-` (Unreal+Godot brawler project),
`Brutal-Fist` + 13 variant forks, `Infinity-Fighter` (stub),
`Tekken3Recompiled-private`, `teardown-tekken7`, `teardown-yakuza`.

## 10. Non-wrestling fighting-game teardowns — one line each

`western-heart/teardown/` — inventory only, NOT pulled into Bannon. None is
directly wrestling-relevant except where noted.

| Dir | One line |
|---|---|
| `tekken3/` | Docs + assets + wired: animations/, models/, movesets/, model-inventory (8.3 MB JSON), 3.4 MB WIRING-INVENTORY.md. Wired into WH; T3 is last-resort fallback per owner law. |
| `tekken5/` | Docs + Devil Within data: DW decode log, story script, ROMD format, audio JSONs. Partially wired (Devil Within). |
| `tekken6/` | Docs + RE state: T6-IDX solved, keyhunt report, voice-bank inventory, round 13–15 state. Docs-heavy, mid-RE. |
| `tekken7/` | Docs + per-character assets: arenas/, king/, asuka-kazama/, eddy-gordo/, josie-rizal/, julia-chang/, extraction-manifest (472 KB), facepaint refs. Wired into WH (primary source). |
| `tekken7-steam/` | Asset dirs only: pakchunk0/, tkdata/ (Steam extraction staging). |
| `tekken7-steam-ui/` | Docs only: T7-UI-LAYOUT.md (1.8 KB). |
| `tekken8/` | Asset dirs only: models/, ui/. |
| `tekken-tag-tournament-2/` | Docs + RE: container analysis, DATA000–028 decode, MVLT glyph map, roster/stages. Docs-heavy. |
| `soulcalibur-2/` | Docs + phase states: census/phase 13–15, AV manifest, stage layouts. Docs-heavy. |
| `soulcalibur-6/` | Docs only: TEARDOWN.md + HOLDINGS-INDEX + docs/. |
| `dead-or-alive-4/` | Docs + RE: ISO manifest, encryption analysis, GLB repair, phase 3–4 assembly findings. Docs-heavy, mid-RE. |
| `dead-or-alive-6/` | Docs only: DOA6-MECHANICS.md + TEARDOWN.md. |
| `street-fighter-5/` | Docs + models/: CAST-STATUS.md, SFV-PULL-PLAN.md. Pull planned, not landed (SFV 26.7 GB also PLANNED on TeraBox). |
| `street-fighter-3d-games/` | Docs + extracted/: CATALOG.md, SF-TEARDOWN-STATUS.md, extracted/, tools/, work/. |
| `street-fighter-ex-plus-alpha/` | push.py + nested dir. Minimal. |
| `street-fighter-ex2-plus/` | Docs only: TEARDOWN.md + iso-file-listing.txt. |
| `street-fighter-ex3/` | Docs only: TEARDOWN.md (2.6 KB). |
| `vf5/` | Docs only: ACQUISITION-PLAN.md (4.9 KB). |
| `virtua-fighter-5/` | Docs + assets: TEARDOWN.md, VF5-STATUS.md (23 KB), models/, stages/, rigging-reference/, tools/. |
| `nioh/` | Docs only: README.md (1.6 KB). |
| `yakuza-kiwami/` | Docs only: README.md (1 KB). |
| `eastern-mind/` | Docs + stages: CANON-CONVERSION.md, 2.3 MB WIRING-INVENTORY.md, 6 stage dirs, palettes, soundtrack. Wired into WH. |
| `brutal-fist/` | **Wrestling-adjacent — STAGED.** bannonRoster.ts (51 KB), donor-map.json (100 KB), ur-banks.json (123 KB, 31 fighters / 1,151 clips / 484 named). The UR→Bannon bridge index. At `urban-reign/brutal-fist/`. |
| `community/` | HANDOFF.md + tekken7/ + tekken8/ community dirs. |

**Wrestling-relevant exception:** only `brutal-fist/ur-banks.json` (staged)
— it is the Urban Reign move index built for Bannon. Everything else above
stays out of Bannon.

## 11. What was staged (summary)

| Staged dir | Files | Size | What |
|---|---|---|---|
| `wwe2k19/` | 48 | 67 MB | Docs + both ch/ character dirs (full) + 10 CNPC/CNCT + INDEX.csv (1,673 rows). |
| `def-jam/` | 501 | 8.4 MB | All docs/tools/XMLs/DATs + 306 .orl + 143 .mnl + base00 + 1 fighter sample + INDEX-models/motion CSVs. |
| `urban-reign/` | 112 | 27 MB | 3 packed anim banks (829 clips) + 6 .gyu banks + 36 motion-names + 22 stage JSONs + 11 tools + 17 docs + brutal-fist trio + 6 INDEX CSVs. |
| `wrestling-moves-fbx/` | 13 | 43 MB | 6 FBX moves + 6 JSON clips + pipeline doc. |
| `notes/` | 27 | 0.3 MB | 5 written notes + GRE PULL.md/INVENTORY/SYSTEMS docs + wwe-2k docs + 4 GRE INDEX CSVs. |
| `stage_pull.py` + `STAGED-MANIFEST.json` | 2 | — | Reproducible pull + sha256 manifest (683 files, 141.6 MB). |
| **Total** | **703** | **~145 MB** | |

## 12. Indexed-only (deliberately NOT staged) and why

| Payload | Size | Why indexed, not staged |
|---|---|---|
| 2K19 DDS textures (597) | ~300 MB (est.) | Need YOBJ→glTF converter + texture mapping first; no converter exists. |
| 2K19 motion `.bin` (1,000) + body/head/hair blobs (34) | ~350 MB (est.) | Need YANM decode + PAC toolchain (missing). |
| 2K19 animation packs (release tarballs) | 285 MB | Raw PACs; same missing toolchain. See `notes/2k19-animation-packs.md`. |
| Def Jam `.ord` payloads (306) | ~60 MB | Need EAGL object decode (open RE). |
| Def Jam models/CAW/venues (9,952 files) | 408 MB | Need SHPS mesh decode (open RE). |
| Urban Reign textured GLBs (72) | 31 MB | WH fighters with owner-pending identities — Bannon wants UR's ANIMATIONS, not its roster. Mars's call if wanted. |
| Urban Reign mission PPKs (100) | 783 MB | Mission containers, not decoded; not moves. |
| Urban Reign audio/sound (2,167 files) | ~485 MB | Audio, out of scope for the moves pull. |
| Urban Reign char/stage PPKs (79) | 74 MB | Raw containers; decoded equivalents staged (GLBs indexed, stage JSONs staged). |
| Fire Pro / Wrestling Empire / Gang Beasts decompiles | ~200 MB | Code to STUDY (technique), not assets to copy. Indexes staged; pull from GRE on demand. |

## 13. Blocked / needs (for the parent)

1. **2K19 PAC toolchain missing** — `pac_unpack.py` + YOBJ→glTF + YANM
   decode exist nowhere in mhvnsnt repos. Blocks: all 2K19 motion data,
   all 2K19 models, both animation packs. Needs a re-port lane
   (WrestleMINUS HSPC/SHDC/ZLIB/OODL/BPE logic per PULL.md) or recovery
   from the original author's machine.
2. **Def Jam ISO unavailable** — TeraBox PLANNED-only, partial download
   gone. Re-pull from Archive.org on a machine with disk (Oracle VM), or
   continue surgical range extraction. SHPS + EAGL decode are open RE jobs.
3. **Steam/Oracle VM** — 2K20, 2K22 depot pulls; Gang Beasts asset export;
   Ghidra decompile of Gang Beasts bodies. Steam protocol is blocked on
   this VM.
4. **Urban Reign 41 proxy fighters** — no pmot bank, PCSX2-capture-gated
   (Phase-4 closed search). Only 31/72 fighters have native animation.
5. **Wrestler-hunt models** — login-gated (Open3DLab/rigmodels/DeviantArt);
   browser-task queue, not a pull.
6. **Mars's calls** — see WIRING-SPEC.md §5 (UR GLBs as bodies? entrance
   system? two-performer clip format? Fire Pro AI depth?).
