# Bannon — Hair-Growth PHYSICS Sources: RDR2 + Witcher 3 + GTA 6

**Date:** 2026-11-22. **Lane:** research + pull. **Rule:** real sources only (web search + files in hand). Nothing invented. Anything not verified is marked UNVERIFIED / documented-only / not in hand.

## 0. HEADLINE CORRECTION — read this first

The task premise ("GTA 6 has hair growth physics") is **half wrong, and the wrong half matters**:

- **GTA 6 has hair PHYSICS (strand simulation) — YES**, confirmed in trailers / Extended Look / Digital Foundry analysis.
- **GTA 6 has hair/beard GROWTH over time — NO.** Rockstar North head of development Rob Nelson confirmed in Aug 2026 previews (to Davy Jones and to TGG) that growth was considered and cut: realism vs customizability, and GTA 6 chose customizability. Post-launch guides (game released Nov 19, 2026; this lane ran Nov 22, 2026) agree: hair never grows on its own; safehouse mirror is reductive-only; salons give any style instantly.
- **Pre-release wiki pages that listed "hair/beard growth" as a confirmed GTA 6 feature were wrong** — they were extrapolating from trailer shots of Jason/Lucia in different looks (different scenes, different styles, not growth). TheGamesWiki character-customization page still carries that stale pre-release claim alongside the post-launch correction. Do NOT cite the pre-release claim.
- So the three-source set is really: **RDR2 = growth (the model), Witcher 3 = growth, beard-only (the simpler model), GTA 6 = strand physics with NO growth (the rendering/physics model + the negative control for growth).** Bannon's growth system itself must therefore be Bannon-original, built on the RDR2/Witcher numbers below — there is no GTA 6 growth table to copy, because none exists.

## 1. Red Dead Redemption 2 — hair + beard growth (the gold standard)

