#!/usr/bin/env python3
"""Model-coverage lane: build per-wrestler model coverage for the 481 canon entries.

Reads ONLY text/JSON lane data + already-fetched API JSON in work/. No downloads,
no repo execution, no cloning. Writes model_coverage.json + match_review.txt.
"""
import json, re, unicodedata, os, sys

LANES = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes")
WORK = os.path.join(os.path.dirname(os.path.abspath(__file__)), "work")
CANON = os.path.expanduser("~/workspace/grok-declined-items/CANONIZATION_LIST.md")
NAMES = os.path.join(LANES, "..", "CANON_NAMES_SUGGESTIONS.md")

def norm(s):
    if not s:
        return ""
    s = unicodedata.normalize("NFKD", s)
    s = "".join(c for c in s if not unicodedata.combining(c))
    s = s.lower()
    s = re.sub(r"[^a-z0-9 ]+", " ", s)
    s = re.sub(r"\s+", " ", s).strip()
    return s

def norm_jp(s):
    """Normalize a Japanese name for matching: strip spaces/middots/parens."""
    if not s:
        return ""
    s = re.sub(r"\(.*?\)", "", s)
    s = re.sub(r"[\s　・･]", "", s)
    return s.strip()

# ---------------------------------------------------------------- canon list
def parse_canon():
    text = open(CANON, encoding="utf-8").read()
    entries = {}
    parts = re.split(r"^### (\d+)\. ", text, flags=re.M)
    # parts[0] = header; then alternating number, body
    for i in range(1, len(parts), 2):
        n = int(parts[i])
        body = parts[i + 1]
        # title is the first line of body
        title, _, rest = body.partition("\n")
        e = {"canon": n, "title": title.strip(), "body": rest}
        # section by number
        e["section"] = 1 if n <= 25 else (2 if n <= 132 else 3)
        # VPW2 slot / id4 / appearance / moveset+params files / costume slots
        # Section 1 bodies read "VPW2:** slot 18 (id4 0106)"; section 2 reads
        # "VPW2 slot 1 (id4 0002)" — match the slot+id4 pair either way.
        m = re.search(r"[Ss]lot (\d+) \(id4 ([0-9A-Fa-f]+)\)", rest)
        if m:
            e["vpw2_slot"] = int(m.group(1))
            e["vpw2_id4"] = m.group(2).upper()
        else:
            m = re.search(r"VPW2 slot (\d+)", title + " " + rest)
            if m and "NOT in VPW2" not in rest:
                e["vpw2_slot"] = int(m.group(1))
        m = re.search(r"[Mm]odel: appearance (\d+)|model \(appearance (\d+)\)", rest)
        if m:
            e["vpw2_appearance"] = int(m.group(1) or m.group(2))
        m = re.search(r"costume slots \[([0-9, ]+)\]", rest)
        if m:
            e["vpw2_costumes"] = [int(x) for x in m.group(1).split(",")]
        m = re.search(r"moveset \(file (\d+)\) \+ params \(file (\d+)\)", rest)
        if m:
            e["vpw2_moveset_file"] = int(m.group(1))
            e["vpw2_params_file"] = int(m.group(2))
        m = re.search(r"No Mercy moveset fid (0x[0-9a-fA-F]+)", rest)
        if m:
            e["nm_hidden_fid"] = m.group(1).lower()
        m = re.search(r"(\d+)\s*cm / (\d+)\s*kg", rest)
        if m:
            e["height_cm"] = int(m.group(1))
            e["weight_kg"] = int(m.group(2))
        entries[n] = e
    return entries

def parse_suggested_names():
    text = open(NAMES, encoding="utf-8").read()
    out = {}
    parts = re.split(r"^### (\d+)\. ", text, flags=re.M)
    for i in range(1, len(parts), 2):
        n = int(parts[i])
        m = re.search(r"\*\*Suggested canon name:\*\*\s*(.+)", parts[i + 1])
        if m:
            out[n] = m.group(1).strip()
            continue
        m = re.search(r"\*\*Canon name \(([^)]+)\):\*\*\s*(.+)", parts[i + 1])
        if m:
            out[n] = m.group(2).strip() + f" [{m.group(1)}]"
    return out

# ---------------------------------------------------------------- identities
def parse_birth_tables():
    """Return {n: {identity, real_name, status, source_note}} for 1-132, 308-481."""
    out = {}
    # 001-132 Table 1 + Table 2 — STRICTLY bounded: later sections (§5
    # master-part table) reuse the same "| N | name | ..." shape and would
    # otherwise overwrite Table 1 rows (bug found 2026-11-19: real_name="11").
    text = open(os.path.join(LANES, "bios-numbers/BIRTH_NUMBERS_001-132.md"), encoding="utf-8").read()
    section = None
    for line in text.splitlines():
        if line.startswith("## Table 1"):
            section = "t1"
        elif line.startswith("## Table 2"):
            section = "t2"
        elif line.startswith("## ") and section is not None:
            section = None
        if section == "t1":
            m = re.match(r"\| (\d+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \|", line)
            if m and int(m.group(1)) <= 100:
                n = int(m.group(1))
                out[n] = {"identity": m.group(2).strip(), "real_name": m.group(4).strip(),
                          "status": "identified", "link_type": "direct",
                          "src": "BIRTH_NUMBERS_001-132.md Table 1"}
        elif section == "t2":
            m = re.match(r"\| (\d+) \| ([^|]+) \| ([^|]+) \| \*\*NO-SOURCE\*\*", line)
            if m and 101 <= int(m.group(1)) <= 132:
                n = int(m.group(1))
                out[n] = {"identity": None, "real_name": None, "status": "original_blank",
                          "link_type": "none", "src": "BIRTH_NUMBERS_001-132.md Table 2"}
    # 308-481 Table 1 + Table 2 — strictly bounded (same §5 overwrite hazard).
    text = open(os.path.join(LANES, "bios-numbers/BIRTH_NUMBERS_308-481.md"), encoding="utf-8").read()
    in_t2 = False
    in_t1 = False
    for line in text.splitlines():
        if line.startswith("## Table 1"):
            in_t1 = True
            in_t2 = False
        elif line.startswith("## Table 2"):
            in_t2 = True
            in_t1 = False
        elif line.startswith("## "):
            in_t1 = False
            in_t2 = False
        if in_t2:
            m = re.match(r"\| (\d+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \|", line)
            if m:
                n = int(m.group(1))
                out[n] = {"identity": m.group(2).strip(), "real_name": None, "status": "no_source",
                          "link_type": "none", "src": "BIRTH_NUMBERS_308-481.md Table 2"}
            continue
        if not in_t1:
            continue
        m = re.match(r"\| (\d+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \| ([^|]+) \|", line)
        if not m:
            continue
        n = int(m.group(1))
        if 308 <= n <= 481:
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            notes = cells[8] if len(cells) > 8 else ""
            link = "firepro_model" if "Fire Pro parody of" in notes else "direct"
            out[n] = {"identity": m.group(2).strip(), "real_name": m.group(4).strip(),
                      "status": "identified", "link_type": link, "notes": notes,
                      "src": "BIRTH_NUMBERS_308-481.md Table 1"}
    return out

