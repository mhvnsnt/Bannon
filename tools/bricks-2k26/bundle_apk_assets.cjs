#!/usr/bin/env node
/* bundle_apk_assets.cjs — PUT THE GAME'S ASSETS INSIDE THE GAME.
 *
 *   node scripts/bundle_apk_assets.cjs <stamped.html> <android/app/src/main/assets>
 *   node scripts/bundle_apk_assets.cjs --report        # what would be bundled, and what streams
 *
 * OWNER: "I'm still seeing the procedural three js models that aren't ever supposed to appear
 * unless selected."
 *
 * Not a bug in the procedural ban, and not a bug in the loader. THE MODELS ARE NOT ON THE PHONE.
 * The APK bundle step copied index.html, manifest.json, icons, assets/moves, assets/mocap and
 * assets/audio — and NOTHING ELSE. assets/models was never in the list. Every character GLB was a
 * multi-megabyte fetch from raw.githubusercontent.com, on mobile data, at the exact moment a match
 * starts. When that is slow or refused the loader falls back to the procedural body, which is
 * precisely what he keeps seeing. Bundling was never a size problem: the 59 WIRED models total
 * 36.6 MB. The 3.6 GB in assets/models is intermediates and backups, not what the game loads.
 *
 * assets/vendor was missing too, and that one is worse: it holds three.js, GLTFLoader, FBXLoader,
 * the post-processing chain and the meshopt decoder. They were vendored specifically so the engine
 * is not hostage to the network — and then the APK shipped without them, so every launch fell back
 * to the CDN tags to boot at all.
 *
 * WHAT GETS BUNDLED, and why each one:
 *   assets/vendor      the engine itself. Nothing works before these parse.
 *   assets/ring        ring textures — small, and visible in every single match.
 *   assets/js          game scripts (KayKit crowd/props) — 12 KB, and a literal <script src> the
 *                      offline build must resolve without the CDN (shipping gate #7).
 *   assets/models      only the GLBs whose filename actually appears in the shipped HTML. Wiring is
 *                      the test, not the directory listing, or the APK carries 3.6 GB of workbench.
 *   assets/moves/clips only the captures named by combat_clip_map.json — the ones a strike or a
 *                      grapple reaches on the hot path. 27 clips, 7.6 MB.
 * WHAT KEEPS STREAMING: the other ~950 clips (257 MB), the tag captures (77 MB — a tag match can
 * afford to wait), environments, props. Those are opt-in content, not the first ten seconds.
 * assets/characters also streams: 31 wired character folders, 69 GLBs, 1,300 MB (measured with
 * git ls-tree -r -l HEAD -- assets/characters/, 2026-11-20) — too big for GitHub Pages or an APK.
 * It is listed in the STREAMED set in scripts/verify_shipping.cjs gate 7 so the gate knows the
 * choice is deliberate. Compressing those 1,300 MB is a follow-up; it is NOT done here.
 */
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const ROOT = path.dirname(__dirname);
const REPORT = process.argv.includes('--report');
const HTML_IN = process.argv[2] || path.join(ROOT, 'BANNON_v150.html');
const DEST    = process.argv[3] || path.join(ROOT, 'android/app/src/main/assets');

const R = p => path.join(ROOT, p);
const key = n => String(n).toUpperCase().replace(/[^A-Z0-9]/g, '_');
const MB = b => (b / 1048576).toFixed(1) + ' MB';

const html = fs.readFileSync(fs.existsSync(HTML_IN) ? HTML_IN : R('BANNON_v150.html'), 'utf8');

function walkFiles(dir, out){
  out = out || [];
  if (!fs.existsSync(dir)) return out;
  for (const e of fs.readdirSync(dir, { withFileTypes:true })){
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walkFiles(p, out); else out.push(p);
  }
  return out;
}

// ── pick the files ────────────────────────────────────────────────────────────────────────────
const picks = [];      // {rel, bytes}
const seenRel = new Set();
const add = rel => { const abs = R(rel);
  if (seenRel.has(rel)) return;                      // a JSON can be both named and inside a copied dir
  if (fs.existsSync(abs) && fs.statSync(abs).isFile()){
    seenRel.add(rel); picks.push({ rel, bytes: fs.statSync(abs).size }); } };

