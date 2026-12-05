#!/usr/bin/env python3
"""build_outputs.py — build ranked_gap193.json + batches/ + REPORT.md.

Inputs: results_merged.jsonl (193 scan rows), render_list.csv (191 flagged),
eyecheck.jsonl (adjudications, one per flagged file).
Outputs: ranked_gap193.json, batches/gap_fix_bNN.csv, REPORT.md.

Fix classes: crush-morph / crush-lateral / crush-renorm / poke-inflate /
poke-tighten / graft-cleanup / clean / adjudicated-artifact.
Seam observations are recorded as seam_note (S1 owns the seam fix queue).
"""
import collections, csv, json, os

WD = os.path.dirname(os.path.abspath(__file__))
FIX_ORDER = ["graft-cleanup", "rig-reframe", "texture-uv", "missing-garment",
             "crush-morph", "crush-lateral",
             "crush-renorm", "poke-inflate", "poke-tighten"]

# eyecheck fix values -> ranked fix classes
FIX_MAP = {
    None: None,
    "poke-tighten": "poke-tighten",
    "poke-inflate": "poke-inflate",
    "other-graft": "graft-cleanup",
    "graft-cleanup": "graft-cleanup",
    "crush-morph": "crush-morph",
    "crush-lateral": "crush-lateral",
    "crush-renorm": "crush-renorm",
    "rig-reframe": "rig-reframe",
    "texture-uv": "texture-uv",
    "missing-garment": "missing-garment",
}


def gate_vals(g):
    c1d, c2d, c3d = g["c1_detail"], g["c2_detail"], g["c3_detail"]
    return {
        "c1": g["c1"],
        "c1_taper": c1d.get("taper"),
        "c1_dip": c1d.get("dip"),
        "c1_H": c1d.get("H"),
        "c1_reason": c1d.get("reason"),
        "c2": g["c2"],
        "c2_shoulder_frac": c2d.get("shoulder_frac"),
        "c2_reason": c2d.get("reason"),
        "c3": g["c3"],
        "c3_min_sum": c3d.get("min_sum"),
        "c3_max_sum": c3d.get("max_sum"),
        "c3_n_bad": c3d.get("n_bad"),
    }


def main():
    scan = {}
    for l in open(os.path.join(WD, "results_merged.jsonl")):
        r = json.loads(l)
        scan[r["shipped"]] = r
    eye = {}
    for l in open(os.path.join(WD, "eyecheck.jsonl")):
        e = json.loads(l)
        eye[e["shipped"]] = e
    rl = list(csv.DictReader(open(os.path.join(WD, "render_list.csv"))))
    flagged = {r["shipped"] for r in rl}
    slug = {r["shipped"]: r["slug"] for r in rl}
    slug["assets/characters/pablo/pablo_minotaur.glb"] = "pablo__pablo_minotaur"
    slug["assets/models/2k26/tank_shackle/tank_shackle.glb"] = "2k26__tank_shackle__tank_shackle"

    ranked = []
    missing_eye = []
    for ship, r in scan.items():
        p = r["poke"]
        e = eye.get(ship)
        entry = {
            "shipped": ship,
            "slug": slug.get(ship),
            "characters": r.get("characters"),
            "size": r.get("size"),
            "meshopt": r.get("meshopt"),
            **gate_vals(r["gate"]),
            "probe_flag": r["probe"]["flag"],
            "probe_max_above_150": r["probe"]["max_above_150"],
            "probe_worst_band": r["probe"]["worst_band"],
            "poke_status": p["status"],
            "poke_n_exposed": p.get("n_exposed", 0),
            "poke_regions": p.get("regions", {}),
            "poke_diagnosis": p.get("diagnosis"),
            "poke_worst_garments": p.get("worst_garments", []),
            "poke_reason": p.get("reason"),
        }
        if e is None:
            if ship in flagged:
                missing_eye.append(ship)
                entry["eye_verdict"] = "PENDING"
                entry["eye_notes"] = None
                entry["fix"] = None
                entry["fix_class"] = "pending"
            else:
                entry["eye_verdict"] = "not-flagged"
                entry["eye_notes"] = ("Not flagged for eye-check: gates PASS, "
                                      "probe clear, poke SKIP (no skin/garment prims).")
                entry["fix"] = False
                entry["fix_class"] = "clean"
        else:
            entry["eye_verdict"] = e["verdict"]
            entry["eye_notes"] = e["notes"]
            entry["seam_note"] = e.get("seam_note")
            if e["verdict"] == "visible-defect":
                fc = FIX_MAP.get(e.get("fix"))
                if fc is None:
                    raise SystemExit(f"visible-defect without mappable fix: {ship} fix={e.get('fix')}")
                entry["fix"] = True
                entry["fix_class"] = fc
            else:
                entry["fix"] = False
                entry["fix_class"] = "adjudicated-artifact"
        ranked.append(entry)

    # worst-first: fix files first (by class severity, then exposed count),
    # then artifacts by exposed count.
    def rank_key(en):
        fix_rank = FIX_ORDER.index(en["fix_class"]) if en["fix_class"] in FIX_ORDER else 99
        return (0 if en["fix"] else 1, fix_rank, -en["poke_n_exposed"])
    ranked.sort(key=rank_key)
    with open(os.path.join(WD, "ranked_gap193.json"), "w") as f:
        json.dump(ranked, f, indent=1)

    # batches: fix files only, 15-25 per batch, grouped by fix class.
    fix = [en for en in ranked if en["fix"]]
    os.makedirs(os.path.join(WD, "batches"), exist_ok=True)
    for old in os.listdir(os.path.join(WD, "batches")):
        os.remove(os.path.join(WD, "batches", old))
    batches = []
    buf, buf_class = [], None
    for en in fix:
        if buf and (len(buf) >= 25 or (buf_class != en["fix_class"] and len(buf) >= 15)):
            batches.append(buf)
            buf, buf_class = [], None
        if not buf:
            buf_class = en["fix_class"]
        buf.append(en)
    if buf:
        batches.append(buf)
    batch_files = []
    for i, b in enumerate(batches, 1):
        fn = f"gap_fix_b{i:02d}.csv"
        with open(os.path.join(WD, "batches", fn), "w", newline="") as f:
            w = csv.writer(f)
            w.writerow(["shipped", "slug", "fix_class", "c1", "c2", "c3",
                        "poke_n_exposed", "poke_regions", "poke_diagnosis", "eye_notes"])
            for en in b:
                w.writerow([en["shipped"], en["slug"], en["fix_class"], en["c1"],
                            en["c2"], en["c3"], en["poke_n_exposed"],
                            json.dumps(en["poke_regions"]), en["poke_diagnosis"],
                            en["eye_notes"]])
        batch_files.append((fn, len(b), collections.Counter(x["fix_class"] for x in b)))

    # summary
    vc = collections.Counter(en["eye_verdict"] for en in ranked)
    fc = collections.Counter(en["fix_class"] for en in ranked)
    print(f"ranked: {len(ranked)} entries, missing eye-check: {len(missing_eye)}")
    print("eye verdicts:", dict(vc))
    print("fix classes:", dict(fc))
    print("fix queue:", len(fix), "files in", len(batch_files), "batches")
    for fn, n, c in batch_files:
        print(f"  {fn}: {n} files {dict(c)}")
    if missing_eye:
        print("MISSING EYE-CHECK:")
        for s in missing_eye:
            print("  ", s)
    return ranked, fix, batch_files, missing_eye


if __name__ == "__main__":
    main()
