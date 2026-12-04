#!/usr/bin/env python3
"""Build assets/models/2k26/wave3j-index.json for Batch A (8 characters,
14 GLBs) — metrics computed from the landed GLBs, sources from the two
convert lanes' manifests. Run from anywhere; paths are absolute.
"""
import json
import os
import struct

REPO = os.path.expanduser("~/workspace/bannon-wave3h")
MCD_INDEX = os.path.expanduser(
    "~/workspace/bannon-pull-batch-a/convert-mcd/converted/index.json")


def glb_metrics(path):
    """(meshes, verts, tris, joints, height_m) from a GLB's JSON chunk."""
    with open(path, "rb") as f:
        magic, _ver, _total = struct.unpack("<III", f.read(12))
        assert magic == 0x46546C67, "%s is not a GLB" % path
        chunk_len, chunk_type = struct.unpack("<II", f.read(8))
        assert chunk_type == 0x4E4F534A, "%s has no JSON chunk" % path
        gltf = json.loads(f.read(chunk_len))
    mn = [1e9] * 3
    mx = [-1e9] * 3
    verts = tris = 0
    for mesh in gltf.get("meshes", []):
        for prim in mesh["primitives"]:
            pacc = gltf["accessors"][prim["attributes"]["POSITION"]]
            verts += pacc["count"]
            for k in range(3):
                mn[k] = min(mn[k], pacc["min"][k])
                mx[k] = max(mx[k], pacc["max"][k])
            if "indices" in prim:
                tris += gltf["accessors"][prim["indices"]]["count"] // 3
            else:
                tris += pacc["count"] // 3
    joints = len(gltf.get("skins", [{}])[0].get("joints", []))
    return len(gltf.get("meshes", [])), verts, tris, joints, round(mx[1] - mn[1], 3)


# (slug, attire, glb_rel, sources, files, source_label)
# .mcd entries take files/sources from child 1's index; .pac/KoC2 are
# transcribed from child 2's REPORT.md + the extraction layout.
EXTRA = {
    ("x_kid", "xpac_2022"): {
        "sources": ["xpac-2022-2k22"],
        "files": [
            "X PAC 2022/314_X_Pac_2019/314_Default_Attire/Attire_f3 (MDL! 2K22, attire-only)",
            "X PAC 2022/314_X_Pac_2019/314_Default_Attire/Attire_f1 (unidentified header)",
            "X PAC 2022/314_X_Pac_2019/BaseModel (1 DDS) + textures (18 DDS)",
            "base: Syxx 2K25 base model (see x_kid/syxx_2k25 — 105 shared bones, rest diffs 0.00 cm)",
        ],
    },
    ("agent_canuck", "gedo"): {
        "sources": ["dimma-2k19-gedo"],
        "files": ["gedo/ch69702.pac (yobjs 0000/001A/001B)"],
    },
    ("agent_canuck", "gedo_koc2"): {
        "sources": ["koc2-gedo"],
        "files": ["creator-koc2-renders/glb_tex/gedo.glb (textured KoC2 pipeline output)"],
    },
    ("machine_tiger", "kawada"): {
        "sources": ["dimma-2k19-kawada"],
        "files": ["kawada/ch57802.pac (yobjs 0000/001A/001B/2715/2716/2719)"],
    },
    ("ass_man_billy", "aew"): {
        "sources": ["grix-2k19-billy-gunn"],
        "files": ["billy_gunn/Billy Gunn - Bannock/ch49702.pac (yobjs 0000/2715/4E22)"],
    },
    ("cold_frost", "hase_koc2"): {
        "sources": ["koc2-hase"],
        "files": ["creator-koc2-renders/glb_tex/hiroshi-hase.glb (textured KoC2 pipeline output)"],
    },
}

