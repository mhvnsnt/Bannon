#!/usr/bin/env python3
"""2K26 stock roster audit — merge all local 2K26 v1.06 sources into one inventory,
detect persona/era variants, and cross-reference vs Bannon's needed people.

Sources (all local, WWE 2K26 v1.06 FitGirl snapshot):
  - GMMode_stars.jsfb.json (MyGM stars, 479 records; f0=charId, f3=short/first name)
  - wwe2k26-charid-names.json (255 charIds, 225 named from titantron slugs)
  - wwe2k26-entrance-registry.json (225 titantrons)
  - movesets_raw.json (673 moveset charIds) + profile_charids.json (922 profile charIds)
  - bakedfile01/02/03-catalog.json.gz (CAK catalogs; Characters/ model paths)
  - bannon-2k26-models/mcd-pull (166 .mcd in hand incl. arena files)
  - char_names_catalog.json (display names for in-hand model slots)

Needs side:
  - CANON_NAMES_SUGGESTIONS.md (481 headers = real wrestler names)
  - HUNT_LIST.md + HUNT_LIST_PHASE2.md (book char -> real wrestler)
  - BOOK_MATCHES.md + BOOK_MATCHES_ROUND2.md (approved matches)
  - roster.json (Bannon roster 59, book character names)
"""
import json, gzip, re, os, collections

W = os.path.expanduser("~/workspace")
OUT = os.path.join(W, "bannon-2k26-stock-audit")
os.makedirs(OUT, exist_ok=True)

def load_json(p):
    with open(p) as f:
        return json.load(f)

# ---------------------------------------------------------------- 2K26 side
# 1. GM stars
gm = load_json(os.path.join(W, "bannon-2k26-boltin/pull-tiers/decoded/GMMode_stars.jsfb.json"))
gm_recs = gm["root"]["fields"]["f0"]["vecTables"]["records"]
gm_names = {}   # charId -> short name
gm_f8 = {}
for r in gm_recs:
    f = r["fields"]
    cid = f["f0"]["u16"]
    gm_names[cid] = f["f3"]["str"]
    gm_f8[cid] = f.get("f8", {}).get("u8")

# 2. charid names
cn = load_json(os.path.join(W, "bannon-2k26-boltin/pull-tiers/sweep-ref/wwe2k26-charid-names.json"))
charid = {}  # charId -> {name, years, titantron, model_slug}
for e in cn["charids"]:
    charid[e["char_id"]] = {"name": e.get("name"), "years": e.get("years") or [],
                            "titantron": e.get("titantron"), "model_slug": e.get("model_slug")}

# 3. entrance titantrons
er = load_json(os.path.join(W, "bannon-2k26-boltin/pull-tiers/sweep-ref/wwe2k26-entrance-registry.json"))
titans = {}
for t in er["titantrons"]:
    titans[t["char_id"]] = {"name": t.get("name"), "years": t.get("years") or [],
                            "slugs": t.get("slugs") or []}

# 4. moveset + profile charIds
ms = load_json(os.path.join(W, "bannon-2k26-movesets/out/movesets_raw.json"))
ms_ids = set(x["char_id"] for x in ms)
prof_ids = set(load_json(os.path.join(W, "bannon-2k26-movesets/out/profile_charids.json")))

# 5. CAK catalogs — Characters/ model paths per slot
cak_slots = {}  # slot -> {caks:set, mcd:int, files:int, names:set}
for bf in ["bakedfile01", "bakedfile02", "bakedfile03"]:
    d = json.load(gzip.open(os.path.join(W, f"bannon-2k26-boltin/pull-tiers/{bf}-catalog.json.gz"), "rt"))
    for e in d:
        nm = e.get("name") or ""
        if not nm.startswith("Characters/"):
            continue
        m = re.match(r"Characters/(\d+)_([^/]+)/", nm)
        if not m:
            continue
        slot = int(m.group(1))
        s = cak_slots.setdefault(slot, {"caks": set(), "mcd": 0, "files": 0, "names": set()})
        s["caks"].add(bf)
        s["files"] += 1
        s["names"].add(m.group(2))
        if nm.endswith(".mcd"):
            s["mcd"] += 1

# 6. in-hand .mcd (character slots only; arena files excluded)
inhand = {}  # slot -> {name, files}
import subprocess
find_out = subprocess.run(["find", os.path.join(W, "bannon-2k26-models"), "-name", "*.mcd"],
                          capture_output=True, text=True).stdout.splitlines()
for p in find_out:
    m = re.search(r"Characters/(\d+)_([^/]+)/", p)
    if not m:
        continue
    slot = int(m.group(1))
    s = inhand.setdefault(slot, {"name": m.group(2), "files": 0})
    s["files"] += 1

# 7. display-name catalog for in-hand slots
catalog = load_json(os.path.join(W, "bannon-2k26-movesets/out/char_names_catalog.json"))
catalog = {int(k): v for k, v in catalog.items()}

# ---------------------------------------------------------------- merge
all_ids = sorted(set(gm_names) | set(charid) | set(titans) | ms_ids | prof_ids
                 | set(cak_slots) | set(inhand))
# 65535 is a sentinel ("none") — drop it from the roster inventory, note it
SENTINEL = 65535
has_sentinel = SENTINEL in all_ids
all_ids = [i for i in all_ids if i != SENTINEL]

def slug_to_display(slug):
    if not slug:
        return None
    return slug.replace("_", " ").title()

