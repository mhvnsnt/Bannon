# HUNT BATCH D2 — Book-original moveset characters missing models (17)

**Lane:** Bannon model-count · **Date:** 2026-11-21 ~18:15 EST · **Sources read (read-only):** `bannon-roster-completeness/docs/mapping_481.json` + `BOOK_MATCHES*.md`, `bannon-canon-docfix/CANON_NAMES_SUGGESTIONS.md`, `bannon-verify-and-complete/lanes/bookchar-numbers/canon/*.orig`, `bannon-canon-alias/bannon/` full book texts (Books 1–7) + `BANNON_v150.src.html` `_addChar` bios, `bannon-canon-resweep/RESWEEP_REPORT.md`, `bannon-model-count/count_webupgrade.json` (93 keys) + `model_sources_webupgrade_2026-11-21.json`, `creator-koc2-renders/glb/` (155 KoC2 GLBs).

## Headline finding: 12 of the 17 are NOT pure originals

The 481 mapping carries **proposed** book matches for 12 of these 17. Per the task brief, that changes their route from MAKE to **FIND-first** — with one big caveat (below). The 3 Masterpiece forms (Repetition / Thinker / Velocity) are forms of characters who DO have proposed matches, but the forms themselves are new persons/movements, so MAKE stays for them. Only **2 are true originals with no match at all: Mr. Zero Point and Razor Gnarly.**

### Caveat — the 481 matches are PROPOSED, not Mars-confirmed canon
Every match below was proposed by the roster-completeness lane on style/archetype fit; several are thin (name-only, or a generic KoC2 body) and several carry nationality mismatches. `BOOK_MATCHES.md` states explicitly: "Mars decides if style outweighs nationality." **FIND-first here means: confirm the match with Mars, then pull the source. Until he confirms, MAKE stays the fallback.** Nothing below was bought; no model was invented — every source named was verified present (file, tier, or GLB list).

### Caveat — the "UNDECODABLE" tier is now partly stale
The creator lane's KoC2 decode has produced **155 rigged KoC2 GLBs** (`~/workspace/creator-koc2-renders/glb/`, 55-bone, game's own skinning) plus cracked body textures. Four of this batch's proposed sources are ALREADY in that bank as GLBs: **Tenryu, Nakajima, Wataru Inoue, Nakamura**. BUT Mars flagged a head-size/squash defect in the KoC2 renders (~18:09, Nakamura's head super small, body squashed into torso) and ordered an audit of all 155 — **verify proportions against the source before wiring any KoC2 GLB into the game.**

### Standing flags
- **Tripo3D access is a PENDING question for Mars — flagged everywhere it appears below, never assumed.**
- Daz 3D Genesis: Mars HAS Daz access — usable now.
- PR #268 technique = donor-blend presets (body-morph an existing model).
- **Placeholders are FALLBACK ONLY, clearly labeled NOT canon.** All picks are from the 93 keys in `count_webupgrade.json` (`union_model_keys`).

---

## Route summary

