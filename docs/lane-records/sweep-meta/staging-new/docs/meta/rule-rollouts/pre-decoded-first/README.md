# Pre-decoded-first rollout (non-game repos)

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
