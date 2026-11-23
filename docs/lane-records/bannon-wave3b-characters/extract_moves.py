"""Extract key moves for the wave 3b ten from real moveset data.

2K26: slots 38-39 = signatures, 40-47 = finishers (pattern holds across all
8 charIds and matches 2K's Create-A-Moveset structure). Plus dives +
submissions as key moves. Deduped by move_id, all source slots recorded.
AKI (Matt/Shane only — the two NOT in 2K26 with AKI data): Special moves +
flying/diving + strong grapples. No invented moves; names verbatim from the
source data.
"""
import json, re

LIB = "/home/hatch/workspace/bannon-2k26-movesets/out/library"
AKI = "/home/hatch/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five"

moves_lib = json.load(open(f"{LIB}/2k26-moves.json"))
for rec in moves_lib.get("moves", []):
    if rec.get("source", {}).get("move_id") == 50673:
        print("move 50673 (JKCB):", json.dumps(rec)[:400])
        break

DIVE_SITUATIONS = {"diving (top rope)", "springboard",
                   "springboard / diving", "outside dives"}
EXCLUDED_SITUATIONS = {"taunts / poses", "pins", "ring entry / exit (system)",
                       "rope climb (system)", "idle / pacing",
                       "evasion (drop down / leapfrog)",
                       "champion / challenger poses",
                       "tag-team / stereo / dual / reversals",
                       "tag-team / double-team / announce table",
                       "apron", "rope lean", "rope whip / rebound",
                       "corner", "corner / running corner"}
SUB_RE = re.compile(
    r"(armbar|clutch|crab|sharpshooter|crossface|octopus|kimura|fujiwara|"
    r"tequila sunrise|surfboard|abdominal stretch|boston crab|"
    r"full nelson|cobra clutch|gory special|romero special|"
    r"\b\w+ lock\b|\bsleeper\b(?! slam)|\bfigure ?4\b|\bcrank\b|"
    r"\bchoke\b)",
    re.IGNORECASE)

DIVE_KW = ["senton", "splash", "moonsault", "450", "630", "shooting star",
           "phoenix", "dragonrana", "swanton", "diving", "springboard",
           "plancha", "corkscrew", "top rope", "frog splash"]
SUB_KW = ["lock", "clutch", "crab", "armbar", "stretch", "choke", "hold",
          "sharpshooter", "figure", "ankle", "sleeper", "camel", "fujiwara",
          "tequila sunrise", "vice grip", "vise grip", "muta lock",
          "surfboard", "boston crab", "octopus", "crossface"]
POWER_KW = ["powerbomb", "slam", "driver", "bomb", "press", "chokeslam",
            "spinebuster", "piledriver", "suplex", "plex"]
STRIKE_KW = ["kick", "punch", "elbow", "lariat", "clothesline", "chop",
             "knee", "boot", "enzuigiri", "superkick", "forearm", "headbutt"]
CUTTER_KW = ["cutter", "ddt", "neckbreaker", "stunner", "facebuster",
             "flatliner", "twist", "destro", "rana"]

def has_kw(name, kws):
    n = name.lower()
    return any(k in n for k in kws)

def is_key_move(situation, name):
    """Tight rule: pure-aerial situations, or a genuine submission hold by
    name (never taunts/pins/system/rope moves)."""
    sit = (situation or "").lower()
    if sit in DIVE_SITUATIONS:
        return True
    if sit in EXCLUDED_SITUATIONS:
        return False
    return bool(SUB_RE.search(name))

def slot_2k26(situation, name):
    """Map a 2K26 slot to a Bannon registry slot name."""
    sit = (situation or "").lower()
    if "corner" in sit and "running" in sit:
        return "corner_running"
    if "corner" in sit:
        return "corner_strike"
    if has_kw(name, DIVE_KW):
        return "dive_top_grounded"
    if "diving" in sit or "springboard" in sit or "outside dives" in sit:
        return "dive_top_grounded"
    if SUB_RE.search(name):
        return "hold_ground_sub_1" if "ground" in sit else "hold_stand_sub_1"
    if "powerbomb" in name.lower():
        return "carry_slam"
    if "ground" in sit:
        return "ground_up_strike" if has_kw(name, STRIKE_KW) else "hold_ground_sub_1"
    if "rear" in sit:
        return "grapple_back_heavy"
    if "running" in sit and has_kw(name, STRIKE_KW):
        return "run_strike"
    if has_kw(name, STRIKE_KW) and not has_kw(name, POWER_KW + CUTTER_KW):
        return "stand_heavy_neutral"
    return "grapple_front_heavy"

