#!/usr/bin/env python3
"""Cross-reference Bannon's needed people vs the 2K26 stock inventory.

Needs sources:
  - CANON_NAMES_SUGGESTIONS.md (481 headers = real wrestler names)
  - HUNT_LIST.md (book char -> real wrestler, 37 fields)
  - HUNT_LIST_PHASE2.md (book char -> real person, incl. 22 non-wrestlers)
  - BOOK_MATCHES.md + BOOK_MATCHES_ROUND2.md (wrestler -> proposed book char)
  - roster.json (Bannon roster 59, book character names)
"""
import json, re, os, collections, unicodedata

W = os.path.expanduser("~/workspace")
OUT = os.path.join(W, "bannon-2k26-stock-audit")
inv_data = json.load(open(os.path.join(OUT, "inventory.json")))
inv = {int(k): v for k, v in inv_data["inventory"].items()}
persona_groups = inv_data["persona_groups"]

def norm(s):
    """Normalize a person name to a match key. Transliterates accents
    (Fenix, Pentagon); returns '' for non-Latin scripts (Japanese)."""
    if not s:
        return ""
    n = unicodedata.normalize("NFKD", s)
    n = n.encode("ascii", "ignore").decode("ascii")
    n = n.lower().strip()
    n = re.sub(r"\([^)]*\)", "", n)          # drop parentheticals
    n = re.sub(r"[^a-z0-9 ]", " ", n)
    n = re.sub(r"\s+", " ", n).strip()
    n = re.sub(r"^the ", "", n)
    return n

def person_key_2k(name):
    """Same normalization as build_inventory.person_key."""
    if not name:
        return None
    n = name.lower().strip().replace(" (short name only)", "")
    n = re.sub(r"[^a-z0-9 ]", " ", n)
    n = re.sub(r"\s+", " ", n).strip()
    n = re.sub(r"\b(19|20)\d{2}\b$", "", n).strip()
    n = re.sub(r"\b\d{2}\b$", "", n).strip()
    n = re.sub(r"\b(announcer|referee.*|manager)\b", "", n).strip()
    n = re.sub(r"^the ", "", n)
    return n or None

# ---- 2K26 lookup indexes ----
# full-name index: person key -> [charIds] (only entries with a slug or catalog name)
full_index = collections.defaultdict(list)
# short-name index: GM first name -> [charIds] (ambiguous, flagged)
short_index = collections.defaultdict(list)
for cid, e in inv.items():
    k = person_key_2k(e["name"])
    if k and e["slug"]:
        full_index[k].append(cid)
    elif k and cid in (312, 1025, 368, 333, 629, 734, 753, 816, 620, 814):
        full_index[k].append(cid)  # in-hand catalog names are full names
    if e.get("gm_short_name"):
        short_index[norm(e["gm_short_name"])].append(cid)

