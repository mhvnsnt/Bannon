#!/usr/bin/env python3
"""Generate + apply the imported-model wiring into BANNON_v150.html and
BANNON_v150.src.html (identically, both files, every time).

Reads src/data/model_sources.json (the canonical multi-source roster data) and
applies:
  1. CHAR_MODEL_DEFAULTS rows — 9 changed canon defaults + 24 new defaults
     (3 canon, 17 candidates, 4 Numbered). Theory lane 2026-11-19: Theory now
     HAS a default — her Attire 1 was CPU-rigged (22-joint Mixamo-style
     rigid-part rig) — so apply_defaults also inserts a row for any character
     with a default_model but no row yet (the models lane's insert ran once
     and skipped on re-run), and drops the stale 'THEORY has no default'
     comment.
  2. MODEL_LIBRARY rows — all 76 imported models (rigged + statics, statics
     labeled display-only). The charKey on each row is what the model-wiring
     audit accepts as a character registry entry for the new characters.
  3. CHAR_ALT_MODELS additions — rigged non-default attires (by 2K slot) +
     the 9 replaced legacy defaults, kept as selectable attires (never deleted).
     Statics are NEVER added here: an alt is an in-ring selectable attire.
  4. BONE_MAP_EXACT 'Chest' addition — Pantera's 22-joint WH rig names its
     chest bone 'Chest'; without this the spine chain misses a joint.
  5. Bind-height hook — one line: scale to the character's target height
     (window.CHAR_TARGET_HEIGHT, set by the brick below), defaulting to 1.78 m
     when no target is recorded. The physics skeleton stays fixed scale, so a
     much taller/shorter visual body may show slight grip-position mismatch.
  6. End brick before </html>: window.BANNON_MODEL_SOURCES (the full roster
     data, generated from the JSON), window.CHAR_TARGET_HEIGHT,
     window.__targetHeightFor(side), the window.BANNON_PARTS API (part slots
     for creation-suite mixing across games), and runtime registration of the
     22 new characters — replicating _addChar, which is block-scoped inside a
     try{} and cannot be called from a later brick.

Idempotent: re-running skips edits whose marker is already present.
Coverage lane (2026-11-19): the 9 original-cast characters (BANNON, VIPER,
KAGE, BRUTUS, ZEPHYR, MORTUS, GOLEM, RONIN, ATLAS_VANCE — status 'original')
plus TITAN's three legacy GLBs as back-of-line attires. The models lane's
insertion guards were whole-block (skip if the MARK comment exists), so the
coverage lane inserts PER KEY / PER ROW: a new default / library row / alt
row lands only for keys/URLs not already present. The 9 originals already
exist in the engine (CHAR_META / MOVESET_DB / ROSTER_SPEC), so the brick
registers nothing for them — only their models + target heights land.

Adapted 2026-11-21 (PR #198 fix): NEW_CANON carries the 9 JOEMASHUPS
canon characters (the wave-2 entries arrived later, via the #215
merge — NEW_CANON is now the union of both lists).

Merged 2026-11-21 (wave 2): this is the models lane's REFRESHING
version (re-running replaces the generated sections from the current
JSON) plus the frontend lane's canon backfill from the web-upgrade
copy (canon characters get MOVESET_DB + ROSTER_SPEC + CHAR_META
entries so ROSTER_ALL lists them). The web-upgrade copy it replaces
SKIPPED section updates when the marker was present, which is why
PR #198's characters never got defaults/library/alt rows (only the
brick refreshed). Do not revert to the skipping version.

Idempotent AND refreshing: re-running REPLACES the generated sections
(defaults rows, library rows, BANNON_MODEL_SOURCES brick) from the CURRENT
model_sources.json, so characters added after the first run (e.g. the 2K26
pull) appear. One-time line edits (bonemap, bind hook, canon default swaps)
still skip when already applied. Nothing outside the marked generated sections
is touched.
Usage: python3 tools/models/gen_model_wiring.py [--check] [repo_root]
  --check: report what WOULD change, write nothing.
"""
import json
import re
import sys

MARK = 'web-upgrade models lane, 2026-11-19'
MARK_COV = 'web-upgrade coverage lane, 2026-11-19'

CHANGED_CANON = ['CAIN_ELIAS', 'EDWIN_KENNEDY', 'JAGER', 'MASTER_SENSEI',
                 'PABLO', 'TARZANIAN_DEVIL', 'TITAN', 'WRECK_PATTERSON',
                 'STICK_UP']
