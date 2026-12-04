import json, glob, os

# Re-extract Play_ rows from ALL decoded DCS files (features + orion), with f3 resolution.
def walk(node, path, out):
    if isinstance(node, dict):
        for k, v in node.items():
            if isinstance(v, str) and v.startswith('Play_'):
                out.append((path + '/' + k, v, node))
            else:
                walk(v, path + '/' + str(k), out)
    elif isinstance(node, list):
        for i, v in enumerate(node):
            walk(v, path + '/' + str(i), out)

def get_f3(node):
    # f3 is the u32 SDB id in the DCS node; look for sibling f3-like fields
    for k, v in node.items():
        if k == 'f3':
            if isinstance(v, dict):
                val = v.get('value')
                if isinstance(val, dict) and 'u32' in val: return val['u32']
                if isinstance(val, int): return val
            elif isinstance(v, int):
                return v
    return None

def get_hex(node, k):
    v = node.get(k)
    if isinstance(v, dict):
        val = v.get('value')
        if isinstance(val, dict) and 'hex' in val: return val['hex']
    return None

def get_int(node, k):
    v = node.get(k)
    if isinstance(v, dict):
        val = v.get('value')
        if isinstance(val, dict) and 'u32' in val: return val['u32']
        if isinstance(val, int): return val
    elif isinstance(v, int):
        return v
    return None

files = sorted(glob.glob('/home/hatch/workspace/bannon-decrypted/island-jsfb/decoded/**/*DCS*.jsfb.json', recursive=True))
print('DCS files on disk:', len(files))
rows = []
files_with_rows = 0
for fp in files:
    d = json.load(open(fp))
    out = []
    walk(d, '', out)
    if out:
        files_with_rows += 1
    for path, s, node in out:
        rows.append({
            'file': os.path.basename(fp),
            'play': s,
            'f3': get_f3(node),
            'speaker': get_int(node, 'speaker') if 'speaker' in node else get_int(node, 'f1'),
            'f0f2': get_hex(node, 'f0f2'),
            'f0f3': get_hex(node, 'f0f3'),
            'f0f10': get_hex(node, 'f0f10'),
            'rec_f0': get_int(node, 'f0'),
        })
print('files with Play_ rows:', files_with_rows)
print('total Play_ rows:', len(rows))
old = json.load(open('dcs_play_rows.json'))
print('previous extraction:', len(old))
# compare: which (file, play) pairs are new?
old_keys = set((r['file'], r['play']) for r in old)
new_keys = set((r['file'], r['play']) for r in rows)
print('new pairs vs old:', len(new_keys - old_keys))
print('old pairs missing now:', len(old_keys - new_keys))
for k in sorted(new_keys - old_keys)[:20]:
    print('  NEW:', k)
json.dump(rows, open('dcs_play_rows_all.json', 'w'))
