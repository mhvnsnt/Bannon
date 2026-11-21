#!/usr/bin/env python3
"""make_variant_sheets.py — compose side-by-side base-vs-variant frame sheets.

Variants lane, 2026-11-19 (Mars's standing rule: every report carries visual
proof — frames, not just data diffs). Reads the variant_chokeslam_gate.cjs
screenshots from a run dir, pairs each variant frame with the base frame
taken at the same trigger moment, and writes labeled side-by-side sheets to
a durable output dir (NOT /tmp — /tmp gets wiped).

Pairing rule: the gate shoots each drive at PHASE-KEYED moments — when the
clip log shows the drive's clip reaching ph 0.15 (_1) and ph 0.45 (_2) —
plus an HP-KEYED aftermath (the victim's hp drop at the release — the
landing). The clip STOPS at ph ~0.50 by engine design (_releaseSlam fires at
ph>=0.5 and resets grapplePos to 'STANDARD', which has no .mocap), so
there is no ph-0.75 mocap frame; the release + landing IS the late
phase. A base frame and a variant frame with the same suffix were taken
at the same moment of their own move's playback, so the pair shows the
same moment of two different animations. (Under the swiftshader crawl a
fixed wall-clock delay lands on the same game frame, so the gate keys the
shots to the clip phase / hp drop instead.) The SIDE-BY-SIDE is
the eye proof that the moves look different; the numeric proof is the
gate's V2 clip-diff probe.

Usage:
  python3 tools/harness/make_variant_sheets.py <run_dir> <out_dir>
  run_dir: dist/playtest/variant_chokeslam_<ts>/ (gate output)
  out_dir: durable dir for the sheets + frame copies + manifest
           (e.g. ~/workspace/bannon-variants-frames/<ts>/)
"""
import json
import os
import shutil
import sys

from PIL import Image, ImageDraw

VARIANTS = [
    (2, 'snap', 'SNAP'),
    (3, 'delayed', 'DELAYED'),
    (4, 'mirror', 'MIRROR'),
    (5, 'sitout', 'SITOUT'),
    (6, 'hard', 'HARD'),
]
SUFFIXES = [
    ('_1', 'clip phase 0.15 (early)'),
    ('_2', 'clip phase 0.45 (mid)'),
    ('_aftermath', 'the slam landing (victim falling/down after the release)'),
]
BASE = 'base_chokeslam1'


def label_bar(draw, x, y, w, text, fill, font):
    draw.rectangle([x, y, x + w, y + 28], fill=fill)
    draw.text((x + 8, y + 7), text, fill=(255, 255, 255), font=font)


def crop_ring(im):
    """Crop to the ring interior where the bodies are. The raw frames are
    412x915 with the BANNON sign up top and the apron/floor + UI at the
    bottom; the wrestlers occupy the middle band. A fixed crop keeps the
    base and variant halves comparable (same region, same scale) even
    though the camera distance varies a little between drives."""
    w, h = im.size
    return im.crop((int(w * 0.10), int(h * 0.20), int(w * 0.90), int(h * 0.68)))


def compose(left_path, right_path, left_label, right_label, title):
    """Two portrait frames side by side with a title + per-half labels."""
    li = crop_ring(Image.open(left_path).convert('RGB'))
    ri = crop_ring(Image.open(right_path).convert('RGB'))
    # same height, keep aspect
    h = 640
    lw = int(li.width * h / li.height)
    rw = int(ri.width * h / ri.height)
    li = li.resize((lw, h))
    ri = ri.resize((rw, h))
    gap = 8
    header = 36
    sheet = Image.new('RGB', (lw + rw + gap, header + 28 + h), (16, 16, 16))
    d = ImageDraw.Draw(sheet)
    try:
        from PIL import ImageFont
        font = ImageFont.load_default()
    except Exception:
        font = None
    d.text((8, 10), title, fill=(255, 220, 130), font=font)
    label_bar(d, 0, header, lw, left_label, (40, 90, 160), font)
    label_bar(d, lw + gap, header, rw, right_label, (160, 60, 40), font)
    sheet.paste(li, (0, header + 28))
    sheet.paste(ri, (lw + gap, header + 28))
    return sheet


