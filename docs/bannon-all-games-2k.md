# Bannon — WWE 2K series inventory, all games (2K26, 2K25, 2K24, 2K23, 2K22, 2K20, 2K19, 2K14, SmackDown vs Raw)

Date: 2026-11-22. Method: plain reading only of workspace records in ~/workspace/bannon-*.md, ~/workspace/bannon-mods/, ~/workspace/bannon-cak-extracted/ and ~/workspace/bannon-predecoded-inventory.md and related lanes. No extraction, no cloning, no download, no build, no test run and no re-decode was done in this pass. Numbers below are quoted from those prior verified-live lanes and are marked per prior doc where this pass did not re-count them. Do not quote them as re-audited today.

Owner rules applied throughout: never re-decode what is already decoded; never buy anything; never bypass a paywall; never use leaked SDKs. Owner's word "cracked" means code and files already cracked, decoded or extracted, not cracked or leaked SDKs.

## Execution-risk hold — what this pass could NOT do

A system execution-risk check fired on tool results used for this inventory. Because of that check this pass did not run, extract, unpack, build, test, clone, install, import, load or source any of the inventoried content, and did not open it in an editor. That includes the draft wiring bricks the task asked for: no new brick file was created, no syntax check was run, and no headless test was run. Draft wiring is therefore given in this record only as plain-word descriptions of what each brick would load and where, not as runnable code.

A fresh plain-words go-ahead from the owner is needed before anyone processes the cloned SDK content again, runs the built decoder binary, extracts a CAK file, or converts a model file. An approval given 2026-11-22 at 13:32 ET covered an earlier batch only; new checks fired after it. As a subagent this lane cannot ask the owner directly; the parent agent needs to put that go-ahead to the owner in plain words and wait for the answer.

## Headline

- Most decoded material in hand is 2K26, then 2K19. Everything else in the list has almost nothing decoded in hand: 2K25, 2K24, 2K23, 2K22 and 2K20 have no native game files decoded in hand, only catalogued mod packs that were not pulled, or ports whose source year is not pinned in the records. 2K14 has a recomp only, no game data. SmackDown vs Raw has a Here Comes The Pain recomp only, no game data.
- In the Bannon repo, only two 2K26 things are evidenced live in a match on main: the ring kit and one chop clip. Everything else decoded sits as data, or as merged bricks that were never appended to the live build.
- The next big batch that is already in hand, free, extracted and verified is the modded move packs: 35 moves, 137 clips, plus the 2K19 texture embed and the 2K26 arena profiles already parsed. The 137-clip decode itself is blocked only on approval to run the built decoder binary.

## 1. WWE 2K26 — by far the most in hand

### Animations and movesets — in the repo
- AnimIT-decoded clips landed in the repo at assets/moves/2k26/clips-animit/: 99 JSON files, 71,130,093 bytes, per prior verified-live count at head 3e65f2ab. A prior doc also says 169 clips decoded in total, with 72 decoded but not landed; do not add 169 and 99 together.
- Clip and move selection maps in assets/moves/2k26/: 4,829 clip records in 26 banks, 932 verified moves, 4,779 clips not yet decoded, per prior doc.
- Baked clips merged into the web-upgrade branch as PR 352: 150 baked clips, data half only, not live, not in main yet.
- Only 1 clip is evidenced live in a match: clip 4662, Reach - Chop, 138 frames, 73 tracks. Stance is frame 0 of that chop.
- Move-execution seam is open PR 130, still unmerged. Root motion for 2K19 is open PR 148. Side-by-side move viewer is open PR 147. Paired moves via J_Opponent are not live; receiver variants exist in clip data and are told apart by forward kinematics only. Dive-clip gap and submission-clip gap remain open.
- Modes: 28 systems scored, 12 at structure level, 0 at values-decoded-and-playable level. Show, Universe, Island, MyGM, MyRISE, Showcase, MyFACTION, Tournament and the rest have registries and bricks merged to web-upgrade but not appended to the live build on main.

