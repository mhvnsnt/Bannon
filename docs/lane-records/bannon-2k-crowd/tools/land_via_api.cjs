// land_via_api.cjs — lands the 2K-crowd-default lane via the Git Data API.
// WHY: NO-SPARSE-COMMIT LAW — the clone is sparse/partial, so no commit is
// made from it. This script builds the commit from verified tree SHAs:
//   blobs (base64) -> tree (base_tree = base commit's tree) -> commit
//   -> create branch ref -> create PR.
// It reads the file contents from the APPLIED clone (the apply script already
// ran there) but commits NOTHING from the clone itself.
// Usage: GH_TOKEN=... node land_via_api.cjs [repo-dir]
//   (GH_TOKEN is read from the environment; the caller sources it from
//   ~/workspace/mpersona-scaffold/.env — never printed, never logged.)
// Requires: gh CLI (uses `gh api` with GH_TOKEN).
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
const BASE_BRANCH = 'muse/web-upgrade';
const BRANCH = 'muse/web-upgrade-2kcrowd';
const CLONE = process.argv[2] || path.resolve(__dirname, 'repo');
const TMP = path.resolve(__dirname, '.api-tmp');
fs.mkdirSync(TMP, { recursive: true });

function gh(args, inputFile){
  const a = ['api', ...args];
  if (inputFile) a.push('--input', inputFile);
  const out = execFileSync('gh', a, { encoding: 'utf8', maxBuffer: 64 * 1024 * 1024, env: process.env });
  return JSON.parse(out);
}
function writeJson(name, obj){
  const p = path.join(TMP, name);
  fs.writeFileSync(p, JSON.stringify(obj));
  return p;
}

// The PR payload. Paths are repo-relative; `local` is the path in the clone
// (or the workdir for files not yet copied into the clone).
function manifest(){
  const files = [
    'BANNON_v150.html',
    'BANNON_v150.src.html',
    'tools/harness/crowd_2k_capture.cjs',
    'tools/harness/crowd-2k/standalone_template.html',
    'tools/harness/crowd-2k/capture_standalone.cjs',
    'tools/harness/crowd-2k/README.md',
    'docs/crowd/CROWD_SOURCE.md',
    'docs/crowd/WORKLOG.md',
  ];
  // evidence: everything under docs/crowd/evidence/ in the clone
  const evDir = path.join(CLONE, 'docs/crowd/evidence');
  if (fs.existsSync(evDir)){
    fs.readdirSync(evDir).sort().forEach(f => {
      if (f.endsWith('.png') || f === 'metrics.json') files.push('docs/crowd/evidence/' + f);
    });
  }
  return files;
}

