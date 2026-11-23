#!/usr/bin/env python3
"""Generate docs/2K26-MODEL-AUDIT.md from output/audit_w1.json.

Tables are generated from the JSON so no charId/number is transcribed by hand.
Prose sections carry the verified wave-1 numbers; re-check them against the
summary block in audit_w1.json if the audit is re-run.
"""
import json

W = "/home/hatch/workspace/bannon-2k26-model-audit"
a = json.load(open(f"{W}/output/audit_w1.json"))
E = a["entries"]
S = a["summary"]
by_id = {x["char_id"]: x for x in E}


def canon_label(x):
    b = x["treatment"].get("bio_basis", "")
    if b.startswith("Canon character (Mars-approved): "):
        return b[len("Canon character (Mars-approved): "):]
    if b.startswith("Book character: "):
        return b[len("Book character: "):] or "(none in coverage)"
    if b.startswith("Canon #"):
        return b
    if b.startswith("Own character"):
        return "own character — name TBD (Mars's call)"
    if b.startswith("Mick Foley the man"):
        return "Foley the man — name TBD (Mars's call)"
    return b


def yn(v):
    return "yes" if v else "no"


# ---- canon table (43) ----
canon_rows = []
for x in E:
    if x["proposed_use"] == "CANON_CHARACTER":
        canon_rows.append(
            "| %d | %s | %s | %s | %s |" % (
                x["char_id"], x["name"] or "—", canon_label(x),
                x["model_status"], yn(x["wired_in_bannon"])))
canon_tbl = "\n".join(canon_rows)

# ---- existing table (19) ----
exist_rows = []
for x in E:
    if x["proposed_use"] == "EXISTING_CHARACTER":
        keys = ", ".join(w["bannon_key"] for w in x["wired"])
        stock = yn(any(w.get("has_stock_2k26") for w in x["wired"]))
        exist_rows.append("| %d | %s | %s | %s | %s |" % (
            x["char_id"], x["name"] or "—", keys, stock, x["model_status"]))
exist_tbl = "\n".join(exist_rows)

# ---- new named table (118) ----
new_named_rows = []
for x in E:
    if x["proposed_use"] == "NEW_CHARACTER" and x["identity_status"] == "NAMED":
        new_named_rows.append("| %d | %s | %d | %s | %s |" % (
            x["char_id"], x["name"], x["proposed_bannon_number"],
            yn(x["has_moveset"]), yn(x["has_titantron"])))
new_named_tbl = "\n".join(new_named_rows)

# ---- referees table (25) ----
ref_rows = []
for x in E:
    if x["proposed_use"] == "REFEREE":
        ref_rows.append("| %d | %s | %d | %s | %s |" % (
            x["char_id"], x["name"], x["proposed_bannon_number"],
            x["model_status"], yn(x["has_moveset"])))
ref_tbl = "\n".join(ref_rows)

# ---- staff table (7) ----
staff_rows = []
for x in E:
    if x["proposed_use"] == "BACKGROUND_STAFF":
        staff_rows.append("| %d | %s | %d | %s | %s |" % (
            x["char_id"], x["name"], x["proposed_bannon_number"],
            x["model_status"], yn(x["has_moveset"])))
staff_tbl = "\n".join(staff_rows)

# ---- persona groups table (47) ----
pg_rows = []
for g, gd in sorted(a["persona_groups"].items()):
    leader = by_id[gd["leader"]]
    members = ", ".join(str(m["char_id"]) for m in gd["members"])
    pg_rows.append("| %s | %d %s | %d | %s |" % (
        g, gd["leader"], leader["name"] or "—", len(gd["members"]), members))
pg_tbl = "\n".join(pg_rows)

