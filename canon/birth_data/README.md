# Birth data + numbers — canon entries 1–481

Machine-readable birth data and Bannon numerology/astrology for every pulled-in
wrestler, keyed by **canon number (1–481)** — the same key the roster doc uses.
Nothing here is canon until Mars approves it: the names are suggestions, and
the numbers rest on the real-source links documented per entry.

## Wiring — how this connects

```
canon/pulled_in_roster.md        identity: who the entry is, where it came from
        │  (canon number 1–481)
        ▼
canon/canon_name_suggestions.md  suggested canon name + why (v2, Mars's rulings applied)
        │  (canon number 1–481)
        ▼
canon/birth_data/  (this folder) birth data + (LP, Exp, SU) triple + sun sign
        │
        ▼
canon/bios/                      per-wrestler bio files (D4 bio lanes) consume this data
```

Consumers join on the canon number. The names doc and the numbers data never
duplicate each other: the suggested name lives only in the names doc, the
numbers only here.

## Files in this folder

| File | What it is |
|---|---|
| `birth_data.json` | All 481 entries: identity, real name, birth date, source URL, status, notes. NO-SOURCE entries carry `null` name/date/source plus a reason — nothing invented. |
| `computed_numbers.json` | All 481 entries: (LP, Exp, SU), `su_disp`, sun sign, flags, `su_raw`, `exp_parts`, status, `alt_exp_keep_master`. NO-SOURCE entries carry `null` numbers. |
| `BIRTH_NUMBERS_001-132.md` | Section A research report (Hidden 25 + VPW2 remainder): method validation, tables, master-part list (§5), date/name conflicts + identification notes (§6). |
| `BIRTH_NUMBERS_133-307.md` | Section B research report (KoC2 new faces, first half): per-entry blocks with status, source, triple, notes. |
| `BIRTH_NUMBERS_308-481.md` | Section C research report (KoC2 new faces, second half): tables, master-part list (§5), conflicts + identification notes (§6). |
| `README.md` | This file. |

The three reports are the human-readable reference; the JSONs are the
machine-readable data. Both were produced 2026-11-19 by the bios-numbers lane;
the JSONs for Sections B/C were converted from the reports in the L1 canon
landing (see "Conversion notes" below) and every triple was re-verified by
recomputation with the validated engine.

## Method (Bannon's method, per `canon/godwithin/numbered_roster.md`)

- **Life Path (LP):** reduce birth month, day, year SEPARATELY to single
  digits, add, reduce again. Master numbers 11/22/33 kept if the FINAL total
  lands on one.
