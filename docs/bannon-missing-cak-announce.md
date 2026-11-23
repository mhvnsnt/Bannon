# Bannon missing-list lane 3 — .cak extraction + announce-table mesh measurement

Date: 2026-11-22 (lane run ~22:15–22:30 EST) · Owner: Marquis Whitacre · Repo: mhvnsnt/Bannon (private)
Scope: `~/workspace/bannon-mods/` inventory + extraction with safe local tools only, Colosseum first;
announce-table `.mcd` extraction/measurement via `tools/mcd2glb` if the file exists anywhere in `~/workspace`.
Nothing was extracted into `/tmp` (512 MB tmpfs, 182 MB free at start). Disk: 123 GB free after all work.

## 0. Headline result

- **7 of the 8 arena `.cak` packs are now extracted locally** (Colosseum, Rev, HIAC, WM20, WM30, TLC, WM42)
  plus the tiny LIGHTTUBE propset `.cak` — **8 `.cak` files, 1,391,560,722 B total**,
  in `~/workspace/bannon-mods/extracted/` (1.3 GB). All verified: exact byte sizes match the archive
  listings, and 7 of 8 start with the `FDIR` CAK magic (Rev is the exception, see §3).
- **ERAS is still blocked: the file on disk is truncated** (533,102,592 B of 1,588,441,548 B compressed
  expected — 33.6%). `unrar t` proves it: all 25 small files OK, `ERAS.cak` fails with checksum error +
  "Unexpected end of archive". Needs a full re-download; nothing local can repair it.
- **RAR5 blocker is SOLVED locally.** 7z 23.01 lists RAR5 but cannot extract it ("Unsupported Method",
  writes 0-byte files — cleaned up). `unrar` 7.00 + `bsdtar` 3.7.2 installed via apt in this lane
  (root, no password needed; the prior "unrar install failed" status is stale) and `unrar x` extracted
  all three intact RAR5 packs (WM20, TLC, WM42) with "All OK".
- **ZIP extraction ≠ CAK extraction.** A `.cak` is itself a container (`FDIR` magic, see §3). Getting
  arena geometry out of a `.cak` still needs Aurora CAK Foundry (Windows/VM-only). The local Aurora
  dir `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is **empty (0 files)** — confirmed,
  not just "dir empty here" as hearsay. So the 8 `.cak` files are in hand but their *contents*
  (arena meshes, props, textures) are still locked inside them until the VM step (§6a).
- **Announce table still NOT measured.** Zero `.mcd` files exist anywhere in `~/workspace`
  (`find ~/workspace -name "*.mcd"` = 0 hits). The converter exists
  (`~/workspace/bannon-100-mcd-props/tools/mcd2glb.py`, usage verified) but there is nothing to run it on.
  Until the VM step runs, quote **240 × 75 × 76 cm ONLY as the Bannon UE slot default, never as a
  2K26 measurement** — unchanged from prior status.
- **VM status changed:** `curl http://132.145.194.139/` now returns **HTTP 200** (Universal Console /
  Bannon Arcade homepage, fetched 2026-11-22 ~22:2x EST). The prior "VM unreachable (curl 000)" is
  stale for HTTP at least. That proves the web server is up, not that the 2K26 install / Aurora /
  SSH-RDP path is reachable — those still need the VM step.
- **Duplicate extraction noticed:** a parallel lane already extracted the same 8 `.cak` packs to
  `~/workspace/bannon-cak-extracted/` (dated 2026-11-22 22:17). Spot-checked 3 of 8 with `cmp` —
  byte-identical to this lane's copies. Two copies now exist (2 × 1.3 GB); keep one canonical copy
  later, delete the other — not done here so neither lane's work is destroyed unilaterally.
- **7 unknown CAKs (~95.94 GB, prior status): not in this workspace.** No `.cak` exists here outside
  the 8 above (+ the duplicate copies). They are presumably VM-only and still uncatalogued (§6e).
- **No Windows executables were run** in this lane (per task instruction). The packs contain several
  (AltBelts.exe, AudienceLab.exe + texconv.exe, BoothLab.exe, EntranceInstaller.exe ×2,
  revap_plug_free.asi/.dlp) — inventoried only, never executed.

## 1. Full inventory — `~/workspace/bannon-mods/` (25 files, 3.3 GB on disk)

Listings saved per archive: `~/workspace/bannon-mods/listings/<name>.txt` (raw `7z l` output).
Sizes below are bytes on disk; "Uncompressed" is the archive's own total from its listing.

