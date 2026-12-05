#!/usr/bin/env python3
"""Extract every fighter key the engine knows (MOVESET_DB literals + _addChar
+ CHAR_META literal + brick-registered ms keys) from the current src.html."""
import json, re
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
t = open(WD + 'current_BANNON_v150.src.html', encoding='utf-8', errors='replace').read()
keys = {}
# 1. MOVESET_DB literal
m = re.search(r"const MOVESET_DB = \{(.*?)\n\};", t, re.S)
for k in re.findall(r"^  ([A-Z0-9_]+):", m.group(1), re.M):
    keys.setdefault(k, []).append('moveset_db_literal')
# 2. Object.assign(MOVESET_DB, {...}) blocks
for m in re.finditer(r"Object\.assign\(MOVESET_DB, \{(.*?)\n\}\);", t, re.S):
    for k in re.findall(r"^  ([A-Z0-9_]+):", m.group(1), re.M):
        keys.setdefault(k, []).append('moveset_db_assign')
# 3. _addChar('KEY'
for k in re.findall(r"_addChar\(\s*'([A-Z0-9_]+)'", t):
    keys.setdefault(k, []).append('_addChar')
# 4. CHAR_META literal
m = re.search(r"const CHAR_META = \{(.*?)\n\};", t, re.S)
for k in re.findall(r"^  ([A-Z0-9_]+):", m.group(1), re.M):
    keys.setdefault(k, []).append('char_meta')
# 5. ROSTER_SPEC
m = re.search(r"const ROSTER_SPEC = \{(.*?)\n\};", t, re.S)
for k in re.findall(r"^  ([A-Z0-9_]+):", m.group(1), re.M):
    keys.setdefault(k, []).append('roster_spec')
print('fighter keys in HTML (static):', len(keys))
for probe in ['THE_BOULDER','THE_ROCK','LUNA','LUNA_GNARLY','LITA','JACK_SLADE','CACTUS_JACK','FINXSSE','BEHEMOTH','LOW_RIDER','THE_PHOENIX','ASS_MAN_BILLY','KRAY_Z','VADER','MAMMOTH','TRIPLE_X','TRIPLE_H','SAM_KENNEDY','SHANE_MCMAHON','THE_SAINT','CM_PUNK','VATO','SCOTT_HALL','DRAKE_VANE','RANDY_ORTON','JOHN_FORD','JOHN_CENA','THE_DOGG','ROAD_DOGG','BILL_DOZER','GOLDBERG','THE_HITMAN','BRET_HART','SECRETARY_OF_DEFENSE','BRADSHAW','CODY_RHODES','CODY_CALLAHAN','MICHAEL_COLE','THE_MIZ','ABYSS','GREAT_KHALI','TITAN','STONE_CORE','PERK_SPANGLED','O_GODD_DAMME','VAIN_ABEL','KIKO_TANAKA','CAIN_ELIAS','BIG_CASH','KEVIN_NASH','AARON_REINER','SCOTT_STEINER','X_KID','PAPA_BONES','BOOGEYMAN','THE_PHENOM','AJ_STYLES','THE_AERIALIST','OSPREAY','RICOCHET','AUSTIN_THEORY','LOGAN_PAUL','THE_ALGORITHM']:
    print(f'  {probe}: {keys.get(probe)}')
json.dump({k: v for k, v in keys.items()}, open(WD + 'fighter_keys.json', 'w'), indent=1)
print('wrote fighter_keys.json')