NEW_CANON = ['KIKO_TANAKA', 'VAIN_ABEL', 'BUFFALO_BILL',
             'SCOTT_HALL', 'BOOGEYMAN', 'RICOCHET',
             'GRAVE',  # wave 2 (2026-11-21) + JBOY Grave (2026-11-21)
             # JOEMASHUPS batch (PR #198 fix, 2026-11-21): the 9 canon
             # characters from the render-fix batch. The integration
             # branch merged #198 as it stood, so it carried the same
             # gap — no CHAR_MODEL_DEFAULTS rows for any of the 19.
             'AUSTIN_THEORY', 'BIG_E', 'CM_PUNK', 'EDGE', 'FINN_BALOR',
             'JOHN_CENA', 'LOGAN_PAUL', 'RANDY_ORTON', 'TEST',
             'AJ_STYLES', 'RIC_FLAIR', 'KARL_ANDERSON',  # wave 3c (2026-11-21)
             'TITUS_ONEIL',  # wave 3g (2026-11-21)
             'KEVIN_NASH', 'THE_ROCK', 'CHRIS_JERICHO', 'SCOTT_STEINER',
             'CACTUS_JACK',
             'STING',  # wave 3a (2026-11-21)
             'RONYE',  # GTA V (2026-11-21): Kanye West add-on ped -> Ronye
             'KRAY_Z',  # GTA V (2026-11-21): Jay-Z head graft -> Kray-Z
             'PENTAGON_JR', 'ROAD_WARRIOR_ANIMAL', 'MATT_HARDY',  # wave 3b (2026-11-21)
             'SHANE_MCMAHON', 'DAMIAN_PRIEST', 'OSPREAY',  # wave 3b (2026-11-21)
             # NOTE: OSPREAY joined 2026-11-21 (Aerialist split, Mars
             # ~19:00) — Ospreay IS The Aerialist, keyed OSPREAY; he is a
             # canon character with an imported default, so he needs the
             # explicit CHAR_MODEL_DEFAULTS row. RICOCHET stays in
             # NEW_CANON above (his PWG default is imported too, and he
             # is status canon, so the candidate branch below would not
             # pick him up).
             'BRET_HART', 'GOLDBERG',  # wave 3f (2026-11-21)
              'LOCOMOTIVE',  # locomotive-perfected (2026-11-21)
              'JEFF_HARDY', 'LITA', 'ROAD_DOGG', 'STEPHANIE_MCMAHON', 'TRIPLE_H',  # wave 3e (2026-11-21)
              'BRADSHAW', 'CHRIS_BENOIT', 'FAROOQ', 'GORGON', 'LUKE_GALLOWS',  # wave 3d (2026-11-21)
             'CRUX', 'CAPTAIN_UNITY', 'X_KID', 'AGENT_CANUCK',
             'MACHINE_TIGER', 'ASS_MAN_BILLY', 'COLD_FROST',  # Batch A (2026-11-22)
             'RAJA_ASCENDANT', 'RYUJI_TATSU', 'SHAOLIN_SHADOW',
             'SLICK_WILLY', 'MASATO_IIDA',  # hunt-72 batch D2 (2026-11-22): KoC2 defaults
             'ZENITH', 'HAMMER',  # hunt-72 batch ZH (2026-11-21): KoC2 Misawa/Kobashi
             'MARQUIS', 'KARMA', 'SOLARIS_JUSTICE', 'RED_CLOUD',
             'MDICKIE_LEGEND', 'CIERRA', 'NEXUS_PRIME',
             'BRISK_CJ', 'BLUE_P6', 'CASSIAN_THORNE',  # hunt-72 batch C (2026-11-21)
             'KRUSHA_P', 'PRINCE', 'CLUB_GOD', 'SLIME',  # batch-b2 celeb stand-ins (2026-11-21)
             'THE_VANDAL', 'THE_CUBIST', 'KID_GLIDE',
             'IRON_TUSK', 'AIR_JORDAN',  # hunt-72 unblocked-5 (2026-11-21)
             'JOHN_FORD', 'AKON_WARRIOR', 'KENJI_SAITO',  # hunt-72 D1 (2026-11-22)
             'HIKARU_ARASHI', 'HEATH_BROKER', 'GHOST_OF_LAHORE',
             'GREAT_WHITE_NORTH', 'HARDCORE_HARRY', 'FINANCE_DEMON',
             'ASTRID', 'AUDITOR_PRIME', 'AUDITOR_SECOND',
             'CELTIC_FURY', 'CHIP', 'DICE', 'GENERAL_VANCE',
             'LADY_RHIANNON', 'LION_OF_PUNJAB',
             'VADER',  # era attires (2026-11-22): Vader/Mammoth, canon #11
             'BLACK_TIGER',
             # Archive Class (2026-11-22, model-gap-archive lane): the 23
             # converted Archive characters (status candidate — the candidate branch
             # below also picks them up; the wave-3d dict.fromkeys dedupe guards
             # the overlap, so no row is emitted twice). Hyde is alias-only
             # (HYDE -> ABYSS) and is NOT here.
             'CRIMSON_MASK', 'KING_MIDAS', 'BANSHEE', 'IRON_CLAD',
             'NEON_NINJA', 'DRIFTER', 'SLEDGE', 'PROFESSOR',
             'JACKAL', 'SCYTHE', 'AVALANCHE', 'GRIDLOCK',
             'PYRO', 'VOLTAGE', 'AVIATOR', 'VORTEX',
             'BLITZ', 'PATRIOT', 'KRAKEN', 'WIDOWMAKER',
             'LUCHADOR', 'RED_DRAGON', 'SILENT_GUARD',
             # central-wiring landing (2026-11-23): 39 canon keys
             'ACID_TONGUE', 'ANACONDA', 'AXEL_HATCHETT', 'BIG_TOP_TANNER',
             'BRICK_LUSTER', 'BUCKSHOT_BAKER', 'CEDAR', 'CENTER_FIELD',
             'C_W_ASHFORD', 'DEACON_HOLT', 'EBB', 'EVER_FIELD',
             'FIELD_ARROW', 'FLANK', 'FOREST_ISLE', 'GAGE_TALLIS',
             'GIDEON_TALLMAN', 'GOLDEN_GRAIN', 'GOLD_CIRCLE', 'GOLD_ROOT',
             'HANK_HEATER', 'JACK_HYDE', 'KENJI_BAMBOO', 'KINDLE',
             'MARCO_DANGER', 'MORT_SWEENEY', 'NORTH_STERLING', 'ORANGE_BULLET',
             'POCKET_BOONE', 'PORTAL', 'PYLON', 'REVOLT',
             'SHIPWRIGHT', 'SKY_BRIDGE', 'SUMMER_BUTTERFLY', 'TREY_GROVE',
             'WICKED_PATH', 'WISTERIA_VALE', 'WISTERIA_WAVE'
             ]  # era attires (2026-11-22): Black Tiger/Onyx Stripe, canon #234
             # NOTE: THE_ANIMAL was here until 2026-11-23, when Mars ruled
             # the Animal fold (PR #498): same person = same character, so
             # THE_ANIMAL folded into ROAD_WARRIOR_ANIMAL and the key left
             # model_sources.json. ROAD_WARRIOR_ANIMAL is already in
             # NEW_CANON above (wave 3b), so no replacement row is needed.
             # Leaving the dead key here would only log a skip on every
             # generator run.
             # NOTE: the separate Nakamura entry was here until
             # 2026-11-22, when Mars ruled Nakamura IS Raja — the
             # entry folded into RAJA_ASCENDANT (canon "Raja");
             # the old canon name was a lane suggestion, never
             # approved. RAJA_ASCENDANT is already in NEW_CANON
             # above (hunt-72 batch D2), so no replacement row
             # is needed.
             # NOTE: VINCE_M is deliberately NOT here — game-only manager,
             # ZERO book hits, status candidate, so the candidate branch
             # below picks his row up automatically. Adding him would emit
             # his defaults row TWICE (the THE_MIZ precedent).
             # canon characters whose default is an imported model —
             # CHAR_MODEL_DEFAULTS is the engine's only default path,
             # so canon characters need explicit rows here or their
             # imported models stay picker-only (PR #198's gap).
             # NOTE: THE_MIZ was here until 2026-11-21, when Mars split him
             # off Donny Jr. into a new (unnamed) character — he is status
             # candidate now, so the candidate branch below picks his row
             # up automatically. Leaving him in NEW_CANON would emit his
             # defaults row TWICE.
             # NOTE: CHYNA was in wave 3b's NEW_CANON,
             # but Mars's 2026-11-21 Melissa ruling split
             # her out as her own character (canon name
             # TBD) — she is status candidate now, so the
             # candidate branch below picks her row up
             # automatically. Leaving her in NEW_CANON
             # would emit her defaults row TWICE.
             # NOTE: STING was deliberately NOT here at wave-3a time — all
             # 7 attires were unrigged statics (the WTF .mdl files carry
             # no skeleton), and a static default would freeze him in-ring
             # (the THEORY precedent). The auto-rig follow-up has now
             # rigged all 7 attires with the 175-joint 2K26 universal rig
             # (Tier-2 universal transfer, Cody Rhodes donor), so he gets
             # his CHAR_MODEL_DEFAULTS row.
