# ANIMFIX patch — wiring lane B (corner / apron / knocked-down)

**Base: the A-APPLIED `BANNON_ANIMFIX.js`, NOT the original branch file.**
Child A (role-map loader) already patched this file (v1.3.0 → v1.4.0, 8 hunks).
This patch applies **on top of A's patch** — coordinator order A → B → C.
Why: B touches the VERSION line (1.4.0 → 1.5.0) and lines adjacent to A's
insertions (B2 sits right after A's `roleList` block; B4–B6 edit `reactWant`,
which A already edited). Line numbers below are **A-applied numbers** (file =
678 lines after A). Verified by test-applying this patch onto the A-applied
file — see §Verification.

**How to apply:** Diff 1 is ONE patch file (all 8 hunks, in file order —
hunk numbers are by topic, not file order, so B9a precedes B8 in the file).
Extract the first ` ```diff ` block, save it as `b-diff1.patch`, and run
`git apply b-diff1.patch` from the repo root. Diff 2 is the second block
(`b-diff2.patch`, the injector). Do not split Diff 1 into per-hunk files:
`git apply` needs the `--- a/…` / `+++ b/…` header once at the top.
(The two patch files are also saved alongside this doc as `b-diff1.patch`
and `b-diff2.patch`, byte-identical to the blocks below.)

**Files this patch touches**
- `tools/retarget/bricks/BANNON_ANIMFIX.js` — Diff 1, hunks B1–B9b.
- `tools/retarget/inject_animfix.py` — Diff 2 (adds the CORNER brick).
- NEW file the coordinator stages alongside: `tools/retarget/bricks/BANNON_CORNER.js`
  (this lane's deliverable, v1.0.0). The injector Diff 2 references it; without
  the file present, injection fails — stage the brick first, then apply Diff 2.

**What it does**
| Hunk | File order | Change |
|---|---|---|
| B1 | line 36 | VERSION 1.4.0 → 1.5.0 |
| B2 | lines 162–166 | New wiring block after `STRIP_ROLES`: `REACT.knocked_down` (21 hashes, from BANNON_CORNER else literal), `REACT_STATES.down = 'knocked_down'`, new states `cornerLean`/`cornerSlump`/`apron`/`ringOut`/`ringIn`/`apronClimb` |
| B3 | line 180 | `reactWant` reset also clears `A.knockPhase` |
| B4 | line 183 | Pin-kickout override also fires for role `knocked_down` (same condition) |
| B5 | after 183 | Knock-down phase flip in `reactWant`: fall once → `lying_idle` loop, with stale-phase reset |
| B6 | line 186 | Face-match pick (`clipFace`/`lyingFaceUp`) extended to `knocked_down` |
| B7 | lines 197–203 | `want()` step-3: watchdog fallback to face-matched `lying_idle` for any unbound state (in-flight getup-finish rule preserved) |
| B9a | lines 294–299 | `step()`: call `BANNON_CORNER.cornerStep(f, dt)` before `drive()`/`apply()` (2K bodies) |
| B8 | lines 501–512 | `mixRole`: same kickout extension + same phase flip, read off the proxy clip `A.P` |
| B9b | lines 531–536 | `mixReact()`: same call for Mixamo bodies (`step()` early-returns for non-rig2k) |
| Diff 2 | injector | BRICKS = ROLEMAP, CORNER, ANIMFIX |

**Design notes**
- Every call into `BANNON_CORNER` is guarded (`window.BANNON_CORNER && …`) and
  wrapped in try/catch. If the brick is missing or throws, behaviour degrades
  to v1.4 exactly (except `REACT_STATES.down = 'knocked_down'` — see below).
- `REACT_STATES.down = 'knocked_down'` is unconditional. Without the CORNER
  brick, `roleList('knocked_down')` still resolves: with the ROLEMAP brick it
  returns the full 21-clip list; without it, it returns `REACT.knocked_down`,
  which B2 fills from the literal (the 21 hashes in role-map.json order).
  The phase flip (B5) is what makes the fall end and the lie begin — without
  B5 the fall clip would play once (`knocked_down` is deliberately NOT in the
  loop set) and the body would go unowned until `getup`. B5 is load-bearing;
  B2 alone is not enough. Do not apply B2 without B5/B6.
- `pinnedDown` still maps to `lying_idle`, so the pin_kickout path is untouched
  except that B4/B8 let it fire from a `knocked_down` pick too (same condition:
  prevSt=pinnedDown, st=down, stateTime<1.4).
- `cornerLean`/`cornerSlump`/`apron`/`ringOut`/`ringIn`/`apronClimb` are new
  engine states: `cornerLean`/`cornerSlump` are SET by `BANNON_CORNER.cornerStep`
  (called from B9a/B9b); `apron`/`ringOut`/`ringIn` are the engine's own
  transition states (set by `_startTrans`); `apronClimb` is a binding for any
  future caller — nothing sets it today, and the live FLOOR→APRON climb plays
  through `apron` (bound to `turnbuckle_climb`) while `cornerStep` only flags
  `f._corner.apronClimb = true`. Renaming `f.state` mid-transition would freeze
  the climb (`poseApronTransition` only advances while `state === 'apron'`).
- The watchdog (B7) never fires for a bound state (the reaction branch runs
  first), never fires for ragdoll / clip-driven / engine-owned procedural states
  (`BANNON_CORNER.watchdogWant` refuses those), and preserves the in-flight
  getup-finish rule (duplicated 4-line block, documented in the hunk).
- Mixamo: `mixRole` flip (B8) has no face-match — the proxy plays the
  first-loaded `knocked_down` clip, then first-loaded `lying_idle`, exactly like
  today's Mixamo `lying_idle` (logged in GAPS.md).
- No line owned by A is touched except the VERSION line (A's collision note
  explicitly allows the version bump) and the three `REACT[role]` read sites are
  untouched (they already call `roleList(role)`, which now sees the new roles).

## Diff 1 — BANNON_ANIMFIX.js (hunks B1, B2, B3, B4+B5+B6, B7, B9a, B8, B9b)

```diff
--- a/tools/retarget/bricks/BANNON_ANIMFIX.js
+++ b/tools/retarget/bricks/BANNON_ANIMFIX.js
@@ -32,8 +32,8 @@
    Non-2K bodies are untouched by v1.0.0 (their Mixamo retarget set is a separate handoff item). */
 (function(){
   'use strict';
   if (window.BANNON_ANIMFIX) return;
-  var VERSION = '1.4.0';
+  var VERSION = '1.5.0';
   var CFG = {
     idle:  ['A55F81B6E80E4928'],
     stance:'17926A6CD2694320',
@@ -162,5 +162,28 @@
   var REACT_STATES = { hurt: 'hurt', flinch: 'hurt', stumble: 'stumble', stagger: 'stumble', stun: 'groggy_idle', grab: 'tie_up', grabbed: 'tie_up',
                        ropegrab: 'rope_lean', ropelean: 'rope_lean', pinCover: 'pin_cover', pinnedDown: 'lying_idle', down: 'lying_idle',
                        climb: 'turnbuckle_climb', ropeclimb: 'turnbuckle_climb', turnbuckleClimb: 'turnbuckle_climb' };
   var STRIP_ROLES = { turnbuckle_climb: 1, rope_rebound: 1 };
+  // ── v1.5 BANNON_CORNER (wiring lane B): knocked-down, corner lean/slump, apron climb ──
+  // The new states live in REACT_STATES (same map, no second map) so reactWant/mixRole
+  // pick them up with no other change. Corner detection + the pad pin + the apron-climb
+  // marker all live in BANNON_CORNER.js (brick: tools/retarget/bricks/BANNON_CORNER.js);
+  // ANIMFIX only calls into it, guarded, so a missing brick degrades to v1.4 behaviour.
+  // REACT.knocked_down is filled from BANNON_CORNER (which prefers BANNON_ROLEMAP's full
+  // 21-clip list, else its baked copy of role-map.json); the literal is the last resort
+  // for a build with neither brick — the 21 hashes in role-map.json order.
+  if (!REACT.knocked_down){
+    var _kd = [];
+    try { if (window.BANNON_CORNER && BANNON_CORNER.list) _kd = BANNON_CORNER.list('knocked_down') || []; } catch (e) {}
+    REACT.knocked_down = _kd.length ? _kd.slice() : ["96ACFA759C1D5ABE", "C7B67386E67483DD", "647756B4882BC119", "F3A9FCDC4AC3CE1F", "9DCFC4A9605B0E6A", "D4481B64750C4213", "9DCFC2A9605B0B04", "D4481A64750C4060", "9C3C503F76619900", "758F6D1793276FAC", "D4481D64750C4579", "9C3C533F76619E19", "F3A9FBDC4AC3CC6C", "A55F83B6E80E4C8E", "D4482064750C4A92", "B947945C368EBBE9", "A55F82B6E80E4ADB", "A22C069C7614E996", "A22C059C7614E7E3", "9DCFC3A9605B0CB7", "B947935C368EBA36"];
+  }
+  // 'down' now plays the FALL first (knocked_down, once, face-matched), then the phase
+  // flip in reactWant/mixRole moves it to lying_idle (loop) until getup. 'pinnedDown'
+  // still maps to lying_idle, so the pin_kickout override path is untouched.
+  REACT_STATES.down = 'knocked_down';
+  if (!REACT_STATES.cornerLean) REACT_STATES.cornerLean = 'rope_lean';
+  if (!REACT_STATES.cornerSlump) REACT_STATES.cornerSlump = 'groggy_idle';
+  if (!REACT_STATES.apron) REACT_STATES.apron = 'turnbuckle_climb';
+  if (!REACT_STATES.ringOut) REACT_STATES.ringOut = 'turnbuckle_climb';
+  if (!REACT_STATES.ringIn) REACT_STATES.ringIn = 'turnbuckle_climb';
+  if (!REACT_STATES.apronClimb) REACT_STATES.apronClimb = 'turnbuckle_climb';
   var RST = { binds: {}, skippedClip: 0 };
@@ -177,6 +177,6 @@
   function reactWant(f, st){
     var A = f._afx, role = REACT_STATES[st]; if (!role) return null;
     if (STRIP_ROLES[role] && window.ANIMFIX_R4 === false) return null;
-    if (A.reactSt !== st){ A.reactSt = st; A.reactHash = null; A.reactFrom = null; }
+    if (A.reactSt !== st){ A.reactSt = st; A.reactHash = null; A.reactFrom = null; A.knockPhase = null; }
     if (role === 'tie_up' && !tieUpOk(f)) return null;
     if (role === 'hurt'){ if (!A.reactFrom) A.reactFrom = hitFrom(f); role = 'hurt_' + A.reactFrom; }
@@ -183,6 +183,16 @@
-    if (role === 'lying_idle' && A.prevSt === 'pinnedDown' && st === 'down' && (f.stateTime || 0) < 1.4) role = 'pin_kickout';
+    if ((role === 'lying_idle' || role === 'knocked_down') && A.prevSt === 'pinnedDown' && st === 'down' && (f.stateTime || 0) < 1.4) role = 'pin_kickout';
+    // v1.5 KNOCK-DOWN PHASE (lane B): role 'knocked_down' plays the fall ONCE; when the
+    // fall clip has ~finished (t >= dur - 0.06) the phase flips to lying_idle (loop) and
+    // the cached hash is cleared so a fresh lying_idle clip is picked. If the body leaves
+    // 'down' and comes back, the phase resets — a fresh knockdown falls again, it does not
+    // skip straight to lying on a stale lying_idle clip.
+    if (role === 'knocked_down'){
+      if (A.knockPhase === 'lie' && !(A.cur && A.cur.kind === 'react:lying_idle')){ A.knockPhase = null; A.reactHash = null; }
+      if (A.knockPhase === 'lie') role = 'lying_idle';
+      else if (A.cur && A.cur.kind === 'react:knocked_down' && A.cur.t >= (A.cur.dur || 0) - 0.06){ A.knockPhase = 'lie'; role = 'lying_idle'; A.reactHash = null; }
+    }
     var h = A.reactHash; if (!h || !cache[h]){
       var list = roleList(role); h = null;
-      if (role === 'lying_idle'){ var up = lyingFaceUp(f); for (var i = 0; i < list.length && up != null; i++){ if (cache[list[i]] && clipFace(f, list[i]) === up){ h = list[i]; break; } } }
+      if (role === 'lying_idle' || role === 'knocked_down'){ var up = lyingFaceUp(f); for (var i = 0; i < list.length && up != null; i++){ if (cache[list[i]] && clipFace(f, list[i]) === up){ h = list[i]; break; } } }
       if (!h) h = firstLoaded(list); if (!h || !cache[h]) return null; A.reactHash = h; RST.binds[role] = (RST.binds[role] || 0) + 1; }
     var loop = (role === 'groggy_idle' || role === 'lying_idle' || role === 'tie_up' || role === 'pin_cover' || role === 'rope_lean');
@@ -197,7 +197,21 @@
     if (!f.ragdoll && window.ANIMFIX_REACT !== false && REACT_STATES[st]){ if (clipDriven(f)){ RST.skippedClip++; return null; } return reactWant(f, st); }
-    if (f.ragdoll || !OWN[st]) return null;
+    if (f.ragdoll) return null;
+    if (!OWN[st]){
+      // An in-flight getup rise finishes first (same rule as the idle branch below: the
+      // engine may stand him up before the 2K26 rise is finished) — then the watchdog.
+      var C0 = A.cur; if (C0 && C0.kind === 'getup' && !C0.out && st !== 'getup' && C0.win && C0.t < C0.win[1] - 0.02 && spd < CFG.walkMin){
+        if (C0.lock){ C0.lock = null; C0.loop = false; C0.rate = Math.max(1, (C0.win[1] - C0.t) / 0.45); C0.endAt = C0.win[1]; }
+        return { hash: C0.hash, kind: 'getup', loop: false, rate: C0.rate }; }
+      // v1.5 WATCHDOG (lane B): any state with no clip bound falls back to a face-matched
+      // lying_idle loop — never bind pose, never T-pose. The watchdog itself refuses
+      // ragdolls, clip-driven bodies, and engine-owned procedural states (BANNON_CORNER.js).
+      var CW = null;
+      try { if (window.BANNON_CORNER && BANNON_CORNER.watchdogWant) CW = BANNON_CORNER.watchdogWant(f, st, { roleList: roleList, clipFace: clipFace, lyingFaceUp: lyingFaceUp, cache: cache, load: load, firstLoaded: firstLoaded, clipDriven: clipDriven }); } catch (e) {}
+      if (CW) return CW;
+      return null;
+    }
     // the engine may stand him up before the 2K26 rise is finished (player watchdog ~1.1-1.3 s): finish the rise
     // quickly instead of cutting it mid-way, as long as he is still calm (any action hands off at once)
     var C = A.cur; if (C && C.kind === 'getup' && !C.out && st !== 'getup' && C.win && C.t < C.win[1] - 0.02 && spd < CFG.walkMin){
       if (C.lock){ C.lock = null; C.loop = false; C.rate = Math.max(1, (C.win[1] - C.t) / 0.45); C.endAt = C.win[1]; }
       return { hash: C.hash, kind: 'getup', loop: false, rate: C.rate }; }
@@ -294,6 +294,10 @@
   function step(f){
     if (!on() || !f || !f.model || !f.model.userData.rig2k) { if (f && f._afx && (f._afx.cur || f._afx.prev)){ f._afx.cur = null; f._afx.prev = null; } return; }
     var now = performance.now(), lt = _last.get(f); _last.set(f, now); var dt = lt ? Math.min(0.1, Math.max(0, (now - lt) / 1000)) : 0;
     if (f._k26 && !f._k26.__afx){ f._k26.out = true; }       // the old auto layer's looping chop is retired
-    if (f._afx) f._afx.dtLast = dt || f._afx.dtLast; if (drive(f, dt)) apply(f); else if (f._afx) f._afx.yawOff = 0;
+    if (f._afx) f._afx.dtLast = dt || f._afx.dtLast;
+    // v1.5 CORNER (lane B, 2K bodies): detect corner lean/slump, pin the root to the corner
+    // pad, and mark live FLOOR→APRON climbs — before drive()/apply() read f.x/f.z.
+    try { if (window.BANNON_CORNER && BANNON_CORNER.cornerStep) BANNON_CORNER.cornerStep(f, dt); } catch (e) { ST.lastErr = 'corner:' + String((e && e.message) || e).slice(0, 120); }
+    if (drive(f, dt)) apply(f); else if (f._afx) f._afx.yawOff = 0;
     ST.frames++;
@@ -501,12 +501,15 @@
   function mixRole(f, st, A){
     var role = REACT_STATES[st]; if (!role) return null;
     if (role === 'tie_up' && !tieUpOk(f)) return null;
     if (A.reactSt !== st){ A.reactSt = st; A.reactHash = null; A.reactFrom = null; }
     if (role === 'hurt'){ if (!A.reactFrom){ var o = f.opponent && f.opponent(), fy = f.facing || 0;
         if (!o) A.reactFrom = 'front'; else { var dx = o.x - f.x, dz = o.z - f.z, L = Math.hypot(dx, dz) || 1; dx /= L; dz /= L;
           var fw = dx * Math.cos(fy) - dz * Math.sin(fy), lf = dx * Math.sin(fy) + dz * Math.cos(fy);
           A.reactFrom = Math.abs(fw) >= Math.abs(lf) ? (fw >= 0 ? 'front' : 'back') : (lf > 0 ? 'left' : 'right'); } }
       role = 'hurt_' + A.reactFrom; }
-    if (role === 'lying_idle' && A.prevSt === 'pinnedDown' && st === 'down' && (f.stateTime || 0) < 1.4) role = 'pin_kickout';
+    if ((role === 'lying_idle' || role === 'knocked_down') && A.prevSt === 'pinnedDown' && st === 'down' && (f.stateTime || 0) < 1.4) role = 'pin_kickout';
+    // v1.5 KNOCK-DOWN PHASE, Mixamo half (lane B): same flip as reactWant, read off the
+    // proxy clip A.P (no face-match on the proxy — same as today's Mixamo lying_idle).
+    if (role === 'knocked_down' && A.P && A.P.role === 'knocked_down' && A.P.t >= (A.P.dur || 0) - 0.06) role = 'lying_idle';
     return role;
   }
@@ -531,6 +531,9 @@
   function mixReact(f){
     if (window.ANIMFIX_REACT === false || window.ANIMFIX_MIXREACT === false || window.ANIMFIX_R4 === false || !on() || !f || !f.model || !f.J) return;
     var m = f.model; if (m.userData.rig2k || !m.userData.mapped) return;
     var A = f._mx || (f._mx = { P: null, w: 0, t: performance.now() }), now = performance.now(), dt = Math.min(0.1, Math.max(0, (now - A.t) / 1000)); A.t = now;
+    // v1.5 CORNER (lane B, Mixamo bodies): same cornerStep as step() runs for 2K bodies
+    // (step() early-returns for non-rig2k, so this is the Mixamo half of the same call).
+    try { if (window.BANNON_CORNER && BANNON_CORNER.cornerStep) BANNON_CORNER.cornerStep(f, dt); } catch (e) { MIXR.err = 'corner:' + String(e && e.message || e).slice(0, 120); }
     if (A.lastSt !== f.state){ A.prevSt = A.lastSt; A.lastSt = f.state; }
     var other = f._clipDriveAt && f._clipDriveAt !== A.stamp && (now - f._clipDriveAt) < 150;
```

Note on the `loop` line (hunk B4+B5+B6): it is deliberately UNCHANGED —
`knocked_down` must NOT loop (the fall plays once; the flip moves it to the
looping `lying_idle`). If role flipped to `lying_idle` above, the loop is true
via `lying_idle`.

## Diff 2 — injector: add the CORNER brick between ROLEMAP and ANIMFIX

Base: A's Diff-2 result (`tools/retarget/inject_animfix.py`, 39 lines after A).
Stage `tools/retarget/bricks/BANNON_CORNER.js` first — the injector reads it.

```diff
--- a/tools/retarget/inject_animfix.py
+++ b/tools/retarget/inject_animfix.py
@@ -5,6 +5,8 @@
 same additive blocks. Order matters: BANNON_ROLEMAP first (the full role map, baked in),
-then BANNON_ANIMFIX (reads window.BANNON_ROLEMAP lazily; falls back to its REACT top-3
-without it). Wiring lane A added the ROLEMAP brick; the ANIMFIX block bytes are unchanged.
+then BANNON_CORNER (corner lean/slump + apron climb + knocked-down chain + lying_idle
+watchdog; reads window.BANNON_ROLEMAP lazily), then BANNON_ANIMFIX (reads window.BANNON_ROLEMAP
+lazily; falls back to its REACT top-3 without it; calls window.BANNON_CORNER lazily, guarded).
+Wiring lane A added the ROLEMAP brick; wiring lane B added the CORNER brick.
 Placement: a brick whose markers are missing is inserted immediately BEFORE the next brick
 in BRICKS order (so ROLEMAP lands before ANIMFIX), or appended at the end if no later brick
 block exists yet. Re-running is a no-op (marker replacement with identical bytes).
@@ -14,4 +14,5 @@
 BRICKS = [
     ('BANNON_ROLEMAP', 'tools/retarget/bricks/BANNON_ROLEMAP.js'),
+    ('BANNON_CORNER', 'tools/retarget/bricks/BANNON_CORNER.js'),
     ('BANNON_ANIMFIX', 'tools/retarget/bricks/BANNON_ANIMFIX.js'),
 ]
```

## Apply instructions (coordinator)

1. On branch `wiring/role-map-load-451`, apply A's patch first, then this one:
   `git apply b-diff1.patch` then `git apply b-diff2.patch` from the repo root
   (extract the two ` ```diff ` blocks above, in order, into those files —
   or use the `b-diff1.patch` / `b-diff2.patch` files saved beside this doc).
2. Stage `tools/retarget/bricks/BANNON_CORNER.js` (this lane's deliverable) before
   running the injector, or the injector will fail reading the brick.
3. `node --check tools/retarget/bricks/BANNON_ANIMFIX.js`
   `node --check tools/retarget/bricks/BANNON_CORNER.js`
   `python3 tools/retarget/inject_animfix.py` (re-injects all three bricks, idempotent).
4. Proof lane (child D) must audition on screen: the knocked-down chain
   (`down` → fall → lie → getup → idle), the corner lean pin, the apron climb
   clip riding the `apron` transition, and `BANNON_CORNER.status()` watchdog
   firing counts. Facing convention (`Math.atan2(dx, dz)`) is unverified until
   the proof lane sees it on screen.

## Verification

- `git apply --check b-diff1.patch` → exit 0; `git apply b-diff1.patch` applies
  clean onto the A-applied file (678 → 735 lines; VERSION 1.5.0;
  `REACT_STATES.down = 'knocked_down'` at line 182; `cornerStep` ×3,
  `knockPhase` ×4, `watchdogWant` ×1 in the patched file).
- `git apply --check b-diff2.patch` → exit 0; `git apply b-diff2.patch` applies
  clean onto the A-applied injector (39 → 42 lines; `BANNON_CORNER` in BRICKS).
- `node --check` on the patched ANIMFIX.js: OK. `python3 -c "import ast; ..."`
  on the patched injector: OK.
- NOTE on tooling: the system `patch` (GNU patch 2.7.6) REFUSES these hunks
  with "FAILED" on hunks whose last line is an addition after 3+ context lines
  mid-file (reproduced on trivial synthetic files, e.g. a 3-line context +
  trailing add) — while `git apply` accepts the identical hunks. The
  coordinator uses `git apply`; do not "fix" the hunks to satisfy GNU patch.
- `BANNON_CORNER.js` node smoke test: syntax OK; lean entry pins to the pad
  (2.818, 1.894) at defaults on the entry frame; lean holds pinned; slump entry
  → `down` at 3.5 s with `downTimer = 1`; opponent-leaves release to `idle`
  with a 1.5 s re-entry cooldown (no instant re-lean); FLOOR→APRON `apron`
  state is never renamed, only flagged (`apronClimb = true`, `apronClimbs = 1`).
  Watchdog: unbound `falling` → `react:lying_idle` loop clip; protected
  `attack` and ragdoll → `null`.
