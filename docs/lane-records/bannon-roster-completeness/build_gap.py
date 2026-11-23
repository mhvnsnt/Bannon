#!/usr/bin/env python3
"""Build the roster-completeness gap data from all verified sources.
Outputs parsed/gap_59.json, gap_127.json, gap_481.json, gap_hunt.json.
Status taxonomy:
  IN_V2            wired in integration branch (live v2 deploy)
  IN_REPO_PR       wired on a wave/PR branch, not yet in integration
  IN_REPO_UNWIRED  GLB in the repo tree, no defaults row
  ON_DISK          source file on disk (verified), awaiting conversion
  IN_FLIGHT        assigned to a converting wave (no branch pushed yet)
  STOCK            in 2K26 stock roster — pull from game files (stock-first)
  HUNTED_DEAD      mod hunt failed, no mod exists
  NEVER_HUNTED     no hunt attempted
  BLOCKED_MARS     uncertain — needs Mars's ruling before any hunt
  LOW_MODEL        481 only: VPW2 low-poly model in repo (needs upgrade)
  UNDECODABLE      481 only: KoC2 source present, not decodable yet
  NO_MODEL_NEEDED  role-only / test prop
"""
import json, re

W = 'parsed/'
branches = json.load(open(W + 'branches.json'))
audit = json.load(open(W + 'audit.json'))
union = json.load(open(W + 'union_coverage.json'))
r59 = json.load(open(W + 'roster59.json'))
r59cov = {e['key']: e for e in json.load(open(W + 'roster59_coverage.json'))}
m127 = json.load(open('docs/roster_movesets.json'))['sets']
m481 = json.load(open('docs/mapping_481.json'))
joints = json.load(open(W + 'glb_joints.json'))

integ_defaults = set(branches['integration']['dist']['defaults'].keys())
integ_ms = {c['key'] for c in json.load(open('modelsources/integration.json'))['characters']} if False else None
union_defaults = set()
for br, v in branches.items():
    union_defaults |= set(v['dist']['defaults'].keys())
# branch of each model key (first branch where it appears in defaults, wave order)
key_branch = {}
for br in ['web-upgrade', 'pr198', 'pr215', 'pr216', 'pr221', 'pr222', 'integration']:
    for k in branches[br]['dist']['defaults']:
        key_branch.setdefault(k, br)
BRANCH_PR = {'web-upgrade': 'base (web-upgrade)', 'pr198': 'PR #198', 'pr215': 'PR #215',
             'pr216': 'PR #216', 'pr221': 'PR #221', 'pr222': 'PR #222',
             'integration': 'integration (other PR)'}
c2m = union['c2m']  # canon key -> model key

