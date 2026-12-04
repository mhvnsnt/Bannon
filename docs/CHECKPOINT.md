# CHECKPOINT — Bannon

**Read this FIRST, then `docs/HANDOFF_CURRENT_WORK.md`, then `docs/HANDOFF_2K26_100_PERCENT.md`. Update this file after every step (add, don't delete).**
**Last updated: 2026-11-22 evening (America/New_York).** Created by the handoff-docs consolidation PR — no CHECKPOINT.md existed in the repo before it (verified by code search, 0 results).
**Repo:** `mhvnsnt/Bannon` (private). Main head `eb352e4` (PR #357). `muse/web-upgrade` head `39413de` (PR #391 merged 2026-11-22 22:23 UTC). Live build: `http://132.145.194.139/bannon/BANNON_v150.html` (5,614,597 B).

## Rules (owner, do not re-litigate)

- Branch → PR → merge always. Never push to main, no force, add-only.
- Plain language to the owner. Deliveries INLINE in chat — no MD file links, no sandbox links. Records still get made and go in the repo.
- Any asset loaded BY NAME at runtime goes in BOTH `tools/hosting/build_deploy_tree.py` WHOLE_DIRS and `scripts/bundle_apk_assets.cjs`, or it 404s on phone.
- GitHub via the connector (`/opt/hatch/bin/github`, connected as `mhvnsnt`). Each write asks for fresh approval — pre-approval is NOT supported for GitHub pushes/merges (verified 2026-11-22). Bundle into few big batches.
- The PAT route is superseded — do not revive it. Do not put token values in chat/memory/files.
- This is a mod: copy/use proprietary code and files, build on top. "Cracked" = already cracked/decoded/extracted, NOT leaked SDKs. No paywall bypass, no buying unasked.
- Bannon-first, WWE kept as extra options — do NOT delete WWE logos/files.
- CI down for billing; Pages frozen at run #213 (2026-10-14). Testable surface is the hosted VM build.

## State right now

- **Live in a real match (2 footholds):** ring kit (PR #351) + chop clip 4662 (PR #353). 5 bricks appended/live; Island loads inert (`ENABLED=false`).
- **Decoded, in repo, DO NOT re-run:** Tier 0 (all 8 bf02 files, 2026-11-20) and Sdb (714,104 strings, PR #227, 2026-11-21). Wiring remains.
- **2K26 score:** structure 17/28 ≈ 61%, code 1/28 (String DBs only), content-surface ~10%, mapped 38.5%.
- **Story Mode:** 223 fought matches reconciled (104 playable-now-live, 91 buildable-as-a-chapter, 28 not-yet). Full combat inventory (brawls, gauntlets, Rumbles, PPVs, ambushes) in flight.
- **Modes:** Story Mode (books), Career Mode (MyCareer/MyRISE, pick any character), God Within (Island is PART of it, not standalone). Career/GM/Universe bricks built workspace-only, 116 tests passed — nothing merged/live.
- **Phone:** 617,185 tris / 77 skinned vs ~150k budget. No fresh phone census. Optimizer proved ring 27,662 tris.
- **Open PRs ~27.** PR #391 merged, #389 closed (duplicate), #395 OPEN (hidden-props registry) — merge next, then #387→#392→#393→#394→#388/#198/#386.

## Next step (do this first)

Fix BOTH append marker bugs → add Tier 0 → run append on web-upgrade → sync main → redeploy → fresh phone census → wire Tier 0 values into Universe/match types/Stables/MyGM, prove each live (score 1→2). See `docs/HANDOFF_2K26_100_PERCENT.md` §4 and `docs/HANDOFF_CURRENT_WORK.md` (2026-11-22 consolidation section) for the full list, blockers, and owner decisions owed.

## Blockers in one line each

- Append/merge/deploy needs a git-authed lane (connector, big batches).
- .cak contents need Windows + Aurora CAK Foundry v1.7.5 + owner's 2K26 install (Oodle).
- Rosters 0/17 fully named, GMs missing 8/9 weeklies — in the books, search the TXTs, do not ask the owner; era snapshot is an owner call.
- Live play is 1v1 only; multi-man/tag/War Games/Rumble play is not built yet.
- Official Community Creations is in-game only, no public API — mod community (Pro Wrestling Mods / Nexus / Drive / Mega) is the working download route.
