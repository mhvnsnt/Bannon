#!/usr/bin/env python3
"""Push the wave-2 audit deliverables as a PR vs muse/web-upgrade.

Adapted from push_pr.py (wave 1). Differences: HIDDEN-FINDS.md is an UPDATE
(wave-1 content verified as an exact prefix of the local file — pure append),
the other two files are NEW; verification is by blob SHA (the w2 JSON is
>1MB so the contents API truncates it — wave 1's step-9 "mismatch" artifact).
"""
import base64
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "muse/web-upgrade"
BRANCH = "muse/2k26-model-audit-w2"
W = "/home/hatch/workspace/bannon-2k26-model-audit"
FILES = [
    ("docs/2K26-HIDDEN-FINDS.md", f"{W}/deliverables/docs/2K26-HIDDEN-FINDS.md", "update"),
    ("docs/2K26-MODEL-AUDIT-WAVE2.md", f"{W}/deliverables/docs/2K26-MODEL-AUDIT-WAVE2.md", "new"),
    ("assets/data/2k26-model-audit-w2.json", f"{W}/deliverables/assets/data/2k26-model-audit-w2.json", "new"),
]
API = "https://api.github.com"


def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def req(method, path, body=None, ok=(200, 201)):
    r = urllib.request.Request(
        API + path,
        data=json.dumps(body).encode() if body is not None else None,
        method=method,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "X-GitHub-Api-Version": "2022-11-28",
                 "User-Agent": "bannon-2k26-model-audit-w2"})
    try:
        with urllib.request.urlopen(r) as resp:
            return resp.status, json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")


