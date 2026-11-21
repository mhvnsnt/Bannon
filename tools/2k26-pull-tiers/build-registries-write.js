'use strict';
// Write phase: emit compact registries + brick DATA + docs inputs.
// Run AFTER build-registries.js (stats). Writes to payload/.
const fs = require('node:fs');
const W = '/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/';
const D = W + 'decoded/';
const OUT = W + 'payload/';
const load = (n) => JSON.parse(fs.readFileSync(D + n, 'utf8'));
function scal(f) {
  if (!f) return null;
  if (f.u32 !== undefined) return f.u32;
  if (f.u16 !== undefined) return f.u16;
  if (f.u8 !== undefined) return f.u8;
  if (f.str !== undefined) return f.str;
  if (f.u64 !== undefined) return f.u64;
  if (f.hex !== undefined) return 'hex:' + f.hex;
  return null;
}
function num(f) { const v = scal(f); return typeof v === 'number' ? v : null; }
function secs(root) {
  const out = {};
  for (const [k, v] of Object.entries(root.fields || {})) {
    if (v && v.table && v.table.fields && v.table.fields.f0 && v.table.fields.f0.vecTables) out[k] = v.table.fields.f0.vecTables.records;
    else if (v && v.vecTables) out[k] = v.vecTables.records;
    else out[k] = null;
  }
  return out;
}
function compactRec(r, fields) {
  if (!r) return null;
  if (r.$ref !== undefined) return ['$ref', r.$ref];
  if (!r.fields) return null;
  if (!fields) fields = Object.keys(r.fields).sort((a, b) => Number(a.slice(1)) - Number(b.slice(1)));
  return fields.map((f) => {
    const v = r.fields[f];
    if (!v) return null;
    if (v.vecTables) return v.vecTables.records.map((rr) => (rr && rr.fields ? compactRec(rr) : (rr && rr.$ref !== undefined ? ['$ref', rr.$ref] : null)));
    if (v.table) return compactRec(v.table);
    return scal(v);
  });
}
const META = {
  source_game: 'WWE 2K26 v1.06 (FitGirl)',
  generated: '2026-11-20',
  lane: 'bannon-2k26-boltin/pull-tiers',
  note: 'Decoded from bf02 (fully extracted on the Oracle VM) with the generic FlatBuffers walker (tools/2k26-pull-tiers/jsfb-walk.js) built on AuroraForge jsfb-append-lib. Field labels are VERIFIED only where a join is stated; otherwise fields are raw indices (f0, f1...) with no invented meaning. No Sdb strings: 2K26 .sdb files are file-level encrypted (see docs/2K26-PULL-TIERS.md Tier 1).',
};
fs.mkdirSync(OUT, { recursive: true });
const sizes = {};
function write(name, obj) {
  const s = JSON.stringify(obj);
  fs.writeFileSync(OUT + name, s);
  sizes[name] = s.length;
  console.log('wrote', name, s.length, 'bytes');
}

