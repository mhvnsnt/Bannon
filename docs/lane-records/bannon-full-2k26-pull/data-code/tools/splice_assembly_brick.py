#!/usr/bin/env python3
"""Splice BANNON_ASSEMBLY2K26 byte-identically into BANNON_v150.html and
BANNON_v150.src.html (PR #196 pattern: insert BEFORE the closing </html>).
Idempotent: skips if the brick marker is already present. The two engines
get identical bytes. Run from the data-code workdir on copies of the engine
files fetched at the CURRENT head — never on stale copies."""
import os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.dirname(HERE)
BRICK = os.path.join(WORK, 'stage/tools/bricks-2k26/BANNON_ASSEMBLY2K26.html')
MARKER = '<!-- BANNON · 2K26 ASSEMBLY DATA -->'

def insert_before_close(text, brick):
    idx = text.rfind('</html>')
    if idx == -1:
        if not text.endswith('\n'):
            text += '\n'
        return text + brick + ('' if brick.endswith('\n') else '\n')
    head, tail = text[:idx], text[idx:]
    if not head.endswith('\n'):
        head += '\n'
    return head + brick + ('' if brick.endswith('\n') else '\n') + '\n' + tail

def main():
    brick = open(BRICK, encoding='utf-8').read()
    for eng in sys.argv[1:] or ['BANNON_v150.html', 'BANNON_v150.src.html']:
        p = os.path.join(WORK, eng) if not os.path.isabs(eng) else eng
        text = open(p, encoding='utf-8', errors='surrogateescape').read()
        if MARKER in text:
            print(f'SKIP (already present): {eng}')
            continue
        new = insert_before_close(text, brick)
        assert MARKER in new and new.count(MARKER) == 1
        open(p, 'w', encoding='utf-8', errors='surrogateescape').write(new)
        print(f'spliced {eng}: {len(text)} -> {len(new)} bytes')

if __name__ == '__main__':
    main()