# ---- alias table: ring-name equivalences (same real person, factual) ----
ALIASES = {
    "razor ramon": ["scott hall"],
    "scott hall": ["razor ramon"],
    "diesel": ["kevin nash"],
    "kevin nash": ["diesel"],
    "cactus jack": ["mick foley"],
    "mankind": ["mick foley"],
    "dude love": ["mick foley"],
    "mick foley": ["cactus jack", "mankind", "dude love"],
    "the rock": ["dwayne johnson", "rocky maivia"],
    "rocky maivia": ["the rock", "dwayne johnson"],
    "dwayne johnson": ["the rock", "rocky maivia"],
    "triple h": ["paul levesque"],
    "paul levesque": ["triple h"],
    "undertaker": ["mark calaway"],
    "mark calaway": ["undertaker"],
    "kane": ["glenn jacobs"],
    "glenn jacobs": ["kane"],
    "sting": ["steve borden"],
    "steve borden": ["sting"],
    "hulk hogan": ["terry bollea", "hollywood hogan"],
    "hollywood hogan": ["hulk hogan", "terry bollea"],
    "terry bollea": ["hulk hogan"],
    "randy savage": ["randy poffo", "macho man"],
    "macho man": ["randy savage"],
    "big show": ["paul wight"],
    "paul wight": ["big show"],
    "mabel": ["nelson frazier jr", "viscera", "big daddy v"],
    "viscera": ["nelson frazier jr", "mabel", "big daddy v"],
    "big daddy v": ["nelson frazier jr", "mabel", "viscera"],
    "nelson frazier jr": ["mabel", "viscera", "big daddy v"],
    "goldberg": ["bill goldberg"],
    "bill goldberg": ["goldberg"],
    "y2j": ["chris jericho"],
    "chris jericho": ["y2j"],
    "stone cold": ["steve austin"],
    "steve austin": ["stone cold"],
    "booker t": ["booker huffman"],
    "hakushi": ["jinsei shinzaki"],
    "jinsei shinzaki": ["hakushi"],
    "taka michinoku": ["taka michinoku"],
    "bret hart": ["bret hart"],
    "ric flair": ["ric flair"],
    "the miz": ["miz"],
    "miz": ["the miz"],
    "r truth": ["r truth", "ron killings"],
    "ron killings": ["r truth"],
    "rey mysterio": ["rey mysterio jr", "oscar gutierrez"],
    "eddie guerrero": ["eddie guerrero"],
    "chyna": ["joanie laurer"],
    "joanie laurer": ["chyna"],
    "x pac": ["sean waltman", "syxx"],
    "sean waltman": ["x pac"],
    "billy gunn": ["monty sopp"],
    "road dogg": ["brian james"],
    "brian james": ["road dogg"],
    "jeff hardy": ["jeff hardy"],
    "matt hardy": ["matt hardy"],
    "shawn michaels": ["michael hickenbottom"],
    "big daddy v": ["nelson frazier jr"],
    "andre the giant": ["andre roussimoff"],
    "andre roussimoff": ["andre the giant"],
    "ultimate warrior": ["james hellwig", "warrior"],
    "james hellwig": ["ultimate warrior"],
    "rod dy piper": ["roddy piper"],
    "roddy piper": ["roderick toombs"],
    "jake roberts": ["jake the snake roberts"],
    "jake the snake roberts": ["jake roberts"],
    "dusty rhodes": ["virgil runnels"],
    "virgil runnels": ["dusty rhodes"],
    "ricky steamboat": ["richard blood"],
    "ted dibiase": ["the million dollar man"],
    "the million dollar man": ["ted dibiase"],
    "lex luger": ["lawrence pfohl"],
    "sid": ["sid eudy", "sycho sid"],
    "sycho sid": ["sid"],
    "vader": ["leon white"],
    "leon white": ["vader"],
    "yokozuna": ["rodney anoa'i"],
    "the british bulldog": ["davey boy smith"],
    "davey boy smith": ["the british bulldog"],
    "owen hart": ["owen hart"],
    "brian pillman": ["brian pillman"],
    "stephen regal": ["william regal"],
    "william regal": ["stephen regal"],
    "al snow": ["allen sarven"],
    "d lo brown": ["accie connor"],
    "godfather": ["charles wright"],
    "charles wright": ["godfather"],
    "papa shango": ["charles wright"],
    "kama": ["charles wright"],
    "the boogeyman": ["marty wright"],
    "marty wright": ["the boogeyman"],
    "gangrel": ["david heath"],
    "david heath": ["gangrel"],
    "edge": ["adam copeland"],
    "adam copeland": ["edge"],
    "christian": ["jason reso"],
    "jason reso": ["christian"],
    "lita": ["amy dumas"],
    "amy dumas": ["lita"],
    "trish stratus": ["patricia stratigias"],
    "stephanie mcmahon": ["stephanie mcmahon helmsley"],
    "stephanie mcmahon helmsley": ["stephanie mcmahon"],
    "shane mcmahon": ["shane mcmahon"],
    "vince mcmahon": ["vince mcmahon"],
    "paul heyman": ["paul heyman"],
    "brock lesnar": ["brock lesnar"],
    "kurt angle": ["kurt angle"],
    "rob van dam": ["rob szatkowski"],
    "rob szatkowski": ["rob van dam"],
    "rhino": ["terry gerin"],
    "terry gerin": ["rhino"],
    "sabu": ["terry brunk"],
    "terry brunk": ["sabu"],
    "tommy dreamer": ["thomas laughlin"],
    "sandman": ["james fullington"],
    "raven": ["scott levy"],
    "scott levy": ["raven"],
    "justin credible": ["peter polaco"],
    "taz": ["peter senerchia"],
    "spike dudley": ["matthew hyson"],
    "bubba ray dudley": ["mark lomonaco"],
    "d von dudley": ["devon hughes"],
    "devon hughes": ["d von dudley"],
    "the dudley boyz": ["bubba ray dudley"],
    "tajiri": ["yoshihiro tajiri"],
    "yoshihiro tajiri": ["tajiri"],
    "super crazy": ["francisco pantoja"],
    "masato tanaka": ["masato tanaka"],
    "hayabusa": ["eiji ezaki"],
    "eiji ezaki": ["hayabusa"],
    "jushin thunder liger": ["keichi yamada"],
    "keichi yamada": ["jushin thunder liger"],
    "the great muta": ["keiji muto", "great muta"],
    "great muta": ["keiji muto", "the great muta"],
    "keiji muto": ["great muta"],
    "ultimo dragon": ["yoshihiro asai"],
    "yoshihiro asai": ["ultimo dragon"],
    "dean malenko": ["dean simon"],
    "chris benoit": ["chris benoit"],
    "perry saturn": ["perry saturn"],
    "scott steiner": ["scott rechsteiner"],
    "rick steiner": ["robert rechsteiner"],
    "lex luger": ["lawrence pfohl"],
    "sting": ["steve borden"],
    "booker t": ["booker huffman"],
    "stevie ray": ["lane huffman"],
    "ddp": ["diamond dallas page"],
    "diamond dallas page": ["ddp"],
    "giant": ["paul wight"],
    "chris candido": ["chris candido"],
    "tammy sytch": ["sunny"],
    "sunny": ["tammy sytch"],
    "sable": ["rena mero"],
    "rena mero": ["sable"],
    "marc mero": ["marc mero"],
    "goldust": ["dustin rhodes", "dustin runnels"],
    "dustin rhodes": ["goldust"],
    "dustin runnels": ["goldust"],
    "cody rhodes": ["cody runnels"],
    "cody runnels": ["cody rhodes"],
    "jerry lawler": ["jerry lawler"],
    "jim ross": ["jim ross"],
    "michael cole": ["michael cole"],
    "tazz": ["taz"],
    "joey styles": ["joey styles"],
    "shane douglas": ["troy martin"],
    "francine": ["francine fournier"],
    "beulah": ["beulah mcguillicutty"],
    "new jack": ["jerome young"],
    "jerome young": ["new jack"],
    "mustafa": ["mustafa saed"],
    "2 cold scorpio": ["charles scaggs"],
    "charles scaggs": ["2 cold scorpio"],
    "too cold scorpio": ["2 cold scorpio"],
    "austin": ["steve austin"],
}

