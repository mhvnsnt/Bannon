# Bannon — all MDs landed (consolidated record)

Date: 2026-11-22. Owner instruction: all workspace Bannon records and bricks to be 100 percent wired in, into the playable deployable build, merged into main. Chat delivery is inline text only — this file is the repo record, not a chat message.

## Headline counts (verified this run)
- Top-level workspace records: 128 bannon-*.md files, 3,838,255 bytes total.
- All MDs under bannon-* directories: 583 files (includes lane notes, CHECKPOINT files, SDK/manual docs).
- Core draft bricks verified: 18 HTML bricks, all node --check PASS (script extracted and checked).
- Core registries verified: 8 JSON files parse as valid JSON.
- GLB assets in workspace: 207 files, 597,054,124 bytes — NOT copied into the landing pack (too large for a text push; needs git LFS / Releases / VM push).
- Landed into the repo branch: 0. Landed into the playable build: 0. Merged to main: 0.
- Landing pack built in workspace: bannon-land-all/ — 155 files, 5.5 MB (128 docs + 18 bricks + registries + index/checkpoint). It is staged and ready; it is NOT in the repo yet.

## Blocker — exact, in plain words
There is no GitHub login in this sandbox and no local copy of the Bannon repo. `gh auth status` says: You are not logged into any GitHub hosts. To log in, run: gh auth login. `git ls-remote https://github.com/mhvnsnt/Bannon.git HEAD` fails with: fatal: could not read Username for 'https://github.com': No such device or address. There is no ~/workspace/.git. The repo is private, so it cannot be cloned without a login. That blocks: creating branch muse/land-all-bannon-docs-bricks, opening a PR, merging to main, running append_bricks.py, and updating the two deploy lists in the repo.
What unblocks it: the owner creates a fine-grained personal access token for repo mhvnsnt/Bannon only (Contents + Pull Requests read/write, 90 days) and logs in with `gh auth login --with-token` on a git-authed machine, or shares the VM SSH key through the Secure Vault (never in chat). No other step can substitute for that.
Live-build check this run: http://132.145.194.139/bannon/BANNON_v150.html returned HTTP 200 but only 663,248 bytes (earlier verified size was 5,614,597 bytes), and grep found 0 occurrences of the new bricks (TIER0, HIDDEN_PROPS, DIVING_FINISHERS, MOVESET_CREATOR, COMEBACKS). So nothing new is live, and the live size change is itself unverified — do not treat the live build as proven until a fresh phone_play census runs on a git-authed machine.

## Core bricks — verification and landing status
- BANNON_WEAPONS_2K26.html — Weapons — 13 real 2K26 weapon GLBs, 470,729 tris. Syntax: PASS. Landing: not in repo, not live.
- BANNON_CAGES.html — Cages — HIAC / Chamber / TLC / WarGames specs. Syntax: PASS. Landing: not in repo, not live.
- BANNON_MITB.html — Money in the Bank — briefcase, ladder, cash-in. Syntax: PASS. Landing: not in repo, not live.
- BANNON_MATCH_ENGINES.html — Shared match engines — multi-man, entry queue, win checks. Syntax: PASS. Landing: not in repo, not live.
- BANNON_DIVING_FINISHERS.html (diving-finishers) — Diving finishers — finisher routes, never a generic dive. Syntax: PASS. Landing: not in repo, not live.
- BANNON_DIVING_FINISHERS.html (precracked-removed) — Diving finishers + Break-Out Finisher + backstage OMGs. Syntax: PASS. Landing: not in repo, not live.
- BANNON_OMG_MATCHCREATOR.html — OMG gating + Match Creator builder. Syntax: PASS. Landing: not in repo, not live.
- BANNON_COMEBACKS_MULTIMAN.html — Comebacks + multi-man engine, 27/27 self-test. Syntax: PASS. Landing: not in repo, not live.
- BANNON_GAMEPLAY_SYSTEMS.html — Removed gameplay systems as opt-in options, 30 assertions. Syntax: PASS. Landing: not in repo, not live.
- BANNON_MATCHTYPES_MODES.html — Match types and modes, 68 exports. Syntax: PASS. Landing: not in repo, not live.
- BANNON_FILL_GAPS_WIRING.html — Clip resolver + playMatch tick hook, 19/19 harness. Syntax: PASS. Landing: not in repo, not live.
- BANNON_INTERGENDER_BLOOD.html — Intergender parity + ungated blood. Syntax: PASS. Landing: not in repo, not live.
- BANNON_CREATE_A_STORY.html — Create-A-Story — 16 scene kinds, offline export. Syntax: PASS. Landing: not in repo, not live.
- BANNON_MOVESET_CREATOR.html — Moveset creator — 35 mod moves, finisher slot starts empty. Syntax: PASS. Landing: not in repo, not live.
- demo.html — Finn Balor vs Big Cass demo — bind pose only until a decoded clip lands. Syntax: PASS. Landing: not in repo, not live.
- BANNON_RING_NSIDED.html — Six/eight-sided rings — Lucha (TNA), Bannon, Shinobi, Octagon. Syntax: PASS. Landing: not in repo, not live.
- BANNON_HIDDEN_ASSETS.html — Hidden assets browser. Syntax: PASS. Landing: not in repo, not live.
- BANNON_HIDDEN_PROPS_PICKER.html — Hidden props picker — 819 props, 128 spots. Syntax: PASS. Landing: not in repo, not live.

