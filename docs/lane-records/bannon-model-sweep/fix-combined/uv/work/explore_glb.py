import sys, json
sys.path.insert(0, "/home/hatch/workspace/bannon-crush-pokethrough-program/scans")
import scan_poke as sp
import numpy as np
js, blob = sp.read_glb(sys.argv[1])
print("meshes:")
for m in js["meshes"]:
    prims = []
    for pr in m["primitives"]:
        attrs = list(pr["attributes"].keys())
        prims.append(f"mat={pr.get('material')} attrs={attrs} idx={pr.get('indices')}")
    print(f"  {m['name']}: {prims}")
print("materials:")
for i, mat in enumerate(js.get("materials", [])):
    pbr = mat.get("pbrMetallicRoughness", {})
    bt = pbr.get("baseColorTexture", {})
    print(f"  [{i}] {mat.get('name')} baseColorTexture idx={bt.get('index')} texCoord={bt.get('texCoord',0)}")
print("textures:", [(i, t.get("source")) for i, t in enumerate(js.get("textures", []))])
print("images:")
for i, im in enumerate(js.get("images", [])):
    print(f"  [{i}] {im.get('name')} mime={im.get('mimeType')} bv={im.get('bufferView')} uri={str(im.get('uri'))[:40]}")
print("accessors (TEXCOORD_0):")
for m in js["meshes"]:
    for pr in m["primitives"]:
        if "TEXCOORD_0" in pr["attributes"]:
            a = js["accessors"][pr["attributes"]["TEXCOORD_0"]]
            print(f"  {m['name']}: acc idx={pr['attributes']['TEXCOORD_0']} type={a['type']} comp={a['componentType']} count={a['count']} bv={a['bufferView']} byteOff={a.get('byteOffset',0)} normalized={a.get('normalized',False)}")
            p = js["accessors"][pr["attributes"]["POSITION"]]
            print(f"      POSITION: comp={p['componentType']} count={p['count']} min={p.get('min')} max={p.get('max')}")
print("nodes with mesh:", [(n.get("name"), n.get("mesh")) for n in js["nodes"] if "mesh" in n][:20])
print("skins:", len(js.get("skins", [])))
