# Bannon Universe / GM mode — rosters, GMs, weekly shows, champions: what the OTTR books actually name

- Lane: 1 — Books grep. Date: 2026-11-22.
- Method: `grep` over the TXT files in `~/workspace/bannon-ottr-txt/`, then full reads of the
  hit sections. Every fact below carries a book citation (file + line). **Nothing is invented:**
  where the books do not name a roster, GM, show name, or champion, the row says GAP.
- Read first, per brief: `~/workspace/bannon-ottr-promotions-arenas.md` and
  `~/workspace/bannon-2k26-show-universe-island.md`. The 7 Book-5 weekly names in the brief check
  out verbatim against the TXTs (see §1), with two naming notes (§1.3, §5.2).

## 0. Corpus — what was actually searched

17 narrative/reference TXTs, 41,404 lines total (the brief's "18 TXTs / 36,653 lines" does not
reproduce exactly — the directory holds 20 files; see below). Searched with `grep -n -i` for:
weekly-show patterns (`MONDAY|…|SUNDAY NIGHT`, `Show Runner`, `Weekly Grind`, `CIPHER`,
`UNLOCKED`, `ZERO HOUR`), `general manager` / `GM`, `roster`, `champion` / named belts,
and each of the 17 brand names.

| File (short tag used in citations) | Lines | Notes |
|---|---|---|
| `Off_The_Top_Rope__Life_In_Limbo_Book_1.txt` = **Bk1** | 2,675 | Book 1 |
| `Off_The_Top_Rope__Life_In_Limbo_Book_1__1_.txt` = **Bk1(1)** | 2,676 | Book 1 duplicate variant (differs by 1 line) |
| `_no_preface__Off_The_Top_Rope__Life_In_Limbo_Book_1__book_only_no_preface_.txt` = **Bk1-np** | 1,898 | Book 1, no preface |
| `Off_The_Top_Rope_Book_2__The_Structural_Collapse___The_Tower_of_Babel.txt` = **Bk2** | 2,164 | Book 2 |
| `Off_The_Top_Rope_Book_3__The_War_of_Warped_Corruption.txt` = **Bk3** | 2,966 | Book 3 |
| `Off_the_top_rope__book_3_final_chapters.txt` = **Bk3-fin** | 769 | Book 3 final chapters |
| `Off_The_Top_Rope_Book_4__Core_Unlocked.txt` = **Bk4-short** | 177 | Book 4 outline only (Ch. 41–42 blueprint) |
| `Off_The_Top_Rope_Book_4__Core_Unlocked__1_.txt` = **Bk4(1)** | 4,071 | Book 4 full draft |
| `Off_The_Top_Rope_Book_4__Core_Unlocked_pt_2.txt` = **Bk4-pt2** | 2,889 | Book 4 Pt 2 |
| `Off_The_Top_Rope_Book_5__Level_99.txt` = **Bk5-short** | 1,912 | Book 5 short draft — **ends before Ch. 45–46** |
| `Off_The_Top_Rope_Book_5__Level_99__1_.txt` = **Bk5(1)** | 8,421 | Book 5 full draft — the only file with Ch. 45–46 (IRON / VOGUE) |
| `Off_The_Top_Rope_Book_5__Level_99_Pt__2.txt` = **Bk5-pt2** | 5,783 | Book 5 Pt 2 |
| `Off_The_Top_Rope_Book_6__Kayfabe_Is_Real___Hollywood__Heaven__and_Hell.txt` = **Bk6** | 1,037 | Book 6 Pt 1 |
| `Off_The_Top_Rope_Book_6__Kayfabe_Is_Real___Hollywood__Heaven__and_Hell_pt_2.txt` = **Bk6-pt2** | 3,083 | Book 6 Pt 2 |
| `Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt` = **Bk7** | 259 | Book 7 — no shows, GMs, rosters, or champions named |
| `Off_The_Top_Rope_cast_and_characters.txt` = **Cast** | 436 | Book 3 master roster (faction + company-status tables) |
| `off_the_top_rope_book_1_2_and_3_world_builder.txt` = **WB** | 188 | Books 1–3 world builder (no shows/GMs) |

**Excluded from the book count (not books):** `story-mode-grep.txt` (4,705 lines) and
`match-candidates.txt` (2,293 lines) are derivative grep outputs, not book text, and were NOT
used as sources; `Book_help_idea_Off_the_top_rope_improvements_tips_and_honest_feedback_from_claude.txt`
(472 lines) is Claude feedback/chat, not a book.

**Variant warning — cite the variant, not just the book.** Bk5-short (1,912 lines) and Bk5(1)
(8,421 lines) are different drafts of the same book: the Weekly Grind lineup (Ch. 10–11) is in
both, but **Ch. 45 Monday Night Iron and Ch. 46 Wednesday Night Vogue exist ONLY in Bk5(1)**.
Bk4-short (177 lines) is only the Ch. 41–42 blueprint; the full Book 4 material is in Bk4(1).
Bk1 vs Bk1(1) differ by one line (`cmp` = DIFFER). Citations below therefore use the file tag.

## 1. Weekly shows the books DO name — 9 total

### 1.1 Book 4 era (The Core vs JPCW)

