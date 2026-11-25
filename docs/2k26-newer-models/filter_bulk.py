#!/usr/bin/env python3
"""Filter bulk PWM search results into per-wrestler candidate matches.

Rules:
- Only category == "character" (models, not gfx/sound/movesets).
- Newest-game ranking: 2K26 > 2K25 > 2K24 > 2K23 > 2K22 > 2K20 > 2K19.
  Only 2K26/25/24/23 count as "newer model" wins; older games recorded as fallback.
- The wrestler's name (or alias) must appear in the TITLE or TAGS — a match
  only in the details field (e.g. "replaces X", "fought against X") is a
  false positive and is dropped.
"""
import json, re

GAME_RANK = {"wwe 2k26": 7, "wwe 2k25": 6, "wwe 2k24": 5, "wwe 2k23": 4,
             "wwe 2k22": 3, "wwe 2k20": 2, "wwe 2k19": 1}
NEWER = {"wwe 2k26", "wwe 2k25", "wwe 2k24", "wwe 2k23"}

ALIASES = {
    "Mike Barton": ["Bart Gunn"],
    "Naofumi Yamamoto": ["Yoshi Tatsu"],
    "KENTA": ["Hideo Itami"],
    "Low Ki": ["Kaval"],
    "The Gladiator": ["Mike Awesome"],
    "Gigantes": ["El Gigante"],
    "Scorpio": ["2 Cold Scorpio"],
    "Buchanan": ["Bull Buchanan"],
    "Vansack Acid": ["Trent Acid"],
    "Johnny Ace": ["John Laurinaitis"],
    "Big John Tenta": ["Earthquake"],
    "Jushin Thunder Liger": ["Jushin Liger"],
    "Kensuke Sasaki": ["Power Warrior"],
    "Black Tiger": ["Black Tiger II"],
    "Giant Baba": ["Baba"],
    "Abdullah The Butcher": ["Abdullah"],
    "Masakatsu Funaki": ["Funaki"],
    "Tatsuhito Takaiwa": ["Ryuji Takaiwa"],
    "Taiyo Kea": ["Kea Taiyo"],
    "KAZ Hayashi": ["Kaz Hayashi"],
    "C.W. Anderson": ["CW Anderson"],
    "Daddy Fang Jr": ["Daddy Fang"],
    "Power Warrior": ["Kensuke Sasaki"],
}

def norm(s):
    return re.sub(r"[^a-z0-9]+", " ", (s or "").lower()).strip()

def name_in(name, title, tags):
    """True if the name appears in title/tags as WHOLE TOKENS.

    Substring matching caused false positives (e.g. "scorpio" inside the tag
    "scorpionix", "kenta" inside "kenta kobashi" for the wrong Kenta).
    """
    nt = (norm(title) + " " + norm(tags)).split()
    nn = norm(name).split()
    if not nn:
        return False
    return all(t in nt for t in nn)

# Per-wrestler exclusion rules (wrong-person disambiguation, verified by hand)
EXCLUDE = {
    "KENTA": ["kobashi"],          # KENTA KOBASHI is a different wrestler
    "Kenta Kobashi": [],           # requires kobashi (handled by name match)
    "Kaiser": ["ludwig"],          # Ludwig Kaiser is a different wrestler
    "Scorpio": ["sky", "scorpion", "scorpionix"],  # Scorpio Sky / MK Scorpion
}
REQUIRE = {
    "Kenta Kobashi": ["kobashi"],
}
# Never auto-count: no preview/details to verify; author makes Mortal Kombat
# characters, so "The Predator" is most likely the movie alien, not the wrestler.
NEVER = {"The Predator"}
# Hand-verified best pick overrides (PWM id wins over the date sort)
OVERRIDE_BEST = {
    # Golga is the masked Oddities joke persona; Earthquake (2 attires) is the
    # main Tenta model, same author + game, 3x the downloads.
    "Big John Tenta": 12966,
}

from datetime import datetime