def is_dive_or_sub(situation, name):
    sit = (situation or "").lower()
    if any(s in sit for s in ("diving", "springboard", "outside dives", "middle rope")):
        return True
    if "submission" in sit:
        return True
    return has_kw(name, DIVE_KW + SUB_KW)

SOURCES_2K26 = [
    ("chyna", "2k26", 839, "Chyna"),
    ("chyna", "2k26_97", 1399, "Chyna '97"),
    ("the_matador", "2k26", 1351, "Pentagon Jr."),
    ("sombra_negra", "2k26", 922, "Damian Priest"),
    ("the_titan", "2k26", 1347, "Abyss"),
    ("the_titan", "2k26_khali", 419, "Great Khali"),
    ("kiko_tanaka", "2k26", 1117, "Great Muta"),
    ("the_aerialist", "2k26", 822, "Ricochet"),
]

registry = {}
key_moves = {}
for wkey, gkey, cid, label in SOURCES_2K26:
    d = json.load(open(f"{LIB}/movesets/2k26/{cid}_unknown.json"))
    shape = d["moveset_2k26_shape"]
    picked = {}  # move_id -> entry
    for s in shape["slots"]:
        name = s.get("display_name")
        if not name:
            continue
        sit = s.get("situation") or ""
        slot_no = s["slot"]
        mid = s.get("move_id")
        kind = None
        if sit == "signatures / finishers":
            kind = "signature" if slot_no in (38, 39) else "finisher"
        elif is_key_move(sit, name):
            kind = "key"
        else:
            continue
        if mid in picked:
            # a finisher/signature slot outranks a key slot for the same move
            rank = {"key": 0, "signature": 1, "finisher": 2}
            if rank[kind] > rank[picked[mid]["kind"]]:
                picked[mid]["kind"] = kind
            picked[mid]["source_slots"].append(slot_no)
            continue
        picked[mid] = {
            "slot": slot_2k26(sit, name),
            "move": name,
            "move_id": mid,
            "source_slots": [slot_no],
            "source_situation": sit,
            "library_move": None,
            "clip": None,
            "clip_status": (f"2k26-data-only — no Bannon clip yet "
                            f"(WWE 2K26 CharMoveSetDataTable.jsfb, charId {cid})"),
            "kind": kind,
        }
    moves = sorted(picked.values(),
                   key=lambda m: ({"finisher": 0, "signature": 1, "key": 2}[m["kind"]],
                                  m["source_slots"][0]))
    src_game = ("WWE 2K26 v1.06 (FitGirl)" if gkey == "2k26"
                else f"WWE 2K26 v1.06 (FitGirl) — {label} variant")
    entry = {
        "source_game": src_game,
        "source_ref": (f"bakedfile02/Roster/CharMoveSetDataTable.jsfb, "
                       f"charId {cid} ({label}); "
                       f"{shape['slots_assigned']} of 358 slots assigned"),
        "coverage": {"slots_total": 358,
                     "slots_assigned": shape["slots_assigned"],
                     "moves_in_registry": len(moves),
                     "note": ("Finishers + signatures (slots 38-47) + top-rope / "
                              "springboard / outside dives + genuine submission "
                              "holds. The full 358-slot set stays in the "
                              "2K26 moveset library; the registry holds the "
                              "defining moves.")},
        "moves": moves,
    }
    registry.setdefault(wkey, {"movesets": {}})["movesets"][gkey] = entry
    key_moves.setdefault(wkey, {})[gkey] = {
        "char_id": cid, "label": label,
        "slots_assigned": shape["slots_assigned"],
        "moves": moves,
    }
    n_fin = sum(1 for m in moves if m["kind"] == "finisher")
    n_sig = sum(1 for m in moves if m["kind"] == "signature")
    n_key = sum(1 for m in moves if m["kind"] == "key")
    print(f"{wkey:14s} {gkey:11s} charId {cid}: {len(moves)} moves "
          f"({n_fin} fin / {n_sig} sig / {n_key} key) from {shape['slots_assigned']} slots")

