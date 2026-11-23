#!/usr/bin/env python3
"""Build the wave-1 2K26 full model audit (master table + JSON mapping).

Inputs: inventory.json (936 charIds), coverage.json (STOCK verdicts),
mapping_481.json (canon list), book_persons.json (168 book persons),
model_sources.json (219 wired characters), moveset_2k26_index.json (verified
moveset assignments), moveset26_roster-2k26.json (673 moveset files),
inventory_analysis.json, catalog_analysis.json.

Outputs: output/audit_w1.json (one entry per charId + persona groups +
summary counts) and a printed summary.

RULES (Mars's orders):
- Canon names are MARS'S CALL ONLY: this audit PROPOSES working labels and
  proposed Bannon numbers; it assigns NO canon names.
- Every unnamed person-slot gets USED: a proposed number + a moveset source.
- No invented numerology/astrology values: the treatment block records the
  status and the method (computed at naming from the approved canon name).
"""
import json, re
from collections import Counter, defaultdict

W = "/home/hatch/workspace/bannon-2k26-model-audit"

def norm(s):
    return re.sub(r"[^a-z0-9]", "", (s or "").lower())

inv = json.load(open(f"{W}/inputs/inventory.json"))
items = inv["inventory"]
pg = inv["persona_groups"]
cov = json.load(open(f"{W}/inputs/coverage.json"))["results"]
map481 = json.load(open(f"{W}/inputs/mapping_481.json"))
book = json.load(open(f"{W}/inputs/book_persons.json"))["persons"]
ms = json.load(open(f"{W}/inputs/model_sources.json"))["characters"]
roster26 = json.load(open(f"{W}/inputs/moveset26_roster-2k26.json"))
ia = json.load(open(f"{W}/output/inventory_analysis.json"))
ca = json.load(open(f"{W}/output/catalog_analysis.json"))
midx = json.load(open(f"{W}/inputs/moveset_2k26_index.json"))

# ---- indexes ----
# coverage inverted: charId -> coverage entry
cov_by_charid = {}
cov_extra = {}  # charIds with >1 coverage entry (1343: Benoit AND Jericho)
for person, v in cov.items():
    for c in v.get("char_ids", []):
        entry = {"person": person, "status": v["status"],
                 "book_chars": v.get("book_chars", []),
                 "canon_nums": v.get("canon_nums", []),
                 "note": v.get("note", "")}
        if c in cov_by_charid:
            cov_extra.setdefault(c, []).append(entry)
        else:
            cov_by_charid[c] = entry
# mapping_481 by normalized identity
m481_by_ident = {}
for e in map481:
    m481_by_ident[norm(e.get("identity", ""))] = e
    # also by canon name
    m481_by_ident.setdefault(norm(e.get("canon_name", "")), e)
# model_sources by normalized key + by glb slug
ms_by_key = {}
ms_by_slug = defaultdict(list)
for c in ms:
    ms_by_key[norm(c["key"])] = c
    for s in c.get("model_sources", []):
        glb = s.get("glb", "")
        m = re.search(r"/([^/]+)/[^/]+\.glb$", glb)
        if m:
            ms_by_slug[norm(m.group(1))].append((c, s))
        m2 = re.search(r"assets/models/2k26/([^/]+)/", glb)
        if m2:
            ms_by_slug[norm(m2.group(1))].append((c, s))
# moveset roster by charId
ms26_by_charid = {}
for w in roster26.get("wrestlers", []):
    ms26_by_charid[w["char_id"]] = w
# verified moveset index: find the charId assignments
midx_chars = {}
def walk_idx(o):
    if isinstance(o, dict):
        for k, v in o.items():
            if isinstance(v, dict) and "charId" in v:
                midx_chars[v["charId"]] = {"bannon_key": k, **v}
            elif isinstance(v, dict) and "char_id" in v:
                midx_chars[v["char_id"]] = {"bannon_key": k, **v}
            else:
                walk_idx(v)
    elif isinstance(o, list):
        for v in o:
            walk_idx(v)
walk_idx(midx)
# bf01 Characters/ .mcd paths by charId prefix
bf01_char_mcds = defaultdict(list)
for n in ca["bf01_mcd_outside_arena_props"]:
    m = re.match(r"Characters/(\d+)_", n)
    if m:
        bf01_char_mcds[int(m.group(1))].append(n)
