#!/usr/bin/env python3
"""Write the 21 NEW files for the sweep (READMEs + provenance notes).

These live in ~/workspace/sweep-meta/staging-new/ mirroring their repo
destination paths. The pusher copies them into the fresh clone alongside the
manifest sources. All small text files.
"""
import os

BASE = os.path.expanduser("~/workspace/sweep-meta/staging-new")

FILES = {}

FILES["docs/research/README.md"] = """# Research

Web-research products produced for Mars by isolated research agents, landed
here by the 2026-11-20 repo sweep (branch `muse/sweep-meta`). Each directory
holds one research pass: `report.md` is the deliverable, `notes/` holds the
per-source working notes, `PROVENANCE.md` records where it came from and what
to trust.

## Index

| Directory | Date | What it is |
|---|---|---|
| `human-voices-2026-11-18/` | 2026-11-18 | 60+ anonymized real voices on what people want (time back, freedom, fun); Mars's "human research" pass. |
| `google-one-ai-pro-2026-11-19/` | 2026-11-19 | What the Google One AI Pro 5TB plan ($19.99/mo) actually buys; value is the AI tools, not the storage. |
| `closest-games-neckbreaker-ultraviolence-20261119-1601/` | 2026-11-19 | Released games closest to Neckbreaker + UVPW (Bannon's design targets), ranked. |
| `neckbreaker-ultraviolence-deep-dive-20261119-1609/` | 2026-11-19 | Deep dive on Neckbreaker (Steve Masson) and UVPW (Gackdaw): Steam, X, interviews, status. |
| `complete-3d-characters-20261118-1642/` | 2026-11-18 | Complete 3D character generation: generators, parametric bodies/faces, rigging, talking heads. |
| `digital-human-avatar-sweep-20261118-1650/` | 2026-11-18 | Digital-human / avatar sweep: hair, garments, hands, Daz benchmarks, mocap/retarget, GNM + MPFB. |
| `forge3d-evaluation-2026-11-18/` | 2026-11-18 | Forge3D evaluation (Mars's 3D-face craft, later wired into MPersona Batch 5). |
| `wwe2k-moveset-ui-teardown-2026-11-18/` | 2026-11-18 | WWE 2K moveset UI teardown — feeds Bannon's own moveset editor. |
| `oracle-300-credit-uses-20261118-1527/` | 2026-11-18 | What the Oracle $300 trial credits can buy (free tier, pricing, GPU/GenAI, gotchas). |

## Provenance policy

Everything here is web-derived research: quotes, numbers, and links are
leads to verify, never facts to quote blindly. Each directory's
`PROVENANCE.md` names the source workdir, the date, and the caveats. The
research agents' own `AGENTS.md` working files were NOT landed (lane
instructions, not research product).

## What is NOT here

MPersona / money-machine research (AI companions, companion teardowns,
income plan, top-10 money software, audience earnings) belongs in the
MPersona and money-machine-hq repos — the main chat lands those; they are
NOT in this sweep. See the sweep plan (`SWEEP-PLAN.md` in the sweep
workdir) for the full stays-local list.
"""

PROV_HEAD = """# Provenance

- **Source workdir:** `~/workspace/research_notes/{d}/`
- **Landed:** 2026-11-20 repo sweep (`muse/sweep-meta`), from the workdir copy.
- **Deliverable:** `report.md`. Working notes: `notes/`.
- **Trust:** web-derived research — quotes, numbers, and links are leads to
  verify, not facts to quote blindly. The research agent's `AGENTS.md`
  working file was not landed.
"""

FILES["docs/research/human-voices-2026-11-18/PROVENANCE.md"] = PROV_HEAD.format(d="human-voices-2026-11-18") + """
- **Date:** 2026-11-18. **Why:** Mars corrected data-only research as "too
  safe / in the box" and asked for real human voices as primary research.
- **Contents:** 60+ anonymized voices. Themes: "trapped" grind / stolen
  time; freedom = calendar control; "doom spending" is a calculation; small
  treats are survival; people buy a feeling; dream job is "paid to be
  present"; free time without a project goes bad.
- **Caveat:** Reddit voices came via public roundups (secondhand); forums
  skew vocal. Treat as directional, not representative.
"""

