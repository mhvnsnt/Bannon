# KoC2 Grappling System — Wiring Spec (Bannon, UE5.8 + Lyra)

**Source game:** King of Colosseum II (Spike, PS2, 2004). **Lane:** E.
**Date:** 2026-11-19. **Status:** spec from research (FAQ + community
sources, SEARCH-VERIFIED); data files land alongside once the ISO
extraction yields the real tables — this spec is written so the extracted
data drops into the schemas as-is.

**How to read this:** KoC2's grappling is the *decision layer* underneath
Bannon's physics. KoC2 decides WHAT happens and WHEN it is allowed;
Bannon's physics (momentum, weight, collision — not canned clips) decides
HOW it looks and feels. Nothing here is a canned animation list: every
KoC2 move maps to a Bannon physics-driven execution with KoC2's timing,
gating and damage rules on top.

**Related:** `KOC2-CROWD-WIRING-SPEC.md` (audience ranking + live momentum),
`assets/moves/koc2-moveset-slots.json` (machine-readable slot schema),
`assets/moves/koc2-systems.json` (styles, rules, skills, parameters).
Lane C owns the Ultra Violence + Neckbreaker mechanics layer (P8
crowd-momentum) — this spec records the connection points and does not
build Lane C's work. Lane A owns UE C++ wiring — if a C++ change is needed,
this spec flags it; this lane writes data + specs + docs only.

---

## 1. The clutch: two-beat grappling

KoC2's core verb is the **clutch**: a two-beat grapple. Beat 1 locks the
hold; beat 2 executes the move — but only if the player times beat 2
inside the clutch's window.

| Beat | Input (PS2) | Bannon mapping |
|---|---|---|
| 1 — Lock | Hold R1 + one of 6 buttons | Grapple-modifier + 1 of 6 clutch picks |
| 2 — Execute | One of 7 buttons at the timed moment | Timed confirm inside the clutch window |

- **12 clutch types:** 6 front (Square / Cross / Circle / Triangle /
  Square+Cross / Triangle+Circle, each held with R1) + 6 back. Each clutch
  holds **7 executable moves** (Square / Cross / Circle / Triangle / R1 /
  Square+Cross / Triangle+Circle). Total grapple slots: 12 × 7 = **84**.
- **Timing windows are per-clutch**, not global. Missing the window =
  reversal opportunity for the defender, or the grapple breaks. Button
  mashing must fail: the window is a real timing check, not a mash check.
- **Clutch availability is per-wrestler data:** not every wrestler has a
  distinct clutch in every slot. Empty slots fall back to a generic
  clutch or are unavailable — data-driven, see moveset schema.
- **Hammer throw** lives only in the Triangle clutch (press R1 again):
  direction sets the throw target (ropes / corner / apron / out of ring).
  Throwing out of the ring needs center-ring position + held R1 + back to
  the ropes. The thrown wrestler can hang on by holding the opposite
  direction + mashing Triangle as he hits the ropes (costs stamina).
- **Headlock / full nelson:** from the Triangle clutch, R2 = headlock
  (front: drag the opponent anywhere, then strike) or full nelson (back:
  holds him open for the tag partner's strikes). Dragging is a positioning
  verb, not an attack — wire it to Bannon's carry/drag physics.

### Wiring notes (UE/Lyra)
- Clutch = a gameplay state with (clutch_type, facing, window_open,
  window_close, locked_attacker, locked_defender). The window is data:
  each clutch type has a timing profile (open/close in seconds, or in
  animation-phase units once motion data is decoded).
- The confirm input is a **single timed press**, evaluated against the
  window. Early/late = whiff → defender reversal window opens.
- **FLAG TO LANE A (C++):** the timed-confirm + reversal-window plumbing
  belongs in the grapple ability (Lyra ability / gameplay task). This lane
  supplies the timing-profile schema + KoC2's per-clutch windows once
  decoded from the ISO.

## 2. The escalation gate (the rule that makes matches feel real)

**Big moves attempted early are automatically countered.** This is not a
suggestion — the game enforces match structure mechanically:

- Move strength is tiered (light → medium → strong → very strong →
  super strong / Powerball).
- A move's success chance depends on **match time + defender damage**.
  Early + fresh defender + big move = auto-reversal.
- This is what makes KoC2 matches pace like real puroresu: strikes and
  weak grapples first, submissions and stronger grapples next, big impact
  moves and finishers last, close kickouts at the end.

**Bannon rule (from KoC2):** every move has a `min_escalation` tier, and
every match state has a current `escalation` level (from elapsed time,
damage dealt, and crowd state — see crowd spec). Attempting a move above
the current escalation opens a defender auto-reversal. The gate must be
visible to the player (a "too early" tell), not a hidden dice roll.

## 3. Fatigue, breathing, and reversals

- **Stamina** drains with effort and damage. Wrestlers visibly get
  winded (Fire Pro-style fatigue). **Breathing (L1)** restores stamina —
  a deliberate action with a cost (you stand there breathing).
- **Reversal success scales with stamina:** fresh wrestlers reverse
  easily; gassed wrestlers can't. Reversal is a timing press (Square /
  Cross / Circle at the moment the attacker should enter the execute
  button) with up to 3 counter types.
