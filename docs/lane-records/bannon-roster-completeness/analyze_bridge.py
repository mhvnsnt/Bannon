#!/usr/bin/env python3
"""Bridge check: canon keys in defaults? model lookup path? true 127 coverage.
+ bare-name moveset recheck for proposal names."""
import json, os, re

WORK = os.path.expanduser("~/workspace/bannon-roster-completeness")
P = os.path.join(WORK, "parsed")
b = json.load(open(os.path.join(P, "branches.json")))
ms = json.load(open(os.path.join(P, "modelsources.json")))
moveset_keys = set(json.load(open(os.path.join(P, "moveset_registry_keys.json"))))
audit = json.load(open(os.path.join(P, "audit.json")))

int_defaults = b["integration"]["dist"]["defaults"]
int_lib = b["integration"]["dist"]["library"]
int_lib_keys = set(e.get("charKey") for e in int_lib if e.get("charKey"))
int_ms = ms["integration"]

print("=== A. Canon-name keys in integration CHAR_MODEL_DEFAULTS? ===")
canon_keys = ["VATO", "PAPA_BONES", "THE_AERIALIST", "BIG_CASH", "THE_BOULDER",
              "JUDAS_MESSIAH", "JACK_SLADE", "TOXIN", "THE_PHENOM", "DONNY_JR",
              "GUNNER", "THE_BASTARD", "DRAKE_VANE", "THE_SAINT", "THE_ALGORITHM",
              "THE_MARINE", "FINN_MAC", "GOLIATH", "THE_EXAM", "RAZOR", "GRAVE"]
for k in canon_keys:
    print(f"{k:<16} in defaults: {'Y ' + str(int_defaults[k]['url']) if k in int_defaults else 'N'}")

print()
print("=== B. Bare-name moveset recheck (proposal names + extras) ===")
for name in ["BREAKER", "EL_DORADO", "SPEED", "BLONDIE", "GREY", "SHOWOFF",
             "HIGH_CHIEF", "BULGAR", "DAWN", "TITUS", "BONES", "THE_DOGG",
             "DONNY_JR", "RONALD_SLUMP_JR", "DONALD_SLUMP_JR", "GOLIATH",
             "THE_MARINE", "THE_EXAM", "RAZOR", "GUNNER", "THE_PHENOM",
             "JACK_SLADE", "PAPA_BONES", "THE_AERIALIST", "THE_BASTARD",
             "THE_ALGORITHM", "MELISSA_KENNEDY", "KRAY_Z", "RONYE", "LA_FLAME",
             "AGENT_SMITH", "DEVON_TRUST", "RONALD_SLUMP"]:
    print(f"{name:<18} in movesets: {'Y' if name in moveset_keys else 'N'}")

print()
print("=== C. True 127 coverage (canon->model key mapping) ===")
# build canon_name-snake -> model key from integration model_sources
canon_to_model = {}
for key, m in int_ms.items():
    cn = m.get("canon_name")
    if cn:
        canon_to_model[re.sub(r"_+", "_", re.sub(r"[^A-Za-z0-9]+", "_", cn).strip("_").upper())] = key
print("canon->model map size:", len(canon_to_model))
no_model_true = []
has_model = 0
for k in sorted(moveset_keys):
    model_key = canon_to_model.get(k)
    ok = (k in int_defaults or k in int_lib_keys or
          (model_key and (model_key in int_defaults or model_key in int_lib_keys)))
    if ok:
        has_model += 1
    else:
        no_model_true.append(k)
print(f"127 moveset keys WITH a real model (either key space): {has_model}")
print(f"127 moveset keys with NO real model ({len(no_model_true)}):")
print(no_model_true)
json.dump({"has_model": has_model, "no_model_true": no_model_true,
           "canon_to_model": canon_to_model},
          open(os.path.join(P, "moveset_true_coverage.json"), "w"), indent=1)

print()
print("=== D. Base duplicate-URL library row (web-upgrade) ===")
from collections import Counter
urls = [e.get("url") for e in b["web-upgrade"]["dist"]["library"] if e.get("url")]
dups = [u for u, c in Counter(urls).items() if c > 1]
print("duplicate URLs:", dups)
for u in dups:
    for e in b["web-upgrade"]["dist"]["library"]:
        if e.get("url") == u:
            print("   ", e)
print("DONE")
