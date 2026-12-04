#!/usr/bin/env python3
"""Lane (d3) module builder: extend BANNON_AUDIO_2K26.js with a new wave's clips.

Usage: build_module.py <prev.js> <new-manifest.json> <version> <out.js>
       --desc "v5 (lane d3, wave 1): 8 more commentary ..."

- Rebuilds the comm/vo/chant_bed/chant_pop/hit_heavy arrays from
  (existing entries + new manifest rows), 4 entries per line.
- Appends THEMES entries (wem id from the manifest row).
- If new bell clips arrive: bell becomes an array pool + playBell picks
  (tolerant `[].concat` form, works for string or array).
- If new pop clips arrive: pop_huge becomes an array pool + playPop picks.
- Updates the header comment + the loaded() log line counts.
Aborts if any expected anchor is missing (never silently produces a
half-updated module).
"""
import json
import re
import sys

A = "A + '"


def entries_of(text, key):
    """Return the ordered clip filenames (e.g. comm_1.ogg) in array `key`."""
    m = re.search(rf"{re.escape(key)}:\s*\[(.*?)\],", text, re.S)
    assert m, f'array {key} not found'
    return re.findall(r"A \+ '([^']+)'", m.group(1))


def rebuild_array(text, key, files):
    """Replace array `key` with `files`, 4 entries per line, aligned like v4."""
    m = re.search(rf"({re.escape(key)}:\s*\[)(.*?)(\],)", text, re.S)
    assert m, f'array {key} not found for rebuild'
    lines = []
    for i in range(0, len(files), 4):
        chunk = files[i:i + 4]
        lines.append('           ' + ', '.join(f"A + '{f}'" for f in chunk) + ',')
    # strip trailing comma on the last line
    lines[-1] = lines[-1].rstrip(',')
    body = '\n'.join(lines)
    return text[:m.start(2)] + '\n' + body + text[m.end(2):]