def match_person(name):
    """Return (status, charIds, note).
    STOCK / POSSIBLE (needs SDB) / NOT-STOCK / SCRIPT (non-Latin name)."""
    key = norm(name)
    if not key:
        return ("SCRIPT", [], "non-Latin-script name — cannot match 2K26's Latin data")
    # 1. exact full-name match
    if key in full_index:
        return ("STOCK", sorted(full_index[key]), "exact full-name match")
    # 2. alias expansion
    for a in ALIASES.get(key, []):
        if a in full_index:
            return ("STOCK", sorted(full_index[a]), f"alias: {name} = {a}")
    # 2b. GM full-name match: the MyGM short name IS the person's full ring
    #     name (Boogeyman, Lita, Great Muta). Strong match, but the charId has
    #     no slug yet — the SDB name pass confirms it. Only UNNAMED charIds
    #     count: if the GM name belongs to a different NAMED person (KoC2's
    #     AKIRA vs Akira Tozawa), it is a firm NOT-STOCK.
    if key in short_index:
        unnamed = [c for c in short_index[key] if not inv[c]["slug"]]
        if unnamed:
            return ("STOCK", sorted(unnamed),
                    "GM full-name match (no slug yet — SDB name pass confirms)")
        named = [(c, inv[c]["name"]) for c in short_index[key]]
        return ("NOT-STOCK", [],
                f"GM name match is a different named person: {named}")
    parts = key.split()
    # 3. first-token ring-name match (distinctive single-token ring names only:
    #    penta, vader, sting, goldberg — fires only when a 2K26 person's FULL
    #    normalized name equals that one token)
    if len(parts) >= 2 and len(parts[0]) >= 4 and parts[0] in full_index:
        return ("STOCK", sorted(full_index[parts[0]]),
                f"ring-name match ({parts[0]})")
    # 4. first+last match
    if len(parts) >= 2:
        cands = []
        for fk, cids in full_index.items():
            fp = fk.split()
            if len(fp) >= 2 and fp[-1] == parts[-1] and fp[0] == parts[0]:
                cands.extend(cids)
        if cands:
            return ("STOCK", sorted(set(cands)), "first+last match")
    # 5. GM short-name match (first name only — ambiguous; Sr./Jr. excluded:
    #    "John Cena Sr." must not match his son's slots). Only UNNAMED
    #    charIds count: if the short-name candidate is a different NAMED
    #    person (Akira Tozawa), it is a firm NOT-STOCK, not a POSSIBLE.
    if " sr" not in key and " jr" not in key:
        first = parts[0] if parts else ""
        if first in short_index:
            unnamed = [c for c in short_index[first] if not inv[c]["slug"]]
            if unnamed:
                return ("POSSIBLE", sorted(unnamed),
                        f"first-name-only GM match ({first}) — needs SDB to confirm identity")
            named = [(c, inv[c]["name"]) for c in short_index[first]]
            return ("NOT-STOCK", [],
                    f"GM short-name match is a different named person: {named}")
    return ("NOT-STOCK", [], "")