async function main(){
  if (!process.env.GH_TOKEN){ console.error('ABORT: GH_TOKEN not set'); process.exit(1); }
  const files = manifest();
  console.log('payload: ' + files.length + ' files');
  for (const f of files){
    const p = path.join(CLONE, f);
    if (!fs.existsSync(p)){ console.error('ABORT: missing local file ' + f); process.exit(1); }
    console.log('  ' + f + ' (' + fs.statSync(p).size + ' B)');
  }
  // 1. base commit + tree
  const baseRef = gh(['repos/' + REPO + '/git/ref/heads/' + BASE_BRANCH]);
  const baseSha = baseRef.object.sha;
  console.log('base: ' + BASE_BRANCH + ' @ ' + baseSha);
  const baseCommit = gh(['repos/' + REPO + '/git/commits/' + baseSha]);
  const baseTree = baseCommit.tree.sha;
  console.log('base tree: ' + baseTree);
  // 2. blobs (base64 — the AGENTS.md gotcha: gh api -f content=@file does NOT expand)
  const treeEntries = [];
  for (const f of files){
    const buf = fs.readFileSync(path.join(CLONE, f));
    const body = writeJson('blob.json', { content: buf.toString('base64'), encoding: 'base64' });
    const blob = gh(['repos/' + REPO + '/git/blobs', '-X', 'POST'], body);
    treeEntries.push({ path: f, mode: '100644', type: 'blob', sha: blob.sha });
    console.log('blob ' + f + ' -> ' + blob.sha.slice(0, 12));
  }
  // 3. tree
  const treeBody = writeJson('tree.json', { base_tree: baseTree, tree: treeEntries });
  const tree = gh(['repos/' + REPO + '/git/trees', '-X', 'POST'], treeBody);
  console.log('tree: ' + tree.sha);
  // 4. commit
  const msg = [
    '2K crowd is the default — KayKit opt-in, entrance ramp clear',
    '',
    'Mars 2026-11-20: the KayKit crowd is NOT the default anymore. The 2K',
    'crowd (BANNON_CROWD_2K v1.1.0) is the default in every arena; KayKit is',
    'an opt-in via the crowd picker (play menu + pause menu) or',
    'BANNON_CROWD_MODE=\'kaykit\'.',
    '',
    'Layout fix: Bannon\'s stage + ramp are at -Z (buildArenaStage), but the',
    'old crowd, the KayKit front row and the v1.0 brick all guarded +Z — two',
    'KayKit skeletons stood ON the ramp. v1.1.0 faces the bowl\'s stage gap',
    'at -Z, keeps the floor-seat corridor clear along the stage direction,',
    'flips the old crowd\'s corridor rule to -Z (1-line engine fix, both',
    'HTML files), and moves the KayKit slots off the ramp (brick-side).',
    'Deterministic ramp check: 0 fans/instances/slots in the entrance',
    'corridor in every harness shot (see docs/crowd/evidence/metrics.json).',
    '',
    'Crowd source: procedural seated humanoid fans on the REAL 2K19 bowl',
    'profiles (measured from arstadium00029/00022/00011) — the lightest',
    'option that looks like a 2K crowd (54 KB brick, zero asset downloads).',
    'Real 2K26 crowd geometry is disk-blocked; 2K19 PACs have no crowd',
    'people. Numbers in docs/crowd/CROWD_SOURCE.md.',
    '',
    'PR #171 hook: registers window.BANNON_2K_CROWD.init(arenaGroup) so',
    'KayKit delegates when the mode is \'2k\'. Without PR #171 the brick\'s',
    'own wraps do the same job.',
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
    title: '2K crowd is the default — KayKit opt-in, entrance ramp clear',
    head: BRANCH,
    base: BASE_BRANCH,
    body: [
      'Mars 2026-11-20: the KayKit crowd is NOT the default anymore. The 2K crowd is the default in every arena; KayKit stays as an option.',
      '',
      '## What this does',
      '',
      '- **2K crowd default**: `BANNON_CROWD_2K` v1.1.0 is on in every arena (mode-based, no arena-name gate). `window.BANNON_CROWD_MODE` defaults to `\'2k\'`, persisted in `localStorage bannon_crowd_mode`.',
      '- **KayKit opt-in**: crowd picker (play-menu tile + pause-menu button, same pattern as the UI themes picker) or `setCrowdMode(\'kaykit\')`. Never during a live match.',
      '- **Entrance ramp clear**: Bannon\'s stage + ramp are at **-Z** (`buildArenaStage`), but the old crowd, the KayKit front row and the v1.0 brick all guarded +Z — two KayKit skeletons stood ON the ramp. Fixed all three: bowl gap faces -Z, floor corridor follows the stage direction, old crowd\'s corridor rule flipped to -Z (1-line engine fix, both HTML files), KayKit slots moved off the ramp (brick-side, version-agnostic).',
      '- **PR #171 hook**: registers `window.BANNON_2K_CROWD.init(arenaGroup)` so KayKit delegates when the mode is `\'2k\'`. Without PR #171 the brick\'s own wraps do the same job.',
      '- **Arena-lane workaround**: the ARENA lane never implemented the bowl-transform contract, so the brick finds the arena group by name (`BANNON_2K_<PRESET>`) and adopts its world matrix.',
      '',
      '## Crowd source (why procedural fans on the real 2K19 bowl)',
      '',
      'Full evaluation in `docs/crowd/CROWD_SOURCE.md`. Short version: real 2K26 crowd geometry is disk-blocked (CAKs unextracted), 2K19 PACs contain no crowd people (only `crowdseats` textures), and 2K20–2K25 are the same problem. The chosen source — procedural seated humanoid fans on the measured 2K19 bowl profiles — is the lightest option that looks like a 2K crowd: 54 KB brick, zero asset downloads, tens of instanced draw calls.',
      '',
      '## Proof',
      '',
      '- Harness screenshots + `metrics.json` in `docs/crowd/evidence/` (standalone harness, real 2K19 bowl GLBs, Three r128). Wide + entrance + ramp views; the entrance views show the ramp clear.',
      '- Deterministic ramp check: 0 fans/instances/slots in the entrance corridor in every after shot.',
      '- In-Bannon verification script: `tools/harness/crowd_2k_capture.cjs` (runs after this lands).',
      '',
      '## Notes for the coordinator',
      '',
      '- The ARENA lane should consider rotating its bowl -90° so the 2K entrance faces -Z like Bannon\'s own stage (it attaches at rotation 0, opening at -X). The crowd works around it; the arena lane owns the fix.',
      '- Real 2K26 crowd geometry is a follow-up for when the CAKs are extracted.',
      '- No deletions in this PR. No merge — Mars reviews first.',
    ].join('\n'),
  });
  const pr = gh(['repos/' + REPO + '/pulls', '-X', 'POST'], prBody);
  console.log('PR: ' + pr.html_url + ' (#' + pr.number + ')');
  fs.writeFileSync(path.join(__dirname, 'LANDING_RESULT.json'), JSON.stringify({ commit: commit.sha, branch: BRANCH, pr: pr.html_url, prNumber: pr.number, files }, null, 2));
  console.log('wrote LANDING_RESULT.json');
}
main().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
