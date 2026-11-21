#!/usr/bin/env python3
"""Render VPW2 model parts as a contact sheet (one cell per part, local coords).

Usage: blender --background --python contact_sheet.py -- <out.png> <obj1> <obj2> ... [label1 label2 ...]
Labels are taken from the OBJ filenames (fid) unless a labels file is given.
Each part is rendered in its own cell, front view, framed to its bounds.
"""
import sys, os, math
import bpy

argv = sys.argv[sys.argv.index('--') + 1:]
out_path = argv[0]
obj_paths = argv[1:]

# --- scene setup ---
bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 256
scene.render.resolution_y = 256
scene.render.film_transparent = False
world = bpy.data.worlds.new('World') if 'World' not in bpy.data.worlds else bpy.data.worlds['World']
scene.world = world
world.use_nodes = True
world.node_tree.nodes['Background'].inputs[0].default_value = (0.08, 0.08, 0.1, 1)
world.node_tree.nodes['Background'].inputs[1].default_value = 1.0

# lights
sun = bpy.data.lights.new('Sun', 'SUN')
sun.energy = 3.0
sun_obj = bpy.data.objects.new('Sun', sun)
sun_obj.rotation_euler = (math.radians(50), 0, math.radians(30))
bpy.context.collection.objects.link(sun_obj)
fill = bpy.data.lights.new('Fill', 'SUN')
fill.energy = 1.0
fill_obj = bpy.data.objects.new('Fill', fill)
fill_obj.rotation_euler = (math.radians(70), 0, math.radians(-120))
bpy.context.collection.objects.link(fill_obj)

# camera (front view, -Y looking at +Y... AKI front is +Z? use -Z view)
cam_data = bpy.data.cameras.new('Cam')
cam_data.type = 'ORTHO'
cam_obj = bpy.data.objects.new('Cam', cam_data)
cam_obj.location = (0, -100, 0)
cam_obj.rotation_euler = (math.radians(90), 0, 0)
bpy.context.collection.objects.link(cam_obj)
scene.camera = cam_obj

# material: plain light gray (vertex colors live in sidecar .vc files;
# shape ID doesn't need them)
mat = bpy.data.materials.new('Plain')
mat.use_nodes = True
bsdf = mat.node_tree.nodes['Principled BSDF']
bsdf.inputs['Base Color'].default_value = (0.75, 0.72, 0.68, 1)
bsdf.inputs['Roughness'].default_value = 0.7

tmpdir = os.path.join(os.path.dirname(out_path), '.cells')
os.makedirs(tmpdir, exist_ok=True)

cell_files = []
for i, op in enumerate(obj_paths):
    # clear meshes
    for o in list(bpy.data.objects):
        if o.type == 'MESH':
            bpy.data.objects.remove(o, do_unlink=True)
    bpy.ops.wm.obj_import(filepath=op)
    meshes = [o for o in bpy.data.objects if o.type == 'MESH']
    if not meshes:
        continue
    # frame: WORLD-space bounds (import bakes axis conversion into the
    # object rotation, so mesh verts are still AKI coords)
    import mathutils
    bpy.context.view_layer.update()
    mins = [1e9]*3; maxs = [-1e9]*3
    for o in meshes:
        for c in o.bound_box:
            w = o.matrix_world @ mathutils.Vector(c)
            for a in range(3):
                mins[a] = min(mins[a], w[a])
                maxs[a] = max(maxs[a], w[a])
    cx = (mins[0]+maxs[0])/2; cy = (mins[1]+maxs[1])/2; cz = (mins[2]+maxs[2])/2
    # After OBJ import, coords are Blender space: X=width, Y=depth
    # (AKI +Z face direction maps to Blender -Y), Z=height.
    # Front view: camera at -Y looking +Y, up +Z.
    from mathutils import Vector
    target = Vector((cx, cy, cz))
    cam_pos = Vector((cx, cy - 100, cz))
    direction = target - cam_pos
    cam_obj.location = cam_pos
    cam_obj.rotation_euler = direction.to_track_quat('-Z', 'Z').to_euler()
    size = max(maxs[0]-mins[0], maxs[2]-mins[2], 1.0)
    cam_data.ortho_scale = size * 1.15
    for o in meshes:
        o.data.materials.append(mat)
    cell = os.path.join(tmpdir, f'cell_{i:02d}.png')
    scene.render.filepath = cell
    bpy.ops.render.render(write_still=True)
    cell_files.append(cell)
    print(f'rendered {op} -> {cell}')

# montage with PIL
from PIL import Image, ImageDraw
n = len(cell_files)
cols = 5
rows = (n + cols - 1)//cols
cell = 256
label_h = 22
sheet = Image.new('RGB', (cols*cell, rows*(cell+label_h)), (20, 20, 26))
draw = ImageDraw.Draw(sheet)
for i, cf in enumerate(cell_files):
    im = Image.open(cf)
    r, c = divmod(i, cols)
    x, y = c*cell, r*(cell+label_h)
    sheet.paste(im, (x, y))
    name = os.path.basename(obj_paths[i])
    draw.text((x+6, y+cell+3), name, fill=(255, 255, 120))
sheet.save(out_path)
print(f'contact sheet -> {out_path}')
