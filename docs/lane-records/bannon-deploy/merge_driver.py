#!/usr/bin/env python3
"""Deploy-branch merge driver (Git Data API route — no git CLI).

Merges the 24 landed PR branches into deploy content:
  - HTML x2: sequential diff3 (base ancestor), auto-resolve pure-addition conflicts
  - JSON x8: recursive 3-way dict merge
  - Text x5: diff3
  - exertion_truth.cjs: superset check / combine
Writes merged outputs to merge/out/ + a conflict log.
"""
import json, os, re, subprocess, sys

WORK = os.path.expanduser('~/workspace/bannon-deploy')
HTML_ORDER = ['153','171','150','151','152','155','156','158','157','159',
              '160','161','162','163','170','177','178','181','182']
LOG = []

def log(msg):
    LOG.append(msg)
    print(msg)

# ---------- diff3 helpers ----------
def diff3_merge(mine_path, ancestor_path, theirs_path, out_path):
    """Run diff3 -m; return (exit_code, conflict_count)."""
    r = subprocess.run(['diff3', '-m', '-L', 'mine', '-L', 'ancestor', '-L', 'theirs',
                        mine_path, ancestor_path, theirs_path],
                       capture_output=True)
    open(out_path, 'wb').write(r.stdout)
    nconf = r.stdout.count(b'<<<<<<< mine')
    return r.returncode, nconf

CONFLICT_START = re.compile(rb'^<<<<<<< (\S+)\n', re.MULTILINE)

def parse_conflict_blocks(data):
    """Parse diff3 -m conflict blocks generically (any start label, optional
    ||||||| section). Returns list of (start, end, mine, anc, theirs) byte spans.
    Handles nested markers by matching the OUTERMOST blocks: a block starts at
    '<<<<<<<' and ends at the matching '>>>>>>>' at the same nesting level."""
    blocks = []
    lines = data.split(b'\n')
    i = 0
    n = len(lines)
    while i < n:
        if lines[i].startswith(b'<<<<<<< '):
            start_line = i
            depth = 1
            j = i + 1
            sep = None  # index of ======= at depth 1
            anc_sep = None  # index of ||||||| at depth 1
            while j < n:
                if lines[j].startswith(b'<<<<<<< '):
                    depth += 1
                elif lines[j].startswith(b'>>>>>>>'):
                    depth -= 1
                    if depth == 0:
                        break
                elif depth == 1 and lines[j].startswith(b'|||||||') and anc_sep is None:
                    anc_sep = j
                elif depth == 1 and lines[j] == b'=======' and sep is None:
                    sep = j
                j += 1
            if depth != 0 or sep is None:
                # malformed / unterminated — treat as unresolvable
                blocks.append((start_line, n, None, None, None))
                break
            if anc_sep is not None and anc_sep < sep:
                mine = b'\n'.join(lines[start_line + 1:anc_sep])
                anc = b'\n'.join(lines[anc_sep + 1:sep])
            else:
                mine = b'\n'.join(lines[start_line + 1:sep])
                anc = b''
            theirs = b'\n'.join(lines[sep + 1:j])
            blocks.append((start_line, j, mine, anc, theirs))
            i = j + 1
        else:
            i += 1
    return blocks, lines

def common_affix_resolve(mine, theirs):
    """Test-2 pattern: both sides share a common prefix and suffix, differing
    only in the middle (e.g. same changed anchor line + different added blocks).
    Returns merged bytes or None."""
    mlines = mine.split(b'\n')
    tlines = theirs.split(b'\n')
    # common prefix
    p = 0
    while p < min(len(mlines), len(tlines)) and mlines[p] == tlines[p]:
        p += 1
    # common suffix (not overlapping the prefix)
    s = 0
    while (s < min(len(mlines) - p, len(tlines) - p)
           and mlines[len(mlines) - 1 - s] == tlines[len(tlines) - 1 - s]):
        s += 1
    if p == 0 and s == 0:
        return None
    mid_m = mlines[p:len(mlines) - s] if s else mlines[p:]
    mid_t = tlines[p:len(tlines) - s] if s else tlines[p:]
    # dedupe: if one middle is contained in the other, take the longer
    if mid_m == mid_t:
        return mine
    merged = mlines[:p] + mid_m + mid_t + (mlines[len(mlines) - s:] if s else [])
    return b'\n'.join(merged)