inv = {}
for cid in all_ids:
    e = {"char_id": cid}
    # best name: charid slug > catalog display > entrance slug > GM short name
    slug = (charid.get(cid) or {}).get("name") or (titans.get(cid) or {}).get("name")
    e["slug"] = slug
    if slug:
        e["name"] = slug_to_display(slug)
    elif cid in catalog:
        e["name"] = catalog[cid]
    elif cid in gm_names:
        e["name"] = gm_names[cid] + " (short name only)"
    else:
        e["name"] = None
    e["gm_short_name"] = gm_names.get(cid)
    e["years"] = (charid.get(cid) or {}).get("years") or (titans.get(cid) or {}).get("years") or []
    e["in_myGM"] = cid in gm_names
    e["has_moveset"] = cid in ms_ids
    e["in_profiles"] = cid in prof_ids
    e["has_titantron"] = cid in titans
    e["titantron_slugs"] = (titans.get(cid) or {}).get("slugs") or []
    if cid in inhand:
        e["model"] = "IN-HAND"
        e["model_files"] = inhand[cid]["files"]
    elif cid in cak_slots and cak_slots[cid]["mcd"] > 0:
        e["model"] = "IN-CATALOGUED-CAK"
        e["model_files"] = cak_slots[cid]["mcd"]
        e["model_caks"] = sorted(cak_slots[cid]["caks"])
    elif cid in cak_slots:
        e["model"] = "IN-CATALOGUED-CAK (no .mcd in catalog)"
        e["model_files"] = 0
    else:
        e["model"] = "NOT-IN-CATALOGUED-CAKS"
        e["model_files"] = 0
    inv[cid] = e

named = {cid: e for cid, e in inv.items() if e["name"]}
unnamed = {cid: e for cid, e in inv.items() if not e["name"]}

# ---------------------------------------------------------------- personas
# Normalize a name to a "person key": strip era suffixes, announcer/referee
# markers, punctuation, "The" prefix.
ERA_RE = re.compile(r"(_\d{2,4}|_2\d{3}|_19\d{2}|_20\d{2})$", re.I)
def person_key(name):
    if not name:
        return None
    n = name.lower().strip()
    n = n.replace(" (short name only)", "")
    n = re.sub(r"[^a-z0-9 ]", " ", n)
    n = re.sub(r"\s+", " ", n).strip()
    # drop trailing era years (97, 02, 2019, 2025, 2026...)
    n = re.sub(r"\b(19|20)\d{2}\b$", "", n).strip()
    n = re.sub(r"\b\d{2}\b$", "", n).strip()
    n = re.sub(r"\b(announcer|referee.*|manager)\b", "", n).strip()
    n = re.sub(r"^the ", "", n)
    return n or None

groups = collections.defaultdict(list)
for cid, e in inv.items():
    k = person_key(e["name"])
    if k:
        groups[k].append(cid)
persona_groups = {k: sorted(v) for k, v in groups.items() if len(v) > 1}
single_persons = {k: v for k, v in groups.items() if len(v) == 1}

# GM short-name duplicates (secondary persona signal, first-name only)
gm_dup = {n: sorted(c for c, nm in gm_names.items() if nm == n)
          for n, c in collections.Counter(gm_names.values()).items() if c > 1}

json.dump({"inventory": inv, "persona_groups": persona_groups,
           "gm_dup_first_names": gm_dup,
           "counts": {
               "all_char_ids": len(all_ids),
               "named": len(named), "unnamed": len(unnamed),
               "in_myGM": len(gm_names), "with_moveset": len(ms_ids),
               "in_profiles": len(prof_ids),
               "with_titantron": len(titans),
               "model_in_hand_slots": len(inhand),
               "model_in_catalogued_cak_slots": len([c for c in cak_slots if cak_slots[c]["mcd"] > 0]),
               "cak_character_slots": len(cak_slots),
               "persona_groups": len(persona_groups),
               "persona_charids": sum(len(v) for v in persona_groups.values()),
               "distinct_persons_named": len(groups),
               "sentinel_65535_present": has_sentinel,
           }},
          open(os.path.join(OUT, "inventory.json"), "w"), indent=1, default=str)

print("=== 2K26 v1.06 inventory ===")
print("all charIds (excl. 65535 sentinel):", len(all_ids))
print("named:", len(named), "| unnamed (need SDB):", len(unnamed))
print("in MyGM stars:", len(gm_names))
print("with moveset:", len(ms_ids))
print("in profiles:", len(prof_ids))
print("with titantron:", len(titans))
print("model IN-HAND slots:", len(inhand))
print("model IN-CATALOGUED-CAK slots:", len([c for c in cak_slots if cak_slots[c]["mcd"] > 0]))
print("CAK character slots total:", len(cak_slots))
print("distinct named persons:", len(groups))
print("persona groups (>1 charId):", len(persona_groups),
      "covering", sum(len(v) for v in persona_groups.values()), "charIds")
print("GM dup first-names:", len(gm_dup))
print()
print("=== persona groups (top 40 by size) ===")
for k, v in sorted(persona_groups.items(), key=lambda kv: -len(kv[1]))[:40]:
    print(f"  {k}: {[(c, inv[c]['name']) for c in v]}")
print()
print("=== unnamed charIds by range ===")
ub = collections.Counter((c // 100) * 100 for c in unnamed)
print(dict(sorted(ub.items())))
print("=== named charIds by range ===")
nb = collections.Counter((c // 100) * 100 for c in named)
print(dict(sorted(nb.items())))
