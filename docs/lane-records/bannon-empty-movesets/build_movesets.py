#!/usr/bin/env python3
"""Build real movesets for the 8 WWE 2K26 charIds that ship EMPTY movesets.

Basis (all verified, nothing invented):
- The 8 charIds come from the 2K26 model audit wave 2 (empty_movesets.json):
  249 Heenan, 273 Ring Bell Staff, 274 NPC, 276 skeleton, 374 Heyman,
  444 Stephanie (manager), 554 Cole, 663 Patton.
- Each file keeps its REAL decoded vectors (assigned_moves_36, combo f1,
  paybacks f5, f3/f6) untouched from the original PR #329 file.
- Slots are built from 2K26's OWN shared templates, the way the game itself
  does it (managers share one moveset in the data; referees share another):
  managers -> charId 1238 (Captain Lou Albano, 283 slots),
  referee/staff -> charId 684 (Mike Rome, 220 slots).
- The signature/finisher block (slots 38-47) + a few situation-matched slots
  are customized per person from public research + each person's own
  36-vector (their trademark moves as decoded from CharMoveSetDataTable).
- Every swapped move resolves to a NAMED record in 2k26-moves.json
  (CAMMoveData). No invented move IDs. variant_records = count of all
  CAMMoveData records sharing the move ID (verified 40/40 vs the Rock file).
- curated_109 is derived with the same first-fit rule as
  src/data/moveset2k26.ts deriveCuratedMoveset() (validated below against
  the Rock + both template files' stored curated_109 before building).

Run: python3 build_movesets.py  (writes out/*.json + out/updated/*.json)
"""
import json, re, copy, os

WD = os.path.dirname(os.path.abspath(__file__))
LIB_PATH = "/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json"
OUT = os.path.join(WD, "out")
os.makedirs(OUT, exist_ok=True)

# ---------------------------------------------------------------- library
lib = json.load(open(LIB_PATH))
by_id = {}
for m in lib["moves"]:
    by_id.setdefault(m["source"]["move_id"], []).append(m)

def resolve(move_id):
    """Return (display_name, variant_records) for a move ID, or raise."""
    recs = by_id.get(move_id)
    assert recs, f"move ID {move_id} not in 2K26 move library"
    named = [r for r in recs if r.get("display_name")]
    assert named, f"move ID {move_id} has no NAMED record in the library"
    return named[0]["display_name"], len(recs)

# ---------------------------------------------------------------- slot map + bannon order
slotmap = json.load(open(os.path.join(WD, "ref_slot-map.json")))
SLOT_INFO = {s["slot"]: s for s in slotmap["slots"]}
ts = open(os.path.join(WD, "ref_moveset2k.ts")).read()
m = re.search(r"MOVESET_SLOTS: MovesetSlotDef\[\] = \[(.*?)\n\];", ts, re.S)
BANNON_ORDER = re.findall(r"id: '([a-z_0-9]+)'", m.group(1))
assert len(BANNON_ORDER) == 109, len(BANNON_ORDER)

TAUNT_KEYWORDS = {
    "taunt_wakeup": ["Wake Up", "Fired Up"],
    "taunt_opponent": ["Smack Talk", "Bring It On", "Seductive", "Taunt"],
    "taunt_crowd": ["Crowd Approval", "Arms Raised", "Finger Point", "Hold Up",
                    "Muscle Flex", "Arms Spread", "Gesture Toward Crowd"],
    "taunt_favorite": [],
}

def derive_curated(slots):
    """First-fit 358 -> 109, same rule as moveset2k26.ts deriveCuratedMoveset."""
    by_slot = {s["slot"]: s for s in slots}
    b2 = {}
    for info in slotmap["slots"]:
        for b in info["bannon_slots"]:
            b2.setdefault(b, []).append(info["slot"])
    used, out = set(), {}
    for b in BANNON_ORDER:
        cands = [i for i in b2.get(b, []) if i in by_slot and i not in used]
        if not cands:
            continue
        kws = TAUNT_KEYWORDS.get(b)
        if kws:
            def key(i):
                name = by_slot[i].get("display_name") or ""
                return (0 if any(k in name for k in kws) else 1, i)
            cands.sort(key=key)
        pick = cands[0]
        used.add(pick)
        out[b] = pick
    return out

# ------------------------------------------------- validate the derivation
for ref_file in ("ref_100_rock.json", "ref_template_referee_684.json",
                 "ref_template_manager_1238.json"):
    d = json.load(open(os.path.join(WD, ref_file)))
    shape = d["moveset_2k26_shape"]
    got = derive_curated(shape["slots"])
    assert got == shape["curated_109"], f"derivation mismatch on {ref_file}"
    assert len(got) == shape["curated_109_filled"], ref_file
