# TOOL.md — decoding rigged/unrigged GLBs to plain float

The WH/Bannon GLBs are **meshopt-compressed + quantized** (`EXT_meshopt_compression`,
`KHR_mesh_quantization`). Nothing in the auto-rig pipeline reads them directly:
Blender cannot import them correctly, and naive byte-slicing reads compressed
data. Every input is decoded to a PLAIN float GLB first.

## The two decoders (and when each is right)

| Tool | Command | Result |
|---|---|---|
| **gltfpack** (preferred) | `gltfpack -i in.glb -o plain.glb -vpf -vtf -vnf` | Plain float GLB. Decodes meshopt + dequantizes positions/texcoords/normals. |
| **gltf-transform** (`decode_plain.mjs`) | `node decode_plain.mjs in.glb out.glb` | Plain float GLB via `@gltf-transform/core` + meshoptimizer. |

**Use gltfpack for mesh data.** The gltf-transform decode of the Cain rigged
twin produced **NaN POSITIONs** (verified 2026-11-20) — its meshopt decode of
quantized positions is broken for these files. Its IBM decode is fine
(bit-identical to gltfpack's), but positions/weights from `_gt` files are
NOT trustworthy. The `_gt` files in `plain/` exist only as an IBM cross-check.

**gltfpack decode welds vertices.** The Cain rigged twin goes from 1,103,404
verts (original) to 992,141 (plain) — gltfpack merges duplicate vertices on
decode. This is harmless for the transfer (weights travel with the welded
verts; matching is by nearest surface, never by index) but it means vertex
counts differ between the original and the plain file. Never assume equal
counts.

## Traps (all hit on 2026-11-20)

1. **Meshopt IBMs cannot be copied verbatim.** The original twin's IBM
   accessor sits in a meshopt-compressed bufferView: its `byteOffset`
   points into DECOMPRESSED address space, so a naive slice reads past the
   end of the blob and Python silently returns a SHORT bytes object. The
   first transfer wrote a **0-byte IBM** this way. `acc_bytes()` now raises
   on compressed bufferViews and on short reads. IBMs always come from the
   PLAIN twin.
2. **glTF MAT4 accessors are COLUMN-major.** `numpy.frombuffer(...).reshape(-1,4,4)`
   reads them transposed (translation lands in the last ROW). Always
   `.transpose(0,2,1)` on read and transpose back on write
   (`read_ibm()` / `encode_ibm()` in `transfer_rig.py`). A transposed IBM
   still has the right determinant, so determinant checks do NOT catch this.
3. **The twin's mesh and skeleton live in different spaces.** See PIPELINE.md
   §2 (three spaces). Never copy joint nodes + IBMs verbatim without the
   S2->S3 skeleton map and the IBM re-expression.
