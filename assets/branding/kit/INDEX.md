# Brand-Art Kit — Bannon Arena Rebrand

**For the Bannon ring re-brand lane** (`~/workspace/bannon-ring-rebrand/`) and any
lane that needs Mars's brand art on arena/ring surfaces. This kit is the
**single source of generated ad art** — the ring lane generates nothing itself;
anything it can't cover from the repos comes from here.

**Workdir:** `~/workspace/bannon-2k26-arena-rebrand/`
**Kit root:** `~/workspace/bannon-2k26-arena-rebrand/brand-kit/`

**ROUND 2 (2026-11-24):** Mars ordered 7 more brands advertised — Dream Girl,
Cape Jones, God Molecule, TRIPPEDD, Wizard Gang, Western Heart, mochiichao.
The kit grew from 9 ads to **15 ads** + **7 square sign plates**
(`generated/signs-1024x1024/`), plus pulled show/game art. Round-2 builder:
`~/workspace/bannon-2k26-arena-rebrand/tools/build_ads2.py` (lane workdir
`~/workspace/bannon-brand-ads-2/`). All round-2 pieces are PIL composites
following this kit's patterns — no image-model generations, so text stays
accurate. Every round-2 piece was eye-checked (text, spelling, logos).

## What goes where

| Directory | Contents | Source |
|---|---|---|
| `pulled/logos/` | Bannon key art, AWE / JPCW / NWC logos, Dream Girl logos, mochiichao leaf | Repos (see below) |
| `pulled/arenas/` | Approved arena images | Repos / NWC program |
| `pulled/shows/` | Dream Girl + Cape Jones show art | Repos (see below) |
| `pulled/games/` | Concrete Dragon screenshot, Western Heart title screen, mochiichao title work | Repos |
| `generated/ads-1024x256/` | 15 brand ads, 4:1 billboard size | Built by the arcade lanes |
| `generated/ads-512x128/` | Same 15 ads, half size | Built by the arcade lanes |
| `generated/signs-1024x1024/` | 7 brand sign plates, square | Built by the round-2 lane |

## The 15 ads (both sizes, `ad_<brand>.png`)

