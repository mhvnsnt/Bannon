# Bannon 2K19 arena PAC texture hunt — findings

Date: 2026-11-22. Head checked: `mhvnsnt/Bannon` @ `eb352e4`, `mhvnsnt/western-heart` @ `4011ca6`.
Method: GitHub read tool (`get_file_contents` directory listings + `search_code`) on both repos,
`browser.search` / `browser.open` for the public pack, and byte-level parsing of local GLB copies
in `~/workspace/bannon-actual-arenas/`.

## Verdict (short)

- **No `.pac` and no `.dds` bytes are committed in either repo.** `search_code`
  `extension:pac` / `extension:dds` returns **0 hits in both** `mhvnsnt/Bannon` and
  `mhvnsnt/western-heart`, and the Contents-API listings of every relevant directory
  contain no `.pac`/`.dds` file. (Caveat: GitHub code search does not index binary
  files, so the 0-hit searches are supporting evidence only; the directory listings
  are the authority for the directories listed below.)
- **But for the 8 converted GLBs, no download is needed.** Bannon already ships the
  converted textures **and** the per-mesh map:
  `assets/reference/wwe2k19/textures/` — **102 PNGs + `texmap.json`** (11,253,848 bytes total).
  Every one of the 775 texmap keys matches a real mesh name in the 8 GLBs (verified by
  parsing the GLBs; 0 orphan keys). The 8 GLBs themselves embed **0 images / 0 textures**.
- **The raw DDS bytes and the other 155 PACs live nowhere in hand.** Their only known
  location is the Oracle VM where the A1 lane unpacked them
  (`essential/Modding Militia - WWE 2K19 Essential Pack/WWE 2K19/pac/arena/…`,
  unpack dirs `/tmp/tex-test/unpack` + `/tmp/tex-test/dds` per the tool docstrings).
  Re-acquiring them means re-downloading the Essential Pack (see §2) or recovering
  the VM copy.
- **The hosted build `http://132.145.194.139/bannon/` could NOT be checked from here:**
  `browser.open` was refused by policy ("Domain 132.145.194.139 is blocked by policy").
  A live-browser agent must verify whether any PAC/DDS/texture files are served there.
  Do not treat this as "not there" — it is unverified.

## 1. Where the PAC / DDS bytes are (not)

### mhvnsnt/Bannon @ eb352e4

| Path | Contents (verified by Contents-API listing) |
|---|---|
| `assets/reference/wwe2k19/arenas/` | 5 files only: `ARENA_INDEX.md` (28,554 B), `arena-index.json` (302,269 B, sha `d1951bc5…`), `arena-xref.json`, `arenaInfo.json`, `locator-names.json` + `renders/` (8 PNGs). **No PACs, no DDS.** |
| `assets/reference/wwe2k19/glb/arenas/` | 8 GLBs (~40 MB) + 8 `.stats.json` + `README.md` ("Geometry only… No textures yet (DDS/TextureLibrary textures are indexed in `../arenas/arena-index.json` but not embedded — follow-up work)"). GLBs verified: **0 embedded images/textures** in all 8 (incl. `arledapron05.glb`, 58,116 B, 4 meshes / 4 materials / 0 images). |
| `assets/reference/wwe2k19/textures/` | **102 PNGs + `texmap.json`** — see §3. This is the converted texture payload. |
| `assets/reference/wwe2k19/` (root) | `FILES-SHA256.txt`, `INDEX.csv`, `PULL.md`, `README.md`, `SOURCE-SHA256.txt`, `WWE2K19-BLOCKED.md`, `batch1.txt`, `batch2-arena.txt`, `arenas/`, `extracted/` (`ch/`, `edit/` only — character/edit trees, not arena textures), `glb/`, `textures/`. No `pac/` dir. |
| `docs/verify-program/lanes/arenas-a1/` | Lane workdir: `A1_2K19_ARENAS.md`, `gen_arena_index.py`, `gen_arena_jsons.py`, `index_arenas.py`, **`merge_yobj_glb.py` (9,656 B)**, `yobj_fixed.py` (16,309 B, the face-fix converter), `vm-arena-list.txt`, `pr_body.txt`, `push_cmd.json`, `api_push.py`, `validate_glb.py`, `render_arena_glb.py`, `bannon-docs/`, `out/`. **No YOBJs, no DDS, no PACs.** |
| `tools/wwe2k19/` | `harvest_texmap3.py`, `convert_tex.py` (the texture tools — see §3). No data files. |
| `tools/yobj2glb/yobj_to_gltf.py` | Converter; docstring: "Known v1 limits: no textures are embedded". Materials carry only `yobj_material` extras (see §3). |

