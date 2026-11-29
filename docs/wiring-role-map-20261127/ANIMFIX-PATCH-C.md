# ANIMFIX-PATCH.md — lane C (pair system) patch to BANNON_ANIMFIX.js

## Target (ORIGINAL branch file — apply on top of children A and B, in order A→B→C)

- File: `tools/retarget/bricks/BANNON_ANIMFIX.js` (canonical brick; inlined in
  `BANNON_v150.html` at lines 139771–140424, markers `BANNON_ANIMFIX:BEGIN` /
  `BANNON_ANIMFIX:END`)
- Version: v1.3.0, 650 lines, 65,365 B
- Branch: `wiring/role-map-load-451` @ `e7bb31f9` (base `lane2/convert-role-map-451`)
- Original verified from the lane-1 raw copy
  (`~/workspace/_bannon-2k26-base-20261127/lane1-inventory/raw/BANNON_ANIMFIX.js`,
  sha256 `0e7bdd80b0e25f4a…`); byte-identical on main and on the wiring branch,
  so the lane-1 copy IS the original branch file. Git blob sha as recorded by
  the earlier verification: `ddbf344f…`.
- This file contains FOUR hunks only. Do NOT apply a rewritten ANIMFIX.js —
  there is none. All hunks are additive guards + one per-frame tick call; no
  original line is deleted except the two lines shown as `-` (each replaced by
  an extended version of itself).

## What the patch does (one paragraph)

Grapple binds go through the pair system. When `BANNON_PAIR` holds a pair
lock for a fighter, ANIMFIX stops competing for that body: `want()` and
`mixRole()` yield (no react clip binds while locked), `tieUpOk()` returns
false (no `tie_up` react pose — the pair owns both bodies from the grab, not
just from stage 2), and the `arm(0)` per-frame wrapper ticks
`BANNON_PAIR.tick(f)` after the engine's `updateFighterModel` (lock
watchdog + terminal unlock). The pair brick itself (`BANNON_PAIR.js`, staged
at `tools/retarget/bricks/BANNON_PAIR.js`) does the snap/carry/lock via its
own engine hooks (`startGrab`, `grappleAdvance`, `grappleDeliver`,
`_releaseSlam`, `poseGrabbed`, `updateAI`, `applyDamage`); ANIMFIX only has
to get out of its way. Pin is untouched: after release the receiver ragdolls,
`downLabel` still reads `'down'`, the ZONE pin handler still connects.

## Ordering vs children A and B

Apply A, then B, then these hunks. My hunks touch `want()` (line 168),
`mixRole()` (line 473), `tieUpOk()` (lines 529–530) and the `arm(0)` wrapper
(lines 549–552). Child B's scope (corner/apron/knocked-down) most plausibly
touches `REACT_STATES` entries, the role-map load, `FALLS` and `downLabel` —
not these four sites. If B DID edit `tieUpOk`'s body, apply hunk 3's guard
insertion to B's version of the line (same insertion point: immediately after
the `ANIMFIX_R4 === false` check). If B edited the `arm(0)` wrapper's `var w`
line, apply hunk 4's tick insertion to B's version (same insertion point:
immediately before `return r;`). If either anchor line no longer matches
verbatim, STOP and re-anchor — do not guess.

## Hunk 1 — `want()`: yield react clips while a pair lock is held

`want()` is the only path that binds `tie_up` / `hurt` react clips for a live
fighter (line 174). A pair-locked fighter must never get one: the pair drive
(`poseGrab` + `BANNON_PAIR` snap/carry + move lock) owns both bodies from the
grab until the release, and a react clip binding here would fight it. The
guard sits before the rope-rebound branch too, so it covers every `want()`
exit. Guarded — `BANNON_PAIR` may not be armed yet on the first ticks.

