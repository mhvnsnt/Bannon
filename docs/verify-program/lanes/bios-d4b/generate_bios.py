#!/usr/bin/env python3
"""D4b bio lane — generate Section B bios (canon #133-307) as JSON.

Inputs (~/workspace/bannon-verify-and-complete/lanes/bios-d4b/):
  parsed_section_b.json — D2 report + canon names, parsed
  birthplaces.json      — Wikipedia infobox birthplaces (100/101)
  identity_map.py       — per-entry persona + grounding lines
Output: canon/bios/section-b/*.json in the bannon-d4b clone + README.md
Numbers are re-verified with lanes/bookchar-numbers/bannon_numbers.py.
"""
import json, re, sys, unicodedata
from pathlib import Path

BASE = Path.home() / "workspace/bannon-verify-and-complete"
LANE = BASE / "lanes/bios-d4b"
OUT = Path.home() / "workspace/bannon-d4b/canon/bios/section-b"
sys.path.insert(0, str(LANE))
sys.path.insert(0, str(BASE / "lanes/bookchar-numbers"))
from identity_map import IDENTITY
from bannon_numbers import life_path, expression, soul_urge, sun_sign

MYSET = [133,134,136,138,139,142,143,144,145,148,149,150,151,152,154,155,156,157,158,159,160,161,163,164,165,166,167,168,169,170,172,173,174,175,177,178,179,180,181,182,183,186,188,189,190,191,192,193,194,195,197,198,199,200,202,203,204,206,207,208,209,210,212,213,214,215,217,218,219,220,221,222,223,224,225,226,227,229,231,232,233,234,235,237,238,239,240,241,242,243,244,245,246,247,248,249,250,251,252,253,254,258,259,260,264,266,267,268,269,270,271,272,273,275,276,277,278,279,280,281,282,284,285,286,287,288,289,290,292,293,298,300,301,302,303,305,306]

# Approved book matches in Section B (BOOK_MATCHES.md primaries) — excluded, they become book characters.
BOOK_MATCHED = [137,140,141,146,147,162,171,176,184,196,201,205,211,216,228,230,236,255,256,257,261,262,263,265,274,283,291,294,295,296,297,299,307]
# Round-2 pending primaries in Section B — excluded, bios wait for Mars's ruling.
ROUND2_PENDING = [135,153,185,187,304]

