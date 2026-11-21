#!/usr/bin/env python3
"""Parse WCW/nWo Revenge roster: wrestler defs, names, default costumes.

Revenge NTSC-U constants (VPWStudio DefaultGameData.cs):
- WrestlerDefs @ 0x3ADEC, 24-byte records (GameSpecific/Revenge/WrestlerDefinition.cs)
- WrestlerDefaultCostumeDefs @ 0x36D04 (0x4A0 bytes; likely def_index*4+attire, 4-byte entries)
- WrestlerDefaultCostumePointers @ 0x371A8 (360 bytes = 90 u32 pointers)
- BodyTypeDefs @ 0x323F0 (208 bytes = 52 pointers -> BodyModelDef_Early, 18 u16 each)
- CostumeDefs @ 0x36AA4 (592 bytes; (592/4)-1 = 147 pointers -> 3-pointer lists -> CostumeDef, 72 bytes)
- HeadDefs @ 0x33744 (40 bytes)
- WrestlerHeightTable @ 0x324C0 (32 bytes)
"""
import struct, sys

ROM = '/home/hatch/workspace/vpw2-hidden25-renders/roms/WCW-nWo Revenge (Unlocked).z64'
WDEF = 0x3ADEC
DEF_LEN = 24
COSTUME_DEFS = 0x36D04
COSTUME_DEF_LEN = 0x4A0
BODYTYPE_DEFS = 0x323F0
COSTUMES = 0x36AA4
HEIGHT_TABLE = 0x324C0


def ptr_to_rom(p):
    # VPWStudio Z64Rom.PointerToRom: (ptr & 0x0FFFFFFF) + 0xC00
    return (p & 0x0FFFFFFF) + 0xC00


def read_cstr(data, off, encoding='ascii'):
    end = data.index(b'\x00', off)
    return data[off:end].decode(encoding, errors='replace')


def parse_defs(data, max_n=170):
    # WrestlerDefs @ 0x3ADEC is a POINTER TABLE (verified: entries are
    # 0x8003xxxx pointers); each points to a 24-byte WrestlerDefinition.
    defs = []
    for i in range(max_n):
        p = struct.unpack('>I', data[WDEF + i * 4:WDEF + i * 4 + 4])[0]
        if p == 0:
            continue
        o = ptr_to_rom(p)
        rec = data[o:o + DEF_LEN]
        if len(rec) < DEF_LEN:
            continue
        id4, id2, unk1, unk2, unk3 = struct.unpack('>HBBHH', rec[0:8])
        name_ptr, h_ptr, w_ptr = struct.unpack('>III', rec[8:20])
        unk4, mgr, unk5, unk6 = rec[20:24]
        np = ptr_to_rom(name_ptr)
        if not (0 < np < len(data) - 1) or id4 == 0:
            continue
        try:
            name = read_cstr(data, np)
        except ValueError:
            continue
        if not name or not all(32 <= ord(c) < 127 for c in name):
            continue
        try:
            height = read_cstr(data, ptr_to_rom(h_ptr))
            weight = read_cstr(data, ptr_to_rom(w_ptr))
        except ValueError:
            height = weight = ''
        defs.append(dict(index=i, id4=id4, id2=id2, name=name,
                         height_str=height, weight_str=weight,
                         manager=mgr))
    return defs


def parse_bodytypes(data):
    """BodyTypeDefs pointer table -> list of 17 model fids per body type."""
    out = []
    for i in range(52):
        p = struct.unpack('>I', data[BODYTYPE_DEFS + i * 4:BODYTYPE_DEFS + i * 4 + 4])[0]
        off = ptr_to_rom(p)
        vals = struct.unpack('>18H', data[off:off + 36])
        out.append(vals[:17])
    return out


