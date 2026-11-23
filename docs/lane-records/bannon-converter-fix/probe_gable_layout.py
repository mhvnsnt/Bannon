import sys
sys.path.insert(0, '/home/hatch/workspace/bannon-real-crowd-arena/tools')
from mcd import MCD, u32, u16
m = MCD('/home/hatch/workspace/joemashups-wireup/extracted/PAC_26/1173_Chad_Gable/BaseModel/baseModel.mcd')
d = m.d
p, sz = m.chunks['LODs']
content = p + 8; end = content + sz
print(f"LODs chunk size={sz} lod_count={u32(d, content)}")
q = content + 4
mc = u32(d, q); print(f"section model_count={mc}")
