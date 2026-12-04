// land_arena_via_api.cjs — lands the BANNON_ARENA_2K brick + payload via the Git Data API.
// Adapted from the crowd lane's tools/land_via_api.cjs (PR #177 pattern).
// WHY the API route: NO-SPARSE-COMMIT LAW — no commit is made from a sparse/
// partial clone. This script builds the commit from verified tree SHAs:
//   blobs (base64) -> tree (base_tree = base commit's tree) -> commit
//   -> create branch ref -> create PR.
// GATE: refuses to run until the look-check has passed — requires
//   stage/evidence/capture_2k.json + >=4 preset PNGs + LOOKCHECK_OK.
// Usage: GH_TOKEN=<from ~/workspace/mpersona-scaffold/.env, never printed>
//   node tools/land_arena_via_api.cjs
// If the execution-risk flag fires on any step, STOP — do not work around it.
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
const BASE_BRANCH = 'muse/web-upgrade';
const BRANCH = 'muse/web-upgrade-2karena';
const WORKDIR = path.resolve(__dirname, '..');
const STAGE = path.join(WORKDIR, 'stage');
const PAYLOAD = '/home/hatch/workspace/bannon-2k-arena-web/repo-files';
const TMP = path.join(WORKDIR, '.api-tmp');
fs.mkdirSync(TMP, { recursive: true });

function gh(args, inputFile){
  const a = ['api', ...args];
  if (inputFile) a.push('--input', inputFile);
  const out = execFileSync('gh', a, { encoding: 'utf8', maxBuffer: 128 * 1024 * 1024, env: process.env });
  return JSON.parse(out);
}
function writeJson(name, obj){
  const p = path.join(TMP, name);
  fs.writeFileSync(p, JSON.stringify(obj));
  return p;
}

// repo-relative path -> local source file
function manifest(){
  const files = new Map();
  // 1. the two brick-appended HTMLs (from stage/)
  files.set('BANNON_v150.html', path.join(STAGE, 'BANNON_v150.html'));
  files.set('BANNON_v150.src.html', path.join(STAGE, 'BANNON_v150.src.html'));
  // 2. the payload (from repo-files/) — every file, recursively
  const walk = (dir, rel) => {
    for (const e of fs.readdirSync(dir, { withFileTypes: true })){
      const r = rel ? rel + '/' + e.name : e.name;
      if (e.isDirectory()) walk(path.join(dir, e.name), r);
      else if (e.isFile()) files.set(r, path.join(dir, e.name));
    }
  };
  walk(PAYLOAD, '');
  // 3. the capture script: the PATCHED stage copy (canvas readback + brick
  // wait + generalized chrome path), NOT the pristine payload copy — the
  // pristine script fails in this environment (CDP timeouts, RAW race).
  files.set('tools/harness/capture_2k_arenas.cjs', path.join(STAGE, 'tools/harness/capture_2k_arenas.cjs'));
  // 4. the preset probe (lightweight diagnostic, no screenshots) + the
  // kill-switch/contract probe
  files.set('tools/harness/probe_raw.cjs', path.join(STAGE, 'tools/harness/probe_raw.cjs'));
  files.set('tools/harness/probe_killswitch.cjs', path.join(STAGE, 'tools/harness/probe_killswitch.cjs'));
  // 5. the landing doc
  files.set('docs/arenas/ARENA_2K.md', path.join(WORKDIR, 'docs-for-repo/ARENA_2K.md'));
  // 6. evidence: everything under stage/evidence/
  const evDir = path.join(STAGE, 'evidence');
  if (fs.existsSync(evDir)){
    fs.readdirSync(evDir).sort().forEach(f => {
      if (f.endsWith('.png') || f === 'capture_2k.json') files.set('docs/arenas/img-2k/' + f, path.join(evDir, f));
    });
  }
  return files;
}

