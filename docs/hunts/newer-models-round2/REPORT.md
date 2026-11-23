# Newer-Models Hunt — Round 2 (Consolidated Report)

**Date:** 2026-11-22. **Coordinator lane:** round-2, workdir `~/workspace/newer-models-round2/`.
**Context:** Mars pushed back on round 1's verdicts (~09:37–09:44) and expanded scope. Round 1 (lane eafc1035, `~/workspace/koc2-newer-models/`) surveyed 209 wrestlers, downloaded 44 mods into `~/workspace/joemashups-pull/sources/pwm-free/` (133 entries). Round 2 ran 7 workstreams in parallel. Rules throughout: FREE versions only, never buy Patreon or anything paid; licensing NEVER blocks a pull (Mars's verbatim order); NO repo pushes, NO merges, NO game wiring — survey + downloads + report only.

## Headline numbers

| | |
|---|---|
| Workstreams | 7/7 complete |
| New mods downloaded this round | 27 entries into pwm-free/ (10 WS3 + 17 WS7) |
| pwm-free/ total | 133 → **160 entries** |
| New download bytes | ~1.35 GB (WS3 526.9 MB + WS7 ~821 MB) |
| Tool files downloaded (WS4, workdir not pwm-free/) | 8 files, ~45 MB |
| Reference images (WS5) | 80 images, 11 MB, 15 wrestlers |
| Tripo3D models inventoried + measured (WS6) | 226 files, 48 characters |
| Older-2K stock appearances found (WS1) | 0 of the 112; 7 people outside the 112 |
| New free models found by the deeper search (WS2) | 0 — but 1 real extraction lead (WK1/WK2, 16 names) |

All download manifests re-verified by the coordinator: WS3 10/10 OK, WS7 38/38 OK.

---

## WS1 — Older 2K stock (`ws1/`)

**Headline: 0 of the 112 were in any older 2K game.** All 209 checked against the complete base rosters plus all official DLC for 2K19/20/22/23/24/25. Round 1's verdict stands for the 2K19–2K25 era. Mars's pushback doesn't hold for the 112, but it surfaced extra/older official models for 7 people round 1 already had covered another way.

- **Nakamura + AKIRA/Tozawa** — base roster in all six titles.
- **Vader** — 2K19 base, 2K22 DLC (Most Wanted Pack), 2K23/24/25 base; absent only from 2K20. charId 337 identical in 2K22 and 2K26.
- **Jamal (Umaga)** — 2K22 DLC (Banzai Pack), 2K23/24/25 base.
- **Great Muta / Keiji Mutoh** — 2K24 DLC (WCW Pack, Nov 2024, his WWE-games debut) + 2K25 base. Painted Muta persona only; no unpainted Mutoh model in these titles.
- **D-Lo Brown** — 2K25 DLC only (Attitude Era Superstars Pack, Sep 2025).
- **KENTA (Hideo Itami)** — 2K19 base only, the one older-2K appearance round 1 didn't already know (WWE-era Itami model, not NOAH KENTA; charId unknown, marked as such).

Of all 209: 8 rows / 7 distinct people have ≥1 older-2K appearance (2K19: 4, 2K20: 2, 2K22: 4, 2K23: 4, 2K24: 6, 2K25: 7). False positives avoided: KENTA ≠ Kenta Kobashi, KoC2 Kaiser ≠ Ludwig Kaiser, Black Tiger ≠ Eddie Guerrero, Muta = Mutoh (one person). Method: all six full base rosters read in full plus every DLC pack; 2K20's DLC verified as all-fictional variants; every plausible 112 candidate checked by name/alias individually.

**Deliverables:** `ws1/older-2k-stock.csv` (209 rows; Y = base, Y-DLC = official DLC, N, with charIds where known + per-row sources), `ws1/REPORT.md`.

---

## WS2 — Deeper free search (`ws2/`)

**Headline: zero new free models found — but the search was thorough, and it produced one real lead.**

