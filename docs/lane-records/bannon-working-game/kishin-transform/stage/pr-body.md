# Character-specific action system (WWE 2K26 pull) + Kishin Liger transform

Lane (j5b), Mars 2026-11-22 ~15:35 + full design ~16:33. Base: muse/web-upgrade @ 6acbbaa1 (re-spliced by lane (j5c) from the 3e65f2ab originals).

## What this is

Pulls WWE 2K26's **character-specific action system** into Bannon — the
per-character gated action for motions like taking off straps — and wires
Jushin Liger's action to his **Kishin Liger transformation** mid-match.
General system, not a one-off: a registry + dispatch other characters join
later with one `register()` call, no engine edit.

## The real 2K26 binding (verified — Mars's recall was wrong on the trigger)

Mars recalled "left trigger + down". The files say **RT + D-pad Down**:

- Official WWE 2K25 PS5 manual (2K), GAME CONTROLS table:
  `STRAP REMOVAL (ONLY AVAILABLE FOR CERTAIN CHARACTERS) — R+V` (R2 +
  D-pad Down). LT/L2 is RUN in 2K26, not the action modifier.
- Corroborated by four independent 2K26 guides (SmackDown Hotel, games.gg,
  Magic Game World, GameRant 2K24): Xbox RT + D-pad Down, PS5 R2 + D-pad
  Down, PC Space + 4. Scheme unchanged 2K25 → 2K26.
- The decoded 2K26 data carries no input bindings (verified: the #384
  create_moveset layout dumps + CharMoveSetDataTable.jsfb describe slots,
  not buttons — inputs live in the control scheme). The binding is
  verified from 2K's own published control scheme, the authoritative
  source for a control-scheme action.
- Dispatch model (2K): a control-scheme action, NOT a moveset slot.
  Standing-only, gated per character, plays a character-specific
  animation. Not available to CAWs.

Bannon bindings (no gamepad API, no RT key here): gamepad RT + D-pad Down
chord (literal 2K, polled), keyboard `C`, CHAR ACTION touch button.

## The transform (Liger → Kishin)

Input → dispatch → mist first (green 1996/2006, white 2012/2019) →
flash/shake/hitstop/crowd → moveset shift to the brutal/brawler Kishin
set (12 moves) → nameplate → tear-off clip hook (null until the gap lane
lands the clip) → model swap via `loadFighterModel` inside the mist.
Always available from any Jushin attire; enter-as-Kishin supported via
`applyStartForms()` (attire choice). Four variants (1996/2006/2012/2019);
default 1996.

**The Kishin model is NOT landed yet** (gap lane's build on the 2K25
Liger base). Until it lands, the transform degrades gracefully: mist +
moveset + nameplate fire, the model swap is skipped with a logged reason,
and the current model is KEPT (a failed load must never leave a fighter
model-less — `loadFighterModel` removes the old model first, so an
unlanded path is never attempted).

Also shipped: strap removal for the 4 rostered 2K26 strap superstars
(Big E, Bron Breakker, Scott Steiner, Damian Priest).

## Verification

- Node vm sandbox harness (`stage/harness_charaction.cjs`, in the lane
  workdir): **55/55 checks** — registry, gates, full transform path
  (model resolve via model_sources, rename, 12-move shift, mist, delayed
  load call, one-way gate, revert), Liger graceful path (resolve null,
  swap skipped, NO load call, mist+moveset still fire), strap,
  enter-as-Kishin, no-THREE degradation.
- All 306 classic script blocks in both patched engine files compile
  clean (vm.Script).
- Playwright proof run on the Oracle VM, phone 412×915, 2x CPU, 375KB/s,
  video recorded: [RESULT — filled in when the run lands].

## Files

- `src/modules/BANNON_CHAR_ACTION.js` (new, v1.0.0, 622 lines)
- `src/modules/manifest.json` (36 modules)
- `BANNON_v150.html`, `BANNON_v150.src.html` — identical splices (+32,851
  chars each): CSS, CHAR ACTION touch button, action-button branch,
  keymap comment + `C` key, `startFight` hook, tail brick (module inlined
  after `BANNON_CROWD_PLACEMENT`)
- `docs/CHAR_ACTION_SYSTEM.md` (new)

## Notes for the merge coordinator

- Lane (a)'s `BANNON_K26_COMBAT` is NOT in head yet; this lane hooks the
  live engine and carries a guarded forward hook (`setMoveset`) for when
  it lands. No fork of the combat state machine.
- The live-run video stays on the VM (disk); report + screenshots are
  pulled to the lane workdir.
- Do NOT merge until the Playwright run result above is filled in.
