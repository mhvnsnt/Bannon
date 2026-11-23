# Notes: auto-rigging, face rigs, talking (read 2026-11-18)

## UniRig (Tsinghua + Tripo, SIGGRAPH 2025) — MIT
- Two-stage: GPT-like AR transformer predicts skeleton (Skeleton Tree Tokenization) + bone-point cross-attention predicts skinning weights. Rig-XL dataset 14k+ rigged models. Code + checkpoints on HF (VAST-AI/UniRig).
- GOTCHA: released checkpoint trained on Articulation-XL2.0, NOT the Rig-XL/VRoid data behind the paper's headline numbers (215% rigging / 194% motion accuracy gains) — "The published results are not what you get from the released weights." Full Rig-XL/VRoid checkpoints still pending per README.
- Sources: https://github.com/VAST-AI-Research/UniRig ; https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/oss-models.md ; https://github.com/akillness/jeo-skills/blob/HEAD/.agent-skills/unirig/SKILL.md (MIT)

## SkinTokens / TokenRig (VAST, TOG 2026, released Feb 2026) — MIT code + weights
- UniRig successor. Single unified AR sequence (Qwen3-0.6B, Apache-2.0) predicts skeleton + skinning weights via learned discrete SkinTokens (FSQ-CVAE). 98–133% skinning accuracy gain, 17–22% bone prediction gain vs SOTA. ~14GB VRAM; weights ~1.6–2.3GB; no spconv (ONNX-exportable). Outputs generic bone_0…bone_N names — needs relabeling to Mixamo names for motion libraries.
- Sources: https://github.com/vast-ai-research/skintokens/blob/HEAD/README.md ; https://github.com/fernandotonon/qtmesheditor/blob/HEAD/THIRD_PARTY_AI_MODELS.md (weights MIT tag verified 2026-07, ungated) ; https://github.com/stevelittlefish/comfyui-skintokens-noblender/blob/HEAD/spec/RIGGING_ANIMATION_NOTES.md

