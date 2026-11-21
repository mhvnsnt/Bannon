#!/usr/bin/env python3
"""Parse VPW64 roster + body types + costumes + heads from the ROM.

Structures (VPWStudio):
- WrestlerDefs @ 0x49438: POINTER TABLE (106 entries) -> WrestlerDefinition_Early
  (24 B: Unknown1 u16, WrestlerID4 u16, WrestlerID2 u8, Flags1 u8, Unknown2 u16,
   Name/Profile/Height/Weight pointers u32; strings are Shift-JIS, NUL-term).
- BodyTypeDefs @ 0x2FCE4: 44 pointers -> BodyModelDef_Early (18 u16be: 17 model
  file IDs + terminator).
- WrestlerBodyDefs @ 0x2FF74 (212 B): dumped as u16[106] and u32[53] for analysis.
- HeadDefs @ 0x31A44: pointer -> list of 106 wrestler pointers -> each a
  NUL-terminated list of MaskDef_Early pointers (24 B: Neck/Head/Extra model,
  Neck/Head/Extra/RippedMask palette+texture, SkinColor).
- Costume tables (pointer tables; Small/Medium/Large are DOUBLE-indirect,
  Saladin/Baba/Judoka/Female/Unused are single-indirect) -> CostumeDef_Early
  (80 B: Unknown u8, BodyType u8, palette/texture u16 pairs per part).
- WrestlerDefaultCostumeDefs @ 0x3F038: 106 sequential DefaultCostumeData
  (4 x 4-byte entries + Unknown1 u16 + optional 8 B ExtraData + Unknown2 u16).
- WrestlerDefaultCostumePointers @ 0x3F8B0: 106 pointers (cross-check).

Pointer conversion (Z64Rom.PointerToRom): (ptr & 0x0FFFFFFF) + 0xC00.

Usage: parse_vpw64.py [--out roster_vpw64.json]
Prints the 12 target wrestlers + a full roster dump to JSON.
"""
import json, os, struct, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vpw64ft import load_rom, ptr_to_rom

ROM = load_rom()

WRESTLER_DEFS = 0x49438
N_WRESTLERS = 106
BODY_TYPE_DEFS = 0x2FCE4
N_BODY_TYPES = 44
WRESTLER_BODY_DEFS = 0x2FF74
HEAD_DEFS = 0x31A44
DEFAULT_COSTUMES = 0x3F038
DEFAULT_COSTUME_PTRS = 0x3F8B0
HEIGHT_TABLE = 0x2FD94

COSTUME_TABLES = [
    # (name, addr, count_by_length, count_by_const, double_indirect)
    ('Small',   0x3EE40, 126, 126, True),
    ('Medium',  0x36EC0,  96,  96, True),
    ('Large',   0x32CF0,  21,  18, True),
    ('Saladin', 0x31B58,   3,   2, False),
    ('Baba',    0x31C08,   2,   1, False),
    ('Judoka',  0x31CB4,   2,   1, False),
    ('Female',  0x31D60,   2,   1, False),
    ('Unused',  0x31EAC,   4,   4, False),
]

TARGETS = {
    'onita': 'Onita', 'shinzaki': 'Shinzaki', 'tenzan': 'Tenzan',
    'tenryu': 'Tenryu', 'brody': 'Brody', 'yamazaki': 'Yamazaki',
    'chono': 'Chono', 'hashimoto': 'Hashimoto', 'maeda': 'Maeda',
    'hayabusa': 'Hayabusa', 'mil_mascaras': 'Mascaras', 'sasuke': 'Sasuke',
}


def u16be(off):
    return struct.unpack('>H', ROM[off:off + 2])[0]


def u32be(off):
    return struct.unpack('>I', ROM[off:off + 4])[0]


def cstr(off, enc='euc_jp'):
    end = ROM.index(b'\x00', off)
    try:
        return ROM[off:end].decode(enc)
    except UnicodeDecodeError:
        return ROM[off:end].decode(enc, errors='replace')


