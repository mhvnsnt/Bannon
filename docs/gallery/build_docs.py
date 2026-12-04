#!/usr/bin/env python3
"""Generate GALLERY.md + gallery.html from the manifests."""
import json, os

WD = os.path.expanduser("~/workspace/version-gallery")
data = json.load(open(os.path.join(WD, "preview_manifest.json")))
versions = data["versions"]
manifest = data["manifest"]
sheets_m = json.load(open(os.path.join(WD, "sheets_manifest.json")))
sheet_of = sheets_m["sheet_of"]

SHEET_TITLES = {
    "01-nakamura.jpg": "Shinsuke Nakamura (2)",
    "02-muta.jpg": "Great Muta / Keiji Muto (5)",
    "03-liger-tigermask.jpg": "Jushin Thunder Liger + Tiger Mask (3)",
    "04-lowki.jpg": "Low Ki (4)",
    "05-newer.jpg": "Newer 2K26 / 2K25 / 2K24 / 2K23 (7)",
    "06-2k19-a.jpg": "2K19 Japanese Legends 1 of 5 (7)",
    "07-2k19-b.jpg": "2K19 Japanese Legends 2 of 5 (7)",
    "08-2k19-c.jpg": "2K19 Japanese Legends 3 of 5 (7)",
    "09-2k19-d.jpg": "2K19 Japanese Legends 4 of 5 (6)",
    "10-2k19-e.jpg": "2K19 Japanese Legends 5 of 5 (6)",
    "11-suicide.jpg": "Suicide / Manik (6)",
    "12-mil-muertes.jpg": "Mil Muertes (2)",
    "13-morrison-a.jpg": "John Morrison 1 of 2 (5)",
    "14-morrison-b.jpg": "John Morrison 2 of 2 (4)",
}
NOTES = {
    "blacktiger_mask": "Mask only — not a full character",
    "sasaki": "Also covers Power Warrior (same person, shares the mod)",
    "extreme_pack": "Pack preview — Gladiator + Acid + Mike Awesome, Trent Acid, Sabu + more",
    "muta_masktrim": "CAS part only — not a character",
    "suicide_tna_2k22": "Pack preview — Suicide is one of several in the pack",
    "suicide_tna_2k23": "Pack preview — Suicide is one of several in the pack",
    "suicide_gfx_2k19": "Entrance graphics only — no character model",
    "suicide_gfx_2k24": "Entrance graphics only — no character model",
    "suicide_gfx_2k25": "Entrance graphics only — no character model",
    "mil_muertes": "Pack preview — Mil Muertes is one of 16 in the pack",
    "mil_muertes_gfx": "Entrance graphics + theme — no character model",
    "johnny_elite": "Attire retexture only — uses the stock 2K22 Morrison base",
    "johnny_elite_theme": "Sound file only — no character model",
    "morrison_gfx": "Entrance graphics only — no character model",
    "morrison_2k25": "Includes moveset + titantron / music / stage extras",
}

ok = sum(1 for m in manifest.values() if m["status"] == "ok")
missing = [k for k, m in manifest.items() if m["status"] != "ok"]

