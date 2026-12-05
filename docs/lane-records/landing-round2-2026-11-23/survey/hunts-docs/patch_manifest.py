#!/usr/bin/env python3
"""Refine manifest.tsv dispositions from survey findings (read-only edit of
our own survey output — no repo writes)."""
import csv
import json
import os
from collections import Counter

HERE = os.path.dirname(os.path.abspath(__file__))
PATH = os.path.join(HERE, "manifest.tsv")

JOE_DOCS = {
    "joemashups-pull/DEEPDIVE-2026-11-22.sha256",
    "joemashups-pull/HALL-NASH-2026-11-22.sha256",
    "joemashups-pull/HUNT-NEWER-2026-11-22.sha256",
    "joemashups-pull/HUNT-OLDER-2026-11-22.sha256",
    "joemashups-pull/MARK_HENRY_by_r_2K24.sha256",
    "joemashups-pull/MATT_HARDY_V1_by_Jebuscrisps_2K26.sha256",
    "joemashups-pull/REFRESH-2026-11-21.md",
    "joemashups-pull/WS3-2026-11-22.sha256",
    "joemashups-pull/WS7-2026-11-22.sha256",
    "joemashups-pull/hunt-older-2026-11-22.log",
    "joemashups-pull/hunt-older-2026-11-22.results.tsv",
    "joemashups-pull/hunt-older-download.sh",
    "joemashups-pull/hunt-older-gen-worklist.py",
    "joemashups-pull/hunt-older-worklist.tsv",
    "joemashups-pull/mega_folder_dl.py",
}

PUSH_RECORD = {
    "arcade-handoffs-2026-11-22/PUSH-REPORT.md",
    "arcade-handoffs-2026-11-22/chunk.py",
    "arcade-handoffs-2026-11-22/decode-all.py",
    "arcade-handoffs-2026-11-22/push_driver.py",
    "arcade-handoffs-2026-11-22/stage_push.py",
    "arcade-handoffs-2026-11-22/push-state.json",
    "arcade-handoff-pickup/x",  # placeholder, never matches
    "arcade-handoffs-2026-11-22/stage-report.json",
    "arcade-handoffs-2026-11-22/batch-img-1.paths",
    "arcade-handoffs-2026-11-22/batch-img-2.paths",
    "arcade-handoffs-2026-11-22/batch-img-3.paths",
    "arcade-handoffs-2026-11-22/batch-text.paths",
    "arcade-handoffs-2026-11-22/push-staging.muse-github-snapshot-sync.json",
}

WH_STALE = {
    "western-heart-sourcing-rule/AGENTS.md",
    "western-heart-sourcing-rule/CANON.md",
    "western-heart-sourcing-rule/ROSTER.md",
}

rows = []
with open(PATH, newline="") as fh:
    r = csv.DictReader(fh, delimiter="\t")
    for row in r:
        rows.append(row)