# persona group lookup: charId -> group name + members
pg_of = {}
for g, ids in pg.items():
    for i in ids:
        pg_of[i] = g

# ---- categories (from inventory_analysis) ----
cat_of = {}
for c, members in ia["named_by_category"].items():
    for m in members:
        cat_of[m[0]] = c

def category_of(cid, v):
    # Tag-team/stable ranges override name-based categories: the 6000s/10000s
    # entries are faction records, not people (their names don't say so).
    if 6000 <= cid <= 6999 or 10000 <= cid <= 10999:
        return "tag_team_entry"
    if cid in cat_of:
        return cat_of[cid]
    if 3000 <= cid <= 3199:
        return "unnamed_caw_template"
    if 65528 <= cid <= 65534:
        return "unnamed_system_slot"
    if 2100 <= cid <= 2199:
        return "unnamed_intro_record"
    if 2000 <= cid <= 2299:
        return "unnamed_2000s_block"
    return "unnamed"

def wired_match(cid, v):
    """Match a charId to wired Bannon characters. Returns list of matches."""
    out = []
    name = v.get("name") or ""
    slug = v.get("slug") or ""
    for cand in (name, slug):
        n = norm(cand)
        if not n:
            continue
        if n in ms_by_key:
            c = ms_by_key[n]
            if c["key"] not in [x["bannon_key"] for x in out]:
                games = sorted({s.get("game") for s in c.get("model_sources", [])})
                stock = "WWE 2K26" in games
                out.append({"bannon_key": c["key"], "canon_name": c.get("canon_name"),
                            "via": "key", "games": games, "has_stock_2k26": stock,
                            "default_model": c.get("default_model")})
        if n in ms_by_slug:
            for c, s in ms_by_slug[n]:
                if c["key"] not in [x["bannon_key"] for x in out]:
                    games = sorted({x.get("game") for x in c.get("model_sources", [])})
                    out.append({"bannon_key": c["key"], "canon_name": c.get("canon_name"),
                                "via": "glb_slug", "games": games,
                                "has_stock_2k26": "WWE 2K26" in games,
                                "default_model": c.get("default_model")})
    return out

# ---- persona leaders: the member with a full slug+name, else lowest charId ----
def persona_leader(g):
    members = pg[g]
    full = [i for i in members
            if items.get(str(i), {}).get("slug") and items.get(str(i), {}).get("name")
            and "short name only" not in (items[str(i)].get("name") or "")]
    if full:
        return min(full)
    return min(members)

# ---- build entries ----
entries = {}
for k, v in items.items():
    cid = int(k)
    cat = category_of(cid, v)
    name = v.get("name")
    slug = v.get("slug")
    short_only = bool(name and "short name only" in name)
    group = pg_of.get(cid)
    leader = persona_leader(group) if group else None
    cov_e = cov_by_charid.get(cid)
    m481 = m481_by_ident.get(norm(name)) if name and not short_only else None
    wired = wired_match(cid, v)
    ms26 = ms26_by_charid.get(cid)
    midx_e = midx_chars.get(cid)
    model = v.get("model")
    model_status = ("IN-HAND" if model == "IN-HAND" else
                    "IN-CATALOGUED-CAK" if (model or "").startswith("IN-CATALOGUED") else
                    "TIER-4" if model == "NOT-IN-CATALOGUED-CAKS" else "UNKNOWN")
    entries[cid] = {
        "char_id": cid,
        "name": name,
        "slug": slug,
        "short_name_only": short_only,
        "category": cat,
        "persona_group": group,
        "persona_leader": leader,
        "is_persona_leader": (group is not None and leader == cid),
        "model_status": model_status,
        "model_files_in_hand": v.get("model_files", 0),
        "bf01_mcd_paths": sorted(bf01_char_mcds.get(cid, [])),
        "has_moveset": bool(v.get("has_moveset")),
        "moveset_file": ms26.get("file") if ms26 else None,
        "moveset_slots_assigned": ms26.get("slots_assigned") if ms26 else None,
        "moveset_curated_109_filled": ms26.get("curated_109_filled") if ms26 else None,
        "verified_moveset_bannon_key": midx_e.get("bannon_key") if midx_e else None,
        "has_titantron": bool(v.get("has_titantron")),
        "titantron_slugs": v.get("titantron_slugs") or [],
        "titantron_years": v.get("years") or [],
        "in_myGM": bool(v.get("in_myGM")),
        "in_profiles": bool(v.get("in_profiles")),
        "coverage": cov_e,
        "coverage_extra": cov_extra.get(cid) or None,
        "canon_481": ({"canon": m481["canon"], "canon_name": m481["canon_name"],
                       "identity": m481["identity"], "best_tier": m481.get("best_tier")}
                      if m481 else None),
        "wired": wired,
        "wired_in_bannon": bool(wired),
    }

