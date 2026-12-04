# Hair-Growth Physics — RDR2 + Witcher + GTA 6 — Bannon

Owner correction 2026-11-22: it is Red Dead Redemption 2 + The Witcher + GTA 6 that have hair growth physics (not GTA V as the main source).

## Headline correction

GTA 6 has hair PHYSICS (strand simulation) but does NOT have hair/beard growth over time. Rockstar North head of development Rob Nelson confirmed in August 2026 previews (to Davy Jones and to TGG) that growth was considered and cut — realism vs customizability, GTA 6 chose customizability. Post-launch guides (game released Nov 19, 2026) agree: hair never grows on its own. Pre-release wiki pages listing growth as a confirmed GTA 6 feature were extrapolating from trailer shots and are stale/wrong.

Real set: RDR2 = growth model, Witcher 3 = simpler growth model, GTA 6 = strand-physics model plus the negative control for growth. Bannon's growth system is Bannon-original, built on RDR2/Witcher numbers — there is no GTA 6 growth table to copy because none exists.

## Per-game sources (code/file vs documented-only)

### Red Dead Redemption 2 — documented-only, no code/files in hand
- Workspace search found zero RDR2 files (no archives, no scripts, no tables).
- Head hair max level 7, beard max level 10; both grow naturally only to level 7; beard stalls at stage 6–7 (sources differ on exact boundary — treat "stalls at 6–7, tonic required beyond" as verified shape).
- Days per stage 1→7: 2, 2, 4, 8, 12, 20, 20 (about 68 in-game days to level 7). Real-time without tonic, stages 1–10: 1.6, 1.6, 3.2, 6.4, 9.6, 16, 16, 12.8, 12.8, 20.8 hours. Beard 8 and 9 take about 2 in-game weeks each with one tonic dose; level 10 about 3 weeks.
- Growth applies at screen fades only, one increment per fade (sleep, fast travel, respawn, cutscene, chapter change) — never live.
- Hair Tonic: $3.75 a bottle at general stores or as loot, satchel under Kit, from Chapter 2; one dose doubles growth (x2), two doses x4, three doses x8, boost ends at the next length; stacking 3 is wasted before length 5.
- Pomade: barber-applied lasts 5 in-game days, self-applied 2 days.
- Barbers: 3 (Valentine in the saloon, Saint Denis north, Blackwater south and bounty-locked most of the story); prices $0.25–$1.50 per service; full menu everywhere; length-gated styles (long styles greyed out until grown); head hair only cut at a barber, beard also trimmable free at the camp shaving kit by zone (mustache/chin/sideburns separately).
- Styles: 10 head-hair styles (parted/fade/swept-back variants at 7 lengths, Buzzed 2 lengths, Bald) and ~20 named beard styles plus separate mustache/chin/sideburn styles, each at 5–9 lengths.
- Red Dead Online has no growth at all — instant-pick only.
- Usable in Bannon: separate head/beard timers, decelerating curve, natural cap plus consumable accelerator, fade-break application, length gates, free self-trim vs paid barber, pomade as a short timed buff, persistent modes grow while exhibition is instant-pick.

### The Witcher 3 — documented-only, no code/files in hand
- Workspace search found zero Witcher 3 files (no archives, no beard files, no scripts).
- Beard only, head hair never grows.
- Vanilla stages: 0 shaved, 1 stubble, 2 short beard about 4 cm, 3 short full beard about 5.5 cm, 4 full beard about 7 cm at the chin; about 4 in-game days per stage, so shaved to full in about 16 days. Caveat: the 4-days rate comes from a mod doc's "same as vanilla" claim, not a CDPR-confirmed number. CDPR only confirmed it grows with time and location changes and the longest is "really long but not Gandalf-long."
- Growth advances during normal play, meditation, and fast travel; the game swaps in a different beard mesh per stage at load points.
- Known documented bug: with HairWorks on, stages could display out of order or jump (stage 2 identical to stage 4), fixed in patch 1.20 — lesson: verify every stage renders distinctly.
- Barbers: Claywich (Velen), Oxenfurt, Novigrad x2 (The Bits, Gildorf), Skellige x2 (Kaer Trolde Harbor, Svorlag), Toussaint x3 with Blood and Wine (Ludovic in Beauclair, Tourney Grounds, Basane Farm) plus a one-off Imperial Barber in Vizima; prices 10 crowns haircut, 5 crowns beard, doubled in Toussaint; same menu everywhere, no preview.
- Styles: 6 head-hair styles plus Queen's Pageboy (Ludovic only, after the quest Of Sheers and a Witcher I Sing); 5 beard styles.
- Freeze-on-style rule: picking a specific beard style (anything other than clean shave / light beard) stops growth permanently, and the free Beard and Hairstyle DLC also freezes the chosen look — CDPR's stated reason is it would be weird to make players reapply a look repeatedly.
- Longer beards get more physics: mod documentation shows stages 2–3 hold shape while stages 4–8 hang, sway in wind, and rest on the chest/armour instead of clipping through.
- Usable in Bannon: the freeze rule (named style locks it; only Clean Shave or an explicit Let It Grow toggle restarts the timer), the 4-days-per-stage cadence, flat cheap barber fees, scaling physics with length.

