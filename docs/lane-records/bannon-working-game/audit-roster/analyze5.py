#!/usr/bin/env python3
import json
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
for k in ['c4_hawk', 'secretary_of_defense', 'jack_slade', 'finxsse', 'the_phoenix', 'd-lo-brown', 'great_khali', 'abyss', 'vader', 'luna', 'chyna']:
    v = idx['characters'].get(k)
    print(k, '->', [c['char_id'] for c in v['char_ids']] if v else None, '| roster:', v.get('roster') if v else None, '| canon:', v.get('canon_status') if v else None)
res = json.load(open(WD + 'resolution.json'))
for cid in ['419', '1347', '145', '247', '114', '119', '1328', '1453', '118', '343', '103', '144', '245', '108', '1455']:
    print(cid, json.dumps(res[cid]))
rm = json.load(open(WD + 'current_roster_movesets.json'))
probe = ['CACTUS_JACK', 'JACK_SLADE', 'GOLDBERG', 'BILL_DOZER', 'BRET_HART', 'THE_HITMAN', 'BRADSHAW', 'SECRETARY_OF_DEFENSE', 'BOOGEYMAN', 'PAPA_BONES', 'AJ_STYLES', 'THE_PHENOM', 'OSPREAY', 'THE_AERIALIST', 'RICOCHET', 'LOGAN_PAUL', 'THE_ALGORITHM', 'AUSTIN_THEORY', 'CM_PUNK', 'THE_SAINT', 'SCOTT_HALL', 'VATO', 'RANDY_ORTON', 'DRAKE_VANE', 'JOHN_CENA', 'JOHN_FORD', 'ROAD_DOGG', 'THE_DOGG', 'VADER', 'ABYSS', 'GREAT_KHALI', 'TRIPLE_H', 'KEVIN_NASH', 'BIG_CASH', 'STING', 'TOXIN', 'FINN_BALOR', 'FINN_MAC', 'CHRIS_JERICHO', 'JUDAS_MESSIAH', 'BIG_E', 'GOLIATH', 'EDGE', 'RAZOR', 'TEST', 'THE_EXAM', 'KARL_ANDERSON', 'GUNNER', 'RIC_FLAIR', 'RONALD_SLUMP_JR', 'TITUS_ONEIL', 'BIG_DAWG_TITUS', 'MATT_HARDY', 'MOKK_GNARLY', 'DAMIAN_PRIEST', 'SOMBRA_NEGRA', 'PENTAGON_JR', 'THE_MATADOR', 'SHANE_MCMAHON', 'SAM_KENNEDY', 'ROAD_WARRIOR_ANIMAL', 'THE_ANIMAL', 'LUKE_GALLOWS', 'BIG_LG', 'FAROOQ', 'MAROON', 'CHRIS_BENOIT', 'JACK_CRIPPLER', 'JEFF_HARDY', 'JETT_GNARLY', 'RED_CLOUD', 'CHIEF_RED_CLOUD', 'LITA', 'LUNA_GNARLY', 'THE_MIZ', 'TERRY_FUNK', 'RUSEV', 'BRAY_WYATT', 'JEY_USO', 'ROMAN_REIGNS', 'STEPHANIE_MCMAHON']
for k in probe:
    print(f'  set {k}: {k in rm["sets"]}')
