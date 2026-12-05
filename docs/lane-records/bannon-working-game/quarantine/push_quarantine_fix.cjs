// push_quarantine_fix.cjs — push the HEAL-quarantine fix as a PR vs
// muse/web-upgrade via the Git Data API (NO-SPARSE-COMMIT law: never commit
// from a sparse checkout).
// Usage: GH_TOKEN=... node push_quarantine_fix.cjs
// Steps: verify head's engine-file blob SHAs == the base this fix was built on
// (ed6a090e / bf94d2b1, head 1f569c53) -> create blobs -> tree -> commit ->
// branch muse/heal-quarantine-fix -> PR vs muse/web-upgrade.
// REBASED 18:52 UTC: head moved to d3b3257b (PR #375 audio-2k26-v4, dist-only
// change, +455KB); src unchanged. Base SHAs updated below.
// If the head's engine files moved, STOPS (rebase needed) instead of clobbering.
// NOTE: if the PR create call times out, VERIFY with `gh pr list` before
// retrying — the create may have run anyway (AGENTS.md lesson).
const fs = require('fs');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
const BASE = 'muse/web-upgrade';
const BRANCH = 'muse/heal-quarantine-fix';
const EXPECTED = {
  'BANNON_v150.html': '75b782bc9bc787523c1d5a504fcabc5f945b608f',
  'BANNON_v150.src.html': 'bf94d2b1e95b1e002f652fad2e2e6ade000318a6',
};
const LOCAL = {
  'BANNON_v150.html': '/tmp/qfix_dist.html',
  'BANNON_v150.src.html': '/tmp/qfix_src.html',
};
const FILES = ['BANNON_v150.html', 'BANNON_v150.src.html'];

function gh(args, input) {
  const opts = { encoding: 'utf8', maxBuffer: 64 * 1024 * 1024 };
  if (input) opts.input = input;
  return execFileSync('gh', ['api', ...args], opts);
}
function ghJSON(args, input) { return JSON.parse(gh(args, input)); }

const COMMIT_MSG = [
  'Recover from Rapier borrow poison instead of freezing the match (HEAL quarantine fix)',
  '',
  'Trigger (measured, instrumented runs on the deployed v3 build): Rapier',
  '0.14.0\'s wasm-bindgen borrow flag on the world\'s RigidBodySet gets stuck',
  '("recursive use of an object detected which would lead to unsafe aliasing',
  'in rust"). Once stuck, EVERY RigidBodySet call and every world.step throws,',
  'permanently, for the rest of the session. HEAL quarantines Fighter.update',
  'forever (8 throws in 2s) because stepAR reads translations every frame,',
  'and applyMesh runs ONLY inside update — so the visual mesh freezes while',
  'logical state keeps drifting (desync, not a clean pause).',
  '',
  'Run 3 evidence: match 2 quarantined at harness 738.8s; first step throw',
  't=733.840, first callee throw t=733.845 (BPHYS.stepAR pelvis.translation());',
  '8 stepAR throws by t=733.975. HEAL.restore re-quarantined within +2s —',
  'the underlying Rapier state is broken, not transient. No trap, panic, or',
  'stale-handle error recorded before onset; single world, no callback APIs,',
  'no workers touching physics, no free() calls. Run 4 (clean, 699.9s):',
  'animJoint never non-finite at 24 probes; KD/grapple/strike/ring-rebuild',
  'paths clean; buildAR re-anchors are the remaining prime suspect (the',
  'closure-local buildAR is invisible to the harness).',
  '',
  'Fix (identical splices in BANNON_v150.html + BANNON_v150.src.html, +46 lines each):',
  '- BPHYS.rebuildWorld(src): drop fighter rig refs, clear grab links, free the',
  '  old world, build a fresh World + ring, re-apply movement-brick solver',
  '  iters, reset the step-error counter, HEAL.restore(\'update\'). Guarded:',
  '  1 rebuild per 5s, max 3 per page load — past that the quarantine stands.',
  '- BPHYS.step catch: on the aliasing message, rebuildWorld(\'step\') — fires',
  '  before update in the same frame, so update usually never throws.',
  '- HEAL backstop: on quarantining \'update\' with the aliasing message,',
  '  rebuildWorld(\'heal\') + banner update — covers poison starting mid-update.',
  '- Hardening: buildAR aborts on a non-finite pelvis, identity fallback for a',
  '  non-finite _rq; stepAR skips non-finite targets and rebuilds the rig on a',
  '  non-finite body read (never drive NaN into the solver).',
  '- startFight leak fix: drop AR/KD rigs when discarding old fighters (run 4:',
  '  +22 bodies / +22 colliders / +20 joints leaked into the shared world per',
  '  match — not the trigger, but a real leak).',
  '',
  'Limitations: one-move grapple glitch possible (a throw lands without',
  'physical coupling); props freeze (never-throws); solver-iters re-apply is',
  'best-effort; the precipitating action is not yet named (run 5 re-anchor',
  'tracking was environment-blocked by VM overload). Fix validation (VM',
  'harness run + synthetic-poison test) to follow after merge + deploy.',
  '',
  'Syntax-clean (285/285 script blocks, 0 failed, both files); the 9 edited',
  'regions are byte-identical between src and dist. No files deleted.',
].join('\n');

