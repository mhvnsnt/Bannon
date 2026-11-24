#!/usr/bin/env python3
"""verify_swap_gate.py -- PS-9 swap gate (S0-S5).

For each converted character, swap each mesh slot onto a reference
body, render posed, eye-check. The gate REPORTS per-slot pass/fail;
it does not fix. Failures route to the owning lane (see ROUTES).

Checks (S-prefix, following the suite's A/B/C convention):
  S0 pool admissibility (static): the TARGET must be crush-gated
      (C1 not FAIL) and canonical-skeleton (A9 upright) -- pose
      checks NEVER run on mirrored skeletons. The DONOR must carry
      the slot's meshes and they must be skinned: an unskinned slot
      mesh is the STATIC class (it freezes at bind pose when
      animated) and the slot is SKIP-static, routed to the W7
      auto-rig -- not a slot FAIL. Donor skeletons are almost all
      in the raw converter's FLIPPED frame by design (only the mesh
      + weights transfer in a swap; donor joint positions are
      unusable -- PS-3), so S0 does NOT check donor uprightness.
  S1 no `vector` weight (static, per swapped part): A10's logic
      restricted to the slot's meshes, ALL JOINTS_* sets. Strict:
      any weight > 0 on `vector` FAILS (the plan: swapped parts
      "carry no `vector` weight"). The mass fraction + max per-vert
      weight are reported as diagnostics so the owning lane can
      judge severity (Punk's kneepads: 12.0% mass, max 0.969;
      Big E's M_Shoes: 83.9% mass, max 1.000 -- effectively
      unrigged). Fail -> universal rig (converter strip).
  S2 influence-complete (static, per swapped part): A11(a)'s bar
      restricted to the slot's meshes (weights sum 1.0 +/- 0.01 on
      >= 99% of verts, all influence sets). Fail -> universal rig
      (skin repair).
  S3 hair chain (browser, HAIR only): a chain-copied hair must MOVE
      on a single-lock bend (PS-6 bars: maxMoveM > 0.02 m,
      moved5mm > 0) and on a roots bend (maxMoveM > 0.05 m,
      moved5mm > 50). Chain-copied but unmoving = RIGID = FAIL ->
      PS-6. A fallback hair (no chain joints in the donor) is
      PASS-with-fallback, documented, not a failure. The live chain
      driver is future work, not a gate fail.
  S4 posed render (browser + offline):
      (a) dark pixels in the swapped part's screen bbox on the
          posed front render, bar 0.12 (B1's bar -- a torn/holey
          part reads black through the hole; legit black fabric
          stays under it). Fail -> crush-poke-through program.
      (b) posed collapse: the C1 band method applied to the
          swapped PART's positions in BIND and in the idle POSE
          (offline graft + idle FK pose). FAIL if any torso band
          the part covers loses > 25% of its width under pose
          (WARN > 15%) -- the part collapses under pose. The
          ratio is posed-vs-bind on the SAME part, so a part
          that is tapered by design (underwear, bottoms) does
          not false-flag: only pose-induced collapse fails.
          Only for torso/garment slots; a part that covers no
          band in both bind and pose is INCONCLUSIVE, not a
          fail. Fail -> crush program.
      (c) raycast skin-vs-garment depth, run in the BROWSER
          (Stage C) on the real setPart fit: the
          diag_skin_exposed_ray test (Moller-Trumbore,
          front-surface verts only, skip centreline, 1 mm
          epsilon, 50 mm ray), garment = the swapped part,
          skin = M_Body, band = the part's posed Y span, with
          a near-guard (only skin verts within 80 mm of a
          garment vert are tested -- without it the arms
          false-flag under every torso band). A vert counts as
          EXPOSED (poke-through) only if ALL THREE hold: (1)
          its forward ray misses, (2) its REVERSE ray hits
          within 50 mm (the garment is just behind the skin),
          and (3) at least 70% of its neighbouring selected
          skin verts within 30 mm are forward-covered -- a
          local breach in covered territory. The neighbour
          test is what separates a poke from a buried garment
          (a buried garment is behind the skin too, but the
          whole region is bare, so the neighbours are exposed
          as well). Skin is only ray-tested in bins the
          garment actually covers (2 cm bins; per-half radial
          test -- the garment's mean radius about the body's
          half-centre must reach the body's, 3 mm epsilon --
          plus an X-span check): a bin where the garment is
          uniformly buried is a FIT question, not
          poke-through. Forward miss + reverse miss means the
          garment is beside the vert (leg hole, waistband
          edge, inner thigh facing the crotch gap) -- bare by
          design, counted as bareSkipped, never flagged.
          Calibrated on Cody's tights -> Albert (posed):
          0/402 exposed, 106 bare-region verts correctly
          excluded; a positive control (a 4 cm patch of the
          trunks sunk 20 mm) flags exactly the 2 skin verts
          over the patch, STANDOFF, mean 18.7 mm. Bar: any
          exposed vert FAILS (S4C_MAX_EXPOSED = 0). Fail ->
          crush-poke-through program (tighten vs inflate per
          the diag: mean garment distance > 8 mm = STANDOFF /
          tighten, <= 8 mm = CHORD / inflate, never tighten a
          chord case). S4c is browser-only BY DESIGN: the
          offline graft's per-axis M_Body-bounds fit buries
          close garments 13-35 mm inside a fatter target
          (measured on Cody's tights -> Albert), so a raycast
          on the offline graft measures the graft's fit, not
          the part. Only the browser's PS-3 push-out fit
          places the garment where the game puts it.
  S5 texture-mechanism exclusion (static): the 23 texture slots +
      6 unmapped slots are N/A by design -- they are not mesh
      failures. Beards / facial hair route to PS-7's addBeard
      (texture mechanism); face/body paint, logos and scars are
      texture decals. Never flagged as missing meshes.

Stages:
  A static Python (S0/S1/S2/S5) -- every mesh slot on its plan
    donor + target, plus the variant donor cases and the static
    negative controls.
  B posed Python (S4b) -- offline graft via swap_part.py +
    idle FK pose (rest-relative skinning, per diag). The S4b
    collapse ratio is posed-vs-bind on the same grafted part, so
    it is fit-independent (the graft's scale/translate is common
    to both) and valid on the offline graft. The graft's fit is
    NOT the ship fit (it buries close garments -- see S4c), so
    limb slots (ELBOW_PADS, KNEE_PADS) skip Stage B and Stage C
    is authoritative where the two disagree. The Python poser
    cannot apply morph targets, so the morphed case is
    browser-only.
  C browser (S3/S4a/S4c) -- ingested from shoot-ps9-results.json
    (tools/customize/proof-ps9/shoot-ps9.cjs). Real setPart swaps
    + screenshots + chain bend tests. If --browser-results is
    absent, Stage C is NOT RUN, not failed.

Exit code: 1 if any slot FAILs, 0 otherwise. SKIP (static/mirror/
crush-blocked) and NOT_RUN do not fail the gate -- they are
reported loudly with their route instead.

Usage:
  verify_swap_gate.py --pool-dir DIR [--plan FILE] [--slots FILE]
      [--stage A|B|C|all] [--browser-results FILE] [--renders-dir DIR]
      [--work-dir DIR] [--pose FILE] [--swap-part FILE]
      [--only SLOT ...] [--out FILE]
"""
import argparse
import json
import os
import subprocess
import sys