def parse_birth_sections_b():
    """133-307: per-entry sections with Status + Real source lines."""
    text = open(os.path.join(LANES, "bios-numbers/BIRTH_NUMBERS_133-307.md"), encoding="utf-8").read()
    out = {}
    parts = re.split(r"^### (\d+)\. ", text, flags=re.M)
    for i in range(1, len(parts), 2):
        n = int(parts[i])
        body = parts[i + 1]
        title, _, rest = body.partition("\n")
        # English name in parens in the heading
        eng = ""
        pm = re.search(r"\(([^()]*)\)\s*\(KoC2\)", title)
        if pm:
            eng = pm.group(1).strip()
        sm = re.search(r"- \*\*Status:\*\*\s*(.+)", rest)
        rm = re.search(r"- \*\*Real source:\*\*\s*(.+)", rest)
        rn = re.search(r"- \*\*Real name:\*\*\s*(.+)", rest)
        status_raw = sm.group(1).strip() if sm else ""
        real_raw = rm.group(1).strip() if rm else ""
        # The "Real name" line is the clean birth name; "Real source" may
        # carry ring names / slashes ("Jamal / Umaga (Edward Smith Fatu)").
        real_name_line = rn.group(1).strip() if rn else ""
        if status_raw.startswith("NO-SOURCE"):
            st = "no_source"
            link = "none"
            real = None
        elif status_raw.startswith("PARTIAL"):
            st = "partial"
            link = "direct"
            real = real_raw if real_raw not in ("", "—") else None
        elif status_raw.startswith("Fire Pro model"):
            st = "identified"
            link = "firepro_model"
            real = real_raw if real_raw not in ("", "—") else None
        elif status_raw.startswith("INFERRED"):
            st = "identified"
            link = "inferred"
            real = real_raw if real_raw not in ("", "—") else None
        else:  # Direct / Version variant
            st = "identified"
            link = "direct"
            real = real_raw if real_raw not in ("", "—") else None
        # clean real source: strip parenthetical notes / INFERRED flags
        note = ""
        if real:
            if "INFERRED" in real:
                note = "INFERRED link (bios lane flagged, needs Mars's call)"
                real = re.sub(r"INFERRED[:\s]*", "", real)
            real = re.split(r"\(|,|;| — ", real)[0].strip()
        # Prefer the clean "Real name" line for the person key; keep the
        # raw Real source too (it carries ring names like "Jamal / Umaga").
        real_name = real_name_line or real
        if real_name:
            real_name = re.split(r"\(|,|;| — ", real_name)[0].strip()
        out[n] = {"identity": title.strip(), "english": eng, "real_name": real_name,
                  "real_source_raw": real_raw,
                  "status": st, "link_type": link, "status_raw": status_raw, "note": note,
                  "src": "BIRTH_NUMBERS_133-307.md"}
    return out

# ---------------------------------------------------------------- game data
def load_json(p):
    with open(p, encoding="utf-8") as f:
        return json.load(f)

def main():
    canon = parse_canon()
    assert len(canon) == 481, f"canon entries: {len(canon)}"
    names = parse_suggested_names()
    print(f"suggested names parsed: {len(names)}")
    birth = parse_birth_tables()
    birth_b = parse_birth_sections_b()
    birth.update(birth_b)
    print(f"birth entries parsed: {len(birth)} (1-132: {sum(1 for k in birth if k<=132)}, 133-307: {sum(1 for k in birth if 133<=k<=307)}, 308-481: {sum(1 for k in birth if k>=308)})")
    missing_birth = [n for n in range(1, 482) if n not in birth]
    print("missing birth rows:", missing_birth)

    # birth_data.json (1-100) cross-check
    bd = load_json(os.path.join(LANES, "bios-numbers/birth_data.json"))
    print(f"birth_data.json entries: {len(bd)}")

    # VPW2 roster (fetched via API) + hidden25 models + M1 roster
    vpw2_roster = load_json(os.path.join(WORK, "vpw2_roster.json"))["wrestlers"]
    by_slot = {w["slot"]: w for w in vpw2_roster}
    h25 = load_json(os.path.join(LANES, "audit-arena/pr111/vpw2-hidden25-models.json"))
    h25_by_name = {w["real_name"]: w for w in h25["wrestlers"]}
    m1 = load_json(os.path.join(LANES, "moves-m1/build/assets/moves/vpw2/vpw2_roster.json"))
    m1_slots = {w["slot"] for w in m1["wrestlers"]}
    print(f"VPW2 roster: {len(vpw2_roster)} slots; M1 wrestlers: {len(m1['wrestlers'])}")

    # multisource index (hidden 25)
    msi = load_json(os.path.join(LANES, "audit-arena/pr111/multisource-index.json"))
    msi_by_name = {w["real_name"]: w for w in msi["wrestlers"]}

    # KoC2 roster (decode cp932 escapes)
    koc2 = load_json(os.path.join(LANES, "audit-koc2/bannon-live/assets/moves/koc2-roster.json"))
    def decode_koc2_name(s):
        m = re.fullmatch(r"<((?:0x[0-9a-fA-F]{2})+)>", s.strip())
        if m:
            bs = bytes(int(x, 16) for x in re.findall(r"0x([0-9a-fA-F]{2})", m.group(1)))
            try:
                return bs.decode("cp932")
            except Exception:
                return s
        return s
    koc2_names = {}
    for w in koc2["wrestlers"]:
        nm = decode_koc2_name(w["name"])
        koc2_names.setdefault(norm_jp(nm), {"name": nm, "versions": w.get("versions", [])})
    print(f"KoC2 roster distinct: {len(koc2_names)} (file says {koc2['distinct_wrestlers']})")

    # No Mercy: movesets + defs + costumes
    nm_ms = load_json(os.path.join(LANES, "audit-arena/spotcheck/wrestler-movesets-params.json"))["movesets"]
    nm_defs = load_json(os.path.join(WORK, "wrestler-defs.json"))
    nm_cost = load_json(os.path.join(WORK, "default-costumes.json"))
    nm_manifest = load_json(os.path.join(WORK, "nm_models_manifest.json"))["models"]
    print(f"NM movesets: {len(nm_ms)}, defs: {len(nm_defs)}, costumes: {len(nm_cost)}, models: {len(nm_manifest)}")

    # 2K22 listings: character dirs + .mdl paths
    k22_chars = {}  # dir -> {cak, mdls, files}
    for cak in ("bf00", "bf01", "bf02"):
        d = load_json(os.path.join(LANES, f"library-picks/{cak}-listing.json"))
        for e in d["paths"]:
            p = e["path"]
            if p.startswith("Characters/") and "/" in p[len("Characters/"):]:
                dirname = p.split("/")[1]
                if dirname in ("CharacterMapping.jsfb", "_Global"):
                    continue
                ent = k22_chars.setdefault(dirname, {"cak": cak, "mdls": [], "nfiles": 0})
                ent["nfiles"] += 1
                if p.endswith(".mdl"):
                    ent["mdls"].append(p)
    print(f"2K22 character dirs (bf00-02): {len(k22_chars)}")

    json.dump({"canon_count": len(canon)}, open(os.path.join(WORK, "stage1.json"), "w"))
    # stash parsed inputs for part 2
    state = {"canon": canon, "names": names,
             "birth": {str(k): v for k, v in birth.items()},
             "bd": bd,
             "vpw2_by_slot": {str(k): v for k, v in by_slot.items()},
             "h25": h25, "m1_slots": sorted(m1_slots),
             "msi_names": list(msi_by_name.keys()),
             "koc2_names": koc2_names,
             "k22_chars": k22_chars}
    json.dump(state, open(os.path.join(WORK, "stage1_full.json"), "w"), ensure_ascii=False)
    print("stage 1 written")


