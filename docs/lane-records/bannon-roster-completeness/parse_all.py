#!/usr/bin/env python3
"""Parse Bannon branch HTMLs + registries for the roster-completeness review.
Outputs JSON summaries to ./parsed/. Reads only; no network, no git writes.
"""
import json, os, re, sys

WORK = os.path.expanduser("~/workspace/bannon-roster-completeness")
OUT = os.path.join(WORK, "parsed")
os.makedirs(OUT, exist_ok=True)

BRANCHES = ["web-upgrade", "pr198", "pr215", "pr216", "pr221", "pr222", "integration"]

def strip_comments(text):
    """Remove // and /* */ comments, respecting '...' "..." and `...` strings."""
    out = []
    i, n = 0, len(text)
    in_str = None
    esc = False
    while i < n:
        ch = text[i]
        if in_str:
            out.append(ch)
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == in_str:
                in_str = None
            i += 1
            continue
        if ch in ("'", '"', "`"):
            in_str = ch
            out.append(ch)
            i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "/":
            # line comment: skip to newline (keep the newline)
            j = text.find("\n", i)
            if j < 0:
                break
            out.append("\n")
            i = j + 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "*":
            j = text.find("*/", i + 2)
            if j < 0:
                break
            i = j + 2
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def brace_match(text, start_idx, open_ch, close_ch):
    """Return (inner_text, end_idx) for the balanced block starting at start_idx
    (index of the open char). Strings incl. backticks are respected."""
    depth = 0
    i = start_idx
    n = len(text)
    in_str = None
    esc = False
    while i < n:
        ch = text[i]
        if in_str:
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == in_str:
                in_str = None
        else:
            if ch in ("'", '"', "`"):
                in_str = ch
            elif ch == open_ch:
                depth += 1
            elif ch == close_ch:
                depth -= 1
                if depth == 0:
                    return text[start_idx + 1:i], i
        i += 1
    raise ValueError("unbalanced")

def extract_block(html, marker, open_ch, close_ch):
    idx = html.find(marker)
    if idx < 0:
        return None
    o = html.find(open_ch, idx)
    inner, _ = brace_match(html, o, open_ch, close_ch)
    return inner

def parse_defaults(inner):
    # entries: KEY: { ... url:'...' ... } — field order varies; url may be null
    entries = []
    for m in re.finditer(r"([A-Z][A-Z0-9_]*)\s*:\s*\{([^{}]*)\}", inner):
        key, body = m.group(1), m.group(2)
        um = re.search(r"url\s*:\s*'([^']*)'", body)
        nm = re.search(r"name\s*:\s*'([^']*)'", body)
        entries.append({"key": key,
                        "url": um.group(1) if um else None,
                        "name": nm.group(1) if nm else None})
    return entries

def parse_library(inner):
    entries = []
    for m in re.finditer(r"\{([^{}]*)\}", inner):
        body = m.group(1)
        if "name" not in body and "url" not in body:
            continue
        nm = re.search(r"name\s*:\s*'((?:[^'\\]|\\.)*)'", body)
        um = re.search(r"url\s*:\s*(?:'([^']*)'|null)", body)
        ck = re.search(r"charKey\s*:\s*'([^']*)'", body)
        entries.append({
            "name": nm.group(1) if nm else None,
            "url": um.group(1) if um else None,
            "charKey": ck.group(1) if ck else None,
            "builtin": "builtin" in body,
            "raw": body.strip()[:200],
        })
    return entries

def parse_movesetdb(inner):
    keys = []
    for m in re.finditer(r"^  ([A-Z][A-Z0-9_]*)\s*:\s*\{", inner, re.M):
        keys.append(m.group(1))
    return keys

