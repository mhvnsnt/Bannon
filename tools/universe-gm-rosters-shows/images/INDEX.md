# Bannon show images — logos, wordmarks, show images (Lane 3)

**Date:** 2026-11-22 · **Status: COMPLETE for this lane's scope — 72/72 images** (3 per entity: 7 weekly shows + 17 canon brands).
**Location:** `~/workspace/bannon-universe-gm-rosters-shows/images/` — `brands/` (51) + `shows/` (21).
**Sources:** palettes/taglines/slogans from `~/workspace/bannon-branded-rings-rebrand.md` §2.1–2.2;
ratios from `~/workspace/bannon-branding-measurements.md` §4. **No WWE/AAA/IMPACT/TNA branding anywhere;
no WWE files touched, deleted or overwritten — these are all new Bannon files, Bannon-first ordering
(BANNON brand first, then the other 16 brands; shows in weekday order).**
**Method:** deterministic PIL vector-style text art (DejaVu Sans Bold), not AI generation — exact pixel
sizes by construction, no rate-limit risk. No AI wrestler faces, no renders — logo/wordmark/banner art
only, text-in-image. Builder: `../build_show_images.py` (re-runnable); QA: `../verify2.py`, contact sheets below.

## Ratios used — and where 2K uses each

| File type | Canvas (px) | Aspect | Where 2K / Bannon uses it |
|---|---|---|---|
| show/brand logo (`*-logo-512x512.png`) | 512×512 | 1:1 | Registry logo slot 200xx (logo-primary); menu tile / Create-An-Image logo; composited at mat centre; turnbuckle pads (Bannon-defined 512×512). Logo PNGs here have transparent corners with a dark disc backing. |
| wordmark (`*-wordmark-2048x512.png`) | 2048×512 | 4:1 | Bannon-defined horizontal lockup strip, apron family — the apron canvas is 1024×256 (4:1, ruled §3 C1); the wordmark is the 2×-scale lockup for apron/header/announce-table strips. |
| show image (`*-show-image-1024x512.png`) | 1024×512 | 2:1 | Titantron / mini-tron / stage wall / stage panel canvas (`CANVAS_SIZES` titantron 1024×512) and arena banner (Bannon-defined 1024×512). |

**Correction to the task brief's example:** the wordmark (2048×512, 4:1) is *not* the titantron size —
the titantron canvas is 1024×512 (2:1) per the measurements file §3 C2. The wordmark is the 4:1
lockup; the show image is the titantron/banner art. Other measured ratios NOT used in this lane (they
belong to other surfaces, covered by the 20-surface packs in `~/workspace/bannon-branding/`): apron
1024×256 (4:1), mat 1024×1024 (1:1), barricade 1024×768 (4:3), posters 1024×1536 (2:3), crowd signs
1024×1280 (4:5), ribbon 1024×128 (8:1).

## The 7 weekly shows (21 images)

| Show | Day | Brand | Arena | Colours | Slogan |
|---|---|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | NWC_2K | #7a3ad0 / #22ff88 | "They fight for honor. We fight for equity." |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | STICKUP_2K | #ff2222 / #1e1e1e | "Blood for the Martyr." |
| FRIDAY NIGHT JPCW | Friday | JPCW | JPCW_2K | #2c3e78 / #33ccff | "We are the bone-breakers. We are the architects of pain." |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | SHINOBI_2K | #39ff14 / #0a0a0a | "I am the meta. I am the frame rate." |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | BANNON_2K | #ffcf33 / #111111 | "You can't delete the root directory." |
| MONDAY NIGHT IRON | Monday | IRONDOJO | IRONDOJO_2K | #8895a5 / #34495e | "We don't fight for ratings. We fight for rations." |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | HOLLYWOOD_2K | #d4af37 / #111111 | "Tonight we don't wrestle. We perform." |

### Show files

| Show | Logo 512×512 | Wordmark 2048×512 | Show image 1024×512 |
|---|---|---|---|
| MONDAY NIGHT NWC | `shows/monday-night-nwc-logo-512x512.png` | `shows/monday-night-nwc-wordmark-2048x512.png` | `shows/monday-night-nwc-show-image-1024x512.png` |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | `shows/wednesday-night-slaughterhouse-logo-512x512.png` | `shows/wednesday-night-slaughterhouse-wordmark-2048x512.png` | `shows/wednesday-night-slaughterhouse-show-image-1024x512.png` |
| FRIDAY NIGHT JPCW | `shows/friday-night-jpcw-logo-512x512.png` | `shows/friday-night-jpcw-wordmark-2048x512.png` | `shows/friday-night-jpcw-show-image-1024x512.png` |
| SATURDAY NIGHT LEVEL 99 | `shows/saturday-night-level-99-logo-512x512.png` | `shows/saturday-night-level-99-wordmark-2048x512.png` | `shows/saturday-night-level-99-show-image-1024x512.png` |
| SUNDAY NIGHT CORE UNLOCKED | `shows/sunday-night-core-unlocked-logo-512x512.png` | `shows/sunday-night-core-unlocked-wordmark-2048x512.png` | `shows/sunday-night-core-unlocked-show-image-1024x512.png` |
| MONDAY NIGHT IRON | `shows/monday-night-iron-logo-512x512.png` | `shows/monday-night-iron-wordmark-2048x512.png` | `shows/monday-night-iron-show-image-1024x512.png` |
| WEDNESDAY NIGHT VOGUE | `shows/wednesday-night-vogue-logo-512x512.png` | `shows/wednesday-night-vogue-wordmark-2048x512.png` | `shows/wednesday-night-vogue-show-image-1024x512.png` |

