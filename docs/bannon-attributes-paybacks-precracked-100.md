# Bannon — Attributes / Paybacks / Combos / Classes, precracked pull-in 100%
Date: 2026-11-22. Owner order: go get ALL this stuff from already decrypted / unpacked / decoded versions of all those games and wire it up 100% where it needs to go. Do NOT re-decode where a precracked version exists; do NOT buy anything; do NOT bypass paywalls; do NOT invent values and claim they are extracted.

## 0. Owner correction applied (overrides the just-built bricks)
- Attributes must NOT gate any specific move. Low attribute does NOT keep you from doing a move. Attributes limit PERFORMANCE only: low speed = slower, low aerial = shorter aerial range / not jump far, low power = weaker damage, etc.
- Cap raised 100 -> 150 for ALL attributes/stats/skills. Nobody is put above 100 now — roster stays at/below 100 unless the owner customizes them himself.
- The old `canLearnMove` / `canLearnMoveDetail` stat-gates are REMOVED from `bannon-class.js`. Do not re-add a threshold refusal.

## 1. Precracked sources FOUND and used
All searches were read-only grep/read. No code from the searched repos was run, built, cloned, extracted, or installed.

### 1.1 WWE 2K26 — ENG.strings.json (the real precracked find)
Source: `~/workspace/bannon-show-mode-play/ENG.strings.json` (112,310 entries; `~/workspace/bannon-cas-sdb-eng.json` is identical — same 112,310 entries, same hit counts).
- **Paybacks — 25 real names, status `extracted-name-only`:** 20 distinct clean `PAYBACK: <NAME>` values: ADRENALINE RUSH, BLACKOUT, BULLY, COMEBACK, DIRTY BREAKER, FIREBALL, FREEZE, IRON JAW, LOW BLOW, MOVE THIEF, PAPARAZZI, POISON MIST, POWDER, POWER OF THE PUNCH, RAGE, REF BUMP, RESILIENCY, SECOND WIND, SOUL SIPHON, SPIRIT BREAKER. Plus prose/tutorial strings: POSSUM (hash 578093517), RUSH (2104525164), RUN-IN (14833002, "PAYBACK: RUN-IN"), BLOODLINE RUN-IN (93163338), The Big E Payback. 299 values contain "PAYBACK"; labels only, no values/effects: `PAYBACK`, `PAYBACKS`, `BOOSTS & PAYBACK ABILITIES`, `EDIT PAYBACK`, `PAYBACK LVL 1/2`, `PAYBACK METER LEVEL 1/2 RATE`, `TOGGLE PRIMARY PAYBACK`, "Select Edit Payback to choose your Minor and Major Payback". **Effects, costs, unlock conditions, per-superstar assignments: NOT FOUND anywhere.**
- **Attribute labels — 25 labels, extracted:** OVERALL, STRENGTH, AGILITY, STAMINA, DEFENSE, SPEED, CHARISMA, TECHNIQUE, ARM POWER, LEG POWER, AERIAL RANGE, DURABILITY, GRAPPLE, STRIKE, RECOVERY, PIN ESCAPE, FINISHER, SPECIAL, MOVEMENT SPEED, RUNNING OFFENSE, AERIAL OFFENSE, GRAPPLE OFFENSE, STRIKE REVERSAL TIMING, GRAPPLE REVERSAL TIMING, AERIAL REVERSAL TIMING. Counts: ATTRIBUTE 205 hits, OVERALL 77, STRENGTH 165, AGILITY 45, STAMINA 281, REVERSAL 322, COMBO 513. Sideplate/boost list (35 distinct `+N <STAT>` values) includes AERIAL RANGE & STAMINA, LEG POWER & AGILITY, POWER/TECHNICAL SUBMISSION OFFENSE & DEFENSE, PIN ESCAPE, RECOVERY. **No attribute values, formulas, or cap decoded. No named 2K26 skill roster** (only generic labels: SKILLS, VIEW SKILLS, SKILL UNLOCKED, "Combo Striker skill", "Comeback skill", STARTING SKILLS).
- **Combo grammar — extracted from tutorial strings:** combos start with Light Attack, branch Light/Heavy/Grab, ender identifies type; three trees Toward / Away / Neutral (hashes 142239064, 500726254, 2605624969). Examples: hash 338836522 "Towards Light Combo: TOWARDS + Light, Light, Light, Light"; 970767873 "Heavy combo: Light, Light, Heavy, Heavy"; 442014746 "Neutral Grapple combo: Light, Heavy, Grab"; 3553662777 "Grapple combo: Light, Light, Grab". **No per-superstar combo-string table found.** 118 combo-linker sets exist as a COUNT only (`Roster/MoveSetComboLinkersTable.jsfb`, 5,304 B) — contents not decoded. `moveset_combo_select` is a filename only (PR #384, 13 create-moveset layout files; landed paths UNVERIFIED, GitHub 429 on file-list). 30 combos is the moveset-creator slot count, not a decoded list.
- **2K26 bonus classes — extracted (MyFACTION system):** exactly 5 — GIANT, CRUISER, BRUISER, FIGHTER, SPECIALIST. Labels only, no bonuses decoded. Plus card/tier labels (not a confirmed class roster): TECHNICIAN, POWERHOUSE, STRIKER, HIGH FLYER, SHOWMAN, BRAWLER, ENFORCER.
- **Cap:** no cap stated in any 2K26 decoded file. Cap 150 is an OWNER direction, not extracted data.

### 1.2 Def Jam FFNY — survey text + recomp structure (no numbers)
- 5 styles + pick-1-to-3: confirmed in survey text only — `bannon-other-wrestling-games-survey.md:73`, `bannon-all-games-indie-defjam.md:44,230`. Recomp source (`bannon-predecoded/defjam_recomp/`, comoria08 v1.2.0, MIT, code only, README: "No game content is provided") corroborates only structure: 56 hero coreIDs 86–141, one per style combination (`src/main.c:771-772`, `src/recomp_manual.c:1016-1017`).
- Momentum/Charisma/Blazin': qualitative only — full = Blazin' mode, grab = signature finisher; Charisma via clothes/tattoos/jewellery changes fill rate, no number. Blazin' animation counts in recomp: first 709, 164 = 82 pairs, 4 per fighter, max 512 (`recomp_manual.c:1453-1476`). Two-layer health: consciousness recovers capped by wellness, wellness never recovers — no HP numbers.
- Style stat modifiers/bonuses, attribute list, caps, combo data: **NOT FOUND** anywhere searched.

### 1.3 SmackDown vs Raw 8 styles — survey text only (no numbers)
- Names: `bannon-other-wrestling-games-survey.md:91` — Powerhouse, Showman, Brawler, Dirty, Hardcore, High-Flyer, Submission, Technical, each with a Primary ability (Powerhouse pin-break, Showman momentum, Brawler Wreck Shop, Dirty Referee Shield/Super Dirty Move, Hardcore bleed-frenzy/Hardcore Resurrection, High-Flyer Possum Pin, Submission any-Struggle-sub, Technical auto-reverse quick grapples). Spelling drift vs brick: "High-Flyer" vs "High Flyer", "Submission" vs "Submission Artist". SvR 2006 grapple types 7 (Power/Speed/Technical/Brawler/Martial Arts/Luchadore/Old School, pick 3) is a DIFFERENT system — do not conflate. Survey confirms SvR 2006–2008 "NOT in hand". **Numeric bonuses: NOT FOUND as extracted values.**

### 1.4 TNA 3 — CONFLICT, unresolved (owner call)
- Survey (`bannon-other-wrestling-games-survey.md:96`): **Acrobat / Brawler / Grappler**, "class gates moves" (gating part OVERRIDDEN by the owner no-gate rule).
- Brick (`bannon-combo-class-system.md:85-86`): **Power / Speed / Technical**.
- Neither cites a TNA source file. TNA recomp harness (`bannon-predecoded/TNA-IMPACT-Recomp/`) contains no class names in its source. Brick keeps Power/Speed/Technical until the owner picks; conflict recorded in code as `TNA_NAMING_CONFLICT` (status: unresolved — owner call). Do not silently swap.

### 1.5 WWE 2K25 / 2K24 combo code — NOT FOUND
- No 2K25 or 2K24 combo code file exists anywhere in `~/workspace` (searched 2026-11-22, re-confirmed). Only the Breakers design note (`bannon-removed-features-gameplay.md:117`: grapples/combos countered by Breakers — press the same Light/Heavy/Grapple input as the attacker) and the owner direction. Mix-and-match behaviour is from documented grammars (2K22 max 4, 2K26 1–5) + owner rules, labelled BANNON-DEFINED. **Do not invent a "2K25 combo file" path.**

### 1.6 `bannon-predecoded/` inventory (names only, nothing run)
defjam_recomp, TNA-IMPACT-Recomp, WMXIX-Static-Recomp, WECCL, Genesis (2K19 tooling), tekkendocs, firepro-save-tool-manual-notes.md, koc2-000-001-spec-notes.md. **No attribute/payback/combo/class table in any of its *.md files.** Note: `bannon-predecoded/README.md` says "EMPTY — 0 files downloaded" but the directory now holds the subprojects above — the README is stale.

## 2. What was wired where
Files: `~/workspace/bannon-combo-class/bannon-class.js`, `bannon-class.test.cjs`, `bannon-combo.js` (combo grammar note added), `bannon-combo.test.cjs` (unchanged, still green).

### 2.1 Attribute effects — performance only
New exports: `STAT_CAP=150`, `STAT_FLOOR=0`, `ROSTER_CAP=100`, `clampStat`, `validateStats`, `attributeEffects`, `moveSpeedMultiplier`, `aerialRangeM`, `aerialHeightM`, `damageMultiplier`, `reversalWindowMs`, `staminaCostMultiplier`, `momentumGainMultiplier`, `movePerformance`, `canPerformMove`, `canPerformMoveDetail`, `resolvePayback`, `PAYBACKS`, `K26_ATTRIBUTE_LABELS`, `K26_BONUS_CLASSES`, `TNA_NAMING_CONFLICT`.
Formulas (all BANNON-DEFINED, linear in the stat 0–150, labelled in code):
- moveSpeedMultiplier(speed): 0.70x at 0 → 1.10x at 100 → 1.30x at 150
- aerialRangeM(aerial): 1.5 m at 0 → 3.5 m at 100 → 4.5 m at 150
- aerialHeightM(aerial): 0.8 m at 0 → 2.1 m at 100 → 2.8 m at 150
- damageMultiplier(stat): 0.75x at 0 → 1.08x at 100 → 1.25x at 150
- reversalWindowMs(technical): 300 ms at 0 → 500 ms at 100 → 600 ms at 150
- staminaCostMultiplier(durability): 1.30x at 0 → 0.90x at 100 → 0.70x at 150
- momentumGainMultiplier(charisma): 0.80x at 0 → 1.13x at 100 → 1.30x at 150
`SAMPLE_MOVES` no longer carry `requires` thresholds — each move has `primaryStat` + `kind` only. `buildMoveset` returns `performable: true` for every move plus its performance profile and `attributeEffects`. `effectiveStats` clamps 0–150 (was 0–100). Class system unchanged otherwise: 16 labels, SvR max 1, Def Jam pick 1–3, TNA max 1, stack max 5, classless valid, serialize/load persists for Career/Universe, `applyClassBonusesToSim` headless hook.
`PAYBACKS` is now the 25 real 2K26 names (status `extracted-name-only`, tuning `ENG.strings.json`, effect `unknown — effect not decoded`). The old 5-name BANNON-DEFINED placeholder list (Resilience / Comeback / Instant Recovery / Low Blow / Poison Mist with invented effects) is RETIRED — note "Resilience" is not a 2K26 name; the real name is "Resiliency".

### 2.2 Combo system — unchanged behaviour, grammar now sourced
`bannon-combo.js`: MAX_HITS 5, 30 slots, Giants/Powerhouses eligible, 1–5 hits any order, 6 refused, Breaker OFF by default. Header now cites the ENG.strings combo grammar (Light/Heavy/Grab, Toward/Away/Neutral trees, example hashes) and the 118 combo-linker count-only fact.

## 3. Proof
- **Attribute-effect proof (low aerial still does Frog Splash, just shorter/less):** wrestler aerial 40, High Flyer: `canPerformMove(frogSplash) = true`. Performance: aerialRangeM 2.3 m (vs 3.5 m at 100, 4.5 m at 150), aerialHeightM 1.33 m, damageMultiplier 0.883, moveSpeedMultiplier 0.78 (speed 20), reversalWindowMs 340 (technical 20). All-zero-stats wrestler: every sample move performable, range/damage/window all > 0.
- **Cap 150 proof:** `validateStats({aerial: 150}).valid = true` (warning: above the 100 roster rule); `validateStats({aerial: 151}).valid = false`; 0 accepted, -1 refused; `clampStat(200) = 150`. `effectiveStats`: aerial 145 + High Flyer 12 = 150 (clamped, was capped at 100 before). **Nobody above 100:** all roster/sample stats in the brick are ≤ 100.
- **Tests re-run green:** class 36/36, combo 22/22 — **58/58, 0 failed** (`node --test bannon-class.test.cjs`, `node --test bannon-combo.test.cjs`).

## 4. What landed
Nothing yet. Workspace-only bricks in `~/workspace/bannon-combo-class/`. No branch/PR/merge attempted from this subagent turn — subagents cannot obtain GitHub write approval in-turn (proven repeatedly); the parent/main agent must land from the main chat. Landing prep: files are `bannon-class.js`, `bannon-class.test.cjs`, `bannon-combo.js`, `bannon-combo.test.cjs` → repo paths `tools/combo-class/` (or the parent's chosen path), plus this record → `docs/ATTRIBUTES_PAYBACKS_PRECRACKED_100.md`. Text-only, no binaries involved. Playable now: nothing new in the playable build; live in a real match is still ring kit + chop clip 4662 only.

## 5. Still blocked — exact blockers
1. **Payback effects/costs/unlocks/per-superstar assignments:** NOT in ENG.strings (names only). Need the decoded payback table — source file unknown; likely `Gameplay/` payback tables in the 2K26 files, VM/.cak extraction. Until then every effect is `unknown — effect not decoded`.
2. **2K26 attribute values/formulas/cap:** no decoded attribute table in hand. All effect formulas are BANNON-DEFINED. Need `CharProfileTable` values decoded (VM-only outputs, per `bannon-career-pullin-lane3.md:22`) and `CAM_attributes` / `moveset_combo_select` contents (PR #384 paths unverified).
3. **118 combo-linker sets contents:** count only. Need `Roster/MoveSetComboLinkersTable.jsfb` (5,304 B) decoded.
4. **2K25/2K24 combo code:** no file exists in workspace. Need the actual games' code/files (owner's copies / VM) or a precracked source — do not invent.
5. **SvR / Def Jam / TNA numeric class tables:** none exist in hand. All class bonuses stay BANNON-DEFINED. SvR and 2K24/2K25 are "NOT in hand" per the survey.
6. **TNA 3 naming conflict:** Acrobat/Brawler/Grappler vs Power/Speed/Technical — owner call needed.
7. **Career brick cap mismatch:** `bannon-career-mode.js` caps attributes 1–99 (BANNON-DEFINED) while the owner cap is 150, roster ≤100. That brick needs its own update to 150; not changed in this lane.
8. **Wiring to live build:** moveset creator / CAS UI / Career/Universe sim wiring, append, redeploy, phone census still owed — VM / git-authed lane. No combo render (stills/video) on Finn/Big Cass/Elias/Enzo yet — headless proof only.
9. **Named 2K26 skill roster and weight-class list:** NOT FOUND (labels only). Need decoded tables.
