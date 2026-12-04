"""Re-implement the D3/bannon_numbers.py method and validate against the 100
known triples in lanes/bios-numbers/computed_numbers.json."""
import json, unicodedata

PYTH = {'A':1,'B':2,'C':3,'D':4,'E':5,'F':6,'G':7,'H':8,'I':9,'J':1,'K':2,'L':3,
        'M':4,'N':5,'O':6,'P':7,'Q':8,'R':9,'S':1,'T':2,'U':3,'V':4,'W':5,'X':6,
        'Y':7,'Z':8}
VOWELS = set('AEIOU')

def strip_accents(s):
    return ''.join(c for c in unicodedata.normalize('NFD', s)
                   if unicodedata.category(c) != 'Mn')

def reduce_full(n, keep_masters_final=False):
    """Reduce to a single digit. If keep_masters_final, stop at 11/22/33."""
    while n > 9:
        if keep_masters_final and n in (11, 22, 33):
            return n
        n = sum(int(d) for d in str(n))
    return n

def reduce_component(n):
    """Component reduce (month/day/year): masters kept? tested both ways."""
    return reduce_full(n, keep_masters_final=True)

def life_path(dob, comp_masters=True):
    y, m, d = [int(x) for x in dob.split('-')]
    rm = reduce_full(m, keep_masters_final=comp_masters)
    rd = reduce_full(d, keep_masters_final=comp_masters)
    ry = reduce_full(y, keep_masters_final=comp_masters)
    total = rm + rd + ry
    return reduce_full(total, keep_masters_final=True), (rm, rd, ry, total)

def expression(name):
    parts = []
    total = 0
    for part in strip_accents(name).upper().split():
        s = sum(PYTH[c] for c in part if c in PYTH)
        r = reduce_full(s)
        parts.append((part, s, r))
        total += r
    return reduce_full(total, keep_masters_final=True), parts, total

def soul_urge(name):
    raw = sum(PYTH[c] for part in strip_accents(name).upper().split()
              for c in part if c in VOWELS)
    # display: "11/2" if the reduction passes through 11
    n = raw
    passed = raw if raw in (11, 22, 33) else None
    while n > 9:
        n = sum(int(d) for d in str(n))
        if n in (11, 22, 33) and passed is None:
            passed = n
    disp = f"{passed}/{n}" if passed else str(n)
    return n, disp, raw

bd = json.load(open('/home/hatch/workspace/bannon-verify-and-complete/lanes/bios-numbers/birth_data.json'))
cn = json.load(open('/home/hatch/workspace/bannon-verify-and-complete/lanes/bios-numbers/computed_numbers.json'))

for comp_masters in (True, False):
    lp_bad, exp_bad, su_bad = [], [], []
    for k, v in bd.items():
        c = cn[k]
        lp, _ = life_path(v['dob'], comp_masters)
        if lp != c['lp']:
            lp_bad.append((k, v['identity'], v['dob'], lp, c['lp']))
        ex, parts, _ = expression(v['real_name'])
        if ex != c['exp']:
            exp_bad.append((k, v['identity'], v['real_name'], parts, ex, c['exp']))
        su, disp, raw = soul_urge(v['real_name'])
        if su != c['su'] or disp != c['su_disp'] or raw != c['su_raw']:
            su_bad.append((k, v['identity'], v['real_name'], (su, disp, raw),
                           (c['su'], c['su_disp'], c['su_raw'])))
    print(f"=== component masters kept: {comp_masters} ===")
    print(f"LP mismatches: {len(lp_bad)}  EXP mismatches: {len(exp_bad)}  SU mismatches: {len(su_bad)}")
    for b in lp_bad[:5]: print('  LP', b)
    for b in exp_bad[:5]: print('  EXP', b)
    for b in su_bad[:5]: print('  SU', b)
