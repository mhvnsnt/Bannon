#!/usr/bin/env python3
"""Build the VPW2 <-> KoC2 move-by-move side-by-side for the 47 shared wrestlers.

Inputs (all pre-decoded sources):
  VPW2: w2-jp-re/work/decoded_movesets.json (W2 ROM-verified bitstream decode,
        98 wrestlers, 14,118 moves) + work/vpw2-006c-slotmap.json (TRUE roster
        by slot from the ROM's own file 0x006C — the decoded file's attached
        names are wrong for slots 11+, so we re-label by slot).
  KoC2: work/koc2-rosterdb.json (kactusken rosterdb.py --json output:
        155 wrestlers, 285 move slots each, resolved to English names).

Outputs:
  side-by-side.json  machine-readable per-wrestler comparison
  side-by-side.md    human-readable per-wrestler comparison
"""
import json
import re
from collections import Counter
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent

SHARED47 = ['Jun Akiyama', 'Mike Barton', 'Masahiro Chono', 'Riki Choshu',
            'El Samurai', 'Tatsumi Fujinami', 'Masakatsu Funaki', 'Gedo',
            'Jado', 'The Gladiator', 'Great Muta', 'Hiroshi Hase',
            'Shinya Hashimoto', 'Hiro Saito', 'Hiroyoshi Tenzan',
            'Daisuke Ikeda', 'Jun Izumida', 'Masahito Kakihara',
            'Koji Kanemoto', 'Kendo Kashin', 'Toshiaki Kawada',
            'Kenta Kobashi', 'Satoshi Kojima', 'Shiro Koshinaka',
            'Jushin Thunder Liger', 'Mitsuharu Misawa', 'Keiji Mutoh',
            'Yuji Nagata', 'Manabu Nakanishi', 'Scott Norton',
            'Yoshinari Ogawa', 'Takao Omori', 'Shinjiro Otani',
            'Kensuke Sasaki', 'Kentaro Shiga', 'Minoru Suzuki',
            'Masato Tanaka', 'Minoru Tanaka', 'Yoshiki Takahashi',
            'Akira Taue', 'Tatsuhito Takaiwa', 'Yoshihiro Takayama',
            'Taiyo Kea', 'Genichiro Tenryu', 'Kiyoshi Tamura',
            'Kazuo Yamazaki', 'Tadao Yasuda']

# VPW2 ring names that differ from the canonical list (006C names, upper case)
VPW2_ALIASES = {'TAIYO KEA': 'MAUNAKEA MOSSMAN'}
# KoC2 rosterdb en_western names that differ from the canonical list
KOC2_ALIASES = {'Taiyo Kea': 'Kea Taiyo', 'Tatsuhito Takaiwa': 'Ryuji Takaiwa'}
# No KoC2 moveset: Pancrase roster was cut late (kactusken HIDDEN_CONTENT.md)
KOC2_NO_MOVESET = {'Masakatsu Funaki', 'Minoru Suzuki', 'Yoshiki Takahashi'}


def norm(s):
    return re.sub(r'[^a-z0-9]+', '', (s or '').lower())


# Move-name aliases across the two translations (same move, different wording).
# Applied AFTER plain normalization; keys/values are normalized forms.
MOVE_ALIASES = {
    'stepovertoeholdfacelock': 'stf',
    'stepovertoehold': 'stf',
    'german': 'germansuplex',  # KoC2 shorthand for German Suplex
}

# Generic modifiers stripped for FAMILY matching only (tier 2). These never
# distinguish one move from another in either game's naming; the distinctive
# core (e.g. germansuplex, tigersuplex) is what must match.
FAMILY_MODIFIERS = {
    'hold', 'pin', 'whip', 'attempt', 'suicida', '85', 'jumping', 'diving',
    'running', 'flying', 'release', 'spinning', 'springboard', 'corkscrew',
    'top', 'rope', 'apron', 'corner', 'avalanche', 'deadlift', 'final',
    'unorthodox', 'machinegun', 'onearm', '2nd', '1st', '3rd', 'brace',
    'ball', 'to', 'the', 'a', 'an', 'and', 'of',
}

# VPW2 entries that are slot labels / system entries / unlabeled, not real moves.
VPW2_DROP_RE = re.compile(
    r'\+|\bGrapple\b|\bReversal to\b|\b(Strong|Weak) (Strike|Attack)\b',
    re.IGNORECASE)

