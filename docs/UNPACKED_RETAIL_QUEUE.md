# Bannon — Unpacked Retail Files: Extraction + Wiring Queue

Date: 2026-12-14 (Worker 3 audit)
Repo: `mhvnsnt/Bannon`, main head seen in contents URLs: `0070f393e5ffbcd08fa1b2e73244f10b3b60e87e`
Method: connector reads only (`get_file_contents`, `search_repositories`, `search_code`; 3.5s between calls, no writes, no taps) + local grep of `BANNON_v150.html` (11,967,830 bytes, browser_downloads copy) + `~/workspace/bannon-pack-manifest/SUMMARY.md`.
Prior audit `REPO_UNPACKED_AUDIT.md`: **does not exist** — this file is the first queue.
Crowd/table: not touched, per orders.

## Headline (plain words)

The repo is NOT mostly sealed boxes. The biggest pile is already unpacked:
hundreds of wrestler folders full of ready `.glb` bodies/attires, of which the
game file only names a slice. The second pile is whole retail games stored in
split pieces under `alt-sources/` (~27.5 GB documented) that the game never
points at. Third is move clips: thousands extracted, true count hidden behind
GitHub's 1,000-per-folder listing cap.

- Boss figure "150–160 GB repo": **UNVERIFIED by connector** — `search_repositories`
  returned no size field. Nothing read here contradicts it: single wrestler
  folders sampled at 141 MB and 246 MB (below), so 238 such folders alone
  plausibly account for tens of GB. Exact repo total needs a full tree walk /
  GitHub settings page, not done here.
- `search_code` for extensions zip/7z/rar/pak/wad/iso/tar/jgz/pack returned
  **0 for every one — false negative, proven**: root alone holds 13 `.zip`
  files. Code search does not index these binaries. Archive counts below come
  from direct folder listings only; deep archive census = **UNVERIFIED**.
- "Wired" below = literal `assets/...` path string present in
  `BANNON_v150.html` (1,110 unique refs; 815 `.glb`). Clips/creation also load
  dynamically via index/manifest JSON, so path-grep **undercounts** those two.
  A named path is not proof it loads/plays on screen.

## What's extracted vs still packed

### A. Extracted and sitting mostly unused (wrestler models — the bulk)

| Dir | Contents (exact where stated) | Named in game file |
|---|---|---|
| `assets/models/2k26/` | 238 wrestler dirs + 27 index/report JSON. Sample `cm_punk/`: 15 GLB, **140.98 MB** | 421 path refs |
| `assets/models/2k19/` | 44 wrestler dirs. Sample `edge/`: 24 GLB, **246.05 MB** | 111 path refs |
| `assets/models/2k20,2k22,2k23,2k24,2k25/` | dirs exist (2k25: 4 wrestlers) | 2 / 9 / 11 / 8 / 14 refs |
| `assets/models/wk1,wk2,koc2,vpw2,wmxix/` | wk2: 9 dirs; koc2: 7 dirs + 6 GLB (2.62 MB top); vpw2: 3 dirs; wmxix: `wrestlers/` + extraction manifest | 5 / 21 / 12 / 3 / 1 refs |
| `assets/models/` top level | 139 files, 218.5 MB (136 GLB; STICKUP_HQ 79.86 MB, SOMBRA_NEGRA 20.20 MB) | part of 815 GLB refs |
| `assets/characters/` | 39 character dirs | 89 refs |
| `assets/creation/` | 2,122 files, 128.18 MB (736 GLB, 524 PNG, 303 OBJ, 303 .vc, 90 JSON) — manifest-verified | 38 refs (dynamic load likely; undercount) |
| `assets/audio/` + `assets/audio/2k26/` | 44 files 412.3 MB (wav/m4a/mp3/ogg) + 123 files 70.7 MB themes | 4 refs total |
| `assets/mocap/` | 23 FBX + crash_dummy.glb, 21.7 MB top level | `assets/mocap/` refs exist |
| `assets/mdickie_extracted/` | only 3 catalog JSON (wr3d, hard_time_iii, infinite_lives) — catalogues, not bodies | 0 refs to this dir |
| `assets/multisource/` | 3 index JSON, 0.5 MB | 0 refs |

