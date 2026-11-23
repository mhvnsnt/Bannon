// download_deploy_files.cjs — fetch the 748 changed deploy-path files at
// cbcc3746 (merge of #333) via the raw contents API, 8-way parallel, into
// ./deploy_stage/ mirroring the repo tree. Retries failures once.
// Usage: GH_TOKEN=... node download_deploy_files.cjs
const fs = require('fs');
const path = require('path');

const SHA = 'cbcc37466ba0ff2625c975b6c2f410cf9aa3c0cb';
const REPO = 'mhvnsnt/Bannon';
const LIST = path.join(__dirname, 'deploy_files.txt');
const OUT = path.join(__dirname, 'deploy_stage');
const CONCURRENCY = 8;

const files = fs.readFileSync(LIST, 'utf8').split('\n').map(s => s.trim()).filter(Boolean);
console.log('files to fetch:', files.length);

async function fetchOne(rel) {
  const url = `https://api.github.com/repos/${REPO}/contents/${rel.split('/').map(encodeURIComponent).join('/')}?ref=${SHA}`;
  for (let attempt = 0; attempt < 2; attempt++) {
    const res = await fetch(url, {
      headers: { Authorization: `Bearer ${process.env.GH_TOKEN}`, Accept: 'application/vnd.github.raw', 'User-Agent': 'deform-fix-deploy' },
    });
    if (!res.ok) {
      if (attempt === 1) throw new Error(`HTTP ${res.status} for ${rel}`);
      await new Promise(r => setTimeout(r, 2000));
      continue;
    }
    const buf = Buffer.from(await res.arrayBuffer());
    if (buf.length === 0) throw new Error(`empty body for ${rel}`);
    const dest = path.join(OUT, rel);
    fs.mkdirSync(path.dirname(dest), { recursive: true });
    fs.writeFileSync(dest, buf);
    return buf.length;
  }
}

(async () => {
  let done = 0, bytes = 0;
  const failed = [];
  let idx = 0;
  async function worker() {
    while (idx < files.length) {
      const rel = files[idx++];
      try { bytes += await fetchOne(rel); }
      catch (e) { failed.push(rel + ' :: ' + e.message); }
      done++;
      if (done % 100 === 0) console.log(`... ${done}/${files.length} (${(bytes / 1048576).toFixed(0)} MB)`);
    }
  }
  await Promise.all(Array.from({ length: CONCURRENCY }, worker));
  console.log(`DONE: ${done - failed.length}/${files.length} ok, ${(bytes / 1048576).toFixed(1)} MB`);
  if (failed.length) { console.log('FAILED:'); failed.forEach(f => console.log('  ' + f)); fs.writeFileSync(path.join(__dirname, 'deploy_download_failed.txt'), failed.join('\n')); process.exit(1); }
})();
