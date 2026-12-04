# STEP P1-7 — Barricade + ropes simplify (VM / merge-job step, NOT a patch file)

- **Fix:** `barricade_modern_led` 48,448 → ~8,000 tris; rope 4,064/span → ~1,000/span (12 spans → ~12k). Ring kit 119,360 → ~40k.
- **Measured basis (lane B §1a):** barricade 48,448 tris, 0 skinned, static — the safest big cut in the game; ropes 12 × 4,064 = 48,768, 12 skinned (1 per span). Ropes + barricade = 97,216 tris, 81.5% of the ring.
- **Files (binary GLBs, repo paths):**
  - `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb`
  - `assets/reference/wwe2k26/glb/arena/rope.glb`
- **2K26 grounding — IN HAND:** the extracted 2K26 GLBs ship authored low variants of the same asset — `rope.glb` already carries `_rope_low` (81 tris) next to `_rope` (4,064), and the loader strips `_low`/`GI` meshes at load (lane B §1a). 2K authored the cheap variant; this step makes the shipped full variant cheaper the same way. It is a decimation of the 2K file, not a hand-built replacement — the geometry stays 2K geometry.
- **Tool (verify on the VM before running — fail closed if the tool is absent):**
  - `optimize_gltf --mode=simplify` — repo tool; the 2K-quality lane ran it for real on copies in `/tmp/opt-test/` (toolchain `@gltf-transform/*`, `sharp`, `meshoptimizer`). Run on COPIES first, never in place.
  - Suggested targets: barricade `--target 8000`, rope `--target 1000` per span (confirm the tool's per-file vs per-mesh target flag on the VM; if it takes a ratio, use the ratio that lands nearest the targets and record the actuals).
- **Binary route (never the connector — ~2 MB/call cap, binaries):** browser upload (proven, 25 MB/file limit) to the branch, OR the merge job runs `optimize_gltf` on the VM itself and commits the result. Decide in the merge lane; either way the files land via the VM/runner, not via connector push.
- **Skin-QA gate:** barricade is 0 skinned — no skin risk. Rope IS skinned (12 spans, 1 skeleton each; 300 rope bones/frame re-posed from chains). After simplify: re-run `tools/harness/ring_2k_truth.cjs` (Rapier colliders bake from the meshes — the record requires this re-run) and the skin QA the tool provides (restore from backup on regression). Ropes must still drape/sag from the chains; if the decimated rope loses its bone weights, restore the original rope GLB and reduce the target.
- **Look-check (live phone, fight camera):** LED apron / mat after rope decimation; barricade LED strip must still read as LED, not a flat slab; ropes must still read as ropes at the hard-cam distance, not as wires.
- **Verify:** fresh `phone_play` census — ring group ≈40k; `census.heaviest` shows no barricade/rope mesh in the top 20.
- **Do NOT do:** do not hand-build a replacement barricade/rope; do not strip the LED emissive (the look is the LED); do not touch `turnbuckle`/`led_corner_post` in this step.