Full byte totals for `models/2k26`, `models/2k19` and the other model years:
**UNVERIFIED** (238+44 subfolders not walked; samples above are exact).

### B. Extracted move clips (gameplay gold, count capped)

| Dir | Contents | Named in game file |
|---|---|---|
| `assets/moves/2k26/clips-animit/` | ≥1,000 JSON, ≥684.15 MB (listing cap; true count/size higher — manifest note) | via `clips-manifest.json` + role-map (dynamic) |
| `assets/moves/clips/` | ≥1,000 files, ≥187.53 MB (850 JSON + 150 `.jgz` in capped listing) | via `index.json`/`core.json` (dynamic) |
| `assets/moves/2k26/clips-animit-retargeted/` | ≥1,000 JSON, ≥155.1 MB in capped listing | **0 refs — sitting unused** |
| `assets/moves/2k26/pairs-animit/` | 7 JSON, 4.6 MB | 10 refs |
| `assets/moves/aki-n64-five/` | 5 game dirs (nomercy/revenge/vpw64/wm2k/worldtour) + move_library.json 14.36 MB | 0 path refs |
| `assets/moves/def-jam/` | motion/, rigging-reference/, surgical/, wrestling-game/ + EAGL spec/index CSVs, 0.4 MB top | 1 ref |
| `assets/moves/urban-reign/` | anim-banks/, models/, textured-models/, stages/ + index CSVs | 0 refs |
| `assets/moves/nm/`, `no-mercy/`, `wmxix/` | enriched move/damage/reversal JSON (6.92 / 2.27 / 1.95 MB top) | nm + no-mercy + wmxix refs exist |
| `assets/moves/2k19/` | motion-manifest.json | 2 refs |

### C. Arenas (extracted, partly wired)

| Dir | Contents | Named in game file |
|---|---|---|
| `assets/models/2k26/arena/` | 88 files, 132.79 MB (46 GLB + 42 PNG) — manifest-verified | arena refs exist (3257 "arena" mentions) |
| `assets/reference/wwe2k26/glb/arena/` | 60 files, 61.43 MB (59 GLB) | `glb/arena/` + `desk_` refs |
| `assets/reference/wwe2k19/glb/arenas/` | 17 files, 39.52 MB (8 GLB) | `glb/arenas/` ref |
| `assets/reference/wwe2k19/textures/` | 103 files, 10.73 MB | `textures/` ref |
| `assets/reference/wwe2k26/arenas/` | 54 files, 2.48 MB (37 `.arenaprofile`) | 3 JSON refs |
| `assets/reference/defjam-vendetta-recomp/six-sided-ring/` | 11 files, 4.55 MB | 1 dir ref |
| `2k26-raw/extracted/2k26/arena-defs/` | 33 `.jsfb` arena definitions | 0 refs |
| `assets/reference/wwe2k26/bf100-wave1/` | Animation/Belts/Characters + `_textures.tdb` 2.17 MB | 0 refs (UNVERIFIED depth) |

### D. Still packed (split pieces / archives — game file points at none of these)

All rows: **0 path refs** in `BANNON_v150.html` for `alt-sources/`,
`2k26-raw/`, `2k19-packs/`, `retargeted-2k26rig/`, `clips-animit-retargeted/`.

