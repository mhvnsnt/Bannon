# Bannon — Per-Stage Beard Variants (how the real games do it, wired that way)

**Owner order 2026-11-22:** figure out how RDR2, Witcher 3, GTA 6, and other high-level commercial games do per-stage beard variants, wire it up in Bannon however it works in their game; decide bald-start characters (some bald-bald and never grow hair, some probably would grow hair even though they're bald — same for facial hair sometimes — based on character bios).

**Status: system built + headless-tested in the workspace. NOT landed in the repo (no PR). 0 of 24 per-stage variant assets authored — the system is the spec + the engine; the textures/cards still have to be painted.**

Files:
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` — variant table, zones, freeze, bald-start audit (30/30 tests pass)
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.test.cjs` — 30 tests (was 25, +2 variant/bald-start tests this lane, +3 concurrent-lane tests)
- `~/workspace/bannon-cas-parts/bannon-cas-parts.js` — picker delegates the variant lookup to the growth brick (44/44 tests pass, was 37)
- `~/workspace/bannon-cas-parts/bannon-cas-parts.test.cjs` — +7 delegation checks
- Research behind this: `~/workspace/bannon-hair-physics-sources.md` (RDR2 / Witcher / GTA 6, documented-only — zero RDR2 / Witcher 3 / GTA 6 files in hand)

---

## 1. How the real games do per-stage beard variants

### RDR2 — the growth model (DOCUMENTED-ONLY, no RDR2 files in hand)
- **Storage:** one length **per zone** — mustache / chin / sideburns are tracked separately and trimmed separately. Every named style exists at **multiple lengths**; length and style are **independent axes** (pick a style, pick a length for it).
- **How growth advances a stage:** on in-game time, decelerating curve — days per stage 2, 2, 4, 8, 12, 20, 20 (head max level 7, beard max level 10). Growth is applied **at screen fades only, one increment per fade** (sleeping, fast travel, respawning, cutscenes, chapter changes) — never live, never mid-action. Beard stalls naturally at stage 6–7; Hair Tonic (×2 / ×4 / ×8) pushes past the stall.
- **How a style locks/frees growth:** styles are **length-gated** (a style needing longer hair stays greyed out until grown). Head hair can only be cut at a barber; beard can ALSO be trimmed free at the camp shaving kit, zone by zone. Pomade: barber-applied lasts 5 in-game days, self-applied 2.
- **What Bannon takes from RDR2:** the zone model, the fade rule, the stall + tonic, the length gates. (All already in the brick; zones + fade-skip added this lane.)

### Witcher 3 — the variant model (DOCUMENTED-ONLY, no Witcher 3 files in hand)
- **Storage:** **one discrete beard asset per stage** — stages 0–4 (shaved, stubble, short ~4 cm, short full ~5.5 cm, full ~7 cm). The game **swaps in a different beard mesh per stage at load points — never morphs live**. ~4 in-game days per stage (from a mod doc's "same as vanilla" claim — best-available, NOT CDPR-confirmed). Head hair never grows; beard only.
- **How growth advances a stage:** time passing / meditating / fast travel / moving between locations; the stage swaps at the next load point.
- **How a style locks/frees growth — THE FREEZE RULE:** picking a specific beard **style** stops growth — the style is frozen in place. Only a **clean shave** (or an explicit let-it-grow) restarts it. The free "Beard and Hairstyle" DLC freezes the chosen look permanently ("when players want a predefined look, it would be weird to require from them to reapply it time after time" — CDPR). Two modes: growth mode (default, timed stages) and locked-style mode (player-chosen, static).
- **Lesson from a real bug:** the HairWorks beard stages could display out of order / identically (stage 2 visually identical to stage 4) — CDPR patch 1.20 fixed it. **Every stage must render distinctly from its neighbour.**
- **What Bannon takes from Witcher:** one variant asset per stage (the table in §2), the freeze rule, and the stage-distinctness check (every stage must differ from its neighbour in 2+ visible fields, computed in code).

### GTA 6 — the CORRECTION (DOCUMENTED-ONLY, no GTA 6 files in hand)
- **GTA 6 has hair PHYSICS, but NO hair/beard GROWTH at all.** Rockstar North head of development Rob Nelson confirmed in Aug 2026 previews (to Davy Jones and to TGG) that growth was considered and **cut**: realism vs customizability — GTA 6 chose customizability. Post-launch guides (game released Nov 19, 2026) agree: hair never grows on its own. Pre-release wiki pages listing "hair/beard growth" as a confirmed GTA 6 feature were **wrong** — they extrapolated from trailer shots of Jason/Lucia in different looks in different scenes.
- **What GTA 6 has instead:** strand-based hair simulation (root-to-tip, wind, shoulder collision, self-shadowing, individual strands reacting independently) + a **two-tier grooming split**: (1) safehouse mirror is **reductive-only** — cut shorter / trim down / shave off, never add length; (2) barbers/salons are **additive, instant** — walk in buzzcut, walk out long flowing hair or full beard in seconds. 18 salon locations reported; salons also do dye/makeup/nails. Haircuts also feed the Heat system (changing hair clears the physical description police hold).
- **There is NO GTA 6 growth table to copy — none exists.** Bannon takes from GTA 6: the two-tier grooming split (free trim-down anywhere, full restyle only at the barber/salon) and the strand-physics rendering target (Unreal Groom path — see `bannon-hair-physics-sources.md` §5), NOT a growth curve. Do not cite the pre-release growth claim.

### Other systems in hand (rendering / authoring path, not growth)
- **Unreal Engine Groom** (Bannon's engine; docs + free assets listed, not downloaded): strand-based hair, Niagara dynamics, Alembic import. Growth stages = swap/scale groom assets per stage (the Witcher method), not live morphing. Free MetaHuman grooms exist publicly; they are built for MetaHuman heads, not 2K26 heads — fitting + phone performance are open work.
- **Blender 5.0.1** (actually in the workspace): hair dynamics presets, Principled Hair BSDF, procedural hair node assets. This is the **authoring tool** for the per-stage variants — paint the head_color variants and the card sets here, export into the game. DCC authoring, not runtime.
- **Unity Dynamic-Hair-Bone / Magica Cloth / PhysioBrush:** bone-chain Verlet/PBD hair sims — cheap phone-friendly alternatives to full strand sim. Engine-agnostic algorithm; only relevant if Bannon ever ships a Unity build.

---

## 2. What Bannon now does (wired in the brick)

### Per-stage variant table (§2c) — one variant asset set per stage
Per fighter, per stage: a **head_color variant** (the painted beard, Witcher-style swap) + a **M_Combinations strand-card set** (RDR2-style zone cards), swapped at fades, never morphed live. The carriers are real and verified (painted beard in `head_color.dds` on M_Head + M_Combinations mesh, 4/4 fighters); the **numbers are Bannon-defined** (no 2K card-scale values exist in hand).

| Stage | mm | head_color variant | Card set | Card scaleY | Opacity | Sway |
|---|---|---|---|---|---|---|
| clean-shaven | 0 | `head_color_clean-shaven.dds` | `comb_none` | 0.35 | 0 | 0.0° |
| stubble | 1 | `head_color_stubble.dds` | `comb_stubble` | 0.35 | 0.35 | 1.5° |
| short-beard | 10 | `head_color_short-beard.dds` | `comb_short` | 0.39 | 1 | 3.0° |
| medium-beard | 30 | `head_color_medium-beard.dds` | `comb_medium` | 0.48 | 1 | 4.5° |
| long-beard | 80 | `head_color_long-beard.dds` | `comb_long` | 0.70 | 1 | 6.0° |
| very-long-beard | 150 | `head_color_very-long-beard.dds` | `comb_very-long` | 1.00 | 1 | 6.0° (cap) |

- **Distinctness check** (`beardVariantDistinctness()`): every stage differs from its neighbour in **2+ visible fields** — passes today (Witcher HairWorks lesson). Sway caps at 6° — long beards sway + rest on the chest, never clip through it (Witcher Beardmo rule).
- **Authoring manifest** (`beardVariantAuthoringManifest(fighterId)`): 12 assets per fighter (6 head_color + 6 card sets), 48 across the 4 fighters. Source file per fighter: their own default `head_color.dds` (erase/repaint per stage). Enzo starts from its textured `combinations_color.dds`; Finn/Cass/Elias are flat — author from the Enzo strand-card atlas as template. **Clean-shaven is the hardest variant: it must ERASE a painted beard baked into the default texture.**
- **Status: 0 of 24 variants authored.** `beardVariantFor()` / `listBeardVariants()` return the exact spec (file names + card numbers) with `status: 'to-author'`. The live card transform (`beardCardTransform`) is what renders today from the default texture.
- **Stage vs style name trap (caught this lane):** the stage list and the style list are ALMOST the same — the one exception is the 30mm stage `medium-beard`, whose style is **`full-beard`** (the style list has no `medium-beard`; full-beard IS the 30mm style). The CAS picker maps it (`stageToStyle`).

### RDR2 beard zones (§2c)
- `beardZones: { mustacheMm, chinMm, sideburnsMm }` on every character. `trimBeardZone(zone, targetMm)` trims ONE zone down only (never up — it regrows on fades). A zone trimmed below the old length **stays behind** while the other zones grow (proven: mustache 5mm stays 5 while chin/sideburns grow 30→80 on one fade). Whole-beard trim/shave syncs all three zones. Overall beard length = longest zone.

### Witcher freeze rule (§2c)
- Picking a **named style** freezes that track: hair — ponytail / mohawk / topknot; beard — soul-patch / moustache-only / goatee / mutton-chops / full-beard / long-beard / very-long-beard. Length cuts (buzz / crew / short / medium / long) do NOT freeze.
- Frozen tracks: `applyFade` skips them and reports `frozenSkipped`; `daysNeededForNext` reports `frozen: true`. `letItGrow(kind)` or a clean shave restarts growth. One `growth-frozen` history event per freeze (exactly one — a duplicate-event bug from two lanes writing the same hook was found and fixed this lane).
- `growthFrozenHair` / `growthFrozenBeard` flags are on the character state and exposed by `describeHair()`.

### Bald-start rules (§2d) — see §3 for the audit
- `baldStart: { scalp, beard }` per character, rules `never-grows` / `can-grow` / `unknown`. Auto-filled from the audit by name; `opts.baldStart` overrides it.
- A **never-grows** track **banks no days** (`advanceDays` skips it), takes **no step on fades** (`applyFade` reports `neverGrowsSkipped`), and has **no next stage** (`daysNeededForNext` returns `neverGrows: true, days: null`).
- **Refusals (never inventions):** creating a never-grows character with hair > 0mm fails; `setBaldStartRule(never-grows)` while hair exists fails — shave first, then set the rule. Owner/player override is recorded with source `'owner/player override'`.
- Name matching is **word-based** (fixed this lane): a bare substring match falsely classified the single letter "Z" as can-grow because "Razor" contains the letter z. Fighter models match by fighter id first (the wrestler Elias is not Cain Elias — fighter evidence wins).

### CAS picker wiring
- `bannon-cas-parts.js` now has `getBeardVariant(fighterId, beardMm, beardStyleId)` and `listBeardVariants(fighterId)` — they **delegate** to the hair-growth brick (single source of truth, no duplicated table). If the brick can't load, they refuse MISSING with the supply path instead of guessing.
- The picker's existing beard counts are unchanged (beard named stays 21 = 10 Bannon + 11 ENG; variants are looked up, not added as catalog rows).

---

## 3. Bald-start audit — every character in hand

**Method:** grep of all 17 OTTR book TXTs (41,404 lines) for bald / shaved / beard / mustache / goatee / mohawk / dreads / hair descriptions, plus the Book 3 cast file, plus the 4 fighter models in hand. Every classification below carries its book citation or is marked UNKNOWN.

### Headline result
**No book-named person is ever called bald-by-nature: NEVER-GROWS = 0 of 86, scalp AND beard.** If the owner wants a character bald-by-nature, that is an owner decision (`setBaldStartRule`), not a book fact.

| Track | CAN-GROW (book evidence) | NEVER-GROWS (book evidence) | UNKNOWN (owner call) |
|---|---|---|---|
| Scalp | **16** | **0** | **70** |
| Beard / facial hair | **6** | **0** | **80** |

### CAN-GROW scalp (16) — hair described in the books
| Person | Evidence | Citation |
|---|---|---|
| Atlas Vance | runs a hand through his hair | Bk3:1583 |
| Finn Mac | Stick-Up grabs Mac by the hair | Bk4-pt2:1975 |
| Stick-Up (Jackboy/Andre) | Iida grabs Stick-Up by the hair | Bk4:3721 |
| Triple X | long wet hair + handlebar mustache | Bk5(1):8122 |
| Gorgon | platinum blonde hair | Bk5-pt2:2705 |
| Jager | blonde curly mohawk; mohawk dyed platinum; mohawk LONGER later (visible growth) | Bk4(1):1531,1686,1720,3047; Bk5(1):7037 |
| Shinobi (Jaleel) | long blonde dreads, tied back | Bk4(1):1538,1687,1721,1908 |
| Jean (The Velveteen Nightmare) | wild dreadlocks standing straight up; colorful dreads | Bk4(1):2221; Bk4-pt2:680,706 |
| The Starry Knight | red hair (Vincent / Van Gogh) | Bk4(1):2242 |
| Big Cash | long hair and a goatee | Bk5-pt2:2553 |
| Razor | long blonde hair | Bk5-pt2:27 |
| The Guardian / Solari | afro (spirit construct of The Giant) | Bk6-pt2:668 |
| The Saint | slicked-back hair | Bk5-pt2:5247 |
| Edwin J. Kennedy | grey hair dyed jet black with a white streak; slicked back | Bk5(1):7817,7916 |
| Maime | blood poured from his hairline (a hairline exists) | Bk5:952 |
| General Vance | Hall Nighter hates the General's haircut (he has a haircut) | Bk5-pt2:658 |

### CAN-GROW beard / facial hair (6) — beard or mustache described
| Person | Evidence | Citation |
|---|---|---|
| Cain Elias | heavy beard (jaw muscles tensing beneath it) | Bk3:14 |
| Cody Callahan | full beard | Bk6-pt2:2861 |
| The Surrealist | thin mustache waxed to points; twirls his mustache | Bk4(1):2264; Bk4-pt2:953,1592 |
| Big Cash | goatee (with long hair) | Bk5-pt2:2553 |
| Triple X | handlebar mustache (with long wet hair) | Bk5(1):8122 |
| Edwin J. Kennedy | pencil-thin mustache (with dyed black hair) | Bk5(1):7817 |

### NEVER-GROWS — none (0 of 86, both tracks)
Empty lists in the brick (`BALD_START_AUDIT.neverGrowsScalp`, `neverGrowsBeard`). No book text supports any never-grows classification.

### Bald NOW but NOT in the 86 (owner calls — bald in the text, nature unknown)
| Person | Evidence | Citation | Rule |
|---|---|---|---|
| Locomotive | "a massive, bald man with a hairy chest" | Bk5-pt2:5247 | unknown — bald NOW, nature (by-nature vs shaved) not stated |
| Gunner | "Bald, intense, holding a machine gun" | Bk5-pt2:5251 | unknown |
| Bill Dozer | "that bald-headed, no-talent piece of trash" | Bk6-pt2:1450 | unknown |

### The 4 fighter models in hand — CAN-GROW both tracks
Finn Bálor 2019, Big Cass, Elias, Enzo Amore: M_Hair + painted full beard in head_color.dds, eye-checked. Nothing says bald-by-nature.

### Masked characters — UNKNOWN, not bald
Rey Fuego, El Toro de Oro, Sombra Negra (masks named in the Book 3 cast file) and Bannon (steel mask, Bk4(1):38) have NO hair/beard description in the books. A mask hides the answer; do not guess from the mask. Magdalena (Kali) — Tehuana dress, unibrow (Bk4:2286), no hair described — UNKNOWN; do not infer from the real-person Frida identity. Vandal's marker mustache painted on his face mid-match (Bk5-pt2:544) is fake, NOT evidence of real facial hair.

### Custom characters
Default CAN-GROW both tracks; the player picks never-grows at creation if the character is bald-by-nature.

### UNKNOWN lists (owner calls)
Scalp 70 of 86, beard 80 of 86 — where a bio does not say, the brick records UNKNOWN and refuses to guess. Full per-person list is computable from the brick: `baldStartCounts()` + `classifyBaldStart(name)` per person (the 86 names live in `~/workspace/bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json`, `rosters.people`).

---

## 4. What landed, what is playable, what is blocked

### Landed in the repo
**Nothing yet — no PR.** All work is workspace-only drafts:
- `bannon-hair-growth-bricks/bannon-hair-growth.js` (+ test)
- `bannon-cas-parts/bannon-cas-parts.js` (+ test)

Landing route is the GitHub connector in big text batches (binaries can't go through it; these files are text, so they can). No landing was attempted this lane — a concurrent lane is actively editing the same brick/test files (see §5), so landing mid-edit would ship a moving target.

### Playable now
- **Nothing new in the playable build.** The variant system, zones, freeze, and bald-start rules are headless-tested drafts (30/30 growth tests, 44/44 CAS picker tests, `node --check` clean on all four files). They are not wired into the live game, not in Create-A-Superstar, not on the phone build. Beard growth itself still renders through the one default painted beard + live card transform — the per-stage look changes are specs until the 24 variants are authored.

### Still blocked — exact blockers in plain words
1. **0 of 24 per-stage beard variants exist.** Each fighter has exactly ONE head_color (their own default beard). Somebody has to paint 6 head_color variants + 6 card sets per fighter (48 assets) in Blender 5.0.1 — the manifest (`beardVariantAuthoringManifest`) lists every file name and the source to start from, but no painting was done this lane.
2. **70 scalp + 80 beard UNKNOWNs + Locomotive / Gunner / Bill Dozer are owner calls.** The books don't say whether those characters grow hair. Only the owner can decide; the brick records UNKNOWN rather than guessing.
3. **Per-category 2K26 CAS totals still unverified** (only the 1,617 / 1,096 / 122 / 2 aggregate counts + 5 facial-hair categories are verified). The full parts table still needs decoding — same blocker as the CAS catalog lane.
4. **No beard joints exist** (no J_Beard / J_Mustache in any GLB or .mcd). Beard length can never be rig-driven — it is always a texture/card swap. Hair strand motion: 0 of 417 hair joints are driven by any clip.
5. **Nothing is live.** Wiring into Create-A-Superstar / barber / attire slots, append run, both deploy lists, and a fresh phone census are all still owed (same as every other workspace-only brick).

---

## 5. Notes for the next lane (reconciliation)
- **A concurrent lane was editing the same files during this lane** (physics lane / shared brick). It added the §2c/§2d tests, the API exports for the zone/freeze/bald-start functions, and the `freezeGrowth` calls inside `cutHair`/`trimBeard`. This lane added the variant table, the audit data, the engine changes (banking/fade/describe), the matcher fix, and the CAS delegation. Two real collisions were found and fixed: (a) a **duplicate `growth-frozen` history event** (both lanes hooked the freeze — now exactly one, from `freezeGrowth`); (b) a **substring name matcher** that classified "Z" as can-grow via "Razor" (now word-based). If the brick is edited again, run both test files first and check the history-event counts — they are the canary.
- **Do not re-run the Tier 0 / Sdb decodes** or the beard-geometry verification — both are done and recorded. The beard lives in painted `head_color.dds` + M_Combinations; there is no M_Beard mesh and no beard joint, and that is settled.
- **Do not quote the GTA 6 growth claim.** GTA 6 has strand physics and no growth. The pre-release wiki claim was wrong.
- **Do not quote the old "no beard" claim.** It was wrong in conclusion (it searched names only, never looked at textures).
