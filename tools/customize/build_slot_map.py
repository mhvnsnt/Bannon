#!/usr/bin/env python3
"""Build assets/creation/wwe2k26-customize-slots.json — the CAS-category ->
geometry slot map for the BANNON_CUSTOMIZE engine.

The map answers, for each of the 54 2K26 CAS categories: HOW does this
category change the model? Three kinds:
  mesh    — swap a named mesh (M_Hair, M_Tights, ...) from a donor GLB.
  texture — composite artwork onto a mesh's texture (face paint, body
            paint, tattoos, logos). The target mesh + UV region are given.
  unmapped — no geometry in hand carries this category (nothing to swap,
            nothing to paint onto). Listed honestly, not faked.

Mesh names were measured from a 532-GLB survey (2026-11-21) across the
converted 2K26 models in the wave workdirs + the web-upgrade snapshot in
the wave-3h clone. This script RE-RUNS the survey over the given GLB roots
and verifies every mesh name in the curated map appears in at least one
scanned GLB; a mesh name with zero hits fails the build (the map must not
claim geometry that does not exist). Statuses are earned, not assumed:
"proven" only after a render proof demonstrates the operation.

Usage:
  python3 build_slot_map.py <glb-root> [<glb-root> ...]
  (defaults: the wave-3h clone's 2k26 models + the wave workdirs)
Output: wwe2k26-customize-slots.json in this directory.
"""
import glob
import json
import os
import struct
import sys
from collections import Counter

WORK = os.path.dirname(os.path.abspath(__file__))

DEFAULT_ROOTS = [
    os.path.expanduser("~/workspace/bannon-wave3h/assets/models/2k26"),
    os.path.expanduser("~/workspace/joemashups-convert-wave3h/converted-textured"),
    os.path.expanduser("~/workspace/bannon-sting-rig"),
    os.path.expanduser("~/workspace/bannon-body-morphs/out"),
    os.path.expanduser("~/workspace/bannon-jayz-graft"),
    os.path.expanduser("~/workspace/bannon-wave3b"),
    os.path.expanduser("~/workspace/bannon-wave3d"),
    os.path.expanduser("~/workspace/bannon-wave3e"),
    os.path.expanduser("~/workspace/bannon-wave3f"),
    os.path.expanduser("~/workspace/bannon-wave3g"),
]

