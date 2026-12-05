#!/usr/bin/env python3
"""v2: Find IL2CPP v39 metadata-usage slots for string literals, then find code
that loads them (ADRP + LDR GOT -> pointer -> slot, or direct ADRP + LDR).
Token for string literal i: ((5 << 29) | (i << 1)) + 1, stored as 8-byte LE
in a data section; the slot's own VA is the literal's address.
Usage: python3 scan_literals.py <so> <metadata> <lit_index> [...]
"""
import sys, struct, csv, bisect
from capstone import Cs, CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN
from capstone.arm64 import ARM64_OP_REG, ARM64_OP_MEM, ARM64_OP_IMM

def load_elf(path):
    data = open(path, 'rb').read()
    assert data[:4] == b'\x7fELF'
    e_phoff, = struct.unpack_from('<Q', data, 0x20)
    e_phentsize, e_phnum = struct.unpack_from('<HH', data, 0x36)
    segs = []
    for i in range(e_phnum):
        off = e_phoff + i * e_phentsize
        (p_type, p_flags, p_offset, p_vaddr, p_paddr, p_filesz, p_memsz, p_align) = struct.unpack_from('<IIQQQQQQ', data, off)
        if p_type == 1:
            segs.append(dict(off=p_offset, va=p_vaddr, filesz=p_filesz, memsz=p_memsz, flags=p_flags))
    return data, segs

def o2v(segs, off):
    for s in segs:
        if s['off'] <= off < s['off'] + s['filesz']:
            return s['va'] + (off - s['off'])
    return None

def v2o(segs, va):
    for s in segs:
        if s['va'] <= va < s['va'] + s['filesz']:
            return s['off'] + (va - s['va'])
    return None

def main():
    so_path, meta_path = sys.argv[1], sys.argv[2]
    targets = [int(x) for x in sys.argv[3:]]
    data, segs = load_elf(so_path)
    md = open(meta_path, 'rb').read()
    TAB, CNT, DATAOFF = 0x17c, 0x5907, 0x16598
    idx = [struct.unpack_from('<i', md, TAB + i * 4)[0] for i in range(CNT)]
    def lit(i):
        s = DATAOFF + idx[i]
        e = DATAOFF + idx[i + 1] if i + 1 < CNT else DATAOFF + 0x95f14
        return md[s:e].decode('utf-8', 'replace')
    rows = []
    with open('/home/hatch/workspace/mdickie-181-dump/method_map.csv') as f:
        for r in csv.DictReader(f):
            try: va = int(r['address'], 16)
            except: continue
            rows.append((va, r['type'], r['method']))
    rows.sort()
    vas = [r[0] for r in rows]
    def containing(va):
        i = bisect.bisect_right(vas, va) - 1
        return rows[i] if i >= 0 else None

    slot_vas = {}  # slot VA -> literal index
    for li in targets:
        token = ((5 << 29) | (li << 1)) + 1
        needle = struct.pack('<Q', token)
        hits = []
        for s in segs:
            if s['flags'] & 1:
                continue
            base = s['off']
            start = 0
            while True:
                j = data.find(needle, base + start, base + s['filesz'])
                if j < 0:
                    break
                va = o2v(segs, j)
                hits.append((j, va))
                slot_vas[va] = li
                start = j - base + 1
        print(f'literal {li} {lit(li)!r} token {token:#x} slots: ' +
              ', '.join(f'file {fo:#x} VA {va:#x}' for fo, va in hits) if hits else
              f'literal {li} {lit(li)!r} token {token:#x} slots: NONE')
    if not slot_vas:
        return
    # RELATIVE relocations: GOT slot VA -> runtime target VA (addend)
    dyn_off = 0x3284a48
    tags = {}
    for i in range(0x1c0 // 16):
        tag, val = struct.unpack_from('<qQ', data, dyn_off + i * 16)
        tags.setdefault(tag, []).append(val)
    rela_va, relasz, relaent = tags[7][0], tags[8][0], tags[9][0]
    rela_fo = v2o(segs, rela_va)
    rela = {}
    for i in range(relasz // relaent):
        off, info, add = struct.unpack_from('<QQq', data, rela_fo + i * relaent)
        if (info & 0xffffffff) == 1027:  # R_AARCH64_RELATIVE
            rela[off] = add & 0xffffffffffffffff
    print(f'RELA entries: {relasz // relaent}, RELATIVE: {len(rela)}')
    text = [s for s in segs if s['flags'] & 1][0]
    code = data[text['off']:text['off'] + text['filesz']]
    md_cap = Cs(CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN)
    md_cap.detail = False
    import re
    adrp_re = re.compile(r'^(x\d+|w\d+|sp), #(0x[0-9a-f]+|-0x[0-9a-f]+)$')
    ldr_re = re.compile(r'^(x\d+|w\d+|sp), \[(x\d+|w\d+|sp)(, #(-?0x[0-9a-f]+))?\]$')
    print('--- code loads of slots ---')
    CHUNK = 0x100000
    for base in range(0, len(code), CHUNK):
        chunk = code[base:base + CHUNK]
        va0 = text['va'] + base
        adrp = {}
        n = 0
        for ins in md_cap.disasm(chunk, va0):
            n += 1
            m = ins.mnemonic
            if m == 'adrp':
                mm = adrp_re.match(ins.op_str)
                if mm:
                    adrp[mm.group(1)] = (int(mm.group(2), 0), n)
            elif m == 'ldr':
                mm = ldr_re.match(ins.op_str)
                if mm:
                    if mm.group(2) in adrp:
                        page, an = adrp[mm.group(2)]
                        if n - an <= 10:
                            disp = int(mm.group(4), 0) if mm.group(4) else 0
                            got_va = page + disp
                            if got_va in slot_vas:
                                li = slot_vas[got_va]
                                c = containing(ins.address)
                                print(f'DIRECT file {v2o(segs, ins.address):#x} VA {ins.address:#x}: literal {li} {lit(li)!r} slot VA {got_va:#x} in {c[1]}.{c[2][:100] if c else "?"}', flush=True)
                            else:
                                ptr = rela.get(got_va)
                                if ptr is not None and ptr in slot_vas:
                                    li = slot_vas[ptr]
                                    c = containing(ins.address)
                                    print(f'GOT file {v2o(segs, ins.address):#x} VA {ins.address:#x}: literal {li} {lit(li)!r} slot VA {ptr:#x} via GOT {got_va:#x} in {c[1]}.{c[2][:100] if c else "?"}', flush=True)
                    adrp.pop(mm.group(1), None)  # ldr overwrites its dest reg
            elif m != 'adrp':
                # invalidate dest reg of this insn (first token of op_str)
                dst = ins.op_str.split(',')[0].strip().split(' ')[0]
                adrp.pop(dst, None)
        del chunk

if __name__ == '__main__':
    main()
