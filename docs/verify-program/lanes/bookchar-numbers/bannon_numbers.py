# Bannon's numerology method, per canon/godwithin/numbered_roster.md
# "How the numbers were computed (Bannon's method)"
# LP: reduce month, day, year SEPARATELY to single digits, add, reduce.
#     Master numbers 11/22/33 kept if the FINAL total lands on one.
# Exp: 1-9 Pythagorean chart; sum each name part separately, reduce each part
#     to a single digit, add the parts, reduce again.
# SU: vowels (A,E,I,O,U) in full name only, reduce. Master noted, reduced digit stored.
# NOTE: the C++ GematriaCalculator (src/engine) uses A=1..Z=26 ordinal mapping,
# but that is for the physics-resonance multiplier, NOT for LP/Exp/SU.
# The LP/Exp/SU method uses the Pythagorean 1-9 chart below.

PYTH = {}
for i, letters in enumerate(["AJS", "BKT", "CLU", "DMV", "ENW", "FOX", "GPY", "HQZ", "IR"], start=1):
    for ch in letters:
        PYTH[ch] = i

VOWELS = set("AEIOU")
MASTERS = (11, 22, 33)

def reduce_num(n, keep_master_final=False):
    """Reduce to a single digit by digit-summing. If keep_master_final and the
    number is a master (11/22/33) at any step, keep it."""
    while n > 9:
        if keep_master_final and n in MASTERS:
            return n
        n = sum(int(d) for d in str(n))
    return n

def life_path(month, day, year):
    return reduce_num(reduce_num(month) + reduce_num(day) + reduce_num(year),
                      keep_master_final=True)

def _part_sum(part):
    return sum(PYTH[c] for c in part.upper() if c in PYTH)

def expression(full_name, keep_part_masters=False):
    """Sum each name part separately, reduce each part, add, reduce.
    keep_part_masters=True reproduces Mars's Guido call (Wildebeest)."""
    total = 0
    parts = []
    for part in full_name.split():
        s = _part_sum(part)
        r = reduce_num(s, keep_master_final=keep_part_masters)
        parts.append((part, s, r))
        total += r
    return reduce_num(total, keep_master_final=True), parts

def soul_urge(full_name):
    total = sum(PYTH[c] for c in full_name.upper() if c in VOWELS)
    return reduce_num(total), total

def sun_sign(month, day):
    # Standard tropical zodiac date ranges (no birth time needed).
    md = month * 100 + day
    signs = [
        ("Capricorn", 1222, 119), ("Aquarius", 120, 218), ("Pisces", 219, 320),
        ("Aries", 321, 419), ("Taurus", 420, 520), ("Gemini", 521, 620),
        ("Cancer", 621, 722), ("Leo", 723, 822), ("Virgo", 823, 922),
        ("Libra", 923, 1022), ("Scorpio", 1023, 1121), ("Sagittarius", 1122, 1221),
    ]
    for name, start, end in signs:
        if start > end:  # Capricorn wraps the year
            if md >= start or md <= end:
                return name
        elif start <= md <= end:
            return name
    return "?"

def compute(full_name, month, day, year, keep_part_masters=False):
    lp = life_path(month, day, year)
    exp, parts = expression(full_name, keep_part_masters=keep_part_masters)
    su, su_raw = soul_urge(full_name)
    return {"LP": lp, "Exp": exp, "SU": su, "sun": sun_sign(month, day),
            "exp_parts": parts, "su_raw": su_raw}

if __name__ == "__main__":
    checks = [
        ("Kurt Steven Angle", 12, 9, 1968, (9, 5, 1), False),
        ("Steven James Anderson", 12, 18, 1964, (5, 7, 1), False),
        ("Robert Szatkowski", 12, 18, 1970, (2, 7, 9), False),
        # Wildebeest needs Mars's Guido-11 call to reach Exp 22
        ("Terrance Guido Gerin", 10, 7, 1975, (3, 22, 7), True),
    ]
    ok = True
    for name, m, d, y, expected, keep in checks:
        r = compute(name, m, d, y, keep_part_masters=keep)
        got = (r["LP"], r["Exp"], r["SU"])
        status = "PASS" if got == expected else "FAIL"
        if got != expected:
            ok = False
        print(f"{status}: {name} ({m}/{d}/{y}) -> {got} expected {expected}  sun={r['sun']} parts={r['exp_parts']} su_raw={r['su_raw']}")
    # also show the standard-method result for Gerin (no Guido exception)
    r = compute("Terrance Guido Gerin", 10, 7, 1975, keep_part_masters=False)
    print(f"INFO: Gerin standard method (Guido reduced 29->11->2): LP {r['LP']}, Exp {r['Exp']}, SU {r['SU']} (Exp 22 needs Mars's keep-11 call)")
    print("VALIDATION:", "ALL FOUR REPRODUCED" if ok else "MISMATCH — STOP")