FILES["docs/research/google-one-ai-pro-2026-11-19/PROVENANCE.md"] = PROV_HEAD.format(d="google-one-ai-pro-2026-11-19") + """
- **Date:** 2026-11-19. **Why:** Mars pays $19.99/mo for Google One AI Pro
  5TB on his second Google account (the Play Store account, not
  fmmg.mars@gmail.com) and wanted to know what it's actually worth.
- **Bottom line:** the value is the AI tools (Deep Research, Gemini
  Notebook, Jules, Flow/Veo, Nano Banana Pro, $10/mo Google Cloud credits),
  not the 5 TB. Includes YouTube Premium Lite, so his YouTube Premium trial
  can lapse Dec 13, 2026 unless he needs downloads / background play /
  YouTube Music.
- **Caveat:** benefits only work signed in as the second Google account.
  Sign-in from the VM was BLOCKED 2026-11-19 (passwords rejected, passkey
  needs Bluetooth, recovery prompt never arrived); the account IS signed in
  on his phone, so benefits are usable from the phone. Mars deferred
  connecting it — parked for later.
"""

FILES["docs/research/closest-games-neckbreaker-ultraviolence-20261119-1601/PROVENANCE.md"] = PROV_HEAD.format(d="closest-games-neckbreaker-ultraviolence-20261119-1601") + """
- **Date:** 2026-11-19. **Question:** what RELEASED games come closest to
  Neckbreaker (active-ragdoll physics, overexertion lifts, environment as
  weapon, crowd momentum) and UVPW (deathmatch logistics, Create-A-Ring,
  Tony Hawk-esque scoring)? Ranked shortlist of the 5 closest, all genres.
- **Feeds:** Bannon's design targets — the closest released games are the
  reference points for Bannon's physics and feel.
"""

FILES["docs/research/neckbreaker-ultraviolence-deep-dive-20261119-1609/PROVENANCE.md"] = PROV_HEAD.format(d="neckbreaker-ultraviolence-deep-dive-20261119-1609") + """
- **Date:** 2026-11-19. **Question:** deep dive on the two unreleased
  design targets — Neckbreaker: Visceral Pro Wrestling (Steve Masson, Steam
  app 3083730) and Ultra Violence Pro Wrestling (Gackdaw, suspended /
  indefinite hold). Steam + SteamDB, X posts, interviews, community.
- **Note:** keep Ultra Pro Wrestling (Sam Vallely, a DIFFERENT game) and
  The Wrestling Code separate from these two — the report does.
"""

FILES["docs/research/complete-3d-characters-20261118-1642/PROVENANCE.md"] = PROV_HEAD.format(d="complete-3d-characters-20261118-1642") + """
- **Date:** 2026-11-18. **Question:** how to get COMPLETE 3D characters —
  generators, parametric models, platforms, rigging, faces, talking heads.
- **Feeds:** Forge3D direction (Mars, 2026-11-18): full bodies, rigs,
  animations, models arriving complete and fully articulated by default.
"""

FILES["docs/research/digital-human-avatar-sweep-20261118-1650/PROVENANCE.md"] = PROV_HEAD.format(d="digital-human-avatar-sweep-20261118-1650") + """
- **Date:** 2026-11-18. **Question:** sweep of digital-human / avatar work
  — garments, skin, hair, hands, Daz benchmarks, mocap/retarget, talking /
  lipsync, realtime VTuber, platforms. Includes the GNM + MPFB leads Mars
  named and license gotchas.
- **Feeds:** Forge3D / avatar work. License notes matter: AGPL parts are
  study-only for a closed product.
"""

FILES["docs/research/forge3d-evaluation-2026-11-18/PROVENANCE.md"] = PROV_HEAD.format(d="forge3d-evaluation-2026-11-18") + """
- **Date:** 2026-11-18. **Question:** evaluate Forge3D (Mars's 3D-face
  craft) — what it does, how good it is, where it fits.
- **Feeds:** MPersona Batch 5 wired a Forge3D avatar into the app
  (2026-11-20, awaiting Mars's approval to push).
"""

FILES["docs/research/wwe2k-moveset-ui-teardown-2026-11-18/PROVENANCE.md"] = PROV_HEAD.format(d="wwe2k-moveset-ui-teardown-2026-11-18") + """
- **Date:** 2026-11-18. **Question:** tear down WWE 2K's moveset UI from
  public sources — how 2K organizes movesets, rows, and slots.
- **Feeds:** Bannon's own moveset editor + 2K-style moveset library (Mars,
  2026-11-20 ~08:59). The editor build is queued behind the playability
  fix; the spec lives in the moveset-library-2k lane.
"""

