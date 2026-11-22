#!/usr/bin/env python3
"""Decode YOBJ material param records -> texture bindings per subobject.

Param block: table of param_count u32 offsets (stored = file_off - 8),
each pointing at a 24-byte record: name (16B) + kind (u32 BE) + value
(u32 BE). kind 0x000F0018 = texture binding, value = texture-table index.
"""
import os, struct, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "tools", "yobj2glb"))
import yobj as y

def params(o, sub):
    d = o.data
    off = sub['param_off'] + 8
    out = []
    for i in range(sub['param_count']):
        (ptr,) = struct.unpack_from('>I', d, off + i * 4)
        rec = d[ptr + 8: ptr + 8 + 24]
        if len(rec) < 24:
            out.append((i, '?', 0, 0))
            continue
        name = rec[:16].split(b'\x00')[0].decode('latin1')
        kind, val = struct.unpack_from('>II', rec, 16)
        out.append((i, name, kind, val))
    return out

def main():
    for path in sys.argv[1:]:
        o = y.load(path)
        print(f"=== {path} ({len(o.subobjects)} subs) ===")
        for si, s in enumerate(o.subobjects):
            tex = []
            for i, name, kind, val in params(o, s):
                if kind == 0x000F0018:
                    tname = o.textures[val] if val < len(o.textures) else f"??{val}"
                    tex.append(f"rec{i} {name} -> {tname}")
            print(f"  sub{si} [{s['shader']}] verts={s['verts']}: " + (" | ".join(tex) if tex else "(no texture bindings)"))

if __name__ == "__main__":
    main()
