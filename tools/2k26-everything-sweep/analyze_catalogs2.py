#!/usr/bin/env python3
"""Sweep inventory v2: full CAK-catalog analysis with correct sizes and
fine-grained feature areas. Authored by the 2k26-everything sweep lane.
Reads only gzipped JSON catalogs (text path/size metadata, no game files).
"""
import gzip, json, os, re
from collections import Counter, defaultdict

CATDIR = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26")
OUTDIR = os.path.expanduser("~/workspace/bannon-2k26-everything/sweep")

def load(n):
    with gzip.open(os.path.join(CATDIR, f"bakedfile{n}-catalog.json.gz"), "rt") as f:
        d = json.load(f)
    return d["files"] if isinstance(d, dict) else d

entries = []  # (cak, name, expandedSize, type)
for n in ["01", "02", "03", "50", "52"]:
    for e in load(n):
        entries.append((n, e.get("name", ""), e.get("expandedSize", 0) or 0, e.get("type", "")))

print(f"total entries: {len(entries)}  total expanded: {sum(s for _,_,s,_ in entries)/1073741824:.2f} GB")

# --- top folders with sizes ---
top = defaultdict(lambda: [0, 0])
for n, p, s, t in entries:
    k = p.split("/")[0]
    top[k][0] += 1
    top[k][1] += s
print("\nTOP FOLDERS (count, expanded MB):")
for k, (c, s) in sorted(top.items(), key=lambda kv: -kv[1][0]):
    print(f"  {k}: {c} files, {s/1048576:.1f} MB")

# --- feature areas: first-match-wins, ordered specific -> general ---
AREAS = [
    ("entrance_cae", r"(?i)cutscene/caeadvanced|animation/caeadvanced|/cae[^a-z]|caescreens|caescreenflow|entrance"),
    ("cutscene_story", r"(?i)^cutscene/"),
    ("championship_belts", r"(?i)^belts/|championship|/cac[^a-z]|sideplate|mitb|briefcase"),
    ("logos", r"(?i)^logo/"),
    ("match_types_rules", r"(?i)matchtypes|ruletype|match_?rule|gamerule|matchdata|matchcreator|custommatch|disabledsettings"),
    ("universe", r"(?i)universe"),
    ("mygm", r"(?i)mygm|gmmode"),
    ("myrise_career", r"(?i)myrise|mycareer|myplayer|features/promo"),
    ("myfaction", r"(?i)myfaction"),
    ("showcase", r"(?i)showcase"),
    ("tournament", r"(?i)tournament"),
    ("orion_island", r"(?i)orion|island|pedestrians"),
    ("community_creations", r"(?i)communitycreation"),
    ("online", r"(?i)online|lobby|leaderboard|^network/"),
    ("create_video_victory", r"(?i)cavid|victory|createsign|/sign"),
    ("movies_titantron", r"(?i)^movies/"),
    ("lightshow_pyro", r"(?i)^lightshow/|^particle/"),
    ("audio_commentary", r"(?i)^audio/|^sound/|commentary|music|jukebox|customplaylist"),
    ("settings_options", r"(?i)option|setting|accessib|graphicsetting|inputsetting|control"),
    ("tutorial_ftue", r"(?i)ftue|tutorial|performancecenter"),
    ("highlight_reel", r"(?i)highlight|replay"),
    ("store_dlc", r"(?i)store|purchasable|dlc|locker|ringsidepass"),
    ("creation_cas", r"(?i)^cas/|cawsuperstar"),
    ("creation_cam", r"(?i)/cam/|createmoveset"),
    ("creation_caa", r"(?i)/caa/|createarena"),
    ("creation_show", r"(?i)createshow"),
    ("movesets_moves", r"(?i)moveset|movedata|cammove|attackdata|combos"),
    ("characters_models", r"(?i)^characters/|\.mcd|attire"),
    ("animation", r"(?i)^animation/|\.clips|\.adefs"),
    ("arena_stadium", r"(?i)^arena/|stadium"),
    ("audience_crowd", r"(?i)^audience/"),
    ("props", r"(?i)^props/"),
    ("environment", r"(?i)^environment/"),
    ("features_other", r"(?i)^features/"),
    ("ui_general", r"(?i)^ui/"),
    ("sdb_database", r"(?i)/sdb/|\.sdb"),
    ("gameplay_tables", r"(?i)^gameplay/|^sharedgameplay/"),
    ("roster_profiles", r"(?i)^roster/|charprofile|superstardata"),
    ("ai_systems", r"(?i)^ai/|^animsystem/|^ghostwriter/|^havok/"),
    ("state_machine", r"(?i)^statemachine/"),
    ("misc", r".*"),
]
AREA_RE = [(a, re.compile(rx)) for a, rx in AREAS]

def area_of(p):
    for a, rx in AREA_RE:
        if rx.search(p):
            return a
    return "misc"

