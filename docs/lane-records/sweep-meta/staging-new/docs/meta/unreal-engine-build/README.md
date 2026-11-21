# UE5 + Lyra build program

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
