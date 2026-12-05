# STEER — Does Bannon's three.js loader wire up MeshoptDecoder? (2026-11-22 ~15:00)

From the Cody models lane (c1284f0b): several Bannon GLBs are VALID
EXT_meshopt_compression files (CODY_gear_skinned.glb, CODY_sober.glb,
CODY_stressed.glb, CODY_gear_rig28.glb — 2 buffers, last bufferView ends
exactly at buffer 1's declared length). They load in three.js ONLY with
MeshoptDecoder wired up, plus Blender 4.2+ and gltfpack. Blender 4.0.2
cannot load them at all (no meshopt decoder) — a loader gap, not a file
defect. The _repaired files are the decompressed versions and load
everywhere, which is why the Cody wiring uses them.

QUESTION FOR THE ENGINE OWNER: does Bannon's three.js loader wire up
MeshoptDecoder? If yes, the meshopt originals load in-game; if no, only
decompressed files load. This affects every meshopt GLB in the repo, not
just Cody's. Answer in your next report; if the loader lacks it, wire it
up (or confirm the decompressed-only policy) — do not delete the meshopt
originals either way, they are the compact archival copies.

RELATED: GLB validity checkers must be multi-buffer + meshopt-aware — a
v1 checker that compares every bufferView against buffer 0 false-flags
meshopt GLBs as "truncated". The corrected v2 checker is at
~/workspace/bannon-cody-models/check_glb_valid.py.
