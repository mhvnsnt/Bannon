import bpy
print("BEFORE clear:", [(o.name, o.type) for o in bpy.context.scene.objects], flush=True)
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
print("AFTER ops clear:", [(o.name, o.type) for o in bpy.context.scene.objects], flush=True)
for o in list(bpy.context.scene.objects):
    bpy.data.objects.remove(o, do_unlink=True)
print("AFTER data clear:", [(o.name, o.type) for o in bpy.context.scene.objects], flush=True)
