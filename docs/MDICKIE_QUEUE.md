# MDickie integration — live queue (owner priority order, 2026-07-20)

## Infra / bug pass (session 2, all committed + pushed):
- **AI-Studio counter-layer** — `scripts/heal_clobber.cjs` (auto-restores a clobbered/stubbed
  BANNON_v150.html from the last healthy commit) + `scripts/stub_scan.cjs` (flags fake/lying stubs)
  run by `.github/workflows/guard.yml` on every push to main + claude/**. A clobber now SELF-HEALS
  in one CI run. Verified: a 2-line stub auto-restored to 41k lines.
- **Music bugs fixed** — loop=false + 'ended' auto-advance (playlist), menu()/match() idempotent so
  UI changes (menu/attire/character) don't restart the song.
- **Apex position stick** — persists on-screen during a match; flick / IJKL = turn front<->rear,
  lift-grounded (new startGroundLift), avalanche-perch, tree-of-woe. Verified in-harness.
- **KNOWN STUBS to complete later** (owner: after mdickie env+mocap): `tools/mocap_ingester/
  mocap_ingest.py` + `validate_retargeting.py` are AI-Studio print-only narrative mocks;
  `src/components/{GlobalLeaderboard,SnapshotGallery}.tsx` use mock data. `run node scripts/stub_scan.cjs`.
- **UniRig space DOWN** — jasongzy/UniRig HF space keeps returning `Connection refused` (external
  outage); batch rigged only CIPHER. Re-run `python3 tools/unirig/batch_rerig.py --fails` when it's back.

Done session 1 (all committed + pushed to branch + main):
1. **UniRig kickoff** — `tools/unirig/batch_rerig.py --fails` (hosted jasongzy/UniRig). Self-QAs
   (rejects degenerate <16-joint rigs). Re-run any time; resumable (skips existing `_rigged.glb`).
   Committed so far: BANNON, CIPHER. The HF space intermittently refuses connections — just re-launch.
2. **Steel cage door** — fixed (shared fence frame, all 4 walls flush to apron).
3. **Hard Time III + Infinite Lives** — confirmed Unity (not .zf3d). `tools/mdickie_scraper/
   unity_extract.py` (UnityPy → GLB, `--go` = textured GameObject export). Catalogs in
   `assets/mdickie_extracted/{infinite_lives,hard_time_iii}_catalog.json`.
   ✓ NOTE (corrected 2026-11-19, verify-and-complete): AI-Studio DID clobber
   `unity_extract.py` once, but the real tool was restored 2026-07-20
   (`1d9ad695`, "restore real unity_extract.py") with `--roots` added the
   same day (`e31c2f20`). The main copy IS the real tool (503 lines,
   UnityPy-based, `--go` + `--roots` present — verified live 2026-11-19).
   No restore is needed; run it as-is.
4. **Moves/mocap resolution fix** — mapped moves that play their clip went 5/140 → 140/140
   (casing alias + complete `assets/mocap/drive_manifest.json`, CDN fallback).
5. **Proprietary per-promotion ring identity** — `PROMO_VIBES` (corrected owner mapping), generated
   apron-skirt branding (`_makeApronCanvas`), tron taglines, per-vibe mood lighting.
   Also: textured MDickie city/jail wired into God Within roam (CITY tiles the town block, JAIL = The Yard).

## #6 — MDickie character models → proprietary attire bases (NEXT)
Owner: use MDickie character models as ATTIRE BASES for our roster, progressively morphed away from
MDickie's look. NEVER real-wrestler names. Map parody/real-wrestler archetypes to OUR canon:
Kane-type → Vain Abel, Jericho-type → Judas Messiah, Batista-type → El Toro, etc (see CLAUDE.md cast).
Keep the BIG high-quality owner weapon GLBs AND the lean MDickie props — BOTH (owner wants options).
Steps:
 - ~~Restore the real `unity_extract.py`~~ — NOT NEEDED (done 2026-07-20;
   the main copy is the real tool — see note above).
 - Character meshes: WR3D `costumes/models/*.zf3d` (9, use decode_zf3d.mjs) + Unity SkinnedMeshRenderers
   (54 each in HT3/IL — needs a SkinnedMesh export path added to unity_extract.py, currently mesh-only).
 - Rig via the UniRig batch, then bind as CHAR_ALTS attire slots (not new characters).
 - Bank to assets/models/attire/mdickie/, wire into CHAR_ALTS + the CAW attire picker.

## #7 — More mocap (QUEUED, after #6)
On top of the 140 clips now resolving:
 - **WR3D move anims**: `assets/anims/*.zf3d` + `anims/moves/*.zf3d` — `.animation` = float3x4 per-bone
   keyframes (decode_zf3d already reads float3x4). Needs a 144→rig joint map (see
   docs/mocap_orientation_master_prompt.md — BINDING) → STUDIO.clips format.
 - **Unity AnimationClips**: 92 per game (HT3/IL). Add a UnityPy AnimationClip → STUDIO.clips exporter.
 - Extend `assets/moves/move_clip_map.json` coverage as new clips land (auto_map_moves.cjs).
 - Legibility pass on top of the catalog (orientation master prompt first: verify up-vector/facing
   BEFORE magnitude).

## 2026-11-19 — Lane B status (UE side base layer)

Owner-assigned lane B (Grok Bot declined this item in
`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`). Branch `muse/owner-mdickie`.
Target UE5.8 + Lyra, mobile-first. The web build is legacy; this is the UE
side of items #6 and the world systems.

**Done (staged, not yet pushed — GitHub API rate limit blocked the push):**

- World systems → UE: `native/include/bannon_mdickie_world.h` (48-week season,
  show types, card weights, main-event gate, attendance curve, payroll,
  missions, rivalry risk, HOF score) + `BannonPromotionManager` wrapper.
  ctest 13/13 pass.
- Fire Pro CPU AI → UE: `native/include/bannon_cpu_logic.h` (18 situations,
  damage tiers, pacing, finisher decay, priority chains, 9 personality
  traits) + `UBannonCpuLogic` + `BannonAIBrain` link. Built from public
  documentation — the decompile cross-check is queued (see below).
- WazaCraft → creation suite: `BannonCreationSaveProfile.h` (new — the header
  the creation manager referenced but which did not exist),
  `BannonCreationManager` craft validation + library.
- Attire bases → UE: `UCreationPartAsset` base-body fields,
  `UBannonMDickieBaseLibrary` (the web build's MDICKIE_MAP, same overrides +
  fallbacks), `assets/models/mdickie_bases/MDICKIE_BASES.json` catalog.
- Docs: `docs/MDICKIE_UE_MAP.md` (system → Bannon-home map, references
  alongside work), `docs/LYRA_EXPERIENCES_MDICKIE.md` (Career / Booker /
  Universe / Tournament / Exhibition specs), `docs/MDICKIE_STEAM_EXTRACTION.md`
  (WE extraction checklist, fold-in addendum to the runbook).
- Fixes: `BannonPromotionManager.cpp` StrikeMass compile break,
  `BannonFighterCharacter.cpp` missing constructor + `TriggerTaunt` link break.

**Steam-gated (not stubbed):** Wrestling Empire files (app 1620340) — the 10
base-body meshes, costume atlas, roster/save data, clips; Fire Pro files (app
564230). Both need the Oracle VM + Mars's Steam login. The Oracle VM exists
now (`bannon-oracle-vm`, 132.145.194.139) — infra is no longer the blocker.

**Queued (GitHub 429 hard stop, 2026-11-19):** Fire Pro decompile re-pull (95
files) + cross-check of the CPU AI work; the push itself. Recovery steps in
`docs/MDICKIE_UE_MAP.md` §6. **Do not ship a stub** for `unity_extract.py`.
(Correction 2026-11-19: the `unity_extract.py` restore once queued here is
NOT needed — the main copy is the real tool, restored 2026-07-20; see
`docs/MDICKIE_UE_MAP.md` §6.4.)
