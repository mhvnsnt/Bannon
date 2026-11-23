# Tarzanian Devil — guest star from JCW Lunacy (BOTH arenas kept)

Owner order 2026-11-22, plus owner clarification 2026-11-22: YES rebrand JCW Lunacy → NETFED, AND keep the ORIGINAL JCW Lunacy arena as well — both versions, the rebrand does NOT replace the original. Tarzanian Devil is a guest star — he said he wanted to be in the game before the owner even saw him on JCW.

## Answer in one line

YES, he is already in Bannon — canon roster wrestler, wired, with a model and two mapped moves. NO, he is not in Western Heart (0 hits). He was NOT yet linked to JCW Lunacy as a guest star, and there was NO guest-star mechanism in the repo — this record + wiring creates it. Both arenas are now specced as separate entries: original JCW Lunacy (guest, JCW branding kept) and NETFED (rebrand, JCW branding stripped).

## 1. Is he in Bannon yet? YES

- Roster entry, identical in roster.json, src/data/roster.json, docs/lane-records/we-theme/roster.json: id tarzanian_devil, name Tarzanian Devil, dna TARZANIAN_DEVIL_V1, role Wrestler, status canon, canon_name Tarzanian Devil, group Agents of Chaos.
- Bio: "A masked jungle free spirit with no plan and no brakes — stiff chops one moment, a blind dive off the top the next."
- HUD: "TARZANIAN DEVIL · The Feral One". Selectable since 2026-08-01 (roster 120 → 121).
- Wired evidence: docs/model-mapping/mapping_roster.json status WIRED, default_rigged true, n_attires 1; docs/model-mapping/roster-completeness/ROSTER_GAP_LIST.md "IN V2, wired in integration"; roster_movesets.json 121 characters includes him; harness checks require ROSTER_ALL to include TARZANIAN_DEVIL; tools/harness/play_and_record.cjs uses him as the example P1 vs VIPER.
- Western Heart: search_code "Tarzanian repo:mhvnsnt/western-heart" = 0. Not in Western Heart.
- Source: AshLanev2 — the owner's own private repo mhvnsnt/AshLanev2 (created 2026-10-04), NOT a commercial game. In Bannon it is a source-game/origin label.

## 2. Real profile (CLAUDE.md, 2026-08-01, researched — do not re-derive)

- Real name Tarzan Duran; billed 5'9" / 196 lb; debut 2016; trained by John Rambo and Joel Maximo.
- Works GCW / MLW / JCW / Reality of Wrestling. Lucha-based deathmatch, "insanely agile for his size", stiff chops into aerial assaults, high pain tolerance, bleeds, heel chaos (profile includes stabbing a champion with a knife mid-match).
- HALF MASK, NOT facepaint — separate geometry, hard edge along cheek/jaw, sculpted horn standing proud, bare skin behind it. (Roster bio says "masked" — the CLAUDE.md correction stands.)
- "TARZANIAN DEVIL" is one of his own ring names.
- Weapon of choice: steel chair + kendo stick (documented; CLAUDE.md says "Wired, not random pickups" — no separate weapons-wiring file naming him was found; that claim rests on CLAUDE.md alone).
- Stats conflict — owner call: roster.json placeholders (hp 8600, speed 124, strength 86, poise 85, physicsScale 1.01, target_height_m 1.9; stats_source: "tune before treating as final") vs CLAUDE.md hand-written (LUCHA, cruiserweight, speed 1.20 AND power 1.10, chin HIGH 108). Billed 5'9" (1.75 m) also conflicts with target_height_m 1.9.
- INVENTED, do NOT bank: "TARZAN SCALE" and "SONIC BATTERY COUNTER" — appear in NO source (GTS wiki, cagematch, PPW, smacktalks). Left out.

## 3. Model + attires — 1 in hand, NOT a couple