| # | Character | 481 proposed match | Route | Best source / donor |
|---|---|---|---|---|
| 1 | LUCHADOR_RELAMPAGO | #256 Mascara Eagle (KoC2, UNDECODABLE) | FIND-first (thin pair match) / MAKE | No Eagle GLB in bank → MAKE: EL_GRANDE_AMERICANO donor |
| 2 | LUCHADOR_TRUENO | #257 Mascara Eagle Jr. (KoC2, UNDECODABLE) | FIND-first (thin pair match) / MAKE | No Eagle Jr. GLB in bank → MAKE: EL_TORO_DE_ORO donor |
| 3 | MASATO_IIDA | #19 Akira Maeda (LOW, VPW2 in repo); alt #18 Hashimoto | FIND-first | VPW2 Maeda in repo; KoC2 `shinya-hashimoto.glb` in bank (alt) |
| 4 | MR_ZERO_POINT | none | **MAKE** (true original) | Daz Genesis; donor CACTUS_JACK |
| 5 | RAJA_ASCENDANT | #297 Shinsuke Nakamura (**HIGH — WWE 2K22 in hand**) | FIND-first | 2K22 Nakamura in hand + KoC2 `shinsuke-nakamura.glb`; needs blue re-skin |
| 6 | RAZOR_GNARLY | none | **MAKE** (true original) | Donor GRAVE (Gangrel); Daz for face/coat |
| 7 | REY_FUEGO | #21 Hayabusa (LOW, VPW2 in repo) | FIND-first | VPW2 Hayabusa in repo; no KoC2 GLB |
| 8 | RYUJI_TATSU | #6 Genichiro Tenryu (LOW, VPW2 in repo) | FIND-first | VPW2 Tenryu + KoC2 `genichiro-tenryu.glb` in bank |
| 9 | SHAOLIN_SHADOW | #295 Katsuhiko Nakajima (KoC2, UNDECODABLE) | FIND-first | KoC2 `katsuhiko-nakajima.glb` IN BANK (tier stale) |
| 10 | SLICK_WILLY | #299 Wataru Inoue (KoC2, UNDECODABLE) | FIND-first | KoC2 `wataru-inoue.glb` IN BANK (tier stale) |
| 11 | SPIKE | #283 Leomond Spiky (KoC2, UNDECODABLE; name-only) | FIND-thin / **MAKE** | No Spiky GLB in bank; `tomoki-spike.glb` UNVERIFIED (no 481 entry) |
| 12 | TANK_SHACKLE | #261 Muscle Monster (KoC2, UNDECODABLE) | FIND-thin / **MAKE** | No Muscle Monster GLB in bank |
| 13 | THE_REPETITION | Form of Captain Unity (#205 D-Lo Brown) → **Andy Warhol** | **MAKE** (form; no game has Warhol) | Tripo3D/custom only — blocked on Mars's Tripo3D call |
| 14 | THE_THINKER | Form of Yorkshire Grit (#10 Brody) → **Auguste Rodin** | **MAKE** (form; no game has Rodin) | Tripo3D/custom only — blocked on Mars's Tripo3D call |
| 15 | THE_VELOCITY | Form of Machine Tiger (#20 Kawada) → Futurist Manifesto | **MAKE** (form; movement, not a person) | Donor STICK_UP (cyborg) + PAC; base Tiger model still missing |
| 16 | TIGHTROPE | #332 generic female wrestler (KoC2, UNDECODABLE; thin) | FIND-thin / **MAKE** | No generic-female GLB in bank |
| 17 | YORKSHIRE_GRIT | #10 Bruiser Brody (LOW, VPW2 in repo) | FIND-first | VPW2 Brody in repo |

---

## 1. LUCHADOR_RELAMPAGO — "Relámpago · Luchador Twin"

**Book description.** One half of The Luchador Twins, "High-flying indie duo (two unnamed individuals)" (`BOOK_MATCHES_133-307.md`). Book 5: "The Luchador Twins: Using [LOW GRAVITY] boots to stay in the air indefinitely"; "The Luchador Twins (NWC High Flyers) vs. The Bash Brothers (Spike & Hammer)." Game bio: "Lightning of the twin duo — blinding tope speed and tandem aerial chaos." Lean high-flyer (`musc 0.5, fat 0.1`), purple/blue palette (`col 0x1a0d3a, accent 0x33ccff`). Relámpago = lightning (the fast one); Trueno = thunder (the heavier one).

**481 check — PROPOSED match, route changes to FIND-first (thin).** Canon #256 マスカラ・イーグル (Mascara Eagle, KoC2, UNDECODABLE): "Mascara Eagle and his Jr. are a matched masked-eagle pair; the Luchador Twins are the book's high-flying indie duo (paired with #257)." Thin: a matched masked pair fits a matched masked duo; no style evidence beyond that. **No Mascara Eagle GLB exists in the 155-KoC2 bank**, so the FIND route currently dead-ends at the KoC2 decoder.

**MAKE route.** Body-morph donor-blend (PR #268 technique): **EL_GRANDE_AMERICANO** (2K26 JOEMASHUPS mod, rigged, masked lean luchador) as the base body + mask, re-skinned to Relámpago's purple/blue with a lightning-bolt mask motif. Tripo3D for a distinct lightning mask — **pending Mars's Tripo3D call, flagged not assumed**. Daz Genesis alternate for the base body. Build both twins from one donor-blend preset (they're twins) with palette + mask differences.

**PLACEHOLDER (fallback only — NOT canon): EL_GRANDE_AMERICANO.** Masked lean luchador high-flyer; the closest body + mask match in the 93. Gap: wrong mask design and colors (red/white/blue vs purple/blue lightning).

## 2. LUCHADOR_TRUENO — "Trueno · Luchador Twin"

**Book description.** The other twin. Game bio: "Thunder of the twin duo — the heavier, harder-landing mirror of his brother." Slightly heavier than Relámpago (`musc 0.56, fat 0.12`), red/gold palette (`col 0x3a0d1a, accent 0xffcc00`). Same book evidence as Relámpago (the twins are never separated in the books).

**481 check — PROPOSED match, route changes to FIND-first (thin).** Canon #257 マスカラ・イーグルＪｒ． (Mascara Eagle Jr., KoC2, UNDECODABLE), paired with #256. Same thinness, same dead end: **no Eagle Jr. GLB in the bank**.

**MAKE route.** Same twin preset as Relámpago, donor **EL_TORO_DE_ORO** (masked luchador in the 93; gold in the name/palette fits Trueno's gold accent) blended slightly heavier than the Relámpago build. Tripo3D for a thunder mask — **pending Mars's Tripo3D call**. Daz alternate.

**PLACEHOLDER (fallback only — NOT canon): EL_TORO_DE_ORO.** Masked luchador, gold-accented, slightly heavier build than El Grande Americano — matches Trueno as the heavier, gold-accented twin. Gap: wrong mask design (bull vs thunder).

## 3. MASATO_IIDA — "The Silent Samurai" → "The Ronin" → "The Shogun"

**Book description.** "Masato Iida ('The Silent Samurai') — JPCW talent. Moves: The Bushido Code, The Iron Grip, The Rising Sun Driver, The Shogun's Submission." (Book 2.) Book 4: "'The Samurai,' a disciplined pacifist who breaks his code (decapitates the zombified Shaolin Shadow with a neck-aimed Kinshasa) and becomes **The Ronin**, embracing Sun Tzu's *The Art of War*"; catchphrase "BIYATCH!" (channeling Okada/Nakamura) after a good Kinshasa. Book 5: "'The Shogun,' honor-bound JPCW samurai… Fights 'Strong Style.' Finishers: Baisiku Knee, Rising Sun Driver (Kneeling Reverse Piledriver), The Shogun's Submission (High-angle Crossface), Iron Grip (Cobra Clutch)." Game bio: "Honorable enforcer — JPCW strong-style, honor code intact." Striker, `musc 0.72, fat 0.2`, dark brown/silver palette, SHORT hair, TRUNKS.

**481 check — PROPOSED match, route changes to FIND-first.** Canon #19 Akira Maeda (LOW, VPW2 in repo): "Maeda is a stoic shoot-style martial artist (192 cm / 115 kg) built on stiff kicks, suplexes and submissions; Iida is the stoic strong-style striker whose Bushido Code kicks, Cobra Clutch and Shogun's Submission crossface test opponents' integrity. (Alternate: #18 Shinya Hashimoto.)" Strong style fit, no nationality gap (both Japanese). **Bonus: the alternate #18 Hashimoto already has a KoC2 GLB in the bank (`shinya-hashimoto.glb`)** — usable if Mars prefers the Hashimoto read or the Maeda VPW2 model proves too low-tier.

**MAKE route (fallback).** Donor-blend **RONIN** (No Mercy rigged model in the 93 — a samurai-bodied character, and Iida literally becomes "The Ronin" in Book 4) with a Daz Genesis face/body pass for the stoic samurai look; silver-accented dark gear per his palette.

**PLACEHOLDER (fallback only — NOT canon): RONIN.** Samurai-bodied striker already in the 93; the name and look both track Iida's Book 4 Ronin turn. Gap: not Iida's face, and no JPCW/samurai-temple gear.

## 4. MR_ZERO_POINT — "The Nihilist"

**Book description.** "Mr. Zero Point — 'The Nihilist,' LP 9 (Universalist) / Exp 7 (Seeker); Sun in Pisces, Moon in Scorpio, Mars in Gemini. Pure Chaos/Unpredictable; destructive chaos aimed only at injury, not winning — the antithesis of Bannon's structure." Entrance: "sudden power outage, static, screeching alarm; appears randomly already mid-stretch." Moves: The Chaos Strike (illegal low blow/eye rake), The Destructive Leap, The Zero Point Drop (brutal unplanned DDT), The Annihilation (repeated vicious head stomps), The End Game (deep illegal choke with ring ropes). Dies in Book 2 ("impaled on rebar during a 1hr45min crane match") yet is in the game manifest; returns in Book 5 as "Zero Point — 'The Nihilist,' NWC speedster." Game bio: "Pure chaos — the unplanned DDT from nowhere." Brawler, `musc 0.55, fat 0.3`, CARGO_PANTS, MESSY hair, grey palette. **No physical description of face, height, or build beyond this — the books define him by behavior, not looks.**

**481 check — NO match. True original. Route stays MAKE.**

**MAKE route.** **Daz Genesis primary** (Mars has Daz access; no defined face means a full custom build is the honest route): lean-chaotic build, messy hair, cargo pants, grey palette, static/glitch entrance effects handled by the engine. Donor-blend alternate: **CACTUS_JACK** (2K25 pudabrown mod, rigged — chaotic hardcore brawler frame) re-skinned grey with messy hair. Tripo3D alternate for the face — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): CACTUS_JACK.** Big chaotic hardcore brawler; the closest "pure chaos, violence for its own sake" body in the 93. Gap: heavier and bearded where Zero Point is lean and undefined; no grey/static identity.

## 5. RAJA_ASCENDANT — Raja "The Ascendant"

**Book description.** "Raja 'The Ascendant': (Independent). He floated slightly off the ground (Levitation Buff). He represented Hindu Asceticism, his skin painted blue like Krishna." (Book 5, twice.) "Raja floated toward Shinobi, attempting a Yoga Strike (unblockable nerve pinch)." Cast file: "Flamboyant Striker. A powerful artistic personality who could align with Marquis's freedom. Finisher: The Dharma Driver (Backdrop Driver)." Indian (Independent), "Universal Performer." Game bio: "Flamboyant artistry — could yet align with freedom." Striker, `musc 0.62, fat 0.16`, orange/teal palette, FADE haircut, TIGHTS.

**481 check — PROPOSED match, route changes to FIND-first. STRONGEST source in this batch.** Canon #297 Shinsuke Nakamura (**HIGH tier — WWE 2K22: in_hand**, plus KoC2 present-undecodable): "Nakamura is a flamboyant charismatic striker/showman; Raja is the book's flamboyant striker/showman. (Alternate: #154 Curry Mask.) Caveat: Nakamura is Japanese, Raja is Indian — style/showmanship fit, nationality mismatch." **Also: KoC2 `shinsuke-nakamura.glb` IS in the 155 bank.** Two independent sources exist — but both are Nakamura's body/face, and Raja is Indian with blue Krishna-painted skin, so either source needs a heavy re-skin (blue body paint, Indian features) and Mars's call on the nationality gap. Note: Mars flagged the KoC2 Nakamura render's head as super small / body squashed (~18:09) — verify proportions before wiring.

**MAKE route (fallback).** Daz Genesis: flamboyant striker build, blue body paint (Krishna), Indian features, levitation-ready rig (floating idle). Donor-blend alternate: **AJ_STYLES** (flamboyant striker/showman frame) with a blue re-skin.

**PLACEHOLDER (fallback only — NOT canon): AJ_STYLES.** Lean flamboyant striker/showman — the closest style + build match in the 93. Gap: no blue skin, not Indian, no levitation.

## 6. RAZOR_GNARLY — "Razor · Coven"

**Book description.** Member of the Coven of Gnarly (Book 5 Pt 2, Ch. 55): "a brooding, gothic collective that embodies the 'Vampire/Emo' aesthetic of the late 90s." Razor's introduction: **"Razor: He had long blonde hair, a manic grin, and looked like he would stab his own mother for a title shot. Role: The Opportunist."** "Razor drew a concealed steel chair"; "Razor laughed. He swept his hair back"; "Razor & Crux: The heavy hitters in trench coats." Game bio: "Edges and cuts — the Coven's striker, all blades and bad intentions." Striker, `musc 0.62, fat 0.14`, black/red palette, LONG_TIGHTS, SHORT hair (game value conflicts with the book's long blonde hair — **the book wins**).

**481 check — NO match. True original. Route stays MAKE.** ⚠️ Correction guard: the "Archetype: Scott Hall / Razor Ramon" line in Book 5 Pt 2 (line ~2550) belongs to **Vato**, a different character — NOT Razor Gnarly. Do not route Razor Gnarly to Scott Hall on that basis. (Book 6's "Razor" is also a different character — the Brood/Edge-homage gatekeeper at El Santuario.)

**MAKE route.** Donor-blend **GRAVE** (Gangrel, 2K20 JOEMASHUPS mod, rigged — the Coven's own vampiric leader, already in the 93; gothic vampire with long hair) recolored blonde, with a trench coat added and the manic-grin face done in **Daz Genesis** (Mars has access). Tripo3D alternate for the face — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): GRAVE.** Same faction, same gothic-vampire aesthetic, long hair, pale — the closest look in the 93 by a wide margin. Gap: Gangrel's face/hair color (dark, not long blonde) and no trench coat.

## 7. REY_FUEGO — "El Beso del Sol"

**Book description.** "The Lucha Legend, returning from Book 3. Currently 'retired,' running a roadside taco truck while still wearing his mask under a stained apron. Grumpy mentor archetype." (Book 6.) Lucha Libre circuit: Rey Fuego, El Toro de Oro, Sombra Negra represent "Expressive Freedom." Book 2: freedom-stakes match vs The Silver Blade; Book 5: Bannon must beat him in the Tower of Babel Fatal 4-Way. Game bio: "Joyful performance — aéreo, high-flying showmanship." High-flyer, `musc 0.55, fat 0.12`, red/gold palette, TIGHTS. Finisher: springboard 450 splash El Beso del Sol. **Masked veteran luchador; older/grumpier than the twins.**

**481 check — PROPOSED match, route changes to FIND-first.** Canon #21 Hayabusa (LOW, VPW2 in repo): "Hayabusa is a masked daredevil high-flyer (183 cm / 106 kg) famous for the Phoenix Splash off the top; Fuego is the masked lucha tecnico high-flyer whose finisher is the springboard 450 splash El Beso del Sol." Strong style fit (masked daredevil + top-rope splash finisher); nationality gap (Japanese vs Mexican luchador) needs Mars's call. **No Hayabusa GLB in the 155 KoC2 bank** — VPW2 is the only source, LOW tier.

**MAKE route (fallback).** Donor-blend **EL_GRANDE_AMERICANO** (mask) + **RICOCHET** (elite high-flyer body) with a red/gold re-skin and an aged/veteran face pass in Daz Genesis (he's a retired legend, not a young flyer).

**PLACEHOLDER (fallback only — NOT canon): RICOCHET.** The premier high-flyer body in the 93; springboard-450 aerial style matches El Beso del Sol. Gap: unmasked, and younger/slicker than the grumpy retired legend.

## 8. RYUJI_TATSU — "The Dragon"

**Book description.** "'The Dragon' Ryuji Tatsu — The Physical Wall; rugged veteran, toughness/durability; forces Atlas to use all his power; represents the old guard Stan is modernizing. Style: Power Brawler/Endurance. Signatures: The Dragon Chop (open-hand chest slaps), The Lariat from Hell (massive running clothesline). Finishers: The Tatsu Bomb (sit-out powerbomb held high), The Death Valley Driver." Book 5: co-runs the rebuilt Samurai Temple dojo with Iida. Game bio: "The physical wall — endurance made flesh." Powerhouse, `musc 0.8, fat 0.42` (big, thick), green/red palette, SINGLET, SHORT hair.

**481 check — PROPOSED match, route changes to FIND-first.** Canon #6 Genichiro Tenryu (LOW, VPW2 in repo + KoC2 present-undecodable): "Tenryu is the rugged veteran power brawler (189 cm / 120 kg) famous for stiff chops and the lariat; Tatsu is the rugged veteran 'Physical Wall' whose signatures are the Dragon Chop and the Lariat from Hell." Near-perfect style fit, no nationality gap. **KoC2 `genichiro-tenryu.glb` IS in the 155 bank** — two sources (VPW2 LOW + KoC2 GLB). Verify KoC2 proportions per the squash audit before wiring.

**MAKE route (fallback).** Donor-blend **RUSEV** (2K26 JOEMASHUPS mod, rigged — thick rugged powerhouse, the "physical wall" build) with a Daz Genesis veteran-face pass (rugged, older) and green/red singlet.

**PLACEHOLDER (fallback only — NOT canon): RUSEV.** Big thick rugged powerhouse; the closest "physical wall" body in the 93. Gap: not Japanese, no Dragon Chop identity.

## 9. SHAOLIN_SHADOW — "Technical Assassin"

**Book description.** "The Shaolin Shadow — LP 7/Exp 4. Chinese/JPCW asset. Technical Assassin, disciplined expert used to counter Marquis's versatility. Style: Technical Striker/Limb Targeting. Finisher: The Iron Palm (Open-Hand Strike)." Book 4: returns as a lobotomized "Hollow Point" zombie; "effectively decapitated internally by Iida's neck-aimed Kinshasa." Game bio: "Limb-targeting striker — counters versatility with precision." Striker, `musc 0.62, fat 0.1`, black/gold palette, TIGHTS, BALD.

**481 check — PROPOSED match, route changes to FIND-first.** Canon #295 Katsuhiko Nakajima (KoC2, UNDECODABLE): "Nakajima is a kick-heavy strong-style striker; the Shaolin Shadow is the book's technical striker who targets limbs." (Alternate: #426 generic karate striker.) Caveat: Nakajima is Japanese, the Shadow is Chinese. **KoC2 `katsuhiko-nakajima.glb` IS in the 155 bank — the UNDECODABLE tier is stale for this entry.** Verify proportions per the squash audit before wiring.

**MAKE route (fallback).** Donor-blend **MASTER_SENSEI** (AshLanev2 rigged — disciplined martial-arts master) with a black/gold re-skin and a bald head; **KAGE** (No Mercy rigged shadow/ninja body) as the alternate donor. Daz Genesis for a Chinese-featured face.

**PLACEHOLDER (fallback only — NOT canon): MASTER_SENSEI.** Disciplined martial-arts master, striker build — the closest look + discipline match in the 93. Gap: no Iron Palm identity, not the Shadow's face.

## 10. SLICK_WILLY — "'Slick' Willy"

**Book description.** "Slick Willy is the book's indie technical wrestler." Extended roster: "Jobber / Fall Guy." Book 5: "Slick Willy is already in the ring, stretching. He looks annoyed." Paired with Viper in the books ("Slick Willy/Viper are pairs"). Game bio: "A silver-tongued ring general — every escape looks like luck until you realize he planned it three moves ago." Technician, `musc 0.56, fat 0.18`, navy/silver palette, LONG_TIGHTS, FADE haircut. **Thin book presence — no physical description beyond the indie-technician identity.**

**481 check — PROPOSED match, route changes to FIND-first.** Canon #299 Wataru Inoue (KoC2, UNDECODABLE): "Inoue is a smooth technical wrestler; Slick Willy is the book's indie technical wrestler." Style-only fit (smooth technician ↔ indie technician). **KoC2 `wataru-inoue.glb` IS in the 155 bank — the UNDECODABLE tier is stale for this entry.** Verify proportions per the squash audit before wiring.

**MAKE route (fallback).** Donor-blend **CHRIS_JERICHO** (2K25 SES_HEAD mod, rigged — silver-tongued ring general, technician) with a navy/silver re-skin and fade haircut; Daz Genesis for the face.

**PLACEHOLDER (fallback only — NOT canon): CHRIS_JERICHO.** Silver-tongued technician ring general — the closest character + build match in the 93. Gap: Jericho's face/fame; Willy is an indie nobody by design.

## 11. SPIKE — "Spike · Bash Brother"

**Book description.** "The Bash Brothers (Two massive, unfactioned bikers named Spike and Hammer)." (Book 4 Pt 2.) "The Bash Brothers (Spike & Hammer - Bikers) vs. The High Rollers (Dice & Chip - Gambler Gimmick)"; "Spike hits a Chain-Wrapped Lariat off the top" in a Doomsday Device variant. Enforcers/security for the Iron Directorate ("Might Makes Right"). Game bio: "The heavier Bash Brother — swings first, asks nothing." Powerhouse, `musc 0.9, fat 0.3`, TRUNKS, BALD, dark brown/red palette.

**481 check — PROPOSED match, but NAME-ONLY and thin; effectively MAKE.** Canon #283 Leomond Spiky (KoC2, UNDECODABLE): "'Spiky' matches Spike's name; Spike is one of the Bash Brothers biker brawlers (paired with #171 as Hammer)." The match is the name pun, nothing more. **No Leomond Spiky GLB in the 155 bank.** Note: `tomoki-spike.glb` DOES exist in the bank — but there is **no Tomoki Spike entry in mapping_481**, so its identity is unverified; check what/who it is before treating it as a Spike source. Do not assume.

**MAKE route.** Donor-blend **BRON_BREAKKER** (big powerhouse brawler frame) or **TITAN** (giant frame) with **Daz Genesis** for the biker build-out: leathers, chain (his Chain-Wrapped Lariat is signature), bald head, heavier gut. Tripo3D alternate for the biker gear — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): BRON_BREAKKER.** Massive powerhouse brawler with short hair; the closest heavy-hitter frame in the 93. Gap: no biker leathers, no chain, not bald.

## 12. TANK_SHACKLE — "Tank · Shackle IV"

**Book description.** Shackle IV, "The Zombie": "Shackle IV (Tank): He was heavier. He climbed up. He attempted a Whisper in the Wind (corkscrew moonsault). He under-rotated." "Shackle III and Shackle IV wore the chainmail hoods, but their movements were jerky, uncoordinated, and terrifyingly strong." "Shackle IV just hugged Maime, trying to drown him, smiling his vacant smile in the dark water." "Tank (Shackle IV, wandering aimlessly)"; "Shinobi used Tank (Shackle IV) as a human shield." Book 5: "Shackle IV hits a Piledriver onto cinder blocks." A lobotomized Hollow Point zombie enforcer: fearless, feels no pain, "stupid strength." Game bio: "The fourth Shackle is a rolling fortress — no finesse, all forward, and impossible to move." Powerhouse, `musc 0.94, fat 0.32` (the biggest build in this batch), TRUNKS, BALD, dark olive palette, dark skin tone.

**481 check — PROPOSED match, but archetype-only and thin; effectively MAKE.** Canon #261 Muscle Monster (KoC2, UNDECODABLE): "A muscle monster is a big unstoppable brute; Tank is the book's fearless zombie enforcer who feels no pain. (Alternate: #231 Big Stamina.)" Generic-big-guy fit only. **No Muscle Monster GLB in the 155 bank.**

**MAKE route.** Donor-blend **TITAN** (AshLanev2 giant, rigged — the biggest frame in the 93) for the rolling-fortress body, with **STICK_UP** (Cyborg Stick-Up, rigged) cyborg/zombie part references for the Hollow Point look, and **Daz Genesis** for the chainmail hood + vacant zombie face. The chainmail hood is the signature visual — get it right. Tripo3D alternate — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): TITAN.** The biggest powerhouse body in the 93; matches Tank's "rolling fortress, impossible to move" frame. Gap: no zombie look, no chainmail hood, not the vacant-smile Hollow Point.

## 13. THE_REPETITION — "The Repetition · Masterpiece" (Andy Warhol)

**Book description.** Book 4 (1) line 2524: "New Name: 'The Repetition' (Andy Warhol / Pop Art Drone)." Captain Unity transformed by Transmorphic Ink (also lines 2615, 2977; extended roster: "Pop Art Drone / Andy Warhol"). "Wrestles on-screen — beat Agent Canuck." "The Repetition (Warhol), The Thinker (Rodin), and The Velocity (Futurist) surrounded the ring." "Bannon… powerbombed The Repetition onto the others." "The Gallery blocked his path. His former hires—The Repetition, The Thinker, and The Velocity—stared at him with dead, artistic eyes." Game bio: "Does the same devastating sequence until it works — inevitability as a finisher." Technician, `musc 0.6, fat 0.16`, black/silver palette, LONG_TIGHTS. **A distinct FORM of Captain Unity (D-Lo Brown, canon #205), but Warhol is a new real person needing a model as a distinct form.** (Canon audit 2026-11-21 ~18:10 confirms: "Warhol/Rodin (no models)" — awaiting Mars's rulings.)

**481 check — no direct match (Warhol is not in the 481). Route stays MAKE.** The base character (Captain Unity) has a proposed match (#205 D-Lo Brown, No Mercy model in repo), but the Warhol form is a different person.

**MAKE route.** **Tripo3D / custom build only — no game has Warhol** (per `BOOK_MATCHES.md`). Blocked on Mars's Tripo3D call — **flagged, not assumed**. Daz Genesis alternate for the Warhol face (pale, white/silver hair) on a technician body; donor-blend **STING** (pale painted face) for the pop-art pallor. Pop-art color blocking (Campbell's-soup reds/yellows or silkscreen brights) is the attire direction.

**PLACEHOLDER (fallback only — NOT canon): STING.** Pale painted face echoes Warhol's white-haired pop-art look; veteran technician build. Loose match — flagged as such. Gap: no Warhol face, no pop-art colors, wrong persona entirely (crow gimmick vs pop-art drone).

## 14. THE_THINKER — "The Thinker · Masterpiece" (Auguste Rodin)

**Book description.** Book 4 (1) line 2526: "New Name: 'The Thinker' (Rodin / Brutalist Statue)." Yorkshire Grit transformed (also lines 2623, 2977, 3568; extended roster: "Brutalist Statue / Rodin"). "Wrestles on-screen — beat Lion of Punjab." Book 4 Pt 2: "Yorkshire Grit (The Thinker)" holding a sledgehammer. "He chopped The Thinker down." Game bio: "Chess to everyone else's checkers — sets traps five moves deep." Technician, `musc 0.58, fat 0.16`, black/gold palette, LONG_TIGHTS. **A distinct FORM of Yorkshire Grit (Bruiser Brody, canon #10), but Rodin is a new real person needing a model as a distinct form.** (Canon audit 2026-11-21 ~18:10: "Warhol/Rodin (no models)" — awaiting Mars's rulings.)

**481 check — no direct match (Rodin is not in the 481). Route stays MAKE.** The base character (Yorkshire Grit) has a proposed match (#10 Brody, VPW2 in repo), but the Rodin form is a different person — a brutalist statue.

**MAKE route.** **Tripo3D / custom build only — no game has Rodin** (per `BOOK_MATCHES.md`). Blocked on Mars's Tripo3D call — **flagged, not assumed**. Daz Genesis alternate for the Rodin face (bearded sculptor) on a stone-textured body; donor-blend **STONE_CORE** (No Mercy rigged — stone-bodied) for the brutalist-statue frame, with the sledgehammer as an accessory. The Thinker pose (chin on fist) is the entrance/taunt identity.

**PLACEHOLDER (fallback only — NOT canon): STONE_CORE.** Stone-bodied rigged model — the closest "brutalist statue" body in the 93. Gap: no Rodin face, no sledgehammer, no Thinker pose.

## 15. THE_VELOCITY — "The Velocity" (Futurist Manifesto)

**Book description.** Book 4 (1) line 2528: "New Name: 'The Velocity' (Futurist Manifesto)." **Machine Tiger transformed.** Basis is a movement/document, not a named person (Marinetti authored the Futurist Manifesto but is never named) — borderline, flagged for Mars. "THE VELOCITY: (Vibrating) 'Speed. Violence. Speed.'" "The Futurist attacked with blinding speed." "The Velocity was a blur of geometric angles, hitting knee strikes that cut like glass." Finisher: "a Calculated Trajectory (a running knee calculated to the millimeter)." Book 4 Pt 2: "Machine Tiger (The Velocity) was vibrating with robotic intensity"; "Cyborg-augmented gatekeeper of Layer 3 (The Factory); exo-skeleton wired into the factory machinery"; "Tiger moved with blinding speed, enhanced by the hydraulic exo-skeleton." Game bio: "Pure speed as a philosophy — never stops moving, strikes in bursts, gone before you counter." High-flyer, `musc 0.5, fat 0.1` (leanest in this batch), dark navy/teal palette, SINGLET.

**481 check — no direct match. Route stays MAKE (form).** The base character (Machine Tiger) has a proposed match (#20 Kawada, VPW2 LOW in repo) — **but Machine Tiger itself still has no model**, so Velocity cannot be a simple re-skin until the Tiger base lands. Build order matters: Tiger first, Velocity as the cyborg form.

**MAKE route.** Donor-blend **STICK_UP** (Cyborg Stick-Up, rigged — the only cyborg model in the 93) for the exo-skeleton/hydraulic look, blended toward **PAC** (lean lightning-fast high-flyer) for the speed build; **Daz Genesis** for the Futurist geometric-angle detailing. Tripo3D alternate for the geometric look — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): STICK_UP.** The only cyborg in the 93 — matches the exo-skeleton/hydraulic identity. Gap: heavier build than Velocity's lean frame, no Futurist geometry, wrong face.

## 16. TIGHTROPE — Tightrope (Jayda Neeley)

**Book description.** "Tightrope (Jayda Neeley) — Female free agent, 'Reckless Freedom Seeker,' Legion of Assets member." Book 2 teaser + free-agents list; "not in the locked 41 (appears only in the Book 2 teaser + free-agents list, not in the manifest)." Game bio: "A wire-walker with no net and no plan — chaos as an art form." High-flyer, female (`fem 1, hips 1.02, glutes 1.08, waist 0.86, bust 0.72`), `musc 0.55, fat 0.12`, pink/cyan palette, SINGLET_2TONE, PONYTAIL. **The book's only female filler with no defined look or nationality — just "Reckless Freedom Seeker."**

**481 check — PROPOSED match, but THIN (gender-only); effectively MAKE.** Canon #332 女子レスラー (generic female wrestler, KoC2, UNDECODABLE): "The KoC2 entry is a generic female wrestler with no other identity, and Tightrope is the book's only female filler with no defined look or nationality… so the blank-slate model fits her where it fits no one else (thin match: gender + no conflicting traits only)." **No generic-female GLB in the 155 bank.**

**MAKE route.** Donor-blend **KELLY_KELLY** (2K26 JOEMASHUPS mod, rigged — athletic female high-flyer) with a pink/cyan re-skin and ponytail; **Daz Genesis** for the face (no defined look = full custom is honest) and wire-walker balance-pole/taunt identity. Tripo3D alternate — **pending Mars's Tripo3D call**.

**PLACEHOLDER (fallback only — NOT canon): KELLY_KELLY.** Athletic female high-flyer build — the closest body match in the 93 for a female aerialist. Gap: not Jayda Neeley, no wire-walker identity, wrong colors.

## 17. YORKSHIRE_GRIT — "Hardcore Independent"

**Book description.** "The Yorkshire Grit — LP 1/Exp 5. British, hardcore independent; distrusts all structure, fights on principle. Style: Hardcore Brawler. Finisher: The Crucible (Unannounced Piledriver)." Book 3 Tag Match of Isolation role. Game bio: "The wildcard — pints, bricks and a chin made of quarry stone." Brawler, `musc 0.6, fat 0.4` (stocky), CARGO_PANTS, BALD, brown/tan palette. His Rodin form is The Thinker (see #14).

**481 check — PROPOSED match, route changes to FIND-first.** Canon #10 Bruiser Brody (LOW, VPW2 in repo): "Brody is a wild hardcore brawler (198 cm / 135 kg) famous for distrusting promoters and fighting on his own terms; the Grit is the hardcore independent who distrusts all structure and fights on principle. (Alternate: #192 Steve Corino… Alternate: #175 The Gladiator.) Caveat: Brody is American, the Grit is Yorkshire." Strong personality/style fit; nationality gap needs Mars's call. **No Brody GLB in the 155 KoC2 bank** — VPW2 LOW is the only source.

**MAKE route (fallback).** Donor-blend **BRUNO** (western-heart rigged model in the 93 — note: the 481 canon_name for Brody is "Bruno Feral," so the name tracks, but **verify visually that BRUNO is the Brody-adjacent body before using it as the donor**) or **CACTUS_JACK** (hardcore brawler frame) with a Daz Genesis pass for the bald, stocky, pints-and-bricks Yorkshire look.

**PLACEHOLDER (fallback only — NOT canon): BRUNO.** Name tracks the Brody basis ("Bruno Feral"); brawler build in the 93. Gap: visual identity unverified against the Brody model — check before relying on it; alternate placeholder CACTUS_JACK (hardcore brawler, stocky).

---

## Flags for Mars / the count lane

1. **12 route changes:** this batch was filed as "book originals — MAKE," but 12/17 carry proposed 481 matches. The strongest FINDs: **Raja (Nakamura, HIGH, 2K22 in hand + KoC2 GLB)**, **Tatsu (Tenryu, VPW2 + KoC2 GLB)**, **Shaolin Shadow (Nakajima KoC2 GLB)**, **Slick Willy (Inoue KoC2 GLB)**, **Iida (Maeda VPW2; Hashimoto KoC2 GLB as alternate)**, **Grit (Brody VPW2)**, **Rey Fuego (Hayabusa VPW2)**. The thin ones (twins/Eagle pair, Spike/Spiky name pun, Tank/Muscle Monster, Tightrope/generic female) are FIND-in-name-only until the KoC2 decoder reaches them — MAKE is the practical route for those four.
2. **Mars's call needed on the matches themselves** (style vs nationality, esp. Nakamura→Raja, Brody→Grit, Hayabusa→Fuego, Nakajima→Shaolin) and on **Tripo3D access** (blocks the Warhol/Rodin forms outright — no game has them).
3. **KoC2 GLB caveat:** four FIND sources sit in the 155 bank, but Mars's ~18:09 head-size/squash flag means every KoC2 GLB needs a proportion check against the source before wiring.
4. **Build order:** The Velocity needs Machine Tiger's base model first (Tiger itself is still model-less); The Thinker needs the Grit/Brody base; The Repetition needs Captain Unity's base (D-Lo No Mercy model in repo, not yet a game model).
5. **Correction guard:** Razor Gnarly is NOT the Scott Hall/Razor Ramon archetype — that line belongs to Vato. Razor Gnarly stays a true original.
6. **`tomoki-spike.glb` in the KoC2 bank is unverified** — no mapping_481 entry; check its identity before any use as a Spike source.
7. No purchases made. No models invented. All placeholder picks are from the 93 verified `union_model_keys`.
