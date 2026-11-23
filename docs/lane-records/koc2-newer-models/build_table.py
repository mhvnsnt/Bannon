#!/usr/bin/env python3
"""Build the per-wrestler hunt table (CSV + JSON) for all 209.

Sources: roster209.json, candidates.json (PWM filter), tris_koc2.json,
tris_vpw2.json, stock list, hand-verified special cases.
Download results (from the two download children) are merged in afterwards
via download_results.json — see merge_downloads.py.
"""
import json, csv

WD = "/home/hatch/workspace/koc2-newer-models"

STOCK = {
    "Shinsuke Nakamura": 630, "Vader": 337, "Great Muta": 1117,
    "Keiji Mutoh": 1117, "AKIRA": 707, "D-Lo Brown": 1328, "Jamal": 1301,
}

# Game-original characters with no real-world counterpart (VPW2 originals +
# generic trainees). KoC2/VPW2 model stays their only attire.
FICTIONAL = {
    "#2 Trainee", "#3 Trainee", "#4 Trainee", "Trainee",
    "Azteca Dragoon", "El Masquerade", "Cassandra Galilei", "Cassandra Onizuka",
    "Gordon Cry", "Gurjan Tamwell", "Andy The Gigant", "Bo Lassen",
    "Bomber Tsukamoto", "Eison Inoshita", "Hayate", "Issei Shintani",
    "Amigo Inamura", "Asuka Matsunaga", "Caesar Masakado", "Daddy Fang Jr",
    "Dr. Jr.", "King Kong Freddie", "MICHI Takamoku", "Mixer Kajiro",
    "Muran Nanba", "Nakamichi Oyama", "Narumi Saito", "Ninja Tasuke",
    "Nixon Bracey", "Professor Kill", "Python TOKIO", "Rugger Mennai",
    "Seira Schmidt", "Space Elwin", "Teddy Barry", "Teddy Fang", "The Jackal",
    "Tsunehiko Takanaka", "Tsuyoshi Niota", "Wolf Man", "Mini Dragoon",
    "King Joe", "King Adamo",
}

