# King of Colosseum II — Bannon Wiring

**Source game:** King of Colosseum II (Spike, PS2, 2004, Japan-only,
SLPM-65602). CAGEMATCH #4 of all wrestling games (9.64). The 3D Fire Pro
successor: ~200 wrestlers (NJPW / NOAH / AJPW / ZERO-1 / WJ), a deep
timing-based grappling system, and a crowd-psychology system that scores
every match. **Lane E. Mars priority: TOP 2**, with Virtual Pro Wrestling 2.

**Rule of this directory:** data + specs + docs only. No UE C++ here —
Lane A owns the 2K UE wiring; C++ needs are flagged in the specs. The
extracted game data lives in western-heart
(`teardown/king-of-colosseum-2/`); this directory holds what Bannon wires
in from it.

## Docs

| Doc | What it is |
|---|---|
| `KOC2-GRAPPLING-WIRING-SPEC.md` | The clutch system (12 clutch types × 7 moves), timing windows, the escalation gate, fatigue/breathing/reversals, Powerballs, positional move families, shoot mounts, skills/parameters/styles, COM Logic AI-as-data. |
| `KOC2-CROWD-WIRING-SPEC.md` | Audience Ranking (the 7 scoring factors), the live-heat bridge to Neckbreaker's Crowd Momentum / Lane C P8, Powerball regain as a crowd mechanic, Match Maker, the shared crowd-state accumulator set. |

## Data (`../../assets/moves/`)

| File | What it is |
|---|---|
| `koc2-moveset-slots.json` | The per-wrestler moveset schema: 34 categories, 271 slots, button/position labels, specialty/finisher/voice flags. |
| `koc2-systems.json` | Styles (26 wrestle / 40 counter), match rules (7), skills + grades, parameters (offense/defense), COM Logic table list (20), titles (19), federations, Powerball rules, audience-ranking factors. |
| `koc2-roster.json` | **Real roster from the game data** (KC2FIRE.000 file 02010): 429 name entries, 363 distinct wrestlers, 52 with alternate versions. |
| `koc2-text-data.json` | **Real text-data counts**: string table (25 categories, 4,021 strings), music themes (240 titles), commentary (8,983 lines), threshold tables, grade grids. |

## Feel target (Mars's vision)

KoC2's systems feed the game **underneath** the Ultra Violence +
Neckbreaker mechanics layer (Lane C) and Bannon's physics (momentum,
weight, collision — not canned clips). KoC2 decides *what* happens and
*when* it is allowed; Bannon's physics decides *how* it looks and feels.
The game should feel like everything WWE games have always been missing,
built on a commercial industry standard.

## Extraction status (2026-11-19 — COMPLETE)

- ISO sourced from archive.org (`ps2-isos-and-translations`,
  `King of Colosseum II (Japan).7z`, md5/sha1/sha256-verified — see
  western-heart teardown TEARDOWN.md for provenance + hashes).
- **All 49,214 files extracted and decoded.** Spike container format +
  custom LZSS both reverse-engineered in this lane
  (`tools/kc2_extract.py`, `tools/koc2_lzss.py` in western-heart).
- Real data wired in from the ISO: the full roster (363 wrestlers),
  the 25-category string table (4,021 strings), 240 entrance themes,
  8,983 commentary lines, the AFS audio index (9,003 files), the
  threshold tables (likely the audience-score model — see the crowd
  spec), and 273 camera scripts. Full detail + open items in
  western-heart `teardown/king-of-colosseum-2/TEARDOWN.md`.
- Still open (documented, not claimed): TIM2 colour mapping, `.mdl`
  geometry, MVS motion layout, and the binary wrestler-parameter /
  moveset record layout in file 02010 (the record family is
  identified; field layout is a follow-up RE task).

## References (present-references rule)

- CAGEMATCH games list (rating-sorted): KoC2 #4, 9.64, 24 votes —
  https://www.cagematch.net/?id=77&sortby=colRating&sorttype=DESC
- Jerrold Ng FAQ/Movelist v1.0 (the systems reference; summarized, never
  copied verbatim) —
  https://www.neoseeker.com/king-of-colosseum-ii/faqs/87809-a.html
- GameSpot import review —
  https://www.gamespot.com/reviews/king-of-colosseum-ii-review/1900-6116996/
- ResHax TIM2 compression thread (community RE state) —
  https://reshax.com/topic/18443-king-of-colosseum-2-tim2-compression/
- KoC2 modding community FAQ (English menu mod, texture packs) —
  https://sites.google.com/view/kingofcolosseum2/faq
- Screenshots on disk: `~/workspace/showcase/vpw2-koc2/koc2-*.jpg`
  (Nakamura vs Tanahashi; Nagata vs Corino).
