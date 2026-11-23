# Show Branding Wiring — full-sweep images (2026-11-21 batch)

**2026-11-23 update:** Mars approved a black-and-white NWC identity
(`nwc-logo-bw.png`, `nwc-arena-bw.png`) as NWC's DEFAULT look. The green
NWC files stay in this directory as the saved alternate colorway — see the
NWC note in the Canon section.

**2026-11-23 update 2 (same day, ~09:38):** Mars approved the revised
arena image `nwc-arena-boombox.png` ("that's perfect") as the NWC DEFAULT
arena — a giant boombox made of lights at the top of the stage with NWC in
lights, and a varied-motif apron (no NWC text on the apron). It replaces
`nwc-arena-bw.png` as the default; the B&W arena stays as the earlier pass.
Full design spec: `docs/nwc-arena-spec.md` (nWo Souled Out study).

Assets landed in `assets/branding/` (the established hero-art home, documented
in `docs/BANNON_BRANDING.md`, consumed by the branding brick
`tools/branding/BANNON_BRANDING.html`). Game-code wiring is Bannon-side;
this doc is the spec for where each asset goes.

## The assets

| File | Size | What it is |
|---|---|---|
| `awe-logo.png` | 1920×1280 | AWE promotion logo lockup — gold starburst, gold AWE wordmark, tagline GLOBAL SPECTACLE, near-black |
| `jpcw-logo.png` | 1920×1280 | JPCW promotion logo lockup — ice-blue rising sun, JPCW wordmark, tagline STRONG STYLE, near-black |
| `nwc-logo.png` | 2240×1120 | NWC promotion logo lockup — green lightning bolt, NWC wordmark, tagline HOSTILE TAKEOVER, near-black w/ faint glitch texture. **Saved ALTERNATE colorway** (see NWC note below) |
| `nwc-logo-bw.png` | 1600×1600 | **NWC DEFAULT logo lockup** — black-and-white spray-paint NWC wordmark with paint drips, tagline HOSTILE TAKEOVER, graffiti concrete wall. Mars-approved default/main NWC logo (2026-11-23) |
| `awe-arena.png` | 1920×1280 | AWE arena at showtime — packed gold-lit stadium, pyro, giant AWE titantron, AWE apron, GLOBAL SPECTACLE barricade |
| `jpcw-arena.png` | 2352×1008 | JPCW arena at showtime — ice-blue spotlights and haze, JPCW titantron/apron, STRONG STYLE barricades |
| `nwc-arena.png` | 2352×1008 | NWC arena at showtime — gritty industrial warehouse, green strobes and smoke, glitching NWC titantron, HOSTILE TAKEOVER banner. **Saved ALTERNATE colorway** (see NWC note below) |
| `nwc-arena-bw.png` | 1920×1280 | NWC arena at showtime — black-and-white urban warehouse arena, graffiti walls, city skyline through haze, spotlights and smoke, NWC titantron. **Earlier pass, kept** — superseded as the default by `nwc-arena-boombox.png` (see below). Mars-approved 2026-11-23 |
| `nwc-arena-boombox.png` | 1920×1280 | **NWC DEFAULT arena** at showtime — the approved arena design: black-and-white urban arena, lighted grand staircase, TV wall of NWC screens, titantron NWC + HOSTILE TAKEOVER, spray-paint NWC on the mat, and a **giant boombox made of lights at the top of the stage with NWC in lights**; the apron carries varied black-and-white street motifs (lightning bolt, city skyline, boombox, stars, tags) with no NWC text. Mars-approved default ("that's perfect", 2026-11-23 ~09:38) |
| `bannon-key-art.png` | 1920×1280 | Bannon game key art — two fictional wrestlers facing off, one hoisting a gold belt, huge metallic BANNON title across the top |
| `awe-ppv-poster.png` | 1120×2240 (portrait) | PPV poster for AWE's flagship event GLOBAL SPECTACLE — gold stadium, fireworks, two silhouetted wrestlers in the ring |

Full provenance, canon notes, and the visual-check log: `README.md` in this
same directory (landed with the images).

## Where each asset goes in the game

| Asset | Game surface |
|---|---|
| `awe-logo.png`, `jpcw-logo.png`, `nwc-logo-bw.png` | **Show select** — the show card / show-picker logo for each promotion's show (AWE flagship, FRIDAY NIGHT JPCW, MONDAY NIGHT NWC). NWC's default is the black-and-white logo; `nwc-logo.png` (green) is the saved alternate colorway. Also usable as a full-frame **titantron still** (see the text note below). |
| `awe-arena.png`, `jpcw-arena.png`, `nwc-arena-boombox.png` | **Arena select** — the backdrop/card image for each promotion's arena. NWC's default is the boombox arena (`nwc-arena-boombox.png`); `nwc-arena-bw.png` is the earlier pass and `nwc-arena.png` (green) is the saved alternate colorway. Also usable as the **show hub** background for that promotion's show. |
| `bannon-key-art.png` | **Title screen / main menu** — the game's key art. Sits alongside the existing `keyart_bannon_arena.png` / `keyart_bannon_champion.png`; this one carries the BANNON title baked in. |
| `awe-ppv-poster.png` | **Show hub** — the PPV/event poster for AWE's flagship event. Portrait format; do not crop to landscape. |

