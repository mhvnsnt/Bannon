# Bannon — What Else Needs To Be Fully Put Together Just Like WWE 2K26 Code

Owner, 2026-11-22: "What else about the game needs to be fully put together just like the WWE 2K26 code? Go do that."

Synthesised from four audit lanes, all completed 2026-11-22 ~22:02–22:06 ET:
- Ring/arena: [bannon-put-together-ring-arena.md](sandbox://workspace/bannon-put-together-ring-arena.md) + checker [bannon-put-together-ring-arena-check.py](sandbox://workspace/bannon-put-together-ring-arena-check.py) (16 pass, 2 fail) + draft patch [bannon-put-together-ring-arena-brick.patch](sandbox://workspace/bannon-put-together-ring-arena-brick.patch)
- Fighters/animations: [bannon-put-together-fighters-animations.md](sandbox://workspace/bannon-put-together-fighters-animations.md)
- Matches/modes/menus/shows: [bannon-put-together-matches-modes.md](sandbox://workspace/bannon-put-together-matches-modes.md)
- Weapons/cages/physics/camera/deploy: [bannon-put-together-physics-deploy.md](sandbox://workspace/bannon-put-together-physics-deploy.md)

Method: GitHub read tools on `mhvnsnt/Bannon` at main head `eb352e4` + open PRs, fresh AABB/bone measurements of the workspace 2K26 GLBs, re-parsed wiring JSONs and weapon GLBs. No repo code was pushed, appended, converted, or extracted in these lanes — no checkout, no `gh` auth, no `/data/2k`, no live browser in this sandbox. Fixes are drafts / exact VM run sheets unless stated otherwise.

## Headline verdict

Almost nothing in Bannon is put together like 2K26 yet, in the game the owner plays. Only two things are:
1. The 2K26 ring-kit geometry itself (17 GLBs), correctly assembled on main — see §1.
2. One live clip, the chop, motion 4662 'Reach – Chop' (PR #353).

Everything else — fighters, animations, match types, modes, menus, shows, weapons, cages, physics, camera, crowd, deploy/phone — is data-only, definition-only, draft-brick-only, extract-pending, or unverified in the live build. Scores: content ~10%, structure 12/28 systems, **0/28 systems at score 2** (values decoded + wired + playable), 16/28 at 0. **0% appended to `BANNON_v150.html`.**

Record correction: open PRs now 23 (not 28). Main `eb352e4`; `muse/web-upgrade` head now `2ce41ce0` (~20 merges ahead of main). PRs #352, #128, #117, #142, #264, #384, #385, #390 are merged, not open. PR #376 is merged into web-upgrade. #130/#147 are no longer stacked on merged bases — Mars review is their only gate.

Owner decisions recorded during these lanes (from MEMORY.md, 2026-11-22): hex scale **×1.0 true scale, shrink gameplay rect to hex bbox (5.486 × 4.752 m)** — actual games do not inflate a ring to 31.5 ft. Gap-list item 5 **APPROVED: JCW Lunacy → NETFED, GM Construct → PROVING GROUND, Nuketown → SANDLOT — free-only** (Nuketown is paid $10/mo Patreon — do not pay; closest free equivalent). Sources traced: GM Construct + JCW Lunacy are community 2K26 mod packs (not WWE, not books); Nuketown is a paid community mod arena; the arrows were Bannon's own parallel-mapping table, not a WWE/book file.

## 1. Ring / arena — the 2K26 kit itself is correct, everything around it is not

**Correct on main — do not re-fix:** mat 5.959² / top 1.067 m, posts ±2.943 m (classic post authored at its corner, rotated only), turnbuckles/covers only `position.y` + `rotation.y` (bone01 −2.903/2.902 confirmed), rope bones ±2.496 exactly = `ROPE_SPAN_HALF` with identity `_root` (posing works), fabric apron centred (brick ±2.97 correct), LED apron authored at x −3.03 (rotation-only correct), tron placed raw at z −34. Rope heights 0.46/0.91/1.37 m are derived, not measured — the brick says so.

**G1 (NEW, worst after steps): barricade `full_a`/`full_b` are flat diagonal strips** (38/40 tris, x −3.54..+6.05, z −8.48..+8.65), but the brick offers them as full barricade-ring variants and claims each variant GLB is a full ring. Picking one replaces the ring with a diagonal strip. **Fixed here as a draft patch** (modern-only) — see the `.patch` file above.

**G2 (NEW): barricade line constants are rounded** — brick says 6.2/8.6/−8.5, GLB AABB is ±6.219/+8.802/−8.559, so front triggers fire 0.20 m inside the visual barricade; the corner-remap formula puts a remapped corner ~3.5 m outside the visual 45° chamfer (|x|+|z| ≈ 9.9). **Fixed in the same draft patch.**

**G3/G4: steps are fixed on a branch, absent/wrong everywhere else.** Main's `BANNON_RING_2K.html` has zero `stairs` matches — no steps at all. PR #369 (two stairs at (+3.044, 0, ±3.044), yaw 45°/135°) merged to `muse/web-upgrade` only, never to main; the old live placement was one set at (−1.5, 0, 3.46), 4.56 m off. The UE builder still uses the old formula and PR #369 never touched it.

**G5–G7: the UE builder builds a different ring.** Mat 670.6²/top 101.6 (vs 595.9/106.7), posts ±342.9, Ø15.2, 152 above mat (vs ±294.3/Ø24.6/139.8), ropes 609.6 long through the posts (vs 499.2 span terminating in pads), pads are 20×20×28 bars (vs 42.7 plates + covers), barricade is a square at 5.79 m all sides with rounded corners and an invented ramp gap (vs rectangle 6.219×8.802/−8.559, chamfered, **closed** — measured per-mesh, no gap), tron is 16.76×7.62 hung 5.22 m up (vs GLB 19.544×5.954 floor-standing, bottom 0.267 m). Exact edit spec in the ring/arena report; not applied (UE uncompiled, no checkout here).

**G8: stage axis −Z (web kit/crowd) vs −X (UE) still unresolved** — blocks every side-dependent placement; needs one written decision verified in the live frame.

**G9: crowd floor seats start at r 5.0 m, inside the barricade line** — crowd sits between ring and barricade. FIX 3 still unverifiable in the live 5.6 MB HTML.

**G10: announce table exists nowhere in the web 2K path** (UE has only a plain 240×75×76 cube, cover never placed); PropsSet census for props 6/7 never run; .mcd meshes unextracted. Exact VM step in the report.

**G11/G12: six/eight-sided + Face Club unwired** — PR #389 open, 7 GLBs never pushed to the repo (VM git push owed), hex scale settled ×1.0 per the code audit, cage fence 2.40 m vs 1.753 m spec, GLBs bake one staircase vs two; Shinobi reskin blocked on a fresh plain-words owner go-ahead.

**G13: no assembly self-check on main** — the 322-check harness exists only on the PR #369/web-upgrade line; the old harness passed 304/304 while steps were 4.56 m off. The workspace checker is the stopgap; port it to `tools/harness/` when the harness lands.

G14/G15 are labelled opens (WWE textures on fabric aprons/covers; invisible barricade-break animation).

## 2. Fighters / animations — one clip live, and a fighter gap on top of the clip gap

**Headline, re-verified live on main `eb352e4`:** exactly one 2K26 clip plays as an attack in a live match — the chop, motion 4662, 138f/73 tracks, via `BANNON_K26`/`K26_AUTO` (PR #353). The stance is frame 0 of that same chop. Everything else a fighter does is procedural engine/physics, not a 2K26 clip.

**Biggest new finding — a fighter gap, not a clip gap:** open PR #388 puts 587 fighters on the roster, but 894 of 936 models are Tier-4 gated, model-less fighters fight on one shared archetype body with a stand-in look, and their real 2K26 moves are indexed but NOT pinned into `roster_movesets`. Plus PR #390 (merged to `web-upgrade`): Cody Callahan wired on 3 Tripo AI models with "no real moveset yet." Almost no fighter fights on their own 2K26 rig with their own 2K26 moves.

**18 gaps, each with broken / what 2K26 does / fix / exact VM step in the lane report:**
1/97 clips live; no locomotion (frame 0 of a chop); 4,779/4,829 clips undecoded; paired moves don't exist — repo-scoped search proves no runtime code reads `J_Opponent`/`J_Dock`/`J_FootIK` (only docs + hash tables); no clip-driven impact timing; seam #130 still open; dive gap (`poseDive` procedural, Frog Splash data-only) and submission gap (no `poseHold`/`poseSub` at all); skin weights truncated 4-of-16 with only Cody/Punk/AJ/Flair re-converted; twist helpers undriven (no driver code anywhere); pose ledger only for 2K bodies (non-2K bodies still crush: foot 0.52–0.70 m, hips 1.18 m on clip end); two clip universes that don't cross (2K26 clips only on J_ bodies, 973-clip bank only on Mixamo — no J_→Mixamo retarget); 2K26 root motion unwired (#148 is 2K19-only); `skeleton_ref_26.json` not vendored; fingers/face/props channels unverified; active ragdoll not built (Rapier pinned 0.14.0); merge queue blocked by Mars reviews + main behind web-upgrade + CI down/Pages frozen.

**Unresolved contradiction to check first on the VM:** the fixed converter may top out at 8 influences (`yobj2glb` writes max `JOINTS_0`+`JOINTS_1`) vs HCW's "16 influences" — count the sets on a re-converted GLB before running the wave. Euler fix done (158 skeletons), not owed.

## 3. Matches / modes / menus / shows — 0% appended

**Match types:** native engine has only `standard`/`hardcore`; wiring JSON re-parsed: 33 types, 33 unique ids — **4 live as 1v1** (Singles, Submission, Falls Count Anywhere, Extreme Rules), **29 simulated**; 18 definition-default / 15 `rulesPending2k26`. Per-type rule values for all 33 live in one undecoded file, `MatchCreatorTables.jsfb` (73,280 B, Tier 0). Plus 65 total types (33 + 30 additional incl. 8 unnamed MyGM types — do not guess names), 63 not fully built.

**Win conditions/minigames:** 11 of 15 win checks and 9 of 11 minigames are names only. Draft logic exists in `BANNON_MATCH_ENGINES.html` (multi-man, entry-queue ×4 skins, object-win grab/trap/break, LMS/Iron Man/First Blood/finisher checks) — sim-only until the live `playMatch` tick hook lands.

**Cages:** Chamber/HIAC/TLC `.cak`s in hand, unextracted; steel cage stock-only; no HIAC minigame exists in 2K26 (win is plain pin/sub — do not invent one). Octagon cage built but unwired, fence 2.40 m vs spec 1.753 m.

**MITB:** holder/cash-in drafted (refuses while eligibility undecided); tiny files (112 B + 84 B) undecoded; briefcase geometry unextracted — extract, do not model one.

**Menus:** 8,073 UI paths, 83 screens, **only `CAS_Screens.jsfb` ever parsed**; main menu 48 tiles vs 31 mapped; HUD is a 2K26 two-meter layout on a 1-momentum engine (second meter is build-only); Options stored-only rows (blood, cameraShake, hardcore, graphicsQuality) have no engine consumer.

**Shows/Universe/Island:** 12/28 at score 1, 0 at 2; Wizard/Draft/Watch Show don't exist (build-only after UniverseData decode); Island 408 `.jsfb` decoded but Sdb encrypted = no dialogue words, Story_* files have no source; 7 weekly shows defined, **0 shipped**; 10 brands have no weekly show name (in the books per owner — search the book/TXT files, do not ask). Deploy-tree lists out of parity (`WHOLE_DIRS` still just 2 dirs at web-upgrade head `3e65f2ab`).

**Story Mode:** does not exist — no `StoryMaster`, no chapter files; only 3 Book 1 matches named in summaries, rest is TXT-GREP; Book 7 is a gap, not a book; owner questions listed (Life in Limbo rules, Zero Point's death, 4-vs-7 gatekeepers, Tower identity, 50-person WarGames). Renamed from Showcase per owner 2026-11-22; rewrite better than the Gemini-written books like a real writer, do not change the story, flag anything that sounds too AI.

## 4. Weapons / cages / physics / camera / deploy / phone

**Weapons — NOT put together.** 13 `.mcd` meshes converted to GLB in the workspace only (re-verified in two lanes: **470,729 tris, 24,107,724 B** — `INVENTORY.md`'s "20,543,216 B" total is wrong by 3,564,508 B), WebPs done 64/64 (deduped 24.5 MB), per-GLB AABBs measured — but **not in the repo, not wired, not decimated**. Cone (142,433 tris) + door (146,073) = 61% of the set. Stock 2K26 weapons (12 slots: chair/table/ladder/kendo/sledge/bat/barbwire bat/shovel/steps/announce desk/crate/box) are data entries only; briefcase + belt geometry (2.3 GB, bf01/02/03) unextracted. PropConfig: 5 decoded JSON, 5 `.jsfb`-only, 3 none. DUST hammer + flash grenade have no stock equivalent (free Patreon attachment, needs logged-in browser fetch). Phone targets set in the report (470,729 → ~88k), with exact VM landing steps (branch `muse/weapons-2k26-mcd`, VM git-push binaries, both deploy lists).

**Cages — 0 GLBs exist.** Chamber (Rev `.cak` 532,799,912 B, slot 183), HIAC (75,634,723 B, slot 905), TLC (148,970,023 B, slot 888, RAR5 — VM needs `unrar`) all extract-pending; steel cage has no file (bakedfile check first). OG Chamber zip is dead HTML — do not re-attempt. Rule values pending A1 `MatchCreatorTables.jsfb` decode. Hex/octagon GLBs are built but below bar: 0 textures, 0 joints, hex ~0.9 m too wide and +0.09 m off-centre, octagon fence 2.40 m vs spec 1.753 m, mat 91.4 → 106.7 cm fix noted. PR #389 (N-sided wiring) is open, awaiting Mars review, GLBs not in it.

**Physics/colliders — partly built, key breaks.** Rapier pinned 0.14.0 (do NOT bump; unused features: soft bodies, snapshotting, determinism, joint constraints). `buildRingModel` bakes trimesh from *every* mesh in `arenaGroup` ignoring visibility, skips InstancedMesh and `rope_*`; rope collision is 12 Rapier chains (7 dynamic + 2 fixed nodes each), visual rope is a 25-bone skinned span. Barricade break/tilt animation is **invisible** — it plays on removed procedural geometry; real barricade break physics is still owed. No Rapier weapon bodies (only AABBs); CPW throw/place/break verbs are draft-brick logic only. Active-ragdoll conflict flagged: CPW-study rejection vs owner euphoria-layer direction — ragdoll dial A/B + escape system are owner calls, do not silently reverse.

**Camera — NOT put together.** Live presets unverified (5.6 MB game HTML unreadable/unindexed); hex/oct scale factors are arithmetic only (oct ×1.178, hex ×0.744, hex×1.75 ×1.301/1.302 — rounding discrepancy proves neither was read live). 2K26's `director2_wwe.iff` (1.78 MB) and GhostWriter (22 files, incl. `CameraPresets`) both score 0/missing. Far crowd still too close after PR #354's wedge fix; floor seats at r 5.0 m sit *inside* the barricade line. Stage-axis conflict (−Z vs −X) unresolved and blocks any placement change. Hex scale settled ×1.0 per the code audit.

**Crowd/deploy/phone.** FIX 3 (~110 tris/fan) unverified in the live brick; Wave 5's 198k matches no measured crowd; no impostor code exists; ≤30k target not achievable by impostors alone. `WHOLE_DIRS` at `eb352e4` is still just `["assets/moves/clips","assets/mocap"]` — kit/weapons/cages dirs in neither list. Fresh `phone_play` census blocked (needs VM checkout + Playwright; no `report.json`; main/web-upgrade ~20 merges diverged). CI/Pages frozen (run #213, 2026-10-14). Merged ≠ live: PRs #169/#170/#174/#178/#186/#188/#196 merged but bricks never appended; Show/Universe/Island 0/28 at score 2.

**Caveats:** Optimizer floors are measured, not targets: rope simplify stops at 980/span and barricade at 35,551 at error 0.001 — the 400/span and 8,000 targets are unproven. The 323k+233k+198k = 754k split does not sum to the 617k Wave 5 total; do not allocate from it.

## What was fixed here vs what is still VM-only

**Fixed here:**
- Ring/arena draft patch for G1/G2 (barricade strip variants + rounded barricade-line constants) — [bannon-put-together-ring-arena-brick.patch](sandbox://workspace/bannon-put-together-ring-arena-brick.patch), modern-only.
- Ring/arena checker that re-measures GLBs vs brick constants (16 pass, 2 fail) — [bannon-put-together-ring-arena-check.py](sandbox://workspace/bannon-put-together-ring-arena-check.py).
- Weapon GLB totals re-verified on disk in two lanes (470,729 tris / 24,107,724 B); ready-to-apply deploy patch in §9 of the physics/deploy report (adds kit/weapons/cages/rings/phone dirs to both lists — verify against PR #389 before landing to avoid double-adding the rings line); per-weapon phone decimation targets with exact commands.
- Match-type wiring JSON, weapon GLBs, and all 4 draft bricks re-checked (`node --check` clean).
- Record corrections: open PRs 23, merged PRs listed above, weapon total corrected, Euler fix done.

**Still VM-only / blocked:**
- No repo clone/`gh` auth, no `/data/2k`, no live browser (camera read needs a browser-capable agent), no CAK extraction (Aurora absent + execution-risk hold needs direct user confirmation), no DUST/Mega/Sketchfab pulls, no `phone_play` census.
- Ordered VM run sheet (from the matches/modes report §11): **P0** A1 Tier 0 decode (~1.1 MB, branch `muse/tier0-bf02-decodes`) → **P1** weapons landing (GLBs already exist — copy, don't re-convert; decimate 0046/4412 first) → **P2** cages Rev→HIAC→TLC → **P3** MITB → **P4** merges (#387→#389→#388→#198→#148→#130→#147) then **the append** (`append_bricks.py` ×3 on `muse/web-upgrade`, deploy-tree fix in both lists, `phone_play` census) — first batch that moves live % off 0% → **P5** live match engines (prove 4, then 8, then 30) → **P6** shows/Universe/Island/Story Mode → **P7** "what else" batches.
- Also VM-only: apply the G1/G2 patch, merge `muse/web-upgrade` to main (PR #369 steps + ~20 merges), settle the stage axis, UE ring rework, announce-table .mcd extraction, PR #389 GLB push, weapons + TNA pieces git push, Tier 0 / Sdb / 4,779-clip decodes, TNA PHM topology, Face Club Shinobi reskin (needs a fresh plain-words owner go-ahead for that lane's flagged content).

## Open owner decisions (do not guess)

Hex scale is settled (×1.0). Remaining: 10 weekly show names (in the books — search, do not ask); Life in Limbo / Tag Match of Isolation rules; Zero Point's death (real/worked/kayfabe); 4-vs-7 gatekeepers; Tower vs Tower of Babel; War Games team split/entry/win + 50 live-vs-sim; Book 7 existence; ragdoll dial A vs B + escape system pick-one; repo public vs self-hosted runner (owner: whatever keeps CI/runners going); ChucketCharls64 mod ($5/mo — get as close as possible without buying, owner may buy); Cascadeur $96/yr and CPW $14.99 (neither bought, need owner's word); Face Club → Shinobi Island reskin go-ahead (fresh, per-lane).
