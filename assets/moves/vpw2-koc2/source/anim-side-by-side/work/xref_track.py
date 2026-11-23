#!/usr/bin/env python3
"""Register-tracking xref scan for SLPM_656.02 .text.

Tracks lui values per register across the whole .text in one pass,
resolving lui+addiu/ori/daddiu and lui+lw/sw address computations.
Faster and more complete than the 2-instruction window scan.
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


def scan(targets, also_mem=False):
    """Return list of (va, target, kind, reg) for lui-based refs to targets."""
    targets = set(targets)
    words = load_words()
    vals = {}  # reg -> (value, lui_va)
    hits = []
    for i, w in enumerate(words):
        va = TEXT_VA + i * 4
        op = w >> 26
        rs = (w >> 21) & 0x1F
        rt = (w >> 16) & 0x1F
        rd = (w >> 11) & 0x1F
        imm = w & 0xFFFF
        if op == 0x0F:  # lui
            vals[rt] = ((imm << 16) & 0xFFFFFFFF, va)
            continue
        if op in (0x09, 0x08, 0x0D, 0x0C, 0x0A):  # addiu, addi, ori, andi, slti
            if rs in vals:
                base, lui_va = vals[rs]
                if op in (0x0D, 0x0C):
                    tgt = base | imm if op == 0x0D else base & imm
                else:
                    tgt = (base + sext16(imm)) & 0xFFFFFFFF
                if tgt in targets:
                    hits.append((lui_va, tgt, "lui+alu", rt))
                vals[rt] = (tgt, lui_va)
            else:
                vals.pop(rt, None)
            continue
        if op == 0x19:  # daddiu (MIPS III: opcode 0x19)
            if rs in vals:
                base, lui_va = vals[rs]
                tgt = (base + sext16(imm)) & 0xFFFFFFFF
                if tgt in targets:
                    hits.append((lui_va, tgt, "lui+daddiu", rt))
                vals[rt] = (tgt, lui_va)
            else:
                vals.pop(rt, None)
            continue
        if op in (0x23, 0x20, 0x21, 0x24, 0x25, 0x37, 0x26, 0x27):  # loads
            # lw/lb/lh/lbu/lhu/ld/lwr/lwl: address = vals[rs]+imm
            if also_mem and rs in vals:
                base, lui_va = vals[rs]
                tgt = (base + sext16(imm)) & 0xFFFFFFFF
                if tgt in targets:
                    hits.append((lui_va, tgt, "lui+load", rt))
            vals.pop(rt, None)
            continue
        if op == 0x00:  # SPECIAL: rd = f(rs, rt)
            funct = w & 0x3F
            if funct in (0x21, 0x20, 0x25, 0x24, 0x2A, 0x2B, 0x00, 0x02, 0x03,
                         0x2C, 0x2D):
                # addu/add/or/and/slt/sltu/sll/srl/sra/daddu/dsubu
                if funct in (0x21, 0x20, 0x2C) and rs in vals and rt == 0:
                    vals[rd] = vals[rs]
                elif funct == 0x25 and rs in vals and rt == 0:
                    vals[rd] = vals[rs]  # or with $zero = move
                else:
                    vals.pop(rd, None)
            elif funct in (0x08, 0x09):  # jr/jalr: clear all (function boundary-ish)
                vals.clear()
            continue
        if op in (0x03, 0x02):  # jal/j: clear (conservative across calls)
            vals.clear()
            continue
        if op in (0x2B, 0x28, 0x29, 0x3F, 0x2E, 0x2F):  # stores: no reg write
            continue
        # other I-type with rt dest: invalidate
        if op in (0x0E, 0x0B, 0x22, 0x1E, 0x1F):
            vals.pop(rt, None)
    return hits


if __name__ == "__main__":
    targets = [int(x, 0) for x in sys.argv[1:]]
    for va, tgt, kind, reg in scan(targets, also_mem=True):
        print(f"0x{va:08x}: -> 0x{tgt:08x} [{kind}] reg ${reg}")
