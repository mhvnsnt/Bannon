#!/usr/bin/env python3
"""Build moveset-data.json for the Bannon Moveset Creator.

Sources (read-only):
  - ~/workspace/koc2-vpw2-moveside/side-by-side.json (47 wrestlers, VPW2+KoC2 moves)
  - ~/workspace/moveset-library-2k/pancrase/{funaki,suzuki,takahashi}.json (SPEC §4)
  - ~/workspace/moveset-library-2k/work/vm-data/slot_topmoves.json (2K26 moves/slot)

Output: ~/workspace/moveset-creator/data/moveset-data.json

Rules (SPEC + Mars):
  - Naming: Mars's §3 scheme — bare name if unique across ALL sources, else
    source-game prefix, numbered within a game if needed. No two display names alike.
  - Slots: wrestlers' real moves assigned to 2K slots in range order (SPEC §1.4
    ranges + anchor windows below). Overflow stays unslotted (pickable as swaps).
    Empty slots stay empty — no filler invented.
  - Reversals/system/setup moves are library-only (no slot).
  - KoC2 Clutch Settings are setup parameters, not moves — excluded (counted).
"""
import json, re, collections, os

HOME = os.path.expanduser("~")
OUT = os.path.join(HOME, "workspace/moveset-creator/data/moveset-data.json")

# ---------------------------------------------------------------- categories
# id, label, 2K slot window (ordered). Windows past slot 34 use the SPEC §1.4
# anchor points + the slot_topmoves evidence (see WORKLOG): corner 99-105/109-113
# /116-119 hold corner moves in 2K26's own data; ground 57-89/120-121/171-178 hold
# ground strikes/subs/pins; 92-93 Pull-Back moves are the whip inference (SPEC G2
# open — whip slots unconfirmed); tag 180-184 inferred around anchor 179.
CATEGORIES = [
    {"id": "strike_stand", "label": "Standing Strikes",
     "slots": list(range(0, 8))},
    {"id": "strike_run", "label": "Running Attacks",
     "slots": list(range(8, 12))},
    {"id": "grapple_front", "label": "Front Grapples",
     "slots": list(range(12, 23))},
    {"id": "grapple_back", "label": "Back Grapples",
     "slots": list(range(23, 33))},
    {"id": "corner", "label": "Corner Attacks",
     "slots": [33, 34, 99, 100, 101, 102, 103, 104, 105,
               109, 110, 111, 112, 113, 116, 117, 118, 119]},
    {"id": "ground", "label": "Ground Attacks",
     "slots": list(range(57, 90)) + [120, 121, 171, 172, 173, 174, 175, 176, 177, 178]},
    {"id": "apron", "label": "Apron Attacks",
     "slots": [130, 131, 132, 133, 134, 135, 136]},
    {"id": "dive", "label": "Diving Attacks",
     "slots": [144, 145, 146, 147, 148, 149, 157, 158, 159, 160,
               163, 164, 165, 166, 167, 168]},
    {"id": "springboard", "label": "Springboard Attacks",
     "slots": [138, 139, 140, 141, 142, 143, 150, 151, 152, 153]},
    {"id": "whip", "label": "Irish Whip",
     "slots": [92, 93], "note": "slots inferred (SPEC G2 open)"},
    {"id": "tag", "label": "Tag Team",
     "slots": [179, 180, 181, 182, 183, 184]},
    {"id": "taunt", "label": "Taunts & Stances",
     "slots": [276, 277, 278, 279, 280, 281, 282, 283]},
    {"id": "finisher", "label": "Finishers & Signatures",
     "slots": [], "note": "2K26 f2 vector, not 358 slots"},
    {"id": "system", "label": "Reversals & System",
     "slots": [], "note": "library-only, no 2K26 slot"},
]
CAT_BY_ID = {c["id"]: c for c in CATEGORIES}
SLOT_TO_CAT = {}
for c in CATEGORIES:
    for s in c["slots"]:
        SLOT_TO_CAT[s] = c["id"]

