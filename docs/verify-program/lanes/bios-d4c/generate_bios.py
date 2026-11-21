#!/usr/bin/env python3
"""D4c bio lane — generate Section C bios (canon #308-481) as JSON.

Implements the COORDINATOR COMMON SCHEMA (union of Section A + Section B):
  canon_number, canon_name, canon_name_status, canon_name_source, canon_name_why,
  section, source_game, source_identity, source_name_jp, source_name_romaji,
  source_link, vpw2_slot, vpw2_stable, size,
  book_match, book_match_note, group, character_type, suggested_style,
  real_counterpart, bio, sources, caveats,
  numerology {life_path, expression, soul_urge, soul_urge_display, sun_sign,
              status, method, working, master_part_alternative},
  astrology {sun_sign, birth_time_known, note}.

Inputs (this lane dir):
  parsed_section_c.json — D2c report + canon names, parsed + verified
  birthplaces.json      — Wikidata P19 birthplaces (148/148)
  identity_map.py       — per-entry persona + grounding + style
  l1_computed_numbers.json — L1 landed numbers (PR #134), AUTHORITY for
                             the model-mapped flag + exp_parts + su_raw
Numbers are re-verified with lanes/bookchar-numbers/bannon_numbers.py AND
against the L1 JSON (triples must match both).
Output: out/section-c/<nnn>-<slug>.json (168 files) + out/section-c/README.md
"""
import json
import re
import sys
from pathlib import Path

BASE = Path.home() / "workspace" / "bannon-verify-and-complete"
LANE = BASE / "lanes" / "bios-d4c"
OUT = LANE / "out" / "section-c"
sys.path.insert(0, str(LANE))
sys.path.insert(0, str(BASE / "lanes" / "bookchar-numbers"))
from identity_map import IDENTITY
import bannon_numbers as bn

MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun",
          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]

# Same-person version variants within Section C (type version_variant).
# Base entries: #408 Liger, #393 Hashimoto, #433 Fujinami, #396 Muto,
# #446 AKIRA, #356 Hirata.
VARIANTS = {341, 394, 395, 409, 434, 467, 469, 478}

# Referees (role field): #414/#456 per the D2 note; #319/#320 are the
# well-known All Japan referee father and son.
REFEREES = {319, 320, 414, 456}

# Ring-name overrides where the KoC2 entry has no "= X" part and the ring
# name differs from the birth name.
RING_OVERRIDES = {352: "Arashi", 408: "Jushin Thunder Liger"}

# Romaji overrides: #389's KoC2 entry is a face part (楠田政美), not a
# person — its reading is unverified, so romaji stays null rather than
# borrowing the provisional model's name.
ROMAJI_OVERRIDES = {389: None}

# Romaji for NO-SOURCE entries where the reading is certain (generic labels
# and the Makai numbers). Personal-name NO-SOURCE entries get null — the
# reading is unverified and nothing is invented.
ROMAJI_NOSOURCE = {
    312: "Samurai", 334: "Uchujin", 416: "Shiro Oni", 426: "Karateka",
    462: "Makai 1", 463: "Makai 2", 464: "Makai 4", 465: "Makai 5",
    479: "SHOGUN",
}

# Extra no-source sentences (beyond the generic paragraph) where the D2
# reason identifies something specific.
NOSOURCE_EXTRA = {
    357: ("A real person was identified — Soichi Hiroto, sports therapist and "
          "4-Stance Theory founder — but only his birth year (1961) is public, "
          "so no numbers can be computed."),
    411: ("A kickboxer of this name exists, but he has no public birth date "
          "and no Wikipedia article, and there is no wrestler of this name."),
    479: ("The only known SHOGUN is Shogun Okamoto, whose pro debut in 2012 "
          "postdates KoC2 — so this entry has no 2004-era counterpart."),
}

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

METHOD_NOTE = (
    "Bannon's method (canon/godwithin/numbered_roster.md): LP = reduce month/day/year "
    "separately, add, reduce (masters 11/22/33 kept on final total); Exp = Pythagorean "
    "1-9 chart, sum each name part separately, reduce each, add, reduce; SU = vowels only, "
    "reduce. Computed with the validated D3 script (lanes/bookchar-numbers/bannon_numbers.py); "
    "all 148 Section C triples re-verified 2026-11-19 against the L1 landed data "
    "(canon/birth_data/computed_numbers.json, PR #134). Sun sign from birth date only — "
    "birth time unknown for everyone, so no Moon/Rising and no full natal chart.")

