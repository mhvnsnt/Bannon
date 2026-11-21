#!/usr/bin/env python3
"""Build scale_table.json + SCALE_TABLE.md from measured 2K26 GLB data.

Sources:
  - crown_heights.json / measurements_characters.json (this workdir): GLB AABBs
    + per-mesh M_Head crown heights, measured by measure_glb.py from the
    mcd2glb-converted GLBs (units already metres: converter does cm * 0.01).
  - Billed heights: verified 2026-11-20 from Wikipedia / WWE.com / Cagematch
    (see SOURCES notes in the output). Never guessed.
"""
import json, re

WORK = '/home/hatch/workspace/bannon-2k26-everything/scale/'
crown = json.load(open(WORK + 'crown_heights.json'))
roster_meta = json.load(open('/home/hatch/workspace/bannon-2k26-models/payload/assets/models/2k26/roster-meta.json'))

# Billed heights (m) — verified 2026-11-20. (ft'in" shown for readability.)
BILLED = {
    # wrestlers
    'alexa_bliss_2019':      (1.55, "5'1\"", 'Wikipedia / SI / WWE billed'),
    'bianca_belair_2019':    (1.70, "5'7\"", 'Wikipedia / WWE billed'),
    'cm_punk':               (1.88, "6'2\"", 'Wikipedia / WWE billed'),
    'cody_rhodes':           (1.88, "6'2\"", 'Wikipedia (current billed); older sources list 6\'1"'),
    'iyo_sky':               (1.55, "5'1\"", 'WWE billed 5\'1"; Cagematch 156 cm'),
    'jey_uso_2019':          (1.88, "6'2\"", 'Wikipedia billed'),
    'liv_morgan_2019':       (1.60, "5'3\"", 'WWE billed; Cagematch 165 cm real'),
    'nia_jax_2019':          (1.83, "6'0\"", 'Wikipedia / WWE billed'),
    'rhea_ripley_2019':      (1.70, "5'7\"", 'WWE billed 5\'7" (real height disputed ~5\'9")'),
    'roman_reigns':          (1.91, "6'3\"", 'Wikipedia / WWE billed'),
    # announcers / staff
    'booker_t_announcer':    (1.91, "6'3\"", 'Wikipedia / TPWW billed'),
    'corey_graves':          (1.85, "6'1\"", 'Cagematch 185 cm'),
    'michael_cole':          (1.75, "5'9\"", 'Cagematch 175 cm'),
    'mike_rome':             (1.85, "6'1\"", 'WWE.com 6\'1"; Wikipedia billed 6\'4" — conflict, WWE.com used'),
    'wade_barrett_announcer':(2.01, "6'7\"", 'Wikipedia / WWE billed'),
    'ring_bell_staff_2017':  (1.80, "5'11\"", 'STANDARD — no billed height published; generic official standard'),
    # referees: only Charles Robinson has a published billed height
    'referee_charles_robinson': (1.68, "5'6\"", 'Wikipedia billed'),
}
REF_STANDARD = (1.80, "5'11\"", 'STANDARD — no billed height published; generic WWE referee standard (chosen, not measured)')

# shared-rig reference crown: mean M_Head ymax across all GLBs that have one
crowns = [v['head_ymax'] for atts in crown.values() for v in atts.values() if v['head_ymax']]
REF_CROWN = round(sum(crowns) / len(crowns), 3)  # 1.959

def key_of(slug):
    ov = roster_meta.get(slug, {})
    if ov.get('key'):
        return ov['key']
    name = ov.get('name') or slug.replace('_', ' ')
    return re.sub(r'[^A-Z0-9]+', '_', name.upper()).strip('_')

rows = []
for slug in sorted(crown):
    atts = crown[slug]
    # default attire: prefer default_attire/base/announcer_attire, else first
    pref = [a for a in ('default_attire', 'base', 'announcer_attire') if a in atts]
    att = pref[0] if pref else sorted(atts)[0]
    v = atts[att]
    billed, ft, src = BILLED.get(slug, REF_STANDARD if ('referee' in slug) else (None, None, None))
    if billed is None:
        billed, ft, src = REF_STANDARD
    head = v['head_ymax']
    crown_ref = head if head else REF_CROWN
    crown_note = 'measured M_Head ymax' if head else 'ATTIRE-ONLY GLB (no baseModel in pull — no M_Head/M_Body meshes); shared-rig mean crown %.3f m used' % REF_CROWN
    rows.append({
        'slug': slug, 'key': key_of(slug), 'attire': att,
        'glb_total_height_m': v['total_ymax'] - v['total_ymin'],
        'glb_total_ymax_m': v['total_ymax'],
        'crown_m': round(crown_ref, 3),
        'crown_measured': bool(head),
        'crown_note': crown_note,
        'billed_height_m': billed, 'billed_ft': ft, 'billed_source': src,
        'scale_factor': round(billed / crown_ref, 4),
    })

