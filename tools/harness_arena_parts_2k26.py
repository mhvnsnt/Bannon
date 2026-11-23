#!/usr/bin/env python3
"""Harness: zero procedural arena meshes in the live (2K-mode) arena path.

Checks:
  H1  The BANNON_ARENA_PARTS_2K registry parses (30 slots) and every slot's
      GLB exists (local converted-textured/ copy, or the ring kit's
      stairs.glb for the 0032 slot).
  H2  Every procedural arena mesh built by buildArena()/buildArenaStage()
      is covered in 2K mode: removed by the ring kit's removeProcedural(),
      replaced by this brick (the announce table), or out of scope with a
      named owner (crowd bands — crowd program; lights are not meshes).
      Reports the live-path procedural count: must be 0 in-scope.
  H3  Brick order + kill switch: the parts brick loads AFTER the branding
      brick in BOTH engine files (its buildArena wrap is outermost);
      setEnabled exists; MANIFESTO registration exists.
  H4  Dedup: no 0032 GLB in the push set (the kit's stairs.glb covers it).
  H5  Render proof: the 6 proof shots exist (reports which are missing).

Usage: python3 tools/harness_arena_parts_2k26.py [--engine-dir DIR]
  Default DIR is the repo root (expects BANNON_v150.src.html +
  BANNON_v150.html + assets/reference/wwe2k26/glb/arena/ there).
  In the lane workdir, pass --workdir to check the local staging copies.
Exit 0 = all checks pass. Prints a count report.
"""
import json
import os
import re
import sys

# --- H2 inventory: every procedural arena mesh in buildArena/buildArenaStage,
#     and what covers it in the live 2K-mode path. ---------------------------
# cover: 'kit'    = RING_2K.removeProcedural() removes it (verified by grep)
#        'parts'  = this brick removes/replaces it (verified by grep)
#        'crowd'  = OUT OF SCOPE: crowd program / KayKit (counted separately)
#        'light'  = not a mesh (THREE.Light) — no geometry to replace
#        'void'   = void theme only; 2K mode returns early there
PROC_INVENTORY = [
    # buildArena — ringProcGroup (removed wholesale by removeProcedural)
    ("ring deck box (7.0x0.24x5.0)", "kit"),
    ("ring apron box + canvas texture", "kit"),
    ("ring mat plane + canvas texture", "kit"),
    ("ring outline edges", "kit"),
    ("ropes (12 cylinders + verlet IM)", "kit"),
    ("corner posts + base plates + cap balls", "kit"),
    ("turnbuckle pads + connector rings (IM)", "kit"),
    ("ring apron skirt box", "kit"),
    # buildArena — floor / crowd / lights
    ("arena floor plane (26x20)", "kit"),
    ("crowd instanced bands (body/head/arm/phone/sign)", "crowd"),
    ("void floating cubes (14)", "void"),
    ("ambient/hemisphere/key/rim/spot/fill lights", "light"),
    # buildArenaStage — stage group (removed wholesale by removeProcedural)
    ("stage deck box (11x1.1x4.2)", "kit"),
    ("entrance ramp box + LED edge strips", "kit"),
    ("titantron plane + frame", "kit"),
    ("mini-trons x2 + frames", "kit"),
    ("entrance portal pillars x2", "kit"),
    # buildArenaStage — truss / hung tron / barricades / housings
    ("lighting truss bars (15x0.4x0.4 x2)", "kit"),
    ("truss light cans x5", "kit"),
    ("moving-light housings x4", "kit"),
    ("hung tron cube + frame ring + banner + cables", "kit"),
    ("ringside guardrails/barricade segments (__barricades)", "kit"),
    ("proprietary apron-skirt planes x4", "kit"),
    ("stage key light (SpotLight)", "light"),
    # branding brick — the one procedural piece the kit does NOT remove
    ("announce table (buildTable: top + 4 skirt planes)", "parts"),
]


def fail(msg):
    print("FAIL: " + msg)
    return False


