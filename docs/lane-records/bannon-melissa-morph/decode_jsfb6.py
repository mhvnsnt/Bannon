import struct, collections, json
def parse_table(d, tpos):
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    offs = [struct.unpack_from('<H', d, vpos + 4 + 2*i)[0] for i in range(nfields)]
    return vlen, olen, offs
def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]

# BodyTypeMatrixData full f0 list
d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/BodyTypeMatrixData.jsfb','rb').read()
vec=24; cnt=u32(d,vec)
recs=[vec+4+4*i+u32(d,vec+4+4*i) for i in range(cnt)]
bt=[]
for r in recs:
    v,o,oo=parse_table(d,r)
    f0=u32(d,r+oo[0]) if oo[0] else 0
    f1=u32(d,r+oo[1]) if len(oo)>1 and oo[1] else 0
    bt.append((f0,f1))
print('BodyTypeMatrixData (39):', bt)
print('f0 set:', sorted(set(x[0] for x in bt)), 'f1 set:', sorted(set(x[1] for x in bt)))

# CAS adjustments: range cross-tab
rows=json.load(open('casbodyadjustments_rows.json'))
def rng(v): return 'F' if v>=10000 else ('0' if v==0 else 'M')
ct=collections.Counter((rng(a),rng(b)) for a,b,c,_,_ in rows)
print('f0-range x f1-range:', dict(ct))
# per f1, which f0s?
byf1=collections.defaultdict(list)
for a,b,c,_,_ in rows: byf1[b].append(a)
for f1 in sorted(byf1)[:6]:
    print('f1',f1,'f0s:',sorted(set(byf1[f1])))
for f1 in sorted(byf1)[-3:]:
    print('f1',f1,'f0s:',sorted(set(byf1[f1])))
# f5=1 pattern: which (f0,f1) pairs have f5=1?
f5pairs=collections.Counter((a,b) for a,b,c,_,e in rows if e==1)
print('pairs with any f5=1:', len(f5pairs), 'of', len(set((a,b) for a,b,_,_,_ in rows)))
# is f5 constant per pair?
perpair=collections.defaultdict(set)
for a,b,c,_,e in rows: perpair[(a,b)].add(e)
print('f5 values per pair:', collections.Counter(tuple(sorted(v)) for v in perpair.values()))
# f4 vs f5: are non-1 weights only where f5=1?
print('non1 & f5=0:', sum(1 for a,b,c,f,e in rows if f!=1.0 and e==0), 'non1 & f5=1:', sum(1 for a,b,c,f,e in rows if f!=1.0 and e==1))
print('f5=1 & f4=1:', sum(1 for a,b,c,f,e in rows if f==1.0 and e==1))
# weight curve shape: for a pair with non-1 weights, print f2->f4
bykey=collections.defaultdict(dict)
for a,b,c,f,e in rows: bykey[(a,b)][c]=f
shown=0
for k in sorted(bykey):
    vals=sorted(bykey[k].items())
    if any(v!=1.0 for _,v in vals):
        print(k, vals)
        shown+=1
        if shown>=12: break