doc = f"""# WWE 2K26 Full Model Audit — Wave 1

**Date:** 2026-11-22. **Snapshot:** 2K26 v1.06 (FitGirl repack, 14 CAKs).
**Machine-readable mapping:** `assets/data/2k26-model-audit-w1.json` (936 entries, one per charId).
**Hidden finds:** `docs/2K26-HIDDEN-FINDS.md`.

Mars's order (2026-11-22): go through ALL the WWE 2K26 files — every model,
every persona, hidden models included — and map who can be who. Every unnamed
character gets USED: named for his universe, numbered, given numerology, given
a moveset. Down to the referees. Background characters with 3D models too:
Adam Pearce, the general managers, the trainers, all of them.

**Canon names are Mars's call only.** This audit PROPOSES who-can-be-who and
proposes working labels + proposed Bannon numbers. It assigns NO canon names.
Every proposed name goes to Mars for approval before assignment. Numerology
and astrology are NOT invented here — they are computed at naming from the
approved canon name.

## Headline counts

| Population | Count |
|---|---|
| charIds in the 2K26 character table | 936 |
| Distinct person-characters proposed | 591 |
| — canon characters (Mars-approved / book-mapped) | 43 |
| — already wired in Bannon (no canon name yet) | 19 |
| — new characters proposed | 497 |
| — referees | 25 |
| — background staff | 7 |
| Persona/era variants (wire as attires, not new characters) | 72 |
| Faction records (tag teams / stables) | 14 |
| Entrance/intro records | 51 |
| CAW/MyRISE template slots | 200 |
| System-adjacent slots (near the 65535 sentinel) | 7 |
| Non-person slot (a taunt) | 1 |
| Persona groups | 47 groups / 120 charIds |
| Proposed new Bannon numbers | 482–1010 (529 numbers) |
| charIds with a 2K26 moveset record | 673 |
| charIds with a titantron | 225 |
| charIds in MyGM | 479 |
| charIds with a profile record | 921 |
| charIds already wired in Bannon | 66 (40 with a stock 2K26 model) |

## What wave 1 covers — and what it doesn't

Wave 1 covers the files in hand: the PR #234 stock audit (936 charIds) and the
bf01/bf02/bf50 catalogs (52,119 files). Model status breaks down as:

| Model status | charIds | Meaning |
|---|---|---|
| IN-HAND | 40 | .mcd extracted — convertible now |
| IN-CATALOGUED-CAK | 2 | files listed in a catalogued CAK, not extracted |
| TIER-4 | 894 | .mcd lives in a CAK we do not hold yet |

**894 of 936 models are Tier-4 gated.** The stock wrestler models live in
bf51/bf52/bf56/bf57/bf60/bf61/bf80/bf90/bf100 — bf51 is corrupt in the FitGirl
repack as authored (md5-verified; re-downloading won't help) and bf52/60/61/80
sit behind it in fg-01's solid block; fg-02's three CAKs and bf100 need the
Oracle disk expansion. Recovery is the DODI repack (expansion-gated) and the
pre-extracted hunt (find 2K26 content already decrypted online). Wave 1 maps
the PEOPLE from the data tables; wave 2 lands their MODELS as the CAKs arrive.

The 40 in-hand models are: 10 current wrestlers (CM Punk, Jey Uso, Roman
Reigns, Alexa Bliss, Nia Jax, Liv Morgan, Bianca Belair, Iyo Sky, Rhea Ripley,
Cody Rhodes), 24 referees, and 6 staff (Michael Cole, Corey Graves, Mike Rome,
Wade Barrett, Booker T, Ring Bell Staff). 39 of the 40 are already wired in
Bannon — the one exception is Referee F 00 (charId 260). The 2
in-catalogued-CAK entries are the Taunt (192) and Referee F 2 00 (261, five
referee variants listed in bf01's catalog, never extracted — the cheapest model
recovery in the audit).

## Identity: who the 936 are

| Identity status | Count | With moveset |
|---|---|---|
| NAMED (full name in the data) | 257 | — |
| FIRST_NAME_ONLY (MyGM short name only) | 278 | 278 (all of them) |
| UNNAMED (no name at all) | 401 | 178 |

Only 257 charIds carry a full name in the files in hand. 278 more are known by
first name only — these are very likely the general managers, trainers, and
backstage figures (Adam = Adam Pearce, Ava = Ava Raine, Nick = Nick Aldis are
the strong reads from the current WWE backstage lineup), plus era variants of
named wrestlers (the "seth"/"shawn"/"randy" short-name groups are probably the
same people as the full-name Seth Rollins / Shawn Michaels / Randy Orton
groups — a grouping artifact, flagged, not merged without confirmation).
Their full names live in the encrypted ENG.sdb: PR #227 decoded 714,104
strings, but the charId name join is still open. **The SDB name join is the
single highest-value unlock for this audit** — it unmasks 278 first-name-only
slots and 401 unnamed ones in one pass.

## Proposed use — the who-can-be-who mapping

Every charId gets exactly one proposed use. Rules:

- **CANON_CHARACTER** — maps to a Mars-approved canon character or a book
  character (coverage STOCK verdict, mapping_481 identity, a wired Bannon
  character with a canon name, or a Mars-confirmed override). No new number.
- **EXISTING_CHARACTER** — already wired in Bannon under a Bannon key, no canon
  name assigned yet (Mars's call). The 2K26 stock model is an upgrade path when
  Tier 4 lands. No new number.
- **NEW_CHARACTER** — a real person with no Bannon character yet. Gets a
  proposed Bannon number (482+, in charId order) and a full-treatment proposal
  (bio basis, moveset source, entrance). Canon name is Mars's call.
- **PERSONA_ATTIRE** — a persona/era variant of another charId. Wires as an
  attire of the leader's character, not a new character. No new number.
- **REFEREE / BACKGROUND_STAFF** — real officials and staff. Each gets a
  proposed number and a moveset (2K26 record where one exists, official/staff
  archetype otherwise).
- **FACTION_RECORD / ENTRANCE_RECORD / CAS_TEMPLATE / SYSTEM_SLOT /
  NON_PERSON** — not people. No number. Factions map to faction data;
  entrances map to entrance data; templates are build material for the 112
  CAS-fallback program; system slots are wave-2 investigation.

| Proposed use | Count | With moveset | With titantron |
|---|---|---|---|
| CANON_CHARACTER | 43 | 43 | 37 |
| EXISTING_CHARACTER | 19 | 19 | 18 |
| NEW_CHARACTER | 497 | 422 | 118 |
| PERSONA_ATTIRE | 72 | 72 | 28 |
| REFEREE | 25 | 11 | 0 |
| BACKGROUND_STAFF | 7 | 5 | 1 |
| FACTION_RECORD | 14 | 0 | 14 |
| ENTRANCE_RECORD | 51 | 0 | 9 |
| CAS_TEMPLATE | 200 | 100 | 0 |
| SYSTEM_SLOT | 7 | 0 | 0 |
| NON_PERSON | 1 | 1 | 0 |

## Canon characters (43)

charId, 2K26 name, canon/book character, model status, already wired in Bannon.

| charId | 2K26 name | Canon / book character | Model | Wired |
|---|---|---|---|---|
{canon_tbl}

Notes:

- **Chyna (839) and Stephanie McMahon (147)** are both in 2K26 stock (Stephanie
  as EXISTING_CHARACTER, Chyna as EXISTING_CHARACTER with a Chyna 97 persona).
  They are the two halves of the Melissa Kennedy blend (Stephanie with a
  Chyna-type build, body-morphed) — both models are Tier-4 gated.
- **Abyss (1347) and The Great Khali (419)** were split from The Titan
  (Crevice) by Mars on 2026-11-21 — each is his own character now, canon name
  TBD. The coverage data still maps both to "Titan" (pre-split, stale); the
  audit corrects this.
- **Mick Foley (144)** is Foley the man — the performer behind Cactus Jack
  (245, Jack Slade) and Mankind (246, Mangle). Coverage maps Foley himself to
  "Jack Slade", which conflates the man with the persona; the audit corrects
  this. Foley-the-man's canon name is Mars's call.
- **Undertaker (103) and New Jack (1349)** both map to Cain Elias — the
  New Jack/Undertaker hybrid from the book. Intentional, not a duplicate.
- **Eddie Guerrero (118) and Brock Lesnar (343)** both map to the book
  character Finxsse in the coverage data — a data conflict; the Finxsse ruling
  is already an open question with Mars.
- **Vader (337)** is Mammoth (Mars-confirmed). His coverage STOCK entry carries
  no book character; the audit fills it from the canon ruling.

## Already in the game (19)

charId, 2K26 name, Bannon key, stock 2K26 model wired, model status. These
characters exist in Bannon already; the 2K26 stock model upgrades them when
Tier 4 lands. None has a canon name assigned yet — Mars's call.

| charId | 2K26 name | Bannon key | Stock 2K26 | Model |
|---|---|---|---|---|
{exist_tbl}

Note: **Mike Rome (684)**, the ring announcer, is already wired as MIKE_ROME,
so he lands here rather than under background staff. **Bray Wyatt (398)** and
**Terry Funk (405)** are wired as their own characters; their canon names are
open questions with Mars (Funk: own character or Mangle attire?).

## New characters (497)

497 new person-characters are proposed, numbered 482–1010 (with the referees
and staff interleaved in charId order). By identity:

| Identity | Count | With moveset |
|---|---|---|
| NAMED (full name) | 118 | 117 |
| FIRST_NAME_ONLY | 227 | 227 (all) |
| UNNAMED | 152 | 78 |

The 118 named new characters:

| charId | 2K26 name | Proposed # | Moveset | Titantron |
|---|---|---|---|---|
{new_named_tbl}

The 227 first-name-only and 152 unnamed new characters are listed in full in
`assets/data/2k26-model-audit-w1.json` (filter `proposed_use == NEW_CHARACTER`
and `identity_status`). Each carries a treatment block: bio basis, moveset
source (2K26 record where one exists — 422 of the 497 have one — archetype
otherwise), entrance status, and an identity path (SDB name join or Tier 4
.mcd). The 74 unnamed new characters without a moveset get an archetype
moveset assigned at identification.

## Referees (25)

Every referee gets a number and a moveset. 11 of the 25 have a 2K26 moveset
record (the 4 generics + Chad Patton, Aja Smith, Jessika Carr, Charles
Robinson, Rod Zapata, John Cone, Adrian Butler); the other 14 get the official
archetype (basic strikes/grapples). 24 of the 25 models are IN HAND — the
referee crew is the most convertible population in the audit.

| charId | Name | Proposed # | Model | Moveset |
|---|---|---|---|---|
{ref_tbl}

## Background staff (7)

| charId | Name | Proposed # | Model | Moveset |
|---|---|---|---|---|
{staff_tbl}

The Anonymous GM (1491) has a moveset record — in Bannon he can fight. Booker
T appears twice (108 wrestler, 1455 announcer) — same man, two models, both
numbered, linked via the `booker t` persona group. Adam Pearce, Ava Raine,
and Nick Aldis are NOT directly named anywhere in the files in hand — they
hide in the short-name-only groups (Adam 944/1492, Ava 792/1214/1462, Nick
1089/1213/1286/1493) and the SDB name join unmasks them.

## Personas (47 groups / 120 charIds)

40 persona groups come from the PR #234 inventory; the audit found 11 more
same-person pairs the name-similarity grouping missed and added 7 synthetic
groups (cactus jack, bray wyatt, finn balor, scott hall, syxx, hulk hogan,
roddy piper) plus 4 joins to existing groups:

| charId | Persona | Leader | Relationship |
|---|---|---|---|
| 246 Mankind | Mangle | 245 Cactus Jack | Mankind = Mangle = Jack Slade in a mask |
| 247 Dude Love | — | — | Own character (Guy Hate), NOT a Foley attire |
| 864 The Fiend Bray Wyatt | The Fiend | 398 Bray Wyatt | The Fiend = Bray in a mask (Mars has The Fiend as a separate canon-name question — the merge call is his) |
| 626 The Demon | The Demon | 576 Finn Balor | Finn's Demon King persona |
| 334 Razor Ramon | Razor Ramon | 396 Scott Hall | Same man |
| 1303 Rocky Maivia | Rocky Maivia | 100 The Rock | The Rock's debut gimmick |
| 314 X-Pac | X-Pac | 459 Syxx | Same man (Sean Waltman) |
| 210 Undertaker Big Evil | Big Evil | 103 Undertaker | American Badass era |
| 269 Jean Paul Levesque | Jean-Paul | 102 Triple H | Triple H's WCW name |
| 958 Hulk Hogan Nwo | nWo Hogan | 109 Hulk Hogan 02 | nWo attire |
| 1499 Roddy Piper 98 | Piper 98 | 159 Rowdy Roddy Piper | Era attire |
| 1113 Triple H Wm30 | WM30 | 102 Triple H | Era attire |

Not merged on purpose: 969 "Piper (short name only)" could be Roddy Piper OR
Piper Niven — the SDB name join decides. The short-name "seth"/"shawn"/"randy"
groups are probably the same people as the full-name Seth Rollins / Shawn
Michaels / Randy Orton groups, but the audit does not merge them without SDB
confirmation.

All 47 groups (leader + members):

| Group | Leader | Members | charIds |
|---|---|---|---|
{pg_tbl}

## Non-person slots

- **Faction records (14):** DIY, Alpha Academy, Los Lotharios, LWO, Street
  Profits, Fatal Influence, HankTank, Legado Del Fantasam (6000s); NWO, DX,
  Pretty Deadly, Wyatt Sicks, American Made, MCMG (10000s). No movesets —
  faction data, not characters. Note the game's own typo: LEGADO_DEL_FANTASAM.
- **Entrance/intro records (51):** 51 slots in the 2100s (9 named: Shawn
  Spears, Naomi, Rusev, Zaria, Iyo Sky, Giulia, Carmelo Hayes, Penta) plus
  Aleister Black Intro1 at 20122. Entrance data, addressable per character.
- **CAW/MyRISE templates (200):** charIds 3000–3199, all unnamed, all with
  profiles, 100 with movesets. Build material for the 112 CAS-fallback
  program — not characters.
- **System slots (7):** charIds 65528–65534, immediately below the 65535
  sentinel. Profiles only, no movesets, no names. Purpose unknown — wave-2
  investigation.
- **Non-person (1):** charId 192 is a Taunt stored as a character-table slot.

## Moveset + entrance coverage

673 of 936 charIds have a 2K26 moveset record (CharMoveSetDataTable.jsfb +
roster-2k26.json, 673 files). Every canon character (43/43), every existing
character (19/19), and every persona attire (72/72) has one. Gaps:

- New characters: 422/497 (75 without — archetype moveset at identification).
- Referees: 11/25 (14 without — official archetype).
- Background staff: 5/7 (the two announcer-only slots, Barrett 1454 and
  Booker T Announcer 1455, have no moveset — staff archetype).
- CAS templates: 100/200.

225 charIds have a titantron (102 of them 2026-only). Referees and CAS
templates have none — their entrances are built from registry/anim data.

## In hand right now: the 40 convertible models

The 40 IN-HAND models are the only ones convertible today. By proposed use:
24 referees, 10 existing characters, 5 background staff, 1 canon character
(CM Punk 312). 39 of 40 are already wired in Bannon; the one gap is Referee F
00 (260). CM Punk has the richest in-hand set: 6 .mcds (Default, Mutiny
Faction, Bad Blood 2024, BaseModel, Raw Netflix 2025, WM41 2025). Cody Rhodes
has a suit attire .mcd. Referee 255 has 11 variants including an ECW Old
School look.

Provenance gap: Alexa Bliss (620) and Iyo Sky (814) are IN-HAND per the
inventory but have NO .mcd in bf01's catalog — their .mcds came from another
CAK. Their exact source CAK is unrecorded; wave 2 should pin it down.

## Not in 2K26 stock (verified negatives)

Searched across all 936 charIds (name + MyGM short name + slug). These people
have NO charId in 2K26 stock — they need other sources (mods, other games,
CAS builds), not the Tier 4 CAKs:

Sting, Ospreay, Perry Saturn, Chris Jericho, Chris Benoit (see the 1343
ambiguity below), Ric Flair (Charlotte Flair 612 IS in), Big Show, Rhino,
Edge, Christian, Gangrel, Raven, Shane McMahon, Titus O'Neil, Luke Gallows,
Viscera / Big Daddy V / Mabel, Karl Anderson, Jeff Hardy, Matt Hardy (see the
1097 POSSIBLE below), Ricochet, Sasha Banks / Mercedes Moné, Goldust / Dustin
Rhodes, Stardust, Husky Harris, Daniel Bryan, Dean Ambrose / Jon Moxley, Papa
Shango / The Godfather / Kama, D-Von Dudley (Bubba Ray 120 IS in), Scotty 2
Hotty, Hawk (Road Warrior), Davey Boy Smith (British Bulldog 212 IS in).

## Ambiguous — needs the SDB name join

- **charId 1343 "Chris"** — coverage matches BOTH Chris Benoit (Jack Crippler)
  and Chris Jericho (Judas Messiah) on first name only. Only one can be right.
  The audit keeps both candidates (`coverage` + `coverage_extra`).
- **charId 1097 "Matt"** — POSSIBLE Matt Hardy (Mokk Gnarly), first name only.
- **charId 453 "Jay"** — POSSIBLE Jay-Z / Shawn Carter (Kray-Z), first name only.
- **charId 969 "Piper"** — Roddy Piper or Piper Niven, unresolvable from the
  data in hand.
- **Short-name persona groups** (adam, ava, nick, bobby, eric, jerry, john,
  marshall, hector, cindy, dolores, justine, red, sammi, stacy, william,
  stephanie, shawn, randy, seth, bray) — full names hidden in ENG.sdb.

## Data corrections this wave found

1. **CAS templates: 100/200 have movesets, not all 200.** The wave-1
   inventory pass reported all 200 with movesets; the audit's join against
   the moveset roster and the inventory's own flag both confirm 100.
2. **Abyss + Khali coverage is pre-split.** Coverage maps both to "Titan";
   Mars split them from The Titan (Crevice) on 2026-11-21. Corrected.
3. **Foley coverage conflates the man with the persona.** Coverage maps Mick
   Foley (144) to "Jack Slade"; Jack Slade is Cactus Jack (245). Corrected.
4. **Vader's coverage entry is empty.** STOCK verdict with no book character;
   filled from the Mars-confirmed canon name (Mammoth).
5. **charId 1343 had two coverage entries; one was dropped.** The coverage
   inversion kept only the last (Jericho); the audit keeps both (Benoit +
   Jericho) via `coverage_extra`. Same fix applied to JBL (114, two STOCK
   entries for the same person).
6. **11 same-person pairs were ungrouped.** The inventory's persona groups
   only catch name-similar personas; renamed personas (Mankind, Razor Ramon,
   Rocky Maivia, X-Pac, The Fiend, The Demon, Big Evil, Jean Paul Levesque,
   nWo Hogan, Piper 98, Triple H Wm30) slipped through. All 11 are now
   grouped with explicit overrides in the builder script.
7. **Profiles: 921, not 922.** The PR #234 counts dict says 922; the entries
   themselves count 921, matching the coverage doc headline.

## Wave 2 — what unlocks the rest

1. **Tier 4 CAKs (894 models).** bf51/bf52/bf56/bf57/bf60/bf61/bf80/bf90/bf100
   via the Oracle disk expansion + DODI repack, or the pre-extracted hunt
   (2K26 content already decrypted online). When a CAK lands, re-run the
   audit: model statuses flip from TIER-4 to IN-HAND, .mcd paths attach to
   entries, and the who-can-be-who mapping gains attire-level detail.
2. **SDB charId name join.** PR #227 decoded 714,104 strings from 12.sdb but
   the charId join is open. Joining names to the 278 first-name-only + 401
   unnamed slots resolves identities, confirms the short-name groups (Adam /
   Ava / Nick), and settles the 1343 / 1097 / 453 / 969 ambiguities.
3. **Depot drift.** The depot now holds 15 CAKs vs v1.06's 14 — wave 2 should
   catalog the 15th and check for new charIds/models.
4. **System slots (65528–65534).** Purpose unknown; investigate when the
   engine-side tables are in hand.
5. **Alexa Bliss (620) + Iyo Sky (814) provenance.** IN-HAND but no .mcd in
   bf01's catalog — pin down their source CAK.

## How to extend this audit (handoff)

The builder is `build_audit.py` in the audit workdir
(`~/workspace/bannon-2k26-model-audit/`), with inputs in `inputs/` and
analysis in `output/`. To run wave 2:

1. Drop the new CAK catalogs into `inputs/` (same shape as the bf01 catalog:
   JSON with file paths) and re-run `analyze_catalogs.py` to refresh
   `output/catalog_analysis.json`.
2. If the SDB name join lands, add a `names.json` (charId → full name) input
   and join it in the entry-building loop — identity_status flips from
   FIRST_NAME_ONLY/UNNAMED to NAMED, and the persona overrides in
   `PERSONA_OVERRIDES` / `CANON_OVERRIDES` should be re-checked against the
   joined names (some overrides may become redundant; none should be deleted
   without checking).
3. Re-run `build_audit.py`. It re-derives everything: categories, persona
   groups (inventory groups + `PERSONA_OVERRIDES`), proposed uses, numbering
   (contiguous from 482 — the script asserts this), and the summary.
4. Numbering rule: proposed Bannon numbers start at 482 (after the 481 canon
   list), assigned in charId order to NEW_CHARACTER + REFEREE +
   BACKGROUND_STAFF only. Persona attires, canon/existing characters, and
   non-person slots get NO number. If a wave-2 input changes an entry's use,
   numbers shift — the JSON is the source of truth, not this doc.
5. Regenerate this doc with `gen_doc.py` (tables come from the JSON) and open
   a new PR vs `muse/web-upgrade` with the updated JSON + doc. All three
   deliverables are new files — no base conflicts.
6. Canon-name rule (standing): the audit NEVER assigns canon names. Overrides
   in the builder (`CANON_OVERRIDES`, `PERSONA_OVERRIDES`, `NOTES`) may only
   encode Mars-confirmed facts, each with a source note. A guess goes in the
   doc's Ambiguous section, never in an override.

## Caveats

- Snapshot is 2K26 v1.06 (FitGirl). The depot now has 15 CAKs vs v1.06's 14.
- The SDB charId name join is OPEN — 679 charIds (278 first-name-only + 401
  unnamed) lack a confirmed full name. Identity reads in this doc marked
  "strong read" or "probably" are unconfirmed until the join lands.
- `book_persons.json` (168 book persons) is vintage pre-#334; book-status
  citations from it may be stale.
- `model_sources.json` was fetched from `muse/web-upgrade` at wave-1 build
  time; the branch moves fast — re-fetch at wave-2 build time.
- Moveset files (`movesets/2k26/<id>_unknown.json`) are per-charId data
  tables, not verified in-game movesets; the verified-moveset index
  (`moveset_2k26_index.json`) covers only the wired characters.

## Sources

- PR #234 stock audit: `inventory.json` (936 charIds), `coverage.json` (569
  needed people), `stock_table.json`, `2K26_STOCK_COVERAGE.md`.
- bf01/bf02/bf50 catalogs (FitGirl unpack).
- `mapping_481.json` (481 canon list), `book_persons.json` (168 book persons).
- `model_sources.json` @ `muse/web-upgrade` (219 wired characters).
- `moveset_2k26_index.json`, `assets/moves/moveset-2k26/roster-2k26.json`
  (673 moveset files), `moveset26_slot-map.json`, `moveset26_gaps.md`.
- PR #227 SDB name pass (12.sdb, 714,104 strings; charId join open).
- `~/workspace/bannon-fenix-stock/FENIX_SEARCH.md` (Rey Fenix model-negative
  verification).
"""

open(f"{W}/deliverables/docs/2K26-MODEL-AUDIT.md", "w").write(doc)
print("doc bytes:", len(doc.encode()))
print("canon rows:", len(canon_rows), "| exist rows:", len(exist_rows),
      "| new-named rows:", len(new_named_rows), "| ref rows:", len(ref_rows),
      "| staff rows:", len(staff_rows), "| pg rows:", len(pg_rows))
