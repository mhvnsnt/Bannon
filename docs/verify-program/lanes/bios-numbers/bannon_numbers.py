#!/usr/bin/env python3
"""Bannon numerology per canon/godwithin/numbered_roster.md 'Bannon's method'.

LP: reduce month, day, year separately to single digits; add; reduce again.
    Master 11/22/33 kept if the FINAL total lands on one.
Exp: Pythagorean 1-9 chart (1=A,J,S; 2=B,K,T; 3=C,L,U; 4=D,M,V; 5=E,N,W;
    6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name part separately, reduce
    each part to a single digit, add the parts, reduce again. Master kept if
    the FINAL total lands on one (same convention as LP). A name part whose
    raw sum is 11/22/33 is FLAGGED (Mars-call territory, cf. Gerin/Guido).
SU: sum only vowels (A,E,I,O,U) in the full name, reduce. Master noted as
    e.g. 11/2 with the reduced digit stored.
"""
CHART = {}
for letters, val in [("AJS",1),("BKT",2),("CLU",3),("DMV",4),("ENW",5),
                    ("FOX",6),("GPY",7),("HQZ",8),("IR",9)]:
    for ch in letters:
        CHART[ch] = val
VOWELS = set("AEIOU")
MASTERS = (11, 22, 33)

def reduce_num(n, keep_master_final=True):
    """Reduce to single digit, keeping master numbers if they appear as the final total."""
    while n > 9 and n not in MASTERS:
        n = sum(int(d) for d in str(n))
    return n

def reduce_strict(n):
    """Reduce to a single digit, no master keeping (for per-part reduction)."""
    while n > 9:
        n = sum(int(d) for d in str(n))
    return n

def life_path(month, day, year):
    return reduce_num(reduce_strict(month) + reduce_strict(day) + reduce_strict(year))

def name_value(part):
    return sum(CHART[c] for c in part.upper() if c in CHART)

def _hits_master(n):
    """True if reducing n stepwise passes through 11/22/33 (e.g. 29 -> 11)."""
    while n > 9:
        if n in MASTERS:
            return True
        n = sum(int(d) for d in str(n))
    return n in MASTERS

def expression(full_name):
    parts = [p for p in full_name.replace("-", " ").split() if p]
    raw = [name_value(p) for p in parts]
    flags = [p for p, v in zip(parts, raw) if _hits_master(v)]
    total = sum(reduce_strict(v) for v in raw)
    return reduce_num(total), raw, flags

def soul_urge(full_name):
    total = sum(CHART[c] for c in full_name.upper() if c in VOWELS)
    raw = total
    master_note = None
    if total in MASTERS:
        master_note = total
    return reduce_strict(total), raw, master_note

def triple(full_name, month, day, year):
    lp = life_path(month, day, year)
    exp, raw_parts, flags = expression(full_name)
    su, su_raw, su_master = soul_urge(full_name)
    return (lp, exp, su), {"exp_parts_raw": raw_parts, "exp_master_parts": flags,
                           "su_raw": su_raw, "su_master": su_master}

def sun_sign(month, day):
    # Standard tropical sun-sign date ranges (cusp days approximate; none of our
    # dates fall on a cusp day that changes year to year except noted ones).
    bounds = [((1,20),"Aquarius"),((2,19),"Pisces"),((3,21),"Aries"),
              ((4,20),"Taurus"),((5,21),"Gemini"),((6,21),"Cancer"),
              ((7,23),"Leo"),((8,23),"Virgo"),((9,23),"Libra"),
              ((10,23),"Scorpio"),((11,22),"Sagittarius"),((12,22),"Capricorn")]
    # find last boundary <= date
    sign = "Capricorn"
    for (m, d), s in bounds:
        if (month, day) >= (m, d):
            sign = s
    return sign

if __name__ == "__main__":
    checks = [
        ("Perk Spangled / Kurt Steven Angle", "Kurt Steven Angle", 12, 9, 1968, (9,5,1)),
        ("Stone Core / Steven James Anderson", "Steven James Anderson", 12, 18, 1964, (5,7,1)),
        ("O. Godd Damme / Robert Szatkowski", "Robert Szatkowski", 12, 18, 1970, (2,7,9)),
        ("Wildebeest / Terrance Guido Gerin", "Terrance Guido Gerin", 10, 7, 1975, (3,22,7)),
    ]
    for label, name, mo, da, yr, expected in checks:
        got, detail = triple(name, mo, da, yr)
        status = "MATCH" if got == expected else "MISMATCH"
        print(f"{label}: computed {got} expected {expected} -> {status}  detail={detail}")
        print(f"   sun sign: {sun_sign(mo, da)}")