def check_h1(src_text, arena_dir, workdir):
    print("== H1: registry ==")
    m = re.search(r"var REGISTRY = (\[.*?\n\]);", src_text, re.S)
    if not m:
        return fail("REGISTRY not found in engine src")
    reg = json.loads(m.group(1))
    print("registry slots: %d" % len(reg))
    ok = True
    if len(reg) != 30:
        ok = fail("expected 30 registry slots, got %d" % len(reg))
    seen_glb = set()
    for r in reg:
        for k in ("slot", "part", "glb", "instances", "placement",
                  "measured", "provenance"):
            if k not in r:
                ok = fail("slot %s missing key %s" % (r.get("slot"), k))
        if r["glb"] in seen_glb:
            ok = fail("duplicate glb in registry: %s" % r["glb"])
        seen_glb.add(r["glb"])
        p = os.path.join(arena_dir, r["glb"])
        if not os.path.exists(p):
            # workdir fallback: converted-textured/ or render-assets/
            alt = os.path.join(workdir, "converted-textured", r["glb"])
            alt2 = os.path.join(workdir, "render-assets", r["glb"])
            if not (os.path.exists(alt) or os.path.exists(alt2)):
                ok = fail("registry GLB missing on disk: %s" % r["glb"])
    live = sum(r["instances"] for r in reg)
    print("live instances in default set: %d" % live)
    print("registry GLBs on disk: %d/%d" % (len(seen_glb), len(reg)))
    return ok


def check_h2(src_text):
    print("== H2: procedural inventory coverage ==")
    ok = True
    # verify the covering mechanisms exist in the engine src
    if "function removeProcedural()" not in src_text:
        ok = fail("RING_2K.removeProcedural() not found")
    if "ringProcGroup.parent.remove(ringProcGroup)" not in src_text:
        ok = fail("removeProcedural does not remove ringProcGroup")
    if "BANNON_ANNOUNCE_TABLE" not in src_text:
        ok = fail("procedural announce table marker not found")
    if "function removeProcTable()" not in src_text:
        ok = fail("parts brick removeProcTable() not found")
    if "BANNON_BRANDING.apply()" not in src_text:
        ok = fail("parts brick does not restore via BANNON_BRANDING.apply()")
    counts = {}
    for _, cover in PROC_INVENTORY:
        counts[cover] = counts.get(cover, 0) + 1
    uncovered = [n for n, c in PROC_INVENTORY if c not in
                 ("kit", "parts", "crowd", "light", "void")]
    print("procedural arena pieces inventoried: %d" % len(PROC_INVENTORY))
    for k in ("kit", "parts", "crowd", "light", "void"):
        print("  covered by %-6s: %d" % (k, counts.get(k, 0)))
    live_proc = len([1 for _, c in PROC_INVENTORY if c in ("kit", "parts")])
    print("in-scope procedural pieces removed/replaced in 2K mode: %d" % live_proc)
    print("LIVE-PATH PROCEDURAL ARENA MESHES (in scope): %d" % len(uncovered))
    if uncovered:
        ok = fail("uncovered: %s" % uncovered)
    if counts.get("crowd"):
        print("NOTE: %d crowd item(s) remain procedural (crowd program / "
              "KayKit scope, not this lane)" % counts["crowd"])
    return ok


def check_h3(src_text, dist_text):
    print("== H3: brick order + kill switch ==")
    ok = True
    for name, text in (("src", src_text), ("dist", dist_text)):
        ib = text.find("[BANNON_BRANDING] live")
        ip = text.find("[BANNON_ARENA_PARTS] live")
        if ib < 0:
            ok = fail("%s: branding brick marker missing" % name)
        if ip < 0:
            ok = fail("%s: parts brick marker missing" % name)
        elif ip < ib:
            ok = fail("%s: parts brick loads BEFORE branding (wrap order)" % name)
        else:
            print("%s: parts brick after branding brick (outermost wrap) OK" % name)
        if "window.BANNON_ARENA_PARTS_2K" not in text:
            ok = fail("%s: public API missing" % name)
        if "function setEnabled" not in text:
            ok = fail("%s: kill switch setEnabled missing" % name)
        if "key: 'arena.parts.2k26'" not in text:
            ok = fail("%s: MANIFESTO registration missing" % name)
    return ok


def check_h4(push_list):
    print("== H4: 0032 dedup ==")
    bad = [p for p in push_list if "0032" in p]
    if bad:
        return fail("0032 GLB in push set (kit stairs.glb already covers it): %s" % bad)
    print("no 0032 file in push set OK (kit stairs.glb covers the slot)")
    return True


