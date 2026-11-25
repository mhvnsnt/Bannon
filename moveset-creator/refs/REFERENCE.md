# WWE 2K25 / 2K26 Create-A-Moveset UI — Visual Reference

**Purpose:** exact documentation of the real in-game Create-A-Moveset screens so a
web frontend can be rebuilt to match them. Every claim below is grounded in the
reference screenshots in this directory (16 images: 12 from a prior research
pass, 4 added 2026-11-20).

**Games covered:** WWE 2K25 (primary — most screenshots) and WWE 2K26 (move
browser + finisher screens confirmed; layout is the same, with small style
differences noted in §8). 2K26 released March 6/13, 2026.

---

## 1. The flow (wrestler-first)

The editor is **wrestler-first**: you pick WHOSE moveset you are editing
before you ever see a move list. There is no "blank moveset" landing screen.

```
Main Menu → CREATIONS tab → MOVE-SET tile
  → Roster Select (pick a Superstar — list style, see §2)
  → CUSTOM MOVE-SET / NORMAL EDIT opens on that wrestler
  → MOVES category list (§3) → subcategory (§4) → slot list (§5)
  → SWAP MOVE → move browser (§6) → confirm ADD/REPLACE
  → SAVE (bottom of the category list)
```

**Swapping wrestlers:** there is no in-editor wrestler switcher. To edit a
different Superstar you back out of the editor (B / BACK) to the roster
select and pick someone else. The currently-edited wrestler's nameplate is
pinned top-right on every editor screen (see §7) so you always know whose
moveset is loaded.

**Copying movesets (no screenshot — from GameFAQs 2K25 cheats page):** the
editor offers "Copy from a WWE Superstar" and "Copy from a Create a
Superstar" options, i.e. you can clone another wrestler's whole moveset onto
the one you're editing, then tweak it. This is also the known workaround for
giant wrestlers (e.g. Kane) whose combo/springboard slots are greyed out and
uneditable directly: copy their moveset to a CAW, edit there, copy back.

**Save behaviour:** edits are confirmed per-screen with an ACCEPT button (slot
lists, finishers) and the whole moveset is committed with SAVE at the bottom
of the MOVES category list. Footer always offers RESET TO DEFAULT.

---

## 2. Screen: Creations menu (entry point)

**Ref:** `2k25-creations-menu.jpg` (2K25)

- Full-screen hero image: a wrestler (red feathered entrance gear, arms
  raised) against a dark arena with red/blue stage lighting. The hero art
  fills the top ~55% of the screen.
- Bottom-left header: `CREATIONS` in bold white condensed caps, with small
  `L1 / R1` (PS) tab-switch icons above it — Creations is one tab of the main
  menu (alongside Play, Online, etc.).
- Below the header, a **2-row grid of rectangular tiles** (4+ visible per row,
  horizontally scrollable — a 5th tile is cut off at the right edge):
  - Row 1: `SUPERSTAR` (selected — thin red border, wrestler portrait),
    `ENTRANCE`, `CHAMPIONSHIP`, `SHOW`, `IMAGE` (partially visible)
  - Row 2: `MOVE-SET` (red-shirted wrestler portrait), `VICTORY`, `MITB`,
    `ARENA`, `CUSTOM...` (partially visible)
- Each tile: dark photo background with the label in small white caps at the
  top-left corner of the tile.
- Footer (bottom-left): `X SELECT` `O QUIT` `△ VIEW PRIVACY POLICY / TERMS OF SERVICE`
  (PlayStation button glyphs).
- Top-right: the player's gamertag in small white text (`BiasedGuy` in the
  screenshot).
- **The MOVE-SET tile is what opens the moveset editor's roster select.**

---

## 3. Screen: Roster select (pick the wrestler FIRST)

**Refs:** `2k25-roster-select-universe.jpeg` (2K25, Universe mode variant),
`2k25-roster-select-john-cena-03.png` (2K25), `2k25-match-select-grid-lesnar-cena.webp`
(2K25, match character-select — grid variant, for contrast)

This is the **list-style roster picker** — the same layout the moveset editor
uses to pick a wrestler (the Universe screenshot shows the identical
list + detail-panel layout; the moveset flow uses this screen, not the
match-select grid).

### Layout (16:9, left → right)

