#!/usr/bin/env python3
"""WK1/WK2 idle + bind renders for converted GLBs (Cycles CPU, 64 samples,
768x1024, FRONT + 3/4 views, bind pose + real 2K26 idle).

Adapted from the Goldust lane's render_goldust.py (proven). Differences:
- WK GLBs carry the native 129-bone Biped skeleton (Bip L Thigh, ...),
  NOT 2K26 J_ names. The idle pose JSON is keyed by 2K26 names, so the
  conjugation retarget maps each 2K26 pose bone to its WK counterpart
  via wk_bip_to_j.json (next to this script) before conjugating:
    T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g
  where B_r = fixed-rig rest world (ref_rest_world.json, 2K26 name) and
  B_g = the WK pose bone's matrix_local (WK name). Direct pose
  application MANGLES raw-converter skeletons (mirrored rest frames) —
  never apply the pose directly. Run verify_wk_retarget.py FIRST.
- Renders BOTH bind pose (front + 3/4) and idle pose (front + 3/4):
  bind shows the raw conversion; idle shows the retargeted pose.

Usage (local Muse VM Blender — see AGENTS.md env fixes):
  XDG_RUNTIME_DIR=/tmp/xdg-runtime LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu \
    xvfb-run -a ~/workspace/bin/blender-4.0.2-linux-x64/blender -b --python render_wk.py \
    -- [glb_dir] [out_dir] [ONLY names...] [--bind-only]
Defaults: glb_dir = ./glbs, out_dir = ./renders (next to this script).
--bind-only: render bind front + 3/4 only (fast ID renders; skips the
idle pose + idle views). Pass it as the LAST argument.
Pose JSON + ref rest: the Goldust lane's files (absolute paths below).
Resumable: GLBs whose four renders already exist are skipped.
"""
import glob, json, math, os, sys
import bpy
from mathutils import Matrix, Quaternion, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
GLB_DIR = os.path.join(HERE, "glbs")
OUT_DIR = os.path.join(HERE, "renders")
ONLY = set()
GOLD = "/home/hatch/workspace/bannon-goldust-showme"
POSE_JSON = os.environ.get("BANNON_IDLE_POSE",
                           os.path.join(GOLD, "idle_pose_2k26.json"))
REF_REST_JSON = os.path.join(GOLD, "ref_rest_world.json")
NAME_MAP_JSON = os.path.join(HERE, "wk_bip_to_j.json")

POSE = json.load(open(POSE_JSON))
REF_REST = json.load(open(REF_REST_JSON))
NAME_MAP = {k: v for k, v in json.load(open(NAME_MAP_JSON)).items()
            if not k.startswith("_")}
REF_GLB = "/home/hatch/workspace/bannon-idle-rig-fix/rigged/john_ford_default_rigged.glb"
D_REF = None  # ref world deformations, computed once in main()
print(f"IDLE POSE: {POSE.get('move_name')} f={POSE.get('clip_frame')} "
      f"({len(POSE['bones'])} bones)", flush=True)
print(f"REF REST: {len(REF_REST)} bones; NAME MAP: {len(NAME_MAP)} "
      f"2K26->WK pairs", flush=True)


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def compute_ref_deformations():
    """Pose the fixed ref rig directly (proven method) and return its
    per-joint world deformations D = M_pose @ B_rest^-1. Computed once
    per session; the WK retarget below reuses them for every GLB."""
    global D_REF
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=REF_GLB)
    arm = next(o for o in bpy.context.scene.objects if o.type == "ARMATURE")
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    for name, tr in POSE["bones"].items():
        if name in pb:
            q = tr["q"]
            loc = tr["loc"]
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            pb[name].location = Vector((loc[0], loc[1], loc[2]))
    bpy.context.view_layer.update()
    D_REF = {}
    for b in pb:
        D_REF[b.name] = Matrix(b.matrix) @ Matrix(b.bone.matrix_local).inverted()
    print(f"  REF deformations: {len(D_REF)} joints", flush=True)
    return D_REF


