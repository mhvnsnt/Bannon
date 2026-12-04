import json, urllib.request, os
tok = [l.strip().split('=',1)[1] for l in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
def api(path):
    req = urllib.request.Request('https://api.github.com' + path)
    req.add_header('Authorization', 'Bearer ' + tok)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-v2')
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read())
t = api('/repos/mhvnsnt/Bannon/git/trees/muse/claude-pickup-integration?recursive=1')
sizes = {e['path']: e.get('size', 0) for e in t['tree'] if e['type'] == 'blob'}
wd = json.load(open('web-diff.json'))
tot = 0
bydir = {}
big = []
for p in wd['added'] + wd['changed']:
    s = sizes.get(p, 0)
    tot += s
    d = p.split('/')[0] + '/' + (p.split('/')[1] if '/' in p[1:] else '')
    top = p.split('/')[0]
    bydir[top] = bydir.get(top, 0) + s
    if s > 5_000_000: big.append((s, p))
print(f'web-diff total: {tot/1048576:.1f} MB across {len(wd["added"])+len(wd["changed"])} files')
print('by top dir:', {k: f'{v/1048576:.1f}MB' for k, v in sorted(bydir.items(), key=lambda x: -x[1])})
print(f'files >5MB: {len(big)}')
for s, p in sorted(big, reverse=True)[:40]: print(f'  {s/1048576:8.1f} MB  {p}')
# count by extension
from collections import Counter
c = Counter()
for p in wd['added'] + wd['changed']:
    c[p.rsplit('.',1)[-1].lower() if '.' in p else 'noext'] += 1
print('by ext:', dict(c.most_common(15)))
