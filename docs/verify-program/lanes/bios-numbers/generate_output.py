#!/usr/bin/env python3
"""Generate BIRTH_NUMBERS_001-132.md from birth_data.json + computed_numbers.json
+ parsed canon names / canon-list headings."""
import json, re, sys
from urllib.parse import urlparse
sys.path.insert(0, "/home/hatch/workspace/bannon-verify-and-complete/lanes/bookchar-numbers")
import bannon_numbers as bn

BASE = "/home/hatch/workspace/bannon-verify-and-complete"
LANE = BASE + "/lanes/bios-numbers"

birth = json.load(open(LANE + "/birth_data.json"))
comp = json.load(open(LANE + "/computed_numbers.json"))

# --- parse v2 canon names + canon-list headings ---
sugg_text = open(BASE + "/CANON_NAMES_SUGGESTIONS.md", encoding="utf-8").read()
sp = re.split(r"\n### (\d+)\. ", sugg_text)
canon = {}
for i in range(1, len(sp), 2):
    n = int(sp[i])
    if n > 132:
        continue
    body = sp[i + 1]
    m = re.search(r"- \*\*(?:Suggested canon name|Canon name \([^)]*\)):\*\* (.+)\n", body)
    label = re.search(r"- \*\*((?:Suggested canon name|Canon name \([^)]*\))):\*\*", body).group(1)
    canon[n] = (m.group(1).strip(), label)

canon_text = open("/home/hatch/workspace/grok-declined-items/CANONIZATION_LIST.md", encoding="utf-8").read()
hp = re.split(r"\n### (\d+)\. ", canon_text)
heading = {}
for i in range(1, len(hp), 2):
    n = int(hp[i])
    if n > 132:
        continue
    heading[n] = hp[i + 1].split("\n", 1)[0].strip()

# --- compact conflict tags for the table ---
CONFLICT = {
    7: "Fire Pro FAQ says 1971 — game error",
    8: "one JP birthdays page says Oct 2",
    11: "NOT Oct 14, 1955 / Oct 15, 1956",
    15: "NOT Aug 8",
    22: "birth year disputed — 1938/1941/1944 also listed",
    24: "EN Wikipedia spells Otani (not Ohtani)",
    33: "variant 'Dory Ernest Funk' exists",
    35: "accelerator3359 lists just John Laurinaitis",
    39: "ProFightDB says Aug 6",
    42: "accelerator lists real name unknown; kanji name universal",
    44: "real-name kanji differs from ring-name kanji, same reading",
    54: "'Mutoh' spelling would change Exp",
    57: "same person as #54 (Keiji Muto)",
    58: "DATE CONFLICT: Wikipedia Nov 10 vs puroresucentral/TCDB Nov 30",
    61: "Zainichi Korean descent; no Korean birth name public",
    64: "SWAP RISK with #73 — see notes",
    73: "SWAP RISK with #64 — see notes",
    74: "NAME CONFLICT: Yoshikuni vs Yoshinori Kimura",
    78: "'Kohsaka' spelling would change Exp",
    79: "MMAtown says Jan 11",
    80: "Fire Pro G FAQ says Apr 16 — game error",
    89: "martialbot says Mar 12",
    91: "nuxt-movies says Jan 30",
    92: "'Sebastian' spelling variant",
    96: "'Mark Robert Kerr' middle name unverified — one weak source",
    97: "two BJJ sites say Nov 21",
    100: "stale wiki mirror says Nov 2, 1936",
}

def domain(url):
    d = urlparse(url).netloc
    return d[4:] if d.startswith("www.") else d

def md_link(url):
    return f"[{domain(url)}]({url})"

def reduction_chain(n):
    chain = [n]
    while n > 9:
        n = sum(int(d) for d in str(n))
        chain.append(n)
    return chain

def master_in_chain(n):
    for v in reduction_chain(n)[:-1]:
        if v in (11, 22, 33):
            return v
    return None

def canon_cell(n):
    name, label = canon[n]
    if "APPROVED" in label:
        return f"**{name}** (APPROVED by Mars)"
    if n in (12, 13):
        return f"**{name}** (Mars's pick, pending ruling)"
    return name

