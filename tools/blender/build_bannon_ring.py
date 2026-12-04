# build_bannon_ring.py — build Bannon's real ring GLB for the web game.
#
# Dimensions are the WEB ring from docs/arenas/ARENA_CATALOG.md (the same numbers
# buildArena() in BANNON_v150.html uses), metres, mat top at y=0, ring centre at
# the origin, so the GLB drops onto the live game 1:1 with no rescale:
#   deck 7.0 x 5.0 m, mat top y=0, deck 0.85 m above the arena floor
#   posts at +/-3.35 / +/-2.35 m, 2.2 m tall, chrome
#   3 ropes at 0.65 / 1.11 / 1.57 m above the mat, radius 0.055 m
#   12 turnbuckle pads
# (The Unreal UBannonArenaDefinition JSONs describe a square 20 ft / 609.6 cm
# ring; the web game plays on the rectangular 7.0 x 5.0 m ring, so the GLB
# follows the web numbers — gameplay bounds, rope lines and colliders all line
# up. If the web ring ever goes square, rebuild from the JSON numbers.)
#
# Rope meshes are named rope_<side>_<tier> on purpose: the engine's Rapier
# trimesh pass (buildRingModel) SKIPS meshes named rope_* — the ropes are
# visual-only geometry here, and BANNON_ROPES_RAPIER owns their collision as
# real chained physics bodies. The GLB ropes show only as a fallback when the
# engine rope system is off (ROPE_PHYS=false).
#
# Run:  blender --background --python tools/blender/build_bannon_ring.py -- \
#         assets/ring/bannon_ring.glb
# Needs Blender 4.x (4.0.2 on this VM). No add-ons, no textures — solid
# Principled materials only, so the export is small and dependency-free.
import sys
import math

import bpy

# All dimensions below are written in the GAME's frame (Three.js, Y-up, mat top
# at y=0) and converted to Blender's frame (Z-up) at creation time by L()/D():
# Blender(x, y, z) = game(x, -z, y) — a +90-degree rotation about X, which is
# what the glTF exporter undoes on the way out, so the GLB lands Y-up in the
# game exactly as specified here. (Writing game coords straight into Blender
# puts the posts horizontal and the mat vertical — found by re-import check.)
def L(x, y, z):
    """Game (Y-up) location -> Blender (Z-up) location."""
    return (x, -z, y)


def D(x, y, z):
    """Game (x=wide, y=up, z=deep) box size -> Blender (x, y, z) size."""
    return (x, z, y)


# --- ring numbers (metres) — docs/arenas/ARENA_CATALOG.md / buildArena() ---
RX, RZ = 3.35, 2.35            # post positions (rope rectangle half-extents)
ROPE_Y = [0.65, 1.11, 1.57]    # rope heights above the mat
ROPE_R = 0.055                 # rope radius
POST_H = 2.20
DECK = (7.0, 0.24, 5.0)        # deck box (x, y, z)
ACCENT = (1.0, 0.478, 0.102, 1.0)   # BANNON orange #ff7a1a


def mat(name, color, metallic=0.0, roughness=0.85, emission=None, emissive_strength=0.0):
    m = bpy.data.materials.new(name=name)
    m.use_nodes = True
    bsdf = m.node_tree.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = color
    bsdf.inputs["Metallic"].default_value = metallic
    bsdf.inputs["Roughness"].default_value = roughness
    if emission is not None:
        bsdf.inputs["Emission Color"].default_value = emission
        bsdf.inputs["Emission Strength"].default_value = emissive_strength
    return m


def box(name, size, loc, material):
    bpy.ops.mesh.primitive_cube_add(size=1.0, location=loc)
    o = bpy.context.active_object
    o.name = name
    o.dimensions = size
    # primitive_cube_add with size=1 then setting dimensions keeps it centred
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    return o


def cylinder(name, r_top, r_bottom, depth, loc, rot, material, verts=14):
    bpy.ops.mesh.primitive_cone_add(vertices=verts, radius1=r_bottom, radius2=r_top,
                                    depth=depth, location=loc, rotation=rot)
    o = bpy.context.active_object
    o.name = name
    o.data.materials.append(material)
    return o


def sphere(name, radius, loc, material):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=radius, location=loc)
    o = bpy.context.active_object
    o.name = name
    o.data.materials.append(material)
    return o


def plane(name, size, loc, material):
    bpy.ops.mesh.primitive_plane_add(size=1.0, location=loc)
    o = bpy.context.active_object
    o.name = name
    o.dimensions = (size[0], size[1], 0)
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    return o


def torus(name, major, minor, loc, rot, material):
    bpy.ops.mesh.primitive_torus_add(major_radius=major, minor_radius=minor,
                                     major_segments=32, minor_segments=8,
                                     location=loc, rotation=rot)
    o = bpy.context.active_object
    o.name = name
    o.data.materials.append(material)
    return o


