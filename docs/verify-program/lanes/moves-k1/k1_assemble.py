#!/usr/bin/env python3
"""K1 lane, Stage B: assemble per-move IK/positioning/reaction files.

Reads Stage A clip summaries + FK frames and the M1/M3 lane inputs
(move lists + P1/P2 pairings -- reused as inputs, not rebuilt), and
writes the per-move JSON files under build/out/assets/moves/ik/aki/.

Pairing rules (from the data, never guessed):
  NM:   P1 clip at AnimID N pairs with the P2 clip at N+1 of the same
        base move (MOVE-ANIM-MAP.md: "adjacent AnimIDs"). Verified on
        the 58-row verified map (Rock Bottom 1240/1241, Stunner
        1228/1229, ...). Reversal P2s (N-1) are recorded as alternates,
        flagged reversal, never as the primary pair.
  VPW2: P1 at anim_index N pairs with P2 at N+1, same (category,
        move_number, move_name) -- M1's verified rule.

Coverage:
  full    -- attacker clip + receiver clip both present in the bank
  partial -- only one side (P1-only, P2-only, single-performer, or
             phase-only); reason recorded
  gap     -- no clip data at all

Bannon-side refs (side-by-side pairing, Mars 2026-11-19 addendum):
  NM:   signature_manifest.json (Bannon clip name -> NM file_id) +
        moveset_sources.json registry (wrestler/slot/library_move)
  VPW2: M1 moveset_sources_vpw2.json registry names (VPW2_ANIM_XXXX);
        flagged converted=false -- no VPW2 clip JSONs exist yet in
        Bannon assets/moves/clips/ (NM-only converter so far).

Mars's move-naming rule (2026-11-19 ~18:23): pulled moves KEEP their
original names. Every move entry carries `name` (original, unrenamed)
and `display_name`: the display name gets a "(No Mercy)" / "(VPW2)"
parenthetical where the same base name also exists in another source's
move set (checked against M1's VPW2 movesets in Bannon PR #128, M2's
2K DataTable in PR #127, and the Bannon move library). Names unique to
one source stay bare. Within one game, same-name moves in different
categories get ", <Category>" appended; VPW2 same-name moves in the
same category with different move numbers get " #<number>". No two
display names in this output are the same (asserted).
"""
import json
import os
import re
import sys
import unicodedata

import numpy as np

sys.path.insert(0, '/tmp/k1/sibling')
import aki_to_bannon as ak  # noqa: E402

LANE = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/moves-k1')
BUILD = os.path.join(LANE, 'build')
OUT = os.path.join(BUILD, 'out', 'assets', 'moves', 'ik', 'aki')
M3 = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/moves-m3/work')
M1 = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2')
NM_BANK = os.path.expanduser('~/workspace/no-mercy-reextract/out/animations')
VPW2_BANK = os.path.expanduser(
    '~/workspace/grok-declined-items/wh-jp-clone/teardown/'
    'virtual-pro-wrestling-2/animations')
VPW2_TEARDOWN = os.path.expanduser(
    '~/workspace/grok-declined-items/wh-jp-clone/teardown/virtual-pro-wrestling-2')
SIB = '/tmp/k1/sibling'
FPS = 60.0
FK_JOINTS = ['pelvis', 'chest', 'head', 'haL', 'haR', 'ftL', 'ftR']

NM_CLIP_REF = 'western-heart teardown/wwf-no-mercy/animations/clips/anim_{fid}.npy'
VPW2_CLIP_REF = ('western-heart teardown/virtual-pro-wrestling-2/'
                 'animations/clips/anim_{fid}.npy')


def slug(s):
    s = unicodedata.normalize('NFKD', s or '').encode('ascii', 'ignore').decode()
    s = re.sub(r'[^a-z0-9]+', '-', s.lower()).strip('-')
    return s or 'unnamed'


def r3(x):
    return round(float(x), 3)


def load_json(p):
    with open(p) as f:
        return json.load(f)


# ------------------------------------------------------------------ inputs
def load_inputs():
    d = {}
    d['nm_summ'] = load_json(os.path.join(BUILD, 'clip_summaries_no-mercy.json'))
    d['vpw2_summ'] = load_json(os.path.join(BUILD, 'clip_summaries_vpw2.json'))
    d['nm_fk'] = np.load(os.path.join(BUILD, 'fk_frames_no-mercy.npz'))
    d['vpw2_fk'] = np.load(os.path.join(BUILD, 'fk_frames_vpw2.npz'))
    d['nm_universe'] = load_json(os.path.join(M3, 'universe_assignments.json'))
    d['nm_verified'] = load_json(os.path.join(M3, 'verified_map.json'))
    d['nm_matkings'] = load_json(os.path.join(M3, 'mat-kings-move-database.json'))
    d['nm_moves_menu'] = load_json(os.path.join(M3, 'nm_moves.json'))
    d['sig'] = load_json(os.path.join(SIB, 'signature_manifest.json'))
    d['registry'] = load_json(os.path.join(SIB, 'moveset_sources.json'))
    d['lib_webup'] = load_json('/tmp/k1/bannon_move_library_webup.json')
    d['lib_main'] = load_json('/tmp/k1/bannon_move_library_main.json')
    d['dt_main'] = load_json('/tmp/k1/DT_BannonMoves_2K_main.json')
    d['dt_pr127'] = load_json('/tmp/k1/DT_BannonMoves_2K.json')
    d['vpw2_map'] = load_json(os.path.join(VPW2_TEARDOWN, 'moveset',
                                           'move_anim_map.json'))
    d['vpw2_registry'] = load_json(os.path.join(M1, 'moveset_sources_vpw2.json'))
    d['m1_files'] = {}
    import glob as _glob
    for f in sorted(_glob.glob(os.path.join(M1, '*.json'))):
        name = os.path.basename(f)
        if name in ('moveset_sources_vpw2.json', 'vpw2_roster.json',
                    'vpw2_slot_map.json'):
            continue
        d['m1_files'][name[:-5]] = load_json(f)
    # No Mercy FileTableDB labels (system-range labels for the reaction catalog)
    d['ftdb'] = {}
    with open(os.path.join(M3, 'NoMercy-FileTableDB.txt')) as f:
        for line in f:
            m = re.match(r'^([0-9A-Fa-f]+)=AkiAnimation;(.*)$', line.strip())
            if m:
                d['ftdb'][m.group(1).upper()] = m.group(2).strip()
    return d


# ------------------------------------------------------- OM series on demand
_om_cache = {}


def om_series(game, fid):
    """Per-frame (om_y_m, x10_units, z10_units) for a clip, cached."""
    key = (game, fid)
    if key in _om_cache:
        return _om_cache[key]
    bank = NM_BANK if game == 'no-mercy' else VPW2_BANK
    stance_fid = '2DD9' if game == 'no-mercy' else '1A90'
    skey = ('stance_scale', game)
    if skey not in _om_cache:
        sc = ak.load_clip(bank, stance_fid)
        om_y_mean = float(np.mean(sc[:, ak.J['OverallMovement'], 1]))
        _om_cache[skey] = 0.90 / om_y_mean
    scale = _om_cache[skey]
    clip = ak.load_clip(bank, fid).astype(np.float64)
    om = clip[:, ak.J['OverallMovement'], :].astype(np.int32)
    y = ak.despike_121(clip[:, ak.J['OverallMovement'], 1]) * scale
    x = np.unwrap((om[:, 0] & 0x3FF).astype(float), period=1024.0)
    z = np.unwrap((om[:, 2] & 0x3FF).astype(float), period=1024.0)
    out = (y, x - x[0], z - z[0])
    if len(_om_cache) < 4000:
        _om_cache[key] = out
    return out


# ------------------------------------------------------------- IK per side
def ik_side(summ):
    js = summ['joints']
    driving = sorted(
        ({'joint': k, 'range_deg': v['range'],
          'peak_frame': v['peak_frame'],
          'max_deg_per_frame': v['max_deg_per_frame']}
         for k, v in js.items()),
        key=lambda d: -d['range_deg'])[:5]
    return {
        'driving_joints': driving,
        'joint_ranges_deg': {k: v['range'] for k, v in js.items()},
        'joint_start_end_deg': {k: [v['start'], v['end']]
                                for k, v in js.items()},
        'reach': summ['reach'],
        'duration_frames': summ['nframes'],
        'duration_s': summ['duration_s'],
    }


