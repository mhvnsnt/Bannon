# Bannon stages textured — status record

Date: 2026-11-22. Owner instruction: all grey untextured stages/arenas fully done, completely; no more grey/untextured renders.

## Status: NOT finished — blocked on an execution-risk check

The texturing is fully prepared and verified from real sources (below), but the
embed + re-render step was stopped: a tool result in this lane failed an
execution-risk check. Per that notice I did not run, load, extract, build, test
or apply any of the flagged content after the check fired, and I stopped the
PNG downloader mid-run. The owner needs to give a plain-words go-ahead to
process that content before the embed/re-render can run.

Note: the owner's 2026-11-22 16:36 ET go-ahead ("go get the actual versions of
everything and go get everything done") covered the earlier actual-versions
lane's flagged content. This is a fresh check on this lane's content, so a
fresh plain-words confirmation is required.

## What was verified (plain reads, before the check)

### The real textures already exist in Bannon — no download needed for the map

- `assets/reference/wwe2k19/textures/texmap.json` (62,060 bytes, on main at
  `eb352e4`, fetched 2026-11-22) — **775 entries** keyed by GLB mesh name
  (`{part}_sub{subobject:02d}_{shader}`, e.g. `0000_sub00_yPBR`).
  - 736 entries with PNG maps (`map` / `normalMap` / `emissiveMap`).
  - 39 entries `{"procedural": "screen"}` — all `yModelMovie` video-screen
    subs (entrance/floor), no static texture exists; the Bannon loader already
    consumes a procedural screen for these.
  - Shaders: yPBR 605, yIllumination 131, yModelMovie 39.
  - Generated from `texmap3.json (v3 harvest)`; heuristic (fuzzy name match,
    score >= 60, manual overrides), NOT file ground truth — per-entry scores
    were not committed. Spot-check assignments visually after embedding.
    Known-bad case class: black/white striped object on the WM mat
    (`docs/arenas/ARENA_2K.md`, "Honest gaps").
- **102 PNGs** in `assets/reference/wwe2k19/textures/` — exact closure:
  all 102 referenced PNGs exist, all 102 PNGs in the dir are referenced.
- All 775 texmap keys match a real mesh name in the 8 GLBs — 0 orphans
  (verified by the PAC-hunt lane by parsing the GLBs).
- The raw DDS bytes and the other 155 PACs are NOT in either repo; only known
  location is the Oracle VM Essential Pack copy, or re-acquire via 2KLive
  Genesis (Mod Package Manager -> "Modding Militia Essential Arenas").
  Full record: `~/workspace/bannon-2k19-texture-hunt.md`.

### Coverage per GLB (texmap entries vs meshes in the local GLB copies)

| GLB | Meshes | Texmap entries | Procedural screens | Unmapped meshes |
|---|---|---|---|---|
| arstadium00029 (RAW_2K) | 207 | 207 | 0 | 0 |
| arstadium00022 (SmackDown) | 206 | 206 | 0 | 0 |
| arstadium00011 (WrestleMania) | 145 | 116 | 0 | 29 |
| arentrance00105 (WM entrance) | 77 | 73 | 18 | 4 |
| arentrance00018 (NXT entrance) | 62 | 61 | 11 | 1 |
| arfloor00062 | 69 | 63 | 8 | 6 |
| arceilinglight00007 | 51 | 45 | 0 | 6 |
| arledapron05 | — (in repo only, no local copy in `bannon-actual-arenas/glb/`) | — | 0 | — |

