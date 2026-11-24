#!/usr/bin/env python3
"""Fast raw-word xref scan for SLPM_656.02 .text.

Finds lui/addiu|ori pairs resolving to target vaddrs, plus jal targets.
Much faster than full capstone disassembly.
"""
import struct
import sys

ELF = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/iso/SLPM_656.02"
TEXT_OFF, TEXT_VA, TEXT_SZ = 0x1000, 0x100000, 0x222A74


def load_words():
    d = open(ELF, "rb").read()
    n = TEXT_SZ // 4
    return struct.unpack_from(f"<{n}I", d, TEXT_OFF)


def sext16(x):
    return x - 0x10000 if x >= 0x8000 else x


def find_xrefs(targets):
    targets = set(targets)
    words = load_words()
    hits = []
    for i, w in enumerate(words):
        op = w >> 26
        if op == 0x0F:  # lui
            rt = (w >> 16) & 0x1F
            hi = (w & 0xFFFF) << 16
            # look at next 2 instructions for addiu/ori/addi on same reg
            for j in (1, 2):
                if i + j >= len(words):
                    break
                w2 = words[i + j]
                op2 = w2 >> 26
                if op2 in (0x09, 0x08, 0x0D):  # addiu, addi, ori
                    rs2 = (w2 >> 21) & 0x1F
                    rt2 = (w2 >> 16) & 0x1F
                    if rs2 == rt:
                        imm = w2 & 0xFFFF
                        if op2 == 0x0D:
                            tgt = hi | imm
                        else:
                            tgt = (hi + sext16(imm)) & 0xFFFFFFFF
                        if tgt in targets:
                            hits.append((TEXT_VA + i * 4, tgt, rt2))
                        break
                    # different reg: keep looking one more
                elif op2 == 0x0F:
                    break  # another lui, stop
    return hits


def find_jal(target):
    """Find jal instructions calling `target`."""
    words = load_words()
    hits = []
    for i, w in enumerate(words):
        if (w >> 26) == 0x03:  # jal
            tgt = ((TEXT_VA + i * 4) & 0xF0000000) | ((w & 0x3FFFFFF) << 2)
            if tgt == target:
                hits.append(TEXT_VA + i * 4)
    return hits


def find_j(target):
    words = load_words()
    hits = []
    for i, w in enumerate(words):
        if (w >> 26) == 0x02:  # j
            tgt = ((TEXT_VA + i * 4) & 0xF0000000) | ((w & 0x3FFFFFF) << 2)
            if tgt == target:
                hits.append(TEXT_VA + i * 4)
    return hits


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "xref":
        targets = [int(x, 0) for x in sys.argv[2:]]
        for va, tgt, reg in find_xrefs(targets):
            print(f"0x{va:08x}: -> 0x{tgt:08x} (reg ${reg})")
    elif cmd == "jal":
        for va in find_jal(int(sys.argv[2], 0)):
            print(f"jal from 0x{va:08x}")
    elif cmd == "j":
        for va in find_j(int(sys.argv[2], 0)):
            print(f"j from 0x{va:08x}")