def main():
    prev_path, manifest_path, version, out_path = sys.argv[1:5]
    desc = ''
    i = 5
    while i < len(sys.argv):
        if sys.argv[i] == '--desc':
            desc = sys.argv[i + 1]
            i += 2
        else:
            i += 1
    text = open(prev_path).read()
    rows = json.load(open(manifest_path))
    assert rows, 'empty manifest'
    by_role = {}
    for r in rows:
        by_role.setdefault(r['role'], []).append(r)

    # --- array roles ---
    for role, key in (('comm', 'comm'), ('vo', 'vo'), ('chant_bed', 'chant_bed'),
                      ('chant_pop', 'chant_pop'), ('hit', 'hit_heavy')):
        new = by_role.get(role, [])
        if not new:
            continue
        existing = entries_of(text, key)
        files = existing + [r['clip'] + '.ogg' for r in new]
        assert len(set(files)) == len(files), f'duplicate in {key}: {files}'
        text = rebuild_array(text, key, files)
        print(f'{key}: {len(existing)} -> {len(files)}')

    # --- bell: string -> pool if variants arrive ---
    new_bells = by_role.get('bell', [])
    if new_bells:
        m = re.search(r"bell: A \+ 'bell_1\.ogg'", text)
        if m:
            bells = ['bell_1.ogg'] + [r['clip'] + '.ogg' for r in new_bells]
            text = text.replace("bell: A + 'bell_1.ogg'",
                                'bell: [' + ', '.join(f"A + '{b}'" for b in bells) + ']')
        else:
            m2 = re.search(r"bell: \[(.*?)\]", text, re.S)
            assert m2, 'bell neither string nor array'
            bells = re.findall(r"A \+ '([^']+)'", m2.group(1)) + [r['clip'] + '.ogg' for r in new_bells]
            text = text[:m2.start()] + 'bell: [' + ', '.join(f"A + '{b}'" for b in bells) + ']' + text[m2.end():]
        # playBell: pick from the pool (tolerant form)
        old_pb = ("    if (!bellPool) bellPool = makePool([CLIPS.bell], 1);\n"
                  "    if (playOne(bellPool, CLIPS.bell, 0.9, 1)){ state.played.bell++; return true; }")
        new_pb = ("    var bells = [].concat(CLIPS.bell);\n"
                  "    if (!bellPool) bellPool = makePool(bells, 1);\n"
                  "    if (playOne(bellPool, pick(bells), 0.9, 1)){ state.played.bell++; return true; }")
        assert old_pb in text, 'playBell body not found (already converted?)'
        text = text.replace(old_pb, new_pb)
        print(f'bell: pool of {len(bells)} ({", ".join(bells)})')

    # --- pop_huge: string -> pool if new pops arrive ---
    new_pops = by_role.get('pop', [])
    if new_pops:
        m = re.search(r"pop_huge:  A \+ 'pop_4\.ogg'", text)
        if m:
            pops = ['pop_4.ogg'] + [r['clip'] + '.ogg' for r in new_pops]
            text = text.replace("pop_huge:  A + 'pop_4.ogg'",
                                'pop_huge: [' + ', '.join(f"A + '{p}'" for p in pops) + ']')
        else:
            m2 = re.search(r"pop_huge: \[(.*?)\]", text, re.S)
            assert m2, 'pop_huge neither string nor array'
            pops = re.findall(r"A \+ '([^']+)'", m2.group(1)) + [r['clip'] + '.ogg' for r in new_pops]
            text = text[:m2.start()] + 'pop_huge: [' + ', '.join(f"A + '{p}'" for p in pops) + ']' + text[m2.end():]
        old_pp = "    if (intensity >= 0.9 && CLIPS.pop_huge) url = CLIPS.pop_huge; // v2: huge pop tier"
        new_pp = "    if (intensity >= 0.9 && CLIPS.pop_huge) url = pick([].concat(CLIPS.pop_huge)); // v2/v6: huge pop tier (pool)"
        assert old_pp in text, 'playPop huge line not found (already converted?)'
        text = text.replace(old_pp, new_pp)
        print(f'pop_huge: pool of {len(pops)} ({", ".join(pops)})')

    # --- themes ---
    new_themes = by_role.get('theme', [])
    if new_themes:
        tstart = text.index('var THEMES = [')
        tend = text.index('\n  ];', tstart)
        ins = []
        for r in new_themes:
            n = int(r['clip'].split('_')[-1])
            ins.append(f"    {{ id: '2k26_theme_{n:02d}', name: '2K26 Entrance Theme {n:02d} (wem {r['wem_id']})', "
                       f"url: A + '{r['clip']}.ogg', artist: 'WWE 2K26', assign: [] }},")
        text = text[:tend] + '\n' + '\n'.join(ins) + text[tend:]
        print(f'themes: +{len(new_themes)}')

    # --- header comment: add the version line just before the
    # "Everything is lazy/guarded" paragraph (stable anchor across versions) ---
    assert desc, '--desc required'
    anchor = '   Everything is lazy/guarded:'
    ai = text.index(anchor)
    text = text[:ai] + f'   {desc}\n' + text[ai:]

    # --- loaded() log line: recompute counts from the final module ---
    def count(key):
        return len(entries_of(text, key))
    n_hits = count('hit_light') + count('hit_med') + count('hit_heavy')
    bm = re.search(r"bell: \[(.*?)\]", text, re.S)
    bell_n = len(re.findall(r"A \+ 'bell_\d+\.ogg'", bm.group(1))) if bm else 1
    n_themes = len(re.findall(r"2k26_theme_\d+", text))
    log_new = (f"log('loaded ({version}: 3 beds, 3 pops + huge, {n_hits} hits, "
               f"{count('chant_bed')} chant beds, {count('chant_pop')} chant pops, "
               f"{count('comm')} comm, {count('vo')} VO, "
               f"{'bell' if bell_n == 1 else str(bell_n) + ' bells'}; {n_themes} 2K26 themes)');")
    text, n = re.subn(r"log\('loaded \(v\d+: [^']*'\)\;", log_new, text)
    assert n == 1, f'loaded log line not replaced (n={n})'

    open(out_path, 'w').write(text)
    print(f'wrote {out_path}: {len(text)} B, {text.count(chr(10))} lines')
    print(f'counts: comm={count("comm")} themes={n_themes} vo={count("vo")} '
          f'hits={n_hits} bells={bell_n}')


if __name__ == '__main__':
    main()
