# Tekken 8 Mod → GLB Conversion Pipeline

How to turn a Tekken 8 mod (`.pak`/`.utoc`/`.ucas` IoStore trio) into a
textured, rigged GLB for Bannon. Proven 2026-11-21 on the T3 Yoshimitsu
ninja mod (fertexhid / Carlos Suzara) for Trap Shinobi. No tool in this
chain was written from scratch — every step uses the modding community's
own tooling, plus two small repair scripts for gaps the tools leave.

## Why this pipeline exists

Tekken 8 mods are Unreal Engine 5.2 IoStore packages. The usual extractors
fail on them:

- **umodel** (stock and the community's Tekken 8 build) cannot read UE 5.2
  Zen packages: its IoStore reader is UE 4.27-era (TOC version ≤ 3, no
  perfect-hash support) and its package loader only knows the old
  (Initial) Zen container-header format. Mods cooked with UE 5.2 use the
  OptionalSegmentPackages format, so umodel fails with
  `bad allocation size -1050411008` even after patching the TOC reader.
  (Patches for the TOC reader, a Linux `GetFileSize64` bug, and the `-8`
  legacy summary are kept in the lane workdir but are not needed here.)
- **retoc** (`trumank/retoc`) unpacks the IoStore container fine
  (Oodle decompression works) but its `to-legacy` conversion fails on
  every asset — it needs the game's ScriptObjects global container, which
  only exists in a Tekken 8 install.
- **FModel/CUE4Parse** cannot load the Zen packages directly either
  (same missing-script-objects problem: `Could not load standard asset`).

The working route converts Zen → legacy `.uasset`/`.uexp` first, repairs
the class references the converter cannot resolve, then lets CUE4Parse
export the GLB.

## The pipeline

```
mod .rar/.zip
  → 7z extract                       (IoStore trio: .pak stub + .utoc + .ucas)
  → retoc unpack                     (optional; confirms contents, 38 files)
  → ZenTools ExtractPackages         (Zen → legacy .uasset + .uexp pairs)
  → fix_classes.py                   (repair blank class imports)
  → CUE4Parse.CLI --mesh-format Gltf2 --texture-format Png
                                     (GLBs + texture PNGs)
  → Blender                          (bind textures, assemble parts, render, export GLB)
```

### 1. Extract the archive

`7z x <mod>.rar` — the mod is one IoStore trio (`.pak` stub, `.utoc`,
`.ucas`). Tekken 8 mods are IoStore, not legacy `.pak`.

### 2. Zen → legacy (ZenTools)

`ZenTools.exe ExtractPackages <container-dir> <out-dir>`

Use the **LongerWarrior/ZenTools** fork, release `1.06UE5.1-5.2`
(Archengius/ZenTools is deprecated). It is a .NET self-contained binary;
on Linux it runs under Wine. It writes every package as a legacy
`.uasset` + `.uexp` pair (magic `0x9E2A83C1`, legacy version `-8`,
unversioned properties). This is the step retoc's `to-legacy` cannot do.

### 3. Repair blank class imports (fix_classes.py)

ZenTools cannot resolve script classes (SkeletalMesh, Texture2D,
MaterialInstanceConstant live in the game's global ScriptObjects
container, not in the mod), so it writes BLANK (all-None) imports for
them. Every export's ClassIndex then points at a blank import, and
exporters see class `None` and export nothing.

`fix_classes.py <file.uasset> <ClassName>` repairs this: it appends
`/Script/Engine`, `Class`, `<ClassName>` to the file's name map, points
the export's class import at them, and shifts every header offset after
the name map (NameCount, SoftObjectPathsOffset, ExportOffset,
ImportOffset, DependsOffset, AssetRegistryDataOffset,
BulkDataStartOffset, PreloadDependencyOffset, DataResourceOffset,
TotalHeaderSize, and the export's SerialOffset). The `.uexp` is untouched
— bulk-data offsets are relative to BulkDataStartOffset, so growing the
`.uasset` header does not invalidate it. The script is idempotent.

How to pick the class: read the file's name map and import table.
Skeletal meshes have bone names in the map; textures are named `*_D`,
`*_N`, `*_RMA`, `*_OBD`, `*_TSE`; material instances are `MI_*`.
Tekken-specific prefabs (IP/CI/BI/BCI/CS) are not needed for the GLB —
leave them blank.

Caveat: the script assumes the UE 5.2 summary shape (1 generation, empty
EngineVersion branches, zero compressed chunks / additional packages /
chunk IDs). Its asserts catch deviations — fix one file, verify, then batch.

### 4. Export GLB + textures (CUE4Parse.CLI)

CUE4Parse.CLI 0.2.0 (joric/CUE4Parse.CLI, CUE4Parse 1.2.2.0), .NET
self-contained, runs under Wine. Needs the Tekken 8 mappings
(`Mappings.usmap`, from CDDTreborn/Tekken-8-Resources) and three DLLs
placed by hand in Wine's temp dir (`C:\users\root\Temp`) because the
sandbox proxy blocks the CLI's runtime downloads:

- `oodle-data-shared.dll` (WorkingRobot/OodleUE release
  `clang-cl-x64-release.zip`) — CUE4Parse 1.2.2 wants the NEW name;
  `oo2core_9_win64.dll` is ignored.
- `zlib-ng2.dll` (NotOfficer/Zlib-ng.NET 1.0.0, gunzipped from
  `zlib-ng2.dll.gz`).
- `Detex.dll` — the CLI extracts this one itself (embedded resource).

```
cue4parse.exe -i <zentools-out> -g GAME_UE5_2 -m Mappings.usmap \
  -p "*yos3_*.uasset" -o <out> --mesh-format Gltf2 \
  --texture-format Png --export-materials -y
```

Wildcard patterns match the full asset path, so they need a leading `*`
(`*MI_*.uasset`, not `MI_*.uasset`).

**Textures do not bind automatically.** The material instances' parent
Material is a game asset (blank import), so CUE4Parse cannot resolve
texture parameters and the GLBs come out with named but untextured
materials. Export the textures separately (same command, texture
patterns) and bind them in Blender — the mapping is in each material
instance's import table (each `MI_*` references its part's 5 textures).

### 5. Bind textures + assemble (Blender)

Texture roles (Tekken 8 character convention, 5 per body part):

| Suffix | Role | glTF use |
| ------ | ---- | -------- |
| `_D`   | Diffuse / base color | Base Color (sRGB) |
| `_N`   | Tangent-space normal | Normal (Non-Color) |
| `_RMA` | R=Roughness, G=Metalness, B=AO | Swizzle to ORM: R=AO, G=Rough, B=Metal (Non-Color) |
| `_TSE` | Emissive mask in the RED channel (green = none, orange = glow) | Emissive (bake mask × glow color) |
| `_OBD` | Near-uniform red detail map | Skipped in v1 (subtle micro-detail) |

Material → texture set: `MI_*_Head` → Head, `MI_*_Body` → Body,
`MI_*_Arms` → Arms, `MI_*_Legs` → Legs, `MI_*_Swords` → **Arms**
(the katana's UVs live in the Arms atlas).

Mesh roles (Yoshimitsu mod; other mods vary): `*_MSL` = body mesh,
`*_PRP` = props mesh (shares the skeleton — assemble onto one armature),
`*_KAT` = katana. CUE4Parse exports in meters (no ×100 scale fix needed,
unlike umodel's cm-scale GLTF).

Render front + back with Cycles and look-check against the mod's preview
images before landing. Never ship an untextured or unassembled model.

## Dead ends (do not retry)

- **Ninja For Everyone (ESNOL)**: the 25 KB archive holds only 21 tiny
  `.pak`/`.utoc`/`.ucas` trios, each referencing Raven's in-game ninja
  model by Item Prefab — no model data in the file. Cannot produce a GLB
  without the game's own `.pak` files. Recorded, not faked.
- **umodel on mod files** (stock or T8 build): fails at the TOC stage
  (v5 perfect hash) and, with a v3 shim, at package load (UE 5.2
  OptionalSegmentPackages). It works on the game's files (old Zen
  format), not on community-cooked mods.
- **retoc to-legacy**: fails silently on all assets (needs ScriptObjects).
- **CUE4Parse on Zen packages**: `Could not load standard asset` (same
  root cause). It works on the ZenTools legacy output after the class fix.

## Tool inventory (lane workdir `bannon-tekken-convert/tools/`)

- `7z/7zz` — 7-Zip static binary (7z2301).
- `retoc` — trumank/retoc 0.1.5 + `liboo2corelinux64.so.9` (Oodle 2.9.10).
- `zentools/ZenTools.exe` — LongerWarrior/ZenTools 1.06UE5.1-5.2.
- `cue4parse-cli/bin/cue4parse.exe` — joric/CUE4Parse.CLI 0.2.0.
- `Mappings.usmap` — Tekken 8 mappings (CDDTreborn/Tekken-8-Resources).
- `wine-t8/` + `wine-root/` — Wine 9.0 extracted tree (no apt install;
  the dpkg lock was held by a system replay) + T8 umodel build.
- `UEViewer/` — patched umodel source + binary (TOC v5, GetFileSize64
  fix, `-8` summary/import/export support; loads packages but cannot
  parse UE 5.2 unversioned skeletal-mesh properties).
- `fix_classes.py` — the class-repair script (lives in the workdir root).
