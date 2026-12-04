import sys
sys.path.insert(0, '.')
from ghapi import api
for d in ["tools", "tools/mcd2glb", "tools/models"]:
    try:
        items = api(f"/repos/mhvnsnt/Bannon/contents/{d}?ref=muse/2k-skinning-fix")
        print(f"=== {d} ===")
        for it in items:
            print(f"  {it['type']:4} {it['name']} ({it.get('size','')})")
    except Exception as e:
        print(f"{d}: FAILED {e}")
