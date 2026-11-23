import bpy, os, sys
from mathutils import Vector
name = "barbed_wire_strands_grab3d"
path = "/home/hatch/workspace/bannon-mangle-customize/parts/barbed_wire_strands_grab3d.glb"
bpy.ops.object.select_all(action="SELECT"); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=path)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs=[c.x for c in corners]; ys=[c.y for c in corners]; zs=[c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2,(min(ys)+max(ys))/2,(min(zs)+max(zs))/2))
size = max(max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs))
bpy.ops.object.light_add(type="SUN", location=(2,-3,5)); bpy.context.active_object.data.energy=3.0
bpy.ops.object.light_add(type="SUN", location=(-3,2,2)); bpy.context.active_object.data.energy=1.0
bpy.ops.object.camera_add(location=center+Vector((size*1.2,-size*1.6,size*0.6)))
cam=bpy.context.active_object
cam.rotation_euler=(center-cam.location).to_track_quat("-Z","Y").to_euler()
bpy.context.scene.camera=cam; cam.data.lens=50
scene=bpy.context.scene
scene.render.engine="CYCLES"; scene.cycles.samples=16; scene.cycles.device="CPU"; scene.cycles.use_denoising=False
scene.render.resolution_x=512; scene.render.resolution_y=512
scene.world=bpy.data.worlds.new("W"); scene.world.use_nodes=True
scene.world.node_tree.nodes["Background"].inputs[0].default_value=(0.85,0.85,0.85,1)
scene.render.filepath="/home/hatch/workspace/bannon-mangle-customize/parts-hunt/renders/"+name+".png"
bpy.ops.render.render(write_still=True)
print("RENDERED", name, flush=True)