### Status: DOCUMENTED-ONLY. No RDR2 code or files in hand.
- Workspace search 2026-11-22: **zero RDR2 files** — no .rpf archives, no game scripts, no extracted RDR2 assets, no RDR2 strings anywhere in ~/workspace. Prior lane (bannon-hair-growth-research.md §4) likewise had no RDR2 files in hand. All numbers below are from public guides, cross-checked across 4+ independent sources that agree.
- What would be needed to go beyond documented-only: a PC copy of RDR2 + RPF extraction (OpenIV / Lenny's Mod Loader tooling) + the game's hair-length tables. **Blocked: no RDR2 copy, no RPF tooling, and no owner go-ahead to acquire either.** Nothing in this lane invents file paths or table names for RDR2 internals.

### Growth model
- Both head hair and beard grow on **in-game time**, tracked **separately**, with no button to press. Applies to Arthur and later John (John's hair grows left-parted; Arthur's right-parted). Growth starts in Chapter 2.
- **Stages:** head hair max **level 7**; beard max **level 10**. Both grow naturally only to **level 7**; past that, natural growth stops and Hair Tonic is required for beard levels 8, 9, 10. (Some guides say "10 stages" for both — GameFAQs-verified correction: hair caps at 7 even with tonic, only the beard reaches 10. The "10 stages" phrasing counts the bald / extra-clean-shaven base states.)
- **Rate — in-game days per stage (stages 1→7): 2, 2, 4, 8, 12, 20, 20.** Growth SLOWS as hair gets longer; early stages come in days, late stages in weeks. Total natural growth to level 7 ≈ 68 in-game days.
- **Rate — real-time hours per stage without tonic (NeoSeeker): 1.6, 1.6, 3.2, 6.4, 9.6, 16, 16, 12.8, 12.8, 20.8 hrs** (stages 1–10).
- **Beard levels 8 and 9 take roughly 2 in-game weeks each** with one tonic dose; **level 10 takes roughly 3 in-game weeks**. Total to max beard is measured in in-game months of play.
- **Growth is applied at screen fades, not live:** only **one increment per fade** — sleeping, fast travel, respawning, cutscenes, chapter changes. Hair does not visibly lengthen in real time on screen. Deliberate design choice (avoids popping meshes mid-play). Bannon equivalent: apply at match end / show end / sleep — never live mid-match.
- **Natural beard stall:** beard stops growing on its own at **stage 6** per GamerTweak ("your beard will stop growing on its own at stage 6"); other guides phrase the cap as level 7 for both hair and beard. The two phrasings differ by whether the stall is counted at 6 or 7 — **treat "stalls at 6–7, tonic required beyond" as the verified shape; the exact 6-vs-7 boundary is UNVERIFIED** and does not change the Bannon design (natural cap below max + tonic to push past it).

### Hair Tonic (the accelerator)
- **$3.75 a bottle** at general stores (shelf or catalog) or found as loot in the world. In the satchel under **Kit** items (not Tonics tab). Available from Chapter 2 (Horseshoe Overlook).
- **One dose doubles growth rate (×2); two doses ×4; three doses ×8.** Effects stack; the boost lasts up to two stages / ends once the next length is reached.
- Practical rule: stacking 3 doses is mostly wasted before length 5 (stages are short anyway); from length 5 on, stacking saves real time.
- No limit on how often tonic can be used.

### Pomade (second, shorter timer)
- Slicks hair back; works with any style except shaven/bald. **Barber-applied pomade lasts 5 in-game days; self-applied lasts 2 in-game days.** A timed cosmetic buff with a visible expiry, layered on the growth timer. **$1.00** at the barber.

### Barber
- **3 barbers:** Valentine (inside the saloon), Saint Denis (north half), Blackwater (south; bounty-locked for most of Arthur's story). All offer the full menu. Also: beard can be trimmed **free at the camp shaving kit** (by the bed) — mustache, chin and sideburns separately. Head hair can ONLY be cut at a barber.
- **Prices (single-player, GameFAQs shop list): $0.25–$1.50 per service.** Examples: Clean Shaven $0.25, Natural mustache $0.25, trim Chin/Chops/Mustache $0.25 each, trim All Facial Hair $0.50, trim Hair $1.00, most named styles $0.50–$1.50 (e.g. Brigadier $1.50, Presidential $1.50, Picador $1.50, Verdi $1.50; Goatee $0.75, Dundreary $1.25, Left Parted $0.75, Left Parted Fade $1.25, Pomade $1.00).
- **Length gates:** a style needing longer hair stays greyed out until grown — cutting too far locks you out of styles until it regrows. Length and style are independent axes.
- **Head-hair styles (10):** Left Parted, Left Parted Fade, Middle Parted, Middle Parted Fade, Right Parted, Right Parted Fade, Swept Back, Swept Back Fade (each 7 lengths); Buzzed (2 lengths); Bald.
- **Facial-hair styles (separate mustache / chin / sideburn zones):** Full beards — Extra Clean Shaven (unlocked in Saint Denis mission "A Fine Night of Debauchery"), Clean Shaven, Flying Fork (6 lengths), The English (7), Maltese (7), Burnside (6), Soup-Saviour (9), Goatee (7), The Josiah (7), Leg O'Mutton (9), Pennant (9), Apron (9), French Fork (6), Forked Spartan (9), Dundreary (6), Spartan (8), Presidential (9), Brigadier (7), Verdi (5), Picador (7), Forked Dutchman (7). Mustaches — Natural (9), Pencil (9), Handlebar (7). Chin — Natural (9), Double Fork Chin (9). Sideburns — Natural (9), Dundreary Sideburns (9).
- **Gameplay effect:** changing look drastically can help in wanted areas (NPC recognition) — cosmetic identity with a soft stealth payoff, not stats.
- **Red Dead Online is different: no growth at all** — buy a style at any barber and it applies instantly. Online and Story are two different persistence models for the same assets.
- **Storage/persistence:** hair length (per zone) + style + pomade timer are part of the single-player save; they persist across the whole story, chapters, and into the John epilogue (John inherits his own growth state).

### What Bannon can use (from RDR2)
- Separate head-hair and beard timers; separate mustache/chin/sideburn zones for trims.
- Decelerating curve (2,2,4,8,12,20,20 days) + natural cap below max + consumable accelerator (×2/×4/×8) to push past it.
- Growth applied at natural breaks, one stage per break.
- Length-gated styles; free self-trim vs paid full service (two tiers); pomade as a short timed buff (5d barber / 2d self).
- Modes split: persistent modes grow; quick-play/exhibition can be instant-pick.

## 2. The Witcher 3: Wild Hunt — beard growth only (the simpler model)

### Status: DOCUMENTED-ONLY. No Witcher 3 code or files in hand.
- Workspace search 2026-11-22: **zero Witcher 3 files** — no .bundle archives, no REDengine scripts, no .redfur beard files, no Witcher 3 strings. All numbers below are from public sources: CDPR statements (2015), community guides, and mod documentation that builds on the vanilla cycle.
- What would be needed to go beyond documented-only: a PC copy of Witcher 3 + modding tools (Witcher 3 Mod Manager / wcc_lite / QuickBMS) to inspect the beard-stage files. **Blocked: no Witcher 3 copy and no modding tooling in hand.** The debug-console commands below (`setbeard`, `blockbeard`) are documented community commands, not verified in hand.

### Growth model
- **Beard only. Head hair does NOT grow** — it only changes at a barber.
- **Stages (vanilla):** 0 shaved → 1 stubble → 2 short beard (~4 cm) → 3 short full beard (~5.5 cm) → 4 full beard (~7 cm at the chin). Guides variously describe it as 3 visible stages after the shave (stubble, short, full) or 5 stages including shaved; the 0–4 count with cm lengths comes from the Beardmo mod doc, which builds on the vanilla cycle. **The 9-stage count (0–8) in the Beard Growth Lock mod is a mod extension, not vanilla** — vanilla max is stage 4 / ~7 cm.
- **Rate: ~4 in-game days per stage** (Beardmo doc: "each stage takes 4 in-game days, the same as vanilla"). So shaved → full beard ≈ 16 in-game days. **Caveat: the 4-days rate is from the mod doc's "same as vanilla" claim, not a CDPR-confirmed number** — treat as best-available, not CDPR-confirmed. CDPR itself only said "the beard grows as time passes and when Geralt moves between locations" and "the longest is really long but it's not Gandalf-long" (Michał Platkow-Gilewski, comms chief, via Eurogamer, March 2015).
- Growth advances while playing normally **and while meditating** (meditation skips in-game days, so it advances the beard). Also advances on fast travel / location changes. Implementation-wise the game swaps in a different beard mesh per stage at load points — it does not morph live.
- **Known bug (documented, HairWorks):** with Nvidia HairWorks on, beard stages could display out of order / jump (stage 2 visually identical to stage 4, 1→4→3→4 sequences). CDPR patch 1.20 fixed the "no change in appearance between HairWorks 3-day beard (stage 2) and full beard (stage 4)" issue. Lesson for Bannon: verify each stage is visually distinct; a stage table is useless if two stages render identically.
- **Physics:** vanilla beards are largely static meshes; the HairWorks beard moves with wind. The Beardmo mod (8 stages, up to ~24 cm chest-length) adds: stages 2–3 hold shape, stages 4–8 hang and sway in wind, stages 4–8 rest on chest/armour instead of clipping through (body collision). That mod is the clearest public proof that **longer beard = more physics** (sway + collision) is a workable design rule.

### Barber
- **Locations (base game):** Claywich (Velen, only barber in Velen proper — appears after rescuing him from rebels); Oxenfurt (city centre, just south of The Alchemy); Novigrad ×2 (The Bits, near Oxenfurt gate — drunken barber who claims half price but still charges 10; Gildorf, near St. Gregory's Bridge); Skellige ×2 (Sjusta, clothing merchant at Kaer Trolde Harbor; Svorlag village). **Toussaint (Blood and Wine DLC):** Jean-Louis Ludovic ("A Cut Above", Beauclair — unlocks after quest "Of Sheers and a Witcher I Sing", gives the Queen's Pageboy cut), Tourney Grounds barber, Basane Farm barber. Plus a one-off Imperial Barber (Cledwyn, Royal Palace Vizima) available only before the meeting with Emperor Emhyr.
- **Prices: haircut 10 crowns, beard 5 crowns; doubled in Toussaint (20 / 10).** Same menu at every barber. No preview — you pay to see the result.
- **Hair styles (6 standard + 1 unlockable):** "Loosely gathered, tied behind the head" (default), "Shaved except for a ponytail", "Long and loose", "Loose, not too long", "Shaved on the sides, short on top, and a ponytail", "The elven rebel cut", plus "The Queen's Pageboy" (Ludovic only, post-quest).
- **Beard styles (5):** clean shaven; full beard trimmed short; bushy goatee + short mustache; friendly mutton chops; mustache + soul patch. (Blood and Wine adds further named variants in some listings — sideburns with mustache, mustache with small ducktail — treat the 5-style list as the base-game menu.)

### The freeze-on-style rule (the key design lesson)
- Once the player picks a **specific beard style** (anything other than clean shave / light beard), **growth stops** — the style is frozen in place. A clean shave regrows; a goatee / mutton chops / trimmed full beard never grows out.
- The free **"Beard and Hairstyle" DLC** (1 of 16 free DLC packs) also freezes the chosen look permanently: "when players want a predefined look, it would be weird to require from them to reapply it time after time" (Platkow-Gilewski). Community reports confirm: with the DLC styles applied, growth stops; clean shave and light beard keep growing.
- So Witcher 3 is really two modes: **growth mode** (default, timed stages) and **locked-style mode** (player-chosen, static). Mods formalise this: NoBeardGrowth / Beard Growth Lock let the player pick any of stages 0–8 and hold it; the mod does nothing while a barber style with a design is selected.
- Debug console (documented, not verified in hand): `setbeard(0,1)` … `setbeard(0,4)`, `setbeard(1)` (full beard), `shave`, `blockbeard(true)`.

### What Bannon can use (from Witcher 3)
- The freeze rule: picking a named style locks it; only "Clean Shave" or an explicit "Let It Grow" toggle restarts the timer. This kills the annoyance of re-applying a look.
- Timed discrete stages driven by the in-game clock (4 in-game days/stage is a proven, player-legible cadence), applied at load/meditation-style breaks.
- Barber as a cheap, repeatable service with a flat fee (10 / 5 crowns) and the same menu everywhere.
- Longer beard = more physics (sway + chest collision) — scale physics with length, don't simulate a stubble beard the same as a chest-length one.

## 3. GTA 6 — strand hair PHYSICS, NO growth (correction to the task premise)

### Status: DOCUMENTED-ONLY, and the documentation says NO growth. Nothing in hand.
- **Zero GTA 6 files in hand.** No game files, no extracted assets, no RAGE engine code, no decrypted archives. GTA 6 released **Nov 19, 2026** (per Beebom pre-launch reporting and post-launch guides dated Nov 2026); this lane ran Nov 22, 2026. **Do NOT claim access to unreleased/encrypted GTA 6 files — none exist in this workspace, and no GTA 6 file access was attempted or is available here.** Any "GTA 6 growth table" would be invented; there is none to pull.
- **Blocked (exact blocker, plain words):** GTA 6 is a closed, commercial, console-first Rockstar game with no public modding tools, no public file formats, and no PC release in hand. Its files are encrypted/packaged in Rockstar's proprietary RAGE archive format, there is no OpenIV-style extractor for GTA 6 in hand, and no GTA 6 copy exists in this workspace. The only legitimate sources are Rockstar's own public material and reputable reporting on it.

### What is publicly documented — hair PHYSICS (yes)
- **Strand-based hair rendering/simulation.** Individual strands react independently to character movement, wind, and physics. Trailer 1: Lucia's hair flies up naturally during movement. Trailer 2: her hair blows in the wind, separates into individual locks, glows at the edges in sunlight (translucent fibres), and settles back with weight instead of snapping to one shape. Hair is simulated **root to tip**, each strand a curve that collides with the head, shoulders and other strands, with self-shadowing. Applies to **all characters including NPCs**, not just Jason and Lucia. Also extends to body hair / arm hair, with separate animation layers for hair and clothing.
- **Source tier:** Rockstar's own material — Trailer 1 (Dec 2023), Trailer 2 (May 2025, stated captured entirely in-game on a standard PlayStation 5), and "An Extended Look" (26-minute gameplay presentation, Aug 27, 2026, captured in-game on PS5, 63 new official screenshots). Technical read: Digital Foundry frame-by-frame analysis (ray-traced global illumination/reflections, ~1440p internal, 30 fps on base PS5); the Extended Look confirmed hair simulated root to tip. Rockstar has published **no graphics spec sheet and never named the engine version** ("RAGE 9" is a fan label, not official). Engine is RAGE (Rockstar Advanced Game Engine), same lineage as GTA 5 and RDR2.
- **Cloth + body, same pipeline:** clothing physically moves in wind via cloth simulation; muscle/fat deforms under skin; sweat renders as individual rolling beads; sand/dirt sticks to skin. Over 600,000 animations across GTA 6 (vs ~55,000 in GTA 5), per Rockstar/Extended Look reporting.

### What is publicly documented — hair/beard GROWTH (no)
- **Rockstar's answer, Aug 2026 previews:** Rob Nelson (Head of Development, Rockstar North), asked twice (by Brazilian creator Davy Jones, then by YouTuber TGG): they thought about growth, but it came down to **realism vs customizability** — given the pace of this world, they'd rather you walk into a salon and do whatever you want. **No growth system, no tonics, no waiting.**
- **Post-launch confirmation (Nov 2026 guides):** "No: hair and beards don't grow over time in GTA 6. Jason's and Lucia's hair stays the way you last left it… Days can pass, Jason and Lucia can sleep in the safehouse bed, and the hair you leave them with is the hair they keep."
- **What exists instead — two tiers:**
  1. **Safehouse mirror (reductive only):** cut hair shorter, trim beard down, shave it off. Cannot add length or unlock a new style. Nelson to IGN: "We have some basic cosmetic options in the Safehouse where you can adjust minor things and do some simple stuff to your hair, cut it shorter or shave it off. In the Safehouse, it's only reductive." Same to Famitsu.
  2. **Barbers / salons (additive, instant):** many across Leonida (18 Hair and Beauty Salon locations reported, orange scissors map icons). "Every one of these salons, and there's many of them, has signature hairstyles. They also have the standard ones" (Nelson, IGN). Walk in with a buzzcut, walk out with long flowing hair or a full beard in seconds — the opposite of RDR2, where the barber can only style hair you've already grown. Salons also do dye, makeup and nails for Lucia. **Sara's Unisex Salon** (Ultimate Edition only, $99.99 edition) adds signature salon styles for both Jason and Lucia including facial hair for Jason, plus makeup/nails for Lucia; open from Chapter 1, signature styles from Chapter 2. Pre-order bonus adds two period looks (Jason's "cut and coif of the decade of decadence", Lucia's curls), available at salons from Chapter 3 after picking up the '55 Vapid Stanier.
- **Styles documented:** Jason — short fades and crops through longer styles and mullets; facial hair clean-shaven, stubble with lighter/heavier mustache, or full beard. Lucia — braids, buns, bobs, cornrows, plus wigs. Makeup fades over time and smears/washes off if Lucia gets wet.
- **Gameplay effect (Heat system):** police track what Jason and Lucia look like as well as what they wear; "changing your hair will change your appearance, but the police will still know what you are wearing" (Nelson, IGN). A haircut clears the physical description held by police (per Extended Look previews) — cosmetic identity with a wanted-system payoff, like RDR2's.
- **Why trailers fooled people:** Jason appears clean-shaven in one shot, stubbled in another, bearded in a third; Lucia goes from tight braids to buns to loose flowing hair. Those are different scenes/styles, not growth over time.

### What Bannon can use (from GTA 6)
- **Strand hair as the rendering target:** root-to-tip simulated strands, wind response, shoulder collision, self-shadowing, translucent-fibre edge glow — this is the visual bar for Bannon's long hair/beards, implemented via Unreal Groom (§4), not via Rockstar code (which Bannon does not have and cannot get).
- **The reductive-safehouse + additive-salon split** is a usable two-tier grooming design: free trim-down anywhere, full restyle only at a salon/barber.
- **Haircut-as-disguise:** changing hair clears/changes the police/heat description — Bannon equivalent: a haircut changes crowd/heat recognition.
- **The negative lesson:** Rockstar deliberately cut growth for pace/customizability. Bannon should keep growth because wrestling runs on weekly TV time (growth is visible week to week), but GTA 6 proves the alternative is legitimate — if growth ever feels like friction, the salon-instant model is the fallback.
- **Bannon-original growth design (since no GTA 6 growth table exists):** use the RDR2 curve (2,2,4,8,12,20,20 days; natural cap 7; tonic ×2/×4/×8 to 10) for the timer and the Witcher freeze rule for styles, rendered with GTA 6-style strand physics. That combination is Bannon's own synthesis — label it as such, never as "from GTA 6".

## 4. Other hair / cloth / physics systems (only where a real source or free tier is in hand or publicly documented)

### Unreal Engine — Groom (Bannon's engine; in hand as documentation + free assets, NOT downloaded here)
- **Native since UE 4.24:** strand-based hair/fur rendering and dynamics, full hair shader with multiple scattering, ray-traced shadows, dynamics via **Niagara**. Import via **Alembic (.abc)** from Ornatrix, Yeti, XGen (built-in export support); schema carries width, colour, guide attributes for simulation of interpolated hairs, multiple hair groups via `group_id`. Grooms bind to a Skeletal Mesh (each hair root to the closest triangle) so morph/skin deformation constrains the hair. Strands render as camera-facing thin triangle strips; physically based hair shading; Deep Opacity Maps + runtime voxelization for light through the volume.
- **Free tier in hand (public listings, not downloaded in this lane):** Fab "FREE Sample — MetaHuman Hairstyle Male 11 Groom" ($0, .mhpkg + .abc, works in Unity/Blender/Maya/Houdini too, real-time physics, 400k–800k edges per groom, under 1M edges); Fab "MHC: Wild Wolf Cut" MetaHuman Groom ($0 limited-time community gift, UE 5.7+, Niagara physics); ArtStation "[FREE] Professional MetaHuman Groom — Nomad Wave Undercut" ($0, UE 5.7+, .abc included, Niagara physics). **None of these were downloaded in this lane — "in hand" means publicly listed as free with a download path, not sitting in this workspace.** Blocker to use: download + fit to Bannon's 2K26-derived heads (MetaHuman grooms are built for MetaHuman head shapes, not 2K26 heads) + phone/PWA performance check (400k–800k edges per groom is heavy for a phone).
- **Bannon fit:** Groom + Niagara is the direct implementation path for GTA 6-style strand hair in Bannon (Unreal). Growth stages = swap/scale groom assets per stage (Witcher method: a different beard file per stage), not live morphing.

### Unity — bone-chain hair physics (public, MIT, not downloaded here)
- **Dynamic-Hair-Bone** (GitHub, LoveGraphics, MIT licence): lightweight Verlet-integration + Position Based Dynamics distance constraints, no Rigidbody/Physics dependency, per-chain damping/stiffness/gravity/external force, centralised HairBoneManager, editor gizmos. Install via UPM (`com.lovegraphics.dynamichairbone`). Rig hair as a bone chain in Blender/Maya, import FBX, drag root transforms into Root Bones, simulates in LateUpdate. Inspired by Dynamic Bone / Magica Cloth approaches.
- **Magica Cloth 2 (Bone Cloth):** cloth simulation that controls bones (Transforms); explicitly "ideal for shaking hair with bones built into the mesh in advance"; Line vs Mesh connection modes, colliders, blend weight, culling. **Paid ($25 for Magica Cloth 2 per community listings)** — not free; SPCR Joint Dynamics is the free Unity alternative named in the same listings. **PhysioBrush Demo** (Unity Asset Store, free demo, Jul 2026): paint dynamic physics zones (hair, tails, clothing) directly onto meshes, auto-generates bone hierarchies + skin weights; full version paid, demo is a functional playground.
- **Bannon fit:** only relevant if Bannon ever ships a Unity build; the Verlet/PBD bone-chain approach is the cheap phone-friendly alternative to full strand simulation (a few dozen bone chains vs hundreds of thousands of strands). Not Bannon's current path (Unreal/Groom), but the algorithm (Verlet + distance constraints) is engine-agnostic and could be re-implemented in Bannon's own code.

### Blender — hair dynamics + hair shading (IN HAND in this workspace)
- **Blender 5.0.1 is installed in the workspace** (`~/workspace/_cape-jones-parking-lot-2d/tools/blender-5.0.1-linux-x64/`), including: hair dynamics presets (`5.0/scripts/presets/hair_dynamics/Default.py`), Principled Hair BSDF / Chiang hair shader (`mx_chiang_hair_bsdf`, Cycles `bsdf_principled_hair_chiang.h` / `bsdf_principled_hair_huang.h`), procedural hair node assets (`procedural_hair_node_assets.blend`). This is the only hair-physics tooling actually **in hand on disk** in this lane. It is a DCC authoring tool, not a runtime — use it to author/groom hair that is then exported (Alembic) into Unreal Groom.

### Cascadeur — NOT a hair system
- Cascadeur is an AI-assisted animation tool (physics-based posing/animation). It has no hair-growth or hair-simulation system. Do not cite it as a hair source. Its relevance to Bannon is animation only (see the animation lanes), not this file.

### NVIDIA HairWorks — documented, legacy
- Witcher 3's HairWorks beards: strand-based, wind-reactive, but with the documented stage-ordering bug (§2) and a hard requirement that HairWorks be enabled in graphics options (with it off, modded stages 5–8 fall back to the vanilla full beard). HairWorks is effectively legacy (superseded by Unreal Groom / modern strand systems); cite only as the Witcher 3 implementation detail, not as Bannon's path.

## 5. What is actually IN HAND in this workspace (verified 2026-11-22)

| Item | In hand? | Location / note |
|---|---|---|
| RDR2 game files / code / tables | NO | Zero hits in workspace search; no .rpf, no scripts |
| Witcher 3 game files / code / beard files | NO | Zero hits; no .bundle, no .redfur, no scripts |
| GTA 6 game files / code | NO | Zero hits; no copy, no extractor, no PC release in hand |
| RDR2 / Witcher 3 / GTA 6 growth numbers | DOCUMENTED-ONLY | Public guides + CDPR/Rockstar statements, cited in §§1–3 |
| Bannon hair-growth brick (Bannon-original rules) | YES | `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` + `.test.cjs` (19/19 tests pass) + `bannon-hair-growth-bricks.md` — scalp 1.0 mm/day, beard 1.2 mm/day, 6 hair stages / 6 beard stages, barber, Hair vs Hair, mode persistence |
| Prior hair research (RDR2/Witcher/GTA V/2K26) | YES | `~/workspace/bannon-hair-growth-research.md` (318 lines) + `~/workspace/bannon-hair-growth-hair-vs-hair.md` — this file extends it with GTA 6 + physics tooling; it does not replace it |
| 2K26 hair meshes (static, no growth) | YES | 247 GLBs scanned by `~/workspace/_beard-scan/scan.py`; **0 beard-named meshes** (`BEARD-HIT` count 0); hair exists only as generic `M_Hair` meshes (e.g. Finn Bálor 2019: `M_Hair` 9,001 verts; Big Cass `M_Hair` 1 prim). No beard/mustache/goatee/sideburn mesh names anywhere in the 247 GLBs |
| Blender 5.0.1 hair dynamics + hair shader | YES | `~/workspace/_cape-jones-parking-lot-2d/tools/blender-5.0.1-linux-x64/` — hair_dynamics presets, Chiang/Principled Hair BSDF, procedural hair nodes |
| Unreal Groom docs + free groom listings | DOCUMENTED-ONLY | UE 4.24 tech blog; Fab/ArtStation $0 grooms listed, none downloaded |
| Unity Dynamic-Hair-Bone (MIT) | DOCUMENTED-ONLY | GitHub repo listed, not cloned |
| Magica Cloth 2 | DOCUMENTED-ONLY, PAID | $25; not purchased |

## 6. Bannon-usable synthesis (design only — label as Bannon-original, never as ported)

1. **Timer (RDR2 numbers):** head 0–7, beard 0–10; days/stage 2,2,4,8,12,20,20; natural cap 7; tonic-equivalent consumable ×2/×4/×8 pushes beard to 10 (8–9 ≈ 2 weeks each, 10 ≈ 3 weeks). Apply one stage per natural break (match/show end), never live mid-match.
2. **Freeze rule (Witcher):** picking a named style locks it; only Clean Shave or an explicit "Let It Grow" toggle restarts the timer.
3. **Barber (RDR2 + Witcher + GTA 6 tiers):** free self-trim (trim down only, zones separately) + paid barber/salon (full restyle, length-gated styles, pomade 5d barber / 2d self) + GTA 6's reductive-safehouse idea (trim-down anywhere, add length only at the salon).
4. **Rendering (GTA 6 target, Unreal Groom path):** strand grooms per stage, root-to-tip simulation, wind + shoulder collision + self-shadowing; scale physics with length (short stages hold shape, long stages sway + collide with chest — Witcher/Beardmo rule). Verify every stage renders distinctly (Witcher HairWorks bug lesson).
5. **Hair vs Hair (Bannon-original, already bricked):** loser shaved bald in-ring, stays bald, regrows on the RDR2 curve over following weeks of Universe TV. See `bannon-hair-growth-bricks/`.
6. **Modes split (RDR2):** Universe / Career / Story grow and persist; Exhibition/Play picks any length instantly and reverts.

## 7. Still blocked — exact blockers in plain words

- **No RDR2 files:** there is no copy of Red Dead Redemption 2 in this workspace and no RPF extraction tooling. To get the real internal hair tables you would need to buy/install the PC game and extract its archives — that has not been done and no one has approved doing it.
- **No Witcher 3 files:** there is no copy of The Witcher 3 in this workspace and no REDengine modding tooling. To inspect the real beard-stage files you would need the PC game plus its mod tools — not done, not approved.
- **No GTA 6 files — and no growth to pull even if there were:** GTA 6 is a closed console-first Rockstar game with encrypted proprietary archives, no public extractor, and no copy in this workspace. More importantly, Rockstar confirmed there is no growth system in the game at all, so there is no growth table to extract from GTA 6 under any circumstances. Only its strand-physics look can be referenced, from trailers and Digital Foundry analysis.
- **Witcher 4-days/stage rate is best-available, not CDPR-confirmed** (comes from a mod doc's "same as vanilla" claim). RDR2's 6-vs-7 beard stall boundary differs by source. Neither gap changes the design, but do not present either number as studio-confirmed.
- **No free groom downloaded or fitted:** the $0 MetaHuman grooms are listings, not files in hand, and they are built for MetaHuman heads, not 2K26 heads. Fitting one to a Bannon wrestler head + a phone/PWA performance check is still undone work.
- **No beard geometry in hand:** the 247-GLB beard scan found zero beard-named meshes. Bannon has generic `M_Hair` meshes only. Beard meshes/morphs per growth stage still need to be authored (Blender, in hand) or sourced.

## Sources (public web, accessed 2026-11-22; in-hand files cited inline)

- RDR2 growth/tonic: GamerTweak "RDR2 Hair Tonic" (stages table, $3.75, ×2/×4/×8, screen-fade rule, beard stalls at 6); GosuNoob "Hair & Beard Tonic" (8 hair stages / 11 beard stages counting base states, 2,2,4,8,12,20,20 tempo); HowToVideoGame "How to Grow Hair and Beards" (Nov 2026 guide, natural cap 7, tonic to 10, pomade 5d/2d, Online no-growth); NeoSeeker Tips (real-time hours per stage, tonic lasts up to two stages, pomade durations); GameRevolution (7 head-hair / 10 facial-hair lengths, full style lists with lengths per style).
- RDR2 barber: GameFAQs Shop List (barber prices $0.25–$1.50, locations Blackwater/Saint Denis/Valentine); PowerPyx Barber Locations (3 barbers); GosuNoob Hair & Beard Styles (camp shaving kit, barber in saloon).
- Witcher 3 growth: PCGamesN + PCWorld + WCCFTech (Platkow-Gilewski via Eurogamer/GameStar, Mar 2015 — grows with time + location changes, longest "not Gandalf-long", DLC freezes look); CDPR forums (4–5 stages, `setbeard`/`blockbeard` console commands, HairWorks stage-ordering bug, patch 1.20 fix); Nexus Mods "Beardmo's Big Beautiful Bushy Beards — Remastered" (stages 0–8, 4 days/stage "same as vanilla", cm lengths 4/5.5/7/13/17/20/24, wind sway + chest collision stages 4–8); Nexus Mods "Beard Growth Lock — Remastered" (9 stages 0–8, lock/freeze behaviour) and "NoBeardGrowth" (6 freeze levels, barber styles untouched).
- Witcher 3 barber: GameRant All Barber Locations (prices 10/5 crowns, doubled Toussaint; Claywich, Oxenfurt, Novigrad Bits/Gildorf, Kaer Trolde, Toussaint); SegmentNext + Pro Game Guides (same prices/locations, style lists, Queen's Pageboy unlock).
- GTA 6 no-growth: HowToVideoGame "GTA 6: Does Your Hair and Beard Grow? Answered" (Nov 2026, post-launch — no growth, safehouse reductive-only, Nelson quotes to IGN/Famitsu, 18 salons, Sara's Unisex Salon Ultimate Edition); Afleurdenet "Does Hair and Beard Grow in GTA 6 Like RDR2?" (Nelson to Davy Jones + TGG, realism vs customizability); Beebom "GTA 6 Missing Features" (growth cut, release Nov 19, 2026).
- GTA 6 strand hair: TheGamesWiki Character Customization (strand-based hair, Trailer 1/2 observations — NOTE: its pre-release "growth confirmed" claim is stale and contradicted by the post-launch sources above); Leonida Interactive Character Tech + Graphics & Tech (strand hair root-to-tip, wind, self-shadowing, cloth, 600k animations, Extended Look Aug 27 2026); GTASnaps Graphics & Ray Tracing (Digital Foundry: strand hair, RTGI, 1440p/30fps base PS5); GTA 6 Wiki Gameplay & Features (Aug 27 2026 Extended Look, 26 min, in-game on PS5, evidence tiers Confirmed/Reported/Rumor).
- Physics tooling: Unreal Engine tech blog "An early look at next-generation real-time hair and fur" (UE 4.24 Groom, Alembic, Niagara, Deep Opacity Maps); Fab "FREE Sample — MetaHuman Hairstyle Male 11 Groom" ($0, .mhpkg + .abc, real-time physics); Fab "MHC: Wild Wolf Cut" ($0, UE 5.7+, Niagara); ArtStation "[FREE] Professional MetaHuman Groom — Nomad Wave Undercut" ($0, UE 5.7+, .abc); GitHub LoveGraphics/Dynamic-Hair-Bone (MIT, Verlet + PBD, Unity); Magica Soft Bone Cloth docs (Magica Cloth 2, hair via bone chains); Game Asset Deals PhysioBrush Demo (free Unity demo).
- In-hand: `~/workspace/bannon-hair-growth-research.md`, `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` + `.test.cjs` + `.md`, `~/workspace/_beard-scan/scan.py` + `out.txt` (247 GLBs, 0 beard-named meshes), Blender 5.0.1 in `~/workspace/_cape-jones-parking-lot-2d/tools/blender-5.0.1-linux-x64/`.