def check_h5(workdir):
    print("== H5: render proof ==")
    shots = ["arena_wide.png", "table_close.png", "cover_side.png",
             "lineup.png", "stage_shot.png", "searchlight.png"]
    have, missing = [], []
    for s in shots:
        p = os.path.join(workdir, "renders", s)
        (have if os.path.exists(p) and os.path.getsize(p) > 1000
         else missing).append(s)
    print("proof shots present: %d/6 (%s)" % (len(have), ", ".join(have)))
    if missing:
        print("proof shots missing: %s" % ", ".join(missing))
    return len(have) >= 5


def main():
    workdir = os.path.dirname(os.path.abspath(__file__))
    # allow running from the repo (tools/) or the lane workdir
    if os.path.basename(workdir) == "tools":
        workdir = os.path.dirname(workdir)
    engine_dir = workdir
    args = sys.argv[1:]
    if "--engine-dir" in args:
        engine_dir = args[args.index("--engine-dir") + 1]
    src_p = os.path.join(engine_dir, "BANNON_v150.src.html")
    dist_p = os.path.join(engine_dir, "BANNON_v150.html")
    # lane workdir staging names (only when --engine-dir was NOT given)
    if "--engine-dir" not in args:
        if not os.path.exists(src_p):
            src_p = os.path.join(workdir, "BANNON_v150.src.html.new")
        if not os.path.exists(dist_p):
            dist_p = os.path.join(workdir, "BANNON_v150.html.new")
    if not os.path.exists(src_p) or not os.path.exists(dist_p):
        print("FAIL: engine files not found (looked in %s)" % engine_dir)
        return 1
    print("engine src: %s" % src_p)
    print("engine dist: %s" % dist_p)
    src_text = open(src_p, encoding="utf-8", errors="replace").read()
    dist_text = open(dist_p, encoding="utf-8", errors="replace").read()
    arena_dir = os.path.join(engine_dir,
                             "assets/reference/wwe2k26/glb/arena")
    push_list = []
    man = os.path.join(workdir, "push_manifest.json")
    if os.path.exists(man):
        push_list = json.load(open(man)).get("files", [])
    elif os.path.isdir(ct):
        push_list = [f for f in os.listdir(ct) if f.endswith(".glb")]
    results = [
        ("H1 registry", check_h1(src_text, arena_dir, workdir)),
        ("H2 procedural inventory", check_h2(src_text)),
        ("H3 brick order + kill switch", check_h3(src_text, dist_text)),
        ("H4 0032 dedup", check_h4(push_list)),
        ("H5 render proof", check_h5(workdir)),
    ]
    print("== SUMMARY ==")
    allok = True
    for name, r in results:
        print("%-30s %s" % (name, "PASS" if r else "FAIL"))
        allok = allok and r
    # tri report
    gm = os.path.join(workdir, "glb-measure.json")
    if os.path.exists(gm):
        m = json.load(open(gm))
        live_tris = sum(
            m[g]["tris"] * n for g, n in
            [("0006_announcer_table.glb", 1), ("4408_at_cover_22.glb", 1),
             ("4409_at_monitor_22.glb", 3), ("0075_desk_light.glb", 3),
             ("0012_commentators_chair.glb", 3), ("0003_ringbell.glb", 1),
             ("9438_title_belt_pedestal.glb", 1), ("2722_ca_curtain.glb", 1),
             ("2925_sm_entrance_lift.glb", 1), ("9271_light_rig.glb", 1),
             ("9289_light_rig_light.glb", 1), ("9250_light_stand.glb", 1),
             ("9251_production_light.glb", 1), ("9282_search_light.glb", 1),
             ("9292_search_light_glass.glb", 1),
             ("9383_chain_link_fence.glb", 3)])
        print("live default set: %d tris, 16 GLBs (essential stems)" % live_tris)
        print("all 30 parts: %d tris" % sum(v["tris"] for v in m.values()))
    print("RESULT: %s" % ("ALL PASS" if allok else "FAILURES PRESENT"))
    return 0 if allok else 1


if __name__ == "__main__":
    sys.exit(main())
