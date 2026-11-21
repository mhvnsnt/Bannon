import json, urllib.request, urllib.error
WS='/home/hatch/workspace'
tok=None
for line in open(WS+'/mpersona-scaffold/.env'):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok=line.strip().split('=',1)[1].strip('"\'')
def api(method, path, body=None):
    data=json.dumps(body).encode() if body is not None else None
    req=urllib.request.Request('https://api.github.com'+path, data=data, method=method,
        headers={'Authorization':'Bearer '+tok,'Accept':'application/vnd.github+json','Content-Type':'application/json'})
    try: return json.load(urllib.request.urlopen(req))
    except urllib.error.HTTPError as e:
        print('HTTP ERROR', e.code, path, e.read().decode()[:500]); raise

bannon_body = """Repo sweep (2026-11-20, main-chat handoff lane): loose Bannon/arcade items from the top of `~/workspace`, swept in as one additions-only commit. **29 files added, 0 changed, 0 deleted** (verified via compare API). No merges — for Mars's review.

## What landed

- **`docs/handoff/HANDOFF_OWNER_CURRENT.md`** — the one grokbot-survey file that was NOT in the repo. The other three (`CHARACTER_IMPORT_LOG.md`, `MUSE_AGENT_HANDOFF.md`, `NEW_ROSTER_CANDIDATES.md`) were byte-verified already on `muse/web-upgrade` and were not re-pushed. Note: an earlier lane reported all 4 as in-repo; this lane could not find `HANDOFF_OWNER_CURRENT.md` on `muse/web-upgrade`, `main`, `grok/handoff-runbook`, `docs/handoff-owner-requested-integration`, or 13 owner/merge branches, so it lands here.
- **`tools/harness/deliver_probe.cjs`, `iframe_timing.cjs`, `input_diag.cjs`** — probe scripts from the 2026-11-19/20 exertion/delivery/iframe verification work.
- **`docs/evidence/probes_2026-11-20/`** — 15 probe run logs/JSONs (deliver r14–r16 + final, exertion b3–b7 + visual, lift_truth, iframe_timing, rope_probe fixed run 2) + README explaining each. No overlap with the upgrade-lanes sweep (different files).
- **`docs/koc2/vpw2-koc2-shared-wrestlers.md` + `vpw2-koc2-side-by-side.md`** — the 47-shared-wrestlers list and the move-by-move VPW2↔KoC2 comparison (741 shared moves across 44 wrestlers), built 2026-11-20 from pre-decoded sources. `docs/koc2/` exists on `main` with 3 other files and no name collisions; this branch creates the dir on `muse/web-upgrade`.
- **`docs/sweep/push-records/`** — Muse snapshot-sync receipts (arcade ×6 pushes, canon, movelib) + `.paths` lists, with a README. The movelib receipt notes the local staged copy (150 moves) is superseded by the repo's 175-move version — do not re-push it.

## Already in the repo (verified, not re-pushed)

- Arcade push dir: 14/14 byte-identical on `muse/wrestling-arcade`.
- Canon roster: byte-identical on `main`.
- Retarget plan docs (`docs/AKI-RETARGET-PLAN.md`, `docs/TOKI2-SEMANTICS.md`): byte-identical on `muse/web-upgrade`.
- Showcase/ + hidden-25 visuals and the upgrade brief/handoff docs are covered by the sibling sweep lanes (`muse/sweep-renders-2k`, `muse/sweep-upgrade-lanes` plans) — not duplicated here.

## Checks

- Gitleaks 8.24.3 over the full payload: no leaks. Grep secret scan: zero hits.
- No ROMs, ISOs, game binaries, credentials, or `.env` files in this PR.
- Method: Git Data API from the verified base tree (no local clone — Bannon is 5.87 GB, disk quota is tight).
"""

wh_body = """Repo sweep (2026-11-20, main-chat handoff lane): the push receipts for the VPW2 English-complete push. **3 files added, 0 changed, 0 deleted** (verified via compare API). No merges — for Mars's review.

## What landed

- **`docs/sweep/push-records/vpw2-english-complete-push.muse-github-snapshot-sync.json`** — receipt for the 28-file push to `muse/vpw2-english-complete` (commit `adfeae4c`): README + WORKLOG + 10 tools + 16 translation JSONs. All 28 files byte-verified already on that branch — this PR only lands the receipt, not the content.
- **`docs/sweep/push-records/vpw2-english-complete-push-paths.txt`** — the 28-path list (NUL-separated).
- **`docs/sweep/push-records/README.md`** — explains what the receipts are.

## Checks

- Gitleaks 8.24.3 over the payload: no leaks.
- No ROMs, ISOs, game binaries, credentials, or `.env` files in this PR.
- Method: Git Data API from the verified base tree (no local clone).
"""

pr1=api('POST','/repos/mhvnsnt/Bannon/pulls',{'title':'Sweep: grokbot handoff, probe scripts + logs, VPW2/KoC2 docs, push receipts','head':'muse/sweep-bannon-handoff','base':'muse/web-upgrade','body':bannon_body})
print('Bannon PR:', pr1.get('number'), pr1.get('html_url'), 'mergeable:', pr1.get('mergeable'), 'state:', pr1.get('state'))
pr2=api('POST','/repos/mhvnsnt/western-heart/pulls',{'title':'Sweep: VPW2 English-complete push receipts','head':'muse/sweep-vpw2-handoff','base':'main','body':wh_body})
print('western-heart PR:', pr2.get('number'), pr2.get('html_url'), 'mergeable:', pr2.get('mergeable'), 'state:', pr2.get('state'))
json.dump({'bannon_pr':pr1.get('number'),'bannon_url':pr1.get('html_url'),'wh_pr':pr2.get('number'),'wh_url':pr2.get('html_url')}, open('/tmp/sweep-bannon-handoff/pr-result.json','w'))
