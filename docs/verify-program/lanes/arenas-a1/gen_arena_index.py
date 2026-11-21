#!/usr/bin/env python3
"""Generate ARENA_INDEX.md (the full 163-PAC index doc for the Bannon PR)
from arena-index.json + arena-xref.json. Run: python3 gen_arena_index.py"""
import json, re, os

LANE = os.path.dirname(os.path.abspath(__file__))
idx = json.load(open(os.path.join(LANE, "arena-index.json")))
xref = json.load(open(os.path.join(LANE, "arena-xref.json")))

def gid(k):
    m = re.search(r"(\d+)", k)
    return int(m.group(1)) if m else -1

def group_of(k):
    for g in ["arstadium", "arentrance", "arfloor", "arapron", "arceilinglight", "arledapron"]:
        if k.startswith(g):
            return g[2:]
    return k

L = []
L.append("# WWE 2K19 Arena PAC Index\n")
L.append("> Source: Modding Militia WWE 2K19 Essential Pack, `pac/arena/` (163 PACs, 1.22 GB packed),")
L.append("> plus `pac/root/misc01_start.pac` + `pac/root/misc04_arena.pac` + 8 `pac/mov/ss_ramp/` voice PACs.")
L.append("> Indexed 2026-11-19 (A1 lane) by unpacking every PAC one at a time on the Oracle VM and recording")
L.append("> its contents. Machine-readable index: `arena-index.json` (same directory as this file).")
L.append("> The arena cross-reference (`arena-xref.json`) maps all 181 `arenaInfo` slots to names and part IDs.")
L.append("> `arenaInfo.json` is the game's own arena table, parsed from `misc04_arena.pac`.")
L.append("")
L.append("## How to read this index\n")
L.append("- **PAC name -> arena slot.** `arentrance#####` = the entrance set for arena slot `#####` (proven by")
L.append("  texture names inside the PACs, e.g. `arentrance00105` contains `WM31_logo` -> WrestleMania 31).")
L.append("  `arfloor#####` / `arapron#####` / `arceilinglight#####` / `arstadium#####` are part IDs referenced")
L.append("  by `arenaInfo#####` (see `arenaInfo.json`, parsed from `misc04_arena.pac`).")
L.append("- **Names.** `[locator]` = from the mod pack's own locator filenames (authoritative). `[texture]` =")
L.append("  from texture names inside the PAC. `[sheet]` = from the community Google Sheet arena list (stale in")
L.append("  places - e.g. it maps slot 15 to WM31, but the locator proves 15 is WrestleMania 34).")
L.append("- **YOBJ** = a geometry part (Yuke's model format). **DDS** = a texture. **TL** = TextureLibrary blob")
L.append("  (a packed texture archive inside the PAC). **EB29** = the PAC has one part the unpacker could not")
L.append("  decompress (zlib truncated stream, part id EB29, same part in all 66 affected PACs - see Known issues).")
L.append("")
L.append("## Totals\n")
tot_packed = sum(v["pac_bytes"] for v in idx.values())
tot_unpacked = sum(v["bytes"] for v in idx.values())
tot_files = sum(v["files"] for v in idx.values())
tot_yobj = sum(v["yobj_count"] for v in idx.values())
tot_dds = sum(len(v["dds_names"]) for v in idx.values())
tot_lib = sum(v["lib_blobs"] for v in idx.values())
L.append(f"- **173 PACs indexed** (163 arena + misc01 + misc04 + 8 ss_ramp): {tot_packed/1e9:.2f} GB packed, "
         f"{tot_unpacked/1e9:.2f} GB unpacked, {tot_files:,} files, {tot_yobj:,} YOBJs, {tot_dds:,} DDS textures "
         f"+ {tot_lib} TextureLibrary blobs.")
