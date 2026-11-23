# Repo mapping — Oracle $300 credits vs Mars's actual work (2026-11-18)

Written from a repo review by a subagent (all 166 repos under mhvnsnt, public + private, via the GitHub connector; READMEs + key files of ~20 of the most active). The two load-bearing README quotes below were spot-checked against the live repos by the parent agent and match verbatim.

## What he actually does most (repo clusters)

- Playable games, ~30 repos — ConcreteDragon (+ CD2), western-heart, Bannon, pokemon-arena-3d/2d, physics-playground-pwa, Brutal-Fist + 10 version repos, Mochiichao Crystal/Diamond, AshLanev2, wrestling-game, Infinity-Fighter, M-Hero-Simulator-, URBAN-MAYHEM-, etc.
- Animation / show production, ~20 repos — TRIPPEDD-Animation-Studio, Grok-Animation-Project, BlairWitch, God-Molecule-*, Goodville-Show, mystery-coast-ghosted, cape-jones, dream-girl, finish-gate (Mochiichao EP01), blend-physics-playground, pocket-studio.
- 3D / AI pipelines, ~8 repos — Forge3D, wizard-gang-voice-pipe, barebody-sheets, wwe-wrestler-models, texture-customizer, video-fix-tools.
- Storage / archive repos, ~15 repos — mochiichao-staging-vault, drive-storage, box-storage, wizard-gang-storage, google-drive-repo, clouddog-storage, cn-gigaleak-documents-archive (split-part archives).
- Teardowns / study archives, ~45 repos — teardown-* (10), cn-gigaleak-* (~35), pokemon-code-study, game-reverse-engineering. Static reference material; no compute need.
- Money tracks — money-machine-hq, code-doctor (AI Code Doctor $75–$1,200, playable ads $150/$400/$900).
- MPersona — FastAPI AI companion (Always Free covers hosting).

Dominant pattern: he builds games and shows that need 3D characters, voice lines, images, and rendered video — and every one of those pipelines is currently bottlenecked on compute he doesn't have.

## Ranked mapping (prices are Oracle list prices from report.md; trial discount likely makes them cheaper)

