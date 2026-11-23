#!/usr/bin/env python3
"""Wire renders + headshots into the moveset creator.

Merges portrait/headshot JPEGs from the KoC2 lane (this workdir) and the
VPW2 lane (~/workspace/creator-vpw2-renders/) into the creator app:
  - KoC2 files land first; VPW2 textured files overwrite on the 44 overlap
    wrestlers (textured beats flat gray).
  - app.js: PORTRAITS map -> all 209 ids; new HEADSHOTS map -> all 209;
    renderRosterBg img gets an onerror hide; renderHeader puts the headshot
    image inside the np-init tile (inline styles only — no index.html or
    styles.css edits, those belong to the v8 lane).
  - Verifies every roster id has both files before touching app.js.

Usage: wire_renders.py [--check-only]
"""
import json
import os
import re
import shutil
import sys

KOC2 = "/home/hatch/workspace/creator-koc2-renders"
VPW2 = "/home/hatch/workspace/creator-vpw2-renders"
CREATOR = "/home/hatch/workspace/moveset-creator-v2/app"
ROSTER = json.load(open(os.path.join(CREATOR, "data", "roster.json")))["wrestlers"]
IDS = [w["id"] for w in ROSTER]


def merge_images():
    """Copy KoC2 then VPW2 JPEGs into the creator. Returns (portraits, headshots, missing).
    Layouts differ per lane: KoC2 has portraits/<id>.jpg + headshots/<id>.jpg
    (300x400 / 300x300); VPW2 has renders/<id>.jpg + renders/<id>-head.jpg
    (both 300x400) — the -head suffix is stripped on copy. VPW2 textured
    files overwrite KoC2 flat-gray on the 44 overlap wrestlers."""
    os.makedirs(os.path.join(CREATOR, "portraits"), exist_ok=True)
    os.makedirs(os.path.join(CREATOR, "headshots"), exist_ok=True)
    portraits, headshots = {}, {}
    # KoC2 first
    for sub, store in (("portraits", portraits), ("headshots", headshots)):
        srcdir = os.path.join(KOC2, sub)
        if os.path.isdir(srcdir):
            for fn in sorted(os.listdir(srcdir)):
                if fn.endswith(".jpg"):
                    shutil.copy2(os.path.join(srcdir, fn),
                                 os.path.join(CREATOR, sub, fn))
                    store[fn[:-4]] = srcdir
    # VPW2 overwrites (renders/ dir, -head suffix on headshots)
    vdir = os.path.join(VPW2, "renders")
    if os.path.isdir(vdir):
        for fn in sorted(os.listdir(vdir)):
            if not fn.endswith(".jpg"):
                continue
            if fn.endswith("-head.jpg"):
                rid = fn[:-9]
                shutil.copy2(os.path.join(vdir, fn),
                             os.path.join(CREATOR, "headshots", rid + ".jpg"))
                headshots[rid] = vdir
            else:
                rid = fn[:-4]
                shutil.copy2(os.path.join(vdir, fn),
                             os.path.join(CREATOR, "portraits", fn))
                portraits[rid] = vdir
    missing = []
    for rid in IDS:
        if rid not in portraits or rid not in headshots:
            missing.append((rid, rid in portraits, rid in headshots))
    return portraits, headshots, missing


def map_literal(name, ids):
    lines = [f"var {name} = {{"]
    row = []
    for rid in sorted(ids):
        row.append(f'"{rid}": 1')
        if len(row) == 4:
            lines.append("  " + ", ".join(row) + ",")
            row = []
    if row:
        lines.append("  " + ", ".join(row) + ",")
    lines.append("};")
    return "\n".join(lines)


