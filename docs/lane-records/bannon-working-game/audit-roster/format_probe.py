#!/usr/bin/env python3
"""Determine exact dump params to reproduce each current file byte-identically."""
import json
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"

def trial(path, **kw):
    raw = open(path, 'rb').read()
    d = json.loads(raw)
    out = json.dumps(d, **kw).encode('utf-8')
    cands = {'plain': out, 'plain+nl': out + b'\n'}
    for name, b in cands.items():
        if b == raw:
            return name
    return None

tests = [
    ('current_model_sources.json', [dict(indent=2, sort_keys=True, ensure_ascii=False),
                                    dict(indent=2, sort_keys=True, ensure_ascii=True),
                                    dict(indent=2, ensure_ascii=False)]),
    ('current_roster.json', [dict(indent=2, ensure_ascii=False),
                             dict(indent=2, ensure_ascii=True)]),
    ('current_moveset_2k26_index.json', [dict(indent=1, ensure_ascii=False),
                                         dict(indent=1, ensure_ascii=True)]),
    ('current_moveset_priority.json', [dict(indent=1, ensure_ascii=False),
                                       dict(indent=1, ensure_ascii=True)]),
    ('current_roster_movesets.json', [dict(separators=(',', ':'), ensure_ascii=False),
                                      dict(separators=(',', ':'), ensure_ascii=True)]),
]
for f, params in tests:
    hit = None
    for kw in params:
        r = trial(WD + f, **kw)
        if r:
            hit = (kw, r)
            break
    print(f, '->', hit if hit else 'NO MATCH')
    raw = open(WD + f, 'rb').read()
    print('   tail:', repr(raw[-20:]), 'non-ascii bytes:', sum(1 for b in raw if b > 127))
