# Talking heads and lip-sync — notes

Read 2026-11-18. All index unless noted.

## Landscape verdict

Best current open summary sources (jutsustudio.com/blog/open-source-lip-sync/, checked 1 Nov 2026; engagr R&D doc 2026-06-03; avatar-renderer-mcp feasibility doc, verified June 2026): "No HeyGen-grade, cleanly-licensed, self-hostable avatar model exists off-the-shelf today" — every open option is NC-licensed, closed/API-only, or permissive-code-but-contaminated (non-commercial InsightFace detector and/or research-only training data).

## 2D talking heads / lip-sync (open)

- **MuseTalk 1.5** (Tencent Music): best cleanly-shippable lip-sync — MIT code and weights, README says model is "available for any purpose, even commercially"; real-time 30fps+ on V100; runs on a 4 GB laptop GPU in fp16; 256×256 face region; no InsightFace (uses DWPose + S3FD); training code available (Apr 2025). Caveat: HF tag says creativeml-openrail-m (OpenRAIL behavioral terms via SD-VAE) vs prose "commercial OK" — reconcile in legal review. DWPose/openmmlab won't build on arm64 macOS.
- **LatentSync 1.5/1.6** (ByteDance): Apache 2.0 code, OpenRAIL++ weights (commercial-OK, behavioral terms); highest fidelity open dubbing (SD-based, 512×512 in 1.6, 256×256 in 1.5); 8 GB VRAM (1.5) / 18 GB (1.6); CUDA-only, diffusion = minutes/clip, not real-time; full training code + SyncNet; requires InsightFace (non-commercial) for alignment — swap detector or license InsightFace before commercial use.
- **SadTalker** (CVPR 2023): Apache 2.0; single image + audio → talking head via 3D motion coefficients; tested on M1 Mac; 256/512 face model; bundled Deep3DFaceRecon/Basel Face Model is non-commercial (contaminant).
- **LivePortrait** (Kuaishou): MIT code and weights; image/video + driving video (not audio); 19,481 stars, last push 1 Jun 2026; runs on Apple Silicon; depends on InsightFace buffalo_l (non-commercial) — swap to MediaPipe for commercial use.
- **InfiniteTalk**: Apache 2.0, built on Wan 2.1, unlimited-length audio-driven talking video (I2V + dubbing).
- **Wan2.2-S2V-14B**: Apache 2.0, 720p, big GPU.
- **ditto-talkinghead**: Apache 2.0, real-time streaming talking head, ships ONNX + TensorRT.
- **Hallo/Hallo2/Hallo3, EchoMimic/EchoMimicV2, V-Express, AniPortrait, FantasyTalking, EMO (Alibaba, no weights), OmniHuman-1 (ByteDance, no weights), JoyVASA (InsightFace-dependent), MuseV** — named, licenses/weights not yet verified in detail.

## 2D talking heads — non-commercial / gated

- **Wav2Lip**: research-only; README prohibits commercial use; LRS2 weights non-commercial. **CodeFormer**: NTU non-commercial.
- **Sonic** (Tencent + ZJU): CC-BY-NC-SA 4.0 — flatly non-commercial; uses YOLOFace v5m, not InsightFace, so NC license is its only blocker. **FLOAT**: CC-NC. **Duix.Heygem**: free only under 1,000 MAU. **HunyuanVideo-Avatar**: license void in EU/UK/South Korea.

## 3D speech-driven face animation

