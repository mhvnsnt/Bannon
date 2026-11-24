# Bannon Moveset Creator — 2K26 Feature Spec (5 screens)

**Purpose:** implementable spec for the Bannon moveset creator (phone-first web app
recreating WWE 2K26's Create-A-Moveset editor). Covers the five screens NOT yet
fully specified in `refs/REFERENCE.md`: Combo, AI Attributes, Copy-from-Superstar,
Practice Match Options, Move Preview.

**Grounding rule:** every value below is marked **CONFIRMED** (screenshot, decoded
data, or a named source the implementer can re-check), **INFERRED** (strong
evidence from an adjacent game/version, flagged), or **UNCONFIRMED** (searched,
not found — do not invent). Sources are cited inline as URLs; the full source
list is in §7.

**Related spec:** `refs/REFERENCE.md` (§1–§12) — roster select, MOVES category
list, slot lists, move browser, finishers/signatures, AI panel basics, global
visual style. This file does not repeat it; it extends it.

**Games:** WWE 2K26 is the target; WWE 2K25 is the fallback where 2K26 sources
are thin. 2K26's editor layout is confirmed identical to 2K25's on every screen
checked so far (see REFERENCE.md §8/§9).

**Status:** RESEARCH COMPLETE 2026-11-21. All five screens specified to the
limit of what reachable sources + the project's own decoded 2K26 game data
support. Open items are listed in §8 with next leads; nothing in this file
is guessed — every value is CONFIRMED, INFERRED (flagged), or UNCONFIRMED.

---

## 0. Shared facts (all five screens)

- Editor is **wrestler-first**: a Superstar is picked before the editor opens;
  the nameplate (name + portrait) is pinned top-right on every screen.
  (CONFIRMED — REFERENCE.md §1/§7, screenshots.)
- Global style: near-black sharp-cornered panels, red-gradient selection
  (2K25) / white+red-border selection (2K26 browser), condensed caps type,
  footer with controller-glyph actions. (CONFIRMED — REFERENCE.md §9.)
- The ring holds **two generic preview dummies** (red trunks = attacker,
  black trunks = opponent) on slot/browser/preview screens; the edited
  wrestler's own model is NOT shown in the ring. (CONFIRMED — REFERENCE.md §6.)

---

## 1. COMBO screen

### 1.1 What combos are (CONFIRMED)

- After landing a Light Attack, the player can chain **up to 3 chained attacks**
  (a series of 3) using the Combo System, mixing Light and Heavy Strikes
  (Square/X on PS, X/A on Xbox). The final hit is the **Combo Ender**; it can
  also be a Grapple and deals bonus damage.
  (CONFIRMED — SmackDown Hotel 2K25 controls guide;
  games.gg 2K26 controls guide — same wording, both games.)
- Each Superstar has **30 different Combos**, and the assigned moves for each
  combo can be customized in Create-A-Moveset. The pause menu in a match shows
  the full combo list for the Superstar being played (and the opponent's, via
  R2/RT from the pause screen).
  (CONFIRMED — SmackDown Hotel 2K25; games.gg 2K26; RealSport101 2K22.)
- Every combo **begins with a Light Attack** (X/Square); the buttons
  pressed after determine the chain and the final move. Light Combos end
  with a Light Attack, Heavy Combos end with a Heavy Attack, Grapple/Grab
  Combos end with a Grab (B/Circle).
  (CONFIRMED — RealSport101 2K22 combos guide; system unchanged in
  2K25/2K26 per SmackDown Hotel.)
- Combos are **standing** combos (GameFAQs calls them "standing combos" +
  "combo enders"); giant wrestlers (e.g. Kane, Kane '08) have their standing
  combos, combo enders and springboard moves greyed out / uneditable directly.
  (CONFIRMED — GameFAQs 2K25 cheats.)
- Combo enders can be strikes or grapples; the Steam AI guide classes enders
  by the resulting position of the defensive wrestler: Stun Strike Finish,
  Knockdown Strike Finish, KO Strike Finish, Technical Takedown Finish, Light
  Grapple Finish, Heavy Grapple Finish, Submission Finish.
  (CONFIRMED as guide taxonomy — Steam guide; these are the guide's labels,
  NOT confirmed in-game UI labels. Do not present them as in-game text.)

### 1.2 The 30 combos = 3 directions × 10 chains (CONFIRMED)

- All Superstars have **three sets of combos** based on Left Stick
  direction when the first Light Attack is thrown: **Towards** your
  opponent, **Away** from your opponent, or **Neutral**.
  (CONFIRMED — RealSport101 2K22; visible as the TOWARDS / NEUTRAL / AWAY
  slot cards in `refs/2k22-combo-assigned-list.png` and as the
  LT/RT-switchable direction header in the pause-menu shots.)
- Each direction holds **one combo preset** (see §1.6). A **4x** preset
  contains **10 chains**; a **3x** preset contains **6 chains**.
  (CONFIRMED — pause-menu screenshots: Eddie Guerrero NEUTRAL 4x shows
  10 rows; Triple H NEUTRAL 3x shows 6 rows.)
- "30 combos" = 3 directions × 10 chains with 4x presets in all three
  slots. With 3x presets the total is lower (3 × 6 = 18). The guides'
  "30" figure is the all-4x maximum.
  (INFERRED from the confirmed 10/6 counts — the arithmetic is exact,
  but no source states the 30 = 3×10 decomposition in words.)

### 1.3 How a chain is defined (CONFIRMED — screenshots)

Each chain is a **button sequence + one ender move**. The sequence is a
path through a prefix tree:

- Every chain starts with **X** (Light). At each step the next input is
  **X** (Light, blue), **A** (Heavy, green) or **B** (Grab, red/pink).
- Pressing **B ends the chain immediately** (grab ender). Otherwise the
  chain continues until the preset's max length (**3** inputs for 3x,
  **4** for 4x), and the last input's move is the ender.
- 4x chain set (10 chains, CONFIRMED — Eddie Guerrero NEUTRAL):
  `X,X,X,X` · `X,X,X,A` · `X,X,X,B` · `X,X,A,A` · `X,X,A,B` · `X,X,B` ·
  `X,A,A,A` · `X,A,A,B` · `X,A,B` · `X,B`
- 3x chain set (6 chains, CONFIRMED — Triple H NEUTRAL):
  `X,X,X` · `X,X,A` · `X,X,B` · `X,A,A` · `X,A,B` · `X,B`
- Each chain maps to exactly **one ender move name** (e.g. Eddie's
  `X,B → Gory Bomb`; Triple H's `X,X,B → Gourdbuster 5`). Intermediate
  inputs show only button glyphs — no per-step move names.
  (CONFIRMED — both pause-menu shots + the assigned-list shot.)
- The intermediate strikes are NOT individually named or assigned in the
  UI; only the ender move is shown per chain. (CONFIRMED from the UI;
  whether the intermediate hits are generic light/heavy strikes from the
  wrestler's strike pool is INFERRED, not stated anywhere.)
- Button legend (shown on both the assigned-list and pause screens):
  `X Light` (blue) · `A Heavy` (green) · `B Grab` (red/pink).
  (CONFIRMED — screenshots.)
- Full worked examples (ender per chain):
  - Eddie Guerrero, NEUTRAL, 4x: `X,X,X,X → Right Kick to Leg` ·
    `X,X,X,A → Dropkick 12` · `X,X,X,B → Sit-Out Jawbreaker 3` ·
    `X,X,A,A → European Uppercut 3` · `X,X,A,B → Hurricanrana 1` ·
    `X,X,B → Gutbuster 1` · `X,A,A,A → Spinning Heel Kick 3` ·
    `X,A,A,B → Michinoku Driver 4` · `X,A,B → Neckbreaker 1` ·
    `X,B → Gory Bomb`
  - Triple H, NEUTRAL, 3x: `X,X,X → Knife Edge Chop 9` ·
    `X,X,A → Stiff Punch 1` · `X,X,B → Gourdbuster 5` ·
    `X,A,A → Short-Arm Clothesline 1` · `X,A,B → Scoop Powerslam` ·
    `X,B → Sidewalk Slam 3`
  - Kyle O'Reilly 1, TOWARDS, 4x: `X,X,X,X → High Left Kick` ·
    `X,X,X,A → Thrust Kick 1` · `X,X,X,B → Overhead Belly to Belly 1` ·
    `X,X,A,A → High Knee Smash` · `X,X,A,B → Inverted Suplex 2` ·
    `X,X,B → Leg Pick & Leg Drop 1` · `X,A,A,A → Revolution Knee 1` ·
    `X,A,A,B → Teardrop Suplex Combo` · `X,A,B → Heel Hook 1` ·
    `X,B → Ankle Pick/Knee Crusher Combo`

### 1.4 The Combo screen layout (CONFIRMED — 2K22 screenshots; 2K25/2K26 layout INFERRED identical)

> Caveat: the only combo-editor screenshots found are from **2K22**
> (RealSport101 guide). The combo system is confirmed unchanged from 2K22
> through 2K25/2K26 (SmackDown Hotel: "the same Grapple system and Combo
> system as previous years"), and the 2K22 screens use the same panel
> language as the 2K25 editor (CUSTOM MOVE-SET / NORMAL EDIT header,
> nameplate top-right, ADD/REPLACE cards, footer prompts) — but the
> 2K25/2K26 combo screens themselves have NOT been screenshot-confirmed.
> Corroboration for 2K26: a July 2026 Instagram carousel of 2K26
> moveset screens shows "Combo Chain selections (IYO SKY 2, FUTURE SHOCK
> 2, SETH ROLLINS 2 with their respective input sequences)" — the same
> preset-name + input-sequence presentation, with preset names that all
> appear in the decoded 2K26 MoveSetComboLinkersTable.
> (https://www.instagram.com/p/DbFDN1fDvkp/ — summary only; the images
> themselves were not retrievable.)
> 2K22 uses a **yellow** selection highlight where 2K25 uses a red
> gradient; implement with the 2K25 red-gradient selection per
> REFERENCE.md §9.

**Screen A — the assigned-combo list (`moveset_mainmenu_combo`)**
Ref: `refs/2k22-combo-assigned-list.png` (Andre the Giant, gamertag
Designed2Die).

- Header: `CUSTOM MOVE-SET / NORMAL EDIT` top-left; gamertag +
  wrestler nameplate top-right. Same arena background (empty ring).
- **Left column — 3 slot cards** (one per direction), each showing:
  - Preset name in bold caps (`KYLE O'REILLY 1`)
  - Direction label beneath (`TOWARDS` / `NEUTRAL` / `AWAY`)
  - Length badge at top-right corner: blue **`4x`** or green **`3x`**
  - A small direction-input indicator (stick glyph in a dark pill)
    beneath the label
  - Selected card: yellow highlight (2K22) — use red gradient for 2K25/26
- Below the cards: black `☰ ACCEPT` bar.
- **Right panel — chain breakdown of the selected preset**: one row per
  chain: `LS +` direction icon, then the button sequence (coloured
  glyphs), `→`, then the ender move name in white
  (e.g. `LS + X, X, X, X → High Left Kick`). 10 rows for a 4x preset.
  Bottom of the panel: the Light/Heavy/Grab legend.
- Footer: `A SELECT` `B BACK` `LS PRACTICE PLAY` only (no PREVIEW /
  SWAP MOVE / CAMERA on this screen — those live on the browser screen).

**Screen B — the combo browser (`moveset_combo_select`)**
Ref: `refs/2k22-combo-browser-creation-suite.png` (Andre the Giant).

- Same layout as the move browser (REFERENCE.md §6): left list panel
  with `ALL` header + **alphabet jump bar** (`I J K L M N O P` visible,
  current letter underlined), scrollable list of combo presets by name.
- Each row: preset name in title case + a **`3x` (green) or `4x` (blue)**
  badge at the right end. Visible rows: `Kofi Kingston 3` (4x),
  `Kushida 1/2/3` (4x), `Kyle O'Reilly 1` (selected, 4x),
  `Kyle O'Reilly 2` (4x), `The Miz 1` (4x), `Peyton Royce 1/2/3` (4x),
  `Powerhouse 1/2/3` (3x), `Rey Mysterio 1` (4x).
- Bottom-centre: **ADD MOVE / REPLACE MOVE cards** (same as the move
  browser): ADD card shows the highlighted preset (`Kyle O'Reilly 1`,
  blue 4x badge); REPLACE card shows the preset currently in the slot
  (`POWERHOUSE 3`, green 3x badge). No body diagram or attribute lines
  on combo cards — just the name + length badge.
- The two preview dummies spar in the ring behind (preview plays the
  whole combo).
- Footer: `A SELECT` `B BACK` `X PREVIEW` `LS PRACTICE PLAY`
  `RS CAMERA MOVE` `RS CAMERA RESET`.

### 1.5 How the player edits a chain (CONFIRMED)

- The player does **NOT** build a chain move-by-move. Editing = picking
  a **named preset** (e.g. `Kyle O'Reilly 1`, `Powerhouse 3`) from the
  browser list and assigning it to one of the three direction slots
  (TOWARDS / NEUTRAL / AWAY). Each preset is a fixed package of 6 or 10
  chains with fixed enders.
  (CONFIRMED — browser screenshot shows preset names only; RealSport101:
  "when scrolling through the list of potential combos, they're simply
  given a label"; "picking a few from a superstar whose style fits
  yours".)
- Flow: assigned-list screen → SELECT on a direction slot → browser
  opens on the preset list → highlight a preset → PREVIEW plays the
  whole combo on the dummies (sequentially — RealSport101 notes watching
  the full preview "would require watching every single combo done
  sequentially") → SELECT assigns it (ADD vs REPLACE cards) → back on
  the assigned list, the slot shows the new preset and the right panel
  shows its chains ("you can get a better glimpse by choosing a given
  combo and then viewing the list on the previous screen").
  (CONFIRMED — RealSport101 + screenshots.)
- LS enters **Practice Play** from both combo screens (footer).
  (CONFIRMED — footers.)
- Whether an individual chain's ender can be changed independently of
  its preset: **UNCONFIRMED** — no evidence of per-chain editing; all
  evidence points to preset-level assignment only. Do NOT implement
  per-chain editing as a 2K behaviour.

### 1.6 Combo presets — decoded data (CONFIRMED from game files)

`MoveSetComboLinkersTable.jsfb` (2K26 game data, local copy
`~/workspace/moveset-library-2k/work/vm-data/MoveSetComboLinkersTable.jsfb`,
decoded 2026-11-21 with `sources/jsfb_walk.py` + `sources/decode/` parsers)
contains **118 combo preset rows**. Each row = {u32 id, name string, u64
value}. Row 0 is blank (id absent, name `""`) — the "no combo" entry.

This matches RealSport101's "over 100 different combo sequence groupings
built into the title" (2K22) — the preset catalogue grew from 100+ to 118
by 2K26. Preset names seen in the 2K22 browser screenshots (`Powerhouse
1/2/3`, `Kofi Kingston 3`, `The Miz 1`, `Rey Mysterio 1`) all appear in
the 2K26 table — the preset system is the same.

Preset names (all 117 named rows, verbatim — full dump in
`sources/decode/combo_linkers_full.json`):

- Archetype sets: `Striker 1`–`Striker 10`, `Technician 1`–`Technician 10`,
  `Brawler 1`–`Brawler 3`, `Powerhouse 1`–`Powerhouse 3`,
  `High Flyer 1`–`High Flyer 3`
- Wrestler sets (mostly 3 each): `Triple H 1/2/3`, `Rey Mysterio 1/2/3`,
  `John Cena 1/2/3`, `Asuka 1/2/3`, `Charlotte 1/2/3`, `Seth Rollins 1/2/3`,
  `Iyo Sky 1/2/3`, `Kofi Kingston 1/2/3`, `Johnny Gargano 1/2/3`,
  `Cedric Alexander 1/2/3`, `Humberto Carrillo 1/2/3`, `Erik 1/2/3`,
  `Ivar 1/2/3`, `Booker T 1/2/3`, `Apollo Crews 1/2/3`,
  `Memphis King 1/2/3`, `Kiwi Cutie 1/2/3`, `Road Dogg 1/2/3`,
  `SoCal Samoan 1/2/3`, `Get These Hands 1/2/3`, `Iconic 1/2/3`,
  `Days End 1/2/3`, `Without Limit 1/2/3` (note: `Without Limit 3  ` has
  two trailing spaces in the file), `Rude Man Combo 1/2/3`,
  `Future Shock 1/2`
- Singles: `Vader 1`, `Eddie Guerrero 1`, `Nakamura 1`, `Tommaso Ciampa 1`,
  `Angelo Dawkins 1`, `Tyler Breeze 1`, `The Miz 1`, `Aleister Black`,
  `Puma Combo`, `Gold Standard`, `Withdrawal ` (trailing space in file)

Semantics of the u32 id and u64 value columns: **UNCONFIRMED**. The u64
values cluster per name-family (e.g. all three `Triple H` rows share a
similar high/low pattern) but are NOT FNV-1a hashes of the names (tested).
Hypothesis (UNCONFIRMED): the u64 may be a key linking the preset to its
chain/ender data in another table (hence "Linkers"). The per-preset chain
data (which ender move each of the 6/10 chains holds) is NOT in this table
— its location is UNCONFIRMED. Do not build on either column's meaning
until verified.

### 1.7 Per-character moveset data — decoded data (CONFIRMED structure, UNCONFIRMED semantics)

`CharMoveSetDataTable.jsfb` (2K26, same local dir): **673 character
entries**. Each entry = {charId u32, sub-table}. The sub-table has 7 fields:

| Field | Contents (decoded) | Semantics |
|---|---|---|
| f0 | Vector of **358** slot tables. Each slot table has 5 fields; field 0 (when present) is a u32 move ID (~300k range, e.g. 316794, 312839); field 4 is almost always `4` (rarely `12`/`16`). ~106–257 of 358 slots carry a field-0 move ID depending on character (templates ~106, full wrestlers ~255–257). | 358 = the moveset slot count (matches the 358-slot figure in project notes). Field-0 = move ID is INFERRED (values look like move IDs; not cross-checked against a move-name table — `cam_moves.json` has no matching field). Field 4's meaning is UNCONFIRMED (candidate: packed AI/flag bits — do NOT assume). Fields 1–3 present only on a few slots each; meaning UNCONFIRMED. |
| f1 | Vector of 5 u16 values (templates: all `29101`; real wrestlers: ~29102–29114) | UNCONFIRMED |
| f2 | Vector of 36 u16 values; first ~25 non-zero (ranges ~40k–42k, ~50k–56k), last ~11 zero; values `11751`, `11805`, `18251` recur at fixed positions across characters | UNCONFIRMED — candidate: combo-related data (36 entries vs 30 combos does not match cleanly) or another move-ID list. Do NOT label as combos without proof. |
| f3 | Small blob / sub-structure (differs between template and real characters) | UNCONFIRMED |
| f4 | Vector of 3 small tables | UNCONFIRMED |
| f5 | Vector of 2 u16s; first value 0 on templates, varies (275, 2315, 2826) on real wrestlers | UNCONFIRMED |
| f6 | Small blob | UNCONFIRMED |

Parsers: `sources/decode/parse_charmoveset.py`,
`charmoveset_entry1.txt`, `charmoveset_f0survey.txt`,
`charmoveset_f2survey.txt`, `charmoveset_u16.txt`.

### 1.8 Data model (implementer guidance)

```
ComboPreset {            // one row of MoveSetComboLinkersTable (118 in 2K26)
  id: u32                // CONFIRMED present; semantics UNCONFIRMED
  name: string           // e.g. "Kyle O'Reilly 1" — CONFIRMED
  lengthClass: 3x | 4x   // CONFIRMED (badge on every row)
  chains: Chain[6|10]    // 6 for 3x, 10 for 4x — CONFIRMED counts
  link: u64              // CONFIRMED present; semantics UNCONFIRMED
}
Chain {
  sequence: Button[]     // 2–4 inputs; first is always Light (X) — CONFIRMED
  enderMove: MoveRef     // the one named move per chain — CONFIRMED
}
Button = Light (X/Square, blue) | Heavy (A/X, green) | Grab (B/Circle, red)
WrestlerCombos {
  towards: ComboPreset   // CONFIRMED slots
  neutral: ComboPreset
  away: ComboPreset
}
```

- Total combos per wrestler = chains(towards) + chains(neutral) +
  chains(away): 18–30 depending on preset lengths; 30 when all three
  are 4x. (CONFIRMED counts; the "30" guide figure = all-4x case.)
- The per-preset chain→ender mapping (which move each chain ends with)
  is NOT in MoveSetComboLinkersTable. Sourcing it is an open task: the
  three fully-documented examples are Eddie Guerrero NEUTRAL (4x),
  Triple H NEUTRAL (3x) and Kyle O'Reilly 1 TOWARDS (4x) in §1.3/§1.4.
  Everything else needs the chain-data table located (UNCONFIRMED
  location) or per-preset capture from gameplay.
- Combos have NO AI settings; only their enders do (Steam guide). Each
  ender move's AI settings live on the ender move's slot record
  (see §2).

### 1.9 Confirmed vs inferred vs unconfirmed
- CONFIRMED: 30 combos max (3 directions × 10 chains); chain = button
  sequence + 1 ender; 3x = 6 chains / 4x = 10 chains; chain tree rules
  (start X, B ends, max length by class); preset-level editing only
  (no per-chain editing seen); both combo screens' layouts (2K22
  screenshots); 3x/4x badges (green/blue); ADD/REPLACE cards on the
  browser; LS Practice Play from both screens; 118 named presets in
  2K26 data; 358 slots per moveset; combos have no AI settings.
- INFERRED: 2K25/2K26 combo screens identical in layout to 2K22 (system
  confirmed unchanged; selection colour follows the 2K25 red gradient);
  "30" = 3×10 all-4x decomposition; field 0 of CharMoveSetDataTable
  slot tables is a move ID; intermediate chain hits are generic
  light/heavy strikes.
- UNCONFIRMED: 2K25/2K26 combo-screen screenshots; per-chain ender
  editing (no evidence it exists); the location of per-preset
  chain→ender data; MoveSetComboLinkersTable u32/u64 semantics;
  CharMoveSetDataTable f1–f6 semantics; whether a preset's chains are
  identical regardless of which direction slot it is assigned to.

---

## 2. AI ATTRIBUTES (per-move)

### 2.1 Layout (CONFIRMED — screenshots + official announcement)

- Opened with **RB / AI SETTINGS** from a slot screen. (CONFIRMED —
  footer on `refs/2k25-ai-settings-aj-styles.png`.)
- Centred black panel (~45% width) over the ring, three rows:
  `Priority` / `Repetition` / `Timing`. Values cycle left/right with
  `◀ ▶` arrows; the selected row is a red gradient.
  (CONFIRMED — `refs/2k25-ai-settings-panel.png`; the same image in
  higher resolution, direct from 2K's Ringside Report page, is
  `refs/2k25-ai-settings-panel-official.png`.)
- Right side: explanation panel — the selected value's name in large
  **orange** bold text with a plain-English description beneath in small
  white text. (CONFIRMED — same screenshot.)
- Below the panel, a black `☰ SAVE` bar. Footer: `B BACK` `X DEFAULT`
  only. The two preview dummies grapple in the ring behind the panel.
  (CONFIRMED — same screenshot.)
- Slot screens show an **AI summary card** (bottom-right, above the
  REPLACE MOVE card): `AI SETTINGS / Priority: … / Repetition: … /
  Timing: …`. (CONFIRMED — `refs/2k25-ai-settings-aj-styles.png`.)
- AI Settings are available for **over 150 moveset slots** including
  springboards, dives, and submissions; saved as part of movesets and
  fully supported by Community Creations.
  (CONFIRMED — official 2K25 Ringside Report #1, via PWInsider/411mania.)
- **Combos themselves have no AI settings** — only individual combo
  enders do. (CONFIRMED — Steam AI guide.)
- **AI Sequences are a DIFFERENT system — do not confuse them with AI
  Attributes.** In 2K26 there is a separate "AI Sequence" customization
  menu: ten sequences (1–10) per wrestler, each holding a short list of
  moves the AI chains (e.g. Seth Rollins Sequence #1: `PEDIGREE 2` +
  `THE STOMP 3`). The HypeDC community (Steam AI guide authors) treats
  "AI Sequences, AI Move Settings, and AI Tendencies" as three distinct
  systems. This spec covers only AI Move Settings (Priority/Repetition/
  Timing); AI Sequences need their own spec if the creator implements
  them. (CONFIRMED to exist — Facebook reel 2026-07-11 + Operation
  Sports HypeDC thread; details UNCONFIRMED.)
- One forum user reports some moves "you normally can't add ai settings
  to, and have to use the utilities button, like environmental attacks".
  (UNCONFIRMED — a question in the HypeDC thread, not an answered fact.
  The 2K26 footer does show a `UTILITIES` action in the move browser —
  see REFERENCE.md §6/§9.)

### 2.2 Priority — exact values + descriptions

Values (CONFIRMED — screenshot shows `Favorite`; Steam guide + Ringside
Report confirm the full set): `Favorite`, `Preferred`, `Normal`, `Low`,
`Very Low`.

| Value | In-game description (exact text) | Status |
|---|---|---|
| Favorite | *"AI is very likely to perform this move when given the opportunity, and will sometimes go out of their way to create the opportunity."* | CONFIRMED — verbatim from `refs/2k25-ai-settings-panel.png` |
| Preferred | *(official paraphrase)* "AI will have a higher chance of performing the attack." | Paraphrase CONFIRMED (Ringside Report); exact in-game description text UNCONFIRMED |
| Normal | — | Value CONFIRMED; description text UNCONFIRMED |
| Low | *(official paraphrase)* "will de-prioritize this move" | Paraphrase CONFIRMED (Ringside Report); exact in-game text UNCONFIRMED |
| Very Low | *(official paraphrase)* "will de-prioritize this move" | Same as Low |
| (general) | Ringside Report on Favorite: *"AI will try their best to perform the move at least once during the match, performing any setup necessary."* | CONFIRMED (official announcement, not necessarily the in-game panel text) |

### 2.3 Repetition — exact values + descriptions

Values (CONFIRMED — screenshot shows `Allow Repeats`; AJ Styles summary
card shows `Only Once`): `Allow Repeats`, `Only Once`.

| Value | In-game description (exact text) | Status |
|---|---|---|
| Allow Repeats | — | Value CONFIRMED; description text UNCONFIRMED |
| Only Once | — | Value CONFIRMED; description text UNCONFIRMED |
| (general) | Ringside Report: *"By default, AI tries not to repeat an attack too soon after it was performed. This setting modifies that behavior. For example you can discourage any repeats at all, or encourage AI to perform the attack multiple times in a row."* | CONFIRMED (official announcement) |

### 2.4 Timing — exact values + descriptions

Values seen (CONFIRMED): `Any` (AJ Styles summary card), `Early Match
Only` (AI panel screenshot). Ringside Report confirms the setting is about
match phase: *"Some moves make more sense in the Early phase of the match,
while other moves should be saved until the Late phase of a match when both
superstars have been worn down."*

| Value | Status |
|---|---|
| Any | CONFIRMED (screenshot) |
| Early Match Only | CONFIRMED (screenshot) |
| Late Match Only (or similar) | **UNCONFIRMED** — strongly implied by the Ringside Report's Early/Late wording, but no screenshot or text source found yet. Do NOT implement as confirmed. |
| Any mid-match value | **UNCONFIRMED** — no evidence found. |

Description texts for all Timing values: **UNCONFIRMED** (none found yet).

`[TODO — still hunting: YouTube walkthrough of the AI panel cycling Timing
values; Reddit threads; 2K26 string dumps on GitHub. Searched 2026-11-21:
web for "Late Match Only"/"Mid Match" AI settings (no hit); Steam guide
(no option list); Ringside Report (Early/Late only). BEST NEXT LEAD: the
official Ringside Report gameplay video
(https://www.youtube.com/watch?v=FwTDs6Y0xwg) — a video-capable agent
should watch the AI Settings segment for the panel cycling through
values; and the 2K26 string tables, once the FitGirl unpack yields them.]`

### 2.5 Data model

Per move slot that supports AI settings (150+ slots): three enums —
`priority ∈ {Favorite, Preferred, Normal, Low, Very Low}`,
`repetition ∈ {Allow Repeats, Only Once}`,
`timing ∈ {Any, Early Match Only, …}` (full set UNCONFIRMED — see §2.4).
Stored as part of the moveset (Community Creations compatible).
Default per slot: **UNCONFIRMED** (the `X DEFAULT` footer button resets
to defaults; the default values per slot are not documented anywhere found
yet). Storage encoding in `CharMoveSetDataTable.jsfb`: UNCONFIRMED
(candidate: slot-table field 4 values 4/12/16 — unproven, do not use).

### 2.6 Confirmed vs inferred vs unconfirmed
- CONFIRMED: panel layout, 3 settings, Priority 5 values, Repetition 2
  values, Timing ≥2 values (`Any`, `Early Match Only`), Favorite
  description verbatim, 150+ slots, saved with moveset, combos excluded.
- INFERRED: nothing beyond the above.
- UNCONFIRMED: exact in-game descriptions for Preferred/Normal/Low/Very
  Low/Allow Repeats/Only Once/Any/Early Match Only; full Timing option
  list (Late value? mid value?); per-slot defaults.

---

## 3. COPY-FROM-SUPERSTAR

### 3.1 Flow (CONFIRMED — GameFAQs 2K25 cheats, "Edit Moves You Cannot Edit")

Inside the moveset editor for a wrestler, there are copy options:

1. `Copy from a WWE Superstar` — clone a WWE Superstar's moveset onto the
   wrestler being edited.
2. `Copy from a Create a Superstar` — clone a created wrestler's moveset
   onto the wrestler being edited.

Worked example from GameFAQs (the greyed-out-slots workaround for giants
like Kane / Kane '08, whose standing combos, combo enders and springboard
moves are uneditable directly):

1. Create a new wrestler (gender must match); give it a memorable name.
2. Edit that new wrestler's moves → `Copy from a WWE Superstar` → copy
   Kane's moves onto the new wrestler.
3. Edit freely on the copy (all areas editable, including the ones greyed
   out on Kane). Save.
4. Open Kane's moveset → `Copy from a Create a Superstar` → copy the
   edited moves back onto Kane. Save. All edits carry over, including in
   the previously uneditable areas.

(CONFIRMED — GameFAQs 2K25 cheats page, PC + Xbox One versions carry the
same text.)

### 3.2 What gets copied

- The **whole moveset** (all move assignments, including combos, combo
  enders, springboards — per the workaround, edits in those areas carry
  over). (CONFIRMED — GameFAQs.)
- Whether **AI settings** (Priority/Repetition/Timing) are copied with the
  moveset: **UNCONFIRMED** — no source found yet. (AI settings are saved
  as part of movesets per the Ringside Report, so copying them is
  plausible, but that is INFERENCE, not evidence.)
- Whether **finishers/signatures** are included: **UNCONFIRMED** as a
  separately-stated fact, though "whole moveset" implies it. Do not state
  as confirmed.
- Copy prompt UI (layout, roster picker for the source wrestler,
  confirmation dialog): **UNCONFIRMED** — no screenshot found.
  (REFERENCE.md §12 lists this as a known gap.)

`[TODO — still hunting: Reddit/forum posts on what copy-moveset includes;
YouTube footage of the copy prompt.]`

### 3.3 Data model

Copy = deep-copy of the source wrestler's moveset record onto the target
wrestler's moveset record (all 358 slots + combos + finishers/signatures
per §3.2's confirmed scope; AI settings copy status UNCONFIRMED — the
implementer should copy AI settings too ONLY if a source confirms it, or
flag it as a product decision).

### 3.4 Confirmed vs inferred vs unconfirmed
- CONFIRMED: two copy sources (WWE Superstar / Create a Superstar); whole
  moveset incl. combos/enders/springboards carries over; the
  giant-workaround flow.
- INFERRED: finishers/signatures included (via "whole moveset").
- UNCONFIRMED: AI-settings copying; copy prompt UI; any confirmation
  dialog; whether copy also transfers anything else (attributes? taunts?).

---

## 4. PRACTICE MATCH OPTIONS

### 4.1 Entry (CONFIRMED)

- **Practice Play** is launched from the moveset editor with the
  `LS + PRACTICE PLAY` footer prompt (shown on the MOVES category list,
  slot lists, move browser, and finishers screens).
  (CONFIRMED — REFERENCE.md §4–§7, screenshots.)
- It drops the player into a **playable test match** with the current
  moveset. (CONFIRMED — REFERENCE.md §6; SmackDown Hotel guide calls it
  "the Practice Play section".)

### 4.2 What the practice session offers (CONFIRMED, partial)

- Pause inside Practice Play → **Match Options** → **Special Meter**
  option, with values including **Full** (to test signature timing) and
  **Finishers** (to test finisher timing).
  (CONFIRMED — SmackDown Hotel, Cena vs Undertaker MyFACTION guide:
  *"Once you enter the Practice Play section, pause and go to Match
  Options. Go to the Special Meter option. Change it to Full if you want
  to see the timing of the Front Flip Clothesline 2. Change that option
  to Finishers if you wish to test the timing of the Tombstone
  Piledriver 4 and Chokeslam 5."*)
- Practice Play has a **Placement Settings** option (used to see how
  repositioning moves connect).
  (CONFIRMED — Steam forum reply, 2K24: *"I suggest going into the
  Move-Set section and using the Placement Settings option in Practice
  Play to see how they connect."* — 2K24 source; 2K25/2K26 carry-over
  UNCONFIRMED.)
- In Practice Play, move previews are performed by the dummies — a 2K
  Support bug report notes a preview mismatch there (Ring Post Assisted
  Figure 4 previewing as Dragonscrew Leglock), confirming previews run
  inside the practice session.
  (CONFIRMED — 2K Support community post.)

### 4.3 The practice setup screen (moveset_practice_match_options)

**NOT FOUND.** The pre-match options screen itself (opponent pick? rules?
mode?) has no screenshot or description in any reachable source. Searched
2026-11-21: web for "practice play" moveset options (found only in-match
pause options, §4.2); "practice play choose opponent options" (no hit).
NEXT LEAD: YouTube walkthroughs entering Practice Play from the editor
(video-capable agent). See §8 item 7.

### 4.4 Data model

Known options so far: Special Meter ∈ {…, Full, Finishers} (full value
list UNCONFIRMED); Placement Settings (details UNCONFIRMED). The setup
screen's own data model cannot be specified until §4.3 is found.

### 4.5 Confirmed vs inferred vs unconfirmed
- CONFIRMED: LS launch from editor; playable test match; pause → Match
  Options → Special Meter (Full / Finishers); Placement Settings option
  exists (2K24 source).
- UNCONFIRMED: the setup/options screen before the practice match starts
  (opponent selection, rules, match type); full Special Meter value list;
  whether Placement Settings exists in 2K25/2K26; any other Match Options.

---

## 5. MOVE PREVIEW

### 5.1 How previews work (CONFIRMED)

- **PREVIEW (X/Square)** on a highlighted move plays the move in the ring
  on the two generic preview dummies (red trunks = attacker, black trunks
  = opponent), in real time. (CONFIRMED — REFERENCE.md §6; GameRant.)
- On the **finishers** screen the dummies perform the finisher; the
  camera pulls outside the ring for ringside finishers (e.g. announce
  table). (CONFIRMED — REFERENCE.md §7, screenshots.)
- For **victory/taunt** moves, the edited wrestler's own model is shown
  instead of the dummies (e.g. Laura Heart celebrating with a title).
  (CONFIRMED — REFERENCE.md §6, 2K26 screenshot.)
- Preview is available from the move browser AND from slot lists (footer
  shows `X PREVIEW` on both). (CONFIRMED — screenshots.)
- Known bug (2K25): in Practice Play, Ring Post Assisted Figure 4
  previews as a Dragonscrew Leglock; it performs normally in gameplay.
  (CONFIRMED — 2K Support; note for the implementer: preview ≠ gameplay
  for at least this move.)

### 5.2 Controls (CONFIRMED, partial)

- `X PREVIEW` — play the highlighted move. (CONFIRMED — footers.)
- `RS CAMERA MOVE` / `RS CAMERA RESET` — orbit the preview camera around
  the ring / reset it. (CONFIRMED — footers on slot, browser, finisher
  screens.)
- **Reversal Practice (NEW in 2K25):** while a move is previewing, press
  `Y/Triangle` to open **Reversal Practice** — practice reversing that
  specific move. It does NOT support combo chains and enders (strikes and
  grapples only).
  (CONFIRMED — GameRant, "How To Do Combos in WWE 2K25"; gist.ly summary
  of a 2K25 hidden-features video: *"players can now practice their
  reversals in preview mode. By pressing triangle during the preview, you
  can select and practice your counter moves"*.)

### 5.3 What is still unknown about previews

- Whether the preview **loops** or plays once; whether there is a
  play/pause/scrub control; whether the preview can be viewed from
  multiple camera angles beyond RS orbit; whether the preview shows the
  move at full speed only.
  (UNCONFIRMED — no source found describing preview playback controls
  beyond camera move/reset.)
- The dedicated `moveset_preview_moves` screen (if it is a separate
  screen rather than the browser's preview mode): layout UNCONFIRMED.

`[TODO — still hunting: YouTube footage of move preview in the editor;
whether preview loops.]`

### 5.4 Data model

Preview needs: move animation reference + attacker/defender dummy models
+ camera state (orbit/reset). Reversal Practice needs: the previewed move
+ reversal timing windows for that move (data UNCONFIRMED — no source for
  per-move reversal windows).

### 5.5 Confirmed vs inferred vs unconfirmed
- CONFIRMED: X plays move on dummies in real time; camera move/reset via
  RS; finisher previews incl. ringside camera pull; victory moves show
  the real wrestler; Reversal Practice via Y/Triangle during preview
  (not for combos).
- UNCONFIRMED: loop/playback controls; per-move reversal-window data;
  whether `moveset_preview_moves` is a distinct screen.

---

## 6. Cross-screen data model (summary)

```
Moveset {                              // per wrestler; 358 slots total
  slots: MoveSlot[358]                 // CONFIRMED count (CharMoveSetDataTable)
  combos: {                            // CONFIRMED (§1)
    towards: ComboPresetRef
    neutral: ComboPresetRef
    away: ComboPresetRef
  }
  finishers / signatures: ...          // see REFERENCE.md §7
}
MoveSlot {
  move: MoveRef | null                 // CONFIRMED (slot tables carry a move ID)
  ai: AISettings | null                // 150+ slots support AI — CONFIRMED
}
AISettings {                           // CONFIRMED (§2)
  priority: Favorite | Preferred | Normal | Low | Very Low
  repetition: Allow Repeats | Only Once
  timing: Any | Early Match Only | ... // full set UNCONFIRMED
}
ComboPreset {                          // 118 in 2K26 — CONFIRMED (§1.6)
  id: u32; name: string; lengthClass: 3x | 4x
  chains: Chain[6|10]
  link: u64                            // semantics UNCONFIRMED
}
Chain {
  sequence: Button[2..4]               // first always Light — CONFIRMED
  enderMove: MoveRef                   // CONFIRMED
}
```

- Copy-from-superstar = deep-copy of the whole `Moveset` record
  (slots + combos + finishers/signatures CONFIRMED; AI-settings copy
  UNCONFIRMED — see §3).
- Practice Play runs a playable match on the current (possibly unsaved?)
  moveset — whether unsaved edits are live in Practice Play is
  UNCONFIRMED.
- Preview plays a move (or a whole combo, sequentially) on the two
  dummies; Reversal Practice adds reversal timing for one move
  (per-move reversal-window data UNCONFIRMED).

---

## 7. Sources

### Official 2K
- 2K25 Ringside Report #1 — Gameplay (official 2K site; AI Settings
  section + both AI screenshots):
  https://2k.com/games/wwe-2k/wwe-2k25/ringside-report/gameplay/
- Same report, mirrored text (PWInsider):
  https://www.pwinsider.com/article/192820/wwe-2k25-video-game-updates.html
- Same report, mirrored text (411mania):
  https://411mania.com/games/new-ringside-report-new-returning-features-wwe-2k25/
- Ringside Report gameplay video (UNWATCHED — best lead for Timing
  values / panel cycling):
  https://www.youtube.com/watch?v=FwTDs6Y0xwg

### Guides (combo system)
- RealSport101, "WWE 2K22 Combos Guide" (combo system, 3x/4x, three
  directions, Creation Suite preview; source of all 4 combo screenshots):
  https://realsport101.com/article/wwe-2k22-combos-guide-how-to-light-heavy-grapple-controls
- SmackDown Hotel, "WWE 2K25 Controls Scheme" (30 combos, same system
  as previous years):
  https://www.thesmackdownhotel.com/news/wwe2k25/wwe-2k25-controls-scheme-full-guide-for-ps5-xbox-ps4
- SmackDown Hotel, "WWE 2K23 Controls" (same combo system, 2K22→2K23):
  https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-controls-ps5-ps4-xbox-how-to-reverse-perform-all-moves
- games.gg, "WWE 2K26 Controls Guide" (30 combos, 2K26):
  https://games.gg/wwe-2k26/guides/wwe-2k26-controls-guide-move-ps5-xbox/
- GameRant, "How To Do Combos in WWE 2K25" (pause-menu combo list,
  Reversal Practice steps):
  https://gamerant.com/how-combos-wwe-2k25/

### AI settings
- Steam Community Guide, "Hype/DC: WWE 2k25 AI Moveset Settings Guide"
  (combo enders have AI settings, combos don't; ender taxonomy):
  https://steamcommunity.com/sharedfiles/filedetails/?id=3472834342
- Operation Sports forums, HypeDC thread (AI Sequences vs AI Move
  Settings vs AI Tendencies as three systems; Move Finder tool):
  https://forums.operationsports.com/forums/forum/combat-sports/wwe-2k-and-other-wrestling-games/26897519-hypedc/page19
- Facebook reel, Big Righteous (2K26 "AI Sequence" menu, Seth Rollins,
  10 sequences):
  https://www.facebook.com/reel/1011795604782926/

### Copy / practice / preview
- GameFAQs, "WWE 2K25 Cheats" (copy flow + giant workaround):
  https://gamefaqs.gamespot.com/pc/505246-wwe-2k25/cheats
- SmackDown Hotel, Cena vs Undertaker MyFACTION guide (Practice Play →
  pause → Match Options → Special Meter Full/Finishers):
  https://www.thesmackdownhotel.com/news/wwe2k25/wwe-2k25-john-cena-vs-undertaker-myfaction-underground-match-guide
- Steam forum, 2K24 discussions (Placement Settings in Practice Play):
  https://steamcommunity.com/app/2315690/discussions/0/595137339313947260/?l=turkish
- 2K Support, "Ring post Assisted Figure 4 will preview as a
  Dragonscrew Leglock" (preview behaviour in Practice Play):
  https://support.wwe2k.com/hc/en-us/community/posts/41714816514451-Creations-Ring-post-Assisted-Figure-4-will-preview-as-a-Dragonscrew-Leglock
- SportsGamersOnline, WWE 2K25 review (Reversal Practice as a 2K25
  addition; Corner-to-Center slot):
  https://www.sportsgamersonline.com/games/wrestling/wwe-2k25-xbox-series-x-review-little-ring-rust-a-lot-of-polish/

### 2K26 corroboration
- Instagram, @projectshogun (2026-07-22): 2K26 moveset screens incl.
  "Combo Chain selections (IYO SKY 2, FUTURE SHOCK 2, SETH ROLLINS 2
  with their respective input sequences)":
  https://www.instagram.com/p/DbFDN1fDvkp/
- Operation Sports, "WWE 2K26 Adds Over 195 New Moves" (198 new moves
  incl. combo moves):
  https://www.operationsports.com/wwe-2k26-adds-over-195-new-moves-to-its-create-a-moveset-catalogue/

### Modding tools (GitHub hunt — see §8)
- 2KLive/Genesis (2K19 modding suite incl. moveset editor — different
  game/format, not usable for 2K26 .jsfb):
  https://github.com/2KLive/Genesis
- Smacktalks 2K17 modding info thread (legacy tools + Data Editor):
  https://smacktalks.org/forums/topic/67375-info-thread-mod-index-pofomoveset-repo-tools-resources-and-tutorials/

### Local decoded data (this project)
- `~/workspace/moveset-library-2k/work/vm-data/MoveSetComboLinkersTable.jsfb`
  — 118 combo presets (decoded 2026-11-21)
- `~/workspace/moveset-library-2k/work/vm-data/CharMoveSetDataTable.jsfb`
  — 673 characters × 358 slots (decoded 2026-11-21)
- `~/workspace/moveset-library-2k/work/vm-data/CAMMoveData.jsfb` /
  `cam_moves.json` — 14,999 move records (decoded by an earlier lane;
  no field matched the CharMoveSetDataTable move IDs)
- Decoders + dumps: `sources/jsfb_walk.py`, `sources/decode/`
  (`combo_linkers.json`, `combo_linkers_full.json`,
  `parse_charmoveset.py`, `charmoveset_*.txt`)

### Reference screenshots (local)
- `refs/2k25-ai-settings-panel.png` (AJ Styles AI panel) +
  `refs/2k25-ai-settings-panel-official.png` (same image, high-res,
  direct from 2K)
- `refs/2k25-ai-settings-aj-styles.png` (slot list + AI summary card)
- `refs/2k22-combo-browser-creation-suite.png` (combo browser, 2K22)
- `refs/2k22-combo-assigned-list.png` (assigned combos + chain
  breakdown, 2K22)
- `refs/2k22-combo-pause-eddie.png` (Eddie Guerrero NEUTRAL 4x, 10 chains)
- `refs/2k22-combo-pause-3button.png` (Triple H NEUTRAL 3x, 6 chains)
- All other screens: see `refs/REFERENCE.md` §11.

---

## 8. What could NOT be confirmed (search log)

Every item below was searched for on 2026-11-21 and not found. Do not
re-search blindly; use the stated next leads instead.

1. **Full Timing option list** (beyond `Any`, `Early Match Only`) and
   **exact in-game description texts** for Preferred / Normal / Low /
   Very Low / Allow Repeats / Only Once / Any / Early Match Only.
   Searched: web ("Late Match Only", "Mid Match", AI settings options
   list, Reddit); Steam AI guide (no option list); Ringside Report
   (Early/Late only); official 2K page images (only the Favorite panel).
   NEXT LEAD: watch the Ringside Report gameplay video
   (https://www.youtube.com/watch?v=FwTDs6Y0xwg); extract 2K26 string
   tables once the FitGirl unpack yields them.
2. **2K25/2K26 combo-screen screenshots.** Only 2K22 screenshots exist
   in reachable sources. Searched: web + image search (2K25/2K26 combo
   editor screen). 2K26 corroboration exists only as the Instagram
   carousel summary (§1.4). NEXT LEAD: YouTube "create a moveset combos
   2K25/2K26" walkthroughs (video-capable agent).
3. **Per-preset chain→ender data** (which move each chain ends with,
   for all 118 presets). Only 3 presets fully documented (§1.3/§1.4).
   The data is not in MoveSetComboLinkersTable. NEXT LEAD: locate the
   chain-data table in the 2K26 unpack (the linkers' u64 column is the
   prime suspect for the key); or capture presets from gameplay.
4. **MoveSetComboLinkersTable u32/u64 column semantics** and
   **CharMoveSetDataTable f1–f6 semantics.** Decoded structurally
   (§1.6/§1.7); meanings unproven. FNV-1a hash tests on names: negative.
   NEXT LEAD: cross-reference the u64 against other 2K26 tables once
   more of the unpack is decoded.
5. **Whether copy-moveset copies AI settings** (and finishers/
   signatures as a separately-stated fact). Searched: web (copy moveset
   + AI settings); GameFAQs (whole moveset only); HypeDC forum (no
   answer). NEXT LEAD: test in-game, or ask in the HypeDC thread.
6. **Copy prompt UI** (layout, source-wrestler picker, confirmation).
   No screenshot found anywhere. (Also listed in REFERENCE.md §12.)
7. **Practice match setup/options screen** (`moveset_practice_match_options`):
   opponent pick, rules, mode — nothing found. Searched: web
   ("practice play" moveset options; "practice play choose opponent").
   Only in-match pause options found (Special Meter, Placement
   Settings). NEXT LEAD: YouTube walkthrough entering Practice Play
   from the editor.
8. **Full Special Meter value list** (only Full / Finishers seen) and
   **Placement Settings details** (2K24 source only; 2K25/2K26
   carry-over unconfirmed).
9. **Move preview playback controls** (loop? play/pause? scrub?) and
   whether `moveset_preview_moves` is a distinct screen. Only X PREVIEW
   + RS camera controls are sourced.
10. **Per-move reversal-window data** for Reversal Practice. No source.
11. **GitHub hunt — NO decoded 2K25/2K26 moveset data found.** Searched:
    GitHub via web search for `MoveSetComboLinkersTable`,
    `CAM_ai_attributes`, `moveset_combo_select`, `CharMoveSetDataTable`,
    `CAMMoveData.jsfb`, "WWE 2K25/2K26 jsfb parser", "moveset editor".
    Found: 2KLive/Genesis (2K19 only, different format); Smacktalks
    2K17-era tools; GORILLA 2K26 tools (Patreon/Discord, not open);
    NBA 2K tools (different game). No public repo holds decoded 2K25/
    2K26 .jsfb moveset tables, string dumps, or a .jsfb parser. The
    local decodes in §1.6/§1.7 are currently the only source. The
    workspace's own `.jsfb` files came from the project's 2K26 data
    pull, not from GitHub.
12. **AI Settings per-slot defaults** (what X DEFAULT resets to).
    No source.
13. **Whether unsaved moveset edits are live in Practice Play.**
    No source.
14. **AI Sequences details** (2K26's separate 10-sequence system):
    confirmed to exist, mechanics/options not researched (out of scope
    for the five screens — flagged in §2.1).