# Coverage lane: originals with no engine default row yet. BANNON / VIPER /
# BRUTUS keep their existing defaults (already the right rows); TITAN and
# CAIN_ELIAS were covered by the models lane.
NEW_ORIGINALS = ['KAGE', 'ZEPHYR', 'MORTUS', 'GOLEM', 'RONIN', 'ATLAS_VANCE']

ARCH_STATS_JS = """  // Archetype stats — verbatim copy of the _ARCH_STATS table the engine's
  // _addChar uses (that table is block-scoped inside a try{} and cannot be
  // read from this brick, so the values are copied here, not re-derived).
  var ARCH = {
    powerhouse:{maxHp:120,stamina:170,chin:112,speedMultiplier:0.86,powerMultiplier:1.26,style:'BRAWLER',moves:['SCORPIO HOOK','RIGHT RIP','BODY KNEE','SUPLEX']},
    brawler:   {maxHp:110,stamina:190,chin:104,speedMultiplier:0.94,powerMultiplier:1.14,style:'BRAWLER',moves:['FIRE JAB','SCORPIO HOOK','BODY HOOK','STOMP']},
    striker:   {maxHp:96, stamina:210,chin:94, speedMultiplier:1.14,powerMultiplier:1.0, style:'MUAY_THAI',moves:['HEAD KICK','SPINNING ELBOW','LOW KICK','BODY KICK']},
    technician:{maxHp:104,stamina:200,chin:100,speedMultiplier:1.02,powerMultiplier:1.02,style:'TECHNICIAN',moves:['NECKBREAKER','SUPLEX','FIRE JAB','BODY KNEE']},
    highFlyer: {maxHp:86, stamina:236,chin:86, speedMultiplier:1.24,powerMultiplier:0.86,style:'LUCHA',moves:['RAT SWEEP','SUPERMAN PUNCH','FLYING KNEE','HEAD KICK']},
    freeAgent: {maxHp:100,stamina:200,chin:100,speedMultiplier:1.0, powerMultiplier:1.05,style:'ORTHODOX',moves:['FIRE JAB','LEO CROSS','SCORPIO HOOK','SUPLEX']}
  };"""


def _strip_generated(block, marker):
    """Remove a previously generated section: from the marker comment line to
    the end of the block. Returns (stripped_block, was_present). Generated
    rows are always appended at the end of their block, so everything after
    the marker belongs to the generator."""
    idx = block.find(marker)
    if idx == -1:
        return block, False
    # back up to the newline before the marker line (the insert starts with one)
    start = block.rfind('\n', 0, idx)
    if start == -1:
        start = idx
    return block[:start].rstrip('\n') + '\n', True


def esc(s):
    return s.replace("\\", "\\\\").replace("'", "\\'")


def _ensure_trailing_comma(block):
    """Ensure the last code line of a block ends with a comma, so appended rows
    parse. Skips trailing blank + comment lines; a comma is inserted BEFORE a
    trailing // comment, never after it. (CHAR_ALT_MODELS' last row has no
    trailing comma — appending rows after it without this is a SyntaxError.)"""
    lines = block.rstrip('\n').split('\n')
    i = len(lines) - 1
    while i >= 0 and (not lines[i].strip() or lines[i].lstrip().startswith('//')):
        i -= 1
    if i >= 0:
        s = lines[i].rstrip()
        m = re.search(r'\s//', s)
        code = s[:m.start()].rstrip() if m else s
        comment = s[m.start() + 1:] if m else ''
        if code and not code.endswith((',', '{', '[')):
            lines[i] = code + ',' + (' ' + comment if comment else '')
    return '\n'.join(lines) + '\n'


def display_name(c, glb):
    """'CAIN ELIAS · Attire 1' — name + the label of the slot holding this GLB."""
    label = None
    for slot, ref in (c.get('attires') or {}).items():
        if ref['glb'] == glb:
            label = ref['label']
            break
    if not label:
        for m in c['model_sources']:
            if m['glb'] == glb:
                label = m['attire']
                break
    return "%s · %s" % (c['name'].upper(), label or 'Attire')


