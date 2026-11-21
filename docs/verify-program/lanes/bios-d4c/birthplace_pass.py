#!/usr/bin/env python3
"""D4c lane: birthplace pass for Section C via Wikidata P19 (place of birth).

Inputs: parsed_section_c.json (source_url per verified entry).
Steps: Wikipedia API pageprops -> wikibase_item QID (batched 50/call),
then wbgetentities claims -> P19, then resolve place QIDs to English labels.
Output: birthplaces.json {canon_number: "Place, Region, Country" | null}
Only P19 (place of birth) is used -- NOT ja.wiki hometowns.
"""
import json
import time
import urllib.parse
import urllib.request
from collections import defaultdict

LANE = "/home/hatch/workspace/bannon-verify-and-complete/lanes/bios-d4c"
d = json.load(open(f"{LANE}/parsed_section_c.json"))

UA = {"User-Agent": "BannonCanonBot/1.0 (research; contact: mhvnsnt)"}


def get_json(url):
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)


def chunk(lst, n):
    for i in range(0, len(lst), n):
        yield lst[i:i + n]


# 1. collect (n, lang, title)
by_lang = defaultdict(list)  # lang -> [(n, title)]
for n in d["bio_set"]:
    v = d["verified"].get(str(n))
    if not v or not v.get("source_url"):
        continue
    u = urllib.parse.urlparse(v["source_url"])
    lang = u.netloc.split(".")[0]
    title = urllib.parse.unquote(u.path.split("/wiki/")[1])
    by_lang[lang].append((n, title))

# 2. titles -> QIDs
qid_of = {}  # n -> QID
missing_qid = []
for lang, items in by_lang.items():
    for batch in chunk(items, 50):
        titles = "|".join(t for _, t in batch)
        url = ("https://%s.wikipedia.org/w/api.php?action=query&prop=pageprops"
               "&ppprop=wikibase_item&titles=%s&format=json"
               % (lang, urllib.parse.quote(titles)))
        data = get_json(url)
        pages = data["query"]["pages"]
        title_to_qid = {}
        for p in pages.values():
            pp = p.get("pageprops") or {}
            if "wikibase_item" in pp:
                title_to_qid[p["title"]] = pp["wikibase_item"]
        for n, t in batch:
            # API normalizes underscores/spaces; match case-insensitively on
            # the de-underscored title
            key = t.replace("_", " ")
            q = title_to_qid.get(key)
            if q is None:
                # try exact title as returned
                for tk, tv in title_to_qid.items():
                    if tk.replace("_", " ").lower() == key.lower():
                        q = tv
                        break
            if q:
                qid_of[n] = q
            else:
                missing_qid.append((n, lang, t))
        time.sleep(0.3)

print(f"QIDs resolved: {len(qid_of)}; missing: {len(missing_qid)} {missing_qid}")

# 3. QIDs -> P19 claims
p19_of = {}  # n -> place QID
for batch in chunk(sorted(qid_of), 50):
    ids = "|".join(qid_of[n] for n in batch)
    url = ("https://www.wikidata.org/w/api.php?action=wbgetentities&ids=%s"
           "&props=claims&format=json" % ids)
    data = get_json(url)
    for n in batch:
        ent = data["entities"].get(qid_of[n], {})
        claims = ent.get("claims", {}).get("P19", [])
        # prefer preferred rank, else normal; skip deprecated
        best = None
        for c in claims:
            if c.get("rank") == "deprecated":
                continue
            if best is None or c.get("rank") == "preferred":
                best = c
        if best:
            try:
                p19_of[n] = best["mainsnak"]["datavalue"]["value"]["id"]
            except (KeyError, TypeError):
                pass
    time.sleep(0.3)

print(f"P19 found: {len(p19_of)} of {len(qid_of)}")

# 4. place QIDs -> English labels (plus country via P17 for disambiguation)
place_qids = sorted(set(p19_of.values()))
labels = {}
countries = {}
for batch in chunk(place_qids, 50):
    ids = "|".join(batch)
    url = ("https://www.wikidata.org/w/api.php?action=wbgetentities&ids=%s"
           "&props=labels|claims&languages=en&format=json" % ids)
    data = get_json(url)
    for q in batch:
        ent = data["entities"].get(q, {})
        lab = ent.get("labels", {}).get("en", {})
        labels[q] = lab.get("value")
        p17 = ent.get("claims", {}).get("P17", [])
        if p17:
            try:
                countries[q] = p17[0]["mainsnak"]["datavalue"]["value"]["id"]
            except (KeyError, TypeError):
                pass
    time.sleep(0.3)

# country labels
country_qids = sorted(set(countries.values()))
country_labels = {}
for batch in chunk(country_qids, 50):
    ids = "|".join(batch)
    url = ("https://www.wikidata.org/w/api.php?action=wbgetentities&ids=%s"
           "&props=labels&languages=en&format=json" % ids)
    data = get_json(url)
    for q in batch:
        ent = data["entities"].get(q, {})
        lab = ent.get("labels", {}).get("en", {})
        country_labels[q] = lab.get("value")
    time.sleep(0.2)

out = {}
for n in d["bio_set"]:
    v = d["verified"].get(str(n))
    if not v:
        continue
    pq = p19_of.get(n)
    if not pq:
        out[str(n)] = None
        continue
    lab = labels.get(pq)
    if not lab:
        out[str(n)] = None
        continue
    cq = countries.get(pq)
    cname = country_labels.get(cq) if cq else None
    if cname and cname not in lab:
        out[str(n)] = f"{lab}, {cname}"
    else:
        out[str(n)] = lab

json.dump(out, open(f"{LANE}/birthplaces.json", "w"), ensure_ascii=False, indent=1)
found = sum(1 for v in out.values() if v)
print(f"birthplaces: {found}/{len(out)} found")
for n, v in sorted(out.items(), key=lambda kv: int(kv[0])):
    if not v:
        print("  MISSING:", n, d["verified"][n]["real_name"])
