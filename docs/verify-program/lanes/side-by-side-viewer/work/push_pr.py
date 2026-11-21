#!/usr/bin/env python3
"""Push the side-by-side viewer to Bannon via the Git Data API.

Branch muse/side-by-side-viewer, based on muse/k2-2k-move-study.
Creates the branch + a PR (base = K2 branch, so it stacks on PR #142).
No merge. PAT read from ~/workspace/mpersona-scaffold/.env (never printed).
"""
import base64, json, os, re, sys, urllib.request

REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "muse/k2-2k-move-study"
BRANCH = "muse/side-by-side-viewer"
WORK = os.path.dirname(os.path.abspath(__file__))
API = "https://api.github.com"

FILES = [
    ("tools/move-viewer/index.html", "index.html"),
    ("tools/move-viewer/viewer_data.json", "viewer_data.json"),
    ("tools/move-viewer/gore_frames_2k19.json", "gore_frames_2k19.json"),
    ("tools/move-viewer/gore_frames_aki.json", "gore_frames_aki.json"),
    ("tools/move-viewer/gore_vocab.json", "gore_vocab.json"),
    ("tools/move-viewer/wildebeest_rigged.glb", "sibling/WILDEBEEST_rigged.glb"),
    ("tools/move-viewer/build_viewer_data.py", "build_viewer_data.py"),
    ("tools/move-viewer/fetch_aki_clips.py", "fetch_aki_clips.py"),
    ("tools/move-viewer/gore_study.py", "gore_study.py"),
    ("tools/move-viewer/build_viewer2.py", "build_viewer2.py"),
    ("tools/move-viewer/build_family_map.py", "build_family_map.py"),
    ("tools/move-viewer/family_map.json", "family_map.json"),
    ("tools/move-viewer/index2.template.html", "index2.template.html"),
    ("tools/move-viewer/shot_panels.py", "shot_panels.py"),
    ("tools/move-viewer/README.md", "README.md"),
]

def token():
    env = open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")).read()
    m = re.search(r"^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$", env, re.M)
    if not m:
        raise SystemExit("PAT not found in .env")
    return m.group(1).strip().strip('"').strip("'")

TOK = token()

def req(method, path, body=None, ok=(200, 201)):
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(API + path, data=data, method=method, headers={
        "Authorization": "Bearer " + TOK,
        "Accept": "application/vnd.github+json",
        "User-Agent": "bannon-side-by-side-viewer-lane",
        "Content-Type": "application/json",
    })
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            return json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        detail = e.read().decode(errors="replace")[:500]
        raise SystemExit(f"{method} {path} -> {e.code}: {detail}")