def default_row(c):
    return "  %s:{url:'%s',name:'%s'}," % (
        c['key'], c['default_model'], esc(display_name(c, c['default_model'])))


def library_row(c, m):
    name = "%s · %s" % (c['name'].upper(), m['attire'])
    if not m['rigged']:
        name += ' (static — display only)'
    return "  { name:'%s', url:'%s', charKey:'%s' }," % (
        esc(name), m['glb'], c['key'])


def alt_entries(c):
    """Rigged non-default attires + legacy default, as CHAR_ALT_MODELS items."""
    out = []
    default = c.get('default_model')
    seen_urls = set()
    # ring3/ring4/ring5: Black Tiger I+III era-attires lane
    # (2026-11-22) + era-fix follow-up (red alternate).
    # BLACK_TIGER is the only character with ring3+ attires,
    # so this changes generator output only for it.
    for slot in ('ring1', 'entrance1', 'ring2', 'entrance2',
                 'ring3', 'ring4', 'ring5'):
        ref = (c.get('attires') or {}).get(slot)
        if ref and ref['glb'] != default:
            out.append("{id:'%s_%s',label:'%s',url:'%s'}" % (
                c['key'], slot, esc(ref['label']), ref['glb']))
            seen_urls.add(ref['glb'])
    leg = c.get('legacy_default')
    # The legacy is only a separate alt when it is NOT already a slotted
    # attire (KIKO: the old default is both legacy AND entrance1 — listing
    # it twice would put the same model in the picker twice).
    if leg and leg['glb'] not in seen_urls:
        out.append("{id:'%s_legacy',label:'%s',url:'%s'}" % (
            c['key'], esc(leg['label']), leg['glb']))
    return out


def brick_js(data):
    """The end brick: data literal + target heights + parts API + registration."""
    chars = data['characters']
    heights = {c['key']: c['target_height_m'] for c in chars}
    # The registration count in the comment below is computed from the data,
    # not hardcoded — a hardcoded count goes stale the next time a character
    # lands (the wave-3c copy said 23/19 on every branch, including branches
    # where the true count was 22/18).
    n_cand = sum(1 for c in chars if c['status'] == 'candidate')
    n_num = sum(1 for c in chars if c['status'] == 'numbered')
    lit = json.dumps(data, ensure_ascii=False, separators=(',', ':'))
    lit = lit.replace('</script', '<\\/script')  # defensive: never close our own block
    hlit = json.dumps(heights, ensure_ascii=False, separators=(',', ':'))
    return """<script>
// BANNON_MODEL_SOURCES — multi-source roster data + imported-model wiring (%s).
// GENERATED by tools/models/gen_model_wiring.py from src/data/model_sources.json —
// do not hand-edit; change the JSON and re-run the generator.
// What this brick does:
//   * window.BANNON_MODEL_SOURCES — the full roster data: per wrestler, N models
//     keyed by source game (No Mercy, VPW2, western-heart, ...), 4 attire slots,
//     parts, canon identity (canon_name null until Mars approves one).
//   * window.CHAR_TARGET_HEIGHT + window.__targetHeightFor(side) — the bind path
//     scales each GLB to its character's target height (default 1.78 m).
//   * window.BANNON_PARTS — part slots for the creation suite (mix parts across
//     games; select a whole model as an attire). Parts land from the full-pull
//     lane; only Pantera's tail exists in-repo today.
//   * Registers the %d new characters (%d roster candidates + %d Numbered) in
//     CHAR_META / CHAR_ATTIRE / CHAR_HAIR / CHAR_BODY / MOVESET_DB / ROSTER_SPEC,
//     replicating _addChar (block-scoped, not callable from a later brick).
//     Candidates carry faction 'Roster Candidate' and a bio that starts with
//     PROPOSAL — nothing is canon until Mars approves it.
//   * Canon backfill (frontend lane 2026-11-19): 9 of the 12 canon cast never
//     had a MOVESET_DB entry, so ROSTER_ALL() never listed them and they could
//     not be selected or spawned. Canon members missing from MOVESET_DB get the
//     archetype-template entry (+ ROSTER_SPEC, + CHAR_META from the model data
//     with the engine's own neutral colors). Existing entries are untouched.
//   * Originals (status 'original', coverage lane 2026-11-19): the 9 original
//     cast members already exist in the engine (CHAR_META / MOVESET_DB /
//     ROSTER_SPEC), so the brick registers nothing for them — only their
//     models (above) and target heights land here.
window.BANNON_MODEL_SOURCES = %s;
window.CHAR_TARGET_HEIGHT = %s;
window.__targetHeightFor = function(side){
  try{
    var f=(typeof fighterFor==='function')?fighterFor(side):null;
    var k=f?(typeof charModelKey==='function'?charModelKey(f):null):null;
    var t=k&&window.CHAR_TARGET_HEIGHT?window.CHAR_TARGET_HEIGHT[k]:0;
    return (t&&isFinite(t)&&t>0)?t:0;
  }catch(e){ return 0; }
};
window.BANNON_PARTS = {
  slots:['head','hair','face','torso','arms','legs','hands','feet','attire_top','attire_bottom','accessory'],
  partsFor:function(key){
    var c=(window.BANNON_MODEL_SOURCES.characters||[]).find(function(x){return x.key===key;});
    return c?c.parts||[]:[];
  },
  partsInSlot:function(key,slot){
    return window.BANNON_PARTS.partsFor(key).filter(function(p){return p.slot===slot;});
  },
  allParts:function(){
    var out=[];(window.BANNON_MODEL_SOURCES.characters||[]).forEach(function(c){
      (c.parts||[]).forEach(function(p){out.push({key:c.key,part:p});});});
    return out;
  }
};
(function(){
%s
  var list=(window.BANNON_MODEL_SOURCES&&window.BANNON_MODEL_SOURCES.characters)||[];
  var added=0;
  list.forEach(function(c){
    if(c.status==='canon'){
      // Canon backfill (frontend lane 2026-11-19): 9 of the 12 canon cast
      // never had a MOVESET_DB entry, so ROSTER_ALL() never listed them.
      // Canon members carry no proc data (their look lives in the engine),
      // so only the moveset + roster-spec + identity entries are
      // backfilled — from the model data, with the engine's own neutral
      // colors where the data has none. The canon flag honors
      // engine_canon where the model data records one (it differs from
      // status for Master Sensei and Wreck Patterson); existing entries
      // are untouched either way.
      if(window.CHAR_META&&!window.CHAR_META[c.key]){
        window.CHAR_META[c.key]={label:c.label,col:0x888888,accent:0xffffff,skin:0xc8987a,
          faction:c.faction,canon:(c.engine_canon!=null?c.engine_canon:true),bio:c.bio,archetype:c.archetype};
      }
      if(typeof MOVESET_DB!=='undefined'&&!MOVESET_DB[c.key]){
        var a=ARCH[c.archetype]||ARCH.freeAgent;
        MOVESET_DB[c.key]={maxHp:a.maxHp,stamina:a.stamina,chin:a.chin,speedMultiplier:a.speedMultiplier,
          powerMultiplier:a.powerMultiplier,moves:a.moves.slice()};
        if(typeof ROSTER_SPEC!=='undefined'&&!ROSTER_SPEC[c.key])
          ROSTER_SPEC[c.key]={style:a.style,heightScale:1.0,reachScale:1.0};
        added++;
      }
      return;
    }
    if(c.status!=='candidate'&&c.status!=='numbered') return;
    if(!c.proc) return;
    if(window.CHAR_META&&!window.CHAR_META[c.key]){
      window.CHAR_META[c.key]={label:c.label,col:c.proc.col,accent:c.proc.accent,skin:c.proc.skin,
        faction:c.faction,canon:false,bio:c.bio,archetype:c.archetype};
    }
    if(window.CHAR_ATTIRE) window.CHAR_ATTIRE[c.key]=window.CHAR_ATTIRE[c.key]||c.proc.attire;
    if(window.CHAR_HAIR) window.CHAR_HAIR[c.key]=window.CHAR_HAIR[c.key]||c.proc.hair;
    if(window.CHAR_BODY) window.CHAR_BODY[c.key]=window.CHAR_BODY[c.key]||c.proc.body;
    if(typeof MOVESET_DB!=='undefined'&&!MOVESET_DB[c.key]){
      var a=ARCH[c.archetype]||ARCH.freeAgent;
      MOVESET_DB[c.key]={maxHp:a.maxHp,stamina:a.stamina,chin:a.chin,speedMultiplier:a.speedMultiplier,
        powerMultiplier:a.powerMultiplier,moves:a.moves.slice()};
      if(typeof ROSTER_SPEC!=='undefined'&&!ROSTER_SPEC[c.key])
        ROSTER_SPEC[c.key]={style:a.style,heightScale:1.0,reachScale:1.0};
      added++;
    }
  });
  try{ console.log('[models] BANNON_MODEL_SOURCES: '+list.length+' characters, '+added+' new on the roster'); }catch(e){}
})();
</script>
""" % (MARK, n_cand + n_num, n_cand, n_num, lit, hlit, ARCH_STATS_JS)


