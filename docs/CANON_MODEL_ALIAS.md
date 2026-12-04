# Canon → Model Alias (BANNON_CANON_MODEL_ALIAS)

Fixes the PR #232 wiring-audit critical finding: waves 2/3a/3c + #198/#215/#216
wired 33 newly-modeled characters under their MODEL keys (SCOTT_HALL, …) while
the canon characters the player picks (Vato, Drake Vane, The Saint, …) had no
link to those models and still showed the procedural body — and the select
screen listed BOTH entries. Only Grave (canon key == model key) was wired end
to end.

The fix is `src/modules/canon_model_alias.js` (spliced into the build by
`node scripts/build_web.cjs`). It is a 23-row alias table + four delegating
wraps + a deferred target-height pass. It moves or copies NO model rows — it
resolves at read time, so a wave that updates a model row is picked up with no
change here. An explicit row under the canon key, or a user-saved binding,
always wins over the alias.

## Alias table (canon key → model key)

Source: the audit's MODEL-key → canon mapping, taken from each wave's
model_sources `canon_name`. Every model key below has a verified
`CHAR_MODEL_DEFAULTS` row + `CHAR_TARGET_HEIGHT` row on its wave branch
(checked by `~/workspace/bannon-canon-alias/verify_alias.py` against the
audit lane's branch snapshots).

### LIVE — the canon key has a roster entry today; these 10 fire now

| Canon key | Model key | Canon character |
|---|---|---|
| VATO | SCOTT_HALL | Vato |
| DRAKE_VANE | RANDY_ORTON | Drake Vane |
| THE_SAINT | CM_PUNK | The Saint |
| FINN_MAC | FINN_BALOR | Finn Mac |
| JUDAS_MESSIAH | CHRIS_JERICHO | Judas Messiah |
| BIG_CASH | KEVIN_NASH | Big Cash |
| AARON_REINER | SCOTT_STEINER | Aaron Reiner |
| TOXIN | STING | Toxin |
| THE_BOULDER | THE_ROCK | The Boulder |
| RONALD_SLUMP_JR | RIC_FLAIR | Donny Jr. (see below) |

### FORWARD — no roster entry yet; fire the moment one lands

The dedup guard keeps the model entry visible until its canon key exists in
the roster, so nothing disappears early. A future lane that adds
`_addChar('GOLIATH')` (etc.) gets the real model + the dedup for free.

| Canon key | Model key | Canon character |
|---|---|---|
| GOLIATH | BIG_E | Goliath |
| RAZOR | EDGE | Razor |
| THE_MARINE | JOHN_CENA | The Marine |
| THE_BASTARD | PAC | The Bastard |
| THE_EXAM | TEST | The Exam |
| PAPA_BONES | BOOGEYMAN | Papa Bones |
| THE_AERIALIST | RICOCHET | The Aerialist |
| THE_PHENOM | AJ_STYLES | The Phenom |
| GUNNER | KARL_ANDERSON | Gunner |
| JACK_SLADE | CACTUS_JACK | Jack Slade |
| BIG_DAWG_TITUS | TITUS_ONEIL | "Big Dawg" Titus |
| THE_ALGORITHM | LOGAN_PAUL | The Algorithm (see below) |
| DONNY_JR | RIC_FLAIR | Donny Jr. (defensive; see below) |

### Deliberately NOT aliased

- **THE_MIZ** — canon_name null (name TBD; a new character in The Saint's
  group, not a book character). Stays a standalone model-key entry.
- **The 9 unapproved proposals** (BRON_BREAKKER, EL_GRANDE_AMERICANO,
  ISHOWSPEED, KELLY_KELLY, KENDAL_GREY, NIC_NEMETH, ROMAN_REIGNS, RUSEV,
  TORRIE_WILSON) — no canon key exists; canon naming is Mars's call only.
  They stay visible as model-key entries.
- **AUSTIN_THEORY** — the second model for The Algorithm (see below). Stays
  as its own pickable model entry.

## What the wraps do

- `charModelFor(ck)` — canon key with no direct row resolves to the model
  key's default row, so picking Vato loads the Scott Hall GLB as the
  **default** attire. Procedural stays the LAST attire (altsFor's own order),
  never the default. Portraits resolve through the same function, so they
  follow.
- `altsFor(name)` — canon key with no GLB attires of its own returns the
  model key's attire list (Default + alts + MDickie + Retro-procedural-last).
- `altModelUrl(k, id)` — an alt id looked up under the canon key falls back
  to the model key's list.
- `ROSTER_ALL()` — a model-key row is hidden ONLY when its canon key is also
  in the roster. On the merged state this hides exactly the 10 live
  duplicates (SCOTT_HALL, RANDY_ORTON, CM_PUNK, FINN_BALOR, CHRIS_JERICHO,
  KEVIN_NASH, SCOTT_STEINER, STING, THE_ROCK, RIC_FLAIR).
- Deferred (DOMContentLoaded — the model_sources brick defining
  `CHAR_TARGET_HEIGHT` / `__targetHeightFor` runs after this module):
  height rows are copied model→canon and `__targetHeightFor` is wrapped to
  resolve through the alias, so the canon character's model is scaled to the
  model's target height instead of the 1.78 m fallback.

## Donny Jr. — the moveset key is NOT mismatched (read before renaming)

The task brief said Donny Jr.'s moveset "sits under RONALD_SLUMP_JR — align
it with his canon key." The engine evidence says the moveset key is already
correct and must NOT be renamed:

- `DONNY_JR` exists NOWHERE on any branch (0 occurrences on web-upgrade,
  integration, #221, #222). It is only the key derived from the
  model_sources `canon_name` "Donny Jr."
- The pickable roster character is `RONALD_SLUMP_JR` (`_addChar`, canon,
  "The Wild Card", finisher THE INHERITANCE, in The Administration + The
  Revolution stables).
- The moveset lookup is `defaults(charKey)` → `DB.sets[key(fighter name)]`,
  so the set under `RONALD_SLUMP_JR` (395 slots) is already aligned with the
  character the player picks. Renaming it to DONNY_JR would ORPHAN it — no
  DONNY_JR fighter exists, and RONALD_SLUMP_JR would fall back to generic
  moves.
- The full name is Donald Slump Junior (Mars's ruling); `DONALD_SLUMP_JR`
  exists nowhere either.

So the live alias is `RONALD_SLUMP_JR → RIC_FLAIR`, and `DONNY_JR →
RIC_FLAIR` is a defensive forward alias for the model_sources canon key.
Whether the roster character itself should be RENAMED to Donny Jr. (a
change touching `_addChar`, the finisher table, two stable lists, the
moveset key, God Within saves and Universe records) is Mars's naming call,
not a wiring fix — flagged to the coordinator, not done here.

## The Algorithm — two models, one primary

LOGAN_PAUL and AUSTIN_THEORY both map to The Algorithm in model_sources.
Book 6 lists Logan Paul first ("The Algorithm (Logan Paul / Austin Theory
Archetype)", line 535) and the character's voice is the streamer ("What's
up, chat?! We are live in the desert… Don't forget to like and subscribe!"),
so LOGAN_PAUL is the primary alias target; AUSTIN_THEORY stays as its own
pickable model entry. If Mars rules the other way, the fix is one table row.

## Scope correction vs the audit's framing

The audit's Finding 1 reads as if all 33 canon characters are pickable and
show procedural. Verified against the engine: only 10 of the 23 canon keys
have roster entries today (listed LIVE above). The other 13 have NO engine
presence at all — the player picks their model-key entry, which already
shows the real model. This PR fixes the 10 live duplications and pre-wires
the 13, so the fix is complete the moment their roster entries land.

## Known follow-up (not in this PR)

The `BANNON_FRONTEND` IIFE reads `CHAR_MODEL_DEFAULTS` directly for its
per-character MODEL cycler (the only direct reader besides `charModelFor`),
so under a canon key it shows Default + Procedural only. Default still
spawns the real model, and attires are reachable via the ATTIRE cycler, so
nothing is broken — but the MODEL cycler won't list the model's attires
under the canon key. Fixing that means editing
`tools/frontend/bricks/BANNON_FRONTEND.js` + re-running
`tools/frontend/inject_frontend.py` (the frontend is a generated brick; the
source edit belongs there, not in this module).

## Verification

- `~/workspace/bannon-canon-alias/verify_alias.py` — validates the table
  against the audit lane's branch snapshots (every model key has a defaults
  + height row; no canon key already has a defaults row; live vs forward
  split). Exit 0, no problems.
- `~/workspace/bannon-canon-alias/harness_alias.js` — node harness that
  extracts the REAL engine functions + the hand-spliced module from the dist
  (`BANNON_v150.html` on this branch) with the wave rows injected, and
  checks all 23 aliases resolve, the dedup hides exactly the 10 live
  duplicates, and forward + un-aliased keys stay visible.
- In-game check vs the v2 deploy is QUEUED, not done: v2 lacks waves 3a/3c
  (11 characters need a v3 deploy for in-game verification), and the
  procedural-on-top bug is still with the playtest lane. This PR is verified
  in-branch; the in-game check runs when v3 deploys.

## Shipping note — src/dist drift (pre-existing, NOT caused by this PR)

The committed `BANNON_v150.src.html` on `muse/web-upgrade` is 2,920 lines
behind the committed `BANNON_v150.html` — dozens of dist-only commits landed
real engine work (KayKit crowd, the quantguard normals fix, CCDIKSolver,
alt-model rows, …) without updating the src. Every wave branch carries the
same 2,920-line drift; only the integration branch is in sync (55 lines =
the module splice). `verify_parity.cjs` names `BANNON_v150.html` the source
of truth.

Consequence: `node scripts/build_web.cjs` on this branch would DELETE 2,751
lines of real engine work from the dist (verified by running it and reading
the diff — the rebuild was discarded, not committed). Until a dedicated
reconcile lane folds the dist back into the src, engine changes ship by
editing the dist directly, and that is what this PR does: the dist change
is a byte-exact hand-splice of `src/modules/canon_model_alias.js` at the
marker position (after the inlined BANNON_EDITOR, before BANNON_RULES),
+205/−0, module bytes identical to the module file. The module source +
manifest entry are committed alongside, so when the reconcile lands, the
build regenerates the dist from src+modules and this module flows through
automatically. (Reconcile-lane warning: the dist carries the modules
INLINED — a naive dist→src copy would duplicate them; the marker must be
restored in the src.)