def parse_wrestlers():
    out = []
    for i in range(N_WRESTLERS):
        ptr = u32be(WRESTLER_DEFS + i * 4)
        addr = ptr_to_rom(ptr)
        if addr + 24 > len(ROM):
            out.append({'index': i, 'ptr': ptr, 'error': 'ptr out of range'})
            continue
        unk1, id4 = u16be(addr), u16be(addr + 2)
        id2, flags = ROM[addr + 4], ROM[addr + 5]
        unk2 = u16be(addr + 6)
        nptr, pptr, hptr, wptr = (u32be(addr + 8), u32be(addr + 12),
                                  u32be(addr + 16), u32be(addr + 20))
        try:
            name = cstr(ptr_to_rom(nptr))
        except ValueError:
            name = None
        try:
            height = cstr(ptr_to_rom(hptr))
        except ValueError:
            height = None
        try:
            weight = cstr(ptr_to_rom(wptr))
        except ValueError:
            weight = None
        out.append({'index': i, 'ptr': f'{ptr:08X}', 'rom_addr': f'{addr:06X}',
                    'unknown1': unk1, 'id4': f'{id4:04X}', 'id2': id2,
                    'flags': flags, 'unknown2': unk2, 'name': name,
                    'height': height, 'weight': weight})
    return out


def parse_body_types():
    fields = ['pelvis', 'stomach', 'chest', 'l_shin', 'l_thigh', 'l_foot',
              'l_palm', 'l_fingers', 'l_forearm', 'l_upperarm', 'r_shin',
              'r_thigh', 'r_foot', 'r_forearm', 'r_palm', 'r_fingers',
              'r_upperarm']
    out = []
    for i in range(N_BODY_TYPES):
        ptr = u32be(BODY_TYPE_DEFS + i * 4)
        addr = ptr_to_rom(ptr)
        vals = [u16be(addr + j * 2) for j in range(18)]
        d = dict(zip(fields, vals[:17]))
        d['terminator'] = vals[17]
        d['ptr'] = f'{ptr:08X}'
        d['rom_addr'] = f'{addr:06X}'
        d['index'] = i
        out.append(d)
    return out


def parse_mask_defs():
    """HeadDefs -> first ptr -> list of 106 wrestler ptrs -> each a list of
    MaskDef ptrs terminated by 0. Returns {wrestler_index: [maskdefs]}."""
    list_ptr = u32be(HEAD_DEFS)
    list_addr = ptr_to_rom(list_ptr)
    out = {}
    fields = ['neck_model', 'head_model', 'extra_model', 'neck_pal',
              'neck_tex', 'head_pal', 'head_tex', 'extra_pal', 'extra_tex',
              'ripped_pal', 'ripped_tex', 'skin_color']
    for i in range(N_WRESTLERS):
        wptr = u32be(list_addr + i * 4)
        waddr = ptr_to_rom(wptr)
        defs = []
        j = 0
        while True:
            mptr = u32be(waddr + j * 4)
            if mptr == 0:
                break
            maddr = ptr_to_rom(mptr)
            vals = [u16be(maddr + k * 2) for k in range(12)]
            d = dict(zip(fields, vals))
            d['ptr'] = f'{mptr:08X}'
            defs.append(d)
            j += 1
            if j > 32:  # sanity cap
                break
        out[i] = defs
    return out


def parse_costume_tables():
    fields = ['pelvis_pal', 'pelvis_tex', 'stomach_pal', 'stomach_tex',
              'chest_pal', 'chest_tex',
              'l_boot_pal', 'l_boot_tex', 'l_leg_pal', 'l_leg_tex',
              'l_foot_pal', 'l_foot_tex', 'l_palm_pal', 'l_palm_tex',
              'l_fingers_pal', 'l_fingers_tex', 'l_forearm_pal',
              'l_forearm_tex', 'l_upperarm_pal', 'l_upperarm_tex',
              'r_boot_pal', 'r_boot_tex', 'r_leg_pal', 'r_leg_tex',
              'r_foot_pal', 'r_foot_tex', 'r_forearm_pal', 'r_forearm_tex',
              'r_palm_pal', 'r_palm_tex', 'r_fingers_pal', 'r_fingers_tex',
              'r_upperarm_pal', 'r_upperarm_tex',
              'l_footbottom_pal', 'l_footbottom_tex',
              'r_footbottom_pal', 'r_footbottom_tex']
    out = {}
    for name, addr, n_len, n_const, dbl in COSTUME_TABLES:
        entries = []
        for i in range(n_len):
            ptr = u32be(addr + i * 4)
            if ptr == 0:
                entries.append({'index': i, 'ptr': 0, 'null': True})
                continue
            caddr = ptr_to_rom(ptr)
            if dbl:
                ptr2 = u32be(caddr)
                if ptr2 == 0:
                    entries.append({'index': i, 'ptr': f'{ptr:08X}',
                                    'null2': True})
                    continue
                caddr = ptr_to_rom(ptr2)
            unk, bt = ROM[caddr], ROM[caddr + 1]
            vals = [u16be(caddr + 2 + k * 2) for k in range(38)]
            term = u16be(caddr + 2 + 38 * 2)
            d = dict(zip(fields, vals))
            d.update({'index': i, 'unknown': unk, 'body_type': bt,
                      'terminator': term, 'ptr': f'{ptr:08X}',
                      'rom_addr': f'{caddr:06X}'})
            entries.append(d)
        out[name] = entries
    return out


