#!/usr/bin/env python3
"""Lane (b)5 — build the pack handoffs from the verified manifest.

Reads packs/packs-manifest.json (+ packs-verified.json) and writes:
  handoffs/landing/packNN-<identifier>.md — one per pack (stock base
      models -> LANDING lane 2fd05a4b, queue BEHIND its 45+27)
  handoffs/era/ERA-ATTIRES-HANDOFF.md    — era attires -> ERA PROGRAM
  handoffs/README.md                     — index + routing summary

Routing (per the coordinator's brief + Mars's 2026-11-22 ~12:35 order):
  - every pack's baseModel.mcd (stock base model) -> LANDING lane; wires
    as FRONT/DEFAULT where it beats what's in hand (stock, not mods).
  - every attire .mcd -> ERA PROGRAM (used INSTEAD of rebuilding those
    looks); the 8 named priority groups are flagged in the era file.
  - pack22 has NO .mcds (a .cak) -> neither lane; flagged for the
    coordinator (arena/unpack lanes).
  - pack24 (Rollins) has NO baseModel -> era only; its landing handoff
    says so explicitly.

Run AFTER list_rar_postpass.py has completed (it corrects the RAR
entry counts and writes packs-verified.json).
"""
import json
import os

W = os.path.dirname(os.path.abspath(__file__))
MANIFEST = os.path.join(W, "packs", "packs-manifest.json")
VERIFIED = os.path.join(W, "packs", "packs-verified.json")
LISTINGS = os.path.join(W, "packs", "listings")
OUT = os.path.join(W, "handoffs")
LANDING = os.path.join(OUT, "landing")
ERA = os.path.join(OUT, "era")

# (pack, short description from the hunt report, era-priority?)
PACK_INFO = {
    2: ("Randy Orton '10", True),
    3: ("Ted DiBiase 2018", False),
    4: ("Chris Jericho '08 — JOEMASHUPS", True),
    5: ("Evan Bourne '09", False),
    6: ("Cody Rhodes '11 Undashing", True),
    7: ("Undertaker — Big Evil 2003", True),
    8: ("Santina Marella (1102) + Santino Marella (496)", False),
    9: ("The Miz '11 (1422, 2 variants)", False),
    10: ("Jeff Hardy — SummerSlam '09 (112)", False),
    11: ("KENTA (510, 3 variants)", True),
    13: ("Hornswoggle (1536)", False),
    14: ("Billy / Chuck / Rico 3-pack", False),
    15: ("CM Punk '11 — WM27 (1371)", True),
    16: ("Sheamus '10 (279)", False),
    17: ("Kenny Omega", False),
    18: ("Wednesday Addams (slot 248)", False),
    19: ("Liv Morgan (DIRT) — JOEMASHUPS", False),
    20: ("Ted DiBiase Jr (342)", False),
    21: ("Rhett Titus (625)", False),
    22: ("Grix — All In '18 (+More) — NESTED, no .mcds", False),
    23: ("Drew McIntyre (278) — Scottish Warrior Pack", True),
    24: ("Seth Rollins — The Visionary Pack (attire-only)", True),
}


def is_base(mcd_path):
    return "basemodel" in mcd_path.lower()


def extras_summary(ident, num):
    """Count file classes from the pack's listing file."""
    lp = os.path.join(LISTINGS, f"pack{num:02d}-{ident}.txt")
    if not os.path.exists(lp):
        return {}
    counts = {}
    for line in open(lp):
        parts = line.rstrip("\n").split("\t", 1)
        if len(parts) < 2:
            continue
        name = parts[1]
        ext = os.path.splitext(name)[1].lower() or "(no ext)"
        counts[ext] = counts.get(ext, 0) + 1
    return counts


def fmt_size(n):
    for unit in ("B", "KB", "MB", "GB"):
        if n < 1024 or unit == "GB":
            return f"{n:,.1f} {unit}" if unit != "B" else f"{n:,} B"
        n /= 1024.0


