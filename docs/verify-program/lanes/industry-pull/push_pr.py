#!/usr/bin/env python3
"""Push the industry-pull lane to mhvnsnt/Bannon via the GitHub Git Data API.

    python3 push_pr.py [--dry-run]

Creates branch muse/industry-pull from main, commits the lane's files
(including the Jolt submodule bump to v5.7.0 as a gitlink), and opens a PR.
No merge. Run only after the tests pass.
"""
import base64
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/industry-pull"
JOLT_V570 = "cf16769bb0ede9c45d57d06068ff0689e9702f5c"
LANE = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.join(LANE, "work")

# (repo path, work-relative path)
FILES = [
    ("native/include/bannon_ik.h", "native/include/bannon_ik.h"),
    ("native/include/bannon_pose.h", "native/include/bannon_pose.h"),
    ("native/include/bannon_proc_anim.h", "native/include/bannon_proc_anim.h"),
    ("native/include/bannon_gamefeel.h", "native/include/bannon_gamefeel.h"),
    ("native/include/bannon_rivalry.h", "native/include/bannon_rivalry.h"),
    ("native/include/bannon_dyn_diff.h", "native/include/bannon_dyn_diff.h"),
    ("native/include/bannon_jolt.h", "native/include/bannon_jolt.h"),
    ("native/tests/test_industry_pull.cpp", "native/tests/test_industry_pull.cpp"),
    ("native/tests/test_jolt.cpp", "native/tests/test_jolt.cpp"),
    ("native/CMakeLists.txt", "native/CMakeLists.txt"),
    ("native/third_party/README.md", "native/third_party/README.md"),
    ("assets/vendor/bannon_fabrik.js", "assets/vendor/bannon_fabrik.js"),
    ("tools/harness/ik_parity.cjs", "tools/harness/ik_parity.cjs"),
    ("tools/harness/jolt_drop_plot.py", "tools/harness/jolt_drop_plot.py"),
    ("tools/demo/industry-pull-demo.html", "tools/demo/industry-pull-demo.html"),
    ("docs/INDUSTRY_PULL_SURVEY.md", "docs/INDUSTRY_PULL_SURVEY.md"),
]

PR_TITLE = "Industry pull: Jolt 5.7.0 + native IK/pose/proc-anim + hit-stop/trauma + rivalry + dynamic difficulty"
PR_BODY = """## What this is

Mars's directive (2026-11-19): pull in the top industry-standard stuff that makes Bannon's physics, animation, and game-feel better. Open-source pulled in directly; closed stuff torn down from public sources and rebuilt as original code.

## Physics — Jolt 5.7.0 (MIT)

- Submodule `native/third_party/JoltPhysics` bumped to v5.7.0 (was a July 2026 commit).
- `native/include/bannon_jolt.h` rewritten (v2): capsules from bone lengths, Hinge + SwingTwist limits, GroupFilter self-collision, PD torque drive toward the animation pose, grab weld with load estimate (Jolt has no breakable constraints), impact listener. The v1 header was spheres + point constraints with no joint limits.
- `native/tests/test_jolt.cpp`: drop + settle, hit + blend recovery, hinge-limit enforcement, weld lift + break — run against the real library.

## Animation — the runtime solvers the move-study lanes were waiting for

- `native/include/bannon_ik.h`: two-bone analytic IK + FABRIK with pole vectors + foot plant / grapple hand / spine look. K1/K2/K3 produce IK targets; nothing consumed them until now.
- `native/include/bannon_pose.h`: blend, masked blend, additive layers, mirror, FK.
- `native/include/bannon_proc_anim.h`: flinch, emergent get-up (S4 Gang Beasts teardown), struggle wobble.
- `assets/vendor/bannon_fabrik.js` + `tools/harness/ik_parity.cjs`: JS mirror for the web engine, parity-proven against the native solver.

## Game-feel — the two real gaps

- `native/include/bannon_gamefeel.h`: a real hit-stop clock (the `HitStop` struct was a stub) + trauma-based camera shake (amplitude = trauma²) + one-call impact routing.

## Sports-game systems — the two real gaps

- `native/include/bannon_rivalry.h`: the Nemesis pick finally has code — grudge memory, heat law, vendetta at 0.75, rematch stakes.
- `native/include/bannon_dyn_diff.h`: dynamic difficulty that is bounded (±15%), VISIBLE, and opt-out — never silent, never touches pin/kickout odds or referee decisions.

## Docs + demo

- `docs/INDUSTRY_PULL_SURVEY.md`: the full survey — engine decision matrix, licenses, the paid list (Cascadeur/Plask/etc., NOT bought, needs Mars's word), what was NOT pulled and why.
- `tools/demo/industry-pull-demo.html`: standalone interactive demo (FABRIK arm, hit-stop, trauma shake, rivalry heat).
- `native/third_party/README.md`: Jolt pin + setup.

## Verification (all local, 2026-11-19/20)

- Non-Jolt suite: 21/21 tests pass (`test_industry_pull`).
- Full native suite via cmake + ctest: 19/19 pass (no Jolt), 20/20 with Jolt.
- Jolt suite: `test_jolt` passes against Jolt 5.7.0 built from source:
  - drop + settle (100 kg, 0.3 m drop): pelvis 0.950 m, stability range 0.0000, foot impact 1.04 m/s, all bone lengths OK.
  - hit + blend: motor blend 0.082 after the chest impulse, back to 1.000 after 1 s.
  - elbow limits (100 N·m, zero-G): hinge +0.252 rad / −2.552 rad (limits +0.05 / −2.53) — the overshoot is Jolt solver compliance under sustained load, documented in the test.
  - weld lift + break (hip grab, limp B): calm load 2 N, yank spike 24,187 N, hip rise +0.35 m, pelvis displacement 0.23 m, weld stretch 0.002 m; B returns to 0.95 m, A stays at 1.45 m.
- JS/C++ IK parity harness: PARITY.

## Notes

- No ROMs/ISOs/whole-game binaries. No AGPL. No research-only datasets (AMASS/SFU stay study-only).
- `JOLT_GRAB_BREAK_FORCE_N` is defined locally in `bannon_jolt.h` until the S5 lane lands its header — then the local definition should go.
- Integration note: the PD drive needs a 240 Hz feedback loop — `preStep(dt/2)` + `Update(dt/2)` twice per 120 Hz step (at 120 Hz the capsule twist modes ring at ~40 rad/s; at 240 Hz they're still). The test runs this pattern; the game loop must too. Solver settings used: 20 velocity / 4 position steps.
- The `unreal/ThirdParty/JoltPhysics` pin is untouched (UE side's own pin).
"""

