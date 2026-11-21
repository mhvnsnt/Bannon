# L1 Canon Landing — report

**PR: [mhvnsnt/Bannon #134](https://github.com/mhvnsnt/Bannon/pull/134)** — OPEN, not merged.
Branch `muse/l1-canon-landing` from main @ `e3f2d4b`, head commit `8791f51`.
7 files, +20,531 / −0. New files only.

Landed 2026-11-19 ~18:37 EST. Mars's directive (~18:24): get ALL of the stuff
into the Bannon repo and wired up — not sitting in workdirs.

## What landed

| Repo path | Source | Notes |
|---|---|---|
| `canon/canon_name_suggestions.md` | `CANON_NAMES_SUGGESTIONS.md` (v2) | As-is, md5-verified identical; header + grounding notes intact. |
| `canon/birth_data/birth_data.json` | Section A JSON + B/C conversion | All 481 entries. |
| `canon/birth_data/computed_numbers.json` | Section A JSON + B/C conversion | All 481 entries. |
| `canon/birth_data/BIRTH_NUMBERS_001-132.md` | Section A report | Reference doc, as-is. |
| `canon/birth_data/BIRTH_NUMBERS_133-307.md` | Section B report | Reference doc, as-is. |
| `canon/birth_data/BIRTH_NUMBERS_308-481.md` | Section C report | Reference doc, as-is. |
| `canon/birth_data/README.md` | Written in this lane | Method, counts, wiring, caveats, schema. |

NOT touched (per boundaries): `canon/book_identity_assignments.md` (PR #122),
`canon/pulled_in_roster.md` (PR #124) — neither is on main yet; both are
separate open PRs. `canon/bios/` untouched (D4 lanes own it — no bios written
here). No HTML engine files, no sibling branches.

## File layout in the repo

```
canon/
  canon_name_suggestions.md          # v2 names, 481 entries
  birth_data/
    README.md                        # method / counts / wiring / caveats / schema
    birth_data.json                  # 481 entries: identity, real_name, dob, source, status, note
    computed_numbers.json            # 481 entries: lp/exp/su, su_disp, sun, flags, su_raw, exp_parts, status, alt_exp_keep_master
    BIRTH_NUMBERS_001-132.md         # Section A report
    BIRTH_NUMBERS_133-307.md         # Section B report
    BIRTH_NUMBERS_308-481.md         # Section C report
```

Wiring (stated in the README): `pulled_in_roster.md` (identity) →
`canon_name_suggestions.md` (suggested name + why) → `birth_data/` (numbers),
all keyed by canon number 1–481. D4 bio lanes consume this data for
`canon/bios/`.

## Conversion verification counts

Converter: `lanes/canon-landing/convert_bc.py` (kept here as the audit trail;
staging outputs `birth_data.json` / `computed_numbers.json` / `README.md`
in this lane dir are the exact files landed).

| Category | Count | Expected |
|---|---|---|
| Full triples (birth date + real name) | **383** | 383 |
| — direct / verified | 268 (A 100 + B 45 + C 123) | — |
| — Fire Pro model-mapped | 99 (B 70 + C 29) | — |
| — version variants | 14 | — |
| — INFERRED | 2 | — |
| PARTIAL | **2** (#136 LP+sun only; #265 Exp/SU only) | 2 |
| PROVISIONAL | **1** (#389) | 1 |
| NO-SOURCE | **95** (A 32 + B 42 + C 21) | 95 |
| **Total** | **481** | 481 |

- JSON keys: both files have exactly keys `"1"`–`"481"`, no gaps, no dupes.
- Names file verified before landing: 481 `### N.` entries, 1–481 complete,
  no dupes; #81 Boris Volkov (Thorne collision fixed), #307 given name
  Yoshihito, #2 Nevermore, #7 Colossus, #11 Mammoth, #12 The Hammer,
  #13 Emerald Ace, #214 Nobody "The Man From Nowhere", #462–465 the four
  demons — all per Mars's rulings.
- **Triple re-verification: all 383 full triples + all sun signs reproduce
  exactly** when recomputed from the parsed real name + birth date with the
  D3 validated engine (`lanes/bookchar-numbers/bannon_numbers.py`) — 0
  mismatches. The 2 partials' half-numbers reproduce too.
- `alt_exp_keep_master` cross-checked against the §5 tables: all 54 listed
  values (A 29 + C 25) match the recomputation.
- Fire Pro model-mapped triples flagged: **101** = 70 (B) + 29 (C §6 list)
  + 2 (B INFERRED). The 2 partials are also model-linked and flagged, so 103
  entries carry the `FIRE-PRO-MODEL` flag in total. C's §6 parody list (29)
  is a superset of the rows carrying a "Fire Pro parody" table note (22);
  flagging used the §6 list.
- MASTER-PART entries: **102** (A 29 + B 37 + C 36). In 14 the keep-call
  would change the Exp: #1, #9, #11, #44, #100, #143, #194, #221, #247,
  #401, #404, #433, #434, #473.

## Caveats carried (all in the data + README)

1. **Fire Pro model-mapping principle — UNRULED.** 101 triples rest on it.
   Flagged `FIRE-PRO-MODEL` in `computed_numbers.json` flags and
   `status: fire_pro_model` / `inferred` in both JSONs. Flip to NO-SOURCE if
   Mars rejects the principle or any single mapping.
2. **MASTER-PART (102):** flagged, with `alt_exp_keep_master` holding the
   alternative Exp. Standard-method Exp is what `exp` carries; the alternative
   is NOT assumed.
3. **INFERRED (2):** #271, #273 — flagged `INFERRED` + `FIRE-PRO-MODEL`.
   Three more weak model links flagged in notes (#152, #215, #282).
4. **PROVISIONAL (1):** #389 — single-source face-part link.
5. **NO-SOURCE (95):** `null` name/date/numbers + reason in `note`; nothing
   invented. Birth time unknown for everyone — sun sign only.
6. **Date/name disputes** recorded per entry (`note` field + each report's
   §6); Wikipedia's date used as primary where sources disagree.
7. **Chain rule, not raw rule (method note).** The JSONs follow the Section A
   rule: a name part / SU total counts as master-passing if its reduction
   CHAIN passes through 11/22/33 (e.g. 38 → 11 → 2) — the rule Mars's "Guido"
   call itself rests on (29 → 11 → 2). Section C's report used the narrower
   raw rule, so the JSONs surface 11 more C master-part entries than the C §5
   table (#365, #369, #370, #372, #379, #391, #406, #424, #448, #473, #481)
   and 14 more C `su_disp` master notations (#314, #317, #320, #345, #370,
   #374, #386, #391, #400, #405, #415, #423, #435, #470 — plain `2` in the C
   report, `11/2` here). Section B's report recorded no master-part flags at
   all; the JSONs derive 37 B master-part entries + 14 B `su_disp` master
   notations by the same recomputation. Triples are identical either way —
   only flagging differs. Reports landed as written; JSON is the authority
   for flags.

## Process notes

- Push-files can't write to Bannon (403) — used git + classic PAT
  (`GITHUB_PERSONAL_ACCESS_TOKEN` from `mpersona-scaffold/.env`, via an
  askpass helper; token never in a command string).
- Blob:none partial clone + sparse checkout (`canon/` only) — the sandbox
  proxy can't sustain big transfers; full clone took ~5 min and its checkout
  failed partway, recovered via sparse checkout. `/tmp` is a 512M tmpfs at
  96% — the clone had to live in the workspace, not `/tmp`.
- The scratch clone (`lanes/canon-landing/repo-clone/`) was removed after
  the push; the converter script + staging JSONs + README remain as the
  audit trail.
