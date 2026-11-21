# Book-Match Audit — Re-match pass for Taue (#9) and Ka Shin (#15)

**Date:** 2026-11-19 ~17:26 EST
**Status:** Task 1 (re-check of the other 53 matches) was CANCELLED by redirect — Mars ruled
2026-11-19 ~17:26: "Most of the others work that I didn't [name] just then, they are good."
The 53 remaining matches are APPROVED and locked in. This audit covers ONLY:
(a) verification of the 6 unmatched fillers, (b) new matches for Taue and Ka Shin,
(c) exact edits to BOOK_MATCHES.md for the Taue/Ka Shin entries.

**Standard applied:** Mars's ruling that the docs DON'T always state a book character's
real-person basis — SILENCE IS NOT EVIDENCE OF FILLER. A character is VERIFIED FILLER only
if it has no "Archetype" descriptor in the manifest AND no suggestive name/nickname/gimmick/
finisher signal pointing at a real person. When in doubt, the character is UNCERTAIN and is
NOT used for a re-match.

**Sources checked (Bannon repo, via GitHub API):**
`unreal/Source/BannonCore/Private/BannonFullRosterManifest.cpp` (full read),
`canon/00_cast_and_world.md` (full read), `canon/01_book1_life_in_limbo.md`,
`canon/02_book2_structural_collapse.md`, `canon/03_book3_war_of_warped_corruption.md`,
`canon/04_book4_core_unlocked.md`, `canon/05a_book5_level99_part1.md`,
`canon/05b_book5_level99_part2.md`, `canon/06_book6_kayfabe_is_real.md` (grep + targeted
reads), `canon/godwithin/numbered_roster.md`, `canon/godwithin/noncanon_roster.md`,
`canon/characters/*.txt`, `docs/canon/NEW_ROSTER_CANDIDATES.md`, plus the three section
files (`lanes/bookmatch-a/BOOK_MATCHES_001-132.md`, `lanes/bookmatch-b/BOOK_MATCHES_133-307.md`,
`lanes/bookmatch-c/BOOK_MATCHES_308-481.md`).

---

## 0. CONFIRMED real-person-based — never matchable (Mars's rulings, 2026-11-19 ~17:23)

Recorded here so no future pass re-proposes them:

- **"Big Dawg" Titus = Titus O'Neil.** Based on a real person, NOT filler. Never matchable.
- **Sombra Negra = Damian Priest.** Based on a real person, NOT filler. Never matchable.

Note the lesson both carry: neither the manifest nor any canon doc states either basis.
Titus's manifest entry doesn't exist at all, and Sombra Negra's reads "Calculated
Mercenary" with no archetype descriptor — yet both are real-person-based per Mars.
That is why this audit treats doc silence as no evidence either way.

---

## (a) Verification verdicts — the 6 unmatched fillers