import numpy as np

try:
    from PIL import Image
    HAVE_PIL = True
except ImportError:
    HAVE_PIL = False

_HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, _HERE)
sys.path.insert(0, os.path.join(_HERE, '..', 'yobj2glb'))
import verify_gate as vg  # noqa: E402
import gate_crush as gc  # noqa: E402
import diag_skin_exposed_ray as diag  # noqa: E402

VERSION = "1.0.0"

# Bars (provenance in the module docstring).
S4A_DARK_MAX = 0.12          # B1's bar, applied to the part's screen bbox
S4C_MAX_EXPOSED = 0          # any skin through the garment fails
S4C_NEAR_GUARD = 0.08        # m; skin verts farther than this from any
                             # garment vert were never covered by the part
S3_SINGLE_MAX_MOVE = 0.02    # PS-6 single-lock bend bars
S3_SINGLE_MOVED = 0
S3_ROOTS_MAX_MOVE = 0.05     # PS-6 roots bend bars
S3_ROOTS_MOVED = 50

ROUTES = {
    "S0-static": "W7 auto-rig (unskinned part mesh -- auto-rig the "
                 "donor or re-convert with skin)",
    "S0-mirror": "W7 universal rig (mirrored skeleton -- unflip "
                 "before any pose check)",
    "S0-crush": "crush program (target fails crush C1 -- fix the "
                "target's bind shape first)",
    "S0-missing": "PS-9 pool (donor does not carry the slot's meshes "
                  "-- pick another donor)",
    "S1": "universal rig (converter strip -- remove `vector` weight "
          "from the donor, PR #330 pattern)",
    "S2": "universal rig (skin repair -- renormalize the donor's "
          "influence weights)",
    "S3": "PS-6 hair chain (chain-copied hair is rigid -- the "
          "chain copy or the bend driver is broken)",
    "S4a": "crush-poke-through program (torn/holey part -- dark "
           "pixels in the posed render)",
    "S4b": "crush program (part collapses under the idle pose)",
    "S4c": "crush-poke-through program (skin through the garment -- "
           "tighten if STANDOFF, inflate if CHORD, never tighten a "
           "chord case)",
}

# Skin mesh for the S4c raycast (the target's body).
SKIN_MESH = "M_Body"


def repo_root():
    return os.path.dirname(os.path.dirname(os.path.dirname(
        os.path.abspath(__file__))))


def mesh_names(js):
    return {m.get('name') for m in js.get('meshes', [])}


def slot_meshes_present(slot_spec, js):
    """Slot meshes actually present in this GLB. Pseudo-entries
    (names containing ':', e.g. 'outfit:skinned') are selectors, not
    mesh names, and never match."""
    have = mesh_names(js)
    return [m for m in slot_spec.get('meshes', []) if m in have]


def mesh_is_skinned(js, name):
    for m in js.get('meshes', []):
        if m.get('name') != name:
            continue
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                return False
        return True
    return False


