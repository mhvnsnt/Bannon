#!/usr/bin/env python3
"""GLB joint counts (rig check) for the 34 audited defaults + Sting's 7 library GLBs.
Fetches only the JSON chunk via HTTP Range on raw.githubusercontent.com.
Reads branch SHAs + default URLs from parsed/audit.json and parsed/branches.json.
Writes parsed/glb_joints.json."""
import json, os, struct, sys, time
import urllib.request

SHAS = {
    'pr198': '5a4c89fe', 'pr215': '4e0a5ff6', 'pr216': '8aab82c9',
    'pr221': '1f72319f', 'pr222': '6de75a66',
}
TOKEN = os.environ.get('GITHUB_PERSONAL_ACCESS_TOKEN', '')
BASE = 'https://raw.githubusercontent.com/mhvnsnt/Bannon/{sha}/{path}'

def fetch_range(url, start, end):
    req = urllib.request.Request(url, headers={
        'Range': f'bytes={start}-{end}',
        'Authorization': f'token {TOKEN}',
        'User-Agent': 'roster-completeness-audit',
    })
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()

def glb_joints(branch, path):
    """Return (joints, skins, nodes, err)."""
    url = BASE.format(sha=SHAS[branch], path=path)
    try:
        head = fetch_range(url, 0, 19)
    except Exception as e:
        return None, None, None, f'header fetch: {e}'
    if len(head) < 20 or head[0:4] != b'glTF':
        return None, None, None, f'not glTF (first bytes {head[:8]!r})'
    json_len = struct.unpack('<I', head[12:16])[0]
    ctype = head[16:20]
    if ctype != b'JSON':
        return None, None, None, f'chunk0 type {ctype!r}'
    try:
        raw = fetch_range(url, 20, 20 + json_len - 1)
    except Exception as e:
        return None, None, None, f'json fetch ({json_len}B): {e}'
    try:
        doc = json.loads(raw.decode('utf-8'))
    except Exception as e:
        return None, None, None, f'json parse: {e}'
    skins = doc.get('skins', [])
    joints = sum(len(s.get('joints', [])) for s in skins)
    return joints, len(skins), len(doc.get('nodes', [])), None

def main():
    audit = json.load(open('parsed/audit.json'))
    branches = json.load(open('parsed/branches.json'))
    out = {}
    # 34 defaults (each character audited in its own wave branch); audit.json is keyed by char
    for key, ch in audit.items():
        br = ch['branch']
        url = ch.get('defaults_url')
        if not url:
            out[key] = {'branch': br, 'url': None, 'joints': None, 'err': 'no defaults row'}
            print(f'{key:22s} {br:6s} NO DEFAULTS ROW', flush=True)
            continue
        j, s, n, err = glb_joints(br, url)
        out[key] = {'branch': br, 'url': url, 'joints': j, 'skins': s, 'nodes': n, 'err': err}
        print(f'{key:22s} {br:6s} joints={j} skins={s} nodes={n} err={err}', flush=True)
        time.sleep(0.3)
    # Sting's 7 library GLBs (expect 0 joints — static)
    sting_lib = [e for e in branches['pr222']['dist']['library'] if e.get('charKey') == 'STING' and e.get('url')]
    for e in sting_lib:
        j, s, n, err = glb_joints('pr222', e['url'])
        k = 'STING:' + e['url'].split('/')[-1]
        out[k] = {'branch': 'pr222', 'url': e['url'], 'joints': j, 'skins': s, 'nodes': n, 'err': err}
        print(f'{k:22s} pr222  joints={j} skins={s} nodes={n} err={err}', flush=True)
        time.sleep(0.3)
    json.dump(out, open('parsed/glb_joints.json', 'w'), indent=1)
    print('DONE — wrote parsed/glb_joints.json')

if __name__ == '__main__':
    main()