results = {}
for b in BRANCHES:
    html = open(os.path.join(WORK, "htmls", b + ".html"), encoding="utf-8", errors="replace").read()
    src = open(os.path.join(WORK, "htmls", b + ".src.html"), encoding="utf-8", errors="replace").read()
    rec = {}
    for label, doc in (("dist", html), ("src", src)):
        doc = strip_comments(doc)
        d_inner = extract_block(doc, "const CHAR_MODEL_DEFAULTS", "{", "}")
        l_inner = extract_block(doc, "const MODEL_LIBRARY", "[", "]")
        m_inner = extract_block(doc, "const MOVESET_DB", "{", "}")
        d_entries = parse_defaults(d_inner) if d_inner else []
        l_entries = parse_library(l_inner) if l_inner else []
        m_keys = parse_movesetdb(m_inner) if m_inner else []
        # duplicates in defaults (JS last-wins)
        seen = {}
        dups = []
        for e in d_entries:
            if e["key"] in seen:
                dups.append(e["key"])
            seen[e["key"]] = e
        rec[label] = {
            "defaults_entries": len(d_entries),
            "defaults_unique": len(seen),
            "defaults_dups": sorted(set(dups)),
            "defaults": {k: v for k, v in seen.items()},
            "library_entries": len(l_entries),
            "library": l_entries,
            "movesetdb_keys": m_keys,
            "movesetdb_count": len(m_keys),
        }
    results[b] = rec
    print(f"{b}: dist defaults {rec['dist']['defaults_unique']} unique "
          f"({rec['dist']['defaults_entries']} rows, dups={rec['dist']['defaults_dups']}) | "
          f"library {rec['dist']['library_entries']} | movesetdb {rec['dist']['movesetdb_count']} | "
          f"src defaults {rec['src']['defaults_unique']} | src library {rec['src']['library_entries']}")

json.dump(results, open(os.path.join(OUT, "branches.json"), "w"), indent=1)
print("wrote parsed/branches.json")

# ---- model_sources per branch ----
ms = {}
for b in BRANCHES:
    d = json.load(open(os.path.join(WORK, "modelsources", b + ".json")))
    chars = d["characters"]
    rec = {}
    for c in chars:
        rec[c["key"]] = {
            "canon_name": c.get("canon_name"),
            "name": c.get("name"),
            "status": c.get("status"),
            "default_model": c.get("default_model"),
            "legacy_default": c.get("legacy_default"),
            "proc": c.get("proc"),
            "attires": {k: v.get("glb") for k, v in (c.get("attires") or {}).items()},
            "model_sources": c.get("model_sources"),
        }
    ms[b] = rec
    print(f"modelsources {b}: {len(rec)} characters")
json.dump(ms, open(os.path.join(OUT, "modelsources.json"), "w"), indent=1)

# ---- diffs vs web-upgrade ----
base = set(ms["web-upgrade"].keys())
for b in ["pr198", "pr215", "pr216", "pr221", "pr222", "integration"]:
    added = sorted(set(ms[b].keys()) - base)
    print(f"{b} adds vs web-upgrade ({len(added)}): {added}")

# ---- roster_movesets.json sets ----
rm = json.load(open(os.path.join(WORK, "docs", "roster_movesets.json")))
print("roster_movesets sets:", len(rm["sets"]), "| generated:", rm.get("generated"))
json.dump(sorted(rm["sets"].keys()), open(os.path.join(OUT, "moveset_registry_keys.json"), "w"), indent=1)

# ---- roster.json (59) ----
roster = json.load(open(os.path.join(WORK, "docs", "roster-integration.json")))
print("roster.json entries:", len(roster))
json.dump(roster, open(os.path.join(OUT, "roster59.json"), "w"), indent=1)

# ---- mapping_481 ----
m481 = json.load(open(os.path.join(WORK, "docs", "mapping_481.json")))
json.dump(m481, open(os.path.join(OUT, "mapping481.json"), "w"), indent=1)
print("mapping481 entries:", len(m481))

# ---- mapping_roster (PR #172 stale baseline) ----
mr = json.load(open(os.path.join(WORK, "docs", "mapping_roster.json")))
print("mapping_roster entries:", len(mr))
json.dump(mr, open(os.path.join(OUT, "mapping_roster59.json"), "w"), indent=1)
print("DONE")