for row in rows:
    p = row["local_path"]
    if p in WH_STALE:
        row["note"] = ("STALE LOCAL COPY — sourcing rule merged via western-heart "
                       "PR #1768 (2026-11-19); main is 382 commits ahead; DO NOT PUSH")
    elif p == "money-machine/top-10-money-software-2026-plain-terms.md":
        row["note"] = ("byte-identical to money-machine-hq PR #36 branch blob "
                       "(adb3e3dec4); PR #36 open + mergeable — merge it, no new landing")
    elif p in JOE_DOCS:
        name = p.split("/", 1)[1]
        row["recommended_destination"] = (
            f"Bannon:docs/joemashups-pull/{name}@muse/web-upgrade")
        row["status"] = "missing"
        row["note"] = "small hunt doc; land to docs/joemashups-pull/ (joins 4 existing repo files)"
    elif p.startswith("arcade-handoffs-2026-11-22/live-images/headshots/"):
        name = p.split("/")[-1]
        row["recommended_destination"] = (
            f"Bannon:moveset-creator/app/headshots-raw/{name}@muse/wrestling-arcade")
        row["status"] = "missing"
        row["note"] = "raw headshot JPG (round-1 backlog: 418 raw JPGs)"
    elif p.startswith("arcade-handoffs-2026-11-22/live-images/portraits/"):
        name = p.split("/")[-1]
        row["recommended_destination"] = (
            f"Bannon:moveset-creator/app/portraits-raw/{name}@muse/wrestling-arcade")
        row["status"] = "missing"
        row["note"] = "raw portrait JPG (round-1 backlog: 418 raw JPGs)"
    elif p in PUSH_RECORD:
        name = p.split("/", 1)[1]
        row["recommended_destination"] = (
            f"Bannon:docs/handoffs/push-record-359/{name}@muse/wrestling-arcade")
        row["status"] = "missing"
        row["note"] = "PR #359 push record (scripts + report + state)"
    elif p.startswith("arcade-handoffs-2026-11-22/push-staging/"):
        row["note"] = "duplicate of merged PR #359 content (b64 chunks + manifests); skip"
    elif p == "arcade-handoffs-2026-11-22/push-progress.log":
        row["note"] = "ephemeral push log; skip"
    elif p == "arcade-handoffs-2026-11-22/repo_styles.css":
        row["note"] = ("creator v8 stylesheet; landing lane to verify vs "
                       "moveset-creator/app CSS in repo, land if missing/differs")
    elif p.startswith("hall-nash-hunt/media-generation-") and p.endswith(".json"):
        row["note"] = "media-generation sidecar (runtime artifact); recommend SKIP — see plan"
    elif p.startswith("concretedragon-itch/builds/"):
        row["note"] = ("PAUSED side project; builds to Drive (2 files >100MB: "
                       "street-brawl-android.zip 204MB, street-brawl.apk 103MB)")
    elif p.startswith("concretedragon-itch/"):
        row["note"] = ("PAUSED side project; docs/screenshots landable to Bannon "
                       "docs/concretedragon-itch (373 KB total) if resumed")
    elif p in ("claude-handoff-commercial-grade.md", "claude-handoff-merge.md"):
        row["recommended_destination"] = (
            f"Bannon:docs/claude-handoff-pickup/{p}@muse/web-upgrade")
        row["status"] = "missing"
        row["note"] = "top-level Claude handoff doc; fold into claude-handoff-pickup group"
    elif p in ("koc2-english-push.muse-github-snapshot-sync.json",
               "western-heart-coverage.muse-github-snapshot-sync.json"):
        row["recommended_destination"] = (
            f"Bannon:docs/landing-records/{p}@muse/web-upgrade (proposed)")
        row["note"] = "push bookkeeping (sync record); decision item — see plan"
    elif p.startswith("mpersona-") or p.startswith("muse-backup-staging"):
        row["note"] = "MPersona paused; push bookkeeping — decision item, no MPersona push planned"

with open(PATH, "w", newline="") as fh:
    w = csv.DictWriter(fh, delimiter="\t", fieldnames=[
        "local_path", "size_bytes", "sha256", "recommended_destination",
        "status", "note"])
    w.writeheader()
    w.writerows(rows)

# refreshed stats
stats = {}
for row in rows:
    g = row["local_path"].split("/")[0]
    s = stats.setdefault(g, {"files": 0, "bytes": 0, "status": Counter(), "bytes_by_status": Counter()})
    s["files"] += 1
    s["bytes"] += int(row["size_bytes"])
    s["status"][row["status"]] += 1
    s["bytes_by_status"][row["status"]] += int(row["size_bytes"])
tot = Counter()
tot_b = Counter()
for row in rows:
    tot[row["status"]] += 1
    tot_b[row["status"]] += int(row["size_bytes"])
print("TOTAL rows:", len(rows))
print("by status:", dict(tot))
print("bytes by status:", {k: f"{v/1048576:.2f} MiB" for k, v in tot_b.items()})
for g in sorted(stats):
    s = stats[g]
    print(f"{g}: {s['files']} files, {s['bytes']/1048576:.2f} MiB, {dict(s['status'])}")
json.dump({"group_stats": {g: {"files": s["files"], "bytes": s["bytes"],
                               "status": dict(s["status"]),
                               "bytes_by_status": dict(s["bytes_by_status"])}
                          for g, s in stats.items()},
           "totals": {"rows": len(rows), "status": dict(tot),
                      "bytes_by_status": dict(tot_b)}},
          open(os.path.join(HERE, "compare.json"), "w"), indent=1)
print("patched manifest.tsv + compare.json")