def ik_side_compact(summ):
    """Compact IK for phase pairs (full detail lives on the base pair)."""
    js = summ['joints']
    driving = sorted(
        ({'joint': k, 'range_deg': v['range'],
          'peak_frame': v['peak_frame'],
          'max_deg_per_frame': v['max_deg_per_frame']}
         for k, v in js.items()),
        key=lambda d: -d['range_deg'])[:5]
    return {
        'driving_joints': driving,
        'joint_ranges_deg': {k: v['range'] for k, v in js.items()},
        'duration_frames': summ['nframes'],
        'duration_s': summ['duration_s'],
    }


def reaction_compact(summ_r):
    r = reaction_data(summ_r)
    return {'trajectory_m': r['trajectory_m'], 'fall': r['fall'],
            'bounce': r['bounce'], 'sell_joints': r['sell_joints']}


def clip_ref(game, fid, anim_id, summ, bannon_clip=None):
    ref = {
        'file_id': '0x' + fid,
        'anim_id': anim_id,
        'nframes': summ['nframes'] if summ else None,
        'duration_s': summ['duration_s'] if summ else None,
        'clip_file': (NM_CLIP_REF if game == 'no-mercy'
                      else VPW2_CLIP_REF).format(fid=fid),
    }
    if bannon_clip:
        ref['bannon_clip'] = bannon_clip
    return ref


def pose_at(fk_npz, fid, frame):
    arr = fk_npz[fid]
    f = max(0, min(int(frame), arr.shape[0] - 1))
    return {jn: [r3(v) for v in arr[f, i]]
            for i, jn in enumerate(FK_JOINTS)}