def check_s1(js, binary, meshes):
    """No `vector` weight on the slot's meshes, all JOINTS_* sets.
    Strict: any weight > 0 on `vector` FAILS. Returns
    (ok, detail, diag) where diag carries the mass fraction and max
    per-vert weight for severity."""
    nodes = js.get('nodes', [])
    skins = js.get('skins', [])
    if not skins:
        return False, "no skin in GLB", {}
    joints = skins[0]['joints']
    jnames = [nodes[j].get('name', '') for j in joints]
    if 'vector' not in jnames:
        return True, "no `vector` joint in skeleton", {}
    vi = jnames.index('vector')
    total_verts = 0
    vec_verts = 0
    vec_mass = 0.0
    tot_mass = 0.0
    max_v = 0.0
    per_mesh = []
    for m in js.get('meshes', []):
        if m.get('name') not in meshes:
            continue
        m_vec_verts = 0
        m_vec_mass = 0.0
        m_tot_mass = 0.0
        for p in m['primitives']:
            at = p['attributes']
            jattrs = sorted(a for a in at if a.startswith('JOINTS_'))
            for jattr in jattrs:
                wattr = 'WEIGHTS_' + jattr.split('_', 1)[1]
                if wattr not in at:
                    continue
                jrows = vg.accessor_data(js, binary, at[jattr])
                wrows = vg.accessor_data(js, binary, at[wattr])
                total_verts += len(jrows)
                for j, w in zip(jrows, wrows):
                    tot_mass += float(np.sum(w))
                    m_tot_mass += float(np.sum(w))
                    hit = False
                    for jj, ww in zip(j, w):
                        if jj == vi and ww > 0:
                            vec_mass += float(ww)
                            m_vec_mass += float(ww)
                            max_v = max(max_v, float(ww))
                            hit = True
                    if hit:
                        vec_verts += 1
                        m_vec_verts += 1
        if m_vec_verts:
            per_mesh.append(
                f"{m['name']}: {m_vec_verts} verts on `vector` "
                f"({m_vec_mass / max(m_tot_mass, 1e-9):.1%} of skin "
                f"weight)")
    frac = vec_mass / max(tot_mass, 1e-9)
    diagd = {"vec_verts": vec_verts, "total_verts": total_verts,
             "vec_mass_frac": round(frac, 4), "max_per_vert": round(max_v, 3)}
    if vec_verts:
        return False, "; ".join(per_mesh), diagd
    return True, (f"0 verts on `vector` across {total_verts} slot "
                  f"verts"), diagd


def check_s2(js, binary, meshes):
    """Influence-complete on the slot's meshes: weights sum 1.0
    +/- 0.01 on >= 99% of verts, all influence sets (A11(a)'s bar,
    scoped to the slot)."""
    total = 0
    good = 0
    for m in js.get('meshes', []):
        if m.get('name') not in meshes:
            continue
        for p in m['primitives']:
            at = p['attributes']
            jattrs = sorted(a for a in at if a.startswith('JOINTS_'))
            if not jattrs:
                continue
            n = None
            sums = None
            for jattr in jattrs:
                wattr = 'WEIGHTS_' + jattr.split('_', 1)[1]
                if wattr not in at:
                    continue
                w = vg.accessor_data(js, binary, at[wattr])
                wsum = np.sum(w, axis=1)
                if sums is None:
                    sums = wsum
                    n = len(wsum)
                else:
                    sums = sums + wsum
            if sums is None:
                continue
            total += n
            good += int(np.sum(np.abs(sums - 1.0) <= 0.01))
    if total == 0:
        return False, "no skinned slot verts to check", {}
    frac = good / total
    detail = (f"weight sums 1.0+/-0.01 on {good}/{total} slot verts "
              f"({frac:.1%}, min 99%)")
    return frac >= 0.99, detail, {"good": good, "total": total,
                                  "frac": round(frac, 4)}


def _band_widths(pos, ymin, H):
    """C1 band widths (gate_crush.BANDS) for one set of positions,
    using the TARGET body's ymin/H as the height reference."""
    widths = {}
    y = pos[:, 1]
    for name, frac in gc.BANDS.items():
        yc = ymin + frac * H
        sel = ((np.abs(y - yc) < gc.BAND_HALF_FRAC * H)
               & (np.abs(pos[:, 0]) < gc.COL))
        if sel.sum() < gc.MIN_BAND_VERTS:
            widths[name] = None
            continue
        xs = np.sort(pos[sel, 0])
        widths[name] = gc.pct(xs, 0.99) - gc.pct(xs, 0.01)
    return widths


def band_collapse(bind_pos, posed_pos, ymin, H):
    """Pose-induced collapse of a part: for each C1 band the part
    covers in BOTH bind and pose, collapse = 1 - posed_width /
    bind_width. FAIL if any band loses > 25% of its width under
    pose (the C1 taper bar, repurposed as a collapse bar), WARN
    if any loses > 15%. A part tapered by design does not
    false-flag -- only pose-induced collapse fails. Returns
    (verdict, detail); INCONCLUSIVE if no band is covered in
    both bind and pose."""
    wb = _band_widths(bind_pos, ymin, H)
    wp = _band_widths(posed_pos, ymin, H)
    detail = {"bind_widths": {k: (round(v, 4) if v is not None else None)
                              for k, v in wb.items()},
              "posed_widths": {k: (round(v, 4) if v is not None else None)
                               for k, v in wp.items()}}
    collapses = {}
    for name in gc.BANDS:
        if wb[name] is not None and wp[name] is not None:
            collapses[name] = round(1 - wp[name] / wb[name], 4)
    detail["collapse"] = collapses
    if not collapses:
        return "INCONCLUSIVE", dict(
            detail, reason="part covers no band in both bind and pose")
    worst = max(collapses.values())
    detail["worst_collapse"] = worst
    detail["worst_band"] = max(collapses, key=collapses.get)
    if worst > gc.TAPER_FAIL:
        return "FAIL", detail
    if worst > gc.TAPER_WARN:
        return "WARN", detail
    return "PASS", detail


