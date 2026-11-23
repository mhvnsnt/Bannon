import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
# Hide PRP and KAT (+ icospheres), keep MSL only
for obj in bpy.data.objects:
    if obj.name.startswith('yos3_PRP') or obj.name.startswith('yos3_KAT') or 'Icosphere' in obj.name:
        obj.hide_render = True
scene = bpy.context.scene
scene.cycles.samples = 32
scene.render.resolution_x = 512
scene.render.resolution_y = 640
scene.render.filepath = "/home/hatch/workspace/bannon-tekken-convert/renders/msl_only_front.png"
# Reuse the saved camera (front view) — the .blend saved the BACK camera position; reset to front
import mathutils
cam = bpy.data.objects['Cam']
mins = mathutils.Vector((-0.782, -1.063, 0.001)); maxs = mathutils.Vector((0.782, 0.748, 1.937))
center = (mins + maxs) / 2.0
dist = (maxs.z - mins.z) * 2.2
cam.location = (center.x, center.y - dist, center.z)
direction = center - cam.location
cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
bpy.ops.render.render(write_still=True)
print("RENDERED msl_only_front.png")
