#!/usr/bin/env python3
"""Build funaki.json / suzuki.json / takahashi.json from:
- VPW2 movesets (side-by-side.json, extracted 2026-11-20)
- KoC Red FAQ/Movelist v5.0 (Jerrold Ng, Neoseeker) specials + finisher
- Wrestle Kingdom 2 character guide (SuperCheats) finishers
Each move: name, sources[] (game/origin/categories), flags, notes.
No built-from-library moves: all three have full game movesets.
"""
import json, re
from pathlib import Path

SRC = Path.home()/"workspace/koc2-vpw2-moveside/side-by-side.json"
OUT = Path.home()/"workspace/moveset-library-2k/pancrase"

def norm(n):
    return re.sub(r'[^a-z0-9]+', '', n.lower())

# KoC Red FAQ v5.0 data, transcribed verbatim from Neoseeker
# (name, edit, slot_label, position/input, flag)
KOCRED = {
 "Masakatsu Funaki": {
   "profile": {"birthday": "1969-03-13", "height_cm": 182, "weight_kg": 96, "from": "Japan"},
   "edits": ["Normal Edit", "Extra Edit"],
   "moves": [
     ("Side Ankle Lock", "Normal Edit", "Special 1", "Front Clutch [], /\\ or /\\()(PB)", "signature"),
     ("Rear Ankle Lock", "Normal Edit", "Special 2", "Front Clutch [], () or []><(PB)", "signature"),
     ("Right Hook", "Normal Edit", "Special 3", "Standing ><", "signature"),
     ("Cross Arm Lock", "Normal Edit", "Special 4", "Body Mount, () or []><(PB)", "signature"),
     ("Back Sleeper", "Normal Edit", "Finisher", "Back Mount, /\\ or /\\()(PB)", "finisher"),
     ("Side Ankle Lock", "Extra Edit", "Special 1", "Front Clutch [], /\\ or /\\()(PB)", "signature"),
     ("Rear Ankle Lock", "Extra Edit", "Special 2", "Front Clutch [], () or []><(PB)", "signature"),
     ("Palm Strike", "Extra Edit", "Special 3", "Standing ()", "signature"),
     ("Cross Arm Lock", "Extra Edit", "Special 4", "Body Mount, () or []><(PB)", "signature"),
     ("Back Sleeper", "Extra Edit", "Finisher", "Back Mount, /\\ or /\\()(PB)", "finisher"),
   ]},
 "Minoru Suzuki": {
   "profile": {"birthday": "1968-06-17", "height_cm": 178, "weight_kg": 85, "from": "Japan"},
   "edits": ["(single edit)"],
   "moves": [
     ("Cross Arm Lock", "(single edit)", "Special 2", "Body Mount, /\\ or /\\()(PB)", "signature"),
     ("Reverse Anklelock", "(single edit)", "Special 3", "Front Clutch [], () or []><(PB)", "signature"),
     ("Back Sleeper", "(single edit)", "Special 4", "Back Mount, /\\ or /\\()(PB)", "signature"),
     ("Side Anklelock", "(single edit)", "Finisher", "Front Clutch [], /\\ or /\\()(PB)", "finisher"),
   ]},
 "Yoshiki Takahashi": {
   "profile": {"birthday": "1969-03-13", "height_cm": 180, "weight_kg": 92, "from": "Japan"},
   "edits": ["Normal Edit", "Extra Edit"],
   "moves": [
     ("Uppercut Combination", "Normal Edit", "Special 2", "Front Clutch (), ()", "signature"),
     ("Right Uppercut", "Normal Edit", "Special 3", "Standing Dir+()", "signature"),
     ("Back Choke", "Normal Edit", "Special 4", "Back Mount, () or /\\ or []><(PB) or /\\()(PB)", "signature"),
     ("Front Neck Lock", "Normal Edit", "Finisher", "Standing []><(PB)", "finisher"),
     ("Punch and Knee Combination", "Extra Edit", "Special 1", "Front Clutch (), /\\ or []><(PB) or /\\()(PB)", "signature"),
     ("Right Hook", "Extra Edit", "Special 3", "Standing >< or Dir+()", "signature"),
     ("Back Choke", "Extra Edit", "Special 4", "Back Mount, () or /\\ or []><(PB) or /\\()(PB)", "signature"),
     ("Front Neck Lock", "Extra Edit", "Finisher", "Standing []><(PB)", "finisher"),
   ]},
}

# Wrestle Kingdom 2 (PS2, 2007) character guide data (SuperCheats)
WK2 = {
 "Masakatsu Funaki": [
   ("Palm-strikes", "Finisher", "Front, Standing", "finisher"),
   ("Choke Sleeper", "Super Finishing Hold", "Opponent Face-Down, Lying", "finisher"),
 ],
 "Minoru Suzuki": [
   ("Minoru Special 2", "Finisher", "Front, Standing", "finisher"),
   ("Wrist Clutch Fisherman Buster", "Super Finishing Hold", "Front, Standing", "finisher"),
 ],
}

