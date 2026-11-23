# Notes: platforms — Tripo, Meshy, MetaHuman, Reallusion (read 2026-11-18)

## Tripo3D / Tripo Studio (VAST) — CLOSED hosted; open research track is MIT
- Hosted: Tripo 3.0 (Sep 2025, ~20x params of 2.x, Ultra 2M polygons), Tripo 3.1, H3.1, Smart Mesh P1.0 (Mar 2026). API models v1.4–v3.1; exports GLB/FBX/OBJ/USDZ; PBR, quad retopology, generate_parts.
- Rigging module (Tripo Studio): AI skeleton detection + skin weights, biped + quadruped + hexapod/octopod/avian/serpentine/fish; preset animation library + Text to Motion; Mixamo-compatible FBX export; rigging costs 20 credits. Built on open-sourced UniRig. No facial rig / blendshapes / talking mentioned anywhere in Tripo's rigging docs.
- Pricing: Free 200 credits/mo — "Public Models · Non-Commercial Use"; Pro $20/mo (3,000 credits, private + commercial); Max $90/mo. Free-plan outputs: Tripo keeps rights; one Tripo blog post describes free-tier output as CC BY 4.0 (attribution) — CONFLICTS with respawnstack's quote-check (2026-11-18): "Free models are public and non-commercial, and Tripo keeps the rights to free users' outputs." Treat free tier as non-commercial.
- Open track (MIT): TripoSG, TripoSR, UniRig, SkinTokens, TripoSplat.
- Sources: https://www.tripo3d.ai/product-doc/module-post-processing/rigging-animation ; https://www.tripo3d.ai/blog/ai-character-animations-animals (updated 2026-10-30) ; https://www.aigamer.gg/guides/best-ai-3d-model-generators-games (2026-11-07) ; https://respawnstack.com/guides/meshy-vs-tripo-vs-rodin (checked 2026-11-18) ; https://www.francisokafor.com/tools/tripo

## Meshy — CLOSED hosted; now has body rig + animation, still no face
- Meshy 6 (2026) / 7.1; text-to-3D + image-to-3D; 8K textures; part splitting; remeshing.
- AI Animation Generator: auto-rig humanoid/quadruped/Smart Rig (beta, custom skeletons, no preset library); ~30s per rig; Mixamo-convention bone names; 600+ humanoid preset motions on paid plans (20 on free); Text to Motion for bipeds; quadrupeds walk only. Exports rigged FBX/GLB. No facial rig, blendshapes, mouth, eyes, or lip-sync in the pipeline — the rig is body-only.
- Pricing/terms (ToS last updated Sep 19 2026; checked Oct–Nov 2026): Free 100 credits/mo, downloads only Meshy 6 Lite (10/mo); free-plan output OWNED BY MESHY, licensed to user under CC BY 4.0 (commercial OK with attribution "Model created with Meshy – CC BY 4.0 License"). Paid ($20 Pro / $40 Premium / $70 Studio / $100 Ultra): user owns output, private. Community-published models = CC0. Meshy may train on non-Enterprise inputs/outputs (opt-out by email; only Enterprise switches it off). Outputs may not be used to train competing AI models. API outputs deleted after 3 days. AI watermark metadata must not be removed.
- Sources: https://www.meshy.ai/blog/mixamo-alternative ; https://www.meshy.ai/blog/3d-character-modeling-services ; https://www.meshy.ai/topics/3d-printing/turn-photo-into-ai-3d-animation (2026-09-17) ; https://respawnstack.com/tools/meshy (updated 2026-11-15) ; https://www.meshy.ai/pricing ; https://www.launchpadhq.io/platform/meshy/guide

## MetaHuman (Epic) — closed, UE-bound, free <$1M
- UE 5.6+: under Unreal Engine EULA (no separate MetaHuman EULA). Free for anyone under $1M USD revenue; standard UE terms above. Characters/animation usable in any engine/creative software (Non-Engine Product, no royalty); above $1M, rendering outside UE needs a UE seat license. Assets sellable on Fab/marketplaces. CANNOT use MetaHuman characters/animation curves (or rendered output crafted to replicate MetaHuman) to train/test AI/ML/neural networks. CONFLICT: Epic Content License MetaHuman addendum says acquired MetaHuman content is UE-Only — unresolved vs the FAQ's any-engine statement. MetaHuman 5.8 announced Jun 2026. No FBX export path documented for 5.6+ (per Oct 2026 check). DNA/rig is bone+control-rig based, not morph targets.
- Sources: https://www.unrealengine.com/eula/mhc ; https://www.mimicproductions.com/post/metahuman-explained ; https://wiki.licenseware.io/wiki/twinmotion-realityscan-and-metahuman-licensing/ ; https://tmhsdigital.github.io/Free-Game-Dev-Assets/entry/metahuman/

## Reallusion (Character Creator 4 / iClone) — commercial
- CC4: parametric character creation, ExPlus blendshapes, AccuLips lip-sync, Headshot (photo→3D head), Motion LIVE mocap, export to UE/Unity/Blender. Paid software + content store (ActorCore motions mostly paid). See AccuRig notes for the free rigger. (CC4 pricing/features not deep-verified this session; treat as background.)

## Ready Player Me — closed avatar platform (background, not deep-verified)
- Free SDK/API for avatars; terms restrict redistribution; avatars are platform-hosted. Check current terms before building on it.