by_area = defaultdict(list)
for n, p, s, t in entries:
    by_area[area_of(p)].append((n, p, s, t))

summary = {}
print("\nFEATURE AREAS (count, expanded MB, CAKs, top types):")
for a, _ in AREAS:
    items = by_area.get(a, [])
    if not items:
        continue
    total = sum(s for *_, s, t in [(n, p, s, t) for n, p, s, t in items])
    types = Counter(t for _, _, _, t in items)
    by_cak = Counter(n for n, _, _, _ in items)
    summary[a] = {"count": len(items), "expanded_mb": round(total/1048576, 1),
                  "by_cak": dict(sorted(by_cak.items())), "types": dict(types.most_common(8))}
    print(f"  {a}: {len(items)} files, {total/1048576:.1f} MB, caks={dict(sorted(by_cak.items()))}, types={dict(types.most_common(5))}")

with open(os.path.join(OUTDIR, "catalog_area_summary.json"), "w") as f:
    json.dump({"total_entries": len(entries),
               "total_expanded_gb": round(sum(s for _,_,s,_ in entries)/1073741824, 2),
               "top_folders": {k: {"count": c, "expanded_mb": round(s/1048576, 1)} for k, (c, s) in sorted(top.items(), key=lambda kv: -kv[1][0])},
               "areas": summary}, f, indent=1, sort_keys=True)

with open(os.path.join(OUTDIR, "catalog_by_area.txt"), "w") as f:
    for a, _ in AREAS:
        items = sorted(by_area.get(a, []))
        if not items:
            continue
        f.write(f"\n===== {a} ({len(items)} files) =====\n")
        for n, p, s, t in items:
            f.write(f"  [{n}] {p} ({s} B, {t})\n")

# --- targeted extracts for wiring payloads ---
def dump(name, pred, limit=None):
    items = sorted([(n, p, s) for n, p, s, t in entries if pred(p)])
    with open(os.path.join(OUTDIR, name), "w") as f:
        f.write(f"# {name} — {len(items)} files\n")
        for n, p, s in items[:limit] if limit else items:
            f.write(f"[{n}] {p} ({s} B)\n")
    print(f"  {name}: {len(items)}")
    return items

print("\nTARGETED EXTRACTS:")
dump("extract_belts.txt", lambda p: p.startswith("Belts/"))
dump("extract_movies_ss.txt", lambda p: p.startswith("Movies/SS/"))
dump("extract_lightshow.txt", lambda p: p.startswith("LightShow/"))
dump("extract_logo_cac.txt", lambda p: p.startswith("Logo/CAC/"))
dump("extract_caeadvanced.txt", lambda p: p.startswith("Cutscene/CaeAdvanced/"))
dump("extract_cutscene_assembly.txt", lambda p: p.startswith("Cutscene/CutsceneAssembly/"))
dump("extract_features.txt", lambda p: p.startswith("Features/"))
dump("extract_gmmode.txt", lambda p: p.startswith("GMMode/"))
dump("extract_gameplay.txt", lambda p: p.startswith("Gameplay/"))
dump("extract_matchcreator.txt", lambda p: p.startswith("MatchCreator/"))
dump("extract_audio.txt", lambda p: p.startswith("Audio/") or p.startswith("sound/"))
dump("extract_sdb.txt", lambda p: "/Sdb/" in p or p.startswith("Sdb/"))
dump("extract_orion.txt", lambda p: p.startswith("Orion/") or "/Orion/" in p)
dump("extract_particle.txt", lambda p: p.startswith("Particle/"))
dump("extract_props.txt", lambda p: p.startswith("Props/"))
dump("extract_audience.txt", lambda p: p.startswith("Audience/"))
dump("extract_roster.txt", lambda p: p.startswith("Roster/"))
dump("extract_createshow.txt", lambda p: p.startswith("CreateShow/"))
dump("extract_ui_screens.txt", lambda p: p.startswith("UI/Screens/"))
dump("extract_bakedfile50.txt", lambda p: False)  # placeholder replaced below
# bakedfile50 + 52 listings by cak
with open(os.path.join(OUTDIR, "extract_bakedfile50.txt"), "w") as f:
    items = sorted([(p, s) for n, p, s, t in entries if n == "50"])
    f.write(f"# bakedfile50 — {len(items)} files\n")
    for p, s in items:
        f.write(f"{p} ({s} B)\n")
print("  extract_bakedfile50.txt:", len([1 for n,_,_,_ in entries if n=='50']))
with open(os.path.join(OUTDIR, "extract_bakedfile52_top.txt"), "w") as f:
    c = Counter(p.split("/")[0] for n, p, s, t in entries if n == "52")
    f.write(f"# bakedfile52 top folders\n")
    for k, v in c.most_common(30):
        f.write(f"{k}: {v}\n")
print("done")