Registries verified as valid JSON: BANNON_HIDDEN_PROPS_REGISTRY.json (819 props), BANNON_HIDDEN_PROPS_WIRED.json, MOVESET_CREATOR_MOVES.json (35 moves), BANNON_REMOVED_MATCHTYPES.json, BANNON_COMMUNITY_FEATURES.json (40 entries), BANNON_PRECRACKED_SOURCES.json (91 rows), FREE_TOOLS_REGISTRY.json, MOD_MOVES_REGISTRY.json (137 clips).

## Append fix (must run before any append, or it double-appends)
append_bricks.py builds its markers from filenames (underscores, e.g. 2K26_MODES) but the bricks use spaces (e.g. 2K26 MODES). Running it unpatched would double-append. Fix: normalise the marker the same way in both places (replace spaces with underscores when building the marker, or the reverse) and test on one brick first. Then add to the BRICKS list: BANNON_2K26_TIER0, modes, creation, hidden assets, ring N-sided, weapons, diving finishers, comebacks, intergender, moveset creator. No local copy of append_bricks.py exists in this workspace, so the fix could not be applied or tested here — it must be applied in the repo checkout.
Both deploy lists must gain the new paths: build_deploy_tree.py WHOLE_DIRS and bundle_apk_assets.cjs — including assets/props/2k26/, assets/moves/2k26/clips-animit/, and the new tools bricks — or they 404 on the phone.

