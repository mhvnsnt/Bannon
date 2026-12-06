# Roster 497 inventory — names with data but no model yet

**Source:** `src/data/model_sources.json` on Bannon main @ `ae5c21e` (2026-12-06),
842 characters. **496 have no model** (default_model empty, no attire GLB,
no model_sources GLB). The brief's "497" was the 2026-11-22 snapshot at head
`81593c0f`; one name has landed a model since, so the current count is 496.
**Nothing was deleted or cut.** Every name stays on the roster.

## Headline counts

| Status | Count |
|---|---|
| No model in hand anywhere | 474 |
| Model file exists in the repo but is already cast as another character | 14 |
| Looked like a match, verified as the wrong person | 8 |
| Clean, unambiguous wire-up available in this run | **0** |
| **Total no-model** | **496** |

| Data the 496 do have | Count |
|---|---|
| Bio naming a WWE 2K26 charId | 496 / 496 |
| Roster.json entry | 491 / 496 (missing: ANDRE_THE_GIANT, DUDE_LOVE, AKIRA_TOZAWA, DLO_BROWN, REY_FENIX — all book characters; their movesets exist by charId) |
| Moveset in `assets/moves/moveset_2k26_index.json` (by key or charId) | 421 / 496 |
| No moveset at all | 75 (69 unnamed `2K26_NNN` slots + 3 referee bases 567–569 + ROBERT_INKAN, MARCUS_BROWN, ZARIA_OVERLAY) |

By canon verdict: NOT_IN_BOOKS 355 · NOT_IN_BOOKS_UNNAMED 107 ·
PROPOSAL_PENDING 24 · FUNCTIONARY 5 · ROSTER_CANON_NO_RECORD 3 · IN_BOOKS 2
(TANK, REY_FENIX — both book characters still waiting for a model).

## Why 0 models landed in this run — the honest answer

The task was to pull in the real models available in this run. The check ran
against every GLB in the Bannon repo (3,885 files, full tree listing at main
`ae5c21e`) plus the KoC2/VPW2/Tripo pulls in it. The result:

1. **474 names have no model file anywhere in hand.** Their models live in
   the 2K26 Tier-4 CAKs, which are not yet extracted (disk-gated; the stock
   audit found only 40 of 936 charId model `.mcd` files in hand, 894 not
   located in any catalog held — see `2K26_STOCK_COVERAGE.md`). No download,
   no hand-tooling: per Mars's rule, a model that exists in the game files
   is pulled from the files, and these files are not extracted yet. The
   unblocker is the Tier-4 extraction, not a hunt.
2. **14 names have a same-name GLB that is already cast as another roster
   character.** Wiring the same file to a second key would put one body on
   two characters. That is a casting decision for Mars, not a silent wire-up.
   See the table below.
3. **8 names looked like matches and are the wrong person** — verified
   against the SDB name join in each bio. Wiring them would have been a
   Titan-class mistake (two real people, one body). They are listed so the
   next lane does not re-make the match.

No model was hand-built. No name was cut. No file was wired on a guess.

## The 14 — model in hand, cast elsewhere (Mars's call)

| No-model key | GLB in hand | Currently cast as | The call needed |
|---|---|---|---|
| REY_MYSTERIO | `assets/models/2k26/rey_mysterio/rey_mysterio_default.glb` | VORTEX (book character, donor body) | Share the file, or pull a second Rey era? |
| JORDYNNE_GRACE | `assets/models/2k26/jordynne_grace/jordynne_grace_default.glb` | BANSHEE (donor body) | Share the file, or pull a second era? |
| KEVIN_335 | `assets/models/2k26/kevin_nash/kevin_nash_default.glb` | KEVIN_NASH | Same person, two keys (SDB join: charId 335 is Kevin Nash). Merge the keys or share the file? |
| STEPHANIE | `assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_raw_2002.glb` (+ WM16 2018) | STEPHANIE_MCMAHON | Same-person check: is roster STEPHANIE the same Stephanie? |
| BRAY | `assets/models/2k26/bray_wyatt/bray_wyatt_2013.glb` (2016, 2018 also in repo) | BRAY_WYATT | Short key vs full key — same person? |
| RANDY | `assets/models/2k26/randy_orton/randy_orton_rated_rko.glb` (+ retro eras) | RANDY_ORTON | Short key vs full key — same person? |
| AJ | `assets/models/2k26/aj_styles/aj_styles_default.glb` (+ eras) | AJ_STYLES | Short key vs full key — same person? |
| KURT | `assets/models/2k26/kurt_angle/kurt_angle_default.glb` | PROFESSOR (donor body) | Share the file, or pull a second era? |
| KELLY | `assets/models/2k26/kelly_kelly/kelly_kelly_default.glb` | KELLY_KELLY | Short key vs full key — same person? |
| ALEX | `assets/models/2k26/alex_shelley/alex_shelley_default.glb` | KRAKEN (donor body) | Share the file, or pull a second era? |
| EL_GRANDE | `assets/models/2k26/el_grande_americano/el_grande_americano_default.glb` | EL_GRANDE_AMERICANO | Short key vs full key — same person? |
| HANK | `assets/models/2k26/hank_heater/hank_heater_default.glb` | HANK_HEATER | Short key vs full key — same person? |
| RED | `assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb` | RED_CLOUD | Short key vs full key — same person? |
| REY | `assets/models/2k26/rey_mysterio/rey_mysterio_default.glb` | VORTEX | Short key vs full key — same person as REY_MYSTERIO? |

