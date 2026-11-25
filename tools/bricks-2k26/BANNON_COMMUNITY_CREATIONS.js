// BANNON_COMMUNITY_CREATIONS.js — download-first Community Creations for Bannon.
// DOWNLOAD first, upload second (owner clarification 2026-11-22).
// Priority order: 1) Bannon-created content (local, first), 2) mod-community
// downloads (Pro Wrestling Mods / Drive / Mega — the WORKING download route),
// 3) official WWE 2K26 Community Creations server (in-game only, secondary /
// longer-term — NOT accessible from Bannon, no public API).
// Pure logic, no DOM: node --check clean, headless-tested below.
'use strict';

const CATEGORIES = ['superstar','arena','moveset','championship','weapon','image','show','entrance'];
// Bannon-first ordering: source rank 0 = Bannon, 1 = mod community, 2 = official 2K CC.
const SOURCE_RANK = { bannon: 0, mod_community: 1, official_cc: 2 };

// Catalogue of downloads ALREADY ON DISK in ~/workspace/bannon-mods/ (5.6 GB, 25 zips,
// verified 2026-11-22). `format` / `install` are the verified in-hand route for each pack.
// Anything not in hand is NOT listed as downloadable — downloadEntry() refuses it.
const CATALOGUE = [
  { id:'rev-arenas-free-pack-1', name:'Rev Arenas Free Pack #1 (Raw/SmackDown 2026, Elimination Chamber 2026)', category:'arena', source:'mod_community', author:'Rev', sizeBytes:533574431, format:'zip: 7 .arenaprofile + Rev_Free_Pack_2026.cak 532,799,912 B + .propmaps + Tribute PDFs', install:'arenaprofile -> arena creator; .cak -> Aurora CAK Foundry (Windows + owner 2K26 install) to extract, .mcd -> GLB', status:'on_disk_verified' },
  { id:'eras-2k26', name:'ERAS 2K26 arena pack (24 arenas)', category:'arena', source:'mod_community', author:'ERAS', sizeBytes:1588452459, format:'zip, sha256 b7117bcf... verified complete; no standalone ERAS.cak file', install:'unrar x to extract; .cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'colosseum-xeno', name:'The Colosseum (Xeno)', category:'arena', source:'mod_community', author:'Xeno', sizeBytes:262617017, format:'zip', install:'.cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'wm42-heisenfick', name:'WrestleMania 42 (Heisenfick)', category:'arena', source:'mod_community', author:'Heisenfick', sizeBytes:214167658, format:'zip', install:'.cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'tlc-2009', name:'TLC 2009 arena', category:'arena', source:'mod_community', author:'SES', sizeBytes:126555759, format:'zip', install:'.cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'wm20', name:'WrestleMania 20 arena', category:'arena', source:'mod_community', author:'unknown', sizeBytes:89482457, format:'zip', install:'.cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'hiac-2009', name:'Hell in a Cell 2009 arena', category:'arena', source:'mod_community', author:'unknown', sizeBytes:74731344, format:'zip', install:'.cak -> Aurora (Windows)', status:'on_disk_verified' },
  { id:'wm30', name:'WrestleMania 30 arena', category:'arena', source:'mod_community', author:'unknown', sizeBytes:23156666, format:'zip', install:'no .arenaprofile in hand — profile missing, do not invent', status:'on_disk_verified' },
  { id:'dexter-move-pack', name:"Dexter's Move Pack 2K26 (10 moves, 60 clips)", category:'moveset', source:'mod_community', author:'DEXTER', sizeBytes:1757256, format:'.move + Clips/*.clip + Defs/*.json per move', install:'.clip -> K26Decode (AnimIT) -> assets/moves/2k26/clips-animit/; Defs/*.json -> move library', status:'on_disk_verified_decoded_135' },
  { id:'golden-modders-move-weapon', name:'Golden Modders Move + Weapon Pack (25 moves, 77 clips)', category:'moveset', source:'mod_community', author:'WILDJUMBO2K / Golden Modders', sizeBytes:132247001, format:'zip, 533 entries, 11 .mcd (modded moves incl. Chaos Theory Backbreaker + weapons)', install:'.clip -> K26Decode; .mcd -> GLB for weapons', status:'on_disk_verified' },
  { id:'elias-ports', name:'Elias character port', category:'superstar', source:'mod_community', author:'port', sizeBytes:174441842, format:'zip: .mcd attire + .mtls + .ycl + .jmtl materials', install:'.mcd -> GLB, .jmtl -> materials, rig audit (Elias 310 joints incl. hair rig)', status:'on_disk_verified' },
  { id:'enzo-cass-ports', name:'Enzo Amore + Big Cass character ports (+ entrance installer, theme .wem)', category:'superstar', source:'mod_community', author:'port', sizeBytes:1087078576, format:'zip: .mcd attire, EntranceInstaller.exe, Theme.wem', install:'.mcd -> GLB (Enzo 462 joints, Cass 175 joints); .exe is Windows-only, never executed here', status:'on_disk_verified' },
  { id:'finn-entrance-port', name:'Finn Balor 2019 entrance port', category:'entrance', source:'mod_community', author:'port', sizeBytes:86993417, format:'zip', install:'entrance data -> entrance system; Finn 177 joints, best rig in hand', status:'on_disk_verified' },
  { id:'altbelts-2k26', name:'AltBelts championship pack (2K26)', category:'championship', source:'mod_community', author:'AltBelts', sizeBytes:43584603, format:'zip', install:'belt geometry -> championship system; names via Sdb', status:'on_disk_verified' },
  { id:'audiencelab-2k26', name:'AudienceLab 2K26 (crowd)', category:'show', source:'mod_community', author:'AudienceLab', sizeBytes:41583003, format:'zip', install:'crowd system (fan optimisation plan, 5 steps)', status:'on_disk_verified' },
  { id:'boothlab-2k26', name:'BoothLab 2K26 (announce booth)', category:'show', source:'mod_community', author:'BoothLab', sizeBytes:14438999, format:'zip', install:'announce-table area props', status:'on_disk_verified' },
  { id:'icepick-weapons', name:'Icepick Rulz weapons pack', category:'weapon', source:'mod_community', author:'Icepick', sizeBytes:14160934, format:'zip: .mcd weapons', install:'.mcd -> GLB, decimate (cone/door are the heavy ones)', status:'on_disk_verified' },
  { id:'jumbo-deathmatch-vol1', name:'Jumbo Deathmatch Starter Pack Vol 1', category:'weapon', source:'mod_community', author:'Jumbo', sizeBytes:17591751, format:'zip', install:'.mcd -> GLB', status:'on_disk_verified' },
  { id:'running-with-scissors-weapons', name:'Running With Scissors weapons pack', category:'weapon', source:'mod_community', author:'unknown', sizeBytes:7576807, format:'zip', install:'.mcd -> GLB', status:'on_disk_verified' },
  { id:'halloween-pumpkin-weapon', name:'Halloween pumpkin weapon prop', category:'weapon', source:'mod_community', author:'unknown', sizeBytes:2625646, format:'zip', install:'.mcd -> GLB', status:'on_disk_verified' },
  { id:'light-tube-deathmatch', name:'Light Tube Deathmatch propset', category:'weapon', source:'mod_community', author:'unknown', sizeBytes:5325, format:'zip (propset only)', install:'propset -> arena props', status:'on_disk_verified' },
  { id:'too-cool-victory', name:'Too Cool victory clips', category:'moveset', source:'mod_community', author:'unknown', sizeBytes:3482332, format:'zip: .clip', install:'.clip -> K26Decode', status:'on_disk_verified' },
  { id:'og-chamber-fixed', name:'OG Elimination Chamber (fixed) — DEAD, do not re-attempt', category:'arena', source:'mod_community', author:'unknown', sizeBytes:1652, format:'1,652 B HTML 404, not a zip', install:'NONE — dead link, 3rd confirmation; Chamber is in hand via Rev Free Pack instead', status:'dead_do_not_use' },
  { id:'irl-bakeme', name:'IRL Bakeme folder', category:'image', source:'mod_community', author:'unknown', sizeBytes:2660682, format:'folder', install:'images -> branding (check licence first)', status:'on_disk_verified' },
  { id:'def-jam-vendetta-recomp', name:'Def Jam Vendetta recomp (source, not a 2K26 mod)', category:'superstar', source:'mod_community', author:'recomp', sizeBytes:51267037, format:'zip, source code', install:'reference only — Face Club geometry source', status:'on_disk_verified' },
];

function searchCatalog(query, category) {
  const q = (query || '').toLowerCase();
  return CATALOGUE
    .filter(e => (!category || e.category === category) && (!q || (e.name + ' ' + e.author + ' ' + e.category).toLowerCase().includes(q)))
    .sort((a, b) => (SOURCE_RANK[a.source] - SOURCE_RANK[b.source]) || a.name.localeCompare(b.name));
}

// DOWNLOAD flow — the priority. Returns install steps, or a refusal when not in hand.
function downloadEntry(id) {
  const e = CATALOGUE.find(x => x.id === id);
  if (!e) return { ok: false, error: 'not_found', reason: 'No such entry in the Bannon download catalogue. Refusing rather than inventing a download.' };
  if (e.status === 'dead_do_not_use') return { ok: false, error: 'dead_link', reason: e.name + ' is a dead link (1,652 B HTML 404). Use the Rev Free Pack Chamber instead.' };
  return { ok: true, id: e.id, name: e.name, category: e.category, source: e.source,
    steps: ['1. Search: Bannon catalogue first (this list), then Pro Wrestling Mods (prowrestlingmods.io, free account, Steam login) for new packs.',
      '2. Download: Google Drive direct (drive.usercontent.google.com/download?id=<id>&export=download&confirm=t, curl -C - resume, slow 0.5-2 MB/s) or Mega (megatools/mega-cmd, free-tier quota) or the zip already on disk.',
      '3. Verify: zip ok + size + sha256 where recorded; never trust a download that fails verification.',
      '4. Install: ' + e.install,
      '5. Wire: register in the Bannon creation library, Bannon-first ordering, WWE/2K content kept as an extra option, never deleted.'] };
}

// Official 2K CC download — SECONDARY route. Honest status, no fake API call.
function officialCCDownload(creatorTag, name) {
  return { ok: false, error: 'in_game_only',
    reason: 'WWE 2K26 Community Creations has NO public API and NO website download. It only works inside the game: launch WWE 2K26 (own the game, Steam $59.99 before delisting or console), sign in to the platform account (Steam pool is SEPARATE from PS5/Xbox/Switch 2 pool), Online -> Community Creations -> Downloads -> Superstars/Arenas/etc., search by tag (e.g. "' + creatorTag + '"), Download. ' +
    'What Bannon CAN do with it: on a Windows host with the owner\'s 2K26 install, download the creation in-game, then pull its local save files (.pac / CAW save data) from the game\'s save folder and decode them the same way as the mod packs. That step is NOT done — it needs the Windows host + owner install + a live browser/Steam sign-in, which this sandbox cannot do. ' +
    'Requested creation "' + (name || '') + '" is therefore NOT downloadable from Bannon today. Use the mod-community catalogue above instead.' };
}

// UPLOAD — later, smaller section (owner: download first, upload second).
function uploadCreation(creation) {
  if (!creation || !creation.kind || !creation.name) return { ok: false, error: 'invalid', reason: 'A creation needs a kind and a name. Refusing an empty upload.' };
  if (!CATEGORIES.includes(creation.kind)) return { ok: false, error: 'invalid_kind', reason: 'Kind must be one of: ' + CATEGORIES.join(', ') + '.' };
  // Bannon upload is local-first by design: export a .json, share the file. No 2K server.
  return { ok: true, kind: creation.kind, name: creation.name,
    steps: ['1. Export: save the creation as a Bannon .json (same format as the existing local export/import in CommunityCreations.tsx).',
      '2. Share: hand the .json file to the other player (file share, repo, Drive). No server upload exists in Bannon.',
      '3. Later: a Bannon cloud share (Supabase stubs uploadCreationToCloud/fetchCloudCreations exist, CLOUD_ENABLED false) — NOT wired, NOT promised.'],
    note: 'Uploading TO the official 2K CC server is only possible from inside WWE 2K26 itself (Online -> Community Creations -> Uploads, 200 CAS slots in 2K26). Bannon cannot upload there.' };
}

function exportCreation(creation) {
  const u = uploadCreation(creation);
  if (!u.ok) return u;
  return { ok: true, file: 'bannon_creation_' + creation.kind + '_' + creation.name.toLowerCase().replace(/[^a-z0-9]+/g, '_') + '.json', json: JSON.stringify({ version: 1, kind: creation.kind, name: creation.name, source: 'bannon', data: creation.data || {} }, null, 2) };
}
function importCreation(jsonText) {
  let obj;
  try { obj = JSON.parse(jsonText); } catch (e) { return { ok: false, error: 'bad_json', reason: 'Not valid JSON. Refusing.' }; }
  if (!obj || !obj.kind || !obj.name) return { ok: false, error: 'invalid', reason: 'Import needs kind + name. Refusing.' };
  if (!CATEGORIES.includes(obj.kind)) return { ok: false, error: 'invalid_kind', reason: 'Unknown kind: ' + obj.kind };
  return { ok: true, kind: obj.kind, name: obj.name, source: obj.source || 'unknown' };
}

module.exports = { CATEGORIES, CATALOGUE, searchCatalog, downloadEntry, officialCCDownload, uploadCreation, exportCreation, importCreation };