| File | Size on disk | Format | Files | Uncompressed | .cak inside |
|---|---|---|---|---|---|
| `the-colosseum-xeno.zip` | 262,617,017 | ZIP (store) | 4 | 277,718,620 | `fbx_Colosseum_Flat.cak` 277,716,278 |
| `arenas-free-pack-1-rev.zip` | 533,574,431 | ZIP (store) | 13 | 533,602,245 | `Rev_Free_Pack_2026.cak` 532,799,912 |
| `hell-in-a-cell-2009.zip` | 74,731,344 | ZIP (deflate) | 2 | 75,635,232 | `RedWolf_5_HIAC09.cak` 75,634,723 |
| `wrestlemania-30.zip` | 23,156,666 | ZIP (deflate) | 1 | 23,220,852 | `RedWolf_1_WrestleMania30.cak` 23,220,852 |
| `wrestlemania-20.zip` | 89,482,457 | **RAR5** | 4 | 94,009,052 | `BITW_WM20.cak` 94,008,179 |
| `tlc-2009-ses.zip` | 126,555,759 | **RAR5** | 3 | 148,973,299 | `TLC2009_SEs.cak` 148,970,023 |
| `wrestlemania-42-heisenfick.zip` | 214,167,658 | **RAR5** | 6 | 239,211,646 | `WRESTLEMANIA_42_MF.cak` 239,209,480 |
| `light-tube-deathmatch-propset.zip` | 5,325 | ZIP (store) | 4 | 4,150 | `LIGHTTUBE.cak` 1,275 |
| `eras-2k26-b4g.zip` | 533,102,592 | **RAR5 — TRUNCATED** | 26 (header) | 1,971,559,215 (header) | `ERAS.cak` 1,971,545,607 (header) — **not recoverable from this file** |
| `og-elimination-chamber-fixed.zip` | 1,652 | **HTML 404 page, not an archive** | — | — | none |
| `EliasPorts.zip` | 174,441,842 | ZIP | 107 | 246,771,230 | none — wrestler port: EntranceInstaller.exe + `.clips` |
| `EnzoAndCassPorts.zip` | 1,087,078,576 | ZIP | 181 | 1,162,126,091 | none — wrestler port: `.bk2` videos (Banner/Barricade/Stage/Titantron ~156–198 MB each) |
| `FinnBalorEntrancePort.zip` | 86,993,417 | ZIP | 84 | 148,200,490 | none — entrance port: EntranceInstaller.exe + `.clips` |
| `altbelts-2k26.zip` | 43,584,603 | ZIP | 2 | 43,795,421 | none — `AltBelts.exe` + README |
| `audiencelab-2k26.zip` | 41,583,003 | ZIP | 4 | 42,855,218 | none — `AudienceLab.exe` + `texconv.exe` |
| `boothlab-2k26.zip` | 14,438,999 | ZIP | 3 | 14,658,877 | none — `BoothLab.exe` |
| `def-jam-vendetta-recomp-main.zip` | 51,267,037 | ZIP | 404 | 66,414,545 | none — recomp source tree (already extracted to `def-jam-vendetta-recomp-master/`) |
| `dexter-move-pack.zip` | 1,757,256 | ZIP | 130 | 5,767,218 | none — `.move` + `.clip` files |
| `golden-modders-move-weapon-pack.zip` | 132,247,001 | ZIP | 469 | 288,501,833 | none — `.move` + `.clip` files |
| `halloween-pumpkin-weapon-prop.zip` | 2,625,646 | ZIP | 8 | 7,307,868 | none — weapon prop |
| `icepick-rulz-weapons-pack.zip` | 14,160,934 | ZIP | 39 | 28,118,399 | none — weapons pack |
| `irl-bakeme-folder.zip` | 2,660,682 | ZIP | 8 | 4,274,296 | none — BakeMe folder |
| `jumbo-deathmatch-starter-pack-vol1.zip` | 17,591,751 | ZIP | 64 | 37,564,748 | none — deathmatch propset |
| `running-with-scissors-weapons-pack.zip` | 7,576,807 | ZIP | 17 | 15,766,712 | none — weapons pack |
| `too-cool-victory.zip` | 3,482,332 | ZIP | 3 | 4,267,094 | none — `.clips` victory anim |

