"""Generate the 175 per-move IK JSON files (assets/moves/ik/2k/<move_id>.json)."""
import json, os, re
from collections import defaultdict

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, 'out', 'ik', '2k')
os.makedirs(OUT, exist_ok=True)

dt = json.load(open(os.path.join(WORK, 'DT_BannonMoves_2K.json')))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
refs = json.load(open(os.path.join(WORK, 'bannon_refs.json')))
naming = json.load(open(os.path.join(WORK, 'naming.json')))
inv = json.load(open(os.path.join(WORK, 'clip_inventory.json')))
inv_by_key = {(r['category'], r['hexid'], int(r['variant']), int(r['role'])): r for r in inv}
gn = json.load(open(os.path.join(WORK, 'gap_nearest.json')))
third = json.load(open(os.path.join(WORK, 'third_pass.json')))
chain = third.get('chain', {})

prim = {}
for fn in ('primaries.json', 'primaries_fourth.json', 'primaries_fifth.json'):
    for mid, p in json.load(open(os.path.join(WORK, fn))).items():
        if p.get('primary'):
            prim[mid] = p

# shared-motion groups: same (motion, variant) primary for several DT moves
by_motion = defaultdict(list)
for mid, p in prim.items():
    by_motion[(p['primary'], p['primary_variant'])].append(mid)

