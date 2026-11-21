# WMXIX moves — what landed in Bannon and what it is

**Bannon locations:** `assets/moves/wmxix-specials-99.json` (99 named
specials, names only), `assets/moves/wmxix-mpc-index.json` (870 motion
IDs → 1,905 YANM clips, index only), `assets/moves/wmxix-wprm-decode.json`
(move-definition DB), `assets/moves/wmxix-emotname-map.json` (entrance /
taunt / win clip index). Landed 2026-11-19 by the wrestling full-pull
wiring lane.

**Wiring outcome (same full-pull job):** the 36 generic-term candidates
were checked against the live library; the unique generic names with a
real engine key go into `assets/moves/bannon_move_library.json` (see
`docs/MOVESET_2K.md` for the current count). The 56 WWE persona/finisher
names go into `assets/moves/wmxix-pending-renames.json` as PENDING —
they need Mars's Bannon-canon renames before they can enter the library.
The 2 exact duplicates (Spear, Full Nelson Slam) were NOT added. The 5
family overlaps were decided per the dedupe note below: Tombstone
Piledriver, Powerbomb, Brainbuster and Superkick added as distinct
entries; Dragon Sleeper NOT added (Bannon already has the Dragon Sleeper
Hold submission).

**These are NAMES ONLY.** No animation clip is identified for any special
— the gameplay animations live in `//motion/move.mpc` on the ISO under a
numeric index, and the wrestler → motion-ID assignment table was never
found. The MPC index is the map for a future ISO extraction lane.

---

# WMXIX named specials — 99 moves, 45 wrestlers (names only, no clips)

Source: `//menu/menu.mpq` per-wrestler profile blocks @ 0x5B52B–0x62500, surveyed
2026-10-21 (`western-heart/teardown/wmxix/WMXIX-MOVE-NAME-SURVEY-2026-10-21.md`,
Appendix B). Machine-readable version: `wmxix-specials-99.json`.

**These are NAMES ONLY.** No animation clip is identified for any of them — the
gameplay animations live in `//motion/move.mpc` under a numeric index, and the
wrestler → motion-ID assignment table was never found (see `WMXIX-MPC-INDEX.json`
for the 870 addressable motion IDs, and the W4b/W4c decode docs for the full story).

**Bannon naming:** Bannon's move library uses proprietary names (no trademarks).
Persona/finisher names below need Bannon-canon renames — Mars's call. See
`DEDUPE-NOTE.md` for the dedupe verdicts (2 exact duplicates, 5 family overlaps).

