// Decode meshopt/draco/quantization so the numpy reader can read raw float buffers.
// usage: node decode.mjs in.glb out.glb   (needs @gltf-transform/{core,extensions,functions}, meshoptimizer, draco3dgltf)
import { NodeIO } from "@gltf-transform/core";
import { ALL_EXTENSIONS } from "@gltf-transform/extensions";
import { dequantize } from "@gltf-transform/functions";
import { MeshoptDecoder } from "meshoptimizer";
let draco = null;
try { draco = await (await import("draco3dgltf")).default.createDecoderModule(); } catch { /* optional */ }
await MeshoptDecoder.ready;
const deps = { "meshopt.decoder": MeshoptDecoder };
if (draco) deps["draco3d.decoder"] = draco;
const io = new NodeIO().registerExtensions(ALL_EXTENSIONS).registerDependencies(deps);
const doc = await io.read(process.argv[2]);
await doc.transform(dequantize());
for (const e of doc.getRoot().listExtensionsUsed()) {
  if (["EXT_meshopt_compression", "KHR_mesh_quantization", "KHR_draco_mesh_compression"].includes(e.extensionName)) e.dispose();
}
await io.write(process.argv[3], doc);