def apply_defaults(text, chars, log):
    by_key = {c['key']: c for c in chars}
    start = text.index('const CHAR_MODEL_DEFAULTS = {')
    end = text.index('\n};', start)
    block = text[start:end]
    # 1a. change the 9 canon defaults (replace the LAST row per key — the
    # effective one; an earlier shadowed duplicate row, if any, is left alone).
    for key in CHANGED_CANON:
        c = by_key[key]
        new_row = default_row(c)
        if new_row.strip() in block:
            log.append('defaults: %s already new' % key)
            continue
        # NOTE: [ \t]*, never \s*, around the row — \s* matches newlines, so a
        # \s* after the row's closing brace would eat the blank line + the
        # following comment line and the replacement would DELETE that comment.
        pat = re.compile(r"^[ \t]*%s[ \t]*:[ \t]*\{[ \t]*url[ \t]*:[ \t]*'[^']*'[ \t]*,[ \t]*name[ \t]*:[ \t]*'[^']*'[ \t]*\}[ \t]*,?[ \t]*(//.*)?$" % key,
                         re.M)
        matches = list(pat.finditer(block))
        assert matches, 'no CHAR_MODEL_DEFAULTS row for %s' % key
        m = matches[-1]
        block = block[:m.start()] + new_row + block[m.end():]
        log.append('defaults: %s -> %s' % (key, c['default_model']))
    # 1b. insert the new defaults (3 canon + 17 candidates + 4 Numbered).
    # Wave 3d (2026-11-21): dedupe — a character that is BOTH in NEW_CANON
    # and a candidate used to get TWO identical rows, because new_keys was the
    # plain concatenation. THE_MIZ + TERRY_FUNK are NOT in NEW_CANON (the
    # candidate branch below emits their rows), but the dedupe guards the next
    # overlap. dict.fromkeys preserves first-seen order.
    new_keys = list(dict.fromkeys(
        NEW_CANON + [c['key'] for c in chars
                     if c['status'] in ('candidate', 'numbered')
                     and c.get('default_model')]))
    block, had_old = _strip_generated(
        block, '  // --- imported models (%s)' % MARK)
    if had_old:
        log.append('defaults: replaced %d generated rows from current JSON' % len(new_keys))
    rows = ['\n  // --- imported models (%s) — generated, see tools/models/gen_model_wiring.py ---' % MARK,
            '  // THEORY has no default: all four imported attires are unrigged statics.']
    for key in new_keys:
        if key not in by_key:
            # A NEW_CANON character whose model PR hasn't merged into this
            # branch yet (e.g. wave 2's SCOTT_HALL on a branch cut before
            # PR #215 merges) — skip it, don't crash the whole run. The
            # row lands when that character's merge runs the generator.
            log.append('defaults: %s not in model_sources.json (skipped)' % key)
            continue
        rows.append(default_row(by_key[key]))
    block = _ensure_trailing_comma(block).rstrip('\n') + '\n' + '\n'.join(rows) + '\n'
    if not had_old:
        log.append('defaults: inserted %d new rows' % len(new_keys))
    # 1c. (theory lane 2026-11-19) the 1b insert ran once and skips on
    # re-run, so a character who GAINS a default later (Theory, once her
    # Attire 1 was rigged) never got a row. Insert rows for any char with a
    # default_model but no row yet, and drop the stale THEORY comment now
    # that she has one.
    stale = "  // THEORY has no default: all four imported attires are unrigged statics.\n"
    if by_key.get('THEORY', {}).get('default_model') and stale in block:
        block = block.replace(stale, '')
        log.append('defaults: removed stale THEORY-no-default comment')
    # A NEW_CANON key not in model_sources.json yet (its model PR
    # hasn't merged — e.g. OSPREAY before the split lands) is skipped
    # here too, matching 1b; without the guard this is a KeyError.
    missing = [k for k in new_keys
               if k in by_key
               and not re.search(r"^[ \t]*%s[ \t]*:" % k, block, re.M)]
    skipped = [k for k in new_keys
               if k not in by_key
               and not re.search(r"^[ \t]*%s[ \t]*:" % k, block, re.M)]
    if skipped:
        # Same as the 1b guard: a NEW_CANON character whose model PR
        # hasn't merged yet (wave 3c on a pre-#221 branch) -- skip,
        # don't crash. The row lands when that merge runs this script.
        log.append('defaults: %s not in model_sources.json (skipped)' %
                   ', '.join(skipped))
    if missing:
        rows = [default_row(by_key[k]) for k in missing]
        block = _ensure_trailing_comma(block).rstrip('\n') + '\n' + '\n'.join(rows) + '\n'
        log.append('defaults: inserted %d late rows (%s)' % (len(missing), ', '.join(missing)))
    # 1d. coverage lane: per-key insertion for the 6 originals with no row yet
    # (the models lane's whole-block guard above would skip them entirely).
    missing = []
    for key in NEW_ORIGINALS:
        if not re.search(r"^[ \t]*%s[ \t]*:[ \t]*\{" % key, block, re.M):
            missing.append(key)
    if missing:
        rows = ['\n  // --- original cast defaults (%s) — generated, see tools/models/gen_model_wiring.py ---' % MARK_COV]
        for key in missing:
            rows.append(default_row(by_key[key]))
        block = _ensure_trailing_comma(block).rstrip('\n') + '\n' + '\n'.join(rows) + '\n'
        log.append('defaults: inserted %d original rows (%s)' % (len(missing), ', '.join(missing)))
    else:
        log.append('defaults: original rows already inserted')
    return text[:start] + block + text[end:]


