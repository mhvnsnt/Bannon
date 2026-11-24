# Brand-Art Kit — Bannon Arena Rebrand

**For the Bannon ring re-brand lane** (`~/workspace/bannon-ring-rebrand/`) and any
lane that needs Mars's brand art on arena/ring surfaces. This kit is the
**single source of generated ad art** — the ring lane generates nothing itself;
anything it can't cover from the repos comes from here.

**Workdir:** `~/workspace/bannon-2k26-arena-rebrand/`
**Kit root:** `~/workspace/bannon-2k26-arena-rebrand/brand-kit/`

## What goes where

| Directory | Contents | Source |
|---|---|---|
| `pulled/logos/` | Bannon key art, AWE / JPCW / NWC logos | Repos (see below) |
| `pulled/arenas/` | Approved arena images | Repos / NWC program |
| `pulled/games/` | Concrete Dragon gameplay screenshot | `concretedragon-itch/` |
| `generated/ads-1024x256/` | 9 brand ads, 4:1 billboard size | Built by this lane |
| `generated/ads-512x128/` | Same 9 ads, half size | Built by this lane |

## The 9 ads (both sizes, `ad_<brand>.png`)

| Ad | Brand | Art source |
|---|---|---|
| `ad_bannon` | BANNON (this game) | Pulled: `bannon-key-art.png` top band (steel letters + belt) |
| `ad_nwc` | NWC | Pulled: `nwc-logo-bw.png` — the APPROVED B&W logo + HOSTILE TAKEOVER tagline |
| `ad_awe` | AWE | Pulled: `awe-logo.png` starburst + wordmark + GLOBAL SPECTACLE |
| `ad_jpcw` | JPCW | Pulled: `jpcw-logo.png` rising sun + wordmark + STRONG STYLE |
| `ad_mpersona` | MPersona | Generated: no repo art exists. Dark void + colorful orb + "THE AI THAT LEARNS YOU" |
| `ad_western_heart` | Western Heart | Generated: no repo art exists. Desert sunset + mesas + "A WESTERN SAGA" |
| `ad_concrete_dragon` | Concrete Dragon | Pulled screenshot + wordmark: Street Brawl gameplay, "CONCRETE DRAGON" header |
| `ad_off_the_top_rope` | Off the Top Rope books | Pulled: `bannon-key-art.png` wrestlers band + "THE BOOKS · BOOK 5: LEVEL 99" |
| `ad_shinobi99` | Shinobi 99 / Level 99 | Generated: no repo art exists. Neon green "SHINOBI 99" + "LEVEL 99" + grid floor |

Notes:
- The 1024×256 `ad_jpcw` is a 2× upscale of the 512 original (the JPCW
  source logo is 1920×1280, so a native 1024 rebuild is possible — ask the
  arcade side if the upscale shows soft on a big board).
- The 512×128 `ad_bannon` / `ad_nwc` / `ad_awe` are downscales of the 1024
  originals. `ad_mpersona` 1024 is a native rebuild, not an upscale.
- All 9 ads are 4:1, matching the 2K26 billboard texture slots
  (1024×256 and 512×128).

## Pulled art (repos first — pre-made parts)

`pulled/logos/`:
- `bannon-key-art.png` — Bannon key art (1920×1280). Source of the BANNON ad
  and the books ad.
- `awe-logo.png` — AWE gold starburst logo (1920×1280).
- `jpcw-logo.png` — JPCW cyan rising-sun logo (1920×1280).
- `nwc-logo-bw.png` — **NWC main logo, APPROVED** (1600×1600). White spray
  "NWC" + "HOSTILE TAKEOVER". Use this one.
- `nwc-logo.png` — NWC green logo, the ALTERNATE (2240×1120). Only if a
  green colorway is explicitly wanted.

`pulled/arenas/`:
- `nwc-arena-boombox.png` — **NWC arena design, LOCKED** (Mars: "that's
  perfect"). Boombox made of lights at the top of the ramp, NWC everywhere
  else, varied apron designs. Build the arena/show from this image.
- `nwc-arena-souled-out.png` — Souled Out '97-style arena (superseded by
  the boombox version, kept for reference).
- `nwc-arena-bw.png`, `awe-arena.png`, `jpcw-arena.png` — show arena art.

`pulled/games/`:
- `concrete-dragon-street-brawl.png` — Concrete Dragon gameplay screenshot
  (Street Brawl mode). Source of the Concrete Dragon ad background.

## Show identities (from `bannon-arenas-shows/logos/src/shows.json`)

BANNON orange #ff7a1a "THE ARCHITECT" triangle · AWE gold #ffcc33 "GLOBAL
SPECTACLE" starburst · JPCW cyan #33ccff "STRONG STYLE" rising sun · NWC
**B&W** (shows.json still lists the old green #22ff88 — ignore it, B&W is
approved) "HOSTILE TAKEOVER" · BUC gold #ffcf33 "UNDERGROUND" · SHINOBI
neon green #39ff14 "LEVEL 99" · LUCHA "Lucha Eternal" · RISING "KING'S
ROAD" · MAPLE "THE DUNGEON" · IRONDOJO "SHOOT-STYLE" · SANDLOT "BACKYARD
WARFARE" · OCTAGON "NO ESCAPE" · LEGACY "TERRITORY DAYS" · NETFED "GONE
VIRAL" · PROVING "PROVE IT" · STICKUP "THE CONGREGATION" · HOLLYWOOD
"BOX OFFICE".

## Building more

Ad builders live in `~/workspace/bannon-2k26-arena-rebrand/tools/`:
`build_ads.py` (the 5 arena ads), `fix_ads.py` (AWE/JPCW/NWC recomposites),
`build_kit.py` (kit assembly + the 4 generated ads + MPersona 1024).
The sign builder is `build_sign.py` / `fix_sign.py` / `fix_sign2.py`
(+ a patch step — see HANDOFF.md). Fonts: Liberation Sans Bold /
DejaVu Sans Bold (system). The arcade rebrand lane is the SOLE generator
of new ad art — if the ring lane needs an ad for a show not in this kit,
flag it to the arcade side instead of generating a competing version.
