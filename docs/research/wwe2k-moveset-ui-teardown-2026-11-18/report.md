# WWE 2K Moveset System, Menus/UI, and Creation Suite — Teardown

**Date:** 2026-11-18
**Purpose:** How WWE 2K (2K25 / 2K26) does movesets, movements, menus, UI, layout, and the creation suite — so Bannon can match it, straight from the source.
**Method:** Public sources only — the official WWE 2K25 manual (2K), Operation Sports, the SmackDown Hotel, Ringside Reports, community guides (Steam, Pro Wrestling Mods wiki, SmackTalks), and modding-tool docs. No game files were read; those come later from the Steam downloads on the Oracle VM.
**Game covered:** WWE 2K25 (released March 2025) and WWE 2K26 (released March 2026). Where the two differ, both are noted.

---

## 1. The moveset system — how 2K organizes every move

### The core idea: a move is a slot, and slots are organized by situation

2K does not give a wrestler one big bag of moves. It gives them **hundreds of slots**, and each slot is a specific situation: where you are, where the opponent is, and what button you pressed. The Ringside Report for 2K25 puts it plainly: "hundreds of slots to assign strikes, grapples, and dives for every situation."

The situations, in plain terms:

**Standing, both wrestlers on their feet**
- Light strikes and heavy strikes — two separate buttons. Pushing the stick in a direction while striking changes which strike comes out, so one slot actually holds several moves.
- Running strikes (hit the opponent while running at them).

**Grapple (the lock-up)**
- You first grab the opponent (one button locks you together), then pick light or heavy grapple, front or back. The stick direction picks the exact move.
- Front grapple light / front grapple heavy / back grapple light / back grapple heavy.
- Irish Whip (throw them into the ropes) and Strong Irish Whip, both from the lock-up.

**Corner**
- Moves done to an opponent sitting or standing in the corner — corner grapples, corner strikes, running attacks into the corner.

**On the ground**
- Ground strikes (hitting a downed opponent), split by whether the opponent is face-up or face-down.
- Ground grapples: light, heavy, and deadlift (picking them straight up off the mat into a move — only for strong wrestlers).

**Ropes, apron, and outside**
- Rope/apron moves, springboard moves (bounce off the ropes into a move), dives off the barricade, climbing moves.

**Top rope / flying**
- Diving moves off the top rope onto a standing or grounded opponent. Each wrestler's dives are set separately.

**Carry and drag**
- After a lock-up, you can pick the opponent up into one of four carry positions: Powerbomb, Cradle, Fireman's Carry, Shoulder Carry. From a carry you can slam them, throw them over the ropes, or hit an environmental attack.
- Drag: grab and drag a downed opponent around the ring, then throw them or hit an environmental attack.

**Submissions and holds**
- Submission holds (standing and ground), working holds (rest holds that control the opponent and tell the story of the match without trying to end it), and limb targeting (which body part each move hurts).

**Pins and dirty tricks**
- Leverage pins (flashy rollups and surprise pins — mostly for smaller, quicker wrestlers).
- Dirty moves (low blows, eye rakes — for heels / rule-breakers only).

**Showmanship and comebacks**
- Showmanship moves (flashy, crowd-pleasing moves — mostly babyfaces).
- Comeback sequences (the hero fighting back from underneath — babyfaces).

**Taunts**
- Crowd taunt, opponent taunt, wake-up taunt, plus "favorite" taunts. Taunts are part of the moveset, not an afterthought.

### Combos: 30 per wrestler

- Every wrestler has **30 combos**. A combo starts with a light attack, then you chain light and heavy attacks in a sequence. The final hit is the **combo ender**, and it can be a strike or a grapple.
- Combo enders come in types, and the type matters: stun strike (opponent stays standing), knockdown strike, KO strike (match-ending if knockouts are on), technical takedown, light grapple finish, heavy grapple finish, submission finish.
- The pause menu shows the full combo list for whoever you're playing.

### Signatures and finishers