/* ============ 1. ENTRANCE ASSIGNMENTS ============ */
{
  const ent = load('Entrances_EntranceListData.jsfb.json');
  const es = secs(ent.root);
  const vic = load('Entrances_VictoryListData.jsfb.json');
  const vrecs = vic.root.fields.f0.table.fields.f0.vecTables.records;
  const tron = load('Entrances_SuperStarTronSetup.jsfb.json');
  const trecs = tron.root.fields.f0.vecTables.records;
  // f11 nested: 4 phase sub-tables (f0..f3) each with 6 slot tables (f0..f5).
  // Slot encoding: null = slot absent, 0 = empty table, else [f0..f5] u8 values (null = field absent).
  function f11(r) {
    const t = r.fields.f11 && r.fields.f11.table;
    if (!t) return null;
    const phases = [];
    for (const k of ['f0', 'f1', 'f2', 'f3']) {
      const st = t.fields[k] && t.fields[k].table;
      if (!st) { phases.push(null); continue; }
      const slots = [];
      for (const sk of ['f0', 'f1', 'f2', 'f3', 'f4', 'f5']) {
        const slot = st.fields[sk] && st.fields[sk].table;
        if (!slot) { slots.push(null); continue; }
        const keys = Object.keys(slot.fields || {});
        if (!keys.length) { slots.push(0); continue; }
        slots.push(['f0', 'f1', 'f2', 'f3', 'f4', 'f5'].map((fk) => num(slot.fields[fk])));
      }
      phases.push(slots);
    }
    const extra = num(t.fields.f4);
    return extra !== null ? [...phases, extra] : phases;
  }
  const entrance_sets = es.f8.map((r) => [
    num(r.fields.f0), num(r.fields.f1), r.fields.f3 ? scal(r.fields.f3) : null,
    num(r.fields.f4), num(r.fields.f5), num(r.fields.f6), num(r.fields.f7),
    num(r.fields.f8), num(r.fields.f9),
    num(r.fields.f2), num(r.fields.f10), num(r.fields.f12), num(r.fields.f13),
    f11(r),
  ]);
  const victory = vrecs.map((r) => [
    num(r.fields.f0), num(r.fields.f1), r.fields.f3 ? scal(r.fields.f3) : null,
    num(r.fields.f2), num(r.fields.f4), num(r.fields.f5), num(r.fields.f6),
    num(r.fields.f7), num(r.fields.f8), num(r.fields.f9),
  ]);
  // hash registry: one row per f2 hash, f0 presence per section
  const hashRows = es.f1.map((r, i) => [
    num(r.fields.f2),
    num(r.fields.f0),
    num(es.f2[i].fields.f0),
    num(es.f3[i].fields.f0),
    num(r.fields.f3), num(r.fields.f4), num(r.fields.f5), num(r.fields.f6),
  ]);
  const tronRows = trecs.map((r) => [
    num(r.fields.f0), num(r.fields.f1),
    num(r.fields.f2), num(r.fields.f3), num(r.fields.f4),
    scal(r.fields.f5),
    num(r.fields.f6), num(r.fields.f7), num(r.fields.f8), num(r.fields.f9),
    num(r.fields.f10), num(r.fields.f11), num(r.fields.f12),
  ]);
  const reg = {
    _meta: { ...META, files: ['Entrances/EntranceListData.jsfb (375,016 B, bf02)', 'Entrances/VictoryListData.jsfb (30,736 B, bf02)', 'Entrances/SuperStarTronSetup.jsfb (19,092 B, bf02)'] },
    _fields: {
      entrance_sets: '[rowKey, f1hash, f3hash, f4, f5, f6, f7, f8, f9, f2, f10, f12, f13, f11]. rowKey is a 1-based row key (1..13103), NOT a charId (profile charIds start at 100; rowKey 1/2/3 exist). f4/f5/f8 are charId-range values with only ~40%/41%/20% in the profile set — NOT plain charIds. f11 = 4 phase tables, each 6 slot tables: slot = null (absent), 0 (empty table), or [f0..f5] u8 values (5637/15144 slots non-empty; values are byte-level params, meaning unassigned); optional 5th element = f4 code (9000-9010). 598 of 606 victory rowKeys also appear here.',
      victory: '[rowKey, f1hash, f3hash, f2, f4, f5, f6, f7, f8, f9]. Same rowKey space as entrance_sets (598/606 overlap; Victory.f9 == Entrance.f8 for 522/598 shared keys). f6/f7/f8 are motion IDs in the CaeAdvanced range (364/558, 320/569, 281/487 in the 80 decoded motions); f4/f5 (6100-8019) are motion-ID-range values mostly OUTSIDE the decoded 80.',
      hash_registry: '[f2hash, f0_in_f1, f0_in_f2, f0_in_f3, f3, f4, f5, f6]. The three EntranceListData sections f1/f2/f3 are near-identical parallel registries (2080 rows each; only 22/12/12 rows differ, all by f0 present-vs-absent for the same hash). f2hash is the stable key.',
      motion_table_f7: '[f0, f1, f4, f6, f8hash, f9, f10, f3, f5]. 304 rows; f0 2100..16180, f1 always 24, f4 always 8. f0 is NOT a motion ID (0/293 in the 80 motions or the 286 non-move motions).',
      tron: '[f0, charId, f2, f3, f4, movie, c6, c7, c8, c9, c10, c11, c12]. charId VERIFIED: all 171 present f1 values are profile charIds; movie is ent_<charId>_0_0 for 170/171 (exceptions: tag_<teamId>_0_0 team trons, cre_* creation trons, ent_019202_0_0). c6..c12 are per-phase numeric IDs, usually charId*100 (156/171 for c6). f0 is NOT the charId (only 71/164 equal f1).',
    },
    entrance_sets,
    victory,
    hash_registry: hashRows,
    motion_table_f7: es.f7.map((r) => [num(r.fields.f0), num(r.fields.f1), num(r.fields.f4), num(r.fields.f6), num(r.fields.f8), num(r.fields.f9), num(r.fields.f10), num(r.fields.f3), num(r.fields.f5)]),
    section_f4: es.f4.map((r) => compactRec(r, ['f0', 'f1', 'f2', 'f3', 'f4', 'f5', 'f6', 'f7'])),
    section_f5: es.f5.map((r) => compactRec(r, ['f0', 'f2', 'f3', 'f4', 'f5', 'f6'])),
    section_f6: es.f6.map((r) => compactRec(r, ['f0', 'f1', 'f2', 'f3', 'f4', 'f5', 'f6', 'f7'])),
    tron: tronRows,
  };
  write('wwe2k26-tier0-entrance-assignments.json', reg);
}

