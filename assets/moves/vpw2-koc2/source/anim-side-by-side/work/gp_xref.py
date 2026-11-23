#!/usr/bin/env python3
"""Find gp-relative accesses to a given absolute address in SLPM_656.02 .text.

$gp = 0x3EAA70 (from .reginfo ri_gp_value).
"""
import struct
import sys

ELF = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/iso/SLPM_656.02"
TEXT_OFF, TEXT_VA, TEXT_SZ = 0x1000, 0x100000, 0x222A74
GP = 0x3EAA70

LOAD_OPS = {0x20: "lb", 0x21: "lh", 0x23: "lw", 0x24: "lbu", 0x25: "lhu",
            0x37: "ld", 0x26: "lwr", 0x22: "lwl"}
STORE_OPS = {0x28: "sb", 0x29: "sh", 0x2B: "sw", 0x3F: "sd", 0x2E: "swr",
             0x2A: "swl"}


def scan(targets):
    targets = set(targets)
    d = open(ELF, "rb").read()
    n = TEXT_SZ // 4
    words = struct.unpack_from(f"<{n}I", d, TEXT_OFF)
    hits = []
    for i, w in enumerate(words):
        op = w >> 26
        rs = (w >> 21) & 0x1F
        if rs != 28:
            continue
        imm = w & 0xFFFF
        imm = imm - 0x10000 if imm >= 0x8000 else imm
        addr = GP + imm
        if addr in targets:
            va = TEXT_VA + i * 4
            rt = (w >> 16) & 0x1F
            name = LOAD_OPS.get(op) or STORE_OPS.get(op) or f"op{op:02x}"
            hits.append((va, addr, name, rt))
    return hits


if __name__ == "__main__":
    targets = [int(x, 0) for x in sys.argv[1:]]
    for va, addr, name, rt in scan(targets):
        print(f"0x{va:08x}: {name} ${rt}, {addr - GP:+#x}($gp)  ; 0x{addr:08x}")
