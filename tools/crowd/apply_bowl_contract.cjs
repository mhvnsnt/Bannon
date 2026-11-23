// apply_bowl_contract.cjs — applies the bowl-transform contract (Change 1)
// to BOTH stage HTMLs identically. RUN ONLY AFTER the capture chain finishes
// (all captures must be against identical HTMLs).
//   node tools/apply_bowl_contract.cjs
// The contract: window.BANNON_ARENA_2K.getBowlTransform() (Matrix4 clone or
// null) + .bowlObject (live getter -> the attached THREE.Group or null).
// The crowd brick (PR #177) already supports both forms. Zero visual change.
// The -90 deg rotation is DROPPED (bowl shot proved the stage is at -Z at
// rotation 0) — this script does NOT rotate anything.
const fs = require('fs');
const path = require('path');
const STAGE = path.resolve(__dirname, '..', 'stage');
const FILES = ['BANNON_v150.html', 'BANNON_v150.src.html'];
const ANCHOR = `    return { preset:key, is2K:true, ready:ready, enabled:enabled,
      attached:!!(currentGroup && currentKey === key), states:states, texmap:!!texmap };
  }
};`;
const REPLACEMENT = `    return { preset:key, is2K:true, ready:ready, enabled:enabled,
      attached:!!(currentGroup && currentKey === key), states:states, texmap:!!texmap };
  },
  getBowlTransform: function(){
    if (!currentGroup) return null;
    try{ currentGroup.updateMatrixWorld(true); return currentGroup.matrixWorld.clone(); }
    catch(e){ return null; }
  }
};
// Bowl-transform contract (PR #177 open item): the crowd brick adopts the
// bowl matrix from bowlObject / getBowlTransform(). Live getter — always
// the currently attached group (or null). The -90 deg rotation is NOT applied:
// the SmackDown bowl shot proved the 2K stage is at -Z at rotation 0.
Object.defineProperty(window.BANNON_ARENA_2K, 'bowlObject', { get: function(){ return currentGroup; } });`;
for (const f of FILES){
  const p = path.join(STAGE, f);
  const s = fs.readFileSync(p, 'utf8');
  if (s.includes('getBowlTransform')){ console.log(f + ': contract already present, skipping'); continue; }
  if (!s.includes(ANCHOR)){ console.error('ABORT: anchor not found in ' + f); process.exit(1); }
  if (s.indexOf(ANCHOR) !== s.lastIndexOf(ANCHOR)){ console.error('ABORT: anchor not unique in ' + f); process.exit(1); }
  fs.writeFileSync(p, s.replace(ANCHOR, REPLACEMENT));
  console.log(f + ': contract applied (+' + (REPLACEMENT.length - ANCHOR.length) + ' bytes)');
}
console.log('done — verify with: node --check on the extracted brick, then a regression capture');