| Wrestler | WMXIX slot | Bannon position | Move name | Status |
|---|---|---|---|---|
| THE ROCK | Front Grapple | STANDING_FRONT | Rock Bottom | New candidate |
| THE ROCK | Upper Down Grapple Facing Up | GROUNDED_HEAD | People's Elbow | New candidate |
| THE ROCK | Irish Whip Grapple | ROPE_REBOUND | People's Spine Buster | New candidate |
| TRIPLE H | Front Grapple | STANDING_FRONT | Pedigree | New candidate |
| TRIPLE H | Rear Grapple | STANDING_REAR | Reverse Suplex | New candidate |
| HULK HOGAN | Front Grapple | STANDING_FRONT | Hulk Up Combination | New candidate |
| HULK HOGAN | Running Strike | RUNNING | Axe Bomber | New candidate |
| UNDERTAKER | Front Grapple | STANDING_FRONT | Last Ride | New candidate |
| UNDERTAKER | Rear Grapple | STANDING_REAR | Dragon Sleeper | Family overlap — see note |
| UNDERTAKER | Front Grapple | STANDING_FRONT | Tombstone Pile Driver | Family overlap — see note |
| KURT ANGLE | Front Grapple | STANDING_FRONT | Angle Slam | New candidate |
| KURT ANGLE | Lower Down Grapple Facing Down | GROUNDED_LEG | Ankle Lock | New candidate |
| KURT ANGLE | Rear Grapple | STANDING_REAR | Multiple German Suplex | New candidate |
| BOOKER T | Attack from Turnbuckle | TOP_ROPE | Rolling Guillotine Leg Drop | New candidate |
| ROB VAN DAM | Attack from Turnbuckle | TOP_ROPE | Five Star Frog Splash | New candidate |
| ROB VAN DAM | Weapon Attack | — (no Bannon position) | Van Daminator | New candidate |
| BROCK LESNAR | Front Grapple | STANDING_FRONT | F-5 | New candidate |
| BROCK LESNAR | Attack from Turnbuckle | TOP_ROPE | Shooting Star Splash | New candidate |
| EDGE | Lower Down Grapple Facing Up | GROUNDED_LEGS | Edgecator | New candidate |
| EDGE | Rear Grapple | STANDING_REAR | Edge O'matic | New candidate |
| STACY KEIBLER | Front Grapple | STANDING_FRONT | Lip Lock | New candidate |
| STACY KEIBLER | Rear Grapple | STANDING_REAR | Golden Hip | New candidate |
| REY MYSTERIO | Springboard Attack | SPRINGBOARD | 619 | New candidate |
| REY MYSTERIO | Attack from Top Rope | TOP_ROPE | West Coast Pop | New candidate |
| REY MYSTERIO | Rear Grapple | STANDING_REAR | Mysterio Rana | New candidate |
| CHRIS JERICHO | Front Grapple | STANDING_FRONT | Walls of Jericho | New candidate |
| CHRIS JERICHO | Springboard Attack | SPRINGBOARD | Lionsault | New candidate |
| CHRIS JERICHO | Rear Grapple | STANDING_REAR | Flashback | New candidate |
| CHRIS BENOIT | Front Grapple | STANDING_FRONT | Crippler Crossface | New candidate |
| CHRIS BENOIT | Attack from Turnbuckle | TOP_ROPE | Diving Headbutt | New candidate |
| CHRIS BENOIT | Rear Grapple | STANDING_REAR | Multiple German Suplex | New candidate |
| TRISH STRATUS | Front Turnbuckle Grapple | CORNER | Stratusphere | New candidate |
| TRISH STRATUS | Rear Grapple | STANDING_REAR | High Angle Rolling Clutch Pin | New candidate |
| KANE | Rear Grapple | STANDING_REAR | Reverse Suplex | New candidate |
| BUBBA RAY DUDLEY | Rear Grapple | STANDING_REAR | Bubba Bomb | New candidate |
| BUBBA RAY DUDLEY | Double Team Grapple | — (no Bannon position) | Dudley Death Drop | New candidate |
| BUBBA RAY DUDLEY | Front Grapple | STANDING_FRONT | Diamond Cutter | New candidate |
| SHAWN MICHAELS | Front Grapple | STANDING_FRONT | Sweet Chin Music | New candidate |
| SHAWN MICHAELS | Attack from Turnbuckle | TOP_ROPE | Diving Elbow Drop | New candidate |
| SHAWN MICHAELS | Rear Grapple | STANDING_REAR | Japanese Rolling Clutch Pin | New candidate |
| EDDIE GUERRERO | Attack from Turnbuckle | TOP_ROPE | Frog Splash | New candidate |
| EDDIE GUERRERO | Lower Down Grapple Facing Down | GROUNDED_LEG | Lasso from El Paso | New candidate |
| EDDIE GUERRERO | Front Grapple | STANDING_FRONT | Splash Mountain Bomb Pin | New candidate |
| BIG SHOW | Rear Grapple | STANDING_REAR | Eye of the Hurricane | New candidate |
| MATT HARDY | Attack from Turnbuckle | TOP_ROPE | Mattitude Guillotine Leg Drop | New candidate |
| MATT HARDY | Rear Grapple | STANDING_REAR | Flashback | New candidate |
| JEFF HARDY | Attack from Turnbuckle | TOP_ROPE | Swanton Bomb | New candidate |
| JEFF HARDY | Front Grapple | STANDING_FRONT | Twist of Fate | New candidate |
| JEFF HARDY | Rear Grapple | STANDING_REAR | High Angle Rolling Clutch Pin | New candidate |
| LITA | Front Grapple | STANDING_FRONT | Twist of Fate | New candidate |
| LITA | Rear Grapple | STANDING_REAR | Spinout Power Bomb Pin | New candidate |
| RIC FLAIR | Front Grapple | STANDING_FRONT | Nature Boy Special | New candidate |
| RIC FLAIR | Rear Grapple | STANDING_REAR | Reverse Suplex | New candidate |
| SCOTT STEINER | Upper Down Grapple Facing Down | GROUNDED_HEAD | Steiner Recliner | New candidate |
| SCOTT STEINER | Front Grapple | STANDING_FRONT | Steiner Screw Driver | New candidate |
| SCOTT STEINER | Rear Grapple | STANDING_REAR | Tilt Slam | New candidate |
| CHRISTIAN | Rear Grapple | STANDING_REAR | Unprettier | New candidate |
| CHRISTIAN | Front Grapple | STANDING_FRONT | Gordbuster | New candidate |
| D-VON DUDLEY | Double Team Grapple | — (no Bannon position) | Dudley Death Drop | New candidate |
| D-VON DUDLEY | Front Grapple | STANDING_FRONT | Power Bomb | Family overlap — see note |
| THE HURRICANE | Rear Grapple | STANDING_REAR | Eye of the Hurricane | New candidate |
| BATISTA | Front Grapple | STANDING_FRONT | Sit Down Power Bomb | New candidate |
| BATISTA | Rear Grapple | STANDING_REAR | Tilt Slam | New candidate |
| JOHN CENA | Front Grapple | STANDING_FRONT | Death Valley Driver | New candidate |
| JOHN CENA | Rear Grapple | STANDING_REAR | Protoplex | New candidate |
| TORRIE WILSON | Rear Grapple | STANDING_REAR | Japanese Rolling Clutch Pin | New candidate |
| VICTORIA | Front Grapple | STANDING_FRONT | Widow's Peak | New candidate |
| VICTORIA | Rear Grapple | STANDING_REAR | Reverse DDT | New candidate |
| STEVE AUSTIN | Front Grapple | STANDING_FRONT | Stone Cold Stunner | New candidate |
| STEVE AUSTIN | Rear Grapple | STANDING_REAR | Cobra Clutch | New candidate |
| GOLDUST | Front Turnbuckle Grapple | CORNER | Shattered Dreams | New candidate |
| GOLDUST | Front Grapple | STANDING_FRONT | Curtain Call | New candidate |
| VINCE McMAHON | Front Grapple | STANDING_FRONT | Stone Cold Stunner | New candidate |
| VINCE McMAHON | Upper Down Grapple Facing Up | GROUNDED_HEAD | People's Elbow | New candidate |
| VINCE McMAHON | Side Down Grapple Facing Up | GROUNDED_SIDE | Running Leg Drop | New candidate |
| STEPHANIE McMAHON | Front Grapple | STANDING_FRONT | Full Swinging Slap | New candidate |
| STEPHANIE McMAHON | Rear Grapple | STANDING_REAR | Grapevine Choke | New candidate |
| STEPHANIE McMAHON | <[ WILLIAM REGAL | — (no Bannon position) | Regal Stretch | New candidate |
| WILLIAM REGAL | Front Grapple | STANDING_FRONT | Power of the Punch | New candidate |
| DAWN MARIE | Rear Grapple | STANDING_REAR | Reverse Momo Clutch Pin | New candidate |
| TAJIRI | Front Grapple | STANDING_FRONT | Buzzsaw Kick with Poisonmist | New candidate |
| TAJIRI | Rear Turnbuckle Grapple | CORNER | Tarantula | New candidate |
| AL SNOW | Front Grapple | STANDING_FRONT | Snow Plow | New candidate |
| AL SNOW | Rear Grapple | STANDING_REAR | Full Nelson Face Drop | New candidate |
| CHAVO GUERRERO | Front Grapple | STANDING_FRONT | Brainbuster | Family overlap — see note |
| CHAVO GUERRERO | Rear Grapple | STANDING_REAR | High Angle Rolling Clutch Pin | New candidate |
| RANDY ORTON | Front Grapple | STANDING_FRONT | Diamond Cutter | New candidate |
| RANDY ORTON | Rear Grapple | STANDING_REAR | German Suplex Pin | New candidate |
| CHRIS NOWINSKI | Front Grapple | STANDING_FRONT | Honor Roll | New candidate |
| CHRIS NOWINSKI | Rear Grapple | STANDING_REAR | Reverse DDT | New candidate |
| TEST | Front Grapple | STANDING_FRONT | Sideswipe Falling Power Bomb | New candidate |
| TEST | Rear Grapple | STANDING_REAR | Test Drive | New candidate |
| LANCE STORM | Lower Down Grapple Facing Up | GROUNDED_LEGS | Sharpshooter | New candidate |
| LANCE STORM | Front Grapple | STANDING_FRONT | Super Kick | Family overlap — see note |
| RIKISHI | Rear Grapple | STANDING_REAR | Full Nelson Slam | DUPLICATE — already in Bannon |
| RIKISHI | Turnbuckle Lower Grapple | CORNER | Stink Face | New candidate |
| GOLDBERG | Front Grapple | STANDING_FRONT | Jack Hammer | New candidate |
| GOLDBERG | Running Strike | RUNNING | Spear | DUPLICATE — already in Bannon |
| GOLDBERG | Rear Grapple | STANDING_REAR | Tilt Slam | New candidate |

## Notes

- **Regal Stretch row:** the source survey doc's row for this move has a corrupted
  category cell (`<[ WILLIAM REGAL`) and sits in Stephanie McMahon's block, but the
  move is William Regal's. Slot is unmapped in the JSON — do not guess; a re-read
  of menu.mpq would settle it.
- **Stone Cold Stunner ×2:** listed for both Steve Austin and Vince McMahon — the
  only special name that occurs twice (each wrestler's profile names their own).
- **Weapon Attack (Van Daminator)** has no Bannon move-library position — it belongs
  to a weapon system, not a moveset. **Double Team Grapple (Dudley Death Drop ×2)**
  is tag-team only; Bannon has no tag-team moveset equivalent.
- **Attack from Turnbuckle → TOP_ROPE** is a mechanical mapping; the wiring lane
  should confirm per move (some turnbuckle attacks may belong in CORNER).

---

# Moves dedupe note — XIX specials vs Bannon's move library

**Dedupe base:** `assets/moves/bannon_move_library.json` on Bannon branch
`wwe2k-wireup`, branch tip (fetched via API this lane): **144 moves**
(48 grapples, 22 dives, 19 submissions, 29 strikes, 12 ground, 6 pins,
8 taunts) + 6 positions. The local sparse clone at
`~/workspace/bannon-glb-copy/Bannon` is at 55ec872 (139 moves) — one commit
behind the tip (7cb6407e added Core Stunner, Piledriver, Tusk Driver, Gore,
Spear). Dedupe was run against the tip, not the stale clone.

**Method:** exact match on normalized names (lowercased, punctuation
stripped), plus substring matching both ways for family overlaps. Checked
this lane, 2026-11-19.

## Verdicts

### Exact duplicates — DO NOT ADD (2)

| XIX special | Wrestler / slot | Bannon entry |
|---|---|---|
| Spear | Goldberg / Running Strike | `Spear` (strikes) |
| Full Nelson Slam | Rikishi / Rear Grapple | `Full Nelson Slam` (grapples) |

### Family overlaps — wiring lane decides whether it is the same move (5)

| XIX special | Wrestler / slot | Bannon entry | Note |
|---|---|---|---|
| Dragon Sleeper | Undertaker / Rear Grapple | `Dragon Sleeper Hold` (submissions) | Same hold family; Bannon's is a submission, XIX's is a rear grapple. |
| Tombstone Pile Driver | Undertaker / Front Grapple | `Piledriver` (grapples) | Tombstone is a piledriver variant (head-down). Could be a distinct finisher variant or the same move. |
| Power Bomb | D-Von Dudley / Front Grapple | `Rebound Powerbomb` (grapples) | Bannon's is a rebound variant; a plain front-grapple powerbomb may still be missing. |
| Brainbuster | Chavo Guerrero / Front Grapple | `Top Rope Brainbuster` (grapples) | Bannon's is top-rope only; a standing front-grapple brainbuster may still be missing. |
| Super Kick | Lance Storm / Front Grapple | `Superkick Verdict` (strikes) | Same strike family; Bannon's name is a finisher-style variant. |

### New candidates (92)

92 of the 99 specials have no exact or family match in Bannon's library.
Of those, 36 carry the `generic_term` flag in `wmxix-specials-99.json`
(plain descriptive wrestling vocabulary — e.g. Reverse Suplex, Ankle Lock,
Frog Splash, Tilt Slam). The other 56 are WWE persona/finisher names
(Rock Bottom, Pedigree, Stone Cold Stunner, F-5, 619, People's Elbow…)
that need Bannon-canon renames under Bannon's proprietary-names rule —
**Mars's call**. The `generic_term` flag is this lane's working
classification, not a legal verdict; even the generic ones need the
proprietary-naming check.

**All 92 are names + slot categories only — none has an animation clip.**
Bannon's move library entries route through `resolveGrapPos` into Bannon's
physics (no canned animation), so a name + position + engine key is enough
to *list* a move — but the XIX moves' `pos` (GRAPPLE_POSITIONS key) still
needs assigning per move by the wiring lane. The `bannon_position` in the
JSON is the `_positions` slot (STANDING_FRONT etc.), not the engine key.

## What the other move files are

| File | What it holds | Bannon use |
|---|---|---|
| `WMXIX-MPC-INDEX.json` (copy) | 870 motion IDs → 1,905 YANM clips in `//motion/move.mpc`, each with exact file offset + size. Container fully decoded. | The index for a future extraction lane (needs the ISO). Numeric IDs only — no names. Wrestler assignment NOT in this table. |
| `WMXIX-WPRM-DECODE.json` (copy) | The `sys/wprm` move-definition database: Table A (69 groups, 1,149 named records) + Table B (26 groups, 94 records) mapping move commands → motion names + variants + flags. | Reference for the move-definition layer. Keyed by move, not by wrestler; names are 4-char motion IDs, not human move names. |
| `emotname-clip-map.json` | 167 ringmotion clip files → EMotName labels (115 named, 52 blank). | The entrance/taunt/win library index. These are NOT gameplay moves — do not add them to the move library as grapples (WH's `WMXIX-MOVES.json` made exactly that mistake and had to be corrected with provenance notes). |
| `atr_all_events.json` (in `animations/`) | Per-clip `.atr` event records (camera/effect cues: `{a, b, type, tick, param}`). | Companion metadata for the clips; event semantics not fully decoded. |

## What was NOT extractable (moves)

- **No gameplay move animation is name-mapped.** The chain
  named-special → wrestler moveset table → motion ID → YANM clip is
  broken at the moveset table: it was not found in any data file, package
  leaf, or static DOL table (W4b + W4c Ghidra XREF both exhausted the
  static trail). The documented crack is Dolphin runtime observation
  (breakpoint on `FUN_800364F0` / `FUN_8007609C` / `FUN_80075FB8` while
  performing each special) — needs the ISO + Dolphin, neither on this VM.
- **The 1,905 gameplay clips themselves are still in `move.mpc` on the
  ISO.** Only the index is in the repo. Extracting them needs the ISO
  (lives in another agent's local working copy) + the range reader +
  `extract_yanm.py`.
- **`WMXIX-MOVES.json` (WH moveset library) is NOT staged as move data.**
  Its 169 "Mat Legends Grapple" entries are provisional registry labels
  for the entrance/taunt/win clips, not real move names; WH already
  annotated 111 of them with provenance corrections. Staging it as Bannon
  move data would import the mislabeling. The corrected view is
  `emotname-clip-map.json` (this dir) + the samples in `animations/`.