# 2K26 slot -> creator category for the slot_topmoves import (slots not in a
# window above). Slots left out are ambiguous/system (see WORKLOG).
# Slots 38-47 hold DDT 1 / Dominator / Rock Bottom / Last Ride / AA / Spinning
# Powerbomb in 2K26's own data — front-grapple power moves, NOT finishers
# (2K26 finishers live in the separate f2 36-vector, not the 358 slots).
K26_SLOT_CAT = {
    **{s: "grapple_front" for s in (38, 39, 40, 41, 45, 46, 47)},
    **{s: "corner" for s in (35, 36, 42, 43, 44)},
    **{s: "strike_stand" for s in (48, 49, 50, 51, 52, 98, 106, 107)},
    **{s: "grapple_front" for s in (53, 54, 55, 94, 95, 96, 97)},
    **{s: "strike_run" for s in (114, 115)},
}
for s, c in list(SLOT_TO_CAT.items()):
    K26_SLOT_CAT.setdefault(s, c)

# source category -> (creator cat, grade). None = library-only (no slot).
CATMAP_VPW2 = {
    "Weak Arm Striking": ("strike_stand", "light"),
    "Weak Leg Striking": ("strike_stand", "light"),
    "Ducking Strike": ("strike_stand", "light"),
    "Strong Striking": ("strike_stand", "strong"),
    "Combo Strike": ("strike_stand", "strong"),
    "Weak Running Strike": ("strike_run", "light"),
    "Strong Running Strike": ("strike_run", "strong"),
    "Cut Strike": ("strike_run", "strong"),
    "Running Cut Strike": ("strike_run", "strong"),
    "Rope Rebound Attack": ("strike_run", "strong"),
    "Front Weak Grapple A": ("grapple_front", "light"),
    "Front Weak Grapple B": ("grapple_front", "light"),
    "Test of Strength": ("grapple_front", "light"),
    "Front Strong Grapple": ("grapple_front", "heavy"),
    "Front Special Grapple": ("grapple_front", "heavy"),
    "Front Maximum Grapple": ("grapple_front", "heavy"),
    "Back Weak Grapple": ("grapple_back", "light"),
    "Back Strong Grapple": ("grapple_back", "heavy"),
    "Back Special Grapple": ("grapple_back", "heavy"),
    "Weak Corner Grapple": ("corner", "light"),
    "Strong Corner Grapple": ("corner", "heavy"),
    "Special Corner Grapple": ("corner", "heavy"),
    "Back Corner Grapple": ("corner", "heavy"),
    "Corner Striking": ("corner", "strike"),
    "Tree of Woe Striking": ("corner", "strike"),
    "Corner Splash Attack": ("corner", "splash"),
    "Downed Strike": ("ground", "strike"),
    "Running Downed Strike": ("ground", "strike"),
    "Sitting Strike": ("ground", "strike"),
    "Downed Head Submission Face Up": ("ground", "sub"),
    "Downed Head Submission Face Down": ("ground", "sub"),
    "Downed Legs Submission Face Up": ("ground", "sub"),
    "Downed Legs Submission Face Down": ("ground", "sub"),
    "Sitting Head Submission Face Up": ("ground", "sub"),
    "Sitting Head Submission Face Down": ("ground", "sub"),
    "Grapple to Apron": ("apron", "grapple"),
    "Grapple from Apron": ("apron", "grapple"),
    "Special Grapple from Apron": ("apron", "grapple"),
    "Apron Strike to Ring": ("apron", "strike"),
    "Apron Strike to Outside": ("apron", "strike"),
    "Diving Attack to Standing": ("dive", "dive"),
    "Diving Attack to Ground": ("dive", "dive"),
    "Running Dive": ("dive", "dive"),
    "Plancha": ("dive", "dive"),
    "Apron Dive": ("dive", "dive"),
    "Running Apron Dive": ("dive", "dive"),
    "Running Tope Feint": ("dive", "feint"),
    "Springboard Standing": ("springboard", "spring"),
    "Springboard Grounded": ("springboard", "spring"),
    "Irish Whip Grapple": ("whip", "whip"),
    "Special Irish Whip Grapple": ("whip", "whip"),
    "Double Team Front Grapple": ("tag", "tag"),
    "Double Team Back Grapple": ("tag", "tag"),
    "Double Team Sandwich Grapple": ("tag", "tag"),
    "Double Team Post Attack": ("tag", "tag"),
    "Double Team Springboard Attack": ("tag", "tag"),
    "Waiting Stance": ("taunt", "stance"),
    "Apron Taunt": ("taunt", "taunt"),
    "In Corner Taunt": ("taunt", "taunt"),
    "On Post Taunt": ("taunt", "taunt"),
    "Back Grapple Reversal": None,
    "Counter Punch": None, "Counter Punch Special": None,
    "Counter Kick": None, "Counter Kick Special": None,
    "Turnbuckle Grab Reversal (Front)": None,
    "Turnbuckle Grab Reversal (Back)": None,
    "Corner Stop Reversal": None,
    "Irish Whip Counter": None,
    "Run Evasion": None,
    "Apron Grapple Reversal": None,
    "Double Team Reversal": None,
}
CATMAP_KOC2 = {
    "Strikes": ("strike_stand", "koc2"),
    "Dash Moves": ("strike_run", "koc2"),
    "Front Clutch Moves": ("grapple_front", "koc2"),
    "Rear Clutch Moves": ("grapple_back", "koc2"),
    "Corner Moves": ("corner", "koc2"),
    "Face-up": ("ground", "koc2"),
    "Face-down": ("ground", "koc2"),
    "Sitting Moves": ("ground", "koc2"),
    "Kneeling Moves": ("ground", "koc2"),
    "All-Fours Moves": ("ground", "koc2"),
    "Clutch Pick-up": ("ground", "koc2"),
    "Over-Rope Grapples": ("apron", "koc2"),
    "Top Rope Dives": ("dive", "koc2"),
    "Outside Dives": ("dive", "koc2"),
    "Apron Dives": ("dive", "koc2"),
    "Double Team": ("tag", "koc2"),
    "Hidden Moves": ("system", "hidden"),
    "Counter Moves": None,
    "German Clutch Reversal": None,
    "Ground Clutch Reversal": None,
    "Catch": None,
    "Clutch Settings": "EXCLUDE",
}
# KoC Red / WK2 source categories (Pancrase JSONs).
CATMAP_PAN = {
    "Front Grapple": ("grapple_front", "kocred"),
    "Grounded Submission": ("ground", "kocred"),
    "Standing Strike": ("strike_stand", "kocred"),
    "Finisher": ("finisher", "fin"),
}
GAME_PREFIX = {"VPW2": "vpw2", "KoC2": "koc2", "KoC Red": "kocred",
               "WK2": "wk2", "2K26": "2k26", "No Mercy": "nm"}


