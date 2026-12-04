import os, sys, json, urllib.request, base64
# PAT from the scaffold .env (same precedent as the community-cracked-rule lane)
tok = None
for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok = line.strip().split('=',1)[1].strip().strip('"').strip("'")
        break
assert tok, "no PAT in .env"
H = {'Authorization': 'Bearer '+tok, 'Accept': 'application/vnd.github+json', 'User-Agent': 'bannon-v2-playtest'}
BRANCH = 'muse/claude-pickup-integration'
def get(path, out):
    url = 'https://api.github.com/repos/mhvnsnt/Bannon/contents/'+path+'?ref='+BRANCH
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=120) as r:
        d = json.load(r)
    raw = base64.b64decode(d['content'])
    open(out,'wb').write(raw)
    print(out, len(raw), 'sha', d['sha'][:12])
get('BANNON_v150.html', 'repo_BANNON_v150.html')
get('BANNON_v150.src.html', 'repo_BANNON_v150.src.html')
get('index.html', 'repo_index.html')
