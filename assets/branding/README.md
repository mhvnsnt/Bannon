# Bannon Generative Images — First Batch

Generated 2026-11-21 (Workstream 3, full-sweep order). All 8 images were visually
checked after generation: spelling is correct, branding is BANNON-only, and no
real wrestlers' likenesses appear. Nothing here is wired into the game — a
follow-up lane does that.

## The images

| # | File | What it is |
|---|------|------------|
| 1 | `awe-logo.png` (1920×1280) | AWE promotion logo — gold starburst over bold gold AWE wordmark, tagline GLOBAL SPECTACLE, on near-black. |
| 2 | `jpcw-logo.png` (1920×1280) | JPCW promotion logo — ice-blue rising sun over bold ice-blue JPCW wordmark, tagline STRONG STYLE, on near-black. |
| 3 | `nwc-logo.png` (2240×1120) | NWC promotion logo — green lightning bolt over bold green NWC wordmark, tagline HOSTILE TAKEOVER, on near-black with a faint glitch texture. |
| 4 | `awe-arena.png` (1920×1280) | AWE arena at showtime — packed gold-lit stadium, pyro, giant AWE titantron, AWE ring apron, GLOBAL SPECTACLE barricade. |
| 5 | `jpcw-arena.png` (2352×1008) | JPCW arena at showtime — cool ice-blue spotlights and haze, JPCW titantron, JPCW apron, STRONG STYLE barricades, disciplined crowd. |
| 6 | `nwc-arena.png` (2352×1008) | NWC arena at showtime — gritty industrial warehouse, green strobes and smoke, glitching NWC titantron, HOSTILE TAKEOVER banner, rowdy crowd. |
| 7 | `bannon-key-art.png` (1920×1280) | Bannon game key art — two fictional wrestlers facing off in the ring under spotlights, one hoisting a gold championship belt, huge metallic BANNON title across the top. |
| 8 | `awe-ppv-poster.png` (1120×2240, portrait) | Pay-per-view poster for AWE's big event **GLOBAL SPECTACLE** — gold stadium, fireworks, two silhouetted wrestlers in the ring. |

## Canon used (found in the workspace, not invented)

Colors, taglines, and marks match the existing Bannon show registry
(`~/workspace/bannon-arenas-shows/` — `BANNON_ARENAS_2K26.html` presets and the
`logos/src/logo_*.svg` vector logos from the show-logos lane, PR #208):

- **AWE** — accent gold `#ffcc33`, tagline **GLOBAL SPECTACLE**, starburst mark,
  stadium flagship, broadcast mood. (No weekly show in the Book 5 set — AWE is
  the WrestleMania-scale flagship, which is why its big event carries the
  GLOBAL SPECTACLE name.)
- **JPCW** — accent ice blue `#33ccff`, tagline **STRONG STYLE**, rising-sun
  mark. Weekly show: Friday Night JPCW.
- **NWC** — accent green `#22ff88`, tagline **HOSTILE TAKEOVER**, lightning-bolt
  mark, "hijacked" mood. Weekly show: Monday Night NWC. Book location is the
  NWC Warehouse / Iron Directorate HQ — hence the warehouse setting in
  `nwc-arena.png`.

Per Mars's firm 2026-11-21 correction: BANNON show branding only — no WWE, WWE
2K, RAW, SmackDown, or any real WWE/2K branding or logos anywhere in these
images.

## Invented details (NOT from the books — flag before treating as canon)

- **Event name "GLOBAL SPECTACLE"** (image 8): no book PPV/event name for AWE was
  found in MEMORY.md or the workspace. The name reuses AWE's canon tagline as
  its flagship event name. Rename freely if Mars has a book event name.
- **Poster date "NOV 23 • LIVE • 8PM ET / 5PM PT"** (image 8): the generator
  added this on its own — it is NOT a real scheduled date. Treat as placeholder
  text; regenerate or crop if a real date is set.
- **No full names for the acronyms** were found anywhere (AWE / JPCW / NWC are
  used as-is in every canon source). None were invented — the images use only
  the acronyms and their canon taglines.
- **Arena looks** (gold stadium / ice-blue strong-style hall / green warehouse)
  follow the canon accents, moods, and the NWC Warehouse book location, but the
  specific staging, lighting, and crowd details are the generator's.

## Known minor inconsistencies (from the visual check)

- `jpcw-arena.png`: the rising sun on the titantron renders **red** (classic
  Japanese rising-sun look) while the JPCW logo uses an ice-blue sun. The
  wordmark and apron are ice blue and correct. Cosmetic only — regenerate if
  strict color matching matters.
- `nwc-logo.png`: the background carries a faint digital-glitch texture rather
  than a perfectly flat black. It fits the hijacked-broadcast vibe; the logo
  itself is clean.
- Logo backgrounds are near-black, not transparent — they are show-logo lockups
  for dark backgrounds, not cut-out PNGs. The existing SVG vector logos in
  `bannon-arenas-shows/logos/src/` remain the transparent source of truth.
