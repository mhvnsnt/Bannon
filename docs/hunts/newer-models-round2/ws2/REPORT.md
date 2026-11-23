# WS2 — Deeper Free Search: Report

**Workstream 2 of the round-2 newer-models hunt. Date: 2026-11-22.**
**Scope:** (a) Patreon-gated Misawa + Perry Saturn 2K26 — find a free version anywhere;
(b) Black Tiger full character model — any version, any 2K title;
(c) the 112 "nothing newer" names from round 1.
**Companion file:** `deeper-search.csv` (115 rows: 3 priority targets + the 112).

## Bottom line

**Zero new free models found.** Mars's pushback was fair — round 1 only checked PWM
plus a spot-check — but the wider search confirms round 1's verdict almost everywhere:

- **Misawa: no free 2K model exists.** Still Patreon-gated everywhere it exists as a PC mod.
- **Saturn 2K26: no free version exists.** The free 2K23 (tkn57) was already in hand from round 1.
- **Black Tiger: no free full model exists.** Mask-only only.
- **The 112: 0 free character mods on PWM (re-checked all 112 via the API today) and
  nothing in any wider source.** The pattern is uniform: Fire Pro (2D), CAWs (not mod files),
  TEW data, or the KoC-era games themselves.

What the wider search DID turn up:

1. **A real extraction lead for 16 names:** Wrestle Kingdom 1 + 2 (Yuke's PS2/Xbox 360)
   have 3D models of 16 of our names in their game files — PS2-era Yuke's quality, above
   KoC2 but below 2K19+. No downloadable file exists; it's an ISO-extraction job for the
   full-pull lane.
2. **A Patreon-gated watch list** (Misawa, Saturn 2K26, Corino 2K26, Akiyama HCTP) —
   if any of these authors ever release free, they're the first to re-check.
3. **Discord leads** — TRIBUTE (26.5k members, "exclusive mods only released in the
   server") is the one place a free model could exist that no web search can see.
4. **Bonus for the new-expansion lane:** free PWM character mods found for **Mil Muertes**
   (2K19, Refat), **Suicide** (2K19 2-attire pack), and **John Morrison** (2K19–2K25, several
   versions). Drago: no character mod found. See Appendix B.

## Method

- **PWM API re-check of all 112 names** (2026-11-22, saved in
  `searches/pwm_112_recheck_2026-11-22.txt`): 106 names returned 0 items; 6 returned
  items, all non-character or false positives (see §112 below).
- **PWM alias re-check** (`searches/pwm_alias_2026-11-22.txt`): Yoshi Tatsu (1 info item),
  Bart Gunn / Togi Makabe / Taichi / Tiger Mask II / Black Tiger II / Maunakea Mossman /
  Yoshitatsu (0 items), Stan Hansen (2 info lists), Misawa (2 GFX items), Saturn (see §Saturn),
  Black Tiger (mask-only + a Pokémon false positive).
- **Web search in grouped batches** across GameBanana, Nexus Mods, SmackTalks, Reddit
  r/WWEGames, YouTube mod showcases, ModDB, Sketchfab / CGTrader / Cults3D, Steam Workshop,
  Instagram/Facebook showcases, and general web. Every 112 name was covered either
  individually (all the plausible ones) or in a grouped batch with its peers.
- **Non-2K games checked:** Wrestle Kingdom 1/2, Toukon Retsuden 4, King of Colosseum
  Red/Green, Legends of Wrestling II, EA Sports MMA / UFC 2 / UFC 6, AEW: Fight Forever
  (Nexus), Wrestling Empire (Steam Workshop), Fire Pro (2D — excluded by rule), N64 AKI
  games + hacks (same quality class as VPW2 — recorded, never counted as upgrades).

## The CAW distinction (read this before disputing any verdict)

A **CAW (Community Creation)** is in-game creation-suite data: a face/body built from the
game's own parts, saved to 2K's servers, downloadable only inside the game on console/PC.
It is **not** a PC mod file — Bannon's converter needs baseModel.mcd / attire pac files,
and a CAW provides neither. Many of our names (Hansen, Misawa, Ishii, Taue, Tenryu) have
good CAWs. None of them count as a model find. Where a CAW exists it is recorded in the
CSV as a lead, never as a win.

## Priority target verdicts

### Mitsuharu Misawa — NO FREE 2K MODEL

| Source | What exists | Free? |
|---|---|---|
| Discovery, 2K25 (patreon.com/dotdiscovery, Discord download) | Full mod | **Patreon** |
| BANTAM, 2K23 (patreon.com/banbantam2k) | Full mod | **Patreon** |
| Ryukuuma (old WWE games) | Full mod | **Patreon** |
| MassiveFiendUlt / Yuichiro, 2K26 Community Creation (Facebook 2026-06-13) | CAW | Free, but a CAW |
| HHC Xbox CAWs (SmackTalks), ThaCleana PS4 CAWs (2017) | CAWs | Free, but CAWs |
| PWM (ids 12476, 10189) | Titantron + custom GFX only | N/A |
| Steam Workshop | Fire Pro 2D edits | Excluded |
| Cults3D "Mitsuhara Misawa (without Facedetails)" | 3D-print template | Not a game model |
| **Wrestle Kingdom 1 (PS2/X360, Yuke's, 2005–06)** | **3D model in game files** | **Extraction lead** |

Also appears in the Scribd "WWE 2K19 CAW Slot Roster List" (slot 477) — one user's
personal CAW install, not a downloadable file.

### Perry Saturn — FREE 2K23 IN HAND; FREE 2K26 DOES NOT EXIST

- **2K26:** MrHumphrey's Saturn is Patreon (Instagram 2026-10-07). MrHumphrey also did a
  2K25 Saturn (WWE2K GFX Patreon post). Sehara Gaming showcased a 2K26 Saturn 2026-11-19 —
  almost certainly MrHumphrey's mod or a CAW; no free download link found.
- **2K23:** tkn57, PWM id 9709 — **free, already in hand from round 1.**
- **2K22:** tkn57, PWM id 7710 — free, older, **deliberately not downloaded** (workspace
  is at its logical disk quota; it adds nothing over the 2K23).
- **2K19:** High-A-Licious, PWM id 5034 — free, older, same reasoning.

Verdict recorded as found-free=Y in the CSV because a free Saturn in a 2K title exists
and is in hand — but the 2K26-specific ask is a **no**.

### Black Tiger — NO FREE FULL MODEL

- Only free artifact: Dimma's 2K19 **mask-only** mod (PWM id 8965), already in hand.
- GameVolt Patreon "Black Tiger II" (~2020, masks + tights + jacket + cape) — gated.
- PWM search also returns a Pokémon false positive (id 13664).
- Build-route note: Eddie Guerrero played Black Tiger II in 1993–94, which is why the
  red-scorpion build on the 2K26 stock model is the right call — it stands.

## The 112

**PWM API re-check (2026-11-22), all 112 names: 0 free character mods.**

- 106 names: zero PWM items at all.
- 6 names with items, all false positives or non-character:
  - **Josh Barnett** — 1 non-character item.
  - **Kaiser** — 4 "character" hits are WWE's Ludwig Kaiser / Marcel Barthel
    (ids 13429, 12548, 9595) + a Rey Mysterio pack (8026). Not this wrestler.
  - **Scorpio** — 4 "character" hits are author-name matches: ScorPioNIXX's Gargano /
    Dragunov / Nakamura / Ricochet 2K23 ports (ids 10585/10584/10582/10292).
    Round 1 checked "2 Cold Scorpio": 0 items.
  - **Stan Hansen** — 2 info-list items only.
  - **Steve Corino** — 1 non-character item. (His 2K26 mod is MrHumphrey Patreon —
    Instagram 2026-09-11. New find this workstream.)
  - **Tomohiro Ishii** — 4 non-character items.

**Wider web search:** the same story for every name, in every batch. What exists for
these wrestlers online is: Fire Pro edits (2D), CAWs, TEW data files, N64 AKI hacks
(same ~800-tri class as VPW2 — not newer), and the KoC Red/Green games themselves
(same Yuke's PS2 generation as KoC2 — not newer). No 2K PC mod file for any of the 112
was found on GameBanana (no 2K character mods at all), Nexus Mods (2K16/23/24 sections
are small, no character mods for our names), SmackTalks (CAW threads only for our names;
the 2K19 PC mod section is WWE-focused), Reddit r/WWEGames (no mod-download threads for
our names), YouTube (showcases are CAWs or Patreon mods), ModDB (2K19 section is gameplay
mods only, e.g. Intergender Matches), Sketchfab / CGTrader / Cults3D (generic wrestlers,
sumo, LJN-style print figures — no likeness game models), or Wrestling Empire's Steam
Workshop (param/texture edits on generic blocky bodies, far below KoC2 quality).

**Per-name detail is in `deeper-search.csv`** (notes column). Names with something more
than the generic "nothing" are called out in the sections below.

## Extraction lead: Wrestle Kingdom 1 + 2 (16 names)

Yuke's PS2/Xbox 360 games. PS2-era quality — above KoC2 (~3,374 tris), below 2K19+.
No downloadable model files exist; this is an ISO-extraction job for the full-pull lane,
same class of work as the 2K26 full pull.

| Game | Names in game files |
|---|---|
| **Wrestle Kingdom 1** (2005–06) | Mitsuharu Misawa, Jun Akiyama, Akira Taue, Arashi, Taiyo Kea, Manabu Nakanishi, Minoru Tanaka, Wataru Inoue, Genichiro Tenryu, Kazunari Murakami, Osamu Nishimura |
| **Wrestle Kingdom 2** (2007, adds) | Naofumi Yamamoto, Masanobu Fuchi, Stan Hansen, Hiroshi Hase (hidden/unlockable), Super Strong Machine (hidden) |

15 of the 16 are in the 112 (Misawa is the separate priority target). Tenryu appears in
both games. This is the single most valuable thing this workstream found: it converts 15
"nothing newer" names into "newer model exists, needs extraction."

**Other non-2K 3D leads (single names):**
- **Josh Barnett** — 3D model in EA Sports MMA (PS3/X360, 2010), EA Sports UFC 2 (2016),
  and EA UFC 6 PRIDE expansion (per Sherdog forum 2026-11-15). Console extraction needed.
- **Toukon Retsuden 4** (Dreamcast/arcade, Yuke's, 1999) has Shiro Koshinaka, Kengo Kimura,
  El Samurai, Masa Saito (hidden) — 1999 quality, **below** KoC2. Not an upgrade; recorded
  for completeness.
- **King of Colosseum Green** (2003) has Daisuke Ikeda, Masayuki Naruse, Mitsuya Nagai,
  Hideki Hosaka, Shigeo Okumura, Tomoaki Honma, Kazushi Miyamoto, Takuma Sano — same
  generation as KoC2. Not an upgrade.
- **Legends of Wrestling II** (Acclaim, 2002): Wikipedia carries no roster table; the
  roster is US WWF/WCW legends (Hogan, Andre, Sammartino, Piper, Steiner, Hart, Lawler,
  Guerrero per the cover text). No evidence any of the 112 is in it; not pursued further —
  even a hit would be 2002 Acclaim quality.
- **N64 AKI hacks** (REVENJI, WWF vs. the World v2.5, SUMMIT, No Mercy NJPW mods) cover
  Taue, Hase, Ishii and others at N64 quality — same class as the VPW2 source, not newer.
- **Zen-Nippon Pro Wrestling Featuring Virtua** (Saturn/arcade, 1997) has Misawa/Kobashi —
  below KoC2 quality. **SmackDown 2 "Inspired Patch"** (PS1 mod) has Inoki/Hansen/Misawa/
  Kobashi at PS1 quality.

## Patreon-gated watch list

These exist as PC mods but are paywalled. If any author ever releases free, re-check first:

| Wrestler | Mod | Author / source |
|---|---|---|
| Mitsuharu Misawa | 2K25 | Discovery (patreon.com/dotdiscovery) |
| Mitsuharu Misawa | 2K23 | BANTAM (patreon.com/banbantam2k) |
| Mitsuharu Misawa | old WWE games | Ryukuuma |
| Perry Saturn | 2K26 (and 2K25) | MrHumphrey |
| Steve Corino | 2K26 | MrHumphrey (Instagram 2026-09-11) |
| Jun Akiyama | HCTP | Ryukuuma |
| Black Tiger II | masks + tights + jacket + cape (~2020) | GameVolt |
| Toshiaki Kawada | 2K19 (Dec 2022, "31 days early for members") | Refat — moot, Dimma's free 2K19 is in hand |

Note: Refat's SmackTalks thread (topic 73859) is the public face of his Patreon-first
releases; community members there note most of his mods were "already paid by community
members" and ask for PWM releases — worth watching, not worth paying for.

## Discord leads (cannot join — no live browser)

Recorded for the parent/coordinator; these are the only places a free model could exist
that web search cannot see:

| Server | Invite / listing | Why it matters |
|---|---|---|
| **TRIBUTE** (official 2K modding-tools community) | discord.gg/tributemodding — 26,545 members | "Exclusive Mods Only Released in the Server!" — top lead |
| PWM Discord | prowrestlingmods.io/discord | The PWM community itself |
| Legends of Modding | disboard.org/server/614792638146674688 | Tapatalk forum, contribution-gated access |
| Discovery Discord | via patreon.com/dotdiscovery | Misawa 2K25 source (gated) |
| MrCreeperHD Discord | — | HCTP moves in 2K26 |
| Modding Zone (AEW:FF) | discord.gg/quA97jnJwz | AEW:FF modding |
| Fire Pro Discord | discord.gg/v8H4xEtcBu | 2D only |
| Old Skool Reunion | discord.gg/vHR6e5V | N64 AKI mods |
| Hardcore V_G | discord.com/invite/vU5bmh5Z | CAWs |

## Scribd 2K19 CAW slot-list cross-ref

The "WWE 2K19 CAW Slot Roster List" (Scribd, fetched in full) is one user's personal
install of ~900 CAW slots. Overlap with our scope: **Tomohiro Ishii (slot 01)**,
**Mitsuharu Misawa (slot 477)**, Minoru Suzuki (slot 629 — not in the 112; his free 2K19
mod is already known, download failed on MEGA EBLOCKED in round 1). Also of note for
other lanes: Mil Muertes (slot 03), Mike Awesome (750), Keiji Muto (755), Kenta Kobashi
(413), Masato Tanaka (804), Jushin Liger (919). These are CAWs, not mod files.

## Downloads

**None.** No new free model was found, so there was nothing to download. The only free
files surfaced were redundant older Saturns (2K22, 2K19), deliberately skipped: the 2K23
is already in hand and the workspace is at its logical disk quota (~145G apparent vs a
~143G quota). No manifest file was written — there is nothing to manifest. (If the
coordinator wants the older Saturns anyway, they're PWM ids 7710 and 5034.)

## Out of scope / noted, not searched as targets

- **Inoki and Brody** were named in the task statement but are **not in the 209-row
  roster/CSV** — out of scope for the 112. (Brody appears in Fire Pro Returns' renamed
  roster; Inoki in the same, plus the SmackDown 2 PS1 patch. Neither has a 2K mod found.)
- **The Predator** (round 1: unverified, PWM id 4191 by CaW Life, 2K19, no preview;
  author makes Mortal Kombat characters — most likely the movie alien, not the wrestler).
  Not in the 112; round 1's call stands.
- **Minoru Suzuki** (round 1: free 2K19 found, download failed MEGA EBLOCKED; retry
  driver at `~/workspace/joemashups-pull/hunt-older-download.sh`). Not in the 112.

## Appendix A — sources checked (summary)

PWM API (full re-check of all 112 + aliases + priority targets); GameBanana; Nexus Mods
(2K16/2K23/2K24 + AEW: Fight Forever, incl. the "AEW Fight Forever Remaster Project"
mod 818 by Idoser — full roster read, none of the 112); SmackTalks (2K19 mod + CAW
sections, incl. Refat's thread topic 73859, Mr.AG's CAW thread, Maze's mods, FKR mods);
Reddit r/WWEGames; YouTube (BamBam's Universe, Sehara Gaming, Wearmob Games, HWA);
ModDB; 2kmodz.com (hash-URL file host, not name-indexed); Sketchfab; CGTrader; Cults3D;
Steam Workshop (Fire Pro + Wrestling Empire); Instagram/Facebook showcases; Scribd slot
list; Wikipedia (Legends of Wrestling II); GameFAQs; Giant Bomb; The SmackDown Hotel;
TEW/Fire Pro community sites (Grey Dog Software forum, videogamestart.us).

## Appendix B — new-roster-expansion finds (for the sibling lane)

Mars's 2026-11-22 ~09:53 expansion (Manik + Suicide as one character, Drago, Mil Muertes
+ Ricky Banderas, John Morrison) is hunted by another lane, but a PWM check run for
cross-reference found:

| Name | PWM result (2026-11-22) |
|---|---|
| **Mil Muertes** | **FREE 2K19 character mod: "WWE 2K19 Mod Pack" by rahmanrefat16 (Refat), id 9601, 2023-05-25.** (It's a pack — verify contents on download.) Also GFX id 8817 (RhapsoTheSeer). Refat's SmackTalks thread lists Mil Muertes among his releases. |
| **Suicide** | **FREE 2K19 character: "Suicide 2 Attire Pack" by MopeLovesAsians, id 1357, 2020-04-10.** Also Reave's 2K23 Character Pack 1 (id 9363) and 2K22 Character Pack 2 (id 7089) matched "Suicide" — verify pack contents. GFX for 2K19/24/25 by RhapsoTheSeer / BMT. |
| **Manik** | No character mod — only GFX (Suicide TNA GFX, RhapsoTheSeer, id 8693). |
| **Drago** | No character mod — all 10 PWM hits are false positives (Dragon Ball Z characters, Dragon Lee, Ultimo Dragon, Super Dragon, RVD "Red Dragon" attire). The Extreme Invitational Pack (id 14597, JackCrimsonCAWs, 2K26) matched "Drago" — contents unverified, worth a look by the expansion lane. |
| **John Morrison** | Well covered, all free character mods: 2K25 port by Rhaziel (id 13412), 2K25 '09 by NicolasSync (id 13171), 2K24 by Foltzyyy (id 11235), 2K23 port by JJ2001 (id 9225), 2K19 '21 by Joe (id 2914), plus Johnny Elite AEW Debut 2K22 by Jebuscrisps (id 6587). |
| **Ricky Banderas** | Not checked (unmasked identity of Mil Muertes — flag for the expansion lane). |

Saved output: `searches/pwm_new_expansion_2026-11-22.txt`.

## Files in this workdir

- `deeper-search.csv` — 115 rows (3 targets + 112), one row per name searched.
- `gen_csv.py` — generator script (re-derives the CSV from the round-1 CSV + the notes map).
- `searches/pwm_112_recheck_2026-11-22.txt` — full PWM re-check output, all 112.
- `searches/pwm_alias_2026-11-22.txt` — alias re-check output.
- `searches/pwm_new_expansion_2026-11-22.txt` — Appendix B PWM output.
- `searches/nothing112_2026-11-22.txt` — the exact 112-name list.