def build():
    # start clean
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.materials, bpy.data.cameras, bpy.data.lights):
        for x in list(coll):
            coll.remove(x)

    m_deck = mat("deck_steel", (0.149, 0.149, 0.180, 1.0), metallic=0.08, roughness=0.82)
    m_apron = mat("apron_dark", (0.039, 0.039, 0.055, 1.0), metallic=0.05, roughness=0.85)
    m_skirt = mat("skirt_dark", (0.067, 0.067, 0.078, 1.0), metallic=0.10, roughness=0.85,
                  emission=ACCENT, emissive_strength=0.08)
    m_canvas = mat("mat_canvas", (0.173, 0.141, 0.125, 1.0), metallic=0.0, roughness=0.88)
    m_chrome = mat("chrome", (0.533, 0.533, 0.580, 1.0), metallic=0.95, roughness=0.12)
    m_rope = mat("accent_rope", ACCENT, metallic=0.15, roughness=0.38,
                 emission=ACCENT, emissive_strength=1.0)
    m_pad = mat("accent_pad", ACCENT, metallic=0.0, roughness=0.78,
                emission=ACCENT, emissive_strength=0.55)
    m_steel = mat("steel_steps", (0.353, 0.373, 0.400, 1.0), metallic=0.8, roughness=0.4)

    # deck + apron + skirt (mat top at y=0, arena floor at y=-0.85)
    box("deck", D(*DECK), L(0, -0.12, 0), m_deck)
    box("apron", D(7.0, 0.73, 5.0), L(0, -0.605, 0), m_apron)
    box("skirt", D(7.1, 0.5, 5.1), L(0, -0.26, 0), m_skirt)

    # mat: dark canvas plane + accent border frame + centre logo ring
    # (Blender planes already lie flat facing +Z, i.e. horizontal — no rotation.)
    plane("mat", (5.4, 4.0), L(0, 0.01, 0), m_canvas)
    bw, bh = 0.12, 0.006  # border band width / height
    box("mat_border_n", D(5.4, bh, bw), L(0, 0.012, 2.0 - bw / 2), m_rope)
    box("mat_border_s", D(5.4, bh, bw), L(0, 0.012, -2.0 + bw / 2), m_rope)
    box("mat_border_e", D(bw, bh, 4.0 - 2 * bw), L(2.7 - bw / 2, 0.012, 0), m_rope)
    box("mat_border_w", D(bw, bh, 4.0 - 2 * bw), L(-2.7 + bw / 2, 0.012, 0), m_rope)
    torus("mat_logo_ring", 0.85, 0.05, L(0, 0.012, 0), (0, 0, 0), m_rope)

    # posts / bases / caps / pads / connector rings
    for sx in (-1, 1):
        for sz in (-1, 1):
            px, pz = sx * RX, sz * RZ
            cylinder("post_%+d_%+d" % (sx, sz), 0.075, 0.09, POST_H,
                     L(px, 1.10, pz), (0, 0, 0), m_chrome)
            cylinder("post_base_%+d_%+d" % (sx, sz), 0.20, 0.22, 0.08,
                     L(px, -0.01, pz), (0, 0, 0), m_chrome)
            sphere("post_cap_%+d_%+d" % (sx, sz), 0.10, L(px, 2.21, pz), m_chrome)
            ix, iz = -sx * 0.10, -sz * 0.10
            for h, ry in enumerate(ROPE_Y):
                box("pad_%+d_%+d_%d" % (sx, sz, h), D(0.30, 0.36, 0.30),
                    L(px + ix, ry, pz + iz), m_pad)
                # torus lies flat in Blender; tip it vertical (Rx 90) then spin
                # it about Z so its hole faces the ring centre
                torus("ring_%+d_%+d_%d" % (sx, sz, h), 0.04, 0.015,
                      L(px + ix * 2.2, ry, pz + iz * 2.2),
                      (math.pi / 2, 0, math.atan2(-sx, -sz)), m_chrome)

    # steel steps — ringside on the +X side, ascending toward the apron from the
    # arena floor (y=-0.85) to mat level (y=0). Matches the UBannonArenaDefinition
    # steelSteps part (#5a5f66). The engine's trimesh pass makes them real collision.
    box("steel_steps_0", D(0.40, 0.28, 0.55), L(4.55, -0.71, 0.9), m_steel)
    box("steel_steps_1", D(0.40, 0.28, 0.55), L(4.20, -0.43, 0.9), m_steel)
    box("steel_steps_2", D(0.40, 0.29, 0.55), L(3.85, -0.145, 0.9), m_steel)

    # ropes — named rope_* so the engine's trimesh pass skips them (Rapier
    # chains own rope collision; these are visual-only / fallback geometry)
    # N/S ropes run along game-X (Blender X): rotate the Z-axis cylinder about Y.
    # E/W ropes run along game-Z (Blender -Y): rotate it about X.
    for h, ry in enumerate(ROPE_Y):
        cylinder("rope_N_%d" % h, ROPE_R, ROPE_R, RX * 2,
                 L(0, ry, RZ), (0, math.pi / 2, 0), m_rope, verts=10)
        cylinder("rope_S_%d" % h, ROPE_R, ROPE_R, RX * 2,
                 L(0, ry, -RZ), (0, math.pi / 2, 0), m_rope, verts=10)
        cylinder("rope_E_%d" % h, ROPE_R, ROPE_R, RZ * 2,
                 L(RX, ry, 0), (math.pi / 2, 0, 0), m_rope, verts=10)
        cylinder("rope_W_%d" % h, ROPE_R, ROPE_R, RZ * 2,
                 L(-RX, ry, 0), (math.pi / 2, 0, 0), m_rope, verts=10)


def main():
    argv = sys.argv
    out = argv[argv.index("--") + 1] if "--" in argv else "bannon_ring.glb"
    build()
    # report before export
    meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
    tris = sum(len(p.vertices) - 2 for o in meshes for p in o.data.polygons)
    print("[build_bannon_ring] meshes=%d tris~%d" % (len(meshes), tris))
    bpy.ops.export_scene.gltf(filepath=out, export_format='GLB', export_yup=True)
    print("[build_bannon_ring] wrote " + out)


main()
