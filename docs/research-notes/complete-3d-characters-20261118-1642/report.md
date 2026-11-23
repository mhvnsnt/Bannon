# Complete, Fully-Articulated 3D Characters — Research Report (November 2026)

**Mission:** Professional-grade approaches to generating complete, fully-articulated 3D characters — not static "statue" meshes — for an open-source builder (Forge3D) whose complaint about Tripo3D/Meshy is that models arrive frozen: you must cut, rig, add mouths and internal structure, and do extensive manual work before a character can open its mouth, talk, or blink.

**Date of research:** 2026-11-18. All facts are dated November 2026 unless noted. "Verified live" = the repo/license page was opened and read this session; "index" = found via web search results (primary docs quoted in snippets, or secondary sources).

## Summary

**The headline finding: the "statue problem" is now solvable with fully permissive open components — but only if you build on the post-SMPL generation of body models.** Two Apache-2.0 parametric body models appeared in November 2025 — **Anny (NAVER Labs)** and **MHR (Meta)** — that replace the non-commercial SMPL-X, and both ship with facial-expression blendshapes and full skeletons. Combined with **SkinTokens/TokenRig (MIT, 2026)** for auto-rigging arbitrary meshes, **TRELLIS.2 (MIT)** or **TripoSG (MIT)** for mesh generation, **FLAME 2023 Open (CC-BY)** for the head, and **NVIDIA's Audio2Face-3D SDK (MIT)** for audio-driven talking, a builder can now assemble an end-to-end MIT/Apache pipeline that outputs characters with a mouth that opens, eyes that blink, talking, expressions, and a full rigged body.

**Three corrections to the mission's premises:**
1. **Tripo and Meshy now auto-rig bodies.** Both added body auto-rigging + preset animation libraries in 2025–26 (Tripo Studio's Rig module, built on UniRig; Meshy's AI Animation Generator, 600+ presets). The "statue" gap is no longer the body skeleton — it is the **face and internal structure**: neither ships blendshapes, a jaw bone, eye bones, a mouth cavity, teeth, tongue, or any lip-sync/talking path. Their rigs are body-only.
2. **CharacterGen is not Adobe's** — it is Tsinghua + VAST (SIGGRAPH 2024). Adobe's rigging work is RigAnything (SIGGRAPH TOG 2025).
3. **The SMPL trap is worse than "research-only":** the SMPL license also prohibits training neural networks for commercial use, the method is patented (US10395411B2), and the exclusive commercial sub-licensor Meshcapade was acquired by Epic Games in February 2026 (closing April), so the future of SMPL commercial licensing is unclear. Any pipeline that outputs SMPL parameters inherits the trap.

**The one-sentence pipeline:** image/text → (a) parametric body from **Anny or MHR** (or generated mesh from TRELLIS.2/TripoSG + **SkinTokens** rig) → face from **Anny facial actions / MHR 72 FACS blendshapes / FLAME 2023 Open**, standardized on **ARKit-52** names → separate eyes/teeth/tongue (MakeHuman CC0) → talking via **Audio2Face-3D SDK** + procedural blink → export **glTF/VRM 1.0** with morph targets + skinning.

---

## Findings

### 1. Professional-grade approaches to complete articulated characters

#### 1a. Parametric human body models (SMPL, SMPL-X, and successors)

| Model | Year / source | What it is | License | Status Nov 2026 |
|---|---|---|---|---|
| SMPL | 2015, Max Planck | 6,890-vert body, 10 shape + pose params, LBS | MPI non-commercial research | Industry standard in research; **blocked for commercial use** |
| SMPL-X | 2019, Max Planck | 10,475 verts, 54 joints; adds MANO hands + FLAME face | MPI non-commercial research | Same block; commercial via Meshcapade (now Epic-owned) |
| STAR | 2020, Max Planck | Sparse pose correctives; ~80% of SMPL params; SMPL drop-in | MPI non-commercial family | Better accuracy, little downstream adoption |
| SUPR | 2022, Max Planck | Part-based: head/hand/foot modelled independently; federated data | MPI non-commercial family | Better accuracy, little downstream adoption |
| ATLAS | ICCV 2025, arXiv:2508.15767 | Decouples skeleton from shape; sparse nonlinear correctives; 600K scans; ~21.6% better than SMPL-X at 32 components; 34% faster | **Unverified** (paper + project page only) | Research; weights/license not confirmed |
| **Anny** | NAVER Labs, Nov 2025, ECCV 2026 | 13,718 verts; 104-bone default rig (163-bone MakeHuman rig available); 11 semantic phenotype params + 256 local changes; facial actions; all ages | **Apache-2.0** code; CC0 assets | **The clean commercial pick** |
| **MHR** (Momentum Human Rig) | Meta, Nov 2025, arXiv:2511.15586 | 18,439 verts, 127 joints, 7 LODs; 45 identity + 204 pose params; **72 FACS facial blendshapes**; nonlinear pose correctives | **Apache-2.0** | **The high-fidelity commercial pick** |
| GHUM/GHUML | Google, 2020 | Nonlinear shape space; high expressiveness | Never publicly released | Unusable |
| MakeHuman base | Community | ~13k-vert base mesh; 1,280 morph targets; 163-bone rig; helper eyes/teeth/tongue | Code AGPLv3; **assets CC0** | The asset base under Anny |

