'use strict';
// Build compact Tier 0 / Tier 2-3 registries from the decoded .jsfb JSONs.
// Every semantic label is either VERIFIED by a join (stated with hit rate)
// or left as a raw field index with no invented meaning.
// Usage: node build-registries.js [--write]   (no flag = stats only)
const fs = require('node:fs');
const path = require('node:path');
const W = '/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/';
const D = W + 'decoded/';
const OUT = W + 'payload/';
const WRITE = process.argv.includes('--write');
const load = (n) => JSON.parse(fs.readFileSync(D + n, 'utf8'));
const profile = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-2k26-movesets/out/profile_charids.json', 'utf8'));
const profileSet = new Set(profile);
const titanReg = JSON.parse(fs.readFileSync(W + 'sweep-ref/wwe2k26-charid-names.json', 'utf8'));
const entrReg = JSON.parse(fs.readFileSync(W + 'sweep-ref/wwe2k26-entrance-registry.json', 'utf8'));
// charId -> titantron slug (from sweep registry)
const titanById = {};
{
  const chars = titanReg.characters || {};
  for (const [id, v] of Object.entries(chars)) titanById[id] = typeof v === 'string' ? v : (v.name || v.slug || null);
}
const motions80 = new Set([6185,6204,6291,6323,6331,6368,6406,6460,6470,6502,6594,6628,6633,6707,6816,7000,7006,7007,7008,7009,7200,7204,7206,7500,7800,7810,8000,8001,8002,8003,8004,8005,8020,8021,8031,8040,8041,8052,8054,8060,8062,8100,8102,8300,8301,8305,8306,8401,8402,8403,8404,8405,8406,8407,8408,8409,8410,8411,8412,8700,8701,8702,8703,8705,8707,8712,8714,8750,8800,8802,8805,8810,9204,9228,9368,9409,9435,9460,9502,9700]);
// non-move motion ids from the sweep entrance registry
const nonmoveIds = new Set();
{
  const nm = entrReg.non_move_motions || entrReg.nonMoveMotions || [];
  for (const m of nm) { const id = m.id ?? m.motion_id ?? m[0]; if (typeof id === 'number') nonmoveIds.add(id); }
  const mm = entrReg.motions || [];
  for (const m of mm) { const id = m.id ?? m[0]; if (typeof id === 'number') nonmoveIds.add(id); }
}
function val(f) {
  if (!f) return null;
  if (f.u32 !== undefined) return f.u32;
  if (f.u16 !== undefined) return f.u16;
  if (f.u8 !== undefined) return f.u8;
  if (f.u64 !== undefined) return f.u64;
  if (f.str !== undefined) return f.str;
  if (f.hex !== undefined) return { hex: f.hex };
  return null;
}
function scal(f) { const v = val(f); return (v && typeof v === 'object') ? null : v; }
function recScalars(r) {
  const o = {};
  for (const [k, f] of Object.entries(r.fields || {})) {
    if (f.vecTables) o[k] = { vec: f.vecTables.count };
    else if (f.table) o[k] = { table: Object.keys(f.table.fields || {}).length };
    else o[k] = scal(f);
  }
  return o;
}
function hitRate(recs, field, set) {
  let hit = 0, n = 0;
  for (const r of recs) { const v = scal(r.fields[field]); if (typeof v === 'number') { n++; if (set.has(v)) hit++; } }
  return `${hit}/${n}`;
}
function secs(root) {
  const out = {};
  for (const [k, v] of Object.entries(root.fields || {})) {
    if (v && v.table && v.table.fields && v.table.fields.f0 && v.table.fields.f0.vecTables) out[k] = v.table.fields.f0.vecTables.records;
    else if (v && v.vecTables) out[k] = v.vecTables.records;
    else out[k] = null;
  }
  return out;
}
const stats = [];
const S = (...a) => { const s = a.join(' '); stats.push(s); console.log(s); };

/* ================= ENTRANCE ================= */
const ent = load('Entrances_EntranceListData.jsfb.json');
const es = secs(ent.root);
S('ENT f1/f2/f3 counts:', es.f1.length, es.f2.length, es.f3.length);
// value-equality (ignore walker representation diffs)
const sig = (recs) => recs.map((r) => Object.entries(r.fields || {}).map(([k, f]) => `${k}=${scal(f)}`).join(',')).join(';');
S('ENT f1==f2 values:', sig(es.f1) === sig(es.f2), '| f2==f3:', sig(es.f2) === sig(es.f3));
S('ENT f8 f4 in profile charIds:', hitRate(es.f8, 'f4', profileSet), '| f5:', hitRate(es.f8, 'f5', profileSet), '| f8:', hitRate(es.f8, 'f8', profileSet));
S('ENT f8 f0 distinct:', new Set(es.f8.map((r) => scal(r.fields.f0))).size, 'of', es.f8.length);
S('ENT f7 f0 in 80-motions:', hitRate(es.f7, 'f0', motions80), '| f7 f0 in nonmove:', hitRate(es.f7, 'f0', nonmoveIds));
S('ENT f4 f0 in profile:', hitRate(es.f4, 'f0', profileSet), '| f6 f0 in profile:', hitRate(es.f6, 'f0', profileSet), '| f6 f7 in profile:', hitRate(es.f6, 'f7', profileSet));

