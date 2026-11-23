# Notes: 3D generators & part-level generation (read 2026-11-18)

## TripoSG (VAST, Mar 2025) — MIT code + weights
- 1.5B rectified-flow transformer over SDF VAE; geometry ONLY (no texture); watertight/manifold output; 8GB+ VRAM; ~6GB weights on HF (VAST-AI/TripoSG). No model update since scribble variant Apr 2025.
- Sources: https://builderai.tools/tool/triposg ; https://www.francisokafor.com/tools/tripo ; https://github.com/mpfaffenberger/skill-research/blob/HEAD/3d-mesh-design/triposg/SKILL.md
- TripoSR: MIT, ~6GB VRAM, vertex colors. Stable Fast 3D: Stability Community License, free commercial use only ≤$1M annual revenue.

## TRELLIS.2 (Microsoft Research, Dec 2025) — MIT — VERIFIED LIVE (repo read 2026-11-18)
- URL: https://github.com/microsoft/TRELLIS.2 ; paper arXiv:2512.14692
- 4B params, image-to-3D, O-Voxel ("field-free" sparse voxel): handles open surfaces, non-manifold geometry, INTERNAL ENCLOSED STRUCTURES. PBR: Base Color, Roughness, Metallic, Opacity (transparency). 512³ ~3s, 1024³ ~17s, 1536³ ~60s on H100. Training code released. Min 24GB VRAM (verified A100/H100). Linux only. GLB export.
- GOTCHAS: (1) project page says materials are "for academic and research purposes" — that disclaimer covers the page's demo content per trellis2.app/diflowrin; repo LICENSE is MIT (verified). CharForge README reads the project-page wording as research-only — disagreement noted; MIT license file is the operative document. (2) Default preprocessing ships RMBG-2.0 under CC BY-NC 4.0 — swap for BiRefNet (MIT). (3) nvdiffrast/nvdiffrec carry their own terms.
- Sources: repo (above); https://trellis2.app/blog/how-to-use-trellis-2 ; https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/00-SYNTHESIS.md
- TRELLIS v1 (Dec 2024, CVPR 2025): MIT, ~16GB VRAM.

## Hunyuan3D-2.1 (Tencent, Jun 13 2025) — Community License, TERRITORY EXCLUSION
- 3.3B shape + ~2B paint; full PBR; training code released. VRAM: 10GB shape / 21GB texture / 29GB both (low-VRAM community builds ~3–6GB with ~24GB RAM).
- License: Tencent Hunyuan 3D 2.1 Community License — territory EXCLUDES EU, UK, South Korea; §5.c extends the exclusion to the GENERATED MODELS themselves, not just weights; >1M MAU needs separate Tencent license; forbids using outputs to train competing models. 2.5/3.0/3.1 closed (hosted API only).
- Sources: https://3dtoolwiki.com/tools/hunyuan3d ; https://github.com/calesthio/generative-media-skills/blob/HEAD/skills/providers/3d-generation/tencent-hunyuan3d/SKILL.md ; https://triposr.org/blog/rodin-vs-hunyuan3d ; https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/00-SYNTHESIS.md

## CharacterGen (Tsinghua + VAST, SIGGRAPH 2024) — NOT Adobe
- Single image → pose-canonicalized (A-pose) 3D character mesh; multi-view diffusion + transformer sparse-view reconstruction; VRM/OBJ output; anime-focused; pairs with UniRig for rigging. Repo: https://github.com/zjp-shadow/charactergen (README read via search). License reported Apache 2.0 by ONE secondary source (https://github.com/svanvliet/fantasy-rpg/blob/HEAD/docs/research/claude-asset-research.md) — VERIFY LICENSE file before bundling.
- Correction: mission text said "CharacterGen (Adobe)" — wrong; Adobe's rigging work is RigAnything (SIGGRAPH TOG 2025).

## Part-level generation
- PartCrafter (NeurIPS 2025, PKU/ByteDance/CMU): MIT; 8GB VRAM; single image → multiple semantically distinct meshes (one per part) in one pass; compositional latent diffusion on TripoSG; ~34s on H20; parts can be missing/fused/mislabeled. https://wgsxm.github.io/projects/partcrafter/ ; https://github.com/wgsxm/PartCrafter
- HoloPart (VAST): amodal part completion — decomposes an EXISTING mesh into complete parts; license UNVERIFIED (repo has NOTICE file). CubePart (Roblox, May 2026): OpenRAIL. OmniPart (HKU, SIGGRAPH Asia 2025): license UNVERIFIED.
- Source: https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/oss-models.md (survey dated 2026-07-28)

## CharForge (Sep 2026, MIT code) — reference implementation of the whole "living character" pipeline
- Text/image → rigged, animated, game-ready character; glTF + FBX; Mixamo skeleton with fingers and jaw; face that blinks and talks; PBR textures; LODs; runs locally on Apple Silicon. README notes dependency traps: TRELLIS.2 project-page research wording; Qwen-Image 2.1 under Qwen Research License (non-commercial). https://github.com/majieddd/charforge

## Rodin / Hyper3D (Deemos) — CLOSED
- Current: Rodin Gen-2.5 (Gen-1 deprecated). No open weights. Quad output, 4K PBR, A/T-pose option. Rigging API endpoint added Oct 2026: templates human, quadruped, bird, dragon, kaiju, custom + human_UE, human_Unity, human_ActorCore; 0.5 credits base. ACT (rigging+animation) announced Oct 7 2026 — details unverified. Creator $30/mo, Business $120/mo (API access), credits $1.50. Sources: https://cosindra.ai/guides/rodin-to-unreal-engine-5 ; https://www.aicompare.ninja/en/tool/hyper3d-rodin
- ChatAvatar (separate Hyper3D product): text/portrait → full-body avatar package with facial controls, blendshapes, ARKit-compatible expressions, visemes, lip-sync, expression presets. Commercial license requires Business plan. Full-body rigging/animation still finished downstream. https://hyper3d.ai/features/chatavatar ; https://hyper3d.ai/blog/create-3d-avatars-with-chatavatar (updated 2026-11-05)