async function main(){
  if (!process.env.GH_TOKEN){ console.error('ABORT: GH_TOKEN not set'); process.exit(1); }
  // LOOK-CHECK GATE
  const okFile = path.join(WORKDIR, 'LOOKCHECK_OK');
  const capJson = path.join(STAGE, 'evidence/capture_2k.json');
  const pngs = fs.existsSync(path.join(STAGE, 'evidence'))
    ? fs.readdirSync(path.join(STAGE, 'evidence')).filter(f => f.endsWith('.png')) : [];
  if (!fs.existsSync(okFile)){ console.error('ABORT: LOOKCHECK_OK missing — the capture look-check has not passed.'); process.exit(1); }
  if (!fs.existsSync(capJson)){ console.error('ABORT: stage/evidence/capture_2k.json missing.'); process.exit(1); }
  if (pngs.length < 4){ console.error('ABORT: only ' + pngs.length + ' evidence PNGs (need >= 4, one per preset).'); process.exit(1); }
  console.log('gate: look-check OK, ' + pngs.length + ' evidence PNGs');
  const files = manifest();
  console.log('payload: ' + files.size + ' files');
  let total = 0;
  for (const [repoPath, local] of files){
    if (!fs.existsSync(local)){ console.error('ABORT: missing local file ' + repoPath + ' <- ' + local); process.exit(1); }
    total += fs.statSync(local).size;
  }
  console.log('payload bytes: ' + total + ' (' + (total / 1048576).toFixed(1) + ' MB)');
  // 1. base commit + tree
  const baseRef = gh(['repos/' + REPO + '/git/ref/heads/' + BASE_BRANCH]);
  const baseSha = baseRef.object.sha;
  console.log('base: ' + BASE_BRANCH + ' @ ' + baseSha);
  const baseCommit = gh(['repos/' + REPO + '/git/commits/' + baseSha]);
  const baseTree = baseCommit.tree.sha;
  console.log('base tree: ' + baseTree);
  // 2. blobs (base64)
  const treeEntries = [];
  for (const [repoPath, local] of files){
    const buf = fs.readFileSync(local);
    const body = writeJson('blob.json', { content: buf.toString('base64'), encoding: 'base64' });
    const blob = gh(['repos/' + REPO + '/git/blobs', '-X', 'POST'], body);
    treeEntries.push({ path: repoPath, mode: '100644', type: 'blob', sha: blob.sha });
    console.log('blob ' + repoPath + ' -> ' + blob.sha.slice(0, 12));
  }
  // 3. tree
  const treeBody = writeJson('tree.json', { base_tree: baseTree, tree: treeEntries });
  const tree = gh(['repos/' + REPO + '/git/trees', '-X', 'POST'], treeBody);
  console.log('tree: ' + tree.sha);
  // 4. commit
  const msg = [
    'Real 2K19 arenas — BANNON_ARENA_2K brick + payload (RAW/SD/WM/NXT)',
    '',
    'Mars 2026-11-20: the arena must be built from actual WWE game arena',
    'pieces, not procedural substitutes. This lands the BANNON_ARENA_2K',
    'brick (append-only: wraps buildArena/buildArenaStage/setArenaPreset,',
    'edits no engine code) plus the real 2K19 arena payload: 8 GLBs',
    '(stadium/floor/entrance/ceiling/apron) + 102 ship PNGs + texmap.json',
    'from the 2K19 arena PAC textures, 4 presets (RAW_2K, SMACKDOWN_2K,',
    'WRESTLEMANIA_2K, NXT_2K).',
    '',
    'Bowl-transform contract (open item from PR #177): the brick now exposes',
    'bowlObject + getBowlTransform() so the crowd brick adopts the real bowl',
    'matrix instead of finding the group by name. NO bowl rotation: the',
    'SmackDown bowl shot proved the 2K stage is already at -Z at rotation 0',
    '(the old "-X opening" claim was wrong) — rotating -90 deg would have',
    'broken the alignment, so the rotation was dropped.',
    '',
    'Proof: in-Bannon captures in docs/arenas/img-2k/ (8 verified shots:',
    'SMACKDOWN_2K 3/3, WRESTLEMANIA_2K 3/3, NXT_2K 2/3), look-checked',
    'against real 2K19 arenas. RAW_2K screenshots, the NXT bowl shot, and',
    'the procedural baseline shots are still owed, and RAW attach + the',
    'kill switch + the bowl-transform contract are NOT live-verified yet:',
    'the capture VM kept OOM-killing the browser mid-run and two probe',
    'attempts were killed by a VM reboot and a runtime restart before the',
    'brick finished loading (load 40-60 throughout). RAW uses the same',
    'attach path and GLB format as the three proven presets; the contract',
    'edit is additive-only (a getter on the existing group variable) and',
    'syntax-verified in both HTMLs; the kill switch is code-reviewed.',
    'Live verification of all three is owed as follow-up. Capture',
    'harness: tools/harness/capture_2k_arenas.cjs (canvas readback,',
    'brick-wait — the 4.3 MB engine script runs minutes under load and',
    'the brick only executes after it; switching presets before it loads',
    'silently stays on BUC).',
    '',
    'Honest gaps (from the arena lane HANDOFF + the look-check): no live',
    'perf measurement yet (WM preset ~400 draw calls); texmap covers 94.4%',
    'of triangles (814/866 mesh nodes), 5.6% on PBR fallback (visible as',
    'crumpled beige untextured drapes near the stage); _r/_g/_p maps',
    'unshipped; the Titantron is black in every shot (screen:null — tron',
    'content not wired); the stage area is dark (2K arena lights do not',
    'drive the scene); the crowd is still the procedural PR #177 fans',
    '(real 2K crowd models are the follow-up); a striped object lies on',
    'the mat in all three WM shots (cause untraced); NXT has no stadium',
    'bowl (entrance18 + floor62 only). 2K19, not 2K26. Gitleaks: payload +',
    'new files clean (0 findings); the two HTMLs carry 52 pre-existing',
    'generic-api-key findings from the base branch (lines 30k-40k, base',
    'engine code), 0 new from this PR.',
    '',
    'No deletions. No merges — Mars reviews first.',
  ].join('\n');
  const commitBody = writeJson('commit.json', { message: msg, tree: tree.sha, parents: [baseSha] });
  const commit = gh(['repos/' + REPO + '/git/commits', '-X', 'POST'], commitBody);
  console.log('commit: ' + commit.sha);
  // 5. branch ref (create — the remote branch does not exist yet)
  const refBody = writeJson('ref.json', { ref: 'refs/heads/' + BRANCH, sha: commit.sha });
  const ref = gh(['repos/' + REPO + '/git/refs', '-X', 'POST'], refBody);
  console.log('branch: ' + ref.ref + ' @ ' + ref.object.sha);
  // 6. PR
  const prBody = writeJson('pr.json', {
    title: 'Real 2K19 arenas — BANNON_ARENA_2K brick + payload (RAW/SD/WM/NXT)',
    head: BRANCH,
    base: BASE_BRANCH,
    body: [
      'Mars 2026-11-20: the arena must be built from actual WWE game arena pieces, not procedural substitutes. This lands the real 2K19 arenas.',
      '',
      '## What this does',
      '',
      '- **BANNON_ARENA_2K brick** (append-only: wraps `buildArena` / `buildArenaStage` / `setArenaPreset`, edits no engine code): 4 presets from real 2K19 arena PACs — RAW_2K (stadium29+floor62), SMACKDOWN_2K (stadium22+floor62), WRESTLEMANIA_2K (stadium11+entrance105+ceiling07), NXT_2K (entrance18+floor62).',
      '- **Payload**: 8 GLBs (~40 MB) + 102 ship PNGs + `texmap.json` (94.4% of triangles textured from the real PAC textures) + 8 UE arena JSONs + texture tools.',
      '- **Bowl-transform contract** (open item from PR #177): the brick now exposes `bowlObject` + `getBowlTransform()` — the crowd brick adopts the real bowl matrix instead of finding the group by name.',
      '- **No bowl rotation**: the SmackDown bowl shot proved the 2K stage is already at -Z at rotation 0 (the old "-X opening" claim was wrong) — the proposed -90° rotation was dropped because it would have broken the alignment.',
      '- **Kill switch**: `BANNON_ARENA_2K.setEnabled(false)` (persisted in `localStorage bannon_2k_arena`) — 2K presets fall back to BUC.',
      '',
      '## Proof',
      '',
      '- In-Bannon captures in `docs/arenas/img-2k/` — 8 verified shots (SMACKDOWN_2K 3/3, WRESTLEMANIA_2K 3/3, NXT_2K 2/3), look-checked against real 2K19 arenas. RAW_2K screenshots, the NXT bowl shot, and the procedural baseline shots are still owed, and RAW attach + the kill switch + the bowl-transform contract are NOT live-verified yet: the capture VM kept OOM-killing the browser mid-run and two probe attempts were killed by a VM reboot and a runtime restart before the brick finished loading (load 40–60 throughout). RAW uses the same attach path and GLB format as the three proven presets; the contract edit is additive-only (a getter on the existing group variable) and syntax-verified in both HTMLs; the kill switch is code-reviewed. Live verification of all three is owed as follow-up.',
      '- Capture harness: `tools/harness/capture_2k_arenas.cjs` (canvas readback, not CDP screenshots — CDP times out under VM load; 1200 s brick-wait + fail-fast). The lightweight probe is `tools/harness/probe_killswitch.cjs` (no screenshots).',
      '- Gitleaks: payload + new files clean (0 findings); the two HTMLs carry 52 pre-existing `generic-api-key` findings from the base branch (lines 30k–40k, base engine code), 0 new from this PR.',
      '',
      '## Honest gaps',
      '',
      '- No live perf measurement yet (WM preset ≈400 draw calls).',
      '- Texmap covers 94.4% of triangles; 5.6% on PBR fallback — visible as crumpled beige untextured drapes near the stage. `_r`/`_g`/`_p` maps unshipped.',
      '- The Titantron is BLACK in every shot (preset table has `screen:null` — tron content not wired).',
      '- The stage area is dark (2K arena lights don\'t drive the scene; Bannon\'s lights do).',
      '- The crowd is still the procedural PR #177 fans — the real 2K crowd models replace them (follow-up).',
      '- A black/white striped rectangular object lies on the mat in all three WrestleMania shots — persistent, cause untraced.',
      '- NXT has NO stadium bowl (preset = entrance18 + floor62 only); a long yellow bar spans the frame at stage height.',
      '- 2K19, not 2K26 — 2K26 arenas are a follow-up (gm_construct.cak first) once disk allows.',
      '- No deletions in this PR. No merge — Mars reviews first.',
    ].join('\n'),
  });
  const pr = gh(['repos/' + REPO + '/pulls', '-X', 'POST'], prBody);
  console.log('PR: ' + pr.html_url + ' (#' + pr.number + ')');
  fs.writeFileSync(path.join(WORKDIR, 'LANDING_RESULT.json'), JSON.stringify({ commit: commit.sha, branch: BRANCH, pr: pr.html_url, prNumber: pr.number, files: [...files.keys()] }, null, 2));
  console.log('wrote LANDING_RESULT.json');
}
main().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
