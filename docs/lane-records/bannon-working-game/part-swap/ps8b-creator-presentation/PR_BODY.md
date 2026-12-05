# PS-8b: creator 2K26 presentation — LEGACY LAST, real-GLB preview, visual pickers

Mars's order on the PS-8 hair-browser proof shot (2026-11-23 ~19:17): legacy/procedural options listed FIRST and one SELECTED (a PROCEDURAL-LAST violation), the preview pane an empty stub, and tiny text-only rows — "it needs to look more like the WWE 2k26 menus."

## What this does

1. **LEGACY LAST in every creation picker.** The legacy block moved to the bottom of `PartBrowser` (after the pager) — one change, all 9 call sites. Defaults are now a real 2K26 part (Hair #1, Teeth #1, Eyelashes #1) or NONE — never a legacy option. Legacy options stay for old profiles, at the bottom, still labeled LEGACY.
2. **ThreePreview renders the REAL character GLB** with picked parts applied through CUSTOMIZE v1.5.0 — donor hair via `setHair`, hair colour via `setColor`, beard via `addBeard`. No stub, no procedural stand-in (the cylinder + sphere are deleted). Default model is Bannon's GLB; an attire model's GLB takes over when picked. Full/Head zoom toggle. Meshopt decoder (Bannon's GLB requires it). Adaptive frame pacing (rendering never takes more than ~half the main thread). Hair-placement verification after `setHair` (the brick reports ok:true even when it misplaces on the Tripo rig). Honest captions when a part can't apply — never a silent failure.
3. **2K26-style visual presentation.** The hair picker opens with a **2K26 Hair gallery: 83 real hairstyles as picture tiles**, each rendered from a donor GLB on the neutral Albert head through the brick's `setHair`. The facial-hair picker opens with **4 beard style tiles** (the PS-7 PNGs) and every catalog row carries its category's swatch. New Beard Colour input (the UI had no way to set beard colour). K2Shell stacks below 768px (preview on top, 300px; panel full-width below); the header stacks on phones.
4. **Kept intact:** PS-8's catalog, search/sort/paging, badges, panels, NO CAPS, save round-trip.

## The honest limit

Per-catalog-part pictures are **impossible from data in hand** — no part→mesh join exists (partfit decode REPORT.md §12.3; needs the bakedfile02 catalog). A generic or index-guessed picture for a catalog part would be a lie. The donor gallery is the honest visual: a donor hair IS a real 2K26 hair with a real mesh and a real picture. Catalog parts stay text rows until the join lands (routed follow-up).

## Proof

- Logic harness **110/110** (75 PS-8 + 35 new PS-8b); `tsc --noEmit` clean; esbuild bundle builds.
- Thumbnails **83/83 rendered, 0 failed**.
- Playwright proof run (final, 2026-11-24 ~05:35–06:04 UTC): **19/19 checks PASS** — 8 legacy (hair, facial hair, eyelashes, teeth: LEGACY after the last catalog row + selected row is not legacy), 9 save (incl. donor hair, beard style, beard colour gray #8a8378, placement offset), Big Cash preview (no hair/beard failure caption on the 2K26 Nash GLB), mobile no-overflow (0px at 412×915). 21 screenshots, all eye-checked by the lane. 0 JavaScript page errors.
- **Big Cash proof case:** Bret donor hair + gray full beard on the 2K26 Nash GLB — the gray full beard is clearly visible in the head close-up.

## Files

10 code files (7 modified + 3 new) + 83 thumbnails under `assets/creation/thumbs/hair/` (4.9MB, split across 2 commits). 3 commits, all blobs verified on origin.

## Routed follow-ups (not this PR)

- bakedfile02 catalog (per-catalog-part pictures).
- Engine loader must learn `hair_donor_*` / `beard_style_*` ids.
- React shell build + deploy (incl. meshopt_decoder.js on the React page).
- Runtime GLBs in the deploy tree + APK asset lists (#355 gotcha).
- Preview lighting/exposure review (the bright PS-3 lighting lifts dark colours — near-black hair reads medium gray; material verified correct).

**Do NOT merge — the parent verifies on origin and merges.**
