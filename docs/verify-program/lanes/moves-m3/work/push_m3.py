#!/usr/bin/env python3
"""M3 lane: push the staging tree to Bannon via the Git Data API.

Resumable: blob SHAs are cached in blob_cache.json, so a failed run
re-uploads only missing blobs. Retries transient failures 3x.

Usage: push_m3.py [--pr] [--dry-run]
  --pr       open the PR after pushing (default: push only)
  --dry-run  list files + sizes, do not push
"""
import base64, json, os, sys, time, urllib.request, urllib.error

OWNER = "mhvnsnt"
REPO = "Bannon"
BASE = "main"
BRANCH = "muse/m3-nomercy-moves"
WORK = os.path.dirname(os.path.abspath(__file__))
STAGE = os.path.join(WORK, '..', 'staging')
CACHE = os.path.join(WORK, 'blob_cache.json')
MSG = ("M3: No Mercy moves -- 499 converted clips + 1,626-move universe\n"
       "\n"
       "Wires the No Mercy move universe into Bannon as data + converted\n"
       "clips (sibling converter tools/aki/aki_to_bannon.py, unmodified).\n"
       "499 new NM_* clips (verified-map remainder + finisher/special tier),\n"
       "full 1,626-move assignments (1,607 assigned, 19 unassigned with\n"
       "reasons), registry in the sibling moveset_sources.json schema,\n"
       "99-wrestler roster. The sibling's 46 clips are referenced, never\n"
       "re-converted. No engine files touched; assets/moves/no-mercy/ only.")

PR_TITLE = "M3: No Mercy moves — 499 converted clips + 1,626-move universe"
PR_BODY = """M3 lane (Bannon verify-and-complete): expands the wired No Mercy move set beyond the sibling web-game lane's 46 clips, as data + converted clips.

## What

- **499 new converted clips** (`assets/moves/no-mercy/clips/NM_*.json`) — the verified-map remainder (Tier V, 69 clips) + the roster's finisher/special tier (Tier F, 430 clips), converted with the sibling's `tools/aki/aki_to_bannon.py` reused unmodified (gates G1–G5 PASS; Rock Bottom re-conversion is key-identical to the sibling's committed clip).
- **Full move universe** (`no-mercy-move-assignments.json`): all 1,626 base moves assigned/unassigned — 1,607 assigned (FileTableDB label-verified, 1,582 menu-corroborated), 19 unassigned with recorded reasons. No assignments guessed.
- **Registry** (`moveset_sources.no-mercy.json`) in the sibling's schema: 47 wrestlers (4 Bannon characters + 18 roster + 25 hidden), 34 moves, 32 with clip. One upgrade to a sibling entry: Perk Spangled's Spangled Suplex now has the plain-German AKI clip.
- **Roster** (`no-mercy-roster.json`): all 99 moveset files + params + hidden flags.
- **Naming rule applied** (Mars 2026-11-19 ~18:23 + refinement): display names carry "(No Mercy)" only where the base name also exists in another wired source (checked VPW2 PR #128, 2K PR #127, Tekken, XIX, Bannon library — 150 of 1,232 names collide). Zero display-name duplicates. Base name and display name are separate fields.

## Honest gaps (in the README)

- Per-wrestler movesets are NOT decoded — the 184-byte movesets are bit-packed and no parser exists (open RE item). Hidden-25 entries carry file refs + the blocker, no guessed moves.
- Angle's Armbar special / Rear Naked Choke variants are recorded unassigned (ambiguous — 3 candidates each).
- 82/499 clips trip the sibling's G2 spike/teleport bar; all 82 traced to genuine fast source motion (see `g2-validation.json`). Mars's side-by-side review is the real gate.
- Handedness UNVERIFIED (sibling's G5 note).

## Boundaries

- `assets/moves/no-mercy/` only. No engine HTML, no sibling bricks, no `muse/web-upgrade` changes.
- No ROMs/binaries — converted clip JSONs + move data only.
- **No merge** — Mars reviews first.
"""

def token():
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env) as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=", 1)[1].strip("\"'")
    raise SystemExit("no token")

TOK = token()

