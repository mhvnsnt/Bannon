# Bannon Model Count — OFFICIAL number + missing list (names)

**Snapshot:** 2026-11-21 ~17:35 EST · **Branch:** `muse/web-upgrade` head `87b5a42a` (after PR #222 merged ~17:30)
**Method:** re-derived from the live tree, not from memory — `CHAR_MODEL_DEFAULTS` in `BANNON_v150.src.html` (93 keys, every value a real `.glb`), `src/data/model_sources.json` (77 keys, all inside the 93), and the canon→model alias map (`src/modules/canon_model_alias.js`, 23 rows). A character "has a model" if its own key has a wired real GLB default, or its alias target does. **This method reproduces the PR #232 audit (09:36) exactly** — 46/59 roster, 54/127 movesets — so the baseline is verified, and the deltas below are the only change.
**Open PRs verified on origin** via each PR's file list (GLB paths confirmed present).

> **Caveat:** the merge coordinator is merging the queue RIGHT NOW, so the "on web-upgrade" number moves as PRs land. The "open PRs" column is the buffer — add the two columns for the true total. The Titan split (Mars ~17:25) and the canon merge audit may re-split a few characters (Aerialist, Melissa/Chyna, Mangle/Funk, Cain/New Jack) — counts assume current mappings.

## The official number

| Population | Total | Real model ON web-upgrade | Real model IN OPEN PRs | Still procedural-only |
|---|---:|---:|---:|---:|
| **Distinct characters with real models** | — | **93** | **+25** | — |
| 59 roster (book roster) | 59 | 46 | +1 (Sombra Negra) | **11** (+1 needs none) |
| 127 moveset keys (playable roster) | 127 | 54 | +9 | **64** |
| Union of roster + moveset keys | 151 | 70 | +9 | **72** |
| 481 canon names | 481 | 8 convertible source · 127 low-poly only · 344 undecodable · 2 no model anywhere | — | 471 need an upgrade or a decode |

**Headline: 93 characters have real models on web-upgrade right now; 25 more are in open PRs (118 total once they merge). 72 characters in the playable populations still only have a procedural 3JS model.**

## Who has a model in open PRs (25 — verified GLBs on origin)

**9 of the 127 moveset keys:** Sombra Negra (Damian Priest, #259), Mokk Gnarly (Matt Hardy, #259), The Matador (Penta, #259), Jett Gnarly (Jeff Hardy, #262), Luna Gnarly (Lita, #262), The Dogg (Road Dogg, #262), Melissa Kennedy (Stephanie, #262), Locomotive (Matt Bloom, #269), Kray-Z (Jay-Z graft, #276).

**16 NEW characters (not in the 59/127):** Sam Kennedy (Shane McMahon, #259 + #265), Animal (Road Warrior Animal, #259), Abyss (#259 — own character per the Titan split), Great Khali (#259 — own character per the Titan split), Chyna (#259 — own character, canon name TBD), Gorgon (Viscera/Big Daddy V/Mabel, #251), Jack Crippler (Chris Benoit, #251), Miz '26 (new character, name TBD, #251 — NOT the default; '09 is default per Mars ~17:20), Funk (Terry Funk, #251), Big LG (Luke Gallows, #251), Maroon (Farooq, #251), Secretary of Defense (Bradshaw, #251), Hitman (Bret Hart, #265), Bill Dozer (Goldberg, #265), Razor (Edge, #265), Ronye (#239 + #276).

Also in #259: Ospreay ×4 GLBs (the Aerialist already has a model via Ricochet; Ospreay as a separate character depends on the canon audit split) and Muta (extra attire for Kiko Tanaka, who already has a model).

## THE MISSING LIST — everyone still procedural-only (72, by name)

### Roster 59 — 11 still need a model (+1 needs none)

| # | Name | What they are | Route |
|---|---|---|---|
| 1 | Cierra | Original — no real-person basis | Make (Tripo3D / Daz / body-morph) |
| 2 | Marquis | Original ("The Administrator", boss) | Make |
| 3 | Nexus Prime | Original | Make |
| 4 | MDickie Legend | Original (MDickie tribute) | Make |
| 5 | The Chairman (Vince M) | Game-only manager, zero book hits | Find — a Vince McMahon mod would fill him (stock audit first) |
| 6 | Brisk CJ | Original | Make |
| 7 | Blue P6 | Original | Make |
| 8 | Red Cloud | Book match 481 #147 Nakota (KoC2 undecodable) | KoC2 decoder or make |
| 9 | Cassian Thorne | Core book character (The Golden Ratio). Original | Make |
| 10 | Solaris Justice | Bannon variant (gold/solar palette) — same person as Bannon | Palette/attire build, not a new hunt |
| 11 | Karma | Original | Make |
| — | Crash Dummy (Training Dummy) | Test prop — procedural is its nature | NO MODEL NEEDED unless Mars says otherwise |

### Moveset 127 — 64 still need a model

**Real wrestlers (find first — game/mod/stock):**

| # | Name | Real person / basis | Known state |
|---|---|---|---|
| 1 | Ass Man Billy | Billy Gunn | Mod DEAD (empty Mega shell). STOCK: in 2K26 stock roster, slot 317 — stock pull |
| 2 | Crux | Christian | No file on disk, no wave. AEW — likely mod hunt; stock audit first |
| 3 | The Phoenix | Rey Fenix | STOCK-BLOCKED: model verified NOT in any accessible 2K26 file; lives in the missing Tier 4 CAKs (FitGirl). Entrance/pyro/portrait exist |
| 4 | X-Kid | X-Pac | Mod DEAD (6-pack Mega, 37 empty folders). Stock status TBD |
| 5 | Captain Unity | D'Lo Brown (canon #205) | No Mercy model IN REPO (MEDIUM tier) + real 2K26 moves pinned. Stock check + upgrade |
| 6 | Chainmail | Atsushi Onita (canon #3) | VPW2 model IN REPO (LOW tier) — upgrade path |
| 7 | Cold Frost | Hiroshi Hase (canon #27) | VPW2 model IN REPO (LOW tier) — upgrade path |
| 8 | Grixf | Jinsei Shinzaki (canon #4) | VPW2 model IN REPO (LOW tier) — upgrade path |
| 9 | Machine Tiger | Toshiaki Kawada (canon #20) | VPW2 model IN REPO (LOW tier) — upgrade path |
| 10 | Agent Canuck | Gedo (canon #325) | KoC2 present but UNDECODABLE — decoder or mod hunt |
| 11 | Chief Red Cloud | Eiji Nakota (canon #147) | KoC2 present but UNDECODABLE — decoder or make |
| 12 | Iron Tusk | Road Warrior Hawk? (Mars's call — DO NOT HUNT until confirmed) / canon #140 says Iron Blaster | BLOCKED on Mars's ruling |

**Real celebrities (find first — GTA/mod/model sites):**

| # | Name | Real person | Known state |
|---|---|---|---|
| 13 | Ronald Slump | Donald Trump | GTA Trump Pack EXISTS but NOT downloaded (browser-only) |
| 14 | Club God | BeatKing | No model, no hunt. Previously reported "no model anywhere" — RE-VERIFY with a fresh search |
| 15 | Krusha P | Pusha T | No model, no hunt. Previously reported "no model anywhere" — RE-VERIFY |
| 16 | Pretty Flacko | ASAP Rocky | No model, no hunt. Previously reported "no model anywhere" — RE-VERIFY |
| 17 | Prince | Lil Keed | No model, no hunt. Previously reported "no model anywhere" — RE-VERIFY |
| 18 | Slime | Young Thug | No model, no hunt. Previously reported "no model anywhere" — RE-VERIFY |
| 19 | The Bad Gal | Rihanna | No model, no hunt |

**Blocked on Mars's ruling (do NOT hunt — note only):**

| # | Name | Why blocked |
|---|---|---|
| 20 | Air Jordan | Uncertain — same character as Shackle III ("Air" Jordan). Mars rules |
| 21 | Kid Glide | Uncertain — on-screen in Book 4 (dies as a human shield). No real-person basis. Mars rules |
| 22 | The Cubist | Uncertain — separate character (blocky monster, Masterpiece 2.0). No person basis. Mars rules |
| 23 | The Vandal | Uncertain — Hogan echo (Book 6: "sounds like Hollywood Hogan in 1998") mixed with street-slang/hip-hop register. Mars rules |
| 24 | Zenith | Uncertain — Book 1 World Champion, Misawa finisher (Emerald Flowsion). Misawa → Emerald Ace confirmation pending. Mars rules |
| 25 | Hammer | Kobashi → The Hammer confirmation pending. Mars rules |

**Book originals (make first — Tripo3D / Daz / body-morph; placeholder fallback only):**

Astrid, Auditor Prime, Auditor Second, Akon Warrior, Celtic Fury, Chip, Dice, Finance Demon, General Vance, Ghost of Lahore, Great White North, Hardcore Harry, Heath Broker, Hikaru Arashi, John Ford, Kenji Saito, Lady Rhiannon, Lion of Punjab, Luchador Relampago, Luchador Trueno, Masato Iida, Mr. Zero Point, Raja Ascendant, Razor Gnarly, Rey Fuego, Ryuji Tatsu, Shaolin Shadow, Slick Willy, Spike, Tank Shackle, The Repetition, The Thinker, The Velocity, Tightrope, Yorkshire Grit — plus Cassian Thorne, Karma, Red Cloud, Solaris Justice (listed in the roster section above; they are in both populations).

Count check: 12 wrestlers + 7 celebs + 6 blocked + 39 originals (35 moveset-only + 4 shared with the roster) = 64. ✓

## In the pipeline (on disk, NOT counted — not converted yet)

- **NXT hunt wave 3i (running):** Husky Harris, Ryback + Skip Sheffield, early NXT versions, Bray versions not in 2K26 stock + Bray '18, Luke Harper + Brodie Lee, Trevor Lee.
- **Refresh mods on disk (pwm-free/):** Big Boss Man, Boogeyman '05, Vader RAW '12, Eddie Guerrero '04 — conversion wave queued.
- **Spotted mods (arcade-side):** Matt Hardy V1, Matt Hardy TNA '26, Hollywood Hogan Halloween Havoc '98, Mark Henry (2K24 replacement — the NOD source was dead).
- **Rhino mod hunt** — the one of "the four" NOT in 2K26 stock (queued).

## The 481 canon (for context)

8 with a convertible source (HIGH 4 + MEDIUM 4), 127 low-poly only (VPW2/KoC2), 344 undecodable (KoC2), 2 with no model anywhere. 471 need an upgrade or a decode. The 2K-mod stream (waves 3a–3h) bypasses the KoC2/VPW2 decode problem for real-person-based canon characters — every wave conversion shrinks the undecodable pile from the other side. The KoC2 decoder is the long-term unlock for the 344.

## Sources (all in this workdir)

- `count_webupgrade.json` — the web-upgrade derivation (93 defaults, alias map, roster/moveset splits).
- `count_final.json` — final missing lists after open PRs.
- `wired.json` — CHAR_MODEL_DEFAULTS keys + alias map.
- `links_481.json` — the 8 missing keys with 481 book-match identities.
- `model_sources_webupgrade_2026-11-21.json` — model_sources.json at head 87b5a42a.

---

## Addendum — corrections from the hunt (2026-11-21 ~18:45 EST)

The snapshot above stands as taken at 17:35. The hunt batches corrected five of its claims:

1. **Stock is NOT in hand for anyone.** Where COUNT.md says "stock pull" (e.g. Billy Gunn), that meant
   roster coverage only. The stock audit's own doc states ALL 43 stock charIds are NOT-LOCATED — no
   `.mcd` is in any catalog held. Mod routes are the fastest real path; stock is the later upgrade via
   FitGirl Tier 4 CAKs.
2. **D'Lo Brown IS in 2K26 stock** (char 1328 `DLO_BROWN`, moveset + titantron) — the stock check is
   answered: yes, but `.mcd` not located. His 2K25 3-attire mod (Drive verified alive) is the fast route.
3. **Gedo / Hase / Kawada are NOT undecodable anymore** — rigged KoC2 GLBs exist (55 joints, verified
   valid). Same staleness applies to the D1/D2 KoC2 GLB sources (Nakajima, Inoue, Tenryu, Nakamura,
   Hashimoto, Jamal, Khan, Nakanishi, Sasaki, Fugo).
4. **The "No Mercy model IN REPO" claim for D'Lo is unproven at part level** — no D'Lo label in the
   mesh-pool index; his parts (if present) sit unidentified among 2,421 unlabeled entries. Do not cite
   it as a usable model. (Moot now given the 2K25 mod.)
5. **X-Pac has live mods after all** — the prior lane's "dead" verdict covered only the 6-pack; the
   "Syxx" search finds 4 live mods. **Billy Gunn's 2K22 mod is confirmed dead** (Mega JSON re-verified:
   folders only, 0 files) — the Grix 2K19 AEW mod is the live lead.
6. **KoC2 proportion defect — FIXED ~18:44.** The small-head/squash Mars flagged on Nakamura (~18:09)
   was a render-driver bug (`face_height()` counted ~0.55 units of neck stub as head), not a model
   defect — all 155 KoC2 GLBs fixed by the same change. The hunt batches' "don't wire KoC2 GLBs until
   the audit lands" caution is resolved at render level; still verify proportions on wiring.