# KoC Red category mapping: FAQ position -> 2K-style category label
def kocred_category(position):
    p = position.lower()
    if "body mount" in p or "back mount" in p: return "Grounded Submission"
    if "front clutch" in p: return "Front Grapple"
    if "standing" in p: return "Standing Strike"
    if "run" in p: return "Running Strike"
    return "KoC Red Special"

def main():
    d = json.load(open(SRC))
    by_name = {w["name"]: w for w in d["wrestlers"]}
    fnames = {"Masakatsu Funaki": "funaki.json",
              "Minoru Suzuki": "suzuki.json",
              "Yoshiki Takahashi": "takahashi.json"}
    for name, fname in fnames.items():
        w = by_name[name]
        v = w["vpw2"]
        moves = {}  # norm-name -> entry
        def add_move(mname, source):
            k = norm(mname)
            if k not in moves:
                moves[k] = {"name": mname, "sources": [], "flags": [], "notes": ""}
            moves[k]["sources"].append(source)
            return moves[k]
        # --- VPW2 ---
        for slug, m in sorted(v["moves"].items()):
            flags = []
            if m["name"] in v["special_grapple_moves"]:
                flags.append("vpw2_special_grapple")
            e = add_move(m["name"], {
                "game": "Virtual Pro Wrestling 2",
                "game_short": "VPW2",
                "platform": "Nintendo 64",
                "year": 2000,
                "origin": f"VPW2 slot {v['slot']}",
                "categories": m["categories"],
            })
            for f in flags:
                if f not in e["flags"]: e["flags"].append(f)
        # --- KoC Red FAQ ---
        kr = KOCRED[name]
        for (mname, edit, slot_label, position, flag) in kr["moves"]:
            e = add_move(mname, {
                "game": "King of Colosseum Red",
                "game_short": "KoC Red",
                "platform": "PlayStation 2",
                "year": 2002,
                "origin": f"KoC Red FAQ v5.0 — {edit} {slot_label} ({position})",
                "categories": [kocred_category(position)],
            })
            if flag not in e["flags"]: e["flags"].append(flag)
            if "KoC Red" not in e["notes"]:
                e["notes"] = (e["notes"] + " " if e["notes"] else "") + \
                    f"KoC Red {edit} {slot_label}."
        # --- Wrestle Kingdom 2 ---
        for (mname, slot_label, position, flag) in WK2.get(name, []):
            e = add_move(mname, {
                "game": "Wrestle Kingdom 2",
                "game_short": "WK2",
                "platform": "PlayStation 2",
                "year": 2007,
                "origin": f"WK2 character guide — {slot_label} ({position})",
                "categories": ["Finisher" if flag == "finisher" else "Signature"],
            })
            if flag not in e["flags"]: e["flags"].append(flag)
        move_list = sorted(moves.values(), key=lambda e: e["name"].lower())
        n_vpw2 = sum(1 for e in move_list if any(s["game_short"]=="VPW2" for s in e["sources"]))
        n_kocred = sum(1 for e in move_list if any(s["game_short"]=="KoC Red" for s in e["sources"]))
        n_wk2 = sum(1 for e in move_list if any(s["game_short"]=="WK2" for s in e["sources"]))
        doc = {
          "wrestler": name,
          "promotion": "Pancrase",
          "style": "shoot",
          "profile": kr["profile"],
          "identity_note": "Masakatsu Funaki (Pancrase co-founder) is NOT Shoichi Funaki (WWE cruiserweight)."
            if name == "Masakatsu Funaki" else "",
          "koc2_status": "No KoC2 moveset — Pancrase roster cut late in KoC2 development.",
          "sources_summary": {
            "vpw2_slot": v["slot"],
            "vpw2_moves_total": v["moves_total"],
            "vpw2_named_distinct": v["moves_named_distinct"],
            "vpw2_special_grapples": v["special_grapple_moves"],
            "koc_red_edits": kr["edits"],
            "counts": {"total_distinct_moves": len(move_list),
                       "from_vpw2": n_vpw2, "from_koc_red_faq": n_kocred,
                       "from_wk2_guide": n_wk2},
          },
          "built_moves": [],
          "built_moves_note": "No moves built from the pooled library: all three wrestlers have full "
            "game movesets (VPW2) plus KoC Red signature/finisher data, so no invented moves were needed.",
          "moves": move_list,
        }
        json.dump(doc, open(OUT/fname, "w"), indent=1, ensure_ascii=False)
        print(fname, "total", len(move_list), "vpw2", n_vpw2, "kocred", n_kocred, "wk2", n_wk2)

if __name__ == "__main__":
    main()