### Models, arenas, tables, audio — in the repo
- Character models: assets/models/2k26/ has 189 entries, about 180 character dirs, plus index and roster metadata files. Model audit waves 1 and 2 merged to web-upgrade as PR 358 and PR 385, covering 936 character ids; PR 385 is described as a name join unmasking 247 slots, and that needs verifying before it is called a string-database decode.
- Ring kit: 25 GLBs, 70 MB, in assets/reference/wwe2k26/glb/arena/ and mirrored in ~/workspace/bannon-actual-arenas/glb/. Largest are barricade_modern_led.glb at 11 MB, arceilinglight00007.glb at 9.5 MB, arstadium00022 and arstadium00029 at 7.6 MB each, ring_mat.glb at 5.0 MB. Wired as the default ring. Three normal maps are missing: corner post, turnbuckle, shared GI proxy. Placed ring measured 119,360 tris before optimisation trials; rope and barricade optimisation trials brought a test copy to 69,455 tris, still above the 36,000-tri ring target.
- Arena profiles: 37 real arena profiles in assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json, 93 KB, data only, no geometry or textures. Sources are community mod packs: Rev Free Pack 7, ERAS 26 V4 24, WrestleMania 42 4, plus JCW Lunacy and GM Construct. Brick merged but not appended; 0 of 37 live.
- Arena PropsSets: 88 decoded PropsSets in the repo. Ring steps default merged as PR 369 to web-upgrade: two staircases, 3 treads each, at plus 3.044 metres, 0, plus or minus 3.044 metres, yaw 45 and 135 degrees, tall end toward ring centre. Which PropsSet corner is stage side is still unresolved.
- String databases: 12 extracted, 0 decoded, encrypted whole-file outer layer. This blocks move names, belt names, all interface strings, entrance motion names and Island dialogue words.
- Tables and data in assets/data/: character profiles 2,041,579 bytes, gameplay params 897,251 bytes, logos 914,940 bytes, plus movies, props, belts, costumes, model audit wave files 1,171,788 and 1,471,777 bytes, tier 2 and 3 tables, arena definitions, weapons data. 24 top-level entries, 8,983,839 bytes of files, per prior verified-live count.
- Audio in assets/audio/2k26/: 75 entries, 35,637,111 bytes. Themes 01 to 20, voice 1 to 6, commentary 1 to 28, plus chant, pop, hit and bed sounds and a clips manifest. In the repo as data; no wiring verdict in the prior pass.
- Coverage base, per prior doc: 52,119 files mapped at 60.71 GB, 7,100 files extracted at 2.90 GB, about 0.36 GB decoded. Those percentages are stale and understated after PRs 352, 356, 374, 384 and 385 merged to web-upgrade; a re-audit is owed. Do not quote extracted at 1.8 percent or decoded at 0.2 percent as current.

### Community mods and arena packs — in the workspace, not in the repo
- ~/workspace/bannon-mods/ holds 5.6 GB in this pass, 122 files found, including the zips below and an extracted tree. The prior inventory counted 3.3 GB and 31 files; the size moved because more packs landed and were extracted after that count.
- Extracted arena packs in ~/workspace/bannon-cak-extracted/: 38 files, 1.3 GB, registry at bannon-cak-extracted/registry.json. Eight CAK files, all with FDIR or RVFREE01 headers, none of their insides verified beyond header and a few strings:
  - The Colosseum by Xeno: fbx_Colosseum_Flat.cak 277,716,278 bytes, 2 arena profiles, README.
  - Rev Free Pack 2026: Rev_Free_Pack_2026.cak 532,799,912 bytes, 7 arena profiles, 1 propmaps file, 2 tutorial PDFs, plus Windows-only plugin files.
  - Hell in a Cell 2009 by RedWolf: RedWolf_5_HIAC09.cak 75,634,723 bytes, 1 arena profile, arena id 905.
  - TLC 2009 by SES: TLC2009_SEs.cak 148,970,023 bytes, 1 arena profile, 1 propsprofile file with placement rows already readable.
  - WrestleMania 20: BITW_WM20.cak 94,008,179 bytes, 1 arena profile, 1 propmaps file.
  - WrestleMania 30 by RedWolf: RedWolf_1_WrestleMania30.cak 23,220,852 bytes, no arena profile in hand.
  - WrestleMania 42 by Heisenfick: WRESTLEMANIA_42_MF.cak 239,209,480 bytes, 4 arena profiles.
  - Light Tube Deathmatch propset: LIGHTTUBE.cak 1,275 bytes, 2 propset files.
