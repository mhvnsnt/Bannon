import sys, json
sys.path.insert(0, sys.argv[1])
import mcd as mcdmod
path = sys.argv[2]
m = mcdmod.MCD(path) if hasattr(mcdmod, 'MCD') else None
if m is None:
    # find the parser class
    print("classes:", [n for n in dir(mcdmod) if not n.startswith('_')])
    sys.exit(1)
print("file:", path)
print("lod_count:", getattr(m, 'lod_count', None), "lod_model_count:", getattr(m, 'lod_model_count', None))
print("n models:", len(m.models))
for i, mm in enumerate(m.models):
    idx = mm.get('indices')
    print(f"  model {i}: name={mm.get('name')} verts={mm.get('verts')} indices={'None' if idx is None else len(idx)} lod_error={mm.get('lod_error')}")
