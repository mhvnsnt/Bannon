#!/usr/bin/env python3
"""Lane (b)2 — wire the 14 female refs + 5 pre-extracted models.

Builds 18 NEW model_sources.json character entries (14 female refs +
Goldust, Daniel Garcia, Eddie Guerrero, Shawn Michaels) and adds a
ring2 attire to the EXISTING KELLY_KELLY entry (the foste 2K26-stock
backport; the JOEMASHUPS mod stays the default — 336,932 tris vs the
backport's 73,139, no evidence the backport beats it).

Splices into src/data/model_sources.json + BANNON_v150.html +
BANNON_v150.src.html (resolve305 pattern: structural append, bricks
regenerated) + assets/models/2k26/index.json (the 14 STOCK female refs
only — the 5 pre-extracted are mods/backports, wave-lane pattern: they
live in assets/models/2k26/ but are NOT in the stock index, exactly like
Kelly Kelly's existing mod GLB).

Inputs: head2/ (fresh post-#366 head files) + converted-new-manifest.json
+ textured-femref/ + textured-prex/ (measured heights from the GLBs).
Outputs: out2/model_sources.json, out2/BANNON_v150.html,
out2/BANNON_v150.src.html, out2/index.json + new_chars2.json.
"""
import json
import os
import sys

W = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, W)
import build_wiring as bw

HEAD = os.path.join(W, "head4")
OUT = os.path.join(W, "out4")

FEMREFS = [
    ("260_Referee_F_00", "referee_f_00"),
    ("260_Referee_F_20", "referee_f_20"),
    ("260_Referee_F_30", "referee_f_30"),
    ("260_Referee_F_40", "referee_f_40"),
    ("260_Referee_F_50", "referee_f_50"),
    ("260_Referee_F_60", "referee_f_60"),
    ("260_Referee_F_70", "referee_f_70"),
    ("260_Referee_F_80", "referee_f_80"),
    ("260_Referee_F_90", "referee_f_90"),
    ("261_Referee_F_2_00", "referee_f_2_00"),
    ("261_Referee_F_2_10", "referee_f_2_10"),
    ("261_Referee_F_2_20", "referee_f_2_20"),
    ("261_Referee_F_2_30", "referee_f_2_30"),
    ("261_Referee_F_2_40", "referee_f_2_40"),
]

# slug, key, name, attire, label, game, archetype, hair, bio
WRESTLERS = [
    ("goldust", "GOLDUST", "Goldust", "default_attire", "Default Attire",
     "WWE 2K26 (mod)", "technician", "SHORT",
     "PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s approval. "
     "Goldust \u2014 WWE 2K26 mod character (archive.org pack; NOT 2K26 "
     "stock \u2014 modder-built for 2K26, genuine 2K26-format .mcd)."),
    ("daniel_garcia", "DANIEL_GARCIA", "Daniel Garcia", "default_attire",
     "Default Attire", "WWE 2K26 (JOEMASHUPS mod)", "technician", "SHORT",
     "PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s approval. "
     "Daniel Garcia \u2014 WWE 2K26 mod (JOEMASHUPS)."),
    ("eddie_guerrero", "EDDIE_GUERRERO", "Eddie Guerrero",
     "summerslam_2005", "Summerslam 2005", "WWE 2K26 (backport)",
     "technician", "SHORT",
     "PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s approval. "
     "Eddie Guerrero \u2014 WWE 2K26 stock geometry, backported to 2K25 "
     "by foste (Summerslam 2005 attire)."),
    ("shawn_michaels", "SHAWN_MICHAELS", "Shawn Michaels",
     "survivor_series_1997", "Survivor Series 1997",
     "WWE 2K26 (backport)", "highFlyer", "LONG",
     "PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s approval. "
     "Shawn Michaels \u2014 WWE 2K26 stock geometry, backported to 2K25 "
     "by foste (Survivor Series 1997 attire)."),
]

REF_TARGET = 1.8  # every generic ref in the scale table is 1.8 (incl. F_10)
REF_TARGET_SRC = ("generic referee template height 1.8m (same as "
                  "REFEREE_F_10 + all generic refs in the scale table; "
                  "no per-slot billed height)")
MEASURED_SRC = "measured from the GLB itself (bind pose)"


