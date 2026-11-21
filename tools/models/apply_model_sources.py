#!/usr/bin/env python3
"""Apply Theory's rigged-default edit to src/data/model_sources.json.

Theory lane (2026-11-19). Reads the rigged GLB's measured height from the
file itself (accessor min/max) so the JSON never carries a guessed number.
Run from the repo root after rig_theory.py + gltfpack produce the rigged GLB.

  python3 apply_model_sources.py <repo_root>

Changes (Theory only):
  * model_sources[]: APPEND the rigged build (the file's own _how_to_add_a_model
    rule says append; Pantera's rigged build sits after its source for the same
    chronological reason).
  * default_model: the rigged GLB.
  * attires.ring1: the rigged GLB, label 'Attire 1' (AWA_POP pattern).
  * bio: update ONLY the stale NOTE (all-static -> Attire 1 rigged default).
    PROPOSAL prefix + description untouched.
The other three statics stay as model_sources (back-of-line, display-only).
DUMP FORMAT: the file is json.dumps(indent=2, ensure_ascii=False) with NO
trailing newline and NO sort_keys (verified by byte round-trip) — this script
reproduces that exactly so the diff is only Theory's lines.
"""
import json
import struct
import sys


def glb_height(path):
    with open(path, 'rb') as f:
        magic, ver, ln = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, 'not a GLB'
        clen, ctype = struct.unpack('<II', f.read(8))
        j = json.loads(f.read(clen))
    # first mesh, POSITION accessor min/max (Y is up in glTF)
    prim = j['meshes'][0]['primitives'][0]
    acc = j['accessors'][prim['attributes']['POSITION']]
    return acc['max'][1] - acc['min'][1]


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else '.'
    rigged = root + '/assets/characters/theory/theory_attire01_rigged.glb'
    h = glb_height(rigged)
    print('rigged GLB measured height: %.4f m' % h)
    path = root + '/src/data/model_sources.json'
    data = json.load(open(path, encoding='utf-8'))
    chars = data['characters']
    c = [x for x in chars if x.get('key') == 'THEORY'][0]
    assert c['default_model'] is None, 'Theory already has a default: %s' % c['default_model']
    target = c['target_height_m']
    entry = {
        'game': 'western-heart',
        'glb': 'assets/characters/theory/theory_attire01_rigged.glb',
        'attire': 'Attire 1 (rigged)',
        'rig': '22-joint Mixamo-style (Blender rigid-part rig)',
        'rigged': True,
        'measured_height_m': round(h, 4),
        'scale': round(target / h, 3),
        'status': 'rigged',
    }
    # append at the end (the file's _how_to_add_a_model rule)
    c['model_sources'].append(entry)
    c['default_model'] = entry['glb']
    c['attires'] = {'ring1': {'glb': entry['glb'], 'label': 'Attire 1'}}
    old_note = ('NOTE: all four imported attires are unrigged statics — she '
                'fights as the procedural body until one is auto-rigged.')
    new_note = ('NOTE: Attire 1 is now CPU-rigged (22-joint Mixamo-style '
                'rigid-part rig, Blender) and is her default; the other three '
                'attires remain unrigged statics (display only).')
    assert old_note in c['bio'], 'bio NOTE text changed upstream — refusing to guess'
    c['bio'] = c['bio'].replace(old_note, new_note)
    json.dump(data, open(path, 'w', encoding='utf-8'), indent=2,
              ensure_ascii=False)  # byte-format match: no sort, no trailing \n
    print('wrote %s (Theory: default=%s)' % (path, entry['glb']))


if __name__ == '__main__':
    main()
