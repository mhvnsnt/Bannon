# Bannon — code audit: everything ELSE broken (beyond the 5 known playability breaks + performance causes)

Auditor: code-audit worker. Date: 2026-11-23.
Engine audited: `~/workspace/bannon-audit-live/BANNON_v150.live.html`
(83,977 lines, 5,614,597 B, md5 `0618d0393f373a2964d370ae9e124fc9` — the live build the owner plays.)

Already covered and NOT re-reported here: the 5 playability breaks in
`~/workspace/bannon-playability-fix.md` (ZONE deliver calls the wrong function,
strikes stepped over, taps die in the lift timer, no walk cycle, no real
spinebuster clip) and the load/FPS causes in
`~/workspace/bannon-performance-fix.md` (duplicate GLB, 1 GB roster preload,
Lambert swap refusal, phones start FULL, crowd/ring/arena/shadows, no PWA).

Owner rules applied: NO auto-delivery ever (a hold ends only by the player
pressing ZONE/deliver or the opponent struggling out); the HELD fighter
hits/kicks the carrier while struggling out; a hand must be free to strike;
carrier strikes during a carry are NOT in scope. 2K26 first, owner's mechanics
on top — never a stand-in as the base. Where 2K26 evidence runs out, say so.

## Verdict up front

**15 broken things found** (2 BLOCKS PLAY, 7 RUINS FEEL, 4 COSMETIC,
2 DEAD CODE, plus 1 systemic note). The worst is #1: **in a default match a
pinfall or submission can never end the match** — the referee counts to three,
the announce says "PINNED!", and then the loser gets back up and the match
goes on, because nothing in the pin/submission path ever calls the function
that ends a round. With default settings (no time limit, KO WIN off) an
exhibition match is effectively un-winnable.

---

## 1. BLOCKS PLAY — A pinfall (3-count) or submission tapout never ends the match

**Symptom (what the player sees):** You beat the opponent down, cover them,
the referee counts 1-2-3, the announce says "PINNED!" — and nothing happens.
No winner screen, no round won. The pinned wrestler lies there a moment, then
gets up and keeps fighting. Same for a submission: the announce says "TAP OUT"
and the match just continues. With the default settings (no time limit, KO WIN
off) an exhibition match has no way to end at all except quitting to the menu.

**Location:**
- `startPin` 3-count block, lines 19886–19892
- `_v77StartSubmission` PIN/tapout resolution, lines 19703–19730
- `BANNON_PINS._fall`, line 53822
- `endRound` callers: only `timeUp()` (line 16598) and `declareWinner()`
  (line 16649)
- `BANNON_MATCHRULES` KO intercept + regen, lines 60889–60930, 60936–60970

**Cause (traced, not guessed):**
1. At the 3-count `startPin` does exactly three things: `victim.hp = 0`
   (line 19887), announces "PINNED!", calls `BANNON_PINS._fall(...)` — which
   only does `BANNON_RATING_CREDIT('pinfall', 1)` (line 53822, a rating
   credit, not a match end) — then `endPin('down')`, which just sets
   `victim.state = 'down'`. There is **no call to `declareWinner`,
   `endRound`, or `endMatch` anywhere in the pin path.**
2. The submission path is the same: tapout sets `victim.hp = 0` (line 19723,
   SUBMISSION match) or `hp - 120`, announces "TAP OUT", and returns. No
   `declareWinner` call.
3. `endRound` has exactly two callers in the whole 83,977-line file:
   `timeUp()` (round-timer expiry) and `declareWinner()`. `declareWinner`
   is only called from HP-zero damage sites (which set `_koTriggered`
   first), the LMS 10-count, first-blood, and interference DQ. None of
   those fire from a pin or a tapout.
4. The 0-HP loser does not stay down: `Fighter.update` at line 10225 just
   holds `state='down'` when `hp<=0`, and `BANNON_MATCHRULES.regen`
   (lines 60908–60930, driven every frame while `gameState==='fight'`)
   regenerates any fighter below 55% max HP at 4.5%/s after 4 s untouched —
   including from 0. The pinned wrestler recovers and gets up.
5. So the ONLY ways a default match can end are: a time limit the player
   manually set (default is NO LIMIT, line 16571–16573), an LMS/first-blood
   stipulation, or a second-interference DQ. In a default ONE_ON_ONE none
   of those fire. The match is un-winnable.

**Severity: BLOCKS PLAY** — the core win condition of a wrestling game does
not work. This is separate from the known grapple-delivery bug: delivery is
about landing the move; this is about the match never ending once the move
lands.

## 2. BLOCKS PLAY — Even with KO WIN turned ON, a pin still does not end the match