# ---------------- hand-coded status overlays (verified from MANIFEST / hunt lists / MEMORY) ----------------
# key (canon/moveset key) -> (status, note)
OVERLAY = {
    # --- Part A hunt targets, landed ---
    'GRAVE': ('IN_REPO_PR', 'Gangrel — PR #216 (JBOY). Not in v2 yet.'),
    'VATO': ('IN_REPO_PR', 'Scott Hall — PR #215. Model-key entry SCOTT_HALL; canon key VATO has no defaults row (key split).'),
    'BIG_CASH': ('IN_REPO_PR', 'Kevin Nash — PR #222. Model key KEVIN_NASH; canon key has no defaults row.'),
    'THE_BOULDER': ('IN_REPO_PR', 'The Rock — PR #222. Model key THE_ROCK; canon key has no defaults row.'),
    'JUDAS_MESSIAH': ('IN_REPO_PR', 'Chris Jericho — PR #222. Model key CHRIS_JERICHO; canon key has no defaults row.'),
    'TOXIN': ('IN_REPO_PR', 'Sting — PR #222. RIGGED 2026-11-21 ~08:53 (commit a2414301): all 7 attires on the 175-joint universal rig, havoc89 default, 4 attires wired (3 library-only). Caveat: naive posing looks wrong (Y-down frame artifact — needs the FK bake).'),
    'JACK_SLADE': ('IN_REPO_PR', 'Cactus Jack — PR #222. Model key CACTUS_JACK; canon key has no defaults row. THREE FORMS (Mars 08:46 concept art): Cactus (in game) + Mangle (Mankind form) + Guy Hate (Dude Love form) — Mangle + Guy Hate go STOCK-FIRST (2K26 audit will say if Mankind/Dude Love are in the game files); concept art at ~/workspace/bannon-mangle-concepts/ is the attire reference. Customize-to-reference lane spawned 08:52 (muse/mangle-customize): Cactus classic + alternate first, Mangle + Guy Hate when their bases land. Funk file on disk (TERRY_FUNK_TK) — role unclear now (was "Mangle attire").'),
    'TITUS': ('IN_REPO_PR', '"Big Dawg" Titus — PR #222 (TITUS_ONEIL). Newer 2-attire port pack on disk, wave 3g.'),
    'AARON_REINER': ('IN_REPO_PR', 'Scott Steiner — PR #222. Model key SCOTT_STEINER; canon key has no defaults row.'),
    'THE_PHENOM': ('IN_REPO_PR', 'AJ Styles — PR #221. Model key AJ_STYLES; canon key has no defaults row.'),
    'GUNNER': ('IN_REPO_PR', 'Karl Anderson — PR #221. Model key KARL_ANDERSON; canon key has no defaults row.'),
    'DONNY_JR': ('IN_REPO_PR', 'Ric Flair ONLY now — PR #221 @ 391d1a26 (Miz re-wire DONE 08:44): Flair IS Donny Jr. alone (Donald Slump Jr.), Clash robe default, 3 attires. Young Flair (Starrcade 87) on disk, wave 3g = true default. Moveset key is RONALD_SLUMP_JR, not DONNY_JR (naming mismatch — see RONALD_SLUMP_JR).'),
    'THE_MIZ': ('IN_REPO_PR', 'STANDALONE candidate since the 08:44 re-wire (PR #221 @ 391d1a26): canon null, "Roster Candidate", label "The Awesome One" — a new character (not from the books), one of the outcast city street guys in The Saint\'s group. Name TBD — Mars picks it. The Saint has no roster entry on the PR #221 branch yet (his GLBs are in unmerged PR #198).'),
    'PAPA_BONES': ('IN_REPO_PR', 'Boogeyman — PR #215. Model key BOOGEYMAN; canon key has no defaults row.'),
    'THE_AERIALIST': ('IN_REPO_PR', 'Ricochet half LANDED (PR #215). Ospreay half ON DISK (FKR, Lane 1) — wave unassigned.'),
    'THE_SAINT': ('IN_REPO_PR', 'CM Punk — PR #198 (CM_PUNK, 15 GLBs in hand). Model key CM_PUNK; canon key has no defaults row.'),
    'DRAKE_VANE': ('IN_REPO_PR', 'Randy Orton — PR #198 (RANDY_ORTON, 5 GLBs, SES retro default). Model key RANDY_ORTON; canon key has no defaults row.'),
    'THE_EXAM': ('IN_REPO_PR', 'Test — PR #198 (TEST). Model key TEST; canon key has no defaults row.'),
    'RAZOR': ('IN_REPO_PR', 'Edge — PR #198 (EDGE). 2000s Edge eras on disk (Lane 4, wave 3f) for the true default. Model key EDGE; canon key has no defaults row.'),
    'THE_MARINE': ('IN_REPO_PR', 'John Cena — PR #198 (JOHN_CENA). Model key JOHN_CENA; canon key has no defaults row.'),
    'THE_ALGORITHM': ('IN_REPO_PR', 'Logan Paul + Austin Theory — PR #198 (LOGAN_PAUL, AUSTIN_THEORY). Model keys; canon key has no defaults row.'),
    'FINN_MAC': ('IN_REPO_PR', 'Finn Balor — PR #198 (FINN_BALOR). Model key FINN_BALOR; canon key has no defaults row.'),
    'THE_BASTARD': ('IN_REPO_PR', 'PAC — PR #198 (PAC, numbered). Model key PAC; canon key has no defaults row.'),
    'GOLIATH': ('IN_REPO_PR', 'Big E — PR #198 (BIG_E). Model key BIG_E; canon key has no defaults row.'),
    # --- Part A hunt targets, on disk / in flight ---
    'THE_HITMAN': ('IN_FLIGHT', 'Bret Hart — on disk (WM12 + 97, Lane 4). Wave 3f converting, no branch yet.'),
    'BILL_DOZER': ('IN_FLIGHT', 'Goldberg — on disk (98 WCW, Lane 4). Wave 3f converting, no branch yet.'),
    'JETT_GNARLY': ('IN_FLIGHT', 'Jeff Hardy — on disk (RAW 02, Lane 3). Wave 3e converting, no branch yet.'),
    'MOKK_GNARLY': ('ON_DISK', 'Matt Hardy — on disk (TNA 26, Lane 1). Wave unassigned.'),
    'CRUX': ('NEVER_HUNTED', 'Christian — no file on disk, no wave. Route: stock audit first (AEW — likely mod hunt).'),
    'LUNA_GNARLY': ('IN_FLIGHT', 'Lita — on disk (June 2001, Lane 3). Wave 3e converting, no branch yet.'),
    'GORGON': ('IN_FLIGHT', 'Big Daddy V / Viscera / Mabel — on disk (V Pack + Viscera 1999, Lane 2). Wave 3d converting, no branch yet. Mars: THREE era models (Mabel, Viscera, Big Daddy V).'),
    'SAM_KENNEDY': ('ON_DISK', 'Shane McMahon — on disk (Attitude Era, Lane 1; KOTR 99, Lane 4). Wave 3f (KOTR) / unassigned (AE).'),
    'MELISSA_KENNEDY': ('IN_FLIGHT', 'Chyna + Stephanie — Chyna on disk (SummerSlam 2000, Lane 1); Stephanie 2002 on disk (Lane 3, wave 3e). Chyna wave unassigned.'),
    'THE_DOGG': ('IN_FLIGHT', 'Road Dogg — on disk (DX 99, Lane 3). Wave 3e converting, no branch yet.'),
    'ASS_MAN_BILLY': ('STOCK', 'Billy Gunn — MOD DEAD (empty Mega shell). STOCK FALLBACK: in 2K26 stock roster, slot 317 — stock pull.'),
    'X_KID': ('HUNTED_DEAD', 'X-Pac — MOD DEAD (6-pack Mega, 37 empty folders). Stock status TBD by the 2K26 stock audit.'),
    'LOCOMOTIVE': ('IN_FLIGHT', 'A-Train / Albert / Tensai — HUNT RUNNING (Lane 6, spawned 2026-11-21 ~09:02): most recent mod/game version of Tensai + Matt Bloom + A-Train + Prince Albert (all attires) + Giant Bernard, 2K26 -> 2K25 -> back. NOTE: Hunt C (~01:33) found 0 A-Train mods on PWM + 0 on GameBanana — the new hunt covers ALL his names across more sources + the stock audit cross-check.'),
    'BIG_LG': ('IN_FLIGHT', 'Luke Gallows — on disk (SES 2010, Lane 2). Wave 3d converting, no branch yet.'),
    'JACK_CRIPPLER': ('IN_FLIGHT', 'Chris Benoit — on disk (2 packs, Lane 2). Wave 3d converting, no branch yet.'),
    'THE_SECRETARY_OF_DEFENSE': ('IN_FLIGHT', 'JBL — on disk (Judgement Day 04, Lane 2). Wave 3d converting, no branch yet. JBL EXISTS in the book solo, separate from the Acolytes.'),
    'THE_SACRIFICE': ('NEVER_HUNTED', 'Matanza Cueto — no file on disk, no wave. Route: stock audit first (not a WWE guy — likely mod/commission hunt).'),
    'THE_MATADOR': ('ON_DISK', 'Penta El Zero Miedo — on disk (thirteen 2K26, Lane 1). Wave unassigned.'),
    'THE_PHOENIX': ('STOCK_BLOCKED', 'Rey Fenix — MOD DEAD (Mega -16 x3). STOCK CONFIRMED in the roster (char ID 1453) BUT the .mcd is VERIFIED NOT in any 2K26 file accessible on the VM (searched bf01/bf03/bf50/bf52/bf90 + all 4 extracted subsets, 0 hits — only entrance video + pyro/portrait/nameplate exist). The model lives in the missing CAKs (full bf02 + Tier 4), inside the FitGirl bins — and fg-04.bin (322MB) is MISSING. Recovery needs ~10-40G VM headroom + an unarc unpacker (VM disk recovered to 20G free ~08:58, was 39M — at the low end of the range). FITGIRL UNPACK LANE running since ~09:02 (~/workspace/bannon-fitgirl-unpack/): streaming unpack, missing CAKs FIRST (full bf02 + Tier 4 — the Fenix/Batista path); fg-04.bin missing (lane must determine what it holds); unarc not on VM PATH. The Steam route CONFLICTS with Mars\'s standing "2K26 NOT from Steam" rule and needs his ruling. Full record: ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md. True default: 2010s Lucha Underground era.'),
    'THE_ANIMAL': ('ON_DISK', 'Road Warrior Animal — on disk (tkn57, Lane 1). Wave unassigned.'),
    'EL_JEFE': ('NEVER_HUNTED', 'Dario Cueto (manager/promoter) — lower priority, no hunt.'),
    'MAROON': ('IN_FLIGHT', 'Ron Simmons / Farooq — on disk (Acolytes 99, Lane 2). Wave 3d converting (Acolytes = Farooq + Bradshaw team).'),
    'THE_DRAGON': ('NEVER_HUNTED', 'Drago (luchador) — no file on disk, no wave.'),
    'THE_DINO': ('NEVER_HUNTED', 'Luchasaurus — no file on disk, no wave.'),
    # --- Phase 2 non-wrestlers ---
    'LIL_BILL': ('NEVER_HUNTED', 'Kodak Black — GTA VI route verified (Kodak is in GTA VI); no model pulled yet.'),
    'KRAY_Z': ('ON_DISK', 'Jay-Z — GTA source, head-only, not converted. Needs a full model (GTA or Tripo3D).'),
    'RONYE': ('NEVER_HUNTED', 'Kanye West — no model, no hunt. Route: GTA/Tripo3D.'),
    'KRUSHA_P': ('NEVER_HUNTED', 'Pusha T — no model, no hunt.'),
    'SLIME': ('NEVER_HUNTED', 'Young Thug — no model, no hunt.'),
    'PRINCE': ('NEVER_HUNTED', 'Lil Keed — no model, no hunt.'),
    'PRETTY_FLACKO': ('NEVER_HUNTED', 'ASAP Rocky — no model, no hunt.'),
    'CLUB_GOD': ('NEVER_HUNTED', 'Beatking — no model, no hunt.'),
    'LA_FLAME': ('ON_DISK', 'Travis Scott — GTA mod EXISTS (gta5-mods /download/117250) but NOT downloaded (browser-only, approval timeouts).'),
    'JEAN': ('NEVER_HUNTED', 'Jean-Michel Basquiat — no model, no hunt. Tripo3D/build route.'),
    'VINCENT': ('NEVER_HUNTED', 'Vincent van Gogh — no model, no hunt. Tripo3D/build route.'),
    'SALVADOR': ('NEVER_HUNTED', 'Salvador Dali — no model, no hunt. Tripo3D/build route.'),
    'MAGDALENA': ('NEVER_HUNTED', 'Frida Kahlo — no model, no hunt. Tripo3D/build route.'),
    'AGENT_SMITH': ('ON_DISK', 'Will Smith — GTA mods EXIST (MIB /download/22580, Mike Lowrey, 01) but NOT downloaded (browser-only, approval timeouts).'),
    'LUCIOUS': ('NEVER_HUNTED', 'Terrence Howard — no model, no hunt.'),
    'TRAP_SHINOBI': ('IN_REPO_PR', 'Ninja form GLB LANDED on PR #219 branch (not in integration/v2). Jaleel White civilian form still needs a model.'),
    'THE_BAD_GAL': ('NEVER_HUNTED', 'Rihanna — no model, no hunt.'),
    'DEVON_TRUST': ('ON_DISK', 'Elon Musk — GTA mod EXISTS (Musk pack) but NOT downloaded (browser-only, approval timeouts).'),
    'RONALD_SLUMP': ('ON_DISK', 'Donald Trump — GTA Trump Pack EXISTS but NOT downloaded (browser-only, approval timeouts).'),
    'RONALD_SLUMP_JR': ('IN_REPO_PR', 'Donny Jr. — MODEL EXISTS under DONNY_JR (Flair/Miz, PR #221) but the moveset key RONALD_SLUMP_JR does not match. Naming mismatch: Mars ruled the full name Donald Slump Junior; neither DONNY_JR nor DONALD_SLUMP_JR is a moveset key. Needs a rename/alias decision, not a hunt.'),
    'THE_RING_ANNOUNCER': ('NEVER_HUNTED', 'Melissa Santos — no model, no hunt.'),
    'THE_DAD': ('NEVER_HUNTED', 'John Cena Sr. — on-screen in Book 6 Pt 2 Ch. 17, needs a model. No hunt.'),
    # --- uncertain / blocked ---
    'THE_VANDAL': ('BLOCKED_MARS', 'Uncertain — Hogan echo strengthened (Book 6: "sounds like Hollywood Hogan in 1998") but mixed with street-slang/hip-hop register. Mars rules.'),
    'THE_BUTCHER': ('BLOCKED_MARS', 'Uncertain — may BE Jack Slade (shared nickname), Abdullah the Butcher, or Curtis Bowe. Mars rules whether it is a separate character.'),
    'THE_DRIFTER': ('BLOCKED_MARS', 'Uncertain — Elias echo weakened (name-only, pure brawler in the books). Leans filler. Mars rules.'),
    'SHACKLE_III': ('BLOCKED_MARS', 'Uncertain — "Air Jordan" tag CONFIRMED in the books. If Jordan-based: NBA 2K source (non-wrestler). Mars rules.'),
    'AIR_JORDAN': ('BLOCKED_MARS', 'Uncertain — same character as Shackle III ("Air" Jordan). Mars rules.'),
    'THE_CELTIC_FURY': ('BLOCKED_MARS', 'Uncertain — Sheamus "Celtic Warrior" echo + Braveheart Bomb finisher. Mars rules.'),
    'ZENITH': ('BLOCKED_MARS', 'Uncertain — Book 1 World Champion, Misawa finisher (Emerald Flowsion). Mars rules.'),
    'PETRENKO': ('BLOCKED_MARS', 'Uncertain — Nikolai + Russian + giant = Volkoff echo only. Mars rules.'),
    'THE_JESTER': ('BLOCKED_MARS', 'Uncertain — planning-passage only, no real-person signal. Mars rules whether he counts as a character.'),
    'KID_GLIDE': ('BLOCKED_MARS', 'Uncertain — on-screen in Book 4 (dies as a human shield). No real-person basis. Mars rules.'),
    'THE_CUBIST': ('BLOCKED_MARS', 'Uncertain — separate character (blocky monster, Masterpiece 2.0). No person basis. Mars rules.'),
    'FINXSSE': ('IN_V2', 'HAS a game model (NPC_FINXSSE_repaired.glb, IN V2). UNCERTAIN (NEW) — Eddie Guerrero + Brock Lesnar STYLE basis ("I\'m Eddie Guerrero and Brock Lesnar in one body"). Mars rules whether style-basis counts — if yes, Finxsse gets Lesnar + Guerrero attires; if no, he stays an original build.'),
    'IRON_TUSK': ('BLOCKED_MARS', 'PENDING — Road Warrior Hawk. DO NOT HUNT until Mars confirms Hawk.'),
    # --- era expansion (have a model, get more) ---
    'HALL_NIGHTER': ('IN_V2', 'Shawn Michaels — 1 GLB in v2. MORE ERAS ordered (Rockers, 95-97, 2002-10, DX).'),
    'TRIPLE_X': ('IN_V2', 'Triple H — 3-4 models in v2. MORE ERAS ordered (Blueblood, DX, The Game, Evolution, Authority). WM16 attire on disk (Lane 3, wave 3e).'),
    'VAIN_ABEL': ('IN_V2', 'Kane — 4 GLBs in v2 + 4 more in western-heart. MORE Kane mods ordered for later attires. Likeness UNVERIFIED.'),
    'CAIN_ELIAS': ('IN_V2', 'Undertaker — 9 GLBs in v2 + 2 attires in western-heart. MORE eras ordered (debut, Ministry, American Badass, Deadman return). Likeness UNVERIFIED. Best source: JOEMASHUPS Big Evil mod.'),
    'KIKO_TANAKA': ('IN_V2', 'Great Muta — 2 GLBs in v2. Muta 05 mod on disk (Lane 1) as an extra attire. Likeness UNVERIFIED.'),
    'SOMBRA_NEGRA': ('IN_REPO_UNWIRED', 'Damian Priest — SOMBRA_NEGRA.glb IS in the repo tree but NOT wired (no defaults row). Priest 25 mod on disk (Lane 1). Needs wiring + likeness verify.'),
    'EL_TORO_DE_ORO': ('IN_V2', 'Batista — EL_TORO_DE_ORO_repaired.glb wired in v2. Batista attires go the STOCK route (extract from VM CAKs, queued after Fenix — VM disk cannot run two CAK extractions at once). The Drive/PWM Batista pack route is CLOSED (Mars 08:36: Drive is storage, not a model source).'),
    'THE_TITAN': ('IN_V2', 'Abyss / Great Khali — 1 wired GLB in v2. Abyss + Khali mods on disk (Lane 1) as extra attires.'),
    'THE_GIANT': ('ON_DISK', 'Andre the Giant — 2K22 .mdl source (HIGH tier, 481 #98) needs the .mdl->GLB converter, not a mod hunt. Not in the Bannon tree.'),
    'EDWIN_KENNEDY': ('IN_V2', 'Vince McMahon — 5 GLBs in v2. Lower priority for more.'),
    'STAN_COMBS': ('IN_V2', 'P. Diddy — STAN_COMBS GLBs in v2. One good Diddy mod as 3rd/4th attire if found (Mars ordered).'),
    'PABLO': ('IN_V2', 'Picasso — PABLO.glb + variants, WIRED in v2.'),
    # --- 59-roster originals (procedural-only, Tripo3D/build route) ---
    'CIERRA': ('NEVER_HUNTED', 'Original — no real-person basis. Tripo3D/build route.'),
    'MARQUIS': ('NEVER_HUNTED', 'Original ("The Administrator", boss). No real-person basis. Tripo3D/build route.'),
    'NEXUS_PRIME': ('NEVER_HUNTED', 'Original. Tripo3D/build route.'),
    'MDICKIE_LEGEND': ('NEVER_HUNTED', 'Original (MDickie tribute). Tripo3D/build route.'),
    'TRAINING_DUMMY': ('NO_MODEL_NEEDED', 'Test prop ("Crash Dummy") — procedural is its nature. No hunt unless Mars says otherwise.'),
    'VINCE_M': ('NEVER_HUNTED', 'The Chairman — game-only manager, ZERO book hits. A Vince McMahon mod would fill him; route TBD by stock audit. (Edwin Kennedy is the book\'s Vince.)'),
    'BRISK_CJ': ('NEVER_HUNTED', 'Original. Tripo3D/build route.'),
    'BLUE_P6': ('NEVER_HUNTED', 'Original. Tripo3D/build route.'),
    'RED_CLOUD': ('NEVER_HUNTED', 'Book match 481 #147 Nakota exists, KoC2 UNDECODABLE — KoC2 decoder or Tripo3D build.'),
    'CASSIAN_THORNE': ('NEVER_HUNTED', 'Core book character (The Golden Ratio). Original. Tripo3D/build route.'),
    'SOLARIS_JUSTICE': ('NEVER_HUNTED', 'BANNON variant (gold/solar palette). Same person as Bannon — a palette/attire build, not a new hunt.'),
    'KARMA': ('NEVER_HUNTED', 'Original. Tripo3D/build route.'),
    'MAIME': ('IN_V2', 'HTML-wired (MAIME.glb) — roster.json stale (no model fields).'),
    'QUEEN_TYNESHIA': ('IN_V2', 'HTML-wired (TYNESHIA_repaired.glb) — roster.json stale (no model fields).'),
    # --- proposal names (PR #198, unapproved) ---
    'BREAKER': ('IN_REPO_PR', 'Bron Breakker — PR #198 (BRON_BREAKKER). Canon name "Breaker" is an UNAPPROVED PROPOSAL — needs Mars\'s word.'),
    'EL_DORADO': ('IN_REPO_PR', 'El Grande Americano — PR #198 (EL_GRANDE_AMERICANO). Canon name "El Dorado" is an UNAPPROVED PROPOSAL.'),
    'SPEED': ('IN_REPO_PR', 'IShowSpeed — PR #198 (ISHOWSPEED). Canon name "Speed" is an UNAPPROVED PROPOSAL.'),
    'BLONDIE': ('IN_REPO_PR', 'Kelly Kelly — PR #198 (KELLY_KELLY). Canon name "Blondie" is an UNAPPROVED PROPOSAL.'),
    'GREY': ('IN_REPO_PR', 'Kendal Grey — PR #198 (KENDAL_GREY). Canon name "Grey" is an UNAPPROVED PROPOSAL.'),
    'SHOWOFF': ('IN_REPO_PR', 'Nic Nemeth — PR #198 (NIC_NEMETH). Canon name "Showoff" is an UNAPPROVED PROPOSAL.'),
    'HIGH_CHIEF': ('IN_REPO_PR', 'Roman Reigns — PR #198 (ROMAN_REIGNS). Canon name "High Chief" is an UNAPPROVED PROPOSAL.'),
    'BULGAR': ('IN_REPO_PR', 'Rusev — PR #198 (RUSEV). Canon name "Bulgar" is an UNAPPROVED PROPOSAL.'),
    'DAWN': ('IN_REPO_PR', 'Torrie Wilson — PR #198 (TORRIE_WILSON). Canon name "Dawn" is an UNAPPROVED PROPOSAL.'),
}