Notes on the non-arena packs: only the 8 arena packs + ERAS + og-elimination-chamber were in the
extraction scope; the other 15 packs were listed, not extracted (their contents are ports/tools/moves,
not arenas). The prior "~3.36 GB for 8 arena .caks" figure does not match current disk: the 8 arena
archives total 1,324,290,657 B on disk (1.23 GiB), the 8 `.cak` files inside total 1,391,560,722 B
(1.30 GiB); ERAS at its full header size would add 1,588,452,261 B compressed.

## 2. What extracted (this lane) — `~/workspace/bannon-mods/extracted/` (1.3 GB)

| Pack | Extracted path | Contents verified |
|---|---|---|
| Colosseum | `extracted/the-colosseum-xeno/The Colosseum/` | `fbx_Colosseum_Flat.cak` 277,716,278 B, sha256 `601a1cfb08427cb5d5ce10e9bafa355c…`; `README.txt` 1,146 B; `THE COLOSSEUM_.arenaprofile` + `THE COLOSSEUM_USEIFNORMALONEISBROKEN.arenaprofile` (598 B each) |
| Rev free pack | `extracted/arenas-free-pack-1-rev/2K26 FREE PACK byRev/` | `Rev_Free_Pack_2026.cak` 532,799,912 B; 7 `.arenaprofile` (Elimination Chamber 2026, RAW/SmackDown 2026 MSG + new-graphics variants); `Rev_0501_Amblance.propmaps`; `revap_plug_free.asi` + `revap_plug_free.dlp` (34,816 B each); 2 tutorial PDFs |
| HIAC 2009 | `extracted/hell-in-a-cell-2009/` | `RedWolf_5_HIAC09.cak` 75,634,723 B; `RedWolf_5_HIAC09.arenaprofile` 509 B |
| WM30 | `extracted/wrestlemania-30/` | `RedWolf_1_WrestleMania30.cak` 23,220,852 B (sole file) |
| WM20 | `extracted/wrestlemania-20/WM_20(FIXED)/` | `BITW_WM20.cak` 94,008,179 B; `README.txt`; `Wrestlemania_20_BITW.arenaprofile`; `Arena Props/Old_WWElogo_Cover.propmaps` |
| TLC 2009 | `extracted/tlc-2009-ses/` | `TLC2009_SEs.cak` 148,970,023 B; `TLC 2009_888.arenaprofile`; `TLC2009.propsprofile` |
| WM42 | `extracted/wrestlemania-42-heisenfick/WRESTLEMANIA_42_MF/` | `WRESTLEMANIA_42_MF.cak` 239,209,480 B; 4 `.arenaprofile` (Sat afternoon/night, Sun afternoon/night); `PLEASE READ BEFORE INSTALLING!!!!!!.txt` — "YOU WILL NEED TO CREATE NEW SDB HASHES WHEN INSTALLING!!!!" (990 Sat afternoon, 991 Sat night, 992 Sun night, 993 Sun afternoon) |
| Light tube | `extracted/light-tube-deathmatch-propset/WildJumbo2K's Simple Light Tube Deathmatch/` | `LIGHTTUBE.cak` 1,275 B only (FDIR header + ~1.2 KB payload — a stub/propset pointer, not a full arena) |

Extraction commands used (all in `~/workspace/bannon-mods/`, none in `/tmp`):
- True ZIPs: `7z x <pack>.zip -oextracted/<name> -y` — "Everything is Ok" for all four.
- RAR5 packs: `unrar x <pack>.zip extracted/<name>/` — "All OK" for WM20, TLC, WM42.
- Colosseum README (install, verbatim substance): put `fbx_Colosseum_Flat.cak` in `WWE 2K26\mods`
  keeping its name; import the `.arenaprofile` in TRIBUTE; bake BakeMe in TRIBUTE; delete any older
  `AMK_Colosseum_Flat.cak` / `Colosseum_Flat.cak` first; Arena Share installs must restore the stock
  `gamejptclconfig.jsfb` before baking or the game can crash on arena load. WM20 README: install prop
  from Arena Props folder, put `.cak` in mods, install arena profile.

## 3. `.cak` internal format — what the extracted files actually are

- 7 of 8 start with magic bytes `46 44 49 52` = ASCII **`FDIR`**, followed by `09 09 00 81` and then
  high-entropy bytes (e.g. Colosseum `… d1 93 a2 af 1f f2 e1 68 …`; WM20 `… 1e 11 fc 85 5b 2b 76 d9 …`).
  `file` reports them as `data`. This is the Aurora CAK Foundry container format — opaque/encrypted
  or compressed payload, not directly listable with 7z/unzip. No local tool in this workspace
  understands `FDIR` (grep for `FDIR` across the workspace finds only the Aurora dir name itself).
