#!/usr/bin/env python3
"""Map our 209 wrestlers to 2K26 charIds via the stock-audit inventory."""
import json, re, os

W = '/home/hatch/workspace/moveset-variants'
inv = json.load(open('/home/hatch/workspace/bannon-2k26-stock-audit/inventory.json'))
inventory = inv['inventory']          # charId(str) -> entry
persona_groups = inv.get('persona_groups', {})
roster = json.load(open('/home/hatch/workspace/moveset-creator-v2/app/data/roster.json'))['wrestlers']


def norm(s):
    s = (s or '').lower()
    s = re.sub(r'\([^)]*\)', ' ', s)
    s = re.sub(r'[^a-z0-9 ]+', ' ', s)
    s = re.sub(r'\s+', ' ', s).strip()
    return s


# Build name -> charIds index from inventory (name + slug + gm_short_name + persona keys)
name_index = {}
for cid, e in inventory.items():
    for field in ('name', 'slug', 'gm_short_name'):
        v = e.get(field)
        if v:
            name_index.setdefault(norm(v.replace('_', ' ')), []).append(int(cid))
for person, cids in persona_groups.items():
    name_index.setdefault(norm(person), []).extend(cids)

# Manual aliases: our roster name -> 2K26 inventory name (only confident ones)
ALIASES = {
    'the rock': 'the rock',
    'stone cold steve austin': 'steve austin 97',
    'steve austin': 'steve austin 97',
    'big john tenta': 'earthquake',
    'mick foley': 'mick foley',
    'cactus jack': 'cactus jack',
    'mankind': 'mankind',
    'dude love': 'dude love',
    'rob van dam': 'rob van dam',
    'rvd': 'rob van dam',
    'kurt angle': 'kurt angle',
    'the undertaker': 'undertaker',
    'undertaker': 'undertaker',
    'triple h': 'triple h',
    'shawn michaels': 'shawn michaels',
    'bret hart': 'bret hart',
    'goldberg': 'goldberg',
    'booker t': 'booker t',
    'kevin nash': 'kevin nash',
    'scott hall': 'scott hall',
    'razor ramon': 'razor ramon',
    'sting': 'sting',
    'the great muta': 'great muta',
    'great muta': 'great muta',
    'keiji mutoh': 'great muta',
    'tatsumi fujinami': 'tatsumi fujinami',
    'jushin thunder liger': 'jushin liger',
    'jushin liger': 'jushin liger',
    'taka michinoku': 'taka michinoku',
    'funaki': 'funaki',
    'shoichi funaki': 'funaki',
    'yoshihiro tajiri': 'tajiri',
    'tajiri': 'tajiri',
    'the boogeyman': 'boogeyman',
    'boogeyman': 'boogeyman',
    'the great khali': 'great khali',
    'great khali': 'great khali',
    'new jack': 'new jack',
    'abyss': 'abyss',
    'aj styles': 'aj styles',
    'shinsuke nakamura': 'shinsuke nakamura',
    'asuka': 'asuka',
    'kanako urai': 'asuka',
    'io shirai': 'iyo sky',
    'iyo sky': 'iyo sky',
    'kairi sane': 'kairi sane',
    'kairi hojo': 'kairi sane',
    'hideo itami': 'hideo itami',
    'kenta': 'hideo itami',
    'kenta kobashi': None,  # NOT in 2K26 (different Kenta)
    'finn balor': 'finn balor',
    'fergal devitt': 'finn balor',
    'prince devitt': 'finn balor',
    'karl anderson': 'karl anderson',
    'luke gallows': 'luke gallows',
    'doc gallows': 'luke gallows',
    'dolph ziggler': 'dolph ziggler',
    'nic nemeth': 'dolph ziggler',
    'sami zayn': 'sami zayn',
    'kevin owens': 'kevin owens',
    'seth rollins': 'seth rollins',
    'roman reigns': 'roman reigns',
    'dean ambrose': 'jon moxley',
    'jon moxley': 'jon moxley',
    'cody rhodes': 'cody rhodes',
    'cm punk': 'cm punk',
    'john cena': 'john cena',
    'randy orton': 'randy orton',
    'batista': 'batista',
    'dave batista': 'batista',
    'rey mysterio': 'rey mysterio',
    'eddie guerrero': 'eddie guerrero',
    'chris benoit': 'chris benoit',
    'chris jericho': 'chris jericho',
    'big show': 'big show',
    'the big show': 'big show',
    'paul wight': 'big show',
    'kane': 'kane',
    'glenn jacobs': 'kane',
    'vader': 'vader',
    'big van vader': 'vader',
    'diamond dallas page': 'diamond dallas page',
    'ddp': 'diamond dallas page',
    'scott steiner': 'scott steiner',
    'rick steiner': 'rick steiner',
    'the steiner brothers': None,
    'sid': 'sycho sid',
    'sycho sid': 'sycho sid',
    'sid vicious': 'sycho sid',
    'lex luger': 'lex luger',
    'ric flair': 'ric flair',
    'dusty rhodes': 'dusty rhodes',
    'andre the giant': 'andre the giant',
    'hulk hogan': 'hulk hogan',
    'ultimate warrior': 'ultimate warrior',
    'the ultimate warrior': 'ultimate warrior',
    'jake roberts': 'jake roberts',
    'jake the snake roberts': 'jake roberts',
    'ted dibiase': 'ted dibiase',
    'mr perfect': 'mr perfect',
    'curt hennig': 'mr perfect',
    'bam bam bigelow': 'bam bam bigelow',
    'yokozuna': 'yokozuna',
    'the british bulldog': 'british bulldog',
    'british bulldog': 'british bulldog',
    'davey boy smith': 'british bulldog',
    'owen hart': 'owen hart',
    'the rockers': None,
    'marty jannetty': 'marty jannetty',
    'x pac': 'x pac',
    'sean waltman': 'x pac',
    'billy gunn': 'billy gunn',
    'road dogg': 'road dogg',
    'the godfather': 'the godfather',
    'godfather': 'the godfather',
    'farooq': 'farooq',
    'ron simmons': 'farooq',
    'bradshaw': 'jbl',
    'jbl': 'jbl',
    'john bradshaw layfield': 'jbl',
    'chris masters': 'chris masters',
    'carlito': 'carlito',
    'shelton benjamin': 'shelton benjamin',
    'charlie haas': 'charlie haas',
    'mark henry': 'mark henry',
    'the worlds strongest man': 'mark henry',
    'edge': 'edge',
    'adam copeland': 'edge',
    'christian': 'christian',
    'christian cage': 'christian',
    'jeff hardy': 'jeff hardy',
    'matt hardy': 'matt hardy',
    'lita': 'lita',
    'trish stratus': 'trish stratus',
    'chyna': 'chyna',
    'sable': 'sable',
    'brock lesnar': 'brock lesnar',
    'shelton benjamin': 'shelton benjamin',
    'titus oneil': 'titus o neil',
    'titus o neil': 'titus o neil',
    'darren young': 'darren young',
    'heath slater': 'heath slater',
    'justin gabriel': 'justin gabriel',
    'wade barrett': 'wade barrett',
    'bad news barrett': 'wade barrett',
    'daniel bryan': 'daniel bryan',
    'bryan danielson': 'daniel bryan',
    'the miz': 'the miz',
    'miz': 'the miz',
    'r truth': 'r truth',
    'kofi kingston': 'kofi kingston',
    'big e': 'big e',
    'xavier woods': 'xavier woods',
    'samoa joe': 'samoa joe',
    'aj lee': 'aj lee',
    'paige': 'paige',
    'saraya': 'paige',
    'charlotte flair': 'charlotte flair',
    'becky lynch': 'becky lynch',
    'sasha banks': 'sasha banks',
    'mercedes mone': 'sasha banks',
    'bayley': 'bayley',
    'alexa bliss': 'alexa bliss',
    'nia jax': 'nia jax',
    'liv morgan': 'liv morgan',
    'rhea ripley': 'rhea ripley',
    'bianca belair': 'bianca belair',
    'carmella': 'carmella',
    'natalya': 'natalya',
    'beth phoenix': 'beth phoenix',
    'mickie james': 'mickie james',
    'melina': 'melina',
    'maryse': 'maryse',
    'eve torres': 'eve torres',
    'layla': 'layla',
    'kelly kelly': 'kelly kelly',
    'michelle mccool': 'michelle mccool',
    'jillian hall': 'jillian hall',
    'maria kanellis': 'maria kanellis',
    'candice michelle': 'candice michelle',
    'torrie wilson': 'torrie wilson',
    'dawn marie': 'dawn marie',
    'stacy keibler': 'stacy keibler',
    'mae young': 'mae young',
    'moolah': 'the fabulous moolah',
    'the fabulous moolah': 'the fabulous moolah',
}