| Zone | Width | Contents |
|---|---|---|
| **Left: name list** | ~30% | Scrollable alphabetical list of Superstars, one per row, white caps text on black. Selected row = **red gradient highlight bar** with white text. Locked/unavailable entries show a padlock icon and `?????` instead of a name. A small brand icon (e.g. WWE logo tile) sits at the right end of some rows. |
| **Middle: detail panel** | ~35% | Dark-red gradient panel with the selected wrestler's info. |
| **Right: 3D model** | ~35% | Full-body 3D render of the selected wrestler, standing, facing slightly left, overlapping the panel edge. No ring — dark red/black gradient backdrop. |

### Detail panel contents (top → bottom)

- Wrestler name in large bold white caps (e.g. `ROMAN REIGNS`, `JOHN CENA '03`).
- **Overall rating** as a huge white number at the top-right of the panel
  (`98` for Reigns, `82` for Cena '03).
- Label/value rows in small caps, label grey, value white bold:
  `CLASS / POWERHOUSE` · `WEIGHT CLASS / HEAVYWEIGHT` · `CROWD REACTION / CHEER` ·
  `PERSONALITY TRAITS / PRIDEFUL` · `HIT POINT RATIO / 4000` ·
  `CURRENT RANKING / 2 — UNDISPUTED WWE CHAMPIONSHIP` · `POWER RANKING / 1`
  (with brand logo, e.g. SmackDown).
- `PAYBACK` — two entries with blue hexagonal icons (e.g. `POWER OF THE PUNCH`,
  `LOW BLOW`).
- `ALLIES / ENEMIES / TEAM / MANAGER` — rows of small square portrait thumbnails
  (Universe variant only; the plain roster select shows `MAIN TEAM` / `MAIN MANAGER`
  as `-` when empty).
- Top bar above the list: `OVERALL` sort header with `LB / RB` filter tabs
  (`ALL` + letter-jump bar `A B C D E F G H` with `LT / RT` to jump letters —
  same alphabet strip as the move browser).

### Footer

`A SELECT` `B BACK` `Y RANDOM` (Xbox glyphs; the Universe shot shows
`SELECT / BACK / RANDOM`).

### The grid variant (match select — NOT the moveset flow, shown for contrast)

`2k25-match-select-grid-lesnar-cena.webp`: two 3-column portrait grids
(`A TO Z` header each side) flanking two large 3D models in the centre
(Lesnar left/red, Cena right/blue), with `MATCH TYPE: ONE ON ONE` /
`ARENA: WRESTLEMANIA 39` in small text between them and the `WWE 2K25` logo
bottom-right. **Do not use this layout for the moveset picker** — the moveset
flow uses the list layout above.

---

## 4. Screen: MOVES category list (the editor's main screen)

**Ref:** `2k25-category-list-alex-shelley.jpg` (2K25 — Alex Shelley)

This is the first screen inside the editor — the "home" of the moveset
editor. Note: **there is no wrestler standing in the ring on this screen.**
The ring is empty; the wrestler appears only once you drill into a slot list
or the move browser (where two generic preview dummies spar).

### Layout

- **Background (full screen):** a 3D arena, viewed from ringside/behind the
  barricade. Empty dark-grey tiered seats, a ring with a **light-blue mat**,
  white ropes, white turnbuckle pads with the WWE logo, and a black ring
  apron with a large white WWE logo. The ring sits centre-right, roughly
  60% of frame width. A faint red `2K25` watermark is visible in the arena
  haze at upper-left. The whole background is dim/desaturated so the black
  UI panels read clearly.
- **Top-left header bar:** WWE logo (white) + `CUSTOM MOVE-SET / NORMAL EDIT`
  in white caps on a black bar. `NORMAL EDIT` is the mode (as opposed to any
  quick-edit variant).
- **Top-right:** gamertag in small white text (`HarvAddy`), and below it the
  **wrestler nameplate**: a black-to-red gradient bar, `ALEX SHELLEY` in white
  caps, with a small square portrait thumbnail at its right end.
- **Left panel — category list** (~28% width, top-aligned under the header):
  - Heading `MOVES` in large white caps, centred above the list.
  - 13 categories, one per row, white caps on near-black rows, thin dividers:
    1. `STANDING` (selected — red gradient highlight)
    2. `GROUND`
    3. `CORNER`
    4. `ROPE`
    5. `IRISH WHIP`
    6. `APRON`
    7. `SIGNATURES`
    8. `FINISHER`
    9. `DIVING`
    10. `SPRINGBOARD`
    11. `HOLDS`
    12. `MATCH TYPE`
    13. `OTHER ATTACKS`
    14. `PRE-MATCH`
  - Below the list, a separate black bar: `☰ SAVE` (hamburger/menu icon +
    SAVE). This is the only save control — it sits at the bottom of the
    category column.
- **Second panel (appears when a category is highlighted):** a black panel
  immediately to the right of the category list (~25% width) showing that
  category's subcategories. For STANDING: `FRONT`, `REAR`, `CARRY`,
  `FOOT CATCH`, `LEVERAGE PIN` (white caps, no highlight until selected).
- **Footer (bottom-left):** `A SELECT` `B BACK` `X RESET TO DEFAULT`
  `LS+PRACTICE PLAY` (Xbox glyphs, white text, coloured button icons).

---

## 5. Screen: Subcategory + slot list

**Refs:** `2k25-front-rear-slots-veronica.jpg` (2K25 — Standing/Front, Veronica
Martin), `2k25-corner-subcats-leaning-rear.jpg` (2K25 — Corner, "Vincent")

Drilling into a category replaces the category list with a two/three-column
slot view. Same arena background, same top bars, same footer
(`SELECT / BACK / RESET TO DEFAULT / PRACTICE PLAY`).

### Standing → Front (Veronica Martin shot)

- **Left column** (narrow, ~22%): subcategory list — `FRONT` (selected, red
  gradient), `REAR`. Heading `MOVES` above it.
- **Middle column** (slot list, ~25%): one tall black card per slot, each
  showing:
  - Move name in white bold caps, centred (e.g. `SIDE KICK`,
    `HURRICANRANA SPIKE DDT`, `DDT 5`, `FRONT FACELOCK AIRPLANE SPIN 1`,
    `RUNNING KNEE LIFT 2`)
  - Slot type beneath in small grey caps: `Light Attack`, `Heavy Attack`,
    `Light Grapple`, `Heavy Grapple`, `Running Attack`
  - Controller glyph(s) beneath that: a blue `X` (light) or red `B` + blue `X`
    with the word `THEN` between them for chained inputs (e.g. `B THEN X` for
    a combo/chain grapple; `LT THEN B/X` for running attacks).
- The ring is visible centre-right, **empty** on this screen.

### Corner → Leaning (Rear) (Vincent shot)

- **Left column:** Corner subcategories — `LEANING (FRONT)`,
  `LEANING (REAR)` (selected, red), `TOP ROPE STUNNED (FRONT)`,
  `TOP ROPE STUNNED (REAR)`, `SEATED`, `TREE OF WOE`.
- **Middle column:** slot cards as above — `FOREARM SMASH 2` (Light Attack),
  `DOUBLE AXE HANDLE 8` (Heavy Attack), `TOES INTO RING POST`
  (Heavy Grapple — Towards, `B THEN A`), `PACKAGE SUPERKICK`
  (Heavy Grapple — Rear Neck, `B THEN X`), `REBOUND SUPLEX`
  (Heavy Grapple — Away, `B THEN B`).
- **Right column (third panel):** a single wide slot card for the currently
  highlighted slot's detail or a parallel slot — `FRONT DROPKICK 2`
  (Running Attack, `LT THEN B/X`). This third column appears when a slot is
  highlighted, showing the focused slot enlarged.
- Note the naming pattern: slot types are qualified by direction/position
  (`— Towards`, `— Rear Neck`, `— Away`).

### Slot-card rules (for the rebuild)

- Cards are near-black (`#0a0a0a`-ish), sharp 90° corners, no rounding, thin
  dark dividers between them; the selected card is a **red gradient**
  (bright red centre fading to dark red edges) with white text.
- Move name: bold condensed caps, centred. Type line: smaller, regular
  weight, grey-white, centred. Button glyphs: coloured circles
  (Xbox: green A, red B, blue X, yellow Y) with `THEN` in small white caps
  between chained inputs.
- An `ACCEPT` bar (black, `☰ ACCEPT`) appears at the bottom of the slot
  column on screens where a change is pending (see finishers/AI shots).

---

## 6. Screen: Move browser (swap / replace a move)

**Refs:** `2k25-move-browser-cody-cutter.jpg` (2K25 — Cruz Del Toro),
`2k26-review-champion-moves.webp` (2K26 — Laura Heart),
`2k26-finisher-browser-leaping-stomp.webp` (2K26 — "Satanic Good"),
`2k25-ai-settings-aj-styles.png` (2K25 — AJ Styles, slot list + replace card)

Opened by pressing `Y / SWAP MOVE` on a highlighted slot. This is the
screen where a move is actually picked.

### Layout

- **Background:** the same arena, but now the camera is **inside/close to the
  ring** and **two generic preview wrestlers** stand in it, facing each other:
  - Attacker dummy: bald, shirtless, **red trunks, red wristbands, red boots**.
  - Opponent dummy: bald, shirtless, **black trunks, black knee pads, black
    wristbands/boots**.
  - These are NOT the edited wrestler — they are neutral grey-skinned CAW
    dummies used for every preview. (In the 2K26 Champion-moves shot the
    edited wrestler herself, Laura Heart, is shown celebrating with a title
    instead — that is the victory/taunt preview variant, where the move is a
    pose, so the real wrestler model is shown.)
- **Left panel — move list** (~28% width, full height under the header):
  - Header: `ALL` in orange/gold caps (2K25) or white caps (2K26), with
    `1/41` page count beneath it (2K25) and `LB / RB` page-tab icons at the
    corners.
  - **Alphabet jump bar:** `A B C D E F G H` with `LT / RT` filter icons —
    letters jump the list; the current letter is underlined/highlighted.
  - Scrollable list of move names, one per row, white text on black,
    ~15 visible rows. Selected row: **red gradient bar** (2K25) or
    **white background with thin red border** (2K26).
  - Move names are title case in the browser (`Cobra Clutch Legsweep`,
    `Cody Cutter 2`, `Champion 19`, `Leaping Stomp`) but ALL CAPS on slot
    cards — the browser is the only place names appear in title case.
- **Bottom-centre: ADD MOVE vs REPLACE MOVE cards** — two wide black cards
  side by side, joined by a black right-arrow (`→`):
  - **Left card — ADD MOVE** (the move you're about to assign): green
    checkmark + `ADD MOVE` header in green; move name in bold white
    (`Cody Cutter 2`, `Leaping Stomp`, `Champion 19`); below, 2–3 lines of
    small grey caps describing the move — position/context line
    (`CORNER SPRINGBOARD STAND VS. STAND`), attribute line
    (`GRAPPLE OFFENSE/AERIAL OFFENSE`, `LEG POWER/RUNNING OFFENSE`),
    and `PIN COMBO` when the move can end in a pin.
  - **Right card — REPLACE MOVE** (the move currently in the slot): red `X` +
    `REPLACE MOVE` header in red; same name + attribute layout
    (`Fisherman Driver 1` — `STANDING FRONT / GRAPPLE OFFENSE`).
  - **Body diagram:** at the right end of EACH card, a small human silhouette
    (front view) with the body part the move targets highlighted —
    **red** for the primary target zone (e.g. head for Leaping Stomp, torso
    for Spear 16), **yellow** for secondary (e.g. legs on Phenomenal Blitz,
    whole torso on Rocket Kick 1). Untargeted parts stay black/dark grey.
  - In 2K26 the cards have a thin red top border on the REPLACE card and a
    blue star icon (★) at the top-right of a card when the move is favourited.
- **Footer (bottom):** `A SELECT` `B BACK` `X PREVIEW` `Y HELP MENU`
  (2K25) / `UTILITIES` (2K26) · `FAVORITE`/`UNFAVORITE` · `LS PRACTICE PLAY` ·
  `RS CAMERA MOVE` · `RS CAMERA RESET` — and on slot screens `RB AI SETTINGS`.
  (2K26 uses PlayStation glyphs in the screenshots: `✕ SELECT ○ BACK
  □ PREVIEW △ UTILITIES`.)
- **Top-right:** same gamertag + wrestler nameplate as everywhere
  (`CRUZ DEL TORO`, `SATANIC GOOD`, `Laura Heart`). 2K26 adds a
  **TIER / RXP progress bar** above the nameplate (`TIER 9 — 785/800 RXP`
  with a blue progress bar and a gold rank badge).

### How assignment works (interaction)

1. Highlight a slot, press **SWAP MOVE (Y)** → browser opens on that slot's
   legal move pool (the list is filtered to moves valid for that slot —
   e.g. only corner-springboard moves for a corner-springboard slot).
2. Scroll / letter-jump / page through the list. **PREVIEW (X)** plays the
   highlighted move in the ring on the two dummies, in real time.
3. Press **SELECT (A)** on a move → the ADD/REPLACE comparison is shown
   (or confirmed directly — the cards at the bottom update live as you
   highlight different moves, always comparing highlighted vs current).
4. Confirm with **ACCEPT** (or SELECT on the ADD card) → the slot now holds
   the new move; the old move is replaced. **FAVORITE** (Y/RB in browser)
   stars a move so it appears in the FAVORITES filter.
5. **PRACTICE PLAY** drops you into a playable test match with the current
   moveset; **CAMERA MOVE / RESET** orbits the preview camera around the ring.

---

## 7. Screen: Finishers & Signatures (special moves)

**Refs:** `2k25-finishers-adam-cole.jpg` (2K25 — Adam Cole),
`2k25-finishers-announce-table.jpg` (2K25 — Hooligan Eli James J.),
`2k26-finisher-browser-leaping-stomp.webp` (2K26)

Reached from the MOVES list via the `FINISHER` (and `SIGNATURES`) categories.
Same arena background; the preview dummies now **perform the finisher** —
the Adam Cole shot shows a Rocket Kick mid-animation, the announce-table shot
shows a Steiner Screwdriver on the table at ringside (camera pulls outside
the ring for ringside finishers).

### Layout

- **Header:** `CUSTOM MOVE-SET / NORMAL EDIT` top-left, plus a sub-header
  `SPECIAL MOVES / FINISHERS` in white caps below it.
- **Left column — finisher slot cards** (tall cards, ~30% width):
  - `Rocket Kick 1` — `IN RING FINISHER 1` (selected — red border/glow,
    red text) — button prompt `Y` in a circle below
  - `Panama Sunrise` — `IN RING FINISHER 2` — `Y`
  - `Last Shot 2` — `RING SIDE FINISHER 1` — `Y`
  - `Last Shot 2` — `RING SIDE FINISHER 2` — `LS + Y`
  - (second shot) `DOUBLE SAMOAN DROP` — `1 vs 2 Finisher` —
    `RT + A`; `VERY EUROPEAN UPPERCUT 2` — `Catching Finisher` — `RT + A`;
    `OKLAHOMA SLAM 2` — `Ledge Finisher` — `RT + A`;
    `GERMAN SUPLEX 9` — `Hell in a Cell Finisher` — `RT + A`;
    `STEINER SCREWDRIVER` — `Announce Table Finisher` — `RT + A`
    (selected — full red-gradient card).
  - Bottom of the column: black `☰ ACCEPT` bar.
- **Bottom-centre/right — move detail card** (single card, no ADD/REPLACE
  pair on this screen): move name bold white, then attribute lines
  (`STANDING FRONT` / `LEG POWER/RUNNING OFFENSE` / `PIN COMBO`), plus the
  body silhouette with the target zone highlighted yellow/red. On the
  announce-table shot the card is the red `REPLACE MOVE` variant at
  bottom-right (`Steiner Screwdriver` — `GRAPPLE OFFENSE` / `PIN COMBO`,
  full-body silhouette).
- **Footer:** `A SELECT` `B BACK` `X PREVIEW` `Y SWAP MOVE`
  `LS PRACTICE PLAY` `RS CAMERA MOVE` `RS CAMERA RESET`.
- **Top-right:** gamertag + wrestler nameplate; the Adam Cole shot also shows
  a currency counter (`Ⓣ 50,418` — VC) at top-right.

### Finisher slot names (exact, as labelled in-game)

`IN RING FINISHER 1`, `IN RING FINISHER 2`, `RING SIDE FINISHER 1`,
`RING SIDE FINISHER 2`, `1 vs 2 Finisher`, `Catching Finisher`,
`Ledge Finisher`, `Hell in a Cell Finisher`, `Announce Table Finisher`.
(Signatures use the same card layout with `SIGNATURE 1/2` slots — no
dedicated screenshot; same pattern as finishers.)

---

## 8. Screen: AI Settings (per-move behaviour)

**Refs:** `2k25-ai-settings-panel.png`, `2k25-ai-settings-aj-styles.png`
(both 2K25 — AJ Styles)

Opened with **RB / AI SETTINGS** from a slot screen. Controls how often and
when the CPU performs that move.

### The settings panel (2K25-ai-settings-panel.png)

- A **centred black panel** (~45% width) over the ring, three rows:
  1. `Priority` — value `◀ Favorite ▶` (selected row — red gradient)
  2. `Repetition` — value `Allow Repeats`
  3. `Timing` — value `Early Match Only`
- Values cycle left/right with `◀ ▶` arrows.
- **Right side — explanation panel:** the selected value's name in large
  **orange** bold text (`Favorite`) with a plain-English description beneath
  in small white text: *"AI is very likely to perform this move when given
  the opportunity, and will sometimes go out of their way to create the
  opportunity."*
- Below the panel, a black `☰ SAVE` bar (left-aligned, same style as the
  category-list SAVE).
- Footer: `B BACK` `X DEFAULT` only.
- The two preview dummies grapple in the ring behind the panel.

### The AI summary card (2K25-ai-settings-aj-styles.png)

On the slot screen, a small black card at **bottom-right, above the
REPLACE MOVE card** summarises the highlighted move's AI settings:

```
AI SETTINGS
Priority: Preferred
Repetition: Only Once
Timing: Any
```

### Known values (from screenshots + Steam AI-moveset guide)

- **Priority:** `Favorite`, `Preferred`, `Normal`, `Low`, `Very Low`
  (guide notes combos/enders should usually be Low/Very Low so they don't
  spam).
- **Repetition:** `Allow Repeats`, `Only Once`.
- **Timing:** `Any`, `Early Match Only` (other values exist per guide:
  mid/late-match options — not visible in screenshots).
- Note: **combos themselves have no AI settings** — only individual combo
  enders do (per the Steam guide).

---

## 9. Global visual style (applies to every editor screen)

Use this as the design-system spec for the rebuild.

| Element | Spec |
|---|---|
| **Canvas** | 16:9. Full-bleed 3D arena background (empty arena, dark seats, light-blue mat `#9db8d2`-ish, white ropes, WWE-logo turnbuckles). Background is dimmed/desaturated behind panels. |
| **Panels** | Near-black, ~85–95% opaque (`#0a0a0c`), **sharp square corners, zero border-radius**, thin darker dividers between rows. No drop shadows; separation comes from the dark panel vs the brighter arena. |
| **Selected row (2K25)** | Horizontal **red gradient** — bright scarlet centre (`#e10600`–`#ff1a1a`) fading to dark red at the edges — white text. |
| **Selected row (2K26)** | **White background, thin red border**, dark text (move browser); red gradient still used for slot cards. |
| **Headings** | Bold condensed sans-serif, ALL CAPS, white, generous letter-spacing. Section heading (e.g. `MOVES`) large, centred over its panel. |
| **Body/list text** | Condensed sans, white on black; move names title case in the browser, ALL CAPS on slot cards. Secondary lines (type/attributes) smaller, grey-white (`#c8c8c8`). |
| **Accent colours** | WWE red `#d7182a`-ish (selection, REPLACE, highlights); green `#2ecc71`-ish (ADD checkmark, A button); orange `#ff8c1a` (AI value headers, `ALL` header in 2K25 browser); blue (X button, payback icons, RXP bar); yellow (secondary body-zone highlight, Y button). |
| **Top-left** | WWE scratch logo (white) + `CUSTOM MOVE-SET / NORMAL EDIT` breadcrumb in white caps on a black bar, every editor screen. |
| **Top-right** | Gamertag (small white) above the wrestler nameplate: black→red gradient bar, name in white caps, small square portrait at the right end. 2K26 adds a TIER/RXP bar above it. |
| **Footer** | Bottom-left, one row: coloured controller-button glyph + white caps label per action (`SELECT`, `BACK`, `PREVIEW`, `SWAP MOVE`, `PRACTICE PLAY`, `CAMERA MOVE`, `CAMERA RESET`, `AI SETTINGS`, `RESET TO DEFAULT`, `FAVORITE`). Xbox glyphs in 2K25 shots, PlayStation glyphs in 2K26 shots — same positions. |
| **Buttons** | `SAVE` / `ACCEPT` are full-width black bars with a `☰` (hamburger) icon + white caps label, sitting at the bottom of their panel column. |
| **Move detail cards** | Black cards, move name bold white with a thin red underline rule, attribute lines in small grey caps, body silhouette at the right end with target zone in red (primary) / yellow (secondary). ADD card: green ✓ header. REPLACE card: red ✕ header. Joined by a black `→` arrow. |
| **Button glyphs** | Xbox: green A, red B, blue X, yellow Y circles; `LS`/`RS`/`LT`/`RT`/`LB`/`RB` in rounded-rectangle outlines. Chains written as `B THEN X` with `THEN` in small caps. |
| **Wrestler preview** | The edited wrestler's 3D model appears ONLY on the roster select (large, right side) and in victory/taunt previews. Inside the move editor the ring holds two generic bald dummies (red trunks = attacker, black trunks = opponent). The ring itself is the constant visual anchor: centre-right, ~60% of frame. |
| **Logo bug** | `WWE 2K25` / `WWE 2K26` logo (white WWE scratch + red `2K25`/`2K26`) bottom-right on some screens. |

### 2K25 vs 2K26 differences (confirmed from screenshots)

- **Selection highlight:** 2K25 = red gradient bar; 2K26 = white row with
  thin red border (move browser) — slot cards keep the red gradient.
- **Footer:** 2K26 replaces `HELP MENU` with `UTILITIES` and shows
  `FAVORITE`/`UNFAVORITE` state; adds a blue ★ on favourited move cards.
- **Top-right:** 2K26 adds the TIER/RXP progress bar above the nameplate.
- **Move browser header:** 2K25 shows `ALL` in orange with `1/41` page count;
  2K26 shows `ALL` in white with `L1/R1` page tabs.
- Everything else — panel shapes, fonts, ring placement, ADD/REPLACE cards,
  body diagrams, footer order — is identical between the two games.

---

## 10. Category organisation (complete, as 2K labels them)

Top-level MOVES categories (in order):

```
STANDING → FRONT / REAR / CARRY / FOOT CATCH / LEVERAGE PIN
GROUND
CORNER → LEANING (FRONT) / LEANING (REAR) / TOP ROPE STUNNED (FRONT)
         / TOP ROPE STUNNED (REAR) / SEATED / TREE OF WOE
ROPE
IRISH WHIP
APRON
SIGNATURES
FINISHER → IN RING 1/2, RING SIDE 1/2, 1 vs 2, Catching, Ledge,
           Hell in a Cell, Announce Table
DIVING
SPRINGBOARD
HOLDS
MATCH TYPE
OTHER ATTACKS
PRE-MATCH
```

Slot types (shown under each move name): `Light Attack`, `Heavy Attack`,
`Light Grapple`, `Heavy Grapple`, `Running Attack`, `Priority Attack`,
plus direction qualifiers (`— Towards`, `— Away`, `— Rear Neck`).
Move attributes (on detail cards): position (`STANDING FRONT`,
`CORNER SPRINGBOARD STAND VS. STAND`, `RUNNING/ROPE REBOUND`),
damage source (`ARM POWER`, `LEG POWER`, `GRAPPLE OFFENSE`,
`RUNNING OFFENSE`, `AERIAL OFFENSE`, `DIRTY`), and flags (`PIN COMBO`).

---

## 11. Reference image index (16 images)

### Pre-saved by prior research pass (2026-11-20)

Source URLs were not recorded by that pass. Two have since been
re-identified by image search (marked ★ — match confirmed by identical
content: wrestler names, move names, gamertags).

| File | Game | Screen | Provenance |
|---|---|---|---|
| `2k25-creations-menu.jpg` | 2K25 | Creations menu grid (MOVE-SET tile) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-roster-select-universe.jpeg` | 2K25 | Roster select, list style (Roman Reigns, Universe mode) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-category-list-alex-shelley.jpg` | 2K25 | MOVES category list — editor main screen (Alex Shelley) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-move-browser-cody-cutter.jpg` ★ | 2K25 | Move browser, ADD vs REPLACE (Cody Cutter 2 / Fisherman Driver 1, Cruz Del Toro) | 2K Support community post "Can't Assign Cody Cutter 1 as a Signature Move" — https://support.2k.com/hc/en-us/community/posts/28265665689491-Can-t-Assign-Cody-Cutter-1-as-a-Signature-Move |
| `2k25-front-rear-slots-veronica.jpg` | 2K25 | Standing → Front slot list (Veronica Martin) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-finishers-adam-cole.jpg` | 2K25 | Special Moves / Finishers, in-ring + ringside (Adam Cole) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-finishers-announce-table.jpg` | 2K25 | Finishers, incl. Announce Table Finisher (Hooligan Eli James J.) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-ai-settings-panel.png` | 2K25 | AI Settings panel — Priority/Repetition/Timing (AJ Styles) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k25-ai-settings-aj-styles.png` | 2K25 | Slot list + AI summary card + REPLACE card (AJ Styles, Phenomenal Blitz) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k26-review-champion-moves.webp` ★ | 2K26 | Move browser, victory/taunt moves (Champion 19 vs Champion 9, Laura Heart) | Frames Magazine WWE 2K26 review, March 2026 — https://framesmx.com/2026/03/gaming-reviews-wwe-2k26/ |
| `2k26-new-moves-video-thumb.jpg` | 2K26 | Video thumbnail — "OVER 195 NEW MOVES!"; inset shows 2K26 ADD MOVE card (Spear 16, red torso highlight) | Saved by prior research pass 2026-11-20, source URL not recorded |
| `2k26-ringside-report-gameplay-thumb.jpg` | 2K26 | Video thumbnail — "RINGSIDE REPORT / GAMEPLAY" title art only, no UI | Saved by prior research pass 2026-11-20, source URL not recorded |

### Added by this pass (2026-11-20)

| File | Game | Screen | Provenance |
|---|---|---|---|
| `2k26-finisher-browser-leaping-stomp.webp` | 2K26 | Move browser, finisher preview mid-animation (Leaping Stomp, "Satanic Good"); shows 2K26 white/red selection, ★ favourite, TIER 9/RXP bar | games.gg guide "WWE 2K26 Best Superstars and Finishers" — https://games.gg/wwe-2k26/guides/best-superstars-finishers/ — downloaded 2026-11-20 |
| `2k25-corner-subcats-leaning-rear.jpg` | 2K25 | Corner subcategories (Leaning Rear) + slot cards + third detail column ("Vincent") | GamerDVR clip by YFM GEMINI — https://gamerdvr.com/gamer/yfm-gemini/video/200881125/embed — downloaded 2026-11-20 (original Xbox Live clip URL 404s; fetched via CDN thumbnail, 754×424) |
| `2k25-roster-select-john-cena-03.png` | 2K25 | Roster select, list style (John Cena '03, overall 82, paybacks) | Athlon Sports, "WWE 2K25's Patch 1.26 Is Live — Hidden Files Reveal What's Coming Next" — https://athlonsports.com/sports-video-games/wwe-2k25-patch-126-hidden-files-reveal — downloaded 2026-11-20 |
| `2k25-match-select-grid-lesnar-cena.webp` | 2K25 | Match character-select GRID (Lesnar vs Cena) — contrast only, NOT the moveset picker | CBS Watch Magazine WWE 2K25 review, March 2025 — https://cbswatchmagazine.com/wwe-2k25-review/ — downloaded 2026-11-20 |

### Text-only sources (no image)

- GameFAQs 2K25 cheats — copy-moveset flow + greyed-out-slot workaround:
  https://gamefaqs.gamespot.com/pc/505246-wwe-2k25/cheats
- Steam Community Guide, "Hype/DC: WWE 2k25 AI Moveset Settings Guide" —
  AI priority guidance, combo-ender rules:
  https://steamcommunity.com/sharedfiles/filedetails/?id=3472834342
- 2K Newsroom (ANZ/UK) — 2K26 Creations updates (200 CAW slots, 2,000 image
  slots, body morphing): https://newsroom-uk.2k.com/news/players-creativity-takes-centre-stage-as-wwer-2k26-universe-and-community-creations-details-revealed-in-ringside-report-narrated-by-bayley

---

## 12. Gaps / what is still unconfirmed

- **No screenshot of the exact "pick a wrestler for Move-Set" roster screen.**
  The flow is confirmed (Creations → MOVE-SET → roster list → editor) and the
  list-style roster layout is confirmed from two other modes, but the
  moveset-specific picker itself wasn't captured. It is near-certainly the
  same list layout as §3 (2K reuses this picker everywhere).
- **No screenshot of the "Copy from a WWE Superstar / Copy from a CAW"
  prompt** — text-only from GameFAQs.
- **No 2K26 screenshot of the MOVES category list itself** — 2K26 is confirmed
  only for the move browser/finisher screens. The category list is assumed
  identical to 2K25 (all confirmed 2K26 screens match 2K25's layout).
- **No SIGNATURES screen screenshot** — assumed same card layout as FINISHER.
- No video was downloaded (images only, per task rules); PREVIEW/PRACTICE PLAY
  behaviour is described from UI labels + the Steam guide, not from footage.
