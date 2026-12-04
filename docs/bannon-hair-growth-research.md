# Bannon — Hair + Beard Growth Systems Research

**Date:** 2026-11-22. **Lane:** hair/beard growth systems in real commercial / industry-standard games.
**Rule followed throughout:** design only — do NOT copy proprietary code or assets. Where a claim
could not be verified from a real source in hand or a public source, it is marked UNVERIFIED rather
than filled in.

## 1. The Witcher 3: Wild Hunt — Geralt

### Growth model
- **Dynamic growth, beard only.** Geralt's beard grows as in-game time passes and when he moves
  between locations (CD Projekt Red comms chief Michal Platkow-Gilewski, via Eurogamer, March 2015).
  Head hair does NOT grow — it only changes at a barber.
- **Stages (vanilla):** shaved → stubble → short beard → full beard. Several guides describe it as
  three visible stages after the shave (stubble, short, full); the Beardmo mod documentation, which
  builds on the vanilla cycle, counts the vanilla cycle as stages 0–4 (0 shaved, 1 stubble,
  2 short ~4 cm, 3 short full ~5.5 cm, 4 full ~7 cm at the chin) and states **each stage takes
  4 in-game days, the same as vanilla**. Longest vanilla beard is "really long but it's not
  Gandalf-long" (Platkow-Gilewski). Growth advances while playing normally and while meditating
  (meditation skips in-game days, so it advances the beard).
- **Storage:** beard stage is part of Geralt's persistent character state in the save file
  (a stage index / timer driven by the in-game clock), not a mesh the player sculpts. Head-hair
  style is a separate saved choice.
- **Barber interaction:** 8 barber locations (Claywich, Oxenfurt, Novigrad/Bits, Kaer Trolde
  harbour, Toussaint/Beauclair, etc.). Any barber offers the same menu. Prices: haircut 10 crowns,
  beard 5 crowns; doubled in Toussaint. **5 crowns per shave regardless of style** (TheGamer).
  No preview — you pay to see the result.
- **Styles — hair (6 standard + 1 unlockable):** "Loosely gathered, tied behind the head"
  (default), "Shaved except for a ponytail", "Long and loose", "Loose, not too long",
  "Shaved on the sides, short on top, and a ponytail", "The Elven rebel cut", plus "Queen's
  pageboy" only from Jean-Louis Ludovic in Beauclair after the quest *Of Sheers and a Witcher
  I Sing*.
- **Styles — beard (5):** clean shaven; full beard trimmed short; bushy goatee + short mustache;
  friendly mutton chops; mustache + soul patch.
- **The freeze rule (the key design lesson):** once the player picks a specific beard *style*
  (anything other than clean shave / light beard), **growth stops** — the style is frozen in
  place. A clean shave regrows "frustratingly quick". The free "Beard and Hairstyle" DLC
  (1 of 16 free DLC packs) also freezes the chosen look permanently: "when players want a
  predefined look, it would be weird to require from them to reapply it time after time"
  (Platkow-Gilewski). So Witcher 3 is really two modes: **growth mode** (default, timed stages)
  and **locked-style mode** (player-chosen, static).
- **Persistence:** beard stage + chosen style persist across the whole playthrough in the save;
  the beard keeps growing through quests, fast travel and meditation. There is no per-outfit or
  per-mode split — one Geralt, one beard.

### What Bannon can borrow
- Timed discrete stages driven by the in-game/calendar clock (4 in-game days per stage is a
  proven, player-legible cadence), with growth applied at a natural break (Witcher applies it
  continuously; RDR2 applies at screen fades — see §4).
- The freeze rule: picking a named style locks it; only "clean shave" (or an explicit
  "let it grow" choice) re-enables growth. This kills the annoyance of re-applying a look.
- Barber as a cheap, repeatable service with a flat fee and no preview needed if the menu shows
  the style name clearly.

## 2. Grand Theft Auto — San Andreas / V / Online

### Growth model
- **No growth in any GTA game.** Hair is a static purchased style, not a timer. This is the
  negative control for this study: GTA proves a barber system works fine with zero growth.