```diff
--- a/tools/retarget/bricks/BANNON_ANIMFIX.js
+++ b/tools/retarget/bricks/BANNON_ANIMFIX.js
@@ -168,7 +168,11 @@
   function want(f, dt){
     var st = f.state, A = f._afx, spd = groundSpeed(f, dt);
     if (A.lastSt !== st){ A.prevSt = A.lastSt; A.lastSt = st; }
+    // ── PAIR (lane C): a pair-locked fighter belongs to the pair system, not to a react clip.
+    // The pair drive (poseGrab + BANNON_PAIR snap/carry + move lock) owns both bodies from the
+    // grab until the release; a tie_up / hurt react clip binding here would fight it. Yield.
+    if (window.BANNON_PAIR && BANNON_PAIR.isLocked && BANNON_PAIR.isLocked(f)) return null;
     if (!f.ragdoll && window.ANIMFIX_REACT !== false && window.ANIMFIX_R4 !== false && (f.reboundT > 0 || (A.cur && A.cur.kind === 'react:rope_rebound' && !A.cur.out && A.cur.t < A.cur.dur - 0.05)) && (st === 'run' || st === 'walk' || st === 'idle')){
       if (clipDriven(f)){ RST.skippedClip++; return null; } var Lr = REACT.rope_rebound, hr = (A.cur && A.cur.kind === 'react:rope_rebound') ? A.cur.hash : firstLoaded(Lr);
       if (hr && cache[hr]){ if (!(A.cur && A.cur.kind === 'react:rope_rebound')) RST.binds.rope_rebound = (RST.binds.rope_rebound || 0) + 1; return { hash: hr, kind: 'react:rope_rebound', loop: false, rate: 1.4, fade: 0.1, strip: true }; } }
     if (!f.ragdoll && window.ANIMFIX_REACT !== false && REACT_STATES[st]){ if (clipDriven(f)){ RST.skippedClip++; return null; } return reactWant(f, st); }
```

## Hunk 2 — `mixRole()`: same yield on the Mixamo proxy path

`mixRole()` mirrors the reaction onto the Mixamo proxy body. A pair-locked
fighter must not get a proxy `tie_up` either. Same guard, same reason.

```diff
@@ -473,4 +473,8 @@
   function mixRole(f, st, A){
     var role = REACT_STATES[st]; if (!role) return null;
     if (role === 'tie_up' && !tieUpOk(f)) return null;
+    // ── PAIR (lane C): same yield as want() — the Mixamo proxy mirrors the reaction, and a
+    // pair-locked fighter must not get a proxy tie_up either. Guarded; BANNON_PAIR may not
+    // be armed yet on the first ticks.
+    if (window.BANNON_PAIR && BANNON_PAIR.isLocked && BANNON_PAIR.isLocked(f)) return null;
     if (A.reactSt !== st){ A.reactSt = st; A.reactHash = null; A.reactFrom = null; }
```

## Hunk 3 — `tieUpOk()`: a pair lock ends the tie-up yield at every stage

The pre-pair rule yields the `tie_up` pose while `grappleStage <= 1` and lets
the engine's grip glue own the bodies from stage 2. But `BANNON_PAIR` locks
the pair at `startGrab` — stage 1 — so a `tie_up` react clip could still bind
during the lockup and fight `poseGrab`'s move-specific setup pose (facelock
secured / rear waistlock / scoop load). With a lock held, the pair owns both
bodies at EVERY stage. The stage-`<=1` yield stays for unbound positions
(no track data → no lock → legacy procedural path, untouched).

