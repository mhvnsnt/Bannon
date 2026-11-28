// process_bank.js — Node worker for lane (c) full AnimIT decode.
// One pass per clip: parse, classify (bone-hash resolution vs the 166-joint
// skeleton), finite-check inline, round (t:4dp q:6dp, PR #231 standard),
// write staged skeleton clips, emit a per-bank report fragment.
// Usage: node process_bank.js <tmpdir> <manifest.json> <stagedir> <skel.json>
//        <names.json> <src_file> <archive> <out-fragment.json>
// skel.json: {"<FNV1a64 hex>": "<joint name>", ...}
// names.json: {"<motion_id>": "<move name>", ...}
const fs = require('fs');

const [tmpdir, manPath, stageDir, skelPath, namesPath, srcFile, archive, outPath] =
  process.argv.slice(2);
const skel = JSON.parse(fs.readFileSync(skelPath, 'utf8'));
const names = JSON.parse(fs.readFileSync(namesPath, 'utf8'));
const man = JSON.parse(fs.readFileSync(manPath, 'utf8'));

const rnd = (x, n) => {
  const r = Math.round(x * 10 ** n) / 10 ** n;
  return r === 0 ? 0 : r;
};

const stats = {
  entries: man.entries ?? null, decoded: man.decoded ?? null,
  skipped: man.skipped ?? null, skeleton: 0, non_skeleton: 0,
  partial: 0, duplicate: 0, failed: 0, bytes: 0, done: true,
};
const clips = [];
const seenInBank = new Set();

for (const c of man.clips || []) {
  const chash = c.clip_hash;
  if (seenInBank.has(chash)) {
    stats.duplicate += 1;
    clips.push({ clip_hash: chash, motion_id: c.motion_id, frames: c.frames,
      tracks: c.tracks, class: 'duplicate',
      reason: 'same hash twice in this bank', source_file: srcFile, landed: false });
    continue;
  }
  seenInBank.add(chash);
  const doc = JSON.parse(fs.readFileSync(tmpdir + '/' + c.file, 'utf8'));
  let named = 0, finite = true;
  for (const b of doc.bones) {
    if (skel[b.hash]) named += 1;
    for (const v3 of b.t) for (const v of v3) if (!Number.isFinite(v)) finite = false;
    for (const v4 of b.q) for (const v of v4) if (!Number.isFinite(v)) finite = false;
  }
  if (c.finite === false) finite = false;
  let cls, reason = null;
  if (!finite) { cls = 'failed'; reason = 'non-finite sample'; stats.failed += 1; }
  else if (named >= 20) { cls = 'skeleton'; stats.skeleton += 1; }
  else if (named === 0) {
    cls = 'non-skeleton';
    reason = `0/${c.tracks} tracks resolve to named joints (facial/camera/object)`;
    stats.non_skeleton += 1;
  } else {
    cls = 'partial';
    reason = `${named}/${c.tracks} tracks resolve to named joints`;
    stats.partial += 1;
  }
  const entry = {
    clip_hash: chash, motion_id: c.motion_id,
    move_name: names[String(c.motion_id)] || ('motion ' + c.motion_id),
    frames: c.frames, tracks: c.tracks, named_tracks: named, finite,
    reduced: c.reduced ?? null, class: cls,
    source_file: srcFile, source_archive: archive, landed: false,
  };
  if (reason) entry.reason = reason;
  if (cls === 'skeleton') {
    for (const b of doc.bones) {
      b.t = b.t.map((v3) => v3.map((v) => rnd(v, 4)));
      b.q = b.q.map((v4) => v4.map((v) => rnd(v, 6)));
    }
    doc.move_name = entry.move_name;
    doc.source_file = srcFile;
    doc.source_archive = archive;
    doc.rounded = 't:4dp q:6dp';
    const out = JSON.stringify(doc);
    fs.writeFileSync(stageDir + '/' + chash + '.json', out);
    entry.bytes = Buffer.byteLength(out);
    stats.bytes += entry.bytes;
  }
  clips.push(entry);
}
const nClips = (man.clips || []).length;
if (man.entries != null && nClips < man.entries) {
  stats.failed += man.entries - nClips;
}
fs.writeFileSync(outPath, JSON.stringify({ bank: srcFile, stats, clips }));
console.log(JSON.stringify({ bank: srcFile, stats }));
