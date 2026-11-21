"""FK extraction for fourth-pass primaries (imports fk_extract's pipeline).
Solo taunts get attacker-only output (no receiver clip exists)."""
import json, os, sys
sys.path.insert(0, '.')
import fk_extract as F

WORK = F.WORK
PAC = F.PAC
prim = json.load(open(os.path.join(WORK, 'primaries_fourth.json')))
m5 = json.load(open(os.path.join(WORK, 'motion_match_v5.json')))
lookup = m5['path_lookup']
inv = json.load(open(os.path.join(WORK, 'clip_inventory.json')))
inv_by_key = {(r['category'], r['hexid'], int(r['variant']), int(r['role'])): r for r in inv}

for mid, p in sorted(prim.items()):
    if not p['primary']:
        continue
    cat, hx = p['primary'].split('/')
    var = str(p['primary_variant'])
    rec = {'move_id': mid, 'motion': p['primary'], 'motion_name': p['primary_name'],
           'variant': var, 'solo': bool(p.get('solo')), 'performers': {}}
    roles = ((0, 'attacker'),) if p.get('solo') else ((0, 'attacker'), (1, 'receiver'))
    for role, label in roles:
        fname = f"{var.zfill(4)}{str(role).zfill(4)}.yanm"
        rel = lookup.get(f"{cat}|{hx}|{fname}")
        if not rel:
            rec['performers'][label] = {'error': f'no path for {fname}'}
            continue
        full = os.path.join(PAC, rel)
        fk = F.fk_clip(full)
        m = F.clip_metrics(fk, role)
        row = inv_by_key.get((cat, hx, int(var), role))
        events = None
        if row:
            events = F.parse_event_bins(os.path.dirname(row['param_path']), fk['frames'])
        rec['performers'][label] = {
            'yanm_file': fname, 'path': rel, 'take': row['take'] if row else None,
            'param_dir': os.path.dirname(row['param_path']) if row else None,
            'event_tables': events, **m}
    a = rec['performers'].get('attacker', {})
    r = rec['performers'].get('receiver', {})
    if 'frames' in a and 'frames' in r:
        equal = a['frames'] == r['frames']
        shared_events = {}
        for fn in ('0006.bin', '0007.bin', '0008.bin'):
            ea = (a.get('event_tables') or {}).get(fn)
            eb = (r.get('event_tables') or {}).get(fn)
            if ea and eb and ea.get('u16_pairs') is not None and eb.get('u16_pairs') is not None:
                fa = {x[0]: x[1] for x in ea['u16_pairs']}
                fb = {x[0]: x[1] for x in eb['u16_pairs']}
                common = sorted(set(fa) & set(fb))
                if common:
                    shared_events[fn] = [{'frame': f, 'attacker_code': fa[f],
                                          'receiver_code': fb[f]} for f in common]
        facing = []
        for frac in (0.0, 0.25, 0.5, 0.75, 1.0):
            fa_i = int(round(frac * (a['frames'] - 1)))
            fr_i = int(round(frac * (r['frames'] - 1)))
            ya = a['_facing_yaw_series'][fa_i]
            yr = r['_facing_yaw_series'][fr_i]
            d = (ya - yr + 180.0) % 360.0 - 180.0
            facing.append({'fraction': frac, 'attacker_frame': fa_i,
                           'receiver_frame': fr_i,
                           'attacker_yaw_deg': round(float(ya), 1),
                           'receiver_yaw_deg': round(float(yr), 1),
                           'facing_difference_deg': round(float(d), 1)})
        rec['pair'] = {'attacker_frames': a['frames'], 'receiver_frames': r['frames'],
                       'frame_count_diff': a['frames'] - r['frames'],
                       'sync_note': ('equal-length clips; frame-aligned by index '
                                     '(assumed -- no shared event marker decoded).'
                                     if equal else
                                     'attacker and receiver clips are not equal-length; '
                                     'sync offset unknown (no shared event marker decoded).'),
                       'shared_event_frames': shared_events,
                       'facing_at_fractions': facing}
    for label in ('attacker', 'receiver'):
        if label in rec['performers']:
            rec['performers'][label].pop('_facing_yaw_series', None)
    json.dump(rec, open(os.path.join(WORK, 'fk', f'{mid}.json'), 'w'), indent=1)
    print(mid, '->', a.get('frames'), '/', r.get('frames'), 'frames',
          '| incl max A/R:',
          a.get('spine_inclination_deg', {}).get('max'),
          r.get('spine_inclination_deg', {}).get('max'),
          '| flip A/R:', a.get('root_frame_flip'), r.get('root_frame_flip'),
          '| amb A/R:', a.get('root_frame_ambiguous'), r.get('root_frame_ambiguous'))
