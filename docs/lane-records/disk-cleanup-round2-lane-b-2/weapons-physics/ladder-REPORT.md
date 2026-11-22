# REPORT — Ladder Finishers lane (Bannon weapons-physics program)

**Lane:** LADDER (session 7daf1c91, re-dispatched ~11:00 after the ~10:57 daemon
restart killed the previous lane with zero work done; workdir was empty —
fresh start). **Base:** mhvnsnt/Bannon, `muse/web-upgrade` @ 2bf2c80e.
**No push / branch / PR made** — payload staged for the parent to assemble
into `muse/weapons-physics` + one PR. No merges.

## What I did

1. **Researched the last WWE game with ladder finishers** (GitHub + web +
   modding community + the real 2K26 game data in-hand). **Answer: WWE 2K25.**
   2K26 removed them — proven from the real 2K26 files, not just guides.
2. **Wrote the research doc** (`payload/docs/LADDER_FINISHERS.md`): the
   verdict, the exact 2K25 mechanic (both variants), the move list, the
   removed-features table (8 items, all sourced), and the honest real-vs-
   reconstructed split for motion/clips.
3. **Built the mechanic as a brick** (`payload/src/modules/ladder_finishers.js`,
   436 lines, IIFE following the established module pattern): ladder climb →
   stand on top → finisher onto the prone opponent (variant B) + the
   on-ladder grapple finisher when the opponent shares the ladder (variant A)
   + ladder signatures (2K25 had those too). Additive hooks only; no engine
   code edited; the built HTML was not hand-touched.
4. **Verified harness-level:** 51/51 Node tests pass; scratch build via the
   real `scripts/build_web.cjs` succeeds and `--check` is up-to-date.

## The verified answer

- **2K23:** ladder finisher exists (Create-a-Moveset assignment, both at the
  top on opposite sides, RT+A/R2+X; RKO/Rock Bottom examples).
