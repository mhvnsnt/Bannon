# Bannon — Hair + Beard Growth System + Hair vs Hair Matches

Owner order 2026-11-22. Record synthesized from three lanes (research, build, models).
Workspace-only drafts — nothing pushed, merged, or live.

## 1. What real games do (research lane — ~/workspace/bannon-hair-growth-research.md)

### The Witcher 3 (Geralt)
- Beard only grows; head hair never grows, only changes at a barber. Beard grows with in-game time and travel. Vanilla stages: shaved → stubble → short beard → full beard (about 7 cm at the chin max). Best-available rate: 4 in-game days per stage. Meditation advances it (skips days).
- Storage: beard stage is a timer/stage index in the save file; hairstyle is a separate saved choice. Persists across the whole playthrough.
- Barber: 8 locations, same menu everywhere; haircut 10 crowns, beard 5 crowns (doubled in Toussaint), 5 crowns per shave flat. 6 hairstyles (loosely gathered tied behind head [default], shaved except ponytail, long and loose, loose not too long, shaved sides short top + ponytail, Elven rebel cut) plus Queen's pageboy, only from Jean-Louis Ludovic in Beauclair after rescuing him. 5 beard styles: clean shaven, full beard trimmed short, bushy goatee + short mustache, friendly mutton chops, mustache + soul patch.
- Key rule: picking a specific beard style FREEZES growth — the style stays put. Only a clean shave (or light beard) keeps growing. The free Beard and Hairstyle DLC also freezes the chosen look permanently.

### GTA V / Online — no growth, static purchase
- No growth in any GTA game. Hair is a bought style, per protagonist in story mode, one catalog in Online.
- GTA V: barbers unlock after mission 2; 7 shops; Bob Mulet in Rockford Hills is the expensive high-end shop with exclusive cuts. Franklin's cuts are cheap (Fade $25, Shape-up $20, Corn Rows $150), Michael's expensive (Lexington $180, Grown Out $290), Trevor's cheapest (Trailer Cut $20, Mullet $60). Beards $20–$65. Purely cosmetic, no gameplay effect. Social Club exclusives free.
- GTA Online: barber from the start; huge catalog grown by updates — male hair $170–$6,980 (Buzzcut $170 up to Curtains $6,980), beards $150–$5,000 (Light Stubble $150 up to Handlebar $5,000); also sells eyebrows, chest hair, contacts, face paint, makeup. Saved outfits never change hair.
- Storage/persistence: hair choice lives in character appearance data — per-protagonist in the GTA V save, server-side with the character in Online — and persists across all sessions, outfits and jobs. Not tied to any outfit slot.
- GTA: San Andreas bonus: haircuts there DO have stats — Cornrow +30% Respect / +30% Sex Appeal ($500), FlatTop +25%/+25% ($500), High Fade +20%/+20% ($150), Jheri Curl +5%/+25% ($350); Las Venturas shop charges 20% more; re-buying an old cut costs again.

