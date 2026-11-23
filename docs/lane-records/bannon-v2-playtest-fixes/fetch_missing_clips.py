import os, json, urllib.request
tok = None
for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok = line.strip().split('=',1)[1].strip().strip('"').strip("'")
        break
H = {'Authorization': 'Bearer '+tok, 'User-Agent': 'bannon-v2-playtest'}
BRANCH = 'muse/claude-pickup-integration'
missing = json.load(open('clips_only_on_branch.json'))
for n in missing:
    url = 'https://raw.githubusercontent.com/mhvnsnt/Bannon/%s/assets/moves/clips/%s' % (BRANCH, n)
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=120) as r:
        data = r.read()
    open('clips/'+n, 'wb').write(data)
    print(n, len(data))
print("fetched", len(missing))
