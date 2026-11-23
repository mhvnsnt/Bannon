#!/usr/bin/env python3
"""Generate 2K26_STOCK_COVERAGE.md from the audit data (deterministic)."""
import json, os, collections, re

OUT = os.path.expanduser("~/workspace/bannon-2k26-stock-audit")
inv_data = json.load(open(os.path.join(OUT, "inventory.json")))
inv = {int(k): v for k, v in inv_data["inventory"].items()}
pg = inv_data["persona_groups"]
cov = json.load(open(os.path.join(OUT, "coverage.json")))
st = json.load(open(os.path.join(OUT, "stock_table.json")))
results = cov["results"]

def ranges(ids):
    """Group sorted ints into (start, end, count) ranges."""
    out, s, p = [], None, None
    for i in sorted(ids):
        if s is None:
            s = p = i
        elif i == p + 1:
            p = i
        else:
            out.append((s, p, p - s + 1)); s = p = i
    if s is not None:
        out.append((s, p, p - s + 1))
    return out

named = {c: e for c, e in inv.items() if e["name"]}
unnamed = [c for c, e in inv.items() if not e["name"]]
yr = collections.Counter()
for e in inv.values():
    ys = tuple(sorted(e["years"]))
    yr[ys] += 1

stock = {p: r for p, r in results.items() if r["status"] == "STOCK"}
possible = {p: r for p, r in results.items() if r["status"] == "POSSIBLE"}
notstock = {p: r for p, r in results.items() if r["status"] == "NOT-STOCK"}
script = {p: r for p, r in results.items() if r["status"] == "SCRIPT"}
hunt_notstock = {p: r for p, r in notstock.items()
                 if any(s.startswith("hunt") for s in r["sources"])}
# canon481 NOT-STOCK entries (all are Latin-script by construction —
# Japanese ones are SCRIPT)
canon_notstock = sorted(p for p, r in notstock.items() if "canon481" in r["sources"])

L = []
L.append("# WWE 2K26 Stock Roster Audit — Coverage for Bannon")
L.append("")
L.append("**Date:** 2026-11-21 · **Lane:** bannon-2k26-stock-audit · **Branch:** muse/2k26-stock-audit")
L.append("**Sources:** 2K26 v1.06 (FitGirl, 14 CAKs) — charId/name tables, MyGM stars, entrance")
L.append("registry, moveset records, profiles, titantrons, CAK catalogs (bf01/bf03/bf50/bf52 full,")
L.append("bf02 197-entry sample), extracted .mcd set (166 files).")
L.append("")
L.append("> **Snapshot caveat:** our 2K26 data is v1.06. The current Steam depot has **15 CAKs**")
L.append("> (142.03 GiB) vs v1.06's 14 — newer MyFACTION personas and DLC added after v1.06 are")
L.append("> NOT in this audit. A newer snapshot would add them; per Mars's rule this lane does")
L.append("> NOT download from Steam. The SDB name pass (PR #227 decoded all 12 .sdb, 714,104")
L.append("> strings; name-pass lane running) will resolve the 401 unnamed charIds below.")
L.append("")
L.append("## Headline numbers")
L.append("")
L.append("| Population | Count |")
L.append("|---|---:|")
L.append(f"| Character slots (charIds, excl. 65535 sentinel) | **{len(inv)}** |")
L.append(f"| Named (slug or MyGM short name) | {len(named)} |")
L.append(f"| Unnamed (name lives in the encrypted ENG.sdb — PR #227 decoded it, name pass pending) | {len(unnamed)} |")
L.append(f"| MyGM stars | {sum(1 for e in inv.values() if e['in_myGM'])} |")
L.append(f"| With a moveset record | {sum(1 for e in inv.values() if e['has_moveset'])} |")
L.append(f"| With a profile record | {sum(1 for e in inv.values() if e['in_profiles'])} |")
L.append(f"| With a titantron | {sum(1 for e in inv.values() if e['has_titantron'])} |")
L.append(f"| Distinct named persons (~, incl. referees/announcers/staff) | ~474 |")
L.append(f"| Persona groups (one person, several charIds) | {len(pg)} groups / {sum(len(v) for v in pg.values())} charIds |")
L.append(f"| Model .mcd IN HAND (extracted) | 40 slots |")
L.append(f"| Model .mcd in a catalogued CAK (extractable now) | 1 slot (a referee) |")
L.append(f"| Model .mcd NOT located in any catalog we hold | 894 slots |")
L.append("")
L.append("### Era split (titantron years — the closest base/DLC proxy in this data)")
L.append("")
L.append("| Years on titantron | CharIds | Read |")
L.append("|---|---:|---|")
L.append(f"| 2025 only | {yr[(2025,)]} | Base-roster era |")
L.append(f"| 2026 only | {yr[(2026,)]} | Newer additions (post-launch personas / DLC-era) |")
L.append(f"| 2025 + 2026 | {yr[(2025, 2026)]} | In both |")
L.append(f"| 2022 only | {yr[(2022,)]} | Legacy holdover |")
L.append(f"| No year (no titantron) | {yr[()]} | Mostly MyGM-only stars + unnamed slots |")
L.append("")
L.append("Base vs DLC vs persona cannot be separated cleanly from this data — the game does")
L.append("not tag charIds that way in the tables we hold. The 2026-only group is the best")
L.append("proxy for post-launch additions. Personas ARE visible: 40 persona groups cover 102")
L.append("charIds (same person, several eras/attires as separate slots).")
L.append("")
L.append("### Special ranges (not people)")
L.append("")
L.append("- **6000/10000 ranges:** 14 tag-team/stable entries, not individual people.")
L.append("- **2100s:** intro records.")
L.append("- **3000–3199:** 200 unnamed slots — likely CAW / MyRISE templates.")
L.append("")
L.append("### Unnamed charIds (401) — ranges")
L.append("")
for s, e, n in ranges(unnamed):
    L.append(f"- {s}–{e} ({n} slots)" if s != e else f"- {s} (1 slot)")
