import os, json, hashlib, urllib.request
tok = None
for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok = line.strip().split('=',1)[1].strip().strip('"').strip("'")
        break
H = {'Authorization': 'Bearer '+tok, 'Accept': 'application/vnd.github+json', 'User-Agent': 'bannon-v2-playtest'}
BRANCH = 'muse/claude-pickup-integration'
def git_blob_sha(path):
    data = open(path,'rb').read()
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest(), len(data)
def api_sha(path):
    url = 'https://api.github.com/repos/mhvnsnt/Bannon/contents/'+path+'?ref='+BRANCH
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=60) as r:
        d = json.load(r)
    return d['sha'], d['size']
# core.json: clone vs integration branch
c_sha, c_size = git_blob_sha(os.path.expanduser('~/workspace/bannon-upgrade/assets/moves/clips/core.json'))
a_sha, a_size = api_sha('assets/moves/clips/core.json')
print("core.json clone:", c_sha[:12], c_size, "| branch:", a_sha[:12], a_size, "| MATCH" if c_sha==a_sha else "| DIFFER")
# sample 6 clips
import random
clone_dir = os.path.expanduser('~/workspace/bannon-upgrade/assets/moves/clips/')
names = sorted(f for f in os.listdir(clone_dir) if f.endswith('.json') and f != 'core.json')
random.seed(7)
for n in random.sample(names, 6):
    l_sha, l_size = git_blob_sha(clone_dir+n)
    try:
        r_sha, r_size = api_sha('assets/moves/clips/'+n)
        print(n, "MATCH" if l_sha==r_sha else "DIFFER", l_size, r_size)
    except Exception as e:
        print(n, "API error", e)
# manifest coverage: live manifest names vs clone files
man = json.load(urllib.request.urlopen('http://132.145.194.139/bannon-v2/assets/moves/clips_available.json', timeout=60))
have = set(names) | {'core.json'}
listed = set(man.get('names', [])) | set(man.get('keys', []))
print("manifest entries:", len(listed), "| clone .json files:", len(have))
missing = [n for n in listed if (n+'.json') not in have and (n.upper().replace('-','_')+'.json') not in have]
print("manifest names with NO clone file:", len(missing), missing[:10])
print("clone files total:", len(os.listdir(clone_dir)))
