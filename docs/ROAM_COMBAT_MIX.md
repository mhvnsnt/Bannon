# Roam Combat — The Mix

**Status: v1.0.0 wired — 2026-11-21.** Engine brick `BANNON_ROAM_COMBAT` (v1.0.0) in
`BANNON_v150.html` + `BANNON_v150.src.html`. Data in
`assets/data/godwithin/roam-combat.json`. Headless harness:
`tools/godwithin-roam-combat/harness.cjs`.

**What this is:** free-roam combat for God Within — the MDickie rule, in one line: in
the Island you CANNOT fight while walking around; in God Within you CAN. Walk up to
any NPC and punch them, get challenged by a rival, grab a weapon off the ground, watch
the crowd gather, finish it outside the ring — or take it to the ring as a real match.

**The layer rule (Mars ~18:30, layer-don't-replace):** roam combat is a STATE LAYER
over the combat that already ships. It decides WHO fights, WHEN it starts and ends,
and WHAT HAPPENS AROUND it. The strike/grapple/physics do the fighting — this brick
never replaces them and never re-tunes in-match combat. The commercial systems below
are design references studied as facts, not code: **no code was copied from any of
them**. Everything in the brick is Bannon's own original code, built on the modules
that already ship.

## Foundation vs layer — the one table

| Source | What it is | Foundation or layer? |
|---|---|---|
| WWE 2K26 (Bannon engine) | The combat itself: `applyDamage`, strikes, grapples, physics, weapons, KO model, match types | **FOUNDATION** — the fight. Untouched by this brick. |
| God Within spine + Open World | Roam, NPC bodies, `initiateBrawl`, proximity prompts | **FOUNDATION** — the world the fight happens in. |
| MDickie Wrestling Empire v1.8.0 | Brawls anywhere, confrontation → brawl OR ring showdown, 21 world weapons, gossip | **LAYER** — the shape of a roam fight. |
| MDickie Hard Time (2007) | Weapons as world objects, fights have consequences | **LAYER** — weapons + aftermath. |
| Urban Reign (+ Redux) | Multi-attacker street brawling, environment as part of the fight | **LAYER** — the fight design; its converted motions are the future roam move pool. |
| Bethesda (Skyrim) | NPC AI Data: Aggression / Confidence / Morality; PACK schedules | **LAYER** — who reacts, and how. |
| Tekken 5 Devil Within | Mob fights, teams, shared input path, Devil gauge | **LAYER** — teams + daemon, via the WE_DW brick. |
| 2K26 Island | Open hub, held props as weapons | **LAYER** — held props feed the strike path. |

## Per source — what each contributes

### WWE 2K26 / the Bannon engine — the foundation

Everything the fight is made of already ships; the brick only routes through it.

- `applyDamage` (~11220 in `BANNON_v150.src.html`, base 2bf2c80e) is the central
  strike path — the brick wraps it once (team guard + weapon bonus + daemon fallback
  + first-hit-starts-brawl), following the v101 wrap's precedent (~3487). The engine
  itself applies the attacker's `powerMultiplier` inside `applyDamage` (~11229) —
  that line is what the WE_DW v1.1.0 daemon patch rides on (see Devil Within below).
- `playerAttack` (~13648) and `Fighter.prototype.opponent` (~3732): the brick
  overrides `opponent()` during a live brawl only, so every participant targets their
  nearest enemy-team fighter instead of `fighters[1]`.
- `BANNON_ITEMS` weapons (~43159): the 5-type physics catalog (chair/table/bat/
  ladder/monitor) + spawn/pickup/swing/drop. The brick places WE-named weapons in the
  world and routes their damage through `applyDamage`; the in-match `swingWeapon`
  path is untouched.
- `BANNON_RULES.MATCH_TYPES` (~43049): standard (dq/countout) vs hardcore
  (falls-count-anywhere) — an escalated brawl becomes a HARDCORE match because it
  started as a brawl.
- The KO model (~57699): hp 0 does NOT finish a match by default (koWin opt-in).
  Roam finishes are detected by this brick's poller, never by the match engine, and a
  roam finish never declares a match winner.
- `window.crowdReaction(intensity)` (~13052) and `announce()` → `BANNON_PRESENT`
  (~15102): the presentation APIs the brick calls for crowd pops and brawl
  start/finish callouts (lower-third only — no full-screen text).

### MDickie Wrestling Empire v1.8.0 — the shape of a roam fight

Sources read, not re-pulled: the WE v1.8.0 decompile (`GDFKEAMIOAG.cs` — the 21
weapon names; `BFBKLJHKKGE.cs` — "Backstage Brawl", "A fight erupted backstage
between "); `Manual.txt` (an invasion ends in "a backstage brawl or a public
showdown in the ring"; picking up a downed person is friendly if not fighting).

What WE contributes, as Bannon systems:

- **Brawls anywhere.** The OPEN_WORLD spine already had `initiateBrawl` (matchActive
  + hostile + idle only); this brick turns it into a full brawl start — teams, allies
  joining, reactions, weapons, finishes.
- **Confrontation → brawl OR ring showdown.** The FIGHT button and the first punch
  start a brawl; ESCALATE promotes it to a booked HARDCORE match in the arena, with
  the damage carried over (both men start the match at their brawl-end hp, never
  below 1).
- **21 world weapons, by name.** WE's weapon names are the flavor; each maps to the
  closest Bannon physics type and keeps its WE name as the label (a Beer Bottle
  swings like a bat and reads as a bottle). Full map in `roam-combat.json`
  (`weapons.weNameToBannonType`); bottles and bricks are one-shot (durability 1).
- **Gossip.** A brawl writes "A fight erupted backstage between X and Y" to the
  universe news feed, and rivalry heat +10 — the WE_DW brick's `gossip()` picks it
  up from `topFeuds`/news.
- **Being challenged.** A rival with real heat (≥10) and real aggression (≥2) comes
  to you at close range; FIGHT accepts, walking away declines.

### MDickie Hard Time (2007) — weapons as world objects, consequences

Sources: `Weapons.bb` (WeaponCycle / WeaponProximity / AttackViable / weapThrower /
ExplodeWeapon / ScarWeapon), `Crimes.bb` (CourtCase — fights have consequences);
Wrestling MPire 2008 `Gameplay.bb` (ManageCrowd / Pop / DeclareFall / KeepScore /
EndMatch), `Promos.bb` (ChangeRelationship), `Meetings.bb` (encounters).

- **Weapons lie around.** Each zone spawns a deterministic set of weapons
  (`zoneWeapons` in the data file — the same chair is in the same spot every visit).
  You walk up and take one (2.5 m pickup range, Hard Time WeaponProximity); you can
  throw one (it flies, hits, and lands back in the world); bottles and bricks shatter
  on first impact.
- **No separate weapon button.** You strike normally while holding a weapon and the
  hit-path wrap adds the weapon's damage. That is the layer rule in action.
- **The crowd reacts to MOMENTS, not damage ticks** (MDickie Pop()). The brick calls
  `window.crowdReaction` on brawl start, knockdowns, comebacks, count-outs, and big
  shots — scaled by the zone (an arena crowd pops; nobody watches at home) — and the
  WATCH-reaction NPCs gathering at ringside ARE the visible crowd in the world.
- **Fights have consequences** (Aftermath.bb + Promos.bb ChangeRelationship, wired
  through the modules that already ship): winner momentum +8, rivalry heat +10, RPG
  XP +50; loser momentum −8, LIFE physical −15, relationship −1; the gossip line.
  A brawl costs the body even when you win (winner physical −5).

### Urban Reign (+ Redux) — multi-attacker street brawling

Source: the Urban Reign teardown + converter (`bannon-tier0-moves/urban-reign/`:
`ur_bone_map.json`, `ur_bank_to_bannon.py` — 829 general-bank clips decode clean;
ground/throws/flips floor-clamped).

Urban Reign is the MODEL for the fight design, not a code source:

- **Multi-attacker.** The player fights several enemies at once; the brick's
  `opponent()` override (nearest enemy-team fighter) is UR's lock-on, and the team
  guard (only different teams can hit each other) keeps allies from friendly-firing.
- **The environment is part of the fight.** Walls, ground, and props count —
  Bannon's `surfaceImpact` already reads slams harder on concrete/steel, and the zone
  tables carry a slam surface per zone.
- **The move pool (pending Mars's calls).** The converted UR pool is 1,151 moves
  (484 named, 667 unnamed); 114 weapon clips convert body-motion-only (the weapon
  prop is Bannon's own, so a UR weapon swing plays on a Bannon chair/bat). D3 (which
  moves go in) and D5 (verbatim `ur_name` vs Bannon-rename) are still Mars's calls —
  this brick does NOT pick them. When D3/D5 land, the roam move pool is a data
  update, not a code change. Roam fights lean on the STANDING UR pool (strikes,
  brawling) for v1; ground moves / throws / flips are floor-clamped (playable, poses
  approximate) until a root-orientation fix lands.

### Bethesda (Skyrim) — who reacts, and how

Source: UESP NPC record doc (AIDT struct): Aggression 0–3, Confidence 0–4, Morality,
combat style. PACK records: AI packages / schedules.

- **Reactions are FLEE / WATCH / JOIN / CALL FOR HELP**, decided from Bethesda's AI
  Data. Bannon's universe records do not carry those fields yet, so the brick DERIVES
  them from what the records DO have — and uses explicit `aggression` / `confidence`
  / `morality` fields when a record has them. Derivation: aggression from
  archetype/style + rivalry heat; confidence from universe rating + momentum + hp
  fraction; morality from allegiance (face = high, heel = low, staff = high).
- **Priority:** FLEE beats everything (a coward runs even for an ally). CALL FOR HELP
  beats JOIN for high-morality non-combatants. JOIN beats WATCH. WATCH is the default
  for a neutral with nothing at stake.
- **Distance gates everything** (the PACK model): reactions only roll inside 12 m of
  the brawl centre; beyond that, NPCs carry on with their schedule — the fight
  interrupts their day only if they are close enough to see it. Watchers gather at
  3.5 m ringside; fleeing NPCs run away from the centre.
- **Calls for help resolve in 8 s.** A good samaritan fetches the victim's allies (a
  run-in via `BANNON_RULES.triggerRunIn`); staff/security BREAK UP the fight (both
  sides separated, brawl ends, heat + consequences still apply — the fight happened).
- `decideReaction` is pure (same inputs, same output) and harness-tested directly.

### Tekken 5 Devil Within — teams, the daemon, the shared path

Source: the Devil Within content doc (`godwithin-we-devilwithin`); the systems are
wired by the WE_DW brick (PR #199, v1.1.0).

- **Teams.** One team flag, shared with the WE_DW brick: `fighter._dwTeam`
  (0 = player side, 1 = enemy side; unflagged = neutral, not in a brawl). Setting it
  twice is idempotent, so both bricks can set it and neither breaks the other. The
  team guard in the `applyDamage` wrap ONLY runs while a roam brawl is live — in a
  booked match every fighter is unflagged, so an unguarded `canHit` would block ALL
  in-match damage.
- **The daemon multiplier — owned by WE_DW v1.1.0, exactly once.** PR #186 (v1.0.0)
  set `window.BANNON_DAEMON_DMG_MULT` (1.5 while transformed) but nothing read it —
  its limit #2 said "the combat lane needs to read it in the strike path", and this
  lane was written to owe that wiring. PR #199 (v1.1.0) resolved it first, and
  better: its `transform()` sets the player's `powerMultiplier` to base × 1.5, and
  the engine's hit path already multiplies by `powerMultiplier`
  (`applyDamage` ~11229) — so the 1.5× lands with no combat code touched, and
  `revert()` restores the base. This brick's wrap therefore does NOT multiply by the
  flag when WE_DW v1.1.0 is present (detected by its public `applyDaemonMult`) —
  applying the flag on top would double it to 2.25×. The flag read survives only as
  a fallback for WE_DW v1.0.0, which set the flag but never applied it. The harness
  verifies both: v1.0.0-style → the flag carries the 1.5×; v1.1.0-style → the
  transform carries it and a strike deals exactly 1.5×, never 2.25×.
- **The gauge feeds both ways.** Brawl start +5, brawl won +20, KO +20 (via
  `WE_DW.gain`, when that brick is present). Gauntlet fighters (`_dwMob` / `_dwBoss`)
  are never roam-brawl targets — the gauntlet is its own fight.
- **Shared input path.** The same combat system for everyone: NPC allies and enemies
  strike through the same `applyDamage` / `opponent()` path as the player.

### 2K26 Island — held props feed the strike path

Source: the Island brick (PR #196, `BANNON_GODWITHIN_ISLAND`), which exposes the
prop registry plus `heldProp()` / `propDamage()` for this lane to read.

- **The Island rule, kept:** in the Island you cannot fight while walking around.
  The Island's held props are still weapons when you CAN fight — in God Within roam,
  a held Island prop (Fire Extinguisher 18, Table 25, Chair Stool 14, Push Broom 12,
  Spray Can 8) adds its damage to your strikes through the same hit-path wrap as a
  BANNON_ITEMS weapon.
- **One weapon at a time.** A held BANNON_ITEMS weapon wins; the Island prop is the
  fallback when your hands are otherwise empty. Island props have no durability in
  the Island brick, so they don't break — the bonus is flat.
- **Feature-detected, optional.** The wiring reads `heldProp()` / `propDamage()`
  only when the Island brick is present; the roam brick works fully without it, and
  the harness tests both. Non-weapon props (Apple, Phone, Camera, Rag, Match Stick,
  Orion Mask) return no damage and add nothing.
- The Island's districts, towers, tarot, and quests are the Island brick's own
  systems — this lane reads only the held prop.

## Finishes — no ring, no ref, no pins

There is no ring, no referee, and no pinfall in a roam brawl, so finishes are MDickie
+ 2K count-out hybrids (full table in `roam-combat.json`, `finishes`):

- **KO_10_COUNT** — a downed fighter gets a 10-count (one count per second, fed).
  Getting up before 10 resets the count; counted out at 10, their side loses them.
- **FLEE** — the roam count-out: a side whose every standing fighter has fled past
  the zone flee radius loses. A single fighter fleeing just leaves; their side
  fights on.
- **SURRENDER** — hp ≤ 25% AND confidence ≤ 1 gives up; the player can surrender
  from the panel too.
- **BROKEN_UP** — security/staff intervention ends it with no winner.
- **DRAW** — both sides down at once, or the 5-minute brawl clock runs out.
- **ESCALATED** — not a finish, a promotion: the brawl becomes a booked HARDCORE
  match, damage carried over.

## UI — the presentation standard

- The FIGHT button is APPENDED to the interact box, never innerHTML-replaced
  (OPEN_WORLD already replaced the box once; wiping it again would kill the
  TALK/BRAWL buttons). When a rival challenges you, the button says so.
- Brawl start and finish go through `announce()` (the small broadcast lower-third);
  everything else is the event feed. No full-screen text, no centre-screen callouts.
- The panel (⚔ ROAM FIGHT banner button) shows status, the 10-count, the held
  weapon, and ESCALATE / FLEE / GIVE UP / PICK UP / DROP / THROW.

## v1 limits (honest)

- **Grapple damage bypasses `applyDamage`.** Grapples write hp directly
  (~9660–9699 in the base), so grapple damage does NOT get the team guard, the
  weapon bonus, or the daemon multiplier — only strikes route through the wrapped
  path. A same-team grapple during a brawl still lands. Fixing that means wrapping
  the grapple damage sites, which is a v2 job.
- **One live brawl at a time.** A second brawl cannot start while one is active.
- **The UR move pool is data, not wired yet** — D3/D5 are Mars's calls (see Urban
  Reign above).
- **The daemon fallback is v1.0.0-only.** If WE_DW is absent entirely there is no
  daemon form at all, so there is no multiplier to apply — the brick does not invent
  one.

## Files

- `tools/godwithin-roam-combat/BANNON_ROAM_COMBAT.js` — the brick (v1.0.0).
- `tools/godwithin-roam-combat/harness.cjs` — headless scenario tests.
- `assets/data/godwithin/roam-combat.json` — the full sourced runtime tables.
- `docs/ROAM_COMBAT_MIX.md` — this file.
- `BANNON_v150.html` + `BANNON_v150.src.html` — the brick injected after the
  OPEN_WORLD block.