### GTA 6 — documented-only, nothing in hand, and no growth
- Zero GTA 6 files in the workspace; no copy, no extractor, no PC release in hand.
- Publicly documented hair physics: strand-based, simulated root to tip, individual strands reacting to movement and wind, separating into locks, colliding with head/shoulders/other strands, self-shadowing, translucent-fibre edge glow in sunlight — seen in Trailer 1 (Lucia's hair flying up), Trailer 2 (hair blowing in wind, captured in-game on a standard PS5), and the 26-minute Extended Look (Aug 27, 2026, in-game on PS5), with Digital Foundry's frame-by-frame analysis confirming it; applies to all characters including NPCs, plus body/arm hair and separate hair/clothing animation layers. Same pipeline gives cloth simulation, muscle/fat deformation, sweat as rolling beads, and over 600,000 animations.
- Grooming instead of growth, two tiers: safehouse mirror is reductive-only (cut shorter, trim beard down, shave off — cannot add length or unlock a style), while barbers/salons are additive and instant (18 salon locations reported; every salon has signature styles plus standard ones; walk in buzzcut, walk out with long hair or a full beard in seconds). Sara's Unisex Salon is Ultimate Edition only and adds signature styles including facial hair for Jason.
- Styles documented: Jason from short fades/crops to longer styles and mullets, facial hair clean-shaven / stubble with lighter or heavier mustache / full beard; Lucia braids, buns, bobs, cornrows, plus wigs; makeup fades over time and washes off when wet.
- Gameplay effect: changing hair changes the physical description police hold (Heat system) but police still know what you are wearing.
- Usable in Bannon: strand hair as the rendering target (via Unreal Groom, not Rockstar code), the reductive-safehouse plus additive-salon split, haircut-as-disguise, and the fallback lesson that instant-salon is a legitimate alternative if growth ever feels like friction. The Bannon growth design itself must be labelled Bannon-original (RDR2 curve plus Witcher freeze rule, rendered with GTA 6-style strand physics).

### Other hair/cloth/physics systems — only real/free sources
- Unreal Groom is Bannon's path: native since UE 4.24, strand-based, Alembic import from Ornatrix/Yeti/XGen, Niagara dynamics, roots bound to the skeletal mesh, physically based hair shading with Deep Opacity Maps; free $0 MetaHuman grooms are publicly listed on Fab/ArtStation (Male 11 sample with Alembic file, Wild Wolf Cut, Nomad Wave Undercut) but none were downloaded.
- Unity: Dynamic-Hair-Bone on GitHub (MIT licence, Verlet plus Position Based Dynamics bone chains, no Rigidbody dependency) is documented-only, not cloned; Magica Cloth 2 Bone Cloth is documented and paid ($25); PhysioBrush Demo is a free Unity demo for painting hair physics zones.
- Blender 5.0.1 is genuinely in hand in the workspace with hair dynamics presets and the Chiang/Principled Hair shader — the only hair-physics tooling actually on disk.
- Cascadeur is not a hair system at all (animation only) and was not cited as one.
- NVIDIA HairWorks is Witcher 3's legacy implementation detail only.

## Growth physics wired into Bannon (linear rate replaced)

- RDR2 decelerating days-per-stage: 2, 2, 4, 8, 12, 20, 20.
- Hair cumulative from bald: buzz 2 days, short 4, medium 8, long 16, very-long 28.
- Beard cumulative from clean-shaven: stubble 2, short 4, medium 8, long 16, very-long STALLED at long-beard — Hair Tonic required: 1 dose x2 = 10 days, 2 doses x4 = 5 days, 3 doses x8 = 3 days for the stalled step; tonic is consumed when the next stage transition completes.
- Growth applies at screen fades only, one increment per fade: advanceDays banks days and changes no stage; applyFade spends at most one hair step + one beard step per fade (100 banked days still buys one step).
- Pomade: barber 5 days, self 2 days.
- Caps unchanged: hair 300 mm, beard 150 mm.
- No GTA 6 growth table exists or was copied — GTA 6 is only the strand-physics rendering bar.

## Beard geometry, re-verified from the files

Fresh scan of 260 GLBs by the wiring lane (not copied): zero meshes/nodes/materials named beard/mustache/goatee in any GLB, zero beard strings in any .mcd — but all 4 fighters have a beard painted into head_color.dds on M_Head, and M_Combinations strand cards (textured only on Enzo).

- Finn Balor 2019: 177 joints, 0 hair joints, M_Hair 9,001 verts 100% J_Head (rigid), M_Head 4,310, M_Combinations 5,932, no beard mesh, no beard joint.
- Big Cass: 175 joints, 0 hair joints, M_Hair 9,277 verts 100% J_Head, M_Head 4,307, M_Combinations 4,650, no beard mesh, no beard joint.
- Elias: 310 joints, 134 hair joints, M_Hair 8,685 verts / 132 distinct influencing joints, M_Head 4,040, M_Combinations 3,988, FA_Comb01 node present (only model), no beard mesh, no beard joint.
- Enzo Amore: 462 joints, 287 hair joints, M_Hair 7,101 verts / 286 distinct influencing joints, M_Head 3,936, M_Combinations 4,647, no beard mesh, no beard joint.
- Correction: the longest 9-node Hair_b14 strand is Elias's, not Enzo's — Enzo's longest is Hair_b157 (5 nodes); Enzo has 158 strands, 49 one-node tufts, 93 two-node tufts; Elias has 19 strands, max depth 10 edges from J_Hair.
- Beard growth uses the real carriers: per-stage head_color variant swap plus M_Combinations card scale/opacity/sway; beard motion is a card tilt capped at 6 degrees because no beard joint exists.
- Owner correction stands as a scope note: the "no beard mesh" finding is for the 4 fighter GLBs + 260 workspace GLBs scanned. The other 80 stock GLBs live in the repo only, not on disk, so they could not be checked — beard geometry there is unverified, not disproven. A separate beard-verification lane was also running in parallel; reconcile against it before shipping.

## What was wired

- Growth brick rewritten to the RDR2 curve + fade banking + tonic + pomade + beard visuals on real geometry; new strand-physics brick (lag-follow, plus length-scaled stiffness/amplitude, wind tilt, impact impulse with 2x gain cap, phone-tier refusal over 150 joints); skeleton_ref_26 + AnimIT mapping file with exact additions for all 421 hair joints (FNV-1a 64 hashes, parents, rest pose — shared skeleton_ref_26.json itself not edited).
- Hair vs Hair keeps the booking refusal (both men 3 mm or more) and gains a 5-step in-ring shaving ceremony, about 3 minutes, once only, after the match resolves.
- Story/Career/Universe persist banked days, fades, cuts and ceremonies; Exhibition reverts them all on session end.
- Witcher freeze rule composed in: named style locks growth; only Clean Shave or an explicit Let It Grow toggle restarts the timer. A concurrent lane edited the shared growth brick four times during wiring (beard zones, Witcher freeze, bald-start audit of 86 book-named characters — 0 never-grows with book evidence); its writes twice left the file briefly broken or half-wired, and the wiring lane completed the composition — exported their functions, made the freezeGrowth calls in cutHair/trimBeard the single freeze trigger, and added tests proving the composed behavior. Final state is green on the wiring lane's last write (01:37 UTC, 28 + 9 tests passing). If the suites fail again with a half-written file, re-run first — the cause is the concurrent write, not the brick.

## Test results

- Growth suite 28 tests passed; physics suite 9 tests passed; existing hair-driver checks on the real Coup De Grace 2 clip still pass.
- Proven in tests: tip lags root after a 90-degree head snap and settles under 1 degree in 3 seconds; 10 m/s wind tilts the settled tip over 5 degrees; a 30-degree impact kick spikes lag over 5 degrees and decays within 3 seconds; buzz lags less than medium, which lags less than very-long; Enzo's 287 joints are refused on phone, Elias's 134 pass.

## What plays headless

The full growth loop, barber/dye/validate-first visits, attire look-locking, Hair vs Hair booking, cut, ceremony, mode persistence split, strand lag/wind/impact on real Elias/Enzo topology, beard-card scale/opacity/sway, and the skeleton_ref/AnimIT mapping table.

## Other industry systems pulled in (separate lane)

Inventory — 21 systems: 6 in hand, 15 documented-only, 0 missing as a status. In hand: Rapier 3D 0.14.0 (tarball on disk, 2,393,596 bytes, sha256 verified, Apache-2.0, not extracted/installed/run), Godot 4.7.2 (75 MB zip, not extracted/run, benchmark/fallback only), Bannon arenaRig/shinobiRig (39 lit renders, 1 shadow spot 1024 map, no SSAO on purpose), three.js (MIT, vendored), CCDIKSolver (MIT, vendored), AnimIT K26 decoder (MIT, vendored; 169 clips decoded, 97 landed). Documented-only: Jolt 5.7.0 (MIT), Unreal Chaos/Cloth/Hair UE 5.8 (UE EULA, free to $1M then 5%), Euphoria/Endorphin (closed, study only, nothing copied), Havok (about $50,000/title reported, do not buy), open ragdoll repos (SIMBICON PD-control idea re-implemented, no repo code copied), Unreal Groom, Unity Cloth, Cascadeur 2026.2 (free tier $0 non-commercial, 300 frames/120 joints cap; Indie $19/mo or $96/yr), Unreal Lumen (mobile-unavailable), Wwise (Indie free under $250K budget), FMOD (Indie free under $200K revenue / $600K budget; paid tiers about $2,000/$6,000/$18,000), MetaSounds (included with UE5), Kokoro-82M TTS (Apache 2.0, no weights in hand), ACE-Step 1.5 (MIT, no weights on disk), Stable Audio 3.0 (Community License, commercial free below $1M with registration + credit, instrumental only, gated download, no weights on disk).

Wired as workspace draft bricks (nothing merged or live), 6 bricks + test file in bannon-industry-systems: registry (21 systems, refuse contract), physics/ragdoll (Rapier adapter interface-only + dependency-free Verlet active ragdoll, PD-motor target kp 520, kd 38, BANNON-DEFINED tuning), cloth/hair (Verlet cloth, 300-particle hero cap, hair as spring cards phone 24 / desktop 48, strand hair refused on phone/desktop), lighting (phone tiers matching arenaRig, SSAO refused on phone ~30-50% frame cost, GTAO desktop-only, baked lightMap/aoMap slots all NOT_BAKED), audio (WebAudio-concept mixer mirroring Wwise/FMOD, 5 buses, RTPC crowdHeat/matchIntensity/dialogueDuck, dialogue ducks music/crowd/ambience by 8 dB, all 6 asset slots start EMPTY and refuse until a real file is registered), animation (16-joint BANNON-DEFINED retarget map, real 175-joint 2K26 map still TBD, pose retargeting, root-motion extraction, two-bone IK). Tests: all 7 files node --check clean (node v24.22.1), all 16 headless tests passed, exit 0.

## Still blocked, in plain words

- No RDR2 files — there is no copy of Red Dead Redemption 2 in this workspace and no archive-extraction tooling, so getting the real internal hair tables would need buying and installing the PC game and extracting its archives, which has not been done and no one has approved.
- No Witcher 3 files — there is no copy of The Witcher 3 and no REDengine modding tooling, so inspecting the real beard-stage files would need the PC game plus its mod tools, not done and not approved.
- No GTA 6 files — GTA 6 is a closed console-first Rockstar game with encrypted proprietary archives, no public extractor, and no copy in this workspace; and even if files were obtained, Rockstar confirmed there is no growth system in the game, so there is no growth table to extract under any circumstances.
- Two numbers stay best-available rather than studio-confirmed: Witcher 3's 4-days-per-stage rate and RDR2's exact 6-vs-7 beard stall boundary.
- No free groom has been downloaded or fitted to a Bannon wrestler head, and no phone/PWA performance check has been done on strand hair (400k–800k edges per groom is heavy for a phone).
- Per-stage beard variants — zero exist in hand, each fighter has only their own default head_color, so the variants must be authored per fighter before beard growth is visible in-game.
- skeleton_ref_26.json still has zero hair joints and was not edited — the exact additions are in the mapping file, but somebody still has to append them with the K26Decode tooling and re-run the FK checks; until then no clip can ever carry a Hair_* track and hair motion stays procedural.
- No in-engine render yet — the driver returns joint quats headless and nobody has plugged it into Unreal or the phone PWA. On phone Enzo is cards-only until a LOD/cull step exists.
- The other 80 stock GLBs live in the repo only, not on disk, so they could not be checked for beard geometry.
- Barber prices are still missing — no currency values in hand.
- Rapier runtime: tarball verified but not extracted, installed, or run; needs a build-machine step with an explicit go-ahead. Unreal lane: no UE project exists and no machine here can run the UE editor. Jolt/open ragdoll repos not cloned. Cascadeur not installed. Wwise/FMOD neither installed nor registered (free Indie tier registration is an owner/account step). Kokoro/ACE-Step/Stable Audio not installed, no weights on disk; Stable Audio's gated download needs the owner's account action. No baked lightmap/AO map exists for any arena. Real 175-joint retarget map still TBD. Nothing in this lane was pushed to git, merged, or landed on the playable build; landing is a separate PR step.

## Records

- Master record: bannon-hair-growth-physics-rdr2-witcher-gta6.md (this file)
- Sources: bannon-hair-physics-sources.md
- Wiring: bannon-hair-physics-wiring.md, scan bannon-hair-physics-scan.txt, bricks/tests in bannon-hair-growth-bricks/ (bannon-hair-growth.js + test, bannon-hair-physics.js + test, bannon-hair-physics-mapping.json)
- Other systems: bannon-industry-systems-pullin.md, bricks in bannon-industry-systems/
