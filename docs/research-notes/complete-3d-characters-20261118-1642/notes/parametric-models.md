# Notes: parametric body & face models (read 2026-11-18)

## SMPL / SMPL-X — NON-COMMERCIAL (index + primary license page)
- URL: https://smpl-x.is.tue.mpg.de/modellicense.html
- License: "for academic research purposes"; commercial licensing via Meshcapade.com / smpl@max-planck-innovation.de. Single-user, non-transferable; prohibits incorporation in commercial product/service, production of commercial artifacts, redistribution, and training NNs for commercial use. Also bans pornographic/military/surveillance/defamatory use.
- Epic Games acquired Meshcapade (Feb 2026, closing April) — future of SMPL commercial licensing unclear. Source: https://dev.to/arkadiuss/a-3d-body-scan-for-nine-cents-without-smpl-4me1
- Method patented: US10395411B2 (per 4dgs legal-strategy doc, https://github.com/andriishramko/4dgs-human-avatar-comfyui-nodes-dataset/blob/HEAD/Research-docs/v6/6.7-legal-strategy.md).
- SMPL-X: 10,475 verts, 54 joints, hands (MANO) + face (FLAME). SMPL: 6,890 verts.
- HMR2.0, TokenHMR, SMPLer-X, ROMP, HybrIK, WHAM: code may be MIT/Apache but they output SMPL params — need the non-commercial model files to get a mesh (dev.to).

## FLAME — mixed; FLAME 2023 Open is CC-BY
- URL: https://flame.is.tue.mpg.de/modellicense.html
- FLAME 2017/2019/2020/2023 + Blender add-on: non-commercial academic license (same MPI terms).
- FLAME 2023 Open model ONLY: CC-BY — "share and adapt the model for any purpose, including commercial use" (no porn/defamatory use).
- FLAME texture: CC BY-NC-SA 4.0 (https://flame.is.tue.mpg.de/texturelicense.html). D3DFACS data: non-commercial.

## STAR / SUPR — MPI family
- STAR: sparse pose-corrective blendshapes, ~80% of SMPL params, direct SMPL replacement. SUPR: part-based (head/hand/foot modelled independently), federated dataset. Both under the same MPI non-commercial license family (grouped with SMPL family in NAVER blog). Source: https://link.springer.com/article/10.1007/s11042-026-21423-2 ; https://europe.naverlabs.com/blog/anny-a-free-to-use-3d-human-parametric-model-for-all-ages/

## ATLAS (ICCV 2025, arXiv:2508.15767) — license/weights UNVERIFIED
- Decouples skeleton from shape; sparse nonlinear pose correctives; trained on 600K scans; ~21.6% better than SMPL-X at 32 components; 34% faster than SMPL-X. Project: https://jindapark.github.io/projects/atlas. Source: https://en.papernotes.org/ICCV2025/human_understanding/atlas_decoupling_skeletal_and_shape_parameters_for_expressive_parametric_human_m/

## Anny (NAVER Labs, Nov 2025, ECCV 2026) — APACHE-2.0 — VERIFIED LIVE (repo read 2026-11-18)
- URL: https://github.com/naver/anny ; blog: https://europe.naverlabs.com/blog/anny-a-free-to-use-3d-human-parametric-model-for-all-ages/
- Code Apache-2.0. Assets: MakeHuman/MPFB2 CC0; faceunits01 (facial actions) CC0; SOMA-X topology Apache-2.0. SMPL-X topology mode NON-COMMERCIAL ONLY (noncommercial.zip). README install note: "the free install may download non-commercial only assets when needed."
- 13,718 verts; default "anny" rig 104 bones; full MakeHuman rig 163 bones (fingers, toes, jaw, tongue, face, eyes). 11 semantic phenotype params (age/height/weight/muscle...) + 256 local changes. facial_actions with ARKit-style names (jawOpen, mouthSmileLeft). All ages infants→elderly. v0.6.2 (2026-10-26): speed-ups, SMPL-H support; v0.6 (2026-08-06): facial actions, new rig; v0.5 (2026-06-03): SOMA rig/topology; v0.3 (2026-02-04): smplx topology (non-commercial).
- Paper: arXiv:2511.03589. No clothing/textures.

## MHR / Momentum Human Rig (Meta, Nov 2025, arXiv:2511.15586) — APACHE-2.0 — VERIFIED LIVE (repo read 2026-11-18)
- URL: https://github.com/facebookresearch/MHR
- Apache-2.0. 18,439 verts, 127 joints, 7 LODs. 45 identity coeffs (20 body, 20 head, 5 hands), 204 pose params, 72 FACS-based facial expression blendshapes (artist-sculpted, sparse semantic, not PCA). Non-linear pose correctives (MLP). PyTorch, CPU/GPU, PyMomentum integration. TorchScript model available (LOD 1 only). SMPL/SMPL-X conversion tooling included.
- Limitations (paper, via emergentmind): omits eyeball geometry, teeth, tongue; pose correctives/expressions not conditioned on body shape. https://www.emergentmind.com/topics/momentum-humanrig-mhr

## MakeHuman — code AGPLv3, assets CC0
- Base mesh ~13k verts (hm08), 1,280 morph targets, default 163-bone rig (full fingers/toes, jaw, tongue, face), helper eyes/teeth/tongue meshes, skins/hair/eyes/clothes community packs (CC0 or CC-BY per pack). visemes02 (mouth shapes) CC0; faceunits01 (blinks/expressions) CC0. MPFB2 Blender add-on GPL-3.0 — use as tool only, don't ship.
- Sources: https://grokipedia.com/page/MakeHuman ; https://khyretos.github.io/kk-engine/HUMANS/ ; https://www.incineratorinc.com/credits/ ; https://zz85.github.io/midiviz/pianist/

## SAM 3D Body (Meta, late 2025) — photo → MHR params
- Single image → full-body mesh (pose, shape, hands, feet) in MHR params. ~12GB VRAM. Code MIT, weights SAM License (commercially permissive but NOT OSI-approved: no military/nuclear/espionage, no reverse engineering, Meta may amend terms unilaterally, litigation-termination clause; gated HF download requiring license acceptance). Sources: https://dev.to/arkadiuss/a-3d-body-scan-for-nine-cents-without-smpl-4me1 ; https://www.libreyolo.com/docs/models/sam-3d-body ; https://github.com/jokerealm/uni-hoi/blob/HEAD/model/sam-3d-body/README.md
- InstantHMR (Apache-2.0 code): real-time HMR on phone; nano/tiny/small/medium weights NON-COMMERCIAL (training data incl. SA-1B/COCO non-commercial photos); only medium-commercial is commercial. https://github.com/Naturalpad-studio/InstantHMR