def dark_fraction_png(path, box):
    """Fraction of pixels with r,g,b all < 18 (B1's black bar)
    inside box (x0, y0, x1, y1) pixels of the PNG. The #22222a
    proof-page background (34,34,42) does not count as black."""
    im = Image.open(path).convert("RGB")
    w, h = im.size
    x0, y0, x1, y1 = [int(round(v)) for v in box]
    x0, y0 = max(0, x0), max(0, y0)
    x1, y1 = min(w, x1), min(h, y1)
    if x1 <= x0 or y1 <= y0:
        return None
    crop = np.asarray(im.crop((x0, y0, x1, y1)), dtype=np.int16)
    black = np.all(crop < 18, axis=2)
    return float(black.mean())


def find_slots_json(given):
    if given and os.path.exists(given):
        return given
    cands = [
        os.path.join(repo_root(), 'assets', 'creation',
                     'wwe2k26-customize-slots.json'),
        os.path.join(os.getcwd(), 'assets', 'creation',
                     'wwe2k26-customize-slots.json'),
    ]
    for c in cands:
        if os.path.exists(c):
            return c
    raise FileNotFoundError(
        "wwe2k26-customize-slots.json not found; pass --slots PATH")


def find_swap_part(given):
    if given and os.path.exists(given):
        return given
    cands = [
        os.path.join(repo_root(), 'tools', 'customize', 'swap_part.py'),
        os.path.join(os.getcwd(), 'tools', 'customize', 'swap_part.py'),
    ]
    for c in cands:
        if os.path.exists(c):
            return c
    raise FileNotFoundError(
        "swap_part.py not found; pass --swap-part PATH")


def find_pose(given):
    if given and os.path.exists(given):
        return given
    cands = [
        os.path.join(_HERE, 'idle_pose_2k26.json'),
        os.path.join(repo_root(), 'tools', 'mcd2glb',
                     'idle_pose_2k26.json'),
    ]
    for c in cands:
        if os.path.exists(c):
            return c
    raise FileNotFoundError(
        "idle_pose_2k26.json not found; pass --pose PATH")


def stage_a_slot_like(out, slot, entry, pool_dir, slots, targets):
    """Shared S0/S1/S2 body for primary slots, variants and static
    controls (all take the same entry shape)."""
    spec = slots[slot]
    donor_path = os.path.join(pool_dir, entry["donor_file"])
    target_entry = targets[entry["target"]]
    target_path = os.path.join(pool_dir, target_entry["file"])
    checks = out["checks"]
    if not os.path.exists(donor_path):
        checks["S0"] = {"status": "FAIL",
                        "detail": f"donor file missing: {donor_path}",
                        "route": ROUTES["S0-missing"]}
        return out
    if not os.path.exists(target_path):
        checks["S0"] = {"status": "FAIL",
                        "detail": f"target file missing: {target_path}",
                        "route": ROUTES["S0-missing"]}
        return out
    djs, dblob = vg.load_glb(donor_path)
    tjs, tblob = vg.load_glb(target_path)
    present = slot_meshes_present(spec, djs)
    if not present:
        checks["S0"] = {"status": "FAIL",
                        "detail": ("donor carries none of the slot's "
                                   f"meshes {spec.get('meshes')}"),
                        "route": ROUTES["S0-missing"]}
        return out
    s0_detail = []
    s0_blocks = []  # collected, then resolved by precedence below
    unskinned = [m for m in present if not mesh_is_skinned(djs, m)]
    if unskinned:
        s0_blocks.append("static")
        s0_detail.append(f"STATIC: {unskinned} have no JOINTS_0/"
                         f"WEIGHTS_0 -- freeze at bind pose")
    if not djs.get('skins'):
        s0_blocks.append("static")
        s0_detail.append("donor GLB has no skin at all")
    log = []
    vg.check_skeleton_upright(tjs, tblob, log)
    if not log[0][1]:
        s0_blocks.append("mirror")
        s0_detail.append(f"target mirrored: {log[0][2]}")
    c1_verdict, c1_detail = gc.check_c1(tjs, tblob)
    if c1_verdict == "FAIL":
        s0_blocks.append("crush")
        s0_detail.append(
            f"target crush C1 FAIL: taper {c1_detail.get('taper')} "
            f"dip {c1_detail.get('dip')}")
    elif c1_verdict == "WARN":
        s0_detail.append(
            f"target crush C1 WARN (lean zone, admissible): taper "
            f"{c1_detail.get('taper')} dip {c1_detail.get('dip')}")
    # Precedence: static (the part cannot be posed at all) >
    # mirror (the target cannot be pose-checked; re-measure C1
    # after the unflip -- a C1 reading on a mirrored GLB is
    # suspect) > crush. The detail lists every block; the route
    # follows the first fix in that order.
    s0_block = None
    for cand in ("static", "mirror", "crush"):
        if cand in s0_blocks:
            s0_block = cand
            break
    if s0_block:
        checks["S0"] = {"status": "SKIP",
                        "detail": "; ".join(s0_detail),
                        "route": ROUTES[f"S0-{s0_block}"],
                        "block": s0_block}
    else:
        checks["S0"] = {"status": "PASS",
                        "detail": ("target canonical + crush C1 "
                                   f"{c1_verdict}; slot meshes "
                                   f"{present} present and skinned"
                                   + ("; " + "; ".join(s0_detail)
                                      if s0_detail else ""))}
    out["slot_meshes_present"] = present
    if s0_block == "static":
        checks["S1"] = {"status": "NOT_RUN",
                        "detail": "slot meshes unskinned -- no weights "
                                  "to measure",
                        "route": ROUTES["S0-static"]}
        checks["S2"] = {"status": "NOT_RUN",
                        "detail": "slot meshes unskinned -- no weights "
                                  "to measure",
                        "route": ROUTES["S0-static"]}
    else:
        ok1, det1, diag1 = check_s1(djs, dblob, present)
        checks["S1"] = {"status": "PASS" if ok1 else "FAIL",
                        "detail": det1, "diag": diag1}
        if not ok1:
            checks["S1"]["route"] = ROUTES["S1"]
        ok2, det2, diag2 = check_s2(djs, dblob, present)
        checks["S2"] = {"status": "PASS" if ok2 else "FAIL",
                        "detail": det2, "diag": diag2}
        if not ok2:
            checks["S2"]["route"] = ROUTES["S2"]
    return out


