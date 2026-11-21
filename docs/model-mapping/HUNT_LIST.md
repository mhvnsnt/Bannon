# HUNT LIST — Canon-First Collection, Phase 1

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-canon-hunt/`
**Order (Mars, ~17:39 EST):** go through the Off the Top Rope canon, find every book
character based on a real wrestler who does NOT have a model in yet (Gangrel is the
example), then collect those wrestlers' mods from the WWE modding communities.
**Version order, newest first:** 2K26 → 2K25 → 2K24 → keep going back until found.
**Refinement (Mars, ~17:39):** pull from the modding communities SPECIFICALLY —
high-quality modders like JOEMASHUPS and others at that level. Quality community mods
are the PREFERENCE over stock in-game models; within a game version, the best modder's
version wins over the stock one. A stock in-game model is a fallback, not the preference.

**The reason this list matters (Mars, ~17:40 — the PROCEDURAL-LAST RULE):** for every
wrestler who does NOT have a real model yet, the procedural Three.js model goes to the
VERY LAST attire slot as a legacy thing, and they need an actual high-grade model as
the FIRST attire, the default. Every wrestler on this list needs a real model found —
that real model becomes their default, and whatever procedural model they have today
drops to the last slot. Same rule game-wide: procedural is never at the forefront.

**Standing rule (Mars, ~17:45):** keep adding to ALL attires and models — guys who
already have models get more, and anyone still on only a procedural 3JS model
DEFINITELY needs a real model. Part B covers the era-attire expansion for guys who
already have a model; Part H covers the procedural-only originals (Tripo3D path).

**Scope — Phase 1 is the LIST ONLY.** No downloading, no converting. Conversions wait
for the fixed converter pipeline (another lane is fixing it). Browser hunts go through
the parent. A browser hunt for Mars's ~17:45 roster list (Bret, Goldberg, HBK/HHH/Kane
eras, Undertaker mods, P. Diddy) is running in parallel.

**How this list was built (method):** every book character name was verified against
the book text itself, never from memory (Mars's Finn Mac correction). Sources:
- The roster manifest (`BannonFullRosterManifest.cpp`, 83 entries) — states
  "X Archetype" explicitly for 34 wrestler-based characters.
- A full `Archetype` grep across all seven book text files — caught 14 more
  wrestler-based characters the manifest does NOT list (The Hitman, Bill Dozer,
  Jack Crippler, Papa Bones, The Animal, The Aerialist, Donny Jr., The Secretary
  of Defense, El Toro de Oro/Batista, The Titan/Crevice, The Giant/Andre,
  Mangle, The Matador, The Phoenix).
- Mars's own rulings: "Big Dawg" Titus = Titus O'Neil, Sombra Negra = Damian
  Priest (2026-11-19 ~17:23), Finn Mac = Finn Bálor (2026-11-20 ~17:31),
  Vince McMahon → Edwin J. Kennedy, P. Diddy → Stan Combs (2026-11-20 ~17:45).
- Model status cross-checked against: `mapping_481.json` (all 481 — zero
  overlap with any hunt target; every substring hit was a false positive),
  `roster.json` (59 in-game entries — no hunt target is in the roster),
  the 2K26 payload index (57 chars — no hunt target in it), the JOEMASHUPS
  conversions (19 people, 28 GLBs — no hunt target among them), and the game
  GLB library (`assets/characters/` + `assets/models/`).

**"Has a model" means:** a converted GLB exists OR a source model file is mapped
(HIGH/MEDIUM tier). A wrestler with only a LOW/UNDECODABLE source counts as NOT
having a model. Every hunt target below was verified to have NO model anywhere —
no GLB, no source model, not in the 481, not in the 2K26 payload, not in
JOEMASHUPS, not in the game roster.

---

## Counts

| Population | Count |
|---|---:|
| Book characters in the roster manifest | 83 |
| Book characters based on a real wrestler (manifest 34 + book-only 14 + Mars-confirmed 3) | **50** (was 51 — Mangle is Jack Slade in a mask, not a separate character; re-sweep 2026-11-20) |
| — of those, HAVE a real model (15 GLB + 1 HIGH-tier source) | **16** |
| — of those, NO model anywhere → **THE HUNT LIST** | **34** (was 35 — Mangle removed as a separate target; the Funk model is still wanted as a Mangle attire for Slade) |
| PENDING Mars's confirm (Iron Tusk → Road Warrior Hawk — 2K mod hunt when confirmed) | 1 |
| Non-wrestler book character on the hunt (manager/promoter) | 1 (El Jefe / Dario Cueto) |
| Era-attire expansions (have a model, get more eras — Mars ordered + standing rule) | 11 characters |
| UNCERTAIN — needs Mars's ruling before any hunt | 11 characters (incl. The Vandal, core cast; Finxsse added by the re-sweep) + 2 spelling conflicts |
| Round-2 book-match proposals that CONFLICT with the manifest (Mars's call) | 3 |

---

## Part A — THE HUNT LIST (34 wrestlers, no model anywhere)

**Priority order:** (a) Gangrel FIRST (Mars's named example), (b) then Mars's
~17:45 named needs (Bret Hart, Goldberg), (c) then by how central the book
character is — main-story and faction-core characters before background and
one-scene ones. Faction groups are kept together where it helps the hunt.

**Per-target fields:** book character (exact book spelling) → real wrestler →
aliases for searching mod sites → era(s), oldest-is-default → games to check
(2K26 → 2K25 → 2K24 → older) → best modder source when known → book evidence.

### Tier 1 — Mars-named + faction leaders

#### 1. Grave → GANGREL — FIRST (Mars's named example)
- **Book character:** Grave — "The Vampire Lord". Faction: The Coven of Gnarly.
- **Real wrestler:** Gangrel (David Heath).
- **Search aliases:** Gangrel, David Heath, The Vampire Warrior.
- **Era (oldest-is-default):** 1998–1999 Brood debut (white puffy shirt, goblet,
  blood bath, long hair) = DEFAULT. 2000s/2010s indie + 2020s cameos later.
- **Games:** 2K26 → 2K25 → 2K24 → older (Gangrel was never on a 2K roster —
  community mod is the ONLY route; flag: no stock fallback exists).
- **Best modder source:** none known — PWM search first, then SmackTalks.
- **Book evidence:** Manifest line 81: "Vampire Lord / Gangrel Archetype".
  Book 5 Pt 2 Ch. 55 "The Coven of Gnarly & The Blood Bath": "Grave (The
  Vampiric Leader) rose from the depths. He was pale, wearing a white puffy
  shirt stained red… Role: The Vampire Lord." 36 mentions in Book 5 Pt 2,
  5 in Book 6 Pt 2. "The Swamp was no longer empty. It was occupied by the
  Brood."
- **Brood connection (per the task):** Grave leads the Coven; Razor (Edge,
  Brood era) and Crux (Christian) are his Coven-mates; Finn Mac "The Priest"
  is Brood-adjacent. The 2000s Edge hunt already running (for Razor's default)
  pairs with this one.
- **Model status:** NO model anywhere. Not in the 481, not in the 2K26 payload,
  not in JOEMASHUPS, not in the roster, no game GLB.

#### 2. The Hitman → BRET HART (Mars named him ~17:45 — NEED, no model yet)
- **Book character:** The Hitman. Guards the Medallion of Technique in the
  Hart Dungeon.
- **Real wrestler:** Bret Hart.
- **Search aliases:** Bret Hart, Bret "Hit Man" Hart, The Hitman, The Excellence
  of Execution.
- **Era (oldest-is-default):** 1985–1991 Hart Foundation (pink/black) =
  DEFAULT. 1992–1997 singles Hitman (the book's version — Montreal Screwjob
  era) is the key later attire; 2010 return later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 1271: "Guarded by
  'The Hitman' (Bret Hart Archetype) in the Hart Dungeon." Line 1272: "Hall
  Nighter (HBK) has major heat with The Hitman. The 'Montreal Screwjob'
  trauma is reopened." 47 mentions in Book 6 Pt 2; full Hitman vs Hall Nighter
  match (lines 1338–1348+).
- **Model status:** NO model anywhere.

#### 3. Bill Dozer → GOLDBERG (Mars named him ~17:45 — NEED, no model yet)
- **Book character:** Bill Dozer. Rumble entrant #29.
- **Real wrestler:** Goldberg (Bill Goldberg).
- **Search aliases:** Goldberg, Bill Goldberg, Bill Dozer.
- **Era (oldest-is-default):** 1997–1998 WCW undefeated streak (black trunks,
  bald, goatee) = DEFAULT. 2003–2004 WWE, 2016+ return later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 1568: "The Hitman
  (Bret Hart Archetype) refused to let the show start until he 'educated'
  Bill Dozer (Goldberg Archetype)." Line 1571: entrance — pyros, headbutts
  the locker-room door open, "breathing dragon fire." Line 1575: "Dozer
  charges immediately. The Spear." Line 1450 (Hitman rant): "He kicked me in
  the head! He ended my career!" — the real Bret/Goldberg history.
- **Model status:** NO model anywhere.

#### 4. Vato → SCOTT HALL / RAZOR RAMON (NWC core)
- **Book character:** Vato — "The Bad Guy". Faction: NWC.
- **Real wrestler:** Scott Hall (Razor Ramon).
- **Search aliases:** Razor Ramon, Scott Hall, The Bad Guy, Razor.
- **Era (oldest-is-default):** 1992–1995 WWF Razor Ramon (gold chains,
  toothpick, vest) = DEFAULT. 1996–1998 nWo Scott Hall, 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "The Bad Guy / Razor Ramon Archetype".
  Book 6 Pt 2: Vato in the NWC; Book 5 Pt 2 + Book 6 Pt 1. Book 6 Pt 1
  line 143 contains a conflicting line about Hall Nighter — see Part F.
- **Model status:** NO model anywhere.

#### 5. Big Cash → KEVIN NASH (NWC core)
- **Book character:** Big Cash — "The Giant". Faction: NWC.
- **Real wrestler:** Kevin Nash.
- **Search aliases:** Kevin Nash, Diesel, Big Daddy Cool, Big Sexy.
- **Era (oldest-is-default):** 1994–1995 Diesel = DEFAULT (oldest). 1996–1998
  nWo Kevin Nash (the book's NWC context) is the key later attire; 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "The Giant / Kevin Nash Archetype". Books 5
  Pt 2 + 6 Pt 2. NOTE: "The Giant" is also the descriptor of the Andre spirit
  construct in Book 6 Pt 2 — different character, see Part F.
- **Model status:** NO model anywhere.

#### 6. The Boulder → THE ROCK (Hollywood)
- **Book character:** The Boulder. Faction: Hollywood.
- **Real wrestler:** The Rock (Dwayne Johnson).
- **Search aliases:** The Rock, Rocky Maivia, Dwayne Johnson, The People's
  Champion, The Final Boss.
- **Era (oldest-is-default):** 1996–1997 Rocky Maivia = DEFAULT (oldest).
  1998–1999 Attitude Era Rock, 2000s Hollywood Rock, 2011+ later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "The Rock Archetype". Books 5 Pt 2, 6 Pt 2,
  6 Pt 1.
- **Model status:** NO model anywhere.

#### 7. Judas Messiah → CHRIS JERICHO (NWC)
- **Book character:** Judas Messiah — "The Savior". Faction: NWC.
- **Real wrestler:** Chris Jericho.
- **Search aliases:** Chris Jericho, Y2J, The Savior, Lionheart, Le Champion.
- **Era (oldest-is-default):** 1999–2001 Y2J debut (millennium countdown) =
  DEFAULT. 2000s, 2010s, AEW later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** **JOEMASHUPS** — he has a Chris Jericho '12 (LED
  jacket) character mod + entrance/victory (X post, via PWM/X — not pulled).
  Check Joe first; PWM search for other eras.
- **Book evidence:** Manifest: "The Savior / Y2J Archetype". Books 5 Pt 2,
  6 Pt 2, 6 Pt 1.
- **Model status:** NO model anywhere (Joe's '12 mod is inventoried, not in hand).

#### 8. Toxin → STING (NWC)
- **Book character:** Toxin — "The Icon". Faction: NWC.
- **Real wrestler:** Sting (Steve Borden).
- **Search aliases:** Sting, The Icon, The Vigilante, Crow Sting, Wolfpac Sting.
- **Era (oldest-is-default):** Book specifies Wolfpac Sting — 1997–1998 nWo
  Wolfpac (red/black face paint) is the PRIMARY. 1988–1991 Surfer Sting is
  the oldest era (add as an attire); 1996–1997 Crow Sting, 2010s, AEW later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first. (JOEMASHUPS has a
  "Steven Borden" mod in AEW credits — that's Sting's real name; check whether
  it's a Sting mod.)
- **Book evidence:** Manifest: "The Icon / Wolfpack Sting". Book 5 Pt 2.
  Book 6: "This chapter solidifies the New World Cult (NWC) with the addition
  of the 'Sting' archetype."
- **Model status:** NO model anywhere.

#### 9. Jack Slade → CACTUS JACK / MICK FOLEY (The Warden)
- **Book character:** Jack Slade — "The Warden". Unaligned.
- **Real wrestler:** Mick Foley (as Cactus Jack).
- **Search aliases:** Cactus Jack, Mick Foley, Mankind, Dude Love.
- **Era (oldest-is-default):** 1991–1994 WCW/ECW Cactus Jack = DEFAULT.
  1996–1998 WWF Cactus, 2000s later. (Mankind + Dude Love are the same
  performer — alternate gimmick attires, not separate hunts.)
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "The Warden / Cactus Jack Archetype". Books 4
  (Pt 1 + Pt 2), 5 (Pt 1 + Pt 2), 6 Pt 2. Book 4 line 3326: "The Warden of
  the Island — a sadistic legend (maybe a Cactus Jack or Terry Funk
  archetype)." The "maybe" is a draft line; the manifest is firm on Cactus Jack.
- **Model status:** NO model anywhere.

#### 10. "Big Dawg" Titus → TITUS O'NEIL (Mars-confirmed)
- **Book character:** "Big Dawg" Titus. LP 9/Exp 1. Finishers: The Dog Pound
  Driver + The Alpha Strike.
- **Real wrestler:** Titus O'Neil (Thaddeus Bullard).
- **Search aliases:** Titus O'Neil, Titus, The Biggest Dad.
- **Era (oldest-is-default):** 2012–2015 Prime Time Players = DEFAULT.
  2016+ later.
- **Games:** 2K26 → 2K25 → 2K24 → older (Titus was on 2K19/2K20 rosters —
  check older games if no 2K26/2K25 mod exists).
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Mars-confirmed 2026-11-19 ~17:23 (Titus is Titus O'Neil —
  NOT a filler; round-1 match #9 rejected on this basis). NOT in the manifest.
  Books 2, 4 Pt 2, 5, cast file.
- **Model status:** NO model anywhere.

### Tier 2 — Coven of Gnarly (hunt as a set with Grave)

#### 11. Jett Gnarly → JEFF HARDY
- **Book character:** Jett Gnarly — "The Enigmatic Daredevil". The Coven.
- **Real wrestler:** Jeff Hardy.
- **Search aliases:** Jeff Hardy, The Charismatic Enigma, Willow.
- **Era (oldest-is-default):** 1999–2001 Team Xtreme (with Matt + Lita) =
  DEFAULT. 2002–2006, 2008–2009, 2017+ later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Jeff Hardy Archetype". Book 5 Pt 2 Ch. 55:
  "Jett Gnarly: He wore neon armbands, baggy pants, and his face was painted
  with phosphorescent roots."
- **Model status:** NO model anywhere.

#### 12. Mokk Gnarly → MATT HARDY
- **Book character:** Mokk Gnarly — "The Broken Tactician". The Coven.
- **Real wrestler:** Matt Hardy.
- **Search aliases:** Matt Hardy, Broken Matt Hardy, Matt Hardy V1.
- **Era (oldest-is-default):** 1999–2001 Team Xtreme = DEFAULT. 2000s V1,
  Broken Matt, AEW later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Matt Hardy Archetype". Book 5 Pt 2 Ch. 55:
  "Mokk Gnarly: He stood by the fire, twitching. His hair was bleached in
  spots… muttering about 'Premonitions.'"
- **Model status:** NO model anywhere.

#### 13. Crux → CHRISTIAN
- **Book character:** Crux — "The Captain of
  Charisma". The Coven. RESOLVED (Mars ~18:03 EST 2026-11-20): it's Crux;
  "Cruz" (Book 6) was a typo.
- **Real wrestler:** Christian (Christian Cage / Jason Reso).
- **Search aliases:** Christian, Christian Cage, Captain Charisma.
- **Era (oldest-is-default):** 1998–1999 Brood debut (with Edge) = DEFAULT —
  pairs with Razor's Brood-era Edge default. 2001–2005, 2009–2014, AEW later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Christian Archetype" (spelled "Crux"). Book 5
  Pt 2 (12× "Crux"): "Crux: He wore a mesh shirt and held a 'Peep Show'
  sign." Book 6 Pt 2 (21× "Cruz"): "The 'Captain Charisma' Vampire
  (Christian Archetype)" + "Razor & Cruz" as "the snarky, opportunistic best
  friends."
- **Model status:** NO model anywhere.

#### 14. Luna → LITA
- **Book character:** Luna — "The Queen of Extreme". The Coven.
- **Real wrestler:** Lita (Amy Dumas).
- **Search aliases:** Lita, Amy Dumas, The Queen of Extreme.
- **Era (oldest-is-default):** 2000–2001 Team Xtreme (red hair, baggy cargo
  pants, thong straps) = DEFAULT. 2002–2006 later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first (women's modders
  Nattycatzz / Stassie / DivaDash are top-tier for women's models — check
  their catalogs).
- **Book evidence:** Manifest: "Lita Archetype". Book 5 Pt 2 Ch. 55: "Luna:
  She wore low-rise baggy cargo pants with the straps loose, a mesh top, and
  had bright red hair."
- **Model status:** NO model anywhere.

### Tier 3 — NWC + Administration + Shooters

#### 15. Aaron Reiner → SCOTT STEINER
- **Book character:** Aaron Reiner — "The Genetic Anomaly". Faction: NWC.
- **Real wrestler:** Scott Steiner.
- **Search aliases:** Scott Steiner, Big Poppa Pump, The Genetic Freak,
  Big Bad Booty Daddy.
- **Era (oldest-is-default):** 1993–1994 Steiner Brothers = DEFAULT.
  1997–2001 Big Poppa Pump (the book's "Genetic Anomaly" context) is the key
  later attire; 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "The Genetic Anomaly / Steiner Archetype".
  Books 5 Pt 2, 6 Pt 1. RESOLVED (Mars ~18:05 EST 2026-11-20): Aaron Reiner
  IS Scott Steiner — NOT a filler; the round-2 proposal #242 Hercules Arebin
  → Aaron Reiner is WITHDRAWN. See Part F.
- **Model status:** NO model anywhere.

#### 16. Gorgon → BIG DADDY V / VISCERA
- **Book character:** Gorgon — "The Blob", "pure mass". Unaligned.
- **Real wrestler:** Big Daddy V (also Viscera, Mabel — Nelson Frazier Jr.).
- **Search aliases:** Big Daddy V, Viscera, Mabel, King Mabel.
- **Era (oldest-is-default):** 1993–1996 Mabel = DEFAULT (oldest). 1999–2000
  Viscera, 2007–2008 Big Daddy V later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Big Daddy V Archetype". Books 5 Pt 2, 6 Pt 2.
  RESOLVED (Mars ~18:05 EST 2026-11-20): Gorgon IS Viscera / Big Daddy V —
  NOT a filler; the round-2 proposals #160 Gigantes (and #56 / #335
  alternates) → Gorgon are WITHDRAWN. Mars wants THREE era models: Mabel,
  Viscera, and Big Daddy V. See Part F.
- **Model status:** NO model anywhere.

#### 17. Sam Kennedy → SHANE McMAHON
- **Book character:** Sam Kennedy — "The Stuntman". Faction: The Administration.
- **Real wrestler:** Shane McMahon.
- **Search aliases:** Shane McMahon, Shane O'Mac, The Boy Wonder.
- **Era (oldest-is-default):** 1999–2001 Corporate Shane = DEFAULT. 2000s,
  2016+ later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Shane Archetype". Books 5 (Pt 1 + Pt 2).
  RESOLVED (Mars ~18:05 EST 2026-11-20): Sam Kennedy IS Shane McMahon
  (Vince's son) — NOT a filler; the round-2 proposal #153 Kaz Hayashi →
  Sam Kennedy is WITHDRAWN. Mars wants a YOUNG model + an OLDER model (a
  couple models of him). See Part F.
- **Model status:** NO model anywhere.

#### 18. Melissa Kennedy → CHYNA + STEPHANIE McMAHON (dual archetype)
- **Book character:** Melissa Kennedy — "The Heiress". Faction: The Administration.
- **Real wrestlers:** Chyna AND Stephanie McMahon (the character blends both).
- **Search aliases:** Chyna, Joanie Laurer, The Ninth Wonder of the World /
  Stephanie McMahon, Stephanie McMahon-Helmsley, The Billion Dollar Princess.
- **Era (oldest-is-default):** Chyna 1997–1998 DX = DEFAULT (Chyna half);
  Stephanie 1999–2001 = DEFAULT (Stephanie half). Later eras for both after.
  The hunt needs BOTH women — a Chyna mod and a Stephanie mod.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first (women's modders
  Nattycatzz / Stassie / DivaDash for both).
- **Book evidence:** Manifest: "Chyna / Stephanie Archetype". Books 5 (Pt 1 +
  Pt 2), 6 Pt 2.
- **Model status:** NO model anywhere (for either woman).

#### 19. The Dogg → ROAD DOGG (D-Generation Sex — hunt the trio together)
- **Book character:** The Dogg. Faction: The Administration (D-Generation Sex /
  The Degenerates with Triple X, Hall Nighter, Billy, X-Kid).
- **Real wrestler:** Road Dogg (Brian James).
- **Search aliases:** Road Dogg, "Road Dogg" Jesse James, The Roadie, B.G. James.
- **Era (oldest-is-default):** 1996–1998 (The Roadie → Road Dogg, DX) =
  DEFAULT. 2000s, 2010s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Road Dogg Archetype". Book 5 Pt 2. Book 6 Pt 2
  line 1301: "D-Generation Sex (Nighter, X-Kid, Dogg, Ass Man)".
- **Model status:** NO model anywhere.

#### 20. "Ass-Man" Billy → BILLY GUNN (D-Generation Sex)
- **Book character:** "Ass-Man" Billy (book spelling, with quotes + hyphen in
  the intro line; Book 6 shortens to "Ass Man"). Faction: The Administration
  (D-Generation Sex).
- **Real wrestler:** Billy Gunn (Monty Sopp).
- **Search aliases:** Billy Gunn, "Bad Ass" Billy Gunn, Mr. Ass, The One.
- **Era (oldest-is-default):** 1997–1999 New Age Outlaws ("Ass Man", "BAD ASS"
  trunks) = DEFAULT. 2000s, AEW later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Billy Gunn Archetype". Book 5 Pt 2 line 735:
  "'Ass-Man' Billy (Billy Gunn archetype): Massive, blonde, wearing trunks
  that said 'BAD ASS.'" Book 6 Pt 2: Rumble entrant #28 "Ass Man
  (D-Generation Sex)" — "The massive Billy Gunn archetype."
- **Model status:** NO model anywhere.

#### 21. X-Kid → X-PAC (D-Generation Sex)
- **Book character:** X-Kid. Faction: The Administration (D-Generation Sex).
- **Real wrestler:** X-Pac (Sean Waltman).
- **Search aliases:** X-Pac, Sean Waltman, 1-2-3 Kid, Syxx, The Kid.
- **Era (oldest-is-default):** 1993–1996 1-2-3 Kid = DEFAULT (oldest).
  1998–1999 DX X-Pac (the book's context) is the key later attire; 2000s
  X-Factor later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "X-Pac Archetype". Books 5 Pt 2, 6 Pt 2.
  Book 6 Pt 2: D-Generation Sex member.
- **Model status:** NO model anywhere.

#### 22. The Phenom → AJ STYLES (The Shooters)
- **Book character:** The Phenom. Faction: The Shooters.
- **Real wrestler:** AJ Styles (Allen Jones).
- **Search aliases:** AJ Styles, The Phenomenal One, The Phenomenal AJ Styles.
- **Era (oldest-is-default):** 2002–2005 TNA AJ Styles = DEFAULT. 2016 WWE
  debut, 2020s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "AJ Styles Archetype". Book 5 Pt 2.
- **Model status:** NO model anywhere.

#### 23. Locomotive → A-TRAIN / ALBERT / TENSAI (The Shooters)
- **Book character:** Locomotive. Faction: The Shooters.
- **Real wrestler:** A-Train (Matt Bloom — also Albert, Tensai, Lord Tensai).
- **Search aliases:** A-Train, Albert, Tensai, Lord Tensai, Matt Bloom,
  Prince Albert.
- **Era (oldest-is-default):** 1999–2001 Albert = DEFAULT. 2002–2004 A-Train,
  2012 Tensai later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "A-Train Archetype". Book 5 Pt 2.
- **Model status:** NO model anywhere.

#### 24. Big LG → LUKE GALLOWS (The Shooters)
- **Book character:** Big LG. Faction: The Shooters.
- **Real wrestler:** Luke Gallows (Andrew Hankinson).
- **Search aliases:** Luke Gallows, Doc Gallows, Festus, Big LG, The Big LG.
- **Era (oldest-is-default):** 2007–2010 Festus / Straight Edge Society =
  DEFAULT. 2014–2016 Bullet Club, 2016 WWE Club, 2020s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Luke Gallows Archetype". Book 5 Pt 2.
- **Model status:** NO model anywhere.

#### 25. Gunner → KARL ANDERSON (The Shooters)
- **Book character:** Gunner. Faction: The Shooters.
- **Real wrestler:** Karl Anderson (Chad Allegra).
- **Search aliases:** Karl Anderson, The Machine Gun, Chad 2 Badd.
- **Era (oldest-is-default):** 2014–2016 Bullet Club = DEFAULT. 2016 WWE
  Club, 2020s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Karl Anderson Archetype". Book 5 Pt 2.
- **Model status:** NO model anywhere.

### Tier 4 — Book 6 characters (Rumble + Temple + guardians)

#### 26. Jack Crippler → CHRIS BENOIT
- **Book character:** Jack Crippler — "The Ghost". Rumble entrant #10.
- **Real wrestler:** Chris Benoit.
- **Search aliases:** Chris Benoit, The Crippler, The Rabid Wolverine.
- **Era (oldest-is-default):** 1995–1999 WCW/ECW Benoit = DEFAULT. 2000–2007
  WWE (Crippler Crossface) later.
- **Games:** 2K26 → 2K25 → 2K24 → older (Benoit was never on a 2K roster —
  community mod is the ONLY route; flag: no stock fallback exists).
- **Best modder source:** **GORILLA / MrCreeperHD** — ported Benoit animations
  FREE (per the modder inventory). Check GORILLA first for a Benoit character
  mod; PWM search for others.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 1469: "Jack
  Crippler (The Ghost / Chris Benoit Archetype)." Line 1483: "Then I will
  break their necks. Crossface... for everyone." Line 1681: "ENTRANT #10:
  Jack Crippler (The Ghost)."
- **Model status:** NO model anywhere.

#### 27. Donny Jr. → RIC FLAIR + THE MIZ (dual archetype)
- **Book character:** Donny "The Wild Card" Slump Jr. (manifest: Donald Slump
  Jr. / Slump Jr.). Faction: The Administration.
- **Real wrestlers:** Ric Flair AND The Miz (the character blends both).
- **Search aliases:** Ric Flair, The Nature Boy, The Dirtiest Player in the
  Game / The Miz, Mike Mizanin, The Awesome One.
- **Era (oldest-is-default):** Flair 1980s NWA Nature Boy (robes, "WOOOOO!") =
  DEFAULT (Flair half); Miz 2006–2010 = DEFAULT (Miz half). Later eras for
  both after. The hunt needs BOTH men.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Book 6 Pt 2 line 424: "Donny Jr. (Ric Flair / Miz
  Archetype)." Book 5 line 8184: "blending the entitlement of a political
  scion with the manic, robe-wearing showmanship of the Nature Boy." Line
  8214: "We are jet-flyin', limousine-ridin', election-stealin' sons of guns!
  WOOOOO!"
- **Model status:** NO model anywhere.

#### 28. The Secretary of Defense → JBL
- **Book character:** The Secretary of Defense — "The Tycoon".
- **Real wrestler:** JBL (John "Bradshaw" Layfield).
- **Search aliases:** JBL, John Bradshaw Layfield, Bradshaw, Justin "Hawk"
  Bradshaw, Blackjack Bradshaw.
- **Era (oldest-is-default):** 1995–1997 Justin "Hawk" Bradshaw = DEFAULT
  (oldest). 2004–2009 JBL (cowboy hat, cigar, Clothesline from Hell — the
  book's version) is the key later attire; 2010s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 1 line 61: "The Secretary
  of Defense: JBL Archetype (The Tycoon) – Big cowboy hat, massive lariat
  arm." Line 971: "Beside him is The Secretary of Defense (JBL Archetype).
  He wears a cowboy hat and smokes a cigar."
- **Model status:** NO model anywhere.

#### 29. The Sacrifice → MATANZA CUETO (Temple Faction — hunt the trio together)
- **Book character:** The Sacrifice — "the monster". Faction: The Temple.
- **Real wrestler:** Matanza Cueto (played by Jeff Cobb).
- **Search aliases:** Matanza, Matanza Cueto, Jeff Cobb, The Monster Matanza.
- **Era (oldest-is-default):** 2015–2018 Lucha Underground Matanza = the only
  era (Matanza is LU-only). A Jeff Cobb mod (2010s+) is the performer
  alternate.
- **Games:** 2K26 → 2K25 → 2K24 → older (Matanza was never on a 2K roster —
  community mod is the ONLY route; flag: no stock fallback exists).
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Matanza Archetype". Book 6 Pt 1 line 221:
  "The Temple Faction: 'El Jefe' (Cueto type), 'The Matador' (Penta type),
  'The Phoenix' (Fenix type), and the monster 'The Sacrifice' (Matanza
  type)."
- **Model status:** NO model anywhere.

#### 30. The Matador → PENTA EL ZERO MIEDO (Temple Faction)
- **Book character:** The Matador. Faction: The Temple (The Lucha Brothers
  with The Phoenix).
- **Real wrestler:** Penta El Zero Miedo (Pentagón Jr.).
- **Search aliases:** Penta, Penta El Zero Miedo, Pentagon Jr., Pentagón Jr.,
  Penta El Cero Miedo.
- **Era (oldest-is-default):** 2010s Lucha Underground Pentagón Jr. =
  DEFAULT. 2019+ AEW Penta El Zero Miedo later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 800: "The Matador
  (Penta Type): Wearing a full mask, skeletons, looking terrifying." Line
  801: "> MATADOR: 'Cero... Miedo.'" Line 813: "Judas & Bannon vs. The Lucha
  Brothers (Matador & Phoenix)."
- **Model status:** NO model anywhere.

#### 31. The Phoenix → REY FÉNIX (Temple Faction)
- **Book character:** The Phoenix. Faction: The Temple (The Lucha Brothers
  with The Matador).
- **Real wrestler:** Rey Fénix.
- **Search aliases:** Rey Fenix, Fenix, Rey Fénix, The Phoenix.
- **Era (oldest-is-default):** 2010s Lucha Underground Fénix = DEFAULT.
  2019+ AEW Rey Fénix later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 803: "The Phoenix
  (Fenix Type): Masked, agile, balancing on the edge of the cliff." Line 895:
  "The Phoenix (Fenix Type): Walking the tightrope of the rafters."
- **Model status:** NO model anywhere.

#### 32. The Aerialist → WILL OSPREAY + RICOCHET (dual archetype)
- **Book character:** The Aerialist.
- **Real wrestlers:** Will Ospreay AND Ricochet (the character blends both).
- **Search aliases:** Will Ospreay, The Aerial Assassin / Ricochet, Prince
  Puma, The One and Only.
- **Era (oldest-is-default):** Ospreay 2016–2019 NJPW junior = DEFAULT
  (Ospreay half); Ricochet 2010s PWG / Lucha Underground (Prince Puma) =
  DEFAULT (Ricochet half). Later eras for both after. The hunt needs BOTH men.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** **MrHumphrey** (Discovery, PAID) does Will Ospreay
  — check first for the Ospreay half. PWM search for Ricochet + free Ospreay.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 1492: "'The
  Aerialist' (Will Ospreay / Ricochet Archetype)." Line 1500: "Match: The
  Resistance vs. The Aerialist." Line 1504: "The Aerialist is untouchable. He
  uses the ladder like a trampoline."
- **Model status:** NO model anywhere (for either man).

#### 33. Papa Bones → THE BOOGEYMAN
- **Book character:** Papa Bones — "The Voodoo King". Guards a medallion.
- **Real wrestler:** The Boogeyman (Marty Wright).
- **Search aliases:** The Boogeyman, Boogeyman, Marty Wright, Papa Shango
  (the book's earlier draft line also names Papa Shango as the type).
- **Era (oldest-is-default):** 2005–2007 WWE Boogeyman debut (face paint,
  worms, clock) = DEFAULT (only full era; 2010s cameos later).
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 470: "Papa Bones
  (The Voodoo King / Boogeyman Archetype)." Line 472: "> PAPA BONES: 'Tick...
  Tock... You want the rhythm? You gotta pay the toll!'" Line 391 (earlier
  draft): "guarded by a Jazz Voodoo Legend (Papa Shango/Boogeyman type?)."
- **Model status:** NO model anywhere.

#### 34. The Animal → ROAD WARRIOR ANIMAL (one-scene guardian)
- **Book character:** The Animal. Bartender at the Doomsday Saloon (Road
  Warrior's Bar); guards the Medallion of War.
- **Real wrestler:** Road Warrior Animal (Joe Laurinaitis).
- **Search aliases:** Road Warrior Animal, Animal, Joe Laurinaitis, The
  Legion of Doom, LOD.
- **Era (oldest-is-default):** 1983–1990s Legion of Doom (spiked shoulder
  pads, face paint) = DEFAULT. 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 343: "'The Animal'
  (Road Warrior Animal Archetype)." The bartender is "a massive man with face
  paint and spiked shoulder pads." Line 345: "> ANIMAL: 'You want the
  Medallion of War? You gotta survive the mosh pit.'" One-scene role —
  lowest centrality on the list, but still a named book character based on a
  real wrestler.
- **Model status:** NO model anywhere.

#### 35. Mangle → TERRY FUNK — WITHDRAWN AS A SEPARATE TARGET (re-sweep 2026-11-20)
- **Book character:** Mangle — "The Icon". Guards a coin/medallion.
- **WITHDRAWN:** Mangle IS Jack Slade (Cactus Jack) in a mask — NOT a separate character. Book 6
  Pt 2 Ch. 17: "Mangle pulls off his jagged mask. Underneath is the scarred, rugged face of
  Jack Slade." The Terry Funk hunt for Mangle as a separate character is invalid.
- **RE-FRAMED:** Terry Funk is a Mangle ATTIRE for Jack Slade — Mars's call. The Funk model is
  STILL WANTED (the Hunt C search continues — the model is still needed, just wired as an
  attire for Slade, not a separate character). Do not remove Funk from the hunt; re-file the
  result under Jack Slade / Cactus Jack when it lands.
- **Search aliases:** Terry Funk, The Funker, Chainsaw Charlie.
- **Era (oldest-is-default):** 1970s–1980s NWA Terry Funk = DEFAULT. 1990s
  ECW, 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** NOT in the manifest. Book 6 Pt 2 line 886: "The
  Guardian: 'The Icon' Mangle (Cactus Jack / Terry Funk Type)." Line 889:
  "Mangle. He is wrapped in barbed wire, holding a flaming 2x4." Line 890:
  "> MANGLE: 'Bang... Bang! You want the coin? You gotta bleed for it!'"
  One-scene role — lowest centrality. Book 4 (1) Ch. 63: Slade is introduced as
  "Jack 'The Butcher' Slade. The Warden," and the blueprint calls the Warden
  "a sadistic legend (maybe a Cactus Jack or Terry Funk archetype)."
- **Model status:** NO model anywhere (Funk model wanted as Slade's Mangle attire).

#### PENDING — Iron Tusk → ROAD WARRIOR HAWK (Mars confirms Hawk first — DO NOT HUNT yet)
- **Book character:** Iron Tusk — major Book 4–5 character (the Key hidden in
  his gut; "Chief of the Underground" in Book 5 (1); tribal chief in the
  Discard Pile).
- **Real wrestler:** Road Warrior Hawk (Michael Hegstrand) — INFERRED, PENDING
  MARS'S CONFIRM. Extended roster: "Legion of Doom / Road Warrior Archetype."
  Book 4 (1) line 3369: "wearing spiked, black-and-silver shoulder pads
  (Legion of Doom style)". Road Warrior Animal is already claimed by The Animal
  (#34), so Hawk is the inferred distinct counterpart — Mars's call before any
  hunt.
- **Re-sweep (2026-11-20):** replaces the withdrawn round-1 match #140 (Iron
  Blaster → Iron Tusk — the extended roster says LOD, not Iron Blaster).
- **Search aliases (when confirmed):** Road Warrior Hawk, Hawk, Michael
  Hegstrand, The Legion of Doom, LOD.
- **Era (oldest-is-default):** 1983–1990s Legion of Doom (spiked shoulder
  pads, face paint) = DEFAULT. 2000s later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Model status:** NO Hawk/LOD model exists in any program source (checked
  mapping_481, JOEMASHUPS pull, 2K26 assets).

### Non-wrestler target (manager/promoter — lower priority)

#### N1. El Jefe → DARIO CUETO (Lucha Underground authority figure)
- **Book character:** El Jefe. Faction: The Temple (leads Matador, Phoenix,
  Sacrifice).
- **Real person:** Dario Cueto (played by Luis Fernandez-Gilman) — NOT a
  wrestler; a promoter/authority figure.
- **Search aliases:** Dario Cueto, El Jefe.
- **Era:** 2014–2018 Lucha Underground (only era).
- **Games:** 2K26 → 2K25 → 2K24 → older (Cueto was never on a 2K roster —
  community mod is the ONLY route; flag: no stock fallback exists).
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Manifest: "Dario Cueto Archetype". Book 6 Pt 1 line 221:
  "The Temple Faction: 'El Jefe' (Cueto type)…"
- **Model status:** NO model anywhere.

---

## Part B — ERA-ATTIRE EXPANSION (have a model, get MORE — Mars ordered + standing rule)

These characters HAVE a real model, so they are NOT first-model hunt targets.
Per Mars's ~17:45 order + the standing rule (keep adding to ALL attires), the
browser hunt still collects more era versions for them as alternate attires.
Oldest-is-default still applies: a found older version becomes the new default.

| Book character | Real wrestler | Models in hand now | What to hunt |
|---|---|---|---|
| Hall Nighter | Shawn Michaels | 1 GLB (HALL_NIGHTER.glb) | More HBK eras — 1990s Rockers, 1995–97 HBK, 2002–2010 return, DX era. **Mars ordered.** |
| Triple X / Lars Van Horn | Triple H | 3–4 models (TRIPLE_XXX.glb + variants) | More HHH eras — 1995 Blueblood, 1997–99 DX, 1999–2001 The Game, 2002–04 Evolution, 2006 DX return, 2010s Authority. **Mars ordered.** Best source: Cepheus9112 (Patreon, Triple H + more). |
| Vain Abel Elias | Kane | 4 GLBs (vain_abel attire01–04) + 4 more in WH (see Part G) | More Kane mods for later attires — 1997 debut mask, 1999–2003 masked, 2003 unmasked, 2011 mask return, 2013 Corporate Kane. **Mars ordered.** |
| Cain Elias | The Undertaker | 5 GLBs (attire01–05) + 4 in assets/models/ (gear, godwithin, ring, snakeskin) + 2 attires in WH (see Part G) | Modded Undertaker mods as attires — 1990–91 debut, 1995–96 purple gloves, 1997–98 Ministry, 2000–03 American Badass / Big Evil, 2004 Deadman return, 2010s. **Mars ordered.** Best source: JOEMASHUPS (Undertaker "Big Evil" mod, via PWM); rgn_3321 (Patreon, Undertaker). |
| Kiko Tanaka | The Great Muta | 2 GLBs (kiko_tanaka) | Muta mods as attires (mist + face paint eras). Standing rule. Likeness of the current GLB unverified — verify vs source before showing Mars. |
| Sombra Negra | Damian Priest | 1 GLB (SOMBRA_NEGRA.glb, not wired) | Priest mods as attires. Priest is in the 2K26 gaps list (no .mcd locally) — a community Priest mod is the only 2K route. Standing rule. Likeness unverified. |
| El Toro de Oro | Batista (Book 5+ role) | 1 GLB (EL_TORO_DE_ORO.glb, not in roster) | Batista mods as attires — 2005–2007 Animal, 2008–2010, 2014 return, 2019. Standing rule. Best source: rgn_3321 (Patreon, Batista). |
| The Titan / Crevice | Abyss / Great Khali | 1 wired GLB (Titan) | Abyss + Khali mods as attires. Standing rule. |
| The Giant | Andre the Giant | 2K22 .mdl source (HIGH tier, #98 — needs the .mdl→GLB converter, not a mod hunt) | Andre mods as attires once the converter lands. Standing rule. |
| Edwin J. Kennedy | Vince McMahon | 2 attires + 5 GLBs (EDWIN_KENNEDY variants) | Vince mods as attires (lower priority — he has plenty). Book proof: Kennedy does "the Vince McMahon Power Walk" (Book 5 lines 861/2559). |
| Stan "Honey" Combs | P. Diddy | STAN_COMBS GLBs (gear + repaired) | **One good P. Diddy mod as 3rd/4th attire if found** (Mars ordered). Books never name Diddy — the mapping rests on Mars's word + the Combs surname. |
| The Saint / The Exam / Razor / The Marine / The Algorithm / Drake Vane / Finn Mac | CM Punk / Test / Edge / John Cena / Logan Paul / Randy Orton / Finn Bálor | JOEMASHUPS + 2K26 GLBs in hand | More eras per the standing rule. The 2000s Edge hunt is already running for Razor's default (Edge 2000 + 2001/2002, Brood era). |

---

## Part C — ALREADY HAVE A MODEL (16) — reference, NOT hunt targets

| Book character | Real wrestler | Model in hand | Source |
|---|---|---|---|
| The Saint | CM Punk | 15 GLBs | JOEMASHUPS 2 + 2K26 13 |
| The Exam | Test | 1 GLB | JOEMASHUPS |
| Razor | Edge | 1 GLB | JOEMASHUPS (Rated RKO; 2000s hunt running for default) |
| The Marine | John Cena | 1 GLB | JOEMASHUPS (SNME) |
| The Algorithm | Logan Paul (+ Austin Theory per Book 6) | 1 GLB | JOEMASHUPS (Vision) |
| Drake Vane | Randy Orton | 5 GLBs | JOEMASHUPS 2 + SES_HEAD retro 3 (retro = default) |
| Triple X | Triple H | 3–4 models | Game GLBs |
| Hall Nighter | Shawn Michaels | 1 GLB | Game GLB |
| Finn "The Priest" Mac | Finn Bálor | 1 GLB | JOEMASHUPS (2026) |
| Cain Elias | The Undertaker | 9 GLBs | Game (5 + 4) — see Part B + G |
| Vain Abel Elias | Kane | 4 GLBs | Game — see Part B + G |
| Kiko Tanaka | The Great Muta | 2 GLBs | Game |
| Sombra Negra | Damian Priest | 1 GLB | Game (not wired) |
| El Toro de Oro | Batista | 1 GLB | Game (not in roster) |
| The Titan / Crevice | Abyss / Great Khali | 1 wired GLB | Game |
| The Giant | Andre the Giant | 2K22 .mdl source (HIGH) | Needs converter, not a mod hunt |

**Likeness caveat (all game GLBs):** the JOEMASHUPS render rejection (2026-11-20)
proved "has a GLB" ≠ "looks right." The four game-built GLBs whose likeness to
the real wrestler is UNVERIFIED — Cain Elias, Vain Abel Elias, Kiko Tanaka,
Sombra Negra — need a verify-vs-source pass before Mars sees them. The Kane +
Undertaker mod hunts (Part B) already cover two of them.

---

## Part D — NAME VERIFICATION (the Undertaker/Kane cluster + other mappings)

### The Undertaker/Kane cluster — RESOLVED (Mars ~17:46 + book-verified)

Mars: "Vain abel Elias and Cain Elias, brothers in my book, Kane and undertaker
respectively." Book verification (parent + this lane, checked independently):

| Name | In the books? | Verdict |
|---|---|---|
| **Cain Elias** (C-A-I-N) | YES — 270+ hits across Books 2, 3, 4, 5, 6 + cast doc | **THE UNDERTAKER ONE.** Book 2 line 2120: "My name... is Cain Elias." Book 5 Pt 2 line 1035: "Role: The Deadman / The Mortician." Lines 1163/2843: "The Deadman Sit-up" / "The Deadman Rise." Manifest: "The Deadman / Undertaker." |
| **Vain Abel Elias** (V-A-I-N) | YES — 6 hits in Book 6 Pt 2 | **THE KANE ONE.** Book 6 Pt 2 line 1944: "ENTRANT #30: Vain Abel Elias (The Brother)." Line 2125: "Cain Elias (The Monster) and Vain Abel Elias (The Brother) step up to The Titan." Manifest (short form): "Vain Abel" — "The Demon Brother / Kane." |
| **Vain Abel** (short form) | YES — Book 5 Pt 2 | Same character as Vain Abel Elias (Book 5 uses the short form, Book 6 the full name). Book 5 Pt 2 line 1134: "The Brothers of Brimstone (Cain Elias & Vain Abel)." |
| "Vane Abel Elias" (V-A-N-E) | ZERO hits | Voice-to-text mangling of "Vain Abel Elias." Do not use. |
| "Kane Elias" (K-A-N-E) | ZERO hits | Voice-to-text mangling of "Cain Elias" (homophone). No separate character. Do not use. |
| "Kane Abel" | ZERO hits | Voice-to-text mangling. No such character. Do not use. |
| Standalone "Vane Abel" (V-A-N-E) | ZERO hits | No such character. Do not treat as a third brother. |

**Spelling rule: "Vain" not "Vane", "Cain" not "Kane".** The brothers share the
surname Elias — the Cain and Abel parallel (Cain Elias + Vain Abel Elias).

### Other mappings verified for this list

- **Vince McMahon → Edwin J. Kennedy — CONFIRMED by the books + Mars.**
  Book 5 lines 861/2559: "Kennedy stood up… doing the Vince McMahon Power Walk
  around Maime's body." Book 4 Pt 2 line 1539: Kennedy/Combs/Dynasty "just do
  moves in a way where they look bad, clumsy, or unprofessional, (think Vince
  McMahon stunner vs stone cold stunner…)." Mars confirmed ~17:45 ("the
  Kennedy guy").
- **P. Diddy → Stan "Honey" Combs — CONFIRMED by Mars (~17:45); books do NOT
  name Diddy.** Zero hits for "Diddy" / "Sean Combs" / "P. Diddy" in any book.
  The mapping rests on Mars's word + the Combs surname + the section-A notes
  ("Diddy-coded"). Recorded as Mars-confirmed, not book-stated.
- **Finn "The Priest" Mac → Finn Bálor — CONFIRMED by Mars (~17:31–17:33).**
  Spelling: Finn Mac, NO K on the end. NOT in the manifest — the manifest
  needs the entry when the mapping lands.
- **"Big Dawg" Titus → Titus O'Neil; Sombra Negra → Damian Priest —
  CONFIRMED by Mars (2026-11-19 ~17:23).** Neither archetype is stated in the
  manifest (Sombra Negra's manifest line says only "Calculated Mercenary";
  Titus is not in the manifest at all).
- **The Algorithm → Logan Paul + Austin Theory.** Manifest says Logan Paul
  only; Book 6 says "The Algorithm (Logan Paul / Austin Theory Archetype)."
  Both men have JOEMASHUPS GLBs — no hunt impact.
- **Pablo / The Minotaur / The Abstract — NOT a Goldust/Velveteen Dream hunt.**
  Book 4 describes him as "maybe inspired by a Goldust or Velveteen Dream
  archetype" with a Vader/Abyss frame — but his archetype is Pablo Picasso
  (artist), and the Goldust/Velveteen language is "maybe" draft flavor, not a
  basis. Pablo HAS a wired game GLB. No hunt.

---

## Part E — UNCERTAIN (needs Mars's ruling — DO NOT HUNT yet)

Per the audit rule: SILENCE IS NOT EVIDENCE OF FILLER. Where the archetype
match is uncertain, flag it with the competing candidates and do NOT guess.

| Book character | Why uncertain | Competing candidates / notes |
|---|---|---|
| The Vandal | Manifest says "NWC Leader / Hollywood" — no archetype named. "Hollywood" echoes Hollywood Hogan, and he leads the NWC (nWo parallel). No doc states it explicitly. **NEW EVIDENCE (phase 2, 2026-11-20):** Book 5 Pt 2 line 2153 — "The Vandal (Hollywood Leader): He wore a black bandana, sunglasses, and a feather boa made of barbed wire." Bandana + sunglasses + "Hollywood Leader" strengthens the Hogan echo, but still no explicit archetype. **RE-SWEEP (2026-11-20):** evidence STRENGTHENED and MIXED — Book 6 Pt 2 Ch. 16: "He sounds like Hollywood Hogan in 1998, but darker" + Hogan dialogue ("Whatcha gonna do... when the corruption runs wild on you?!"); Finger Poke of Doom recreation (Book 5 Pt 2 Ch. 79). BUT he speaks street slang throughout Book 5 and runs a black-market hip-hop show. Record BOTH registers for Mars's ruling. | Hollywood Hogan (echo only — strengthened). Needs Mars's ruling. If Hogan-based, Hulk Hogan becomes a hunt target (no model anywhere). |
| The Celtic Fury | "Celtic Fury" echoes Sheamus's "Celtic Warrior"; finisher The Braveheart Bomb references William Wallace (Braveheart). No archetype stated. | Sheamus (echo only). Needs Mars's ruling. If Sheamus-based, Sheamus becomes a hunt target. |
| Zenith | Book 1 World Heavyweight Champion; finisher The Zenith Driver — Modified Emerald Flowsion, which is Mitsuharu Misawa's signature move. No archetype stated. Re-sweep (2026-11-20): finisher echo confirmed (Book 1 line 2528); no new basis evidence. | Mitsuharu Misawa (finisher echo only). Needs Mars's ruling. Misawa is #13 in the 481 (Emerald Ace — Mars-named, pending his confirmation). |
| The Butcher | Uncertain character (audit list). Distinct from Curtis Bowe (Bowe is "NOT The Butcher"). Butcher gimmick echoes Abdullah the Butcher. **NEW COMPLICATION (phase 2, 2026-11-20):** Book 4 Pt 2 lines 1814, 2400 call Jack Slade 'Jack "The Butcher" Slade (The Warden)' — The Butcher (Cody's signing) might BE Slade under his nickname, not a separate Abdullah-based character. | Abdullah the Butcher (gimmick echo only) OR Jack Slade himself (shared nickname) OR Curtis Bowe (Book 7 "feral butcher gimmick" — re-sweep 2026-11-20). Abdullah is #100 in the 481 (VPW2 LOW source) — if The Butcher is Abdullah-based, the LOW source counts as NO usable model per the task rule, so a community Abdullah mod would still be wanted. Needs Mars's ruling — including whether The Butcher is a separate character at all. |
| Petrenko | Unknown basis (audit list). | None identified. Needs Mars's ruling. |
| The Drifter | Unknown basis (audit list). **NEW EVIDENCE (phase 2, 2026-11-20):** found in the Book 5 (1) variant (lines 4595–4640) — "The Drifter: Brawler", "The Legends: The Patriot & The Drifter", "Kray-Z vs. The Drifter" — a pure brawler with NO guitar/musician signals. The Elias echo is name-only (the Patriot precedent suggests a name-only echo is not a basis). | None identified (Elias echo weakened). Needs Mars's ruling; the evidence now leans filler. |
| Shackle III | Name evokes Michael Jordan ("Air Jordan") — not a wrestler. Unknown wrestling basis. **CONFIRMED (phase 2, 2026-11-20):** the "Air Jordan" tag is author-written in the books — Book 4 Pt 2 lines 198, 1076: "Shackle III (Air Jordan)" (twice). **RE-SWEEP (2026-11-20):** civilian name "Air" Jordan confirmed (Book 4 (1) Ch. 69: "'Air' Jordan (a high flyer)"); the extended roster literally names the character "Air Jordan." | Michael Jordan (author-written tag — basis or style joke is Mars's call). If Jordan-based: NON-WRESTLER (athlete) — model source = NBA 2K games (Jordan is a playable legend). Needs Mars's ruling. |
| The Jester | Unknown basis (audit list). | None identified. Needs Mars's ruling. |
| Kid Glide | **CORRECTION (re-sweep 2026-11-20):** phase 2 said "Zero hits in any manuscript" — WRONG. Kid Glide appears on-screen in Book 4 (1) Ch. 66 (sent into a minefield as a human shield, dies). No real-person basis evidence. | None identified. Needs Mars's ruling. |
| The Cubist | **NEW EVIDENCE (re-sweep 2026-11-20):** Book 5 (1) shows The Cubist as a SEPARATE character — "a new, blocky monster made of sewn-together jobbers" (Ch. 22), member of The Masterpiece 2.0. Still no real-person basis stated (cubism is a style, not a person). | None identified. Needs Mars's ruling. |
| Finxsse | **NEW UNCERTAIN (re-sweep 2026-11-20):** Eddie Guerrero + Brock Lesnar STYLE basis — self-identification ("I'm Eddie Guerrero and Brock Lesnar in one body, man!" — Book 1 line 1943), F-5 finisher (The Getback Slam), Three Amigos suplexes, Book 2 Ch. 24 rap. Look/gimmick is original (Narvin Jackson, "The Street Avenger"). | Eddie Guerrero + Brock Lesnar (style basis). Mars rules whether style-basis counts — if yes, Finxsse needs Lesnar + Guerrero attires; if no, he stays an original build. |

**Also uncertain — spelling/identity conflicts (Part F has the detail):**
Crux — RESOLVED (Mars ~18:03 EST: it's Crux, "Cruz" was a typo); Hall Nighter —
RESOLVED by the text itself (re-sweep 2026-11-20): Book 6 Pt 1 Ch. 3 + Ch. 5 intros lock Hall
Nighter = HBK and Vato = Scott Hall; the one contradicting line was a book error. No longer
needs Mars's ruling; "The Giant" shared by Big Cash (Nash) and the Andre
spirit construct; the Medallion of War guarded by both The Animal and The Giant.

---

## Part F — CONFLICTS FOUND (for Mars / the parent — not resolved here)

1. **Round-2 book-match proposals vs the manifest (3 conflicts) — RESOLVED
   (Mars ~18:05 EST 2026-11-20).** The manifest states archetypes for three
   characters round 2 treated as fillers. Mars ruled all three are real
   people, NOT fillers — the three round-2 proposals are WITHDRAWN:
   - **Aaron Reiner** — manifest: "Steiner Archetype". Round 2 proposed #242
     Hercules Arebin → Aaron Reiner (merged) / #34 Stan Hansen (Section A).
   - **Gorgon** — manifest: "Big Daddy V Archetype". Round 2 proposed #160
     Gigantes → Gorgon (merged) / #56 Scotch Bourbon (Section A) / #335
     Tadao Yasuda (Section C).
   - **Sam Kennedy** — manifest: "Shane Archetype". Round 2 proposed #153 Kaz
     Hayashi → Sam Kennedy (merged) / #92 Beau Lassen (Section A).
   The other round-2 proposals (Agent Canuck, Dice, Chip, Auditors, Kenji
   Kaneshiro, Curtis Bowe, The Professor, Kazuya) do NOT conflict with the
   manifest — those characters carry no archetype descriptor.
2. **Hall Nighter — HBK vs Scott Hall — RESOLVED BY THE TEXT ITSELF
   (re-sweep 2026-11-20).** Manifest + 5 book lines say HBK
   ("The Showstopper / HBK Archetype"; "Hall Nighter (HBK Archetype)" ×3;
   "The Shawn Michaels (HBK) Archetype" ×2). ONE line contradicts: Book 6
   Pt 1 line 143 — "Hall Nighter (Scott Hall/Razor archetype) walks out. He
   flicks a toothpick at the camera… He's part of the NWC." The re-sweep found
   the Ch. 3 + Ch. 5 intros (Book 6 Pt 1) both lock Hall Nighter = HBK and
   Vato = Scott Hall — the line-143 contradiction was a book error. No longer
   needs Mars's ruling. No hunt impact either way.
3. **Crux vs Cruz — RESOLVED (Mars ~18:03 EST 2026-11-20).** Book 5 Pt 2 uses
   "Crux" (12×); Book 6 Pt 2 uses "Cruz" (21×); the manifest uses "Crux".
   Same character (Christian archetype, "Captain of Charisma"). Mars ruled:
   it's Crux — "Cruz" was a typo.
4. **"The Giant" — two characters.** Big Cash's manifest descriptor is "The
   Giant / Kevin Nash Archetype"; Book 6 Pt 2's Andre spirit construct is
   also called "The Giant (Andre Archetype)". Different characters sharing a
   descriptor — noted so nobody merges them.
5. **Medallion of War — two guardians.** The Animal guards it at the Doomsday
   Saloon (Book 6 Pt 2 line 345); the Andre spirit construct holds it in the
   sub-basement (line 669). Possibly the same medallion moving between scenes,
   possibly a book inconsistency. No hunt impact.
6. **"Ass-Man" Billy spelling.** Book 5 Pt 2 intro line uses `"Ass-Man" Billy`
   (quotes + hyphen); Book 6 Pt 2 shortens to `Ass Man`. This list uses the
   Book 5 intro spelling.

---

## Part G — WESTERN HEART INVENTORY (Undertaker/Kane cluster)

**Task (Mars ~17:45):** pull the extra Western Heart models over to Bannon for
these characters. Inventory done via the GitHub tree API (read-only, main
branch). **Caveat:** the tree API response was TRUNCATED at 60,343 entries —
the 12 model files below are a lower bound; a full clone confirms completeness.
Tree snapshot saved at `wh-tree-main.json` in this workdir.

**Western Heart `roster/` models (mhvnsnt/western-heart, main):**

| Character | WH path | Files |
|---|---|---|
| Cain Elias (Undertaker) | `roster/cain-elias/attires/attire1/` | `model.glb`, `model-rigged.glb`, `model-rigged-cdn.glb` |
| Cain Elias (Undertaker) | `roster/cain-elias/attires/attire2/` | `model.glb` |
| Vain Abel (Kane) | `roster/vainabel/attires/attire1/` | `model.glb`, `model-rigged.glb` |
| Vain Abel (Kane) | `roster/vainabel/attires/attire2/` | `model.glb`, `model-rigged.glb` |
| Vain Abel (Kane) | `roster/vainabel/attires/attire3/` | `model.glb`, `model-rigged.glb` |
| Vain Abel (Kane) | `roster/vainabel/attires/attire4/` | `model.glb`, `model-rigged.glb` |

**Bannon already has:** cain_elias 5 attires (`assets/characters/cain_elias/`,
~76 MB) + CAIN_ELIAS 4 attires (`assets/models/`: gear, godwithin, ring,
snakeskin, each + a repaired variant); vain_abel 4 attires
(`assets/characters/vain_abel/`, ~118 MB). Both brothers are WIRED in
roster.json.

**Pull-over job (follow-up, not this lane):** fetch the 12 WH GLBs,
hash-compare against Bannon's, pull over any that are distinct (different
attires, not duplicates). These are already GLB — no conversion needed, but
any re-rig/repair waits for the fixed pipeline. WH also holds auto-rig proof
for both brothers (`docs/proof/2026-10-23/auto-rig-cain-elias-a1/a2`,
`auto-rig-vainabel-a1`–`a4`) and T-pose refs (`docs/tpose-refs/cain-elias`,
`docs/tpose-refs/vainabel`).

**Bonus (same tree):** WH holds No Mercy face textures for Undertaker
(`customization/parts/no-mercy/faces/Face_Male_03_Undertaker_1D76.png`) and
Kane (`Face_Male_67_Kane_1DE2.png`) — the AKI pipeline could yield No Mercy
Undertaker/Kane models as retro attires. WH main holds 7,100 `.glb` files in
the truncated tree view.

---

## Part H — PROCEDURAL-ONLY APPENDIX (need real models via Tripo3D/build, NOT mod hunts)

Per Mars's standing rule, anyone still on only a procedural 3JS model
DEFINITELY needs a real model. These characters are NOT based on real
wrestlers, so the modding communities can't supply them — their models come
from Tripo3D builds or build-from-parts. Listed here so the list is complete;
they are NOT Part A hunt targets.

**In-game roster gaps (10, from MODEL_MAPPING §7.1):** Cierra, Nexus Prime,
MDickie Legend, The Chairman (Vince M, Manager — game-only, ZERO hits in the
books; a Vince McMahon mod would fill him), Brisk CJ, Blue P6, Red Cloud
(book match #147 Nakota exists, KoC2 UNDECODABLE — the KoC2 decoder fills it,
or a Tripo3D build), Cassian Thorne (core book character, The Golden Ratio),
Solaris Justice (BANNON variant — same person, gold/solar palette), Karma.

**Book character gaps (7 + Finn Mac resolved):** Cassian Thorne, Zenith,
Cold Frost, Mr. Zero Point, Astrid "The Ice Maiden", Lady Rhiannon, The
Celtic Fury. (Finn Mac now HAS a model via the Finn Bálor JOEMASHUPS GLB.)
Astrid + Lady Rhiannon have no female wrestler anywhere in the 481 pool —
their models can only come from Tripo3D, 2K women's models, or a female
modder model.

---

## Sources + method note

- **Books (primary authority for names/spellings):**
  `~/workspace/bannon-upgrade-hosting/Off The Top Rope *.txt` (Books 1–7) +
  `Off The Top Rope cast and characters .txt`.
- **Roster manifest (archetype authority):**
  `~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/BannonFullRosterManifest.cpp`
  (83 entries, 41 "Archetype" matches).
- **Model status:** `~/workspace/bannon-model-mapping/MODEL_MAPPING.md` +
  `mapping_481.json` (481 entries, checked by script — zero hunt-target
  overlap) + `mapping_roster.json`; `~/workspace/bannon-upgrade/roster.json`
  (59 entries); `~/workspace/bannon-2k26-models/payload/assets/models/2k26/index.json`
  (57 chars, 80 GLBs); `~/workspace/joemashups-wireup/converted/` (28 GLBs)
  + `CANON_MAPPING.md`; game GLBs in `bannon-upgrade-hosting/assets/characters/`
  (30 chars) + `bannon-upgrade/assets/models/` (570 files).
- **Modder sources:** `~/workspace/joemashups-pull/INVENTORY.md` (~40 top
  modders + hubs: PWM, Discovery, SmackTalks, Patreon). Best-modder notes in
  Part A/B come from that inventory; "none known" means no modder in the
  inventory is recorded for that wrestler — the browser hunt checks PWM first.
- **Book-match docs (for the conflicts in Part F):**
  `bannon-verify-and-complete/BOOK_MATCHES.md`,
  `BOOK_MATCHES_ROUND2.md`, `lanes/bookmatch-audit/BOOKMATCH_AUDIT.md`,
  `lanes/bookmatch2-a/BOOK_MATCHES2_A.md`,
  `lanes/bookmatch2-b/BOOK_MATCHES2_B.md`.
- **Western Heart tree:** GitHub API, `mhvnsnt/western-heart` main, fetched
  2026-11-20 ~17:52 (truncated at 60,343 entries); snapshot in this workdir
  as `wh-tree-main.json`.
- **What this list does NOT claim:** a total census of ALL book characters
  (the manifest has 83, the books hold more — e.g. The Hitman, Bill Dozer,
  and the Book 6 Rumble cast are not in the manifest). The counts above cover
  only characters verified as based on a real wrestler. A full book-character
  census is a separate job.
- **Paid gating:** no paid purchases were made or assumed. JOEMASHUPS
  Patreon early access ($10/mo PWM All-Elite) and other Patreon/Discovery
  paid mods are flagged where relevant — Mars's call, nothing bought.