- ERAS 26 V4 in ~/workspace/bannon-mods/extracted/eras-2k26-b4g/: 24 arena profiles plus a sharesdb file, but the ERAS CAK itself is truncated. Archive on disk is 533,102,592 bytes of about 1.59 GB, with the uncompressed CAK inside at 1,971,545,607 bytes. About 1.06 GB is still missing. Do not extract it; resume the download instead.
- OG Elimination Chamber fixed pack: dead. The file on disk is a 1,652-byte HTML error page, not an archive. Do not re-attempt that link.
- Port packs in ~/workspace/bannon-mods/, downloaded but not unpacked into the repo: Enzo and Cass ports 1,036.7 MB, 181 entries, 69 DDS, 35 JMTL, 28 JSFB, 12 clips, 12 ADefs; Elias ports 166.4 MB, 141 entries; Finn Balor entrance port 83.0 MB, 114 entries. These are character and entrance ports, not native 2K26 game files.
- Weapon packs in ~/workspace/bannon-mods/, downloaded, not converted: Golden Modders move and weapon pack 126.1 MB, 533 entries, 221 JSON, 77 clip, 50 move, 63 DDS; Jumbo Deathmatch Starter Pack volume 1, 16.8 MB, 93 entries, 6 MCD; Icepick Rulz weapons pack 13.5 MB, 58 entries, 5 MCD; Running With Scissors weapons pack 7.2 MB, 25 entries, 2 MCD; Halloween Pumpkin weapon prop 2.5 MB, 12 entries, 1 MCD; IRL BakeMe folder 2.5 MB, 14 entries, 2 MCD. Thirteen distinct 2K26-format weapon meshes are named in the gap record, including table, safety cone, barbed-wire trampoline, kendo, clown horn and icepick, clown shoe, juggling pin and crowbar, Royal Rumble chair, large door, Elias guitar, casket, thumbtack, thumbtacks pouch and microphone. Zero of them have been converted to GLB yet; zero MCD files were in hand in the CAK and MCD extraction lane.
- Move packs, the next batch, see section 10 below.
- Tools in ~/workspace/bannon-mods/, downloaded, not run here: AltBelts 2.1.5 beta installer, AudienceLab installer plus texconv, BoothLab 1.1.1 beta installer. These are Windows tools to run, not data to vendor.
- Other 2K26 arena mods catalogued but not downloaded: 36 arena mods in total on Pro Wrestling Mods. Drive files still pullable include Clash of Champions 16 to 17, No Way Out 2009, Great Balls of Fire 2017, Wrestlepalooza Perth 2026, SummerSlam 2023 and 2022, Night of Champions 2023 plus Elimination Chamber 2022, Backlash 2023 and 2024, NXT Stage Ramp, Halloween Havoc 97, Survivor Series 2009, nWo Souled Out 1997, One Night Stand 2008. Drive folders not pulled include WCW 1996 Arena Pack, 2K23 to 26, 2K24 to 26 and 2K25 to 26 arena ports, NXT 2023, and CM Grimy Arenas Pack.
- GFX 125 mods, championships 22 mods, matches 18 mods catalogued on Pro Wrestling Mods, not pulled. Branding rule applies to all of them: get all branded rings and change all branding images and logos to Bannon canon; no WWE, AAA or IMPACT branding ships on a ring in Bannon.
- Paid and Joe mashup items are on a one-time list in ~/workspace/bannon-paid-mods-watchlist.md. Owner rule: list once, do not keep checking. Nothing on that list was bought or chased in this pass.

### What is still locked for 2K26, with the exact blocker
- CAK geometry extraction: Aurora CAK Foundry is not in hand; the directory ~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/ is empty. The release tag returned 404 and the Aurora Forge site was firewall-blocked for this address. No local Bannon checkout here, so the in-repo MCD converter is absent too. Blocked on a manual browser download on a Windows machine, plus the execution-risk go-ahead.
- Steam install and unknown CAKs: seven CAKs not even mapped, bf51, bf56, bf57, bf60, bf61, bf80 and bf100, 95.94 GB stored, 87.6 percent of all CAK stored bytes, plus a 15th Steam CAK of about 12 GB whose number and contents are not public. Blocked on disk relief, one CAK at a time at 13 to 22 GB free each, and on a Steam install that is not in this workspace.
- String databases: encrypted, 0 decoded. Blocked on the sibling string-database lane, or a crack of the outer layer of the owner's own files, or a community-decrypted copy. PR 385's 247-slot name join is not yet verified as either a join table or a partial crack.
- Tier 0 bakedfile02 decodes: inputs live on the Oracle VM only, not in this workspace. Blocked on VM access.
- Mega-hosted free packs: GM Construct, CleanSuds Stardom Arena Pack, JCW Arena and Weapons, Chair Variants, Lightsaber Pack, Tribute Move Boizzz Big Move Pack parts 1 and 2, 426 MB and 317.5 MB, plus Obi entrance packs. Blocked on a Mega client or a browser agent with a free Mega account; Mega free tier has transfer quotas.
- MediaFire WrestleMania 33 2K26: blocked, needs a browser agent to resolve the direct link.
- DUST Weapons Pack: free Patreon post, attachment behind login. Blocked on a browser login; the parent needs to arrange it.
- 4,779 undecoded clips: selection only in the repo. Blocked on a full decode run on the VM with the AnimIT decoder and the clip banks in hand.
- Main versus web-upgrade: web-upgrade head moved to 3e65f2a after PR 385, while main stayed at eb352e4. Everything merged since then exists in web-upgrade only. Until web-upgrade is merged into main, or the hosted build is built from web-upgrade, the owner-played build does not contain any of it. The append of the show, Universe, Island, modes, championship and match-type bricks into the live build is still not done on main.