## MagicArticulate (NTU + ByteDance Seed, CVPR 2025) — APACHE-2.0 — VERIFIED LIVE (repo read 2026-11-18)
- URL: https://github.com/Seed3D/MagicArticulate ; paper arXiv:2502.12135
- AR transformer skeleton generation + functional-diffusion skinning (paper). Articulation-XL2.0: 48K+ annotated models (46.7k train / 2k test). Skeleton inference 4.6GB VRAM, 1–2s/model. Repo README documents skeleton-generation weights release (Apr 2025, updated Aug 2025 to fix normalization bug); skinning inference code availability unclear from README — treat current release as skeleton-first. Paper caps skinning at 55 joints.
- Successor: Puppeteer (Sep 2025, NeurIPS 2025 Spotlight) — auto-rigging + animation, AR + attention skinning + differentiable animation pipeline, Articulation-XL2.0 59.4K models. (MagicArticulate README news; https://github.com/ayushk0808/z-shift/blob/HEAD/AUTO_RIGGING.md)

## RigAnything (Adobe, SIGGRAPH TOG 2025); RigNet (MIT CSAIL 2020)
- RigAnything: learned rigging; weights from Adobe official sources. RigNet: code available; license UNVERIFIED (listed in oss-models survey as unverified). Source: https://github.com/zeljkovranjes/auto-rigger/blob/HEAD/README.md

## Mixamo (Adobe) — free, royalty-free in finished works, NO redistribution
- Free with Adobe ID (no CC subscription). Characters + animations royalty-free for personal/commercial/non-profit incl. games/film. CANNOT redistribute raw character/animation files (asset packs, templates, stock sites) or use content to train ML models. Humanoid-only auto-rigger. Unavailable for Enterprise/Federated IDs and China country codes. Maintenance mode since 2015 acquisition; multi-day outage Jun 2025. FBX only.
- Sources: https://www.assetforgeindex.com/commercial-use/mixamo (checked 2026-10-18) ; https://www.meshy.ai/blog/mixamo-alternative

## AccuRig (Reallusion) — free app, commercial terms UNVERIFIED
- Free Windows desktop app, guided 5-step humanoid auto-rig, FBX/USD export. Free version: no facial rig, no skin-weight editing, no bone generation, multi-mesh import but can't rig separately (those in paid CC4.1). Commercial terms for the free app not spelled out on an official page (EULA grant worded for perpetual/subscription); Reallusion forum staff (Aug 2025) said a 100%-own character can be rigged and used in your game. Requires Reallusion account.
- Sources: https://www.reallusion.com/auto-rig/accurig/ ; https://starterloot.com/guides/mixamo-vs-accurig-for-rigging-game-characters/ (checked 2026-10-30) ; https://cosindra.ai/guides/accurig-to-ue5-skeleton

## Faceit (Blender add-on, paid ~$78) + Auto-Rig Pro (paid)
- Faceit: semi-automatic facial rig; generates the 52 ARKit-compatible shape keys; FACS presets; iPhone/webcam mocap; imports ARKit + NVIDIA Audio2Face data; built-in lip-sync. Works with Auto-Rig Pro / BlenRig body rigs.
- Sources: https://www.strayspark.studio/blog/best-blender-rigging-addons-2026 ; https://gachoki.com/best-blender-addons-for-animation/ ; https://faceit-doc.readthedocs.io/en/latest/mocap_general/

## ARKit 52 blendshapes — de facto standard
- Apple's 52 named facial blendshapes (jawOpen, eyeBlinkLeft/Right, mouthSmileLeft, etc.) are the interchange standard for face tracking (iPhone TrueDepth), VRM "Perfect Sync", Audio2Face, Faceit, ChatAvatar. Names themselves are a convention; no license issue in using the names. Blender = shape keys; glTF = morph targets.
- Source: https://faceit-doc.readthedocs.io/en/latest/mocap_general/ ; https://hyperties.org/read/ecg/the-whole-story/

## VRM 1.0 — open avatar standard (MIT spec)
- glTF 2.0-based; humanoid bone standard (15 required of 55 bones); 18 preset expressions: happy/angry/sad/relaxed/surprised, aa/ih/ou/ee/oh (lip-sync vowels), blink/blinkLeft/blinkRight, lookUp/Down/Left/Right, neutral; spring-bone physics; MToon materials; license metadata in file. Spec Sep 2022; Khronos joined VRM Consortium Oct 2024. ARKit-ready VRMs carry all 52 blendshapes.
- Sources: https://deepwiki.com/vrm-c/vrm.dev/3.1-vrm-1.0-standard ; https://news.viverse.com/post/vrm-models-explained ; https://www.facecam.ai/blog/what-is-a-vrm-file

## NVIDIA Audio2Face / ACE
- Audio2Face (Omniverse app): free; audio → blendshape animation; retargets to any human/human-esque face; blendshape conversion + blendweight export; Blender/Unreal export. Individual Omniverse license allows commercial use if ≤2 people create Project Content and batch use ≤2 GPUs; real-time streaming/live-avatar service needs ACE licensing. RTX GPU required.
- Audio2Face-3D SDK: C++/Python source under MIT license (audio → facial blendshapes, real-time lip-sync, on-device or cloud). Audio2Face-3D training framework: Apache; sample data under custom eval-only license. ACE NIMs: NVIDIA AI Product License.
- Sources: https://forums.developer.nvidia.com/t/commerical-use-of-audio2face/234934/2 ; https://forums.developer.nvidia.com/t/can-audio2face-headless-rest-api-be-used-for-commercial-use/257771 ; https://docs.omniverse.nvidia.com/audio2face/latest/common/legal.html

## 3D talking-head research (all FLAME-based; licenses vary per repo — VERIFY each)
- VOCA (2019), FaceFormer, MeshTalk, CodeTalker (2023, VQ-VAE, open-source implementation), FaceDiffuser (2023, diffusion), EmoTalk (emotion), DiffPoseTalk, DEEPTalk (AAAI 2025), FreeTalk (2026, arXiv:2603.15512 — topology-free, emotion-conditioned, works on unregistered meshes; "code and pre-trained models will be made publicly available"). Eurographics 2025 benchmark: model rankings do not generalize across datasets.
- Sources: https://diglib.eg.org/server/api/core/bitstreams/67ed3cba-03b7-4c8e-ba82-f4563ed6bcac/content ; https://arxiv.org/html/2603.15512
- uLipSync (Unity): MIT-licensed lip sync (per https://www.incineratorinc.com/credits/). Rhubarb Lip Sync: open-source phoneme-based lip-sync (license not re-verified this session).
- VASA-1 (Microsoft): no public code/weights release (background knowledge; not re-verified this session).