- **2K24:** exists ("grapple your stunned opponent… to perform a risky move
  from the top of the ladder" — GameRant).
- **2K25 — LAST GAME:** headline feature, SmackDown Hotel verbatim: "You can
  now perform Finishers and Signatures from the top of the Ladder like in the
  old games!" GameRant 2K25 guide: "If you have a finisher stored at the top
  of the ladder, press RT/R2 + A/X."
- **2K26 — REMOVED.** Proven from the real 2K26 v1.06 files: the named move
  catalogue (14,999 entries) has 26 ladder moves and **zero** ladder
  finishers (while "Announce Table Finisher" variants ARE named that way);
  the 358-slot moveset model has **no ladder-finisher slot** (finisher block
  38–47 is generic; ladder slots 223–240 hold Scoop Slam 6 / Military Press
  Drop 3 / Head Kick 2 / TBD). One contrary signal (a templated RealSport101
  2K26 line) is addressed and discounted in the doc — those guides demonstrably
  recycle prior-year text.

## What was verified and how

| Check | Method | Result |
|-------|--------|--------|
| 2K25 has ladder finishers | SmackDown Hotel 2K25 hub page (opened, line 178) + GameRant 2K25 ladder guide (opened in full) | CONFIRMED, quoted verbatim |
| 2K24 / 2K23 have them | GameRant 2K24 guide + RealSport101 2K23 guide + 2K23 guide text | CONFIRMED |
| 2K26 removed them | Grep + Python over the real named 2K26 data: `bannon-2k26-movesets/out/library/2k26-moves.json` (14,999 entries), `slot-map.json`, `slot_profiles.json` | CONFIRMED (0 ladder finishers; no slot) |
| AnimIT earlier-K support | Read AnimIT porting guide + searched its tree for K22–K25 / 2K22–2K25 | **NONE** — K26 only (HCTP / 2K26 / AEW). No K25 decoder exists in-hand. |
| 2K25 clip banks in hand? | Checked pwm-free (character .pacs only), 2K19 .pacs (JBOY models, no move clips), download status | **NOT reachable this lane.** 2K25 FitGirl v1.28 is staged paused (re-hunt lane, 37 seeds) — downloads start after the VM disk expansion. Follow-up documented in the doc §6. |
| Module syntax | `node --check` | OK |
| Gate + execution + hooks | `verify/harness.cjs` — real module loaded in node:vm against stubbed engine (51 tests: 11 gate, 2 executions with exact damage numbers, signature path, all 3 hooks, double-install guard, bare-context safety, name resolution) | **51/51 PASS** (output in `verify/results.md`) |
| Build integration | Scratch copy of `BANNON_v150.src.html` + `build_web.cjs` + modules (never touched the shared clone): `node scripts/build_web.cjs` + `--check` | Build succeeds, 2 modules inlined, 62,884 lines, `--check` UP TO DATE; module spliced at 43101, between BANNON_BUCKLES and BANNON_RULES (marker position) |
| Gitleaks-clean | Payload contains no secrets/tokens/keys (docs + JS + JSON only) | Clean by inspection; no credentials anywhere in the payload |

**Not verified (stated plainly):** no live in-game run — the module has not
been seen running inside the real engine or on a device. The harness proves
the logic against faithful stubs, not the live game. No visual showcase was
produced (ANIMATION HOLD: no new-move visuals to Mars until the converter fix
is proven + he signs off — nothing here is presented as a showcase; the PR
should be labeled ENGINEERING PROOF ONLY).

## What's unwired and why

- **AI use of ladder finishers:** the brick exposes `tryLadderFinisher(f)`
  (fighter-agnostic) + `aiShouldLadderFinisher(f)` (side-effect-free read),
  but no AI decision code calls them yet. The AI never climbs a ladder on its
  own today, so there was no decision point to hook. A future AI pass can call
  `aiShouldLadderFinisher` from the ladder-climb decision.
- **Moveset-creator UI for the ladder-finisher slot:** the brick reads an
  authored `CHAR_FINISHERS[key].ladderFin` and exposes `assign(key, move)`,
  but no creator UI writes them yet. The assignment table lives in the module
  (single source of truth) + the doc.
- **Real 2K25 motion:** not reachable this lane (see above). The delivery is
  reconstructed on Bannon's real dive/grapple systems and labelled as such
  everywhere. When 2K25 v1.28 lands, decode the RKO/Rock Bottom-class clips
  and swap the motion layer — the gate stays untouched.
- **Removed wrestlers / lost super finishers / 2K15 finishers:** documented
  in the removed-features table with pull-back status; not this lane's scope
  (roster/models belong to the conversion waves; super-finisher clips need the
  2K25 files).

## Ladder-prop contract (for the weapons lane / parent integration)

What this brick expects from the ladder prop — it reads these fields and
never moves the ladder itself:

- **Prop:** `BANNON_PROPS` entry with `type: 'ladder'`, `state: 'upright'`
  (a `'leaned'` ladder has no top to stand on — the gate refuses it),
  `standHeight` **2.4 m** (already the engine's value).
- **Fighter on the ladder:** `f._onProp` = the prop object (same object
  identity for both fighters on one ladder — variant A keys off this),
  `f._onTop` = true once standing on top (set by `BANNON_PROPS.standTop()`).
  Rungs alone (`_onTop` false) do NOT qualify — 2K25 requires standing atop.
- **Fighter state:** `state` is `'climb'` (or `'perch'` after the engine's
  auto-transition) while on the ladder. The brick does NOT depend on state —
  only on `_onProp`/`_onTop` — so it is robust to that transition.
- **Input:** the finisher input is the engine's existing MOD+special
  (powerMod = Shift / block / MOD button + special). No new button. The
  original `playerAttack` returns early on `state==='climb'`, which is why
  the brick's wrapper must run before it (it does — installed at the module
  marker, after all existing `playerAttack` wrappers).
- **Dive launch:** variant B calls the real `startDive(type, false)` from
  `airLift` 2.4; the dive aims at the opponent via the existing aerial code.
  Max horizontal ladder-to-opponent range for the diving finisher: **2.5 m**
  (`TUNING.DIVE_RANGE`).
- **Knock-off:** variant A clears the victim's `_onProp`/`_onTop` and calls
  `triggerKnockdown` — the ragdoll seeds from world joint positions, so the
  fall starts at ladder height. The attacker stays on top.

## File manifest (payload path → repo path)

| Payload path | Repo path | Notes |
|--------------|-----------|-------|
| `payload/docs/LADDER_FINISHERS.md` | `docs/LADDER_FINISHERS.md` | Research doc + removed-features list + sources |
| `payload/src/modules/ladder_finishers.js` | `src/modules/ladder_finishers.js` | The brick (436 lines, IIFE) |
| `payload/src/modules/manifest-entry.json` | — (merge into `src/modules/manifest.json`) | Fragment only — append the `module` object after the BANNON_EDITOR entry. Do NOT copy as a file. |

No `payload/assets/` — no clips or models were reachable (see §6 of the doc);
nothing fake was staged to fill the gap.

## Assembly notes for the parent

1. **Manifest union:** the three lanes each stage a manifest fragment. UNION
   the entries into one `src/modules/manifest.json` (order: editor.js, then
   the lane modules — build order = manifest order). Do not let one lane's
   full manifest overwrite another's.
2. **Build from the integration branch's in-sync src** if possible: MEMORY
   (2026-11-21 ~11:48) records SRC/DIST DRIFT — committed `BANNON_v150.src.html`
   is 2,920 lines behind the dist on `muse/web-upgrade`. A fresh build from
   the drifted src would regress the dist; that is pre-existing, not caused
   by this lane. My scratch-build verification used the src as-is and proves
   only that the module splices + builds cleanly.
3. **PR label:** ENGINEERING PROOF ONLY (animation hold — no showcase).
4. **Test after assembly:** the harness re-runs with `node verify/harness.cjs`
   from this workdir (exit 0 = 51/51). A live device run of the ladder
   finisher (climb → stand top → MOD+special, both variants) is still owed.
