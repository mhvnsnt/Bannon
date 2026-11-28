# ANIMFIX PATCH — wiring lane A (role-map load, AUDIT.md §6 P0-1)

Date: 2026-11-27. Branch: `wiring/role-map-load-451` (base `lane2/convert-role-map-451`
@ `e7bb31f9246b9a842e6f3ac83acf53a8ea339a8a`). Coordinator applies patches in order **A → B → C**.

## What this patch does

Makes `BANNON_ANIMFIX.js` consult the **full** role map (all 451 clips, 18 roles) instead of
only its hardcoded REACT top-3 (38 clips), while keeping every existing behaviour for the
already-bound clips:

- `reactWant()` (2K bodies), `want()`'s rope-rebound branch, and `mixReact()` (Mixamo bodies
  via the 2K proxy) all read their clip list through a new `roleList(role)` helper instead of
  reading `REACT` directly. With the new `BANNON_ROLEMAP.js` brick present, `roleList()`
  returns the full ordered list for the role (map order = priority order; the REACT top-3 are
  positions 0–2, so today's picks cannot change). Without that brick, it returns the hardcoded
  `REACT` list — today's behaviour exactly.
- `pickGetup()` gains a second pass over the full 38-clip `getup` role, **only when no CFG
  get-up face-matches** (today that case fell back to a face-WRONG CFG clip; a face-correct
  role clip now wins instead). When a CFG clip face-matches, the second pass never runs.
- `firstLoaded()` prefetches only the priority head (first 3) instead of the whole list —
  byte-identical behaviour for today's ≤3-entry lists, and it avoids a 51-fetch spike the
  first time a full `stumble`/`tie_up` list is consulted.
- `window.BANNON_ANIMFIX.stats()` gains `o.roleMap` (loaded?, source, format, roles, clips,
  live?) so the wiring can be inspected at runtime.
- `VERSION` 1.3.0 → 1.4.0. **Children B/C: bump the version again on your own changes; do not
  re-bump or revert this one.**

## What this patch does NOT do (other lanes / follow-ups)

- It does **not** change which clip bank loads. `BANNON_K26.load()` still fetches the decoded
  bank (`assets/moves/2k26/clips-animit/<HASH>.json`); the retargeted bank
  (`clips-animit-retargeted/`, universal + mixamo) is not on the runtime load path yet and a
  retargeted file would fail `K26.load` validation (`c.bones` missing). The bank switch is a
  named follow-up, not part of this patch — see `ROLE-LOAD-VERIFICATION.md` §5.
- It does **not** bind `knocked_down`, corner lean/slump, or apron climb (child B), and it does
  **not** touch the pair system / grapple completion (child C).
- It does **not** change `REACT`, `REACT_STATES`, `CFG`, `STRIP_ROLES`, `LOOP_ROLES`, or the
  `want()` idle/locomotion fallbacks. The `REACT` literal is untouched (verified identical).
- The one deliberate exclusion is preserved: `turnbuckle_climb[2]` (`A55F84B6E80E4E41`, ends on
  the mat — a fall off the buckle) is filtered out of `roleList()` even when the full map is
  present. It is still listed in `role_load_binding.json` with `bound: false`.

## Base file (verified)

`tools/retarget/bricks/BANNON_ANIMFIX.js` on the branch, **identical to main**: 65,365 B,
git blob `ddbf344fe8d1650f9fd7e684e1a3db7d736c7115`, 650 lines, v1.3.0. The diff below is
against that exact file. Apply from the repo root:

```
git apply <this patch>        # or: patch -p1 < this patch
node --check tools/retarget/bricks/BANNON_ANIMFIX.js
```

**Collision note for children B/C:** this patch owns the lines `roleList` / `ROLEMAP_EXCLUDED` /
`roleMapStatus` (new block after the `REACT` literal), the `firstLoaded` loop bound, the three
`REACT[role]` / `REACT.rope_rebound` read sites (lines 162, 172, 513 in the original), the
`pickGetup` tail, the `VERSION` line, and the `o.react = RST;` stats fragment. If your patch
touches any of those same lines, rebase it onto the A-applied file rather than the original.

## Hunk map (8 hunks)

| # | Hunk | Change |
|---|------|--------|
| 1 | `@@ -33,7` | `VERSION` 1.3.0 → 1.4.0 |
| 2 | `@@ -138,6` | New `ROLEMAP_EXCLUDED` + `roleList(role)` + `roleMapStatus()` block after the `REACT` literal |
| 3 | `@@ -150,7` | `firstLoaded`: eager prefetch capped to first 3 entries |
| 4 | `@@ -159,7` | `reactWant`: `REACT[role]` → `roleList(role)` |
| 5 | `@@ -169,7` | `want()` rebound branch: `REACT.rope_rebound` → `roleList('rope_rebound')` |
| 6 | `@@ -208,6` | `pickGetup`: second pass over full `getup` role when no CFG get-up face-matches |
| 7 | `@@ -510,7` | `mixReact`: `REACT[role]` → `roleList(role)` |
| 8 | `@@ -644,7` | `stats()`: `o.roleMap = roleMapStatus();` |

## Diff 1 — `tools/retarget/bricks/BANNON_ANIMFIX.js` (8 hunks, apply first)

```diff
--- a/tools/retarget/bricks/BANNON_ANIMFIX.js
+++ b/tools/retarget/bricks/BANNON_ANIMFIX.js
@@ -33,7 +33,7 @@
 (function(){
   'use strict';
   if (window.BANNON_ANIMFIX) return;
-  var VERSION = '1.3.0';
+  var VERSION = '1.4.0';
   var CFG = {
     idle:  ['A55F81B6E80E4928'],
     stance:'17926A6CD2694320',
@@ -138,6 +138,27 @@
     // v1.3: climb + rope rebound, played with their ROOT MOTION STRIPPED (the engine owns the zone height / travel).
     // A55F84B6E80E4E41 (mapped as climb, but it ends on the mat: a fall off the buckle) is left out.
     "turnbuckle_climb": ["05F322BC0C44AB8F", "05F328BC0C44B5C1"], "rope_rebound": ["05F31FBC0C44A676", "9DE443A9606C8F41", "E3BE16166BBB500C"]};
+  // ── v1.4 ROLE-MAP LOAD (wiring lane A): the FULL role map, not just the top-3 ─────────────────────────
+  // Canonical data lives in tools/retarget/bricks/BANNON_ROLEMAP.js (window.BANNON_ROLEMAP), baked in from
+  // assets/moves/2k26/role-map.json (bannon-role-map/1, 451 clips, 18 roles) with a best-effort fetch refresh.
+  // roleList(role) is the ONLY way REACT lists are read below: with the ROLEMAP brick present it returns the
+  // full ordered list for the role (map order = priority order; the REACT top-3 are positions 0-2, so today's
+  // picks cannot change); without it, it returns the hardcoded REACT list, i.e. today's behaviour exactly.
+  // One deliberate exclusion is preserved: turnbuckle_climb[2] A55F84B6E80E4E41 ends on the mat (a fall off
+  // the buckle, hips 1.227 -> 0.166), so it is never bound even when the full map is present.
+  var ROLEMAP_EXCLUDED = { 'A55F84B6E80E4E41': 'turnbuckle_climb: ends on the mat (fall off the buckle)' };
+  function roleList(role){
+    var R = (typeof window !== 'undefined' && window.BANNON_ROLEMAP && window.BANNON_ROLEMAP.roles) || null;
+    var list = (R && R[role]) || REACT[role] || [];
+    if (R && R[role]) list = list.filter(function(h){ return !ROLEMAP_EXCLUDED[h]; });
+    return list;
+  }
+  function roleMapStatus(){
+    var R = (typeof window !== 'undefined' && window.BANNON_ROLEMAP) || null;
+    if (!R) return { loaded: false, source: 'REACT top-3 fallback (no BANNON_ROLEMAP brick)', roles: 13, clips: 38 };
+    var st = (R.status && R.status()) || {};
+    return { loaded: true, source: st.source || 'BANNON_ROLEMAP brick', format: st.format, roles: st.roles, clips: st.clips, live: !!st.live };
+  }
   var REACT_STATES = { hurt: 'hurt', flinch: 'hurt', stumble: 'stumble', stagger: 'stumble', stun: 'groggy_idle', grab: 'tie_up', grabbed: 'tie_up',
                        ropegrab: 'rope_lean', ropelean: 'rope_lean', pinCover: 'pin_cover', pinnedDown: 'lying_idle', down: 'lying_idle',
                        climb: 'turnbuckle_climb', ropeclimb: 'turnbuckle_climb', turnbuckleClimb: 'turnbuckle_climb' };
@@ -150,7 +171,9 @@
       var dx = o.x - f.x, dz = o.z - f.z, L = Math.hypot(dx, dz) || 1; dx /= L; dz /= L; var fwd = dx * fw[0] + dz * fw[1], left = dx * fw[1] - dz * fw[0];
       // body +x (left) = (fw.z, -fw.x) in world xz
       return Math.abs(fwd) >= Math.abs(left) ? (fwd >= 0 ? 'front' : 'back') : (left > 0 ? 'left' : 'right'); } catch (e) { return 'front'; } }
-  function firstLoaded(list){ for (var i = 0; i < list.length; i++){ if (cache[list[i]]) return list[i]; } if (list[0]) load(list[0]).catch(function(){}); for (var j = 1; j < list.length; j++) load(list[j]).catch(function(){}); return list[0] || null; }
+  // v1.4: with full role lists (up to 51) only the priority head (today's top-3 window) is prefetched
+  // eagerly; the rest load on demand. For today's <=3-entry REACT lists this is byte-identical behaviour.
+  function firstLoaded(list){ for (var i = 0; i < list.length; i++){ if (cache[list[i]]) return list[i]; } if (list[0]) load(list[0]).catch(function(){}); for (var j = 1; j < Math.min(3, list.length); j++) load(list[j]).catch(function(){}); return list[0] || null; }
   function reactWant(f, st){
     var A = f._afx, role = REACT_STATES[st]; if (!role) return null;
     if (STRIP_ROLES[role] && window.ANIMFIX_R4 === false) return null;
@@ -159,7 +182,7 @@
     if (role === 'hurt'){ if (!A.reactFrom) A.reactFrom = hitFrom(f); role = 'hurt_' + A.reactFrom; }
     if (role === 'lying_idle' && A.prevSt === 'pinnedDown' && st === 'down' && (f.stateTime || 0) < 1.4) role = 'pin_kickout';
     var h = A.reactHash; if (!h || !cache[h]){
-      var list = REACT[role] || []; h = null;
+      var list = roleList(role); h = null;
       if (role === 'lying_idle'){ var up = lyingFaceUp(f); for (var i = 0; i < list.length && up != null; i++){ if (cache[list[i]] && clipFace(f, list[i]) === up){ h = list[i]; break; } } }
       if (!h) h = firstLoaded(list); if (!h || !cache[h]) return null; A.reactHash = h; RST.binds[role] = (RST.binds[role] || 0) + 1; }
     var loop = (role === 'groggy_idle' || role === 'lying_idle' || role === 'tie_up' || role === 'pin_cover' || role === 'rope_lean');
@@ -169,7 +192,7 @@
     var st = f.state, A = f._afx, spd = groundSpeed(f, dt);
     if (A.lastSt !== st){ A.prevSt = A.lastSt; A.lastSt = st; }
     if (!f.ragdoll && window.ANIMFIX_REACT !== false && window.ANIMFIX_R4 !== false && (f.reboundT > 0 || (A.cur && A.cur.kind === 'react:rope_rebound' && !A.cur.out && A.cur.t < A.cur.dur - 0.05)) && (st === 'run' || st === 'walk' || st === 'idle')){
-      if (clipDriven(f)){ RST.skippedClip++; return null; } var Lr = REACT.rope_rebound, hr = (A.cur && A.cur.kind === 'react:rope_rebound') ? A.cur.hash : firstLoaded(Lr);
+      if (clipDriven(f)){ RST.skippedClip++; return null; } var Lr = roleList('rope_rebound'), hr = (A.cur && A.cur.kind === 'react:rope_rebound') ? A.cur.hash : firstLoaded(Lr);
       if (hr && cache[hr]){ if (!(A.cur && A.cur.kind === 'react:rope_rebound')) RST.binds.rope_rebound = (RST.binds.rope_rebound || 0) + 1; return { hash: hr, kind: 'react:rope_rebound', loop: false, rate: 1.4, fade: 0.1, strip: true }; } }
     if (!f.ragdoll && window.ANIMFIX_REACT !== false && REACT_STATES[st]){ if (clipDriven(f)){ RST.skippedClip++; return null; } return reactWant(f, st); }
     if (f.ragdoll || !OWN[st]) return null;
@@ -208,6 +231,11 @@
     var P = mk(f, h, { instant: true, loop: false }); sample(P, 1); var n = bodyNormal(m); if (!n) return null; U[h] = (n[1] * U.__sign) > 0; return U[h]; }
   function pickGetup(f, up){ var best = null, any = null, bestL = 1e9;
     for (var i = 0; i < CFG.getup.length; i++){ var h = CFG.getup[i]; if (!cache[h]) { load(h).catch(function(){}); continue; } if (!any) any = h; var fc = clipFace(f, h); if (fc === up){ var Pw = mk(f, h, { instant: true, loop: false }), wl = riseWindow(Pw); wl = wl[1] - wl[0]; if (!best || wl < bestL){ best = h; bestL = wl; } } }
+    // v1.4 second pass: only when NO CFG get-up face-matches — the full getup role (38 clips) as
+    // face-match fallbacks, shortest rise window wins. Today this case fell back to `any` (a face-WRONG
+    // CFG clip); a face-correct role clip now wins instead. When a CFG clip face-matches, this pass
+    // never runs, so today's get-up pick cannot change.
+    if (!best){ var full = roleList('getup'); for (var j = 0; j < full.length; j++){ var h2 = full[j]; if (CFG.getup.indexOf(h2) >= 0 || !cache[h2]) { if (!cache[h2]) load(h2).catch(function(){}); continue; } var fc2 = clipFace(f, h2); if (fc2 === up){ var Pw2 = mk(f, h2, { instant: true, loop: false }), wl2 = riseWindow(Pw2); wl2 = wl2[1] - wl2[0]; if (!best || wl2 < bestL){ best = h2; bestL = wl2; } } } }
     ST.lastGetup = { up: up, pick: best || any }; return best || any; }
   function drive(f, dt){
     var A = f._afx || (f._afx = { cur: null, prev: null });
@@ -510,7 +538,7 @@
     if (other && REACT_STATES[f.state]) MIXR.skippedClip++;
     var X = role ? mixProxy() : MIXR.proxy;
     if (role && X){
-      var list = REACT[role] || [], h = (A.P && A.P.role === role) ? A.P.hash : firstLoaded(list);
+      var list = roleList(role), h = (A.P && A.P.role === role) ? A.P.hash : firstLoaded(list);
       if (h && cache[h] && (!A.P || A.P.hash !== h)){
         A.P = { hash: h, role: role, clip: cache[h], tracks: bind(X.model, cache[h]), t: 0, loop: !!LOOP_ROLES[role], strip: !!STRIP_ROLES[role], rate: f.state === 'flinch' ? 1.3 : 1 };
         A.P.dur = cache[h].frames / (cache[h].fps || 60); MIXR.binds[role] = (MIXR.binds[role] || 0) + 1; }
@@ -644,7 +672,7 @@
     var bb = vbox(gp); var fy = (g('RING') && g('RING').floorY != null ? g('RING').floorY : 0);
     var mat = (Math.abs(gp.position.x) < 3.5 && Math.abs(gp.position.z) < 3.5) ? fy : fy - 0.83; gp.position.y += (mat + 0.02) - bb.min.y;
     gp.updateMatrixWorld(true); pr.__flatH = +(vbox(gp).getSize(new THREE.Vector3()).y).toFixed(3); ST.propFlatH = pr.__flatH; }
-  window.BANNON_ANIMFIX = { version: VERSION, config: CFG, depop: DEPOP, ground: GROUND, stats: function(){ var o = JSON.parse(JSON.stringify(ST)); o.depopClamped = DEPOP.clamped; o.fikLocks = FIK.locks; o.react = RST; o.sinkLifted = SINK.lifted; o.sinkMaxLift = SINK.maxLift; o.rebase = { clips: REBASE.rebased, applied: REBASE.applied }; o.mixReact = { url: MIXR.url, ready: !!MIXR.proxy, err: MIXR.err, frames: MIXR.frames, binds: MIXR.binds, skippedClip: MIXR.skippedClip, cur: MIXR.cur || null }; o.depopChainHits = DEPOP.chainHits; o.downRelabeled = DOWNL.relabeled; o.depopDtClamped = DEPOP.dtClamped; o.fikSolves = FIK.solves; o.groundApplied = GROUND.applied; return o; },
+  window.BANNON_ANIMFIX = { version: VERSION, config: CFG, depop: DEPOP, ground: GROUND, stats: function(){ var o = JSON.parse(JSON.stringify(ST)); o.depopClamped = DEPOP.clamped; o.fikLocks = FIK.locks; o.react = RST; o.roleMap = roleMapStatus(); o.sinkLifted = SINK.lifted; o.sinkMaxLift = SINK.maxLift; o.rebase = { clips: REBASE.rebased, applied: REBASE.applied }; o.mixReact = { url: MIXR.url, ready: !!MIXR.proxy, err: MIXR.err, frames: MIXR.frames, binds: MIXR.binds, skippedClip: MIXR.skippedClip, cur: MIXR.cur || null }; o.depopChainHits = DEPOP.chainHits; o.downRelabeled = DOWNL.relabeled; o.depopDtClamped = DEPOP.dtClamped; o.fikSolves = FIK.solves; o.groundApplied = GROUND.applied; return o; },
     mode: function(f){ return f && f._afx && f._afx.cur ? { kind: f._afx.cur.kind, hash: f._afx.cur.hash, t: f._afx.cur.t, w: f._afx.cur.w, rate: f._afx.cur.rate, prev: f._afx.prev ? f._afx.prev.hash : null } : null; } };
   try { console.log('%c[BANNON_ANIMFIX] v' + VERSION + ' live — 2K26 idle/loco/get-up on 2K bodies, clip crossfade, G=grab only (Shift+G gear)', 'color:#7CFC00'); } catch (e) {}
 })();
```

## Diff 2 — companion: `tools/retarget/inject_animfix.py` (1 hunk, apply with Diff 1)

This is **not** an ANIMFIX.js change — it is how the new `BANNON_ROLEMAP.js` brick reaches the
playable build. The injector now handles both bricks, in order ROLEMAP then ANIMFIX, into BOTH
`BANNON_v150.html` and `BANNON_v150.src.html` (identical bytes in each; the two HTML files are
never rebuilt from each other). A brick whose markers are missing is inserted immediately
**before** the next brick's block if one exists, else appended at the end; re-running is a
no-op. The ANIMFIX block bytes the injector produces are unchanged (same BEGIN/END markers,
same `<script>` wrapping).

Base file: `tools/retarget/inject_animfix.py`, 1,067 B, git blob
`676de467f3712276c3c1eb4e40dc0351f027f36f`. Apply from the repo root, then run:

```
python3 tools/retarget/inject_animfix.py
# expected output (ANIMFIX block size grows as lanes B/C land; ROLEMAP block is fixed):
# injected BANNON_ROLEMAP into BANNON_v150.html 24726 bytes
# injected BANNON_ANIMFIX into BANNON_v150.html 67527 bytes
# injected BANNON_ROLEMAP into BANNON_v150.src.html 24726 bytes
# injected BANNON_ANIMFIX into BANNON_v150.src.html 67527 bytes
```

```diff
--- a/tools/retarget/inject_animfix.py
+++ b/tools/retarget/inject_animfix.py
@@ -1,18 +1,39 @@
 #!/usr/bin/env python3
-"""Inject tools/retarget/bricks/BANNON_ANIMFIX.js into BOTH live HTML files (identical bytes in each).
-Idempotent: the block between the BANNON_ANIMFIX markers is replaced; otherwise it is appended at the end.
-The two HTML files are never rebuilt from each other — each gets the same additive block."""
+"""Inject the ANIMFIX bricks into BOTH live HTML files (identical bytes in each).
+Idempotent: the block between each brick's BEGIN/END markers is replaced; otherwise it is
+appended at the end. The two HTML files are never rebuilt from each other — each gets the
+same additive blocks. Order matters: BANNON_ROLEMAP first (the full role map, baked in),
+then BANNON_ANIMFIX (reads window.BANNON_ROLEMAP lazily; falls back to its REACT top-3
+without it). Wiring lane A added the ROLEMAP brick; the ANIMFIX block bytes are unchanged.
+Placement: a brick whose markers are missing is inserted immediately BEFORE the next brick
+in BRICKS order (so ROLEMAP lands before ANIMFIX), or appended at the end if no later brick
+block exists yet. Re-running is a no-op (marker replacement with identical bytes).
+"""
 import pathlib, sys
 ROOT = pathlib.Path(__file__).resolve().parents[2]
-BRICK = (ROOT / 'tools/retarget/bricks/BANNON_ANIMFIX.js').read_text()
-BEGIN = '<!-- BANNON_ANIMFIX:BEGIN (canonical: tools/retarget/bricks/BANNON_ANIMFIX.js; inject: tools/retarget/inject_animfix.py) -->'
-END = '<!-- BANNON_ANIMFIX:END -->'
-block = BEGIN + '\n<script>\n' + BRICK.rstrip('\n') + '\n</script>\n' + END + '\n'
+BRICKS = [
+    ('BANNON_ROLEMAP', 'tools/retarget/bricks/BANNON_ROLEMAP.js'),
+    ('BANNON_ANIMFIX', 'tools/retarget/bricks/BANNON_ANIMFIX.js'),
+]
 for name in ('BANNON_v150.html', 'BANNON_v150.src.html'):
     p = ROOT / name; s = p.read_text()
-    if BEGIN in s and END in s:
-        a = s.index(BEGIN); b = s.index(END) + len(END) + 1
-        s = s[:a] + block + s[b:]
-    else:
-        s = s.rstrip('\n') + '\n\n' + block
-    p.write_text(s); print('injected', name, len(block), 'bytes')
+    for bi, (marker, rel) in enumerate(BRICKS):
+        brick = (ROOT / rel).read_text()
+        BEGIN = '<!-- ' + marker + ':BEGIN (canonical: ' + rel + '; inject: tools/retarget/inject_animfix.py) -->'
+        END = '<!-- ' + marker + ':END -->'
+        block = BEGIN + '\n<script>\n' + brick.rstrip('\n') + '\n</script>\n' + END + '\n'
+        if BEGIN in s and END in s:
+            a = s.index(BEGIN); b = s.index(END) + len(END) + 1
+            s = s[:a] + block + s[b:]
+        else:
+            # missing: insert before the next brick's block if it already exists, else append at end
+            placed = False
+            for marker2, rel2 in BRICKS[bi + 1:]:
+                BEGIN2 = '<!-- ' + marker2 + ':BEGIN (canonical: ' + rel2 + '; inject: tools/retarget/inject_animfix.py) -->'
+                if BEGIN2 in s:
+                    s = s[:s.index(BEGIN2)] + block + '\n' + s[s.index(BEGIN2):]
+                    placed = True; break
+            if not placed:
+                s = s.rstrip('\n') + '\n\n' + block
+        print('injected', marker, 'into', name, len(block), 'bytes')
+    p.write_text(s)
```

## How the wiring reaches the playable build (verified end-to-end)

1. Coordinator stages `BANNON_ROLEMAP.js` to `tools/retarget/bricks/` and applies Diff 1 +
   Diff 2 above to the branch.
2. Coordinator runs `python3 tools/retarget/inject_animfix.py`. The injector writes the
   ROLEMAP block **before** the ANIMFIX block in both `BANNON_v150.html` and
   `BANNON_v150.src.html`.
3. At runtime the ROLEMAP brick exposes the baked-in 451-clip map immediately (works offline
   and under `file://`), then best-effort fetches `assets/moves/2k26/role-map.json` and adopts
   it only if it validates. ANIMFIX reads `window.BANNON_ROLEMAP` lazily on every reaction.

This was proven on copies of the branch HTMLs (2026-11-27, lane-A test): after injection,
ROLEMAP precedes ANIMFIX in both files, both inlined blocks are byte-identical to their brick
files, and a second injector run changes nothing (sha-identical). The only thing this patch
does **not** prove is in-game play — that is child D's proof run once A–C land (the clips
still come from the decoded bank until the bank switch lands; see verification doc §5).

## Verification performed on this patch (see ROLE-LOAD-VERIFICATION.md for the full record)

- `node --check` passes on the patched ANIMFIX.js and on `BANNON_ROLEMAP.js`.
- The `REACT` literal is byte-identical between original and patched files.
- `roleList()` evaluated standalone: without a ROLEMAP brick it returns the `REACT` list for
  all 13 roles (identical); with the brick it returns the full role lists (450 clips total
  across roles = 451 − 1 excluded climb clip), with the REACT top-N as the list heads.
- `BANNON_ROLEMAP.js` evaluated in node: baked map = 18 roles / 451 clips, every list ==
  `role-map.json`, `moveId('02ACB75220D9B0F0')` = `animit_226_02acb75220d9b0f0`; a valid live
  fetch is adopted, an invalid one is rejected, a failed fetch keeps the baked-in map.