GAP_REASONS = {
 'avalanche_verdict': ("The engine key TOP_ROPE is a generic category key, not a move name, and 'Avalanche' alone does not identify a move (avalanche = top-rope). The nearest 2K19 motions are specific different moves (Avalanche Pedigree, Avalanche Victory Roll).", None),
 'championship_strut': ("No strut taunt motion exists in 2K19 (searched all categories for strut/throat/belt/pose). The engine key 'favorite' is a category key, not a move name.", None),
 'elevated_crab': ("No elevated crab motion exists in 2K19 (only Boston Crab and Single Leg Boston Crab; neither is elevated). The elevation is the move's defining feature.", None),
 'face_wash_stomp': ("Position mismatch: the 2K19 'Face Wash' (56/DB29) is a corner move, but the DT move is a ground (Face Up) move.", 'Face Stomp 1/2 (55/D6E0, 55/D6FA) -- a face stomp, not a face wash'),
 'fireman_s_spinebuster': ("No fireman's-carry spinebuster exists in 2K19 (0 hits); the Fireman's Carry clip alone does not cover the slam.", None),
 'grapevine_choke': ("No grapevine choke exists in 2K19, and the engine key CHOKE is too generic to identify a specific choke.", None),
 'hamstring_chop': ("No hamstring chop exists in 2K19 ('Hamstring Crusher' is a crusher, not a chop; 'Falling Chop'/'Running Chop' target elsewhere).", None),
 'high_angle_rolling_clutch_pin': ("No rolling-clutch pin exists in 2K19 ('Rolling Pin' is a roll-up, 'Inside Cradle Pin' is a cradle -- neither is the rolling clutch).", 'Rolling Pin (50/C55A) + Inside Cradle Pin (51/C878)'),
 'jab_flurry': ("No jab flurry or jab combination exists in 2K19 (only single jabs: 'Left Jab', 'Texas Jab').", None),
 'japanese_rolling_clutch_pin': ("No rolling-clutch pin exists in 2K19 ('Rolling Pin' is a roll-up, 'Inside Cradle Pin' is a cradle -- neither is the rolling clutch).", 'Rolling Pin (50/C55A) + Inside Cradle Pin (51/C878)'),
 'kidney_stomp': ("No kidney stomp exists in 2K19 ('Knee Stomp' targets the knee; 'King Stomp' is a false friend).", None),
 'knife_edge_sermon': ("'Knife Edge' without 'Chop' is a partial name match and the engine key is empty, so the strike type is unconfirmed.", 'Knife Edge Chop 5 (59/E9FF)'),
 'meteor_stomp': ("No double-stomp motion exists in 2K19 (0 hits for 'Double Stomp'); the engine key is DOUBLE_STOMP.", None),
 'middle_rope_stomp': ("No double-stomp motion exists in 2K19 (0 hits for 'Double Stomp'); the engine key is DOUBLE_STOMP.", None),
 'mudhole_liturgy': ("'Mudhole' without 'Stomps' is a partial name match and the engine key is empty.", 'Mudhole Stomps 1/2 (56/DB24, 59/EA4B)'),
 'piledriver': ("No plain 2K19 piledriver exists (only Flip/Texas/Spike variants); the DT description itself says the animation arrives with the AKI retarget.", None),
 'rear_avalanche': ("The engine key TOP_ROPE is a generic category key, not a move name, and 'Avalanche' alone does not identify a move.", None),
 'reverse_momo_clutch_pin': ("No 'Momo Clutch' exists in 2K19 (a specific named pin).", None),
 'ring_of_saturn': ("No arm-trap crank submission exists in 2K19 by name (engine key ARM_TRAP_CRANK).", None),
 'roaring_elbow': ("'Rolling Elbow' is a different technique (a forward roll into an elbow) from the Roaring Elbow (a spinning back elbow); the names differ and the mechanics differ.", 'Rolling Elbow 1/2 (40/9CBB, 50/C54F)'),
 'roll_up_counter': ("A counter into a roll-up; the 2K19 'Rolling Pin' is not a counter.", None),
 'senton_splash': ("No plain senton splash exists in 2K19 (all Senton motions are qualified: Running/Flip/Cannonball/Diving/Springboard/Middle Rope) and the DT position is Face Up, not Running.", 'Running Senton 1/2 (33/8224, 33/8232)'),
 'showboat_slap': ("No matching slap exists in 2K19 ('Butt Slap'/'Face Slap' are different slaps); 'Showboat' is flavor but the slap type is unidentified.", None),
 'signature_pose': ("No signature-pose taunt exists in 2K19. The engine key 'favorite' is a category key, not a move name.", None),
 'slingshot_comet': ("No springboard splash (or slingshot splash) motion exists in 2K19 (engine key SPRINGBOARD_SPLASH).", 'Slingshot Meteora/DDT/Complete Shot (45/B130, 57/DEB9, 57/DEC2) -- slingshot moves, not a splash'),
 'stiff_palm': ("No plain palm strike exists in 2K19 (only qualified variants: Looping/Uppercut/Double Palm Strike); 'stiff' is a force descriptor, 'looping' is an arc -- different qualifiers.", 'Looping Palm Strike (40/9EDC)'),
 'stomping_combo': ("No stomp combination exists in 2K19 (only single stomping kicks); the combo is the move's identity.", None),
 'taunt_the_fallen': ("No matching taunt exists in 2K19. The engine key 'opponent' is a category key, not a move name.", None),
 'throat_slash_taunt': ("No throat-slash taunt exists in 2K19 ('Throat Thrust' is a strike, not a taunt).", None),
 'title_belt_pose': ("No belt-pose taunt exists in 2K19. The engine key 'crowd' is a category key, not a move name.", None),
 'toe_hold_twist': ("No submission toe hold exists in 2K19 (only takedown variants: Spinning/Drop Toe Hold).", None),
 'turnbuckle_shoulder': ("No match; the nearest 2K19 motion ('Turnbuckle Clothesline') is a different strike.", None),
 'tusk_driver': ("A piledriver variant, but the specific variant is unidentified ('Tusk' does not map to the Flip/Texas/Spike piledrivers in 2K19).", None),
 'self_destruct_headbutt': ("The plain 'Headbutt' does not cover the self-destruct variant (the qualifier is the move's identity -- a headbutt that damages the attacker).", 'Headbutt (40/9D10)'),
}

IK_METHOD = ("Lean 22-bone FK over the 2K19 YANM Part A rotation tracks (W4-validated math: "
 "R_anim = Rx(v2)@Ry(v0)@Rz(v1), 1 unit = 360/256 deg; joint local = R_rest @ R_anim; "
 "elbow -128 flags -> 0; leg byte2 +180 deg; keys unwrapped before sampling; 60 fps assumed). "
 "Skeleton: ch10002 YOBJ rest pose. No root motion (J_Hips Part B undecoded) -- figures animate "
 "in place, hips height constant, so falls are measured by spine inclination + head height relative "
 "to the hips, not by descent. Knee angles read ~straight (knee blocks undecoded).")
