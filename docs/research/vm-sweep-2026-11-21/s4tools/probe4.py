import sys, UnityPy
UnityPy.config.FALLBACK_UNITY_VERSION = "2021.3.33f1"
path = sys.argv[1]
env = UnityPy.load(path)
objs = {o.path_id: o for o in env.objects}
def vec(v):
    try: return (round(v.x,3), round(v.y,3), round(v.z,3))
    except Exception: pass
    try: return (round(v["x"],3), round(v["y"],3), round(v["z"],3))
    except Exception: pass
    try: return tuple(round(x,3) for x in list(v))
    except Exception: return str(v)[:60]
def name_of(o):
    if o is None: return "?"
    try: return o.read().m_Name
    except Exception as e: return "ERR:"+str(e)[:50]
def comp_pid(cp):
    try: return cp.component.path_id
    except Exception:
        try: return cp["component"].path_id
        except Exception: return 0
print("######## HIERARCHY ########")
tparent, tgo = {}, {}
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
            for cp in d.m_Component:
                co = objs.get(comp_pid(cp))
                if co and co.type.name == "Transform":
                    go_transform[o.path_id] = co.path_id
        except Exception: pass
def depth(go_pid):
    t = go_transform.get(go_pid); n = 0
    while t and tparent.get(t, 0) != 0:
        t = tparent[t]; n += 1
        if n > 30: break
    return n
for o in env.objects:
    if o.type.name == "GameObject":
        try:
            d = o.read()
            comps = []
            for cp in d.m_Component:
                co = objs.get(comp_pid(cp))
                comps.append(co.type.name if co else "?")
            print("  "*depth(o.path_id) + d.m_Name + " :: " + ", ".join(comps))
        except Exception as e:
            print("GO ERR", type(e).__name__, str(e)[:100])
print("######## RIGIDBODIES ########")
for o in env.objects:
    if o.type.name == "Rigidbody":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            print(name_of(go) + ": mass=" + str(d.m_Mass) + " drag=" + str(d.m_Drag) + " angDrag=" + str(d.m_AngularDrag) + " grav=" + str(d.m_UseGravity) + " kin=" + str(d.m_IsKinematic) + " interp=" + str(d.m_Interpolate) + " collDet=" + str(d.m_CollisionDetection) + " constr=" + str(d.m_Constraints) + " CoM=" + str(vec(d.m_CenterOfMass)) + " inertia=" + str(vec(d.m_InertiaTensor)))
        except Exception as e:
            print("RB ERR", type(e).__name__, str(e)[:150])
print("######## CONFIGURABLE JOINTS ########")
def lim(l):
    try: return "lim=" + str(l.m_Limit) + " bnc=" + str(l.m_Bounciness) + " cd=" + str(l.m_ContactDistance)
    except Exception: return str(l)[:80]
def drv(v):
    try: return "spr=" + str(v.m_Spring) + " dmp=" + str(v.m_Damper) + " maxF=" + str(v.m_MaximumForce)
    except Exception: return str(v)[:80]
for o in env.objects:
    if o.type.name == "ConfigurableJoint":
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            cbname = "?"
            if d.m_ConnectedBody:
                cb = objs.get(d.m_ConnectedBody.path_id)
                if cb:
                    try: cbname = name_of(objs.get(cb.read().m_GameObject.path_id))
                    except Exception: pass
            print(name_of(go) + " -> " + cbname + ": axis=" + str(vec(d.m_Axis)) + " sec=" + str(vec(d.m_SecondaryAxis)) + " lin=" + str(d.m_XMotion) + "/" + str(d.m_YMotion) + "/" + str(d.m_ZMotion) + " ang=" + str(d.m_AngularXMotion) + "/" + str(d.m_AngularYMotion) + "/" + str(d.m_AngularZMotion))
            print("   linLim=" + str(d.m_LinearLimit.m_Limit) + " lowX=" + lim(d.m_LowAngularXLimit) + " highX=" + lim(d.m_HighAngularXLimit) + " Y=" + lim(d.m_AngularYLimit) + " Z=" + lim(d.m_AngularZLimit))
            print("   xDrv=" + drv(d.m_XDrive) + " yDrv=" + drv(d.m_YDrive) + " zDrv=" + drv(d.m_ZDrive) + " angXDrv=" + drv(d.m_AngularXDrive) + " angYZDrv=" + drv(d.m_AngularYZDrive) + " slerp=" + drv(d.m_SlerpDrive) + " proj=" + str(d.m_ProjectionMode) + "/" + str(d.m_ProjectionDistance) + "/" + str(d.m_ProjectionAngle) + " break=" + str(d.m_BreakForce) + "/" + str(d.m_BreakTorque))
        except Exception as e:
            print("CJ ERR", type(e).__name__, str(e)[:200])
print("######## COLLIDERS ########")
for o in env.objects:
    if o.type.name in ("SphereCollider","CapsuleCollider","BoxCollider"):
        try:
            d = o.read()
            go = objs.get(d.m_GameObject.path_id)
            extra = ""
            if o.type.name == "SphereCollider": extra = "r=" + str(d.m_Radius)
            if o.type.name == "CapsuleCollider": extra = "r=" + str(d.m_Radius) + " h=" + str(d.m_Height) + " dir=" + str(d.m_Direction)
            if o.type.name == "BoxCollider": extra = "size=" + str(vec(d.m_Size))
            mat = "none"
            try:
                if d.m_Material: mat = name_of(objs.get(d.m_Material.path_id))
            except Exception: pass
            print(name_of(go) + " [" + o.type.name + "]: center=" + str(vec(d.m_Center)) + " " + extra + " trigger=" + str(d.m_IsTrigger) + " mat=" + mat)
        except Exception as e:
            print("COL ERR", type(e).__name__, str(e)[:150])
print("######## PHYSIC MATERIALS ########")
for o in env.objects:
    if o.type.name == "PhysicMaterial":
        try:
            d = o.read()
            print(d.m_Name + ": dynF=" + str(d.m_DynamicFriction) + " statF=" + str(d.m_StaticFriction) + " bnc=" + str(d.m_Bounciness) + " fComb=" + str(d.m_FrictionCombine) + " bComb=" + str(d.m_BounceCombine))
        except Exception as e:
            print("PM ERR", e)
print("######## MONOBEHAVIOUR SCRIPTS ########")
from collections import Counter
sc = Counter()
mb_by_script = {}
for o in env.objects:
    if o.type.name == "MonoBehaviour":
        try:
            d = o.read()
            s = d.m_Script.get_obj()
            nm = s.read().name if s else "?"
            sc[nm] += 1
            go = objs.get(d.m_GameObject.path_id)
            mb_by_script.setdefault(nm, []).append(name_of(go))
        except Exception as e:
            sc["ERR:"+str(e)[:40]] += 1
for k, v in sc.most_common():
    print(str(v) + "x " + k + "  @ " + ", ".join(mb_by_script.get(k, [])[:6]))
