# Step 0 — staging (Tripo upgrade plan)

Date: 2026-11-23. Owner confirmed "Triple 3D" IS Tripo (speech-to-text; identification closed).

## What Step 0 needs: 3 browser downloads (connector withholds binaries)

Repo: `mhvnsnt/Bannon`, branch `muse/web-upgrade` (files identical on main).
Browser is signed in as mhvnsnt; use the web UI Download on each file page.

| # | Repo path | Expected size | Identity (CANON_MODELS.md) | Save as |
|---|---|---|---|---|
| 1 | `assets/models/BANNON.glb` | 474,584 B | BANNON, mat `386f14fb`, steel mask + jaw plate, blond dreads, vale tudo trunks; named-part rig (15-part split) | `~/workspace/bannon-models-2k26-level/step0/BANNON.glb` |
| 2 | `assets/models/ONYX.glb` | 717,232 B | ONYX Chola/Spiked, mat `2554cf43`, green hair, spiked B&W bodysuit; single-mesh (needs rigready) | `~/workspace/bannon-models-2k26-level/step0/ONYX.glb` |
| 3 | `assets/models/CAIN_ELIAS_gear.glb` | unknown (not in record) | CAIN ELIAS Wrestling Gear, Batch 3, 16-bone Mixamo skeleton, skinned, auto-scaled 1.85 m, multi-texture PBR | `~/workspace/bannon-models-2k26-level/step0/CAIN_ELIAS_gear.glb` |

Verify each download by byte size (1 and 2) and by GLB magic (`glTF`) before parsing.

## Parse (same script as the 2K26 spec)

```bash
cd ~/workspace/bannon-models-2k26-level/step0
python3 measure_glb.py BANNON.glb ONYX.glb CAIN_ELIAS_gear.glb
```

Also run the repo intake check on each file (tool lives in the repo,
`tools/statue-to-game/mesh_intake_check.py` — fetch it from the repo; it is NOT
in `~/workspace/tools/`).

## Measurement table — fill in when the files land

2K26 bar (measured, `~/workspace/bannon-2k26-model-spec-measured.md`):
wrestlers 72–90k tris; referees 14.7–16.2k; base rig 175 joints
(100 `J_` + 74 `H_` helpers + `vector`); 177 haired; weights sum exactly 1.0;
textures body 2048×2048 + hair 2048×1024 + eye 64×64 + caruncle 512×512.

| File | Size | Meshes | Verts | Tris | Joints | Skins | Materials | Images | Atlas layout | vs 2K26 bar |
|---|---|---|---|---|---|---|---|---|---|---|
| BANNON.glb | | | | | | | | | | |
| ONYX.glb | | | | | | | | | | |
| CAIN_ELIAS_gear.glb | | | | | | | | | | |

## Readiness call (to make once numbers are in)

- BANNON ready for Step 1 (decimate into 72–90k tri band) + Step 2 (re-rig to
  the universal 2K26 rig)? State yes/no per step with the number that decides it.
- First rig-proof: BANNON moving with a walk/idle clip on the 2K26 rig,
  eye-checked side-by-side vs referee_f_10. Rig work itself is a follow-up
  lane, NOT this one.
