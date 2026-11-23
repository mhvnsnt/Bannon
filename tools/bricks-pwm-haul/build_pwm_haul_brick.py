#!/usr/bin/env python3
"""Build BANNON_PWM_HAUL.html from the template + pwm_haul_registry.json.
Re-run after any registry change; never hand-edit embedded counts."""
import json, os
HERE = os.path.dirname(os.path.abspath(__file__))
reg = json.load(open(os.path.join(HERE, 'pwm_haul_registry.json')))
tpl = open(os.path.join(HERE, 'BANNON_PWM_HAUL.template.html')).read()
assert tpl.count('/*__REGISTRY_JSON__*/') == 1
out = tpl.replace('/*__REGISTRY_JSON__*/', json.dumps(reg, separators=(',', ':')))
open(os.path.join(HERE, 'BANNON_PWM_HAUL.html'), 'w').write(out)
print('wrote BANNON_PWM_HAUL.html', len(out), 'bytes; registry arenas',
      len(reg['arenas']), 'weapons', len(reg['weapons']), 'clips', reg['clips']['uniqueTotal'])