Show logos carry the day-night line on top, the brand code centre, and the brand tagline at the base;
wordmarks and show images carry the full show name + the book slogan verbatim.

## The 17 canon brands (51 images)

| Brand | Full name | Tagline | Accent | Weekly show |
|---|---|---|---|---|
| BANNON | BANNON | THE ARCHITECT | #ff7a1a | — |
| BUC | BANNON Underground Championship | UNDERGROUND | #ffcf33 | SUNDAY NIGHT CORE UNLOCKED |
| AWE | Apex Wrestling Entertainment | GLOBAL SPECTACLE | #ffcc33 | TBD — no weekly show name in canon |
| JPCW | Japan Proresu Championship Wrestling | STRONG STYLE | #33ccff | FRIDAY NIGHT JPCW |
| NWC | NWC | HOSTILE TAKEOVER | #22ff88 | MONDAY NIGHT NWC |
| LUCHA | Lucha Eternal | LUCHA ETERNAL | #e67e22 / #ffd24a | TBD — no weekly show name in canon |
| RISING | Rising Sun Circuit | KING'S ROAD | #ff3b3b | TBD — no weekly show name in canon |
| MAPLE | Maple Chain | THE DUNGEON | #16a085 | TBD — no weekly show name in canon |
| IRONDOJO | Iron Dojo | SHOOT-STYLE | #8895a5 | MONDAY NIGHT IRON |
| SANDLOT | Sandlot | BACKYARD WARFARE | #b8862f | TBD — no weekly show name in canon |
| OCTAGON | Octagon League | NO ESCAPE | #11cfff | TBD — no weekly show name in canon |
| LEGACY | Legacy Territories | TERRITORY DAYS | #b8912f | TBD — no weekly show name in canon |
| NETFED | NetFed | GONE VIRAL | #2980f0 | TBD — no weekly show name in canon |
| PROVING | The Proving Ground | PROVE IT | #7f8c8d | TBD — no weekly show name in canon |
| STICKUP | Stick-Up Cult | THE CONGREGATION | #ff2222 | WEDNESDAY NIGHT SLAUGHTERHOUSE |
| HOLLYWOOD | Hollywood | BOX OFFICE | #d4af37 | WEDNESDAY NIGHT VOGUE |
| SHINOBI | Shinobi 99 | LEVEL 99 | #39ff14 | SATURDAY NIGHT LEVEL 99 |

### Brand files

| Brand | Logo 512×512 | Wordmark 2048×512 | Show image 1024×512 |
|---|---|---|---|
| BANNON | `brands/bannon-logo-512x512.png` | `brands/bannon-wordmark-2048x512.png` | `brands/bannon-show-image-1024x512.png` |
| BUC | `brands/buc-logo-512x512.png` | `brands/buc-wordmark-2048x512.png` | `brands/buc-show-image-1024x512.png` |
| AWE | `brands/awe-logo-512x512.png` | `brands/awe-wordmark-2048x512.png` | `brands/awe-show-image-1024x512.png` |
| JPCW | `brands/jpcw-logo-512x512.png` | `brands/jpcw-wordmark-2048x512.png` | `brands/jpcw-show-image-1024x512.png` |
| NWC | `brands/nwc-logo-512x512.png` | `brands/nwc-wordmark-2048x512.png` | `brands/nwc-show-image-1024x512.png` |
| LUCHA | `brands/lucha-logo-512x512.png` | `brands/lucha-wordmark-2048x512.png` | `brands/lucha-show-image-1024x512.png` |
| RISING | `brands/rising-logo-512x512.png` | `brands/rising-wordmark-2048x512.png` | `brands/rising-show-image-1024x512.png` |
| MAPLE | `brands/maple-logo-512x512.png` | `brands/maple-wordmark-2048x512.png` | `brands/maple-show-image-1024x512.png` |
| IRONDOJO | `brands/irondojo-logo-512x512.png` | `brands/irondojo-wordmark-2048x512.png` | `brands/irondojo-show-image-1024x512.png` |
| SANDLOT | `brands/sandlot-logo-512x512.png` | `brands/sandlot-wordmark-2048x512.png` | `brands/sandlot-show-image-1024x512.png` |
| OCTAGON | `brands/octagon-logo-512x512.png` | `brands/octagon-wordmark-2048x512.png` | `brands/octagon-show-image-1024x512.png` |
| LEGACY | `brands/legacy-logo-512x512.png` | `brands/legacy-wordmark-2048x512.png` | `brands/legacy-show-image-1024x512.png` |
| NETFED | `brands/netfed-logo-512x512.png` | `brands/netfed-wordmark-2048x512.png` | `brands/netfed-show-image-1024x512.png` |
| PROVING | `brands/proving-logo-512x512.png` | `brands/proving-wordmark-2048x512.png` | `brands/proving-show-image-1024x512.png` |
| STICKUP | `brands/stickup-logo-512x512.png` | `brands/stickup-wordmark-2048x512.png` | `brands/stickup-show-image-1024x512.png` |
| HOLLYWOOD | `brands/hollywood-logo-512x512.png` | `brands/hollywood-wordmark-2048x512.png` | `brands/hollywood-show-image-1024x512.png` |
| SHINOBI | `brands/shinobi-logo-512x512.png` | `brands/shinobi-wordmark-2048x512.png` | `brands/shinobi-show-image-1024x512.png` |