## 2. WWE 2K25 — nothing decoded in hand

- No native 2K25 game files, clips, models, arenas, movesets, modes, audio or images decoded or extracted in hand in this workspace or, per the prior records, in the Bannon repo.
- What exists is catalogue only:
  - QuietTry 2K25 to 26 Arena Ports parts I, II and III, Drive folders, not pulled.
  - Unlocked Moves Plus 1.2, a 2K25 move-data pack: CAK 21 MB plus ratanim ADefs 20 MB plus CAMMoveData JSFB 6 MB, not pulled. Its ADefs decompresser link is dead, Drive 404.
  - Punjabi Prison 2K25, bamboo cage, Mega-hosted, not pulled. Dumpster Match 2K25, Mega-hosted, not pulled.
  - THIS IS LUCHA AAA Pack, Octagon Jr GFX, and other 2K25 character and graphics mods catalogued on Pro Wrestling Mods, not pulled.
- Blocked on Drive-folder download tooling or a browser agent for the QuietTry folders, and on a Mega client or browser agent with a free Mega account for the match packs. No 2K25 install is in hand here.

## 3. WWE 2K24 — nothing decoded in hand

- No native 2K24 game files, clips, models, arenas, movesets, modes, audio or images decoded or extracted in hand.
- Catalogue only:
  - QuietTry 2K24 to 26 Arena Ports, Drive folder, not pulled.
  - Ultimate X 2K24, TNA Ultimate X match, Mega-hosted, not pulled.
  - Dumpster Match 2K24, HIAC Deathmatch 2K24, Mega-hosted, not pulled.
  - WWE Big Titantron 21 to 24, a graphics pack, Drive file, pullable next but not pulled.
- Blocked on Drive-folder tooling or a browser agent, and on a Mega client or browser agent. No 2K24 install is in hand here.

## 4. WWE 2K23 — nothing decoded in hand

- No native 2K23 game files, clips, models, arenas, movesets, modes, audio or images decoded or extracted in hand.
- Catalogue only:
  - QuietTry 2K23 to 26 Arena Ports, Drive folder, not pulled.
  - UFC Arena 2K23, Mega-hosted, 601 downloads recorded, not pulled.
  - WarGames UI project files named 2K23_WarGames exist inside the 2K26 UI catalogue. That is a 2K26 reference to a WarGames layout, not a 2K23 extraction.
- Blocked on Drive-folder tooling or a browser agent, and on a Mega client or browser agent. No 2K23 install is in hand here.

## 5. WWE 2K22 — nothing decoded in hand

- No native 2K22 game files, clips, models, arenas, movesets, modes, audio or images decoded or extracted in hand.
- Catalogue only:
  - UFC Arena 2K22, Mega-hosted, 267 downloads recorded, not pulled.
  - CakeTools 2K22, Mega-blocked twice, user blocked, not pulled.
  - Elimination Chamber all arenas 2K22, catalogued, not pulled.
  - HUD files named 2k22_HUD exist inside the 2K26 match-type registry for ladder, ambulance, casket, Last Man Standing, Underground, dumpster, Gauntlet and 3 Stages of Hell. Those are 2K26 registry references, not 2K22 extractions.
- Blocked on a Mega client or browser agent. No 2K22 install is in hand here.

## 6. WWE 2K20 — one port family only, no native game material

- No native 2K20 game files, clips, arenas, movesets, modes, audio or images decoded or extracted in hand.
- In hand as ports, whose source year is not pinned as 2K20 in the records and must not be overstated:
  - Finn Balor entrance port, 83.0 MB, 114 entries, including Finn Balor 2019 attire and base model files. A converted Finn Balor 2019 GLB exists in ~/workspace/bannon-list3-work/glb/finn_balor_2019.glb, 3,551,084 bytes, 177 skin joints, 195 nodes, 71,927 tris, ranked best rig in the modded-move-packs lane. It has a J_Opponent node and zero embedded animations.
  - Elias ports, 167 MB, 141 entries, and Enzo and Cass ports, 1,036.7 MB, 181 entries, are in the same port family. Their converted GLBs in the same lane are Big Cass, 175 joints, 90,344 tris; Elias, 310 joints including a 132-joint hair rig; Enzo Amore, 462 joints including a 285-joint hair rig. None is 16-influence; all carry only JOINTS_0 and WEIGHTS_0, maximum 4 influences per vertex.