# ================================================================ PART 2
# Person alias sets. Keys are normalized names. Each game-side person maps
# to the set of normalized names that identify the same man/woman.
NM_PERSONS = {
    "the rock": ["the rock", "dwayne johnson"],
    "austin": ["stone cold steve austin", "steve austin", "steven james anderson", "steven anderson"],
    "undertaker": ["undertaker", "mark calaway"],
    "kane": ["kane", "glenn jacobs"],
    "richards": ["steven richards", "stevie richards"],
    "mankind": ["mick foley", "mankind", "cactus jack", "dude love"],
    "cactus": ["mick foley", "mankind", "cactus jack", "dude love"],
    "foley": ["mick foley", "mankind", "cactus jack", "dude love"],
    "hbk": ["shawn michaels", "hbk", "michael hickenbottom"],
    "triple h": ["triple h", "paul levesque", "hunter hearst helmsley"],
    "x-pac": ["x pac", "sean waltman"],
    "mr. ass": ["billy gunn", "mr ass"],
    "road dogg": ["road dogg", "jesse james", "bg james"],
    "benoit": ["chris benoit"],
    "malenko": ["dean malenko"],
    "saturn": ["perry saturn"],
    "guerrero": ["eddie guerrero", "eduardo guerrero"],
    "jericho": ["chris jericho"],
    "angle": ["kurt angle"],
    "tazz": ["tazz", "peter senerchia"],
    "test": ["test", "andrew martin"],
    "godfather": ["godfather", "charles wright", "papa shango", "kama"],
    "d'lo": ["dlo brown", "d lo brown"],
    "venis": ["val venis", "sean morley"],
    "shamrock": ["ken shamrock", "kenneth kilpatrick", "kenneth wayne kilpatrick"],
    "rikishi": ["rikishi", "solofa fatu"],
    "sexay": ["grand master sexay", "brian christopher"],
    "scotty": ["scotty 2 hotty", "scott garland"],
    "edge": ["edge", "adam copeland"],
    "christian": ["christian", "jason reso", "christian cage"],
    "matt": ["matt hardy"],
    "jeff": ["jeff hardy"],
    "faarooq": ["faarooq", "ron simmons"],
    "bradshaw": ["bradshaw", "john layfield", "jbl"],
    "d-von": ["d von dudley", "devon hughes"],
    "buh buh": ["bubba ray dudley", "buh buh ray dudley", "mark lomonaco"],
    "hardcore": ["hardcore holly", "bob holly"],
    "crash": ["crash holly"],
    "bossman": ["big boss man", "boss man", "ray traylor"],
    "albert": ["albert", "matt bloom", "a train", "tensai"],
    "al": ["al snow", "allen sarven"],
    "blackman": ["steve blackman"],
    "bulldog": ["british bulldog", "davey boy smith"],
    "henry": ["mark henry"],
    "viscera": ["viscera", "mabel", "nelson frazier"],
    "andre": ["andre the giant", "andre roussimoff", "andre rene roussimoff"],
    "rios": ["essa rios", "essan rios"],
    "chyna": ["chyna", "joanie laurer"],
    "stephanie": ["stephanie mcmahon"],
    "tori": ["tori"],
    "terri/debra": ["terri runnels", "debra mcmichael"],
    "lita": ["lita", "amy dumas"],
    "ivory/jacqueline": ["ivory", "jacqueline moore"],
    "mae young/moolah": ["mae young", "fabulous moolah", "lillian ellison"],
    "vince": ["vince mcmahon"],
    "shane": ["shane mcmahon"],
    "jim ross/king": ["jim ross", "jerry lawler"],
    "hebner": ["earl hebner"],
    "buchannon": ["bull buchanan", "barry buchanan"],
    "taka": ["taka michinoku"],
    "trish": ["trish stratus", "patricia stratigias"],
    "kat": ["kat", "stacy carter"],
    "linda": ["linda mcmahon"],
}

# 2K22 char-dir display name -> alias list (only entries needing aliases
# beyond the plain display name; plain names match on themselves).
K22_ALIASES = {
    "rey mysterio": ["rey mysterio", "oscar gutierrez"],
    "roman reigns": ["roman reigns", "joe anoai", "leati anoai"],
    "sasha banks": ["sasha banks", "mercedes mone", "mercedes varnado"],
    "rhea ripley": ["rhea ripley", "demi bennett"],
    "damian priest": ["damian priest", "luis martinez"],
    "hurricane helms": ["hurricane helms", "shane helms", "gregory helms"],
    "doink": ["doink", "doink the clown", "matt borne"],
    "mr t": ["mr t", "laurence tureaud"],
    "la knight": ["la knight", "shaun rist"],
    "commander azeez": ["commander azeez", "daniel marsh"],
    "a kid": ["a kid", "carlos ruiz"],
    "machine gun kelly": ["machine gun kelly", "colson baker"],
    "the rock": ["the rock", "dwayne johnson"],
    "stone cold steve austin": ["stone cold steve austin", "steve austin", "steven james anderson"],
    "triple h": ["triple h", "paul levesque"],
    "undertaker": ["undertaker", "mark calaway"],
    "kane": ["kane", "glenn jacobs"],
    "booker t": ["booker t", "booker huffman"],
    "hollywood hogan": ["hulk hogan", "hollywood hogan", "terry bollea"],
    "jbl": ["jbl", "john layfield", "bradshaw"],
    "rob van dam": ["rob van dam", "rvd", "robert szatkowski"],
    "eddie guerrero": ["eddie guerrero", "eduardo guerrero"],
    "andre the giant": ["andre the giant", "andre roussimoff", "andre rene roussimoff"],
    "ric flair": ["ric flair", "richard flieh"],
    "bobby lashley": ["bobby lashley", "franklin lashley"],
    "ted dibiase": ["ted dibiase", "theodore dibiase"],
    "shawn michaels": ["shawn michaels", "michael hickenbottom"],
    "kofi kingston": ["kofi kingston", "kofi sarkodie mensah"],
    "the british bulldog": ["british bulldog", "davey boy smith"],
    "cactus jack": ["mick foley", "cactus jack", "mankind", "dude love"],
    "vader": ["vader", "leon white", "big van vader"],
    "xavier woods": ["xavier woods", "austin watson"],
    "rikishi": ["rikishi", "solofa fatu"],
    "aj styles": ["aj styles", "allen jones"],
    "becky lynch": ["becky lynch", "rebecca quin"],
    "asuka": ["asuka", "kanako urai"],
    "ronda rousey": ["ronda rousey"],
    "pete dunne": ["pete dunne", "peter england"],
    "x pac dx": ["x pac", "sean waltman"],
    "road dogg dx": ["road dogg", "jesse james"],
    "raquel gonzalez": ["raquel gonzalez", "victoria gonzalez"],
    "seth rollins wm33": ["seth rollins", "colby lopez"],
    "yokozuna": ["yokozuna", "rodney anoai"],
    "umaga": ["umaga", "eddie fatu", "edward fatu", "edward smith fatu", "jamal"],
    "rick boogs": ["rick boogs", "eric bugenhagen"],
    "doudrop": ["doudrop", "piper niven", "kimberly benson"],
    "the boogeyman": ["boogeyman", "martin wright"],
    "indi hartwell": ["indi hartwell", "samantha de martin"],
    "wes lee": ["wes lee", "dexter luke"],
    "kacy catanzaro": ["kacy catanzaro", "katana chance"],
    "sarray": ["sarray", "sari fujimura"],
    "big e": ["big e", "ettore ewen"],
    "alexa bliss": ["alexa bliss", "alexis kaufman"],
}
K22_STAFF = {"michael cole commentator", "corey graves", "byron saxton",
             "greg hamilton", "referee", "ring bell staff", "time keeper"}