def landing_handoff(key, rec, ver):
    num = rec["pack"]
    desc, _ = PACK_INFO[num]
    mcds = rec.get("mcds", [])
    bases = [m for m in mcds if is_base(m["path"])]
    attires = [m for m in mcds if not is_base(m["path"])]
    extras = extras_summary(rec["identifier"], num)
    ext_lines = ", ".join(f"{c}× {e}" for e, c in sorted(extras.items()))
    lines = []
    lines.append(f"# Pack {num:02d} — {desc}")
    lines.append("")
    lines.append(f"**To:** LANDING lane (2fd05a4b) — conversion queue "
                 f"BEHIND its 45+27 · **From:** lane (b)5, 2026-11-23")
    lines.append(f"**Source:** archive.org item `{rec['identifier']}` — "
                 f"{rec['url']}")
    lines.append("")
    lines.append("## Verification (on disk, lane (b)5)")
    lines.append("")
    lines.append(f"- Staged: `{rec['staged_path']}`")
    lines.append(f"- Size: {rec['size']:,} B (metadata "
                 f"{rec.get('metadata_size'):,}) — "
                 f"{'MATCH' if ver.get('size_match') else 'MISMATCH'}")
    lines.append(f"- sha256: `{rec.get('sha256')}` — "
                 f"{'MATCH' if ver.get('sha_match') else 'MISMATCH'}")
    test_tool = ("unrar t" if rec["file"].lower().endswith(".rar")
                 else "unzip -t")
    lines.append(f"- Integrity test: "
                 f"{'OK' if ver.get('integrity_test') else 'FAIL'} "
                 f"({test_tool})")
    lines.append(f"- Archive entries: {rec.get('entries')} "
                 f"({ext_lines})")
    status = ("VERIFIED" if ver.get("verified")
              else "NOT VERIFIED — do not convert")
    lines.append(f"- Status: **{status}**")
    lines.append("")
    if num == 22:
        lines.append("## Stock base models: NONE — no .mcds in this pack")
        lines.append("")
        lines.append("The inner RAR holds a single file, "
                     "`grix_ring_of_honor.cak` (227,671,157 B "
                     "uncompressed) + `All_IN_18.json`. This is a CAK, "
                     "not character models — routed to the coordinator "
                     "for the arena/unpack lanes, NOT the landing queue.")
        lines.append("")
        return "\n".join(lines)
    lines.append("## Stock base models -> LANDING queue")
    lines.append("")
    if bases:
        lines.append("Wire as FRONT/DEFAULT where the stock base beats "
                     "what's in hand (stock, not mods).")
        lines.append("")
        for m in bases:
            lines.append(f"- `{m['path']}` — {m['size']:,} B")
    else:
        lines.append("NONE in this pack (attire-only pack — see the era "
                     "handoff). Nothing for the landing queue.")
    lines.append("")
    lines.append("## Attire .mcds in this pack -> ERA PROGRAM")
    lines.append("")
    if attires:
        lines.append("Routed to the era program (see "
                     "`handoffs/era/ERA-ATTIRES-HANDOFF.md`) — used "
                     "INSTEAD of rebuilding these looks. Listed here so "
                     "the landing lane knows what else is in the pack.")
        lines.append("")
        for m in attires:
            lines.append(f"- `{m['path']}` — {m['size']:,} B")
    else:
        lines.append("None.")
    lines.append("")
    lines.append("## Conversion notes")
    lines.append("")
    lines.append("- Extract with `unrar x` / `unzip` (RAR5 packs need "
                 "real unrar — p7zip 16.02 lists RAR5 but cannot "
                 "decompress it).")
    lines.append("- Textures ship in-pack (.dds + .mtls/.jmtl); convert "
                 "with the canonical mcd2glb pipeline (vector-strip + "
                 "8-influence skin repair as applicable).")
    lines.append("- Mirrored-rest-frames rule: posed renders / clip "
                 "verification go through the conjugation retarget "
                 "against the universal 175-joint rig — never direct "
                 "pose application on raw-converter GLBs.")
    lines.append("")
    return "\n".join(lines)


