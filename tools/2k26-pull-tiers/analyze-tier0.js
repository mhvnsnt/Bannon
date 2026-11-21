'use strict';
// Deep analysis of the Tier 0 decoded tables: distributions + join tests
// against known reference data (profile charIds, titantron map, 80 motions,
// moveset library). Prints a report; writes nothing.
const fs = require('node:fs');
const D = '/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded/';
const load = (n) => JSON.parse(fs.readFileSync(D + n, 'utf8'));
const profile = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-2k26-movesets/out/profile_charids.json', 'utf8'));
const profileSet = new Set(profile);
const titan = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/sweep-ref/wwe2k26-charid-names.json', 'utf8'));
const motions80 = new Set([6185,6204,6291,6323,6331,6368,6406,6460,6470,6502,6594,6628,6633,6707,6816,7000,7006,7007,7008,7009,7200,7204,7206,7500,7800,7810,8000,8001,8002,8003,8004,8005,8020,8021,8031,8040,8041,8052,8054,8060,8062,8100,8102,8300,8301,8305,8306,8401,8402,8403,8404,8405,8406,8407,8408,8409,8410,8411,8412,8700,8701,8702,8703,8705,8707,8712,8714,8750,8800,8802,8805,8810,9204,9228,9368,9409,9435,9460,9502,9700]);

