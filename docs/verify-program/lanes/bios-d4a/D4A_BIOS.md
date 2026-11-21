# D4a — Section A Bios (canon #1–132)

**Lane:** D4a bio lane, Bannon verify-and-complete program · **Date:** 2026-11-19
**Branch:** `muse/d4a-bios-a` (from Bannon main) · **PR:** [#132](https://github.com/mhvnsnt/Bannon/pull/132) — OPEN, mergeable, NO merge (commit `d8a497fd`, base `e3f2d4b0`, 112 files, +4,702/−0, verified live 2026-11-19)
**Output in repo:** `canon/bios/section-a/` — 111 bio JSON files + `README.md`

## Result

**111 bios written** — 79 Numbered / On-Engine (verified birth data, numbers computed)
+ 32 Unnumbered / numbers-pending (the Originals, no real counterpart, no numbers invented).

## Set derivation (programmatic, no guessing)

Universe: Section A = canon #1–132 (132 entries).

| Step | Count | Detail |
|---|---|---|
| Universe | 132 | Canon #1–132 |
| − Approved book matches in Section A | 18 | Parsed from `BOOK_MATCHES.md`: 53 approved across all sections, 18 in Section A. These wrestlers BECOME book characters and get no standalone bio. |
| − Pending round-2 primaries in Section A | 3 | Parsed from `BOOK_MATCHES_ROUND2.md`: #15 Kendo Ka Shin → Kenji Kaneshiro, #34 Stan Hansen → Aaron Reiner, #100 Abdulla the Butcher → Curtis Bowe. Bios wait for Mars's ruling. |
| **= Bio set** | **111** | 79 with birth data (#1–100 minus exclusions) + 32 Originals (#101–132, all included) |

Approved book matches excluded (18): #3 Onita → Chainmail ★, #4 Shinzaki → Grixf ★,
#6 Tenryu → Ryuji "The Dragon" Tatsu, #8 Akiyama → The Silver Blade, #10 Brody → The
Yorkshire Grit, #16 Yamazaki → Kenji "The Masterpiece" Saito ★, #19 Maeda → Masato "The
Silent Samurai" Iida ★, #20 Kawada → Machine Tiger ★, #21 Hayabusa → Rey "La Pluma"
Fuego ★, #22 Mil Mascaras → El Toro de Oro ★, #24 Ohtani → Hikaru "The Storm" Arashi ★,
#25 CIMA → The Aviator, #26 Ogawa → Silas "The System" ★, #27 Hase → Cold Frost ★,
#30 Kakihara → Gridlock, #37 Giant Kimala → Avalanche, #39 Johnny Smith → "The London
Broker" Heath, #98 Andre the Giant → The Titan.

Edge cases checked:
- #9 Taue: round-1 match REJECTED by Mars (Titus is Titus O'Neil), not a round-2
  primary → GETS a bio (Emmett Redwood). Noted in the file.
- #15 Ka Shin: round-1 match rejected AND round-2 primary → EXCLUDED (bios wait).
- #7 Colossus, #11 Mammoth, #12 The Hammer, #13 Emerald Ace, #23 Shadowblade: skipped
  by the book-matching rule (Mars already named them) → all GET bios.
- #2 Nevermore: likewise skipped by rule → GETS a bio.

## Sources used

- `CANON_NAMES_SUGGESTIONS.md` — v2 canon name + Why line (size/stable/persona grounding)
  for each wrestler. #81 is Boris Volkov (the Cassian Thorne collision was fixed).
- `lanes/bios-numbers/birth_data.json` + `computed_numbers.json` + `BIRTH_NUMBERS_001-132.md`
  (D2 report) — birth data, computed triples, sun signs, flags, §5 master-part table,
  §6–§7 caveats.
- `lanes/bookchar-numbers/bannon_numbers.py` — the validated D3 computation engine.
- `BOOK_MATCHES.md` + `BOOK_MATCHES_ROUND2.md` — set derivation (above).
- `canon/godwithin/numbered_roster.md` (repo) — the Numbered/On-Engine format the bios
  mirror (persona + real-life grounding + numerology reading).

## Verification performed

- **All 100 Section A triples re-computed** with the validated D3 script and compared
  against `computed_numbers.json`: 100/100 reproduce exactly (LP, Exp, SU, sun sign).
- **Master-part alternative Exp values re-computed** with `keep_part_masters=True`:
  #1 → 2, #9 → 33, #11 → 2, #44 → 33, #100 → 11 — all match the D2 §5 table.
- **Date-conflict LP consequences verified by computation** (not hand arithmetic):
  #58 Nov 30 → LP 7, Sagittarius; #89 Mar 12 → LP 4; #91 Jan 30 → LP 9; #97 Nov 21 → LP 1;
  #79 Jan 11 → LP 7.
- **Fact check caught and fixed one error:** an early draft said Akira Taue died in 2025.
  A web check showed Taue is alive (retired 2013, runs a steakhouse, survived stomach
  cancer in 2018). The bio now says the true version (Triple Crown + GHC champion, NOAH
  president after Misawa's death). Also dropped an unverified Tenzan nickname ("Mr. Mayhem").
- **All 111 JSON files validate** (parse + structural checks: 2–4 bio paragraphs, numbers
  present for #1–100, numbers null for Originals, no duplicate canon names, slugs unique).

## Caveats carried (nothing hidden)

Every D2 caveat is carried into the affected bio file(s) and summarized in the section
README. The full list:

- #54/#57 same person (Keiji Muto / Great Muta) — same numbers, two entries, said in both bios.
- #64/#73 swap risk (Magnum Tokyo vs Super Delfin) — ja.wiki order trusted, not proven; flagged in both.
- #58 Liger date dispute (Nov 10 vs Nov 30) — using Nov 10, consequence stated.
- #22 Mil Mascaras birth year disputed — #22 has no bio (approved book match); the dispute
  is recorded in the D2 report and noted in the README so it is not lost.
- One-day conflicts: #79, #89, #91, #97 — value used + LP consequence in each bio.
- Name conflicts: #74 Yoshikuni/Yoshinori, #96 "Mark Robert Kerr", #33 "Dory Ernest Funk",
  #35 Hodger, #72 Terrence/Terrance, #92 Sebastian/Sebastiaan, #54/#57 Mutoh/Muto,
  #78 Kohsaka/Kosaka, #75 Takeo/Takao.
- Master-part entries: 29 in Section A. Standard-method Exp stored; the alternative Exp
  (Guido-style keep call) in each bio's `master_part_alternative` field. It changes the
  final Exp for #1 (11→2), #9 (6→33), #11 (11→2), #44 (6→33) only.
- Weak sources flagged: #9, #12, #13, #29, #32, #40, #41, #48, #51, #73, #74, #93, #97.
- #81 renamed Boris Volkov (Cassian Thorne collision).
- Birth-name drivers: #51 Kanji Inoki, #52 Kwak Kwang-Woong, #60 Go Yong-Il, #88 Masaharu
  Funaki, #89 Kazuo Takahashi.
- Birthplaces included ONLY where the D2 report states them (#45 Fukuoka, #88 Hirosaki,
  #96 Toledo OH, #99 Nagoya). All others: "not recorded in the D2 birth-data file; not invented."
- Sun sign only — birth time unknown for everyone; no Moon/Rising, no full natal chart.

## Name statuses carried

- #7 Colossus and #11 Mammoth: **APPROVED by Mars 2026-11-19**.
- #12 The Hammer and #13 Emerald Ace: **Mars's morning picks, pending his ruling**.
- All others: v2 suggestions pending Mars's approval. Nothing here is canon until he says so.

## Files

- Repo: `canon/bios/section-a/<nnn>-<slug>.json` (111) + `canon/bios/section-a/README.md`.
- This report: `lanes/bios-d4a/D4A_BIOS.md`.
- Generator + kernels (workdir scratch, not in repo): `/tmp/build_bios.py`, `/tmp/kernels.py`,
  `/tmp/derive_set.py`, `/tmp/build_readme.py`.

## Boundaries respected

- No merge. Branch `muse/d4a-bios-a` only; PR opened, left open.
- Did NOT touch `canon/bios/section-b/`, `canon/bios/section-c/` (sibling lanes),
  `canon/book_identity_assignments.md`, `canon/pulled_in_roster.md`,
  `canon/canon_name_suggestions.md`, the `muse/web-upgrade` branch, HTML engine files,
  or any Grok Bot branch.
- Push via the Git Data API (no local clone/checkout of repo content — the sandbox clone
  attempt was abandoned after an execution-risk flag; the API path avoids executing
  anything from the repo).