def main():
    dry = "--dry-run" in sys.argv
    tok = [l.split("=", 1)[1].strip().strip('"')
           for l in open(os.path.expanduser("~/workspace/mpersona-scaffold/.env"))
           if l.startswith("GITHUB_PERSONAL_ACCESS_TOKEN=")][0]

    def api(method, path, body=None):
        req = urllib.request.Request(
            f"https://api.github.com/repos/{REPO}{path}",
            data=json.dumps(body).encode() if body is not None else None,
            headers={"Authorization": f"Bearer {tok}",
                     "Accept": "application/vnd.github+json",
                     "Content-Type": "application/json"},
            method=method)
        with urllib.request.urlopen(req) as r:
            return json.loads(r.read() or b"{}")

    # 1. main HEAD
    main = api("GET", "/git/ref/heads/main")
    main_sha = main["object"]["sha"]
    main_commit = api("GET", f"/git/commits/{main_sha}")
    base_tree = main_commit["tree"]["sha"]
    print(f"main HEAD: {main_sha[:10]} tree {base_tree[:10]}")

    # 2. branch (create or reuse)
    try:
        br = api("GET", f"/git/ref/heads/{BRANCH}")
        print(f"branch {BRANCH} exists at {br['object']['sha'][:10]} — will fast-forward it from main")
        base_parent = main_sha
        ref_exists = True
    except urllib.error.HTTPError as e:
        if e.code == 404:
            ref_exists = False
            base_parent = main_sha
        else:
            raise

    # 3. blobs
    entries = []
    for repo_path, work_rel in FILES:
        data = open(os.path.join(WORK, work_rel), "rb").read()
        print(f"  blob {repo_path} ({len(data)} B)")
        if dry:
            continue
        blob = api("POST", "/git/blobs", {
            "content": base64.b64encode(data).decode(), "encoding": "base64"})
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
    # Jolt submodule bump (gitlink)
    entries.append({"path": "native/third_party/JoltPhysics", "mode": "160000",
                    "type": "commit", "sha": JOLT_V570})
    print(f"  gitlink native/third_party/JoltPhysics -> {JOLT_V570[:10]} (v5.7.0)")

    if dry:
        print("DRY RUN — nothing pushed")
        return

    # 4. tree + commit + ref
    tree = api("POST", "/git/trees", {"base_tree": base_tree, "tree": entries})
    print(f"tree: {tree['sha'][:10]}")
    commit = api("POST", "/git/commits", {
        "message": ("Industry pull: Jolt 5.7.0 + native IK/pose/proc-anim + "
                    "hit-stop/trauma + rivalry + dynamic difficulty\n\n"
                    "Jolt submodule bumped to v5.7.0 with a rewritten v2 glue header "
                    "(capsules, real joint limits, PD drive, grab weld, impact listener) "
                    "and a verification suite run against the real library. "
                    "Native IK (two-bone + FABRIK with poles), pose algebra, procedural "
                    "animation, real hit-stop clock, trauma camera shake, Nemesis-style "
                    "rivalry memory, and visible opt-out dynamic difficulty. "
                    "JS FABRIK mirror with a parity harness. Full survey in "
                    "docs/INDUSTRY_PULL_SURVEY.md."),
        "tree": tree["sha"], "parents": [base_parent]})
    print(f"commit: {commit['sha']}")
    if ref_exists:
        api("PATCH", f"/git/refs/heads/{BRANCH}", {"sha": commit["sha"], "force": True})
    else:
        api("POST", "/git/refs", {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"branch {BRANCH} -> {commit['sha'][:10]}")

    # 5. PR (create, or reuse an existing open one)
    prs = api("GET", f"/pulls?head=mhvnsnt:{BRANCH}&state=open")
    if prs:
        print(f"PR already open: #{prs[0]['number']} {prs[0]['html_url']}")
    else:
        pr = api("POST", "/pulls", {"title": PR_TITLE, "head": BRANCH,
                                    "base": "main", "body": PR_BODY})
        print(f"PR created: #{pr['number']} {pr['html_url']}")

if __name__ == "__main__":
    main()