def build_new_char(slug, key, name, glb, label, game, archetype, hair,
                   bio, target, target_src, local_glb):
    height, joints = bw.glb_metrics(local_glb)
    return {
        "archetype": archetype,
        "astrology": None,
        "attires": {"ring1": {"glb": glb, "label": label}},
        "bio": bio,
        "canon_name": None,
        "default_model": glb,
        "faction": ("WWE 2K26 Officials" if "referee" in slug
                    else "WWE 2K26"),
        "key": key,
        "label": ("WWE Referee" if "referee" in slug else "WWE Superstar"),
        "legacy_default": None,
        "model_sources": [{
            "attire": label,
            "game": game,
            "glb": glb,
            "measured_height_m": height,
            "rig": "%d-joint 2K26" % joints if joints else None,
            "rigged": bool(joints),
            "scale": 1.0,
            "status": "rigged" if joints else "static-needs-rig",
        }],
        "name": name,
        "numerology": None,
        "parts": [],
        "proc": {
            "accent": 16099611,
            "attire": "TRUNKS",
            "body": {"fat": 0.15, "musc": 0.7},
            "col": 2236962,
            "hair": hair,
            "skin": 9260820,
        },
        "status": "candidate",
        "target_height_m": target,
        "target_height_source": target_src,
    }


