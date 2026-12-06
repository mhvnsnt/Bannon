# Canon Audit — game canon vs book canon

**Roster:** `src/data/model_sources.json` on main @ `67f4dca7` (blob `d523d2ad`), **842 characters**.
**Canon:** `book_persons.json` — 168 persons, 106 keys (Books 1–7).
**Built from:** the canon-matching program (PR #435, `canon_matching.json` + `classification.json` + `target_join.json`) and the full model sweep inventory (670 shipped GLBs — GLB detection matches it exactly, 346/346 characters).
**Date:** 2026-11-25 (audit) · **Reframed 2026-12-05** (see the ruling box below). **Nothing was removed.**

## Ruling — Mars, 2026-12-05 20:14 (his words, in his own explanation)

> The characters in the game that aren't in the books were made to make sense
> through the God Within story — it is a divergence of game canon and book
> canon, but the same universe and storyline, just not written into the book
> because it wasn't thought of yet until the game was made; the game would
> have been completely boring if it was only the book with no extra
> stuff/characters/modes/content.

**So: the extra characters, modes, and content are PART of the game canon
(same universe, storyline branches, multiversal). This RESOLVES the old
keep-or-cut call as KEEP.** The buckets below are no longer a cut list.
They are a map of where each character sits between the two canons:

- **BOOK_CANON (138)** — in the books, verified or mapped.
- **GAME_CANON (511)** — not in the books, kept as game-canon divergences.
  This includes the old "REMOVE" 21, the old "VERIFY" 61, and the old
  "VERDICT" 416.
- **GAME_CANON_IDENTIFY (107)** — 2K26 stock slots with no identity yet.
  Kept; the open work is identifying who they are, not cutting them.
- **GAME_CANON_MAPPING (25)** — canon-matching proposals. Kept; the open
  work is which book character each one plays, not removal.
- **FUNCTIONARY (61)** — referees + staff, approved as a class.

The `verdict` column in `audit.csv` is unchanged: "in the books or not" is
a fact about `book_persons.json`, not a judgement. The `recommendation`
column now carries the ruling (`KEEP_GAME_CANON`, `IDENTIFY`,
`KEEP_GAME_CANON_MAPPING`, `KEEP`), and the new `game_canon_status`
column records the framing above. `audit.py` was updated so a re-run
reproduces the reframed recommendations.

## The answer (counts unchanged — the data is the same, the framing is new)

| Bucket | Count | What it is now |
|---|---|---|
| IN THE BOOKS (verified) | 137 | Key or name in `book_persons.json` — BOOK_CANON |
| MAPPED, decided by Mars | 1 | BLUE_P6 (Keith Lee — Mars ruled 2026-11-22) |
| Originals / numbered (Mars's design) | 9 | 4 original + 5 numbered game-only — GAME_CANON |
| Functionaries | 61 | 59 referee bases + 2 staff — approved as a class |
| **GAME CANON — Tripo, not in books** | **21** | **Was "REMOVE". Now: game-canon divergences, KEPT** |
| GAME CANON — roster says canon, no book record | 61 | Was "VERIFY". 60 with models; the gap is a book-record gap, not a cut question |
| GAME CANON — game models, not in books | 62 | Was "VERDICT". Real wrestlers with 2K/KoC2/WK models, KEPT |
| GAME CANON MAPPING — canon-matching, pending his call | 25 | Includes the 6 Book 5 purge victims; the call is which book character each plays |
| GAME CANON IDENTIFY — no identity at all | 107 | `2K26_NNN` keys, no model, no name — identify them, don't cut them |
| STUBS — no model, not in books | 355 | Named roster entries, no model yet — GAME_CANON, model work tracked in the 497 inventory |
| **Total roster** | **842** | |

**Characters with models:** 346 of 842. The other 496 are stubs with no model file yet.
**Characters with models and NO book record:** 144 (84 plain not-in-books + 60 roster-claims-canon) — all game canon now, kept.
**Mars already approved:** Kronos, Goldust, Summer Butterfly, Field Arrow, all 59 referee bases — recorded as KEEP.

## 1. GAME CANON — 21 Tripo characters, not in the books (was "REMOVE")

These are exactly what Mars flagged on 2026-11-25: Tripo models
(`assets/characters/`) of characters who were never introduced in the
books. Michiko and Silvertongue are in this list. **Per the 2026-12-05
ruling they STAY as game-canon characters** — the game would be boring
without the extra characters, and these were made to make sense through
the God Within story.

AWA_POP, BRUNO, CORNERSTONE, DOC_FRANK, DRAGO, JOHNNY_MUNDO, KEIJI_MUTO, KEVIN, KING_TYRANT, KINPO, **MICHIKO**, PANTERA, PURPLE_RAIN, SCIMITAR, **SILVERTONGUE**, SKULL, STAR, THEORY, TIGER_MASK, YUKIHYO, ZUI

Note: KEIJI_MUTO, TIGER_MASK and JOHNNY_MUNDO are real wrestlers — but their only model here is Tripo, not a game model. They stay as game canon; swapping in a real game model later is model work, not a canon decision.

Tripo itself is NOT the problem: 11 Tripo characters ARE in the books and stay — CAIN_ELIAS, EDWIN_KENNEDY, JAGER, PABLO, TITAN, KIKO_TANAKA, STICK_UP, VAIN_ABEL, RONYE, KRAY_Z, CODY_CALLAHAN.

## 2. GAME CANON — 61 characters the roster calls "canon" with no book record

The roster marks these `status: canon` and their bios say "Mars's book character" (e.g. Andre the Giant is "canon #98", canon_name "Behemoth") — but neither their key nor their canon_name appears anywhere in `book_persons.json`. Either the book file is missing them or the roster's canon claim is a game-canon divergence. **Either way they stay**: the gap is a bookkeeping question (is the book file missing them, or are they game-canon branches?), not a cut question.

ACID_TONGUE, ANACONDA, ANDRE_THE_GIANT, AUSTIN_THEORY, AXEL_HATCHETT, BIG_E, BIG_TOP_TANNER, BLACK_TIGER, BRADSHAW, BRICK_LUSTER, BRISK_CJ, BUCKSHOT_BAKER, BUFFALO_BILL, CEDAR, CENTER_FIELD, CIERRA, C_W_ASHFORD, DEACON_HOLT, DLO_BROWN, DUDE_LOVE, EBB, EVER_FIELD, FLANK, FOREST_ISLE, GAGE_TALLIS, GIDEON_TALLMAN, GOLDEN_GRAIN, GOLD_CIRCLE, GOLD_ROOT, HANK_HEATER, JACK_HYDE, JOHN_CENA, KENJI_BAMBOO, KINDLE, LITA, MARCO_DANGER, MASTER_SENSEI, MDICKIE_LEGEND, MORT_SWEENEY, NEXUS_PRIME, NORTH_STERLING, ORANGE_BULLET, POCKET_BOONE, PORTAL, PYLON, REVOLT, RICOCHET, RIC_FLAIR, SHIPWRIGHT, SKY_BRIDGE, STEPHANIE_MCMAHON, TARZANIAN_DEVIL, TITUS_ONEIL, TRAP_SHINOBI, TREY_GROVE, TRIPLE_H, VADER, WICKED_PATH, WISTERIA_VALE, WISTERIA_WAVE, WRECK_PATTERSON

(Summer Butterfly and Field Arrow were in this bucket too — Mars already approved them, so they are KEEP.)

## 3. GAME CANON — 62 characters with real game models, not in the books

Real wrestlers with 2K26 / 2K19 / Wrestle Kingdom models, no book record. **Kept as game canon.** The only open question per character is whether it maps onto a book character — a mapping call, not a removal. (Goldust is in this list but already approved — KEEP.)

ABYSS, ALEXA_BLISS, ARASHI, BIANCA_BELAIR, BRAIN_DAMAGE, BRAY_WYATT, BRODIE_LEE, BRON_BREAKKER, CHYNA, CODY_RHODES, DANIEL_GARCIA, EDDIE_GUERRERO, EL_GRANDE_AMERICANO, GOLDUST (approved), GREAT_KHALI, HUSKY_HARRIS, ISHOWSPEED, IYO_SKY, JEAN, JEY_USO, KAZUNARI_MURAKAMI, KELLY_KELLY, KENDAL_GREY, LIV_MORGAN, LUKE_HARPER, MAGDALENA, MARS, MICHAEL_COLE, MIKE_ROME, MIL_MUERTES, MINORU_TANAKA, NAOFUMI_YAMAMOTO, NIA_JAX, NIC_NEMETH, OSAMU_NISHIMURA, RAZOR_GNARLY, RHEA_RIPLEY, RING_BELL_STAFF, ROMAN_REIGNS, RUSEV, RYBACK, SABU, SALVADOR, SATURN, SAWYER_WRECK, SENATOR_MITTS, SHAWN_MICHAELS, SKIP_SHEFFIELD, STAN_HANSEN, SUICIDE, SUPER_DRAGON, TAIYO_KEA, TAKESHI_RIKIO, TERRY_FUNK, THE_FIEND, THE_MIZ, THE_VELOCITY, TORRIE_WILSON, TREVOR_LEE, VINCENT, VINCE_M, WADE_BARRETT

Notes: MARS is a proposal character ("Mars (The War), Dynasty enforcer") — not the user. MAGDALENA is held for Mars's design call (missing garments). Most of these carry the bio line "PROPOSAL — not canon until Mars approves" — the roster itself labels them proposals; per the ruling the proposal label now means "book-fit mapping pending", not "cut candidate".

## 4. GAME CANON MAPPING — 25 canon-matching book fits, pending his call

The canon-matching program proposed these real wrestlers as book characters. Kept as game canon; the pending call is which book character each one plays. **Includes the 6 Book 5 purge victims** (Blitz, Avalanche, Pyro, Voltage, The Patriot, The Widowmaker) — fitting a legend there means their book character dies in the Book 5 purge; each has an original-name alternative in `canon_matching.json`.

AJ_LEE_15, ASUKA, BAYLEY, BECKY_LYNCH, BOOKER_T, BRITISH_BULLDOG, CHARLOTTE_FLAIR, DIAMOND, DREW_MCINTYRE, DUSTY_RHODES, GUNTHER, KEVIN_OWENS, KOFI_KINGSTON, LEX_LUGER, MACHO_MAN_RANDY_SAVAGE, MR_PERFECT, RAVISHING_RICK_RUDE, REY_MYSTERIO, ROWDY_RODDY_PIPER, R_TRUTH, SETH_ROLLINS, SHEAMUS, TRISH_STRATUS, ULTIMATE_WARRIOR, YOKOZUNA

## 5. GAME CANON IDENTIFY — 107 characters with no identity

Keys like `2K26_106`, `2K26_1020` — WWE 2K26 stock characters whose identity was never resolved. No model, no name, moveset only. **Kept; the work is identification** (via the SDB name join or the Tier-4 model), not removal. The canon program classed all 107 UNNAMED.

## 6. STUBS — 355 named roster entries with no model yet

Roster entries with no GLB file. Mostly #388 moveset stubs: bios read "PROPOSAL — not canon until Mars approves... Real 2K26 model pending — Tier-4 CAK, not yet extracted; stand-in body until the stock model lands." Not playable, not visible in the game — **but not cut candidates either**: they are game-canon roster entries whose open work is model sourcing, tracked in the 497 inventory (`docs/roster-497-inventory/`). Examples: HULK_HOGAN_02, BUBBA_RAY, D_VON, SHAWN, JIM_THE_ANVIL_NEIDHART, ABRA, ACE, ADAM.

## 7. What's already fine

- **137 in the books** (74 by key, 63 by name) — 135 with models; TANK and REY_FENIX are book characters still waiting for a model.
- **BLUE_P6** — mapped, decided by Mars 2026-11-22 (Keith Lee).
- **4 originals, 5 numbered** — Mars's own designs.
- **59 referees + 2 staff** — functionaries, approved as a class.
- **Mars-approved:** KRONOS, GOLDUST, SUMMER_BUTTERFLY, FIELD_ARROW.

## Method and caveats

- "In the books" = the roster key, or the character's name / canon_name, appears in `book_persons.json` (168 persons, 106 keys), or the canon-matching program recorded a DECIDED entry. Proposals do not count.
- The roster's own `status` field was NOT taken at face value: 64 characters marked `status: canon` have no book record — 63 are listed in §2, 1 mapped (BLUE_P6). The roster's canon claim and the book file disagree on those; per the ruling the disagreement is a game-canon branch, not a removal.
- 32 book keys have no roster character under that exact key — NOT a gap: those book characters live in the roster under real-wrestler keys (JUDAS_MESSIAH as CHRIS_JERICHO, BIG_CASH as KEVIN_NASH, VATO as SCOTT_HALL, CLUB_GOD as CLUB_GOD). The audit matches them by name/canon_name.
- Source = the character's GLB paths (default + attires + model_sources) and the `game` field: Tripo = `assets/characters/` (western-heart), 2K26/2K19/etc. = `assets/models/<game>/`, KoC2/VPW2/WK likewise. A character is "Tripo" only if its models are Tripo; mixed-source characters are listed by their default model's source.
- The 496 no-model stubs are #388 roster/moveset entries, not shipped models — the sweep's shipped set is 670 GLBs across 346 characters, and this audit's GLB detection matches the sweep inventory exactly (346/346, 0 mismatches).

## Files

- `audit.csv` — all 842 roster characters: key, name, canon_name, roster status, verdict, recommendation, reason, primary source, all sources, games, default GLB, attire count, program class, head_canon, approval note, game_canon_status.
- `not_in_books.csv` — the 546 not-in-books rows (439 named + 107 unnamed) in the same columns.
- `audit.py` — the audit script (re-runnable; reproduces the reframed recommendations).
- `RULING-2026-12-05.md` — Mars's ruling in his words and what it changed.
- `model_sources_main.json` — the roster as fetched from main @ `67f4dca7` (in the original audit record, WWE-2k-repo `docs/lane-records/bannon-canon-audit/`).
