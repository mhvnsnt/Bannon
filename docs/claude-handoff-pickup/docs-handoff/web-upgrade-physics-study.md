# Handoff — physics references study (web-upgrade-physics-study)

**Branch:** `muse/web-upgrade-physics-study` (off `muse/web-upgrade` @ 6eec7cde)
**Date:** 2026-11-19 · **Lane:** physics references study (research only, no code)
**Deliverable:** `docs/physics-references/` — one file per game + synthesis +
verify log.

## What was studied

Mars's directive: study the physics of the games whose feel we want — Casual Pro
Wrestling, Gang Beasts, Human Fall Flat — deeply: grab, momentum, weight,
floppiness, recovery. All three games were studied from public sources only
(manuals, developer interviews, wikis, reviews, forum posts). **The author has
not played any of the three games**; every feel claim is traced to a cited
source. Mars owns Gang Beasts on Steam (11.2 hrs), so he can check the Gang
Beasts notes against his own feel.

## Files

| File | Contents |
|---|---|
| `docs/physics-references/casual-pro-wrestling.md` | CPW: the blend architecture (classical animation + ragdoll at incapacitation, NOT active ragdoll); Strength-vs-Weight lift tax; graduated down states; roll recovery; the published counter formula (v0.14.20); what Bannon takes / does not take |
| `docs/physics-references/gang-beasts.md` | GB: per-hand grabs and grip quality; momentum throws; uniform bodies, weight felt in the carry; the KO system (developer-quoted numbers, 2018); grab stalemates as the anti-pattern |
| `docs/physics-references/human-fall-flat.md` | HFF: sticky hands on a wobbly body; bracing; momentum as the skill ceiling; free recovery; the HFF2 cancellation — three years scrapped for being "too stiff, too polished" |
| `docs/physics-references/synthesis.md` | 7 cross-cutting principles + 27 design inputs (DI-01–DI-27) mapped to the exertion extension plan's Phases 0–7, each traced to game + source; what Bannon deliberately does not take; unverified list |
| `docs/physics-references/verify-log.md` | Evidence labels per the repo law: 27 FETCH-VERIFIED (bytes + sha256), 2 SEARCH-VERIFIED (full page text; direct fetch blocked), 8 SEARCH-VERIFIED (snippets, corroboration only), 0 UNVERIFIED, 0 BROWSER-GATED |

## Top design inputs (one line each)

1. **HFF2 rule — never tune the struggle out.** Sakalauskas scrapped three years
   of sequel work when it got "too stiff, too polished"; the wobble is the
   product. If exertion tuning makes gassed men look clean, it is wrong.
2. **CPW validates Bannon's architecture.** The shipped wrestling game explicitly
   rejected active ragdoll as clunky; classical animation + ragdoll at
   incapacitation is the proven shape. Bannon already does this — do not drift.
3. **Carry quality modulates the delivery (Phase 1).** In Gang Beasts, grip point
   sets lift height and control (shoulder+hip best, chest/back = head height,
   limbs = pivot). A well-set hold delivers clean; a loose hold slips at the
   peak.
4. **Velocity at contact IS the damage, and the attacker shares the risk
   (Phase 3).** Gang Beasts throws run purely on release velocity — and a late
   release drags the thrower off with the victim. A collapsed spear takes the
   attacker down too.
5. **Post-getup stability window (Phase 7).** Gang Beasts gives 4 seconds of
   damage grace after waking from a KO; CPW guarantees the roll when rested. A
   man who just got up should not be instantly re-downed.
6. **The muscle model is the anti-stalemate clock (Phase 5).** Gang Beasts fights
   stall in endless edge grappling; CPW submissions end when the holder's energy
   runs out. Every sustained effort in Bannon must have a metabolic deadline.
7. **Ship the botch-frequency knob, default conservative (plan Q2).** CPW had to
   dramatically lower its botch chance post-launch because the computation was
   wrongly high. Botches must be rare enough to be drama, not routine.
8. **Taunts rest (Phase 7).** Both floppy-family games treat the taunt/comeback
   beat as recovery. Supports the plan's default.

## What could NOT be verified

- CPW's exact lift formula (Strength vs. Weight) — described in the manual,
  never published in full. Only the counter formula is published.
- Whether CPW's v0.14.20 counter formula is still current at 0.19.3.
- Gang Beasts grab-break forces, lift forces, body masses — never published;
  non-KO get-up timing has no source; the 2018 KO numbers carry the
  developer's own "some values have changed" caveat.
- Human Fall Flat joint torques, grab force limits, body mass — never published;
  get-up mechanics inferred from control lists, not stated.
- No live-browser checks were needed; BROWSER-QUEUE is empty.

## Notes for the coordinator

- No code was touched; no files deleted; this lane is docs-only.
- The exertion plan lives in the program workdir
  (`~/workspace/bannon-upgrade-program/liftphys-every-move-plan.md`), not in
  the repo — the synthesis maps to its Phases 0–7 by section reference.
- The CPW manual is the strongest source in the study (live, maintained,
  publishes formulas). If a future lane wants deeper CPW material, the manual's
  changelog is the tuning diary — every ragdoll/botch fix is dated there.
- The Gang Beasts fan wiki's K.O. page contains an inserted remark ("There is
  not a chance that this is true.") inside the sentence about waking with full
  HP; the claim is corroborated by the developer quote in the Steam thread, so
  it stands — noted in the Gang Beasts file for honesty.
