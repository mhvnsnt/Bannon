#!/usr/bin/env python3
"""Batch C 7z extraction via py7zr."""
import os

import py7zr

WORK = os.path.dirname(os.path.abspath(__file__))
JOBS = [("downloads/statlander_2k24.7z", "extracted/statlander"),
        ("downloads/nanao_2k25.7z", "extracted/nanao")]

for src, dst in JOBS:
    srcp = os.path.join(WORK, src)
    dstp = os.path.join(WORK, dst)
    os.makedirs(dstp, exist_ok=True)
    print(f"== {src} -> {dst}")
    with py7zr.SevenZipFile(srcp, "r") as z:
        names = z.getnames()
        print(f"   {len(names)} entries")
        z.extractall(path=dstp)
    print("   extracted OK")
print("7Z DONE")