def base_status(key):
    """Computed status from repo coverage (before overlay)."""
    mk = c2m.get(key, key)
    if key in integ_defaults or mk in integ_defaults:
        return 'IN_V2', f"wired in integration ({key if key in integ_defaults else mk})"
    if key in union_defaults or mk in union_defaults:
        b = key_branch.get(key) or key_branch.get(mk)
        return 'IN_REPO_PR', f"wired on {BRANCH_PR.get(b, b)} ({key if key in union_defaults else mk})"
    return None, None

# ---------------- 59 roster ----------------
gap59 = []
for e in r59:
    key = e['id'].upper()
    st, note = base_status(key)
    if key in OVERLAY:
        st, note = OVERLAY[key]
    elif st is None:
        st, note = ('NEVER_HUNTED', 'No model anywhere; no hunt on record.')
    cov = r59cov.get(key, {})
    gap59.append({'key': key, 'name': e.get('name'), 'status': st, 'note': note,
                  'has_defaults': cov.get('defaults', False),
                  'has_model_sources': cov.get('model_sources', False),
                  'has_library': cov.get('library', False),
                  'has_moveset': cov.get('moveset', False),
                  'roster_default_model': e.get('default_model')})
json.dump(gap59, open(W + 'gap_59.json', 'w'), indent=1)