def keyframes_for_pair(game, summ_a, summ_r, fid_a, fid_r, fk_npz):
    """Positioning keyframes on the shared move timeline (both clips
    start at t=0; each side sampled at its own clamped frame)."""
    n_a = summ_a['nframes']
    n_r = summ_r['nframes'] if summ_r else n_a
    n_move = max(n_a, n_r)
    events = [('start', 0)]
    if summ_r:
        if summ_r['om']['peak_frame'] > 0:
            events.append(('lift_peak', summ_r['om']['peak_frame']))
        if (summ_r['om']['impact_frame'] is not None
                and summ_r['om']['impact_frame'] > 0):
            events.append(('impact', summ_r['om']['impact_frame']))
    events.append(('mid', n_move // 2))
    events.append(('end', n_move - 1))
    # dedupe + sort by frame, keep first name per frame
    seen = {}
    for name, fr in events:
        seen.setdefault(int(fr), name)
    ya, xa, za = om_series(game, fid_a)
    yr, xr, zr = (om_series(game, fid_r) if summ_r and fid_r
                  else (None, None, None))
    out = []
    for fr in sorted(seen):
        fa = max(0, min(fr, n_a - 1))
        kf = {
            'name': seen[fr], 'frame': fr, 't_s': round(fr / FPS, 3),
            'attacker': {
                'frame': fa,
                'pelvis_m': r3(ya[fa]),
                'om_x_units': r3(xa[fa]), 'om_z_units': r3(za[fa]),
                'pose': pose_at(fk_npz, fid_a, fa),
            },
        }
        if summ_r and fid_r:
            fr2 = max(0, min(fr, n_r - 1))
            kf['receiver'] = {
                'frame': fr2,
                'pelvis_m': r3(yr[fr2]),
                'om_x_units': r3(xr[fr2]), 'om_z_units': r3(zr[fr2]),
                'pose': pose_at(fk_npz, fid_r, fr2),
            }
            kf['rel_height_m'] = r3(yr[fr2] - ya[fa])
        out.append(kf)
    return out


def reaction_data(summ_r, summ_a=None):
    om = summ_r['om']
    js = summ_r['joints']
    sell = sorted(({'joint': k, 'range_deg': v['range']}
                   for k, v in js.items()),
                  key=lambda d: -d['range_deg'])[:3]
    contact = summ_r.get('contact_frame')
    impact = om['impact_frame']
    return {
        'trajectory_m': {
            'start': om['y_start_m'], 'peak': om['y_max_m'],
            'peak_frame': om['peak_frame'],
            'impact': om['y_min_m'] if impact is not None else None,
            'impact_frame': impact, 'end': om['y_end_m'],
        },
        'fall': {
            'drop_m': r3(om['y_max_m'] - om['y_min_m']),
            'frames': (impact - om['peak_frame']
                       if impact is not None else None),
            'max_down_speed_mps': om['max_down_speed_mps'],
        },
        'bounce': {'count': om['bounces'],
                   'max_rebound_m': om['max_rebound_m']},
        'sell_joints': sell,
        'reaction_start_frame': contact,
        'reaction_start_signal': summ_r.get('contact_signal'),
        'contact_to_impact_frames': (
            (impact - contact)
            if (contact is not None and impact is not None) else None),
        'duration_frames': summ_r['nframes'],
        'duration_s': summ_r['duration_s'],
        'note': ('AKI move clips are trimmed to the action: the receiver '
                 'is already in motion at frame 0-3. The grapple setup '
                 'is a separate system clip, not part of this pair.'),
    }


# ------------------------------------------------------------ NM assembly
def build_nm(d):
    """Per-base-move IK files for No Mercy, grouped by category."""
    summ = d['nm_summ']
    fk = d['nm_fk']
    universe = d['nm_universe']
    verified = d['nm_verified']
    # Bannon clip name -> NM fid (signature manifest), inverted.
    bannon_by_fid = {}
    for name, fid in d['sig'].items():
        bannon_by_fid[fid.upper()] = name
    # Registry usages: Bannon clip name -> [{wrestler, slot, move, library_move}]
    reg_by_clip = {}
    for wslug, wd in d['registry']['wrestlers'].items():
        for msname, ms in wd.get('movesets', {}).items():
            if msname != 'no_mercy':
                continue
            for mv in ms['moves']:
                if mv.get('clip'):
                    reg_by_clip.setdefault(mv['clip'], []).append({
                        'wrestler': wd.get('name', wslug),
                        'wrestler_slug': wslug,
                        'slot': mv.get('slot'),
                        'move': mv.get('move'),
                        'library_move': mv.get('library_move'),
                        'kind': mv.get('kind'),
                        'recv': mv.get('recv'),
                    })
    fid_to_move = {}   # NM fid -> move_id (for the DataTable join)
    by_category = {}
    counts = {'full': 0, 'partial': 0, 'gap': 0}
    gap_list = []
    for key, v in sorted(universe.items()):
        cat = v['category']
        base = v['move']
        move_id = 'nm:%s:%s' % (slug(cat), slug(base))
        clips = v.get('clips', {})
        phases = v.get('phases', {})
        p1s = clips.get('P1', [])
        p2s = clips.get('P2', [])
        singles = clips.get('single', [])
        p2_by_anim = {c['anim_id']: c for c in p2s}
        pairs = []
        unpaired_p1 = []
        for c in p1s:
            mate = p2_by_anim.get(c['anim_id'] + 1)
            if mate:
                pairs.append((c, mate))
            else:
                unpaired_p1.append(c)
        used_p2 = {m['anim_id'] for _, m in pairs}
        unpaired_p2 = [c for c in p2s if c['anim_id'] not in used_p2]
        # Reversal P2 candidates: P2 at N-1 (MOVE-ANIM-MAP "No dedicated P2")
        reversal_p2 = {}
        for c in p1s:
            mate = p2_by_anim.get(c['anim_id'] - 1)
            if mate and mate['anim_id'] not in used_p2:
                reversal_p2[c['anim_id']] = mate
        entry = {
            'move_id': move_id,
            'name': base,
            'category': cat,
            'categories': v.get('categories', [cat]),
            'source': 'no-mercy',
            'move_ids': v.get('move_ids', []),
            'anim_ids': sorted({c['anim_id']
                                for c in p1s + p2s + singles
                                if c.get('anim_id') is not None}
                               | {c['anim_id']
                                  for plist in phases.values() for c in plist
                                  if c.get('anim_id') is not None}),
            'slots': v.get('slots', []),
            'power': v.get('power'),
            'menu_match': v.get('menu_match'),
        }
        for c in p1s + p2s + singles:
            fid_to_move.setdefault(c['file_id'][2:].upper(), []).append(move_id)
        # Primary pair = first adjacency pair (lowest AnimID).
        if pairs:
            p1, p2 = pairs[0]
            fid_a = p1['file_id'][2:].upper()
            fid_r = p2['file_id'][2:].upper()
            sa, sr = summ.get(fid_a), summ.get(fid_r)
            entry['coverage'] = 'full'
            entry['attacker'] = clip_ref('no-mercy', fid_a, p1['anim_id'], sa,
                                         bannon_by_fid.get(fid_a))
            entry['receiver'] = clip_ref('no-mercy', fid_r, p2['anim_id'], sr,
                                         bannon_by_fid.get(fid_r))
            entry['pairing'] = {
                'method': 'anim_id-adjacency (P2 = P1 AnimID + 1, same base move)',
                'verified': fid_a in verified and fid_r in verified,
            }
            if sa and sr:
                entry['ik'] = {'attacker': ik_side(sa),
                               'receiver': ik_side(sr)}
                entry['positioning'] = {
                    'keyframes': keyframes_for_pair('no-mercy', sa, sr,
                                                    fid_a, fid_r, fk),
                    'timeline_note': ('Both clips start at t=0 (move action '
                                      'onset). FK poses are per-performer '
                                      'local (root at origin, facing +X); '
                                      'shared-frame placement uses '
                                      'rel_height_m + OM travel + the '
                                      'grapple setup offset (engine data).'),
                }
                entry['reaction'] = reaction_data(sr, sa)
            counts['full'] += 1
            if len(pairs) > 1:
                entry['alternate_pairs'] = [
                    {'attacker': clip_ref('no-mercy', a['file_id'][2:].upper(),
                                          a['anim_id'],
                                          summ.get(a['file_id'][2:].upper()),
                                          bannon_by_fid.get(a['file_id'][2:].upper())),
                     'receiver': clip_ref('no-mercy', b['file_id'][2:].upper(),
                                          b['anim_id'],
                                          summ.get(b['file_id'][2:].upper()),
                                          bannon_by_fid.get(b['file_id'][2:].upper()))}
                    for a, b in pairs[1:]]
        elif p1s or singles:
            # Attacker-side data only.
            if p1s:
                c = p1s[0]
                fid_a = c['file_id'][2:].upper()
                sa = summ.get(fid_a)
                entry['coverage'] = 'partial'
                entry['gap_reason'] = ('attacker clip only; no dedicated '
                                       'receiver clip in the bank (AKI plays '
                                       'a generic system-range reaction for '
                                       'these moves -- see '
                                       'system-reactions/no-mercy.json)')
                entry['attacker'] = clip_ref('no-mercy', fid_a, c['anim_id'],
                                             sa, bannon_by_fid.get(fid_a))
                entry['receiver'] = None
                if sa:
                    entry['ik'] = {'attacker': ik_side(sa), 'receiver': None}
                    entry['positioning'] = {
                        'keyframes': keyframes_for_pair('no-mercy', sa, None,
                                                        fid_a, None, fk),
                        'timeline_note': ('Attacker only; receiver side is '
                                          'a generic system reaction, not '
                                          'paired here.'),
                    }
                entry['reaction'] = None
                if c['anim_id'] in reversal_p2:
                    rv = reversal_p2[c['anim_id']]
                    fid_rv = rv['file_id'][2:].upper()
                    entry['reversal_receiver_candidate'] = clip_ref(
                        'no-mercy', fid_rv, rv['anim_id'],
                        summ.get(fid_rv), bannon_by_fid.get(fid_rv))
                    entry['gap_reason'] += (' A (Reversal 1) P2 clip exists '
                                            'for this move (roles swapped); '
                                            'recorded as a candidate, not '
                                            'the pair.')
                elif any(k.startswith('Reversal') for k in phases):
                    entry['gap_reason'] += (' (Reversal 1) phase clips exist '
                                            'for this move (roles swapped) -- '
                                            'see phases; the victim side of '
                                            'the reversal is the nearest '
                                            'victim-side clip of this move.')
                if len(p1s) > 1:
                    entry['alternate_attackers'] = [
                        clip_ref('no-mercy', x['file_id'][2:].upper(),
                                 x['anim_id'],
                                 summ.get(x['file_id'][2:].upper()),
                                 bannon_by_fid.get(x['file_id'][2:].upper()))
                        for x in p1s[1:]]
            else:
                c = singles[0]
                fid_a = c['file_id'][2:].upper()
                sa = summ.get(fid_a)
                entry['coverage'] = 'partial'
                entry['gap_reason'] = ('single-performer clip(s) only; no '
                                       'dedicated receiver clip (strike / '
                                       'solo motion -- receiver reaction is '
                                       'a generic system clip, see '
                                       'system-reactions/no-mercy.json)')
                entry['attacker'] = clip_ref('no-mercy', fid_a, c['anim_id'],
                                             sa, bannon_by_fid.get(fid_a))
                entry['receiver'] = None
                if sa:
                    entry['ik'] = {'attacker': ik_side(sa), 'receiver': None}
                    entry['positioning'] = {
                        'keyframes': keyframes_for_pair('no-mercy', sa, None,
                                                        fid_a, None, fk),
                        'timeline_note': 'Single-performer clip; no receiver side.',
                    }
                entry['reaction'] = None
                if len(singles) > 1:
                    entry['alternate_singles'] = [
                        clip_ref('no-mercy', x['file_id'][2:].upper(),
                                 x['anim_id'],
                                 summ.get(x['file_id'][2:].upper()),
                                 bannon_by_fid.get(x['file_id'][2:].upper()))
                        for x in singles[1:]]
            counts['partial'] += 1
        elif p2s:
            c = p2s[0]
            fid_r = c['file_id'][2:].upper()
            sr = summ.get(fid_r)
            entry['coverage'] = 'partial'
            entry['gap_reason'] = ('receiver clip(s) only; no attacker clip '
                                   'in the bank')
            entry['attacker'] = None
            entry['receiver'] = clip_ref('no-mercy', fid_r, c['anim_id'], sr,
                                         bannon_by_fid.get(fid_r))
            entry['ik'] = {'attacker': None,
                           'receiver': ik_side(sr) if sr else None}
            entry['positioning'] = None
            entry['reaction'] = reaction_data(sr) if sr else None
            counts['partial'] += 1
        elif phases:
            entry['coverage'] = 'partial'
            entry['gap_reason'] = ('phase clips only (Repeat/Release/Win/'
                                   'Break Up); no base P1/P2 clips')
            entry['attacker'] = None
            entry['receiver'] = None
            entry['ik'] = None
            entry['positioning'] = None
            entry['reaction'] = None
            counts['partial'] += 1
        else:
            entry['coverage'] = 'gap'
            entry['gap_reason'] = 'no clips in the bank for this base move'
            entry['attacker'] = None
            entry['receiver'] = None
            entry['ik'] = None
            entry['positioning'] = None
            entry['reaction'] = None
            counts['gap'] += 1
            gap_list.append({'move_id': move_id, 'name': base,
                             'category': cat, 'reason': entry['gap_reason']})
        # Phase clips: paired by adjacency within each phase, IK summaries.
        if phases:
            ph_out = {}
            for ph_name, plist in sorted(phases.items()):
                p1ph = [c for c in plist if c['role'] == 'P1']
                p2ph = {c['anim_id']: c for c in plist if c['role'] == 'P2'}
                ph_pairs = []
                for c in p1ph:
                    mate = p2ph.get(c['anim_id'] + 1)
                    fa = c['file_id'][2:].upper()
                    fr = mate['file_id'][2:].upper() if mate else None
                    sa = summ.get(fa)
                    sr = summ.get(fr) if fr else None
                    ph_pairs.append({
                        'attacker': clip_ref('no-mercy', fa, c['anim_id'], sa,
                                             bannon_by_fid.get(fa)),
                        'receiver': (clip_ref('no-mercy', fr, mate['anim_id'],
                                              sr, bannon_by_fid.get(fr))
                                     if mate else None),
                        'ik_attacker': ik_side_compact(sa) if sa else None,
                        'ik_receiver': ik_side_compact(sr) if sr else None,
                        'reaction': reaction_compact(sr) if sr else None,
                    })
                # role-less phase clips (first=attacker, second=victim by
                # bank pair ordering -- MOVE-ANIM-MAP.md)
                roleless = [c for c in plist if c['role'] not in ('P1', 'P2')]
                if roleless and not ph_pairs:
                    for i in range(0, len(roleless) - 1, 2):
                        a, b = roleless[i], roleless[i + 1]
                        fa = a['file_id'][2:].upper()
                        fr = b['file_id'][2:].upper()
                        sa, sr = summ.get(fa), summ.get(fr)
                        ph_pairs.append({
                            'attacker': clip_ref('no-mercy', fa, a['anim_id'],
                                                 sa, bannon_by_fid.get(fa)),
                            'receiver': clip_ref('no-mercy', fr, b['anim_id'],
                                                 sr, bannon_by_fid.get(fr)),
                            'pairing_note': ('role-less phase clips: first = '
                                             'attacker, second = victim, by '
                                             'bank pair ordering'),
                            'ik_attacker': ik_side_compact(sa) if sa else None,
                            'ik_receiver': ik_side_compact(sr) if sr else None,
                            'reaction': reaction_compact(sr) if sr else None,
                        })
                if ph_pairs:
                    ph_out[ph_name] = ph_pairs
            if ph_out:
                entry['phases'] = ph_out
        # Verified-map + registry cross-refs.
        ver = []
        for fid in [c['file_id'][2:].upper()
                    for c in p1s + p2s + singles]:
            if fid in verified:
                ver.append({fid: verified[fid]})
        if ver:
            entry['verified_map'] = ver
        bannon_uses = []
        for fid in [c['file_id'][2:].upper()
                    for c in p1s + p2s + singles]:
            bn = bannon_by_fid.get(fid)
            if bn and bn in reg_by_clip:
                bannon_uses.extend(reg_by_clip[bn])
        if bannon_uses:
            entry['bannon_registry_uses'] = bannon_uses
        by_category.setdefault(cat, []).append(entry)
    return by_category, counts, gap_list, fid_to_move


# ---------------------------------------------------------- VPW2 assembly
ROLE_RE = re.compile(r'\((P1|P2)\)\s*$')


def build_vpw2(d):
    """Per-unique-move IK files for VPW2, grouped by category."""
    summ = d['vpw2_summ']
    fk = d['vpw2_fk']
    anims = d['vpw2_map']['animations']
    # Group move anims into moves: (category, move_number, move_name).
    groups = {}
    for a in anims:
        if a['kind'] != 'move':
            continue
        key = (a['category'], a.get('move_number'), a['move_name'])
        groups.setdefault(key, []).append(a)
    # M1 moveset membership: anim_id -> [{wrestler, move_id, ...}]
    membership = {}
    unlinked = []
    for slug_name, ms in d['m1_files'].items():
        for mv in ms.get('moves', []):
            if mv.get('linked') and mv.get('anim_id') is not None:
                membership.setdefault(mv['anim_id'], []).append({
                    'wrestler': ms.get('name'),
                    'wrestler_slug': slug_name,
                    'move_id': mv.get('move_id'),
                    'bannon_slot': mv.get('bannon_slot'),
                })
            else:
                unlinked.append({
                    'wrestler': ms.get('name'),
                    'wrestler_slug': slug_name,
                    'move_id': mv.get('move_id'),
                    'category': mv.get('category'),
                    'move_name': mv.get('move_name'),
                    'name_status': mv.get('name_status'),
                    'reason': 'no identifiable clip in the VPW2 bank (M1 unlinked)',
                })
    # VPW2 registry (M1) Bannon clip names per file_id.
    reg_by_fid = {}
    for wslug, wd in d['vpw2_registry']['wrestlers'].items():
        for msname, ms in wd.get('movesets', {}).items():
            for mv in ms.get('moves', []):
                fid = (mv.get('vpw2_file_id') or '').upper()
                if fid:
                    reg_by_fid.setdefault(fid, []).append({
                        'wrestler': wd.get('name', wslug),
                        'wrestler_slug': wslug,
                        'slot': mv.get('slot'),
                        'move': mv.get('move'),
                        'clip': mv.get('clip'),
                        'recv': mv.get('recv'),
                    })
    by_category = {}
    counts = {'full': 0, 'partial': 0, 'gap': 0}
    for key in sorted(groups, key=lambda k: (str(k[0]), str(k[1]), str(k[2]))):
        cat, num, name = key
        items = sorted(groups[key], key=lambda a: a['anim_index'])
        # Pair adjacent (P1)/(P2) entries.
        pairs = []
        singles = []
        used = set()
        for i, a in enumerate(items):
            if a['anim_index'] in used:
                continue
            m = ROLE_RE.search(a['label'] or '')
            if m and m.group(1) == 'P1' and i + 1 < len(items):
                b = items[i + 1]
                mb = ROLE_RE.search(b['label'] or '')
                if (mb and mb.group(1) == 'P2'
                        and b['anim_index'] == a['anim_index'] + 1):
                    pairs.append((a, b))
                    used.add(a['anim_index'])
                    used.add(b['anim_index'])
                    continue
            if m and m.group(1) == 'P2':
                # P2 without a preceding P1 in this group.
                singles.append(('P2', a))
                used.add(a['anim_index'])
            elif not m:
                singles.append(('single', a))
                used.add(a['anim_index'])
            else:
                singles.append(('P1', a))
                used.add(a['anim_index'])
        p1_anim = pairs[0][0]['anim_id'] if pairs else (
            items[0]['anim_id'] if items else None)
        move_id = 'vpw2:%s' % (p1_anim if p1_anim is not None else
                               slug('%s-%s-%s' % (cat, num, name)))
        entry = {
            'move_id': move_id,
            'name': name,
            'move_number': num,
            'category': cat,
            'source': 'vpw2',
            'anim_ids': sorted({a['anim_id'] for a in items
                                if a.get('anim_id') is not None}),
            'moveset_users': membership.get(p1_anim, []) if p1_anim is not None else [],
        }
        if pairs:
            a, b = pairs[0]
            fid_a, fid_r = a['file_id'].upper(), b['file_id'].upper()
            sa, sr = summ.get(fid_a), summ.get(fid_r)
            entry['coverage'] = 'full'
            entry['attacker'] = clip_ref(
                'vpw2', fid_a, a['anim_id'], sa, 'VPW2_ANIM_' + fid_a)
            entry['receiver'] = clip_ref(
                'vpw2', fid_r, b['anim_id'], sr, 'VPW2_ANIM_' + fid_r)
            entry['pairing'] = {
                'method': ('anim_index adjacency (P2 = P1 index + 1, same '
                           'category/move_number/move_name, labels (P1)/(P2))'),
                'verified': True,
            }
            if sa and sr:
                entry['ik'] = {'attacker': ik_side(sa),
                               'receiver': ik_side(sr)}
                entry['positioning'] = {
                    'keyframes': keyframes_for_pair('vpw2', sa, sr,
                                                    fid_a, fid_r, fk),
                    'timeline_note': ('Both clips start at t=0 (move action '
                                      'onset). FK poses are per-performer '
                                      'local (root at origin, facing +X); '
                                      'shared-frame placement uses '
                                      'rel_height_m + OM travel + the '
                                      'grapple setup offset (engine data).'),
                }
                entry['reaction'] = reaction_data(sr, sa)
            # toki1 damage window cross-check (game data vs detected timing).
            toki1 = b.get('toki1') or a.get('toki1')
            if toki1:
                entry['toki1'] = toki1
            counts['full'] += 1
            if len(pairs) > 1:
                entry['alternate_pairs'] = [
                    {'attacker': clip_ref('vpw2', x['file_id'].upper(),
                                          x['anim_id'],
                                          summ.get(x['file_id'].upper()),
                                          'VPW2_ANIM_' + x['file_id'].upper()),
                     'receiver': clip_ref('vpw2', y['file_id'].upper(),
                                          y['anim_id'],
                                          summ.get(y['file_id'].upper()),
                                          'VPW2_ANIM_' + y['file_id'].upper())}
                    for x, y in pairs[1:]]
        elif singles:
            role0, a0 = singles[0]
            fid_a = a0['file_id'].upper()
            sa = summ.get(fid_a)
            if role0 == 'P2':
                entry['coverage'] = 'partial'
                entry['gap_reason'] = ('receiver clip(s) only; no attacker '
                                       'clip in the bank')
                entry['attacker'] = None
                entry['receiver'] = clip_ref('vpw2', fid_a, a0['anim_id'], sa,
                                             'VPW2_ANIM_' + fid_a)
                entry['ik'] = {'attacker': None,
                               'receiver': ik_side(sa) if sa else None}
                entry['positioning'] = None
                entry['reaction'] = reaction_data(sa) if sa else None
            else:
                entry['coverage'] = 'partial'
                entry['gap_reason'] = ('attacker/single clip only; no '
                                       'dedicated receiver clip in the bank '
                                       '(generic system-range reaction -- '
                                       'see system-reactions/vpw2.json)')
                entry['attacker'] = clip_ref('vpw2', fid_a, a0['anim_id'], sa,
                                             'VPW2_ANIM_' + fid_a)
                entry['receiver'] = None
                if sa:
                    entry['ik'] = {'attacker': ik_side(sa), 'receiver': None}
                    entry['positioning'] = {
                        'keyframes': keyframes_for_pair('vpw2', sa, None,
                                                        fid_a, None, fk),
                        'timeline_note': ('Attacker only; receiver side is '
                                          'a generic system reaction, not '
                                          'paired here.'),
                    }
                entry['reaction'] = None
            if len(singles) > 1:
                entry['alternate_clips'] = [
                    clip_ref('vpw2', x['file_id'].upper(), x['anim_id'],
                             summ.get(x['file_id'].upper()),
                             'VPW2_ANIM_' + x['file_id'].upper())
                    for _, x in singles[1:]]
            counts['partial'] += 1
        else:
            entry['coverage'] = 'gap'
            entry['gap_reason'] = 'no clips in the bank for this move'
            entry['attacker'] = None
            entry['receiver'] = None
            entry['ik'] = None
            entry['positioning'] = None
            entry['reaction'] = None
            counts['gap'] += 1
        # Bannon registry (M1) usages for this move's clips.
        uses = []
        for a in items:
            uses.extend(reg_by_fid.get(a['file_id'].upper(), []))
        if uses:
            entry['bannon_registry_uses'] = uses
            entry['bannon_clip_status'] = (
                'registry names only (VPW2_ANIM_XXXX) -- no VPW2 clip JSONs '
                'converted into Bannon assets/moves/clips/ yet; the sibling '
                'converter is No Mercy-only so far')
        by_category.setdefault(cat, []).append(entry)
    # Moveset-universe counts (14,118 entries, with cross-wrestler dupes).
    ms_counts = {'full': 0, 'partial': 0, 'gap': 0}
    for ms in d['m1_files'].values():
        for mv in ms.get('moves', []):
            if not mv.get('linked'):
                ms_counts['gap'] += 1
            elif mv.get('recv_file_id'):
                ms_counts['full'] += 1
            else:
                ms_counts['partial'] += 1
    return by_category, counts, ms_counts, unlinked, membership


# ----------------------------------------------- system-reaction catalogs
def classify_system(om):
    y0, y1 = om['y_start_m'], om['y_end_m']
    ymin, ymax = om['y_min_m'], om['y_max_m']
    if y0 > 0.6 and y1 < 0.35 and (y0 - y1) > 0.4:
        return 'fall'
    if y0 < 0.35 and y1 > 0.6:
        return 'getup'
    if ymax < 0.35:
        return 'grounded'
    if ymin > 0.6:
        return 'standing'
    if ymax < 0.7 and ymin > 0.3:
        return 'crouch'
    return 'transitional'


def build_system_reactions(d):
    out = {}
    # No Mercy: labels from the FileTableDB.
    nm = []
    for fid, s in sorted(d['nm_summ'].items()):
        if s.get('kind') != 'system':
            continue
        nm.append({
            'file_id': '0x' + fid,
            'label': d['ftdb'].get(fid, '(system)'),
            'class': classify_system(s['om']),
            'y_start_m': s['om']['y_start_m'],
            'y_end_m': s['om']['y_end_m'],
            'y_min_m': s['om']['y_min_m'],
            'y_max_m': s['om']['y_max_m'],
            'max_down_speed_mps': s['om']['max_down_speed_mps'],
            'bounces': s['om']['bounces'],
            'nframes': s['nframes'],
            'duration_s': s['duration_s'],
            'clip_file': NM_CLIP_REF.format(fid=fid),
        })
    # VPW2: labels from move_anim_map.
    vlabels = {a['file_id'].upper(): a for a in d['vpw2_map']['animations']}
    vpw2 = []
    for fid, s in sorted(d['vpw2_summ'].items()):
        if s.get('kind') != 'system':
            continue
        a = vlabels.get(fid, {})
        vpw2.append({
            'file_id': '0x' + fid,
            'label': a.get('label', ''),
            'category': a.get('category'),
            'class': classify_system(s['om']),
            'y_start_m': s['om']['y_start_m'],
            'y_end_m': s['om']['y_end_m'],
            'y_min_m': s['om']['y_min_m'],
            'y_max_m': s['om']['y_max_m'],
            'max_down_speed_mps': s['om']['max_down_speed_mps'],
            'bounces': s['om']['bounces'],
            'nframes': s['nframes'],
            'duration_s': s['duration_s'],
            'clip_file': VPW2_CLIP_REF.format(fid=fid),
        })
    order = {'fall': 0, 'getup': 1, 'grounded': 2, 'standing': 3,
             'crouch': 4, 'transitional': 5}
    nm.sort(key=lambda e: (order[e['class']], e['file_id']))
    vpw2.sort(key=lambda e: (order[e['class']], e['file_id']))
    return nm, vpw2


# ---------------------------------------------- Bannon DataTable coverage
def norm_name(s):
    s = unicodedata.normalize('NFKD', s or '').encode('ascii', 'ignore').decode()
    return re.sub(r'[^a-z0-9]', '', s.lower())


def build_datatable(d, nm_by_cat, vpw2_by_cat, fid_to_move):
    # Registry join: library_move -> registry entries (no_mercy only).
    reg_by_library = {}
    for wslug, wd in d['registry']['wrestlers'].items():
        for msname, ms in wd.get('movesets', {}).items():
            if msname != 'no_mercy':
                continue
            for mv in ms['moves']:
                lm = mv.get('library_move')
                if lm:
                    reg_by_library.setdefault(lm, []).append({
                        'wrestler': wd.get('name', wslug),
                        'wrestler_slug': wslug,
                        'slot': mv.get('slot'),
                        'move': mv.get('move'),
                        'kind': mv.get('kind'),
                        'clip': mv.get('clip'),
                        'recv': mv.get('recv'),
                        'clip_status': mv.get('clip_status'),
                    })
    # NM move lookup by move_id, for coverage of a joined move.
    nm_move_by_id = {}
    for cat, moves in nm_by_cat.items():
        for m in moves:
            nm_move_by_id[m['move_id']] = m
    # Name-potential indexes (normalized exact match only, NOT coverage).
    nm_names = {}
    for cat, moves in nm_by_cat.items():
        for m in moves:
            nm_names.setdefault(norm_name(m['name']), []).append(m['move_id'])
    vpw2_names = {}
    for cat, moves in vpw2_by_cat.items():
        for m in moves:
            vpw2_names.setdefault(norm_name(m['name']), []).append(m['move_id'])

    def cover_library(lib, branch):
        move_lists = ['grapples', 'dives', 'submissions', 'strikes',
                      'ground', 'pins', 'taunts']
        entries = []
        counts = {'full': 0, 'partial': 0, 'gap': 0}
        for lst in move_lists:
            for mv in lib.get(lst, []):
                name = mv.get('name')
                e = {'name': name, 'list': lst, 'pos': mv.get('pos'),
                     'mode': mv.get('mode'), 'from': mv.get('from'),
                     'style': mv.get('style'), 'power': mv.get('power')}
                regs = reg_by_library.get(name, [])
                wired = [r for r in regs if r.get('clip')]
                if wired:
                    r = wired[0]
                    fid = d['sig'].get(r['clip'], '').upper()
                    nm_ids = fid_to_move.get(fid, []) if fid else []
                    e['match_method'] = 'registry'
                    e['registry'] = regs
                    e['bannon_clip'] = r['clip']
                    e['bannon_recv'] = r.get('recv')
                    e['aki_file_id'] = ('0x' + fid) if fid else None
                    e['aki_moves'] = nm_ids
                    cov = [nm_move_by_id[i]['coverage']
                           for i in nm_ids if i in nm_move_by_id]
                    if 'full' in cov:
                        e['coverage'] = 'full'
                    elif 'partial' in cov:
                        e['coverage'] = 'partial'
                        e['gap_reason'] = ('registry clip is wired but the '
                                           'AKI move has attacker data only')
                    else:
                        e['coverage'] = 'gap'
                        e['gap_reason'] = ('registry clip maps to an NM '
                                           'file_id with no move entry')
                    counts[e['coverage']] += 1
                elif regs:
                    e['coverage'] = 'gap'
                    e['match_method'] = 'registry-no-clip'
                    e['registry'] = regs
                    e['gap_reason'] = (regs[0].get('clip_status')
                                       or 'in registry, no clip wired')
                    counts['gap'] += 1
                else:
                    e['coverage'] = 'gap'
                    e['match_method'] = 'none'
                    e['gap_reason'] = ('no AKI wiring (not in '
                                       'moveset_sources.json registry)')
                    counts['gap'] += 1
                # Name-potential (unwired): exact normalized-name matches.
                nn = norm_name(name)
                pot = {}
                if nn in nm_names:
                    pot['no_mercy'] = nm_names[nn]
                if nn in vpw2_names:
                    pot['vpw2'] = vpw2_names[nn]
                if pot:
                    e['name_potential'] = pot
                    e['name_potential_note'] = (
                        'Normalized-name match only -- NOT wired coverage. '
                        'A human must confirm the AKI move is the same move '
                        'before it counts.')
                entries.append(e)
        return {'branch': branch, 'total': len(entries),
                'counts': counts, 'moves': entries}

    def cover_datatable(dt, branch):
        """DT_BannonMoves_2K.json: 181 rows = 175 moves + 6 positions.
        Joins: (a) the row's own AnimId -> NM file_id (M2's verified
        wiring, PR #127 adds 21 rows to main's 10); (b) the registry
        library_move join on DisplayName."""
        entries = []
        counts = {'full': 0, 'partial': 0, 'gap': 0}
        n_positions = 0
        for move_id, row in dt.items():
            name = row.get('DisplayName')
            e = {'move_id': move_id, 'name': name,
                 'move_class': row.get('MoveClass'),
                 'engine_kind': row.get('EngineKind'),
                 'position_group': row.get('PositionGroup'),
                 'power': row.get('Power')}
            if row.get('EngineKind') == 'Position':
                e['coverage'] = 'position'
                e['gap_reason'] = 'position entry, not a move (excluded from the 175)'
                n_positions += 1
                entries.append(e)
                continue
            anim_id = row.get('AnimId')
            fid = None
            if row.get('AnimFileId'):
                fid = row['AnimFileId'].replace('0x', '').upper()
            elif isinstance(anim_id, int) and anim_id >= 0:
                fid = format(anim_id + 0x3322, '04X')
            nm_ids = fid_to_move.get(fid, []) if fid else []
            regs = reg_by_library.get(name, [])
            wired = [r for r in regs if r.get('clip')]
            e['anim_id'] = anim_id
            e['anim_file_id'] = ('0x' + fid) if fid else None
            e['aki_menu_label'] = row.get('AkiMenuLabel')
            if nm_ids:
                e['match_method'] = 'datatable-animid'
                e['aki_moves'] = nm_ids
                cov = [nm_move_by_id[i]['coverage']
                       for i in nm_ids if i in nm_move_by_id]
                if 'full' in cov:
                    e['coverage'] = 'full'
                elif 'partial' in cov:
                    e['coverage'] = 'partial'
                    e['gap_reason'] = ('AnimId wired but the AKI move has '
                                       'attacker data only')
                else:
                    e['coverage'] = 'gap'
                    e['gap_reason'] = 'AnimId maps to an NM file with no move entry'
                counts[e['coverage']] += 1
            elif wired:
                r = wired[0]
                fid2 = d['sig'].get(r['clip'], '').upper()
                nm_ids2 = fid_to_move.get(fid2, []) if fid2 else []
                e['match_method'] = 'registry'
                e['registry'] = regs
                e['bannon_clip'] = r['clip']
                e['bannon_recv'] = r.get('recv')
                e['aki_moves'] = nm_ids2
                cov = [nm_move_by_id[i]['coverage']
                       for i in nm_ids2 if i in nm_move_by_id]
                if 'full' in cov:
                    e['coverage'] = 'full'
                elif 'partial' in cov:
                    e['coverage'] = 'partial'
                    e['gap_reason'] = ('registry clip is wired but the AKI '
                                       'move has attacker data only')
                else:
                    e['coverage'] = 'gap'
                    e['gap_reason'] = ('registry clip maps to an NM file_id '
                                       'with no move entry')
                counts[e['coverage']] += 1
            elif regs:
                e['coverage'] = 'gap'
                e['match_method'] = 'registry-no-clip'
                e['registry'] = regs
                e['gap_reason'] = (regs[0].get('clip_status')
                                   or 'in registry, no clip wired')
                counts['gap'] += 1
            else:
                e['coverage'] = 'gap'
                e['match_method'] = 'none'
                e['gap_reason'] = ('no AKI wiring (no AnimId, not in '
                                   'moveset_sources.json registry)')
                counts['gap'] += 1
            nn = norm_name(name)
            pot = {}
            if nn in nm_names:
                pot['no_mercy'] = nm_names[nn]
            if nn in vpw2_names:
                pot['vpw2'] = vpw2_names[nn]
            if pot:
                e['name_potential'] = pot
                e['name_potential_note'] = (
                    'Normalized-name match only -- NOT wired coverage. '
                    'A human must confirm the AKI move is the same move '
                    'before it counts.')
            entries.append(e)
        return {'branch': branch,
                'total_rows': len(entries),
                'total_moves': len(entries) - n_positions,
                'positions': n_positions,
                'counts': counts, 'moves': entries}

    return {
        'datatable_main': cover_datatable(d['dt_main'], 'main'),
        'datatable_pr127': cover_datatable(d['dt_pr127'],
                                           'muse/m2-datatable-anim (PR #127)'),
        'web-upgrade': cover_library(d['lib_webup'], 'muse/web-upgrade'),
        'main': cover_library(d['lib_main'], 'main'),
    }


# --------------------------------------- Mars's move-naming rule (18:23)
GAME_LABEL = {'no-mercy': 'No Mercy', 'vpw2': 'VPW2'}


def compute_display_names(d, nm_by_cat, vpw2_by_cat):
    """Assign display_name to every move entry (both games).

    `name` stays the original, unrenamed base name. `display_name` adds
    parentheticals only as needed for uniqueness:
      * " (No Mercy)" / " (VPW2)" when the normalized base name also
        exists in another source's move set (other AKI game, M2's 2K
        DataTable PR #127, or the Bannon move library);
      * ", <Category>" when the same base name appears in >1 category
        of the same game;
      * " #<number>" for VPW2 same-name moves in the same category
        with different move numbers.
    Returns (assign, stats): assign(game, base, category, number) for
    use on gaps/moveset entries, and collision stats for the report.
    """
    import collections
    nm_norms, vp_norms = set(), set()
    for moves in nm_by_cat.values():
        for m in moves:
            nm_norms.add(norm_name(m['name']))
    for moves in vpw2_by_cat.values():
        for m in moves:
            vp_norms.add(norm_name(m['name']))
    for ms in d['m1_files'].values():
        for mv in ms.get('moves', []):
            if mv.get('move_name'):
                vp_norms.add(norm_name(mv['move_name']))
    dt_norms = set()
    for dt in (d['dt_main'], d['dt_pr127']):
        for row in dt.values():
            dt_norms.add(norm_name(row.get('DisplayName')))
    lib_norms = set()
    for lib in (d['lib_webup'], d['lib_main']):
        for lst in ('grapples', 'dives', 'submissions', 'strikes',
                    'ground', 'pins', 'taunts', 'positions'):
            for mv in lib.get(lst, []):
                lib_norms.add(norm_name(mv.get('name')))
    other = {'no-mercy': vp_norms | dt_norms | lib_norms,
             'vpw2': nm_norms | dt_norms | lib_norms}
    within = collections.Counter()
    within_cat = collections.Counter()
    for game, by_cat in (('no-mercy', nm_by_cat), ('vpw2', vpw2_by_cat)):
        for moves in by_cat.values():
            for m in moves:
                nn = norm_name(m['name'])
                within[(game, nn)] += 1
                within_cat[(game, nn, m['category'])] += 1
    used = set()
    stats = {'cross_game': 0, 'within_game_category': 0,
             'vpw2_number': 0, 'bare': 0}

    def assign(game, base, category, number=None, extra_if_collision=None):
        nn = norm_name(base)
        parts = []
        if nn in other[game]:
            parts.append(GAME_LABEL[game])
            stats['cross_game'] += 1
        if within[(game, nn)] > 1:
            cat_part = category
            if within_cat[(game, nn, category)] > 1 and number is not None:
                cat_part = '%s #%s' % (category, number)
                stats['vpw2_number'] += 1
            parts.append(cat_part)
            stats['within_game_category'] += 1
        if not parts:
            stats['bare'] += 1
        disp = base if not parts else '%s (%s)' % (base, ', '.join(parts))
        if disp in used and extra_if_collision:
            parts2 = parts + [extra_if_collision]
            disp = '%s (%s)' % (base, ', '.join(parts2))
        if disp in used:
            i = 2
            while '%s (%d)' % (disp, i) in used:
                i += 1
            disp = '%s (%d)' % (disp, i)
        used.add(disp)
        return disp

    for game, by_cat in (('no-mercy', nm_by_cat), ('vpw2', vpw2_by_cat)):
        for moves in by_cat.values():
            for m in moves:
                m['display_name'] = assign(
                    game, m['name'], m['category'],
                    m.get('move_number'))
    # Global uniqueness assertion over the whole AKI output.
    all_disp = [m['display_name']
                for by_cat in (nm_by_cat, vpw2_by_cat)
                for moves in by_cat.values() for m in moves]
    assert len(all_disp) == len(set(all_disp)), 'display-name collision!'
    stats['total'] = len(all_disp)
    stats['cross_game_names_nm_vpw2'] = len(nm_norms & vp_norms)
    stats['cross_game_names_nm_2k'] = len(nm_norms & dt_norms)
    stats['cross_game_names_vpw2_2k'] = len(vp_norms & dt_norms)
    return assign, stats


# ------------------------------------------------------------------- main
def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(obj, f, indent=1)
        f.write('\n')


def main():
    d = load_inputs()
    print('inputs loaded', flush=True)
    nm_by_cat, nm_counts, nm_gaps, fid_to_move = build_nm(d)
    print('NM built:', nm_counts, 'categories:', len(nm_by_cat), flush=True)
    (vpw2_by_cat, vpw2_counts, vpw2_ms_counts, unlinked,
     membership) = build_vpw2(d)
    print('VPW2 built (unique moves):', vpw2_counts,
          'categories:', len(vpw2_by_cat), flush=True)
    print('VPW2 moveset universe (14,118 entries):', vpw2_ms_counts,
          'unlinked rows:', len(unlinked), flush=True)
    assign_display, naming_stats = compute_display_names(
        d, nm_by_cat, vpw2_by_cat)
    naming_stats = dict(naming_stats)  # snapshot: later assign() calls are extras
    print('display names assigned:', naming_stats, flush=True)
    # move_id / anim_id -> display_name lookup (for movesets + coverage).
    disp_by_move = {}
    disp_by_anim = {}
    for by_cat in (nm_by_cat, vpw2_by_cat):
        for moves in by_cat.values():
            for m in moves:
                disp_by_move[m['move_id']] = m['display_name']
                for a in m.get('anim_ids', []):
                    disp_by_anim['%s:%s' % (m['source'], a)] = m['display_name']
    nm_sys, vpw2_sys = build_system_reactions(d)
    print('system reactions: NM', len(nm_sys), 'VPW2', len(vpw2_sys),
          flush=True)
    datatable = build_datatable(d, nm_by_cat, vpw2_by_cat, fid_to_move)
    print('datatable_2k main:', datatable['datatable_main']['counts'],
          '| pr127:', datatable['datatable_pr127']['counts'], flush=True)
    print('datatable web-upgrade:', datatable['web-upgrade']['counts'],
          'main:', datatable['main']['counts'], flush=True)
    # Enrich datatable AKI references with display names.
    for section in datatable.values():
        for e in section['moves']:
            if e.get('aki_moves'):
                e['aki_moves'] = [
                    {'move_id': mid,
                     'display_name': disp_by_move.get(mid)}
                    for mid in e['aki_moves']]
            if e.get('name_potential'):
                e['name_potential'] = {
                    g: [{'move_id': mid,
                         'display_name': disp_by_move.get(mid)}
                        for mid in ids]
                    for g, ids in e['name_potential'].items()}

    # Write per-category files (disambiguate slug collisions).
    manifest = []
    for game, by_cat in (('no-mercy', nm_by_cat), ('vpw2', vpw2_by_cat)):
        used_slugs = {}
        for cat in sorted(by_cat):
            s = slug(cat)
            if s in used_slugs:
                s = '%s-%d' % (s, used_slugs[s] + 1)
            used_slugs[slug(cat)] = used_slugs.get(slug(cat), 0) + 1
            rel = '%s/by-category/%s.json' % (game, s)
            write_json(os.path.join(OUT, rel), {
                'game': game,
                'category': cat,
                'count': len(by_cat[cat]),
                'moves': by_cat[cat],
            })
            manifest.append({'path': 'assets/moves/ik/aki/' + rel,
                             'game': game, 'category': cat,
                             'moves': len(by_cat[cat])})
    # Display names for unlinked VPW2 moves (assigned ONCE -- these moves
    # appear in both movesets.json and gaps.json and must match).
    unlinked_disp = {}
    for u in unlinked:
        u['display_name'] = assign_display(
            'vpw2', u.get('move_name') or '(unnamed)',
            u.get('category') or '', extra_if_collision='unlinked')
        unlinked_disp[(u['wrestler_slug'], u['move_id'])] = u['display_name']
    # VPW2 moveset membership (IDs only -- IK data lives in by-category).
    movesets = {}
    for slug_name, ms in sorted(d['m1_files'].items()):
        moves = []
        for mv in ms.get('moves', []):
            mid = ('vpw2:%s' % mv['anim_id']
                   if mv.get('anim_id') is not None else None)
            if mid and mid in disp_by_anim:
                disp = disp_by_anim[mid]
            else:
                disp = unlinked_disp.get((slug_name, mv.get('move_id')))
            if disp is None and mv.get('move_name'):
                # Linked to a clip outside the move-anim groups (e.g. a
                # system anim): still needs a display name.
                disp = assign_display(
                    'vpw2', mv['move_name'], mv.get('category') or '',
                    extra_if_collision='unlinked')
            moves.append({
                'move_id': mid,
                'display_name': disp,
                'vpw2_move_id': mv.get('move_id'),
                'name': mv.get('move_name'),
                'category': mv.get('category'),
                'bannon_slot': mv.get('bannon_slot'),
                'linked': bool(mv.get('linked')),
                'has_recv': bool(mv.get('recv_file_id')),
                'file_id': mv.get('file_id'),
                'recv_file_id': mv.get('recv_file_id'),
            })
        movesets[slug_name] = {
            'name': ms.get('name'),
            'name_ja': ms.get('name_ja'),
            'wrestler_id4': ms.get('wrestler_id4'),
            'style': ms.get('style'),
            'counts': ms.get('counts'),
            'moves': moves,
        }
    write_json(os.path.join(OUT, 'vpw2/movesets.json'),
               {'_note': ('Per-wrestler VPW2 moveset membership (move IDs '
                          'only). IK data lives in vpw2/by-category/*.json, '
                          'joined on move_id. Source: M1 lane '
                          'assets/moves/vpw2/*.json.'),
                'wrestlers': movesets})
    # VPW2 gaps (unlinked moves; display names assigned above).
    import collections
    gap_groups = collections.Counter(
        (u['category'], u['move_name']) for u in unlinked)
    group_disp = {}
    for u in unlinked:
        group_disp.setdefault((u['category'], u['move_name']),
                              u['display_name'])
    write_json(os.path.join(OUT, 'vpw2/gaps.json'), {
        '_note': ('VPW2 moveset moves with no identifiable clip (M1 '
                  'unlinked). No IK data exists for these -- gap, not '
                  'partial.'),
        'total_unlinked_entries': len(unlinked),
        'distinct_category_name': len(gap_groups),
        'by_category_name': [
            {'category': c, 'move_name': n,
             'display_name': group_disp[(c, n)],
             'moveset_entries': k}
            for (c, n), k in sorted(gap_groups.items(),
                                    key=lambda kv: -kv[1])],
        'entries': unlinked,
    })
    # NM gaps.
    menu_noanim = []
    for f in d['nm_moves_menu']['files']:
        for e in f['entries']:
            if e.get('anim_id', -1) < 0:
                menu_noanim.append({
                    'menu_file': f['file_id'], 'label': f['label'],
                    'name': e.get('name'),
                    'display_name': assign_display(
                        'no-mercy', e.get('name') or '(unnamed)',
                        f.get('label') or '', extra_if_collision='unlinked'),
                    'reason': 'menu entry with no AnimID (no clip)',
                })
    write_json(os.path.join(OUT, 'no-mercy/gaps.json'), {
        '_note': ('No Mercy gaps. The base-move universe has almost no '
                  'true gaps: every base move has >=1 clip. The real NM '
                  'gaps are menu entries with no AnimID, plus the '
                  'M3-unassigned base moves (phase-only / P2-only), which '
                  'are PARTIAL here, not gaps, because phase/receiver '
                  'clip data exists.'),
        'base_moves_with_no_clips': nm_gaps,
        'menu_entries_with_no_anim': menu_noanim,
    })
    # System reactions.
    write_json(os.path.join(OUT, 'system-reactions/no-mercy.json'), {
        '_note': ('Generic receiver reactions, classified by pelvis-height '
                  'motion signature (not by label -- 1,307 of 1,353 NM '
                  'system clips are unlabeled). Use these as the receiver '
                  'side for single-performer / P1-only moves.'),
        'count': len(nm_sys), 'clips': nm_sys,
    })
    write_json(os.path.join(OUT, 'system-reactions/vpw2.json'), {
        '_note': ('Generic receiver reactions, classified by pelvis-height '
                  'motion signature.'),
        'count': len(vpw2_sys), 'clips': vpw2_sys,
    })
    # DataTable coverage.
    write_json(os.path.join(OUT, 'bannon-datatable-coverage.json'), datatable)
    # NM name-universe counts (2,900 distinct names; phases split names).
    name_roles = {}
    for x in d['nm_matkings']['moves']:
        nm = x.get('name', '')
        lab = x.get('source_label', '')
        role = ('P1' if re.search(r'\bP1\b', lab) else
                'P2' if re.search(r'\bP2\b', lab) else 'single')
        name_roles.setdefault(nm, set()).add(role)
    name_counts = {'full': 0, 'partial': 0, 'gap': 0}
    for nm, roles in name_roles.items():
        if 'P1' in roles and 'P2' in roles:
            name_counts['full'] += 1
        else:
            name_counts['partial'] += 1
    placeholder = sum(1 for nm in name_roles
                      if 'unused' in nm.lower() or 'no name' in nm.lower())
    # Index.
    index = {
        'lane': 'K1 AKI move study (No Mercy + VPW2)',
        'generated': '2026-11-19',
        'method': ('Per-clip IK/positioning/reaction derived from the AKI '
                   'animation banks with the sibling converter '
                   '(tools/aki/aki_to_bannon.py, muse/web-upgrade): '
                   'rotation-only FK, stance-delta hinges, OM-y pelvis '
                   'height. No hand-tooled values anywhere.'),
        'sources': {
            'no-mercy': ('WWF No Mercy (USA) (Rev-A) -- 5,787 clips, '
                         'W3c-corrected decode, game-exact file IDs '
                         '(verified: Rock Bottom 70f, Stunner 36f, ...). '
                         'Bank: western-heart teardown/wwf-no-mercy/'
                         'animations/ (push staging).'),
            'vpw2': ('Virtual Pro Wrestling 2 -- 6,291 clips, '
                     'western-heart muse/jp-sourcing, '
                     'teardown/virtual-pro-wrestling-2/animations/. '
                     'Stance clip 0x1A90 [Stance] Wrestling.'),
            'move_lists': ('NM base moves: M3 lane universe_assignments.json '
                           '(1,648). VPW2 movesets: M1 lane '
                           'assets/moves/vpw2/*.json (98 wrestlers, 14,118 '
                           'moves) + move_anim_map.json (6,291 anims).'),
            'bannon_refs': ('signature_manifest.json (46 clips) + '
                            'moveset_sources.json registry (muse/web-upgrade) '
                            'for No Mercy; M1 moveset_sources_vpw2.json '
                            'for VPW2 (registry names only).'),
        },
        'coverage': {
            'no_mercy_base_moves': dict(
                {'total': sum(nm_counts.values())}, **nm_counts),
            'no_mercy_name_universe': dict(
                {'total': len(name_roles),
                 'placeholder_names_excluded_elsewhere': placeholder},
                **name_counts),
            'no_mercy_menu_entries': {
                'total': d['nm_moves_menu']['total_entries'],
                'with_anim': d['nm_moves_menu']['total_entries'] - len(menu_noanim),
                'gap_no_anim': len(menu_noanim),
            },
            'vpw2_unique_moves': dict(
                {'total': sum(vpw2_counts.values())}, **vpw2_counts),
            'vpw2_moveset_entries': dict(
                {'total': sum(vpw2_ms_counts.values())}, **vpw2_ms_counts),
            'bannon_datatable_2k_main': dict(
                {'total_rows': datatable['datatable_main']['total_rows'],
                 'total_moves': datatable['datatable_main']['total_moves'],
                 'positions': datatable['datatable_main']['positions']},
                **datatable['datatable_main']['counts']),
            'bannon_datatable_2k_pr127': dict(
                {'total_rows': datatable['datatable_pr127']['total_rows'],
                 'total_moves': datatable['datatable_pr127']['total_moves'],
                 'positions': datatable['datatable_pr127']['positions']},
                **datatable['datatable_pr127']['counts']),
            'bannon_datatable_web_upgrade': dict(
                {'total': datatable['web-upgrade']['total']},
                **datatable['web-upgrade']['counts']),
            'bannon_datatable_main': dict(
                {'total': datatable['main']['total']},
                **datatable['main']['counts']),
        },
        'naming': dict(
            naming_stats,
            rule=('Mars 2026-11-19: pulled moves keep their original names; '
                  'display_name adds "(No Mercy)"/"(VPW2)" where the same '
                  'base name exists in another source set (other AKI game, '
                  'M2 2K DataTable PR #127, Bannon library), ", <Category>" '
                  'for same-name moves in different categories of one game, '
                  '" #<number>" for VPW2 same-name moves in one category '
                  'with different move numbers. Names unique to one source '
                  'stay bare. No two display names are the same.')),
        'files': manifest,
        'caveats': [
            'OM-x/z are reported in raw 10-bit units; their meter scale was never recovered (the sibling converter drops them in v1). Horizontal travel is comparable within a game, not across games, and not in meters.',
            'FK poses are per-performer local (root at origin, facing +X). The two sides of a pair are NOT in a shared world frame: the start offset comes from the grapple setup (engine data), and the receiver faces the attacker (opposite facing), which the bank does not encode. rel_height_m (pelvis-height difference) IS frame-independent and safe to use directly.',
            'Handedness (left/right) is UNVERIFIED: no label in either bank says left/right (converter G5). The mapping is identity by construction.',
            'All timings assume 60 fps (N64 display rate).',
            'Pivot/MV channels are not used: their geometric role was never recovered from the ROM player code (converter module docstring). IK here is the rotation (PR) channels + OM.',
            'AKI move clips are trimmed to the action: the receiver is already in motion at frame 0-3. The grapple setup is a separate system clip.',
            'VPW2 Bannon clip names (VPW2_ANIM_XXXX) are M1 registry names only -- no VPW2 clip JSONs have been converted into Bannon assets/moves/clips/ yet.',
        ],
    }
    write_json(os.path.join(OUT, 'index.json'), index)
    print('WROTE', len(manifest), 'category files + supporting files to', OUT)
    print('NM name universe:', name_counts, 'distinct names:', len(name_roles),
          'placeholder:', placeholder)


if __name__ == '__main__':
    main()
