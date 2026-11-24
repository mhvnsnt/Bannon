#!/usr/bin/env python3
"""chain_clips.py — concatenate consecutive Bannon clip JSONs (multi-anim
moves: base -> loop -> finish) into one clip JSON with continuous time.

Usage: chain_clips.py out.json in1.json [in2.json ...] [--loop N]
  --loop N repeats the LAST input N extra times (for hold loops).
First key of each chained clip after the first is dropped (it duplicates the
previous clip's last pose at the seam).
"""
import argparse
import json
import sys


def main():
    p = argparse.ArgumentParser()
    p.add_argument("out")
    p.add_argument("inputs", nargs="+")
    p.add_argument("--loop", type=int, default=0,
                   help="repeat the last input this many extra times")
    args = p.parse_args()
    inputs = list(args.inputs)
    for _ in range(args.loop):
        inputs.append(args.inputs[-1])
    keys = []
    t_off = 0.0
    meta = None
    for i, path in enumerate(inputs):
        with open(path) as f:
            d = json.load(f)
        if meta is None:
            meta = {k: v for k, v in d.items() if k not in ("keys", "dur")}
            meta["_chained_from"] = []
        meta["_chained_from"].append(path)
        ks = d["keys"]
        if i > 0:
            ks = ks[1:]  # drop seam-duplicate first key
        for k in ks:
            keys.append({"t": round(k["t"] + t_off, 4), "pose": k["pose"]})
        t_off = keys[-1]["t"] + (1.0 / 60.0)
    out = {"dur": round(keys[-1]["t"] + 1.0 / 60.0, 4), "keys": keys}
    out.update(meta)
    with open(args.out, "w") as f:
        json.dump(out, f)
    print(f"chained {len(inputs)} clips -> {args.out}: "
          f"{len(keys)} keys, {out['dur']:.2f}s")


if __name__ == "__main__":
    main()
