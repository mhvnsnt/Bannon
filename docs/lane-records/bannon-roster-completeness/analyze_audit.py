#!/usr/bin/env python3
"""Per-character wiring audit + roster coverage analysis.
Reads parsed/*.json; writes parsed/audit.json + parsed/coverage.json.
"""
import json, os

WORK = os.path.expanduser("~/workspace/bannon-roster-completeness")
P = os.path.join(WORK, "parsed")
b = json.load(open(os.path.join(P, "branches.json")))
ms = json.load(open(os.path.join(P, "modelsources.json")))
moveset_keys = set(json.load(open(os.path.join(P, "moveset_registry_keys.json"))))
roster59 = json.load(open(os.path.join(P, "roster59.json")))

WAVES = {
    "pr198": (["AUSTIN_THEORY", "BIG_E", "BRON_BREAKKER", "CM_PUNK", "EDGE",
               "EL_GRANDE_AMERICANO", "FINN_BALOR", "ISHOWSPEED", "JOHN_CENA",
               "KELLY_KELLY", "KENDAL_GREY", "LOGAN_PAUL", "NIC_NEMETH", "PAC",
               "RANDY_ORTON", "ROMAN_REIGNS", "RUSEV", "TEST", "TORRIE_WILSON"],
              "PR #198 (muse/joemashups-2k26 @ 5a4c89fe)"),
    "pr215": (["BOOGEYMAN", "RICOCHET", "SCOTT_HALL"], "PR #215 wave 2 (muse/wave2-models @ 4e0a5ff6)"),
    "pr216": (["GRAVE"], "PR #216 Gangrel (muse/jboy-gangrel @ 8aab82c9)"),
    "pr221": (["AJ_STYLES", "KARL_ANDERSON", "RIC_FLAIR", "THE_MIZ"], "PR #221 wave 3c (muse/wave3c-huntc @ 1f72319f)"),
    "pr222": (["CACTUS_JACK", "CHRIS_JERICHO", "KEVIN_NASH", "SCOTT_STEINER",
               "STING", "THE_ROCK", "TITUS_ONEIL"], "PR #222 wave 3a (muse/wave3a-hunta @ 6de75a66)"),
}

# canon names per key (from wave reports + CANON_MAPPING.md)
CANON = {
    "AUSTIN_THEORY": "The Algorithm", "BIG_E": "Goliath", "BRON_BREAKKER": "Breaker (proposal)",
    "CM_PUNK": "The Saint", "EDGE": "Razor", "EL_GRANDE_AMERICANO": "El Dorado (proposal)",
    "FINN_BALOR": "Finn Mac", "ISHOWSPEED": "Speed (proposal)", "JOHN_CENA": "The Marine",
    "KELLY_KELLY": "Blondie (proposal)", "KENDAL_GREY": "Grey (proposal)",
    "LOGAN_PAUL": "The Algorithm", "NIC_NEMETH": "Showoff (proposal)",
    "PAC": "The Bastard", "RANDY_ORTON": "Drake Vane", "ROMAN_REIGNS": "High Chief (proposal)",
    "RUSEV": "Bulgar (proposal)", "TEST": "The Exam", "TORRIE_WILSON": "Dawn (proposal)",
    "BOOGEYMAN": "Papa Bones", "RICOCHET": "The Aerialist (Ricochet half)",
    "SCOTT_HALL": "Vato", "GRAVE": "Grave", "AJ_STYLES": "The Phenom",
    "KARL_ANDERSON": "Gunner", "RIC_FLAIR": "Donny Jr.", "THE_MIZ": "Donny Jr. (Miz half — RE-WIRE PENDING)",
    "CACTUS_JACK": "Jack Slade", "CHRIS_JERICHO": "Judas Messiah", "KEVIN_NASH": "Big Cash",
    "SCOTT_STEINER": "Aaron Reiner", "STING": "Toxin (STATIC — auto-rig pending)",
    "THE_ROCK": "The Boulder", "TITUS_ONEIL": '"Big Dawg" Titus',
}