# ---- AKI: Matt Hardy + Shane McMahon (not in 2K26) ----
def slot_aki(move):
    cats = " ".join(move.get("categories", [])).lower()
    row = (move.get("bannon_2k_row") or "").upper()
    kind = (move.get("bannon_2k_kind") or "").lower()
    if "flying" in cats or "diving" in cats:
        return "dive_top_grounded"
    if "turnbuckle" in cats or "corner" in cats:
        return "corner_strike"
    if row == "GROUND":
        return "ground_up_strike" if kind == "strike" else "hold_ground_sub_1"
    if "back" in cats:
        return "grapple_back_heavy"
    if kind == "strike":
        return "stand_heavy_neutral"
    return "grapple_front_heavy"

def kind_aki(move):
    # NO finisher/signature from AKI data: the Tier 0 batch does not map
    # finishers (gaps.md: finisher_of/signature_of empty for every move),
    # and the "Special" slots are misaligned — Austin's Front Special is
    # "STO 02", Kane's is "TKO", HBK's is "Super Snap Powerbomb 02",
    # Angle's is "Old Man Flop" (dmg 5). Every AKI move is kind "key".
    return "key"

AKI_INCLUDE = re.compile(
    r"strong grapple|flying attack|running diving attack|"
    r"strong attack|turnbuckle attack|turnbuckle grapple", re.IGNORECASE)
# weak grapples in any word order ("Grapple Weak", "Weak Turnbuckle Grapple",
# "Weak/strong") — but a Flying Attack is never a weak grapple, however the
# tier word reads ("Flying Attack Weak Laying Opponent" is a real dive).
AKI_EXCLUDE = re.compile(
    r"special|stolen|counter|weak grapple|grapple weak|weak/strong|"
    r"weak turnbuckle|turnbuckle grapple weak|weak arm|weak leg|"
    r"weak running|unnamed|\?\?\?", re.IGNORECASE)

SOURCES_AKI = [
    ("mokk_gnarly", "no_mercy", "nomercy/matt.json",
     "WWF No Mercy (N64, 2000)", "Matt", "0x234"),
    ("mokk_gnarly", "wm2k", "wm2k/matt_hardy.json",
     "WWF WrestleMania 2000 (N64, 1999)", "Matt Hardy", "0x404"),
    ("sam_kennedy", "no_mercy", "nomercy/shane.json",
     "WWF No Mercy (N64, 2000)", "Shane", "0x270"),
    ("sam_kennedy", "wm2k", "wm2k/shane_mcmahon.json",
     "WWF WrestleMania 2000 (N64, 1999)", "Shane McMahon", "0x41e"),
]

