#!/usr/bin/env python3
"""Parse Cpp2IL ISIL dump -> method address map (JSON).
Usage: isil_map.py <IsilDump/Assembly-CSharp dir> <out.json>
Emits: {TypeName: {method_signature: {"start": int, "end": int, "n_insn": int}}}
"""
import os, re, sys, json

def parse_file(path):
    methods = {}
    cur = None
    with open(path, errors='replace') as f:
        for line in f:
            m = re.match(r'^Method: (.+)$', line)
            if m:
                cur = {'sig': m.group(1).strip(), 'start': None, 'end': None, 'n': 0}
                methods[cur['sig']] = cur
                continue
            m = re.match(r'^\t(0x[0-9A-Fa-f]+)\s', line)
            if m and cur is not None:
                addr = int(m.group(1), 16)
                if cur['start'] is None:
                    cur['start'] = addr
                cur['end'] = addr
                cur['n'] += 1
    return {k: v for k, v in methods.items() if v['start'] is not None}

base = sys.argv[1]
out = {}
for fn in os.listdir(base):
    if not fn.endswith('.txt'):
        continue
    tname = fn[:-4]
    out[tname] = parse_file(os.path.join(base, fn))
with open(sys.argv[2], 'w') as f:
    json.dump(out, f, indent=1)
print(f"types: {len(out)}, methods total: {sum(len(v) for v in out.values())}")
