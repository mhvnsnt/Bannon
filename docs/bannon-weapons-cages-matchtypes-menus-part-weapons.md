# Bannon — Weapons & Cages (part: weapons)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Workspace: `~/workspace/bannon-mods/` (3.3 GB),
`~/workspace/bannon-rings-6-8/`, `~/workspace/bannon-sdks/`, `~/workspace/bannon-tna-impact-ps2/`.

## 0. Owner correction — read this first (2026-11-22)

> "You don't have to build most of that stuff. Most of that stuff comes straight from the WWE 2K26 files."

Re-prioritised accordingly. **Do not build a 2K26 item from scratch when the file is in hand.**
The work order is now:

1. **Extract** — what is already in the 2K26 files (already-extracted/decoded base in the repo,
   plus the `.cak` arena packs on disk).
2. **Convert** — the in-hand 2K26-format mod weapons (`.mcd` → GLB, `.dds` → WebP, `.hkt` → Rapier collider).
3. **Pull free** — the few free packs not yet on disk (DUST — Patreon attachment, browser fetch).
4. **Build only** — what is genuinely NOT in the 2K26 files (six-sided ring, eight-sided ring/cage,
   TNA/Def Jam/AKI originals, a few mod-only cages).

Every table below carries the column **In 2K26 files?** with one of three values:

- **YES — extract** — the item is a stock 2K26 item. Its mesh/rules live in the 2K26 bakedfiles
  (`bakedfile01/02/03.cak` etc.) and/or in a `.cak` arena pack already on disk. The step is
  extraction + conversion, never modelling from scratch.
- **YES (modded 2K26 format)** — a modded variant of a 2K26 prop, already in hand as a real `.mcd`
  mesh. Convert it; do not remodel it.
- **NO — build only** — no 2K26 file for it exists (verified by search). Build it original in Bannon,
  or pull the named non-2K26 source.

### 0.1 Honest scope note — "in the 2K26 files" ≠ "in hand as a usable GLB"

The repo's already-extracted/decoded base is small: mapped 38.5% (52,119 files / 60.71 GB),
**extracted ≤1.8% (7,100 files / 2.90 GB), decoded ≤0.2%** (`docs/2K26-COVERAGE.md` v1.06,
2026-11-20, via `bannon-2k26-data-live-wiring.md`). The 7 unknown CAKs (bf51/56/57/60/61/80/100,
95.94 GB stored) are not even mapped. So for most stock items the honest status is:
**in the 2K26 files, not yet extracted to a GLB**. That is an extraction job (Aurora CAK Foundry /
`unarc` path — bf03 pulled in 17 min on 2026-11-20; one CAK at a time, 13–22 GB free each),
not a modelling job, and not a purchase. Nothing in this file claims a per-weapon mesh list
from inside an unopened `.cak` — `.cak` contents below are listed at archive level only
(`.arenaprofile` / `.cak` filenames + sizes, verified by `unzip -l` / `unrar l`).

Repo-access note: `gh` is not authed in this sandbox (`gh auth status`: not logged in), so the
repo was **not** re-read live here. Repo facts below are cited from the 2026-11-22 lanes that
did verify them against repo head `eb352e4` (`bannon-2k26-data-live-wiring.md`,
`bannon-2k26-mods-pull-in.md`, `bannon-actual-arenas/INVENTORY.md`).

---

## 1. What is already in the 2K26 files — the extraction base

### 1.1 Already extracted + decoded in the repo (usable now)