FILES["docs/research/oracle-300-credit-uses-20261118-1527/PROVENANCE.md"] = PROV_HEAD.format(d="oracle-300-credit-uses-20261118-1527") + """
- **Date:** 2026-11-18. **Question:** what the Oracle $300 trial credits
  (Nov 18–Dec 17, 2026) can buy — free-tier docs, pricing, GPU/GenAI,
  gotchas, repo mapping.
- **Note:** trial ends Dec 17, 2026. Mars: USE the credits, don't let them
  expire unused. Paid-machine use authorized 2026-11-19 when the free route
  fails. See also `docs/meta/gpu-inventory/` for the GPU picture.
"""

FILES["docs/meta/README.md"] = """# Meta — records about how the work is done

This directory holds records about Mars's repos and agent workflows — not
game content. Landed by the 2026-11-20 repo sweep (branch `muse/sweep-meta`).

| Directory | What it is |
|---|---|
| `rule-rollouts/` | The standing-rule rollouts across all of Mars's repos: pre-decoded-first, pre-made-parts-first, sourcing-rule — scripts, worklogs, per-repo results with PR links. |
| `gpu-inventory/` | GPU / cloud-compute inventory (2026-11-19): every GPU option Mars has, verified live where possible. |
| `unreal-engine-build/` | UE5 + Lyra build program record: progress tracker, build scripts, capture proof. Engine source stays in mhvnsnt/UnrealEngine; the clones stay local. |

Game research lives in `docs/research/`. Repro evidence lives in
`docs/evidence/`.
"""

FILES["docs/meta/rule-rollouts/README.md"] = """# Rule rollouts

Mars's standing rules, pushed as `AGENTS.md` updates + PRs across all his
repos so every agent knows them. Each rollout directory holds the script
that did the writing, the worklog, and the per-repo results (with PR links).

| Rollout | Rule (short) | Mars ordered | Bannon PR |
|---|---|---|---|
| `pre-decoded-first/` | Before decoding anything from scratch, get the pre-decoded / already-done version first. | 2026-11-20 ~08:38 | Game-side rollout is a separate lane (61 PRs); this dir is the non-game rollout record. |
| `pre-made-parts-first/` | Don't hand-build what already exists and works well; work FROM the pre-made part. (Expanded form of pre-decoded-first, same morning.) | 2026-11-20 | [#164](https://github.com/mhvnsnt/Bannon/pull/164) |
| `sourcing-rule/` | If it isn't on Steam, get it from anywhere else. | 2026-11-19 | [#113](https://github.com/mhvnsnt/Bannon/pull/113) |

Rule text is verbatim from Mars, authorized for repo files. No other rules
were added by these rollouts.
"""

FILES["docs/meta/rule-rollouts/pre-made-parts-first/README.md"] = """# Pre-made-parts-first rollout

Mars (2026-11-20): "Don't hand-build what already exists and works well.
Before decoding, decrypting, reverse-engineering, or building anything from
scratch, go get the pre-made part from wherever it already exists and work
FROM it. ... Like building a machine: you don't build a battery or a cog
from scratch, you order the pre-made part and keep building."

This is the EXPANDED form of the pre-decoded-first rule, ordered the same
morning. Nothing had been pushed yet when the expansion arrived, so no
retroactive updates were needed.

## Files

- `write_predone_rule.py` — the script that wrote the rule into each repo's
  `AGENTS.md` (branch `docs/premade-parts-first`, PRs only, no direct main
  pushes).
- `results-all.json` — per-repo results with branch, commit, and PR link.
  Bannon: [PR #164](https://github.com/mhvnsnt/Bannon/pull/164).
- `results0–3.json` / `results0–3.jsonl` — per-chunk results (4 chunks).
- `targets.json`, `chunk0–3.json` — the repo target lists.
- `test-results.json`, `test-results.jsonl`, `test-targets.json` — the dry
  run before the real rollout.

Source workdir: `~/workspace/predone-rule-repos/`.
"""