## How these differ from the existing hero art — read before wiring

The 12 existing files in this directory (`emblem_*`, `show_bannon_*`,
`keyart_bannon_*`) are **text-free by design**: the branding brick's canvas
generators draw every word (show name, BANNON, slogan) on top of the art, so
no generated text can garble. These 11 images are the opposite — the
**wordmarks and taglines are baked into the pixels**. That decides where
they can and cannot go:

- **DO use them where the art shows as-is** (no canvas text drawn over it):
  show-select cards, arena-select backdrops, title/menu, show-hub poster.
- **DO NOT drop them into the canvas-drawn surfaces** (fabric apron, LED
  apron, titantron via `drawHeroScreen`, barricade strip, announce table):
  the brick would draw the show name over the baked-in wordmark and the two
  texts would collide. The existing text-free `emblem_*` / `show_bannon_*`
  art stays the source for those surfaces.
- **Titantron stills are the exception**: if a titantron mode ever shows a
  full-frame still with no canvas text over it, the `*-logo.png` lockups are
  the right art for that mode.

## Canon (from the show registry — not invented)

- **AWE** — accent gold `#ffcc33`, tagline GLOBAL SPECTACLE, starburst mark.
  No weekly show in the Book 5 set; AWE is the WrestleMania-scale flagship.
- **JPCW** — accent ice blue `#33ccff`, tagline STRONG STYLE, rising-sun
  mark. Weekly show: Friday Night JPCW.
- **NWC** — DEFAULT look is **black and white, nWo-style** (Mars 2026-11-23):
  street-rap graffiti energy, urban, Mad Max feel but NOT apocalyptic.
  Tagline HOSTILE TAKEOVER. Weekly show: Monday Night NWC. Book location:
  the NWC Warehouse / Iron Directorate HQ (hence the warehouse arena).
  The green accent `#22ff88` + lightning-bolt mark is the SAVED ALTERNATE
  colorway (`nwc-logo.png`, `nwc-arena.png`) — keep it, do not delete it.
  **Color-theme clarification (Mars 2026-11-23 ~09:38): black-and-white is
  NWC's MAIN COLOR THEME — not black-and-white-only lighting and NOT a
  black-and-white screen overlay/filter.** The game renders in full color;
  NWC's show design is black-and-white as its identity. Default arena
  design: `nwc-arena-boombox.png`, full spec in `docs/nwc-arena-spec.md`.
- BANNON show branding only — no WWE / WWE 2K / RAW / SmackDown or any real
  WWE/2K branding anywhere in these images (Mars's firm 2026-11-21 rule).

## Flags before treating anything as canon

- **"GLOBAL SPECTACLE" as an event name** (poster): no book PPV/event name for
  AWE was found; the name reuses AWE's canon tagline. Rename freely if Mars
  has a book event name.
- **Poster date "NOV 23 • LIVE • 8PM ET / 5PM PT"**: the generator added it
  on its own — NOT a real scheduled date. Placeholder; regenerate or crop if
  a real date is set.
- **No full names for the acronyms** were found anywhere (AWE / JPCW / NWC
  are used as-is in every canon source). None were invented.
- **`jpcw-arena.png`**: the rising sun on the titantron renders **red**
  (classic Japanese rising-sun look) while the JPCW logo uses an ice-blue
  sun. Wordmark and apron are ice blue and correct. Cosmetic only.
- **`nwc-arena-bw.png`**: the titantron reads "LIVE • STREET SHOWDOWN •
  TONIGHT" — "STREET SHOWDOWN" is generator-invented, not a real event
  name. The turnbuckle pads also carry small "W" marks (the generator
  pulled WWE visual language) — that clashes with the no-WWE-branding
  rule; regenerate or crop if it shows. Both flagged to Mars when the art
  was approved (2026-11-23). Both issues are FIXED in the default
  `nwc-arena-boombox.png` (no event line on the titantron; plain black
  turnbuckle pads).
- **Logo backgrounds are near-black, not transparent** — these are show-logo
  lockups for dark backgrounds, not cut-out PNGs. The existing SVG vector
  logos (`bannon-arenas-shows/logos/src/`, show-logos lane, PR #208) remain
  the transparent source of truth.