def apply_library(text, chars, log):
    start = text.index('const MODEL_LIBRARY = [')
    end = text.index('\n];', start)
    block = text[start:end]
    block, had_old = _strip_generated(
        block, '  // --- imported models (%s)' % MARK)
    rows = ['\n  // --- imported models (%s) — generated, see tools/models/gen_model_wiring.py ---' % MARK,
            '  // Static entries are display-only (they cannot articulate in-ring) and are labeled as such.']
    n = 0
    for c in chars:
        for m in c['model_sources']:
            rows.append(library_row(c, m))
            n += 1
    block = _ensure_trailing_comma(block).rstrip('\n') + '\n' + '\n'.join(rows) + '\n'
    if had_old:
        log.append('library: replaced generated rows from current JSON (%d rows)' % n)
    else:
        log.append('library: inserted %d rows' % n)
    return text[:start] + block + text[end:]


_ALT_ITEM = re.compile(r"\{id:'([^']*)',label:'([^']*)',url:'([^']*)'\}")


def _alt_items(row_text):
    """(id, url, full_text) triples for each {id,label,url} item in a row."""
    return [(m.group(1), m.group(3), m.group(0))
            for m in _ALT_ITEM.finditer(row_text)]


def apply_alts(text, chars, log):
    start = text.index('window.CHAR_ALT_MODELS = {')
    end = text.index('\n};', start)
    block = text[start:end]
    # Prune rows for characters with no alt entries left: a split (the
    # 2026-11-21 Aerialist split — RICOCHET keeps only his PWG model)
    # leaves a row of another character's models that the loop below
    # never touches (it skips characters with no entries). Drop items
    # whose URL is no longer among the character's own models; if the
    # row empties, remove the row entirely.
    for c in chars:
        if alt_entries(c):
            continue
        key = c['key']
        pat = re.compile(r"^([ \t]*%s:[ \t]*\[)([^\]]*)(\][ \t]*,?[ \t]*)$" % key, re.M)
        m = pat.search(block)
        if not m:
            continue
        own_urls = {mm['glb'] for mm in c['model_sources']}
        items = _alt_items(m.group(2))
        kept = [t for _i, u, t in items if u in own_urls]
        if len(kept) == len(items):
            continue
        if kept:
            block = (block[:m.start()] + m.group(1) + ' '
                     + ', '.join(kept) + ' ' + m.group(3)
                     + block[m.end():])
            log.append('alts: %s dropped %d stale items'
                       % (key, len(items) - len(kept)))
        else:
            end = m.end()
            if end < len(block) and block[end] == '\n':
                end += 1
            block = block[:m.start()] + block[end:]
            log.append('alts: removed empty row for %s (%d stale items)'
                       % (key, len(items)))
    new_rows = []
    for c in chars:
        entries = alt_entries(c)
        if not entries:
            continue
        key = c['key']
        pat = re.compile(r"^([ \t]*%s:[ \t]*\[)(.*)(\][ \t]*,?[ \t]*)$" % key, re.M)
        m = pat.search(block)
        if m:
            # Wave 3i (2026-11-21): the old check skipped the whole row
            # when the FIRST entry was present — but appending a new alt
            # to a character that already has one (Big E '12 alongside
            # the existing outfit alt) leaves the first entry present
            # and the new one missing. Skip only when ALL entries are
            # present; otherwise fall through to the merge below, which
            # dedupes by id + URL.
            if all(e in m.group(2) for e in entries):
                log.append('alts: %s already has new entries' % key)
                continue
            # Replace-by-id + dedupe-by-URL: a promotion re-slots the old
            # attires, so the new entries reuse slot ids the old row already
            # has under DIFFERENT urls (KIKO_entrance1 was attire01, now
            # attire02) and repeat urls the old row already has under
            # different ids (attire02 as both KIKO_entrance1 and
            # KIKO_legacy). Blind append would duplicate both. Drop the
            # stale items first; hand-added items with unique ids/urls
            # (TITAN_unmasked, TITAN_white) survive untouched.
            new_items = _alt_items(', '.join(entries))
            new_ids = {i for i, _u, _t in new_items}
            new_urls = {u for _i, u, _t in new_items}
            kept = [t for i, u, t in _alt_items(m.group(2))
                    if i not in new_ids and u not in new_urls]
            kept_urls = {u for _i, u, _t in _alt_items(', '.join(kept))}
            add = [t for _i, u, t in new_items if u not in kept_urls]
            row = ', '.join(kept + add)
            block = block[:m.start()] + m.group(1) + ' ' + row + ' ' + \
                m.group(3) + block[m.end():]
            log.append('alts: %s += %d entries (%d stale dropped)'
                       % (key, len(add),
                          len(_alt_items(m.group(2))) - len(kept)))
        else:
            new_rows.append('  %s: [ %s ],' % (key, ', '.join(entries)))
    if new_rows:
        # Per-key dedup above already prevents double-insertion (a key present
        # in the block takes the append-or-skip branch), so new key rows are
        # ALWAYS inserted — never skipped on the MARK. Skipping here is what
        # left the 2K26 characters without alt-attire rows on a re-run.
        ins = ''
        if not (MARK in block and 'imported attires' in block):
            ins = '\n  // --- imported attires (%s) — generated, see tools/models/gen_model_wiring.py ---' % MARK
        block = _ensure_trailing_comma(block).rstrip('\n') + ins + '\n' + '\n'.join(new_rows) + '\n'
        log.append('alts: inserted %d new rows' % len(new_rows))
    return text[:start] + block + text[end:]


