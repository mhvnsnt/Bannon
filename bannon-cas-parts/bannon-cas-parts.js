// Bannon FULL Create-A-Superstar / Create-A-Wrestler parts catalog — draft brick.
// Owner order 2026-11-22: WAY more hairstyles, beard styles, shirts, outfits,
// clothes, accessories, masks, face paints, EVERYTHING from the WWE 2K files.
// Workspace only. Not merged, not appended, not live. Namespace BANNON_CAS_PARTS.
//
// VERIFIED FACTS (do not overwrite without a source in hand):
// - WWE 2K26: 200 CAS save slots, 2,000 Create-An-Image slots (doubled from
//   100 / 1,000). Layers: 60 attire + 40 head/body (was 60 total). Sources:
//   2K Newsroom / Take-Two / Steam store page, 2026 (public-source lane).
// - DLC parts verified by name (Street Fighter Elite Pack, Oct 28 2026):
//   announcement says 15 parts; 14 names were captured in the source text:
//   Ryu Top, Ryu Pants, Ryu Headband, Ryu Fingerless Gloves, Bison Top,
//   Bison Pants, Bison Cape, Bison Boots, Akuma Neckbeads, Vega Mask,
//   Chun-Li Wristbands, Chun-Li Hair Buns, Chun-Li Dress, Chun-Li Boots.
//   The 15th name was NOT captured — do not invent it.
//   (+ 5 Persona characters' parts assignable to customs — names not in hand).
//   Ringside Pass Season 6: 6 new CAS parts (names NOT in hand).
// - Hair vs Hair is NOT a match type in 2K26 (nor 2K14/2K20 per public lists).
// - NO published per-category part totals exist for 2K26/25/24/19/14
//   (hairstyles, facial hair, face paints, masks, tattoos, outfits).
//   Public copy only says "hundreds" (2K24) / "thousands of parts" (2K19,
//   whole Creation Suite). Any per-category total must come from counting
//   in-game or from the decoded parts tables — NOT invented here.
// - In hand (measured from files, 2026-11-22):
//   * 4 fighter GLBs with mesh-level slot splits (no slot-ID table in hand):
//     Finn Balor 2019 (17 meshes), Big Cass (14), Elias (19), Enzo (20).
//     Shared slots (exact names, all 4): M_Hair, M_Head, M_Body, M_Shoes,
//     M_Combinations (front-face overlay, chin-to-brow, the beard/face-paint
//     carrier — texture check still open). NOT shared: M_Tops (Elias
//     only), M_Bottoms (Cass/Elias/Enzo, not Finn), M_U_Acce (Elias/Enzo,
//     not Finn/Cass — Cass has M_U_acce, a different string).
//     CORRECTED 2026-11-22: the old MODEL_SLOTS table wrongly listed
//     M_Tops / M_U_Acce / M_L_a_acce / M_R_wrist on Finn, M_Tops /
//     M_U_Acce on Cass, and M_Tops on Enzo. See MODEL_SLOTS below.
//   * Beard: CORRECTED 2026-11-22 (owner was right). There IS a separate
//     beard mesh in EVERY one of the 4 fighter models — it is called
//     M_Combinations, not M_Beard. Proof, all from the files:
//     - mcd2glb/texture_glbs.py: "combinations = the FACIAL-HAIR mesh
//       (beard/mustache shell on the lower face, Y 1.65-1.84, verified by
//       bounds on all 14 GLBs that have it)"; it sits in HAIR_PARTS and
//       takes the wrestler's HAIR_COLOR (Mars's 'wrong beard color'
//       defect, Austin Theory full grey beard, 2026-11-20).
//     - Geometry: front-only lower-face shell, proud of M_Head (median
//       3.9-31.6 mm off the skin); beard-zone verts Finn 460, Cass 334,
//       Elias 1,360, Enzo 1,145. Hair-dark vertex colours; texture
//       combinations_color.dds is an atlas of dark hair-strand cards.
//       Renders in _beard-scan/tex/: Elias full beard + mustache,
//       Cass beard + mustache + soul patch, Finn beard + mustache/stubble.
//     - Verts/tris: Finn 5,932 v / 3,114 t; Cass 4,650 / 2,672;
//       Elias 3,988 / 3,059; Enzo 4,647 / 4,601. Skinning 100% rigid to
//       J_Head in all four. NO beard joint exists (J_Beard etc. absent).
//     - Beard stubble is ALSO painted into head_color.dds on M_Head
//       (Elias, Cass, Finn, Scott Hall) — mesh shell + painted stubble
//       coexist, not alternatives.
//     - No mesh/node/material literally NAMED beard/mustache/goatee exists
//       in any of the 247 workspace GLBs (7,524 meshes, 0 keyword hits) —
//       the earlier "no beard" claim was wrong in its CONCLUSION though
//       literally true about names. M_Combinations appears in 12/247 files
//       (the 4 fighters x 3 copies); no other character GLBs in workspace.
//       The 80 stock GLBs / 936 charIds are repo-only, NOT scanned here.
//     - Real 2K26 CAS facial-hair vocabulary, from ENG.strings.json
//       (112,310 entries, in workspace): FACIAL HAIR, FACIAL HAIR (FULL
//       BEARD), (BEARD), (MOUSTACHE), (GOATEE), (SIDEBURNS), RUGGED
//       MOUSTACHE, FACIAL HAIR COLOR, plus numbered variants Goatees %03d,
//       Mustaches %03d, Sideburns %03d, Facial Hair Combo %03d ("Combo"
//       matches the M_Combinations naming). String IDs in PARTS below.
//       No mapping file links a string ID to a mesh region — that is open.
//   * OrionRewards (repo, decoded): 861 rows, type 8 = 113/113 CAS-part join.
//     That is the largest verified CAS-part count in hand: 113 CAS parts
//     named in a decoded 2K26 table (repo-side, not in this workspace).
//   * CAS screens: only CAS_Screens.jsfb parsed (159,872 B, 332 strings);
//     82/83 screens unparsed. No CAS parts table in hand.
// - VERIFIED aggregate (Island CAS-parts decode): 1,617 Available /
//   1,096 Purchasable / 122 Rewards / 2 DLC CAS parts. Counts only —
//   NOT split by category, NOT wired into a picker. The per-category
//   split lives in the Island CASPartsRegistry 4 files (never decoded
//   into a parts table). Buckets may overlap; no combined total quoted.
// - Bannon-original starter sets (from the hair lane, BANNON-DEFINED):
//   10 NAMED hair styles (bald, buzz, crew, short-crop, medium, long,
//   very-long, ponytail, mohawk, topknot), 10 NAMED beard styles
//   (clean-shaven, stubble, soul-patch, moustache-only, goatee,
//   short-beard, mutton-chops, full-beard, long-beard, very-long-beard),
//   11 dye colours. Bannon-authored names, NOT 2K26 counts.
// - Hair vs Hair in Bannon is Bannon-original (lucha de apuestas rules),
//   NOT a 2K26 match type. See bannon-hair-growth-bricks/.
//
// REFUSE CONTRACT: pick/equip of a part whose file is not in hand returns
// {ok:false, status:'MISSING', reason, supply:'<exact file/pack needed>'}.
// Nothing is invented. A part is 'choosable' only when its mesh/texture
// file is in the workspace or repo, or it is a Bannon-original entry.

