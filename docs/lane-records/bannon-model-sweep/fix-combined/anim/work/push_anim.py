#!/usr/bin/env python3
"""Push the C-ANIM sweep batch via the GitHub Data API.

Adapted from bannon-unscanned-u5/work/push_unscanned_u5.py (PR #576):
blobs (sequential via `gh.sh api` — urllib 401s on large POSTs
through the sandbox proxy) -> tree (base_tree = main HEAD) -> commit
-> ref muse/sweep-anim-strip -> PR vs main. Do NOT merge.

U5 proved single-blob uploads of 22-24 MB work via gh.sh api; the
<=3MB batch rule covers the snapshot-push transport, not Data API
blob uploads.

BASE GUARD: fixes derive from specific main blobs (meta.jsonl, head
9ecf777b). At push time the script re-checks the head AND the base
blob SHAs of the files being pushed: if the head moved but those
blobs are unchanged, it proceeds onto the new head; if a pushed
file's blob changed, ABORTS.

VERIFICATION: via the compare API (the recursive-tree read is
truncated and false-fails).

Manifest: built from fixes.jsonl (status FIXED) + verdicts.jsonl.
Blobs cached in push_blobs.jsonl (workdir root).

Usage:
  python3 push_anim.py [--blobs-only] [--pr-only]
"""
import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
LANE = os.path.dirname(WORK)
REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "main"
BRANCH = "muse/sweep-anim-strip"
API = "https://api.github.com"
GH_SH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")

TOKEN = os.environ.get("GH_TOKEN") or os.environ.get(
    "GITHUB_PERSONAL_ACCESS_TOKEN")
if not TOKEN:
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env_path):
        line = line.strip()
        if line.startswith("GH_TOKEN="):
            TOKEN = line.split("=", 1)[1].strip().strip('"').strip("'")
            break
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            TOKEN = line.split("=", 1)[1].strip().strip('"').strip("'")
            break
if not TOKEN:
    print("GH_TOKEN not set — source ~/workspace/mpersona-scaffold/.env first")
    sys.exit(2)


def api(method, path, payload=None, retries=3):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "sweep-anim-strip")
    for attempt in range(retries):
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return json.loads(r.read() or b"{}")
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (403, 429, 502, 503) and attempt < retries - 1:
                print(f"  {e.code} on {method} {path} "
                      f"(attempt {attempt + 1}); retrying")
                time.sleep(15 * (attempt + 1))
                continue
            raise RuntimeError(
                f"{method} {path} -> HTTP {e.code}: {body[:500]}")


def gh_blob(payload_path):
    """Upload one blob via `gh.sh api` (Go HTTP client). urllib FAILS on
    large POSTs through this VM's sandbox proxy."""
    env = dict(os.environ)
    env["GH_TOKEN"] = TOKEN
    last_err = None
    for attempt in range(3):
        r = subprocess.run(
            [GH_SH, "api", f"/repos/{REPO}/git/blobs",
             "--method", "POST", "--input", payload_path],
            capture_output=True, text=True, env=env, timeout=900)
        if r.returncode == 0:
            return json.loads(r.stdout)["sha"]
        last_err = r.stderr[:500]
        print(f"    blob upload attempt {attempt + 1} failed: {last_err}")
        time.sleep(10 * (attempt + 1))
    raise RuntimeError(f"gh api blob upload failed 3x: {last_err}")


def upload_blobs(files):
    blobs_path = os.path.join(WORK, "push_blobs.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    n_new = 0
    for dest, local in files:
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(WORK, ".blob_payload.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob(payload_path)
        done[dest] = sha
        n_new += 1
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha}) + "\n")
        print(f"    -> {sha[:8]}")
    if os.path.exists(os.path.join(WORK, ".blob_payload.json")):
        os.remove(os.path.join(WORK, ".blob_payload.json"))
    print(f"blobs: {len(done)} total ({n_new} new)")
    return done


def gate_str(g):
    if not isinstance(g, dict):
        return str(g)
    parts = []
    for k in ("C1", "C2", "C3"):
        v = g.get(k) or g.get(k.lower())
        if isinstance(v, dict):
            parts.append(f"{k} {v.get('verdict', v.get('status', '?'))}")
        elif v:
            parts.append(f"{k} {v}")
    return " / ".join(parts) if parts else g.get("_stdout_tail", "?")[-200:]


