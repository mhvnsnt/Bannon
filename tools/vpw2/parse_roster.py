#!/usr/bin/env python3
"""Parse VPW2 roster data: WrestlerDefs @ ROM 0x3FBE4 (20 B records),
DefaultCostumes = file 0x006B (49 B records), names = file 0x006C
(AkiText). Match the 25 No Mercy hidden wrestlers by moveset content.

No Mercy hidden movesets: ~/workspace/no-mercy-reextract/full-rom/extracted/
misc/wrestler-movesets-params.json, fids 0x2a6-0x2be (184 B each).
"""
import json, os, struct, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vpw2ft import FileTable, load_rom, WRESTLER_DEFS  # noqa: E402

COSTUME_FIELDS = [
    "BodyType", "SkinColor", "RingAttire", "RingAttireColor1",
    "RingAttireColor2", "UpperAttire", "UpperAttireColor1",
    "UpperAttireColor2", "EntranceAttire", "EntranceAttireColor1",
    "EntranceAttireColor2", "EntranceWeapon", "Gloves", "GlovesColor1",
    "GlovesColor2", "Tattoo", "Wristband", "WristbandColor",
    "LeftElbowPad", "LeftElbowPadColor", "RightElbowPad",
    "RightElbowPadColor", "LeftKneePad", "LeftKneePadColor",
    "RightKneePad", "RightKneePadColor", "Boots", "BootsColor1",
    "BootsColor2", "Mask", "HeadShape", "Unknown1", "FaceNumber",
    "HairType", "HairColor", "FrontHair", "Unknown2", "FacialHair",
    "Facepaint", "Accessory", "MaskHeadShape", "MaskNumber",
    "MaskColor1", "MaskColor2", "MaskColor3", "MaskColor4",
    "MaskHairType", "MaskAccessory1", "MaskAccessory2",
]
assert len(COSTUME_FIELDS) == 49


def parse_defs(data, max_n=400):
    defs = []
    for i in range(max_n):
        o = WRESTLER_DEFS + i * 20
        rec = data[o:o + 20]
        if len(rec) < 20:
            break
        id4, id2 = struct.unpack('>HH', rec[0:4])
        theme, namecall, height, weight, v1, v2 = rec[4:10]
        mv, pr, ap, pf = struct.unpack('>HHHH', rec[10:18])
        pad = struct.unpack('>H', rec[18:20])[0]
        defs.append({"index": i, "id4": id4, "id2": id2,
                     "theme": theme, "namecall": namecall,
                     "height_cm": height + 150, "weight_kg": weight + 70,
                     "voice1": v1, "voice2": v2,
                     "moveset": mv, "params": pr,
                     "appearance": ap, "profile": pf, "pad": pad})
    return defs


def parse_costumes(dec):
    n = len(dec) // 49
    out = []
    for i in range(n):
        rec = dec[i * 49:(i + 1) * 49]
        out.append(dict(zip(COSTUME_FIELDS, rec)))
    return out, len(dec) % 49


def parse_akitext(dec):
    if len(dec) < 2:
        return []
    table_size = struct.unpack('>H', dec[0:2])[0]
    ptrs = []
    for o in range(0, table_size, 2):
        p = struct.unpack('>H', dec[o:o + 2])[0]
        if p:
            ptrs.append(p)
    entries = []
    for p in ptrs:
        if p >= len(dec):
            entries.append(None)
            continue
        j = dec.find(b'\x00', p)
        raw = dec[p:] if j < 0 else dec[p:j]
        entries.append(raw.decode('shift_jis', 'replace'))
    return entries


