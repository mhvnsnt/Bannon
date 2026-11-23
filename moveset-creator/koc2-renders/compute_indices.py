#!/usr/bin/env python3
"""Compute KoC2 model file indices for all 155 creator wrestlers with a
koc2 id. Formulas derived from the ELF drivers (see WORKLOG.md) — verified
against Nakamura (face 2149, body 5568).

Usage: compute_indices.py
Writes manifest.json in this dir.
"""
import json

ROSTERDB = "/home/hatch/workspace/koc2-vpw2-moveside/work/koc2-rosterdb.json"
CREATOR = "/home/hatch/workspace/moveset-creator-v2/app/data/roster.json"


def f_bt(body_type):
    return 6 if body_type in (4, 12) else 0


def f_sg(special_gear):
    return 3 if special_gear in (3, 6) else 0


def f_bs(body_size):
    if body_size == 0:
        return 0
    if 1 <= body_size <= 3:
        return 1
    if body_size == 4:
        return 2
    return 0


def face_index(face_id, body_type, special_gear, body_size):
    return face_id * 12 + f_bt(body_type) + f_sg(special_gear) + f_bs(body_size)


def body_index(body_type, special_gear, body_size):
    return 2 * (5 * body_type + 65 * special_gear + body_size) + 5564


def costume_index(body_type, entrance_gear, body_size):
    return 2 * (5 * body_type + 65 * (entrance_gear - 3) + body_size) + 7254


def main():
    rdb = json.load(open(ROSTERDB))["wrestlers"]
    creator = json.load(open(CREATOR))["wrestlers"]
    # sanity: Nakamura must reproduce the known files
    assert face_index(179, 0, 0, 2) == 2149, face_index(179, 0, 0, 2)
    assert body_index(0, 0, 2) == 5568, body_index(0, 0, 2)

    out = []
    for c in creator:
        kid = c.get("koc2")
        if kid is None:
            continue
        w = rdb[kid]
        assert w["id"] == kid
        # default variant = type 1 (first variant)
        v = next(v for v in w["variants"] if v["type"] == 1)
        a = v["appearance"]

        def aid(field):
            return a[field]["id"]

        face = aid("face")
        bt = aid("body_type")
        bs = aid("body_size")
        sg = aid("special_gear")
        eg = aid("entrance_gear")
        entry = {
            "roster_id": c["id"],
            "name": c["name"],
            "koc2_id": kid,
            "rosterdb_name_en": w["name"]["en_western"],
            "height_cm": v["height_cm"],
            "face_id": face,
            "body_type": bt,
            "body_size": bs,
            "special_gear": sg,
            "entrance_gear": eg,
            "entrance_face_id": aid("entrance_face"),
            "face_file": face_index(face, bt, sg, bs),
            "body_file": body_index(bt, sg, bs),
            "costume_file": costume_index(bt, eg, bs) if eg >= 3 else None,
        }
        out.append(entry)

    # name cross-check: creator name vs rosterdb name (loose — given/surname order)
    mism = []
    for e in out:
        cn = e["name"].lower().replace(" ", "")
        rn = e["rosterdb_name_en"].lower().replace(" ", "")
        if cn != rn:
            mism.append((e["roster_id"], e["name"], e["rosterdb_name_en"]))
    print(f"wrestlers: {len(out)}")
    print(f"distinct face files: {len(set(e['face_file'] for e in out))}")
    print(f"distinct body files: {len(set(e['body_file'] for e in out))}")
    print(f"with costume: {sum(1 for e in out if e['costume_file'] is not None)}")
    print(f"distinct costume files: {len(set(e['costume_file'] for e in out if e['costume_file']))}")
    print(f"name mismatches (creator vs rosterdb): {len(mism)}")
    for m in mism[:20]:
        print("  ", m)
    json.dump(out, open("manifest.json", "w"), indent=1, ensure_ascii=False)
    print("wrote manifest.json")


if __name__ == "__main__":
    main()