def stage_b_slot(slot, entry, plan, pool_dir, slots, targets,
                 work_dir, swap_part_path, slots_path, pose_path):
    """Posed Python check S4b via the offline graft. Returns a
    checks dict (empty if the slot is not Stage B applicable).
    The graft uses the slot meshes PRESENT in the donor (positional
    + --also): swap_part.py --slot asserts when the slot lists a
    mesh the donor lacks (TOPS lists M_Tops1, OUTFITS lists the
    'outfit:skinned' pseudo-entry)."""
    checks = {}
    if not entry.get("stage_b") or "S4b" not in entry.get(
            "stage_b_checks", []):
        return checks
    spec = slots[slot]
    donor_path = os.path.join(pool_dir, entry["donor_file"])
    djs, _dblob = vg.load_glb(donor_path)
    present = slot_meshes_present(spec, djs)
    if not present:
        return {"S4b": {"status": "NOT_RUN",
                        "detail": "donor carries none of the slot's "
                                  "meshes"}}
    runs = []
    b_targets = entry.get("stage_b_targets",
                          plan.get("stage_b_targets", ["Albert"]))
    for tname in b_targets:
        target_entry = targets[tname]
        target_path = os.path.join(pool_dir, target_entry["file"])
        out_glb = os.path.join(
            work_dir, f"swapped_{slot}_{tname}.glb")
        cmd = [sys.executable, swap_part_path, target_path, donor_path,
               present[0], out_glb, "--fit-body"]
        for extra in present[1:]:
            cmd += ["--also", extra]
        r = subprocess.run(cmd, capture_output=True, text=True)
        if r.returncode != 0:
            runs.append({"target": tname, "verdict": "ERROR",
                         "detail": {"error":
                                    f"offline graft failed: "
                                    f"{r.stderr.strip()[-300:]}"}})
            continue
        sjs, sblob, posed = diag.pose_glb(
            out_glb, pose_path,
            mesh_names=[SKIN_MESH] + list(present))
        part_meshes = [m for m in present if m in posed]
        if not part_meshes:
            runs.append({"target": tname, "verdict": "ERROR",
                         "detail": {"error":
                                    "graft produced no slot meshes"}})
            continue
        part_pos = np.vstack([posed[m][pi][1]
                              for m in part_meshes
                              for pi in range(len(posed[m]))])
        # Bind positions of the same part (same graft, unposed) +
        # the target body's bind height reference (C1's definition
        # -- the graft does not touch M_Body). NOTE: the grafted
        # GLB can carry TWO meshes with the slot's name (the
        # target's original, orphaned but still in js['meshes'],
        # plus the grafted donor mesh). pose_glb keys by name and
        # keeps the LAST occurrence (the grafted one); the bind
        # read must use the same last-occurrence rule or the
        # bind/posed sets diverge.
        last_mesh = {}
        for m in sjs['meshes']:
            if m['name'] in part_meshes:
                last_mesh[m['name']] = m
        bind_parts = []
        for m in last_mesh.values():
            for p in m['primitives']:
                bind_parts.append(np.asarray(
                    vg.accessor_data(
                        sjs, sblob,
                        p['attributes']['POSITION']),
                    dtype=np.float64))
        bind_pos = np.vstack(bind_parts)
        body_bind = np.asarray(vg.accessor_data(
            sjs, sblob,
            next(p['attributes']['POSITION']
                 for m in sjs['meshes'] if m['name'] == SKIN_MESH
                 for p in m['primitives'])), dtype=np.float64)
        ymin, ymax = float(body_bind[:, 1].min()), \
            float(body_bind[:, 1].max())
        H = ymax - ymin
        verdict, detail = band_collapse(bind_pos, part_pos, ymin, H)
        runs.append({"target": tname, "verdict": verdict,
                     "detail": detail})
    errors = [r for r in runs if r["verdict"] == "ERROR"]
    fails = [r for r in runs if r["verdict"] == "FAIL"]
    warns = [r for r in runs if r["verdict"] == "WARN"]
    incon = [r for r in runs if r["verdict"] == "INCONCLUSIVE"]
    if errors and len(errors) == len(runs):
        checks["S4b"] = {
            "status": "NOT_RUN",
            "detail": "offline graft failed on every Stage B target: "
                      + "; ".join(r["detail"]["error"] for r in errors),
            "runs": runs}
    elif fails:
        checks["S4b"] = {
            "status": "FAIL",
            "detail": ("posed part collapses: " + "; ".join(
                f"{r['target']} {r['detail'].get('worst_band')} "
                f"loses {r['detail'].get('worst_collapse'):.1%} of "
                f"its width under pose" for r in fails)),
            "route": ROUTES["S4b"], "runs": runs}
    elif incon and len(incon) + len(errors) == len(runs):
        checks["S4b"] = {
            "status": "NOT_RUN",
            "detail": "part covers no torso band in both bind and "
                      "pose on any Stage B target",
            "runs": runs}
    else:
        checks["S4b"] = {
            "status": "PASS",
            "detail": ("posed part holds its shape: " + "; ".join(
                f"{r['target']} {r['verdict']} worst collapse "
                f"{r['detail'].get('worst_collapse')}"
                for r in runs if r["verdict"] in ("PASS", "WARN")))
            + (" (WARN: lean zone -- eye-check)" if warns else "")
            + (f"; graft failed on "
               f"{', '.join(r['target'] for r in errors)}"
               if errors else ""),
            "runs": runs}
    return checks