def main():
    data = load_rom()
    ft = FileTable(data)
    out = {}

    # --- defs: find the valid count (moveset must be a real moveset file) ---
    # VPW2 moveset files: labeled "Wrestler Moveset XXXX" in VPW2.txt
    import re
    moveset_fids = set()
    for l in open('/home/hatch/workspace/no-mercy-reextract/full-rom/reference/vpwstudio/VPWStudio/VPWStudio/FileTableDB/VPW2.txt'):
        m = re.match(r'([0-9A-Fa-f]{2,})=Binary;Wrestler Moveset', l.strip())
        if m:
            moveset_fids.add(int(m.group(1), 16))
    print(f"VPW2 moveset files: {len(moveset_fids)}")

    defs = parse_defs(data)
    # valid def: moveset in moveset_fids (or 0 for empty slots)
    n_valid = 0
    for d in defs:
        if d["moveset"] in moveset_fids:
            n_valid = d["index"] + 1
    print(f"defs: last valid index {n_valid - 1} (of {len(defs)} parsed)")
    valid = defs[:n_valid]
    # show the tail: are there zero records after?
    zeros = sum(1 for d in defs[n_valid:] if d["moveset"] == 0 and d["id4"] == 0)
    print(f"trailing all-zero-ish defs: {zeros}")
    out["defs"] = valid

    # --- costumes ---
    cdec = ft.get_decoded(0x6B)
    costumes, rem = parse_costumes(cdec)
    print(f"costume file 0x006B: decoded {len(cdec)} bytes -> {len(costumes)} records, remainder {rem}")
    out["costumes"] = costumes

    # --- names ---
    ndec = ft.get_decoded(0x6C)
    names = parse_akitext(ndec)
    print(f"names file 0x006C: decoded {len(ndec)} bytes -> {len(names)} strings")
    out["names"] = names
    print("first 20 names:", names[:20])

    # --- attach names + costumes to defs ---
    for d in valid:
        d["name"] = names[d["profile"]] if d["profile"] < len(names) else None
        d["costume"] = costumes[d["appearance"]] if d["appearance"] < len(costumes) else None

    # --- match the 25 via moveset content ---
    nm = json.load(open('/home/hatch/workspace/no-mercy-reextract/full-rom/extracted/misc/wrestler-movesets-params.json'))
    hidden = [e for e in nm['movesets'] if 0x2a6 <= int(e['file_id'], 16) <= 0x2be]
    print(f"\nNo Mercy hidden movesets: {len(hidden)}")
    # VPW2 moveset contents
    vpw2_ms = {}
    for fid in moveset_fids:
        vpw2_ms[fid] = ft.get_decoded(fid)
    matches = {}
    for e in hidden:
        nm_hex = e['hex']
        # find VPW2 moveset with identical bytes
        found = None
        for fid, content in vpw2_ms.items():
            if content.hex() == nm_hex:
                found = fid
                break
        matches[e['label']] = found
        print(f"  {e['label']:55s} -> VPW2 moveset {found if found is None else hex(found)}")

    # map matched movesets to VPW2 defs
    print("\n=== the 25 in VPW2 ===")
    result25 = []
    for label, fid in matches.items():
        if fid is None:
            result25.append({"nm_label": label, "vpw2_moveset": None})
            continue
        ds = [d for d in valid if d["moveset"] == fid]
        for d in ds:
            c = d["costume"] or {}
            result25.append({"nm_label": label, "vpw2_moveset": hex(fid),
                             "def_index": d["index"], "id4": hex(d["id4"]),
                             "name": d["name"], "profile": d["profile"],
                             "appearance": d["appearance"],
                             "height_cm": d["height_cm"],
                             "weight_kg": d["weight_kg"],
                             "BodyType": c.get("BodyType"),
                             "SkinColor": c.get("SkinColor"),
                             "FaceNumber": c.get("FaceNumber"),
                             "HairType": c.get("HairType"),
                             "HairColor": c.get("HairColor"),
                             "FrontHair": c.get("FrontHair"),
                             "FacialHair": c.get("FacialHair"),
                             "Facepaint": c.get("Facepaint"),
                             "Accessory": c.get("Accessory"),
                             "Mask": c.get("Mask"),
                             "MaskNumber": c.get("MaskNumber"),
                             "HeadShape": c.get("HeadShape"),
                             "RingAttire": c.get("RingAttire"),
                             "UpperAttire": c.get("UpperAttire"),
                             "Boots": c.get("Boots"),
                             "Gloves": c.get("Gloves")})
            print(f"  {label[:50]:50s} def#{d['index']:3d} name={d['name']!r} BT={c.get('BodyType')} Face={c.get('FaceNumber')} Hair={c.get('HairType')} Mask={c.get('Mask')}")
    out["hidden25"] = result25

    json.dump(out, open('/home/hatch/workspace/vpw2-hidden25-renders/roster.json', 'w'), indent=1, ensure_ascii=False)
    print("\nwrote roster.json")


if __name__ == '__main__':
    main()