'use strict';

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function missing(reason, extra) {
  var r = { ok: false, status: 'MISSING', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function clone(o) { return JSON.parse(JSON.stringify(o)); }

// ---------------------------------------------------------------------------
// 1. Categories — every CAS slot 2K26 exposes (structure), per public sources
// ---------------------------------------------------------------------------
var CATEGORIES = [
  'hairstyle', 'beard', 'face-paint', 'mask', 'tattoo',
  'top', 'bottom', 'shoes', 'gloves', 'hat', 'glasses',
  'accessory', 'entrance-gear', 'belt', 'body-morph', 'skin-tone'
];

// 2K26 creation-suite structure, VERIFIED from official sources.
var SUITE_2K26 = {
  casSlots: 200,
  imageSlots: 2000,
  layersAttire: 60,
  layersHeadBody: 40,
  attireSlotsPerSuperstar: 2,
  source: '2K Newsroom / Take-Two / Steam (2026), verified by public-source lane'
};

// Bannon extension: almost-infinite attire slots, practical cap bounds memory.
var ATTIRE_EXTENSION = { practicalCapPerCharacter: 10000, origin: 'bannon-extension' };

// ---------------------------------------------------------------------------
// 2. Catalog — every part entry carries status + supply. Status values:
//    'in-hand'    mesh/texture file is in ~/workspace (path given)
//    'repo'       in mhvnsnt/Bannon repo, not in this workspace (path given)
//    'catalogued' named in a decoded 2K26 table, file not in hand
//    'bannon'     Bannon-original entry (hair lane starter sets / DLC names)
//    'missing'    no file in hand; supply names the exact file/pack needed
// ---------------------------------------------------------------------------
// Mesh-level slots measured from the 4 fighter GLBs. Each row is one
// swappable slot on that model — the full-catalog seed. A slot becomes a
// named part when a mesh/texture file for that style exists.
// CORRECTED 2026-11-22 (reconciled): these are the EXACT mesh lists
// from the GLBs (see bannon-cas-swap/src/inventory.js MODELS). The old
// table was wrong in 4+ places: it gave Finn M_Tops / M_Bottoms /
// M_U_Acce / M_L_a_acce / M_R_wrist (none exist on Finn — Finn has
// M_R_Wrist / M_L_Wrist, M_Jacket, M_Underwear, kneepads, elbowpad),
// gave Cass M_Tops / M_U_Acce (Cass has M_U_acce / M_R_wrist instead),
// and gave Enzo M_Tops (Enzo has none). Swap logic must use this GLB
// matrix, never the old table. Shared slots (exact names, all 4):
// M_Hair, M_Head, M_Body, M_Shoes, M_Combinations (front-face overlay,
// chin-to-brow, the beard/face-paint carrier — texture check still open).
var MODEL_SLOTS = {
  'finn_balor_2019': ['M_EYE', 'M_Teeth', 'M_MouthBag', 'M_Tongue',
    'M_TransB_eyelash', 'M_Body', 'M_Head', 'M_R_Wrist', 'M_Shoes',
    'M_R_Elbowpad', 'M_Underwear', 'M_R_Kneepad', 'M_L_Kneepad',
    'M_Jacket', 'M_Combinations', 'M_Hair', 'M_L_Wrist'],
  'big_cass': ['M_EYE', 'M_Teeth', 'M_Tongue', 'M_MouthBag',
    'M_TransB_eyelash', 'M_Head', 'M_Body', 'M_Bottoms', 'M_Combinations',
    'M_Hair', 'M_L_a_acce', 'M_R_wrist', 'M_Shoes', 'M_U_acce'],
  'elias': ['M_EYE', 'M_Head_Caruncle', 'M_Body', 'M_Tongue', 'M_Teeth',
    'M_Head', 'M_MouthBag', 'M_transB_eyeshadow', 'M_transB_eyelash',
    'M_H_Other', 'M_U_Acce', 'M_U_Acce2', 'M_Tops', 'M_L_Wrist',
    'M_R_Wrist', 'M_Bottoms', 'M_Shoes', 'M_Combinations', 'M_Hair'],
  'enzo_amore': ['M_Head', 'M_Body', 'M_EYE', 'M_Head_Caruncle',
    'M_transB_eyelash', 'M_Teeth', 'M_Tongue', 'M_MouthBag', 'M_Pierce',
    'M_Combinations', 'M_L_Wrist', 'M_R_Wrist', 'M_L_A_Acce',
    'M_R_A_Acce', 'M_Bottoms', 'M_Socks', 'M_Shoes', 'M_Hair',
    'M_Outfit', 'M_U_Acce']
};

// Beard mesh, VERIFIED: M_Combinations is the facial-hair mesh in 4/4 fighters.
var BEARD_MESH = {
  mesh: 'M_Combinations',
  models: {
    finn_balor_2019: { verts: 5932, tris: 3114, beardZoneVerts: 460 },
    big_cass: { verts: 4650, tris: 2672, beardZoneVerts: 334 },
    elias: { verts: 3988, tris: 3059, beardZoneVerts: 1360 },
    enzo_amore: { verts: 4647, tris: 4601, beardZoneVerts: 1145 }
  },
  skinning: '100% rigid to J_Head in all four; no beard joint exists',
  texture: 'combinations_color.dds — atlas of dark hair-strand cards on black',
  source: 'mcd2glb/texture_glbs.py (FACIAL-HAIR mesh) + bounds/colour/texture/renders, bannon-beard-scan.txt',
  alsoPainted: 'beard stubble painted into head_color.dds on M_Head (Elias, Cass, Finn, Scott Hall)'
};

// Named parts VERIFIED in hand / in public sources. This list grows as parts
// tables are decoded — it is a seed, not a cap. DLC names are verbatim from
// the Steam Community announcement (Oct 28 2026); 14 of the announced 15
// were captured, the 15th name is not in hand.
var PARTS = [
  // -- Street Fighter Elite Pack, 15 named parts (public source, DLC) --
  { id: 'sf-ryu-top', category: 'top', label: 'Ryu Top', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-ryu-pants', category: 'bottom', label: 'Ryu Pants', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-ryu-headband', category: 'hat', label: 'Ryu Headband', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-ryu-gloves', category: 'gloves', label: 'Ryu Fingerless Gloves', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-bison-top', category: 'top', label: 'Bison Top', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-bison-pants', category: 'bottom', label: 'Bison Pants', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-bison-cape', category: 'entrance-gear', label: 'Bison Cape', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-bison-boots', category: 'shoes', label: 'Bison Boots', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-akuma-neckbeads', category: 'accessory', label: 'Akuma Neckbeads', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-vega-mask', category: 'mask', label: 'Vega Mask', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-chunli-wristbands', category: 'accessory', label: 'Chun-Li Wristbands', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-chunli-hairbuns', category: 'hairstyle', label: 'Chun-Li Hair Buns', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-chunli-dress', category: 'top', label: 'Chun-Li Dress', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  { id: 'sf-chunli-boots', category: 'shoes', label: 'Chun-Li Boots', status: 'catalogued',
    supply: 'WWE 2K26 Street Fighter Elite Pack DLC (not in hand)' },
  // -- 2K26 CAS facial-hair labels, VERIFIED in ENG.strings.json (112,310 entries) --
  // Part labels with string IDs. Status 'catalogued': the label exists in the
  // decoded string table, but no mapping file links a label to a mesh region
  // inside M_Combinations — that mapping is the open decode.
  { id: 'eng-1917337796', category: 'beard', label: 'FACIAL HAIR', status: 'catalogued',
    supply: 'ENG.strings.json id 1917337796; region mapping inside M_Combinations open' },
  { id: 'eng-1765401971', category: 'beard', label: 'FACIAL HAIR (FULL BEARD)', status: 'catalogued',
    supply: 'ENG.strings.json id 1765401971; region mapping inside M_Combinations open' },
  { id: 'eng-2547315555', category: 'beard', label: 'FACIAL HAIR (BEARD)', status: 'catalogued',
    supply: 'ENG.strings.json id 2547315555; region mapping inside M_Combinations open' },
  { id: 'eng-1146528600', category: 'beard', label: 'FACIAL HAIR (MOUSTACHE)', status: 'catalogued',
    supply: 'ENG.strings.json id 1146528600; region mapping inside M_Combinations open' },
  { id: 'eng-1591248525', category: 'beard', label: 'FACIAL HAIR (GOATEE)', status: 'catalogued',
    supply: 'ENG.strings.json id 1591248525; region mapping inside M_Combinations open' },
  { id: 'eng-2542055134', category: 'beard', label: 'FACIAL HAIR (SIDEBURNS)', status: 'catalogued',
    supply: 'ENG.strings.json id 2542055134; region mapping inside M_Combinations open' },
  { id: 'eng-2782809068', category: 'beard', label: 'RUGGED MOUSTACHE', status: 'catalogued',
    supply: 'ENG.strings.json id 2782809068; region mapping inside M_Combinations open' },
  { id: 'eng-3676216745', category: 'beard', label: 'Facial Hair Combo %03d', status: 'catalogued',
    supply: 'ENG.strings.json id 3676216745; "Combo" matches the M_Combinations naming' },
  { id: 'eng-3657965868', category: 'beard', label: 'Goatees %03d', status: 'catalogued',
    supply: 'ENG.strings.json id 3657965868; region mapping inside M_Combinations open' },
  { id: 'eng-4233866567', category: 'beard', label: 'Mustaches %03d', status: 'catalogued',
    supply: 'ENG.strings.json id 4233866567; region mapping inside M_Combinations open' },
  { id: 'eng-1101853469', category: 'beard', label: 'Sideburns %03d', status: 'catalogued',
    supply: 'ENG.strings.json id 1101853469; region mapping inside M_Combinations open' },
  // -- Ringside Pass Season 6: 6 new CAS parts, names NOT in hand --
  { id: 'rp-s6-part-1', category: 'accessory', label: 'Ringside Pass Season 6 CAS part 1 (name not in hand)', status: 'missing',
    supply: 'WWE 2K26 Ringside Pass Season 6 (Oct 28 2026) — part names not published' },
  // -- Bannon-original starter sets (hair lane, BANNON-DEFINED, named) --
  // These 10+10 are Bannon-authored style names, NOT 2K26 counts. They are
  // choosable because the visual is a mesh/texture swap on M_Hair /
  // M_Combinations / head texture — no 2K26 parts-table row is needed.
  { id: 'bannon-hair-bald', category: 'hairstyle', label: 'Bannon hair: bald', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 1/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-buzz', category: 'hairstyle', label: 'Bannon hair: buzz', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 2/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-crew', category: 'hairstyle', label: 'Bannon hair: crew', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 3/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-short-crop', category: 'hairstyle', label: 'Bannon hair: short-crop', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 4/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-medium', category: 'hairstyle', label: 'Bannon hair: medium', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 5/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-long', category: 'hairstyle', label: 'Bannon hair: long', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 6/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-very-long', category: 'hairstyle', label: 'Bannon hair: very-long', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 7/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-ponytail', category: 'hairstyle', label: 'Bannon hair: ponytail', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 8/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-mohawk', category: 'hairstyle', label: 'Bannon hair: mohawk', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 9/10); visual via M_Hair swap/scale' },
  { id: 'bannon-hair-topknot', category: 'hairstyle', label: 'Bannon hair: topknot', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 10/10); visual via M_Hair swap/scale' },
  { id: 'bannon-beard-clean-shaven', category: 'beard', label: 'Bannon beard: clean-shaven', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 1/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-stubble', category: 'beard', label: 'Bannon beard: stubble', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 2/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-soul-patch', category: 'beard', label: 'Bannon beard: soul-patch', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 3/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-moustache-only', category: 'beard', label: 'Bannon beard: moustache-only', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 4/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-goatee', category: 'beard', label: 'Bannon beard: goatee', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 5/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-short-beard', category: 'beard', label: 'Bannon beard: short-beard', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 6/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-mutton-chops', category: 'beard', label: 'Bannon beard: mutton-chops', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 7/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-full-beard', category: 'beard', label: 'Bannon beard: full-beard', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 8/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-long-beard', category: 'beard', label: 'Bannon beard: long-beard', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 9/10); visual via M_Combinations overlay / head texture' },
  { id: 'bannon-beard-very-long-beard', category: 'beard', label: 'Bannon beard: very-long-beard', status: 'bannon',
    supply: 'Bannon-original (hair lane starter set 10/10); visual via M_Combinations overlay / head texture' }
];

// Counts that are VERIFIED but whose individual part names are NOT in hand.
// These are reported as counts only — never expanded into invented names.
var VERIFIED_COUNTS_NOT_NAMED = {
  casPartsAggregate: { available: 1617, purchasable: 1096, rewards: 122, dlc: 2,
    status: 'catalogued',
    source: 'Island CAS-parts decode (bannon-2k-art-replacement-map.md:145; repeated bannon-wired-shows-branding-phone.md:134, bannon-hair-growth-research.md:129-131)',
    supply: 'Island CASPartsRegistry 4 files — per-category split NEVER run; decode those 4 files for the split',
    note: 'Buckets may overlap; no combined total is quoted' },
  orionRewardsCasParts: { count: 113, status: 'catalogued',
    source: 'OrionRewards.jsfb type 8, 113/113 CAS-part join (repo, decoded)',
    supply: 'repo assets/data/godwithin/island/ — names need the Sdb join' },
  ringsidePassSeason6: { count: 6, status: 'missing',
    source: '2K Newsroom, Oct 28 2026', supply: 'Ringside Pass Season 6 DLC' },
  casScreensParsed: { count: 332, status: 'catalogued',
    source: 'CAS_Screens.jsfb, 159,872 B, 332 strings (repo)',
    supply: '82/83 CAS screens unparsed — decode them for the full menu' }
};

// ---------------------------------------------------------------------------
// 3. Catalog API — search / filter / pick / equip
// ---------------------------------------------------------------------------
function listCategories() { return clone(CATEGORIES); }

function searchParts(query, category) {
  var q = (query || '').toLowerCase();
  return PARTS.filter(function (p) {
    if (category && p.category !== category) return false;
    if (q && (p.label.toLowerCase().indexOf(q) === -1 && p.id.indexOf(q) === -1)) return false;
    return true;
  }).map(clone);
}

function countByCategory() {
  var out = {};
  CATEGORIES.forEach(function (c) { out[c] = { named: 0, choosable: 0 }; });
  PARTS.forEach(function (p) {
    if (!out[p.category]) out[p.category] = { named: 0, choosable: 0 };
    out[p.category].named++;
    if (p.status === 'in-hand' || p.status === 'bannon') out[p.category].choosable++;
  });
  return out;
}

function getPart(id) {
  for (var i = 0; i < PARTS.length; i++) if (PARTS[i].id === id) return clone(PARTS[i]);
  return null;
}

// A part is choosable when its file is in hand or it is a Bannon-original
// entry. 'catalogued'/'repo'/'missing' parts refuse with their supply.
function pickPart(id, characterId) {
  var p = getPart(id);
  if (!p) return fail('unknown part: ' + id);
  if (p.status === 'in-hand' || p.status === 'bannon') {
    return { ok: true, part: p, character: characterId || null,
      note: p.status === 'bannon' ? 'Bannon-original entry; visual via mesh/texture swap' : 'file in hand' };
  }
  return missing('part not choosable yet: ' + p.label, { part: p, supply: p.supply });
}

function equipPart(characterId, slot, partId) {
  if (!characterId) return fail('characterId required');
  if (!slot) return fail('slot required');
  var r = pickPart(partId, characterId);
  if (!r.ok) return r;
  return { ok: true, character: characterId, slot: slot, part: r.part,
    status: 'equipped (draft brick — render wiring is a separate step)' };
}

// Mesh slots available on a model in hand. Unknown model -> MISSING with supply.
function slotsForModel(modelId) {
  var s = MODEL_SLOTS[modelId];
  if (!s) return missing('no model in hand: ' + modelId,
    { supply: 'model GLB in ~/workspace/bannon-list3-work/glb/ or repo 936-charId audit' });
  return { ok: true, model: modelId, slots: clone(s) };
}

// ---------------------------------------------------------------------------
// Per-stage beard variant lookup (§2c) — DELEGATES, does not duplicate.
// The variant table lives in the hair-growth brick (single source of truth:
// 6 stages, head_color_<stage>.dds + M_Combinations card set per stage,
// 0 of 24 authored). The picker only ASKS it what a fighter's current
// beard stage looks like, so the Create-A-Wrestler beard picker can show
// the right stage art instead of the fighter's one default beard. If the
// brick is not loadable in this context, this refuses MISSING with the
// supply path instead of guessing.
// ---------------------------------------------------------------------------
function loadHairGrowthBrick() {
  try { return require('../bannon-hair-growth-bricks/bannon-hair-growth.js'); }
  catch (e) { return null; }
}
function getBeardVariant(fighterId, beardMm, beardStyleId) {
  if (!fighterId) return fail('getBeardVariant needs a fighterId');
  if (typeof beardMm !== 'number' || beardMm < 0 || beardMm > 150) {
    return fail('beardMm must be 0-150', { beardMm: beardMm });
  }
  var hg = loadHairGrowthBrick();
  if (!hg) return missing('hair-growth brick not loadable — per-stage beard variants live there',
    { supply: 'bannon-hair-growth-bricks/bannon-hair-growth.js' });
  // No explicit style: use the style for the current stage. Stage ids
  // and style ids are ALMOST the same list — the one exception is the
  // 30mm stage 'medium-beard', whose style is 'full-beard' (the style
  // list has no 'medium-beard'; full-beard IS the 30mm style).
  var stageToStyle = { 'clean-shaven': 'clean-shaven', 'stubble': 'stubble',
    'short-beard': 'short-beard', 'medium-beard': 'full-beard',
    'long-beard': 'long-beard', 'very-long-beard': 'very-long-beard' };
  var styleId = beardStyleId || stageToStyle[hg.stageForBeard(beardMm).id];
  var made = hg.createCharacterHair({ id: fighterId, name: fighterId,
    hairMm: 15, beardMm: beardMm, beardStyleId: styleId });
  if (!made.ok) return made;
  var v = hg.beardVariantFor(made.character, fighterId);
  if (!v.ok) return v;
  return { ok: true, fighterId: fighterId, beardMm: beardMm, beardStage: v.beardStage,
    beardStyleId: made.character.beardStyleId, variant: clone(v.variant), status: v.status,
    liveCardTransform: clone(v.liveCardTransform),
    note: 'Per-stage beard variant, delegated to the hair-growth brick — status is to-author until the variant is authored (0 of 24 in hand).' };
}
function listBeardVariants(fighterId) {
  var hg = loadHairGrowthBrick();
  if (!hg) return missing('hair-growth brick not loadable — per-stage beard variants live there',
    { supply: 'bannon-hair-growth-bricks/bannon-hair-growth.js' });
  return hg.listBeardVariants(fighterId);
}

function summary() {
  var c = countByCategory();
  var choosable = 0, named = 0;
  Object.keys(c).forEach(function (k) { named += c[k].named; choosable += c[k].choosable; });
  return {
    categories: CATEGORIES.length,
    namedParts: named,
    choosableNow: choosable,
    byCategory: c,
    suite2K26: clone(SUITE_2K26),
    verifiedCountsNotNamed: clone(VERIFIED_COUNTS_NOT_NAMED),
    note: 'Per-category 2K26 totals are UNVERIFIED in every public source; ' +
      'the full catalog comes from decoding the CAS parts tables (82/83 CAS ' +
      'screens unparsed) + the 113 OrionRewards CAS-part join + the 936-charId model audit.'
  };
}

module.exports = {
  CATEGORIES: CATEGORIES, SUITE_2K26: SUITE_2K26,
  ATTIRE_EXTENSION: ATTIRE_EXTENSION, PARTS: PARTS,
  VERIFIED_COUNTS_NOT_NAMED: VERIFIED_COUNTS_NOT_NAMED,
  MODEL_SLOTS: MODEL_SLOTS, BEARD_MESH: BEARD_MESH,
  listCategories: listCategories, searchParts: searchParts,
  countByCategory: countByCategory, getPart: getPart,
  pickPart: pickPart, equipPart: equipPart,
  slotsForModel: slotsForModel, summary: summary,
  getBeardVariant: getBeardVariant, listBeardVariants: listBeardVariants
};
