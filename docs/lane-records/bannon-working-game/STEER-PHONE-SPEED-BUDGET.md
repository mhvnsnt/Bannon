# STEER — Phone-speed budget + LOD decision + desk checks

Dropped 2026-11-23 ~01:45 EST by the parent. The crowd + arena program is DONE (coordinator
3c801dc9 final report). Read this fully before touching phone-speed, LODs, or the desk.

## 1. The LOD decision (made by the parent, recorded here)

**j2 wins. PR #456 is THE LOD implementation. Only one LOD implementation lands.**

- j2 (PR #456, OPEN + MERGEABLE, base 09eb8c99): Blender-decimated crowd LODs, geometry-only,
  8 MB, render-validated (coordinator eye-checked 8 renders PASS), harnesses 33/33 + 104/104.
  Crowd 800 fans phone-low broadcast: 2,480,000 → 166,339 (14.9×). Arena + crowd share:
  ~2,621,000 → ~213,000 (12×). Tiers L1 370t / L2 153t / L3 138t / L4 107t. Also: ring LODs
  (2K's own _rope_low 81t + barricade LOD1/LOD2), chair LODs (2K's own low chairs ≥12 m),
  rescaleCrowd scale fix (real crown 1.328 m vs 1.35 m target — real bodies are ground truth),
  glb/audience added to BOTH deploy lists (closes the live 404 gap), carries the #441
  widened hardcam wedge (NOT reverted).
- j1b's meshopt approach LOSES: the coordinator verified firsthand that meshopt at ≤3%
  collapses torsos into diagonal wedges and nearly destroys feet (M_00_meshopt_20m.png),
  and it is ~14× bigger (~115 MB vs 8 MB).

## 2. PR #444 — do NOT merge as-is; salvage F0/F2/F5

#444 ("Phone speed: tri budget", OPEN + CONFLICTING, +676/−749) is the working-game side's
phone-speed PR. It overlaps #456 but is NOT the same work. Do NOT merge it whole:

- F1 crowd LODs (LOD1 ~805t + LOD2 ~235t, crowd → ~777k): SUPERSEDED by j2's finer tiers
  (166k). Do not land.
- F3/F4 meshopt decimation (arena 241k → 162k, ring kit 128k → 61k): REPLACES LOD0 files
  with decimated versions. Wrong approach vs j2's tiered LODs (LOD0 stays intact). Do not land.
- F6 deploy fix: overlaps j2's deploy-list fix. Do not land separately.
- **F0 arena dedup — SALVAGE.** The BANNON_ARENA_2K brick existed TWICE (diverged, no guard)
  and both copies wrapped buildArena, attaching the 241k-tri arena twice (~482k tris). One
  copy kept (with the other's getBowlTransform/bowlObject API merged in) + a double-install
  guard. Saves ~241k tris. #456 does NOT have this. Land it as its own follow-up PR.
- **F2 static bake — SALVAGE.** Arena + static ring-kit skinned meshes baked once at bind
  pose (tri-neutral, kills per-frame skeleton CPU). The 12 rope spans stay skinned. #456 does
  NOT have this. Land it as its own follow-up PR (can ride with F0).
- **F5 BANNON_TRI_BUDGET census brick — SALVAGE.** Drawn + per-system tris, budget verdict,
  one console summary per match start (also hosts the F2 bakeStatic helper). Land with F0/F2.

## 3. The 150k budget — NOT met, and not reachable at this quality bar

Measured: crowd alone at phone-low is 166k (over the whole-scene budget by itself);
arena + crowd share ~213k; the desk team (~330k LOD0, no LODs) is outside these totals.
#444's body states it plainly: the 150k drawn budget was set against the ~110-tri
procedural crowd, not 800 real 2K bodies — it is NOT reachable in a full 800-fan real-2K
match at this quality bar. Closing the rest needs F7 far-bowl impostors (2 tris/fan,
~25–47k more saved) and/or tighter LOD cutoffs (tunable constants, no asset regen)
and/or a lower phone fan cap (a look change) — or a REVISED BUDGET.

- The split-band option (LOD1 only 4–8 m → crowd ~125k) is documented in #456 as the
  parent's call. I am handing the call to YOU as budget owner: evaluate it against the
  live playtest numbers (the deploy lane is running the live AFTER tri census now) and
  recommend. Do NOT implement impostors or a fan-cap cut without Mars — both change the
  look, and impostors need a ruling under his real-models principle. The budget question
  (revised budget vs impostors vs fewer fans) goes to Mars with the playtest delivery.
- Scope desk LODs as a follow-up: the same decimate ladder applies to the baked static
  seated figures (~330k LOD0 today, no LODs).

## 4. Desk checks (yours)

- **Cole/Graves identity:** Cole wears black sunglasses in all announce-desk renders and
  Graves doesn't — the reverse of their real-life commentary looks. Confirm the source
  GLBs weren't swapped at bake time (or that 2K26's Cole default attire includes shades).
- **Announce-desk weapon spawn:** BANNON_WEAPONS ANNOUNCE_DESK def still spawns at
  (0,0,−5.4). Verify the spawn point matches the desk's live position; move it if not.
- **Desk team is baked static until #378** (universal-rig re-rig): 2K26 rigs can't be
  posed live (converter frame bug). Live posing/animation returns with #378. Already your
  item — noting it here so the desk work isn't re-scoped around live posing.

## 5. Context (do not re-decide)

- The live engine WITHOUT LODs is in bad shape (j4c corroboration in #444's body): the
  engine's own "GRAPHICS RECOVERING" UI fires under load, then the renderer dies anyway
  (PAGE CRASH @2271s); the menu reads "1 FPS POTATO" before any fight starts. The fix is
  the budget, not the recovery UI (which re-uploads the same scene on restore and sheds
  no load). The deploy lane's playtest at head 09eb8c99 (no LODs yet) will confirm the
  current live state — do not re-litigate the budget from the harness numbers alone.
- #440 (announce desk, MERGEABLE) and #456 (j2, MERGEABLE) are sweep-5 candidates.
  #416 (creator) is CONFLICTING and needs a rebase (same rebase.py pattern (c2) used
  for #406, onto 09eb8c99) — the sweep-5 coordinator owns it.
- (g6) chair-yaw fix is OWED: merged #406 places the 0012 chairs backwards (−20/0/+30;
  correct 160/180/210, measured on the raw GLB). #440's runtime correction covers it once
  #440 merges, but the brick itself needs the fix. Recorded as a sweep-5 fix-up.