# ---------------------------------------------------------------- needs side
needs = {}  # real person name -> {sources:set, book_chars:set, canon_nums:set}
def clean_person(person):
    """Clean a parsed real-person name: strip trailing period, '(as X)'
    qualifiers, and 'X = Y' forms (keep the Y side as primary)."""
    p = person.strip().rstrip(".").strip()
    p = re.sub(r"\s*\(as [^)]*\)\s*", " ", p).strip()
    if "=" in p:
        p = p.split("=")[-1].strip()
    return re.sub(r"\s+", " ", p)

def clean_book_char(bc):
    """Book character name = text up to ' — ' or '. ' or ' (' (descriptions
    and asides follow). The '. ' split needs a lowercase letter before the
    period so initials ('O. Godd Damme') survive."""
    bc = bc.strip().strip('"')
    bc = re.split(r"\s+—\s+|(?<=[a-z])\.\s+|\s*\(", bc, maxsplit=1)[0].strip().strip('"')
    return bc

def add_need(person, source, book_char=None, canon_num=None):
    person = clean_person(person)
    if not person:
        return
    n = needs.setdefault(person, {"sources": set(), "book_chars": set(), "canon_nums": set()})
    n["sources"].add(source)
    if book_char:
        n["book_chars"].add(clean_book_char(book_char))
    if canon_num:
        n["canon_nums"].add(canon_num)

# 1. CANON 481 headers
canon = load_text = open(os.path.join(W, "bannon-canon-docfix/CANON_NAMES_SUGGESTIONS.md"),
                         encoding="utf-8", errors="replace").read()
canon_names = {}
for m in re.finditer(r"^### (\d+)\.\s+(.+?)\s*$", canon, re.M):
    num, nm = int(m.group(1)), m.group(2).strip()
    canon_names[num] = nm
    add_need(nm, "canon481", canon_num=num)

# 2. HUNT_LIST.md
hunt = open(os.path.join(W, "bannon-canon-hunt/HUNT_LIST.md"),
            encoding="utf-8", errors="replace").read()
for sec in re.split(r"^#### ", hunt, flags=re.M)[1:]:
    header = sec.split("\n", 1)[0]
    bm = re.search(r"\*\*Book character:\*\*\s*(.+?)(?:\s*—|\s*$)", sec, re.M)
    rm = re.search(r"\*\*Real wrestler:\*\*\s*(.+?)\s*$", sec, re.M)
    book_char = bm.group(1).strip().strip('"') if bm else header.split("→")[0].strip()
    if rm:
        rw = rm.group(1).strip()
        rw = re.sub(r"\s*\(as .+?\)\s*$", "", rw)  # "(as Cactus Jack)" -> keep base
        add_need(rw, "hunt1", book_char=book_char)