/* ============ 2. TEAMS ============ */
{
  const teams = load('Stable_TeamsTable.jsfb.json');
  const tmrecs = teams.root.fields.f0.vecTables.records;
  const out = tmrecs.map((r) => {
    const teamId = num(r.fields.f0);
    const inner = r.fields.f1 && r.fields.f1.table;
    if (!inner) return [teamId, [], null, null, null, null];
    const f1t = inner.fields.f1 && inner.fields.f1.table;
    const ident = f1t ? ['f0', 'f1', 'f2', 'f3', 'f5', 'f7', 'f10', 'f11'].map((fk) => (f1t.fields[fk] ? scal(f1t.fields[fk]) : null)) : null;
    const members = [];
    const f2 = inner.fields.f2;
    if (f2 && f2.vecTables) for (const m of f2.vecTables.records) members.push([num(m.fields.f0), num(m.fields.f1)]);
    const tab = (fk) => {
      const t = inner.fields[fk] && inner.fields[fk].table;
      if (!t) return null;
      return ['f0', 'f1', 'f2', 'f3', 'f4', 'f5', 'f6', 'f7', 'f8', 'f10', 'f11', 'f12', 'f14', 'f15'].map((x) => (t.fields[x] ? num(t.fields[x]) : null));
    };
    const f5v = inner.fields.f5;
    let f5 = null;
    if (f5v) {
      if (f5v.vecTables) f5 = ['vec', f5v.vecTables.count];
      else f5 = num(f5v);
    }
    return [teamId, members, ident, tab('f3'), tab('f4'), f5];
  });
  write('wwe2k26-tier0-teams.json', {
    _meta: { ...META, files: ['Stable/TeamsTable.jsfb (14,608 B, bf02)'], schema_note: 'Record = [teamId, members, identity, tableA, tableB, f5]. teamId is the record f0 (null for the first record = 0, FlatBuffers default omission). It is NOT reliably the team index: tableA.f1 == 10000+teamId for only 31/39 non-null rows (8 mismatches, e.g. f0=88 but tableA says 107) — f0 and tableA carry DIFFERENT ids that usually agree; both are preserved. members = [charId, flag] pairs — ALL 112 member charIds are in the profile set. identity = [f0hash, f1hash, f2, f3, f5, f7, f10, f11hash]. tableA/tableB carry tron/movie IDs (10000+x / 11000+x) and rating-like numbers (60/52/44/36/28/20/12/4). Team NAMES live in Sdb (blocked) — identify teams by member charIds.' },
    teams: out,
  });
}