def slugify(name):
    s = re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")
    return s or "move"


# ---------------------------------------------------------------- load inputs
sb = json.load(open(os.path.join(HOME, "workspace/koc2-vpw2-moveside/side-by-side.json")))
pan = {}
for n in ("funaki", "suzuki", "takahashi"):
    pan[n] = json.load(open(os.path.join(
        HOME, "workspace/moveset-library-2k/pancrase", n + ".json")))
topmoves = json.load(open(os.path.join(
    HOME, "workspace/moveset-library-2k/work/vm-data/slot_topmoves.json")))

# ---------------------------------------------------------------- move library
# moves: id -> {n: base name, g: game, c: source category, cat, gr, clip, role}
moves = {}
unmapped_cats = collections.Counter()
excluded_clutch = 0


def add_move(game, base_name, src_cat, catmap, clip, role="move"):
    """Add (or fetch) a library move. Returns move id or None if excluded."""
    global excluded_clutch
    base_name = base_name.strip()
    if not base_name:
        return None
    m = catmap.get(src_cat)
    if m == "EXCLUDE":
        excluded_clutch += 1
        return None
    if m is None and src_cat not in catmap:
        unmapped_cats[(game, src_cat)] += 1
        return None
    if m is None:
        cat, gr = "system", "reversal"
    else:
        cat, gr = m
    # key uses the raw base name (not the slug): two different names can
    # slugify identically ("Elbow-1" vs "Elbow 1") and must stay distinct.
    key = (game, base_name, cat, src_cat)
    if key not in moves:
        moves[key] = {"n": base_name, "g": game, "c": src_cat,
                      "cat": cat, "gr": gr, "clip": 1 if clip else 0,
                      "role": role}
    return key