### WWE 2K26 — files in hand + public docs
- 2K26 has NO hair growth. Hair is a static Create-A-Superstar part. Any Bannon growth system is Bannon-original, built on 2K26's static parts.
- Attire-slot structure, exact: 200 Create-A-Superstar slots (doubled from 100), 2,000 Create-an-Image slots (doubled from 1,000); 60 attire layers + 40 head/body layers from separate pools; 40+ body templates. Two attire slots per superstar, each with an in-ring look AND an entrance look — documented for 2K25 and carried into 2K26's creator structure (2K26-specific re-verification of the two-slot count was not done). Alternate attires: Creations → Superstar → Attire → pick slot → set "Use As Alternate Attire?" to Yes in Personal Information (default name "Alt. Attire"); only attires edited onto preset superstars can be alternates. MyRise casual/cutscene outfit is set from an attire slot (usually the second). Hair is a head/body-layer part, NOT an attire-layer part — changing attire never changes hair. In 2K24, roster superstars can only have their hair dyed, not restyled (except bald wrestlers). 2K26 adds two-tone hair colour blending plus deeper body/face morphing.
- Hair style list for 2K26: NOT verified as a complete list — no full 2K26 hair catalog was in hand and no public source lists every style by name. Not invented. The Island CAS-parts decode counts 1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC parts total, but the hair-only subset was never split out.
- SDB strings: the 2K26 string database IS decoded and in the repo — 714,104 strings (main ENG 112,310; 12 files + 6 Orion DBs), PR #227, assets/data/wwe2k26-sdb/*.strings.json with manifest. The research lane could NOT grep those files for hair/match strings (GitHub CLI not authed in that sandbox, SDB JSONs not in that workspace) — that grep is an open follow-up; no SDB claim is made either way.
- Match-creator tables in hand: assets/matchtypes/wwe2k26-match-creator-tables.json (156 configs) and assets/matchtypes/wwe2k26-match-types.json (22 KB: 33 match types / 15 win conditions / 16 rule settings / 5 env settings / 11 minigames). The rule-values file MatchCreatorTables.jsfb (73,280 B) is extracted-not-decoded, VM-only.
- Hair vs Hair: NOT a match type in WWE 2K26. The full published 2K26 list is 31 entries: Normal, Tag Team, Extreme Rules, Falls Count Anywhere, Hell In A Cell, Steel Cage, Table, Ladder, TLC, Submission, Last Man Standing, No Holds Barred, Iron Man, Casket, Ambulance, I Quit (NEW), Inferno (NEW), Dumpster (NEW), 3 Stages of Hell (NEW), Elimination Chamber, WarGames, Battle Royal, Royal Rumble, Underground, Bloodline Rules, Brawl (Backstage), Gauntlet, Gauntlet Turmoil, Gauntlet Eliminator, Special Guest Referee, Tournaments. The only sources claiming Hair vs Hair for 2K25/2K26 are Idea Wiki fan-fiction wishlist pages. GameFAQs confirms it "isn't an actual match type" in the 2K series; the last real one was SmackDown vs Raw era, story mode only.
- Real-world Hair vs Hair rules (lucha de apuestas, for Bannon to implement as its own type): both wrestlers wager hair; loser is shaved bald in the ring, seated on a stool at ringside while the winner runs the clippers, usually before the show goes off air; both must have hair worth losing — a bald wrestler can't be booked into it. Classic example: Edge beat Kurt Angle, Judgment Day, May 19, 2002; Angle stayed bald on TV for months. CM Punk jokingly pitched Punk-vs-Rollins Hair vs Hair while promoting 2K26 — a pitch, not a game feature.