def orig_cell(n):
    h = heading[n]
    if 26 <= n <= 100:
        return f"{h} = {birth[str(n)]['identity']}"
    return h

# --- alternative Exp for master-part entries (keep-part-masters) ---
alt_exp = {}
master_entries = []
for n in range(1, 101):
    v = birth[str(n)]
    y, m, d = map(int, v["dob"].split("-"))
    parts = comp[str(n)]["exp_parts"]
    mps = [(p, s, master_in_chain(s)) for p, s, r in parts if master_in_chain(s) is not None]
    if mps:
        master_entries.append(n)
        r2 = bn.compute(v["real_name"], m, d, y, keep_part_masters=True)
        alt_exp[n] = (mps, r2["Exp"])

L = []
A = L.append

A("# Birth Data + Numbers — Entries 1–132 (Section A)")
A("")
A("Bannon canon program — birth-data + numbers lane. Generated 2026-11-19 from")
A("`birth_data.json` (100 verified birth records) + the D3 validated computation")
A("engine (`lanes/bookchar-numbers/bannon_numbers.py`). No bios written here;")
A("nothing committed. Source list: `~/workspace/grok-declined-items/CANONIZATION_LIST.md`")
A("(Section 1 Hidden 25 + Section 2 VPW2 remainder). v2 suggested canon names from")
A("`~/workspace/bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md` (suggestions")
A("only — nothing is canon until Mars approves it).")
A("")
A("## 0. Method validation — PASS (4/4 reproduced)")
A("")
A("Method: `canon/godwithin/numbered_roster.md`, section \"How the numbers were")
A("computed (Bannon's method)\" (repo mhvnsnt/Bannon). Computed with the D3")
A("validated script (`lanes/bookchar-numbers/bannon_numbers.py`), re-run in this")
A("lane as a sanity check — 4/4 PASS:")
A("")
A("| Numbered character | Real counterpart | Birth data (looked up, not from memory) | Computed (LP, Exp, SU) | Expected |")
A("|---|---|---|---|---|")
A("| Perk Spangled | Kurt Steven Angle | Dec 9, 1968 | (9, 5, 1) | (9, 5, 1) — MATCH |")
A("| Stone Core | Steven James Anderson | Dec 18, 1964 | (5, 7, 1) | (5, 7, 1) — MATCH |")
A("| O. Godd Damme | Robert Szatkowski | Dec 18, 1970 | (2, 7, 9) | (2, 7, 9) — MATCH |")
A("| Wildebeest | Terrance Guido Gerin | Oct 7, 1975 | (3, 22, 7) with Mars's keep-11 call on \"Guido\" | (3, 22, 7) — MATCH |")
A("")
A("Method summary:")
A("")
A("- **Life Path (LP):** reduce birth month, day, year SEPARATELY to single digits,")
A("  add, reduce again. Master numbers 11/22/33 kept if the FINAL total lands on one.")
A("- **Expression (Exp):** Pythagorean 1–9 letter chart (1=A,J,S; 2=B,K,T; 3=C,L,U;")
A("  4=D,M,V; 5=E,N,W; 6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name part")
A("  separately, reduce each part to a single digit, add parts, reduce again. Master")
A("  kept if the FINAL total lands on one.")
A("- **Soul Urge (SU):** sum only vowels (A,E,I,O,U) in the full name, reduce. If the")
A("  reduction passes through a master number it is noted as e.g. 11/2, with the")
A("  reduced digit stored.")
A("- **Sun sign:** standard tropical zodiac date ranges from the birth date.")
A("  **Birth time is unknown for all 100 entries — sun sign only; no full natal chart")
A("  is possible.** (No birth times were invented.)")
A("- **Wildebeest exception NOT applied here:** the standard method gives Gerin Exp 4;")
A("  Exp 22 needs Mars's special keep-11 call on \"Guido\". That call was made for the")
A("  Wildebeest only. All 100 entries below use the STANDARD method. Entries whose")
A("  name parts pass through a master number (the same situation as \"Guido\") are")
A("  flagged MASTER-PART in the table and listed in §5 with the alternative Exp Mars")
A("  would get if he made the same keep-11 call for them — his call, not assumed.")
A("- The C++ GematriaCalculator's A=1..Z=26 ordinal mapping is NOT this method (it")
A("  feeds a physics multiplier only) and was not used.")
A("")
A("## Counts")
A("")
A("- **100 entries with verified birth data** (entries 1–100) — numbers computed.")
A("- **32 NO-SOURCE entries** (entries 101–132, the Originals — blank CAW templates,")
A("  no real counterpart) — numbers pending Mars's assignment.")
A("- **29 of the 100** have a name part passing through a master number")
A("  (MASTER-PART, §5) — Mars-call territory.")
A("- **#54 and #57 are the same person** (Keiji Muto / The Great Muta) — same birth")
A("  data, same numbers, two canon entries.")
A("")
A("## Conventions (Mars rules on disputes)")
A("")
A("- **Birth name drives Exp/SU**, not the later/ring name: #19 Go Il-myeong (not")
A("  Akira Maeda), #51 Kanji Inoki (not Antonio Inoki; later Muhammad Hussain Inoki),")
A("  #52 Kwak Kwang-Woong (not Mitsuo Yoshida), #60 Go Yong-Il (not Tatsuhito")
A("  Takaiwa), #88 Masaharu Funaki (not Masakatsu Funaki), #89 Kazuo Takahashi (not")
A("  Yoshiki Takahashi).")
A("- **Japanese romanization:** EN Wikipedia article-title romanization, macrons")
A("  stripped. \"Muto\" not \"Mutoh\" (#54); \"Kosaka\" not \"Kohsaka\" (#78). Spelling")
A("  changes the Expression number — flagged where it matters.")
A("- **Accents stripped:** Andre Rene Roussimoff (#98), Juan Manuel Gonzalez Barron (#62).")
A("- **Suffixes excluded:** II (#7 Wight, #34 Hansen), Jr. (#36 Polchlopek, #33 Dory Funk Jr.),")
A("  Sr. (#40 Gordy).")
A("- **Hyphenated names are ONE part** (D3 convention — hyphen ignored, letters summed")
A("  together): #19 \"Il-myeong\", #52 \"Kwang-Woong\".")
A("- **Russian patronymics included as name parts** (part of the full legal name):")
A("  #80 Amanulayevich, #81 Aleksandrovich.")
A("- **Mexican double surnames both count as parts:** #62 Gonzalez + Barron.")
A("- **Middle names included where verified** (#2 Anthony, #7 Paul Donald Wight (II excluded),")
A("  #10 Frank Donald Goodish, #11 Leon Allen White, #33 Dorrance Earnest Funk,")
A("  #34 John Stanley Hansen, #35 John Hodger Laurinaitis, #38 Gary Mitchell Albright,")
A("  #39 John Robert Hindley, #40 Terry Ray Gordy, #41 Steven Franklin Williams,")
A("  #56 Scott Michael Norton, #70 Michael Lee Alfonso, #72 Terrance Dee Funk,")
A("  #76 Enson Shoji Inoue, #100 Lawrence Robert Shreve). RVD's middle name is NOT")
A("  Alexander (his own statement + Mars's call) — Robert Szatkowski, no middle name.")
A("")
A("## Table 1 — Entries 1–100 (birth data verified, numbers computed)")
A("")
A("Triple = (Life Path, Expression, Soul Urge). SU shown as e.g. 11/2 where its")
A("reduction passes through a master number. Source links point at the page the")
A("birth date was taken from.")
A("")
A("| # | Original identity | v2 suggested canon name | Real name | Birth date | Source | Triple (LP, Exp, SU) | Sun sign | Notes |")
A("|---|---|---|---|---|---|---|---|---|")
for n in range(1, 101):
    v = birth[str(n)]
    c = comp[str(n)]
    notes = []
    for part, raw, red in c["exp_parts"]:
        mm = master_in_chain(raw)
        if mm is not None:
            chain = "->".join(str(x) for x in reduction_chain(raw))
            notes.append(f"MASTER-PART: '{part}' {chain}")
    if "/" in c["su_disp"]:
        notes.append(f"SU passes through master ({c['su_disp']}, raw {c['su_raw']})")
    if c["lp"] in (11, 22, 33):
        notes.append(f"LP is master {c['lp']}")
    if c["exp"] in (11, 22, 33):
        notes.append(f"Exp is master {c['exp']}")
    if n in CONFLICT:
        notes.append(CONFLICT[n])
    if v.get("note") and n not in CONFLICT and "Mars" not in v["note"]:
        pass  # full note lives in §7
    triple = f"({c['lp']}, {c['exp']}, {c['su_disp']})"
    A(f"| {n} | {orig_cell(n)} | {canon_cell(n)} | {v['real_name']} | {v['dob']} | "
      f"{md_link(v['source'])} | {triple} | {c['sun']} | {'; '.join(notes)} |")