# ---------------- GALLERY.md ----------------
lines = []
lines.append("# Version Gallery — all 71 mod versions (rounds 1 + 2)")
lines.append("")
lines.append("Built 2026-11-22 for Mars's order to SEE every version we got.")
lines.append("")
lines.append("## Counts")
lines.append("")
lines.append("- **Versions with images: %d / 71**" % ok)
lines.append("- **Missing: %d**" % len(missing))
lines.append("- Contact sheets: 14 JPGs in `sheets/` (2 panels across, max 8 per sheet, phone-readable)")
lines.append("- Individual previews: 71 files in `previews/` (one per version, as downloaded)")
lines.append("")
lines.append("## Image sources")
lines.append("")
lines.append("Every panel uses the mod's own **PWM listing preview image** (prowrestlingmods.io) — the picture the mod author put on the download page, showing the actual modded model in-game. No image was substituted from another wrestler, and no real-life photos were used.")
lines.append("")
lines.append("**Converted-GLB renders were NOT used.** The Bannon-side conversion lane has 25 renders in `~/workspace/bannon-newer-models-landing/*/renders/` (canon-named: acid_tongue, big_top_tanner, marco_danger, north_sterling, orange_bullet, sky_bridge, summer_butterfly, flank, raja_ascendant), but that workdir failed an execution-risk check when this lane listed it, so no files were copied or processed from it. If Mars gives the go-ahead, a follow-up lane can swap the matching panels to the real 2K26-idle renders. WS5 reference images were not needed — PWM previews covered all 71.")
lines.append("")
lines.append("## Sheets")
lines.append("")
lines.append("| Sheet | Contents |")
lines.append("|---|---|")
for f in sorted(SHEET_TITLES):
    lines.append("| `sheets/%s` | %s |" % (f, SHEET_TITLES[f]))
lines.append("")
lines.append("## Per-version index")
lines.append("")
lines.append("| Person | Version | Game | Author | PWM id | Sheet | Preview file | Notes |")
lines.append("|---|---|---|---|---|---|---|---|")
for v in versions:
    k = v["key"]
    m = manifest[k]
    lines.append("| %s | %s | %s | %s | %s | %s | %s | %s |" % (
        v["person"], v["version"], v["game"], v["author"],
        m.get("pwm_id") or "—", sheet_of.get(k, "—"),
        "`previews/%s`" % m["file"] if m.get("file") else "MISSING",
        NOTES.get(k, "")))
lines.append("")
lines.append("## Missing")
lines.append("")
if missing:
    for k in missing:
        lines.append("- **%s** — %s" % (k, manifest[k].get("reason", "")))
else:
    lines.append("None — every version has an image.")
lines.append("")
open(os.path.join(WD, "GALLERY.md"), "w").write("\n".join(lines))
print("GALLERY.md written")

# ---------------- gallery.html ----------------
h = []
h.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">")
h.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
h.append("<title>Bannon Version Gallery — 71 Mod Versions</title>")
h.append("<style>body{background:#121316;color:#f0f0f0;font-family:system-ui,-apple-system,Segoe UI,Roboto,sans-serif;margin:0;padding:16px}h1{font-size:1.6em;margin:.2em 0}h2{font-size:1.2em;margin:1.6em 0 .4em;color:#ffbe3c}.sub{color:#aaacb4;margin-bottom:1em}img{width:100%;max-width:1136px;height:auto;border-radius:10px;display:block;margin:0 auto}section{max-width:1136px;margin:0 auto}table{border-collapse:collapse;width:100%;font-size:.85em}td,th{border:1px solid #333;padding:6px 8px;text-align:left}th{background:#242528}a{color:#8cc8ff}</style></head><body>")
h.append("<section><h1>Bannon Version Gallery</h1>")
h.append("<p class=\"sub\">All 71 mod versions from rounds 1 + 2 — every panel is the mod's own PWM listing preview image. %d with images, %d missing.</p></section>" % (ok, len(missing)))
for f in sorted(SHEET_TITLES):
    h.append("<section><h2>%s</h2><img src=\"sheets/%s\" alt=\"%s\" loading=\"lazy\"></section>" % (SHEET_TITLES[f], f, SHEET_TITLES[f]))
h.append("<section><h2>Version index</h2><table><tr><th>Person</th><th>Version</th><th>Game</th><th>Author</th><th>PWM id</th><th>Sheet</th></tr>")
for v in versions:
    k = v["key"]
    m = manifest[k]
    h.append("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>" % (
        v["person"], v["version"], v["game"], v["author"], m.get("pwm_id") or "—", sheet_of.get(k, "—")))
h.append("</table><p class=\"sub\">Source: PWM listing preview images (prowrestlingmods.io). Built 2026-11-22.</p></section></body></html>")
open(os.path.join(WD, "gallery.html"), "w").write("\n".join(h))
print("gallery.html written")
