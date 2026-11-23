#!/usr/bin/env python3
"""Wave 2 — extract the full 40-team list from Stable_TeamsTable.jsfb.json
(team id, SDB-resolved name, member charIds with inventory names) and check
the RefereeSelect mystery value 1472790114 in both SDBs.
"""
import json

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
DEC = "/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded"
eng = json.load(open(f"{BASE}/wave2/inputs/ENG.strings.json"))
orion = json.load(open(f"{BASE}/wave2/inputs/ENG_Orion.strings.json"))
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}
prof = {p["char_id"]: p for p in json.load(open(f"{BASE}/wave2/output/profile_names.json"))}


def res(v):
    if v is None:
        return None
    if str(v) in eng:
        return eng[str(v)]
    if str(v) in orion:
        return "(ORION) " + orion[str(v)]
    return None


def flat_value(v):
    if isinstance(v, dict):
        for k in ("u16", "u32", "i32", "u8", "str"):
            if k in v:
                return v[k]
        if "table" in v:
            return flat_value(v["table"])
        if "vecTables" in v:
            return [flat_record(r) for r in v["vecTables"].get("records", [])]
        if "vecU16" in v:
            return v["vecU16"]
        if "vecU32" in v:
            return v["vecU32"]
        if "vecU8" in v:
            return v["vecU8"]
        if "fields" in v:
            return flat_record(v)
        return "<" + ",".join(sorted(v.keys())) + ">"
    if isinstance(v, list):
        return [flat_value(x) for x in v]
    return v


def flat_record(rec):
    return {k: flat_value(v) for k, v in rec.get("fields", {}).items()}


def load_records(fn):
    d = json.load(open(f"{DEC}/{fn}"))

    def find(node):
        if isinstance(node, dict):
            if "records" in node and isinstance(node["records"], list):
                return node["records"]
            for v in node.values():
                r = find(v)
                if r is not None:
                    return r
        return None

    raw = find(d["root"])
    return [flat_record(r) for r in raw] if raw is not None else [flat_record(d["root"])]


def label(cid):
    e = by_id.get(cid)
    if e is None:
        return f"?{cid}"
    if e.get("name"):
        return f"{cid} {e['name']}"
    p = prof.get(cid)
    if p and not p.get("blob"):
        for fi in ("f7", "f9", "f11", "f36", "f10"):
            v = p.get(fi)
            if v and v.get("text") and not v["text"].startswith("DUMMY"):
                return f"{cid} [{v['text']}]"
    return f"{cid} [UNNAMED]"


print("1472790114 in ENG:", repr(eng.get("1472790114")))
print("1472790114 in ORION:", repr(orion.get("1472790114")))

tt = load_records("Stable_TeamsTable.jsfb.json")
teams = []
for r in tt:
    team_id = r.get("f0")
    body = r.get("f1", {})
    name_rec = body.get("f1", {}) if isinstance(body, dict) else {}
    name = res(name_rec.get("f0")) or res(name_rec.get("f1"))
    members = []
    mlist = body.get("f2", []) if isinstance(body, dict) else []
    for m in mlist:
        if isinstance(m, dict) and "f0" in m:
            members.append(m["f0"])
    # sub-teams in f5 (list of team bodies)
    subs = []
    f5 = body.get("f5") if isinstance(body, dict) else None
    if isinstance(f5, list):
        for s in f5:
            if isinstance(s, dict):
                sname_rec = s.get("f1", {})
                sname = res(sname_rec.get("f0")) if isinstance(sname_rec, dict) else None
                smembers = [m["f0"] for m in s.get("f2", [])
                            if isinstance(m, dict) and "f0" in m]
                subs.append({"name": sname, "members": smembers})
    teams.append({"team_id": team_id, "name": name, "members": members, "sub_teams": subs})
    print(f"team {team_id}: {name!r} members={[label(m) for m in members]}"
          + (f" subs={[(s['name'], [label(m) for m in s['members']]) for s in subs]}" if subs else ""))

json.dump(teams, open(f"{BASE}/wave2/output/teams_table.json", "w"), indent=1)
print(f"\nwrote wave2/output/teams_table.json ({len(teams)} teams)")
# any team with an UNNAMED member?
print("\nteams with UNNAMED members:")
for t in teams:
    for m in t["members"]:
        e = by_id.get(m)
        if e and e["identity_status"] == "UNNAMED":
            print(f"  team {t['team_id']} {t['name']!r}: member {label(m)}")
    for s in t["sub_teams"]:
        for m in s["members"]:
            e = by_id.get(m)
            if e and e["identity_status"] == "UNNAMED":
                print(f"  team {t['team_id']} {t['name']!r} sub {s['name']!r}: member {label(m)}")
