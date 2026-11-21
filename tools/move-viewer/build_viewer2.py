#!/usr/bin/env python3
"""Assemble the v2 rigged-body viewer (single-file index.html).

Inlines: three.min.js + GLTFLoader.js (repo assets/vendor, MIT),
WILDEBEEST_rigged.glb as base64 (sibling branch muse/web-upgrade,
copied read-only), viewer_data.json (K2 per-move data + AKI FK +
Gore full frames + vocabulary).
"""
import base64, json, os, sys

WORK = os.path.dirname(os.path.abspath(__file__))

def main():
    tpl = open(os.path.join(WORK, "index2.template.html")).read()
    three = open(os.path.join(WORK, "sibling/vendor/three.min.js")).read()
    gltf = open(os.path.join(WORK, "sibling/vendor/GLTFLoader.js")).read()
    glb = open(os.path.join(WORK, "sibling/WILDEBEEST_rigged.glb"), "rb").read()
    data = open(os.path.join(WORK, "viewer_data.json")).read()
    # sanity: data is valid JSON
    json.loads(data)
    html = tpl.replace("__THREE_JS__", three)
    html = html.replace("__GLTFLOADER_JS__", gltf)
    html = html.replace("__GLB_B64__", base64.b64encode(glb).decode())
    html = html.replace("__VIEWER_DATA_JSON__", data)
    assert "__THREE_JS__" not in html and "__GLTFLOADER_JS__" not in html
    assert "__GLB_B64__" not in html and "__VIEWER_DATA_JSON__" not in html
    out = os.path.join(WORK, "index.html")
    open(out, "w").write(html)
    print(f"{out}: {os.path.getsize(out)/1024:.0f} KB "
          f"(three {len(three)//1024}K + gltfloader {len(gltf)//1024}K + "
          f"glb-b64 {len(glb)*4//3//1024}K + data {len(data)//1024}K)")

if __name__ == "__main__":
    main()
