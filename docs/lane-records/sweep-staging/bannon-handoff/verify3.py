import json, subprocess, urllib.request, urllib.parse, base64
WS='/home/hatch/workspace'
tok=None
for line in open(WS+'/mpersona-scaffold/.env'):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok=line.strip().split('=',1)[1].strip('"\'')
def api(path):
    req=urllib.request.Request('https://api.github.com'+path, headers={'Authorization':'Bearer '+tok,'Accept':'application/vnd.github+json'})
    try:
        return json.load(urllib.request.urlopen(req))
    except urllib.error.HTTPError as e:
        return {'_http': e.code}
def local_sha(p):
    return subprocess.check_output(['git','hash-object',p]).decode().strip()

print('--- vpw2: contents API per path (branch muse/vpw2-english-complete) ---')
paths=[p for p in open(WS+'/vpw2-english-complete-push-paths.txt','rb').read().decode().split('\x00') if p.strip()]
print('paths count:', len(paths))
ok=diff=missing=0
for p in paths:
    r=api(f'/repos/mhvnsnt/western-heart/contents/{urllib.parse.quote(p)}?ref=muse/vpw2-english-complete')
    if r.get('_http'):
        print(f'  HTTP {r["_http"]}: {p}'); missing+=1; continue
    ls=local_sha(WS+'/vpw2-english-complete-push/'+p)
    if r.get('sha')==ls: ok+=1
    else: print(f'  DIFFERS: {p} local={ls[:8]} repo={r.get("sha","?")[:8]}'); diff+=1
print(f'vpw2: identical={ok} differs={diff} missing={missing}')

print('--- movelib diff direction ---')
r=api('/repos/mhvnsnt/Bannon/contents/assets/moves/bannon_move_library.json?ref=wwe2k-wireup')
repo_json=json.loads(base64.b64decode(r['content']).decode())
local_json=json.load(open(WS+'/bannon-movelib-push/assets/moves/bannon_move_library.json'))
def count_moves(j):
    if isinstance(j, dict):
        for k in ('moves','library','entries'):
            if k in j and isinstance(j[k], (list,dict)): return len(j[k])
        return len(j)
    return len(j)
print('  repo moves:', count_moves(repo_json), ' local moves:', count_moves(local_json))
print('  repo keys:', list(repo_json.keys())[:10] if isinstance(repo_json,dict) else type(repo_json))
print('  local keys:', list(local_json.keys())[:10] if isinstance(local_json,dict) else type(local_json))
# which move ids are unique to each?
def ids(j):
    if isinstance(j,dict):
        for k in ('moves','library','entries'):
            if k in j:
                v=j[k]
                if isinstance(v,dict): return set(v.keys())
                if isinstance(v,list): return set(str(x.get('id',x.get('name','?'))) for x in v if isinstance(x,dict))
        return set(j.keys())
    return set()
ri, li = ids(repo_json), ids(local_json)
print('  only-in-repo:', len(ri-li), sorted(list(ri-li))[:10])
print('  only-in-local:', len(li-ri), sorted(list(li-ri))[:10])
import os
print('  local mtime:', subprocess.check_output(['stat','-c','%y',WS+'/bannon-movelib-push/assets/moves/bannon_move_library.json']).decode().strip())
c=api('/repos/mhvnsnt/Bannon/commits?path=assets/moves/bannon_move_library.json&sha=wwe2k-wireup&per_page=3')
for cc in c[:3]:
    print('  repo commit:', cc['sha'][:8], cc['commit']['committer']['date'], cc['commit']['message'][:80].replace('\n',' '))

print('--- HANDOFF_OWNER_CURRENT hunt ---')
s=api('/search/code?q='+urllib.parse.quote('HANDOFF_OWNER_CURRENT repo:mhvnsnt/Bannon'))
print('  code search total:', s.get('total_count'), [i['path'] for i in s.get('items',[])])
bs=api('/repos/mhvnsnt/Bannon/branches?per_page=100')
names=[b['name'] for b in bs]
print('  branches:', len(names))
print('  grokbot-ish branches:', [n for n in names if 'grok' in n.lower() or 'survey' in n.lower() or 'owner' in n.lower()])
