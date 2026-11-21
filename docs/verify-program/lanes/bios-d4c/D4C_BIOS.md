# D4c — Section C Bios (canon #308–481)

**Lane:** D4c bio lane (RESTART), Bannon verify-and-complete program · **Date:** 2026-11-19
**Branch:** `muse/d4c-bios-c` (from Bannon main `e3f2d4b0`) · **PR:** [#138](https://github.com/mhvnsnt/Bannon/pull/138) — open, NO merge
**Commit:** `86681c691a9f65f4aa4ce59087fec2680666b822` (single commit, 169 files, +11,574 lines)
**Output in repo:** `canon/bios/section-c/` — 168 bio JSON files + `README.md`

## Result

**168 bios written** — 148 Numbered / On-Engine (verified birth data, numbers computed)
+ 20 Unnumbered / numbers-pending (NO-SOURCE, nothing invented). All in the coordinator
**common schema** (union of the Section A + Section B schemas — Section C complies from
the start; a separate normalization lane brings A + B into this schema afterward).

Restart note: the first D4c agent did the parsing + verification and ended before writing
any bios (no branch, no PR, empty `out/`). This lane reused its verified parse
(`parsed_section_c.json`) and did NOT re-parse from scratch.

## Set derivation (programmatic, no guessing)

Universe: Section C = canon #308–481 (174 entries).

| Step | Count | Detail |
|---|---|---|
| Universe | 174 | Canon #308–481 |
| − Approved round-1 book matches in Section C | 2 | Parsed from `BOOK_MATCHES.md`: #332 → Tightrope (Jayda Neeley), #340 → The Finance Demon. These wrestlers BECOME book characters and get no standalone bio. |
| − Pending round-2 primaries in Section C | 4 | Parsed from `BOOK_MATCHES_ROUND2.md`: #325 → Agent Canuck, #335 → Gorgon, #362 → Auditor 1, #363 → Auditor 2. Bios wait for Mars's ruling. |
| **= Bio set** | **168** | 148 with birth data + 20 NO-SOURCE |

Edge cases checked:
- No REJECTED round-1 matches exist in Section C (scanned `BOOK_MATCHES.md` — the
  Section A #9 situation does not recur here), so every bio has `book_match: null`.
- #343 Satoshi Kojima GETS a bio; his same-person counterparts #362/#363 are excluded
  (round-2 pending), noted in the README.
- #307's given name is Yoshihito (not in this section; the canon file is shared — untouched).

## Counts

| Set | Count |
|---|---|
| Bios | 168 |
| With verified birth data + numbers | 148 |
| NO-SOURCE (numbers pending) | 20 |
| Fire Pro model-mapped (L1 flag) | 29 |
| Provisional (#389) | 1 |
| Version variants (same person, shared numbers) | 8 |
| Master-part entries (alt Exp in the bio) | 36 |
| With a birthplace (Wikidata P19) | 148/148 |
| With a death date | 3 (#361, #471, #473) |

`source_link.type` breakdown: `direct` 110, `fire_pro_model` 29, `no_source` 20,
`version_variant` 8, `provisional` 1.

## Model-mapping count — 29 vs 30 vs 31, RESOLVED (L1 is the authority)

Three counts circulated for Section C; they differ by classification boundary, not numbers
(the triples are identical under every count — only the flag differs):

| Count | What it counts |
|---|---|
| **29 (L1, AUTHORITY)** | Entries with L1 status `fire_pro_model` in `canon/birth_data/computed_numbers.json` (PR #134). Exactly the D2c report §6 parody list. **The bios follow this.** |
| 30 (first D4c parse) | Union of the §6 list (29) and the Table 1 "Fire Pro" notes (29) — the union adds **#476** (Mr. Ashiya), whose Table 1 note cites the Fire Pro Returns FAQ mapping. L1 lands #476 as plain `verified`: a direct ring-name identification, not a parody-model mapping. So #476 is NOT flagged model-mapped in its bio (its D2 note is still carried verbatim). |
| 31 (coordinator's brief) | The 30 plus **#389** (provisional) — #389's numbers also come from another person's birth data (Usuda, via a single fan blog). L1 counts #389 as `provisional`, NOT model-mapped. The D2c report itself never states "31" as a count anywhere (verified by grep); 31 is the "numbers-from-someone-else" reading: 29 parody + #476 direct-mapping + #389 provisional face-part link. |

The 29 flagged bios: #308, #315, #316, #336, #337, #338, #358, #361, #369, #378, #382,
#384, #385, #386, #390, #400, #401, #402, #419, #423, #425, #438, #439, #447, #449,
#466, #471, #480, #481. Each carries the standard model-mapped caveat: if Mars rejects
the principle, it flips to NO-SOURCE.

## Master-part entries — 25 (D2c §5) vs 36 (L1-complete)

The D2c §5 table lists 25 entries whose name part raw sum IS a master number (11/22/33).
L1's flags also catch 11 pass-through cases — parts whose raw sum passes THROUGH a master
while reducing (e.g. 'Akitoshi' 38 → 11 → 2), the same situation as Section A #1 'Izumida'.
The bios use L1's `alt_exp_keep_master`, so all 36 carry `master_part_alternative`:

- L1-only pass-throughs (11): #365 'Akitoshi', #369 'Ha'aheo', #370 'Fumihito', #372 'Seiei',
  #379 'Yanagisawa', #391 'Hirotaka', #406 'Fuchi', #424 'Taichiro', #448 'Yoshinobu',
  #473 'Izumida', #481 'Oshima'.
- Four §5 entries carry an EXTRA pass-through part L1 surfaces beyond the §5 string:
  #376 'Kazunari', #401 'Ryuji', #433/#434 'Fujinami'.
- Five change the final Exp if Mars makes the Guido-style keep call: #401 Yamakawa 6→33,
  #404 Asako 6→33, #433/#434 Fujinami 6→33, **#473 Izumida 11→2** (the brief's "four would
  jump to 33" is right, and #473 is the fifth changer — it drops). The other 31 leave Exp
  unchanged; the bios say so explicitly.

## Soul Urge displays — L1 is fuller than D2c

L1's `su_disp` shows a master/reduced form (e.g. 11/2) for **28** entries; the D2c table
showed 14. L1 also flags reductions that PASS THROUGH a master (raw 29 → 11 → 2), where
D2c only showed it when the raw total itself was a master. The bios use L1's `su_disp`
(the stored SU digit is the same either way), and 14 L1 SU pass-through flags the D2
notes missed are carried as `L1:` caveats (#314, #317, #320, #345, #370, #374, #386,
#391, #400, #405, #415, #423, #435, #470).

## Sources used

- `parsed_section_c.json` — the first D4c agent's verified parse (D2c report + canon
  names + book matches; numbers re-verified with the D3 script, 0 mismatches)
- `CANON_NAMES_SUGGESTIONS.md` — v2 canon name + Why line for each wrestler
- `lanes/bios-numbers/BIRTH_NUMBERS_308-481.md` (D2c report — per-entry caveats, §5, §6)
- `l1_computed_numbers.json` — L1 landed numbers (PR #134, `canon/birth_data/`), the
  AUTHORITY for the model-mapped flag, `exp_parts`, `su_raw`, `su_disp`, `alt_exp_keep_master`
- `BOOK_MATCHES.md` + `BOOK_MATCHES_ROUND2.md` — set derivation
- `birthplaces.json` — Wikidata P19 birthplaces, 148/148 (147 via Wikidata, #315 Murahama
  from the ja.wiki infobox `birth_place`: Nonoichi, Ishikawa)
- `lanes/bookchar-numbers/bannon_numbers.py` — the validated D3 computation engine
- Section A bios (PR #132) + Section B bios (PR #133) — schema sources for the union;
  D4b's `generate_bios.py` + `identity_map.py` — the generator pattern (persona +
  grounding + style per entry, D2 note carried verbatim)

## Verification performed

- **All 148 Section C triples re-computed** with the validated D3 script and compared
  against BOTH the D2c parse and the L1 landed JSON: 148/148 reproduce exactly
  (LP, Exp, SU, sun sign, `su_raw`, `exp_parts`).
- **All 36 master-part alternative Exp values** cross-checked against L1's
  `alt_exp_keep_master` (25 match the D2c §5 table; 11 are L1-only pass-throughs).
- **All 168 JSON files validate** (parse + structural checks: 2–4 bio paragraphs, numbers
  present for verified entries and null for NO-SOURCE, no duplicate canon names, slugs
  unique, filenames match canon numbers, all required common-schema keys present,
  `astrology.sun_sign` repeats `numerology.sun_sign`).
- **Birthplaces:** 148/148 (Wikidata P19 place of birth — NOT ja.wiki hometowns).
- **Spot-checks from the pushed branch:** #401 (model-mapped + Exp 6→33) re-fetched via
  the API and confirmed.

## Caveats carried (nothing hidden)

Every D2 caveat is carried into the affected bio file(s) and summarized in the section
README. The full list:

- Model-mapping (29, L1) — see the resolution above.
- #389 Camphor — PROVISIONAL (single fan blog, face part not a roster wrestler).
- Master-part (36) — see above; alt Exp in every bio.
- #328 Zenith — NAME COLLISION with the uncertain filler book character Zenith; flagged
  in the bio (caveat + a sentence in the prose) and the README; not fixed unilaterally.
- #480 Waka Snow = TAKA Michinoku — MALE (verified); Fire Pro X in-game birthday
  (Nov 13, 1974) is fictional; real Oct 26, 1973 used.
- #456 Alpha (Shinsuke Abe) — YEAR DISPUTE (1972 infobox vs 1974 everywhere else — using
  1974); referee.
- #461 Justice Bridge — DATE CONFLICT (Mar 12 vs Mar 13, 1969 — using Mar 13); real name
  Kazuo Takahashi; ring-name alt triple (5, 3, 9) in the bio.
- Date/name conflicts: #365 Saito year 1965 from en.wiki + Cagematch; #369 Akebono birth
  name (en.wiki form used); #396/#467 'Muto' not 'Mutoh'; #374 'Honma' not 'Homma';
  #337 'Kosaka' not 'Kohsaka'; #379 'Ryushi', #457 'Masashi' per the articles' readings;
  #424 Maki real name caveated in ja.wiki; #440 Kengo single-name entry.
- Birth-name drivers + alt-form triples: #316 Go Il-myeong (alt (4, 1, 9)), #455 Kwak
  Kwang-Woong (alt (4, 7, 7)), #459 Go Yong-Il (alt (4, 1, 4)), #461 Kazuo Takahashi,
  #428 Masaharu Funaki, #368 Yo Konbu (alt (9, 4, 4)); #351 Sai / #450 Kanemoto Korean-name
  notes.
- Same-person groups: #393/#394/#395 Hashimoto; #341/#408/#409 Liger; #433/#434 Fujinami;
  #396/#467 Muto; #438/#451 Suzuki; #446/#469 Nogami; #356/#478 Hirata; #343 Kojima shares
  with excluded #362/#363. Cross-section: #316=A#19, #455=A#52, #459=A#60, #461=A#89,
  #428=A#88, #450=A#61, #396/#467=A#54/#57+B#152, #354=B#154.
- The Demons (#462–465): Mars likes these WITH "the" — a set; NO-SOURCE (fictional Makai
  Club members); there is no Third Demon.
- #357 Gates Porter: real person identified (Soichi Hiroto) but only birth year public.
- #411 Prime Field: kickboxer exists, no birth date; #479 Daimyo: string-table-only.
- Deaths: #361 (Oct 6, 2010), #471 (Jan 7, 2000), #473 (c. Jan 25, 2017, approximate).
- Referees: #319/#320 Wada, #414 Tayama, #456 Abe.
- Sun sign only — birth time unknown for everyone; no Moon/Rising, nothing invented.

## Name statuses carried

- #462–465 The First/Second/Fourth/Fifth Demon: **liked by Mars** (keep "the" — a set).
- All others: v2 suggestions pending Mars's approval. Nothing here is canon until he says so.

## Schema (coordinator common schema)

Every bio carries: `canon_number`, `canon_name`, `canon_name_status`, `canon_name_source`,
`canon_name_why`, `section` ("C"), `source_game` ("KoC2"), `source_identity`,
`source_name_jp`, `source_name_romaji`, `source_link` ({type, status, d2_status, flags}),
`vpw2_slot` / `vpw2_stable` / `size` (all null — KoC2 entries, not VPW2), `book_match`
(null), `book_match_note`, `group`, `character_type`, `suggested_style`,
`real_counterpart` (null for NO-SOURCE), `bio` (2–4 paragraphs), `sources`, `caveats`,
`numerology` ({life_path, expression, soul_urge, soul_urge_display, sun_sign, status,
method, working, master_part_alternative}), `astrology` ({sun_sign, birth_time_known, note}).
`numerology.status` is `computed` | `pending` (no `partial` entries in this section).
`source_link.status` is the L1 landed status; `source_link.type` adds `version_variant`
and `provisional` to B's type set.

Notes for the normalization lane: Section A used `numerology: null` + `numerology_status`
for pending entries and has no `astrology` block; Section B used `astrology: null` for
pending entries and no `working`/`master_part_alternative`/`soul_urge_display` keys. This
lane's pending entries carry the full numerology object with nulls + a pending-worded
`astrology` object, per the coordinator's spec.

## Files

- Repo: `canon/bios/section-c/<nnn>-<slug>.json` (168) + `canon/bios/section-c/README.md`.
- This report: `lanes/bios-d4c/D4C_BIOS.md`.
- Lane workdir: `parsed_section_c.json` (first agent's parse, reused), `parse_section_c.py`,
  `identity_map.py` (168 persona/grounding/style entries), `generate_bios.py`,
  `build_readme.py`, `push_pr.py`, `birthplace_pass.py`, `birthplaces.json`,
  `l1_computed_numbers.json` (L1 snapshot used for flags), `out/section-c/` (generated files).

## Boundaries respected

- No merge. Branch `muse/d4c-bios-c` only; PR #138 opened, left open.
- Did NOT touch `canon/bios/section-a/`, `canon/bios/section-b/` (sibling lanes),
  `canon/book_identity_assignments.md`, `canon/pulled_in_roster.md`,
  `canon/canon_name_suggestions.md`, the `muse/web-upgrade` branch, HTML engine files,
  or any Grok Bot branch.
- Push via the Git Data API (no local clone/checkout of repo content — the sandbox clone
  attempt failed on the proxy AND was flagged by an execution-risk check; the API path
  avoids executing anything from the repo, same as the D4a lane).
