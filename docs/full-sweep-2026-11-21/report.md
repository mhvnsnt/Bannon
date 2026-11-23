# The Full Sweep — everything Mars is working on, and what to do with it

Written 2026-11-21. Plain language on purpose. Short sentences.

Mars's order (2026-11-21 ~10:53): look at everything he's working on, all his repos, everything we've talked about, and everything Google One AI Pro can do; make the best use of the subscription while he has it; start making generative images for his companies, promotions, and arenas; do top-level research on industry-standard open/closed-source things to pull in and wire up, the freest way possible.

This is the consolidated report from four workstreams. Nothing here was merged, pushed, bought, or spent. Research, plans, and images only.

**The four workstream reports (full detail):**
- Repo survey: [repo-survey/report.md](sandbox://workspace/google-pro-max/repo-survey/report.md) (+ raw data: `repos.tsv`, `repos.json`, `survey-summary.txt`, `data/`)
- Google Pro maximal-use plan: [google-pro-plan/report.md](sandbox://workspace/google-pro-max/google-pro-plan/report.md)
- Images: [images/README.md](sandbox://workspace/google-pro-max/images/README.md) (+ 8 PNGs in `images/`)
- Industry-standard pull-ins: [pull-ins/report.md](sandbox://workspace/google-pro-max/pull-ins/report.md)

---

# Part 1 — The repo survey: 170 repos

**Headline numbers:** 170 repos (128 private, 42 public). 285 open pull requests across the 81 repos checked in detail. 467 open issues total. Only 28 repos were touched in November. 123 repos show an Oct 27 "updated" date — that was a bulk "working method statement" sweep, not real work; the survey grounded state in real commit history instead.

**One pattern across everything:** on Nov 19–20 a pair of docs-only PRs ("sourcing rule" + "pre-made parts first rule") went out to ~30 repos. 52 of them are still open. They are one-line rule additions, not code. Merging them in one batch clears a big chunk of the open-PR pile.

## The main projects

| Repo | What it is | State | Next step |
|---|---|---|---|
| **Bannon** | The 3D wrestling game — the main project | Active today. Phone fix deployed today (disc-read timeouts, WebGL handling, diagnostics box). 21 open PRs (waves 3a/3c/3g, JOEMASHUPS mods, 169 animation clips, arenas) | Mars retests on his phone; then merge wave PRs oldest first |
| **western-heart** | Tekken/wrestling fighting game + JP translations | Active today. 30 open PRs — most of any repo (KoC2 + VPW2 teardowns, English translations, WMXIX extraction) | Merge the finished English translations first (#1784, #1783), then teardowns |
| **MPersona** | AI companion, live v0.4.4 on Render | Batch 5 (PR #3: Forge3D avatar, local voice, outbound calls) built since Nov 20, awaiting Mars's merge call. Testing mode, no official users | Mars decides: merge PR #3 or leave it. Then he tests the live app |
| **WWE-2k-repo** | 2K26/2K25 raw files in ≤100MB pieces | Created Nov 20. Batch 006 push restarted Nov 21 ~11:08 after 3 failures, awaiting verification | Verify batch 006 landed, keep pushing batches |
| **money-machine-hq** | Money offers + research | Daily sweeps active. Top-10 guide done as PR #36, unmerged since Nov 17. Nothing earning yet | Merge PR #36. Pick one offer (AI Code Doctor is closest to cash) and finish its listing |
| **ConcreteDragon** | Street brawler, live on itch.io $4.99 | Live (Wave 6) + Ko-fi. 3 open PRs. Earns nothing yet | Merge PR #74 (itch page), decide if the Xbox lane (#71) is worth finishing |
| **ConcreteDragon2** | Sequel (Urban Reign x Def Jam) | Early, 1 open PR, no live build yet | First playable build, or park it until CD1 earns |
| **Forge3D** | Free 3D character pipeline | Quiet since Oct 27 despite the beat-Tripo3D direction. Batch 5 wires it in, but that PR is unmerged | Next build step after MPersona Batch 5 lands |
| **atlas** | Living map of Mars | 6 docs PRs (Nov 9–11) unmerged — his own words and decisions | Merge the docs PRs |
| **ontology-mixer** | Unspin philosophy tool | Quiet since Nov 9. Feeds MGuide | Nothing urgent unless MGuide needs changes |
| **mguide** | AI therapist/guide | GPU tier ran Nov 13 (ephemeral, ended). No standing deploy | Decide: permanent home or stays a prototype |
| **universal-emulator** | Every-system phone app | Plan only, created Nov 17. No code yet | First build slice, or park behind Bannon + arcade |
| **chimera-emulator-hub** | Emulator hub | Quiet. Work now lives in Bannon's arcade branch | Decide which repo is the real home of emulator work |
| **code-doctor** | AI Code Doctor offer ($75–$1,200) | Closest to cash. Blocked: leaked Bannon tokens to revoke + placeholder Fiverr link | Revoke tokens, finish the Fiverr listing, take the first buyer |

## Other active repos worth knowing

- **physics-playground-pwa** — mobile physics lab, active today, 23 open PRs (many stale drafts). Note: Mars never asked for this as a product — it's shelved, but lanes keep landing work in it. Decide what it's for; close stale drafts.
- **pokemon-arena-3d** — active today; capture pipeline hit a 403.
- **pokemon-arena-2d** — playable preservation copy; Colosseum slice landed Nov 19.
- **agent-ops** — the machine that runs the lanes (~970 PRs total, queue syncs). Nothing urgent.
- **game-reverse-engineering** — teardowns feeding Western Heart; active today (LSD decomp mirrored).
- **cape-jones** — Cape Jones show repo; daily memory syncs.
- **TRIPPEDD-Production-studios-** — animation studio pipeline; Phase 3a landing, 5 open PRs.
- **Mochiichao-Diamond** — regions wiring 77/136; 14 open PRs (10 stale teardown ports).
- **Mochiichao-Crystal** — quiet since Nov 2; 24 open PRs (M1 playable start stuck).
- **dream-girl** — anime show from real volunteers; PR #91 canon open.
- **steam-games-list** — all 88 Steam games + teardown notes; current reference.
- **whitacre-v-law / homefront / dispossessory-case** — the court case files (26DV-0118). Two repos hold the same case — consider folding into one.
- **pocket-studio** — mobile production hub; active Nov 15.
- **wizard-gang-voice-pipe** — voice pipeline; QC gate landed Nov 15.

## Quiet / parked / duplicate repos (decisions owed, not urgent)

- **Brutal-Fist** + 13 version repos — game hasn't moved in 2 months; 7 Sep animation PRs unmerged. Keep one repo, archive the siblings.
- **AshLanev2** — 13 open PRs from Oct 5–17, nothing merged in a month. Merge the build fix (#41) + rig standard (#47) first.
- **M.-Engine-** — 19 open PRs, mostly stale Dependabot bumps. Close those, merge the supervisor fix.
- **God-Mode-OS** (×3 versions), **CODEDUMMY** (×2 repos), **physics playgrounds** (×4 cousins: physics-playground-pwa, Physics-sandbox-playground-, ragdoll-wrestler, blend-physics-playground) — pick one of each, park the rest.
- **wrestling-game** — standalone wrestling game, quiet; likely absorbed by Bannon.
- **BlairWitch** — paused on Mars's order. **finish-gate** — CALIB-03 not done (PIN-005 failing).
- **God-Molecule-Show-Studio** — 2 rig PRs unmerged 3 weeks. **TRIPPEDD-Animation-Studio** — house-style PR #9 sat 3 weeks.
- **Mochiichao teardown ports** — 11 teardown repos (Oct 30); their Diamond ports sit unmerged as PRs #49–58.

## Archive families (89 repos — storage and study, no code expected)

- **36 Cartoon Network gigaleak archives** — one per show, study-only.
- **11 teardown repos** — one per game, feeding Mochiichao / Western Heart.
- **13 Brutal Fist version repos** — stale siblings (see above).
- **~29 storage/backup repos** — clouddog-storage, box-storage, drive-storage, chimera-roms, wizard-gang-storage, mochiichao-staging-vault, Oct 15 one-time work archives, private mirrors, retired AshLane-prototype, disapproved Dream Girl art.

## The 3 most important stalled/blocked items

1. **Bannon is still not proven on Mars's phone.** The fix deployed today but he hasn't retested. 21 open PRs stack behind a game he can't yet play. Nothing matters more than the retest.
2. **MPersona Batch 5 (PR #3) is built and waiting on one decision.** Forge3D avatar, local voice, outbound calls — done, 63/63 new tests, mergeable since Nov 20. One tap unblocks it.
3. **The PR pile is the bottleneck everywhere.** 285 open PRs in the detail set. 52 are the batch-mergeable rules PRs. The rest need a merge pass, oldest first, or they rot.

---

# Part 2 — Google Pro maximal-use plan

$19.99/mo for Google One AI Pro on **marquiswhitacre@gmail.com** (the Play Store account — NOT fmmg.mars@gmail.com). Full detail in the [plan report](sandbox://workspace/google-pro-max/google-pro-plan/report.md).

## The three rules

1. **Use the right account.** Every benefit only works signed in as marquiswhitacre@gmail.com. (Jules is the exception — it connects to GitHub, so it works either way.)
2. **Never keep the only copy of anything on Drive.** If the plan lapses, storage drops to 15GB. Drive is a second copy, never the only copy.
3. **The limits are shared and weekly-capped.** Deep Research, the Pro model, image making, and video all draw from one allowance. Spread heavy days apart.

## Quick wins this week (all phone-friendly, minutes each)

1. Sign into the Gemini app as marquiswhitacre@gmail.com; confirm the Pro models show.
2. Make the **Bannon canon Notebook** (Off the Top Rope notes + God Within docs) and tap Audio Overview — listen while driving. Best phone fit in the bundle.
3. Make one **Veo clip**: two wrestlers face off in a packed arena (20 credits of 1,000/mo).
4. Make **AWE / JPCW / NWC show logos** with Nano Banana Pro; save to Drive.
5. Run one **Deep Research**: what Replit / Emergent / Claude charge — feeds MPersona pricing.
6. Hand **Jules** one MPersona task: wire the Forge3D rig/animation fields through the Batch 5 backend (branch muse/batch-5-3d-v045).
7. Make one **Flow Music** track: dark Bannon menu music draft.
8. Check the **Drive transfer** is landing in the right account (118.8GB 2K files, running).
9. Claim the **$10/mo Cloud credits** (Google Developer Program, free).
10. Set a reminder: let the **YouTube Premium trial lapse Dec 13** — Premium Lite is already included.

## The full map (one concrete action per benefit per project)

The plan report has a 13-benefit × 8-project matrix. Highlights by benefit:

- **Gemini app (1M-token window):** read all Bannon canon at once and find plot holes; review the Batch 5 PR #3 diff for merge risks; rank the money-machine top-10 by fastest first sale.
- **Deep Research:** teardown of WWE 2K26 Create-A-Moveset + Island hub (Bannon reference); Replit/Emergent/Claude pricing (MPersona); top-10 digital-human tools incl. Tripo3D, GNM, MFPB (Forge3D benchmark Mars already asked for).
- **Notebook + Audio Overviews:** one notebook per project (Bannon canon, MPersona batches 2–5, money ideas + the 60+ human voices, ConcreteDragon, Forge3D, translations, arcade). Audio for driving.
- **Veo / Flow (1,000 credits/mo ≈ 50 clips):** budget — Bannon 20 clips (trailer scenes, one per show), MPersona 6, money-machine 6 (playable-ad demos — the product itself), ConcreteDragon 6, Forge3D 4 (avatar turntables proving "fully articulated, not a statue"), western-heart 3, arcade 3, ontology/atlas 2.
- **Nano Banana Pro images:** show logos/posters, app store art, Fiverr gig images, itch capsule art, Ko-fi goal art, cover art for the English game versions.
- **Flow Music (10,000 credits/mo):** entrance theme drafts, menu music, playable-ad music beds.
- **Jules coding agent:** moveset creator gaps one task each (move previews, swap move, practice play, combos, AI attributes, copy-from-superstar, button inputs); MPersona Batch 5 follow-ups + the 1 failing test; money-machine Fiverr link fix + Code Doctor landing page; ConcreteDragon itch builds packaging; Forge3D rig pass-through; phone-layout fixes for emulator pages.
- **Antigravity (needs a computer, not a phone):** sit-down sessions — Bannon phone playability fixes, MPersona Batch 6 prep, AI Code Doctor v1, Forge3D full-body pipeline.
- **Colab (200 units/mo, use or lose):** roster gap math (209 wrestlers, 235/358 slots), translation file checks, balance math, pricing math.
- **$10 Cloud credits:** Gemini API test calls (bulk canon Q&A, model comparisons, Code Doctor trial runs).
- **Gemini in Gmail/Docs/Sheets:** book drafts, launch copy, Fiverr gig text, Ko-fi page copy, release notes, help pages.
- **5TB Drive:** second copy of the 2K files (transfer running), MPersona repo snapshots, Forge3D renders/models, client deliverables, ISO/patch backups.
- **Extras:** YouTube Premium Lite (ad-free research watching), Gemini in Chrome, Gemini Tasks (daily Gmail briefing). Home Premium / Health Premium only matter if he has Nest cameras / a Fitbit.

## Monthly routine (so nothing expires unused)

Veo credits (1,000), Colab units (200), Cloud credits ($10), and Flow Music credits (10,000) reset monthly and don't roll over. Week 1: plan clips, hand Jules 2–3 tasks, refresh Notebooks, Deep Research #1. Week 2: make 20–25 Veo clips + the art batch + music batch (don't stack Veo and Deep Research on the same day). Week 3: check Jules results, run Colab work, spend the $10 credits, do the month's writing. Week 4: burn down what's left — extra Veo clips are the easiest burn. Daily: listen to one Audio Overview, watch research ad-free, check Jules results.

## Dates to remember

- **Dec 13, 2026:** YouTube Premium trial auto-renews — let it lapse.
- **Dec 17, 2026:** Oracle trial ends (separate from Google).
- **Dec 18, 2026:** TeraBox Premium+ ends; auto-renewal already cancelled (Ticket TK202611190139), no further charge.
- **Sep 11, 2027:** next Google One payment shown in Play Store — check if annual billing ($199.99/yr saves ~$40/yr).

## What NOT to buy

No extra AI credit packs. No Ultra upgrade ($99.99–$199.99/mo) — only if he hits Pro's weekly caps every week. No full YouTube Premium. No more storage past 5TB — he's nowhere near it (118.8GB transfer leaves 4.8TB+ free).

---

# Part 3 — Generative images, first batch (8 images)

All 8 are real deliverables, visually verified, saved under `~/workspace/google-pro-max/images/`. Manifest: [images/README.md](sandbox://workspace/google-pro-max/images/README.md).

**Canon found first, not guessed.** The workspace already had full brand identities in `bannon-arenas-shows/` (arena presets + PR #208 vector logos):
- **AWE** = gold `#ffcc33`, "GLOBAL SPECTACLE", starburst, stadium flagship
- **JPCW** = ice blue `#33ccff`, "STRONG STYLE", rising sun, Friday Night JPCW
- **NWC** = green `#22ff88`, "HOSTILE TAKEOVER", lightning bolt, "hijacked" mood, Monday Night NWC, NWC Warehouse

All 8 images use those exact colors/taglines/marks. BANNON branding only — no WWE/2K/RAW/SmackDown anywhere, no real wrestlers.

| # | File | What it is |
|---|---|---|
| 1 | [awe-logo.png](sandbox://workspace/google-pro-max/images/awe-logo.png) | AWE logo: gold starburst over bold gold AWE wordmark, GLOBAL SPECTACLE tagline, near-black |
| 2 | [jpcw-logo.png](sandbox://workspace/google-pro-max/images/jpcw-logo.png) | JPCW logo: ice-blue rising sun over bold JPCW wordmark, STRONG STYLE tagline, near-black |
| 3 | [nwc-logo.png](sandbox://workspace/google-pro-max/images/nwc-logo.png) | NWC logo: green lightning bolt over bold NWC wordmark, HOSTILE TAKEOVER tagline, faint glitch texture |
| 4 | [awe-arena.png](sandbox://workspace/google-pro-max/images/awe-arena.png) | AWE arena: packed gold-lit stadium, pyro, giant AWE titantron, AWE apron |
| 5 | [jpcw-arena.png](sandbox://workspace/google-pro-max/images/jpcw-arena.png) | JPCW arena: cool ice-blue spotlights and haze, JPCW titantron/apron, disciplined crowd |
| 6 | [nwc-arena.png](sandbox://workspace/google-pro-max/images/nwc-arena.png) | NWC arena: gritty industrial warehouse, green strobes and smoke, glitching NWC titantron |
| 7 | [bannon-key-art.png](sandbox://workspace/google-pro-max/images/bannon-key-art.png) | Bannon game key art: two fictional wrestlers facing off, one hoisting a gold belt, huge metallic BANNON title |
| 8 | [awe-ppv-poster.png](sandbox://workspace/google-pro-max/images/awe-ppv-poster.png) | Portrait PPV poster for AWE's big event "GLOBAL SPECTACLE": gold stadium, fireworks, two silhouetted wrestlers |

**Honest caveats (all in the README):** "GLOBAL SPECTACLE" as the event name is invented — no book PPV name for AWE was found; it reuses AWE's canon tagline. The poster's "NOV 23 • LIVE • 8PM ET / 5PM PT" date line is generator-invented placeholder text, not a real date. No full names for AWE/JPCW/NWC exist in any canon source, so none were invented. Minor cosmetic note: the JPCW arena's titantron sun renders red (classic rising-sun look) vs. the logo's ice-blue sun. Logo backgrounds are near-black, not transparent — the existing SVG vector logos remain the transparent source of truth. Nothing was wired into the game — a follow-up lane wires the best ones in the way 2K26 does custom shows/arenas.

---

# Part 4 — Industry-standard pull-ins (top 10)

Full report: [pull-ins/report.md](sandbox://workspace/google-pro-max/pull-ins/report.md) (462 lines, organized by project). Nothing already in place was re-recommended (UE5+Lyra, Rapier, Play! WASM, EmulatorJS, Mem0, Whisper+Piper, Tripo3D baseline, Supermemory trap all recorded as done/ruled-out). Euphoria's real-thing hunt belongs to the weapons/physics lane per Mars's override; this list gives the open fallbacks.

| # | Pull-in | What it is | Freest way to get it | Plugs into |
|---|---|---|---|---|
| 1 | **Jolt Physics** | AAA physics (Horizon, Death Stranding 2) — the Havok-class engine | Free, MIT, `jrouwe/JoltPhysics`. Already a UE submodule — just switch it on | Bannon |
| 2 | **TRELLIS.2** | Best open image-to-3D with real PBR textures — beats Tripo3D without credits | Free, MIT, `microsoft/TRELLIS.2` | Forge3D + Bannon |
| 3 | **MetaHuman (Epic)** | The real better-than-Daz industry standard for digital humans | Free inside the UE fork Mars already owns | Forge3D + Bannon |
| 4 | **Motion2MixamoRig + GVHMR** | Any fight video → Mixamo-rigged animated GLB — new moves from any footage | Free, Apache-2.0 | Bannon |
| 5 | **UniRig** | AI auto-rigging + skinning, FBX out — ends the rigging bottleneck | Free, MIT, `VAST-AI-Research/UniRig` | Forge3D + Bannon |
| 6 | **Kickback + Physicanim** | Free Euphoria-style active ragdolls (MIT) — bodies react to hits with live physics | Free, MIT, on GitHub | Bannon combat |
| 7 | **Graphiti** | Open-source temporal memory — remembers how things changed over time | Free, Apache-2.0, `getzep/graphiti` | MPersona (alongside Mem0) |
| 8 | **Qwen3.8-27B + Ollama** | Strong open model, runs on one GPU, zero cost per word | Free, Apache-2.0, Hugging Face weights | MPersona + dev work |
| 9 | **ComfyUI + FLUX + Wan 2.2 + ACE-Step** | The whole $0 media studio: images, video, music, all local | Free, open source | Everything (promos, arenas, themes) |
| 10 | **Eden + ARMSX2** | The two emulator gaps for the universal console on phones: Switch (Eden, most active Yuzu fork) + PS2 on Android (ARMSX2) | Free, open source | Arcade |

**First honorable mention:** Qwen voice stack (Qwen3-TTS: voice clone from a 3-second clip, streaming; Qwen3-ASR: 52 languages) — upgrades MPersona past Whisper+Piper after Batch 5 merges.

## What the top games actually run on

- **WWE 2K** runs a proprietary Visual Concepts engine (rebuilt for 2K22), **Havok physics fully integrated from 2K22**, NBA 2K scanning for models. No public engine to clone — Bannon matches it piece by piece: UE5 + Jolt + video mocap + MetaHuman.
- **GTA V / RDR2** run Euphoria for body reactions — the animation bar. Free fallbacks: Kickback, Physicanim, SIMBICON.
- **EA Sports FC** HyperMotion = video mocap; GVHMR is the free version.
- **Tekken 8** runs on Unreal Engine 5 — proof UE5 fits fighting games.

## Other findings worth knowing

- **"MFPB" confirmed:** it's MPFB2 (`makehumancommunity/mpfb2`, CC0 core assets, very active) — free parametric human bodies for Blender.
- **Google GNM could not be verified.** Mars named it, but no product by that name was found in this pass. Flagged for a direct check — not guessed.
- **Emulators per system (best picks):** PS1 DuckStation, PS2 PCSX2/ARMSX2/Play!, PSP PPSSPP (Tekken 6 trap needs a fix, not a new emulator), Dreamcast Flycast, GameCube Dolphin (wasm-dolphin core exists), N64 Mupen64Plus-Next, Saturn Ymir, Switch Eden, Xbox xemu, 360 Xenia, PS3 RPCS3, PS4 shadPS4. Switch/Xbox/PS3 can't run in a browser — native app cores + RomM streaming is the route.
- **Coding agents:** Cline and OpenHands are live; Continue is frozen (read-only since June 2026) and Aider has slowed — no lane should wire in a dead tool.
- **Voice:** Chatterbox won blind tests vs ElevenLabs but was retired Aug 2026 — archive only.
- **Media:** ComfyUI (141k stars) runs nearly everything — FLUX images, Wan video, ACE-Step music, TRELLIS 3D. DaVinci Resolve free tier covers promo/trailer editing.

## Two blockers that affect everything

1. **No GPU on the Oracle VM.** A10 quota is 0 in all Ashburn zones. TRELLIS.2 needs 24GB VRAM; most video/3D models need 8–24GB. Until the A10 request lands or another GPU appears, those models run on a local machine, a cloud GPU, or Colab — not the VM.
2. **VM disk nearly full** (~3.3GB free). Big pulls stage after the +200GB expansion lands.

## Suggested wiring order (if Mars wants a sequence)

1. Jolt on (Bannon UE) — already a submodule; smallest effort, biggest physics jump.
2. MetaHuman test — one wrestler face through MetaHuman Creator.
3. Motion2MixamoRig test — one fight clip to one animated GLB.
4. TRELLIS.2 + UniRig test — one photo to one rigged model. Needs a GPU.
5. Graphiti alongside Mem0 — temporal memory for MPersona.
6. ComfyUI stack — promos and art start flowing (FLUX schnell runs on 8GB).
7. Eden + ARMSX2 in the arcade app plan.
8. Qwen voice stack — after Batch 5 merges.
9. Kickback teardown — study the active-ragdoll design, build Bannon's version on Jolt.
10. Euphoria hunt continues — weapons/physics lane owns it; open fallbacks ready.

---

# Cross-cutting: what blocks everything, and what only Mars can do

**Blockers (not Mars's job to fix, but they gate the work):**
- Oracle VM disk at ~3.3GB free — expansion (+200GB, authorized, trial credits) gated on the console sign-in (parked 2FA session; Mars types the code himself).
- No GPU on the VM (A10 quota 0) — the 3D/video models in Part 4 need one.
- The PR pile: 285 open PRs, 52 of them batch-mergeable rules PRs.

**Decisions only Mars can make:**
- Bannon phone retest (the fix is deployed; his phone is the only proof).
- MPersona Batch 5 merge (PR #3 — one tap).
- The merge pass: oldest-first across Bannon (21), western-heart (30), Mochiichao-Crystal (24), physics-playground-pwa (23) — or say which repos to park.
- Which duplicate repos live and which get parked (physics playgrounds ×4, God-Mode-OS ×3, CODEDUMMY ×2, Brutal Fist versions ×14, dispossessory-case vs whitacre-v-law).
- Whether the image batch (Part 3) is the look he wants — the follow-up lane wires the winners into the game the way 2K26 does custom shows/arenas.
- Google GNM: what product is it? The pull-ins research couldn't verify it.
