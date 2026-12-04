#!/usr/bin/env python3
"""Simulated append run — proves the marker-bug fix behaves correctly without
a real Bannon checkout.

Builds a fake repo tree in a temp dir:
  * fake BANNON_v150.html / BANNON_v150.src.html containing the exact live
    markers of the five already-appended bricks + SDB (as verified in the
    deployed engine 2026-11-22), plus the CREATION_EXT header.
  * fake brick files with the REAL first lines fetched from muse/web-upgrade
    (headers only — enough for the marker logic, which is what is under test).

Then runs, in --check mode unless noted:
  1. PATCHED append_bricks.py — must report "already has" for the 5 live
     bricks + SDB, and WOULD append ONLY BANNON_2K26_TIER0.html.
  2. ORIGINAL append_bricks.py (from orig/) against a COPY of the fake
     engine — must APPEND 5 bricks (the double-append bug, demonstrated,
     not just asserted). The copy's byte size must grow by the 5 bricks.
  3. PATCHED append_bricks_creation.py --check — must WOULD append the
     CREATION brick even though the CREATION_EXT header is present
     (prefix-collision fix). ORIGINAL creation script must report
     "already has" (the skip-forever bug, demonstrated).
  4. append_bricks_showmode.py --check with only the wiring brick present —
     must WOULD append it and SKIP hidden-assets + ring (not landed yet),
     and list the standalone docs as never-appended.

Exit 0 = all green. Run: python3 test_append_simulation.py
"""
import os, shutil, subprocess, sys, tempfile

DIR = os.path.dirname(os.path.abspath(__file__))
BSMW = '/tmp/bsmw'

# Real first lines, fetched from muse/web-upgrade 2026-11-23 — except
# ENTRANCE, which is the LIVE engine's header (verified fresh 2026-11-23:
# the live build has NO "v2"; every workspace copy of the brick, live
# build + .live-check/sim, reads "ENTRANCE —". The script's marker is the
# bare prefix, a substring of both forms).
HEADERS = {
    'BANNON_2K26_ENTRANCE.html': '<!-- BANNON · 2K26 ENTRANCE — WWE 2K26 Create-An-Entrance data + editor (2026-11-20, 2K26-everything sweep lane)',
    'BANNON_2K26_CHAMPIONSHIPS.html': '<!-- BANNON · 2K26 CHAMPIONSHIPS — WWE 2K26 belts',
    'BANNON_2K26_MATCHTYPES.html': '<!-- BANNON · 2K26 MATCH TYPES — WWE 2K26 match types',
    'BANNON_2K26_CREATION_EXT.html': '<!-- BANNON · 2K26 CREATION SUITE EXTENDED — everything',
    'BANNON_2K26_MODES.html': '<!-- BANNON · 2K26 MODES — WWE 2K26 Universe / MyGM',
    'BANNON_2K26_TIER0.html': '<!-- BANNON_2K26_TIER0 v1.0.0 — 2K26 Tier 0/2-3 decoded tables',
    'BANNON_SDB2K26.html': '<!-- BANNON · 2K26 SDB STRINGS (decoded string tables',
    'BANNON_2K26_RENAMES.html': '<!-- BANNON · 2K26 RENAMES — the single rename table',
    'BANNON_2K26_MODE_SCREENS.html': '<!-- BANNON · 2K26 MODE SCREENS — one real screen',
    'BANNON_2K26_SETTINGS.html': '<!-- BANNON · 2K26 SETTINGS — the full 2K26 Options panel',
    'BANNON_2K26_HUDS.html': '<!-- BANNON · 2K26 HUDS — every 2K26 HUD layout',
    'BANNON_2K26_CREATION.html': '<!-- BANNON · 2K26 CREATION — the complete 2K26 creation system',
}
ENGINE_LIVE_MARKERS = [
    '<!-- BANNON · 2K26 MODES', '<!-- BANNON · 2K26 ENTRANCE',
    '<!-- BANNON · 2K26 CHAMPIONSHIPS', '<!-- BANNON · 2K26 MATCH TYPES',
    '<!-- BANNON · 2K26 CREATION SUITE EXTENDED',
    '<!-- BANNON · 2K26 SDB STRINGS',
]

passed, failed = 0, 0
def check(name, cond, extra=''):
    global passed, failed
    if cond:
        passed += 1; print('  ok  ' + name)
    else:
        failed += 1; print('FAIL  ' + name + (' — ' + extra if extra else ''))

def run(script, cwd, args=None):
    r = subprocess.run([sys.executable, script] + (args or []),
                       cwd=cwd, capture_output=True, text=True)
    return r.returncode, r.stdout + r.stderr