def resolve_conflicts2(path, context):
    """Improved resolver. Returns (auto_count, manual_list). Manual conflicts
    are left in place; caller must STOP (no cascading)."""
    data = open(path, 'rb').read()
    blocks, lines = parse_conflict_blocks(data)
    if not blocks:
        return 0, []
    # rebuild the file, resolving from LAST block to FIRST (offsets stay valid)
    auto = 0
    manual = []
    out_lines = list(lines)
    for (start, end, mine, anc, theirs) in reversed(blocks):
        if mine is None:
            manual.append((b'<malformed>', b'', b''))
            continue
        resolved = None
        if mine == theirs:
            resolved = mine  # identical change on both sides: one copy
        elif mine.strip() == b'':
            resolved = theirs  # mine empty: take theirs
        elif theirs.strip() == b'':
            resolved = mine  # theirs empty: take mine
        elif anc is not None and anc.strip() == b'':
            # pure addition on both sides: keep both (dedupe identical lines)
            if mine.strip() == theirs.strip():
                resolved = mine
            else:
                resolved = mine + b'\n' + theirs
        else:
            resolved = common_affix_resolve(mine, theirs)
        if resolved is not None:
            auto += 1
            new_block = resolved.split(b'\n')
            out_lines[start:end + 1] = new_block
        else:
            manual.append((mine[:200], anc[:200] if anc else b'', theirs[:200]))
    open(path, 'wb').write(b'\n'.join(out_lines))
    return auto, manual

def resolve_conflicts(path, context):
    """Back-compat wrapper (old regex resolver, kept for text merges)."""
    data = open(path, 'rb').read()
    auto = 0
    manual = []
    def repl(m):
        nonlocal auto
        mine, anc, theirs = m.group(1), m.group(2), m.group(3)
        if anc.strip() == b'':
            auto += 1
            parts = []
            if mine.strip() != b'':
                parts.append(mine)
            if theirs.strip() != b'':
                parts.append(theirs)
            return b'\n'.join(parts) + (b'\n' if parts else b'')
        manual.append((mine[:200], anc[:200], theirs[:200]))
        return m.group(0)
    new = CONFLICT_RE.sub(repl, data)
    open(path, 'wb').write(new)
    return auto, manual

