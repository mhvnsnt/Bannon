# Moveset source switching — interface for the creator UI

**Rule (Mars 2026-11-21 ~17:20, refined ~17:27):** 2K26 moves sit at the
forefront for WWE/2K persons; characters from other games keep their own
game's movesets fully; other games' moves are options the player can
switch to; hand-tooled/procedural moves go last (legacy).

**Switching is allowed at character select, pre-match, and in the editor
— NOT mid-match by default.** (Mars's call to change that.)

## Files

| File | What it is |
|---|---|
| `assets/moves/moveset_2k26_index.json` | Every character with a VERIFIED 2K26 moveset: charId(s), slots assigned, curated-109 fill, provenance. 33 characters, 51 charIds. |
| `assets/moves/moveset_209_2k26.json` | All 209 fill wrestlers: own game + 2K26 status (`in_2k26` / `not_in_2k26` / `unchecked`). |
| `assets/moves/moveset_priority.json` | Per-character source priority for 294 characters. THE file the UI reads. |
| `tools/moves/build_moveset_priority.py` | Generator — rebuilds the priority file from the files above + the registry + `roster.json`. Re-run after any classification change. |

## How the UI reads the priority file

```json
"stone_core": {
  "display": "Stone Core",
  "class": "wwe_2k",
  "order": ["2k26", "no_mercy", "procedural"],
  "primary": "2k26",
  "roster": "registry",
  "char_ids_2k26": [101]
}
```

- **`order`** — source keys from first to last. `order[0]` is what the
  character fights with by default. Everything after `order[0]` (except
  `procedural`) is a **switchable alternative** — offer each as a choice
  in select / pre-match / editor.
- **`primary`** — always `order[0]`. Convenience for the UI.
- **`class`** — why this order:
  - `wwe_2k` — WWE/2K person WITH a verified 2K26 moveset. 2K26 first.
  - `wwe_2k_legacy` — WWE/2K person with NO 2K26 moveset in hand yet.
    Own-game moves first; `needs_2k_moveset: true` flags the hunt for
    older-2K (2K25/2K24/2K23) data. When it lands, it goes first.
  - `other_game` — not a WWE/2K person. Own game first; 2K26 is NOT
    forced and appears only if they actually have a 2K26 moveset.
  - `original` — Bannon / Western Heart / MDickie original. Own game first.
  - `unclassified` — not enough verified data to order. Keeps the current
    fill; `needs_classification: true`. Do NOT invent an order for these.
- **`char_ids_2k26`** — present when the character has verified 2K26
  charIds. Look the charId up in `moveset_2k26_index.json` for slots
  assigned, curated-109 fill, and the moveset file.
- **`procedural`** is ALWAYS last in `order` when present. Show it in the
  UI as a clearly-marked **Legacy** section — never as the default, never
  mixed in with real-game moves.

## Slot model — do NOT renumber

- The underlying model is **358 slots** (2K26's slot numbering). The
  player-facing view is the **109-slot curated** set derived from it.
- Slot numbers are STABLE. Ordering never renumbers a slot — it decides
  which source's move fills each slot.
- Fill rule per slot: the primary source's move wins if it has one in
  that slot; otherwise the next source in `order` fills it; `procedural`
  fills only what nothing else covers.
- Switching sources swaps the WHOLE moveset (all slots re-fill from the
  newly selected source first). Per-slot swaps are the editor's job, not
  the source switcher's.

## What each source key means

See `source_keys` in `moveset_priority.json`. In short: `2k26` is WWE
2K26 (CharMoveSetDataTable.jsfb); `no_mercy` / `wm2k` are the AKI N64
games; `koc2` / `vpw2` / `vpw2_koc2` are the Japanese games;
`tekken3` / `tekken5_dw` / `tekken7` / `tekken8` are Tekken;
`western_heart` / `bannon` / `mdickie` are owner-original games;
`fill` is the current default generator fill (the status quo for
characters with no sourced moveset yet); `procedural` is hand-tooled /
procedural (legacy, last).

## Worked examples

**Stone Core (WWE/2K person, 2K26 charId 101):**
`order: [2k26, no_mercy, procedural]`. Default: his real 2K26 moveset
(251 slots assigned). Alternative offered: No Mercy. Legacy: procedural.

**Jun Akiyama (KoC2/VPW2 wrestler, NOT in 2K26):**
`order: [vpw2_koc2, procedural]`. Default: his full VPW2+KoC2 moveset.
No 2K26 alternative exists — do NOT offer one. 2K26 is never forced onto
him.

**Shinsuke Nakamura (WWE person AND a KoC2 wrestler, 2K26 charId 630):**
`order: [2k26, koc2, procedural]`. Default: his real 2K26 moveset (all 5
Kinshasa variants in their real slots). Alternative offered: KoC2.

**Pantera (Tekken character):**
`order: [tekken5_dw, tekken3, tekken7, tekken8, western_heart, procedural]`.
Default: his own Tekken 5: Devil Within set, then the King bank. No 2K26.

## Edge cases the UI must respect

- **Titan split (Mars ~17:25):** Abyss (charId 1347) and Great Khali
  (419) are STANDALONE characters — NOT Titan, NOT Titan attires. Titan
  itself has NO 2K26 moveset. Do not offer Abyss/Khali moves under Titan.
- **Under canon audit:** `the_aerialist` (Ricochet + Ospreay),
  `finxsse` (Brock + Eddie blend — ruling still open),
  `austin_theory` + `logan_paul` (both canon "The Algorithm" — audit
  recommends Logan Paul stays, Theory gets his own; awaiting Mars's
  ruling). Their 2K26 charIds are listed per real person in the index.
  The UI shows them as-is until Mars rules. For the Aerialist, charId
  822 is the Ricochet half ONLY — Ospreay has no 2K26 moveset. Do NOT
  merge `austin_theory` with the roster's `theory` entry (identity
  unconfirmed). `cain_elias` was cleared by the audit (book hybrid by
  design, NOT a fold).
- **Chyna:** canon name is Mars's call. Working label only.
- **Abyss / Khali:** canon names TBD (Mars's call). Working labels only.
- **Unclassified characters (21):** show the current fill and no source
  switcher until they are classified. Never guess an order.
- **Unchecked 209 wrestlers (158):** their 2K26 status is unknown, not
  negative. They keep their own-game movesets. If a later check finds a
  2K26 moveset for one, the index + priority update — the UI needs no
  code change.

## For the arcade side

This doc + the three JSONs are the contract. The creator UI owns the
switcher surface (select / pre-match / editor); this lane owns the data
and the rule. If the UI needs a field that is not here, say so — do not
infer ordering from anywhere else. The registry
(`assets/moves/moveset_sources.json`) remains the source of per-move
records; the priority file decides which source wins per character.