MONTHS = {m: i + 1 for i, m in enumerate(
    ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"])}

LP_MEANING = {
    1: ("The Leader", "independence, drive, the one who goes first and does not wait for permission."),
    2: ("The Peacemaker", "harmony, patience, the diplomat who wins by holding the room together."),
    3: ("The Performer", "expression, joy, the creative spark that turns a match into a show."),
    4: ("The Builder", "discipline, order, the foundation everything else stands on."),
    5: ("The Freedom Seeker", "change, freedom, refusing to be fenced in by anyone or anything."),
    6: ("The Guardian", "responsibility, protection, the one who holds the home and the family."),
    7: ("The Seeker", "the mind, the search, the truth underneath the surface."),
    8: ("The Powerhouse", "ambition, authority, the builder of empires who plays for keeps."),
    9: ("The Finisher", "completion, wisdom, the humanitarian who finishes what others start."),
    11: ("The Master Intuitive", "vision and inspiration, the channel — a master number, carried, not earned."),
    22: ("The Master Builder", "building big things that last — a master number, the rarest kind of strength."),
    33: ("The Master Teacher", "teaching by being — the rarest master number there is."),
}
EXP_MEANING = {
    1: ("The Leader", "outwardly, a leader: the presence that takes the room the moment he enters it."),
    2: ("The Peacemaker", "outwardly, a diplomat: the one opponents underestimate until the hold is already on."),
    3: ("The Performer", "outwardly, a performer: the show is not an act, it is the weapon."),
    4: ("The Builder", "outwardly, a builder: methodical, exact, and impossible to rush."),
    5: ("The Change Agent", "outwardly, a change agent: versatile, unpredictable, a different fighter every night."),
    6: ("The Guardian", "outwardly, a guardian: the one the locker room leans on when things go wrong."),
    7: ("The Seeker", "outwardly, a thinker: the mind behind the muscle, reading the match three moves ahead."),
    8: ("The Achiever", "outwardly, an achiever: built for the top of the card and comfortable nowhere else."),
    9: ("The Humanitarian", "outwardly, a finisher: the big picture, the long road, the one who completes things."),
    11: ("The Master Intuitive", "outwardly, a visionary: a master number, and the crowd feels it before they understand it."),
    22: ("The Master Builder", "outwardly, a master builder: the rare number of building something permanent."),
    33: ("The Master Teacher", "outwardly, a master teacher: the rarest number, teaching without ever teaching on purpose."),
}
SU_MEANING = {
    1: ("The Leader", "inside, the deepest desire is to stand alone at the top, first, on his own terms."),
    2: ("The Peacemaker", "inside, the deepest desire is harmony — the quiet center underneath the violence."),
    3: ("The Performer", "inside, the deepest desire is to be seen and felt: the performer who needs the lights."),
    4: ("The Builder", "inside, the deepest desire is order: a world that holds together and a craft done right."),
    5: ("The Freedom Seeker", "inside, the deepest desire is freedom: no fences, no script, no leash."),
    6: ("The Guardian", "inside, the deepest desire is to protect: the people he fights for matter more than the fight."),
    7: ("The Seeker", "inside, the deepest desire is truth: the quiet thinker underneath everything else."),
    8: ("The Achiever", "inside, the deepest desire is command: to hold the power and use it well."),
    9: ("The Old Soul", "inside, the deepest desire is the big picture: freedom, wisdom, letting go of the small stuff."),
}
SUN_LINE = {
    "Aries": "the Ram — bold, first to charge, born to start the fight.",
    "Taurus": "the Bull — steady, immovable, the one who does not back up.",
    "Gemini": "the Twins — quick, two-sided, a different fighter every minute.",
    "Cancer": "the Crab — protective, deep-feeling, dangerous when cornered.",
    "Leo": "the Lion — proud, made for the spotlight, born to be watched.",
    "Virgo": "the Virgin — precise, exacting, the technician's sign.",
    "Libra": "the Scales — balance, fairness, the judge of the ring.",
    "Scorpio": "the Scorpion — intense, all or nothing, the sting at the end.",
    "Sagittarius": "the Archer — far-shooting, restless, always aiming past the horizon.",
    "Capricorn": "the Goat — climbing, patient, summit-bound, built for the long road.",
    "Aquarius": "the Water-Bearer — different, forward-looking, playing his own game.",
    "Pisces": "the Fish — deep water, feeling first, the dreamer who hits hard.",
}

METHOD_NOTE = ("Bannon's method (canon/godwithin/numbered_roster.md): Life Path reduces month, day, "
               "year separately, then adds and reduces (masters 11/22/33 kept on the final total); "
               "Expression uses the Pythagorean 1-9 chart, each name part reduced separately; "
               "Soul Urge sums the vowels only. Verified with lanes/bookchar-numbers/bannon_numbers.py.")


def parse_date(s):
    m = re.match(r"([A-Z][a-z]{2}) (\d{1,2}), (\d{4})", s or "")
    if not m:
        return None, s
    return f"{m.group(3)}-{MONTHS[m.group(1)]:02d}-{int(m.group(2)):02d}", s


def parse_death(notes):
    m = re.search(r"Died ([A-Z][a-z]{2} \d{1,2}, \d{4})", notes or "")
    if not m:
        return None, None
    iso, _ = parse_date(m.group(1))
    return iso, m.group(1)


def slugify(name):
    s = name.lower().replace('"', "").replace("'", "")
    s = re.sub(r"[^a-z0-9]+", "-", s).strip("-")
    return re.sub(r"-+", "-", s)


def parse_heading(heading):
    m = re.match(r"^(.*) \((.*?)\) \(KoC2\)$", heading or "")
    if m:
        return m.group(1).strip(), m.group(2).strip()
    return heading, ""


def parse_real_source(e):
    """Return (ring_name, role_note). Birth name comes from the Real name field."""
    src = (e["real_source"] or "").strip()
    role = None
    for suffix, r in [(" — referee", "referee"), (" — ring announcer", "ring announcer"),
                      (" — INFERRED", None), (" (MMA fighter)", "MMA fighter")]:
        if src.endswith(suffix):
            role = r
            src = src[: -len(suffix)].strip()
    m = re.match(r"^(.*?)\s*\((.*)\)$", src)
    if m:
        ring, paren = m.group(1).strip(), m.group(2).strip()
        if paren in ("real name not public",):
            return ring, role
        if paren.endswith("persona") or paren.endswith("variant"):
            return ring, role
        return ring, role
    return src, role


def norm_name(s):
    s = "".join(c for c in unicodedata.normalize("NFKD", s or "")
                if not unicodedata.combining(c))
    return re.sub(r"\b(Jr\.?|Sr\.?|II|III)\b", "", s).strip()


def numbers_paragraph(n, e, lp, ex, su, sun):
    """Compose the numbers paragraph for a full-triple entry."""
    lp_t, lp_r = LP_MEANING[lp]
    ex_t, ex_r = EXP_MEANING[ex]
    su_t, su_r = SU_MEANING[su]
    p = (f"Numerology (Numbered / On-Engine): Life Path {lp}, {lp_t} — {lp_r} "
         f"Expression {ex}, {ex_t} — {ex_r} Soul Urge {su}, {su_t} — {su_r}")
    if sun:
        p += f" Sun in {sun} — {SUN_LINE[sun]} Birth time is unknown, so there is no Moon or Rising sign — the Sun is the whole astrology, and it is real."
    return p


def build_bio(n, e, c, bp):
    ident = IDENTITY[n]
    status = e["status"] or ""
    kind = status.split(" — ")[0]
    name = c["canon_name"]
    jp, romaji = parse_heading(e["heading"])
    ring, role = parse_real_source(e)
    birth_iso, birth_disp = parse_date(e["birth_date"])
    died_iso, died_disp = parse_death(e["notes"])
    birth_name = e["real_name"]
    if birth_name in (None, "", "(real name not public)"):
        birth_name = None

    bio = [ident["persona"]]
    caveats = []
    flags = []
    sources = [e["source"]] if e["source"] else []
    counterpart = None
    numerology = None
    astrology = None
    char_type = "game-only Numbered / On-Engine"

    # --- source-link sentence + counterpart block ---
    if kind in ("Direct", "Fire Pro model", "Version variant", "INFERRED"):
        counterpart = {
            "ring_name": ring or None,
            "birth_name": birth_name,
            "birth_date": birth_iso,
            "birth_date_display": birth_disp if birth_iso else None,
            "birthplace": bp.get(str(n)),
            "died": died_iso,
            "died_display": died_disp,
            "role": role,
        }
        if kind == "Fire Pro model":
            flags.append("model-mapped")
            caveats.append(
                "MODEL-MAPPED (pending Mars's ruling): this is a fictional Spike/Fire Pro character whose "
                "numbers come from its DOCUMENTED real-life model on the Japanese Wikipedia page "
                "'Fire Pro Wrestling appearing wrestlers'. If Mars rejects the model-mapping principle, "
                "this entry flips to NO-SOURCE and the numbers are withdrawn.")
            link = (f"The numbers come from the documented real-life model, {ring} — a Fire Pro "
                    f"model-mapping, flagged pending Mars's ruling (see caveats).")
        elif kind == "INFERRED":
            flags.append("inferred")
            caveats.append(
                "INFERRED link (needs Mars's call): the identity link is inferred from a documented "
                "pattern, NOT directly documented. If Mars rejects it, this entry flips to NO-SOURCE.")
            link = "The identity link is INFERRED from a documented pattern, not directly documented — Mars has the final call."
        elif kind == "Version variant":
            flags.append("version-variant")
            link = "A version variant: the same real person as another canon entry, so the numbers are shared, not recomputed."
        else:
            link = "A direct real-person entry: the numbers come from the real wrestler himself."
        if ident["grounding"]:
            bio.append(ident["grounding"] + " " + link)
        else:
            bio.append(link)
    elif kind == "PARTIAL":
        flags.append("partial")
        char_type = "game-only Numbered / On-Engine (partial numbers)"
        counterpart = {
            "ring_name": ring or None,
            "birth_name": birth_name,
            "birth_date": birth_iso,
            "birth_date_display": birth_disp if birth_iso else None,
            "birthplace": bp.get(str(n)),
            "died": died_iso,
            "died_display": died_disp,
            "role": role,
        }
        caveats.append(
            "PARTIAL numbers: only half the triple is computable — see the numerology block for which "
            "numbers exist and which are pending.")
        if ident["grounding"]:
            bio.append(ident["grounding"])
    else:  # NO-SOURCE
        flags.append("no-source")
        char_type = "game-only, numbers pending (Off-Engine until Mars assigns numbers)"
        caveats.append(
            "NO-SOURCE: no identifiable real person was found for this entry, so there are no numbers "
            "and no sun sign. Numbers are pending Mars's assignment — nothing was invented.")
        bio.append(
            "No real person stands behind this one — the birth-data lane found no identifiable source, "
            "so there are no numbers and no sun sign yet. He runs Off-Engine until Mars assigns numbers, "
            "and nothing has been invented to fill the gap.")

    # --- weak-link flags ---
    if n == 152:
        flags.append("weak-link")
        caveats.append("FLAGGED weak model link: the 'Kasa' prefix in the KoC2 name is unexplained in "
                       "sources; the Kokushimusou-to-Muto link itself is documented (ja.wp redirect).")
    if n == 215:
        flags.append("weak-link")
        caveats.append("FLAGGED weak model link: alias-level link only — 'Haiti (H)' appears as a "
                       "Ranmaru-family alias under Hayabusa in the Fire Pro roster. Same data as #278.")
    if n == 282:
        flags.append("weak-link")
        caveats.append("FLAGGED weak model link: the surname Robhankin matches Fire Pro's Sergei "
                       "Robhankin (mapped to Vovchanchyn), but the first name differs (Rugall vs Sergei). "
                       "If Mars rejects it, flip to NO-SOURCE.")

    # --- numbers ---
    nums = e["numbers"] or ""
    m = re.match(r"\((\d+), (\d+), (\d+)\)", nums)
    sun = None
    ast = e["astrology"] or ""
    sm = re.search(r"Sun in (\w+)", ast)
    if sm:
        sun = sm.group(1)
    if m and birth_iso and birth_name:
        lp, ex, su = map(int, m.groups())
        # Re-verify with the validated script
        y, mo, d = map(int, birth_iso.split("-"))
        assert life_path(mo, d, y) == lp, (n, "LP")
        ex2, _ = expression(norm_name(birth_name))
        assert ex2 == ex, (n, "Exp", ex2, ex)
        su2, _ = soul_urge(norm_name(birth_name))
        assert su2 == su, (n, "SU", su2, su)
        assert sun_sign(mo, d) == sun, (n, "sun")
        numerology = {"life_path": lp, "expression": ex, "soul_urge": su,
                      "status": "computed", "method": METHOD_NOTE}
        astrology = {"sun_sign": sun, "birth_time_known": False,
                     "note": "Sun sign from birth date only. Birth time is unknown, so there is no "
                             "Moon sign, Rising sign, or house data — nothing invented."}
        bio.append(numbers_paragraph(n, e, lp, ex, su, sun))
    elif n == 136:
        # PARTIAL: LP 4 + Leo only
        y, mo, d = map(int, birth_iso.split("-"))
        assert life_path(mo, d, y) == 4
        assert sun_sign(mo, d) == "Leo"
        numerology = {"life_path": 4, "expression": None, "soul_urge": None,
                      "status": "partial",
                      "method": METHOD_NOTE + " Expression and Soul Urge need a real name, which is "
                      "not public for Kuishinbo Kamen — LP only."}
        astrology = {"sun_sign": "Leo", "birth_time_known": False,
                     "note": "Sun sign from birth date only. Birth time is unknown — no Moon/Rising/houses."}
        lp_t, lp_r = LP_MEANING[4]
        bio.append(
            f"Numerology (partial): Life Path 4, {lp_t} — {lp_r} "
            f"Expression and Soul Urge are pending a real name, which has never been made public. "
            f"Sun in Leo — {SUN_LINE['Leo']} Birth time is unknown, so there is no Moon or Rising sign.")
    else:
        numerology = {"life_path": None, "expression": None, "soul_urge": None,
                      "status": "pending",
                      "method": "No numbers — no identifiable real person (NO-SOURCE). Pending Mars's assignment."}
        astrology = None

    # --- D2 note carried verbatim as a caveat (unless empty) ---
    note = (e["notes"] or "").strip()
    if note and note != "None":
        caveats.append("D2 (birth-data lane) note: " + note)
    if not caveats:
        caveats.append("No caveats — direct real-person entry, numbers verified against the D2 report "
                       "with the validated script; no discrepancies flagged by the birth-data lane.")
    if counterpart and not counterpart["birthplace"]:
        caveats.append("Birthplace not recorded: no birth_place in the cited Wikipedia infobox "
                       "(or the source is not Wikipedia) — to be added by a birthplace pass.")
    if n == 214:
        caveats.append("Canon name LIKED by Mars 2026-11-19 — 'about the best one' on the list.")

    doc = {
        "canon_number": n,
        "canon_name": name,
        "canon_name_status": "liked_by_mars" if n == 214 else "suggested",
        "canon_name_source": "CANON_NAMES_SUGGESTIONS.md (v2)",
        "canon_name_why": c["why"],
        "source_game": "King of Colosseum II (KoC2)",
        "source_name_jp": jp,
        "source_name_romaji": romaji,
        "character_type": char_type,
        "suggested_style": ident["style"],
        "real_counterpart": counterpart,
        "source_link": {
            "type": {"Direct": "direct", "Fire Pro model": "fire_pro_model",
                     "Version variant": "version_variant", "INFERRED": "inferred",
                     "PARTIAL": "partial", "NO-SOURCE": "no_source"}[kind],
            "d2_status": status,
            "flags": flags,
        },
        "bio": bio,
        "numerology": numerology,
        "astrology": astrology,
        "sources": sources,
        "caveats": caveats,
    }
    return doc


def main():
    data = json.load(open(LANE / "parsed_section_b.json"))
    d2, canon = data["d2"], data["canon"]
    bp = json.load(open(LANE / "birthplaces.json"))
    OUT.mkdir(parents=True, exist_ok=True)
    docs = {}
    for n in MYSET:
        doc = build_bio(n, d2[str(n)], canon[str(n)], bp)
        docs[n] = doc
        fn = OUT / f"{n:03d}-{slugify(doc['canon_name'])}.json"
        fn.write_text(json.dumps(doc, indent=2, ensure_ascii=False) + "\n")
    print(f"Wrote {len(docs)} bios to {OUT}")
    # counts
    from collections import Counter
    print(Counter(d["source_link"]["type"] for d in docs.values()))
    print("model-mapped:", sum(1 for d in docs.values() if "model-mapped" in d["source_link"]["flags"]))
    print("with birthplace:", sum(1 for d in docs.values()
          if d["real_counterpart"] and d["real_counterpart"]["birthplace"]))
    print("with death date:", sum(1 for d in docs.values()
          if d["real_counterpart"] and d["real_counterpart"]["died"]))
    return docs


if __name__ == "__main__":
    main()