# KoC2 moveset entries that are game-system actions, not named wrestling moves.
KOC2_SYSTEM = {'donothing', 'cover', 'getup', 'guard', 'tieup',
               'stalemate', 'breakclutch'}


def canon_move(n):
    n = norm(n)
    return MOVE_ALIASES.get(n, n)


def family_core(name):
    """Token set of a move name after stripping generic modifiers."""
    toks = [t for t in re.split(r'[^a-z0-9]+', (name or '').lower()) if t]
    # 'double team' is a tag context marker, not a move distinction
    toks = ['team' if t == 'double' and i + 1 < len(toks)
            and toks[i + 1] == 'team' else t
            for i, t in enumerate(toks)]
    toks = [t for t in toks if t not in FAMILY_MODIFIERS]
    # drop the second 'team' from 'double team' -> 'team team'
    out = []
    for t in toks:
        if t == 'team' and out and out[-1] == 'team':
            continue
        out.append(t)
    return frozenset(out)


def clean_vpw2_name(n):
    """Return the cleaned VPW2 move name, or None if it's junk/system."""
    if not n:
        return None
    if re.fullmatch(r'\d+', n):
        return None
    if n.endswith(' attempt'):
        n = n[:-len(' attempt')]
    if VPW2_DROP_RE.search(n):
        return None
    return n


def load_vpw2():
    dec = json.load(open('/home/hatch/workspace/bannon-verify-and-complete/lanes/w2-jp-re/work/decoded_movesets.json'))
    slotmap = json.load(open(HERE / 'vpw2-006c-slotmap.json'))
    by_slot = {w['slot']: w for w in dec['wrestlers']}
    out = {}
    for slot_str, true_name in slotmap.items():
        slot = int(slot_str)
        w = by_slot[slot]
        named = {}
        unnamed = 0
        unnamed_real = 0
        dropped = 0
        for m in w['moves']:
            if m.get('move_name'):
                clean = clean_vpw2_name(m['move_name'])
                if clean is None:
                    dropped += 1
                    continue
                key = canon_move(clean)
                named.setdefault(key, {'name': clean,
                                       'categories': set()})
                if m.get('category'):
                    named[key]['categories'].add(m['category'])
            elif m.get('anim_id') is not None:
                # Real assigned move, but no name in any label source
                # (menu items 55/68 only, 14 distinct anims across all 98).
                unnamed_real += 1
            else:
                unnamed += 1
        specials = sorted({clean_vpw2_name(m['move_name'])
                           for m in w['moves']
                           if m.get('move_name') and m.get('category')
                           and 'Special' in m['category']
                           and clean_vpw2_name(m['move_name'])})
        # Drop pure-taunt entries (every category is a Taunt category).
        taunts = 0
        for key in [k for k, v in named.items()
                    if v['categories'] and all('Taunt' in c
                                               for c in v['categories'])]:
            del named[key]
            taunts += 1
        out[true_name] = {
            'slot': slot,
            'style': w.get('style'),
            'moves_total': len(w['moves']),
            'moves_named_distinct': len(named),
            'moves_unnamed': unnamed,
            'moves_unnamed_real': unnamed_real,
            'moves_dropped_system': dropped,
            'moves_dropped_taunts': taunts,
            'moves': {k: {'name': v['name'],
                          'categories': sorted(v['categories'])}
                      for k, v in sorted(named.items())},
            'special_grapple_moves': specials,
        }
    return out


def load_koc2():
    d = json.load(open(HERE / 'koc2-rosterdb.json'))
    moves = {m['id']: m['en'] for m in d['lists']['moves']}
    slots = {s['slot']: s for s in d['lists']['move_slots']}
    by_western = {}
    for w in d['wrestlers']:
        by_western[w['name']['en_western']] = w
    out = {}
    NON_MOVE_SLOTS = {'Taunt', 'Post-Match Taunt', 'Intros'}
    for name, w in by_western.items():
        v0 = w['variants'][0]
        resolved = {}
        taunts = 0
        system = 0
        for i, mid in enumerate(v0['moveset']):
            mname = moves.get(mid)
            if not mname:
                continue
            slot = slots.get(i, {})
            if slot.get('category_label') in NON_MOVE_SLOTS:
                taunts += 1
                continue
            if norm(mname) in KOC2_SYSTEM:
                system += 1
                continue
            key = canon_move(mname)
            resolved.setdefault(key, {'name': mname,
                                      'categories': set()})
            if slot.get('category_label'):
                resolved[key]['categories'].add(slot['category_label'])
        specials = {}
        for s in v0.get('specials', []):
            specials[s['kind']] = s.get('move_en')
        base = v0['moveset']
        variants_differ = sum(1 for v in w['variants'][1:]
                              if v['moveset'] != base)
        out[name] = {
            'id': w['id'],
            'promotion': w['promotion']['en'],
            'variant_count': w['variant_count'],
            'variants_with_different_moveset': variants_differ,
            'moves_slots': len(v0['moveset']),
            'moves_distinct': len(resolved),
            'taunt_intro_slots': taunts,
            'system_slots': system,
            'moves': {k: {'name': v['name'],
                          'categories': sorted(v['categories'])}
                      for k, v in sorted(resolved.items())},
            'finisher': specials.get('finisher'),
            'signatures': [specials.get(f'signature{i}') for i in (1, 2, 3, 4)],
        }
    return out


