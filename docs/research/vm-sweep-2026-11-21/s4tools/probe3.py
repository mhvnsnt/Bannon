import sys, UnityPy, json
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
path = sys.argv[1]
env = UnityPy.load(path)
objs = {}
for o in env.objects:
    objs[o.path_id] = o
def name_of(o):
    try:
        d = o.read()
        return getattr(d, "m_Name", "?")
    except Exception as e:
        return "ERR:"+str(e)[:60]
# GameObjects + their components
print("######## HIERARCHY ########")
gos = [o for o in env.objects if o.type.name == "GameObject"]
# build transform parent map
tparent = {}
tgo = {}
for o in env.objects:
    if o.type.name == "Transform":
        try:
            d = o.read()
            tparent[o.path_id] = d.m_Father.path_id if d.m_Father else 0
            tgo[o.path_id] = d.m_GameObject.path_id if d.m_GameObject else 0
        except Exception: pass
go_transform = {}
for o in env.objects:
    if o.type.name == "GameObject":
        try:
            d = o.read()
            for comp in d.m_Component:
                co = objs.get(comp["component"].path_id)
                if co and co.type.name == "Transform":
                    go_transform[o.path_id] = co.path_id
        except Exception: pass
def depth(go_pid):
    t = go_transform.get(go_pid)
    n = 0
    while t and tparent.get(t, 0) != 0:
        t = tparent[t]; n += 1
        if n > 30: break
    return n
for o in gos:
    try:
        d = o.read()
        comps = []
        for comp in d.m_Component:
            co = objs.get(comp["component"].path_id)
            comps.append(co.type.name if co else "?")
        print("  "*depth(o.path_id) + d.m_Name + " [" + str(o.path_id) + "] :: " + ", ".join(comps))
    except Exception as e:
        print("GO ERR", e)
print("######## RIGIDBODIES ########")
for o in env.objects:
    if o.type.name == "Rigidbody":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            print(f"{name_of(go)}: mass={d.m_Mass} drag={d.m_Drag} angDrag={d.m_AngularDrag} grav={d.m_UseGravity} kinematic={d.m_IsKinematic} interp={d.m_Interpolate} collDetect={d.m_CollisionDetection} constraints={d.m_Constraints} centerMass={tuple(round(x,3) for x in d.m_CenterOfMass.values()) if hasattr(d.m_CenterOfMass,values) else d.m_CenterOfMass} inertia={tuple(round(x,3) for x in d.m_InertiaTensor.values()) if hasattr(d.m_InertiaTensor,values) else d.m_InertiaTensor}")
        except Exception as e:
            print("RB ERR", type(e).__name__, str(e)[:150])
print("######## CONFIGURABLE JOINTS ########")
for o in env.objects:
    if o.type.name == "ConfigurableJoint":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            cb = objs.get(d.m_ConnectedBody.path_id) if d.m_ConnectedBody else None
            cbname = "?"
            if cb:
                try: cbname = name_of(objs.get(cb.read().m_GameObject.path_id))
                except Exception: pass
            def lim(l):
                try: return f"min={l.m_Limit} bounc={l.m_Bounciness} contactDist={l.m_ContactDistance}"
                except Exception: return str(l)[:80]
            def drv(v):
                try: return f"spring={v.m_Spring} damp={v.m_Damper} maxF={v.m_MaximumForce}"
                except Exception: return str(v)[:80]
            print(f"{name_of(go)} -> {cbname}: axis={tuple(round(x,2) for x in d.m_Axis.values())} secAxis={tuple(round(x,2) for x in d.m_SecondaryAxis.values())} xMotion={d.m_XMotion} yMotion={d.m_YMotion} zMotion={d.m_ZMotion} angX={d.m_AngularXMotion} angYZ={d.m_AngularYMotion}/{d.m_AngularZMotion}")
            print(f"   linLimit={d.m_LinearLimit.m_Limit if hasattr(d.m_LinearLimit,m_Limit) else d.m_LinearLimit} lowAngX={lim(d.m_LowAngularXLimit)} highAngX={lim(d.m_HighAngularXLimit)} angY={lim(d.m_AngularYLimit)} angZ={lim(d.m_AngularZLimit)}")
            print(f"   xDrive={drv(d.m_XDrive)} yDrive={drv(d.m_YDrive)} zDrive={drv(d.m_ZDrive)} angXDrive={drv(d.m_AngularXDrive)} angYZDrive={drv(d.m_AngularYZDrive)} slerpDrive={drv(d.m_SlerpDrive)} projMode={d.m_ProjectionMode} projDist={d.m_ProjectionDistance} projAng={d.m_ProjectionAngle} breakF={d.m_BreakForce} breakT={d.m_BreakTorque}")
        except Exception as e:
            print("CJ ERR", type(e).__name__, str(e)[:200])
print("######## COLLIDERS ########")
for o in env.objects:
    if o.type.name in ("SphereCollider","CapsuleCollider","BoxCollider"):
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            extra = ""
            if o.type.name == "SphereCollider": extra = f"r={d.m_Radius}"
            if o.type.name == "CapsuleCollider": extra = f"r={d.m_Radius} h={d.m_Height} dir={d.m_Direction}"
            if o.type.name == "BoxCollider": extra = f"size={tuple(round(x,3) for x in d.m_Size.values())}"
            mat = "none"
            try:
                if d.m_Material: mat = name_of(objs.get(d.m_Material.path_id))
            except Exception: pass
            print(f"{name_of(go)} [{o.type.name}]: center={tuple(round(x,3) for x in d.m_Center.values())} {extra} trigger={d.m_IsTrigger} mat={mat}")
        except Exception as e:
            print("COL ERR", type(e).__name__, str(e)[:150])
print("######## PHYSIC MATERIALS ########")
for o in env.objects:
    if o.type.name == "PhysicMaterial":
        try:
            d = o.read()
            print(f"{d.m_Name}: dynFric={d.m_DynamicFriction} statFric={d.m_StaticFriction} bounc={d.m_Bounciness} fricCombine={d.m_FrictionCombine} bounceCombine={d.m_BounceCombine}")
        except Exception as e:
            print("PM ERR", e)
print("######## MONOBEHAVIOUR SCRIPTS ########")
from collections import Counter
sc = Counter()
for o in env.objects:
    if o.type.name == "MonoBehaviour":
        try:
            d = o.read()
            s = d.m_Script.get_obj()
            sc[s.read().name if s else "?"] += 1
        except Exception as e:
            sc["ERR:"+str(e)[:40]] += 1
for k, v in sc.most_common():
    print(f"{v}x {k}")
