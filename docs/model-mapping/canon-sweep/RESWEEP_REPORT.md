# FULL BOOK RE-SWEEP — RESWEEP REPORT

**Date:** 2026-11-20 (streams completed 22:30–23:53 EST)
**Trigger:** Mars (2026-11-20 ~22:21): "a lot of those models should be able to be findable either in the actual commercial games, in wrestling games, in modding communities, and all over the place. And anyone else that we're missing from the books, that need characters or you know, the real life counterpart matched to them that we haven't gotten yet."
**Workdir:** `~/workspace/bannon-canon-resweep/` (stream files in `stream1/`, `stream2/`, `stream3/`; this report's evidence copies in `resweep/`)
**Method:** Three streams — (1) full-text re-read of ALL Off the Top Rope books against the prior hunt lists; (2) the 12 hard ones × commercial games; (3) Mars's own Mick Foley models. Read-only research; this report is the only repo write (branch + PR, no merges).

## HEADLINE

- **4 newly-found missing people** (Stream 1) — all model-less, all missed by the prior hunts. 3 need a custom build (no game has them); 1 is a 2K mod hunt (Road Warrior Hawk).
- **12 contradictions/corrections** to existing matches — the biggest: **Mangle → Terry Funk is WRONG** (Mangle is Jack Slade in a mask). Hunt C's Terry Funk target needs re-framing.
- **Hall Nighter HBK vs Scott Hall is RESOLVED by the text itself** — no longer needs Mars's ruling.
- **The 12 hard ones:** only 4 appear in any commercial game; **only 1 is a feasible pull today** (ASAP Rocky — Need for Speed Unbound). 8 have no commercial-games route at all.
- **Mars's own Foley models: NOT FOUND** anywhere searched. Google Drive — the most likely place — could not be searched (connector not connected).
- **1 new uncertain:** Finxsse → Eddie Guerrero + Brock Lesnar (style basis) — needs Mars's ruling whether style-basis counts.

---

## 1. NEWLY-FOUND MISSING LIST (Stream 1)

Every book read in full text (Books 1–7 canonical + all variants, 4,156 unique Book 5 (1) lines isolated by diff and read; all 111 "archetype" lines map to known characters). Model status verified against mapping_481.json, mapping_new_canon.json, MODEL_MAPPING.md, and roster.json.

| # | Book character | Real person | Book evidence | Likely model source |
|---|---|---|---|---|
| 1 | **The Repetition** | **Andy Warhol** (artist) | Book 4 (1) line 2524: "New Name: 'The Repetition' (Andy Warhol / Pop Art Drone)." Captain Unity transformed by Transmorphic Ink (also lines 2615, 2977; extended roster: "Pop Art Drone / Andy Warhol"). Wrestles — beat Agent Canuck. | Tripo3D / custom build only — no game has Warhol. |
| 2 | **The Thinker** | **Auguste Rodin** (artist) | Book 4 (1) line 2526: "New Name: 'The Thinker' (Rodin / Brutalist Statue)." Yorkshire Grit transformed (also lines 2623, 2977, 3568; extended roster: "Brutalist Statue / Rodin"). Wrestles — beat Lion of Punjab. Book 4 Pt 2: "Yorkshire Grit (The Thinker)" holding a sledgehammer. | Tripo3D / custom build only — no game has Rodin. |
| 3 | **Iron Tusk** | **Legion of Doom / Road Warrior** (wrestlers) | Extended roster: "Legion of Doom / Road Warrior Archetype." Book 4 (1) line 3369: "wearing spiked, black-and-silver shoulder pads (Legion of Doom style)". Major Book 4–5 character (the Key hidden in his gut; "Chief of the Underground" in Book 5 (1); tribal chief in the Discard Pile). | WWE 2K modding communities (PWM first). **Note:** Road Warrior Animal is already claimed by The Animal (HUNT_LIST #34); the unclaimed LOD member is **Road Warrior Hawk** — Hawk is the inferred distinct counterpart, **Mars's call**. No Hawk/LOD model exists in any program source (checked mapping_481, JOEMASHUPS pull, 2K26 assets). |
| 4 | **The Dad / Mr. Ford** | **John Cena Sr.** (John Cena's dad, wrestling promoter) | Book 6 Pt 2 line 960: "The Medallion is held by 'The Dad' (A character based on John Cena's dad / a goofy wrestling promoter type)." Phase 2 recorded him as role-only/off-screen, but the full text shows he APPEARS on-screen with dialogue in Book 6 Pt 2 Ch. 17 (tied to a dining chair, talks to Ford and Vane, mailed the medallion to JPCW). | Tripo3D / custom build only — no game has John Cena Sr. |

**Notes:**
- The Repetition / The Thinker are distinct FORMS, not distinct people (Captain Unity = D-Lo Brown; Yorkshire Grit = Bruiser Brody, both round-1 matched). But Warhol and Rodin are NEW real people not otherwise in the program, and the forms wrestle on-screen under their own names — they need models as distinct forms (same logic as a new attire that is a different real person).
- Iron Tusk's round-1 match (#140 Iron Blaster) must be WITHDRAWN — see §4.2.
- The Dad's on-screen appearance is the new evidence — phase 2's "role-only" ruling was based on incomplete reading.

### What the re-sweep did NOT find (coverage statement)
Book 5 Pt 2 (5,783 lines) yielded zero additional finds — every character there was already covered. Book 5 (1)'s 4,156 unique lines yielded no new real-person characters (the Archive Class is generic or already-listed). Book 3 names are all already in phase 2. The new finds came from Book 4 (1) (The Repetition, The Thinker, Iron Tusk's LOD evidence), Book 6 Pt 2 (The Dad's on-screen appearance), and the extended roster. **The re-sweep is now exhaustive for explicit real-person bases** — what remains is Mars's rulings on the ambiguous ones (§5).

---

## 2. THE 12 HARD ONES × COMMERCIAL GAMES (Stream 2)

Scope: games containing each person as a character or visible likeness. NOT mods. A soundtrack credit alone does NOT count.

| Person | Games | 3D-pullable? | Best lead |
|---|---|---|---|
| Jean-Michel Basquiat | 0 | — | None |
| Vincent van Gogh | 2 (Fate/Grand Order, Civilization VI) | No — both 2D; FGO's Van Gogh is a gender-swapped anime child, not his likeness | Reference art only |
| Salvador Dalí | 0 (near-misses: painting backdrop in Altered Alma, melting-clock enemy in EarthBound, Money Heist mask) | — | None |
| Frida Kahlo | 0 (Civ VII quote only; absent from Civ VI + Civ VII rosters) | — | None |
| Terrence Howard | 1 (Iron Man, 2008) | Yes — PC version exists, but no dedicated extractor; PS2-grade models | Iron Man 2008 PC |
| Melissa Santos | 0 (no game credits; AAA Héroes del Ring 2010 predates her, no announcer character) | — | None |
| Kodak Black | 1 (GTA VI, 2026) | Yes, but console-only, no tools — long-term only | GTA VI (wait for PC port) |
| Pusha T | 0 (24 MobyGames credits on 16 games, all soundtrack; verified NOT in any Def Jam game) | — | None |
| Young Thug | 0 (soundtrack only — incl. GTA VI; post-launch reporting confirms no voiced role or character model) | — | None |
| Lil Keed | 0 (no game credits at all) | — | None |
| ASAP Rocky | 2 (NFS Unbound, NFS No Limits) | **Yes — NFS Unbound is the best pull** | **NFS Unbound — best pull** |
| BeatKing | 0 (no game credits at all) | — | None |

**Totals:** 6 game appearances across 4 people; 3 real 3D models (NFS Unbound, Iron Man 2008, GTA VI); 1 genuinely feasible pull today.

### Shortlist, ranked by feasibility
1. **ASAP Rocky — Need for Speed Unbound (2022, PC)** ⭐ — in-game as leader of the Takeover Scene, anime-stylized 3D character. Frostbite engine; Frosty Tool Suite 1.0.7 Unbound fork exports meshes to FBX. Caveats: stylized look needs a restyle pass; game is ~30–40 GB, so the pull can't run on this VM's ~2G headroom — needs the Oracle VM or another machine. Difficulty: MEDIUM.
2. **Terrence Howard — Iron Man (2008, PC)** — voices Rhodey with his likeness; PC version exists and the game is small/old, but no known model extractor for the A2M engine (reverse-engineering or frame-capture rip); face likeness is rough. Difficulty: HARD.
3. **Kodak Black — GTA VI (2026, PS5/Xbox)** — NPC as himself at Jack of Hearts, confirmed in Rockstar's official credits. Blocked: no PC version, no GTA VI tools. Park until PC port + tooling. Difficulty: BLOCKED / LONG-TERM.
4. **Van Gogh — FGO/Civ VI** — 2D reference art only, no pull.

### No commercial-games route at all (8 people)
Basquiat, Dalí, Frida Kahlo, Melissa Santos, Pusha T, Young Thug, Lil Keed, BeatKing. For these, the model must come from the mod/community stream (a browser task is checking NBA 2K + Nexus Mods + other communities) or a from-scratch build. Two user-made Sims 3 Exchange creations exist (Basquiat, Frida Kahlo) — community content, flagged for the mod stream.

### Known facts verified
- Kodak Black in GTA VI ✅ (official Rockstar credits, Nov 19–20, 2026; also hosts in-game radio show *The Sniper of La Perla*).
- Terrence Howard as Rhodey in Iron Man 2008 ✅ (SEGA press release, MobyGames, Wikipedia — his only game role).
- Post-launch GTA VI rapper cameo list (Nov 20) confirms only Kodak Black of our 12 appears as a character; Young Thug is soundtrack-only.

---

## 3. MARS'S OWN MICK FOLEY MODELS (Stream 3)

**Verdict: NOT FOUND.** Mars's own Mick Foley models were not found in any place searched. (Not a claim they don't exist — only that they weren't found where the lane could look.)

| Place | Result |
|---|---|
| Google Drive | **COULD NOT SEARCH — connector not connected.** The most likely place the models would be. Needs Mars to connect Drive (https://agent.meta.ai/connectors/connect/google_drive) or a browser task signed in as fmmg.mars@gmail.com (plus marquiswhitacre@gmail.com). |
| GitHub — all 185 mhvnsnt repos (tree API, no code search) | Fully searched. Only real Foley hits: 154 No Mercy ROM texture PNGs in western-heart (already-known program material, not models) + 3 face PNGs. Everything else false positives (Lyra/SMOKE-MIRROR-S Unreal "Foley" footstep audio, Bannon's GimmickCompositor, Steamboat Willie Mickey). Zero .glb/.fbx/.obj/.blend/.zip Foley files anywhere. Two low-risk truncation caveats: UnrealEngine fork + cape-jones (both near-impossible/unrelated locations). |
| Steam Workshop (vil3m) | **ZERO uploads** (verified on his own Workshop page). The Mick Foley Fire Pro item is by Avinashhh (2017), not him. |
| Pro Wrestling Mods ("M") | **ZERO uploads** (0 uploads / 0 downloads / 0 views, joined 5 years ago). PWM Foley mods are by MopeLovesAsians (Cactus Jack '00) and Tricky McGee (Dude Love 4-Pack). |
| GameBanana | No vil3m/mhvnsnt uploads found. (A direct member-search check via browser would be thorough — low priority.) |
| itch.io (mhvnsnt.itch.io) | Only 5 projects: 4 font packs + Concrete Dragon. No models. |
| ko-fi.com/concretedragon | Tip jar + empty commissions. No models. |
| Nexus / SmackTalks / general web | Nexus "Faces of Foley" is by THEEKnite (July 2023); SmackTalks has no vil3m/mhvnsnt hits; general web searches found nothing of his. |

**If the models exist**, the likeliest remaining places are (a) Google Drive (unsearched), (b) a local-only copy on one of his machines, or (c) an upload under a username not tied to vil3m/mhvnsnt/"M" — consistent with his own "I don't know if I ever uploaded them."

---

## 4. CONTRADICTIONS / CORRECTIONS TO EXISTING MATCHES (Stream 1)

### 4.1 Mangle → Terry Funk is WRONG (phase 1 #35) ⚠️ HUNT-IMPACTING
Book 6 Pt 2 Ch. 17: "Mangle pulls off his jagged mask. Underneath is the scarred, rugged face of Jack Slade (The Warden from Book 4/5)." **Mangle is NOT a separate character — Mangle is Jack Slade (Cactus Jack) in a mask.** The Terry Funk model hunt for Mangle as a separate character is invalid. (The "Terry Funk Type" label attaches to Slade's Mangle persona; Mars's call whether a Funk model serves as a Mangle attire for Slade.) Strengthened by Book 4 (1) Ch. 63: Slade is introduced as "Jack 'The Butcher' Slade. The Warden," and the Ch. 63 blueprint calls the Warden "a sadistic legend (maybe a Cactus Jack or Terry Funk archetype)."

**Action needed:** Hunt C is currently hunting Terry Funk as Mangle's model. Re-frame: Funk is a Mangle ATTIRE for Jack Slade, pending Mars's call — not a separate character's model.

### 4.2 Iron Tusk round-1 match #140 (Iron Blaster) — WITHDRAW
Phase 2 called this "confirmed clean" but checked only the main manifest, not the extended roster. The extended roster says "Legion of Doom / Road Warrior Archetype" and Book 4 (1) line 3369 describes LOD-style spiked shoulder pads. Iron Tusk is LOD-based, not Iron Blaster-based. (The mapping entry — canon #140, Iron Blaster / Ike Cannon, KoC2 "present_undecodable" — provides no usable model regardless.)

### 4.3 Hall Nighter HBK vs Scott Hall — RESOLVED BY THE TEXT ITSELF ✅
Phase 1 flagged Book 6 Pt 1 line 143 ("Hall Nighter (Scott Hall/Razor archetype)") as likely book error, Mars's call. The book corrects itself twice: Book 6 Pt 1 Ch. 3 intro ("Hall Nighter = The Shawn Michaels (HBK) Archetype... Vato / The Bad Guy = The Scott Hall (Razor Ramon) Archetype") and Ch. 5 intro ("Hall Nighter: The Shawn Michaels (HBK) Archetype (The Showstopper)"). **No longer needs Mars's ruling** (though he can confirm).

### 4.4 Pablo / Minotaur basis is richer than recorded — CLARIFICATION
Mars's own author note (Book 4 (1) line 1794): the wrestler "will be a mix of goldust, velveteen dream type gimmick and personality, with the natal chart of Pablo Picasso and Numerology of Pablo Picasso but on the frame of a man like Vader or abyss." Plus Goldust-style throat thrust + "Shattered Dreams!" (Book 5 Pt 1 Ch. 1), Goldust/Dalton Castle mannerisms (Book 5 (1) Ch. 42). Pablo HAS a GLB — record as a clarification, not a contradiction. (Dalton Castle is a mannerism reference for Pablo, not a new character.)

### 4.5 "The Bastard" / PAC does NOT appear in the book texts
Zero hits for "bastard" as a character name (only two insults in Book 3); all "Pac" hits are X-Pac. The "PAC's canon name is 'The Bastard'" ruling stands on Mars's word only, not the text.

### 4.6 Cain Elias is a New Jack/Undertaker HYBRID — CLARIFICATION
Book 2 Ch. 28 intro: "The New Champion: The Executioner (New Jack/Undertaker Hybrid)." Ch. 31 unmasking: "My name... is Cain Elias." Cain is already matched as Undertaker and has a model path — the existing match is incomplete, not wrong.

### 4.7 El Toro de Oro and Pablo are SEPARATE characters — CLARIFICATION
Book 5 Pt 2 Ch. 71: El Toro de Oro (Batista archetype) returns as the true Corporate Enforcer; Pablo was "the last guy... he got weird." Both already covered.

### 4.8 The Great Oni = Kiko Tanaka — RESOLUTION (not a separate character)
The main manifest resolves it — Kiko's "Final Form" / alternate ring name. Already covered by Kiko → Great Muta.

### 4.9 TWO characters named "The Saint" — NAME COLLISION
- **The Shooters' Saint** → CM Punk (15 GLBs in hand). Known.
- **The Archive Saint** — Book 5 (1) Ch. 23 roll call: "The Saint: Religious gimmick (Stick-Up's rival)." A DISTINCT character with no CM Punk signals and no real-person basis stated. Killed in the Great Purge. Not a find, but the collision must be recorded so the two Saints are never merged.

### 4.10 Vincent deleted in the Book 5 (1) draft — FUSION ENDS (draft-continuity context)
Book 5 (1) Ch. 28: Shinobi separates Vincent from Jean — "Delete the critic. Keep the artist." Does not change the phase-2 ruling (fusion, no separate hunt).

### 4.11 Elon Tusk → Devon Trust — BOOK CORRECTS ITSELF
Book 5 Pt 2 Ch. 98: "My name is Devon Trust. I am a distinct legal entity!" Canon name is Devon Trust → Elon Musk (phase 2 #18).

### 4.12 Chainmail / Chainlink spelling — BOOK INCONSISTENCY
Book 3 corrects "Chainmail is now correctly Chainlink," but Book 5 Pt 1 reverts to "Chainmail." Same character (Marchell Friday). Manifest uses "Chainlink."

---

## 5. STILL BLOCKED — THE 9 UNCERTAIN + 1 NEW (Mars's rulings needed)

Per Mars's rule these stay BLOCKED until he rules. New evidence from the full-text read is recorded here; nothing is promoted.

| # | Character | New evidence (2026-11-20 re-sweep) |
|---|---|---|
| 1 | Vandal / Hogan? | Evidence STRENGTHENED and MIXED. Book 6 Pt 2 Ch. 16: "He sounds like Hollywood Hogan in 1998, but darker" + Hogan dialogue ("Whatcha gonna do... when the corruption runs wild on you?!"). Book 5 Pt 2 Ch. 72: black bandana, sunglasses, feather boa of barbed wire, "Too sweet, too sour, too powerful." Finger Poke of Doom recreation (Ch. 79). BUT he speaks street slang throughout Book 5 and runs a black-market hip-hop show. Record BOTH registers for Mars's ruling. |
| 2 | Celtic Fury / Sheamus? | No new basis evidence. |
| 3 | Zenith / Misawa? | Finisher is the "Zenith Driver (Modified Emerald Flowsion)" (Book 1 line 2528) — the Emerald Flowsion is Mitsuharu Misawa's finisher; the link is a finisher echo. |
| 4 | The Butcher | Third candidate: Curtis Bowe's "feral butcher gimmick" (Book 7). Candidates: (a) Abdullah the Butcher, (b) Jack Slade himself ("Jack 'The Butcher' Slade"), (c) Curtis Bowe. |
| 5 | Petrenko | Book 7: "Nikolai Petrenko, breathing his own air" (an ally saved from the feral state). No new basis evidence. |
| 6 | Drifter | Full-text read confirms: pure brawler, NO guitar/musician signals anywhere. Evidence leans filler, but stays blocked per Mars's rule. |
| 7 | Shackle III | Civilian name "Air" Jordan confirmed (Book 4 (1) Ch. 69: "'Air' Jordan (a high flyer)"). Extended roster literally names the character "Air Jordan." |
| 8 | Jester | No new basis evidence. |
| 9 | Kid Glide | **CORRECTION to phase 2:** phase 2 said "Zero hits in any manuscript." WRONG — Kid Glide appears on-screen in Book 4 (1) Ch. 66 (sent into a minefield as a human shield, dies). No real-person basis evidence. |
| 10 | Cubist | **NEW EVIDENCE (still blocked):** Book 5 (1) shows The Cubist as a SEPARATE character — "a new, blocky monster made of sewn-together jobbers" (Ch. 22), member of The Masterpiece 2.0. Still no real-person basis stated (cubism is a style, not a person). |

### NEW UNCERTAIN — Finxsse → Eddie Guerrero + Brock Lesnar (STYLE basis)
Multi-book evidence including self-identification ("I'm Eddie Guerrero and Brock Lesnar in one body, man!" — Book 1 line 1943), the F-5 finisher (The Getback Slam), Three Amigos suplexes, and Book 2 Ch. 24 rap ("I'm Eddie, I'm Brock, I'm bringing nothing but pain!"). Stronger than Zenith's finisher-only echo, but the basis is STYLE (look/gimmick is original: Narvin Jackson, "The Street Avenger"). **Recommend Mars rules whether style-basis counts** — if yes, Finxsse needs Lesnar + Guerrero attires; if no, he stays an original build.

### Also flagged (not a find)
- **The Velocity → Futurist Manifesto** (Book 4 (1) line 2528) — basis is a movement/document, not a named person. Borderline — flag for Mars.
- **Dream-sequence phantoms** (Book 4 (1) line 3246) — Bannon wrestles a translucent Andre, a phantom Harley Race, a shadow Brody. One scene only, not roster characters.

---

## 6. RECOMMENDED HUNT ASSIGNMENTS

| # | Assignment | Type | Priority | Notes |
|---|---|---|---|---|
| 1 | **Iron Tusk → Road Warrior Hawk** (2K mod hunt, PWM first) | New browser hunt | HIGH | Mars confirms Hawk is the counterpart first (Animal is claimed by The Animal). |
| 2 | **ASAP Rocky — NFS Unbound pull** (Frosty Tool Suite → FBX) | Pull lane (Oracle VM — 30–40 GB game, can't run here) | HIGH | The only feasible commercial-games pull of the 12. Stylized look needs a restyle pass. |
| 3 | **Terrence Howard — Iron Man 2008 pull** (reverse-engineering / frame-capture) | Pull lane | MEDIUM | No extractor exists; PS2-grade model, rough face. |
| 4 | **Foley models — Google Drive search** | Mars connects Drive, or browser task signed in as fmmg.mars@gmail.com | HIGH | The #1 unsearched place. Search foley/cactus/mankind/"dude love"/mick + browse mod/model folders. |
| 5 | **Hunt C re-frame: Terry Funk as Mangle ATTIRE for Jack Slade** | Notify Hunt C lane | HIGH | Mangle is Slade in a mask (§4.1) — Funk is not a separate character's model. Mars's call. |
| 6 | **The Repetition (Warhol), The Thinker (Rodin), The Dad (John Cena Sr.)** | Tripo3D / custom build | BLOCKED on Mars | No game has any of them. Needs Mars's Tripo3D call (still unanswered). |
| 7 | **The 8 with no commercial route** (Basquiat, Dalí, Kahlo, Santos, Pusha T, Young Thug, Keed, BeatKing) | Mod/community stream (browser task running) → custom build if that fails | MEDIUM | Sims 3 Exchange creations exist for Basquiat + Frida (community content, flagged for the mod stream). |
| 8 | **Kodak Black — GTA VI** | PARKED | LONG-TERM | Revisit when the PC port lands + OpenIV-style tooling catches up. |
| 9 | **Finxsse ruling** (does style-basis count?) | Mars's call | MEDIUM | Put to Mars alongside the 9 UNCERTAIN. |
| 10 | **The 9 UNCERTAIN** | Mars's call | BLOCKED | Still blocked; new evidence in §5. |

### Updates owed to existing docs (from §4)
- BOOK_MATCHES.md / BOOK_MATCHES_ROUND2.md: withdraw Mangle → Terry Funk (separate character) and Iron Tusk #140 (Iron Blaster); add the Cain hybrid clarification, the Pablo clarification, the two Saints collision, Devon Trust correction, and the Hall Nighter resolution (no longer needs Mars's ruling).
- HUNT_LIST.md: remove Mangle as a separate Funk target; add Iron Tusk → Hawk (pending Mars's confirm).
- HUNT_LIST_PHASE2.md: correct The Dad (on-screen, needs a model) and Kid Glide (appears on-screen, dies).

---

## 7. COUNTS

| Metric | Count |
|---|---|
| New real-person-based characters found (model-less) | 4 |
| — of which Tripo3D/custom-only | 3 |
| — of which 2K mod hunts | 1 (Iron Tusk → Hawk) |
| Contradictions/corrections to existing matches | 12 |
| — of which hunt-impacting | 2 (Mangle/Funk, Iron Tusk #140) |
| — of which resolved (no longer need Mars) | 1 (Hall Nighter HBK) |
| The 12 hard ones with a commercial-games appearance | 4 |
| — of which feasible pulls today | 1 (ASAP Rocky — NFS Unbound) |
| — of which no commercial-games route at all | 8 |
| Mars's own Foley models found | 0 (Drive unsearched) |
| Uncertain awaiting Mars's ruling | 10 (9 original + Finxsse) |
| Books read in full text | Books 1–7 canonical + all variants (~40,000 lines) |

## SOURCES
- Stream 1: `resweep/STREAM1_NEW_FINDS.md` (full evidence, quotes, line numbers, ruled-out list)
- Stream 2: `resweep/STREAM2_COMMERCIAL_GAMES.md` (full matrix, sources per person)
- Stream 3: `resweep/STREAM3_FOLEY_MODELS.md` (places checked, evidence files in workdir `stream3/`)
- Prior lists: `~/workspace/bannon-canon-hunt/HUNT_LIST.md`, `~/workspace/bannon-canon-hunt2/HUNT_LIST_PHASE2.md`, `~/workspace/bannon-verify-and-complete/BOOK_MATCHES.md`, `BOOK_MATCHES_ROUND2.md`, `~/workspace/bannon-canon-sweep/SWEEP_MAP.md`