**Symptom:** The select screen has a "KO WIN: ON/OFF" cycler (lines 60996–
60998, default OFF). Turn it ON, pin the opponent 1-2-3 — still no winner
screen. The match only ends if you then land *another* hit on the already
0-HP downed wrestler.

**Location:** same pin path as #1 (lines 19886–19892); KO sites e.g. lines
10951, 12295, 12570, 12577, 12696; KO intercept lines 60936–60970.

**Cause:** KO WIN only controls the intercept in `BANNON_MATCHRULES`: when
ON, an HP-zero `declareWinner` call passes through instead of being refused.
But the pin path never calls `declareWinner` at all (#1), so the toggle
changes nothing for pins. The only route to a win after a pin is a later
damage event on the 0-HP downed fighter tripping one of the HP-zero sites
(e.g. a grounded strike through `registerHit`, line 12295), which sets
`_koTriggered` and calls `declareWinner` 1.6 s later. The pin itself is a
−180 HP damage move, not a finish, in every configuration.

**Severity: BLOCKS PLAY** — the KO WIN toggle looks like the fix for #1 and
isn't; a player who finds it will still see pins do nothing.

## 3. RUINS FEEL — Pin and submission minigames keep running while the game is paused

**Symptom:** Pause mid-pin (or mid-submission). Behind the pause menu the
referee keeps counting and the needle keeps moving. Come back and the pin
has resolved itself — possibly the match has ended while you were paused,
and the winner screen appears over the pause menu.

**Location:**
- Pin tick `setInterval`, line 19822; submission tick `setInterval`, line 19676
- `pauseGame`, lines 17402–17403

**Cause:** Neither minigame tick checks `gameState` (or
`BANNON_PHASE.combatActive()` / `S.combat === 'PAUSED'`). Both drive off
`performance.now()` in real time, so pausing changes nothing for them. This
is the outlier in the file: the round timer explicitly returns unless
`gameState==='fight'` (line 16573), and the reversal prompt ticker does the
same (line 41599), but the two minigame intervals never got that guard.
`pauseGame` only sets `gameState='pause'` and shows the pause menu — it does
not clear, suspend, or flag either interval.

**Severity: RUINS FEEL** — pausing during the most dramatic moment in a
match (a pin) does not pause the match.

## 4. RUINS FEEL — Quitting to the main menu right after a KO does not stick

**Symptom:** Knock the opponent out, immediately pause and hit MAIN MENU.
About two seconds later the winner screen pops up over the main menu and you
are back in the match-end flow you just quit.

**Location:**
- KO sites: `setTimeout(()=>declareWinner(...), 1600)` — lines 10951, 12295,
  12570, 12577, 12696, 49777, 69181, 69308, 69343, 70001, 70036 (also LMS
  900 ms at line 41324, first-blood 1200 ms at line 41339)
- `endRound` re-entry guard, line 16605: `if (roundEnding ||
  gameState==='winner') return;`
- `endMatch` winner-screen timer, line 16640: `setTimeout(()=>{ show('winnerMenu'); }, 1500)`

**Cause:** Every KO site defers `declareWinner` by ~1.6 s of wall time. During
that window `gameState` is still `'fight'`, so the player can pause and quit
(`btnToMain`, line 20256, sets `gameState='menu'`). Nothing cancels the
pending timeout. When it fires, `declareWinner → endRound` runs: the guard
at line 16605 only blocks re-entry when `roundEnding` or `gameState===
'winner'` — `'menu'` passes straight through, so `gameState` is overwritten
to `'roundend'`, and 2.2 s later `endMatch` shows the winner menu over the
main menu. (The round-end → `nextRound` timeout is not reachable this way,
because pause is disabled while `gameState==='roundend'` — only the KO
window is reachable through the UI.)

**Severity: RUINS FEEL** — the quit the player just made is undone by a
timer they cannot see.

## 5. RUINS FEEL — Pause-menu MOVE LIBRARY and MOVE CREATOR / TUNING buttons are double-bound: one tap opens two panels

**Symptom:** In the pause menu, tap MOVE LIBRARY (or MOVE CREATOR / TUNING).
Two panels open at once — the move creator overlay *and* the floating move
library panel (or the tuning lab *and* the physics panel) — stacked on top of
each other.

**Location:**
- First binding: lines 20209 (`btnPauseMoves` → `openCreator`) and 20211
  (`btnPauseTune` → `openTuneLab`)
- Second binding: lines 20261 (`btnPauseMoves` → clicks `moveLibToggle`)
  and 20263 (`btnPauseTune` → clicks the `bphysPanel` button)

**Cause:** Both sites call `addEventListener('click', …)` on the same
elements, and both listeners survive — nothing removes the first. The comment
above the first block says the creator buttons were "removed from the pause
menu — now on the main menu's CREATION SUITE hub" and "guards below keep any
lingering references safe", but the `_wire` calls at 20209/20211 were left
in, so the old handler still fires alongside the new one. (`btnPauseAnims`,
`btnPauseMocap`, `btnPauseFreecam` are bound only once, in the second block,
and are fine.)

**Severity: RUINS FEEL** — the pause menu's tools buttons do two things at
once; the player has to close one panel to use the other.

## 6. RUINS FEEL — The AI never attempts a pin or a submission

**Symptom:** The opponent can beat you to 0 HP, knock you down, and stand
over you — but never covers you, never applies a hold. You can never lose
by pin or submission; the AI can only win by KO (opt-in, off by default) or
by the round clock.

**Location:** `startPin` callers: only line 19425 (player ZONE button).
`_v77StartSubmission` callers: only lines 19226 (player V key), 19427,
19430, 19438 (player ZONE button). No callers in `Fighter.prototype.updateAI`
(line 13437) or any of the three AI wrapper bricks (lines 36389, 38963,
40454).

**Cause:** The pin/submission entry points are wired only to player input.
No AI decision node, behaviour-tree leaf, or post-knockdown check ever calls
them. The AI's win path is damage-only.

**Severity: RUINS FEEL** — combined with #1, pins and submissions are
damage-only flourishes for both sides: neither fighter can ever win or lose
by them.

## 7. RUINS FEEL — No count-out ever runs, despite the rules saying it does

**Symptom:** Either wrestler can walk out of the ring, stand on the floor,
and stay there forever. No 10-count, no count-out loss, no warning. A
player who wants to stall a match can do so indefinitely.

**Location:**
- Rules tables claiming `countout: true` for standard/submission matches,
  lines 45177–45179; fallback at line 50470 (`{ dq:true, countout:true, … }`)
- Comment at lines 50424–50427: `BANNON_RULES.MATCH_TYPES` "described
  DQ/countout/rope-break rules that no code consulted"

**Cause:** The count-out rule exists only as data. No countdown timer, no
outside-the-ring clock, and no `declareWinner` path for it exist anywhere in
the match code (a case-insensitive search for `countout` returns only the
tables, the fallback, and comments). The AI has deliberate return-to-ring
logic (`updateAI`, lines 13437–13480), so the AI comes back on its own —
but nothing ever counts the player out. (Rope break *is* implemented for
pins/subs; DQ *is* implemented for repeated interference and for weapon use
seen by the ref. Count-out is the missing one.)

**Severity: RUINS FEEL** — a basic wrestling rule the UI/rules data promise
simply does not exist.

## 8. RUINS FEEL — "Soon" match types are selectable and start as plain singles

**Symptom:** On the character-select screen you can cycle the match type to
TAG TEAM, LADDER MATCH, GAUNTLET, I QUIT, CASKET, INFERNO, STRETCHER, or
KING OF THE PIT, press FIGHT — and you get a plain 1v1 singles match with no
tag partners, no ladder, no stipulation, and no warning beyond the small
"(soon)" suffix on the label.

**Location:**
- Type list with `live:false`, lines 40894–40915
- Label rendering `mt.label + (mt.live?'':' (soon)')`, line 41078
- `csStart` handler, lines 41177–41191 — no `live` check before building
  `MATCH_SETUP` and calling `startFight()`

**Cause:** `refresh()` dims the label and appends "(soon)", but nothing
prevents selecting the type or starting the match with it. `startFight`
(line 17304) only ever builds two fighters, and the multi-man wrapper
(lines 41247–41276) only fires for TRIPLE/FOURWAY/ROYALE. TAG/LADDER/etc.
have no engine behind them at all. (TRIPLE THREAT, FOUR-WAY, and BATTLE
ROYALE *are* live and work via the wrapper — those are fine.)

**Severity: RUINS FEEL** — the select screen offers eight match types that
do not exist; the only signal is a dimmed "(soon)".

## 9. RUINS FEEL — A pure taunt usually shows no taunt at all

**Symptom:** Tap a taunt direction with no opponent in range. Sometimes the
fighter plays a taunt; most of the time he just stands there — only the
announce text and a crowd pop happen, no visible taunt.

**Location:**
- `performTaunt` pure-taunt branch, lines 14986–14995
- `BANNON_TAUNTS.begin`, lines 61970–61984 (returns `false` when the clip
  is not resident)
- Warm-pool comment, lines 61940–61944: "after a full match none of them
  were resident — BANNON_WARM listed all 19 as targets and its own counters
  read loaded:0"

**Cause:** The pure-taunt branch does momentum/poise/announce/crowd only —
it has no procedural pose fallback. The visible taunt comes entirely from
the `BANNON_TAUNTS` wrapper, which plays a clip through
`studioApplyClipPose` — but only if that clip is resident, and the file's
own measurement says none of the 19 taunt clips were resident after a full
match. When `begin()` returns `false` the taunt is announce-text only. (The
impact-taunt/strike branch is fine — it goes through `startAttack`.)

**Severity: RUINS FEEL** — the taunt buttons usually produce no visible
taunt. Conditional on clip residency; the file's own measurement says
residency is zero in a real match.

## 10. COSMETIC — The referee in the ring is a primitive mannequin, not the referee model

**Symptom:** The referee standing in the ring is a striped cylinder torso, a
sphere head, and four thin cylinders for arms/legs — a placeholder figure,
while a real textured referee GLB exists in the game's model sources.

**Location:** `BANNON_REF` build, lines 42155–42185 (canvas zebra shirt,
`CylinderGeometry` torso/legs/arms, `SphereGeometry` head). Referee model
sources: `CHAR_MODEL_DEFAULTS` line 18347 (`STAN_COMBS_gear_repaired.glb`),
model gallery line 17677.

**Cause:** The in-ring referee is built procedurally from primitives; the
textured referee GLB is never loaded into a match. (The ref's *behaviour* —
LoS-gated counts, avoidance, bumps — is real and wired; only the body is a
placeholder. Note the referee-texture fix in progress elsewhere repairs the
GLB files; this entry is that the match does not use them.)

**Severity: COSMETIC** — visible in every match, harmless to play.

## 11. COSMETIC — A restored match's round timer can show a frozen number

**Symptom:** Reload the page mid-match with a time limit set. The match
resumes, but the round timer shows a stale number that never counts down.

**Location:** `restoreActiveFightState`, lines 20082–20120; `startRound`,
lines 16565–16595.

**Cause:** Restore calls `startRound()` first (which creates the countdown
interval only if `MATCH_RULES.time` is finite — with the default NO LIMIT it
creates none), and *then* overwrites `roundTimer` with the saved remaining
value and updates the display. If the saved match had a finite timer but the
rules now read INF, the displayed number has no interval behind it and never
ticks. Only bites when the rules changed between sessions.

**Severity: COSMETIC** — edge case in the reload-resume path; the match
itself plays fine.

## 12. COSMETIC — "ARENA CREATOR" and "ENTRANCE" hub tiles are mislabelled SOON tiles that do something else

**Symptom:** On the main menu's creation hub, ARENA CREATOR and ENTRANCE
carry a "SOON" badge (dimmed, `.hub-tile.soon`, CSS lines 2238–2239) — but
tapping ARENA CREATOR cycles the arena preset instead of opening a creator,
and tapping ENTRANCE opens the entrance editor. Two tiles that say "coming
soon" actually do something, and one of them does something its label does
not describe.

**Location:** Tile HTML, lines 2623–2624 (`class="hub-tile soon"`);
wiring, lines 20177 (`btnHubArenaEd` → cycles `ARENA_PRESETS`) and 20178
(`btnHubEntrance` → `BANNON_ENTRANCE_EDITOR.open(...)`).

**Cause:** The tiles were marked SOON before being wired to their
placeholder actions, and the wiring was never reconciled with the labels.
(Per the owner's rule, ARENA CREATOR must let the player move/place anything
freely with the 2K26 default — that creator does not exist yet; the tile
currently just cycles presets.)

**Severity: COSMETIC** — misleading, not broken; the taps do work, just not
what the labels say.

## 13. COSMETIC — Every submission leaks event listeners (pin path does not)

**Symptom:** Nothing visible at first. Each submission minigame leaves
behind a `mousedown` + `touchstart` listener on the ZONE button and a
`keydown` listener on `window`. They accumulate for the life of the page.

**Location:** `_v77StartSubmission`, lines 19622–19760.
- Listeners added: lines 19750–19756
- Resolution branch (tapout / 4.4 s clock): lines 19703–19734 — never calls
  `meter._cleanEscape()`
- Successful-escape path, line 19743: removes only the `mousedown`
  listener, not `touchstart` or the `keydown` listener
- Contrast: `startPin`'s `endPin` *does* call `meter._cleanEscape()` (line
  19933)

