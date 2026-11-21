import struct, sys
from capstone import *
from capstone.x86 import *

GA = "/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/GameAssembly.dll"
data = open(GA, "rb").read()
print("GameAssembly bytes:", len(data))
# RVA map: rva -> name, offset
rmap = {}
offsets = []
for line in open("/home/ubuntu/s4tools/rva_map.txt"):
    parts = line.rstrip("\n").split("\t")
    if len(parts) < 3: continue
    rva = int(parts[0], 16); off = int(parts[1], 16)
    rmap[rva] = parts[2]
    offsets.append((rva, off))
offsets.sort()
BASE = 0x180000000
def next_end(rva):
    for r, o in offsets:
        if r > rva: return r, o
    return None, None
def f32_at_fileoff(fo):
    return struct.unpack_from("<f", data, fo)[0]
def rva_to_fileoff(rva):
    # .text starts RVA 0x1000 -> fileoff 0x1000? use map: offset = rva - 0x1000 for code; for data sections need PE parse
    return rva - 0x1000 + 0x1000  # placeholder, replaced below
# Parse PE sections to map RVA->file offset properly
import struct as st
peoff = st.unpack_from("<I", data, 0x3C)[0]
numsec = st.unpack_from("<H", data, peoff + 6)[0]
optsize = st.unpack_from("<H", data, peoff + 20)[0]
secbase = peoff + 24 + optsize
sections = []
for i in range(numsec):
    o = secbase + i * 40
    name = data[o:o+8].rstrip(b"\x00").decode(errors="replace")
    vs, va, rawsize, rawptr = st.unpack_from("<IIII", data, o+8)
    sections.append((name, va, vs, rawptr, rawsize))
def rva2off(rva):
    for name, va, vs, rawptr, rawsize in sections:
        if va <= rva < va + max(vs, rawsize):
            return rawptr + (rva - va)
    return None
print("sections:", [(s[0], hex(s[1]), hex(s[3])) for s in sections])
md = Cs(CS_ARCH_X86, CS_MODE_64)
md.detail = True
TARGETS = {
 0x434F80:"CollisionHandeler.DamageCheck",
 0x4382A0:"CollisionHandeler.GrabCheck",
 0x438860:"CollisionHandeler.LeftGrab",
 0x439110:"CollisionHandeler.RightGrab",
 0x468390:"StatusHandeler.AddDamage",
 0x468A40:"StatusHandeler.UpdateHealth",
 0x469740:"StatusHandeler.UpdateStamina",
 0x469A10:"StatusHandeler.UpdateGrab",
 0x46A620:"StatusHandeler.CheckConscious",
 0x460C50:"ControlHandeler_Human.LiftCheck",
 0x461220:"ControlHandeler_Human.PunchGrab",
 0x45CE90:"ControlHandeler_Human.ClimbCheck",
 0x4610C0:"ControlHandeler_Human.PunchGrabCheck",
 0x45FE30:"ControlHandeler_Human.KickStompCheck",
 0x43ABC0:"Movement.HeadActionHeadbutting",
 0x43BB10:"Movement.ArmActionPunching",
 0x43D540:"Movement.ArmActionGrabbing",
 0x4401A0:"Movement.Climb",
 0x4451E0:"Movement.Jump",
 0x44A020:"Movement.LegActionKicking",
 0x44B720:"Movement.Run",
 0x44B9D0:"Movement.RunCycleUpdate",
 0x452550:"Movement.RunCycleRotateBall",
 0x452F30:"Movement.Stand",
 0x4563D0:"Movement.Unconscious",
 0x4672C0:"MovementHandeler.AlignToVector",
 0x41FB00:"Actor.TweakAllRBs",
 0x41FEE0:"Actor.TweakRB",
 0x432030:"BodyHandelerV2.SetupRigidbodys",
 0x432690:"BodyHandelerV2.RigidbodySettings",
}
for rva, label in TARGETS.items():
    start_off = rva2off(rva)
    nrva, _ = next_end(rva)
    end_off = rva2off(nrva) if nrva else start_off + 0x2000
    if start_off is None:
        print(f"== {label} NO FILE OFFSET"); continue
    size = end_off - start_off
    if size <= 0 or size > 0x8000: size = 0x2000
    code = data[start_off:start_off+size]
    calls = []
    floats = {}
    try:
        insns = list(md.disasm(code, BASE + rva))
    except Exception as e:
        print(f"== {label} DISASM ERR {e}"); continue
    for ins in insns:
        if ins.mnemonic == "call":
            try:
                tgt = int(ins.op_str, 16)
                trva = tgt - BASE
                calls.append(rmap.get(trva, f"sub_{trva:X}"))
            except Exception:
                calls.append("call " + ins.op_str)
        # rip-relative memory operands
        for op in ins.operands:
            if op.type == X86_OP_MEM and op.mem.base == X86_REG_RIP:
                tva = ins.address + ins.size + op.mem.disp
                trva = tva - BASE
                fo = rva2off(trva)
                if fo is not None and 0 <= fo < len(data) - 4:
                    try:
                        f = struct.unpack_from("<f", data, fo)[0]
                        d = struct.unpack_from("<d", data, fo)[0]
                        key = (trva, ins.mnemonic)
                        floats[key] = (f, d)
                    except Exception: pass
    print(f"===== {label} RVA={rva:X} size={size} insns={len(insns)} =====")
    print("  CALLS:")
    seen = set()
    for c in calls:
        if c not in seen:
            seen.add(c)
            print("    " + c)
    print("  FLOATS (rip-relative loads):")
    for (trva, mnem), (f, d) in sorted(floats.items()):
        if f == f and abs(f) < 1e7:  # not nan, sane range
            print(f"    [{mnem}] RVA {trva:X}: f32={f:.6g} f64={d:.6g}")
