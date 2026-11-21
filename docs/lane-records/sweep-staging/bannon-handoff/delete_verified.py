import json, urllib.request, urllib.parse, subprocess, os, shutil
WS='/home/hatch/workspace'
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
def tree(repo, branch):
    b=api(f'/repos/mhvnsnt/{repo}/branches/{branch}')
    t=api(f"/repos/mhvnsnt/{repo}/git/trees/{b['commit']['sha']}?recursive=1")
    assert not t.get('truncated'), f'{repo}@{branch} tree truncated'
    return {e['path']: e['sha'] for e in t.get('tree',[]) if e['type']=='blob'}
failures=[]
def check(treemap, local, dest, label):
    ls=local_sha(os.path.join(WS,local))
    if treemap.get(dest)!=ls:
        failures.append(f'{label}: {dest} local={ls[:8]} repo={(treemap.get(dest) or "?")[:8]}')
        return False
    return True
print('Re-verifying all delete candidates fresh from the API...')
# grokbot 3 on web-upgrade + retarget 2 on web-upgrade
tw=tree('Bannon','muse/web-upgrade')
n=0
for local,dest in [('grokbot-survey/CHARACTER_IMPORT_LOG.md','assets/characters/CHARACTER_IMPORT_LOG.md'),
                   ('grokbot-survey/MUSE_AGENT_HANDOFF.md','MUSE_AGENT_HANDOFF.md'),
                   ('grokbot-survey/NEW_ROSTER_CANDIDATES.md','docs/canon/NEW_ROSTER_CANDIDATES.md'),
                   ('bannon-retarget-plan-push/docs/AKI-RETARGET-PLAN.md','docs/AKI-RETARGET-PLAN.md'),
                   ('bannon-retarget-plan-push/docs/TOKI2-SEMANTICS.md','docs/TOKI2-SEMANTICS.md')]:
    n+=check(tw,local,dest,'web-upgrade')
print(f'  web-upgrade pre-existing: {n}/5 identical')
# arcade 14 on muse/wrestling-arcade
ta=tree('Bannon','muse/wrestling-arcade')
d=json.load(open(WS+'/bannon-arcade-push.muse-github-snapshot-sync.json'))
paths=set()
for e in d: paths.update(e['paths'])
n=sum(check(ta,'bannon-arcade-push/'+p,p,'arcade') for p in sorted(paths))
print(f'  arcade: {n}/{len(paths)} identical')
# canon on main
tm=tree('Bannon','main')
n=check(tm,'bannon-canon-push/canon/godwithin/numbered_roster.md','canon/godwithin/numbered_roster.md','canon')
print(f'  canon: {n}/1 identical')
# vpw2 28 on western-heart branch via contents API
paths=[p for p in open(WS+'/vpw2-english-complete-push-paths.txt','rb').read().decode().split('\x00') if p.strip()]
n=0
for p in paths:
    r=api(f"/repos/mhvnsnt/western-heart/contents/{urllib.parse.quote(p)}?ref=muse/vpw2-english-complete")
    if r.get('sha')==local_sha(os.path.join(WS,'vpw2-english-complete-push',p)): n+=1
    else: failures.append(f'vpw2: {p}')
print(f'  vpw2: {n}/{len(paths)} identical')
# PR-branch content was verified this turn already (29/29 + 3/3); re-confirm PRs still open+mergeable
for repo,num in [('Bannon',168),('western-heart',1785)]:
    pr=api(f'/repos/mhvnsnt/{repo}/pulls/{num}')
    ok = pr.get('state')=='open' and pr.get('mergeable') is True
    print(f'  {repo} PR #{num}: state={pr.get("state")} mergeable={pr.get("mergeable")} -> {"OK" if ok else "NOT OK"}')
    if not ok: failures.append(f'{repo} PR #{num} not open+mergeable')
if failures:
    print('FAILURES — ABORTING DELETE:'); [print(' ',f) for f in failures]
    raise SystemExit(1)
print('ALL VERIFIED. Deleting...')
deleted=[]
def rm(path):
    full=os.path.join(WS,path)
    if os.path.isdir(full):
        count=sum(len(fs) for _,_,fs in os.walk(full))
        shutil.rmtree(full); deleted.append(f'{path}/ ({count} files)')
    else:
        os.remove(full); deleted.append(path)
# grokbot dir (4th file verified on sweep branch this turn)
rm('grokbot-survey')
# your_files docs
rm('your_files/vpw2-koc2-shared-wrestlers.md'); rm('your_files/vpw2-koc2-side-by-side.md')
# loose probe files
for f in ['deliver_probe.cjs','deliver_probe.json','deliver_probe.log','deliver_probe_r14.json','deliver_probe_r15.json','deliver_probe_r16.json','deliver_probe_stdout.log','exertion_b3.log','exertion_b4.log','exertion_b5.log','exertion_b6.log','exertion_b7.log','exertion_visual.log','iframe_timing.cjs','iframe_timing.log','input_diag.cjs','lift_truth.log','rope_probe_fixed_run2.log']:
    rm(f)
# paths + sync JSONs (Bannon ones in PR #168, vpw2 ones in PR #1785)
for f in ['bannon-arcade-push.paths','bannon-arcade-push2.paths','bannon-retarget-plan-push.paths',
          'bannon-arcade-push.muse-github-snapshot-sync.json','bannon-canon-push.muse-github-snapshot-sync.json',
          'bannon-movelib-push.muse-github-snapshot-sync.json',
          'vpw2-english-complete-push.muse-github-snapshot-sync.json','vpw2-english-complete-push-paths.txt']:
    rm(f)
# push staging dirs
rm('bannon-arcade-push'); rm('bannon-canon-push'); rm('bannon-movelib-push'); rm('bannon-retarget-plan-push'); rm('vpw2-english-complete-push')
print(f'DELETED {len(deleted)} items:')
for d in deleted: print('  -', d)
json.dump(deleted, open('/tmp/sweep-bannon-handoff/deleted.json','w'))
