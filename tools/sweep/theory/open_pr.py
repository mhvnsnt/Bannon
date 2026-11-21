#!/usr/bin/env python3
"""Open the Theory-model PR via the GitHub API. Reads the PAT from the
mpersona .env; NEVER prints the token (only the PR URL/number)."""
import json
import re
import urllib.request

tok = None
for line in open('/home/hatch/workspace/mpersona-scaffold/.env', encoding='utf-8'):
    m = re.match(r'GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$', line.strip())
    if m:
        tok = m.group(1).strip().strip('"').strip("'")
        break
assert tok, 'PAT not found in .env'

body = """Theory was the only one of Bannon's 34 characters with no rigged model and no default — she spawned in-game as the shared male brawler body (`WRECK_PATTERSON.glb`). This PR gives her a rigged default: her Attire 1 Tripo model (cat ears, goth look), CPU-rigged with the same 22-joint Mixamo-style rigid-part method as the Numbered. Her other three statics stay as back-of-line display-only sources.

**Path taken:** fallback rig (path 3 of Mars's method). Path 1 (modded model search) found no model of Bannon's Theory anywhere — she is a Bannon-original; path 2 (parts-mix) is not viable — no Tekken parts in-repo, the No Mercy pool is data-only N64 micro-fragments (max 50 verts labeled), 2K parts not in-repo yet. Full rationale in `docs/handoff/web-upgrade-theory-model.md`.

**What changed (13 files, +924/-28, no deletions)**
- `assets/characters/theory/theory_attire01_rigged.glb` (new, 31.4 MB meshopt): 1,029,244 verts, 22 joints, 1 skin, 0.9804 m
- `tools/models/rig_theory.py` (new): the rig script (Blender 4.0.2, CPU)
- `src/data/model_sources.json` + `roster.json` x2 + both HTML files: rigged source appended, `default_model` + `attires.ring1` set, bio NOTE updated
- `tools/models/gen_model_wiring.py`: inserts rows for chars who gain a default late; drops the stale THEORY comment; appends missing library rows
- `tools/models/patch_roster.py`: re-runs now update derived model fields from canonical JSON instead of asserting
- `tools/harness/capture_spawn.cjs` (new): spawn+screenshot harness
- `tools/harness/models_verify.cjs`: SAMPLES Theory entry -> rigged default; slow-VM watchdog tuning + no early break on a stale `_modelFailed` flag
- `tools/model_diag/skinqa.cjs`: denormalize quantized (normalized Uint8) skin weights before the CPU skinning math — gltfpack/Tripo meshopt GLBs store weights as 0..255 raw and r128 does not denormalize on read; without this the gate reported p95=103.4 on a correct rig

**Verification (all live, nothing widened)**
- skinqa PASS: p50 0, p95 0, max 0.0591 (the 50/50 seam blend), 22 joints, all 4 key bones; PERK control still PASSES
- `models_verify --cases THEORY` PASS: height 1.757 m vs 1.70 target (+3.4%, tolerance +/-12%); bones 22, mapped 19 (shoulders/elbows/hands/knees/feet/spine/chest/head)
- In-game before/after (Theory vs BANNON, same scene): before bound `WRECK_PATTERSON.glb` (58 bones); after bound `theory_attire01_rigged.glb` (22 bones, mapped 19). Frames + side-by-side in the lane's renders dir (see handoff doc for paths); LOOK-CHECK passed by eye — bulky male brawler -> slim goth cat-girl
- Syntax sweep 0 failures (222 + 214 inline blocks); `node --check` + `py_compile` clean
- Gitleaks: no new leaks (base HTML files carry the same 26 pre-existing generic-api-key matches)

**Notes**
- ToeBase bones carry ~0 verts (boot toes assign to Foot) — same as the proven Numbered rigs.
- The rigged GLB's meshopt output has no fallback buffers, so the harness exercises the real decoder path.
- NO merge — Mars reviews first.
"""

req = urllib.request.Request(
    'https://api.github.com/repos/mhvnsnt/Bannon/pulls',
    data=json.dumps({
        'title': "Theory's model upgrade: CPU-rigged Attire 1 as her default",
        'head': 'muse/web-upgrade-theory-model',
        'base': 'muse/web-upgrade',
        'body': body,
    }).encode('utf-8'),
    headers={'Authorization': 'token ' + tok,
             'Accept': 'application/vnd.github+json',
             'Content-Type': 'application/json'},
    method='POST')
with urllib.request.urlopen(req) as resp:
    pr = json.load(resp)
print('PR_NUMBER:', pr['number'])
print('PR_URL:', pr['html_url'])
print('STATE:', pr['state'], 'MERGEABLE:', pr.get('mergeable'))
