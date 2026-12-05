#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 2: fetch FRESH repo trees (read-only).
PAT pattern from gh_check.py; token never printed. Bulk tree fetches only.
Budget guard: MAX_CALLS. A 429/rate-limit 403 is a HARD STOP (no retry).
Saves trees under workdir/_trees/ + fetch_log.json."""
import os, sys, json, urllib.request, urllib.error, time

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
TREES = os.path.join(W, "_trees")
os.makedirs(TREES, exist_ok=True)
MAX_CALLS = 95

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
CALLS = [0]
LOG = {"calls": 0, "trees": {}, "errors": [], "heads": {}}

class RateStop(Exception):
    pass

def req(path):
    if CALLS[0] >= MAX_CALLS:
        raise RateStop(f"call budget {MAX_CALLS} reached at {path}")
    CALLS[0] += 1
    r = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round3-inventory",
    })
    try:
        with urllib.request.urlopen(r, timeout=180) as resp:
            return resp.status, json.load(resp)
    except urllib.error.HTTPError as e:
        try:
            body = json.load(e)
        except Exception:
            body = {"message": str(e)}
        if e.code in (429, 403) and "rate limit" in str(body).lower():
            raise RateStop(f"rate limit at {path}: {body}")
        return e.code, body

def save(name, data):
    with open(os.path.join(TREES, name), "w") as f:
        json.dump(data, f)

def tree_entries(d):
    return [e for e in d.get("tree", []) if e.get("type") == "blob"]

def fetch_tree(repo, sha, name, recursive=True):
    """Fetch one tree; if recursive returns truncated, recurse per-subdir."""
    q = "?recursive=1" if recursive else ""
    s, d = req(f"/repos/{repo}/git/trees/{sha}{q}")
    if s != 200:
        LOG["errors"].append(f"{name}: HTTP {s} {str(d)[:200]}")
        print(f"  !! {name}: HTTP {s}")
        return None
    if d.get("truncated"):
        print(f"  .. {name}: TRUNCATED, recursing into subdirs")
        LOG["trees"][name] = {"truncated": True, "recursed": True}
        blobs = {}
        # non-recursive listing of this tree to get subdir SHAs
        s2, d2 = req(f"/repos/{repo}/git/trees/{sha}")
        if s2 != 200:
            LOG["errors"].append(f"{name} subdir listing: HTTP {s2}")
            return None
        for e in d2.get("tree", []):
            if e["type"] == "blob":
                blobs[e["path"]] = e["sha"]
            elif e["type"] == "tree":
                sub = fetch_tree(repo, e["sha"], f"{name}/{e['path']}", recursive=True)
                if sub:
                    for p, sh in sub.items():
                        blobs[f"{e['path']}/{p}"] = sh
        save(name.replace("/", "__") + ".json", {"blobmap": blobs})
        LOG["trees"][name]["entries"] = len(blobs)
        return blobs
    blobs = {e["path"]: e["sha"] for e in tree_entries(d)}
    save(name.replace("/", "__") + ".json", d)
    LOG["trees"][name] = {"truncated": False, "entries": len(blobs)}
    print(f"  ok {name}: {len(blobs)} blobs truncated=False")
    return blobs

def subdir_sha(repo, parent_sha, wanted):
    """Non-recursive listing of parent tree; return {name: sha} for wanted subdirs."""
    s, d = req(f"/repos/{repo}/git/trees/{parent_sha}")
    if s != 200:
        LOG["errors"].append(f"listing {parent_sha[:10]}: HTTP {s}")
        return {}
    out = {}
    for e in d.get("tree", []):
        if e["path"] in wanted and e["type"] == "tree":
            out[e["path"]] = e["sha"]
    return out

def main():
    # 0. rate check
    s, d = req("/rate_limit")
    core = d["resources"]["core"]
    print(f"rate: remaining={core['remaining']} limit={core['limit']} reset={core['reset']}")
    LOG["rate_start"] = core["remaining"]
    if core["remaining"] < 600:
        print("RATE TOO LOW — aborting fetch, will fall back to saved trees")
        LOG["errors"].append("rate below 600 at start")
        json.dump(LOG, open(os.path.join(W, "fetch_log.json"), "w"), indent=1)
        return

    # 1. heads
    heads = {}
    for repo, branch in [("mhvnsnt/Bannon", "main"),
                         ("mhvnsnt/Bannon", "muse/web-upgrade"),
                         ("mhvnsnt/Bannon", "muse/wrestling-arcade"),
                         ("mhvnsnt/western-heart", "main")]:
        s, d = req(f"/repos/{repo}/branches/{branch}")
        heads[f"{repo}@{branch}"] = d["commit"]["sha"] if s == 200 else f"ERROR {s}"
        print(f"HEAD {repo}@{branch} {heads[f'{repo}@{branch}'][:12]}")
    LOG["heads"] = heads

    # 2. Bannon arcade full recursive tree
    print("== Bannon arcade full tree ==")
    fetch_tree("mhvnsnt/Bannon", heads["mhvnsnt/Bannon@muse/wrestling-arcade"],
               "Bannon__arcade_full")

    # 3. Bannon web-upgrade targeted subtrees
    print("== Bannon web-upgrade targeted subtrees ==")
    wu_head = heads["mhvnsnt/Bannon@muse/web-upgrade"]
    root = subdir_sha("mhvnsnt/Bannon", wu_head, {"docs", "assets", "tools"})
    docs = subdir_sha("mhvnsnt/Bannon", root["docs"],
                      {"godwithin-sources", "northstars", "evidence",
                       "2k26-newer-models", "expanded-moves-pull",
                       "grok-declined-items", "hunts", "joemashups-pull"}) if "docs" in root else {}
    ev = subdir_sha("mhvnsnt/Bannon", docs["evidence"], {"vm-sweep-2026-11-21"}) if "evidence" in docs else {}
    assets = subdir_sha("mhvnsnt/Bannon", root["assets"], {"moves"}) if "assets" in root else {}
    moves = subdir_sha("mhvnsnt/Bannon", assets["moves"], {"vpw2-koc2"}) if "moves" in assets else {}
    tools = subdir_sha("mhvnsnt/Bannon", root["tools"], {"pac-toolchain", "godwithin-we-dw"}) if "tools" in root else {}
    targets = [
        ("docs/godwithin-sources", docs.get("godwithin-sources")),
        ("docs/northstars", docs.get("northstars")),
        ("docs/evidence/vm-sweep-2026-11-21", ev.get("vm-sweep-2026-11-21")),
        ("docs/2k26-newer-models", docs.get("2k26-newer-models")),
        ("docs/expanded-moves-pull", docs.get("expanded-moves-pull")),
        ("docs/grok-declined-items", docs.get("grok-declined-items")),
        ("docs/hunts", docs.get("hunts")),
        ("docs/joemashups-pull", docs.get("joemashups-pull")),
        ("assets/moves/vpw2-koc2", moves.get("vpw2-koc2")),
        ("tools/pac-toolchain", tools.get("pac-toolchain")),
        ("tools/godwithin-we-dw", tools.get("godwithin-we-dw")),
    ]
    for name, sha in targets:
        if sha:
            fetch_tree("mhvnsnt/Bannon", sha, f"Bannon__webup__{name}")
        else:
            print(f"  -- {name}: ABSENT on web-upgrade")
            LOG["trees"][f"Bannon__webup__{name}"] = {"absent": True}

    # 4. Bannon main delta since the sweep tree (74d6a41c)
    print("== Bannon main delta 74d6a41c..HEAD ==")
    main_head = heads["mhvnsnt/Bannon@main"]
    s, d = req(f"/repos/mhvnsnt/Bannon/compare/74d6a41c...{main_head}")
    delta_blobs = {}  # sha -> [repo paths]
    if s == 200:
        commits = d.get("commits", [])
        print(f"  compare: {d.get('total_commits')} commits, {len(d.get('files', []))} files (cap 300), status={d.get('status')}")
        LOG["main_compare"] = {"total_commits": d.get("total_commits"),
                               "files_listed": len(d.get("files", [])),
                               "status": d.get("status")}
        prs = []
        for c in commits:
            msg = c["commit"]["message"]
            if msg.startswith("Merge pull request #"):
                try:
                    prs.append(int(msg.split("#")[1].split()[0]))
                except Exception:
                    pass
        print(f"  merge PRs in delta: {prs}")
        LOG["main_delta_prs"] = prs
        for n in prs:
            page = 1
            while True:
                s2, d2 = req(f"/repos/mhvnsnt/Bannon/pulls/{n}/files?per_page=100&page={page}")
                if s2 != 200:
                    LOG["errors"].append(f"PR #{n} files p{page}: HTTP {s2}")
                    break
                if not d2:
                    break
                for f in d2:
                    if f.get("status") in ("added", "modified", "renamed", "copied"):
                        delta_blobs.setdefault(f["sha"], []).append(f["filename"])
                if len(d2) < 100:
                    break
                page += 1
        print(f"  delta blobs collected: {len(delta_blobs)}")
    else:
        LOG["errors"].append(f"main compare: HTTP {s} {str(d)[:200]}")
        print(f"  !! compare HTTP {s}")
    save("Bannon__main_delta_blobs.json", delta_blobs)
    LOG["main_delta_blobs"] = len(delta_blobs)

    # 4b. PR #359 (push-staging dupe source): base + merge state
    s, d = req("/repos/mhvnsnt/Bannon/pulls/359")
    if s == 200:
        LOG["pr359"] = {"base": d["base"]["ref"], "merged": d.get("merged"),
                        "merged_at": d.get("merged_at"), "state": d["state"],
                        "head": d["head"]["sha"][:12]}
        print(f"  PR #359: base={d['base']['ref']} merged={d.get('merged')} state={d['state']}")
    else:
        LOG["errors"].append(f"PR #359: HTTP {s}")

    # 5. WH main targeted subtrees
    print("== western-heart main targeted subtrees ==")
    wh_head = heads["mhvnsnt/western-heart@main"]
    wh_root = subdir_sha("mhvnsnt/western-heart", wh_head, {"teardown"})
    wh_td = subdir_sha("mhvnsnt/western-heart", wh_root["teardown"],
                       {"king-of-colosseum-2", "virtual-pro-wrestling-2",
                        "wwf-no-mercy", "urban-reign", "toukon-retsuden",
                        "wmxix", "wwe2k19", "wwe-wrestlemania-xix", "aki-n64"}) if "teardown" in wh_root else {}
    for name, sha in sorted(wh_td.items()):
        fetch_tree("mhvnsnt/western-heart", sha, f"WH__main__teardown/{name}")
    for name in ("king-of-colosseum-2", "virtual-pro-wrestling-2", "wwf-no-mercy",
                 "urban-reign", "toukon-retsuden", "wmxix", "wwe2k19",
                 "wwe-wrestlemania-xix", "aki-n64"):
        if name not in wh_td:
            print(f"  -- teardown/{name}: ABSENT on WH main")
            LOG["trees"][f"WH__main__teardown/{name}"] = {"absent": True}

    # 6. WH koc2-raw branch head (verify unchanged since games survey)
    s, d = req("/repos/mhvnsnt/western-heart/branches/muse/koc2-raw")
    if s == 200:
        LOG["koc2_raw_head"] = d["commit"]["sha"]
        print(f"  WH muse/koc2-raw head: {d['commit']['sha'][:12]} (games survey: 22bbad2c77c1)")
    else:
        LOG["errors"].append(f"koc2-raw branch: HTTP {s}")

    # 7. PC-1 branch head (verify pushed subgroups)
    s, d = req("/repos/mhvnsnt/western-heart/branches/muse/land-converted-r3")
    if s == 200:
        LOG["pc1_branch_head"] = d["commit"]["sha"]
        print(f"  PC-1 branch head: {d['commit']['sha'][:12]} (s04 commit: 93ab2db1a39e)")
    else:
        LOG["errors"].append(f"PC-1 branch: HTTP {s} {str(d)[:120]}")

    # final rate
    s, d = req("/rate_limit")
    LOG["rate_end"] = d["resources"]["core"]["remaining"]
    LOG["calls"] = CALLS[0]
    print(f"TOTAL API CALLS: {CALLS[0]}; rate remaining: {LOG['rate_end']}")
    json.dump(LOG, open(os.path.join(W, "fetch_log.json"), "w"), indent=1)

if __name__ == "__main__":
    try:
        main()
    except RateStop as e:
        LOG["calls"] = CALLS[0]
        LOG["errors"].append(f"RATE STOP: {e}")
        print(f"RATE STOP: {e} (calls={CALLS[0]})")
        json.dump(LOG, open(os.path.join(W, "fetch_log.json"), "w"), indent=1)
        sys.exit(2)
