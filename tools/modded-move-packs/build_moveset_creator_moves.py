"""Build MOVESET_CREATOR_MOVES.json from MOD_MOVES_REGISTRY.json.
Category / launch spot / target state are INFERRED FROM THE MOVE NAME ONLY.
The .move bytes and the hashed-key adef JSONs do not encode category,
launch spot, or target state, so every such field carries
category_source / inference_basis = 'move-name-only' and a confidence.
Owner must confirm before these become canon. Re-run after the decode
lane lands clips: flip status via --decoded <move-id> <clip-json-path>,
or for the whole landed set at once via --decoded-manifest
decoded/clips-manifest.json (preferred: one --decoded=<id>=<path> only
carries a move's SINGLE primary clip, but every move here has 3-11
clips, so the manifest is what populates decoded_clip_hashes /
decoded_clip_count / primary_clip for all of them).

Re-runs PRESERVE the enriched per-move fields a previous run computed
(decoded_clip_hashes, decoded_clip_count, primary_clip,
missing_segments, orphan_clips) from the existing output file: a plain
rebuild from the registry alone cannot recompute them (primary_clip /
missing_segments / orphan_clips come from the adef-vs-shipped-clip
comparison, not from the registry), so rebuilding without preserving
them silently drops them. --decoded-manifest re-derives the hash lists
from the manifest (authoritative) and only keeps a preserved
primary_clip when its hash is still in that move's manifest set.
"""
import json, sys, os

REG = os.path.expanduser('~/workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json')
STAGING = os.path.expanduser('~/workspace/bannon-all-animations-clips-sources/staging')
OUT = os.path.expanduser('~/workspace/bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json')

