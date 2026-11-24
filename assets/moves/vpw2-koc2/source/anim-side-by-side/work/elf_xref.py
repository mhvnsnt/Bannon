#!/usr/bin/env python3
"""MIPS xref/disassembly helpers for KoC2 SLPM_656.02 (stripped, PS2).

.text: file off 0x1000, vaddr 0x100000, size 0x222a74.
.rodata: file off 0x2a6000, vaddr 0x3a5000, size 0x3da18.
.data: file off 0x224d80, vaddr 0x323d80, size 0x81244.
"""
import struct
import sys

from capstone import Cs, CS_ARCH_MIPS, CS_MODE_MIPS64, CS_MODE_LITTLE_ENDIAN

ELF = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/iso/SLPM_656.02"
TEXT_OFF, TEXT_VA, TEXT_SZ = 0x1000, 0x100000, 0x222A74

_d = None
_md = None


def data():
    global _d
    if _d is None:
        _d = open(ELF, "rb").read()
    return _d


def dis():
    global _md
    if _md is None:
        # MIPS64 mode: PS2 EE is MIPS III (ld/sd/daddiu valid); capstone 5.0.7
        # MIPS32 mode returns nothing on this binary.
        _md = Cs(CS_ARCH_MIPS, CS_MODE_MIPS64 + CS_MODE_LITTLE_ENDIAN)
        _md.detail = True
    return _md


def va_to_off(va):
    if TEXT_VA <= va < TEXT_VA + TEXT_SZ:
        return TEXT_OFF + (va - TEXT_VA)
    if 0x3A5000 <= va < 0x3A5000 + 0x3DA18:
        return 0x2A6000 + (va - 0x3A5000)
    if 0x323D80 <= va < 0x323D80 + 0x81244:
        return 0x224D80 + (va - 0x323D80)
    return None


def off_to_va(off):
    if TEXT_OFF <= off < TEXT_OFF + TEXT_SZ:
        return TEXT_VA + (off - TEXT_OFF)
    if 0x2A6000 <= off < 0x2A6000 + 0x3DA18:
        return 0x3A5000 + (off - 0x2A6000)
    if 0x224D80 <= off < 0x224D80 + 0x81244:
        return 0x323D80 + (off - 0x224D80)
    return None


def read32(va):
    off = va_to_off(va)
    return struct.unpack_from("<I", data(), off)[0]


def dis_range(va_start, va_end):
    """Disassemble [va_start, va_end) and print."""
    off = va_to_off(va_start)
    code = data()[off:off + (va_end - va_start)]
    for ins in dis().disasm(code, va_start):
        print(f"{ins.address:08x}: {ins.mnemonic:10s} {ins.op_str}")


def find_lui_targets(targets, va_start=TEXT_VA, va_end=TEXT_VA + TEXT_SZ):
    """Scan .text for lui/addiu|ori pairs that resolve to one of `targets`.

    Returns list of (code_va, target_va, reg).
    """
    targets = set(targets)
    hits = []
    off = va_to_off(va_start)
    code = data()[off:off + (va_end - va_start)]
    insns = list(dis().disasm(code, va_start))
    # track lui values per register; reset on any write to that reg
    lui_val = {}
    for i, ins in enumerate(insns):
        if ins.mnemonic == "lui":
            try:
                reg, imm = ins.op_str.split(", ")
                lui_val[reg] = (int(imm, 0) << 16, ins.address)
            except ValueError:
                pass
            continue
        if ins.mnemonic in ("addiu", "ori", "addi") and ins.op_str:
            parts = [p.strip() for p in ins.op_str.split(",")]
            if len(parts) == 3 and parts[1] in lui_val:
                base, lui_va = lui_val[parts[1]]
                try:
                    imm = int(parts[2], 0)
                except ValueError:
                    continue
                if ins.mnemonic == "ori":
                    tgt = base | (imm & 0xFFFF)
                else:
                    imm = imm - 0x10000 if imm >= 0x8000 else imm
                    tgt = (base + imm) & 0xFFFFFFFF
                if tgt in targets:
                    hits.append((lui_va, tgt, parts[0]))
                lui_val[parts[0]] = (tgt, lui_va)
            continue
        # any other instruction writing a register invalidates lui tracking
        # (conservative: only clear on obvious writes is complex; keep simple:
        #  clear registers named as first operand of common write ops)
        if ins.mnemonic in ("lw", "move", "addu", "add", "subu", "and", "or",
                            "sll", "li", "la"):
            parts = [p.strip() for p in ins.op_str.split(",")]
            if parts:
                lui_val.pop(parts[0], None)
    return hits


def find_string_vaddr(s):
    off = data().find(s if isinstance(s, bytes) else s.encode())
    if off < 0:
        return None
    return off_to_va(off)


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "dis":
        dis_range(int(sys.argv[2], 0), int(sys.argv[3], 0))
    elif cmd == "xref":
        # xref <hex vaddr> [hex vaddr ...]
        targets = [int(x, 0) for x in sys.argv[2:]]
        for va, tgt, reg in find_lui_targets(targets):
            print(f"0x{va:08x}: lui-> 0x{tgt:08x} into {reg}")
    elif cmd == "str":
        for s in sys.argv[2:]:
            va = find_string_vaddr(s)
            print(f"{s!r} -> {va:#x}" if va else f"{s!r} NOT FOUND")
