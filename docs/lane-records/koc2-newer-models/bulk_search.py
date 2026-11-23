#!/usr/bin/env python3
"""Bulk PWM search for all 202 non-2K26-stock roster wrestlers.

Searches by full name + last name + known aliases. Saves raw results to
pwm_search_raw.json (term -> list of items). Token is re-fetched from the
public PWM homepage (see pwm.py) — never stored in a file.
"""
import json, re, sys, time
sys.path.insert(0, "/home/hatch/workspace/koc2-newer-models")
from pwm import api, get_token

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
    "Stan Hansen": ["Stan Hansen"],
    "Power Warrior": [],  # same person as Kensuke Sasaki; hunt under Sasaki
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
}

STOCK = {"AKIRA", "D-Lo Brown", "Great Muta", "Jamal", "Keiji Mutoh",
         "Shinsuke Nakamura", "Vader"}

def terms_for(name):
    terms = [name]
    parts = name.split()
    if len(parts) >= 2:
        last = parts[-1]
        if len(last) > 2 and last not in ("Jr.", "Jr"):
            terms.append(last)
    terms += ALIASES.get(name, [])
    return terms

def main():
    roster = json.load(open("/home/hatch/workspace/koc2-newer-models/roster209.json"))
    hunt = [w["name"] for w in roster if w["name"] not in STOCK]
    print("hunt names:", len(hunt))
    term_to_names = {}
    for name in hunt:
        for t in terms_for(name):
            term_to_names.setdefault(t, []).append(name)
    terms = sorted(term_to_names)
    print("unique search terms:", len(terms))
    token = get_token()
    out = {}
    for i, t in enumerate(terms):
        try:
            res = api("/api/data/2km_uploads",
                      {"search": t, "approved": 1, "per_page": 100}, token)
            items = res.get("data", []) or []
            total = res.get("total", len(items))
            page = 1
            while len(items) < total and page < 3:
                page += 1
                res2 = api("/api/data/2km_uploads",
                           {"search": t, "approved": 1, "per_page": 100, "page": page}, token)
                items += res2.get("data", []) or []
            slim = [{
                "id": it.get("id"), "token": it.get("token"), "title": it.get("title"),
                "tags": it.get("tags"), "game": it.get("game"),
                "category": it.get("category"), "date": it.get("date"),
                "owner_name": it.get("owner_name"), "owner": it.get("owner"),
                "downloads": it.get("downloads"), "url": it.get("url"),
            } for it in items]
            out[t] = slim
            if (i + 1) % 25 == 0:
                print(f"{i+1}/{len(terms)} terms done, last '{t}': {len(slim)} items (total {total})", flush=True)
        except Exception as e:
            print(f"ERROR term '{t}': {e}", flush=True)
            out[t] = []
        time.sleep(0.25)
    json.dump({"term_to_names": term_to_names, "results": out},
              open("/home/hatch/workspace/koc2-newer-models/pwm_search_raw.json", "w"), indent=1)
    print("saved pwm_search_raw.json")

if __name__ == "__main__":
    main()
