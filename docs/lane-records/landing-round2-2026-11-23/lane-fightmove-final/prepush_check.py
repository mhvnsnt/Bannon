#!/usr/bin/env python3
"""Pre-push verification for the fight/move final lane (read-only, ~10 calls).
1. Fetch web-upgrade head + the clips-animit subtree: prove 0 path overlap
   with the 7,458 new clips; record base blob SHAs of the 3 modified files.
2. Confirm clips-animit-retargeted/ does NOT exist yet on web-upgrade.
3. B2: compare the 4022 pair + moveid-map local bytes vs #529 branch blobs
   (muse/land-retarget-4022-r3) — must be identical.
Writes prepush_check.json + base_head.txt.
"""
import hashlib, json, os, sys, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/Bannon"
BASE = "muse/web-upgrade"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
RET = os.path.expanduser("~/workspace/arcade-fight-move-2k26/lane-retargeter")

def blob_sha(path):
    h = hashlib.sha1()
    h.update(b"blob %d\0" % os.path.getsize(path))
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    out = {}
    br = req(f"/repos/{REPO}/branches/{BASE}")
    head = br["commit"]["sha"]
    out["web_upgrade_head"] = head
    open(os.path.join(LANE, "base_head.txt"), "w").write(head + "\n")
    print(f"web-upgrade head: {head}")

    # 1. clips-animit subtree on web-upgrade
    listing = req(f"/repos/{REPO}/contents/assets/moves/2k26/clips-animit?ref={BASE}")
    on_branch = {e["name"]: e["sha"] for e in listing if e["type"] == "file"}
    print(f"clips-animit on web-upgrade: {len(on_branch)} files")
    out["clips_animit_on_webup"] = len(on_branch)
    rows_a = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "laneA.tsv"))]
    new_clips = [d.split("/")[-1] for _, d, _ in rows_a
                 if d.startswith("assets/moves/2k26/clips-animit/")
                 and d.split("/")[-1] not in ("clips-manifest.json", "decode-report.json")]
    overlap = [n for n in new_clips if n in on_branch]
    print(f"new clips: {len(new_clips)}; path overlap with web-upgrade: {len(overlap)}")
    assert not overlap, f"OVERLAP: {overlap[:10]}"
    out["clip_overlap"] = 0
    # base SHAs of the 3 modified files
    base_shas = {}
    for name in ("clips-manifest.json", "decode-report.json"):
        base_shas[f"assets/moves/2k26/clips-animit/{name}"] = on_branch[name]
    sel = req(f"/repos/{REPO}/contents/tools/2k26-clips-animit/selection-all-verified.json?ref={BASE}")
    base_shas["tools/2k26-clips-animit/selection-all-verified.json"] = sel["sha"]
    out["base_blob_shas"] = base_shas
    print("base blob SHAs (recorded before overwrite):")
    for k, v in base_shas.items():
        print(f"  {k}: {v}")
    # confirm the local Lane A selection differs from base (it should: extended)
    local_sel_sha = blob_sha(os.path.join(
        os.path.expanduser("~/workspace/arcade-fight-move-2k26/lane-conversion/out"),
        "tools/2k26-clips-animit/selection-all-verified.json"))
    print(f"  local Lane A selection blob SHA: {local_sel_sha} "
          f"(differs from base: {local_sel_sha != sel['sha']})")

    # 2. retargeted dir must not exist on web-upgrade yet
    try:
        req(f"/repos/{REPO}/contents/assets/moves/2k26/clips-animit-retargeted?ref={BASE}")
        print("!! clips-animit-retargeted ALREADY EXISTS on web-upgrade")
        out["retargeted_exists_on_webup"] = True
    except urllib.error.HTTPError as e:
        assert e.code == 404, e
        print("clips-animit-retargeted absent on web-upgrade (expected)")
        out["retargeted_exists_on_webup"] = False

    # 3. B2 4022 pair + moveid-map vs #529 branch blobs
    pr529 = req(f"/repos/{REPO}/pulls/529")
    b529 = pr529["head"]["ref"]
    out["pr529_branch"] = b529
    out["pr529_state"] = pr529["state"]
    print(f"#529 branch: {b529}, state: {pr529['state']}")
    tree = req(f"/repos/{REPO}/git/trees/{b529}:assets/moves/2k26/clips-animit-retargeted"
               "?recursive=1")
    assert not tree.get("truncated")
    branch_blobs = {t["path"]: t["sha"] for t in tree["tree"] if t["type"] == "blob"}
    print(f"#529 retargeted dir: {len(branch_blobs)} blobs: {sorted(branch_blobs)}")
    checks = {
        "2k26_2k26_suplex_8.json": os.path.join(RET, "moves/2k26_2k26_suplex_8.json"),
        "moveid-map.json": os.path.join(RET, "code/moveid_map.json"),
    }
    # the 4022 pair clips: find them by name in the local retargeted dir
    for h in ("5C4DB7777A3038D2", "A7904B6E8756D5A1"):
        checks[f"{h}.json"] = os.path.join(RET, f"clips/retargeted/{h}.json")
    ok = True
    for dest, src in checks.items():
        # dest may be nested (moves/...) — search branch blobs by basename
        matches = [p for p in branch_blobs if p.endswith(dest)]
        if not matches:
            print(f"  !! {dest}: NOT on #529 branch")
            ok = False
            continue
        p = matches[0]
        local = blob_sha(src)
        match = local == branch_blobs[p]
        print(f"  {p}: local {local[:12]} vs #529 {branch_blobs[p][:12]} — "
              f"{'IDENTICAL' if match else '!! DIFFERS'}")
        ok = ok and match
    out["b2_4022_identical_to_529"] = ok
    assert ok, "B2 4022 pair / moveid-map DIFFERS from #529 — STOP per task"
    json.dump(out, open(os.path.join(LANE, "prepush_check.json"), "w"), indent=1)
    print("PREPUSH CHECK OK")

if __name__ == "__main__":
    main()