def parse_default_costumes():
    """Sequential parse of 106 DefaultCostumeData at 0x3F038."""
    out = []
    off = DEFAULT_COSTUMES
    for i in range(N_WRESTLERS):
        costumes = []
        for c in range(4):
            costumes.append({'head': ROM[off], 'costume': ROM[off + 1],
                             'color1': ROM[off + 2], 'color2': ROM[off + 3]})
            off += 4
        unk1 = u16be(off)
        off += 2
        extra = None
        if unk1 != 0:
            extra = ROM[off:off + 8].hex()
            off += 8
        unk2 = u16be(off)
        off += 2
        out.append({'index': i, 'costumes': costumes, 'unknown1': unk1,
                    'extra': extra, 'unknown2': unk2})
    return out, off


def main():
    wrestlers = parse_wrestlers()
    body_types = parse_body_types()
    masks = parse_mask_defs()
    costumes = parse_costume_tables()
    def_costumes, end_off = parse_default_costumes()

    # WrestlerBodyDefs raw dumps
    wbd_u16 = [u16be(WRESTLER_BODY_DEFS + i * 2) for i in range(106)]
    wbd_u32 = [u32be(WRESTLER_BODY_DEFS + i * 4) for i in range(53)]
    height_table = [u16be(HEIGHT_TABLE + i * 2) for i in range(10)]

    # default costume pointers cross-check
    dc_ptrs = [u32be(DEFAULT_COSTUME_PTRS + i * 4) for i in range(N_WRESTLERS)]
    dc_rom = [ptr_to_rom(p) for p in dc_ptrs]

    out_path = sys.argv[sys.argv.index('--out') + 1] if '--out' in sys.argv else None
    data = {
        'wrestlers': wrestlers,
        'body_types': body_types,
        'mask_defs': {str(k): v for k, v in masks.items()},
        'costume_tables': costumes,
        'default_costumes': def_costumes,
        'default_costumes_end': f'{end_off:06X}',
        'wrestler_body_defs_u16': wbd_u16,
        'wrestler_body_defs_u32': [f'{v:08X}' for v in wbd_u32],
        'height_table_u16': height_table,
        'default_costume_ptrs': [f'{p:08X}' for p in dc_ptrs],
        'default_costume_ptrs_rom': [f'{a:06X}' for a in dc_rom],
    }
    if out_path:
        json.dump(data, open(out_path, 'w'), indent=1, ensure_ascii=False)
        print(f'wrote {out_path}')

    # --- report ---
    print(f'--- wrestlers ({len(wrestlers)}) ---')
    n_named = sum(1 for w in wrestlers if w.get('name'))
    print(f'named: {n_named}')
    for w in wrestlers:
        if w.get('name'):
            print(f"  [{w['index']:3d}] id2={w['id2']:3d} id4={w['id4']} "
                  f"flags={w['flags']:02X} {w['name']}  h={w['height']} w={w['weight']}")
    print(f'--- default costumes end: {end_off:06X} (pointers table @ 0x3F8B0) ---')
    print(f'--- WrestlerBodyDefs u16 (first 20): {wbd_u16[:20]} ---')
    print(f'--- height table u16: {height_table} ---')
    print(f'--- mask def counts per wrestler: min={min(len(v) for v in masks.values())} '
          f'max={max(len(v) for v in masks.values())} ---')
    for name, tab in costumes.items():
        nulls = sum(1 for e in tab if e.get('null') or e.get('null2'))
        bts = sorted({e['body_type'] for e in tab if 'body_type' in e})
        print(f'costumes {name}: {len(tab)} entries, {nulls} null, body_types={bts}')


if __name__ == '__main__':
    main()
