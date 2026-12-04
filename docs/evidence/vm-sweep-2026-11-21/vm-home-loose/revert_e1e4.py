#!/usr/bin/env python3
"""Revert E1-E4 (PR #152 engine fixes) from a deployed BANNON_v150.html by exact
string replacement. Used by the ropefix lane to build the M1 ablation mirror:
deployed engine + new clips, minus E1-E4. Exits non-zero if any hunk is not
found exactly once (so a silent partial revert is impossible).
Usage: revert_e1e4.py <in.html> <out.html> [--only E1|E2|E3|E4]"""
import sys

E2_NEW = """    let hl = (this.name && _HL_MAP[this.name]) ? _HL_MAP[this.name] : halfLife;
    // CLIP AUTHORITY (retarget fix): updateProcedural already tightens the PASSED half-life
    // while a clip drives (CLIP_HL_MUL, "MOCAP IS NOT A SUGGESTION"), but this _HL_MAP
    // lookup discarded it for every joint in the map — the tightening never reached the
    // spring, so a 0.43s move played through a 0.14s lag and never reached its own
    // extremes (the Gore's launch peak is 0.1s wide). Apply the same factor here so the
    // spring actually tracks the clip. The passed half-life is already tightened for
    // non-map joints, so this branch never double-applies. Same 120ms window.
    if (owner && owner._clipDriveAt && ((typeof performance!=='undefined' ? performance.now() : Date.now()) - owner._clipDriveAt) < 120) {
      hl *= (typeof window!=='undefined' && window.CLIP_HL_MUL != null ? window.CLIP_HL_MUL : 0.30);
    }
"""
E2_OLD = """    const hl = (this.name && _HL_MAP[this.name]) ? _HL_MAP[this.name] : halfLife;
"""

E1D_NEW = """  // CLIP AUTHORITY (retarget fix): a driving clip owns the pose. The guard stance used to
  // overwrite the clip's joint targets every engine frame — poseGuard re-pinned the pelvis
  // to 0.88 while the Gore's clip said 0.37, so the springs never saw the clip at all and
  // the launch played on the rig while the body stood upright. Same 120ms window the
  // spring tightening below and the pose-layer stand-down already use.
  const _clipDriving = !!(this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120);

  switch (this.state) {
    case 'walk':   if(!_clipDriving) this.poseGuard(dt, true);  break;
"""
E1D_OLD = """  switch (this.state) {
    case 'walk':   this.poseGuard(dt, true);  break;
"""
E1D2_NEW = """    default:       if(!_clipDriving && typeof this.poseGuard==='function') this.poseGuard(dt, this.style==='CAPOEIRA'); break;
"""
E1D2_OLD = """    default:       if(typeof this.poseGuard==='function') this.poseGuard(dt, this.style==='CAPOEIRA'); break;
"""

E1I_NEW = """Fighter.prototype.poseGuard = function(dt, walking){
  // CLIP AUTHORITY (retarget fix): a driving clip owns the pose — return before the guard
  // stance overwrites the clip's joint targets. Same 120ms window as the state dispatch
  // gate. Covers the direct poseGuard call sites (throw, grab-release) the dispatch
  // gate can't reach; the dispatch gate is the primary (it also skips the wrappers).
  if (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120) return;
"""
E1I_OLD = """Fighter.prototype.poseGuard = function(dt, walking){
"""

E3_NEW = """  // CLIP AUTHORITY (retarget fix): a driving clip owns the body's HEIGHT too. The pelvis
  // follow used to run only in fall states, so a clip-driven launch (Gore: pelvis 0.37)
  // left the mesh pinned at standing height while the rig dropped underneath it. The
  // follow term is ~0 while standing, so this only moves the model when the clip
  // actually drops (or raises) the pelvis. Same 120ms window as the pose stand-down.
  var _clipDriving = !!(f._clipDriveAt && (performance.now() - f._clipDriveAt) < 120);
  if(_clipDriving || f.ragdoll || f.state==='grabbed' || f.state==='down' || f.state==='getup' || f.state==='falling'){ _modelY += (root.y - (RING.floorY + 0.9)); }   // follow the rig: carry height, down to the mat, and RISE off the mat through getup
"""
E3_OLD = """  if(f.ragdoll || f.state==='grabbed' || f.state==='down' || f.state==='getup' || f.state==='falling'){ _modelY += (root.y - (RING.floorY + 0.9)); }   // follow the rig: carry height, down to the mat, and RISE off the mat through getup
"""

E4_NEW = """  const _calm = !_clipDriving && !_locomoting && !(f.ragdoll || f.state==='attack' || f.state==='grab' || f.state==='grabbed' ||
                  f.state==='deliver' || f.state==='hurt' || f.state==='stumble' || f.state==='down' ||
                  f.state==='getup' || f.state==='dive' || f.state==='falling');
  // (_clipDriving: a clip-driven fighter is NOT calm — the native-pose hold used to swallow
  // every clip pose in a calm state, so the Gore's launch played on the rig while the mesh
  // stood in its bind pose. _clipDriving is the same 120ms clip-drive flag as the pelvis
  // follow above; the retarget below is the path live attack clips already use.)
"""
E4_OLD = """  const _calm = !_locomoting && !(f.ragdoll || f.state==='attack' || f.state==='grab' || f.state==='grabbed' ||
                  f.state==='deliver' || f.state==='hurt' || f.state==='stumble' || f.state==='down' ||
                  f.state==='getup' || f.state==='dive' || f.state==='falling');
"""

# NOTE: E3's revert removes the `var _clipDriving` that E4's NEW line references, so
# E3 and E4 must be reverted together (or E4 first). Reverting E4 alone leaves the var
# in place (harmless unused var); reverting E3 alone would break E4's line. The pairs
# below are ordered E4-before-E3 to keep every intermediate state valid.
PATCHES = {
    "E1": [(E1D_NEW, E1D_OLD), (E1D2_NEW, E1D2_OLD), (E1I_NEW, E1I_OLD)],
    "E2": [(E2_NEW, E2_OLD)],
    "E3": [(E3_NEW, E3_OLD)],
    "E4": [(E4_NEW, E4_OLD)],
}
ORDER = ["E1", "E2", "E4", "E3"]  # E4 before E3 (see note above)

def main():
    src, dst = sys.argv[1], sys.argv[2]
    only = None
    if len(sys.argv) > 3 and sys.argv[3] == "--only":
        only = sys.argv[4]
    s = open(src, encoding="utf-8").read()
    for name in ORDER:
        if only and name != only:
            continue
        for new, old in PATCHES[name]:
            n = s.count(new)
            if n != 1:
                print(f"FATAL: {name} hunk found {n}x (expected exactly 1x)")
                sys.exit(2)
            s = s.replace(new, old)
            print(f"reverted {name} hunk")
    if only == "E3":
        print("WARNING: E3-only revert leaves E4 referencing a removed var — do not use")
        sys.exit(2)
    open(dst, "w", encoding="utf-8").write(s)
    print(f"wrote {dst} ({len(s)} bytes)")

if __name__ == "__main__":
    main()
