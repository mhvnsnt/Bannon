#!/usr/bin/env python3
"""Rename 4 Lio Rush ObjectN meshes to standard 2K names (bounds + UV
evidence from probe_object_uvs.py — these ARE the body/head/eye/caruncle).
JSON-only edit; BIN chunk untouched. The texturer + gate resolve standard
names directly (jm_body/jm_head materials, A2/A3 mesh lookup).
  Object9  -> M_Body          (torso+arms, 87% skin on body_color)
  Object0  -> M_Head          (head, 2.9% black on head_color)
  Object16 -> M_EYE           (eyeball, iris-dark UVs)
  Object12 -> M_Head_Caruncle (caruncle, 95.9% skin on head_color)
Node names are renamed identically (converter sets node name = mesh name).
"""
import json
import struct
import sys

RENAME = {
    "Object9": "M_Body",
    "Object0": "M_Head",
    "Object16": "M_EYE",
    "Object12": "M_Head_Caruncle",
}


def main(path):
    data = open(path, "rb").read()
    magic, ver, total = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and ver == 2, path
    jlen, jtype = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, btype = struct.unpack("<II", data[off:off + 8])
    bin_data = data[off + 8:off + 8 + blen]

    renamed_m, renamed_n = [], []
    for m in js.get("meshes", []):
        if m["name"] in RENAME:
            renamed_m.append((m["name"], RENAME[m["name"]]))
            m["name"] = RENAME[m["name"]]
    for n in js.get("nodes", []):
        if n.get("name") in RENAME:
            renamed_n.append((n["name"], RENAME[n["name"]]))
            n["name"] = RENAME[n["name"]]
    assert len(renamed_m) == 4, f"renamed {len(renamed_m)} meshes: {renamed_m}"
    print(f"meshes renamed: {renamed_m}")
    print(f"nodes renamed: {renamed_n}")

    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    b = bin_data + b"\x00" * (-len(bin_data) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)
    print(f"rewrote {path} ({total} bytes)")


if __name__ == "__main__":
    main(sys.argv[1])
