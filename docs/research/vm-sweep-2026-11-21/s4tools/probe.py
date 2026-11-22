import sys, UnityPy
path = sys.argv[1]
env = UnityPy.load(path)
from collections import Counter
c = Counter()
for obj in env.objects:
    c[obj.type.name] += 1
print("== TYPE COUNTS ==", dict(c))
print("== GAMEOBJECTS ==")
for obj in env.objects:
    if obj.type.name == "GameObject":
        try:
            d = obj.read()
            print("GO:", d.name)
        except Exception as e:
            print("GO ERR", e)
