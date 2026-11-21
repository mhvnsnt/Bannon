# Visual proof — V1 lane (Bannon verify-and-complete)

> **SUPERSEDED 2026-11-19 ~19:15 (Mars): the 5 move-SEQUENCE images below (seq_*.png) are REJECTED — Mars: "those don't look correct at all... that's all wrong and it doesn't look right at all."** A 7-joint stick figure can't lie flat or bridge, so the sequences don't read as wrestling moves. Do NOT show them to Mars again. The side-by-side viewer lane now owns move visuals: retargeted clips rendered on a REAL RIGGED BODY, side-by-side with source-game footage from the console emulator, judged by "does it LOOK like the real move?" The 4 CHARTS (coverage, bios, book-matches) are unaffected — fine as data.

**Lane:** V1 visuals · **Rendered:** 2026-11-19 (evening EST) · **Renderer:** `_k1data/render_visuals.py` (matplotlib, re-runnable)
**Rule this serves:** Mars, 2026-11-19 ~18:57 — every program report must include visual proof. No text-only reports.

All move-sequence images are **DATA RECONSTRUCTIONS from real K1 clip data, not in-game footage** — each image says so on its face.

## Shared method (applies to all 5 sequence renders)

- **Source data:** K1 lane output on Bannon branch `muse/k1-aki-move-study` (PR #139, commit `f28a01f5`), under `assets/moves/ik/aki/no-mercy/by-category/`. Fetched via the GitHub API only; no repo was cloned.
- **What is drawn:** each panel is one K1 positioning keyframe (chronological by frame). Stick figures are built from the 7 FK joints per performer (`pelvis, chest, head, haL, haR, ftL, ftR`), side view (x = forward, y = height). Attacker cyan, receiver orange, white dot = pelvis.
- **Root-height correction (documented, not invented):** the sibling converter's `fk_frame()` (`tools/aki/aki_to_bannon.py`, branch `muse/web-upgrade`, read via API to understand the frame) sets ONLY the pelvis point to the OM height — the rest of the chain stays rooted at Bannon REST pelvis height (0.90 m). The renders translate the non-pelvis joints by `(pelvis_m − 0.90)` so each body sits at its true measured height. Relative limb geometry is untouched. Without this, Frog Splash's attacker would draw with his pelvis floating 1 m above his chest.
- **Two local frames:** each performer is drawn in their own local frame (root at origin, facing +X). Horizontal spacing between the two figures is **display-only** — the bank does not encode the shared world frame. The receiver is mirrored to face the attacker (K1: the receiver faces the attacker; the bank does not encode facing). Only heights are to scale; `rel_height_m` is frame-independent and is labeled on every panel.
- **Pelvis-height trajectory strip:** under the panels, attacker vs receiver pelvis height (OM-derived, frame-independent) across the keyframes. This is the most reliable signal in the data and the part to trust most.
- **State tags** (`▼ … ON THE MAT` when pelvis < 0.30 m, `▲ … AIRBORNE` when pelvis > 1.30 m) are annotations derived from the real pelvis heights only — no pose is guessed.

## Shared caveats (also printed on every sequence image)

- **FK cannot show a body lying flat.** The converter's FK is rotation-only with a yaw-only pelvis hinge, so a downed performer reads as crouched, sometimes with feet below the mat line (visible in Rock Bottom / Stunner impact-end panels and the Spear mid panel). That is the FK's limit, not a rendering bug — trust the pelvis-height numbers and the trajectory strip for the true up/down story, not the figure's posture.
- **Handedness (left/right) is unverified** (converter G5) — the mapping is identity by construction.
- **60 fps assumed** (N64 display rate) for all timings.
- OM-x/z horizontal travel is in raw 10-bit units with no recovered meter scale, so no horizontal distances are drawn to scale.

---

## 1. `seq_rock-bottom.png` — Rock Bottom (No Mercy)

- **Shows:** 5 keyframes (start f0 → mid f35 → lift peak f47 → impact f63 → end f69), attacker + receiver. Receiver pelvis: 0.86 m → **1.33 m peak** → 0.16 m impact → 0.18 m end. Drop 1.17 m in 16 frames, max fall speed 22.3 m/s, **0 bounce**, receiver reacting from frame 1.
- **Source:** `assets/moves/ik/aki/no-mercy/by-category/front-special-grapple.json`, branch `muse/k1-aki-move-study` (PR #139). Move `nm:front-special-grapple:rock-bottom`, AnimIDs 1240/1241, clips `anim_37FA` (70f) / `anim_37FB` (68f); Bannon clips `AKI_ROCK_BOTTOM_P1` / `AKI_ROCK_BOTTOM_P1__RECV`. Coverage: **full**.
- **Proves:** the K1 data captures the full lift-and-slam arc with measured heights and timing — the real Rock Bottom peaks at 1.33 m and slams at 22 m/s, numbers Bannon's physics can now target instead of hand-tooled guesses.
- **Caveats:** as shared above; receiver figure reads as crouched (not flat) at impact/end — see the FK limitation.

## 2. `seq_core-stunner.png` — Core Stunner (No Mercy)

- **Shows:** 5 keyframes (start f0 → lift peak f16 → mid f19 → impact f32 → end f38). Receiver barely lifts (**peak 0.97 m** — a snap-down, not a lift), then drops 0.81 m in 16f, max fall speed 9.7 m/s, **bounce 1** (rebound 0.136 m), receiver reacting from frame 1. Attacker sits out to 0.48 m pelvis at mid.
- **Source:** `assets/moves/ik/aki/no-mercy/by-category/front-special-grapple.json`, branch `muse/k1-aki-move-study` (PR #139). **Name note: "Core Stunner" is the Bannon DataTable name; the AKI source move is Stone Cold Stunner** (AnimIDs 1228/1229, clips `anim_37EE` 36f / `anim_37EF` 39f; Bannon clips `AKI_STUNNER_P1` / `AKI_STUNNER_P1__RECV`). Coverage: **full**.
- **Proves:** the Stunner's sell is a fast snap-down with a small bounce — the exception that proves K1's headline finding that receivers almost never bounce (94% zero bounce).
- **Caveats:** as shared above; receiver figure reads as crouched (not flat) at impact/end.

## 3. `seq_spear.png` — Spear (No Mercy) — PARTIAL, attacker only

- **Shows:** 3 keyframes only (start f0 → mid f13 → end f25), **attacker only**. Attacker pelvis dips to 0.37 m at mid (the drive) and recovers to 0.91 m. The 4th panel is an explicit **NO DATA** panel for the receiver.
- **Source:** `assets/moves/ik/aki/no-mercy/by-category/running-attack.json`, branch `muse/k1-aki-move-study` (PR #139). Move `nm:running-attack:spear`, AnimIDs 2198/2199/2200, attacker clip `anim_3BBA` (26f); Bannon clip `AKI_SPEAR_P1`. Coverage: **partial** — "attacker clip only; no dedicated receiver clip in the bank (AKI plays a generic system-range reaction for these moves)".
- **Proves:** the missing Spear receiver is a **structural fact of the bank, not missing work** — no plain P2 exists for Spear by design. No receiver pose was invented; the render shows the gap honestly. The nearest victim-side clip (the `(Reversal 1)` phase P2, roles swapped) is recorded as a candidate in the K1 file, never as the pair, and is not drawn.
- **Caveats:** no lift-peak/impact keyframes exist (they are defined off the receiver trajectory, which does not exist); no drop/fall/bounce data exists for this move. Attacker figure's feet dip below the mat line at mid — the FK limitation (the spear is a horizontal drive the rotation-only FK cannot fully express).

## 4. `seq_german-suplex-pin.png` — German Suplex Pin (No Mercy)

- **Shows:** 5 keyframes (start f0 → mid f11 → lift peak f12 → impact f17 → end f21) in just 0.37 s. Receiver pelvis: 0.85 m → **1.24 m peak** → 0.55 m impact → **0.59 m at end**. Drop 0.69 m in 5f, max fall speed 15.4 m/s, 0 bounce, receiver reacting from frame 2.
- **Source:** `assets/moves/ik/aki/no-mercy/by-category/back-strong-grapple.json`, branch `muse/k1-aki-move-study` (PR #139). AnimIDs 1416/1417 (plus phase AnimIDs), clips `anim_38AA` / `anim_38AB` (22f each); Bannon clips `AKI_GERMAN_SUPLEX_PIN_P1` / `AKI_GERMAN_SUPLEX_PIN_P1__RECV`. Coverage: **full**.
- **Proves:** **the pin is in the data** — the receiver ends held at 0.59 m pelvis height (bridged pin), not flat on the mat (0.18 m, cf. Rock Bottom's victim). The end pose alone distinguishes pins from throws, with no label needed.
- **Caveats:** as shared above. Mid and lift-peak keyframes are 1 frame apart (f11/f12), so their trajectory labels sit close together.

## 5. `seq_frog-splash.png` — Frog Splash (No Mercy)

- **Shows:** 4 keyframes (start f0 → impact f6 → mid f7 → end f14). Attacker pelvis starts **1.97 m** (already airborne), peaks at **2.64 m**, lands at 0.97 m. Receiver stays low: 0.69 m → 0.41 m. Drop 0.28 m in 6f, max fall speed 7.2 m/s, 0 bounce.
- **Source:** `assets/moves/ik/aki/no-mercy/by-category/strong-flying-attack-to-laying-opponent.json`, branch `muse/k1-aki-move-study` (PR #139). AnimIDs 3517–3521, clips `anim_40DF` (15f) / `anim_40E0` (7f); Bannon clips `AKI_FROG_SPLASH_P1` / `AKI_FROG_SPLASH_P1__RECV`. Coverage: **full**.
- **Proves:** the dive's real height profile — a 2.6 m+ apex — and that the move is over in 0.25 s. The airborne frames are where the OM root correction matters most (without it the attacker's body would draw at ground level).
- **Caveats:** only **4 keyframes** — there is no lift-peak keyframe because the receiver starts on the mat (peak = frame 0). The receiver clip is only 7 frames; the receiver's pelvis (0.69 → 0.41 m) sits higher than a flat-lying body (0.18 m) — that is what the clip data says, rendered as-is, not adjusted. The receiver figure reads as crouched rather than lying — the FK limitation.

---

## 6. `chart_k1-coverage.png` — K1 coverage (AKI move study)

- **Shows:** stacked bars — No Mercy base moves 1,626 (605 full / 1,021 partial / 0 gap); VPW2 unique moves 2,543 (1,512 full / 1,031 partial / 0 gap); 2K DataTable on main 175 (7 full / 3 partial / 165 gap); 2K DataTable + PR #127: 175 (24 full / 7 partial / 144 gap).
- **Source:** coordinator-verified numbers, cross-checked by this lane against K1 `assets/moves/ik/aki/index.json` on branch `muse/k1-aki-move-study` (PR #139) — all eight figures match exactly.
- **Proves:** both AKI games have **zero** base-move gaps (every move has clip data); the 2K DataTable is the thin spot (165 of 175 unwired on main; PR #127 closes 21).
- **Caveats:** none on the numbers. "Partial" includes single-performer moves (782 NM strikes/solo) that have no receiver by design — see K1_AKI_IK.md.

## 7. `chart_moves-wired.png` — Moves wired to clips

- **Shows:** stacked bars — VPW2 movesets 14,118 (10,765 clip-linked / 3,353 unlinked); No Mercy 545 clips wired of a 1,626-move universe (1,081 not wired); WrestleMania XIX 1,905 clips registered, **0 named**; 2K DataTable 31/175 linked (144 not linked).
- **Source:** coordinator-verified program numbers (2026-11-19). VPW2 unlinked count cross-checked against K1 `index.json` (`vpw2_moveset_entries.gap` = 3,353 — matches; 14,118 − 3,353 = 10,765).
- **Proves:** VPW2 wiring is the furthest along; WMXIX is registered but entirely unnamed (the naming work is the gap, not the clips); No Mercy wiring (545/1,626) and 2K linking (31/175) are the open work.
- **Caveats:** the 3,353 unlinked VPW2 entries are **all unnamed moveset slots** (empty/unused) — zero named VPW2 moves lack clips (K1). The chart footnotes this so the gray bar is not misread as missing content.

## 8. `chart_bios.png` — Bios landed

- **Shows:** one stacked bar — 416 / 416 bios landed (Section A 111 + Section B 137 + Section C 168).
- **Source:** coordinator-verified program numbers (2026-11-19); 111 + 137 + 168 = 416 arithmetic verified by this lane.
- **Proves:** the bio work is complete — all 416 landed.
- **Caveats:** none.

## 9. `chart_book-matches.png` — Book matches placed

- **Shows:** one stacked bar — 65 of 481 placed (53 approved + 12 proposed, round 2; 416 remaining).
- **Source:** coordinator-verified program numbers (2026-11-19); 53 + 12 = 65, 481 − 65 = 416 arithmetic verified by this lane.
- **Proves:** book-match placement is 13.5% done (65/481) — the approved + proposed work is real but most of the 481 remains.
- **Caveats:** none on the numbers. The 416 remaining here is a coincidence with the 416 bios — different 416.

---

## Files in this directory

| File | What it is |
|---|---|
| `seq_rock-bottom.png`, `seq_core-stunner.png`, `seq_spear.png`, `seq_german-suplex-pin.png`, `seq_frog-splash.png` | Move-sequence renders (2000×1220 px, dark background, phone-readable) |
| `chart_k1-coverage.png`, `chart_moves-wired.png` | Program coverage charts (1600×900 px) |
| `chart_bios.png`, `chart_book-matches.png` | Single-topic charts (1600×650 px) |
| `VISUALS_INDEX.md` | This index |
| `_k1data/` | Working data + renderer (NOT deliverables): fetched K1 category JSONs, `index.json`, `README.md`, `five_moves.json` (the 5 moves extracted), `render_visuals.py`, `aki_to_bannon.py` (converter, read-only reference from `muse/web-upgrade`, used only to understand the FK frame) |

**Note:** `k1-coverage.png` (2026-11-19 23:59) in this directory was **not** produced by the V1 lane — it pre-dates this lane's run and belongs to another lane/process. It is not indexed here.

## What was NOT done (per brief)

- No physics architecture visual (S5 owns it).
- No PRs, no branch touches — image files only. The sibling `muse/web-upgrade` branch, HTML engine files, and Grok Bot branches were not modified (the converter was read via API only).
- Nothing was downloaded to the Oracle VM (disk freeze); all work was local in this sandbox.
