import sys, UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
from collections import Counter
for path in sys.argv[1:]:
    print("#####", path.split("/")[-1])
    try:
        env = UnityPy.load(path)
    except Exception as e:
        print("LOAD ERR", e); continue
    c = Counter()
    for obj in env.objects:
        c[obj.type.name] += 1
    print("TYPES:", dict(c))
    for obj in env.objects:
        if obj.type.name == "GameObject":
            try: print("GO:", obj.read().name)
            except Exception as e: print("GO ERR", e)
    for obj in env.objects:
        if obj.type.name in ("MonoBehaviour",):
            try:
                d = obj.read()
                print("MB:", getattr(d, "m_Name", "?"), "| script:", d.m_Script.get_obj().read().name if hasattr(d.m_Script, "get_obj") else "?")
            except Exception as e:
                print("MB ERR", type(e).__name__, str(e)[:120])