def stage_c_ingest(browser_path, renders_dir, report_slots, plan=None):
    """Ingest shoot-ps9-results.json: S3 (HAIR chain) + S4a (dark
    pixels in the part bbox) + S4c (browser raycast on the real
    setPart fit). Mutates report_slots in place. S4c is only
    expected for slots the plan flags stage_c_raycast."""
    with open(browser_path) as f:
        brow = json.load(f)
    base_dir = renders_dir or os.path.dirname(
        os.path.abspath(browser_path))
    raycast_slots = set()
    if plan:
        raycast_slots = {s for s, e in plan.get("slots", {}).items()
                         if e.get("stage_c_raycast")}
    for slot, entry in brow.get("slots", {}).items():
        if slot not in report_slots:
            continue
        checks = report_slots[slot]["checks"]
        # --- S3: hair chain (HAIR only) ------------------------------
        if slot == "HAIR":
            chain = entry.get("chainCopied", 0)
            n_chain = len(chain) if isinstance(chain, list) else chain
            fallback = entry.get("chainFallback")
            bend = entry.get("bend", {})
            if n_chain and n_chain > 0:
                single = bend.get("single", {})
                roots = bend.get("roots", {})
                if not single or not roots:
                    checks["S3"] = {
                        "status": "NOT_RUN",
                        "detail": (f"chain copied ({n_chain} bones) but "
                                   f"no bend results in the browser "
                                   f"file")}
                else:
                    s_ok = (single.get("maxMoveM", 0)
                            > S3_SINGLE_MAX_MOVE
                            and single.get("moved5mm", 0)
                            > S3_SINGLE_MOVED)
                    r_ok = (roots.get("maxMoveM", 0)
                            > S3_ROOTS_MAX_MOVE
                            and roots.get("moved5mm", 0)
                            > S3_ROOTS_MOVED)
                    det = (f"chain {n_chain} bones; single-lock bend "
                           f"max {single.get('maxMoveM')} m, "
                           f"{single.get('moved5mm')} verts >5mm; "
                           f"roots bend max {roots.get('maxMoveM')} m, "
                           f"{roots.get('moved5mm')} verts >5mm")
                    if s_ok and r_ok:
                        checks["S3"] = {"status": "PASS", "detail": det}
                    else:
                        checks["S3"] = {
                            "status": "FAIL",
                            "detail": "RIGID: " + det,
                            "route": ROUTES["S3"]}
            elif fallback:
                checks["S3"] = {
                    "status": "PASS",
                    "detail": (f"PASS-with-fallback: {fallback} -- no "
                               f"chain joints in the donor, rigid "
                               f"attachment to J_Head by design")}
            else:
                checks["S3"] = {
                    "status": "NOT_RUN",
                    "detail": "no chainCopied / chainFallback in the "
                              "browser file"}
        # --- S4c: browser raycast (full-coverage garments only) --
        if slot in raycast_slots:
            rc = entry.get("raycast")
            if not rc:
                checks["S4c"] = {
                    "status": "NOT_RUN",
                    "detail": "no raycast entry in the browser file"}
            elif rc.get("tested", 0) == 0:
                checks["S4c"] = {
                    "status": "NOT_RUN",
                    "detail": "no testable skin verts in the part's "
                              "band (browser raycast)",
                    "raycast": rc}
            elif rc.get("exposed", 0) > S4C_MAX_EXPOSED:
                checks["S4c"] = {
                    "status": "FAIL",
                    "detail": (f"{rc['exposed']}/{rc['tested']} skin "
                               f"verts exposed through the part in "
                               f"the idle (browser raycast, real "
                               f"setPart fit; {rc.get('diagnosis')}, "
                               f"mean {rc.get('mean_d_mm')} mm; "
                               f"{rc.get('bareSkipped', 0)} bare-region "
                               f"verts excluded)"),
                    "route": ROUTES["S4c"], "raycast": rc}
            else:
                checks["S4c"] = {
                    "status": "PASS",
                    "detail": (f"0/{rc['tested']} skin verts exposed "
                               f"through the part in the idle "
                               f"(browser raycast, real setPart fit; "
                               f"{rc.get('bareSkipped', 0)} bare-region "
                               f"verts excluded)"),
                    "raycast": rc}
        # --- S4a: dark pixels in the part bbox -----------------------
        shot = entry.get("screenshot")
        box = entry.get("partScreenBox")
        if not shot or not box:
            checks["S4a"] = {"status": "NOT_RUN",
                             "detail": "no screenshot / partScreenBox "
                                       "in the browser file"}
            continue
        shot_path = shot if os.path.isabs(shot) else os.path.join(
            base_dir, shot)
        if not os.path.exists(shot_path):
            checks["S4a"] = {"status": "NOT_RUN",
                             "detail": f"screenshot missing: {shot_path}"}
            continue
        if not HAVE_PIL:
            checks["S4a"] = {"status": "NOT_RUN",
                             "detail": "PIL not installed -- cannot "
                                       "measure dark pixels"}
            continue
        frac = dark_fraction_png(shot_path, box)
        if frac is None:
            checks["S4a"] = {"status": "NOT_RUN",
                             "detail": "part screen bbox is empty"}
            continue
        det = (f"dark-pixel fraction {frac:.3f} in the part bbox "
               f"(bar < {S4A_DARK_MAX}) on {os.path.basename(shot_path)}")
        if frac >= S4A_DARK_MAX:
            checks["S4a"] = {"status": "FAIL", "detail": det,
                             "route": ROUTES["S4a"],
                             "dark_frac": round(frac, 4)}
        else:
            checks["S4a"] = {"status": "PASS", "detail": det,
                             "dark_frac": round(frac, 4)}