/* ============ 3. MATCH CREATOR ============ */
{
  const mc = load('MatchCreator_MatchCreatorTables.jsfb.json');
  const root = mc.root.fields;
  const getVec = (k) => root[k].table.fields.f0.vecTables.records;
  // distinct (f0,f1) pairs in non-empty sub-tables
  const pairs = new Set();
  const masks = [];
  for (let ci = 0; ci < 156; ci++) {
    const row = [];
    for (const k of ['f0', 'f1', 'f2']) {
      const subs = getVec(k)[ci].fields.f0.vecTables.records;
      let mask = 0;
      subs.forEach((s, si) => {
        const keys = Object.keys(s.fields || {});
        if (keys.length) { mask |= (1 << si); pairs.add(`${num(s.fields.f0)},${num(s.fields.f1)}`); }
      });
      row.push(mask);
    }
    masks.push(row);
  }
  console.log('MC distinct (f0,f1) pairs in non-empty sub-tables:', [...pairs].join(' | '));
  const f4 = root.f4.table.fields;
  const defs = (k) => f4[k].vecTables.records.map((e) => {
    const f2 = e.fields.f2;
    return [num(e.fields.f0), num(e.fields.f1), f2 && f2.vecTables ? ['vec', f2.vecTables.count] : num(f2)];
  });
  const f5 = root.f5.table.fields.f0.vecTables.records.map((r) => {
    const f = r.fields.f0;
    return f && f.hex ? f.hex : num(f);
  });
  const f3 = root.f3.table.fields;
  write('wwe2k26-match-creator-tables.json', {
    _meta: { ...META, files: ['MatchCreator/MatchCreatorTables.jsfb (73,280 B, bf02)'], schema_note: 'configs[156] = [winMask15, ruleMask16, envMask5]: bit i set = slot i PRESENT in that config (sub-table exists, always f0=0/f1=0); clear = slot absent (empty table). So the file encodes per-config ENABLED SETS, not scalar values — all present values are 0. Config index -> match type mapping is NOT in this file (needs GameTypeData.jsfb, bf01, not extracted). definitions: f4.f0 = 15 win-condition defs, f4.f1 = 16 rule defs, f4.f2 = 5 env defs, each [hash, f1, options] where options is a vector length (allowed-value count) or scalar 4. Hashes are NOT FNV-1a-32 of the known setting names (0/36 tested) — names unresolved, Sdb-blocked. f4.f3..f19 are 17 further hash-keyed definition groups (see raw). f5 = 16 u64-ish hash records (hex).' },
    configs: masks,
    definitions: { win: defs('f0'), rule: defs('f1'), env: defs('f2') },
    definition_groups_f4: Object.fromEntries(Object.keys(f4).filter((k) => !['f0', 'f1', 'f2'].includes(k)).map((k) => [k, f4[k].vecTables ? f4[k].vecTables.records.map((e) => [num(e.fields.f0), num(e.fields.f1), e.fields.f2 && e.fields.f2.vecTables ? ['vec', e.fields.f2.vecTables.count] : num(e.fields.f2)]) : null])),
    f5_hashes: f5,
    f3_meta: { f0: num(f3.f0), f1: f3.f1 && f3.f1.table ? ['f0', 'f1', 'f2', 'f3'].map((x) => (f3.f1.table.fields[x] ? scal(f3.f1.table.fields[x]) : null)) : null },
  });
}

/* ============ 4. UNIVERSE ============ */
{
  const uni = load('Universe_DataTables_UniverseData.jsfb.json');
  const us = secs(uni.root);
  const root = uni.root.fields;
  function vecCompact(recs, fields) {
    return recs.map((r) => fields.map((f) => {
      const v = r.fields[f];
      if (!v) return null;
      if (v.vecTables) return v.vecTables.records.map((rr) => (rr && rr.fields ? compactRec(rr) : (rr && rr.$ref !== undefined ? ["$ref", rr.$ref] : null)));
      if (v.table) return compactRec(v.table);
      return scal(v);
    }));
  }
  const allFields = (recs) => {
    const s = new Set();
    for (const r of recs) for (const k of Object.keys(r.fields || {})) s.add(k);
    return [...s].sort((a, b) => Number(a.slice(1)) - Number(b.slice(1)));
  };
  const sections = {};
  for (const [k, recs] of Object.entries(us)) {
    if (!recs) continue;
    const fields = allFields(recs);
    sections[k] = { count: recs.length, fields, records: vecCompact(recs, fields) };
  }
  // scalar/nested root sections
  const nested = {};
  for (const k of ['f1', 'f2', 'f7', 'f13', 'f14', 'f15', 'f21', 'f23', 'f30', 'f31', 'f32', 'f33', 'f34']) {
    const v = root[k];
    if (!v) continue;
    const t = v.table;
    if (!t) { nested[k] = scal(v); continue; }
    const o = {};
    for (const [fk, fv] of Object.entries(t.fields || {})) {
      if (fv.vecTables) o[fk] = { vec: fv.vecTables.count, sample: fv.vecTables.records.slice(0, 3).map((rr) => (rr && rr.fields ? compactRec(rr) : (rr && rr.$ref !== undefined ? ["$ref", rr.$ref] : null))) };
      else if (fv.table) o[fk] = compactRec(fv.table);
      else o[fk] = fv.f32 !== undefined && fv.u32 !== undefined ? { u32: fv.u32, f32: fv.f32 } : scal(fv);
    }
    nested[k] = o;
  }
  // f4 show names index
  const shows = (us.f4 || []).map((r, i) => [i, scal(r.fields.f0)]);
  write('wwe2k26-universe-data.json', {
    _meta: { ...META, files: ['Universe/DataTables/UniverseData.jsfb (238,456 B, bf02)'], schema_note: 'sections: f0 (9), f3 (360), f4 (29 shows, ALL NAMED as strings), f5 (391 charId<->charId pairs, both sides 391/391 in profile set, f2 = negative small ints), f6 (358 charId-keyed stat rows, 358/358 in profile set), f8 (119), f9 (128), f10 (842), f11/f12 (50 each), f16 (8), f17 (3), f18 (23), f19 (5), f20 (20), f21 (26), f22 (41), f24 (8), f25 (12), f26 (25), f27 (701), f28 (8), f29 (15), f35 (44). Nested/scalar sections (f1, f2, f7 tuning incl. floats 0.1/0.5, f13-f15, f21, f23, f30-f34) are under nested. Field meanings beyond the stated joins are NOT assigned — records are field-indexed arrays in sections[k].fields order.' },
    shows,
    sections,
    nested,
  });
}