ASTROLOGY_NOTE = "Sun sign from birth date only — birth time unknown, no Moon/Rising"
ASTROLOGY_PENDING = "No sun sign — no birth date (NO-SOURCE). Pending Mars's assignment."

MODEL_CAVEAT = (
    "MODEL-MAPPED (pending Mars's ruling): this is a fictional Spike/Fire Pro character whose "
    "numbers come from its DOCUMENTED real-life model on the Japanese Wikipedia page "
    "'Fire Pro Wrestling appearing wrestlers'. If Mars rejects the model-mapping principle, "
    "this entry flips to NO-SOURCE and the numbers are withdrawn.")
PROVISIONAL_CAVEAT = (
    "PROVISIONAL (pending Mars's confirmation): the link rests on a single KoC2 edit-mode fan "
    "blog (EVERGREEN, Rakuten) identifying the 楠田政美 face part as Katsumi Usuda's face. "
    "If Mars rejects it, this entry flips to NO-SOURCE and the numbers are withdrawn.")
NOSOURCE_CAVEAT = (
    "NO-SOURCE: no identifiable real person was found for this entry, so there are no numbers "
    "and no sun sign. Numbers are pending Mars's assignment — nothing was invented.")


def slugify(name):
    s = name.lower().replace('"', "").replace("'", "").replace(".", "")
    s = re.sub(r"[^a-z0-9]+", "-", s).strip("-")
    return re.sub(r"-+", "-", s)


def reduce_single(n):
    while n > 9:
        n = sum(int(d) for d in str(n))
    return n


def reduce_keep_final(n):
    while n > 9:
        if n in (11, 22, 33):
            return n
        n = sum(int(d) for d in str(n))
    return n


def parse_identity(orig):
    """'JP (KoC2) = Romanized' -> (jp, eq_part or None)."""
    m = re.match(r"^(.*?)\s*\(KoC2\)(?:\s*=\s*(.+))?$", orig.strip())
    if not m:
        return orig.strip(), None
    return m.group(1).strip(), (m.group(2).strip() if m.group(2) else None)


def strip_paren(s):
    return re.sub(r"\s*\([^)]*\)\s*$", "", s).strip()


def parse_death(notes):
    m = re.search(r"Died (~?)([A-Z][a-z]{2}) (\d{1,2}), (\d{4})", notes or "")
    if not m:
        return None, None
    approx = bool(m.group(1))
    mon = MONTHS.index(m.group(2)) + 1
    iso = f"{m.group(4)}-{mon:02d}-{int(m.group(3)):02d}"
    disp = f"{'c. ' if approx else ''}{m.group(2)} {int(m.group(3))}, {m.group(4)}"
    if approx:
        disp += " (approximate)"
    return iso, disp


def part_chain(exp_parts):
    """Master pass-through chains, A's style: 'Part' raw -> raw->M->red (or
    'Part' raw -> raw->red when raw itself is the master). Returns list."""
    chains = []
    for part, raw, red in exp_parts:
        if raw in (11, 22, 33):
            chains.append(f"'{part}' {raw} -> {raw}->{red}")
        else:
            step = sum(int(d) for d in str(raw))
            if step in (11, 22, 33):
                chains.append(f"'{part}' {raw} -> {raw}->{step}->{red}")
    return chains


def build_working(birth_iso, exp_parts, su_raw, su_disp, lp, exp, su):
    y, mo, d = (int(x) for x in birth_iso.split("-"))
    lp_w = (f"{mo}->{reduce_single(mo)} + {d}->{reduce_single(d)} + "
            f"{y}->{reduce_single(y)} = "
            f"{reduce_single(mo) + reduce_single(d) + reduce_single(y)} -> {lp}")
    parts = ", ".join(f"{p.upper()} {raw}->{red}" for p, raw, red in exp_parts)
    exp_sum = sum(red for _, _, red in exp_parts)
    exp_w = f"{parts} = {exp_sum} -> {exp}"
    su_w = f"vowels sum {su_raw} -> {su_disp}"
    return {"life_path": lp_w, "expression": exp_w, "soul_urge": su_w}