// assets/models/props are the weapons and furniture a stipulation match spawns (chair, ladder,
// table); assets/models/mdickie_char are base attires. Both are small and both appear DURING a
// match, which is the worst possible moment to discover they are a CDN round trip away.
// assets/tron are the per-character entrance videos — baked silent and tron-sized, 0.38 MB for a
// 21-second clip. They play at the exact moment an entrance starts, which is the worst possible
// time to be waiting on a download.
// assets/models/arena_props (0.9 MB): the KayKit walls/pillars/torches assets/js/bannon_kaykit.js
// loads BY NAME at runtime ('wall' + '.gltf.glb'), so no filename is literal in the HTML and the
// wired-model scan above can never find them. Measured 2026-11-21 playing the bundled payload by
// touch (tools/harness/phone_play.cjs --site): 22 of them 404'd in every match. The KayKit CROWD
// (assets/models/crowd, 6 MB) is deliberately NOT bundled — it is opt-in now (see bannon_kaykit.js).
// assets/reference/modhunt/glb/rings (~0.4 MB): the six/eight-sided ring GLBs
// (sixsided_*.glb, eightsided_*.glb) load BY NAME at runtime
// (BANNON_RING_NSIDED: RING_DIR + file), so the wired-model scan above can never find them
// — same trap as the KayKit props.
// PATCHED 2026-11-23 (show-mode wiring lane): the 2K26 kit dir
// (assets/reference/wwe2k26/glb/arena/) and the 2K19 arena dirs had the same
// by-name problem and were in NEITHER list — they are now listed, in BOTH
// lists, in the same PR as the append. APK SIZE NOTE: these dirs ship whole;
// the 2K19 arena sets are the biggest unknown here — if the APK size budget
// breaks, switch the 2K19 dirs to wired-only (filenames literal in the HTML)
// instead of dropping them silently. Same for clips-animit: it ships whole
// here; the gzip-everything pass below only covers assets/moves/clips, so a
// follow-up should extend it to clips-animit if size demands.
for (const dir of ['assets/vendor', 'assets/ring', 'assets/js', 'assets/models/props',
                   'assets/models/mdickie_char', 'assets/mocap/open', 'assets/tron', 'assets/models/arena_props',
                   'assets/reference/modhunt/glb/rings',
                   // Front-end data for the shows / creation suite / God Within / match-type and mode
                   // screens (Muse's 2026-11-20/21 wave). All fetched at runtime, ~11 MB together;
                   // shipping gate #7 named every one of them when they landed without being bundled.
                   'assets/images', 'assets/portraits', 'assets/data/godwithin', 'assets/ui/themes',
                   'assets/creation', 'assets/matchtypes', 'assets/modes', 'assets/shows',
                   // PATCHED 2026-11-23 (show-mode wiring lane) — by-name loads, same PR
                   // as the append; parity with tools/hosting/build_deploy_tree.py WHOLE_DIRS.
                   'assets/moves/2k26/clips-animit',
                   'assets/reference/wwe2k26/glb/arena', 'assets/reference/wwe2k26/arenas',
                   'assets/reference/wwe2k19/glb/arenas', 'assets/reference/wwe2k19/textures',
                   'assets/data/wwe2k26-sdb', 'assets/props/2k26',
                   'assets/reference/wwe2k26/glb/props',
                   // PATCHED 2026-11-23 (choosable wiring lane) — parity with
                   // tools/hosting/build_deploy_tree.py WHOLE_DIRS. The
                   // choosable creation brick fetches MOVESET_CREATOR_MOVES.json
                   // + k26 clip roles by name from assets/moves/2k26 (15
                   // entries, 22.7 MB in repo). assets/images + assets/portraits
                   // were already in this list.
                   'assets/moves/2k26'])
  for (const f of walkFiles(R(dir))) add(path.relative(ROOT, f));

// ── EVERY JSON MANIFEST THE GAME NAMES OUT LOUD ───────────────────────────────────────────────
// Found by running the bundle OFFLINE with the internet blocked and reading the 404s: the models
// loaded fine and the game still asked for fbx_move_map.json, bannon_move_library.json,
// mdickie_weapons.json, procedural_clips.json, bannon_dialogue.json and venues.json. Those are
// MANIFESTS — the small files that tell the game what exists — and several live inside directories
// that are deliberately streamed for their bulk (assets/models/env is 200 MB of GLB and one small
// venues.json). Streaming the bulk is right; streaming the index of the bulk is not, because the
// system that reads it goes quiet with no error at all.
// Only paths written LITERALLY in the shipped HTML: 24 files, 4.1 MB. Names built at runtime
// (clips/<MOVE>.json) stay streamed — that is the 250 MB we are deliberately not shipping.
for (const m of html.matchAll(/assets\/[A-Za-z0-9_.\/-]+\.json/g)) add(m[0]);

// BATCH 3 (2026-11-23): the moveset-creator data JSON. The Batch 3 fragment
// BANNON_MOVESET_CREATOR.html fetches this literal path, so the scan above
// picks it up once the fragment is appended — but this explicit add() covers
// the case where the bundle runs before the append lands (add() silently
// skips a missing file, so this is safe). Mirror of EXTRA_FILES in
// tools/hosting/build_deploy_tree.py. VM lane copies the JSON from
// bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json to this repo path.
add('assets/moves/2k26/MOVESET_CREATOR_MOVES.json');