- **Expression (Exp):** Pythagorean 1–9 letter chart (1=A,J,S; 2=B,K,T;
  3=C,L,U; 4=D,M,V; 5=E,N,W; 6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name
  part separately, reduce each part to a single digit, add parts, reduce again.
  Master kept if the FINAL total lands on one. **Birth name drives Exp/SU**,
  not the later/ring name (Numbered precedent: Steve Austin →
  Steven James Anderson). Hyphenated names are ONE part (hyphen ignored).
- **Soul Urge (SU):** sum only vowels (A,E,I,O,U) in the full name, reduce.
  `su_disp` shows `master/reduced` (e.g. `11/2`) when the reduction chain
  passes through a master number; the reduced digit is stored in `su`.
- **Sun sign:** standard tropical zodiac date ranges from the birth date.
  **Birth time is unknown for everyone — sun sign only; no moon/rising/houses,
  no full natal chart.** No birth times were invented.
- **Validation:** the method reproduces all four Numbered characters
  (Perk Spangled 9/5/1, Stone Core 5/7/1, O. Godd Damme 2/7/9,
  Wildebeest 3/22/7 with Mars's keep-11 call on "Guido") — 4/4 PASS, re-run in
  each section lane. The C++ GematriaCalculator's A=1..Z=26 ordinal mapping is
  NOT this method (physics multiplier only) and was not used.
- **Wildebeest exception NOT applied:** the standard method gives Gerin Exp 4;
  Exp 22 needs Mars's special keep-11 call on "Guido", made for the Wildebeest
  only. Every entry here uses the STANDARD method; entries in the same
  situation are flagged MASTER-PART with the alternative Exp Mars would get if
  he made the same call (see below).

## Counts

| Category | Count |
|---|---|
| Full triples computed (birth date + real name) | **383** |
| — direct real-person entries | 268 |
| — Fire Pro model-mapped entries | 99 |
| — version variants (same person as another entry) | 14 |
| — INFERRED links (flagged, need Mars's call) | 2 |
| PARTIAL (name or date incomplete — half the numbers only) | **2** |
| PROVISIONAL (single-source link — numbers computed, flagged) | **1** |
| NO-SOURCE (no identifiable real person — no numbers) | **95** |
| **Total entries 1–481** | **481** |

By section: A (1–132) 100 full + 32 NO-SOURCE; B (133–307) 131 full + 2
partial + 42 NO-SOURCE; C (308–481) 152 full + 1 provisional + 21 NO-SOURCE.

## Status values (both JSONs)

| Status | Meaning |
|---|---|
| `verified` | Direct real-person entry with a sourced birth date + real name. |
| `fire_pro_model` | Fictional Spike/Fire Pro character; numbers come from the DOCUMENTED real-life model (see caveat below). |
| `version_variant` | Same real person as another canon entry; same birth data, same triple. |
| `inferred` | Identity inferred from a documented pattern, NOT directly documented. Flips to NO-SOURCE if Mars rejects the link. |
| `provisional` | Numbers computed, but the link rests on a single source. Currently only #389 (KoC2 edit-mode face part → Katsumi Usuda). |
| `partial` | Half the numbers only. #136: LP + sun only (real name not public). #265: Exp/SU only (no exact birth date public, only "born 1946 or 1947"). |
| `no_source` | No identifiable real person (or no public full birth date). `birth_data` carries `null` name/date/source + a `note` with the reason; `computed_numbers` carries `null` numbers. Nothing invented. |

## Caveats — read before using the numbers

1. **Fire Pro model-mapping principle (101 triples, UNRULED).** 101 full
   triples rest on the principle that a fictional Fire Pro character's numbers
   come from its documented real-life model: 70 in Section B + 29 in Section C
   + the 2 INFERRED links. Every one carries a `FIRE-PRO-MODEL` flag in
   `computed_numbers.json` and `status: fire_pro_model` (or `inferred`) in
   both JSONs. If Mars disagrees with the principle — or with any single
   mapping — those entries flip to NO-SOURCE. The 2 PARTIAL entries are also
   model-linked and carry the flag (103 flagged entries total). Mars has NOT
   ruled on this principle yet.
2. **MASTER-PART entries (102, Mars-call territory).** A name part whose
   reduction passes through a master number (the "Guido" situation, e.g.
   29 → 11 → 2) is flagged `MASTER-PART` in `flags`, and
   `alt_exp_keep_master` holds the Expression Mars would get if he made the
   same keep-the-master call for that entry. The standard-method Exp is what
   `exp` carries; the alternative is NOT assumed. In 14 entries the call would
   actually change the Exp: #1, #9, #11, #44, #100, #143, #194, #221, #247,
   #401, #404, #433, #434, #473. In the other 88 the keep-call lands on the
   same Exp.
3. **INFERRED links (2):** #271 Muhammad Dari → Muhammad Ali and #273 Ryan
   Stacy → Ryan Gracie follow documented patterns but are NOT directly
   documented. Flagged `INFERRED` + `FIRE-PRO-MODEL`. Three more model links
   are documented-but-weak and flagged in their notes: #152 (unexplained "Kasa"
   prefix), #215 (alias-level link), #282 (surname match only).
4. **PROVISIONAL (1):** #389 — the link rests on a single KoC2 edit-mode fan
   blog identifying a face part as Usuda's face.
5. **Date/name disputes are recorded per entry**, not smoothed over: the
   `note` field in `birth_data.json` carries the table/block note (rival
   dates, spelling alternatives and their effect on the triple, e.g. #152
   "Mutoh" vs "Muto"), and each report's §6 lists all conflicts and
   identification notes in full. Where sources disagree on a birth date,
   Wikipedia's date was used as primary and the alternative is noted.
6. **Same-person groups share birth data and triples** (e.g. #54/#57 Keiji
   Muto; #343/#362/#363 Satoshi Kojima; #393/#394/#395 Shinya Hashimoto).
   Same triple on multiple entries is expected, not a bug.
7. **Sun sign only.** Birth time is unknown for everyone; there is no moon
   sign, rising sign, or house data anywhere in this folder.

## Conversion notes (L1 landing, 2026-11-19)

- Section A already had machine-readable JSONs (100 entries each); they are
  carried over unchanged except for the added `status` and
  `alt_exp_keep_master` fields.
- Sections B/C data lived only in the `.md` reports. The conversion parsed
  Section B's per-entry blocks and Section C's Table 1/Table 2, then
  **recomputed every triple from the parsed real name + birth date** with the
  D3 validated engine (`bannon_numbers.py`). Result: **all 383 full triples
  and all sun signs reproduce exactly** (0 mismatches); the 2 partials'
  half-numbers also reproduce.
- **Chain rule, not raw rule.** The JSONs follow the Section A rule: a name
  part (or SU total) counts as master-passing if its reduction CHAIN passes
  through 11/22/33 (e.g. 38 → 11 → 2) — the rule Mars's "Guido" call itself
  rests on (29 → 11 → 2). Section C's report used the narrower raw rule (only
  parts whose raw sum IS a master), so the JSONs surface 11 more C
  master-part entries than the C §5 table lists (#365, #369, #370, #372, #379,
  #391, #406, #424, #448, #473, #481) and 14 more C `su_disp` master
  notations (#314, #317, #320, #345, #370, #374, #386, #391, #400, #405, #415,
  #423, #435, #470 — shown as plain `2` in the C report, `11/2` here).
  Section B's report recorded no master-part flags at all; the JSONs derive
  37 B master-part entries and 14 B `su_disp` master notations by the same
  recomputation. The triples themselves are identical either way — only the
  flagging differs. The `.md` reports are landed as written; the JSON is the
  authority for flags.
- `alt_exp_keep_master` was cross-checked against the Section A (§5, 29
  entries) and Section C (§5, 25 entries) tables: all 54 listed values match
  the recomputation.

## Schema

`birth_data.json` — keyed by canon number as a string (`"1"`–`"481"`):

```json
{
  "1":   {"identity": "Jun Izumida", "real_name": "Jun Izumida",
          "dob": "1965-10-28", "source": "https://en.wikipedia.org/wiki/Jun_Izumida",
          "status": "verified"},
  "101": {"identity": "オリジナルＡ (VPW2 slot 98)", "real_name": null,
          "dob": null, "source": null, "status": "no_source",
          "note": "blank CAW template, no real counterpart"}
}
```

`computed_numbers.json` — same keys:

```json
{
  "1":   {"lp": 5, "exp": 11, "su": 7, "su_disp": "7", "sun": "Scorpio",
          "flags": ["MASTER-PART: 'Izumida' sums 38 -> passes through 11 ...",
                    "Exp is master 11"],
          "su_raw": 25,
          "exp_parts": [["Jun", 9, 9], ["Izumida", 38, 2]],
          "status": "verified", "alt_exp_keep_master": 2},
  "101": {"lp": null, "exp": null, "su": null, "su_disp": null, "sun": null,
          "flags": ["NO-SOURCE: blank CAW template, no real counterpart"],
          "su_raw": null, "exp_parts": [], "status": "no_source",
          "alt_exp_keep_master": null}
}
```

- `dob` is ISO `YYYY-MM-DD`. `exp_parts` is `[part, raw_sum, reduced]` per
  name part. `su_raw` is the unreduced vowel total. `alt_exp_keep_master` is
  `null` unless a name part passes through a master number.
- Consumers MUST check `status` before using numbers: `no_source` and
  `partial` entries have `null` fields by design, and `fire_pro_model` /
  `inferred` / `provisional` entries carry numbers that flip to NO-SOURCE if
  Mars rejects the link.
