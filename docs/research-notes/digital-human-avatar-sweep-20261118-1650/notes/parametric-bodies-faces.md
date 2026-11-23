# Parametric bodies and faces — notes

Read 2026-11-18. All index unless noted.

## Bodies (beyond Anny / MHR, already covered)

- **SUPR** (MPI, ECCV 2022): sparse unified part-based body model trained on 1.2M body/head/hand/foot scans. TF + PyTorch implementations "publicly available for research purposes" only — non-commercial (MPI PS:License). Teardown only. Source: https://is.mpg.de/ps/publications/supr
- **STAR** (MPI, ECCV 2020): sparse trained articulated body regressor, ~10x fewer parameters than SMPL; non-commercial research license; commercial licensing via Meshcapade / smpl@max-planck-innovation.de. Teardown only. Source: https://star.is.tue.mpg.de/license.html
- **GHUM / GHUML** (Google): generative 3D human shape/pose model (60K configs, 10,168-vertex mesh) — NOT publicly released as a model. Appears only inside MediaPipe/BlazePose shipped `.task` files, which carry their own Apache 2.0 model card ("BlazePose GHUM 3D"). Teardown only (as a shipped model file it is usable via MediaPipe, not as a body model).
- **SMPL family**: non-commercial (license + patent) — known trap, confirmed across sources. Commercial licensing now via Max Planck Innovation (smpl@max-planck-innovation.de).
- **Anny flag**: a license audit (claims registry, verified 2026-07-27) describes Anny (NAVER) as "Apache-2.0, with a non-commercial exception" — conflicts with the mission's statement that Anny is Apache-2.0. Re-verify before commercial reliance. MHR (Meta, facebookresearch/MHR) verified Apache-2.0 in the same audit.

## Faces

- **DECA and EMOCA** (MPI): non-commercial scientific-research license (PS:License 1.0); commercial via ps-license@tue.mpg.de. Teardown only. Source: https://emoca.is.tue.mpg.de/license.html
- **FaceVerse** (Tsinghua, CVPR 2022): code BSD-2-Clause; dataset non-commercial research only (agreement form required); built from 60K fused RGB-D images + 2K high-fidelity head scans, East Asian data; v4 released 19 Dec 2024 (ResNet50 parameter prediction); v3 full-head model. Code pull-in candidate; data is the blocker.
- **VOCA** (MPI, CVPR 2019): conflicting license signals — MPI project page lists licence_type "The MIT License," but the repo README says "Free for non-commercial and scientific research purposes" under MPI terms; VOCASET (29 min, 12 speakers, 60 fps) research-only. Treat as non-commercial until resolved.
- **BFM (Basel Face Model)**: non-commercial — contaminates SadTalker/Deep3DFaceRecon pipelines.
- **GNM** (Google, Apache 2.0) is the standout open face/head model of 2026 — see notes/named-gnm-mpfb.md. Outperforms FLAME per its paper; covers eyes/teeth/tongue.