FILES["docs/meta/rule-rollouts/sourcing-rule/README.md"] = """# Sourcing-rule rollout

Rule: if a game isn't on Steam, get it from anywhere else. Rolled out
2026-11-19 as `AGENTS.md` updates + PRs across the game repos.

## Files

- `write_sourcing_rule.py` — the script that wrote the rule into each
  repo's `AGENTS.md` (PRs only, no direct main pushes).
- `results-all.json` — per-repo results with PR links. Bannon:
  [PR #113](https://github.com/mhvnsnt/Bannon/pull/113) (western-heart's
  copy went into existing PR #1768).
- `results0–3.json` / `results0–3.jsonl` — per-chunk results (4 chunks).
- `targets.json`, `chunk0–3.json` — the repo target lists.
- `test-results.json`, `test-targets.json` — the dry run.

Source workdir: `~/workspace/sourcing-rule-repos/`.
"""

FILES["docs/meta/rule-rollouts/pre-decoded-first/README.md"] = """# Pre-decoded-first rollout (non-game repos)

Mars (2026-11-20 ~08:38): "there's no reason wasting all of my tokens
doing work that someone already did and put out there that's pre done and
then we can work from the pre done work."

Rule text (verbatim, authorized for repo files):

> PRE-DECODED FIRST (Mars, 2026-11-20): before decoding, decrypting, or
> reverse-engineering anything from scratch, go get the pre-decoded /
> pre-decompiled / already-done version from wherever it exists — modding
> communities, GitHub decomps, Xentax/ZenHAX, RHDN/Romhack Plaza, TCRF,
> FAQs, archive.org. Never waste tokens redoing work someone already did
> and put out there. Work FROM the pre-done work. Only decode from scratch
> what nobody has already decoded.

## Scope of THIS record

This directory is the NON-GAME rollout: 13 repos, all DONE — see
`push-log.tsv` (money-machine-hq #37, ontology-mixer #2,
chimera-emulator-hub #9, universal-emulator #2, physics-playground-pwa
#280, steam-games-list #1, agent-ops #963, atlas #18, font-wizard #18,
code-doctor #5, os-harvest #4, pocket-studio #9, video-fix-tools #3).
The GAME-side rollout (64 game repos, 61 PRs) is a separate lane with its
own record.

The rule was EXPANDED the same morning into pre-made-parts-first (see
`../pre-made-parts-first/`). Nothing had been pushed yet when the
expansion arrived.

## Files

- `WORKLOG.md` — the full rollout log, including scope decisions.
- `rule-text.txt`, `AGENTS-template.md` — the rule and the template for
  repos with no `AGENTS.md`.
- `check-agents.py`, `check-branches.py`, `prepare.py`, `push-batch.py` —
  the rollout scripts.
- `agents-check.tsv`, `branch-check.tsv`, `prepare-log.tsv`,
  `in-scope.tsv`, `repos-all.tsv`, `repos-page1.json`, `repos-page2.json`
  — checks and repo inventory (168 repos found).
- `manifests/` — per-repo manifests (what was pushed where).
- `push-log.tsv` — final per-repo push results.

## NOT included

`staging/` and `orig/` from the workdir (54 staged + 30 original
per-repo `AGENTS.md` copies, 552 KB) were NOT landed here — they are bulk
copies of OTHER repos' files; each repo's own PR carries its file. They
stay in `~/workspace/predecoded-rule-rollout/` for reference.
"""

FILES["docs/meta/gpu-inventory/README.md"] = """# GPU / cloud-compute inventory

- `GPU_INVENTORY.md` — compiled 2026-11-19 ~17:20 EST from the GitHub API
  (183 repos), memory, agent workdirs, and a live SSH check of the Oracle
  VM. No secret values were read or recorded.
- `repo-list.txt` — the repo list the inventory was built from.

Bottom line (2026-11-19): Mars has a LOT of free GPU notebook/API options
(Kaggle verified working, Colab, HF, Replicate) for renders and AI runs —
but nothing currently running that can stream emulated games to his phone.
The real options for that are his own PC (GPU unknown, currently off), a
rented RunPod/Vast.ai box (documented, not bought), or an Oracle A10
(quota 0, request never submitted, trial ends Dec 17, 2026).

Source workdir: `~/workspace/gpu-inventory/`.
"""