- **2K25:** You have a Finisher Meter with **3 stocks**. You fill it by building momentum, and you have to land a Signature move first. Spend 1 stock to hit a Finisher. Spend all 3 stocks at once to hit a **Super Finisher** — a bigger version that needs a specific setup (for example: opponent on the top rope, or running at them in the corner). Finishers are position-dependent: the same finisher slot can hold different moves for different positions.
- **2K26:** The slot model expands to **5 Signature slots + 5 Finisher slots** (any move — strike or grapple, any position — can fill a slot). Signatures and Finishers run on **two independent meters** with different inputs, instead of one shared meter.
- Signatures are the "bread and butter" big moves; finishers are the match-enders. Both are picked from the same move catalogue as everything else.

### Paybacks: the comeback abilities

Paybacks are special one-shot abilities you assign in the moveset editor — up to 2 per wrestler, and you can switch which one is "primary" mid-match. The official manual lists 19 of them:

| Payback | What it does |
|---|---|
| Blackout | Teleport behind your opponent |
| Comeback | Your strikes do extra damage for a short time |
| Low Blow | Slow them down with a low blow (risk of disqualification) |
| Move Thief | Use your opponent's own finisher against them |
| Run-In | Call an ally to ringside |
| Poison Mist | Spray mist in their eyes (risk of disqualification) |
| Power of the Punch | Brass knuckles (risk of disqualification) |
| Resiliency | Escape a pin, submission, or elimination easily |
| Iron Jaw | Instantly clear stun |
| Rage | Instantly fill your Finisher meter |
| Fireball | Throw a fireball (risk of disqualification) |
| Soul Siphon | Drain their health into yours (risk of disqualification) |
| Paparazzi | Summon photographers to distract them |
| Freeze | Shock and confuse them |
| Powder | Throw powder in their face |
| Adrenaline Rush | Get up fired up with armor and speed/stat boosts |
| Bully | Intimidate the referee into a fast count on your next pin |
| Dirty Breaker | Instantly reverse their next attack |
| Ref Bump | Knock the referee out of action for a while |

### AI settings: how the computer uses your moveset (2K25, new)

When the computer controls a wrestler, 2K25 lets you tune **how and when** it uses each move. Every move assignment has three settings:
- **Priority** — how likely the AI is to pick this move at all ("Preferred" = use it a lot).
- **Repetition** — how soon the AI will use the same move again.
- **Timing** — which part of the match the move belongs to (early, middle, late).

These settings cover **150+ moveset slots** (including springboards, dives, submissions) and travel with the moveset when it's shared through Community Creations.

### How the in-game Create-a-Moveset editor works, step by step

1. **Pick a starting point.** Choose a base moveset from an archetype (high-flyer, powerhouse, technical, brawler) or import a moveset from another wrestler.
2. **Work through the categories, one situation at a time.** The editor is organized by category: strikes, grapples, ground, corner, top rope, running, dives, submissions, taunts, combos, signatures, finishers, paybacks. You pick a slot, browse the move catalogue, and assign a move.
3. **Set the combos.** Assign the 30 combo chains and their enders.
4. **Set signatures and finishers.** Pick up to 5 signatures and up to 5 finishers (2K26), each tied to a position.
5. **Set paybacks and attributes.** Pick up to 2 paybacks, and set the wrestler's attributes (strength, speed, etc. — attributes are edited in the same place).
6. **Tune the AI settings.** For each move, set Priority / Repetition / Timing so the computer uses the moveset the way the character would.
7. **Save and share.** Movesets save with the wrestler and can be uploaded to Community Creations.

### The move catalogue

The catalogue is the master list every moveset pulls from. 2K26 added **198 new moves** to it. Catalogue entries are typed: Strike, Grapple, Aerial/Dive, Ground/Sub, Taunt. Moves are named after real wrestling moves (suplexes, DDTs, frog splashes, etc.) and many are numbered variants (e.g., "Diving Body Splash 9" is the ninth version of that splash).

### What the match itself tracks (the in-match systems the moveset feeds)

From the official manual's Game Screen section — the HUD shows 10 things:
1. **Signature / Finisher prompt** — when one is available.
2. **Finisher Meter** — 3 stocks; spend 1 for a finisher, all 3 for a super finisher.
3. **Limb Damage** — body parts change color from yellow to orange to red as they take damage; damaged limbs are easier to submit.
4. **Vitality** — health that recharges after a few seconds without taking damage.
5. **Special Meter** — fills up; a full meter lets you do a Signature. If it's higher than your Vitality, you can spend it on a Payback instead.
6. **Payback** — shows your primary payback and when it's ready.
7. **Stamina** — attacks and movement cost stamina; empty stamina blocks some actions.
8. **Cooldown** — timer showing when you'll get up after being knocked down.
9. **Danger** — in KO matches, warns you when you're close to being knocked out.
10. **Managers** — each manager in the match gets their own vitality bar.

