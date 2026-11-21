import json, subprocess, urllib.request
WS='/home/hatch/workspace'
tok=None
for line in open(WS+'/mpersona-scaffold/.env'):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok=line.strip().split('=',1)[1].strip('"\'')
def api(path):
    req=urllib.request.Request('https://api.github.com'+path, headers={'Authorization':'Bearer '+tok,'Accept':'application/vnd.github+json'})
    return json.load(urllib.request.urlopen(req))
def tree(repo, branch):
    b=api(f'/repos/mhvnsnt/{repo}/branches/{branch}')
    sha=b['commit']['sha']
    t=api(f'/repos/mhvnsnt/{repo}/git/trees/{sha}?recursive=1')
    print(f'{repo}@{branch} head={sha[:12]} entries={len(t.get("tree",[]))} truncated={t.get("truncated")}')
    return {e['path']: e['sha'] for e in t.get('tree',[]) if e['type']=='blob'}
def local_sha(p):
    return subprocess.check_output(['git','hash-object',p]).decode().strip()
def cmp(label, treemap, pairs):
    ok=diff=missing=0
    for lp, rp in pairs:
        ls=local_sha(WS+'/'+lp)
        rs=treemap.get(rp)
        if rs is None: print(f'  MISSING: {rp}'); missing+=1
        elif rs==ls: ok+=1
        else: print(f'  DIFFERS: {rp} local={ls[:8]} repo={rs[:8]}'); diff+=1
    print(f'{label}: identical={ok} differs={diff} missing={missing}')

tw=json.load(open('/tmp/sweep-bannon-handoff/tree-bannon-web-upgrade.json'))
print('--- grokbot-survey vs web-upgrade ---')
cmp('grokbot', tw, [
 ('grokbot-survey/CHARACTER_IMPORT_LOG.md','assets/characters/CHARACTER_IMPORT_LOG.md'),
 ('grokbot-survey/MUSE_AGENT_HANDOFF.md','MUSE_AGENT_HANDOFF.md'),
 ('grokbot-survey/NEW_ROSTER_CANDIDATES.md','docs/canon/NEW_ROSTER_CANDIDATES.md'),
])
print('--- retarget-plan vs web-upgrade ---')
cmp('retarget', tw, [
 ('bannon-retarget-plan-push/docs/AKI-RETARGET-PLAN.md','docs/AKI-RETARGET-PLAN.md'),
 ('bannon-retarget-plan-push/docs/TOKI2-SEMANTICS.md','docs/TOKI2-SEMANTICS.md'),
])
print('--- main tree: HANDOFF_OWNER_CURRENT + canon ---')
tm = tree('Bannon','main')
hits=[p for p in tm if 'HANDOFF_OWNER_CURRENT' in p or 'GROKBOT' in p.upper() or 'grokbot' in p.lower()]
print('  main search HANDOFF_OWNER_CURRENT/grokbot:', hits if hits else 'NONE')
cmp('canon', tm, [('bannon-canon-push/canon/godwithin/numbered_roster.md','canon/godwithin/numbered_roster.md')])
print('--- arcade branch ---')
ta = tree('Bannon','muse/wrestling-arcade')
import json as j
d=j.load(open(WS+'/bannon-arcade-push.muse-github-snapshot-sync.json'))
paths=set()
for e in d: paths.update(e['paths'])
cmp('arcade', ta, [('bannon-arcade-push/'+p, p) for p in sorted(paths)])
print('--- movelib branch ---')
tmv = tree('Bannon','wwe2k-wireup')
cmp('movelib', tmv, [('bannon-movelib-push/assets/moves/bannon_move_library.json','assets/moves/bannon_move_library.json')])
print('--- western-heart vpw2 branch ---')
tv = tree('western-heart','muse/vpw2-english-complete')
paths=[p for p in open(WS+'/vpw2-english-complete-push-paths.txt').read().replace('\r','\n').split('\n') if p.strip()]
print('  paths-txt count:', len(paths))
import os
missing_local=[p for p in paths if not os.path.exists(WS+'/vpw2-english-complete-push/'+p)]
print('  paths missing in local source dir:', missing_local if missing_local else 'NONE')
cmp('vpw2', tv, [('vpw2-english-complete-push/'+p, p) for p in paths if os.path.exists(WS+'/vpw2-english-complete-push/'+p)])
# extra files in local vpw2 dir not in paths list?
local_files=[]
for root,dirs,files in os.walk(WS+'/vpw2-english-complete-push'):
    for f in files:
        local_files.append(os.path.relpath(os.path.join(root,f), WS+'/vpw2-english-complete-push'))
extra=[f for f in local_files if f not in paths]
print('  local vpw2 files not in paths list:', extra if extra else 'NONE', f'(total local {len(local_files)})')
