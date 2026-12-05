#!/usr/bin/env python3
"""Round-3 S3 remainder survey: read-only GitHub fetches (bulk, frugal).
Loads the PAT the same way api_push.py/gh_check.py do. NEVER prints the token.
Saves trees under survey/round3/_trees/ for reuse.
"""
import os, sys, json, urllib.request, urllib.error

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")

TOKEN = load_token()
API = "https://api.github.com"
OUT = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/_trees")
os.makedirs(OUT, exist_ok=True)
CALLS = [0]

def req(path):
    CALLS[0] += 1
    r = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round3-s3",
    })
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            return resp.status, json.load(resp)
    except urllib.error.HTTPError as e:
        try:
            body = json.load(e)
        except Exception:
            body = {"message": str(e)}
        return e.code, body

def main():
    out = {}
    # 1. Heads (4 calls)
    heads = {}
    for repo, branch in [("mhvnsnt/Bannon", "main"),
                         ("mhvnsnt/Bannon", "muse/web-upgrade"),
                         ("mhvnsnt/Bannon", "muse/wrestling-arcade"),
                         ("mhvnsnt/western-heart", "main")]:
        s, d = req(f"/repos/{repo}/branches/{branch}")
        heads[f"{repo}@{branch}"] = d["commit"]["sha"] if s == 200 else f"ERROR {s}"
        print(f"HEAD {repo}@{branch} {heads[f'{repo}@{branch}'][:12] if s==200 else heads[f'{repo}@{branch}']}")
    out["heads"] = heads

    # 2. Small-repo origin mains + compare vs local (4 calls)
    for repo, local in [("mhvnsnt/steam-games-list", "30e5e4a718122837cddf1ad99f7cd15b42a30371"),
                        ("mhvnsnt/wrestling-game", "e1702afd675452650953a8a47542bf18a69d65ca")]:
        s, d = req(f"/repos/{repo}/branches/main")
        origin = d["commit"]["sha"] if s == 200 else f"ERROR {s}"
        print(f"ORIGIN {repo}@main {origin[:12] if s==200 else origin} local={local[:10]}")
        out[f"{repo}@main"] = origin
        if s == 200 and origin != local:
            s2, d2 = req(f"/repos/{repo}/compare/{local}...{origin}")
            if s2 == 200:
                print(f"  compare: ahead_by={d2['ahead_by']} behind_by={d2['behind_by']} status={d2['status']} total_commits={d2['total_commits']}")
                out[f"{repo} compare"] = {"ahead_by": d2["ahead_by"], "behind_by": d2["behind_by"],
                                          "status": d2["status"],
                                          "commits": [(c["sha"][:10], c["commit"]["message"][:80]) for c in d2.get("commits", [])]}
            else:
                print(f"  compare ERROR {s2}: {d2}")
        elif s == 200:
            print("  local == origin (up to date)")
            out[f"{repo} compare"] = "up-to-date"

    # 3. joemashups manifests on web-upgrade + main (4 calls)
    for ref in ("muse/web-upgrade", "main"):
        s, d = req(f"/repos/mhvnsnt/Bannon/contents/docs/joemashups-pull?ref={ref}")
        if s == 200:
            names = [e["name"] for e in d]
            print(f"joemashups-pull on {ref}: {names}")
            out[f"joemashups-pull@{ref}"] = names
        else:
            print(f"joemashups-pull on {ref}: ERROR {s} {d.get('message')}")
            out[f"joemashups-pull@{ref}"] = f"ERROR {s}"
        s, d = req(f"/repos/mhvnsnt/Bannon/contents/docs/gta-mods-manifest.tsv?ref={ref}")
        if s == 200:
            print(f"gta-mods-manifest.tsv on {ref}: PRESENT size={d.get('size')} sha={d.get('sha','')[:10]}")
            out[f"gta-mods-manifest@{ref}"] = {"size": d.get("size"), "sha": d.get("sha")}
        else:
            print(f"gta-mods-manifest.tsv on {ref}: {s} {d.get('message')}")
            out[f"gta-mods-manifest@{ref}"] = f"{s} {d.get('message')}"

    # 4. Bannon arcade full recursive tree (1 call) — for app-copy re-verify
    arcade_head = heads["mhvnsnt/Bannon@muse/wrestling-arcade"]
    s, d = req(f"/repos/mhvnsnt/Bannon/git/trees/{arcade_head}?recursive=1")
    if s == 200:
        print(f"arcade tree: truncated={d.get('truncated')} entries={len(d.get('tree', []))}")
        out["arcade_tree"] = {"truncated": d.get("truncated"), "entries": len(d.get("tree", [])), "head": arcade_head}
        with open(os.path.join(OUT, f"bannon_arcade_full_{arcade_head[:10]}.json"), "w") as f:
            json.dump(d, f)
    else:
        print(f"arcade tree ERROR {s}: {str(d)[:300]}")
        out["arcade_tree"] = f"ERROR {s}"

    # 5. WH root contents + teardown/king-of-colosseum-2/ contents (2 calls)
    s, d = req("/repos/mhvnsnt/western-heart/contents/?ref=main")
    if s == 200:
        names = [(e["name"], e["type"]) for e in d]
        print(f"WH root: {names}")
        out["wh_root"] = names
    else:
        print(f"WH root ERROR {s}")
        out["wh_root"] = f"ERROR {s}"
    s, d = req("/repos/mhvnsnt/western-heart/contents/teardown/king-of-colosseum-2?ref=main")
    if s == 200:
        names = [(e["name"], e["type"]) for e in d]
        print(f"WH teardown/king-of-colosseum-2: {names}")
        out["wh_koc2"] = names
    else:
        print(f"WH teardown/king-of-colosseum-2: {s} {d.get('message')}")
        out["wh_koc2"] = f"{s} {d.get('message')}"

    # 6. WH teardown/urban-reign top level (1 call) — dest check for urban-reign clips
    s, d = req("/repos/mhvnsnt/western-heart/contents/teardown/urban-reign?ref=main")
    if s == 200:
        names = [(e["name"], e["type"]) for e in d]
        print(f"WH teardown/urban-reign: {names}")
        out["wh_urban_reign"] = names
    else:
        print(f"WH teardown/urban-reign: {s} {d.get('message')}")
        out["wh_urban_reign"] = f"{s} {d.get('message')}"

    with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/remainder/fetch_results.json"), "w") as f:
        json.dump(out, f, indent=1)
    print(f"TOTAL API CALLS: {CALLS[0]}")

if __name__ == "__main__":
    main()
