// land_followup.cjs — follow-up commit onto an EXISTING branch via the Git Data API.
// Adapted from land_via_api.cjs (staged-landings lane, PRs #181/#182).
// Pattern: blobs (base64) -> tree (base_tree = branch head's tree) ->
// commit (parent = branch head) -> PATCH branch ref (branch already exists).
// NO PR creation — the existing PR picks the commit up.
// Usage: GH_TOKEN=... node land_followup.cjs <config.json>
//   config: { branch, stage, files[], commitMessage, resultFile }
// GH_TOKEN is read from the environment; never printed, never logged.
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const REPO = 'mhvnsnt/Bannon';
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
  console.log('payload: ' + files.length + ' files -> existing branch ' + BRANCH);
  for (const f of files){
    const p = path.join(STAGE, f);
    if (!fs.existsSync(p)){ console.error('ABORT: missing staged file ' + f); process.exit(1); }
    console.log('  ' + f + ' (' + fs.statSync(p).size + ' B)');
  }
  // 1. branch head + tree (re-verified at landing time)
  const headRef = gh(['repos/' + REPO + '/git/ref/heads/' + BRANCH]);
  const headSha = headRef.object.sha;
  console.log('branch head: ' + BRANCH + ' @ ' + headSha);
  if (cfg.expectedHead && headSha !== cfg.expectedHead){
    console.error('ABORT: head moved since staging — expected ' + cfg.expectedHead + ', got ' + headSha);
    process.exit(1);
  }
  const headCommit = gh(['repos/' + REPO + '/git/commits/' + headSha]);
  const baseTree = headCommit.tree.sha;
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
  // 4. commit (parent = current branch head)
  const commitBody = writeJson('commit.json', { message: cfg.commitMessage, tree: tree.sha, parents: [headSha] });
  const commit = gh(['repos/' + REPO + '/git/commits', '-X', 'POST'], commitBody);
  console.log('commit: ' + commit.sha);
  // 5. PATCH the existing branch ref to the new commit (force=false — fast-forward only)
  const refBody = writeJson('ref-update.json', { sha: commit.sha, force: false });
  const ref = gh(['repos/' + REPO + '/git/refs/heads/' + BRANCH, '-X', 'PATCH'], refBody);
  console.log('branch updated: ' + ref.ref + ' @ ' + ref.object.sha);
  const result = { prevHead: headSha, baseTree, commit: commit.sha, tree: tree.sha, branch: BRANCH, files, blobShas };
  const outName = cfg.resultFile || ('LANDING_RESULT_' + BRANCH.replace(/\//g, '_') + '-followup.json');
  fs.writeFileSync(path.join(__dirname, outName), JSON.stringify(result, null, 2));
  console.log('wrote ' + outName);
}
main().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
