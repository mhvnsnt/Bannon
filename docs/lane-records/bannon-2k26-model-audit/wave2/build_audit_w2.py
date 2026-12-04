#!/usr/bin/env python3
"""Wave 2 — build deliverables/assets/data/2k26-model-audit-w2.json.

Starts from audit_w1.json (936 entries) and applies the wave-2 findings:
 - stars join: 205 first-name-only -> full names (name_join_pass2.json)
 - profile join: 38 unnamed -> names; 21 still-first -> fuller/era names
 - profile data: height_cm, weight_lbs, social handle, all name fields
 - profile class: named / dummy / blob / skeleton / partial_dummy /
   handle_only / real_body / other / entrance_no_name
 - moveset cluster id (multi-member clusters only) + empty-moveset flag
 - finisher leads for 106/1014/1015/264/418/983/822
 - NEW 937th entry: charId 65535 (profile blob row the wave-1 inventory missed)
Does NOT touch audit_w1.json. Does NOT change slugs (Bannon wiring keys on
them); updates name + identity_status and records everything in "wave2".
"""
import json, copy

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
W2 = f"{BASE}/wave2"
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
prof = {p["char_id"]: p for p in json.load(open(f"{W2}/output/profile_names.json"))}
stars = json.load(open(f"{W2}/output/name_join_pass2.json"))
pjoin = json.load(open(f"{W2}/output/profile_name_join.json"))
census = json.load(open(f"{W2}/output/noname_census.json"))
clusters = json.load(open(f"{W2}/output/moveset_clusters.json"))
empty_ms = set(json.load(open(f"{W2}/output/empty_movesets.json"))["empty_movesets"])

stars_full = {u[0]: u[2] for u in stars["unmasked"]}
stars_disagree = {d[0]: d[2] for d in stars["disagree"]}
prof_named = {u["char_id"]: u for u in pjoin["unnamed_new_named_by_profile"]}
prof_fuller = {u["char_id"]: u for u in pjoin["still_first_full_from_profile"]}
prof_disagree = {d["char_id"]: d for d in pjoin["stars_profile_disagree"]}
dummy_set = set(pjoin["unnamed_new_dummy"])
blob_set = set(pjoin["unnamed_new_blob"])
noname_set = set(pjoin["unnamed_new_no_name"])
skel = set(census["skeleton"])
pdummy = {x[0] for x in census["partial_dummy"]}
handle = {x[0]: x[1] for x in census["handle_only"]}
realbody = {x[0] for x in census["real_body"]}
other_noname = {x[0] for x in census["other"]}

# moveset cluster lookup: charId -> cluster sig (multi-member only)
cluster_of = {}
for sig, members in clusters.items():
    for m in members:
        cluster_of[m] = sig

FINISHER_LEADS = {
    106: "finisher move 50670 shared only with Randy Orton (161/1411/1415) — Orton-linked lead, not proof",
    1014: "finishers 51032/42889/50165 shared only with Piper Niven (969) as finisher user — Piper-linked lead",
    1015: "finishers 50585/50145 shared with Omos (975) as finisher user — Omos-linked lead (210cm/350lbs giant body)",
    264: "finishers 58215/50825/45160 shared with Brock Lesnar (343/1423); move 54742 used by NO other charId — exclusive '01 finisher",
    418: "finishers 51302/50416 shared with Triple H (102/1113) — confirms HHH '08",
    983: "finishers 45120/58108/45214 shared with Doink the Clown (978) — confirms second Doink slot",
    822: "finishers 45145/45223 shared with Vikingo (1504); 50383/50779 unique — high-flyer moveset (Ricochet link per parent finding)",
    194: "finishers 50809/58060/58503 shared with Asuka (621); move 39947 used by NO other charId",
    257: "slot-47 finisher 50603 shared with Ridge Holland (992)",
    1252: "slot-40 finisher 45261 shared with Cruz Del Toro (930) + Nathan Frazer (1055)",
}