References to PAC paths in the repo are **VM paths, not repo files**: e.g.
`docs/research/vm-sweep-2026-11-21/alt-sources-push/wwe2k19/all-files.tsv` lists
`essential/Modding Militia - WWE 2K19 Essential Pack/WWE 2K19/pac/arena/stadium/arstadium00029.pac`
(7,757,824 B) — a file list of the Oracle VM, not files in the repo.

### mhvnsnt/western-heart @ 4011ca6

| Path | Contents |
|---|---|
| `tools/wwe/` | `README.md`, `catalog_yanm.py`, `install.sh`, `oodle_krk.py`, **`pac_unpack.py` (21,663 B)**, `yanm.py`, `yobj.py` (10,691 B), `yobj_to_gltf.py` (10,942 B), `yuke_bpe.py`, `docs/`, `samples/` (`ch10002.glb`, `yanm-catalog-moves-summary.json` only). |
| `merge_yobj_glb.py` | **NOT here — 0 hits.** Correction to the task premise: it lives in **Bannon**, `docs/verify-program/lanes/arenas-a1/merge_yobj_glb.py`. Likewise `yobj_material` has 0 hits in western-heart. |
| `.pac` / `.dds` / `texmap` | 0 hits each in western-heart. No PACs, no DDS, no texture map. |

### What `arena-index.json` actually records (per PAC, 173 PACs)

Example `arstadium00029.pac`: 75 files, 23,797,769 B unpacked, 57 YOBJs, 18 `.bin`,
`dds_names: []` (no standalone DDS), `lib_blobs: 1`, **`lib_names`: 118 DDS names**
inside the single TextureLibrary blob — e.g. `Fleet_seat.dds`, `Fleet_roof1.dds`,
`concrete00.dds`, `sta_ground.dds`, `fence_Truss.dds`, `Curtain_01.dds`. The index
records **names only** — no DDS bytes, and no per-mesh assignment.

The 8 GLB PACs, from `arena-index.json`:

| PAC | files | YOBJs | lib DDS names | standalone DDS | lib names with a PNG in `textures/` |
|---|---|---|---|---|---|
| `arstadium00029.pac` | 75 | 57 | 118 | 0 | 20 |
| `arstadium00022.pac` | 76 | 57 | 118 | 0 | 20 |
| `arstadium00011.pac` | 89 | 73 | 127 | 0 | 26 |
| `arentrance00105.pac` | 75 | 58 | 102 | 0 | 36 |
| `arentrance00018.pac` | 126 | 46 | 0 | 62 | 0 |
| `arfloor00062.pac` | 70 | 53 | 103 | 0 | 28 |
| `arceilinglight00007.pac` | 38 | 32 | 69 | 0 | 15 |
| `arledapron05.pac` | 12 | 3 | 0 | 7 | 0 |
| **Total (8 PACs)** | — | **379** | **637** | **69** | **90 distinct stems** |

Whole index: 173 PACs, 7,624 files, 3,889 YOBJs, **1,026 standalone DDS + 119 TextureLibrary
blobs**. Only 102 DDS (as PNGs) were ever converted — the ones the texmap references.
344 of the 8 PACs' lib-DDS stems have **no** PNG (mostly `_p`/`_r`/`_g`/`_n` variants,
`_ao` maps, and lib entries no mesh was mapped to, e.g. `Fleet_seat.dds`,
`concrete00.dds`, `vip_*`). 4 PNG stems (`28_raw02*`) match no lib name verbatim because
their DDS stems contain characters that were sanitized away (`#28_raw'02` → `28_raw02`).

## 2. Is the Modding Militia 2K19 Essential Pack publicly downloadable?

**No direct public download URL for the pack itself was found** (3 web searches,
2026-11-22). What is verified:

- **2KLive Genesis** — public GitHub repo `https://github.com/2KLive/Genesis`
  (12 releases; README fetched 2026-11-22): its Mod Package Manager installs
  "**Modding Militia Essential Arenas** — 60+ arenas — installs in a single click.
  No PAC juggling." This is the current verified public route to the arena PACs:
  download Genesis from its Releases page, run it, install "Modding Militia
  Essential Arenas" in-app. (Genesis 1.07 announcement on Patreon confirms the
  same; Arena Editor itself is Patreon-beta.)
- **moddingmilitia.com** exists as the community site (referenced as the free source
  for arena packs, e.g. a Dec 2024 arena post), but no direct Essential Pack file
  URL could be verified from search results — the one link surfaced was truncated.
  The Modding Militia Discord is the community's help channel.
- **Size, from the repo's own VM record** (`all-files.tsv`, 1,100 `essential/` lines):
  the pack as the A1 lane had it on the Oracle VM totals **2,743,022,380 bytes
  (2.74 GB / 2.55 GiB)** — `WWE 2K19/` subtree 2.36 GB + `mods/` 0.38 GB.
  The **arena subset is 163 PACs = 1,220,872,192 bytes (1.22 GB)** packed;
  unpacked arena total 2.84 GB per the A1 doc. Do **not** download multi-GB files
  on the strength of this note alone — confirm the exact file with the owner first.