def parse_date(s):
    """Parse PWM's mixed date formats; unparseable -> epoch."""
    if not s:
        return datetime(1970, 1, 1)
    for fmt in ("%Y-%m-%d %H:%M:%S", "%Y/%m/%d",
                "%B %d, %Y, %I:%M %p", "%B %d, %Y"):
        try:
            return datetime.strptime(s.strip(), fmt)
        except ValueError:
            continue
    return datetime(1970, 1, 1)

def main():
    raw = json.load(open("/home/hatch/workspace/koc2-newer-models/pwm_search_raw.json"))
    results = raw["results"]
    term_to_names = raw["term_to_names"]
    roster = json.load(open("/home/hatch/workspace/koc2-newer-models/roster209.json"))
    stock = {"AKIRA", "D-Lo Brown", "Great Muta", "Jamal", "Keiji Mutoh",
             "Shinsuke Nakamura", "Vader"}

    # gather items per wrestler (dedup by id)
    per = {}
    for term, items in results.items():
        for name in term_to_names.get(term, []):
            for it in items:
                per.setdefault(name, {})[it["id"]] = it

    out = {}
    for w in roster:
        name = w["name"]
        if name in stock:
            continue
        cands = []
        for it in per.get(name, {}).values():
            if (it.get("category") or "").lower() != "character":
                continue
            g = norm(it.get("game") or "")
            if g not in GAME_RANK:
                continue
            # name must be in title or tags (whole tokens)
            keys = [name] + ALIASES.get(name, [])
            if not any(name_in(k, it.get("title"), it.get("tags")) for k in keys):
                continue
            # wrong-person exclusions
            toks = (norm(it.get("title")) + " " + norm(it.get("tags"))).split()
            if any(e in toks for e in EXCLUDE.get(name, [])):
                continue
            if any(r not in toks for r in REQUIRE.get(name, [])):
                continue
            cands.append({
                "id": it["id"], "title": it.get("title"), "game": it.get("game"),
                "rank": GAME_RANK[g], "date": it.get("date"),
                "author": it.get("owner_name"), "downloads": it.get("downloads"),
                "url": it.get("url"), "tags": it.get("tags"),
            })
        if name in NEVER:
            cands = []
        # newest game, then newest date, then most downloads
        cands.sort(key=lambda c: (c["rank"], parse_date(c["date"]), c["downloads"] or 0),
                   reverse=True)
        newer = [c for c in cands if norm(c["game"]) in NEWER]
        best_newer = newer[0] if newer else None
        if name in OVERRIDE_BEST:
            ov = [c for c in newer if c["id"] == OVERRIDE_BEST[name]]
            if ov:
                best_newer = ov[0]
        out[name] = {
            "roster_id": w["id"], "koc2": w.get("koc2"), "vpw2": w.get("vpw2"),
            "best_newer": best_newer,
            "best_any": cands[0] if cands else None,
            "n_newer": len(newer), "n_any": len(cands),
            "all_newer": newer,
            "all_any": cands,
        }
    json.dump(out, open("/home/hatch/workspace/koc2-newer-models/candidates.json", "w"), indent=1)
    wins = [n for n, v in out.items() if v["best_newer"]]
    anyhits = [n for n, v in out.items() if v["best_any"]]
    print(f"wrestlers surveyed: {len(out)}")
    print(f"with a 2K26/25/24/23 character mod: {len(wins)}")
    print(f"with any 2K character mod (incl. older): {len(anyhits)}")
    print(f"with NOTHING on PWM: {len(out) - len(anyhits)}")
    print("\n--- 2K26/25/24/23 wins ---")
    for n in sorted(wins):
        b = out[n]["best_newer"]
        print(f"  {n}: [{b['game']}] {b['date']} by {b['author']} dl={b['downloads']} :: {b['title']} (id={b['id']}, {out[n]['n_newer']} newer cands)")
    print("\n--- older-game only (2K22/20/19) ---")
    for n in sorted(set(anyhits) - set(wins)):
        b = out[n]["best_any"]
        print(f"  {n}: [{b['game']}] {b['date']} by {b['author']} :: {b['title']} (id={b['id']})")

if __name__ == "__main__":
    main()
