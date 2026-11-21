# UI/HUD/Menu Pull — Inventory

**Program:** Bannon UI/HUD/menu pull (Mars, 2026-11-20 ~14:35) — pull every
game's menus, layouts, submenus, UIs, HUDs, settings and accessibility, wire
them into Bannon, make them swappable.
**Date:** 2026-11-20
**Workdir:** `~/workspace/bannon-ui-pull/`
**Detail files:** `inventory/aki-family.md` (622 lines), `inventory/mdickie-indies.md`
(550 lines), `inventory/modern-commercial.md` (1,363 lines),
`inventory/modding-communities.md` (371 lines, 115 URLs).

**Evidence labels:** FILE = read from a file in this workspace this session.
API = listed/read via the GitHub API this session. WEB = public web source.
MEMORY = general knowledge, unverified — never build from MEMORY alone.

---

## 0. What is DONE already (do not redo)

| Item | Status | Where |
|---|---|---|
| **WWE 2K26 UI/HUD/menus/settings** | DONE — Bannon PR #170 (open, mergeable) | `tools/frontend/bricks/BANNON_2K26_UI.js` (381 lines), K2 React components, `src/data/wwe2k26_ui.ts`; catalog `wwe2k26_ui_catalog.json` (8,073 UI paths, 83 screens, 96 project groups, 69 ingame HUD layouts, 48 menu tiles) |
| **UI theme system v2** | BUILT this session — 7 themes live in Bannon, screenshots in `evidence/` | `brick/BANNON_UI_THEMES.js` (565 lines), `brick/inject_ui_themes.py`, `assets/ui/themes/nomercy/menubg_main.png` |

### Themes wired in (v2) — all FILE/API-verified palettes

| Theme | Game | Grounding | Menu | HUD |
|---|---|---|---|---|
| `2k26` | WWE 2K26 (2026) | PR #170 brick + `k2Theme.ts` | 2K red `#e31837` tile look | Two-meter HUD |
| `nomercy` | WWF No Mercy (N64, 2000) | Real menubg texture + PIL-sampled palette from extracted ROM files | Real No Mercy menu background | AKI spirit meter, thin metallic frame |
| `koc2` | King of Colosseum II (PS2, 2004) | PIL-sampled from real KoC2 English ISO screenshots | Deep blue `#004193`, orange selected glow `#FF8246` | Red/blue corner bars (PROVISIONAL — no in-match HUD screenshot in hand) |
| `wm2008` | Wrestling MPire 2008 (PC, 2008) | MDickie Blitz3D source, every color FILE-verified from code | Centred stack, comic text, gold glow | Top meter grid: green health on red + yellow heat |
| `wencore` | Wrestling Encore (PC, 2008) | MDickie Blitz3D source, FILE-verified (Encore dark scheme, `optMenu=1`) | Pale-yellow Verdana, dark-red outline | NO health bars by design (the real game has none) |
| `hardtime` | Hard Time (PC, 2007) | MDickie Blitz3D source, FILE-verified | Sparse handwritten menu, terminal-green accent | Status cluster: green health + yellow happiness |
| `tekken7` | Tekken 7 (2017) | Measured doc `T7-UI-LAYOUT.md` + 622 flash UI textures + working CSS skin `game/t7-skin.css` | Dark glass list, soft blue core | P1 red `#e0182a` / P2 blue `#1a8cff` bars |

**Font substitutions (honest, noted in the brick):** Comic Book Normal
(WM2008) and Kristen ITC (Hard Time) are game-bundled TTFs not in hand —
substituted with comic/handwritten system stacks. Verdana (WEncore) is a
system font. No Mercy / KoC2 / Tekken 7 fonts are descriptive approximations
(the real glyphs are texture atlases / unextracted font packs).

---

## 1. Per-game inventory

### 1.1 AKI family (detail: `inventory/aki-family.md`)

