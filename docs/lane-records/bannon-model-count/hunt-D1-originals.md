# HUNT BATCH D1 — Book-original moveset characters missing models (18)

**Lane:** Bannon model-count · **Date:** 2026-11-21 ~18:00 EST · **Branch context:** `muse/web-upgrade` head `87b5a42a`
**Method:** book descriptions quoted from the canon docs on disk (`canon/00_cast_and_world.md` via
`~/workspace/bannon-wave3b-characters/`, `canon/05a_book5_level99_part1.md` + `BannonExtendedRoster.cpp` via
`~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/`, `canon/06_book6_kayfabe_is_real.md` via
`~/workspace/bannon-wave3b-characters/`); 481-mapping checked in
`~/workspace/bannon-roster-completeness/docs/mapping_481.json` (`book_match_r1`/`r2` fields);
placeholder pool = the 93 `union_model_keys` in `count_webupgrade.json`.

**Standing flags (apply to the whole batch):**
- **Tripo3D access is a PENDING QUESTION for Mars — flagged on every MAKE route below, never assumed.**
- **Daz 3D Genesis: Mars HAS access** — the strongest MAKE route for suited/corporate characters (business suits,
  military uniforms, and formal wear are standard Daz content).
- **PR #268 body-morph technique (donor-blend):** 2K26 models share body topology, so the delta between two real
  bodies IS a morph target — no invented geometry. Donor-blend = take a same-build 2K26 model, morph it toward a
  second donor, new head/face + attire. Works best when both donors are 2K26 models.
- **KoC2 decoded GLBs exist now** in `~/workspace/creator-koc2-renders/glb/` (155 rigged 55-bone GLBs decoded by the
  creator-renders lane for preview renders). Several of this batch's *proposed* KoC2 matches are in there — but those
  are **low-poly PS2-era models**, and the 481 mapping still lists them UNDECODABLE for roster purposes. Treat them as
  a *possible low-poly source* that needs pipeline verification (rig/texture/quality bar), NOT as a done FIND.
- **The 481 `book_match` proposals are proposals, not Mars rulings.** E.g. the Auditors' bios explicitly "wait for
  Mars's ruling" (`bios-normalize/snapshots/section-c/README.md`).
- **Placeholders are FALLBACK ONLY, clearly labeled NOT canon.** They must look right (body type + look), and they
  are a stopgap until the MAKE (or FIND) model lands.

## Route-change summary (read first)

