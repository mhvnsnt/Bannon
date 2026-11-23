#!/usr/bin/env python3
"""Re-verify the re-merged deploy HTML (bricks + WE additions + structure)."""
import re, sys

CHECKS = {
    'LOAD_GATE': 'LOAD_GATE',
    'PLAYABILITY': 'PLAYABILITY',
    'GAMEFEEL': 'GAMEFEEL',
    'CLIP AUTHORITY': 'CLIP AUTHORITY',
    'variants Chokeslam 2': 'Chokeslam 2',
    'easy-moves': 'easymoves',
    'coverage ATLAS_VANCE': 'ATLAS_VANCE',
    'ROPEFIX': 'ROPEFIX',
    'LIFTPHYS': 'LIFTPHYS',
    'EXERT7': 'EXERT7',
    'BANNON_2K26_UI': 'BANNON_2K26_UI',
    'CROWD_2K': 'CROWD_2K',
    'SCALE_2K': 'SCALE_2K',
    'UI_THEMES': 'UI_THEMES',
    'MENU_LAYOUTS': 'MENU_LAYOUTS',
    'WE theme v1.8.0': '1.8.0',
}
ok = True
for fn in ['BANNON_v150.html', 'BANNON_v150.src.html']:
    d = open(fn, 'rb').read().decode('utf-8', errors='replace')
    print(f'=== {fn} ({len(d)} chars) ===')
    for name, pat in CHECKS.items():
        n = d.count(pat)
        flag = 'OK' if n > 0 else 'MISSING!'
        if n == 0:
            ok = False
        print(f'  {flag} {name}: {n}')
    nconf = d.count('<<<<<<<')
    print(f'  {"OK" if nconf == 0 else "FAIL!"} conflict markers: {nconf}')
    if nconf:
        ok = False
    print('  SkeletonUtils mentions:', d.count('SkeletonUtils'))
    print('  MODEL_SOURCES assignment:', len(re.findall(r'BANNON_MODEL_SOURCES\s*=', d)))
    print('  CHAR_TARGET_HEIGHT real:', len(re.findall(r'CHAR_TARGET_HEIGHT\s*=\s*\{', d)))
    ti = d.find('UI_THEMES')
    li = d.find('MENU_LAYOUTS')
    print('  layouts-after-themes:', 'OK' if 0 < ti < li else f'CHECK (themes@{ti} layouts@{li})')
    print('  </script> count:', d.count('</script>'))
    # WE theme: the 8th theme key 'we' in the themes table
    m = re.findall(r"""['"]we['"]\s*:""", d)
    print("  'we' theme key occurrences:", len(m))
    # WE layout key
    m2 = re.findall(r'we180|WE_V180|wrestling-empire-v180', d, re.I)
    print('  WE v1.8.0 layout refs:', len(m2))
print('ALL BRICKS PRESENT' if ok else 'BRICK CHECK FAILED')
sys.exit(0 if ok else 1)