# ---------- JSON 3-way merge ----------
MISSING = object()
def json_merge3(base, a, b, path='$', conflicts=None):
    if conflicts is None:
        conflicts = []
    if a == b:
        return a
    if a == base:
        return b
    if b == base:
        return a
    if isinstance(base, dict) and isinstance(a, dict) and isinstance(b, dict):
        out = {}
        for k in list(base.keys()) + [k for k in a if k not in base] + [k for k in b if k not in base and k not in a]:
            bv = base.get(k, MISSING); av = a.get(k, MISSING); bv2 = b.get(k, MISSING)
            if av is MISSING and bv2 is MISSING:
                continue  # deleted by both
            if av is MISSING:
                # a deleted it; b kept/changed it -> keep b's (deletion vs change: keep)
                if bv2 != bv:
                    conflicts.append(f'{path}.{k}: A deleted, B changed -> kept B')
                out[k] = bv2
            elif bv2 is MISSING:
                if av != bv:
                    conflicts.append(f'{path}.{k}: B deleted, A changed -> kept A')
                out[k] = av
            else:
                out[k] = json_merge3(bv, av, bv2, f'{path}.{k}', conflicts)
        return out
    if isinstance(base, list) and isinstance(a, list) and isinstance(b, list):
        # Lists of named dicts merge BY KEY (name/id/clip), not by serialization:
        # a modified entry must replace the base entry, not duplicate it.
        def keyfield(items):
            for f in ('name', 'id', 'clip'):
                if items and all(isinstance(x, dict) and f in x for x in items):
                    return f
            return None
        kf = keyfield(base) or keyfield(a) or keyfield(b)
        if kf and all(isinstance(x, dict) for x in base + a + b):
            bmap = {x[kf]: x for x in base}
            amap = {x[kf]: x for x in a}
            bmap2 = {x[kf]: x for x in b}
            order = [x[kf] for x in base] + [k for k in amap if k not in bmap] + [k for k in bmap2 if k not in bmap and k not in amap]
            out = []
            for k in order:
                bv = bmap.get(k, MISSING); av = amap.get(k, MISSING); bv2 = bmap2.get(k, MISSING)
                if av is MISSING and bv2 is MISSING:
                    continue
                if av is MISSING:
                    out.append(bv2)
                elif bv2 is MISSING:
                    out.append(av)
                elif bv is MISSING:
                    out.append(av if av == bv2 else json_merge3({}, av, bv2, f'{path}.{k}', conflicts))
                else:
                    out.append(json_merge3(bv, av, bv2, f'{path}.{k}', conflicts))
            return out
        # plain lists: union preserving order (base order, then a-only, then b-only)
        def key(x):
            return json.dumps(x, sort_keys=True)
        seen = {key(x) for x in base}
        out = list(base)
        for x in a:
            if key(x) not in seen:
                seen.add(key(x)); out.append(x)
        for x in b:
            if key(x) not in seen:
                seen.add(key(x)); out.append(x)
        return out
    conflicts.append(f'{path}: scalar conflict A={json.dumps(a)[:80]} B={json.dumps(b)[:80]} -> took B')
    return b

def merge_json_file(relpath, pra, prb):
    safe = relpath.replace('/', '__')
    base = json.load(open(f'{WORK}/merge/json/base__{safe}'))
    a = json.load(open(f'{WORK}/merge/json/{pra}__{safe}'))
    b = json.load(open(f'{WORK}/merge/json/{prb}__{safe}'))
    conflicts = []
    out = json_merge3(base, a, b, conflicts=conflicts)
    os.makedirs(f'{WORK}/merge/out/json', exist_ok=True)
    with open(f'{WORK}/merge/out/json/{safe}', 'w') as f:
        json.dump(out, f, indent=2, sort_keys=True)
        f.write('\n')
    log(f'JSON {relpath}: base keys={len(base) if isinstance(base, dict) else len(base)}, '
        f'A({pra})={len(a) if isinstance(a, dict) else len(a)}, B({prb})={len(b) if isinstance(b, dict) else len(b)}, '
        f'merged={len(out) if isinstance(out, dict) else len(out)}, conflicts={len(conflicts)}')
    for c in conflicts[:10]:
        log(f'  CONFLICT: {c}')
    return out

def merge_text_file(relpath, prs):
    safe = relpath.replace('/', '__')
    cur = f'{WORK}/merge/text/base__{safe}'
    out_path = f'{WORK}/merge/out/text/{safe}'
    os.makedirs(f'{WORK}/merge/out/text', exist_ok=True)
    import shutil
    shutil.copy(cur, out_path)
    for pr in prs:
        theirs = f'{WORK}/merge/text/{pr}__{safe}'
        tmp = out_path + '.tmp'
        rc, nconf = diff3_merge(out_path, f'{WORK}/merge/text/base__{safe}', theirs, tmp)
        os.replace(tmp, out_path)
        auto, manual = resolve_conflicts(out_path, relpath)
        log(f'TEXT {relpath} +PR#{pr}: diff3 rc={rc} conflicts={nconf} auto={auto} manual={len(manual)}')
        for m in manual:
            log(f'  MANUAL NEEDED {relpath} PR#{pr}: mine={m[0][:120]!r} anc={m[1][:120]!r} theirs={m[2][:120]!r}')
    return out_path