- **Rev is different:** `Rev_Free_Pack_2026.cak` starts `52 56 46 52 45 45 30 31` = ASCII **`RVFREE01`**,
  then `01 00 00 00 60 00 00 00 …`. Rev's own CAK variant — it ships with its own loader plugins
  (`revap_plug_free.asi` for Discovery Hook, `revap_plug_free.dlp` for PWM Hook) and tutorial PDFs.
  Do not feed it to Aurora expecting the FDIR path; use Rev's documented install.
- Consequence: **arena geometry is NOT yet extracted.** The `.cak` files are the deliverable the game
  reads, but Bannon needs the meshes/textures/props *inside* them, and that step is Aurora-on-Windows
  (VM) — see §6a. Do not present any of these 8 as "arena extracted" beyond the `.cak` file itself.

## 4. What is still blocked, with the exact blocker

| # | Item | Exact blocker |
|---|---|---|
| 1 | **ERAS `.cak`** (ERAS 26 V4, 25 arenas' profiles + `ERAS.cak`) | File on disk is truncated: 533,102,592 B present vs 1,588,441,548 B compressed in the RAR5 header (33.6%). `7z l` reports "Unexpected end of archive"; `unrar t` tests all 25 small files OK, then `ERAS.cak - checksum error / Unexpected end of archive / Total errors: 3`. No local tool can reconstruct the missing ~1.03 GB. **Fix: re-download the full file** (expected 1,588,452,261 B per `7z l` Physical Size) and re-test with `unrar t`. |
| 2 | **`.cak` contents** (all 8 extracted `.cak` files) | `FDIR` container (Rev: `RVFREE01`) needs Aurora CAK Foundry, Windows/VM-only. Local Aurora dir `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is **empty (0 files)** — there is no Aurora binary, installer, or script in this workspace. **Fix: VM step §6a.** No local unpacker exists to build instead without reverse-engineering the format. |
| 3 | **Announce-table mesh measurement** (0006 table + 0007 cover, plus '22 set 4407/4408/4409) | The `.mcd` files are not in this workspace at all: `find ~/workspace -name "*.mcd"` returns **zero** files. They live only inside `bakedfile01` on the owner's 2K26 install (VM), per `~/workspace/bannon-2k26-announce-table/extract_props.txt` lines 25–49, 2018–2022, which lists them as `[01]` = bakedfile01: `0006_Announcer_Table.mcd` 534,088 B, `0007_Announcer_Table_Cover.mcd` 112,928 B, `4407_AT_22.mcd` 626,776 B (+ covers/monitor). **Fix: VM step §6d.** Until then the only citable size remains the Bannon UE slot default 240 × 75 × 76 cm — **not** a 2K26 measurement. |
| 4 | **og-elimination-chamber-fixed.zip** | File is 1,652 B of HTML: Google "Error 404 (Not Found)". It is a failed download, not an archive (`7z l`: "Is not archive"). **Fix: re-download from a working source link** (owner/mod author); the original URL 404s. |
| 5 | **7 unknown CAKs, ~95.94 GB (prior status)** | Not present in this workspace — no `.cak` outside the 8 above. Presumably on the VM. Still uncatalogued. **Fix: VM step §6e.** |
| 6 | **Oracle VM access restore / $300 credit** | Not attempted in this lane: no Oracle credentials, console method, or spend approval mechanics were in this task, and it is a consequential account action. Owner's 2026-11-22 go-ahead (restore if free / use some of the $300 credit if needed) is recorded here for the parent to act on. Note the VM web server is currently answering (HTTP 200, §5), so "restore" may mean the compute/SSH path, not the whole VM. |

### Resolved in this lane (prior status now stale — do not re-report as blocked)
- **RAR5 extraction:** was "7z lists headers but cannot extract; unrar install failed". Now: `unrar` 7.00
  and `bsdtar` 3.7.2 installed via `apt-get install -y unrar libarchive-tools` (succeeded first try as
  root); `unrar x` extracted WM20/TLC/WM42 cleanly. 7z 23.01 still cannot extract RAR5 here
  ("Unsupported Method" on every sub-item; it wrote 0-byte files, which were deleted).
- **VM reachability:** was "unreachable (curl 000)". Now: HTTP 200 from `http://132.145.194.139/` (see §5).

## 5. Announce table — full status

- Source of truth for the file identities: `~/workspace/bannon-2k26-announce-table/extract_props.txt`
  (local copy of `tools/2k26-everything-sweep/extracts/extract_props.txt`, 4,992 files, `[01]` = bakedfile01).
  Verified by grep in this lane: 0006 table `.mcd` 534,088 B + `.mtls` 3,504 B + `PropConfig.jsfb`
  1,120 B + `ji_desk/ji_bl/ji_meta/ji_obj` colour+nrm `.dds` + Havok `1060.hkt`/`1060_b.hkt`/
  `1060_b_v2019.hkt`; 0007 cover `.mcd` 112,928 B + `ji_top/ji_mon` textures + `1070.hkt`;
  4407 '22 table `.mcd` 626,776 B. Full analysis (incl. the UE slot-default derivation and the
  1024×256 canvas) lives in `~/workspace/bannon-2k26-announce-table/announce-table-measurements.md` §1–§6.
