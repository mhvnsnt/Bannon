#!/usr/bin/env python3
"""Numerology + astrology for the JOEMASHUPS new-canon characters.

Method: Bannon's, per canon/godwithin/numbered_roster.md (same as Gary Venus):
- Life Path: reduce month, day, year SEPARATELY to single digits, add, reduce.
  Master numbers 11/22/33 kept if the final total lands on one.
- Expression: Pythagorean 1-9 chart (1=A,J,S; 2=B,K,T; 3=C,L,U; 4=D,M,V;
  5=E,N,W; 6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name part separately,
  reduce each part, add the parts, reduce again.
- Soul Urge: vowels (A,E,I,O,U) only in the full name, sum, reduce.
Birth data: Wikipedia (the program's stated source). Diacritics stripped
(Anoa'i -> ANOAI). Suffixes (Jr.) not counted as name parts.
"""
import unicodedata

CHART = {}
for letters, val in [("AJS", 1), ("BKT", 2), ("CLU", 3), ("DMV", 4),
                     ("ENW", 5), ("FOX", 6), ("GPY", 7), ("HQZ", 8),
                     ("IR", 9)]:
    for ch in letters:
        CHART[ch] = val

VOWELS = set("AEIOU")
MASTERS = (11, 22, 33)


def strip(name):
    nfkd = unicodedata.normalize("NFKD", name)
    return "".join(c for c in nfkd if not unicodedata.combining(c))


def reduce_num(n, keep_masters=True):
    while n > 9 and not (keep_masters and n in MASTERS):
        n = sum(int(d) for d in str(n))
    return n


def life_path(month, day, year):
    m = reduce_num(month, keep_masters=False)
    d = reduce_num(day, keep_masters=False)
    y = reduce_num(year, keep_masters=False)
    total = m + d + y
    return reduce_num(total), (m, d, y, total)


def name_value(part):
    return sum(CHART[c] for c in strip(part).upper() if c in CHART)


def expression(full_name):
    parts = [p for p in full_name.split() if p.lower() not in ("jr.", "jr")]
    vals = [name_value(p) for p in parts]
    reds = [reduce_num(v, keep_masters=False) for v in vals]
    total = sum(reds)
    return reduce_num(total), list(zip(parts, vals, reds)), total


def soul_urge(full_name):
    parts = [p for p in full_name.split() if p.lower() not in ("jr.", "jr")]
    total = 0
    detail = []
    for p in parts:
        v = sum(CHART[c] for c in strip(p).upper()
                if c in VOWELS and c in CHART)
        detail.append((p, v))
        total += v
    return reduce_num(total), detail, total


def sun_sign(month, day):
    # (start_month, start_day, sign) boundaries, standard tropical dates
    bounds = [(1, 20, "Aquarius"), (2, 19, "Pisces"), (3, 21, "Aries"),
              (4, 20, "Taurus"), (5, 21, "Gemini"), (6, 21, "Cancer"),
              (7, 23, "Leo"), (8, 23, "Virgo"), (9, 23, "Libra"),
              (10, 23, "Scorpio"), (11, 22, "Sagittarius"),
              (12, 22, "Capricorn")]
    sign = "Capricorn"
    for m, d, s in bounds:
        if (month, day) >= (m, d):
            sign = s
    return sign


ANIMALS = ["Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake", "Horse",
           "Goat", "Monkey", "Rooster", "Dog", "Pig"]
ELEMENTS = {4: "Wood", 5: "Wood", 6: "Fire", 7: "Fire", 8: "Earth",
            9: "Earth", 0: "Metal", 1: "Metal", 2: "Water", 3: "Water"}


def chinese(year):
    # 1984 = Rat (Wood Rat); cycle repeats every 12
    animal = ANIMALS[(year - 1984) % 12]
    return f"{ELEMENTS[year % 10]} {animal}"


PEOPLE = [
    # (slug, real full name, (month, day, year), birthplace)
    ("pac", "Benjamin Satterley", (8, 22, 1986), "Newcastle upon Tyne, England"),
    ("big_e", "Ettore Ewen", (3, 1, 1986), "Tampa, Florida, USA"),
    ("el_grande_americano", "Charles Edward Betts", (3, 8, 1986), "Minneapolis, Minnesota, USA"),
    ("kelly_kelly", "Barbara Jean Blank", (1, 15, 1987), "Jacksonville, Florida, USA"),
    ("bron_breakker", "Bronson Rechsteiner", (10, 24, 1997), "Woodstock, Georgia, USA"),
    ("torrie_wilson", "Torrie Anne Wilson", (7, 24, 1975), "Boise, Idaho, USA"),
    ("nic_nemeth", "Nicholas Theodore Nemeth", (7, 27, 1980), "Cleveland, Ohio, USA"),
    ("roman_reigns", "Leati Joseph Anoaʻi", (5, 25, 1985), "Pensacola, Florida, USA"),
    ("kendal_grey", "Peyton Prussin", (6, 15, 2001), "Las Vegas, Nevada, USA"),
    ("austin_theory", "Austin Tyler White", (8, 2, 1997), "McDonough, Georgia, USA"),
    ("rusev", "Miroslav Petrov Barnyashev", (12, 25, 1985), "Plovdiv, Bulgaria"),
    ("ishowspeed", "Darren Jason Watkins Jr.", (1, 21, 2005), "Cincinnati, Ohio, USA"),
    ("finn_balor", "Fergal Devitt", (7, 25, 1981), "Bray, County Wicklow, Ireland"),
]

if __name__ == "__main__":
    for slug, name, (mo, d, y), place in PEOPLE:
        lp, (rm, rd, ry, tot) = life_path(mo, d, y)
        ex, parts, extot = expression(name)
        su, vowels, sutot = soul_urge(name)
        print(f"{slug} — {name}, {mo}/{d}/{y}, {place}")
        print(f"  LP: {mo}->{rm}; {d}->{rd}; {y}->{ry}; {rm}+{rd}+{ry}={tot} -> {lp}")
        print(f"  Exp: {' + '.join(f'{p} {v}->{r}' for p, v, r in parts)} = {extot} -> {ex}")
        print(f"  SU: {' + '.join(f'{p} {v}' for p, v in vowels)} = {sutot} -> {su}")
        print(f"  Sun: {sun_sign(mo, d)}; Chinese: {chinese(y)}")
        print(f"  TRIPLE: LP {lp}, Exp {ex}, SU {su}")