| Character | Assigned route | Actual route after checking | Why |
|---|---|---|---|
| JOHN_FORD | MAKE | **FIND** | Book 6: "The Marine/John Cena archetype" — crowd chants "CENA! CENA! CENA!"; the manifest lists John Ford (John Cena) among identities taken. JOHN_CENA already has a model in the 93. What he needs is a Ford *variant* (attire + head), not a new build. |
| AKON_WARRIOR | MAKE | **FIND-first, then MAKE** | 481 #184 Jamal → book-match r1 "Akon 'The Warrior'", tier **HIGH**, `WWE 2K22:in_hand` per mapping_481. (I could not locate the 2K22 Jamal file on disk in this pass — the claim is the mapping's, unverified by me.) KoC2 `jamal.glb` also exists decoded in creator-koc2-renders. If neither pans out, MAKE from BIG_E. |
| KENJI_SAITO, HIKARU_ARASHI, HEATH_BROKER | MAKE | **MAKE, with a VPW2 low-poly source in repo** | Each has a proposed 481 match whose VPW2 model is IN REPO (LOW tier): Yamazaki→Saito, Ohtani→Arashi, Johnny Smith→Heath. Low-poly upgrade path exists; a 2K-quality MAKE is still the target. |
| GHOST_OF_LAHORE, GREAT_WHITE_NORTH, HARDCORE_HARRY, FINANCE_DEMON | MAKE | **MAKE, with a decoded KoC2 GLB as possible low-poly source** | `hashif-khan.glb`, `manabu-nakanishi.glb`, `yoshihito-sasaki.glb`, `fugo-2-yumeji.glb` all exist in creator-koc2-renders/glb/. Low-poly only; needs pipeline verification. |
| CHIP, DICE, AUDITOR_PRIME, AUDITOR_SECOND, LION_OF_PUNJAB | MAKE | **MAKE (no decoded source)** | Their proposed KoC2 matches (#135 Ebosu, #304 Aizu, #362/#363 Great Koji, #274 Lion) have NO decoded GLB in the renders lane. KoC2 decoder is the long-term unlock; MAKE is the near-term route. |
| ASTRID, CELTIC_FURY, LADY_RHIANNON, GENERAL_VANCE | MAKE | **MAKE (no 481 match at all)** | No book_match entry in mapping_481. Pure MAKE. |

---

## 1. ASTRID ("The Ice Maiden")

**Book description** (`canon/00_cast_and_world.md`): *"Astrid 'The Ice Maiden' — LP 4/Exp 8. Swedish/JPCW asset.
Cold Structuralist; the perfect counter to Atlas's integrity — emotionless and precise. Style: Cold
Technician/Efficiency. Finisher: The Scandinavian Lock (Sharpshooter)."* Book 4 walk-on as Police Faction Warden.
**Female. No real-person basis. No 481 match.**
**MAKE route:** Donor-blend **KELLY_KELLY** (2K26, blonde female, high-flyer build) morphed toward **KENDAL_GREY**
for a colder, sharper frame; new head/face (pale Swedish features, ice-blonde hair) + ice-blue/white attire.
Daz Genesis female is the alternate build path (full control of the pale/ice look). Tripo3D from reference art —
access pending, flag for Mars.
**Placeholder (NOT canon): KELLY_KELLY** — blonde female of similar build; the pale/blonde read is the closest
"Ice Maiden" in the 93. Lacks the cold-technician gear, but body type + look match.

## 2. AUDITOR_PRIME (Auditor 1)

**Book description:** *"two masked men known as the Corporate Auditors"*, Book 3 (`HUNT_LIST_PHASE2.md`);
`BannonExtendedRoster.cpp`: *"Auditor 1 — IRS Auditor / Debt Collector — The Administration."* 481 #362 Great Koji
→ r2 "Auditor 1 — PAIRED with #363", tier UNDECODABLE, no decoded GLB. **Male, masked, suit. No real-person basis.**
**MAKE route:** Build the pair ONCE as a matched set (same base, varied mask + attire). Donor-blend
**EL_GRANDE_AMERICANO** (masked 2K26 base) with **EDWIN_KENNEDY** (corporate body) for the suit read; or Daz Genesis
+ business-suit assets — suits are Daz's home turf and this is the strongest Daz case in the batch. Tripo3D —
access pending.
**Placeholder (NOT canon): EL_GRANDE_AMERICANO** — a masked man of average build; the mask is the defining visual.
Gap: luchador gear, not a suit — the suit is what the MAKE fixes.

## 3. AUDITOR_SECOND (Auditor 2)

**Book description:** Same pair as above; `BannonExtendedRoster.cpp`: *"Auditor 2 — IRS Auditor / Forensic
Accountant — The Administration."* 481 #363 Great Koji (hooded) → r2 "Auditor 2 — PAIRED with #362", tier
UNDECODABLE, no decoded GLB. **Male, masked (hooded variant), suit. No real-person basis.**
**MAKE route:** Same matched-set build as Auditor Prime — same base, hooded-mask variant + different suit/attire
(forensic-accountant read: leaner, glasses/ledger props). Donor-blend EL_GRANDE_AMERICANO + EDWIN_KENNEDY, or Daz
Genesis + suit assets. Tripo3D — access pending.
**Placeholder (NOT canon): KAGE** — masked/hooded lean man (No Mercy rigged); the hood/mask read matches the hooded
Koji proposal. Gap: ninja gear, not a suit.

## 4. AKON_WARRIOR (Akon "The Warrior")

**Book description** (`canon/00_cast_and_world.md`): *"Akon 'The Warrior' — LP 5/Exp 1. African independent; Man of
Honor, fights only for ethical principle regardless of money; potential last-minute principled ally. OTR Persona:
'The Philosophy Instructor' — teaches martial arts philosophy, views wrestling as a spiritual contest of wills.
Style: Savage Striker/Power. Finisher: The Lion's Roar (Running Discus Clothesline)."*
**Route: FIND-first.** 481 #184 Jamal → r1 "Akon 'The Warrior'", tier **HIGH**, `WWE 2K22:in_hand`. If the 2K22
Jamal model is retrievable, it is the model (Jamal = big Samoan power striker — the savage-striker/power build fits).
KoC2 `jamal.glb` also exists decoded in creator-koc2-renders (low-poly fallback). **Caveat:** I could not locate the
2K22 Jamal file on disk in this pass — the in-hand claim is mapping_481's and needs verifying before it counts.
**MAKE fallback:** Donor-blend **BIG_E** + **TITUS_ONEIL** (two big Black powerhouses) with a new head/face and
African-inspired warrior attire. Daz Genesis alternate. Tripo3D — access pending.
**Placeholder (NOT canon): BIG_E** — Black powerhouse, savage-striker build, closest body + presence in the 93.

## 5. CELTIC_FURY (The Celtic Fury)

**Book description** (`canon/00_cast_and_world.md`): *"The Celtic Fury — LP 5/Exp 9. Wildcard embodying the reckless,
unbound freedom (Exp 5) Marquis is reclaiming. Style: Chaotic Brawler/High-Impact Throws. Finisher: The Braveheart
Bomb (Delayed Brainbuster). Independent (Ally), Scottish."* **No 481 match. No confirmed real-person basis** — the
bookmatch audit flags it UNCERTAIN ("'Celtic Fury' echoes Sheamus's 'Celtic Warrior'; 'Braveheart Bomb' references
William Wallace") and says do not use pending Mars's ruling. **Do NOT hunt Sheamus until Mars rules — MAKE as an original.**
**MAKE route:** Donor-blend **RUSEV** + **BRUTUS** (big bearded brawler bodies) with a new head/face (pale Scotsman,
red/auburn hair + beard) and kilt/tartan-accented attire. Daz Genesis alternate. Tripo3D — access pending.
**Placeholder (NOT canon): RUSEV** — big bearded powerhouse brawler; the high-impact-throw bruiser read matches.
Gap: Bulgarian look, not Scottish — the MAKE fixes the identity.

## 6. CHIP

**Book description:** `BannonExtendedRoster.cpp`: *"Chip — Gambler Technician — The High Rollers."*
`HUNT_LIST_PHASE2.md`: *"Dice + Chip (pair) — CONFIRMED FILLER — 'The High Rollers (Dice & Chip — Gambler Gimmick)',
Book 5 line 1751. No archetype."* 481 #304 Yoshiyuki Aizu → r2 "Chip — PAIRED with #135", tier UNDECODABLE, no
decoded GLB. **Male, gambler gimmick, technician. No real-person basis.**
**MAKE route:** Build as a matched set with Dice (same base family, varied attire — casino-chip motifs, suit/sharp
dresser). Donor-blend **NIC_NEMETH** (flashy technician) toward **CHRIS_JERICHO** (veteran showman); Daz Genesis +
suit assets is strong for the sharp-dressed gambler look. Tripo3D — access pending.
**Placeholder (NOT canon): NIC_NEMETH** — flashy technician showman; the gambler-showmanship read matches.

## 7. DICE

**Book description:** `BannonExtendedRoster.cpp`: *"Dice — Gambler High Flyer — The High Rollers."* Same High Rollers
pair as Chip (Book 5 line 1751). 481 #135 えぼすさん (Ebosu-san) → r1 "Dice — PAIRED with #304", tier UNDECODABLE,
no decoded GLB. **Male, gambler gimmick, high-flyer. No real-person basis.**
**MAKE route:** Matched set with Chip — donor-blend **RICOCHET** (high-flyer build) toward **FINN_BALOR** (showman),
dice-motif attire, sharper/faster frame than Chip's. Daz Genesis alternate. Tripo3D — access pending.
**Placeholder (NOT canon): RICOCHET** — flashy high-flyer; the fast gambler-showman read matches.

## 8. FINANCE_DEMON (The Finance Demon)

**Book description** (`canon/00_cast_and_world.md`): *"The Finance Demon — JPCW Veteran. 'Mercenary Executive.' OTR
Persona: 'The Amateur Historian' — obsessive researcher of failed currencies/forgotten empires; ironic contrast since
he doesn't respect money, only power structures."* Moves are all finance terms: The Performance Review, The Quarterly
Report, The Liquidation, The Asset Freeze. 481 #340 Fugō Fugō Yumero → r1 "The Finance Demon" (the KoC2 name means
"millionaire/tycoon"), tier UNDECODABLE — **but `fugo-2-yumeji.glb` IS decoded in creator-koc2-renders/glb/**
(low-poly possible source). Alternate proposed matches in the docs: #17 Masahiro Chono (veteran heel faction leader,
188 cm / 108 kg, black-clad corporate-takeover reign) and #248 Boss Dokken ("Boss" in his name). **No real-person basis.**
**MAKE route:** Donor-blend **EDWIN_KENNEDY** (corporate power body) toward **RIC_FLAIR** (veteran, limousine-riding
executive presence); black suit + money/demon accents. Daz Genesis + suit assets is the strongest alternate here.
Tripo3D — access pending. Low-poly option: verify `fugo-2-yumeji.glb` with the pipeline.
**Placeholder (NOT canon): EDWIN_KENNEDY** — the corporate power figure; veteran heel-executive presence is the
closest read in the 93.

## 9. GENERAL_VANCE

**Book description** (`canon/05a_book5_level99_part1.md`): *"General Vance — Military advisor to Slump, described as
'Atlas's estranged uncle.' Reports on island unrest; voice of restraint Slump ignores."*
(`canon/06_book6_kayfabe_is_real.md`): *"General Vance — Military/conspiracy leader, Mainland (Hell). Wants to
'Reboot' (destroy) the Island. Deploys AI-trained 'New Breed' replacement wrestlers… Calm, calculating."*
`BannonExtendedRoster.cpp`: *"General Vance — Military Commander — Mainland."* Commands robotic enforcers Unit TIGER
and Unit URSUS (shut down by EMP). **No 481 match. No real-person basis.**
**MAKE route:** Donor-blend **ATLAS_VANCE** — his nephew, same bloodline, so the family resemblance is the point:
morph Atlas older + heavier, military-commander bearing, general's uniform (Daz Genesis military-uniform assets are
the cleanest way to get the uniform right). Tripo3D — access pending.
**Placeholder (NOT canon): ATLAS_VANCE** — his estranged nephew; same family, same bearing. The closest a placeholder
can get — it is literally his blood relative's face and frame.

## 10. GHOST_OF_LAHORE (The Ghost of Lahore)

**Book description** (`canon/00_cast_and_world.md`): *"The Ghost of Lahore — LP 7/Exp 1. Pakistani/JPCW asset. Shadow
Assassin used by Combs for backstage sabotage/sneak attacks. Style: Shadow Striker/Stealth. Finisher: The Silent
Submission (Sleeper Hold)."* Book 4 walk-on as a lobotomized zombie. 481 #216 Hashif Khan → r1 "The Ghost of Lahore"
(Khan is a Pakistani name), tier UNDECODABLE — **but `hashif-khan.glb` IS decoded in creator-koc2-renders/glb/**
(low-poly possible source). **No real-person basis.**
**MAKE route:** Donor-blend **KAGE** (shadow ninja, No Mercy rigged — the stealth-striker build) toward **SCIMITAR**
(blade-themed technician) with a new head/face (Pakistani features) and dark stealth gear with Lahore/Pakistani
accents. Daz Genesis alternate. Tripo3D — access pending. Low-poly option: verify `hashif-khan.glb` with the pipeline.
**Placeholder (NOT canon): KAGE** — the shadow striker; stealth/ninja read is the closest in the 93. Gap: Japanese
ninja look, not Pakistani — the MAKE fixes the identity.

## 11. GREAT_WHITE_NORTH (The Great White North)

**Book description** (`canon/00_cast_and_world.md`): *"The Great White North — LP 8/Exp 7. Canadian/JPCW asset. Cold
Mercenary, fights for the highest bidder; tests whether the Alliance will 'buy' help. Style: Powerhouse/Brawler.
Finisher: The Frostbite Driver (Delayed Brainbuster)."* Book 4 walk-on as Police Faction Jailer. 481 #296 Manabu
Nakanishi → r1 "The Great White North" (style fit, nationality mismatch — Nakanishi is Japanese), tier UNDECODABLE —
**but `manabu-nakanishi.glb` IS decoded in creator-koc2-renders/glb/** (low-poly possible source).
**No real-person basis.**
**MAKE route:** Donor-blend **TEST** + **KEVIN_NASH** (big powerhouse frames) with a new head/face (rugged Canadian,
cold-weather gear, ice/frost accents). Daz Genesis alternate. Tripo3D — access pending. Low-poly option: verify
`manabu-nakanishi.glb` with the pipeline (nationality mismatch stands — it would be a body, not an identity).
**Placeholder (NOT canon): TEST** — big powerhouse brawler frame; the cold-mercenary bruiser read matches.

## 12. HARDCORE_HARRY ("Hardcore" Harry)

**Book description:** `BannonExtendedRoster.cpp`: *"Hardcore Harry — Extreme Rules Veteran — Unaligned."* The bookmatch
docs describe him as *"the book's hardcore indie survivor"* (matched in proposal to BJW deathmatch wrestler Yoshihito
Sasaki). 481 #307 Yoshihito Sasaki → r1 "'Hardcore' Harry", tier UNDECODABLE — **but `yoshihito-sasaki.glb` IS
decoded in creator-koc2-renders/glb/** (low-poly possible source). **No real-person basis.**
**MAKE route:** Donor-blend **CACTUS_JACK** (the hardcore body/attire template — flannel, taped fists, brawler frame)
with a new head/face (weathered indie veteran) and bloodied/taped-up hardcore gear. Daz Genesis alternate.
Tripo3D — access pending. Low-poly option: verify `yoshihito-sasaki.glb` with the pipeline.
**Placeholder (NOT canon): CACTUS_JACK** — the definitive hardcore look; deathmatch-brawler read is the closest
possible match in the 93.

## 13. HEATH_BROKER ("The London Broker" Heath)

**Book description** (`canon/00_cast_and_world.md`): *"The London Broker" Heath — LP 8/Exp 4. British/JPCW asset;
Kennedy's financial agent, focused on asset damage/technical control. Style: Technical Submission. Finisher: The
Global Recession (Anaconda Vise).* Faction note: listed as both Corporate Structure and "Independent Variable (For
Hire)". 481 #39 Johnny Smith → r1 "'The London Broker' Heath", tier **LOW — VPW2 model IN REPO**. **No real-person basis.**
**MAKE route:** Donor-blend **CHRIS_JERICHO** (veteran technical heel, suit-era presence) toward **NIC_NEMETH**
(sharp technician); British look, suit/broker attire. Daz Genesis + suit assets is strong here. Tripo3D — access
pending. Low-poly option: the VPW2 Johnny Smith model is already in the repo — the upgrade path is real, just low-poly.
**Placeholder (NOT canon): CHRIS_JERICHO** — veteran technical submission heel with corporate polish; closest
broker-read in the 93.

## 14. HIKARU_ARASHI (Hikaru "The Storm" Arashi)

**Book description** (`canon/00_cast_and_world.md`): *"Hikaru 'The Storm' Arashi — Agile Disruptor; fiery, reckless
junior heavyweight; stresses Bannon's Virgo precision with pace. Style: High-Flying/Speed. Signatures: The Lightning
Flash (corner-to-corner Tope Suicida), The Kamikaze Cutter (springboard cutter). Finishers: The Typhoon Driver
(top-rope brainbuster), The Arashi Bomb (powerbomb counter into deep roll-up pin)."* 481 #24 Shinjiro Ohtani → r1
"Hikaru 'The Storm' Arashi", tier **LOW — VPW2 model IN REPO** (KoC2 also present, undecodable).
**No real-person basis.**
**MAKE route:** Donor-blend **AJ_STYLES** (junior-heavyweight high-flyer with Japanese history) toward **RICOCHET**
(speed/pace); storm/lightning-themed attire. Daz Genesis alternate. Tripo3D — access pending. Low-poly option: the
VPW2 Ohtani model is in the repo.
**Placeholder (NOT canon): AJ_STYLES** — fiery junior-heavyweight high-flyer; pace + Japanese-history read matches.

## 15. JOHN_FORD — ROUTE CHANGE: FIND, not MAKE

**Book description** (`canon/06_book6_kayfabe_is_real.md`): *"John Ford — The Marine/John Cena archetype. Introduced
as a disillusioned action-movie star ('The Marine 12: Semper Fi-nally') who has grown out his crew cut and grown a
beard/stubble; chafes against scripted Hollywood life and a replaced wrestling persona (Vance literally replaced him
with The Algorithm for not 'testing well with Gen Z'). Drives a black muscle car; rescues Cain and Judas from The
Algorithm's ambush with an Attitude Adjustment… to crowd chants of 'CENA! CENA! CENA!'"* Finisher: Attitude
Adjustment (AA). The roster docs list John Ford (John Cena) among the based-on-real-people identities taken.
**This character HAS a real-person basis: John Cena. The route is FIND, not MAKE.**
**FIND route:** **JOHN_CENA already has a model in the 93** (2K26 JOEMASHUPS mod, `john_cena` default). What Ford
needs is a **Ford variant on the Cena base**: grown-out crew cut + beard/stubble head (Book 6's exact look), Marine-era
gear / black-muscle-car action-star attire — i.e. a new attire + head on the existing Cena model, not a new build.
**Placeholder (NOT canon — but the closest thing to canon in this batch): JOHN_CENA** — it is the same man's model;
only the Ford-specific head/attire is missing.

## 16. KENJI_SAITO (Kenji "The Masterpiece" Saito)

**Book description** (`canon/05a_book5_level99_part1.md`): *"Kenji Saito — 'The Masterpiece'/'The Technical Critic,'
a clinical, precise technician originally aligned with Stan Combs. Submission specialist: cycles Ankle Lock → Heel
Hook → Dragon Screw Leg Whip. Loses to Iida but earns mutual respect (briefly goes Neutral). Revealed to be
desperately, submissively in love with Stan Combs ('Rule me. Use me.'). Installed as puppet 'Emperor Saito' of the
Dynasty after Combs's coup, then unravels into obsession and rage… 'I will build a kingdom of broken toys'."* Book 5
has a real arc (not filler). 481 #16 Kazuo Yamazaki → r1 "Kenji 'The Masterpiece' Saito", tier **LOW — VPW2 model IN
REPO** (KoC2 also present, undecodable). **Not Kenji Kaneshiro** (different character — #15 Kendo Ka Shin match, Book 7
ronin; do not confuse them). **No real-person basis.**
**MAKE route:** Donor-blend **RONIN** (Japanese technician, No Mercy rigged) toward **SCIMITAR** (technician); clinical
precise look, "Emperor Saito" regal attire variant as a second attire (the puppet-Emperor arc earns it). Daz Genesis
alternate. Tripo3D — access pending. Low-poly option: the VPW2 Yamazaki model is in the repo.
**Placeholder (NOT canon): RONIN** — Japanese technician; the clinical submission-specialist read matches.

## 17. LADY_RHIANNON

**Book description** (`canon/00_cast_and_world.md`): *"Lady Rhiannon — LP 2/Exp 6. Global Diplomat who challenges the
corporate system with charismatic diplomacy. OTR Persona: 'The Political Activist' — campaigns for unionization and
industry fairness. Style: Regal Showwoman/Clean Technique. Finisher: The Peace Accord (Figure-Four Leglock).
Independent (Ally), British."* Role conflict noted in the docs: Book 3 has her as referee/medical support.
**Female. No 481 match. No real-person basis.**
**MAKE route:** Donor-blend **TORRIE_WILSON** (regal veteran showwoman) toward **KENDAL_GREY** (clean technician);
regal British look, activist/diplomat attire (regal gown-inspired ring gear). Daz Genesis female is a strong alternate
(regal gowns are standard Daz content). Tripo3D — access pending.
**Placeholder (NOT canon): TORRIE_WILSON** — glamorous veteran showwoman; the regal-clean-technique read is the
closest in the 93.

## 18. LION_OF_PUNJAB (The Lion of Punjab)

**Book description** (`canon/00_cast_and_world.md`): *"The Lion of Punjab — LP 6/Exp 5. Trusted Loyalist whose loyalty
counters Cassian Thorne's temptation. OTR Persona: 'The Community Chef' — runs a small restaurant, believes communal
food/loyalty are the highest service. Style: Power Brawler/Traditional Impact. Finisher: The Unity Bomb (Running
Powerbomb). Independent (Ally), Punjabi."* 481 #274 Lion → r1 "The Lion of Punjab", tier UNDECODABLE, **no decoded
GLB** in the renders lane. (Alternate proposed match in the docs: #136 Oishinbo Kamen, the gourmet mask, for the
Community Chef side.) **No real-person basis.**
**MAKE route:** Donor-blend **TITUS_ONEIL** (big warm powerhouse, community-guy presence) toward **BIG_E** (power
brawler); Punjabi look (turban/beard options, lion motifs), chef-inspired alternate attire for the Community Chef
persona. Daz Genesis alternate. Tripo3D — access pending. KoC2 decoder is the only other path — long-term.
**Placeholder (NOT canon): TITUS_ONEIL** — big power brawler with a warm community presence; the loyalist-chef read
matches better than any other big man in the 93.

---

## Batch totals

- **18 characters:** 1 FIND (John Ford — Cena model exists, needs a Ford variant), 1 FIND-first (Akon Warrior —
  2K22 Jamal in-hand per mapping_481, unverified on disk by me), 16 MAKE.
- **Low-poly sources already in hand:** VPW2 in repo for Saito (Yamazaki), Arashi (Ohtani), Heath (Johnny Smith);
  decoded KoC2 GLBs in creator-koc2-renders for Ghost of Lahore (Hashif Khan), Great White North (Nakanishi),
  Hardcore Harry (Y. Sasaki), Finance Demon (Fugo), Akon Warrior (Jamal). All need pipeline verification before
  they count as models — none is 2K quality.
- **No decoded source at all:** Astrid, Auditors ×2, Celtic Fury, Chip, Dice, General Vance, Lady Rhiannon,
  Lion of Punjab — pure MAKE (or the KoC2 decoder, long-term).
- **Best Daz Genesis cases (Mars has access):** the Auditors, Finance Demon, Heath Broker (suits); General Vance
  (military uniform); Lady Rhiannon (regal gown); Chip/Dice (sharp gambler dress).
- **Best donor-blend cases (PR #268 technique):** General Vance ← ATLAS_VANCE (same bloodline); John Ford ← JOHN_CENA
  (same man); Kenji Saito ← RONIN; Hardcore Harry ← CACTUS_JACK; Akon Warrior ← BIG_E.
- **Tripo3D:** flagged as pending for Mars on every MAKE route — access NOT assumed anywhere in this batch.
- **Nothing bought, nothing invented.** Every placeholder is a real model from the 93 in `count_webupgrade.json`,
  labeled NOT canon.