print("curated_109 derivation VALIDATED against Rock + both templates")

# ---------------------------------------------------------------- templates
MANAGER = json.load(open(os.path.join(WD, "ref_template_manager_1238.json")))
REFEREE = json.load(open(os.path.join(WD, "ref_template_referee_684.json")))

# ---------------------------------------------------------------- swap plans
# slot -> move_id. Sig/fin block 38-47: 47 = primary finisher, 46 = second
# finisher, 38-41 + 45 = signatures. Extras are situation-matched: the move's
# library slot_range covers the slot (checked in verify step).
PLANS = {
    249: {  # Bobby "The Brain" Heenan — manager base
        "template": "manager",
        "wrestler": 'Bobby "The Brain" Heenan',
        "swaps": {
            47: 58044,  # Sleeper Hold 1 — Cagematch signature move (no documented finisher)
            46: 58056,  # Sleeper Hold 3
            38: 11751,  # DDT 16 — his own 36-vector
            39: 11805,  # Neckbreaker 10 — vector
            40: 18251,  # Neck Crank 1 — vector
            41: 55211,  # Leg Breaker 1 — vector
            45: 11809,  # Sleeper Hold Neckbreaker
            109: 56071,  # Eye Rake 5 — cowardly heel tactic, corner slot
        },
    },
    374: {  # Paul Heyman — manager base
        "template": "manager",
        "wrestler": "Paul Heyman",
        "swaps": {
            47: 54101,  # Bulldog 7 — his vector's lead move (no documented finisher)
            46: 56052,  # Bulldog 13 — vector
            38: 54014,  # Neckbreaker 7 — vector (assigned only at slot 38 in the game)
            39: 56257,  # Neckbreaker 9 — vector
            40: 50114,  # Rose Plant 1 — vector
            41: 56032,  # Bulldog 9 — vector
            45: 56161,  # 2K26 Armlock — vector
            12: 54111,  # Bulldog 4 — front grapple, brawler offense
        },
    },
    554: {  # Michael Cole — manager base
        "template": "manager",
        "wrestler": "Michael Cole",
        "swaps": {
            47: 58352,  # Ankle Lock 1 — the "An-Cole-Lock", his WM27 finisher
            46: 58550,  # Ankle Lock 7
            38: 50084,  # Russian Leg Sweep 2 — vector
            39: 51311,  # Thesz Press 1 — vector
            40: 55211,  # Leg Breaker 1 — vector, leg-focused offense
            41: 11751,  # DDT 16 — vector
            45: 11805,  # Neckbreaker 10 — vector
            61: 55208,  # 2K26 Leg Stomp — ankle/leg stomps (WM27)
            94: 50290,  # Powerbomb 1 — the "Cole-Bomb" (closest equivalent)
            100: 42248,  # Corner Splash — Swagger-style corner splash (WM27)
            114: 42316,  # Baseball Slide Dropkick (WM27)
        },
    },
    444: {  # Stephanie McMahon (manager slot) — manager base
        "template": "manager",
        "wrestler": "Stephanie McMahon",
        "swaps": {
            47: 50334,  # Pedigree 2 — her documented finisher (adopted from Triple H)
            46: 50416,  # Pedigree 4
            38: 11751,  # DDT 16 — signature DDT + vector
            39: 51311,  # Thesz Press 1 — Lou Thesz press signature
            40: 60305,  # Spear 10 — signature spear
            41: 42869,  # Monkey Flip 4 — signature monkey flip
            45: 58404,  # Surfboard Stretch 2 — signature surfboard
            1: 40063,   # Slap 1 — the Billion Dollar Slap (light strike)
            13: 50637,  # Hair Pull Mat Slam 1 — hair-pull snapmare closest equivalent
            52: 11787,  # Neck Snap 3 — signature neck snap
            94: 50290,  # Powerbomb 1 — signature powerbomb (carry slot)
            112: 56103,  # Foot Choke 1 — corner foot choke
        },
    },
    663: {  # Referee Chad Patton — referee base
        "template": "referee",
        "wrestler": "Referee Chad Patton",
        "swaps": {
            47: 50114,  # Rose Plant 1 — his vector (no documented finisher; he's a referee)
            46: 54105,  # Bulldog 5 — vector
            38: 54009,  # Drop Toe Hold 2 — vector
            39: 11751,  # DDT 16 — vector
            40: 11805,  # Neckbreaker 10 — vector
            41: 55211,  # Leg Breaker 1 — vector
            45: 18251,  # Neck Crank 1 — vector
        },
    },
    273: {  # Ring Bell Staff 2017 — referee base (staff template)
        "template": "referee",
        "wrestler": "Ring Bell Staff 2017",
        "swaps": {
            47: 51311,  # Thesz Press 1 — its vector (no real person; staff template)
            46: 50445,  # Snapmare & Bionic Elbow — vector
            38: 54103,  # Throwback — vector
            39: 11751,  # DDT 16 — vector
            40: 11805,  # Neckbreaker 10 — vector
            41: 55211,  # Leg Breaker 1 — vector
            45: 18251,  # Neck Crank 1 — vector
        },
    },
    274: {  # NON PLAYABLE CHARACTER (dummy slot) — referee base
        "template": "referee",
        "wrestler": "NON PLAYABLE CHARACTER",
        "swaps": {
            47: 51311, 38: 54103, 46: 50445, 39: 11751, 40: 11805,
            41: 55211, 45: 18251,
        },
    },
    276: {  # unnamed skeleton slot — referee base
        "template": "referee",
        "wrestler": None,
        "swaps": {
            47: 51311, 38: 54103, 46: 50445, 39: 11751, 40: 11805,
            41: 55211, 45: 18251,
        },
    },
}

