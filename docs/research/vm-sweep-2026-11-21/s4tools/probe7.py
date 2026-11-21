import sys, UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
B = "/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/StreamingAssets/aa/StandaloneWindows64-LocalBundles/"
print("######## PHYSICS MANAGER ########")
try:
    env2 = UnityPy.load("/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/globalgamemanagers")
    for o in env2.objects:
        try:
            if o.type.name == "PhysicsManager":
                d = o.read()
                for k in ["m_Gravity", "m_BounceThreshold", "m_DefaultSolverIterations", "m_DefaultSolverVelocityIterations", "m_DefaultContactOffset", "m_SleepThreshold", "m_DefaultMaxDepenetrationVelocity", "m_QueriesHitBackfaces", "m_QueriesHitTriggers", "m_EnableAdaptiveForce", "m_SolverType", "m_DefaultMaxAngularSpeed"]:
                    try: print("  " + k + " = " + str(getattr(d, k)))
                    except Exception as e: print("  " + k + " ERR " + str(e)[:50])
            if o.type.name == "TimeManager":
                d = o.read()
                print("  FixedTimestep=" + str(d.m_FixedTimestep) + " MaxAllowed=" + str(d.m_MaximumAllowedTimestep) + " Timescale=" + str(d.m_TimeScale))
        except Exception as e:
            print("  OBJ ERR", o.type.name, str(e)[:100])
except Exception as e:
    print("GGM ERR", type(e).__name__, str(e)[:200])
print("######## MB SCRIPTS + TYPETREE ########")
try:
    env = UnityPy.load(B + "core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle")
    print("env methods:", [m for m in dir(env) if "load" in m.lower() or "file" in m.lower()])
    try:
        env.load_file(open(B + "5bc3b817c341dd2d856f685e7d48240d.bundle", "rb"))
        print("load_file OK, objects now:", len(list(env.objects)))
    except Exception as e:
        print("load_file ERR", type(e).__name__, str(e)[:200])
    objs = {o.path_id: o for o in env.objects}
    def name_of(o):
        if o is None: return "?"
        try: return o.read().m_Name
        except Exception: return "?"
    from collections import Counter
    sc = Counter()
    mb_by_go = {}
    for o in env.objects:
        if o.type.name == "MonoBehaviour":
            try:
                d = o.read()
                s = d.m_Script.read()
                nm = getattr(s, "m_ClassName", "?") or getattr(s, "m_Name", "?")
                sc[nm] += 1
                go = objs.get(d.m_GameObject.path_id)
                mb_by_go.setdefault(name_of(go), []).append(nm)
            except Exception as e:
                sc["ERR:" + str(e)[:30]] += 1
    for k, v in sc.most_common(80):
        print(str(v) + "x " + k)
    print("---- MBs on root actor ----")
    for go, mbs in mb_by_go.items():
        if "humanoidMedium" in go:
            print(go + " :: " + ", ".join(mbs))
    print("---- TYPETREE TEST ----")
    n = 0
    for o in env.objects:
        if o.type.name == "MonoBehaviour" and n < 3:
            try:
                t = o.read_typetree()
                print("TYPETREE OK keys:", list(t.keys())[:20] if isinstance(t, dict) else str(t)[:200])
                n += 1
            except Exception as e:
                print("TYPETREE ERR", type(e).__name__, str(e)[:150])
                n += 1
except Exception as e:
    print("MB ERR", type(e).__name__, str(e)[:300])
