#!/usr/bin/env python3
"""Build pwm_haul_registry.json from verified on-disk facts.
Archive sha256 values are the ones recomputed in this lane (sha256sum,
2026-11-22) and matching MANIFEST.md first-12 prefixes. Nothing is guessed:
any field not verified on disk is status MISSING with a reason.
"""
import json, struct, hashlib, os

W = '/home/hatch/workspace'
GLB = W + '/bannon-weapons-glb/glb'
BATCH = W + '/bannon-mods/mega-batch-2026-11-22'

def glb_info(fname):
    p = os.path.join(GLB, fname)
    d = open(p, 'rb').read()
    ln = struct.unpack('<I', d[12:16])[0]
    j = json.loads(d[20:20+ln])
    tris = sum(j['accessors'][pr['indices']]['count'] // 3
               for m in j['meshes'] for pr in m['primitives'])
    return {'file': fname, 'bytes': len(d),
            'sha256': hashlib.sha256(d).hexdigest()[:16],
            'tris': tris, 'images': len(j.get('images', [])),
            'materials': [m.get('name') for m in j.get('materials', [])]}

def sha16(path):
    h = hashlib.sha256()
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

# --- weapons: (propId, name, source, orig tris, dec tris or None) from INVENTORY.md
WEAPONS = [
    ('0005', 'Table', 'Golden, chair bundle without legos', 40989, None, '0005_table'),
    ('0046', 'Safety Cone', 'Golden, barbed-wire trampoline', 142433, 109739, '0046_safety_cone'),
    ('4112', 'Kendo Stick', 'Icepick Rulz 1.1 (lighter)', 3728, None, '4112_kendo_stick'),
    ('4124', 'Icepick', 'Icepick Rulz (Clown Horn .mcd)', 1312, None, '4124_icepick'),
    ('4128', 'Crowbar', 'Icepick Rulz (Juggling Pin .mcd)', 272, None, '4128_crowbar'),
    ('4125', 'Clown Shoe', 'Running With Scissors', 4126, None, '4125_clown_shoe'),
    ('4328', 'Royal Rumble Chair', 'Jumbo vol.1, black', 13922, None, '4328_rr_chair'),
    ('4412', 'Large Door (breakable)', 'Golden', 146073, 29751, '4412_large_door'),
    ('6333', 'Elias Samson Guitar', 'Golden', 70703, None, '6333_guitar'),
    ('9299', 'Casket', 'Golden', 46054, None, '9299_casket'),
    ('9426', 'Thumbtack', 'IRL BakeMe', 109, None, '9426_thumbtack'),
    ('9431', 'Thumbtacks Pouch', 'IRL BakeMe', 596, None, '9431_thumbtacks_pouch'),
    ('7962', 'Microphone', 'Enzo & Cass ports', 412, None, '7962_microphone'),
]
webp_manifest = json.load(open(W + '/bannon-weapons-glb/webp/manifest.json'))
from collections import Counter
webp_count = Counter(f['prop'] for f in webp_manifest['files'])

weapons = []
for prop, name, source, tris, dec, stem in WEAPONS:
    shipped = stem + ('_dec_tex' if dec else '_tex')
    info = glb_info(shipped + '.glb')
    assert info['tris'] == (dec if dec else tris), (stem, info['tris'])
    weapons.append({
        'propId': prop, 'name': name, 'source': source,
        'trisOriginal': tris, 'trisDecimated': dec,
        'trisShipped': info['tris'], 'shippedGlb': info,
        'webpFiles': webp_count[prop],
        'status': 'SHIPPED_TEXTURED' if not dec else 'SHIPPED_DECTEX',
    })
orig_total = sum(w['trisOriginal'] for w in weapons)
ship_total = sum(w['trisShipped'] for w in weapons)
assert (orig_total, ship_total) == (470729, 321713), (orig_total, ship_total)

clips60 = json.load(open(W + '/pwm-scratch/inventory/unique_clips_60.json'))
assert len(clips60) == 60

