#!/usr/bin/env python3
"""Lane (b)4 — build the two pack handoffs from packs-manifest.json.

  HANDOFF-STOCK.md — for the LANDING lane (2fd05a4b): the ~25 stock base
    models join its conversion queue BEHIND its 45+27; they wire as
    FRONT/DEFAULT attires where they beat what's in hand.
  HANDOFF-ERA.md — for the ERA program: era attires (Jericho '08, Cody
    '11 Undashing, Big Evil Taker 2003, Punk '11 WM27, Orton '10,
    McIntyre x5, Rollins x8, KENTA x3, + Sheamus '10, Miz '11, Hardy '09,
    Bourne '09) — used INSTEAD of rebuilding those looks.

Run after pull_packs.py completes. Reads packs/packs-manifest.json +
packs/listings/*.txt. Writes packs/HANDOFF-STOCK.md + packs/HANDOFF-ERA.md
in the models workdir.
"""
import json
import os

W = os.path.dirname(os.path.abspath(__file__))
MANIFEST = os.path.join(W, "packs", "packs-manifest.json")

# pack num -> (stock base models in it, era attires in it)
# baseModel.mcd = that wrestler's stock 2K26 base model; the Attire .mcds
# are the era/alt looks. From the hunt report (REPORT.md Find 1).
ROLES = {
    2: (["Randy Orton (stock base)"], ["Randy Orton '10 (422_Attire)"]),
    3: (["Ted DiBiase (stock base)"], ["Ted DiBiase 2018 (136_Attire)"]),
    4: (["Chris Jericho (stock base)"],
        ["Chris Jericho '08 — JOEMASHUPS (154_Attire)"]),
    5: (["Evan Bourne (stock base)"], ["Evan Bourne '09 (148_Attire)"]),
    6: (["Cody Rhodes (stock base)"],
        ["Cody Rhodes '11 Undashing (543_Attire)"]),
    7: (["Undertaker (stock base)"],
        ["Undertaker Big Evil 2003 (210_Attire)"]),
    8: (["Santino Marella (stock base)", "Santina Marella (stock base)"],
        []),
    9: (["The Miz (stock base)"],
        ["The Miz '11, 2 variants (1422, 4 .mcds)"]),
    10: (["Jeff Hardy (stock base)"],
         ["Jeff Hardy SummerSlam '09 (112_Attire + prop shirt 3029)"]),
    11: (["KENTA (stock base)"], ["KENTA x3 variants (510, 6 .mcds)"]),
    13: (["Hornswoggle (stock base)"], []),
    14: (["Billy Gunn (stock base)", "Chuck Palumbo (stock base)",
          "Rico (stock base)"], []),
    15: (["CM Punk (stock base)"],
         ["CM Punk '11 WM27 (1371 WM27_2011 Attire)"]),
    16: (["Sheamus (stock base)"], ["Sheamus '10 (279_Attire)"]),
    17: (["Kenny Omega (stock base)"],
         ["Kenny Omega (112_Attire)"]),
    18: (["Wednesday Addams (custom slot 248, NOT stock)"], []),
    19: (["Liv Morgan (stock base)"],
         ["Liv Morgan — JOEMASHUPS (129_Attire, 20.96 MB)"]),
    20: (["Ted DiBiase Jr (stock base)"], []),
    21: (["Rhett Titus (stock base)"], []),
    22: (["(nested RAR — see inner inventory below)"], []),
    23: (["Drew McIntyre (stock base)"],
         ["McIntyre x5: Default, Backlash '25, Bad Blood '24, WarGames, "
          "WM39"]),
    24: ([], ["Seth Rollins x8: Netflix Debut, SNME XL, WM41, Messiah, "
              "SS2015, SHIELD, Kingslayer 2017, Default (attire-only, "
              "no baseModel)"]),
}


def main():
    manifest = json.load(open(MANIFEST))
    packs = sorted(manifest.values(), key=lambda r: r["pack"])
    ok = [p for p in packs if p.get("status") == "OK"]
    bad = [p for p in packs if p.get("status") != "OK"]

    stock_lines = [
        "# HANDOFF — archive.org 2K26 packs: STOCK BASE MODELS",
        "",
        "For the LANDING lane (2fd05a4b). Written by lane (b)4, 2026-11-22.",
        "",
        f"Packs pulled + verified: {len(ok)}/{len(packs)} "
        f"({sum(p.get('size', 0) for p in ok) / 1048576:.0f} MB staged).",
        "These ~25 stock base models join the landing lane's conversion",
        "queue BEHIND its 45+27 — they wire as FRONT/DEFAULT attires",
        "where they beat what's in hand (stock, not mods).",
        "Staged in ~/workspace/2k26-preextracted-hunt/downloads/web/ —",
        "extract + convert from the staged archives; do NOT re-download.",
        "",
    ]
    era_lines = [
        "# HANDOFF — archive.org 2K26 packs: ERA ATTIRES",
        "",
        "For the ERA program. Written by lane (b)4, 2026-11-22.",
        "",
        f"Packs pulled + verified: {len(ok)}/{len(packs)}.",
        "These era attires are used INSTEAD of rebuilding those looks —",
        "the .mcds below are the real era geometry + textures.",
        "Staged in ~/workspace/2k26-preextracted-hunt/downloads/web/.",
        "",
    ]
    if bad:
        for lines in (stock_lines, era_lines):
            lines.append("## FAILED / NOT PULLED")
            lines.append("")
            for p in bad:
                lines.append(f"- pack {p['pack']} {p['identifier']}: "
                             f"{p.get('status')} — "
                             f"{p.get('error', '')[:200]}")
            lines.append("")
    for p in ok:
        num = p["pack"]
        stock, era = ROLES.get(num, ([], []))
        mcds = p.get("mcds", [])
        mcd_list = ", ".join(
            f"{os.path.basename(m['path'])} ({m['size'] / 1048576:.2f} MB)"
            for m in mcds)
        if num == 22 and p.get("inner_mcds") is not None:
            im = p["inner_mcds"]
            mcd_list = ("INNER RAR: " + ", ".join(
                f"{os.path.basename(m['path'])}"
                for m in im[:20]))
            if len(im) > 20:
                mcd_list += f" +{len(im) - 20} more"
        header = (f"## pack {num} — {p['identifier']} "
                  f"({p['size'] / 1048576:.1f} MB, {p.get('entries')} "
                  f"entries, sha256 {p['sha256'][:16]}…)")
        body = [f"- staged: `{p['staged_path']}`",
                f"- .mcds: {mcd_list or '(none listed)'}"]
        if stock:
            stock_lines.append(header)
            stock_lines.append(f"- stock base models: {'; '.join(stock)}")
            stock_lines.extend(body)
            stock_lines.append("")
        if era:
            era_lines.append(header)
            era_lines.append(f"- era attires: {'; '.join(era)}")
            era_lines.extend(body)
            era_lines.append("")
    open(os.path.join(W, "packs", "HANDOFF-STOCK.md"), "w").write(
        "\n".join(stock_lines))
    open(os.path.join(W, "packs", "HANDOFF-ERA.md"), "w").write(
        "\n".join(era_lines))
    print(f"wrote HANDOFF-STOCK.md + HANDOFF-ERA.md ({len(ok)} packs OK, "
          f"{len(bad)} failed)")


if __name__ == "__main__":
    main()
