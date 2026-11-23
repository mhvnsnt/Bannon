# Mars's Repo Survey — 2026-11-21

Plain-language survey of every repo under mhvnsnt. Survey only. Nothing was merged, pushed, or changed.

## The big picture

- **170 repos total.** 128 private, 42 public.
- **285 open pull requests** in the 81 repos checked in detail. **467 open issues** across all repos.
- **28 repos were touched in November 2026.** The rest mostly sit at October 27, 2026.
- That October 27 date is a bulk stamp, not real work. On that day a "working method statement" commit swept across ~123 repos. Real last activity is often older. Where the search listing and the real commit history disagreed, this report trusts the real commits.

## One pattern across everything

On Nov 19–20 a pair of docs-only PRs went out to about 30 repos: "sourcing rule" and "pre-made parts first rule." 52 of them are still open. They are one-line rule additions to AGENTS.md, not code. Merging them in one batch would clear a big chunk of the open-PR pile.

## The main projects

### Bannon — the wrestling game based on Mars's life and book
- What it is: His 3D wrestling game. The main project.
- Live / working: Very active. Last commit today, Nov 21. PR #249 just merged. The arcade branch (muse/wrestling-arcade) got a phone fix today (Nov 21, commit 8a541623): disc-read timeouts, WebGL error handling, and an on-screen diagnostics box. The game runs on the Oracle VM and is served to his phone through a tunnel.
- Stalled / blocked: 21 open PRs, including the big content waves (3a, 3c, 3g, JOEMASHUPS 2K26 mods, 169 decoded 2K26 animation clips in PR #231, 2K26 arenas in PR #218). The game is still not proven playable on his phone — the fix is deployed but he has not retested it yet. Only one character (Grave) is fully wired end to end; the rest show procedural models in canon picks. The Oracle VM disk keeps filling up and blocking work.
- Next step: Mars retests the game on his phone and screenshots the diagnostics box if it still goes black. Then merge the wave PRs oldest first.

### western-heart — the Chimera-built fighting game
- What it is: Fighting game built from Tekken 7, Tekken 3, and wrestling systems, plus translations of Japanese wrestling games.
- Live / working: Very active. Last commit today, Nov 21. PR #1815 merged today. 47 open issues, the most of any repo.
- Stalled / blocked: 30 open PRs, the most of any repo. The biggest are the KoC2 teardown (PR #1770, 49,214 files), the VPW2 teardown (PR #1769, 28,322 files), VPW2 English completion (PR #1784), Toukon Retsuden English (PR #1783), and a stack of WMXIX extraction PRs (#1772–#1777). Several older PRs are marked "do not merge" proof sets.
- Next step: Merge the English-translation PRs (#1784, #1783) first — they are finished work. Then the teardowns.

### MPersona — the AI companion app
- What it is: A personal AI companion that learns and grows with each user.
- Live / working: Live at mpersona.onrender.com, running v0.4.4 (Batch 4: money/transparency). Batches 2–4 are all pushed and live.
- Stalled / blocked: Batch 5 (v0.4.5: Forge3D avatar, local voice, outbound calls) is built and sitting as open PR #3 since Nov 20, waiting on Mars's merge decision. MPersona work is paused on his order. No live browser check of the new screens has been done. Still in testing mode — no official users yet.
- Next step: Mars decides: merge PR #3 or leave it. Then he tests the live app himself.

### WWE-2k-repo — the WWE 2K raw game files
- What it is: Mars's WWE 2K26 / 2K25 raw source files — FitGirl repack bins, extracted 2K26 subsets, the CAK toolchain, torrent files — kept in ≤100 MB pieces.
- Live / working: Created Nov 20. README, manifest, and reassembly scripts landed Nov 20.
- Stalled / blocked: No open PRs, but the raw push is the bottleneck. Batch 006 of the 2K26 raw push failed 3 times, was fixed with a no-delta push flag, and restarted Nov 21 at ~11:08 — still waiting to be verified as landed.
- Next step: Verify batch 006 actually landed, then keep pushing the remaining batches.

### money-machine-hq — the money HQ
- What it is: Working AI service demos, offers, plan, and research for earning money.
- Live / working: Active daily sweeps. Last commit today, Nov 21. The top-10 money-software guide (plain terms) is done as PR #36.
- Stalled / blocked: 4 open PRs. PR #36 (top-10 guide) is still unmerged since Nov 17. PR #12 (El Toro de Oro entrance kit v2) has sat since Oct 14 with no video yet. Nothing across any product is earning money yet.
- Next step: Merge PR #36. Then pick one offer (AI Code Doctor is closest to cash) and finish its listing.

### ConcreteDragon — the street brawler
- What it is: Mobile street brawler game. Tap combat, ragdoll KOs, battle pass.
- Live / working: Live on itch.io ($4.99, browser-playable, Wave 6) and Ko-fi. Last commit Nov 19.
- Stalled / blocked: 3 open PRs: #74 (itch page draft + setup notes), #73 (rules PR), #71 (Xbox gamepad support + UWP shell, open since Nov 9). It earns nothing yet.
- Next step: Merge PR #74, then decide if the Xbox lane (#71) is worth finishing.

### ConcreteDragon2 — the next-level street brawler
- What it is: The sequel — Urban Reign x Def Jam systems on Concrete Dragon's block. CD1 stays the all-ages game.
- Live / working: Last commit Nov 19. Only 1 open PR (the rules PR).
- Stalled / blocked: Early stage. No live build or page yet.
- Next step: Get a first playable build, or park it until CD1 earns.

### physics-playground-pwa — the mobile physics lab
- What it is: A mobile physics lab app with touch demos, drills, and a 3D model viewer.
- Live / working: Very active. Last commit today, Nov 21 (PR #289 merged). 22 open issues.
- Stalled / blocked: 23 open PRs, many of them old (Nov 3–5 drafts and docs) plus two marked NO MERGE (lane 7 staging, stream-b .blend files). Note: Mars never asked for this playground and it is shelved as a product — but lanes keep landing work in it.
- Next step: Decide what this repo is for. If it is only a test bed, close the stale draft PRs.

### pokemon-arena-3d — 3D Pokemon arena battles
- What it is: Real-time 3D arena battles, teams of 3, Three.js/WebGL web build.
- Live / working: Active. Last commit today, Nov 21. Proof shots landed for P41.
- Stalled / blocked: 1 open PR (rules PR). A capture lane hit a 403 and GitHub Actions runs were failing at startup (per Nov 21 commit notes).
- Next step: Fix the capture pipeline, then keep shipping arena proofs.

### pokemon-arena-2d — the 2D Pokemon arena game
- What it is: A full playable local pull of the poke2darena.com browser arena game (private preservation copy).
- Live / working: Last commit Nov 19. PokeMaster Colosseum follow-up 30 landed (Mt. Battle slice 1).
- Stalled / blocked: 3 open PRs — a mod roadmap and a compatibility matrix, both scope/docs only, plus the rules PR.
- Next step: Decide if this stays a preservation copy or becomes a mod base.

### wh-mocap-viewer — the stick-figure animation viewer
- What it is: A viewer for testing fighting-game animations on little blue and orange stick figures.
- Live / working: Active. Last commit today, Nov 21. A blank-canvas bug was fixed today. 0 open PRs.
- Stalled / blocked: Nothing open. Note: Mars has said move proof must be on a real rigged body next to real source-game footage, never stick figures — so this is a dev tool, not a deliverable to show him.
- Next step: Keep as a dev tool only.

### agent-ops — agent operations
- What it is: Checkpoints, watchdog, and the Proving Ground for the agent lanes.
- Live / working: Very active. Last commit today, Nov 21 (emergency backup + overnight pipeline queue sync). ~970 PRs total — the merge-queue machine runs here.
- Stalled / blocked: 3 open PRs, all routine queue syncs.
- Next step: Nothing urgent. It is the machine that keeps the other repos moving.

### game-reverse-engineering — game teardowns for Western Heart
- What it is: Reverse-engineering teardowns (No Mercy, WMXIX, Tekken, and more) feeding the Western Heart build.
- Live / working: Active. Last commit today, Nov 21 (mirrored the LSD decomp). 3 open PRs, all docs/rules.
- Stalled / blocked: Nothing blocked. It feeds western-heart, which holds the backlog.
- Next step: Keep mirroring decomp sources as lanes need them.

### cape-jones — the Cape Jones show repo
- What it is: The Cape Jones show repo (Space Ghost renamed to Cape Jones).
- Live / working: Active. Last commit today, Nov 21. Memory-backup syncs land here daily.
- Stalled / blocked: 0 open PRs.
- Next step: Nothing urgent.

### TRIPPEDD-Production-studios- — the animation studio
- What it is: TRIPPEDD Production studios — the animation show pipeline.
- Live / working: Active. Last commit Nov 15. Phase 3a work (Wizard Gang QC gate, Cape Jones pipeline scripts) landing.
- Stalled / blocked: 5 open PRs, mostly old rules PRs from Oct 17 plus one Johnny Bravo production-files PR from Oct 16. 22 open issues.
- Next step: Merge or close the Oct 17 rules PRs.

### Mochiichao-Diamond-Version-2d-fresh-start — the Mochiichao game (Diamond)
- What it is: The cleaned-history build of the Mochiichao Diamond 2D game.
- Live / working: Active. Last commit Nov 13. Regions 3–5 NPC wiring in progress (77/136 wired).
- Stalled / blocked: 14 open PRs — 10 are Oct 30 teardown ports (Skyrim, Fallout, Yakuza, Persona 5, Spore, Shadow of War, BW2) that have sat for 3 weeks, plus 2 stage snapshots and the rules PRs.
- Next step: Merge the teardown ports or drop them — they are blocking the regions work from being clean.

### Mochiichao-Crystal-Version-2d — the Mochiichao game (Crystal)
- What it is: The Crystal version of the Mochiichao 2D game.
- Live / working: Last commit Nov 2 (M1 fonts port). 24 open issues.
- Stalled / blocked: 24 open PRs, the second-highest count. Most are Oct 29–31 work: M1 playable start, Dojo 1 playthrough, sprite ports, battle fixes. Nothing merged since Nov 2.
- Next step: Pick the M1 playable-start PR (#126) and land it, then the battle fixes. This repo has gone quiet while Diamond moves.

### dream-girl — the Dream Girl show
- What it is: An anime show built from real people who volunteered to be turned into characters (Facebook casting call, Nov 2026).
- Live / working: Last commit Nov 16. WAI-NSFW model weights landed in split pieces. 3 open PRs.
- Stalled / blocked: PR #89 (show-production reference material, 17 shows) is marked DO NOT MERGE. PR #9 (Tammy 3D anime rig) is marked review, don't merge. PR #91 (owner orders / canon sync) is open.
- Next step: Land PR #91 (canon). Keep #89 and #9 as reference-only.

### Forge3D — the free 3D character pipeline
- What it is: Free open-source 3D character model generation — Tripo3D-quality output at zero cost.
- Live / working: Public repo. Last real work Oct 27 (bulk stamp). 1 open PR (old rules PR).
- Stalled / blocked: Quiet since late October even though Mars's direction (Nov 18) is to beat Tripo3D with a full pipeline — bodies, rigs, animations, movable hair. MPersona Batch 5 wires Forge3D in, but that PR is unmerged.
- Next step: Decide the next Forge3D build step after MPersona Batch 5 lands.

### atlas — the living map of Mars
- What it is: A living map of Marquis Deshaun Whitacre — verified ontologies, identity systems, life patterns, planning. Private.
- Live / working: Last commit Oct 27 (bulk stamp). 6 open issues.
- Stalled / blocked: 6 open PRs, all Nov 9–11 docs: "The Work" session notes, the Facebook money plan, the Jester Hypothesis, THE STAND pattern. None merged.
- Next step: Merge the docs PRs — they are his own words and decisions, and they belong on main.

### ontology-mixer — the Unspin philosophy tool
- What it is: Ontology Mixer / Unspin — branches of philosophy as a filing cabinet, ontologies as the maps inside. Built with a formal OWL ontology and a web app.
- Live / working: Last commit Nov 9. 1 open PR (rules PR).
- Stalled / blocked: Quiet since Nov 9. It feeds MGuide.
- Next step: Nothing urgent unless MGuide needs ontology changes.

### mguide — the personal AI therapist/guide
- What it is: MGuide — a personal AI therapist / guide built on the Ontology Mixer system.
- Live / working: Last commit Nov 20. GPU tier v6 ran live on Nov 13 (Kaggle T4x2 tunnel, ephemeral).
- Stalled / blocked: 0 open PRs. The GPU tier was ephemeral — it ended Nov 13. No standing live deployment is recorded.
- Next step: Decide if MGuide gets a permanent home or stays a prototype.

### universal-emulator — every system in one phone app
- What it is: Universal emulator: every system in one phone app, with an AI agent and live in-game modding. Research + build plan.
- Live / working: Created Nov 17. Research verdict + build plan landed the same day.
- Stalled / blocked: 2 open PRs (rules only). No code yet — plan only.
- Next step: Decide the first build slice, or park it behind Bannon and the arcade.

### chimera-emulator-hub — the emulator hub
- What it is: Universal emulator hub — one library, all games, playable from phone. EmulatorJS + native Android.
- Live / working: Last commit Nov 19 (owner laws synced into AGENTS.md). 3 open PRs (rules only).
- Stalled / blocked: No code movement since the Oct 27 bulk stamp. The arcade work now lives in Bannon's muse/wrestling-arcade branch instead.
- Next step: Decide if this repo or Bannon's arcade branch is the real home of the emulator work.

### steam-games-list — Mars's Steam library
- What it is: Mars's Steam games list — all 88 owned games, with teardown status and sourcing notes.
- Live / working: Created Nov 19. Full list landed. 1 open PR (rules PR).
- Stalled / blocked: Nothing blocked. It is a reference list.
- Next step: Keep it updated as games get pulled.

### muse-backup — backup of Muse's working files
- What it is: Backup of Muse's working files — memory, notes, research.
- Live / working: Created Nov 18. Pass 2 backup landed Nov 19.
- Stalled / blocked: 1 open PR — backup pass 3 snapshot (Nov 20) unmerged.
- Next step: Merge PR #1 so the newest backup is on main.

### whitacre-v-law — the court case file
- What it is: Case file for Whitacre v. Law, Civil Action No. 26DV-0118, Dooly County Superior Court — deeds, survey, plat overlay, motion, research.
- Live / working: Last commit Nov 17. Evidence updates landing (video speaker attribution corrected).
- Stalled / blocked: 0 open PRs. Nothing blocked.
- Next step: Nothing — keep adding evidence as it comes.

### homefront — the private war room
- What it is: Private war room: Dooly County house & land legal defense + money battle fund (Orion Enterprises LLC).
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (old rules PRs).
- Stalled / blocked: Quiet since October.
- Next step: Merge or close the two rules PRs.

### dispossessory-case — the dispossessory case file
- What it is: Private case file for Whitacre v. Law (26DV-0118) — everything a lawyer needs. Never public.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (old rules PRs).
- Stalled / blocked: Quiet since October. (Note: this overlaps with whitacre-v-law — two repos hold the same case.)
- Next step: Merge or close the rules PRs. Consider folding this into whitacre-v-law so the case lives in one place.

### build-your-own-world — the idea bank
- What it is: Idea bank for building worlds. Living notes from real conversations.
- Live / working: Created Nov 17. Seeded with ideas (birth chart spread, ritual objects, GTA 6 editions, ATV fuel fix).
- Stalled / blocked: 0 open PRs. Notes only.
- Next step: Nothing — it grows as ideas come.

### barebody-sheets — the character-sheet pipeline
- What it is: Bare-body / uncensored character-sheet pipeline (Janae method). Private use only.
- Live / working: Created Nov 15. Pipeline landed same day.
- Stalled / blocked: 0 open PRs.
- Next step: Nothing recorded — private pipeline, working as built.

### Physics-sandbox-playground- — the physics sandbox
- What it is: Throw, toss, knock over, stretch — a real-physics sandbox.
- Live / working: Last commit Nov 16. Self-improve methods wired in. 6 open PRs (rules + old docs).
- Stalled / blocked: Overlaps with physics-playground-pwa. Two physics playground repos doing similar things.
- Next step: Pick one physics playground repo and park the other.

### wrestling-game — the standalone wrestling game
- What it is: Standalone wrestling game — all wrestler models from the Western Heart teardown federation. Wrestlers live here; Western Heart keeps everything else.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (rules only).
- Stalled / blocked: No real work since October. The wrestling work is all in Bannon now.
- Next step: Decide if this repo still has a job, or if Bannon absorbed it.

### wwe-wrestler-models — wrestler models from No Mercy / WMXIX
- What it is: Wrestler models reverse-engineered from WWF No Mercy (N64) and WWE WrestleMania XIX (GameCube).
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs (rules only).
- Stalled / blocked: Quiet since October. Feeds western-heart / wrestling-game.
- Next step: Nothing until a lane needs models from it.

### wrestlemania-xix-mod — the WMXIX modding project
- What it is: WrestleMania XIX modding project.
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs, including a teardown mirror PR (#18) from Oct 19.
- Stalled / blocked: The teardown mirror PR has sat for a month.
- Next step: Merge or close PR #18.

### code-doctor — the AI Code Doctor offer
- What it is: Code Doctor — fixed-price fixes for broken AI-built apps. Closest-to-cash offer ($75–$1,200).
- Live / working: Public repo. Last commit Oct 27 (bulk stamp). 1 open PR (rules PR).
- Stalled / blocked: Blocked by leaked Bannon tokens that need revoking, and the Fiverr link is still a placeholder (per local notes). No live listing yet.
- Next step: Revoke the leaked tokens, finish the Fiverr listing, and take the first buyer.

### font-wizard — the free font foundry
- What it is: Font Wizard — free, open-source custom font foundry.
- Live / working: Public repo. Last commit Oct 27 (bulk stamp). 1 open PR (rules PR).
- Stalled / blocked: Quiet since October.
- Next step: Park it or pick one feature to finish.

### ragdoll-wrestler — the ragdoll wrestling variant
- What it is: Ragdoll Wrestler — physics playground variant (touch demos, drills, 3D model viewer).
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs (rules only).
- Stalled / blocked: Quiet. Another physics-playground cousin.
- Next step: Fold into the physics-playground decision.

### Brutal-Fist — the 3D PS1-style fighter
- What it is: 3D PS1-style fighter/wrestling game.
- Live / working: Last commit Oct 27 (bulk stamp). 14 open issues.
- Stalled / blocked: 9 open PRs. Seven are Sep 16 animation/GLB pipeline PRs that never merged. The game has not moved in two months.
- Next step: Decide if Brutal-Fist lives or its animation work moves into Bannon.

### AshLanev2 — the Ash Lane app (v2)
- What it is: The active Ash Lane project (web app with animation sources, rigs, and shot tooling). The old AshLane-prototype is retired.
- Live / working: Last commit Oct 27 (bulk stamp). 18 open issues.
- Stalled / blocked: 13 open PRs, all Oct 5–17 — rig standards, render tools, a build fix, CI guards. Nothing merged in over a month.
- Next step: Merge the build fix (#41) and the rig standard (#47) first, then triage the rest.

### M.-Engine- — the M Engine app
- What it is: "Be like me" — an Android/Kotlin engine app with a supervisor daemon.
- Live / working: Last commit Oct 27 (bulk stamp). 19 open issues.
- Stalled / blocked: 19 open PRs — mostly Dependabot bumps from Aug–Sep, plus a supervisor fix (#24) and a money-first note (#25, Nov 11). The dependency PRs are stale.
- Next step: Close the stale Dependabot PRs, merge the supervisor fix.

### M-Hero-Simulator- — the hero sim RPG
- What it is: Hero sim RPG / fighter / open world sandbox.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (rules only).
- Stalled / blocked: Quiet since October.
- Next step: Park it or pick one system to build.

### GAME-Emulator — the game library manager
- What it is: A local-first intake and library manager for game files.
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs — rules plus a Libretro worker PR (#1) from Oct 4.
- Stalled / blocked: The Libretro worker PR has sat for 7 weeks.
- Next step: Merge or close PR #1.

### BioMechania — the biomech game
- What it is: A game project with a Godot build, a base game, and a roster. (No README, no description — this is from its file layout.)
- Live / working: Last commit Oct 14. 4 open PRs, all rules/docs.
- Stalled / blocked: Quiet for 5 weeks.
- Next step: Write a one-paragraph README so the repo explains itself, then decide its next build.

### theyard — the Yard web app
- What it is: A web app (Vercel) called The Yard. (No README, no description.)
- Live / working: Last commit Oct 27 (bulk stamp). 0 open PRs.
- Stalled / blocked: Quiet. No description of what it does.
- Next step: Write a README, or archive it if it is done.

### texture-customizer — the texture tool
- What it is: A small web app (PWA) for customizing textures.
- Live / working: Last commit Oct 27 (bulk stamp). 0 open PRs.
- Stalled / blocked: Quiet. Small, finished-looking tool.
- Next step: Nothing unless a lane needs it.

### doa4 — the DOA4 teardown
- What it is: DOA4 (Xbox 360) teardown working dir — extraction reports, carved models, tools, ISO pieces.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (rules only).
- Stalled / blocked: Quiet since Oct 17.
- Next step: Nothing until a lane needs DOA4 parts.

### def-jam-fight-for-ny — the Def Jam ISO
- What it is: Def Jam: Fight for NY ISO (PS2), with lane logs and a resume script.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs (rules only).
- Stalled / blocked: Quiet since Oct 17.
- Next step: Nothing until a lane needs Def Jam parts.

### God-Mode-OS / God-Mode-OS-D3MN / God-Mode-OS-D3MN-V2 — the custom OS line
- What they are: Three versions of Mars's custom OS ("My new os, fully custom").
- Live / working: All last committed Oct 27 (bulk stamp). V2 has a rebuild PR (#6, Oct 18) still open.
- Stalled / blocked: Three repos for one idea, all quiet for a month.
- Next step: Pick one version (V2 has the rebuild) and park the other two.

### CODEDUMMY / CODEDUMMY- — the code-learning app
- What they are: An AI code-learning app, in two repos.
- Live / working: Both last committed Oct 27 (bulk stamp). CODEDUMMY- has 1 open rules PR; CODEDUMMY has none.
- Stalled / blocked: Two repos for one app, both quiet.
- Next step: Pick one repo and park the other.

### Core-blueprint-game / Core-blueprint-og-prototype- — the Core Blueprint games
- What they are: The first core blueprint prototype and the game built on it.
- Live / working: Both last committed Oct 27 (bulk stamp). 2 rules PRs each.
- Stalled / blocked: Quiet since September.
- Next step: Park them or fold the blueprint into Bannon.

### Combat-RPG-prototype- — the combat RPG
- What it is: A combat RPG prototype.
- Live / working: Last commit Oct 27 (bulk stamp). 2 rules PRs.
- Stalled / blocked: Quiet since September.
- Next step: Park it.

### Infinity-Fighter — the 3D physics combat game
- What it is: A new 3D physics-based combat game.
- Live / working: Last commit Oct 27 (bulk stamp). 2 rules PRs.
- Stalled / blocked: Quiet since September.
- Next step: Park it or fold its physics ideas into Bannon.

### Dream-Infinite-World — the infinite world engine
- What it is: An infinite world engine.
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs (rules only).
- Stalled / blocked: Quiet since May (created May 15).
- Next step: Park it.

### URBAN-MAYHEM- — the RPG FPS
- What it is: An RPG FPS with free-flow combat, skills, and narrative branches.
- Live / working: Last commit Oct 27 (bulk stamp). 4 open PRs, including a combat-context build PR (#2) from Sep 7.
- Stalled / blocked: The combat PR has sat for 10 weeks.
- Next step: Merge or close PR #2.

### SMOKE-MIRROR-S- — "Turn on the lights..."
- What it is: A C++ project, no clear description beyond its tagline.
- Live / working: Last commit Oct 27 (bulk stamp). 1 open rules PR.
- Stalled / blocked: Quiet since September.
- Next step: Write a README or park it.

### Wrestli6game-3 — Sovereign Striker
- What it is: Sovereign Striker, a TypeScript wrestling game.
- Live / working: Active today, Nov 21 — both rules PRs were merged today. 0 open PRs.
- Stalled / blocked: Nothing open.
- Next step: Nothing — it is current.

### Breakbones-hall-of-meat — the Hall of Meat game
- What it is: The Hall of Meat game.
- Live / working: Created Oct 26. Only an init commit plus the bulk stamp. 2 open rules PRs.
- Stalled / blocked: Barely started.
- Next step: Merge the rules PRs, then decide if it gets built.

### Funnel-and-rod-fully-interactive-physics-biomechanics-simulator- — the biomechanics sim
- What it is: An interactive physics/biomechanics simulator ("play with your models").
- Live / working: Last commit Oct 27 (bulk stamp). 0 open PRs.
- Stalled / blocked: Quiet since September.
- Next step: Park it.

### blend-physics-playground — the Blender physics playground
- What it is: Blender physics simulation experiments and demos.
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs (rules only).
- Stalled / blocked: Quiet. Another physics-playground cousin.
- Next step: Fold into the physics-playground decision.

### os-harvest — the open-source harvest
- What it is: Open-source harvest — free API integrations.
- Live / working: Last commit Oct 27 (bulk stamp). 3 open PRs (rules only).
- Stalled / blocked: Quiet since October.
- Next step: Park it or use it as the pull-in list for the full-sweep work.

### pocket-studio — the mobile production hub
- What it is: Pocket Studio v2 — mobile production hub.
- Live / working: Last commit Nov 15 (page visuals, glitch-fx fix). 4 open PRs (rules + owner laws).
- Stalled / blocked: The owner-laws PR (#8) has sat since Nov 16.
- Next step: Merge PR #8.

### wizard-gang-voice-pipe — the Wizard Gang voice pipeline
- What it is: Private voice render pipeline for Wizard Gang — GitHub Actions runs Chatterbox TTS on free runners.
- Live / working: Last commit Nov 15 (pre-publish QC gate). 2 open rules PRs.
- Stalled / blocked: Nothing blocked.
- Next step: Merge or close the rules PRs.

### video-fix-tools — the animation fix pipeline
- What it is: Open-source animation pipeline — tools for fixing AI-generated video back to 2D cartoon style.
- Live / working: Last commit Oct 27 (bulk stamp). 1 open rules PR.
- Stalled / blocked: Quiet since October.
- Next step: Park it or use it in the next animation pass.

### TRIPPEDD-Animation-Studio — the 3D animation pipeline
- What it is: TRIPPEDD 3D animation/CGI pipeline — single source of truth.
- Live / working: Last commit Oct 27 (bulk stamp). 4 open PRs, including a house-style kits PR (#9) from Oct 29.
- Stalled / blocked: The house-style PR has sat for 3 weeks.
- Next step: Merge or close PR #9.

### God-Molecule-Show-Studio — the God Molecule show
- What it is: God Molecule by TRIPPEDD Production studios.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open PRs — Ashes rig repair (#34) and head-turn fix (#35), both late October.
- Stalled / blocked: Both rig PRs unmerged for 3 weeks.
- Next step: Merge #34 then #35 (they stack).

### God-molecule-production-stage — God Molecule production tooling
- What it is: Animation and Blender tooling for God Molecule.
- Live / working: Last commit Oct 27 (bulk stamp). 0 open PRs.
- Stalled / blocked: Quiet.
- Next step: Park it.

### Goodville-Show — the Goodville animated series
- What it is: Goodville animated series — a gag family inside TRIPPEDD EP01.
- Live / working: Last commit Oct 27 (bulk stamp). 1 open rules PR.
- Stalled / blocked: Quiet since October.
- Next step: Park it.

### mystery-coast-ghosted — the Mystery Coast show
- What it is: Mystery Coast: Ghosted — TRIPPEDD show. Scooby-Doo + Space Ghost Coast to Coast + ATHF.
- Live / working: Last commit Oct 27 (bulk stamp). 1 open rules PR.
- Stalled / blocked: Quiet since October.
- Next step: Park it.

### johnny-test-parody — the Johnny Test parody
- What it is: Johnny Test, but the tests are on Johnny himself.
- Live / working: Last commit Oct 27 (bulk stamp). 0 open PRs.
- Stalled / blocked: Quiet. Joke repo.
- Next step: Nothing.

### Grok-Animation-Project — the animation production hub
- What it is: Professional animation production hub for Mochiichao and related shows — timing rules, studio research, pipeline.
- Live / working: Last commit Oct 31. 0 open PRs.
- Stalled / blocked: Quiet since Oct 31.
- Next step: Use it as the timing/pipeline reference for the next show pass.

### BlairWitch — the puppet animation creator
- What it is: BlairWitch — rig, sheet, and puppet creator for 2D puppet animation production.
- Live / working: Last commit Oct 30. 0 open PRs. Last commit says "v5 landing + lane paused note (owner order)."
- Stalled / blocked: Paused on Mars's order.
- Next step: Nothing until he unpauses it.

### finish-gate — the EP01 finish gate
- What it is: EP01 (Mochiichao show Episode 1) finish-gate — governed proof gates, calibration, evidence.
- Live / working: Last commit Oct 30. 0 open PRs.
- Stalled / blocked: CALIB-03 is NOT DONE (8/10, PIN-005 failing). The gate is the blocker, by design.
- Next step: Fix PIN-005 or change the gate.

### teardown-reference-library — the teardown study library
- What it is: Private staging of public modding tools, decompilations, and open-source study code for the Mochiichao teardown programme. Study reference only.
- Live / working: Last commit Oct 30. 2 open rules PRs.
- Stalled / blocked: Quiet since Oct 30.
- Next step: Nothing — reference library, use as needed.

### pokemon-code-study — the Pokemon code study archive
- What it is: Private study archive of public Pokemon decompilation/disassembly code (pret + community).
- Live / working: Last commit Oct 28. 2 open rules PRs.
- Stalled / blocked: Quiet since Oct 28.
- Next step: Nothing — reference archive.

### samurai-jack-repo — the Samurai Jack study archive
- What it is: Samurai Jack / Primal study archive — wordless-storytelling craft, episode structure, transcripts.
- Live / working: Last commit Oct 28. 0 open PRs.
- Stalled / blocked: Quiet. Study archive.
- Next step: Nothing — reference archive.

### animation-research-library — the animation research library
- What it is: Legal public-domain / Creative Commons animation research library.
- Live / working: Last commit Oct 27 (bulk stamp). 2 open rules PRs.
- Stalled / blocked: Quiet.
- Next step: Nothing — reference library.

### CloudDog-Muse-Storage-Disc-Assistant — the disk-space tool
- What it is: Makes space for Muse (and other AI agents). Public.
- Live / working: Last commit Oct 27 (bulk stamp). 1 open rules PR.
- Stalled / blocked: Quiet since October.
- Next step: Park it or use it in the next disk-clear round.

## The archive families (grouped)

These are storage, study archives, and near-duplicates. No code is being written in them. They are listed here so the count is complete.

### Cartoon Network gigaleak archives — 36 repos
One private repo per show, all created Oct 12–20, all study-only production materials: adventure-time, bakugan, billy-mandy, bonus-non-cn (public), camp-lazlo, cartoon-vault, cow-and-chicken, cow-chicken, dexters-lab, documents-archive, duck-dodgers, ed-edd-n-eddy, fosters, fosters-home, grim-adventures, gumball, gym-partner, i-am-weasel, johnny-bravo, johnny-test, kids-next-door, looney-tunes, mgm-shorts, my-gym-partner, ok-ko, pink-panther, powerpuff-girls, powerpuff-girls-special, regular-show, robot-chicken, scooby-doo, scooby-doo-mystery-inc, space-ghost, teen-titans, wabbit. Plus cn-gigaleak-chowder (Oct 27, Mochiichao donor repo).
- State: Archives. No open PRs checked in detail; most show 0–2 open issues.
- Next step: None. Leave them as study material.

### Teardown repos — 11 repos
One per game, all created Oct 30, all feeding Mochiichao (or Fire Pro / Western Heart): teardown-bw2, teardown-fallout, teardown-fire-pro, teardown-hgss, teardown-persona5, teardown-shadow-of-war, teardown-skyrim-se, teardown-spore, teardown-tekken7, teardown-yakuza, plus teardown-reference-library (covered above).
- State: Teardown notes landed Oct 30. Each has 2 open issues. Their ports into Mochiichao-Diamond sit as unmerged PRs (#49–#58).
- Next step: Merge or drop the Diamond ports (see Mochiichao-Diamond above).

### Brutal Fist versions — 14 repos
Brutal-Fist (covered above) plus 13 version repos: brutalfistgrokversion, brutalfistgrokversiontwo, brutalfistgrokversionthree, brutalfistgrokversionfour, brutalfistgrokversionfive, brutalfistgrokversionsix, brutalfistgrokversionseven, brutalfistgrokversioneight, brutalfistgrokversion9, brutalfistgrokversionten, brutalfistgrokversiontenpointfive, brutalfistgrokversion12, brutalfist11.
- State: All stamped Oct 27. Version ten has 10 open issues, version 12 has 5. No real work since September.
- Next step: Keep Brutal-Fist as the one live repo. Archive or delete the version siblings once anything worth keeping is copied over.

### Storage and backup repos
- clouddog-storage — CloudDog bulk store (verified file mirrors, releases named clouddog-YYYYMMDD). Private.
- box-storage — Grok Bot box disk offload (old renders, frames, playtest captures). Private.
- box-orphans — Box orphan backups 2026-10-14. Private.
- drive-storage — Permanent storage for Drive assets (models, animations, audio). Private.
- google-drive-repo — Overflow/backup home for Google Drive contents, as release assets. Private.
- wizard-gang-storage — Second-copy archive of Wizard Gang production assets. Private.
- mochiichao-staging-vault — Private binary staging vault (split-part archives + manifests). Private.
- chimera-roms / chimera-rom-nomercy — Chunked game ROMs for the Chimera Emulator Hub. Private.
- vendor-tools — Vendor software tools as release assets. Public.
- torbox-range-runner — Range-extraction runner (streams byte slices of a remote zip to GitHub releases). Code only. Public.
- agent-memory — Private backup of an agent's MEMORY.md. Private.
- Moneymachine-private — Private copy of mfluidmusic/Moneymachine. Private.
- M-OS-Daywalker-private — Private copy of mfluidmusic/M-OS-Daywalker. Private.
- Tekken3Recompiled-private — Private copy of the Tekken 3 recompiled repo (full history). Private.
- Mochiichao-Diamond-Version-2d--mirror — Private mirror of mfluidmusic/Mochiichao-Diamond-Version-2d-. Private.
- pokebw2-private-reference — Private reference mirror for the pokebw2 decomp submodule. Private.
- steal-like-artist-archive — Study archive: game leaks and pull-in materials (study only, never redistribute). Private.
- disney-tva-bbb-pulls — Disney TVA pitch/show bibles + Big Buck Bunny production files. Study only. Private.
- scarlett-work-archive / madelyn-work-archive / genex-archive / ts-spaces-archive / toon-mash-studio-archive / concrete-dragon-launch-archive / animation-techniques-archive / 3d-toolkit-archive — One-time work backups from Oct 15. Private.
- AshLane-prototype — RETIRED prototype. Active dev moved to AshLanev2. Public.
- dream-girl-disapproved-art — Disapproved Dream Girl art. Record only, not for use as likeness references. Private.
- State: All storage/backup. No code work expected.
- Next step: None. Leave them.

## Where GitHub and local notes disagree

- **Bannon's "last updated" date.** GitHub search says Oct 27, but the real commit history shows commits through today, Nov 21. Trust the commits.
- **Bannon PR #223.** Local notes from Nov 21 said it was still open. It is not in the open-PR list pulled today (21 open PRs, #116–#246 range, no #223). It was likely merged or closed since the note was written.
- **MPersona PR #3.** Local notes and GitHub agree: Batch 5 is open, unmerged, awaiting Mars.
- **western-heart PR #1816.** Local notes and GitHub agree: the license-rule PR is open.
- **ConcreteDragon itch page.** Local notes say the live itch.io page supersedes the repo's stale PUBLISHING.md. GitHub agrees the docs PR (#74) is still open.

## The 3 most important stalled/blocked items

1. **Bannon is still not proven on Mars's phone.** The fix deployed today (Nov 21) but he has not retested. 21 open PRs — waves 3a/3c/3g, JOEMASHUPS mods, 169 animation clips, arenas — are stacked behind a game that is not yet playable for him. Nothing else matters more than the retest.
2. **MPersona Batch 5 (PR #3) is built and waiting on one decision.** Forge3D avatar, local voice, outbound calls — done, tested (63/63 new tests), mergeable. It has sat since Nov 20 because Mars has not said merge. One tap unblocks it.
3. **The PR pile is the bottleneck everywhere else.** 285 open PRs in the detail set. western-heart has 30 (teardowns + translations), Mochiichao-Crystal has 24 (M1 playable start + fixes), physics-playground-pwa has 23, Bannon has 21. 52 of the total are the two Nov 19–20 rules PRs that could be batch-merged in minutes. The rest need a merge pass, oldest first, or they rot.

## Raw data

- Repo list (170, with dates/descriptions): `repos.tsv` and `repos.json` in this folder.
- Per-repo commits + open PRs (81 repos): `survey-summary.txt` and `data/` in this folder.
- Survey script: `survey.py` in this folder.
