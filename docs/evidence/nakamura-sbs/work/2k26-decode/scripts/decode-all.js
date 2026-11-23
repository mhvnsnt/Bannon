'use strict';
// Decode ALL target records (Kinshasa 1/2/3 + Landslide, 37 records) to
// per-record JSON: frames x joints of pos + rot-vec + quat, with bone names.
// Also writes a per-record stats summary for the role analysis.
const fs = require('node:fs');
const path = require('node:path');
const { decodeRecord } = require('./decode-record');

const WORK = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode';
const CLIPS_DIR = '/home/hatch/workspace/nakamura-side-by-side/clips/2k26';
const OUT_DIR = path.join(WORK, 'output/records');
fs.mkdirSync(OUT_DIR, { recursive: true });

const catalog = JSON.parse(fs.readFileSync(path.join(WORK, 'output/catalog.json'), 'utf8'));
const chk = JSON.parse(fs.readFileSync(path.join(WORK, 'output/bone-hash-check.json'), 'utf8'));
const boneNames = new Map(chk.results.raw.matchedTracks.map(m => [m.id, m.names[0]]));
boneNames.set('0x9A7CE19BAA54C278', 'base'); // dictionary brute-force hit

const r6 = v => Math.round(v * 1e6) / 1e6;
function dist(a, b) { return Math.sqrt((a[0]-b[0])**2 + (a[1]-b[1])**2 + (a[2]-b[2])**2); }

function trackStats(t) {
  const n = t.pos.length;
  const min = [Infinity, Infinity, Infinity], max = [-Infinity, -Infinity, -Infinity];
  let pathLen = 0, rotTravel = 0, maxRot = 0, sumRot = 0, nanCount = 0;
  for (let f = 0; f < n; f++) {
    for (let c = 0; c < 3; c++) {
      const p = t.pos[f][c], r = t.rot[f][c];
      if (!Number.isFinite(p) || !Number.isFinite(r)) nanCount++;
      if (p < min[c]) min[c] = p;
      if (p > max[c]) max[c] = p;
    }
    const rl = Math.sqrt(t.rot[f][0]**2 + t.rot[f][1]**2 + t.rot[f][2]**2);
    if (rl > maxRot) maxRot = rl;
    sumRot += rl;
    if (f > 0) {
      pathLen += dist(t.pos[f], t.pos[f - 1]);
      rotTravel += dist(t.rot[f], t.rot[f - 1]);
    }
  }
  const range = [max[0]-min[0], max[1]-min[1], max[2]-min[2]];
  return {
    name: t.name, id: t.id,
    posMin: min.map(r6), posMax: max.map(r6), posRange: range.map(r6),
    posRangeMag: r6(Math.sqrt(range[0]**2 + range[1]**2 + range[2]**2)),
    posPathLen: r6(pathLen),
    posStart: t.pos[0].map(r6), posEnd: t.pos[n-1].map(r6),
    netDisp: r6(dist(t.pos[0], t.pos[n-1])),
    maxRotVec: r6(maxRot), meanRotVec: r6(sumRot / n), rotTravel: r6(rotTravel),
    skipped: t.groupsSkipped, nanCount,
  };
}

const summary = { generated: new Date().toISOString(), boneMapNote: 'raw GLB bone name FNV-1a-64; base = dictionary hit for 0x9A7CE19BAA54C278', motions: {} };
let totalExact = 0, totalRecords = 0;
for (const [mid, t] of Object.entries(catalog.targets).sort((a, b) => a[0] - b[0])) {
  const buf = fs.readFileSync(path.join(CLIPS_DIR, t.file));
  summary.motions[mid] = { name: t.name, file: t.file, records: [] };
  for (const r of t.records) {
    const d = decodeRecord(buf, r.index, boneNames);
    totalRecords++;
    const padOk = (d.totalBits - d.consumedBits) < 64;
    if (d.exact || padOk) totalExact++;
    const out = {
      source: t.file, clipId: d.clipId, recordIndex: d.recordIndex,
      motionId: d.motionId, motionName: t.name, fps: d.fps, frames: d.frames,
      header40: d.header40, trackCount: d.trackCount,
      exact: d.exact, consumedBits: d.consumedBits, totalBits: d.totalBits,
      tracks: d.tracks.map(tr => ({
        track: tr.track, id: tr.id, name: tr.name, groupsSkipped: tr.groupsSkipped,
        pos: tr.pos.map(p => p.map(r6)),
        rot: tr.rot.map(p => p.map(r6)),
        quat: tr.quat.map(p => p.map(r6)),
      })),
    };
    const fname = `m${mid}_${t.name.toLowerCase().replace(/[^a-z0-9]+/g, '-')}_rec${r.index}.json`;
    fs.writeFileSync(path.join(OUT_DIR, fname), JSON.stringify(out));
    const stats = d.tracks.map(trackStats);
    const nanTotal = stats.reduce((a, s) => a + s.nanCount, 0);
    summary.motions[mid].records.push({
      file: fname, clipId: d.clipId, recordIndex: r.index, frames: d.frames,
      tracks: d.trackCount, header40: d.header40, fps: d.fps,
      exact: d.exact, padBits: d.totalBits - d.consumedBits, maxSegments: d.maxSegments,
      nanCount: nanTotal, trackStats: stats,
    });
    console.log(`m${mid} rec${r.index}: ${d.frames}f ${d.trackCount}t exact=${d.exact} padBits=${d.totalBits - d.consumedBits} maxSeg=${d.maxSegments} NaN=${nanTotal} -> ${fname}`);
  }
}
fs.writeFileSync(path.join(WORK, 'output/summary.json'), JSON.stringify(summary, null, 2));
console.log(`\ndecoded ${totalRecords} records, ${totalExact} exact-or-padding-ok`);
console.log(`wrote ${OUT_DIR}/ + output/summary.json`);