- Converter verified present and its CLI pinned (read, not run — no input file exists):
  `~/workspace/bannon-100-mcd-props/tools/mcd2glb.py` —
  usage `mcd2glb.py [--lod0] <out.glb> <name> <mcd1> [mcd2...]`;
  `~/workspace/bannon-100-mcd-props/tools/mcd.py` — `mcd.py <file>.mcd` prints a per-model summary
  including `bbox=[6 floats]` (MDL! header + per-model bbox; game units are cm, converted to
  glTF Y-up metres on export). So the VM can get a quick bbox read from `mcd.py` alone, before a
  full GLB conversion.
- **Measurement result this lane: none — no input file.** Do not quote any table size as measured.

## 6. Exact VM commands for the rest

Run on the Oracle VM (Windows side, against the owner's WWE 2K26 install). The VM web server is
currently answering HTTP 200 at `http://132.145.194.139/` (Universal Console homepage), but SSH/RDP
and the 2K26 install path were not probed from here — confirm the session before running these.
Copy the 8 `.cak` files up from `~/workspace/bannon-mods/extracted/` (or use the identical copies in
`~/workspace/bannon-cak-extracted/`). Do not run any of the packs' `.exe`/`.asi`/`.dlp` files on a
machine you care about without the owner's explicit go-ahead for that file.

### (a) Unpack the 8 `.cak` files (Aurora CAK Foundry — the main remaining step)
```powershell
# 1. Install / open Aurora CAK Foundry on the VM (it is NOT in this workspace — the local
#    aurora-cak-foundry dir is empty; obtain the tool on the VM).
# 2. For each .cak below, open it in Aurora CAK Foundry and Extract All to a folder of the same name:
#      fbx_Colosseum_Flat.cak            (277,716,278 B, FDIR)
#      Rev_Free_Pack_2026.cak            (532,799,912 B, RVFREE01 — use Rev's own install/plugins,
#                                          NOT the Aurora FDIR path; see its tutorial PDFs)
#      RedWolf_5_HIAC09.cak              (75,634,723 B, FDIR)
#      RedWolf_1_WrestleMania30.cak      (23,220,852 B, FDIR)
#      BITW_WM20.cak                     (94,008,179 B, FDIR)
#      TLC2009_SEs.cak                   (148,970,023 B, FDIR)
#      WRESTLEMANIA_42_MF.cak            (239,209,480 B, FDIR)
#      LIGHTTUBE.cak                     (1,275 B, FDIR stub — expect near-empty output)
# 3. Verify each extraction by listing the output (expect arena meshes / .mcd / .dds / .arenaprofile
#    companions) and copy the extracted trees back to this workspace, e.g. under
#    ~/workspace/bannon-mods/cak-contents/<arena>/, for the Bannon arena build.
```

### (b) ERAS re-download + verify
```sh
# Re-download eras-2k26-b4g.zip in full — expected size 1,588,452,261 B (1,588,441,548 B compressed
# payload per the RAR5 header). The current 533,102,592 B file is 33.6% of that and unrecoverable.
# Then, on Linux or the VM:
unrar t eras-2k26-b4g.zip
# Expect: all 26 files OK including ERAS.cak (1,971,545,607 B uncompressed). Only then:
unrar x eras-2k26-b4g.zip <dest>/
```

### (c) og-elimination-chamber re-download
```sh
# og-elimination-chamber-fixed.zip on disk is a 1,652 B Google 404 HTML page, not an archive.
# Get a fresh download link (owner / mod author) and re-download; verify with:
file og-elimination-chamber-fixed.zip   # must say RAR or Zip archive data, not HTML
7z l og-elimination-chamber-fixed.zip  # must list a .cak + .arenaprofile
```

### (d) Announce-table `.mcd` pull + measurement (the step that finishes the size question)
```sh
# On the VM, against the owner's WWE 2K26 install:
# 1. Extract bakedfile01 with Aurora CAK Foundry and pull:
#      Props/0006_Announcer_Table/0006_Announcer_Table.mcd   (534,088 B)
#      Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd  (112,928 B)
#      Props/4407_AT_22/4407_AT_22.mcd                        (626,776 B)
#      Props/4408_AT_Cover_22/4408_AT_Cover_22.mcd
#      Props/4409_AT_Monitor_22/4409_AT_Monitor_22.mcd
#    plus each folder's PropConfig.jsfb and Textures/*.dds.
# 2. Quick bbox read (no GLB needed; .mcd v4 MDL! header + per-model 6-float bbox, units cm):
#      python3 tools/mcd2glb/mcd.py Props/0006_Announcer_Table/0006_Announcer_Table.mcd
#      python3 tools/mcd2glb/mcd.py Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd
#    (repo paths; the same tool is at ~/workspace/bannon-100-mcd-props/tools/mcd.py in this workspace)
# 3. Full conversion + AABB measure (same method as docs/2K26-SCALE.md; GLB units are metres):
#      python3 tools/mcd2glb/mcd2glb.py announce_table.glb Announcer_Table \
#        Props/0006_Announcer_Table/0006_Announcer_Table.mcd \
#        Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd
#      python3 tools/scale/measure_glb.py announce_table.glb
# 4. Decode the PropConfigs (may carry scale/placement):
#      node tools/2k26-pull-tiers/jsfb-walk.js Props/0006_Announcer_Table/0006_PropConfig.jsfb
#      node tools/2k26-pull-tiers/jsfb-walk.js Props/0007_Announcer_Table_Cover/0007_PropConfig.jsfb
# 5. Read the cover DDS headers for true texture px (bytes 12-16 = height/width):
#      python3 -c "import struct; d=open('ji_top_color.dds','rb').read(32); print(struct.unpack('<II', d[12:20]))"
#    Do NOT derive px from file size.
# 6. Per-arena placement/count: grep assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json
#    (88 PropsSets) for Prop 6/7 placements per arena.
# Report the measured table (W×D×H cm) and cover separately; that replaces the 240×75×76 cm
# Bannon UE slot default as the citable 2K26 number.
```

### (e) Catalog the 7 unknown CAKs (~95.94 GB, VM-only)
```powershell
# On the VM, wherever those CAKs live:
Get-ChildItem -Recurse -Filter *.cak | Select-Object FullName, Length | Sort-Object Length -Descending
# For each: note name, bytes, and (Aurora "list" or 7z l) top-level contents, so the next lane can
# tell arena CAKs from character/move CAKs without opening them all.
```

### (f) Oracle VM access (for the parent, not run here)
- Owner go-ahead 2026-11-22: restore Oracle VM access if free, or use some of the $300 credit if needed.
- Not attempted in this lane (no credentials/method in task). Note the VM HTTP endpoint is up
  (200 at `http://132.145.194.139/`), so check the compute/SSH path specifically before spending credit.

## 7. Files produced / changed in this lane
- `~/workspace/bannon-mods/extracted/` — 8 subdirs, 8 `.cak` files + READMEs/profiles/propmaps (1.3 GB).
- `~/workspace/bannon-mods/listings/*.txt` — `7z l` output for all 25 archives (25 files).
- `~/workspace/bannon-missing-cak-announce.md` — this report.
- System (not workspace): `unrar` 7.00 + `bsdtar`/`libarchive-tools` 3.7.2 installed via apt
  (now available for any later lane: `unrar x`, `bsdtar -xf` both handle RAR5).
- Deleted: 0-byte files from the failed 7z RAR5 attempt (`extracted/wrestlemania-20/` junk, removed
  before the successful `unrar` run). Nothing else deleted; the pre-existing duplicate extraction at
  `~/workspace/bannon-cak-extracted/` (1.3 GB, byte-identical spot-checks) was left untouched.