FILES["docs/meta/unreal-engine-build/README.md"] = """# UE5 + Lyra build program

Record of the program to get a COMPILED Bannon UE5 project (Bannon.uproject
+ BannonCore / BannonEngine / BannonRules on Lyra) that opens in the
editor. Started 2026-11-19 ~18:22 EST.

- `PROGRESS.md` — the progress tracker: verified facts, milestones,
  blockers. Read this first.
- `*.sh` — the build scripts (clone, setup, toolchain, GitDependencies).
- `captures/` — visual proof: milestone-0 clones screenshot, capture
  pipeline test (image + video).
- `logs/` — see `logs/README.md` (raw logs stay local; one dry-run
  summary is included).

## Status (2026-11-20 ~09:13 UTC)

- Milestone 0–1 DONE: repos cloned (UE 5.8.2, Lyra 5.3, Bannon sparse),
  Setup.sh + SetupToolchain.sh complete (clang 20.1.8, lean GitDependencies
  sync).
- Milestone 2 BLOCKED ON APPROVAL: GenerateProjectFiles was killed by a VM
  reboot mid-build and the approval card timed out while Mars slept. Per
  runtime instruction it is NOT re-run until Mars asks / approves.
- Known mismatch: Lyra fork EngineAssociation 5.3 vs engine 5.8.2;
  Bannon.uproject is 5.8. No editor open yet.

## What stays local

Engine source stays in mhvnsnt/UnrealEngine (never in Bannon). The local
clones (UnrealEngine ~12–15 GB shallow, Lyra ~1.5 GB, Bannon sparse
checkout 156 MB) and the 30 MB of raw build logs stay in
`~/workspace/unreal-engine/` — too big for git, and the lane still needs
them.

Related doc (already in repo, different scope):
`docs/unreal/PHASE1_PROGRESS.md` — the UE 5.8 + Lyra mobile-migration
Phase 1 plan, not this build program's tracker.
"""

FILES["docs/meta/unreal-engine-build/logs/README.md"] = """# Build logs

The raw build logs (30 MB: setup, toolchain, GitDependencies, clone logs)
stay local in `~/workspace/unreal-engine/logs/` — too bulky and noisy for
git. Their outcomes are recorded in `../PROGRESS.md`.

Included here: `gitdeps-dryrun2.txt` (92 KB) — the lean GitDependencies
dry run showing what the sync pulls after platform/content excludes. The
full 13 MB `gitdeps-dryrun.txt` stays local.
"""

FILES["tools/ingest/vpw2-koc2/README.md"] = """# VPW2 + KoC2 move ingest

`ingest.py` is the script that built Bannon's VPW2 + KoC2 move library
batch: 1,515 distinct moves (560 VPW2 + 955 KoC2) from 8,482 per-wrestler
instances across the 47 wrestlers in both games. Outputs landed as
[Bannon PR #165](https://github.com/mhvnsnt/Bannon/pull/165) (open, vs
`muse/web-upgrade`): `assets/moves/vpw2-koc2/`.

## Inputs (NOT in this repo)

The script reads lane workdirs that live outside git:

- `~/workspace/koc2-vpw2-moveside/side-by-side.json` — the 44-wrestler
  move-by-move comparison + 3 Pancrase guys (VPW2 only). Arcade lane's
  data dir; the arcade-side sweep owns landing it.
- VPW2 clip data: `decoded_movesets.json` + PR #128
  `moveset_sources_vpw2.json`, joined by file ID; clips live in
  western-heart (`teardown/virtual-pro-wrestling-2/animations/clips/`).
- Bannon's existing library / clip map / variant / 2K / XIX names (for
  the zero-collision assert).

## Naming

Collisions by source game — "KoC2 Elbow" / "VPW2 Elbow", numbered
"KoC2 Elbow 2" if still needed (Mars, 2026-11-20 ~08:58). This prefix form
governs this batch only; the earlier parenthetical scheme
("Chokeslam 1 (No Mercy)") was NOT rewritten — unifying them is Mars's call.

## Gaps (see `assets/moves/vpw2-koc2/gaps.md` in PR #165)

KoC2 motion clips need MVS bitstream RE; VPW2 finishers live in unmapped
params fields; Funaki / Suzuki / Takahashi have no KoC2 moveset; 193
real-but-unnamed VPW2 moves; KoC2 variant movesets + the other 108 KoC2
wrestlers are follow-ups.

Source workdir: `~/workspace/bannon-allmoves/` (script lived ONLY there
until this sweep).
"""