# ---------------- 127 moveset keys ----------------
gap127 = []
for key in sorted(m127.keys()):
    st, note = base_status(key)
    if key in OVERLAY:
        st, note = OVERLAY[key]
    elif st is None:
        st, note = ('NEVER_HUNTED', 'No model anywhere; no hunt on record.')
    gap127.append({'key': key, 'status': st, 'note': note,
                   'moveset_slots': len(m127[key]) if isinstance(m127[key], dict) else 0})
json.dump(gap127, open(W + 'gap_127.json', 'w'), indent=1)

# ---------------- 481 canon ----------------
# map canon_name -> roster/127 key for cross-ref
name_to_key = {}
for e in r59:
    name_to_key[re.sub(r'[^A-Z0-9]+', '_', e.get('name', '').upper()).strip('_')] = e['id'].upper()
for k in m127:
    name_to_key.setdefault(k, k)
gap481 = []
for i, e in enumerate(m481, 1):
    tier = e.get('best_tier')
    if e.get('needs_model'):
        st, note = 'NO_MODEL', 'No model anywhere (mapping_481 needs_model=true).'
    elif tier in ('HIGH', 'MEDIUM'):
        st, note = 'HAS_SOURCE', f'{tier}-tier source model — convertible.'
    elif tier == 'LOW':
        st, note = 'LOW_MODEL', 'VPW2 low-poly model in repo — needs upgrade to a real model.'
    elif tier == 'UNDECODABLE':
        st, note = 'UNDECODABLE', 'KoC2 source present, not decodable yet — needs the KoC2 decoder.'
    elif tier in ('NONE', 'PENDING'):
        st, note = 'NO_MODEL', f'best_tier={tier}.'
    else:
        st, note = 'UNKNOWN', f'best_tier={tier}.'
    ck = re.sub(r'[^A-Z0-9]+', '_', (e.get('canon_name') or '').upper()).strip('_')
    xref = name_to_key.get(ck)
    if xref:
        bs, bn = base_status(xref)
        if bs in ('IN_V2', 'IN_REPO_PR'):
            note += f' Book character {xref} HAS a model in the game ({bs}).'
    gap481.append({'n': i, 'identity': e.get('identity'), 'canon_name': e.get('canon_name'),
                   'best_tier': tier, 'models_present': e.get('models_present'),
                   'book_match_r1': e.get('book_match_r1'), 'book_match_r2': e.get('book_match_r2'),
                   'upgrade_needed': e.get('upgrade_needed'), 'status': st, 'note': note})
