# Digital-Human & Avatar Technology Landscape — November 2026

Research for: independent builder expanding Forge3D (open-source text/image-to-3D-character tool) + companion product into complete digital humans/avatars.
Research date: 2026-11-18. All facts dated November 2026 unless noted.
Evidence flags: **verified live** = read in the research browser on 2026-11-18; **index** = web-index search results read 2026-11-18. Items already covered by prior research (Anny, MHR, SkinTokens/TokenRig, TRELLIS.2, Pixal3D, TripoSG, FLAME 2023 Open, Audio2Face-3D SDK, VRM 1.0, PartCrafter, MakeHuman CC0 assets, SAM 3D Body) are referenced only where they connect to new items.

## Summary

**The two named items both check out, and both are top-tier pull-ins.** Google GNM (Apache 2.0, **verified live**) is the best open parametric head model available in November 2026: skin, eyes, teeth and tongue in one statistical space, paper-claimed to outperform FLAME. MPFB 2.0.18 (GPL-3.0-or-later code, CC0 core assets, **verified live**) is the best open full-body generator: one click to a rigged, textured, animation-ready human in Blender 4.2+. Its gaps are a missing facial rig and GPL code (outputs are clean; the code cannot be embedded in a closed product).

**The landscape in one paragraph.** The open stack for a complete digital human is now genuinely shippable: GNM (head) + Anny/MHR (body) + MPFB (Blender body generation) + SkinTokens (rig) + MediaPipe (pose/hands/face, Apache 2.0) + MuseTalk (lip-sync, MIT) + uLipSync/OpenFaceFX (engine-side lip-sync, MIT) + Blender hair curves + GroomLab (Apache 2.0) + Poly Haven/ambientCG (CC0 materials) + Seamly2D/GarmentCode (garments). The closed bar is MetaHuman (free under $1M, now usable in any engine) and the games Hellblade II and Death Stranding 2. The traps are all license-shaped: the entire MPI/SMPL/MANO family is non-commercial; "Apache code, NC weights" is a recurring pattern (LHM++, GaussianAvatars, Sapiens, GarmageNet); InsightFace and the Basel Face Model contaminate otherwise-clean talking-head pipelines; Daz/Genesis content cannot be redistributed or derived in 3D at all; and two 2026 platform deaths (Ready Player Me, Meta Avatars SDK) plus the Epic–Meshcapade acquisition reshaped the field.

**Mars's three additions, in brief.** (1) *Hair*: Tripo3D-style fused hair fails the game standard because it is a static shell with no groom, roots, or physics; the fix is a separate-hair pipeline — generate/fit strands rooted to the scalp, then derive cards (Strands2Cards-class) and Alembic grooms (UE Groom / Blender curves / GroomLab). (2) *Fingers*: generated models' fingers never move because the mesh fuses them — a rig can only bend fingers the mesh separates; the shippable open hand stack is separated-finger meshes + full finger chains (Mixamo 65-bone / Rigify / AccuRIG) + MediaPipe Hand Landmarker (Apache 2.0) + NVIDIA SOMA-X hand (Apache 2.0) as the MANO replacement. (3) *Daz/Genesis*: excellent morph-driven render tool, but its EULA forbids redistribution and derivatives of the 3D models and requires per-asset Interactive Licenses for games — nothing from it can enter a shipped product; MetaHuman and Character Creator 5 beat it for real-time/game use, and the open stack beats it on licensing. (4) *Benchmarks*: the piece-by-piece bar is set by MetaHuman's rig (~700–800 facial joints, 52 ARKit blendshapes, Rig Logic, DNA format, RBF correctives, strand grooms) and by Hellblade II / Death Stranding 2 (photogrammetry + performance capture + material/lighting/animation stacks). The product principle — **everything fully articulated by default (blink, moving mouth, moving fingers) unless the user opts out** — is the MetaHuman bar applied to generated characters, and the report's pipeline section (§14) specifies exactly what "default output" must contain.

## Findings

### 0. Named items to verify: Google GNM and MPFB

#### (a) Google GNM — Generative aNthropometric Model — VERIFIED, pull-in #1

- **Repo (verified live):** https://github.com/google/GNM — "An open ecosystem of parametric human models and perception stacks, starting with GNM Head." 1.6k stars, 178 forks, 13 contributors, 178 commits; latest commit 2026-11-16. Created 2026-03-23.
- **License (verified live):** Apache-2.0, shown in the repo sidebar and README: "The ecosystem is released under the Apache 2.0 permissive license suitable for both non-commercial and commercial applications."
- **Paper (index):** https://arxiv.org/abs/2607.23687 — "GNM Head: A Generative aNthropometric Model of the human head," Ploumpis et al. (32 authors, Google). Submitted 26 Jul 2026 (v1), revised 11 Sep 2026 (v3); technical report announced 2026-07-28.
- **What it produces:** a parametric 3D statistical head/face model covering head, face, neck, eyeballs, teeth, and tongue in one unified statistical space; fine-grained disentangled control over identity, expressions, head pose; pupil dilation; sclera/cornea shape varying with identity; specialized sub-models for ocular and intra-oral structures; trained on high-resolution 3D scans + artist-made anatomy samples. The paper claims it consistently outperforms FLAME on fitting target 3D face scans, geometric tracking fidelity, and generative expressiveness.
- **Weights (index):** `google/gnm-v3` on Hugging Face Hub and Kaggle Models, v3.0, file `gnm_head.npz` (template shape, identity basis, expression basis, skinning weights, UV layout). Auto-downloaded on first use, cached in `~/.cache/gnm/models/`. Weights also Apache 2.0. **Checksum discrepancy:** two different SHA-256 values appeared in different mirrors — do not quote a checksum without re-checking.
- **Compute:** a statistical model, not a neural generator — runs on CPU; backends NumPy, JAX, PyTorch, TensorFlow; tested with Python 3.13; semantic parameter sampling; XR Blocks demo (github.com/google/xrblocks, demos/gnm).
- **Stated limitation:** trained on binary gender categories and four broad demographic groups; does not fully represent the spectrum of gender identities or global population diversity.
- **What it lacks:** it is a shape/expression model, not a rig — no facial rig, no skinning to a game skeleton, no hair, no body. Roadmap intends a full suite of statistical models plus perception/analysis tech; GNM Head is the first release.
- **Pipeline fit:** replaces/augments FLAME 2023 Open as the head model. Teeth + tongue in the same statistical space is the differentiator for talking/mouth work (Audio2Face-3D drives jaw/tongue/eyes; GNM gives those parts real geometry). Pair with a face rig built from the GNM expression basis (e.g. ARKit-52 blendshape targets derived from GNM) and graft onto an Anny/MHR/MPFB body at the neck.

#### (b) MPFB — MakeHuman Plugin for Blender — VERIFIED, pull-in #1 (Blender-side)