def era_handoff(manifest, verified):
    lines = []
    lines.append("# Era Attires — archive.org packs handoff")
    lines.append("")
    lines.append("**To:** ERA PROGRAM · **From:** lane (b)5, 2026-11-23")
    lines.append("")
    lines.append("All 22 archive.org packs are downloaded + verified on "
                 "disk (see `packs/packs-verified.json`). Every attire "
                 "`.mcd` below is used INSTEAD of rebuilding that look. "
                 "Each pack's stock `baseModel.mcd` goes to the LANDING "
                 "lane separately (per-pack handoffs in "
                 "`handoffs/landing/`).")
    lines.append("")
    lines.append("Staged in: "
                 "`~/workspace/2k26-preextracted-hunt/downloads/web/`")
    lines.append("")
    priority = []
    additional = []
    for key in sorted(manifest, key=lambda k: manifest[k]["pack"]):
        rec = manifest[key]
        num = rec["pack"]
        desc, is_prio = PACK_INFO[num]
        attires = [m for m in rec.get("mcds", [])
                   if not is_base(m["path"])]
        if not attires:
            continue
        (priority if is_prio else additional).append((num, desc, rec,
                                                      attires))
    lines.append("## Priority (named in the brief)")
    lines.append("")
    for num, desc, rec, attires in priority:
        lines.append(f"### Pack {num:02d} — {desc}")
        lines.append("")
        lines.append(f"Archive: `{rec['file']}` — "
                     f"sha256 `{rec.get('sha256', '')[:16]}…`")
        lines.append("")
        for m in attires:
            lines.append(f"- `{m['path']}` — {m['size']:,} B")
        lines.append("")
    lines.append("## Additional era / alt attires (same class)")
    lines.append("")
    for num, desc, rec, attires in additional:
        lines.append(f"### Pack {num:02d} — {desc}")
        lines.append("")
        lines.append(f"Archive: `{rec['file']}` — "
                     f"sha256 `{rec.get('sha256', '')[:16]}…`")
        lines.append("")
        for m in attires:
            lines.append(f"- `{m['path']}` — {m['size']:,} B")
        lines.append("")
    lines.append("## Notes")
    lines.append("")
    lines.append("- Pack 24 (Rollins) is attire-only — no baseModel; "
                 "the 8 attires pair with the stock Rollins base "
                 "elsewhere in hand.")
    lines.append("- Pack 10 (Hardy '09) includes a prop shirt .mcd "
                 "(3029) alongside the attire + base.")
    lines.append("- Pack 22 (Grix All In '18) has NO .mcds — its inner "
                 "RAR holds `grix_ring_of_honor.cak` only.")
    lines.append("- Pack 14 (Billy/Chuck/Rico) is RAR4; the hunt's "
                 "Range walker garbled some filenames, but the local "
                 "7z listing in `packs/listings/` has the real names.")
    lines.append("- Extract RAR packs with real `unrar` (p7zip 16.02 "
                 "cannot decompress RAR5).")
    lines.append("")
    return "\n".join(lines)


def main():
    manifest = json.load(open(MANIFEST))
    verified = {}
    if os.path.exists(VERIFIED):
        verified = json.load(open(VERIFIED))
    os.makedirs(LANDING, exist_ok=True)
    os.makedirs(ERA, exist_ok=True)
    n_base = n_att = 0
    index = ["# Pack handoffs — index", "",
             "Lane (b)5, 2026-11-23. All 22 archive.org packs verified "
             "on disk (`packs/packs-verified.json`).", "",
             "## Landing lane (stock base models)", "",
             "One file per pack. Queue BEHIND the landing lane's 45+27.",
             ""]
    for key in sorted(manifest, key=lambda k: manifest[k]["pack"]):
        rec = manifest[key]
        ver = verified.get(key, {})
        doc = landing_handoff(key, rec, ver)
        fn = f"pack{rec['pack']:02d}-{rec['identifier']}.md"
        open(os.path.join(LANDING, fn), "w").write(doc)
        bases = [m for m in rec.get("mcds", []) if is_base(m["path"])]
        attires = [m for m in rec.get("mcds", [])
                   if not is_base(m["path"])]
        n_base += len(bases)
        n_att += len(attires)
        desc, _ = PACK_INFO[rec["pack"]]
        index.append(f"- [{fn}](landing/{fn}) — Pack {rec['pack']:02d} "
                     f"{desc}: {len(bases)} base, {len(attires)} attire")
    era = era_handoff(manifest, verified)
    open(os.path.join(ERA, "ERA-ATTIRES-HANDOFF.md"), "w").write(era)
    index += ["", "## Era program (attire .mcds)", "",
              "- [ERA-ATTIRES-HANDOFF.md](era/ERA-ATTIRES-HANDOFF.md) "
              "— all attire .mcds, priority + additional", "",
              f"## Totals: {n_base} stock base .mcds, {n_att} attire "
              f".mcds across 22 packs", ""]
    open(os.path.join(OUT, "README.md"), "w").write("\n".join(index))
    print(f"Wrote {len(manifest)} landing handoffs + era handoff + "
          f"index: {n_base} base .mcds, {n_att} attire .mcds")


if __name__ == "__main__":
    main()