```diff
@@ -529,2 +529,4 @@
-  // a tie-up pose only belongs to the LOCKUP: once the hold lifts / carries / delivers, the engine's grip glue owns both bodies
-  function tieUpOk(f){ if (window.ANIMFIX_R4 === false) return true; if (f.state === 'grab') return (f.grappleStage || 0) <= 1; var a = f.grabbedBy; return !a || (a.grappleStage || 0) <= 1; }
+  // a tie-up pose only belongs to the LOCKUP: once the hold lifts / carries / delivers, the engine's grip glue owns both bodies.
+  // PAIR (lane C): once a pair lock is held (from startGrab, stage 1), the PAIR owns both bodies — the lock-up snap
+  // and the move lock, not a tie_up react clip. The pre-pair stage<=1 yield stays for unbound positions.
+  function tieUpOk(f){ if (window.ANIMFIX_R4 === false) return true; if (window.BANNON_PAIR && BANNON_PAIR.isLocked && BANNON_PAIR.isLocked(f)) return false; if (f.state === 'grab') return (f.grappleStage || 0) <= 1; var a = f.grabbedBy; return !a || (a.grappleStage || 0) <= 1; }
```

## Hunk 4 — `arm(0)` wrapper: tick the pair lock once per fighter per frame

The wrapper already runs `downLabel` before and `step` / `groundLock` /
`footIK` / `antiSink` / `depop` after the engine's `updateFighterModel`.
The pair tick goes last, after `depop`: it is lock hygiene only (watchdog
abort + terminal unlock). The receiver root is driven inside the pose pass by
`BANNON_PAIR`'s `poseGrabbed` wrapper, NOT here — this tick never moves a
body. Guarded; if the brick is absent or not yet armed, this is a no-op.

```diff
@@ -549,5 +549,5 @@
   (function arm(n){
     if (typeof window.updateFighterModel === 'function' && window.updateFighterModel.__k26 && !window.updateFighterModel.__animfix){
       window.K26_AUTO = (window.ANIMFIX === false) ? window.K26_AUTO : false;
       var o = window.updateFighterModel;
-      var w = function(f){ try { downLabel(f); } catch (e) {} var r = o.apply(this, arguments); try { step(f); groundLock(f); footIK(f); fixProps(f); } catch (e){ ST.lastErr = String((e && e.message) || e).slice(0, 160); } try { antiSink(f); } catch (e){} try { depop(f); } catch (e){ ST.lastErr = String((e && e.message) || e).slice(0, 160); } return r; };
+      var w = function(f){ try { downLabel(f); } catch (e) {} var r = o.apply(this, arguments); try { step(f); groundLock(f); footIK(f); fixProps(f); } catch (e){ ST.lastErr = String((e && e.message) || e).slice(0, 160); } try { antiSink(f); } catch (e){} try { depop(f); } catch (e){ ST.lastErr = String((e && e.message) || e).slice(0, 160); } try { if (window.BANNON_PAIR && BANNON_PAIR.tick) BANNON_PAIR.tick(f); } catch (e){} return r; };
```

## What we deliberately did NOT change (with line refs — verified, not assumed)

- `groundLock()` (lines 330–339): runs only when `A.cur.kind` is `idle` /
  `stance` / `loco` (walk hash). A pair-locked fighter never holds one of
  those kinds while locked (`want()` now yields `null`, so no `cur` binds).
  No change.
- `footIK()` (lines 369–372): same kind gate (`idle` / `stance` / `loco`).
  No change.