- Wired model: assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb, label "Attire 2", source AshLanev2 public/models/cast/TARZANIAN_DEVIL_attire2.glb, measured 0.98 m, rig 2 skins x 52 joints Mixamo-style, rigged, scale 1.939, 9.6 MB, src sha256 fb0e08c1f380, no embedded animations. Default model + model_attires ring1 only.
- Import log: exactly ONE Tarzanian row. attire02 search = 0 hits. Mapping n_attires = 1. Cosmetic attires list in roster: exactly 1 (Default, #b8863b / #cc2200).
- GAP: owner remembers "a couple attires". The repo holds ONE. A second attire is MISSING — owner call: supply the second attire file, or confirm Attire 2 is the only one.
- Model health: GLB was internally inconsistent (bind mesh 0.980 m vs skeleton 1.898 m, ratio 1.936) — fixed 2026-08-01 by tools/model_diag/rescale_mesh.cjs; yaw was NOT wrong (shoulder axis Z, same as BANNON_rigged). skinqa p95 0.1089 after rescale — WEAK (threshold 0.12), weakest passing rig shipped; 9.5 MB / 164k tris, largest in a roster whose median is 3.7 MB; texture optimisation refused him (null sampler in gltf-transform).
- Legacy/repair intermediates under assets/models/ (NOT attires): TARZANIAN_DEVIL_skinned (58 joints, 12,383 verts; repaired p95 0.0182, spikes 243), TARZANIAN_DEVIL_dec (0 joints, rigid), TARZANIAN_DEVIL_dec_rig28 (unwired intermediate), TARZANIAN_DEVIL_dec_repaired (78,513 verts, p95 0.0251). Tension in repo as written: RIG_PIPELINE_STATUS.md says the skinned legacy is HELD (no same-mesh repaired counterpart) even though a repaired GLB exists in QA — not resolved here.

## 4. Moveset + mocap — 2 moves wired at score 100, 2 signatures missing

Index total: 212 clips in assets/moves/clips/index.json. Engine map: assets/moves/combat_clip_map.json (140 moves, 129 mapped, generated 2026-11-19).

- FINISHER — JUNGLE JUICE, score 100. Clip assets/moves/clips/JUNGLE_JUICE.json (dur 2.1498 s, 32 keys, 14 bones, 53,742 B, coverage 50/66, 0.758) + __RECV (dur 0.9591 s, 32 keys, 14 bones, 53,709 B, coverage 18/66, 0.273, lowCoverage TRUE). Mechanic read off the owner's tape: reverse cravate, opponent hooked BEHIND him, flipped over the shoulder to the front, arriving inverted, spiked head-first with a SIT-OUT finish — a sit-out impaler DDT. Source video c3bf291a-Edited_20260801_104320.mp4 (owner's tape — filename only, file NOT in repo). CLAUDE.md moveset section quotes stale 114/131 and 58/131; current index 50/66 and 18/66 is post video_to_clip window-fix. CLAUDE.md profile section also flags: mechanic not documented anywhere reachable; delivery shape in the file is ours.
- SIGNATURE — TIGER FEINT KICK, score 100. Clip assets/moves/clips/TIGER_FEINT_KICK.json (dur 4.2167 s, 28 keys, 14 bones, 47,066 B, src "owner capture") + __RECV (dur 4.7186 s, 28 keys, 14 bones, 47,100 B — receiver half ~0.5 s longer). Owner captured it himself and performed the delivery. Map entry "TIGER FEINT KICK · DRAPED", limb RIGHT KICK, traj SPINNING, src "owner capture (exact move)". Previously auto-mapped to a generic Hurricane Kick substitute (score 17); now exact at 100.
- SIGNATURE — WILD SWANTON: MISSING. Documented name only ("rapid, loose, reckless — speed over form"). No clip file, no engine mapping.
- SIGNATURE — MISDIRECTION RANA: MISSING. Documented name only ("tilt-a-whirl rana that lands into a CROSSBODY instead of a pin"). No clip file, no engine mapping, 0 repo hits. Do NOT conflate with TZ_TILT_WHIRL_SLAM.
- Extra clips in hand: TZ_SCOOP_SLAM + __RECV, TZ_TILT_WHIRL_SLAM + __RECV (source video 1978662832884143.mp4, 17 s reel — file NOT in repo). Attacker halves still buggy whole-video capture (17.4333 s, 59/524, 0.113, lowCoverage true); receiver halves clean (Scoop 2.80 s, 83/85, 0.976; Tilt Whirl 1.80 s, 46/60, 0.767). TZ_TILT_WHIRL_SLAM is the example move in tools/mocap/move_sheet.py.
- Rule: a signature and a finisher are ALWAYS different moves (verified in-engine, sigVsFin true).
- Playable, not demo-only: both mapped moves are live button-press combat-table moves. Playtest server logs (docs/evidence/vm-sweep-2026-11-21/) show HTTP 200 GETs for TIGER_FEINT_KICK.json.jgz and __RECV during playtest sessions. Playback-speed fix measured: JUNGLE_JUICE 3.9x → 1.00x, TIGER_FEINT_KICK 7.7x → 1.91x (old attackPhase bug stretched captures).
- Verification caveat: docs/lane-records/sweep-verify-canon/kept-unverified.txt lists TIGER_FEINT_KICK__RECV.json and JUNGLE_JUICE__RECV.json as "basename matched repo but content differs — NOT verified" against a lane copy — about a lane copy differing, not about the repo files being absent.

## 5. Videos — Instagram URL only; NO TikTok, NO Facebook, NO downloaded videos