json.dump(gap481, open(W + 'gap_481.json', 'w'), indent=1)

# ---------------- hunt lists ----------------
gap_hunt = []
# Part A (34) + pending + N1 — keyed by canon key where known
part_a = [
    ('GRAVE', 'Grave', 'Gangrel'), ('THE_HITMAN', 'The Hitman', 'Bret Hart'),
    ('BILL_DOZER', 'Bill Dozer', 'Goldberg'), ('VATO', 'Vato', 'Scott Hall'),
    ('BIG_CASH', 'Big Cash', 'Kevin Nash'), ('THE_BOULDER', 'The Boulder', 'The Rock'),
    ('JUDAS_MESSIAH', 'Judas Messiah', 'Chris Jericho'), ('TOXIN', 'Toxin', 'Sting'),
    ('JACK_SLADE', 'Jack Slade', 'Cactus Jack'), ('TITUS', '"Big Dawg" Titus', 'Titus O\'Neil'),
    ('JETT_GNARLY', 'Jett Gnarly', 'Jeff Hardy'), ('MOKK_GNARLY', 'Mokk Gnarly', 'Matt Hardy'),
    ('CRUX', 'Crux', 'Christian'), ('LUNA_GNARLY', 'Luna', 'Lita'),
    ('AARON_REINER', 'Aaron Reiner', 'Scott Steiner'), ('GORGON', 'Gorgon', 'Big Daddy V / Viscera'),
    ('SAM_KENNEDY', 'Sam Kennedy', 'Shane McMahon'), ('MELISSA_KENNEDY', 'Melissa Kennedy', 'Chyna + Stephanie McMahon'),
    ('THE_DOGG', 'The Dogg', 'Road Dogg'), ('ASS_MAN_BILLY', '"Ass-Man" Billy', 'Billy Gunn'),
    ('X_KID', 'X-Kid', 'X-Pac'), ('THE_PHENOM', 'The Phenom', 'AJ Styles'),
    ('LOCOMOTIVE', 'Locomotive', 'A-Train / Albert / Tensai'), ('BIG_LG', 'Big LG', 'Luke Gallows'),
    ('GUNNER', 'Gunner', 'Karl Anderson'), ('JACK_CRIPPLER', 'Jack Crippler', 'Chris Benoit'),
    ('DONNY_JR', 'Donny Jr.', 'Ric Flair + The Miz'), ('THE_SECRETARY_OF_DEFENSE', 'The Secretary of Defense', 'JBL'),
    ('THE_SACRIFICE', 'The Sacrifice', 'Matanza Cueto'), ('THE_MATADOR', 'The Matador', 'Penta El Zero Miedo'),
    ('THE_PHOENIX', 'The Phoenix', 'Rey Fenix'), ('THE_AERIALIST', 'The Aerialist', 'Will Ospreay + Ricochet'),
    ('PAPA_BONES', 'Papa Bones', 'The Boogeyman'), ('THE_ANIMAL', 'The Animal', 'Road Warrior Animal'),
]
for key, canon, real in part_a:
    st, note = OVERLAY.get(key, ('NEVER_HUNTED', 'No status recorded.'))
    gap_hunt.append({'list': 'HUNT_PART_A', 'key': key, 'canon': canon, 'real': real, 'status': st, 'note': note})