GLBS = {
    "crux": {"christian_2k22": "crux/crux_christian_2k22.glb"},
    "vince_m": {
        "1998": "vince_m/vince_m_1998.glb",
        "1998_suit": "vince_m/vince_m_1998_suit.glb",
        "1980s_announcer": "vince_m/vince_m_1980s_announcer.glb",
    },
    "captain_unity": {
        "fully_loaded": "captain_unity/captain_unity_fully_loaded.glb",
        "judgement_day": "captain_unity/captain_unity_judgement_day.glb",
        "no_way_out": "captain_unity/captain_unity_no_way_out.glb",
    },
    "x_kid": {
        "syxx_2k25": "x_kid/x_kid_syxx_2k25.glb",
        "xpac_2022": "x_kid/x_kid_xpac_2022.glb",
    },
    "agent_canuck": {
        "gedo": "agent_canuck/agent_canuck_gedo.glb",
        "gedo_koc2": "agent_canuck/agent_canuck_gedo_koc2.glb",
    },
    "machine_tiger": {"kawada": "machine_tiger/machine_tiger_kawada.glb"},
    "ass_man_billy": {"aew": "ass_man_billy/billy_gunn.glb"},
    "cold_frost": {"hase_koc2": "cold_frost/cold_frost_hase_koc2.glb"},
}

SOURCES = {
    "crux": "joemashups-2k22-christian",
    "vince_m": "jeb-2k26-vince98",
    "captain_unity": "dlo-2k26-attires",
    "x_kid": "syxx-2k25",
    "agent_canuck": "dimma-2k19-gedo",
    "machine_tiger": "dimma-2k19-kawada",
    "ass_man_billy": "grix-2k19-billy-gunn",
    "cold_frost": "koc2-hase",
}


def main():
    mcd = json.load(open(MCD_INDEX, encoding="utf-8"))
    out = {
        "_doc": (
            "Batch A mods (model-count hunt, 2026-11-21/22) — GLB conversion "
            "manifest. Same schema as the wave-2/3c/3g/3h index. 8 characters, "
            "14 GLBs. .mcd/.mdl mods converted with the union converter "
            "(PR #264 ZYX + pal guard + top-4 weight fix + wave-3h 33B + "
            "Batch A 28B BONE detection + in-attribute skinning fallback) and "
            "textured with tools/mcd2glb/texture_glbs.py; .pac mods via the "
            "JBOY pipeline (pac_unpack + yobj_to_gltf + texture_jboy_edge + "
            "jboy_merge_part + repair_skin); KoC2 GLBs from the cracked KoC2 "
            "pipeline (creator-koc2-renders/glb_tex, textured). Byte counts "
            "are the TEXTURED GLBs as landed in this repo. D'Lo's PWM "
            "listing said 2K25 but the files carry 2K26's charId 1328, so "
            "they are labeled 2K26. Kawada's tights leg tubes were hemmed "
            "off at y=0.95 (source geometry: body stockier than the tights "
            "were fitted to) — clean black shorts, not full-length tights."
        ),
        "characters": {},
    }
    total_bytes = 0
    n_glbs = 0
    for slug in sorted(GLBS):
        attires = {}
        for name, rel in sorted(GLBS[slug].items()):
            full = os.path.join(REPO, "assets", "models", "2k26", rel)
            meshes, verts, tris, joints, height = glb_metrics(full)
            nbytes = os.path.getsize(full)
            total_bytes += nbytes
            n_glbs += 1
            rec = {
                "glb": "assets/models/2k26/" + rel,
                "meshes": meshes,
                "verts": verts,
                "tris": tris,
                "joints": joints,
                "height_m": height,
                "bytes": nbytes,
            }
            if (slug, name) in EXTRA:
                rec["sources"] = EXTRA[(slug, name)]["sources"]
                rec["files"] = EXTRA[(slug, name)]["files"]
            else:
                m = mcd["characters"][slug]["attires"][name]
                rec["sources"] = m["sources"]
                rec["files"] = m.get("real_files", m["files"])
            attires[name] = rec
            print("%s/%s: %d meshes %d verts %d tris %d joints %.3f m %d B"
                  % (slug, name, meshes, verts, tris, joints, height, nbytes))
        out["characters"][slug] = {
            "attires": attires,
            "bakedfiles": [],
            "source": SOURCES[slug],
        }
    out["_totals"] = {"bytes": total_bytes, "characters": len(GLBS), "glbs": n_glbs}
    dest = os.path.join(REPO, "assets", "models", "2k26", "wave3j-index.json")
    with open(dest, "w", encoding="utf-8") as f:
        json.dump(out, f, indent=2, sort_keys=True, ensure_ascii=False)
        f.write("\n")
    print("WROTE %s (%d GLBs, %d bytes)" % (dest, n_glbs, total_bytes))


if __name__ == "__main__":
    main()
