import struct, collections
def parse_table(d, tpos):
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    offs = [struct.unpack_from('<H', d, vpos + 4 + 2*i)[0] for i in range(nfields)]
    return vlen, olen, offs
def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]

d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASBodyAdjustments.jsfb','rb').read()
vec=24; count=u32(d,vec)
recs=[vec+4+4*i+u32(d,vec+4+4*i) for i in range(count)]
rows=[]
for r in recs:
    vlen,olen,offs=parse_table(d,r)
    def get(fi, default=0):
        if fi < len(offs) and offs[fi]:
            return u32(d, r+offs[fi])
        return default
    f0=get(0); f1=get(1); f2=get(2)
    f4=f32(d, r+offs[4]) if offs[4] else 0.0
    f5=d[r+offs[5]] if len(offs)>5 and offs[5] else 0
    rows.append((f0,f1,f2,round(f4,4),f5))
print('f0 distinct:', sorted(set(x[0] for x in rows)))
print('f1 distinct:', sorted(set(x[1] for x in rows)))
print('f2 distinct:', sorted(set(x[2] for x in rows)))
print('f5 distinct:', sorted(set(x[4] for x in rows)))
print('f4 distinct count:', len(set(x[3] for x in rows)), 'min', min(x[3] for x in rows), 'max', max(x[3] for x in rows))
# per f1: how many f0 values?
byf1=collections.defaultdict(set)
for f0,f1,f2,f4,f5 in rows: byf1[f1].add(f0)
print('per-f1 f0 counts:', collections.Counter(len(v) for v in byf1.values()))
# per (f0,f1): f2 -> f4 map, sample a few
bykey=collections.defaultdict(dict)
for f0,f1,f2,f4,f5 in rows: bykey[(f0,f1)][f2]=f4
print('num (f0,f1) pairs:', len(bykey))
print('f2 counts per pair:', collections.Counter(len(v) for v in bykey.values()))
# sample pairs: f0=1,f1=1 ; f0=10052,f1=10052 ; a pair with f5=1
for k in [(1,1),(10052,10052)]:
    if k in bykey: print(k, sorted(bykey[k].items()))
# rows with f5=1: which f0/f1?
f5rows=[x for x in rows if x[4]==1]
print('f5=1 rows:', len(f5rows), 'f0s:', sorted(set(x[0] for x in f5rows))[:20], 'f1s:', sorted(set(x[1] for x in f5rows))[:20])
# rows where f4 != 1.0: pattern?
non1=[x for x in rows if x[3]!=1.0]
print('f4!=1 rows:', len(non1))
print('non1 f2 dist:', collections.Counter(x[2] for x in non1))
print('non1 f1 sample:', sorted(set(x[1] for x in non1))[:30])
# sample non-1 rows
for x in non1[:20]: print('  ', x)
# check: is f4 a function of (f1,f2) only? or (f0,f1,f2)?
import itertools
m1=collections.defaultdict(set)
for f0,f1,f2,f4,f5 in rows: m1[(f1,f2)].add(f4)
print('distinct f4 per (f1,f2):', collections.Counter(len(v) for v in m1.values()))
# duplicates?
print('duplicate (f0,f1,f2) rows:', len(rows)-len(set((a,b,c) for a,b,c,_,_ in rows)))
# save full table
import json
json.dump(rows, open('casbodyadjustments_rows.json','w'))
print('saved rows')