# 3. HUNT_LIST_PHASE2.md
ph2 = open(os.path.join(W, "bannon-canon-hunt2/HUNT_LIST_PHASE2.md"),
           encoding="utf-8", errors="replace").read()
for sec in re.split(r"^#### ", ph2, flags=re.M)[1:]:
    header = sec.split("\n", 1)[0]
    rm = re.search(r"\*\*Real (?:person|wrestler):\*\*\s*(.+?)(?:\s*—|\s*$)", sec, re.M)
    book_char = header.split("→")[0].strip()
    if rm:
        add_need(rm.group(1).strip(), "hunt2", book_char=book_char)
# also "### Rappers" style sub-entries use "- **Real person:**" under ### headers
for m in re.finditer(r"^### (.+?)\s*$\n(?:(?!^###).*\n)*?^- \*\*Real person:\*\*\s*(.+?)(?:\s*—|\s*$)",
                     ph2, re.M):
    bc = re.sub(r"^\s*(?:[A-Z]?\d+|[IVX]+)\.\s*", "", m.group(1).strip())
    add_need(m.group(2).strip(), "hunt2", book_char=bc)

# 4. BOOK_MATCHES (+ROUND2): wrestler -> proposed book character
for fn in ["BOOK_MATCHES.md", "BOOK_MATCHES_ROUND2.md"]:
    p = os.path.join(W, "bannon-canon-docfix", fn)
    if not os.path.exists(p):
        continue
    txt = open(p, encoding="utf-8", errors="replace").read()
    for sec in re.split(r"^### ", txt, flags=re.M)[1:]:
        header = sec.split("\n", 1)[0]
        m = re.match(r"(\d+)\.\s+(.+?)\s*$", header)
        if not m:
            continue
        num, wrestler = int(m.group(1)), m.group(2).strip()
        wrestler = re.sub(r"\s*\(VPW2 slot \d+\)\s*$", "", wrestler)
        pm = re.search(r"\*\*Proposed book character:\*\*\s*(.+?)\s*(?:★|\n)", sec)
        book_char = pm.group(1).strip() if pm else None
        withdrawn = ("WITHDRAWN" in sec[:600]) or ("REJECTED" in sec[:600])
        add_need(wrestler, "bookmatches" + ("-withdrawn" if withdrawn else ""),
                 book_char=book_char, canon_num=num)

# 4b. ROSTER_KNOWN — roster-59 book characters whose real-person basis is
# documented in the canon docs (BOOK_MATCHES.md notes + Mars's rulings) but
# not in a parseable "Real wrestler:" field. Added as needs so they get
# matched; the roster map then picks them up via book_chars.
ROSTER_KNOWN = {
    # roster name -> [real people] (basis in comment)
    "Cain Elias": ["The Undertaker", "New Jack"],      # BOOK_MATCHES.md:348 — hybrid
    "Vain Abel": ["Kane"],                              # Vain Abel Elias, Cain's brother
    "Perk Spangled": ["Kurt Angle"],                    # numbered character (9,5,1)
    "Stone Core": ["Steve Austin"],                     # numbered character (5,7,1)
    "O. Godd Damme": ["Rob Van Dam"],                   # numbered character (2,7,9)
    "Wildebeest": ["Rhino"],                            # numbered character (3,22,7)
    "Sombra Negra": ["Damian Priest"],                  # BOOK_MATCHES status: rejected Ka Shin match
    "Kiko Tanaka": ["The Great Muta"],                  # BOOK_MATCHES.md:356
    "Finxsse": ["Eddie Guerrero", "Brock Lesnar"],      # style basis, UNCERTAIN (Mars hasn't ruled)
    "Titan": ["Abyss", "The Great Khali"],              # book's The Titan
}
for roster_nm, people in ROSTER_KNOWN.items():
    for person in people:
        add_need(person, "roster-known", book_char=roster_nm)

# 5. Roster 59 -> real people via hunt/match reverse maps
roster = json.load(open(os.path.join(W, "bannon-upgrade/roster.json")))
book_to_real = {}
for person, d in needs.items():
    for bc in d["book_chars"]:
        book_to_real.setdefault(norm(bc), set()).add(person)
