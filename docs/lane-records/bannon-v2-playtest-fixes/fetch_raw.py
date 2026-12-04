import os, urllib.request
tok = None
for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok = line.strip().split('=',1)[1].strip().strip('"').strip("'")
        break
assert tok
H = {'Authorization': 'Bearer '+tok, 'User-Agent': 'bannon-v2-playtest'}
BRANCH = 'muse/claude-pickup-integration'
for path, out in [('BANNON_v150.html','repo_BANNON_v150.html'),
                  ('BANNON_v150.src.html','repo_BANNON_v150.src.html'),
                  ('index.html','repo_index.html')]:
    url = 'https://raw.githubusercontent.com/mhvnsnt/Bannon/%s/%s' % (BRANCH, path)
    req = urllib.request.Request(url, headers=H)
    with urllib.request.urlopen(req, timeout=180) as r:
        data = r.read()
    open(out,'wb').write(data)
    print(out, len(data))
