#!/usr/bin/env python3
"""Structural matching of WE 1.8.1 types (Cpp2IL diffable-cs) against 1.8.0 shapes.
Parses field declarations (type, name, array size from 'new T[N]' initializers
or [N] where present) and method signatures per type in Assembly-CSharp.
"""
import os, re, glob, json

BASE = "/home/hatch/workspace/mdickie-181-dump/cpp2il_diffable/DiffableCs/Assembly-CSharp"

# field line forms in diffable-cs:
#   public Animator DNFHBKLAHHL; //Field offset: 0x168
#   public int[] ENLNECGAHEM = new int[11];  (initializers are usually NOT shown in diffable-cs)
# diffable-cs typically shows: <access> <type> <name>; //Field offset: 0x..
FIELD_RE = re.compile(r'^\s*(?:public|private|protected|internal)\s+(?:static\s+)?([\w\.\[\]<>]+)\s+(\w+)\s*(?:=.*?)?;\s*//Field offset: 0x([0-9A-Fa-f]+)')
METHOD_RE = re.compile(r'^\s*(?:public|private|protected|internal)\s+(?:static\s+)?(?:[\w\.\[\]<>]+\s+)?(\w+)\s*\(([^)]*)\)')

def parse_file(path):
    fields, methods = [], []
    with open(path, errors="replace") as f:
        for line in f:
            m = FIELD_RE.match(line)
            if m:
                t = m.group(1).replace("Int32", "int").replace("Single", "float")
                fields.append({"type": t, "name": m.group(2), "offset": m.group(3)})
                continue
            m = METHOD_RE.match(line)
            if m and m.group(1) not in ("if", "for", "while", "switch", "return", "foreach"):
                methods.append({"name": m.group(1), "params": m.group(2).strip()})
    return fields, methods

types = {}
for path in glob.glob(os.path.join(BASE, "*.cs")):
    tname = os.path.basename(path)[:-3]
    fields, methods = parse_file(path)
    types[tname] = {"file": path, "fields": fields, "methods": methods,
                    "n_methods": len(methods), "n_fields": len(fields)}

print(f"types parsed: {len(types)}")
print(f"total methods: {sum(t['n_methods'] for t in types.values())}")
print(f"total fields: {sum(t['n_fields'] for t in types.values())}")

# --- wrestler-class shape (1.8.0 DFOGOCNBECG) ---
# Animator field + Vector3[] x2 + GameObject[] + Material[] x3 + many int[]/float[] arrays
def score_wrestler(t):
    f = t["fields"]
    has_anim = any(x["type"] == "Animator" for x in f)
    n_vec3 = sum(1 for x in f if x["type"] == "Vector3[]")
    n_go = sum(1 for x in f if x["type"] == "GameObject[]")
    n_mat = sum(1 for x in f if x["type"] == "Material[]")
    n_intarr = sum(1 for x in f if x["type"] == "int[]")
    n_floatarr = sum(1 for x in f if x["type"] == "float[]")
    return (has_anim, n_vec3, n_go, n_mat, n_intarr, n_floatarr)

print("\n== Wrestler-class candidates (Animator + Vector3[]>=2 + GameObject[] + Material[]>=2) ==")
for name, t in sorted(types.items(), key=lambda kv: -kv[1]["n_methods"]):
    has_anim, n_vec3, n_go, n_mat, n_intarr, n_floatarr = score_wrestler(t)
    if has_anim and n_vec3 >= 2:
        print(f"{name}: methods={t['n_methods']} fields={t['n_fields']} "
              f"Vec3[]={n_vec3} GameObj[]={n_go} Mat[]={n_mat} int[]={n_intarr} float[]={n_floatarr}")

# --- Character-class shape: int[] fields incl. 17/9/7 sizes + bodyMass/muscleMass floats ---
print("\n== Types with int[] fields AND float bodyMass/muscleMass-like floats ==")
for name, t in types.items():
    f = t["fields"]
    intarrs = [x for x in f if x["type"] == "int[]"]
    floats = [x["name"] for x in f if x["type"] == "float"]
    if len(intarrs) >= 4 and any("Mass" in n or "mass" in n for n in floats):
        print(f"{name}: methods={t['n_methods']} int[]={[x['name'] for x in intarrs]} floats={floats}")

# --- clip-table class: static float[] x2 + static string methods ---
print("\n== Types with >=2 static float[] fields (clip-length table candidate) ==")
for path in glob.glob(os.path.join(BASE, "*.cs")):
    with open(path, errors="replace") as f:
        txt = f.read()
    stat_float_arr = re.findall(r'static\s+(?:float|Single)\[\]\s+(\w+)', txt)
    if len(stat_float_arr) >= 2:
        print(f"{os.path.basename(path)[:-3]}: static float[] = {stat_float_arr}")

# --- random helper: static int methods with (int,int) params ---
print("\n== Types with static int (int,int) methods (random-helper candidate) ==")
for name, t in types.items():
    hits = [m for m in t["methods"] if re.search(r'\bint\b', m["params"]) and len(re.findall(r'\bint\b', m["params"])) >= 2]
    if hits:
        print(f"{name}: {[(m['name'], m['params']) for m in hits][:6]}")

# --- save full inventory for later use ---
inv = {name: {"methods": t["n_methods"], "fields": t["n_fields"]} for name, t in types.items()}
with open("/home/hatch/workspace/mdickie-181-native/notes/type-inventory.json", "w") as f:
    json.dump(inv, f, indent=1, sort_keys=True)
print("\ntype-inventory.json written")