Other in-match systems: chain wrestling at the start of a match (a short back-and-forth grapple sequence), a submission mini-game, trading blows (a one-per-match strike exchange), reversals (counter an attack by pressing the button matching its type — light, heavy, or grab), and a stamina system that rewards pacing.

---

## 2. Menus, UI, and layout — how 2K's screens are put together

### The main menu (2K25)

- **One big piece of art fills the screen** — a superstar (Roman Reigns on the cover art, CM Punk in early screenshots) in a dramatic pose, over a dark background with blurred red graphics.
- **The game logo sits top-left.**
- **The modes are two rows of rectangular tiles along the bottom of the screen**, each with a wrestler thumbnail: PLAY, MyRISE, SHOWCASE, THE ISLAND, MyFACTION, UNIVERSE, MyGM.
- **Options live behind a tab switcher at the top-left** — not a tile on the main row.
- The look is broadcast-style: dark, red-accented, big photography, clean type. It reads like a TV show package, not a settings screen.

### The mode list (what each tile opens)

- **PLAY** — quick matches. Pick a match type first, then participants, then arena, championship, and rules.
- **MyRISE** — career story mode. One multi-gender storyline in 2K25 (infiltrate NXT and take over WWE), with branching choices, ally storylines, brawl environments, and unlockables.
- **SHOWCASE** — relive a real wrestler's (or family's) historic matches, mixed with real documentary footage. 2K25 follows The Bloodline, hosted by Paul Heyman, including "what if" alternate outcomes.
- **THE ISLAND** — an open WWE-themed world (built by the NBA 2K City team). Quests, challenges, live events, and a customizable MySUPERSTAR, working to become Roman Reigns' second-in-command.
- **MyFACTION** — card-collecting mode. Build a faction from cards, play solo or online ranked/casual, with a non-linear World Tour map and Faction Wars.
- **UNIVERSE** — the sandbox booking mode. Run your own shows, rivalries, and pay-per-views. 2K25 brought back Promos (multiple types, branching choices, new cutscenes) and a new calendar that lets you book multiple shows on the same day.
- **MyGM** — be the general manager. Draft a roster, run weekly shows across multi-week seasons, up to 4 players online, cross-brand premium live events.

### Match setup flow (2K25 reorganized this)

1. **Pick the match type first** (2K25 changed the order — older games picked wrestlers first). Up to 8 wrestlers in the ring at once.
2. **Pick the number of participants**, then the wrestlers.
3. **Pick the arena** (from the full arena list or a custom arena).
4. **Pick the championship** on the line (if any).
5. **Set match rules** — or load a saved Custom Match type.
6. **Set the weapon wheel** — 6 slots, pick which weapons are hidden under the ring.

### Character select

- A long scrolling list of every wrestler (hundreds), with filters but no sorting. Picking someone and changing your mind kicks you back to the top of the unfiltered list — this is the most complained-about part of 2K25's UI.
- Managers are picked inside the participant slot boxes (small portraits), not on their own screen.

### The Creations hub (where all the editors live)

One hub, twelve editors plus sharing. Full list in Section 3 below. The hub is reached from the main menu (via the tab switcher / Creations tile depending on version).

### What makes it feel "industry standard"

From the sources, the pattern is consistent:
- **One look everywhere:** dark backgrounds, red accents, big photography, the same tile-and-list language on every screen.
- **Art first, menus second:** the main menu is mostly a superstar photo; the tiles are small and sit at the bottom.
- **Editors are organized by category, not by one long list:** every creator breaks its options into named sections with a live preview of the wrestler/arena/belt on screen the whole time.
- **Everything is shareable:** Community Creations is built into the hub, so anything you make can be uploaded and anything anyone else made can be downloaded by creator name or tag.
- **The match HUD is minimal and consistent:** ten small indicators, all in the same visual language, none of them shouting.

**Honest note:** 2K25's menu redesign drew real criticism from players — more scrolling than older games, the linear character list, tiny manager portraits. Copy the structure and the look, not the flaws.

