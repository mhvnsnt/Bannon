import sys, json
sys.path.insert(0, "/home/hatch/workspace/koc2-vpw2-moveside/anim-side-by-side/work")
import bpy
from mathutils import Vector
import render_clip_blender as R
argv = sys.argv[sys.argv.index("--") + 1:]
clip_path, frame = argv[0], int(argv[1])
bpy.ops.wm.read_factory_settings(use_empty=True)
clip = R.load_clip(clip_path)
arm = R.import_glb("work/models/BANNON_repaired.glb", "X")
rig = R.Rig(arm)
drv = R.Driver(arm, rig, clip, (0, 0, 0))
k = clip["keys"][frame]
joints = {j: rig.convert(v) for j, v in k["pose"].items()}
M = drv.pose_frame(joints)
print(f"clip pelvis {k['pose']['pelvis']} head {k['pose']['head']} ftL {k['pose']['ftL']} ftR {k['pose']['ftR']}")
print(f"rig fwd={tuple(round(v,2) for v in rig.fwd)} left={tuple(round(v,2) for v in rig.left)}")
for bname in ["Hips", "LeftUpLeg", "LeftLeg", "LeftFoot", "RightUpLeg", "RightLeg", "Spine", "Head"]:
    bn = rig.bone(bname)
    if bn in M:
        head = M[bn].translation
        tail = M[bn] @ Vector((0, drv.length[bn], 0))
        print(f"{bname:12s} head=({head.x:+.2f},{head.y:+.2f},{head.z:+.2f}) tail=({tail.x:+.2f},{tail.y:+.2f},{tail.z:+.2f}) len={drv.length[bn]:.2f}")
print("ankle_z:", drv.ankle_z(M))
