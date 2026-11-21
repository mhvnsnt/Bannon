#!/usr/bin/env python3
"""Composite a VPW2 face: base face texture + front-hair overlay + facial-hair
overlay (all in the face's 32x64 UV space; facial hair is 32x32 covering the
lower half). Overlays use their PNG alpha (from the RGBA5551 alpha bit).

Usage: composite_face.py <face.png> <out.png> [--fronthair <png>] [--facialhair <png>]
"""
import sys
from PIL import Image

def main():
    face_path, out = sys.argv[1], sys.argv[2]
    fh = fch = None
    i = 3
    while i < len(sys.argv):
        if sys.argv[i] == '--fronthair':
            fh = sys.argv[i + 1]; i += 2
        elif sys.argv[i] == '--facialhair':
            fch = sys.argv[i + 1]; i += 2
        else:
            i += 1
    base = Image.open(face_path).convert('RGBA')
    assert base.size == (32, 64), base.size
    if fh:
        ov = Image.open(fh).convert('RGBA')
        assert ov.size == (32, 64), ov.size
        base = Image.alpha_composite(base, ov)
    if fch:
        ov = Image.open(fch).convert('RGBA')
        assert ov.size == (32, 32), ov.size
        # facial hair covers the lower half of the face (chin/mouth)
        full = Image.new('RGBA', (32, 64), (0, 0, 0, 0))
        full.paste(ov, (0, 32))
        base = Image.alpha_composite(base, full)
    base.convert('RGB').save(out)
    print(f'wrote {out}')

if __name__ == '__main__':
    main()