**Cause:** The submission minigame has three exit paths; only two of them
(rope break, powered out) call the cleanup. The most common exit — the hold
resolving on the clock or by tapout — skips it, and the escape path only
half-cleans. The stale listeners are guarded by `if (!meter._subActive)
return`, so they are inert, but they pile up with every submission.

**Severity: COSMETIC** — a slow leak, no visible symptom today; worth fixing
while the minigame is being touched for #3.

## 14. DEAD CODE — `startEntrance` / `updateEntrance` ramp-walk state machine is never called

**Symptom:** None visible — it is unreachable code.

**Location:** Lines 45379–45407. `startEntrance` sets `state =
'entrance_stage'`, `z = -500`, and walks the fighter down the ramp through
`entrance_apron` → `entrance_ring` → `idle`. Zero callers for either function
in the whole file.

**Cause:** Superseded by `BANNON_WALKOUT` (line 60818) + the entrance
sequencer (`walkOne`, line 63735), which is what actually walks fighters
down the real ramp, and by `BANNON_ENTRANCE.play` (line 43670). The old
state machine was never deleted.

**Severity: DEAD CODE** — delete, or leave; it cannot affect play.

## 15. DEAD CODE — The weapon functions are defined twice, byte-identical

**Symptom:** None visible.

**Location:** `spawnWeapon` / `pickupWeapon` / `swingWeapon` / `dropWeapon`
defined at lines 45289–45340 and again at lines 45781–45832. A `diff` of the
two blocks is empty — byte-identical. (A third `spawnWeapon` at line 48400
and `pickupWeapon` at line 47072 live in different module scopes and are
separate functions.)

