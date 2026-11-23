// Extract inline <script> bodies from an HTML file and syntax-check each
// in-process (new Function parses without running). Reports failing blocks.
const fs = require('fs');
const file = process.argv[2];
const html = fs.readFileSync(file, 'utf8');
// Real <script> tags start at a line beginning; string-contained '<script>'
// (code that generates tags) must not match.
// Skip type="module" blocks too: top-level await is legal there but
// new Function parses as a classic script (pre-existing Rapier loader).
const re = /(?:^|\n)[ \t]*<script(?![^>]*\bsrc=)(?![^>]*type="module")[^>]*>([\s\S]*?)<\/script>/gi;
let m, n = 0, failed = 0;
while ((m = re.exec(html)) !== null) {
  n++;
  const body = m[1];
  if (!body.trim()) continue;
  try {
    new Function(body);
  } catch (e) {
    failed++;
    console.log('BLOCK ' + n + ' FAILED (html offset ~' + m.index + '): ' + String(e.message).split('\n').slice(0, 4).join(' | '));
    if (failed >= 5) break;
  }
}
console.log(file.split('/').pop() + ': ' + n + ' script blocks, ' + failed + ' failed');
process.exit(failed ? 1 : 0);