# Section/view/target triples are from PR #210's BANNON_2K26_CREATION
# categories table (the established category -> Bannon mapping), reused
# here so the engine and the creation menus agree.
# kind: mesh | texture | unmapped
# meshes: verified GLB mesh names (mesh kind) / target mesh (texture kind)
# region: UV region on the target texture (texture kind only)
# status: proven (demonstrated in the proof renders) | mechanism (the
#   compositor/swap works; the region/fit is computed at runtime) |
#   unmapped (no geometry in hand)
SLOTS = {
    # ---- mesh swaps (verified names from the survey) ----
    "HAIR":           {"s": "face", "v": "hair", "t": "hair.style",
                       "kind": "mesh", "meshes": ["M_Hair", "M_Hair2"],
                       "status": "proven",
                       "note": "Proven by PR #268 (runtime swapHair + render proof). M_Hair2 is a second hair mesh on 6 GLBs (Bradshaw, Jeff Hardy)."},
    "JACKETS":        {"s": "attire", "v": "upper", "t": "clothing.upperBody",
                       "kind": "mesh", "meshes": ["M_Jacket"],
                       "status": "mechanism"},
    "TOPS":           {"s": "attire", "v": "upper", "t": "clothing.upperBody",
                       "kind": "mesh", "meshes": ["M_Tops", "M_Tops1", "M_tops", "M_Vest"],
                       "status": "mechanism",
                       "note": "Name variants across sources (M_Tops / M_Tops1 / M_tops); M_Vest is Lita's vest."},
    "TIGHTS":         {"s": "attire", "v": "lower", "t": "clothing.lowerBody",
                       "kind": "mesh", "meshes": ["M_Tights"],
                       "status": "mechanism"},
    "BOTTOMS":        {"s": "attire", "v": "lower", "t": "clothing.lowerBody",
                       "kind": "mesh", "meshes": ["M_Bottoms"],
                       "status": "mechanism"},
    "SHOES":          {"s": "attire", "v": "lower", "t": "clothing.footwear",
                       "kind": "mesh", "meshes": ["M_Shoes"],
                       "status": "mechanism"},
    "WRIST":          {"s": "attire", "v": "upper", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_L_Wrist", "M_R_Wrist", "M_L_Wrists", "M_R_Wrists", "M_L_wrist", "M_R_wrist"],
                       "status": "mechanism",
                       "note": "Farooq uses the plural M_L_Wrists / M_R_Wrists; 4 GLBs use lowercase M_L_wrist / M_R_wrist."},
    "KNEE_PADS":      {"s": "attire", "v": "lower", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_Kneepads", "M_L_Kneepad", "M_R_Kneepad", "M_L_Kneepad_Chain"],
                       "status": "mechanism",
                       "note": "Melissa carries the single M_Kneepads mesh; most models carry L/R pairs. M_L_Kneepad_Chain is a chained variant (3 GLBs, left only)."},
    "ELBOW_PADS":     {"s": "attire", "v": "upper", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_L_Elbowpad", "M_R_Elbowpad", "M_R_ElbowPad"],
                       "status": "mechanism",
                       "note": "M_R_ElbowPad is a capital-P variant (3 GLBs, right only)."},
    "ARM_ACCESSORY":  {"s": "attire", "v": "upper", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_L_A_Acce", "M_R_A_Acce"],
                       "status": "mechanism"},
    "UPPER_ACCESSORY": {"s": "attire", "v": "upper", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_U_Acce", "M_U_acce", "M_Ula_Fala"],
                       "status": "mechanism",
                       "note": "M_U_acce is a lowercase variant (3 GLBs); M_Ula_Fala is the Samoan ula fala necklace (8 GLBs)."},
    "COMBINATION":    {"s": "attire", "v": "upper", "t": "clothing.upperBody+lowerBody",
                       "kind": "mesh", "meshes": ["M_Combinations"],
                       "status": "mechanism"},
    "OUTFITS":        {"s": "attire", "v": "upper", "t": "clothing.upperBody+lowerBody",
                       "kind": "mesh", "meshes": ["M_Outfit", "M_Outfit_strapsDown", "outfit:skinned"],
                       "status": "mechanism",
                       "note": "M_Outfit is the common outfit mesh (24 GLBs, incl. Albert + Bret '96); M_Outfit_strapsDown is Big E's variant (8 GLBs); outfit:skinned is the 2K19 .pac form (4 GLBs)."},
    "GLASSES":        {"s": "attire", "v": "accessories", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_Glasses"],
                       "status": "mechanism"},
    "SOCKS":          {"s": "attire", "v": "lower", "t": "clothing.footwear",
                       "kind": "mesh", "meshes": ["M_Socks"],
                       "status": "mechanism"},
    "EYE":            {"s": "face", "v": "face", "t": "face.eyes",
                       "kind": "mesh", "meshes": ["M_EYE"],
                       "status": "mechanism"},
    "TEETH":          {"s": "face", "v": "face", "t": "face.teeth",
                       "kind": "mesh", "meshes": ["M_Teeth", "M_Teef"],
                       "status": "mechanism",
                       "note": "M_Teef is Kray-Z's custom teeth mesh."},
    "EYELASHE":       {"s": "face", "v": "face", "t": "face.eyelashes",
                       "kind": "mesh", "meshes": ["M_transB_eyelash", "M_TransB_eyelash", "M_Eyelash"],
                       "status": "mechanism",
                       "note": "Three spellings in hand: M_transB_eyelash (129 GLBs), M_TransB_eyelash (36), M_Eyelash (6, incl. Albert)."},
    "MAKE_UP":        {"s": "face", "v": "makeup", "t": "face.makeupLayers",
                       "kind": "mesh", "meshes": ["M_transB_eyeshadow", "M_transB_eyesha"],
                       "status": "mechanism",
                       "note": "Eyeshadow has its own mesh; other makeup is texture (see FACE_PAINT). M_transB_eyesha is a truncated variant (3 GLBs)."},
    # ---- texture layers (composited onto a mesh's texture) ----
    "FACE_PAINT":     {"s": "face", "v": "makeup", "t": "face.paintLayers",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "2K26's own 270 paint designs need their texture assets extracted (not in hand). The paint library starts with 31 real VPW2 designs."},
    "BODY_PAINT_ARM": {"s": "body", "v": "body", "t": "bodyArt.paintArm",
                       "kind": "texture", "meshes": ["M_Body"], "region": "arm",
                       "status": "mechanism"},
    "BODY_PAINT_BACK": {"s": "body", "v": "body", "t": "bodyArt.paintBack",
                       "kind": "texture", "meshes": ["M_Body"], "region": "back",
                       "status": "mechanism"},
    "BODY_PAINT_FRONT": {"s": "body", "v": "body", "t": "bodyArt.paintFront",
                       "kind": "texture", "meshes": ["M_Body"], "region": "front",
                       "status": "mechanism"},
    "BODY_PAINT_LEG": {"s": "body", "v": "body", "t": "bodyArt.paintLeg",
                       "kind": "texture", "meshes": ["M_Body"], "region": "leg",
                       "status": "mechanism"},
    "BODY_HAIR_ARM":  {"s": "body", "v": "body", "t": "bodyDetail.hairArm",
                       "kind": "texture", "meshes": ["M_Body"], "region": "arm",
                       "status": "mechanism"},
    "BODY_HAIR_BACK": {"s": "body", "v": "body", "t": "bodyDetail.hairBack",
                       "kind": "texture", "meshes": ["M_Body"], "region": "back",
                       "status": "mechanism"},
    "BODY_HAIR_FRONT": {"s": "body", "v": "body", "t": "bodyDetail.hairFront",
                       "kind": "texture", "meshes": ["M_Body"], "region": "front",
                       "status": "mechanism"},
    "BODY_HAIR_LEG":  {"s": "body", "v": "body", "t": "bodyDetail.hairLeg",
                       "kind": "texture", "meshes": ["M_Body"], "region": "leg",
                       "status": "mechanism"},
    "BODY_VEIN":      {"s": "body", "v": "body", "t": "bodyDetail.veins",
                       "kind": "texture", "meshes": ["M_Body"], "region": "front",
                       "status": "mechanism"},
    "HEAD_BLEMISHES": {"s": "face", "v": "face_details", "t": "face.blemishes",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism"},
    "MARKS_SCARS":    {"s": "face", "v": "face_details", "t": "face.scars",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism"},
    "SCARS":          {"s": "face", "v": "face_details", "t": "face.scars",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism"},
    "HEADWRINKLE":    {"s": "face", "v": "face_details", "t": "face.blemishes",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism"},
    "MASK_DESIGN":    {"s": "attire", "v": "masks", "t": "masks",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "No mask mesh exists in hand, so mask designs paint onto the head texture until a mask mesh lands."},
    "UNDERWEAR_DESIGN": {"s": "attire", "v": "lower", "t": "clothing.lowerBody",
                       "kind": "texture", "meshes": ["M_Tights", "M_Body"], "region": "front",
                       "status": "mechanism",
                       "note": "Paints onto the tights texture when the model has tights, else the body texture."},
    "HAIR_SHAVE_DESIGNS": {"s": "face", "v": "hair", "t": "hair.shaveDesign",
                       "kind": "texture", "meshes": ["M_Head"], "region": "scalp",
                       "status": "mechanism"},
    "GOATEE":         {"s": "face", "v": "hair", "t": "hair.facialHair",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "PR #268 proved beards have NO separate mesh in 2K26 (baked into the head + face texture) — so goatees change through the face-texture pipeline."},
    "MUSTACHE":       {"s": "face", "v": "hair", "t": "hair.facialHair",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "Same as GOATEE: no mesh, texture only."},
    "SIDEBURNS":      {"s": "face", "v": "hair", "t": "hair.facialHair",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "Same as GOATEE: no mesh, texture only."},
    "EYEBROW":        {"s": "face", "v": "face", "t": "face.eyebrows",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "No eyebrow mesh found in any surveyed GLB — eyebrows are painted on the head texture."},
    "LIP":            {"s": "face", "v": "face", "t": "face.lips",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism"},
    "HEAD_OTHER":     {"s": "face", "v": "face", "t": "face.headOther",
                       "kind": "texture", "meshes": ["M_Head"], "region": "face",
                       "status": "mechanism",
                       "note": "Catch-all face category (518 parts); contents unidentified — texture target is the head until the parts are identified. A separate M_H_Other mesh exists on 9 GLBs (swappable by mesh name via setPart)."},
    "MASK":           {"s": "attire", "v": "masks", "t": "masks",
                       "kind": "mesh", "meshes": ["M_Mask"],
                       "status": "mechanism",
                       "note": "Single donor in hand: El Grande Americano. Most masks are baked into M_Head or carried in unidentified 2K19 .pac sub-meshes."},
    "CAP_HATS":       {"s": "attire", "v": "headwear", "t": "clothing.headwear",
                       "kind": "mesh", "meshes": ["M_Cap"],
                       "status": "mechanism",
                       "note": "2 donors in hand (Road Dogg, John Cena)."},
    "BELT":           {"s": "attire", "v": "accessories", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_Belt"],
                       "status": "mechanism",
                       "note": "2 donors in hand (Kelly Kelly, Torrie Wilson)."},
    "UNDERWEAR":      {"s": "attire", "v": "lower", "t": "clothing.lowerBody",
                       "kind": "mesh", "meshes": ["M_Underwear"],
                       "status": "mechanism",
                       "note": "35 GLBs carry M_Underwear."},
    "BRASSIERE":      {"s": "attire", "v": "upper", "t": "clothing.upperBody",
                       "kind": "mesh", "meshes": ["M_Brassiere"],
                       "status": "mechanism",
                       "note": "8 GLBs carry M_Brassiere."},
    "PIERCE":         {"s": "attire", "v": "accessories", "t": "accessories",
                       "kind": "mesh", "meshes": ["M_Pierce"],
                       "status": "mechanism",
                       "note": "18 GLBs carry M_Pierce (incl. Albert)."},
    # ---- unmapped: no geometry in hand ----
    "KICKPADS":       {"s": "attire", "v": "lower", "t": "clothing.footwear",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "No kickpad mesh in any surveyed GLB."},
    "HORN":           {"s": "attire", "v": "headwear", "t": "clothing.headwear",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "No horn mesh in any surveyed GLB."},
    "HEAD_TYPE":      {"s": "face", "v": "face", "t": "face.headShape",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "Whole-head template, not a swappable part — the head mesh itself (M_Head) is the target of the face categories."},
    "BODY_TYPE":      {"s": "body", "v": "body", "t": "bodyTemplate",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "Whole-body template, not a swappable part — body shape is the morph system (PR #268)."},
    "SkinColors":     {"s": "body", "v": "body", "t": "torso.base",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "Color table (20 rows), not parts — skin color is setColor on M_Body / the DNA palette."},
    "CASTextures":    {"s": "body", "v": "body", "t": "torso.base",
                       "kind": "unmapped", "meshes": [],
                       "status": "unmapped",
                       "note": "Texture table (16 rows), not parts."},
}


def mesh_names(path):
    with open(path, "rb") as f:
        data = f.read()
    if len(data) < 20 or data[:4] != b"glTF":
        return []
    jlen = struct.unpack("<I", data[12:16])[0]
    j = json.loads(data[20:20 + jlen])
    return [m.get("name") for m in j.get("meshes", []) if m.get("name")]


def main():
    roots = sys.argv[1:] or DEFAULT_ROOTS
    files = []
    for r in roots:
        if os.path.isfile(r) and r.endswith(".glb"):
            files.append(r)
        elif os.path.isdir(r):
            files.extend(glob.glob(os.path.join(r, "**", "*.glb"), recursive=True))
    files = sorted(set(files))
    print(f"scanning {len(files)} GLBs from {len(roots)} roots")
    counts = Counter()
    for p in files:
        try:
            for n in mesh_names(p):
                counts[n] += 1
        except Exception as e:
            print(f"  skip {p}: {e}")
    # verify every mesh name in the map appears in >=1 GLB
    failed = []
    for cat, spec in SLOTS.items():
        for m in spec["meshes"]:
            spec.setdefault("mesh_file_counts", {})[m] = counts.get(m, 0)
            if spec["kind"] == "mesh" and counts.get(m, 0) == 0:
                failed.append((cat, m))
    if failed:
        print("FAIL — mesh names in the map with ZERO surveyed GLBs:")
        for cat, m in failed:
            print(f"  {cat}: {m}")
        sys.exit(1)
    out = {
        "_meta": {
            "source": "WWE 2K26 v1.06 CAS categories (PR #224/#255) + GLB mesh survey",
            "built_by": "tools/customize/build_slot_map.py",
            "survey_glbs": len(files),
            "survey_roots": roots,
            "kinds": {
                "mesh": "swap a named mesh from a donor GLB",
                "texture": "composite artwork onto a mesh texture (face/body paint, logos, tattoos)",
                "unmapped": "no geometry in hand carries this category",
            },
            "note": "Section/view/target triples reused from PR #210's BANNON_2K26_CREATION categories table.",
        },
        "slots": SLOTS,
    }
    dest = os.path.join(WORK, "wwe2k26-customize-slots.json")
    with open(dest, "w") as f:
        json.dump(out, f, indent=1, sort_keys=True)
    by_kind = Counter(s["kind"] for s in SLOTS.values())
    print(f"wrote {dest} ({os.path.getsize(dest)} bytes)")
    print(f"categories: {len(SLOTS)} — {dict(by_kind)}")
    print(f"surveyed GLBs: {len(files)}; distinct mesh names: {len(counts)}")


if __name__ == "__main__":
    main()
