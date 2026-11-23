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
from collections import defaultdict
agg = defaultdict(lambda: [0, 0])
for p in wd['added'] + wd['changed']:
    parts = p.split('/')
    key = '/'.join(parts[:3]) if len(parts) > 2 else '/'.join(parts[:2])
    agg[key][0] += 1
    agg[key][1] += sizes.get(p, 0)
print(f"{'dir':55s} {'files':>6} {'MB':>9}")
for k, (n, s) in sorted(agg.items(), key=lambda x: -x[1][1]):
    print(f'{k:55s} {n:6d} {s/1048576:9.1f}')
json.dump(sizes, open('v2-sizes.json','w'))
