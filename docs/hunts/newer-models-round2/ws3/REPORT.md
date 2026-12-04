# WS3 — Multi-Version Hunts — REPORT (2026-11-22)

Workstream 3 of the round-2 newer-models hunt. Five people hunted: Great Muta /
Keiji Muto, Jushin Thunder Liger, Tiger Mask, Black Tiger, Low Ki (added by Mars
~09:48). Sources: PWM public API (21 search queries + 5 modder owner-lists) plus
wider web: GameBanana, Nexus Mods (no WWE 2K presence), SmackTalks indexes,
2kmodz, Fire Pro Workshop, YouTube showcases, Instagram/CAW channels.

## Headline numbers

| | Versions verified | Free + downloaded (this lane) | Already in hand (round 1) | Stock (not in hand) | Gated/paid | Does NOT exist (3D) | Unverified mention |
|---|---|---|---|---|---|---|---|
| Great Muta / Keiji Muto | 9 | 5 (4 chars + 1 mask part) | 1 | 2 (2K26 + 2K24) | 0 | 1 (unpainted Muto) | 0 |
| Jushin Thunder Liger | 4 | 1 (4-attire pack) | 1 (4-attire pack) | 0 | 0 | 1 (Kishin) | 1 (2K16) |
| Tiger Mask | 4 | 1 (Classic) | 0 | 0 | 0 | 2 (IV / II+III+W) | 1 (2K16) |
| Black Tiger | 2 | 0 | 1 (mask only) | 0 | 0 | 1 (any full character) | 0 |
| Low Ki | 5 | 3 | 1 (Kaval '10) | 0 | 0 | 1 (2K20–2K25) | 0 |
| **Total** | **24** | **10 files, 526.9 MB** | **4** | **2** | **0** | **6** | **2** |

- **10 new downloads this lane**, all verified (unzip -t / unrar t / 7z t, zero
  errors) and SHA-256-manifested in `~/workspace/joemashups-pull/WS3-2026-11-22.sha256`.
- pwm-free/ grew 133 → 146 entries by the time this lane finished its moves
  (10 mine + 3 from sibling lanes running in parallel; sibling lanes keep
  adding after that).
- **Nothing gated, nothing paid.** No Patreon touched. No 2K26-version mod
  exists for Liger, Tiger Mask, Black Tiger, or Low Ki (Kaval excepted) — the
  newest free 3D versions are 2K25 (Muta '05, Liger) and 2K24 (Liger bundle).
- No repo pushes, no merges, no game wiring — survey + downloads + report only.

## Per person

### Great Muta / Keiji Muto — 5 character mods in hand, unpainted Muto does NOT exist

In hand (6 files incl. mask part):
- **2K26 stock (charId 1117)** — counts as a version, NOT in hand (FitGirl
  recovery, Bannon side). Legend roster, Ringside Pass #1 Tier 29. Also in
  2K24 as WCW Pack DLC.
- **'05, ThaGreatMuta, 2K25** (round 1) — port of tkn57's 2K23, new textures,
  single attire, slot 1109.
- **tkn57, 2K23** (NEW) — slot 485_Keiji_Muto, **4 attires + 3 base models**
  (3 face-paint variants). Biggest Muta haul in one file.
- **NOAH, JackCrimsonCAWs, 2K23** (NEW) — NOAH pack, slot 180 (Jim Neidhart).
- **Keiji Muto / The Great Muta, tkn57, 2K22** (NEW) — slot 1010, 4 attires,
  head texture per attire. Same 3 paint variants as the 2K23 (identical
  texture stats — the 2K23 is a port of this).
- **nWo Attire, JB83, 2K19** (NEW) — ch77402.pac + 2 face-paint variants
  (Type A/B).
- **Mask trim, HADES2K, 2K25** (NEW, misc) — CAS part, not a character.

**Unpainted old-man Muto — VERIFIED NOT TO EXIST as a 3D mod.** The tkn57
"Keiji Muto" title is a tease: I extracted all head textures and probed them
with PIL — every variant's face region is 65–68% red (Muta paint), none is
bare skin. The only unpainted Muto anywhere is a 2K24 Community Creation
("bald Muto" by @whatsthestatus, Instagram) — an in-game CAW, not a
downloadable file. **Must be built** (de-paint 2K26 stock 1117 + white jacket
+ different tights). Related non-models noted, not downloaded: Muta AEW GFX
(Shoggo 2K22), Keiji Muto NOAH GFX (SAWA 2K23), Muta 4D Render (JB83 2K19).

### Jushin Thunder Liger — both 4-attire packs in hand; Kishin does NOT exist in 3D

- **2K25 pack, WhereTheFdidTheEgo/SeriouslyEagles/Shakma** (round 1) — 4
  attires (default, Black-Gold, Iridescent, Leopard), new animated hair + cape.
- **2K24 bundle, same authors** (NEW) — 4 attires (Red-Gold, Black-Gold,
  Iridescent, Leopard, slot 1049) + WCW World Light Heavyweight Championship.
  Source was a Drive *folder*; the direct download 404'd, so the file id was
  recovered from the embedded folder view (`18DPKmZxHDoJrxuiZ2khh8q1r8i7-yGQo`).
- **Kishin Liger — no WWE 2K mod exists.** PWM search "Kishin" = 0 hits.
  Only Fire Pro Workshop 2D edits (Lord Worm 2022, 4 attires; one 2017 edit).
  2D games contribute data/movesets only — **must be built** (dark recolor).
- Also found, not downloaded (GFX, not models): 4 Liger GFX packs (Dimma,
  joshtorres710, SAWA, JB83). Unverified: "Jushin Liger" by Ewan in the
  SmackTalks 2K16 index (no link checked — 10-year-old mod).

### Tiger Mask — 1 in hand; IV / II / III / W do NOT exist in 3D

- **TIGER MASK (CLASSIC), Dimma, 2K19** (NEW) — ch16102.pac, Sayama-era look.
  The ONLY downloadable 3D Tiger Mask mod found anywhere.
- **Tiger Mask IV, II, III, W — no WWE 2K mods exist.** TM IV exists only as
  Fire Pro Workshop 2D edits (otaku2255, 4 attires); TM W only as a 2K19
  Community Creation (Mr.AG CAW thread) + Fire Pro edits. **Must be built.**
- Unverified: "Tiger Mask" by pozzum in the SmackTalks 2K16 index (no link).

### Black Tiger — mask only; NO full character exists anywhere

- **BLACK TIGER MASK, Dimma, 2K19** (round 1) — mask-only CAS part; author
  notes it crashes for some users with no known fix.
- **No full 3D Black Tiger mod exists** — not on PWM (only the mask + a joke
  Incineroar listing: "Someone requested Black Tiger but the instructions
  were unclear"), not on GameBanana/Nexus/SmackTalks/2kmodz, not in web
  search. Only a Fire Pro 2D edit (Black Tiger II as an Eddie Guerrero
  attire, Lord Worm). **Must be built on 2K26 Eddie Guerrero** per Mars's
  order (red scorpion tights). This confirms round 1's finding.

### Low Ki — complete 3D set is 4 mods (Kaval '10 + 3× 2K19)

- **KAVAL '10, thirteen, 2K26 (+2K25)** (round 1, PWM id 14487) — 2010 WWE
  gear, 3 colorways (Red/Green/Blue), slot 314. The most recent version.
- **LOW-KI, Dimma, 2K19** (NEW) — ch69102.pac.
- **Low Ki - Hitman, rahmanrefat16, 2K19** (NEW) — TNA Impact! port with
  Hitman attire, 2 pacs (ch46812, ch46814).
- **Senshi (TNA Impact), rahmanrefat16, 2K19** (NEW) — direct port of Senshi
  from TNA Impact! (2008), ch46802.pac.
- **No Low Ki/Kaval/Senshi mods exist for 2K20, 2K22, 2K23, 2K24, or 2K25.**
  Only Fire Pro 2D edits (4 attires each). The 4 in hand are the complete
  free 3D set.

## What must be BUILT (no free 3D mod exists)

1. Keiji Muto unpainted (old man, white jacket, different tights) — base: 2K26 stock Muta 1117, de-painted.
2. Kishin Liger — base: Liger 2K25 pack, dark recolor + evil paint.
3. Tiger Mask IV (+ II / III / W) — base: Dimma Classic 2K19 or fresh build.
4. Black Tiger (full character, any version) — base: 2K26 Eddie Guerrero, red scorpion tights (already ordered by Mars).
5. Low Ki 2K20–2K25-era looks — only if wanted; Kaval '10 + 2K19 set covers WWE + TNA + indy looks.

## Method notes (for the next lane)

- PWM API token re-fetched from the homepage Nuxt config each run (pwm.py);
  never stored. Search field is `title`, not `name`. The single-item endpoint
  returns empty — list + search only.
- Drive *folder* sources: `drive.usercontent.google.com/download?id=<folder>`
  404s. Recover the inner file id from
  `drive.google.com/embeddedfolderview?id=<folder>` (grep `file/d/<id>`), then
  download the file normally. The Liger 2K24 bundle was saved this way.
- MediaFire: the direct `download*.mediafire.com` link is embedded in the
  file page HTML — curl + grep, no browser needed.
- MEGA file links: `megadl` works fine for single files (all 4 this lane);
  mega.py not needed.
- Head-texture paint probe: extract `head_color.dds`, PIL face-crop, red
  fraction (R > 1.5×G) — painted Muta faces read 0.65–0.68, bare skin reads
  far lower. Useful for verifying "unpainted" claims without rendering.
- Disk: workspace was at ~144.2 GiB logical (apparent size) at lane start;
  this lane added 526.9 MB to pwm-free/. Staging dir cleaned after the move.

## Files

- `~/workspace/newer-models-round2/ws3/version-catalog.csv` — 24 rows, one per version.
- `~/workspace/newer-models-round2/ws3/REPORT.md` — this file.
- `~/workspace/newer-models-round2/ws3/raw/` — PWM API JSON dumps (searches + owner lists).
- `~/workspace/newer-models-round2/ws3/pwm_dump.txt` — readable PWM dump.
- `~/workspace/joemashups-pull/WS3-2026-11-22.sha256` — SHA-256 manifest for the 10 downloads.
- Downloads in `~/workspace/joemashups-pull/sources/pwm-free/` (10 new files).
