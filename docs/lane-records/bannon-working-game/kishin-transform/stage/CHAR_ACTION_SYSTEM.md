# Character-Specific Action System (WWE 2K26 pull) + Kishin Liger Transform

Lane (j5b), 2026-11-22. Module: `src/modules/BANNON_CHAR_ACTION.js`
(`window.BANNON_CHAR_ACTION` v1.0.0), inlined as a tail brick in both engine
files. Registry + dispatch; the mechanic, not the model.

## 1. The real 2K26 binding — Mars's recall was wrong on the trigger

Mars recalled the input as "left trigger + down". The files say otherwise:

- **Official WWE 2K25 PS5 manual (2K, cdn.2k.com), GAME CONTROLS table:**
  `STRAP REMOVAL (ONLY AVAILABLE FOR CERTAIN CHARACTERS) — R+V`, where R =
  R2 and V = D-pad Down. (Glyph calibration from the same table: Wake-Up
  Taunt = C/D-pad Up, Taunt Crowd = Z/D-pad Left, Taunt Opponent = X/D-pad
  Right, Change Payback = V/D-pad Down; RUN = W(HOLD) = L2 — **LT is run,
  not the action modifier**.)
- Corroborated by four independent 2K26 guides, all agreeing, scheme
  unchanged 2K25 → 2K26: The SmackDown Hotel ("Pull Down Straps (certain
  superstars) | R2 + down | RT + down"), games.gg, Magic Game World
  ("Drop the Straps: Space + 4" on PC), GameRant 2K24 (same input; the
  feature returned in 2K24 after 2K19; **not available for custom
  superstars** — it is gated by a character flag, not a moveset slot).

**Verified binding: Xbox RT + D-pad Down / PS5 R2 + D-pad Down / PC Space + 4.**
"Down" is D-pad Down, not the left stick (D-pad Down alone = Change
Payback; RT + D-pad Down = the character action).

**File check:** the decoded 2K26 data in this repo carries no input
bindings — string extraction over the #384 create_moveset layout dumps
(`moveset_mainmenu`, `CAM_attributes`, `moveset_help`: 188 strings total)
found zero strap/taunt/input entries, and `CharMoveSetDataTable.jsfb` is
358 move slots per character with no bindings either. Consistent with
`BUTTON_INPUTS_SPEC.md` §5: inputs live in the control scheme, not the
move data. The binding is therefore verified from 2K's own published
control scheme (official manual + 2K26 guides), the authoritative source
for a control-scheme action.

**Dispatch model (2K):** a control-scheme action, not a moveset slot.
Standing-only, gated per character by an attire/character flag, plays a
character-specific animation. In 2K it is cosmetic (strap removal). In
Bannon the same dispatch drives transforms, strap taunts, and future
per-character actions through one registry.

## 2. Bannon bindings

Bannon has no gamepad API and no RT key, so the same action has three
honest paths to it:

