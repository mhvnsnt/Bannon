#!/usr/bin/env python3
"""Inject compact registry data into the 5 brick templates and write the
final bricks + the append helper. Authored by the sweep lane.
"""
import json, os, re, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO_ROOT = os.path.dirname(os.path.dirname(HERE))
if os.path.isdir(os.path.join(REPO_ROOT, "assets")) and os.path.isdir(os.path.join(HERE, "brick_tpl")):
    # Repo layout: this script lives in tools/2k26-everything-sweep/.
    PAYLOAD = REPO_ROOT
    TPL = os.path.join(HERE, "brick_tpl")
    BRICKDIR = os.path.join(REPO_ROOT, "tools/bricks-2k26")
else:
    # Lane workdir layout.
    SWEEP = os.path.expanduser("~/workspace/bannon-2k26-everything/sweep")
    PAYLOAD = os.path.join(SWEEP, "payload")
    TPL = os.path.join(SWEEP, "brick_tpl")
    BRICKDIR = os.path.join(PAYLOAD, "tools/bricks-2k26")
os.makedirs(BRICKDIR, exist_ok=True)

def load(p):
    with open(os.path.join(PAYLOAD, p)) as f:
        return json.load(f)

entr = load("assets/creation/wwe2k26-entrance-registry.json")
champ = load("assets/creation/wwe2k26-championship-registry.json")
mt = load("assets/matchtypes/wwe2k26-match-types.json")
cext = load("assets/creation/wwe2k26-creation-suite-extended.json")
modes = load("assets/modes/wwe2k26-modes-registry.json")

DATA = {
    "BANNON_2K26_ENTRANCE.html": {
        "motions": [[m["motion_id"], m["seconds"], m["body_clip"], m["named"]]
                    for m in entr["cae_motions"]],
        "titantrons": [[t["char_id"], t["name"], t["years"]] for t in entr["titantrons"]],
        "chases": entr["lightshow"]["chases"]["range"],
        "chaseCount": entr["lightshow"]["chases"]["count"],
        "chaseFiles": entr["lightshow"]["chases"]["files"],
        "pyroGroups": entr["pyro"]["superstar_fx_groups"],
        "pyroSample": entr["pyro"]["superstar_fx_sample"],
    },
    "BANNON_2K26_CHAMPIONSHIPS.html": {
        "belts": [[b["belt_id"], b["files"], b["mcd"], b["cacd"]] for b in champ["belts"]],
        "logoGroups": [[g["group"], g["files"], g["est_logos"]] for g in champ["logo_groups"]],
    },
    "BANNON_2K26_MATCHTYPES.html": {
        "types": [[t["id"], t["name"], t["win_conditions"]] for t in mt["match_types"]],
        "winConditions": mt["win_conditions"],
        "ruleSettings": mt["rule_settings"],
        "envSettings": mt["environment_settings"],
        "minigames": list(mt["minigames"].keys()),
    },
    "BANNON_2K26_CREATION_EXT.html": {
        "systems": [
            "Defaults: archetypes / personas / appearances (8 files)",
            "FullBodyPaintingBrushes (body-paint brushes)",
            "PartMaterialData + SuperstarHairMaterialData (materials)",
            "CameraOffsets / CameraPresets / CameraTripods + CasMenuPoseList",
            "BodyTypeMatrixData + BodyTypeThumbnails",
            "CASPartCategories + CASPartTags",
            "LicensedItemTable",
            "SampleDataGlobalRetainByCategory + SampleData.sample",
            "CorrelationControl",
            "SuperstarDataTable (CAS-to-roster link)",
            "jtables/_MasterLookupList",
            "CasGlobalData + SafeParts + _Global/Textures (60 .dds)",
            "NGSS_Setting + NGSS_Setting_FTC",
            "Male/Female pose + attire thumbnails (8 files)",
            "CASBodyAdjustments + CASBodySetDefinitions",
            "CASFaceStructure + CASFacialParts (+Templates)",
            "GeneralSettings + DefaultCASData",
        ],
        "editors": [
            {"id": "mitb", "name": "Create-A-MITB", "screens": "UI/Screens/CAMITB/CAMITB_Screens.jsfb",
             "note": "Money in the Bank briefcase designer. Data: MITB/ (2 files).",
             "fields": [{"label": "Briefcase name", "placeholder": "Money in the Bank"},
                        {"label": "Briefcase design", "placeholder": "Design id", "pending": "MITB data files"},
                        {"label": "Strap color", "placeholder": "#000000"}]},
            {"id": "video", "name": "Create-A-Video", "screens": "UI/Screens/CAVID/CAVID_Screens.jsfb",
             "note": "Custom titantron / entrance video editor. Data: CAV/ (8 files).",
             "fields": [{"label": "Video name", "placeholder": "My titantron"},
                        {"label": "Clips", "placeholder": "Clip list", "pending": "CAV data files"},
                        {"label": "Music", "placeholder": "Track", "pending": "MusicList.jsfb"}]},
            {"id": "victory", "name": "Create-A-Victory", "screens": "UI/Screens/CAVictory/CAVictoryScreens.jsfb",
             "note": "Victory celebration editor (motion + camera). Flow: CavMenuFlow.",
             "fields": [{"label": "Victory motion", "placeholder": "Motion id", "pending": "CAVictory data files"},
                        {"label": "Celebration name", "placeholder": "My victory"}]},
            {"id": "sign", "name": "Create-A-Sign", "screens": "Main-menu tile MM_Tile_Create_Sign (no dedicated UI/Screens path in the 8,073 paths)",
             "note": "Crowd-sign creator. No dedicated screen file found — likely inside CommunityCreations / image flow.",
             "fields": [{"label": "Sign text", "placeholder": "What the sign says"},
                        {"label": "Sign image", "placeholder": "Image slot", "pending": "image system"}]},
            {"id": "image", "name": "Create-An-Image", "screens": "UI/Screens/Creations/Image/ScreenList.jsfb",
             "note": "Custom image upload — 2,000 image slots in 2K26.",
             "fields": [{"label": "Image name", "placeholder": "My logo"},
                        {"label": "Upload", "placeholder": "Choose a file"}]},
            {"id": "prop", "name": "Create-A-Prop", "screens": "CAProp/ (3 files)",
             "note": "New 2K26 creation surface — only 3 data files catalogued.",
             "fields": [{"label": "Prop type", "placeholder": "Prop", "pending": "CAProp data files"},
                        {"label": "Prop name", "placeholder": "My prop"}]},
        ],
        "limits": cext["limits_2k26_official"],
        "missingSliders": cext["cas_adjacent_inventoried_unwired"]["morph_sliders_missing_in_bannon"],
    },
    "BANNON_2K26_MODES.html": {
        "universeActions": modes["universe"]["actions"],
        "mygmTables": modes["mygm"]["tables"],
        "myriseFiles": modes["myrise"]["career_files"],
        "showcaseFiles": modes["showcase"]["files_2k26"],
        "orionWorlds": modes["orion_island"]["worlds"],
        "orionQuests": modes["orion_island"]["quests"],
        "drills": modes["performance_center"]["drills"],
        "promos": ["Self", "Callout", "SelfPromoInterrupt", "IssueOpenChallenge",
                   "AcceptOpenChallenge", "PostMatchInterview", "PostMatchInterviewInterrupt"],
    },
}