- **Do NOT use** the Google Drive result titled "WWE 2K19" (`drive.google.com/drive/folders/17kTnBDk3_tpbDHsLhppmc-1AN63SYbmv`,
  `WWE 2K19 FULL VERSION.zip` 2.1 GB / `LITE VERSION.zip` 660.4 MB): that is an
  unverified full-game share, not the Essential Pack.
- Known gap even inside the pack: marquee aprons **74 (SmackDown), 85 (Raw),
  90 (WM34) have no PACs** in it (A1 PR body) — those need the full game install.

## 3. The material table — what exists and what does not

### No authoritative material-index → texture table exists in either repo

- The GLBs preserve the index only: material name `{shader}_mat{material}`, extras
  `{yobj_shader, yobj_material, yobj_subobject, yobj_part}` (verified in
  `arledapron05.glb`: e.g. material `yPBR_mat3`, extras
  `yobj_shader=yPBR, yobj_material=3, yobj_subobject=1` — note `yobj_material`
  is **not** the subobject index). Nothing in either repo maps that integer to a
  texture name. `yobj_material` has 3 hits in Bannon, all in converter code that
  only copies the number through.
- The **raw ingredients live inside the YOBJ file itself**, per
  `western-heart/tools/wwe/yobj.py` (and Bannon's `tools/yobj2glb/yobj_to_gltf.py`,
  same lineage): each YOBJ carries a `textures[]` name list (0x10-byte names),
  a `shaders[]` table (0x20-byte records: name + u32), and per subobject a shader
  name string (header +0x7C), a `material` u32 (+0x90), and a param block
  (`param_count` +0x94, `param_off` +0x98). **Which table `material` indexes
  (textures[] vs shaders vs the param block) is not stated by any doc or code
  in either repo** — the harvester below never uses it.
- `merge_yobj_glb.py` (Bannon A1 lane) builds materials with **no texture slots**:
  only `baseColorFactor [1,1,1,1]`, `metallicFactor 0.0`, `roughnessFactor 0.9`.

### The usable derived mapping: `assets/reference/wwe2k19/textures/texmap.json`

This **is** the material→texture table in practice — keyed by **GLB mesh name**,
not by material index:

- Top level: `map` (8 keys = the 8 GLBs), plus `generated_from: "texmap3.json (v3 harvest)"`
  and `notes: "map/emissiveMap/normalMap only; _r/_g/_p DDS exist but are not shipped
  (channel layout unverified; loader uses scalar roughness/metalness). Filenames
  lowercased + sanitized."`
- Key format: `{part}_sub{subobject:02d}_{shader}`, e.g. `0000_sub00_yPBR`,
  `032A_sub00_yModelMovie` — **identical to the GLB mesh names**. Verified by parsing
  all 8 local GLB copies: all **775 texmap keys match a real mesh name, 0 orphans**.
- **775 entries**: 736 with PNG maps + **39 `{"procedural": "screen"}`**
  (all `yModelMovie` video-screen subs — no static texture exists).
  Shaders: `yPBR` 605, `yIllumination` 131, `yModelMovie` 39.
  Entry shape: `{"map": "…png", "normalMap": "…_n.png"}` (+ `emissiveMap` for
  `yIllumination`). All 102 referenced PNGs exist in `textures/`; all 102 PNGs
  in the dir are referenced — exact closure.
- Coverage: 866 meshes total across the 8 GLBs; **46 unique mesh names have no
  texmap entry** (worst: `arstadium00011`, 29 unmapped; `arstadium00029` /
  `arstadium00022` / `arledapron05` fully covered). `docs/arenas/ARENA_2K.md`
  states 814/866 mesh objects textured, 94.4% of triangles, the rest on PBR
  fallback ("crumpled beige untextured drape meshes near the stage").
- **Caveat — the map is heuristic, not file ground truth.** It was built by
  `tools/wwe2k19/harvest_texmap3.py` on the Oracle VM (2026-11-20), which picks
  **one base texture per YOBJ part** by fuzzy name-matching (score ≥ 60) between
  the part's object/shader name and that YOBJ's own `y.textures` list, with manual
  overrides (`fence` → `ar_sak0`, `minitron` → `baddblood3_3`,
  `ceil`/`ceiling`/`roof` → `fleet_roof1`), AO exclusion (`*_bc7*`, `*_ao` never
  base color), and a single-candidate fallback. Per-entry scores/methods/weak-lists
  lived in the harvest `report` but were **not committed** — the shipped
  `texmap.json` carries no confidence per entry. Treat assignments as best-effort;
  the known-bad cases (e.g. the black/white striped object on the WM mat,
  `docs/arenas/ARENA_2K.md` "Honest gaps") may be mis-mappings.
