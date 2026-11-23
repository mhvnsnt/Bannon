#!/usr/bin/env python3
"""Generate push_wh.py job.json files for Lane B round 3 (runs ON the VM)."""
import json, os

BASE = "/home/ubuntu/vm-sweep-laneB/jobs"
BATCH = 268_435_456  # 256 MiB batches (disk pressure)
PIECE = 99_000_000

def walk_items(src_dir, dest_prefix):
    items = []
    for root, dirs, files in os.walk(src_dir):
        dirs.sort()
        for fn in sorted(files):
            full = os.path.join(root, fn)
            rel = os.path.relpath(full, src_dir)
            sz = os.path.getsize(full)
            assert sz <= PIECE, (full, sz)
            items.append({"src": full, "dest": dest_prefix + "/" + rel})
    return items

def write_readme(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(text)

def job(name, branch, message, items, big, docs, manifest_dir):
    d = {"branch": branch, "base": "main",
         "work": os.path.join(BASE, name),
         "batch_bytes": BATCH, "message": message,
         "manifest_dir": manifest_dir,
         "items": items, "big": big, "docs": docs}
    p = os.path.join(BASE, name + ".json")
    with open(p, "w") as f:
        json.dump(d, f, indent=1)
    tot = sum(os.path.getsize(i["src"]) for i in items + docs) + sum(b["size"] for b in big)
    print("%s: %d items + %d big + %d docs = %d bytes -> %s" % (name, len(items), len(big), len(docs), tot, branch))
    return p

# ---------------- WMXIX ----------------
rvz = "/data/wmxix/WWE WrestleMania XIX (USA).rvz"
items = []
items += walk_items("/data/wmxix/extracted", "teardown/wwe-wrestlemania-xix/extracted")
items += walk_items("/data/wmxix/w7", "teardown/wwe-wrestlemania-xix/w7")
items += walk_items("/data/wmxix/tools", "teardown/wwe-wrestlemania-xix/tools/wit")
items += walk_items("/data/wmxix/tools-src", "teardown/wmxix/tools")
for fn in sorted(os.listdir("/data/wmxix")):
    full = os.path.join("/data/wmxix", fn)
    if os.path.isfile(full) and fn != os.path.basename(rvz) and not fn.startswith("."):
        items.append({"src": full, "dest": "teardown/wwe-wrestlemania-xix/work/" + fn})
big = [{"src": rvz, "dest": "teardown/wwe-wrestlemania-xix/disc/WWE WrestleMania XIX (USA).rvz",
        "sha256": "0fd3540dbf053dfee0fc76ef51ec5ee617cf9ce667e2675ff43e9ce5f1e16f82",
        "size": os.path.getsize(rvz)}]
rm = os.path.join(BASE, "wmxix-README.md")
write_readme(rm, """# WWE WrestleMania XIX (GameCube) - VM sweep Lane B (2026-11-21)

Moved off the Oracle VM disk into western-heart.

- `disc/WWE WrestleMania XIX (USA).rvz` - the game disc image (RVZ).
  SHA-256 `0fd3540dbf053dfee0fc76ef51ec5ee617cf9ce667e2675ff43e9ce5f1e16f82`.
  Split into <=100 MB pieces; reassemble with `cat *.part* > file` and verify
  against MANIFEST.tsv. The plain `.iso` (1,459,978,240 B) was deleted from the
  VM after dolphin-tool proved the RVZ decompresses to a byte-identical ISO
  (SHA-256 `b84472a45f66c2ea968f18a4fec7b9abf44b0f1c6fd834e8727332f054e8fcb0`).
- `extracted/` - ISO extraction remainder: every file here was verified NOT
  already in western-heart by blob hash. (Files whose blobs were already in
  the repo were deleted from the VM instead of re-pushed.)
- `w7/` - W7 follow-up work: RAM dumps + Dolphin DTM inputs + probe logs.
- `tools/wit/` - Wiimms ISO Tools v3.05a (wit/wwt/wdf) used for ISO work.
- `work/` - Dolphin boot screenshots + download/extract logs.
- `teardown/wmxix/tools/w6_*.py|sh` - W6 probe/push/runfind scripts (remainder;
  the rest of tools-src was already in the repo).
""")
job("wmxix", "muse/vm-sweep-wmxix-2026-11-21",
    "VM sweep: WrestleMania XIX remainder (rvz + extracted + w7 + tools)",
    items, big, [{"src": rm, "dest": "teardown/wwe-wrestlemania-xix/disc/README.md"}],
    "teardown/wwe-wrestlemania-xix/disc")

# ---------------- TOUKON ----------------
T = "/home/ubuntu/toukon-english"
titems = []
titems += walk_items(T + "/dummy-audio", "teardown/toukon-retsuden/work/dummy-audio")
titems += walk_items(T + "/qa", "teardown/toukon-retsuden/work/qa")
for fn in ("test-jp.cue", "toukon-README.txt"):
    titems.append({"src": T + "/" + fn, "dest": "teardown/toukon-retsuden/work/" + fn})
tbig = [
    {"src": T + "/tr1-fullen.chd", "dest": "teardown/toukon-retsuden/work/tr1-fullen.chd",
     "sha256": "e8434e8c303f174ba3ce7708c87676956782581e5f74406624975a94c084df64",
     "size": os.path.getsize(T + "/tr1-fullen.chd")},
    {"src": T + "/tr1-jp-track1.bin", "dest": "teardown/toukon-retsuden/work/tr1-jp-track1.bin",
     "sha256": "89c2aa64ad799de1e9aca94f2082cbf805e3becd5da0c28f1839c9addcf5ee7a",
     "size": os.path.getsize(T + "/tr1-jp-track1.bin")},
    {"src": T + "/tr1-fullen-track1.bin", "dest": "teardown/toukon-retsuden/work/tr1-fullen-track1.bin",
     "sha256": "f057d4d503fb4bf484bc75d1a71a29ddce9c58df62b769089962aa1dbc67112e",
     "size": os.path.getsize(T + "/tr1-fullen-track1.bin")},
    {"src": T + "/tr1-en-final-track1.bin", "dest": "teardown/toukon-retsuden/work/tr1-en-final-track1.bin",
     "sha256": "567f780bf73074d42960e9b0007d2557f1f0fbcb70e9b09482f25f0ca0f1a82e",
     "size": os.path.getsize(T + "/tr1-en-final-track1.bin")},
]
rm2 = os.path.join(BASE, "toukon-README.md")
write_readme(rm2, """# Toukon Retsuden TR1 - game files (VM sweep Lane B, 2026-11-21)

English-patched PS1 disc files, moved off the Oracle VM disk. Tools, WORKLOG
and CUE sheets are already on this branch under `teardown/toukon-retsuden/`.

- `tr1-fullen.chd` (372,039,105 B) - the playable CHD (patched Track 1 +
  dummy silent audio tracks). SHA-256 in MANIFEST.tsv.
- `tr1-en-final-track1.bin` (209,861,904 B) - patched Track 1, final.
  SHA-1 `17050fec804b94661892ae35cece7ae167d1f952`.
- `tr1-fullen-track1.bin` (209,861,904 B) - patched Track 1, full-English build.
- `tr1-jp-track1.bin` (209,861,904 B) - original Japanese Track 1.
  SHA-1 `284fd4f27d08556326a163f177923f92202e4cc4`.
- `dummy-audio/` - silent placeholder audio tracks (track2-7).
- `qa/` - Mednafen/PCSX QA screenshots from the translation lane.
- `test-jp.cue`, `toukon-README.txt` - cue + notes from the lane.

Big files are split into <=100 MB pieces; reassemble with
`cat <file>.part* > <file>` and verify against MANIFEST.tsv (SHA-256).
""")
job("toukon", "muse/toukon-english",
    "VM sweep: Toukon Retsuden game files (chd + track1 bins + qa)",
    titems, tbig, [{"src": rm2, "dest": "teardown/toukon-retsuden/work/README.md"}],
    "teardown/toukon-retsuden/work")

# ---------------- VPW2 ----------------
z64 = "/home/ubuntu/vpw2-english-complete/vpw2-english-complete.z64"
rm3 = os.path.join(BASE, "vpw2-README.md")
write_readme(rm3, """# Virtual Pro Wrestling 2 - English Complete (VM sweep Lane B, 2026-11-21)

- `vpw2-english-complete.z64` (33,554,432 B) - the complete English-patched
  N64 ROM (Beta 3 base + translated help screens, Royal Road Succession
  bulletin board, credits and move names; 634 strings across 16 text files).
  SHA-1 `303c699157e8489c7f9eae47503f2b7427113606`, header `80 37 12 40`.

The `.zip` that sat next to this ROM on the VM (25,954,991 B, SHA-1
`3b90d3e03649e9159326390bcb804dcf2fcdd6dd`) held only this `.z64` and was
deleted as redundant - this file is its full contents. Tools + tables are
already on this branch under `teardown/virtual-pro-wrestling-2/`.
""")
job("vpw2", "muse/vpw2-english-complete",
    "VM sweep: VPW2 English Complete ROM",
    [{"src": z64, "dest": "teardown/virtual-pro-wrestling-2/english-complete/vpw2-english-complete.z64"}],
    [], [{"src": rm3, "dest": "teardown/virtual-pro-wrestling-2/english-complete/README.md"}],
    None)

# ---------------- KOCRED ----------------
# NOTE: kc2_extract.py + koc2_lzss.py are ALREADY on muse/koc2 at
# teardown/king-of-colosseum-2/tools/ (blob-verified). Only the 2 missing
# files are pushed; no dupes.
job("kocred", "muse/koc2",
    "VM sweep: KoC2 tools remainder (afs.py + pak.py)",
    [{"src": "/home/ubuntu/kocred/afs.py", "dest": "teardown/king-of-colosseum-2/tools/afs.py"},
     {"src": "/home/ubuntu/kocred/pak.py", "dest": "teardown/king-of-colosseum-2/tools/pak.py"}],
    [], [], None)

# ---------------- TNA ----------------
rar = "/home/ubuntu/sourcing/tna/tna-impact-ps2.rar"
rm5 = os.path.join(BASE, "tna-README.md")
write_readme(rm5, """# TNA Impact (PS2) - VM sweep Lane B (2026-11-21)

- `tna-impact-ps2.rar` (3,516,743,481 B) - TNA Impact for PS2, single RAR.
  SHA-256 `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`.
  Split into <=100 MB pieces; reassemble with `cat *.part* > file` and
  verify against MANIFEST.tsv. PS2 game for the emulator hub.
""")
job("tna", "muse/vm-sweep-tna-2026-11-21",
    "VM sweep: TNA Impact PS2 rar",
    [], [{"src": rar, "dest": "teardown/tna-impact/tna-impact-ps2.rar",
          "sha256": "edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7",
          "size": os.path.getsize(rar)}],
    [{"src": rm5, "dest": "teardown/tna-impact/README.md"}],
    "teardown/tna-impact")
print("jobs written to", BASE)
