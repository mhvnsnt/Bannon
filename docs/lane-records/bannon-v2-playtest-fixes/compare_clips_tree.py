import os, json, urllib.request
tok = None
for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok = line.strip().split('=',1)[1].strip().strip('"').strip("'")
        break
H = {'Authorization': 'Bearer '+tok, 'Accept': 'application/vnd.github+json', 'User-Agent': 'bannon-v2-playtest'}
BRANCH = 'muse/claude-pickup-integration'
def api(url):
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)
# resolve branch -> tree, then walk to assets/moves/clips
ref = api('https://api.github.com/repos/mhvnsnt/Bannon/git/ref/heads/'+BRANCH)
commit = api(ref['object']['url'])
tree = api(commit['tree']['url'])
def find(tree_url, name):
    t = api(tree_url)
    for e in t['tree']:
        if e['path'] == name:
            return e
    return None
assets = find(commit['tree']['url'], 'assets')
moves = find(assets['url'], 'moves')
clips = find(moves['url'], 'clips')
ct = api(clips['url'])
branch_files = sorted(e['path'] for e in ct['tree'] if e['type'] == 'blob')
clone_dir = os.path.expanduser('~/workspace/bannon-upgrade/assets/moves/clips/')
clone_files = sorted(os.listdir(clone_dir))
print("branch clips files:", len(branch_files), "| clone files:", len(clone_files))
only_branch = [f for f in branch_files if f not in clone_files]
only_clone = [f for f in clone_files if f not in branch_files]
print("only on branch:", len(only_branch), only_branch[:20])
print("only in clone:", len(only_clone), only_clone[:20])
print("branch non-json:", [f for f in branch_files if not f.endswith('.json')][:10])
# total size of branch clips
print("branch total bytes:", sum(e['size'] for e in ct['tree'] if e['type']=='blob'))
json.dump(only_branch, open('clips_only_on_branch.json','w'))