audit = {}
for br, (keys, pr) in WAVES.items():
    dist = b[br]["dist"]
    defaults = dist["defaults"]
    lib = dist["library"]
    for key in keys:
        m = ms[br].get(key, {})
        lib_rows = [e for e in lib if e.get("charKey") == key]
        # library order: index of first/last charKey row in the full array
        idxs = [i for i, e in enumerate(lib) if e.get("charKey") == key]
        audit[key] = {
            "pr": pr,
            "branch": br,
            "canon": CANON.get(key, "?"),
            "defaults_row": key in defaults,
            "defaults_url": defaults.get(key, {}).get("url"),
            "defaults_name": defaults.get(key, {}).get("name"),
            "model_sources_entry": bool(m),
            "ms_default_model": m.get("default_model"),
            "ms_status": m.get("status"),
            "ms_attires": m.get("attires", {}),
            "ms_n_attires": len(m.get("attires", {})),
            "ms_legacy_default": m.get("legacy_default"),
            "ms_proc": m.get("proc"),
            "library_rows": len(lib_rows),
            "library_names": [e.get("name") for e in lib_rows],
            "library_urls": [e.get("url") for e in lib_rows],
            "library_first_idx": min(idxs) if idxs else None,
            "library_last_idx": max(idxs) if idxs else None,
            "library_total": len(lib),
            "moveset": key in moveset_keys,
        }

json.dump(audit, open(os.path.join(P, "audit.json"), "w"), indent=1)

# ---- print audit table ----
print("=== AUDIT (landed set, 34 keys) ===")
print(f"{'KEY':<18} {'DEF':<4} {'MS':<3} {'LIB':<4} {'ATT':<4} {'MOVESET':<8} {'DEFAULT_URL'}")
for key, a in audit.items():
    print(f"{key:<18} {'Y' if a['defaults_row'] else 'N':<4} {'Y' if a['model_sources_entry'] else 'N':<3} "
          f"{a['library_rows']:<4} {a['ms_n_attires']:<4} {'Y' if a['moveset'] else 'N':<8} {a['defaults_url'] or '-'}")
print()
print("STING detail:", json.dumps(audit["STING"], indent=1))
print()
print("GRAVE detail:", json.dumps(audit["GRAVE"], indent=1))

# ---- integration presence ----
print()
print("=== INTEGRATION presence (v2 deploy content) ===")
int_defaults = b["integration"]["dist"]["defaults"]
int_lib = b["integration"]["dist"]["library"]
int_lib_keys = set(e.get("charKey") for e in int_lib if e.get("charKey"))
for br, (keys, pr) in WAVES.items():
    for key in keys:
        print(f"{key:<18} defaults={'Y' if key in int_defaults else 'N'} library={'Y' if key in int_lib_keys else 'N'}")

# ---- 59 roster coverage (integration branch) ----
print()
print("=== 59 ROSTER coverage (integration branch) ===")
int_ms = ms["integration"]
n_def = n_ms = n_lib = n_move = 0
rows59 = []
for r in roster59:
    rid = r["id"]
    key = rid.upper()
    has_def = key in int_defaults
    has_ms = key in int_ms
    has_lib = key in int_lib_keys
    has_move = key in moveset_keys
    n_def += has_def
    n_ms += has_ms
    n_lib += has_lib
    n_move += has_move
    rows59.append({"id": rid, "name": r["name"], "key": key,
                   "defaults": has_def, "model_sources": has_ms,
                   "library": has_lib, "moveset": has_move,
                   "default_url": int_defaults.get(key, {}).get("url") if has_def else None})
    print(f"{key:<18} def={'Y' if has_def else 'N'} ms={'Y' if has_ms else 'N'} "
          f"lib={'Y' if has_lib else 'N'} move={'Y' if has_move else 'N'}")
print(f"59-roster totals: defaults {n_def}/59, model_sources {n_ms}/59, library {n_lib}/59, moveset {n_move}/59")
json.dump(rows59, open(os.path.join(P, "roster59_coverage.json"), "w"), indent=1)

# ---- 127 moveset keys coverage ----
print()
print("=== 127 MOVESET-KEY coverage (integration branch) ===")
cov = {"defaults": 0, "model_sources": 0, "library": 0}
no_model = []
for k in sorted(moveset_keys):
    if k in int_defaults:
        cov["defaults"] += 1
    if k in int_ms:
        cov["model_sources"] += 1
    if k in int_lib_keys:
        cov["library"] += 1
    if k not in int_defaults and k not in int_ms:
        no_model.append(k)
print(f"127 moveset keys: defaults {cov['defaults']}, model_sources {cov['model_sources']}, library {cov['library']}")
print(f"keys with NEITHER defaults nor model_sources ({len(no_model)}): {no_model}")
json.dump({"counts": cov, "no_model": no_model}, open(os.path.join(P, "moveset_coverage.json"), "w"), indent=1)
print("DONE")
