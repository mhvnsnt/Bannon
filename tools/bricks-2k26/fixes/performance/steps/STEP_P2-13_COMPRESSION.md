# STEP P2-13 — WebP + meshopt compression (VM / merge-job step, NOT a patch file)

- **Fix:** textures to WebP + character GLBs meshopt-compressed for real.
- **Measured basis (lane A §5, lane C §4):** the meshopt decoder is already registered on every `GLTFLoader`, but the files were never meshopt-compressed — `BANNON_rigged` is 4.2 MB of mostly raw float32 geometry. VIPER precedent, measured in-file: 5.63 → 1.11 MB (−80%) when compressed. No KTX2/Basis textures exist in the deploy (no `.ktx2`/`.basis` paths among the 394 literal asset strings) — **KTX2 is NOT wired: do not promise it** (needs KTX2Loader + Basis transcoder vendored first).
- **Files:** shipped character GLBs (start with `BANNON_rigged.glb` + `VIPER.glb`, then the 33 MB character GLBs) and arena/ring GLBs for the texture pass.
- **2K26 grounding — IN HAND for the files, NOT IN HAND for the codec choice:** the GLBs being compressed are real extracted 2K26/2K19 files with real embedded JPEG/PNG textures (2K quality bar, bannon-2k-quality-phone-pwa.md) — compression never replaces the texture, it re-encodes it. The meshopt precedent (VIPER 5.63 → 1.11 MB) is a Bannon-side measurement on a real file, not a 2K26 behavior. No 2K26 compression setting is held — do not claim one.
- **Tool (verify on the VM before running):**
  - `optimize_gltf --mode=texture --max=1024` on shipped GLBs (WebP via sharp, geometry untouched, safe on rigs; verify by re-read). The 2K-quality lane already ran the optimizer toolchain on copies (`@gltf-transform/*`, `sharp`, `meshoptimizer`).
  - Meshopt-compress character GLBs (decoder already registered — no engine change needed).
- **Binary route (never the connector):** browser upload (25 MB/file) to the branch, OR the merge job runs the tool on the VM. Same route decision as P1-7.
- **Skin-QA / safety gate:** `--gate` / `--report` on the tool; re-read verify after the texture pass (geometry byte-identical apart from the texture swap; no joint/weight change — the texture pass must not touch JOINTS_0/WEIGHTS_0). If a GLB fails re-read, restore from backup and redo that file alone.
- **Look-check:** textures must stay textured — WebP at `--max=1024` keeps the colour; grey/untextured after compression is a FAIL per the owner's standing bar. Check the mat, apron, and one fighter close-up on the live phone.
- **Verify:** `--gate` / `--report` output; fresh census programs <60; file sizes before/after per GLB (record the actuals — VIPER's −80% is a precedent, not a promise for every file).
