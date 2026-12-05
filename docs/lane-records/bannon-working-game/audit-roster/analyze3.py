#!/usr/bin/env python3
"""Checks: numbered-char shape, canon roster coverage, ref GLB paths, 2K26 moveset files."""
import json, re
from collections import Counter
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))

# numbered characters: what field holds the number?
num = [c for c in ms['characters'] if c['status'] == 'numbered']
print('numbered chars in ms:', len(num))
for c in num[:3]:
    print(json.dumps(c, indent=1)[:1200])
print('statuses:', Counter(c['status'] for c in ms['characters']))
# candidate example (full) — the template for new entries
cand = [c for c in ms['characters'] if c['status'] == 'candidate'][0]
print('CANDIDATE TEMPLATE:', json.dumps(cand, indent=1))