for name, data in DATA.items():
    tpl = open(os.path.join(TPL, name + ".tpl")).read()
    blob = json.dumps(data, separators=(",", ":"))
    assert "__DATA_JSON__" in tpl, name
    # Two occurrences: the comment line + the var assignment. Replace only the
    # assignment; leave the comment marker line as-is for readability.
    out = tpl.replace("var DATA = __DATA_JSON__;", "var DATA = " + blob + ";", 1)
    assert "__DATA_JSON__" not in out.split("var DATA")[1], name
    dest = os.path.join(BRICKDIR, name)
    open(dest, "w").write(out)
    print(f"  {name}: {os.path.getsize(dest)/1024:.1f} KB")

# ---- append helper: byte-identical append to both engine files ----
helper = '''#!/usr/bin/env python3
"""Append the 2K26-everything bricks byte-identically to BANNON_v150.html and
BANNON_v150.src.html. Run from the repo root, on the landing branch, AFTER the
execution-risk flag is cleared (the bricks land as files under
tools/bricks-2k26/ via the API PR; this script does the engine append as a
follow-up commit). Idempotent: skips bricks whose marker is already present.
"""
import hashlib, os, sys

BRICKS = [
    "tools/bricks-2k26/BANNON_2K26_ENTRANCE.html",
    "tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html",
    "tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html",
    "tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html",
    "tools/bricks-2k26/BANNON_2K26_MODES.html",
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]

def marker(path):
    return "<!-- BANNON · " + os.path.basename(path).replace("BANNON_", "").replace(".html", "")

def main():
    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape").read()
        added = []
        for b in BRICKS:
            brick = open(b, encoding="utf-8").read()
            if marker(b) in text:
                print(f"  {eng}: already has {b}")
                continue
            if not text.endswith("\\n"):
                text += "\\n"
            text += brick
            if not brick.endswith("\\n"):
                text += "\\n"
            added.append(b)
        if added:
            open(eng, "w", encoding="utf-8", errors="surrogateescape").write(text)
            print(f"  {eng}: appended {len(added)} bricks, sha256={hashlib.sha256(text.encode('utf-8', 'surrogateescape')).hexdigest()[:16]}")
        else:
            print(f"  {eng}: no changes")
    print("done — verify with: git diff --stat + node --check on extracted scripts")

if __name__ == "__main__":
    main()
'''
open(os.path.join(BRICKDIR, "append_bricks.py"), "w").write(helper)
print("  append_bricks.py")

# ---- node --check each brick's JS ----
for name in DATA:
    html = open(os.path.join(BRICKDIR, name)).read()
    m = re.search(r"<script>(.*)</script>", html, re.S)
    js = m.group(1)
    tmp = os.path.join(SWEEP, "_check.js")
    open(tmp, "w").write(js)
    r = subprocess.run(["node", "--check", tmp], capture_output=True, text=True)
    print(f"  node --check {name}: {'OK' if r.returncode == 0 else 'FAIL ' + r.stderr[:300]}")
    if r.returncode != 0:
        sys.exit(1)
os.remove(os.path.join(SWEEP, "_check.py")) if os.path.exists(os.path.join(SWEEP, "_check.py")) else None
print("ALL BRICKS BUILT + node --check clean")
