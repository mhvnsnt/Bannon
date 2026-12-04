#!/usr/bin/env python3
"""Scan CAS_Screens.jsfb (WWE 2K26 Create-A-Superstar screen definitions,
from bf02) and emit assets/creation/cas-screens-strings.json.

Two jobs:
  1. Extract the string table — screen + layout names the arcade EDIT
     screens build from (2K26's own CAS menu structure).
  2. Test the name-pass unblocker hypothesis: do the 2,071 unverified CAS
     part keys resolve from this file? Checked three ways — raw f13 hashes,
     SDB format-string ids, and part asset filenames — and the answer is
     NO on all three (numbers recorded in the output). The file holds UI
     structure, not part keys. The 2,071 keys stay unresolved; the catalog
     already carries them with cas_id: null.

Usage: python3 scan_cas_screens.py
Inputs: CAS_Screens.jsfb (this dir), the named catalog (name-pass lane).
Output: cas-screens-strings.json in this directory.
"""
import json
import os
import re
import struct

WORK = os.path.dirname(os.path.abspath(__file__))
JSFB = os.path.join(WORK, "CAS_Screens.jsfb")
CATALOG = os.path.expanduser(
    "~/workspace/bannon-sdb-namepass/wwe2k26-caw-parts.named.json")

LAYOUT_HINTS = ("screen", "layout", "grid", "menu", "select", "edit",
                "face", "hair", "attire", "paint", "color", "image",
                "gimmick", "persona", "superstar", "create", "single",
                "scrolling", "horizontal", "tile", "counter", "info")


def main():
    data = open(JSFB, "rb").read()
    raw_strings = re.findall(rb"[\x20-\x7e]{4,}", data)
    strings = sorted(set(s.decode() for s in raw_strings))
    layouts = [s for s in strings
               if any(h in s.lower() for h in LAYOUT_HINTS)]

    # --- the unblocker hypothesis tests ---
    cat = json.load(open(CATALOG))
    parts = cat["parts"]
    f13_hits_v = f13_hits_u = 0
    for p in parts:
        f13 = p.get("f13")
        if not f13:
            continue
        b = bytes.fromhex(f13)
        if b in data or b[::-1] in data:
            if p.get("cas_id_verified"):
                f13_hits_v += 1
            else:
                f13_hits_u += 1
    fmt_ids = [v["sdb_id"] for v in cat["_meta"]["format_strings"].values()]
    sdb_hits = sum(1 for i in fmt_ids if struct.pack("<I", i) in data)
    asset_hits = {ext: data.count(ext.encode())
                  for ext in (".mcd", ".pac", ".tex", ".dds", ".mtls")}
    cas_key_strings = [s for s in strings if s.startswith("cas_")]

    out = {
        "_meta": {
            "source": "WWE 2K26 v1.06 UI/Screens/CAS/CAS_Screens.jsfb (bf02)",
            "built_by": "tools/customize/scan_cas_screens.py",
            "file_bytes": len(data),
            "file_id": data[4:8].decode("latin1"),
            "note": ("Screen + layout names for the arcade 2K26 EDIT screens. "
                     "This file holds UI structure, NOT part keys — see "
                     "key_resolution_tests."),
        },
        "key_resolution_tests": {
            "verdict": ("CAS_Screens.jsfb does NOT unblock the 2,071 "
                        "unverified part keys."),
            "f13_raw_hits": {"verified": f13_hits_v, "unverified": f13_hits_u,
                             "of_parts": len(parts)},
            "sdb_format_ids_present": {"hits": sdb_hits, "of": len(fmt_ids)},
            "asset_filename_strings": asset_hits,
            "cas_key_strings": cas_key_strings,
        },
        "layout_strings": layouts,
        "all_strings": strings,
    }
    dest = os.path.join(WORK, "cas-screens-strings.json")
    with open(dest, "w") as f:
        json.dump(out, f, indent=1)
    print(f"wrote {dest} ({os.path.getsize(dest)} bytes)")
    print(f"strings: {len(raw_strings)} raw, {len(strings)} unique, "
          f"{len(layouts)} layout/screen names")
    print(f"f13 hits: verified {f13_hits_v}, unverified {f13_hits_u} "
          f"(of {len(parts)}) — the file carries no part hashes")
    print(f"SDB format ids present: {sdb_hits}/{len(fmt_ids)}")
    print(f"asset strings: {asset_hits}")


if __name__ == "__main__":
    main()
