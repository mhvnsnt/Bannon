// apply_brick.cjs — CROWD lane v1.1.0. Two changes, both idempotent:
//  (1) Appends the BANNON_CROWD_2K brick (v1.1.0 — 2K crowd default, KayKit
//      opt-in, -Z ramp clear) to BOTH BANNON_v150.html and BANNON_v150.src.html
//      (byte-identical insertion, before the closing </html>), then verifies
//      both files contain the identical brick text.
//  (2) Applies the 1-line engine fix: the old crowd's ramp-corridor rule
//      guarded +Z; the ramp is at -Z (buildArenaStage: stageZ = -(HZ + 8.5)).
//      Verified byte-identical in both files before applying; refuses to run
//      if the line is missing or already fixed.
// Run from the repo root of a FULL (non-sparse) checkout on branch
// muse/web-upgrade-2kcrowd:  node apply_brick.cjs
// The brick source lives at ~/workspace/bannon-2k-crowd/brick/BANNON_CROWD_2K.html
// (copy it next to this script or pass its path as argv[2]).
// NOTE: the crowd lane's clone is sparse/partial — apply ONLY there; commit/push
// happens from a full checkout (or via the Git Data API) per NO-SPARSE-COMMIT.
const fs = require('fs');
const path = require('path');
const BRICK_PATH = process.argv[2] || path.join(__dirname, 'BANNON_CROWD_2K.html');
const FILES = ['BANNON_v150.html', 'BANNON_v150.src.html'];
const MARKER = 'BANNON_CROWD_2K';
// The old crowd's ramp-corridor rule (byte-identical in both files — verified
// 2026-11-20: v150 line 12711, src line 12642). It guarded +Z; the ramp is at
// -Z. The fix flips the sign AND the comment.
const CORRIDOR_OLD = "        if(pz>3.0 && Math.abs(px)<2.2){ const edge=Math.max(3.4, Math.abs(px<0?xMin:xMax)); px=(px<0?-1:1)*rand(2.6, edge); }";
const CORRIDOR_NEW = "        if(pz<-3.0 && Math.abs(px)<2.2){ const edge=Math.max(3.4, Math.abs(px<0?xMin:xMax)); px=(px<0?-1:1)*rand(2.6, edge); }";
const COMMENT_OLD = 'The ramp runs up +Z';
const COMMENT_NEW = 'The ramp runs up -Z (buildArenaStage: stageZ = -(HZ + 8.5))';

function main(){
  const brick = fs.readFileSync(BRICK_PATH, 'utf8');
  if (!brick.includes(MARKER)) throw new Error('brick file does not contain ' + MARKER);
  if (!brick.trimStart().startsWith('<!-- BANNON')) throw new Error('brick file has unexpected header');
  for (const f of FILES){
    const p = path.join(process.cwd(), f);
    let text = fs.readFileSync(p, 'utf8');
    // --- 1. corridor fix (engine, 1 line + comment) ---
    if (text.includes(CORRIDOR_NEW)){
      console.log('SKIP corridor fix (already applied): ' + f);
    } else if (!text.includes(CORRIDOR_OLD)){
      throw new Error(f + ': corridor line not found byte-identical — engine changed, refusing to guess');
    } else {
      text = text.replace(CORRIDOR_OLD, CORRIDOR_NEW);
      if (!text.includes(COMMENT_OLD)) throw new Error(f + ': corridor comment not found');
      text = text.replace(COMMENT_OLD, COMMENT_NEW);
      fs.writeFileSync(p, text);
      console.log('CORRIDOR FIXED: ' + f + ' (pz>3.0 -> pz<-3.0)');
    }
    // --- 2. brick append ---
    text = fs.readFileSync(p, 'utf8');
    if (text.includes(MARKER)) { console.log('SKIP ' + f + ' — brick already present'); continue; }
    const idx = text.lastIndexOf('</html>');
    if (idx === -1) throw new Error(f + ': no </html> found');
    const before = text.slice(0, idx);
    const after = text.slice(idx);
    const sep = before.endsWith('\n') ? '' : '\n';
    text = before + sep + brick + '\n' + after;
    fs.writeFileSync(p, text);
    console.log('APPENDED brick to ' + f + ' (' + brick.length + ' bytes)');
  }
  // verify: the brick text between the markers is byte-identical in both files
  const extracts = FILES.map(f => {
    const text = fs.readFileSync(path.join(process.cwd(), f), 'utf8');
    const a = text.indexOf('<!-- BANNON · 2K CROWD');
    const b = text.indexOf('</script>', a) + '</script>'.length;
    if (a === -1 || b < a) throw new Error(f + ': brick markers not found after append');
    return text.slice(a, b);
  });
  if (extracts[0] !== extracts[1]) throw new Error('brick differs between the two files — ABORT, do not commit');
  // verify: the corridor fix is present in both files
  for (const f of FILES){
    const text = fs.readFileSync(path.join(process.cwd(), f), 'utf8');
    if (!text.includes(CORRIDOR_NEW) || text.includes(CORRIDOR_OLD)) throw new Error(f + ': corridor fix not verified');
  }
  console.log('VERIFY OK — brick byte-identical in both files (' + extracts[0].length + ' bytes); corridor fix present in both');
  console.log('Next: git add ONLY the two HTML files (+ tools/harness/crowd_2k_capture.cjs + docs/crowd/CROWD_SOURCE.md),');
  console.log('run gitleaks, check git status + diff stat + the D-filter, then commit + push.');
}
main();
