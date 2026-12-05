#!/usr/bin/env python3
"""Strip the embedded animations array from a GLB (JSON surgery only).

The Tripo converter embedded a stray CMU135_04_boxing mocap clip in some
files; its frame-1 pose shreds the mesh on import (michiko02) or displaces
parts (silvertongue). The game uses its own animation system, so the clip
is dead weight that breaks the standard pipeline tool. Removing the
"animations" key leaves the (now unreferenced) animation accessors in
place — legal per spec; gltfpack drops them on recompress.

Usage: strip_animation.py <in.glb> <out.glb>
"""
import json
import struct
import sys

def main():
    src, dst = sys.argv[1], sys.argv[2]
    data = open(src, "rb").read()
    magic, version, length = struct.unpack_from("<III", data, 0)
    assert magic == 0x46546C67, "not a GLB"
    assert version == 2, f"GLB version {version}"
    assert length == len(data), f"length {length} != file size {len(data)}"
    jlen, jtype = struct.unpack_from("<II", data, 12)
    assert jtype == 0x4E4F534A, "first chunk is not JSON"
    js = json.loads(data[20:20 + jlen])
    nanim = len(js.get("animations", []))
    assert nanim >= 1, "no animations to strip"
    anim_names = [a.get("name") for a in js["animations"]]
    del js["animations"]
    # Rebuild the GLB: new JSON chunk + original BIN chunk (unchanged).
    jbytes = json.dumps(js, separators=(",", ":")).encode("utf-8")
    jpad = (-len(jbytes)) % 4
    jbytes += b" " * jpad
    bin_off = 20 + jlen
    bin_chunk = data[bin_off:]
    out = struct.pack("<III", 0x46546C67, 2,
                      12 + 8 + len(jbytes) + len(bin_chunk))
    out += struct.pack("<II", len(jbytes), 0x4E4F534A) + jbytes
    out += bin_chunk
    open(dst, "wb").write(out)
    print(f"stripped {nanim} animation(s): {anim_names}")
    print(f"in:  {len(data)} bytes  out: {len(out)} bytes "
          f"(delta {len(out) - len(data)})")
    # Sanity: the rebuilt JSON parses and has no animations key.
    chk = json.loads(out[20:20 + len(jbytes)])
    assert "animations" not in chk
    assert chk["meshes"] == js["meshes"]
    print("OK: rebuilt GLB valid, no animations key, meshes intact")

if __name__ == "__main__":
    main()