| Ad | Brand | Art source |
|---|---|---|
| `ad_bannon` | BANNON (this game) | Pulled: `bannon-key-art.png` top band (steel letters + belt) |
| `ad_nwc` | NWC | Pulled: `nwc-logo-bw.png` — the APPROVED B&W logo + HOSTILE TAKEOVER tagline |
| `ad_awe` | AWE | Pulled: `awe-logo.png` starburst + wordmark + GLOBAL SPECTACLE |
| `ad_jpcw` | JPCW | Pulled: `jpcw-logo.png` rising sun + wordmark + STRONG STYLE |
| `ad_mpersona` | MPersona | Generated: no repo art exists. Dark void + colorful orb + "THE AI THAT LEARNS YOU" |
| `ad_western_heart` | Western Heart | Generated: desert sunset + mesas + "A WESTERN SAGA". **CORRECTION (round 2): real WH title art DOES exist in the western-heart repo** (`docs/qa/ui-title/title_after.jpg`, Pantera + red sun) — it is now pulled into `pulled/games/western-heart-title-screen.jpg` and the round-2 **sign** uses it. The generated ad is kept as-is; swap it for the real art only if Mars asks. |
| `ad_concrete_dragon` | Concrete Dragon | Pulled screenshot + wordmark: Street Brawl gameplay, "CONCRETE DRAGON" header |
| `ad_off_the_top_rope` | Off the Top Rope books | Pulled: `bannon-key-art.png` wrestlers band + "THE BOOKS · BOOK 5: LEVEL 99" |
| `ad_shinobi99` | Shinobi 99 / Level 99 | Generated: no repo art exists. Neon green "SHINOBI 99" + "LEVEL 99" + grid floor |
| `ad_dreamgirl` | Dream Girl | **Pulled:** `dreamgirl-masthead.png` (bunny mark + "DREAM GÏRL" + ドリームガール) on a pink sunburst + hot-pink frame. Pink is the brand color. |
| `ad_cape_jones` | Cape Jones | **Pulled:** hero figure cut out of `capejones-chest-logo-contact.png` (white suit, purple cowl, cyan chest emblem + sonar rings) + "CAPE JONES" cream wordmark + "THE ANIMATED SERIES" on the title card's purple. |
| `ad_god_molecule` | God Molecule | Generated: no clean repo art exists (the repo's face renders carry QC annotation lines; the proxy render is blank). Glowing cyan molecule + "GOD MOLECULE" + "BY TRIPPEDD PRODUCTION STUDIOS". |
| `ad_trippedd` | TRIPPEDD | Generated: no logo in either TRIPPEDD repo. Psychedelic rainbow swirl + "TRIPPEDD" (two D's) + "PRODUCTION STUDIOS". |
| `ad_wizard_gang` | Wizard Gang | Generated: no faction art exists (wizard-gang-voice-pipe is a TTS pipeline, no art; TRIPPEDD's WIZARD_GANG_EP01 is a DIFFERENT show — do not use its art). Wizard hat + "WIZARD GANG" + all 6 members: HOLLOW · STATIC · CYPHER · ECHO · SOMBRA NEGRA · ONYX. |
| `ad_mochiichao` | mochiichao | **Mixed:** pulled leaf mark (`mochiichao-leaf-32.png`) + pulled Yogiferno creature (title-creature work) + generated "MOCHiiCHAO" lockup (the game's own title styling) + "DIAMOND & CRYSTAL VERSIONS". No logo lockup exists in the repos — the game's title screen is a placeholder that says original art is needed. |

Notes:
- The 1024×256 `ad_jpcw` is a 2× upscale of the 512 original (the JPCW
  source logo is 1920×1280, so a native 1024 rebuild is possible — ask the
  arcade side if the upscale shows soft on a big board).
- The 512×128 `ad_bannon` / `ad_nwc` / `ad_awe` are downscales of the 1024
  originals. `ad_mpersona` 1024 is a native rebuild, not an upscale.
- All 15 ads are 4:1, matching the 2K26 billboard texture slots
  (1024×256 and 512×128).
- Round-2 512s are LANCZOS downscales of the 1024 originals (spot-checked:
  dreamgirl + wizard_gang read clean at half size).

## The 7 sign plates (`generated/signs-1024x1024/sign_<brand>.png`)

Square 1024×1024 plates for sign / marquee / titantron surfaces — the
"different types of things" Mars asked for alongside the boards. One per
round-2 brand (Western Heart gets a sign only — its ad already exists).

| Sign | Brand | Art source |
|---|---|---|
| `sign_dreamgirl` | Dream Girl | **Pulled:** `dreamgirl-logo-pink.png` — the full pink lockup (bunny ring + "DREAM GÏRL" + ドリームガール) on pink + hot-pink frame. |
| `sign_cape_jones` | Cape Jones | **Pulled** hero figure, big + "CAPE JONES" + "THE ANIMATED SERIES" on purple. |
| `sign_god_molecule` | God Molecule | Generated: gold triangle + ∞ mark (the MARS forehead symbol) + "GOD MOLECULE" + big glowing molecule + "BY TRIPPEDD PRODUCTION STUDIOS". |
| `sign_trippedd` | TRIPPEDD | Generated: big rainbow swirl + "TRIPPEDD" + "PRODUCTION STUDIOS". |
| `sign_wizard_gang` | Wizard Gang | Generated: big wizard hat + "WIZARD GANG" + all 6 member names on two lines. |
| `sign_mochiichao` | mochiichao | **Mixed:** big pixel leaf mark + "MOCHiiCHAO" + Yogiferno creature + "DIAMOND & CRYSTAL VERSIONS". |
| `sign_western_heart` | Western Heart | **Pulled real title art:** Pantera + red sun disc + パンテーラ • 黒豹 strip from `western-heart-title-screen.jpg` + "WESTERN HEART" + "A WESTERN SAGA". The sun disc is drawn from a measured circle fit (center 1385,417 r 309 in title coords, color #9e1b2b) so it continues the cropped sun seamlessly. |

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
- `dreamgirl-logo-pink.png` — **Dream Girl pink lockup** (1400×1500, from
  `dream-girl` repo `designs/logo/logo-lockup-v1-pink.png`): black bunny
  mark in a ring + "DREAM GÏRL" + ドリームガール on pale pink. The logo Mars
  asked for ("the little logo"). Source of `sign_dreamgirl`.
- `dreamgirl-logo-black.png` — Same lockup, black colorway (1400×1500).
- `dreamgirl-masthead.png` — Horizontal masthead (1240×1754, transparent):
  bunny mark + white "DREAM GÏRL" + pink ドリームガール. Source of
  `ad_dreamgirl`.
- `dreamgirl-mark-a-ring.png` / `dreamgirl-mark-a.png` — The standalone
  bunny mark (1200×1200, transparent), with / without the ring. The mark
  is BLACK art on transparency — composite it onto a light (pink)
  background, never onto black (it vanishes).
- `mochiichao-leaf-32.png` — Mochiichao pixel leaf mark (64×64, from the
  Diamond repo `docs/title-lane-archive/builders/mochi-leaf-32.png`).
  Upscale with NEAREST to keep the pixels crisp.

`pulled/arenas/`:
- `nwc-arena-boombox.png` — **NWC arena design, LOCKED** (Mars: "that's
  perfect"). Boombox made of lights at the top of the ramp, NWC everywhere
  else, varied apron designs. Build the arena/show from this image.
- `nwc-arena-souled-out.png` — Souled Out '97-style arena (superseded by
  the boombox version, kept for reference).
- `nwc-arena-bw.png`, `awe-arena.png`, `jpcw-arena.png` — show arena art.

`pulled/shows/` (round 2):
- `dreamgirl-cover-ep1.png` — Dream Girl EP. 1 cover (1240×1754, from the
  `dream-girl` repo): Tammy on a pink sunburst. Reference / key art. Note:
  the cover has a Hello Kitty flip-phone sticker baked in (top right) —
  do NOT crop that sticker onto arena boards.
- `capejones-title-card.png` — Cape Jones original title card (1600×900,
  from the `cape-jones` repo): "CAPE JONES" in cream on deep purple +
  hero silhouette. The "ORIGINAL TITLE CARD" line at the bottom is a
  production label, not ad copy — the ads crop it out.
- `capejones-chest-logo-contact.png` — Cape Jones character sheet
  (1100×1500, 4 views): white suit, purple cowl, black cape, cyan chest
  emblem + sonar rings. Source of the hero figure in the Cape Jones ad
  and sign (top-left figure, grey background removed).

`pulled/games/`:
- `concrete-dragon-street-brawl.png` — Concrete Dragon gameplay screenshot
  (Street Brawl mode). Source of the Concrete Dragon ad background.
- `western-heart-title-screen.jpg` — **Western Heart real title screen**
  (1920×1080, from the `western-heart` repo
  `docs/qa/ui-title/title_after.jpg`): "WESTERN HEART" + Pantera + red
  sun disc + パンテーラ • 黒豹. Found by the round-2 lane — the round-1
  note that "no repo art exists" was wrong. Source of
  `sign_western_heart`. The "PRESS START" line and the "TONG-NOU TRIAL"
  footer are cropped out of the sign.
- `mochiichao-yogiferno-title.png` — Mochiichao title-creature slide
  (1400×900): Yogiferno, "walking through • bringing the fire with him".
  Source of the Yogiferno creature in the mochiichao ad and sign. The
  slide's own caption text is NOT used — only the creature is cropped.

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
`build_kit.py` (kit assembly + the 4 generated ads + MPersona 1024),
`build_ads2.py` (round 2: the 6 new ads + 7 sign plates).
The sign builder is `build_sign.py` / `fix_sign.py` / `fix_sign2.py`
(+ a patch step — see HANDOFF.md). Fonts: Liberation Sans Bold /
DejaVu Sans Bold (system). The arcade rebrand lane is the SOLE generator
of new ad art — if the ring lane needs an ad for a show not in this kit,
flag it to the arcade side instead of generating a competing version.

Round-2 search record (what was checked, what doesn't exist): the
round-2 lane searched 10 repos by tree + fetched 18 candidate files —
see `~/workspace/bannon-brand-ads-2/repo-logo-search.log`,
`pulled-manifest.txt`, and `HANDOFF.md` there. Genuine gaps (no art
anywhere, generated): TRIPPEDD logo, Wizard Gang faction art, God
Molecule clean key art, mochiichao logo lockup. Do NOT re-hunt these
without checking that log first.