L.append("- Arena YOBJ bytes total ~667 MB - a full conversion of all 163 PACs would be ~600+ MB of GLBs,")
L.append("  which is why this PR converts a representative set (8 PACs) and indexes the rest.")
L.append("")
L.append("## Converted to GLB in this PR (8 PACs)\n")
L.append("| PAC | GLB | Meshes | Verts | Tris | Size |")
L.append("|---|---|---|---|---|---|")
conv = [("arstadium00029", "Raw shell (arenaInfo01)", 216, 191917, 162604, 7894348),
        ("arstadium00022", "SmackDown shell (arenaInfo00) - used by 89 arenas", 215, 191917, 162603, 7893124),
        ("arstadium00011", "WrestleMania outdoor bowl (arenaInfo15/105)", 148, 34262, 24557, 1508824),
        ("arentrance00105", "WrestleMania 31 stage (arenaInfo105)", 77, 137236, 83244, 7572192),
        ("arentrance00018", "NXT TakeOver: Arrival stage (arenaInfo18)", 74, 72884, 60852, 3005856),
        ("arfloor00062", "Arena 106 floor", 75, 86123, 78380, 3625064),
        ("arceilinglight00007", "WM31 lighting truss rig (arenaInfo105)", 57, 162168, 116237, 9874120),
        ("arledapron05", "Only LED apron in the pack", 4, 851, 384, 58116)]
for p, note, m, v, t, s in conv:
    L.append(f"| `{p}` | {note} | {m} | {v:,} | {t:,} | {s/1e6:.1f} MB |")
L.append("")
L.append("All 8 GLBs pass index validation (every triangle index in range) and import into Blender 4.0.2.")
L.append("Renders: `renders/` (untextured EEVEE validation renders, 1280x720).")
L.append("Wired arenas: `unreal/Content/Data/Arenas/wwe2k19_{raw,smackdown,wrestlemania34,wrestlemania31}.json`.")
L.append("")
L.append("## arenaInfo cross-reference (181 slots)\n")
L.append("`arenaInfo#####` (from `misc04_arena.pac`, file 0398.bin) is the game's own arena table: each entry")
L.append("names the Stadium / Apron / Floor / CeilingLighting / Barricade / Crowd part IDs for one arena.")
L.append("Full table: `arenaInfo.json`. Name sources: `[locator]` authoritative, `[texture]` from PAC textures,")
L.append("`[sheet]` from the community sheet (may be stale), `unknown` = no name found yet.")
L.append("")
L.append("| Slot | Name | Stadium | Apron | Floor | Ceiling | Barricade | Crowd |")
L.append("|---|---|---|---|---|---|---|---|")
for i in sorted(int(k) for k in xref):
    x = xref[str(i)]
    L.append(f"| {i} | {x['name']} | {x['stadium']} | {x['apron']} | {x['floor']} | {x['ceiling']} | {x['barricade']} | {x['crowd']} |")
L.append("")
for g, title in [("stadium", "Stadium (13 PACs)"), ("entrance", "Entrance (67 PACs)"),
                 ("floor", "Floor (29 PACs)"), ("apron", "Apron (50 PACs)"),
                 ("ceilinglight", "Ceiling light (3 PACs)"), ("ledapron", "LED apron (1 PAC)")]:
    items = sorted([(k, v) for k, v in idx.items() if group_of(k) == g], key=lambda kv: gid(kv[0]))
    L.append(f"## {title}\n")
    L.append("| PAC | Packed | Files | YOBJ | DDS | TL | Notes |")
    L.append("|---|---|---|---|---|---|---|")
    for k, v in items:
        i = gid(k)
        notes = []
        if v["errors"]:
            notes.append("EB29")
        if g == "stadium":
            users = [int(n) for n, x in xref.items() if x["stadium"] == i]
            notes.append(f"{len(users)} arenas" if users else "unused by arenaInfo")
        if g == "entrance" and str(i) in xref:
            notes.append(xref[str(i)]["name"])
        if g == "apron":
            notes.append("has geometry" if v["yobj_count"] > 0 else "texture-only")
        L.append(f"| `{k}` | {v['pac_bytes']/1e6:.1f} MB | {v['files']} | {v['yobj_count']} | {len(v['dds_names'])} | {v['lib_blobs']} | {'; '.join(notes)} |")
    L.append("")
