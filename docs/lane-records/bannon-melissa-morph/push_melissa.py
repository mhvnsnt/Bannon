#!/usr/bin/env python3
"""Push the Melissa Chyna-build commit onto muse/body-morph-unlock (PR #268)
via the Git Data API — Titan-split pattern (push_split.py) + base64 blobs
(api_push.py, proven for the 4.8 MB GLB + 5.5 MB engine files).

HEAD GUARD: the branch head is re-fetched first; the push ABORTS if it
moved from the verified head below. Blob SHAs are verified locally (git
blob hash) before the tree is built and again on origin after the ref
update (contents API). No force — fast-forward only.

Usage: python3 push_melissa.py
"""
import base64
import hashlib
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
PUSH = os.path.join(WORK, "push")
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/body-morph-unlock"
# Verified 2026-11-21 ~19:36 (task handoff) and re-checked at push time.
EXPECTED_HEAD = "731a06e2ab46cb47a3f1e175da1befc0b148df0f"
EXPECTED_TREE = "37465c3db8bb6cab33042cc58fa9a5b2b9d2019c"

FILES = [
    ("assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb",
     "assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb"),
    ("assets/creation/casbodyadjustments_rows.json",
     "assets/creation/casbodyadjustments_rows.json"),
    ("assets/creation/body_morph_hashes.json",
     "assets/creation/body_morph_hashes.json"),
    ("assets/creation/wwe2k26-body-morphs.json",
     "assets/creation/wwe2k26-body-morphs.json"),
    ("docs/2K26-BODY-MORPHS-MELISSA.md",
     "docs/2K26-BODY-MORPHS-MELISSA.md"),
    ("docs/2K26-BODY-MORPHS.md",
     "docs/2K26-BODY-MORPHS.md"),
    ("docs/2k26-body-morphs/WIRING_NOTE.md",
     "docs/2k26-body-morphs/WIRING_NOTE.md"),
    ("docs/2k26-body-morphs/renders/melissa_chyna_build_front.png",
     "docs/2k26-body-morphs/renders/melissa_chyna_build_front.png"),
    ("docs/2k26-body-morphs/renders/melissa_chyna_build_side.png",
     "docs/2k26-body-morphs/renders/melissa_chyna_build_side.png"),
    ("docs/2k26-body-morphs/renders/melissa_chyna_build_050_vs_070.png",
     "docs/2k26-body-morphs/renders/melissa_chyna_build_050_vs_070.png"),
    ("docs/2k26-body-morphs/renders/melissa_chyna_build_070_front.png",
     "docs/2k26-body-morphs/renders/melissa_chyna_build_070_front.png"),
    ("docs/2k26-body-morphs/renders/melissa_chyna_build_070_side.png",
     "docs/2k26-body-morphs/renders/melissa_chyna_build_070_side.png"),
    ("tools/bricks-2k26/BANNON_BODY_MORPHS.html",
     "tools/bricks-2k26/BANNON_BODY_MORPHS.html"),
    ("tools/body-morphs/test_brick.cjs",
     "tools/body-morphs/test_brick.cjs"),
    ("tools/body-morphs/render_chyna_build.py",
     "tools/body-morphs/render_chyna_build.py"),
    ("tools/body-morphs/decode_casbodyadjustments.py",
     "tools/body-morphs/decode_casbodyadjustments.py"),
    ("BANNON_v150.html", "BANNON_v150.html"),
    ("BANNON_v150.src.html", "BANNON_v150.src.html"),
    ("src/data/model_sources.json", "src/data/model_sources.json"),
]

COMMIT_MSG = """Melissa Kennedy: Chyna build @ 0.7 is her new default + CAS decode

Mars's ruling 2026-11-21 ~19:01: Chyna is her OWN character now; Melissa
Kennedy STAYS Stephanie — but with a Chyna-type build, done through
2K26's own body morphing, figured out from the 2K files.

CASBodyAdjustments.jsfb DECODED (8,850 rows, verified + reproducible):
it is a weight-adjustment matrix — 885 body-type x morph-type pairs x
10 steps, weights 0.21-1.0 — NOT per-region geometry. It says how much
of a morph applies, never what shape it is. The per-region morph shapes
live behind the 64-bit asset hashes in the Body_Morph region files
(12 regions x 10 hashes, saved), which do not resolve to any extracted
file yet — that stays the follow-up; liveGeometry stays false, now with
the corrected reason. Full interpretation in
docs/2K26-BODY-MORPHS-MELISSA.md.

The morph itself uses the proven donor-blend technique (blend_bodies.py
v3) with the weight tuned to the BUILD: 0.7 — 70% from Stephanie's body
toward Chyna's. Broader shoulders, thicker arms/torso/thighs; face,
hair, outfit, height stay Stephanie's. New GLB
melissa_kennedy_chyna_build.glb (Body_Chyna @ 0.7 on the body + 6
body-worn meshes; rig untouched — skins/nodes/animations identical to
the base, 398 joints). The 50/50 blend GLB is untouched, kept as her
ring2 attire. MELISSA_KENNEDY default rewired (CHAR_MODEL_DEFAULTS +
model_sources.json); brick v1.1.0 adds the chyna_build preset @ 0.7
(9/9 brick tests pass). WIRING_NOTE.md documents the PR #262
STEPHANIE_MCMAHON follow-up (pending both merges) with the flag that
it applies only if that entry IS the Melissa slot.

Renders look-checked (fixed-camera front + side three-ways, 50/50 vs
0.7 comparison, solo 0.7): the 0.7 reads as Stephanie with a
Chyna-type build, not as Chyna and not as the 50/50. Render-side fix:
Blender's glTF importer adds a stray ~1 m 'Icosphere' (renamed
'Icosphere.001' on re-import) that pollutes auto-framing — excluded by
name prefix; the #268 renders carry the same loose framing for this
reason.
"""