- Instagram profile: https://www.instagram.com/tarzanian_devil/ — in repo ONLY as a docstring example in tools/mocap/scrape_clips.py. Not a banked video list.
- YouTube search: ytsearch8:Tarzan Duran wrestling — query string only in CLAUDE.md; measured 8 real matches, flagged [long] (full matches, trim spots with video_to_clip --start/--end). Titles/URLs NOT stored in repo; no manifest exists.
- TikTok: NO TikTok URL, handle, or video for him in the repo. Facebook: NO Facebook profile, post, or video URL for him in the repo. Both appear only as generic platform support in scrape_clips.py / CLAUDE.md.
- Downloaded videos in repo: NONE. assets/mocap/social/<CHAR>/ is GITIGNORED by design; no social/ dir and no Tarzanian video files in repo.
- Tooling (all exist): tools/mocap/scrape_clips.py (yt-dlp per-character scraper; scrape → LOOK AT IT → video_to_clip → bake → map → in game; profile listings need owner's logged-in session cookies in .claude/social/, gitignored; --consent provenance note per character), tools/mocap/segment_match.py (autonomous segmentation, verified on Jungle Juice tape: exactly ONE move 1.59–3.74 s, INV+AIR+CON, score 4.20), tools/mocap/move_sheet.py, tools/research/social_find.cjs (measured example is randy.christie.50, NOT Tarzanian Devil — do not attribute).
- Consent: no --consent value and no manifest.json for him in the repo. Owner-captured Tiger Feint Kick + owner's Jungle Juice tape are owner-supplied, but that is not a written consent record.

## 6. JCW Lunacy arena — exact contents (downloaded batch)

Zip: bannon-mods/mega-batch-2026-11-22/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip, 2,154,564,170 B, sha256 first 12 f40bfaaf1260, 11 entries, 2,240,327,780 B uncompressed.

- Arena Profiles/JCW LUNACY_.arenaprofile — 536 B, slot EMPTY/unslotted, template SMALL VENUE, name JCW LUNACY, menu image 12, announcer DISABLED, logo NONE, show MAIN EVENT, venue NORMAL, era NONE.
- Arena Props/9501_Faygo_Cola_Can.propmaps — 168 B (Faygo Cola Can = 2K26 Beer Can prop retextured).
- Arena Props/ICP_Juggalo_Hatchet.propmaps — 168 B (free CGTrader model with bloodstains added).
- T-MAX_ARENAS_JCW_and_KAOS.cak — 2,235,624,485 B. ALSO contains a SECOND arena, KAOS — unexamined, owner decision owed (ship / drop / separate).
- Violent J - Fight Club - cut intro.wem — 4,694,950 B (theme; in 2K26 via Tribute Add Theme, Star Name "JCW LUNACY theme").
- ReadMe.md (3,604 B), INSTALLATION INSTRUCTIONS.md (2,717 B), NOTE FOR MODDERS.txt (1,152 B, v1.0, free Blender improvements invited, credit required, no Patreon paywalls).
- ReadMe facts: retexture of the in-game Los Angeles Wrestling LA_Hall arena, modelled on the real JCW Arena (Harpos Concert Theater, Detroit, Michigan). Custom Havok: climbable stage, merch table, elevated hardcam-side floor, bar area, ladder to a second floor, climbable minitron entrance; rebuilt exterior "Stadium" area from primitive shapes. Best in single-player NoDQ matches with third-person camera. Also replaces Standard Referee 3 with JCW referee "Jeff the Ref". ShowAssets: intro/transition cut from a JCW Lunacy YouTube episode (DaVinci Resolve); Location, Nameplate, Universe Mode Background, Matchup, Replay, Results graphics; intro replaces cav_207.bk2 inside the CAK.
- JCW = real-world Juggalo Championship Wrestling, NOT a Bannon book promotion.

## 7. BOTH arenas — the wiring (new in this task)

Guest-star definition (first in repo — no guest mechanism existed before): a wrestler whose home promotion is outside the Bannon 17 canon brands, bookable as a guest in Bannon shows. Tarzanian Devil: home promotion JCW, home arena jcw_lunacy, may appear in jcw_lunacy, netfed, exhibition, story-mode guest spot. He is NOT a NETFED roster member — NETFED is the rebrand of his home arena, not his promotion.

### Arena 1 — jcw_lunacy (ORIGINAL, guest arena, JCW branding kept)

- Display "JCW LUNACY", show MAIN EVENT, announcer DISABLED, template SMALL VENUE.
- Current status: choosable in code (one of the 37 real .arenaprofile presets; Create-An-Arena picker + Create-A-Show editor; kill switch localStorage bannon_2k26_arenas = '0', falls back to BUC) — but geometry is PROCEDURAL STAND-IN only, no JCW GLB in hand, .cak not extracted.
- Propset: propsets/jcw_lunacy.propset.json (128 points, 0–19 Bannon-authored generic defaults; does NOT contain the two JCW propmaps).
- Branding rule: keep ALL JCW/Juggalo branding as-is. Nothing stripped.

### Arena 2 — netfed (REBRAND, second arena, JCW branding stripped)

- Display "NetFed — Gone Viral", brand NETFED, tagline GONE VIRAL, accent #2980f0, Warehouse, FourSided 18 ft ring, announcer DISABLED kept (fits an indie streamed show).
- Palette #2980f0 / #2980f0 / #2c2420 / #2980f0 / #2980f0. Logo swaps from bannon-branding/netfed/* (mat 03, apron 04/05/06, tron 11, barricade 14, stage 13). Name swap JCW LUNACY → NETFED.
- Status: mapping merged (PR #392, muse/web-upgrade — src/data/arena_reskin.ts netfed, 6 → 9 targets; default branch still has only the six originals). PR #392 changed ONLY docs/ARENA_MAP_WWE.md, src/data/arena_reskin.ts, CHECKPOINT.md — no geometry, no logo art. Arena JSON (bannon-gap5/arenas/netfed.json) and show profile (bannon-gap5/shows/netfed.showprofile) are workspace drafts only, NOT landed. NOT yet selectable as an arena. Verification pending: catalog-harness before/after screenshots + grep-check no WWE/JCW string or logo texture ships.
- TBDs (owner or books): NetFed weekly show name/day, GM, participants, match table, divisions, power rankings — all TBD in netfed.showprofile; no book weekly exists (GAP).
- Geometry: SHARED with jcw_lunacy once extracted; reskin is branding + palette + name only. Until then, procedural stand-in too.

### Collision fixed by this wiring

The choosable bricks previously conflated them: creator_picker_data.json listed ONE entry, displayName "JCW LUNACY", brand NETFED, arenaId "profile_None" — and GM Construct shared the same profile_None id. This wiring gives each arena its own distinct arenaId (jcw_lunacy, netfed) and two separate picker entries, never one overwriting the other.

## 8. Files built in this task (workspace-ready, NOT landed)

- bannon-tarzanian-devil/TARZANIAN_DEVIL_GUEST.json — guest-star record (profile, roster, model, attires, moveset, videos, guest appearances, gaps).
- bannon-tarzanian-devil/JCW_GUEST_ARENAS.json — both arenas, distinct ids, full source/spec/status, landing plan.
- bannon-tarzanian-devil/test-guest.cjs — 21/21 tests pass (node test-guest.cjs).
- bannon-tarzanian-devil-jcw.md — this record.

## 9. Landing — what is NOT done and exactly why

- NOTHING in this task has been pushed, merged, or deployed. Workspace-ready only.
- Text landing (branch → PR → merge, no force, no direct main push): the two JSON files + this record + the netfed.json / netfed.showprofile drafts. Needs a GitHub write approval with the user present — no approval is obtainable inside a subagent turn (preapproval not supported for push/merge).
- Engine append + redeploy + phone census: PR #411 follow-up — choosable bricks (PR #411) and brawl arenas (PR #408) are merged as files only, not live in the engine. Until the append runs, neither arena is live in the playable build.
- Real JCW geometry: .cak extraction needs Aurora CAK Foundry on a Windows host with the owner's 2K26 install (Oodle), plus VM disk relief (13–22 GB free per CAK, one at a time). Do NOT commit raw .cak to the repo — extract on VM, commit converted GLB + JSON only.
- Web-upgrade → main sync still owed (PR #392 netfed mapping lives on web-upgrade, not default branch).

## 10. Gaps / owner calls owed

1. Second attire: supply the file, or confirm Attire 2 is the only one.
2. Stats: roster placeholders vs CLAUDE.md hand-written vs billed 5'9" vs target_height_m 1.9 — pick final numbers.
3. WILD SWANTON + MISDIRECTION RANA clips: capture from tape (scrape_clips + segment_match) or supply clips.
4. JUNGLE_JUICE__RECV low coverage 18/66 — re-capture receiver half or accept.
5. TZ_SCOOP_SLAM / TZ_TILT_WHIRL_SLAM attacker halves: re-cut from the 17 s reel (whole-video bug) or drop them.
6. TikTok/Facebook videos: owner to supply post URLs or a logged-in session (cookies.txt) — profile listings do not work without one; agent cannot create social accounts.
7. Written consent note for Tarzanian Devil footage (--consent) — none on file.
8. KAOS arena in the same .cak: ship / drop / separate.
9. Jeff the Ref texture + ShowAssets (intro .bk2, Location/Nameplate/Universe BG/Matchup/Replay/Results): carry into Bannon or drop.
10. NetFed weekly name/day, GM, participants, match table, divisions, power rankings.
11. Re-rig? skinqa 0.1089 WEAK — re-rig if owner sees deformation on him.
