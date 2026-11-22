#!/usr/bin/env node
// validate_arena_json.cjs — engine-free check of unreal/Content/Data/Arenas/*.json against the C++ schema.
// Parses the USTRUCT/UENUM declarations in BannonArenaDefinition.h, then verifies every key in every
// arena file names a real UPROPERTY (FJsonObjectConverter silently ignores unknown keys, so a typo would
// otherwise just vanish), every enum value exists, and the real-world ranges UBannonArenaDefinition::
// Validate() enforces hold. It does not compile anything; UE is needed for that.
//   node tools/arenas/validate_arena_json.cjs
const fs = require('fs'); const path = require('path');
const ROOT = path.resolve(__dirname, '..', '..');
const H = fs.readFileSync(path.join(ROOT, 'unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h'), 'utf8');
const DIR = path.join(ROOT, 'unreal/Content/Data/Arenas');

const enums = {};
for (const m of H.matchAll(/enum class (\w+) : uint8\s*\{([\s\S]*?)\};/g)){
  enums[m[1]] = m[2].replace(/\/\/[^\n]*/g, '').split(',').map(s => s.trim().split(/\s|=/)[0]).filter(Boolean);
}
const structs = {};
for (const m of H.matchAll(/struct BANNONENGINE_API (\w+)\s*\{([\s\S]*?)\n\};/g)){
  const fields = {};
  for (const f of m[2].matchAll(/UPROPERTY\([^)]*\)\s+([\w:<>, ]+?)\s+(\w+)\s*(?:=|;)/g)) fields[f[2].toLowerCase()] = { type: f[1].trim(), name: f[2] };
  structs[m[1]] = fields;
}
const errors = []; const warnings = [];
const BUILTIN = { FVector: ['x','y','z'], FVector2D: ['x','y'], FIntPoint: ['x','y'], FRotator: ['pitch','yaw','roll'] };
function checkValue(type, v, where){
  type = type.replace(/^TObjectPtr<|^TSoftObjectPtr<.*$/, m => m.startsWith('TSoft') ? 'SOFT' : '');
  if (type === 'SOFT') { if (typeof v !== 'string') errors.push(`${where}: soft object path must be a string`); return; }
  let m;
  if ((m = type.match(/^TArray<(.+)>$/))){ if (!Array.isArray(v)) return errors.push(`${where}: expected array`); v.forEach((x, i) => checkValue(m[1], x, `${where}[${i}]`)); return; }
  if ((m = type.match(/^TMap<(\w+),\s*(.+)>$/))){ if (typeof v !== 'object' || Array.isArray(v)) return errors.push(`${where}: expected object map`);
    for (const k of Object.keys(v)){ if (enums[m[1]] && !enums[m[1]].includes(k)) errors.push(`${where}: map key '${k}' not in ${m[1]}`); checkValue(m[2], v[k], `${where}.${k}`); } return; }
  if (enums[type]){ if (!enums[type].includes(v)) errors.push(`${where}: '${v}' not a ${type} value (${enums[type].join('|')})`); return; }
  if (structs[type]) return checkStruct(type, v, where);
  if (BUILTIN[type]){ if (typeof v !== 'object') return errors.push(`${where}: expected ${type} object`); for (const k of Object.keys(v)) if (!BUILTIN[type].includes(k.toLowerCase())) errors.push(`${where}: '${k}' not a ${type} field`); return; }
  if (['float','double','int32'].includes(type)){ if (typeof v !== 'number') errors.push(`${where}: expected number`); return; }
  if (type === 'bool'){ if (typeof v !== 'boolean') errors.push(`${where}: expected bool`); return; }
  if (['FString','FName','FText'].includes(type)){ if (typeof v !== 'string') errors.push(`${where}: expected string`); return; }
  warnings.push(`${where}: unchecked type ${type}`);
}
function checkStruct(sname, obj, where){
  const F = structs[sname]; if (!F) return errors.push(`${where}: unknown struct ${sname}`);
  if (typeof obj !== 'object' || obj === null || Array.isArray(obj)) return errors.push(`${where}: expected ${sname} object`);
  for (const [k, v] of Object.entries(obj)){
    if (k.startsWith('_')) continue;   // documentation keys
    const f = F[k.toLowerCase()]; if (!f){ errors.push(`${where}.${k}: no UPROPERTY '${k}' in ${sname}`); continue; }
    checkValue(f.type, v, `${where}.${k}`);
  }
}
function rangeChecks(a, file){
  const r = a.ring || {}; const s = a.ringside || {};
  if (r.shape && r.shape !== 'None'){
    const max = r.shape === 'Octagon' ? 915.4 : 610.6;
    if (r.insideRopesCm < 426.7 || r.insideRopesCm > max) errors.push(`${file}: ring.insideRopesCm ${r.insideRopesCm} out of range`);
    if (r.matHeightCm < 60 || r.matHeightCm > 125) errors.push(`${file}: ring.matHeightCm ${r.matHeightCm} out of range`);
    const h = r.ropeHeightsCm || []; for (let i = 1; i < h.length; i++) if (h[i] <= h[i-1]) errors.push(`${file}: rope heights not ascending`);
    if (h.length && r.postHeightAboveMatCm < h[h.length-1]) errors.push(`${file}: post shorter than top rope`);
  }
  if (s.barricadeStyle && !['None','Rope'].includes(s.barricadeStyle)){
    if (s.barricadeDistanceFromRingCm < 182.9) errors.push(`${file}: barricade < 6ft from ring`);
    if (s.barricadeHeightCm < 106.7) errors.push(`${file}: barricade < 42in`);
  }
  if ((a.props || []).length > 128) errors.push(`${file}: > 128 props`);
}
const files = fs.readdirSync(DIR).filter(f => f.endsWith('.json') && !f.startsWith('_')).sort();
const rows = [];
for (const f of files){
  const a = JSON.parse(fs.readFileSync(path.join(DIR, f), 'utf8'));
  checkStruct('FBannonArenaSpec', a, f); rangeChecks(a, f);
  if (a.arenaId + '.json' !== f) errors.push(`${f}: arenaId '${a.arenaId}' does not match file name`);
  const shot = a.legacyWeb && a.legacyWeb.screenshot; if (shot && !fs.existsSync(path.join(ROOT, shot))) errors.push(`${f}: legacy screenshot missing ${shot}`);
  rows.push(`${a.arenaId.padEnd(18)} ${String(a.ring && a.ring.shape).padEnd(10)} ring ${String(a.ring && a.ring.insideRopesCm || '-').padEnd(6)} mat ${String(a.ring && a.ring.matHeightCm || '-').padEnd(5)} ropes ${JSON.stringify((a.ring && a.ring.ropeHeightsCm) || [])}`);
}
for (const v of fs.readdirSync(path.join(DIR, 'venues')).filter(f => f.endsWith('.json'))){
  const o = JSON.parse(fs.readFileSync(path.join(DIR, 'venues', v), 'utf8')); delete o.displayName; checkStruct('FBannonVenueSlot', o, 'venues/' + v);
}
console.log(rows.join('\n'));
console.log(`structs ${Object.keys(structs).length}, enums ${Object.keys(enums).length}, arenas ${files.length}`);
warnings.forEach(w => console.log('warn', w));
if (errors.length){ errors.forEach(e => console.log('ERROR', e)); process.exit(1); }
console.log('arena JSON valid against BannonArenaDefinition.h');
