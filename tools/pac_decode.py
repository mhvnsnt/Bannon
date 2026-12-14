#!/usr/bin/env python3
"""Headless WWE 2K (Yuke's) .pac decoder -- pure Python, Linux/Actions ready.

Format reference (container/compression layouts, little-endian):
  WrestleMINUS by Pozzum (MIT) -- https://github.com/pozzum/WrestleMINUS
    PackageInformation.vb  : HSPC / SHDC / EPK8 / EPAC / PACH table layouts
    PackUnpack.vb          : ZLIB / BPE / OODL header layouts
  BPE block algorithm is Philip Gage's byte-pair encoding (1994), as used
  by Yuke's (unrrbpe / YukesBPE); reimplemented here from the algorithm.
  OODL payload is Oodle Kraken; decoded via the optional PyPI package
  `kraken-decompressor` (decompress(src, dst_len)) when installed, else
  the raw .oodl leaf is kept and flagged in the manifest -- never faked.

Usage:
  pac_decode.py --manifest PAC-MANIFEST.tsv --repo repo --out decoded \
      [--limit N] [--summary-json out/summary.json]
  pac_decode.py file.pac [file2.pac ...] --out decoded

Exit codes: 0 = every input produced >=1 decoded leaf and no hard error;
2 = some input produced nothing / unknown top-level magic; 1 = usage/IO.
Partial leaves (e.g. OODL without kraken) are counted in the summary and
manifest status column; they do not silently pass as decoded.
"""
import argparse, hashlib, json, os, re, struct, sys, zlib

MAX_DEPTH = 8
MAX_LEAF = 512 * 1024 * 1024          # sanity cap per decompressed leaf
CONTAINERS = {b"HSPC", b"SHDC", b"EPK8", b"EPAC", b"PACH"}
EXT = {b"YOBJ": ".yobj", b"JBOY": ".yobj", b"0FOP": ".0fop", b"YANM": ".yanm",
       b"DDS ": ".dds", b"NIBJ": ".nibj", b"VMUM": ".vmum", b"SHDC": ".shdc",
       b"HSPC": ".pac", b"EPK8": ".pac", b"EPAC": ".pac", b"PACH": ".pach"}

try:
    from kraken_decompressor import decompress as _kraken
    HAVE_KRAKEN = True
except Exception:
    _kraken = None
    HAVE_KRAKEN = False


def u16(b, o): return struct.unpack_from("<H", b, o)[0]
def u32(b, o): return struct.unpack_from("<I", b, o)[0]
def u64(b, o): return struct.unpack_from("<Q", b, o)[0]


def magic(b):
    return bytes(b[:4]) if len(b) >= 4 else b""


def is_bpe(b):
    return len(b) >= 16 and b[:3] == b"BPE"


# ---------------------------------------------------------------- BPE (Gage)
def bpe_decompress(data):
    """data = payload after the 16-byte 'BPE ' header. Returns bytes."""
    left = bytearray(256)
    right = bytearray(256)
    stack = bytearray()
    out = bytearray()
    pos, n = 0, len(data)
    while pos < n:
        i = 0
        while i < 256:
            if pos >= n:
                break
            c = data[pos]; pos += 1
            if c > 127:
                c -= 127
                while c > 0 and i < 256:
                    left[i] = i; c -= 1; i += 1
            c += 1
            while c > 0 and i < 256:
                if pos >= n:
                    break
                v = data[pos]; pos += 1
                left[i] = v
                if i != v:
                    if pos >= n:
                        break
                    right[i] = data[pos]; pos += 1
                c -= 1; i += 1
        if pos + 2 > n:
            break
        size = data[pos] | (data[pos + 1] << 8); pos += 2
        while size or stack:
            if stack:
                v = stack.pop()
            else:
                if pos >= n:
                    break
                v = data[pos]; pos += 1; size -= 1
            c = left[v]
            if v == c:
                out.append(v)
                if len(out) > MAX_LEAF:
                    raise ValueError("BPE output exceeds cap")
            else:
                stack.append(right[v])
                stack.append(c)
    return bytes(out)


