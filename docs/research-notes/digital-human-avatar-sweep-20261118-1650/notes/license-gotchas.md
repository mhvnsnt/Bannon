# Cross-cutting license gotchas — notes

Read 2026-11-18. All index unless noted.

- **InsightFace models**: non-commercial — recurring contaminant (LatentSync, LivePortrait, JoyVASA). Swap to MediaPipe (Apache 2.0) detectors.
- **Basel Face Model (BFM)**: non-commercial — contaminates SadTalker/Deep3DFaceRecon pipelines. **CodeFormer**: NTU non-commercial. **LRS2 weights**: non-commercial.
- **MPI / Max Planck PS:License family** (SMPL, SMPL-X, STAR, SUPR, DECA, EMOCA, VOCA, MANO, DiffLocks, MOYO): non-commercial research/education/artistic only; commercial licensing now via Max Planck Innovation (smpl@max-planck-innovation.de) or Meshcapade sales for DiffLocks (sales@meshcapade.com); MANO commercial via ps-license@tue.mpg.de. Licenses also prohibit using the software to train methods for commercial/military/surveillance/pornographic/defamatory use.
- **"Code is Apache/MIT but weights are NC" pattern**: LHM (conflicted — see notes/realtime-vtuber.md), LHM++ (CC BY-NC weights), GaussianAvatars (CC-BY-NC-SA), Sapiens (CC-BY-NC), GarmageNet (CC BY-NC-ND despite "open-sourced" claim), PERM (single-view pipeline Adobe-gated), HaMeR (MIT checkpoint, MANO-derived weights).
- **VRM**: code license ≠ asset license; per-model embedded license flags govern.
- **MPFB/MakeHuman**: code GPL/AGPL but core assets CC0 — outputs are clean; do not embed GPL code in a closed product.
- **MB-Lab is the trap version**: code GPL v3, data AGPL v3, and generated models default to AGPL v3 (per MB-Lab docs license page) — an obstacle for closed-source games; only 2D renders are exempt. MB-Lab stable release 1.8.0 (6 Mar 2024), community fork animate1978/MB-Lab, Blender 4.0 support.
- **Daz/Genesis**: standard license is 2D renders only; any 3D distribution needs per-asset Interactive Licenses; no derivatives of the 3-D models; see notes/hands-daz-benchmarks.md.
- **Hunyuan3D-2.1**: excludes EU/UK/South Korea (known trap from mission).
- **Ready Player Me shutdown** (31 Jan 2026) and **Meta Avatars SDK EOF** (v40.0.1 final) are the two big 2026 platform deaths; **Meshcapade→Epic** (Feb–Apr 2026) is the big 2026 acquisition.
- **Anny flag**: one license audit describes Anny as "Apache-2.0, with a non-commercial exception" — re-verify against the mission's Apache-2.0 statement.
- **GNM checksum discrepancy**: two different SHA-256 values for gnm-v3 weights in different mirrors — do not quote a checksum without re-checking.
- **LHM weights conflict**: Apache-2.0 (one audit) vs CC BY-NC (Splattie landscape) vs no stated terms (hysenlabs) — resolve on the HF card before any use.
- **GarmageNet license conflict**: CC BY-NC-ND 4.0 in LICENSE history vs an MIT file in one commit vs GitHub NOASSERTION — treat as teardown-only.
- **VOCA license conflict**: MPI page says MIT; repo README says non-commercial research — treat as non-commercial.
- **ChatGarment Apache-2.0**: only evidenced by a screenshot of the repo in a Facebook post — verify on the repo.
- **MuseTalk OpenRAIL caveat**: HF tag creativeml-openrail-m vs README "commercial OK" — reconcile in legal review.
- **Open-AoE/MANO**: commercial dataset license does not cover MANO-derived hand files inside it — audit per-file licenses in any dataset.
- **3DGS base license**: graphdeco-inria/gaussian-splatting carries Inria/MPII research license — commercial use needs consent; contaminates downstream 3DGS projects.
- **Ultralytics YOLO**: AGPL-3.0 — copyleft; Enterprise license to bypass.
- **VRChat SDK**: non-commercial license for internal development — building on the VRChat SDK is not a commercial product path.
- **Live2D sample models**: non-commercial (Free Material License) even though the SDK is free for indie.
- **Unverified licenses** (do not pull in until checked on the repo): GarmentCode, NeuralHDHair, MonoHair, CodeTalker, FaceFormer, Garment3DGen, UniTalker, Rhubarb Lip Sync, UniHair, HairGPT, LightSpeed, AMS, Digital Salon (API says MIT — verify), HairStep (fork metadata says MIT — verify), vid2anim, AccuRIG (no license page found).