def main():
    vpw2 = load_vpw2()
    koc2 = load_koc2()
    print(f'VPW2 wrestlers: {len(vpw2)} | KoC2 wrestlers: {len(koc2)}')

    wrestlers = []
    unmatched_v = []
    unmatched_k = []
    for name in SHARED47:
        vname = VPW2_ALIASES.get(name.upper(), name.upper())
        kname = KOC2_ALIASES.get(name, name)
        v = vpw2.get(vname)
        k = None if name in KOC2_NO_MOVESET else koc2.get(kname)
        if v is None:
            unmatched_v.append(name)
        if k is None and name not in KOC2_NO_MOVESET:
            unmatched_k.append(name)
        entry = {'name': name, 'vpw2_name': vname if v else None,
                 'koc2_name': kname if k else None}
        if v:
            entry['vpw2'] = {
                'slot': v['slot'], 'style': v['style'],
                'moves_total': v['moves_total'],
                'moves_named_distinct': v['moves_named_distinct'],
                'moves_unnamed': v['moves_unnamed'],
                'moves_unnamed_real': v['moves_unnamed_real'],
                'moves_dropped_system': v['moves_dropped_system'],
                'moves_dropped_taunts': v['moves_dropped_taunts'],
                'special_grapple_moves': v['special_grapple_moves'],
                'moves': v['moves'],
            }
        if k:
            entry['koc2'] = {
                'id': k['id'], 'promotion': k['promotion'],
                'variant_count': k['variant_count'],
                'variants_with_different_moveset':
                    k['variants_with_different_moveset'],
                'moves_slots': k['moves_slots'],
                'moves_distinct': k['moves_distinct'],
                'taunt_intro_slots': k['taunt_intro_slots'],
                'system_slots': k['system_slots'],
                'finisher': k['finisher'],
                'signatures': k['signatures'],
                'moves': k['moves'],
            }
        elif name in KOC2_NO_MOVESET:
            entry['koc2'] = None
            entry['koc2_note'] = ('No KoC2 moveset: Pancrase roster was cut '
                                  'late in development (name survives only '
                                  'as a staff entry + Edit parts).')
        if v and k:
            vk = set(v['moves'])
            kk = set(k['moves'])
            exact = vk & kk
            # Tier 2 — family: same distinctive core after stripping generic
            # modifiers (e.g. VPW2 'German Suplex' vs KoC2 'German Suplex Hold').
            v_rest = {x for x in vk - exact if family_core(v['moves'][x]['name'])}
            k_rest = {x for x in kk - exact if family_core(k['moves'][x]['name'])}
            k_by_core = {}
            for x in k_rest:
                k_by_core.setdefault(family_core(k['moves'][x]['name']), []).append(x)
            family_pairs = []
            used_k = set()
            for x in sorted(v_rest):
                core = family_core(v['moves'][x]['name'])
                cands = [y for y in k_by_core.get(core, []) if y not in used_k]
                if cands:
                    y = cands[0]
                    used_k.add(y)
                    family_pairs.append((x, y))
            fam_v = {x for x, _ in family_pairs}
            fam_k = {y for _, y in family_pairs}
            shared_all = len(exact) + len(family_pairs)
            entry['comparison'] = {
                'shared_exact_count': len(exact),
                'shared_family_count': len(family_pairs),
                'shared_total_count': shared_all,
                'vpw2_only_count': len(vk - exact - fam_v),
                'koc2_only_count': len(kk - exact - fam_k),
                'shared_pct_of_vpw2': round(100 * shared_all / len(vk), 1) if vk else 0,
                'shared_pct_of_koc2': round(100 * shared_all / len(kk), 1) if kk else 0,
                'shared_exact': [v['moves'][s]['name'] for s in sorted(exact)],
                'shared_family': [[v['moves'][x]['name'], k['moves'][y]['name']]
                                  for x, y in family_pairs],
                'vpw2_only': [v['moves'][s]['name']
                              for s in sorted(vk - exact - fam_v)],
                'koc2_only': [k['moves'][s]['name']
                              for s in sorted(kk - exact - fam_k)],
            }
        wrestlers.append(entry)

    print('unmatched VPW2:', unmatched_v)
    print('unmatched KoC2:', unmatched_k)
    compared = [w for w in wrestlers if 'comparison' in w]
    tot_exact = sum(w['comparison']['shared_exact_count'] for w in compared)
    tot_family = sum(w['comparison']['shared_family_count'] for w in compared)
    tot_v = sum(w['comparison']['vpw2_only_count'] for w in compared)
    tot_k = sum(w['comparison']['koc2_only_count'] for w in compared)
    summary = {
        'wrestlers_compared': len(compared),
        'wrestlers_without_koc2_moveset':
            [w['name'] for w in wrestlers if w.get('koc2') is None],
        'total_shared_exact': tot_exact,
        'total_shared_family': tot_family,
        'total_shared': tot_exact + tot_family,
        'total_vpw2_only_move_instances': tot_v,
        'total_koc2_only_move_instances': tot_k,
        'avg_shared_per_wrestler': round((tot_exact + tot_family) / len(compared), 1) if compared else 0,
    }
    doc = {
        'meta': {
            'title': 'VPW2 <-> KoC2 move-by-move side-by-side (47 shared wrestlers)',
            'built': '2026-11-20',
            'sources': {
                'vpw2': 'W2 decoded_movesets.json (ROM-verified bitstream decode) '
                        're-labeled by slot from the ROM file 0x006C true roster',
                'koc2': 'kactusken rosterdb.py --json (MIT) run against the '
                        'Lane-E KoC2 extraction; variant 0 (default) movesets',
            },
            'matching': 'Two tiers. EXACT: normalized names equal (lowercase, '
                        'punctuation stripped, small alias table: STF variants, '
                        'KoC2 "German" = German Suplex). FAMILY: same distinctive '
                        'core after stripping generic modifiers (hold/pin/whip, '
                        'jumping/diving/running, top-rope/apron/corner, etc.) — '
                        'e.g. VPW2 "German Suplex" vs KoC2 "German Suplex Hold". '
                        'Variant-level differences (Fujiwara Armbar vs Armbar, '
                        'Tiger Suplex vs Suplex) are NOT matched.',
            'notes': [
                'VPW2 moves with no name in the decode: 3,546 total = 3,353 '
                'EMPTY slots (mod_value 0, no animation — unassigned, not '
                'missing names) + 193 REAL moves with animations but no name '
                'in any label source (14 distinct anims, menu items 55/68 '
                'only — strike/counter slots between Counter Kick Special / '
                'Strong Striking and Sitting Strike / Ducking Strike; 93 of '
                'the 193 belong to the 47). Counted as moves_unnamed and '
                'moves_unnamed_real respectively. VPW2 slot-label/system '
                'entries (pure numbers, "Front Special Grapple", "+Dir" '
                'combos) are dropped and counted as moves_dropped_system; '
                'pure-taunt moves are dropped and counted as '
                'moves_dropped_taunts.',
                'KoC2 taunt/intro slots are excluded from matching (counted '
                'as taunt_intro_slots), as are system actions (Do Nothing, '
                'Cover, Get Up, Guard, Tie-Up, Stalemate, Break Clutch — '
                'counted as system_slots).',
                'KoC2 variant movesets often differ from variant 0; only '
                'variant 0 is compared (variants_with_different_moveset '
                'counts the rest).',
                'Funaki, Minoru Suzuki, Yoshiki Takahashi have no KoC2 '
                'moveset: the Pancrase roster was cut late (kactusken '
                'HIDDEN_CONTENT.md).',
            ],
        },
        'summary': summary,
        'wrestlers': wrestlers,
    }
    with open(ROOT / 'side-by-side.json', 'w') as f:
        json.dump(doc, f, indent=1, ensure_ascii=False)
    print('wrote side-by-side.json')
    print('summary:', json.dumps(summary, indent=1))
    return doc


if __name__ == '__main__':
    main()