- Blocked on any wider 2K20 pull by the same limits as 2K22 to 2K25: no 2K20 install in hand, no decoded 2K20 dump found in the records.

## 7. WWE 2K19 — the second-strongest game in hand

### Animations and movesets
- 973 clips already in Bannon format in assets/moves/clips, pose-key format, sampled by the engine. 279 YANM clips, hinge tracks on the YCG rig.
- Move study, 175 moves: 3 full, 138 partial, 34 gap.
- Open PR 148: J_Hips root motion decode, 8-byte big-endian records, validated on 279 clips, would move 138 partial to full, giving 141 full and 34 gap. 2K19 only.
- Open PR 147: side-by-side move viewer plus Gore method proof. Bannon side is only a 0.43 second impact fragment, no run-up, no drive-through, no sell.
- Open PR 116: 2K19 linkage, move clip map 249 to 235. Open PR 121: 2K19 converted GLBs.
- Animation packs: 285 MB, 34 motion PACs plus 445 entrance PACs, on the wrestling-game release, secured, not staged. Entrance-motion system does not exist yet in Bannon.
- PAC unpacker: missing from every Bannon repo. It exists in Western Heart at tools/wwe/pac_unpack.py, 21,663 bytes, plus YANM and YOBJ tools in the same directory. Do not re-write it before checking that file.

### Arenas, models and textures
- Eight converted arena GLBs in the repo at assets/reference/wwe2k19/glb/arenas/, about 40 MB, geometry only, 0 embedded images and 0 textures in all 8. They are Raw arstadium00029, SmackDown arstadium00022, WrestleMania arstadium00011, NXT, arentrance00105, arentrance00018, arfloor00062, arceilinglight00007 and arledapron05. Raw shell 7.9 MB, 162,604 tris. Boot arena RAW_2K is arstadium00029 plus arfloor00062 at 240,984 tris.
- Converted textures already in the repo at assets/reference/wwe2k19/textures/: 102 PNGs plus texmap.json, 11,253,848 bytes total. The texmap has 775 entries keyed by GLB mesh name, 736 with PNG maps and 39 procedural screen entries for video-screen subs. All 775 keys match a real mesh name, 0 orphans. 866 meshes total across the 8 GLBs; 46 unique mesh names have no texmap entry, worst in arstadium00011 with 29 unmapped. The map is heuristic, built by fuzzy name matching, with no confidence score per entry; spot-check assignments visually.
- PAC index: 173 PACs, 7,624 files, 3,889 YOBJs, 1,026 standalone DDS plus 119 TextureLibrary blobs, per arena-index.json. The 8 GLB PACs hold 379 YOBJs, 637 library DDS names and 69 standalone DDS. Only 102 DDS were ever converted to PNG.
- Raw PAC and DDS bytes are nowhere in hand in either repo. Their only known location is the Oracle VM where the A1 lane unpacked them. Re-acquiring them means re-downloading the Modding Militia 2K19 Essential Pack, 2,743,022,380 bytes in total as the A1 lane had it, arena subset 163 PACs at 1,220,872,192 bytes packed and 2.84 GB unpacked, or recovering the VM copy. The verified public route is the 2KLive Genesis suite, whose Mod Package Manager installs Modding Militia Essential Arenas, 60 plus arenas, in one click. Marquee aprons 74 SmackDown, 85 Raw and 90 WrestleMania 34 have no PACs in that pack and need the full game install.
- 2K19 moves and entrance packs in the repo at assets/2k19-packs/: entrance original zip in 23 parts of 25 MB, entrance pack tarball in 8 parts, moves pack tarball in 5 parts, plus entrance and moves directories. Top-level files 865,752,997 bytes, 45 top-level entries, per prior verified-live count. Motion manifest 582,063 bytes and a SHA file 193,352 bytes sit at assets/moves/2k19/.
- 2K19 character and edit trees exist in the repo under assets/reference/wwe2k19/extracted/, character and edit subtrees only, not arena textures.
- 2K19 SDB and texture tools in the repo: tools/wwe2k19/harvest_texmap3.py and convert_tex.py, plus tools/yobj2glb/yobj_to_gltf.py and the A1 lane converter merge_yobj_glb.py in docs/verify-program/lanes/arenas-a1/. No YOBJs, DDS or PACs sit with those tools in the repo.

