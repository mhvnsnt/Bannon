# Measured geometry v8 — Bannon creator vs real 2K screens

**What this is:** the v8 layout-tightening pass, measured the same way
v7 was — `getBoundingClientRect` on the 390×844 phone viewport
(`shots/v8-measure.json`), against the real-2K measurements in
`MEASURED_GEOMETRY.md` (bounding boxes on the refs, 16:9 landscape).
v8's job was Mars's verdict on v7 — "kind of better, but get the
layout cleaner and more like the WWE games" — specifically: panels
~2x too wide, text ~2x too big and chunky, header a heavy band, the
preview squeezed behind the menus.

**Source status: unchanged from v7.** The 13 real create_moveset
`.jsfb` layout files are still unrecovered (see MEASURED_GEOMETRY.md
"Source status"); every real-2K number below is still a
measured-from-screenshot value, not a source value. Nothing in v8
changes that — v8 closes the gap to the MEASURED real geometry.

## What v8 changed (all in `app/styles.css` + render-only `app.js` edits)

| Element | v7 | v8 | Real 2K |
|---|---|---|---|
| Header height | 44px (5.2%h) | **37px (4.4%h)** | ~4%h |
| MOVES panel width | 54% | **34%** | 26.3% |
| Sub-panel width | 40% | **32%** | 25.1% |
| Slots panel width | 40% / 54% (wide) | **34%** both | 26.3% |
| Subcat column width | 28% | **26%** | ~22% |
| Finishers panel width | 56% | **36%** | 25.8% |
| Browser list width | 56% | **40%** | 26.4% |
| Roster list width | 50% | **40%** | 28.4% |
| Category row height | ~44px | **24px (2.84%h)** | ~28px @1080p (2.6%h) |
| Row name type | 12.5px | **11.5px** | — |
| Row meta type | 10px | **9px** | — |
| Roster rows visible | 9 | **11** | — |
| Footer height | ~38px | **32px (3.8%h)** | ~3%h |

Width ratios vs real 2K: MOVES 1.29x (v7: 2.05x), sub 1.27x (1.59x),
slots 1.29x (2.05x), subcats 1.18x (1.27x), finishers 1.40x (2.17x),
browser 1.52x (2.12x), roster 1.41x (1.76x). Every panel is now
1.2–1.5x real width, down from 1.6–2.2x.

## v8 measured geometry (390×844 portrait, % of screen)

### MOVES — `v8-chono-moves.png`
| Element | x | y | w | h | Real 2K |
|---|---|---|---|---|---|
| Main menu panel | 2% | 9% | 34% | 53.4% | 26.3% × 69.4% |
| Sub-panel (STANDING) | 38% | 9% | 32% | 17.4% | 25.1% × 25.5% |
| Header | 0% | 0% | 100% | 4.4% | ~4%h |
| Footer | 0% | 96.2% | 100% | 3.8% | 3.0%h |