def numbers_paragraph(lp, ex, su, sun, mpa):
    lp_t, lp_r = LP_MEANING[lp]
    ex_t, ex_r = EXP_MEANING[ex]
    su_t, su_r = SU_MEANING[su]
    p = (f"Numerology (Numbered / On-Engine): Life Path {lp}, {lp_t} — {lp_r} "
         f"Expression {ex}, {ex_t} — {ex_r} Soul Urge {su}, {su_t} — {su_r}")
    p += f" Sun in {sun} — {SUN_LINE[sun]} Birth time is unknown, so there is no Moon or Rising sign — the Sun is the whole astrology, and it is real."
    if mpa:
        if mpa["exp_if_mars_keeps_part_master"] != mpa["standard_exp"]:
            p += (f" One name part passes through a master number ({mpa['part_chain']}) — "
                  f"Mars-call territory: if Mars makes the same keep-the-master call he made "
                  f"for Guido, the Expression becomes {mpa['exp_if_mars_keeps_part_master']} "
                  f"instead of {mpa['standard_exp']}. The standard-method value is what is stored.")
        else:
            p += (f" One name part passes through a master number ({mpa['part_chain']}) — "
                  f"Mars-call territory, but the Expression stays {mpa['standard_exp']} either way. "
                  f"The standard-method value is what is stored.")
    return p


