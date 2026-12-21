# Bannon Gameplay / Models / Skeletons Plan (boss 2026-12-14)
Crowd parked. Focus: gameplay, models, skeletons, unpacked retail wired into Chimera build/mod.
Sources: GAMEPLAY_AUDIT.md, MODELS_SKELETONS_AUDIT.md, UNPACKED_RETAIL_QUEUE.md (same folder).

## Priority order
P0 GAMEPLAY CORE (local code, no assets)
1. AI tries to win: pin/submission/finisher nodes in behavior tree (today AI wins only by KO).
2. HP scale fix: pool ~10,000 vs submission -120, AI retreat hp<28 — rescale all thresholds/damage to one scale.
3. Submission finish in normal matches (today only SUBMISSION type).
4. applyDamage null-attacker crash guard.
5. Camera frames all fighters (today fighters[0]+[1] only; multi-man off-screen).
6. Count-out/DQ rules (HUD promises, code absent); A/B/X/Y touch glyphs + gamepad.

P1 MODELS/SKELETONS/CLIPS
7. Pack clip dirs into playable build (moves/clips ~973, clips-animit, pairs) — today ZERO moves/ packed, puppet motion only.
8. GLB finger-bone grip pose from real grab states (grip 0/2828 root: puppet-only curl, wrong state names).
9. Contact IK hand->opponent + PAIR dock angle (never built).
10. ANIMFIX v1.4 (in game) vs #631 v1.5 roleList collision resolve before landing; 451-clip role map.
11. 2K26 clip retarget to 58/22-joint roster (toBannonClip retarget-pending; only ATLAS_VANCE rig2k binds native).
12. Model flags: MAIME 0 joints wired rigready, 8 unrigged, SOMBRA_NEGRA/STICKUP_HQ bloat, 15 dead twins.

P2 UNPACKED RETAIL -> CHIMERA (extraction+wiring queue, detail in UNPACKED_RETAIL_QUEUE.md)
13. Moves first: 2k28 zip (72.78MB), clips-animit-retargeted >=1000 files 0 refs, uncapped clip census, 2k19 moves pack diff.
14. Wrestler wiring sweep: 2k26 238 dirs/421 refs, 2k19 44/111, retargeted-2k26rig 382.5MB unwired, wwe2k22 characters.
15. Arenas: 2k26 arena 132.79MB, defjam six-sided, 33 arena-def unwired.
16. Entrances/audio/creation: 2k19 entrance packs 708MB, audio 412MB/4 refs, creation 736 GLB/38 refs.
17. Whole retail installs alt-sources ~27.5GB (Fire Pro, Wrestling Empire, TRAUMA, Gang Beasts, Overgrowth...) extract+wire last, gameplay value order.
Repo total 150-160GB: boss figure, connector cannot verify size — marked unverified.

P3 PERF/DEDUP
18. Duplicated bricks ~35.8k lines apart (WALKOUT/ENTRANCE/ROPES/startFight/PAIR x2), pixelRatio/shadows/bloom defaults, 169 intervals.

## Started now
P0 #1+#2+#3 as one local patch brick (AI finish + HP scale + submission finish), node --check, proof steps for browser.