/* ================= VICTORY ================= */
const vic = load('Entrances_VictoryListData.jsfb.json');
const vrecs = vic.root.fields.f0.table.fields.f0.vecTables.records;
S('VIC f4 in 80-motions:', hitRate(vrecs, 'f4', motions80), '| in nonmove:', hitRate(vrecs, 'f4', nonmoveIds));
S('VIC f5 in 80-motions:', hitRate(vrecs, 'f5', motions80), '| in nonmove:', hitRate(vrecs, 'f5', nonmoveIds));
S('VIC f6 in 80:', hitRate(vrecs, 'f6', motions80), '| f7 in 80:', hitRate(vrecs, 'f7', motions80), '| f8 in 80:', hitRate(vrecs, 'f8', motions80));
S('VIC f9 in profile:', hitRate(vrecs, 'f9', profileSet));
// f0 overlap entrance f8 <-> victory
const e8f0 = new Set(es.f8.map((r) => scal(r.fields.f0)));
const vf0 = new Set(vrecs.map((r) => scal(r.fields.f0)));
const inter = [...vf0].filter((x) => e8f0.has(x));
S('VIC f0 keys:', vf0.size, '| ENT f8 f0 keys:', e8f0.size, '| overlap:', inter.length);

/* ================= TRON ================= */
const tron = load('Entrances_SuperStarTronSetup.jsfb.json');
const trecs = tron.root.fields.f0.vecTables.records;
const nonPat = trecs.map((r) => scal(r.fields.f5)).filter((s) => typeof s === 'string' && !/^ent_\d{4}_0_0$/.test(s));
S('TRON non-pattern f5 strings:', nonPat.length, JSON.stringify(nonPat.slice(0, 12)));
S('TRON f0 in profile:', hitRate(trecs, 'f0', profileSet), '| f1 in profile:', hitRate(trecs, 'f1', profileSet));
// is f1 == the NNNN in ent_NNNN_0_0?
let f1match = 0, f1n = 0;
for (const r of trecs) {
  const s = scal(r.fields.f5), f1 = scal(r.fields.f1);
  if (typeof s === 'string' && typeof f1 === 'number') { f1n++; const m = s.match(/^ent_(\d{4})_/); if (m && Number(m[1]) === f1) f1match++; }
}
S('TRON f1 == ent_NNNN number:', f1match, '/', f1n);
// f6..f12: are they f1*100?
let f6match = 0, f6n = 0;
for (const r of trecs) {
  const f1 = scal(r.fields.f1), f6 = scal(r.fields.f6);
  if (typeof f1 === 'number' && typeof f6 === 'number') { f6n++; if (f6 === f1 * 100) f6match++; }
}
S('TRON f6 == f1*100:', f6match, '/', f6n);

/* ================= TEAMS ================= */
const teams = load('Stable_TeamsTable.jsfb.json');
const tmrecs = teams.root.fields.f0.vecTables.records;
let memberHit = 0, memberN = 0;
const teamOut = [];
for (const r of tmrecs) {
  const teamId = scal(r.fields.f0);
  const inner = r.fields.f1 && r.fields.f1.table;
  if (!inner) { teamOut.push({ id: teamId, members: [] }); continue; }
  const f2 = inner.fields.f2;
  const members = [];
  if (f2 && f2.vecTables) {
    for (const m of f2.vecTables.records) {
      const cid = m && m.fields ? scal(m.fields.f0) : null;
      const flag = m && m.fields ? scal(m.fields.f1) : null;
      if (typeof cid === 'number') { memberN++; if (profileSet.has(cid)) memberHit++; }
      members.push([cid, flag]);
    }
  }
  teamOut.push({ id: teamId, members });
}
S('TEAMS members in profile charIds:', memberHit, '/', memberN);

/* ================= MATCH CREATOR ================= */
const mc = load('MatchCreator_MatchCreatorTables.jsfb.json');
const mroot = mc.root.fields;
const getVec = (k) => mroot[k].table.fields.f0.vecTables.records;
const subCounts = (recs) => {
  const c = {};
  for (const r of recs) { const n = r.fields.f0.vecTables.count; c[n] = (c[n] || 0) + 1; }
  return c;
};
S('MC win sub-counts:', JSON.stringify(subCounts(getVec('f0'))));
S('MC rule sub-counts:', JSON.stringify(subCounts(getVec('f1'))));
S('MC env sub-counts:', JSON.stringify(subCounts(getVec('f2'))));
// are ALL sub-tables empty?
let empty = 0, total = 0;
for (const k of ['f0', 'f1', 'f2']) {
  for (const r of getVec(k)) {
    for (const s of r.fields.f0.vecTables.records) { total++; if (!s.fields || Object.keys(s.fields).length === 0) empty++; }
  }
}
S('MC sub-tables empty:', empty, '/', total);

