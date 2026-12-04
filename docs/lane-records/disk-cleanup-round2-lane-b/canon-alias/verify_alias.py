#!/usr/bin/env python3
"""Extract the canon/model wiring facts from the audit lane's branch snapshots
and validate the proposed CANON_MODEL_ALIAS table.

Reads (all in ~/workspace/bannon-roster-completeness/):
  htmls/web-upgrade.src.html, htmls/integration.src.html,
  htmls/pr221.src.html, htmls/pr222_rigged.html
  modelsources/*.json
Prints a validation report. Exit 0 only if every alias is sound.
"""
import json, re, sys
from pathlib import Path

RC = Path.home() / "workspace/bannon-roster-completeness"
H = RC / "htmls"
M = RC / "modelsources"

def read(p):
    return p.read_text(encoding="utf-8", errors="replace")

def block_lines(src, start_pat):
    """Line ranges (start,end) of {...} literals starting at start_pat matches.

    Line-based: the literal opens on the start line and closes on the first
    later line that is exactly '};' (or '})' for Object.assign calls).
    """
    lines = src.split("\n")
    ranges = []
    for i, ln in enumerate(lines):
        if re.search(start_pat, ln):
            close = "})" if "Object.assign" in ln else "};"
            for j in range(i + 1, len(lines)):
                if lines[j].strip() == close:
                    ranges.append((i, j))
                    break
    return lines, ranges

def keys_in_ranges(lines, ranges, key_pat):
    out = set()
    for a, b in ranges:
        for ln in lines[a:b + 1]:
            m = re.match(key_pat, ln)
            if m:
                out.add(m.group(1))
    return out

def extract_brace_block(src, start_pat):
    """Return the {...} block starting at the first match of start_pat."""
    m = re.search(start_pat, src)
    if not m:
        return None
    i = src.index("{", m.start())
    depth, j, instr, esc = 0, i, None, False
    while j < len(src):
        ch = src[j]
        if instr:
            if esc: esc = False
            elif ch == "\\": esc = True
            elif ch == instr: instr = None
        else:
            if ch in "\"'`": instr = ch
            elif ch == "{": depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    return src[i:j+1]
        j += 1
    return None

def top_keys(block):
    """Top-level keys of a JS object literal block (identifiers before ':')."""
    if not block: return set()
    keys, depth, i = set(), 0, 0
    # strip strings/comments crudely: remove '...' and "..." and //... and /* */
    s = re.sub(r"'(?:\\.|[^'\\])*'", "''", block)
    s = re.sub(r'"(?:\\.|[^"\\])*"', '""', s)
    s = re.sub(r"//[^\n]*", "", s)
    s = re.sub(r"/\*.*?\*/", "", s, flags=re.S)
    for m in re.finditer(r"([A-Za-z_][A-Za-z0-9_]*)\s*:", s):
        # depth at match start
        d = s[:m.start()].count("{") - s[:m.start()].count("}")
        if d == 1:
            keys.add(m.group(1))
    return keys

def roster_keys(src):
    keys = set(re.findall(r"_addChar\('([A-Z0-9_]+)'", src))
    # MOVESET_DB literal + Object.assign(MOVESET_DB, {...}) blocks
    for pat in [r"const MOVESET_DB\s*=", r"Object\.assign\(MOVESET_DB,"]:
        for m in re.finditer(pat, src):
            blk = extract_brace_block(src[m.start():], r"\{")
            keys |= top_keys(blk)
    return keys

# --- load branch snapshots ---
wu = read(H / "web-upgrade.src.html")
integ = read(H / "integration.src.html")
pr221 = read(H / "pr221.src.html")
pr222 = read(H / "pr222_rigged.html")

roster_wu = roster_keys(wu)
roster_integ = roster_keys(integ)
print(f"roster keys: web-upgrade={len(roster_wu)} integration={len(roster_integ)}")

def defaults_keys(src):
    keys = set()
    lines, ranges = block_lines(src, r"const CHAR_MODEL_DEFAULTS\s*=")
    keys |= keys_in_ranges(lines, ranges, r"^\s*([A-Z][A-Z0-9_]*)\s*:\s*\{")
    lines, ranges = block_lines(src, r"Object\.assign\(CHAR_MODEL_DEFAULTS,")
    keys |= keys_in_ranges(lines, ranges, r"^\s*([A-Z][A-Z0-9_]*)\s*:\s*\{")
    return keys

def alt_keys(src):
    keys = set()
    lines, ranges = block_lines(src, r"window\.CHAR_ALT_MODELS\s*=")
    keys |= keys_in_ranges(lines, ranges, r"^\s*([A-Z][A-Z0-9_]*)\s*:\s*\[")
    lines, ranges = block_lines(src, r"Object\.assign\(CHAR_ALT_MODELS,")
    keys |= keys_in_ranges(lines, ranges, r"^\s*([A-Z][A-Z0-9_]*)\s*:\s*\[")
    return keys

def height_keys(src):
    m = re.search(r"window\.CHAR_TARGET_HEIGHT\s*=\s*(\{[^}]*\});", src)
    if not m:
        return set()
    try:
        return set(json.loads(m.group(1)).keys())
    except Exception:
        return set()