- **GTA V (story):** barbers unlock after mission 2 ("Franklin and Lamar"). 7 barber shops in
  San Andreas; one high-end shop (Bob Mulet, Rockford Hills) with its own interior and pricier
  exclusive cuts. Each protagonist has his OWN catalog:
  - Franklin (Herr Kutz, cheap): Fade $25, Shape-up $20, Corn Rows $150, Low Fro $95, etc.;
    beards Clean Shave $20, Stubble $30, Full Spartan $65.
  - Michael (Bob Mulet, expensive): Lexington $180, Clippered Cut $200, Grown Out $290;
    beards Clean Shave $20, Long Stubbled $30.
  - Trevor: Trailer Cut $20, Grown Out $30, Mullet $60; beards Clean Shave $20, The Gerry $65.
  - Social Club exclusives free (Blowout, The Wood, Randal, Full Van Dyke, Full Beard, Handlebar).
  - Purely cosmetic in GTA V — no gameplay effect.
- **GTA Online:** barber available from the start, no unlock. Far larger catalog, expanded by
  almost every update: male hairstyles from Close Shave $500 / Buzzcut $170 up to Curtains $6,980
  and Shaggy Mullet $5,995; beards from Light Stubble $150 up to Handlebar $5,000 and
  Otto & Patch $4,300. Barbers also sell eyebrows, chest hair, contact lenses, face paint and
  makeup. A saved outfit never changes hair — hair is independent of outfits.
- **Storage / persistence:** hair/beard choice is stored in the character's appearance data —
  per-protagonist in the GTA V save file; in GTA Online it is stored server-side with the
  character (Rockstar cloud save) and persists across all sessions, outfits, jobs and heists.
  It is NOT tied to any outfit slot.
- **GTA: San Andreas (2004) — the stat version:** haircuts are NOT purely cosmetic. Each cut
  grants Respect (gang) and Sex Appeal (girlfriends) percentages, e.g. Cornrow +30% / +30%
  ($500), FlatTop +25% / +25% ($500), High Fade +20% / +20% ($150), Jheri Curl +5% / +25%
  ($350), Cesar +5% / +15% ($50). Seven barbers in three shop types (Reece's, Macisla, Bob Mulet
  equivalents); Las Venturas outlet charges 20% more; re-buying a previous cut costs again.
  Barbers can also clear wanted level. This is the only GTA where hair has gameplay stats.

### What Bannon can borrow
- Per-character catalogs (each wrestler's barber menu can differ) and tiered shops (cheap
  local barber vs. expensive premium salon with exclusives).
- Hair independent of attire/outfit slots — changing gear never touches hair. (Matches 2K's
  model too, §3.)
- The San Andreas lesson: if Bannon wants hair to matter mechanically, attach small, visible
  stat/heat effects (crowd reaction, respect) to styles — with the numbers shown before purchase.
  GTA V/Online show the opposite choice is also fine: purely cosmetic, no stats.

## 3. WWE 2K26 — files in hand + public documentation

### Headline: 2K26 has NO hair growth
No 2K game grows hair over time. Hair in 2K26 is a static Create-A-Superstar (CAS) part,
chosen once and saved with the superstar. Any "growth" in Bannon is therefore a Bannon-original
system built on top of 2K26's static parts — there is no 2K26 growth timer, stage table or
tonic item to copy.

### Attire-slot structure (exact, from files in hand + prior verified lanes)
- **CAS slots: 200** (doubled from 100 in 2K25). **Create-an-Image slots: 2,000** (doubled
  from 1,000). Source: 2K26 Creation Suite feature list, corroborated in-repo in
  `bannon-creator-freedom.md` and `bannon-hidden-systems-catalogue.md` (B8).
- **Attire layers:** 60 attire layers + 40 head/body layers, from separate pools; 40+ body
  templates. (Same sources.)