# ---- hand overrides (Mars-confirmed; the automated grouping misses these) ----
# Persona overrides: charId -> (group name, leader charId). The inventory's
# persona groups only catch name-similar personas, so era-suffixed personas
# ("Triple H Wm30") and renamed personas (Mankind = Mangle) slip through.
PERSONA_OVERRIDES = {
    1113: ("triple h", 102),    # "Triple H Wm30" — era persona of Triple H
    246: ("cactus jack", 245),  # Mankind = Mangle = Jack Slade in a mask
    864: ("bray wyatt", 398),   # The Fiend = Bray Wyatt in a mask
    626: ("finn balor", 576),   # The Demon = Finn Balor's Demon King persona
    334: ("scott hall", 396),   # Razor Ramon = Scott Hall
    1303: ("rock", 100),        # Rocky Maivia = The Rock's debut gimmick
    314: ("syxx", 459),         # X-Pac = Syxx (Sean Waltman)
    210: ("undertaker", 103),   # Undertaker Big Evil = Undertaker (American Badass era)
    269: ("triple h", 102),     # Jean Paul Levesque = Triple H (WCW name)
    958: ("hulk hogan", 109),   # Hulk Hogan Nwo = nWo Hogan attire of Hulk Hogan 02
    1499: ("roddy piper", 159), # Roddy Piper 98 = era attire of Rowdy Roddy Piper
    # NOT merged: 969 "Piper (short name only)" — could be Roddy Piper OR
    # Piper Niven; SDB name join decides. Do not merge on first name alone.
}
for cid, (gname, leader) in PERSONA_OVERRIDES.items():
    e = entries[cid]
    e["persona_group"] = gname
    e["persona_leader"] = leader
    e["is_persona_leader"] = False
    # the leader joins the group too (synthetic groups have no inventory entry)
    le = entries[leader]
    le["persona_group"] = gname
    le["persona_leader"] = leader
    le["is_persona_leader"] = True

# Canon overrides: charId -> {bio_basis, note}. Mars-confirmed canon names
# and corrections that no automated source carries (stale pre-split coverage,
# canon names with no model_sources key yet).
CANON_OVERRIDES = {
    145: {"bio_basis": "Canon character (Mars-approved): Hall Nighter",
          "note": "Mars-confirmed canon name; no HALL_NIGHTER key in model_sources yet and not in coverage STOCK — override added by the audit."},
    247: {"bio_basis": "Canon character (Mars-approved): Guy Hate",
          "note": "Mars-confirmed canon name (Dude Love = Guy Hate); own character, not a Foley attire."},
    1347: {"bio_basis": "Own character — split from The Titan (Crevice) per Mars 2026-11-21; canon name TBD (Mars's call)",
           "note": "Coverage's 'Titan' mapping is pre-split and stale — Abyss is his own character now."},
    419: {"bio_basis": "Own character — split from The Titan (Crevice) per Mars 2026-11-21; canon name TBD (Mars's call)",
          "note": "Coverage's 'Titan' mapping is pre-split and stale — Khali is his own character now."},
    144: {"bio_basis": "Mick Foley the man — the performer behind Cactus Jack (245, Jack Slade) and Mankind (246, Mangle)",
          "note": "Coverage maps Foley to 'Jack Slade' but Jack Slade is Cactus Jack (245); Foley-the-man's own canon name is Mars's call."},
    337: {"bio_basis": "Canon character (Mars-approved): Mammoth",
          "note": "Coverage STOCK entry carries no book character; Mars-confirmed canon name is Mammoth."},
}
for cid, o in CANON_OVERRIDES.items():
    entries[cid]["canon_override"] = o