# XIX texture-name hints: slot -> (hint token, person aliases if a canon
# wrestler matches; ALL unconfirmed — Mars's eye needed).
XIX_HINTS = {
    "001": ("rock", ["the rock", "dwayne johnson"]),
    "005": ("kurt", ["kurt angle"]),
    "006": ("booker", ["booker t", "booker huffman"]),
    "007": ("rvd", ["rob van dam", "rvd", "robert szatkowski"]),
    "009": ("edge", ["edge", "adam copeland"]),
    "012": ("jeri", ["chris jericho"]),
    "015": ("kan", ["kane", "glenn jacobs"]),
    "019": ("big", ["big show", "paul wight"]),
    "023": ("flair", ["ric flair", "richard flieh"]),
    "028": ("bat", ["batista", "dave bautista"]),
    "044": ("lce", ["lance storm"]),
    "045": ("rik/rikisi", ["rikishi", "solofa fatu"]),
    "090": ("rock (alt?)", ["the rock", "dwayne johnson"]),
    "003": ("hg/nwo", ["hulk hogan", "hollywood hogan", "terry bollea"]),
    "004": ("teiker", ["undertaker", "mark calaway"]),
}

def k22_display(dirname):
    s = re.sub(r"^\d+_", "", dirname)
    s = re.sub(r"_(19|20)\d\d$", "", s)
    return norm(s.replace("_", " "))

def canon_name_keys(entry, birth_row, bd_row):
    """All normalized name keys identifying this canon entry's real person."""
    keys = set()
    raws = [birth_row.get("real_name") if birth_row else None,
            birth_row.get("english") if birth_row else None,
            birth_row.get("real_source_raw") if birth_row else None,
            bd_row.get("identity") if bd_row else None,
            bd_row.get("real_name") if bd_row else None]
    for raw in raws:
        if not raw:
            continue
        # "Jamal / Umaga (Edward Smith Fatu)" yields jamal, umaga, edward smith fatu
        for part in re.split(r"/", raw):
            part = re.split(r"\(|,|;| — ", part)[0].strip()
            if part:
                keys.add(norm(part))
    # section-1 titles are English names
    if entry["section"] == 1:
        keys.add(norm(entry["title"]))
    # section-C identity column often "= English Name"
    if birth_row and birth_row.get("identity"):
        ident = birth_row["identity"]
        m = re.search(r"=\s*(.+)$", ident)
        if m:
            keys.add(norm(m.group(1)))
        # heading English for section B lives in 'identity' too
        pm = re.search(r"\(([^()]*)\)\s*\(KoC2\)", ident)
        if pm:
            keys.add(norm(pm.group(1)))
    # strip generational suffixes as extra keys (Jr/Sr/II/III)
    extra = set()
    for k in keys:
        k2 = re.sub(r"\b(jr|sr|ii|iii|iv)\b", "", k).strip()
        k2 = re.sub(r"\s+", " ", k2)
        if k2 and k2 != k:
            extra.add(k2)
    keys |= extra
    keys.discard("")
    return keys