Brand wordmarks use the full brand name; show images are headed "BANNON CANON BRAND".
LUCHA carries both canon colours (#e67e22 primary, #ffd24a secondary ring/stripe).

## Verification (2026-11-22)

- PIL check on all 72 files (`../verify2.py`): **72/72 PASS** — exact target size, correct mode
  (logos RGBA transparent corners, wordmarks/show images RGB), non-blank (opaque fraction 0.88 logos /
  1.00 others; luminance std 54–84), canon accent present in every file (≥5.6% of pixels within
  tolerance of the canon accent), saturated-colour pixels present in every file.
- Eye check on contact sheets (all 24 logos, all 24 wordmarks, all 24 show images read and inspected):
  all names/taglines/slogans legible, including the longest — WEDNESDAY NIGHT SLAUGHTERHOUSE,
  FRIDAY NIGHT JPCW's full slogan, SATURDAY NIGHT LEVEL 99. Two defects found and fixed in the
  rebuild: (1) long monograms (HOLLYWOOD, IRON DOJO) sat high with an empty middle — main block is
  now vertically centred; (2) the dark-navy JPCW show accent (#2c3e78) was illegible as small text —
  small accent text is now lightened toward white (same hue) when the accent luminance is < 70;
  bars/rings keep the exact canon hex.
- Grey canon brands (IRONDOJO #8895a5, PROVING #7f8c8d, MONDAY NIGHT IRON): the background gradient
  and logo inner ring use a saturation-boosted tint of the *same hue* so the art does not read as flat
  grey; all bars, rings, frames and text accents stay the exact canon hex. No grey/untextured renders —
  every image is dark gradient + white bold type + canon accent.
- QA contact sheets (not deliverables, kept for the record): `contact-sheet-logos.png`,
  `contact-sheet-wordmarks.png`, `contact-sheet-show-images.png`.

## Still missing / TBD — not invented here

- **10 brands with no weekly show name — show-name TBD:** AWE, LUCHA, RISING, MAPLE, SANDLOT,
  OCTAGON, LEGACY, NETFED, PROVING, BANNON. For these, only the brand logo/wordmark/show image
  exists (brand art, no weekly show). Do not invent a weekly name — the owner / books decide.
  (NETFED / PROVING / SANDLOT weekly names were already flagged GAP in `bannon-gap5-rebrands.md`.)
- **The 6 canon companies:** names + palettes still pending from the owner (per
  `bannon-branded-rings-rebrand.md` §2.5) — no show/brand art made for them.
- **Other surfaces for these shows/brands** (apron 1024×256, mat 1024×1024, floor/wall, barricade,
  posters, crowd signs, turnbuckle pads, announce table) are NOT in this lane — they live in the
  20-surface packs under `~/workspace/bannon-branding/` (137/340 files on disk there; NETFED /
  PROVING / SANDLOT 20/20, STICKUP 1/20, the rest 4–8/20). Nothing in this lane duplicates or
  overwrites that work.
- **Registry slot IDs** (200xx logo / 201xx apron / 202xx titantron) are not assigned to these new
  files — the files live in this lane's directory, not in `assets/images/shows/`. Wiring them into
  `bannon_show_images.json` / `arena_reskin.ts` is follow-up work, not done here.
- No faction-specific show art (factions map to their promotion's brand; see rebrand file §2.4).