### #1 — GPU burst (A10): the single biggest unlock — serves 3 pipelines at once
Cost: A10 $2.00/hr → 50 hrs ≈ $100. Day 31: survives — all outputs are files exported off OCI.
- 3D character generation — Forge3D. README (verified verbatim): "Status: PHASE 1 — pipeline built, no models generated yet." Local providers (TripoSR, TRELLIS, Shap-E, Hunyuan3D, InstantMesh) run on own hardware, "limited by your GPU." A GPU burst produces his first actual 3D character models, feeding western-heart, Bannon (UE5), ConcreteDragon2, pokemon-arena-3d, and the Brutal-Fist games. Highest-leverage single spend: one pipeline unblocks characters for ~6 games.
- Voice rendering — wizard-gang-voice-pipe. README (verified verbatim): "Runs Chatterbox TTS on GitHub Actions free runners (7GB RAM) because the local VM doesn't have enough memory for inference." Each line takes "~15-30 min on CPU." On an A10, lines render in minutes. Serves Wizard Gang (3 characters: static, cipher, aaron-ruben), TRIPPEDD shows, dream-girl, game voice lines.
- Image generation — barebody-sheets + dream-girl + BlairWitch. barebody-sheets queues img2img jobs on AI Horde (crowd GPU); SDXL on the A10 is faster and private. dream-girl (anime show, ~10 characters) and BlairWitch (model sheets: turnarounds, expression sets, mouth charts) need character art at volume.
- FLAG: GPU availability on trial accounts is UNVERIFIED (not named in Oracle's trial list — check in the Console first). If GPU is unavailable, #2 becomes the top spend.

### #2 — Big CPU burst VM: Blender rendering + UE5 compile
Cost: E5 Flex 8 OCPU/64 GB = $0.368/hr → 100 hrs ≈ $37. Day 31: survives — rendered video, builds, baked assets are exported files.
- Blender rendering — TRIPPEDD-Animation-Studio: YAML shot spec rendered headless in Blender, Cycles → post → proof, plus mocap retargeting and an ffmpeg finishing chain. Serves Grok-Animation-Project (Mochiichao show hub), God-molecule-production-stage, blend-physics-playground, finish-gate (Mochiichao EP01 proof gates).
- UE5 compile — Bannon: built natively in Unreal Engine 5 (C++), primary actively developed version, targeting a real installable mobile app (Android/iOS). UE5 C++ compiles need many cores and lots of RAM. Caveat: first-time UE5 engine setup is heavy (very large download, long engine compile) — the game compile itself is the recurring win. Extra block storage beyond the free 200 GB bills against credits (no per-GB block price in the research report — budget cautiously).

### #3 — On-demand GenAI / AI services: content generation for money tracks + shows
Cost: Large Cohere $0.0156/10k chars → $300 ≈ 192M chars; realistic heavy use $10–$60. Day 31: survives — prompts, text, demo content live outside OCI.
- money-machine-hq: FAQ-chatbot knowledge bases, Code Doctor demo content, playable-ad copy and concepts ($150/$400/$900 track — "once one template works, each client is a reskin").
- Shows/games: dialogue and narrative for Mochiichao, dream-girl episode material, MPersona persona/dialogue content.
- FLAG: OCI Generative AI availability on trial is UNVERIFIED. Language/Speech/Vision/Document Understanding ARE confirmed trial-listed, so AI-services spend is still possible even if GenAI proper is blocked.

### #4 — Object Storage + burst VM: archive reassembly / processing window
Cost: Object Standard $0.0255/GB-mo → 1 TB ≈ $25.50/mo. Day 31: DIES if >20 GB — all objects deleted, not just the excess. 30-day processing window only.
- ~15 repos exist just to hold split-part archives and overflow (mochiichao-staging-vault, cn-gigaleak-documents-archive, box-storage, drive-storage, google-drive-repo). A burst VM + object storage gives a place to reassemble, verify, and transcode split archives, then pull down only what's needed. Also staging for large game builds (ConcreteDragon APK/AAB, Bannon UE5 artifacts).

### #5 — Staging + load-test: MPersona + ConcreteDragon live service
Cost: E5 4 OCPU/32 GB for a test weekend (~48 hrs) ≈ $9; a full month 24/7 ≈ $132 (don't do that). Day 31: survives as knowledge + a tuned app running on Always Free.
- MPersona: prove the FastAPI app handles real user load before launch, then run it on the free A1 VM.
- ConcreteDragon: "Live service: seasons, battle pass, DLC fighters" — the live-service backend needs load-testing and a database before it has real players.

### #6 — Managed DB evaluation only (lowest priority)
Cost: ADB Developer $0.0391/hr → $28/mo 24/7; 1-ECPU ADB $0.336/hr → $242/mo 24/7 (~$8/day — run only on test days). Day 31: dies unless data is exported.
- No repo currently needs a paid database. Always Free already gives 2 Autonomous DBs + 1 MySQL forever, plus self-hosted Postgres on the free VM. Only worth a few days of evaluation if ConcreteDragon live service or MPersona outgrows the free DBs — unlikely before launch. Recommend skipping unless a concrete need appears.

## Never spend credits on these (Always Free or free elsewhere already covers them)

- MPersona hosting (FastAPI) — Always Free A1 VM (2 OCPU/12 GB), permanent home.
- ConcreteDragon live-service backend + DB — Always Free A1 + free MySQL/ADB.
- Static hosting for web games/demos (pokemon-arena-3d, physics-playground-pwa, playable-ad samples) — GitHub Pages (ConcreteDragon already auto-deploys there) or Always Free VM.
- Godot exports + Android APK/AAB builds — GitHub Actions free runners (ConcreteDragon CI builds web + APK + AAB on every push).
- Code/teardown storage — GitHub (166 repos already there).
- 24/7 hosting of anything on a paid VM — duplicates the free-forever A1; evaporates day 31.
- Windows builds (Tekken3Recompiled-private is a Windows/psxrecomp project) — Windows Server images add per-OCPU-hour license fees, poor trial fit.
- GenAI dedicated clusters — $24/unit-hr × 744-hr minimum = $17,856, would vaporize the credit instantly.
- OKE/Functions/Data Science sandbox — learning only, dies day 31, lowest money potential.

## Suggested allocation (list prices; trial discount likely makes it cheaper)

| Spend | ~Cost |
|---|---|
| GPU burst, 50 A10-hrs (Forge3D models + voice batch + image batch) | ~$100 |
| CPU burst VM, ~100 hrs 8 OCPU/64 GB (Blender renders + UE5 compile) | ~$37 |
| GenAI/AI-services content generation | ~$40 |
| Object storage staging, 1 TB for the month | ~$26 |
| Staging/load test weekend | ~$9 |
| **Total** | **~$212**, leaving ~$88 headroom |

Do not aim to spend exactly $300 — running out early ends the trial.

## Flags and caveats

1. GPU and GenAI trial availability are both unverified — check in the Oracle Console before planning around them. If GPU is blocked, the ranking shifts to #2 (CPU burst VM) as the top spend.
2. Day-31 deletion: all paid resources are reclaimed/deleted; export all models, audio, images, renders, and builds before day 30. Week-4 checklist: shrink A1 to ≤2 OCPU/12 GB, get Object Storage ≤20 GB, terminate all paid instances (especially GPUs — stopping most GPU shapes keeps billing; A10 VMs are the exception, billing pauses when stopped).
3. Traps: never provision A1 beyond the free limit (ALL A1 instances get disabled then deleted); never hold >20 GB in Object Storage at trial end (ALL objects deleted); never create a GenAI dedicated cluster.
4. Cost data lags 24–48h in the Console — set a Budget alert and don't cut spending fine to the last dollar.
