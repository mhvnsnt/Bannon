# CHECKPOINT — Bannon

**Last updated: 2026-11-22 (America/New_York).**
**Repo:** `mhvnsnt/Bannon` (PRIVATE), default branch `main`, main tip `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC) at last re-check. Main = `muse/web-upgrade` at the same head.

**Purpose of this file:** the save point. Read this first alongside `HANDOFF.md`, then resume from the stated next step — never restart, never re-derive finished work. Update this file in the same PR whenever the state changes (add, don't delete).

## Current checkpoint — 2026-11-22: WWE 2K26 to 100% handoff landed

- **What:** `docs/HANDOFF_2K26_100_PERCENT.md` — the single consolidated handoff for the 100% WWE 2K26 pull-in (100% content, 100% structure, 100% files and code, starting Create-A-Show / Universe / Island, then everything else). Branch `muse/2k26-100-percent-handoff` → PR vs `muse/web-upgrade`.
- **Re-scored baseline (2026-11-22 ~13:45 ET):** content ~10%, structure 12/28 ≈ 43%, files mapped 38.5% / extracted ≤1.8% / decoded ≤0.2%, code 0/28 systems at score 2, appended/live 0%. Live footholds: ring kit (PR #351) + chop clip 4662 (PR #353). 7 show/mode PRs merged (#169/#170/#174/#178/#186/#188/#196) but bricks only under `tools/` — **not** appended to `BANNON_v150.html`. The append (Batch A3) is the headline gap.
- **Retired lines — do not repeat:** "zero 2K26 data live" (ring kit + chop are live); "0% merged" (7 show/mode PRs merged 2026-11-21); "#309/#310/#311 dirty/conflicted" (all three merged True 2026-11-22); "abandoned arcade" (Bannon Arcade is live, merged 2026-11-19).
- **Next step (do this first): Batch A1 — Tier 0 bf02 decodes, on the VM.** 8 files (~1.1 MB, already extracted) via `tools/2k26-pull-tiers/jsfb-walk.js`, land as compact JSONs, branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`. Cannot run in this workspace — inputs and walker lib are on the Oracle VM. After A1: A2 (merge #369 → #352 → #356), then A3 (the append — first batch that moves live % off 0%), then A4 (show-creator merge + 7 weekly shows).
- **Standing rules:** branch → PR → merge always, never push to main directly, no force pushes, add-only zero-conflict PRs. Any asset loaded BY NAME at runtime must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it 404s on phone.
- **Blockers:** VM-only work (A1, A3 `phone_play`, A8 CAK extraction); CI down / Pages frozen at run #213; GitHub write from this VM needs the PAT (browser task waiting on owner's login); Sdb encrypted (0 decoded); Steam login for prowrestlingmods.io (future pulls only — all 9 packs have landed).

## How to pick up

1. Read `HANDOFF.md` first, then `docs/HANDOFF_2K26_100_PERCENT.md` (§4 batches, §7 blockers, §8 open owner decisions).
2. Check what other agents are already doing before starting anything (never start a duplicate session).
3. Resume from the stated next step above — never restart.
4. Land work branch → PR → merge, add-only. Update this CHECKPOINT.md in the same PR when the state changes.

## 2026-11-22 — Six/eight-sided rings wiring (PR vs muse/web-upgrade)
- Branch `muse/rings-nsided-wiring` from `muse/web-upgrade` @ `3e65f2ab` (head moved past `eb352e4`; all 7 patches re-verified clean against the new head, no drift).
- Lands: web brick `tools/ring/BANNON_RING_NSIDED.html` (new; 6/8-sided GLB ring-swap, N-gon rope chains, exclusive with the 2K kit); creator picker (`ArenaCustomizer.tsx` Size/Shape/Variant rows); data + bridge (`arena_parts_2k.ts` 18ft-hex + octagon-rope rows, octagon mat 91.4 → 106.7; `arena_spec_bridge.ts` ringVariantId); UE N-gon `BuildRing` branch + cage steps (`BannonArenaBuilder.cpp`); deploy lists (`build_deploy_tree.py` + `bundle_apk_assets.cjs` add `assets/reference/modhunt/glb/rings`); steps-order fix in the repo hex builder (`build_sixsided_ring.py`); `octagon.json` props → `eightsided_cage.glb`; new arena specs `lucha_six_sided.json` (LUCHA six-sided, owner-confirmed) + `octagon_roped.json` (roped octagon, mat 106.7). Plan doc: `docs/rings-nsided-wiring-plan.md`. Add-only, no force, never main directly.
- NOT in this PR: the 7 GLBs (~1.2 MB) — text push cannot carry binaries. VM git-push follow-up: `cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage,faceclub_ring,faceclub_arena}.glb assets/reference/modhunt/glb/rings/` + `git add/commit/push` on this branch. Until then the brick 404s on deploy (deploy lists are in, files are not).
- Still open (owner): hex scale (§7.1 — ×1.75 vs ×1.20 vs shrink rect); LUCHA rebrand + roped-octagon brand (RISING vs IRONDOJO); cage fence 2.40 m vs spec 1.753 m; one vs two staircases. No in-browser test, no `tsc`, no UE compile in this lane — harness + `phone_play` still owed (VM).