def pick_char(cids):
    """Pick the main charId: has_moveset, prefer 2025/2026 years, else lowest."""
    cands = []
    for cid in cids:
        e = inventory.get(str(cid))
        if not e:
            continue
        cands.append((cid, e))
    with_moves = [(c, e) for c, e in cands if e.get('has_moveset')]
    pool = with_moves if with_moves else cands
    if not pool:
        return None, cands
    current = [(c, e) for c, e in pool if 2025 in (e.get('years') or []) or 2026 in (e.get('years') or [])]
    pool2 = current if current else pool
    pool2.sort(key=lambda ce: ce[0])
    return pool2[0], cands


mapping = {}
unmatched = []
for w in roster:
    oid, name = w['id'], w.get('name') or ''
    key = norm(name)
    target = ALIASES.get(key, key)
    if target is None:
        unmatched.append((oid, name, 'alias-blocked (not in 2K26)'))
        continue
    cids = name_index.get(norm(target), [])
    # dedupe preserving order
    seen = set()
    cids = [c for c in cids if not (c in seen or seen.add(c))]
    if not cids:
        unmatched.append((oid, name, 'no inventory name match'))
        continue
    best, all_c = pick_char(cids)
    if best is None:
        unmatched.append((oid, name, f'charIds {cids} but none usable'))
        continue
    cid, entry = best
    mapping[oid] = {
        'our_name': name,
        'char_id': cid,
        'char_name': entry.get('name'),
        'slug': entry.get('slug'),
        'years': entry.get('years'),
        'has_moveset': entry.get('has_moveset'),
        'all_char_ids': [c for c, _ in all_c],
        'match': 'alias' if key in ALIASES else 'direct',
    }

json.dump(mapping, open(W + '/mapping.json', 'w'), indent=1)
print(f'MAPPED: {len(mapping)} / 209')
for oid, m in sorted(mapping.items(), key=lambda kv: kv[1]['char_id']):
    print(f"  {oid:28s} -> {m['char_id']:5d} {m['char_name']} (years={m['years']} moveset={m['has_moveset']} match={m['match']} all={m['all_char_ids']})")
print(f'\nUNMATCHED: {len(unmatched)}')
for oid, name, why in unmatched:
    print(f'  {oid:28s} {name:35s} {why}')
json.dump(unmatched, open(W + '/unmatched.json', 'w'), indent=1)