**Cause:** Two script blocks declare the same four top-level functions; the
second definition shadows the first. Any fix applied to the first copy
silently does nothing.

**Severity: DEAD CODE** — harmless today, a trap for the next edit.

## 15. DEAD CODE — The weapon functions are defined twice, byte-identical

Systemic note, not a separate entry: **2,137 empty `catch(e){}` blocks**
(plus ~2,372 more `catch` blocks with empty or whitespace-only bodies) span
the engine. Failures are swallowed silently almost everywhere — a failed
model load, a failed clip fetch, a null element all vanish without a trace.
This is why several of the above (e.g. #13's skipped cleanup, #2's silent
no-op) are invisible in play: the code is designed to fail quietly. Any fix
lane working in an area should log rather than swallow, at least for the
match-critical paths.

---

## Checked and cleared (not broken)

- **Reversals:** `__tryReversal` (line 41548) is real — window check, lockout,
  attacker stumble, momentum; prompt ticker (line 41599) checks `gameState`;
  AI rolls reversals from stamina; `__stunMash` (line 41582) shaves the
  get-up clock. Works.
- **Multi-man:** TRIPLE/FOURWAY/ROYALE work via the `startFight` wrapper
  (lines 41247–41276) — extra fighters built, elimination flow, mini HP bars.
