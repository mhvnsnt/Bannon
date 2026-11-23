// inject.cjs — inject the BANNON_ROAM_COMBAT v1.0.0 brick into both staged HTMLs,
// right after the BANNON_GODWITHIN_OPEN_WORLD </script> block. Verifies the OPEN_WORLD
// block is present and intact, the brick is not already injected, and the injected slice
// matches the brick file exactly after. Run from the workdir.
// Usage: node inject.cjs
const fs = require('fs');
const path = require('path');

const DIR = __dirname;
const STAGE = path.join(DIR, 'stage');
const brick = fs.readFileSync(path.join(STAGE, 'tools', 'godwithin-roam-combat', 'BANNON_ROAM_COMBAT.js'), 'utf8');
const brickCore = brick.endsWith('\n') ? brick.split('\n').slice(0, -1) : brick.split('\n');
const MARKER = '<!-- BANNON_ROAM_COMBAT v1.0.0 — God Within: free-roam combat (MDickie style). See docs/ROAM_COMBAT_MIX.md. Kill switch: window.BANNON_ROAM_COMBAT_ENABLED=false -->';
const OW_START = 'window.BANNON_GODWITHIN_OPEN_WORLD = (function(){';
console.log('brick lines:', brickCore.length);

for (const file of ['BANNON_v150.html', 'BANNON_v150.src.html']) {
  const p = path.join(STAGE, file);
  const text = fs.readFileSync(p, 'utf8');
  const lines = text.split('\n');

  if (lines.some((l) => l === MARKER)) { console.error(file, ': brick ALREADY injected — refusing to double-inject'); process.exit(1); }
  if (text.indexOf('BANNON_ROAM_COMBAT') >= 0) { console.error(file, ': unexpected BANNON_ROAM_COMBAT string in base HTML'); process.exit(1); }

  // Find the OPEN_WORLD block start, then its closing </script>.
  const owIdx = lines.findIndex((l) => l === OW_START);
  if (owIdx < 0) { console.error(file, ': OPEN_WORLD block start NOT FOUND'); process.exit(1); }
  let closeIdx = -1;
  for (let i = owIdx + 1; i < lines.length; i++) {
    if (lines[i] === '</script>') { closeIdx = i; break; }
  }
  if (closeIdx < 0) { console.error(file, ': OPEN_WORLD </script> NOT FOUND'); process.exit(1); }
  // Sanity: the line just before </script> closes the IIFE, and the next non-blank
  // line starts the MDickie legacy module block (the block that follows OPEN_WORLD).
  if (lines[closeIdx - 1] !== '})();') { console.error(file, ': expected })(); before OPEN_WORLD </script>, got:', JSON.stringify(lines[closeIdx - 1])); process.exit(1); }
  console.log(file, ': OPEN_WORLD block verified (starts line', owIdx + 1, ', </script> line', closeIdx + 1, ')');

  const block = ['', MARKER, '<script>'].concat(brickCore, ['</script>']);
  const out = lines.slice(0, closeIdx + 1).concat(block, lines.slice(closeIdx + 1));
  fs.writeFileSync(p, out.join('\n'));
  console.log(file, ': injected (', brickCore.length, 'brick lines). New total lines:', out.length);

  // Verify the injected slice matches the brick file exactly.
  const verify = fs.readFileSync(p, 'utf8').split('\n');
  const m2 = verify.findIndex((l) => l === MARKER);
  if (m2 < 0) { console.error(file, ': POST-INJECTION marker missing!'); process.exit(1); }
  if (verify[m2 + 1] !== '<script>') { console.error(file, ': POST-INJECTION <script> missing!'); process.exit(1); }
  const slice2 = verify.slice(m2 + 2, m2 + 2 + brickCore.length).join('\n');
  if (slice2 !== brickCore.join('\n')) { console.error(file, ': POST-INJECTION slice mismatch!'); process.exit(1); }
  if (verify[m2 + 2 + brickCore.length] !== '</script>') { console.error(file, ': POST-INJECTION </script> missing!'); process.exit(1); }
  console.log(file, ': post-injection slice verified byte-identical to the brick file.');
}
console.log('INJECTION DONE');
process.exit(0);