def patch_appjs(portraits, headshots):
    path = os.path.join(CREATOR, "app.js")
    src = open(path).read()
    # 1. Replace the PORTRAITS map (12 entries) with the full map + HEADSHOTS.
    old_map = re.search(r"var PORTRAITS = \{[^}]*\};", src, re.S)
    assert old_map, "PORTRAITS map not found"
    new_maps = ("/* Full-body renders for the roster detail panel (2K shows the wrestler's\n"
                "   model beside the info). All 209 have one now: VPW2 textured renders\n"
                "   for the 98 VPW2 wrestlers, KoC2 renders (flat gray — KoC2 textures\n"
                "   not extracted yet) for the 111 KoC2-only wrestlers. Headshots are\n"
                "   dedicated close-up renders in headshots/, not crops — the v6 lane\n"
                "   found full-body crops don't make clean headshots. */\n"
                + map_literal("PORTRAITS", portraits) + "\n"
                + map_literal("HEADSHOTS", headshots))
    src = src[:old_map.start()] + new_maps + src[old_map.end():]
    # The old comment block above PORTRAITS is now stale — replace it too.
    src = src.replace(
        "/* Full-body renders for the roster detail panel (2K shows the wrestler's\n"
        "   model beside the info). Only 12 of the 209 have one — VPW2 hidden-25\n"
        "   renders, resized to 300px in portraits/. Everyone else gets no image.\n"
        "   These are full-body shots, NOT headshots: they don't crop into clean\n"
        "   nameplate portraits, so the nameplate keeps the initials tile. */\n",
        "")
    # 2. Roster backdrop img: hide on load error instead of a broken icon.
    old_img = ("bg.innerHTML = '<img class=\"rb-render\" src=\"portraits/' + sel.id + '.jpg\" alt=\"\">';")
    assert old_img in src, "roster-bg img line not found"
    src = src.replace(old_img,
        "bg.innerHTML = '<img class=\"rb-render\" src=\"portraits/' + sel.id + '.jpg\" alt=\"\" onerror=\"this.style.display=\\'none\\'\">';")
    # 3. Nameplate: headshot image inside the np-init tile (inline styles —
    #    no CSS edits; initials stay as the fallback if the image fails).
    old_np = '    $("np-init").textContent = w ? initials(w.name) : "";'
    assert old_np in src, "np-init line not found"
    new_np = ('    if (w && HEADSHOTS[w.id]) {\n'
              '      $("np-init").innerHTML = \'<img src="headshots/\' + w.id + \'.jpg" alt="" style="width:100%;height:100%;object-fit:cover;display:block" onerror="this.parentElement.textContent=\\\'\' + initials(w.name) + \'\\\'">\';\n'
              '    } else {\n'
              '      $("np-init").textContent = w ? initials(w.name) : "";\n'
              '    }')
    src = src.replace(old_np, new_np)
    # 4. Stale comment in renderRosterBg.
    src = src.replace(
        "/* Roster backdrop: the selected wrestler's full-body render, full-bleed\n"
        "   on the right (2K's roster screen is mostly image — the list is the\n"
        "   small thing). No render = a big typographic panel with their initials\n"
        "   and name. Only 12 of 209 have a render — the rest is a named gap. */",
        "/* Roster backdrop: the selected wrestler's full-body render, full-bleed\n"
        "   on the right (2K's roster screen is mostly image — the list is the\n"
        "   small thing). No render = a big typographic panel with their initials\n"
        "   and name (fallback only — all 209 have renders now). */")
    open(path, "w").write(src)
    return path


def main():
    check_only = "--check-only" in sys.argv
    portraits, headshots, missing = merge_images()
    print(f"portraits merged: {len(portraits)}/209, headshots merged: {len(headshots)}/209")
    if missing:
        print(f"MISSING ({len(missing)}):")
        for rid, p, h in missing:
            print(f"  {rid}: portrait={'Y' if p else 'NO'} headshot={'Y' if h else 'NO'}")
    if check_only:
        return
    if missing:
        print("NOT wiring app.js — files missing. Fix the gaps first.")
        sys.exit(1)
    patch_appjs(set(portraits), set(headshots))
    print("wired app.js: PORTRAITS + HEADSHOTS (209 each), roster-bg onerror, nameplate headshot")


if __name__ == "__main__":
    main()