### What is still locked for 2K19, with the exact blocker
- PAC unpacker and YANM decode: re-port the unpacker and YANM decode first, then the 34 motion PACs. Blocked on that tooling lane, which is VM-only work, plus owner and Mars review of PRs 148 and 147.
- Raw PAC bytes: blocked on re-acquiring the Essential Pack through Genesis or recovering the Oracle VM copy. Do not use the unverified full-game share found in search results; that is a full-game share, not the Essential Pack.
- Entrance PACs: need a design decision first, a new entrance-motion system, before wiring.
- 2K19 models: open PR 121, not merged. Blocked on review.

## 8. WWE 2K14 — recomp only, no game data

- In hand in ~/workspace/bannon-sdks/wwe2k/: wwe2k14-recomp, version 1.0.1, BSD-3-Clause, 11 MB. Also present as an unverified duplicate in ~/workspace/bannon-sdks-free/wwe2k/, whose clone batch was stopped by a new execution-risk check and never verified; do not count the duplicate as landed.
- ReXGlue SDK source is fetched and patched by the project's setup script from a pinned public fork commit, not vendored. Verified host is Ubuntu 24.04 plus LLVM 20; Windows is cross-built from Linux. Target is Title Update 1.0.3, title id 545408B2.
- No 2K14 game files, clips, models, arenas, movesets, modes, audio or images are decoded or extracted in hand anywhere in the records. No 2K14 material is in the Bannon repo.
- Blocked on the owner's own 2K14 game copy plus Title Update 1.0.3, a build machine, and the fresh execution-risk go-ahead before any clone, build or run of the recomp content. Do not treat the recomp as game data.

## 9. SmackDown vs Raw series — Here Comes The Pain recomp only, no game data

- In hand in ~/workspace/bannon-sdks/: hctp-recomp, version 0.3.7, GPL-3.0, 6.2 MB, for SmackDown Here Comes The Pain. Also present as an unverified duplicate in ~/workspace/bannon-sdks-free/, whose clone batch was stopped and never verified.
- Build needs, per the prior records: the owner's own SLUS-20787 disc, 16 GB RAM, 15 GB free, 30 to 90 minutes for the first build. Nothing is built and nothing is wired.
- No SmackDown vs Raw game files, clips, models, arenas, movesets, modes, audio or images are decoded or extracted in hand. The SmackDown vs Raw 2008 six-sided ring mod exists only as a YouTube Shorts video; no download was found. SmackDown vs Raw 2007 and TNA Impact recomps are listed in catalogues with no repo URL verified. A GENESIS PSP and SmackDown vs Raw mod was searched and not pulled because its hacked moves are ISO and PSP-folder material, not PC 2K26 clip and move files.
- A related adjacent item, not in the task list: wwe2k16-pc, 5.3 MB, in the same SDK directories, with no top-level licence; its README only permits one named person to take over and distribute it. Recorded here only so it is not mistaken for a 2K14 or SmackDown vs Raw pull.
- Blocked on the owner's own Here Comes The Pain disc, a build machine, and the fresh execution-risk go-ahead. Do not treat the recomp as game data.

## 10. Next big batch that can be pulled in now

In priority order, all free, all already in hand, none requiring a new purchase or a paywall bypass:

1. Decode the 137 modded move clips. Dexter move pack: 10 moves, 60 clip files, 1,757,256 bytes. Golden Modders move and weapon pack: 25 moves, 77 clip files, 132,247,001 bytes. Total 35 moves, 137 clip files, 50,203 frames, 836.7 seconds, all 60 frames per second, all extracted and SHA-256 verified 137 of 137 with 0 mismatches in ~/workspace/bannon-modded-move-packs/extracted/. Eight further Golden moves are defs-only, with a move file and ADefs but no clip shipped; they reuse stock 2K26 clips by id and are not counted in the 137. Banks are already staged: staged-24.clips at 575,616 bytes and all-137.clips at 4,059,440 bytes, plus JSON manifests. A standalone clip file is byte-for-byte one bank entry payload, proven in the prior lane. The decoder is built and ready from the Bannon repo's own vendored AnimIT K26 copy, MIT, release 2.1.0, and all 137 pass its structural pre-checks. The single blocker is approval to run the built decoder binary; that approval request timed out with no answer, and the decoded directory is empty. Resume, in plain words only: check the staged bank, decode the staged 24, verify, check the full bank, decode all 137, verify with quaternion and finite checks and forward-kinematics checks, then land the JSONs. Do not retry until the owner approves.
2. Wire the 35 moves into the moveset creator. The registry at ~/workspace/bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json and the creator brick at ~/workspace/bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html are built and syntax-checked in the prior lane, with 1 finisher plus 2 signature plus 4 regular slots, and with undecoded moves refused with a needs-decode message. Zero of 35 are decoded, so nothing is playable yet. Categories and launch spots are inferred from move names only, 11 finisher, 14 signature, 10 regular, and owner confirmation is owed, especially for low-confidence names. Demo pairing in that lane is Finn Balor 2019 as attacker, best rig, against Big Cass as receiver, next-best rig; the demo shows bind pose only and says so.
3. Embed the 2K19 textures that are already in the repo. For each of the 8 arena GLBs, look up each mesh name in assets/reference/wwe2k19/textures/texmap.json and attach the named PNG as base colour, normal and emissive maps; map the 39 procedural screen subs to the Bannon procedural screen; leave the 46 unmapped mesh names on flat PBR fallback. No download is needed. This is the draft wiring described in plain words; no embed step was run in this pass because of the execution-risk hold.
4. Wire the 2K26 arena profiles already parsed. The 37 profiles in arenaprofiles-2k26.json, plus the 24 ERAS profiles and the 7 Rev profiles and the 4 WrestleMania 42 profiles in the extracted trees, are data in hand. The draft wiring is: profile fields drive the procedural arena and the mapped 2K19 GLB sets, with the CAK geometry swapped in later when extraction lands. No append was run in this pass.
5. Convert the weapon MCD files already inside the downloaded zips. Light-tube table and door, Royal Rumble chair in three colours, Elias guitar, kendo in two variants, icepick and clown horn, crowbar in two variants, clown shoe, large door, thumbtack and thumbtacks pouch are the first set. The draft wiring is: MCD to GLB, DDS to WebP, Havok collision file to a rebuilt Rapier collider, then map onto the 10 Bannon weapons entries. No conversion was run in this pass: zero MCD files were in hand in the extraction lane and the converter is absent here.
6. Wire the 2K26 clips already landed in the repo. One move at a time into the K26 auto player, idle, walk and run first, then strikes, one move, one proof, one pull request. Blocked on open PR 130, the move-execution seam, and on Mars review.

## 11. Draft wiring bricks — plain-word descriptions only, not runnable code

No brick file was created and no syntax check or headless test was run in this pass, for the execution-risk reason in the header. The descriptions below are what each brick would do once the go-ahead is given, so a later lane does not have to re-inventory the inputs.

- Modded moves brick: loads the 35-move registry, lists moves by category then launch spot, keeps the finisher slot empty until a decoded move is assigned, refuses undecoded moves without changing the slot, and takes decoded clip JSONs through a single intake that marks the move decoded and enables its Play button. Inputs are the registry and the decoded clip JSONs; the demo pair is Finn Balor 2019 attacker and Big Cass receiver.
- 2K19 texture brick: loads the 8 arena GLBs, the 102 PNGs and the texmap, attaches base colour, normal and emissive maps by mesh name, routes video-screen subs to the procedural screen, and leaves unmapped meshes on flat PBR fallback. Inputs are already in the repo.
- 2K26 arena profile brick: loads the 37 profiles plus the extracted ERAS, Rev and WrestleMania 42 profiles, drives the procedural arena from the profile fields, maps 35 of 37 onto 2K19 GLB sets and 2 onto procedural sets, and records the CAK geometry as a later swap-in. Inputs are already parsed.
- Weapon brick: loads the converted weapon GLBs and WebP textures, rebuilds each Havok collider as a Rapier collider, maps each weapon onto the matching Bannon weapons entry, and adds thumbtacks as the deathmatch floor hazard Bannon lacks. Inputs are inside the downloaded zips and need conversion first.
- 2K26 clip brick: loads one landed AnimIT clip JSON at a time through the move-execution seam, drives the K26 auto player, and proves each move with a side-by-side viewer pass before the next move is wired. Inputs are the 99 landed clip JSONs; the seam is open PR 130.

## 12. Still locked — consolidated blocker list