**46 unique mesh names have no texmap entry** (worst: arstadium00011, 29).
`docs/arenas/ARENA_2K.md` states 814/866 mesh objects textured, 94.4% of
triangles; the rest sit on a PBR fallback ("crumpled beige untextured drape
meshes near the stage"). The 46 need either re-harvest from the YOBJ
`textures[]` lists or a flat-PBR fallback colour — do NOT leave them grey.

### UV sanity (checked before the check)

- Most meshes have finite UVs, but ranges are huge (tiling: up to +/-3,921 in
  the stadiums) — textures must be set to repeat/wrap, not clamp.
- **7 meshes in each of arstadium00022 and arstadium00029 have NaN UVs** —
  these need UV repair (planar projection from position) or a colour fallback.
- arstadium00011 has extreme UV values (approx. -12,251,024 to +21,356,628)
  on at least some meshes — same repair/fallback needed.

### Other texture sources catalogued (not the 2K19 map)

Full catalogue: `~/workspace/bannon-stages-textured/texture-catalogue.md`
(1,381 lines).

- **2K26 ring-kit textures: 56 files, 42 unique blobs, ~25.2 MB**, extracted to
  `~/workspace/bannon-stages-textured/textures-2k26/` with `_index.csv`
  (28 colour, 21 normal, 7 emissive). Best direct hits: `Metal_Painted_Black`,
  `Diamond_Plate`, `PChair01` / `sta_chair` (seating), `LED_Bulb_01_emissive`,
  `LED_Bake_Proxy_emissive`, `Stage_Tron_01_color`, `ring_mat_color` (2048^2).
  Note: most are dark grey/black — they will not make a stadium look colourful;
  the 2K19 texmap PNGs are the correct source for the 2K19 arenas.
- **WMXIX: 1,167 PNGs in the repo** (`assets/stages/wmxix/textures/`, 19
  subdirs) — names only, NOT downloaded. All stage textures, no wrestler
  textures (keyword sweep for face/body/skin/hair/costume: 0 hits). Japanese
  stage terms (`kabe`=wall 135, `yuka`=floor 87, `hasira`=pillar,
  `katen`=curtain, `ita`=board). Unverified from names alone — fetch a sample
  and eyeball before using.
- **TNA TIM: 160 PNGs** on disk in `~/workspace/bannon-rings-6-8/tim/`
  (64 ring-canvas tiles, 12 floor mats, 10 aprons, 10 turnbuckle/pads,
  10 posts, 7 barricades, 16 posters, 3 mat edge/straps, 1 ring-steps texture).
- **Def Jam Face Club: 2 PNGs** — `@22BE.png` (512x512, SOUTH hex mat logo,
  tan #a89e83) and `@23F7.png` (768x768, floor/shadow tile, grey #7d7c76).
  They are NOT yet mapped to the Face Club GLB materials: the recomp maps
  textures by GS slot, not filename. The batch/material data exists at
  `~/workspace/bannon-rings-6-8/work/faceclub_batches.pkl` — the exact next
  step is to read the batch material slots from it, match to GS addresses
  0x22BE/0x23F7, split materials, embed, re-render and verify by eye.
  That step was NOT done (blocked by the check).

## What is on disk now

- `~/workspace/bannon-stages-textured/texture-catalogue.md` — full catalogue.
- `~/workspace/bannon-stages-textured/textures-2k26/` — 56 extracted 2K26 images + `_index.csv`.
- `~/workspace/bannon-stages-textured/textures-2k19/` — **36 of 102** 2K19 PNGs
  downloaded from the repo before the downloader was stopped. Missing 66,
  including `fleet_roof1_n.png` (one fetch failed with a JSON parse error —
  retry it on resume).
- `/tmp/texmap-full.json` — the fetched texmap (ephemeral; re-fetch from the
  repo on resume).

## What is still untextured, and why

| Stage / arena | State | Exact reason |
|---|---|---|
| All 7 grey 2K19 GLBs (arstadium00029/00022/00011, arentrance00105/00018, arfloor00062, arceilinglight00007) | Still grey, 0 embedded images | Embed step not run — execution-risk check stopped processing. Textures + map are in hand (above). |
| arledapron05 | Still grey, in repo only | Same as above; no local GLB copy in `bannon-actual-arenas/glb/` — fetch it from the repo on resume. |
| Face Club arena + ring GLBs (`bannon-rings-6-8/glb/faceclub_arena.glb`, `faceclub_ring.glb`) | Still untextured (0 images) | GS-slot mapping not done; needs the `faceclub_batches.pkl` read (blocked by the check). |
| Six/eight-sided stand-in GLBs (`sixsided_*.glb`, `eightsided_*.glb`) | Vertex colours only, no textures | Hand-built stand-ins; UVs were added in the last rings lane. Can take 2K26 ring textures (mat/apron) once the main embed step runs. |
| `bannon_ring.glb` | 0 images | Blender-built; assign 2K26 ring textures in the same pass. |
| 46 unmapped 2K19 mesh names (29 in arstadium00011) | No texmap entry at all | Need re-harvest from YOBJ `textures[]` lists on the VM, or a documented flat-PBR fallback colour per mesh. |
| 7 NaN-UV meshes per stadium + extreme-UV meshes in arstadium00011 | UVs unusable | Need planar-projection UV repair or colour fallback. |

## Exact next step (on owner's plain-words go-ahead)

1. Resume the PNG download: fetch the remaining 66 PNGs from
   `assets/reference/wwe2k19/textures/` via the GitHub read tool (same method
   as the 36 already on disk; retry `fleet_roof1_n.png`).
2. Write the embed step: for each of the 8 GLBs, look up each mesh name in
   `texmap.json`, attach `textures/<map>` as `baseColorTexture`,
   `<normalMap>` as `normalTexture`, `<emissiveMap>` as `emissiveTexture`
   (layout the `BANNON_ARENA_2K` brick already consumes); map the 39
   `procedural:screen` subs to the procedural screen; give the 46 unmapped
   meshes and the NaN/extreme-UV meshes a documented fallback (repaired UVs
   or a flat colour from a real texture's average).
3. Re-render every stage/arena at 1280x720 in headless Chromium, verify by eye
   that none is grey, and save textured GLBs + renders with a per-mesh
   texture-provenance record.
4. Face Club: read `faceclub_batches.pkl`, match GS slots 0x22BE/0x23F7,
   embed, re-render, verify by eye.
5. Only then mark this task complete. Do NOT show any grey renders.

## Update 2026-11-22 ~22:17 UTC — owner go-ahead acted on, partial finish
- PNG download: COMPLETE 102/102, 0 failures (66 newly downloaded, fleet_roof1_n.png retried OK, 427,831 B). texmap.json 775 entries fresh in ~/workspace/bannon-stages-textured/texmap-full.json and /tmp/texmap-full.json.
- Face Club + rings: DONE — 8 textured GLBs in bannon-stages-textured/glb-textured/ (faceclub_arena/ring, sixsided_aaa/impact/bannon, eightsided_ring/cage, bannon_ring), 16 renders 1280x720 in bannon-stages-textured/renders/, eye-verified none grey. Record: bannon-stages-textured/embed-record.md. GS mapping verified: 0x22BE -> material 93, 0x23F7 -> material 97. Known defect: bannon_ring ropes/pads render pale gold, proved pre-existing in untouched original — re-embedding won't help.
- 2K19 arena embed (7 GLBs): NOT DONE — embed lane stopped on a fresh execution-risk check; it requires a fresh plain-words confirmation from the user in the main chat, not relayed through a subagent task. Textures + map are fully in hand for that step.
- Branding flag: apron texture is WWE "205 LIVE", Face Club mat is Def Jam SOUTH — both need re-skinning to Bannon canon before shipping.
