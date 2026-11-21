# Bio-Schema Normalization — Sections A + B into the Common Union Schema

**Lane:** bios-normalize, Bannon verify-and-complete program · **Date:** 2026-11-19
**Goal:** all 481 pulled-in wrestlers' bios in ONE common schema (the Section C
schema, PR #138). Section C already complied; this lane normalized Sections A
and B via follow-up commits on their existing branches. **No merges, no new PRs.**

## Result

| Section | Branch | PR | Old head | New head | Files |
|---|---|---|---|---|---|
| A (111 bios) | `muse/d4a-bios-a` | [#132](https://github.com/mhvnsnt/Bannon/pull/132) | `d8a497fd584b` | `d031dadf865d115eda24a55d406fe36d128c9b46` | 112 (111 bios + README) |
| B (137 bios) | `muse/d4b-bios-b` | [#133](https://github.com/mhvnsnt/Bannon/pull/133) | `89078a1e6360` | `96e96bf9e36064d730a345f4df936f1834d05629` | 138 (137 bios + README) |

Both PRs verified after the pushes: **open, mergeable=True, head = new commit**.
Pushes via the Git Data API only (branch → tree → commit → ref update); no clone.
One push-script note: the immediate post-push PR read for #133 returned the old
head (GitHub API eventual consistency right after the ref update); a fresh read
seconds later confirmed the branch ref and the PR head both point at the new
commit. Nothing was re-pushed.

**248 bios normalized. Zero triples changed. Zero canon names changed. Zero
blockers.**

## What "common schema" means now

Every A, B, and C bio carries the identical 26 top-level keys in the identical
order, the identical 9-key `numerology` block, and the identical 3-key
`astrology` block (verified programmatically — key sets AND key order match
Section C exactly):

- Top level: `canon_number`, `canon_name`, `canon_name_status`,
  `canon_name_source`, `canon_name_why`, `section`, `source_game`,
  `source_identity`, `source_name_jp`, `source_name_romaji`, `source_link`,
  `vpw2_slot`, `vpw2_stable`, `size`, `book_match`, `book_match_note`, `group`,
  `character_type`, `suggested_style`, `real_counterpart`, `bio`, `numerology`,
  `astrology`, `sources`, `caveats`
- `numerology`: `life_path`, `expression`, `soul_urge`, `soul_urge_display`,
  `sun_sign`, `status` (`computed` | `partial` | `pending`), `method`,
  `working`, `master_part_alternative`
- `astrology`: `sun_sign`, `birth_time_known`, `note` (always an object now —
  never null)

## Section A changes (111 bios)

| Change | Count | Basis |
|---|---:|---|
| `canon_name_source` added | 111 | `CANON_NAMES_SUGGESTIONS.md (v2)` — the file D4a cites as its name source; same citation B/C use |
| `canon_name_why` filled | 108 | Verbatim Why lines from `SUGGESTIONS_001-132_v2.md`, filled only where the file's suggested name matches the bio's canon name exactly |
| `canon_name_why` null | 3 | #40 Bruin (v2 suggests 'Kodiak'), #81 Boris Volkov (v2 suggests 'Cassian Thorne' — the known collision, fixed in the bio), #117 Gale (v2 suggests 'Tempest'). The Why belongs to a different name; null is honest |
| `source_game` = `VPW2` | 109 | Every one of these bios has a VPW2 slot, VPW2 stable, or VPW2 prose tie (asserted per bio) |
| `source_game` = `No Mercy` | 2 | #2 Nevermore, #7 Colossus — the v2 Why lines say verbatim "No Mercy moveset only, no VPW2 model and no size data"; the bios say "no VPW2 model". No other A bio or D2 record mentions No Mercy anywhere (checked all 111 bios + D2 reports + birth data) |
| `source_name_jp` / `source_name_romaji` null | 111 | Per the coordinator spec — A bios carry no JP names |
| `source_link` null | 111 | No link-type data in the A bios (see "Known gaps" below) |
| `character_type` added | 111 | Derived from `group` using C's exact strings (`game-only Numbered / On-Engine` / `game-only, numbers pending (Off-Engine until Mars assigns numbers)`) |
| `suggested_style` null | 111 | No style labels in the A bios; prose describes style but no canonical label exists to copy |
| `astrology` block added | 111 | Computed: Sun from `numerology.sun_sign`, `birth_time_known: false`, C's note. Pending (32 Originals): null Sun + note worded from the bio's own text (blank CAW template, no real counterpart) |
| `numerology.status` added | 111 | `computed` (79) / `pending` (32) |
| Pending `numerology` restructured | 32 | Was `numerology: null` + `numerology_status`; now the full pending object per the C convention. The `numerology_status` text is preserved verbatim as the pending `method`; the `numerology_status` key is gone (it is not part of the union schema) |

Untouched in A: `canon_number`, `canon_name`, `canon_name_status`, `section`,
`source_identity`, `vpw2_slot`, `vpw2_stable`, `size`, `book_match`,
`book_match_note`, `group`, `real_counterpart` (kept in A's own inner shape —
`name`/`ring_identity`/`birth_date`/`birthplace`/`birthplace_note`; the union
schema does not specify `real_counterpart` inner keys), `bio`, `sources`,
`caveats`, and every existing `numerology` value.

## Section B changes (137 bios)

| Change | Count | Basis |
|---|---:|---|
| `section` added | 137 | `B` |
| `source_game` normalized | 137 | `King of Colosseum II (KoC2)` → `KoC2` (coordinator spec value; the full name is the expansion of the abbreviation already in the value) |
| `source_identity` added | 137 | `{source_name_jp} (KoC2)` — C's convention for entries whose romaji is the plain transliteration of the JP name (true for all 137 B bios; no B romaji carries a variant descriptor) |
| `source_link.status` added | 137 | L1 landed status per canon number (C's convention: `status` is the L1 status). Type↔status mapping verified 0 mismatches (`direct`→`verified`, all other types equal their L1 status) |
| `vpw2_slot` / `vpw2_stable` / `size` null | 137 | C convention for KoC2 entries, not VPW2 |
| `book_match` null + `book_match_note` added | 137 | C's standard note. Correct for B: D4b's set derivation excluded all 33 approved + 5 round-2-pending matches, and the only rejected round-1 matches (#9, #15) are Section A |
| `group` added | 137 | From `numerology.status`: `computed`/`partial` → `Numbered / On-Engine` (104), `pending` → `Unnumbered / numbers-pending` (33) |
| `numerology.sun_sign` added | 104 | Copied from the bio's own `astrology.sun_sign`, verified == L1 `sun` |
| `numerology.soul_urge_display` derived | 103 | From L1 `su_disp`, verified against the D3-computed SU reduction chain (master/reduced form, e.g. `11/2`) |
| `numerology.working` derived | 104 | LP working from the bio's birth date; Exp working from L1 `exp_parts`; SU working from L1 `su_raw` — all in C's exact string formats, all verified to reproduce the stored triple. #136 (partial) gets LP working only, Exp/SU working null |
| `numerology.master_part_alternative` derived | 27 | From L1 `exp_parts` reduction chains + the D3 engine with `keep_part_masters=True`; alt Exp verified == L1 `alt_exp_keep_master`. B bios previously carried NO master-part data at all (27 of the 104 numbered entries have one) |
| `astrology` pending object | 33 | Was `astrology: null`; now the full pending object with C's exact note |

The B derivations were cross-verified two independent ways: the validated D3
engine (`lanes/bookchar-numbers/bannon_numbers.py`) recomputed from each bio's
own birth name + birth date, and L1 (`canon/birth_data/computed_numbers.json`,
PR #134) supplied `exp_parts` / `su_raw` / `su_disp` / `alt_exp_keep_master`.
**0 mismatches across all 104 numbered B bios** — D3 triples, D3 `exp_parts`,
D3 `su_raw`, L1 `su_disp`, and L1 alt-Exp all agree. Any single mismatch would
have nulled that bio's derived keys and been reported; none occurred.

Untouched in B: `canon_name`, `canon_name_status`, `canon_name_source`,
`canon_name_why`, `source_name_jp`, `source_name_romaji`, `character_type`,
`suggested_style`, `real_counterpart`, `bio`, `sources`, `caveats`,
`numerology` method + stored values, `source_link` type/d2_status/flags, and
`astrology` on the 104 numbered bios.

## Verification (all performed, all passing)

Run by `verify_normalize.py` against the pre-push snapshots (fetched via the
API before any push) plus L1:

1. **Schema:** all 248 bios parse as JSON and carry every union key (26 top +
   9 numerology + 3 astrology), in C's exact key order. `astrology` is an
   object in all 248 (never null). `numerology.status` ∈
   {computed, partial, pending} everywhere.
2. **Triples unchanged:** all 248 life_path/expression/soul_urge/sun_sign
   match their pre-normalization values exactly — and match L1 exactly.
   **0 mismatches, 0 blockers.**
3. **Canon names unchanged:** all 248.
4. **Flags preserved:** A #54/#57 same-person (Muto/Mutoh, identical triples);
   A #81 Boris Volkov (Cassian Thorne collision note intact); A #7 Colossus +
   #11 Mammoth `APPROVED by Mars 2026-11-19`; A #12 The Hammer + #13 Emerald
   Ace `Mars's morning pick, pending his ruling`; A #9 REJECTED book-match
   note intact. B #136 partial (LP 4 + Leo, Exp/SU null); B #214 Nobody
   "The Man From Nowhere" exact; B #160 Jotun (Gigantes / Jerry Tuite —
   note: the "NOT Colossus" wording lives in the D4B report/README, not in
   the bio file, in both the snapshot and the normalized file); B #271 + #273
   INFERRED (type + flags + L1 status `inferred`).
5. **Deep preservation:** every pre-existing value is deep-equal to the
   snapshot except the explicitly listed additions/changes above (verified
   key by key, including `numerology` internals, `source_link` internals,
   `real_counterpart`, `bio`, `sources`, `caveats`).
6. **Post-push spot-check:** 6 files re-fetched from the pushed branches via
   the API (#1, #2, #101 on A; #136, #142, #214 on B) — byte-identical to the
   local normalized files.
7. **PRs:** #132 and #133 open + mergeable=True after the pushes, heads at the
   new commits (re-checked with fresh reads).

## What was nulled out (and why)

- **A `source_name_jp` / `source_name_romaji` (111):** A bios have no JP names
  (coordinator spec).
- **A `source_link` (111):** no link-type data in the A bios. L1 statuses
  exist for all A numbers (`verified` 100 / `no_source` 32), so `type` +
  `status` could be filled later, but the `d2_status` prose and `flags` are
  not derivable without interpretive reconstruction from D2/L1 records — a
  null is honest; see "Known gaps".
- **A `suggested_style` (111):** no style labels in the A bios.
- **A `canon_name_why` (3):** #40, #81, #117 — the v2 Why belongs to a
  different suggested name than the bio's canon name.
- **B `vpw2_slot` / `vpw2_stable` / `size` (137):** KoC2 entries, not VPW2
  (C convention).
- **B `book_match` (137):** no B bio has a book match (see the table above).
- **Pending entries (32 A + 33 B):** numbers/sun/working/master-part null, per
  the C pending convention. #136 (partial): Exp/SU/soul_urge_display/
  master_part null; LP working present.

## Known gaps / follow-ups (not blockers)

1. **A `source_link` is the one structural gap:** all 111 A bios carry
   `source_link: null` while B/C carry the `{type, status, d2_status, flags}`
   object. Fillable later from L1 statuses + D2 notes (type `direct` for the
   100 verified, `no_source` for the 32 Originals), but the `d2_status` prose
   needs a D2-text pass, not a guess.
2. **A `suggested_style` (111 nulls):** style labels would need to be authored
   (B/C have them per bio); the A prose describes style but no canonical label
   exists to copy. A style pass could fill these.
3. **A `canon_name_why` (3 nulls):** #40 Bruin, #81 Boris Volkov, #117 Gale
   need fresh Why lines written for their actual canon names (the v2 Whys
   belong to 'Kodiak' / 'Cassian Thorne' / 'Tempest').
4. **A `real_counterpart` inner shape differs from B/C** (`name` /
   `ring_identity` / `birthplace_note` vs `ring_name` / `birth_name` /
   `birth_date_display` / `died` / `role`). The union schema as specified
   covers top-level keys + numerology/astrology internals, so this was left
   as-is per the preserve-all-data rule; unifying the inner shape is a
   separate decision (it would touch birthplace/death data).
5. **B `source_game` wording:** normalized to `KoC2` per spec; the full
   `King of Colosseum II (KoC2)` string no longer appears in the B bios (the
   section README still carries the full name in its title).

## Files

- This report: `lanes/bios-normalize/NORMALIZE_BIOS.md`
- `fetch_snapshots.py` — snapshot fetcher (GitHub API, no clone)
- `snapshots/section-a|b|c/` — pre-normalization branch content + `HEAD.json`
  (branch head SHAs at snapshot time)
- `normalize.py` — the normalizer (derivation + per-entry verification)
- `verify_normalize.py` — the verification suite (schema, triples, names,
  flags, deep preservation)
- `push_normalize.py` — the Git Data API push (with branch-head guards)
- `out/section-a|b/` — normalized files as pushed (111 + 137 bios + READMEs)
- `normalize_report.json`, `push_results.json` — machine-readable results

Note: `canon/pulled_in_roster.md` was NOT consulted — it 404s on main (the
roster doc does not live under `canon/` on main). The No Mercy determination
for #2/#7 came from the canon-a v2 suggestions file instead.

## Boundaries respected

- No merge; no new PRs; follow-up commits on `muse/d4a-bios-a` and
  `muse/d4b-bios-b` only.
- Did NOT touch Section C, the book-identity/roster/canon-name files,
  `muse/web-upgrade`, HTML engine files, or any Grok Bot branch.
- Push via the Git Data API only (no local clone/checkout of repo content).
