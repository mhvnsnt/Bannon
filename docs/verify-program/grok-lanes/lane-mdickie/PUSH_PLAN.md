# PUSH PLAN — Lane B (MDickie → Bannon UE)

**NOT pushed. Do not run until the GitHub rate-limit window has passed.**
This lane hit HTTP 429 on the GitHub API (2026-11-19 ~09:40 EST) — a hard stop
for that provider in that run. These commands are GitHub calls; run them in a
later attempt, one push at a time, each needing its own approval card.

- Repo: `mhvnsnt/Bannon` (private) · Branch: `muse/owner-mdickie` (off main
  8075e7d) · Do NOT merge to main · Do NOT open a PR (coordinator integrates).
- Each staging dir holds ONLY the files to push, at repo-relative paths.
- Paths files are NUL-delimited, generated from the staging dirs
  (`find . -type f | sort | tr '\n' '\0'`).
- Before each push, re-run the secret grep (gitleaks install was also blocked
  by the 429; install gitleaks v8 linux x64 into `~/workspace/bin` and run it
  on the staging dir if the download works by then, else re-run the grep).

## Push 1 — native laws + tests (9 files)

```bash
/opt/hatch/bin/github push-files --owner mhvnsnt --repo Bannon --branch muse/owner-mdickie \
  --message "Lane B: MDickie world + Fire Pro CPU Logic as native laws (ctest 13/13)" \
  --source-dir ~/workspace/grok-declined-items/lane-mdickie/staging/push1-native \
  --paths-file ~/workspace/grok-declined-items/lane-mdickie/push1-paths.txt
```

Files: `native/include/bannon_mdickie_world.h`, `native/include/bannon_cpu_logic.h`,
`native/tests/test_mdickie_world.cpp`, `native/tests/test_cpu_logic.cpp`,
`native/CMakeLists.txt`, `unreal/Source/BannonRules/Private/Rules/Rules_bannon_mdickie_world.cpp`,
`unreal/Source/BannonRules/Private/Rules/Rules_bannon_cpu_logic.cpp`,
`unreal/Source/BannonRules/Private/BannonRules.cpp`,
`unreal/Source/BannonRules/Public/BannonRules.h`.

## Push 2 — UE code (14 files)

```bash
/opt/hatch/bin/github push-files --owner mhvnsnt --repo Bannon --branch muse/owner-mdickie \
  --message "Lane B: promotion manager, CPU Logic, WazaCraft, MDickie bases (UE)" \
  --source-dir ~/workspace/grok-declined-items/lane-mdickie/staging/push2-ue \
  --paths-file ~/workspace/grok-declined-items/lane-mdickie/push2-paths.txt
```

Files: `unreal/Source/BannonEngine/Public/BannonPromotionManager.h`,
`unreal/Source/BannonEngine/Private/BannonPromotionManager.cpp`,
`unreal/Source/BannonEngine/BannonEngine.Build.cs`,
`unreal/Source/BannonEngine/Public/BannonCreationSaveProfile.h`,
`unreal/Source/BannonEngine/Public/BannonCreationManager.h`,
`unreal/Source/BannonEngine/Private/BannonCreationManager.cpp`,
`unreal/Source/BannonEngine/Public/BannonCreationPartAsset.h`,
`unreal/Source/BannonEngine/Public/BannonMDickieBases.h`,
`unreal/Source/BannonEngine/Private/BannonMDickieBases.cpp`,
`unreal/Source/BannonEngine/Private/BannonFighterCharacter.cpp`,
`unreal/Source/BannonCore/Public/BannonCpuLogic.h`,
`unreal/Source/BannonCore/Private/BannonCpuLogic.cpp`,
`unreal/Source/BannonCore/Public/BannonAIBrain.h`,
`unreal/Source/BannonCore/Private/BannonAIBrain.cpp`.

## Push 3 — docs + catalog (6 files)

```bash
/opt/hatch/bin/github push-files --owner mhvnsnt --repo Bannon --branch muse/owner-mdickie \
  --message "Lane B: MDickie UE map, Lyra Experiences, Steam extraction checklist" \
  --source-dir ~/workspace/grok-declined-items/lane-mdickie/staging/push3-docs \
  --paths-file ~/workspace/grok-declined-items/lane-mdickie/push3-paths.txt
```

Files: `docs/MDICKIE_UE_MAP.md`, `docs/LYRA_EXPERIENCES_MDICKIE.md`,
`docs/MDICKIE_STEAM_EXTRACTION.md`, `docs/MDICKIE_QUEUE.md` (append only),
`assets/models/mdickie_bases/MDICKIE_BASES.json`,
`assets/models/mdickie_bases/README.md`.

## After the pushes

1. Verify live via the GitHub API that the three commits landed on
   `muse/owner-mdickie` (the lane agent could not — 429 hard stop).
2. Re-pull the Fire Pro decompile (95 files, `lane-mdickie/dl-list.txt`) and
   cross-check `bannon_cpu_logic.h` / `UBannonCpuLogic` against
   `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIParam.cs`, `AIOpt_*`; record the
   result in `docs/MDICKIE_UE_MAP.md` §2.
3. Restore `tools/mdickie_scraper/unity_extract.py` from full SHA
   `e31c2f20ef044dbfa7b60ef96b4c9f1e71dda2dc` (or the full SHA of `fb032eb`
   once resolved); `--go` additions in `b9f200eadce887d9eb744c2c41d3c5addcdeb5fd`.
   Do not ship a stub.
4. Steam downloads (Wrestling Empire 1620340, Fire Pro 564230) still need the
   DepotDownloader run on the Oracle VM + Mars's Steam login — see
   `docs/MDICKIE_STEAM_EXTRACTION.md`.
