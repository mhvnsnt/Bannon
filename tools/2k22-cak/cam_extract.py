#!/usr/bin/env python3
"""Compact CAMMoveData extractor: per record, only f0 (name str), f1 (move id),
f3 (u64), f4 (move id copy). Reuses the proven jsfb_dump.py walker (lane f,
PR #325) with recursion OFF, so output stays small.

Usage: python3 cam_extract.py <file.jsfb> <out.tsv>
TSV columns: index, name, f1, f3, f4
"""
import sys

sys.path.insert(0, "/data/2k/extracted")
import jsfb_dump as J


def main():
    src, out = sys.argv[1], sys.argv[2]
    d = open(src, "rb").read()
    root_off, fid, offs = J.root_info(d)
    vec_pos = root_off + offs[0]
    vec = vec_pos + J.u32(d, vec_pos)
    count = J.u32(d, vec)
    print(f"{src}: file_id={fid} count={count}")
    with open(out, "w") as f:
        f.write("index\tname\tf1\tf3\tf4\n")
        for i in range(count):
            epos = vec + 4 + 4 * i
            tpos = epos + J.u32(d, epos)
            try:
                _, _, olen, roffs = J.read_vtable(d, tpos)
            except Exception as e:
                f.write(f"{i}\t<ERR:{e}>\t\t\t\n")
                continue
            vals = {}
            for fi in (0, 1, 3, 4):
                if fi >= len(roffs) or roffs[fi] == 0:
                    vals[fi] = ""
                    continue
                v = J.read_field(d, tpos, roffs, olen, fi, roffs[fi], 0, 0,
                                 recurse=False)
                if isinstance(v, dict) and "str" in v:
                    vals[fi] = v["str"]
                elif isinstance(v, dict) and "i" in v:
                    vals[fi] = str(v["i"])
                elif isinstance(v, dict) and "raw" in v:
                    vals[fi] = "raw:" + v["raw"]
                else:
                    vals[fi] = ""
            name = str(vals[0] or "").replace("\t", " ").replace("\n", " ")
            f.write(f"{i}\t{name}\t{vals[1]}\t{vals[3]}\t{vals[4]}\n")
    print(f"wrote {out}")


if __name__ == "__main__":
    main()
