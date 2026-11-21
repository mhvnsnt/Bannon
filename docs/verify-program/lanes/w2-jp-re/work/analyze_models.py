import json, re, os, collections
import numpy as np
M='/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2/extracted/models'
man=json.load(open(f'{M}/manifest.json'))
models=[x for x in man['models'] if x['file'].startswith('unlabeled/') and x.get('model_type')=='0x80']
print(f"analyzing {len(models)} unlabeled 0x80 models")
def bbox(path):
    vs=[]
    with open(path) as f:
        for line in f:
            if line.startswith('v '):
                vs.append([float(x) for x in line.split()[1:4]])
    if not vs: return None
    v=np.array(vs)
    return v.min(0), v.max(0), len(vs)
rows=[]
for x in models:
    fid=int(x['file_id'],16)
    b=bbox(os.path.join(M,x['file']))
    if b is None: continue
    mn,mx,n=b
    size=mx-mn
    rows.append((fid,n,tuple(round(s,1) for s in size),tuple(round(c,1) for c in (mn+mx)/2)))
rows.sort()
json.dump(rows,open('model_bboxes.json','w'))
# cluster by size signature
sig=collections.Counter()
for fid,n,size,c in rows:
    sig[(round(size[0]/10),round(size[1]/10),round(size[2]/10))]+=1
print("top size signatures (10-unit buckets):", sig.most_common(15))
# print first 60 rows to see the pattern in file-id order
print("\nfirst 60 in fid order (fid, nverts, size xyz, center xyz):")
for r in rows[:60]:
    print(f"  0x{r[0]:04x} n={r[1]:3d} size={r[2]} center={r[3]}")
