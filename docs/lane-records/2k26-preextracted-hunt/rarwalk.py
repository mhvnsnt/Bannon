import struct, urllib.request, urllib.parse, sys
from collections import Counter

def fetch(url, start, end):
    req = urllib.request.Request(url, headers={'Range': f'bytes={start}-{end}', 'User-Agent': 'Mozilla/5.0'})
    with urllib.request.urlopen(req, timeout=25) as r:
        return r.read()

def varint(buf, p):
    v = 0; s = 0
    while True:
        b = buf[p]; p += 1
        v |= (b & 0x7f) << s
        if not (b & 0x80): break
        s += 7
    return v, p

def walk_rar(url, size):
    name = urllib.parse.unquote(url.split('/')[-1])
    print('===', name, flush=True)
    try:
        head = fetch(url, 0, 63)
    except Exception as e:
        print('  ERROR fetching:', e, flush=True); return
    if head[:8] == b'Rar!\x1a\x07\x01\x00':
        fmt = 5; pos = 8
    elif head[:7] == b'Rar!\x1a\x07\x00':
        fmt = 4; pos = 7
    else:
        print('  [not a RAR signature:', head[:8], ']', flush=True); return
    print('  format: RAR%d' % fmt, flush=True)
    counts = Counter(); mcds = []; others = []
    n = 0
    while pos < size and n < 500:
        try:
            buf = fetch(url, pos, min(pos + 8191, size - 1))
        except Exception as e:
            print('  ERROR at', pos, e, flush=True); break
        if fmt == 5:
            if len(buf) < 4: break
            hsize, p = varint(buf, 4)
            hsize_len = p - 4
            htype, p = varint(buf, p)
            hflags, p = varint(buf, p)
            # RAR5 header_size EXCLUDES the size varint itself and the CRC
            hdr_end = pos + 4 + hsize_len + hsize
            if htype not in (1, 2, 3, 4, 5) or hsize > 1000000:
                print(f'  [parse desync at {pos}: type={htype} hsize={hsize}]', flush=True)
                break
            if htype == 5:
                break
            if htype == 2:
                extra_size, p = varint(buf, p)
                data_size, p = varint(buf, p)
                fflags, p = varint(buf, p)
                unp_size, p = varint(buf, p)
                attrs, p = varint(buf, p)
                if fflags & 0x0002: p += 4
                if fflags & 0x0004: p += 4
                comp, p = varint(buf, p)
                host, p = varint(buf, p)
                nlen, p = varint(buf, p)
                fname = buf[p:p+nlen].decode('utf-8', 'replace')
                isdir = bool(fflags & 0x0001)
                n += 1
                if not isdir:
                    ext = fname.rsplit('.', 1)[-1].lower() if '.' in fname else '(noext)'
                    counts[ext] += 1
                    if ext == 'mcd': mcds.append((unp_size, fname))
                    elif ext != 'dds': others.append((unp_size, fname))
                pos = hdr_end + data_size
            else:
                pos = hdr_end
        else:
            if len(buf) < 7: break
            htype = buf[2]
            hflags, hsize = struct.unpack('<HH', buf[3:7])
            if hsize < 7: break
            if htype == 0x7B:
                break
            if htype == 0x74:
                pack, unp = struct.unpack('<II', buf[7:15])
                nlen = struct.unpack('<H', buf[26:28])[0]
                p = 32
                if hflags & 0x8000:
                    p += 8
                fname = buf[p:p+nlen].decode('utf-8', 'replace')
                n += 1
                if not fname.endswith('/') and not fname.endswith('\\'):
                    ext = fname.rsplit('.', 1)[-1].lower() if '.' in fname else '(noext)'
                    counts[ext] += 1
                    if ext == 'mcd': mcds.append((unp, fname))
                    elif ext != 'dds': others.append((unp, fname))
                pos = pos + hsize + pack
            else:
                pos = pos + hsize
    print(f'  entries: {n} | by ext: {dict(counts)}', flush=True)
    for s, f in mcds: print(f'  MCD {s:>10}  {f}', flush=True)
    for s, f in others[:40]: print(f'  {s:>14}  {f}', flush=True)
    if len(others) > 40: print(f'  ... +{len(others)-40} more non-dds files', flush=True)

B = 'https://archive.org/download/'
items = [
 ('hornswoggle-2-k-26', 'Hornswoggle 2K26.rar', 33814968),
 ('billy-chuck-rico-2-k-26', 'Billy, Chuck & Rico 2K26.rar', 80756072),
 ('1371-cm-punk', '1371_CM_Punk.rar', 53081093),
 ('279-sheamus-2019', '279_Sheamus_2019.rar', 43528079),
 ('xxx-kenny-omega', 'XXX_Kenny_Omega.rar', 47193963),
 ('wednesday-addams-2k-26', 'WednesdayAddams2k26.rar', 21644897),
 ('liv-morgan-dirt', 'LIV MORGAN (DIRT).rar', 82296792),
 ('ted-dibiase-jr', 'Ted Dibiase JR.rar', 30780271),
 ('grix-rhett-titus', 'Grix - Rhett Titus.rar', 68755824),
 ('grix-all-in-18-more', "Grix - All In '18  (+More).rar", 221852490),
 ('scottish-warrior-pack', 'SCOTTISH WARRIOR PACK.rar', 521455842),
 ('the-visionary-pack', 'THE VISIONARY PACK.rar', 266920331),
 ('tc-2026-r-f', 'TC2026 rF.rar', 355008777),
]
only = sys.argv[1:] if len(sys.argv) > 1 else None
for ident, fn, size in items:
    if only and ident not in only:
        continue
    walk_rar(B + ident + '/' + urllib.parse.quote(fn), size)
print('DONE', flush=True)
