#!/usr/bin/env python3
"""Lane 2 — in-memory batch conversion (ZERO local writes).
Route-around for the disk-quota wall: decoded clips are fetched into memory
(gh api + curl to stdout), converted in-memory via retarget_animit.Converter,
verified in-memory, and uploaded to the PR branch via the git-data API —
all from memory. Nothing is written to local disk at any point.
The branch IS the save; stdout IS the record (commit SHA + per-clip results).

Usage: convert_memory.py <batch-name> <start> <end> [branch]
  batch-name: batch1-base-state | batch2-corner-apron-rope | batch3-pin | batch4-rest | batch5-taunts-convertible
Prereq: read access to the workdir (converter/ + batches/*.json) — reads are free even when the quota wall is closed.
"""
import base64, json, math, os, subprocess, sys, time, urllib.request

REPO = "mhvnsnt/Bannon"
W = os.path.expanduser("~/workspace/_bannon-lane2-convert-20261127")
sys.path.insert(0, os.path.join(W, "converter"))
import retarget_animit as ra

def gh(*args, inp=None, tries=3, raw=False):
    last = None
    for a in range(tries):
        r = subprocess.run(["gh", "api"] + list(args), input=inp, capture_output=True, text=True)
        if r.returncode == 0 and r.stdout.strip():
            return r.stdout.strip() if raw else (json.loads(r.stdout) if r.stdout.strip() else {})
        last = (r.returncode, r.stdout[:200], r.stderr[:200])
        print(f"    gh retry {a+1}/{tries} for {' '.join(args[:2])}: rc={r.returncode} out={r.stdout[:100]!r} err={r.stderr[:150]!r}", flush=True)
        time.sleep(10)
    raise RuntimeError(f"gh api {' '.join(args[:2])} failed after {tries}: {last}")

def fetch_url(url, tries=3):
    last = None
    for a in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "lane2-memory/1.0"})
            with urllib.request.urlopen(req, timeout=120) as resp:
                return resp.read()
        except Exception as e:
            last = e
            print(f"    fetch attempt {a+1} failed: {e}", flush=True)
            time.sleep(15)
    raise RuntimeError(f"fetch failed after {tries}: {last}")

def qnorm(q):
    return math.sqrt(sum(x * x for x in q))

def verify_pair(h, mid, uni, mix):
    """Same rules as batches/verify_batch.py, on in-memory docs. Returns (fails, warns)."""
    fails, warns = [], []
    expect_move = f"animit_{mid}_{h.lower()}"
    for variant, d in (("universal", uni), ("mixamo", mix)):
        if d.get("move") != expect_move:
            fails.append(f"{h} {variant}: move {d.get('move')} != {expect_move}")
        if d.get("fps") != 60:
            warns.append(f"{h} {variant}: fps {d.get('fps')} != 60")
        perf = d.get("performers")
        if not isinstance(perf, list) or len(perf) != 1:
            fails.append(f"{h} {variant}: performers != 1"); continue
        tr = perf[0].get("tracks", {})
        if not (10 <= len(tr) <= 120):
            fails.append(f"{h} {variant}: {len(tr)} tracks out of range")
        for tname, keys in tr.items():
            if not keys:
                fails.append(f"{h} {variant}/{tname}: empty track"); continue
            prev_p = None
            for k in keys:
                q = k.get("q")
                if q is None or len(q) != 4 or not all(math.isfinite(x) for x in q):
                    fails.append(f"{h} {variant}/{tname}: bad quat"); break
                if abs(qnorm(q) - 1.0) > 1e-3:
                    fails.append(f"{h} {variant}/{tname}: quat norm {qnorm(q):.4f}"); break
                p = k.get("p")
                if p is not None:
                    if len(p) != 3 or not all(math.isfinite(x) for x in p):
                        fails.append(f"{h} {variant}/{tname}: bad pos"); break
                    if prev_p is not None:
                        step = math.sqrt(sum((a - b) ** 2 for a, b in zip(p, prev_p)))
                        if step > 2.0:
                            warns.append(f"{h} {variant}/{tname}: root step {step:.2f}m (possible teleport — flag, do not fix)")
                    prev_p = p
    ut = set(uni["performers"][0]["tracks"]); mt = set(mix["performers"][0]["tracks"])
    if ut != mt:
        fails.append(f"{h}: universal/mixamo track sets differ")
    return fails, warns