# move_name -> (category, confidence, launch_spot, target_state, note)
# launch_spot ids reuse the BANNON_DIVING_FINISHERS registry where they
# apply (top_rope / middle_rope / turnbuckle / corner); 'standing' =
# no launch spot, move starts on the mat.
ASSIGN = {
 "CX '02": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed."),
 "Chaotic Dragon Suplex": ("finisher","medium","standing","grappled","Dragon suplex driver; grappled opponent."),
 "Coup De Grace 2": ("finisher","high","top_rope","grounded_down","Diving double foot stomp off the top rope onto a downed opponent."),
 "Gourdbuster + Knee Strike 2": ("signature","medium","standing","grappled","Grapple combo; grappled opponent."),
 "Helluva Kick/Blue Thunder Bomb Combo": ("finisher","medium","corner","corner","Corner combo: kick then bomb; opponent in the corner."),
 "Kyle Fletcher Scoop Slam": ("signature","high","standing","grappled","Scoop slam; grappled opponent."),
 "Powerbomb H-Bomb 1": ("finisher","high","standing","grappled","Powerbomb; grappled opponent."),
 "Powerbomb H-Bomb 2": ("signature","high","standing","grappled","Powerbomb variant of H-Bomb 1; grappled opponent."),
 "Standing Shooting Star Press Kamigoye": ("finisher","high","top_rope","grounded_down","Standing shooting star / diving press onto a downed opponent. Name says 'standing' for the attacker start; launch is the top rope."),
 "Stinger Splash + Butterfly Suplex": ("signature","medium","corner","corner","Corner splash then suplex; opponent in the corner."),
 "Chaos Theory Backbreaker": ("finisher","medium","standing","grappled","Backbreaker; grappled opponent."),
 "Middle Rope Bomaye": ("signature","high","middle_rope","corner","Middle-rope knee; opponent in the corner. DEFS-ONLY: no .clip shipped."),
 "Military Press GTS": ("signature","medium","standing","grappled","Military press into GTS; grappled opponent. DEFS-ONLY: no .clip shipped."),
 "Naomi's Extended Letter": ("signature","low","standing","grappled","Name gives no launch/target; unconfirmed."),
 "Overwatch": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed."),
 "Project Angle": ("regular","low","standing","grappled","Reads as an Angle Slam variant; unconfirmed."),
 "Psychosurgery": ("finisher","medium","standing","grappled","Named finisher; grappled opponent."),
 "Rainmaker 4": ("signature","high","standing","standing","Rainmaker variant (Chaos Theory Rainmaker); standing opponent."),
 "Rainmaker 5": ("signature","high","standing","standing","Rainmaker variant (Forearm Rainmaker); standing opponent."),
 "Rainmaker 2": ("signature","high","standing","grounded_down","Rainmaker variant (Grounded Rainmaker); downed opponent."),
 "Rainmaker 3": ("signature","high","standing","standing","Rainmaker variant (Short Arm Lariats Into Rainmaker); standing opponent."),
 "Rainmaker": ("finisher","high","standing","standing","Standing Rainmaker lariat; standing opponent."),
 "Raintrigger 2": ("signature","high","standing","standing","Raintrigger variant (Forearm Raintrigger); standing opponent."),
 "Raintrigger": ("finisher","high","standing","standing","Raintrigger knee; standing opponent."),
 "Remigiri": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed."),
 "Resident Evil": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed."),
 "Rope Walking Coup De Grace": ("finisher","high","top_rope","grounded_down","Walks the ropes, dives onto a downed opponent."),
 "Sacred Silence": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed. DEFS-ONLY: no .clip shipped."),
 "Saiba Express": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed. DEFS-ONLY: no .clip shipped."),
 "Sandie Driver 3": ("regular","medium","standing","grappled","Driver variant; grappled opponent. Owner to confirm finisher vs regular. DEFS-ONLY: no .clip shipped."),
 "Snap Snatch Northern Lights Bomb": ("signature","medium","standing","grappled","Northern Lights bomb; grappled opponent."),
 "Standing Lawn Dart": ("regular","medium","standing","grappled","Throw into the corner/ropes; grappled opponent. DEFS-ONLY: no .clip shipped."),
 "Switchblade Combo": ("signature","medium","standing","standing","Combo; standing opponent. DEFS-ONLY: no .clip shipped."),
 "Threetrigger": ("regular","low","standing","standing","Name gives no launch/target; unconfirmed."),
 "Total Karnage": ("finisher","medium","standing","grappled","Named finisher; grappled opponent."),
}

def slug(name):
    import re
    s = re.sub(r"[^a-z0-9]+", "-", name.lower()).strip("-")
    return s

