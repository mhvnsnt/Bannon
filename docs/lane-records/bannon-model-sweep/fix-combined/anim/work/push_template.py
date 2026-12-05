#!/usr/bin/env python3
"""Push the unscanned-128 fix batch U5 via the GitHub Data API.

Adapted from bannon-unscanned-u3/work/push_unscanned_u3.py — same flow:
blobs (sequential via `gh.sh api` — urllib 401s on large POSTs through
the sandbox proxy) -> tree (base_tree = main HEAD) -> commit -> ref
muse/unscanned-u5 -> PR vs main. Do NOT merge.

BASE GUARD: the fixes derive from specific main blobs (recorded in
work/base_blob_shas.json, fetched from live main at lane start, head
9ebfa7b3; head has since moved to 0ae60cbf via the #166 merge). At
push time the script re-checks the head AND the base blob SHAs of the
files being pushed: if the head moved but those blobs are unchanged,
it proceeds onto the new head; if a pushed file's blob changed,
ABORTS. (Only pushed files are guarded — the 14 clean files are not
being written, so their blobs cannot be reverted by this push.)

VERIFICATION: via the compare API (the recursive-tree read is
truncated and false-fails — AGENTS.md 2026-11-23).

File list: work/push_manifest.json (shipped path -> local file).
Blobs cached in push_blobs.jsonl (workdir root).

Usage:
  python3 push_unscanned_u5.py [--blobs-only] [--pr-only]
"""
import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "main"
BRANCH = "muse/unscanned-u5"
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
    req.add_header("User-Agent", "unscanned-u5-batch")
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


# dest basename -> (gate before, gate after, poke before, poke after, note)
# Gate numbers are unchanged by this fix by design: the embedded
# animation is invisible to the gate (it reads mesh/weights only).
# The defect and the fix are render-adjudicated (see REPORT.md).
SCAN = {
    "michiko_attire02.glb": (
        "C1 INCONCLUSIVE (quantized) / C2 SKIP / "
        "C3 FAIL (false positive, uint8 min=max=1.0000)",
        "C1 INCONCLUSIVE (quantized) / C2 SKIP / "
        "C3 FAIL (false positive, uint8 min=max=1.0000)",
        "SKIP", "SKIP",
        "Stripped the stray embedded CMU135_04_boxing mocap clip "
        "(strip_animation.py) + gltfpack -cc recompress. The "
        "clip's frame-1 pose shredded the mesh on import "
        "(fragment clouds at shoulders/hips/waist, displaced "
        "slabs at buttocks/lower back); REST pose proven "
        "coherent first (rest_test.py). Geometry preserved: "
        "KD-tree check vs the shipped decomp, max 0.087mm over "
        "50k sampled verts both directions, 0% >0.5mm; same "
        "triangle count (1,993,929); C3 re-verified min=max="
        "1.0000, 0 off. No design change — restores the source "
        "look. Single-mesh file: no inter-mesh seams to weld "
        "(weld N/A, U2 melissa precedent)."),
    "silvertongue_attire01.glb": (
        "C1 INCONCLUSIVE (quantized) / C2 SKIP / "
        "C3 FAIL (false positive, uint8 min=max=1.0000)",
        "C1 INCONCLUSIVE (quantized) / C2 SKIP / "
        "C3 FAIL (false positive, uint8 min=max=1.0000)",
        "SKIP", "SKIP",
        "Stripped the stray embedded CMU135_04_boxing mocap clip "
        "(strip_animation.py) + gltfpack -cc recompress. The "
        "clip's frame-1 pose displaced a head chunk ~0.5m above "
        "the crown (stretched triangles to the head); REST pose "
        "proven coherent first (rest_test.py). Geometry "
        "preserved: KD-tree check vs the shipped decomp, max "
        "0.087mm over 50k sampled verts both directions, 0% "
        ">0.5mm; C3 re-verified min=max=1.0000, 0 off. No "
        "design change — restores the source look. "
        "Single-mesh file: no inter-mesh seams to weld (weld "
        "N/A, U2 melissa precedent)."),
}


