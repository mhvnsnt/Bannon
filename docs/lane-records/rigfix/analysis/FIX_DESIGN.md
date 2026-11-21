# RigFix — Fix Design (draft, pending repro confirmation)

## Root cause (from code analysis; empirical confirmation pending from repro agent)

The GLB files are NOT the problem: rest-pose renders of BANNON (UniRig
58-joint), VIPER (58), Titan (52-joint Tripo) are all clean; Cain's bind
pose is neutral (his Blender render showed the embedded CMU boxing clip,
not the bind pose). Bone rest frames are consistent Mixamo-style
(local +Y along the bone, local +X forward, symmetric left/right).

The problem is the ENGINE's per-bone retarget in `updateFighterModel()`
(BANNON_v150.html ~L17273), which the engine's own comments admit
mangles the models ("PROVEN — the raw models render perfect; it's this
per-bone physics retarget that mangles them (reversed arms/twist)").

### The defect, precisely
`_aimLocal(localFwd, targetLocalDir, outQ)` (~L17261) builds the aim
rotation by mapping a rest frame to a target frame, where BOTH frames are
built from a shared UP vector `_upH` chosen as "the world axis least
parallel to the TARGET direction". Consequences:
1. The ROLL (twist about the bone's long axis) is arbitrary — it comes
   from a world axis, not from the model's anatomy or the actual limb
   configuration. It is deterministic but NOT anatomically correct.
2. The up-axis choice can FLIP discontinuously when the target direction
   crosses an axis-selection boundary (ay/az/ax comparisons), so the roll
   can snap 90°+ between adjacent frames.
3. Each bone is aimed INDEPENDENTLY: the upper arm aims at the elbow and
   the forearm aims at the wrist with unrelated rolls, so the forearm can
   be twisted relative to the upper arm even when the elbow position is
   perfectly natural. Nothing constrains the elbow/knee bend plane.
4. Non-limb bones use `setFromUnitVectors` (minimal rotation). That one
   IS swing-only in parent space (axis ⊥ rest forward), so the spine/
   neck/head path is mathematically sound — the defect is LIMB-ONLY
   unless the repro shows otherwise.

Meanwhile the PHYSICS skeleton is already correct: `Fighter._twoBoneIK`
(~L4948) + `solveLimbIK` (~L4972) place elbow/knee with proper blended
pole vectors (the physics-side "V-arm" flip was already fixed). The GLB
retarget simply THROWS AWAY the elbow/knee position information the
physics skeleton already computed.

## The fix: pole-aware GLB retarget (industry-standard two-bone IK style)

Make the GLB retarget read the elbow/knee positions (already in
`f.worldJoint`) and use them as the bend-plane reference — the same
information the physics IK already uses.

### `_aimPole(refFwd, tgtFwd, refPole, tgtPole, outQ)` (new helper)
Same shape as `_aimLocal` (basis mapping: outQ = targetBasis × restBasis⁻¹)
but the roll comes from a POLE axis instead of an arbitrary world axis:
- rest basis: F_r = normalize(refFwd); P_r = normalize(refPole minus its
  component along F_r); R_r = cross(P_r, F_r). makeBasis(R_r, P_r, F_r).
- target basis: same from (tgtFwd, tgtPole).
- Right-handed: R = cross(P, F) satisfies x = cross(y, z) for basis
  columns (R, P, F). Verified by hand.
- Degenerate pole (|pole| ~ 0 after orthogonalization): fall back to
  `_aimLocal` for that bone that frame (safe, old behavior).

### Per-frame, per limb chain (in the mapped-bone loop)
Chains (from BONE_MAP_EXACT order — parents before children, verified):
- Left arm: shL→elL→haL; right arm: shR→elR→haR
- Left leg: hipL→knL→ftL; right leg: hipR→knR→ftR
For the UPPER bone and the FORE/SHIN bone of each chain — AND, per the
repro measurements (below), the SHOULDER, HAND, and FOOT bones too:
1. S, E, W = worldJoint positions of the chain's 3 joints (world space).
2. n_w = cross(E − S, W − E); if |n_w| < eps (straight limb), use the
   chain's REST pole (recorded at bind) — roll holds at rest, stable.
3. Transform n_w into the bone's parent space with the parent's current
   world quaternion (already computed as `_mPQ` in the loop; the loop
   calls `par.updateMatrixWorld(true)` per bone, so the forearm's parent
   — the upper bone, already posed this frame — is current).
4. `_aimPole(_rfl, _dl, restPole_p, n_p, _qd)`; `_qw = _qd * _rlq`
   (same composition as today).
5. Everything downstream is unchanged: `_clampQ` angle clamp, arm leash,
   slerp catch-up, clip authority, `__PL_AIM` hook.

### SCOPE EXPANSION — hands, feet, shoulders (from repro measurements)
The first design covered only the 8 chain bones (upper + fore). The
repro's replica measurements (repro/replica_run1.log) show the HANDS are
the WORST offenders (getup: RightHand XvsFwd 151°, dRest +124°; guard:
RightHand 157°, dRest +130°; LeftHand 136°, dRest +107°) and the FEET
are off too (guard: LeftFoot XvsFwd 80°, RightFoot dRest −22.5°), and
shoulders twist up to ±23° during the Gore. So the pole covers ALL the
limb bones in each chain:
- Arm chain bones: shoulder (chest→shL/shR), upper (shL→elL),
  fore (elL→haL), hand (wrL→haL). All share the arm chain's [S,E,W]
  = (sh, el, ha) and its bend-plane normal.
- Leg chain bones: thigh (hip→kn), shin (kn→ft), foot (ank→ft). All
  share the leg chain's [S,E,W] = (hip, kn, ft) and its normal.
- Spine/neck/head: UNCHANGED (repro shows spine twist = 0.0° in all
  poses — setFromUnitVectors is already swing-only, as analyzed).

### Bind-time calibration (per model, once)
For each limb chain, record the REST bend-plane normal in the UPPER
bone's parent space:
- restFwd_u (parent space) = restQuat_u × localFwd_u (already computed
  as `_rfl` in the loop).
- restFwd_f in the SAME parent space = restQuat_u × restQuat_f × localFwd_f.
- n_rest = normalize(cross(restFwd_u, restFwd_f)).
- If |cross| < eps (straight rest arm — rare; most models have a slight
  rest bend): fall back to cross(restFwd_u, restX_u) where restX_u is the
  upper bone's local +X in parent space (Mixamo rigs: local X ≈ forward).
  The pole's SIGN is a free choice as long as rest and target use the
  same cross order — both use cross(upperDir, foreDir).
- Store on `m.userData.poleRest` keyed by chain (e.g. 'armL'), plus a
  per-bone rest pole in each bone's parent space for the forearm/shin
  (rest pole in the forearm's parent space = restQuat_u⁻¹ × n_rest ...
  careful: the forearm's parent space IS the upper bone's space, so the
  rest pole there = restQuat_u⁻¹ × n_rest_parentSpace. Record at bind.)

### What does NOT change
- Spine/neck/head: keep `setFromUnitVectors` (already swing-only) unless
  the repro shows a spine problem.
- Shoulders (chest→shL/shR), hands (wrL→haL), feet (ankL→ftL): single
  segments with no chain — keep `_aimLocal` for now. If the repro shows
  hand/foot twist, extend the chain pole to them (hand inherits the arm
  chain's plane normal; foot inherits the leg chain's).
- Native pose, locomotion, clip authority, arm leash, clamps: untouched.
- Kill switch: `window.BANNON_POLE_RETARGET !== false` (default ON);
  `window.BANNON_POLE_RETARGET = false` restores the old `_aimLocal` path.

### Implementation (exact edit plan — apply after repro confirms)

**1. `_aimPole` helper** — add right after `_aimLocal` (~L17261), with its
own module-level temps (no collisions with the `_rb*/_tb*` temps):
```js
function _aimPole(refFwd, tgtFwd, refPole, tgtPole, outQ){
  // basis map like _aimLocal, but the ROLL comes from a pole axis (the
  // bend-plane normal) instead of an arbitrary world axis. Falls back to
  // _aimLocal if either pole is degenerate (nearly parallel to its fwd).
  _apF.copy(refFwd).normalize();
  _apP.copy(refPole).addScaledVector(_apF, -refPole.dot(_apF));
  _apF2.copy(tgtFwd).normalize();
  _apP2.copy(tgtPole).addScaledVector(_apF2, -tgtPole.dot(_apF2));
  if(_apP.lengthSq()<1e-6 || _apP2.lengthSq()<1e-6){ return _aimLocal(refFwd, tgtFwd, outQ); }
  _apP.normalize(); _apP2.normalize();
  _apR.crossVectors(_apP, _apF); _apR2.crossVectors(_apP2, _apF2);
  _apM.makeBasis(_apR, _apP, _apF); _apM2.makeBasis(_apR2, _apP2, _apF2);
  _apQ.setFromRotationMatrix(_apM); _apQ2.setFromRotationMatrix(_apM2);
  outQ.copy(_apQ2).multiply(_apQ.invert());
  return outQ;
}
```
Handedness verified: basis columns (R,P,F) with R=cross(P,F) satisfy
x=cross(y,z) — right-handed, same as `_aimLocal`'s (R,U,F).

**2. Bind-time pole calibration** — in the bind block after restQuat
capture (~L17150), inside the same try{}:
- Build a lookup from (fromJ,toJ) → mapped entry.
- For each chain — armL (shL,elL,haL), armR (shR,elR,haR),
  legL (hipL,knL,ftL), legR (hipR,knR,ftR) — find upper + fore entries.
- restFwd_u (upper's parent space) = restQuat_u × localFwd_u.
- restFwd_f in the SAME space = restQuat_u × restQuat_f × localFwd_f.
- n_rest = cross(restFwd_u, restFwd_f). If |n_rest| < 0.05 (straight rest
  arm — T-pose models like Pantera): fall back to
  cross(restFwd_u, restQuat_u × (1,0,0)); if still degenerate, cross with
  (0,1,0)/(1,0,0) whichever is less parallel.
- Upper entry: `mp.poleRest = n_rest` (upper's parent space),
  `mp.chain = [S,E,W]`.
- Fore entry: `mp.poleRest = restQuat_u⁻¹ × n_rest` (fore's parent space
  IS the upper bone's space), `mp.chain = [S,E,W]`.
- Hand entry: `mp.poleRest = restQuat_f⁻¹ × restQuat_u⁻¹ × n_rest`
  (hand's parent space is the forearm's space), `mp.chain = [S,E,W]`.
  Same walk for the foot: `restQuat_shin⁻¹ × restQuat_thigh⁻¹ × n_rest`.
- Shoulder entry: `mp.poleRest = restQuat_shoulder × n_rest` (n_rest is
  in shoulder space — the upper arm's parent space; restQuat_shoulder
  maps shoulder-local → chest space, the shoulder's parent space),
  `mp.chain = [S,E,W]` (the arm chain's joints).
- In general: walk the chain from the upper bone outward, applying each
  bone's inverse restQuat to carry the rest pole into the next bone's
  parent space. Only chain bones get `chain`/`poleRest`; spine/neck/
  head keep the old path. Auto-rigged (GORO/named-part) models get
  chains too — their mapped entries exist by this point.

**3. Loop change** — in `updateFighterModel`'s mapped-bone loop, inside
the `mp.isLimb && window.STABLE_LIMB_AIM!==false` branch (after `_rfl`
is computed), insert before the `_aimLocal` call:
```js
if(window.BANNON_POLE_RETARGET!==false && mp.chain && mp.poleRest){
  const _S=f.worldJoint(mp.chain[0]), _E=f.worldJoint(mp.chain[1]), _W=f.worldJoint(mp.chain[2]);
  _plA.set(_E.x-_S.x, _E.y-_S.y, _E.z-_S.z);
  _plB.set(_W.x-_E.x, _W.y-_E.y, _W.z-_E.z);
  _plN.crossVectors(_plA, _plB);
  if(_plN.lengthSq()>1e-6){
    _plN.normalize();
    if(par){ _plP.copy(_plN).applyQuaternion(_invP); } else { _plP.copy(_plN); }
    _aimPole(_rfl, _dl, mp.poleRest, _plP, _qd);
  } else {
    // straight limb: hold the rest roll (target pole = rest pole)
    _aimPole(_rfl, _dl, mp.poleRest, mp.poleRest, _qd);
  }
} else {
  _aimLocal(_rfl, _dl, _qd);
}
_qw.copy(_qd).multiply(_rlq);
```
Notes: `worldJoint` returns a distinct stored Vector3 per joint name
(`this._arSmooth[name]`), so holding S/E/W simultaneously is safe.
`par`/`_invP` are already computed in the loop; for the fore bone the
parent is the upper bone ALREADY POSED this frame (BONE_MAP_EXACT order
is parents-before-children, verified), so `_invP` carries the posed
parent orientation. `_plA/_plB/_plN/_plP` are new module-level temps.
Everything downstream (`_clampQ`, arm leash, slerp, clip authority,
`__PL_AIM`) is unchanged. Kill switch:
`window.BANNON_POLE_RETARGET = false` restores `_aimLocal`.

### Design verification (done 2026-11-20)
- Handedness of `_aimPole` bases: verified by hand (R=cross(P,F),
  columns (R,P,F), right-handed like `_aimLocal`).
- Pole sign consistency: rest and target both use cross(upperDir,
  foreDir) — same order, no 180° flip unless the limb genuinely
  hyper-extends (physics IK prevents it; `_clampQ` is the backstop).
- Straight-limb fallback (target pole = rest pole = swing-only with
  rest roll): verified by construction; degenerate case falls back to
  `_aimLocal` inside `_aimPole`.
- Temp names `_plA/_plB/_plN/_plP`, `_apF/_apP/_apR/_apM/_apQ`,
  `_aimPole`, `POLE_RETARGET`: ZERO occurrences in either engine file —
  no collisions.
- All three edit regions (bind, `_aimLocal`, loop) are byte-identical
  between `BANNON_v150.html` and `BANNON_v150.src.html` (verified by
  diff) — mirrored edits apply cleanly.
- `worldJoint` returns distinct stored vectors per joint name (verified
  in code) — holding S/E/W simultaneously is safe.
- BONE_MAP_EXACT order is parents-before-children (verified) — the
  forearm's parent is already posed when the forearm is processed.

**4. Mirror** the identical edits in `BANNON_v150.src.html` (established
convention — both files carry the same engine code).

### Validation plan
1. Repro agent's harness poses (getup + Gore clip + guard), retarget ON:
   before fix (twisted) vs after fix (clean) — same poses, same camera.
2. Roll-error numbers: per-bone local-X vs facing angle, before/after.
3. Whole-roster sweep: render every default model in a getup pose +
   guard pose in the harness, eyeball for twist; the fix is in the shared
   retarget path so it covers all models, but the sweep PROVES it.
4. Regression: playtest (existing harness play tests) — no new failures.
