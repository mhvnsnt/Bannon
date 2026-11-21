# God Within — Roster Select (pick anybody to be)

**Brick:** `BANNON_GODWITHIN_ROSTER_SELECT` v1.0.0 (`tools/godwithin-roster-select/BANNON_GODWITHIN_ROSTER_SELECT.js`,
injected into both HTML files before `</html>`, PR #186 style).
**Harness:** `tools/godwithin-roster-select/harness.cjs` (49 assertions, Node vm sandbox).
**Kill switch:** `window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED = false` — the brick loads but
stays inert and God Within starts exactly as before, as BANNON.

## What it does

At God Within start the player picks who to be. The Island (2K26) lets you pick 1 of 3 created
characters; ours puts up the **whole roster + all created-character slots**:

- **The roster** — every entry from `ROSTER_ALL()` (MOVESET_DB + forged characters from the
  creative suite), with in-game GLB-render portraits via `BANNON_PORTRAITS` (the same
  `data-porbg` + `IntersectionObserver` lazy pattern as the pre-fight character select).
- **Created characters** — every saved CAW from the existing storage (`bannon_caw_list` +
  `bannon_caw_<name>`), plus **one create-new entry per empty slot** up to the 2K26 official
  limit of **200 CAW slots** (PR #174 sweep). Tapping an empty slot opens the CAW creator
  (the same `#cawBtn` door the pre-fight select's CREATE button uses).

The picker is phone-first: 412×915 viewport, thumb-scrollable grid, big touch targets,
character images dominant (in-game model renders, never real-life photos). Tap a card to see
their stats + storyline hook in the detail bar, tap **BE \<NAME\> ▶** to begin as them. The
last-played person gets a one-tap **CONTINUE ▶** strip at the top. Search filters by
name/faction. ✕/Escape cancels back to the main menu without starting.

The pre-fight character select is **not touched** — this is a separate overlay for God Within
only (the select-opt lane owns the pre-fight select).

## The handoff (how "being" someone works)

Picking a person starts God Within **as** that person — their model, their stats, their
storyline hook. The per-person storyline *content* is a later stream's job; this brick is the
picker + the handoff.

1. **Intercept.** The brick wraps `BANNON_GODWITHIN.start` (the GOD WITHIN menu button's
   target). With no persona chosen for this entry it opens the picker instead of starting.
   Picking calls `beginAs()`, which sets `window.CAREER_ME` + `window.__godWithinPersona`
   and re-enters `start()` through a pass-through flag — so every other start wrapper
   (WE/DW's pollers, LIFE's start) still runs, in whatever order the bricks loaded.
2. **The spine hard-codes 'BANNON'.** `BANNON_GODWITHIN.start` sets
   `MATCH_SETUP.p1Name = 'BANNON'` and calls `startFight()`. It cannot be told who to be.
   So the brick also wraps `window.startFight`: on a God Within roam entry
   (`window.__godWithinRoam === true`, a pending persona, not a `__PREVIEW_BUILD`) it
   rewrites `MATCH_SETUP.p1Name` to the persona **before** fighters are built — so the
   player fighter gets the persona's MOVESET_DB profile, `fighterOptsFor` look, GLB model
   (`applyCharModels`) and attire (`dressFighter`) through the normal engine path, with no
   post-hoc re-skin. The rival slot (`p2Name`) is rewritten to the persona's top universe
   rival when the universe has one (via `BANNON_UNIVERSE.rivalsOf`). The pending persona is
   single-use and consumed by that build.
3. **CAWs.** A created character has no MOVESET_DB entry, so the Fighter constructor falls
   back to the BANNON profile (the same fallback the engine already uses for unknown names);
   after the build the brick applies the CAW's stored spec/shape to the player fighter using
   the CAW editor's own load pattern (`shape`, then `applyFighterSpec`, then `dressFighter`).
4. **Observable handoff.** `window.CAREER_ME` (LIFE / story / universe read this),
   `window.__godWithinPersona` (pending, consumed by the intercept), the saved lastPersona,
   and a `bannon:godwithin:persona` CustomEvent carrying the persona
   `{ key, name, kind, stats, hook }`. `storylineHook(persona)` returns the hook descriptor
   (`hookId`, faction, archetype, canon, bio, rival) that the per-person storyline stream
   builds from.
5. **Switch mid-roam.** A **👤 WHO AM I** button is added to the `#gwBanner` (same pattern
   as the WE/DW brick's banner buttons). Tapping it re-opens the picker in switch mode;
   picking stops the current roam and starts a new one as the new person.

**Guards.** The startFight intercept fires only for a God Within roam entry: career and free
roam (`enterWorld`) set `__godWithinRoam = false` and never set a persona, and select-screen
preview builds set `__PREVIEW_BUILD` — all untouched. Starting while already active passes
straight through (no picker mid-roam unless the switch button is used).

## Persistence

`localStorage` key `bannon_godwithin_roster_v1`: `{ v:1, lastPersona, recent[≤5] }` — last
persona + recent picks only. Roster and CAW data are never duplicated; both are read live
from `ROSTER_ALL()` and the `bannon_caw_*` keys every time the picker opens.

## Known limits (honest)

- The God Within spine's `talk()` still hard-codes `me = 'BANNON'` for promo lines and
  relationship changes — the LIFE/universe layers read the picked `CAREER_ME` correctly, but
  that one spine function does not. Flagged for the per-person storyline stream.
- The spine's `start()` also picks the rival from BANNON's rivals before the intercept
  rewrites it — the rewrite happens before any fighter is built, so the player never sees
  BANNON's rival; the only residue is the spine's internal variable.
- CAW personas fight on the standard (BANNON fallback) profile until their story grows them
  — the detail bar says so plainly. Per-CAW stats are a storyline-stream decision.
- Empty-slot numbers are positional display numbers (list order), not storage keys — CAW
  storage is name-keyed (`bannon_caw_<name>`), unchanged.

## Verification

- `node tools/godwithin-roster-select/harness.cjs` — 49/49 (roster + slots, persona
  resolution, start intercept, roster/CAW handoff incl. the p1Name rewrite + rival swap +
  spec/shape apply, switch flow, intercept guards, kill switch, cancel, persistence, status).
- Phone-viewport Playwright capture (412×915) against the staged build — see the PR body for
  the screenshot set and the per-check results (picker opens on GOD WITHIN, counts,
  VIPER pick + BEGIN, roam as VIPER, WHO AM I switch to RONIN).
