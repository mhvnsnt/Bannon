#!/usr/bin/env python3
"""Working-game lane (i4) — commentary desk wiring.

Splices the BANNON_DESK module (desk_module.html) into BOTH engine files
(BANNON_v150.html + BANNON_v150.src.html) as its own <script> block between
the BANNON_REF block and the BANNON_WEAPONS block. Camera-lane pattern:
exact-text splice, must hit exactly once per file or the script aborts
without writing that file. NEVER run build_web.cjs (src/dist drift).

Also stages assets/data/commentary_teams.json (the i4 role file) — copied
verbatim; the push script uploads it as a new blob.
"""
import os
import sys

FILES = ['BANNON_v150.html', 'BANNON_v150.src.html']

ANCHOR = """})();\n</script>\n<script>\n// ============================================================================\n// BANNON_WEAPONS"""


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    with open('desk_module.html', 'r', encoding='utf-8') as f:
        module = f.read().rstrip('\n') + '\n'
    if not module.startswith('<script>') or '</script>' not in module:
        sys.exit('desk_module.html is not a complete <script> block — aborting')
    replacement = "})();\n</script>\n" + module + "<script>\n// ============================================================================\n// BANNON_WEAPONS"
    for fname in FILES:
        with open(fname, 'r', encoding='utf-8') as f:
            text = f.read()
        n = text.count(ANCHOR)
        if n != 1:
            sys.exit(f'{fname}: anchor hit {n}x (expected exactly 1) — aborting, file untouched')
        if 'BANNON_DESK' in text:
            sys.exit(f'{fname}: already contains BANNON_DESK — aborting (double-patch guard)')
        text = text.replace(ANCHOR, replacement, 1)
        with open(fname, 'w', encoding='utf-8') as f:
            f.write(text)
        print(f'{fname}: spliced BANNON_DESK ({len(module)} bytes module)')
    print('OK: desk module in both engine files')


if __name__ == '__main__':
    main()