def slot_verdict(checks):
    """FAIL if any check FAILs; SKIP if S0 blocks (static/mirror/
    crush/missing) and nothing FAILs; else PASS. NOT_RUN checks do
    not fail the slot -- but the report flags them."""
    if any(c.get("status") == "FAIL" for c in checks.values()):
        return "FAIL"
    s0 = checks.get("S0", {})
    if s0.get("status") == "SKIP":
        return "SKIP"
    if s0.get("status") == "FAIL":
        return "FAIL"
    return "PASS"


def main():
    ap = argparse.ArgumentParser(
        description="PS-9 swap gate (S0-S5) -- see module docstring.")
    ap.add_argument('--pool-dir', required=True,
                    help='flat directory of pool GLBs')
    ap.add_argument('--plan', default=None,
                    help='swap_gate_pool.json (default: next to this '
                         'script)')
    ap.add_argument('--slots', default=None,
                    help='wwe2k26-customize-slots.json (default: repo '
                         'assets/creation/)')
    ap.add_argument('--stage', default='all', choices=['A', 'B', 'C',
                                                       'all'])
    ap.add_argument('--browser-results', default=None,
                    help='shoot-ps9-results.json (Stage C)')
    ap.add_argument('--renders-dir', default=None,
                    help='directory holding the Stage C screenshots '
                         '(default: next to --browser-results)')
    ap.add_argument('--work-dir', default='.swap-gate-work',
                    help='where Stage B grafts land (kept for '
                         'inspection)')
    ap.add_argument('--pose', default=None,
                    help='idle_pose_2k26.json (default: next to this '
                         'script)')
    ap.add_argument('--swap-part', default=None,
                    help='tools/customize/swap_part.py (default: repo '
                         'tools/customize/)')
    ap.add_argument('--only', nargs='*', default=None,
                    help='run only these slots')
    ap.add_argument('--out', default='swap-gate-report.json')
    args = ap.parse_args()

    plan_path = args.plan or os.path.join(_HERE, 'swap_gate_pool.json')
    with open(plan_path) as f:
        plan = json.load(f)
    slots_path = find_slots_json(args.slots)
    with open(slots_path) as f:
        slots_doc = json.load(f)
    slots = slots_doc['slots']
    targets = plan['targets']
    pool_dir = args.pool_dir
    os.makedirs(args.work_dir, exist_ok=True)

    report = {"gate": "swap-gate", "version": VERSION,
              "pool_dir": os.path.abspath(pool_dir),
              "plan": os.path.abspath(plan_path),
              "slots_file": os.path.abspath(slots_path),
              "stage": args.stage,
              "slots": {}, "variants": {}, "static_controls": {},
              "texture_slots": {}, "unmapped_slots": {}}

    mesh_slots = [k for k, v in slots.items()
                  if v.get('kind') == 'mesh']
    if args.only:
        mesh_slots = [s for s in mesh_slots if s in args.only]

    # --- Stage A ------------------------------------------------------
    if args.stage in ('A', 'all'):
        for slot in sorted(mesh_slots):
            entry = plan['slots'].get(slot)
            if entry is None:
                report['slots'][slot] = {
                    "checks": {"S0": {
                        "status": "FAIL",
                        "detail": "slot not in the pool plan",
                        "route": ROUTES["S0-missing"]}}}
                continue
            out = {"donor": entry["donor_file"],
                   "repo_glb": entry.get("repo_glb"),
                   "target": entry["target"], "checks": {}}
            report['slots'][slot] = stage_a_slot_like(
                out, slot, entry, pool_dir, slots, targets)
        # Variant donor cases (Stage A only; do not affect the slot
        # verdict).
        for name, entry in sorted(plan.get('variants', {}).items()):
            out = {"slot": entry["slot"],
                   "donor": entry["donor_file"],
                   "repo_glb": entry.get("repo_glb"),
                   "target": entry["target"],
                   "note": entry.get("note", ""), "checks": {}}
            report['variants'][name] = stage_a_slot_like(
                out, entry["slot"], entry, pool_dir, slots, targets)
        # Static negative controls (Stage A only; expected outcome
        # is S0 SKIP-static -- if one comes back skinned, the
        # control no longer controls and the pool plan is stale).
        for fname, entry in sorted(
                plan.get('static_controls', {}).items()):
            ent = dict(entry, donor_file=fname, target="Albert")
            out = {"slot": entry["slot"], "donor": fname,
                   "target": "Albert",
                   "note": entry.get("note", ""), "checks": {}}
            report['static_controls'][fname] = stage_a_slot_like(
                out, entry["slot"], ent, pool_dir, slots, targets)

    # --- Stage B ------------------------------------------------------
    if args.stage in ('B', 'all'):
        swap_part_path = find_swap_part(args.swap_part)
        pose_path = find_pose(args.pose)
        for slot in sorted(mesh_slots):
            if slot not in report['slots']:
                report['slots'][slot] = {"checks": {}}
            entry = plan['slots'].get(slot)
            if entry is None:
                continue
            # Pose checks never run when S0 blocked.
            s0 = report['slots'][slot]['checks'].get('S0', {})
            if s0.get('status') in ('SKIP', 'FAIL'):
                for c in entry.get('stage_b_checks', []):
                    report['slots'][slot]['checks'][c] = {
                        "status": "NOT_RUN",
                        "detail": f"S0 blocked ({s0.get('block', 'fail')}) "
                                  f"-- pose checks do not run"}
                continue
            bchecks = stage_b_slot(
                slot, entry, plan, pool_dir, slots, targets,
                args.work_dir, swap_part_path, slots_path, pose_path)
            report['slots'][slot]['checks'].update(bchecks)

    # --- Stage C ------------------------------------------------------
    if args.stage in ('C', 'all'):
        if args.browser_results:
            stage_c_ingest(args.browser_results, args.renders_dir,
                           report['slots'], plan)
        else:
            for slot in sorted(mesh_slots):
                if slot not in report['slots']:
                    report['slots'][slot] = {"checks": {}}
                checks = report['slots'][slot]['checks']
                if "S4a" not in checks:
                    checks["S4a"] = {
                        "status": "NOT_RUN",
                        "detail": "no --browser-results given"}
                if slot == "HAIR" and "S3" not in checks:
                    checks["S3"] = {
                        "status": "NOT_RUN",
                        "detail": "no --browser-results given"}
                if plan['slots'].get(slot, {}).get("stage_c_raycast"):
                    checks["S4c"] = {
                        "status": "NOT_RUN",
                        "detail": "no --browser-results given"}

    # --- S5: texture / unmapped slots are N/A by design --------------
    for k, v in sorted(slots.items()):
        if v.get('kind') == 'texture':
            report['texture_slots'][k] = {
                "status": "N/A",
                "mechanism": v.get('mechanism', 'texture'),
                "note": "texture mechanism -- not a mesh failure "
                        "(beards/facial hair: PS-7 addBeard)"}
        elif v.get('kind') not in ('mesh', 'texture'):
            report['unmapped_slots'][k] = {
                "status": "N/A",
                "mechanism": v.get('mechanism', 'unmapped'),
                "note": "no geometry in hand for this category"}

    # --- Verdicts + summary -------------------------------------------
    summary = {"slots": 0, "PASS": 0, "FAIL": 0, "SKIP": 0}
    for slot, entry in report['slots'].items():
        entry["verdict"] = slot_verdict(entry["checks"])
        entry["stages_run"] = sorted(
            {{"S0": "A", "S1": "A", "S2": "A", "S3": "C", "S4a": "C",
              "S4b": "B", "S4c": "C"}.get(c, "?")
             for c, v in entry["checks"].items()
             if v.get("status") != "NOT_RUN"})
        summary["slots"] += 1
        summary[entry["verdict"]] += 1
    for group in ('variants', 'static_controls'):
        for entry in report[group].values():
            entry["verdict"] = slot_verdict(entry["checks"])
    report["summary"] = summary

    with open(args.out, 'w') as f:
        json.dump(report, f, indent=1, sort_keys=True)
    print(f"swap gate v{VERSION}: {summary['PASS']} PASS, "
          f"{summary['FAIL']} FAIL, {summary['SKIP']} SKIP "
          f"of {summary['slots']} slots -> {args.out}")
    for slot in sorted(report['slots']):
        entry = report['slots'][slot]
        fails = [f"{c}: {v['detail'][:100]}"
                 for c, v in entry['checks'].items()
                 if v.get('status') == 'FAIL']
        skips = [f"{c}: {v['detail'][:100]}"
                 for c, v in entry['checks'].items()
                 if v.get('status') == 'SKIP']
        tag = entry['verdict']
        print(f"  {slot:18} {tag:4} "
              f"stages={''.join(entry['stages_run'])}"
              + (f"  FAIL {fails}" if fails else "")
              + (f"  SKIP {skips}" if skips else ""))
    return 1 if summary['FAIL'] else 0


if __name__ == '__main__':
    sys.exit(main())