def main():
    os.makedirs(OUT, exist_ok=True)
    manifest = json.load(open(os.path.join(W, "converted-new-manifest.json")))
    roster = json.load(open(os.path.join(HEAD, "model_sources.json"),
                            encoding="utf-8"))
    raw_old = open(os.path.join(HEAD, "model_sources.json"),
                   encoding="utf-8").read()
    # head4 ends with a trailing newline (the Cody lane's write); the
    # re-serialization matches modulo that single byte — preserve it.
    reser = json.dumps(roster, indent=2, ensure_ascii=False)
    assert reser == raw_old or reser + "\n" == raw_old, \
        "head JSON re-serialization mismatch"
    trailing_nl = "\n" if raw_old.endswith("\n") else ""
    n_old = len(roster["characters"])
    have = {c["key"] for c in roster["characters"]}

    new_chars = []
    # ---- 14 female refs ----
    for char_dir, slug in FEMREFS:
        name = bw.humanize(slug)
        key = name.upper().replace(" ", "_")
        assert key not in have, key
        glb = f"assets/models/2k26/{slug}/base.glb"
        local = os.path.join(W, "textured-femref", slug, "base.glb")
        assert os.path.exists(local), local
        bio = ("PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s "
               "approval. %s \u2014 WWE 2K26 stock model (WWE referee)."
               % name)
        new_chars.append(build_new_char(
            slug, key, name, glb, "Base Model", "WWE 2K26", "freeAgent",
            "LONG", bio, REF_TARGET, REF_TARGET_SRC, local))
    # ---- 4 new wrestlers ----
    for (slug, key, name, att, label, game, arch, hair,
         bio) in WRESTLERS:
        assert key not in have, key
        glb = f"assets/models/2k26/{slug}/{att}.glb"
        local = os.path.join(W, "textured-prex", slug, att + ".glb")
        assert os.path.exists(local), local
        height, _j = bw.glb_metrics(local)
        new_chars.append(build_new_char(
            slug, key, name, glb, label, game, arch, hair, bio,
            height, MEASURED_SRC, local))
    assert len(new_chars) == 18, len(new_chars)
    new_chars.sort(key=lambda c: c["key"])
    json.dump(new_chars,
              open(os.path.join(W, "new_chars2.json"), "w", encoding="utf-8"),
              indent=2, ensure_ascii=False)
    print(f"built {len(new_chars)} new characters")

    # ---- KELLY_KELLY: add ring2 attire (in-place edit of her entry) ----
    kelly = next(c for c in roster["characters"] if c["key"] == "KELLY_KELLY")
    kelly_glb = "assets/models/2k26/kelly_kelly/2k26_stock.glb"
    kelly_local = os.path.join(W, "textured-prex", "kelly_kelly",
                               "2k26_stock.glb")
    assert os.path.exists(kelly_local)
    assert "ring2" not in kelly["attires"], "kelly already has ring2"
    k_height, k_joints = bw.glb_metrics(kelly_local)
    kelly["attires"]["ring2"] = {"glb": kelly_glb, "label": "2K26 Stock"}
    kelly["model_sources"].append({
        "attire": "2K26 Stock",
        "game": "WWE 2K26 (backport)",
        "glb": kelly_glb,
        "measured_height_m": k_height,
        "rig": "%d-joint 2K26" % k_joints,
        "rigged": True,
        "scale": 1.0,
        "status": "rigged",
    })
    print(f"KELLY_KELLY: ring2 added ({k_height}m, {k_joints} joints); "
          f"default stays the JOEMASHUPS mod")

    merged = json.loads(json.dumps(roster))
    merged["characters"].extend(new_chars)
    assert len(merged["characters"]) == n_old + 18
    out_json = json.dumps(merged, indent=2, ensure_ascii=False) + trailing_nl
    open(os.path.join(OUT, "model_sources.json"), "w",
         encoding="utf-8").write(out_json)
    print(f"JSON: {n_old} -> {len(merged['characters'])} characters "
          f"(+18 new, KELLY_KELLY +1 attire)")

    # ---- index.json: add the 14 STOCK female refs ----
    idx = json.load(open(os.path.join(HEAD, "index.json"), encoding="utf-8"))
    assert len(idx["characters"]) == 57, len(idx["characters"])
    import hashlib
    new_bytes = new_verts = new_tris = 0
    for char_dir, slug in FEMREFS:
        m = manifest["femref"][slug]
        local = os.path.join(W, "textured-femref", slug, "base.glb")
        data = open(local, "rb").read()
        idx["characters"][slug] = {
            "bakedfiles": ["bakedfile01"],
            "attires": {
                "base": {
                    "glb": f"assets/models/2k26/{slug}/base.glb",
                    "meshes": m["meshes"],
                    "verts": m["verts"],
                    "tris": m["tris"],
                    "bytes": len(data),
                    "md5": hashlib.md5(data).hexdigest(),
                    "sources": ["bakedfile01"],
                    "files": [m["source"]],
                    "gate": "PASS",
                }
            },
        }
        new_bytes += len(data)
        new_verts += m["verts"]
        new_tris += m["tris"]
    idx["_totals"]["bytes"] += new_bytes
    idx["_totals"]["verts"] += new_verts
    idx["_totals"]["tris"] += new_tris
    idx["_totals"]["glbs"] += 14
    idx["_totals"]["characters"] = len(idx["characters"])
    idx["_provenance"]["femref"] = (
        "ADDED 2026-11-22 (lane (b)2): 14 female-referee stock models from "
        "bakedfile01 (260_Referee_F_00/20/30/40/50/60/70/80/90 + "
        "261_Referee_F_2_00/10/20/30/40) — the 14 .mcds never pulled in "
        "the first pass; converted with the fixed converter, textured "
        "with real .tex colour (npc outfit atlas + head/eye), gate "
        "A0-A8 PASS. Stock set now 71 characters / 94 GLBs.")
    open(os.path.join(OUT, "index.json"), "w", encoding="utf-8").write(
        json.dumps(idx, indent=1))
    print(f"index: 57 -> {len(idx['characters'])} characters "
          f"(+{new_bytes} bytes, +{new_tris} tris)")

    # ---- HTML ----
    brick_ms = ("window.BANNON_MODEL_SOURCES = " +
                json.dumps(merged, separators=(",", ":"),
                           ensure_ascii=False) + ";")
    th = {c["key"]: c["target_height_m"] for c in merged["characters"]}
    brick_th = ("window.CHAR_TARGET_HEIGHT = " +
                json.dumps(th, separators=(",", ":"),
                           ensure_ascii=False) + ";")
    assert "</script" not in brick_ms and "</script" not in brick_th

    # Kelly's alt row (ring2 is non-default)
    kelly_merged = next(c for c in merged["characters"]
                        if c["key"] == "KELLY_KELLY")
    kelly_alts = bw.alt_entries(kelly_merged)
    assert len(kelly_alts) == 1, kelly_alts
    kelly_alt_row = "  KELLY_KELLY: [ %s ]," % ", ".join(kelly_alts)

    for fname in ("BANNON_v150.html", "BANNON_v150.src.html"):
        text = open(os.path.join(HEAD, fname), encoding="utf-8").read()
        spans = bw.section_spans(text)
        o_lib = bw.parse_lib_block(text[spans["lib"][0]:spans["lib"][1]])
        o_def = bw.parse_defs_block(text[spans["defs"][0]:spans["defs"][1]])
        o_alt = bw.parse_alts_block(text[spans["alts"][0]:spans["alts"][1]])
        o_lib_rows = [l for l in text[spans["lib"][0]:spans["lib"][1]]
                      .split("\n") if bw.LIB_RE2.search(l)]
        assert "KELLY_KELLY" not in o_alt, (fname, "kelly already in alts")

        def_rows = [bw.default_row(c) for c in new_chars]
        lib_rows = [bw.library_row(c, c["model_sources"][0])
                    for c in new_chars]
        lib_rows.append(
            "  { name:'KELLY KELLY \u00b7 2K26 Stock', url:'%s', "
            "charKey:'KELLY_KELLY' }," % kelly_glb)
        for c in new_chars:
            assert c["key"] not in o_def, (fname, c["key"])
            assert (c["key"], c["default_model"]) not in o_lib, \
                (fname, c["key"])
        assert ("KELLY_KELLY", kelly_glb) not in o_lib, fname
        # splice latest-first by ACTUAL span position (#265 lesson)
        jobs = [("lib", lib_rows), ("defs", def_rows),
                ("alts", [kelly_alt_row])]
        order = sorted(jobs, key=lambda j: spans[j[0]][0], reverse=True)
        for nm, rows in order:
            text = bw.append_rows(text, spans, nm, rows)
            spans = bw.section_spans(text)
        lines = text.split("\n")
        n_ms = n_th = 0
        for i, l in enumerate(lines):
            if l.startswith("window.BANNON_MODEL_SOURCES = {"):
                lines[i] = brick_ms
                n_ms += 1
            elif l.startswith("window.CHAR_TARGET_HEIGHT = {"):
                lines[i] = brick_th
                n_th += 1
        assert n_ms == 1 and n_th == 1, (fname, n_ms, n_th)
        text = "\n".join(lines)

        r_spans = bw.section_spans(text)
        r_lib = bw.parse_lib_block(text[r_spans["lib"][0]:r_spans["lib"][1]])
        r_def = bw.parse_defs_block(text[r_spans["defs"][0]:r_spans["defs"][1]])
        r_alt = bw.parse_alts_block(text[r_spans["alts"][0]:r_spans["alts"][1]])
        r_lib_rows = [l for l in text[r_spans["lib"][0]:r_spans["lib"][1]]
                      .split("\n") if bw.LIB_RE2.search(l)]
        assert len(r_lib) - len(o_lib) == 19, (fname, len(r_lib), len(o_lib))
        assert len(r_def) - len(o_def) == 18, (fname, len(r_def), len(o_def))
        assert set(r_def) - set(o_def) == {c["key"] for c in new_chars}
        assert len(r_alt) - len(o_alt) == 1, (fname, "alts delta")
        assert "KELLY_KELLY" in r_alt
        assert len(r_lib_rows) - len(o_lib_rows) == 19, fname
        for c in new_chars:
            assert any(c["default_model"] in l for l in r_lib_rows), \
                (fname, c["key"])
        assert any(kelly_glb in l for l in r_lib_rows), fname
        for l in text.split("\n"):
            if l.startswith("window.BANNON_MODEL_SOURCES = {"):
                bj = json.loads(l[len("window.BANNON_MODEL_SOURCES = "):-1])
                assert len(bj["characters"]) == n_old + 18, fname
            if l.startswith("window.CHAR_TARGET_HEIGHT = {"):
                tj = json.loads(l[len("window.CHAR_TARGET_HEIGHT = "):-1])
                assert len(tj) == n_old + 18, fname
        for l in o_lib_rows:
            assert l in r_lib_rows, (fname, "lost lib row", l[:80])
        o_def_lines = [v[1] for v in o_def.values()]
        r_def_lines = [v[1] for v in r_def.values()]
        for l in o_def_lines:
            assert l in r_def_lines, (fname, "lost def row", l[:80])
        print("%s: lib %d->%d defs %d->%d alts %d->%d" % (
            fname, len(o_lib), len(r_lib), len(o_def), len(r_def),
            len(o_alt), len(r_alt)))
        open(os.path.join(OUT, fname), "w", encoding="utf-8").write(text)
    print("ALL WIRING BUILT — outputs in out2/")


if __name__ == "__main__":
    main()