def pose_model(arm_obj=None):
    """Apply the real 2K26 idle frame to the armature.

    - Universal-rig GLBs (J_ names, re-rigged by retarget_wk.py): the
      pose JSON is keyed by J_ names, so it applies DIRECTLY — no
      retarget needed (the rig IS the fixed rig).
    - Native WK GLBs (Bip names): EXPLICIT FORMULA retarget (see
      verify_wk_retarget.pose_retarget): the local pose transform is
      solved from the desired world matrices, so it is exact even
      where the WK hierarchy differs from the ref (2 spine segments
      vs 3; the plain conjugation formula left a 10.315 deg error on
      the whole upper body from unmapped J_Spine2, and setting
      pb.matrix directly decomposes against stale parents). NO Euler
      rotations anywhere. Returns the number of bones posed."""
    arm = arm_obj
    if arm is None:
        arm = next((o for o in bpy.context.scene.objects
                    if o.type == "ARMATURE"), None)
    if arm is None:
        print("  IDLE: no armature — bind pose render", flush=True)
        return 0
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    if "J_Hips" in pb:
        # Universal rig: direct pose.
        applied = 0
        for name, tr in POSE["bones"].items():
            if name in pb:
                q = tr["q"]
                loc = tr["loc"]
                pb[name].rotation_quaternion = Quaternion(
                    (q[0], q[1], q[2], q[3]))
                pb[name].location = Vector((loc[0], loc[1], loc[2]))
                applied += 1
        bpy.context.view_layer.update()
        print(f"  IDLE-DIRECT (universal rig): applied {applied} bones",
              flush=True)
        return applied
    if D_REF is None:
        raise RuntimeError("D_REF not computed — main() must call "
                           "compute_ref_deformations() before rendering")
    rev_map = {v: k for k, v in NAME_MAP.items()}
    # Desired deformation per WK bone: mapped bones take their ref
    # target's D; UNMAPPED bones inherit their nearest mapped
    # ancestor's deformation (they carry no local pose of their own,
    # so they move with their parent — e.g. 'Bip Pelvis' inherits
    # 'Bip'/J_Hips; treating it as identity left a 2.604 deg error on
    # the whole leg chain).
    desD = {}

    def desired(bone):
        if bone.name in desD:
            return desD[bone.name]
        tgt = rev_map.get(bone.name)
        if tgt is not None and tgt in D_REF:
            d = D_REF[tgt]
        elif bone.parent is not None:
            d = desired(bone.parent)
        else:
            d = Matrix.Identity(4)
        desD[bone.name] = d
        return d

    applied = 0
    missing = []
    for j26 in POSE["bones"]:
        wk = NAME_MAP.get(j26)
        if wk is None or wk not in pb or j26 not in D_REF:
            missing.append(j26)
            continue
        bone = pb[wk].bone
        B_g = Matrix(bone.matrix_local)
        par = bone.parent
        if par is None:
            L_g = B_g
            M_par = Matrix.Identity(4)
        else:
            P_g = Matrix(par.matrix_local)
            L_g = P_g.inverted() @ B_g
            M_par = desired(par) @ P_g
        M_des = D_REF[j26] @ B_g
        T_g = L_g.inverted() @ M_par.inverted() @ M_des
        pb[wk].rotation_quaternion = T_g.to_quaternion()
        pb[wk].location = T_g.to_translation()
        applied += 1
    bpy.context.view_layer.update()
    print(f"  IDLE-RETARGET: applied {applied} bones"
          + (f", missing {len(missing)}: {missing[:8]}" if missing else ""),
          flush=True)
    return applied


def setup_scene(meshes):
    bpy.context.view_layer.update()
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2,
                     (min(zs)+max(zs))/2))
    size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    return size


