# Bannon — All Games 100% Pull-In (consolidated)
Date: 2026-11-22. Owner order: pull in EVERYTHING 100% from ALL actual commercial / industry-standard games mentioned, decoded / decompiled / extracted / decrypted versions that already exist, so we do NOT start from scratch, wire it all up in Bannon 100%.
Sources: bannon-all-games-2k.md, bannon-all-games-tekken-vpw2-koc2.md (+brick/test), bannon-all-games-indie-defjam.md, bannon-indie-defjam-bricks/ (4 bricks, 55 tests pass), bannon-all-games-landing.md.
Rules honoured: never re-decode what is already decoded; never buy anything; never bypass a paywall; never use leaked SDKs. "Cracked" = already cracked/decoded/extracted, NOT leaked SDKs. Unreleased games (Neckbreaker, Ultra Violence, Ultra Pro Wrestling, The Wrestling Code): study design/systems only, do NOT copy proprietary code/assets.

## What landed in the repo (this run, via GitHub connector mhvnsnt)
- Main: eb352e4 (PR #357 merge) -> 158a088f0c45cc78914ff378804498ea0cf179e0 (PR #413 merge).
- 638 files merged to main in 5 big batches, branch -> PR -> merge, no direct pushes to main, no force.
  - Batch 1: branch muse/big-batch-1-2k26-land-2026-11-22, PR #402, merge fc6d6b56 — 422 files, 8.9 MB, 5 commits. 133 docs, 121 tools files (18 HTML bricks, 9 JSON registries incl. 819 hidden props, 4 JS mode bricks), 84 created-arenas files (16 arena JSONs, 11 shows, 53 propsets), 164 branding manifests, CHECKPOINT.md, INDEX.md, APPEND_FIX.patch + test.
  - Batch 2: PR #404, merge fae70b2f — 32 files, 636 KB. 19 newer records, 11 Universe/GM build scripts.
  - Batch 3: PR #405, merge 24480739 — 53 files, 1.05 MB. 23 JS bricks extracted from the live engine (moveset roster, jukebox, universe, story, career, godwithin, create-show/arena, SDB, CAW parts, clips, island, 7 weekly shows) plus wiring scripts/fixtures/patches.
  - Batch 4: PR #410, merge 4954e7fa — 106 files, 3.07 MB. Fill-gaps decoded clips (24 clip JSONs across 4 moves: Coup de Grace 2, Rope-Walk Coup de Grace, Standing Shooting Star Kamigoye, Stinger Splash + Butterfly Suplex), models-perfected rig wiring, modded move packs, rings/arenas/stages text.
  - Batch 5: PR #413, merge 158a088f — 25 files, 1.24 MB. All-clips-100: 15 VPW2 decoded clip JSONs, move-execution seam HTML, inventory/wiring records, converter scripts, vendored three.js libs.
- Every batch verified before push (UTF-8 text, JSON parses, JS node --check, HTML script blocks) and re-verified on branch by blob SHA / directory listing.
- Playable now: NOTHING new. Landing is not wiring. All 638 files sit in docs/ and tools/ on main; none is appended to the engine or live on the deploy. Still live: 2K26 ring kit (PR #351) + chop clip 4662 (PR #353) only — one clip plays in a match.

## Per game — in hand / pulled / wired / blocked

### WWE 2K26 (most in hand)
- In repo: 99 AnimIT clip JSONs landed; 169 clips decoded in total per prior doc; 4,829 clip records in 26 banks; 932 verified moves; 4,779 clips not yet decoded; 150 baked clips merged to web-upgrade as PR #352, data only. Ring kit: 25 GLBs, 70 MB, wired as default ring. 37 arena profiles, data only, 0 live. 88 PropsSets decoded; ring steps default merged to web-upgrade. 936 character ids audited waves 1-2. String databases: 12 extracted, 0 decoded, encrypted. Audio: 75 entries, 35.6 MB. Modes: 28 systems, 12 at structure level, 0 playable.
- In workspace, not in repo: 8 CAK files extracted, 38 files, 1.3 GB (Rev Free Pack 532 MB, WM42 239 MB, Colosseum 278 MB, HIAC 2009 76 MB, TLC 2009 149 MB, WM20 94 MB, WM30 23 MB, light-tube propset). Port packs Enzo+Cass 1.1 GB, Elias 167 MB, Finn Balor 83 MB. Weapon packs Golden Modders 126 MB, Jumbo 17 MB, Icepick 14 MB, others; 13 distinct weapon meshes named, 0 converted to GLB.
- Next: decode 137 modded move clips, wire 37 arena profiles, embed 2K19 textures.
- Blocked: Aurora CAK Foundry is an empty directory, release page 404; no Steam install in workspace; 7 CAKs unmapped at 96 GB; string databases encrypted; Tier 0 bakedfile02 inputs live only on Oracle VM; web-upgrade ahead of main so merged work is not in the owner-played build yet.

### WWE 2K25 / 2K24 / 2K23 / 2K22 (nothing decoded in hand)
- Catalogue only. 2K25: QuietTry 2K25-to-26 arena ports parts 1-3 in Drive folders; Unlocked Moves Plus 1.2 move data not pulled; Punjabi Prison 2K25 and Dumpster Match 2K25 on Mega. 2K24: QuietTry ports in Drive; Ultimate X, Dumpster Match, HIAC Deathmatch on Mega. 2K23: QuietTry ports in Drive; UFC Arena 2K23 on Mega; WarGames UI files named for 2K23 inside the 2K26 catalogue only (not a 2K23 extraction). 2K22: UFC Arena 2K22 on Mega; CakeTools 2K22 Mega-blocked; Elimination Chamber all arenas 2K22 catalogued; HUD files named for 2K22 inside 2K26 registry only.
- Next: pull QuietTry ports first (2K25, then 2K24, 2K23), then Unlocked Moves data, UFC arenas, Chamber pack.
- Blocked: Drive folders need folder-download tooling or a browser agent; Mega packs need a Mega client or browser agent with a free account; no 2K25/24/23/22 install in hand.

### WWE 2K20 (one port family only)
- In hand: Finn Balor entrance port 83 MB, 114 entries, converted Finn Balor 2019 GLB 3.55 MB, 177 joints, 71,927 tris, ranked best rig; Elias and Enzo+Cass ports same family, Big Cass / Elias / Enzo GLBs ranked next. None is 16-influence, none has embedded animations. No 2K20 clips, arenas, movesets, modes, audio, images decoded.
- Blocked: no 2K20 install, no decoded 2K20 dump in records.

### WWE 2K19 (second strongest)
- In repo: 973 clips in Bannon format, 279 YANM clips, 175 moves studied (3 full, 138 partial, 34 gap). 8 arena GLBs, ~40 MB, geometry only, 0 embedded textures. Converted textures already in repo: 102 PNGs + texmap 775 entries, all 775 keys matching a real mesh name, 46 mesh names unmapped. PAC index: 173 PACs, 7,624 files, 3,889 YOBJs. Moves/entrance packs in repo: 866 MB in split parts, 34 motion PACs + 445 entrance PACs, secured but not staged.
- Next: embed 102 PNGs into 8 GLBs from texmap already in repo; merge PR #148 (root motion) and PR #147 (side-by-side viewer); re-port PAC unpacker.
- Blocked: PAC unpacker missing from Bannon repo (exists in Western Heart tools); raw PAC/DDS bytes live only on Oracle VM; re-acquiring means Modding Militia Essential Pack 2.74 GB through Genesis suite, or recovering VM copy; aprons 74, 85, 90 not in that pack, need full game install.

### WWE 2K14 / SmackDown vs Raw (recomp only, no game data)
- 2K14: wwe2k14-recomp v1.0.1, BSD-3-Clause, 11 MB, ReXGlue fetched by setup script from pinned fork, not vendored. No 2K14 clips/models/arenas/movesets/modes/audio/images decoded.
- SvR: HCTP recomp v0.3.7, GPL-3.0, 6.2 MB. No SvR clips/models/arenas/movesets/modes/audio/images decoded. SvR 2008 six-sided ring mod exists only as a video, no download found. SvR 2007 recomp listed in catalogues, no repo address verified.
- Blocked: needs owner's own game copy/disc + Title Update 1.0.3 (2K14) / HCTP disc, build machine (16 GB RAM, 15 GB free first build for HCTP), fresh execution-risk go-ahead.

### Modded move packs (next big batch, already in hand, free, verified)
- Dexter 10 moves / 60 clips + Golden Modders 25 moves / 77 clips = 35 moves / 137 clips, 50,203 frames, 836.7 s, all 60 fps, verified 137/137, staged banks built. 8 further Golden moves are defs-only, reuse stock clips by id. Decoder built from repo's own vendored AnimIT copy; all 137 pass structural pre-checks.
- CONFLICT to flag: 2K lane says the decoded directory is empty because approval to run the built decoder binary timed out unanswered; landing lane says Batch 4 landed 24 clip JSONs across 4 moves, and prior records say 135 decoded clip JSONs in workspace (213 MB). These counts do not reconcile — re-check decoded/raw/ before quoting any one number. Do NOT re-decode what is already decoded once verified.

### Virtual Pro Wrestling 2 (biggest ready pile)
- Source bank in western-heart: 6,291 clips (4,813 move + 1,478 system) as already-decoded NPY files. In Bannon repo: 98 wrestler movesets (14,118 moves, 10,765 linked) merged — PR #128. CONFLICT: Tekken lane says PR #128 closed/merged 2026-11-21; indie lane carries "PR 128 open" from records dated 2026-11-22 — re-check live before merging. 15 clips already converted to Bannon JSONs in workspace (338 KB, 523 frames at 60 fps): Frog Splash, Shooting Star Press, Moonsault Press, Superplex + verified receiver, 10 springboard/rope-rebound clips; re-verified this lane (durations match frame counts, poses finite, feet never below floor). Converter + stance choice already exist; nothing needs re-decoding. Correction: prior docs say 19 joints, files actually carry 18.
- Next: batch of 1,101 clips actually used by the 98 movesets through existing adapter, then 5,190 unused clips as second batch. Draft wiring brick built for the 15 clips only — node check clean, headless test pass, exit 0. Damage/slots filled only where verified (Frog Splash 25, Superplex 22); everything else null, not invented.
- Blocked: nothing blocks the batch itself, but none of it is playable yet — landing needs a PR, move-execution seam (Bannon PR #130, open), viewer proof (PR #147, open). Limits: horizontal travel dropped, Superplex pair 40 vs 45 frames (offset decision owed), handedness unverified.

### Tekken 7 / Tekken 5 Devil Within / Tekken 3
- In repo: 383 total Tekken clips (230 Tekken 3, 96 Tekken 7, 54 Devil Within, 3 MADE), all partial — solo positioning only, no receiver, root horizontal travel dropped, zero mapped to a named Bannon library move. Only real Tekken 7 fighter extraction: King .tkmvst, 15.7 MB, 2,787 moves, 4/10 throw clips validate PASS. Lives ONLY as GitHub Actions artifact run 44858568891, expires ~2027-02-19. No Tekken clip files exist in workspace at all.
- Next: download King artifact with GitHub auth before expiry; re-extract with compression none; run same extraction for Bryan, Heihachi, Jin, Yoshimitsu. Tekken 3 decode already solved; Devil Within curves already decoded — verification work, not re-decoding. 32-clip King-on-Pantera re-bake already merged.
- Blocked: anonymous artifact download returns 401, needs logged-in GitHub account; extracted file is LZ4 type 1 which converter refuses, must be re-extracted; every fighter needs its own extraction; Tekken alone can never give a two-person move — all 383 stay partial until paired with receiver and root travel restored. Draft brick refused for Tekken — no decoded clip in hand here.

### King of Colosseum 2 (longest pole)
- In hand: zero decoded motion. Repo holds only roster/slot/text data + 5 character models, no motion. Raw game files in hand in western-heart PR #1814 (open, 81,672 files, four ISOs); archive format around motion understood, but motion files are 16,660 MVS files whose bitstream nobody has cracked.
- Next: nothing — no clips should be scheduled.
- Blocked: motion written in a code nobody has read yet; no joint/keyframe data extractable at all. Way through: take apart the game's own motion loader program (cross-reference at 0x1189B8), the decoder for the format; fallback is known-plaintext attack, no suitable known motion found yet.

### Def Jam Vendetta (Face Club)
- In hand: Vendetta recomp v0.7.3 GPL-3.0 (49 MB zip, 459 files). Face Club six-sided arena is real geometry converted from model.arena — 7,719 tris, 6,563/7,719 tris textured from real GS decodes (85.0%, 32 textures); remaining 1,156 tris untextured by design (real black shadow + translucent tint). Ring hand-built from real parameters at 1,224 tris, side 4.041 m, corner-to-corner 8.083 m, ropes 136/88/40 cm above 105 cm mat. Fully textured Shinobi 99 / Level 99 reskin done and eye-checked, lighting + 600-fan crowd — only fully lit, crowded arena in hand. Decoded Def Jam data also sits in repo as format spec + indexes (EAGL spec, model/motion indexes), not a clip bank.
- Next: wire it. Push 7 ring GLBs to repo from git-auth machine, register in deploy tree, wire creator shape picker + collision + camera, close one duplicate ring PR (391 vs 389). No new decoding needed — do not re-decode Face Club.
- Blocked: building recomp + verifying ring in-game needs owner's own SLUS-20639 disc + build machine; recomp ships code only, no game files. GLBs workspace-only because sandbox has no git auth. Grapple-timing study needs built recomp running first.

### Def Jam: Fight For NY
- In hand: comoria08 v1.2.0 MIT recomp in bannon-predecoded/defjam_recomp (69 files, 8.4 MB), code only; vyanhursky recomp is a lead only, not verified on disk; HCTP mod recomp v0.3.7 GPL-3.0 (6.2 MB) — FFNY HCTP mod, not Yuke's HCTP game. Design fully documented: 5 fighting styles (pick 1-3), two-layer health (consciousness recovers capped by wellness, wellness never recovers), Momentum/Charisma/Blazin' meter, environment + crowd as weapons.
- Next: build comoria08 recomp from owner's own Xbox USA disc image on build machine; port 5-style system + two-layer health as rules on 2K26 clip base — draft brick built and tested.
- Blocked: no FFNY clip bank exists, so no Def Jam move can play in a match; moves must be retargeted 2K26 clips. Build needs owner's own USA disc (European version refused). GORILLA Def Jam Finishers Pack is paid (any paid tier), stays on one-time watchlist — not bought, not re-checked.

### Wrestling Empire / MDickie
- In hand: engine logic decompiled C# in repo (92,013 lines in-ring engine, plus match rules, 2,240-line move database), PR #140 open stacked on #120. Resolver rules documented: 10,000 HP, pain 0-10, limb damage, adrenaline (full = 10% stronger + finisher, uncounterable), DQ only if ref sees it, referee bias, pin/count ticks, 12-move grapple grammar. WECCL free MIT BepInEx loader in hand (133 files, 3.7 MB), plus 14 Workshop rules as porting candidates.
- Next: merge PR #140 rules lane after #120, then port resolver rules + WECCL rules as toggles, one PR per rule. Draft resolver brick built and tested.
- Blocked: game is $19.99 on Steam, not bought — purchase is owner's decision. No WE clip bank found anywhere; Unity Animator to Bannon clip pipeline does not exist yet, so no WE move plays in Bannon. WECCL needs BepInEx 5.4.21 + owner's copy, breaks every game update.

### Casual Pro Wrestling
- In hand: nothing except design documentation. Live on Steam Early Access $14.99, v0.19.3, 662 MB, Unity. Study directory empty.
- Next: only design laws, free to port: breakable-weapon verbs (strike/throw/place/stack, catch thrown weapons, fragments persist), botched lifts (Bannon tunes its own rate, target 5-15% at even strength over 100 attempts), timed-press chain minigame, ladder matches with briefcase on real rope physics, modular rule builder, spectator mode. Draft bricks built and tested.
- Blocked: no legitimate free download — free-download claim points at a piracy site, not used. Only legitimate route is $14.99 Steam purchase, not bought unasked; owner's purchase decision.

### Neckbreaker (Steve Masson) — study only
- In hand: design documentation only. Steam app 3083730, to be announced, no price, no date, no demo.
- Next: design laws only: active-ragdoll direction, rope tangles, overexertion as resource, crowd momentum meter, lodged objects (e.g. wooden spike in a back), 20-foot balcony dives, 4- or 6-sided ring, tournaments. Draft bricks built and tested.
- Blocked: unreleased, may never release — no store update since July 2024, no build to buy/download, nothing to measure tuning against, so Bannon tunes its own numbers. Turning ragdoll dial to full-physics needs explicit owner decision.

### Ultra Violence (Gackdaw) — study only
- In hand: design documentation only. No Steam page, no publisher, no crowdfunding by choice.
- Next: design laws only: Create-A-Weapon from parts, per-side rope configuration (barbed wire / none / light tubes), layered ring destruction (mat, then boards, then barbed-wire netting), six table scaffoldings, crowd-thrown weapons, Tony Hawk-style scoring, reversal meter as escape-system candidate. Draft bricks built and tested.
- Blocked: unreleased, no public update since September 2021, likely dormant (not claimed dead). Nothing to download. Do not confuse with Ultra Pro Wrestling — different game, different developer.

### Ultra Pro Wrestling (UPW) — study only, animations off-limits
- In hand: design documentation only. Kickstarter raised £61,801 in Feb 2023; no released game, no playable demo; Early Access targeted late 2026-early 2027, not official.
- Next: AKI design only: grapple-first flow, button-mash kickouts as escape-system candidate, Legacy Career structure, catalogue discipline that every move animates attacker + receiver as a pair. Paired-move check brick built and tested.
- Blocked: its animations are off-limits — reporting says they were extracted from other companies' titles, so no UPW animation, model, or code may be acquired, reused, or folded in. Bannon's animation base stays its own 2K26, VPW2, Tekken, 2K19 files. Do not fund it; watch only.

### The Wrestling Code — watch only
- Nothing, no assets available. Announced 2021, still in development, team of 6, self-funded.
- Next: Promotion Manager structure as reference for Create-A-Show/Universe only.
- Blocked: unreleased, no build; must not be scheduled as the abandoned game unless owner names it.

### Other indie / commercial games (design only, nothing in hand unless noted)
- RetroMania ($19.99): momentum-gated grapple tiers, 8-man tag, cage-style picker, 10 Pounds of Gold as Arcade ladder template. Action Arcade Wrestling ($14.99): power-ups + Spot system as Arcade modifier, 2-button accessibility. WrestleQuest (price unverified): Hype Meter — crowd engagement as combat resource rewarding move variety. WWE 2K Battlegrounds (price unverified): class styles, power-up loadouts, money-bag cage. AEW: Fight Forever (price unverified): Exploding Barbed Wire Deathmatch spec, Casino Battle Royale entry logic. Pro Wrestling Sim / Wrestling Spirit 3 / Total Extreme Wrestling: booking-sim logic only. Backyard Wrestling 1-2: used-disc copies only, no digital path — Enviro-Mental attacks, venue/hazard design via manual + footage. AWZ, Micro Titans, Brass Town, Pro Wrestling X, Journey of Wrestling: leads only, do not build on them. Rumoured sequels (AEW Fight Forever 2, Wrestling Empire 2, Fire Pro 2, etc. from a single unverified list) are not planned around.
- In hand elsewhere: AKI N64 family (No Mercy/VPW2 recomps GPL-3.0, VPW2 movesets in repo); Urban Reign recomp v1.4.1 GPL-3.0 + named moves in repo; WrestleMania XIX (1,495 files in Western Heart PR #1817, retarget build does not exist); Fire Pro World ($29.99, not in hand, no decomp found); SmackDown vs Raw 2006-2008 (8 Fighting Styles is cleanest class system in survey); TNA iMPACT PS2 (archive + 160 decoded textures in hand, ring geometry blocked on PHM topology); Giant Gram / Toukon Retsuden / All Star Pro, Virtua Fighter 5, Dead or Alive, SoulCalibur II/III, SmackDown 2, WCW games, ECW games, Legends of Wrestling, Lucha Libre AAA (last two: systems not verified, do not invent).

### Already on disk, free, not yet built/wired (correction)
- bannon-predecoded README says empty, 0 files — STALE. Seven items actually landed 2026-11-22 ~22:30-22:31, re-counted on disk: WECCL (133 files), FFNY recomp (69 files), TNA iMPACT Xbox 360 recomp (83 files, ReXGlue 0.10.0), WMXIX static recomp (111 files), Genesis the 2K19 suite (43 files), TekkenDocs frame data (172 files, counts source-stated not re-audited), Fire Pro save-tool manual notes. None built or wired, none needs downloading again.
- Second batch: free 2K26 community packs in bannon-mods — Golden Modders move/weapon pack (77 clips, 50 moves), Dexter move pack (60 clips), four deathmatch weapon packs (light tubes, Jumbo, Icepick, Running With Scissors) — decoded files sitting as zips, not in repo.
- Pull-in order: build-machine toolchains first, then AKI, then Def Jam + HCTP, then 2K14/2K16, then new TNA 360 and WMXIX recomps, then Tekken + TekkenDocs, then modding tools, then UE5 when build machine exists.
- bannon-sdks-free clone batch was stopped mid-run by a fresh execution-risk check; contents unverified — do not count as landed; fresh plain-words go-ahead needed before further clone/extract/build work on them.

## Draft wiring bricks built this run
- Indie/DefJam: 4 bricks in ~/workspace/bannon-indie-defjam-bricks/, draft only, rules/data with no engine hook yet — FaceClub (arena registry, geometry validation, 6,563/7,719 texture coverage, Shinobi reskin, wiring checklist), Brawl (5 Def Jam styles, two-layer health, Blazin' meter, environment/crowd templates), Wrestling Empire Resolver (10,000 HP, pain 0-10, limb damage, adrenaline, DQ-witness, ref bias, 12-move grapple grammar, 14 WECCL rules), Indie Deathmatch (CPW weapon verbs/breakage, botched lifts rate unset for tuning, ladder match, UV layered ring destruction + per-side ropes, Neckbreaker tangle/momentum/lodged objects, CPW rule builder, escape-system gate defaulting to unset, ragdoll dial defaulting to A). Every brick refuses with MISSING/BLOCKED instead of inventing — including guards returning missing/blocked for Def Jam / Wrestling Empire clips, since no such clip bank exists. Tests: 55 passed, 0 failed.
- Tekken/VPW2/KoC2: draft brick for 15 VPW2 clips only (bannon-all-games-tekken-vpw2-koc2-brick.js + test), node check clean, headless test pass, exit 0. Draft brick refused for Tekken and KoC2 — no decoded clip in hand, so a brick would be invented data.
- 2K lane: no draft brick file created, no syntax check / headless test run — system execution-risk check fired on inventory results and bars running/extracting/building/testing/cloning/processing that content without a fresh plain-words go-ahead from owner. Record describes five draft bricks in plain words only (modded moves, 2K19 textures, 2K26 arena profiles, weapons, 2K26 clips).

## Still blocked — exact blockers
1. Append + redeploy + phone census: APPEND_FIX.patch (landed Batch 1) must be applied in a real repo checkout first — append_bricks.py builds markers from filenames but bricks use spaces, running it unpatched would double-append the 5 bricks already live. Then run three append scripts, update both deploy lists, redeploy, fresh phone census. GitHub connector cannot do this; needs git-authed machine / VM checkout.
2. Binaries cannot go through GitHub connector: 135 decoded mod clips (213 MB) and all binaries — one 8.9 MB push attempt failed HTTP 413, working limit ~2 MB per call, push_files carries UTF-8 text only. Same block: 189 branding PNGs (322 MB), 76 Universe/GM show images (3.6 MB), ring/weapon/prop GLBs incl. 15 six-sided/TNA ring GLBs (14 MB), 4 binary .move sidecars, 22 all-clips-100 PNG renders. Need git LFS, GitHub Release, or VM push from git-authed machine.
3. B4 remainder (created arenas/shows wiring, 88 planned files) not diffed/pushed — most overlaps Batch 1 created-arenas; genuinely new remainder never inventoried; next lane must diff against main first.
4. No standalone story-mode all-matches list exists anywhere in workspace; needs writing from book TXT files before it can land. (Note: a later reconciliation lane reported 223 fought matches — see bannon-story-mode-all-matches.md; that list was not part of this run's landing.)
5. Tier0 landing pack (596 KB) was being staged by another lane during landing run — coordinate with that lane before landing it. Web-upgrade branch still needs forward-port decision; ~22 open PRs untouched.
6. Aurora CAK Foundry: empty folder, release page 404, site firewall-blocked. Only Aurora v1.7.5 Windows + owner's 2K26 install (Oodle) opens .cak payloads. 7 unknown CAKs 95.94 GB + 15th Steam CAK ~12 GB, disk-gated, one at a time.
7. ERAS CAK: CONFLICT — 2K lane says truncated at 533 MB of ~1.59 GB, ~1.06 GB short, resume only; prior records say complete 1,588,452,459 B, sha256 verified. Re-check on disk before quoting either. OG Elimination Chamber is dead 1,652-byte HTML error page, do not re-attempt.
8. Mega / Drive-folder packs need Mega client or browser agent with free account; Sketchfab downloads need free login in browser-capable lane; ChucketCharls64 six-sided mod paywalled $5/mo — not bought or bypassed.
9. Owner discs + build machine gate every recomp build (Def Jam SLUS-20639, FFNY USA disc, HCTP SLUS-20787, TNA 360 copy, WMXIX USA disc). UE5 needs Epic account + machine far bigger than this VM.
10. Shared gates: move-execution seam PR #130 open, so new clips can be played but not fought with; runtime files must be registered in deploy tree or they 404 on phone; CI down for billing, nothing deployed since Oct 14.
11. Owner decisions still open: escape system (button-mash vs timed-press vs reversal meter), ragdoll dial (current blend vs Neckbreaker full physics), class system (SvR 8 styles vs TNA 3 vs Def Jam 5), ring-type assignments (only LUCHA six-sided owner-confirmed), plus fresh plain-words go-ahead needed before running built decoder over staged 24 then all 137 clips and before further clone/extract/build work on bannon-sdks-free / predecoded content.