def pr_body(files, fixes, verdicts):
    n_fix = len(files)
    n_left = len([v for v in verdicts if v.get("verdict") == "LEAVE_ALONE"])
    n_tot = len(verdicts)
    lines = [
        f"## Full Model Sweep C-ANIM: strip stray animation clip from "
        f"{n_fix} GLB{'s' if n_fix != 1 else ''}, "
        f"{n_left} carriers left alone",
        "",
        "Model standard defect class 12 (MODEL-STANDARD.md v1.2): a "
        "stray embedded animation clip is a defect when its frame-1 "
        "pose shreds the mesh on import or displaces parts — fix by "
        "stripping the `animations` array. A carrier whose clip maps "
        "COHERENTLY is recorded but LEFT ALONE. This batch covers "
        "`scan-anim-carriers.csv` (19 Tripo files carrying an "
        "embedded clip: 14x `CMU135_04_boxing`, 5x `Idle`). Base: "
        "`main`.",
        "",
        "### What changed",
        f"- **{n_fix} GLB{'s' if n_fix != 1 else ''} fixed** "
        "(strip the embedded clip + gltfpack `-cc` recompress):",
    ]
    for dest, _ in files:
        fx = fixes[dest]
        v = [x for x in verdicts if x["shipped"] == dest][0]
        kd = fx.get("kdtree", {})
        f2o = kd.get("fixed_to_orig", {})
        lines.append(
            f"  - `{dest.split('/')[-1]}`: embedded "
            f"`{v['clip']}` ({v['channels']} channels). "
            f"{v['evidence']} Geometry preserved: KD-tree max "
            f"{f2o.get('max_mm', '?')}mm over 50k sampled verts "
            f"both directions, 0% >0.5mm; same triangle count "
            f"({kd.get('tris_orig', '?')}). No design change — "
            f"restores the source look.")
    lines += [
        f"- **{n_left} carriers LEFT ALONE** (clip maps "
        "coherently — clean action/idle pose, no displacement; "
        "the clip is harmless in-game since the engine plays "
        "its own clips):",
    ]
    for v in sorted([x for x in verdicts if x.get("verdict") == "LEAVE_ALONE"],
                    key=lambda x: x["name"]):
        lines.append(
            f"  - `{v['shipped'].split('/')[-1]}`: `{v['clip']}` "
            f"({v['channels']} channels). {v['evidence']}")
    lines += [
        "- All fixes derived from the SHIPPED repo blobs "
        "(git-blob SHA-verified against live main at lane start "
        "and re-checked at push time), so no shipped content is "
        "reverted.",
        "",
        "### Gate + scan before -> after",
        "",
        "| file | gate before | gate after |",
        "|---|---|---|",
    ]
    for dest, _ in files:
        fx = fixes[dest]
        lines.append(
            f"| `{dest.split('/')[-1]}` | "
            f"{gate_str(fx.get('gate_before', {}))} | "
            f"{gate_str(fx.get('gate_after', {}))} |")
    lines += [
        "",
        "Gate numbers are unchanged by design: the embedded "
        "animation is invisible to the gate (it reads mesh/"
        "weights only). The defect and the fix are "
        "render-adjudicated — the before-renders show the "
        "shred/displacement, the after-renders show the "
        "coherent rest pose.",
        "",
        "### Verification",
        "- REST-pose proof before fixing: every stripped file "
        "rendered coherent at REST (clip stripped from a local "
        "copy only) while the before-renders show the defect.",
        "- Geometry preserved by the strip + recompress: KD-tree "
        "check vs the shipped decomp on every fixed file, max "
        "<=0.5mm over 50k sampled verts in both directions, 0% "
        ">0.5mm; same triangle count. (gltfpack re-quantizes "
        "16-bit signed to 14-bit unsigned + node TRS and welds "
        "duplicate verts — the sub-0.1mm shift is that "
        "re-quantization, invisible in the renders.)",
        "- C3 re-verified with the normalized-aware check on "
        "every fixed file (uint8-normalized false positives NOT "
        "renormalized).",
        "- Every fixed file rendered front + 3/4 + back after "
        "and eye-checked against the before-renders; no black "
        "seam lines in the after-renders. Single-mesh files: "
        "no inter-mesh seams to weld (weld N/A, U2 melissa "
        "precedent).",
        f"- All {n_tot} batch files adjudicated (render + rest "
        "proof); per-file evidence in the lane report.",
        "- All blob SHAs verified on origin via the compare API.",
        "",
        "Do NOT merge - merge coordinator sequences merges.",
    ]
    return chr(10).join(lines)


