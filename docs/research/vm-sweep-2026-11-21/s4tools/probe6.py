import sys, UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
B = "/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/StreamingAssets/aa/StandaloneWindows64-LocalBundles/"
env = UnityPy.load(B + "core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle")
objs = {o.path_id: o for o in env.objects}
def name_of(o):
    if o is None: return "?"
    try: return o.read().m_Name
    except Exception as e: return "ERR:"+str(e)[:50]
def drv(v):
    try: return "spr=" + str(v.m_Spring) + " dmp=" + str(v.m_Damper) + " maxF=" + str(v.m_MaximumForce) + " mode=" + str(v.m_Mode)
    except Exception as e:
        try: return str({k: getattr(v, k) for k in dir(v) if not k.startswith("_") and k[0].islower()})[:200]
        except Exception: return "DRVERR " + str(e)[:60]
print("######## JOINT DRIVES (one per body part) ########")
seen = set()
for o in env.objects:
    if o.type.name == "ConfigurableJoint":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            key = name_of(go)
            if key in seen: continue
            seen.add(key)
            print(key + ": x=" + drv(d.m_XDrive) + " | y=" + drv(d.m_YDrive) + " | z=" + drv(d.m_ZDrive))
            print("   angX=" + drv(d.m_AngularXDrive) + " | angYZ=" + drv(d.m_AngularYZDrive) + " | slerp=" + drv(d.m_SlerpDrive) + " | targetRot=" + str(d.m_TargetRotation) + " targetPos=" + str(d.m_TargetPosition) + " targetVel=" + str(d.m_TargetVelocity) + " targetAngVel=" + str(d.m_TargetAngularVelocity))
        except Exception as e:
            print("CJ ERR", type(e).__name__, str(e)[:150])
print("######## PHYSICS MANAGER (globalgamemanagers) ########")
try:
    env2 = UnityPy.load("/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/globalgamemanagers")
    for o in env2.objects:
        if o.type.name == "PhysicsManager":
            d = o.read()
            for k in ["m_Gravity", "m_DefaultMaterial", "m_BounceThreshold", "m_DefaultSolverIterations", "m_DefaultSolverVelocityIterations", "m_DefaultContactOffset", "m_SleepThreshold", "m_DefaultMaxDepenetrationVelocity", "m_QueriesHitBackfaces", "m_QueriesHitTriggers", "m_EnableAdaptiveForce", "m_SolverType"]:
                try: print("  " + k + " = " + str(getattr(d, k)))
                except Exception as e: print("  " + k + " ERR " + str(e)[:60])
        if o.type.name == "TimeManager":
            d = o.read()
            print("  TimeManager FixedTimestep=" + str(d.m_FixedTimestep) + " MaxAllowed=" + str(d.m_MaximumAllowedTimestep) + " Timescale=" + str(d.m_TimeScale) + " MaxParticles=" + str(d.m_MaximumParticleTimestep))
        if o.type.name == "PlayerSettings":
            d = o.read()
            print("  PlayerSettings product=" + str(d.m_productName) + " company=" + str(d.m_companyName))
except Exception as e:
    print("GGM ERR", type(e).__name__, str(e)[:200])
print("######## MB SCRIPTS (multi-file env) ########")
try:
    env3 = UnityPy.load([B + "core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle", B + "5bc3b817c341dd2d856f685e7d48240d.bundle"])
    from collections import Counter
    sc = Counter()
    mb_list = []
    for o in env3.objects:
        if o.type.name == "MonoBehaviour":
            try:
                d = o.read()
                s = d.m_Script.read()
                nm = s.name if hasattr(s, "name") else getattr(s, "m_Name", "?")
                cls = getattr(s, "m_ClassName", "")
                sc[(nm, cls)] += 1
                mb_list.append((nm, cls))
            except Exception as e:
                sc[("ERR", str(e)[:40])] += 1
    for (nm, cls), v in sc.most_common(60):
        print(str(v) + "x " + nm + " / " + cls)
except Exception as e:
    print("MB3 ERR", type(e).__name__, str(e)[:300])
