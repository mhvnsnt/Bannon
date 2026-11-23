// GitHub API helper for the roster-select lane.
// Reads PAT from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
// NEVER prints the token. Usage: node gh.cjs <method> <path> [json-body-file]
// Output: response body to stdout. Exit non-zero on HTTP error.
const fs = require('fs');
const path = require('path');
const https = require('https');

const envPath = path.join(process.env.HOME, 'workspace/mpersona-scaffold/.env');
const env = fs.readFileSync(envPath, 'utf8');
const m = env.match(/^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$/m);
if (!m) { console.error('PAT not found in .env'); process.exit(2); }
const TOKEN = m[1].trim().replace(/^["']|["']$/g, '');

const method = process.argv[2] || 'GET';
const apiPath = process.argv[3];
if (!apiPath) { console.error('usage: node gh.cjs <method> <path> [body-file]'); process.exit(2); }
let body = null;
if (process.argv[4]) body = fs.readFileSync(process.argv[4], 'utf8');

const req = https.request({
  hostname: 'api.github.com',
  path: apiPath,
  method,
  headers: {
    'Authorization': 'Bearer ' + TOKEN,
    'Accept': 'application/vnd.github+json',
    'User-Agent': 'bannon-roster-select-lane',
    'X-GitHub-Api-Version': '2022-11-28',
    ...(body ? { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(body) } : {}),
  },
}, (res) => {
  let data = '';
  res.on('data', (c) => { data += c; });
  res.on('end', () => {
    process.stdout.write(data);
    if (res.statusCode >= 400) {
      console.error('\nHTTP ' + res.statusCode + ' for ' + method + ' ' + apiPath);
      process.exit(1);
    }
  });
});
req.on('error', (e) => { console.error('request error:', e.message); process.exit(1); });
if (body) req.write(body);
req.end();
