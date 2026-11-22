#!/usr/bin/env python3
"""Build the side-by-side move viewer's compact data file from K2's
per-move JSONs (assets/moves/ik/2k/<move_id>.json, PR #142).

Output: viewer_data.json — one compact record per move with the sampled
keyframe joint positions (22-bone lean skeleton, cm, up = -Y, no root
motion), coverage, Bannon-side clip ref, and confirmation flags.

The viewer HTML embeds this same JSON so it works from a single file
(file:// fetch of a sibling JSON is blocked by browser CORS).
"""
import json, glob, os, sys

SRC = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/out/ik/2k")
OUT = sys.argv[1] if len(sys.argv) > 1 else "viewer_data.json"

BONES = ["J_Hips", "J_Spine1", "J_Spine2", "J_Chest", "J_Neck", "J_Head",
         "J_Clavicle_L", "J_Shoulder_L", "J_Elbow_L", "J_Wrist_L",
         "J_Clavicle_R", "J_Shoulder_R", "J_Elbow_R", "J_Wrist_R",
         "J_Leg_L", "J_Knee_L", "J_Foot_L", "J_Toe_L",
         "J_Leg_R", "J_Knee_R", "J_Foot_R", "J_Toe_R"]
# parent index per bone (-1 = root)
PARENTS = [-1, 0, 1, 2, 3, 4, 3, 6, 7, 8, 3, 10, 11, 12, 0, 14, 15, 16, 0, 18, 19, 20]

def pack_perf(perf):
    """Compact one performer's FK: [frame, t_s, incl, yaw, flat 66 coords]."""
    if not perf:
        return None
    react = perf.get("reaction") or {}
    kfs = []
    for kf in perf["keyframes"]:
        j = kf["joints_cm"]
        flat = []
        for b in BONES:
            p = j[b]
            flat.extend([round(p[0], 1), round(p[1], 1), round(p[2], 1)])
        kfs.append([kf["frame"], round(kf["t_s"], 2),
                    round(kf["spine_inclination_deg"], 1),
                    round(kf["facing_yaw_deg"], 1), flat])
    return {
        "frames": perf["frames"],
        "dur": perf["duration_s"],
        "flip": bool(perf.get("hips_root_frame_flip_applied")),
        "rfa": bool(perf.get("root_frame_ambiguous")),
        "fall": react.get("fall_onset_frame"),
        "maxf": react.get("max_inclination_frame"),
        "maxincl": react.get("max_inclination_deg"),
        "end": react.get("end_state"),
        "kf": kfs,
    }

moves = []
for path in sorted(glob.glob(os.path.join(SRC, "*.json"))):
    d = json.load(open(path))
    if "move_id" not in d:
        continue
    dt = d.get("datatable_ref") or {}
    sgc = d.get("source_game_clips") or {}
    ban = d.get("bannon_clip") or {}
    mcm = ban.get("move_clip_map") or {}
    mapping = d.get("mapping") or {}
    ik = d.get("ik") or {}
    flags = d.get("flags") or []
    moves.append({
        "id": d["move_id"],
        "name": d.get("display_name"),
        "base": d.get("base_name"),
        "cov": d.get("coverage"),
        "cls": dt.get("move_class"),
        "pos": dt.get("from_position"),
        "ek": dt.get("engine_key"),
        "desc": dt.get("description"),
        "gap": d.get("gap_reason"),
        "src": ({
            "motion": sgc.get("motion"),
            "name": sgc.get("motion_name"),
            "var": sgc.get("variant"),
            "frames": (sgc.get("attacker") or {}).get("frames"),
            "dur": (sgc.get("attacker") or {}).get("duration_s"),
            "solo": bool(sgc.get("solo")),
            "take": (sgc.get("attacker") or {}).get("take"),
        } if d.get("source") else None),
        "ban": {
            "status": ban.get("status"),
            "lib": [{
                "wrestler": r.get("wrestler"), "moveset": r.get("moveset"),
                "slot": r.get("slot"), "move": r.get("move"),
                "clip": r.get("clip"), "recv": r.get("recv"),
                "kind": r.get("kind"),
            } for r in (ban.get("library_move_refs") or [])],
            "map": ({
                "clip": mcm.get("clip"), "engine": mcm.get("engine"),
                "score": mcm.get("score"),
            } if mcm else None),
        },
        "flags": flags,
        "amb": bool(mapping.get("ambiguous")),
        "tied": mapping.get("tied") or [],
        "note": mapping.get("note"),
        "shared": d.get("shared_motion_with") or [],
        "collide": d.get("name_collisions") or [],
        "att": pack_perf(ik.get("attacker")),
        "recv": pack_perf(ik.get("receiver")),
    })

data = {
    "meta": {
        "generated": "2026-11-19",
        "source": "K2 2K move study, Bannon PR #142, branch muse/k2-2k-move-study",
        "moves": len(moves),
        "coverage": {c: sum(1 for m in moves if m["cov"] == c) for c in ("full", "partial", "gap")},
        "bannon": {s: sum(1 for m in moves if m["ban"]["status"] == s) for s in ("wired", "mapped", "none")},
        "notes": [
            "Joint positions in cm, file coords: up = -Y, ground Y = 0.",
            "NO ROOT MOTION: J_Hips Part B is undecoded, so figures animate in place; hips height is constant and attacker/receiver relative positioning is unavailable.",
            "Knee angles read ~straight (knee blocks undecoded).",
            "Bannon-side skeletons are not wired yet: no Bannon clip has joint data in this lane. The Bannon panel shows the clip ref + status until K1/AKI FK (or clip JSONs) land.",
        ],
    },
    "bones": BONES,
    "parents": PARENTS,
    "moves": moves,
}

with open(OUT, "w") as f:
    json.dump(data, f, separators=(",", ":"), ensure_ascii=False)

n_kf = sum(len(m["att"]["kf"]) + len(m["recv"]["kf"]) for m in moves
           if m["att"] and m["recv"]) + sum(
           len(m["att"]["kf"]) for m in moves if m["att"] and not m["recv"])
print(f"moves={len(moves)} keyframes={n_kf} size={os.path.getsize(OUT)/1024:.0f} KB -> {OUT}")
# screenshot picks
both_rfa = [m["id"] for m in moves if m["att"] and m["recv"]
            and m["att"]["rfa"] and m["recv"]["rfa"]]
print("both-performer root-frame-ambiguous:", both_rfa[:10])
print("wired:", [m["id"] for m in moves if m["ban"]["status"] == "wired"])
print("none:", [m["id"] for m in moves if m["ban"]["status"] == "none"])