def parse_costumes(data):
    """CostumeDefs pointer table -> list of CostumeDef dicts (72 bytes each)."""
    out = []
    for i in range(147):
        p = struct.unpack('>I', data[COSTUMES + i * 4:COSTUMES + i * 4 + 4])[0]
        off = ptr_to_rom(p)
        # first pointer of the 3-pointer list
        p2 = struct.unpack('>I', data[off:off + 4])[0]
        off2 = ptr_to_rom(p2)
        rec = data[off2:off2 + 72]
        unk, bt = rec[0], rec[1]
        vals = struct.unpack('>35H', rec[2:72])
        out.append(dict(unknown=unk, body_type=bt & 0x7F, body_flag=bt & 0x80,
                        pelvis_pal=vals[0], pelvis_tex=vals[1],
                        stomach_pal=vals[2], stomach_tex=vals[3],
                        chest_pal=vals[4], chest_tex=vals[5],
                        # left side: boot, leg, foot, palm, fingers, forearm, upperarm
                        l_boot_pal=vals[6], l_boot_tex=vals[7],
                        l_leg_pal=vals[8], l_leg_tex=vals[9],
                        l_foot_pal=vals[10], l_foot_tex=vals[11],
                        l_palm_pal=vals[12], l_palm_tex=vals[13],
                        l_fingers_pal=vals[14], l_fingers_tex=vals[15],
                        l_forearm_pal=vals[16], l_forearm_tex=vals[17],
                        l_uarm_pal=vals[18], l_uarm_tex=vals[19],
                        # right side (ReadData order!): boot, leg, foot,
                        # FOREARM, palm, fingers, upperarm
                        r_boot_pal=vals[20], r_boot_tex=vals[21],
                        r_leg_pal=vals[22], r_leg_tex=vals[23],
                        r_foot_pal=vals[24], r_foot_tex=vals[25],
                        r_forearm_pal=vals[26], r_forearm_tex=vals[27],
                        r_palm_pal=vals[28], r_palm_tex=vals[29],
                        r_fingers_pal=vals[30], r_fingers_tex=vals[31],
                        r_uarm_pal=vals[32], r_uarm_tex=vals[33]))
    return out


def parse_default_costumes(data, n_wrestlers):
    """Default costume entries: assumed def_index*4 + attire, 4 bytes each."""
    out = []
    for i in range(n_wrestlers * 4):
        o = COSTUME_DEFS + i * 4
        head, cos, c1, c2 = data[o:o + 4]
        out.append(dict(head=head, costume=cos, color1=c1, color2=c2))
    return out


if __name__ == '__main__':
    data = open(ROM, 'rb').read()
    print(f"ROM: {len(data)} bytes")
    defs = parse_defs(data)
    print(f"wrestler defs: {len(defs)}")
    for d in defs:
        print(f"  {d['index']:3d} id4={d['id4']:04X} id2={d['id2']:02X} {d['name']!r} H={d['height_str']!r} W={d['weight_str']!r}")
    bts = parse_bodytypes(data)
    print(f"body types: {len(bts)}")
    print("  BT0 models:", [f"{v:04X}" for v in bts[0]])
    print("  BT1 models:", [f"{v:04X}" for v in bts[1]])
    costs = parse_costumes(data)
    print(f"costume defs: {len(costs)}")
    print("  C0:", costs[0])
    dc = parse_default_costumes(data, len(defs))
    # show default costume (attire 0) for Raven + Giant if found
    for d in defs:
        if d['name'].lower() in ('raven', 'giant', 'the giant'):
            e = dc[d['index'] * 4]
            print(f"  {d['name']}: def {d['index']} default costume head={e['head']} costume={e['costume']} colors={e['color1']:02X}/{e['color2']:02X}")
            c = costs[e['costume']]
            print(f"    -> costume def body_type={c['body_type']} chest_tex={c['chest_tex']:04X} pelvis_tex={c['pelvis_tex']:04X}")
            print(f"    -> BT{c['body_type']} models:", [f"{v:04X}" for v in bts[c['body_type']]])