gap_hunt.append({'list': 'HUNT_PART_A', 'key': 'IRON_TUSK', 'canon': 'Iron Tusk', 'real': 'Road Warrior Hawk',
                 'status': 'BLOCKED_MARS', 'note': 'PENDING — DO NOT HUNT until Mars confirms Hawk.'})
gap_hunt.append({'list': 'HUNT_PART_A', 'key': 'EL_JEFE', 'canon': 'El Jefe', 'real': 'Dario Cueto',
                 'status': 'NEVER_HUNTED', 'note': 'Non-wrestler (manager/promoter), lower priority.'})
gap_hunt.append({'list': 'HUNT_PART_A', 'key': 'MANGLE', 'canon': 'Mangle', 'real': 'Terry Funk',
                 'status': 'WITHDRAWN', 'note': 'WITHDRAWN as a separate target — Mangle IS Jack Slade in a mask. Funk model on disk (TERRY_FUNK_TK). NEW (Mars 08:46): Mangle is Slade\'s MANKIND form — goes STOCK-FIRST as a Slade form (see FORMS entries below).'})
gap_hunt.append({'list': 'FORMS', 'key': 'MANGLE_FORM', 'canon': 'Mangle (Jack Slade form)', 'real': 'Mankind',
                 'status': 'STOCK', 'note': 'Slade\'s second personality (Mars 08:46 concept art: leather mask + barbed wire + torn suit/brown tatters, "THE ICON MANGLE", Corporate Hardcore, 6\'3"). STOCK-FIRST — 2K26 audit will say if Mankind is in the game files. Concept art is the attire reference.'})