---

## 3. The creation suite — the full feature list

From the official WWE 2K25 manual, plus guides and patch notes. Twelve creators plus sharing:

### Custom Superstar (Create-a-Wrestler / CAW)

The big one. Step by step:
1. **Gender** (male / female), then start from scratch, from a template, or from a **face scan** — upload a photo and the game maps the face onto the model (manual tweaks usually needed after).
2. **Face:** sliders for jawline, nose shape, eye shape and color, and more. Facial hair styles (beard, goatee, mustache, stubble) with color.
3. **Body:** sliders for shoulder width, chest, arms (upper/lower separately in 2K26), stomach, waist, leg length, and overall build. Preset body types (lean / muscular / heavy). **Height and weight** affect how the wrestler moves and how moves look on them. Muscle definition slider. Skin tone.
4. **Hair:** big style library (long locks, undercuts, etc.). **2K26 adds two-tone hair** — two colors at once, with a blend point and sharpness control.
5. **Attire:** pick a base outfit (singlet, tights, jacket...), then add belts, gloves, boots, masks, accessories. **Layers are the key system:** each attire is built from stacked layers (decals, logos, patterns, trim), each with its own color, placement, and opacity. **2K26 layer counts:** 40 layers for head/body, 60 layers for each attire — and there are 4 attire slots (Ring 1, Ring 2, Entrance 1, Entrance 2), so 240 attire layers total. Before 2K26, all 60 layers were shared across the whole wrestler.
6. **Tattoos:** a tattoo editor — design tattoos and place them anywhere on the body.
7. **Entrance gear:** a separate outfit worn only for the entrance.
8. **Moveset, entrance, victory:** assigned in the same creator (they link out to the other editors).
9. **Personality:** sliders for arrogance, fearlessness, aggressiveness; a catchphrase; walking style; reactions to winning/losing and to damage.
10. **Attributes and paybacks:** set in the moveset editor (see Section 1).
11. **Slots:** 200+ CAW slots in 2K26 (increased from earlier games).

### Custom Move-Set

Everything in Section 1: the full slot-by-slot moveset editor, combos, signatures, finishers, paybacks, attributes, AI settings. Works for roster wrestlers and created wrestlers alike.

### Custom Entrance

- **Motions:** entrance walk and in-ring motions, picked from a library (including wrestler-specific ones like "Cody Rhodes 3"). Tag team and trio entrances, Money in the Bank motions, and championship/title motions.
- **Music:** pick from the game's theme library or upload your own file.
- **Movies (video screens):** Titantron movie, banner movie, stage and ramp visuals, apron movie, ring post movies, barricade movies, and extra movie displays.
- **Pyro and lighting:** pyro effects (fire, smoke, sparks) with color, timing, and duration; lighting colors and intensity; screen effects.
- **Camera angles:** set the camera positions for the entrance.
- **Templates:** one click assigns a matching set of tron + music + motion (e.g., the DX template gives you the DX tron, music, and entrance together).

### Custom Victory

- Victory scenes for singles, tag teams, and trios — the celebration after winning.
- Crowd reactions: set the crowd to cheer or boo.
- Victory music and victory motions.

### Custom Arena

- **Stage parts:** place stage pieces and images wherever you like.
- **Ring:** ring mat, apron, and ring posts — LED ringposts can be customized individually. Announcer tables with separate covers and bases.
- **Barricades:** including images on the barricade corners.
- **Lighting:** arena lighting and the lighting rig, with colors and intensity.
- **Venue features:** extra venue dressing you can toggle on/off from any screen.
- **Templates:** start from a preset arena and change it.
- **Images/logos:** upload your own logos and graphics for the stage, mat, apron, and screens.
- Custom arenas can be used in Exhibition, Universe, and MyRISE.

### Custom Championship

- Strap, front plate, and side plates — each customizable. Title name and information, nameplate.

### Custom Show

- Plan your own weekly show: name, music, locations, bumper movies, graphics. Use it in Play and Universe modes.

### Custom Money In The Bank

- Your own version of the briefcase: colors, materials, logos, and which championship it goes with.

### Custom Video

- Make videos that play on the Titantron during entrances and victories.

### Custom Image