roster_map = {}  # roster name -> real people (or None = original)
for r in roster:
    nm = r["name"]
    real = book_to_real.get(norm(nm))
    roster_map[nm] = sorted(real) if real else None

# ---------------------------------------------------------------- match all
results = {}
for person in sorted(needs):
    status, cids, note = match_person(person)
    results[person] = {"status": status, "char_ids": cids, "note": note,
                       "sources": sorted(needs[person]["sources"]),
                       "book_chars": sorted(needs[person]["book_chars"]),
                       "canon_nums": sorted(needs[person]["canon_nums"])}

stock = {p: r for p, r in results.items() if r["status"] == "STOCK"}
possible = {p: r for p, r in results.items() if r["status"] == "POSSIBLE"}
notstock = {p: r for p, r in results.items() if r["status"] == "NOT-STOCK"}
script = {p: r for p, r in results.items() if r["status"] == "SCRIPT"}

# per-source breakdown
def src_count(sub, src):
    return sum(1 for r in sub.values() if any(s.startswith(src) for s in r["sources"]))

out = {"results": results, "roster_map": roster_map,
       "counts": {
           "needed_people_total": len(results),
           "stock": len(stock), "possible": len(possible), "not_stock": len(notstock),
           "script_non_latin": len(script),
           "canon481_total": len(canon_names),
           "canon481_stock": sum(1 for r in results.values()
                                 if "canon481" in r["sources"] and r["status"] == "STOCK"),
           "canon481_possible": sum(1 for r in results.values()
                                    if "canon481" in r["sources"] and r["status"] == "POSSIBLE"),
           "canon481_script": sum(1 for r in results.values()
                                  if "canon481" in r["sources"] and r["status"] == "SCRIPT"),
           "hunt_stock": sum(1 for r in results.values()
                             if any(s.startswith("hunt") for s in r["sources"]) and r["status"] == "STOCK"),
           "hunt_total": sum(1 for r in results.values()
                             if any(s.startswith("hunt") for s in r["sources"])),
           "roster_mapped": sum(1 for v in roster_map.values() if v),
           "roster_total": len(roster_map),
       }}
json.dump(out, open(os.path.join(OUT, "coverage.json"), "w"), indent=1, default=str)

print("=== needs vs 2K26 stock ===")
print("needed people total:", len(results))
print("STOCK:", len(stock), "| POSSIBLE (needs SDB):", len(possible),
      "| NOT-STOCK:", len(notstock), "| SCRIPT (non-Latin):", len(script))
print("canon481:", len(canon_names), "-> stock:",
      out["counts"]["canon481_stock"], "possible:", out["counts"]["canon481_possible"],
      "script:", out["counts"]["canon481_script"])
print("hunt-list people:", out["counts"]["hunt_total"], "-> stock:", out["counts"]["hunt_stock"])
print("roster 59 mapped to real people:", out["counts"]["roster_mapped"], "of", len(roster_map))
print()
print("=== STOCK (hunt-list people first) ===")
for p, r in sorted(stock.items()):
    if any(s.startswith("hunt") for s in r["sources"]):
        print(f"  {p} -> {[(c, inv[c]['name']) for c in r['char_ids']]} [{r['note']}] book: {r['book_chars']}")
print()
print("=== STOCK (canon481, non-hunt) ===")
for p, r in sorted(stock.items()):
    if not any(s.startswith("hunt") for s in r["sources"]):
        print(f"  {p} -> {[(c, inv[c]['name']) for c in r['char_ids']]} [{r['note']}]")
print()
print("=== POSSIBLE ===")
for p, r in sorted(possible.items()):
    print(f"  {p} -> {r['char_ids']} [{r['note']}]")
print()
print("=== NOT-STOCK hunt-list people ===")
for p, r in sorted(notstock.items()):
    if any(s.startswith("hunt") for s in r["sources"]):
        print(f"  {p} book: {r['book_chars']}")
print()
print("=== roster 59 mapping ===")
for nm, real in roster_map.items():
    print(f"  {nm} -> {real if real else 'ORIGINAL (no real-person basis in docs)'}")
