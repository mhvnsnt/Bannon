#!/usr/bin/env python3
"""mocapkit_smoke.py — one command that proves the whole mocap kit runs.

Runs every new kit tool's synthetic test (no camera, no GPU, no network, no
model download) and reports PASS/FAIL per tool, with the outputs it produced.
This is the wiring proof: a tool that cannot run here is listed as FAIL with
its error, never claimed as working.

  python3 tools/mocap/mocapkit_smoke.py [--out DIR]

Tools covered:
  clean_clip.py      (denoise / despike / foot-lock)
  inbetween.py       (pose-to-pose transitions + splice)
  motion_match.py    (index + query over clip-JSONs)
  smpl_to_clip.py    (SMPL .npz -> clip-JSON bridge)
"""
import argparse
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))

TOOLS = [
    ('clean_clip', [sys.executable, os.path.join(HERE, 'clean_clip.py'),
                    '--synthetic-test']),
    ('inbetween', [sys.executable, os.path.join(HERE, 'inbetween.py'),
                   '--synthetic-test']),
    ('motion_match', [sys.executable, os.path.join(HERE, 'motion_match.py'),
                      '--synthetic-test']),
    ('smpl_to_clip', [sys.executable,
                       os.path.join(REPO, 'tools', 'generative', 'retarget',
                                    'smpl_to_clip.py'), '--synthetic-test']),
]


def main():
    ap = argparse.ArgumentParser(description='Smoke-test the whole mocap kit.')
    ap.add_argument('--out', default=None, help='dir for synthetic test outputs')
    args = ap.parse_args()
    outdir = args.out or tempfile.mkdtemp(prefix='mocapkit_smoke_')
    os.makedirs(outdir, exist_ok=True)
    results = []
    for name, cmd in TOOLS:
        cmd = cmd + ['--test-out', os.path.join(outdir, name)]
        try:
            r = subprocess.run(cmd, capture_output=True, text=True, timeout=300)
            ok = r.returncode == 0
            detail = (r.stdout.strip().splitlines() or ['(no output)'])[-1]
            if not ok:
                detail = (r.stderr.strip().splitlines() or ['exit %d' % r.returncode])[-1]
        except Exception as e:  # noqa: BLE001 — the report must list the failure
            ok, detail = False, '%s: %s' % (type(e).__name__, e)
        results.append((name, ok, detail))
        print('  %s  %-14s — %s' % ('PASS' if ok else 'FAIL', name, detail))
    failed = [n for n, ok, _ in results if not ok]
    print('\n%d/%d PASS — outputs in %s' % (len(results) - len(failed), len(results), outdir))
    return 0 if not failed else 1


if __name__ == '__main__':
    sys.exit(main())
