# 2K26 Create-A-Moveset UI — Pull Manifest

- **Date:** 2026-11-20 ~11:40 EST; reader probe resolved 2026-11-20 ~12:10 EST
- **Lane:** 2K26 UI (workstream 4) — priority redirect after Mars rejected the
  moveset creator UI (2026-11-20 ~11:28): "that's still procedural, that's
  still ugly, that's not the actual UI and setup and layout from how WWE 2K
  does it."
- **Audience:** the arcade-side rebuild lane rebuilding the creator on 2K26's
  REAL Create-A-Moveset UI, and the extraction lane that will run the pull.
- **Status: THE 13 LAYOUT FILES ARE NOT PULLED. Disk-blocked AND
  source-blocked.** The reader question is RESOLVED (§5.3: bakedfile01 opens
  with the existing reader, no new tool needed) — but the probe found a
  bigger blocker: the GameDrive CAKs on the VM are now only ~12% present
  (sparse shells), and ALL 13 files' payload bytes are gone from
  bakedfile01. The pull needs a complete CAK source first (re-complete the
  torrent, or unpack the FitGirl repack), on top of disk relief. Nothing
  here is faked: if a file is listed as "in hand", the path was verified.

## 1. The verdict in one paragraph

The 13 Create-A-Moveset layout files live inside `bakedfile01.cak` and
`bakedfile03.cak` on the Oracle VM. They are in NO extracted subset — the
only UI file ever extracted from any 2K26 CAK is `CAS_Screens.jsfb` (see
§4). No public source has them either (see §6). A targeted extraction of
just these 13 files needs only **~6.5 MB of free VM disk** (exact:
6,512,304 B expanded, from the live bakedfile01 catalog — see §5.1), NOT
the ~7 GB a full bakedfile01 re-extraction needs. But the VM disk is at
**11 MB free / 100% full** (checked 2026-11-20 ~12:10), so even a 6.5 MB
write is unsafe right now — AND the probe in §5.3 found the CAKs
themselves are gutted: bakedfile01 is only ~12% present on disk and all
13 files' payload bytes are holes, bakedfile03's header region is a hole
so no reader can open it at all, and bakedfile02/50 are deleted. **The
pull is blocked on TWO things now: (1) free VM disk (Mars's call —
volume expansion or the TeraBox move), and (2) a complete CAK source
(re-complete the GameDrive torrent, or unpack the FitGirl repack —
§5.3).** The reader question that used to block this is RESOLVED:
bakedfile01 opens with the existing `cak-reader.js`, and the 2.2.19
AuroraForge build's reader is byte-identical — no new tool is needed.

## 2. The 13 layout files (NOT in hand)

All under `UI/Projects/2K21_CREATE/create_moveset/`, present in BOTH
`bakedfile01` and `bakedfile03` catalogs (verified by grep over the
catalog path lists — 13 files in each). Per-file sizes are NOT in the
catalog records; the size range below is from the moveset SPEC (§5 G2,
`~/workspace/moveset-library-2k/SPEC.md:121`): 7.5 KB–1.3 MB each,
`moveset_mainmenu.jsfb` = 1,052,040 B. Estimated total expanded: ~2–4 MB.

| File | What it is (from the name + SPEC) |
|---|---|
| `moveset_mainmenu.jsfb` | The editor's main screen — the slot-category list (1,052,040 B) |
| `moveset_mainmenu_combo.jsfb` | Main menu, combo-editing variant |
| `moveset_combo_select.jsfb` | Combo picker |
| `moveset_swap_moves_select.jsfb` | Pick-a-move-to-swap list |
| `moveset_swap_moves_replace.jsfb` | Replace-a-move screen |
| `moveset_preview_moves.jsfb` | Move preview (the in-editor preview pane) |
| `moveset_copy_from_superstar.jsfb` | Copy a moveset from another wrestler |
| `moveset_help.jsfb` | Editor help screen |
| `moveset_practice_match_options.jsfb` | Practice-match options from the editor |
| `moveset_ai_select.jsfb` | **2K26 NEW** — AI Sequences picker (see §7) |
| `CAM_ai_attributes.jsfb` | **2K26 NEW** — AI attributes/sequences editor |
| `CAM_attributes.jsfb` | Attributes editor (paybacks/abilities side) |
| `moveset_superstar_nameplate_placement.jsfb` | Nameplate placement |

