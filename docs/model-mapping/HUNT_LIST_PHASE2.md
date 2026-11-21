# HUNT LIST PHASE 2 — Filler Audit + Non-Wrestler Real-Person Characters

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-canon-hunt2/`
**Extends:** Phase 1 (`~/workspace/bannon-canon-hunt/HUNT_LIST.md` — 35 wrestler-based
hunt targets). This phase does NOT redo phase 1; it audits the filler treatments and
covers the non-wrestler real-person characters phase 1 did not.

**Orders (Mars, ~18:05 EST 2026-11-20):**
1. **FILLER RULE (standing):** "If anybody got treated as filler that is not filler,
   we fix that." Audit ALL filler treatments against the books + manifest; anyone with
   a real-person basis gets un-fillered.
2. **Everyone based on a real person needs a character model — not just wrestlers.**
   Some book characters are based on RAPPERS. Find them and hunt their models. GTA is
   a source — Mars named Kodak Black specifically (GTA has a Kodak Black model and the
   books have a person based on him). Sexy Red is NOT in the book — do not chase her.
   Goal: everybody who needs a model gets one, so nobody is left on a procedural 3JS
   model. (Procedural models move to the VERY BACK as the legacy model when a real
   model arrives — Mars ~18:07 — they are not deleted.)

**Method (same as phase 1):** every name verified against the book text itself, never
from memory (Mars's Finn Mac rule). Sources: the roster manifest
(`BannonFullRosterManifest.cpp`, 83 entries), a full `Archetype` grep + full
`(X Type)` grep across all seven book texts + the cast file, targeted greps for every
filler-treated character, and the round-1/round-2 match docs. Model status checked
against `mapping_481.json` (script), `roster.json` (59 entries), the 2K26 payload index
(57 chars), the JOEMASHUPS conversions (28 GLBs), and the game GLB libraries
(`assets/characters/` + `assets/models/`).

**Scope — Phase 2 is LIST + RESEARCH ONLY.** No downloading, no converting. Browser
hunts go through the parent.

---

## Counts

| Population | Count |
|---|---:|
| Round-1 matches audited (53 approved) | **53** |
| — CONFLICTS: treated as filler, actually real-person-based → WITHDRAWN | **3** (Lil Bill, El Toro de Oro, The Titan) |
| — Re-sweep withdrawal (2026-11-20) | **1** (#140 Iron Blaster → Iron Tusk — extended roster says Legion of Doom) |
| — CONFIRMED clean (no real-person basis found) | **49** (was 50 — #140 withdrawn by the re-sweep) |
| Round-2 proposals audited (12 primary) | **12** |
| — Already resolved by Mars ~18:05 (withdrawn) | 3 (Reiner, Gorgon, Sam Kennedy) |
| — Independently verified clean (zero archetype/type signals) | **9** |
| Verified-filler pool re-confirmed (Canuck, Astrid, Rhiannon) | 3 |
| Core-cast classification fix (was "original", is real-person-based) | **1** (Trap Shinobi = Jaleel White/Urkel) |
| **Non-wrestler book characters based on a real person** | **24** (The Dad added by the re-sweep — he appears on-screen) |
| — of those, HAVE a real model | **3** (Combs, Kennedy, Pablo) |
| — of those, NO model anywhere → **THE PHASE-2 HUNT LIST** | **21** |
| Phase-1 addenda: wrestler-based characters phase 1 missed | **3** (Maroon/Farooq, Drago, Luchasaurus) |
| UNCERTAIN — still needs Mars's ruling (none resolved; new evidence on 5 + 1 new uncertain) | 10 (9 + Finxsse) |

**Book-match counts after this audit + the 2026-11-20 re-sweep (applied to BOOK_MATCHES.md by the doc-correction lane):**
53 approved − 3 withdrawn (phase 2) − 1 withdrawn (re-sweep #140) = **49 approved round-1 matches**. Book-matched total:
49 + 9 (round 2) = **58**. Unmatched: 481 − 58 = **423** (the 4 returning wrestlers:
#22 Mil Mascaras → v2 fallback "Rio Mascaro", #98 Andre the Giant → "Behemoth",
#263 Micro Propolis → "Drone Hive", #140 Iron Blaster → "Ike Cannon").

---

## Part A — FILLER AUDIT RESULTS

### A1. Round-1 conflicts — 3 matches WITHDRAWN (not filler, real-person-based)

#### 1. Lil Bill → KODAK BLACK (rapper) — round-1 match #263 WITHDRAWN
- **Round-1 match (void):** #263 ミクロ・プロポリス (Micro Propolis) → Lil Bill.
  The round-1 note claimed "Lil Bill is manifest-only ('Project Baby') with no
  description in any book summary — thin on the book side." That was wrong: the
  full Book 5 Pt 2 text describes him vividly. The round-1 lane worked from book
  summaries, not the full text, and missed it.
- **The basis (multi-signal, conclusive):** Book 5 Pt 2 line 3021: "Lil Bill (The
  Project Baby): Short, with wild wick-dreadlocks sticking straight up. He grinned,
  revealing a mouth full of permanent gold fronts. He did a little erratic shimmy."
  "Project Baby" is Kodak Black's debut mixtape (2013) and his signature nickname.
  Wick dreads + permanent gold fronts + short + erratic energy = Kodak. His
  catchphrase through the Inner Circle chapters is "Lemme drive the boat!" (lines
  3022, 3264, 3398, 3508, 3587 — "Lemme drive the ladder / the rebellion / the log /
  the beer / the Office"). Line 3739: "The 'Project Baby' was cancelled."
  Zero hits for "Kodak" or "Octave" in the books — the character is never named
  Kodak, but the descriptors are unmistakable, and Mars himself said (2026-11-20
  ~18:05) the books have a person based on Kodak Black. Lil Bill is the only
  candidate. Manifest: "Project Baby", NWC faction.
- **Action:** match WITHDRAWN per Mars's standing filler rule. #263 returns to the
  unmatched pool (v2 fallback "Drone Hive"). Lil Bill joins the hunt list (Part B,
  entry 1) — he is the Kodak Black model hunt Mars named.
- **Model status:** NO model anywhere (not in the 481 — the #263 hit is the match
  itself, UNDECODABLE; not in the roster, 2K26 payload, JOEMASHUPS, or game GLBs).

#### 2. El Toro de Oro → BATISTA / BEAST MORTOS — round-1 match #22 WITHDRAWN
- **Round-1 match (void):** #22 Mil Mascaras → El Toro de Oro. (The deep-search
  lane had already flagged this; this audit independently verified it from the
  book text.)
- **The basis (explicit, twice):** Book 5 Pt 2 line 2031: "El Toro de Oro (The
  Golden Bull from Books 1 & 2) returns as the true Corporate Enforcer (Batista
  archetype) for Revolution." Book 6 Pt 2 line 418: "El Toro de Oro (Batista /
  Beast Mortos Archetype)." Two explicit archetype statements. NOT filler.
- **Action:** match WITHDRAWN per Mars's standing filler rule. #22 returns to the
  unmatched pool (v2 fallback "Rio Mascaro"). El Toro needs NO new hunt — he
  already HAS a GLB (phase 1 Part C) and sits in Part B era-attire expansion
  (Batista mods as attires). The fix is the match withdrawal, not a model hunt.
- **Model status:** HAS a model (1 GLB, not in roster).

#### 3. The Titan → ABYSS / GREAT KHALI — round-1 match #98 WITHDRAWN
- **Round-1 match (void):** #98 アンディ・ザ・ギガント (Andre the Giant) → The Titan.
  The match put Andre on the wrong giant.
- **The basis (explicit):** Book 6 Pt 2 line 2251: "We officially rebrand The Titan
  as Crevice, a monster..." Line 2288: "> TITAN: 'I... am... Crevice.'" Line 2289:
  "> (He is the Abyss / Great Khali Archetype. A monster from the deep)." The
  Titan IS Crevice (rebrand, same character), and Crevice is Abyss/Great Khali —
  NOT Andre, NOT filler.
- **Action:** match WITHDRAWN per Mars's standing filler rule. #98 returns to the
  unmatched pool (v2 fallback "Behemoth"). The Titan needs NO new hunt — he
  already HAS a wired GLB (phase 1 Part C). **Re-home note (Mars's call, not
  decided here):** #98 Andre the Giant's natural home is **The Giant** — the Andre
  spirit construct in Book 6 Pt 2 ("The Giant (Andre Archetype)", line 669), which
  already has a 2K22 .mdl HIGH-tier source. Andre maps to The Giant, not The Titan.
- **Model status:** HAS a model (1 wired GLB).

### A2. Round-1 matches CONFIRMED clean (49 of 53 — #140 withdrawn by the re-sweep)

Every other round-1 match was checked against the manifest (no archetype
descriptor) AND the full `Archetype` + `(X Type)` greps across all books (no
descriptor for that character). No real-person basis found for any of these 49.
The matches stand.

| # | Wrestler | Book character | Note |
|---|---|---|---|
| 3 | Atsushi Onita | Chainmail ★ | No archetype. (Chainlink/Chainmail real-name collision is a separate open item, not a basis issue.) |
| 4 | Jinsei Shinzaki | Grixf ★ | No archetype. |
| 6 | Genichiro Tenryu | Ryuji "The Dragon" Tatsu | No archetype. (Not the Drago "Dragon" — see Part C.) |
| 8 | Jun Akiyama | The Silver Blade | No archetype. |
| 10 | Bruiser Brody | The Yorkshire Grit | No archetype. (Nationality gap already flagged in round 1.) |
| 16 | Kazuo Yamazaki | Kenji "The Masterpiece" Saito ★ | No archetype. |
| 19 | Akira Maeda | Masato "The Silent Samurai" Iida ★ | No archetype. |
| 20 | Toshiaki Kawada | Machine Tiger ★ | No archetype. |
| 21 | Hayabusa | Rey "La Pluma" Fuego ★ | No archetype. |
| 24 | Shinjiro Ohtani | Hikaru "The Storm" Arashi ★ | No archetype. |
| 25 | CIMA | The Aviator | No archetype. |
| 26 | Yoshinari Ogawa | Silas "The System" ★ | No archetype. |
| 27 | Hiroshi Hase | Cold Frost ★ | No archetype. |
| 30 | Masahito Kakihara | Gridlock | No archetype. |
| 37 | Giant Kimala | Avalanche | No archetype. |
| 39 | Johnny Smith | "The London Broker" Heath | No archetype. |
| 137 | Kappa | The Kraken | No archetype. |
| 140 | Iron Blaster | Iron Tusk | **WITHDRAWN by the re-sweep (2026-11-20)** — extended roster says Legion of Doom / Road Warrior Archetype, not Iron Blaster. Iron Tusk → Road Warrior Hawk (inferred, pending Mars's confirm). |
| 141 | Azteca Junior | The Luchador | No archetype. |
| 146 | Wolf Burn | Pyro | No archetype. |
| 147 | Eiji Nakota | Chief Red Cloud | No archetype. See §A5 (historical-namesake note). |
| 162 | Clinton L. Johnson | The Patriot | No archetype. (Del Wilkes "Patriot" gimmick-name precedent — approved in round 1.) |
| 171 | Golden Hammer | Hammer (Bash Brothers) | No archetype. |
| 176 | The Predator | The Widowmaker | No archetype. |
| 184 | Jamal | Akon "The Warrior" | No archetype. See §A5 (singer-name echo ruled out). |
| 196 | Dynamic Kid | Cruz | No archetype. Book 2 high-flyer, NOT Crux — see §A5. |
| 201 | Cheetah Karl | Vortex | No archetype. |
| 205 | D-Lo Brown | Captain Unity | No archetype. |
| 211 | Night Blaster | Voltage | No archetype. |
| 216 | Hashif Khan | The Ghost of Lahore | No archetype. |
| 228 | Big Bear Wiley | Unit URSUS | No archetype. (Robot — human-to-mech is Mars's call, already flagged.) |
| 230 | Big John Tenta | The Sumo | No archetype. |
| 236 | Blitz von Ehrlich | Blitz | No archetype. |
| 255 | Masa Saito | Chainlink | No archetype. (Chainlink/Chainmail collision — separate item.) |
| 256/257 | Mascara Eagle (+ Jr.) | The Luchador Twins | No archetype. |
| 261 | Muscle Monster | Shackle IV "Tank" | No archetype. (Shackle III is the uncertain one, not IV.) |
| 262 | Mad Tiger | Unit TIGER | No archetype. (Robot — same flag as URSUS.) |
| 265 | Mystery Man | The Silent Guard | No archetype. |
| 274 | Lion | The Lion of Punjab | No archetype. |
| 283 | Leomond Spiky | Spike (Bash Brothers) | No archetype. |
| 291 | Whiting Python | Viper (The Scavenger) | No archetype. |
| 294 | Ryuhei Shimoyama | Red Dragon | No archetype. |
| 295 | Katsuhiko Nakajima | The Shaolin Shadow | No archetype. |
| 296 | Manabu Nakanishi | The Great White North | No archetype. |
| 297 | Shinsuke Nakamura | Raja "The Ascendant" | No archetype. |
| 299 | Wataru Inoue | "Slick" Willy | No archetype. |
| 307 | Yoshito Sasaki | "Hardcore" Harry | No archetype. |
| 332 | Female Wrestler | Tightrope (Jayda Neeley) | No archetype. |
| 340 | Fugou Yumeji | The Finance Demon | No archetype. |

### A3. Round-2 proposals — independently verified (9 clean, 3 already resolved)

Phase 1 reported the 8 non-conflicting round-2 proposals do not conflict with the
manifest. This audit verified that INDEPENDENTLY (did not take it on faith): a
targeted grep for each character across all books for `Archetype` / `(X Type)` /
"based on" signals returned ZERO hits for all of them, and none carries an
archetype descriptor in the manifest.

| Book character | Round-2 primary proposal | Verdict |
|---|---|---|
| Agent Canuck | #325 Gedo | CONFIRMED FILLER — no archetype, no type, no basis signal. Proposal stands (fit is Mars's call). |
| Dice + Chip (pair) | #135 Ebosu-san + #304 Aizu | CONFIRMED FILLER — "The High Rollers (Dice & Chip — Gambler Gimmick)", Book 5 line 1751. No archetype. Proposal stands. |
| Auditor 1 + Auditor 2 (pair) | #362 + #363 (masked unit) | CONFIRMED FILLER — "two masked men known as the Corporate Auditors", Book 3. No archetype. Proposal stands. |
| Kenji Kaneshiro | #15 Kendo Ka Shin | CONFIRMED FILLER — masterless ronin technician, Book 7. NOT Kenji Saito (different surname). No archetype. Proposal stands. |
| Curtis Bowe | #100 Abdulla the Butcher | CONFIRMED FILLER — feral butcher-gimmick wrestler, a father, Book 7. NOT The Butcher (separate uncertain character). The surname echoes boxer Riddick Bowe, but the gimmick is not a boxing gimmick and no archetype is stated — surname-only echo is not a basis (same standard as the audit's "Canuck" ruling). Proposal stands. |
| The Professor | #185 Josh Barnett | CONFIRMED FILLER — Archive Return submission expert, Book 5. No archetype. Proposal stands. |
| Kazuya | #187 George Hines | CONFIRMED FILLER — one-scene local jobber, Book 3. Name echoes FICTIONAL Kazuya Mishima (Tekken), not a real person. Proposal stands (Mars may still prefer to leave him unmatched — flagged in round 2). |
| Astrid "The Ice Maiden" | — (unfitted, no female in 481) | CONFIRMED FILLER — see §A4. |
| Lady Rhiannon | — (unfitted, no female in 481) | CONFIRMED FILLER — see §A4. |
| Aaron Reiner | — | RESOLVED by Mars ~18:05: IS Scott Steiner. Proposals withdrawn. |
| Gorgon | — | RESOLVED by Mars ~18:05: IS Viscera / Big Daddy V. Proposals withdrawn. |
| Sam Kennedy | — | RESOLVED by Mars ~18:05: IS Shane McMahon. Proposals withdrawn. |

### A4. Verified-filler pool — re-confirmed (3)

The audit's verified-filler pool (Agent Canuck, Astrid "The Ice Maiden", Lady
Rhiannon) was re-checked against the manifest + all books: no archetype descriptor
for any of them, no suggestive name/gimmick/finisher signal pointing at a real
person. All three remain VERIFIED FILLER. (Canuck is now proposed to #325 Gedo in
round 2; Astrid + Rhiannon remain unfitted — no confirmed female wrestler exists
anywhere in the 481.)

### A5. Judgment calls (echoes ruled OUT — not a basis)

- **Akon "The Warrior" (singer-name echo — RULED OUT).** "Akon" is also the name
  of the singer Akon (Aliaune Thiam). Checked all Akon hits (Book 3): "Man of
  Honor", "Philosophy Instructor", LP 1/LP 5, finisher the Warrior's Call (Punt
  Kick). Zero music/singer signals, no archetype. Akon is also a common West
  African given name. Name echo alone is not a basis. CONFIRMED FILLER — round-1
  match #184 stands.
- **Chief Red Cloud (historical-namesake — RULED OUT as a program basis).** Red
  Cloud (Mahpiya Luta) was a real Lakota chief. The book character is "the Native
  American grounding technician" / "Moral Core Ally" — nothing in the books
  portrays the historical chief's life; it is a name homage, not a character
  based on a real person in the program's sense (wrestlers/celebrities Mars's
  characters portray). CONFIRMED FILLER — round-1 match #147 stands. Flagged here
  so Mars can overrule if he sees it differently.
- **Cruz, the Book 2 high-flyer (distinct from Crux — RULED OUT).** The round-1
  "Cruz" is Book 2 line 329: "Cruz | The High-Flyer (The challenger Bannon
  defeated in Ch. 1) | Lucha/Acrobatic." He is a DIFFERENT character from Crux
  (Christian, the Coven member — Mars ruled ~18:03 the Book 5/6 spelling is
  "Crux"). No archetype for the Book 2 Cruz. CONFIRMED FILLER — round-1 match
  #196 stands. (Note: the deep search attributed Cruz to Book 1; he is in Book 2.
  Two book characters now share the name in different spellings — Cruz the
  high-flyer, Crux the Christian character.)

### A6. Core-cast classification fix — Trap Shinobi IS real-person-based

**Trap Shinobi (Jaleel Friday) = Jaleel White / Steve Urkel.** The deep search
classified Trap Shinobi as "original". The books prove otherwise — the basis is
explicit and multi-signal:
- Book 5 Pt 2 line 5324: "We introduce Devon Trust... and Jaleel (the 90s Sitcom
  Icon/Speedster)."
- Line 5337: "a man in suspenders, high-water pants, and oversized glasses" —
  Urkel's exact look.
- Lines 5411, 5554, 5649: "Did I do that?" — Urkel's catchphrase, verbatim,
  three times.
- Line 5412: "sitcom-energy movement." Line 5431: "I need a chilidog!" (Sonic
  speedster overlay — Sonic is fictional, the Urkel half is the real-person
  basis). Line 5643: "He stopped vibrating. He stopped the high-pitched laugh."
- Line 5652: "The sitcom is cancelled. Welcome to the trap." — the sitcom
  persona drops and he becomes the ninja.
- Same person confirmed: lines 5665, 5687, 5762 "Trap Shinobi (Jaleel)"; Book 6
  Pt 1 line 130: "Shinobi unmasks, revealing Jaleel Friday."
- The character has a DUAL identity: the Urkel sitcom persona ("Jaleel the Icon /
  Speedster") + the ninja ("Trap Shinobi"). The ninja is his main in-game form;
  the Urkel form is a second form/attire.
- No match violation: Trap Shinobi was never matched to a 481 wrestler (core cast
  was excluded from matching). This is a classification fix + a hunt target
  (Part B, entry 12), not a withdrawal.
- **Model status:** NO model anywhere — NOT in the 59-entry roster (the roster's
  only "Shinobi" hit is Kage's attire name "Shinobi Black", a false positive),
  no GLB in either game library, not in the 481/2K26/JOEMASHUPS.

---

## Part B — NON-WRESTLER HUNT LIST (21 need a model, 3 have one)

**Per-target fields (phase-1 format):** book character (exact book spelling) →
real person → what they're known for → search aliases → best model source →
book evidence → model status.

**Model-source honesty:** for MOST non-wrestlers, no game on Earth has their model
— Tripo3D/custom build from reference is the realistic path. The exceptions are
noted per entry (Kodak/GTA, the wrestler addenda in Part C). GTA V ped hunts may
turn up rapper peds for several entries — the browser hunt should check
gta5-mods.com + FiveM resources for each rapper, not just Kodak.

### Rappers (9 need a model, 1 has one)

#### 1. Lil Bill → KODAK BLACK — FIRST (Mars's named example)
- **Book character:** Lil Bill — "The Project Baby". Faction: NWC / The Inner
  Circle (with Kray-Z + Ronye, under Judas Messiah).
- **Real person:** Kodak Black (Bill Kahan Kapri) — Florida rapper, "No Flockin",
  "Tunnel Vision", "ZEZE".
- **Search aliases:** Kodak Black, Project Baby, Lil Kodak, Bill Kapri.
- **Best model source:** **GTA VI** — CONFIRMED: Kodak Black appears as an NPC in
  GTA VI (launched Nov 19, 2026, PS5/Xbox Series X|S), in Rockstar's own Launch
  Gallery (Nov 5, 2026, 39 screenshots) at the Jack of Hearts club in Vice City —
  face tattoos, signature hairstyle, jewelry, 1800 Block necklace; confirmed by
  his attorney Bradford Cohen (video, Nov 6, 2026). **BUT the model cannot be
  pulled from GTA VI files yet** — the game is console-only, no PC version, no
  extraction tools exist for it (launched yesterday). Practical routes, in order:
  (a) browser hunt on gta5-mods.com + FiveM for a GTA V Kodak Black ped mod
  (web search did not surface one — the hunt checks directly); (b) Tripo3D/custom
  build from the GTA VI Launch Gallery screenshot as reference (public, Rockstar's
  own image); (c) long-term: GTA VI PC release + extraction tools (unknown
  timeline). **Do NOT claim a GTA VI pull until the tools exist.**
- **Book evidence:** Book 5 Pt 2 line 3021 (full description — see §A1). Manifest:
  "Project Baby", NWC. Mars confirmed ~18:05 the books have a person based on
  Kodak Black.
- **Model status:** NO model anywhere. **WRESTLES** (Inner Circle brawls).

#### 2. Kray-Z → JAY-Z
- **Book character:** Kray-Z — "The Mogul", "The Wildcard". Faction: The Dynasty
  + The Inner Circle.
- **Real person:** Jay-Z (Shawn Carter) — rapper/mogul, Roc-A-Fella, "99 Problems",
  "Empire State of Mind".
- **Search aliases:** Jay-Z, Jay Z, Shawn Carter, Hova, Jigga.
- **Best model source:** GTA V ped hunt (gta5-mods.com / FiveM) first; Tripo3D
  from reference if no ped exists. No game ships a Jay-Z model.
- **Book evidence:** Manifest line: "Kray-Z, The Mogul / Jay-Z Archetype", LP 22.
  Book 5 Pt 2 line 3024: "Kray Z (The Wildcard): A man with crazy eyes and a
  twitch, holding a crowbar." Inner Circle member (lines 3368, 3396-3397).
- **Model status:** NO model anywhere. **WRESTLES.**

#### 3. Ronye → KANYE WEST
- **Book character:** Ronye — "The Visionary", "The Cultist". Faction: The Dynasty
  + The Inner Circle.
- **Real person:** Kanye West (Ye) — rapper/producer, "Gold Digger", "Stronger",
  Yeezy.
- **Search aliases:** Kanye West, Ye, Yeezy.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships a Kanye model.
- **Book evidence:** Manifest line: "Ronye, The Visionary / Kanye Archetype",
  LP 11. Book 5 Pt 2 line 1097: "Ronye (The Cultist) offers his services to The
  Administration, claiming he knows the 'Spells' to bind Vain." 69 mentions.
- **Model status:** NO model anywhere. **WRESTLES.**

#### 4. Krusha P → PUSHA T
- **Book character:** Krusha P — "The Dealer". Faction: The Dynasty.
- **Real person:** Pusha T (Terrence Thornton) — rapper, Clipse, "Grindin'",
  "The Story of Adidon".
- **Search aliases:** Pusha T, Pusha, Terrence Thornton, King Push.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships a Pusha T model.
- **Book evidence:** Manifest line: "Krusha P, The Dealer / Pusha T Archetype".
  Book 5 Pt 2 line 1449: "re-establishes Krusha P not just as a monster, but as
  the smartest businessman in the room. He moves weight, and now, he is the
  weight." 95 mentions.
- **Model status:** NO model anywhere. **WRESTLES.**

#### 5. Slime → YOUNG THUG
- **Book character:** Slime. Duo with Prince (see #6).
- **Real person:** Young Thug (Jeffery Williams) — rapper, YSL, "Best Friend",
  "Hot".
- **Search aliases:** Young Thug, Thug, Thugger, Jeffery Williams, Slime, YSL.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships a Young Thug model.
- **Book evidence:** Book 6 Pt 1 line 220: "Slime & Prince (Thug & Keed Types):
  The chaotic, unpredictable duo." One-line roster entry (same chapter list as
  Pretty Flacko / Club God / Bad Gal).
- **Model status:** NO model anywhere. (Wrestling status unclear from the one
  line — listed with the wrestling duo; treat as wrestles unless the books say
  otherwise.)

#### 6. Prince → LIL KEED
- **Book character:** Prince. Duo with Slime (see #5).
- **Real person:** Lil Keed (Raqhid Render) — rapper, Young Thug's protégé,
  "Nameless", "Snake" (d. 2022).
- **Search aliases:** Lil Keed, Keed, Raqhid Render.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships a Lil Keed model.
- **Book evidence:** Book 6 Pt 1 line 220 (same line as Slime).
- **Model status:** NO model anywhere.

#### 7. Pretty Flacko → ASAP ROCKY
- **Book character:** Pretty Flacko — "The fashion-forward high-flyer".
- **Real person:** ASAP Rocky (Rakim Mayers) — rapper, "Peso", "Fashion Killa".
- **Search aliases:** ASAP Rocky, A$AP Rocky, Pretty Flacko, Rakim Mayers, Lord
  Flacko.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships an ASAP Rocky model.
- **Book evidence:** Book 6 Pt 1 line 217: "Pretty Flacko (ASAP Rocky Type): The
  fashion-forward high-flyer." "Pretty Flacko" IS Rocky's own nickname.
- **Model status:** NO model anywhere. **WRESTLES** (high-flyer).

#### 8. Club God → BEATKING
- **Book character:** Club God — "The heavy hitter with the club bangers". Runs
  the underground wrestling scene in the South.
- **Real person:** BeatKing (Justin Riley) — Houston rapper, "Then Leave",
  "SDAB" (d. 2024).
- **Search aliases:** BeatKing, Club God, Justin Riley.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. No game ships a BeatKing model.
- **Book evidence:** Book 6 Pt 1 line 218: "Club God (BeatKing Type): The heavy
  hitter with the club bangers." Line 368: "Character: The Club God (BeatKing
  Archetype)." Full chapter (Ch. 3, "The Club God & The Dirty South"), match vs
  Judas Messiah in a strip club brawl (line 384). "THICK! I'M THICK!" (line 392).
- **Model status:** NO model anywhere. **WRESTLES.**

#### 9. La Flame → TRAVIS SCOTT
- **Book character:** La Flame. Faction: Hollywood.
- **Real person:** Travis Scott (Jacques Webster) — rapper, "SICKO MODE",
  "Goosebumps", Astroworld.
- **Search aliases:** Travis Scott, La Flame, Cactus Jack, Jacques Webster.
- **Best model source:** GTA V ped hunt first; Tripo3D from reference if no ped
  exists. (Note: Travis Scott had a Fortnite concert/skin — a Fortnite skin is
  NOT an extractable source for Bannon; do not chase it. Tripo3D is the path if
  no GTA ped exists.)
- **Book evidence:** Manifest line: "La Flame, Travis Scott Archetype". Book 5
  Pt 2 line 5106: "La Flame (Travis Scott type) calls in his fans ('The Ragers')
  to block the highway, creating a chaotic mosh-pit traffic jam." (Travis Scott
  also has a GTA VI song, "RHYNO", per press — no NPC confirmed for him.)
- **Model status:** NO model anywhere. Appears on screen (Hollywood scenes);
  wrestling status unclear — treat as on-screen presence first.

### Artists (4 need a model, 1 has one)

#### 10. Jean → JEAN-MICHEL BASQUIAT
- **Book character:** Jean — "The Radiant Child". Faction: The Gallery.
- **Real person:** Jean-Michel Basquiat — artist, neo-expressionism, crown motif
  (d. 1988).
- **Search aliases:** Basquiat, Jean-Michel Basquiat.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Basquiat
  model. Reference: crown motif, paint-splattered clothes, dreadlocks.
- **Book evidence:** Manifest line: "Jean, The Radiant Child, Basquiat
  Archetype". Book 4 Pt 2 line 654: "Standing at the base of the Great Pyramid
  was The Radiant Child (Jean/Basquiat)." Line 647: "The Canvas of the Ancients
  (Basquiat's Domain)". Book 5 Pt 2 line 540: "Jean hit the Velvet Valley Driver
  on Vandal."
- **Model status:** NO model anywhere. **WRESTLES.**
- **Note:** Vincent Jean (Book 4 Pt 2 line 2851) is a two-headed abomination made
  from Jean + Vincent — a fusion, NOT a separate real-person character. No
  separate hunt.

#### 11. Vincent → VINCENT VAN GOGH
- **Book character:** Vincent — "The Starry Knight". Faction: The Gallery.
- **Real person:** Vincent van Gogh — artist, The Starry Night, Sunflowers
  (d. 1890).
- **Search aliases:** Van Gogh, Vincent van Gogh.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Van Gogh
  model. Reference: bandaged ear, Starry Night palette.
- **Book evidence:** Manifest line: "Vincent, The Starry Knight, Van Gogh
  Archetype". Book 4 Pt 2 line 718: "glowing with the soft, eerie light of The
  Starry Knight (Van Gogh)." Line 756: "It looked exactly like Van Gogh's The
  Starry Night brought to life." Line 790: "He bit Vincent's ear (referencing
  the Van Gogh ear incident)."
- **Model status:** NO model anywhere. **WRESTLES.**

#### 12. Salvador → SALVADOR DALÍ
- **Book character:** Salvador — "The Surrealist". Faction: The Gallery.
- **Real person:** Salvador Dalí — artist, surrealism, melting clocks (d. 1989).
- **Search aliases:** Salvador Dali, Dali.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Dalí model.
  Reference: upturned mustache, melting clocks, surrealist traps.
- **Book evidence:** Manifest line: "Salvador, The Surrealist, Dali Archetype".
  Book 4 Pt 2 line 109: "The Second Key is held by The Masterpiece's Surrealist
  (Dali), who has turned the ruins into a trap-filled funhouse." Line 110:
  "Dali's traps (hallucinogenic gas, melting clocks, confusing geometry)."
  Line 208: "The Surrealist (Salvador/Dali) stalks them from the shadows."
  Line 398: "Dali leaped — Springboard Coffin Drop."
- **Model status:** NO model anywhere. **WRESTLES.**

#### 13. Magdalena → FRIDA KAHLO
- **Book character:** Magdalena — "La Destructora / Kali", "The Manager".
  Faction: The Gallery.
- **Real person:** Frida Kahlo — artist, self-portraits, unibrow, flowers
  (d. 1954). (The character also carries the Kali goddess aspect — a dual
  identity: Kahlo the artist + Kali the goddess.)
- **Search aliases:** Frida Kahlo, Frida, Magdalena.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Frida Kahlo
  model. Reference: unibrow, flower crown, traditional Mexican dress + the Kali
  ritual aspect (censer, purple smoke).
- **Book evidence:** Manifest line: "Magdalena, La Destructora / Kali, Frida
  Kahlo Archetype". Book 4 Pt 2 line 817: "The Manager: Magdalena (Kali) is
  here, performing a ritual." Line 954: "Standing over him was Magdalena (Kali).
  She was chanting, waving a censer of thick, purple smoke." (No "Kahlo" hits
  in the book text itself — the manifest is the authority for the Kahlo basis.)
- **Model status:** NO model anywhere. NON-WRESTLER (manager/ritualist) — needs
  a model for on-screen presence.

### Actors (3 need a model)

#### 14. Agent Smith → WILL SMITH
- **Book character:** Agent Smith. Faction: Hollywood (producer).
- **Real person:** Will Smith — actor, Men in Black, The Fresh Prince of Bel-Air,
  King Richard.
- **Search aliases:** Will Smith, Agent Smith.
- **Best model source:** Tripo3D/custom build — no game ships a usable Will Smith
  model (old Men in Black games are low-poly, not a source). Reference: producer
  with sunglasses (Book 5 Pt 2 line 5041).
- **Book evidence:** Manifest line: "Agent Smith, Will Smith Archetype". Book 5
  Pt 2 line 5041: "Agent Smith (The Will Smith type) stood up from his
  producer's chair. He took off his sunglasses slowly." Line 4062: "A man with
  effortless charisma and a movie-star smile (Will Smith type)."
- **Model status:** NO model anywhere. NON-WRESTLER (producer) — needs a model
  for on-screen presence.

#### 15. Lucious → TERRENCE HOWARD
- **Book character:** Lucious — "The Theorist". Faction: Hollywood.
- **Real person:** Terrence Howard — actor, Empire (Lucious Lyon), Hustle & Flow;
  known for his "Terryology" math theories (1×1=2).
- **Search aliases:** Terrence Howard, Lucious Lyon, Terryology.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Terrence
  Howard model. Reference: turtleneck, intense stare, geometric shapes.
- **Book evidence:** Manifest line: "Lucious, Theorist / Terrence Howard".
  Book 5 Pt 2 line 4765: "Lucious (The Theorist): A man in a turtleneck, staring
  intensely at a geometric shape he drew on a napkin." Line 4766: "You're all
  missing the math. One times one equals two... It's Terryology."
- **Model status:** NO model anywhere. NON-WRESTLER (theorist NPC) — needs a
  model for on-screen presence.

#### 16. Trap Shinobi / Jaleel → JALEEL WHITE / STEVE URKEL
- **Book character:** Trap Shinobi (Jaleel Friday) — "The Glitch / Smart Mark
  Ninja" + "Jaleel (The Icon / Speedster)". Faction: The Alliance (core cast).
- **Real person:** Jaleel White — actor, Family Matters (Steve Urkel). The
  character blends Urkel (look/catchphrase) + Sonic the Hedgehog (speed —
  fictional overlay, not a real-person basis).
- **Search aliases:** Jaleel White, Steve Urkel, Urkel, "Did I do that".
- **Best model source:** Tripo3D/custom build ONLY — no game has a Jaleel White /
  Urkel model. TWO forms needed: (a) the NINJA (Trap Shinobi — his main in-game
  form, the default); (b) the URKEL form (suspenders, high-water pants,
  oversized glasses, high-pitched laugh — a second form/attire).
- **Book evidence:** See §A6 (full evidence — "90s Sitcom Icon", Urkel look,
  "Did I do that?" ×3, "The sitcom is cancelled. Welcome to the trap.").
- **Model status:** NO model anywhere — NOT in the 59-entry roster, no GLB.
  **WRESTLES** (ninja form). Core Alliance character — high priority.

### Other real people (5 need a model, 1 has one)

#### 17. The Bad Gal → RIHANNA
- **Book character:** The Bad Gal — "The ultimate boss/manager".
- **Real person:** Rihanna (Robyn Fenty) — singer, "Umbrella", "Diamonds", Fenty.
- **Search aliases:** Rihanna, Bad Gal, Robyn Fenty.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Rihanna model.
- **Book evidence:** Book 6 Pt 1 line 219: "The Bad Gal (Rihanna Type): The
  ultimate boss/manager." Book 6 Pt 2 line 140: "The Bad Gal (Rihanna Type) is
  at the command desk, frantically trying to scrub the hard drives." ("Bad Gal"
  is Rihanna's own nickname.)
- **Model status:** NO model anywhere. NON-WRESTLER (boss/manager — "she doesn't
  wrestle; she directs") — needs a model for on-screen presence.

#### 18. Devon Trust → ELON MUSK
- **Book character:** Devon Trust — "Tech Lord", "The Tech Mogul".
- **Real person:** Elon Musk — tech billionaire, Tesla/SpaceX/X.
- **Search aliases:** Elon Musk, Devon Trust.
- **Best model source:** Tripo3D/custom build ONLY — no game has an Elon Musk
  model. Reference: "Occupy Mars" t-shirt, flamethrower, Cybertruck.
- **Book evidence:** Manifest line: "Devon Trust, Tech Lord, Elon Musk
  Archetype". Book 5 Pt 2 line 5324: "Devon Trust (the Tech Mogul who hates
  being called Elon)". Line 5336: "Devon Trust (The Tech Lord) stepped out. He
  wore a 'Occupy Mars' t-shirt and held a flamethrower." Line 5343: "For the
  last time, Ronald. My name is Devon Trust. I am a distinct legal entity!"
  Line 5465: Cybertruck battery sacrifice.
- **Model status:** NO model anywhere. NON-WRESTLER (tech mogul NPC) — needs a
  model for on-screen presence.

#### 19. Ronald Slump → DONALD TRUMP
- **Book character:** Ronald Slump — "President Slump", "The Billionaire
  President". Faction: The Administration.
- **Real person:** Donald Trump — 45th/47th U.S. President, businessman.
- **Search aliases:** Donald Trump, Trump, President Slump.
- **Best model source:** Tripo3D/custom build ONLY — no game ships a usable Trump
  model (parody games exist but nothing extractable). Reference: suit, red tie,
  podium.
- **Book evidence:** Manifest line: "Ronald Slump, President Slump, Billionaire
  President". Book 5 Pt 2 line 2257: "President Slump's secret bunker: Sector
  10 (The White House Replica)." Book 6 Pt 1 line 254-256: debate vs Senator
  "Vanilla" Mitts ("I say we lower the boom! WOOO!"). "Slump" is the Trump
  parody name; his son is Donald Slump Jr. (Donny Jr. — Flair/Miz-based as a
  wrestler, phase 1 #27).
- **Model status:** NO model anywhere. NON-WRESTLER (President, authority
  figure) — needs a model for on-screen presence.

#### 20. The Ring Announcer → MELISSA SANTOS
- **Book character:** The Ring Announcer.
- **Real person:** Melissa Santos — Lucha Underground ring announcer.
- **Search aliases:** Melissa Santos.
- **Best model source:** Tripo3D/custom build ONLY — no game has a Melissa Santos
  model.
- **Book evidence:** Book 6 Pt 1 line 642: "The Ring Announcer (Melissa Santos
  Type):" — one-line role entry. (Lower priority: a role, not a named character
  with story weight — but she appears in the ring, so she needs a model if the
  announcer role is rendered in 3D.)
- **Model status:** NO model anywhere. NON-WRESTLER (ring announcer).

#### 21. The Dad / Mr. Ford → JOHN CENA SR.
- **Book character:** The Dad / Mr. Ford — "The Guardian", holds the Medallion.
- **Real person:** John Cena Sr. — John Cena's dad, wrestling promoter.
- **Search aliases:** John Cena Sr., The Dad, Mr. Ford.
- **Best model source:** Tripo3D/custom build ONLY — no game has a John Cena Sr.
  model.
- **Book evidence:** Book 6 Pt 2 line 960: "The Medallion is held by 'The Dad'
  (A character based on John Cena's dad / a goofy wrestling promoter type)."
  Phase 2 recorded him as role-only/off-screen — WRONG (re-sweep 2026-11-20):
  he APPEARS on-screen with dialogue in Book 6 Pt 2 Ch. 17 (tied to a dining
  chair, talks to Ford and Vane, mailed the medallion to JPCW).
- **Model status:** NO model anywhere. NON-WRESTLER (promoter/guardian) — needs
  a model for on-screen presence. (Blocked on Mars's Tripo3D call.)

### Already HAVE a model (3) — reference, NOT hunt targets

| Book character | Real person | Model in hand |
|---|---|---|
| Stan "Honey" Combs | P. Diddy (music mogul) | STAN_COMBS_gear.glb + repaired variant. Mars-confirmed ~17:45 (books never name Diddy). |
| Edwin J. Kennedy | Vince McMahon (promoter) | 5 GLBs (edwin_kennedy + EDWIN_KENNEDY variants). Book + Mars confirmed. |
| Pablo | Pablo Picasso (artist) | PABLO.glb + variants, WIRED in the game. Book 5 Pt 2 "Picasso Face" / "Picasso scar". |

### Role-only (no model needed unless they appear in 3D)

- **Commentary (Anderson Cooper Type)** — Book 6 Pt 1 line 268: "Commentary
  (Mainland News — Anderson Cooper Type)". A VOICE, not a character. No model
  needed.
- **The Dad (John Cena's dad)** — MOVED to "Other real people" (§B, #21): the
  re-sweep (2026-11-20) found he appears on-screen with dialogue in Book 6 Pt 2
  Ch. 17 — he is NOT role-only. (Was listed here as off-screen; that was wrong.)
- **Senator "Vanilla" Mitts** — Book 6 Pt 1 line 254: Slump's debate opponent.
  "Mitts" echoes Mitt Romney (senator, "vanilla" moderate) — a WEAK name echo,
  no archetype stated. NOT a confirmed basis. Recorded only; not a hunt target
  unless Mars confirms. If he ever needs a model, it's a generic-politician
  build, not a Romney likeness hunt.
- **Tiffany Star** — "Reality Star Diva" (manifest), "Vapid, obsessed with likes"
  (Book 5 Pt 2 line 4879). NO real-person basis found — a generic reality-star
  parody, not a specific person. NOT a hunt target. (Tripo3D path if Mars wants
  her modeled — she belongs in the procedural-only appendix category, not the
  real-person hunt.)
- **"Mars" + "Saturn" (The Dynasty, manifest-only)** — no basis found. "Mars" may
  be based on the author himself. Not hunt targets.

---

## Part C — PHASE-1 ADDENDA (wrestler-based characters phase 1 missed)

Three wrestler-based book characters were NOT in phase 1's 35-target list. They
belong on the hunt list (same format, same rules: 2K26 → 2K25 → 2K24 → older,
community mods preferred).

#### C1. Maroon → RON SIMMONS / FAROOQ (APA)
- **Book character:** Maroon — "The Powerhouse". Duo with Hawk as The Bar Room
  Brawlers (B.R.B.).
- **Real wrestler:** Ron Simmons (Farooq).
- **Search aliases:** Farooq, Ron Simmons, Farooq Asaad, APA, The Bar Room
  Brawler.
- **Era (oldest-is-default):** 1996–1997 Nation of Domination Farooq = DEFAULT.
  1998–2002 APA Farooq (the book's context) is the key later attire; 2000s
  later.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Book 5 Pt 2 lines 3281-3283: "Maroon (The Powerhouse): A
  brickhouse of a man with a do-rag, sunglasses, and a stare that could melt
  steel. Archetype: Farooq / APA." Line 3283: "THE BAR ROOM BRAWLERS (B.R.B.) —
  PROTECTION & BEATDOWNS." 96 mentions in Book 5 Pt 2, 11 in Book 6 Pt 2.
- **Model status:** NO model anywhere (the mapping_481 "Maroon" hit is #279
  Ricardo Marona "Maroon Bello" — a false positive; no GLB anywhere).

#### C2. The Dragon → DRAGO (luchador)
- **Book character:** The Dragon. (NOT Ryuji "The Dragon" Tatsu — a name
  collision: two book characters called "The Dragon". Tatsu is the JPCW veteran;
  this one is the Drago luchador.)
- **Real wrestler:** Drago (Víctor Manuel Soto Flores) — Lucha Underground / AAA.
- **Search aliases:** Drago, El Drago, Drago AAA.
- **Era:** 2010s Lucha Underground Drago (blue scaly suit, green mist) = the
  primary era.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Book 6 Pt 2 line 896: "The Dragon (Drago Type): A wrestler
  in a blue scaly suit with a long tongue. He sprays Green Mist into the air."
  One-line roster entry in the Temple/Lucha list.
- **Model status:** NO model anywhere.

#### C3. The Dino → LUCHASAURUS
- **Book character:** The Dino.
- **Real wrestler:** Luchasaurus (Austin Matelson) — AEW.
- **Search aliases:** Luchasaurus, Killswitch, Austin Matelson.
- **Era:** 2018+ Lucha Underground / AEW Luchasaurus (dinosaur mask) = the only
  era.
- **Games:** 2K26 → 2K25 → 2K24 → older.
- **Best modder source:** none known — PWM search first.
- **Book evidence:** Book 6 Pt 2 line 897: "The Dino (Luchasaurus Type): A
  massive man in a dinosaur mask. He growls, doing a nimble spin kick."
  One-line roster entry (same list as Drago).
- **Model status:** NO model anywhere.

#### C4. Hawk → BRADSHAW / JBL — NO SEPARATE HUNT (alias)
- **Book character:** Hawk — "The Texan". Duo with Maroon as The Bar Room
  Brawlers.
- **Real wrestler:** Bradshaw = JBL (John Layfield) — THE SAME PERSON as phase 1
  #28, The Secretary of Defense (JBL). One JBL mod serves both characters.
- **Book evidence:** Book 5 Pt 2 lines 3279-3280: "Hawk (The Texan): Huge,
  wearing a cowboy hat, vest, and chewing a cigar... Archetype: Bradshaw / APA."
- **Model status:** NO model anywhere (covered by the phase-1 JBL hunt).

---

## Part D — UNCERTAIN UPDATES (10 — none resolved, new evidence on 5 + 1 new uncertain)

Per the task: do NOT hunt these until Mars rules. This audit did NOT resolve any
of the 9 — but it found NEW evidence on four of them, recorded here. (Phase 1's
Part E has been annotated with the same evidence — status unchanged for all 9.)
Re-sweep update (2026-11-20): new evidence on 5 more (Vandal, Butcher, Shackle
III, Kid Glide, Cubist) + 1 NEW UNCERTAIN (Finxsse). Nothing promoted — all stay
blocked.

| Book character | New evidence from this audit | Status |
|---|---|---|
| The Vandal | **Evidence STRENGTHENED (Hogan echo).** Book 5 Pt 2 line 2153: "The Vandal (Hollywood Leader): He wore a black bandana, sunglasses, and a feather boa made of barbed wire. He strutted with a 'Gangsta Lean,' playing air guitar..." Black bandana + sunglasses + "Hollywood Leader" + NWC leader (nWo parallel) is a strong Hogan cluster — but still no explicit archetype, no mustache/"brother"/leg-drop signal. **RE-SWEEP (2026-11-20):** evidence STRENGTHENED and MIXED — Book 6 Pt 2 Ch. 16: "He sounds like Hollywood Hogan in 1998, but darker" + Hogan dialogue ("Whatcha gonna do... when the corruption runs wild on you?!"); Finger Poke of Doom recreation (Book 5 Pt 2 Ch. 79). BUT he speaks street slang throughout Book 5 and runs a black-market hip-hop show. Record BOTH registers for Mars's ruling. | STAYS UNCERTAIN. If Hogan-based: model source = WWE 2K Hogan mods. |
| The Butcher | **NEW COMPLICATION.** Book 4 Pt 2 lines 1814, 2400: 'Jack "The Butcher" Slade (The Warden)' — Jack Slade (Cactus Jack, phase 1 #9) is HIMSELF called "The Butcher". So "The Butcher" (Cody's volatile signing, Book 4 lines 135-150) might BE Slade under his nickname, not a separate Abdullah-based character. Two candidates now: (a) Abdullah the Butcher (gimmick echo), (b) Jack Slade himself (shared nickname). **RE-SWEEP (2026-11-20):** third candidate — (c) Curtis Bowe (Book 7: "feral butcher gimmick"). | STAYS UNCERTAIN. Mars must rule whether The Butcher is a separate character at all. |
| The Drifter | **Evidence WEAKENED.** Found in the Book 5 (1) variant (lines 4595-4640): "The Drifter: Brawler", "The Legends: The Patriot & The Drifter", "Kray-Z vs. The Drifter" — a pure brawler, NO guitar/musician signals at all. The Elias echo is name-only. (The Patriot precedent — Del Wilkes wrestled as "The Patriot" and the round-1 match was approved — suggests a name-only echo is not a basis.) | STAYS UNCERTAIN. Mars rules; the evidence now leans filler. |
| Shackle III | **"Air Jordan" tag CONFIRMED in the books.** Book 4 Pt 2 lines 198, 1076: "Shackle III (Air Jordan)" (twice). The tag is author-written, not inferred. **RE-SWEEP (2026-11-20):** civilian name "Air" Jordan confirmed (Book 4 (1) Ch. 69: "'Air' Jordan (a high flyer)"); the extended roster literally names the character "Air Jordan." | STAYS UNCERTAIN. Mars rules whether the Jordan tag is a basis or a style joke. If Jordan-based: NON-WRESTLER (athlete) — model source = NBA 2K games (Jordan is a playable legend). |
| The Celtic Fury | No new evidence. Sheamus "Celtic Warrior" echo + Braveheart Bomb finisher (William Wallace) — as the audit found. | STAYS UNCERTAIN. |
| Zenith | No new evidence. Book 1 World Heavyweight Champion, "Paragon of Precision", finisher Modified Emerald Flowsion (Misawa's move) — as the audit found. | STAYS UNCERTAIN. |
| Petrenko | No new evidence beyond the audit's. Book 7 line 94: "She hands Bannon off to Nikolai Petrenko. The giant supports Bannon weight easily." Nikolai + Russian + giant = Volkoff echo only. | STAYS UNCERTAIN. |
| The Jester | Clarification: dialogue DOES exist in the Book 1 planning passage (line 533: "> THE JESTER: 'You call this control, Bannon?...'") and a World Title Match is planned (lines 562-568) — but all of it is in a PLANNING passage, not narrated prose. No real-person signal at all. | STAYS UNCERTAIN (on whether planned-but-unwritten counts as a book character). If Mars confirms him as a character, he is filler (original), not a hunt target. |
| Kid Glide | **CORRECTION (re-sweep 2026-11-20):** phase 2 said "Zero hits in any manuscript" — WRONG. Kid Glide appears on-screen in Book 4 (1) Ch. 66 (sent into a minefield as a human shield, dies). No real-person basis evidence. | STAYS UNCERTAIN. |
| The Cubist | **NEW EVIDENCE (re-sweep 2026-11-20):** Book 5 (1) shows The Cubist as a SEPARATE character — "a new, blocky monster made of sewn-together jobbers" (Ch. 22), member of The Masterpiece 2.0. Still no real-person basis stated (cubism is a style, not a person). | STAYS UNCERTAIN. |
| Finxsse | **NEW UNCERTAIN (re-sweep 2026-11-20):** Eddie Guerrero + Brock Lesnar STYLE basis — self-identification ("I'm Eddie Guerrero and Brock Lesnar in one body, man!" — Book 1 line 1943), F-5 finisher (The Getback Slam), Three Amigos suplexes, Book 2 Ch. 24 rap. Look/gimmick is original (Narvin Jackson, "The Street Avenger"). | STAYS UNCERTAIN. Mars rules whether style-basis counts — if yes, Finxsse needs Lesnar + Guerrero attires; if no, he stays an original build. |

---

## Part E — MODEL-SOURCE RESEARCH (Kodak / GTA)

### Kodak Black in GTA VI — verified (web search, 2026-11-20)
- **GTA VI launched November 19, 2026** (PS5 + Xbox Series X|S). Rockstar's
  Launch Gallery (Nov 5, 2026 — 39 screenshots) shows a character modeled on
  Kodak Black at the Jack of Hearts club in Vice City: face tattoos, signature
  hairstyle, jewelry, 1800 Block necklace. Confirmed by Kodak's own camp
  (attorney Bradford Cohen, video Nov 6, 2026). He is an NPC playing himself
  (or a character that is him). Rockstar has not officially named him or
  confirmed voice/mocap work.
- **Extraction status: NOT POSSIBLE YET.** GTA VI is console-only; no PC
  version exists and no extraction tools exist for its files (launched
  yesterday). Do not promise a GTA VI pull until the tools exist.
- **GTA V ped hunt:** no specific GTA V Kodak Black ped mod surfaced via web
  search — but gta5-mods.com is poorly indexed by web search, so absence from
  search results is NOT proof of absence. The browser hunt must check
  gta5-mods.com + FiveM resources directly. GTA V modding is mature (OpenIV,
  Script Hook V, Add-On Peds; Rockstar published formal Mod Guidelines Sept 10,
  2026 tolerating free single-player mods).
- **Fallback:** Tripo3D/custom build from the GTA VI Launch Gallery screenshot
  as reference (public, Rockstar's own image).
- Sources: newsongta.com, insider-gaming.com, games.gg, usatoday.com (all Nov
  5–7, 2026).

### General model-source map for the phase-2 hunt
| Character group | Best source | Notes |
|---|---|---|
| Kodak Black (Lil Bill) | GTA VI (exists, not extractable) → GTA V ped hunt → Tripo3D | See above. |
| Other rappers (Jay-Z, Kanye, Pusha T, Thug, Keed, Rocky, BeatKing, Travis Scott) | GTA V ped hunt (gta5-mods.com / FiveM) → Tripo3D | No game ships these models. Def Jam games have OTHER rappers (DMX, Snoop, Ludacris, etc.) — not ours. |
| Artists (Basquiat, Van Gogh, Dalí, Kahlo) | Tripo3D/custom build ONLY | No game has these models. |
| Actors (Will Smith, Terrence Howard, Jaleel White) | Tripo3D/custom build ONLY | No game ships usable models. |
| Rihanna, Elon Musk, Trump, Melissa Santos | Tripo3D/custom build ONLY | No game ships these models. |
| Farooq, Drago, Luchasaurus (Part C) | WWE 2K modding communities (PWM first) | Same as phase 1. |
| Shackle III IF Jordan-based | NBA 2K games (Jordan is a playable legend) | Needs Mars's ruling first. |
| The Vandal IF Hogan-based | WWE 2K modding communities | Needs Mars's ruling first. |

---

## Part F — ACTIONS FOR THE PARENT

1. **BOOK_MATCHES.md updates — DONE (doc-correction lane, 2026-11-21):** the 3
   phase-2 withdrawals (#22 Mil Mascaras → El Toro de Oro, #98 Andre the Giant →
   The Titan, #263 Micro Propolis → Lil Bill) PLUS the re-sweep withdrawal (#140
   Iron Blaster → Iron Tusk). Each entry is now "NONE — no book match" with its
   v2 fallback (Rio Mascaro / Behemoth / Drone Hive / Ike Cannon), same pattern
   as the Taue/Ka Shin edits. Header counts: 53 → **49 approved**; book-matched
   total 62 → **58**; unmatched 419 → **423**.
2. **Phase-1 HUNT_LIST.md:** Part E annotated with the Part D evidence (done by
   this lane). Part A could gain the 3 Part C addenda (Maroon, Drago, Dino) —
   parent's call whether to merge them into phase 1 or keep them here.
3. **Browser hunts to run (through the parent):** (a) GTA V Kodak Black ped on
   gta5-mods.com + FiveM; (b) GTA V peds for the other 8 rappers (Jay-Z, Kanye,
   Pusha T, Young Thug, Lil Keed, ASAP Rocky, BeatKing, Travis Scott) — one hunt
   can cover all 9 rappers; (c) PWM/SmackTalks for Farooq, Drago, Luchasaurus
   (fold into the running roster hunt if it is still open).
4. **Tripo3D/custom-build queue (no browser hunt — build path):** the 4 artists,
   3 actors, Rihanna, Elon Musk, Trump, Melissa Santos (12 characters) + the
   re-sweep's 3 new Tripo3D-only finds (Warhol, Rodin, John Cena Sr. — 15
   characters total). These have no game source; they go to the Tripo3D/build
   lane when it is staffed.
   Trap Shinobi is the highest-priority build (core Alliance character, no model
   at all — ninja form default, Urkel form as second attire).
5. **Mars's rulings still needed:** the 10 UNCERTAIN (Part D, incl. Finxsse) +
   whether #98 Andre re-homes to The Giant + whether Chief Red Cloud's
   historical-namesake status matters to him + whether Iron Tusk → Road Warrior
   Hawk is confirmed. Do NOT hunt the uncertain 10 until he rules.
6. **No git work done by this lane** (read-only, per the brief). No downloads,
   no conversions.

---

## Sources + method note

- **Books (primary authority):** `~/workspace/bannon-upgrade-hosting/Off The Top
  Rope *.txt` (Books 1–7 canonical set + cast file; Book 5 (1) variant checked
  for The Drifter; Book 1/2 variants checked for Cruz).
- **Roster manifest:** `~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/BannonFullRosterManifest.cpp`
  (83 entries).
- **Match docs:** `bannon-verify-and-complete/BOOK_MATCHES.md` (round 1, 53),
  `BOOK_MATCHES_ROUND2.md` + `lanes/bookmatch2-a/b/c/BOOK_MATCHES2_A/B/C.md`
  (round 2), `lanes/bookmatch-audit/BOOKMATCH_AUDIT.md`,
  `lanes/canon-deep/DEEP_SEARCH.md` (pool + exclusions).
- **Model status:** `~/workspace/bannon-model-mapping/mapping_481.json` +
  `MODEL_MAPPING.md`; `~/workspace/bannon-upgrade/roster.json` (59);
  `~/workspace/bannon-2k26-models/payload/assets/models/2k26/index.json` (57);
  `~/workspace/joemashups-wireup/converted/` (28 GLBs);
  `bannon-upgrade/assets/characters/` + `bannon-upgrade/assets/models/` +
  `bannon-upgrade-hosting/assets/characters/`.
- **GTA VI / Kodak research:** web search 2026-11-20 (newsongta.com,
  insider-gaming.com, games.gg, usatoday.com, wisevoter.com).
- **Working greps saved in this workdir:** `archetype-hits.txt` (all "X
  Archetype" hits), `grep-types.txt` (all "(X Type)" hits), `grep-rappers.txt`
  (832 rapper/non-wrestler hits), `grep-audit.txt` (687 audit-target hits),
  `grep-slime-prince.txt`.
- **What this phase does NOT claim:** a total census of ALL book characters
  (same caveat as phase 1 — the manifest has 83, the books hold more). The
  counts cover only characters verified as based on a real person.
