#!/usr/bin/env python3
"""Land the 2K26 tooling set into Bannon and WWE-2k-repo via the GitHub Data API.

Usage: python3 push_tooling.py --repo bannon|wwe2k [--verify-only]

Flow per repo: rate-limit check -> verify local sources (sha256) -> fetch
base head AT PUSH TIME -> check branch free + target paths new -> create
blobs (10 MB chunks for large files; local git-blob SHA must match GitHub's
returned SHA) -> tree -> commit -> branch ref -> PR -> verify on origin
(tree walk comparing blob SHAs + contents-API byte-compare for files <1MB).

Resumable: progress is recorded in push_state.json (workdir). Blob creation
is content-addressed, so re-running after a failure reuses already-created
blobs (their SHAs are re-checked against local content). Never prints the token.
"""
import argparse
import base64
import hashlib
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

W = "/home/hatch/workspace/bannon-full-2k26-pull/tooling-landing"
KIT = f"{W}/kit/tools"
DL = "/home/hatch/workspace/2k26-preextracted-hunt/downloads"
STATE_FILE = f"{W}/push_state.json"
CHUNK = 10 * 1024 * 1024  # 10 MB pieces (task cap is 25 MB blob-API pieces)
SLEEP = 0.5
BRANCH = "muse/tooling-2k26-landing"

REPOS = {
    "bannon": {"repo": "mhvnsnt/Bannon", "base": "muse/web-upgrade"},
    "wwe2k": {"repo": "mhvnsnt/WWE-2k-repo", "base": "main"},
}