def main():
    # 1. current head (verified at push time)
    st, ref = req("GET", f"/repos/{REPO}/git/ref/heads/{BASE_BRANCH}")
    assert st == 200, (st, ref)
    base_sha = ref["object"]["sha"]
    print("base head:", base_sha)

    # 2. branch must not already exist
    st, _ = req("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
    assert st == 404, f"branch {BRANCH} already exists (status {st})"
    print("branch name free:", BRANCH)

    # 3. path expectations: HIDDEN-FINDS exists (update), other two are new
    for path, _, kind in FILES:
        st, got = req("GET", f"/repos/{REPO}/contents/{path}?ref={BASE_BRANCH}")
        if kind == "new":
            assert st == 404, f"{path} already exists on {BASE_BRANCH} (status {st})"
        else:
            assert st == 200, f"{path} should exist on {BASE_BRANCH} (status {st})"
            print(f"{path} exists on base (update), sha {got['sha'][:8]}")
    print("path expectations hold")

    # 4. blobs
    entries = []
    want_shas = {}
    for path, local, _ in FILES:
        raw = open(local, "rb").read()
        st, blob = req("POST", f"/repos/{REPO}/git/blobs",
                       {"content": base64.b64encode(raw).decode(),
                        "encoding": "base64"})
        assert st == 201, (st, blob)
        print("blob:", path, blob["sha"], f"({len(raw)} bytes)")
        want_shas[path] = blob["sha"]
        entries.append({"path": path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})

    # 5. tree
    st, tree = req("POST", f"/repos/{REPO}/git/trees",
                   {"base_tree": base_sha, "tree": entries})
    assert st == 201, (st, tree)
    print("tree:", tree["sha"])

    # 6. commit
    msg = ("2K26 full model audit — wave 2 (SDB name join: 247 slots unmasked)\n"
           "\n"
           "The SDB charId name join worked: 257 named -> 504 named of 937\n"
           "charIds (wave 2 found a 937th, 65535). MyGM stars table unmasked\n"
           "205 first-name-only slots; CharProfileTable name fields 42 more.\n"
           "Wave-1 ambiguities resolved (1343 = Chris Sabin, 453 = Jay Pierce,\n"
           "969 = Piper Niven, 1097 = Matt Ador, Ava = Ava Moreno); sentinels\n"
           "solved (65529-65534 are DUMMY template profiles, not people).\n"
           "Docs + data only, no engine changes.")
    st, commit = req("POST", f"/repos/{REPO}/git/commits",
                     {"message": msg, "tree": tree["sha"],
                      "parents": [base_sha]})
    assert st == 201, (st, commit)
    print("commit:", commit["sha"])

    # 7. branch ref
    st, _ = req("POST", f"/repos/{REPO}/git/refs",
                {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    assert st == 201, (st, _)
    print("branch created:", BRANCH)

    # 8. PR
    body = (
        "Wave 2 of the full 2K26 model audit (Mars's order 2026-11-22): the SDB\n"
        "charId name join ran — profile table + MyGM stars — and unmasked 247\n"
        "slots.\n\n"
        "## What's in here\n\n"
        "- `docs/2K26-HIDDEN-FINDS.md` — wave-2 section appended (finds 21–44)\n"
        "  + wave-1 corrections. The wave-1 section is untouched (verified: the\n"
        "  wave-1 file is an exact prefix of the new file).\n"
        "- `docs/2K26-MODEL-AUDIT-WAVE2.md` — the full wave-2 audit doc (new).\n"
        "- `assets/data/2k26-model-audit-w2.json` — 937 entries with `wave2`\n"
        "  blocks (new; slugs untouched, previous names preserved).\n\n"
        "## Headline numbers\n\n"
        "- 257 named → 504 named of 937 charIds (wave 2 found a 937th, 65535).\n"
        "- MyGM stars table unmasked 205 first-name-only slots; CharProfileTable\n"
        "  name fields unmasked 42 more.\n"
        "- Wave-1 ambiguities RESOLVED: 1343 Chris = Chris Sabin (NOT\n"
        "  Benoit/Jericho — both stay NOT in stock), 453 Jay = Jay Pierce (NOT\n"
        "  Jay-Z), 969 Piper = Piper Niven, 1097 Matt = Matt Ador, 882 Gunther =\n"
        "  Gunther McGirder (fictional — real Gunther is 911), Ava = Ava Moreno\n"
        "  (MyRISE character, NOT Ava Raine).\n"
        "- Sentinels SOLVED: 65529–65534 are DUMMY_REAL_NAME_ERA_0000 template\n"
        "  profiles (weight 1 lb, no height), 65528/65535 empty blob rows — NOT\n"
        "  people; same DUMMY profile on all 199 CAS templates + 1021–1023.\n"
        "- Best finds: Brock Lesnar '01 (264) hidden THIRD Brock slot with a\n"
        "  unique moveset + an exclusive finisher (54742) no one else uses;\n"
        "  Triple H '08 (418); TOM the camera guy (822, @CameraGuyTom, unique\n"
        "  high-flyer moveset); the 1010–1015 cut block (six slots, real bodies\n"
        "  + unique movesets, no names anywhere); 107 unreleased DLC codenames\n"
        "  (OLM_DLC_*); full 40-team table decoded.\n"
        "- Moveset forensics: only 462 distinct movesets for 673 records (54\n"
        "  shared-template clusters); 8 characters have EMPTY movesets.\n\n"
        "## Rules honored\n\n"
        "- Canon names are Mars's call only — the audit proposes, it assigns none.\n"
        "- Docs + data only. No engine changes.\n\n"
        "Merge sequencing is the merge coordinator's call; this lane does not merge."
    )
    st, pr = req("POST", f"/repos/{REPO}/pulls",
                 {"title": "2K26 full model audit — wave 2 (SDB name join: 247 slots unmasked)",
                  "head": BRANCH, "base": BASE_BRANCH, "body": body})
    assert st == 201, (st, pr)
    print("PR:", pr["number"], pr["html_url"])

    # 9. verify blobs on origin BY SHA (contents API truncates >1MB files)
    for path, local, _ in FILES:
        st, got = req("GET", f"/repos/{REPO}/contents/{path}?ref={BRANCH}")
        assert st == 200, (path, st, got)
        assert got["sha"] == want_shas[path], (
            f"{path}: sha mismatch on origin {got['sha']} != {want_shas[path]}")
        print("verified on origin by SHA:", path, got["sha"][:8],
              f"({got['size']} bytes)")
    print("ALL VERIFIED — PR", pr["number"])


if __name__ == "__main__":
    main()
