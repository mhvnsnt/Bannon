# Probe v3 (generalized) — FreeArc directory/footer brute-force
# Usage on VM: python3 - <path> with this script on stdin (heredoc), NO disk writes.
# Finds ArC descriptors dynamically; brute-forces LZMA decompression of the
# directory block (must contain "bakedfile") and footer block.
import lzma
import sys

path = sys.argv[1]
with open(path, "rb") as f:
    f.seek(-16384, 2)
    tail = f.read()

pat = b"ArC\x01"
offs = []
start = 0
while True:
    i = tail.find(pat, start)
    if i < 0:
        break
    offs.append(i)
    start = i + 1

print("FILE:", path)
print("ArC offsets in last 16KB:", offs)
info = {}
for o in offs:
    typ = tail[o + 4]
    end = tail.find(b"\x00", o + 5)
    method = tail[o + 5:end]
    print("  offset %d type %d method %r data-start %d" % (o, typ, method, end + 1))
    info[o] = (typ, end + 1)

if len(offs) < 2:
    print("FEWER THAN 2 DESCRIPTORS - cannot derive regions")
    sys.exit(0)

dir_desc = offs[-2]
foot_desc = offs[-1]
dir_meth_end = info[dir_desc][1]
print("dir_desc=%d foot_desc=%d dir_method_ends=%d" % (dir_desc, foot_desc, dir_meth_end))


def try_raw(data, ds, lc=3, lp=0, pb=2):
    try:
        d = lzma.LZMADecompressor(format=lzma.FORMAT_RAW, filters=[{"id": lzma.FILTER_LZMA1, "dict_size": ds, "lc": lc, "lp": lp, "pb": pb}])
        out = d.decompress(data)
        return out, d.eof
    except Exception:
        return None, False


def try_alone(data):
    try:
        d = lzma.LZMADecompressor(format=lzma.FORMAT_ALONE)
        out = d.decompress(data)
        return out, d.eof
    except Exception:
        return None, False


def try_raw2(data, ds):
    try:
        d = lzma.LZMADecompressor(format=lzma.FORMAT_RAW, filters=[{"id": lzma.FILTER_LZMA2, "dict_size": ds}])
        out = d.decompress(data)
        return out, d.eof
    except Exception:
        return None, False


SKIPS = (0, 4, 5, 9, 13)

print("=== PHASE A: DIRECTORY whole-slice (ends dir_desc, dir_desc-8) ===")
hits = 0
for end in (dir_desc, dir_desc - 8):
    for start in range(max(0, end - 2000), end - 20):
        for skip in SKIPS:
            data = tail[start + skip:end]
            if not data:
                continue
            if data[:1] == b"\x5d":
                out, eof = try_alone(data)
                if out and b"bakedfile" in out:
                    print("DIR-ALONE HIT start %d skip %d end %d outlen %d eof %s" % (start, skip, end, len(out), eof))
                    print("  OUT:", out[:900])
                    hits += 1
            for ds in (1 << 20, 8 << 20):
                out, eof = try_raw(data, ds)
                if out and b"bakedfile" in out:
                    print("DIR-RAW HIT start %d skip %d end %d dict %d outlen %d eof %s" % (start, skip, end, ds, len(out), eof))
                    print("  OUT:", out[:900])
                    hits += 1
                    break
            if hits >= 2:
                break
        if hits >= 2:
            break
    if hits >= 2:
        break
if not hits:
    print("DIR-A: no hit")

print("=== PHASE A: FOOTER whole-slice (ends foot_desc, foot_desc-4) ===")
hits = 0
for end in (foot_desc, foot_desc - 4):
    for start in range(max(0, end - 500), end - 20):
        for skip in SKIPS:
            data = tail[start + skip:end]
            if not data:
                continue
            for ds in (1 << 20, 8 << 20):
                out, eof = try_raw(data, ds)
                if out and (b"lzma" in out or (eof and len(out) > 25)):
                    print("FOOT-RAW HIT start %d skip %d end %d dict %d outlen %d eof %s" % (start, skip, end, ds, len(out), eof))
                    print("  OUT:", out[:900])
                    hits += 1
                    break
            if hits >= 2:
                break
        if hits >= 2:
            break
    if hits >= 2:
        break
if not hits:
    print("FOOT-A: no hit")

print("=== PHASE B: DIRECTORY incremental feed (last 500 bytes before dir_desc) ===")
hits = 0
for start in range(max(0, dir_desc - 500), dir_desc - 20, 8):
    for skip in SKIPS:
        try:
            d = lzma.LZMADecompressor(format=lzma.FORMAT_RAW, filters=[{"id": lzma.FILTER_LZMA1, "dict_size": 1 << 20, "lc": 3, "lp": 0, "pb": 2}])
            acc = b""
            data = tail[start + skip:dir_desc]
            for i in range(0, len(data), 64):
                try:
                    acc += d.decompress(data[i:i + 64])
                except Exception:
                    break
                if b"bakedfile" in acc:
                    break
            if b"bakedfile" in acc:
                print("DIR-INCR HIT start %d skip %d acclen %d" % (start, skip, len(acc)))
                print("  OUT:", acc[:900])
                hits += 1
        except Exception:
            pass
        if hits >= 2:
            break
    if hits >= 2:
        break
if not hits:
    print("DIR-B: no hit")

print("=== PHASE B: FOOTER incremental feed (post dir-method to foot_desc) ===")
hits = 0
for start in range(dir_meth_end, foot_desc - 20, 4):
    for skip in SKIPS:
        try:
            d = lzma.LZMADecompressor(format=lzma.FORMAT_RAW, filters=[{"id": lzma.FILTER_LZMA1, "dict_size": 1 << 20, "lc": 3, "lp": 0, "pb": 2}])
            acc = b""
            data = tail[start + skip:foot_desc]
            for i in range(0, len(data), 32):
                try:
                    acc += d.decompress(data[i:i + 32])
                except Exception:
                    break
                if b"lzma" in acc:
                    break
            if b"lzma" in acc or (acc and len(acc) > 25):
                print("FOOT-INCR HIT start %d skip %d acclen %d" % (start, skip, len(acc)))
                print("  OUT:", acc[:900])
                hits += 1
        except Exception:
            pass
        if hits >= 2:
            break
    if hits >= 2:
        break
if not hits:
    print("FOOT-B: no hit")

print("=== PHASE D: lc/pb variants on likely directory region ===")
hits = 0
for start in range(max(0, dir_desc - 600), dir_desc - 20, 4):
    for (lc, lp, pb) in ((3, 0, 0), (4, 0, 2), (3, 1, 2)):
        out, eof = try_raw(tail[start:dir_desc], 1 << 20, lc, lp, pb)
        if out and b"bakedfile" in out:
            print("DIR-VAR HIT start %d lc %d lp %d pb %d outlen %d" % (start, lc, lp, pb, len(out)))
            print("  OUT:", out[:900])
            hits += 1
            break
    if hits >= 2:
        break
if not hits:
    print("DIR-D: no hit")

print("=== PHASE C: LZMA2 spot checks ===")
for (s, e, lbl) in [(dir_meth_end, foot_desc, "post-method"), (dir_desc - 100, dir_desc, "dir-100"), (dir_desc - 200, dir_desc, "dir-200"), (dir_desc - 400, dir_desc, "dir-400")]:
    out, eof = try_raw2(tail[s:e], 1 << 20)
    print(lbl, "LZMA2:", ("OK len %d eof %s" % (len(out), eof)) if out else "fail", out[:200] if out else "")
print("=== PROBE V3 DONE ===")
