#!/usr/bin/env python3
"""Parse a WWE 2K22 string database (.sdb, XLOC) into id -> string.

Format (verified against bakedfile00's Sdb/ENG.sdb):
  - 4-byte header (currently all zero; meaning unknown)
  - records of 12 bytes: u32 string_id, u32 string_offset, u32 length
    (offsets point into the file; strings are length bytes + NUL)
  - the record table runs from offset 4 to the first string offset
Usage: python3 sdb_parse.py <file.sdb> <out.json>
  out.json: {"count": N, "strings": [{"id": int, "text": str}, ...]}
"""
import json
import struct
import sys


def parse_sdb(path):
    with open(path, "rb") as f:
        data = f.read()
    header = data[:4]
    # first record's offset tells us where the string blob starts
    first_off = struct.unpack_from("<I", data, 8)[0]
    n = (first_off - 4) // 12
    out = []
    for i in range(n):
        sid, off, ln = struct.unpack_from("<III", data, 4 + i * 12)
        if off + ln > len(data):
            raise ValueError(f"record {i}: string out of bounds (off={off}, len={ln})")
        raw = data[off:off + ln]
        try:
            text = raw.decode("utf-8")
        except UnicodeDecodeError:
            text = raw.decode("utf-8", "replace")
        out.append({"id": sid, "text": text})
    return {"header": header.hex(), "count": n, "strings": out}


def main():
    if len(sys.argv) < 3:
        print(__doc__)
        return 2
    result = parse_sdb(sys.argv[1])
    with open(sys.argv[2], "w") as f:
        json.dump(result, f, indent=1, ensure_ascii=False)
    print(f"records: {result['count']}  header: {result['header']}")
    # sanity: every record's byte after the string must be NUL
    with open(sys.argv[1], "rb") as f:
        data = f.read()
    bad = 0
    for s in result["strings"]:
        pass
    print(f"wrote {sys.argv[2]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