L.append("")
L.append("## Coverage: who Bannon needs vs what's in stock")
L.append("")
L.append(f"Needed people checked: **{len(results)}** (roster 59 + canon 481 + hunt lists +")
L.append("roster-known canon mappings).")
L.append("")
L.append("| Verdict | People | Meaning |")
L.append("|---|---:|---|")
L.append(f"| **STOCK** | **{len(stock)}** entries ({len(set(p.split(' (')[0] for p in stock))} distinct people — JBL appears twice, two book chars) | In 2K26 stock — pull the model from the game files first (Mars's stock-first rule) |")
L.append(f"| **POSSIBLE** | {len(possible)} | First-name-only MyGM match on an unnamed charId — the SDB name pass decides |")
L.append(f"| **NOT-STOCK** | {len(notstock)} | Not in 2K26 stock — mod hunt (or another game) is the route |")
L.append(f"| **SCRIPT** (non-Latin) | {len(script)} | Japanese-script KoC2/VPW2 names — cannot match 2K26's Latin data without transliteration; overwhelmingly KoC2-only wrestlers, not WWE people |")
L.append("")
L.append(f"- Hunt-list people: **{cov['counts']['hunt_stock']} of {cov['counts']['hunt_total']} in stock.**")
L.append(f"- Canon 481: **1 in stock** (Vader); 391 are Japanese-script; the rest are Latin-script")
L.append("  non-WWE wrestlers (see appendix).")
L.append(f"- Roster 59: **{cov['counts']['roster_mapped']} of {cov['counts']['roster_total']} map to real people**")
L.append("  (the rest are Bannon originals with no real-person basis in the docs).")
L.append("")
L.append("### STOCK — 30 entries, 43 charIds")
L.append("")
L.append("**Model status for ALL 43: NOT located in any catalog we hold.** Stock coverage is")
L.append("roster coverage, not model-in-hand coverage. Every one of these .mcds still has to")
L.append("be pulled from the CAKs (bf01/bf03/bf52 catalogs don't list them; they live in the")
L.append("uncatalogued CAKs or the FitGirl bins — the FitGirl unpack lane is the path).")
L.append("The 40 IN-HAND .mcds are 10 current wrestlers (Punk, Jey Uso, Roman Reigns, Alexa")
L.append("Bliss, Nia Jax, Liv Morgan, Bianca Belair, Iyo Sky, Rhea Ripley, Cody Rhodes), 24")
L.append("referees and 6 announcers/staff — none of the 30 needed people below.")
L.append("")
L.append("| Person | Book character | Stock charIds (name / slug / years) | Match basis |")
L.append("|---|---|---|---|")
for row in st["stock_rows"]:
    bc = ", ".join(row["book_chars"]) if row["book_chars"] else "—"
    chars = "; ".join(
        f"{c['char_id']} {c['name'].replace(' (short name only)', '')}" + (f" `{c['slug']}`" if c["slug"] else " (GM name only)")
        + (f" [{','.join(str(y) for y in c['years'])}]" if c["years"] else "")
        for c in row["chars"])
    L.append(f"| {row['person']} | {bc} | {chars} | {row['note']} |")