/* ============ 5. MYGM STARS ============ */
{
  const stars = load('GMMode_stars.jsfb.json');
  const srecs = stars.root.fields.f0.vecTables.records;
  const fields = ['f0', 'f2', 'f3', 'f4', 'f5', 'f6', 'f8', 'f9', 'f10', 'f11', 'f12', 'f13', 'f14', 'f15', 'f16', 'f17', 'f20', 'f21', 'f22'];
  const rows = srecs.map((r) => fields.map((f) => {
    const v = r.fields[f];
    if (!v) return null;
    if (v.vecTables) return ['vec', v.vecTables.count];
    if (v.table) return ['table'];
    return scal(v);
  }));
  write('wwe2k26-mygm-stars.json', {
    _meta: { ...META, files: ['GMMode/stars.jsfb (59,372 B, bf02)', 'GMMode/DCGs/StarPhrases.jsfb (1,084 B, bf02)'], schema_note: 'stars: [charId, f2, name, f4, f5, f6, f8, f9, f10, f11, f12, f13, f14, f15, f16, f17, f20, f21, f22]. charId VERIFIED (479/479 in profile set); name (f3) is a real string for ALL 479 and matches the sweep titantron slug for 194/201 comparable charIds. f2 is a nickname string for 26 rows else a number; f5 is a last-name string for 350 rows else a number. f4/f9/f10/f20/f21/f22 are rating-like numbers (f4 60-68, f9 15/25, f10 65-70 in samples). Numeric field meanings are NOT assigned beyond that. star_phrases: [charId, f1, sdbHash] — 63 rows, charIds 63/63 in profile set; f2 is a u32 (Sdb string id, unresolvable until Sdb decrypts).' },
    fields,
    stars: rows,
    star_phrases: load('GMMode_DCGs_StarPhrases.jsfb.json').root.fields.f0.vecTables.records.map((r) => [num(r.fields.f0), num(r.fields.f1), num(r.fields.f2)]),
  });
}

