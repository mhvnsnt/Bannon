# Bannon — Combo System + Class System (mix on top of WWE 2K26)

Owner order 2026-11-22. Record: ~/workspace/bannon-combo-class-system.md
Bricks: ~/workspace/bannon-combo-class/bannon-combo.js + bannon-combo.test.cjs,
~/workspace/bannon-combo-class/bannon-class.js + bannon-class.test.cjs
Status: workspace-only, headless-tested, NOT landed, NOT live in the playable build.

## 1. Combo system — what was built

Base: WWE 2K26 combo strings — pick the string, 1-2-3-4-5 hits.
Grammar: 2K22 Light/Heavy/Grapple presses (verified design in workspace records):
end Grapple = wrestling move, end Heavy = multi-strike sequence.
MAX_HITS = 5, from the 2K26 1-5 strings (owner direction). 2K22's top limit is 4,
which is lower, so 5 is the highest verified top limit. No old-game limit above 5
was found in workspace records.

Limits broken (owner rules, implemented):
- Giants and Powerhouses CAN do combo moves. isComboEligible(bodyClass) returns
  true for ALL body classes, including giant and powerhouse (and any future class
  string). 2K26's Giant/Powerhouse combo limit is removed.
- Selectable count: assignCombos(wrestler, combos) gives 0-30 combo slots
  (30 = 2K26 moveset-creator slots). A Giant/Powerhouse can have only a few combos
  and does NOT have to fill slots. 0 combos valid, 1 combo valid.
  Soft guide only: a Giant with >3 combos gets a WARNING (code giant-many-combos,
  BANNON-DEFINED), never a refusal. 3 combos gives no warning.
- NO combo capped at 2/3/4. createComboString(hits[]) accepts 1-5 hits, any strike
  order, mix-and-match freely like 2K25/2K24. 6 hits refused (too-many-hits).
- Damage scaling per hit: base light 6 / heavy 10 / grapple 14, +10% momentum per
  successive hit — BANNON-DEFINED, labelled in code.
- Breaker/counter hook: 2K22-style Breaker — defender guesses Light/Heavy/Grapple.
  Defaults OFF until the owner picks the escape system; when ON, a correct guess
  breaks the combo, a wrong guess does not.
- Validation: hits validated against the 35-move mod registry + a generic stock
  strike list. Unknown hits refused with machine-readable codes (unknown-move,
  unknown-hit, empty-combo, too-many-hits, needs-decode). No clip is ever faked.
  Mod-move hits are refused needs-decode until a decode lands (0 of the 35 mod
  moves are decoded; the 8 defs-only moves reuse stock 2K26 clips by ID but have
  no decoded clip).

Giant/Powerhouse proof (headless, re-verified by coordinator):
- isComboEligible('giant') = true, isComboEligible('powerhouse') = true.
- Big Cass as Giant, 5-hit combo Light/Light/Heavy/Heavy/Grapple:
  total damage 57.2, ender wrestling-move, 1 of 30 slots used, 29 free, no warnings.
  Big Cass stats from workspace records: 175 joints, 90,344 tris / 57,745 verts,
  largest body in hand, file big_cass.glb, next-best rig after Finn Bálor 2019
  (177 joints). Powerhouse doing the same 5-hit combo also valid (child proof).
- Tests: 22 passed, 0 failed (node bannon-combo.test.cjs, Node v24.22.1, no deps),
  re-run by coordinator 2026-11-23: 22/22.
  Proven: 5-hit valid; 2-hit and 3-hit valid (not forced to 5); 6-hit refused;
  Giant 1 combo valid; Giant 0 combos valid; Powerhouse 5-hit valid; Giant 4
  combos valid with warning only; 31-combo slot refusal; damage rising per hit;
  Breaker OFF/ON behaviour; mod-move hits refused needs-decode.

Render proof: NOT done in this task. Headless proof only. No new combo render
(stills/video) was generated for Finn / Big Cass / Elias / Enzo — that is still
owed. Do not claim a render exists. Existing Coup De Grace 2 renders (f213 impact
pass) are a different move, not a 5-hit combo render.

Blocked — exact source files missing: no 2K25 or 2K24 combo code file exists
anywhere in ~/workspace (searched 2026-11-22; the only 2K25 combo mention is the
Breakers design note in bannon-removed-features-gameplay.md). No "2K25 combo file"
path is claimed. The 2K25/2K24 mix-and-match behaviour is implemented from the
documented grammars plus the owner rules, labelled BANNON-DEFINED where no source
exists. Also blocked by decode, not by this brick: 0/35 mod moves decoded.

## 2. Class system — what was built

MIX of all systems ON TOP of WWE 2K26 way, no hard style lock.
Catalog: 16 labels, each with source game and a distinct BANNON-DEFINED
bonus/ability (all numbers BANNON-DEFINED, none claimed as 2K26/SvR/Def Jam/TNA
numbers). Max stack: SvR 1 + Def Jam 3 + TNA 1 = 5 labels.

