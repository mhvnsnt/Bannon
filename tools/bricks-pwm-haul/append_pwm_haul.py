#!/usr/bin/env python3
"""Append the PWM haul brick to a Bannon engine file, once, idempotently.

    python3 append_pwm_haul.py --engine <engine.html> --check   # report only
    python3 append_pwm_haul.py --engine <engine.html> --run     # append if absent

Rules (same marker discipline as the choosable lane):
- The marker must be a substring of the brick file itself, or the script aborts.
- If the engine already contains the marker, --check reports already-has and
  --run changes nothing. A second run never double-appends.
- If the engine file does not exist, refuse with exit 2 (the VM lane supplies
  the real engine path; this script never invents one).
"""
import argparse, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
BRICK = os.path.join(HERE, 'BANNON_PWM_HAUL.html')
MARKER = '<!-- BANNON · PWM HAUL —'

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--engine', required=True)
    ap.add_argument('--check', action='store_true')
    ap.add_argument('--run', action='store_true')
    args = ap.parse_args()
    if bool(args.check) == bool(args.run):
        print('pass exactly one of --check / --run', file=sys.stderr)
        return 2
    brick = open(BRICK).read()
    if MARKER not in brick:
        print('ABORT: marker is not inside the brick file', file=sys.stderr)
        return 2
    if not os.path.exists(args.engine):
        print(f"MISSING: engine file not found: {args.engine}", file=sys.stderr)
        return 2
    engine = open(args.engine).read()
    if MARKER in engine:
        print('already-has: PWM HAUL brick present, nothing to do')
        return 0
    if args.check:
        print('WOULD append: PWM HAUL brick (1 brick, marker absent)')
        return 0
    with open(args.engine, 'a') as f:
        if engine and not engine.endswith('\n'):
            f.write('\n')
        f.write(brick)
        if not brick.endswith('\n'):
            f.write('\n')
    print('appended: PWM HAUL brick (marker now x1)')
    return 0

if __name__ == '__main__':
    sys.exit(main())
