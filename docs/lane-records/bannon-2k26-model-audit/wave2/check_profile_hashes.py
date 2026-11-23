#!/usr/bin/env python3
"""Wave 2 — check whether CharProfileTable f7-f12/f30/f36 values are SDB ids.

If The Rock's f7-f12 resolve to Rock strings in ENG.sdb, the profile table
carries name fields and can unmask the 152 unnamed slots directly.
"""
import json, struct

eng = json.load(open("/home/hatch/workspace/bannon-2k26-model-audit/wave2/inputs/ENG.strings.json"))
orion = json.load(open("/home/hatch/workspace/bannon-2k26-model-audit/wave2/inputs/ENG_Orion.strings.json"))


def look(v, label):
    hits = []
    if str(v) in eng:
        hits.append(f"ENG: {eng[str(v)]!r}")
    if str(v) in orion:
        hits.append(f"ORION: {orion[str(v)]!r}")
    print(f"{label} {v} (0x{v:08x}): " + (" | ".join(hits) if hits else "NOT IN EITHER SDB"))


print("== The Rock (100) ==")
for f, v in [("f7", 1906255046), ("f8", 2158627303), ("f9", 1681746720),
             ("f10", 2834559470), ("f11", 2372705585), ("f12", 4029527281),
             ("f30", 3822591269), ("f36", 393313409)]:
    look(v, f"100 {f}")

print("== charId 101 ==")
for f, v in [("f7", 4155270523), ("f8", 1925286628), ("f9", 841517254),
             ("f10", 1561452479), ("f11", 2131172914), ("f12", 38156274)]:
    look(v, f"101 {f}")

print("== sentinel 65529 (template constants) ==")
for f, v in [("f7", 3571365560), ("f8", 636197785), ("f9", 3246192990),
             ("f10", 229794704), ("f11", 674041679), ("f36", 2989551359)]:
    look(v, f"65529 {f}")

print()
print("== float check: f6 height ==")
for v in [1128529920, 1128005632]:
    print(f"  {v} -> float32 {struct.unpack('<f', struct.pack('<I', v))[0]}")