A("")
A("## Table 2 — Entries 101–132 (NO-SOURCE: the 32 Originals)")
A("")
A("All 32 are identical blank CAW templates (190 cm / 100 kg, same appearance, same")
A("moveset file) with no real counterpart — NO-SOURCE by definition. No birth data")
A("was invented. Their numbers stay pending Mars's assignment.")
A("")
A("| # | Original identity | v2 suggested canon name | Status |")
A("|---|---|---|---|")
for n in range(101, 133):
    A(f"| {n} | {heading[n]} | {canon_cell(n)} | **NO-SOURCE** — blank CAW template, no real counterpart |")
A("")
A("## 5. Master-part entries — Mars-call territory (29 entries)")
A("")
A("Same situation as \"Guido\" (29 -> 11 -> 2) in the Wildebeest: the name part's")
A("reduction passes through a master number, and the standard method reduces past")
A("it. Mars kept the 11 for Guido. If he makes the same call for any of these, the")
A("Exp changes as shown. Standard-method Exp is what Table 1 carries; the")
A("\"keep\" column is the alternative, NOT assumed.")
A("")
A("| # | Real name | Part (raw sum -> chain) | Standard Exp | Exp if Mars keeps the part-master(s) |")
A("|---|---|---|---|---|")
for n in master_entries:
    mps, alt = alt_exp[n]
    parts_s = "; ".join(f"'{p}' {s} -> {'->'.join(str(x) for x in reduction_chain(s))}" for p, s, mm in mps)
    A(f"| {n} | {birth[str(n)]['real_name']} | {parts_s} | {comp[str(n)]['exp']} | {alt} |")