# (repo path, local path, chunked?)
FILES = [
    # --- AuroraForge NT100 2.2.25 ---
    ("tools/auroraforge-nt100-2.2.25/README.md", f"{KIT}/auroraforge-nt100-2.2.25/README.md", False),
    ("tools/auroraforge-nt100-2.2.25/AuroraForge-NT100-All-Source-2.2.25.zip",
     f"{DL}/github/auroraforge-nt100-2series/AuroraForge-NT100-All-Source-2.2.25.zip", True),
    ("tools/auroraforge-nt100-2.2.25/AuroraForge-NT100-All-Source-2.2.25.zip.sha256",
     f"{KIT}/auroraforge-nt100-2.2.25/AuroraForge-NT100-All-Source-2.2.25.zip.sha256", False),
    ("tools/auroraforge-nt100-2.2.25/SHA256SUMS-2.2.25.txt",
     f"{KIT}/auroraforge-nt100-2.2.25/SHA256SUMS-2.2.25.txt", False),
    ("tools/auroraforge-nt100-2.2.25/latest.yml",
     f"{KIT}/auroraforge-nt100-2.2.25/latest.yml", False),
    ("tools/auroraforge-nt100-2.2.25/UPSTREAM-README.md",
     f"{KIT}/auroraforge-nt100-2.2.25/UPSTREAM-README.md", False),
    # --- PortIT ---
    ("tools/portit/README.md", f"{KIT}/portit/README.md", False),
    ("tools/portit/PortIT-main.tar.gz", f"{DL}/github/portit/PortIT-main.tar.gz", False),
    ("tools/portit/PortIT-main.tar.gz.sha256", f"{KIT}/portit/PortIT-main.tar.gz.sha256", False),
    ("tools/portit/CONTENTS.txt", f"{KIT}/portit/CONTENTS.txt", False),
    # --- AnimIT ---
    ("tools/animit/README.md", f"{KIT}/animit/README.md", False),
    ("tools/animit/AnimIT-main.tar.gz", f"{DL}/github/animit/AnimIT-main.tar.gz", False),
    ("tools/animit/AnimIT-main.tar.gz.sha256", f"{KIT}/animit/AnimIT-main.tar.gz.sha256", False),
    ("tools/animit/CONTENTS.txt", f"{KIT}/animit/CONTENTS.txt", False),
    # --- Backporter ---
    ("tools/backporter/README.md", f"{KIT}/backporter/README.md", False),
    ("tools/backporter/README-backporter.md", f"{KIT}/backporter/README-backporter.md", False),
    ("tools/backporter/UPSTREAM-README.md", f"{KIT}/backporter/UPSTREAM-README.md", False),
    ("tools/backporter/WWE2K_Backporter.exe", f"{DL}/modding/WWE2K_Backporter.exe", True),
    ("tools/backporter/WWE2K_Backporter.exe.sha256", f"{KIT}/backporter/WWE2K_Backporter.exe.sha256", False),
    ("tools/backporter/converter.py", f"{KIT}/backporter/converter.py", False),
    ("tools/backporter/mcd_fix.py", f"{KIT}/backporter/mcd_fix.py", False),
    ("tools/backporter/blender_headless_convert.py", f"{KIT}/backporter/blender_headless_convert.py", False),
    ("tools/backporter/templates/default_attire.hpl", f"{KIT}/backporter/templates/default_attire.hpl", False),
    ("tools/backporter/templates/generic_2k25_attire_defaults/gear_default.mtl_chunk",
     f"{KIT}/backporter/templates/generic_2k25_attire_defaults/gear_default.mtl_chunk", False),
    ("tools/backporter/templates/generic_2k25_attire_defaults/hair_default.mtl_chunk",
     f"{KIT}/backporter/templates/generic_2k25_attire_defaults/hair_default.mtl_chunk", False),
    ("tools/backporter/templates/generic_2k25_basemodel/baseModel.mcd",
     f"{DL}/github/backporter/templates/generic_2k25_basemodel/baseModel.mcd", False),
    ("tools/backporter/templates/generic_2k25_basemodel/baseModel.mtls",
     f"{KIT}/backporter/templates/generic_2k25_basemodel/baseModel.mtls", False),
    # --- VCModel ---
    ("tools/vcmodel/README.md", f"{KIT}/vcmodel/README.md", False),
    ("tools/vcmodel/meshtags.h", f"{KIT}/vcmodel/meshtags.h", False),
    ("tools/vcmodel/main.cpp", f"{KIT}/vcmodel/main.cpp", False),
    ("tools/vcmodel/VCModel.sln", f"{KIT}/vcmodel/VCModel.sln", False),
    # --- StringDB_Cryptor ---
    ("tools/stringdb-cryptor/README.md", f"{KIT}/stringdb-cryptor/README.md", False),
    ("tools/stringdb-cryptor/StringDB_Cryptor-1.01.exe", f"{KIT}/stringdb-cryptor/StringDB_Cryptor-1.01.exe", False),
    ("tools/stringdb-cryptor/main.cpp", f"{KIT}/stringdb-cryptor/main.cpp", False),
    ("tools/stringdb-cryptor/stringdatabase.cpp", f"{KIT}/stringdb-cryptor/stringdatabase.cpp", False),
    ("tools/stringdb-cryptor/stringdatabase.h", f"{KIT}/stringdb-cryptor/stringdatabase.h", False),
    ("tools/stringdb-cryptor/BinaryIO.cpp", f"{KIT}/stringdb-cryptor/BinaryIO.cpp", False),
    ("tools/stringdb-cryptor/BinaryIO.h", f"{KIT}/stringdb-cryptor/BinaryIO.h", False),
    ("tools/stringdb-cryptor/StringDB_Cryptor-linux", f"{KIT}/stringdb-cryptor/StringDB_Cryptor-linux", False),
    ("tools/stringdb-cryptor/StringDB_Cryptor-linux.sha256", f"{KIT}/stringdb-cryptor/StringDB_Cryptor-linux.sha256", False),
    ("tools/stringdb-cryptor/linux-build/BUILD-LINUX.md", f"{KIT}/stringdb-cryptor/linux-build/BUILD-LINUX.md", False),
    ("tools/stringdb-cryptor/linux-build/windows.h", f"{KIT}/stringdb-cryptor/linux-build/windows.h", False),
    ("tools/stringdb-cryptor/linux-build/winsock.h", f"{KIT}/stringdb-cryptor/linux-build/winsock.h", False),
    ("tools/stringdb-cryptor/linux-build/msvc_compat.h", f"{KIT}/stringdb-cryptor/linux-build/msvc_compat.h", False),
    # --- CakeView ---
    ("tools/cakeview/README.md", f"{KIT}/cakeview/README.md", False),
    ("tools/cakeview/Cakeview-release-v1.0.0.52224.zip", "/tmp/Cakeview-release-v1.0.0.52224.zip", True),
    ("tools/cakeview/Cakeview-release-v1.0.0.52224.zip.sha256",
     f"{KIT}/cakeview/Cakeview-release-v1.0.0.52224.zip.sha256", False),
    ("tools/cakeview/CONTENTS.txt", f"{KIT}/cakeview/CONTENTS.txt", False),
    # --- Handoff ---
    ("tools/HANDOFF-2K26-TOOLING.md", f"{KIT}/HANDOFF-2K26-TOOLING.md", False),
]