IK_COORDS = ("Positions in cm, file coordinates: up = -Y, ground Y=0, origin under the root. "
 "Spine inclination 0 deg = upright, 90 deg = horizontal, 180 deg = inverted.")
POS_REASON = ("Attacker-receiver relative TRANSLATION over time is not recoverable from 2K19 clips: "
 "J_Hips Part B (root motion) is undecoded, and the 0DAECC2D Part A values are tiny (range about "
 "-13..+10, first=last=0) -- not a position trajectory. What exists: facing yaw per performer "
 "(and their difference at 0/25/50/75/100%), plus the raw param event tables (0006/0007/0008) "
 "whose first columns are frame-like and SHARED between the two performers (candidate sync/impact "
 "frames; semantics unverified, recorded raw only).")

def bannon_clip(mid):
    r = refs[mid]
    out = {'status': r['status'],
           'source_ref': 'assets/moves/moveset_sources.json on branch muse/web-upgrade (sibling registry, read-only) + move_clip_map.json'}
    if r['library_move_refs']:
        out['library_move_refs'] = r['library_move_refs']
    if r['move_clip_map']:
        out['move_clip_map'] = r['move_clip_map']
    if r['status'] == 'none':
        out['note'] = ('No Bannon-side clip wired yet: the move has no library_move entry in the '
                       'sibling moveset registry and no move_clip_map entry. The side-by-side '
                       'viewer cannot pair this move until the sibling wires a Bannon clip.')
    return out

def dt_ref(row):
    return {'display_name': row.get('DisplayName'),
            'move_class': row.get('MoveClass'),
            'position_group': row.get('PositionGroup'),
            'from_position': row.get('FromPosition'),
            'engine_key': row.get('EngineKey'),
            'description': row.get('Description')}

