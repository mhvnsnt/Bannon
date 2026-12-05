# PS-8b BRIEF — Creator 2K26 presentation (legacy last, real-model preview, 2K26-style tiles)

**Workdir:** `~/workspace/bannon-working-game/part-swap/ps8b-creator-presentation/`
**Order:** Mars 2026-11-23 ~19:17, replying to the PS-8 hair-browser proof shot:
(1) the browser still shows the procedural Three.js stuff in the creation kit
when it should be the high-level 2K26 stuff; (2) it's too small and needs to
look more like the WWE 2K26 menus.
**Base:** `main` (head `26a60178` at spawn — fetch the LIVE head before pushing;
the parent merges after verification, you do NOT merge).

## What Mars saw (verified by parent eye-check of ../ps8-browser/proof/shots/02-hair-browser.png)

1. **Legacy/procedural options are listed FIRST and one is SELECTED** — HAIR
   shows NONE, then a LEGACY section (SHORT/LONG/DREADLOCKS/MOHAWK (LEGACY))
   with SHORT (LEGACY) highlighted red as the selected option, and only then
   the real 2K26 catalog entries (HAIR #1, #2, ...). FACIAL HAIR is the same:
   NONE selected, then FULL BEARD/GOATEE/STUBBLE (LEGACY), then the real 2K26
   goatees. This violates Mars's PROCEDURAL-LAST rule (real models first and
   default; procedural dead last, legacy only).
2. **The preview pane is an empty stub** — "ThreePreview (stubbed for PS-8
   proof)", dark empty space, no model at all. PS-8's known limit: ThreePreview
   doesn't read profile parts.
3. **Tiny text-only rows, no pictures** — parts are ID-only text rows
   ("HAIR #1", "HAIR #ECG") in a narrow left column; the right 60% is empty
   stub space. 2K26's creation menus show big visual tiles with pictures of
   the parts. On a phone this reads small and cramped.

## Scope

1. **LEGACY LAST, everywhere in the creation pickers.** Legacy/procedural
   options move to the END of every picker list, in every category. The default
   selection is a real 2K26 part (or NONE where no part is the right default) —
   NEVER a legacy/procedural option. The LEGACY label stays (honest labeling),
   but legacy is last.
2. **ThreePreview renders the REAL character GLB with the selected parts
   applied.** Read the profile parts; apply them through CUSTOMIZE v1.5.0
   (`setPart` for mesh parts, `addBeard` for facial hair, hair colour/two-tone
   through the existing colour path). No stub, no procedural stand-in, no empty
   pane. The preview must show the character Mars is editing, with the picked
   hair/beard/part actually on them.
3. **2K26-style presentation: bigger visual tiles.** Parts show as tiles big
   enough to read on a phone-width screen, with a picture of the part wherever
   one can be produced. Thumbnails: render from the donor GLBs (the part's own
   mesh on a neutral head/body, or the donor's own render) — build from the
   existing render proof pipeline (PS-2/PS-3/PS-6/PS-7 proof shooters), do NOT
   hand-draw or invent part images. Where a thumbnail genuinely can't be
   produced for a category yet, say so in the report and keep the text row —
   but the HAIR and FACIAL HAIR browsers (the ones Mars saw) must be visual.
   Layout follows 2K26's creation-menu shape: picker + live model side by side
   (model visible while browsing), one screen per thing, nothing taller than
   one 412×915 viewport per screen where the design allows.
4. **Keep what PS-8 got right:** the real 14,440-part catalog, search/sort/
   paging, Proven/Texture/Unmapped badges, PlacementPanel + LayerStackPanel,
   NO CAPS (60/40 reference only, never enforced), save round-trip.

## Existing work it builds from (no from-scratch — Mars's standing rule)

- PS-8's PartBrowser + PlacementPanel + LayerStackPanel + CreationSuite
  (`src/components/wwe2k/`, `src/pages/CreationSuite.tsx`, `src/data/caw2k26.ts`
  — PR #516, merged; report in `../ps8-browser/REPORT.md`).
- CUSTOMIZE v1.5.0 (`tools/bricks-2k26/BANNON_CUSTOMIZE.html` — `setPart`,
  `addBeard`, colour path; docs in `docs/2K26-CUSTOMIZE.md` + `docs/CUSTOMIZE-API.md`).
- The existing ThreePreview component (find it; wire it, don't rebuild it).
- The PS-2/PS-3/PS-6/PS-7 proof shooters for thumbnail rendering.
- The menu rebuild's mobile rules (`~/workspace/bannon-menu-2k26/REPORT.md` —
  one 412×915 viewport per screen, 2K26 hub-and-spoke shape).

## Done criteria

- Legacy options last + never default-selected, in every picker (verified by
  screenshot + a harness check).
- ThreePreview shows the real character GLB with the selected parts applied
  (hair + beard at minimum — the Big Cash gray beard + a real 2K26 hair are
  the proof case).
- HAIR + FACIAL HAIR browsers are visual tiles with part pictures, readable at
  412×915; screenshots eye-checked by you.
- No regressions: search/sort/paging/badges/save round-trip still pass
  (PS-8's 75/75 logic harness).
- REPORT.md + HANDOFF.md in this workdir; LOG.md checkpointed.
- PR open + mergeable against main, base = live main head at push time.
  **Do NOT merge** — the parent verifies on origin and merges.

## Standing rules

- NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE: search the workspace + repo
  + GitHub first; every piece builds from existing work or states why none exists.
- PROCEDURAL-LAST is Mars's rule, not a suggestion: real 2K26 parts first and
  default; procedural/legacy dead last, never selected, never shown first.
- No procedural stand-in models anywhere in the creator UI.
- Push via the Git Data API from verified tree SHAs (NEVER from a sparse clone
  — NO-SPARSE-COMMIT LAW). Check `/rate_limit` before big runs; the arcade side
  shares the budget.
- If a fresh push script hits TOKEN MISSING, check for a runtime redactor
  injection in the token-name literal first (AGENTS.md).