# ---- proposed use + numbering ----
# Number sequence for NEW person-characters starts at 482 (after the 481 canon list).
next_num = 482
def assign_number(e):
    global next_num
    n = next_num
    next_num += 1
    return n

for cid in sorted(entries):
    e = entries[cid]
    cat = e["category"]
    name = e["name"]
    group = e["persona_group"]
    cov_e = e["coverage"]
    # default treatment fields
    e["identity_status"] = ("NAMED" if name and not e["short_name_only"] else
                            "FIRST_NAME_ONLY" if e["short_name_only"] else
                            "UNNAMED")
    e["proposed_bannon_number"] = None
    e["proposed_use"] = None
    e["proposed_working_label"] = name or f"2K26-{cid}"
    e["treatment"] = {}
    if cat == "tag_team_entry":
        e["proposed_use"] = "FACTION_RECORD"
        e["treatment"] = {"note": "Faction/stable record, not a person. Maps to faction data, not a character."}
    elif cat in ("intro_record", "unnamed_intro_record"):
        e["proposed_use"] = "ENTRANCE_RECORD"
        e["treatment"] = {"note": "Intro/entrance record, not a person. Entrance data for the named wrestler."}
    elif cat == "non_person_taunt":
        e["proposed_use"] = "NON_PERSON"
        e["treatment"] = {"note": "A taunt stored as a character-table slot. Not a character."}
    elif cat == "unnamed_caw_template":
        e["proposed_use"] = "CAS_TEMPLATE"
        e["treatment"] = {"note": "CAW/MyRISE template slot with a full moveset. Build material for the 112 CAS-fallback program, not a character."}
    elif cat == "unnamed_system_slot":
        e["proposed_use"] = "SYSTEM_SLOT"
        e["treatment"] = {"note": "System-adjacent slot near the 65535 sentinel. Purpose unknown — wave-2 investigation."}
    elif cat == "referee":
        e["proposed_use"] = "REFEREE"
        e["proposed_bannon_number"] = assign_number(e)
        e["treatment"] = {
            "bio_basis": "Real referee" + (" (named)" if name else ""),
            "numerology": "computed at naming from approved canon name",
            "astrology": "computed at naming from approved canon name",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "official archetype (basic strikes/grapples) — no 2K26 moveset record"),
            "entrance": "referee entrance (no titantron)" if not e["has_titantron"] else "has titantron",
        }
    elif cat in ("announcer", "staff_ring", "gm_staff"):
        e["proposed_use"] = "BACKGROUND_STAFF"
        e["proposed_bannon_number"] = assign_number(e)
        e["treatment"] = {
            "bio_basis": "Real backstage/staff person",
            "numerology": "computed at naming from approved canon name",
            "astrology": "computed at naming from approved canon name",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "staff archetype (basic moves) — no 2K26 moveset record"),
            "entrance": "backstage/non-wrestler (no titantron)" if not e["has_titantron"] else "has titantron",
        }
    elif group and not e["is_persona_leader"]:
        e["proposed_use"] = "PERSONA_ATTIRE"
        e["treatment"] = {
            "note": f"Persona/era variant of charId {e['persona_leader']} — wires as an attire of the same Bannon character, not a new character.",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "leader moveset charId %d" % e["persona_leader"]),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron",
        }
    elif e.get("canon_override"):
        o = e["canon_override"]
        e["proposed_use"] = "CANON_CHARACTER"
        e["treatment"] = {
            "bio_basis": o["bio_basis"],
            "numerology": "existing (book canon) or computed at naming",
            "astrology": "existing (book canon) or computed at naming",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "moveset program (no 2K26 moveset record)"),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
            "note": o["note"],
        }
    elif e["wired"] and any(w.get("canon_name") for w in e["wired"]):
        # Already a Bannon character with a Mars-approved canon name (e.g.
        # CM Punk -> The Saint). The stock model upgrades the current model.
        wired = e["wired"]
        canon_names = sorted({w["canon_name"] for w in wired if w.get("canon_name")})
        e["proposed_use"] = "CANON_CHARACTER"
        e["treatment"] = {
            "bio_basis": "Canon character (Mars-approved): " + ", ".join(canon_names),
            "numerology": "existing (book canon) or computed at naming",
            "astrology": "existing (book canon) or computed at naming",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "moveset program (no 2K26 moveset record)"),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
            "note": "Already wired in Bannon (bannon_key %s); the 2K26 stock model is an upgrade path when Tier 4 lands." % wired[0]["bannon_key"],
        }
    elif e["wired"]:
        wired = e["wired"]
        e["proposed_use"] = "EXISTING_CHARACTER"
        e["treatment"] = {
            "bio_basis": "Already a Bannon character under key %s (no canon name assigned yet — Mars's call)" % wired[0]["bannon_key"],
            "numerology": "computed at naming from approved canon name",
            "astrology": "computed at naming from approved canon name",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "moveset program (no 2K26 moveset record)"),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
            "note": "Already wired in Bannon; the 2K26 stock model is an upgrade path when Tier 4 lands.",
        }
    elif cov_e and cov_e["status"] == "STOCK":
        e["proposed_use"] = "CANON_CHARACTER"
        e["treatment"] = {
            "bio_basis": "Book character: " + ", ".join(cov_e["book_chars"]),
            "numerology": "existing (book canon) or computed at naming",
            "astrology": "existing (book canon) or computed at naming",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "moveset program (no 2K26 moveset record)"),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
        }
    elif e["canon_481"]:
        e["proposed_use"] = "CANON_CHARACTER"
        e["treatment"] = {
            "bio_basis": "Canon #%d %s" % (e["canon_481"]["canon"], e["canon_481"]["canon_name"]),
            "numerology": "existing (book canon) or computed at naming",
            "astrology": "existing (book canon) or computed at naming",
            "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                               else "moveset program (no 2K26 moveset record)"),
            "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
        }
    else:
        # named new wrestler, short-name-only figure, or unnamed person-slot
        e["proposed_use"] = "NEW_CHARACTER"
        e["proposed_bannon_number"] = assign_number(e)
        if e["identity_status"] == "UNNAMED":
            e["treatment"] = {
                "bio_basis": "TBD — identity resolves via SDB name join or Tier 4 model",
                "numerology": "computed at naming from approved canon name",
                "astrology": "computed at naming from approved canon name",
                "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                                   else "archetype moveset assigned at identification"),
                "entrance": "no titantron — entrance built at identification",
                "identity_path": "SDB name join (ENG.sdb strings, PR #227) or Tier 4 .mcd",
            }
        elif e["identity_status"] == "FIRST_NAME_ONLY":
            e["treatment"] = {
                "bio_basis": "TBD — first name only; full identity via SDB name join",
                "numerology": "computed at naming from approved canon name",
                "astrology": "computed at naming from approved canon name",
                "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                                   else "archetype moveset assigned at identification"),
                "entrance": "no titantron — entrance built at identification",
                "identity_path": "SDB name join (ENG.sdb strings, PR #227) or Tier 4 .mcd",
            }
        else:
            e["treatment"] = {
                "bio_basis": "Real wrestler (2K26 stock)",
                "numerology": "computed at naming from approved canon name",
                "astrology": "computed at naming from approved canon name",
                "moveset_source": ("2K26 moveset charId %d" % cid if e["has_moveset"]
                                   else "moveset program (no 2K26 moveset record)"),
                "entrance": "has titantron" if e["has_titantron"] else "no titantron — entrance built from registry/anim data",
            }
        if cov_e and cov_e["status"] == "POSSIBLE":
            e["treatment"]["possible_match"] = (
                "%s -> %s (first-name-only GM match — needs SDB confirmation)"
                % (cov_e["person"], ", ".join(cov_e["book_chars"])))

