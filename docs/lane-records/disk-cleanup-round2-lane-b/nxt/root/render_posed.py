# DEPRECATED 2026-11-22 (idle-rig-fix lane): the fake Euler pose in this
# script tilts every posed render ~17 deg sideways (spine Z +0.3 on a
# single joint, asymmetric). The pose function below now raises.
# Use tools/mcd2glb/render_posed.py in the Bannon repo instead — it
# applies a REAL 2K26 idle frame (Entrance 8407 f1355).
"""Render GLBs to POSED front + back PNG proofs (Cycles CPU, 32 samples,
768x1024). Based on tools/mcd2glb/render_fixed.py (same lighting/framing),
plus a relaxed-stance pose: arms lowered from the T-pose, elbows slightly
bent, slight spine twist + head turn. Bind-pose renders alone are NOT
enough (Mars's standing rule).

Pose is mesh-space: shoulders rotate about the armature Y axis (arms
lower ~45 deg), elbows bend forward ~20 deg about X, slight spine twist
+ head turn about Z — each rotation conjugated about the bone's
MESH-space joint position. MCD GLBs have a Z-mirrored skeleton (bone
heads at z' = 2*hips_z - z_mesh, proven on bray_wyatt_2016), so the
pivot is un-mirrored; YOBJ GLBs are not mirrored. Works on both MCD
and merged YOBJ GLBs — both use J_ bone names. Bones that are missing
are skipped, never fatal. Props (no armature) render unposed.

Usage: blender -b --python render_posed.py [-- <glb_dir> <out_dir> [name ...]]
Defaults: converted-textured/ -> renders/ next to this script's workdir.
With names: only those GLB basenames (no extension).

Run detached: nohup xvfb-run -a blender -b --python render_posed.py > render_posed.log 2>&1 &
"""
import glob, math, os, sys
import bpy
from mathutils import Matrix, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
# Defaults only — argv is parsed inside main(), NOT at import time.
# (Module-level parsing + makedirs ran on import and created stray
# directories named after diagnostic scripts' argv.)
GLB_DIR = os.path.join(HERE, "converted-textured")
OUT_DIR = os.path.join(HERE, "renders")
ONLY = None


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures,
                 bpy.data.actions):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def _rot_about(p, quat):
    """4x4 armature-space rotation about point p (Vector) by quat."""
    R = quat.to_matrix().to_4x4()
    T = Matrix.Translation(p)
    return T @ R @ T.inverted()


def _mesh_pivot(arm_obj, bone_name, mirrored, hips_z):
    """Joint position in MESH space.

    MCD-converted GLBs carry a Z-mirrored skeleton: the bone heads sit
    at z' = 2*hips_z - z_mesh (proven on bray_wyatt_2016: head bone at
    z=0.40 while the head mesh is at z=1.58..1.95; the .mcd source data
    itself stores skeleton and mesh in opposite vertical frames, and
    the converter faithfully preserves both). YOBJ GLBs are NOT
    mirrored (head bone inside the head mesh). Posing must rotate about
    the mesh-space joint, NOT the mirrored bone head — rotating about
    the mirrored pivot (~0.8 m off) is what stretched the arms into
    ribbons in the first two attempts.
    """
    h = arm_obj.data.bones[bone_name].head_local
    if mirrored:
        return Vector((h.x, h.y, 2.0 * hips_z - h.z))
    return Vector(h)


def apply_mesh_rotation(arm_obj, bone_name, quat, pivot):
    """Rotate one pose bone by `quat` (armature space) about `pivot`
    (armature-space mesh joint position). The bone's current posed
    matrix already includes ancestor poses (pose in parent-first order
    with a view-layer update between bones), so matrix_basis is the
    conjugation of the pivot rotation by the CURRENT posed matrix.
    Returns success."""
    pb = arm_obj.pose.bones.get(bone_name)
    if pb is None:
        return False
    bpy.context.view_layer.update()
    m_cur = pb.matrix.copy()
    g_prime = _rot_about(pivot, quat) @ m_cur
    pb.matrix_basis = m_cur.inverted() @ g_prime
    return True


