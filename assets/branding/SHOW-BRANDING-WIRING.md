# Show Branding Wiring — full-sweep images (2026-11-21 batch)

Assets landed in `assets/branding/` (the established hero-art home, documented
in `docs/BANNON_BRANDING.md`, consumed by the branding brick
`tools/branding/BANNON_BRANDING.html`). Game-code wiring is Bannon-side;
this doc is the spec for where each asset goes.

## The assets

| File | Size | What it is |
|---|---|---|
| `awe-logo.png` | 1920×1280 | AWE promotion logo lockup — gold starburst, gold AWE wordmark, tagline GLOBAL SPECTACLE, near-black |
| `jpcw-logo.png` | 1920×1280 | JPCW promotion logo lockup — ice-blue rising sun, JPCW wordmark, tagline STRONG STYLE, near-black |
| `nwc-logo.png` | 2240×1120 | NWC promotion logo lockup — green lightning bolt, NWC wordmark, tagline HOSTILE TAKEOVER, near-black w/ faint glitch texture |
| `awe-arena.png` | 1920×1280 | AWE arena at showtime — packed gold-lit stadium, pyro, giant AWE titantron, AWE apron, GLOBAL SPECTACLE barricade |
| `jpcw-arena.png` | 2352×1008 | JPCW arena at showtime — ice-blue spotlights and haze, JPCW titantron/apron, STRONG STYLE barricades |
| `nwc-arena.png` | 2352×1008 | NWC arena at showtime — gritty industrial warehouse, green strobes and smoke, glitching NWC titantron, HOSTILE TAKEOVER banner |
| `bannon-key-art.png` | 1920×1280 | Bannon game key art — two fictional wrestlers facing off, one hoisting a gold belt, huge metallic BANNON title across the top |
| `awe-ppv-poster.png` | 1120×2240 (portrait) | PPV poster for AWE's flagship event GLOBAL SPECTACLE — gold stadium, fireworks, two silhouetted wrestlers in the ring |

Full provenance, canon notes, and the visual-check log: `README.md` in this
same directory (landed with the images).

## Where each asset goes in the game

| Asset | Game surface |
|---|---|
| `awe-logo.png`, `jpcw-logo.png`, `nwc-logo.png` | **Show select** — the show card / show-picker logo for each promotion's show (AWE flagship, FRIDAY NIGHT JPCW, MONDAY NIGHT NWC). Also usable as a full-frame **titantron still** (see the text note below). |
| `awe-arena.png`, `jpcw-arena.png`, `nwc-arena.png` | **Arena select** — the backdrop/card image for each promotion's arena. Also usable as the **show hub** background for that promotion's show. |
| `bannon-key-art.png` | **Title screen / main menu** — the game's key art. Sits alongside the existing `keyart_bannon_arena.png` / `keyart_bannon_champion.png`; this one carries the BANNON title baked in. |
| `awe-ppv-poster.png` | **Show hub** — the PPV/event poster for AWE's flagship event. Portrait format; do not crop to landscape. |

## How these differ from the existing hero art — read before wiring

The 12 existing files in this directory (`emblem_*`, `show_bannon_*`,
`keyart_bannon_*`) are **text-free by design**: the branding brick's canvas
generators draw every word (show name, BANNON, slogan) on top of the art, so
no generated text can garble. These 8 new images are the opposite — the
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
- **NWC** — accent green `#22ff88`, tagline HOSTILE TAKEOVER, lightning-bolt
  mark, "hijacked" mood. Weekly show: Monday Night NWC. Book location: the
  NWC Warehouse / Iron Directorate HQ (hence the warehouse arena).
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
- **Logo backgrounds are near-black, not transparent** — these are show-logo
  lockups for dark backgrounds, not cut-out PNGs. The existing SVG vector
  logos (`bannon-arenas-shows/logos/src/`, show-logos lane, PR #208) remain
  the transparent source of truth.