L.append("## Coverage gaps (arenaInfo wants a part the pack does not have)\n")
L.append("- **Stadiums missing (20 IDs):** 0, 3, 9, 12, 14, 17, 20, 23, 25, 26, 27, 30, 32, 38, 39, 41, 42, 44, 45, 46.")
L.append("  Stadium PACs 13/16/18/19 exist but are referenced by NO arenaInfo entry.")
L.append("- **Aprons missing (55 IDs):** 0-3, 5, 6, 8, 10, 13, 15, 16, 27, 32, 35, 36, 53, 58, 59, 64, 66-73,")
L.append("  74-75, 78-79, 81-104. This includes the three marquee aprons: **74 (SmackDown), 85 (Raw), 90 (WM34)**.")
L.append("  Every apron PAC in the pack IS referenced by some arena.")
L.append("- **Floors missing (3 IDs):** 0, 16, 57. Floor coverage is otherwise complete (59-87 all present).")
L.append("- **Ceiling lighting missing (14 IDs):** 0-3, 5, 8, 10, 12-15, 19-21 (incl. 21 = WM34). Ceiling 9 exists but is unreferenced.")
L.append("- **Titantron / Minitron / Wall / Header:** -1 in every arenaInfo entry - those parts live in the")
L.append("  entrance PACs, not as separate part PACs.")
L.append("")
L.append("## The smaller arena pack (superset caveat - RESOLVED)\n")
L.append("The steam-alt lane deleted a smaller 2K19 arena pack on an unproven superset assumption. Proven")
L.append("2026-11-19 by parsing the deleted pack's zip central directory via HTTP range request (883 files,")
L.append("843 PACs): **every real game file in the small pack is also in the Essential Pack** - the arena PAC")
L.append("sets are identical (163 = 163). The only files unique to the small pack are 486 modder-organized")
L.append("unpacked menu graphics under `mods/WWE 2K19 Unpacked Arena Graphics/` (locator/nameplate/replay PACs),")
L.append("not game-install files; they are re-downloadable from archive.org if wanted. Their filenames were")
L.append("harvested for the arena name mapping above. No arena PAC was lost by the deletion.")
L.append("")
L.append("## Known issues\n")
L.append("- **EB29 zlib errors (66 PACs):** one part per affected PAC fails to decompress (`zlib decompress")
L.append("  failed: Error -5 ... incomplete or truncated stream`, part id EB29). Systematic unpacker edge - the")
L.append("  part's zlib stream appears truncated in the source PAC. Non-blocking: the other parts unpack fine,")
L.append("  and all 8 converted GLBs validate. Worth one follow-up probe (is EB29 a real part or padding?).")
L.append("- **Aprons are mostly texture-only:** 36 of 50 apron PACs contain no geometry (a C351 flag file + a")
L.append("  TextureLibrary with apron_01/02 + normal/pattern maps). Only 14 aprons have YOBJ geometry.")
L.append("- **Textures are not in the GLBs yet:** DDS/TextureLibrary textures are indexed but not embedded;")
L.append("  the GLBs are untextured geometry. Texture embedding (DDS -> PNG/KTX2 -> glTF) is follow-up work.")
L.append("- **Face-format fix:** arena YOBJs use a multi-segment tri-strip header chain the original")
L.append("  `yobj.py` did not decode (it dropped up to 44% of faces and produced out-of-range indices).")
L.append("  The fix is in `yobj_fixed.py` in the A1 lane dir; it belongs in western-heart `tools/wwe/` next.")
L.append("")
L.append("## What remains\n")
L.append("1. Convert the remaining 155 PACs (batch job on the VM; ~600 MB of GLBs - consider splitting the")
L.append("   PR or using Git LFS / releases for the bulk).")
L.append("2. Embed textures (DDS -> PNG/KTX2) into the GLBs.")
L.append("3. Wire more arenas from the cross-reference (next best: arena 106 - Stadium 22 + Apron 33 + Floor 62,")
L.append("   all three PACs present; arena 161/162 - Stadiums 6/5 + Floors 86/87).")
L.append("4. Push the `yobj.py` face fix + `merge_yobj_glb.py` + `index_arenas.py` to western-heart `tools/wwe/`.")
L.append("5. Probe the EB29 unpacker edge (66 PACs, one part each).")
L.append("6. Source the missing marquee aprons (74/85/90) + stadiums from the full game install or another pack.")
L.append("")

open(os.path.join(LANE, "out", "ARENA_INDEX.md"), "w").write("\n".join(L))
print("wrote out/ARENA_INDEX.md:", len(L), "lines")