for wkey, gkey, path, game, label, file_id in SOURCES_AKI:
    d = json.load(open(f"{AKI}/{path}"))
    picked = {}
    for m in d["moves"]:
        name = m.get("display_name")
        if not name:
            continue
        cats = " ".join(m.get("categories", []))
        cl = cats.lower()
        is_flying = "flying attack" in cl or "diving" in cl
        if not AKI_INCLUDE.search(cats):
            continue
        if AKI_EXCLUDE.search(cats) and not is_flying:
            continue
        if "Unnamed" in (name or "") or "$" in (name or ""):
            continue
        # damage floor per game (WM2K runs a lower scale than No Mercy);
        # submission holds are exempt — holds do damage over time, dmg 0
        # is normal for them.
        dmg = m.get("damage") or 0
        floor = 10 if gkey == "no_mercy" else 5
        if dmg < floor and not SUB_RE.search(name or ""):
            continue
        key = (name, m.get("anim_file_id"))
        if key in picked:
            continue
        picked[key] = {
            "slot": slot_aki(m),
            "move": name,
            "aki_anim_file_id": m.get("anim_file_id"),
            "aki_anim_id": m.get("anim_id"),
            "aki_categories": m.get("categories"),
            "aki_damage": m.get("damage"),
            "library_move": None,
            "clip": None,
            "clip_status": (f"aki-data-only — {game} ROM moveset file {file_id}, "
                            f"anim {m.get('anim_file_id')} "
                            f"(AKI library clip_status: {m.get('clip_status')}); "
                            f"no Bannon clip linked yet"),
            "kind": kind_aki(m),
        }
    moves = sorted(picked.values(),
                   key=lambda m: ({"finisher": 0, "signature": 1, "key": 2}[m["kind"]],
                                  m["move"]))
    counts = d.get("counts", {})
    entry = {
        "source_game": game,
        "source_ref": (f"{game} ROM moveset file {file_id} ({label}); "
                       f"{counts.get('moves_distinct')} distinct moves / "
                       f"{counts.get('moves_slots')} slots"),
        "coverage": {"moves_distinct": counts.get("moves_distinct"),
                     "moves_slots": counts.get("moves_slots"),
                     "moves_in_registry": len(moves),
                     "note": ("Strong grapples + flying/diving attacks + "
                              "strong strikes. NO finisher/signature claims: "
                              "the AKI Tier 0 batch does not map finishers "
                              "(gaps.md) and its Special slots are misaligned "
                              "(Austin/Kane/HBK/Angle specials all wrong), so "
                              "Special moves are excluded entirely. The full "
                              "set stays in the AKI Tier 0 library.")},
        "moves": moves,
    }
    registry.setdefault(wkey, {"movesets": {}})["movesets"][gkey] = entry
    key_moves.setdefault(wkey, {})[gkey] = {
        "label": label, "file_id": file_id,
        "moves_distinct": counts.get("moves_distinct"),
        "moves_slots": counts.get("moves_slots"),
        "moves": moves,
    }
    n_fin = sum(1 for m in moves if m["kind"] == "finisher")
    n_sig = sum(1 for m in moves if m["kind"] == "signature")
    n_key = sum(1 for m in moves if m["kind"] == "key")
    print(f"{wkey:14s} {gkey:11s} {label}: {len(moves)} moves "
          f"({n_fin} fin / {n_sig} sig / {n_key} key) from "
          f"{counts.get('moves_distinct')} distinct")

NAMES = {
    "chyna": "Chyna", "the_matador": "The Matador",
    "sombra_negra": "Sombra Negra", "the_titan": "The Titan",
    "kiko_tanaka": "Kiko Tanaka", "the_aerialist": "The Aerialist",
    "mokk_gnarly": "Mokk Gnarly", "sam_kennedy": "Sam Kennedy",
}
for k, v in registry.items():
    v["name"] = NAMES[k]
    # name first, then movesets (match the existing registry key order)
    registry[k] = {"name": v["name"], "movesets": v["movesets"]}

# The Aerialist note: Ricochet half only
registry["the_aerialist"]["movesets"]["2k26"]["note"] = (
    "THE RICOCHET HALF ONLY. The Aerialist is the dual Ospreay/Ricochet "
    "archetype; this is Ricochet's WWE 2K26 moveset (charId 822, proven by "
    "the moveset fingerprint: 630 Senton + Vertigo + Puma Comeback + "
    "One & Only Feint + Gun Stun). Will Ospreay has NO moveset in any held "
    "game — the Ospreay half is owed, flagged in docs/characters/wave3b/"
    "the-aerialist.md.")
registry["the_titan"]["movesets"]["2k26"]["note"] = (
    "The Abyss moveset — the Titan's DEFAULT (PR #259). The Great Khali "
    "moveset is the 2k26_khali variant (same character, other attire).")
registry["chyna"]["movesets"]["2k26"]["note"] = (
    "Chyna's own moveset. Chyna is her OWN character (Mars, 2026-11-21); "
    "she is not a Melissa Kennedy attire. Melissa is the Stephanie + Chyna "
    "body-morph blend, a separate matter.")

json.dump({"wrestlers": registry},
          open("moveset_sources_additions.json", "w"), indent=1, ensure_ascii=False)
json.dump(key_moves, open("key_moves.json", "w"), indent=1, ensure_ascii=False)
print("\nwrote moveset_sources_additions.json + key_moves.json")
print("registry wrestlers:", len(registry))