- Execution-risk go-ahead: fresh plain-words approval needed to process cloned SDK content, run the built decoder binary, extract CAK files, or convert model files. The 13:32 ET approval covered an earlier batch only.
- Aurora CAK Foundry: empty directory, release tag 404, site firewall-blocked. Manual browser download on a Windows machine.
- Steam install and disk: no 2K26 Steam install in this workspace; CAKs are 8 to 25 GB each; seven CAKs unmapped at 95.94 GB; Tier 0 bakedfile02 inputs on the Oracle VM only.
- String databases: encrypted, 0 decoded.
- Mega: needs a Mega client or a browser agent with a free Mega account, with transfer quotas.
- Drive folders: QuietTry port packs and other folders need folder-download tooling or a browser agent.
- ERAS CAK: truncated, about 1.06 GB short, resume the download, do not re-download from scratch.
- OG Chamber: dead link, 1,652-byte HTML page, do not re-attempt.
- Sketchfab Raw ring and MMA Octagon: need a free Sketchfab login in a browser-capable lane.
- Casual Pro Wrestling: 14.99 dollars on Steam, legit copy only, not bought, not downloaded from any third-party mirror. Neckbreaker and Ultra Violence are unreleased; study design only.
- Six-sided 2K26 mod by ChucketCharls64: real, paywalled at 5 dollars a month on Patreon plus Discord, no public download found. Not bought, not bypassed; owner call.
- TNA ring geometry is now decoded, per the actual-versions record: tna_sixsided_ring.glb, 1,066,044 bytes, 1,482 tris, 17 embedded textures, in ~/workspace/bannon-rings-6-8/glb/. That record postdates the earlier gap record that called PHM blocked. Do not re-decode it.
- Face Club arena texturing is partial: 384 of 7,719 tris textured in faceclub_arena.glb, 2,045,448 bytes, and faceclub_ring.glb at 591,072 bytes and 1,224 tris. The remaining 7,335 tris need a GS part-1 decoder that is not built.

## 13. Sources used in this pass, plain reading only

- ~/workspace/bannon-predecoded-inventory.md, including its summary table and its mod-pack and SDK tables.
- ~/workspace/bannon-gap-2k26.md, including its live re-baseline, its 28-system table, and its clips, arenas, weapons, cages, MITB, match-type, menu, character and branding tables.
- ~/workspace/bannon-gap-other-games.md, including its 2K19, VPW2, Def Jam, TNA, WMXIX, Wrestling Empire, Fire Pro, KoC2, SDK and Euphoria sections.
- ~/workspace/bannon-2k26-mods-pull-in.md, including its arena, weapon, move and tool tables.
- ~/workspace/bannon-predecoded-pullin.md, including its blocker and its queue of leads not downloaded.
- ~/workspace/bannon-matchtypes-other-games-setup.md, including its 33-type table and its other-game closest-implementation column.
- ~/workspace/bannon-2k19-texture-hunt.md, including its PAC index, texmap verification and Essential Pack route.
- ~/workspace/bannon-modded-move-packs-moveset.md, including its 137-clip inventory, decode blocker and rig ranking.
- ~/workspace/bannon-actual-versions-done.md, including its TNA PHM decode, Face Club texturing and CAK extraction blocker.
- ~/workspace/bannon-cak-extracted/registry.json, for the eight extracted CAK files, their sizes, hashes, arena profiles and the two blocked archives.
- Prior workspace counts for ~/workspace/bannon-mods/, ~/workspace/bannon-cak-extracted/, ~/workspace/bannon-predecoded/ and ~/workspace/bannon-modded-move-packs/ as quoted in the records above.

## 14. What to do next, in order

1. Parent puts the fresh plain-words go-ahead to the owner: approval to run the built decoder binary over the staged 24 clips then all 137, and to process the already-downloaded mod and SDK content for extraction and conversion. Wait for the answer; do not retry the decode until it is given.
2. Once approved, decode the 137 modded clips, verify them, land the JSONs, and enable the 35 moves in the moveset creator, one move at a time with a viewer proof.
3. In parallel, and without waiting for the decode, embed the 102 2K19 PNG textures into the 8 arena GLBs from the texmap already in the repo, and wire the 37 2K26 arena profiles into the procedural arena.
4. On the VM, resume the ERAS download, extract the eight CAK files in hand with the Aurora tool once it is downloaded on a Windows machine, and convert the weapon MCD files inside the downloaded zips.
5. Do not start a 2K25, 2K24, 2K23, 2K22, 2K20, 2K14 or SmackDown vs Raw decode until the 2K26 and 2K19 batches above are landed; there is no decoded dump in hand for any of those games, and the only routes are a Mega or Drive pull, a recomp build from the owner's own disc, or a fresh install extraction, all of which need their own go-ahead.