/* ============ 6. TIER 2-3 TABLES ============ */
{
  const ref = load('RefereeSelect.jsfb.json');
  const wc = load('WeightClassData.jsfb.json');
  const loc = load('LocationsData.jsfb.json');
  const tf = load('Roster_TagFinisherData.jsfb.json');
  const sd = load('Sdb_StringDatabases.jsfb.json');
  const gg = load('Gameplay_GameplayGroup.jsfb.json');
  const mpg = load('Gameplay_MotionParameter_MotionParameterGroup.jsfb.json');
  function allF(recs) {
    const s = new Set();
    for (const r of recs) for (const k of Object.keys(r.fields || {})) s.add(k);
    return [...s].sort((a, b) => Number(a.slice(1)) - Number(b.slice(1)));
  }
  function vc(recs) {
    const fields = allF(recs);
    return {
      fields,
      records: recs.map((r) => fields.map((f) => {
        const v = r.fields[f];
        if (!v) return null;
        if (v.vecTables) return ['vec', v.vecTables.count];
        if (v.table) return compactRec(v.table);
        return scal(v);
      })),
    };
  }
  // GameplayGroup: 74 root sections — compact structural summary (full 7MB decoded JSON stays in workdir)
  const ggSections = {};
  for (const [k, v] of Object.entries(gg.root.fields || {})) {
    const t = v.table;
    if (!t) { ggSections[k] = scal(v); continue; }
    const o = {};
    for (const [fk, fv] of Object.entries(t.fields || {})) {
      if (fv.vecTables) o[fk] = { vec: fv.vecTables.count };
      else if (fv.table) o[fk] = { table: Object.keys(fv.table.fields || {}).length, scalars: Object.fromEntries(Object.entries(fv.table.fields || {}).filter(([, x]) => x.u32 !== undefined || x.u16 !== undefined || x.u8 !== undefined).map(([kk, x]) => [kk, x.f32 !== undefined ? { u32: x.u32, f32: x.f32 } : (x.u32 ?? x.u16 ?? x.u8)])) };
      else o[fk] = fv.f32 !== undefined ? { u32: fv.u32, f32: fv.f32 } : scal(fv);
    }
    ggSections[k] = o;
  }
  const mpgSections = {};
  for (const [k, v] of Object.entries(mpg.root.fields || {})) {
    const t = v.table;
    if (!t) { mpgSections[k] = scal(v); continue; }
    const o = {};
    for (const [fk, fv] of Object.entries(t.fields || {})) {
      if (fv.vecTables) o[fk] = { vec: fv.vecTables.count };
      else if (fv.table) o[fk] = { table: Object.keys(fv.table.fields || {}).length };
      else o[fk] = fv.f32 !== undefined ? { u32: fv.u32, f32: fv.f32 } : scal(fv);
    }
    mpgSections[k] = o;
  }
  write('wwe2k26-tier23-tables.json', {
    _meta: { ...META, files: ['Roster/RefereeSelect.jsfb (3,200 B, bf01 subset)', 'Roster/WeightClassData.jsfb (316 B, bf01 subset)', 'Roster/LocationsData.jsfb (25,744 B, bf01 subset)', 'Roster/TagFinisherData.jsfb (552 B, bf02)', 'Sdb/StringDatabases.jsfb (512 B, bf02)', 'Gameplay/GameplayGroup.jsfb (283,840 B, bf02)', 'Gameplay/MotionParameter/MotionParameterGroup.jsfb (1,202,184 B, bf02)'], schema_note: 'tag_finishers: [charIdA, charIdB, finisherId] — BOTH charIds 31/31 in profile set; finisherId is a 34xxx-range value. referees: 61 records, hash-keyed (names Sdb-blocked). weight_classes: 4+4 records. locations: 800 records, hash-keyed. string_databases: 6 records [u64hash, vec2]. gameplay_group/motion_parameter_group: STRUCTURAL SUMMARIES ONLY (74 / 11 root sections with counts + scalar constants incl. floats) — full record dumps are in the lane workdir (decoded/, 7.1 MB + 32 MB JSON) and were too big to land raw; per-section decodes are follow-up work.' },
    tag_finishers: tf.root.fields.f0.vecTables.records.map((r) => [num(r.fields.f0), num(r.fields.f1), num(r.fields.f2), num(r.fields.f3)]),
    referees: vc(ref.root.fields.f0.vecTables.records),
    referee_groups: vc(ref.root.fields.f1.vecTables.records),
    weight_classes: { male: vc(wc.root.fields.f0.vecTables.records), female: vc(wc.root.fields.f1.vecTables.records) },
    locations: vc(loc.root.fields.f0.vecTables.records),
    string_databases: sd.root.fields.f0.vecTables.records.map((r) => [scal(r.fields.f0), r.fields.f1 && r.fields.f1.vecTables ? r.fields.f1.vecTables.records.map((rr) => (rr && rr.fields ? compactRec(rr) : (rr && rr.$ref !== undefined ? ["$ref", rr.$ref] : null))) : null]),
    gameplay_group: ggSections,
    motion_parameter_group: mpgSections,
  });
}
console.log('sizes:', JSON.stringify(sizes, null, 1));
console.log('total payload bytes:', Object.values(sizes).reduce((a, b) => a + b, 0));