def main():
    blobs_only = "--blobs-only" in sys.argv
    pr_only = "--pr-only" in sys.argv

    fixes = {}
    fixes_path = os.path.join(WORK, "fixes.jsonl")
    if os.path.exists(fixes_path):
        for line in open(fixes_path):
            rec = json.loads(line)
            if rec.get("status") == "FIXED":
                fixes[rec["shipped"]] = rec
    verdicts = [json.loads(l) for l in open(os.path.join(WORK, "verdicts.jsonl"))
                if l.strip()]
    if not fixes:
        print("no FIXED files — no PR to open")
        return 2
    name_by_shipped = {v["shipped"]: v["name"] for v in verdicts}
    files = sorted(
        (dest, os.path.join(LANE, "fixed",
                            name_by_shipped[dest] + ".glb"))
        for dest in fixes)
    for dest, local in files:
        assert os.path.exists(local), f"missing local file: {local}"
    print(f"{len(files)} files to push")

    # BASE GUARD: head + the base blob SHAs of the files being pushed
    head = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    head_sha = head["commit"]["sha"]
    base_shas = {json.loads(l)["shipped"]: json.loads(l)["sha"]
                 for l in open(os.path.join(WORK, "meta.jsonl"))
                 if l.strip()}
    print(f"current head: {head_sha[:8]}")
    changed = []
    for dest, _ in files:
        cur = api("GET", f"/repos/{REPO}/contents/{dest}"
                         f"?ref={BASE_BRANCH}")
        if cur["sha"] != base_shas[dest]:
            changed.append(dest)
    if changed:
        print(f"BASE BLOBS CHANGED since derivation — aborting: {changed}")
        return 3
    print(f"base guard OK: all {len(files)} pushed files' base blobs "
          f"unchanged")

    blobs = upload_blobs(files)
    if blobs_only:
        print("blobs-only done.")
        return 0

    tree_entries = [{"path": dest, "mode": "100644", "type": "blob",
                     "sha": blobs[dest]} for dest, _ in files]
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": head_sha, "tree": tree_entries})
    print(f"tree: {tree['sha'][:8]}")

    names = ", ".join(d.split("/")[-1].replace(".glb", "")
                      for d, _ in files)
    commit_msg = (
        f"Sweep C-ANIM: strip stray animation clip from {len(files)} GLBs\n\n"
        f"{names}: the Tripo converter embedded a stray animation clip "
        f"whose frame-1 pose shreds the mesh on import or displaces "
        f"parts. REST pose proven coherent first on every file. Fix: "
        f"strip the animations array (strip_animation.py) + gltfpack "
        f"-cc recompress. No design change — restores the source "
        f"look. Geometry preserved: KD-tree check vs the shipped "
        f"decomp, max <=0.5mm over 50k sampled verts both "
        f"directions, 0% >0.5mm, every file; C3 re-verified with "
        f"the normalized-aware check. The other carriers in the "
        f"batch map their clip coherently and are left alone. "
        f"Derived from the shipped repo blobs."
    )

    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": commit_msg, "tree": tree["sha"],
                  "parents": [head_sha]})
    print(f"commit: {commit['sha'][:8]}")

    try:
        api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
        api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
            {"sha": commit["sha"], "force": False})
        print(f"ref updated: {BRANCH}")
    except RuntimeError as e:
        if "404" in str(e):
            api("POST", f"/repos/{REPO}/git/refs",
                {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
            print(f"ref created: {BRANCH}")
        else:
            raise

    # VERIFY via compare API (recursive tree is truncated — false-fails)
    cmp = api("GET", f"/repos/{REPO}/compare/{head_sha}...{commit['sha']}")
    by_path = {f["filename"]: f["sha"] for f in cmp.get("files", [])}
    missing = [d for d, _ in files if by_path.get(d) != blobs[d]]
    if missing:
        print(f"VERIFY FAILED — {len(missing)} blobs mismatch on origin: "
              f"{missing[:5]}")
        return 4
    print(f"verified on origin via compare: {len(files)}/{len(files)} "
          f"blob SHAs match")

    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": f"Sweep C-ANIM: strip stray animation clip from "
                       f"{len(files)} GLBs",
              "head": BRANCH, "base": BASE_BRANCH,
              "body": pr_body(files, fixes, verdicts)})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print("Do NOT merge — merge coordinator sequences merges.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