| Game | UI in hand | Buildable? | Missing |
|---|---|---|---|
| **No Mercy** | BEST DOCUMENTED. 5,036 texture PNGs, 41 UI files, fonts (AkiLarge 110 glyphs, AkiSmall 112), menu BGs (main/char-select/KotR/pre-match per show), HUD art (attitude meter, timer, pinfall, messages), full text tables (32 tables, ~2,900 story strings, 2,136 move names). Palette FILE-sampled. | ✅ NOW | HUD positions are MEMORY (no in-match screenshots in hand) — verify vs gameplay footage |
| **VPW2** | Text COMPLETE (English patch Beta 3 + 634 completions; menu structure, all modes, full ruleset). HUD art partly in hand via No Mercy leftovers (combo meter, points meter, round display). File map: 13,090 labeled files (VPWStudio). | ⚠️ PARTIAL | Textures need RE-EXTRACTION (Lane D's 2026-11-19 extraction was lost when the push timed out; only the catalogue survives). Tools exist (AKI-Club akitext/akiarc/menubg). Beta 3 redrew 82 UI textures in English — inside the ROM, not loose files. No FILE-verified palette yet |
| **KoC2** | Menu strings via kactusken patch (matches/messages/actions/mmtalk/mmdata/teamdata/elf); graphics.csv = 10,254-row authoritative UI-graphics catalog; 16 English-patch screenshots + 138 PCSX2 screenshots; palette FILE-sampled. TIM2 decode tool exists. | ✅ MENU NOW / ❌ HUD NOT | No in-match HUD screenshot exists locally. No extracted KoC2 TIM2 menu textures loose locally. Full options list not yet pulled |
| **WM2000** | File map only (VPWStudio, 6,587 files, Japanese release) — fonts, splash, backgrounds, HUD (timer/pinfall/combo meter) labeled. | ❌ NEEDS PULL | ROM + extraction |
| **Revenge** | File map only (7,657 files) — main menu + the most completely labeled Options in the family (difficulty, spirit meter on/off, referee, realism, music, sound, controller, score ranking, replay). | ❌ NEEDS PULL | ROM + extraction |
| **World Tour** | No VPWStudio table for World Tour itself; Japanese twin VPW64 has a full table (9,357 files) — menu is ICON-based (the distinguishing feature). No spirit meter in this generation. | ❌ NEEDS PULL | ROM + extraction |

**Shared AKI DNA (FILE):** AkiLargeFont (24×22) + AkiSmallFont (16×14) in all
six; timer digits; pinfall 1/2/3; Combo Meter L/R 1–10; Spirit/Attitude meter
(4 palettes); Small + Large Messages; MenuBackgrounds 320×240 built from ~40
chunk files. The No Mercy extraction is the family Rosetta Stone — it still
contains VPW2's combo meter, points meter and round display as leftovers.
A theme built from No Mercy's files is ~80% correct for VPW2 and WM2000 too.

### 1.2 MDickie + indies (detail: `inventory/mdickie-indies.md`)

| Game | UI in hand | Buildable? | Missing |
|---|---|---|---|
| **Wrestling MPire 2008** | ✅ Full Blitz3D source — every color, font, size, coordinate, option list, HUD layout rule FILE-verified | ✅ NOW (wired in v2) | Menu box art (`Menu01-08.png`), backgrounds, logos — zero image assets in the source tree; recreate from screenshots or a game install |
| **Wrestling Encore** | ✅ Full source incl. the built-in two-theme switch (`optMenu`: MPire light / Encore dark) | ✅ NOW (wired in v2, dark scheme) | Same raster-art gap; Verdana is a system font ✅ |
| **Hard Time** | ✅ Full source — status cluster + terminal dossier fully specified | ✅ NOW (wired in v2) | Same raster-art gap; Kristen ITC + Digital Readout TTFs need sourcing/substitution |
| **Wrestling Empire (2021)** | Official manual (web) — full menu system, HUD (red health + yellow adrenaline + 5-star rating with Skull/Clock/Chemistry/Balance icons), settings tabs | ⚠️ DOCS ONLY | No source, no palette hexes, no font names — pull Steam/gameplay screenshots |
| **UVPW** | Docs/video only — HUD systems fully specified from transcripts (red health, blue stamina, yellow 5-segment reversal, combo XP, 3-slot Shot Caller bar, ghoul meter, 2×3 finisher buckets) | ⚠️ DOCS ONLY | All hexes/fonts/menu pixels — pull frames from the SmackTalks Sep 2021 reveal + FIRST LOOK videos; or a build from Gackdaw (Mars owns that relationship) |
| **Neckbreaker** | NOTHING UI-documented anywhere | ❌ NO SPEC | Fresh footage pull (Masson's X clips, SmackTalks Apr 2025 video, Lucha Joe posts), frame-by-frame HUD reading; or a build from Masson (Mars owns the relationship) |
| **Fire Pro World** | Official manual + reviews (web) — no-HUD philosophy verified 4×, edit-mode structure verified | ⚠️ DOCS ONLY | Palette hexes, font names, full Options list — pull screenshots + manual options pages |
| **Casual Pro Wrestling** | Official manual (web) — full HUD (bottom cards: portrait + 3 icon bars Health/Energy/Momentum) + the cleanest settings taxonomy in the inventory (Interface/Audio/Graphics/Input/Gameplay, per-element HUD toggles) | ⚠️ DOCS ONLY | All hexes/fonts/creation-UI pages — pull screenshots / crawl the manual |
| **TRAUMA** | Almost nothing — Trauma Bar (stun meter) + mode list only | ❌ NO SPEC | **Easiest close in the inventory: FREE on Steam (app 2836630)** — download on the Oracle VM, screenshot every menu + HUD |

**Design patterns worth stealing:** MDickie `DrawOption` twin-box rows;
`SqueezeFont` (shrink-to-fit labels); WEncore `optMenu` (proof the
swappable-theme idea already exists in this lineage); Fire Pro / WEncore
no-HUD (condition read from the body); Casual Pro settings taxonomy;
UVPW Shot Caller bar; Hard Time terminal dossier; Wrestling Empire
entertainment icons.

### 1.3 Modern + other commercial (detail: `inventory/modern-commercial.md`)

| Game | UI in hand | Buildable? | Missing |
|---|---|---|---|
| **Tekken 7** | 622 textures incl. full flash UI set, 80 SW_UI layout bins, measured color/size doc, working CSS skin | ✅ NOW (wired in v2) | SW_UI `.bin` field decode (follow-up, not blocking) |
| **Tekken 5** | 6 TIM2 PNGs + title-bg; ISO acquisition recorded (SLUS-21059, 4.04 GB) | ⚠️ PARTIAL | Full ISO UI pull (Oct 23 download status unknown — verify first) |
| **Tekken 3** | 11 TIM PNGs + 8,556-texture inventory + working TIM extractor | ⚠️ PARTIAL | More TIM pulls; owner law: T3 is last-resort fallback |
| **Tekken 8** | Full char-select decode + owner ref captures + `select-t8.css` | ⚠️ SELECT ONLY | Everything except char-select |
| **Urban Reign** | UI-SYSTEM.md (54 screens, grid dims, DCM pause layout, PPK menus), VGS/PPK format docs, raw .vgs/.ppk | ⚠️ DOCS ONLY | The 38 "decoded" PNGs are grayscale tile noise (viewed one) — NOT usable art. VGS tile-payload decode is the open RE job |
| **Def Jam FFNY** | XML data model, GCONFIG audio volumes (real options data), full ISO in GRE release (2.27 GB, sha-verified) | ❌ NO PIXELS YET | Extract `SCREENS/` + `FONTS/` from the ISO — the shortest UI pull path in the whole inventory (resumable fetch, BIGF extractors in hand) |
| **Def Jam Vendetta** | Recomp mod-kit docs only | ❌ NO | ISO + UI extraction |
| **Yakuza 0** | Battle/motion PARs only; PAR unpacker exists (`tools/yakuza-par/par.py`) | ❌ NO UI FILES | Extract UI PARs from Steam depot 638971 (owner license) on the Oracle VM |
| **2K19** | 597 CAW DDS, Genesis guide (moveset editor + string editor for menu labels), ref screenshots; NO UI files | ❌ NO UI FILES | UI PAC pull; `pac_unpack.py` source missing (only `.pyc` remains) — decompile or re-port from WrestleMINUS first |
| **TNA iMPACT!** | NOTHING anywhere in repos/workspace | ❌ NO | Whole-game pull; no teardown exists anywhere. Manual PDF on archive.org is the $0 first step |
| **Backyard Wrestling 1+2** | Move-data FAQs only | ❌ NO | GAMEDATA.WAD extraction — ResHax scripts are login-gated (needs a ResHax account; none created). Manual pull first |
| **SmackDown vs Raw** | NOTHING | ❌ NO | Whole-game pull; no teardown exists. Honest path: 2K19-theme reskin + SvR menu structure |
| **WWE '13** | NOTHING | ❌ NO | Whole-game pull; no teardown exists. Pull manual p.15 ("The Game Screen") before any HUD claim |
| **Day of Reckoning 1+2** | NOTHING | ❌ NO | GameCube ISO teardown; WM XIX tooling is the starting point. Best-documented HUD in the web-only group (momentum colors + danger state + stamina + 4-choice submissions) |
| **WrestleMania XIX** | Deep NON-UI teardown (1,856 files); NO UI files. `menu.mpq` known, UI art never extracted. 1,167 arena PNGs already staged (real XIX art for backgrounds) | ❌ NO UI FILES | ISO (in another agent's working copy) + `menu.mpq` / UI archives; YANM/TPL/`.pac` tooling already exists |

### 1.4 Modding communities + fan-made (detail: `inventory/modding-communities.md`)

115 URLs. 60 items UNVERIFIED (could not confirm without a live browser —
needs a browser-task agent; see §4).

**Top 10 most valuable UI mods/packs:**

1. **HD Menus and UI (Def Jam: FFNY Recompiled)** — complete menu+HUD set,
   1,787 PNGs, 616 MB, CC BY-NC 4.0, free/direct — Thunderstore.
2. **PYRAMID_MODS WWE 2K26 MENU UI (for 2K25)** — full menu overhaul in one
   `.cak`, Patreon paywall.
3. **PYRAMID_MODS WWE '13 INSPIRED MENU V1 (2K25)** — Patreon.
4. **PYRAMID_MODS AEW MENU MOD V1 (2K25)** — only complete non-WWE promotion
   theme found, Patreon.
5. **Tekken Reborn HUD series (Tekken 7)** — five era HUD themes
   (T4/T5:DR/TTT2/TTT2 Prologue/T7), free/direct, T4 HUD 9.1K downloads.
6. **Attitude Edition UI Menu Pack (2K26)** — only free full menu theme for
   2K26 itself, on PWM, author offers PSDs, free (PWM login).
7. **wr3d_network 2K26 menu mod** — most-buzzed 2K26 menu mod (SvR-style +
   animated 3D wrestler menu stage); download source NOT found.
8. **"Get The F Back In 2K19!" + Golden Era (2K19)** — full era UI, free,
   via SmackTalks.
9. **Infinite Wealth-styled HUD (Yakuza Kiwami 3) + 4K UI (Pirate Yakuza,
   3.3 GB, 3.7K DLs)** — free, Nexus login.
10. **WR3D 2K26 LAST WISH MOD (455 MB)** — best phone-first wrestling
    menu/loading-screen set, free, shortener→MediaFire.

**Also notable:** GameBanana is a dead end for these games (fighting-game UI
work there is all Smash Ultimate). Fire Pro has no UI-theme packs (modding is
framework-level: PWGR + Carlzilla suite, Discord-gated). MUGEN/Ikemen GO
screenpacks (itch.io, free) are the closest existing model to Bannon's
swappable-theme concept and the cheapest UI art to study — Energy WebMUGEN
runs entirely in-browser. The "how to pull it" half is solid (PWM wiki tools:
ARC Tool, CakeTools, CCT, WrestleMINUS; SmackTalks texture tutorial;
Gibbed.Yakuza0 + ZenHAX threads pinning Yakuza UI to
`ui.yazawa.<lang>.par` / `pause.par` / `font.par`; velocityra format-reversing
index for WWE 2K and RGG).

---

## 2. What's missing — the pull list (priority order)

### Tier 1 — shortest path to real UI (do these first)
1. **Def Jam FFNY `SCREENS/` + `FONTS/`** — full ISO already in GRE release
   `def-jam-ffny-20261107` (2.27 GB, sha-verified); finish the resumable
   fetch → unzip → extract. Needs ~2.3 GB disk headroom.
2. **TRAUMA Pro Wrestling** — FREE on Steam (app 2836630). Download on the
   Oracle VM, screenshot every menu + HUD. Easiest close in the inventory.
3. **VPW2 re-extraction** — ROM in hand, catalogue in hand, tools in hand;
   re-run Lane D's extraction (13,090 files: 2,146 PNG textures, 8 menu BGs,
   19 AkiText files, fonts). Unlocks the VPW2 theme.
4. **KoC2 in-match HUD capture + TIM2 extraction** — run the hybrid English
   ISO in PCSX2, capture the in-match HUD; decode TIM2 menu textures with
   `tools/tim2_decode.py`. Closes the KoC2 HUD provisional status.
5. **Tekken 5 ISO pull** — verify the Oct 23 download state in
   `~/workspace/tekken5-extract/`; run `t5_survey.py`; TIM2-extract the pull
   list (title/menu bg, 32 char-select portraits, versus screen, HUD, font
   glyphs).

### Tier 2 — clean pulls, need disk + a VM run
6. **Yakuza 0 UI PARs** — Steam depot 638971 + existing `par.py` unpacker.
7. **WrestleMania XIX `menu.mpq` + UI archives** — ISO in another agent's
   working copy; tooling exists.
8. **2K19 UI PACs** — first recover `pac_unpack.py` (decompile the `.pyc` or
   re-port from WrestleMINUS), then pull via Steam depot 817131 or the 51 GB
   CSF copy.
9. **WM2000 / Revenge / World Tour ROM pulls + extraction** — file maps exist
   (VPWStudio); AKI-Club tools apply.
10. **Screenshot pass (one pass closes 5 games)** — Steam pages + YouTube
    gameplay for Wrestling Empire, Fire Pro, Casual Pro, UVPW, TRAUMA
    (palette hexes + font names + menu pixels).

### Tier 3 — whole-game pulls, no teardown exists
11. **TNA iMPACT!** — manual PDF first ($0), then whole-game pull.
12. **Backyard Wrestling 1+2** — ResHax account → GAMEDATA.WAD scripts →
    owned ISO → `.TEX` extraction. Manual pull first.
13. **SmackDown vs Raw / WWE '13 / Day of Reckoning 1+2** — whole-game pulls;
    manuals first (SvR 2011 manual, WWE '13 manual p.15, DoR manual).
14. **Def Jam Vendetta** — ISO + UI extraction (FFNY theme covers most of it).

### Cross-cutting gaps
- **No font files in hand for any game except 2K26's catalogued (unextracted)
  Slug FontPacks.** T5's TIM2 font glyphs and Def Jam's `FONTS/` are the two
  nearest font pulls.
- **No MDickie raster assets in hand** — every `Graphics/*.png` referenced by
  the source is missing. Menu-box art is the biggest single visual unknown
  across the three FILE-verified MDickie themes.
- **VM disk is the standing blocker for every pull** (Oracle VM at 99–100%
  most of 2026-11-20; 11G free as of ~13:45). Every pull above needs disk
  relief first.
- **No colorblind mode was found documented for any game in this set** — do
  not claim one. Subtitles toggles confirmed for 2K26, Yakuza 0, Wrestling
  Encore. DoR's assisted defense is the only assistive mechanic documented.

---

## 3. Accessibility — what each game actually has

| Game | Accessibility features (verified) |
|---|---|
| 2K26 | Subtitles toggle, lower-third toggle, HUD visibility toggle (all wired in PR #170) |
| No Mercy | Difficulty + Attitude-meter toggle only |
| VPW2 | None beyond difficulty/ruleset options |
| KoC2 | None documented (options list not yet pulled) |
| WM2008 | Full key/gamepad remapping; Health Meters toggle (HUD density); Gore slider 0–4; Fog/Particles/Shadows toggles |
| WEncore | Subtitles toggle (unique in the MDickie set); full remapping; sound toggle |
| Hard Time | Remapping only + Gore slider |
| Wrestling Empire | Controller calibration + remappable inputs; adjustable touch-control size; HUD-detail toggle |
| Fire Pro | None documented (no HUD to toggle; community mods can disable blood) |
| Casual Pro | Every HUD element individually toggleable; gamepad vibration toggle; match-speed options; graphics scalability |
| Yakuza 0 | Subtitles toggle, minimap toggle, tip-display levels, difficulty switchable mid-game |
| DoR 1+2 | Assisted defense controls (beginner on-ramp) |
| Tekken 7 | Button-help overlays + control guide (assistive surfaces) |
| Bannon v2 (this program) | High contrast, large text, reduce motion — global toggles in the theme picker, compose with any theme |

---

## 4. Browser queue — needs a browser-task agent (14 items)

From `inventory/modding-communities.md` §8. Generic subagents cannot do live
browser work; these need a browser-task agent:

1. Enumerate PWM's UI/GFX/menu categories (biggest gap — only the arena
   category was fetched).
2. PYRAMID_MODS Patreon tier price + pull three menu `.cak` files (needs a
   payment decision — nothing bought without Mars's word).
3. Find wr3d_network's 2K26 menu mod download.
4. HADY Modder 2K26 v1 pinned-comment link.
5. Urban Reign Redux download.
6. WR3D shortener links (rot fast — pull soon).
7. SmackTalks direct thread URLs.
8. Resolve truncated Nexus/TekkenMods URLs.
9. TCRF live check (reported taken offline Aug 2026 after a DDoS attack, per
   Wikipedia).
10. Carlzilla Discord invite validity.
11. Thunderstore login check for the Def Jam HD Menus pack.
12. Steam store screenshots for Wrestling Empire / Fire Pro / Casual Pro /
    TRAUMA (closes palette/font gaps).
13. SmackTalks Sep 2021 UVPW reveal + The Movement FIRST LOOK frames (UVPW
    palette/fonts/menu pixels).
14. Masson's X/Twitter clips + SmackTalks Apr 2025 video + Lucha Joe posts
    (Neckbreaker HUD, frame-by-frame).

---

## 5. Theme roadmap (after v2)

| Wave | Themes | Depends on |
|---|---|---|
| v2 (this session) | 2K26, No Mercy, KoC2, WM2008, WEncore, Hard Time, Tekken 7 | — |
| v3 | VPW2, Def Jam FFNY, Tekken 5, TRAUMA | Tier 1 pulls (1–5) |
| v4 | Wrestling Empire, Fire Pro, Casual Pro, Yakuza 0, WM XIX, 2K19 | Tier 2 pulls (6–10) + screenshot pass |
| v5 | TNA, Backyard Wrestling, SvR, WWE '13, DoR 1+2, Tekken 8 (full), Tekken 3, WM2000, Revenge, World Tour, UVPW, Neckbreaker | Tier 3 pulls (11–14) + footage pulls |
| Mods wave | HD Menus (Def Jam), Tekken Reborn HUDs, Attitude Edition (2K26), WR3D Last Wish, PYRAMID_MODS packs (if Mars approves the spend) | Browser queue (§4) |

**Presentation standard (standing):** HUD themes restyle the existing HUD
only — no new on-screen text during play. Move names appear at most once, in
one small broadcast lower-third, only for finishers, signatures and the match
result. The theme picker is a menu overlay, never during a live match.