- SvR 8 (SmackDown vs Raw 2006-2008): Powerhouse (+12 power / -4 speed, Power
  Slam: grapple damage +15%), High Flyer (+12 aerial, Aerial Precision: aerial
  damage +15%), Showman (+12 charisma, Crowd Fuel: momentum +20%), Brawler
  (+10 strike, Brawl Chain: strike damage +12%), Technician (+12 technical,
  Chain Grapple: reversal window +20%), Hardcore (+12 weapon, Weapon Mastery:
  weapon damage +18%), Dirty (Cheap Shot: dirty-tactic success +25%),
  Submission Artist (+12 submission, Lock Mastery: submission damage +15%).
- Def Jam 5 (Def Jam: Fight For NY): Streetfighter (Street Brawl: brawl damage
  +14%), Kickboxer (Kick Combo: kick damage +16%), Martial Arts (Counter Strike:
  counter damage +18%), Submission (Joint Lock: opponent submission-escape
  difficulty +20%), Wrestling (Suplex Chain: grapple damage +12%). Pick 1-3,
  they stack.
- TNA 3 (TNA Impact!): Power (Heavy Hands: strike damage +10%), Speed (Blitz:
  speed +15%), Technical (Mat Game: reversal window +15%).
- WWE 2K26 layer: attributes / abilities / paybacks, stats-only learnability
  (see below). Class is a label, not a lock.

No-lock proof (tested):
- Powerhouse with aerial 80 learns Frog Splash (needs aerial 70) — true.
- Technician with power 80 learns Powerbomb (needs power 70) — true.
- Same stats + 4 different SvR classes + classless all give identical
  learnability verdicts on every sample move — canLearnMove never consults class.
- Stat-gate: High Flyer with aerial 40 is refused Frog Splash (needs 70), detail
  {stat: 'aerial', need: 70, have: 40}, verdict "stats-only". Same wrestler still
  learns Basic Dropkick (needs aerial 30). Multi-stat move fails on any single
  short stat (Superkick: speed 50 < 55).

Distinctness proof (tested):
- All 16 (statMods + ability effect) pairs unique; all 16 ability IDs unique;
  all 120 pairwise classBonusFor comparisons differ.
- Same-stats Powerhouse vs High Flyer: different classBonus, different aggregate
  bonuses, different effective stats (Powerhouse power higher, High Flyer aerial
  higher).
- Def Jam stacking: Kickboxer + Wrestling + Submission gives 3 abilities with
  summed mods (grapple 12 + 4 = 16).

Limits (tested): Def Jam 1, 2, 3 valid; 4 refused ("max 3"). SvR 2 refused
("max 1"); TNA 2 refused. Wrong-family label in a slot refused, unknown class
refused, duplicate Def Jam refused. No-class assignment valid — classless
wrestler has empty classes, no abilities, no bonuses.

Wire hooks (headless only, tested): buildMoveset shows class as labels on the
moveset with stats-only learnability per move; createCASWrestler is the CAS
class picker; serializeClasses/loadClasses persist class through save/load for
Career/Universe; applyClassBonusesToSim adds summed stat mods + ability effects
to sim numbers (e.g. Technician + Wrestling + Technical: technical 50 -> 72,
all three abilities present); classless sim adds nothing.

Tests: 29 passed, 0 failed (node --test bannon-class.test.cjs, ~6.2s),
re-run by coordinator 2026-11-23: 29/29.

Blocked — exact source files missing: no per-game class code file is verified
in hand — no SvR 2006-2008 class/ability table, no Def Jam: Fight For NY style
data file, no TNA Impact! class data file, and no WWE 2K26
attributes/abilities/paybacks source file was available to this brick. That is
why every number here is BANNON-DEFINED tuning, not extracted data. Replacing
those numbers with real extracted values (and wiring the hooks into the real
moveset creator, CAS UI, and Career/Universe sim) is the remaining work; the
structure is built to take those values without changing the API.

## 3. What landed / what is playable

Landed: NOTHING. Workspace-only bricks, no branch, no PR, no merge attempted
(parent handles landing). No GitHub landing was attempted by either child.
Playable now: nothing new in the playable build. Headless only: combo 22/22,
class 29/29, total 51/51. Live in a real match is still ring kit + chop clip
4662 only (per prior lanes).

## 4. Still blocked, in plain words

- No 2K25/2K24 combo code file in hand; no per-game class data file in hand —
  all tunings are BANNON-DEFINED, labelled as such, not extracted.
- 0/35 mod moves decoded, so combo hits naming a mod move refuse needs-decode.
- No combo render (stills/video) on Finn / Big Cass / Elias / Enzo yet.
- Hooks are headless only — real moveset creator, CAS UI, Career/Universe sim
  wiring, append, redeploy and phone census are still owed (VM / git-authed lane).
- Breaker defaults OFF until the owner picks the escape system (button-mash vs
  timed-press vs reversal meter) — owner call still open.
