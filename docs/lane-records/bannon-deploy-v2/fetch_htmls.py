import json, urllib.request, os, subprocess
tok = [l.strip().split('=',1)[1] for l in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
BRANCH = 'muse/claude-pickup-integration'
def api(path, raw=False):
    req = urllib.request.Request('https://api.github.com' + path)
    req.add_header('Authorization', 'Bearer ' + tok)
    req.add_header('Accept', 'application/vnd.github.raw' if raw else 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-v2')
    with urllib.request.urlopen(req) as r:
        return r.read()
t = json.loads(api(f'/repos/mhvnsnt/Bannon/git/trees/{BRANCH}?recursive=1'))
by_path = {e['path']: e['sha'] for e in t['tree'] if e['type'] == 'blob'}
os.makedirs('payload', exist_ok=True)
# HTMLs + contract scripts + modules + changed files
want = ['BANNON_v150.html', 'BANNON_v150.src.html', 'scripts/build_web.cjs', 'scripts/reconcile_src_dist.cjs',
        'roster.json', 'src/data/model_sources.json', 'src/data/roster.json']
mods = [p for p in by_path if p.startswith('src/modules/')]
print('modules:', mods)
want += mods
for p in want:
    sha = by_path.get(p)
    if not sha:
        print('  NOT IN TREE:', p); continue
    data = api(f'/repos/mhvnsnt/Bannon/git/blobs/{sha}', raw=True)
    dest = os.path.join('payload', p)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    open(dest, 'wb').write(data)
    got = subprocess.run(['git', 'hash-object', dest], capture_output=True, text=True).stdout.strip()
    print(f'  {p}: {len(data)} B  sha-ok={got==sha}')
