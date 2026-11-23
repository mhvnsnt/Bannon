import sys
sys.path.insert(0, '/home/hatch/workspace/joemashups-convert-wave3e')
from mcd import MCD
for path in ['/home/hatch/workspace/joemashups-convert-wave3b/extracted-normalized/chyna_attire_renamed.mcd',
             '/home/hatch/workspace/joemashups-convert-wave3e/extracted/Stephanie_2002/Stephanie McMahon RAW March 25, 2002/BaseModel/baseModel.mcd']:
    m = MCD(path)
    print(f"== {path}")
    print(f"  chunks: {list(m.chunks.keys()) if hasattr(m, 'chunks') else 'n/a'}")
    print(f"  bones: {len(m.bones) if hasattr(m, 'bones') else 'n/a'}")
    print(f"  models: {len(m.models) if hasattr(m, 'models') else 'n/a'}")
    if hasattr(m, 'models'):
        for mm in m.models:
            s = mm.get('skin')
            rem = mm.get('skin_remainder')
            print(f"    {mm.get('name')}: verts={mm.get('verts')} skin={'Y' if s else 'N'} trailing_rem={rem}")
