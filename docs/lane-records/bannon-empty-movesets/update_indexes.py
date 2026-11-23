#!/usr/bin/env python3
"""Update roster-2k26.json, index.json, gaps.md, README.md for the 8 fills."""
import json, os, statistics

WD = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WD, "out")
UPD = os.path.join(OUT, "updated")
os.makedirs(UPD, exist_ok=True)

built = json.load(open(os.path.join(OUT, "built_summary.json")))
NAMES = {249: 'Bobby "The Brain" Heenan', 374: "Paul Heyman",
         444: "Stephanie McMahon", 274: "NON PLAYABLE CHARACTER"}

# ------------------------------------------------------- roster-2k26.json
roster = json.load(open(os.path.join(WD, "ref_roster-2k26.json")))
for e in roster["wrestlers"]:
    cid = e["char_id"]
    if str(cid) in built or cid in built:
        b = built[str(cid)] if str(cid) in built else built[cid]
        if cid in NAMES:
            e["name"] = NAMES[cid]
        e["slots_assigned"] = b["slots"]
        e["curated_109_filled"] = b["curated"]
named = sum(1 for e in roster["wrestlers"] if e["name"])
roster["counts"] = {"wrestlers": 673, "named": named,
                    "unnamed": 673 - named}
roster["note"] = (
    f"{673 - named} wrestlers have no verified name yet: names live in "
    "CharacterMapping.jsfb / the Sdb string tables, neither pulled locally "
    "(SPEC \u00a75 G2/G3 follow-up). Movesets are keyed by charId; names fill "
    "in when the mapping lands. Do NOT guess names. Four names landed "
    "2026-11-22 from the model audit wave 2 (CharProfileTable.jsfb + MyGM "
    "stars table, PR #385): Bobby \"The Brain\" Heenan (249), Paul Heyman "
    "(374), Stephanie McMahon (444), and the game's own dummy label for "
    "charId 274 (NON PLAYABLE CHARACTER — not a person).")
fills = sorted(e["curated_109_filled"] for e in roster["wrestlers"])
slots_total = sum(e["slots_assigned"] for e in roster["wrestlers"])
median_fill = int(statistics.median(fills))
min_fill = fills[0]
print(f"roster: named={named} unnamed={673-named} "
      f"slots_total={slots_total} curated median={median_fill} min={min_fill}")
with open(os.path.join(UPD, "roster-2k26.json"), "w") as f:
    json.dump(roster, f, indent=1)
    f.write("\n")

# ------------------------------------------------------------- index.json
idx = json.load(open(os.path.join(WD, "ref_index.json")))
c = idx["counts"]
c["wrestlers_named"] = named
c["wrestlers_unnamed"] = 673 - named
c["slots_assigned_total"] = slots_total
c["fill_pct"] = round(100 * slots_total / c["slots_total"], 1)
c["avg_slots_per_wrestler"] = round(slots_total / 673, 1)
c["curated_109_fill_median"] = median_fill
c["curated_109_fill_min"] = min_fill
c["hand_built_movesets"] = 8
c["empty_movesets_remaining"] = 0
idx["gaps"]["wrestler_names"] = (
    f"{673 - named} of 673 roster entries are still charId-only "
    "(CharacterMapping.jsfb / Sdb string tables not pulled locally). "
    "Movesets are keyed by charId; names fill in when the mapping lands. "
    "Four names landed 2026-11-22 from the model audit wave 2 (PR #385).")
idx["gaps"]["empty_movesets"] = (
    "CLOSED 2026-11-22: all 8 charIds that shipped with 0 assigned slots "
    "(249 Heenan, 273 Ring Bell Staff, 274 NPC dummy, 276 skeleton, "
    "374 Heyman, 444 Stephanie manager, 554 Cole, 663 Patton) now have "
    "hand-built movesets from the game's shared manager/referee templates + "
    "research (see hand_built_fills). Gaps.md #12 closed with it.")
