#!/usr/bin/env python3
"""Bio-schema normalization lane: fetch + snapshot Section A/B/C bios via GitHub API.

No clone. Reads PAT from ~/workspace/mpersona-scaffold/.env (never printed).
Snapshots raw pre-normalization content to lanes/bios-normalize/snapshots/.
"""
import base64
import json
import re
import urllib.request
from pathlib import Path

LANE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes" / "bios-normalize"
SNAP = LANE / "snapshots"
REPO = "mhvnsnt/Bannon"

env = Path.home() / "workspace" / "mpersona-scaffold" / ".env"
TOKEN = re.search(r"^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$",
                  env.read_text(), re.MULTILINE).group(1).strip()
API = "https://api.github.com"


def call(method, path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(
        API + path, data=data, method=method,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "BannonCanonBot/1.0"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)


def fetch_section(branch, prefix, outdir):
    """Download every file under prefix on branch into outdir (raw bytes)."""
    ref = call("GET", f"/repos/{REPO}/git/refs/heads/{branch}")
    head = ref["object"]["sha"]
    commit = call("GET", f"/repos/{REPO}/git/commits/{head}")
    tree = call("GET", f"/repos/{REPO}/git/trees/{commit['tree']['sha']}?recursive=1")
    paths = [t["path"] for t in tree["tree"]
             if t["path"].startswith(prefix) and t["type"] == "blob"]
    outdir.mkdir(parents=True, exist_ok=True)
    (outdir / "HEAD.json").write_text(json.dumps(
        {"branch": branch, "head": head, "paths": sorted(paths)}, indent=2))
    for p in paths:
        name = p.split("/")[-1]
        blob = call("GET", f"/repos/{REPO}/contents/{p}?ref={branch}",
                    ) if False else None
        # Use the git blob endpoint via tree sha instead (contents API is rate-heavy
        # but fine); simpler: fetch via git/trees entry sha.
    return head, paths


def fetch_blobs(branch, prefix, outdir):
    ref = call("GET", f"/repos/{REPO}/git/refs/heads/{branch}")
    head = ref["object"]["sha"]
    commit = call("GET", f"/repos/{REPO}/git/commits/{head}")
    tree = call("GET", f"/repos/{REPO}/git/trees/{commit['tree']['sha']}?recursive=1")
    entries = [t for t in tree["tree"]
               if t["path"].startswith(prefix) and t["type"] == "blob"]
    outdir.mkdir(parents=True, exist_ok=True)
    (outdir / "HEAD.json").write_text(json.dumps(
        {"branch": branch, "head": head,
         "paths": sorted(t["path"] for t in entries)}, indent=2))
    for t in entries:
        dest = outdir / t["path"].split("/")[-1]
        if dest.exists() and dest.stat().st_size > 0:
            continue
        blob = call("GET", f"/repos/{REPO}/git/blobs/{t['sha']}")
        raw = base64.b64decode(blob["content"])
        (outdir / t["path"].split("/")[-1]).write_bytes(raw)
    return head, len(entries)


if __name__ == "__main__":
    for branch, prefix, name in [
        ("muse/d4a-bios-a", "canon/bios/section-a/", "section-a"),
        ("muse/d4b-bios-b", "canon/bios/section-b/", "section-b"),
        ("muse/d4c-bios-c", "canon/bios/section-c/", "section-c"),
    ]:
        head, n = fetch_blobs(branch, prefix, SNAP / name)
        print(f"{name}: {n} files, head {head[:12]}")