## All 128 top-level records
- bannon-100-a1-sdb-textures.md — Bannon "get everything wired 100%" — A1 Tier 0 + Sdb + 2K19 textures + phone_play census
- bannon-100-cak-route.md — Bannon — .cak extraction route ("get everything wired 100%")
- bannon-100-github-route.md — Bannon "get everything wired 100%" — GitHub route check
- bannon-100-mcd-props.md — Bannon .mcd→GLB batch + PropsSets decode — 2026-11-22
- bannon-2k-art-replacement-map.md — Bannon — 2K's version of all that stuff: exact replacement map
- bannon-2k-quality-phone-pwa.md — Bannon — WWE 2K quality bar, and making it phone / PWA-ready
- bannon-2k19-texture-hunt.md — Bannon 2K19 arena PAC texture hunt — findings
- bannon-2k26-100-percent-execution.md — Bannon — WWE 2K26 to 100%: execution record
- bannon-2k26-data-live-wiring.md — Bannon — wire WWE 2K26 data LIVE into the game, from the actual commercial source
- bannon-2k26-mods-pull-in.md — Bannon — WWE 2K26 mods pull-in (pulled today, 2026-11-22)
- bannon-2k26-show-universe-island.md — Bannon — WWE 2K26 Create-A-Show / Universe / Island pull-in plan, to 100%
- bannon-2k26-to-100-percent.md — Bannon — WWE 2K26 to 100%: execution plan + re-baseline
- bannon-617k-tris-plan.md — Bannon — 617k tris phone-speed plan (diagnostic only, no code changed)
- bannon-HANDOFF-2K26-100-percent.md — Bannon — WWE 2K26 to 100%: handoff for any agent picking this up
- bannon-actual-versions-done.md — Bannon — actual versions, done
- bannon-all-animations-clips-sources.md — Bannon — All animations & clips wired up + where the named moves come from
- bannon-all-textured-retextured.md — All textured first (real games), then retextured to Bannon canon
- bannon-animations-plan.md — Bannon — animations plan: chop-only to all moves, all games, merged into the playable build
- bannon-arenas-audit.md — Bannon — arena audit (every arena in hand)
- bannon-batch-A1-prep.md — Batch A1 — Tier 0 bf02 decodes: ready-to-run sheet (VM)
- bannon-bk2-videos-voiceovers-all-modes.md — BK2 videos + generative book videos + voiceovers — replacing ALL 2K parts in Showcase, Universe, Island
- bannon-branded-rings-rebrand.md — Bannon — branded rings, rebranded to Bannon canon
- bannon-branding-measurements.md — Bannon branding — surface measurements
- bannon-cak-extracted-report.md — Bannon .CAK / Mod-Zip Extraction Report
- bannon-cak-mcd-extraction.md — Bannon .cak / .mcd extraction — report 2026-11-22
- bannon-cak-vm-restore.md — Bannon — .cak / mod-zip packs processed + Oracle VM restore
- bannon-closed-source-closest-equivalents.md — Bannon — Closed / closed-source / unbuyable items: closest obtainable equivalents, 100% wired up
- bannon-comebacks-multiman-caveats.md — Bannon — Comebacks, multi-man matches, and ALL the caveats people want back
- bannon-creator-freedom.md — Bannon — arena/show creator freedom vs WWE 2K26, 100%
- bannon-crowd-plan.md — Bannon — crowd plan: FIX 3, builder, impostors, safest cut, placement
- bannon-decisions-answered-from-code.md — Bannon — 27 owner decisions: answered from code, or owner-only
- bannon-decisions-clarified.md — Bannon — owner clarifications researched, 2026-11-22
- bannon-deep-study-all-systems.md — Bannon — Deep Study of All Target Systems
- bannon-diving-finishers-caveats.md — Bannon — Diving finishers + removed-features caveats: wiring table
- bannon-diving-finishers-clips.md — Bannon — Diving finishers: clip search (2K26 banks + everything in hand)
- bannon-diving-finishers.md — Bannon — Diving finishers from everywhere, wired like the old games
- bannon-dynasty-labyrinth-spec.md — Dynasty's Labyrinth — Book-Grounded Spec (Q7 missing arenas)
- bannon-euphoria-endorphin-legit.md — Bannon — Euphoria / Endorphin, the legitimate path to 100% wired in
- bannon-everything-wired-100.md — Bannon — Everything Wired 100%: execution record
- bannon-everything-wired-done.md — Bannon — Everything Wired: completion record
- bannon-faceclub-shinobi-island.md — Face Club becomes Shinobi Island — Shinobi 99 / Level 99 reskin
- bannon-fans-implementation-plan.md — Bannon — fans, implementation-ready plan (all 5 approved steps + ring steps)
- bannon-fill-all-gaps-live.md — Fill ALL the gaps — get everything live
- bannon-finish-here.md — Bannon — finish-everything-doable-here (2026-11-22)
- bannon-free-stuff-wired-art.md — Bannon — All the free best stuff, pulled in and wired up + all the game art
- bannon-gap-2k26.md — Bannon — WWE 2K26: what is still NOT done (gap audit)
- bannon-gap-other-games.md — Bannon — gap audit: everything still not done, all games EXCEPT WWE 2K26
- bannon-gap5-rebrands.md — Gap list item 5 — Bannon rebrands, APPROVED, free-only
- bannon-gm-jcw-nuketown-source.md — GM Construct / JCW / NetFed / Nuketown / Sandlot — where did they come from?
- bannon-hidden-arenas-catalogue.md — Bannon — Hidden / unused arena content catalogue
- bannon-hidden-assets-unhidden.md — Bannon — Hidden 2K26 assets, unhidden and wired (draft)
- bannon-hidden-props-catalogue.md — Bannon — WWE 2K26 hidden props catalogue (full `Props/` parse)
- bannon-hidden-systems-catalogue.md — Bannon — WWE 2K26 hidden / unused systems catalogue (beyond Props/)
- bannon-how-2k-builds-it.md — How WWE 2K builds it — and how Bannon builds the same thing in Blender
- bannon-list-1-to-6-done.md — Bannon — list items 1–6, done (consolidated 2026-11-22)
- bannon-list1-faceclub-done.md — Face Club texturing — DONE (List 1, Task 1) — 2026-11-22
- bannon-list2-tna-rebrand-done.md — TNA six-sided ring — rebranded LUCHA ETERNAL + wired in — DONE
- bannon-list3-cak-done.md — Bannon — List 3: .cak extraction, all packs, Colosseum first — DONE (with 2 hard blocks)
- bannon-list4-mcd-tier0-done.md — Task 4 — .mcd to GLB (13 weapons) + Tier 0 bf02 + announce-table — DONE / BLOCKED items
- bannon-list5-optimizer-2k19-done.md — Task 5 — 2K-quality optimizer finish + 2K19 arena embed + fresh phone census
- bannon-list6-sketchfab-eras-chamber-done.md — Bannon — List 6: Sketchfab MMA Octagon + Eras .cak + OG Chamber + eight-sided real source
- bannon-matchtypes-bannon-inventory.md — Bannon — Match Types Inventory (every type laid out anywhere, not yet fully built)
- bannon-matchtypes-expanded-wiring.md — Bannon — Match Types Expanded + Wiring Record
- bannon-matchtypes-other-games-setup.md — Bannon — Match Types: 2K26 Setup vs Other-Game Setup vs Bannon Mapping
- bannon-missing-append-merge.md — Bannon missing-list lane 7 — append + sync + census + merge queue + wiring registry
- bannon-missing-arenas.md — Bannon — Q7: Make all the missing arenas (Dynasty's Labyrinth first)
- bannon-missing-art-assets.md — Bannon missing-list lane 6 — art assets audit
- bannon-missing-cak-announce.md — Bannon missing-list lane 3 — .cak extraction + announce-table mesh measurement
- bannon-missing-list-done.md — Bannon — still-missing list: DONE / wired / live status
- bannon-missing-tier0-sdb.md — Bannon missing-list lane 2 — Tier 0 bf02 decode + Sdb decode status (verified live)
- bannon-missing-txt-showcase.md — Bannon missing-list lane 1 — TXT grep + 2K22–25 Showcase files
- bannon-missing-ui-bk2.md — Bannon missing-list lane 4 — UI screen-file extraction + .bk2 study
- bannon-missing-voice-music.md — Bannon missing-list lane 5 — voiceover/TTS + music picks (closes the §2J GAP)
- bannon-modded-move-packs-moveset.md — Bannon — Modded move packs wired into the moveset creator (best-rig demo)
- bannon-other-wrestling-games-survey.md — Bannon — Other Wrestling Games Survey: fold-ins on top of WWE 2K26
- bannon-ottr-promotions-arenas.md — Bannon — Off The Top Rope books → arenas & shows
- bannon-paid-mods-watchlist.md — Bannon — paid mods watchlist (one-time list)
- bannon-predecoded-decode.md — Bannon pre-decoded decode record
- bannon-predecoded-everything.md — Bannon — Get everything pre-decoded
- bannon-predecoded-inventory.md — Bannon — already-decoded / already-extracted inventory (in hand, 2026-11-22)
- bannon-predecoded-pullin.md — Bannon — pre-decoded pull-in record
- bannon-push-merge-all.md — Bannon — Push / merge-all record, 2026-11-22
- bannon-put-together-fighters-animations.md — Bannon — fighters / rigs / animations: everything NOT put together like WWE 2K26
- bannon-put-together-like-2k26.md — Bannon — What Else Needs To Be Fully Put Together Just Like WWE 2K26 Code
- bannon-put-together-matches-modes.md — Bannon — put together like WWE 2K26: full audit of matches, modes, menus, shows — and what else is not
- bannon-put-together-physics-deploy.md — Bannon — put together like 2K26? Audit: weapons / cages / physics / camera / deploy
- bannon-put-together-ring-arena.md — Bannon ring/arena assembly audit — put together like WWE 2K26
- bannon-registry-wired-merge.md — Registry wired + rings merged — plain-words record (2026-11-22)
- bannon-remaining-textures.md — Bannon — remaining untextured pieces: texture record
- bannon-removed-features-gameplay.md — Bannon — Removed WWE 2K Gameplay Systems (research)
- bannon-removed-features-ladder-cage.md — Removed WWE 2K features — ladder / cage / high spots
- bannon-removed-features-modes.md — Bannon — Removed WWE 2K features: MODES, MATCH TYPES & PRESENTATION
- bannon-removed-features.md — Bannon — Removed WWE 2K features: master research + wiring plan
- bannon-retexture-bannon-canon.md — Bannon-canon retexture — textured arenas/rings
- bannon-ring-kit-plan.md — Bannon — ring kit plan: get the placed ring to ≤40k tris
- bannon-ring-types-assignments.md — Bannon — ring types across the 17 canon brands
- bannon-ringkit-turnbuckle-fix.md — Bannon ring-kit turnbuckle fix — nothing floats anymore
- bannon-sdks-decomp-recomp.md — Bannon — SDKs / decomp / recomp projects to pull in and wire up
- bannon-sdks-free-log.md — Bannon — Freest possible SDKs: pull-in log
- bannon-sdks-pull-in-log.md — Bannon — SDK pull-in log
- bannon-shinobi-lighting-crowd.md — Shinobi Island — lighting + crowd
- bannon-springboard-announce-table-finishers.md — Bannon — Springboard + announce-table / ladder-surface finishers: YOUR finisher from everywhere
- bannon-stages-textured-complete.md — Bannon stages textured — status record
- bannon-steps-placement.md — Bannon — ring steps: WWE 2K26 default placement + creator moveability
- bannon-story-mode-cutscene-videos.md — Bannon Story Mode — Cutscene Videos (MP4, generative)
- bannon-story-mode-objectives-count.md — Story Mode — Pick-a-Character Variable Objectives + RTR Cutscenes, and the Match Counts
- bannon-story-mode-showcase-base.md — Story Mode base = ALL WWE Showcase modes, pulled exactly, then reskinned with Bannon stuff
- bannon-story-mode.md — Bannon — Story Mode (Showcase renamed, built from the books)
- bannon-study-unreleased-games.md — Bannon — study: Casual Pro Wrestling, Neckbreaker, Ultra Violence
- bannon-systems-physics-mechanics.md — Bannon — systems / physics / mechanics to pull in
- bannon-tna-impact-ps2.md — TNA Impact PS2 — landing into Bannon
- bannon-tris-file-table.md — Bannon — 617k tris, Step 1: per-GLB / per-group tri-count table
- bannon-unblock-cluster-a-access-repo.md — Bannon — Cluster A unblock: access / repo / build
- bannon-unblock-cluster-b-extraction.md — Bannon — Cluster B unblock: game-file extraction / conversion
- bannon-unblock-cluster-c-content.md — Bannon unblock — cluster C: content acquisition / media
- bannon-unblock-everything.md — Bannon — Unblock EVERYTHING: industry-standard / commercial-source unblock per blocker
- bannon-universal-animations-plan.md — Bannon — universal animations plan: ALL animations, 100%, on ALL rigs, merged into the playable build
- bannon-visual-check-wh-prs.md — Visual-check list — four Western Heart PRs (for the Bannon chat)
- bannon-vm-restore-report.md — Bannon Oracle VM — Restore / Verify Report
- bannon-weapons-cages-matchtypes-menus-part-matchtypes.md — Bannon — match types, Money in the Bank, Hell in a Cell, Elimination Chamber
- bannon-weapons-cages-matchtypes-menus-part-menus.md — Bannon — menus / systems mapped to WWE 2K26 (menus part)
- bannon-weapons-cages-matchtypes-menus-part-weapons.md — Bannon — Weapons & Cages (part: weapons)
- bannon-weapons-cages-matchtypes-menus.md — Bannon — Weapons, Cages, Match Types, Menus
- bannon-what-else-to-do.md — Bannon — what else to do: finish list + gap list
- bannon-wired-append-a1.md — Bannon — wired append + Batch A1/A2 lane record
- bannon-wired-rings.md — Bannon — rings wiring + real-sources lane record
- bannon-wired-shows-branding-phone.md — Bannon — shows / Universe / Island + branding + phone/PWA lane record
- bannon-wired-weapons-cages-mitb.md — Bannon — wired: weapons / cages / MITB / match types (lane record)
- bannon-wiring-weapons-cages-mitb.md — Bannon — wiring record: weapons, cages, MITB, 33 match types

## What is already in the repo / live (not new)
Live on the playable build, verified earlier: 2K26 ring kit (PR 351) and the chop clip 4662 (PR 353) only. Merged earlier: PR 391 rings wiring, PR 392 gap-5 rebrands is open, PR 395 hidden-props registry is open. Everything in this landing pack is additional to that.

## Next steps on a git-authed machine, in order
1. Owner supplies the token / VM key as above. 2. Clone mhvnsnt/Bannon, checkout muse/web-upgrade, create branch muse/land-all-bannon-docs-bricks, CHECKPOINT first. 3. Copy bannon-land-all/docs into docs/, tools into tools/, registries into their asset paths, GLBs via LFS/Releases/VM push (not a text push). 4. Apply the append marker fix, add the missing bricks, update both deploy lists. 5. Run append, fresh phone_play census, verify on the live build. 6. Open PR to muse/web-upgrade, then to main under the owner standing instruction (branch, PR, merge, no force).