def add_camera(size, direction, name):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    cam.location = direction.normalized()*dist
    look_at(cam, Vector((0, 0, 0)))
    return cam


def add_lights():
    world = bpy.data.worlds.get("World")
    if world is None:
        # read_factory_settings(use_empty=True) leaves no World block.
        world = bpy.data.worlds.new("World")
        bpy.context.scene.world = world
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    sun_data = bpy.data.lights.new("Key", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Key", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill_data = bpy.data.lights.new("Fill", "SUN")
    fill_data.energy = 1.0
    fill = bpy.data.objects.new("Fill", fill_data)
    bpy.context.scene.collection.objects.link(fill)
    fill.rotation_euler = (math.radians(70), 0, math.radians(-120))


def render_views(name, tag, size):
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = int(os.environ.get("WK_SAMPLES", "32"))
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"
    front_path = os.path.join(OUT_DIR, f"{name}_{tag}_front.png")
    if not (os.path.exists(front_path) and os.path.getsize(front_path) > 0):
        add_camera(size, Vector((0.0, -1.0, 0.15)), f"CamFront_{tag}")
        scene.render.filepath = front_path
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} {tag} front", flush=True)
    else:
        print(f"{name} {tag}: front exists, skipping", flush=True)
    threeq_path = os.path.join(OUT_DIR, f"{name}_{tag}_threeq.png")
    if not (os.path.exists(threeq_path) and os.path.getsize(threeq_path) > 0):
        add_camera(size, Vector((0.45, -1.0, 0.22)), f"CamThreeQ_{tag}")
        scene.render.filepath = threeq_path
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} {tag} 3/4", flush=True)
    else:
        print(f"{name} {tag}: 3/4 exists, skipping", flush=True)


BIND_ONLY = False


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    for o in list(bpy.context.scene.objects):
        if o.type == "MESH" and o.name == "Icosphere":
            bpy.data.objects.remove(o, do_unlink=True)
            print("  removed importer Icosphere artifact", flush=True)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    # bind pose first
    size = setup_scene(meshes)
    add_lights()
    render_views(name, "bind", size)
    if BIND_ONLY:
        return True
    # then idle (retargeted); re-frame after posing
    pose_model()
    size = setup_scene(meshes)
    render_views(name, "idle", size)
    return True


def main():
    global GLB_DIR, OUT_DIR, ONLY, BIND_ONLY
    _argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    if "--bind-only" in _argv:
        BIND_ONLY = True
        _argv = [a for a in _argv if a != "--bind-only"]
    if len(_argv) > 0:
        GLB_DIR = _argv[0]
    if len(_argv) > 1:
        OUT_DIR = _argv[1]
    if len(_argv) > 2:
        ONLY = set(_argv[2:])
    os.makedirs(OUT_DIR, exist_ok=True)
    if not BIND_ONLY:
        compute_ref_deformations()
    clear_scene()
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    if ONLY:
        files = [f for f in files
                 if os.path.splitext(os.path.basename(f))[0] in ONLY]
    print(f"WK batch render: {len(files)} GLBs", flush=True)
    ok = fail = skipped = 0
    for glb in files:
        name = os.path.splitext(os.path.basename(glb))[0]
        outs = [os.path.join(OUT_DIR, f"{name}_{t}_{v}.png")
                for t in ("bind", "idle") for v in ("front", "threeq")]
        if all(os.path.exists(o) and os.path.getsize(o) > 0 for o in outs):
            print(f"{name}: SKIP (renders exist)", flush=True)
            skipped += 1
            continue
        try:
            if render_one(name, glb):
                ok += 1
            else:
                fail += 1
        except Exception as e:
            print(f"{name}: FAILED: {e}", flush=True)
            fail += 1
    print(f"WK BATCH RENDER DONE: {ok} ok, {fail} failed, "
          f"{skipped} skipped", flush=True)


if __name__ == "__main__":
    main()