# Hand-verified special cases: name -> dict of overrides
SPECIAL = {
    "Mitsuharu Misawa": {
        "status": "Patreon-gated",
        "newest": "WWE 2K25 mod by Discovery (Patreon/Discord) + WWE 2K23 mod by BANTAM (paid commission, Patreon)",
        "notes": "No free PWM version. 2K25: patreon.com/dotdiscovery (Discord download). 2K23: patreon.com/banbantam2k, file Mitsuharu_Misawa_by_BANbantam_-_WWE2K23.rar. NOT downloaded (paid gate — Mars's free-only rule).",
        "era": "needs build (or Patreon release watch)",
    },
    "The Predator": {
        "status": "unverified",
        "newest": "None verified — 'The Predator' by CaW Life (2K19, PWM id 4191) has no preview/details; author makes Mortal Kombat characters, so it is most likely the movie alien, not the wrestler",
        "notes": "Not counted as a win. Do not download without a preview check.",
        "era": "n/a",
    },
    "Power Warrior": {
        "status": "downloaded-free (2K19 fallback)",
        "newest": "Same person as Kensuke Sasaki — shares his mod: KENSUKE SASAKI V2 by Dimma, WWE 2K19 (PWM id 9906)",
        "notes": "Power Warrior is Sasaki's persona; one hunt, not two. The Sasaki mod is the model for both roster entries.",
        "era": "needs build (Power Warrior gear on the Sasaki model)",
    },
    "KENTA": {
        "era": "ERA MATCH FOUND: KENTA 2003 by Dimma (2K19, PWM id 9923) is the KoC2-era look on a 2K19 model — download as the era attire alongside the 2K23 main mod",
    },
    "C.W. Anderson": {
        "notes": "The 2K19 listing is a 2K24 model backported to 2K19 (title: 'CW ANDERSON 2k24 Backport') — the model itself is 2K24-quality.",
    },
    "Vader": {
        "notes": "Breezus Vader RAW '12 (2K26) already in hand. Closest era mod 'Big Van Vader & Harley Race 93-94' (2K25, thomasjlewis8) is LISTED but its Google Drive source 404s — dead, not downloadable. 2004 NJPW gear must be built on the 2K26 stock 337 model.",
    },
    "Shinsuke Nakamura": {
        "notes": "Young short-hair + orange-boots/silver-pants KoC2-era look does NOT exist as a mod (deep-dive). Downloaded this lane: NOAH (2K23, JackCrimsonCAWs) + '15-19 PACK (2K25, SES_HEAD) — both long-haired, later-era. Young look must be built on stock 630.",
    },
    "Black Tiger": {
        "notes": "Red scorpion tights outfit does NOT exist as a mod (deep-dive). Only artifact: Dimma's 2K19 mask (black/gold, mask-only, author warns it crashes for some). Must be built — natural base is the 2K26 Eddie Guerrero stock model (Eddie was Black Tiger II).",
    },
    "Great Muta": {
        "notes": "In-hand mod: GREAT_MUTA_05 by ThaGreatMuta (2K25-era, slot 1109, .mcd + textures) from the earlier pull — fallback until the 2K26 stock model is unpacked.",
    },
    "Kaiser": {
        "notes": "All 'Kaiser' PWM hits are Ludwig Kaiser (Marcel Barthel) — a DIFFERENT person. The KoC2 Kaiser has no mod.",
    },
    "Scorpio": {
        "notes": "PWM 'Scorpio' hits are Mortal Kombat Scorpion and Scorpio Sky — different characters. '2 Cold Scorpio' search returns 0 items.",
    },
    "Johnny Ace": {
        "notes": "'Johnny Ace' search returns 0 items; 'John Laurinaitis' returns 1 non-character item. No mod.",
    },
    "The Gladiator": {
        "notes": "The 2K26 hit is the Extreme Invitational Pack (JackCrimsonCAWs) — tags list Mike Awesome (= The Gladiator) + Trent Acid. Pack contents to be verified on download.",
    },
    "Vansack Acid": {
        "notes": "The 2K26 hit is the Extreme Invitational Pack (JackCrimsonCAWs) — tags list Trent Acid (= Vansack Acid) + Mike Awesome. Pack contents to be verified on download.",
    },
}

from datetime import datetime

def fmt_date(s):
    if not s:
        return "?"
    for fmt in ("%Y-%m-%d %H:%M:%S", "%Y/%m/%d",
                "%B %d, %Y, %I:%M %p", "%B %d, %Y"):
        try:
            return datetime.strptime(s.strip(), fmt).strftime("%Y-%m-%d")
        except ValueError:
            continue
    return str(s)[:12].strip()

def game_label(g):
    return {"wwe 2k26": "2K26", "wwe 2k25": "2K25", "wwe 2k24": "2K24",
            "wwe 2k23": "2K23", "wwe 2k22": "2K22", "wwe 2k20": "2K20",
            "wwe 2k19": "2K19"}.get((g or "").lower(), g)