def apply_bonemap(text, log):
    old = "[['mixamorigSpine2','Spine2','spine_03'], 'spineMid','chest'],"
    new = "[['mixamorigSpine2','Spine2','spine_03','Chest'], 'spineMid','chest'],  // 'Chest' added %s: Pantera's 22-joint WH rig names its chest bone 'Chest'" % MARK
    if new in text:
        log.append('bonemap: already applied')
        return text
    # #264 form: PR #264 merged the 2K bone map, so the Spine2 row
    # already carries 'Chest' AND 'J_Chest' — the Chest addition is
    # satisfied; do not re-add or assert.
    new264 = "[['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],"
    if new264 in text:
        log.append('bonemap: already applied (#264 form)')
        return text
    # PR #264 (2K skinning fix) appended 'J_Chest' to this same row, so the
    # exact-text check above no longer matches an already-applied row. The
    # edit's purpose is 'Chest' in the Spine2 candidate list — if it is there,
    # it is applied, whatever else the row now carries.
    if "'Spine2','spine_03','Chest'" in text:
        log.append('bonemap: already applied (row carries Chest, plus later additions)')
        return text
    assert text.count(old) == 1, 'BONE_MAP_EXACT Spine2 row count != 1 (%d)' % text.count(old)
    log.append('bonemap: added Chest to Spine2 row')
    return text.replace(old, new, 1)


def apply_bindhook(text, log):
    old = 'let s=1.78/hgt;'
    new = 'let s=((window.__targetHeightFor?window.__targetHeightFor(side):0)||1.78)/hgt;'
    if new in text:
        log.append('bindhook: already applied')
        return text
    assert text.count(old) == 1, 'bind scale line count != 1 (%d)' % text.count(old)
    log.append('bindhook: scale now uses per-character target height (1.78 default)')
    return text.replace(old, new, 1)



