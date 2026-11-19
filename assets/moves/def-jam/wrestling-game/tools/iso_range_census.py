#!/usr/bin/env python3
"""Surgical ISO9660 + BIGF census of the Def Jam: FFNY disc via HTTP Range.

Resurrection of the 2026-10-13 surgical method (see TEARDOWN.md +
tools/resilient_fetch.py): parse the ISO9660 tree remotely from
directory extents only, then read each BIGF (.VIV) entry table in
place. No full-ISO download: total traffic is a few MB.

Source: https://archive.org/download/slus-210.04.-def-jam-fight-for-ny/
        SLUS_210.04.Def Jam - Fight for NY.iso  (4,694,573,056 bytes)

Outputs JSON: {iso_files: [{path,lba,size}], viv: {path: {count,total,entries:[{name,off,size}]}}}
"""
import json, struct, subprocess, sys

URL = ("https://dn721808.ca.archive.org/0/items/slus-210.04.-def-jam-fight-for-ny/"
       "SLUS_210.04.Def%20Jam%20-%20Fight%20for%20NY.iso")
SECTOR = 2048


def fetch(lo, hi):
    """Fetch byte range [lo, hi] inclusive via curl (Range), with backoff."""
    import time
    r = None
    for attempt in range(6):
        r = subprocess.run(["curl", "-s", "-L", "--retry", "3", "-r", f"{lo}-{hi}", URL],
                           capture_output=True)
        want = hi - lo + 1
        if r.returncode == 0 and len(r.stdout) >= want:
            return r.stdout[:want]
        time.sleep(3 * (attempt + 1))
    want = hi - lo + 1
    want = hi - lo + 1
    if r.returncode != 0 or len(r.stdout) < want:
        raise RuntimeError(f"range {lo}-{hi}: rc={r.returncode} got {len(r.stdout)} want {want}")
    return r.stdout[:want]


def parse_dir(data):
    recs = []
    i = 0
    while i < len(data):
        ln = data[i]
        if ln == 0:
            # pad to next sector boundary
            i = ((i // SECTOR) + 1) * SECTOR
            continue
        rec = data[i:i + ln]
        if len(rec) < 34:
            break
        lba = struct.unpack('<I', rec[2:6])[0]
        size = struct.unpack('<I', rec[10:14])[0]
        flags = rec[25]
        nlen = rec[32]
        name = rec[33:33 + nlen]
        recs.append((name, lba, size, flags))
        i += ln
    return recs


def walk():
    pvd = fetch(16 * SECTOR, 17 * SECTOR - 1)
    assert pvd[1:6] == b'CD001', pvd[1:6]
    root = pvd[156:156 + 34]
    rlba = struct.unpack('<I', root[2:6])[0]
    rsize = struct.unpack('<I', root[10:14])[0]
    files = []

    def recurse(lba, size, prefix):
        nsec = (size + SECTOR - 1) // SECTOR
        data = fetch(lba * SECTOR, (lba + nsec) * SECTOR - 1)[:size + (nsec * SECTOR - size)]
        for name_b, elba, esize, flags in parse_dir(data):
            if name_b in (b'\x00', b'\x01'):
                continue
            name = name_b.decode('latin1')
            if name.endswith(';1'):
                name = name[:-2]
            path = prefix + '/' + name
            if flags & 2:
                recurse(elba, esize, path)
            else:
                files.append({"path": path, "lba": elba, "size": esize})

    recurse(rlba, rsize, '')
    return files


def bigf_entries(lba, size, chunk=1 << 20):
    """Read a BIGF entry table in place at ISO extent (lba,size)."""
    base = lba * SECTOR
    head = fetch(base, base + 11)
    assert head[:4] == b'BIGF', head[:4]
    total = struct.unpack('<I', head[4:8])[0]
    count = struct.unpack('>I', head[8:12])[0]
    # entry table follows the 12-byte header; fetch progressively
    need = min(size, chunk)
    buf = fetch(base, base + need - 1)
    entries = []
    pos = 12
    while len(entries) < count:
        if pos + 8 > len(buf):
            if need >= size:
                raise RuntimeError(f"BIGF table truncated at {len(entries)}/{count}")
            need = min(size, need * 2)
            buf = fetch(base, base + need - 1)
        off, sz = struct.unpack('>II', buf[pos:pos + 8])
        pos += 8
        end = buf.find(b'\x00', pos)
        while end == -1:
            if need >= size:
                raise RuntimeError("BIGF name runs past archive")
            need = min(size, need * 2)
            buf = fetch(base, base + need - 1)
            end = buf.find(b'\x00', pos)
        raw = buf[pos:end]
        pos = end + 1
        name = raw.decode('latin1')
        if not name or len(name) > 128:
            # entry0 anomaly: 4 stray bytes before the real name (the NUL
            # just consumed is the first of them) - mirror bigf_extract.py:
            # skip the remaining 3 bytes and re-read the name.
            while end == -1 or pos + 3 > len(buf):
                if need >= size:
                    raise RuntimeError("BIGF anomaly re-read past archive")
                need = min(size, need * 2)
                buf = fetch(base, base + need - 1)
                end = buf.find(b'\x00', pos)
            pos += 3
            end = buf.find(b'\x00', pos)
            while end == -1:
                if need >= size:
                    raise RuntimeError("BIGF anomaly name past archive")
                need = min(size, need * 2)
                buf = fetch(base, base + need - 1)
                end = buf.find(b'\x00', pos)
            name = buf[pos:end].decode('latin1')
            pos = end + 1
        entries.append({"name": name, "off": off, "size": sz})
    return {"count": count, "total": total, "entries": entries}


def main():
    from concurrent.futures import ThreadPoolExecutor
    files = walk()
    print(f"ISO files: {len(files)}", file=sys.stderr)
    json.dump({"iso_files": files, "viv": {}}, open(sys.argv[1], 'w'), indent=1)
    vivs = [f for f in files if f["path"].upper().endswith('.VIV')]
    viv = {}
    def one(f):
        try:
            r = bigf_entries(f["lba"], f["size"])
            print(f"{f['path']}: {r['count']} entries", file=sys.stderr, flush=True)
            return f["path"], r
        except Exception as e:
            print(f"{f['path']}: ERROR {e}", file=sys.stderr, flush=True)
            return f["path"], {"error": str(e)}
    with ThreadPoolExecutor(max_workers=3) as ex:
        for path, r in ex.map(one, vivs):
            viv[path] = r
            json.dump({"iso_files": files, "viv": viv}, open(sys.argv[1], 'w'), indent=1)
    print(f"wrote {sys.argv[1]}", file=sys.stderr)


if __name__ == '__main__':
    main()
