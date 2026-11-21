# UI Themes — every game's look, swappable

**Brick:** `tools/frontend/bricks/BANNON_UI_THEMES.js`
**Injector:** `tools/frontend/inject_ui_themes.py` (injects into both
`BANNON_v150.html` and `BANNON_v150.src.html`, after the 2K26 UI brick)
**Status:** v2.1 — 8 themes live (2026-11-20; Wrestling Empire added as a
follow-up per Mars's order ~19:18 — both the new and the old Wrestling
Empire games)

Mars's directive (2026-11-20 ~14:35): pull the menus, layouts, submenus, UIs,
HUDs, settings and accessibility from all the commercial games + modding
communities + fan-made stuff, wire them into Bannon, and make them SWAPPABLE
— different menu styles, UI types, setups, layouts, mix and match all of it.

## How it works

- **Two slots, mix and match.** MENU theme and HUD theme are picked
  independently, one live at a time per slot (same shape as the moveset
  version picker). Default: both `2k26`.
- **One injected stylesheet** (`<style id="bannonUiThemes">`) + body
  attributes `body[data-ui-menu="<id>"]` / `body[data-ui-hud="<id>"]`.
  Themes override the engine's own CSS vars (`--fire/--gold/--blood/
  --ember/--ice/--white/--ash/--smoke`, `--f-display/--f-ui`) and add
  scoped menu/HUD rules. Theme textures live in the repo under
  `assets/ui/themes/<id>/` (same-origin).
- **Picker.** A menu overlay (never during a live match) opened from the
  play menu (UI THEMES tile) and the pause menu (UI THEMES button). Theme
  cards show name, game, provenance and color swatches. Escape closes.
- **Accessibility.** Global toggles in the picker: high contrast, large
  text, reduce motion. Applied as body classes; they compose with any theme.
- **Persistence + parent sync.** localStorage `bannon_ui_theme_menu` /
  `bannon_ui_theme_hud` / `bannon_ui_a11y`; posts `BANNON_UI_THEME` to the
  parent frame so GameClient's HUD2K can retheme too. Inbound
  `BANNON_SET_UI_THEME` from the parent is honored.
- **Kill switch.** `window.BANNON_UI_THEMES.enabled = false` removes the
  style element + body attributes (instant revert to the stock look).
- **Public API.** `window.BANNON_UI_THEMES = { list(), get(), set(slot,id),
  setA11y(key,val), openPicker(), closePicker(), enabled, status() }`.

## The themes (v2)

A theme only ships when its look is grounded in the real game — no
generic/procedural UI. Every palette below is FILE- or API-verified from the
game's own files or a measured extraction doc.

| ID | Game | Grounding | Menu | HUD |
|---|---|---|---|---|
| `2k26` | WWE 2K26 (2026) | PR #170 brick + `k2Theme.ts` | 2K red `#e31837` tile look | Two-meter HUD |
| `nomercy` | WWF No Mercy (N64, 2000) | Real menubg texture (`assets/ui/themes/nomercy/menubg_main.png`, menubg_44B4 from the ROM) + PIL-sampled palette | Real No Mercy menu background | AKI spirit meter, thin metallic bar frames |
| `koc2` | King of Colosseum II (PS2, 2004) | Palette PIL-sampled from real KoC2 English ISO screenshots | Deep blue `#004193`, orange selected glow `#FF8246` | Red/blue corner bars — PROVISIONAL (no in-match KoC2 HUD screenshot in hand) |
| `wm2008` | Wrestling MPire 2008 (PC, 2008) | MDickie Blitz3D source, every color FILE-verified from code | Centred stack, comic text, gold glow | Top meter grid: green health on red + yellow heat |
| `we` | Wrestling Empire (v1.8.0, 2021–2026) | WE v1.8.0 decompile — palette FILE-verified from `LIPNHOMGGHF.cs` color constants + `DLNHHGFNIIG.cs` HUD meters + `AKFIIKOMPLL.cs` button states; look checked vs MDickie Google Play screenshots | Earth-from-space title (dark space, blue glow low); metallic silver buttons, rope-orange borders, yellow selected border | Name + green health + amber spirit, top corners |
| `wencore` | Wrestling Encore (PC, 2008) | MDickie Blitz3D source, FILE-verified (Encore dark scheme, `optMenu=1`) | Pale-yellow Verdana, dark-red outline | NO health bars by design (the real game has none) |
| `hardtime` | Hard Time (PC, 2007) | MDickie Blitz3D source, FILE-verified | Sparse handwritten menu, terminal-green accent | Status cluster: green health + yellow happiness |
| `tekken7` | Tekken 7 (2017) | Measured doc `T7-UI-LAYOUT.md` + 622 flash UI textures + working CSS skin | Dark glass list, soft blue core | P1 red `#e0182a` / P2 blue `#1a8cff` bars, no stamina bar |

**Font substitutions (honest, noted in the brick):** Comic Book Normal
(WM2008) and Kristen ITC (Hard Time) are game-bundled TTFs not in hand —
substituted with comic/handwritten system stacks. Verdana (WEncore) is a
system font. Wrestling Empire's game font is not in hand — substituted
with Arial Black (the real font is a heavy bold sans).

## Presentation standard

The picker is a menu overlay; HUD themes restyle the existing HUD only — no
new on-screen text during play. (Repo presentation standard:
`docs/presentation/BANNON_PRESENTATION_STANDARD.md`.)

## Adding a theme

1. Ground the palette in the real game (sampled from files/screenshots, or
   measured from source code). Record the provenance in the theme's `source`.
   Never build from memory alone.
2. Add one object to `THEMES` in the brick + the id to `THEME_ORDER`.
3. Add menu CSS (`body[data-ui-menu="<id>"] …`) and HUD CSS
   (`body[data-ui-hud="<id>"] …`) in `buildCss()`. The second bar
   (`.stam-fill` / `.stam-frame`) follows the game's own second meter where
   one exists; hide `.stam-frame` where the real HUD has no second bar.
4. Put real textures under `assets/ui/themes/<id>/` (same-origin; COEP
   blocks cross-origin images).
5. Capture menu + HUD screenshots live in Bannon and look-check them against
   the real game's screens before showing anything. If it doesn't LOOK like
   the real game, fix it, don't send it.
6. Re-run the injector; `node --check` runs first (the injector enforces it).

## Inventory + roadmap

Full per-game inventory (what's pulled, what's already done, what's missing,
pull list in priority order, browser queue): `docs/UI_PULL_INVENTORY.md`.

Roadmap: v3 = VPW2, Def Jam FFNY, Tekken 5, TRAUMA (needs Tier 1 pulls:
VPW2 re-extraction, FFNY `SCREENS/`+`FONTS/`, T5 ISO pull, TRAUMA Steam
download). v4 = Fire Pro, Casual Pro, Yakuza 0, WM XIX, 2K19. (Wrestling
Empire shipped in v2.1, pulled forward from v4 per Mars's order.) v5 = TNA,
Backyard Wrestling, SvR, WWE '13, DoR 1+2, Tekken 8 (full), Tekken 3,
WM2000, Revenge, World Tour, UVPW, Neckbreaker. Mods wave = HD Menus (Def
Jam), Tekken Reborn HUDs, Attitude Edition (2K26), WR3D Last Wish,
PYRAMID_MODS packs.
