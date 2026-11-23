import json, urllib.request, os
tok = [l.strip().split('=',1)[1] for l in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) if l.startswith('GITHUB_PERSONAL_ACCESS_TOKEN=')][0]
def api(path):
    req = urllib.request.Request('https://api.github.com' + path)
    req.add_header('Authorization', 'Bearer ' + tok)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-deploy-v2')
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read())
b = api('/repos/mhvnsnt/Bannon/branches/muse/claude-pickup-integration')
print('integration head:', b['commit']['sha'])
print('commit msg:', b['commit']['commit']['message'][:120])
pr = api('/repos/mhvnsnt/Bannon/pulls/220')
print('PR220 state:', pr['state'], 'mergeable:', pr['mergeable'], 'head:', pr['head']['sha'][:12])
d = api('/repos/mhvnsnt/Bannon/branches/muse/deploy-2026-11-20')
print('v1 deploy branch head:', d['commit']['sha'])
