'use strict';
// Check 1: do .mcd/GLB bone names FNV-1a-64 hash-match the clip track IDs?
// Bone names from CM Punk's converted 2K26 GLB (all 2K26 chars share the rig).
const fs = require('node:fs');

const GLB = '/home/hatch/workspace/bannon-2k26-models/payload/assets/models/2k26/cm_punk/default_attire.glb';
const CATALOG = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/output/catalog.json';
const OUT = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/output/bone-hash-check.json';

function fnv1a64(text) {
  let v = 0xcbf29ce484222325n;
  for (const b of Buffer.from(text, 'utf8')) {
    v ^= BigInt(b);
    v = BigInt.asUintN(64, v * 0x100000001b3n);
  }
  return `0x${v.toString(16).toUpperCase().padStart(16, '0')}`;
}

// --- read GLB JSON chunk ---
const buf = fs.readFileSync(GLB);
const jsonLen = buf.readUInt32LE(12);
const gltf = JSON.parse(buf.subarray(20, 20 + jsonLen).toString('utf8'));
const nodes = gltf.nodes;
const skin = gltf.skins[0];
const jointNames = skin.joints.map(i => nodes[i].name);
const allNames = nodes.map(n => n.name).filter(Boolean);
console.log(`GLB: ${nodes.length} nodes, ${skin.joints.length} skin joints`);

// --- name variants to try ---
function variants(name) {
  const out = { raw: name };
  if (name.startsWith('J_')) out.noJ = name.slice(2);
  out.lower = name.toLowerCase();
  if (name.startsWith('J_')) out.noJLower = name.slice(2).toLowerCase();
  return out;
}

// --- collect track IDs from target records ---
const catalog = JSON.parse(fs.readFileSync(CATALOG, 'utf8'));
const trackSets = {}; // motion -> { file, records: [{index, trackIds}] }
for (const [mid, t] of Object.entries(catalog.targets)) {
  trackSets[mid] = t.records.map(r => ({ index: r.index, id: r.id, tracks: r.tracks, trackIds: r.trackIds }));
}
const allTrackIds = new Set();
for (const recs of Object.values(trackSets)) for (const r of recs) for (const id of r.trackIds) allTrackIds.add(id);
console.log(`distinct track IDs across all 37 target records: ${allTrackIds.size}`);

// --- hash every GLB name variant, join against track IDs ---
const variantNames = ['raw', 'noJ', 'lower', 'noJLower'];
const results = {};
for (const v of variantNames) {
  const map = new Map(); // hash -> [names]
  for (const name of allNames) {
    const vs = variants(name);
    if (!(v in vs)) continue;
    const h = fnv1a64(vs[v]);
    if (!map.has(h)) map.set(h, []);
    map.get(h).push(name);
  }
  const matchedTracks = [...allTrackIds].filter(id => map.has(id));
  const matchedJoints = jointNames.filter(n => {
    const vs = variants(n);
    return (v in vs) && allTrackIds.has(fnv1a64(vs[v]));
  });
  results[v] = {
    trackMatch: `${matchedTracks.length}/${allTrackIds.size}`,
    jointMatch: `${matchedJoints.length}/${jointNames.length}`,
    matchedTracks: matchedTracks.map(id => ({ id, names: map.get(id) })),
  };
  console.log(`variant ${v}: tracks matched ${matchedTracks.length}/${allTrackIds.size}, joints matched ${matchedJoints.length}/${jointNames.length}`);
}

// --- per-record match detail for the best variant ---
let best = variantNames.reduce((a, b) => (results[a].matchedTracks.length >= results[b].matchedTracks.length ? a : b));
console.log(`\nbest variant: ${best}`);
const bestMap = new Map();
for (const name of allNames) {
  const vs = variants(name);
  if (!(best in vs)) continue;
  bestMap.set(fnv1a64(vs[best]), name);
}
const perRecord = [];
for (const [mid, recs] of Object.entries(trackSets)) {
  for (const r of recs) {
    const matched = r.trackIds.filter(id => bestMap.has(id));
    const unmatched = r.trackIds.filter(id => !bestMap.has(id));
    perRecord.push({ motion: +mid, index: r.index, clipId: r.id, tracks: r.tracks, matched: matched.length, unmatched });
    if (unmatched.length) console.log(`  motion ${mid} idx ${r.index}: ${matched.length}/${r.tracks} matched; unmatched: ${unmatched.join(' ')}`);
    else console.log(`  motion ${mid} idx ${r.index}: ${matched.length}/${r.tracks} matched (ALL)`);
  }
}
// which joints never appear in any track?
const neverTracked = jointNames.filter(n => {
  const vs = variants(n);
  return !(best in vs) || !allTrackIds.has(fnv1a64(vs[best]));
});
console.log(`\nskin joints never appearing in any target clip track (${neverTracked.length}/${jointNames.length}):`);
console.log(neverTracked.join(', '));

fs.writeFileSync(OUT, JSON.stringify({ glb: GLB, nodes: nodes.length, joints: skin.joints.length, jointNames, allNames, distinctTrackIds: [...allTrackIds], results, bestVariant: best, perRecord, neverTracked }, null, 2));
console.log(`\nwrote ${OUT}`);
