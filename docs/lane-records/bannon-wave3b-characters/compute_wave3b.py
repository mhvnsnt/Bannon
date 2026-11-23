"""Compute wave 3b numerology with the validated D3 method (100/100 match on
lanes/bios-numbers/computed_numbers.json). Emits computed numbers + audit JSON."""
import json, unicodedata
from validate_numbers import life_path, expression, soul_urge

TEN = [
    ("chyna",      "Chyna",              "Joan Marie Laurer",            "1969-12-27"),
    ("penta",      "Pentagón Jr.",       None,                           "1985-02-05"),
    ("muta",       "Great Muta",         "Keiji Muto",                   "1962-12-23"),
    ("abyss",      "Abyss",              "Christopher Joseph Park",      "1973-10-04"),
    ("khali",      "Great Khali",        "Dalip Singh Rana",             "1972-08-27"),
    ("animal",     "Road Warrior Animal","Joseph Michael Laurinaitis",   "1960-09-12"),
    ("hardy",      "Matt Hardy",         "Matthew Moore Hardy",          "1974-09-23"),
    ("shane",      "Shane McMahon",      "Shane Brandon McMahon",        "1970-01-15"),
    ("priest",     "Damian Priest",      "Luis Martinez",                "1982-09-26"),
    ("ospreay",    "Will Ospreay",       "William Peter Charles Ospreay","1993-05-07"),
    ("ricochet",   "Ricochet",           "Trevor Dean Mann",             "1988-10-11"),
]
VARIANTS = [
    ("abyss", "Christopher Joseph Parks"),
    ("ospreay", "William Charles Ospreay"),
    ("muta", "Keiji Mutoh"),
    ("ricochet", "Trevor Mann"),
]

out = {}
for key, ident, name, dob in TEN:
    lp, (rm, rd, ry, total) = life_path(dob, comp_masters=False)
    rec = {"identity": ident, "dob": dob, "lp": lp,
           "lp_working": f"{dob[5:7].lstrip('0') or 0}->{rm} + {dob[8:].lstrip('0') or 0}->{rd} + {dob[:4]}->{ry} = {total} -> {lp}"}
    if name:
        ex, parts, extotal = expression(name)
        su, disp, raw = soul_urge(name)
        rec.update({"real_name": name, "exp": ex,
                    "exp_parts": [[p, s, r] for p, s, r in parts],
                    "exp_working": " + ".join(f"{p} {s}->{r}" for p, s, r in parts) + f" = {extotal} -> {ex}",
                    "su": su, "su_disp": disp, "su_raw": raw,
                    "su_working": f"vowels sum {raw} -> {disp}"})
    else:
        rec.update({"real_name": None, "exp": None, "su": None,
                    "note": "Real name not public (masked luchador); Expression and Soul Urge cannot be computed."})
    out[key] = rec
    print(key, json.dumps(rec))

print("\n--- variants ---")
for key, alt in VARIANTS:
    ex, parts, extotal = expression(alt)
    su, disp, raw = soul_urge(alt)
    print(key, alt, "-> Exp", ex, parts, "| SU", su, disp, "raw", raw)

json.dump(out, open("computed_numbers_wave3b.json", "w"), indent=2, ensure_ascii=False)
print("\nwrote computed_numbers_wave3b.json")