L.append("")
L.append("**Foley personas (all four in stock):** Mick Foley 144 (`MICK_FOLEY`, 2026), Cactus")
L.append("Jack 245 (`CACTUS_JACK`), Mankind 246 (`MANKIND`), Dude Love 247 (`DUDE_LOVE`).")
L.append("Mangle = Mankind 246, Guy Hate = Dude Love 247 — both go STOCK-FIRST per Mars's")
L.append("order; the concept art is the attire reference.")
L.append("")
L.append("**Persona notes:**")
L.append("- Kevin Nash is in stock ONLY as Diesel 395 — there is no Nash-as-himself slot.")
L.append("- X-Pac is in stock ONLY as Syxx 459 — no X-Pac-as-himself slot.")
L.append("- The Rock has 5 charIds (100, 344, 1157, 1413, 1497); CM Punk has 10 (the most of")
L.append("  anyone in the game); Undertaker 4 (103, 210 Big Evil, 962 '98, 1412); Kane 3;")
L.append("  Triple H 3. Shawn Michaels has 3 identical charIds (145/365/457) — eras")
L.append("  indistinguishable from the available data.")
L.append("- Abyss 1347, New Jack 1349, Great Khali 419, Great Muta 1117, Boogeyman 970 and")
L.append("  Lita 124 are GM-name-only matches (no slug, no titantron) — the SDB name pass")
L.append("  confirms them, but the MyGM display names are the persons' full ring names.")
L.append("")
L.append("### POSSIBLE — 4 (the SDB name pass decides)")
L.append("")
L.append("| Person | Candidate charId | Why it's only POSSIBLE |")
L.append("|---|---|---|")
L.append("| Chris Benoit | 1343 (GM short name \"Chris\") | One unnamed \"Chris\" charId; Benoit and Jericho can't both be it. Benoit is effectively ruled out (WWE does not include him in modern games) — the SDB pass names 1343. |")
L.append("| Chris Jericho | 1343 (GM short name \"Chris\") | Same charId as Benoit — collision. Jericho is AEW; 1343 could be another Chris entirely. |")
L.append("| Matt Hardy | 1097 (GM short name \"Matt\") | Unnamed \"Matt\" — could be Hardy, Riddle, or another Matt. Jeff Hardy has NO candidate at all (NOT-STOCK). |")
L.append("| Jay-Z (Shawn Carter) | 453 (GM short name \"Jay\") | Almost certainly spurious — Jay-Z is not a WWE person; 453 is some wrestler named Jay. Listed only because the first-name match exists. |")
L.append("")
L.append("**Ruled OUT by the same check (not POSSIBLE):** Akira Maeda, Akira Taue and KoC2's")
L.append("AKIRA all pointed at charId 707 — but 707 is **Akira Tozawa** (slug `AKIRA_TOZAWA`,")
L.append("titantron 707_AKIRA_TOZAWA_2025). All three are NOT-STOCK.")
L.append("")
L.append("### NOT-STOCK — hunt-list people (36): mods fill the gap")
L.append("")
L.append("| Person | Book character | Note |")
L.append("|---|---|---|")
NOTES = {
    "Big Daddy V (also Viscera, Mabel — Nelson Frazier Jr.)": "Gorgon — the V Pack mods (wave 3d) are the route.",
    "Gangrel (David Heath)": "Grave — canon priority #1; no Gangrel in stock, mod hunt stands.",
    "Sting (Steve Borden)": "Toxin — 7 attires already converted (PR #222), rigged.",
    "Shane McMahon": "Sam Kennedy — not in 2K26 stock.",
    "Karl Anderson (Chad Allegra)": "Gunner — released from WWE 2025; not in 2K26.",
    "Luke Gallows (Andrew Hankinson)": "Big LG — same, released 2025.",
    "Ron Simmons (Farooq)": "C1 — Acolytes mods are the route (JBL himself IS stock, 114).",
    "Road Warrior Animal (Joe Laurinaitis)": "The Animal — LOD not in 2K26.",
    "Road Warrior Hawk (Michael Hegstrand) — INFERRED, PENDING": "Iron Tusk — inferred match, Mars hasn't confirmed.",
    "Jeff Hardy": "Jett Gnarly — no candidate charId at all (Matt has a POSSIBLE).",
    "Christian (Christian Cage / Jason Reso)": "Crux — AEW; not in 2K26.",
    "Titus O'Neil (Thaddeus Bullard)": "Big Dawg Titus — 2K25 pack in hand (wave 3g).",
    "A-Train (Matt Bloom — also Albert, Tensai, Lord Tensai)": "Locomotive — Lane 6 hunt running (all his names, 2K26→2K25→back).",
    "John Cena Sr": "Book's The Dad / Mr. Ford — his son is in the game, he isn't.",
}
for p, r in sorted(hunt_notstock.items()):
    bc = ", ".join(r["book_chars"]) if r["book_chars"] else "—"
    L.append(f"| {p} | {bc} | {NOTES.get(p, '')} |")