const PR_BODY = [
  '## The bug',
  '',
  'Mid-match, the game can freeze the fighters\' meshes permanently while the match logic keeps running. The trigger is Rapier 0.14.0\'s wasm-bindgen borrow flag on the world\'s `RigidBodySet` getting stuck — the `"recursive use of an object detected which would lead to unsafe aliasing in rust"` error. Once stuck, **every** `RigidBodySet` call and every `world.step` throws, permanently, for the rest of the session. HEAL quarantines `Fighter.update` forever (8 throws in 2s) because `stepAR` reads translations every frame, and `applyMesh` runs only inside `update` — so the mesh freezes while logical state keeps drifting (desync, not a clean pause).',
  '',
  '## Evidence (instrumented runs on the deployed v3 build)',
  '',
  '- **Run 3 (795.9s):** match 2 quarantined at harness 738.8s. First `world.step` throw t=733.840, first callee throw t=733.845 (`BPHYS.stepAR` pelvis `translation()`); 8 `stepAR` throws by t=733.975. `HEAL.restore("update")` succeeded but **re-quarantined within +2s** — the underlying Rapier state is broken, not transient, so restore alone cannot fix it. No trap, panic, or stale-handle error was recorded before onset; single world, no callback APIs, no workers touching physics, no `free()` calls.',
  '- **Run 4 (699.9s, clean):** `animJoint` never non-finite at 24 probes; KD/grapple/strike/ring-rebuild paths all clean. Also found a real leak: match-1 AR rigs are never dropped (+22 bodies / +22 colliders / +20 joints per match). Not the trigger (baseline quarantined in match 1 with no leak), but fixed here.',
  '- **Remaining suspect:** `buildAR` re-anchors (teleport / stuck rig rebuilds) — the closure-local `buildAR` is invisible to the harness, so a re-anchor immediately before onset could not be ruled out. Run 5 with handle tracking was environment-blocked (VM load ~36, boot never completed in 18 min); relaunch pending VM capacity. The fix below is trigger-agnostic: it recovers from the poisoned state regardless of which action precipitates it.',
  '',
  '## Fix (identical splices, +46 lines each file)',
  '',
  '- **`BPHYS.rebuildWorld(src)`** (new, exported): drop fighter rig refs, clear grab links, free the old world, build a fresh `World` + ring, re-apply the movement-brick solver iters, reset the step-error counter, `HEAL.restore(\'update\')`. Guarded: max 1 rebuild per 5s, max 3 per page load — past that the quarantine stands (no worse than today). The ropes brick already handles world recreation; `stepGrapple`\'s alive-check drops dead grab links next tick.',
  '- **`BPHYS.step` catch:** on the aliasing message, `rebuildWorld(\'step\')` — fires before `update` in the same frame, so `update` usually never throws or quarantines.',
  '- **HEAL backstop:** on quarantining `\'update\'` with the aliasing message, `rebuildWorld(\'heal\')` + banner update — covers poison starting mid-update.',
  '- **Hardening:** `buildAR` aborts on a non-finite pelvis, identity fallback for a non-finite `_rq`; `stepAR` skips non-finite targets and rebuilds the rig on a non-finite body read (never drive NaN into the solver).',
  '- **`startFight` leak fix:** drop AR/KD rigs when discarding old fighters.',
  '',
  '## Verification',
  '',
  '- Syntax-clean: 285/285 script blocks, 0 failed, both files (base control also clean).',
  '- The 9 edited regions are byte-identical between src and dist (pre-existing src/dist drift untouched).',
  '- No secrets in the edits (scanned).',
  '- VM validation (harness run + synthetic-poison test proving the recovery path end-to-end) to follow after merge + deploy — the VM is currently overloaded by other lanes.',
  '',
  '## Limitations (known)',
  '',
  '- One-move grapple glitch possible after a rebuild (a throw lands without physical coupling).',
  '- Props freeze after a rebuild (never-throws by design).',
  '- Solver-iters re-apply is best-effort.',
  '',
  'Do not merge from here — the merge coordinator owns sequencing.',
].join('\n');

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
    const b64 = fs.readFileSync(LOCAL[f]).toString('base64');
    const payload = JSON.stringify({ content: b64, encoding: 'base64' });
    const blob = ghJSON([`repos/${REPO}/git/blobs`, '--method', 'POST', '--input', '-'], payload);
    blobShas[f] = blob.sha;
    console.log('blob:', f, blob.sha, '(' + fs.statSync(LOCAL[f]).size + ' bytes)');
  }
  // 3. Tree on the head's tree, replacing only the two engine files.
  const treePayload = JSON.stringify({
    base_tree: br.tree,
    tree: FILES.map(f => ({ path: f, mode: '100644', type: 'blob', sha: blobShas[f] })),
  });
  const tree = ghJSON([`repos/${REPO}/git/trees`, '--method', 'POST', '--input', '-'], treePayload);
  console.log('tree:', tree.sha);
  // 4. Commit.
  const commitPayload = JSON.stringify({ message: COMMIT_MSG, tree: tree.sha, parents: [br.head] });
  const commit = ghJSON([`repos/${REPO}/git/commits`, '--method', 'POST', '--input', '-'], commitPayload);
  console.log('commit:', commit.sha);
  // 5. Branch ref (create or fast-forward).
  try {
    gh([`repos/${REPO}/git/refs`, '--method', 'POST', '-f', `ref=refs/heads/${BRANCH}`, '-f', `sha=${commit.sha}`]);
    console.log('branch created:', BRANCH);
  } catch (e) {
    gh([`repos/${REPO}/git/refs/heads/${BRANCH}`, '--method', 'PATCH', '-f', `sha=${commit.sha}`, '-f', 'force=false']);
    console.log('branch fast-forwarded:', BRANCH);
  }
  // 6. PR vs muse/web-upgrade.
  const prPayload = JSON.stringify({
    title: 'Recover from Rapier borrow poison instead of freezing the match (HEAL quarantine fix)',
    head: BRANCH,
    base: BASE,
    body: PR_BODY,
  });
  const pr = ghJSON([`repos/${REPO}/pulls`, '--method', 'POST', '--input', '-'], prPayload);
  console.log('PR:', pr.number, pr.html_url);
  console.log('mergeable:', pr.mergeable, 'state:', pr.state);
}

main().catch(e => { console.error('PUSH FAILED:', e.message); if (e.stdout) console.error(e.stdout.toString().slice(0, 2000)); process.exit(1); });