- **Misawa — no free 2K model exists.** Still Patreon-gated everywhere as a PC mod (Discovery 2K25, BANTAM 2K23, Ryukuuma). CAWs exist but don't count (in-game creation data, not extractable rigged meshes).
- **Perry Saturn 2K26 — no free version exists.** MrHumphrey's is Patreon-only. Free 2K23 (tkn57) already in hand from round 1; free 2K22/2K19 exist on PWM but are older and were deliberately not downloaded (workspace at logical disk quota).
- **Black Tiger — no free full model exists.** Mask-only (Dimma 2K19, in hand) is still the only free artifact; GameVolt's full set is Patreon.
- **The 112 — 0 free character mods.** PWM API re-check of all 112 names: 106 returned zero items; the other 6 returned only non-character items or false positives. Wider web search (GameBanana, Nexus, SmackTalks, Reddit, YouTube, ModDB, Sketchfab/CGTrader/Cults3D, Steam Workshop) found the same pattern everywhere: Fire Pro (2D), CAWs, TEW data, or the KoC-era games themselves.

**The one real find: Wrestle Kingdom 1 + 2 extraction lead.** Yuke's PS2/Xbox 360 games hold 3D models of **16 of our names** in their game files — PS2-era quality, above KoC2 but below 2K19+. No downloadable file exists; it's an ISO-extraction job for the full-pull lane. WK1: Misawa, Akiyama, Taue, Arashi, Taiyo Kea, Nakanishi, Minoru Tanaka, Wataru Inoue, Tenryu, Murakami, Nishimura. WK2 adds: Naofumi Yamamoto, Masanobu Fuchi, Stan Hansen, Hiroshi Hase (hidden), Super Strong Machine (hidden). 15 of the 16 are in the 112. Also: Josh Barnett has a 3D model in EA Sports MMA / UFC 2 / UFC 6 PRIDE (console extraction needed).

