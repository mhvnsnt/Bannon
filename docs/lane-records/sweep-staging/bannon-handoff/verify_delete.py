import json, urllib.request, urllib.parse, subprocess, base64
WS='/home/hatch/workspace'
PAY='/tmp/sweep-bannon-handoff/payload'
tok=None
for line in open(WS+'/mpersona-scaffold/.env'):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok=line.strip().split('=',1)[1].strip('"\'')
def api(path):
    req=urllib.request.Request('https://api.github.com'+path, headers={'Authorization':'Bearer '+tok,'Accept':'application/vnd.github+json'})
    try: return json.load(urllib.request.urlopen(req))
    except urllib.error.HTTPError as e: return {'_http': e.code}
def local_sha(p):
    return subprocess.check_output(['git','hash-object',p]).decode().strip()
# 1. PR states
for repo, num in [('Bannon',168),('western-heart',1785)]:
    pr=api(f'/repos/mhvnsnt/{repo}/pulls/{num}')
    print(f'{repo} PR #{num}: state={pr.get("state")} mergeable={pr.get("mergeable")} mergeable_state={pr.get("mergeable_state")} head={pr.get("head",{}).get("sha","")[:8]} base={pr.get("base",{}).get("ref")} additions={pr.get("additions")} deletions={pr.get("deletions")} changed_files={pr.get("changed_files")}')
# 2. Bannon sweep branch tree: verify all 29 pushed files byte-identical to local payload
b=api('/repos/mhvnsnt/Bannon/branches/muse/sweep-bannon-handoff')
t=api(f"/repos/mhvnsnt/Bannon/git/trees/{b['commit']['sha']}?recursive=1")
tm={e['path']:e['sha'] for e in t.get('tree',[]) if e['type']=='blob'}
print(f'Bannon sweep branch tree entries={len(t.get("tree",[]))} truncated={t.get("truncated")}')
import os
mapping=[('HANDOFF_OWNER_CURRENT.md','docs/handoff/HANDOFF_OWNER_CURRENT.md'),
 ('deliver_probe.cjs','tools/harness/deliver_probe.cjs'),('iframe_timing.cjs','tools/harness/iframe_timing.cjs'),('input_diag.cjs','tools/harness/input_diag.cjs'),
 ('vpw2-koc2-shared-wrestlers.md','docs/koc2/vpw2-koc2-shared-wrestlers.md'),('vpw2-koc2-side-by-side.md','docs/koc2/vpw2-koc2-side-by-side.md'),
 ('bannon-arcade-push.paths','docs/sweep/push-records/bannon-arcade-push.paths'),('bannon-arcade-push2.paths','docs/sweep/push-records/bannon-arcade-push2.paths'),
 ('bannon-retarget-plan-push.paths','docs/sweep/push-records/bannon-retarget-plan-push.paths'),
 ('bannon-arcade-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-arcade-push.muse-github-snapshot-sync.json'),
 ('bannon-canon-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-canon-push.muse-github-snapshot-sync.json'),
 ('bannon-movelib-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-movelib-push.muse-github-snapshot-sync.json'),
 ('readme-bannon-sweep.md','docs/sweep/push-records/README.md'),('readme-evidence.md','docs/evidence/probes_2026-11-20/README.md')]
for f in ['deliver_probe.json','deliver_probe.log','deliver_probe_r14.json','deliver_probe_r15.json','deliver_probe_r16.json','deliver_probe_stdout.log','exertion_b3.log','exertion_b4.log','exertion_b5.log','exertion_b6.log','exertion_b7.log','exertion_visual.log','iframe_timing.log','lift_truth.log','rope_probe_fixed_run2.log']:
    mapping.append((f,'docs/evidence/probes_2026-11-20/'+f))
ok=bad=0
for local, dest in mapping:
    ls=local_sha(os.path.join(PAY,local))
    if tm.get(dest)==ls: ok+=1
    else: print('  MISMATCH:', dest, 'local', ls[:8], 'repo', (tm.get(dest) or '?')[:8]); bad+=1
print(f'Bannon branch content check: identical={ok} mismatch={bad} (of {len(mapping)})')
# 3. western-heart sweep branch: 3 files via contents API
for local, dest in [('vpw2-english-complete-push.muse-github-snapshot-sync.json','docs/sweep/push-records/vpw2-english-complete-push.muse-github-snapshot-sync.json'),
    ('vpw2-english-complete-push-paths.txt','docs/sweep/push-records/vpw2-english-complete-push-paths.txt'),
    ('readme-wh-sweep.md','docs/sweep/push-records/README.md')]:
    r=api(f"/repos/mhvnsnt/western-heart/contents/{urllib.parse.quote(dest)}?ref=muse/sweep-vpw2-handoff")
    ls=local_sha(os.path.join(PAY,local))
    print(f"WH {dest}: {'IDENTICAL' if r.get('sha')==ls else 'MISMATCH '+str(r.get('sha'))[:8]+' vs '+ls[:8]}")
# 4. movelib deep diff: is every local move entry present in repo version?
r=api('/repos/mhvnsnt/Bannon/contents/assets/moves/bannon_move_library.json?ref=wwe2k-wireup')
repo=json.loads(base64.b64decode(r['content']).decode())
local=json.load(open(WS+'/bannon-movelib-push/assets/moves/bannon_move_library.json'))
def flatten(j):
    out={}
    def walk(prefix, v):
        if isinstance(v, dict):
            for k,val in v.items(): walk(prefix+'/'+str(k), val)
        elif isinstance(v, list):
            for i,val in enumerate(v): walk(prefix+f'[{i}]', val)
        else:
            out[prefix]=v
    walk('', j)
    return out
rf, lf = flatten(repo), flatten(local)
only_local={k:v for k,v in lf.items() if k not in rf}
diff_val={k:(lf[k],rf[k]) for k in lf if k in rf and lf[k]!=rf[k]}
print(f'movelib deep diff: local leaf values={len(lf)} repo leaf values={len(rf)} only-in-local={len(only_local)} changed-values={len(diff_val)}')
for k in list(only_local)[:10]: print('  only-local:', k, '=', repr(only_local[k])[:80])
for k in list(diff_val)[:10]: print('  changed:', k, 'local=', repr(diff_val[k][0])[:60], 'repo=', repr(diff_val[k][1])[:60])
