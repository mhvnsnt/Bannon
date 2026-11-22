import UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
B = "/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/StreamingAssets/aa/StandaloneWindows64-LocalBundles/"
env2 = UnityPy.load("/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/globalgamemanagers")
for o in env2.objects:
    if o.type.name == "TimeManager":
        d = o.read()
        print("TimeManager attrs:", [a for a in dir(d) if not a.startswith("_") and a[0].islower()])
        for k in ["fixedTimestep", "maximumAllowedTimestep", "timeScale", "maximumParticleTimestep"]:
            try: print(" ", k, "=", getattr(d, k))
            except Exception as e: print(" ", k, "ERR", str(e)[:60])
    if o.type.name == "Physics2DSettings":
        print("Physics2D present")
env = UnityPy.load(B + "core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle")
objs = {o.path_id: o for o in env.objects}
# root transforms: find GameObjects named actor_humanoidMediumEctomorph* and their Transform scale/position
for o in env.objects:
    if o.type.name == "GameObject":
        try:
            d = o.read()
            if d.m_Name.startswith("actor_humanoidMediumEctomorph"):
                print("ROOT GO:", d.m_Name)
        except Exception: pass
for o in env.objects:
    if o.type.name == "Transform":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            nm = go.read().m_Name if go else "?"
            if nm.startswith("actor_humanoidMediumEctomorph"):
                print(nm, "pos=", d.m_LocalPosition, "scale=", d.m_LocalScale)
        except Exception as e: print("T ERR", str(e)[:80])