def pr_body(manifest):
    lines = [
        "## Unscanned-128 fix batch U5: 2 GLBs fixed, 14 adjudicated clean",
        "",
        "Mars 2026-11-24: scan + fix the 128 shipped model paths the "
        "crush/poke-through program never scanned. This batch covers "
        "`batches/batch_unscanned_u5.csv` (16 Tripo files: kiko_"
        "tanaka attire02, king_tyrant attire01-04, kinpo attire02, "
        "kronos attire03, master_sensei attire01, michiko attire01/"
        "02, pantera attire01/03, ronye, scimitar attire01, "
        "silvertongue attire01, star attire01). Base: `main`.",
        "",
        "### What changed",
        "- **2 GLBs fixed** (same defect: a stray embedded CMU "
        "mocap clip whose frame-1 pose shreds the mesh on import):",
        "  - `michiko_attire02`: the embedded `CMU135_04_boxing` "
        "clip (165 channels) displaced whole regions on import — "
        "fragment clouds at both shoulders, hips and waist sides, "
        "large displaced slabs at buttocks/lower back. REST pose "
        "proven coherent first (rest_test.py: fully coherent "
        "A-pose, no crush/poke/seams); bind mesh healthy (triangle "
        "check, 0 edges >0.05); LBS-at-rest is a uniform 0.9 "
        "scale like fine kiko. Fix: strip the animation "
        "(strip_animation.py) + gltfpack `-cc` recompress. No "
        "design change — restores the source look.",
        "  - `silvertongue_attire01`: same clip displaced a head "
        "chunk ~0.5m above the crown (stretched triangles to the "
        "head) in all 4 before-views; REST pose proven coherent "
        "first (clean T-pose). Same fix: strip the animation + "
        "gltfpack `-cc` recompress. No design change.",
        "- **Why only these two:** 5 batch files carry the same "
        "clip (king_tyrant_attire01, michiko_attire02, scimitar_"
        "attire01, silvertongue_attire01, star_attire01). The "
        "other three map the clip coherently (boxing lunge / "
        "running pose, no displacement) and are LEFT ALONE — the "
        "render is the adjudication, per file.",
        "- **14 files NOT fixed** (adjudicated clean with diag + "
        "render evidence — see the lane report): all 16 files "
        "are POKE-SKIP (single-mesh/unrigged, scanner cannot "
        "test), so every file was render-adjudicated front + 3/4 "
        "+ back (side views for scimitar/silvertongue). No "
        "visible crush, no visible poke, no seam lines, no "
        "floating parts on the 14. Their C3 FAILs are the "
        "verified uint8-normalized false positives (corrected "
        "check min=max=1.0000 on all 8) — NOT renormalized. "
        "C1 INCONCLUSIVE rows are gate inapplicability on "
        "quantized files, not defects (michiko_attire01 is the "
        "one non-quantized file: C1 PASS/C2 PASS; its hourglass "
        "is the sculpted design). Facing varies per file — "
        "probes + front/back pairs cover sign flips (KT01, "
        "silvertongue, star all sign-flipped).",
        "- All fixes derived from the SHIPPED repo blobs "
        "(git-blob SHA-verified against live main at lane start "
        "and re-checked at push time against the post-#166 head), "
        "so no shipped content is reverted.",
        "",
        "### Gate + scan before -> after",
        "",
        "| file | gate before | gate after | poke before | poke after |",
        "|---|---|---|---|---|",
    ]
    for dest in sorted(manifest):
        g0, g1, p0, p1, note = SCAN[dest.split("/")[-1]]
        lines.append(
            f"| `{dest.split('/')[-1]}` | {g0} | {g1} | {p0} | {p1} |")
    lines += [
        "",
        "Gate numbers are unchanged by design: the embedded "
        "animation is invisible to the gate (it reads mesh/"
        "weights only). The defect and the fix are "
        "render-adjudicated — the before-renders show the "
        "explosion/displacement, the after-renders show the "
        "coherent rest pose.",
        "",
        "### Verification",
        "- REST-pose proof before fixing: both files rendered "
        "coherent at REST (pose_position=REST) while the "
        "action-pose control reproduced the defect exactly.",
        "- Geometry preserved by the strip + recompress: KD-tree "
        "check vs the shipped decomp, max 0.087mm over 50k "
        "sampled verts in both directions, 0% >0.5mm, on both "
        "files; same triangle count (michiko02: 1,993,929); "
        "C3 re-verified min=max=1.0000, 0 off, on both fixed "
        "files. (gltfpack re-quantizes 16-bit signed to 14-bit "
        "unsigned + node TRS and welds duplicate verts — the "
        "0.06-0.09mm shift is that re-quantization, invisible "
        "in the renders.)",
        "- Every fixed file rendered front + 3/4 + back after "
        "and eye-checked against the before-renders; no black "
        "seam lines in the after-renders. Single-mesh files: "
        "no inter-mesh seams to weld (weld N/A, U2 melissa "
        "precedent).",
        "- All 16 batch files adjudicated (diag + renders); "
        "per-file evidence in REPORT.md.",
        "- All blob SHAs verified on origin via the compare API.",
        "",
        "Do NOT merge - merge coordinator sequences merges.",
    ]
    return chr(10).join(lines)