def load_hit_shots(run_dir):
    """Which (tag, suffix) shots actually HIT their phase milestone.
    The gate takes the screenshot even when the milestone times out (the
    frame is then post-timeout, not the phase it is named for) — pairing
    such a frame as 'clip phase 0.75' would be a lie. drive_windows.jsonl
    records each drive's shots ('_1:ph0.15' = hit, '_aftermath:timeout' =
    missed); the LATEST entry per tag wins (a retried drive appends a
    second entry). Returns a set of (tag, suffix) that hit, or None if
    the JSONL is absent (old run dirs — fall back to pairing by file
    existence, as before)."""
    p = os.path.join(run_dir, 'drive_windows.jsonl')
    if not os.path.exists(p):
        return None
    hits = {}
    for line in open(p):
        try:
            d = json.loads(line)
        except Exception:
            continue
        tag = d.get('tag')
        shots = d.get('shots') or []
        got = set()
        for s in shots:
            # '_1:ph0.15' / '_2:ph0.45' / '_aftermath:landed' = hit;
            # '_aftermath:timeout' = missed. (The aftermath is state-keyed
            # — the clip stops at ph ~0.50 by engine design, so there is
            # no ph-0.75 frame to hit; 'landed' means the victim was
            # falling/down after the release when the shot fired.)
            if ':ph' in s or ':landed' in s:
                got.add(s.split(':')[0])
        hits[tag] = got
    out = set()
    for tag, got in hits.items():
        for suffix in got:
            out.add((tag, suffix))
    return out


def main():
    if len(sys.argv) < 3:
        print(__doc__)
        return 1
    run_dir, out_dir = sys.argv[1], sys.argv[2]
    frames_dir = os.path.join(out_dir, 'frames')
    sheets_dir = os.path.join(out_dir, 'sheets')
    os.makedirs(frames_dir, exist_ok=True)
    os.makedirs(sheets_dir, exist_ok=True)
    hit_shots = load_hit_shots(run_dir)
    if hit_shots is None:
        print('no drive_windows.jsonl in run dir — pairing by file existence')

    manifest = []
    missing = []
    for num, kind, kind_u in VARIANTS:
        var = 'var_chokeslam%d_%s' % (num, kind)
        for suffix, when in SUFFIXES:
            lp = os.path.join(run_dir, BASE + suffix + '.png')
            rp = os.path.join(run_dir, var + suffix + '.png')
            if not os.path.exists(lp):
                missing.append(os.path.basename(lp) + ' (no file)')
                continue
            if not os.path.exists(rp):
                missing.append(os.path.basename(rp) + ' (no file)')
                continue
            if hit_shots is not None:
                # both sides must have HIT the phase, else the frame is
                # not the moment its name claims
                if (BASE, suffix) not in hit_shots:
                    missing.append(os.path.basename(lp) + ' (base %s timed out)' % suffix)
                    continue
                if (var, suffix) not in hit_shots:
                    missing.append(os.path.basename(rp) + ' (variant %s timed out)' % suffix)
                    continue
            # durable copies of the individual frames
            for src in (lp, rp):
                shutil.copy2(src, os.path.join(frames_dir, os.path.basename(src)))
            sheet_name = 'chokeslam1_vs_chokeslam%d%s.png' % (num, suffix)
            sheet_path = os.path.join(sheets_dir, sheet_name)
            sheet = compose(
                lp, rp,
                'Chokeslam 1 (base) - %s' % when,
                'Chokeslam %d (%s) - %s' % (num, kind_u, when),
                'Chokeslam 1 (base)  vs  Chokeslam %d (%s) - %s' % (num, kind_u, when))
            sheet.save(sheet_path)
            manifest.append({
                'sheet': os.path.join('sheets', sheet_name),
                'left': os.path.join('frames', os.path.basename(lp)),
                'right': os.path.join('frames', os.path.basename(rp)),
                'variant': 'Chokeslam %d (%s)' % (num, kind_u),
                'moment': when,
                'shows': 'Base vs variant at the same playback moment (%s).' % when,
            })
            print('sheet: %s' % sheet_name)
    # copy the gate report alongside for the record
    rep = os.path.join(run_dir, 'variant_chokeslam_gate_report.json')
    if os.path.exists(rep):
        shutil.copy2(rep, os.path.join(out_dir, 'variant_chokeslam_gate_report.json'))
    with open(os.path.join(out_dir, 'manifest.json'), 'w') as f:
        json.dump({'run_dir': run_dir, 'sheets': manifest, 'missing': missing},
                  f, indent=1)
    print('\n%d sheets written to %s' % (len(manifest), sheets_dir))
    if missing:
        print('MISSING (%d): %s' % (len(missing), ', '.join(sorted(set(missing)))))
    print('\nmanifest (paste into the handoff doc):')
    print('| Sheet | Variant | Moment | Shows |')
    print('|---|---|---|---|')
    for m in manifest:
        print('| %s | %s | %s | %s |' % (m['sheet'], m['variant'], m['moment'], m['shows']))
    return 0 if not missing else 1


if __name__ == '__main__':
    sys.exit(main())
