# Model Mapping — everyone gets a real model

**Directive (Mars, 2026-11-20 ~14:37):** get all the characters from all the pulled-in games
mapped out to somebody and in the game, so we can get rid of ALL the procedural Three.js models
and give EVERYBODY an actual model — a Tripo3D GLB Mars made, a model from a commercial game,
or a mod model (like JOEMASHUPS).

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-model-mapping/`
**Machine-readable:** `mapping_481.json` (all 481), `mapping_roster.json` (59 in-game),
`mapping_new_canon.json` (2K26 + JOEMASHUPS people) · **Builder:** `build_mapping.py` (re-run to regenerate)

**Base:** PR #143 model coverage (`lanes/model-coverage/model_coverage.json`, 2026-11-19) — this
doc re-bases it with everything that landed since (2K26 full pull, JOEMASHUPS mods, the game's
own GLB library, PR #157). It does NOT redo PR #143's per-wrestler sourcing work.

**Rules followed:** best version = default, older versions = later attires (Mars's model-quality
rule). No canon names invented — real name is the working label until Mars approves a canon name.
New characters get numerology/astrology from real birth data with names PROPOSED for his approval.

---

## 1. Headline numbers

| Population | Total | Has a real model in hand | Wired in the game today | Gap (no real model anywhere) |
|---|---:|---:|---:|---:|
| 481 canon list | 481 | 479 have a source model (see §3) | **0** — none are wired GLBs yet | 2 (Raven #2, Big Show #7) |
| In-game roster (roster.json) | 59 | 49 | 34 wired (+9 GLB-not-wired, +6 on PR #157) | **10** |
| Book 3 master roster | 41 | ~28 (GLB or book-match model) | 9 have a game GLB | ~13 with neither |
| 2K26 wrestlers with GLBs | 10 | 10 | 0 (payload staged, not landed) | 0 |
| JOEMASHUPS people | 19 | 19 | 0 (sibling lane wiring) | 0 |
| 2K26 full roster (movesets) | 673 | 57 chars have GLBs | 0 | ~616 without a GLB yet |

**The honest headline:** the models mostly EXIST — the gap is wiring and conversion, not sourcing.
Only 10 in-game roster entries and 2 of the 481 have no real model anywhere. The 344 KoC2-only
wrestlers have models that exist but are undecodable today, and the 127 VPW2-only wrestlers have
low-poly OBJs that need conversion + rigging to become usable GLBs.

---

## 2. Model inventory — what real models exist, by source

### 2.1 In the Bannon repo / game files (GLB, usable)

| Source | Characters | GLBs | Where | Notes |
|---|---:|---:|---|---|
| Tripo3D / western-heart character GLBs | 30 | 69 | `assets/characters/<name>/` (hosting checkout + repo) | Mars's own builds + western-heart Tripo work. cain_elias 5, pantera 4, king_tyrant 4, theory 4, vain_abel 4, buffalo_bill 3, doc_frank 3, jager 3, kronos 3, star 3, wreck_patterson 3, yukihyo 3, others 1–2. |
| Top-level game GLBs | 34 base names | 570 files | `assets/models/` (bannon-upgrade clone) | Includes variants/repairs/rigs per character. The four: PERK_SPANGLED, STONE_CORE, O_GODD_DAMME, WILDEBEEST (No Mercy models, CPU-rigged + raw drop-ins). Also BANNON (rigged + muscular variants), VIPER, BRUTUS, MAIME, SOMBRA_NEGRA, TYNESHIA, HALL_NIGHTER, TRIPLE_XXX, ONYX/CIPHER/ECHO/HOLLOW/STATIC (Off-Engine group), STAN_COMBS, EL_TORO_DE_ORO, KOBRA, AARON_RUBEN. |
| **Game total** | **~50 unique characters** | **639 GLB files** | | Union of the two rows above (some characters appear in both). |

### 2.2 Converted from 2K26 (GLB, staged — NOT landed)

| Source | Characters | GLBs | Where | Notes |
|---|---:|---:|---|---|
| WWE 2K26 full pull | 57 (10 wrestlers + 3 commentary + 5 announcers + 41 referees + 1 ring staff) | 80 | `~/workspace/bannon-2k26-models/payload/` | 119/119 converted, 0 failures. Wrestlers: CM Punk (13 attires), Cody Rhodes (4), Nia Jax (4), Bianca Belair (2), Jey Uso (2), Liv Morgan (2), Rhea Ripley (2), Roman Reigns (2), Alexa Bliss, Iyo Sky. Untextured (`.mcd` carries no textures). Payload staged, blocked on the execution-risk go-ahead. Branch `muse/2k26-models` vs `muse/web-upgrade`. |
| JOEMASHUPS (PWM free) | 19 | 28 | `~/workspace/joemashups-wireup/converted/` | Sibling lane owns the wiring + canon mapping — this doc does NOT duplicate it. PAC (3 attires incl. NXT Neville), Randy Orton (2), CM Punk (2), Roman Reigns (2), Big E (2), Bron Breakker (2), Kendal Grey (2), Test, Edge, El Grande Americano, Finn Balor, IShowSpeed, John Cena, Kelly Kelly, Logan Paul, Nic Nemeth, Rusev, Torrie Wilson. |

### 2.3 Source models in hand, NOT yet GLB (conversion work needed)

| Source | Wrestlers with a model | Format | Where | What it takes to use |
|---|---:|---|---|---|
| WWE 2K22 (bf00–bf02) | 4 (Vader, Andre, Jamal/Umaga, Nakamura partial) | `.mdl` (JSFB-era) | Oracle VM, `/data/2k` area | `.mdl` → GLB converter (not the `.mcd` pipeline — different format). Nakamura is attire-only; baseModel may be in bf03–07 (unextracted). |
| WWF No Mercy | 5 entries in the 481 (Andre, Taka ×2, D'Lo, Buchanan) + the four (Angle/Austin/RVD/Rhino, already GLB) | AKI OBJs (3,586 AkiModels) | western-heart main extraction | OBJ → GLB + rigging. The four prove the path (Blender rigid-part rig, 22-joint Mixamo-style). Face gap: per-wrestler face OBJ unmapped (generic "[Face] Male N"). |
| Virtual Pro Wrestling 2 | 130 | AKI OBJs (2,470 models + 396 costumes) | western-heart `muse/jp-sourcing` | OBJ → GLB + rigging. Same AKI pipeline as No Mercy. Body-part selection rule unmapped (which parts make which wrestler). |
| WrestleMania XIX | 0 confirmed for the 481 (77 slots, only slot 000 Triple H confirmed) | GameCube OBJs (1,141 CAW OBJs + 9,410 textures) | western-heart PRs #1772–#1774 | Slot identification (Mars's eye on face contact sheets) + OBJ → GLB. Slot 019 `big` is the only Big Show lead (unconfirmed). |
| Fire Pro / creation parts | Parts, not full models | Parts catalog (481-entry, PR #145) | Bannon repo | Build-from-parts path for wrestlers with no full model (mix parts from all games + creation suites). |

### 2.4 Present but NOT usable today

| Source | Wrestlers | Blocker |
|---|---:|---|
| King of Colosseum 2 | 401 present (344 have ONLY KoC2) | `.mdl` geometry not decoded — needs a VIF interpreter + per-wrestler `.mdl` mapping. ~6,413 `.mdl` files in KC2FIRE.001. This is the single biggest unlock in the program: it gives 344 wrestlers their only model. |
| WWE 2K26 remaining CAKs | 12 named wrestlers with no `.mcd` locally (Bayley, Demon Finn Balor, Nakamura, Aleister Black, Kairi Sane, Gunther, Damian Priest, Dominik Mysterio, Carmelo Hayes, Logan Paul, Yokozuna, LA Knight + 14 ref variants) + the rest of the 673 | Remaining 8 CAKs unextracted (disk-blocked; GameDrive copies gutted ~12% — needs the FitGirl repack or a re-completed torrent). |
| WWE 2K25 / 2K24 / 2K23 / 2K20 / 2K19 | Presence unverified for the 481 (except Vader in 2K26/2K25, Big Show in 2K20/2K19) | Extraction queue (newest first). 2K20 CSF-verified; 2K19 batch 2 pending. |

---

## 3. The 481 canon list — re-based

**PR #143 tiers stand unchanged.** The 2K26 full pull and the JOEMASHUPS mods add **zero** to
the 481: none of the 2K26/JOEMASHUPS wrestlers is in the 481 (verified by name match against all
481 identities — the only overlap is Nakamura #297, who already has a 2K22 HIGH model and has no
2K26 GLB locally). The four (Angle/Austin/RVD/Rhino) are also not in the 481.

| Best tier | Count | What it means | Usable in the web engine today? |
|---|---:|---|---|
| HIGH | 4 | 2K22 `.mdl` in hand (Vader #11, Andre #98, Jamal/Umaga #184, Nakamura #297 partial) | No — `.mdl` needs a GLB converter |
| MEDIUM | 4 | No Mercy model (Taka #75/#480, D'Lo #205, Buchanan #232) | No — OBJ needs conversion + rigging |
| LOW | 127 | VPW2 low-poly only | No — OBJ needs conversion + rigging |
| UNDECODABLE | 344 | KoC2 `.mdl` present, geometry not decoded | No — needs the KoC2 decoder |
| PENDING | 1 | Big Show #7 (2K20/2K19 extraction queued; XIX slot 019 unconfirmed lead) | No |
| NONE | 1 | Raven #2 (no model anywhere) | No |
| **Total** | **481** | | **0 wired GLBs** |

**What "has a model" means per tier:** HIGH/MEDIUM/LOW entries have a real source model file in
hand (`.mdl` or OBJ). UNDECODABLE entries have a model file that exists in the KoC2 game data but
cannot be read yet. Only PENDING + NONE (2 wrestlers) have no model file anywhere.

**Book matches (the naming path):** 53 of the 481 have an APPROVED round-1 book match (Mars,
2026-11-19) — the wrestler BECOMES that book character. 2 were REJECTED (#9 Taue, #15 Ka Shin —
new matches needed). 12 more have round-2 PROPOSALS (not approved). The other ~416 keep their
v2 suggested canon names as fallbacks. Full per-entry data in `mapping_481.json`
(`book_match_r1` / `book_match_r2`).

**The 32 Originals (#101–132):** all LOW — blank VPW2 CAW templates (shared appearance index
392, no real counterpart). They have no model to upgrade *to*; any upgrade is a design decision,
not a sourcing one. Tripo3D builds or build-from-parts are the paths.

**The 5 model-references (NOT matches):** #142 Axe Dugan (model: Hogan), #166 Kane Harlock
(model: Shamrock), #182 Giant Roshumov (model: Andre), #194 Saber (model: Vader), #204 Dick
Slender (model: Flair). These fictional characters are NOT those wrestlers — the real wrestler's
model is an upgrade *reference* for them, not their model. All 5 stay UNDECODABLE on their own
KoC2 model.

---

## 4. In-game roster (59 entries, roster.json) — model status

Source: `roster.json` on `muse/playability-phone` (current integration branch), cross-checked
against the GLB files in the repo.

| Status | Count | Who |
|---|---:|---|
| **WIRED** (real GLB in roster.json) | 34 | Titan, Cain Elias, Stick-Up, Perk Spangled, Stone Core, O. Godd Damme, Wildebeest, Edwin Kennedy, Jager, Master Sensei, Pablo, Tarzanian Devil, Wreck Patterson, Kiko Tanaka, Vain Abel, Buffalo Bill, Pantera, Yukihyō, King Tyrant, Star, Kronos, Theory, Awa Pop, Kinpo, Michiko, Bruno, Doc Frank, Kevin, Cornerstone, Purple Rain, Scimitar, Silvertongue, Skull, Zui. 33 have a rigged default; Theory's `default_model` is unset (has 4 GLBs — needs a default picked). |
| **HAS GLB — NOT WIRED** (GLB in the repo, no `model_sources` in roster.json) | 9 | Bannon (BANNON_rigged.glb + variants), Marquis (shares BANNON — same person, Mars's call), Crash Dummy (crash_dummy.glb), Viper (VIPER.glb), Brutus (BRUTUS.glb), Finxsse (NPC_FINXSSE.glb), Sombra Negra (SOMBRA_NEGRA.glb), Maime (MAIME.glb), Queen Tyneshia (TYNESHIA.glb). Wiring = a roster.json edit each. No new models needed. |
| **ON PR #157 BRANCH** (unmerged) | 6 | Kage, Zephyr, Mortus, Golem, Ronin, Atlas Vance. Models built by the coverage lane; land when PR #157 is reviewed. |
| **GAP — procedural only** | 10 | Cierra, Nexus Prime, MDickie Legend, The Chairman (Vince M, Manager), Brisk CJ, Blue P6, Red Cloud, Cassian Thorne, Solaris Justice, Karma. No real model anywhere in the repo. |

**Bottom line for the live roster: 49 of 59 have a real model in hand or on a branch; 10 do
not.** Of the 49, 9 need only a roster.json wiring edit and 6 need PR #157 reviewed. The 10 gaps
need a model built or sourced (see §7).

**Note on Marquis / Solaris Justice / Bannon:** all three are the same person (Marquis Whitacre)
in different personas — Bannon is the defense mechanism made flesh, Maime is the inner antagonist,
Solaris Justice is the original idealistic face persona. The code notes Solaris's "detailed look
awaits owner art" (gold/solar palette). Sharing BANNON's model across the personas is a design
call for Mars, not assumed here.

---

## 5. Book 3 master roster (41) — model status

Source: `Off The Top Rope cast and characters .txt` (Book 3 audit). A book character has a model
if (a) a game GLB exists for them, or (b) an approved book match gives them a wrestler whose
source model exists (the wrestler BECOMES the character — their model can serve).

| Book character | Model status |
|---|---|
| Edwin J. Kennedy | ✅ Game GLB (`edwin_kennedy`, 2 attires + EDWIN_KENNEDY.glb) |
| Marquis Whitacre | ⚠️ Shares BANNON's model (same person — Mars's call) |
| Atlas Vance | 🔶 On PR #157 branch (unmerged) |
| Cassian Thorne | ❌ GAP — no model anywhere |
| Cain Elias | ✅ Game GLB (`cain_elias`, 5 attires) |
| Cody Callahan (Corduroy Kid) | ⚠️ Likely CODY GLBs (gear/sober/stressed) — needs confirmation it's him |
| Zenith | ❌ GAP — no model anywhere. Name RESOLVED 2026-11-20: "Zenith" stays with the book character (Mars's rule — book characters overwrite suggestion names every time); #328 Tenzan's new suggested name is **Kazan** (draft, pending Mars's approval — see §9). |
| Cold Frost | ❌ GAP — no model anywhere |
| Grixf | 🔶 Book match #4 Shinzaki (VPW2 LOW — OBJ needs conversion) |
| Machine Tiger | 🔶 Book match #20 Kawada (VPW2 LOW) |
| Chainmail | 🔶 Book match #3 Onita (VPW2 LOW) |
| Tightrope | 🔶 Book match #332 (KoC2 UNDECODABLE — needs decoder) |
| Finxsse | ✅ Game GLB (NPC_FINXSSE.glb — not wired in roster.json) |
| Stan "Honey" Combs | ✅ Game GLB (STAN_COMBS.glb) |
| Stick-Up | ✅ Game GLB (`cyborg_stick_up`, 2 attires + STICKUP GLBs) |
| Mr. Zero Point | ❌ GAP — no model anywhere |
| Masato Iida | 🔶 Book match #19 Maeda (VPW2 LOW) |
| Hikaru Arashi | 🔶 Book match #24 Ohtani (VPW2 LOW) |
| Kenji Saito | 🔶 Book match #16 Yamazaki (VPW2 LOW) |
| Kiko Tanaka | ✅ Game GLB (`kiko_tanaka`, 2 attires) |
| Ryuji Tatsu | 🔶 Book match #6 Tenryu (VPW2 LOW) |
| The Finance Demon | 🔶 Book match #340 (KoC2 UNDECODABLE) |
| The Shaolin Shadow | 🔶 Book match #295 Nakajima (KoC2 UNDECODABLE) |
| Finn "The Priest" Mac | ❌ GAP — no model anywhere |
| The Ghost of Lahore | 🔶 Book match #216 Khan (KoC2 UNDECODABLE) |
| Astrid "The Ice Maiden" | ❌ GAP — no female wrestler exists anywhere in the 481, so no book match is possible from this pool |
| "The London Broker" Heath | 🔶 Book match #39 Johnny Smith (VPW2 LOW) |
| Captain Unity | 🔶 Book match #205 D'Lo Brown (No Mercy MEDIUM) |
| The Great White North | 🔶 Book match #296 Nakanishi (KoC2 UNDECODABLE) |
| Chief Red Cloud | 🔶 Book match #147 Nakota (KoC2 UNDECODABLE) |
| The Lion of Punjab | 🔶 Book match #274 Lion (KoC2 UNDECODABLE) |
| Lady Rhiannon | ❌ GAP — same as Astrid: no female wrestler in the 481 pool |
| Agent Canuck | 🔶 Round-2 PROPOSAL #325 Gedo (KoC2 UNDECODABLE — not approved) |
| The Celtic Fury | ❌ GAP — no model anywhere |
| Rey Fuego | 🔶 Book match #21 Hayabusa (VPW2 LOW) |
| El Toro de Oro | ✅ Game GLB (EL_TORO_DE_ORO.glb) |
| Akon "The Warrior" | 🔶 Book match #184 Jamal/Umaga (2K22 HIGH — `.mdl` needs GLB converter) |
| The Yorkshire Grit | 🔶 Book match #10 Brody (VPW2 LOW) |
| Raja "The Ascendant" | 🔶 Book match #297 Nakamura (2K22 HIGH — `.mdl` partial, attire only) |
| Sombra Negra | ✅ Game GLB (SOMBRA_NEGRA.glb — not wired in roster.json) |

**Book 3 totals:** 9 have a game GLB (7 wired or wirable, 2 unconfirmed/shared), 19 have a
book-match model (12 VPW2 LOW, 6 KoC2 UNDECODABLE, 1 No Mercy MEDIUM, 2 2K22 HIGH — counting
overlaps), 13 have neither (Cassian Thorne, Zenith, Cold Frost, Mr. Zero Point, Finn Mac, Astrid,
Lady Rhiannon, The Celtic Fury + the unconfirmed/shared ones). The book-match models are source
models, not wired GLBs — they need the same conversion work as §3.

---

## 6. New canon people — 2K26 + JOEMASHUPS

None of these 29 people is in the 481, so none has a book match. Each becomes either a book
character (if Mars assigns one) or a NEW canon character (name + numerology + astrology from
real birth data, name PROPOSED for Mars's approval — never invented as canon).

### 6.1 JOEMASHUPS (19) — sibling lane owns the wiring + canon mapping

| Person | Attires (GLBs) | Canon status |
|---|---|---|
| PAC | 3 (2026, outfit, NXT Neville) | **PROPOSED: "The Bastard"** (his nickname — Mars, 2026-11-20 ~14:37). See disambiguation below. |
| Randy Orton | 2 (Rated RKO, WM42) | **CONFIRMED: Drake Vane** (Mars, 2026-11-20 ~14:33; book character, Books 5 + 6). Default = '05 Randy Orton (old school, early 2000s) — the '05 model is NOT in hand yet; the two JOEMASHUPS attires (2011 WM27, WM42) are later attires. |
| Test | 1 | New canon — working label "Test" |
| Edge | 1 (Rated RKO) | New canon — working label "Edge" |
| Big E | 2 (NXT, outfit) | New canon — working label "Big E" |
| Bron Breakker | 2 (Backlash, outfit) | New canon — working label "Bron Breakker" |
| CM Punk | 2 (JOEMASHUPS, WM42) | New canon — working label "CM Punk" (also has 13 2K26 attires — see §6.2) |
| El Grande Americano | 1 | New canon — working label "El Grande Americano" |
| Finn Balor | 1 (2026) | New canon — working label "Finn Balor" |
| IShowSpeed | 1 (WM42) | New canon — working label "IShowSpeed" |
| John Cena | 1 (SNME) | New canon — working label "John Cena" |
| Kelly Kelly | 1 | New canon — working label "Kelly Kelly" |
| Kendal Grey | 2 (default, outfit) | New canon — working label "Kendal Grey" |
| Logan Paul | 1 (Vision) | New canon — working label "Logan Paul" |
| Nic Nemeth (Dolph Ziggler) | 1 (2026) | New canon — working label "Nic Nemeth" |
| Roman Reigns | 2 (JOEMASHUPS, WM42) | New canon — working label "Roman Reigns" (also has 2 2K26 attires) |
| Rusev | 1 (WM42) | New canon — working label "Rusev" |
| Torrie Wilson | 1 | New canon — working label "Torrie Wilson" |
| Austin Theory | 1 (Vision) | New canon — working label "Austin Theory" |

**PAC / "The Bastard" — DISAMBIGUATION (Mars, 2026-11-20 ~14:37, recorded here so the two are
never mixed up):** the character **"The Bastard"** (PAC, the wrestler) is NOT the show
**"The Bastard"** (Mars's show, based on Bannon the character, who is also in this game). Two
different things sharing a name: one is a wrestler character, the other is a show about Bannon.
Any doc, roster entry, or UI label for the PAC character must carry this distinction.

**Drake Vane / '05 Orton gap:** Mars's default for Drake Vane is '05 Randy Orton. No '05 Orton
model is in hand — the JOEMASHUPS attires are 2011 (WM27) and WM42 (2026). An '05 Orton needs
sourcing (SmackDown vs. Raw 2006-era, or a modder's retro Orton) — see §7.

### 6.2 WWE 2K26 (10 wrestlers + staff)

| Person | Attires (GLBs) | Canon status |
|---|---|---|
| CM Punk | 13 | New canon — working label "CM Punk" (JOEMASHUPS adds 2 more attires) |
| Cody Rhodes | 4 | New canon — working label "Cody Rhodes" |
| Nia Jax | 4 | New canon — working label "Nia Jax" |
| Bianca Belair | 2 | New canon — working label "Bianca Belair" |
| Jey Uso | 2 | New canon — working label "Jey Uso" |
| Liv Morgan | 2 | New canon — working label "Liv Morgan" |
| Rhea Ripley | 2 | New canon — working label "Rhea Ripley" |
| Roman Reigns | 2 | New canon — working label "Roman Reigns" (JOEMASHUPS adds 2 more attires) |
| Alexa Bliss | 1 | New canon — working label "Alexa Bliss" |
| Iyo Sky | 1 | New canon — working label "Iyo Sky" |
| Staff (not wrestlers) | Corey Graves, Michael Cole, Mike Rome (commentary); Booker T, Wade Barrett (announcers); 41 referees; 1 ring bell staff | Non-wrestler models — commentary/announcer/referee roles, no canon names needed |

**Numerology/astrology + name proposals:** the sibling JOEMASHUPS lane is doing this for its 19
(real birth data → LP/Exp/SU + Sun sign, per the Gary Venus method). The 2K26 ten need the same
treatment as a follow-up — birth dates must be verified from a reliable source first (Wikipedia
per the standing source rule), never guessed. No names are proposed in this doc.

---

## 7. Gap list — who has NO real model, and what fills each

### 7.1 In-game roster gaps (10) — the procedural models Mars sees today

| Roster entry | What fills it |
|---|---|
| Cierra | Tripo3D build (original character — no source game model exists) |
| Nexus Prime | Tripo3D build (original character) |
| MDickie Legend | MDickie source pull (Wrestling MPire / Hard Time assets — the God Within sources lane pulled the `.bb` source, not the models; models need extracting from a game install) |
| The Chairman (Vince M, Manager) | Tripo3D build, or a Vince McMahon model from 2K (2K26 CAKs / 2K22 bf03–07) |
| Brisk CJ | Tripo3D build (original character) |
| Blue P6 | Tripo3D build (original character) |
| Red Cloud | Book match #147 Nakota exists (KoC2 UNDECODABLE) — the KoC2 decoder fills it; or a Tripo3D build of the book character |
| Cassian Thorne | Tripo3D build (core book character — The Golden Ratio; no source model) |
| Solaris Justice | BANNON variant (same person — gold/solar palette; code notes "detailed look awaits owner art") |
| Karma | Tripo3D build (original character) |

### 7.2 The 481 gaps (2 with no model file + the conversion gaps)

| Gap | Who | What fills it |
|---|---|---|
| NONE (no model anywhere) | Raven #2 | WCW/nWo Revenge (N64, AKI engine — the AKI pipeline transfers directly; cheapest route). Alternates: ECW Hardcore Revolution (new RE), SmackDown! Just Bring It (PS2 YOBJ — XIX knowledge may transfer), Fire Pro Workshop edits. |
| PENDING | Big Show #7 | 2K20 extraction (CSF-verified, queued) or 2K19 batch 2. XIX slot 019 `big` is an unconfirmed lead — only Mars's eye on the face contact sheets can confirm it. |
| 344 UNDECODABLE | KoC2-only wrestlers | The KoC2 decoder (VIF interpreter + per-wrestler `.mdl` mapping). Single biggest unlock in the program. |
| 127 LOW | VPW2-only wrestlers | AKI OBJ → GLB converter + rigging (the No Mercy four prove the rig path). Body-part selection rule needed. |
| 4 HIGH | Vader, Andre, Jamal, Nakamura | 2K22 `.mdl` → GLB converter (JSFB-era format). Nakamura also needs bf03–07 for his baseModel. |
| 4 MEDIUM | Taka ×2, D'Lo, Buchanan | No Mercy OBJ → GLB + rigging (same as LOW). Face OBJ mapping needed. |
| 32 Originals (#101–132) | Blank CAW templates | Design decision, not sourcing — Tripo3D builds or build-from-parts. |

### 7.3 Book character gaps (no GLB, no book match)

Cassian Thorne, Zenith, Cold Frost, Mr. Zero Point, Finn "The Priest" Mac, Astrid "The Ice
Maiden", Lady Rhiannon, The Celtic Fury. All need Tripo3D builds (they're original book
characters with no source-game counterpart). Astrid + Rhiannon additionally have no female
wrestler anywhere in the 481 pool to match from — their models can only come from Tripo3D,
2K women's models (2K26 has Alexa/Bianca/Liv/Nia/Rhea/Iyo), or a female modder model.

### 7.4 2K26 gaps (no GLB yet)

12 named wrestlers with no `.mcd` locally: Bayley, Demon Finn Balor, Nakamura, Aleister Black,
Kairi Sane, Gunther, Damian Priest, Dominik Mysterio, Carmelo Hayes, Logan Paul, Yokozuna,
LA Knight (+ 14 ref variants). Plus the remaining ~616 of the 673 moveset wrestlers. All need
the remaining 8 CAKs extracted (disk-blocked; FitGirl repack or re-completed torrent).

### 7.5 Drake Vane default gap

'05 Randy Orton — no model in hand. Needs sourcing (SvR 2006-era game files, or a modder's
retro Orton). The two JOEMASHUPS Orton attires (2011, WM42) are later attires, not the default.

---

## 8. Wiring plan (in order — cheapest wins first)

1. **Wire the 9 GLB-not-wired roster entries** (roster.json `model_sources` edits — no new
   models): Bannon, Viper, Brutus, Finxsse, Sombra Negra, Maime, Queen Tyneshia, Crash Dummy,
   Marquis (pending Mars's call on sharing BANNON's model). Pick Theory's default (4 GLBs, no
   default set).
2. **Land PR #157** (6 models: Kage, Zephyr, Mortus, Golem, Ronin, Atlas Vance) — review + merge
   when Mars approves. This closes the original-cast gap.
3. **Land the 2K26 models payload** (branch `muse/2k26-models`, 80 GLBs) + **the JOEMASHUPS
   wiring** (sibling lane, 28 GLBs) — both staged, both blocked on the execution-risk go-ahead.
   This adds 29 new people to the roster with real models.
4. **Build the AKI OBJ → GLB converter + rigger** (one pipeline, two games): unlocks 130 VPW2
   (LOW) + 5 No Mercy (MEDIUM) models. The four (Perk Spangled etc.) prove the rig path. This is
   the highest-leverage conversion job after the KoC2 decoder.
5. **Build the KoC2 decoder** (VIF interpreter + per-wrestler `.mdl` mapping): unlocks 401
   models, 344 of which have nothing else. The single biggest unlock.
6. **Build the 2K22 `.mdl` → GLB converter**: unlocks the 4 HIGH models (Vader, Andre,
   Jamal/Umaga, Nakamura partial).
7. **Tripo3D builds for the true gaps** (10 roster gaps + 8 book gaps + 32 Originals): Mars's
   own builds, per his directive — Tripo3D is one of the three approved model sources.
8. **Extract the remaining 2K26 CAKs** (after disk relief): 12 named wrestlers + the rest of the
   673. Then 2K25 → 2K24 → 2K23 → 2K20 → 2K19 (newest first).
9. **Raven route** (Revenge AKI extraction) + **Big Show route** (2K20/2K19 or XIX slot 019
   confirmation).
10. **'05 Orton sourcing** for the Drake Vane default.

**After steps 1–3, the live roster is 49/59 real + 29 new people.** After steps 4–6, all 479 of
the 481 with a source model become usable GLBs. After step 7, the procedural models are gone
from the roster entirely (they stay as a deliberate opt-in only, per Mars's rule).

---

## 9. Flags and collisions (for Mars)

- **Zenith collision — RESOLVED 2026-11-20:** "Zenith" stays with Mars's book
  character (Book 3 roster). Mars's standing rule: **his book character ALWAYS
  overwrites suggestion names — the book character keeps the name every time, and
  the other guy gets a different suggested name.** So #328 (Hiroyoshi Tenzan) gets
  a new suggested name: **Kazan** — DRAFT, pending Mars's approval (he is the
  authority on canon names). Kazan (火山) is Japanese for "volcano," the violent
  mountain — Tenzan's ring name 天山 reads "heavenly mountain," and Kazan keeps
  the mountain and adds the violence (the "Violent Bull," 4× IWGP Heavyweight
  Champion). One word, no "The +," not superhero, not plain-real. No collisions
  anywhere (canon list, mapping, roster, all seven books — checked 2026-11-20);
  distinct from #202 (the horned Tsuno Tenzan, already "Oni") and #203 (Tengu
  Kaiser, "Karasu" — which is why "Tengu" was rejected for #328). Tenzan's
  numbers (Bannon's method, real name Hiroyoshi Yamamoto, born March 23, 1971,
  Kyoto — verified from Wikipedia; an earlier brief wrongly said Feb 5, Kofu):
  **LP 8, Exp 4, SU 8** (SU vowels sum to 44, hidden Master Builder); Sun in
  Aries, Metal Pig 1971. The name's own numbers: KAZAN 17→8, vowels 2 — the
  name's Expression 8 matches his Life Path 8. Full draft entry:
  `docs/model-mapping/tenzan-328.md` (in this PR). NOTE: the v2 canon list (`CANON_NAMES_SUGGESTIONS.md`) still says
  "Zenith" for #328 — it needs a follow-up update in the verify program; the
  mapping JSON here already carries Kazan. (Same class of issue as the #81
  Cassian Thorne collision, fixed 2026-11-19 by renaming the suggestion to
  Boris Volkov.)
- **PAC / "The Bastard":** the wrestler character "The Bastard" (PAC) ≠ the show "The Bastard"
  (based on Bannon). Recorded in §6.1 — keep the distinction in every doc, roster entry, and UI
  label.
- **Marquis / Bannon / Solaris / Maime:** same person, four personas. Model-sharing across them
  is Mars's call, not assumed here (except noting the code already flags Solaris's look as
  awaiting owner art).
- **Theory's default:** 4 GLBs in hand, no `default_model` set in roster.json — needs one picked.
- **Nakamura's 2K22 model is partial:** attire `.mdl` only; baseModel may be in bf03–07.
- **Cody Callahan vs CODY GLBs:** the CODY gear/sober/stressed GLBs are *probably* Cody
  "Corduroy Kid" Callahan but this is not verified — needs confirmation before wiring.
- **No female wrestler in the 481:** Astrid + Lady Rhiannon cannot be matched from this pool.
  Their models must come from Tripo3D, 2K women's models, or modder models.
- **Face gaps (2):** No Mercy per-wrestler face OBJs unmapped; VPW2 body-part selection rule
  unmapped. Both are RE tasks on the conversion path, not blockers for the mapping.

---

## Appendix — sources

- PR #143 coverage: `~/workspace/bannon-verify-and-complete/lanes/model-coverage/MODEL_COVERAGE.md`
  + `model_coverage.json` (481 entries, full per-game model records).
- Canon list: `~/workspace/bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md`.
- Book matches: `~/workspace/bannon-verify-and-complete/BOOK_MATCHES.md` (53 approved round-1,
  2 rejected) + `BOOK_MATCHES_ROUND2.md` (12 proposed).
- Book cast: `~/workspace/bannon-upgrade-hosting/Off The Top Rope cast and characters .txt`
  (Book 3 audit, 41 characters).
- In-game roster: `~/workspace/bannon-upgrade/roster.json` (59 entries, `muse/playability-phone`).
- Game GLBs: `~/workspace/bannon-upgrade-hosting/assets/characters/` (30 chars, 69 GLBs) +
  `~/workspace/bannon-upgrade/assets/models/` (34 base names, 570 GLB files).
- 2K26 models: `~/workspace/bannon-2k26-models/payload/assets/models/2k26/index.json` (57 chars, 80 GLBs).
- JOEMASHUPS: `~/workspace/joemashups-wireup/converted/index.json` (19 chars, 28 GLBs) — sibling
  lane owns the wiring + canon mapping for these.
- Gary Venus method (numerology/astrology): `~/workspace/joemashups-pull/gary-venus.md`.