15 categories + SAVE all visible, no scroll. Truncation: 0
("MATCH TYPE — EMPTY" fits after the meta text was shortened).
Panel height is content-driven (15 categories vs real 2K's ~19 rows);
the real panel is taller because it holds more rows, not because its
rows are taller — ours are 24px vs real ~28px at 1080p scale.

### SLOTS — `v8-chono-front.png` (Standing / Front) + `v8-chono-ground.png`
| Element | x | y | w | h | Real 2K |
|---|---|---|---|---|---|
| Subcat column | 2% | 9% | 26% | 17.1% | ~22% wide |
| Slot panel | 30% | 9% | 34% | 80% | 26.3% × 66.7% |
| Slot panel, wide (GROUND) | 2% | 9% | 34% | 80% | 26.3% × 66.7% |

Subcat column is at real width (26% vs the ~22% estimate — the
estimate itself is ±4%). 8 slot cards visible (real 2K shows ~6–7);
long names wrap to 2 lines cleanly, like real 2K. Truncation: 0.

### FINISHERS — `v8-chono-finishers.png`
| Element | x | y | w | h | Real 2K |
|---|---|---|---|---|---|
| Finishers panel | 2% | 9% | 36% | 68% | 25.8% × 58.2% |
| Footer (7 prompts, 2 lines) | 0% | 93.8% | 100% | 6.2% | 4.7%h |

All 9 finisher cards visible (KOC2 STF + 8 empty), single-line
names and roles after the 11.5px/0.8px empty-name and 1.5px role
fixes. Only "HELL IN A CELL FINISHER" still wraps (22 chars, one
card, reads fine). Truncation: 0.

### MOVE BROWSER — `v8-browser.png`
| Element | x | y | w | h | Real 2K |
|---|---|---|---|---|---|
| Head (ALL + count + buttons) | 2% | 9% | 40% | 4.0% | — |
| Alphabet strip | 2% | 13.5% | 40% | 3.4% | — |
| Search | 2% | 17.5% | 40% | 3.3% | — |
| List | 2% | 21% | 40% | 55% | 26.4% × 78.3% |
| ADD / REPLACE cards | 2% | 81.8% | 76% | 9.7% | bottom-centre |
| CONFIRM / CLEAR bar | 2% | 94.8% | 96% | 4.0% | — |

Browser rows 32px (3.79%h). Count shows "1,559" when unfiltered,
"N / 1,559" only when filtered (fixes the v8-first-shot count
clipping). Truncation: 53 of 65 visible rows elide long names
("Stalling Elbow Drop" → "Stalling Elbo…") — the full name shows in
the ADD card when a move is selected. This is the portrait floor:
at 40% width the name column is ~85px ≈ 15 characters.

### ROSTER — `v8-roster.png` / `v8-roster-chono.png`
| Element | x | y | w | h | Real 2K |
|---|---|---|---|---|---|
| Name list | 2% | 9% | 40% | 64% | 28.4% × 71.7% |
| Detail strip | 2% | 77.2% | 96% | 15.8% | (bottom on portrait) |
| Render zone | 22% | 3% | 78% | 70% | model 35.4% × 96.2% |

11 rows visible (v7: 9), rows 38px (4.5%h, 2-line: name + slots).
Truncation: 53 of 209 roster names elide at 40% width — accepted
trade-off, the full name shows in the detail strip when selected.
The row sub-line now shows the promotion only ("VPW2 roster",
"New Japan Jr.") — the finisher used to sit there too and always
truncated to "Finisher: …", which read as noise; the finisher still
shows in the detail strip when a wrestler is selected.
The render dominates the right ~78% of the screen, as on the real
screen (model ~35% of a 16:9 width = ~62% of a 9:16 width — ours is
wider in % terms because portrait is narrow).

## Why panels can't hit real 26% width in portrait (the floor)

Real 2K is landscape-only; 26% of a 1920px screen is 500px. 26% of
a 390px phone is 101px. The floors, measured from the actual text:

- MOVES panel floor ≈ 34%: "CROWD INTERACTION" (18 chars) at 11.5px
  ≈ 99px + count badge ~16px + padding 16px ≈ 131px. At 26% the
  name alone would fill the panel with no room for badge or padding.
- FINISHERS floor ≈ 33–36%: "EMPTY — TAP TO FILL" (19 chars) at
  11.5px ≈ 107px + padding 22px ≈ 129px.
- BROWSER floor ≈ 40%: name + source badge + fav star. Below 40%
  the name column drops under ~12 characters and stops identifying
  the move.
- ROSTER floor ≈ 40%: "Abdullah The Butcher" (20 chars) at 11.5px
  ≈ 110px + padding; 40% already elides 53/209 names.

v8 sits at or just above each floor. The remaining 1.2–1.5x width
gap vs real 2K is NOT slack — it is the readability floor of a
390px portrait screen. The gap closes exactly in LANDSCAPE: at
844px wide, real 26% = 219px, which clears every floor above. A
landscape layout pass (rotate the phone → real 2K proportions) is
the v9 step that gets to 1.0x; portrait cannot get there without
unreadable text.

## What is still not at real-2K level (honest list)

- Panel widths: 1.2–1.5x real (portrait floor, see above — closes
  only in landscape).
- Text: rows 24px vs real ~28px at 1080p is now CLOSE in % terms
  (2.84%h vs 2.6%h), but real 2K's type is finer — ours still reads
  slightly chunkier at 11.5px on a 390px screen.
- The ring: v8 re-shots (moves/finishers/browser) show the ring
  lane's real 2K26 ring; roster/ground/front shots (full run) show
  the procedural ring. Mixed preview across the set — panels are
  identical in both. The ring lane owns the ring; v8 owns panels.
- Browser: no move preview (Bannon stands; real 2K shows the
  wrestler performing the move) — retarget pipeline still missing.
- Roster: renders for 12/209 wrestlers; the rest get the mono
  Bannon silhouette. Nameplate is initials, no headshots.
- Arena is 2K19, not 2K26. Bannon is the only preview model.
- Footer on finishers wraps to 2 lines (7 prompts); real 2K fits
  its prompts on one line at 1080p width.

## Verification

- Harness: `shot8.js` (CDP to Playwright Chromium 1255, 390×844,
  SwiftShader), server on 8931. Full run 2026-11-21 ~11:56–12:09
  (7 shots, exit 0); re-shoot 1 (~12:10–12:24, moves/finishers/
  browser for the EMPTY + wrap + head fixes); re-shoot 2 (moves/
  browser — transient arena-load failure on the moves re-shoot +
  the count-clipping fix).
- Side-by-sides: `shots/sbs8-*.png` via `make_sbs8.py` (real 2K
  boxes in red, v8 boxes in green, both from measured numbers).
- 5 bugs found + fixed during v8 verification: detail-strip clip
  (EDIT button), "MATCH TY…" truncation, finisher-card wraps
  (name + role), browser head count wrap-then-clip, RESET CAMERA
  chip clipped behind the compare cards.
- Note: the moves re-shoot hit one transient "ARENA UNAVAILABLE —
  3D DIDN'T LOAD" (arena GLB fetch under machine load; finishers +
  browser loaded fine minutes later on the same code). Re-shot.
- Note for the ring lane: the re-shot frames show a magenta/pink
  floor area at the bottom of the frame (below the BANNON apron)
  that was grey in v7 — flagged, not verified, ring lane's call.