# ---- per-entry notes (Mars-confirmed links the taxonomy can't express) ----
NOTES = {
    411: "Mars: Batista model lands as El Toro de Oro attires 2/3/4 (no EL_TORO_DE_ORO key in model_sources yet).",
    1343: "AMBIGUOUS: coverage matches BOTH Chris Benoit (Jack Crippler) and Chris Jericho (Judas Messiah) on first name 'chris' only — only one can be right; SDB name join decides.",
    864: "The Fiend is Bray Wyatt in a mask (persona/attire of 398) — but Mars has The Fiend as a separate canon-name question (wave 3i); the merge-into-Bray call is his.",
}
for cid, note in NOTES.items():
    t = entries[cid]["treatment"]
    t["note"] = (t["note"] + " " + note) if t.get("note") else note

# ---- persona groups derived from the entries (includes synthetic override groups) ----
pg_out = {}
for cid, e in entries.items():
    if e["persona_group"]:
        pg_out.setdefault(e["persona_group"], []).append(cid)

# ---- summary counts ----
uses = Counter(e["proposed_use"] for e in entries.values())
cats = Counter(e["category"] for e in entries.values())
models = Counter(e["model_status"] for e in entries.values())
summary = {
    "total_char_ids": len(entries),
    "named": sum(1 for e in entries.values() if e["identity_status"] == "NAMED"),
    "first_name_only": sum(1 for e in entries.values() if e["identity_status"] == "FIRST_NAME_ONLY"),
    "unnamed": sum(1 for e in entries.values() if e["identity_status"] == "UNNAMED"),
    "by_category": dict(cats),
    "by_proposed_use": dict(uses),
    "by_model_status": dict(models),
    "with_moveset": sum(1 for e in entries.values() if e["has_moveset"]),
    "with_titantron": sum(1 for e in entries.values() if e["has_titantron"]),
    "in_myGM": sum(1 for e in entries.values() if e["in_myGM"]),
    "wired_in_bannon": sum(1 for e in entries.values() if e["wired_in_bannon"]),
    "wired_with_stock_2k26": sum(1 for e in entries.values()
                                 if any(w.get("has_stock_2k26") for w in e["wired"])),
    "persona_groups": len(pg_out),
    "persona_charids": sum(len(v) for v in pg_out.values()),
    "proposed_new_numbers": f"482-{next_num - 1}",
    "proposed_new_numbers_count": next_num - 482,
    "canon_mapped": sum(1 for e in entries.values() if e["proposed_use"] == "CANON_CHARACTER"),
    "referees": sum(1 for e in entries.values() if e["proposed_use"] == "REFEREE"),
    "background_staff": sum(1 for e in entries.values() if e["proposed_use"] == "BACKGROUND_STAFF"),
    "cas_templates": sum(1 for e in entries.values() if e["proposed_use"] == "CAS_TEMPLATE"),
    "tier4_gated_models": sum(1 for e in entries.values() if e["model_status"] == "TIER-4"),
    "in_hand_models": sum(1 for e in entries.values() if e["model_status"] == "IN-HAND"),
    "in_catalogued_cak_models": sum(1 for e in entries.values() if e["model_status"] == "IN-CATALOGUED-CAK"),
}