# ------------------------------------------------------------ decompressors
def try_decompress(b):
    """Return (kind, bytes_or_None, status). kind None => not compressed."""
    m = magic(b)
    if m == b"ZLIB" and len(b) >= 16:
        comp, raw_len = u32(b, 8), u32(b, 12)
        if raw_len > MAX_LEAF:
            return "ZLIB", None, "zlib-too-large"
        try:
            out = zlib.decompress(bytes(b[16:16 + comp]))
        except Exception as e:
            return "ZLIB", None, f"zlib-fail:{e.__class__.__name__}"
        if len(out) != raw_len:
            return "ZLIB", out, f"zlib-len-mismatch:{len(out)}!={raw_len}"
        return "ZLIB", out, "ok"
    if is_bpe(b):
        comp, raw_len = u32(b, 8), u32(b, 12)
        if raw_len > MAX_LEAF:
            return "BPE", None, "bpe-too-large"
        try:
            out = bpe_decompress(bytes(b[16:16 + comp]) if comp else bytes(b[16:]))
        except Exception as e:
            return "BPE", None, f"bpe-fail:{e.__class__.__name__}"
        if len(out) < raw_len:            # Yuke's pads output with zeros
            out = out + b"\x00" * (raw_len - len(out))
        return "BPE", out[:raw_len] if raw_len else out, "ok"
    if m == b"OODL" and len(b) >= 0x18:
        raw_len, comp = u32(b, 0x10), u32(b, 0x14)   # OODL v6 (2K19)
        if comp == 0 or comp > len(b) - 0x18:
            comp = len(b) - 0x18
        if raw_len > MAX_LEAF:
            return "OODL", None, "oodl-too-large"
        if not HAVE_KRAKEN:
            return "OODL", None, "oodl-kraken-unavailable"
        try:
            out = _kraken(bytes(b[0x18:0x18 + comp]), raw_len)
        except Exception as e:
            return "OODL", None, f"oodl-fail:{e.__class__.__name__}"
        if len(out) != raw_len:
            return "OODL", bytes(out), f"oodl-len-mismatch:{len(out)}!={raw_len}"
        return "OODL", bytes(out), "ok"
    return None, None, ""


# ---------------------------------------------------------------- containers
def children(b):
    """Yield (name, offset, length) for a container, or None if not one.
    Raises ValueError on a recognised-but-malformed table."""
    m = magic(b)
    if m == b"HSPC":
        if len(b) < 0x40:
            raise ValueError("HSPC too small")
        count = u32(b, 0x38)
        name_len = u32(b, 0x18)
        table = name_len - (name_len % 0x800) + 0x1000
        if count > 100000 or table + count * 0xC > len(b):
            raise ValueError(f"HSPC bad table count={count} table={table:#x}")
        for i in range(count):
            name = b[0x800 + i * 0x14:0x800 + i * 0x14 + 8].hex().upper()
            off = u32(b, table + i * 0xC) * 0x800
            length = u32(b, table + i * 0xC + 4) * 0x100
            yield name, off, length
        foot = u32(b, 0x3C) + 0x2000       # trailing FileNames ZLIB block
        if 0 < foot < len(b):
            yield "FileNames", foot, min(0x800, len(b) - foot)
    elif m == b"SHDC":
        if len(b) < 0x24:
            raise ValueError("SHDC too small")
        htype, info_len = u32(b, 0xC), u32(b, 0x20)
        if htype == 1:
            info = u32(b, 0x1C)
        elif htype == 0x10:
            t = u32(b, 0x18)
            info = (t + (-t % 0x10)) + 0x40 + 0x10
        elif htype == 0x800:
            info = u32(b, 0x1C) * 0x800
        else:
            raise ValueError(f"SHDC unknown header type {htype:#x}")
        count = info_len // 0x10
        if count > 100000 or info + count * 0x10 > len(b):
            raise ValueError(f"SHDC bad table count={count} info={info:#x}")
        for i in range(count):
            e = info + i * 0x10
            name_id = u32(b, e)
            if name_id == 0xFFFFFFFF:
                continue
            yield f"{name_id:04X}", u32(b, e + 4), u64(b, e + 8)
    elif m in (b"EPK8", b"EPAC"):
        eight = m == b"EPK8"
        header_len = u32(b, 4)
        idx = 0
        while idx < header_len - 1:
            base = 0x800 + idx
            if base + 0xC > len(b):
                raise ValueError("EPK8/EPAC directory table overruns file")
            dname = b[base:base + 4].decode("latin1")
            count = u16(b, base + 4) // (4 if eight else 3)
            idx += 0xC
            for _ in range(count):
                e = 0x800 + idx
                if eight:
                    name = b[e:e + 8].decode("latin1")
                    off, length = u32(b, e + 8) * 0x800 + 0x4000, u32(b, e + 12) * 0x100
                    idx += 0x10
                else:
                    name = b[e:e + 4].decode("latin1")
                    off, length = u32(b, e + 4) * 0x800 + 0x4000, u32(b, e + 8) * 0x100
                    idx += 0xC
                yield f"{dname.strip()}/{name.strip()}", off, length
    elif m == b"PACH":
        count = u32(b, 4)
        if count > 100000 or 8 + count * 0xC > len(b):
            raise ValueError(f"PACH bad count={count}")
        for i in range(count):
            e = 8 + i * 0xC
            yield (f"{u32(b, e):04X}",
                   u32(b, e + 4) + 8 + count * 0xC, u32(b, e + 8))
    else:
        return None


