#!/usr/bin/env python3
"""ARM64 disassembly helper for libil2cpp.so analysis.
Usage:
  dis.py <so> <vaddr> <size>          # disassemble a function range
  dis.py <so> --func <vaddr>          # disassemble until `ret` (max 64KB)
Reads the ELF, maps vaddr -> file offset via program headers, disassembles with
capstone, and annotates:
  - literal-pool loads (LDR s/d/w/x, [PC, #imm]) with the loaded constant value
  - ADRP+ADD pairs with the computed target address
  - BL targets
"""
import sys, struct
from capstone import Cs, CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN

def load_elf(path):
    data = open(path, 'rb').read()
    assert data[:4] == b'\x7fELF', 'not ELF'
    is64 = data[4] == 2
    le = data[5] == 1
    e = '<' if le else '>'
    if is64:
        (e_phoff,) = struct.unpack_from(e + 'Q', data, 0x20)
        (e_phentsize, e_phnum) = struct.unpack_from(e + 'HH', data, 0x36)
    else:
        raise ValueError('32-bit ELF not supported')
    segs = []
    for i in range(e_phnum):
        off = e_phoff + i * e_phentsize
        (p_type, p_flags, p_offset, p_vaddr, p_paddr, p_filesz, p_memsz, p_align) = struct.unpack_from(e + 'IIQQQQQQ', data, off)
        if p_type == 1:  # PT_LOAD
            segs.append((p_vaddr, p_offset, p_filesz, p_memsz))
    return data, segs

def v2o(segs, va):
    for (vaddr, off, filesz, memsz) in segs:
        if vaddr <= va < vaddr + filesz:
            return off + (va - vaddr)
    return None

def read_at(data, segs, va, size):
    o = v2o(segs, va)
    if o is None:
        return None
    return data[o:o + size]

def read_u32(data, segs, va):
    b = read_at(data, segs, va, 4)
    return struct.unpack('<I', b)[0] if b and len(b) == 4 else None

def read_f32(data, segs, va):
    b = read_at(data, segs, va, 4)
    return struct.unpack('<f', b)[0] if b and len(b) == 4 else None

def read_f64(data, segs, va):
    b = read_at(data, segs, va, 8)
    return struct.unpack('<d', b)[0] if b and len(b) == 8 else None

def o2v(segs, off):
    """File offset -> virtual address (for .text: VA = offset + 0x40000)."""
    for (vaddr, poff, filesz, memsz) in segs:
        if poff <= off < poff + filesz:
            return vaddr + (off - poff)
    return None

def disasm(path, start_off, size):
    data, segs = load_elf(path)
    va = o2v(segs, start_off)
    if va is None:
        print(f'offset {start_off:#x} not in any PT_LOAD segment')
        return
    code = data[start_off:start_off + size]
    md = Cs(CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN)
    md.detail = True
    insns = list(md.disasm(code, va))
    # annotate ADRP+ADD pairs and literal loads
    adrp = {}  # reg -> value
    for ins in insns:
        ann = ''
        m = ins.mnemonic
        if m == 'adrp':
            try:
                reg = ins.op_str.split(',')[0].strip()
                imm = int(ins.op_str.split(',')[1].strip(), 0)
                adrp[reg] = imm
                ann = f'; {reg} = {imm:#x}'
            except Exception:
                pass
        elif m == 'add' and ins.op_str.split(',')[0].strip() in adrp:
            parts = [p.strip() for p in ins.op_str.split(',')]
            if len(parts) == 3 and parts[1] in adrp:
                try:
                    imm = int(parts[2].lstrip('#'), 0)
                    ann = f'; -> {adrp[parts[1]] + imm:#x}'
                except Exception:
                    pass
        elif m in ('ldr', 'ldrsw') and ', [' in ins.op_str:
            # literal pool: ldr s0, [pc, #0x...]  -> op_str like "s0, [pc, #0x1234]"
            try:
                dst, src = ins.op_str.split(',', 1)
                src = src.strip()
                if src.startswith('[pc,'):
                    off = int(src[src.index('#') + 1:src.index(']')], 0)
                    tgt = ins.address + 4 + off
                    if dst.strip().startswith('s'):
                        v = read_f32(data, segs, tgt)
                        ann = f'; float @{tgt:#x} = {v!r}' if v is not None else f'; float @{tgt:#x} (unreadable)'
                    elif dst.strip().startswith('d'):
                        v = read_f64(data, segs, tgt)
                        ann = f'; double @{tgt:#x} = {v!r}' if v is not None else f'; double @{tgt:#x} (unreadable)'
                    else:
                        v = read_u32(data, segs, tgt)
                        ann = f'; u32 @{tgt:#x} = {v:#x} ({v})' if v is not None else ''
            except Exception:
                pass
        elif m == 'bl':
            try:
                ann = f'; call {ins.op_str}'
            except Exception:
                pass
        print(f'{v2o(segs, ins.address):#010x} (va {ins.address:#x}):  {ins.mnemonic:8} {ins.op_str}{ann}')

if __name__ == '__main__':
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(1)
    path = sys.argv[1]
    start = int(sys.argv[2], 0)  # FILE OFFSET (ISIL addresses are file offsets)
    if len(sys.argv) >= 4 and sys.argv[3] != '--func':
        size = int(sys.argv[3], 0)
    else:
        size = 65536  # cap; stop at first ret
    data, segs = load_elf(path)
    va = o2v(segs, start)
    code = data[start:start + size]
    md = Cs(CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN)
    md.detail = True
    # if --func, cut at first ret
    if len(sys.argv) >= 4 and sys.argv[3] == '--func':
        insns = list(md.disasm(code, va))
        cut = size
        for ins in insns:
            if ins.mnemonic == 'ret':
                cut = ins.address - va + 4
                break
        size = cut
    disasm(path, start, size)