audit = {
    "meta": {
        "wave": 1,
        "date": "2026-11-22",
        "snapshot": "2K26 v1.06 (FitGirl, 14 CAKs)",
        "sources": ["PR #234 stock audit (inventory.json, 936 charIds)",
                    "bf01/bf02/bf50 catalogs (FitGirl unpack)",
                    "coverage.json (STOCK verdicts, 569 needed people)",
                    "mapping_481.json (canon list)",
                    "book_persons.json (168 book persons)",
                    "model_sources.json @ muse/web-upgrade (219 wired characters)",
                    "moveset_2k26_index.json (verified moveset assignments)",
                    "assets/moves/moveset-2k26/roster-2k26.json (673 moveset files)"],
        "rules": ["Canon names are MARS'S CALL ONLY — this audit proposes working labels and proposed Bannon numbers; it assigns NO canon names.",
                  "Proposed Bannon numbers start at 482 (after the 481 canon list), assigned in charId order to new person-characters.",
                  "No invented numerology/astrology values — computed at naming from the approved canon name.",
                  "Persona charIds wire as attires of the group leader's character, not new characters."],
    },
    "summary": summary,
    "persona_groups": {g: {"leader": entries[sorted(ids)[0]]["persona_leader"],
                           "members": [{"char_id": i,
                                        "name": entries[i]["name"],
                                        "proposed_use": entries[i]["proposed_use"],
                                        "model_status": entries[i]["model_status"]}
                                       for i in sorted(ids)]}
                       for g, ids in sorted(pg_out.items())},
    "entries": [entries[cid] for cid in sorted(entries)],
}
json.dump(audit, open(f"{W}/output/audit_w1.json", "w"), indent=1)
print(json.dumps(summary, indent=1))
print("\nproposed_use counts:", dict(uses))
print("audit entries:", len(audit["entries"]))
import os
print("audit_w1.json bytes:", os.path.getsize(f"{W}/output/audit_w1.json"))