function fnv1a32(str) {
  let h = 0x811c9dc5;
  for (const b of Buffer.from(str, 'utf8')) { h ^= b; h = Math.imul(h, 0x01000193) >>> 0; }
  return h >>> 0;
}
function fnv1a64(str) {
  let h = 0xcbf29ce484222325n;
  for (const b of Buffer.from(str.toLowerCase(), 'utf8')) { h ^= BigInt(b); h = BigInt.asUintN(64, h * 0x100000001b3n); }
  return h;
}
function val(f) {
  if (!f) return null;
  if (f.u32 !== undefined) return f.u32;
  if (f.u16 !== undefined) return f.u16;
  if (f.u8 !== undefined) return f.u8;
  if (f.u64 !== undefined) return f.u64;
  if (f.str !== undefined) return f.str;
  return null;
}
function dist(recs, field) {
  const m = new Map();
  for (const r of recs) {
    const v = r && r.fields ? val(r.fields[field]) : null;
    const k = v === null ? '<absent>' : String(v);
    m.set(k, (m.get(k) || 0) + 1);
  }
  return [...m.entries()].sort((a, b) => b[1] - a[1]);
}
function range(recs, field) {
  let mn = Infinity, mx = -Infinity, n = 0;
  for (const r of recs) {
    const v = r && r.fields ? val(r.fields[field]) : null;
    if (typeof v === 'number') { mn = Math.min(mn, v); mx = Math.max(mx, v); n++; }
  }
  return n ? `[${mn}..${mx}] n=${n}` : 'no numeric';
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

console.log('############ 1. ENTRANCE LIST ############');
{
  const e = load('Entrances_EntranceListData.jsfb.json');
  const s = secs(e.root);
  console.log('sections:', Object.entries(s).map(([k, v]) => `${k}:${v ? v.length : 'scalar/other'}`).join(' '));
  // Are f1/f2/f3 identical?
  const sig = (recs) => recs.map((r) => Object.entries(r.fields || {}).map(([k, f]) => `${k}=${val(f)}`).join(',')).join(';');
  const s1 = sig(s.f1), s2 = sig(s.f2), s3 = sig(s.f3);
  console.log('f1==f2:', s1 === s2, 'f2==f3:', s2 === s3, 'f1==f3:', s1 === s3);
  if (s1 !== s2) {
    let diff = 0; for (let i = 0; i < s.f1.length; i++) if (JSON.stringify(s.f1[i]) !== JSON.stringify(s.f2[i])) { diff++; if (diff <= 3) console.log('  f1/f2 diff @', i, JSON.stringify(s.f1[i].fields), 'VS', JSON.stringify(s.f2[i].fields)); }
    console.log('  f1/f2 differing records:', diff, '/', s.f1.length);
  }
  console.log('f1 f0 range:', range(s.f1, 'f0'), '| f2 distinct:', new Set(s.f1.map((r) => val(r.fields.f2))).size, '| f3 dist:', JSON.stringify(dist(s.f1, 'f3').slice(0, 5)), '| f6 dist:', JSON.stringify(dist(s.f1, 'f6').slice(0, 5)));
  console.log('f4 count:', s.f4.length, 'f0 range:', range(s.f4, 'f0'), 'f7 range:', range(s.f4, 'f7'));
  console.log('f5 count:', s.f5.length, 'f0 range:', range(s.f5, 'f0'));
  console.log('f6 count:', s.f6.length, 'f0 range:', range(s.f6, 'f0'), 'f7 range:', range(s.f6, 'f7'), 'f4 dist:', JSON.stringify(dist(s.f6, 'f4').slice(0, 5)));
  console.log('f7 count:', s.f7.length, 'f0 range:', range(s.f7, 'f0'), 'f1 dist:', JSON.stringify(dist(s.f7, 'f1').slice(0, 8)), 'f4 dist:', JSON.stringify(dist(s.f7, 'f4').slice(0, 8)));
  console.log('f8 count:', s.f8.length, 'f0 range:', range(s.f8, 'f0'));
  for (const f of ['f4', 'f5', 'f6', 'f7', 'f8', 'f9']) console.log('  f8.' + f, 'range:', range(s.f8, f), 'distinct:', new Set(s.f8.map((r) => val(r.fields[f]))).size);
  // f8 f11 nested table contents
  const n11 = s.f8[0].fields.f11.table.fields;
  console.log('  f8[0].f11 nested:', JSON.stringify(Object.fromEntries(Object.entries(n11).map(([k, v]) => [k, scalarish(v)]))));
  function scalarish(v) {
    if (v.vecTables) return `vec(${v.vecTables.count})`;
    if (v.table) return `table(${Object.keys(v.table.fields || {}).join(',')})`;
    return val(v);
  }
  // f8 f11 across records: shapes
  const shapes = {};
  for (const r of s.f8) {
    const t = r.fields.f11 && r.fields.f11.table;
    if (!t) { shapes['<none>'] = (shapes['<none>'] || 0) + 1; continue; }
    const sig2 = Object.entries(t.fields).map(([k, v]) => `${k}=${scalarish(v)}`).join(',');
    shapes[sig2] = (shapes[sig2] || 0) + 1;
  }
  console.log('  f8.f11 distinct shapes:', Object.keys(shapes).length, JSON.stringify(Object.entries(shapes).sort((a, b) => b[1] - a[1]).slice(0, 6)));
}

console.log('\n############ 2. VICTORY LIST ############');
{
  const v = load('Entrances_VictoryListData.jsfb.json');
  const recs = v.root.fields.f0.table.fields.f0.vecTables.records;
  console.log('count:', recs.length, 'f0 range:', range(recs, 'f0'));
  for (const f of ['f4', 'f5', 'f6', 'f7', 'f8', 'f9']) {
    console.log(' ', f, 'range:', range(recs, f), 'distinct:', new Set(recs.map((r) => val(r.fields[f]))).size);
  }
  // motion-id join: how many f4/f5/f6/f7/f8 values are in the 80 decoded motions?
  for (const f of ['f4', 'f5', 'f6', 'f7', 'f8']) {
    let hit = 0, n = 0;
    for (const r of recs) { const x = val(r.fields[f]); if (typeof x === 'number') { n++; if (motions80.has(x)) hit++; } }
    console.log(`  ${f} in 80-motions: ${hit}/${n}`);
  }
  // f0 join with Entrance f8: same f0 -> same f8/f9?
  const e = load('Entrances_EntranceListData.jsfb.json');
  const e8 = secs(e.root).f8;
  const e8byF0 = new Map(e8.map((r) => [val(r.fields.f0), r]));
  let match = 0, total = 0;
  for (const r of recs) {
    const e0 = e8byF0.get(val(r.fields.f0));
    if (e0) { total++; if (val(e0.fields.f8) === val(r.fields.f9)) match++; }
  }
  console.log(`  Victory.f9 == EntranceF8.f8 for same f0: ${match}/${total}`);
}

console.log('\n############ 3. TRON SETUP ############');
{
  const t = load('Entrances_SuperStarTronSetup.jsfb.json');
  const recs = t.root.fields.f0.vecTables.records;
  console.log('count:', recs.length, 'f0 range:', range(recs, 'f0'), 'f1 range:', range(recs, 'f1'));
  const f0s = recs.map((r) => val(r.fields.f0));
  console.log('  f0 in profile charIds:', f0s.filter((x) => profileSet.has(x)).length, '/', f0s.length);
  const f1s = recs.map((r) => val(r.fields.f1));
  console.log('  f1 in profile charIds:', f1s.filter((x) => profileSet.has(x)).length, '/', f1s.length);
  const strs = recs.map((r) => val(r.fields.f5)).filter((x) => typeof x === 'string');
  console.log('  f5 strings:', strs.length, 'sample:', strs.slice(0, 8));
  console.log('  f5 pattern check (ent_NNNN_0_0):', strs.filter((s) => /^ent_\d{4}_0_0$/.test(s)).length, '/', strs.length);
  // f0 vs f1 relation: is f0 the charId whose titantron slug matches?
  const titanById = new Map();
  const tj = titan.characters || titan;
  console.log('  titan map shape:', Array.isArray(tj) ? `array[${tj.length}]` : `object keys=${Object.keys(tj).slice(0, 5)}`);
}

console.log('\n############ 4. TEAMS ############');
{
  const t = load('Stable_TeamsTable.jsfb.json');
  const recs = t.root.fields.f0.vecTables.records;
  console.log('count:', recs.length);
  for (let i = 0; i < Math.min(6, recs.length); i++) {
    const r = recs[i];
    const inner = r.fields.f1 && r.fields.f1.table;
    const innerVals = inner ? Object.fromEntries(Object.entries(inner.fields).map(([k, v]) => {
      if (v.vecTables) return [k, `vec(${v.vecTables.count}):[${v.vecTables.records.slice(0, 8).map((rr) => rr && rr.fields ? Object.entries(rr.fields).map(([kk, vv]) => `${kk}=${val(vv)}`).join('/') : '?').join(' | ')}]`];
      if (v.table) return [k, `table(${Object.entries(v.table.fields).map(([kk, vv]) => `${kk}=${val(vv)}`).join(',')})`];
      return [k, val(v)];
    })) : null;
    console.log(`  [${i}] f0=${val(r.fields.f0)} inner=${JSON.stringify(innerVals)}`);
  }
}

console.log('\n############ 5. MATCH CREATOR ############');
{
  const m = load('MatchCreator_MatchCreatorTables.jsfb.json');
  const root = m.root.fields;
  const getVec = (k) => root[k].table.fields.f0.vecTables.records;
  const w = getVec('f0'), r = getVec('f1'), e = getVec('f2');
  console.log('win/rule/env config counts:', w.length, r.length, e.length);
  // each config record is a single-field table holding a vector of sub-tables
  const sub = (rec) => rec.fields.f0.vecTables.records;
  console.log('  win config[0] sub-count:', sub(w[0]).length, 'fields:', JSON.stringify(sub(w[0]).slice(0, 3).map((x) => Object.entries(x.fields).map(([k, v]) => `${k}=${val(v)}`).join(','))));
  console.log('  rule config[0] sub-count:', sub(r[0]).length, 'fields:', JSON.stringify(sub(r[0]).slice(0, 3).map((x) => Object.entries(x.fields).map(([k, v]) => `${k}=${val(v)}`).join(','))));
  console.log('  env config[0] sub-count:', sub(e[0]).length, 'fields:', JSON.stringify(sub(e[0]).slice(0, 3).map((x) => Object.entries(x.fields).map(([k, v]) => `${k}=${val(v)}`).join(','))));
  // f4 definitions
  const f4 = root.f4.table.fields;
  console.log('  f4 field keys:', Object.keys(f4).join(','));
  for (const k of Object.keys(f4)) {
    const v = f4[k];
    if (v.vecTables) {
      const rr = v.vecTables.records;
      console.log(`  f4.${k}: vec(${rr.length}) sample:`, JSON.stringify(rr.slice(0, 3).map((x) => {
        if (!x || !x.fields) return '?';
        return Object.fromEntries(Object.entries(x.fields).map(([kk, vv]) => [kk, vv.vecTables ? `vec(${vv.vecTables.count})` : vv.table ? 'table' : val(vv)]));
      })));
    } else if (v.table) {
      console.log(`  f4.${k}: table fields=${Object.keys(v.table.fields).join(',')}`);
    } else {
      console.log(`  f4.${k}: ${val(v)}`);
    }
  }
  // FNV test: known setting names vs f4.f0/f1/f2 hashes
  const winNames = ['CatchOnFire', 'ClimbOutOfTheCage', 'Falls', 'FinisherMatch', 'FirstBlood', 'ForceOutOfTheCage', 'GrabHangingObject', 'IQuit', 'Ironman', 'KO', 'LastManStanding', 'OverTheTopRope', 'PinSubmission', 'TableBreak', 'TrapInObject'];
  const ruleNames = ['BloodEnabled', 'DQ', 'Elimination', 'EntranceInterval', 'EntranceRunIn', 'Falls', 'MidMatchRunIn', 'PinMiniGame', 'PostMatchRunIn', 'RingCapacity', 'RingOut', 'RopeBreak', 'SubmissionMiniGame', 'TeamAdvantage', 'TimeLimit', 'VitalityRegen'];
  const envNames = ['DefaultFinisher', 'DefaultHealth', 'HIACType', 'SteelCageType', 'UndergroundSpectators'];
  const hashSet = new Set();
  for (const k of ['f0', 'f1', 'f2']) {
    const rr = f4[k].vecTables.records;
    for (const x of rr) { const h = val(x.fields.f0); if (typeof h === 'number') hashSet.add(h); }
  }
  console.log('  f4 definition hashes:', hashSet.size);
  let hits = 0;
  for (const name of [...winNames, ...ruleNames, ...envNames]) {
    for (const variant of [name, name.toLowerCase(), name.toUpperCase()]) {
      if (hashSet.has(fnv1a32(variant))) { console.log(`  FNV32 HIT: ${variant} = ${fnv1a32(variant)}`); hits++; }
    }
  }
  console.log('  FNV32 hits:', hits, '/', winNames.length + ruleNames.length + envNames.length);
}