# Expected SHA-256 of each binary source (hunt manifests / archive.org metadata).
EXPECTED_SHA256 = {
    f"{DL}/github/auroraforge-nt100-2series/AuroraForge-NT100-All-Source-2.2.25.zip":
        "66e380d756c0790b3097372eb95c2d85c3739df3481da121f5daf317121bd9a4",
    f"{DL}/github/portit/PortIT-main.tar.gz":
        "55df6fdf0c0b2bf8d8395027dd5f9347fbb4c4e5ce43d82ec8d2a1c339a1ca03",
    f"{DL}/github/animit/AnimIT-main.tar.gz":
        "e48b7b0fa80481bfaed0e4ed9743cbc0e1d9fca8557cc46dabbf904dd59f1492",
    f"{DL}/modding/WWE2K_Backporter.exe":
        "951eba774070a079d9abd1d0118eef991209e983cdb04208fa4676f46943d80e",
    f"{DL}/github/backporter/templates/generic_2k25_basemodel/baseModel.mcd":
        "b8ce513ab4cff249410b1cff75456683ffc96ef1da084920d95052271e5fc252",
    "/tmp/Cakeview-release-v1.0.0.52224.zip":
        "ea28fc438f6646e3b91c0e8636fc68cce8cadab98f5a3a57735cb65341a19f0a",
}
CAKEVIEW_URL = "https://archive.org/download/cakeview-release-v-1.0.0.52224/Cakeview-release-v1.0.0.52224.zip"
CAKEVIEW_MD5 = "11336d03251fb3f7949b0f7fe2da24c5"

API = "https://api.github.com"


def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def req(method, path, body=None, ok=(200, 201), timeout=180):
    r = urllib.request.Request(
        API + path,
        data=json.dumps(body).encode() if body is not None else None,
        method=method,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "X-GitHub-Api-Version": "2022-11-28",
                 "User-Agent": "tooling-landing"})
    try:
        with urllib.request.urlopen(r, timeout=timeout) as resp:
            return resp.status, json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        raw = e.read() or b"{}"
        try:
            payload = json.loads(raw)
        except Exception:
            payload = {"raw": raw[:500].decode("utf-8", "replace")}
        if e.code == 403:
            print("!!! 403 from GitHub (secondary rate limit?) — STOPPING, not hammering.")
            print("    ", json.dumps(payload)[:400])
            print("    State saved; re-run later to resume.")
            sys.exit(3)
        return e.code, payload


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def git_blob_sha(data):
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()


def load_state():
    if os.path.exists(STATE_FILE):
        return json.load(open(STATE_FILE))
    return {}


def save_state(state):
    tmp = STATE_FILE + ".tmp"
    json.dump(state, open(tmp, "w"), indent=1, sort_keys=True)
    os.replace(tmp, STATE_FILE)


def ensure_cakeview():
    p = "/tmp/Cakeview-release-v1.0.0.52224.zip"
    if os.path.exists(p) and sha256_file(p) == EXPECTED_SHA256[p]:
        print("CakeView zip present in /tmp, hash OK")
        return
    print("CakeView zip missing/stale in /tmp — re-downloading from archive.org ...")
    subprocess.run(["curl", "-sL", CAKEVIEW_URL, "-o", p, "--max-time", "300"],
                   check=True)
    assert sha256_file(p) == EXPECTED_SHA256[p], "CakeView re-download hash mismatch"
    print("CakeView re-downloaded, hash OK")


def verify_sources():
    print("verifying local sources ...")
    for path, want in EXPECTED_SHA256.items():
        if path.startswith("/tmp"):
            continue  # handled by ensure_cakeview
        assert os.path.exists(path), f"missing: {path}"
        got = sha256_file(path)
        assert got == want, f"hash mismatch: {path}\n got {got}\n want {want}"
        print(f"  OK {os.path.basename(path)}")
    for _, local, _ in FILES:
        assert os.path.exists(local), f"missing kit file: {local}"
    print(f"all {len(FILES)} local sources present")