def build_bio(n, d, l1, bp):
    ident = IDENTITY[n]
    name = d["canon_names"][str(n)]
    why = d["canon_why"][str(n)]
    v = d["verified"].get(str(n))
    ns = d["nosource"].get(str(n))
    l1e = l1[str(n)]
    l1_status = l1e["status"]

    orig = (v or ns)["original_identity"]
    jp, eq = parse_identity(orig)

    # --- source_link type (L1 is the authority for the model flag) ---
    flags = []
    if l1_status == "fire_pro_model":
        link_type = "fire_pro_model"
        flags.append("model-mapped")
        d2_status = "Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model (L1 status: fire_pro_model)"
    elif l1_status == "provisional":
        link_type = "provisional"
        flags.append("provisional")
        d2_status = "PROVISIONAL — single-source face-part link; numbers computed pending Mars's confirmation (L1 status: provisional)"
    elif l1_status == "no_source":
        link_type = "no_source"
        flags.append("no-source")
        d2_status = "NO-SOURCE — no identifiable real person; numbers pending Mars's assignment (L1 status: no_source)"
    elif n in VARIANTS:
        link_type = "version_variant"
        flags.append("version-variant")
        d2_status = "Version variant — same real person as another canon entry; numbers shared, not recomputed (L1 status: verified)"
    else:
        link_type = "direct"
        d2_status = "Direct — real-person entry; numbers from the real wrestler (L1 status: verified)"

    # --- romaji ---
    if n in ROMAJI_OVERRIDES:
        romaji = ROMAJI_OVERRIDES[n]
    elif eq and not eq.startswith("("):
        romaji = strip_paren(eq)
    elif v:
        romaji = RING_OVERRIDES.get(n, v["real_name"])
    else:
        romaji = ROMAJI_NOSOURCE.get(n)

    # --- canon name status ---
    if n in (462, 463, 464, 465):
        name_status = "liked by Mars — keep 'the' (the four demons are a set)"
    else:
        name_status = "v2 suggestion — pending Mars's approval"

    bio = [ident["persona"]]
    caveats = []
    sources = []
    counterpart = None
    numerology = None
    astrology = None

    if v:
        group = "Numbered / On-Engine"
        char_type = "game-only Numbered / On-Engine"
        sources = [v["source_url"]] if v.get("source_url") else []
        # ring name
        if eq and not eq.startswith("("):
            ring = strip_paren(eq)
        else:
            ring = RING_OVERRIDES.get(n, v["real_name"])
        if n == 389:
            ring = None  # face part, not a ring name
        y, mo, dd = (int(x) for x in v["birth_date"].split("-"))
        died_iso, died_disp = parse_death(v["notes"])
        counterpart = {
            "ring_name": ring,
            "birth_name": v["real_name"],
            "birth_date": v["birth_date"],
            "birth_date_display": f"{MONTHS[mo - 1]} {dd}, {y}",
            "birthplace": bp.get(str(n)),
            "died": died_iso,
            "died_display": died_disp,
            "role": "referee" if n in REFEREES else None,
        }
        # --- grounding paragraph + link sentence ---
        if link_type == "fire_pro_model":
            link = (f"The numbers come from the documented real-life model, {ring} — a Fire Pro "
                    f"model-mapping, flagged pending Mars's ruling (see caveats).")
            caveats.append(MODEL_CAVEAT)
        elif link_type == "provisional":
            link = ("The identity link is PROVISIONAL — it rests on a single fan blog identifying "
                    "a KoC2 edit-mode face part, not a roster wrestler. If Mars rejects it, this "
                    "entry flips to NO-SOURCE (see caveats).")
            caveats.append(PROVISIONAL_CAVEAT)
            sources.append("https://plaza.rakuten.co.jp/evergreeeen/14002/")
        elif link_type == "version_variant":
            link = ("A version variant: the same real person as another canon entry, so the "
                    "numbers are shared, not recomputed.")
        else:
            link = "A direct real-person entry: the numbers come from the real wrestler himself."
        para2 = ident["grounding"] + " " + link
        if n == 328:
            para2 += (" Name flag: 'Zenith' collides with the uncertain filler book character "
                      "Zenith — Mars may want to rename one of them; not fixed unilaterally here.")
        bio.append(para2)

        # --- numbers: verify against BOTH the D3 engine and L1 ---
        r = bn.compute(v["real_name"], mo, dd, y)
        assert (r["LP"], r["Exp"], r["SU"], r["sun"]) == (v["lp"], v["exp"], v["su"], v["sun"]), (n, "D3")
        assert (l1e["lp"], l1e["exp"], l1e["su"], l1e["sun"]) == (v["lp"], v["exp"], v["su"], v["sun"]), (n, "L1")
        assert l1e["su_raw"] == r["su_raw"], (n, "su_raw")
        assert [list(p) for p in r["exp_parts"]] == l1e["exp_parts"], (n, "exp_parts")
        exp_parts = l1e["exp_parts"]
        chains = part_chain(exp_parts)
        alt = l1e.get("alt_exp_keep_master")
        mpa = None
        if alt is not None:
            assert chains, (n, "alt_exp without master chain")
            mpa = {
                "part_chain": "; ".join(chains),
                "standard_exp": v["exp"],
                "exp_if_mars_keeps_part_master": alt,
            }
            if alt != v["exp"]:
                caveats.append(
                    f"MASTER-PART: {mpa['part_chain']} — standard-method Exp {v['exp']}; if Mars "
                    f"keeps the part-master(s) (the Guido call), Exp becomes {alt}. Mars's call, not assumed.")
            else:
                caveats.append(
                    f"MASTER-PART: {mpa['part_chain']} — standard-method Exp {v['exp']}; keeping the "
                    f"part-master(s) (the Guido call) leaves Exp at {alt}. Mars's call, not assumed.")
        numerology = {
            "life_path": v["lp"],
            "expression": v["exp"],
            "soul_urge": v["su"],
            "soul_urge_display": l1e["su_disp"],
            "sun_sign": v["sun"],
            "status": "computed",
            "method": METHOD_NOTE,
            "working": build_working(v["birth_date"], exp_parts, l1e["su_raw"],
                                     l1e["su_disp"], v["lp"], v["exp"], v["su"]),
            "master_part_alternative": mpa,
        }
        astrology = {"sun_sign": v["sun"], "birth_time_known": False, "note": ASTROLOGY_NOTE}
        bio.append(numbers_paragraph(v["lp"], v["exp"], v["su"], v["sun"], mpa))

        # --- D2 note verbatim + L1 flags that add info ---
        note = (v["notes"] or "").strip()
        if note:
            caveats.append("D2 (birth-data lane) note: " + note)
        for f in l1e.get("flags", []):
            if f.startswith(("FIRE-PRO-MODEL", "MASTER-PART", "PROVISIONAL", "NO-SOURCE")):
                continue  # covered by the standard caveats above
            # skip L1 master flags the D2 note already states in its own words
            m = re.match(r"LP is master (\d+)$", f)
            if m and f"Life Path is a master number ({m.group(1)})" in note:
                continue
            m = re.match(r"Exp is master (\d+)$", f)
            if m and f"Expression is a master number ({m.group(1)})" in note:
                continue
            m = re.match(r"SU passes through master (\d+) \(raw (\d+)\)$", f)
            if m and "SU passes through master" in note and f"raw {m.group(2)}" in note:
                continue
            caveats.append("L1: " + f)
    else:
        group = "Unnumbered / numbers-pending"
        char_type = "game-only, numbers pending (Off-Engine until Mars assigns numbers)"
        caveats.append(NOSOURCE_CAVEAT)
        para2 = ("No real person stands behind this one — the birth-data lane found no identifiable "
                 "source, so there are no numbers and no sun sign yet. He runs Off-Engine until Mars "
                 "assigns numbers, and nothing has been invented to fill the gap.")
        if n in NOSOURCE_EXTRA:
            para2 += " " + NOSOURCE_EXTRA[n]
        if n in (462, 463, 464, 465):
            para2 += (" One of the four Makai Club demons in this section — The First, Second, Fourth "
                      "and Fifth Demon. There is no Third Demon.")
        bio.append(para2)
        numerology = {
            "life_path": None, "expression": None, "soul_urge": None,
            "soul_urge_display": None, "sun_sign": None, "status": "pending",
            "method": "No numbers — no identifiable real person (NO-SOURCE). Pending Mars's assignment.",
            "working": None, "master_part_alternative": None,
        }
        astrology = {"sun_sign": None, "birth_time_known": False, "note": ASTROLOGY_PENDING}
        reason = ns["reason"]
        caveats.append("D2 (birth-data lane) note: " + reason)

    # --- special flags ---
    if n == 328:
        caveats.append(
            "NAME COLLISION: 'Zenith' collides with the uncertain filler book character Zenith. "
            "Mars may want to rename one of them — not fixed unilaterally here.")
    if n == 480:
        caveats.append(
            "IDENTITY NOTE: the KoC2 name ＷＡＫＡゆきぐに reads feminine, but the documented model "
            "is TAKA Michinoku (Takao Yoshida) — MALE, verified. The Fire Pro X in-game birthday "
            "(Nov 13, 1974) is fictional; the real Oct 26, 1973 is used.")
    if n in (462, 463, 464, 465):
        caveats.append(
            "Mars likes this name WITH 'the' — the four demons are a set (First, Second, Fourth, "
            "Fifth; there is no Third Demon).")

    doc = {
        "canon_number": n,
        "canon_name": name,
        "canon_name_status": name_status,
        "canon_name_source": "CANON_NAMES_SUGGESTIONS.md (v2)",
        "canon_name_why": why,
        "section": "C",
        "source_game": "KoC2",
        "source_identity": orig,
        "source_name_jp": jp,
        "source_name_romaji": romaji,
        "source_link": {
            "type": link_type,
            "status": l1_status,
            "d2_status": d2_status,
            "flags": flags,
        },
        "vpw2_slot": None,
        "vpw2_stable": None,
        "size": None,
        "book_match": None,
        "book_match_note": "No book match — keeps the v2 suggested canon name as fallback.",
        "group": group,
        "character_type": char_type,
        "suggested_style": ident["style"],
        "real_counterpart": counterpart,
        "bio": bio,
        "numerology": numerology,
        "astrology": astrology,
        "sources": sources,
        "caveats": caveats,
    }
    return doc


