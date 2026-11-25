# STEP P1-8 — Arena shell + floor simplify (VM / merge-job step, NOT a patch file)

- **Fix:** Raw arena 233,531 → ~30k tris, 0 skinned. Shell → ~20k, floor → ~10k.
- **Measured basis (lane B §1b):** `arstadium00029.glb` shell 162,604 tris / 216 meshes + `arfloor00062.glb` floor 78,380 / 75 meshes = 240,984 file total; the `BANNON_ARENA_2K` brick's `finishAttach` hides 27 collapsed light fixtures (7,453 tris) leaving 233,531 rendered, 23 visible skinned pieces (the 2K19 converter's collapsed 2710/2711/2712 fixtures with identity bone joints).
- **Files (binary GLBs, repo paths):**
  - `assets/reference/wwe2k19/glb/arenas/arstadium00029.glb`
  - `assets/reference/wwe2k19/glb/arenas/arfloor00062.glb`
- **2K26 grounding — MIXED, stated plainly:** these are **2K19** files, not 2K26 (the Raw arena in Bannon is a 2K19 shell+floor; the 2K26 arena files are a separate lane). The 2K-side precedent held is the same as P1-7: 2K GLBs ship authored `_low` variants and GI proxies (lane B §1a) — cheap variants of real geometry. The simplify itself is Bannon-side decimation of real 2K19 geometry, not a hand-built arena. Do NOT present this as a 2K26 behavior.
- **Tool (verify on the VM before running):** `optimize_gltf --mode=simplify` on the two GLBs. The 23 visible skinned pieces must be baked static FIRST, or simplify must be run with JOINTS_0/WEIGHTS_0 carried — if the tool drops skinning, bake static first (the fixtures they are are light fixtures, not moving bodies; static is correct). Target 0 skinned after this step.
- **Binary route (never the connector):** browser upload (25 MB/file) to the branch, OR the merge job runs the tool on the VM. Same route decision as P1-7.
- **Skin-QA gate:** after simplify, re-read both GLBs (accessor tri counts + JOINTS_0 presence) and confirm 0 skinned prims remain and no mesh lost its material assignment. The bowl must keep its per-mesh materials (the arena's `applyMaterials` assigns one Standard material per mesh; a merged-mesh output would change the program inventory — do NOT merge meshes in this step, only decimate).
- **Look-check (live phone, fight camera):** bowl from the fight camera; ceiling/fence are above/behind the camera and may go soft, but the near bowl, floor, and stage-side geometry must still read as a real arena, not a grey shell. Grey/untextured is a FAIL per the owner's standing bar — these GLBs carry real textures; if simplify strips them, restore and redo with textures kept.
- **Verify:** fresh `phone_play` census — arena group ≈30k, 0 skinned; `census.groups` top 25 shows the arena below the ring.
