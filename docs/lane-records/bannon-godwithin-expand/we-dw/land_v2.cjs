// land_v2.cjs — land_via_api.cjs adapted for the STACKED v2 PR (Stream 4).
// Same pattern: blobs -> tree -> commit -> branch ref -> PR.
// Difference: config may set `baseCommit` (a full SHA) to use as the parent commit
// instead of the muse/web-upgrade branch head. The PR base stays muse/web-upgrade.
// Usage: GH_TOKEN=... node land_v2.cjs <config.json>
//   config: { branch, stage, files[], commitMessage, prTitle, prBody, baseCommit?,
//             baseCommitBranch? (verified to match baseCommit before landing) }
// GH_TOKEN is read from the environment; never printed, never logged.
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
const BASE_BRANCH = 'muse/web-upgrade';
const TMP = path.resolve(__dirname, '.api-tmp');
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

async function main(){
  if (!process.env.GH_TOKEN){ console.error('ABORT: GH_TOKEN not set'); process.exit(1); }
  const cfgPath = process.argv[2];
  if (!cfgPath || !fs.existsSync(cfgPath)){ console.error('ABORT: config json required'); process.exit(1); }
  const cfg = JSON.parse(fs.readFileSync(cfgPath, 'utf8'));
  const STAGE = cfg.stage;
  const BRANCH = cfg.branch;
  const files = cfg.files;
  console.log('payload: ' + files.length + ' files -> branch ' + BRANCH);
  for (const f of files){
    const p = path.join(STAGE, f);
    if (!fs.existsSync(p)){ console.error('ABORT: missing staged file ' + f); process.exit(1); }
    console.log('  ' + f + ' (' + fs.statSync(p).size + ' B)');
  }
  // 1. base commit + tree (re-verified at landing time).
  // Stacked PR: parent is cfg.baseCommit (the v1 branch head), NOT web-upgrade.
  // If baseCommitBranch is given, verify the branch still points at it.
  let baseSha;
  if (cfg.baseCommit) {
    baseSha = cfg.baseCommit;
    if (cfg.baseCommitBranch) {
      const chk = gh(['repos/' + REPO + '/git/ref/heads/' + cfg.baseCommitBranch]);
      if (chk.object.sha !== baseSha) {
        console.error('ABORT: ' + cfg.baseCommitBranch + ' moved: expected ' + baseSha + ', is ' + chk.object.sha);
        process.exit(1);
      }
      console.log('base branch ' + cfg.baseCommitBranch + ' confirmed @ ' + baseSha);
    }
  } else {
    const baseRef = gh(['repos/' + REPO + '/git/ref/heads/' + BASE_BRANCH]);
    baseSha = baseRef.object.sha;
  }
  console.log('base: ' + (cfg.baseCommitBranch || BASE_BRANCH) + ' @ ' + baseSha);
  const baseCommit = gh(['repos/' + REPO + '/git/commits/' + baseSha]);
  const baseTree = baseCommit.tree.sha;
  console.log('base tree: ' + baseTree);
  // 2. blobs (base64 — gh api -f content=@file does NOT expand @file)
  const treeEntries = [];
  const blobShas = {};
  for (const f of files){
    const buf = fs.readFileSync(path.join(STAGE, f));
    const body = writeJson('blob.json', { content: buf.toString('base64'), encoding: 'base64' });
    const blob = gh(['repos/' + REPO + '/git/blobs', '-X', 'POST'], body);
    treeEntries.push({ path: f, mode: '100644', type: 'blob', sha: blob.sha });
    blobShas[f] = blob.sha;
    console.log('blob ' + f + ' -> ' + blob.sha.slice(0, 12));
  }
  // 3. tree
  const treeBody = writeJson('tree.json', { base_tree: baseTree, tree: treeEntries });
  const tree = gh(['repos/' + REPO + '/git/trees', '-X', 'POST'], treeBody);
  console.log('tree: ' + tree.sha);
  // 4. commit
  const commitBody = writeJson('commit.json', { message: cfg.commitMessage, tree: tree.sha, parents: [baseSha] });
  const commit = gh(['repos/' + REPO + '/git/commits', '-X', 'POST'], commitBody);
  console.log('commit: ' + commit.sha);
  // 5. branch ref (create — the remote branch must not exist yet)
  const refBody = writeJson('ref.json', { ref: 'refs/heads/' + BRANCH, sha: commit.sha });
  const ref = gh(['repos/' + REPO + '/git/refs', '-X', 'POST'], refBody);
  console.log('branch: ' + ref.ref + ' @ ' + ref.object.sha);
  // 6. PR
  const prBody = writeJson('pr.json', {
    title: cfg.prTitle,
    head: BRANCH,
    base: BASE_BRANCH,
    body: cfg.prBody,
  });
  const pr = gh(['repos/' + REPO + '/pulls', '-X', 'POST'], prBody);
  console.log('PR: ' + pr.html_url + ' (#' + pr.number + ')');
  const result = { base: baseSha, baseTree, commit: commit.sha, tree: tree.sha, branch: BRANCH, pr: pr.html_url, prNumber: pr.number, files, blobShas };
  fs.writeFileSync(path.join(__dirname, 'LANDING_RESULT_' + BRANCH.replace(/\//g, '_') + '.json'), JSON.stringify(result, null, 2));
  console.log('wrote LANDING_RESULT_' + BRANCH.replace(/\//g, '_') + '.json');
}
main().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