- `antiSink()` (lines 404–412): `FALLS` (line 400) already excludes `grabbed`
  and `deliver` — the receiver and the delivering attacker are never lifted
  by it. The attacker in state `'grab'` keeps `antiSink` on purpose: his
  feet stay on the mat through the move; only the receiver lifts (the track
  owns the receiver's height). No change.
- `depop()` (lines 294–328): clamps BONE quaternions only. The pair drive
  writes root position / facing, never bone quaternions, so it cannot fight
  the pair. Its hard cap for `grab` / `grabbed` (line 306) already covers the
  VIC clip pose. No change.
- `downLabel()` (lines 546–547): untouched — pin still connects via the down
  label after release. No change.
- `SKIP` regex (line 51) and the DEPOP skip list: `J_Opponent` / `J_Dock` /
  `J_anim_origin` / `J_Cam*` stay skipped in `bind()`. The pair system reads
  `J_Opponent` from the DECODED clips at extract time, never from the bound
  body. No change.
- `REACT_STATES` (`grab` / `grabbed` → `tie_up`, lines 141–142): untouched —
  the yield is done in `want()` / `mixRole()` / `tieUpOk()` instead, so
  unbound positions keep the old behaviour exactly.

## HTML patch — BANNON_v150.html AND BANNON_v150.src.html (separate, exact)

No change to `K26_COMBAT` or any other HTML code is needed. The pair brick
hooks the engine by wrapping `Fighter.prototype` methods (same arming pattern
as ANIMFIX/K26_COMBAT: retry until `Fighter` exists); it needs only to be
LOADED, after the ANIMFIX block, in document order — after `BANNON_EUPHORIA`
(~line 114130) so its `poseGrabbed` wrapper runs outermost/last and owns the
receiver root while a lock is held.

Both HTML files live at the repo root on the branch. Insertion point (same in
both): immediately after the final line of the file,

```
<!-- BANNON_ANIMFIX:END -->
```

verified as the last line of `BANNON_v150.html` (line 140424, 9,332,054 B;
tail bytes end `...</script>\n<!-- BANNON_ANIMFIX:END -->\n`). Append this
block (canonical brick `tools/retarget/bricks/BANNON_PAIR.js`, 34,539 B):

```
<!-- BANNON_PAIR:BEGIN (canonical: tools/retarget/bricks/BANNON_PAIR.js; inject: tools/retarget/inject_animfix.py) -->
<script>
<entire contents of tools/retarget/bricks/BANNON_PAIR.js, verbatim>
</script>
<!-- BANNON_PAIR:END -->
```

For `BANNON_v150.src.html` (8,307,755 B, repo root) the same rule applies:
append after its `BANNON_ANIMFIX:END` marker. The injector (below) verifies
the marker exists and fails loudly if it does not — do not append blindly if
the marker is absent.

## Injector — `inject_pair.py` (EXTRA staging deliverable, not a required file)

`inject_pair.py` in this staging dir does exactly the HTML step above for
both files: idempotent (replaces the block between the `BANNON_PAIR` markers
if present, else appends after `BANNON_ANIMFIX:END`), modelled on
`tools/retarget/inject_animfix.py`. The PREFERRED route is a one-line change
to that injector instead — add
`('BANNON_PAIR', 'tools/retarget/bricks/BANNON_PAIR.js')` to its `BRICKS`
list (after `BANNON_ANIMFIX`, so the order stays ROLEMAP → CORNER → ANIMFIX
→ PAIR) and re-run it. The coordinator may use either; `inject_pair.py`
exists so the HTML step is runnable on its own. It takes the brick path and
the repo root as arguments and prints what it injected.

## Verification (coordinator / lane D — not yet run, no live browser in this lane)

1. `node --check tools/retarget/bricks/BANNON_PAIR.js` — must pass.
2. `node -e "require('./tools/retarget/bricks/BANNON_PAIR.js').selfTest()"` —
   all 11 checks pass (verified in staging: `selfTest().ok === true`).
3. In the harness: a bound grapple (e.g. POWERBOMB / CHOKESLAM / VERTICAL_SUPLEX
   from `GRAPPLE_POSITIONS[].mocap`) must lock the pair at `startGrab`,
   snap the receiver to the dock at stage 1→2, carry the receiver through
   LIFT/DLV on the attacker's clip phase, release at the extended
   `releasePhase` (not the 0.5 default), and read the receiver `'down'` after
   the ragdoll settles so the ZONE pin connects. That is the PR #619
   still-failing list (grab / deliver / pin) as the acceptance test.
4. Kill switch: `window.BANNON_PAIR_OFF = true` before load installs nothing;
   `BANNON_PAIR.disable()` restores the originals. With the brick off, the
   four ANIMFIX guards are no-ops and the game behaves exactly as before.