- Group uploaded images together and use the group across the other creators (this is the logo-upload system that powers custom logos on attire, arenas, and signs).

### Custom Signs

- Create crowd signs, including with your own uploaded logos.

### Custom Matches

- Build your own match types: match rules, which weapons are hidden under the ring, win conditions. Save them as custom match types for Exhibition and Universe.

### Community Creations

- Upload your creations and download anyone else's — superstars, arenas, championships, entrances, movesets, shows, and more. Search by creator name or tag. This is the sharing backbone for the whole suite.

---

## 4. The file side — how the modding community pulls these things out

*Brief — this is prep for the download phase, when the game files are on the Oracle VM. WWE 2K25 is roughly 80–90 GB.*

### What file holds what

| File / container | What's inside it |
|---|---|
| `.pac` archives | The game's packed files (2K19–2K23 era). Character models, textures, arenas, and more live inside these. Compressed with Oodle or ZLIB. |
| `.cak` archives | The newer packed format (2K22 and up). 2K25/2K26 keep their big baked files here (e.g., `bakedfile100.cak`). |
| `chXXXXX.pac` | One wrestler's model. Two versions per wrestler: one for the entrance, one for the ring (e.g., `ch15202.pac` and `ch15204.pac`). |
| `.pofo` | Wrestler info: name, height, weight, attributes, and all the character data. |
| `.moveset` | The full moveset: finishers, signatures, grapples, taunts, combos — everything from Section 1. |
| `.team_info` | Tag team data. |
| `.attire_names` | The names of a wrestler's attires. |
| `.match` | Match rules data. |
| Save files (Steam userdata folder) | Your created wrestlers, arenas, and other creations live in the save, not in the game install. |

### The tools

| Tool | Who makes it | What it does |
|---|---|---|
| **ARC Tool** (Grix) | Community | The main archive tool. Opens, extracts, and rebuilds `.pac` files of every known version. Handles Oodle and ZLIB compression. Can mass-extract whole folders and pull textures out with automatic names. |
| **CakeTools** (HanleysFramer) | Community | View, import, and extract WWE 2K22–2K23 files. Required for making file changes in those games. |
| **Cake Hook + Cake View** | Community | The 2K25 modding pair. Cake Hook loads mods into the game; Cake View sets up mod folders and "bakes" them into `.cak` files the game reads. |
| **Data Editor** (Caveman) | Community, free | A windowed editor for `.pofo`, `.moveset`, `.team_info`, and `.attire_names` files. Create, edit, and save them; includes template files from the games. |
| **Custom Character Tools / CCT** (TheVisitorX) | Community | Installs POFO, MOVESET, and PAC files into the game by slot number. The installer that goes with Data Editor. |
| **WrestleMINUS** (Pozzum) | Community | Opens PAC, SHDC, and BIN files for 2K19–2K20, including Oodle decompression. |
| **X-Packer** (Tekken57) | Commercial (paid) | Extracts and injects files into PAC, PACH, HSPC, and SDHC archives; compresses with ZLIB/Oodle. Also edits save files. The long-running paid tool of the scene. |
| **Aurora Forge** | Community | A portable all-in-one modding workspace. Its CAK Foundry browses, extracts, rebuilds, and verifies 2K26 `.cak` archives; also does texture conversion and 2K19/2K20 archive work. |

### The basic extraction flow (for later)

1. Download the game on the Oracle VM (Steam, in pieces — the game is ~80–90 GB).
2. Open the `.pac` / `.cak` archives with ARC Tool (or Aurora Forge for 2K26) and pull out what Bannon needs: CAW parts, textures, arenas, moveset data.
3. Open `.pofo` / `.moveset` files with Data Editor to read the wrestler info and moveset slot data.
4. Convert what comes out into Bannon's formats (models → GLB, textures → the game's texture pipeline, moveset data → Bannon's MOVESET_DB).

---

## 5. Bannon today — what's already in the repo vs what's new here

Bannon's own docs (read 2026-11-18): `docs/2K26_caw_moveset_gaps.md`, `docs/CREATION_SUITE.md`, and the Creation Suite section of `MANIFEST.md`.

### Already documented in the repo (don't redo this)