**Key detail — Anny** (verified live, https://github.com/naver/anny): differentiable PyTorch model; `facial_actions` use ARKit-style names (`jawOpen`, `mouthSmileLeft`); v0.6.2 (2026-10-26) is current; v0.6 added facial actions; v0.5 added SOMA rig/topology; the "smplx" topology is **non-commercial only** and the README warns the free install "may download non-commercial only assets when needed." No clothing or textures — it is a body prior, not a finished character.

**Key detail — MHR** (verified live, https://github.com/facebookresearch/MHR): identity coeffs (first 20 body, next 20 head, last 5 hands), 204 pose params, 72 artist-sculpted FACS blendshapes (not PCA), 7 LODs, PyTorch CPU/GPU + PyMomentum, TorchScript model (LOD 1 only), SMPL/SMPL-X conversion tools. **Limitation: MHR omits eyeball geometry, teeth, and tongue** (paper limitations, via https://www.emergentmind.com/topics/momentum-humanrig-mhr) — the builder must add those parts separately, exactly the gap Forge3D cares about.

**Image → parametric body:** Meta's **SAM 3D Body** (late 2025) is the only commercially usable single-image HMR path: one photo → MHR pose/shape params, ~12GB VRAM; code MIT, weights under the SAM License (commercially permissive, not OSI-approved — see §5). Source: https://dev.to/arkadiuss/a-3d-body-scan-for-nine-cents-without-smpl-4me1 and https://www.libreyolo.com/docs/models/sam-3d-body.

#### 1b. Facial rig and blendshape systems

- **Apple ARKit 52 blendshapes** — the de facto interchange standard. Names like `jawOpen`, `eyeBlinkLeft`, `eyeBlinkRight`, `mouthSmileLeft` are used by iPhone TrueDepth tracking, VRM "Perfect Sync", NVIDIA Audio2Face, Faceit, and Deemos ChatAvatar. The names are a convention; using them carries no license burden. (Blender calls them shape keys; glTF calls them morph targets.) Sources: https://faceit-doc.readthedocs.io/en/latest/mocap_general/, https://hyperties.org/read/ecg/the-whole-story/
- **FLAME** (Max Planck) — statistical head model (shape + expression + jaw pose) from 30,000+ scans. Older versions non-commercial; **FLAME 2023 Open model is CC-BY, including commercial use** (verified on https://flame.is.tue.mpg.de/modellicense.html). Texture is CC BY-NC-SA 4.0; D3DFACS data non-commercial. FLAME is the face inside SMPL-X and the basis of nearly all 3D talking-head research.
- **FACS** (Facial Action Coding System) — the anatomical muscle-action taxonomy behind most professional face rigs; MHR's 72 expressions "follow FACS"; Faceit ships FACS-based presets.
- **VRM 1.0 expressions** — the open avatar standard (MIT spec, glTF-based) defines 18 preset expressions: `happy/angry/sad/relaxed/surprised`, lip-sync vowels `aa/ih/ou/ee/oh`, `blink/blinkLeft/blinkRight`, `lookUp/Down/Left/Right`, `neutral`. A VRM file also carries the standardized humanoid skeleton (15 required of 55 bones), spring-bone physics, and license metadata. ARKit-ready VRMs carry all 52 blendshapes. Khronos joined the VRM Consortium in Oct 2024. Sources: https://deepwiki.com/vrm-c/vrm.dev/3.1-vrm-1.0-standard, https://news.viverse.com/post/vrm-models-explained
- **Faceit** (Blender add-on, paid ~$78) — the practical tool that generates the 52 ARKit shape keys on *any* character mesh semi-automatically, plus FACS presets, lip-sync, and iPhone/webcam mocap import, including Audio2Face data. Source: https://www.strayspark.studio/blog/best-blender-rigging-addons-2026
- **MetaHuman** (Epic) — the quality bar: bone/control-rig based (not morph targets), with teeth, tongue, eyes, and a full facial rig; but closed and Unreal-bound (see §1c).
- **Reallusion Character Creator 4** — commercial; ExPlus blendshapes, AccuLips lip-sync, Headshot photo-to-head. Paid software + content store.
- **MakeHuman face assets (CC0)** — `visemes02` mouth shapes and `faceunits01` blinks/expressions are free CC0 packs that already solve "mouth shapes + blinks" on the MakeHuman/Anny topology. Source: https://www.incineratorinc.com/credits/

#### 1c. Digital-human frameworks

| Framework | Open? | What it does | License / catch |
|---|---|---|---|
| **NVIDIA ACE / Audio2Face** | Partially | Audio → blendshape facial animation; retargets to any face; blendweight export; Blender/Unreal export | App free under Omniverse individual license (≤2 people, batch ≤2 GPUs for commercial use); live streaming needs ACE licensing. **Audio2Face-3D SDK source is MIT**; training framework Apache; sample data eval-only |
| **MetaHuman (Epic, UE 5.6+)** | Closed | Full digital-human creation + animation in Unreal; teeth/tongue/eyes; MetaHuman Animator (iPhone mocap) | Under UE EULA; free <$1M revenue; usable in any engine (Non-Engine Product, no royalty); >$1M + rendering outside UE needs seat license; **cannot train/test AI on MetaHuman characters or curves**; UE-Only addendum conflict for acquired content |
| **Reallusion CC4 + iClone** | Closed | Parametric characters, ExPlus blendshapes, AccuLips, Motion LIVE, Headshot | Commercial licenses; content store |
| **Ready Player Me** | Closed platform | Avatar SDK/API, glTF avatars | Free SDK; platform terms restrict redistribution (not deep-verified) |
| **VRM ecosystem (VRoid Studio, UniVRM, three-vrm)** | Open standard | Complete avatar format: rig + expressions + physics + license metadata | Spec MIT; VRoid Studio free |
| **Deemos ChatAvatar** | Closed service | Text/portrait → full-body avatar + ARKit blendshapes + visemes + lip-sync | Business plan ($120/mo) required for commercial license; body rigging still finished downstream |
| **Unity (Ziva), Adobe (Mixamo), Autodesk (Wonder Studio)** | Closed/commercial | Face/body rigging, mocap, retargeting | Various commercial terms |

Sources: Audio2Face — https://forums.developer.nvidia.com/t/commerical-use-of-audio2face/234934/2, https://docs.omniverse.nvidia.com/audio2face/latest/common/legal.html; MetaHuman — https://www.unrealengine.com/eula/mhc, https://www.mimicproductions.com/post/metahuman-explained; ChatAvatar — https://hyper3d.ai/features/chatavatar, https://hyper3d.ai/blog/create-3d-avatars-with-chatavatar.

#### 1d. Text/image-to-animated-character pipelines that exist today

**Open / open-weight (pull-in-able):**
- **CharacterGen** (Tsinghua + VAST, SIGGRAPH 2024) — single image → canonical A-pose textured character mesh; VRM/OBJ output; pairs with UniRig for rigging. Anime-focused. License reported Apache-2.0 by one secondary source — verify the LICENSE file. https://github.com/zjp-shadow/charactergen
- **CharForge** (Sep 2026, MIT code) — the closest existing reference implementation of the mission's goal: text/image → rigged, animated, game-ready character (glTF + FBX, Mixamo skeleton with fingers and jaw, face that blinks and talks, PBR, LODs), all local on Apple Silicon. Study this first as an architecture reference. https://github.com/majieddd/charforge
- **TRELLIS.2 → SkinTokens → motion** — the composable open pipeline (see §3). A ComfyUI integration already wires TRELLIS.2 → SkinTokens → bone relabel → motion retarget. Source: https://github.com/stevelittlefish/comfyui-skintokens-noblender/blob/HEAD/spec/RIGGING_ANIMATION_NOTES.md
- **TADA! / DreamAvatar / AvatarCraft / DreamHuman** (2023) — research text-to-animatable-avatar via SMPL-X + diffusion; code exists but inherits the SMPL-X license trap; quality below 2025–26 generators. Not recommended as a base.
- **SAM 3D Body → MHR** — photo → parametric rigged body (see §1a).

**Closed (benchmark, not pull-in-able):**
- **ChatAvatar** (Deemos) — the only hosted generator that ships a face rig (ARKit blendshapes, visemes, lip-sync) out of the box.
- **Tripo Studio / Meshy** — generation + body auto-rig + preset animation, no face (see §4).
- **Rodin Gen-2.5** — added a Rigging API endpoint (Oct 2026) with Unreal/Unity/ActorCore skeleton templates; ACT rigging+animation announced Oct 7, 2026 (details unverified). No face rig. Source: https://cosindra.ai/guides/rodin-to-unreal-engine-5
- **Masterpiece X, Kaedim, CSM Cube** — closed text-to-rigged-3D services; not deep-verified this session.

---

### 2. Per-approach details

#### Mesh generators (the "statue" producers)

| Approach | Open? | License | Produces | VRAM | MIT/Apache pipeline? |
|---|---|---|---|---|---|
| TripoSG (VAST, 1.5B) | Yes | **MIT** code + weights | Geometry-only mesh (no texture), watertight | 8GB+ | ✅ Clean |
| TripoSR | Yes | **MIT** | Mesh + vertex colors | ~6GB | ✅ Clean |
| TRELLIS v1 (Microsoft) | Yes | **MIT** | Textured mesh / 3DGS / RF | ~16GB | ✅ Clean |
| TRELLIS.2 (Microsoft, 4B) | Yes | **MIT** (repo LICENSE verified) | PBR textured mesh (BaseColor/Roughness/Metallic/Opacity); handles open surfaces, non-manifold geometry, **internal enclosed structures** | **24GB min** (A100/H100 verified) | ✅ Clean, with gotchas (§5: RMBG-2.0 CC BY-NC in preprocessing; research-framing disclaimer on project page) |
| Hunyuan3D-2.1 (Tencent) | Open weights | Tencent Community License | Full PBR mesh, best open texturing | 10GB shape / 21GB texture / 29GB both | ❌ Territory exclusion (EU/UK/South Korea — extends to outputs), 1M MAU gate, no training competitors |
| Hunyuan3D 2.5/3.x | No | Closed API | — | Hosted | ❌ |
| Stable Fast 3D | Yes | Stability Community License | Mesh + PBR | ~6GB | ⚠️ Free commercial use only ≤$1M revenue |
| PartCrafter (NeurIPS 2025) | Yes | **MIT** | **Separate meshes per part** from one image | 8GB | ✅ Clean — the separable-parts answer |
| HoloPart (VAST) | Yes | **Unverified** (repo has NOTICE file) | Decomposes existing mesh into complete parts (amodal completion) | Unverified | ⚠️ Verify license |
| CubePart (Roblox, May 2026) | Yes | OpenRAIL | Open-vocab part-controllable generation | Unverified | ⚠️ OpenRAIL use restrictions |

None of these generators produce a rig, blendshapes, or a mouth — that is the whole point of §3. TRELLIS.2's O-Voxel handling of internal enclosed structures is the first open generator whose representation *could* in principle model a mouth cavity, but it does not rig or articulate anything.

#### Auto-rigging

| Approach | Open? | License | Produces | VRAM / speed | Notes |
|---|---|---|---|---|---|
| **SkinTokens / TokenRig** (VAST, TOG 2026) | Yes | **MIT** code + weights (HF tag verified 2026-07) | Skeleton + skinning weights in ONE autoregressive pass (Qwen3-0.6B) | ~14GB; weights ~1.6–2.3GB | **Current SOTA open rigger**: +98–133% skinning, +17–22% bone vs SOTA. Outputs generic `bone_0…N` names — relabel to Mixamo for motion libraries |
| UniRig (Tsinghua/Tripo, SIGGRAPH 2025) | Yes | **MIT** | Skeleton + skinning (two stages) | Unverified | Superseded by SkinTokens; **released checkpoint trained on Articulation-XL2.0, not the Rig-XL/VRoid data behind the paper's headline numbers** |
| MagicArticulate (NTU/ByteDance, CVPR 2025) | Yes | **Apache-2.0** (verified) | Skeleton (released weights) + skinning (paper: functional diffusion) | Skeleton: **4.6GB**, 1–2 s/model | Articulation-XL2.0 (48K+ models); skinning inference availability unclear from README; paper caps skinning at 55 joints |
| Puppeteer (ByteDance, NeurIPS 2025 Spotlight) | Yes | Unverified | Auto-rigging **+ animation** (differentiable animation pipeline) | Unverified | MagicArticulate successor; 59.4K models |
| RigAnything (Adobe, SIGGRAPH TOG 2025) | Yes | Unverified | Learned rigging | Unverified | Weights from Adobe official sources |
| RigNet (MIT CSAIL, 2020) | Yes | **Unverified** | Skeleton + skinning | CPU/GPU | Older; license not confirmed |
| Mixamo (Adobe) | Closed service, free | Royalty-free in finished works; **no redistribution of raw files; no ML training** | Humanoid rig + thousands of mocap clips | Hosted | Humanoid-only; maintenance mode; Jun 2025 multi-day outage; blocked for China country codes |
| AccuRig (Reallusion) | Closed app, free | **Commercial terms for free app unverified** | Guided humanoid rig, FBX/USD | Windows desktop | No facial rig / skin-weight editing in free version (paid CC4.1) |
| Auto-Rig Pro (Blender) | Commercial add-on | Paid | Body rig + smart face rig | Blender | The professional Blender baseline |

#### Talking / facial animation drivers

| Approach | Open? | License | Produces | Notes |
|---|---|---|---|---|
| Audio2Face-3D SDK (NVIDIA) | Yes | **MIT** source | Audio → blendshape weights, real-time | The clean commercial talking driver |
| Audio2Face app (Omniverse) | Free app | Omniverse individual license | Audio → blendshapes, retarget any face | ≤2-person / ≤2-GPU commercial limits; live streaming needs ACE |
| CodeTalker / FaceFormer / FaceDiffuser / EmoTalk / VOCA | Research code | **Verify per repo** (typically research/non-commercial or unspecified) | Audio → FLAME vertex/param animation | All FLAME-based; Eurographics 2025 benchmark: rankings don't generalize across datasets |
| FreeTalk (2026) | Pending | "Code and models will be made publicly available" | Emotion-conditioned talking on **arbitrary-topology** meshes | The most directly relevant new research — no FLAME registration needed |
| uLipSync (Unity) | Yes | **MIT** | Audio → viseme weights | Lightweight lip-sync |
| Rhubarb Lip Sync | Yes | Open source (license not re-verified) | Phoneme-based lip-sync | Classic, battle-tested |
| OVR LipSync (Meta XR SDK) | Free SDK | Meta XR terms | Visemes (`viseme_aa/E/I/O/U/sil`) | Standard Oculus viseme set |
| VASA-1 (Microsoft) | **No release** | — | — | Research demo only; no code/weights |

#### Quality bar (what "professional-grade" means in practice)
- **MetaHuman** remains the visual/rig quality bar for realistic humans (film-grade face, teeth/tongue/eyes, control rig) — but closed and UE-bound.
- **MHR** beats SMPL-X on reconstruction accuracy (3DBodyTex) and is the highest-fidelity open body model; **Anny** matches SMPL-X accuracy (~2.4mm fitting error on 3DBodyTex) with interpretable controls.
- **TRELLIS.2** is the quality leader among fully open image-to-3D models (4B params, PBR, 1536³); closed hosted models (Rodin Gen-2.5, Tripo 3.1, Hunyuan3D 3.1, Meshy 7.1) still lead on geometric fidelity and texture detail per a 2026 production survey (arXiv:2604.23629).
- **SkinTokens** is the current open auto-rigging SOTA by the authors' benchmarks; UniRig's released weights do not reproduce its paper numbers.

---

### 3. How the pieces fit into one pipeline

```
Reference (text prompt → image, or photo)
        │
        ├─ PHOTO PATH ──► SAM 3D Body (12GB) ──► MHR params ──► rigged parametric body
        │                 (MIT code / SAM License weights)
        │
        ├─ PARAMETRIC PATH ──► Anny (Apache-2.0) ──► rigged body + face actions
        │                      (semantic sliders: age/height/weight/muscle)
        │
        └─ GENERATIVE PATH ──► TRELLIS.2 (MIT, 24GB) or TripoSG (MIT, 8GB)
                               ──► static textured mesh
                               ──► PartCrafter (MIT) / HoloPart for separable parts
                               ──► SkinTokens (MIT, ~14GB) ──► skeleton + skinning
                               ──► relabel bones to Mixamo convention
        │
        ▼
FACE ASSEMBLY (the part Tripo/Meshy skip)
  • Head: FLAME 2023 Open (CC-BY) or Anny facial actions / MHR 72 FACS blendshapes
  • Standardize on ARKit-52 names (jawOpen, eyeBlinkL/R, visemes)
  • Separate meshes: eyeballs, teeth, tongue, eyelids (MakeHuman CC0 helpers)
  • Mouth cavity: cut/carve interior or fit parametric mouth interior
        │
        ▼
ANIMATION DRIVERS
  • Talking: Audio2Face-3D SDK (MIT) or uLipSync (MIT) → blendshape weights
  • Blinking: procedural (blink blendshape on randomized timer + gaze saccades)
  • Expressions: blendshape presets (VRM 18 / ARKit 52)
  • Body motion: Mixamo clips (royalty-free in finished works) / text-to-motion /
    TopoCap (SIGGRAPH 2026, video → animation retargeting)
        │
        ▼
EXPORT — glTF 2.0 (skinning + morph targets) and/or VRM 1.0
  (humanoid rig + 18 expressions + spring bones + license metadata)
```

**State-of-the-art combination (November 2026), and each piece's role:**

| Stage | SOTA pick | Role |
|---|---|---|
| Body prior | **Anny** (Apache-2.0) or **MHR** (Apache-2.0) | Guarantees a complete, rigged, anatomically valid human every time — no fused legs, no missing fingers. Anny for interpretable controls + face actions; MHR for max fidelity + LODs + the SAM 3D Body photo path |
| Photo → body | **SAM 3D Body** | The only commercially usable image-to-parametric-body model |
| Mesh generation (stylized/non-human) | **TRELLIS.2** (MIT, 24GB) / **TripoSG** (MIT, 8GB) | Geometry + PBR texture when the character isn't a standard human |
| Separable parts | **PartCrafter** (MIT) / HoloPart | Head/torso/limbs as separate meshes so the face can be rigged independently |
| Auto-rig | **SkinTokens/TokenRig** (MIT) | Skeleton + skinning for any generated mesh in one pass; MagicArticulate (Apache-2.0) as second opinion |
| Face rig | **FLAME 2023 Open** (CC-BY) + **ARKit-52** naming + MakeHuman CC0 eyes/teeth/tongue | The mouth that opens, the eyes that blink |
| Talking | **Audio2Face-3D SDK** (MIT) | Audio → blendshape weights |
| Blink/expression | Procedural blink + VRM/ARKit presets | Cheap; the hard part is having the blendshapes at all |
| Delivery format | **glTF 2.0 + VRM 1.0** | The open standards every engine reads |

**Design principle:** the parametric body is the *skeleton of the pipeline*, not the generator. Generators produce surfaces; parametric models produce *characters*. Forge3D's existing assets — a parametric head (253 identity + 383 expression blendshapes) and a verified 58-joint auto-rig — already cover the two hardest custom pieces; the open components above supply the body prior, the mesh generator, the talking driver, and the export standard around them.

**Compute budget for the full pipeline (one asset):** TRELLIS.2 24GB (or rent an H100 — ~$0.07/asset per the design-os synthesis), SkinTokens ~14GB, SAM 3D Body 12GB, MagicArticulate 4.6GB, TripoSG 8GB, Anny/MHR CPU-light (PyTorch inference). Stages run separately, so peak VRAM is the largest single stage (24GB), not the sum.

---

### 4. What Tripo3D and Meshy lack — why their models come out as statues

**First, what changed:** the mission's complaint is now partly outdated on the *body*. Both vendors added body auto-rigging and animation in 2025–26:

- **Tripo Studio** has a Rig module (AI skeleton detection + skin weights; biped, quadruped, hexapod, octopod, avian, serpentine, fish; preset animation library + Text to Motion; Mixamo-compatible FBX export; 20 credits per rig), built on Tripo's own open-sourced UniRig. Source: https://www.tripo3d.ai/product-doc/module-post-processing/rigging-animation
- **Meshy** has an AI Animation Generator (auto-rig humanoid/quadruped/Smart Rig in ~30s; Mixamo-convention bone names; 600+ humanoid preset motions on paid plans; Text to Motion for bipeds; rigged FBX/GLB export). Source: https://www.meshy.ai/blog/mixamo-alternative, https://www.meshy.ai/topics/3d-printing/turn-photo-into-ai-3d-animation

**What they still lack — the actual "statue" gap, and why it exists:**

1. **No facial rig at all.** No blendshapes, no jaw bone, no eye bones, no eyelids. Their rigging docs describe body skeletons only; nothing about faces appears in either vendor's rigging/animation documentation. A Mixamo-convention skeleton has no face bones.
2. **No internal structure.** The generator outputs a single fused, watertight-ish mesh. There is no mouth cavity, no teeth, no tongue, no separate eyeballs — eyes are painted into the texture. You cannot open a mouth that doesn't exist as geometry; cutting one open is manual mesh surgery, exactly the builder's complaint. (Tripo's `generate_parts` and Meshy's part-splitting split *object* parts, not anatomical face parts.)
3. **No talking/blinking path.** No visemes, no lip-sync, no audio-to-face driver, no blink system. Their animation libraries are body clips (walk/run/idle/combat/dance) — the face stays frozen through all of them.
4. **No animation-standard compliance.** Output is a generic rigged FBX/GLB with no ARKit-52 morph targets, no VRM expressions, no standardized face. Nothing downstream (iPhone face tracking, Audio2Face, VTuber apps, talking-avatar runtimes) can drive the face.
5. **Root cause:** their generators are trained to produce *surfaces* (image → textured mesh), not *characters*. A rig and a face are separate models with separate training data (rigged datasets like Articulation-XL2.0, face scans like FLAME's) that the generation model never sees. Bolting UniRig on afterward fixes the body skeleton but cannot conjure a mouth interior or blendshapes from a surface-only mesh.
6. **Platform lock-in compounds it:** per-generation credits, closed current-generation weights (only Tripo's older TripoSG/SR and UniRig are open), and ToS constraints (Tripo free tier is non-commercial with Tripo keeping rights; Meshy free output is CC BY 4.0 with attribution and Meshy may train on non-Enterprise inputs/outputs).

**What beating them on "living character" looks like, in concrete terms** — a generated character that arrives with all of the following, verified by a checklist:

| # | Deliverable | Test |
|---|---|---|
| 1 | Full-body skeleton (50+ joints) + skinning weights | Pose the character in a T-pose and a walk; no candy-wrapper elbows |
| 2 | Jaw bone + eye bones + eyelid control | Jaw opens; eyes look around independently of the head |
| 3 | ARKit-52 (or VRM-18) blendshapes, incl. `jawOpen`, `eyeBlinkLeft/Right`, visemes | Drive from iPhone face tracking or an audio file |
| 4 | Separate eyeball, teeth, tongue meshes + a mouth cavity | Open the mouth: you see teeth and tongue, not a hollow shell or a painted texture |
| 5 | Separable head/body/hair/clothing parts | Swap the head or outfit without re-rigging |
| 6 | Audio-driven talking (lip-sync + expression) | Feed an audio clip; the mouth moves in sync |
| 7 | Procedural blinking + idle life (breathing, gaze saccades) | Leave the character idle for 30s; it blinks and breathes |
| 8 | PBR textures + LODs | Runs in a game engine at 60fps |
| 9 | Standard export: glTF 2.0 (skinning + morph targets) and/or VRM 1.0 | Drops into Unity/Unreal/Godot/three.js/VRChat without conversion |
| 10 | Permissive licensing on every component | The whole pipeline is shippable in a commercial product |

Deemos' ChatAvatar is the only hosted product that currently ships items 2–4 and 6 out of the box (face + ARKit blendshapes + visemes + lip-sync) — and it still leaves full-body rigging to a downstream DCC tool, and requires the $120/mo Business plan for commercial use. That is the competitive bar: **ChatAvatar's face + Tripo/Meshy's body rig + open licensing + local execution**.

---

### 5. Gotchas

1. **SMPL family (SMPL/SMPL-X/STAR/SUPR/MANO/FLAME-old): non-commercial, patented, no redistribution, no commercial training.** The license bans training neural networks for commercial use — so even a model *trained on* SMPL outputs is tainted. Commercial licensing runs through Meshcapade, acquired by Epic (Feb 2026, closing April) — future unclear. Patent US10395411B2.
2. **Anything that outputs SMPL parameters inherits the trap.** HMR2.0, TokenHMR, SMPLer-X, ROMP, HybrIK, WHAM, MultiHMR: permissive code, but you need the non-commercial model files to turn params into a mesh. (MultiHMR has Anny checkpoints that skip SMPL — but MultiHMR itself is non-commercial.)
3. **FLAME is split:** only **FLAME 2023 Open** is CC-BY/commercial. FLAME 2017/2019/2020/2023 academic versions, the texture (CC BY-NC-SA 4.0), and D3DFACS data are non-commercial. Download the wrong file and you are unlicensed.
4. **Hunyuan3D-2.1 territory exclusion covers the outputs too** (§5.c): the license doesn't apply in the EU, UK, or South Korea — and neither do the generated models. Plus a 1M MAU gate and a ban on training competing models on outputs.
5. **TRELLIS.2's license trap moved to its dependencies.** The model/code are MIT (verified), but default preprocessing ships **RMBG-2.0 under CC BY-NC 4.0** — swap it for BiRefNet (MIT). The project page's "academic and research purposes" wording covers demo materials, not the model license, but at least one downstream project (CharForge) reads it as research-only — expect confusion from legal reviewers; point them at the repo LICENSE file. nvdiffrast/nvdiffrec have their own terms.
6. **UniRig's released weights ≠ its paper.** The public checkpoint was trained on Articulation-XL2.0, not the Rig-XL/VRoid data behind the headline 215%/194% gains. Prefer SkinTokens.
7. **Anny's SMPL-X mode is non-commercial.** The `smplx` topology download is non-commercial only, and the README warns the free install "may download non-commercial only assets when needed." Pin the native `anny` topology + `anny[examples]`-free install for commercial builds.
8. **SAM License (SAM 3D Body weights) is not open source.** Commercially permissive but: Meta may amend terms unilaterally; no military/nuclear/espionage use; no reverse engineering; your license terminates if you sue Meta over the SAM Materials; gated HF download. Also, InstantHMR's nano/tiny/small/medium weights are **non-commercial** (training-data licenses) — only `medium-commercial` is commercial.
9. **Mixamo: no redistribution, no ML training, China block.** Royalty-free inside finished games/films, but you cannot redistribute the raw files (no asset packs, no tool that ships Mixamo clips) or train models on the content. Unavailable for China country codes and Enterprise IDs. Maintenance mode — do not build a business on its continued operation (June 2025 multi-day outage).
10. **Meshy free tier: Meshy owns the output** (CC BY 4.0 license to you, attribution required); Meshy may train on non-Enterprise inputs/outputs unless you opt out by email (only Enterprise fully switches it off); community posts are CC0 (irrevocable); API outputs deleted after 3 days; no training competing models; AI watermark metadata must not be removed.
11. **Tripo free tier: non-commercial, Tripo keeps rights** to free users' outputs (per quote-checked comparison, 2026-11-18). One Tripo blog post describes free output as CC BY 4.0 — conflicting; treat as non-commercial.
12. **MetaHuman: no AI training, ever.** The UE EULA bars using MetaHuman characters, animation curves, or rendered output crafted to replicate MetaHuman to build or train AI/ML systems. Acquired MetaHuman content may be UE-Only per the Content License addendum, conflicting with the FAQ's any-engine statement.
13. **MakeHuman code is AGPLv3; MPFB2 is GPL-3.0.** The *assets* are CC0 and safe to ship; the *code* must stay out of a proprietary product (use as an external tool, or reimplement the loader).
14. **AccuRig's free-app commercial terms are unverified.** The EULA grant is worded for perpetual/subscription software; only a forum staff statement supports free-app commercial use of 100%-own characters.
15. **Unreleased or unverified:** VASA-1 (Microsoft) — no public release; ATLAS — weights/license unverified; GHUM — never released; CharacterGen's Apache-2.0 claim rests on one secondary source; HoloPart/OmniPart/RigNet licenses unverified; Rodin ACT (Oct 2026) details unverified; Stable Fast 3D has a $1M revenue cap.
16. **Dependency traps inside "MIT" projects:** CharForge's own README flags Qwen-Image 2.1 (Qwen Research License, non-commercial) in its pipeline. Audit every dependency, not just the headline model.

---

### 6. Ranked list: what to pull in first

For a builder who wants generated characters that arrive complete — mouth that opens, eyes that blink, talking, expressions, full body, rigged and animated — in priority order:

| Rank | Pull in | Why first | License | Compute |
|---|---|---|---|---|
| **1** | **Anny** (NAVER) — https://github.com/naver/anny | The clean commercial body+face foundation: parametric body, 104/163-bone rig, facial actions with ARKit-style names, all ages, interpretable sliders. Replaces SMPL-X entirely | Apache-2.0 / CC0 | CPU-light |
| **2** | **MHR** (Meta) — https://github.com/facebookresearch/MHR | Higher-fidelity alternative: 72 FACS blendshapes, 7 LODs, nonlinear correctives; pairs with the SAM 3D Body photo path | Apache-2.0 | CPU-light |
| **3** | **SkinTokens / TokenRig** (VAST) — https://github.com/VAST-AI-Research/SkinTokens | Auto-rig any generated mesh (skeleton + skinning in one pass); current open SOTA; MIT | MIT | ~14GB VRAM |
| **4** | **TRELLIS.2** (Microsoft) — https://github.com/microsoft/TRELLIS.2 | Best open image→3D with PBR; O-Voxel handles internal structures; swap out RMBG-2.0 (CC BY-NC). Fallback: TripoSG (MIT, 8GB) for geometry-only | MIT | 24GB VRAM |
| **5** | **FLAME 2023 Open** (CC-BY) — https://flame.is.tue.mpg.de/modellicense.html | The commercial-safe parametric head/expression model; basis of the talking-head literature | CC-BY | CPU-light |
| **6** | **Audio2Face-3D SDK** (NVIDIA) — https://docs.omniverse.nvidia.com/audio2face/latest/common/legal.html | MIT-licensed audio → blendshape talking driver; the "talking" in "living character" | MIT (SDK source) | RTX GPU |
| **7** | **VRM 1.0** (spec: vrm-c/vrm-specification) | The open delivery standard: humanoid rig + 18 expressions + spring bones + license metadata in one file; every VTuber/VR app reads it | MIT (spec) | — |
| **8** | **PartCrafter** (MIT) — https://github.com/wgsxm/PartCrafter | Separable parts from one image — head/body/limbs as independent meshes | MIT | 8GB VRAM |
| **9** | **MakeHuman CC0 assets** (eyes/teeth/tongue, visemes02, faceunits01) | The internal structure and mouth shapes, free and clear | CC0 | — |
| **10** | **SAM 3D Body** (Meta) | Photo → MHR params; the only commercial HMR path. Accept the SAM License terms consciously | MIT code / SAM License weights | ~12GB VRAM |
| 11 | **Mixamo** (Adobe) | Motion-clip library for body animation — royalty-free in finished works; never redistribute raw clips | Free service, restrictive ToS | Hosted |
| 12 | **MagicArticulate** (Apache-2.0) | Second-opinion rigger (4.6GB, 1–2s); Articulation-XL2.0 dataset for training/eval | Apache-2.0 | 4.6GB VRAM |

**Explicitly do NOT build on:** SMPL/SMPL-X/STAR/SUPR (non-commercial + patent), Hunyuan3D-2.1 (territory exclusion on outputs), UniRig (superseded by SkinTokens; checkpoint caveat), MetaHuman as a base (UE-bound, no AI training), VASA-1 (unreleased), GHUM (unreleased), ATLAS (unverified license).

**Reference implementations to study:** CharForge (https://github.com/majieddd/charforge) — the full MIT pipeline already built; the Forge3D project's own PLAN-AI doc (https://github.com/maxim-mushizky/forge-3d-engine/blob/HEAD/docs/PLAN-AI.md) independently reached the same Anny conclusion in July 2026.

---

## Could not verify / open questions

- **UniRig inference VRAM** — not found in the sources read; SkinTokens (~14GB) is the better-documented successor anyway.
- **CharacterGen's license** — reported Apache 2.0 by a single secondary source; the LICENSE file was not read. Verify before bundling.
- **ATLAS license/weights** — paper and project page exist; no license or weight release confirmed.
- **HoloPart, OmniPart, RigNet, Puppeteer, RigAnything licenses** — not confirmed from primary sources.
- **CodeTalker / FaceDiffuser / VOCA / EmoTalk individual licenses** — research code; each repo needs a per-repo license check before commercial use.
- **Rodin ACT** (announced Oct 7, 2026) — no public page describing features or pricing was found.
- **Tripo free-tier terms conflict** — Tripo's own blog describes free output as CC BY 4.0; a quote-checked comparison (2026-11-18) says free models are public and non-commercial with Tripo keeping rights. The restrictive reading is safer.
- **Ready Player Me current terms** — not deep-verified this session.
- **Reallusion CC4 pricing/feature details** — background only, not deep-verified.
- **VASA-1 non-release** — widely reported background fact, not re-verified against a primary source this session.
- **Rhubarb Lip Sync license** — not re-verified this session (uLipSync is confirmed MIT).

## Sources

Primary (read directly this session, 2026-11-18):
- https://github.com/naver/anny (Anny repo — Apache-2.0, CC0 assets, SMPL-X mode non-commercial; verified live)
- https://github.com/facebookresearch/MHR (MHR repo — Apache-2.0, 72 FACS expressions, 7 LODs; verified live)
- https://github.com/microsoft/TRELLIS.2 (TRELLIS.2 repo — MIT, 4B, 24GB VRAM; verified live)
- https://github.com/Seed3D/MagicArticulate (MagicArticulate repo — Apache-2.0, 4.6GB skeleton inference; verified live)
- https://smpl-x.is.tue.mpg.de/modellicense.html (SMPL-X non-commercial license; index)
- https://flame.is.tue.mpg.de/modellicense.html (FLAME licenses incl. CC-BY 2023 Open; index)
- https://flame.is.tue.mpg.de/texturelicense.html (FLAME texture CC BY-NC-SA 4.0; index)

Key secondary / vendor sources (index, read 2026-11-18):
- https://dev.to/arkadiuss/a-3d-body-scan-for-nine-cents-without-smpl-4me1 (Anny/MHR/SAM 3D Body commercial pipeline; Meshcapade/Epic)
- https://europe.naverlabs.com/blog/anny-a-free-to-use-3d-human-parametric-model-for-all-ages/ (Anny announcement)
- https://github.com/VAST-AI-Research/UniRig (UniRig; checkpoint caveat)
- https://github.com/vast-ai-research/skintokens/blob/HEAD/README.md (SkinTokens)
- https://github.com/fernandotonon/qtmesheditor/blob/HEAD/THIRD_PARTY_AI_MODELS.md (SkinTokens weights MIT verified 2026-07; UniRig MIT)
- https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/oss-models.md (2026-07-28 open 3D survey: licenses, VRAM, PartCrafter, UniRig caveat)
- https://github.com/jangtrinh/design-os-3d-blender/blob/HEAD/research/00-SYNTHESIS.md (TRELLIS.2 RMBG-2.0 CC BY-NC gotcha; Hunyuan3D §5.c output exclusion)
- https://builderai.tools/tool/triposg and https://www.francisokafor.com/tools/tripo (TripoSG MIT, 8GB VRAM)
- https://3dtoolwiki.com/tools/hunyuan3d and https://github.com/calesthio/generative-media-skills/blob/HEAD/skills/providers/3d-generation/tencent-hunyuan3d/SKILL.md (Hunyuan3D-2.1 license, territory, VRAM)
- https://www.tripo3d.ai/product-doc/module-post-processing/rigging-animation (Tripo Studio rigging)
- https://www.meshy.ai/blog/mixamo-alternative and https://www.meshy.ai/topics/3d-printing/turn-photo-into-ai-3d-animation (Meshy auto-rig + animation)
- https://respawnstack.com/tools/meshy and https://respawnstack.com/guides/meshy-vs-tripo-vs-rodin (Meshy/Tripo terms, checked 2026-11-15/18)
- https://www.meshy.ai/pricing (Meshy pricing + CC BY 4.0 free tier)
- https://hyper3d.ai/features/chatavatar and https://hyper3d.ai/blog/create-3d-avatars-with-chatavatar (ChatAvatar ARKit blendshapes/visemes; Business plan for commercial)
- https://cosindra.ai/guides/rodin-to-unreal-engine-5 (Rodin Rigging API, Oct 2026)
- https://deepwiki.com/vrm-c/vrm.dev/3.1-vrm-1.0-standard and https://news.viverse.com/post/vrm-models-explained (VRM 1.0)
- https://faceit-doc.readthedocs.io/en/latest/mocap_general/ (Faceit, ARKit 52, Audio2Face import)
- https://forums.developer.nvidia.com/t/commerical-use-of-audio2face/234934/2 and https://docs.omniverse.nvidia.com/audio2face/latest/common/legal.html (Audio2Face licensing; Audio2Face-3D SDK MIT)
- https://www.unrealengine.com/eula/mhc and https://www.mimicproductions.com/post/metahuman-explained (MetaHuman licensing)
- https://www.assetforgeindex.com/commercial-use/mixamo (Mixamo terms, checked 2026-10-18)
- https://starterloot.com/guides/mixamo-vs-accurig-for-rigging-game-characters/ (AccuRig terms unverified)
- https://www.libreyolo.com/docs/models/sam-3d-body (SAM License terms)
- https://github.com/Naturalpad-studio/InstantHMR (InstantHMR non-commercial weights)
- https://github.com/zjp-shadow/charactergen (CharacterGen README)
- https://github.com/majieddd/charforge (CharForge reference pipeline)
- https://wgsxm.github.io/projects/partcrafter/ (PartCrafter)
- https://www.emergentmind.com/topics/momentum-humanrig-mhr (MHR limitations: no eyes/teeth/tongue)
- https://grokipedia.com/page/MakeHuman and https://www.incineratorinc.com/credits/ (MakeHuman CC0 assets, visemes02, faceunits01, uLipSync MIT)
- https://diglib.eg.org/server/api/core/bitstreams/67ed3cba-03b7-4c8e-ba82-f4563ed6bcac/content (Eurographics 2025 talking-head benchmark)
- https://arxiv.org/html/2603.15512 (FreeTalk, topology-free talking heads)
- https://arxiv.org/pdf/2511.15586v1 (MHR paper)
- https://en.papernotes.org/ICCV2025/human_understanding/atlas_decoupling_skeletal_and_shape_parameters_for_expressive_parametric_human_m/ (ATLAS)
- https://github.com/maxim-mushizky/forge-3d-engine/blob/HEAD/docs/PLAN-AI.md (Forge3D's own PLAN-AI; independently picked Anny, Jul 2026)

Working notes: notes/parametric-models.md, notes/generators.md, notes/rigging-face-talking.md, notes/platforms.md