Note on the count: SPEC §5 says "11 files" for bakedfile01. The catalog
says 13 in each bakedfile. The 2 extra are the AI Sequences files
(`CAM_ai_attributes`, `moveset_ai_select`) — 2K26's new feature, which
the SPEC predates in that line. Trust the catalog: **13**.

Note on versions: the SPEC says "newer/larger versions exist in
bakedfile03". MOOT — bakedfile03 is unopenable (its header region is a
sparse hole, §5.3) and its payloads are ~90% gone. Pull from
bakedfile01, which opens cleanly and holds all 13 files (exact sizes
from the live catalog in §5.1).

## 3. Companion files (also NOT in hand — same disk block)

These are part of the real Create-A-Moveset UI surface and should ride
in the same targeted extraction:

| Group | Files | Bakedfile |
|---|---|---|
| Shared create layouts `UI/Projects/2K21_CREATE/create_common/*.jsfb` | 18 files (`common_create_button_list`, `common_create_slider_list`, `common_create_two_cat_tabbed`, `common_create_list_preview_window`, `common_create_paybacks`, `Create_ColorPicker`, …) — the create_moveset screens reuse these | 01 + 03 (18 in each) |
| Main-menu tile textures `UI/Assets/MainMenu/TileAssets/MM_Tile_Create_Moveset_*` | **6 files**, all `.dds` (`_D`, `_H`, `_AtmosphereBase`, `_ChannelMask`, `_LightBase`, `_Logo_D`) — 280,768 B expanded each. NOT 12: the path lists double-counted them (each entry's `name` is `.dds` and its `nativeName` is `.tex` — same catalog entry, ids 37018–37023) | **01 only** |
| UI fonts `UI/Assets/Slug/FontPacks/*.slug` | 14 files — the real 2K26 UI type system: Hyperspace Bold/Heavy/Regular (+ Gameplay variants), Proxima Nova Black/Bold Gameplay/Bold Menu/Regular Menu/Regular FTUE, Dharma Gothic Ex Bold, Connor Black, Tactic Sans Ext Exd, Atomic — **123,878,448 B expanded total** (~7–9.5 MB each; the fonts dominate the pull's disk cost) | 01 has all 14; 03 has 12 (missing `connor_black`, `proxima_nova_regular_FTUE`) |

Font note: `UI/Assets/Fonts/` holds ONE file, a debug font
(`debug/dbgfont.fntpck`). The shipping UI fonts are the Slug FontPacks
above — do not look for `.ttf`/`.otf`; there are none in the UI catalog.

Structural note: there is NO `UI/Screens/*moveset*` file and NO
StateMachine/UI flow for the moveset editor (the only create flows are
under `StateMachine/UI/CAS/25/`). The editor UI lives entirely in the
`UI/Projects/2K21_CREATE/create_moveset` project layouts + the shared
`create_common` layouts. The rebuild lane needs the project files, not
a screen file.

## 4. What IS in hand (verified paths)

### 4.1 The one extracted 2K26 UI file (closest analogue)

- **VM:** `/data/2k/extracted/2k26-subsets/bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb`
  (159,872 B — the ONLY UI file in any extracted subset; verified by
  `find` over all extracted subsets, all extensions, 2026-11-20 ~11:40)
- **Local:** `~/workspace/bannon-2k26-ui/research/CAS_Screens.jsfb`
- **Parsed:** `~/workspace/bannon-2k26-ui/research/CAS_Screens.jsfb.walk.json`
  (file id `CasS`, 199 root entries, 332 strings — vocabulary:
  `create_button_list`, `create_body_height_weight`, `create_paybacks`,
  `superstar_statistics`, `edit_superstar_abilities/skills/hit_point_ratio`,
  `parts_placement`, `single_slider_layout`, `common_cas_grid_layout`,
  `gimmick_select/hub`, `persona_select`). Same create family, same layout
  system as the moveset editor — the best in-hand reference for how 2K
  builds a create screen.

### 4.2 The full UI catalog (paths for all 8,073 UI files)

- **Local:** `~/workspace/bannon-2k26-ui/research/ui_paths_all.txt` (and
  per-bakedfile `ui_paths_bakedfile0{1,2,3,50,52}.txt`)
- **In this repo (this PR):** `tools/frontend/data/wwe2k26_ui_paths.txt`,
  `tools/frontend/data/wwe2k26_ui_catalog.json`
  (regenerator: `tools/frontend/gen_2k26_ui_catalog.py`)
- **In this repo (this PR):** `docs/2K26_UI_PULL.md` — the full inventory
  doc (83 screens, 96 project groups, 29 flows, 69 HUD layouts, 48 tiles).

### 4.3 Moveset DATA files (already pulled by the moveset lane — not UI, but the editor's data)

All in `~/workspace/moveset-library-2k/work/vm-data/` (local, verified):

| File | Size | What it is |
|---|---|---|
| `CAMMoveData.jsfb` (+ `.walk.json`) | 3,698,880 B | 14,999 move records × 56 fields (the move library) |
| `CharMoveSetDataTable.jsfb` (+ `.walk.json`) | 5,230,920 B | 673 wrestlers × 358 slots (the slot→situation map's data side) |
| `CharProfileTable.jsfb` (+ `.walk.json`) | 670,216 B | 922 wrestler profiles |
| `MoveSetComboLinkersTable.jsfb` (+ `.walk.json`) | 5,304 B | 118 combo linkers (the combo editor's data) |
| `InvalidMovesetMoves.jsfb` (+ `.walk.json`) | 56 B | Moves barred from movesets |
| `MoveSetPatch.jsfb` | 536 B | Moveset patch table |
| `CAMoveSet_Blocker.jsfb` | 272 B | Arena blocker (not editor data) |
| `cam_moves.json` / `slot_topmoves.json` / `slot_f0_dist.json` | — | Decoded extracts (SPEC §1) |

VM originals: `/data/2k/extracted/2k26-subsets/bakedfile01/Roster/` and
`.../bakedfile02/Roster/` (same filenames). The `.jsfb` walker the
moveset lane built: `~/workspace/moveset-library-2k/work/jsfb_walk.py`
— run it on the 13 layout files the moment they land; it already parses
`.jsfb` (FlatBuffers) and was verified on `CAS_Screens.jsfb`.

### 4.4 The moveset SPEC (the slot model the editor UI hangs on)

- `~/workspace/moveset-library-2k/SPEC.md` (791 lines) — §1 the decoded
  tables, §5 G2 the create_moveset gap this manifest closes out. Key
  numbers: 14,999 CAMMoveData records, 8,167 move IDs, 673 wrestlers ×
  358 slots, 65.1% fill. The 358-slot layout is the underlying model;
  Bannon's 109-slot curated view stays (SPEC §1.8).

### 4.5 Genesis guide — the 2K19 moveset editor, documented (reference, not 2K26 files)

- **Local:** `~/workspace/bannon-2k26-ui/research/genesis-user-guide.pdf`
  (961,920 B) + `genesis-guide.txt` (moveset editor section at line 795)
- What it documents: 300+ move slots per wrestler divided into match
  situations (front grapple, behind, ground, groggy, turnbuckle…);
  fixed-position format (each slot at a known byte offset, move ID =
  which animation plays); **the golden rule — Pre-Match Warmup slots
  1–5 are entrance-only idle animations; combat moves there crash the
  game** (T-pose / CTD / black-screen freeze). Genesis is closed source
  (README + guide only); the guide is the pre-made reference.

### 4.6 Public 2K26 Create-A-Moveset structure references

- **2K Ringside Report — Universe and Creations** (2k.com): confirms
  Create-a-Superstar / Arena / Image / Championship / Entrance
  enhancements for 2K26.
  `https://2k.com/games/wwe-2k/wwe-2k26/ringside-report/universe-and-community-creations/#creations`
- **irnpost WWE 2K26 guide** (fan guide, not official): the
  Create-A-Moveset category structure — Standing Offense; Grapple
  (front/rear/side × light/heavy); Ground (head/foot/left/right flank);
  Corner; Submission; Diving/Aerial (top rope, second rope, apron);
  Weapons; **AI Sequences** (pre-programmed move chains for AI
  superstars — the 2K26-new feature behind the 2 new `.jsfb` files).
  `https://irnpost.com/wwe-2k26-the-ultimate-guide-tips-tricks/`

## 5. The unblock — exact requirement + ready-to-run selection

### 5.1 Disk requirement (exact sizes from the live bakedfile01 catalog, 2026-11-20 ~12:05)

- **Targeted extraction (13 layout files): 6,512,304 B expanded**
  (~6.5 MB). Exact per-file expanded sizes: `CAM_ai_attributes` 92,368;
  `CAM_attributes` 538,384; `moveset_ai_select` 850,104;
  `moveset_combo_select` 362,624; `moveset_copy_from_superstar` 364,424;
  `moveset_help` 72,592; `moveset_mainmenu_combo` 1,287,824;
  `moveset_mainmenu` 1,052,040; `moveset_practice_match_options` 170,704;
  `moveset_preview_moves` 35,792;
  `moveset_superstar_nameplate_placement` 7,528;
  `moveset_swap_moves_replace` 1,115,752; `moveset_swap_moves_select`
  562,168.
- **With companions (§3): 144,259,128 B expanded (~144 MB)** — the 13
  (6.5 MB) + 18 create_common layouts (12,183,768 B) + 6 tile textures
  (1,684,608 B) + 14 font packs (123,878,448 B). The earlier "~50 MB"
  estimate was wrong: the fonts alone are ~124 MB. Stored (compressed)
  total for all 51 files: 86,859,608 B. Skip the fonts and the pull is
  ~20.4 MB.
- **Full bakedfile01 re-extraction: ~7 GB free. NOT NEEDED.** Do not do
  it — the tooling supports exact-file selection (§5.2).
- **Current state: 11 MB free / 100% full** (`/dev/sda1`, 193 G, checked
  2026-11-20 ~12:10). Even the 6.5 MB pull is unsafe until disk relief.
  Needs Mars: Oracle volume expansion (his sign-in + Authenticator
  code) or moving 2K sources to TeraBox. Note the disk hog is the
  FitGirl repack: `/data/2k/downloads/2k26fg/` is 108 G of the 110 G in
  `/data/2k/downloads/`; the sparse GameDrive CAKs occupy only ~1.5 G
  on disk now.

### 5.2 The tool (already on the VM, supports exact files)

`/data/2k/tools/cak-extract-plan.js` — builds batched extraction
requests from a selection JSON. It takes `sel.files` (exact paths) and
`sel.prefixes`, enforces a byte `budget`, and emits request JSONs +
`run-batches.sh` for `AuroraCakHelper.exe` under Wine. Usage:

```
node cak-extract-plan.js <cakLinux> <outLinux> <selectionJson> <reqDirLinux> <budgetBytes>
```

Selection JSON for the full Create-A-Moveset pull (paste as-is; paths
verified against the catalogs):

```json
{
  "files": [
    "UI/Projects/2K21_CREATE/create_moveset/CAM_ai_attributes.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/CAM_attributes.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_ai_select.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_combo_select.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_copy_from_superstar.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_help.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_mainmenu.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_mainmenu_combo.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_practice_match_options.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_preview_moves.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_superstar_nameplate_placement.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_swap_moves_replace.jsfb",
    "UI/Projects/2K21_CREATE/create_moveset/moveset_swap_moves_select.jsfb"
  ],
  "prefixes": [
    "UI/Projects/2K21_CREATE/create_common/",
    "UI/Assets/MainMenu/TileAssets/MM_Tile_Create_Moveset",
    "UI/Assets/Slug/FontPacks/"
  ]
}
```

Run against `bakedfile01.cak` ONLY — bakedfile03 is unopenable and its
payloads are ~90% gone (§5.3), and bakedfile01 holds everything: all 13
layout files, all 18 create_common layouts, the tile textures (01-only),
and all 14 font packs. CAK path on the VM:

- `/data/2k/downloads/2k26/WWE 2K26/bakedfile01.cak` (4,316,569,388 B
  apparent; currently only ~521 MB physically present — see §5.3, the
  source MUST be completed before this run)

Suggested output root (matches the existing subsets):
`/data/2k/extracted/2k26-subsets/bakedfile01/`. Then scp the 13 +
companions down to `~/workspace/bannon-2k26-ui/research/create_moveset/`
and parse with `jsfb_walk.py`.

### 5.3 Reader question — RESOLVED 2026-11-20 ~12:10 (read-only probe, no VM disk writes; scratch in /dev/shm only, cleaned up)

**The reader was never the problem.** A read-only probe (2026-11-20
~11:40) opened `bakedfile03.cak` with both bundled readers and BOTH
failed — `cak20-reader.js`: `Aurora Forge could not validate this WWE
2K20 CAK catalog`; `cak-reader.js`: `Aurora Forge could not recognize
this CAK catalog version`. The follow-up probe (~12:05) tried all four
bundled readers (cak-foundry + umbrella-app copies of both) plus the
2.2.19 AuroraForge build's bundled readers (extracted from
`resources/app.asar` in the 2.2.19 tarball, to /dev/shm only):

- **`bakedfile01.cak` OPENS with `cak-reader.js` (the v9.3 path — the
  exact module `cak-extract-plan.js` requires): 41,298 files, all 13
  create_moveset files listed, exact sizes in §5.1.** The 2.2.19
  bundled `cak-reader.js` is byte-identical to the 2.1.14 cak-src copy
  (sha256 prefix `f60f36f12204a1b4`); `cak-v99-key.js` and
  `cak-v93-backend.js` are identical too. The 2.2.19 `cak20-reader.js`
  differs by 10 bytes but fails identically. **No new reader is needed
  — the newer build adds nothing to the CAK read path.** (`cak20-reader`
  is the wrong path for 2K26 anyway: it fails bakedfile01 too, which
  the v9.3 reader opens cleanly.)
- **`bakedfile03.cak` fails EVERY reader because the FILE is damaged,
  not the reader.** It is sparse: only 176,238,592 B physically present
  of 1,656,355,688 B apparent (19 extents, ~8 MB each), and offset 0 —
  where every reader looks for the catalog header — is a hole (all
  zeros). The lone `FDIR` bytes in the file (offset 1,224,141,239) sit
  inside payload data, not a header. No reader version can open a
  catalog whose header bytes do not exist.

**NEW BLOCKER — the CAKs themselves are gutted (found by the same
probe).** All four remaining GameDrive CAKs are only ~12% physically
present: bakedfile01 521 MB / 4.3 GB (54 extents), bakedfile03 169 MB /
1.7 GB, bakedfile52 281 MB / 2.2 GB, bakedfile90 574 MB / 5.4 GB.
`bakedfile02.cak` and `bakedfile50.cak` are deleted entirely (their
extracted subsets + catalog JSONs survive). Payload-presence check
(kernel `SEEK_DATA`/`SEEK_HOLE` extent map × the catalog's absolute
payload offsets — offset semantics confirmed from `parseFiles` source
and the helper's request format): **all 13 create_moveset payload spans
in bakedfile01 are holes**, as are all 18 create_common spans, all 6
tile spans, and 11 of 14 font spans (3 fonts fully present, 3 partial).
Cross-check: 2,919 of the 3,156 already-extracted bakedfile01 files'
spans are holes NOW — yet the extracted copies are real content (0 size
mismatches vs the catalog, 5 all-zero files out of 7,096 across all four
subsets, and those 5 are plausibly blank textures incl.
`solid_black.dds`; the moveset lane decoded 14,999 real move records
from the Roster pulls). The bytes existed when the extractions ran
(Nov 20 ~00:xx) and were lost after. How they were lost is NOT
established — no torrent is currently loaded in qBittorrent (no
`BT_backup`/fastresume in the running profiles), so nothing is
re-downloading them right now.

**Consequence for the extraction lane: even after disk relief, the
targeted extraction CANNOT run from these CAK copies — the payload
bytes are not on the disk.** Re-running the plan against the current
bakedfile01 would produce zero-filled/corrupt output (or helper
failures) for the 13 files. Before the §5.2 run, the lane needs a
complete CAK source, in this order:
1. **Re-complete the GameDrive torrent** (`/data/2k/torrents/
   wwe2k26-gamedrive.torrent`, 2 seeders as of 2026-11-20): re-add it
   to qBittorrent pointed at `/data/2k/downloads/2k26/` — the present
   pieces (~12%) recheck in, the rest re-download. Needs disk headroom
   for the missing ~3.8 GB of bakedfile01 alone (more for the other
   CAKs) — i.e. AFTER disk relief, not before.
2. **Or unpack the FitGirl repack** (`/data/2k/downloads/2k26fg/`,
   108 G, `fg-01/02/03.bin` + `setup.exe`): it holds the full game
   including complete CAKs, but installing it needs ~128 GB+ free —
   also after disk relief, and it is the disk hog that would need to
   move or go first.
3. **Verify before extracting:** re-run the presence check (kernel
   extent map vs catalog offsets) on the completed bakedfile01 and
   confirm all 13 spans are present — do not trust the catalog open
   alone (the catalog opens fine on a gutted file; only the payload
   spans tell the truth).

The already-extracted subsets are SAFE — nothing already pulled is lost.
What is lost is the ability to pull anything NEW from these CAK copies
until one of the two source paths above lands.

## 6. Pre-made parts verdict (checked before any extraction ask)

- **GitHub:** repo searches for `wwe 2k jsfb` and `wwe 2k caketools`
  returned 0 repos. No public jsfb parser, no public 2K26 UI dump.
- **Genesis (2KLive/Genesis):** closed source — README + User Guide PDF
  only. The guide is §4.5's reference.
- **CakeView / Tribute (mod installers):** Patreon-gated; they install
  mods, they do not publish raw UI file dumps. The GitHub repo named
  cakeview is an unrelated Kodi helper app.
- **Pro Wrestling Mods (prowrestlingmods.io):** hosts finished mods, not
  raw `.jsfb` layout dumps.
- **GameDrive torrent (now the re-completion path, §5.3):** the torrent
  file is on the VM (`/data/2k/torrents/wwe2k26-gamedrive.torrent`),
  TorrentGalaxy listing "WWE 2K26 Monday Night War Edition … FULL
  UNLOCKED", 2 seeders / 0 leechers as of 2026-11-20. The full game is
  128.3 GB, but re-adding the torrent pointed at the existing partial
  download only re-fetches the missing pieces (~3.8 GB for bakedfile01
  alone) — still disk-blocked until relief lands, and it is now the
  primary way to get a complete bakedfile01 back.
- **No Steam 2K26 copy on the VM** (`/data/steam` holds only
  wrestling-empire). The GameDrive CAKs in `/data/2k/downloads/` are the
  only 2K26 source on the machine.

## 7. Notes for the rebuild lane (what the files will tell you when they land)

- **2K26's editor is the 2K19 editor + AI Sequences.** The 2 new files
  (`CAM_ai_attributes`, `moveset_ai_select`) are the AI Sequences
  feature (pre-programmed move chains for CPU superstars). Everything
  else descends from the layout Genesis documents.
- **The slot model is already decoded** (SPEC §1): 358 slots per
  wrestler, 14,999 moves. The layout files supply the authoritative
  slot→situation mapping (which slot index is "front grapple light"
  etc.) — that is SPEC §5 G2, and it is the one thing the data files
  alone cannot give you.
- **Parse order when the files land:** `moveset_mainmenu.jsfb` first
  (the category list = the slot map), then `moveset_swap_moves_*`
  (the picker flow), then `moveset_combo_select` + `MoveSetComboLinkersTable`
  (combos), then the AI files. Use `jsfb_walk.py` — it already handles
  `.jsfb` (FlatBuffers) and produced the CAS walk.
- **Do not invent the layout.** Mars rejected a procedural/ugly
  approximation. Until the 13 files land, the honest references are
  §4.1 (CAS layout vocabulary), §4.5 (Genesis editor docs), and §4.6
  (public category structure) — build from those, and swap in the real
  layout the day the extraction lands.