| Character | Verdict | Evidence / reason |
|---|---|---|
| Agent Canuck | **VERIFIED FILLER** | Manifest: `{"", "Agent Canuck", "Communicative Rebel", "The Alliance", 3, 9, 0}` — no archetype descriptor. Canon 00: Canadian, LP 3/Exp 9, "The Stand-up Comedian," Agile/Submission/Witty, finisher The North Star Lock (flexible figure-four). Book 4: Iida's loyal partner among "the Pacifists"; dropkick, spear. No real-wrestler resemblance: "Canuck" is generic Canadian slang, no real wrestler carries the name or gimmick, no distinctive finisher echo. |
| Astrid "The Ice Maiden" | **VERIFIED FILLER** | Manifest: `{"", "Astrid", "The Ice Maiden", "Cold Structuralist", "JPCW", 4, 8, 0}` — no archetype descriptor. Canon 00: Swedish/JPCW asset, LP 4/Exp 8, Cold Technician/Efficiency, finisher The Scandinavian Lock (sharpshooter). Book 4: Police Faction "Warden," cold biomechanical striker targeting joints. No real-wrestler resemblance: no famous wrestler named Astrid; "Ice Maiden" is a generic cold gimmick with no specific real-person echo. **Female.** |
| Lady Rhiannon | **VERIFIED FILLER** | Manifest: `{"", "Lady Rhiannon", "Global Diplomat", "The Alliance", 2, 6, 0}` — no archetype descriptor. Canon 00: British, LP 2/Exp 6, "The Political Activist," Regal Showwoman/Clean Technique, finisher The Peace Accord (figure-four). Book 3: referee/medical-support figure. No real-wrestler resemblance: "Rhiannon" is a Welsh mythological name (Mabinogion) / Fleetwood Mac song — not a wrestler. **Female.** |
| Finn "The Priest" Mac | **RESOLVED — IS Finn Bálor (Mars's ruling, 2026-11-20 ~17:37 EST)** | NOT in the manifest at all — docs silent on basis, no affirmative originality statement anywhere. Canon 00: Irish/JPCW asset, LP 7/Exp 11, Psychological Manipulator, spiritual rhetoric, finisher The Confession (twisting brainbuster). Book 4: Police Faction "Chaplain," nightstick "like a cross." TWO suggestive signals: (1) "Finn" + Irish — Finn Bálor is the most famous Irish wrestler named Finn in the world, and his Demon King persona is dark/psychological, matching Finn Mac's psychological-manipulator role; (2) "The Priest" — Damian Priest's ring name contains "Priest," and Mars just ruled a book character IS Damian Priest, so Priest is live in his mind as a basis. **RESOLVED 2026-11-20 ~17:37 EST: Mars ruled Finn Mac IS the Finn Bálor character** ("if you really look at my books I already have someone based off of him. Finn Mac is in my books."). The Finn Bálor name proposal ("Balor") was therefore WRONG and is dropped; Finn Bálor maps to Finn Mac. Spelling is Finn Mac — NO K on the end (Mars ~17:33: "look at the book... It's Finn Mac, it doesn't have a K on the end"). The Damian Priest signal is NOT the basis. Manifest still needs a Finn Mac entry when the mapping lands (he is not in the roster manifest at all). |
| The Celtic Fury | **UNCERTAIN — DO NOT USE** | Manifest: `{"", "The Celtic Fury", "Wildcard", "The Alliance", 5, 9, 0}` — no archetype descriptor, but the name/gimmick carry signals. Canon 00: Scottish, LP 5/Exp 9, Chaotic Brawler/High-Impact Throws, finisher The Braveheart Bomb (delayed brainbuster). TWO suggestive signals: (1) "Celtic Fury" closely echoes "Celtic Warrior" — Sheamus's long-running WWE nickname; same construction (Celtic + noun), same brawler archetype, both Celtic nations (Sheamus Irish, the Fury Scottish); (2) finisher "The Braveheart Bomb" directly references Braveheart — William Wallace, a real historical person. A Scottish brawler whose finisher is named for Wallace is a suggestive historical-person signal. Needs a Mars ruling before anyone uses him. |
| Zenith | **UNCERTAIN — DO NOT USE** | NOT in the manifest — docs silent on basis. Canon 00: AWE Asset, "The Spotlight Seeker." Book 1: World Heavyweight Champion, "The Paragon of Precision," finisher **The Zenith Driver (Modified Emerald Flowsion)**. STRONG signal: the Emerald Flowsion is Mitsuharu Misawa's signature finishing move, one of the most famous finishers in puroresu. A precision-technician champion whose finisher is literally Misawa's move is a strong in-ring-identity signal of a Misawa basis. (Section A noted the same link: "Misawa was the perfect fit (Zenith's finisher is a Modified Emerald Flowsion — Misawa's move).") Needs a Mars ruling before anyone uses him. |

**Verified-filler pool available for re-match: 3 characters — Agent Canuck, Astrid "The Ice Maiden",
Lady Rhiannon.** (Astrid and Rhiannon are female; Canuck's gender is unstated in the docs.)

**No other confirmed-filler character is unmatched.** All other filler characters from the three
sections' pools are already matched in the 53 approved (locked) matches. Characters sometimes
mentioned as possible extras are NOT usable: the 19 `docs/canon/NEW_ROSTER_CANDIDATES.md`
entries are western-heart proposals, not book characters; the God Within Numbered/Unnumbered
characters are game-only and real-person-based (Angle, Austin, RVD, Rhino, Lio Rush); "Mars" /
"Saturn" are uncertain identities; Tiffany Star is a non-wrestler; Hawk/Maroon are background
non-wrestlers; The Guardian is non-canon; Stan Combs is Diddy-coded per the section-A notes.

---

## (b) New matches for Taue (#9) and Ka Shin (#15)

### #9 Akira Taue — NO NEW MATCH. Fallback confirmed: Emmett Redwood.

Taue is a 192 cm / 122 kg AJPW power wrestler, Four Pillars enforcer, chokeslams + raw power.
Checked against all 3 verified fillers:

- **Agent Canuck** — agile/submission/witty stand-up comedian. Style and persona both wrong
  (agile wit vs raw power enforcer). NO FIT.
- **Astrid "The Ice Maiden"** — female cold technician, joint-targeting striker. Gender and
  style both wrong. NO FIT.
- **Lady Rhiannon** — female diplomat, regal showwoman, clean technique. Gender, style, and
  role all wrong. NO FIT.

No genuine fit exists in the verified-filler pool. **Taue keeps his v2 suggested canon name
Emmett Redwood** (CANON_NAMES_SUGGESTIONS.md: "192 cm / 122 kg, the tallest of the AJPW core;
a towering heavyweight") unless Mars assigns him a book character another way.

### #15 Kendo Ka Shin — NO NEW MATCH. Fallback confirmed: Ronin Sato.

Ka Shin is a masked submission/mat wrestler, 182 cm / 94 kg, dark heelish deceptive style
behind a black mask. Checked against all 3 verified fillers:

- **Agent Canuck** — CLOSEST, BUT NOT PROPOSED. The submission style partially overlaps
  (Agile/Submission, North Star Lock figure-four). But the fit is not genuine: Canuck is a
  witty stand-up-comedian rebel — the opposite persona to Ka Shin's dark, heelish, deceptive
  character — and has no mask, while the mask is central to Ka Shin's identity. A submission
  overlap alone, with persona and mask both clashing, would be forcing it. NOT PROPOSED.
  (Recorded transparently so Mars can overrule if he disagrees — the audit's recommendation
  is no match.)
- **Astrid "The Ice Maiden"** — female; cold technician targeting joints (some mat overlap)
  but female, no mask, "cold structuralist" rather than dark/deceptive heel. NO FIT.
- **Lady Rhiannon** — female diplomat, clean technique, figure-four finisher (mat overlap
  only); gender, persona, and mask all wrong. NO FIT.

No genuine fit exists in the verified-filler pool. **Ka Shin keeps his v2 suggested canon name
Ronin Sato** (CANON_NAMES_SUGGESTIONS.md: "182 cm / 94 kg NSW 3 junior; a masked shoot-style
fighter with a swordsman's edge") unless Mars assigns him a book character another way.
Note: #170 ケンドー・カシン is the same person as #15 (duplicate entry); the merge/rename
question is still open per the Notes in BOOK_MATCHES.md and is unaffected by this audit.

---

## (c) EXACT edits to apply to BOOK_MATCHES.md

Do NOT edit BOOK_MATCHES.md from this audit — the coordinator applies these. Line numbers
are as of 2026-11-19 ~17:26 (verify before applying; the parent may have edited the file since).

### Edit 1 — #9 Akira Taue entry (lines 62–65)

REPLACE the whole entry (lines 62–65):

```
### 9. Akira Taue
- **Proposed book character:** "Big Dawg" Titus ★
- **REJECTED by Mars (2026-11-19 ~17:23): "Big Dawg" Titus is Titus O'Neil — based on a real person, NOT a filler character. Taue needs a different book character.**
- **Why (original proposal, now void):** Taue is a 192 cm / 122 kg AJPW power wrestler, a Four Pillars enforcer built on chokeslams and raw power; Titus is the Corporate Guard powerhouse enforcer whose finishers are the lifting sit-out powerbomb (Dog Pound Driver) and the running knee. (Alternate: #38 ゲーリー・オブライト.) Note: the "Big Dawg" nickname echoes Roman Reigns's "Big Dog" — the docs never state a real-person basis, but Mars should confirm Titus is original.
```

WITH:

```
### 9. Akira Taue
- **Proposed book character:** NONE — no book match. Keeps v2 suggested canon name **Emmett Redwood** as fallback (CANON_NAMES_SUGGESTIONS.md).
- **REJECTED by Mars (2026-11-19 ~17:23): "Big Dawg" Titus is Titus O'Neil — based on a real person, NOT a filler character.**
- **Re-match audit (2026-11-19):** no genuine fit in the verified-filler pool. Verified fillers available were Agent Canuck (agile/witty comedian — wrong style and persona), Astrid "The Ice Maiden" (female cold technician), Lady Rhiannon (female diplomat) — none fits a 192 cm / 122 kg power enforcer. Finn "The Priest" Mac, The Celtic Fury, and Zenith were NOT verified as filler (see lanes/bookmatch-audit/BOOKMATCH_AUDIT.md) and were not used. Taue keeps Emmett Redwood unless Mars assigns him a book character another way.
- **Why (original proposal, now void):** Taue is a 192 cm / 122 kg AJPW power wrestler, a Four Pillars enforcer built on chokeslams and raw power; Titus is the Corporate Guard powerhouse enforcer whose finishers are the lifting sit-out powerbomb (Dog Pound Driver) and the running knee. (Alternate: #38 ゲーリー・オブライト.) Note: the "Big Dawg" nickname echoes Roman Reigns's "Big Dog" — the docs never state a real-person basis, but Mars should confirm Titus is original.
```

### Edit 2 — #15 Kendo Ka Shin entry (lines 71–74)

REPLACE the whole entry (lines 71–74):

```
### 15. Kendo Ka Shin
- **Proposed book character:** Sombra Negra ★
- **REJECTED by Mars (2026-11-19 ~17:23): Sombra Negra is Damian Priest — based on a real person, NOT a filler character. Ka Shin needs a different book character.**
- **Why (original proposal, now void):** Ka Shin is a masked submission/mat wrestler (182 cm / 94 kg) who works a dark, heelish, deceptive style behind a black mask; Sombra Negra is the black-and-silver-masked lucha rudo mercenary who wins by mat deception and the octopus submission La Trampa de Plata.
```

WITH:

```
### 15. Kendo Ka Shin
- **Proposed book character:** NONE — no book match. Keeps v2 suggested canon name **Ronin Sato** as fallback (CANON_NAMES_SUGGESTIONS.md).
- **REJECTED by Mars (2026-11-19 ~17:23): Sombra Negra is Damian Priest — based on a real person, NOT a filler character.**
- **Re-match audit (2026-11-19):** no genuine fit in the verified-filler pool. Closest was Agent Canuck (submission style overlaps) but the fit is not genuine — Canuck is a witty stand-up-comedian rebel with no mask, the opposite of Ka Shin's dark, heelish, deceptive masked style — so it was not proposed. Astrid "The Ice Maiden" (female cold technician) and Lady Rhiannon (female diplomat) do not fit. Finn "The Priest" Mac, The Celtic Fury, and Zenith were NOT verified as filler (see lanes/bookmatch-audit/BOOKMATCH_AUDIT.md) and were not used. Ka Shin keeps Ronin Sato unless Mars assigns him a book character another way. (Note: #170 ケンドー・カシン is the same person — duplicate entry; merge/rename still pending per Notes.)
- **Why (original proposal, now void):** Ka Shin is a masked submission/mat wrestler (182 cm / 94 kg) who works a dark, heelish, deceptive style behind a black mask; Sombra Negra is the black-and-silver-masked lucha rudo mercenary who wins by mat deception and the octopus submission La Trampa de Plata.
```

### Edit 3 — "Filler book characters with no match proposed" section (lines 268–278)

Annotate each of the 6 with its audit verdict, so the list stays accurate. REPLACE:

```
- **Agent Canuck**
- **Astrid The Ice Maiden**
- **Finn The Priest Mac**
- **Lady Rhiannon**
- **The Celtic Fury**
- **Zenith**
```

WITH:

```
- **Agent Canuck** — VERIFIED FILLER (audit 2026-11-19; available for a future match)
- **Astrid The Ice Maiden** — VERIFIED FILLER (audit 2026-11-19; female; available for a future match)
- **Finn The Priest Mac** — UNCERTAIN, do not use pending Mars ruling (audit 2026-11-19: "Finn" + Irish echoes Finn Bálor; "The Priest" echoes Damian Priest)
- **Lady Rhiannon** — VERIFIED FILLER (audit 2026-11-19; female; available for a future match)
- **The Celtic Fury** — UNCERTAIN, do not use pending Mars ruling (audit 2026-11-19: "Celtic Fury" echoes Sheamus's "Celtic Warrior"; "Braveheart Bomb" finisher references William Wallace)
- **Zenith** — UNCERTAIN, do not use pending Mars ruling (audit 2026-11-19: finisher is a Modified Emerald Flowsion — Misawa's signature move)
```

### Edit 4 — Consequential count updates (header + Notes)

These follow directly from the two rejections with no re-match; apply with Edits 1–2 or skip
if the coordinator is rewriting the header separately:

- Line ~37: "this file has **55 primary matches**" → "this file has **53 primary matches**"
  (55 proposed − 2 rejected by Mars, no re-matches found).
- Line ~39: "The other ~426 wrestlers keep their suggested canon names as fallbacks" →
  "The other ~428 wrestlers keep their suggested canon names as fallbacks".
- Notes section, "Zenith is unmatched" bullet (line ~285): append — "Audit 2026-11-19:
  Zenith is UNCERTAIN as filler (his finisher is a Modified Emerald Flowsion — Misawa's
  signature move), so he needs a Mars ruling on his basis before anyone is matched to him."
- Notes section: add a bullet — "**Confirmed real-person-based (Mars, 2026-11-19 ~17:23),
  never matchable:** 'Big Dawg' Titus = Titus O'Neil; Sombra Negra = Damian Priest."

---

## Summary for the coordinator

- 6 unmatched fillers verified: **3 VERIFIED FILLER** (Agent Canuck, Astrid "The Ice Maiden",
  Lady Rhiannon), **3 UNCERTAIN — do not use** (Finn "The Priest" Mac, The Celtic Fury, Zenith).
- Taue (#9): **no new match — fallback Emmett Redwood confirmed.**
- Ka Shin (#15): **no new match — fallback Ronin Sato confirmed.** (Closest was Agent Canuck
  on submission style only; persona and mask clash, so not proposed.)
- The 53 other matches were NOT re-audited — Mars approved them 2026-11-19 ~17:26 and they
  are locked in.
- Headline items for Mars's next ruling round: whether Celtic Fury and Zenith are
  based on real people (Sheamus / William Wallace echoes; Misawa's Emerald Flowsion).
  Finn Mac is RESOLVED — Mars ruled 2026-11-20 ~17:37 EST that Finn Mac IS the Finn Bálor
  character. If he clears any of the remaining ones as original, they rejoin the filler
  pool for future pulls (2K, Fire Pro, etc.).
