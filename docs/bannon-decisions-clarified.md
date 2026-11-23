# Bannon — owner clarifications researched, 2026-11-22

- Owner clarifications (chat, 2026-11-22): Q5 weekly show names should be in the books;
  Q4 six-sided mod — get as close as possible without buying it, owner may buy it;
  can a six-sided ring be found in any different game, and is ChucketCharls64 the
  first person to make a six-sided mod for WWE games; Q2/Q3 ring types — clarify
  which brands have six- or eight-sided rings. Other clarifications from the same
  message are recorded in §4 so they are not lost, but the research task was Q5, Q4, Q2/Q3.
- Method: searched every accessible copy of the books/canon material in
  `~/workspace` (`bannon-ottr-promotions-arenas.md`, `bannon-2k26-show-universe-island.md`,
  `bannon-branded-rings-rebrand.md`, `bannon-matchtypes-bannon-inventory.md`,
  `bannon-decisions-answered-from-code.md`, `bannon-rings-6-8/INVENTORY.md`,
  `REAL_SOURCES.md`, `ADAPTED.md`), plus public web search 2026-11-22 for the
  six-sided-mod history. **No Off The Top Rope `.txt` book file is on disk in
  this workspace and the Bannon repo is private** — a direct fetch of
  `raw.githubusercontent.com/mhvnsnt/Bannon/muse/web-upgrade/canon/05a_book5_level99_part1.md`
  returns **404 unauthenticated**, and the GitHub API contents call for `canon/`
  returns 404 the same way. So the book `.txt` files themselves could **not**
  be grepped in this lane. That is a search limitation, not proof a name is
  absent from the books. The exact step that can still settle Q5 is in §1.4:
  grep the `.txt` files from a repo checkout / Drive copy that has them.
- Nothing in this file invents a show name, a canon fact, or a mod author.

---

## 1. Q5 — Weekly show names: what the books (as accessible here) actually say

### 1.1 The 7 weekly shows that ARE in the material — verbatim, Book 5

These are the only weekly show names found in any accessible source. They are
verbatim from Book 5 (per `bannon-2k26-show-universe-island.md` §4.1 and
`bannon-branded-rings-rebrand.md` §2.2 — "no renames"). Note the two Mondays
and two Wednesdays are canon (Act I vs post-Crash lineup), not a mistake.

| Weekly show | Day | Brand | Tagline (book) |
|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | "They fight for honor. We fight for equity." |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | "Blood for the Martyr." |
| FRIDAY NIGHT JPCW | Friday | JPCW | "We are the bone-breakers. We are the architects of pain." |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | "I am the meta. I am the frame rate." |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC (Bannon Underground Championship) | "You can't delete the root directory." |
| MONDAY NIGHT IRON | Monday | IRONDOJO | "We don't fight for ratings. We fight for rations." |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | "Tonight we don't wrestle. We perform." |

Source files (workspace copies): `bannon-2k26-show-universe-island.md` §4.1
(table, with logo/apron/tron registry slots 20011–20027), `bannon-branded-rings-rebrand.md`
§2.2. Both cite Book 5 as the source. **BANNON the promotion (The Core) is
not BUC** — BUC has the Sunday show; The Core has no weekly show in this table.

### 1.2 The 10 brands with NO weekly show name in any accessible source

After searching all accessible canon material, these 10 brands have **no
weekly show name** — only supercards / tournaments / events (listed in the
right column so the owner can see what the books *do* name for each brand,
and reuse one as a show name if he wants to).