def main():
    blobs_only = "--blobs-only" in sys.argv
    pr_only = "--pr-only" in sys.argv

    manifest_path = os.path.join(WORK, "work", "push_manifest.json")
    if not os.path.exists(manifest_path):
        print("work/push_manifest.json missing")
        return 2
    manifest = json.load(open(manifest_path))
    files = sorted(
        (dest, os.path.join(WORK, local)) for dest, local in manifest.items())
    for dest, local in files:
        assert os.path.exists(local), f"missing local file: {local}"
    print(f"{len(files)} files to push")

    # BASE GUARD: head + the base blob SHAs of the files being pushed
    head = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    head_sha = head["commit"]["sha"]
    base_shas = json.load(open(os.path.join(
        WORK, "work", "base_blob_shas.json")))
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

    commit_msg = (
        "Unscanned-128 fix batch U5: strip stray CMU clip from 2 GLBs\n\n"
        "michiko_attire02 + silvertongue_attire01: the Tripo "
        "converter embedded a stray CMU135_04_boxing mocap clip "
        "whose frame-1 pose shreds the mesh on import "
        "(michiko02: fragment clouds at shoulders/hips/waist, "
        "displaced slabs at buttocks/lower back; silvertongue: "
        "head chunk displaced ~0.5m above the crown). REST pose "
        "proven coherent first on both files (rest_test.py). "
        "Fix: strip the animations array (strip_animation.py) + "
        "gltfpack -cc recompress. No design change — restores "
        "the source look. Geometry preserved: KD-tree check vs "
        "the shipped decomp, max 0.087mm over 50k sampled verts "
        "both directions, 0% >0.5mm, both files; C3 re-verified "
        "min=max=1.0000, 0 off. The 3 other batch files carrying "
        "the same clip (king_tyrant_attire01, scimitar_attire01, "
        "star_attire01) map it coherently and are left alone. "
        "14 batch files adjudicated clean (render-adjudicated "
        "front + 3/4 + back; C3 false positives NOT "
        "renormalized). Derived from the shipped repo blobs."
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
             {"title": f"Unscanned-128 fix batch U5: fix {len(files)} GLBs",
              "head": BRANCH, "base": BASE_BRANCH,
              "body": pr_body(manifest)})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print("Do NOT merge — merge coordinator sequences merges.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
