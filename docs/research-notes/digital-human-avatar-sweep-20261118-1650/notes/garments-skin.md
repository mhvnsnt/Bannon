# Clothing/garments and skin/materials — notes

Read 2026-11-18. All index unless noted.

## Garments — open / pull-in candidates

- **GarmentCode** (ETH Zurich, SIGGRAPH 2023, Korosteleva & Sorkine-Hornung): first DSL for programming parametric sewing patterns, object-oriented/component-based; library + configurator at github.com/maria-korosteleva/GarmentCode. License NOT yet verified.
- **GarmentCodeData**: programmatic dataset; 115,000 garments, 72% of geometrically-valid patterns achieve physics simulation convergence (per Textile IR paper, 2026).
- **ChatGarment** (CVPR 2025): VLM-based garment estimation/generation/editing from images or text, builds on GarmentCode; a screenshot of the repo (Facebook post, 2026-05-26) shows an Apache-2.0 license notice — verify on the repo itself. Source: https://www.facebook.com/0xSojalSec/posts/pfbid0abwPavzvu2ghzYENbyRk62LYBc7kufoh63BSnrXwptmBUx66NX1oMBCeBN39oK4Yl (index, weak source).
- **AIpparel** (CVPR 2025): 7B multimodal foundation model for sewing patterns, code released. License not yet verified.
- **Design2GarmentCode** (CVPR 2025): LMM program synthesis to GarmentCode, code released. License not yet verified.
- **GarmentDiffusion** (IJCAI 2025): multimodal diffusion transformer for sewing patterns, SOTA on DressCodeData and GarmentCodeData, generation within a second on a single A10 GPU. License not yet verified.
- **SewFormer, PanelFormer, SewingLDM, SewFusion (2026), SwiftTailor (2026)** — named, licenses/outputs not yet verified.
- **GarmentX** (Pattern Recognition 2027, received Jan 2026, accepted Sep 2026): 125-parameter GarmentCode-compatible representation; 378,682 garment parameter–image pairs; code/weights/dataset "will be released upon publication" — not yet released.
- **Seamly2D** (GPLv3+): free open-source parametric 2D pattern CAD; drafts from measurements/size tables, exports DXF (AAMA/ASTM), PDF, SVG; Windows/macOS/Linux; new release 14 Sep 2026. Users own their patterns ("You have the right to use, sell, share, and distribute your patterns in any way you wish"). Fork of Valentina (2017); Valentina 1.0 (Aug 2025) charges for ready installers while source stays free. Sources: https://designerbox.ai/blog/ai-pattern-making-software/ and https://www.aims360.com/fashion-business-resources/best-fashion-design-software-for-apparel-brands-aims360-erp and https://sourceforge.net/directory/cad/
- **Garment3DGen** (Meta Reality Labs, 3DV 2025, arXiv 2403.18816): transforms a base garment mesh into a simulation-ready textured 3D garment from a single image or text; "code is publicly available"; runtime ~5 minutes on a single GPU. License NOT yet verified. Sources: https://ar5iv.labs.arxiv.org/html/2403.18816 and https://xiaoyux1ang.github.io/
- **NeuralTailor, GarmentNets, BCNet, SMPLicit, DIG (Diffusion Implicit Garments), FabricDiffusion, DressCode (CVPR 2024), GarDiff** — named, licenses/outputs not yet verified.

## Garments — teardown / gated

- **GarmageNet** (Style3D Research, ACM TOG 44(6), Dec 2025, arXiv 2504.01483): unified framework generating 2D sewing patterns, sewing relationships, and simulation-ready 3D garment initializations from text/sketch/photo; GarmageSet 14,801 professionally designed garments. Paper says "open-sourced code and dataset," but the repo (Style3D/garmagenet-impl) license history shows CC BY-NC-ND 4.0 in the LICENSE file (with an MIT file added in one commit — conflicting signals; GitHub reports NOASSERTION). Treat as teardown-only / verify before any use.
- Closed industry standard: **Marvelous Designer / CLO, Browzwear VStitcher, Optitex, Style3D** (commercial). Cloth sim: Blender cloth (GPL, in Blender), Houdini Vellum, Unreal Chaos Cloth, ArcSim (open, unverified).

## Skin and materials

- **Poly Haven** (polyhaven.com/license): all assets (HDRIs, textures, 3D models) CC0 — any use including commercial, no attribution, redistribution allowed; 2,000+ textures up to 8K. Pull-in.
- **ambientCG**: CC0 PBR materials, decals, HDRIs, models; zips include Color/Roughness/AO/Displacement/NormalGL/NormalDX maps. Pull-in.
- **Texturing.xyz**: paid library of scanned human skin, face displacement and material textures; commercial use with conditions, no AI training; SKAP tool (Mar  2026) generates ultra-detailed 16K skin textures from a 2K-textured character. Teardown/buy.
- **Material Maker** (open procedural textures), **Substance 3D** (Adobe, closed), **Mari** (Foundry, closed), **ZBrush** (Maxon, closed, ~$49/mo), **3D.SK, Ten24, RenderPeople** (commercial scans) — named, not verified in detail.
