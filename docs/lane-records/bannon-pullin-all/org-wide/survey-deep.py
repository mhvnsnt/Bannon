import json, sys, base64, os, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor, as_completed

TOK = os.environ["GH_TOKEN"]
OUT = os.environ.get("OUT", "survey-deep.json")

def get(path):
    req = urllib.request.Request("https://api.github.com/" + path, headers={
        "Authorization": f"token {TOK}", "Accept": "application/vnd.github+json",
        "User-Agent": "bannon-inventory"})
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        try: body = e.read().decode()[:200]
        except Exception: body = ""
        return {"_error": f"HTTP {e.code} {body}"}
    except Exception as e:
        return {"_error": str(e)[:200]}

# jobs: ("meta", repo) | ("dir", repo, path) | ("file", repo, path, maxchars)
jobs = []
for r in ["Forge3D","ragdoll-wrestler","Physics-sandbox-playground-",
          "Funnel-and-rod-fully-interactive-physics-biomechanics-simulator-",
          "blend-physics-playground","Brutal-Fist","Infinity-Fighter",
          "texture-customizer","teardown-fire-pro","def-jam-fight-for-ny",
          "M_Unity_FreeflowCombat","doa4","ConcreteDragon2","ConcreteDragon",
          "physics-playground-pwa","Tekken3Recompiled-private"]:
    jobs.append(("meta", r))
dirs = [
    ("Physics-sandbox-playground-","src/physics"),
    ("Physics-sandbox-playground-","src/character"),
    ("Physics-sandbox-playground-","src/motion"),
    ("Physics-sandbox-playground-","third-party/kawaiiphysics"),
    ("M-Hero-Simulator-","src/customization"),
    ("M-Hero-Simulator-","src/physics"),
    ("M-Hero-Simulator-","src/lib"),
    ("Breakbones-hall-of-meat","src/physics"),
    ("Breakbones-hall-of-meat","src/game"),
    ("Core-blueprint-game","src/physics"),
    ("Infinity-Fighter","src/physics"),
    ("URBAN-MAYHEM-","Plugins/UrbanMayhemCombat"),
    ("URBAN-MAYHEM-","Godot/scripts"),
    ("ConcreteDragon2","data/customization"),
    ("ConcreteDragon2","data/movesets"),
    ("ConcreteDragon","tools/rig"),
    ("ConcreteDragon","game-3d/docs"),
    ("AshLanev2","scripts/customization"),
    ("AshLanev2","public/texture-customizer"),
    ("AshLanev2","src"),
    ("blend-physics-playground","tools/bone-physics"),
    ("blend-physics-playground","tools/character-gen"),
    ("blend-physics-playground","tools/physics-engines"),
    ("Forge3D","forge3d/body"),
    ("Forge3D","forge3d/pipelines"),
    ("Forge3D","forge3d/animation"),
    ("Forge3D","tools/partposer"),
    ("ragdoll-wrestler","content/drills"),
    ("ragdoll-wrestler","tools/partposer"),
    ("wrestling-game","moves/wrestling"),
    ("wrestling-game","models/wwf-no-mercy"),
    ("wrestlemania-xix-mod","tools/partposer"),
    ("wwe-wrestler-models","tools/no-mercy"),
    ("wwe-wrestler-models","tools/wmxix"),
    ("game-reverse-engineering","models/wrestler-hunt"),
    ("game-reverse-engineering","decomp-recomp/defjam-ffny-recomp"),
    ("game-reverse-engineering","teardown"),
    ("physics-playground-pwa","lab/core"),
    ("physics-playground-pwa","content/movesets"),
    ("physics-playground-pwa","content/mocap"),
    ("physics-playground-pwa","tools"),
    ("BioMechania","src"),
    ("BioMechania","roster/characters"),
    ("BioMechania","base-game/src"),
    ("theyard","src/yard"),
    ("SchwarzerblitzEngine","schwarzerblitz_engine/SchwarzerblitzEngine"),
    ("NightSkyEngine","Plugins/NightSkyEngine"),
    ("NightSkyEngine","Content/NightSkyEngine"),
    ("Wrestli6game-3","src/engine"),
    ("Wrestli6game-3","src/data"),
    ("Dream-Infinite-World","src/lib"),
    ("Dream-Infinite-World","src/components"),
    ("chimera-emulator-hub","3d-viewer/models"),
    ("3d-toolkit-archive","io"),
    ("TRIPPEDD-Animation-Studio","retarget"),
    ("TRIPPEDD-Animation-Studio","catalog"),
    ("pokemon-arena-3d","src"),
    ("pokemon-arena-3d","assets/models"),
    ("M_Unity_FreeflowCombat","DungeonCrawlerTest/Assets"),
    ("M.-Engine-","app/applet"),
    ("doa4","carved_models/mot"),
    ("teardown-reference-library","README.md"),
]
for repo, path in dirs:
    jobs.append(("dir", repo, path))
