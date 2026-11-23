#!/usr/bin/env python3
"""Merge the unwired-2K26 wiring payload into a model_sources.json.

Usage: python3 merge_payload.py <base_model_sources.json> <out.json>

- Appends the 8 new characters from unwired-2k26/wiring_payload.json.
- Extends CM_PUNK (+8 model_sources, +ring2/+entrance2 attires) and
  ROMAN_REIGNS (+1 model_source, +ring2 attire). Defaults untouched.
- Output format matches the repo file exactly: json.dumps(indent=2,
  ensure_ascii=False), NO trailing newline (verified by round-trip:
  load + dump of the base file is byte-identical).
"""
import json
import sys

BASE, OUT = sys.argv[1], sys.argv[2]

with open(BASE, encoding="utf-8") as f:
    data = json.load(f)
chars = data["characters"]
by_key = {c["key"]: c for c in chars}

with open("../unwired-2k26/wiring_payload.json", encoding="utf-8") as f:
    payload = json.load(f)

# 1. New characters (append at end, payload order).
for c in payload["new_characters"]:
    assert c["key"] not in by_key, f"key collision: {c['key']}"
    chars.append(c)
    by_key[c["key"]] = c

# 2. Additions to existing characters.
for key, add in payload["add_models_to_existing_characters"].items():
    c = by_key[key]
    have = {m["glb"] for m in c["model_sources"]}
    for m in add["add_model_sources"]:
        assert m["glb"] not in have, f"duplicate glb {m['glb']} on {key}"
        c["model_sources"].append(m)
    for slot, ref in add["add_attires"].items():
        assert slot not in c["attires"], f"slot collision {key}.{slot}"
        c["attires"][slot] = ref
    assert c["default_model"] == add["existing_default_unchanged"], \
        f"default moved on {key}"

with open(OUT, "w", encoding="utf-8") as f:
    f.write(json.dumps(data, indent=2, ensure_ascii=False))

print(f"merged: {len(chars)} characters -> {OUT}")