# --- 2K bone map constants (PR #264, verbatim) ---
BONEMAP_COMMENT = "// 2K RIG (BANNON_2K_RIG_MAP): the converted WWE 2K26 models ride the 175-joint universal rig with\n// J_ names (J_Shoulder_L, J_Elbow_L, ...). Each entry's candidate list ends with its 2K bone, so the\n// same retarget drives 2K models and Mixamo models — before this, a 2K model matched ZERO bones and\n// held its bind pose as a frozen statue while the physics skeleton moved. The 2K spine maps\n// J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 (PR #217's retarget map).\n"
OLD_EXACT_ROWS = "  [['mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],\n  [['mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],\n  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L'],     'shL','elL'],\n  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R'],   'shR','elR'],\n  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L'],   'elL','haL'],\n  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R'], 'elR','haR'],\n  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L'],   'wrL','haL'],\n  [['mixamorigRightHand','RightHand','hand_r','Hand_R'], 'wrR','haR'],\n  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L'],   'hipL','knL'],\n  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R'], 'hipR','knR'],\n  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L'],   'knL','ftL'],\n  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R'], 'knR','ftR'],\n  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L'],   'ankL','ftL'],\n  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R'], 'ankR','ftR'],\n  [['mixamorigSpine','Spine','spine_01'],   'pelvis','spineMid'],\n  [['mixamorigSpine1','Spine1','spine_02'], 'spineLow','chest'],\n  [['mixamorigSpine2','Spine2','spine_03','Chest'], 'spineMid','chest'],  // 'Chest' added web-upgrade models lane, 2026-11-19: Pantera's 22-joint WH rig names its chest bone 'Chest'\n  [['mixamorigNeck','Neck','neck_01'],      'chest','head'],\n  [['mixamorigHead','Head','head_01'],      'neck','head']"
NEW_EXACT_ROWS = "  [['J_Clavicle_L','mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],\n  [['J_Clavicle_R','mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],\n  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L'],     'shL','elL'],\n  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R','J_Shoulder_R'],   'shR','elR'],\n  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L','J_Elbow_L'],   'elL','haL'],\n  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R','J_Elbow_R'], 'elR','haR'],\n  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L','J_Wrist_L'],   'wrL','haL'],\n  [['mixamorigRightHand','RightHand','hand_r','Hand_R','J_Wrist_R'], 'wrR','haR'],\n  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L','J_Leg_L'],   'hipL','knL'],\n  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R','J_Leg_R'], 'hipR','knR'],\n  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L','J_Knee_L'],   'knL','ftL'],\n  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R','J_Knee_R'], 'knR','ftR'],\n  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L','J_Foot_L'],   'ankL','ftL'],\n  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R','J_Foot_R'], 'ankR','ftR'],\n  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineMid'],\n  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','chest'],\n  [['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],  // 'Chest' added web-upgrade models lane, 2026-11-19: Pantera's 22-joint WH rig names its chest bone 'Chest'\n  [['mixamorigNeck','Neck','neck_01','J_Neck'],      'chest','head'],\n  [['mixamorigHead','Head','head_01','J_Head'],      'neck','head']"
OLD_PASS2 = '    for(const [tok,fromJ,toJ] of useMap){ let b=null; for(const nm in bones){ if(nm.includes(tok) && !_taken.has(bones[nm])){ b=bones[nm]; break; } } if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); } }'
NEW_PASS2 = "    for(const [tok,fromJ,toJ] of useMap){ let b=null; for(const nm in bones){ if(nm.startsWith('h_')) continue; if(nm.includes(tok) && !_taken.has(bones[nm])){ b=bones[nm]; break; } } if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); } }"

def apply_2k_bonemap(text, log):
    """2K RIG bone map (PR #264's engine fix, folded into the generator so
    every wiring run carries it): the converted WWE 2K26 models ride the
    175-joint universal rig with J_ names. Each BONE_MAP_EXACT row gains
    its 2K bone (J_Clavicle FIRST on the shoulder rows; spine
    J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 per PR #217), and
    the PASS 2 substring loop skips h_* helper bones so H_Elbow_* can't
    hijack a token. Without this a 2K model matches ZERO bones and holds
    its bind pose as a frozen statue while the physics skeleton moves.
    Idempotent: skips when the 2K candidates are already present."""
    if "'J_Shoulder_L'" in text and "'J_Clavicle_L'" in text:
        log.append('2k-bonemap: already applied')
        return text
    anchor = "// Each row is [ [candidate names...], fromJoint, toJoint ]; the bone points from -> to.\n"
    assert text.count(anchor) == 1, 'BONE_MAP_EXACT anchor count != 1'
    assert OLD_EXACT_ROWS in text, 'BONE_MAP_EXACT rows not in expected form'
    text = text.replace(anchor, anchor + BONEMAP_COMMENT, 1)
    text = text.replace(OLD_EXACT_ROWS, NEW_EXACT_ROWS, 1)
    assert text.count(OLD_PASS2) == 1, 'PASS 2 line count != 1'
    text = text.replace(OLD_PASS2, NEW_PASS2, 1)
    log.append('2k-bonemap: added 2K J_* candidates to BONE_MAP_EXACT + h_ guard in PASS 2')
    return text

BRICK_START = '<script>\n// BANNON_MODEL_SOURCES \u2014 multi-source roster data'


def apply_brick(text, data, log):
    if BRICK_START in text:
        s = text.index(BRICK_START)
        e = text.index('</script>', s) + len('</script>')
        # Preserve the exact separator (newlines) that followed the old
        # brick's </script>: brick_js ends with one newline, so splicing it
        # in front of the original separator adds one blank line per run
        # (2026-11-21: two runs added two blank lines before the FRONTEND
        # brick). Strip the brick's trailing newline and reuse the original
        # separator — re-runs are byte-identical.
        m = re.match(r'\n*', text[e:])
        sep = m.group(0)
        rest = text[e + len(sep):]
        # The brick is the last thing before </html>; swallow the blank lines
        # between </script> and </html> so re-runs don't add one per run.
        h = text.find('</html>', e)
        if h != -1 and text[e:h].strip() == '':
            rest = text[h:]
            sep = '\n'
        text = text[:s] + brick_js(data).rstrip('\n') + sep + rest
        log.append('brick: replaced BANNON_MODEL_SOURCES brick with current JSON')
        return text
    if 'window.BANNON_MODEL_SOURCES' in text:
        # A brick exists but not in the expected shape — do not touch it.
        log.append('brick: present but unrecognized shape, left alone')
        return text
    assert text.count('</html>') == 1, 'expected exactly one </html>'
    log.append('brick: inserted BANNON_MODEL_SOURCES brick before </html>')
    return text.replace('</html>', brick_js(data) + '\n</html>', 1)


def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    check = '--check' in sys.argv
    root = args[0] if args else '.'
    data = json.load(open(root + '/src/data/model_sources.json', encoding='utf-8'))
    chars = data['characters']
    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        path = root + '/' + fname
        text = open(path, encoding='utf-8').read()
        log = []
        text = apply_defaults(text, chars, log)
        text = apply_library(text, chars, log)
        text = apply_alts(text, chars, log)
        text = apply_bonemap(text, log)
        text = apply_bindhook(text, log)
        text = apply_2k_bonemap(text, log)
        text = apply_brick(text, data, log)
        print('== %s ==' % fname)
        for line in log:
            print('  ' + line)
        if not check:
            open(path, 'w', encoding='utf-8').write(text)
            print('  WROTE %s (%d bytes)' % (path, len(text.encode('utf-8'))))


if __name__ == '__main__':
    main()