def api(method, path, payload=None, tries=3):
    url = f"https://api.github.com{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    last = None
    for attempt in range(tries):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", f"Bearer {TOK}")
        req.add_header("Accept", "application/vnd.github+json")
        req.add_header("User-Agent", "muse-m3-lane")
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                return json.loads(r.read().decode())
        except urllib.error.HTTPError as e:
            body = e.read().decode()
            last = SystemExit(f"API {method} {path} -> {e.code}: {body[:400]}")
            if e.code in (502, 503, 504) or "rate limit" in body.lower():
                time.sleep(5 * (attempt + 1))
                continue
            raise last
        except Exception as e:  # transient network errors
            last = e
            time.sleep(5 * (attempt + 1))
    raise last

def collect():
    files = []
    for root, _dirs, names in os.walk(STAGE):
        for n in sorted(names):
            full = os.path.join(root, n)
            rel = os.path.relpath(full, STAGE)
            files.append((rel.replace(os.sep, '/'), full))
    return sorted(files)

def main():
    do_pr = '--pr' in sys.argv
    dry = '--dry-run' in sys.argv
    files = collect()
    total = sum(os.path.getsize(f) for _, f in files)
    print(f'{len(files)} files, {total/1e6:.1f} MB')
    if dry:
        for rel, full in files[:5]:
            print(' ', rel, os.path.getsize(full))
        print('  ...')
        return
    cache = {}
    if os.path.exists(CACHE):
        cache = json.load(open(CACHE))
    ref = api("GET", f"/repos/{OWNER}/{REPO}/git/ref/heads/{BASE}")
    base_commit = ref["object"]["sha"]
    commit = api("GET", f"/repos/{OWNER}/{REPO}/git/commits/{base_commit}")
    base_tree = commit["tree"]["sha"]
    print(f'base {BASE}@{base_commit[:8]} tree {base_tree[:8]}')
    entries = []
    t0 = time.time()
    for i, (rel, full) in enumerate(files):
        with open(full, 'rb') as f:
            raw = f.read()
        import hashlib
        h = hashlib.sha1(raw).hexdigest()
        cached = cache.get(rel)
        if cached and cached.get('sha1') == h:
            sha = cached['blob']
        else:
            blob = api("POST", f"/repos/{OWNER}/{REPO}/git/blobs",
                       {"content": base64.b64encode(raw).decode(),
                        "encoding": "base64"})
            sha = blob["sha"]
            cache[rel] = {'sha1': h, 'blob': sha}
            if i % 25 == 0:
                json.dump(cache, open(CACHE, 'w'))
        entries.append({"path": rel, "mode": "100644",
                        "type": "blob", "sha": sha})
        if (i + 1) % 50 == 0 or i == len(files) - 1:
            print(f'  blobs {i+1}/{len(files)} ({time.time()-t0:.0f}s)',
                  flush=True)
    json.dump(cache, open(CACHE, 'w'))
    tree = api("POST", f"/repos/{OWNER}/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f'tree -> {tree["sha"][:8]}')
    new_commit = api("POST", f"/repos/{OWNER}/{REPO}/git/commits",
                     {"message": MSG, "tree": tree["sha"],
                      "parents": [base_commit]})
    print(f'commit -> {new_commit["sha"][:8]}')
    try:
        api("POST", f"/repos/{OWNER}/{REPO}/git/refs",
            {"ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]})
        print(f'branch {BRANCH} created')
    except SystemExit as e:
        if "Reference already exists" in str(e):
            api("PATCH", f"/repos/{OWNER}/{REPO}/git/refs/heads/{BRANCH}",
                {"sha": new_commit["sha"], "force": True})
            print(f'branch {BRANCH} force-updated')
        else:
            raise
    if do_pr:
        pr = api("POST", f"/repos/{OWNER}/{REPO}/pulls",
                 {"title": PR_TITLE, "head": BRANCH, "base": BASE,
                  "body": PR_BODY})
        print(f"PR #{pr['number']}: {pr['html_url']}")
        json.dump({'pr': pr['number'], 'url': pr['html_url'],
                   'commit': new_commit['sha'], 'branch': BRANCH},
                  open(os.path.join(WORK, 'pr.json'), 'w'), indent=1)

if __name__ == "__main__":
    main()