| Brand | Named supercard / event in the books (NOT a weekly show) | Weekly show name |
|---|---|---|
| AWE | Tower of Babel Tournament (Bk 2); Life in Limbo / AWE title Triple Threat (Bk 1) | **None found** |
| BANNON (The Core) | Inaugural main event "Architect vs. Nihilist" (Bk 3 finale) | **None found** |
| LUCHA (Lucha Eternal / El Jefe's Temple) | Temple tag match, Bk 6 (Shinobi + Stick-Up vs Vato and Razor) | **None found** |
| RISING (Rising Sun Circuit) | No named event in the books | **None found** |
| MAPLE (Maple Chain) | No book venue/event (Canadian JPCW assets only) | **None found** |
| SANDLOT | No book venue/event | **None found** |
| OCTAGON (Octagon League) | Jager's teenage MMA cage fights (Bk 5 flashback) — no named event | **None found** |
| LEGACY (Legacy Territories) | Territory Era supercards (Bk 5) — no single named event | **None found** |
| NETFED | No book venue/event | **None found** |
| PROVING (The Proving Ground) | No book venue/event | **None found** |

Sources: `bannon-ottr-promotions-arenas.md` §6 build list (rows 1–18, "Weekly
show name: gap" where applicable), `bannon-2k26-show-universe-island.md` §4.2
("No weekly show names exist in the repo for AWE/JPCW/NWC/etc. beyond the 7
in §4.1 — the books name supercards/tournaments, not weekly TV").

### 1.3 Verdict on the owner's claim

The owner said the 10 names "all should be in the books… in the book files
of Off The Top Rope and all the TXT files". **That cannot be confirmed or
refuted from this lane**, because the `.txt` book files are not reachable here
(see the method note at the top: private repo, 404 unauthenticated, no
`.txt` on disk). What *can* be said:

- Every accessible secondary source — the `canon/*.md` summaries and every
  workspace lane that read them — reports the same thing: the books name
  supercards/tournaments, not weekly TV, for these 10 brands.
- It is possible a weekly show name sits in a `.txt` passage that the canon
  summaries did not quote (the summaries are summaries, not full text).
  The 7 known shows all come from Book 5; Books 1–4 and 6 were summarised
  for events, not for a weekly-show list, so a name could have been missed
  there — but no lane found one, and none is quoted anywhere accessible.

### 1.4 Exact step that settles it (no owner action needed)

From a machine with a Bannon checkout (or the Drive folders holding the
`.txt` books), run, over the book files
(`Off The Top Rope_ Life In Limbo Book 1.txt`, Book 2, Book 3, Book 4 +
`pt 2.txt`, `Book 5_ Level 99.txt` + `(1)` variant + `Pt. 2.txt`,
`Book 6_ Kayfabe Is Real … .txt` Pt 1 + Pt 2, and the 259-line Book 7 file):

```
grep -in -E "monday night|tuesday night|wednesday night|thursday night|friday night|saturday night|sunday night|weekly show|every (monday|tuesday|wednesday|thursday|friday|saturday|sunday)" <book>.txt
```

plus a grep for each brand name near "night" / "show". If that returns
nothing for the 10 brands, the names genuinely are not in the books and the
owner names them (owner-only, as `bannon-decisions-answered-from-code.md`
Q5 already concluded). If it returns names, add them to §1.1 with the
`.txt` file + line as the source — do not take them from a summary.

---

## 2. Q4 — Six-sided ring from a different game, and is ChucketCharls64 first?

### 2.1 Short answer

- **Yes — a six-sided ring can be got from different games, and two are
  already in hand:** TNA iMPACT! (PS2, 2008) and Def Jam Vendetta (recomp,
  Face Club Six Sides). Neither costs anything and neither is ChucketCharls64's mod.
- **No — ChucketCharls64 is not the first person to make a six-sided mod for
  WWE games.** Six-sided-ring mods for WWE games were already circulating in
  the same October 2026 wave for older titles (SmackDown vs Raw 2008 and
  Here Comes The Pain), by other creators, and six-sided rings shipped in
  other games years earlier. What ChucketCharls64 *appears* to be first at,
  on the evidence found, is a **fully functional six-sided ring modded into
  WWE 2K26 specifically** — no six-sided mod was found for 2K19/2K22/2K23/
  2K24/2K25, and no earlier 2K26 one. That "first for 2K26" claim is
  *unproven*, not proven: it rests on an absence of search results, and the
  mod scene lives largely on Discord/Patreon, which search does not index.

### 2.2 Six-sided rings in other games — the history

| Game / promotion | Six-sided ring | Status / source |
|---|---|---|
| **Toryumon 2000 Project (Japan, 2001)** | First known regular use of a hexagonal ring in pro wrestling (Wikipedia "Wrestling ring", citing the first show in 2001). Japanese lucha-libre promotion. | Real-world origin. No game. |
| **AAA (Lucha Libre AAA, Mexico, early 2000s)** | Hexagonal ring ("Hexágono"), designed by Antonio Peña for high-flying trios — more angles for springboards/dives. Used in AAA's early history and for Triplemanía; later moved back to four-sided for most shows. LuchaWiki: AAA is "believed to be the first promotion to use a six sided ring". | Real-world. The design TNA borrowed. |
| **TNA Wrestling (2004–2010, 2014–2018)** | Six-sided ring from the *Impact!* premiere, June 2004 (borrowed from AAA), retired Jan 2010, brief return Destination X 2011, fan-voted return June 2014, dropped again Jan 2018. Jeff Jarrett's idea: visual differentiation from WWE; Eric Young (Mar 2026 interview) confirms the AAA borrowing. | Real-world. The ring TNA is known for. |
| **TNA iMPACT! (PS2, Midway LA, 2008)** | **Shipped six-sided ring in the game.** 7 venue WADs, each with one big PHM (whole arena incl. six-sided ring) + one small PHM (turnbuckle). Ropes are procedural physics capsules, not meshes (`EO_ROPES.WAD` is 0 bytes). | **In hand.** Archive `tna-impact-ps2.rar` (3,516,743,481 B, SHA-256 `edc27224…`), ISO extracted (981 files), 160 TIM textures decoded to PNG. Geometry locked in PHM files — vertex attributes decoded in the predecoded lane (parser `bannon-rings-6-8/tools/phm_decode.py`, ~208k verts, normals verified unit-length); **topology (index array) still not decoded, so no GLB yet**. Next step: check the `0x8000` mesh headers and the ELF uploader (`0x205800`/`0x20d5c0`). |
| **Def Jam Vendetta (PS2/GameCube, 2003, AKI engine)** | Original game: The Face Club is four-sided. **The six-sided version is new:** the Def Jam Vendetta recomp (jcsix694, GPL-3.0, v0.7.3, 2026-11-19) adds **"THE FACE CLUB SIX SIDES"** as a new arena on Choose Stage — "The Face Club with a six-sided ring, its ropes and corners following the six sides", unlocked from the start, with a mod kit + Blender plugin. | **In hand.** `faceclub_arena.glb` (7,719 tris, real geometry from `model.arena` DJARENA1) + `faceclub_ring.glb` (864 tris, built from `arena.json` — in Def Jam the ring is procedural code, not a stored mesh). Bigger than TNA: side 4.041 m vs 2.743 m, corner-to-corner 8.083 m vs 5.486 m. Textures `@22BE.png` (512², SOUTH hex mat logo) / `@23F7.png` (768², floor/shadow tile) identified, not yet GS-slot-mapped. |
| **WWE SmackDown! Here Comes The Pain (PS2, 2003)** | **Six-sided ring mod, Oct 2026.** Footage posted 2026-10-15 (Facebook/Instagram, Tunez Tew / Tunez Two): "WWE Smackdown HCTP 6 Sided Ring Mod !?!?" — The Rock vs Brock Lesnar in a hexagonal RAW-branded ring. Creator not named in the posts. | Mod, 2026. No download link verified in the posts found. |
| **WWE SmackDown vs Raw 2008 (PS2, 2007)** | **Six-sided ring mod, Oct 2026.** Footage posted 2026-10-28 / 2026-11-01 (MANNY PYO, @ISTHATSUPREME / Supreme Henry): "6 SIDED RING & DIFFERENT CAMERA ANGLES MOD IN SVR 08", "TNA SIX SIDED RING IN GAME" — Cena vs Orton in a TNA/IMPACT-branded hex ring, plus mid-match camera-angle switching. | Mod, 2026. No download link verified in the posts found. |
| **WWE 2K19 / 2K22 / 2K23 / 2K24 / 2K25** | **No six-sided ring mod found** in web search 2026-11-22. 2KLive Genesis (2K19 modding suite) has an arena editor in beta, but no hex-ring mod surfaced. | Not found — absence of evidence, not proof of absence. |
| **WWE 2K26** | **ChucketCharls64 + team six-sided mod, Oct 2026** — see §2.3. | Paywalled, no public download. |

Sources: Wikipedia "Wrestling ring" (https://en.wikipedia.org/wiki/Wrestling_ring)
and "Total Nonstop Action Wrestling" (https://en.wikipedia.org/wiki/Total_Nonstop_Action_Wrestling);
LuchaWiki AAA (http://www.luchawiki.org/index.php?title=AAA);
TheSportster AAA piece; WhatCulture "8 Innovations TNA/Impact Brought To
American Wrestling"; VAVEL "Wrestling History: The Debut of Impact Wrestling";
Def Jam Vendetta Recompiled page (https://quiverlauncher.com/apps/def-jam-vendetta-def-jam-vendetta-recompiled);
`bannon-rings-6-8/INVENTORY.md`, `REAL_SOURCES.md`, `ADAPTED.md`,
`TNA_EXTRACTION.md`, `bannon-predecoded-decode.md`.

### 2.3 ChucketCharls64's 2K26 mod — what is known, what is not

- **What it is:** a fully functional six-sided ring modded into WWE 2K26.
  Two skins shown: **AAA** (yellow mat, BARDAHL branding, turquoise ropes)
  and **IMPACT** (blue ropes, IMPACT apron). Footage: IMPACT version shared
  on X by Titavius, 2026-10-14; AAA version shared 2026-10-14/15; Nov 4
  2026 post credits **"@ChucketCharls64 and team"**. Reaction posts call it
  "fully functional", "absolute game changer", and compare it to the old
  TNA Impact! game. Later footage (Oct 26–27, 2026, "YCW Underground
  episode 104") shows full matches being played in it, with dives outside
  and pins — i.e. it works in a real match, not just as a visual.
- **Distribution:** early access on Discord (`#early-access-mods`) for
  Patreon members. Patreon: https://www.patreon.com/ChucketCharls — $5/mo
  starting, 1,517 members, 53 exclusive posts (verified 2026-11-22). No
  per-mod price; the six-sided ring has no public Patreon post of its own
  and **no public download was found anywhere** (prowrestlingmods.io — 0
  results for six-sided/hexagon across all 446 2K26 uploads; Patreon; X;
  Operation Sports; Facebook/Instagram reels Oct 14–Nov 4).
- **Is he first?** For **WWE 2K26**, no earlier six-sided mod was found, and
  the Oct 14–15 footage is the earliest dated 2K26 hex-ring footage found.
  For **WWE games in general, no**: the HCTP mod footage is dated the same
  day (Oct 15, 2026) and the SVR 08 mod followed within two weeks, by
  different creators — and six-sided rings shipped in TNA iMPACT! (2008)
  and were added to the Def Jam recomp (2026) independently. The honest
  statement is: **ChucketCharls64 + team appear to be first to a working
  six-sided ring in WWE 2K26; they are not the first to put a six-sided
  ring in a WWE game, and not the first to put one in a wrestling game.**
  A "first ever" claim cannot be proven from public search alone — Discord
  and Patreon posts are not indexed, and a private earlier build could exist.
- **Owner's position (already decided, do not re-ask):** get as close as
  possible without buying it; owner may end up buying it. Do not bypass
  the $5/mo. The close-as-possible equivalents in hand are the TNA ring
  (PHM topology decode is the remaining step) and the Def Jam Face Club
  ring (real geometry, in hand), plus the labelled hand-built replicas
  (AAA/IMPACT/Bannon stand-ins, 864 tris each) as placeholders until one
  of the real ones lands. If the owner buys the Patreon, the mod file
  itself is the real 2K26 asset — $5/mo, join at
  https://www.patreon.com/ChucketCharls, Discord early access.

### 2.4 Other games that have a six-sided ring (answer to "do any other games have that")

Yes: **TNA iMPACT! (PS2)** — shipped with one. **Def Jam Vendetta recomp**
— added one (Face Club Six Sides). Real-world: **AAA** and **TNA** (and
Toryumon 2000 Project first, 2001). Modded into a WWE game before 2K26:
**HCTP and SVR 08** (Oct 2026). No six-sided ring was found in Wrestling
Empire / MDickie games, Fire Pro Wrestling, Virtual Pro Wrestling 2 /
No Mercy, Tekken, Soulcalibur, or the unreleased games studied (Casual Pro
Wrestling and Neckbreaker offer a 4- or 6-sided ring *choice* in their
creation suites — that is a shape picker, not a shipped hex ring asset;
Ultra Violence / Ultra Pro Wrestling have no shipped hex ring).

---

## 3. Q2/Q3 — Ring types: the clean table (no new owner question)

The confusion in Q2 was the wording: the question mixed (a) what the
artifact *built*, (b) what was *proposed*, and (c) what the owner
*confirmed*. They are three different things. Here they are separated.

### 3.1 Status labels

- **OWNER-CONFIRMED** — the owner said so, 2026-11-22.
- **BOOK-GROUNDED** — stated in an OTTR book / canon summary.
- **REPO-GROUNDED** — stated in a repo file, not in the books.
- **PROPOSED** — a proposal in the files, not confirmed by the owner.
- **ARTIFACT-BUILT** — what the `bannon-17-canon-brands-arenas` artifact
  actually shows (its builder's choices, not all of them proposed).

### 3.2 Six-sided rings — who has one

| Brand | Six-sided? | Status | Grounding |
|---|---|---|---|
| **LUCHA — Lucha Eternal** | **Yes** | **OWNER-CONFIRMED** | Owner, 2026-11-22: LUCHA can use a six-sided ring even though the books never said so. Real-world parallel: AAA uses one. |
| **BANNON — The Core** | **Yes** | **PROPOSED (repo-grounded)** | The in-hand six-sided arena JSON is already `promotionKey: BANNON` (`unreal/Content/Data/Arenas/modhunt_six_sided_ring.json`, "SIX-SIDED RING - TNA-STYLE HEXAGON", `#ff7a1a`). No book fact claimed. |
| **SHINOBI — Shinobi 99** | **Yes** | **PROPOSED (owner-choice, weakest)** | Face Club → SHINOBI mapping already proposed (neon club arena; SHINOBI parallel "FMW/Michinoku — neon deathmatch"; Level 99 / Neon Olympus is the futuristic, anything-goes promotion). Droppable: LUCHA + BANNON alone = 2, still inside the owner's "two or three". |
| RISING — Rising Sun Circuit | No | — | Four-sided 20 ft. No book, repo, or real-world grounding for a hex ring. |
| All other 13 brands | No | — | Four-sided (see §3.4). |

**Count:** LUCHA (confirmed) + BANNON (proposed) + SHINOBI (proposed) = **3**,
inside the owner's "two or three can use a six-sided ring". **Do not assign
a fourth.** The owner already chose the range; the only open pick inside it
is whether SHINOBI is the third or the count stops at 2 — and the
code-grounded answer (`bannon-decisions-answered-from-code.md` Q3) is
SHINOBI as the third.

### 3.3 Eight-sided rings and the octagon cage — who has one

| Brand | Eight-sided ring (ropes)? | Octagon cage (mesh panels)? | Status |
|---|---|---|---|
| **OCTAGON — Octagon League** | **Yes** | **Yes** | Ring: **PROPOSED** — OCTAGON is the only promotion whose identity *is* the eight-sided shape; the roped ring is the wrestling version of the same footprint (FightBro template: 7.1/8.8/10.5 m corner-to-corner, ropes + posts, not cage panels). Cage: **BOOK-GROUNDED** — Jager's teenage MMA cage fights (`canon/05a:12`); `octagon.json`, 914.4 cm / 30 ft across (UFC size). The cage is the house form; the ring is an additional variant, not a replacement. |
| IRONDOJO — Iron Dojo | No | No | Four-sided 18 ft. No grounding for an eight-sided ring. |
| SANDLOT | No (alternate candidate only) | No | Four-sided 16 ft. A DIY backyard eight-sided ring was floated as an owner-choice alternate — not assigned, do not assign unless the owner says so. |
| All other brands | No | No | — |

**The cage and the ring are two different fight spaces** — cage = mesh
panels, 6 ft fence, no ropes, no turnbuckles (UFC form, book form); ring =
ropes and posts on an eight-sided footprint (FightBro form). A promotion
can have one, the other, or both; OCTAGON has both.

### 3.4 What the artifact actually built (and where it differs)

The `bannon-17-canon-brands-arenas` artifact shows: **12× four-sided,
3× six-sided, 1× eight-sided, 1× cage = 17 brands.** Its assignments were:

| Artifact assignment | Correct assignment (§3.2–3.3) | Discrepancy |
|---|---|---|
| LUCHA six-sided | LUCHA six-sided | None — owner-confirmed. |
| **RISING six-sided** | RISING four-sided 20 ft | **Wrong.** RISING was the builder's choice ("extra angles for high-flying"); it was never proposed and has no grounding. |
| SHINOBI six-sided | SHINOBI six-sided | None — matches the proposal. |
| **IRONDOJO eight-sided** | IRONDOJO four-sided 18 ft | **Wrong.** IRONDOJO was the builder's choice; it was never proposed and has no grounding. |
| OCTAGON cage only | OCTAGON cage **plus** eight-sided roped ring | **Missing variant.** The artifact gave OCTAGON only the UFC-style chain-link cage; it did not give it the proposed eight-sided roped ring variant. |
| BANNON four-sided | BANNON four-sided **plus** six-sided (proposed) | **Missing variant.** BANNON's everyday ring stays four-sided 20 ft; the six-sided ring is its special-event / flagship variant (repo-grounded). |

Two further artifact problems, already flagged: (1) zero "proposed" labels
remain on the page — its footer states "owner-confirmed canon" for the
whole lineup, which **overstates it** (only LUCHA is owner-confirmed;
BANNON/OCTAGON are repo/book-grounded, SHINOBI is proposed); (2) the
correction from `bannon-decisions-answered-from-code.md` Q2 stands:
**correct RISING back to four-sided and IRONDOJO back to four-sided, and
give the eight-sided ring to OCTAGON.** No new owner question — the
correction follows from the files.

### 3.5 Everyone else — four-sided (with the two rope-type exceptions)

AWE, JPCW, NWC, BUC, RISING, MAPLE, IRONDOJO, SANDLOT, LEGACY, NETFED,
PROVING, STICKUP, HOLLYWOOD — four-sided (20 ft except NWC/IRONDOJO/
LEGACY/NETFED/STICKUP 18 ft, SANDLOT 16 ft). Plus, outside the 17:
**The Pit** — four-sided 18 ft, **steel cable ropes** (book-grounded,
`canon/05a:83`, "Triple X Pedigree onto the steel cable ropes");
**VOID DOJO** — no ropes, no posts (theme, not a promotion); **War Games**
— two rings, one cage (Book 4 event structure, not a house ring).

**Totals (corrected):** 17 brands = 13 four-sided standard + LUCHA
six-sided (confirmed) + BANNON six-sided (proposed) + SHINOBI six-sided
(proposed) + OCTAGON octagon cage (book) + eight-sided ring variant
(proposed). The Pit sits outside the 17 as a canon-only steel-cable
four-sided ring.

---

## 4. The owner's other clarifications from the same message (recorded, not re-researched here)

These were in the same chat message; they are recorded so the parent can
fold them in, with the file-grounded status of each. No new question is
asked on any of them here.

- **Q13 — needs explaining further.** Q13 is a bundle of six mappings, not
  one question: Face Club → SHINOBI or keep; WM AWE vs HOLLYWOOD split;
  Chamber → OCTAGON or BUC; JCW → NETFED; GM Construct → PROVING;
  Nuketown → SANDLOT. All six are already answered from the files' own
  parallel mappings in `bannon-decisions-answered-from-code.md` Q13:
  Face Club → SHINOBI (neon club → neon deathmatch); WM split — historic
  WrestleManias → AWE, WM42 → HOLLYWOOD; Chamber → OCTAGON ("NO ESCAPE",
  a cage promotion); JCW → NETFED (internet indies → "GONE VIRAL");
  GM Construct → PROVING (weakest, construction/template → developmental
  gym); Nuketown → SANDLOT (small DIY arena → "BACKYARD WARFARE").
  The parent should explain Q13 as six one-line mappings, not as one
  confusing question.
- **Q10 — the abandoned game's name.** Not understood by the owner either.
  The Bannon Arcade is **not** abandoned (live at 132.145.194.139,
  EmulatorJS 4.2.3, 30 games, merged 2026-11-19 — owner correction
  2026-11-22). No file names a different abandoned game; candidates only
  are The Wrestling Code and Ultra Pro Wrestling. Still owner-only.
- **Q9 — Wizard Gang / AshLane / Brutal Fist.** Owner: "we're working on
  the Bannon game, we're not working on those games right now… they don't
  need the Bannon arenas until we go work on those games… they're different
  types of games, this is a wrestling game and those aren't exactly
  wrestling games." Agreed — and the files already say the same:
  Wizard Gang is **not** OTTR (only in `vainabel-CANON.md`), AshLane /
  Brutal Fist are sister canons, not OTTR promotions. **No Bannon arenas
  for them now; revisit only when those games are worked on.** This matches
  the code-grounded answer (Q9: no, stay out).
- **Level 99 Arena (Q8).** Owner: "it's its own arena and it's a place in
  the island like the island mode and it's something in the shinobi island
  preset it's all of that." Agreed — all three at once: **its own arena
  JSON** (distinct book venue: floating magnetic platform, AR cloud city,
  miles above the Pit, Bk 5), **a place in Island mode**, and **inside the
  SHINOBI Island preset** (SHINOBI / Neon Olympus is the mapped preset, not
  the floating arena itself). The code-grounded answer (Q8: own arena)
  stands, with the Island-mode + preset placement added.
- **Q7 — build order for missing arenas.** Owner does not understand the
  question. Plain version: of the arenas the books describe but that have
  no arena file yet (Dynasty Labyrinth, Masterpiece, Iron Directorate /
  Citadel, Gallery, Noise, Temple, Administration, Straight Shooters /
  Sanctuary / Rebels, Heaven / Mainland), which one gets built first?
  Code-grounded answer, already in the files: **Dynasty Labyrinth first**
  (most specified venue: Island / seven-layer Labyrinth / Tower roof,
  50-person War Games, two rings + one cage, Bk 4), then Gallery / Noise /
  Citadel. No owner pick needed.
- **Book 7 (Q6).** Owner: "if you don't have it I don't know if there is
  one." Honest status: a 259-line Book 7 file **was read in full** by the
  re-sweep lane on 2026-11-20 (`docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md`),
  cited for Curtis Bowe's "feral butcher gimmick" and Nikolai Petrenko —
  so a Book 7 file exists somewhere in the material that lane read — but
  its filename/title could not be recovered by search in that lane, and it
  has no `canon/*.md` summary. The next step is a repo-wide / Drive-wide
  search for the 259-line file and the Bowe/Petrenko strings, then writing
  the canon summary. It is a search task, not an owner question — but the
  owner is right to be unsure: **no title is known, and it is not proven
  the file is in the Bannon repo itself** (it may be in the Drive folders).
- **All other unanswered questions "need to be explained better."**
  The 6 genuinely owner-only questions left after the code audit are
  (`bannon-decisions-answered-from-code.md`): Q5 weekly show names (see
  §1 — still owner-only unless the §1.4 grep finds them), Q10 the
  abandoned game's name, Q14 the 6 canon companies' names/palettes, Q20
  Showcase subject, Q21 repo public vs self-hosted runner, Q27-half HIAC
  brand assignment. Each of those should be put to the owner as one
  plain sentence with the context in §4 / the audit file — not as a
  bundled or jargon-worded list item.

---

## Sources

- `bannon-ottr-promotions-arenas.md` (2026-11-22) — books, promotions, build list, gaps.
- `bannon-2k26-show-universe-island.md` §4.1–§4.2 (2026-11-22) — 7 weekly shows, brand/show mapping.
- `bannon-branded-rings-rebrand.md` §2.2 (2026-11-22) — 7 weekly shows, verbatim names.
- `bannon-decisions-answered-from-code.md` (2026-11-22) — 21 of 27 answered from code; Q1–Q27 audit.
- `bannon-ring-types-assignments.md` (2026-11-22) — LUCHA confirmed, BANNON/SHINOBI/OCTAGON proposed.
- `bannon-rings-6-8/INVENTORY.md`, `REAL_SOURCES.md`, `ADAPTED.md`, `TNA_EXTRACTION.md` — six-sided sources, ChucketCharls64, TNA/Def Jam.
- `bannon-predecoded-decode.md` (2026-11-22) — TNA PHM vertex decode, topology still blocked.
- Web, 2026-11-22: Wikipedia "Wrestling ring", "Total Nonstop Action Wrestling", "Lucha Libre AAA World Wide"; LuchaWiki AAA; TheSportster AAA; WhatCulture TNA innovations; VAVEL Impact debut; Def Jam Vendetta Recompiled (quiverlauncher.com); Facebook/Instagram reels Oct 14–Nov 4 2026 (Titavius, MANNY PYO, @ISTHATSUPREME, Tunez Tew, letsgojasko, The One Tyson Storm).