def pose_model(arm_obj, shoulder_deg=45.0):
    raise RuntimeError(
        "DEPRECATED 2026-11-22 (idle-rig-fix): this script's fake Euler pose "
        "tilts every render sideways. Use the fixed tools/mcd2glb/render_posed.py "
        "in the Bannon repo (real 2K26 idle frame) instead.")
    """Relaxed stance. Returns the list of bones posed.

    Mesh-space rotations, parent-first order: shoulders rotate about
    the armature Y axis (arms lower ~45 deg), elbows bend forward
    ~20 deg about X, slight spine twist + head turn about Z. Pivots
    are tracked through ancestor rotations (the elbow's pivot moves
    with the shoulder rotation).
    shoulder_deg: per-model override — long ribbon/tassel meshes (Demon
    Finn's wrist strips) swing into X shapes at 45 deg but hang
    naturally with the arms nearly straight down.
    """
    posed = []
    arm = arm_obj.data
    hips_z = None
    mirrored = False
    if "J_Hips" in arm.bones and "J_Head" in arm.bones:
        hips_z = arm.bones["J_Hips"].head_local.z
        mirrored = arm.bones["J_Head"].head_local.z < hips_z
    # Shoulders then elbows, per side. YOBJ (2K19, unmirrored) bodies
    # weight their shoulder-cap verts partly to the clavicles; leaving
    # the clavicles at rest while the shoulders drop 45 deg leaves a
    # flat shelf across the collarbone (proven on skip_90902: the slab
    # survived hiding the torso mesh). Real shoulders rotate the
    # clavicle ~1/3 of the arm angle (scapulohumeral rhythm), so rotate
    # it too — YOBJ only (MCD bodies are one continuous mesh and the
    # current MCD renders already pass). Clavicle is the shoulder's
    # parent, so it rotates first and the shoulder pivot follows it.
    for side, ang in (("L", math.radians(shoulder_deg)),
                      ("R", math.radians(-shoulder_deg))):
        sh = "J_Shoulder_" + side
        el = "J_Elbow_" + side
        cl = "J_Clavicle_" + side
        sh_rot = None
        cl_rot = None
        if not mirrored and cl in arm.bones:
            p_cl = _mesh_pivot(arm_obj, cl, mirrored, hips_z)
            q = Matrix.Rotation(ang / 3.0, 4, 'Y').to_quaternion()
            if apply_mesh_rotation(arm_obj, cl, q, p_cl):
                posed.append(cl)
                cl_rot = _rot_about(p_cl, q)
        if sh in arm.bones:
            p_sh = _mesh_pivot(arm_obj, sh, mirrored, hips_z)
            if cl_rot is not None:
                p_sh = cl_rot @ p_sh
            q = Matrix.Rotation(ang, 4, 'Y').to_quaternion()
            if apply_mesh_rotation(arm_obj, sh, q, p_sh):
                posed.append(sh)
                sh_rot = _rot_about(p_sh, q)
        # Elbow: bend forearm forward ~20 deg (around armature X).
        if el in arm.bones:
            p_el = _mesh_pivot(arm_obj, el, mirrored, hips_z)
            if cl_rot is not None:
                p_el = cl_rot @ p_el
            if sh_rot is not None:
                p_el = sh_rot @ p_el
            q = Matrix.Rotation(math.radians(-20), 4, 'X').to_quaternion()
            if apply_mesh_rotation(arm_obj, el, q, p_el):
                posed.append(el)
    # Slight spine twist + head turn (around armature Z).
    spine_rot = None
    if "J_Spine1" in arm.bones:
        p_sp = _mesh_pivot(arm_obj, "J_Spine1", mirrored, hips_z)
        q = Matrix.Rotation(0.06, 4, 'Z').to_quaternion()
        if apply_mesh_rotation(arm_obj, "J_Spine1", q, p_sp):
            posed.append("J_Spine1")
            spine_rot = _rot_about(p_sp, q)
    if "J_Head" in arm.bones:
        p_hd = _mesh_pivot(arm_obj, "J_Head", mirrored, hips_z)
        if spine_rot is not None:
            p_hd = spine_rot @ p_hd
        q = Matrix.Rotation(0.12, 4, 'Z').to_quaternion()
        if apply_mesh_rotation(arm_obj, "J_Head", q, p_hd):
            posed.append("J_Head")
    bpy.context.view_layer.update()
    return posed