def sanitize(name):
    name = name.replace("\\", "/").strip()
    parts = [re.sub(r"[^A-Za-z0-9._-]", "_", p) for p in name.split("/")]
    parts = [p for p in parts if p not in ("", ".", "..")]
    return "/".join(parts) or "unnamed"


class Decoder:
    def __init__(self, out_root):
        self.out_root = out_root
        self.rows = []          # manifest rows (dicts)
        self.used = set()
        self.stats = {"leaves": 0, "decoded_leaves": 0, "raw_leaves": 0,
                      "containers": 0, "decompressed": 0, "partial": 0,
                      "errors": 0, "magics": {}}

    def write_leaf(self, src, inner, data, status, decoded):
        rel = sanitize(inner)
        if "." not in os.path.basename(rel):
            rel += EXT.get(magic(data), ".bin")
        base, cand, k = rel, rel, 2
        while cand in self.used:
            stem, dot, ext = base.rpartition(".")
            cand = f"{stem}__{k}.{ext}" if dot else f"{base}__{k}"
            k += 1
        self.used.add(cand)
        path = os.path.join(self.out_root, cand)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as fh:
            fh.write(data)
        self.rows.append({
            "source": src, "inner": inner, "output": cand,
            "magic": magic(data).decode("latin1").strip() or "-",
            "bytes": len(data),
            "sha256": hashlib.sha256(data).hexdigest(),
            "status": status})
        self.stats["leaves"] += 1
        self.stats["decoded_leaves" if decoded else "raw_leaves"] += 1
        if status != "ok":
            self.stats["partial"] += 1

    def decode(self, src, inner, data, depth=0):
        """Returns number of leaves produced under this node."""
        m = magic(data)
        key = m.decode("latin1").strip() or "(empty)"
        if depth == 0:
            self.stats["magics"][key] = self.stats["magics"].get(key, 0) + 1
        if depth > MAX_DEPTH:
            self.write_leaf(src, inner, data, "depth-cap-raw", False)
            return 1
        kind, out, status = try_decompress(data)
        if kind is not None:
            if out is None:                       # keep raw, flag loudly
                self.write_leaf(src, inner + "." + kind.lower(), data,
                                status, False)
                return 1
            self.stats["decompressed"] += 1
            before = self.stats["leaves"]
            self.decode(src, inner, out, depth + 1)
            if status != "ok":                    # length mismatch etc.
                for r in self.rows[-(self.stats["leaves"] - before):]:
                    if r["status"] == "ok":
                        r["status"] = status
            return self.stats["leaves"] - before
        if m in CONTAINERS:
            try:
                kids = list(children(data))
            except Exception as e:
                self.stats["errors"] += 1
                self.write_leaf(src, inner, data,
                                f"container-error:{e}", False)
                return 1
            self.stats["containers"] += 1
            total = 0
            for name, off, length in kids:
                if off >= len(data) or length == 0:
                    self.rows.append({
                        "source": src, "inner": f"{inner}/{name}",
                        "output": "-", "magic": "-", "bytes": 0,
                        "sha256": "-", "status": "entry-out-of-bounds"})
                    self.stats["partial"] += 1
                    continue
                total += self.decode(src, f"{inner}/{name}",
                                     data[off:off + length], depth + 1)
            if total == 0:
                self.write_leaf(src, inner, data, "container-empty-raw", False)
                return 1
            return total
        self.write_leaf(src, inner, data, "ok", depth > 0)
        return 1


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("files", nargs="*", help=".pac files to decode")
    ap.add_argument("--manifest", help="PAC-MANIFEST.tsv (path column first)")
    ap.add_argument("--repo", default=".", help="prefix for manifest paths")
    ap.add_argument("--out", required=True, help="output directory")
    ap.add_argument("--limit", type=int, default=0, help="decode only first N")
    ap.add_argument("--offset", type=int, default=0)
    ap.add_argument("--allow-failed", action="store_true")
    ap.add_argument("--summary-json", help="write run summary JSON here")
    a = ap.parse_args(argv)

    inputs = list(a.files)
    if a.manifest:
        with open(a.manifest) as fh:
            lines = [l.rstrip("\n") for l in fh if l.strip()]
        for line in lines[1:]:                    # skip header
            inputs.append(os.path.join(a.repo, line.split("\t")[0]))
    inputs = inputs[a.offset:a.offset + a.limit] if a.limit else inputs[a.offset:]
    if not inputs:
        print("FATAL: no input .pac files", file=sys.stderr)
        return 1

    os.makedirs(a.out, exist_ok=True)
    dec = Decoder(a.out)
    failed_inputs = []
    for path in inputs:
        try:
            with open(path, "rb") as fh:
                data = fh.read()
        except OSError as e:
            print(f"FATAL: cannot read {path}: {e}", file=sys.stderr)
            failed_inputs.append(path)
            continue
        stem = os.path.splitext(os.path.basename(path))[0]
        before = dec.stats["leaves"]
        dec.decode(path, stem, data)
        produced = dec.stats["leaves"] - before
        top = magic(data)
        unknown_top = top not in CONTAINERS and try_decompress(data)[0] is None
        print(f"{path}: magic={top!r} leaves={produced}")
        if produced == 0 or unknown_top:
            failed_inputs.append(path)

    man = os.path.join(a.out, "DECODED-MANIFEST.tsv")
    with open(man, "w") as fh:
        fh.write("source\tinner\toutput\tmagic\tbytes\tsha256\tstatus\n")
        for r in dec.rows:
            fh.write("\t".join(str(r[k]) for k in
                     ("source", "inner", "output", "magic", "bytes",
                      "sha256", "status")) + "\n")
    summary = {"inputs": len(inputs), "failed_inputs": failed_inputs,
               "have_kraken": HAVE_KRAKEN, **dec.stats}
    print(json.dumps(summary, indent=2))
    if a.summary_json:
        os.makedirs(os.path.dirname(a.summary_json) or ".", exist_ok=True)
        with open(a.summary_json, "w") as fh:
            json.dump(summary, fh, indent=2)
    if failed_inputs and not a.allow_failed:
        print(f"FATAL: {len(failed_inputs)} input(s) produced no decoded "
              f"container content (unknown magic or empty): "
              f"{failed_inputs[:5]}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
