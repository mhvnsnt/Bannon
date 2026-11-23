// inject.cjs — replace the v1.0.0 BANNON_GODWITHIN_WE_DW block in both staged HTMLs with v1.1.0.
// Verifies the old slice matches the v1 brick file exactly before replacing, and the new
// slice matches the v1.1.0 brick file exactly after. Run from the workdir.
// Usage: node inject.cjs
const fs = require('fs');
const path = require('path');

const DIR = __dirname;
const v1Brick = fs.readFileSync(path.join(DIR, 'pr186', 'tools', 'godwithin-we-dw', 'BANNON_GODWITHIN_WE_DW.js'), 'utf8');
const v11Brick = fs.readFileSync(path.join(DIR, 'brick', 'BANNON_GODWITHIN_WE_DW.js'), 'utf8');
const v1Marker = '<!-- BANNON_GODWITHIN_WE_DW v1.0.0 — God Within: WE v1.8.0 + Devil Within foundation. See docs/GOD_WITHIN_WE_DEVILWITHIN.md. Kill switch: window.BANNON_GODWITHIN_WE_DW_ENABLED=false -->';
const v11Marker = '<!-- BANNON_GODWITHIN_WE_DW v1.1.0 — God Within: WE v1.8.0 100% + Devil Within 100%. See docs/GOD_WITHIN_WE_DEVILWITHIN.md. Kill switch: window.BANNON_GODWITHIN_WE_DW_ENABLED=false -->';

const v1Lines = v1Brick.split('\n');
const v11Lines = v11Brick.split('\n');
console.log('v1 brick lines:', v1Lines.length, '| v1.1.0 brick lines:', v11Lines.length);

for (const file of ['BANNON_v150.html', 'BANNON_v150.src.html']) {
  const p = path.join(DIR, 'stage', file);
  const text = fs.readFileSync(p, 'utf8');
  const lines = text.split('\n');
  const markerIdx = lines.findIndex((l) => l === v1Marker);
  if (markerIdx < 0) { console.error(file, ': v1 marker NOT FOUND'); process.exit(1); }
  if (lines[markerIdx + 1] !== '<script>') { console.error(file, ': expected <script> after marker, got:', lines[markerIdx + 1]); process.exit(1); }
  // The brick slice: lines[markerIdx+2 .. markerIdx+2+v1Core.length)
  // (The brick file ends with \n, so the split's last element is '' — the core excludes it.)
  const v1Core = v1Brick.endsWith('\n') ? v1Lines.slice(0, -1) : v1Lines;
  const slice = lines.slice(markerIdx + 2, markerIdx + 2 + v1Core.length);
  const sliceText = slice.join('\n');
  const v1Text = v1Core.join('\n');
  if (sliceText !== v1Text) {
    console.error(file, ': brick slice does NOT match the v1 brick file');
    // Show the first differing line for diagnosis.
    for (let i = 0; i < Math.max(slice.length, v1Core.length); i++) {
      if (slice[i] !== v1Core[i]) { console.error('  first diff at brick line', i + 1, '\n  html:', JSON.stringify(slice[i]), '\n  v1  :', JSON.stringify(v1Core[i])); break; }
    }
    process.exit(1);
  }
  const closeIdx = markerIdx + 2 + v1Core.length;
  if (lines[closeIdx] !== '</script>') { console.error(file, ': expected </script> at line', closeIdx + 1, ', got:', lines[closeIdx]); process.exit(1); }
  console.log(file, ': v1 block verified (marker line', markerIdx + 1, ', brick', v1Core.length, 'lines, </script> line', closeIdx + 1, ')');

  // Replace marker .. </script> with the v1.1.0 block.
  const v11Core = v11Brick.endsWith('\n') ? v11Lines.slice(0, -1) : v11Lines;
  const replacement = [v11Marker, '<script>'].concat(v11Core, ['</script>']);
  const out = lines.slice(0, markerIdx).concat(replacement, lines.slice(closeIdx + 1));
  fs.writeFileSync(p, out.join('\n'));
  console.log(file, ': injected v1.1.0 (', v11Core.length, 'brick lines). New total lines:', out.length);

  // Verify the new slice matches the v1.1.0 brick file exactly.
  const verify = fs.readFileSync(p, 'utf8').split('\n');
  const m2 = verify.findIndex((l) => l === v11Marker);
  const slice2 = verify.slice(m2 + 2, m2 + 2 + v11Core.length).join('\n');
  if (slice2 !== v11Core.join('\n')) { console.error(file, ': POST-INJECTION slice mismatch!'); process.exit(1); }
  if (verify[m2 + 2 + v11Core.length] !== '</script>') { console.error(file, ': POST-INJECTION </script> missing!'); process.exit(1); }
  console.log(file, ': post-injection slice verified byte-identical to the v1.1.0 brick file.');
}
console.log('INJECTION DONE');
process.exit(0);