def profile_name_fields(p):
    if p is None or p.get("blob"):
        return None
    out = {}
    for fi in ("f7", "f8", "f9", "f10", "f11", "f12", "f36"):
        v = p.get(fi)
        if v and v.get("text"):
            out[fi] = v["text"]
    return out or None


def profile_class(cid, e):
    p = prof.get(cid)
    if p is None:
        return "no_profile_row"
    if p.get("blob"):
        return "blob_empty_profile"
    f7 = (p.get("f7") or {}).get("text") or ""
    if f7.startswith("DUMMY"):
        return "dummy_profile"
    if cid in dummy_set:
        return "dummy_profile"
    if cid in skel:
        return "skeleton_no_data"
    if cid in pdummy:
        return "partial_dummy"
    if cid in handle:
        return "handle_only"
    if cid in realbody:
        return "real_body_no_name"
    if cid in other_noname:
        return "other_no_name"
    if e.get("category") in ("unnamed_intro_record", "intro_record"):
        return "entrance_record_no_name"
    if profile_name_fields(p):
        return "named"
    return "nested_no_name"


entries = []
n_stars_named = n_prof_named = n_prof_fuller = 0
for e in inv["entries"]:
    e = copy.deepcopy(e)
    cid = e["char_id"]
    p = prof.get(cid)
    w2 = {}
    # profile data
    if p is not None:
        w2["profile_class"] = profile_class(cid, e)
        if p.get("height_cm") is not None:
            w2["height_cm"] = p["height_cm"]
        if p.get("weight_lbs") is not None:
            w2["weight_lbs"] = p["weight_lbs"]
        nf = profile_name_fields(p)
        if nf:
            w2["profile_names"] = nf
            if "f12" in nf:
                w2["social_handle"] = nf["f12"]
    else:
        w2["profile_class"] = "no_profile_row"
    # moveset cluster + empty flag
    if cid in cluster_of:
        w2["moveset_cluster"] = cluster_of[cid]
        w2["moveset_cluster_size"] = len(clusters[cluster_of[cid]])
    if cid in empty_ms:
        w2["moveset_empty"] = True
    if cid in FINISHER_LEADS:
        w2["finisher_lead"] = FINISHER_LEADS[cid]
    # stars naming
    if cid in stars_full:
        w2["previous_name"] = e.get("name")
        w2["wave2_name_source"] = "stars_mygm_f3_f5"
        e["name"] = stars_full[cid]
        if e["identity_status"] == "FIRST_NAME_ONLY":
            e["identity_status"] = "NAMED"
        n_stars_named += 1
    if cid in stars_disagree:
        w2["stars_corrects_inventory_name"] = stars_disagree[cid]
    # profile naming (unnamed -> named)
    if cid in prof_named:
        w2["previous_name"] = e.get("name")
        w2["wave2_name_source"] = "char_profile_table_f7_f36"
        e["name"] = prof_named[cid]["profile_name"].replace("\n", " ").strip()
        if e["identity_status"] == "UNNAMED":
            e["identity_status"] = "NAMED"
        n_prof_named += 1
    # profile fuller/era names for still-first-only
    # 4 of the 21 are genuinely NEW person names (not era labels) -> NAMED
    NEW_PERSON_NAMES = {454, 1250, 1251, 1504}
    if cid in prof_fuller:
        full = prof_fuller[cid]["full"].replace("\n", " ").strip()
        w2["profile_display_name"] = full
        n_prof_fuller += 1
        if cid in NEW_PERSON_NAMES:
            w2["previous_name"] = e.get("name")
            w2["wave2_name_source"] = "char_profile_table_f7_f36"
            e["name"] = full
            if e["identity_status"] == "FIRST_NAME_ONLY":
                e["identity_status"] = "NAMED"
            n_prof_named += 1
    if cid in prof_disagree:
        w2["profile_era_name"] = prof_disagree[cid]["profile"].replace("\n", " ").strip()
    e["wave2"] = w2
    entries.append(e)

