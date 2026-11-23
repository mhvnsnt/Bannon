import bpy, math
from mathutils import Vector
import importlib.util
spec = importlib.util.spec_from_file_location("rcb", "render_chyna_build.py")
# don't run main(); copy the funcs by exec'ing only defs: simpler to inline here
WORK="."; OUT_DIR="renders"
BUILD_GLB="out/melissa_kennedy_chyna_build.glb"
CAM={}
def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures):
        for block in list(coll):
            if block.users == 0: coll.remove(block)
def model_bounds():
    meshes=[o for o in bpy.context.scene.objects if o.type=="MESH"]
    corners=[]
    for o in meshes:
        if o.hide_render: continue
        if o.name=="Icosphere":
            o.hide_render=True; continue
        for c in o.bound_box: corners.append(o.matrix_world @ Vector(c))
    xs=[c.x for c in corners]; ys=[c.y for c in corners]; zs=[c.z for c in corners]
    return (min(xs),max(xs)),(min(ys),max(ys)),(min(zs),max(zs))
def feet_align():
    (xmin,xmax),(ymin,ymax),(zmin,zmax)=model_bounds()
    print(f"feet_align bounds: x[{xmin:.2f},{xmax:.2f}] y[{ymin:.2f},{ymax:.2f}] z[{zmin:.2f},{zmax:.2f}]", flush=True)
    cx,cy=(xmin+xmax)/2,(ymin+ymax)/2
    for o in bpy.context.scene.objects:
        if o.parent is None: o.location -= Vector((cx,cy,zmin))
    bpy.context.view_layer.update()
    (a,b),(c,d),(e,f)=model_bounds()
    print(f"after shift: z[{e:.2f},{f:.2f}]", flush=True)
def set_morph(w):
    for o in bpy.context.scene.objects:
        if o.type!="MESH" or not o.data.shape_keys: continue
        for kb in o.data.shape_keys.key_blocks:
            if kb.name!="Basis": kb.value=w
clear_scene()
bpy.ops.import_scene.gltf(filepath=BUILD_GLB)
set_morph(0.7)
feet_align()
(xr,yr,zr)=model_bounds()
CAM["target"]=Vector((0,0,(zr[1]-zr[0])/2))
CAM["height"]=zr[1]-zr[0]
CAM["width"]=max(xr[1]-xr[0], yr[1]-yr[0])
print(f"CAM target={CAM['target']} height={CAM['height']:.3f} width={CAM['width']:.3f}", flush=True)
print("objects+parents:", [(o.name, o.parent.name if o.parent else None, tuple(round(v,2) for v in o.location)) for o in bpy.context.scene.objects if o.parent is None], flush=True)
# now replicate a render_build
clear_scene()
bpy.ops.import_scene.gltf(filepath=BUILD_GLB)
set_morph(0.0)
feet_align()
(xr,yr,zr)=model_bounds()
print(f"frame model bounds after align: z[{zr[0]:.2f},{zr[1]:.2f}] x[{xr[0]:.2f},{xr[1]:.2f}]", flush=True)
cam_data=bpy.data.cameras.new("Camera"); cam_data.lens=50; cam_data.sensor_fit="VERTICAL"
cam=bpy.data.objects.new("Camera",cam_data)
bpy.context.scene.collection.objects.link(cam)
fov_v=cam_data.angle; aspect=768/1024
fov_h=2*math.atan(math.tan(fov_v/2)*aspect)
dist=max((CAM["height"]/2*1.12)/math.tan(fov_v/2),(CAM["width"]/2*1.12)/math.tan(fov_h/2))
print(f"fov_v={math.degrees(fov_v):.1f} fov_h={math.degrees(fov_h):.1f} dist={dist:.2f}", flush=True)
direction=Vector((0.0,-1.0,0.06)).normalized()
cam.location=CAM["target"]+direction*dist
print(f"cam.location={tuple(round(v,2) for v in cam.location)} target={tuple(CAM['target'])}", flush=True)
