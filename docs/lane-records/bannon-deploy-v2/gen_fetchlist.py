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
by_path = {e['path']: e for e in t['tree'] if e['type'] == 'blob'}
wd = json.load(open('web-diff.json'))
EXCLUDE = ('assets/reference/vpw2/', 'assets/retargeted-2k26rig/')
fetch = []
skip_n, skip_b = 0, 0
for p in wd['added'] + wd['changed']:
    if p.startswith(EXCLUDE):
        skip_n += 1; skip_b += by_path[p].get('size', 0); continue
    fetch.append({'path': p, 'sha': by_path[p]['sha'], 'size': by_path[p].get('size', 0)})
tot = sum(f['size'] for f in fetch)
print(f'fetch: {len(fetch)} files, {tot/1048576:.1f} MB')
print(f'skipped: {skip_n} files, {skip_b/1048576:.1f} MB (vpw2 .obj/.vc + retargeted split parts — 0 runtime refs)')
json.dump(fetch, open('fetch-list.json','w'), indent=1)
# also record the exclusion rationale
json.dump({'excluded_prefixes': list(EXCLUDE),
           'rationale': '0 references in BANNON_v150.html and src/data/model_sources.json; .obj mentions in HTML are JS .obj props/IndexedDB, not file refs; retargeted parts are split storage the engine cannot load'},
          open('fetch-exclusions.json','w'), indent=1)
