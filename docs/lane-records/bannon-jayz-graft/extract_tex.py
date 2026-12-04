import json, struct, sys, os
def load_glb(path):
    with open(path,'rb') as f:
        data=f.read()
    clen,ctype=struct.unpack('<II',data[12:20])
    j=json.loads(data[20:20+clen])
    blen,btype=struct.unpack('<II',data[20+clen:28+clen])
    binchunk=data[28+clen:28+clen+blen]
    return j,binchunk
def extract(glb, img_name, out):
    j,binchunk=load_glb(glb)
    for im in j['images']:
        if im.get('name')==img_name:
            bv=j['bufferViews'][im['bufferView']]
            off=bv.get('byteOffset',0); ln=bv['byteLength']
            open(out,'wb').write(binchunk[off:off+ln])
            print(out, ln, "bytes", im.get('mimeType'))
            return
    print("NOT FOUND", img_name, [i.get('name') for i in j['images']])
os.makedirs('tex',exist_ok=True)
extract(sys.argv[1],'body_color','tex/body_color.jpg')
extract(sys.argv[2],'head_diff_000_a_bla','tex/head_diff.png')