# pass 1: collect all moves (47 wrestlers + Pancrase + 2K26) -------------------
# The Pancrase 3 are IN the 47 (VPW2-only there) but get their records from the
# lane's own JSONs below (verbatim slots + finishers) — skip their 47-pass
# records to avoid duplicates. Their VPW2 moves still enter the library here.
PAN_NAMES = {"Masakatsu Funaki", "Minoru Suzuki", "Yoshiki Takahashi"}
wrestler_moves = []  # per-wrestler: {wrestler, entries: [(move_key, fin_sig)]}
for w in sb["wrestlers"]:
    entries = []
    v = w.get("vpw2") or {}
    for slug, m in (v.get("moves") or {}).items():
        cats = m.get("categories") or []
        if not cats:
            continue
        k = add_move("VPW2", m["name"], cats[0], CATMAP_VPW2, clip=True)
        if k:
            entries.append((k, None))
    k2 = w.get("koc2") or {}
    fin = (k2.get("finisher") or "").strip()
    sigs = set(s.strip() for s in (k2.get("signatures") or []))
    for slug, m in (k2.get("moves") or {}).items():
        cats = m.get("categories") or []
        if not cats:
            continue
        name = m["name"]
        flag = None
        if name == fin or name.rstrip(" > Pin") == fin.rstrip(" > Pin"):
            flag = "finisher"
        elif name in sigs:
            flag = "signature"
        k = add_move("KoC2", name, cats[0], CATMAP_KOC2, clip=False)
        if k:
            entries.append((k, flag))
    # VPW2 special grapple moves -> signature flags (names may already be entries)
    for sname in (v.get("special_grapple_moves") or []):
        for i, (k, flag) in enumerate(entries):
            if moves[k]["n"] == sname and moves[k]["g"] == "VPW2" and not flag:
                entries[i] = (k, "signature")
    if w["name"] not in PAN_NAMES:
        wrestler_moves.append({"w": w, "entries": entries, "pan": None})

# Pancrase 3: moves + the lane's own slot assignments (verbatim).
pan_wrestlers = []
for n, d in pan.items():
    entries = []
    for m in d["moves"]:
        game = m["source"]["game"]
        cat = m["source"]["category"]
        cmap = CATMAP_VPW2 if game == "VPW2" else CATMAP_PAN
        k = add_move(game, m["display_name"], cat, cmap,
                     clip=bool((m.get("animation") or {}).get("clip_ref")))
        if k:
            entries.append((k, None))
    pan_wrestlers.append({"d": d, "entries": entries})

# 2K26 moves from slot_topmoves (top names per slot -> creator category).
# One entry per 2K26 move NAME: the same move can top several slots (DDT 1 tops
# four), and it is one move, not one per slot. Primary category = the slot
# where it is most assigned. Names are stripped (the source has trailing
# spaces) and reversal/escape/miss/sync/placeholder variants are skipped —
# they are system data, not moves. ("619" and "1916" are real move names.)
SKIP_NAME = re.compile(
    r"TBD|^id:\d+$| - (Reversal|Escape|Miss|Sync)$|^Reversal -| Reversal$|"
    r" \(Escape\)| \(Sync\)| \(Placeholder\)|\(Short-Range Miss\)|"
    r"^(Drop Down|Leapfrog)$", re.IGNORECASE)
k26_best = {}  # name -> (count, cat, slot)
for slot_s, name_counts in topmoves.items():
    slot = int(slot_s)
    cat = K26_SLOT_CAT.get(slot)
    if not cat:
        continue
    for raw_name, cnt in name_counts.items():
        name = raw_name.strip()
        if not name or SKIP_NAME.search(name):
            continue
        prev = k26_best.get(name)
        if prev is None or cnt > prev[0]:
            k26_best[name] = (cnt, cat, slot)
k26_added = 0
for name, (cnt, cat, slot) in sorted(k26_best.items(), key=lambda kv: -kv[1][0]):
    key = ("2K26", name, cat, "2K26 slot %d" % slot)
    if key not in moves:
        moves[key] = {"n": name, "g": "2K26", "c": "2K26 slot %d" % slot,
                      "cat": cat, "gr": "2k26", "clip": 0,
                      "role": "move", "k26count": cnt}
        k26_added += 1

# ---------------------------------------------------------------- naming (§3)
# Collisions: same base name in 2+ games -> prefix with game. Numbering is
# resolved globally: preferred name first (bare, or GAME-prefixed when the base
# name exists in 2+ games), then " 2", " 3"... until unique — checked against
# ALL assigned names, so a real "Elbow 2" never collides with a numbered "Elbow".
by_name = collections.defaultdict(list)
for key, m in moves.items():
    by_name[m["n"].lower()].append(key)
preferred = {}
for lname, keys in by_name.items():
    games = {moves[k]["g"] for k in keys}
    multi = len(games) > 1
    for k in keys:
        base = moves[k]["n"]
        preferred[k] = ("%s %s" % (moves[k]["g"], base)) if multi else base