table = {
    '_doc': '2K26 SCALE TABLE — measured from real WWE 2K26 GLBs (mcd2glb conversions, units metres) + verified billed heights. Generated 2026-11-20 by gen_scale_table.py. See docs/2K26-SCALE.md.',
    'method': {
        'glb_units': 'metres (mcd2glb converts MCD cm * 0.01; verified against the ring: mat 5.959 m = 19.55 ft vs real 20 ft ring)',
        'crown': 'M_Head mesh ymax (skull top, excludes hair) where present; else shared-rig mean crown %.3f m' % REF_CROWN,
        'scale_factor': 'billed_height_m / crown_m — uniform scale applied to the whole GLB so the crown lands at billed height',
        'shared_rig': 'ALL 2K26 characters share ONE rig at ONE scale (J_Hips y=1.087 m identical for Cody Rhodes, Alexa Bliss, Roman Reigns to 7 decimals; bone translations identical). The game scales each character at runtime by their height stat — the GLB files carry NO per-character height. That is why every GLB measures ~1.96-2.02 m regardless of billed height.',
        'bone_span_bug': 'The Bannon engine estimates GLB height from bone world positions x 1.18. For 2K26 GLBs the skeleton is authored in a rotated frame (head joint world y=0.40, toe stubs y=2.15 — skinning is still exact because the inverse bind matrices use the same frame), so the bone span is 2.151 m and the engine estimates 2.54 m vs the true mesh height 1.98 m. Ratio 1.28 < the 1.35 mismatch threshold, so the engine believes the bones: every 2K26 fighter renders ~22% SHORT without the scale brick post-correction. Verified in Python from node transforms; re-verify in THREE in the proof harness.',
    },
    'ring_2k26_m': {
        'mat_size': 5.959, 'mat_top_y': 1.067, 'mat_thickness': 0.202,
        'apron_length': 5.774, 'apron_height': 1.092,
        'post_center': 2.943, 'post_section': 0.246, 'post_top_y': 2.465,
        'post_top_above_mat': 1.398,
        'turnbuckle_outer': 2.903, 'turnbuckle_inner': 2.490,
        'rope_length': 4.992, 'rope_diameter': 0.032,
        'rope_heights_above_mat': [0.46, 0.91, 1.37],
        'rope_heights_note': 'DERIVED, not measured from GLB (rope GLB carries no placement): real WWE 18"/36"/54" (0.46/0.91/1.37 m) above canvas, 18" spacing, cross-checked against measured post top (1.398 m above mat) and the 8 ft top-rope-from-floor figure (2.44 m floor - 1.067 mat = 1.37 m).',
        'barricade_height': 1.10, 'floor_mattress': [12.10, 16.78],
        'source': '2K26 arena GLBs (ring_mat/apron01/corner_post/led_corner_post/turnbuckle/rope __bakedfile01), AABB + bone positions',
    },
    'crowd_2k26_m': {
        'arena_chair': {'w': 0.492, 'h': 0.883, 'd': 0.527, 'seat_pan_y': 0.45},
        'stadium_chair': {'w': 0.521, 'h': 0.617, 'd': 0.536},
        'seated_crown_target': 1.35,
        'seated_crown_note': 'seat pan ~0.45 m + adult sitting height ~0.90 m (seat to crown)',
        'bannon_crowd_current_seated_crown': 1.25,
        'bannon_crowd_note': 'BANNON_CROWD_2K fan: hip at seat+0.42*s, head centre hip+0.72*s, head r 0.11*s -> crown seat+1.25*s, s in 0.92-1.08, mean 1.25 m',
        'crowd_scale_factor': 1.08,
    },
    'referee': {
        'procedural_ref_current_m': 1.665,
        'procedural_ref_note': 'BANNON_REF procedural build: head sphere r 0.115 at y 1.55 -> crown 1.665 m',
        'generic_standard_m': 1.80,
        'procedural_ref_scale': round(1.80 / 1.665, 4),
    },
    'bannon_current_vs_2k': {
        'ring_deck': {'bannon': '7.0 x 5.0 m, deck height 0.85', '2k26': '5.96 x 5.96 m, deck height 1.067'},
        'ring_posts': {'bannon': '±3.35 / ±2.35, height 2.20', '2k26': '±2.94 square, top 1.40 above mat'},
        'ropes': {'bannon': '0.65 / 1.11 / 1.57 above deck', '2k26': '0.46 / 0.91 / 1.37 above mat (derived)'},
        'fighter_default_target': {'bannon': '1.78 m for everyone', '2k26': 'per-character billed height'},
        'referee': {'bannon': '1.665 m procedural', '2k26': '1.80 m standard (Charles Robinson 1.68 m)'},
        'crowd_seated': {'bannon': '1.25 m mean', '2k26': '1.35 m target'},
    },
    'characters': rows,
}
json.dump(table, open(WORK + 'scale_table.json', 'w'), indent=1)
print('wrote scale_table.json:', len(rows), 'characters; REF_CROWN =', REF_CROWN)
for r in rows:
    print(f"{r['key']:32s} crown={r['crown_m']:.3f}{'M' if r['crown_measured'] else '*'} billed={r['billed_height_m']:.2f} ({r['billed_ft']}) scale={r['scale_factor']:.4f}")