idx["hand_built_fills"] = {
    "built": "2026-11-22",
    "order": "Mars 2026-11-22 ~19:45: the 8 empty-moveset people get researched "
             "real movesets matching their characters.",
    "method": ("Base = 2K26's own shared templates (managers: charId 1238 "
               "Albano, 283 slots; referee/staff: charId 684 Mike Rome, 220 "
               "slots) — the game itself shares these movesets across "
               "managers/referees. Signature/finisher block (slots 38-47) + "
               "situation-matched slots customized per person from public "
               "research + each character's own decoded 36-vector. Every "
               "move is a NAMED record in 2k26-moves.json. Decoded vectors "
               "kept untouched; provenance recorded in each file's "
               "built_moveset block."),
    "characters": {
        "249": "Bobby \"The Brain\" Heenan — finisher Sleeper Hold 1 "
               "(Cagematch signature move; no documented finisher).",
        "374": "Paul Heyman — bulldogs + neckbreakers from his own 36-vector; "
               "no documented finisher (39 matches, mostly tags/handicaps).",
        "554": "Michael Cole — finisher Ankle Lock 1 (the \"An-Cole-Lock\", "
               "WM27); Swagger-trained leg offense.",
        "444": "Stephanie McMahon — finisher Pedigree 2; signatures DDT, "
               "Thesz press, spear, monkey flip, surfboard, slap, powerbomb.",
        "663": "Referee Chad Patton — shared referee set; sig block from his "
               "own 36-vector (one match ever, vs Jericho 2005 — he lost).",
        "273": "Ring Bell Staff 2017 — staff template; no real person.",
        "274": "NON PLAYABLE CHARACTER — dummy-slot template fill; no person, "
               "no invented name.",
        "276": "Unnamed skeleton slot — template fill; no name anywhere, "
               "stays null.",
    },
    "not_touched": ("moveset_2k26_index.json (PR #278) is verified-decoded "
                    "only — these fills are hand-built, so no entries were "
                    "added. roster_movesets.json is auto-generated by "
                    "gen_roster_movesets.cjs and does not cover these 8 "
                    "characters; left alone."),
    "report": "~/workspace/bannon-empty-movesets/REPORT.md",
}
with open(os.path.join(UPD, "index.json"), "w") as f:
    json.dump(idx, f, indent=1)
    f.write("\n")

# ----------------------------------------------------------------- gaps.md
gaps = open(os.path.join(WD, "ref_gaps.md")).read()
old12 = """## 12. One empty moveset — charId 249

CharId 249 has 0 assigned slots (a completely empty moveset in 2K26's own
data — likely a system/non-wrestler entry). Recorded as-is, not padded."""
new12 = """## 12. Empty movesets — CLOSED 2026-11-22

Eight charIds shipped with 0 assigned slots in 2K26's own data (audit wave
2): 249 Bobby Heenan, 273 Ring Bell Staff, 274 NON PLAYABLE CHARACTER
(dummy slot), 276 (unnamed skeleton), 374 Paul Heyman, 444 Stephanie
McMahon (manager slot), 554 Michael Cole, 663 Referee Chad Patton. All 8
now have hand-built movesets (Mars 2026-11-22 ~19:45): base = 2K26's own
shared manager template (charId 1238, 283 slots) or referee template
(charId 684, 220 slots), signature/finisher block + situation-matched slots
customized per person from public research + each character's own decoded
36-vector. Every move is a NAMED record in 2k26-moves.json — no invented
move IDs. Decoded vectors kept untouched; provenance in each file's
`built_moveset` block. Full per-person report:
~/workspace/bannon-empty-movesets/REPORT.md. The two dummy/skeleton slots
(274, 276) got the staff template with NO invented name."""
assert old12 in gaps
gaps = gaps.replace(old12, new12)
open(os.path.join(UPD, "gaps.md"), "w").write(gaps)

# --------------------------------------------------------------- README.md
readme = open(os.path.join(WD, "ref_README.md")).read()
old_counts = ("- **673** wrestlers \u00d7 **358** slots = 240,934 slots; "
              "**156,905 assigned (65.1%)**, ~233 per wrestler\n"
              "- **26** wrestlers with verified names (from CAK catalog "
              "character folders); **647** charId-only until the name mapping lands")
new_counts = ("- **673** wrestlers \u00d7 **358** slots = 240,934 slots; "
              f"**{slots_total:,} assigned ({round(100 * slots_total / 240934, 1)}%)**, "
              f"~{round(slots_total / 673)} per wrestler\n"
              f"- **{named}** wrestlers with verified names (26 from CAK catalog "
              "character folders + 4 from the model audit wave 2); "
              f"**{673 - named}** charId-only until the name mapping lands\n"
              "- **8 hand-built movesets** (2026-11-22): the charIds 2K26 ships "
              "with 0 slots (Heenan, Heyman, Cole, Stephanie-manager, Patton, "
              "Ring Bell Staff, NPC dummy, skeleton) now have real movesets "
              "built from the game's shared manager/referee templates + "
              "research — see `index.json` \u2192 `hand_built_fills` and each "
              "file's `built_moveset` block. Zero empty movesets remain.")
assert old_counts in readme, "README counts block not found"
readme = readme.replace(old_counts, new_counts)
open(os.path.join(UPD, "README.md"), "w").write(readme)
print("index files updated in out/updated/")