def setup_camera_lights(size):
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    dist = max((size.z / 2 * 1.12) / math.tan(fov_v / 2),
               (max(size.x, size.y) / 2 * 1.12) / math.tan(fov_h / 2))
    world = bpy.data.worlds["World"]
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
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"
    return cam, dist


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    # Delete the importer's Icosphere artifact(s): Blender's glTF importer
    # synthesizes a +-1 m sphere object ("Icosphere", "Icosphere.001", ...)
    # that is NOT in the file. On the first import it is named exactly
    # "Icosphere" (the bounds exclusion below caught it); on later imports
    # in the same process it becomes "Icosphere.001" and the exact-match
    # exclusion missed it — the +-1 m bounds made every batch render after
    # the first small in frame with empty space below (wave 3i, 2026-11-21).
    for o in list(bpy.context.scene.objects):
        if o.type == "MESH" and o.name.startswith("Icosphere"):
            bpy.data.objects.remove(o, do_unlink=True)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    posed = []
    if arms:
        # Per-model shoulder override (see pose_model): Demon Finn's long
        # wrist ribbons hang PERPENDICULAR to the forearm (rigid tassels),
        # so they stick out sideways at any large arm angle (45 deg: up-out
        # diagonals; 80 deg: horizontal star). At 20 deg they hang nearly
        # straight down from the slightly-lowered arms. Verified by eye.
        # YOBJ (2K19) bodies are separate torso/arm meshes with a hard seam
        # at the shoulder: at 45 deg the deltoid caps shear into a flat
        # shelf across the collarbone (proven on skip_90902 — the slab
        # survived hiding the torso AND rotating the clavicles). At 20 deg
        # the seam barely opens and the shelf stays hidden.
        deg = 20.0 if name == "finn_balor_demon_20" else 45.0
        if deg == 45.0 and "yobj" in glb_path:
            deg = 20.0
        posed = pose_model(arms[0], deg)
        bpy.context.view_layer.update()
    corners = []
    for o in meshes:
        # Backstop for the importer's Icosphere artifact (also deleted
        # after import above): a +-1 m sphere that would otherwise
        # dominate the framing once the arms come down. Prefix match —
        # later imports in one process name it "Icosphere.001".
        if o.name.startswith("Icosphere"):
            continue
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    cam, dist = setup_camera_lights(size)
    for view, direction in (("front", Vector((0.45, -1.0, 0.22))),
                            ("back", Vector((0.45, 1.0, 0.22)))):
        cam.location = direction.normalized() * dist
        look_at(cam, Vector((0, 0, 0)))
        out = os.path.join(OUT_DIR, f"{name}_{view}.png")
        bpy.context.scene.render.filepath = out
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} {view} -> {out} (posed: {len(posed)} bones)",
              flush=True)
    return True


def main():
    global GLB_DIR, OUT_DIR, ONLY
    _argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    if len(_argv) > 0:
        GLB_DIR = _argv[0]
    if len(_argv) > 1:
        OUT_DIR = _argv[1]
    if len(_argv) > 2:
        ONLY = set(_argv[2:])
    os.makedirs(OUT_DIR, exist_ok=True)
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    if ONLY:
        files = [f for f in files
                 if os.path.splitext(os.path.basename(f))[0] in ONLY]
    print(f"posed batch render: {len(files)} GLBs", flush=True)
    ok = fail = skipped = 0
    for glb in files:
        name = os.path.splitext(os.path.basename(glb))[0]
        # Resumable: skip GLBs whose front+back renders already exist
        # (runtime restarts kill long batches; relaunch just continues).
        front = os.path.join(OUT_DIR, f"{name}_front.png")
        back = os.path.join(OUT_DIR, f"{name}_back.png")
        if (os.path.exists(front) and os.path.getsize(front) > 0
                and os.path.exists(back) and os.path.getsize(back) > 0):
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
    print(f"POSED BATCH RENDER DONE: {ok} ok, {fail} failed, "
          f"{skipped} skipped", flush=True)


if __name__ == "__main__":
    # Guarded: diagnostic scripts import pose_model from this module, and
    # an unguarded main() would run the batch render on import (it did —
    # it created stray dirs named after the diagnostics' argv).
    main()