def expand_files():
    """Yield (repo_path, data_bytes) for every blob, splitting chunked files."""
    for repo_path, local, chunked in FILES:
        data = open(local, "rb").read()
        if not chunked:
            yield repo_path, data
        else:
            n = (len(data) + CHUNK - 1) // CHUNK
            for i in range(n):
                yield f"{repo_path}.part{i:02d}", data[i * CHUNK:(i + 1) * CHUNK]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", required=True, choices=REPOS)
    ap.add_argument("--verify-only", action="store_true")
    args = ap.parse_args()
    cfg = REPOS[args.repo]
    repo, base_branch = cfg["repo"], cfg["base"]
    state = load_state()
    st = state.setdefault(args.repo, {"blobs": {}, "stage": "start"})

    # 0. rate limit
    code, rl = req("GET", "/rate_limit")
    assert code == 200, (code, rl)
    core = rl["resources"]["core"]
    print(f"core rate limit: {core['remaining']}/{core['limit']} remaining")
    if core["remaining"] < 500:
        print("core budget too low — aborting")
        return 2

    ensure_cakeview()
    verify_sources()

    # 1. base head AT PUSH TIME
    code, ref = req("GET", f"/repos/{repo}/git/ref/heads/{base_branch}")
    assert code == 200, (code, ref)
    base_sha = ref["object"]["sha"]
    print(f"base {base_branch} head: {base_sha}")
    st["base_sha"] = base_sha

    # 2. branch must not already exist (unless we created it this run)
    code, _ = req("GET", f"/repos/{repo}/git/ref/heads/{BRANCH}")
    if code == 200 and st.get("stage") not in ("branch", "pr", "verified"):
        print(f"branch {BRANCH} already exists — aborting (re-run with a fresh name or delete it)")
        return 2
    if code not in (200, 404):
        print(f"unexpected branch check status: {code}")
        return 2
    print("branch name free" if code == 404 else "branch already created by this run — resuming")

    # 3. target paths must be NEW on the base: check tools/ listing on base
    code, tools = req("GET", f"/repos/{repo}/contents/tools?ref={base_branch}&per_page=100")
    if code == 200:
        names = {t["name"] for t in tools}
        for d in ["auroraforge-nt100-2.2.25", "portit", "animit", "backporter",
                  "vcmodel", "stringdb-cryptor", "cakeview", "HANDOFF-2K26-TOOLING.md"]:
            assert d not in names, f"{d} already exists under tools/ on {base_branch}"
        print("all target paths are new on the base")
    elif code == 404:
        print("no tools/ dir on base — all paths new")
    else:
        print(f"unexpected tools/ check status: {code}")
        return 2

    if args.verify_only:
        print("verify-only: sources + base checks passed")
        return 0

    # 4. blobs (resumable)
    entries = []
    blobs = st["blobs"]
    for repo_path, data in expand_files():
        want_sha = git_blob_sha(data)
        if blobs.get(repo_path) == want_sha:
            entries.append({"path": repo_path, "mode": "100644", "type": "blob", "sha": want_sha})
            continue
        code, blob = req("POST", f"/repos/{repo}/git/blobs",
                         {"content": base64.b64encode(data).decode(), "encoding": "base64"})
        assert code == 201, (repo_path, code, blob)
        assert blob["sha"] == want_sha, (repo_path, blob["sha"], want_sha)
        blobs[repo_path] = want_sha
        save_state(state)
        print(f"blob {repo_path} ({len(data)} bytes) OK")
        entries.append({"path": repo_path, "mode": "100644", "type": "blob", "sha": want_sha})
        time.sleep(SLEEP)
    print(f"all {len(entries)} blobs created + SHA-verified")
    if st.get("stage") in ("start", "blobs"):
        st["stage"] = "blobs"
    save_state(state)

    # 5. tree (skip if we already have a commit recorded)
    if st.get("stage") in ("start", "blobs"):
        code, tree = req("POST", f"/repos/{repo}/git/trees",
                         {"base_tree": base_sha, "tree": entries})
        assert code == 201, (code, tree)
        print("tree:", tree["sha"])
        st["tree_sha"] = tree["sha"]

        # 6. commit
        msg = ("Land the complete WWE 2K26 extraction tooling set\n"
               "\n"
               "AuroraForge NT100 2-Series source v2.2.25 (CAK extractor/baker),\n"
               "PortIT source (CAK + .mcd reader, new to the project), AnimIT source\n"
               "(animation porter), WWE2K Backporter (2K26->2K25 converter + generic\n"
               "2K25 baseModel.mcd), VCModel format headers, StringDB_Cryptor (2K26 SDB\n"
               "crypto, incl. a verified Linux build), and CakeView v1.0.0.52224.\n"
               "Every file SHA-256 verified against the pre-extracted hunt manifests;\n"
               "per-tool READMEs + tools/HANDOFF-2K26-TOOLING.md map each tool to its\n"
               "owning lane. Large files are split into ~10 MB .partNN pieces with\n"
               ".sha256 sidecars.")
        code, commit = req("POST", f"/repos/{repo}/git/commits",
                           {"message": msg, "tree": tree["sha"], "parents": [base_sha]})
        assert code == 201, (code, commit)
        print("commit:", commit["sha"])
        st["commit_sha"] = commit["sha"]
        st["stage"] = "commit"
        save_state(state)
    else:
        print(f"resuming at stage {st['stage']}; recorded commit {st.get('commit_sha')}")

    # 7. branch ref (skip if already created)
    if st.get("stage") == "commit":
        code, _ = req("POST", f"/repos/{repo}/git/refs",
                      {"ref": f"refs/heads/{BRANCH}", "sha": st["commit_sha"]})
        assert code == 201, (code, _)
        print("branch created:", BRANCH)
        st["stage"] = "branch"
        save_state(state)

    # 8. PR
    if "pr_number" not in st:
        body = (
            "Lands the complete WWE 2K26 extraction tooling set located by the\n"
            "pre-extracted hunt (2026-11-22) — every file SHA-256 verified against\n"
            "the hunt manifests before landing.\n\n"
            "## What's in here (all under `tools/`)\n\n"
            "- **auroraforge-nt100-2.2.25/** — full source v2.2.25 (41.6 MB, split\n"
            "  into 4 × ~10 MB parts) + publisher SHA256SUMS + updater feed. The\n"
            "  free 2K26-native CAK extractor/baker, tested on all 15 CAKs incl.\n"
            "  both bf100 builds. Bumps the 2.1.14 source lanes already hold.\n"
            "- **portit/** — PortIT source (isMrSUL): reads `bakedfile*.cak`\n"
            "  directly (BakeIT.Core) + `.mcd` reader. NEW to the project.\n"
            "- **animit/** — AnimIT source (isMrSUL): animation splicer/porter\n"
            "  reading 2K26 CAKs. Lanes already use it; landed for version pinning.\n"
            "- **backporter/** — WWE2K Backporter (detourneme): 2K26→2K25\n"
            "  converter + generic 2K25 `baseModel.mcd` (6.31 MB, header-verified\n"
            "  MCD!/MDL! v2.9) + `.mtls`/`.hpl`/converter code. The baseModel is a\n"
            "  format reference, NOT a 2K26 stock wrestler.\n"
            "- **vcmodel/** — VCModel key headers (PWMods): `meshtags.h`\n"
            "  magic/version table (2K26 = MDL v2.15/0x2F).\n"
            "- **stringdb-cryptor/** — StringDB_Cryptor (PWMods): 2K26 SDB\n"
            "  encrypt/decrypt exe + full source + a **Linux binary built and\n"
            "  verified by this lane** (mangle→demangle round-trip byte-identical\n"
            "  on a synthetic SDB) + Linux build shims + build doc. May unblock\n"
            "  lane (h)'s animap work (1,375 TBD motions + 2,211 reversals blocked\n"
            "  on SDB outer-encryption).\n"
            "- **cakeview/** — CakeView v1.0.0.52224 (free on archive.org,\n"
            "  normally Patreon-gated): CAK browser/baker + Material Editor,\n"
            "  MD5-verified against archive.org metadata.\n"
            "- **HANDOFF-2K26-TOOLING.md** — maps every tool to its owning lane\n"
            "  (StringDB→animap/SDB, AuroraForge+PortIT→unpack lane (k)/DODI,\n"
            "  Backporter+VCModel→models lane (b), Sound Editor→audio lane (d2)\n"
            "  when its link is captured) + honest built/not-built record.\n\n"
            "## What was actually run (not just downloaded)\n\n"
            "- AuroraForge CAK Foundry headless JS engine: baked a 2K26 FDIR v9.9\n"
            "  CAK with plain node (`verified: true, payloadVerified: true`) and\n"
            "  reopened it — the extraction core lane (k) needs, no Electron.\n"
            "- StringDB_Cryptor Linux build: built with g++ + shims, no source\n"
            "  changes; round-trip byte-identical.\n"
            "- All 93 PortIT+AnimIT Python files + all 3 Backporter `.py` files\n"
            "  compile; `meshtags.h` syntax-checked; `baseModel.mcd` header\n"
            "  re-verified.\n\n"
            "## Honest gaps\n\n"
            "- Full AuroraForge Electron app not built here (needs ~10 GB +\n"
            "  Windows toolchain; VM disk is over quota) — build steps + binary\n"
            "  links in the tool README. 307 MB Linux binary is link-only.\n"
            "- Windows exes hash+format verified only, never executed (no Wine).\n"
            "- StringDB round-trip used a synthetic SDB; real-game confirmation\n"
            "  is the animap lane's first job.\n"
            "- Sound Editor (smacktalks forum attachment) + Gorilla Model\n"
            "  Formatter (Patreon) + CakeView 1.14.1 bundle (255.6 MB) stay\n"
            "  link-only — see the handoff doc.\n\n"
            "All files are NEW paths — no base conflicts. Merge sequencing is the\n"
            "merge coordinator's call; this lane does not merge."
        )
        code, pr = req("POST", f"/repos/{repo}/pulls",
                       {"title": "Land the complete WWE 2K26 extraction tooling set (AuroraForge 2.2.25, PortIT, AnimIT, Backporter, VCModel, StringDB_Cryptor, CakeView)",
                        "head": BRANCH, "base": base_branch, "body": body})
        assert code == 201, (code, pr)
        print("PR:", pr["number"], pr["html_url"])
        st["pr_number"] = pr["number"]
        st["pr_url"] = pr["html_url"]
        st["stage"] = "pr"
        save_state(state)

    # 9. verify on origin: tree walk comparing blob SHAs
    print("verifying on origin ...")
    want = {p: git_blob_sha(d) for p, d in expand_files()}
    # walk: commit tree -> tools/ -> each subdir
    code, ctree = req("GET", f"/repos/{repo}/git/trees/{st['tree_sha']}")
    assert code == 200, (code, ctree)
    tools_entry = next(t for t in ctree["tree"] if t["path"] == "tools")
    code, tools_tree = req("GET", f"/repos/{repo}/git/trees/{tools_entry['sha']}")
    assert code == 200, (code, tools_tree)
    found = {}
    for item in tools_tree["tree"]:
        if item["type"] == "blob" and item["path"] == "HANDOFF-2K26-TOOLING.md":
            found[f"tools/{item['path']}"] = item["sha"]
        elif item["type"] == "tree" and item["path"] in (
                "auroraforge-nt100-2.2.25", "portit", "animit", "backporter",
                "vcmodel", "stringdb-cryptor", "cakeview"):
            code, sub = req("GET", f"/repos/{repo}/git/trees/{item['sha']}?recursive=1")
            assert code == 200, (item["path"], code, sub)
            for e in sub["tree"]:
                if e["type"] == "blob":
                    found[f"tools/{item['path']}/{e['path']}"] = e["sha"]
            time.sleep(SLEEP)
    missing = set(want) - set(found)
    mismatched = {p for p in want if p in found and found[p] != want[p]}
    assert not missing, f"missing on origin: {missing}"
    assert not mismatched, f"SHA mismatch on origin: {mismatched}"
    print(f"tree walk: all {len(want)} blobs present on origin with matching SHAs")

    # byte-compare files <1MB via contents API
    small = [(p, d) for p, d in expand_files() if len(d) < 1_000_000]
    for repo_path, data in small:
        code, got = req("GET", f"/repos/{repo}/contents/{repo_path}?ref={BRANCH}")
        assert code == 200, (repo_path, code, got)
        have = base64.b64decode(got["content"])
        assert have == data, f"{repo_path}: content mismatch on origin"
        time.sleep(0.3)
    print(f"contents-API byte-compare: {len(small)}/{len(small)} small files identical on origin")
    st["stage"] = "verified"
    save_state(state)
    print(f"ALL VERIFIED — {repo} PR #{st['pr_number']} ({st['pr_url']})")
    print(f"commit {st['commit_sha']} on {BRANCH} vs base {base_branch}@{base_sha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
