// push_deform.cjs — push the deform fix as a PR vs muse/web-upgrade via the
// Git Data API (NO-SPARSE-COMMIT law: never commit from a sparse checkout).
// Usage: GH_TOKEN=... node push_deform.cjs
// Steps: verify head's engine-file blob SHAs == the base this fix was built on
// (f11d3be4 / 502c9862) -> create blobs -> tree -> commit -> branch
// muse/deform-fix -> PR vs muse/web-upgrade.
// If the head's engine files moved, STOPS (rebase needed) instead of clobbering.
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
const BASE = 'muse/web-upgrade';
const BRANCH = 'muse/deform-fix';
const EXPECTED = {
  'BANNON_v150.html': 'f11d3be40e4fc83c3202cf37de26a609e63336b0',
  'BANNON_v150.src.html': '502c986228a806577dfcec5c5a4e6010b87d7d1f',
};
const FILES = ['BANNON_v150.html', 'BANNON_v150.src.html'];
const DIR = __dirname;

function gh(args, input) {
  const opts = { encoding: 'utf8', maxBuffer: 64 * 1024 * 1024 };
  if (input) opts.input = input;
  return execFileSync('gh', ['api', ...args], opts);
}
function ghJSON(args, input) { return JSON.parse(gh(args, input)); }