| Show | Day | Brand / fed | Show-runner / owner | GM | Citation |
|---|---|---|---|---|---|
| **UNLOCKED** | Wednesday (premiere) — see §5.4 day conflict | The Core (Bannon's fed) | Owner/Champion: Marquis Bannon | **Cody "Corduroy Kid" Callahan** | Bk4(1):7 "Show: UNLOCKED (Weekly)"; Bk4(1):204 "Primary Show \| UNLOCKED (Weekly)"; Bk4(1):302 "Time: Wednesday Night, Premiere of UNLOCKED"; Bk4(1):9 "GM: Cody … Callahan (Returned)"; Bk4(1):206 "Owner/Champion: Marquis Bannon … General Manager: Cody" |
| **CIPHER** | Fridays | JPCW | Owner: Kenji Saito ("The Masterpiece") | GAP — none named | Bk4(1):12 "Show: CIPHER (Fridays)"; Bk4(1):212 "Primary Show \| CIPHER (Fridays)"; Bk4(1):36 "Time: Friday Night. Live broadcast of JPCW's CIPHER"; Bk4(1):13 "Owner: Kenji Saito" |

UNLOCKED vs CIPHER is framed as a deliberate weekly war, with The Core also running paid live
events (PLEs) to rival JPCW's PPVs: Bk4(1):190, Bk4(1):204–212 (blueprint table).
The Core's roster is **never enumerated** — "a mix of former JPCW talent who defected to The
Core", no names (Bk4(1):304). Named people around UNLOCKED: Bannon, Cody (GM), Tyneshia Hall
(Anchor), Cain Elias (Director of Structural Integrity) — Bk4(1):8–9, Bk4(1):206.

### 1.2 Book 5 Act I — the Weekly Grind (Ch. 10 split + Ch. 11–14)

Shinobi splits the roster and the executives across shows (Bk5(1):1140–1200, Ch. 10 "The
Fractured Federation"). The schedule is then given twice, identically (Bk5(1):1250–1355 and
Bk5(1):2948–3053; also Bk5-short:1250–1355).

| Show | Day | Brand | Manager ("Show Runner") | Executive liaison | Roster as named in Ch. 10 | Citation |
|---|---|---|---|---|---|---|
| **MONDAY NIGHT: THE NWC (New World Covenant)** | Monday | NWC | The Vandal | Kray-Z (The Bank) | Chainmail; The Cult of Stick-Up ("the ones who wanted money over religion"); Finxsse (The Mercenary); Cassian Thorne (The Manager) | Bk5(1):1257–1263; roster Bk5(1):1140–1144 |
| **WEDNESDAY NIGHT: THE SLAUGHTERHOUSE** | Wednesday | STICKUP | Stick-Up (The Prophet) | Ronye (The Visionary) | The Hollow Points; The Fanatics; The Minotaur (The Beast of the Apocalypse) | Bk5(1):1291–1296; roster Bk5(1):1148–1152 |
| **FRIDAY NIGHT: JPCW SHOGUNATE** | Friday | JPCW | Masato Iida (The Shogun) | Stan Combs & Kenji Saito (Puppet Owner) | The Ninja Faction; The Technicians; The International Talent — **groups only, no individual names in Ch. 10** | Bk5(1):1308–1312; roster Bk5(1):1156–1160 |
| **SATURDAY NIGHT: LEVEL 99 (THE PEAKS)** | Saturday | SHINOBI | Shinobi — listed as "Manager/Champion" | Edwin John Kennedy (The Hype Man) | The "Buffed" Elite; The Superstars — **groups only, no individual names in Ch. 10** | Bk5(1):1324–1328; roster Bk5(1):1164–1168 |
| **SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)** | Sunday | The Core / BUC (see §5.2) | Maime | None (Cody) | Maime; Zero Point; Atlas Vance; "the discarded refuse of the other shows" | Bk5(1):1339–1342; roster Bk5(1):1172–1179 |

Weekly Grind episode detail (same citations, Bk5(1):1257–1355): NWC matches feature Finxsse vs a
generic debtor and Chainmail vs Sombra Negra (mercenary from the Cult); Slaughterhouse features
Shackle III vs Shackle IV; JPCW Shogunate features Iida vs The Silver Blade for the "Pure
Championship"; Level 99 features Shinobi vs Machine Tiger 2.0; Core Unlocked features Maime vs
Zero Point. Cody is "the GM" of the underground sector here: Bk5(1):292 "The GM: Cody Callahan
is the paranoid General Manager of the underground sector, keeping Bannon drugged and compliant
for Shinobi", and Bk5(1):1223 "I'm the GM, Cuz! I manage the assets!"

**Important terminology point:** the five Book-5 shows have a **Manager** (Show Runner) and an
**Executive Liaison** — the books never call any of the five a "General Manager". Do not map
Manager = GM. Only Cody is ever called GM in this era.

### 1.3 Book 5 post-Crash — the second lineup (Bk5(1) ONLY)

| Show | Day | Brand / faction | Host / runner | Roster as named | Citation |
|---|---|---|---|---|---|
| **MONDAY NIGHT IRON** | Monday | Iron Directorate (Kennedy) | Edwin John Kennedy | Chainmail (The Tank); The Bash Brothers (Spike & Hammer); Krusha P (The Unstoppable Force); Machine Tiger 2.0 appears as the open-challenge opponent; The Noise (Jager + techies/rebels) intrudes | Bk5(1):7247–7261 (Kennedy: "Welcome to Monday Night Iron!"); Iron Directorate membership Bk5(1):6794, Bk5(1):6884; Ch. 45 full Bk5(1):7247–7364 |
| **WEDNESDAY NIGHT VOGUE** | Wednesday | The Gallery (Jean/Pablo) — takes over the Slaughterhouse | Jean (The Velveteen Nightmare / Neo-Expressionist); Pablo (The Golden Bull / Golden Calf) | Stick-Up (ousted leader, challenger); loyal Hollow Points; "Glamour Ghouls" / cultists | Bk5(1):7365–7378 (blueprint: 'The Show: "Wednesday Night Vogue"'); Ch. 46 full Bk5(1):7377–7475; Gallery takeover Bk5(1):7470–7475 ("The Slaughterhouse is closed. The Gallery is open.") |