def main():
    tmp = tempfile.mkdtemp(prefix='bannon-append-sim-')
    try:
        bricks_dir = os.path.join(tmp, 'tools', 'bricks-2k26')
        os.makedirs(bricks_dir)
        for name, header in HEADERS.items():
            with open(os.path.join(bricks_dir, name), 'w') as f:
                f.write(header + ' -->\nwindow.BANNON_FAKE_' + name[:8] + ' = {};\n')
        # The wiring + hidden-assets fragments from this lane.
        for name in ['BANNON_SHOW_MODE_WIRING.html', 'BANNON_HIDDEN_ASSETS.html']:
            shutil.copy(os.path.join(DIR, name), os.path.join(bricks_dir, name))
        engine = ('<!DOCTYPE html><html><head><title>fake engine</title></head><body>\n'
                  + '\n'.join(ENGINE_LIVE_MARKERS) + '\n</body></html>\n')
        for eng in ['BANNON_v150.html', 'BANNON_v150.src.html']:
            with open(os.path.join(tmp, eng), 'w') as f:
                f.write(engine)

        # 1. PATCHED append_bricks.py --check
        rc, out = run(os.path.join(DIR, 'append_bricks.py'), tmp, ['--check'])
        check('patched append_bricks.py exits 0', rc == 0, out[-300:])
        check('patched: already has x6 per engine (5 live + SDB)',
              out.count('already has') == 12, out)
        check('patched: WOULD append ONLY TIER0 (x2 engines)',
              out.count('WOULD append') == 2 and
              'BANNON_2K26_TIER0.html' in out, out)
        check('patched: check-only wrote nothing',
              open(os.path.join(tmp, 'BANNON_v150.html')).read() == engine)

        # 2. ORIGINAL append_bricks.py on a COPY — demonstrates the bug.
        tmp2 = tempfile.mkdtemp(prefix='bannon-append-sim-orig-')
        try:
            shutil.copytree(os.path.join(tmp, 'tools'), os.path.join(tmp2, 'tools'))
            for eng in ['BANNON_v150.html', 'BANNON_v150.src.html']:
                shutil.copy(os.path.join(tmp, eng), os.path.join(tmp2, eng))
            before = os.path.getsize(os.path.join(tmp2, 'BANNON_v150.html'))
            rc, out = run(os.path.join(DIR, 'orig', 'append_bricks.py'), tmp2)
            after = os.path.getsize(os.path.join(tmp2, 'BANNON_v150.html'))
            check('ORIGINAL append_bricks.py exits 0', rc == 0, out[-300:])
            check('ORIGINAL double-appends: engine grew (bug demonstrated)',
                  after > before, f'before={before} after={after}')
            check('ORIGINAL appended 5 bricks to the engine',
                  'appended 5 bricks' in out, out)
        finally:
            shutil.rmtree(tmp2, ignore_errors=True)

        # 3. CREATION prefix collision.
        rc, out = run(os.path.join(DIR, 'append_bricks_creation.py'), tmp, ['--check'])
        check('patched creation: WOULD append CREATION despite EXT header present',
              'WOULD append tools/bricks-2k26/BANNON_2K26_CREATION.html' in out, out)
        # ORIGINAL creation script on a COPY — demonstrates skip-forever.
        tmp3 = tempfile.mkdtemp(prefix='bannon-append-sim-cre-')
        try:
            shutil.copytree(os.path.join(tmp, 'tools'), os.path.join(tmp3, 'tools'))
            for eng in ['BANNON_v150.html', 'BANNON_v150.src.html']:
                shutil.copy(os.path.join(tmp, eng), os.path.join(tmp3, eng))
            rc, out = run(os.path.join(DIR, 'orig', 'append_bricks_creation.py'), tmp3)
            check('ORIGINAL creation: reports already has (skip-forever bug)',
                  'already has' in out and 'appended' not in out, out)
        finally:
            shutil.rmtree(tmp3, ignore_errors=True)

        # 4. Showmode script --check (wiring + play present; hidden + ring +
        #    moveset absent). Batch 3: the play brick is REQUIRED, so the
        #    fixture stages it (from bannon-big-batch/) the same way it
        #    stages the wiring brick.
        os.remove(os.path.join(bricks_dir, 'BANNON_HIDDEN_ASSETS.html'))
        shutil.copy(os.path.join(os.path.dirname(DIR), 'bannon-big-batch',
                                 'BANNON_BIG_BATCH_PLAY.html'),
                    os.path.join(bricks_dir, 'BANNON_BIG_BATCH_PLAY.html'))
        rc, out = run(os.path.join(DIR, 'append_bricks_showmode.py'), tmp, ['--check'])
        check('showmode exits 0', rc == 0, out[-300:])
        check('showmode: WOULD append the wiring brick (x2 engines)',
              out.count('WOULD append tools/bricks-2k26/BANNON_SHOW_MODE_WIRING.html') == 2, out)
        check('showmode: WOULD append the play brick (x2 engines)',
              out.count('WOULD append tools/bricks-2k26/BANNON_BIG_BATCH_PLAY.html') == 2, out)
        check('showmode: SKIP hidden-assets (not landed yet)',
              'SKIP (not landed yet): tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html' in out, out)
        check('showmode: SKIP ring (PR #391 not merged)',
              'SKIP (not landed yet): tools/bricks-2k26/BANNON_RING_NSIDED.html' in out, out)
        check('showmode: SKIP moveset-creator (not landed yet)',
              'SKIP (not landed yet): tools/bricks-2k26/BANNON_MOVESET_CREATOR.html' in out, out)
        check('showmode: lists standalone docs as never appended',
              'SKIP (standalone doc, never appended)' in out, out)

        # 5. Modes script (already correct, unchanged) — real run on a COPY.
        tmp4 = tempfile.mkdtemp(prefix='bannon-append-sim-modes-')
        try:
            shutil.copytree(os.path.join(tmp, 'tools'), os.path.join(tmp4, 'tools'))
            for eng in ['BANNON_v150.html', 'BANNON_v150.src.html']:
                shutil.copy(os.path.join(tmp, eng), os.path.join(tmp4, eng))
            rc, out = run(os.path.join(DIR, 'append_bricks_modes.py'), tmp4)
            check('modes script appends its 4 bricks (real run on copy)',
                  out.count('appended 4 bricks') == 2, out)
        finally:
            shutil.rmtree(tmp4, ignore_errors=True)
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
    print(f'\n{passed} passed, {failed} failed')
    return 1 if failed else 0

if __name__ == '__main__':
    sys.exit(main())