def main():
    batch, start, end = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
    branch = sys.argv[4] if len(sys.argv) > 4 else "lane2/convert-role-map-451"
    sub = f"{batch}-{start}-{end}"
    print(f"== lane2 MEMORY sub-batch {sub} -> {branch} (zero local writes) ==", flush=True)
    if batch == "batch5-taunts-convertible":
        items = json.load(open(os.path.join(W, "batches", "batch5-taunts-convertible.json")))
        items = [{"hash": i["hash"], "mid": i["mid"]} for i in items]
    else:
        plan = json.load(open(os.path.join(W, "batches", "batches.json")))
        items = plan[batch]["items"]
    sel = items[start:end]
    print(f"selected {len(sel)} clips [{start}:{end}] of {len(items)}", flush=True)
    conv = ra.Converter(os.path.join(W, "converter", "skeleton_ref_26.json"),
                         os.path.join(W, "converter", "glb_rest.json"))
    local_dec = os.path.join(W, "out", sub, "decoded")
    # --- download (memory) + convert + verify, one clip at a time ---
    payloads = []  # (repo_path, compact_json_bytes)
    all_fails, all_warns, notes_log = [], [], []
    for i, it in enumerate(sel):
        h, mid = it["hash"], it["mid"]
        dec = None
        local = os.path.join(local_dec, h + ".json")
        if os.path.exists(local) and os.path.getsize(local) > 1000:
            try:
                cand = json.loads(open(local, "rb").read())
                if cand.get("clip_hash", "").upper() == h.upper() and len(cand.get("bones", [])) > 0:
                    dec = cand
                    src = "local"
                else:
                    print(f"    {h}: local file failed structure check — refetching via API", flush=True)
            except Exception as e:
                print(f"    {h}: local file unparseable ({e}) — refetching via API", flush=True)
        if dec is None:
            url = gh(f"repos/{REPO}/contents/assets/moves/2k26/clips-animit/{h}.json?ref=main",
                     "--jq", ".download_url", raw=True)
            # fetch with parse-validation retries (a truncated download parses
            # as JSON only up to the cut point — retry the fetch, don't crash)
            for fa in range(3):
                raw = fetch_url(url)
                try:
                    cand = json.loads(raw)
                    if cand.get("clip_hash", "").upper() == h.upper() and len(cand.get("bones", [])) > 0:
                        dec = cand
                        break
                    print(f"    {h}: fetched bytes failed structure check (attempt {fa+1}) — retrying", flush=True)
                except Exception as e:
                    print(f"    {h}: fetched bytes unparseable (attempt {fa+1}: {e}) — retrying", flush=True)
                time.sleep(10)
            if dec is None:
                raise RuntimeError(f"{h}: could not fetch a valid decoded clip after 3 attempts")
            src = "api"
        uni, mix, notes = conv.convert(dec)
        fails, warns = verify_pair(h, mid, uni, mix)
        if fails:
            print(f"  !! {h}: VERIFY FAIL {fails[:3]}", flush=True)
            all_fails.extend(fails)
            continue
        if notes:
            notes_log.append((h, notes))
        all_warns.extend(warns)
        for variant, doc in (("universal", uni), ("mixamo", mix)):
            path = f"assets/moves/2k26/clips-animit-retargeted/{'mixamo/' if variant == 'mixamo' else ''}{h}.json"
            payloads.append((path, json.dumps(doc, separators=(",", ":")).encode()))
        if (i + 1) % 10 == 0:
            print(f"  converted+verified {i+1}/{len(sel)} ({src})", flush=True)
    print(f"converted {len(payloads)//2}/{len(sel)} clips; verify fails: {len(all_fails)}; warns: {len(all_warns)}", flush=True)
    for w in all_warns[:12]:
        print("  warn:", w, flush=True)
    for h, n in notes_log:
        print(f"  notes {h}: {n}", flush=True)
    if all_fails:
        print("ABORTING UPLOAD — verify fails present; no partial batch uploaded", flush=True)
        return 1
    if len(payloads) != 2 * len(sel):
        print(f"ABORTING UPLOAD — expected {2*len(sel)} files, have {len(payloads)}", flush=True)
        return 1
    # --- upload via git-data API (all from memory) ---
    head = gh(f"repos/{REPO}/git/ref/heads/{branch}")["object"]["sha"]
    base_tree = gh(f"repos/{REPO}/git/commits/{head}")["tree"]["sha"]
    entries = []
    for j, (path, data) in enumerate(payloads):
        blob = gh(f"repos/{REPO}/git/blobs", "-X", "POST", "--input", "-",
                  inp=json.dumps({"content": base64.b64encode(data).decode(), "encoding": "base64"}))
        entries.append({"path": path, "mode": "100644", "type": "blob", "sha": blob["sha"]})
        if (j + 1) % 25 == 0:
            print(f"  blobs: {j+1}/{len(payloads)}", flush=True)
    tree = gh(f"repos/{REPO}/git/trees", "-X", "POST", "--input", "-",
              inp=json.dumps({"base_tree": base_tree, "tree": entries}))
    commit = gh(f"repos/{REPO}/git/commits", "-X", "POST", "--input", "-",
                inp=json.dumps({"message": f"lane2: convert {sub} ({len(payloads)} retargeted clips, universal+mixamo)",
                                "tree": tree["sha"], "parents": [head]}))
    gh(f"repos/{REPO}/git/refs/heads/{branch}", "-X", "PATCH", "--input", "-",
       inp=json.dumps({"sha": commit["sha"], "force": False}))
    print(f"BATCH {sub} LANDED (memory path): commit {commit['sha']} on {branch} ({len(payloads)} files)", flush=True)
    print(f"FILES: {json.dumps([p for p, _ in payloads])}", flush=True)
    return 0

if __name__ == "__main__":
    sys.exit(main())