- **2K26 CAW feature list** — the gap doc already covers body morphing, two-tone hair (already shipped in Bannon), 60-layer attires (gap), face scan (partial — image-to-3D seed wired), facial hair (gap), skin detail (partial), CAW slots (Bannon's tiny DNA payload beats 2K's slot cap), and the missing in-CAW moveset editor.
- **Moveset library structure** — MOVESET_DB with categories (strike/grapple/ground/aerial…), position-dependent finishers, a signature→finisher bank, a chain-move flag, and per-style seeds.
- **The v127 MOVE LIBRARY editor** — organizes moves by position (standing / grapple front / grapple back / ground / corner / top rope / running) and enforces the 2K26 slot model of 5 signatures + 5 finishers with a live counter.
- **Creation Suite framework** — drop in a GLB/FBX model, auto-rig it (offline tool), attach it to a character; build a character from a procedural or MDickie base; moveset editor and Dive Lab live; entrance editor queued (music already wired).
- **MANIFEST architecture** — a creation-item registry (DataTable of meshes, unlock states, categories, slot limits), bone-scaling bindings (head, neck, shoulders, chest, waist, arms, legs), and stacked facepaint/makeup/masks/accessories.
- **Model fidelity plan** — real eyeball meshes (shipped), 1024px skin, hair cards, joint crease rings, cloth wrinkles, and the authored 40–80k base GLB endgame.

### New from this research (not in the repo docs)

1. **The full moveset slot inventory by situation** — the exact categories 2K uses (standing light/heavy with directional variants, running strikes, grapple front/back light/heavy, corner, ground face-up/face-down, rope/apron, springboard, top rope, barricade dives, four carry positions, drag, Irish Whip, leverage pins, working holds, dirty moves, showmanship, comeback sequences, three taunt types). The repo has position headers; this is the full slot list to fill them with.
2. **30 combos per wrestler + combo ender types** — the repo's chain flag is the seed; 2K's system is 30 named chains with seven ender types.
3. **AI Settings per move (Priority / Repetition / Timing)** — a 2K25 feature covering 150+ slots. Not mentioned anywhere in Bannon's docs. This is how 2K makes the computer wrestle in character.
4. **The 2K25 finisher/super finisher mechanics** — 3-stock meter, momentum + signature gate, position-specific super finishers. The repo covers 2K26's 5+5 slots but not 2K25's meter flow.
5. **The full Paybacks list (19 named abilities) + the 2-payback toggle** — not in the repo docs at all.
6. **The full 12-creator hub** — the repo covers superstar, moveset, and entrance. Missing from Bannon's docs: Custom Show, Custom Money In The Bank, Custom Video, Custom Image, Custom Signs, Custom Matches, and the Community Creations sharing model.
7. **The main menu structure and match-setup flow** — big-art tiles along the bottom, tab switcher for options, match type first then participants, 6-slot weapon wheel. The repo doesn't document 2K's menu flow.
8. **The in-match HUD layout** — the ten indicators (finisher meter, limb damage colors, vitality, special meter, payback, stamina, cooldown, danger, managers). The repo doesn't document 2K's HUD.
9. **The CAW step-by-step flow + exact 2K26 layer counts** — body 40, each attire 60, four attire slots. The repo says "60-layer" but doesn't break out the per-slot counts.
10. **Entrance and arena detail** — movies on every surface (Titantron, banner, stage, ramp, apron, ring posts, barricades), templates, tag/trio/MITB/title motions; LED ringposts, announcer table parts, venue features toggle.
11. **The file map** — what POFO / MOVESET / TEAM_INFO / ATTIRE_NAMES each hold, the `chXXXXX.pac` naming, CAK archives, and which tool does what (ARC Tool, CakeTools, Cake Hook/View, Data Editor, CCT, X-Packer, Aurora Forge).

### Suggested build order (matching the repo's "work top-down" note)