def merge_html(fname, resume_from=None):
    base = f'{WORK}/merge/html/base/{fname}'
    out_path = f'{WORK}/merge/out/{fname}'
    ckpt_dir = f'{WORK}/merge/checkpoints/{fname}'
    os.makedirs(f'{WORK}/merge/out', exist_ok=True)
    os.makedirs(ckpt_dir, exist_ok=True)
    import shutil
    if resume_from:
        # resume from the checkpoint saved after the previous PR
        prev = HTML_ORDER[HTML_ORDER.index(resume_from) - 1]
        shutil.copy(f'{ckpt_dir}/after-{prev}', out_path)
        start_idx = HTML_ORDER.index(resume_from)
        log(f'HTML {fname}: RESUMING from PR#{resume_from} (checkpoint after-{prev})')
    else:
        shutil.copy(base, out_path)
        start_idx = 0
    for pr in HTML_ORDER[start_idx:]:
        theirs = f'{WORK}/merge/html/{pr}/{fname}'
        tmp = out_path + '.tmp'
        rc, _ = diff3_merge(out_path, base, theirs, tmp)
        os.replace(tmp, out_path)
        # count ALL conflict markers (any label)
        nconf = open(out_path, 'rb').read().count(b'<<<<<<<')
        auto, manual = resolve_conflicts2(out_path, f'{fname} PR#{pr}')
        remaining = open(out_path, 'rb').read().count(b'<<<<<<<')
        log(f'HTML {fname} +PR#{pr}: diff3 rc={rc} conflicts={nconf} auto={auto} manual={len(manual)} remaining={remaining}')
        for m in manual:
            log(f'  MANUAL {fname} PR#{pr}: mine={m[0][:150]!r}')
            log(f'           anc={m[1][:150]!r}')
            log(f'           theirs={m[2][:150]!r}')
        if manual:
            log(f'HTML {fname}: STOPPED at PR#{pr} — resolve by hand, then resume. Checkpoint after previous PR kept.')
            return out_path, [(pr, m) for m in manual]
        shutil.copy(out_path, f'{ckpt_dir}/after-{pr}')
    data = open(out_path, 'rb').read()
    remaining = data.count(b'<<<<<<<')
    log(f'HTML {fname}: FINAL size={len(data)}B, remaining conflict markers={remaining}')
    return out_path, []

if __name__ == '__main__':
    stage = sys.argv[1] if len(sys.argv) > 1 else 'all'
    if stage in ('all', 'json'):
        for rel, (a, b) in {
            'assets/moves/bannon_move_library.json': ('155','156'),
            'assets/moves/clips_available.json': ('155','156'),
            'assets/moves/combat_clip_map.json': ('155','156'),
            'assets/moves/fbx_move_map.json': ('155','156'),
            'assets/moves/move_clip_map.json': ('155','156'),
            'roster.json': ('150','157'),
            'src/data/roster.json': ('150','157'),
            'src/data/model_sources.json': ('150','157'),
        }.items():
            merge_json_file(rel, a, b)
    if stage in ('all', 'text'):
        for rel, prs in {
            'src/data/model_sources.ts': ['155','157'],
            'tools/mocap/auto_map_moves.cjs': ['155','156'],
            'tools/mocap/map_combat_moves.cjs': ['155','156'],
            'tools/models/gen_model_wiring.py': ['150','157'],
            'tools/models/patch_roster.py': ['150','157'],
        }.items():
            merge_text_file(rel, prs)
    if stage in ('all', 'html'):
        resume = sys.argv[2] if len(sys.argv) > 2 else None
        merge_html('BANNON_v150.html', resume)
        merge_html('BANNON_v150.src.html', resume)
    open(f'{WORK}/merge/merge-log.txt', 'a').write('\n'.join(LOG) + '\n')
    print('DRIVER DONE stage=', stage)