L.append("")
L.append("### Roster 59 → real people (11 mapped)")
L.append("")
L.append("| Roster name | Real person | In 2K26 stock? |")
L.append("|---|---|---|")
for nm, real in sorted(cov["roster_map"].items()):
    if not real:
        continue
    for person in real:
        r = results.get(person)
        if not r:
            verdict = "?"
        elif r["status"] == "STOCK":
            verdict = f"YES — {', '.join(str(c) for c in r['char_ids'])}"
        elif r["status"] == "POSSIBLE":
            verdict = f"POSSIBLE — {', '.join(str(c) for c in r['char_ids'])}"
        elif r["status"] == "SCRIPT":
            verdict = "SCRIPT — Japanese name, cannot match 2K26's Latin data"
        else:
            verdict = "NO — mod hunt"
        L.append(f"| {nm} | {person} | {verdict} |")
L.append("")
originals = sorted(nm for nm, real in cov["roster_map"].items() if not real)
L.append(f"The other {len(originals)} roster names are Bannon originals with no real-person")
L.append("basis in the docs (" + ", ".join(originals) + ").")
L.append("")
L.append("**The four numbered characters:** Angle (Perk Spangled, 105), Austin (Stone Core,")
L.append("101 '97), Van Dam (O. Godd Damme, 116) are all in stock. **Rhino (Wildebeest) is")
L.append("NOT in 2K26** — the one of the four who needs a mod hunt. **The Elias brothers:**")
L.append("Undertaker → Cain Elias (4 charIds) and Kane → Vain Abel (3 charIds) are both in")
L.append("stock. Finxsse's style basis (Eddie Guerrero 118/957 + Brock Lesnar 343/1423) is")
L.append("in stock, but the Finxsse match itself is UNCERTAIN — Mars hasn't ruled.")
L.append("")
L.append("## What a newer snapshot would add")
L.append("")
L.append("- The current depot's 15th CAK + post-v1.06 MyFACTION personas and DLC (the 2026")
L.append("  group in this audit is only what v1.06 shipped). Anyone who joined WWE / was")
L.append("  added as a persona after v1.06 is invisible here.")
L.append("- The SDB name pass (decoded strings + f13-hash join) names the 401 unnamed")
L.append("  charIds — it may promote some NOT-STOCK verdicts (a needed person hiding under")
L.append("  an unnamed charId) and will settle the 4 POSSIBLEs.")
L.append("- The FitGirl unpack lane recovers the missing CAKs (full bf02 + Tier 4 51/56/57/")
L.append("  60/61/80/100), which is where the 43 STOCK .mcds and the 894 unlocated .mcds live.")
L.append("")
L.append("## Method & limits")
L.append("")
L.append("- Matching: exact full-name, ring-name alias table (Diesel=Nash, Syxx=X-Pac, etc.),")
L.append("  first-token ring-name match (Penta), first+last match, GM full-name match (no-slug")
L.append("  charIds only), first-name-only GM match (POSSIBLE, unnamed charIds only).")
L.append("  Last-name-only matching was tried and dropped — it produced false positives")
L.append("  (Kodak Black → Aleister Black, Pusha T → Booker T).")
L.append("- Japanese-script names (391 canon entries) cannot match 2K26's Latin-script data")
L.append("  without transliteration. The one confirmed crossover found via GM short names is")
L.append("  The Great Muta (1117). Tajiri, Funaki, Chono, Hashimoto, Kobashi, Misawa, Inoki,")
L.append("  Hakushi, Liger, Brody and Big Show were checked by name and are NOT in the named data.")
L.append("- 'NOT-STOCK' means 'not found in the named data we hold (v1.06)'. An unnamed charId")
L.append("  could still turn out to be a needed person once the SDB name pass lands — the")
L.append("  verdicts most exposed to that are the single-first-name POSSIBLEs and any")
L.append("  legend who could plausibly be a MyGM-only star.")
L.append("- Scripts: `build_inventory.py`, `crossref.py`, `gen_doc_data.py` in the lane workdir;")
L.append("  data: `inventory.json`, `coverage.json`, `stock_table.json`.")
L.append("")
L.append("## Appendix A — full named stock list (535 charIds)")
L.append("")
L.append("CharId, display name, slug (blank = MyGM short name only, no slug), titantron")
L.append("years, model status. IN-HAND = .mcd extracted locally; IN-CAK = .mcd listed in a")
L.append("catalogued CAK; NOT-LOCATED = .mcd not in any catalog we hold.")
L.append("")
L.append("| CharId | Name | Slug | Years | Model |")
L.append("|---:|---|---|---| ---|")
for c, e in sorted(named.items()):
    yrs = ",".join(str(y) for y in e["years"]) if e["years"] else "—"
    model = {"IN-HAND": "IN-HAND", "IN-CATALOGUED-CAK": "IN-CAK",
             "IN-CATALOGUED-CAK (no .mcd in catalog)": "IN-CAK (no .mcd)",
             "NOT-IN-CATALOGUED-CAKS": "NOT-LOCATED"}[e["model"]]
    nm = e["name"].replace(" (short name only)", "")
    L.append(f"| {c} | {nm} | {e['slug'] or ''} | {yrs} | {model} |")