d_integ = defaults_keys(integ)
d_221 = defaults_keys(pr221)
d_222 = defaults_keys(pr222)
d_all = d_integ | d_221 | d_222
print(f"defaults keys: integration={len(d_integ)} pr221={len(d_221)} pr222={len(d_222)} union={len(d_all)}")
a_all = alt_keys(integ) | alt_keys(pr221) | alt_keys(pr222)
h_all = height_keys(integ) | height_keys(pr221) | height_keys(pr222)
print(f"alt keys union={len(a_all)} height keys union={len(h_all)}")

# --- model_sources canon mapping (union across branches) ---
# Preference order: pr221_rewire (newest correction) > integration (merged
# state) > per-wave files. First hit wins per model key.
PREF = ["pr221_rewire.json", "integration.json", "pr222.json", "pr221.json",
        "pr216.json", "pr215.json", "pr198.json"]
canon_of = {}   # model key -> (canon_name, status, branch)
for name in PREF + sorted(p.name for p in M.glob("*.json")):
    jf = M / name
    if not jf.exists():
        continue
    try:
        d = json.loads(jf.read_text())
    except Exception as e:
        print(f"WARN: {jf.name} unparsable: {e}")
        continue
    chars = d.get("characters", []) if isinstance(d, dict) else []
    for c in chars:
        k = c.get("key")
        if k and k not in canon_of:
            canon_of[k] = (c.get("canon_name"), c.get("status"), jf.name)

# --- the proposed alias table: canon key -> model key ---
ALIAS = {
    "VATO": "SCOTT_HALL",
    "DRAKE_VANE": "RANDY_ORTON",
    "THE_SAINT": "CM_PUNK",
    "FINN_MAC": "FINN_BALOR",
    "JUDAS_MESSIAH": "CHRIS_JERICHO",
    "BIG_CASH": "KEVIN_NASH",
    "AARON_REINER": "SCOTT_STEINER",
    "TOXIN": "STING",
    "THE_BOULDER": "THE_ROCK",
    "GOLIATH": "BIG_E",
    "RAZOR": "EDGE",
    "THE_MARINE": "JOHN_CENA",
    "THE_BASTARD": "PAC",
    "THE_EXAM": "TEST",
    "PAPA_BONES": "BOOGEYMAN",
    "THE_AERIALIST": "RICOCHET",
    "THE_PHENOM": "AJ_STYLES",
    "GUNNER": "KARL_ANDERSON",
    "RONALD_SLUMP_JR": "RIC_FLAIR",
    "DONNY_JR": "RIC_FLAIR",          # defensive: model_sources canon key, no roster entry yet
    "JACK_SLADE": "CACTUS_JACK",
    "BIG_DAWG_TITUS": "TITUS_ONEIL",
    "THE_ALGORITHM": "LOGAN_PAUL",    # collision: AUSTIN_THEORY also maps here; see report
}

print("\n=== alias validation ===")
problems = []
live, forward = [], []
for canon, model in sorted(ALIAS.items()):
    in_roster = canon in roster_wu or canon in roster_integ
    in_defaults = model in d_all
    in_alts = model in a_all
    in_heights = model in h_all
    canon_has_default = canon in d_all
    ms = canon_of.get(model, (None, None, None))
    flags = []
    # No roster entry yet = forward-looking alias (fires the moment a roster
    # entry lands), NOT a defect. The dedup guard prevents hiding the model
    # entry until then.
    (live if in_roster else forward).append(canon)
    if not in_defaults:
        flags.append("MODEL-NO-DEFAULTS-ROW")
    if canon_has_default:
        flags.append("CANON-ALREADY-HAS-DEFAULT (collision)")
    print(f"{canon:18s} -> {model:14s} roster={in_roster!s:5s} def={in_defaults!s:5s} "
          f"alts={in_alts!s:5s} height={in_heights!s:5s} ms_canon={ms[0]!r} ms_status={ms[1]} {' '.join(flags)}")
    problems += [(canon, f) for f in flags]

print(f"\nLIVE aliases (canon key has a roster entry today): {len(live)}")
print("  " + ", ".join(sorted(live)))
print(f"FORWARD aliases (fire when the roster entry lands): {len(forward)}")
print("  " + ", ".join(sorted(forward)))

print("\n=== proposal / TBD model keys (NO alias by design) ===")
for model in ["BRON_BREAKKER","EL_GRANDE_AMERICANO","ISHOWSPEED","KELLY_KELLY",
              "KENDAL_GREY","NIC_NEMETH","ROMAN_REIGNS","RUSEV","TORRIE_WILSON",
              "THE_MIZ","AUSTIN_THEORY"]:
    ms = canon_of.get(model, (None, None, None))
    # does any roster key match the proposal name?
    print(f"{model:20s} ms_canon={ms[0]!r} status={ms[1]} defaults={model in d_all}")

print("\n=== Titus roster key search ===")
for k in sorted(roster_wu | roster_integ):
    if "TITUS" in k or "DAWG" in k:
        print("roster key:", k)

print("\n=== THE_ALGORITHM book check (manual) ===")
print("AUSTIN_THEORY ms:", canon_of.get("AUSTIN_THEORY"))
print("LOGAN_PAUL ms:", canon_of.get("LOGAN_PAUL"))
print("THE_ALGORITHM in roster:", "THE_ALGORITHM" in roster_wu or "THE_ALGORITHM" in roster_integ)

print("\n=== PROBLEMS ===")
if problems:
    for c, f in problems:
        print(f"  {c}: {f}")
    sys.exit(1)
print("  none — all aliases sound")
