// inject.cjs — inject the BANNON_GODWITHIN_ROSTER_SELECT brick into a Bannon HTML file,
// PR #186 style: a one-line HTML comment + <script> block before </html>.
// Usage: node inject.cjs <input-html> <output-html>
// Fails (exit 1) if the input already contains the brick or lacks the expected tail.
const fs = require('fs');
const path = require('path');

const BRICK_PATH = path.join(__dirname, 'tools/godwithin-roster-select/BANNON_GODWITHIN_ROSTER_SELECT.js');
const MARKER = 'BANNON_GODWITHIN_ROSTER_SELECT';

const [input, output] = process.argv.slice(2);
if (!input || !output) { console.error('usage: node inject.cjs <input-html> <output-html>'); process.exit(2); }

const html = fs.readFileSync(input, 'utf8');
if (html.includes(MARKER)) { console.error('FAIL: input already contains ' + MARKER); process.exit(1); }
if (!html.endsWith('</html>\n') && !html.endsWith('</html>')) {
  console.error('FAIL: unexpected tail (expected file to end with </html>)'); process.exit(1);
}
const brick = fs.readFileSync(BRICK_PATH, 'utf8').replace(/\s+$/, '');
const block = '<!-- BANNON_GODWITHIN_ROSTER_SELECT v1.0.0 — God Within: pick anybody to be (whole roster + all 200 CAW slots). See docs/GOD_WITHIN_ROSTER_SELECT.md. Kill switch: window.BANNON_GODWITHIN_ROSTER_SELECT_ENABLED=false -->\n' +
  '<script>\n' + brick + '\n</script>\n\n';
const idx = html.lastIndexOf('</html>');
const out = html.slice(0, idx) + block + html.slice(idx);
fs.mkdirSync(path.dirname(output), { recursive: true });
fs.writeFileSync(output, out);
console.log('injected ' + MARKER + ' into ' + output + ' (' + out.length + ' bytes, +' + (out.length - html.length) + ')');
