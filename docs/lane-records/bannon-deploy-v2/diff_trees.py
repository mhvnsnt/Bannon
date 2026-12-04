import json, urllib.request, os
tok = [l.strip().split('=',1)[1] for l in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
def api(path):
    req = urllib.request.Request('https://api.github.com' + path)
    req.add_header('Authorization', 'Bearer ' + tok)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-v2')
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read())
def tree(ref):
    t = api(f'/repos/mhvnsnt/Bannon/git/trees/{ref}?recursive=1')
    print(ref, 'blobs:', len(t['tree']), 'truncated:', t.get('truncated'))
    return {e['path']: e['sha'] for e in t['tree'] if e['type'] == 'blob'}
v1 = tree('muse/deploy-2026-11-20')
v2 = tree('muse/claude-pickup-integration')
added = sorted(p for p in v2 if p not in v1)
changed = sorted(p for p in v2 if p in v1 and v2[p] != v1[p])
removed = sorted(p for p in v1 if p not in v2)
print(f'added: {len(added)}  changed: {len(changed)}  removed: {len(removed)}')
json.dump({'added': added, 'changed': changed, 'removed': removed}, open('tree-diff.json','w'), indent=1)
# web-relevant filter: what the live site serves
def webrel(p):
    if p in ('BANNON_v150.html','BANNON_v150.src.html','roster.json','index.html','manifest.json'):
        return True
    return p.startswith(('assets/','src/'))
wa = [p for p in added if webrel(p)]
wc = [p for p in changed if webrel(p)]
wr = [p for p in removed if webrel(p)]
print(f'web-relevant added: {len(wa)}  changed: {len(wc)}  removed: {len(wr)}')
json.dump({'added': wa, 'changed': wc, 'removed': wr}, open('web-diff.json','w'), indent=1)
for p in wa[:80]: print('  A', p)
for p in wc[:80]: print('  M', p)
for p in wr[:40]: print('  D', p)
