import sys, UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
path = sys.argv[1]
env = UnityPy.load(path)
objs = {o.path_id: o for o in env.objects}
def name_of(o):
    if o is None: return "?"
    try: return o.read().m_Name
    except Exception as e: return "ERR:"+str(e)[:50]
def lim(l):
    try: return "lim=" + str(round(l.limit,2)) + " bnc=" + str(l.bounciness) + " cd=" + str(l.contactDistance)
    except Exception as e: return "LIMERR " + str(e)[:60]
def drv(v):
    try: return "spr=" + str(v.spring) + " dmp=" + str(v.damper) + " maxF=" + str(v.maximumForce)
    except Exception as e: return "DRVERR " + str(e)[:60]
seen = set()
for o in env.objects:
    if o.type.name == "ConfigurableJoint":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            key = name_of(go)
            if key in seen: continue
            seen.add(key)
            cbname = "?"
            if d.m_ConnectedBody:
                cb = objs.get(d.m_ConnectedBody.path_id)
                if cb:
                    try: cbname = name_of(objs.get(cb.read().m_GameObject.path_id))
                    except Exception: pass
            print("== " + key + " -> " + cbname)
            print("   linLim=" + str(d.m_LinearLimit.limit) + " lowX=" + lim(d.m_LowAngularXLimit) + " highX=" + lim(d.m_HighAngularXLimit) + " Y=" + lim(d.m_AngularYLimit) + " Z=" + lim(d.m_AngularZLimit))
            print("   xDrv=" + drv(d.m_XDrive) + " yDrv=" + drv(d.m_YDrive) + " zDrv=" + drv(d.m_ZDrive))
            print("   angXDrv=" + drv(d.m_AngularXDrive) + " angYZDrv=" + drv(d.m_AngularYZDrive) + " slerp=" + drv(d.m_SlerpDrive))
            print("   proj=" + str(d.m_ProjectionMode) + " projDist=" + str(d.m_ProjectionDistance) + " projAng=" + str(d.m_ProjectionAngle) + " breakF=" + str(d.m_BreakForce) + " breakT=" + str(d.m_BreakTorque) + " anchor=" + str(d.m_Anchor) + " connAnchor=" + str(d.m_ConnectedAnchor) + " swap=" + str(d.m_ConfiguredInWorldSpace) + " enablePre=" + str(d.m_EnablePreprocessing))
        except Exception as e:
            print("CJ ERR", type(e).__name__, str(e)[:200])
print("######## PHYSIC MATERIALS ########")
for o in env.objects:
    if o.type.name == "PhysicMaterial":
        try:
            d = o.read()
            print(d.m_Name + ": " + str({k: getattr(d, k) for k in dir(d) if not k.startswith("_") and k[0].islower()})[:400])
        except Exception as e:
            print("PM ERR", type(e).__name__, str(e)[:150])
print("######## MB SCRIPT PTRS (sample) ########")
n = 0
for o in env.objects:
    if o.type.name == "MonoBehaviour" and n < 5:
        try:
            d = o.read()
            s = d.m_Script
            print("MB on " + name_of(objs.get(d.m_GameObject.path_id)) + " script PPtr attrs: " + str([a for a in dir(s) if not a.startswith("_")]))
            print("   path_id=" + str(s.path_id) + " file_id=" + str(s.file_id) + " type=" + str(s.type))
            n += 1
        except Exception as e:
            print("MB ERR", type(e).__name__, str(e)[:150]); n += 1
print("######## ALL MB SCRIPT FILE_IDS ########")
from collections import Counter
c = Counter()
for o in env.objects:
    if o.type.name == "MonoBehaviour":
        try:
            d = o.read()
            c[(d.m_Script.file_id, d.m_Script.path_id)] += 1
        except Exception: pass
print("unique scripts:", len(c))
for k, v in sorted(c.items()):
    print("file_id=" + str(k[0]) + " path_id=" + str(k[1]) + " count=" + str(v))