display = {}
taken = set()
for k in sorted(moves.keys(),
                key=lambda k: (moves[k]["g"], moves[k]["cat"],
                               moves[k]["c"], moves[k]["n"])):
    cand = preferred[k]
    if cand not in taken:
        display[k] = cand
        taken.add(cand)
    else:
        i = 2
        while "%s %d" % (cand, i) in taken:
            i += 1
        display[k] = "%s %d" % (cand, i)
        taken.add(display[k])
assert len(set(display.values())) == len(display), "display name collision!"

# re-key moves by final id (slug of display name, prefixed by game)
final_moves = {}
key_to_id = {}
for key, m in moves.items():
    mid = GAME_PREFIX[m["g"]] + "_" + slugify(display[key])
    # disambiguate identical slugs from different source cats (rare)
    if mid in final_moves and final_moves[mid]["n"] != display[key]:
        mid = mid + "_" + slugify(m["c"])[:12]
    key_to_id[key] = mid
    final_moves[mid] = {"n": display[key], "g": m["g"], "c": m["c"],
                        "cat": m["cat"], "gr": m["gr"], "clip": m["clip"],
                        "role": m["role"]}
    if "k26count" in m:
        final_moves[mid]["k26"] = m["k26count"]

# ---------------------------------------------------------------- slot assign
GRADE_ORDER = {"light": 0, "strike": 1, "koc2": 2, "2k26": 3, "strong": 4,
               "heavy": 5, "feint": 6, "splash": 7, "grapple": 2, "sub": 3,
               "dive": 2, "spring": 2, "whip": 2, "tag": 2, "stance": 2,
               "kocred": 2, "fin": 0, "reversal": 9, "hidden": 9}


def assign_slots(entries):
    """entries: [(move_key, fin_sig_flag)]. Returns (slots, unslotted)."""
    by_cat = collections.defaultdict(list)
    fin_sig = []
    for k, flag in entries:
        m = moves[k]
        if flag:
            fin_sig.append((k, flag))
        if m["cat"] in ("system", "finisher"):
            continue
        by_cat[m["cat"]].append(k)
    slots, unslotted = {}, []
    for cat, keys in by_cat.items():
        window = CAT_BY_ID[cat]["slots"]
        keys.sort(key=lambda k: (GRADE_ORDER.get(moves[k]["gr"], 5),
                                 display[k].lower()))
        for i, k in enumerate(keys):
            if i < len(window):
                slots[window[i]] = key_to_id[k]
            else:
                unslotted.append(key_to_id[k])
    # system/hidden moves are library entries, never slotted
    for k, flag in entries:
        if moves[k]["cat"] == "system":
            unslotted.append(key_to_id[k])
    return slots, sorted(set(unslotted)), fin_sig


def wslug(name):
    return re.sub(r"[^a-z0-9]+", "-", name.lower()).strip("-")


out_wrestlers = []
stats_slots = []
for wm in wrestler_moves:
    w = wm["w"]
    slots, unslotted, fin_sig = assign_slots(wm["entries"])
    k2 = w.get("koc2") or {}
    v = w.get("vpw2") or {}
    out_wrestlers.append({
        "id": wslug(w["name"]), "name": w["name"],
        "vpw2": v.get("slot"), "koc2": k2.get("id"),
        "promo": k2.get("promotion"), "style": v.get("style"),
        "fin": (k2.get("finisher") or None),
        "sig": k2.get("signatures") or [],
        "spec": v.get("special_grapple_moves") or [],
        "slots": {str(s): mid for s, mid in sorted(slots.items())},
        "unslotted": unslotted,
        "model": None,
    })
    stats_slots.append(len(slots))