async function main() {
  // 1. Current head + its engine-file blob SHAs (verify AT PUSH TIME).
  const br = ghJSON([`repos/${REPO}/branches/${BASE}`, '--jq', '{head: .commit.sha, tree: .commit.commit.tree.sha}']);
  console.log('head:', br.head, 'tree:', br.tree);
  for (const f of FILES) {
    const c = ghJSON([`repos/${REPO}/contents/${encodeURIComponent(f)}?ref=${BASE}`, '--jq', '{sha: .sha}']);
    if (c.sha !== EXPECTED[f]) {
      console.error('BASE MOVED for', f, ': head has', c.sha, 'but fix was built on', EXPECTED[f]);
      console.error('STOP — re-fetch and re-apply the fix onto the new base before pushing.');
      process.exit(2);
    }
    console.log('base OK:', f, c.sha);
  }
  // 2. Create blobs (explicit base64 — gh -f content=@file does NOT expand).
  const blobShas = {};
  for (const f of FILES) {
    const b64 = fs.readFileSync(path.join(DIR, f)).toString('base64');
    const payload = JSON.stringify({ content: b64, encoding: 'base64' });
    const blob = ghJSON([`repos/${REPO}/git/blobs`, '--method', 'POST', '--input', '-'], payload);
    blobShas[f] = blob.sha;
    console.log('blob:', f, blob.sha, '(' + fs.statSync(path.join(DIR, f)).size + ' bytes)');
  }
  // 3. Tree on the head's tree, replacing only the two engine files.
  const treePayload = JSON.stringify({
    base_tree: br.tree,
    tree: FILES.map(f => ({ path: f, mode: '100644', type: 'blob', sha: blobShas[f] })),
  });
  const tree = ghJSON([`repos/${REPO}/git/trees`, '--method', 'POST', '--input', '-'], treePayload);
  console.log('tree:', tree.sha);
  // 4. Commit.
  const msg = [
    'Fix in-game model deformation: pose targets from the model\'s own proportions',
    '',
    'Real GLB models came out hunched, squat and wide in the ring (Mars caught',
    'it on Locomotive\'s entrance). Measured cause, three stacked layers:',
    '',
    '1. applyForgeMorphs assigns an archetype preset (e.g. powerhouse build 1.40,',
    '   height 1.12, shoulders 1.50) authored for the normalized procedural tube',
    '   body — the real 2K26 GLB already IS that build, so the preset double-',
    '   applies it.',
    '2. applyShapeMorphs bone scale: shape.height scales the spine/hips chain and',
    '   compounds down the hierarchy (measured: legs x1.254, spine x1.405,',
    '   arms/head x1.573 for Locomotive). BANNON_SCULPT inflates GLB vertices',
    '   (chest x2.17 computed) and lockHeight squashes Y back — wide + squat.',
    '3. Fighter.applyShape\'s _cj pose targets: DEFAULT ANATOMY (+0.10 m shoulders,',
    '   +0.14 m legs) + CREATOR MORPH (height x1.12, arms +8%) reshape the',
    '   skeleton toward a normalized body the model does not have.',
    '',
    'Fix (both BANNON_v150.html and .src.html, identical splices):',
    '- __refreshModelSeg(f) measures the bound GLB\'s own segment lengths at bind',
    '  (via the retarget\'s own userData.mapped bone map — no per-character',
    '  numbers, generalizes to the whole roster) into f._modelSeg.',
    '- Auto shapes (archetype preset / roster template) set f._shapeAuto and skip',
    '  the blendshape + bone-scale + sculpt paths on real GLBs. Forged CAW, DNA',
    '  and CREATE sliders clear the flag (user-authored shapes still sculpt).',
    '- applyShape rebuilds _cj from _modelSeg lengths along the live J directions',
    '  for model fighters; the idealized blocks run only when no model is bound.',
    '',
    'Gate (harness/gate_deform.cjs, run on the deployed v3 build): pre-fix',
    'baseline 0/8 fighter-probes PASS (Locomotive bone ratios 1.12 entrance /',
    '1.57 match-2 entrance; Toxin 1.00). Post-fix gate run to follow.',
    '',
    'No on-screen text added. No files deleted. No other code touched.',
  ].join('\n');
  const commitPayload = JSON.stringify({ message: msg, tree: tree.sha, parents: [br.head] });
  const commit = ghJSON([`repos/${REPO}/git/commits`, '--method', 'POST', '--input', '-'], commitPayload);
  console.log('commit:', commit.sha);
  // 5. Branch ref (create or fast-forward).
  try {
    gh([`repos/${REPO}/git/refs`, '--method', 'POST', '-f', `ref=refs/heads/${BRANCH}`, '-f', `sha=${commit.sha}`]);
    console.log('branch created:', BRANCH);
  } catch (e) {
    // Branch exists — fast-forward it (only ever our own lane branch).
    gh([`repos/${REPO}/git/refs/heads/${BRANCH}`, '--method', 'PATCH', '-f', `sha=${commit.sha}`, '-f', 'force=false']);
    console.log('branch fast-forwarded:', BRANCH);
  }
  // 6. PR vs muse/web-upgrade.
  const prPayload = JSON.stringify({
    title: 'Fix in-game model deformation (pose targets from the model\'s own proportions)',
    head: BRANCH,
    base: BASE,
    body: [
      'Locomotive (and every real-GLB fighter) came out hunched, squat and wide in the ring. Mechanism measured live on the deployed v3 build:',
      '',
      '- **Source:** `applyForgeMorphs` assigns an archetype preset (powerhouse: height 1.12, shoulders 1.50) authored for the normalized procedural tube body. The real 2K26 GLB already IS that build — the preset double-applies it.',
      '- **Bone scale:** `applyShapeMorphs` scales the spine/hips chain by `shape.height`; the scale compounds down the hierarchy (legs x1.254, spine x1.405, arms/head x1.573 measured for Locomotive).',
      '- **Vertex sculpt:** `BANNON_SCULPT` inflates GLB vertices (chest x2.17 computed) and `lockHeight` squashes Y back — wide + squat, small head.',
      '- **Pose targets:** `applyShape` `_cj` DEFAULT ANATOMY (+0.10 m shoulders, +0.14 m legs) + CREATOR MORPH (height x1.12) reshape the skeleton toward a normalized body the model does not have.',
      '',
      'Fix (identical splices in `BANNON_v150.html` + `BANNON_v150.src.html`):',
      '',
      '- `__refreshModelSeg(f)` measures the bound GLB\'s own segment lengths at bind via the retarget\'s own bone map — no per-character numbers, generalizes to the whole roster.',
      '- Auto shapes (archetype / roster template) set `_shapeAuto` and skip blendshape + bone-scale + sculpt on real GLBs. Forged CAW, DNA, CREATE sliders clear the flag (user-authored shapes still sculpt).',
      '- `applyShape` rebuilds `_cj` from `_modelSeg` lengths along the live J directions for model fighters; idealized blocks run only when no model is bound.',
      '',
      'Verification: syntax-clean (266/266 script blocks, 0 failed, both files); the 8 edited regions are byte-identical between src and dist (src/dist drift content unchanged); pre-fix gate baseline 0/8 PASS (Locomotive bone ratios 1.12 / 1.57); post-fix gate run + re-deploy follow after merge.',
      '',
      'No on-screen text added. No files deleted. Proportions only — camera/ring/ref and combat/retarget untouched (other lanes own those).',
    ].join('\n'),
  });
  const pr = ghJSON([`repos/${REPO}/pulls`, '--method', 'POST', '--input', '-'], prPayload);
  console.log('PR:', pr.number, pr.html_url);
  console.log('mergeable:', pr.mergeable, 'state:', pr.state);
}

main().catch(e => { console.error('PUSH FAILED:', e.message); if (e.stdout) console.error(e.stdout.toString().slice(0, 2000)); process.exit(1); });