| Pile | Exact size/count from listing | State |
|---|---|---|
| `alt-sources/overgrowth/` | 83 parts, **7,771.1 MB** (single zip, split) | packed |
| `alt-sources/firepro/.../FireProWrestlingW_Data/` | 184 files, **3,736.7 MB** top level (40 parts, 3,659.8 MB) + `dlc_assets/` (firepromoter, njpw_story1, theme_music, voices) | Unity `.assets` packed |
| `alt-sources/human-fall-flat/` | 24 parts, **2,174.0 MB** + `partial/` | packed rar |
| `alt-sources/trauma/game/Trauma Pro Wrestling_Data/` | 62 files, **1,108.4 MB** top (11 parts, 788.8 MB) | Unity packed |
| `assets/2k19-packs/` | 36 parts, **825.6 MB**: entrance-orig.zip 23 parts/541.0 MB; wwe2k19-entrance-pack.tar.gz 8/167.0 MB; wwe2k19-moves-pack.tar.gz 5/117.6 MB | packed, BUT `entrance/entrance-extracted/`, `entrance-full/{mods,pac}`, `moves/moves-extracted/` also exist — may already be unpacked copies (**UNVERIFIED** whether complete duplicates) |
| `2k26-raw/extracted/fg04/` | 31 files, **686.6 MB** (29 exe parts, 676.1 MB) + `2k26/bakedfile02.cak` 5.05 MB, `bakedfile50.cak` | packed retail binary — inventory only |
| `assets/retargeted-2k26rig/` | 204 files, **382.5 MB** (194 parts of 2.00 MB) + `renders/` | packed GLBs, unwired |
| `alt-sources/wrestling-empire/.../Wrestling Empire_Data/` | 88 files, 253.9 MB top | Unity packed |
| `alt-sources/gang-beasts/.../Gang Beasts_Data/` | 13 files, 130.2 MB top | Unity packed |
| `imports/incoming/` | `2k moves 2k28.zip` **72.78 MB**, `modly-main.zip` 23.32 MB, Steel_Steps.zip 0.09 MB | packed, unwired |
| root `*.zip` | 13 files, **56.94 MB** (god-mode-os 18.73, harness-main 9.09, palmier-pro 8.84, sca 5.85, Action Adventure Pack 2.94, BlenderGoodies 0.63, rig_tools 0.07…) | mostly tools, not retail |
| `alt-sources/wwe2k22/` | bf00/{Animation,Arena,Belts,Characters,Havok,MoveData,Props,Roster}, bf01/{Belts,Characters}, bf02/{Characters}; listings 36.53 MB JSON | extracted retail tree, depth/size **UNVERIFIED** here; README says 5.7 GB |
| `alt-sources/wwe2k19/essential/.../` | `WWE 2K19/{movies,pac}` + `mods/WWE 2K19 Unpacked Arena Graphics` | extracted subset; README says 2.7 GB, depth **UNVERIFIED** |
| `alt-sources/red-faction-guerrilla/extracted/` | 10 dirs (anims, cloth_sim, chunks…) + rfg.exe 24.01 MB | extracted; README 199 MB total |
| `alt-sources/toribash/Toribash-5.76/app/` | 23 files 14.9 MB top + custom/data/replay | install; README 395 MB total |
| `assets/reference/wwe2k26/bf56/bf57/bf90-videos/Movies/` | Arena/Entrance/MyCareer/titantron subdirs | retail movies, contents **UNVERIFIED** (not walked) |
| `drive-archive/` | video-pipe backup 50 files 81.7 MB; google-ai-studio 33 files 55.3 MB | backups, not retail |