def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(method, path, payload=None, retries=2, timeout=600):
    url = "https://api.github.com" + path
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", "Bearer " + TOKEN)
        req.add_header("Accept", "application/vnd.github+json")
        req.add_header("User-Agent", "muse-melissa-morph-lane")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=timeout) as r:
                return json.loads(r.read().decode("utf-8"))
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (408, 502, 503) and attempt < retries:
                print(f"  transient HTTP {e.code} on {method} {path}, retrying...")
                time.sleep(5)
                continue
            raise SystemExit(f"HTTP {e.code} on {method} {path}: {body[:500]}")


def git_blob_sha(content_bytes):
    h = hashlib.sha1()
    h.update(f"blob {len(content_bytes)}\0".encode("ascii"))
    h.update(content_bytes)
    return h.hexdigest()


def main():
    # 0. All files present.
    total = 0
    for repo_path, local in FILES:
        p = os.path.join(PUSH, local)
        assert os.path.exists(p), f"missing: {p}"
        total += os.path.getsize(p)
    print(f"pushing {len(FILES)} files, {total / 1e6:.1f} MB total")

    # 1. Head + tree must still be the verified ones.
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
    head = ref["object"]["sha"]
    if head != EXPECTED_HEAD:
        raise SystemExit(f"HEAD MOVED on {BRANCH}: {head} != verified {EXPECTED_HEAD} — aborting")
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    if commit["tree"]["sha"] != EXPECTED_TREE:
        raise SystemExit(f"TREE MISMATCH on {BRANCH}: {commit['tree']['sha']} != {EXPECTED_TREE} — aborting")
    print(f"head {head[:8]} tree {EXPECTED_TREE[:8]} verified — pushing to {BRANCH}")

    # 2. Blobs (SHA verified locally first).
    entries = []
    expected = {}
    for repo_path, local in FILES:
        content = open(os.path.join(PUSH, local), "rb").read()
        sha = git_blob_sha(content)
        expected[repo_path] = sha
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": base64.b64encode(content).decode("ascii"),
                    "encoding": "base64"})
        assert blob["sha"] == sha, f"blob SHA mismatch for {repo_path}"
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 3. Tree on the verified base tree.
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": EXPECTED_TREE, "tree": entries})
    print(f"tree {tree['sha']}")

    # 4. Commit.
    new_commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": COMMIT_MSG, "tree": tree["sha"],
                      "parents": [head]})
    print(f"commit {new_commit['sha']}")

    # 5. Update the ref (no force — fast-forward only).
    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": new_commit["sha"], "force": False})
    print(f"ref {BRANCH} -> {new_commit['sha'][:8]}")

    # 6. Verify every blob on origin via the contents API.
    ok = True
    for repo_path, sha in expected.items():
        q = urllib.parse.quote(repo_path)
        got = api("GET", f"/repos/{REPO}/contents/{q}?ref={BRANCH}")
        match = got.get("sha") == sha
        ok = ok and match
        print(f"  origin {'OK ' if match else 'FAIL'} {repo_path} sha {got.get('sha', '?')[:8]}")
    ref2 = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
    print(f"head now: {ref2['object']['sha'][:8]} (expected {new_commit['sha'][:8]})")
    if not ok or ref2["object"]["sha"] != new_commit["sha"]:
        raise SystemExit("ORIGIN VERIFICATION FAILED")
    print("PUSH VERIFIED — all blobs on origin match")
    with open(os.path.join(WORK, "PUSH_RECORD.json"), "w") as f:
        json.dump({"branch": BRANCH, "prev_head": head,
                   "commit": new_commit["sha"], "tree": tree["sha"],
                   "blobs": expected}, f, indent=1, sort_keys=True)


if __name__ == "__main__":
    main()