ORIG = {
    249: "ref_249_empty.json",
    273: "orig_273_ring_bell_staff_2017.json",
    274: "orig_274_unknown.json",
    276: "orig_276_unknown.json",
    374: "orig_374_unknown.json",
    444: "orig_444_unknown.json",
    554: "orig_554_michael_cole.json",
    663: "orig_663_referee_chad_patton.json",
}

NAME_SOURCE = ("2K26 model audit wave 2 — CharProfileTable.jsfb profile names + "
               "MyGM stars table (PR #385)")

built = {}
for char_id, plan in PLANS.items():
    orig = json.load(open(os.path.join(WD, ORIG[char_id])))
    template = MANAGER if plan["template"] == "manager" else REFEREE
    tname = ("charId 1238 (Captain Lou Albano) — the shared 2K26 manager "
             "moveset, 283 slots" if plan["template"] == "manager" else
             "charId 684 (Mike Rome) — the shared 2K26 referee moveset, 220 slots")
    slots = copy.deepcopy(template["moveset_2k26_shape"]["slots"])
    by_slot = {s["slot"]: s for s in slots}
    for slot, move_id in plan["swaps"].items():
        assert slot in by_slot, f"char {char_id}: template lacks slot {slot}"
        name, var_recs = resolve(move_id)
        s = by_slot[slot]
        s["move_id"] = move_id
        s["display_name"] = name
        s["name_status"] = "named"
        s["variant_records"] = var_recs
        # situation / bannon_slots / f4 stay as the template's for this slot
    slots.sort(key=lambda s: s["slot"])
    curated = derive_curated(slots)

    out = copy.deepcopy(orig)
    out["wrestler"] = plan["wrestler"]
    out["wrestler_name_source"] = NAME_SOURCE if plan["wrestler"] else None
    out["built_moveset"] = {
        "built": "2026-11-22",
        "reason": ("2K26 ships 0 assigned slots for this charId (model audit wave 2, "
                   "empty-moveset cluster). These slots are hand-built by Bannon from "
                   "research + the game's own shared templates — they are NOT decoded "
                   "game data. The 36-vector, combo linkers, paybacks, f3/f6 are the "
                   "real decoded record, kept untouched."),
        "base_template": tname,
        "custom_slots": sorted(plan["swaps"].keys()),
        "custom_slots_note": ("Signature/finisher block (38-47) + situation-matched "
                              "slots, from public research and this character's own "
                              "decoded 36-vector. Every move is a NAMED record in "
                              "2k26-moves.json (CAMMoveData) — no invented move IDs."),
    }
    shape = out["moveset_2k26_shape"]
    shape["slots_assigned"] = len(slots)
    shape["slots"] = slots
    shape["curated_109"] = curated
    shape["curated_109_filled"] = len(curated)
    shape["note"] = (shape["note"] + " HAND-BUILT FILL (2026-11-22): 2K26 ships 0 "
                     "slots for this charId; these slots are Bannon-built from the "
                     "game's shared template + research (see built_moveset).")
    fname = ORIG[char_id].replace("orig_", "").replace("ref_249_empty.json",
                                                       "249_unknown.json")
    with open(os.path.join(OUT, fname), "w") as f:
        json.dump(out, f, indent=1)
        f.write("\n")
    built[char_id] = {"file": fname, "slots": len(slots),
                      "curated": len(curated)}
    print(f"built {char_id}: {fname} slots={len(slots)} curated={len(curated)}")

json.dump(built, open(os.path.join(OUT, "built_summary.json"), "w"), indent=1)
print("OK — 8 moveset files in out/")