`alt-sources/README.md` (repo's own inventory, spot-verified above):
**~27.5 GB total** — wwe2k22 5.7 GB, overgrowth 8.1 GB, firepro 5.1 GB,
wwe2k19 2.7 GB, gang-beasts 1.3 GB, trauma 1.2 GB, human-fall-flat 2.3 GB,
wrestling-empire 410 MB, toribash 395 MB, red-faction 199 MB. Pieces are
99,000,000-byte `.partNNN`; `MANIFEST.tsv` (4.63 MB) + `reassemble.py/.sh`
in that folder rebuild originals with SHA-256 check.

## Extraction + wiring queue (gameplay value first)

### P1 — Moves / clips
1. `imports/incoming/2k moves 2k28.zip` (72.78 MB) — unpack, inventory clips,
   wire any not already in `assets/moves/clips/`. Smallest effort, direct moves.
2. `assets/moves/2k26/clips-animit-retargeted/` (≥1,000 clips, ≥155.1 MB,
   0 refs) — already extracted and retargeted; wire via manifest/role-map
   like clips-animit. No unpacking needed, pure wiring.
3. True counts for `clips-animit/` + `clips/` past the 1,000 cap (tree walk
   or manifest files inside), then wire the unlisted tail. Both ≥871 MB
   combined in capped listings alone.
4. `assets/2k19-packs/wwe2k19-moves-pack.tar.gz` (117.6 MB) — first diff
   against existing `2k19-packs/moves/moves-extracted/`; unpack only the gap.
5. `assets/moves/aki-n64-five/` (14.36 MB move library, 0 refs),
   `def-jam/motion/`, `urban-reign/anim-banks/` — index-first wiring;
   contents depth UNVERIFIED.

### P2 — Wrestler models
6. `assets/models/2k26/` 238 dirs vs 421 refs and `assets/models/2k19/`
   44 dirs vs 111 refs — attire-level wiring sweep: list every GLB per
   wrestler (sample: cm_punk 15 GLB/140.98 MB, edge 24 GLB/246.05 MB),
   wire the un-named attires into roster/attire picker. This is the bulk
   of the repo and it is already extracted.
7. `assets/retargeted-2k26rig/` (382.5 MB in 194 parts, 0 refs) — reassemble
   GLBs, wire as rig-ready roster bodies.
8. `alt-sources/wwe2k22/` bf00–bf02 Characters/Belts/Props (README 5.7 GB)
   vs `assets/models/2k22/` only 9 refs — extract/wire characters not yet
   converted. Depth UNVERIFIED, walk bf00/Characters first.
9. Model years wk1/wk2/koc2/vpw2/wmxix/2k20/2k23/2k24/2k25 — small dir
   counts, 1–21 refs each; finish wiring what's extracted before new pulls.

### P3 — Arenas
10. `assets/models/2k26/arena/` (46 GLB, 132.79 MB) +
    `reference/wwe2k26/glb/arena/` (59 GLB, 61.43 MB) +
    `reference/wwe2k19/glb/arenas/` (8 GLB, 39.52 MB) — arena-select wiring
    sweep, same pattern as P2.6.
11. `alt-sources/wwe2k19/essential/.../mods/WWE 2K19 Unpacked Arena Graphics`
    + `WWE 2K19/pac` — arena graphics not yet in game (depth UNVERIFIED).
12. `2k26-raw/extracted/2k26/arena-defs/` 33 `.jsfb` + defjam six-sided ring
    (4.55 MB) — definitions/ring wiring.

### P4 — Entrances, audio, video, creation
13. 2K19 entrance packs (541.0 + 167.0 MB packed) — diff vs
    `entrance-extracted/` + `entrance-full/` first; wire entrance motions.
14. `assets/audio/` 412.3 MB + `audio/2k26/` 123 themes 70.7 MB vs 4 refs —
    theme/sfx wiring sweep.
15. `bf56/bf57/bf90-videos/Movies/` — walk contents (UNVERIFIED), wire
    titantron/entrance movies; `assets/tron/` currently 2 files.
16. `assets/creation/` 736 GLB parts vs 38 refs — creation-suite wiring
    (dynamic-load undercount possible; verify in game before queueing work).

### P5 — Whole retail installs (biggest, lowest wiring-per-GB)
17. Fire Pro (5.1 GB), Wrestling Empire (410 MB), TRAUMA (1.2 GB),
    Gang Beasts (1.3 GB), Toribash (395 MB) — Unity/install trees, 0 path
    refs; value is moves/creation systems study + asset pulls, in that order.
18. Overgrowth (8.1 GB zip) + Human Fall Flat (2.3 GB rar) + Red Faction
    extracted (199 MB) — physics/combat reference pulls only.
19. Root tool zips (56.94 MB) + `drive-archive/` (137 MB) — no gameplay
    value; leave packed.
20. `2k26-raw/extracted/fg04/` exe parts (676.1 MB) — inventory only;
    extracted 2K26 content already lives in models/moves/reference above.

## Unverified / not done
- Repo total size (boss 150–160 GB) — no size from connector search.
- Full byte totals: `models/2k26`, `models/2k19`, other model years,
  `alt-sources/wwe2k22` + `wwe2k19` depth, `bf*-videos/Movies` contents,
  def-jam/urban-reign/aki subdir contents.
- Whether `2k19-packs` extracted subdirs duplicate the packed archives.
- Deep archive census (search_code blind to binaries; only listed folders counted).
- On-screen load/play proof for any "wired" path — grep only.
