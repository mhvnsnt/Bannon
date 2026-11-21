# D4b — Section B bios (canon #133–307)

**Date:** 2026-11-19 · **Lane:** D4b bio lane (Section B) · **Status: DONE — PR open, not merged**

**PR:** [mhvnsnt/Bannon #133](https://github.com/mhvnsnt/Bannon/pull/133) — branch `muse/d4b-bios-b` (from main), head `89078a1`, open + mergeable, 138 files, +6,877 / −0. **No merge** (per task; awaiting Mars's review).

## What was delivered

**137 new bios**, one JSON per wrestler under `canon/bios/section-b/`, plus a section index `canon/bios/section-b/README.md`. Each bio carries: canon number, v2 canon name (+ approval status), KoC2 source names (Japanese + romaji), character type (Numbered / On-Engine or numbers-pending), suggested in-game style, real counterpart (ring name, birth name, birth date, birthplace, death date where known, role), source-link type + flags, 2–4 paragraphs of bio prose, numerology (LP/Exp/SU + method), astrology (Sun sign only), D2 source URLs, and a caveats array.

## Set derivation (programmatic, not guessed)

Section B = canon #133–307 = **175 entries**.

| Step | Count |
|---|---:|
| Section B total | 175 |
| − Approved book matches — BOOK_MATCHES.md primaries in 133–307 (those wrestlers BECOME book characters, no standalone bio) | −33 |
| − Round-2 pending proposals — BOOK_MATCHES_ROUND2.md primaries in 133–307 (bios wait for Mars's ruling) | −5 |
| **= D4b bio set** | **137** |

- Approved book matches excluded (33): #137, #140, #141, #146, #147, #162, #171, #176, #184, #196, #201, #205, #211, #216, #228, #230, #236, #255, #256, #257, #261, #262, #263, #265, #274, #283, #291, #294, #295, #296, #297, #299, #307. (The two rejected round-1 matches, #9 and #15, are Section A — no effect here.)
- Round-2 pending excluded (5): #135 Ebosu-san → Dice, #153 Kaz Hayashi → Sam Kennedy, #185 Josh Barnett → The Professor, #187 George Hines → Kazuya, #304 Aizu → Chip. If Mars rejects a proposal, that wrestler comes back here for a bio.
- No overlap between the two exclusion lists (verified).
- Bio set (137): #133, #134, #136, #138, #139, #142–#145, #148–#152, #154–#161, #163–#170, #172–#175, #177–#183, #186, #188–#195, #197–#200, #202–#204, #206–#210, #212–#215, #217–#227, #229, #231–#235, #237–#254, #258–#260, #264, #266–#273, #275–#282, #284–#290, #292, #293, #298, #300–#303, #305, #306.

## Counts (the 137 bios)

| Source-link type | Count |
|---|---:|
| Direct real person | 30 |
| Fire Pro model-mapped ⚠️ | 57 |
| Version variant (same person as another entry) | 14 |
| INFERRED ⚠️ | 2 |
| PARTIAL | 1 |
| NO-SOURCE (no numbers) | 33 |
| **Total** | **137** |

- Full LP/Exp/SU triples: **103** (30 + 57 + 14 + 2).
- Birthplaces: **100 of the 101** Wikipedia-sourced entries, fetched from Wikipedia infoboxes via the API (en.wp `birth_place`, ja.wp `出身地`). Missing: #306 Yuki Sasaki (no birthplace in the cited ja.wp infobox); #160 (Accelerator source), #272 and #292 (profightdb sources) carry a birthplace caveat instead.
- Death dates recorded: **28** (parsed from D2 notes).

## Verification

- **All 131 full triples in the D2 report re-verified** with the validated script `lanes/bookchar-numbers/bannon_numbers.py` before generation: **0 mismatches** (LP, Exp, SU, sun sign). Both partials re-verified too (#136 LP 4 + Leo; #265 Exp 7/SU 2 — #265 is excluded as a book match, but its numbers check out).
- **Generation-time re-verification:** every triple in the generated JSONs was recomputed with the same script (asserts in `generate_bios.py`) — all passed.
- **Validation pass on the 137 JSONs:** unique canon numbers, every bio 2+ paragraphs, every bio has a name and a non-empty caveats array, numerology status in {computed, partial, pending}.

## Caveats carried (not hidden)

- **Fire Pro model-mapping — 57 bios in this set (70 in all of Section B; 13 of the 70 went to book matches/round-2).** Every model-mapped bio is flagged `model-mapped` in `source_link.flags`, says so in the bio prose, and carries a caveat: if Mars rejects the model-mapping principle, those 57 flip to NO-SOURCE and their numbers are withdrawn. Model-mapped numbers are never presented as direct.
- **2 INFERRED links:** #271 Crescent Moon → Muhammad Ali, #273 Rye Stacy → Ryan Gracie. Flagged `inferred`; both flip to NO-SOURCE if Mars rejects them.
- **3 flagged-but-weak model links:** #152 Kuro Kage (unexplained "Kasa" prefix), #215 Creole Storm (alias-level link to Hayabusa), #282 Regal Robb (surname matches Vovchanchyn's Fire Pro alias, first name differs). Flagged `weak-link`.
- **PARTIAL:** #136 Umami Kid only — LP 4 + Sun in Leo; Exp/SU pending a real name (Kuishinbo Kamen's real name is not public). The section's other partial, #265 Mystery Man, is an approved book match, so it gets no standalone bio here.
- **33 NO-SOURCE bios have no numbers and no sun sign** — nothing invented. Includes #214 Nobody "The Man From Nowhere" (name LIKED by Mars — "about the best one" — but no real person behind it).
- **Per-entry D2 caveats carried verbatim** in each bio's `caveats` array: date discrepancies (#157, #176 is excluded, #228 is excluded), name-reading variants (#203, #233), single-source dates (#272, #292), spelling notes (#152, #164 Muto/Mutoh), birth-name alternatives (#166), middle-initial note (#219), weak-link notes (#178, #289 near-links that were too weak to use).
- **Astrology is Sun sign only.** Birth time is unknown for everyone — no Moon, no Rising, no houses.
- **#160 is Jotun** (NOT Colossus — Colossus is Big Show's). **#214 kept as Nobody "The Man From Nowhere"** per Mars's liking.
- **Non-wrestler counterparts kept as-is:** #195 Tiger Hattori and #284 Red Shoes Unno (referees), #303 Ryu Nakata (ring announcer), #306 Yuki Sasaki (MMA shoot fighter) — role recorded in the bio.
- **Variants of book-matched wrestlers:** #217 (variant of #216, book-matched), #300 (masked variant of #299, book-matched) — the base entry is a book character; the variant is a separate game-only bio sharing the same real person's numbers. Flagged in the bio prose.

## Files

- **In Bannon (PR #133):** `canon/bios/section-b/*.json` (137) + `canon/bios/section-b/README.md`. Nothing else touched — no section-a/, section-c/, no `canon/book_identity_assignments.md`, `canon/pulled_in_roster.md`, or `canon/canon_name_suggestions.md`.
- **Lane workdir** (`~/workspace/bannon-verify-and-complete/lanes/bios-d4b/`): this report, `parsed_section_b.json` (D2 + canon names parsed), `birthplaces.json` (Wikipedia infobox birthplaces), `identity_map.py` (per-entry persona + grounding lines), `generate_bios.py` (generator with number re-verification), `review_list.txt` (compact review dump).

## Open items / follow-ups (not mine to decide)

1. **Mars's rulings needed:** (a) the model-mapping principle (57 bios flip to NO-SOURCE if rejected); (b) the 2 INFERRED links (#271, #273); (c) the 3 weak links (#152, #215, #282); (d) the 5 round-2 pending proposals — rejections send wrestlers back here for bios.
2. **Numbers pending:** 33 NO-SOURCE bios await Mars's assignment; #136 awaits a real name for Exp/SU.
3. **Birthplace gaps:** #306 (no birthplace in cited source), #160/#272/#292 (non-Wikipedia sources) — a birthplace pass could fill these from other sources.
4. **Sibling lanes:** section-a/ and section-c/ bios are separate lanes/PRs; this PR defines the JSON format they may follow or diverge from — a format-alignment check across the three sections is worth doing before merge.