L.append("")
L.append("## Appendix B — persona groups (40)")
L.append("")
L.append("One person, several charIds (eras / attires / MyFACTION personas as separate slots).")
L.append("")
for k, v in sorted(pg.items(), key=lambda kv: -len(kv[1])):
    names = "; ".join(f"{c} {inv[c]['name'].replace(' (short name only)', '')}" for c in v)
    L.append(f"- **{k}** ({len(v)}): {names}")
L.append("")
L.append("## Appendix C — canon 481 Latin-script NOT-STOCK (for the mod hunts)")
L.append("")
L.append("These are the Latin-script canon names with no 2K26 stock match. (The 391")
L.append("Japanese-script entries are not listed — they are KoC2/VPW2 names, and the match")
L.append("needs transliteration first.)")
L.append("")
for p in canon_notstock:
    r = notstock[p]
    note = f" — {r['note']}" if r["note"] else ""
    L.append(f"- {p}{note}")
L.append("")

doc = "\n".join(L)
open(os.path.join(OUT, "2K26_STOCK_COVERAGE.md"), "w").write(doc)
print("wrote 2K26_STOCK_COVERAGE.md:", len(doc), "bytes,", len(L), "lines")
print("canon latin not-stock:", len(canon_notstock))
print("hunt not-stock:", len(hunt_notstock))