**Other findings:** New Patreon-gated find — Steve Corino 2K26 by MrHumphrey (Instagram 2026-09-11), no free version. Full watch list in the report (Misawa, Saturn, Corino, Akiyama HCTP, Black Tiger II, Refat's Kawada — moot, Dimma's free one is in hand). **Discord leads** (can't join — no live browser): TRIBUTE, discord.gg/tributemodding (26,545 members, "exclusive mods only released in the server") is the top lead — the one place a free model could exist that web search can't see. **Bonus for WS7** (Appendix B): free PWM mods found for Mil Muertes (2K19, Refat, id 9601), Suicide (2K19 2-attire pack, id 1357), John Morrison (2K19–2K25, six versions); Drago none; Manik GFX only; Ricky Banderas not checked by WS2. Downloads: none — nothing new to download, no manifest written.

**The 112's honest answer for Mars:** searched PWM + GameBanana + Nexus + SmackTalks + Reddit + YouTube + ModDB + 3D-model sites + non-2K games — nothing free exists; the fallback stands (2K26 CAS builds) except for the 15 WK-extractable names.

**Deliverables:** `ws2/REPORT.md`, `ws2/deeper-search.csv` (115 rows: 3 targets + 112), `ws2/gen_csv.py`, `ws2/searches/`.

---

## WS3 — Multi-version hunts (`ws3/`)

**Headline: 10 new free versions downloaded (526.9 MB, all verified, manifest 10/10 OK).** Five people surveyed: Great Muta/Keiji Muto, Jushin Thunder Liger, Tiger Mask, Black Tiger, Low Ki (added ~09:48).

| Person | New this lane | Already in hand (round 1) |
|---|---|---|
| Great Muta | tkn57 2K23 (4 attires + 3 base models), tkn57 2K22 "Keiji Muto" (4 attires), JackCrimsonCAWs NOAH 2K23, JB83 nWo 2K19, HADES2K mask trim 2K25 | ThaGreatMuta '05 2K25 |
| Liger | WhereTheFdidTheEgo 2K24 bundle (4 attires: Red-Gold/Black-Gold/Iridescent/Leopard + WCW Light Heavyweight title) | Same authors' 2K25 pack |
| Tiger Mask | Dimma Classic 2K19 | — |
| Black Tiger | — | Dimma mask-only 2K19 |
| Low Ki | Dimma 2K19, rahmanrefat16 Hitman 2K19, rahmanrefat16 Senshi (TNA Impact) 2K19 | KAVAL '10 thirteen 2K26 |

**Verified does-NOT-exist as a free 3D mod (must be built):** unpainted old-man Keiji Muto (white jacket/different tights); Kishin Liger; Tiger Mask IV / II / III / W; any full Black Tiger character; Low Ki for 2K20–2K25. Key evidence: the lane extracted the tkn57 "Keiji Muto" head textures and probed them — every variant's face is 65–68% red paint, none is unpainted, despite the name. The only unpainted Muto anywhere is a 2K24 Community Creation CAW (not a downloadable file). Kishin, TM IV, and Black Tiger II exist only as Fire Pro Workshop 2D edits. Nothing gated or paid was found for any of the five — no Patreon touched.

**Caveats:** Two 2K16 mods (Jushin Liger by Ewan, Tiger Mask by pozzum) appear only as SmackTalks index listings with no verified download link — recorded as unverified, not counted. Muta 2K26 stock (charId 1117) and 2K24 WCW Pack DLC count as versions but are not in hand (Bannon-side FitGirl recovery).

**Method notes:** Drive *folder* sources 404 on the direct endpoint — recover the inner file id from `drive.google.com/embeddedfolderview?id=<folder>` (saved the Liger 2K24 bundle). MediaFire direct links are embedded in the file page HTML (curl + grep). `megadl` handles single MEGA file links fine. PWM search field is `title`, not `name`.

**Deliverables:** `ws3/version-catalog.csv` (24 rows), `ws3/REPORT.md`, manifest `~/workspace/joemashups-pull/WS3-2026-11-22.sha256`, raw PWM API dumps in `ws3/raw/`.

---

## WS4 — Mask-removal + morph tools for 2K26 (`ws4/`)

**Headline: there is no single free "unmask + morph" tool for 2K26 — it's a pipeline, now fully mapped.**

1. **Mask removal = a Blender mesh edit** using the PWM WWE2K_MDL Blender addon ("Model Format") — delete/hide the mask mesh in the `.mcd`, re-export, re-save materials, bake with CakeView. The addon is distributed **only via the PWM Discord** (https://discord.gg/pwmods) — not on GitHub or PWM's site. Getting it is the #1 follow-up; the lane had no Discord access.
2. **Body/face morphing:** 2K26 ships it (12 body regions + improved face morphing) but **only for created superstars** — real models are locked. The only shipped unlock is the codesprince PC trainer's "Add CAW Only Options to Edit a Superstar" feature — **paid (~$30 reported)**, documented but not bought per the free-only rule. Bannon's own donor-blend pipeline remains the in-house morph engine.
3. **The flagship free 2K26 tool is currently unreachable:** Aurora Forge / CAK Foundry's GitHub repo returns 404 via API, git, and web fetch (confirmed three ways). A prior lane noted its source is on the Oracle VM — that's the recovery path.

**Downloaded (verified, sizes + SHA-256 in manifest):** Gorilla Mod Manager 26 v2.0.18, WWE2K26 Backporter (exe + full source — the best-documented WWE2K_MDL headless-Blender workflow anywhere, incl. hair-bone grafting), ARC Multipurpose I/O Tool (older-gen PAC/mask archives, MIT), CakeTools AlphaPreview (2K20 samples), 2K26 texture-builder + render-maker web apps, community 2K25→2K26 Blender porter notes (Pastebin).

**Documented but not downloaded (with reasons):** CakeView 26 + CakeHook (free public tier, but download needs a free Patreon login → browser-agent lead); Gorilla Model Formatter 1.1.2 (same Patreon-login situation); paid-only items (TRIBUTE 26, X-Rey/X-Packer, Gorilla Studio/Sweat, 2KDAY/Whop). PWM API search ("mask" 90 hits / "unmask" 6) found only per-character mods — zero tools. Gaps: no automated unmasker for any version; no free 2K26 CAW-unlock; no public `.mcd` spec or open-source importer; no 2K26-era Data Editor; GameBanana/Nexus essentially empty for 2K26 tools.

**Follow-ups (priority order):** (1) Join PWM Discord and pull the WWE2K_MDL Blender addon. (2) Recover Aurora CAK Foundry from the Oracle VM copy. (3) Browser-agent grab with a free Patreon login: CakeView 26 + CakeHook, Gorilla Model Formatter 1.1.2. (4) Purchase decision for Mars (codesprince trainer ~$30 — don't buy unprompted). (5) The Mil Muertes / Ricky Banderas order (masked + unmasked same man) is a second unmask build after Vader/Nakamura/Black Tiger — same Blender technique.

**Deliverables:** `ws4/TOOLS.md` (607 lines, written for direct use by the body-morph lane), `ws4/REPORT.md`, `ws4/tools/MANIFEST.md`, `ws4/pwm_mask_search_results.json`, 8 downloads in `ws4/tools/`.

---

## WS5 — Reference packs (`references/`, `ws5/`)

**Headline: 80 images, 11 MB, 15 wrestler folders, all downloaded locally with a full manifest.**

| Priority | Wrestler(s) | Images | Highlights |
|---|---|---|---|
| 1 | Young Nakamura (KoC2 era) | 7 | Best face/hair close-up (BBM), black-trunks era, KoC2 select-screen 3D model, light-blue tights variant |
| 2 | Vader 2004 gear | 6 | Horned monster mask + armor, fur robe, VADER TIME singlet, full-body studio, vs Inoki match |
| 3 | Black Tiger | 7 | Official NJPW IV portrait, 2 mask close-ups, rare mask-back design shot, Eddie-era full body |
| 4 | Great Muta / Keiji Muto | 8 + 5 | Green, red, black/white, black/silver paints; dragon-headpiece kimono look; Muto white fringed coat + side-by-side Muta/Muto portrait |
| 5 | Liger / Kishin Liger | 9 | Red costume (5 shots incl. cape/turnbuckle), Kishin (3) |
| 6 | Tiger Mask (I, II, IV) | 9 | Sayama ×3, Misawa ×2, IV ×3, Mexico red-velvet-pants variant |
| 7 | 112 fallback, biggest 7 | 24 | Inoki 3, Brody 3, Hansen 4, Tenryu 3, Hase 3, Taue 5, Akiyama 3 |
| Bonus | KoC2 screenshots | 5 | Gameplay incl. Mutoh vs Kojima |

**Quality control:** 11 images eye-verified; caught 2 mislabeled search results (a Liger and a Tiger Mask photo indexed as "Black Tiger") — both moved to the correct folders with corrected descriptions. One Black Tiger image has source-side glitch banding (flagged in manifest, mask still legible). A few young-Nakamura refs are card/DVD-cover photos (flagged as such) because clean press photos of his 2002–05 look barely exist.

**Honest gaps:** (1) **Nakamura orange boots + silver pants — NOT FOUND** after English + Japanese searches; black-trunks era is well covered instead. Build lane needs Mars's source for that colorway or must work from KoC2 GLB textures. (2) **Black Tiger red scorpion tights — NOT FOUND**; mask + black base well covered, but the tights themselves have no visual reference. (3) Liger blue/white costume + high-res Kishin close-up — not found / source links dead (404/520); red costume + low-res Kishin covered. (4) ~105 of the 112 fallback names not started — only the 7 biggest names done; follow-up lane work if wanted. (5) No VPW2 screenshots — KoC2 only.

**Deliverables:** `references/` (15 folders), `references/manifest.json` (80 entries: wrestler, file, source URL, what it shows, dimensions, size, sha256; verified: every manifest file exists on disk and vice versa, content-hash deduped), `ws5/REPORT.md`, raw searches + scripts in `ws5/searches/` and `ws5/download*.py`.

---

## WS6 — Tripo3D inventory + tier ladder (`ws6/`)

**Headline: all Tripo3D models were found in the Bannon repo and measured — 226 Tripo files, 48 characters, 225 measured** (1 is a 0-byte empty file). 152 distinct primary attires, ~150 distinct meshes, 78 distinct Tripo UUIDs, 104 files with a Tripo studio URL. Locations in `mhvnsnt/Bannon:muse/web-upgrade` (head `b91f33bf`): `assets/characters/` 81 files (1,152–1,994,271 tris); `assets/models/` 121 files (6,358–1,993,339); `models/Models tripo3d/` 24 files (6,058–1,990,413). Tripo density families (all measured): full-density WH imports ~1.94M tris mean (48 files); decimated AshLane/Drive ~93.5k mean (20); mid-density raw exports ~48k (6 meshes); game-ready decimated canon 18,000 target (111 files); Tattered/partial splits 6–21k.

**Tier ladder (Mars's #1 Tripo rule encoded):**
1. **Tripo3D — always #1**, regardless of tris (a 6,358-tri Maime Tattered outranks a 126,974-tri 2K26 Chyna)
2. **2K, all generations — mean 72,562 tris (n=58, ALL MEASURED from converted GLBs on disk, no estimates needed)** — flat across generations (2K26 72,729; 2K25 70,350; 2K24 63,672; 2K23 60,924; 2K22 68,816; 2K19 82,423), so within-2K order is by recency, not tris
3. **KoC2 — mean 3,375** (n=155, round-1, re-verified)
4. **VPW2 — mean 835** (n=98, round-1, re-verified)
5. **3JS procedural — LAST by rule**; computed ~21,400 tris from the `BBODY` code (body 17,248 exact + overlays ~4k est.) — higher than KoC2/VPW2 by count, but tri count ≠ quality; the anomaly is stated plainly in the ladder doc

Also corrected the tripo-audit lane's numbers: its "triangles" column was actually the *index* count (÷3 to get true tris; e.g. Cain attire01 = 1,931,623 tris, not 5,794,869).

**Key flags:**
- **Vato / Big Cash Tripo models NOT FOUND anywhere** — not in Bannon (both heads checked), not in western-heart, not in any registry. Their wired models are 2K mods. Only remaining places: Mars's device (localStorage/IndexedDB) or Supabase `gen_jobs` (blocked from this VM — still open, needs browser/Oracle VM).
- **Import log truncated (data loss):** live `CHARACTER_IMPORT_LOG.md` is now 36 lines vs the audit copy's 174 — rows incl. all 14 Tripo studio URLs are gone, file ends mid-row. GLBs are all still present. Full log survives in `bannon-tripo-wireup/tripo-audit/`; recommend a write-capable lane restore it.
- **Do NOT wire the 11 `_wh` files** — all proven duplicates by direct measurement (identical tris + UUIDs to wired attires). Flagged DUPLICATE in the CSV.
- **Folder name ≠ Tripo:** 12 of the 36 `models/Models tripo3d/` files are NOT Tripo (2K22/SvR Sketchfab rips, crash_dummy). Every file was classified by generator + fingerprint. Notable: `SOMBRA_NEGRA.glb` is a Sketchfab 2K22 Damian Priest rip, not Tripo.
- **Open question (not decided here):** within Tier 1, full-density (~1.9M) vs game-ready 18k default per character — a performance call for the wiring lane + Mars.
- **WH has 308 unimported GLBs** incl. Tripo-named `torch-tripo-a1/a2` — Tripo models Mars has *not* added to Bannon; pull decision for the parent, listed in the audit's `wh-new-candidates.json`.

**Deliverables:** `ws6/tripo-inventory.csv` (226 rows: character, file location, verts, polys, tris, rig, variant, Tripo UUID + studio URL, source note), `ws6/TIER-LADDER.md`, `ws6/REPORT.md`, scripts + raw data (`measure_glb.py`, `fetch_measure.py` — JSON-chunk-only Range fetches, zero full GLB downloads, disk-quota safe — `build_inventory.py`, `measure_2k_sample.py`, `tripo_stats.json`, `2k_measured.json`).

---

## WS7 — New characters (`ws7/`)

**Headline: 11 character-model versions + 1 attire retexture found, all free, all downloaded and verified** (17 new entries in pwm-free/, ~821 MB, manifest 38/38 OK). Zero Patreon-gated versions exist for any of the four — the gaps are things nobody ever made.

- **Manik / Suicide (ONE character)** — 3 Suicide models in hand: 2K19 2-attire pack (Suicide + Suicide X, MopeLovesAsians, hash verified vs MediaFire API), and the TNA Impact! 2008 game model ported to 2K22 + 2K23 (Reave, extracted from the character packs). No dedicated **Manik** mod exists anywhere — it's a recolor build on the Suicide model (same performer, slightly altered Suicide gear). Stock bonus: TJP himself is in **2K18 + 2K19 base rosters** (unmasked); Suicide was created for TNA Impact! 2008.
- **Drago — NOTHING.** PWM's 50 "Drago" hits are all false positives (Dragon Lee, reDRagon, DBZ, Super Dragon). Verified the Extreme Invitational Pack contents by zip listing — no Drago (it matched on Super Dragon). No stock appearance anywhere (never WWE). **Build route only** (2K26 CAS / Tripo).
- **Mil Muertes / Ricky Banderas (ONE man)** — 1 model: Mil Muertes 2K19 (Refat, ch49902.pac, extracted from the 277 MB 16-char pack; pack deleted after extraction for disk). GFX pack includes the "Death Is Here" theme. No **Ricky Banderas** (unmasked) mod exists — build via mask-removal/morph tools. No stock appearance anywhere (verified: not in TNA Impact! 2008 either).
- **John Morrison** — 7 models + 1 retexture, 2K19–2K25: 2K25 port (Rhaziel — the richest mod in the hunt: **moveset file + titantron/music/stage/announcer extras**), '09 2K25, 2K24, 2K23, '21 2K19 (JOEMASHUPS), Johnny Nitro SvR08 port, Johnny Elite AEW debut (**textures only** — retextures stock 2K22 Morrison), plus the Johnny Elite theme. **Stock: 2K22 base roster confirmed** (WS1's roster read, recorded as a catalog row, never claimed in-hand). No dedicated **Johnny Mundo** mod exists. Morrison '20 is behind a Linkvertise wall, superseded by '21.

**Movesets/entrances:** only the Morrison 2K25 port carries a moveset file. Entrance data comes from 5 GFX packs (Suicide 2K19/24/25, Mil Muertes 2K19, Morrison 2K19) + the Johnny Elite theme + the 2K25 port's extras. CAWs/Fire Pro/Wrestling Empire edits recorded as leads only, never counted (WS2 CAW rule).

**Cross-checks honored:** WS1 (Morrison 2K22 base) and WS2 Appendix B both independently verified — matched on every point; this lane additionally found Johnny Nitro SvR08 + the Linkvertise-walled Morrison '20. Ricky Banderas covered (WS2 hadn't checked him): zero results.

**Tool lessons:** MediaFire tokens go stale in ~15 min (stale = Cloudflare challenge page); fetch page fresh → download immediately with cookies + Referer. MediaFire's public API returns authoritative SHA-256 — used to verify all 3 MediaFire files. **mega.py temps to /tmp (512 MB tmpfs)** — the 350 MB Pack 1 first "failed" with Errno 28 that looked like workspace quota but was /tmp full. Fix: `TMPDIR=staging`. megadl stalled silently at 130 MB (12 min, no error) — watch temp-file size, don't trust "running."

**Deliverables:** `ws7/version-catalog.csv` (32 rows; every catalogued file verified present on disk), `ws7/REPORT.md`, manifest `~/workspace/joemashups-pull/WS7-2026-11-22.sha256` (38 files), PWM API evidence JSON + download logs in `ws7/`.

---

## Downloads summary (this round)

| Lane | Into pwm-free/ | Bytes | Manifest |
|---|---|---|---|
| WS3 multi-version | 10 mods | 526.9 MB | `~/workspace/joemashups-pull/WS3-2026-11-22.sha256` (10/10 OK, re-verified by coordinator) |
| WS7 new characters | 17 entries | ~821 MB | `~/workspace/joemashups-pull/WS7-2026-11-22.sha256` (38/38 OK, re-verified by coordinator) |
| WS4 tools | 8 files (workdir `ws4/tools/`, NOT pwm-free/) | ~45 MB | `ws4/tools/MANIFEST.md` |
| WS5 references | 80 images (`references/`) | 11 MB | `references/manifest.json` (80 entries) |
| WS1, WS2, WS6 | none (survey/measurement only) | — | — |

pwm-free/: 133 → **160 entries**. No repo pushes, no merges, no game wiring, nothing bought, no Patreon touched in any workstream.

## Consolidated follow-ups (for the parent)

1. **WK1/WK2 extraction lead** → full-pull lane: the only route that upgrades 15 of the 112 (Misawa, Akiyama, Taue, Tenryu, Hansen, Hase, etc.). ISO-extraction job, no downloadable file exists.
2. **Discord access needed** (two leads): PWM Discord (discord.gg/pwmods) for the WWE2K_MDL Blender addon (mask removal); TRIBUTE (discord.gg/tributemodding, 26,545 members) — the one place a free model could exist that web search can't see.
3. **Aurora CAK Foundry recovery** from the Oracle VM copy (GitHub repo 404s three ways).
4. **Browser-agent grabs** (free Patreon login): CakeView 26 + CakeHook, Gorilla Model Formatter 1.1.2.
5. **Purchase decision for Mars** (don't buy unprompted): codesprince trainer ~$30 (the only 2K26 CAW-unlock for real models).
6. **Patreon watch list** (offer to Mars, don't set unprompted): Misawa, Saturn 2K26, Corino 2K26, Akiyama HCTP, Black Tiger II.
7. **Import-log restore**: live `CHARACTER_IMPORT_LOG.md` truncated (36 vs 174 lines); full log survives in `bannon-tripo-wireup/tripo-audit/` — needs a write-capable lane.
8. **Vato / Big Cash Tripo models**: not found anywhere searchable; only Mars's device or Supabase `gen_jobs` remain.
9. **Tier-1 default question**: full-density (~1.9M tris) vs game-ready 18k Tripo default per character — performance call for the wiring lane + Mars.
10. **WH 308 unimported GLBs** incl. Tripo-named `torch-tripo-a1/a2` — pull decision for the parent.
11. **Reference gaps**: Nakamura orange boots + silver pants and Black Tiger red scorpion tights have NO visual reference anywhere — build lanes need Mars's source or must work from KoC2 GLB textures. ~105 of the 112 fallback names have no reference images yet.
12. **Build list (verified no mod exists):** young Nakamura, 2004 Vader gear, Black Tiger red scorpion, unpainted old-man Keiji Muto, Kishin Liger, Tiger Mask IV/II/III/W, Drago (whole character), Manik (recolor build on Suicide), Ricky Banderas unmasked, Johnny Mundo. All feed the Bannon-side customization-engine / body-morph / CAS lanes.

## File index

- This report: `~/workspace/newer-models-round2/REPORT.md`
- WS1: `ws1/older-2k-stock.csv`, `ws1/REPORT.md`
- WS2: `ws2/deeper-search.csv`, `ws2/REPORT.md`, `ws2/gen_csv.py`, `ws2/searches/`
- WS3: `ws3/version-catalog.csv`, `ws3/REPORT.md`, `ws3/raw/`
- WS4: `ws4/TOOLS.md`, `ws4/REPORT.md`, `ws4/tools/` (+ `MANIFEST.md`), `ws4/pwm_mask_search_results.json`
- WS5: `references/` (15 folders), `references/manifest.json`, `ws5/REPORT.md`
- WS6: `ws6/tripo-inventory.csv`, `ws6/TIER-LADDER.md`, `ws6/REPORT.md`, measurement scripts + JSON
- WS7: `ws7/version-catalog.csv`, `ws7/REPORT.md`, PWM evidence JSON + logs
- Manifests: `~/workspace/joemashups-pull/WS3-2026-11-22.sha256`, `~/workspace/joemashups-pull/WS7-2026-11-22.sha256`