def main():
    roster = json.load(open(f"{WD}/roster209.json"))
    cands = json.load(open(f"{WD}/candidates.json"))
    tk = json.load(open(f"{WD}/tris_koc2.json"))
    tv = json.load(open(f"{WD}/tris_vpw2.json"))

    rows = []
    for w in roster:
        name = w["name"]
        slug = w["id"]
        games = []
        if w.get("koc2") is not None:
            games.append("KoC2")
        if w.get("vpw2") is not None:
            games.append("VPW2")
        koc2_tris = tk.get(f"{slug}.glb")
        vpw2_tris = tv.get(f"{slug}.obj")
        old_parts = []
        if koc2_tris:
            old_parts.append(f"KoC2 ({koc2_tris:,} tris)")
        if vpw2_tris:
            old_parts.append(f"VPW2 ({vpw2_tris:,} tris)")
        old_model = " + ".join(old_parts) if old_parts else "none in creator data"
        old_attire = " + ".join(f"{g} default attire" for g in games) if games else ""

        sp = SPECIAL.get(name, {})
        c = cands.get(name, {})
        best_newer = c.get("best_newer")
        best_any = c.get("best_any")

        if name in STOCK:
            status = "exists-in-2K26-stock-needs-unpack"
            newest = (f"WWE 2K26 stock, charId {STOCK[name]} "
                      f"(model exists in-game; file recovery via FitGirl unpack, Bannon side owns)")
            era = "needs build via customization engine"
        elif name in FICTIONAL:
            status = "game-original (no real counterpart)"
            newest = "None — game-original character, no newer model exists anywhere"
            era = "n/a"
        elif best_newer:
            g = game_label(best_newer["game"])
            status = f"found-free ({g})"
            newest = (f"{best_newer['title']} — {best_newer['author']}, "
                      f"WWE {g}, {fmt_date(best_newer['date'])}, "
                      f"PWM id {best_newer['id']}, {best_newer['downloads']} downloads")
            era = "needs build via customization engine"
        elif best_any:
            g = game_label(best_any["game"])
            status = f"found-free ({g} fallback)"
            newest = (f"{best_any['title']} — {best_any['author']}, "
                      f"WWE {g}, {fmt_date(best_any['date'])}, "
                      f"PWM id {best_any['id']}, {best_any['downloads']} downloads")
            era = "needs build via customization engine"
        else:
            status = "doesn't exist anywhere (PWM + web spot-check)"
            newest = "None found — no PWM character mod; web spot-check found nothing for the major names"
            era = "needs build via customization engine"

        # special-case overrides
        if "status" in sp:
            status = sp["status"]
        if "newest" in sp:
            newest = sp["newest"]
        if "era" in sp:
            era = sp["era"]
        notes = sp.get("notes", "")

        # quality-ordered attire list
        attires = []
        if name in STOCK:
            attires.append(f"1. 2K26 stock model (charId {STOCK[name]}) [FRONT once unpacked]")
        elif best_newer:
            attires.append(f"1. {best_newer['title']} ({game_label(best_newer['game'])} mod) [FRONT]")
        elif best_any:
            attires.append(f"1. {best_any['title']} ({game_label(best_any['game'])} mod) [FRONT]")
        if name in SPECIAL and name in ("Power Warrior",):
            attires.append("1. KENSUKE SASAKI V2 (2K19 mod, shared with Sasaki) [FRONT]")
        if name == "Mitsuharu Misawa":
            attires.append("1. 2K25 mod by Discovery / 2K23 mod by BANTAM [FRONT if the Patreon gate ever lifts]")
        if koc2_tris:
            attires.append(f"{len(attires)+1}. KoC2 model ({koc2_tris:,} tris) [kept as later attire]")
        if vpw2_tris:
            attires.append(f"{len(attires)+1}. VPW2 model ({vpw2_tris:,} tris) [kept as later attire]")
        attires.append(f"{len(attires)+1}. 3JS procedural [DEAD LAST]")
        if name in FICTIONAL and not (koc2_tris or vpw2_tris):
            attires = ["1. KoC2/VPW2 model [only attire]", "2. 3JS procedural [DEAD LAST]"]

        rows.append({
            "name": name, "roster_id": slug, "games": "/".join(games),
            "height_cm": w.get("height_cm"),
            "old_model": old_model, "old_attire": old_attire,
            "newest_model": newest, "status": status,
            "era_attire_status": era,
            "quality_ordered_attires": " | ".join(attires),
            "notes": notes,
        })

    json.dump(rows, open(f"{WD}/table.json", "w"), indent=1)
    with open(f"{WD}/newer_models.csv", "w", newline="") as f:
        wr = csv.DictWriter(f, fieldnames=list(rows[0].keys()))
        wr.writeheader()
        wr.writerows(rows)

    from collections import Counter
    print("rows:", len(rows))
    print(Counter(r["status"] for r in rows))

if __name__ == "__main__":
    main()
