import sys, struct
sys.path.insert(0, 'tools/yobj2glb')
from yobj import YOBJ

def u32be(d, o): return struct.unpack_from('>I', d, o)[0]

for name in sys.argv[1:]:
    data = open(name, 'rb').read()
    y = YOBJ(data)
    print(f"=== {name.split('/')[-1]} ===")
    for si, sub in enumerate(y.subobjects):
        pc, po = sub['param_count'], sub['param_off']
        nrec = pc - 2  # 2 header u32s, then nrec pointers
        recs = []
        for i in range(nrec):
            ptr = u32be(data, po + 8 + i * 4)
            kind = u32be(data, ptr)
            val = u32be(data, ptr + 4)
            nm = data[ptr+8:ptr+24].split(b'\0')[0].decode('ascii', 'replace')
            recs.append((kind, val, nm))
        # diffuse = value of record AFTER the one named g_mDiffusePrm
        diffuse = None
        for i, (k, v, nm) in enumerate(recs):
            if nm == 'g_mDiffusePrm' and i + 1 < len(recs):
                k2, v2, _ = recs[i+1]
                if k2 == 0x000F0018:
                    diffuse = y.textures[v2] if v2 < len(y.textures) else f'idx{v2}'
        texbinds = [(i, nm, y.textures[v] if v < len(y.textures) else f'idx{v}')
                    for i, (k, v, nm) in enumerate(recs) if k == 0x000F0018]
        print(f"  sub{si} {sub['shader']} mat={sub['material']} recs={nrec} DIFFUSE={diffuse}")
        for i, nm, t in texbinds:
            print(f"      tex rec{i} name={nm!r} -> {t}")
