'use strict';
// Role analysis: for each decoded record, report root-motion travel,
// hips-height trajectory (fall detection), and most-active joints.
// Role guesses are EVIDENCE-BASED GUESSES, marked as such.
const fs = require('node:fs');
const path = require('node:path');
const WORK = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode';
const summary = JSON.parse(fs.readFileSync(path.join(WORK, 'output/summary.json'), 'utf8'));
const RECORDS = path.join(WORK, 'output/records');

function byName(rec, name) { return rec.trackStats.find(t => t.name === name); }

for (const [mid, m] of Object.entries(summary.motions).sort((a, b) => a[0] - b[0])) {
  console.log(`\n===== motion ${mid} (${m.name}) =====`);
  for (const r of m.records) {
    const base = byName(r, 'base'), root = byName(r, 'J_Root'), hips = byName(r, 'J_Hips');
    const fam = r.clipId.slice(2, 4);
    // hips Y trajectory needs per-frame data: read the record JSON
    const rec = JSON.parse(fs.readFileSync(path.join(RECORDS, r.file), 'utf8'));
    const hipsTrack = rec.tracks.find(t => t.name === 'J_Hips');
    const baseTrack = rec.tracks.find(t => t.name === 'base');
    const rootTrack = rec.tracks.find(t => t.name === 'J_Root');
    const hipsY = hipsTrack.pos.map(p => p[1]);
    const q = f => hipsY[Math.min(r.frames - 1, Math.floor(f * (r.frames - 1)))];
    // XZ travel of base track
    let baseXZ = 0;
    for (let f = 1; f < r.frames; f++) {
      const dx = baseTrack.pos[f][0] - baseTrack.pos[f-1][0];
      const dz = baseTrack.pos[f][2] - baseTrack.pos[f-1][2];
      baseXZ += Math.sqrt(dx*dx + dz*dz);
    }
    const topRot = [...r.trackStats].sort((a, b) => b.rotTravel - a.rotTravel).slice(0, 5)
      .map(t => `${t.name}:${t.rotTravel.toFixed(1)}`).join(' ');
    const topPos = [...r.trackStats].filter(t => t.name !== 'base')
      .sort((a, b) => b.posRangeMag - a.posRangeMag).slice(0, 4)
      .map(t => `${t.name}:${t.posRangeMag.toFixed(2)}`).join(' ');
    console.log(`rec${r.recordIndex} [${fam}..] ${r.frames}f: ` +
      `base path=${base.posPathLen.toFixed(2)} XZ=${baseXZ.toFixed(2)} net=${base.netDisp.toFixed(2)} ` +
      `start=${JSON.stringify(base.posStart)} end=${JSON.stringify(base.posEnd)} | ` +
      `root path=${root.posPathLen.toFixed(2)} | ` +
      `hipsY start=${q(0).toFixed(2)} min=${Math.min(...hipsY).toFixed(2)} max=${Math.max(...hipsY).toFixed(2)} end=${q(1).toFixed(2)} ` +
      `mid=${q(0.5).toFixed(2)}`);
    console.log(`    topRot: ${topRot}`);
    console.log(`    topPosRange: ${topPos}`);
  }
}
