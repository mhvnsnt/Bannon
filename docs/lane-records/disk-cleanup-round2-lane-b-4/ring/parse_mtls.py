"""Parse 2K26 .mtls: material names + their texture slots, in order.

Layout (observed): 'MTLs' u32 u32, then the material NAME strings, then one
'MTL!' section per material (same order). Each MTL! section lists parameter
names (colorMap, g_nrmMap, emissiveMap, ...) followed by the texture NAME
string for each bound slot. We extract, per section, the strings that look
like texture names (*_color, *_nrm, *_emissive, *_roughness, *_GI_color)
and pair them with the preceding slot name when identifiable.
"""
import re, struct, sys


def parse_mtls(path):
    d = open(path, "rb").read()
    if d[:4] != b"MTLs":
        return {"error": "not MTLs"}
    # material names: strings between the header and the first MTL!
    first_mtl = d.find(b"MTL!")
    head = d[:first_mtl] if first_mtl != -1 else d
    names = [s.decode() for s in re.findall(rb"[ -~]{3,}", head)
             if s.decode() not in ("MTLs",)]
    # split into MTL! sections
    sections = []
    starts = [m.start() for m in re.finditer(rb"MTL!", d)]
    for i, s in enumerate(starts):
        e = starts[i + 1] if i + 1 < len(starts) else len(d)
        sec = d[s:e]
        strs = [x.decode() for x in re.findall(rb"[ -~]{3,}", sec)]
        texs = {}
        # slot inferred from the texture-name suffix (reliable in 2K26:
        # *_color -> colorMap, *_nrm -> g_nrmMap, *_emissive -> emissiveMap)
        for st in strs:
            if st.endswith("_GI_color"):
                texs["colorMap"] = st
            elif st.endswith("_color"):
                texs.setdefault("colorMap", st)
            elif st.endswith("_nrm"):
                texs.setdefault("g_nrmMap", st)
            elif st.endswith("_emissive"):
                texs.setdefault("emissiveMap", st)
            elif st.endswith("_roughness"):
                texs.setdefault("roughnessMap", st)
        sections.append(texs)
    mats = []
    for i, texs in enumerate(sections):
        mats.append({"name": names[i] if i < len(names) else f"mat{i}",
                     "textures": texs})
    return {"materials": mats}


if __name__ == "__main__":
    import json
    for p in sys.argv[1:]:
        print("==", p)
        print(json.dumps(parse_mtls(p), indent=1))
