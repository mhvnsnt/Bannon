Fixes the critical finding from PR #232's wiring audit: only Grave was wired end to end. The other 33 newly-modeled characters (waves 2/3a/3c + #198/#215/#216) are wired under MODEL keys (SCOTT_HALL…) while the canon characters the player picks (Vato, Drake Vane, The Saint…) have no link to those models and still show procedural — and the select screen lists both.

## What this does

`src/modules/canon_model_alias.js` (new) is the single source of truth for canon→model: a 23-row alias table + four delegating wraps + a deferred target-height pass. It moves or copies NO model rows — it resolves at read time, so a wave that updates a model row is picked up with no change here. An explicit row under the canon key, or a user-saved binding, always wins over the alias.

- `charModelFor` — picking Vato loads the Scott Hall GLB as the **default** attire. Procedural stays the LAST attire, never the default.
- `altsFor` / `altModelUrl` — the canon character gets the model's attire list and alt ids.
- `ROSTER_ALL` — a model-key row is hidden ONLY when its canon key is also in the roster (guarded dedup).
- Deferred (DOMContentLoaded) — `CHAR_TARGET_HEIGHT` rows copied model→canon + `__targetHeightFor` wrapped, so the canon character's model is scaled to the model's target height instead of the 1.78 m fallback.

## Alias table

**LIVE (10 — canon key has a roster entry today):** VATO→SCOTT_HALL, DRAKE_VANE→RANDY_ORTON, THE_SAINT→CM_PUNK, FINN_MAC→FINN_BALOR, JUDAS_MESSIAH→CHRIS_JERICHO, BIG_CASH→KEVIN_NASH, AARON_REINER→SCOTT_STEINER, TOXIN→STING, THE_BOULDER→THE_ROCK, RONALD_SLUMP_JR→RIC_FLAIR.

**FORWARD (13 — fire when the roster entry lands):** GOLIATH→BIG_E, RAZOR→EDGE, THE_MARINE→JOHN_CENA, THE_BASTARD→PAC, THE_EXAM→TEST, PAPA_BONES→BOOGEYMAN, THE_AERIALIST→RICOCHET, THE_PHENOM→AJ_STYLES, GUNNER→KARL_ANDERSON, JACK_SLADE→CACTUS_JACK, BIG_DAWG_TITUS→TITUS_ONEIL, THE_ALGORITHM→LOGAN_PAUL, DONNY_JR→RIC_FLAIR.

**Not aliased (by design):** THE_MIZ (canon null, name TBD), the 9 unapproved proposals (no canon key — Mars's call only), AUSTIN_THEORY (second Algorithm model; stays pickable).

## Donny Jr. — the moveset key is NOT mismatched

The brief said to align his moveset from RONALD_SLUMP_JR to his canon key. Engine evidence says the moveset key is already correct and must NOT be renamed: `DONNY_JR` exists NOWHERE on any branch; the pickable character is `RONALD_SLUMP_JR` (canon, "The Wild Card"); the moveset lookup is `DB.sets[key(fighter name)]`, so the 395-slot set under RONALD_SLUMP_JR is already aligned — renaming it would orphan it. The live alias is RONALD_SLUMP_JR→RIC_FLAIR; DONNY_JR→RIC_FLAIR is defensive. Whether the character itself should be RENAMED to Donny Jr. is Mars's naming call — flagged, not done here. Full write-up in `docs/CANON_MODEL_ALIAS.md`.

## Scope correction vs the audit's framing

Only 10 of the 23 canon keys have roster entries today. The other 13 have NO engine presence at all — the player picks their model-key entry, which already shows the real model. This PR fixes the 10 live duplications and pre-wires the 13.

## The Algorithm

LOGAN_PAUL is the primary (Book 6 lists Logan Paul first, and the character's voice is the streamer); AUSTIN_THEORY stays as its own pickable model entry. One table row to flip if Mars rules the other way.

## Shipping note — src/dist drift (pre-existing, NOT caused by this PR)

The committed `BANNON_v150.src.html` on `muse/web-upgrade` is 2,920 lines behind the committed `BANNON_v150.html` (dozens of dist-only commits; every wave branch carries the same drift; only the integration branch is in sync). A fresh `node scripts/build_web.cjs` on this branch would DELETE 2,751 lines of real engine work — verified by running it and reading the diff; the rebuild was discarded, not committed. So the dist change here is a byte-exact hand-splice of the module at the marker position (+205/−0, module bytes identical to the module file). The module source + manifest entry are committed alongside, so when the reconcile lands, the build regenerates the dist and this module flows through automatically.

## Verification (in-branch)

- `verify_alias.py` — table vs the audit lane's branch snapshots: every model key has a defaults + height row; no canon key already has a defaults row. Exit 0.
- `harness_alias.js` — **35/35 PASS**: extracts the REAL engine functions + the hand-spliced module from the dist, injects the wave rows, and checks all 23 aliases resolve, the dedup hides exactly the 10 live duplicates (roster 154→144, nothing else disappears), heights copy + resolve, and the double-eval guard works.
- Gitleaks: 0 findings in added lines (26 pre-existing generic-api-key hits in untouched regions of the dist).

## Not in this PR

- **In-game check — QUEUED, not done.** v2 lacks waves 3a/3c (11 characters need a v3 deploy for in-game verification), and the procedural-on-top bug is still with the playtest lane. Verified in-branch; the in-game check runs when v3 deploys.
- **BANNON_FRONTEND MODEL cycler** — the frontend IIFE reads `CHAR_MODEL_DEFAULTS` directly, so under a canon key it shows Default + Procedural only (Default still spawns the real model; attires reachable via the ATTIRE cycler). Fix belongs in `tools/frontend/bricks/BANNON_FRONTEND.js` + `inject_frontend.py`.

**No deletions. No merge — Mars reviews first.**