def build_all():
    st = json.load(open(os.path.join(WORK, "stage1_full.json"), encoding="utf-8"))
    canon = {int(k): v for k, v in st["canon"].items()}
    names = {int(k): v for k, v in st["names"].items()}
    birth = {int(k): v for k, v in st["birth"].items()}
    bd = st["bd"]
    by_slot = {int(k): v for k, v in st["vpw2_by_slot"].items()}
    m1_slots = set(st["m1_slots"])
    koc2_names = st["koc2_names"]
    k22_chars = st["k22_chars"]

    h25 = load_json(os.path.join(LANES, "audit-arena/pr111/vpw2-hidden25-models.json"))
    h25_by_name = {w["real_name"]: w for w in h25["wrestlers"]}
    msi = load_json(os.path.join(LANES, "audit-arena/pr111/multisource-index.json"))
    msi_by_name = {w["real_name"]: w for w in msi["wrestlers"]}
    nm_ms = load_json(os.path.join(LANES, "audit-arena/spotcheck/wrestler-movesets-params.json"))["movesets"]
    nm_defs = load_json(os.path.join(WORK, "wrestler-defs.json"))
    nm_cost = load_json(os.path.join(WORK, "default-costumes.json"))

    review = []
    def log(s):
        review.append(s)
        print(s)

    # ---- VPW2 cross-check: canon appearance vs roster.json
    mism = []
    for n, e in canon.items():
        if "vpw2_slot" in e:
            r = by_slot.get(e["vpw2_slot"])
            if r is None:
                mism.append((n, "slot not in roster.json"))
                continue
            if "vpw2_appearance" in e and r["appearance_index"] != e["vpw2_appearance"]:
                mism.append((n, f"appearance canon {e['vpw2_appearance']} vs roster {r['appearance_index']}"))
            if "vpw2_id4" in e and r["id4"] != e["vpw2_id4"]:
                mism.append((n, f"id4 canon {e['vpw2_id4']} vs roster {r['id4']}"))
    log(f"VPW2 canon-vs-roster.json mismatches: {len(mism)} {mism[:10]}")
    canon_vpw2_slots = {e["vpw2_slot"] for e in canon.values() if "vpw2_slot" in e}
    log(f"canon VPW2 slots: {len(canon_vpw2_slots)}; M1 slots: {len(m1_slots)}; "
        f"canon slots missing from M1: {sorted(canon_vpw2_slots - m1_slots)[:40]} (count {len(canon_vpw2_slots - m1_slots)})")

    # ---- No Mercy regular-roster persons: label -> fids + defs + costumes
    nm_persons = {}  # label-key -> record
    for m in nm_ms:
        lab = m.get("label", "")
        pm = re.match(r"Wrestler Moveset \d+ \((.+)\)", lab)
        if not pm:
            continue
        key = pm.group(1)
        rec = {"label": lab, "moveset_fid": m["file_id"]}
        # params fid: matching params entry (same index order in params list)
        nm_persons[key] = rec
    nm_params = load_json(os.path.join(LANES, "audit-arena/spotcheck/wrestler-movesets-params.json"))["params"]
    # params list parallels movesets list order
    for m, p in zip(nm_ms, nm_params):
        pm = re.match(r"Wrestler Moveset \d+ \((.+)\)", m.get("label", ""))
        if pm and pm.group(1) in nm_persons:
            nm_persons[pm.group(1)]["params_fid"] = p.get("file_id")
    # defs by moveset file
    defs_by_ms = {}
    for d in nm_defs:
        defs_by_ms.setdefault(d["moveset_file"], []).append(d)
    for key, rec in nm_persons.items():
        ds = defs_by_ms.get(rec["moveset_fid"], [])
        if ds:
            rec["id4"] = ds[0]["wrestler_id4"]
            rec["appearance_indices"] = sorted({d["appearance_index"] for d in ds})
            rec["def_indices"] = sorted({d["index"] for d in ds})
            c0 = nm_cost[ds[0]["appearance_index"]] if ds[0]["appearance_index"] < len(nm_cost) else None
            if c0:
                rec["costume0"] = {k: c0[k] for k in ("slot", "attire", "body_type", "face_number",
                                                      "head_shape", "hair_type", "hair_color",
                                                      "skin_color", "ring_attire")}
    log(f"NM regular persons mapped: {len(nm_persons)} (labels without defs: "
        f"{[k for k, v in nm_persons.items() if 'id4' not in v]})")

    def keys_for(n):
        return canon_name_keys(canon[n], birth.get(n), bd.get(str(n)))

    # ---- Key-based person maps (DIRECT links only). Fire-Pro-model entries
    # are EXCLUDED: their "real name" is the model's name, not the character
    # — a fictional Andre-lookalike in KoC2 does not put Andre himself in
    # KoC2, and Saber is not Vader.
    # person_key_map: any normalized person key -> direct canon numbers.
    person_key_map = {}
    for n in range(1, 482):
        b = birth.get(n)
        if not b or b.get("link_type") not in ("direct", "inferred"):
            continue
        for k in keys_for(n):
            person_key_map.setdefault(k, []).append(n)
    # person_to_s3: same, restricted to direct section-3 entries.
    person_to_s3 = {}
    for n in range(133, 482):
        b = birth.get(n)
        if not b or b.get("link_type") not in ("direct", "inferred"):
            continue
        for k in keys_for(n):
            person_to_s3.setdefault(k, []).append(n)

    # ---- per-entry build
    entries = []
    counts = {"HIGH": 0, "MEDIUM": 0, "LOW": 0, "UNDECODABLE": 0, "PENDING": 0, "NONE": 0}
    match_log = []
    for n in range(1, 482):
        e = canon[n]
        b = birth.get(n, {})
        bd_row = bd.get(str(n))
        keys = keys_for(n)
        link = b.get("link_type") or ("direct" if n <= 100 else "none")
        is_direct = link in ("direct", "inferred")
        # Keys that may match a game roster: only for direct links. A Fire
        # Pro-model character is NOT its model — Hogan's 2K22 model is not
        # Axe Dugan's model. Model matches for those go to model_references.
        match_keys = keys if is_direct else set()
        # Character's own name vs the real source behind it.
        char_name = None
        if b.get("english"):
            char_name = b["english"]
        elif b.get("identity"):
            m_eq = re.search(r"=\s*(.+)$", b["identity"])
            char_name = m_eq.group(1).strip() if m_eq else None
        if n <= 25:
            char_name = e["title"]
        if not char_name and bd_row:
            char_name = bd_row.get("identity")
        if not char_name:
            char_name = re.sub(r"\s*\(KoC2\)\s*$", "", e["title"]).strip()
        real_source = b.get("real_name") or (bd_row.get("real_name") if bd_row else None)
        def _has_cjk(s):
            return bool(s) and any(ord(c) > 0x2E7F for c in s)
        if link == "firepro_model":
            ident = char_name
        elif char_name and not _has_cjk(char_name):
            ident = char_name
        else:
            ident = real_source or char_name
        if n <= 25:
            ident = e["title"]
        status = b.get("status", "unknown")

        models = []   # every source checked
        attires = []  # usable-or-listed versions, newest first
        pending = []
        leads = []
        notes = []

        # ---- 2K22 (bf00-02 extracted; bf03-07 queued)
        k22_hit = None
        for dirname, ent in k22_chars.items():
            disp = k22_display(dirname)
            if disp in K22_STAFF:
                continue
            aliases = set(K22_ALIASES.get(disp, [disp]))
            if match_keys & aliases:
                k22_hit = (dirname, disp, ent)
                match_log.append(f"#{n} {ident} <-> 2K22 {dirname} via {sorted(match_keys & aliases)}")
                break
        if k22_hit:
            dirname, disp, ent = k22_hit
            has_base = any("/BaseModel/" in f for f in ent["mdls"])
            k22_note = ("v1.21 final build 11167313 (CSF-verified). .mdl = JSFB-era format, not yet converted to GLB.")
            if not has_base:
                k22_note += (" PARTIAL in bf00-02: attire .mdl only — no BaseModel/baseModel.mdl "
                             "in bf00/bf01/bf02 (may live in bf03-07, not yet extracted).")
            models.append({"game": "WWE 2K22", "status": "in_hand",
                           "tier": "HIGH",
                           "label": f"{disp} ({dirname})",
                           "cak": ent["cak"],
                           "files": ent["mdls"],
                           "has_base_model": has_base,
                           "location": f"/data/alt-sources/wwe2k22/{ent['cak']}/Characters/{dirname}/ (VM; non-tex subset, .tex not extracted)",
                           "listing": f"lanes/library-picks/{ent['cak']}-listing.json",
                           "note": k22_note})
            attires.append({"game": "WWE 2K22", "label": disp, "tier": "HIGH",
                            "files": ent["mdls"]})
        else:
            models.append({"game": "WWE 2K22", "status": "absent_bf00_02",
                           "tier": None,
                           "note": "Not in bf00/bf01/bf02 Characters/ (77 dirs). bf03-bf07 not yet extracted — re-check when they land."})

        # ---- 2K19 (staged GLBs only: ch10002/ch10102, unconfirmed Rock/Austin)
        k19_hit = None
        if match_keys & {"the rock", "dwayne johnson"}:
            k19_hit = ("ch10002", "likely The Rock (medium confidence, unconfirmed)")
        if match_keys & {"stone cold steve austin", "steve austin", "steven james anderson"}:
            k19_hit = ("ch10102", "likely Stone Cold Steve Austin (medium confidence, unconfirmed)")
        if k19_hit:
            ch, why = k19_hit
            leads.append({"game": "WWE 2K19", "type": "unconfirmed_ch_id", "ref": ch, "note": why})
            models.append({"game": "WWE 2K19", "status": "unconfirmed_lead", "tier": None,
                           "label": ch, "note": why + ". GLB in Bannon PR #121 assets/reference/wwe2k19/glb/ch/."})
        else:
            models.append({"game": "WWE 2K19", "status": "no_staged_model", "tier": None,
                           "note": "Only staged per-wrestler GLBs are ch10002/ch10102 (Rock/Austin, unconfirmed). Per-wrestler ch/ models await batch 2 (PAC toolchain ready)."})

        # ---- 2K26-23 / 2K20 pending presence: ONLY from the multisource index
        msi_w = msi_by_name.get(ident) if ident else None
        if msi_w:
            for g, gname in (("wwe2k26", "WWE 2K26"), ("wwe2k25", "WWE 2K25"),
                             ("wwe2k20", "WWE 2K20")):
                s = msi_w["sources"].get(g, {})
                if s.get("present") is True:
                    pending.append({"game": gname, "status": "present_not_extracted",
                                    "note": (s.get("model", {}) or {}).get("route", "")})
                    models.append({"game": gname, "status": "pending_extraction", "tier": "PENDING",
                                   "note": (s.get("model", {}) or {}).get("note", "")})
                elif s.get("present") == "unverified":
                    models.append({"game": gname, "status": "presence_unverified", "tier": None,
                                   "note": "Presence in this game unverified (multisource index)."})
            s19 = msi_w["sources"].get("wwe2k19", {})
            if s19.get("present") is True and not k19_hit:
                pending.append({"game": "WWE 2K19", "status": "present_not_extracted",
                                "note": "In-game model exists; per-wrestler ch/ models await batch 2 (PAC toolchain ready)."})
        # 2K24/2K23: no lane source asserts presence for anyone in the 481
        models.append({"game": "WWE 2K24", "status": "presence_unverified", "tier": None,
                       "note": "No lane source has checked 2K24 roster presence for the 481 yet; sourcing lane queue (2K26->2K25->2K24->2K23)."})
        models.append({"game": "WWE 2K23", "status": "presence_unverified", "tier": None,
                       "note": "No lane source has checked 2K23 roster presence for the 481 yet; sourcing lane queue (2K26->2K25->2K24->2K23)."})

        # ---- WrestleMania XIX
        xix_hit = None
        for slot, (tok, aliases) in XIX_HINTS.items():
            if match_keys & set(aliases):
                xix_hit = (slot, tok)
                break
        if ident == "Triple H":
            xix_hit = ("000", "confirmed")
        if xix_hit:
            slot, tok = xix_hit
            if slot == "000":
                models.append({"game": "WrestleMania XIX", "status": "in_repo_confirmed",
                               "tier": "MEDIUM",
                               "label": "slot 000 Triple H",
                               "files": ["western-heart PR #1774: teardown/wmxix/wrestlers/000/ (re-triangulated OBJs, 606v/383f per attire)"],
                               "note": "ONLY confirmed XIX identity (W6 lane)."})
                attires.append({"game": "WrestleMania XIX", "label": "slot 000", "tier": "MEDIUM",
                                "files": ["teardown/wmxix/wrestlers/000/"]})
            else:
                leads.append({"game": "WrestleMania XIX", "type": "texture_name_hint",
                              "ref": f"slot {slot} `{tok}`",
                              "note": "Unconfirmed texture-name hint (W6 lane). Needs Mars's eye on the face contact sheets (PR #1773). NOT counted as a model."})
                models.append({"game": "WrestleMania XIX", "status": "unconfirmed_lead", "tier": None,
                               "label": f"slot {slot} `{tok}` hint",
                               "note": "Texture-name hint only; identity unconfirmed."})
        else:
            models.append({"game": "WrestleMania XIX", "status": "no_lead", "tier": None,
                           "note": "No confirmed slot and no texture-name hint matches this wrestler. 77 slots exist; only slot 000 (Triple H) is confirmed."})

        # ---- No Mercy regular roster (moveset + defs + costumes + model pool)
        nm_hit = None
        for label, aliases in NM_PERSONS.items():
            if match_keys & set(aliases):
                nm_hit = label
                match_log.append(f"#{n} {ident} <-> No Mercy regular '{label}' via {sorted(match_keys & set(aliases))}")
                break
        if nm_hit:
            rec = nm_persons.get(nm_hit, {})
            models.append({"game": "WWF No Mercy", "status": "in_repo",
                           "tier": "MEDIUM",
                           "label": f"regular roster '{nm_hit}'",
                           "moveset": rec.get("label"),
                           "moveset_fid": rec.get("moveset_fid"),
                           "params_fid": rec.get("params_fid"),
                           "wrestler_id4": rec.get("id4"),
                           "appearance_indices": rec.get("appearance_indices"),
                           "def_indices": rec.get("def_indices"),
                           "costume0": rec.get("costume0"),
                           "files": ["western-heart/main:teardown/wwf-no-mercy/misc/wrestler-defs.json",
                                     "western-heart/main:teardown/wwf-no-mercy/caw/default-costumes.json",
                                     "western-heart/main:teardown/wwf-no-mercy/models/manifest.json (3,586 models)"],
                           "note": "Model assembled from the shared AKI part pool (face per face_number + body parts per body_type + attire parts). CAVEAT: repo OBJs/PNGs labeled fid N contain game file N+1 (FILE-TABLE-CATALOGUE.md §3, off-by-one); exact per-wrestler face OBJ needs the face-selection rule (same class of gap as VPW2 body parts)."})
            attires.append({"game": "WWF No Mercy", "label": f"regular roster '{nm_hit}'",
                            "tier": "MEDIUM",
                            "files": ["teardown/wwf-no-mercy/misc/wrestler-defs.json",
                                      "teardown/wwf-no-mercy/caw/default-costumes.json"]})
        elif n <= 25:
            models.append({"game": "WWF No Mercy", "status": "moveset_only_no_model",
                           "tier": None,
                           "moveset_fid": e.get("nm_hidden_fid"),
                           "note": "Hidden-25 slot: moveset + params only; no model/costume in the game for them (multisource index, FETCH-VERIFIED)."})
        else:
            models.append({"game": "WWF No Mercy", "status": "not_in_regular_roster",
                           "tier": None,
                           "note": "Not in the No Mercy regular roster (65 wrestlers in wrestler-defs.json) and not a hidden-25 slot."})

        # ---- VPW2
        if "vpw2_slot" in e:
            slot = e["vpw2_slot"]
            r = by_slot.get(slot, {})
            app = e.get("vpw2_appearance", r.get("appearance_index"))
            costumes = e.get("vpw2_costumes") or ([app + i for i in range(4)] if app is not None else None)
            vrec = {"game": "Virtual Pro Wrestling 2", "status": "in_repo", "tier": "LOW",
                    "label": f"slot {slot} (id4 {e.get('vpw2_id4', r.get('id4'))})",
                    "vpw2_slot": slot, "vpw2_id4": e.get("vpw2_id4", r.get("id4")),
                    "appearance_index": app, "costume_slots": costumes,
                    "moveset_file": e.get("vpw2_moveset_file", r.get("moveset_file_index")),
                    "params_file": e.get("vpw2_params_file", r.get("params_file_index")),
                    "height_cm": e.get("height_cm", r.get("height_cm")),
                    "weight_kg": e.get("weight_kg", r.get("weight_kg")),
                    "files": ["western-heart/muse/jp-sourcing:teardown/virtual-pro-wrestling-2/roster/roster.json",
                              "western-heart/muse/jp-sourcing:teardown/virtual-pro-wrestling-2/roster/costumes.json",
                              "western-heart/muse/jp-sourcing:teardown/virtual-pro-wrestling-2/models/ (2,470 OBJs)"],
                    "m1_moveset": slot in m1_slots,
                    "note": "Low-poly AKI model, kept as an attire. Body assembly: head triple + costume parts; full-body part selection table undocumented (gap)."}
            if ident in h25_by_name:
                h = h25_by_name[ident]
                vrec["head_triple"] = h["models"]
                vrec["note"] = "Head triple (face/neck/head OBJ) verified on disk (vpw2-hidden25-models.json). " + vrec["note"]
            elif 101 <= n <= 132:
                vrec["label"] += " — blank Original template"
                vrec["note"] = "All 32 Originals share appearance 392 + moveset file 838 + params file 837 (blank CAW template). " + vrec["note"]
            else:
                vrec["note"] = "Head-triple OBJ fids not yet resolved per-wrestler for the remainder (same label-match method as the hidden 25 is the follow-up). " + vrec["note"]
            models.append(vrec)
            attires.append({"game": "Virtual Pro Wrestling 2",
                            "label": f"slot {slot}" + (" (blank template)" if 101 <= n <= 132 else ""),
                            "tier": "LOW",
                            "appearance_index": app, "costume_slots": costumes})
        else:
            models.append({"game": "Virtual Pro Wrestling 2", "status": "not_in_game",
                           "tier": None,
                           "note": "Not in VPW2 (no model, no moveset there)."})

        # ---- KoC2
        koc2_present = False
        koc2_how = None
        koc2_versions = []
        if e["section"] == 3:
            koc2_present = True
            koc2_how = "canon-list section 3 entry (KoC2 roster entry by construction)"
            kj = norm_jp(e["title"])
            hit = koc2_names.get(kj)
            if hit:
                koc2_versions = hit["versions"]
        elif n <= 25 and msi_w:
            if msi_w["sources"].get("koc2", {}).get("present") is True:
                koc2_present = True
                koc2_how = "multisource index (PR #111, FETCH-VERIFIED)"
                kj = norm_jp(msi_w["sources"]["koc2"].get("koc2_name", ""))
                hit = koc2_names.get(kj)
                if hit:
                    koc2_versions = hit["versions"]
        else:
            # 26-100: direct JP-name match OR same-person section-3 entry
            kj = norm_jp(e["title"])
            hit = koc2_names.get(kj)
            if hit:
                koc2_present = True
                koc2_how = "direct Japanese-name match in koc2-roster.json"
                koc2_versions = hit["versions"]
            else:
                for k in keys:
                    if k in person_to_s3:
                        koc2_present = True
                        koc2_how = f"same real person as section-3 KoC2 entr{'y' if len(person_to_s3[k])==1 else 'ies'} {person_to_s3[k]}"
                        break
        if koc2_present:
            models.append({"game": "King of Colosseum 2", "status": "present_undecodable",
                           "tier": "UNDECODABLE",
                           "how_matched": koc2_how,
                           "versions": koc2_versions,
                           "files": ["Bannon/main:assets/moves/koc2-roster.json (363 distinct wrestlers)",
                                     "western-heart/muse/koc2:teardown/king-of-colosseum-2/TEARDOWN.md §.mdl (~6,413 .mdl files in KC2FIRE.001)"],
                           "note": "Model exists in the game (.mdl in the ISO archives) but geometry is NOT decoded — vertex/face/bone layout is open (needs a VIF interpreter). Per-wrestler .mdl file mapping is also unmapped. NOT usable as a model today."})
            attires.append({"game": "King of Colosseum 2", "label": "KoC2 model (undecodable)",
                            "tier": "UNDECODABLE", "usable": False,
                            "versions": koc2_versions})
        else:
            models.append({"game": "King of Colosseum 2", "status": "not_in_roster",
                           "tier": None,
                           "note": "No KoC2 roster match (direct JP-name match + same-person section-3 check)."})

        # ---- Tekken (King only in practice)
        models.append({"game": "Tekken 7", "status": "not_applicable", "tier": None,
                       "note": "Tekken models exist only for King (kin GLBs in game-reverse-engineering teardown/tekken7-steam/); King is not a canon-list wrestler."})

        # ---- Other routes (multisource index, hidden 25 only): games where
        # the wrestler appears but no extraction exists and none is queued.
        # These are routes for the follow-up, not pending extractions.
        other_routes = []
        if msi_w:
            _route_names = {"revenge": "WCW/nWo Revenge (N64 1998)",
                            "aew_ff": "AEW Fight Forever",
                            "ecw_hr": "ECW Hardcore Revolution",
                            "smackdown_jbi": "WWF SmackDown! Just Bring It",
                            "road_to_wm": "WWF Road to WrestleMania (GBA)",
                            "firepro": "Fire Pro Wrestling World (Workshop edits)"}
            for g, gname in _route_names.items():
                s = msi_w["sources"].get(g, {})
                if s.get("present") is True:
                    other_routes.append({"game": gname, "status": "present_not_extracted",
                                         "note": (s.get("model", {}) or {}).get("route", "")})

        # ---- Fire-Pro-model references: the MODEL's game models exist, but
        # they are models of the model, not of this character. Recorded as
        # upgrade references only — never as this character's best/attire.
        model_references = []
        if link == "firepro_model":
            for dirname, ent in k22_chars.items():
                disp = k22_display(dirname)
                if disp in K22_STAFF:
                    continue
                aliases = set(K22_ALIASES.get(disp, [disp]))
                if keys & aliases:
                    model_references.append({"game": "WWE 2K22", "model_person": real_source,
                                             "label": disp, "files": ent["mdls"], "cak": ent["cak"]})
                    match_log.append(f"#{n} {ident} (Fire-Pro model of {real_source}) REFERENCE 2K22 {dirname}")
            for label, aliases in NM_PERSONS.items():
                if keys & set(aliases):
                    rec = nm_persons.get(label, {})
                    model_references.append({"game": "WWF No Mercy", "model_person": real_source,
                                             "label": f"regular roster '{label}'",
                                             "moveset_fid": rec.get("moveset_fid"),
                                             "appearance_indices": rec.get("appearance_indices")})
                    match_log.append(f"#{n} {ident} (Fire-Pro model of {real_source}) REFERENCE No Mercy '{label}'")
            for slot, (tok, aliases) in XIX_HINTS.items():
                if keys & set(aliases):
                    model_references.append({"game": "WrestleMania XIX", "model_person": real_source,
                                             "label": f"slot {slot} `{tok}` (unconfirmed texture-name hint)"})
            if model_references:
                notes.append("Fire-Pro-model entry: the documented real-life model is "
                             f"{real_source}. The model's 2K22/No Mercy/XIX models (see "
                             "model_references) are the closest high-quality references for "
                             "the upgrade — they are NOT this character's own models.")

        # ---- best pick (newest first, then highest quality)
        best = None
        best_tier = None
        if k22_hit:
            best = {"game": "WWE 2K22", "tier": "HIGH", "label": k22_hit[1],
                    "reason": "Newest extracted model in hand (2K22, v1.21). Modern high-poly .mdl; beats all older sources."}
            best_tier = "HIGH"
        elif nm_hit:
            best = {"game": "WWF No Mercy", "tier": "MEDIUM", "label": f"regular roster '{nm_hit}'",
                    "reason": "No 2K model in hand; No Mercy regular-roster model (N64 AKI) is the newest usable model."}
            best_tier = "MEDIUM"
        elif "vpw2_slot" in e:
            best = {"game": "Virtual Pro Wrestling 2", "tier": "LOW",
                    "label": f"slot {e['vpw2_slot']}" + (" (blank template)" if 101 <= n <= 132 else ""),
                    "reason": "No newer usable model; VPW2 low-poly is the most recent model in hand."}
            best_tier = "LOW"
        elif koc2_present:
            best = {"game": "King of Colosseum 2", "tier": "UNDECODABLE",
                    "label": "KoC2 model (present but undecodable)",
                    "reason": "No usable model in any source; the KoC2 .mdl exists but geometry is undecodable — upgrade/rebuild target."}
            best_tier = "UNDECODABLE"
        elif pending:
            best = {"game": pending[0]["game"], "tier": "PENDING",
                    "label": f"pending extraction ({', '.join(p['game'] for p in pending)})",
                    "reason": "No model in hand; known present in game(s) whose extraction is pending."}
            best_tier = "PENDING"
        else:
            best = None
            best_tier = "NONE"
        counts[best_tier] += 1

        # same-person group (DIRECT links only): other canon entries that are
        # the same real person (version variants / cross-section duplicates).
        same = set()
        if is_direct:
            for k in keys:
                for m in person_key_map.get(k, []):
                    if m != n:
                        same.add(m)
        # for Fire-Pro-model entries: direct entries of the model person
        model_person_entries = []
        if link == "firepro_model":
            for k in keys:
                for m in person_key_map.get(k, []):
                    if m not in model_person_entries:
                        model_person_entries.append(m)
            model_person_entries.sort()
        entries.append({
            "canon": n,
            "section": e["section"],
            "canon_title": e["title"],
            "identity": ident,
            "real_source": real_source,
            "real_source_link": link,
            "identity_status": status,
            "identity_source": b.get("src"),
            "suggested_canon_name": names.get(n),
            "models": models,
            "attires": attires,
            "best": best,
            "best_tier": best_tier,
            "upgrade_needed": best_tier in ("LOW", "UNDECODABLE"),
            "needs_model": best_tier in ("NONE", "PENDING"),
            "pending": pending,
            "leads": leads,
            "other_routes": other_routes,
            "model_references": model_references,
            "same_person_as": sorted(same),
            "model_person_entries": model_person_entries,
            "notes": notes,
        })

    log("---- identity matches (review!) ----")
    for m in match_log:
        log(m)
    log(f"counts: {counts}")
    out = {"meta": {
        "title": "Bannon model coverage — 481 canon-list wrestlers",
        "date": "2026-11-19",
        "lane": "model-coverage",
        "tiers": {
            "HIGH": "2K22+ modern (.mdl, JSFB-era) or 2K19 YOBJ/GLB — newest, highest quality.",
            "MEDIUM": "WrestleMania XIX GameCube (confirmed slot) or No Mercy N64 regular-roster model.",
            "LOW": "VPW2 low-poly AKI model — kept as an attire; upgrade candidate.",
            "UNDECODABLE": "KoC2 .mdl present in the game but geometry not decoded — not usable today; upgrade/rebuild target.",
            "PENDING": "No model in hand; known present in a game whose extraction is pending (2K26-23/2K20/2K19 batch 2).",
            "NONE": "No model in any source, including no pending extraction."
        },
        "best_rule": "Newest game first, then highest quality within that game. An old low-poly model is NEVER the best if a newer one exists — but it STAYS in the attire list.",
        "counts": counts,
        "sources": [
            "CANONIZATION_LIST.md (481 entries, pull order)",
            "CANON_NAMES_SUGGESTIONS.md v2 (suggested canon names)",
            "bios-numbers birth_data.json + BIRTH_NUMBERS_*.md (real identities)",
            "multisource-index.json (Bannon PR #111, hidden 25)",
            "vpw2-hidden25-models.json (hidden-25 head triples)",
            "VPW2 roster.json (western-heart muse/jp-sourcing, fetched live 2026-11-19)",
            "M1 vpw2_roster.json (98 moveset wrestlers)",
            "bf00/bf01/bf02-listing.json (2K22 CAK listings, library-picks lane)",
            "wrestler-movesets-params.json + wrestler-defs.json + default-costumes.json + models/manifest.json (No Mercy, western-heart main, fetched live 2026-11-19)",
            "koc2-roster.json (Bannon main, 363 distinct)",
            "W4_2K19.md (2K19 staged GLBs) + W6_WMXIX.md (XIX slots/hints)",
            "SOURCING_2K25_2K26.md + LIBRARY_PICKS_SOURCING.md (2K26-23/2K20 status)"
        ]},
        "entries": entries}
    json.dump(out, open("model_coverage.json", "w"), ensure_ascii=False, indent=1)
    open(os.path.join(WORK, "match_review.txt"), "w").write("\n".join(review))
    log("wrote model_coverage.json")

if __name__ == "__main__":
    main()
    build_all()