1. **Moveset slot inventory** — fill the existing MOVE LIBRARY editor with 2K's full slot list (item 1 above) and the 30-combo system (item 2).
2. **Two-meter sig/finisher split + paybacks** — split Bannon's single bank into 2K26's two independent meters; add the payback system (items 4–5).
3. **AI settings per move** — Priority / Repetition / Timing on every slot (item 3). This is what makes computer-controlled wrestlers feel like the character.
4. **Entrance editor** — already queued in the repo; build it to the 2K spec in Section 3 (motions, movies on every surface, pyro, lighting, templates).
5. **Menu/UI pass** — main menu tiles + art-first layout, match-setup flow, HUD layout (items 7–8).
6. **The remaining creators** — arena (already partially in the repo's sights), championship, show, matches, signs, video, image (item 6).
7. **Content pull** — once the Steam downloads land on the Oracle VM, extract CAW parts, textures, arenas, and moveset data with the tools in Section 4.

---

## Sources

- WWE 2K25 official online manual (2K / Visual Concepts) — controls, game screen, creations, paybacks: https://cdn.2k.com/wwe/wwe-2k25/manuals/ps5/2KSWIN_WWE2K25_PS5_Online_Manual_ENG.pdf
- WWE 2K26 Creation Suite Upgrades — body morphing + 60-layer attires (Operation Sports, Feb 2026): https://www.operationsports.com/wwe-2k26-creation-suite-upgrades-add-body-morphing-and-60-layer-attires/
- WWE 2K26 Adds Over 195 New Moves to Its Create-a-Moveset Catalogue (Operation Sports, Feb 2026): https://www.operationsports.com/wwe-2k26-adds-over-195-new-moves-to-its-create-a-moveset-catalogue/
- Custom Wrestler Creation Guide for WWE 2K26 (eslamgaming, June 2026): https://www.eslamgaming.com/2026/06/custom-wrestler-creation-guide-for-wwe-2k26.html
- WWE 2K25 Ringside Report — Gameplay Updates (2K, via games-manuals.com): AI settings for movesets, chain wrestling, barricade interactions
- WWE 2K25 Controls Scheme (The SmackDown Hotel): https://www.thesmackdownhotel.com/news/wwe2k25/wwe-2k25-controls-scheme-full-guide-for-ps5-xbox-ps4
- WWE 2K25 Match Types: Full List, Custom Rules & Weapons (The SmackDown Hotel): https://www.thesmackdownhotel.com/news/wwe2k25/wwe-2k25-match-types-full-list-custom-rules-weapons
- Hype/DC: WWE 2K25 AI Moveset Settings Guide (Steam Community): https://steamcommunity.com/sharedfiles/filedetails/?id=3472834342
- How to Perform Finishers & Super Finishers in WWE 2K25 (Yardbarker)
- WWE 2K25 Patch Notes 1.07 (2K Support): Create-an-Arena and Create-a-Superstar fixes: https://support.wwe2k.com/hc/en-us/articles/40180865309203-WWE-2K25-Patch-Notes-1-07
- Pro Wrestling Mods wiki — Data / Tools & Scripts (ARC Tool, CakeTools, Data Editor, WrestleMINUS, X-Packer): https://wiki.prowrestlingmods.io/link/9
- Pro Wrestling Mods wiki — Introduction to File Types (POFO, MOVESET, BIN): https://wiki.prowrestlingmods.io/link/7
- Installing Your First Character Mod (Pro Wrestling Mods wiki, 2K19): https://www.prowrestlingmods.io/wiki/wwe-2k19/installing-your-first-character-mod
- Data Editor for WWE 2K17 (SmackTalks): https://smacktalks.org/forums/topic/65473-data-editor-for-wwe-2k17/
- WWE 2K25 main menu screenshots (Instagram / Facebook, Feb 2025) and Steam community discussion of the 2K25 menu redesign
- Bannon repo (read-only): `docs/2K26_caw_moveset_gaps.md`, `docs/CREATION_SUITE.md`, `MANIFEST.md` (Creation Suite section)

### Confidence notes

- The official manual, Operation Sports, Ringside Reports, and the SmackDown Hotel are the strongest sources here — the manual especially, since it's 2K's own document.
- The eslamgaming 2K26 guide is a weaker source (some claims, like per-move damage tuning and a lip-sync editor, aren't corroborated anywhere else). Where it was the only source for a detail, that detail was left out or flagged.
- 2K26's 5-signature / 5-finisher slot model is sourced from Bannon's own gap doc plus the eslamgaming guide; 2K25's 3-stock finisher meter is sourced from the official manual and the finisher guide.
- The Pro Wrestling Mods wiki pages render as JavaScript shells, so their content was taken from search-indexed snippets and the companion prowrestlingmods.io guides, which rendered in full.