- **Two attire slots per superstar, each with an in-ring look AND an entrance look.**
  Documented for 2K25 (Operation Sports guide: "you will be given two attire slots, each
  complete with an in-ring appearance and one for entrances") and carried into the 2K26
  creator structure; **2K26-specific re-verification of the "two slots" count was not done
  in this lane — treat as carried over from 2K25, not separately proven for 2K26.**
- **Alternate attires:** made in Creations → Superstar → Attire → pick slot → edit → set
  "Use As Alternate Attire?" to Yes in Personal Information (default name "Alt. Attire").
  Only attires edited onto preset superstars can serve as alternate attires; a brand-new
  custom superstar cannot be an alternate attire for a preset one. In Play mode, attires are
  picked on the superstar select screen; in Universe, per-show assignment; NOT usable in
  MyRise for preset superstars (2K25, GameRant / Filibuster guides).
- **MyRise casual outfit (2K25, new):** a "casual outfit" worn in cutscenes, set by pressing
  the right stick in on an attire slot — typically the second slot is dedicated to it.
- **Hair in CAS:** hair is a **head/body-layer part, not an attire-layer part** — changing
  attire never changes hair. 2K24 guide: hairstyle is changed under Attire menu → Hair tab,
  but only for created superstars; for roster superstars you can only dye their hair
  (except bald wrestlers like Rock/Goldberg). **2K26 adds two-tone hair colour blending**
  (official 2K26 Creation Suite feature list) plus deeper body/face morphing.
- **Hair style list (2K26): UNVERIFIED as a complete list.** No complete 2K26 hair catalog
  was in hand in this workspace and no public source lists every 2K26 hairstyle by name.
  Do NOT invent one. What is in hand: the Island CAS-parts decode counts (1,617 Available /
  1,096 Purchasable / 122 Rewards / 2 DLC parts — `bannon-2k-art-replacement-map.md:145`),
  but that count is all CAS parts, not hair-only, and the hair subset was not split out.
  The full hair list needs a CAS parts-table decode (Tier 0 / Island) before it can be
  recorded exactly.
- **SDB strings:** the 2K26 string database IS decoded and in the repo — 714,104 strings
  (main ENG 112,310; 12 files + 6 Orion DBs), PR #227, `assets/data/wwe2k26-sdb/*.strings.json`,
  manifest `assets/data/wwe2k26-sdb/_manifest.json` (`bannon-100-a1-sdb-textures.md` §2).
  **This lane did NOT grep those SDB files for hair/match strings** (gh CLI is not authed in
  this sandbox and the SDB JSONs are not in this workspace). A follow-up lane with repo
  access should grep the SDB for "Hair", "shave", "bald", "Cabellera" and for the match-type
  names to confirm/deny strings-side. Do not claim SDB evidence either way from this lane.
- **Match-creator tables in hand:** `assets/matchtypes/wwe2k26-match-creator-tables.json`
  (156 configs; `bannon-missing-tier0-sdb.md`) and `assets/matchtypes/wwe2k26-match-types.json`
  (22 KB, 33 match types / 15 win conditions / 16 rule settings / 5 env settings /
  11 minigames — `bannon-weapons-cages-matchtypes-menus-part-menus.md` M3). The rule-VALUES
  file `MatchCreatorTables.jsfb` (73,280 B) is extracted-not-decoded (VM-only, bf02 Tier 0).

### Hair vs Hair in 2K26 — the honest answer
- **Hair vs Hair is NOT a match type in WWE 2K26.** The full published 2K26 match-type list
  (TheSmackDownHotel, 31 entries) is: Normal, Tag Team, Extreme Rules, Falls Count Anywhere,
  Hell In A Cell, Steel Cage, Table, Ladder, TLC, Submission, Last Man Standing, No Holds
  Barred, Iron Man, Casket, Ambulance, **I Quit (NEW)**, **Inferno (NEW)**, **Dumpster (NEW)**,
  **3 Stages of Hell (NEW)**, Elimination Chamber, WarGames, Battle Royal, Royal Rumble,
  Underground, Bloodline Rules, Brawl (Backstage), Gauntlet, Gauntlet Turmoil, Gauntlet
  Eliminator, Special Guest Referee, Tournaments. The four new types are I Quit, Inferno,
  3 Stages of Hell and Dumpster — confirmed by 2K's own feature copy (GameStop listing).
  No Hair vs Hair, no Mask vs Mask.
- The only sources claiming Hair vs Hair for 2K25/2K26 are **Idea Wiki fan-fiction pages**
  (ideas.fandom.com) — wishlist pages, not the real game. Treat as fiction, not evidence.
- Real-history check: GameFAQs answers for 2K20/2K16 confirm Hair vs Hair "isn't an actual
  match type" in the 2K series; the last real one was in the old SmackDown vs Raw era, story
  mode only. Community "Hair vs Hair" videos for 2K16/2K22 are labelled Concept.
- **The real-world stipulation (for Bannon to implement as its own match type):** a lucha
  de apuestas — both wrestlers wager their hair; the loser is shaved bald in the ring,
  seated on a stool/chair at ringside while the winner (or an ally) runs the clippers,
  usually before the show goes off air. Both participants must have hair worth losing (a
  bald wrestler cannot be booked into it). The classic WWE example: Edge beat Kurt Angle,
  Judgment Day, May 19, 2002 — Angle shaved bald in the ring; his bald look then became
  his character for months (kayfabe: he claimed he couldn't regrow it despite Rogaine,
  hair tonic and fertilizer). CM Punk proposed a Punk-vs-Rollins Hair vs Hair for 2K26
  promotion (Up & Adams, 2026) — a joke pitch, not a game feature; it confirms the
  stipulation is still culturally live, not that 2K26 ships it.
- **Bannon consequence:** if Bannon ships Hair vs Hair, it is a Bannon-original match type
  (or a 3 Stages of Hell custom-stipulation variant), NOT a 2K26 port. Its rules must be
  designed, not copied: eligibility (both must have hair), post-match shave cutscene,
  and — the part only Bannon can do — the loser's hair state must PERSIST: the loser stays
  bald/shaved in subsequent matches until their hair regrows under Bannon's growth system.
  That persistence loop (match result → appearance state → regrowth timer) is exactly what
  no 2K game does and what this research enables.

### What Bannon can borrow
- The slot model verbatim as structure: hair lives on the head/body layer, independent of
  the 2 attire slots (each in-ring + entrance) and of the casual/cutscene outfit. Never let
  an attire change touch hair.
- Two-tone hair blending as a CAS feature (colour A + colour B), already a 2K26 feature.
- 200 CAS slots / 2,000 image slots as capacity targets.
- The match-creator table shape (33 types / 15 win conditions / 16 rule settings) as the
  schema for adding Hair vs Hair as type 34 with its own win condition ("shave loser").

## 4. Red Dead Redemption 2 — the gold standard for growth

### Growth model
- **Both head hair and beard grow on in-game time, separately tracked, no button to press.**
  Applies to Arthur and later John (John's hair grows left-parted; Arthur's right-parted).
  Growth starts in Chapter 2.
- **Stages:** head hair max **level 7**; beard max **level 10**. Both grow naturally only to
  **level 7**; past that, natural growth stops and Hair Tonic is required for beard levels
  8, 9, 10. (Some guides say "10 stages" for both; GameFAQs-verified correction: hair caps
  at 7 even with tonic, only the beard reaches 10. The "10 stages" phrasing counts the
  bald/extra-clean-shaven base states.)
- **Rate — the numbers (two independent measurements, both reported):**
  - In-game days per stage (GameSpot/GosuNoob): 2, 2, 4, 8, 12, 20, 20 days for stages
    1→7 — i.e. growth SLOWS as hair gets longer; early stages come in days, late stages
    in weeks.
  - Real-time hours per stage without tonic (NeoSeeker): 1.6, 1.6, 3.2, 6.4, 9.6, 16, 16,
    12.8, 12.8, 20.8 hrs.
  - Beard levels 8 and 9 take roughly **2 in-game weeks each** with one tonic dose;
    level 10 takes roughly **3 in-game weeks**. Total to max beard is measured in
    in-game months of play.
- **Growth is applied at screen fades, not live:** only one increment per fade — sleeping,
  fast travel, respawning, cutscenes, chapter changes. Hair does not visibly lengthen in
  real time on screen. This is a deliberate design choice (avoids popping meshes mid-play).
- **Hair Tonic (the accelerator):** $3.75 a bottle at general stores (shelf or catalog) or
  found as loot. In the satchel under Kit items. One dose **doubles** growth rate, two
  doses ×4, three doses ×8; doses stack; the boost ends once the next length is reached.
  Practical rule: max 3 doses at a time is mostly wasted before length 5 (stages are short
  anyway); from length 5 on, stacking saves real time.
- **Pomade:** slicks hair back; works with any style except shaven/bald. Barber-applied
  pomade lasts **5 in-game days**; self-applied lasts **2 in-game days**. A timed cosmetic
  buff with a visible expiry — a second, shorter timer layered on the growth timer.
- **Barber interaction:** 3 barbers — Valentine (inside the saloon), Saint Denis (north),
  Blackwater (south; bounty-locked for most of Arthur's story). All offer the full menu.
  Prices roughly $0.25–$1.50 per service in single-player. Styles are **length-gated**:
  a style needing longer hair stays greyed out until grown — cutting too far locks you out
  of styles until it regrows. **Head hair can ONLY be cut at a barber; beard can also be
  trimmed free at the camp shaving kit** (by the bed), including trimming mustache, chin
  and sideburns separately.
- **Styles — head hair (10):** Left Parted, Left Parted Fade, Middle Parted, Middle Parted
  Fade, Right Parted, Right Parted Fade, Swept Back, Swept Back Fade (each 7 lengths);
  Buzzed (2 lengths); Bald.
- **Styles — facial hair (separate mustache / chin / sideburn zones):** Full beards — Extra
  Clean Shaven (unlocked in Saint Denis mission "A Fine Night of Debauchery"), Clean Shaven,
  Flying Fork (6 lengths), The English (7), Maltese (7), Burnside (6), Soup-Saviour (9),
  Goatee (7), The Josiah (7), Leg O'Mutton (9), Pennant (9), Apron (9), French Fork (6),
  Forked Spartan (9), Dundreary (6), Spartan (8), Presidential (9), Brigadier (7), Verdi (5),
  Picador (7), Forked Dutchman (7). Mustaches — Natural (9), Pencil (9), Handlebar (7).
  Chin — Natural (9), Double Fork Chin (9). Sideburns — Natural (9), Dundreary Sideburns (9).
  Each named style exists at multiple lengths; length and style are independent axes.
- **Gameplay effect:** changing look drastically can help in wanted areas (NPC recognition) —
  cosmetic identity with a soft stealth payoff, not stats.
- **Storage / persistence:** hair length (per zone) + style + pomade timer are part of the
  single-player save; they persist across the whole story, chapters, and into the John
  epilogue (John inherits his own growth state). **Red Dead Online is different: no growth
  at all** — buy a style at any barber and it applies instantly. Online and Story are two
  different persistence models for the same assets.
- **The stall as design:** the level-7 natural cap is the system's signature — it makes the
  max beard a deliberate grind (tonic + weeks), so a level-10 beard reads as status.

### What Bannon can borrow (the most of any game here)
- Separate head-hair and beard timers; separate mustache/chin/sideburn zones for trims.
- Growth applied at natural breaks (match end / show end / sleep), one stage per break —
  never live mid-match.
- Decelerating curve: fast early stages, weeks-long late stages; natural cap below max,
  with a consumable (Bannon's equivalent of Hair Tonic) to push past it.
- Length-gated styles: long styles greyed out until grown; cutting locks you out until regrowth.
- Free self-trim (camp kit) vs. paid full service (barber) — two tiers of the same system.
- Pomade as a short timed buff (5 days barber / 2 days self) layered on the long timer.
- Online-vs-Story split: Bannon's persistent modes grow; quick-play/exhibition can be
  instant-pick.

## 5. Other games checked (brief)

- **GTA: San Andreas** — covered in §2 (stat-linked haircuts; no growth).
- **The Sims / Cyberpunk 2077 / most RPGs** — static mirror/barber picks, no growth timer;
  not documented further here because they add nothing beyond GTA's static model.
- **No other growth game with a real source in hand was found in this lane.** Kingdom Come:
  Deliverance, DayZ, SCUM and similar survival titles are sometimes claimed to have beard
  growth, but no reliable public source confirming rates/stages was verified here — do not
  cite them until a source is in hand.

## 6. Recommended Bannon design (synthesis — design only)

1. **State per wrestler:** `hair_length` (0–7), `beard_length` (0–10), `hair_style`,
   `beard_style` (mustache/chin/sideburn zones), `pomade_until`, `growth_frozen` flag.
   Stored with the wrestler record (like 2K26's head/body layer), never with an attire slot.
2. **Clock:** advance one stage per in-game week (Universe/Career calendar) at the
   week/show boundary — RDR2's fade rule, adapted to wrestling's weekly rhythm.
   Early stages fast (1 week each), late stages slow (2–3 weeks), natural cap beard 7,
   tonic-equivalent item pushes to 10.
3. **Freeze rule (Witcher):** picking a named style freezes growth at that look; only
   "Clean Shave" or an explicit "Let It Grow" toggle restarts the timer.
4. **Barber:** two tiers — free self-trim (trim down only, beard zones separately) and paid
   barber (full restyle, length-gated styles, pomade 5-day buff).
5. **Hair vs Hair match (Bannon-original, NOT a 2K26 port):** eligibility requires both
   wrestlers to have hair; loser is shaved in-ring post-match; loser's `beard_length` /
   `hair_length` is set to 0 and `growth_frozen` is cleared so it must regrow over
   following weeks — the stipulation's consequence is visible for weeks of Universe TV,
   exactly like Angle's bald run after Judgment Day 2002.
6. **Modes split (RDR2):** Universe / Career / Story grow over time; Play/exhibition lets
   the player pick any length instantly (no timer).

## 7. Gaps / follow-ups (not verified in this lane)

- Complete 2K26 CAS hair-style catalog by name — needs a CAS parts-table decode; do not invent.
- Grep of the decoded 2K26 SDB strings (`assets/data/wwe2k26-sdb/*.strings.json`, PR #227)
  for "Hair"/"shave"/"bald"/match-type names — needs repo access; gh CLI is not authed here.
- Whether 2K26's "two attire slots, each in-ring + entrance" is unchanged from 2K25 —
  assumed carried over; confirm against 2K26 guides or the CAS screen files.
- Exact Witcher vanilla stage count (3 vs 4 named stages) differs by source; the 4-days-per-stage
  rate is from the mod doc's "same as vanilla" claim — treat as best-available, not CDPR-confirmed.

## Sources (public web, accessed 2026-11-22; in-hand files cited inline)

- Witcher 3 growth: Polygon / GameSpot / PCGamesN / TheGamer (Platkow-Gilewski via Eurogamer,
  Mar 2015); styles/prices/locations: GameRant, Pro Game Guides, Game8; stage rate/lengths:
  Nexus Mods "Beardmo's Big Beautiful Bushy Beards — Remastered" (stages 0–8, 4 days/stage).
- GTA: GTA Wiki (Fandom) Barbers / Barbers-GTA Online / Herr Kutz Barber; Grand Theft Wiki
  Herr Kutz + Reece's; GameFAQs San Andreas guide (stat tables).
- 2K26: TheSmackDownHotel WWE 2K26 match-types list; GameStop 2K26 listing (new match types,
  200 CAS slots, two-tone hair); Operation Sports + GameRant 2K25 attire guides; Pro Game Guides
  2K24 hairstyle guide; GameFAQs 2K20/2K16 Hair-vs-Hair answers; Cageside Seats / WrestleZone
  (CM Punk 2K26 Hair-vs-Hair pitch); in-hand: `bannon-100-a1-sdb-textures.md`,
  `bannon-missing-tier0-sdb.md`, `bannon-weapons-cages-matchtypes-menus-part-menus.md`,
  `bannon-creator-freedom.md`, `bannon-2k-art-replacement-map.md`,
  `bannon-hidden-systems-catalogue.md`.
- RDR2: NeoSeeker tips (stage times, tonic stacking); GosuNoob (7 hair / 11 beard stages,
  tonic $3.75); GameRevolution (full style lists, lengths per style); HowToVideoGame
  (2026 guide, natural cap 7, tonic to 10, pomade 5d/2d, Online no-growth); GameFAQs
  (hair max 7, beard max 10); PowerPyx (3 barber locations).
