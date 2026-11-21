#!/usr/bin/env python3
"""Harvest the YOBJ -> texture map, v3.

v2 fixes + lessons:
  - Tokens split trailing digits ('curtain00' -> 'curtain', 'score0' ->
    'score') so glued names match.
  - Token prefix matching ('trus' matches 'truss', 'monit' ~ 'monita').
  - Substring token matching ('light' matches 'mlight01').
  - *_bc7* / *_ao textures are AO maps (verified: entrance105-0002 binds
    entrance_02_bc7 to sampAOMap), NEVER base color — excluded from base
    candidates (v2 wrongly picked ten_rop_ao_bc7 as a rope base).
  - Manual overrides for semantic cases the names can't express
    (fence -> ar_sak0, minitron -> baddblood3_3, ceil -> fleet_roof1).
  - yModelMovie subs are video screens: no static texture exists, so
    they map to the loader's procedural Bannon screen (marker
    'procedural:screen'), NOT to a movie_mask DDS.
  - The DDS index covers BOTH lib-extracted DDS and standalone DDS in
    the unpack tree (case-insensitive): the v2 "missing" files
    (LED_frame, LED_mask, MLight00, nxt_ceiling, LED_bar) were all
    standalone files.

Usage (on the VM):
  harvest_texmap3.py /tmp/tex-test/unpack /tmp/tex-test/dds --out texmap3.json
"""
import glob
import json
import os
import re
import sys

sys.path.insert(0, "/tmp")
from yobj import load  # noqa: E402

GLOBAL_TEX = {"irradiance", "pfenv", "envbrdf", "flat_n", "envmap"}
SUFFIXES = ("_r", "_g", "_n", "_p", "_i", "_ao")
# object-name token -> texture stem, for cases names cannot express
OVERRIDES = {
    "fence": "ar_sak0",
    "minitron": "baddblood3_3",
    "ceil": "fleet_roof1",
    "ceiling": "fleet_roof1",
    "roof": "fleet_roof1",
}


def norm(s):
    s = s.lower()
    s = re.sub(r"_lod\d+$", "", s)
    s = re.sub(r"[^a-z0-9]+", "_", s).strip("_")
    return s


def tokens(s):
    out = []
    for t in norm(s).split("_"):
        t = re.sub(r"\d+$", "", t)  # curtain00 -> curtain
        if len(t) >= 3:
            out.append(t)
    return out


def is_ao(stem):
    s = stem.lower()
    return "bc7" in s or s.endswith("_ao")


def name_match(obj_name, tex_stem):
    o, t = norm(obj_name), norm(tex_stem)
    if not o or not t:
        return 0
    if o == t:
        return 100
    if t.startswith(o) or o.startswith(t):
        return 90
    ot, tt = tokens(o), tokens(t)
    if not ot or not tt:
        return 0
    # exact token overlap
    shared = set(ot) & set(tt)
    if shared and (len(shared) == len(set(ot)) or len(shared) == len(set(tt))):
        return 80
    # token prefix / substring overlap (tru~truss, light~mlight01)
    best = 0
    for a in ot:
        for b in tt:
            if a == b:
                best = max(best, 70)
            elif (len(a) >= 3 and len(b) >= 3
                    and (a.startswith(b) or b.startswith(a)
                         or a in b or b in a)):
                best = max(best, 65)
    if shared:
        return max(60 + 10 * len(shared), best)
    return best


def pick_base(obj_name, textures):
    bare = [t for t in textures
            if t not in GLOBAL_TEX
            and not any(t.endswith(s) for s in SUFFIXES)
            and not is_ao(t)]
    # manual overrides first
    ot = tokens(obj_name)
    for tok in ot:
        if tok in OVERRIDES and OVERRIDES[tok] in textures:
            return OVERRIDES[tok], 95, "override"
    scored = sorted(((name_match(obj_name, t), t) for t in bare),
                    reverse=True)
    if scored and scored[0][0] >= 60:
        return scored[0][1], scored[0][0], "named"
    return None, (scored[0][0] if scored else 0), None