A("")
A("## 6. Date & name conflicts and identification notes")
A("")
A("### Date conflicts (value used is in Table 1; the rival value is recorded here)")
A("")
A("- **#58 Jushin Thunder Liger (Keiichi Yamada):** Wikipedia (+ twnpnews) say Nov 10,")
A("  1964; puroresucentral + TCDB/BBM cards say Nov 30, 1964. Using Nov 10.")
A("- **#89 Yoshiki Takahashi (Kazuo Takahashi):** most sources say Mar 13, 1969;")
A("  martialbot says Mar 12, 1969. Using Mar 13.")
A("- **#91 Kengo Watanabe:** Sherdog + MMAtown say Jan 31, 1976; nuxt-movies says")
A("  Jan 30, 1976. Using Jan 31.")
A("- **#97 Rickson Gracie:** most sources incl. Wikipedia-derived pages say Nov 20,")
A("  1958; two BJJ sites say Nov 21, 1958. Using Nov 20.")
A("- **#79 Tariel Bitsadze:** Wikipedia + Sherdog + TCDB say Jan 12, 1966; MMAtown")
A("  says Jan 11, 1966. Using Jan 12.")
A("- **#39 Johnny Smith (John Robert Hindley):** Wikipedia says Aug 7, 1965;")
A("  ProFightDB says Aug 6, 1965. Using Aug 7.")
A("- **#22 Mil Mascaras (Aaron Rodriguez Arellano):** birth YEAR disputed across bios")
A("  — 1938, 1941, 1942, 1944 all listed; July 15, 1942 is the most common per")
A("  Luchawiki. Using 1942-07-15. If the year is wrong, the LP changes.")
A("- **#8 Jun Akiyama:** one JP birthdays page lists Oct 2; Wikipedia + others say")
A("  Oct 9, 1969. Using Oct 9.")
A("- **#100 Abdullah the Butcher (Lawrence Robert Shreve):** one stale wiki-mirror")
A("  infobox says Nov 2, 1936, but its own body text + current Wikipedia + many")
A("  sources say Jan 11, 1941. Using Jan 11, 1941.")
A("- **#11 Vader (Leon Allen White):** NOT Oct 14, 1955 and NOT Oct 15, 1956 (both")
A("  circulate). May 14, 1955 per Wikipedia.")
A("- **#15 Kendo Ka Shin (Tokimitsu Ishizawa):** Aug 5, 1968, not Aug 8.")
A("- **#7 Big Show (Paul Donald Wight II):** Fire Pro FAQ lists 1971 — game-data")
A("  error. Feb 8, 1972.")
A("- **#80 Volk Han (Magomedkhan Amanulayevich Gamzatkhanov):** Fire Pro G FAQ says")
A("  Apr 16 — game error. Apr 15, 1961.")
A("")
A("### Name conflicts / spelling")
A("")
A("- **#74 Gran Naniwa:** smackdownhotel (+ kanji 木村吉公) says Yoshikuni Kimura;")
A("  ProFightDB says Yoshinori Kimura. Using Yoshikuni. (A different first name")
A("  changes Exp and SU.)")
A("- **#96 Mark Kerr:** one weak source (signaldesk) claims middle name Robert (\"Mark")
A("  Robert Kerr\"); Wikipedia and other bios list just Mark Kerr. Using Mark Kerr.")
A("- **#33 Dory Funk Jr.:** prowrestling.fandom variant \"Dory Ernest Funk\" exists;")
A("  using Dorrance Earnest Funk (Wikipedia).")
A("- **#35 Johnny Ace:** accelerator3359 lists just John Laurinaitis; using John")
A("  Hodger Laurinaitis (puroresusystem.fandom).")
A("- **#72 Terry Funk:** Simple Wikipedia spells the first name \"Terrence\"; using")
A("  Terrance Dee Funk (EN Wikipedia).")
A("- **#92 Bas Rutten:** some sources spell the first name \"Sebastian\"; using")
A("  Sebastiaan Rutten (EN Wikipedia).")
A("- **#54 Keiji Muto:** \"Mutoh\" spelling would change the Expression number;")
A("  convention is EN Wikipedia romanization (Muto). Same for #78 Kosaka (not")
A("  Kohsaka).")
A("- **#24 Shinjiro Ohtani:** EN Wikipedia spells the surname Otani (article title");
A("  Shinjiro Otani); the canon list spells it Ohtani. Numbers use the canon-list");
A("  spelling \"Shinjiro Ohtani\" as recorded in birth_data.json. If Mars wants the");
A("  Wikipedia spelling, Exp changes 7 -> 8 (Otani sums 23 -> 5; Ohtani sums 31 -> 4);");
A("  LP (11) and SU (4) are unchanged. Flagged for his call.")
A("- **#42 Takao Omori:** accelerator3359 lists the real name as unknown, but the")
A("  kanji name Takao Omori is universally used; numbers computed on it.")
A("- **#44 Tatsumi Fujinami:** real-name kanji differs from ring-name kanji but the")
A("  reading is the same, so the numbers are unaffected.")
A("- **#61 Koji Kanemoto:** of Zainichi Korean descent; no Korean birth name is")
A("  public, so numbers use Koji Kanemoto.")
A("")
A("### Identification notes (VPW2 parody-name mapping)")
A("")
A("- **#64 / #73 SWAP RISK (Local Pro stable):** ja.wikipedia's in-game stable order")
A("  puts CIMA 6th, FAQ/EN order puts Magnum Tokyo 6th and CIMA 7th. CIMA = Python")
A("  Tokio is anchored (Hidden 25, verified on disk), so ja.wiki order is trusted:")
A("  #73 Space Erwin = Super Delfin (Hiroto Wakita), #64 Caesar = Magnum Tokyo")
A("  (Katsumasa Kuroki). A Japanese web search for the parody names found nothing")
A("  beyond ja.wiki to resolve it. Corroboration (not proof): an arcade-history.com")
A("  Fire Pro Wrestling S rename list independently confirms \"Space Elwin = Super")
A("  Delfin\" and \"Mini Dragon = Dragon Kid\" — a different game in the series, so it")
A("  corroborates rather than proves the VPW2 mapping. If the two are swapped, #64")
A("  and #73 trade birth data and numbers.")
A("- **#37 Giant Kimala = Uganda (Benjamin Peacock), NOT Kamala.** Verified:")
A("  Wikipedia (Giant Kimala / Botswana Beast) + ProFightDB + smackdownhotel all")
A("  confirm Benjamin Peacock, Feb 19, 1964, Macon GA; Giant Kimala was his AJPW")
A("  ring name. Kamala is James Harris, a different man.")
A("- **#54 / #57 same person:** Keiji Muto appears twice — #54 as himself (Murata)")
A("  and #57 as The Great Muta (Crazy Joker). Same birth data, same numbers.")
A("- **#57 note:** the VPW2 slot 45 entry \"Crazy Joker\" maps to The Great Muta by")
A("  stable position (Legendary Strongmen) + size match (188 cm / 110 kg = Muto).")
A("- Full identification map: `lanes/bios-numbers/ident_map.md`. Lane F's verified")
A("  index was NOT found locally — this map was built from public web sources (EN +")
A("  JA Wikipedia VPW2 roster pages, cheaters-heaven FAQ), confirmed by height/weight")
A("  matches and name-pun corroboration.")
A("")
A("### Weak sources (kept, with the caveat recorded)")
A("")
A("- **#29 Yoshihiro Takayama:** GameFAQs Fire Pro G FAQ + TCDB 1996 BBM checklist")
A("  (no Wikipedia URL captured).")
A("- **#48 Manabu Nakanishi:** ActorAgeCheck + TCDB 1998.")
A("- **#51 Kanji Inoki:** xrthnty.blogspot.com (Wikipedia mirror).")
A("- **#73 Hiroto Wakita:** thesmackdownhotel.com (+ TheFreeDictionary +")
A("  accelerator3359).")
A("- **#74 Yoshikuni Kimura:** thesmackdownhotel.com (see name conflict above).")
A("- **#93 Semmy Schilt:** mixedmartialarts.fandom.com (Wikipedia import).")
A("- **#97 Rickson Gracie:** mixedmartialarts.fandom.com (Wikipedia import).")
A("- **#9 Akira Taue, #12 Kenta Kobashi, #16 Kazuo Yamazaki:** wiki-gateway.eudic.net")
A("  (Wikipedia mirror).")
A("- **#13 Mitsuharu Misawa:** prowrestlingstories.com.")
A("- **#40 Terry Ray Gordy:** wiki.lexgopc.com (Wikipedia mirror).")
A("- **#41 Steven Franklin Williams:** en-academic.com (Wikipedia mirror).")
A("")
A("## 7. Per-entry source notes (from birth_data.json)")
A("")
A("Only entries with a note are listed; the rest were single-source clean (mostly")
A("EN Wikipedia).")
A("")
for n in range(1, 101):
    v = birth[str(n)]
    if v.get("note"):
        A(f"- **#{n} {v['identity']}** ({v['real_name']}, {v['dob']}): {v['note']}")
A("")
A("## Files")
A("")
A("- `lanes/bios-numbers/birth_data.json` — the 100 verified birth records")
A("  (identity, real name, DOB, source URL, notes).")
A("- `lanes/bios-numbers/computed_numbers.json` — the computed triples + sun signs")
A("  (machine-readable).")
A("- `lanes/bios-numbers/compute_driver.py` — the driver that ran the D3 engine and")
A("  produced this file.")
A("- `lanes/bios-numbers/ident_map.md` — VPW2 parody-name -> real wrestler map.")
A("- Engine: `lanes/bookchar-numbers/bannon_numbers.py` (D3 validated script).")
A("")

open(LANE + "/BIRTH_NUMBERS_001-132.md", "w", encoding="utf-8").write("\n".join(L))
print("wrote BIRTH_NUMBERS_001-132.md,", len(L), "lines")
print("master-part entries:", len(master_entries))
