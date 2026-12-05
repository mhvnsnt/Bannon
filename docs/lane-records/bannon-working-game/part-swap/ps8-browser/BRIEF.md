# PS-8 — 54-category browser + parts_placement offsets + 60/40 layer stack UI

Steer item (8). After PS-2. Mars ordered the universal swapper 2026-11-23
14:42 — any part on any character; this lane is the visible payoff: the
part browser in the creator.

## Existing work it builds from (do NOT start from scratch)
- The 14,440-part catalog (`caw2k26-parts.ts`); the 54-category mapping
  (`caw2k26.ts`); `CASPartCategories` names.
- `wwe2k26-cas-screens.json` (`parts_placement` ×4, `create_block_body_*`).
- WH's MANIFEST `offsets` + `default_socket` (placement design reference)
  and layer-stack UI (per-item ops: delete/hide/show/swap/recolor/material/
  reposition/layer up-down).
- `src/data/layers.ts` (limits already in code — fix the two exact-match →
  prefix-match counter changes noted in `CreationSuite-2K26-WIRING.md`).
- 2K26's limits (60 attire + 40 head/body layers; Body 40, Attire Ring 1/2
  60, Entrance Attire 1/2 60 — Ringside Report).
- PS-2 (PR #483 MERGED — browser shows proven slots; unproven slots marked
  as such, NOT hidden) + PS-3 (PR #511 MERGED — CUSTOMIZE v1.3.0 fit) +
  PS-6 (PR #514 MERGED — CUSTOMIZE v1.4.0 hair chains; read
  `../ps6-hair/REPORT.md` + `../ps3-fit/REPORT.md` for the current brick
  state).
- Program PLAN.md §PS-8 + §5 (Big Cash check) + LOG.md in
  `~/workspace/bannon-working-game/part-swap/`.

## Scope
(a) Build the 54-category browser from the catalog + category names
    (replace the hardcoded placeholder lists per
    `CreationSuite-2K26-WIRING.md`).
(b) `parts_placement` UI — per-part position/rotation/scale offsets,
    persisted in the save profile.
(c) Layer-stack UI — 60 attire + 40 head/body layers with WH-style layer
    up/down + render order.

## Done criteria
- All 54 categories browsable from real catalog data.
- Placement offsets persist and re-apply.
- Layer stack enforces 60/40 with up/down.
- Big Cash look buildable end-to-end in the UI (§5).

## Branching
- Base on `main` directly (the sweep merged web-upgrade into main ~17:07;
  main head is now `f32d408d` after the #514 merge). Fetch the live main
  head right before pushing — work keeps landing. Push via Data API only
  (gh api / curl — NEVER urllib for large POSTs; build token/key names by
  concatenation). Verify on origin via compare API. Check PR state via API,
  not branch head. Do NOT merge — the parent merges after verification.
- If your change touches BANNON_CUSTOMIZE.html or BANNON_BODY_MORPHS.html,
  build from the main head's copies (v1.4.0/v1.3.0 as merged in #514) —
  never from an older branch copy.

## Report
- REPORT.md + HANDOFF.md in this workdir; checkpoint the program LOG.md
  (`~/workspace/bannon-working-game/part-swap/LOG.md`).
- Report back: PR number, head, files, proof (screenshots of the browser +
  a Big Cash build), and any slots that stay unproven.