n_full = n_partial = n_gap = 0
for mid, row in sorted(moves.items()):
    nm = naming[mid]
    p = prim.get(mid)
    doc = {'move_id': mid, 'display_name': nm['display_name'], 'base_name': nm['base_name'],
           'datatable_ref': dt_ref(row), 'bannon_clip': bannon_clip(mid)}
    if nm['collisions']:
        doc['name_collisions'] = nm['collisions']
    if p is None:
        reason, review = GAP_REASONS[mid]
        near = gn.get(mid, {}).get('nearest') or []
        doc.update({'source': None, 'coverage': 'gap', 'gap_reason': reason,
                    'nearest_2k19_motions': [{'motion': x['motion'], 'name': x['name'],
                                              'score': x['score']} for x in near],
                    'source_game_clips': None, 'ik': None, 'positioning': None,
                    'reaction': None,
                    'mapping': {'method': 'none',
                                'note': 'No defensible mapping to a 2K19 motion by name, engine key, or flavor-rename rule. No clip data was invented.'}})
        if review:
            doc['review_candidate'] = review
        n_gap += 1
    else:
        solo = bool(p.get('solo'))
        fk = json.load(open(os.path.join(WORK, 'fk', f'{mid}.json')))
        cat, hx = p['primary'].split('/')
        var = int(p['primary_variant'])
        flags = list(p.get('flags') or [])
        if p.get('ambiguous'):
            flags.append('ambiguous_primary')
        if p.get('variant_override'):
            flags.append('variant_override')
        if p.get('r1_take_match'):
            flags.append('take_name_match')
        perf = fk['performers']
        for label in ('attacker', 'receiver'):
            if label in perf and perf[label].get('root_frame_ambiguous'):
                flags.append(f'root_frame_ambiguous_{label}')
        shared = [m for m in by_motion[(p['primary'], p['primary_variant'])] if m != mid]
        if shared:
            flags.append('shared_source_motion')
            doc['shared_motion_with'] = sorted(shared)
        doc['flags'] = sorted(set(flags))
        doc['source'] = '2k19'
        doc['coverage'] = 'full' if solo else 'partial'
        doc['gap_reason'] = None if solo else (
            'Positioning unavailable: ' + POS_REASON.split('. What exists:')[0].split(': ', 1)[1] +
            '. IK + reaction data present; positioning keyframes cannot be derived until root motion is decoded.')
        clips = {'motion': p['primary'], 'motion_name': p['primary_name'],
                 'motion_id': int(hx, 16), 'variant': var, 'solo': solo}
        for role, label in ((0, 'attacker'), (1, 'receiver')):
            if label not in perf:
                clips[label] = None
                continue
            iv = inv_by_key.get((cat, hx, var, role))
            clips[label] = {'yanm_file': perf[label]['yanm_file'],
                            'path': perf[label]['path'],
                            'yma': iv['yma'] if iv else None,
                            'seq': iv['seq'] if iv else None,
                            'take': perf[label].get('take'),
                            'frames': perf[label]['frames'],
                            'duration_s': perf[label]['duration_s'],
                            'param_dir': perf[label].get('param_dir')}
        if fk.get('pair'):
            clips['pair'] = fk['pair']
        clips['alternates'] = [{'motion': c['key'], 'name': c['name'],
                                'real_pairs': c.get('real_pairs'),
                                'pair_takes': c.get('pair_takes')}
                               for c in p.get('candidates', []) if c['key'] != p['primary']]
        doc['source_game_clips'] = clips
        # ik: performer metrics + keyframes, event tables moved to positioning
        ik = {'method': IK_METHOD, 'coordinates': IK_COORDS,
              'limitations': ['No root motion: figures animate in place; hips height is constant.',
                              'Knee angles read ~176 deg constant (knee blocks undecoded).',
                              'Lying prone/supine is not decided (knee test dead in v1; toe test confounded by sell-rolls).'],
              'attacker': {k: v for k, v in perf['attacker'].items()
                           if k not in ('event_tables', 'yanm_file', 'path', 'take', 'param_dir')}}
        if 'receiver' in perf:
            ik['receiver'] = {k: v for k, v in perf['receiver'].items()
                              if k not in ('event_tables', 'yanm_file', 'path', 'take', 'param_dir')}
        else:
            ik['receiver'] = None
        doc['ik'] = ik
        evt = {}
        for label in ('attacker', 'receiver'):
            if label in perf:
                evt[label] = perf[label].get('event_tables')
        if solo:
            doc['positioning'] = {'status': 'n/a',
                                  'note': 'Solo taunt: no receiver exists, so attacker-receiver positioning does not apply.',
                                  'event_tables': evt}
            doc['reaction'] = None
            doc['reaction_note'] = 'Solo taunt: no receiver exists, so there is no receiver reaction.'
        else:
            doc['positioning'] = {'status': 'unavailable', 'reason': POS_REASON,
                                  'facing_at_fractions': fk.get('pair', {}).get('facing_at_fractions'),
                                  'shared_event_frames': fk.get('pair', {}).get('shared_event_frames'),
                                  'event_tables': evt}
            doc['reaction'] = perf['receiver'].get('reaction')
            doc['reaction_note'] = ('Rotation-based sell metrics from the receiver clip: fall onset is '
                                    'the first frame with spine inclination >45 deg; end state is '
                                    'upright/bent/down by end inclination. No descent or bounce is '
                                    'measurable without root motion.')
        mapping = {'method': p['method'],
                   'engine_key': p.get('engine_key') or row.get('EngineKey'),
                   'r1_take_match': bool(p.get('r1_take_match')),
                   'ambiguous': bool(p.get('ambiguous')),
                   'tied': p.get('tied') or []}
        if mid in chain:
            mapping['nm_name'] = chain[mid]['nm_name']
            mapping['nm_chain_confidence'] = chain[mid].get('confidence')
        if p.get('variant_override'):
            mapping['variant_override'] = p['variant_override']
        if p.get('note'):
            mapping['note'] = p['note']
        mapping['candidates'] = [{'motion': c['key'], 'name': c['name'],
                                  'real_pairs': c.get('real_pairs')} for c in p.get('candidates', [])]
        doc['mapping'] = mapping
        if solo:
            n_full += 1
        else:
            n_partial += 1
    json.dump(doc, open(os.path.join(OUT, f'{mid}.json'), 'w'), indent=1)
print(f'generated: FULL {n_full} PARTIAL {n_partial} GAP {n_gap} total {n_full+n_partial+n_gap}')
import subprocess
print(subprocess.run(['du', '-sh', os.path.join(WORK, 'out')], capture_output=True, text=True).stdout.strip())
print(subprocess.run(['ls', OUT], capture_output=True, text=True).stdout.count('\n'), 'files')
