# Bannon — List 3: .cak extraction, all packs, Colosseum first — DONE (with 2 hard blocks)

Date: 2026-11-22 (Sun, ~17:19–22:30 EST run)
Task: extract all .cak packs (Colosseum first), catalogue contents, convert .mcd → GLB where present, wire top assets in.
Owner go-ahead quoted in the task (2026-11-22, plain words: process .cak / mod-zip packs; restore Oracle VM, free or use some of the $300 credit if needed) was taken as the confirmation to proceed — this lane did NOT stop on the prior execution-risk hold. No .exe/.asi/.dlp from any pack was run. No raw .cak was committed anywhere; nothing was pushed to any repo in this lane.

## 0. Headline result

- **Outer archives: all extracted.** The 8 arena packs were already extracted in a prior lane (`~/workspace/bannon-mods/extracted/` + `~/workspace/bannon-cak-extracted/`, registry at `bannon-cak-extracted/registry.json`); verified present again this run. The Eras RAR's 25 small files were extracted this run.
- **.cak payloads: NOT extractable on this Linux VM — hard block, not a skip.** All 8 .caks are fully opaque (see §1): FDIR v9.9, Oodle-compressed + filename-dependent key. The only tool that opens them is Aurora CAK Foundry v1.7.5 (Windows-only, needs Oodle from the owner's own 2K26 install). Wine is absent here, the Oracle VM is down/unreachable, and the GitHub release links 404 through the text fetcher (see §4). Exact VM steps are in §5 — a Windows environment with Aurora + the owner's 2K26 install is the remaining path.
- **.mcd → GLB: 17/17 converted, 9 textured.** All 13 named weapon meshes + 4 character ports (Elias, Big Cass, Enzo Amore, Finn Bálor 2019) are GLBs now, JSON-verified (see §3). Total 868,874 tris.
- **Eras: confirmed corrupt — re-fetch needed.** `unrar t`: 25 small files OK, `ERAS.cak` fails with checksum error + unexpected end of archive.
- **OG Elimination Chamber: confirmed dead — re-download needed.** The file is a Google 404 HTML page. Probable source found: Prince's Patreon post "OG SOLID ELIMINATION CHAMBER".

## 1. .cak packs — per-pack status (Colosseum first)

Outer zips already extracted; `.cak` sizes below are the stored members, verified on disk this run.

| # | Pack / .cak | Archive | .cak size (B) | Header | Contents known without opening .cak | Status |
|---|---|---|---|---|---|---|
| 1 | **The Colosseum — `fbx_Colosseum_Flat.cak`** | `the-colosseum-xeno.zip` 262,617,017 B (true ZIP) | 277,716,278 | `FDIR` + `09 09 00 81`, then high-entropy | README (sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting; install = drop .cak in `WWE 2K26\mods`, import .arenaprofile in TRIBUTE, BakeMe) + 2 identical .arenaprofiles (`THE COLOSSEUM_`, `…_USEIFNORMALONEISBROKEN`, 598 B, SMALL VENUE, announcer ALICIA TAYLOR, arena id 35325–35330) | **BLOCKED — payload not extractable here** (FDIR/Oodle, §4) |
| 2 | Rev Free Pack — `Rev_Free_Pack_2026.cak` | `arenas-free-pack-1-rev.zip` 533,574,431 B (true ZIP) | 532,799,912 | **`RVFREE01`** (different magic), v1, hdr 96, chunk 1 MiB, 509 (?) entries, then high-entropy | 7 .arenaprofiles: ELIMINATION CHAMBER 2026 (183), RAW 2026 MSG (188), RAW_2026_NEW_GRAPHICS (186), RAW_2026_withSign (181), SMACKDOWN 2026 MSG (189), SMACKDOWN_2026_NEW GRAPHICS (187), Smackdown_2026_withSign (182); `Rev_0501_Amblance.propmaps`; `revap_plug_free.asi` + `.dlp` (NOT run); 2 tutorial PDFs | **BLOCKED — payload not extractable here** |
| 3 | Hell in a Cell 2009 — `RedWolf_5_HIAC09.cak` | `hell-in-a-cell-2009.zip` 74,731,344 B (true ZIP) | 75,634,723 | `FDIR` | .arenaprofile 905, DEFAULT, announcer MIKE ROME, ATTITUDE ERA SCRATCH LOGO, PPV | **BLOCKED** |
| 4 | TLC 2009 — `TLC2009_SEs.cak` | `tlc-2009-ses.zip` 126,555,759 B (**RAR v5** despite `.zip` name) | 148,970,023 | `FDIR` | .arenaprofile 888 + `TLC2009.propsprofile` 2,726 B | **BLOCKED** |
| 5 | WrestleMania 42 — `WRESTLEMANIA_42_MF.cak` | `wrestlemania-42-heisenfick.zip` 214,167,658 B (**RAR v5**) | 239,209,480 | `FDIR` | 4 .arenaprofiles 990–993 (SATURDAY AFTERNOON/NIGHT, SUNDAY AFTERNOON/NIGHT, GM METLIFE); readme: "YOU WILL NEED TO CREATE NEW SDB HASHES WHEN INSTALLING!!!!" | **BLOCKED** |
| 6 | WrestleMania 20 — `BITW_WM20.cak` | `wrestlemania-20.zip` 89,482,457 B (**RAR v5**) | 94,008,179 | `FDIR` | .arenaprofile 4 + `Old_WWElogo_Cover.propmaps`; readme: install prop, put .cak in mods, install profile | **BLOCKED** |
| 7 | WrestleMania 30 — `RedWolf_1_WrestleMania30.cak` | `wrestlemania-30.zip` 23,156,666 B (true ZIP, 1 file) | 23,220,852 | `FDIR` | No .arenaprofile in pack | **BLOCKED** |
| 8 | Light Tube Deathmatch — `LIGHTTUBE.cak` | `light-tube-deathmatch-propset.zip` 5,325 B (true ZIP) | 1,275 | `FDIR` | BakeMe `PropsPositions.jsfb` + `PropsSet_ExtremeRules.jsfb`; HOW TO INSTALL (WildJumbo2K Patreon). Only readable string in ANY .cak this run: `Created Using ArenaFX addon` | **Trivial/stub — 1,275 B, no arena geometry to extract** |
| 9 | **Eras 2K26 V4 — `ERAS.cak`** | `eras-2k26-b4g.zip` 533,102,592 B (**RAR v5**) | 1,971,545,607 stored / 1,588,441,548 compressed | — (member unreadable) | 25 .arenaprofiles (BOSTON GARDEN 88, COLLISION IN KOREA 95, NWA ON TBS, RAW 93, WCW BASH AT THE BEACH 95, HALLOWEEN HAVOC 98/99, WCW MGM, WCW SATURDAY NIGHT 94/95, WCW STARRCADE 93, WCW WORLD WAR 3, WRESTLEMANIA 1–12) + `ERAS '26 V4_20260705.sharesdb` — **all 26 extracted OK this run** to `bannon-mods/extracted/eras-2k26-b4g/` | **CORRUPT — `unrar t`: ERAS.cak checksum error + "Unexpected end of archive", total errors 3. RAR header claims 1,588,452,261 B physical vs 533,102,592 B on disk: truncated / incomplete download. Re-fetch required (§5).** |
| 10 | OG Elimination Chamber (fixed) | `og-elimination-chamber-fixed.zip` 1,652 B | — | — | **Not a zip: Google "Error 404 (Not Found)" HTML page**, 1,648-char single line. Dead download. | **FAILED — re-download from another source (§5).** |

### Why the .cak payloads cannot be opened here (evidence, not assumption)

- Full-file string scan of all 8 .caks (regex for `.yobj` / `.dds` / `.mcd` / `.jsfb` / `.arenaprofile` / `.propmaps` / `Pac/` / `Environment/` + filename patterns): **zero hits in every file**. Printable runs ≥6 chars are random-looking compressed/encrypted bytes throughout (e.g. Colosseum 524,201 runs, all gibberish). There is no plaintext file table to carve.
- Headers: 7 of 8 start `FDIR 09 09 00 81` (FDIR v9.9 per Aurora docs); Rev starts `RVFREE01` v1 with a 96-byte header (u32: 1, 96, 532,791,672, 0, 1,048,576, 509, then hash-like words) and an equally opaque payload.
- Aurora CAK Foundry v1.7.5 (per its Patreon posts) is the tool that derives "the correct filename-dependent FDIR v9.9 key" and decompresses "stored and Oodle-compressed" payloads; "the user's own WWE 2K26 installation supplies Oodle; no WWE files or Oodle DLL are included." No Oodle DLL and no 2K26 install exist in this workspace, and no Linux port of the format is known (web search: only Aurora/CakeTools/CakeView, all Windows).
- `7z` cannot help: it does not recognise `.cak` at all; RAR5 handling is fine (`unrar` present, used for Eras + the RAR5 zips).

## 2. Other packs in `~/workspace/bannon-mods/` (inventoried this run)

No .cak in any of these; .mcd contents were the payload (converted in §3).

| Pack | Contents (listing only unless noted) |
|---|---|
| `EliasPorts.zip` 174,441,842 B | Elias Attire.mcd + baseModel.mcd + textures (31 .dds/.mtls) → converted (§3) |
| `EnzoAndCassPorts.zip` 1,087,078,576 B | Big Cass + Enzo Amore Attire/baseModel .mcds, 7962 microphone .mcd, 74 textures → converted (§3) |
| `FinnBalorEntrancePort.zip` 86,993,417 B | Finn Bálor 2019 Attire/baseModel .mcds, 31 textures → converted (§3) |
| `golden-modders-move-weapon-pack.zip` 132,247,001 B | 0005 table (lego variants), 0046 cone, 6333 guitar, 9299 casket, 4412 door + 73 textures → converted (§3) |
| `icepick-rulz-weapons-pack.zip` 14,160,934 B | 4112 kendo stick ×2 colour variants, 4124 icepick, 4128 crowbar + 17 textures → converted (§3) |
| `jumbo-deathmatch-starter-pack-vol1.zip` 17,591,751 B | 0005 table, 4412 door, 4328 chair ×3 colours, 6333 guitar + 32 textures → converted (§3) |
| `running-with-scissors-weapons-pack.zip` 7,576,807 B | 4125 clown shoe, 4412 door + 8 textures → converted (§3) |
| `halloween-pumpkin-weapon-prop.zip` 2,625,646 B | 4412 door (pumpkin variant) + 3 textures |
| `irl-bakeme-folder.zip` 2,660,682 B | BakeMe 9426 thumbtack + 9431 thumbtacks pouch .mcds + 6 textures → converted (§3) |
| `dexter-move-pack.zip` 1,757,256 B | 163 files: `.move` + `.clip` files (Dex, Chaotic Dragon Suplex…) — moves, not arenas; not converted (no move→GLB path in this task) |
| `too-cool-victory.zip` 3,482,332 B | 8 files: Too Cool victory entrance/victory animation (`.adefs`, `.clips`, `.jsfb`) — not converted |
| `altbelts-2k26.zip` 43,584,603 B | `AltBelts.exe` + README — Windows tool; listed only, NOT run |
| `audiencelab-2k26.zip` 41,583,003 B | `AudienceLab.exe` + `texconv.exe` + README — Windows tools; listed only, NOT run |
| `boothlab-2k26.zip` 14,438,999 B | `BoothLab.exe` + README + manual — Windows tool; listed only, NOT run |
| `def-jam-vendetta-recomp-main.zip` 51,267,037 B | Def Jam Vendetta recomp source tree (also under `bannon-sdks/defjam-hctp/`) — unrelated to .cak work |

## 3. .mcd → GLB conversion — 17/17 DONE

Converter: `tools/mcd2glb/mcd.py` (SHA f2a932fd) + `mcd2glb.py` (SHA 76818dc) fetched from repo `mhvnsnt/Bannon` @ `eb352e4` via the GitHub connector, saved to `~/workspace/bannon-list3-work/mcd2glb/`. Texturer: same dir's `texture_glbs.py` + `dds_load.py` (Pillow DXT path + FFmpeg BC7 fallback; both present here). All 13 named weapon meshes from the prior report were found and converted — the "zero .mcd files" finding from the prior lane is superseded: the files were inside the weapon/character zips, not loose in the workspace.

### Weapons (13/13)

| GLB | Source .mcd | Meshes | Tris | Plain GLB | Textured GLB | Texture result |
|---|---|---|---|---|---|---|
| `0005_table.glb` | Jumbo vol.1 light-tube table | 3 (M_Table_01/02/03) | 177,330 | 8,916 K | 8,915 K | **GREY — 3 unresolved** (`table_01/02/03`; textures `ctape/fdesign/mdtubes_color.dds` exist but mesh names don't match texture stems) |
| `0046_safety_cone.glb` | Golden Modders barbed-wire trampoline | 1 | 142,433 | 6,713 K | 6,713 K | **GREY — 1 unresolved** (`_0046`) |
| `4112_kendo_stick.glb` | Icepick Rulz bamboo sword v1 | 3 | 3,728 | 257 K | 256 K | **GREY — 3 unresolved** (`kendo_stick/_b/_d`) |
| `4124_clown_horn_icepick.glb` | Icepick Rulz icepick | 1 | 1,312 | 49 K | 92 K | **TEXTURED** (1 image, 1 textured mat) |
| `4125_clown_shoe.glb` | Running With Scissors clown shoe | 1 | 4,126 | 195 K | 693 K | **TEXTURED** (`shoe_color.dds`) |
| `4128_juggling_pin_crowbar.glb` | Icepick Rulz crowbar | 1 | 272 | 16 K | 123 K | **TEXTURED** via 1:1 elimination (`Pin_color.dds`) |
| `4328_royal_rumble_chair_black.glb` | Jumbo vol.1 chair, black | 3 | 13,922 | 709 K | 736 K | **PARTIAL** — 1 textured, 2 grey (`chair_b`, `chair_o`); blue/brown variants exist unconverted |
| `4412_large_door.glb` | Golden Modders board w/ tubes+ wires | 3 | 146,073 | 6,693 K | 6,693 K | **GREY — 3 unresolved** (same mesh names as 0005; textures exist) |
| `6333_elias_guitar.glb` | Golden Modders light-tube crutch | 3 | 70,703 | 3,147 K | 3,147 K | **GREY — 3 unresolved** |
| `9299_casket.glb` | Golden Modders barbed-wire casket | 11 | 1,030 | 85 K | 85 K | **GREY — 11 unresolved** (`bone01_col*`, `root_col*`, `casket_b`) |
| `9426_thumbtack.glb` | BakeMe thumbtack | 1 | 109 | 9 K | 187 K | **TEXTURED** via 1:1 elimination (`tac_color.dds`) |
| `9431_thumbtacks_pouch.glb` | BakeMe thumbtacks pouch | 2 | 596 | 41 K | 41 K | **GREY — 2 unresolved** (`bag_01/02`; `bag_color.dds` exists) |
| `7962_microphone.glb` | Enzo & Cass mic prop | 1 | 412 | 25 K | 144 K | **TEXTURED** via 1:1 elimination (`Microphone_color.dds`) |

### Characters (4/4, baseModel + attire combined, rigged)

| GLB | Tris | Meshes / joints | Plain | Textured | Texture result |
|---|---|---|---|---|---|
| `elias.glb` | 72,333 | 19 / 330 nodes | 3,619 K | 6,572 K | **TEXTURED** — 12 images, 13/19 mats textured, 6 flat (hair/teeth/etc.), 0 grey |
| `big_cass.glb` | 90,344 | 14 / 190 nodes | 3,946 K | 8,113 K | **TEXTURED** — 11 images, 11/14 mats textured, 3 flat, 0 grey |
| `enzo_amore.glb` | 72,224 | 20 / 483 nodes | 3,496 K | 6,813 K | **TEXTURED** — 16 images, 17/20 mats textured, 3 flat, 0 grey |
| `finn_balor_2019.glb` | 71,927 | 17 / 195 nodes | 3,467 K | 4,881 K | **TEXTURED** — 12 images, 12/17 mats textured, 5 flat, 0 grey |

Totals: **868,874 tris** across 17 GLBs; plain set 41 MB, textured set ~52 MB. All GLBs JSON-verified (valid glTF 2.0, each mesh referenced once, no index doubling — the 0005 table's 177,330 tris are the Jumbo file's own M_Table_01/02/03, not the Golden Modders lego variant's 89,142). COLOR_0 stripped on all textured outputs. **Not render-proven** (no Blender on this VM) — JSON audit only, so treat as converted-not-visually-checked. Per the owner texture rule, the 8 grey/partial weapons are NOT showable as finished.

**Why 8 weapons stayed grey:** the repo texturer maps mesh name → texture stem (`M_Body` → `body_color`), which works for characters but not weapons (`M_Table_01` vs `ctape_color.dds`). The authoritative map is each pack's binary `.mtls` (material → `colorMap`/`g_nrmMap` refs; 30 extracted) plus the .mcd `MTL!` chunk (mesh → material). Parsing that is a follow-up pass — do NOT guess assignments (e.g. 0005 has 8 colour textures including lego colour variants; a wrong guess puts the wrong texture on a mesh).

**Duplicates/variants NOT converted (kept in stage dir for the follow-up):** 0005 lego variants (Golden Modders, with/without legos, Copy files), 4112 darker-colours variant, 4128 Copy, 6333 Copy, 4328 blue/brown chairs, 4412 pumpkin + scissors variants. Character `.mcd` counts above are the canonical single-attire picks.

## 4. Aurora CAK Foundry + Oracle VM — fetch/restore status

- **Aurora CAK Foundry v1.7.5**: free, standalone, Windows-only. Patreon posts by Dgran98 SPW/MWO Original. state the download is the GitHub release `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5` (SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`); hotfix v1.7.5a at `/releases/tag/v1.7.5a` (SHA `AE06262DEFC867B3B90AF33B9B1C4EC7CAC5021E1349EC9A406BF4A51D227DF0` for the full Forge). **Both GitHub URLs returned HTTP 404 through this session's text fetcher** (repo root too) — not proof the releases don't exist; the fetcher may not reach github.com release pages. The tool was therefore NOT downloaded here. `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is still empty. A live-browser agent should open the Patreon post / GitHub release and download the standalone Foundry zip; verify SHA-256 `9616EFF6…` before running.
- **Wine**: absent (`which wine wine64 mono` → nothing). Running Aurora on this Linux VM would need a Wine install + .NET runtime + Oodle — untested, likely fragile; the supported route is a real Windows box/VM.
- **Oracle VM: DOWN / unreachable from here.** `curl http://132.145.194.139/` → `000` (10 s timeout). No `~/.oci` config exists here, Tailscale is "Not connected", and no SSH host/credentials for the VM are in this workspace. **The VM could not be restored from this session** — restoring it needs OCI console/API access (or the $300 credit spend) via the parent agent / owner. No credit was spent.
- **GitHub connector: working** (connected as the user; `mhvnsnt/Bannon` read OK at `eb352e4`).

## 5. What remains / exact next steps (for the parent agent)

1. **.cak extraction (the core block):** on a Windows machine or a restored Windows VM with the owner's WWE 2K26 install (supplies Oodle) + Aurora CAK Foundry v1.7.5 (verify SHA-256 above): extract in order Colosseum → Rev Chamber → HIAC → TLC → WM42 / WM20 / WM30 (LIGHTTUBE is a 1,275 B stub — skip or open last). Then YOBJ→GLB, texture from the §1 sources, re-skin to Bannon canon (no WWE/AAA/IMPACT branding stays), land as branch → PR (CHECKPOINT.md first; no raw .cak committed).
2. **Eras re-fetch:** source is B4G.TV (Patreon `patreon.com/cw/B4GTV`, also `prowrestlingmods.io`). Local copy is V4 (2026-07-05); current is **V7 Early Access, $10 paid** — owner call needed: pay for V7, or re-fetch the free V4 from the original source. The 25 .arenaprofiles + `.sharesdb` are already salvaged and usable without the .cak.
3. **OG Chamber re-download:** probable source is Prince's Patreon post "OG SOLID ELIMINATION CHAMBER (BIGGER FIGHT AREA)" (`patreon.com/PrinceUnmatched/posts/og-solid-chamber-162990205`). Needs a browser agent with Patreon access (or the owner); the local file is a dead Google 404 page, not an archive.
4. **Weapon .mtls mapping pass:** parse the 30 extracted binary `.mtls` files + .mcd `MTL!` chunks to map mesh → material → `*_color.dds` for the 8 grey weapons (0005, 0046, 4112, 4328-chair_b/o, 4412, 6333, 9299, 9431), then re-run the texturer. Textures are already extracted (241 .dds) in the stage dir.
5. **Landing the GLBs ("wire top assets in") — NOT done:** no local Bannon checkout exists here, and repo writes need approval per call. The shippable set is `glb-textured/` (9 fully/partially textured GLBs) + `glb/` (all 17 plain). Land via branch → PR with CHECKPOINT.md first; do not push the 8 grey weapons as finished. Full manifest: `~/workspace/bannon-list3-work/wiring-manifest.json`.

## 6. Files produced this run

- `~/workspace/bannon-list3-cak-done.md` — this record.
- `~/workspace/bannon-list3-work/glb/` — 17 plain GLBs (41 MB total).
- `~/workspace/bannon-list3-work/glb-textured/` — 17 GLBs with textures/flats applied (9 textured, 8 grey/partial — see §3).
- `~/workspace/bannon-list3-work/mcd-stage/` — extracted .mcd + .dds + .mtls source tree (155 MB + textures).
- `~/workspace/bannon-list3-work/mcd2glb/` — `mcd.py`, `mcd2glb.py`, `texture_glbs.py`, `dds_load.py` (from `mhvnsnt/Bannon` @ `eb352e4`).
- `~/workspace/bannon-list3-work/convert-results.json`, `texture-report.json`, `wiring-manifest.json` — per-file parse/convert/texture logs + wiring manifest.
- `~/workspace/bannon-mods/extracted/eras-2k26-b4g/` — 25 salvaged Eras .arenaprofiles + `ERAS '26 V4_20260705.sharesdb`.
- Cleanup: removed a stray `~/workspace/bannon-mods/~/workspace/...` directory created by a mistyped `7z -o~/...` (tilde not expanded after `-o`); no user files touched.