- **Entrances / bell:** `BANNON_PHASE` (line 66188) holds the bell through
  the presentation with ceilings; input and AI are both gated on `_combat`
  (lines 16373–16376), so the AI cannot attack during an entrance.
- **Character select:** preview builds are correctly fenced by
  `__PREVIEW_BUILD` with a `finally` (lines 41111–41113); the old
  entrance-during-select bug is fixed.
- **Round timer pauses correctly** (line 16573); **settings panel** installs
  into pause + play menus (lines 70856–70932); **Universe** opens (line
  44737); **God Within** starts (line 45446); **finisher banking**
  (lines 15299–15326); **weapons** spawn for TLC-type matches and pick up
  via `__weaponCtx` (lines 42350–42367); **DQ** fires for weapon use seen by
  the ref and for repeated interference (lines 52044, 50609); **taunt
  cluster** is wired (line 19527); **match restore on reload** runs at boot
  (line 20328).
- **HUD:** `updateHUD` (line 15361) updates HP/stamina/momentum every
  rendered frame in a fight; `nextRound`/`resetForRound` carry damage
  correctly.
- **Referee behaviour** (LoS-gated counts, avoidance, bumps) is real and
  wired — only its body is a placeholder (#10).

## Open questions for the coordinator / owner (not findings)

- #1/#2 are the owner's own health-regen design taken to its logical end:
  the MATCHRULES comment says "Falls, submissions and count-outs finish
  matches — not the meter", but the code never wires falls/subs to the
  finish. Is the intended fix "pin/sub call `declareWinner` directly
  (bypassing the KO intercept)", or something else? Do not guess — owner call.
- #7 (count-out): is a 10-count wanted in standard matches, or is
  "no count-out" the intended MDickie-style behaviour? Owner call.
- #8: should the eight `live:false` types be hidden/disabled on the select
  screen until they exist, or is the "(soon)" label enough?