FILES["docs/evidence/rigfix-2026-11-20/README.md"] = """# RigFix evidence — 2026-11-20 (SNAPSHOT, lane still running)

Mars (2026-11-20 ~08:47): the models/rigs' arms, legs, and bodies are
twisted around in the wrong direction. The fix must come from LOOKING at
the models, finding the actual cause, fixing it industry-standard for the
WHOLE roster, and SHOWING him the fix.

This is a snapshot of the rigfix lane's completed evidence as of the
2026-11-20 repo sweep (~15:05 UTC). The lane is STILL RUNNING — `after/`
renders and the fix do not exist yet. A follow-up sweep lands those when
the lane finishes.

## What's here

- `analysis/DIAGNOSIS.md` — rest-pose findings (work in progress).
- `analysis/FIX_DESIGN.md` — fix design (draft, pending repro
  confirmation).
- `before/` — rest-pose renders (front + side) + bone-data JSON for 6
  in-game defaults spanning the rig families: BANNON (UniRig 58-joint),
  VIPER (58), Titan (52-joint Tripo), WILDEBEEST (22-joint Numbered),
  cain_elias_attire01 (Tripo 50-joint Mixamo), pantera_attire03 (53-joint
  + tail).
- `repro/` — repro harness + replica results + run logs.
- `scripts/` — Blender probe scripts + step-1 script.

## Key finding so far

Rest poses are CLEAN for all 6 models — the GLBs are not the problem. The
suspect is the engine's per-bone retarget in `updateFighterModel()`
(BANNON_v150.html ~L17273), which the engine's own comments admit mangles
the models. Empirical confirmation was pending from the repro lane at
snapshot time.

## NOT included

- `decompressed/` GLBs (6 files, 133 MB; pantera 68 MB + cain 58 MB exceed
  GitHub's 50 MB warning threshold) — intermediate working files, stay in
  `~/workspace/bannon-rigfix/decompressed/`. The renders + bone JSONs here
  carry the evidence.
- `after/` renders + the fix itself — don't exist yet; follow-up sweep.
"""

FILES["docs/evidence/playability-2026-11-20/README.md"] = """# Playability evidence — 2026-11-20 (SNAPSHOT, lane still running)

Mars (2026-11-20 ~08:50) played the live build on his phone and found it
UNPLAYABLE: procedural Three.js stuff still shows first, the crowd takes
forever and shows kit characters, the screen flashes black, wrestler models
are invisible at match start and never appear, and the game froze when he
tried to fight.

This is a snapshot of the playability lane's completed evidence as of the
2026-11-20 repo sweep (~15:05 UTC). The lane is STILL RUNNING — the final
repro report and the fix are not done. A follow-up sweep lands those.

## What's here

- `DIAGNOSIS.md` — diagnosis + fix design (working notes; repro was still
  running when written).
- `evidence/repro/` — phone-viewport repro (412x915, Slow 4G, CPU 2x):
  boot/menu/select/fight screenshots + session video
  (`repro_phone_small.webm` — the lane replaced the original 30 MB
  recording with a smaller re-encode during the sweep; confirm the file is
  finished before relying on it).
- `evidence/repro2/` — second repro run: boot screenshot +
  `repro_report.json` (phase: menu — run in progress at snapshot time).
  Its session video was removed by the lane during the sweep.
- `repro/repro_phone.cjs`, `repro_phone2.cjs` — the repro scripts.

## Headline numbers (repro 1)

- Boot to menu: **98.3s** (boot screen claims "about half a minute").
- Tap PLAY/QUICK FIGHT → select screen: **246s** — the page is effectively
  unresponsive for ~4 minutes after the tap. This alone is the "game FROZE"
  experience Mars reported.

## NOT included

- `fix/bannon_kaykit.js` — the in-progress crowd fix; stays in
  `~/workspace/bannon-playability/fix/` until the lane finishes.
- `repro/live/` — a local copy of the live build (BANNON_v150.html +
  vendor three.js) used as the repro harness; the live build is already in
  this repo, so the copy is not duplicated here.
- Final `repro_report.json` for repro 1 — not written yet at snapshot
  time; follow-up sweep.
"""

for path, content in FILES.items():
    full = os.path.join(BASE, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w") as fh:
        fh.write(content)

print(f"Wrote {len(FILES)} files under {BASE}")
total = sum(len(c) for c in FILES.values())
print(f"Total bytes: {total}")