/* ================= STARS ================= */
const stars = load('GMMode_stars.jsfb.json');
const srecs = stars.root.fields.f0.vecTables.records;
S('STARS count:', srecs.length, '| f0 in profile:', hitRate(srecs, 'f0', profileSet));
const named = srecs.filter((r) => typeof scal(r.fields.f3) === 'string');
S('STARS with f3 string name:', named.length);
const f2str = srecs.filter((r) => typeof scal(r.fields.f2) === 'string').length;
const f5str = srecs.filter((r) => typeof scal(r.fields.f5) === 'string').length;
S('STARS f2 string:', f2str, '| f5 string:', f5str);
// name vs titantron slug cross-check
let nameMatch = 0, nameN = 0;
for (const r of srecs) {
  const cid = scal(r.fields.f0), name = scal(r.fields.f3);
  const slug = titanById[String(cid)];
  if (typeof name === 'string' && slug) {
    nameN++;
    const norm = (s) => s.toLowerCase().replace(/[^a-z0-9]/g, '');
    if (norm(name) === norm(slug) || norm(slug).startsWith(norm(name)) || norm(name).startsWith(norm(slug))) nameMatch++;
  }
}
S('STARS name ~ titantron slug:', nameMatch, '/', nameN);

/* ================= UNIVERSE ================= */
const uni = load('Universe_DataTables_UniverseData.jsfb.json');
const us = secs(uni.root);
const uCounts = Object.fromEntries(Object.entries(us).map(([k, v]) => [k, v ? v.length : null]));
S('UNI section counts:', JSON.stringify(uCounts));
const shows = us.f4 || [];
S('UNI f4 shows with string name:', shows.filter((r) => typeof scal(r.fields.f0) === 'string').length, '/', shows.length);
S('UNI f6 f0 in profile:', hitRate(us.f6 || [], 'f0', profileSet));
S('UNI f3 f0 range sample:', JSON.stringify((us.f3 || []).slice(0, 5).map((r) => recScalars(r))));
S('UNI f5 f0/f1 in profile:', hitRate(us.f5 || [], 'f0', profileSet), '/', hitRate(us.f5 || [], 'f1', profileSet));

/* ================= TIER 2-3 ================= */
const gg = load('Gameplay_GameplayGroup.jsfb.json');
S('GG root fields:', Object.keys(gg.root.fields || {}).length);
const loc = load('LocationsData.jsfb.json');
S('LOC root:', JSON.stringify(Object.keys(loc.root.fields || {})), '| f0 vec:', loc.root.fields.f0 && loc.root.fields.f0.vecTables ? loc.root.fields.f0.vecTables.count : '?');
const ref = load('RefereeSelect.jsfb.json');
S('REF f0 vec:', ref.root.fields.f0.vecTables.count, '| f1 vec:', ref.root.fields.f1.vecTables.count);
const wc = load('WeightClassData.jsfb.json');
S('WC f0 vec:', wc.root.fields.f0.vecTables.count, '| f1 vec:', wc.root.fields.f1.vecTables.count);
const tf = load('Roster_TagFinisherData.jsfb.json');
S('TAGF count:', tf.root.fields.f0.vecTables.count, '| f0/f1 in profile:', hitRate(tf.root.fields.f0.vecTables.records, 'f0', profileSet), '/', hitRate(tf.root.fields.f0.vecTables.records, 'f1', profileSet));
const sp = load('GMMode_DCGs_StarPhrases.jsfb.json');
S('STARPHRASES count:', sp.root.fields.f0.vecTables.count, '| f0 in profile:', hitRate(sp.root.fields.f0.vecTables.records, 'f0', profileSet));
const sd = load('Sdb_StringDatabases.jsfb.json');
S('STRDB count:', sd.root.fields.f0.vecTables.count);
const mpg = load('Gameplay_MotionParameter_MotionParameterGroup.jsfb.json');
S('MPG root fields:', Object.keys(mpg.root.fields || {}).length, '| ident:', mpg.ident);

if (!WRITE) { console.log('\n(stats only — pass --write to emit payload/)'); process.exit(0); }
fs.mkdirSync(OUT, { recursive: true });
fs.writeFileSync(W + 'ANALYSIS_STATS.txt', stats.join('\n') + '\n');
console.log('wrote ANALYSIS_STATS.txt');
