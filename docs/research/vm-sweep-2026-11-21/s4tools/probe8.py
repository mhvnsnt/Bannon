import sys, UnityPy, json
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
B = "/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/Gang Beasts_Data/StreamingAssets/aa/StandaloneWindows64-LocalBundles/"
env = UnityPy.load(B + "core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle")
env.load_file(open(B + "5bc3b817c341dd2d856f685e7d48240d.bundle", "rb"))
objs = {o.path_id: o for o in env.objects}
def name_of(o):
    if o is None: return "?"
    try: return o.read().m_Name
    except Exception: return "?"
def go_name(mb_obj):
    try:
        d = mb_obj.read()
        return name_of(objs.get(d.m_GameObject.path_id))
    except Exception: return "?"
def script_name(mb_obj):
    try:
        s = mb_obj.read().m_Script.read()
        return getattr(s, "m_ClassName", "?") or "?"
    except Exception: return "?"
def clean(v, depth=0):
    if depth > 4: return "..."
    if isinstance(v, dict):
        return {k: clean(x, depth+1) for k, x in v.items() if k not in ("m_GameObject","m_Script","m_Enabled","m_Name","actor","localTransform","thisTransform","thisGameObject","cachedTransform")}
    if isinstance(v, list):
        return [clean(x, depth+1) for x in v[:12]]
    if isinstance(v, float):
        return round(v, 4)
    return v
# root MBs on the NORMAL prefab (exact name match)
targets = {"Actor", "StatusHandeler", "AIProfile", "BodyHandeler_HumanoidMediumEctomorphv2", "EffectsHandeler", "InputState", "Breath"}
for o in env.objects:
    if o.type.name == "MonoBehaviour":
        sn = script_name(o)
        gn = go_name(o)
        if sn in targets and gn == "actor_humanoidMediumEctomorph":
            try:
                t = o.read_typetree()
                print("##### " + sn + " @ " + gn)
                print(json.dumps(clean(t), indent=1, default=str)[:6000])
            except Exception as e:
                print("##### " + sn + " TYPETREE ERR " + str(e)[:150])
print("##### COLLISIONHANDELER per body part (normal prefab only) #####")
for o in env.objects:
    if o.type.name == "MonoBehaviour" and script_name(o) == "CollisionHandeler":
        gn = go_name(o)
        try:
            t = o.read_typetree()
            print(gn + ": grabCheck=" + str(t.get("grabCheck")) + " groundCheck=" + str(t.get("groundCheck")) + " damageCheck=" + str(t.get("damageCheck")) + " dmgMinVel=" + str(t.get("damageMinimumVelocity")) + " dmgMod=" + str(t.get("damageModifier")) + " partType=" + str(t.get("partType")) + " emitSounds=" + str(t.get("emitSounds")) + " emitParticles=" + str(t.get("emitParticals")) + " soundsMinVel=" + str(t.get("soundsMinimumVelocity")))
        except Exception as e:
            print(gn + " ERR " + str(e)[:100])
print("##### INTERACTABLEOBJECT per body part #####")
for o in env.objects:
    if o.type.name == "MonoBehaviour" and script_name(o) == "InteractableObject":
        gn = go_name(o)
        try:
            t = o.read_typetree()
            print(gn + ": priority=" + str(t.get("legacyPriorityModifier")) + " grab=" + str(t.get("legacyGrabModifier")) + " damage=" + str(t.get("legacyDamageModifier")) + " partOfRagdoll=" + str(t.get("legacyPartOfRagdoll")) + " checkVel=" + str(t.get("legacyCheckVelocity")) + " alwaysDrain=" + str(t.get("legacyAlwaysDrain")) + " movingPlatform=" + str(t.get("legacyMovingPlatform")))
        except Exception as e:
            print(gn + " ERR " + str(e)[:100])
print("##### GRABCOLLISIONHANDLER / GROUNDCOLLISION / SIMPLEBUOYANCY / SEGMENTSUPPRESSOR / DOMINANTRIGIDBODY #####")
for o in env.objects:
    if o.type.name == "MonoBehaviour" and script_name(o) in ("GrabCollisionHandler", "GroundCollisionHandler", "SimpleBuoyancy", "SegmentSuppressor", "DominantRigidbody"):
        gn = go_name(o)
        try:
            t = o.read_typetree()
            print(script_name(o) + " @ " + gn + ": " + json.dumps(clean(t), default=str)[:500])
        except Exception as e:
            print(script_name(o) + " @ " + gn + " ERR " + str(e)[:100])
