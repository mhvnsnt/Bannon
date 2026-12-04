#!/usr/bin/env python3
"""Verify every Batch A PR blob on origin matches the local commit.

For each of the 29 PR files, fetches the blob SHA from the GitHub
contents API at ref muse/wave3j-batch-a and compares it with the local
`git rev-parse HEAD:<path>`. Also re-checks the PR's mergeable state.
Reads the PAT from ~/workspace/mpersona-scaffold/.env. Never prints it.
"""
import json
import os
import re
import subprocess
import urllib.request

REPO = os.path.expanduser("~/workspace/bannon-wave3h")
REF = "muse/wave3j-batch-a"

FILES = [
    "BANNON_v150.html",
    "BANNON_v150.src.html",
    "src/data/model_sources.json",
    "tools/mcd2glb/texture_glbs.py",
    "tools/models/gen_model_wiring.py",
    "tools/models/merge_wave3j_models.py",
    "assets/models/2k26/wave3j-index.json",
    "assets/models/2k26/roster-meta-wave3j.json",
    "docs/WAVE3J_CANON.md",
    "docs/WAVE3J_CONVERSION.md",
    "tools/yobj2glb/batch_pac_batcha.py",
    "tools/yobj2glb/cut_kawada_tights.py",
    "tools/yobj2glb/jboy_merge_part.py",
    "tools/yobj2glb/repair_skin.py",
    "tools/yobj2glb/texture_jboy_edge.py",
    "assets/models/2k26/crux/crux_christian_2k22.glb",
    "assets/models/2k26/vince_m/vince_m_1998.glb",
    "assets/models/2k26/vince_m/vince_m_1998_suit.glb",
    "assets/models/2k26/vince_m/vince_m_1980s_announcer.glb",
    "assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb",
    "assets/models/2k26/captain_unity/captain_unity_judgement_day.glb",
    "assets/models/2k26/captain_unity/captain_unity_no_way_out.glb",
    "assets/models/2k26/x_kid/x_kid_syxx_2k25.glb",
    "assets/models/2k26/x_kid/x_kid_xpac_2022.glb",
    "assets/models/2k26/agent_canuck/agent_canuck_gedo.glb",
    "assets/models/2k26/agent_canuck/agent_canuck_gedo_koc2.glb",
    "assets/models/2k26/machine_tiger/machine_tiger_kawada.glb",
    "assets/models/2k26/ass_man_billy/billy_gunn.glb",
    "assets/models/2k26/cold_frost/cold_frost_hase_koc2.glb",
]


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def api_get(token, url):
    req = urllib.request.Request(url, headers={
        "Authorization": f"Bearer {token}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-batcha-lane",
    })
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)


def main():
    token = load_token()
    ok = bad = 0
    for path in FILES:
        local = subprocess.run(
            ["git", "rev-parse", "HEAD:" + path],
            cwd=REPO, capture_output=True, text=True).stdout.strip()
        remote = api_get(
            token,
            "https://api.github.com/repos/mhvnsnt/Bannon/contents/%s?ref=%s"
            % (path, REF))
        rsha = remote.get("sha")
        if rsha == local:
            ok += 1
        else:
            bad += 1
            print("MISMATCH %s: local %s origin %s" % (path, local, rsha))
    print("blobs verified: %d/%d OK, %d MISMATCH" % (ok, len(FILES), bad))
    pr = api_get(token, "https://api.github.com/repos/mhvnsnt/Bannon/pulls/308")
    print("PR #308:", pr["state"], "| mergeable:", pr.get("mergeable"),
          "| mergeable_state:", pr.get("mergeable_state"),
          "| head:", pr["head"]["sha"][:12],
          "| base:", pr["base"]["ref"], pr["base"]["sha"][:12])
    print("additions:", pr.get("additions"), "deletions:", pr.get("deletions"),
          "changed_files:", pr.get("changed_files"))


if __name__ == "__main__":
    main()
