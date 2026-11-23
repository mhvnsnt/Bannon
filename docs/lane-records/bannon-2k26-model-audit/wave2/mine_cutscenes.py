#!/usr/bin/env python3
"""Wave 2 — mine the 11,898 Cutscene files in bf01 + odd paths everywhere.

1. Cutscene subfolder structure + extensions + filename patterns.
2. Person-name tokens in Cutscene paths (matched against roster names from
   the audit + stars + profile names).
3. Story-beat keywords (MyRISE/Showcase/Island/chapters).
4. Rare/odd tokens (things appearing 1-2x) — hidden content often hides there.
5. Whole-catalog odd-path scan: test/debug/dev/unused/old/backup/temp/proto.
"""
import gzip, json, re
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
cat = json.load(gzip.open(f"{BASE}/inputs/bakedfile01-catalog.json.gz", "rt"))
print(f"bf01 catalog: {len(cat)} records")

cs = [r for r in cat if r["name"].startswith("Cutscene/")]
print(f"Cutscene files: {len(cs)}")
print("extensions:", Counter(r["type"] for r in cs))
# subfolder depth 2
print("Cutscene/<sub>/ counts:")
for k, v in Counter(r["name"].split("/")[1] if "/" in r["name"][9:] else "(root)"
                    for r in cs).most_common(40):
    print(f"  {k}: {v}")

# filename token analysis
names = [r["name"] for r in cs]
# strip dirs + extension, split on _ - . and camel humps
toks = Counter()
for n in names:
    leaf = n.rsplit("/", 1)[-1].rsplit(".", 1)[0]
    for t in re.split(r"[_\-\. ]+", leaf):
        if t:
            toks[t] += 1
print(f"\ndistinct filename tokens: {len(toks)}")
print("most common tokens:", toks.most_common(40))

# --- person-name matching
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
stars = json.load(open(f"{BASE}/wave2/output/name_join_pass2.json"))
prof = json.load(open(f"{BASE}/wave2/output/profile_names.json"))
people = set()
for e in inv["entries"]:
    if e.get("name"):
        for w in re.split(r"[^A-Za-z]+", e["name"]):
            if len(w) >= 3:
                people.add(w.lower())
for u in stars["unmasked"]:
    for w in re.split(r"[^A-Za-z]+", u[2]):
        if len(w) >= 3:
            people.add(w.lower())
for p in prof:
    for fi in ("f7", "f9", "f11", "f36", "f10"):
        v = p.get(fi)
        if v and v.get("text"):
            for w in re.split(r"[^A-Za-z]+", v["text"]):
                if len(w) >= 3:
                    people.add(w.lower())
print(f"\nroster name-words: {len(people)}")
# which person words appear as tokens in cutscene paths (case-insensitive)?
path_text = "\n".join(names).lower()
hits = sorted(w for w in people if re.search(rf"(?<![a-z]){re.escape(w)}(?![a-z])", path_text))
print(f"person words appearing in Cutscene paths ({len(hits)}): {hits}")

# story keywords
print("\nstory-beat keyword counts in Cutscene paths:")
for kw in ["myrise", "showcase", "island", "story", "chapter", "episode",
           "raw", "smackdown", "nxt", "mania", "rumble", "survivor",
           "ecw", "wcw", "attitude", "bloodline", "judgment", "wyatt",
           "tutorial", "intro", "outro", "ending", "cutscene"]:
    n = sum(1 for x in names if kw in x.lower())
    print(f"  {kw}: {n}")

# rare tokens (1-2 occurrences) — potential hidden content
rare = [t for t, c in toks.items() if c <= 2 and len(t) >= 4]
print(f"\nrare tokens (<=2x, len>=4): {len(rare)}")
print(sorted(rare)[:200])

# --- whole-catalog odd paths
print("\n== whole-catalog odd-path scan ==")
odd_kws = ["test", "debug", "dev", "unused", "old", "backup", "temp",
           "proto", "placeholder", "dummy", "tbd", "todo", "wip", "draft",
           "cut", "deleted", "hidden", "secret", "easter", "sample",
           "legacy", "archive", "deprecated"]
allnames = [r["name"] for r in cat]
for kw in odd_kws:
    hits2 = [n for n in allnames if kw in n.lower()]
    if hits2:
        print(f"  {kw}: {len(hits2)} e.g. {hits2[:5]}")

# paths with no folder / weird extensions
weird_ext = Counter(r["type"] for r in cat if r["type"] in
                    ("txt", "json", "ini", "iff", "midb", "tdb", "db", "jsnd", "<noext>"))
print("\nweird-extension files:", dict(weird_ext))
for r in cat:
    if r["type"] in ("txt", "json", "ini", "iff", "midb", "tdb", "db", "jsnd", "<noext>"):
        print(f"  {r['type']}: {r['name']}")

json.dump({"cutscene_count": len(cs),
           "cutscene_subfolders": dict(Counter(
               r["name"].split("/")[1] if "/" in r["name"][9:] else "(root)" for r in cs)),
           "person_words_in_cutscenes": hits,
           "rare_tokens": sorted(rare)},
          open(f"{BASE}/wave2/output/cutscene_mine.json", "w"), indent=1)
print("\nwrote wave2/output/cutscene_mine.json")