- **Listing (verified live):** https://extensions.blender.org/add-ons/mpfb/ — "Human character generator and editor," by Joel-Palmius. Version **2.0.18**, updated 2026-10-10, 43.8 MB, **306,519 downloads** (live page count), rating 5.0/5 (38 reviews), Blender 4.2 LTS and newer.
- **License (verified live):** GNU General Public License v3.0 or later (listing sidebar). Core assets and hm08 base mesh are CC0; asset packs CC0 or CC-BY; "what you make is yours, commercial work included" (index). Community assets can carry other licenses — commercial shipping needs per-asset checks.
- **What it produces (verified live):** "MPFB is a free and open source character generator for Blender. It builds complete humans — body, face, skin, eyes, hair, clothes, rig and weight painting — directly in the viewport." One click from nothing to a rigged, textured, animation-ready human; parametric modelling (age, weight, muscle, height, proportions, detailed face/body sliders); automatic rigging with a choice of rigs including Rigify, with IK and FK; procedural skin and eye materials; asset library for clothes, hair, body parts, materials, poses and expressions; standard Blender meshes and armatures throughout — export to Mixamo, Unity, Unreal or Godot. "MPFB is a parametric modelling tool, not a library of scanned photoreal humans."
- **2.0.18 (verified live + index):** feature release — asymmetry targets, improved new-user UX; hair editor updated for Blender 5.2. Full notes: https://static.makehumancommunity.org/mpfb/releases/release_2018.html
- **Asset packs (verified live):** ships with a small built-in asset set; install "MakeHuman system assets" first (267 MB, CC0 — index) — it holds the skins, eyes, teeth and proxy meshes the other libraries assume. Install: MPFB tab → Apply assets → Library settings → Load pack from zip file, then restart Blender.
- **What it lacks (index):** **no facial rig ships with it** (per 3dxdev review). Rigs offered: standard, game-engine, Mixamo and Rigify. One headless example (vsim docs) generates a ~22k-vertex human with a 53-bone rig, applies a real skin texture, adds a walk, exports glTF.
- **Ecosystem (index):** MakeHuman II (standalone successor, makehumancommunity/makehuman2) is v2.0.1 "Fantasy," AGPL-3.0; original MakeHuman 1.x no longer developed. Community forums shut down permanently; asset repository down but asset files still online via a JSON metadata file; static site and GitHub repos remain online. MakeHuman 2.0.8 shipped Visemes 01/02 asset packs (7 Feb 2026) with CC0-licensed viseme targets for direct export — useful for lip-sync blendshapes (secondary source: https://copyprogramming.com/howto/makehuman-visemes-to-shape-keys-for-unity).
- **Pipeline fit:** GPL code means it cannot be embedded in a closed-source product, but its outputs are clean — use as a pipeline stage (headless Blender automation) or as the reference implementation for a parametric body generator, not as a library import. Pairs with GNM (head) + Anny/MHR (body parameters) + SkinTokens (rig). It is also the fastest way to get a *complete* baseline character (body + skin + eyes + teeth + clothes + rig) against which to test every other stage.

### 1. Parametric bodies and faces (beyond Anny, MHR, FLAME 2023 Open)

| Item | Status | License | Verdict |
|---|---|---|---|
| SUPR (MPI, ECCV 2022) — sparse unified part-based body, 1.2M scans | Open code | Research-only (MPI PS:License) | Teardown only. https://is.mpg.de/ps/publications/supr |
| STAR (MPI, ECCV 2020) — ~10x fewer params than SMPL | Open code | Non-commercial research; commercial via Meshcapade / smpl@max-planck-innovation.de | Teardown only. https://star.is.tue.mpg.de/license.html |
| GHUM/GHUML (Google) — 60K configs, 10,168-vertex mesh | Not released as a model | Appears only inside MediaPipe/BlazePose `.task` files (Apache 2.0 model card) | Teardown only; usable via MediaPipe, not as a body model |
| DECA / EMOCA (MPI) | Open code | Non-commercial scientific-research (PS:License 1.0); commercial via ps-license@tue.mpg.de | Teardown only. https://emoca.is.tue.mpg.de/license.html |
| FaceVerse (Tsinghua, CVPR 2022) | Code open | Code BSD-2-Clause; dataset non-commercial (agreement required); 60K RGB-D + 2K scans, East Asian data; v4 Dec 2024 | Code pull-in candidate; data is the blocker |
| VOCA (MPI, CVPR 2019) | Open code | **Conflicting:** MPI page says MIT; repo README says non-commercial research; VOCASET research-only | Treat as non-commercial until resolved |
| SMPL family | — | Non-commercial (license + patent); commercial via Max Planck Innovation | Known trap — confirmed |

**Anny flag (index):** a license audit (claims registry, verified 2026-07-27) describes Anny (NAVER) as "Apache-2.0, with a non-commercial exception" — this conflicts with the mission's statement that Anny is Apache-2.0. Re-verify before commercial reliance. MHR (Meta, facebookresearch/MHR) was verified Apache-2.0 in the same audit.

### 2. Hair systems

#### How professional game hair works

- **Three representations.** (1) **Hair cards** — flat polygon strips with alpha-masked hair textures: the industry standard for games (performant, controllable). (2) **Strand-based** — real curves/tubes per strand: highest quality, film and high-end real-time. (3) **Shell/cap hair** — a solid mesh shaped as a hairstyle: mobile/stylized.
- **UE Groom system** (experimental UE 4.24, Dec 2019; production-ready 4.26): imports strands via Alembic (.abc), renders individual strands, simulates physics per-strand via Niagara, falls back to cards/meshes at distance. Epic's docs call it a minimal viable implementation that provides no tools for shaping hair itself. As of 2026, viable for PC/console mid-to-high-end, not mobile/Switch-class.
- **MetaHuman grooms:** strands at high LOD, cards/mesh at lower LODs; short hair (eyebrows) baked into skin textures at low LOD. The standard technique is **guide-strand simulation** — simulate a subset of guides, interpolate the rest.
- **History:** AMD TressFX (Tomb Raider 2013, first real-time per-strand hair physics in a game); NVIDIA HairWorks (Witcher 3, 2015: Geralt ~30,000 hairs, 115,000 in close-ups, ~6,000 in beard); EA Frostbite strand-based hair (SIGGRAPH 2019).
- **The coily/curly gap:** cards become visibly polygonal for highly curled styles and coily hair loses fidelity with limited card counts (Strands2Cards 2025; auto card-extraction 2025). A June 2026 FAccT study (Kim et al.) reviewed 6,864 SIGGRAPH/TOG papers and confirmed the field's algorithms targeted pale skin and straight hair — methods designed for coiled geometry are needed, not just more compute. Source (index): https://www.luxsymbolica.com/post/post-hair-physics-in-gaming-2026-update

#### Why Tripo3D hair fails the game standard — and the fix

Generated meshes fuse hair into the body mesh as a static shell/blob with no separate groom, no strand/card structure, no root/attachment data, no physics. It cannot move, be simulated, LOD-swapped, or restyled. **The fix is a separate-hair pipeline:** the character generator must emit hair as an independent groom asset rooted to the scalp (strands with roots, or cards with a scalp cap), and the pipeline must then derive cards and/or Alembic grooms for the engine. Concretely: (1) detect/segment the hair region on the generated mesh and extract or fit a scalp + hair volume; (2) generate strands from the hair volume (PERM/HairStep/UniHair-class reconstruction, or a groom library fitted to the head); (3) author/clean the groom in Blender curves or GroomLab; (4) export Alembic grooms for UE Groom and/or auto-generate cards (Strands2Cards-class) for the game LOD; (5) simulate with guide strands (Blender Hair Dynamics, UE Niagara, AMS-class solvers). Hair must be a first-class export (`.abc` / USD curves / cards + textures), never part of the body mesh.

#### Hair items — pull-in vs teardown

| Item | License | What it produces | Verdict |
|---|---|---|---|
| Blender hair (curves + Geometry Nodes, Principled Hair BSDF, Hair Dynamics node in 5.2) | GPL (part of Blender) | Full grooming: curves sculpt brushes, node assets (Generate/Interpolate/Clump/Curl/Noise), Alembic/USD export (export_curves=True) | **Pull-in.** GroomExporter add-on (free, turbocheke) writes the UE Groom schema; scale 100x (m→cm) for UE; disable children hairs + Blender dynamics before export |
| GroomLab (getgroomlab.com) — universal groom system, Maya/Blender/standalone, guides + 60+ node graph, `.groom` format, Alembic/USD export | Apache-2.0, early access 0.49.1 | Professional grooms for Arnold/V-Ray/RenderMan/Unreal/Unity | **Pull-in — top grooming candidate** |
| HairStep (CVPR 2023) — single-view 3D hair via strand + depth maps | Code appears MIT (verify on original repo); HiSa/HiDa datasets NC research-only | Strand model from one image | Pull-in (code) with dataset caveat |
| Digital Salon (SIGGRAPH Asia 2024, arXiv 2507.07387) — AI + physics grooming, text-guided retrieval, 10k–80k strands real-time on a laptop GPU | GitHub API lists MIT (verify on repo) | Interactive grooming + simulation | Pull-in candidate |
| AMS (ICCV 2025, arXiv 2412.17144) — biphasic mass-spring dense hair sim, real-time on consumer hardware | Authors say open source (license unverified) | Strand-level dense hair simulation | Pull-in candidate once license confirmed |
| UniHair (2024, arXiv 2409.16863) — single-view reconstruction incl. braids; ~2 min coarse + ~40 min refinement on RTX 3090Ti | Unverified | Strand model from one image | Verify license first |
| HairCS (arXiv 2609.16465) — converts hair cards → strands, roots uniformly distributed on scalp | Unverified | Strand grooms from card models | Verify license first. https://arxiv.org/html/2609.16465v1 |
| HairGPT (2026, ACM TOG) — strand-as-language autoregressive synthesis; LightSpeed (arXiv 2506.16504 / 2608.13679); StrandDesigner (2025, code "will be released"); PanoHair, CT2Hair, HAAR, 3DGH, CHARM | Unverified / unreleased | Various strand generation | Watch list |
| PERM (ICLR 2025 Spotlight, github.com/c-he/perm) — learned parametric hair model ("SMPL for hair"), Hair20k, outputs `.abc`/`.data` | Code open; **single-view reconstruction pipeline NOT open** — individual Adobe release license required (yizho@adobe.com); Adobe-internal-data models need separate license; weak on curly/kinky hair; CUDA 11.3+ | Parametric hairstyles (guide strands + curl wisps) | Partial pull-in (parametric model); teardown for reconstruction |
| DiffLocks (CVPR 2025, arXiv 2505.06166) — diffusion transformer, single image → 100K strands of 256 points; first to reconstruct highly curled/afro hair from one image | Non-commercial scientific research only; commercial via sales@meshcapade.com; code NOASSERTION | 3D strands from a frontal image | **Teardown only** |
| Neural Haircut (ICCV 2023) | CC BY-NC 4.0 | Strand model from monocular video | **Teardown only** |
| GaussianHaircut | CC BY-NC-SA 4.0 + Inria/MPII research license | Strand model | **Teardown only** |
| NeuralHDHair (CVPR 2022) / MonoHair (CVPR 2024 Oral) — single-image / monocular-video strand reconstruction | **Licenses not verified** | High-fidelity strand models | Verify before use. https://github.com/KeyuWu-CS/MonoHair/blob/master/readme.md |
| Strands2Cards (SIGGRAPH Asia 2025, DOI 10.1145/3757377.3763864) — automatic strands → hair cards, 100k+ strands, best on curly/wavy volume | Paper only, no code found | Hair cards from strands | **Teardown (reimplement)**. https://sa2025.conference-schedule.org/presentation/?id=papers_1368&sess=sess134 |
| Auto Hair Card Extraction (SIGGRAPH Asia 2025, arXiv 2505.18805, LightSpeed Studios) | Unverified | Hair cards via differentiable rendering | Teardown |
| XGen (Maya), Ornatrix, Yeti, Shave and a Haircut, Houdini groom | Closed; Maya $2,010/yr ($255/mo), Indie ~$330/yr; Houdini Indie $299/yr, Core $1,475/yr rental / $1,995 perpetual, FX $3,505/yr / $4,495 perpetual | Industry-standard grooming | **Teardown only** |
| GroomForge PRO (Blender→UE, $25) | Closed | Alembic grooms + card building + guide rigging | Buy or teardown |

### 3. Clothing and garment generation

| Item | License | What it produces | Verdict |
|---|---|---|---|
| GarmentCode (ETH Zurich, SIGGRAPH 2023, github.com/maria-korosteleva/GarmentCode) — first DSL for parametric sewing patterns | **Not yet verified** | Programmable parametric sewing patterns + configurator | Verify license; likely the garment backbone |
| GarmentCodeData — 115,000 programmatic garments; 72% of valid patterns converge in physics sim | (dataset terms unverified) | Training/eval data for garment models | Verify terms |
| ChatGarment (CVPR 2025) — VLM garment estimation/generation/editing from image or text, builds on GarmentCode | Screenshot of repo shows Apache-2.0 (verify on repo) | Sewing patterns + 3D garments from photo/text | Verify on repo |
| AIpparel (CVPR 2025) — 7B multimodal foundation model for sewing patterns | Unverified | Sewing patterns | Verify |
| Design2GarmentCode (CVPR 2025) — LMM program synthesis to GarmentCode | Unverified | GarmentCode programs | Verify |
| GarmentDiffusion (IJCAI 2025) — multimodal diffusion transformer, SOTA on DressCodeData/GarmentCodeData, ~1s on a single A10 | Unverified | Sewing patterns | Verify |
| SewFormer, PanelFormer, SewingLDM, SewFusion (2026), SwiftTailor (2026), DressCode (CVPR 2024), GarDiff, NeuralTailor, GarmentNets, BCNet, SMPLicit, DIG, FabricDiffusion | Mostly unverified | Various pattern/garment generation | Verify each |
| GarmentX (Pattern Recognition 2027) — 125-parameter GarmentCode-compatible representation; 378,682 pairs | Code/weights/dataset "will be released upon publication" — not yet released | Garment parameters from images | Watch |
| Seamly2D — parametric 2D pattern CAD, DXF (AAMA/ASTM)/PDF/SVG export; new release 14 Sep 2026 | **GPLv3+**; users own their patterns outright | Flat patterns from measurements | **Pull-in** (as a tool/stage, GPL). https://designerbox.ai/blog/ai-pattern-making-software/ |
| Garment3DGen (Meta Reality Labs, 3DV 2025, arXiv 2403.18816) — base mesh → simulation-ready textured garment from image/text; ~5 min on one GPU | **Not yet verified** | Simulation-ready 3D garments | Verify before use. https://ar5iv.labs.arxiv.org/html/2403.18816 |
| GarmageNet (Style3D, TOG 44(6) Dec 2025, arXiv 2504.01483) — patterns + sewing relationships + simulation-ready 3D init from text/sketch/photo; GarmageSet 14,801 garments | **Conflicting:** "open-sourced" claim vs CC BY-NC-ND 4.0 in LICENSE history vs MIT file in one commit vs GitHub NOASSERTION | Full garment pipeline | **Teardown only / verify first** |
| Marvelous Designer / CLO, Browzwear VStitcher, Optitex, Style3D | Closed, commercial | Industry-standard garment authoring + sim | **Teardown only** |
| Cloth sim: Blender cloth (GPL), Houdini Vellum, Unreal Chaos Cloth, ArcSim (open, unverified) | Mixed | Simulation | Blender cloth pull-in; rest teardown |

### 4. Skin and material systems

| Item | License | Verdict |
|---|---|---|
| Poly Haven (polyhaven.com/license) — HDRIs, textures, 3D models; 2,000+ textures up to 8K | **CC0**, commercial OK, redistribution allowed | **Pull-in** |
| ambientCG — CC0 PBR materials, decals, HDRIs, models (Color/Roughness/AO/Displacement/NormalGL/NormalDX) | **CC0** | **Pull-in** |
| Material Maker (open procedural textures); Blender SSS; glTF PBR | Open | Pull-in |
| Texturing.xyz — scanned human skin, face displacement, material textures; SKAP tool (Mar 2026) generates ultra-detailed 16K skin from a 2K character | Paid; commercial use with conditions; **no AI training** | Buy or teardown — do not train on it |
| Substance 3D (Adobe), Mari (Foundry), ZBrush (Maxon, ~$49/mo), 3D.SK, Ten24, RenderPeople (commercial scans) | Closed | Teardown / buy |

### 5. Full digital-human platforms

- **MetaHuman (Epic)** — free under $1M annual revenue (UE EULA); UE 5.6 removed the Unreal-only restriction (usable in any engine since 2025); browser-based Creator; Mesh to MetaHuman from scans; UE 5.8 (June 2026) added mesh-to-MetaHuman in Creator + the free Markerless Motion Capture plugin (see §10). The photoreal bar. Teardown target (closed, EULA-bound).
- **Epic acquired Meshcapade** (announced 18 Feb 2026, closed April 2026). Meshcapade's online platforms shut down 18 April 2026; Mocapade winding down (July 2026); SMPL licensing moved to Max Planck Innovation, independent of Epic.
- **Character Creator 5 (Reallusion)** — $299 Standard one-time, $479 Deluxe (adds ActorMIXER), 30-day trial; the pragmatic hand-authored alternative to MetaHuman for game-ready characters with clothing, morphs and animation export. Sources (index): https://rankite.com/blog/best-character-creation-software and https://www.guideflow.com/blog/character-creation-software
- **DAZ Studio** — free app; content paid; Daz Premier $18.98/mo or $199/yr. Full evaluation in §12.
- **Avatar SDK / MetaPerson (Itseez3D)** — selfie → rigged full-body avatar in seconds; Cloud API + SDKs (Unity/Unreal/Web/iOS/Android); first avatar free, commercial plans; GLB/glTF/FBX export. Closed.
- **Avaturn** — free non-commercial (developer program); Pro $800/mo; ARKit blendshapes. **Genies** — free Unity-only SDK, stylized. **VTubeMe** — $7.99 one-time per avatar, commercial use included.
- **Ara 3D Gen** (ara3dgen.com, github.com/olatunde85/3d-gen) — free and open-source browser character generator on the CC0 MakeHuman dataset (900+ morph targets, 219 detail sliders, 20 photo-based skins, 3 detail levels); Mixamo bone names; 216 animations; GLB/FBX/OBJ export; npm package, three.js library, CLI, MCP server. **Pull-in candidate worth a closer look.**
- **AI avatar video platforms (closed, SaaS)** — pricing verified Oct–Nov 2026 (index): **HeyGen** Creator $29/mo ($24/mo annual, 600 credits, 1080p), Pro $49/mo, Business $149/mo + seats; free 3 watermarked videos/mo; Avatar IV engine; Instant Avatar (~5 min selfie clone); 175+ languages. **Synthesia** Starter $19/mo monthly ($9 first month; $18/mo annual, 10 min/mo), Creator $89/mo ($59/mo annual, 30 min/mo); free Basic; Enterprise holds SCORM/SSO/Video Agents (real-time agents Enterprise-only in 2026); Express-2 engine; 160+ languages. **D-ID** Lite $5.90/mo ($4.70/mo annual, 10 min/mo, personal use only), Pro $29/mo ($16/mo annual adds commercial license), Advanced $196/mo (100 min, 3 agents); 14-day trial; V4 Expressive Visual Agents launched 16 Mar 2026. Sources: https://www.heygen.com/blog/heygen-vs-synthesia-vs-d-id and https://the64th.com/colossyan-alternatives/
- **Soul Machines, Uneeq, Colossyan, Hour One, DeepBrain AI, Elai, Vidnoz, Rephrase, Meta Codec Avatars, RODIN (Microsoft), Ziva Dynamics/ZivaRT (Unity), Faceware, Dynamixyz** — closed; not verified in detail. Teardown only.

### 6. Avatar systems

- **Ready Player Me — SHUT DOWN 31 Jan 2026** (Netflix acquired the company, announced 19 Dec 2025). Creator, iframe, API, hosted avatars and PlayerZero all offline; technology now lives only inside Netflix's gaming platform. Do not plan on it.
- **VRChat** — closed platform, free; SDK license is limited, personal, revocable, **non-commercial** (hello.vrchat.com/legal/sdk). Avatars SDK 3.10.6 (30 Oct 2026) added native face tracking via the community Unified Expressions standard; Unity 2022.3.22f1; Avatar Marketplace launched May 2025. Rig requirements (see §11): head/hands/feet + pelvis/spine/chest/neck/shoulders mapped; finger bones required for full IK.
- **VRM ecosystem** (VRM 1.0 already covered) — spec MIT; license metadata baked into each `.vrm` file (commercial/redistribution/modify flags travel with the file). UniVRM (Unity, MIT); VRM Add-on for Blender (saturday06, MIT/GPL-3.0, Blender 2.93–5.2, updated Aug 2026, Python automation API); three-vrm (pixiv, MIT, v3.5.5); godot-vrm (V-Sekai); Babylon.js VRM loader. **Trap:** code license ≠ asset license — a VRM bundled in an MIT/Apache repo carries its own terms (e.g. Open-LLM-VTuber is MIT code but bundles Live2D Inc. sample models that are non-commercial only).
- **VRoid Studio (pixiv)** — free desktop creator, anime-styled VRM; pixiv grants full commercial rights to anything you make in it and lets you set the embedded license on export; building a VRoid-style generator app needs a pixiv license. Sample model Sendagaya Shino is CC0.
- **Meta Avatars SDK** — End-of-Feature; v40.0.1 is the final release (Meta docs, updated 8 Apr 2026). Maintenance choice, not a new build.
- **Union Avatars** — site HTTP 500 (2026-09-19); services offline. Skip.
- **M3-org/CharacterStudio (MIT)** — open web equivalent for generating/customizing owned bodies. Pull-in candidate.
- **gaussian-vrm (naruya/gaussian-vrm)** — MIT code; sample assets research-use-only (explicitly excluded from MIT); six sample avatars on Google Drive under MIT with a public-order/morality restriction; does NOT use SMPL or deep learning; recommends Mixamo for animation files.
- **ZEPETO, Roblox avatars, Apple Memoji/Persona, Snap Bitmoji, Microsoft Mesh avatars, Decentraland, VIVERSE Avatar Creator** — named, not verified in detail.

### 7. Talking heads and lip-sync

**Landscape verdict (index):** "No HeyGen-grade, cleanly-licensed, self-hostable avatar model exists off-the-shelf today" — every open option is NC-licensed, closed/API-only, or permissive-code-but-contaminated (non-commercial InsightFace detector and/or research-only training data). Sources: jutsustudio.com/blog/open-source-lip-sync/ (checked 1 Nov 2026); engagr R&D doc (2026-06-03).

| Item | License | Compute / notes | Verdict |
|---|---|---|---|
| MuseTalk 1.5 (Tencent Music) | **MIT code + weights**; README: "available for any purpose, even commercially" | Real-time 30fps+ on V100; runs on 4 GB laptop GPU in fp16; 256×256 face; no InsightFace (DWPose + S3FD); training code (Apr 2025) | **Best cleanly-shippable lip-sync — pull-in.** Caveat: HF tag creativeml-openrail-m vs prose "commercial OK" — reconcile in legal review |
| LatentSync 1.5/1.6 (ByteDance) | Apache 2.0 code; OpenRAIL++ weights (commercial-OK, behavioral terms) | 8 GB VRAM (1.5) / 18 GB (1.6); 512×512 in 1.6; CUDA-only; diffusion = minutes/clip, not real-time | Pull-in for offline dubbing; **requires InsightFace (NC) for alignment — swap detector or license it** |
| SadTalker (CVPR 2023) | Apache 2.0 | Single image + audio → talking head via 3D motion coefficients; M1 Mac OK | Pull-in with care: bundled Deep3DFaceRecon/BFM is non-commercial |
| LivePortrait (Kuaishou) | MIT code + weights | Driving video (not audio); 19,481 stars; Apple Silicon OK | Pull-in with care: depends on InsightFace buffalo_l (NC) — swap to MediaPipe |
| InfiniteTalk | Apache 2.0 (built on Wan 2.1) | Unlimited-length audio-driven talking video | Pull-in candidate |
| Wan2.2-S2V-14B | Apache 2.0 | 720p, big GPU | Pull-in candidate |
| ditto-talkinghead | Apache 2.0 | Real-time streaming; ONNX + TensorRT | Pull-in candidate |
| Wav2Lip | Research-only; README prohibits commercial use; LRS2 weights NC | — | Teardown only |
| Sonic (Tencent + ZJU) | CC-BY-NC-SA 4.0 | Uses YOLOFace v5m, not InsightFace — NC license is its only blocker | Teardown only |
| FLOAT | CC-NC | — | Teardown only |
| Duix.Heygem | Free only under 1,000 MAU | — | Gated |
| HunyuanVideo-Avatar | License void in EU/UK/South Korea | — | Known trap |
| Hallo/Hallo2/Hallo3, EchoMimic/V2, V-Express, AniPortrait, FantasyTalking, EMO (no weights), OmniHuman-1 (no weights), JoyVASA (InsightFace), MuseV | Mostly unverified | — | Verify each |
| CodeFormer | NTU non-commercial | — | Teardown only |

**3D speech-driven face animation (drives a mesh, not pixels — the right layer for Forge3D):** FaceFormer (CVPR 2022, HKU, transformer; license unverified; https://china.meta-guide.com/resources/china-open-source-digital-human-projects); CodeTalker (CVPR 2023, CUHK + Tencent AI Lab, discrete motion prior/VQ-VAE; license unverified; good bilabial /b/ closures; https://arxiv.org/pdf/2301.02379); FaceDiffuser; UniTalker (ECCV 2024); FaceTalk (CVPR 2024); EmoVOCA (WACV 2025, github.com/miccunifi/EmoVOCA); StreamingTalker (AAAI 2026 Oral, arXiv 2511.14223); LSF-Animation (SIGGRAPH Asia 2025, code to be released); SAiD + BlendVOCA; DiffPoseTalk; 3DFacePolicy; MeshTalk (closed); JALI (phoneme-based, 2016). Licenses mostly unverified — treat as teardown until checked. Audio2Face-3D SDK (NVIDIA, MIT) is already covered and remains the cleanest 3D option (drives jaw, tongue, eyes, skin deformation, emotion; real-time capable).

**Lip-sync SDKs (lightweight, engine-side — the pragmatic layer):**

| Item | License | Notes | Verdict |
|---|---|---|---|
| uLipSync (hecomi/uLipSync) | **MIT** (verified via GitHub API data) | MFCC-based real-time lip-sync for Unity (Job System + Burst); first-class VRM 0.x/1.0 blendshape support; v3.1.4 | **Pull-in** |
| wlipsync (mrxz) | **MIT**, v1.3.1 | WASM/WebAudio port of uLipSync | **Pull-in (web)**. https://www.jsdelivr.com/package/npm/wlipsync |
| pylipsync | **MIT** | Python port of uLipSync | **Pull-in**. https://pypi.org/project/pylipsync/0.2.1/ |
| OpenFaceFX (MIT, v0.1.0, 2026) | **MIT** | Clean-room FaceFX replacement: voice + transcript → animation curves; Oculus/Meta 15-viseme set; JSON/CSV today; Unity/OVRLipSync exporters + ARKit-52/MetaHuman remaps on roadmap | **Pull-in candidate**. https://github.com/openfacefx/openfacefx/blob/HEAD/docs/COMPATIBILITY.md |
| Rhubarb Lip Sync | **Not verified** (commonly cited as BSD — do not assert) | Audio → viseme JSON (6–9 Preston-Blair mouth shapes); PocketSphinx or phonetic recognizer | Verify license |
| OVRLipSync (Meta) | Free runtime; terms not verified in detail | 15-viseme set (`sil PP FF TH DD kk CH SS nn RR aa E I O U`) | Verify terms |
| SALSA LipSync (Unity asset, v2.5.6) | Commercial | Real-time mic/TTS, Timeline integration | Paid benchmark |
| Speech Graphics, Faceware, AccuFACE/AccuLips | Closed | — | Teardown only |

### 8. Real-time avatars (NeRF / 3DGS)

| Item | License | Compute / notes | Verdict |
|---|---|---|---|
| LHM (aigc3d/LHM, ICCV 2025, arXiv 2503.10625) — single image → animatable 3DGS human in seconds | Code Apache-2.0; **weights conflicted:** Apache-2.0 (one audit) vs CC BY-NC (Splattie) vs no stated terms | ~24 GB VRAM (500M w/ motion) / ~32 GB (1B), 14 GB with memory-saving script (fp16); inference 1.41s (MINI)–6.57s (1B); mesh export only with HF models; inference-only repo | **Resolve weights license before any use;** output is SMPL-X-rigged (itself NC) |
| LHM++ | Core code Apache-2.0; EG3D code NVIDIA Source Code License (NC); **weights CC BY-NC 4.0** | — | Do not pull in weights |
| LAM (aigc3d/LAM, SIGGRAPH 2025) — single image → FLAME-rigged 3DGS head | **Apache 2.0** | Feed-forward | **Pull-in candidate** |
| GaussianAvatars (CVPR 2024, Toyota) | **CC-BY-NC-SA-4.0**; commercial use strictly prohibited without express license | — | Teardown only |
| GaussianAvatar, Animatable Gaussians, GART, SplattingAvatar, HUGS, HumanGaussian, GauHuman, 3DGS-Avatar, GaussianHead, RGBAvatar (CVPR 2025, open code), ExAvatar, FlashAvatar, INSTA, NeRFace, ER-NeRF, RAD-NeRF, TalkingGaussian, GaussianTalker, HeadStudio | Mostly unverified | Splattie's landscape (~115 methods, June 2026): the 2025–26 wave (FlexAvatar, Avat3r, UIKA, IDOL) is uniformly no-code-yet or non-commercial; LAM/LHM are the only commercially-clean single-image feed-forward splat generators | Verify each |
| PF-LHM (arXiv 2506.13766) — pose-free multi-image | Unverified | — | Verify |

**Base-license contaminant:** the original 3D Gaussian Splatting code (graphdeco-inria/gaussian-splatting) carries the Inria/MPII research license — commercial use needs consent. This contaminates many downstream 3DGS projects; audit the rasterizer license in any 3DGS pull-in.

### 9. VTuber technology

| Item | License / price | Notes | Verdict |
|---|---|---|---|
| Live2D Cubism | FREE tier (1 texture ≤2048px, 100 ArtMeshes, 30 params, 50 deformers; commercial only under ¥10M/yr sales); PRO indie ¥14,280–15,708/yr (~$105), business ¥72,600/yr (~$484); SDK free for indie under threshold; sample models non-commercial | Industry-standard 2D rigging; Cubism 5 | Closed; teardown |
| VTube Studio | Free; Remove Watermark DLC $14.99; VNet $19.99; v1.35.10 (July 2026) | Live2D only | Closed |
| VSeeFace | Free incl. commercial use; Windows-only; VRM 0.0 only (not 1.0); feature releases stopped 2023 | OpenSeeFace tracking | Free tool, not a pull-in |
| Warudo | Free on Steam (personal); Pro for companies; v0.15.0 (June 2026); Windows-only | MediaPipe face/hand tracking, iPhone tracking, node blueprints | Closed |
| Inochi2D | **BSD-2-Clause** | Open 2D puppet framework (Creator + Session); own INP format; Windows/Linux; updated Jul 2026 | **Pull-in candidate (2D)** |
| Kalidoface 3D | Free, open-source, browser-based | MediaPipe face tracking + TensorFlow.js pose; VRM; no install | Pull-in candidate |
| VPupPr | Free, open-source | 3D VTuber app, VRM, Windows/Linux | Pull-in candidate |
| Iki (zeikar/iki) | **MIT** | 2D rig puppet engine for the web, plain-JSON `.iki` format, agent-buildable via MCP; early stage | Pull-in candidate |
| AITuber OnAir (shinshin86/aituber-onair) | **MIT** | TypeScript toolkit for AI VTubers (VRM/Live2D/PNG/Inochi2D) | Pull-in candidate |
| AITuberKit | Free personal non-commercial; commercial needs separate license | — | Gated |
| Animaze (Holotech) | Free on Steam; paid tier unlocks avatar import + 1080p export | FaceRig successor | Closed |
| VMagicMirror, Luppet, 3tene, PrprLive, SnekStudio | Unverified | — | Verify |

### 10. Motion capture and animation retargeting

**Video mocap (open):** GVHMR (zju3dv/GVHMR, SIGGRAPH Asia 2024) — world-grounded motion from video, outputs SMPL-X; educational/research/nonprofit only; ~3.5–4s for a 5s clip on RTX 4090; needs registered SMPL-X. WHAM — code MIT, weights depend on SMPL + AMASS (the blocker). 4DHumans/HMR2.0, TRAM, TRACE, SLAHMR, CLIFF, PARE, PyMAF-X, OSX, SMPLer-X, Multi-HMR, CameraHMR, TokenHMR, NLF, AiOS, MotionBERT, HybrIK, ROMP, VIBE, FrankMocap, METRO, Graphormer — code released, licenses mostly unverified, all SMPL-dependent. 2026 wave: PromptHMR, ExMR (arXiv 2610.26213), FootMR (3DV 2026), FlowHMR, MAMMA, PEAR; toyxyz_RGBMocap (MIT code, third-party NC weights, FBX/VMD export, Mixamo/VRM/PMX retarget); prompt2rig (Apache-2.0 code; HQ path GVHMR/SMPL-X/WiLoR/MANO/YOLO is research/NC/AGPL — https://github.com/blendi-remade/prompt2rig). WiLoR: CC-BY-NC-ND. Kimodo MotionCorrection (NVIDIA, 2026): Apache-2.0.

**Clean pose/hand estimation (pull-in):** MediaPipe Pose Landmarker — Apache-2.0 at all three layers (repo, package, `.task` model files); 33 landmarks with 3D world coordinates; Lite ~5.5 MB / Full ~9.0 MB / Heavy ~29.2 MB; MediaPipe 1.2.2 released 3 Nov 2026. MMPose/RTMPose (OpenMMLab) — Apache 2.0; RTMPose-m 75.8 COCO AP at ~11 ms/person on i7-11700 CPU; RTMW 133 whole-body keypoints. MoveNet — Apache 2.0. ViTPose/ViTPose++ — Apache 2.0 code (DWPose weights unverified). Sapiens (Meta FAIR) — weights CC-BY-NC-4.0 (NC). OpenPose (CMU) — non-commercial research only, effectively abandoned (~2022). Ultralytics YOLO — AGPL-3.0.

**Commercial mocap services:** Rokoko Vision — free 30s/mo, Basic $10/mo annual (600s/mo), Pro $50/mo annual (15,000s/mo), commercial use per plan; Vision 3.0 (16 July 2026) shipped without finger tracking. Plask — free 15s/day; Standard $18/mo annual; Pro $50/mo annual; multi-person (up to 5); changelog stopped Oct 2024. DeepMotion Animate 3D — free 60s/mo non-commercial; paid ~$9–15/mo. Cascadeur — free non-commercial (.casc only); Indie $8/mo annual ($96/yr) adds FBX/DAE; Pro $33/mo annual ($396/yr) adds retargeting + scene linking. Kinetix (credits), QuickMagic (from $9.90/mo), Move AI / Move One, Wonder Studio (Autodesk, closed).

**MetaHuman Animator Markerless Motion Capture plugin (UE 5.8, June 2026)** — free, including commercial use under the standard Unreal license (under $1M/yr); experimental; Windows-only; single/dual camera, static camera, one person; local processing; full body + hands/fingers + face from ordinary video; built on Meshcapade tech re-architected as a diffusion transformer (PromptHMR); 9% more accurate body pose, 29% smoother motion, 34% less foot sliding vs MoCapade (per Meshcapade's Pablo Ruiz-Ponce); output lands on a MetaHuman skeleton inside Unreal (EULA-bound); independent validation: 9.5 min processing for 24s 4K video. Source (index): cgchannel.com 2026-06 article; dev.epicgames.com docs "MetaHuman Animation from Mono Video Capture."

**Retargeting/rigging:** Mixamo (Adobe) — free with Adobe ID; auto-rigger + animation library; characters/animations royalty-free for personal, commercial and non-profit projects (games named by Adobe); **may NOT redistribute/resell the raw files**; bipedal humanoids only; not available to Enterprise/Federated IDs or China-country-code accounts; in maintenance mode. Skeleton LODs: Standard 65 bones (every finger jointed), 3-Chain 49, 2-Chain 41, No Fingers 25; no jaw bone. Auto-Rig Pro — $50 Full / $25 Lite / $12.50 Quick Rig; 65,000–68,700+ sales; Blender 2.93–5.2; GPL code; Smart one-click biped, Remap retargeting, facial rig, Unity/Unreal/Godot export. Rigify — free, bundled with Blender, GPL. Mixamo Rig (community) — free, GPL-3.0, Blender 4.2+. Cinevva Rig — $29 one-time, 260 CC0 clips. Blender Retarget extension — free, needs Blender 5.0+. UE5 IK Retargeter / Control Rig / Motion Matching — free with Unreal. AccuRIG (Reallusion) — free desktop auto-rigger with a strong reputation for hand/finger rigging; no license page found; forum staff say a 100% own creation can be sold after rigging in AccuRIG. RigMaster (Cosindra) — browser rigger to the UE5 Manny skeleton natively; 15 credits a rig; free to start; hands picker (5/4/3 fingers or Mitten). vid2anim — open-source video→animation workstation; 5-digit finger articulation; auto-detects Mixamo/VRM/Rigify/UE/Daz/CC rigs; built-in auto-rigger; Blender add-on (license unverified — https://pypi.org/project/vid2anim/).

**Text-to-motion:** MoMask (CVPR 2024, EricGuo5513/momask-codes) remains the reference open model; MotionGPT (NeurIPS 2023); MotionGPT3 (active successor); BiMoGen (NeurIPS 2026, code + weights released 2026-10-20, outputs HumanML3D (120, 263) at 20 FPS); MoMADiff (ACM MM 2025, keyframe-guided); MDM, MotionDiffuse, T2M-GPT, FineMoGen, InterGen, HumanTOMATO, PriorMDM, FlowMDM, MotionLCM, MotionMamba, MMM, ReMoMask (licenses unverified). **Gotcha:** all output SMPL-space motion; retargeting onto the character's own rig is the real work. Training datasets HumanML3D/AMASS/Human3.6M/3DPW/EMDB/BEDLAM/Fit3D are non-commercial.

### 11. Hands and fingers (Mars follow-up)

#### Why generated models' fingers never move

The root cause is in the mesh, not the rig: **"a rig can only bend fingers the mesh separates, so fused fingers move as one block whatever rigged them"** (Cosindra, Nov 2026 — https://cosindra.ai/guides/rig-character-ue5). Text/image-to-3D generators typically output mitten-like fused hands; no auto-rigger can fix that after the fact. The fix is upstream (generate with separated fingers, or run a mesh-separation/cleanup stage that splits fingers before rigging) plus a rig that always includes full finger chains.

#### What professional hand articulation consists of

- **Bones:** wrist + per-finger chains (proximal/intermediate/distal phalanges for the four fingers; metacarpal + two phalanges for the thumb) = 15 finger joints per hand in MANO terms, plus palm/carpal structure. Mixamo's Standard Skeleton (65 bones) joints every finger; its 3-Chain (49) and 2-Chain (41) LODs couple fingers; No Fingers (25) moves the hand as one piece.
- **Poses:** per-finger curl + thumb opposition + spread; grasping additionally needs contact/collision, not just rotation.
- **Platform requirements:** VRChat's official rig docs (July 2026) require head/hands/feet + pelvis/spine/chest/neck/shoulders mapped, with strict hierarchy order — and thumb, index and middle finger bones mapped for full IK, without which "your avatar will not be able to crouch, and its feet will not automatically step." VRChat finger tracking (Quest/Pico/Index; SteamVR Skeletal Input 2.0) retargets rotations only, not joint positions, to avoid distorting hands of arbitrary proportions, and computes pinch from thumbtip-to-fingertip distance. Sources (index): https://figmee.me/en/blog/ai-3d-model-vrm-vrchat-guide and https://wiki.vrchat.com/index.php?title=Finger_Tracking&diff=cur&oldid=22123 and https://creators.vrchat.com/platforms/pc/steamvr-drivers/

#### Open tools that give a generated character working fingers by default

| Item | License | What it gives | Verdict |
|---|---|---|---|
| MediaPipe Hand Landmarker (Google) | **Apache 2.0** (commercial OK) | 21 3D landmarks per hand (wrist, knuckles, fingertips) + handedness; on-device (LiteRT); 20–30 FPS GPU / ~10 FPS CPU in web examples | **Pull-in — the commercial-safe finger tracker** |
| NVIDIA SOMA-X hand | **Apache-2.0** | Parametric hand mesh, ~2 mm from the MANO mesh (via mano2soma-x regression) | **Pull-in — the MANO replacement.** Caveat: the mano2soma-x regressor was trained on research-only data — treat the regressor as a research asset; the SOMA-X hand data itself is Apache-2.0. https://pypi.org/project/fasthamer/0.8.1/ |
| Mixamo auto-rigger (Standard Skeleton 65) | Free; outputs royalty-free for own projects; no redistribution of raw files | Full finger chains when the mesh has separated fingers | Use as a service/stage, not a pull-in |
| Rigify / Auto-Rig Pro / AccuRIG / MPFB rigs | GPL (Rigify, ARP) / free (AccuRIG, terms unverified) / GPL (MPFB) | Full hand rigs incl. finger bones; AccuRIG has a strong hand reputation | Pull-in (GPL tools) / use AccuRIG as a stage |
| vid2anim | Unverified | 5-digit articulation from video; auto-detects Mixamo/VRM/Rigify/UE/Daz/CC rigs; built-in auto-rigger | Verify license |
| MANO (MPI) | **Non-commercial research only**; registration required; no redistribution; commercial via ps-license@tue.mpg.de | 778-vertex parametric hand, 15 joints/hand — the research standard | **Teardown only.** Contaminates datasets too: Open-AoE-2000h's commercial license does not cover its MANO-derived hand files. https://www.blomegalab.com/blog/open-aoe-hand-poses-mano-non-commercial-license |
| HaMeR / fasthamer | HaMeR checkpoint MIT but MANO-derived (research asset); fasthamer code MIT; macOS Apple Silicon only; ~30 FPS on ANE | Full 3D hand mesh recovery from an image | Research/teardown; fasthamer's SOMA-X default is the clean part |
| WiLoR | **CC-BY-NC-ND** | Palm + all 15 finger joints per hand from video | Teardown only; MediaPipe is the commercial fallback (rougher depth) |
| OpenPose (CMU) | Non-commercial research | 135 keypoints incl. hands, multi-person | Teardown only |
| GrabNet / diverse-and-stable-grasp (grasp synthesis) | MIT code, **MANO-dependent** | Realistic hand grasps for 3D objects | Teardown; ship pose presets + IK-driven grasp as the fallback |

**Default-output rule for fingers:** every generated character must ship with (a) separated finger geometry, (b) a full 15-joint-per-hand finger chain, (c) a rest pose with natural curl, (d) a small pose library (fist, point, open, pinch, grasp) — unless the user opts fingers out.

### 12. Daz 3D / Genesis — evaluation as a reference point (Mars follow-up)

#### What it does well

Free Daz Studio; the Genesis platform (Genesis 9 = unified base figure supporting masculine and feminine shapes) with a deep morph + content library (tens of thousands of figures, outfits, hairstyles, environments); morph-driven figure editing + a pose-library workflow for fast character iteration; bridges that move characters to Blender, Unreal, Unity and Maya "textured, rigged, and ready to render"; Iray rendering (GPU-heavy, NVIDIA-centric). Pricing: Daz Studio free; Daz+ $69/yr or $8.99/mo; Daz Premier $18.98/mo or $199/yr; Genesis 9 Starter Essentials bundles typically $29.95–$79.95. Sources (index): https://magiclight.ai/academy/best-3d-character-creator/ and https://rankite.com/blog/best-character-creation-software and https://www.guideflow.com/blog/character-creation-software

#### License limits — the hard wall

- **Standard EULA:** you may copy, distribute and/or sell your animations and renderings derived from the 3-D model; you shall **not** give, sell, rent, lease, sublicense, or otherwise transfer the 3-D Model(s) without prior written consent; models are non-transferable, for the Licensed User only; **no reverse engineering, de-compiling, disassembly, or derivative works from the 3-D Model(s)**. "You are allowed to use the models, you do not own them. Renders of them are yours." Source (index): https://www.daz3d.com/forums/discussion/9552/do-i-own-what-i-create-in-daz
- **Exclusive use:** "The Content is for User's exclusive use and no other individual or entity. Each individual must obtain his or her own license." You can modify for your own use, not for anyone else's; own morphs/poses must be stripped of anything belonging to the original package. Source (index): https://www.daz3d.com/forums/discussion/301396/daz-license
- **Games:** content cannot be used in video games (free or paid) without a special **Interactive License** where available — because the geometry/mesh/textures ship with the game, which is redistribution. If an asset has no interactive license available, it cannot be used for 3D games. Exception: a game-engine build that will not be distributed. Games using only 2D stills or pre-rendered cutscenes are fine. Sources (index): https://www.daz3d.com/forums/discussion/11197/using-daz-artwork-for-book-covers and https://www.daz3d.com/forums/discussion/486656/licensing-needed-for-this
- **3D derivatives:** 3D items derived from Daz content (e.g. 3D prints) are personal use only; you cannot sell 3D models of Daz content; nothing you sell may allow any part of the content to be separately exported/extracted/de-compiled into redistributable form. Source (index): https://www.daz3d.com/forums/discussion/comment/1786896/

**Consequence for Forge3D:** nothing from Genesis can be pulled into, redistributed with, or derived into a shipped product or tool. Daz is a reference/teardown target only (and a render-output source for Mars's own 2D work). Even training on Genesis-derived geometry would be a derivative-work risk under the EULA.

#### What beats it

- **Photoreal real-time humans:** MetaHuman (free under $1M, UE EULA; usable in any engine since UE 5.6).
- **Game-ready hand-authored characters with clothing/morphs/animation export:** Character Creator 5 ($299 one-time).
- **Open stack:** MPFB + GNM + Anny/MHR + SkinTokens — clean licenses, no per-asset interactive licenses, full redistribution rights on outputs.
- **Daz's weaknesses vs these:** fixed Genesis base topology limits fully custom bodies; a distinctive instantly-recognizable "Daz look"; per-asset licensing friction; Iray GPU/NVIDIA lock-in; a content-store business model (budget for packs, not software).

### 13. Benchmarks — what makes top-level models top-level (Mars follow-up)

#### Top games (2026 consensus)

| Game | Engine | What sets the bar |
|---|---|---|
| Senua's Saga: Hellblade II (Ninja Theory, 2024) | UE5 | The most photorealistic characters in any game to date; MetaHuman-grade facial performance capture from Melina Juergens with micro-expressions; photogrammetry-scanned Icelandic landscapes; seamless cutscene↔gameplay transitions with no quality dip; deliberate letterbox + film grain |
| Death Stranding 2: On the Beach (Kojima, 2025) | Decima | "In a league of its own"; high-fidelity character models from state-of-the-art photogrammetry scanning of actors; face and fabric close-ups; Decima co-developed with Guerrilla |
| Horizon Forbidden West (Guerrilla) | Decima | Every NPC as detailed as Aloy — no other open-world game does this at that scale. Noted weak point: hair |
| The Last of Us Part I/II (Naughty Dog) | Proprietary | Faces and eyes that hold up in motion, not only in cutscenes |
| Alan Wake 2 (Remedy) | Northlight | Most advanced rendering; superb models |
| Cyberpunk 2077 (path tracing) | REDengine | Most impressive open world |
| Red Dead Redemption 2 (Rockstar) | RAGE | Characters change over time — hair/facial hair growth, weight gain/loss |
| Resident Evil Requiem (Capcom) | RE Engine | Leon/Grace faces in cutscenes extremely detailed |
| GTA VI (trailers) | RAGE | Crowd and wet-street fidelity |

Sources (index): https://stepico.com/blog/what-game-has-the-best-graphics/ and https://news-nest.com/2026/07/30/the-most-realistic-graphics-games-you-can-play-right-now-in-2026/ and https://www.presscattostart.com/2026/03/most-realistic-games-of-2026-graphics.html and https://gamerant.com/most-gorgeous-new-games-that-feel-next-gen/ and http://mail.neogaf.com/threads/what-games-have-the-most-detailed-in-game-character-models.1692797/page-2

**Realism formula (index):** photorealism is a stack, not a slider — material accuracy (skin, metal, fabric), lighting response (bounce, shadows, specular), animation fidelity (weight, faces, hands), world consistency (LOD, weather, density).

#### Top digital-human system: MetaHuman, piece by piece

- **Face:** ~700–800 facial joints (surface joints auto-placed; volume joints: Skull, Jaw, Nose, MouthUpper/Lower, TeethUpper/Lower, Tongue1–4, LowerLipRotation, Chin); **52 ARKit blendshape channels mapped 1:1** as semantic inputs (iPhone TrueDepth, 30,000 IR dots, 60 FPS via Live Link, no translation layer); MHFDS naming (e.g. `CTRL_L_brow_raiseIn`, `CTRL_C_jaw_open`); Rig Logic runtime converts a few hundred semantic control inputs into joint transforms, LOD0-only per-vertex displacement ("shape animation"), and animated wrinkle-map weights. The `.dna` binary file holds the rig's executable logic (Descriptor/Definition/Behavior/Geometry); **DNA Calibration is Epic's open-source library on GitHub (C++ + Python, v1.3.1 as of late 2024)** — the one open piece of the MetaHuman rig. Sources (index): https://medium.com/@Jamesroha/metahuman-5-6-5-7-pipeline-reference-170d302b078e and https://www.realtime-avatars.com/learn/metahuman
- **Body:** extended UE5 Mannequin skeleton, hierarchy-compatible with Manny/Quinn, **5 spine bones rather than 3**; PostProcess_AnimBP with RBF Pose Drivers pushing dozens of corrective helper bones (`_corr` and `_twist` joints) around traps/clavicles/neck; max 8 bone influences. The face mesh includes neck skin down to the collarbones (driven by the facial rig + neck muscle joints + DNA blendshapes) — a seam every costume must respect.
- **Hair:** separate grooms for hair, eyebrows, eyelashes, fuzz, mustache, beard; LODSync coordinates LODs; strands at high LOD, cards/mesh at lower LODs.
- **Animation:** MetaHuman Control Rigs for face and body; MetaHuman component (UE 5.5+) toggles body correctives, facial animation, procedural control rigs, rigid-body simulation per LOD; neural speech→72 blendshapes for automatic lip sync.
- **Skin/materials:** MetaHuman shader pipeline; texture resolutions up to 8K on scan-based characters.

#### Top avatar systems, piece by piece

- **VRChat avatars:** Unity Mecanim humanoid (head/hands/feet + pelvis/spine/chest/neck/shoulders mapped); finger bones (thumb/index/middle) required for full IK; Unified Expressions face tracking (SDK 3.10.6); VRM import path; finger tracking via SteamVR skeletal input.
- **VRM/VRoid:** anime-styled, parametric body/face/wardrobe in one workflow; embedded per-model license flags; MToon shading; spring-bone hair/cloth physics.
- **Meta Avatars:** End-of-Feature (v40.0.1 final) — maintenance only.
- **Ready Player Me:** dead (31 Jan 2026) — do not benchmark against it as a live system.

#### The benchmark bar, distilled

A top-level character in November 2026 has: a scanned or statistically-grounded body and face; a face rig with ~50+ expression channels (ARKit-52 is the interoperability baseline) plus jaw/teeth/tongue; eyes that blink and track; fully jointed fingers; hair as a separate simulated groom with card fallbacks; corrective deformation (RBF/pose-space drivers); PBR skin with 4K–8K maps and wrinkle blending; and LODs that degrade gracefully. The common thread across Hellblade II, Death Stranding 2 and MetaHuman is **performance capture driving a rig with real anatomy underneath** — not a static mesh.

### 14. Pipeline fit with existing stack

**Combined state-of-the-art pipeline (open, shippable):**

1. **Generate** — TRELLIS.2 / Pixal3D / TripoSG (already covered) produce the base character mesh from text/image. Add a **mesh-conditioning stage**: separate fused fingers, separate hair from the body mesh, enforce a T/A-pose and clean topology.
2. **Parametric body** — Anny / MHR (Apache 2.0, re-verify Anny) for body parameters; MPFB as the Blender-side generator and reference implementation (headless Blender automation; GPL code stays out of the shipped product).
3. **Head/face** — GNM (Apache 2.0) replaces/augments FLAME 2023 Open: identity + expression + pose in one space, with eyes/teeth/tongue geometry. Graft the GNM head onto the body at the neck (mind the MetaHuman lesson: neck skin belongs to the face side).
4. **Hair (separate groom)** — fit/generate strands rooted to the scalp (HairStep/UniHair-class reconstruction or a groom library), author in Blender curves or GroomLab, export Alembic grooms (UE Groom) + auto-generated cards (Strands2Cards-class) for game LODs. Never ship hair fused to the body.
5. **Rig** — SkinTokens/TokenRig (MIT, already covered) for auto-rig; verify hand coverage and add full 15-joint finger chains + jaw + eye bones if absent. Face rig from the GNM expression basis (ARKit-52 targets). Correctives (RBF/pose-space drivers) for shoulders/neck/elbows/knees.
6. **Clothing** — GarmentCode programs (verify license) / ChatGarment / GarmentDiffusion for generated garments; Seamly2D for pattern drafting; Blender cloth / Chaos Cloth for simulation. Garments as separate simulated meshes, not painted onto the body.
7. **Skin/materials** — Poly Haven / ambientCG (CC0) PBR sets; procedural skin (MPFB-style); 4K–8K maps with wrinkle blending driven by expression weights.
8. **Animation** — MediaPipe Pose/Hands (Apache 2.0) for video mocap; MoMask/MotionGPT3-class text-to-motion retargeted from SMPL space onto the character rig; Mixamo animation library (royalty-free for own projects, no redistribution) as the starter clip library; MetaHuman Animator Markerless (UE 5.8) as the Unreal-side reference.
9. **Talking** — Audio2Face-3D SDK (MIT, already covered) drives jaw/tongue/eyes/emotion on the GNM head; MuseTalk (MIT) for 2D video lip-sync; uLipSync (MIT) / OpenFaceFX (MIT) for engine-side real-time lip-sync; MakeHuman CC0 viseme targets as the blendshape seed.
10. **Export** — VRM 1.0 (avatars/VTuber), glTF/FBX (engines), Alembic/USD (grooms), with per-asset license metadata embedded (the VRM lesson).

**How GNM + MPFB + Anny/MHR + SkinTokens combine:** MPFB (or Anny/MHR parameters) defines the body; GNM defines the head, including the mouth interior that makes talking believable; SkinTokens rigs the combined mesh with a game-standard skeleton; the face rig is the one piece none of them ships — build it from GNM's expression basis + ARKit-52 targets + the CC0 MakeHuman visemes. The missing pieces in the open stack are (a) a facial rig generator, (b) a clean strand-hair generator (PERM is gated, DiffLocks is NC), (c) a clean garment generator (licenses unverified), and (d) grasp synthesis (MANO-gated).

**Product principle — fully articulated by default.** Every generated character ships with blink, moving mouth, and moving fingers unless the user opts a feature out. The default-output spec: separated fingers + full finger chains + natural-curl rest pose + pose library; eyeballs + eyelids with a blink cycle; jaw + mouth with visemes (ARKit-52 or Oculus 15-viseme set); a separate hair groom; a body rig with IK/FK + correctives; and a one-frame "alive" test (blink + breath + finger flex) that must pass before export. Opt-outs are per-feature flags, never the default.

### 15. Ranked pull-in list (open)

| Rank | Item | License | Why |
|---|---|---|---|
| 1 | **Google GNM** (head) | Apache 2.0 (**verified live**) | Best open head model; eyes/teeth/tongue in one space; beats FLAME |
| 2 | **MPFB** (body generator, Blender stage) | GPL-3.0+ code (**verified live**), CC0 core assets | One-click complete rigged human; outputs clean; reference implementation |
| 3 | **MediaPipe** (Pose / Hand Landmarker / Face) | Apache 2.0 | Commercial-safe perception for mocap + hands + face; tiny models |
| 4 | **MuseTalk 1.5** (lip-sync video) | MIT | Best cleanly-shippable lip-sync; 4 GB GPU; real-time |
| 5 | **uLipSync + wlipsync + pylipsync** (engine lip-sync) | MIT | Real-time MFCC lip-sync for Unity/web/Python; VRM-native |
| 6 | **OpenFaceFX** (lip-sync curves) | MIT | Clean-room FaceFX replacement; 15-viseme standard; JSON output |
| 7 | **GroomLab** (grooming) | Apache-2.0 | Only open professional groom system (Maya/Blender/standalone) |
| 8 | **Blender hair curves + cloth** (grooming + sim) | GPL (in Blender) | Full grooming + simulation; Alembic/USD export |
| 9 | **Poly Haven + ambientCG** (materials) | CC0 | Shippable PBR/HDRI library, no strings |
| 10 | **NVIDIA SOMA-X hand** (parametric hand) | Apache-2.0 | The MANO replacement for hands |
| 11 | **LAM** (single-image 3DGS head) | Apache 2.0 | Clean feed-forward splat head |
| 12 | **Seamly2D** (pattern drafting) | GPLv3+ | Free parametric patterns; users own outputs |
| 13 | **Ara 3D Gen** (browser character generator) | Open (CC0 MakeHuman data) | Working open character generator with Mixamo rigs + 216 animations |
| 14 | **MMPose/RTMPose** (pose estimation) | Apache 2.0 | Fast whole-body keypoints incl. 133-point RTMW |
| 15 | **Inochi2D / Kalidoface / VPupPr / Iki / AITuber OnAir** (VTuber) | BSD-2-Clause / open / MIT | Open VTuber stack |
| 16 | **HairStep** (single-view hair) | Appears MIT (verify) | Strand model from one image |
| 17 | **Digital Salon** (AI + physics grooming) | API says MIT (verify) | Interactive grooming + real-time strand sim |
| 18 | **InfiniteTalk / Wan2.2-S2V / ditto-talkinghead** | Apache 2.0 | Long-form / 720p / real-time talking video |
| 19 | **M3-org/CharacterStudio** | MIT | Open web character customizer |
| 20 | **ChatGarment / GarmentCode / GarmentDiffusion / Garment3DGen** | **Verify each** | Garment generation — high value, licenses unconfirmed |
| 21 | **MoMask / MotionGPT3 / BiMoGen** (text-to-motion) | Verify each | Motion generation; retargeting is the work |
| 22 | **FaceVerse code** | BSD-2-Clause (data NC) | Face model code; data blocked |

### 16. Ranked teardown list (closed)

| Rank | Item | What to learn from it |
|---|---|---|
| 1 | **MetaHuman (Epic)** | The full bar: ~700–800 facial joints, ARKit-52, Rig Logic, DNA format (DNA Calibration is open source), RBF correctives, strand grooms with card LODs, Markerless Mocap (UE 5.8) |
| 2 | **Hellblade II / Death Stranding 2** | Photogrammetry + performance capture + material/lighting/animation stacks; seamless cutscene↔gameplay quality |
| 3 | **DiffLocks** | Single-image 100K-strand generation incl. afro/coily hair — the hair-generation bar (NC license) |
| 4 | **Strands2Cards** | Automatic strands→cards conversion (paper only — reimplement) |
| 5 | **PERM reconstruction pipeline** | Single-view hair reconstruction (Adobe-gated; parametric model is open) |
| 6 | **Marvelous Designer / CLO** | Garment authoring + simulation UX |
| 7 | **Character Creator 5** | Game-ready character authoring + export pipelines ($299) |
| 8 | **Daz/Genesis** | Morph-driven character iteration + pose libraries (EULA forbids any 3D reuse) |
| 9 | **XGen / Ornatrix / Yeti / Houdini groom** | Professional grooming tools and node graphs |
| 10 | **GaussianAvatars / LHM++ weights** | 3DGS avatar quality (NC weights) |
| 11 | **GVHMR / WHAM / SMPL-X mocap** | World-grounded video mocap quality (NC) |
| 12 | **MANO / HaMeR / WiLoR** | Hand pose estimation + grasp synthesis (NC) |
| 13 | **HeyGen / Synthesia / D-ID** | Avatar-video product/UX bar (SaaS, closed) |
| 14 | **Live2D Cubism** | 2D rigging standard |
| 15 | **GarmageNet** | Unified garment pattern + 3D init (license conflicted) |
| 16 | **Sonic / Hallo3 / EchoMimic / OmniHuman-1** | Talking-head quality bar (NC or no weights) |

### 17. Gotchas

- **MPI / Max Planck PS:License family** (SMPL, SMPL-X, STAR, SUPR, DECA, EMOCA, VOCA, MANO, DiffLocks, MOYO): non-commercial research/education/artistic only; commercial licensing via Max Planck Innovation (smpl@max-planck-innovation.de), Meshcapade sales (DiffLocks), or ps-license@tue.mpg.de (MANO). Licenses also prohibit training methods for commercial/military/surveillance/pornographic/defamatory use.
- **"Code is Apache/MIT but weights are NC"** is the recurring pattern: LHM (conflicted), LHM++ (CC BY-NC weights), GaussianAvatars (CC-BY-NC-SA), Sapiens (CC-BY-NC), GarmageNet (CC BY-NC-ND despite "open-sourced" claim), PERM (single-view pipeline Adobe-gated), HaMeR (MIT checkpoint, MANO-derived weights).
- **InsightFace (NC)** contaminates LatentSync, LivePortrait, JoyVASA — swap to MediaPipe detectors. **Basel Face Model (NC)** contaminates SadTalker/Deep3DFaceRecon. **CodeFormer** is NTU non-commercial. **LRS2 weights** are non-commercial.
- **VRM: code license ≠ asset license** — per-model embedded license flags govern. **Live2D sample models** are non-commercial even though the SDK is free for indie.
- **MPFB/MakeHuman: code GPL/AGPL, core assets CC0** — outputs are clean; do not embed GPL code in a closed product. **MB-Lab is the trap version**: code GPL v3, data AGPL v3, generated models default to AGPL v3 (only 2D renders exempt).
- **Daz/Genesis:** standard license is 2D renders only; any 3D distribution needs per-asset Interactive Licenses; no derivatives of the 3-D models.
- **Hunyuan3D-2.1** excludes EU/UK/South Korea (known trap). **HunyuanVideo-Avatar** license void in EU/UK/South Korea.
- **Ready Player Me shutdown** (31 Jan 2026) and **Meta Avatars SDK EOF** (v40.0.1 final) are the two big 2026 platform deaths; **Meshcapade→Epic** (Feb–Apr 2026) is the big 2026 acquisition.
- **Anny flag:** one audit describes Anny as "Apache-2.0, with a non-commercial exception" — re-verify.
- **GNM checksum discrepancy:** two different SHA-256 values for gnm-v3 weights in different mirrors — do not quote a checksum without re-checking.
- **LHM weights conflict:** Apache-2.0 vs CC BY-NC vs no stated terms — resolve on the HF card before any use. **GarmageNet conflict:** CC BY-NC-ND vs MIT file vs NOASSERTION. **VOCA conflict:** MPI page says MIT, repo README says non-commercial. **ChatGarment Apache-2.0:** evidenced only by a repo screenshot — verify on the repo. **MuseTalk OpenRAIL caveat:** HF tag creativeml-openrail-m vs README "commercial OK" — reconcile in legal review.
- **Open-AoE/MANO:** a commercial dataset license does not cover MANO-derived hand files inside it — audit per-file licenses in any dataset.
- **3DGS base license:** graphdeco-inria/gaussian-splatting carries the Inria/MPII research license — commercial use needs consent; audit the rasterizer in any 3DGS pull-in.
- **Ultralytics YOLO:** AGPL-3.0 (copyleft; Enterprise license to bypass). **VRChat SDK:** non-commercial license for internal development. **Texturing.xyz:** no AI training.
- **Fused fingers and fused hair** are mesh problems, not rig problems — fix them at generation/cleanup time or no downstream tool can help.

## Could not verify

- Licenses not resolved from the sources available (check each repo's LICENSE file before pulling in): GarmentCode, NeuralHDHair, MonoHair, CodeTalker, FaceFormer, Garment3DGen, UniTalker, Rhubarb Lip Sync, UniHair, HairGPT, LightSpeed, AMS, Digital Salon (API says MIT), HairStep (fork metadata says MIT), vid2anim, AccuRIG (no license page found), PF-LHM, and most text-to-motion repos (MDM, MotionDiffuse, T2M-GPT, FineMoGen, InterGen, HumanTOMATO, PriorMDM, FlowMDM, MotionLCM, MotionMamba, MMM, ReMoMask).
- LHM weights license conflict (Apache-2.0 vs CC BY-NC vs unstated) — needs a direct read of the Hugging Face card for 3DAIGC/LHM-1B.
- GNM weights checksum — two conflicting SHA-256 values in mirrors.
- Anny license — "Apache-2.0, with a non-commercial exception" (one audit) vs Apache-2.0 (mission statement).
- Whether SkinTokens/TokenRig covers full finger chains and facial rigging (already-covered item; needed for the §14 pipeline spec).
- Meta Codec Avatars, RODIN, Soul Machines, Uneeq, ZivaRT, Faceware, Dynamixyz — named but not verified in detail.
- ZEPETO, Roblox avatars, Apple Persona, Bitmoji, Microsoft Mesh avatars, Decentraland, VIVERSE — named but not verified in detail.
- GroomLab's actual repository (site claims Apache-2.0; repo not opened).
- PantoMimic ("Generating Face and Body Animation from Speech") — leads only (Instagram demos, Aug 2026); repo/license not verified.
- Exact VRAM figures for several talking-head and hair models beyond those quoted; treat quoted VRAM as the best available figure, not a benchmark.

## Sources

Per-source notes with URLs, read dates, and live/index flags are in `notes/`:
- `notes/named-gnm-mpfb.md` — GNM + MPFB (verified live 2026-11-18)
- `notes/parametric-bodies-faces.md`
- `notes/hair.md`
- `notes/garments-skin.md`
- `notes/platforms-avatars.md`
- `notes/talking-lipsync.md`
- `notes/realtime-vtuber.md`
- `notes/mocap-retarget.md`
- `notes/hands-daz-benchmarks.md`
- `notes/license-gotchas.md`

Key primary sources (all read 2026-11-18):
- https://github.com/google/GNM (verified live) — GNM repo, Apache-2.0
- https://arxiv.org/abs/2607.23687 (index) — GNM Head paper
- https://extensions.blender.org/add-ons/mpfb/ (verified live) — MPFB 2.0.18, GPL-3.0-or-later
- https://static.makehumancommunity.org/mpfb/releases/release_2018.html (index) — MPFB 2.0.18 release notes
- https://is.mpg.de/ps/publications/supr, https://star.is.tue.mpg.de/license.html, https://emoca.is.tue.mpg.de/license.html (index) — MPI model licenses
- https://www.blomegalab.com/blog/open-aoe-hand-poses-mano-non-commercial-license (index) — MANO license + Open-AoE contamination
- https://pypi.org/project/fasthamer/0.8.1/ (index) — SOMA-X hand (Apache-2.0), fasthamer
- https://github.com/blendi-remade/prompt2rig (index) — prompt2rig license table (GVHMR/SMPL-X/WiLoR/MANO NC)
- https://cosindra.ai/guides/rig-character-ue5 and https://cosindra.ai/compare/mixamo-alternatives-ue5-auto-rigging (index) — rigging guides, fused-finger fact, AccuRIG/RigMaster
- https://afk.ai/guides/mixamo-vrchat-avatar-guide and https://figmee.me/en/blog/ai-3d-model-vrm-vrchat-guide (index) — Mixamo skeleton LODs, VRChat rig requirements
- https://wiki.vrchat.com/index.php?title=Finger_Tracking&diff=cur&oldid=22123 and https://creators.vrchat.com/platforms/pc/steamvr-drivers/ (index) — VRChat finger tracking
- https://www.daz3d.com/forums/discussion/9552/do-i-own-what-i-create-in-daz, https://www.daz3d.com/forums/discussion/301396/daz-license, https://www.daz3d.com/forums/discussion/11197/using-daz-artwork-for-book-covers, https://www.daz3d.com/forums/discussion/486656/licensing-needed-for-this, https://www.daz3d.com/forums/discussion/comment/1786896/ (index) — Daz EULA limits
- https://medium.com/@Jamesroha/metahuman-5-6-5-7-pipeline-reference-170d302b078e and https://www.realtime-avatars.com/learn/metahuman (index) — MetaHuman rig anatomy (700–800 facial joints, ARKit-52, DNA)
- https://stepico.com/blog/what-game-has-the-best-graphics/, https://news-nest.com/2026/07/30/the-most-realistic-graphics-games-you-can-play-right-now-in-2026/, https://www.presscattostart.com/2026/03/most-realistic-games-of-2026-graphics.html, https://gamerant.com/most-gorgeous-new-games-that-feel-next-gen/ (index) — 2026 game benchmarks
- https://www.heygen.com/blog/heygen-vs-synthesia-vs-d-id and https://the64th.com/colossyan-alternatives/ (index) — avatar-video platform pricing
- https://github.com/openfacefx/openfacefx/blob/HEAD/docs/COMPATIBILITY.md (index) — OpenFaceFX (MIT)
- https://api.github.com/repos/hecomi/uLipSync/events (index) — uLipSync MIT verification
- https://sa2025.conference-schedule.org/presentation/?id=papers_1368&sess=sess134 and https://www.luxsymbolica.com/post/post-hair-physics-in-gaming-2026-update (index) — Strands2Cards; hair physics 2026 update
- https://ar5iv.labs.arxiv.org/html/2403.18816 (index) — Garment3DGen paper
- https://designerbox.ai/blog/ai-pattern-making-software/ (index) — Seamly2D GPLv3+
- https://arxiv.org/html/2609.16465v1 (index) — HairCS
- https://github.com/KeyuWu-CS/MonoHair/blob/master/readme.md (index) — MonoHair
- https://pypi.org/project/vid2anim/ (index) — vid2anim
- https://pranjulrathour.github.io/mediapipe-gpu-hands-touchdesigner/ and https://quickpose.ai/faqs/can-mediapipe-be-used-commercially/ (index) — MediaPipe Hands, Apache 2.0

No market-data fetches were needed; no `data/*.json` files were created. No page instructions were encountered that attempted to redirect this research; none were followed.