// models: WIRED ONLY. A filename that never appears in the shipped HTML is not part of the game.
let modelBytes = 0, modelCount = 0;
if (fs.existsSync(R('assets/models'))){
  for (const f of fs.readdirSync(R('assets/models'))){
    if (!f.endsWith('.glb') || !html.includes(f)) continue;
    add('assets/models/' + f); modelCount++;
    modelBytes += fs.statSync(R('assets/models/' + f)).size;
  }
}

// ── EVERY CAPTURE, GZIPPED ────────────────────────────────────────────────────────────────────
// Owner, repeatedly: "none of the hundreds of animations are showing or legible or happening".
// Bundling only the 27 hot ones left 946 captures a CDN round trip away, fired at the instant a
// move plays — and a move lasts a fraction of a second while the fetch does not, so the body
// played nothing and the move looked procedural. MEASURED: 257.2 MB of keyframe JSON gzips to
// 8-9%, about 22 MB, which fits. Nothing is rounded or re-encoded; these are the exact baked bytes,
// just compressed. The game inflates them with fflate, which is already vendored for FBXLoader.
let gzCount = 0, gzRaw = 0, gzOut = 0;
if (!REPORT){
  const dir = R('assets/moves/clips');
  if (fs.existsSync(dir)){
    const outDir = path.join(DEST, 'assets/moves/clips');
    fs.mkdirSync(outDir, { recursive:true });
    // A handful of clip files are named LITERALLY in the HTML (core.json, index.json, and the two
    // owner captures) and are fetched directly rather than through the clip helper, so they are
    // already being copied uncompressed. Do not also write a .jgz for those: one basename, one
    // file, and aapt cannot possibly consider them duplicates however it treats the extension.
    const literal = new Set(picks.filter(x => x.rel.startsWith('assets/moves/clips/'))
                                 .map(x => path.basename(x.rel)));
    for (const f of fs.readdirSync(dir)){
      if (!f.endsWith('.json') || literal.has(f)) continue;
      const raw = fs.readFileSync(path.join(dir, f));
      const gz = zlib.gzipSync(raw, { level: 9 });
      // ── NOT ".gz". ANDROID'S ASSET MERGER TREATS IT AS A COMPRESSION MARKER ─────────────
      // Measured, build 199 failed on it: aapt strips the .gz and then sees X.json and X.json.gz
      // as the SAME asset — "Resource and asset merger: Duplicate resources", one error per clip.
      // .jgz is not a compression extension anybody special-cases, so the bytes ship untouched.
      fs.writeFileSync(path.join(outDir, f + '.jgz'), gz);
      gzCount++; gzRaw += raw.length; gzOut += gz.length;
    }
  }
} else {
  const dir = R('assets/moves/clips');
  if (fs.existsSync(dir)) for (const f of fs.readdirSync(dir)){
    if (!f.endsWith('.json')) continue;
    const raw = fs.readFileSync(path.join(dir, f));
    gzCount++; gzRaw += raw.length; gzOut += zlib.gzipSync(raw, { level: 9 }).length;
  }
}

// The hot combat set used to ALSO be shipped uncompressed, to spare the first strike of a match an
// inflate. That is what collided with the gzipped copy in Android's asset merger, and it was never
// worth much: gunzipSync on a clip this size is about a millisecond. ONE file per clip, compressed.
let clipCount = 0, clipBytes = 0;

const total = picks.reduce((n, p) => n + p.bytes, 0);

if (REPORT){
  console.log('\n===== APK ASSET BUNDLE =====');
  console.log('  vendor + ring   ' + picks.filter(p=>/^assets\/(vendor|ring)/.test(p.rel)).length + ' files');
  console.log('  models          ' + modelCount + ' wired GLBs        ' + MB(modelBytes));
  console.log('  ---------------------------------------------');
  console.log('  all captures    ' + gzCount + ' gzipped          ' + MB(gzRaw) + ' -> ' + MB(gzOut) +
              '  (' + (100*gzOut/Math.max(1,gzRaw)).toFixed(0) + '%)');
  console.log('  ---------------------------------------------');
  console.log('  TOTAL           ' + (picks.length + gzCount) + ' files            ' + MB(total + gzOut));
  console.log('\n  still streamed from the CDN: environments (200 MB), raw mocap FBX (1.2 GB),');
  console.log('  reference art, characters (1,300 MB / 69 GLBs — too big to bundle).');
  console.log('  Every ANIMATION now ships in the package.');
  process.exit(0);
}

// ── copy ──────────────────────────────────────────────────────────────────────────────────────
let copied = 0;
for (const p of picks){
  const dst = path.join(DEST, p.rel);
  fs.mkdirSync(path.dirname(dst), { recursive:true });
  fs.copyFileSync(R(p.rel), dst);
  copied++;
}
console.log('bundled ' + (copied + gzCount) + ' asset files into the APK (' + MB(total + gzOut) + '): ' +
            modelCount + ' wired models, ' + gzCount + ' captures gzipped ' + MB(gzRaw) + ' -> ' + MB(gzOut) +
            ', engine vendor + ring art');