These two shows are **absent from Bk5-short** (which ends before Ch. 45) and from Bk5-pt2.
They are the post-Crash replacements: Iron replaces NWC's Monday slot (same warehouse, Sector 3,
repainted — Bk5(1):7250–7253), Vogue replaces Slaughterhouse's Wednesday slot (same Sector 6
crypts — Bk5(1):7379–7382). The prior doc's "two Mondays + two Wednesdays is canon" is
explained by this: Act I lineup (NWC Mon / Slaughterhouse Wed) vs post-Crash lineup (Iron Mon /
Vogue Wed).

### 1.4 Named broadcasts that are NOT weekly shows

| Name | What it is | Citation |
|---|---|---|
| **JPCW: Zero Hour** | PPV, not a weekly (JPCW's next pay-per-view; main-event build Ch. 13–16) | Bk3:821 "Mr. Zero Point's involvement in the upcoming JPCW: Zero Hour PPV"; Bk3:873 "the next Pay-Per-View, JPCW: Zero Hour"; Bk3:886 "three days before JPCW: Zero Hour PPV" |
| **AWE weekly broadcast** | AWE has a weekly broadcast, but the books **never give it a name** | Bk2:283 "The next night, on the AWE's weekly broadcast, the atmosphere in the arena was still buzzing…" |
| **"Monday Night Wars"** (Bk6) | A phrase describing the First Presidential Debate as Monday Night Wars — not a show name, no roster/GM attached | Bk6:53 "This isn't C-SPAN. This is Monday Night Wars." |
| **Channel Zero / Pirate Signal** | Core Unlocked's pirate feed label, not a separate show name | Bk5(1):1252–1254; Bk5(1):1223–1230 |

## 2. General managers — only TWO people are ever called GM in all 17 TXTs

| GM | Of what | Status / notes | Citation |
|---|---|---|---|
| **Cody "Corduroy Kid" Callahan** | UNLOCKED / The Core (Bk4); "the underground sector" / Core Unlocked (Bk5) | The only GM tied to a named weekly show. Paranoid, loyal, cocaine-fueled; also "Glitch Econ Manager" in Bk5 Ch. 11. Still GM in Bk6 ("I'm your GM, the Corduroy Kid" — show unnamed there). | Bk4(1):3 "Cody will return as the GM of unlocked, working for Bannon as general manager for the core"; Bk4(1):9; Bk4(1):206; Bk4(1):251 "I am the GM of UNLOCKED!"; Bk5(1):292; Bk5(1):1223; Bk6:138 |
| **Hall Nighter** | GM of the Island's booking ("the Book" / matchmaking) — **no weekly show or brand named for his GM reign** | Becomes GM only if Team Nighter wins the stipulation match; wins (survivors: Hall Nighter, Cain Elias, Vain Abel). Described as "a terrible General Manager. He books matches while high, creates titles that make no sense, and forces Triple X to be the 'Water Boy.'" | Bk5-pt2:1804 "If Team Nighter Wins: Hall Nighter becomes the General Manager"; Bk5-pt2:1902 "Winners: Team Nighter (Survivors: Hall Nighter, Cain Elias, Vain Abel)"; Bk5-pt2:1908 "I AM THE GENERAL MANAGER!"; Bk5-pt2:1916 |
| Edwin John Kennedy | — | **Offers** to be GM ("I can be useful! I have experience! I can be a General Manager!") — **refused on the spot**, made water boy instead. NOT a GM. | Bk4-pt2:1692 |
| Unnamed GM | AWE (Book 1) | Marquis walks "into the office of the promotion's general manager" — **never named**. | Bk1:1368 (same line Bk1(1):1369) |

**Count: 1 of the 9 named weekly shows has a named GM (UNLOCKED — Cody).** None of the five
Book-5 Act I shows, CIPHER, IRON, or VOGUE has a GM named anywhere in the books. (Their
Show Runners/Managers are listed in §1 — that is a different job title in the books' own words.)

## 3. Per-brand / per-show roster tables

### 3.1 AWE (Apex Wrestling Entertainment — owner Edwin J. Kennedy)

No weekly show name (see §1.4). Best roster source is the Book 3 cast audit (Cast:58–70,
"41 Characters" audit) plus the faction tables (Cast:8–16, 21–30, 35–37, 42–46):

| Member | Company status (Bk3 audit) | Faction | Citation |
|---|---|---|---|
| Edwin J. Kennedy | Owner/CEO | Corporate Structure | Cast:58 |
| Marquis Whitacre / Bannon (The Free Agent) | Current AWE (Rebel) | Alliance | Cast:59 |
| Atlas Vance (The Anchor) | Current AWE (Moral Core) | Alliance | Cast:60 |
| Cassian Thorne | Current AWE (New Star) | Agents of Temptation | Cast:61 |
| Cain Elias | Former AWE / Enforcer | Corporate Structure | Cast:62 |
| Cody Callahan (Corduroy Kid) | Former AWE (Manager) | Corporate Structure | Cast:63 |
| Zenith | AWE Asset | Corporate Structure | Cast:64 |
| Cold Frost | AWE Asset | Corporate Structure | Cast:65 |
| Grixf | AWE Asset | Corporate Structure | Cast:66 |
| Machine Tiger | AWE Asset | Corporate Structure | Cast:67 |
| Chainmail | AWE Asset | Corporate Structure | Cast:68 |
| Tightrope | AWE Asset | Agents of Chaos | Cast:69 |
| Finxsse | AWE Asset | Independent Variable | Cast:70 |

Alliance allies NOT on a company roster (Cast:95–101): Chief Red Cloud, Lion of Punjab, Lady
Rhiannon, Agent Canuck, Celtic Fury, Rey Fuego (Lucha Libre), El Toro de Oro (Lucha Libre).
Independents for hire (Cast:102–105): Akon "The Warrior", Yorkshire Grit, Raja "The Ascendant",
Sombra Negra (Lucha Libre mercenary).
**GAP:** no AWE roster is ever given as a show roster (no AWE weekly show exists to attach one
to); the above is a Book-3 company-status audit, not a weekly-show participant list. The cast
file claims "CONFIRMED TOTAL ROSTER SIZE: 41 CHARACTERS" (Cast:106, 164) but names repeat across its
own tables (e.g. Finxsse listed twice, Cast:70 and Cast:128), so the 41 does not reconcile by simple row count — see §5.5.

### 3.2 JPCW (Japan Proresu Championship Wrestling — owner Stan "Honey" Combs, later Kenji Saito)

Weekly shows: CIPHER (Fridays, Bk4) and FRIDAY NIGHT JPCW SHOGUNATE (Bk5). Roster from the
Book-3 cast audit (Cast:75–90):

Combs (owner); Stick-Up (Cyborg, JPCW/Conspiracy Asset); Mr. Zero Point (JPCW/Conspiracy
Asset); Masato Iida, Hikaru Arashi, Kenji Saito, Kiko Tanaka, Ryuji Tatsu, The Finance Demon
(JPCW Veterans); The Shaolin Shadow, Finn "The Priest" Mac, The Ghost of Lahore, Astrid "The
Ice Maiden" (global JPCW assets); "The London Broker" Heath, Captain Unity, The Great White
North (for-hire assets). Citations: Cast:75–90 (full table; also Cast:21–30 for the Corporate
Structure faction table).
**GAP:** no JPCW weekly-show participant list is ever enumerated — CIPHER's card members are
named match by match (e.g. Bk3:128–130, 177, 243–244), and the Shogunate roster is only the
three group labels in §1.2. The Bk3 title table (§4.1) is the closest thing to a JPCW roster
snapshot.

### 3.3 NWC (New World Covenant / New World Cult — see §5.6)

- Act I weekly roster (Bk5 Ch. 10): Chainmail, Cult of Stick-Up, Finxsse, Cassian Thorne
  (manager) — Bk5(1):1144. Show Runner The Vandal, Exec Kray-Z.
- Pt 2 era (Sanctuary vs NWC war): Toxin, Vato, Big Cash, The Great Oni, Aaron Reiner, The
  Vandal — Grand Prix Block B, Bk5-pt2:2744–2750 ("Block B (The NWC & Rogues): Toxin (NWC),
  Vato (NWC), Big Cash (NWC), The Great Oni (NWC), Pablo (The Abstract) (Rogue)"); Sephiroth
  hierarchy Bk5-pt2:2311 "Gevurah (Severity): The NWC (Toxin, Reiner, Vandal)".
- **GAP:** no GM; no NWC championship named; the NWC's full roster is never enumerated beyond
  the names above (the "Cult of Stick-Up" and "NWC street soldiers" are unnamed groups).

### 3.4 STICKUP / Slaughterhouse (later The Gallery)

- Act I: Hollow Points, Fanatics, The Minotaur (Pablo) — Bk5(1):1152. Plus Shackle III and
  Shackle IV (Weekly Grind sacrifice match — Bk5(1):1299–1306). Show Runner Stick-Up, Exec Ronye.
- Post-Crash: Jean + Pablo run it as The Gallery / Wednesday Night Vogue — Bk5(1):7365–7378,
  Bk5(1):7470–7475.
- **GAP:** no GM; no championship named; Hollow Points / Fanatics are unnamed groups.

### 3.5 SHINOBI / Level 99 (Neon Olympus / The Island)

- Act I roster: "The 'Buffed' Elite, The Superstars" — groups only, no names (Bk5(1):1168).
  Manager/Champion: Shinobi; Exec: Kennedy (Bk5(1):1165, 1326).
- **GAP:** no enumerated Level 99 roster anywhere; no GM; championship is unnamed ("Champion:
  Shinobi", Bk5(1):1326 — title name never given).

### 3.6 The Core / BANNON / BUC — UNLOCKED and Core Unlocked

- Bk4 UNLOCKED roster: **never enumerated** (Bk4(1):304, "mix of former JPCW talent who
  defected" — unnamed). GM Cody; Owner/Champion Bannon; support Tyneshia Hall, Cain Elias
  (Bk4(1):206).
- Bk5 Core Unlocked (pirate feed) roster: Maime, Zero Point, Atlas Vance, "discarded refuse"
  (Bk5(1):1179); Ch. 11 adds Cody and "a handful of generic, low-level wrestlers"
  (Bk5(1):1207–1212). GM Cody (Bk5(1):292).
- **GAP:** no full Core roster; no Core championship name (Bannon is called "Owner/Champion"
  but no belt name is given for The Core — Bk4(1):8, 206).

### 3.7 IRONDOJO / Iron Directorate (post-Crash)

- Members: Kennedy (leader), Chainmail, Bash Brothers (Spike & Hammer), Krusha P —
  Bk5(1):6794 ("Kennedy recruits Chainmail and The Bash Brothers to form a new faction: The
  Iron Directorate"), Bk5(1):6884, Bk5(1):7261–7265 (Ch. 45 intro lineup).
- Weekly: MONDAY NIGHT IRON (§1.3). **GAP:** no GM named; no championship named.

### 3.8 HOLLYWOOD / The Gallery / Mainland (post-Crash)

- Weekly: WEDNESDAY NIGHT VOGUE (§1.3) — hosts Jean + Pablo; Stick-Up as ousted challenger.
- Bk6 Hollywood: no weekly show, no roster list, no GM. Named Mainland figures: President
  Ronald Slump, Stan Combs, General Vance, The Boulder, Agent Smith, Triple X, The Tycoon
  (per prior doc §4 Bk6 summary; re-verified only for the Slump/Cabinet lines in Bk6-pt2 —
  no new roster table was found in the Bk6 grep).
- **GAP:** no Hollywood weekly roster, no GM, no Hollywood championship.

### 3.9 LUCHA (El Jefe's Temple / Lucha Libre circuit)

- No weekly show name anywhere (searched "Lucha" + night/show — 0 weekly hits).
- Named luchadores: Rey Fuego, El Toro de Oro (Cast:100–101, Alliance/Lucha Libre); Sombra
  Negra (mercenary, Cast:105); Bk6 Temple arc: El Jefe (Bk6:637 "You want a shot at the
  champion? You have to earn it. Tonight. In my Temple."), The Vandal (holder of the Mayan
  Title Belt, Bk6:721), Vato and Razor (Temple tag match — per prior doc §4 Bk6; Vato/Razor
  also appear as NWC in Bk5-pt2).
- **GAP:** no Lucha weekly, no GM, no Lucha roster list, no Lucha championship (the Mayan
  Title Belt is a magical key, not a defended title — Bk6:961 "The Belt is not a title. It is
  a Key.").

### 3.10 RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING — no book presence at all

Bare-name grep across all 17 TXTs:

| Brand | Hits in the books | What the hits actually are |
|---|---|---|
| RISING (Rising Sun Circuit) | "Rising Sun" hits are Iida's finisher (The Rising Sun Driver) and a Bk6 chapter title ("The Shadow of the Rising Sun") — **not the promotion** | Bk5(1):5276; Bk6-pt2:966–967 |
| MAPLE (Maple Chain) | All "Maple" hits are Captain Unity's finisher (The Maple Leaf Missile) — **not the brand** | Bk3:316; Bk5(1):5785; Cast:26 |
| SANDLOT | **0 hits** in any book TXT | — |
| OCTAGON (Octagon League) | 1 hit: a flashback heading "The Octagon, 2012" — **a cage, not the league; no roster/show/GM** | Bk5(1):6093 |
| LEGACY (Legacy Territories) | "Legacy" hits are the generic word (e.g. "Chainlink legacy") — **not the promotion** | e.g. Bk4(1) (8 hits, all generic) |
| NETFED | **0 hits** in any book TXT | — |
| PROVING (Proving Ground) | "Proving Ground" hits are "The Sovereign Proving Ground (SPG)" — Kennedy's company concept in Bk2, **not the developmental brand** | Bk2:131–139 |
| AWE | 100+ hits, but **no weekly show name** (see §1.4) and no show roster (see §3.1) | Bk2:283 |

**These seven brands (RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING) have no weekly
show, no GM, and no roster in the books. They are arena-preset brands from the repo, not book
promotions.** (Consistent with the prior doc: Maple/Sandlot/NetFed/Proving have "no direct book
venue".)

### 3.11 Factions with named memberships but no weekly show (for Universe mode reference)

| Faction / team | Members as named | Citation |
|---|---|---|
| The Resistance (Bk5 War Games, THE CRASH) | Maime, Masato Iida, Jager, Karma (Tyneshia, "Queen"), Iron Tusk | Bk5(1):5498; alt. team Bk5(1):6079–6085 (Maime, Iida, Iron Tusk, Machine Tiger (Rebooted), Karma subbing for Jager) vs Team Dynasty: Shinobi, Kennedy, The Minotaur, Chainmail, The Vandal |
| The Sanctuary / Sephiroth hierarchy (Bk5-pt2) | Kether: Bannon; Chokmah/Binah: Cain & Vain Abel (Brothers of Brimstone); Gevurah: NWC (Toxin, Reiner, Vandal); Chesed: Sanctuary Guard (Jean, Jager); Malkuth: "The Roster" | Bk5-pt2:2305–2312 |
| Sephiroth Grand Prix Block A (Sanctuary) | Cain Elias, Vain Abel, Jager, Gorgon, Jean | Bk5-pt2:2735–2742 |
| Sephiroth Grand Prix Block B (NWC & Rogues) | Toxin, Vato, Big Cash, The Great Oni, Pablo (Rogue) | Bk5-pt2:2744–2750 |
| Team Nighter (vs Revolution) | Hall Nighter, Cain Elias, Vain Abel, Jean, Jager | Bk5-pt2:1810–1816 (entrance order) |
| Revolution (vs Team Nighter) | Triple X, Drake Vane, Pablo, Slump Jr., Krusha P | Bk5-pt2:1565 |
| War Games final cull (Bk4 Pt 2, Tower roof) | Alliance: Stick-Up, Cain Elias, Atlas Vance, Masato Iida, Agent Canuck; Police Faction: Captain Silas, Big Dawg Titus, Finn Mac, Astrid, Kiko Tanaka, Great White North; Masterpiece Remnants: The Surrealist, Magdalena (Kali); Gamers: Shinobi, Jager; Unseen 10 incl. "Hardcore" Harry, The Luchador Twins, Tank (Shackle IV) | Bk4-pt2:1557–1568 |
| The Masterpiece (Bk4 Labyrinth gatekeepers) | The Minotaur (Pablo), The Radiant Child, The Starry Knight, The Surrealist | Bk4-pt2:38–44 |
| The Noise (Bk5 Warlord Era) | Jager (leader) + unnamed techies/rebels; Machine Tiger 2.0 fights alongside them | Bk5(1):7247–7364 (Ch. 45; Jager's intrusion + Machine Tiger 2.0 vs Krusha P) |
| Straight Shooters (Bk5-pt2) | The Saint (leader) + "my boys" — **other members never named** | Bk5-pt2:5265 "My boys... The Straight Shooters..." |
| The Administration (Bk5-pt2) | President Ronald Slump, Kennedy, Triple X, Slump Jr., Drake Vane, Krusha P (Revolution overlap) | Bk5-pt2:1565; Bk5-pt2:2610 (Slump as Head of Sanitation — joke reassignment, not a roster) |
| The Coven (Bk5-pt2) | 40-man Rumble entrants; only Gorgon (#15) named in the grep | Bk5-pt2:2738 (Gorgon in Block A); prior doc §4 Bk5b "The Coven — 40-man Rumble entrants (Gorgon #15)" — **other 39 unnamed in the books as searched** |

## 4. Champions / titles the books DO name

### 4.1 AWE

| Title | Champion(s) in order | Citation |
|---|---|---|
| AWE World Heavyweight Championship | Bannon — original/undefeated champion (Book 1 retcon), stripped by Kennedy & Combs | Bk2:1861 "Bannon (as Solaris Justice/The Architect) was the undefeated AWE World Heavyweight Champion"; Bk2:1848 "stripped of the title by Edwin Kennedy and Stan Combs" |
| AWE World Heavyweight Championship | Zenith — champion in Book 1 (defends vs Cold Frost; Bannon inserted into a Triple Threat) | Bk1:2446 "The World Heavyweight Champion is currently scheduled to defend against … Cold Frost … We'll make it a Triple Threat"; Bk1:2468 "Champion Name: Zenith"; Bk1:2473 "Zenith, the World Heavyweight Champion" |
| AWE World Heavyweight Championship | The Executioner (Cain Elias) — installed as champion in Book 2 | Bk2:1849 "The New Champion: The Executioner (New Jack/Undertaker Hybrid)"; Bk2:1852 "The new AWE World Heavyweight Champion is an unstoppable force created by the system" |
| AWE World Heavyweight Championship | Bannon — regains it in the TLC Scaffold Match atop the Tower of Babel | Bk2:1928 "Winner and New Champion: Bannon (The Architect)"; Bk2:2021 (same); Bk2:2142 "Bannon slowly raised the AWE World Heavyweight Championship Belt" |
| AWE Tag Team Championship (name never given beyond "Tag Team Championship") | Marquis + The Guardian (also called Solari — see §5.7) | Bk1:133 "They win the Tag Team Championship"; Bk1:1327 "They had done it. They were the Tag Team Champions."; Bk1:411 "Solari forms the Tag Team with The Guardian" |
| World / IC / U.S. (mentioned only as a list) | Bannon demands "a single-elimination title match … World Heavyweight, Intercontinental, U.S. Championship. Any one of them." — no AWE IC or U.S. champion is ever named | Bk1:2442 |

### 4.2 JPCW — the only full title table in the books (Book 3)

Revised hierarchy (Bk3:66–72). **Note the in-book revision in §5.1** — the Ch. 4 decisions replace
two champions below.

| Championship | Champion (hierarchy table, Bk3 Ch. 1–2) | Citation |
|---|---|---|
| JPCW World Championship | Cain Elias (The Executioner) — beat Kenji Saito in Ch. 1 | Bk3:66 (table); Bk3:52 "Cain Elias defeats Kenji Saito to become the JPCW World Heavyweight Champion" |
| JPCW Intercontinental Championship | The Great White North (won vacant title vs Cold Frost vs Sombra Negra) | Bk3:67 (table); Bk3:128 "Finish: North wins via Pinfall after a Frostbite Driver on Frost" |
| JPCW Openweight Championship | Masato Iida (Silent Samurai) — beat Ryuji Tatsu | Bk3:68 (table); Bk3:130 "Iida wins via Pinfall after his Dharma Driver" |
| JPCW TV Championship | Captain Unity | Bk3:69 (table) |
| JPCW Cruiserweight Championship | Hikaru Arashi (The Storm) | Bk3:70 (table) |
| JPCW Tag Team Championships | The Shaolin Shadow & The Ghost of Lahore (retained vs Arashi & Saito) | Bk3:71 (table); Bk3:191 "retain the JPCW Tag Team Championships via Pinfall" |
| JPCW Women's Championship | Astrid "The Ice Maiden" (beat Lady Rhiannon) | Bk3:72 (table); Bk3:129 "Astrid wins via KO" |
| Pure Wrestling Cup | Presented by Saito on CIPHER — a cup/trophy, **not confirmed as a defended title** | Bk4(1):47 "Kenji Saito stood in the center of the JPCW ring, presenting the 'Pure Wrestling Cup.'" |

### 4.3 Later / other titles

| Title | Holder / note | Citation |
|---|---|---|
| Unified Title (JPCW World Title renamed) | Emperor Saito (Kenji Saito) holds it under the Dynasty in Bk5 | Bk5(1):6669 "He held up the JPCW World Title (now the Unified Title)"; Bk5(1):6807 "Emperor Saito (Kenji) sat at the table, polishing the Unified Title belt" |
| Level 99 championship (name never given) | Shinobi ("Champion: Shinobi") | Bk5(1):1326 |
| Mayan Title Belt | The Vandal — a magical belt/key, explicitly "not a title" as a championship | Bk6:330 "the Mayan Title Belt was last seen in the possession of The Vandal"; Bk6:721 "Around his waist is the Mayan Title Belt"; Bk6:961 "The Belt is not a title. It is a Key." |
| Bannon's "Crown" (Championship) | Bannon; Sephiroth Grand Prix determines the #1 contender (finals winner faces Bannon on Christmas Day) | Bk5-pt2:2733–2734 "A Round-Robin Tournament to determine the #1 Contender for Bannon's 'Crown' (Championship)" |
| Hall Nighter's titles | "creates titles that make no sense" as GM — **none named** | Bk5-pt2:1916 |
| "Pure Championship" (JPCW Shogunate) | Iida defends vs The Silver Blade in the Weekly Grind (no belt name beyond "Pure Championship Match") | Bk5(1):1318 "2. The Pure Championship Match" |

**No titles are named for:** NWC, Slaughterhouse/Stick-Up, Core Unlocked/The Core, Iron
Directorate, The Gallery/Vogue, Hollywood, Lucha, AWE beyond §4.1, or any of RISING / MAPLE /
SANDLOT / OCTAGON / LEGACY / NETFED / PROVING.

## 5. Contradictions, duplicates, and same person on two rosters

### 5.1 JPCW title changes inside Book 3 (in-book revision, later list wins chronologically)
- Openweight: hierarchy table says **Masato Iida** (Bk3:68, 130); Ch. 4 says Kennedy installs
  **Machine Tiger** as Openweight Champion (Bk3:205, 223, 243).
- Cruiserweight: hierarchy table says **Hikaru Arashi** (Bk3:70); Ch. 4 says Kennedy installs
  **Finn "The Priest" Mac** (Bk3:206, 225, 244; retains vs Arashi Bk3:321).
- These are sequential story beats (Kennedy seizing control of the decisions), not errors — but
  a Universe mode needs both states (pre-Ch. 4 vs post-Ch. 4), and the books never say whether
  Iida/Arashi lost the belts in matches or were stripped by decree.

### 5.2 Sunday show brand mapping — unresolved
- The books say SUNDAY NIGHT CORE UNLOCKED is **The Core's** pirate feed, run by Maime for
  Bannon (Bk5(1):1339–1342, 1172–1179). The prior repo doc maps it to brand **BUC**.
  BUC = "Bannon Underground Championship (Maime's 'Underground')" — arguably the same thing as
  The Core's underground feed, but the books never use the letters "BUC" for the show. **Owner
  call:** is the Sunday show BUC, BANNON (The Core), or both? This decides whether BANNON has
  a weekly (see §6 counts).

### 5.3 Show-name shortening in the 7-show list
- Book text: "FRIDAY NIGHT: JPCW SHOGUNATE" (Bk5(1):1308) vs 7-show list "FRIDAY NIGHT JPCW".
- Book text: "SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)" (Bk5(1):1339) vs 7-show list "SUNDAY
  NIGHT CORE UNLOCKED". Use the book's full names; the short forms are abbreviations, not
  separate shows.

### 5.4 UNLOCKED's day
- Premiere: "Wednesday Night, Premiere of UNLOCKED" (Bk4(1):302); blueprint: "UNLOCKED
  (Weekly)" with no day except the premiere (Bk4(1):204). But one later line reads "Friday
  Night. UNLOCKED." (Bk4(1):759) — possibly a special, a reschedule, or a continuity slip.
  Flagged, not resolved. (CIPHER is firmly Fridays, Bk4(1):36, 376, 615.)

### 5.5 Cast-file "41 characters" does not reconcile
- Cast file claims "CONFIRMED TOTAL ROSTER SIZE: 41 CHARACTERS" (Cast:106, 164) but its own tables
  repeat names across sections (Finxsse, Zenith, Cold Frost, Grixf, Machine Tiger, Chainmail,
  Tightrope appear in both the faction tables and the audit tables). A Universe roster built
  from the cast file must de-duplicate; the 41 is the file's claim, not a verified count.

### 5.6 NWC name drift
- "New World Covenant" (Bk5(1):1257) vs "New World Cult" (Bk5-pt2:2264, "This chapter
  solidifies the New World Cult (NWC)…"). Same initials, different expansion — flag for canon.

### 5.7 Tag-team partner naming (Book 1)
- The tag partner is called both "The Guardian" and "Solari" (Bk1:411 "Solari forms the Tag
  Team with The Guardian") — unclear whether these are two people or one person with two
  names. Flagged; do not merge without an owner call.

### 5.8 Same person on two (or three) rosters — timeline moves, not errors, but Universe mode must pick an era
| Person | Roster A | Roster B (and C) |
|---|---|---|
| Finxsse | AWE Asset (Cast:70) | NWC top earner (Bk5(1):1277–1281); later Core/Resistance ally (Bk4-pt2:2492; Bk5(1):5498-era) |
| Chainmail | AWE Asset (Cast:68) | NWC roster (Bk5(1):1144); Iron Directorate (Bk5(1):6794) |
| Stick-Up | JPCW/Corporate weapon (Cast:76) | Slaughterhouse leader (Bk5(1):1148); "Cult of Stick-Up" inside the NWC roster (Bk5(1):1144); War Games Alliance as "The Martyr" (Bk4-pt2:1557) |
| Machine Tiger | AWE Asset (Cast:67) | JPCW Openweight Champion (Bk3:205); Level 99 opponent "Machine Tiger 2.0" (Bk5(1):1330); fights with The Noise (Bk5(1):7247–7364); Resistance War Games team (Bk5(1):6079–6085) |
| Cassian Thorne | AWE New Star (Cast:61) | NWC roster as Manager (Bk5(1):1144) |
| Sombra Negra | Independent mercenary (Cast:105) | Wrestles on NWC's show vs Chainmail (Bk5(1):1283–1286) |
| Masato Iida | JPCW Veteran (Cast:78) | JPCW Shogunate manager (Bk5(1):1156); Resistance member (Bk5(1):5498); War Games Alliance (Bk4-pt2:1557) |
| Kenji Saito | JPCW Owner, "The Masterpiece" (Bk4(1):12–13) | "Puppet Owner" under Combs (Bk5(1):1175); "Emperor Saito" holding the Unified Title (Bk5(1):6669) |
| Cody Callahan | GM of UNLOCKED/Core (Bk4) | "GM of the underground sector" (Bk5(1):292); "Glitch Econ Manager" (Bk5 Ch. 11) — same person, three role labels |
| Mr. Zero Point | JPCW/Conspiracy Asset (Cast:77) | Core Unlocked roster (Bk5(1):1179) |
| The Minotaur / Pablo | Slaughterhouse beast (Bk5(1):1152) | Masterpiece gatekeeper (Bk4-pt2:38–44); Gallery co-host as "The Golden Bull/Calf" (Bk5(1):7365–7378); Revolution member (Bk5-pt2:1565); Grand Prix Block B rogue (Bk5-pt2:2744–2750) |
| Cain Elias | AWE/Corporate enforcer, JPCW World Champion (Bk3:52) | Core's Director of Structural Integrity (Bk4(1):9); Sanctuary Disciple / Brother of Brimstone (Bk5-pt2:2305–2312) |
| Vato | NWC (Bk5-pt2:2744) | Lucha Temple (Bk6:485 "Find The Vandal, Vato, and Razor") — same name both places; books never confirm or deny it is the same Vato |

### 5.9 Book 7
- No shows, GMs, rosters, or champions are named in Bk7 (259 lines; "roster" hits are generic:
  "built high Trust with the roster in the free-roam zones", Bk7:77; "the freed roster",
  Bk7:93). **GAP: everything for Book 7.**

## 6. Counts — the summary

**Weekly shows named in the books: 9**
UNLOCKED, CIPHER, MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW
SHOGUNATE, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON,
WEDNESDAY NIGHT VOGUE. (Plus 1 named PPV, JPCW: Zero Hour, and 1 unnamed AWE weekly broadcast.)

**Brands with a named weekly show: 7 of 17** (NWC, STICKUP, JPCW, SHINOBI, IRONDOJO,
HOLLYWOOD, and BUC-or-BANNON for the Sunday show — see §5.2; JPCW has two weeklies across eras,
CIPHER + SHOGUNATE).
**Brands with NO weekly show name in the books: 10 of 17** under the repo's brand mapping —
AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING. (If UNLOCKED
counts as BANNON's/The Core's weekly, as the books support, the gap is 9 — BANNON drops out
and the BUC-vs-BANNON mapping in §5.2 is the only open item. AWE, LUCHA, RISING, MAPLE,
SANDLOT, OCTAGON, LEGACY, NETFED, PROVING have no weekly under either reading.)

**Shows with a named General Manager: 1 of 9** (UNLOCKED — Cody Callahan). A second GM exists
(Hall Nighter) but is not attached to any named weekly show. The five Book-5 Act I shows have
Managers + Executive Liaisons, not GMs. **GMs still needed: 8 of 9 weeklies** (and a GM for
every one of the 10 gap brands, if/when they get weeklies).

**Rosters fully named: 0 of 17 brands.** Best cases, all partial:
- JPCW (Bk3 cast audit): 16 named + champions — the closest to complete, but it is a
  company audit, not a weekly-show participant list.
- NWC (Bk5): 4 named in Act I + 5 named in Pt 2 (partial overlap: Vandal; Finxsse/Chainmail/
  Thorne drop out of the Pt-2 list, Toxin/Vato/Big Cash/Oni/Reiner appear).
- Slaughterhouse: 3 groups + 2 named (Shackle III, Shackle IV).
- Core Unlocked: 3 named + unnamed "refuse"/jobbers.
- Level 99, JPCW Shogunate: groups only, zero individual names in Ch. 10.
- The Core (Bk4 UNLOCKED): roster never enumerated at all.
- LUCHA: 5 luchadores named across books, no roster list. AWE: 13 named via audit, no show roster.
- RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING: zero roster members named (two of
  them — Sandlot, NetFed — have zero hits of any kind in the books).

**Championships named, by brand:** AWE 2 (World Heavyweight, Tag — tag name never given);
JPCW 7 (World, IC, Openweight, TV, Cruiserweight, Tag, Women's) + Pure Wrestling Cup (trophy,
unconfirmed); Unified Title (Bk5, Saito); Level 99 title (unnamed, Shinobi); Mayan Title Belt
(not a defended title); Bannon's "Crown". **Titles still needed (no title named): NWC,
Slaughterhouse, Core/The Core, Iron, Vogue/Gallery, Hollywood, Lucha, and all 7 zero-presence
brands.**

**Gaps remaining (owner decisions, not book facts):**
1. Weekly show names for 10 brands (9 if BANNON takes UNLOCKED) — AWE, LUCHA, RISING, MAPLE,
   SANDLOT, OCTAGON, LEGACY, NETFED, PROVING (+ BANNON, mapping-dependent).
2. GMs for 8 of 9 named weeklies + all gap brands.
3. Complete rosters for all 17 brands (0 complete today); the books give factions and
   groups, not participant lists, for most shows.
4. Championships for 11+ brands/shows with no named title.
5. Canon calls in §5: BUC-vs-BANNON Sunday mapping (§5.2), UNLOCKED's day (§5.4), NWC
   Covenant-vs-Cult (§5.6), Solari-vs-Guardian (§5.7), era-pinning for every multi-roster
   person (§5.8 — a Universe roster must pick Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2
   as its snapshot, because the books move people between shows).
6. Book 7: everything (no shows/GMs/rosters/champions in its 259 lines).

## 7. What was searched and NOT found (so the parent lane does not re-search it)

- No "General Manager" for NWC, Slaughterhouse, JPCW Shogunate, Level 99, Iron, Vogue, CIPHER,
  AWE, Lucha, or any gap brand — full-text `general manager` / `GM` grep across all 17 TXTs
  returns only Cody, Hall Nighter, Kennedy's refused offer, and Book 1's unnamed GM (§2).
- No weekly show name for AWE, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED,
  PROVING — brand + night/show proximity grep, plus bare-name grep (§3.10).
- No "Tuesday Night" or "Thursday Night" weekly show anywhere.
- No MITB briefcase, no divisions, no power rankings in the books (those are 2K26 structures,
  not book facts — nothing to cite).
- No roster, GM, or show in Bk7; no roster/GM/show in the world-builder file or the Claude
  feedback file.
