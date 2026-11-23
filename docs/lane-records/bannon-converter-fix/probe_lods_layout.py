import sys, struct
sys.path.insert(0, '/home/hatch/workspace/bannon-real-crowd-arena/tools')
from mcd import MCD, u32, u16

m = MCD('/home/hatch/workspace/bannon-real-crowd-arena/audience-2k26/Audience/Child_00/C_00.mcd')
d = m.d
p, sz = m.chunks['LODs']
content = p + 8
end = content + sz
print(f"LODs chunk: content_off={content} size={sz} end={end} (chunk-relative end={sz})")
lod_count = u32(d, content)
print(f"lod_count={lod_count}")
# Walk sections manually: u32 model_count, then per model: u16 midx, u32 nidx, indices, footer->ENDM (wide search)
q = content + 4
rel = lambda o: o - content
expected_endm = [19336, 38536, 50212, 58800, 65776, 69824, 73604, 75320, 76980, 77812, 78872, 79368]
expected_idx = [4572, 4665, 2694, 2046, 1554, 924, 834, 396, 318, 180, 192, 102]
mi = 0
for sec in range(lod_count):
    if q + 4 > end: print("  section header OOB"); break
    mc = u32(d, q); q += 4
    print(f"section {sec}: model_count={mc} (header at rel {rel(q-4)})")
    for j in range(mc):
        if mi >= len(m.models): break
        if q + 6 > end: print("  model header OOB"); break
        midx = u16(d, q); nidx = u32(d, q+2)
        hdr_rel = rel(q)
        q += 6
        wide = m.models[mi]['verts'] > 65535
        step = 4 if wide else 2
        idx_end = q + step*nidx
        endm = d.find(b'ENDM', q, end)
        print(f"  model {mi} ({m.models[mi]['name']}): midx={midx} nidx={nidx} (expect {expected_idx[mi]}) hdr_rel={hdr_rel} idx_end_rel={rel(idx_end)} ENDM_rel={rel(endm) if endm!=-1 else -1} (expect {expected_endm[mi]}) footer_len={(endm - idx_end) if endm!=-1 else -1}")
        if endm == -1: break
        q = endm + 8
        mi += 1
print(f"models walked: {mi}, final q rel={rel(q)}, chunk size={sz}, exact_end={rel(q)==sz}")
