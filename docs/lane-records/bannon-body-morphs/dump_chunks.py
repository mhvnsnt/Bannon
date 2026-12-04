import struct, sys

def chunks(path):
    d = open(path, 'rb').read()
    print(f"== {path} ({len(d)} bytes)")
    # scan for known chunk tags
    tags = [b'MBFD', b'BONE', b'LODs', b'ENDM', b'MORP', b'MRPH', b'BLND', b'SKIN', b'TEX', b'MATL', b'SHAP', b'MESH', b'VTX', b'FACE']
    for t in tags:
        offs = []
        i = d.find(t)
        while i != -1:
            offs.append(i)
            i = d.find(t, i+1)
        if offs:
            print(f"  {t.decode(errors='replace')}: {len(offs)} hits, first at {offs[:5]}")
    # first 64 bytes
    print(f"  header: {d[:64]}")

chunks('/home/hatch/workspace/joemashups-convert-wave3b/extracted-normalized/chyna_attire_renamed.mcd')
import glob
for f in sorted(glob.glob('/home/hatch/workspace/joemashups-convert-wave3e/extracted/Stephanie_2002/**/*', recursive=True)):
    if f.lower().endswith(('.mcd', '.mdl')):
        chunks(f)