gap_hunt.append({'list': 'FORMS', 'key': 'GUY_HATE', 'canon': 'Guy Hate (Jack Slade form)', 'real': 'Dude Love',
                 'status': 'STOCK', 'note': 'Slade\'s third personality (Mars 08:46 concept art: tie-dye "GUY H♥TE" shirt, rainbow wristbands, ripped jeans, sunglasses, "THE ICON MANGLE"). STOCK-FIRST — 2K26 audit will say if Dude Love is in the game files. Concept art is the attire reference.'})
# Phase 2 (21 + addenda)
phase2 = [
    ('LIL_BILL', 'Lil Bill', 'Kodak Black'), ('KRAY_Z', 'Kray-Z', 'Jay-Z'),
    ('RONYE', 'Ronye', 'Kanye West'), ('KRUSHA_P', 'Krusha P', 'Pusha T'),
    ('SLIME', 'Slime', 'Young Thug'), ('PRINCE', 'Prince', 'Lil Keed'),
    ('PRETTY_FLACKO', 'Pretty Flacko', 'ASAP Rocky'), ('CLUB_GOD', 'Club God', 'Beatking'),
    ('LA_FLAME', 'La Flame', 'Travis Scott'), ('JEAN', 'Jean', 'Jean-Michel Basquiat'),
    ('VINCENT', 'Vincent', 'Vincent van Gogh'), ('SALVADOR', 'Salvador', 'Salvador Dali'),
    ('MAGDALENA', 'Magdalena', 'Frida Kahlo'), ('AGENT_SMITH', 'Agent Smith', 'Will Smith'),
    ('LUCIOUS', 'Lucious', 'Terrence Howard'), ('TRAP_SHINOBI', 'Trap Shinobi / Jaleel', 'Jaleel White / Steve Urkel'),
    ('THE_BAD_GAL', 'The Bad Gal', 'Rihanna'), ('DEVON_TRUST', 'Devon Trust', 'Elon Musk'),
    ('RONALD_SLUMP', 'Ronald Slump', 'Donald Trump'), ('THE_RING_ANNOUNCER', 'The Ring Announcer', 'Melissa Santos'),
    ('THE_DAD', 'The Dad / Mr. Ford', 'John Cena Sr.'),
    ('MAROON', 'Maroon', 'Ron Simmons / Farooq'), ('THE_DRAGON', 'The Dragon', 'Drago'),
    ('THE_DINO', 'The Dino', 'Luchasaurus'),
]
for key, canon, real in phase2:
    st, note = OVERLAY.get(key, ('NEVER_HUNTED', 'No status recorded.'))
    gap_hunt.append({'list': 'HUNT_PHASE2', 'key': key, 'canon': canon, 'real': real, 'status': st, 'note': note})
json.dump(gap_hunt, open(W + 'gap_hunt.json', 'w'), indent=1)

# ---------------- counts ----------------
from collections import Counter
print('=== 59 roster ===')
print(Counter(g['status'] for g in gap59))
print('=== 127 moveset keys ===')
print(Counter(g['status'] for g in gap127))
print('=== 481 canon ===')
print(Counter(g['status'] for g in gap481))
print('=== hunt lists (34+3+24) ===')
print(Counter(g['status'] for g in gap_hunt))
print()
print('59 NEEDING A MODEL (not IN_V2/IN_REPO_PR/NO_MODEL_NEEDED):',
      [g['key'] for g in gap59 if g['status'] not in ('IN_V2', 'IN_REPO_PR', 'NO_MODEL_NEEDED')])
print()
print('127 NEEDING A MODEL:',
      len([g for g in gap127 if g['status'] not in ('IN_V2', 'IN_REPO_PR')]))
print('DONE')