def main():
    d = json.load(open(LANE / "parsed_section_c.json"))
    l1 = json.load(open(LANE / "l1_computed_numbers.json"))
    bp = json.load(open(LANE / "birthplaces.json"))
    OUT.mkdir(parents=True, exist_ok=True)
    docs = {}
    for n in d["bio_set"]:
        doc = build_bio(n, d, l1, bp)
        docs[n] = doc
        fn = OUT / f"{n:03d}-{slugify(doc['canon_name'])}.json"
        fn.write_text(json.dumps(doc, indent=2, ensure_ascii=False) + "\n")
    print(f"Wrote {len(docs)} bios to {OUT}")
    from collections import Counter
    print("source_link types:", Counter(x["source_link"]["type"] for x in docs.values()))
    print("model-mapped:", sum(1 for x in docs.values() if "model-mapped" in x["source_link"]["flags"]))
    print("master-part alt:", sum(1 for x in docs.values()
          if x["numerology"]["master_part_alternative"]))
    print("alt changes Exp:", sum(1 for x in docs.values()
          if x["numerology"]["master_part_alternative"]
          and x["numerology"]["master_part_alternative"]["exp_if_mars_keeps_part_master"]
          != x["numerology"]["master_part_alternative"]["standard_exp"]))
    print("with birthplace:", sum(1 for x in docs.values()
          if x["real_counterpart"] and x["real_counterpart"]["birthplace"]))
    print("with death date:", sum(1 for x in docs.values()
          if x["real_counterpart"] and x["real_counterpart"]["died"]))
    return docs


if __name__ == "__main__":
    main()