- **FaceFormer** (CVPR 2022, HKU, transformer, code released — license unverified). EvelynFan/FaceFormer, 899 stars. Source: https://china.meta-guide.com/resources/china-open-source-digital-human-projects
- **CodeTalker** (CVPR 2023, CUHK + Tencent AI Lab, discrete motion prior/VQ-VAE, code released — license unverified). Doubiiu/CodeTalker, 614 stars, last updated Sep 2023. Produces better lip sync with proper mouth closures on bilabial /b/. Sources: https://arxiv.org/pdf/2301.02379 and https://doubiiu.github.io/
- **FaceDiffuser; UniTalker** (ECCV 2024, unified model, code released); **FaceTalk** (CVPR 2024, motion diffusion for neural parametric head models); **EmoVOCA** (WACV 2025, emotional 3D talking heads, code + pretrained models at github.com/miccunifi/EmoVOCA, trained on EmoVOCA synthetic dataset from VOCASET + Florence4D); **StreamingTalker** (AAAI 2026 Oral, zju3dv, autoregressive diffusion, weights on ModelScope youtopia/StreamingTalker, arXiv 2511.14223); **LSF-Animation** (SIGGRAPH Asia 2025, code to be released at github.com/Dogter521/LSF-Animation); **SAiD + BlendVOCA** benchmark dataset; **DiffPoseTalk; 3DFacePolicy; MeshTalk** (closed); **JALI** (phoneme-based, 2016). Licenses mostly unverified.
- **PantoMimic / "Generating Face and Body Animation from Speech"** (2026, Instagram demos Aug 2026): open-source project, audio → 3D body + face motion parameters, Blender export, free Colab notebook (T4 GPU), Hugging Face Space. License/repo not verified — leads only.
- **Audio2Face-3D SDK** (NVIDIA, MIT) — already covered; analyzes speech to synthesize jaw, tongue, eye motion + skin deformation + emotion; pre-recorded and real-time.

## Lip-sync SDKs (lightweight, engine-side)

- **uLipSync** (hecomi/uLipSync): MIT — verified via GitHub API data (license key "mit") and an expert report. MFCC-based real-time lip-sync for Unity using Job System + Burst Compiler; first-class VRM 0.x and VRM 1.0 blendshape support; v3.1.4. Pull-in. Sources: https://api.github.com/repos/hecomi/uLipSync/events and https://www.scribd.com/document/982003416/An-Expert-Report-on-the-Open-Source-Ecosystem-for-TTS-Driven-Lip-Sync-Avatars
- **wlipsync** (mrxz): MIT, v1.3.1, MFCC-based lip-sync library using WASM and WebAudio based on uLipSync; updated 2026-08-06. Pull-in for web. Source: https://www.jsdelivr.com/package/npm/wlipsync
- **pylipsync** (spava002/pyLipSync): MIT, Python implementation of uLipSync. Source: https://pypi.org/project/pylipsync/0.2.1/
- **OpenFaceFX** (OpenFaceFX/OpenFaceFX, MIT, v0.1.0 initial public release 2026): clean-room, functional replacement for the FaceFX authoring pipeline — voice recording + transcript → animation curves driving a character's face; uses the widely-adopted Oculus/Meta 15-viseme convention; no FaceFX code/data; JSON/CSV output today, Unity AnimationClip / OVRLipSync-sequence exporter and ARKit-52 / MetaHuman / Preston-Blair remap tables on the roadmap. FaceFX assets were acquired by Speech Graphics in Sep 2025. Pull-in candidate. Sources: https://github.com/openfacefx/openfacefx/blob/HEAD/docs/COMPATIBILITY.md and https://github.com/openfacefx/openfacefx/commit/3dea923856d3431d4bfc38b7131e2965a5149b75
- **Rhubarb Lip Sync** (DanielSWolf/rhubarb-lip-sync): open, audio → viseme JSON (6–9 Preston-Blair-style mouth shapes), PocketSphinx or language-independent phonetic recognizer; used inside larger TTS+LLM avatar stacks. License NOT verified (commonly cited as BSD — do not assert).
- **OVRLipSync** (Meta/Oculus): free runtime, 15-viseme set (`sil PP FF TH DD kk CH SS nn RR aa E I O U`), same set as OpenFaceFX; Unity fork radiatoryang/lipstick. License terms not verified in detail.
- **SALSA LipSync** (Unity asset, commercial, v2.5.6): real-time mic/TTS, Timeline integration — the paid benchmark.
- **Speech Graphics, Faceware, AccuFACE/AccuLips (Reallusion)** — closed, not yet verified.