# --- 937th entry: charId 65535 (profile blob row missed by wave 1)
base_65528 = copy.deepcopy(next(e for e in inv["entries"] if e["char_id"] == 65528))
e35 = base_65528
e35["char_id"] = 65535
e35["name"] = None
e35["slug"] = None
e35["short_name_only"] = False
e35["in_profiles"] = True
e35["has_moveset"] = False
e35["moveset_file"] = None
e35["moveset_slots_assigned"] = None
e35["has_titantron"] = False
e35["titantron_slugs"] = []
e35["titantron_years"] = []
e35["in_myGM"] = False
e35["identity_status"] = "UNNAMED"
e35["proposed_use"] = "SYSTEM_SLOT"
e35["proposed_working_label"] = "65535 sentinel (null code)"
e35["treatment"] = {"bio_basis": "System slot: the 65535/-1 null code itself. "
                    "Profile row exists (6-byte blob, no body). Not a person.",
                    "numerology": "n/a", "astrology": "n/a"}
e35["wave2"] = {"profile_class": "blob_empty_profile",
                "wave2_note": "NEW in wave 2: profile-table row the wave-1 "
                              "inventory missed. 65535 is the null/None code "
                              "(14,002 occurrences as a null value in "
                              "EntranceListData)."}
entries.append(e35)

# --- summary
from collections import Counter
named = sum(1 for e in entries if e["identity_status"] == "NAMED")
first = sum(1 for e in entries if e["identity_status"] == "FIRST_NAME_ONLY")
unnamed = sum(1 for e in entries if e["identity_status"] == "UNNAMED")
unnamed_ms = sum(1 for e in entries if e["identity_status"] == "UNNAMED" and e["has_moveset"])
summary = {
    "total_char_ids": len(entries),
    "named": named,
    "first_name_only": first,
    "unnamed": unnamed,
    "unnamed_with_moveset": unnamed_ms,
    "wave2_stars_unmasked": n_stars_named,
    "wave2_profile_unmasked": n_prof_named,
    "wave2_profile_fuller_names": n_prof_fuller,
    "wave1": {"total_char_ids": 936, "named": 257, "first_name_only": 278,
              "unnamed": 401, "unnamed_with_moveset": 178},
    "profile_classes": dict(Counter(e["wave2"]["profile_class"] for e in entries)),
    "moveset_clusters_multi": len(clusters),
    "movesets_in_multi_clusters": sum(len(v) for v in clusters.values()),
    "empty_movesets": sorted(empty_ms),
}
out = {
    "meta": {
        "wave": 2,
        "date": "2026-11-22",
        "based_on": "audit_w1.json (936 entries) + wave-2 joins",
        "sources": [
            "GMMode_stars.jsfb.json (MyGM stars table: f3 first name, f5 last name)",
            "CharProfileTable.jsfb (922 profiles: f7-f12/f36 SDB name ids, f6 height, f17 weight)",
            "ENG.sdb + ENG_Orion.sdb decoded strings (PR #227)",
            "CharMoveSetDataTable.jsfb via movesets_raw.json (673 movesets)",
            "Stable_TeamsTable.jsfb.json (40 teams)",
            "bf01/bf02/bf50 catalogs",
        ],
        "note": "Slugs NOT changed (Bannon wiring keys on them). Names updated "
                "where wave 2 verified a full name; previous name kept in "
                "wave2.previous_name. Canon names remain Mars's call only.",
    },
    "summary": summary,
    "entries": entries,
}
json.dump(out, open(f"{BASE}/deliverables/assets/data/2k26-model-audit-w2.json", "w"), indent=1)
print(f"entries: {len(entries)}; named={named} first={first} unnamed={unnamed} "
      f"unnamed_with_moveset={unnamed_ms}")
print(f"stars unmasked: {n_stars_named}; profile unmasked: {n_prof_named}; "
      f"profile fuller: {n_prof_fuller}")
print("profile classes:", summary["profile_classes"])
print("wrote deliverables/assets/data/2k26-model-audit-w2.json")