| Path | Input |
|---|---|
| Gamepad (literal 2K) | RT held (button 7) + D-pad Down (button 13) edge — polled by the module's rAF loop |
| Keyboard | `C` (2K PC is Space+4, but Bannon's Space is the special/finisher key) |
| Touch | CHAR ACTION button — 7th action button, `data-btn="charaction"`, mist-green |

All three call `BANNON_CHAR_ACTION.triggerPlayer()`, which dispatches on
the player fighter's character key.

## 3. The registry

`BANNON_CHAR_ACTION.REGISTRY`: charKey → action definition. Kinds:

- `transform` — model swap + moveset shift + effects (one-way per match).
- `strap` — the 2K strap-removal taunt (down-taunt + announce + momentum;
  the visual strap-drop needs per-character strap geometry — future work,
  the dispatch + taunt are real now).
- `taunt-variant` — reserved: a character-specific taunt through
  `performTaunt`.

Add a character later with `BANNON_CHAR_ACTION.register(key, def)` — no
engine edit needed. `unregister(key)` removes one (the playtest harness
uses this for its test-only entry).

Shipped entries:

| Character | Action |
|---|---|
| JUSHIN_THUNDER_LIGER | Transform → Kishin Liger (see §4) |
| BIG_E, BRON_BREAKKER, SCOTT_STEINER, DAMIAN_PRIEST | Strap removal (the 2K26 strap list is 11 names; only these four are rostered in Bannon at head 6acbbaa1 — the rest register the same way when they land) |

## 4. Kishin Liger transform

Mars's order (2026-11-22 ~15:35, full design ~16:33): Kishin is a
**transformation**, not an attire. Mid-match, Jushin Liger transforms
into Kishin Liger. The transform is **always available from any Jushin
attire** (Kishin always underneath, torn from underneath); the player can
**also start the match as Kishin directly** (enter-as-Kishin = attire
choice); presentation follows real wrestling per appearance (mid-match
tear-off '96/'12, enter-as-Kishin '06/'19). Four attires: 1996 vs Muta,
2006 vs Hido, 2012 vs Taichi, 2019 vs Suzuki.

What the transform does, in order:

1. **Mist first** — green (1996/2006) or white (2012/2019) spray from
   mouth height + lingering ground cloud. The swap happens inside it.
2. **Effects** — screen flash, camera shake, hitstop, crowd pop.
3. **Moveset shift** — the fighter's moveset becomes the brutal/brawler
   Kishin set (12 moves, engine schema only — see `MOVESETS.KISHIN_LIGER`
   in the module). Implemented by renaming the fighter to KISHIN LIGER:
   `getMoves` looks fighters up by `opts.name`, so the rename IS the
   shift, and the announce/HUD then say the new name. The original
   moveset is saved on the fighter (`_charActionPrev`) for revert/debug.
   Forward hook: when lane (a)'s `BANNON_K26_COMBAT` lands, the transform
   also calls its `setMoveset` — a guarded no-op until then.
4. **Nameplate** — the HUD name switches to KISHIN LIGER.
5. **Transform clip** — the tear-off animation plays when the gap lane
   lands the clip (`transformClip`, currently null → instant swap + mist).
6. **Model swap** — `loadFighterModel(side, kishinGlb, 'KISHIN LIGER')`,
   ~250 ms in so it lands inside the mist.

**Model resolution order** (`resolveModelUrl`): `BANNON_MODEL_SOURCES`
character KISHIN_LIGER attires[slot] → base character
JUSHIN_THUNDER_LIGER attires[slot] → planned GLB path (only when
`modelReady`) → harness placeholder (never set in shipped data).

**The Kishin model is NOT landed yet** (gap lane builds it on the 2K25
Liger base; `modelReady: false`). Until it lands, the transform degrades
gracefully: mist + moveset shift + nameplate still fire, the model swap
is skipped with a logged reason, and the current model is KEPT. A failed
load must never leave a fighter model-less — `loadFighterModel` removes
the old model before the new one arrives, so an unlanded path is never
attempted.

**Enter-as-Kishin:** `applyStartForms()` runs from `startFight` after the
models are applied. If a fighter's selected alt attire / look matches a
registered transformed form (`matchAlts`: KISHIN_1996/2006/2012/2019,
KISHIN_LIGER, KISHIN), the match starts with the transformed moveset +
name. The model is already loaded by the alt-attire path, so no reload
happens and no transform moment fires.

**Transform variants:** default is 1996 (the birth, green mist,
tear-off). `setTransformVariant('JUSHIN_THUNDER_LIGER', '2019')` selects
another target; the roster/attire UI can set it later.

**Gates** (mirror `performTaunt`): in a fight, standing (no ragdoll /
down / grabbed / grappling), not already used. One-way per match —
re-press is a no-op. `revert(f)` exists for debug/future use; nothing
binds it to input.

## 5. Mist

The module runs its own particle system (THREE.Points, spray + cloud,
mobile-safe cap 240 points), stepped by its own rAF loop. Deliberately
**not** `BANNON_FX` pyro: the owner ruled pyro a show effect, never
mid-match. Mist is a wrestler's in-match effect.

## 6. What the playtest proves (and what it can't yet)

The Playwright proof (phone 412×915, Oracle VM) registers a **test-only**
transform for CAIN_ELIAS at runtime (default attire01 → ring2 Snakeskin
attire04 GLB + test moveset + green mist) and verifies the full path:
input (C key + CHAR ACTION touch button) → dispatch → model swap +
moveset shift + mist + nameplate. The Liger entry's graceful no-model
path (mist + moveset + nameplate, swap skipped, model kept) is verified
the same way. The real Kishin model swap can only be verified once the
gap lane lands the build — the transform function is the same code path
either way.

## 7. Files

- `src/modules/BANNON_CHAR_ACTION.js` — the module (v1.0.0).
- `src/modules/manifest.json` — module entry (36 modules).
- `BANNON_v150.html` + `BANNON_v150.src.html` — identical splices:
  CSS `.act-charaction`, CHAR ACTION touch button, action-button branch,
  keymap comment + `C` key, `startFight` hook, tail brick (module
  inlined after `BANNON_CROWD_PLACEMENT`).
- `docs/CHAR_ACTION_SYSTEM.md` — this file.