- `tools/wwe2k19/convert_tex.py` did the DDS→PNG conversion (proven on the VM
  2026-11-20): Pillow for DXT1/DXT5/DX10-BC1; `texconv.exe` under Wine for
  ATI2/BC5 normal maps and DX10-BC7 AO maps; normal-map Z reconstructed
  (`B = sqrt(1 − X² − Y²)`). DDS lookup was case-insensitive across both the
  lib-extracted dir and the unpack tree (standalone DDS like `LED_frame.dds`).
  The VM source dirs (`/tmp/tex-test/unpack`, `/tmp/tex-test/dds`) are **not**
  in either repo.

## 4. Other real texture sources in hand

| Source | Location | What was verified |
|---|---|---|
| **WMXIX stage textures** | Bannon `assets/stages/wmxix/textures/` | **1,167 images in 19 subdirs** (counted via Contents API, matches the 1,167 claim): `00` 75, `02` 54, `0_0` 63, `0_1` 66, `0_2` 73, `0_3` 69, `1_0` 63, `1_1` 76, `1_2` 76, `1_3` 76, `1_4` 76, `2_0` 109, `2_1` 110, `2_2` 98, `5_0` 2, `5_1` 8, `f01` 4, `kaijo_x8` 55, `ring` 14. These are WrestleMania XIX stage textures — a different game/source from the 2K19 arena PACs, not a substitute for them. |
| **2K26 ring-kit GLBs (embedded textures)** | Local workspace only — `~/workspace/bannon-actual-arenas/glb/` (+ `~/workspace/bannon-stages-textured/textures-2k26/`, 57 files) | Verified by parsing: `2k26_apron01.glb` (2,519,204 B) embeds **3 images** (`apron_01_color` JPG, `apron_01_nrm` PNG, `apron_01_GI_color` JPG); `2k26_led_apron.glb` (118,736 B) embeds **6 images** (`LED_display_color`, `LED_Bulb_01_color`, `LED_Bulb_01_emissive`, `caa_ptn_1_color`, + normals). **0 hits in Bannon repo** for `2k26_apron01` / `textures-2k26` — these are local-workspace only, not committed. 2K26 textures, not 2K19. |
| **TNA Impact TIM PNGs** | Local workspace only — `~/workspace/bannon-rings-6-8/tim/` | **160 PNGs** (prefixes: EG 31, MEXICO1 26, JAPAN1 21, ARMORY1 19, ENGLAND1 17, ORLANDO1 16, VEGAS1 15, FREEDOM1 14, contact 1). **0 hits in Bannon repo** for `ARMORY1_EA_APRON1` — not committed. TNA/PS2 source, not 2K19. |

## Exact next step

- **To texture the 8 GLBs: no download needed.** Write the embed step against what
  is already in Bannon: for each GLB mesh, look up its name in
  `assets/reference/wwe2k19/textures/texmap.json`, attach
  `textures/<map>` as `baseColorTexture`, `<normalMap>` as `normalTexture`,
  `<emissiveMap>` as `emissiveTexture` (per `docs/arenas/ARENA_2K.md` the loader
  already consumes this layout in the `BANNON_ARENA_2K` brick); map the 39
  `procedural:screen` subs to the Bannon procedural screen; leave the 46 unmapped
  mesh names on the flat-PBR fallback (or re-harvest them). Spot-check the
  heuristic assignments visually — scores were not committed.
- **To recover the raw DDS bytes / the other 155 PACs:** re-acquire the Essential
  Pack via **Genesis** (`https://github.com/2KLive/Genesis` → Releases → in-app
  Mod Package Manager → "Modding Militia Essential Arenas", 60+ arenas; full pack
  on the VM was 2.74 GB) or recover the Oracle VM copy
  (`essential/Modding Militia - WWE 2K19 Essential Pack/…`, unpack
  `/tmp/tex-test/unpack`, DDS `/tmp/tex-test/dds`) if that VM still exists —
  then re-run `pac_unpack.py` + `harvest_texmap3.py` + `convert_tex.py`
  (all in-repo). Expect ~1.22 GB packed for the 163 arena PACs / 2.84 GB unpacked.
  Aprons 74/85/90 are not in the pack at all and need the full game install.
- **Still open / needs a live-browser agent:** check `http://132.145.194.139/bannon/`
  for any served PAC/DDS/texture files (policy-blocked from this subagent; not verified).
- **Open question for the owner/lane:** whether `yobj_material` indexes `YOBJ.textures[]`
  — resolving it from one YOBJ + its TextureLibrary blob would turn the heuristic
  texmap into file-ground truth per subobject, and would settle the 46 unmapped
  meshes plus the `Fleet_seat`/`concrete00`-class lib entries that shipped no PNG.