| Item | Repo path / file | Size / count | In 2K26 files? |
|---|---|---|---|
| 2K26 ring kit — 17 GLBs, textured | `assets/reference/wwe2k26/glb/arena/` — `ring_mat`, `apron01`, `apron01_sd2024`, `led_apron`, `corner_post`, `led_corner_post`, `turnbuckle` + covers, `rope` (×12), `barricade_modern_led`, `barricade_full_a/b`, `arena_chair`, `stadium_chair`, `floor`, `floor_mattress`, `titantron` | ~30 MB total; e.g. `barricade_modern_led.glb` 10,537,400 B / 48,448 tris; `ring_mat.glb` 5,200,276 B | **YES — extract (done)** — converted 2026-11-20 from `bakedfile01.cak`. The barricade is the usable guardrail — do not build a guardrail. |
| 37 real 2K26 arena profiles (data only, no geometry) | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` | 37 profiles | **YES — extract (done, profiles only)** — profiles carry part hashes/slot ids, no meshes. Geometry comes from the `.cak` lane (§1.2). |
| Match types — 33 types + rules registry | `assets/matchtypes/wwe2k26-match-types.json` + `BANNON_2K26_MATCHTYPES.html` (9.4 KB) | 33 match types | **YES — extract** — registry only / brick-open-PR (#174). Rule **values** are still missing: `MatchCreator/MatchCreatorTables.jsfb` 73,280 B, bf02 Tier 0, already extracted (~1.1 MB Tier 0 batch). Decode it first — it is the cheapest unlock and it carries the HIAC / Chamber / TLC / MITB / cage rule values. |
| Championships (99 belts) + MITB registry | `assets/creation/wwe2k26-championship-registry.json` + `BANNON_2K26_CHAMPIONSHIPS.html` (12.1 KB) | 99 belts, 12 logo groups | **YES — extract** — registry only. Belt display names MISSING (`.sdb` encrypted); belt art/geometry MISSING — **2.3 GB in bf01/02/03, not yet extracted**. The MITB briefcase geometry is in those CAKs. Extract; do not model a briefcase. |
| Bannon weapon system (data entries, procedural meshes) | `BANNON_WEAPONS` — steel chair, barbwire bat, baseball bat, shovel, table, ladder, steel steps, announce desk, wood crate, cardboard box (10 entries, pickup/swing/stamina tax/break); `src/components/wwe2k/MatchCreator.tsx` under-ring slots: chair / table / kendo / sledgehammer / bat | Data only | **YES — extract (meshes pending)** — the slots mirror 2K26 stock weapons. What is missing is **real 2K26 weapon meshes**, not the system. The `.mcd` packs in §2 supply real meshes for most of these slots; the rest come from the bakedfiles. |
| 2K26 clips / moves base | 97 clips landed (26 motions, 71.1 MB), 169 decoded, 932 verified moves, 4,829 clips in 26 banks | — | **YES — extract** — weapon swing/hit animation comes from this clip pipeline (AnimIT K26 decoder, MIT, vendored), not from weapon packs. No separate 2K26 weapon-animation mod was found. |

### 1.2 `.cak` arena packs on disk — extraction pending, NOT build jobs

All verified on disk 2026-11-22 (`unzip -l` / `unrar l`). None of their `.cak` geometry has been
converted to GLB yet — that is the extraction lane, using Aurora CAK Foundry / BakeIT.Core
(no hand-rolled CAK parsing) → YOBJ→GLB like the 2K19 arenas → Bannon arena JSON + re-skin to
Bannon canon. **Do not commit raw `.cak` files to the repo** — extract on the VM, commit GLB + JSON only.

| Pack (file on disk) | Size | `.cak` / profile inside | What it yields for weapons/cages | In 2K26 files? |
|---|---|---|---|---|
| `bannon-mods/arenas-free-pack-1-rev.zip` (Rev, FREE PACK #1) | 509 MB | `Rev_Free_Pack_2026.cak` **532,799,912 B** + 7 `.arenaprofile` incl. **`ELIMINATION CHAMBER 2026_byRev.arenaprofile` (566 B, slot 183, verified contents — `ProfileStart,183,DEFAULT,ELIMINATION CHAMBER 2026,…`)** + `Rev_0501_Amblance.propmaps` | **Elimination Chamber 2026 arena geometry** (chamber structure + pods) + Raw/SmackDown 2026 sets | **YES — extract.** This is the Chamber source. The dead OG Chamber zip (§3.3) is irrelevant now. |
| `bannon-mods/hell-in-a-cell-2009.zip` (TheRedWolf) | 72 MB / 74,731,344 B | `RedWolf_5_HIAC09.cak` **75,634,723 B** + `RedWolf_5_HIAC09.arenaprofile` (509 B) | **Hell in a Cell 2009 arena + cell structure geometry** | **YES — extract.** |
| `bannon-mods/tlc-2009-ses.zip` (SES) — RAR5, not a zip | 121 MB | `TLC2009_SEs.cak` **148,970,023 B** + `TLC 2009_888.arenaprofile` (550 B) + `TLC2009.propsprofile` (2,726 B) | **TLC arena; tables / ladders / chairs are the stock 2K26 TLC props** — extract the prop meshes, do not remodel table/ladder/chair | **YES — extract.** |
| `bannon-mods/wrestlemania-42-heisenfick.zip` (heisenfick) — RAR5 | 205 MB | `WRESTLEMANIA_42_MF.cak` 239,209,480 B + 4 `.arenaprofile` | WM42 arena set | **YES — extract** (arena; no cage/weapon claim). |
| `bannon-mods/wrestlemania-20.zip` (Bestintheworld) — RAR5 | 86 MB | `BITW_WM20.cak` 94,008,179 B + `Wrestlemania_20_BITW.arenaprofile` | WM20 arena set | **YES — extract** (arena). |
| `bannon-mods/wrestlemania-30.zip` (TheRedWolf) | 23 MB | `RedWolf_1_WrestleMania30.cak` 23,220,852 B | WM30 arena set | **YES — extract** (arena). |
| `bannon-mods/the-colosseum-xeno.zip` (Xeno) | 251 MB | `fbx_Colosseum_Flat.cak` 277,716,278 B + 2 `.arenaprofile` | Colosseum arena set | **YES — extract** (arena). |
| `bannon-mods/eras-2k26-b4g.zip` (B4G.TV) — RAR5, **PARTIAL** | 509 MB of ~1.59 GB | `ERAS.cak` 1,971,545,607 B declared, truncated ("Unexpected end of archive"); 24 `.arenaprofile` listed (WM 1–12, RAW 93, WCW sets, etc.) | Era arenas (incl. Halloween Havoc 98/99) | **YES — extract, after resume** — `curl -C -`, ~1.06 GB left. Do not re-download from scratch. |
| `bannon-mods/light-tube-deathmatch-propset.zip` (WILDJUMBO2K) | 5.3 KB / 5,325 B | `LIGHTTUBE.cak` 1,275 B + `.jsfb` propset (`PropsPositions.jsfb` 2,360 B, `PropsSet_ExtremeRules.jsfb` 32 B), 9 entries, 0 `.mcd` | Light-tube deathmatch propset placement | **YES (modded 2K26 format)** — propset → arena props; `.cak` → extract. |

**Extraction order (cages/weapons first):** Rev Free Pack (Chamber) → HIAC 2009 → TLC 2009 →
WM42/20/30 + Colosseum → ERAS resume. Per-mesh tri dump first, then decimation targets
(ring-kit plan). Re-skin all branding to Bannon canon — no WWE/AAA/IMPACT branding ships.

### 1.3 Stock 2K26 items — in the files, extraction pending (do NOT build)

These are stock 2K26 content. No individual GLB for them is in hand yet, because the bakedfiles
holding them are not yet extracted — but the files exist, so the step is extraction, never scratch modelling.

| Item | Evidence it is stock 2K26 | In 2K26 files? | Step |
|---|---|---|---|
| Steel chair, table, ladder, kendo stick, sledgehammer, baseball bat, shovel | `BANNON_WEAPONS` 10 entries + `MatchCreator.tsx` under-ring slots (chair/table/kendo/sledgehammer/bat); TLC 2009 `.cak` in hand (§1.2) | **YES — extract** | Extract stock prop meshes from bakedfiles / TLC `.cak`; where a mod `.mcd` already covers the slot (§2), convert that first — it is faster than waiting on the full CAK lane. |
| Steel steps (weapon + arena part) | `BANNON_WEAPONS` entry; arena steps default measured from 2K26 PropsSets (28/88 place two stairs at (+304.4, 0, ±304.4) cm) | **YES — extract** | Extract from PropsSets / bakedfiles; do not remodel. Placement already decided by owner (two staircases, 3 treads, stage side). |
| Announce desk / announce table, wood crate, cardboard box, barricade/guardrail | `BANNON_WEAPONS` entries; barricade already extracted as GLB (§1.1, 10.5 MB) | **YES — extract** | Barricade: done. Desk/crate/box: extract from bakedfiles. |
| Barbwire bat | `BANNON_WEAPONS` entry | **YES — extract** | Stock prop; extract. (Barbed-wire *variants* — trampoline, casket, door — are in the Golden Modders `.mcd` set, §2.) |
| Hell in a Cell (match + cell) | 33 match types registry; HIAC 2009 `.cak` in hand | **YES — extract** | §1.2 HIAC `.cak` → GLB; rule values from `MatchCreatorTables.jsfb` (§1.1). |
| Elimination Chamber (match + structure + pods) | 33 match types registry; Chamber 2026 profile + 532 MB `.cak` in hand | **YES — extract** | §1.2 Rev `.cak` → GLB; rule values from `MatchCreatorTables.jsfb`. |
| Steel cage (classic cage match) | 33 match types registry (cage match is a stock 2K26 match type) | **YES — extract** | Extract stock cage from bakedfiles. No separate cage `.cak` is in hand; do not build until the bakedfile check is done. Fallback mod (not pulled): CLASSIC STEEL CAGE MOD V2 (PWM matches category). |
| TLC / ladder match, Money in the Bank (match + briefcase) | 33 match types registry; TLC 2009 `.cak` in hand; MITB in championships registry (§1.1) | **YES — extract** | TLC: §1.2 `.cak`. MITB briefcase: belt geometry 2.3 GB in bf01/02/03 — extract. MITB cash-in rules: `MatchCreatorTables.jsfb` + Universe data. Ladder mesh also comes free with DUST (§3.1, Attitude Era Ladder). |
| Casket (match prop) | Golden Modders casket `.mcd` (§2) is a 2K26-format prop | **YES (modded 2K26 format)** | Convert `9299_Casket.mcd`, do not build. |
| Thumbtacks / thumbtack hazard | IRL BakeMe `.mcd` (§2) is a 2K26-format prop | **YES (modded 2K26 format)** | Convert `9426_Thumbtack.mcd` + `9431_Thumbtacks_Pouch.mcd`. |

---

## 2. 2K26 weapons already in hand as real meshes — convert, do NOT rebuild

All files below were verified by `unzip -l` (entry counts + `.mcd` sizes) on 2026-11-22.
Format per pack: `.mcd` + `.mtls` = Bake Me mesh + material; `.dds` = textures (→ WebP via
texconv / ToFromDDS); `.hkt` = Havok collision (reference only — rebuild the collider in Rapier,
do not ship Havok data); `.jsfb` PropConfig = placement/config.
Conversion path for every `.mcd`: `.mcd` → GLB (Bake Me path) → `BANNON_WEAPONS` entry.

### 2.1 GOLDEN MODDERS Move/Weapon Pack — WILDJUMBO2K / Armitage

- **File:** `~/workspace/bannon-mods/golden-modders-move-weapon-pack.zip` — **132,247,001 B (127 MB)**,
  533 entries, 288,501,833 B uncompressed. **PULLED+VERIFIED.** Free post on Patreon
  (2026-11-02, https://www.patreon.com/WildJumbo2K/posts/golden-modders-174118541) — no payment.
- **11 `.mcd` files (8 distinct meshes; table/guitar duplicated across "choose 1" variants):**

| Weapon / prop | `.mcd` file(s) inside the zip | `.mcd` size(s) | In 2K26 files? |
|---|---|---|---|
| Table — chair bundle **with Legos** | `…/1 - CHOOSE 1 TABLE REPLACEMENT/Chair bundle with legos/0005_table/0005_table.mcd` (+ ` - Copy`, ` - Copy (2)` variants) | 10,977,216 B; 2,043,024 B; 8,543,448 B | **YES (modded 2K26 format)** |
| Table — chair bundle **without Legos** | `…/Chair bundle without legos/0005_table/0005_table.mcd` (+ copies) | 2,281,792 B; 2,043,024 B; 8,543,448 B | **YES (modded 2K26 format)** |
| Barbed-wire trampoline (safety cone) | `…/2 - BARBED WIRE TRAMPOLINE (safety cone)/0046_Safety_Cone/0046_Safety_Cone.mcd` | 7,271,812 B | **YES (modded 2K26 format)** |
| Chair with light tubes (Elias guitar) | `…/3 - CHAIR WITH LIGHTTUBES (guitar)/6333_Elias_Samson_Guitar/6333_Elias_Samson_Guitar.mcd` (+ Copy) | 3,042,568 B; 1,162,668 B | **YES (modded 2K26 format)** |
| Barbed-wire casket (casket-match replacement) | `…/4 - BARBED WIRE CASKET (casket match replacement)/9299_Casket/9299_Casket.mcd` | 3,898,008 B | **YES (modded 2K26 format)** |
| Board with tubes and wires (large door) | `…/5 - BOARD WITH TUBES AND WIRES (door)/4412_Large_Door_Breakable/4412_Large_Door_Breakable.mcd` | 7,969,712 B | **YES (modded 2K26 format)** |
| (Also in pack: modded moves — Chaos Theory Backbreaker, Military Press GTS, Rainmaker variations, etc. — `.move` + `.clip`; moves, not weapons, decode via AnimIT K26.) | | | |

### 2.2 JUMBO'S DEATHMATCH STARTER PACK vol.1 — WILDJUMBO2K

- **File:** `~/workspace/bannon-mods/jumbo-deathmatch-starter-pack-vol1.zip` — **17,591,751 B (17 MB)**,
  93 entries. **PULLED+VERIFIED.** Free (PWM, 529 dl).

| Weapon | `.mcd` file | `.mcd` size | In 2K26 files? |
|---|---|---|---|
| Light-tube table | `…/1 - LIGHT TUBE TABLE/0005_table/0005_table.mcd` | 8,871,252 B | **YES (modded 2K26 format)** |
| Light-tube bundle (door) | `…/2 - LIGHT TUBE BUNDLE (door)/4412_Large_Door_Breakable/4412_Large_Door_Breakable.mcd` | 6,055,340 B | **YES (modded 2K26 format)** |
| Japanese-style chair / Royal Rumble chair ×3 colours | `…/3 - JAPANESE STYLE CHAIR (royal rumble chair)/{black,blue,brown}/4328_Royal_Rumble_Chair/4328_Royal_Rumble_Chair.mcd` | 710,540 B ×3 (same mesh, 3 colourways) | **YES (modded 2K26 format)** |
| Light-tube crutch (Elias guitar) | `…/4 - LIGHT TUBE CRUTCH (guitar)/6333_Elias_Samson_Guitar/6333_Elias_Samson_Guitar.mcd` | 1,152,172 B | **YES (modded 2K26 format)** |

### 2.3 ICEPICK RULZ! Weapons Pack — WILDJUMBO2K

- **File:** `~/workspace/bannon-mods/icepick-rulz-weapons-pack.zip` — **14,160,934 B (14 MB)**,
  58 entries. **PULLED+VERIFIED.** Free (PWM, 201 dl).

| Weapon | `.mcd` file | `.mcd` size | In 2K26 files? |
|---|---|---|---|
| Bamboo sword / kendo stick ×2 variations (lighter / darker) | `…/1.1 - BAMBOO SWORD variation 1…/4112_Kendo_Stick/4112_Kendo_Stick.mcd` and `…/1.2 - …variation 2…/4112_Kendo_Stick.mcd` | 257,392 B ×2 | **YES (modded 2K26 format)** |
| Icepick (clown horn prop id 4124) | `…/2 - ICEPICK/4124_Clown_Horn/4124_Clown_Horn.mcd` | 52,656 B | **YES (modded 2K26 format)** |
| Crowbar (juggling-pin prop id 4128) ×2 | `…/3 - CROWBAR/4128_Juggling_Pin/4128_Juggling_Pin.mcd` (+ Copy) | 16,848 B; 21,936 B | **YES (modded 2K26 format)** |

### 2.4 RUNNING WITH SCISSORS Weapons Pack — WILDJUMBO2K

- **File:** `~/workspace/bannon-mods/running-with-scissors-weapons-pack.zip` — **7,576,807 B (7.3 MB)**,
  25 entries. **PULLED+VERIFIED.** Free (PWM, 197 dl).

| Weapon | `.mcd` file | `.mcd` size | In 2K26 files? |
|---|---|---|---|
| Clown shoe | `…/4125_Clown_Shoe/4125_Clown_Shoe.mcd` | 188,000 B | **YES (modded 2K26 format)** |
| Large door | `…/4412_Large_Door_Breakable/4412_Large_Door_Breakable.mcd` | 9,219,980 B | **YES (modded 2K26 format)** |

### 2.5 Halloween Pumpkin Weapon Prop — WILDJUMBO2K

- **File:** `~/workspace/bannon-mods/halloween-pumpkin-weapon-prop.zip` — **2,625,646 B (2.6 MB)**,
  12 entries, 1 `.mcd`. **PULLED+VERIFIED.** Free (PWM, 45 dl).

| Weapon | `.mcd` file | `.mcd` size | In 2K26 files? |
|---|---|---|---|
| Large door (pumpkin prop) | `HALLOWEEN PUMPKIN (@WildJumbo2K)/4412_Large_Door_Breakable/4412_Large_Door_Breakable.mcd` | 1,652,808 B | **YES (modded 2K26 format)** |

### 2.6 IRL BakeMe Folder (thumbtacks) — JackCrimsonCAWs

- **File:** `~/workspace/bannon-mods/irl-bakeme-folder.zip` — **2,660,682 B (2.6 MB)**,
  14 entries, 2 `.mcd`. **PULLED+VERIFIED.** Free (PWM, 101 dl).

| Weapon | `.mcd` file | `.mcd` size | In 2K26 files? |
|---|---|---|---|
| Thumbtack (single) | `BakeMe/Props/9426_Thumbtack/9426_Thumbtack.mcd` | 12,984 B | **YES (modded 2K26 format)** |
| Thumbtacks pouch | `BakeMe/Props/9431_Thumbtacks_Pouch/9431_Thumbtacks_Pouch.mcd` | 64,856 B | **YES (modded 2K26 format)** |

This is the deathmatch floor hazard Bannon lacks — and it is already a 2K26-format mesh.
It also covers the "loose thumbtacks" part of the Chainsaw Gnarly set (§3.2) without needing Gnarly.

### 2.7 Other 2K26-format props already in hand (not weapons, but weapon-adjacent)

| Prop | File | Size | In 2K26 files? |
|---|---|---|---|
| Enzo & Cass microphone (prop, usable as a weapon prop) | `EnzoAndCassPorts.zip` (1,087,078,576 B / 1.1 GB) → `EnzoAndCassPorts/Files/Props/7962_Enzo_Cass_Microphone/7962_Enzo_Cass_Microphone.mcd` + `.mtls` + `.dds` + Havok `.hkt` | `.mcd` 26,632 B | **YES (modded 2K26 format)** |
| Elias guitar (character port, same 6333 mesh as §2.1/§2.2) | `EliasPorts.zip` (174,441,842 B / 167 MB) — character `.mcd`s only, no separate prop file | — | **YES (modded 2K26 format)** — via §2.1/§2.2 |
| Dexter Move Pack (10 moves, `.move` + `.clip` + `Defs/*.json`) | `dexter-move-pack.zip` — 1.7 MB | — | **YES — extract** — moves, not weapons. Decode `.clip` via AnimIT K26. |

### 2.8 Distinct weapon meshes in hand — deduped count

Counting distinct prop IDs across §2.1–§2.6 (duplicates across packs are the same 2K26 prop id):
**0005 table, 0046 safety cone / barbed-wire trampoline, 4112 kendo stick, 4124 clown horn / icepick,
4125 clown shoe, 4128 juggling pin / crowbar, 4328 Royal Rumble chair, 4412 large door,
6333 Elias guitar, 9299 casket, 9426 thumbtack, 9431 thumbtacks pouch, 7962 microphone = 13 distinct
2K26-format weapon/prop meshes**, plus the 10 `BANNON_WEAPONS` data entries (§1.1) they map onto.
No modelling needed for any of these 13 — conversion only.

---

## 3. Missing / not yet in hand — pull free first, build only as fallback

### 3.1 Pullable for free (not yet on disk) — pull, do NOT build

| Item | Contents | Source / licence / price | Status + next step | In 2K26 files? |
|---|---|---|---|---|
| **DUST Weapons Pack** (SMashZ) | Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder | Patreon, **free post** — https://www.patreon.com/smashz/posts/dust-weapons-wwe-161366364 — "DUST Weapons Pack is Now Available for Free! … Download the pack from the attachment below." (verified by web search 2026-11-22) | **NOT in hand.** Patreon attachment — needs a logged-in browser fetch (subagent cannot do browser sign-in; parent to arrange). Do NOT bypass a paywall — there is none; it is a free attachment behind a login. | **Mixed:** table + ladder are stock 2K26 (extract anyway — §1.3); **hammer + flash grenade have no stock 2K26 equivalent identified** — DUST is the only source for those two. If the fetch fails, hammer = reskin of the stock sledgehammer mesh; grenade = build-only (small original prop). |
| Chair Variants (meowfin) | Chair re-skins, 42 files / 35 MB (`.dds` + PNGs + `.mtls`) | PWM, Mega folder `XrARhAhL` (278 dl) — free, Mega-blocked | **NOT in hand.** Needs Mega client (`megatools`/`mega-cmd`) or browser agent with a free Mega account. | **YES (modded 2K26 format)** — re-skin of the stock chair; extract stock chair first and this becomes optional. |
| 2K26 Lightsaber Pack (Reave) | Lightsabers | PWM, Mega `QfVQmYqb` (161 dl) — free, Mega-blocked | **NOT in hand.** Same Mega step as above. | **NO — build only** if wanted — novelty weapon, no 2K26 stock equivalent. Lowest priority. |
| T-MAX_X-H's JCW Arena (and Weapons) | Arena + weapons | PWM, Mega `kgthxKSD` (125 dl) — free, Mega-blocked | **NOT in hand.** Mega step. | **YES (modded 2K26 format)** — weapons inside are 2K26-format; pull when Mega is set up. |
| Night of Champions 2023 + Elimination Chamber 2022 (TheRedWolf) | Arena pack incl. a second Chamber arena | PWM, Drive file `1QvhHmB2PlE4qPRvgNkHxP1nzbMJ1YXZl` (197 dl) — free, Drive file (curl-able like §1.2) | **NOT in hand.** Pull with the Drive direct-download method. | **YES — extract** — second Chamber source; backup to the Rev Chamber (§1.2). |
| Tribute Move Boizzz / 9-9 Game Update Match (TheGougus) | Big move packs (426 MB / 317.5 MB) | PWM, Mega folders — free, Mega-blocked | **NOT in hand.** Mega step. Moves, not weapons. | **YES — extract** (2K26 clips). |

### 3.2 NOT in hand, no direct download found — pull-or-build (do NOT buy unasked)

| Item | Contents (as reported) | Source as found | In 2K26 files? | Step |
|---|---|---|---|---|
| **Chainsaw Gnarly weapons** | Thumbtack chair, spiked 2×4, thumbtack bat, loose thumbtacks, wooden skewers, usable guardrail/barricade | Via creator's Twitter/Patreon, per Facebook reel https://www.facebook.com/reel/1673190140414285/ — **direct URL not found, price/link not verified** | **NO — build only** (mod-only set) — BUT do not build from scratch: loose thumbtacks are already in hand (§2.6); guardrail/barricade is already extracted (§1.1); thumbtack chair/bat/2×4 = in-hand chair (§2.2, 4328) + stock bat + thumbtack mesh (§2.6) composited. Spiked 2×4 + wooden skewers = small original builds *only if* Gnarly cannot be pulled. | Composite from in-hand meshes first; creator channel is the pull step. |
| Six-sided ring mod (ChucketCharls64, AAA/IMPACT look) | Working six-sided ring in 2K26 | Patreon early access, **$5/mo + Discord** — no public download found anywhere (PWM / Patreon / X / Operation Sports, 2026-11-22). **Do NOT bypass the paywall.** | **NO — build only** (see §4.1). Owner call whether to join Patreon or wait for free. | Already built original (§4.1). |

### 3.3 Paid-list-only — do NOT keep checking (owner rule, 2026-11-22)

| Item | Contents | Price / source | In 2K26 files? |
|---|---|---|---|
| DUST is **NOT** in this section — it is free (§3.1). The paid JustSMash packs are: **Blood & Ash** (1,573 dl), **Halloween Hardware** | Weapon packs | Patreon (JustSMash / SMashZ) — price/tier not verified; on the one-time paid list in `bannon-paid-mods-watchlist.md` | **NO — build only** if ever wanted. Overlap: most contents duplicate §2 (tables, light tubes, chairs). Wait for free or pay later — do not chase. |
| SMashZ other packs: Street Fight Arsenal (brick pallet, steel pipe, double table, pool table), Ringside Weapons Pack (chair-bridged ladder, barbed-wire door, small ladder, steel barricade bridge), Steel Steps Pack, Glass Weapons, Custom Weapons V1 (16 weapons), Barbed Wire Mayhem | As listed | Patreon/Discord "All Tier members" — paid, prices not verified | **Mixed:** ladders/tables/doors/steps are stock 2K26 (**YES — extract**); brick pallet / steel pipe / glass / barbed-wire variants are **NO — build only** (composite from in-hand meshes). Listed once here; do not keep checking. |
| Prince — bracelet tacks (CM Punk showcase, replaces thumbtacks) | Tacks variant | Patreon $10/mo (Prince) | **NO — build only** — thumbtacks already in hand (§2.6); a bracelet-tacks variant is a re-skin, not a new build. |

### 3.4 Dead link — closed, do not re-attempt

| Item | File | Size | Finding |
|---|---|---|---|
| OG Elimination Chamber (fixed `.cak`) | `~/workspace/bannon-mods/og-elimination-chamber-fixed.zip` | **1,652 B — HTML** (`<title>Error 404 (Not Found)!!1</title>`) | **Dead Drive 404, confirmed dead twice** (2026-11-19 hunt + 2026-11-22). **Do not re-attempt. Do not build a Chamber because this link is dead** — the Chamber is already in hand via the Rev pack (§1.2: profile + 532 MB `.cak`). |

---

## 4. BUILD ONLY — genuinely NOT in the 2K26 files

This is the complete build list. Everything not on this list comes from the 2K26 files (§1–§3).

### 4.1 Rings / cages — the build list (and what is already built)

| Item | Status | File / spec | In 2K26 files? |
|---|---|---|---|
| **UFC-style octagon CAGE** | **BUILT — in hand** | `~/workspace/bannon-rings-6-8/glb/eightsided_cage.glb` — **60,308 B, 660 tris**, meshes: mat, skirt, posts, turnbuckle_pads, cage_fence, steel_steps. Translucent dark fence panels instead of ropes. UE spec: `EBannonRingShape::Octagon`, `octagon.json`, 914.4 cm / 30 ft across (UFC size), cage 6 ft high, mesh panels, no ropes, no turnbuckles (book: OCTAGON League, Jager's teenage MMA cage, `canon/05a:12`). Builder: `bannon-rings-6-8/build_rings.py` (generalised from Bannon's `build_sixsided_ring.py`). Renders verified: `renders/eight_cage_wide.png` + `eight_cage_close.png` (1280×720). | **NO — build only.** No octagon mod exists (PWM "Octagon": 3 results, none a ring; UFC Arena 2K23/2K22 are Mega-hosted octagon *arenas* for older 2K games, reference only). **Do not rebuild — it is done.** Remaining: wire into creator/collision/camera; rebrand to Bannon canon. |
| **Eight-sided RING (roped octagon)** | **BUILT — in hand** | `~/workspace/bannon-rings-6-8/glb/eightsided_ring.glb` — **100,628 B, 1,140 tris**, meshes: mat, skirt, posts, ropes, turnbuckle_pads, steel_steps. 30 ft corner-to-corner, side 3.499 m, mat 1.067 m (2K26 scale). Renders: `renders/eight_ring_wide.png` + `eight_ring_close.png`. | **NO — build only.** PWM "eight-sided": 0 results. Real-world template: FightBro Competition Octagon Ring (ropes + panels). Proposed for OCTAGON (owner-choice; the cage above is the book house form). **Do not rebuild — it is done.** |
| **Six-sided ring ×3 looks** | **BUILT — in hand** | `~/workspace/bannon-rings-6-8/glb/sixsided_aaa.glb` (77,384 B), `sixsided_impact.glb` (77,436 B), `sixsided_bannon.glb` (77,404 B) — **864 tris each**, 6 meshes, 18 ft corner-to-corner, 9 ft/side, mat 1.016 m, 3 ropes at 20/38/56 in, 6 posts. Renders: 6 PNGs (wide + close per look). | **NO — build only.** Owner 2026-11-22: "They're not in the WWE 2K files." PWM six-sided/hexagon: 0 results. The 2K26 mod is ChucketCharls64's, Patreon $5/mo, no public download (§3.2). **Do not rebuild — built.** Remaining: wire into creator (hex rope physics + Rapier collision + 6 corners, port `vendetta_ring.cpp` angle math `360/sides`); rebrand AAA/IMPACT looks to Bannon canon (LUCHA ETERNAL six-sided is owner-confirmed canon). |
| **Def Jam Face Club six-sided ring (GLB)** | **BUILT — in hand (new since INVENTORY.md)** | `~/workspace/bannon-rings-6-8/glb/faceclub_ring.glb` (76K) + `faceclub_arena.glb` (607K), built 2026-11-22 20:27 — *not* in the `bannon-rings-6-8/INVENTORY.md` table (written before they landed). Source params: Def Jam Vendetta recomp (GPL-3.0), `standard/arenas/THE FACE CLUB SIX SIDES/arena.json` — 6 sides, rope distance 35 dm, mat height 10.5 dm, rope heights 24.1/19.3/14.5 dm, apron inner 34 / line 38.5 / outer 43 dm; `model.arena` 2,774,816 B kept as source. | **NO — build only (Def Jam, not 2K26).** GPL-3.0: keep vendetta-derived code in a clearly-marked file with the licence notice; do not silently fold it into proprietary code. |
| **TNA six-sided ring** | NOT built — extraction lane open | Source in hand: TNA Impact! PS2, `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/tna-impact-ps2.rar` — **3,516,743,481 B, 36 pieces, SHA-256 `edc27224…`, 36/36 piece hashes OK**; Bannon PR #382 (DRAFT, pieces not yet in repo — needs git-auth machine). PS2 archive format not decoded yet. | **NO — build only (TNA, not 2K26).** Extract the ring geometry from the TNA archive when the format lane lands; until then the §4.1 six-sided GLBs above are the stand-in. Do not remodel a six-sided ring from scratch — one already exists. |

### 4.2 Other cages / match structures — build only if wanted

| Item | In 2K26 files? | Step |
|---|---|---|
| Punjabi Prison (bamboo cage) | **NO** — PWM lists it as a **2K25** mod (bamboo cage, `.mcd` + `.mtls` + `.dds`, Mega-hosted), not 2K26 stock. Not pulled (Mega-blocked). | Pull the 2K25 mod when Mega is set up, **or** build original: bamboo cage from the HIAC/cage geometry (§1.2) + bamboo texture. Do not build before checking the bakedfiles for a stock cage first. |
| Ultimate X (TNA) | **NO** — PWM: Ultimate X 2K24 mod (TNA). Not in 2K26 stock. | Pull the 2K24 mod or build original (X-structure above a six-sided ring — needs the §4.1 hex ring as its base). |
| Dumpster match | **NO** — PWM: Dumpster Match 2K25/2K24 mods. Not in 2K26 stock. | Pull the mod or build original (dumpster = box prop; extract a stock container mesh first if one exists in the bakedfiles). |
| War Games (double ring + cage) | **NOT CONFIRMED in 2K26 files** — PWM lists WCW WAR GAMES 2000 as a mod; no 2K26-stock War Games file identified in hand. | Check bakedfiles / `MatchCreatorTables.jsfb` before any build. If absent, build = two four-sided rings + cage from §1.1 ring-kit GLBs (reuse, do not remodel the ring). |
| Casket match (structure) | Casket prop: **YES (§2.1)**. Full casket-match mod (Darby Allin Casket Match, PWM) not pulled. | Convert the casket `.mcd`; the match is rules + the prop, not a new structure. |
| Light-tube ropes / barbed-wire ropes / ring destruction (mat tear → boards → barbed-wire netting) | **NO** — Ultra Violence design (unreleased game, study only). Not a 2K26 feature. | **Build only, Bannon-original** — Create-A-Ring per-side rope choice (barbed wire / no ropes / light tubes) is already scoped as PR #118 work. Do not copy UV assets (none exist to copy). |

### 4.3 Weapons from other games — no meshes in hand; design reference only

Nothing below ships a weapon mesh. All are **code/tools only, bring-your-own-copy** — do not
present any of them as a weapon file in hand, and do not copy proprietary code/assets
(owner direction, 2026-11-22: study design/systems only).

| Game | What is actually in hand | Licence | Weapons in hand? | In 2K26 files? |
|---|---|---|---|---|
| Def Jam Vendetta (recomp v0.7.3) | `bannon-mods/def-jam-vendetta-recomp-main.zip` 49 MB (459 files) + `bannon-sdks/defjam-hctp/hctp-recomp` 6.2 MB (v0.3.7) — source only, no game files | GPL-3.0 | **None.** No weapon meshes. (Six-sided arena params only, §4.1.) | **NO** — Def Jam weapons, if wanted, are **build only** (original geometry). |
| Def Jam: Fight for NY — HCTP | `bannon-sdks/defjam-hctp/hctp-recomp` (above) | GPL-3.0 | **None.** | **NO — build only.** |
| TNA Impact! (PS2, 2008) | 3.5 GB RAR, 36 pieces, staging in hand (§4.1); archive not decoded | Commercial game (owner's copy) | **None yet.** TNA weapon set is inside the undecoded archive — no per-weapon list can be honestly given until extraction lands. | **NO** — extract from TNA archive when decoded, else **build only**. |
| WWF No Mercy / VPW2 (AKI, N64) | `bannon-sdks/aki/` — `WWFNoMercyRecomp` 23 MB v0.3.2, `VPW2Recomp` 21 MB v0.3.2, `vpw2-decomp` 42 MB, `VPWStudio` 71 MB (MIT tool) — code only, no ROM | GPL-3.0 (recomps); **vpw2-decomp: NO licence — reference only, do not copy its code** | **None.** No weapon meshes. | **NO — build only** (AKI weapon behaviour is the design reference: pick up / strike / throw / place). |
| Tekken (3 / 6 / DR, Urban Reign) | `bannon-sdks/tekken/` — recomp code only | Per-repo (Tekken 6 recomp: no licence — reference only) | **None.** Tekken is not a weapons wrestling game; no weapon lane. | **N/A — build only** if ever needed; not a priority. |
| WWE 2K14 / 2K16 (recomps) | `bannon-sdks/wwe2k/` — `wwe2k14-recomp` 11 MB v1.0.1 (BSD-3-Clause), `wwe2k16-pc` 5.3 MB (no top-level licence) — code only | See left | **None.** No assets. | Older-2K weapons would be **extract from those games' files**, not build — but no game copy is in hand here, so this is a future lane, not a build job. |
| Neckbreaker: Visceral Pro Wrestling (Steve Masson) | Nothing downloadable — **unreleased, Steam app 3083730, date TBA** | — | **None.** Study Steam page + trailers only. Weapons in its design: tables, light tubes, 20 ft ladder. | **NO** — all three overlap stock 2K26 (**YES — extract**, §1.3). Study the *feel*, extract the meshes from 2K26. |
| Casual Pro Wrestling ($14.99 Steam, app 1521100) | Nothing in hand — **not free; $14.99 on Steam**. (TapTap "free APK" claim is unverified — do not download a Steam game from a third-party APK mirror.) | Commercial | **None.** Study only. Weapons: breakable tables/brooms, stackable tables, throw/place verbs. | **NO** — tables/brooms overlap 2K26 stock (**YES — extract**); the *verbs* (throw / place / break, debris persists) are a **build-only systems job** (PR #118), not a mesh job. |
| Ultra Violence / ULTRAVIOLENCE (Gackdaw) | Nothing downloadable — **unreleased, no publisher, no date** | — | **None.** Study articles only. Create-A-Weapon, light-tube ropes, six table scaffoldings, mat-tear ring destruction. | **NO — build only** (Bannon-original systems, §4.2). |

---

## 5. Summary table — every weapon / cage

"In 2K26 files?" is the deciding column. **YES = extract/convert, never build. NO = build only.**

| Weapon / cage | In hand? | Path / size | Source | Licence / price | In 2K26 files? | Missing / build step |
|---|---|---|---|---|---|---|
| Steel chair (stock) | Data only (no GLB yet) | `BANNON_WEAPONS` entry (repo) | 2K26 stock slot | Commercial source (owner's extracted base) | **YES — extract** | Extract stock chair mesh from bakedfiles; Royal Rumble chair `.mcd` (§2.2) converts first |
| Royal Rumble chair ×3 colours | **Y** | `bannon-mods/jumbo-deathmatch-starter-pack-vol1.zip` (17 MB) → `4328_Royal_Rumble_Chair.mcd` 710,540 B ×3 | WILDJUMBO2K, PWM free (529 dl) | Free mod | **YES (modded 2K26 format)** | `.mcd`→GLB, `.dds`→WebP, `.hkt`→Rapier |
| Table (stock) | Data only | `BANNON_WEAPONS` entry | 2K26 stock slot | Commercial source | **YES — extract** | Extract from bakedfiles / TLC `.cak`; light-tube table `.mcd` (§2.2) converts first |
| Light-tube table | **Y** | Jumbo vol.1 → `0005_table.mcd` 8,871,252 B | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Table — chair bundle w/ Legos | **Y** | Golden Modders (127 MB) → `0005_table.mcd` 10,977,216 B (+ variants) | WILDJUMBO2K/Armitage, free Patreon post | Free | **YES (modded 2K26 format)** | Convert (choose 1 variant) |
| Table — chair bundle w/o Legos | **Y** | Golden Modders → `0005_table.mcd` 2,281,792 B (+ variants) | Same as above | Free | **YES (modded 2K26 format)** | Convert (choose 1 variant) |
| Unreal Table (DUST) | N | — | SMashZ, Patreon free post | **Free** (attachment, login-gated) | **YES — extract** (table is stock) | Browser fetch of DUST; stock table extraction covers the slot meanwhile |
| Ladder (stock + Attitude Era) | Data only | `BANNON_WEAPONS` entry | 2K26 stock slot | Commercial source | **YES — extract** | Extract from bakedfiles / TLC `.cak`; DUST Attitude Era Ladder (§3.1) is the era variant |
| Kendo stick / bamboo sword ×2 | **Y** | Icepick Rulz (14 MB) → `4112_Kendo_Stick.mcd` 257,392 B ×2 | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Sledgehammer (stock) | Data only | `MatchCreator.tsx` under-ring slot | 2K26 stock slot | Commercial source | **YES — extract** | Extract stock mesh; Dominik's Hammer (DUST) is the variant — fetch DUST |
| Dominik's Hammer (DUST) | N | — | SMashZ, Patreon free post | **Free** (attachment) | **NO stock equivalent** — DUST-only | Browser fetch of DUST; fallback = reskin stock sledgehammer |
| Baseball bat (stock) | Data only | `BANNON_WEAPONS` entry | 2K26 stock slot | Commercial source | **YES — extract** | Extract stock mesh |
| Barbwire bat (stock) | Data only | `BANNON_WEAPONS` entry | 2K26 stock slot | Commercial source | **YES — extract** | Extract stock mesh |
| Shovel (stock) | Data only | `BANNON_WEAPONS` entry | 2K26 stock slot | Commercial source | **YES — extract** | Extract stock mesh |
| Crowbar | **Y** | Icepick Rulz → `4128_Juggling_Pin.mcd` 16,848 B (+ Copy 21,936 B) | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Icepick (clown horn) | **Y** | Icepick Rulz → `4124_Clown_Horn.mcd` 52,656 B | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Clown shoe | **Y** | Running with Scissors (7.3 MB) → `4125_Clown_Shoe.mcd` 188,000 B | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Large door (breakable) | **Y** | Jumbo vol.1 `4412_Large_Door_Breakable.mcd` 6,055,340 B; also Running w/ Scissors 9,219,980 B; Golden Modders 7,969,712 B; Halloween Pumpkin 1,652,808 B (same prop id, 4 variants) | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Convert one variant (pick by look); others are alternates |
| Elias guitar / light-tube crutch | **Y** | Jumbo vol.1 `6333_Elias_Samson_Guitar.mcd` 1,152,172 B; Golden Modders 3,042,568 B (+ Copy 1,162,668 B) | WILDJUMBO2K/Armitage, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Barbed-wire trampoline (safety cone) | **Y** | Golden Modders → `0046_Safety_Cone.mcd` 7,271,812 B | WILDJUMBO2K/Armitage, free | Free mod | **YES (modded 2K26 format)** | Convert |
| Barbed-wire casket | **Y** | Golden Modders → `9299_Casket.mcd` 3,898,008 B | WILDJUMBO2K/Armitage, free | Free mod | **YES (modded 2K26 format)** | Convert (casket-match prop) |
| Thumbtack + thumbtacks pouch | **Y** | IRL BakeMe (2.6 MB) → `9426_Thumbtack.mcd` 12,984 B; `9431_Thumbtacks_Pouch.mcd` 64,856 B | JackCrimsonCAWs, free | Free mod | **YES (modded 2K26 format)** | Convert (floor hazard) |
| Microphone (Enzo & Cass prop) | **Y** | `EnzoAndCassPorts.zip` (1.1 GB) → `7962_Enzo_Cass_Microphone.mcd` 26,632 B | Foltzyyy, free direct download | Free mod | **YES (modded 2K26 format)** | Convert (prop weapon) |
| Flash Grenade (DUST) | N | — | SMashZ, Patreon free post | **Free** (attachment) | **NO stock equivalent** — DUST-only | Browser fetch of DUST; fallback = small original build |
| Steel steps (weapon) | Data only | `BANNON_WEAPONS` entry; placement measured from 2K26 PropsSets | 2K26 stock | Commercial source | **YES — extract** | Extract from PropsSets/bakedfiles |
| Announce desk / table | Data only | `BANNON_WEAPONS` entry | 2K26 stock | Commercial source | **YES — extract** | Extract from bakedfiles |
| Wood crate / cardboard box | Data only | `BANNON_WEAPONS` entries | 2K26 stock | Commercial source | **YES — extract** | Extract from bakedfiles |
| Guardrail / barricade | **Y (GLB)** | Repo `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb` 10,537,400 B / 48,448 tris (+ `barricade_full_a/b.glb` ~54 KB) | 2K26 `bakedfile01.cak` | Commercial source | **YES — extract (done)** | Already extracted — wire as usable guardrail (covers Gnarly's guardrail) |
| Light-tube propset | **Y** | `light-tube-deathmatch-propset.zip` (5.3 KB) → `LIGHTTUBE.cak` 1,275 B + `.jsfb` propset | WILDJUMBO2K, free | Free mod | **YES (modded 2K26 format)** | Propset → arena props; `.cak` → extract |
| Chainsaw Gnarly set (tack chair, spiked 2×4, tack bat, skewers) | N (partial cover in hand) | — | Creator Twitter/Patreon; direct URL not found | Not verified — **do not buy unasked** | **NO — build only** | Composite from in-hand chair/bat/thumbtack (§2); spiked 2×4 + skewers = small original builds only if Gnarly unpullable |
| Blood & Ash / Halloween Hardware | N — **paid-list-only** | — | JustSMash Patreon | Paid — do not keep checking | **NO — build only** if ever wanted | Wait for free / pay later; contents mostly duplicate §2 |
| Hell in a Cell (match + cell) | **Y (`.cak`, not yet GLB)** | `bannon-mods/hell-in-a-cell-2009.zip` (72 MB) → `RedWolf_5_HIAC09.cak` 75,634,723 B + `.arenaprofile` | TheRedWolf, PWM free (393 dl) | Free mod; cell is 2K26 stock geometry | **YES — extract** | `.cak` → GLB (CAK Foundry); rules from `MatchCreatorTables.jsfb` |
| Elimination Chamber (match + structure) | **Y (profile + `.cak`, not yet GLB)** | `bannon-mods/arenas-free-pack-1-rev.zip` (509 MB) → `ELIMINATION CHAMBER 2026_byRev.arenaprofile` 566 B (slot 183) + `Rev_Free_Pack_2026.cak` 532,799,912 B | Rev, PWM free (724 dl) | Free mod; Chamber is 2K26 stock | **YES — extract** | `.cak` → GLB; rules from `MatchCreatorTables.jsfb`. OG fixed zip is dead HTML — ignore it |
| Steel cage (classic) | N (no separate file) | — (stock, in bakedfiles) | 2K26 stock match type | Commercial source | **YES — extract** | Extract stock cage from bakedfiles; fallback mod CLASSIC STEEL CAGE MOD V2 (PWM, not pulled) |
| TLC (match; tables/ladders/chairs) | **Y (`.cak`, not yet GLB)** | `bannon-mods/tlc-2009-ses.zip` (121 MB, RAR5) → `TLC2009_SEs.cak` 148,970,023 B + `.arenaprofile` + `.propsprofile` | SES, PWM free (567 dl) | Free mod; TLC is 2K26 stock | **YES — extract** | `.cak` → GLB; rules from `MatchCreatorTables.jsfb` |
| Money in the Bank (match + briefcase) | Registry only (no GLB yet) | Championships+MITB registry (repo); briefcase geometry in bf01/02/03 (2.3 GB, not extracted) | 2K26 stock | Commercial source | **YES — extract** | Extract bf01/02/03 belt/MITB geometry; ladder from TLC `.cak` / DUST |
| UFC octagon CAGE | **Y (built GLB)** | `bannon-rings-6-8/glb/eightsided_cage.glb` 60,308 B / 660 tris | Bannon-built (`build_rings.py`); UE spec `octagon.json` 914.4 cm | Bannon-original | **NO — build only (done)** | Wire into creator/collision/camera; rebrand to canon. Do not rebuild. |
| Eight-sided RING (roped) | **Y (built GLB)** | `bannon-rings-6-8/glb/eightsided_ring.glb` 100,628 B / 1,140 tris | Bannon-built | Bannon-original | **NO — build only (done)** | Wire in; owner-choice for OCTAGON. Do not rebuild. |
| Six-sided ring (AAA / IMPACT / Bannon looks) | **Y (built GLBs)** | `bannon-rings-6-8/glb/sixsided_{aaa,impact,bannon}.glb` ~77 KB / 864 tris each | Bannon-built; Def Jam Face Club params (GPL-3.0) | Bannon-original (+ GPL params) | **NO — build only (done)** | Wire into creator (hex physics/collision/6 corners); rebrand AAA/IMPACT looks to Bannon canon. LUCHA six-sided is owner-confirmed. |
| Face Club six-sided ring/arena (Def Jam) | **Y (built GLBs)** | `bannon-rings-6-8/glb/faceclub_ring.glb` 76K + `faceclub_arena.glb` 607K | Def Jam Vendetta recomp (GPL-3.0) | GPL-3.0 | **NO — build only (done, Def Jam)** | Licence-mark derived code; wire in as the Face Club reference. |
| TNA six-sided ring | N (archive in hand, not decoded) | `bannon-tna-impact-ps2/staging/teardown/tna-impact/tna-impact-ps2.rar` 3,516,743,481 B, 36 pieces | TNA Impact! PS2 (owner's copy); Bannon PR #382 DRAFT | Commercial game | **NO (TNA, not 2K26)** | Decode PS2 archive → extract ring; six-sided GLBs above are the stand-in meanwhile |
| Punjabi Prison | N | — | 2K25 mod (Mega), not pulled | Free mod (Mega-blocked) | **NO — build only / pull mod** | Pull 2K25 mod via Mega, or build bamboo cage from HIAC geometry |
| Ultimate X | N | — | TNA Ultimate X 2K24 mod, not pulled | Free mod | **NO — build only / pull mod** | Pull mod or build X-structure on the six-sided GLB |
| War Games | Not confirmed | — | WCW WAR GAMES 2000 mod (PWM), not pulled | Free mod | **NOT CONFIRMED in 2K26** | Check bakedfiles/`MatchCreatorTables.jsfb` first; build = 2× ring-kit GLBs + cage (reuse) |
| Dumpster match | N | — | Dumpster Match 2K25/2K24 mods, not pulled | Free mod | **NO — build only / pull mod** | Pull mod or build dumpster prop |
| Def Jam / AKI / Tekken weapons | N (code only, no meshes) | `bannon-sdks/defjam-hctp/`, `bannon-sdks/aki/`, `bannon-sdks/tekken/` | Recomp code, bring-your-own-copy | GPL-3.0 (recomps); VPW2-decomp no licence — reference only | **NO — build only** | Design reference only; any such weapon is an original build. Not a priority — 2K26 covers the weapon set. |

---

## 6. Re-prioritised work order (extraction first)

1. **Batch A1 — Tier 0 decode (cheapest unlock, ~1.1 MB, already extracted in bf02).**
   Run `tools/2k26-pull-tiers/jsfb-walk.js` on `MatchCreator/MatchCreatorTables.jsfb` (73,280 B) →
   HIAC / Chamber / TLC / MITB / cage rule values → wire into match types. This unblocks every
   cage/match in §1.3 at once. Do this first.
2. **CAK extraction lane — cages first:** Rev Free Pack `.cak` (Chamber) → HIAC 2009 `.cak` →
   TLC 2009 `.cak` (tables/ladders/chairs) → WM42/20/30 + Colosseum → ERAS resume (`curl -C -`).
   Aurora CAK Foundry / `unarc` path; YOBJ→GLB; per-mesh tri dump, then decimation; re-skin to
   Bannon canon. Do not commit raw `.cak`s.
3. **`.mcd` → GLB conversion (13 distinct meshes, §2):** light-tube table/door, Royal Rumble chair,
   guitar, kendo, crowbar, clown shoe, thumbtacks first (per the mods plan). `.dds`→WebP,
   `.hkt`→Rapier collider (rebuild, do not ship Havok). Map onto the 10 `BANNON_WEAPONS` entries.
4. **Stock weapon extraction (bakedfiles bf01/02/03):** chair/table/ladder/sledgehammer/baseball bat/
   shovel/steel steps/announce desk/crate/box + MITB briefcase + belt geometry (2.3 GB).
   One CAK at a time, 13–22 GB free each; community identification first (PortIT `CakeSource.cs`).
5. **DUST pull (browser task, Patreon login):** free attachment — Unreal Table, Dominik's Hammer,
   Flash Grenade, Attitude Era Ladder. Only the hammer + grenade are unavailable elsewhere.
6. **Mega batch (when a Mega client is set up):** Chair Variants, Lightsaber Pack, JCW Arena+Weapons,
   Tribute move packs. Free; transfer quotas mean multiple sessions.
7. **BUILD ONLY — and only these:** wire the already-built six-sided / eight-sided / octagon-cage GLBs
   into the creator (hex/octagon rope physics, Rapier collision, corners, camera); TNA ring extraction
   when the PS2 format lane lands; Punjabi / Ultimate X / Dumpster / War Games only if wanted, and
   only after the bakedfile check in step 4; Chainsaw Gnarly composites from in-hand meshes;
   Create-A-Weapon / throw-place-break / ring-destruction systems (PR #118, Bannon-original systems work).
8. **Do NOT do:** remodel any stock 2K26 weapon/cage; re-attempt the dead OG Chamber zip; bypass the
   ChucketCharls64 six-sided Patreon ($5/mo — owner call) or any other paywall; buy anything unasked;
   copy Def Jam / AKI / Tekken / VPW2-decomp code or assets (licence notes in §4.3).

## 7. Sources

- `~/workspace/bannon-2k26-mods-pull-in.md` (2026-11-22) — weapon-pack zip listings, PWM counts
  (weapons 11, matches 18, arenas 36), paid-list rule, Mega/Drive blockers.
- `~/workspace/bannon-2k26-data-live-wiring.md` (2026-11-22) — extracted/decoded percents, ring-kit
  17 GLBs from `bakedfile01.cak`, Tier 0 file list, CAK extraction method.
- `~/workspace/bannon-2k26-to-100-percent.md` + `bannon-2k26-100-percent-execution.md` (2026-11-22) —
  33 match types, championships+MITB registry, BF01/02/03 belt geometry 2.3 GB.
- `~/workspace/bannon-actual-arenas/INVENTORY.md` (2026-11-22) — ring-kit GLB table, 37 profiles,
  six-sided "no GLB in repo" (superseded for Face Club by §4.1).
- `~/workspace/bannon-rings-6-8/INVENTORY.md` + `build_rings.py` (2026-11-22) — six/eight-sided GLBs,
  dimensions, UE octagon spec (`octagon.json`, 914.4 cm), ChucketCharls64 Patreon $5/mo.
- `~/workspace/bannon-ring-types-assignments.md` — octagon cage book grounding (`canon/05a:12`),
  LUCHA six-sided owner-confirmed, OCTAGON proposals.
- `~/workspace/bannon-systems-physics-mechanics.md` §3E/§5 — GOLDENMODDERS + DUST free Patreon posts,
  Chainsaw Gnarly (no direct URL), PR #118 weapons systems order.
- `~/workspace/bannon-paid-mods-watchlist.md` — JustSMash paid packs, Prince bracelet tacks, Gnarly.
- `~/workspace/bannon-tna-impact-ps2.md` — TNA RAR 3,516,743,481 B, 36 pieces, PR #382 DRAFT.
- `~/workspace/bannon-sdks/aki/PULL_LOG.md`, `bannon-sdks/defjam-hctp/PULL_LOG.md`,
  `bannon-sdks/wwe2k/PULL_LOG.md` — recomp code-only pulls, licences (GPL-3.0 / BSD-3-Clause /
  VPW2-decomp no licence).
- Web search 2026-11-22: DUST Weapons Pack free post, https://www.patreon.com/smashz/posts/dust-weapons-wwe-161366364
  (Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder); SMashZ Ringside/Street Fight
  packs are Discord "All Tier members" (paid).
- Archive verification done in this lane: `unzip -l` for all weapon packs + Rev/HIAC/WM30/Colosseum zips;
  `unrar l` for TLC/WM20/WM42/ERAS RAR5s; Rev Chamber `.arenaprofile` contents read directly
  (`ProfileStart,183,DEFAULT,ELIMINATION CHAMBER 2026,…`); OG Chamber zip read as HTML 404 (1,652 B).
- Not re-verified live in this sandbox: the private repo itself (`gh` not authed) — repo facts are
  cited from the 2026-11-22 lanes above, which verified them against head `eb352e4`.
