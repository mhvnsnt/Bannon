#!/usr/bin/env python3
"""KoC2 move -> motion ID mapping via MoveBase (KC2FIRE.000 file 2006).

Chain (verified against SLPM_656.02 accessors 0x118F30/0x118F50/0x118F90/
0x118FC8/0x118FF0 and the data files):
  * 2008 move index (rosterdb moveset) + 591 = 2011 move index
    (file 2011 = file 2008's 3022 moves shifted by its 591-item group 0;
    verified by exact name matches).
  * MoveBase (file 2006): header u32 n0=121, n1=4209, n2=4209, n3=11787.
    table0 at +0x10: n0 x u32 [u16 group_size, u16 group_start].
    table1 at +0x10+n0*4: n1 x 8 bytes: [+0 u16 ?, +2 s8 motion_count,
      +4 u16 table2_index, +6 u16 table3_index].
    table2 at ...: n2 x 60 bytes (move params, not yet decoded).
    table3 at ...: n3 x u16 motion IDs.
  * MotionBase (file 2007): count 8330, 16-byte entries; entry i's motion
    data is MVS file i (BasicMotion i<3222, ExtraEditMotion 3222<=i<8330;
    ExtraMotion ids map to MVS file 8330+i on demand).
"""
import struct

BASE = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2fire000"


class MoveBase:
    def __init__(self, path=f"{BASE}/file02006.bin"):
        d = open(path, "rb").read()
        self.d = d
        n0, n1, n2, n3 = struct.unpack_from("<IIII", d, 0)
        self.n0, self.n1, self.n2, self.n3 = n0, n1, n2, n3
        self.t0 = 0x10
        self.t1 = self.t0 + n0 * 4
        self.t2 = self.t1 + n1 * 8
        self.t3 = self.t2 + n2 * 60
        assert self.t3 + n3 * 2 == len(d), (self.t3 + n3 * 2, len(d))

    def table0(self, g):
        size, start = struct.unpack_from("<HH", self.d, self.t0 + g * 4)
        return size, start

    def table1(self, move2011):
        b0, cnt, _pad, t2i, t3i = struct.unpack_from("<HbBHH", self.d,
                                                    self.t1 + move2011 * 8)
        return {"f0": b0, "count": cnt, "table2": t2i, "table3": t3i}

    def motions_for_move2011(self, move2011):
        t = self.table1(move2011)
        out = []
        for k in range(max(0, t["count"])):
            mid, = struct.unpack_from("<H", self.d, self.t3 + (t["table3"] + k) * 2)
            out.append(mid)
        return t, out

    def motions_for_move2008(self, move2008):
        return self.motions_for_move2011(move2008 + 591)


class MotionBase:
    def __init__(self, path=f"{BASE}/file02007.bin"):
        d = open(path, "rb").read()
        self.d = d
        self.count, = struct.unpack_from("<I", d, 0)

    def entry(self, i):
        ptr, a, b, c, e, f = struct.unpack_from("<IHHIHH", self.d, 16 + i * 16)
        return {"ptr": ptr, "f4": a, "f6": b, "f8": c, "fC": e, "fE": f}


def mvs_file_for_motion(motion_id, motion_type="basic"):
    """Map a MotionBase motion ID to an MVS file index.

    BasicMotion/ExtraEditMotion (loaded at init): MVS file == motion ID.
    ExtraMotion (on demand): MVS file == 8330 + motion ID.
    """
    if motion_type == "extra":
        return 8330 + motion_id
    return motion_id


if __name__ == "__main__":
    mb = MoveBase()
    print(f"MoveBase: n0={mb.n0} n1={mb.n1} n2={mb.n2} n3={mb.n3}")
    tests = [("German", 623), ("Powerbomb", 608), ("Powerbomb Whip", 2533),
             ("Body Slam", 2001), ("Camel Clutch", 899), ("STF", 860)]
    for name, m2008 in tests:
        t, motions = mb.motions_for_move2008(m2008)
        print(f"{name} (2008={m2008}, 2011={m2008+591}): table1={t} motions={motions}")
