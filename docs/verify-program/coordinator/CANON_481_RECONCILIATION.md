# 481 Canon Names — Approval + Reconciliation (v3)

**Approved by Mars 2026-11-21 ~19:19** (inline list reply): all 481 suggested canon names
confirmed, with one rename — **#475 Low Ki is "Agent 67"** (Mars, ~19:35; supersedes the
suggested "Ebb"). #12 The Hammer + #13 Emerald Ace (Mars's morning picks, pending his ruling
in v2) are confirmed. #214 Nobody (liked in v2) is confirmed. #7 Colossus + #11 Mammoth were
already approved 2026-11-19.

Source list: `docs/verify-program/coordinator/CANON_NAMES_SUGGESTIONS.md` (v3, this PR).
Every entry keeps its v2 name exactly except #475; only the approval status changed.

## Reconciliation vs the wired game

Checked 2026-11-21 against `src/data/model_sources.json` on `muse/web-upgrade`
(head 1d016530, 86 characters, 45 with a non-null `canon_name`). CHAR_MODEL_DEFAULTS is
generated from this same file (`tools/models/gen_model_wiring.py`), so the check covers it.

- **0 of the 481 approved names are a wired character's `canon_name`.** None of the 481 are
  in the game under their approved canon name yet.
- **416 of the 481 are unmatched to any book character** — their approved name is their canon
  name when they enter the game.
- **65 of the 481 are book-matched** (53 round 1 + 12 round 2, per
  `docs/model-mapping/mapping_481.json`) — they take the book name as their character; the
  approved name is the canon name for the wrestler as themselves. Of the 65 book matches,
  **2 are wired**: #34 Stan Hansen → "Aaron Reiner" (SCOTT_STEINER, canon) and #153 Kaz
  Hayashi → "Sam Kennedy" (SHANE_MCMAHON, canon). Near-miss: #98 Andre the Giant →
  "The Titan" vs wired TITAN (canon "Titan" — article only). The other 62 book matches are
  not wired as characters yet; several live in open PRs (Gorgon #251).
- **Model presence** (mapping_481.json `best_tier`): UNDECODABLE 344, LOW 127, HIGH 4,
  MEDIUM 4, NONE 1, PENDING 1. `needs_model`: 2. `upgrade_needed`: 471.

## Mismatches found (reported, not silently fixed)

1. **Display-name collision — "Ronin".** #149 El Samurai's approved canon name is "Ronin",
   but the game already has an unrelated original character RONIN (display name "Ronin",
   `canon_name` null, status `original`, `engine_canon` false). When #149 enters the game as
   Ronin, the original RONIN needs a distinguishing name or the two must be reconciled.
   No wiring was changed — this is Mars's / the coordinator's call.
2. **mapping_481.json staleness — FIXED in this PR** (two `canon_name` fields, nothing else):
   #11 said "The Kaiju (superseded by Mars's pick)" → now "Mammoth" (approved 2026-11-19);
   #328 said "Kazan" → now "Zenith" (the name on the inline list Mars confirmed; "Kazan for
   Tenzan #328" was an open question, now settled). #7 ("Colossus [APPROVED...]") and #214
   ("Nobody ... [LIKED...]") carry annotation tags inside the field — names correct, left
   as-is.
3. **Pre-existing duplicate, not ours to fix here:** "The Algorithm" appears twice among the
   41 wired `canon_name` values (Logan Paul + Austin Theory) — the canon-splits lane owns
   that fix per Mars's 2026-11-21 ruling.
4. **Book-match count note:** the mapping file counts 65 book-matched (53 + 12); an earlier
   program note said 58. The 65 figure is the mapping file's current count and is what this
   reconciliation uses.

## Files in this PR

- `docs/verify-program/coordinator/CANON_NAMES_SUGGESTIONS.md` — v3: all 481 marked
  APPROVED by Mars 2026-11-21; #475 renamed to "Agent 67".
- `docs/verify-program/coordinator/CANON_481_RECONCILIATION.md` — this file.
- `docs/model-mapping/mapping_481.json` — two `canon_name` fields corrected (#11, #328).