Note on the short keys (BRAY, RANDY, AJ, KELLY, EL_GRANDE, HANK, RED, REY,
STEPHANIE): each is a 2K26 stock stub whose bio names a charId; whether it
is the same person as the full-name key is an identity check (SDB name join
+ charId), not assumed here. If any short key IS the same person, the fix is
a key merge per Mars's "same person is always one character" rule — not a
second wiring of the same GLB.

## The 8 false positives — do NOT wire these

| No-model key | Tempting GLB | Why it is wrong (verified) |
|---|---|---|
| TOM | `assets/models/koc2/creator-fullcolor/tom-howard.glb` | Roster TOM is 2K26 charId 822 (CameraGuyTom), not KoC2 Tom Howard |
| JAMAL | `assets/models/koc2/creator-fullcolor/jamal.glb` | Roster JAMAL is 2K26 stock charId 1301, not KoC2 Jamal |
| EDDIE | `assets/models/2k26/eddie_guerrero/eddie_2k22_textured.glb` | Roster EDDIE is 2K26 stock "Eddie Pop" (charId 1092), not Eddie Guerrero |
| JOHN | `assets/models/2k19/johnny_mundo/john_morrison_21_01.glb` | Roster JOHN is 2K26 stock "John Herman" (charId 1093), not John Morrison |
| JOHNNY | `assets/models/2k26/johnny_mundo/johnny_mundo_default.glb` | Roster JOHNNY is 2K26 stock "Johnny Gargano" (charId 691), not Johnny Mundo |
| HEATH | `assets/models/vpw2/heath_broker/heath_broker_default.glb` | Roster HEATH is 2K26 stock "Heath Manhattan" (charId 1096), not VPW2 Heath Broker |
| BRUTUS_1028 | `assets/models/BRUTUS.glb` | Roster BRUTUS_1028 is 2K26 stock "Brutus Creed" (charId 1028), not the BRUTUS character |
| TANK | `assets/models/2k26/tank_shackle/tank_shackle.glb` + `assets/models/env/mdickie/world/il/Tank.glb` | Roster TANK is 2K26 stock "Tank Ledger" (charId 1245) and a book character; the mdickie Tank.glb is an environment prop, not a wrestler |

## What genuinely remains

1. **Tier-4 CAK extraction (474 names).** The models are in the 2K26 files
   Mars authorized pulling; they are not extracted yet. That is the
   unblocker for the bulk of the 496 — it waits on disk + the extraction
   lane, not on this inventory.
2. **The 14 casting calls above.** One decision per row (share the file,
   pull a second era, or merge duplicate keys). Each is a one-edit wiring
   once decided.
3. **Identify the 107 unnamed `2K26_NNN` slots** (SDB name join + Tier-4
   models). 69 of them have no moveset either.
4. **5 missing roster.json entries** (ANDRE_THE_GIANT, DUDE_LOVE,
   AKIRA_TOZAWA, DLO_BROWN, REY_FENIX) — all book characters, all with
   movesets by charId. Small data fix for a roster lane.
5. **75 with no moveset** — mostly unnamed slots; the named three
   (ROBERT_INKAN, MARCUS_BROWN, ZARIA_OVERLAY) + 3 referee bases need
   moveset records from the 2K26 files.

## Files

- `inventory.csv` — all 496 rows: key, name, canon verdict, roster status,
  2K26 charId, roster entry, moveset, model status, model note.
- Method: repo tree listing at main `ae5c21e` (255,867 paths, 3,885 GLBs);
  GLB matching by exact dir/basename slug + prefix, then every match
  verified against the character's bio / SDB name join / which roster key
  already references the file. KoC2 creator-fullcolor (142 unreferenced
  GLBs) and VPW2 checked the same way — only JAMAL matched, and it is the
  wrong person (see above).
