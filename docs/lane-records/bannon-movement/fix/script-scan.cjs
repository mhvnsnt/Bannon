// script-scan.cjs — find the REAL <script> blocks in a big HTML file using the
// HTML tokenizer's script-data state machine (DATA / SCRIPT_DATA /
// SCRIPT_ESCAPED / SCRIPT_DOUBLE_ESCAPED). The double-escaped trap: a block
// containing "<!--" followed by "<script" swallows the next "</script>" as
// text, so later blocks (incl. an appended brick) get eaten as script text.
const fs = require('fs');
const file = process.argv[2];
const s = fs.readFileSync(file, 'utf8');
const n = s.length;
function tagAt(i, name){
  // returns length of the tag open "<name" if s[i..] starts a tag with that name
  // (followed by whitespace, '/', or '>'), else 0. Case-insensitive.
  if (s[i] !== '<') return 0;
  const sub = s.slice(i + 1, i + 1 + name.length).toLowerCase();
  if (sub !== name) return 0;
  const c = s[i + 1 + name.length];
  if (c === ' ' || c === '\t' || c === '\n' || c === '\r' || c === '/' || c === '>') return 1 + name.length;
  return 0;
}
function closeAt(i){
  // "</script" followed by ws/'/'/'>'
  if (s[i] !== '<' || s[i + 1] !== '/') return 0;
  const sub = s.slice(i + 2, i + 2 + 6).toLowerCase();
  if (sub !== 'script') return 0;
  const c = s[i + 8];
  if (c === ' ' || c === '\t' || c === '\n' || c === '\r' || c === '/' || c === '>') return 8;
  return 0;
}
function lineOf(pos){ return s.slice(0, pos).split('\n').length; }

let state = 'DATA';
let blocks = [];
let cur = null;
let events = [];
let i = 0;
while (i < n){
  if (state === 'DATA'){
    const t = tagAt(i, 'script');
    if (t){
      // find the end of the opening tag '>'
      const gt = s.indexOf('>', i);
      if (gt === -1) break;
      cur = { start: i, startLine: lineOf(i), openTag: s.slice(i, gt + 1).slice(0, 120) };
      state = 'SCRIPT_DATA';
      i = gt + 1;
      continue;
    }
    i++;
  } else if (state === 'SCRIPT_DATA'){
    if (s.startsWith('<!--', i)){ state = 'SCRIPT_ESCAPED'; events.push({ at: lineOf(i), what: 'enter ESCAPED (<!--)' }); i += 4; continue; }
    const c = closeAt(i);
    if (c){
      const gt = s.indexOf('>', i);
      cur.end = gt + 1; cur.endLine = lineOf(i);
      blocks.push(cur); cur = null;
      state = 'DATA';
      i = gt + 1;
      continue;
    }
    i++;
  } else if (state === 'SCRIPT_ESCAPED'){
    const t = tagAt(i, 'script');
    if (t){ state = 'SCRIPT_DOUBLE_ESCAPED'; events.push({ at: lineOf(i), what: 'enter DOUBLE-ESCAPED (<script inside <!--)' }); i += t; continue; }
    if (s.startsWith('-->', i)){ state = 'SCRIPT_DATA'; i += 3; continue; }
    const c = closeAt(i);
    if (c){
      const gt = s.indexOf('>', i);
      cur.end = gt + 1; cur.endLine = lineOf(i);
      blocks.push(cur); cur = null;
      state = 'DATA';
      i = gt + 1;
      continue;
    }
    i++;
  } else { // SCRIPT_DOUBLE_ESCAPED
    const c = closeAt(i);
    if (c){ state = 'SCRIPT_ESCAPED'; events.push({ at: lineOf(i), what: 'double-escaped </script> SWALLOWED (pop to ESCAPED)' }); i += c; continue; }
    if (s.startsWith('-->', i)){ state = 'SCRIPT_DATA'; events.push({ at: lineOf(i), what: '--> in DOUBLE-ESCAPED (pop to SCRIPT_DATA)' }); i += 3; continue; }
    i++;
  }
}
console.log('real script blocks found:', blocks.length);
console.log('final state:', state, cur ? ('(UNCLOSED block started line ' + cur.startLine + ')') : '');
console.log('events:', JSON.stringify(events, null, 1));
console.log('--- last 5 blocks ---');
for (const b of blocks.slice(-5)){
  const body = s.slice(b.start, Math.min(b.end, b.start + 200)).replace(/\n/g, ' ');
  console.log('lines ' + b.startLine + '-' + b.endLine + ' openTag=' + JSON.stringify(b.openTag) + ' head=' + JSON.stringify(body.slice(0, 160)));
}
// Is the MOVEMENT brick a real block?
const mv = blocks.find(b => s.slice(b.start, b.end).includes('BANNON_MOVEMENT — BEGIN'));
console.log('MOVEMENT brick is a real script block:', !!mv, mv ? ('lines ' + mv.startLine + '-' + mv.endLine) : '');
if (!mv){
  // which block contains the brick text?
  const pos = s.indexOf('BANNON_MOVEMENT — BEGIN');
  const host = blocks.find(b => pos > b.start && pos < b.end);
  console.log('brick text is INSIDE block lines', host ? (host.startLine + '-' + host.endLine) : 'none (outside all blocks?!)');
  if (host) console.log('host openTag:', JSON.stringify(host.openTag));
}