### Red Dead Redemption 2 — the gold standard
- Growth rate: head hair and beard tracked separately, grow on in-game time, no button. Hair max level 7; beard max level 10. Both grow naturally only to level 7; Hair Tonic required for beard levels 8–10. Stage times slow as hair lengthens: 2, 2, 4, 8, 12, 20, 20 in-game days per stage (or 1.6, 1.6, 3.2, 6.4, 9.6, 16, 16 real-time hours without tonic); beard levels 8 and 9 take ~2 in-game weeks each with tonic, level 10 ~3 weeks.
- Stages applied only at screen fades (sleep, fast travel, respawn, cutscene, chapter change), one increment per fade — never live on screen.
- Hair Tonic: $3.75 at general stores, in satchel Kit items; 1 dose doubles growth, 2 doses ×4, 3 doses ×8; boost ends when the next length is reached. Pomade: barber-applied lasts 5 in-game days, self-applied 2 days; works with any style except shaven/bald.
- Styles: 10 head-hair styles (Left/Middle/Right Parted and Fade variants, Swept Back and Fade, Buzzed 2 lengths, Bald), each 7 lengths. ~20 named full-beard styles (Extra Clean Shaven, Clean Shaven, Flying Fork, The English, Maltese, Burnside, Soup-Saviour, Goatee, The Josiah, Leg O'Mutton, Pennant, Apron, French Fork, Forked Spartan, Dundreary, Spartan, Presidential, Brigadier, Verdi, Picador, Forked Dutchman) plus separate mustache (Natural, Pencil, Handlebar), chin (Natural, Double Fork) and sideburn zones. Styles are length-gated — greyed out until hair is long enough; cutting too far locks you out until regrowth.
- Barber: 3 shops (Valentine inside the saloon, Saint Denis north, Blackwater south); all offer the full menu; ~$0.25–$1.50 per service. Head hair ONLY at a barber; beard also trimmable free at the camp shaving kit by the bed, zone by zone.
- Storage/persistence: lengths per zone + style + pomade timer live in the single-player save, persist across the story and into the John epilogue. Red Dead Online is the opposite model: no growth at all, buy a style and it applies instantly.

### What Bannon should borrow (design only)
RDR2's model most — separate head/beard timers, one stage per natural break (show/week boundary, never mid-match), decelerating curve with a natural cap below max plus a tonic-equivalent consumable, length-gated styles, free self-trim vs paid barber, pomade as a short timed buff; Witcher's freeze rule (named style locks growth, clean shave restarts it); GTA/2K's rule that hair lives outside attire slots and never changes with outfits; and Hair vs Hair as a Bannon-original match type whose consequence persists — loser set to shaved, then regrows over following weeks of Universe TV.

## 2. What was built (build lane — ~/workspace/bannon-hair-growth-bricks/)

Files: `bannon-hair-growth.js` (CommonJS brick, namespace BANNON_HAIR_GROWTH, refuse-contract style — unknown/impossible calls return {ok:false, status:'MISSING'|'INVALID', reason:...}, values never invented), `bannon-hair-growth.test.cjs` (19 headless proof tests), `bannon-hair-growth-bricks.md` (full record). Workspace only, nothing pushed or merged.

### Growth rates / stages
- No research-lane findings were visible to the build lane, so it used the Bannon-defined Witcher 3 / RDR2-style ladder, labelled as such in code — never as a 2K26 fact. Rates deliberately accelerated vs real-world ~0.35 mm/day: scalp 1.0 mm/day, beard 1.2 mm/day.
- Hair stages (6): bald 0mm → buzz 3 → short 15 → medium 60 → long 150 → very-long 300 (cap 300mm). Beard stages (6): clean-shaven 0 → stubble 1 → short-beard 10 → medium-beard 30 → long-beard 80 → very-long-beard 150 (cap 150mm).
- Regrowth from shaved: hair buzz 3 days, short 15 days, medium 60 days (~8.5 weeks), long 150 days (~21 weeks); beard stubble 1 day, short-beard 9 days, medium-beard 25 days, long-beard 67 days. Helpers: advanceDays (integer days, 0–3650/call), daysToStage, regrowthTable. Defaults: 15mm short-crop hair, clean-shaven beard, natural brown.
- Note: the research lane's RDR2 decelerating curve (2, 2, 4, 8, 12, 20, 20 days per stage) was NOT used by the build lane — reconciling the brick's linear mm/day rates with the RDR2 decelerating curve is an open follow-up.

### Barber system
- All lists Bannon-original (no real source supports them as 2K26 values): 10 hair styles (bald, buzz, crew, short-crop, medium, long, very-long, ponytail, mohawk, topknot), 10 beard styles (clean-shaven, stubble, soul-patch, moustache-only, goatee, short-beard, mutton-chops, full-beard, long-beard, very-long-beard), 11 dye colours; shave head/beard; dyeHair/dyeBeard + removeDye back to natural. No prices — none in hand.
- Length gates enforced: can only cut down to a style, never up; too-short refuses with mm + days still needed. barberVisit is validate-first: a failing visit applies nothing (proven — a failed long-cut also leaves the dye unapplied). Every op writes a history event.

### Attire slots
- 2K26 base count: TBD (null). No 2K26 attire-slot count was found in the files in hand by the build lane, so the base is a null placeholder and every slot created now is origin 'bannon-extension'. (The research lane DID verify the 2K26 structure: 200 CAS slots, 2,000 image slots, two attire slots per superstar — see §1. The brick needs one setBaseSlotCount(200) call to adopt it; the "two slots per superstar" vs "200 CAS slots" distinction must be recorded, not conflated.)
- Extension: dynamic list, Bannon-defined practical cap 10,000 slots per character ("almost infinite", cap exists only to bound memory). Kinds: ring, entrance, street, casual, championship, special. setBaseSlotCount(n) re-labels the first n slots as '2k26-base' once the real count is verified from the files.
- Slots can pin a hair/beard style + dye, but length is live growth state, not stored per slot: resolveAttireLook locks a pinned style until the hair regrows to it (with days-to-grow) and falls back to the live look instead of faking it.

### Hair vs Hair rules
- Bannon-defined defaults (no 2K26 rule values in hand): win by pinfall or submission, count-out on, DQ on. Stipulation: loser shaved bald — scalp to 0mm, style bald; beard untouched. Loser regrows at the growth rate (proven: 150mm loser regrows to short in 15 days, medium in 60). Already-bald loser = ceremonial cut, no length lost. Refuses same wrestler both sides, non-participants, winner==loser, and double resolution.
- Note: the research lane's lucha de apuestas rules (loser shaved bald in the ring on a stool, both must have hair worth losing) were NOT in the build lane — adding the "both must have hair" booking refusal and the in-ring shaving ceremony is an open follow-up.

### Mode persistence rules (implemented in code, not just documented)
- Story / Career / Universe: PERSIST — changes write to the committed durable save immediately; a cut changes the character going forward.
- Exhibition: DOES NOT STICK — changes live in a session overlay only; endSession discards them and the durable save is never touched. Proven: a Hair vs Hair loser is bald during an Exhibition session and has their 150mm long hair back after it ends; in Story the loser stays bald and must regrow.

### Tests
- node --check clean on both files. node bannon-hair-growth.test.cjs: ALL 19 TESTS PASSED, covering defaults/refusals, growth timings + caps, barber cuts/dye/validate-first visits, attire TBD base + re-base + look-locking, Hair vs Hair cut + refusals + already-bald, and the full mode-persistence split (Story persist, Exhibition revert, Career/Universe persist like Story).

## 3. Hair rigs in hand (models lane — ~/workspace/bannon-hair-growth-models.md)

### Per-model hair rig status (measured from the GLBs)
- Finn Bálor 2019 — 177 joints, 17 meshes, 71,927 tris. NO hair rig: 0 hair joints. Only the M_Hair mesh (6,872 tris, 9,001 verts), skinned 100% to J_Head. Short hair (Y 1.81–1.97), rigid to the head.
- Big Cass — 175 joints, 14 meshes, 90,344 tris. NO hair rig: 0 hair joints. Only M_Hair (9,596 tris, 9,277 verts), 100% J_Head. Short hair (Y 1.84–2.01), rigid.
- Elias — 310 joints, 19 meshes, 72,333 tris. Real rig: 134 hair joints in skin, 132 influencing verts (the 2 zero-influence ones are grouping nodes J_Hair_b and strand root Hair_b18). 19 strands, chains 4–9 nodes deep, longest Hair_b14 (9 nodes). M_Hair (8,142 tris) driven only by hair joints; J_Hair alone carries the 6,163-ref scalp cap. Long hair hanging to Y 1.45, ~12 cm below the chin. Also a second head piece, M_H_Other (1,412 tris, back/top of head, J_Head-driven, no hair joints).
- Enzo Amore — 462 joints, 20 meshes, 72,224 tris. Biggest rig: 287 hair joints in skin, 285 influencing verts (zero-influence ones are grouping roots J_Hair and J_Hair_b). 158 strand roots but mostly 1–2 nodes deep — many short tufts, not long strands. M_Hair (7,459 tris) is only partly strand-driven (6,299 refs); J_Head also drives 4,402 of its vert refs, so a large part is rigid to the head.
- Note: the 74 H_-prefixed nodes in every model (H_Neck_tw, H_Trap, H_*_Jig, etc.) are helpers/twists/jiggle, not hair. Only J_Hair / Hair_b* count.

### Driven vs undriven
- Driven by any clip in hand: ZERO hair joints. Across all 135 decoded mod clips, only 74 distinct bone hashes exist; bone hash is FNV-1a 64 of the name (verified on J_Root), and 72 map to named core-body/camera/root joints — none to any hair joint, tested against all 610 candidate names including every Hair_b chain joint. Two hashes stay unidentified (9A7CE19BAA54C278 in ~all clips, 4914E7A0F409752C in 3), but both sit at bone index 0 before J_Root, i.e. root-level, not head-descendant hair joints. The chop 4662 JSON is not in the workspace (repo PR #353 only), but its 73-track set matches the same core set as the other 80 local 73-track clips, so it has no hair tracks either (flagged as inference). The 15 VPW2 clips are FK position-only (18 keys, head/pelvis/limbs), no hair. The reference skeleton (skeleton_ref_26.json, 166 joints) has zero hair joints and no hair jiggle params. Consequence: in every clip in hand, hair moves only via J_Head — whole-haircut rigid follow, all strand joints at rest pose.

### Beard / hair mesh status
- Every model has a separate M_Hair mesh (swap-able). No beard mesh and no beard/mustache/goatee node exists in any model. A beard can only be painted into the M_Head texture or carried by the M_Combinations front-face overlay mesh (all four models; all verts front-facing, chin-to-brow, 100% J_Head-driven) — geometry alone cannot tell beard from face paint there; that needs a texture/visual check. Elias's M_H_Other is not a beard (0 chin-zone verts).

### 2K26 hair/beard/attire-slot records
- None found in hand: no hair-style list, beard-style list, or slot/style table in any 2K26 file searched (.mtls files carry material names only; texture names only; Elias has one CAS artifact, headhair_mask.dds, no parts table). What exists is mesh-level slot structure (M_Tops/M_Bottoms/M_Shoes/M_Hair/M_Combinations) and one attire per model (BaseModel + one Attire MCD). Prior research lane already established 2K26 has no hair growth and hair is a head/body-layer CAS part independent of attire; the SDB string grep for hair/beard is still open (needs repo access).

### What growth needs / what is feasible now
- Feasible now: whole-haircut mesh swap and recolour (all four); hide M_Hair for bald (all four); uniform M_Hair scale as a crude length illusion (rigid, worst on Elias/Enzo); beard only as texture/overlay swap (unverified carrier); the persistent stage/timer state side (design already exists in the hair-growth bricks).
- Needs a build: any per-frame strand motion (procedural jiggle on Hair_b chains, or clips with hair tracks — none in the decoded banks in hand — or baked strand animation); true length growth via chain extension (representable on Elias only; Enzo's tufts are too shallow); any rigged growth on Finn/Cass (no rig — author from scratch or transplant, unproven); beard growth (no beard mesh/rig on any model — author one); and adding hair joints to skeleton_ref_26 plus the AnimIT bone-hash map, or clips will keep ignoring hair.
- Prototype order: Elias first (only model where driven growth is representable today), then Enzo, then Finn/Cass once rigs exist.

## 4. Cross-lane reconciliation (coordinator notes)
- The build lane did not see the research lane's findings, so two gaps exist: (a) the brick uses linear 1.0/1.2 mm/day rates, not the RDR2 decelerating curve — reconcile before shipping; (b) the brick's Hair vs Hair lacks the lucha "both must have hair" booking refusal and the in-ring shaving ceremony — add.
- The research lane verified the 2K26 attire structure (200 CAS slots / 2,000 image slots / two attire slots per superstar); the build lane's base count is still TBD(null) — one setBaseSlotCount(200) call adopts it, but the "200 CAS slots" vs "two slots per superstar" distinction must be recorded, not conflated.
- Growth stages in the brick (mm-based) vs RDR2 levels (1–7 hair / 1–10 beard) are different scales — the brick's mm ladder is the Bannon system; RDR2 levels are the design reference only.

## 5. Still blocked / open, in plain words
- 2K26 growth rate, barber styles/prices, dye-as-2K26-feature, Hair vs Hair rules: all MISSING — everything built here is Bannon-defined/original, because 2K26 has no growth and no Hair vs Hair match type.
- Complete 2K26 CAS hair catalog: MISSING — needs a parts-table decode.
- SDB grep for hair/shave/bald strings: OPEN — needs repo access (714,104 strings decoded in repo, PR #227).
- Confirm the two-attire-slot structure is unchanged in 2K26 vs 2K25: OPEN.
- Hair/beard meshes/morph targets: MISSING — the brick is data + rules only, no geometry; wiring to character models/render pipeline is a separate step.
- Hair strand motion: ZERO hair joints driven by any clip in hand; procedural jiggle or baked strand animation needs building; hair joints must be added to skeleton_ref_26 + AnimIT bone-hash map.
- Beard geometry: no beard mesh/rig on any model — beard is texture/overlay only until one is authored.
- Owner calls open: whether the accelerated 1.0/1.2 mm/day rates feel right in play; whether dye stays Bannon-original or is cut.