for pw in pan_wrestlers:
    d = pw["d"]
    # lane's own slots, verbatim (move ids re-keyed to final ids)
    lane_by_libid = {}
    for m in d["moves"]:
        lane_by_libid[m["library_id"]] = m
    slots = {}
    for s in d["moveset_2k26_shape"]["slots"]:
        m = lane_by_libid.get(s["move_id"])
        if not m:
            continue
        # find our key for this lane move (None in the cmap means system,
        # exactly as add_move treats it — never skipped)
        game = m["source"]["game"]
        cat = m["source"]["category"]
        cmap = CATMAP_VPW2 if game == "VPW2" else CATMAP_PAN
        mm = cmap.get(cat)
        if mm == "EXCLUDE":
            continue
        key = (game, m["display_name"].strip(),
               mm[0] if mm else "system", cat)
        if key in key_to_id:
            slots[s["slot"]] = key_to_id[key]
    unslotted = []
    for u in d["moveset_2k26_shape"].get("unslotted", []):
        m = lane_by_libid.get(u["move_id"])
        if not m:
            continue
        game = m["source"]["game"]
        cat = m["source"]["category"]
        cmap = CATMAP_VPW2 if game == "VPW2" else CATMAP_PAN
        mm = cmap.get(cat)
        if mm == "EXCLUDE":
            continue
        key = (game, m["display_name"].strip(),
               mm[0] if mm else "system", cat)
        if key in key_to_id:
            unslotted.append(key_to_id[key])
    fin_sig = [(a["display_name"], a["kind"])
               for a in d["moveset_2k26_shape"].get("assigned_moves_36", [])]
    out_wrestlers.append({
        "id": wslug(d["wrestler"]), "name": d["wrestler"],
        "vpw2": d.get("source_moveset", {}).get("slot"),
        "koc2": None, "promo": d.get("promotion"), "style": d.get("style"),
        "fin": next((n for n, k in fin_sig if k == "finisher"), None),
        "sig": [n for n, k in fin_sig if k == "signature"],
        "spec": [],
        "slots": {str(s): mid for s, mid in sorted(slots.items())},
        "unslotted": sorted(set(unslotted)),
        "model": None,
        "pan": True,
    })
    stats_slots.append(len(slots))

out_wrestlers.sort(key=lambda w: w["name"])

# ---------------------------------------------------------------- stats
by_game = collections.Counter(m["g"] for m in final_moves.values())
by_cat = collections.Counter(m["cat"] for m in final_moves.values())
meta = {
    "title": "Bannon Moveset Creator — move library + wrestler movesets",
    "built": "2026-11-20",
    "sources": {
        "side_by_side": "koc2-vpw2-moveside/side-by-side.json (47 wrestlers)",
        "pancrase": "moveset-library-2k/pancrase/*.json (Funaki/Suzuki/Takahashi)",
        "k26_topmoves": "moveset-library-2k/work/vm-data/slot_topmoves.json",
        "spec": "moveset-library-2k/SPEC.md (§1.4 slots, §2.2 maps, §3 naming)",
    },
    "counts": {
        "moves_total": len(final_moves),
        "moves_by_game": dict(by_game),
        "moves_by_category": dict(by_cat),
        "wrestlers": len(out_wrestlers),
        "k26_moves_included": k26_added,
        "clutch_settings_excluded": excluded_clutch,
        "slots_filled_avg": round(sum(stats_slots) / len(stats_slots), 1),
        "slots_filled_max": max(stats_slots),
    },
    "notes": [
        "Display names follow Mars's §3 scheme (source prefix on collisions).",
        "Slots past 34 use windows around SPEC §1.4 anchors + slot_topmoves evidence; whip slots 92-93 are inferred (SPEC G2 open).",
        "Empty slots stay empty — no filler invented. Fill lane tops up to 358 later.",
        "VPW2 moves are clip-linked (clip=1); KoC2/2K26 clip linkage is open (clip=0).",
        "No wrestler model (GLB) exists yet for any roster member — model:null.",
    ],
    "unmapped_categories": ["%s :: %s (%d)" % (g, c, n)
                            for (g, c), n in sorted(unmapped_cats.items())],
}

out = {"meta": meta,
       "categories": [{k: c[k] for k in ("id", "label", "slots")
                       if k in c} | ({"note": c["note"]} if "note" in c else {})
                      for c in CATEGORIES],
       "moves": final_moves,
       "wrestlers": out_wrestlers}

os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w") as f:
    json.dump(out, f, separators=(",", ":"), ensure_ascii=False)

print("wrote", OUT, os.path.getsize(OUT), "bytes")
print("moves:", len(final_moves), dict(by_game))
print("wrestlers:", len(out_wrestlers))
print("slots filled avg/max:", meta["counts"]["slots_filled_avg"],
      meta["counts"]["slots_filled_max"])
print("k26 added:", k26_added, "| clutch excluded:", excluded_clutch)
print("unmapped:", meta["unmapped_categories"])
print("moves by cat:", dict(by_cat))