registry = {
  'generated': '2026-11-22',
  'lane': 'PWM HAUL + JCW/GM REBRAND + WEAPONS (coordinator lane B)',
  'owner': 'mhvnsnt', 'repo': 'mhvnsnt/Bannon', 'targetBranch': 'muse/web-upgrade',
  'api': {'base': 'https://api.prowrestlingmods.io',
          'endpoint': '/api/data/2km_uploads', 'status': 200,
          'tokenFingerprint': 'first4 5b9c, length 64 (full token NEVER stored)',
          'totalUploads': 9363, 'uploads2k26': 447},
  'haul': [
    {'pwmId': 14415, 'title': 'JCW Arena + Weapons (T-MAX_X-H)',
     'file': 'T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip',
     'bytes': 2154564170, 'sha256': sha16(BATCH + '/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip'),
     'contents': {'arenaprofile': ['JCW LUNACY_.arenaprofile (536 B, SMALL VENUE, announcer DISABLED, show MAIN EVENT, menuImage 12, variantOfSlot 0)'],
                  'cak': ['T-MAX_ARENAS_JCW_and_KAOS.cak (2,235,624,485 B, FDIR, opaque on Linux)'],
                  'propmaps': ['9501_Faygo_Cola_Can.propmaps (168 B)', 'ICP_Juggalo_Hatchet.propmaps (168 B)'],
                  'audio': ['Violent J - Fight Club - cut intro.wem (4,694,950 B)'],
                  'docs': ['ReadMe.md', 'INSTALLATION INSTRUCTIONS.md', 'NOTE FOR MODDERS.txt'],
                  'note': 'Author: free from the get-go; report anyone charging. Arena is an LA_Hall retexture + custom Havok (climbable stage/merch/second floor/minitron). Best in single-player NoDQ, third-person camera.'}},
    {'pwmId': 14295, 'title': 'gm_construct (GM Construct arena)',
     'file': 'gm_construct_2k26.zip', 'bytes': 23974377,
     'sha256': sha16(BATCH + '/gm_construct_2k26.zip'),
     'contents': {'arenaprofile': ['GM_CONSTRUCT.arenaprofile (430 B, SMALL VENUE, announcer MIKE ROME, logo CURRENT WWE LOGO -> NONE on export, variantOfSlot 670)'],
                  'cak': ['gm_construct.cak (24,461,278 B, FDIR, opaque on Linux)'],
                  'docs': ['readifyouwant.txt (invisible corner ladders; Highlight Reel breaks far from ring; props vanish in Highlight Reel; no mirror/light room)']}},
    {'pwmId': 14484, 'title': 'Tribute Ports Pack Part 1 (A Pimp Named Moves Pack, 10-28 update)',
     'file': 'A Pimp Named Moves Pack - 10-28 update compatible.rar', 'bytes': 446645910,
     'sha256': sha16(BATCH + '/A Pimp Named Moves Pack - 10-28 update compatible.rar'),
     'contents': {'clipsFiles': 112, 'clipsUniqueRanges': 60,
                  'note': 'BakeMe/Animation/Acts/Basic MotionArea .clips; 112 entries incl. Easy Install + Individual Install duplicates; 60 unique ranges. NOT decoded to moves.'}},
    {'pwmId': 14402, 'title': 'Tribute 9-9 Game Update (GOO\'S PATCH)',
     'file': "`GOO'S PATCH - PWM Site Release.rar", 'bytes': 332893187,
     'sha256': sha16(BATCH + "/`GOO'S PATCH - PWM Site Release.rar"),
     'contents': {'clipsFiles': 56, 'clipsUniqueRanges': 42,
                  'note': 'All 42 unique ranges are a subset of the Pimp pack 60. NOT decoded to moves.'}},
    {'pwmId': 14528, 'title': 'CleanSuds Stardom Arena Pack #1',
     'file': 'CleanSuds - 7.rar', 'bytes': 958059739,
     'sha256': sha16(BATCH + '/CleanSuds - 7.rar'),
     'contents': {'arenaprofile': ['7 named Stardom profiles (339-349): NAGOYA SUPREME FIGHT 2022, DREAM QUEENDOM 2022, TRIANGLE DERBY I 2023, ALL STAR GRAND QUEENDOM 2025, DREAM QUEENDOM 2025, THE CONVERSION 2025, NXT SPRING BREAKIN BEACH - DAYTIME'],
                  'cak': ['CleanSuds.cak (1,191,773,228 B in archive)'],
                  'propmaps': ['9700_Glass_CleanSuds', '9701_Glass_Holder_CleanSuds', '9702_Light_CleanSuds', '9703_Ladder_CleanSuds'],
                  'note': 'BLOCKED: .cak + all 7 .arenaprofile files fail to extract with 7z 23.01 and bsdtar on Linux (RAR5 Unsupported Method); only the 4 .propmaps extracted (136 B each, binary). Profile contents known by filename only.'}},
    {'pwmId': 14055, 'title': 'Chair Variants (Logo folder, extracted)',
     'file': 'Logo/ (extracted folder)', 'bytes': 35416348, 'sha256': None,
     'contents': {'files': 42, 'mtls': 12, 'dds': 24,
                  'note': '4 colourways (beige, blue ruthless-aggression, brighter blue WWF, darker beige desert-sand) x 3 variants of W004 dentable chair; design_color + design_nrm .dds per variant; 5 .png swatches + README.txt.'}},
    {'pwmId': 14019, 'title': '2K26 Lightsaber Pack',
     'file': '2K26 Lightsaber Pack.rar', 'bytes': 13953980,
     'sha256': sha16(BATCH + '/2K26 Lightsaber Pack.rar'),
     'contents': {'props': ['0095 Kylo Ren Lightsaber (.mcd + .mtls + PropConfig.jsfb/.json + sword.hkt + 9 .dds)',
                            '3010 Darth Maul Saber (.mcd + .mtls + PropConfig.jsfb/.json + hammer.hkt + 9 .dds)',
                            '4133 Lightsaber (.mcd + .mtls + 4129 PropConfig.jsfb/.json + sword.hkt + 9 .dds + 5 Alt Colors .dds)'],
                  'dds': 43, 'mtls': 3,
                  'note': 'NOT converted to GLB in this lane (no mcd2glb run on these three); .mcd/.mtls/.hkt/.dds in hand inside the rar.'}},
  ],
  'arenas': [
    {'arenaId': 'netfed', 'displayName': 'NetFed — Gone Viral', 'brand': 'NETFED',
     'slogan': 'GONE VIRAL', 'colours': ['#2980f0', '#0a0a0a'], 'venue': 'Warehouse',
     'ring': 'FourSided 18ft', 'source': 'JCW LUNACY (T-MAX_X-H, PWM 14415)',
     'sourceProfile': {'file': 'JCW LUNACY_.arenaprofile', 'template': 'SMALL VENUE',
       'venueSize': 'NORMAL', 'menuImage': 12, 'announcer': 'DISABLED',
       'show': 'MAIN EVENT', 'era': 'NONE', 'logo': 'NONE', 'logoPosition': 'NONE',
       'variantOfSlot': 0, 'fieldCount': 58, 'partHashes': 7},
     'cak': {'file': 'T-MAX_ARENAS_JCW_and_KAOS.cak', 'bytes': 2235624485,
            'magic': 'FDIR', 'status': 'IN_HAND_OPAQUE',
            'note': 'Geometry inside the .cak; NOT extracted on Linux (Aurora CAK Foundry v1.7.5 is Windows-only; Oodle comes from the owner 2K26 install). Arena spec bannon-gap5/arenas/netfed.json uses the 2K26 ring kit + profile data.'},
     'spec': 'bannon-gap5/arenas/netfed.json',
     'weapons': ['9501 Faygo Cola Can', 'ICP Juggalo Hatchet'],
     'showAssets': 'ShowAssets in .cak (intro/transition from a JCW Lunacy episode; Location/Nameplate/Universe Background/Matchup/Replay/Results); intro video replaces cav_207.bk2; theme Violent J - Fight Club cut .wem',
     'bannonLogo': 'NONE', 'sourceBrandingKept': False,
     'note': 'Announcer DISABLED kept as no-announcer indie presentation. No JCW/Juggalo branding anywhere in Bannon.'},
    {'arenaId': 'proving_ground', 'displayName': 'The Proving Ground — Prove It',
     'brand': 'PROVING GROUND', 'slogan': 'PROVE IT', 'colours': ['#7f8c8d', '#9aa7a8'],
     'venue': 'Gym', 'ring': 'FourSided 20ft', 'source': 'GM CONSTRUCT (PWM 14295)',
     'sourceProfile': {'file': 'GM_CONSTRUCT.arenaprofile', 'template': 'SMALL VENUE',
       'venueSize': 'NORMAL', 'menuImage': 12, 'announcer': 'MIKE ROME',
       'show': None, 'era': None, 'logo': 'CURRENT WWE LOGO', 'logoPosition': 'TOP RIGHT',
       'variantOfSlot': 670, 'fieldCount': 58, 'partHashes': 7},
     'cak': {'file': 'gm_construct.cak', 'bytes': 24461278, 'magic': 'FDIR',
            'status': 'IN_HAND_OPAQUE',
            'note': 'Geometry inside the .cak; NOT extracted on Linux (same Windows-only route). Arena spec bannon-gap5/arenas/proving_ground.json uses the 2K26 ring kit + profile data.'},
     'spec': 'bannon-gap5/arenas/proving_ground.json',
     'bannonLogo': 'NONE', 'sourceBrandingKept': False,
     'note': 'Source logo CURRENT WWE LOGO rewritten to NONE on Bannon export (reskin rule). Known source issues kept on file: invisible corner ladders, Highlight Reel breaks far from ring, props vanish in Highlight Reel, no mirror/light room.'},
  ],
  'caks': [
    {'file': 'T-MAX_ARENAS_JCW_and_KAOS.cak', 'bytes': 2235624485, 'magic': 'FDIR',
     'status': 'IN_HAND_OPAQUE', 'extractedOnLinux': False},
    {'file': 'gm_construct.cak', 'bytes': 24461278, 'magic': 'FDIR',
     'status': 'IN_HAND_OPAQUE', 'extractedOnLinux': False},
    {'file': 'CleanSuds.cak', 'bytes': 1191773228, 'magic': None,
     'status': 'BLOCKED_UNEXTRACTABLE',
     'reason': 'RAR5 Unsupported Method in 7z 23.01 and bsdtar on Linux; magic bytes never read. Needs WinRAR/UnRAR on Windows or a newer RAR5 decoder.'},
  ],
  'weapons': weapons,
  'weaponTotals': {'trisOriginal': orig_total, 'trisShipped': ship_total,
                   'shippedGlbBytes': sum(w['shippedGlb']['bytes'] for w in weapons),
                   'shippedSet': '11 *_tex.glb + 2 *_dec_tex.glb'},
  'weaponsExtra': [
    {'group': 'lightsabers', 'status': 'IN_HAND_NOT_CONVERTED',
     'props': ['0095 Kylo Ren Lightsaber', '3010 Darth Maul Saber', '4133 Lightsaber'],
     'note': '.mcd/.mtls/.hkt/.dds inside 2K26 Lightsaber Pack.rar; needs the mcd2glb pipeline run (VM lane) before registry wiring.'},
    {'group': 'jcw-weapons', 'status': 'PROPMAP_ONLY',
     'props': ['9501 Faygo Cola Can (beer-can retexture, original .nrm kept for sweat look)',
               'ICP Juggalo Hatchet (free CGTrader model + bloodstains)'],
     'note': 'Only the 168 B .propmaps are readable on Linux; meshes live inside the FDIR .cak. Registered as propmap entries, NOT as GLBs.'},
    {'group': 'cleansuds-props', 'status': 'PROPMAP_ONLY',
     'props': ['9700 Glass', '9701 Glass Holder', '9702 Light', '9703 Ladder'],
     'note': '136 B .propmaps extracted; meshes live inside the unextractable CleanSuds.cak.'},
    {'group': 'chair-variants', 'status': 'TEXTURES_IN_HAND',
     'props': ['W004 dentable chair x 4 colourways x 3 variants'],
     'note': '12 .mtls + 24 .dds (design_color/design_nrm) in Logo/; no .mcd in this haul — chair GLB 4328_rr_chair already ships from Jumbo vol.1.'},
  ],
  'textures': {
    'webp': {'files': webp_manifest['totals']['files'], 'bytesOnDisk': 35671808,
             'bytesInManifest': webp_manifest['totals']['webpBytes'],
             'note': '64 WebP decoded from DDS (PIL; colour q90, normal lossless). On-disk bytes exceed the manifest total by 16,064 B — manifest figure is stale, on-disk count is authoritative.',
             'perProp': dict(sorted(webp_count.items()))},
    'mtls': {'inWeaponSourcePacks': 26, 'lightsaber': 3, 'chairVariants': 12,
             'note': '26 .mtls counted across the 7 weapon source-pack listings (Golden 6, Jumbo 6, Icepick 4, Running With Scissors 2, Halloween 1, IRL BakeMe 2, EnzoAndCass 5) + 3 lightsaber .mtls = 29 in the haul; the brief said 30 — 1 unaccounted, flagged, not invented.'},
    'texGlbQuirks': [
      '6333 guitar embeds jumbochair_color/nrm WebP — those are the DDS filenames beside the guitar .mcd in the Golden pack (author reuse), NOT a lane mis-map; flagged for owner eyeball.',
      '4328 chair embeds the same jumbochair image 3x (one per material) — valid but ~3x the bytes; dedupe is a later optimisation.',
      '0005 table embeds green+red variants only; blue+yellow WebP exist on disk (10 files) but are not in the shipped GLB.',
      '0046 cone tex GLB is 12.5 MB (lossless normal 4.7 MB); the shipped dec_tex is 7.9 MB.',
      '4412 door M_Table_03 keeps the untextured 2k26_default material in both tex and dec_tex builds — matches the tex lane output verbatim.',
    ]},
  'clips': {
    'packs': [
      {'pack': 'tribute-pimp-10-28', 'pwmId': 14484, 'rarEntries': 112, 'uniqueRanges': 60},
      {'pack': 'tribute-goo-9-9', 'pwmId': 14402, 'rarEntries': 56, 'uniqueRanges': 42}],
    'uniqueRanges': clips60, 'uniqueTotal': 60,
    'gooSubsetOfPimp': True, 'pimpOnlyRanges': 18,
    'decoded': 0, 'status': 'REGISTERED_UNDECODED',
    'note': 'Every range is a BakeMe/Animation/Acts/Basic MotionArea_*.clips file. 112/56 raw entries include Easy Install + Individual Install duplicates. No move names decoded in this lane — the moveset creator gets range-file entries with status UNDECODED, never invented move names.'},
  'blocked': [
    {'what': 'JCW + GM .cak geometry', 'why': 'FDIR opaque on Linux; Aurora CAK Foundry v1.7.5 is Windows-only and Oodle comes from the owner 2K26 install. Needs the Windows/VM lane.',
     'accessor': 'getCakGeometry returns {status: MISSING}'},
    {'what': 'CleanSuds.cak + 7 Stardom .arenaprofile files', 'why': 'RAR5 Unsupported Method in 7z 23.01 and bsdtar on Linux.',
     'accessor': 'getStardomProfile returns {status: MISSING}'},
    {'what': 'Lightsaber GLBs (0095/3010/4133)', 'why': 'No mcd2glb run on these three in this lane.',
     'accessor': 'getWeapon returns {status: MISSING} for propIds 0095/3010/4133'},
    {'what': 'JCW + CleanSuds weapon/prop GLBs', 'why': 'Meshes live inside FDIR/unextractable .caks; only .propmaps are readable.',
     'accessor': 'getWeapon returns {status: MISSING} for 9501/9700/9701/9702/9703/ICP_HATCHET'},
    {'what': 'Decoded Tribute moves', 'why': '.clips files are range bundles, not decoded moves.',
     'accessor': 'getClipMove returns {status: MISSING}'},
    {'what': 'Binary landing (archives + .caks + GLBs)', 'why': 'GitHub connector is text-only; ~9.6 GB of binaries need a git-authed machine/VM lane. See BINARY_BATCH.md.',
     'accessor': None},
  ],
  'rebrandRule': 'No WWE branding stays on a ring in Bannon. Source names (JCW LUNACY, GM CONSTRUCT, CURRENT WWE LOGO) are kept ONLY as source fields, never as display names. WWE 2K26 content stays available as extras, never deleted.',
}
out = W + '/bannon-pwm-haul/pwm_haul_registry.json'
json.dump(registry, open(out, 'w'), indent=1)
print('wrote', out, os.path.getsize(out), 'bytes')
print('weapons tris', orig_total, '->', ship_total, '| clips', len(clips60))
