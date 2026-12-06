#!/usr/bin/env python3
"""Hexdump heads of two extracted .anims files + compare with a 2K26 .clips head."""
import sys

for p in sys.argv[1:]:
    try:
        d = open(p, "rb").read()
    except OSError as e:
        print(p, "ERR", e)
        continue
    print(p, len(d), "bytes")
    print("  hex :", d[:64].hex(" "))
    print("  ascii:", repr(d[:48]))