def main():
    reg = json.load(open(REG))
    staged_moves = set()
    for root, _, files in os.walk(STAGING):
        for f in files:
            if f.endswith('.clip'):
                pass
    # staged = moves whose clip files exist under staging/
    import glob
    staged_clip_ids = set()
    for p in glob.glob(os.path.join(STAGING, '**', '*.clip'), recursive=True):
        import re
        m = re.search(r'Clip #(\d+)', p)
        if m: staged_clip_ids.add(m.group(1))
    decoded_arg = {}
    manifest_path = None
    for a in sys.argv[1:]:
        if a.startswith('--decoded='):
            mid, path = a[len('--decoded='):].split('=', 1)
            decoded_arg[mid] = path
        elif a.startswith('--decoded-manifest='):
            manifest_path = a[len('--decoded-manifest='):]
    # --decoded=<id>=<path> must point at a real landed clip JSON; refuse
    # to record a path that does not exist (no fake clips).
    out_dir = os.path.dirname(OUT)
    for mid, path in decoded_arg.items():
        if not os.path.exists(os.path.join(out_dir, path)):
            raise SystemExit('--decoded=%s=%s: file does not exist under %s' % (mid, path, out_dir))
    # Preserve enriched fields computed by an earlier run (see docstring).
    preserved = {}
    old_doc = {}
    if os.path.exists(OUT):
        try:
            old_doc = json.load(open(OUT))
            preserved = {m['id']: m for m in old_doc['moves']}
        except Exception as e:
            print('warning: could not read existing %s (%s); enriched fields will be rebuilt from the manifest only' % (OUT, e), file=sys.stderr)
    # Manifest mode: group landed clip hashes by move_name (authoritative
    # for decoded_clip_hashes / decoded_clip_count). Each hash file must
    # exist under decoded/ next to the manifest.
    manifest_hashes = {}  # slug -> sorted unique hashes
    if manifest_path:
        man = json.load(open(manifest_path))
        man_dir = os.path.dirname(os.path.abspath(manifest_path))
        by_name = {}
        for e in man['entries']:
            by_name.setdefault(e['move_name'], set()).add(e['clip_hash'])
        for name, hashes in by_name.items():
            for h in hashes:
                if not os.path.exists(os.path.join(man_dir, h + '.json')):
                    raise SystemExit('--decoded-manifest: decoded/%s.json missing for %r' % (h, name))
            manifest_hashes[slug(name)] = sorted(hashes)
        print('manifest: %d rows, %d moves, %d unique hashes' % (man.get('rows', len(man['entries'])), len(by_name), len(set().union(*by_name.values()))))
    moves = []
    for m in reg['moves']:
        name = m['move_name']
        if name not in ASSIGN:
            raise SystemExit('NO ASSIGNMENT for %r — add one, do not guess silently' % name)
        cat, conf, spot, target, note = ASSIGN[name]
        clip_ids = m['clip_ids']
        is_defs_only = m['clip_count'] == 0
        is_staged = bool(set(clip_ids) & staged_clip_ids)
        mid = slug(name)
        in_manifest = mid in manifest_hashes
        if in_manifest or mid in decoded_arg:
            status = 'decoded'
        elif is_defs_only:
            status = 'defs-only'
        elif is_staged:
            status = 'staged-undecoded'
        else:
            status = 'in-hand-undecoded'
        # Primary clip: keep the preserved adef-slot-0 primary when its hash
        # is still in this move's manifest set; otherwise (new move, or a
        # --decoded-only run) use the --decoded path's hash, else the first
        # manifest hash, and say so — never invent a hash.
        old = preserved.get(mid, {})
        hashes = manifest_hashes.get(mid, [])
        primary_hash = None
        primary_clip = None
        if hashes:
            old_primary = (old.get('primary_clip') or {}).get('clip_hash')
            if old_primary in hashes:
                primary_hash = old_primary
                primary_clip = old.get('primary_clip')
            else:
                primary_hash = hashes[0]
                if old_primary is not None:
                    print('note: %s preserved primary %s not in manifest; using %s' % (mid, old_primary, primary_hash))
        elif mid in decoded_arg:
            primary_hash = os.path.basename(decoded_arg[mid]).rsplit('.json', 1)[0]
        decoded_json = ('decoded/%s.json' % primary_hash) if primary_hash else decoded_arg.get(mid)
        move = {
            'id': mid,
            'move_name': name,
            'pack': m['pack'],
            'move_file': m['move_file'],
            'move_bytes': m['move_bytes'],
            'clip_ids': clip_ids,
            'adef_clip_ids': m.get('adef_clip_ids', []),
            'clip_files': m['clip_files'],
            'clip_count': m['clip_count'],
            'clip_bytes_total': sum(c['bytes'] for c in m['clip_files']),
            'adef_files': m.get('adef_files', []),
            'category': cat,
            'category_confidence': conf,
            'category_source': 'inferred-from-move-name-only',
            'launch_spot': spot,
            'launch_spot_source': 'inferred-from-move-name-only',
            'target_state': target,
            'target_state_source': 'inferred-from-move-name-only',
            'status': status,
            'staged': is_staged,
            'decoded': status == 'decoded',
            'decoded_clip_json': decoded_json,
            'registry_status': m['status'],
            'note': note,
            'decoded_clip_hashes': hashes,
            'decoded_clip_count': len(hashes),
            'primary_clip': primary_clip,
            # Adef-vs-shipped-clip comparison; preserved from the earlier
            # run that computed it — the registry alone cannot recompute it.
            'missing_segments': old.get('missing_segments', []),
            'orphan_clips': old.get('orphan_clips', []),
        }
        if hashes and move['decoded_clip_count'] != move['clip_count']:
            print('warning: %s decoded %d of %d clips' % (name, move['decoded_clip_count'], move['clip_count']), file=sys.stderr)
        moves.append(move)
    out = {
        'generated': '2026-11-22',
        'source_registry': '~/workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json',
        'source_registry_generated': reg.get('generated'),
        'packs': reg['packs'],
        'counts': {
            'moves_total': len(moves),
            'dexter_moves': sum(1 for x in moves if x['pack'] == 'dexter'),
            'golden_moves': sum(1 for x in moves if x['pack'] == 'golden-modders'),
            'clip_files_total': sum(x['clip_count'] for x in moves),
            'clip_files_dexter': sum(x['clip_count'] for x in moves if x['pack'] == 'dexter'),
            'clip_files_golden': sum(x['clip_count'] for x in moves if x['pack'] == 'golden-modders'),
            'decoded': sum(1 for x in moves if x['decoded']),
            'staged_undecoded': sum(1 for x in moves if x['status'] == 'staged-undecoded'),
            'in_hand_undecoded': sum(1 for x in moves if x['status'] == 'in-hand-undecoded'),
            'defs_only': sum(1 for x in moves if x['status'] == 'defs-only'),
        },
        'defs_only_moves': [x['move_name'] for x in moves if x['status'] == 'defs-only'],
        'defs_only_correction': 'The brief said 7 Golden defs-only moves; the registry verifies 8 (25 Golden = 17 with clips + 8 defs-only). The 8 are listed in defs_only_moves. Defs-only moves have NO .clip files and are NOT counted as clips in hand.',
        'category_rule': 'finisher = flagship named finisher; signature = named variant/combo of a finisher; regular = everything else. All categories are inferred from the move NAME ONLY (see category_source); the .move bytes and hashed-key adef JSONs do not encode category. Owner to confirm.',
        'slots': {'finisher': 1, 'signature': 2, 'regular': 4},
        'status_meaning': {
            'decoded': 'A decoded clip JSON exists and is linked in decoded_clip_json. Only these moves can be assigned to a moveset slot.',
            'staged-undecoded': 'Clip .clip files are staged for the decode lane but no decoded clip JSON exists yet. Assigning is REFUSED with "needs decode".',
            'in-hand-undecoded': 'Clip .clip files are in hand (in the pack) but not staged and not decoded. Assigning is REFUSED with "needs decode".',
            'defs-only': 'No .clip files shipped at all (.move + adefs only, reuses stock 2K26 clips by ID). Assigning is REFUSED with "needs decode" until a stock-clip decode lands.',
        },
        'moves': moves,
    }
    # Carry over any top-level keys an earlier lane added that this builder
    # does not itself compute (e.g. wiring_updated / wiring_note /
    # known_discrepancies) instead of silently dropping them on rebuild.
    for k, v in old_doc.items():
        if k not in out:
            out[k] = v
    json.dump(out, open(OUT, 'w'), indent=2, ensure_ascii=False)
    print('wrote', OUT)
    print(out['counts'])
    print('defs-only:', out['defs_only_moves'])
    print('staged:', [x['move_name'] for x in moves if x['staged']])
    print('by category:', {c: sum(1 for x in moves if x['category']==c) for c in ('finisher','signature','regular')})
    print('by status:', {s: sum(1 for x in moves if x['status']==s) for s in ('decoded','staged-undecoded','in-hand-undecoded','defs-only')})

if __name__ == '__main__':
    main()