def main():
    base = req("GET", f"/repos/{REPO}/git/ref/heads/{BASE_BRANCH}")
    base_sha = base["object"]["sha"]
    base_commit = req("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base_commit["tree"]["sha"]
    print("base", BASE_BRANCH, base_sha[:12], "tree", base_tree[:12])

    tree_entries = []
    for repo_path, local in FILES:
        data = open(os.path.join(WORK, local), "rb").read()
        blob = req("POST", f"/repos/{REPO}/git/blobs", {
            "content": base64.b64encode(data).decode(), "encoding": "base64"})
        tree_entries.append({"path": repo_path, "mode": "100644",
                             "type": "blob", "sha": blob["sha"]})
        print("blob", repo_path, len(data), "B ->", blob["sha"][:12])

    tree = req("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": tree_entries})
    print("tree", tree["sha"][:12])
    commit = req("POST", f"/repos/{REPO}/git/commits", {
        "message": ("Side-by-side move viewer: rigged-body review tool + Gore method proof\n\n"
                    "- tools/move-viewer/index.html: single-file viewer, all 175 moves on\n"
                    "  real rigged bodies (WILDEBEEST, 22 bones) — 2K19 source clip left,\n"
                    "  Bannon clip right, scrub/play, camera views, footage drop-in,\n"
                    "  confirm/flag review flow.\n"
                    "- Gore method proof: full 270-frame 2K19 study + full 26-channel AKI\n"
                    "  study + vocabulary (gore_*.json). 2K19 Gore passes the playback\n"
                    "  gate by eye; Bannon Gore is a 0.43s impact fragment only.\n"
                    "- Easy-family map (62 moves, 11 families) + production order.\n"
                    "- No sticks: the V1 stick-figure renderer is superseded, not shipped.\n"
                    "- Renders in place (no root motion yet — J_Hips Part B pending);\n"
                    "  footage capture still needs a browser agent.\n"),
        "tree": tree["sha"], "parents": [base_sha]})
    print("commit", commit["sha"][:12])

    try:
        req("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
        req("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
            {"sha": commit["sha"], "force": True})
        print("branch updated", BRANCH)
    except SystemExit as e:
        if "404" in str(e):
            req("POST", f"/repos/{REPO}/git/refs",
                {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
            print("branch created", BRANCH)
        else:
            raise

    prs = req("GET", f"/repos/{REPO}/pulls?head=mhvnsnt:{BRANCH}&state=open")
    if prs:
        print("PR already open:", prs[0]["number"], prs[0]["html_url"])
        return
    pr = req("POST", f"/repos/{REPO}/pulls", {
        "title": "Side-by-side move viewer (rigged bodies) + Gore method proof",
        "head": BRANCH, "base": BASE_BRANCH,
        "body": (
            "## What this is\n"
            "A standalone review tool: **every Bannon move, one by one, on real rigged bodies — the 2K19 source clip on the left, Bannon's current clip on the right** — so Mars confirms each move before it ships. Plus the Gore method-proof study (full frame-by-frame study + vocabulary + playback gate).\n\n"
            "**Stacks on #142** (K2 branch) so the per-move JSONs are present. No merge — Mars reviews first.\n\n"
            "## Open it\n"
            "Open `tools/move-viewer/index.html` in a browser. Single file, no build, no server. `?move=gore&pct=12&view=34` jumps to the Gore at impact.\n\n"
            "## Gore verdict (method proof)\n"
            "- **2K19 side PASSES the visual gate**: the full 270-frame study plays end to end and reads as a spear at every phase (run-up, shoulder drop, impact f32–33, flip to 120°, second drive, down sell). Judged by looking at the renders.\n"
            "- **Bannon side is only a 0.43 s impact fragment** (AKI_SPEAR_P1) — no run-up, no drive-through, no sell. That gap is the finding, not a bug.\n"
            "- Gore = Spear confirmed identical (42/A448 var 10, 270f). Spear's Bannon map hint (\"Drop Kick\", score 5) is a false friend — Gore's clip should serve Spear too.\n\n"
            "## Pairing counts\n"
            "175 moves: coverage FULL 3 / PARTIAL 138 / GAP 34. Bannon wired 6 / mapped 143 / none 26 — but only **5 Bannon skeletons render** (german_suplex is 'wired' with clip=null). Flags: 36 ambiguous primaries, 77 root-frame-ambiguous, 10 low-confidence.\n\n"
            "## Easy families (62 moves, production order)\n"
            "Spear (Gore proven) → powerbomb (+piledriver setup) → chokeslam → suplex → fallaway → clothesline/lariat → big boot → punches → strikes → elbows. Per-family status + real-match references + footage-capture spec are in the lane report.\n\n"
            "## Honest limits (labeled in the viewer)\n"
            "- Renders **in place** — root motion not decoded yet (J_Hips Part B pending); re-verify when it lands.\n"
            "- No real-footage comparison yet — footage capture needs a browser agent (spec in the lane report, Gore first).\n"
            "- 2K19 knees read almost straight; AKI handedness unverified; OM-x/z scale uncalibrated (units only).\n"
            "- K1 wiring is a follow-up (format incompatible). Mapped clips deliberately NOT rendered as pairings.\n\n"
            "## Supersedes\n"
            "The V1 stick-figure renderer (Mars rejected it) — not shipped. V1 charts unaffected.\n\n"
            "Lane report: `lanes/side-by-side-viewer/SIDE_BY_SIDE_VIEWER.md` in the verify-and-complete workdir."
        )})
    print("PR created:", pr["number"], pr["html_url"])

if __name__ == "__main__":
    main()