def harvest(unpack_root, dds_root):
    dds_by_stem = {}
    for root in (dds_root, unpack_root):
        for dirpath, _, fns in os.walk(root):
            for fn in fns:
                if fn.lower().endswith(".dds"):
                    dds_by_stem.setdefault(fn[:-4].lower(), []).append(
                        os.path.join(dirpath, fn))
    texmap = {}
    report = {"parts": 0, "meshes_mapped": 0, "meshes_unmapped": 0,
              "named": 0, "override": 0, "fallback": 0,
              "unmapped_parts": [], "missing_dds": [], "weak": [],
              "procedural_screen": 0}
    for pac_dir in sorted(d for d in glob.glob(os.path.join(unpack_root, "*"))
                          if os.path.isdir(d)):
        pac = os.path.basename(pac_dir)
        texmap[pac] = {}
        for yp in sorted(glob.glob(os.path.join(pac_dir, "**", "*.yobj"),
                                   recursive=True)):
            part = os.path.splitext(os.path.basename(yp))[0]
            try:
                y = load(yp)
            except Exception:  # noqa: BLE001
                continue
            report["parts"] += 1
            obj_name = y.shaders[0][0] if y.shaders else part
            texs = list(dict.fromkeys(y.textures))
            base, score, method = pick_base(obj_name, texs)
            if not base:
                bare = [t for t in texs
                        if t not in GLOBAL_TEX
                        and not any(t.endswith(s) for s in SUFFIXES)
                        and not is_ao(t)]
                if len(bare) == 1:
                    base, method = bare[0], "fallback"
            if base:
                report[method] += 1
                if score and score < 80:
                    report["weak"].append(
                        {"pac": pac, "part": part, "object": obj_name,
                         "base": base, "score": score, "method": method})
            else:
                report["unmapped_parts"].append(
                    {"pac": pac, "part": part, "object": obj_name,
                     "textures": texs})
            emissives = [t for t in texs if t.endswith("_i")]
            for s in y.subobjects:
                mesh = f"{part}_sub{s['index']:02d}_{s['shader']}"
                entry = {}
                if s["shader"] == "yIllumination":
                    em = None
                    if emissives:
                        scored = sorted(
                            ((name_match(obj_name, t), t) for t in emissives),
                            reverse=True)
                        em = scored[0][1] if scored[0][0] >= 60 else None
                    tex = em or base
                    if tex:
                        entry["emissiveMap"] = tex + ".dds"
                        entry["map"] = tex + ".dds"
                elif s["shader"] == "yModelMovie":
                    entry["procedural"] = "screen"
                    report["procedural_screen"] += 1
                else:
                    if base:
                        entry["map"] = base + ".dds"
                        for suf, key in (("_n", "normalMap"),
                                         ("_r", "roughnessMap"),
                                         ("_g", "glossMap"),
                                         ("_p", "patternMap")):
                            if base + suf in texs:
                                entry[key] = base + suf + ".dds"
                if entry:
                    for key in ("map", "emissiveMap"):
                        if key in entry and \
                                entry[key][:-4].lower() not in dds_by_stem:
                            report["missing_dds"].append(
                                {"pac": pac, "mesh": mesh, "tex": entry[key]})
                    texmap[pac][mesh] = entry
                    report["meshes_mapped"] += 1
                else:
                    report["meshes_unmapped"] += 1
    return texmap, report


def main():
    unpack_root, dds_root = sys.argv[1], sys.argv[2]
    out = sys.argv[sys.argv.index("--out") + 1]
    texmap, report = harvest(unpack_root, dds_root)
    json.dump({"map": texmap, "report": report}, open(out, "w"), indent=1)
    print(f"parts: {report['parts']}, named: {report['named']}, "
          f"override: {report['override']}, fallback: {report['fallback']}, "
          f"unmapped parts: {len(report['unmapped_parts'])}")
    print(f"meshes mapped: {report['meshes_mapped']}, "
          f"unmapped: {report['meshes_unmapped']}, "
          f"missing DDS: {len(report['missing_dds'])}, "
          f"weak: {len(report['weak'])}, "
          f"procedural screens: {report['procedural_screen']}")
    for u in report["unmapped_parts"][:15]:
        print("  UNMAPPED", u["pac"], u["part"], repr(u["object"]),
              "ntex=", len(u["textures"]))
    for m in report["missing_dds"][:10]:
        print("  MISSING", m["pac"], m["mesh"], m["tex"])


if __name__ == "__main__":
    main()