files = [
    ("URBAN-MAYHEM-","Docs/CHARACTER_CUSTOMIZATION_SUITE_PORT.md", 2500),
    ("ConcreteDragon2","docs/CUSTOM-CHARACTER.md", 2500),
    ("ConcreteDragon2","data/customization/README.md", 1500),
    ("BioMechania","docs/CUSTOMIZATION_SPEC.md", 2500),
    ("BioMechania","docs/MECHA_CUSTOMIZER_SPEC.md", 2000),
    ("AshLanev2","docs/CHAR_GEN.md", 2000),
    ("teardown-spore","TRANSFER-MAP.md", 2500),
    ("teardown-fire-pro","TRANSFER-MAP.md", 2500),
    ("teardown-tekken7","TRANSFER-MAP.md", 2500),
    ("teardown-shadow-of-war","TRANSFER-MAP.md", 2000),
    ("teardown-yakuza","TRANSFER-MAP.md", 2000),
    ("wrestling-game","docs/WRESTLING-ANIMATION-PIPELINE.md", 2000),
    ("texture-customizer","app.js", 1500),
    ("wh-mocap-viewer","clips/manifest.json", 1500),
    ("Forge3D","docs/ANATOMY_GATES.md", 2000),
    ("physics-playground-pwa","docs/TOP50-PULLINS.md", 2500),
    ("Brutal-Fist","docs/BANNON_GLB_INVENTORY.md", 2000),
    ("Brutal-Fist","docs/ANIMATION_RIG_PIPELINE.md", 2000),
    ("ConcreteDragon","docs/CUSTOMIZER_SUITE_CD.md", 2000),
    ("ConcreteDragon","docs/MECHANICS_HARVEST.md", 2000),
]
for repo, path, n in files:
    jobs.append(("file", repo, path, n))

def run(job):
    kind = job[0]
    if kind == "meta":
        repo = job[1]
        meta = get(f"repos/mhvnsnt/{repo}")
        if isinstance(meta, dict) and "size" in meta:
            return ("meta:" + repo, {k: meta.get(k) for k in
                ("size","language","archived","private","pushed_at","description")})
        return ("meta:" + repo, {"_error": str(meta)[:200]})
    if kind == "dir":
        _, repo, path = job
        r = get(f"repos/mhvnsnt/{repo}/contents/{path}")
        if isinstance(r, list):
            return (f"dir:{repo}/{path}", [{"name": e["name"], "type": e["type"], "size": e.get("size",0)} for e in r][:60])
        return (f"dir:{repo}/{path}", {"_error": str(r)[:200]})
    _, repo, path, n = job
    r = get(f"repos/mhvnsnt/{repo}/contents/{path}")
    if isinstance(r, dict) and "content" in r:
        try:
            return (f"file:{repo}/{path}", base64.b64decode(r["content"]).decode("utf-8","replace")[:n])
        except Exception as e:
            return (f"file:{repo}/{path}", f"(decode fail {e})")
    return (f"file:{repo}/{path}", {"_error": str(r)[:200]})

out = {}
if os.path.exists(OUT):
    try: out = json.load(open(OUT))
    except Exception: out = {}
todo = [j for j in jobs if (("meta:"+j[1]) if j[0]=="meta" else (f"dir:{j[1]}/{j[2]}" if j[0]=="dir" else f"file:{j[1]}/{j[2]}")) not in out]
print(f"resuming: {len(out)} done, {len(todo)} to go", flush=True)
with ThreadPoolExecutor(max_workers=8) as ex:
    futs = {ex.submit(run, j): j for j in todo}
    for f in as_completed(futs):
        k, v = f.result()
        out[k] = v
        json.dump(out, open(OUT, "w"), indent=1)
        print(k, "ok" if not (isinstance(v, dict) and "_error" in v) else "ERR", flush=True)
print("DONE", len(out))
