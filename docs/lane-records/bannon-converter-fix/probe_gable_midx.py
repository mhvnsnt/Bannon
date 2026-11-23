import sys
sys.path.insert(0, '/home/hatch/workspace/bannon-real-crowd-arena/tools')
from mcd import MCD, u32, u16
m = MCD('/home/hatch/workspace/joemashups-wireup/extracted/PAC_26/1173_Chad_Gable/BaseModel/baseModel.mcd')
d = m.d
p, sz = m.chunks['LODs']
content = p + 8; end = content + sz
q = content + 4
mc = u32(d, q); q += 4
print(f"section model_count={mc}")
for mi, mm in enumerate(m.models):
    midx = u16(d, q); nidx = u32(d, q+2)
    print(f"model {mi} ({mm['name']}): midx={midx} nidx={nidx} nidx%3={nidx%3} match={midx==mi}")
    q += 6
    wide = mm['verts'] > 65535
    step = 4 if wide else 2
    q += step*nidx
    endm = d.find(b'ENDM', q, min(q+64, end))
    print(f"   footer_len={(endm-q) if endm!=-1 else 'NOT-FOUND-64'}")
    if endm == -1: break
    q = endm + 8
print(f"final q rel={q-content}, chunk size={sz}, trailing={sz-(q-content)}")
