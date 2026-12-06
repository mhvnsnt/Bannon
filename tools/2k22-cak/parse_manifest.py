#!/usr/bin/env python3
"""Parse a Steam depot manifest (ContentManifest protobuf) with no deps.
Outputs: file list TSV (filename, size_bytes, flags) + summary to stderr.
Usage: python3 parse_manifest.py <manifest> [out.tsv]
"""
import sys


def read_varint(buf, pos):
    result = 0
    shift = 0
    while True:
        b = buf[pos]
        pos += 1
        result |= (b & 0x7F) << shift
        if not (b & 0x80):
            break
        shift += 7
    return result, pos


def parse_fields(buf):
    """Yield (field_no, wire_type, value) where value is int or bytes."""
    pos = 0
    n = len(buf)
    while pos < n:
        key, pos = read_varint(buf, pos)
        field_no = key >> 3
        wire = key & 7
        if wire == 0:
            val, pos = read_varint(buf, pos)
            yield field_no, wire, val
        elif wire == 2:
            ln, pos = read_varint(buf, pos)
            val = buf[pos:pos + ln]
            pos += ln
            yield field_no, wire, val
        elif wire == 5:
            val = buf[pos:pos + 4]
            pos += 4
            yield field_no, wire, val
        elif wire == 1:
            val = buf[pos:pos + 8]
            pos += 8
            yield field_no, wire, val
        else:
            raise ValueError(f"unsupported wire type {wire} at pos {pos}")


def main():
    path = sys.argv[1]
    out_path = sys.argv[2] if len(sys.argv) > 2 else None
    with open(path, "rb") as f:
        data = f.read()

    # DepotDownloader-saved manifest: 8-byte header, then a flat sequence of
    # repeated field-1 FileMapping messages (filename=1, size=2, flags=3,
    # sha_filename=4, sha_content=5, chunks=6). NOT the ContentManifest
    # metadata/payload wrapper.
    files = []
    try:
        top_fields = list(parse_fields(data[8:]))
    except ValueError as e:
        # Trailing signature block at the end of the manifest does not parse
        # as protobuf fields; re-parse incrementally and stop at the bad field.
        print(f"note: {e} — stopping top-level parse there", file=sys.stderr)
        top_fields = []
        pos = 0
        buf = data[8:]
        while pos < len(buf):
            try:
                key, npos = read_varint(buf, pos)
                fno = key >> 3
                wire = key & 7
                if wire == 0:
                    _, npos = read_varint(buf, npos)
                    top_fields.append((fno, wire, None))
                    pos = npos
                elif wire == 2:
                    ln, npos = read_varint(buf, npos)
                    top_fields.append((fno, wire, buf[npos:npos + ln]))
                    pos = npos + ln
                elif wire == 5:
                    top_fields.append((fno, wire, buf[npos:npos + 4]))
                    pos = npos + 4
                elif wire == 1:
                    top_fields.append((fno, wire, buf[npos:npos + 8]))
                    pos = npos + 8
                else:
                    break
            except Exception:
                break
    for fno, wire, val in top_fields:
        if fno == 1 and wire == 2:  # FileMapping
            name = None
            size = 0
            flags = 0
            for mno, mwire, mval in parse_fields(val):
                if mno == 1 and mwire == 2:
                    name = mval.decode("utf-8", "replace")
                elif mno == 2 and mwire == 0:
                    size = mval
                elif mno == 3 and mwire == 0:
                    flags = mval
            if name is not None:
                files.append((name, size, flags))

    files.sort()
    total = sum(s for _, s, _ in files)
    lines = [f"{n}\t{s}\t{fl}" for n, s, fl in files]
    text = "\n".join(lines) + "\n"
    if out_path:
        with open(out_path, "w") as f:
            f.write(text)
    else:
        sys.stdout.write(text)
    print(f"files={len(files)} total_bytes={total} total_gib={total/2**30:.2f}",
          file=sys.stderr)


if __name__ == "__main__":
    main()
