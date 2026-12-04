// Order-preserving decode: read a GLB (meshopt + KHR_mesh_quantization),
// write it back as a PLAIN GLB (no compression, no quantization).
// Uses @gltf-transform/core — read decodes to float in memory; write emits
// plain accessors unless an extension is attached. No reordering, no welding.
import { NodeIO } from '@gltf-transform/core';
import { ALL_EXTENSIONS } from '@gltf-transform/extensions';
import { MeshoptDecoder, MeshoptEncoder } from 'meshoptimizer';

const io = new NodeIO()
  .registerExtensions(ALL_EXTENSIONS)
  .registerDependencies({
    'meshopt.decoder': MeshoptDecoder,
    'meshopt.encoder': MeshoptEncoder,
  });

const [input, output] = process.argv.slice(2);
const doc = await io.read(input);
// Drop the compression/quantization extensions so write() emits plain data.
for (const name of ['EXT_meshopt_compression', 'KHR_mesh_quantization']) {
  doc.disposeExtension(name);
  console.log('disposed extension:', name);
}
await io.write(output, doc);
console.log('wrote', output);
