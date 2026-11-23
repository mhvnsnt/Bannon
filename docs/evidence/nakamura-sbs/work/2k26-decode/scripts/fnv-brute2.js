'use strict';
// Expanded clip-name brute force for the 4 target motions.
// Targets: the 37 decoded record IDs. Tries many template families.
const fs = require('node:fs');

function clipNameId(name) {
  let value = 0xcbf29ce484222325n;
  for (const byte of Buffer.from(name.toLowerCase(), 'utf8')) {
    value ^= BigInt(byte);
    value = BigInt.asUintN(64, value * 0x100000001b3n);
  }
  return `0x${value.toString(16).toUpperCase().padStart(16, '0')}`;
}

const catalog = JSON.parse(fs.readFileSync('/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/output/catalog.json', 'utf8'));
const targets = new Map(); // id -> {motion, index}
for (const [mid, t] of Object.entries(catalog.targets)) {
  for (const r of t.records) targets.set(r.id, { motion: +mid, index: r.index });
}
console.log(`targets: ${targets.size} record IDs`);

const MOTIONS = { 33025: ['kinshasa', 'kinshasa1', 'kinshasa_1', 'knee'], 33400: ['kinshasa', 'kinshasa3', 'kinshasa_3', 'knee'], 42582: ['kinshasa', 'kinshasa2', 'kinshasa_2', 'knee'], 50821: ['landslide'] };
const letters = 'abcdefghijklmnopqrstuvwxyz'.split('');
const nums = Array.from({ length: 40 }, (_, i) => String(i).padStart(2, '0'));
const genders = ['m', 'f', 'wm', 'male', 'female', 'man', 'woman', 'a', 'b', 'c', 'd', 'x', ''];
const parts = ['', '_facial', '_body', '_main', '_full', '_anim', '_upper', '_lower'];
const roles = ['attacker', 'receiver', 'atk', 'vic', 'victim', 'a', 'b', 'p1', 'p2', 'self', 'opp', 'opponent', 'give', 'take', 'offense', 'defense'];

const candidates = new Set();
function add(s) { candidates.add(s); }
for (const [m, words] of Object.entries(MOTIONS)) {
  const mforms = [m, String(m).padStart(5, '0'), String(m).padStart(6, '0'), String(m).padStart(4, '0')];
  for (const mf of mforms) {
    add(mf);
    for (const n of nums) { add(`${mf}_${n}`); add(`${mf}_${n}_c0`); add(`${mf}_${n}_c1`); }
    for (const L of letters) {
      for (const n of nums) {
        for (const g of genders) {
          for (const p of parts) {
            add(g ? `${mf}_${L}_${n}_${g}${p}` : `${mf}_${L}_${n}${p}`);
          }
        }
        add(`${mf}_${L}_${n}`);
      }
      add(`${mf}_${L}`);
    }
    for (const w of words) {
      add(`${mf}_${w}`); add(`${w}_${mf}`); add(`${w}_${mf}_a`); add(`${w}_${mf}_b`);
      add(`${mf}_${w}_a`); add(`${mf}_${w}_b`);
      for (const L of letters) add(`${mf}_${w}_${L}`);
    }
    for (const r of roles) {
      add(`${mf}_${r}`); add(`${r}_${mf}`);
      for (const L of letters) add(`${mf}_${L}_${r}`);
      for (const n of nums.slice(0, 10)) add(`${mf}_${r}_${n}`);
    }
    // no-underscore variants
    for (const L of letters) for (const n of nums.slice(0, 10)) { add(`${mf}${L}${n}`); add(`${mf}${L}${n}m`); add(`${mf}${L}${n}f`); }
  }
  // nakamura-prefixed
  for (const w of words) { add(`nakamura_${w}`); add(`nakamura_${w}_a`); add(`nakamura_${w}_b`); add(`${w}_nakamura`); }
}
console.log(`candidates: ${candidates.size}`);
const hits = [];
let n = 0;
for (const name of candidates) {
  const id = clipNameId(name);
  if (targets.has(id)) hits.push({ name, id, ...targets.get(id) });
  n++;
}
console.log(`tested ${n}, hits: ${hits.length}`);
for (const h of hits) console.log(`  HIT ${h.name} -> ${h.id} (motion ${h.motion} rec${h.index})`);
if (!hits.length) console.log('no hits in this template set');