- **Strike defense:** R2 blocks (hold = permanent block, but fully
  vulnerable to grapples). Perfectly timed R2 counters: punches → 2
  counter types; kicks → catch into a dragon-screw clutch.
- **Bleeding** degrades recovery, breathing and awareness (separate
  "bleeding" grades in the skill data). Blood is a state with mechanical
  consequences, not just a visual.
- **Kickouts:** mash any attack button during a pin. Kickout timing can be
  aimed at 2.999 for crowd heat (see crowd spec).

**Bannon mapping:** stamina is already a Bannon concept; KoC2 adds (a)
breathing as a deliberate recovery verb, (b) stamina-gated reversal
probability, (c) bleeding as a debuff state, (d) the escalation gate above.
All four are data + rules, no new engine systems.

## 4. Powerballs — finishers as a scarce, earnable resource

- Each wrestler starts with **1–4 Powerballs** (CAW: 0–5, bought with
  edit points). All available at match start; **no passive regeneration**.
- Powerball moves (Square+Cross / Triangle+Circle slots) do much more
  damage, connect more easily; Powerball submissions tap sooner and
  restrict rope escapes. Many moves are Powerball-only.
- **One regain per match**, only after all Powerballs are spent, by doing
  something heroic and then taunting within 30 seconds of game time:
  (1) kick out at 2.9 while nearly out of energy; (2) fight out of a
  Powerball submission while nearly empty; (3) kick out of a Powerball
  move ending in a pin; (4) catch/reverse a Powerball strike.
- The regain is a crowd mechanic wearing a resource skin: you survive
  something huge, then play to the crowd, and the crowd gives you one
  more big move.

**Bannon rule:** Powerballs are a per-match currency, spent on
super-strong moves. The regain condition ties directly into the crowd
system — implement the regain check in the crowd module, not the move
module (see crowd spec §4).

## 5. Positional move families

The moveset schema (`assets/moves/koc2-moveset-slots.json`) carries the full
34-category, 271-slot structure (33 FAQ categories + the shoot-mount family). The families, in brief:

| Family | Slots | Notes |
|---|---|---|
| Standing strikes | 8 | 4 buttons × (plain / directional) |
| Running attacks | 12 | direct run / rope rebound / vs downed opp |
| Running counters | 4 | vs running opponent |
| Corner attacks | 12 | strikes / running / grapples |
| Clutches | 84 | 12 types × 7 moves |
| Counter back clutch | 3 | reversal follow-ups |
| Ground (face up/down) | 24 | × head/side/feet; pins live in "side" sets |
| Lifting downed opp | 5 | pick up into a clutch |
| Seated / kneeling / all-fours | 4 + 8 + 12 | positional strikes/grapples |
| Aerial | 8 | top rope + climbing; climb speed is per-wrestler data (some can't climb; lightweights can run up) |
| Dives to outside | 8 | near ropes + running |
| Apron attacks / grapples | 8 + 8 | both directions (in→out, out→in) |
| Counters | 2 + 7 | R2 block, R2+dir, kick-catch → dragon screw (7 moves) |
| Double team | 3 | front / back / corner (corner costs a Powerball) |
| Taunts | 4 | right stick; taunts matter (powerball regain, crowd) |
| Entrance / win | 6 + 1 | walk, stage taunt, mid taunt, ring entry, idle, intro taunt, win anim |

**Specialty / finisher flags:** up to 4 specialty moves (lock on easier,
+damage) and 1 finisher (much more damage, renamable). The flag applies
everywhere the move appears in the list. A move's voice clip attaches per
slot. **Do not let a moveset ship without a pin** — pins live in the
ground "side" sets, and replacing them breaks the match (FAQ warning).

## 6. Shoot fighting (mounts)

Separate subsystem for shoot rules (Vale Tudo / Ultimate Crush / U-Style):
4 mounts (Guard / Full / Back / Clutch), each with its own move set, plus
**instant submissions** — lethal holds available only from mounts (or as a
counter when mounted), only when the opponent is very weak, instant tap-out
on lock-on. Wire as a parallel grapple-state machine sharing the clutch
timing rules; the mount is a position state, not a different engine.

## 7. Skills & parameters (the stat model)

**Skills** (point-budgeted in CAW; per-wrestler data for roster):
Powerballs (0–5); Critical type (None / Finisher only / Suplexes / Power
moves / Technical / Striking / Submissions — criticals are instant KOs);
Recovery, Recovery (bleeding), Breathing, Breathing (bleeding), Awareness,
Awareness (bleeding) — Weak/Medium/Strong; Neck/Arm/Waist/Leg strength —
Low/Medium/Strong/Injured; Movement speed; Climbing (cannot/normal/quick/
run-up); Mode skills; Skill package (3 sub-skills).

**Parameters** (offense/defense, 11 each): Punch, Kick, Suplex,
Submission, Stretch, Power, Instant Power, Arm Power, Technique,
Roughneck, Shootfighting (offense); defense swaps in Flying, Crushing,
Lariat. Damage = move base × attacker offense param × defender defense
param × escalation × specialty/finisher multipliers.

**Styles (26):** wrestle style drives animations + move compatibility —
a move with low compatibility to your style is easier to counter/avoid.
Defensive style sets tolerances per move type. Counter style (40, incl.
14 wrestler-unique) sets reversal behavior. Style is data, not code:
`assets/moves/koc2-systems.json`.

**Size (SS/S/M/L/LL)** drives liftability — this is Bannon's
strength-vs-weight lift check (BANNON_LIFT_CHECK) with KoC2's size tiers
as the weight classes. **Weight class** (Light Heavyweight / Heavyweight /
Super Heavyweight / Free) gates matchmaking.

## 8. COM Logic — the AI as data

KoC2 ships a complete, editable AI: **20 behavior tables**, each row keyed
on (situation × opponent injury: Light / Medium / High / Near Defeat),
each row a percentage distribution over actions. Tables: standing, groggy,
front grapple, back grapple, back-capture counter, hammer throw, corner,
downed (5 sub-states), near corner, near ropes, outside, apron, taunt set
1, taunt set 2, mounts, guarding, counter mount, finisher taunts, one
untranslated, other tendencies (breathing, dragging, escaping, weapons).

**Bannon rule:** AI behavior is data in this shape — a table of
(situation, opponent-injury) → weighted action distribution. Do not
hard-code AI tendencies; load COM-Logic-shaped tables per wrestler. The
extracted KoC2 COM Logic values (once decoded from the ISO) become the
reference tables Bannon's AI is tuned against. A wrestler with bad COM
Logic loses despite great stats — the AI data is as much the character as
the moveset.

## 9. What the ISO extraction must yield (for this spec)

Extraction complete 2026-11-19 (49,214 files). Status per item:

- [x] The real roster: 429 name entries / 363 distinct wrestlers
      (file 02010 string category 0) — `assets/moves/koc2-roster.json`.
- [x] The real text database: 25 string categories, 4,021 strings —
      styles, body types, size classes, costume types/parts, titles,
      nicknames, music themes, entrance narration —
      `assets/moves/koc2-text-data.json` (+ full data in western-heart).
- [x] The real music table: 240 entrance-theme titles (file 01454).
- [x] Motion data extracted: 16,660 MVS files (raw) + 6,413 `.mdl`
      model files — the animation *bytes* are on disk; the
      clutch/execute timing values inside them are not yet decoded.
- [ ] Per-clutch timing windows (or the animation-phase markers they map to)
- [ ] Move table: move IDs, names, slots, damage/strength tiers, Powerball flags
- [ ] Per-wrestler movesets (which move in which slot, specialty/finisher flags)
- [ ] Per-wrestler skills, parameters, styles, size, weight class
- [ ] COM Logic tables (the 20 tables × injury levels × percentages)
- [ ] Escalation/reversal tuning values (thresholds, stamina costs)

The five open items all live in the same place: the binary record
region of file 02010 (offsets 0xD8–0x1F778). The record family is
identified (32-byte records occur throughout, one family starting
`04 04 05 05 00 00 00 <index>`, 208 occurrences ≈ the wrestler
count), and the records reference the string table by index — but
the field layout (which bytes are the parameters, the moveset, the
COM Logic) is not yet decoded. That is the follow-up RE task; the
schemas in `assets/moves/` carry the structure with research-derived
placeholder ranges clearly marked as such — never presented as
extracted values.
