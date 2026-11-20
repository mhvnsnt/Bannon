# Model Coverage — all 481 canon-list wrestlers

**Lane:** model-coverage · **Date:** 2026-11-19 · **Machine-readable:** [`model_coverage.json`](model_coverage.json) (one entry per canon number)
**Builder:** [`build_coverage.py`](build_coverage.py) (re-run to regenerate; reads lane data + API-fetched JSON in `work/` only)

**Mars's directive (2026-11-19 ~18:58):** KEEP all old-school models (VPW2 low-poly included) — but find the HIGHEST QUALITY, MOST RECENT version of each wrestler's actual model from the real source games, newest first. Every version stays as a different ATTIRE; the best version is the default. Where no high-quality model exists, the most recent one we have gets UPGRADED (a separate team does the upgrades — this lane reports coverage only).

## Headline counts

| Best tier | Count | What it means |
|---|---:|---|
| **HIGH** | **4** | A modern 2K22 model (.mdl) is in hand on the VM |
| **MEDIUM** | **4** | A No Mercy N64 regular-roster model is in hand (no 2K model) |
| **LOW** | **127** | VPW2 low-poly only (the keep-as-attire baseline) — upgrade candidates |
| **UNDECODABLE** | **344** | KoC2 .mdl present but geometry not decoded — not usable today |
| **PENDING** | **1** | No model in hand; known present in a game whose extraction is pending |
| **NONE** | **1** | No model in any source, including no pending extraction |
| **Total** | **481** | |

- **upgrade_needed: 471** (LOW + UNDECODABLE — the most recent model each of these has is either low-poly or undecodable).
- **needs_model: 2** (PENDING + NONE).
- **Only 8 of 481 have a usable modern-or-better model today.** The picture changes completely when 2K26–2K23 / 2K20 extraction lands — most of the 344 UNDECODABLE are Japanese wrestlers who will NOT appear in 2K, so the KoC2 decoder and the upgrade team are the real path for them.

## Quality tiers (applied consistently)

| Tier | Definition |
|---|---|
| HIGH | 2K22+ modern model (.mdl, JSFB-era) in hand, or 2K19 YOBJ/GLB. |
| MEDIUM | WrestleMania XIX GameCube model (confirmed slot only) or No Mercy N64 regular-roster model. |
| LOW | VPW2 low-poly AKI model — kept as an attire; upgrade candidate. |
| UNDECODABLE | KoC2 .mdl present in the game but geometry not decoded — not usable today; upgrade/rebuild target. |
| PENDING | No model in hand; known present in a game whose extraction is pending (2K26–2K23 / 2K20 / 2K19 batch 2). |
| NONE | No model in any source, including no pending extraction. |

**Best rule:** newest game first, then highest quality within that game. An old low-poly model is NEVER the best if a newer one exists — but it STAYS in the attire list.

## HIGH — 4 wrestlers (2K22 .mdl in hand, bf02, VM-verified)

All four files were confirmed on the Oracle VM by read-only `ls` on 2026-11-19 (VM disk now **100% full, 1.7 GB free** — disk freeze is critical; do not extract anything new there until space is freed).

| # | Wrestler | 2K22 model (bf02) | Files |
|---|---|---|---|
| **#11** | Vader | `Characters/337_Vader/` | `BaseModel/baseModel.mdl` (5.7 MB) + `337_Default_Attire/337_Attire.mdl` (1.4 MB) |
| **#98** | Andre the Giant | `Characters/119_Andre_the_Giant_2017/` | `BaseModel/baseModel.mdl` (5.6 MB) + `119_Default_Attire/119_Attire.mdl` + `119_Andre_the_Giant_Afro/119_Attire.mdl` |
| **#184** | Jamal (= Umaga, Edward Smith Fatu) | `Characters/967_Umaga/` | `BaseModel/baseModel.mdl` (5.4 MB) + `967_Default_Attire/967_Attire.mdl` |
| **#297** | Shinsuke Nakamura | `Characters/630_Shinsuke_Nakamura_2019/` | `630_Shinsuke_Nakamura_WM33/630_Attire.mdl` (0.9 MB) **only** — see partial note |

- **#297 Nakamura is PARTIAL in bf00–02:** the WM33 attire .mdl is in hand, but no `BaseModel/baseModel.mdl` for him exists in bf00/bf01/bf02 (checked all three listings). It may live in bf03–07, which are not extracted yet (chain paused on the disk-full order). Still HIGH — a real 2K22 model file — but the wiring lane should treat the base as pending.
- **#184 Jamal → Umaga:** Jamal was Fatu's RO&D ring name; the bios lane confirms "Direct — Jamal / Umaga (Edward Smith Fatu)". The 2K22 Umaga model IS his model, not a reference. (Found by the near-miss scan; the matcher originally missed it because the birth row reads "Jamal / Umaga".)
- All four also have older models as attires: Vader + Andre have VPW2 slots (14, 95) and No Mercy models (Andre: id4 1542, moveset 0x252, appearance 180–183, costume slot 45; Vader: No Mercy moveset-only, hidden-25 fid); Nakamura + Jamal have KoC2 models (undecodable).
- **Pending upgrades for these four:** Vader is also in 2K26 + 2K25 + 2K19 (multi-source index) — when those extract, his best moves to 2K26. The other three have no pending newer model recorded.

## MEDIUM — 4 wrestlers (No Mercy regular-roster model)

No 2K22 model for any of these (absent from bf00–02). The No Mercy model is the newest usable one; VPW2 (where present) and KoC2 stay as attires.

| # | Wrestler | No Mercy def (verified live via GitHub API 2026-11-19) | Also in |
|---|---|---|---|
| **#75** | Taka Michinoku | id4 1545, moveset fid 0x27a, appearance indices 192–195, costume slot 48 | VPW2 slot 70 (id4 0605); KoC2; same person as #480 |
| **#205** | D'Lo Brown | id4 774, moveset fid 0x224, appearance index 88, profile 72 | KoC2 (no VPW2 slot — not in VPW2) |
| **#232** | Buchanan (Bull Buchanan) | id4 1543, moveset fid 0x278, appearance index 184, profile 144 | KoC2 (no VPW2 slot). Game spells him "Buchannon" (sic) |
| **#480** | TAKA Michinoku | same No Mercy model as #75 (same person) | KoC2; same person as #75 |

- No Mercy models manifest: 3,586 AkiModels in the western-heart main extraction. **Face gap:** the extracted face OBJs are generic ("[Face] Male N") — the exact per-wrestler face OBJ needs the face-selection rule, which is not yet mapped (same class of gap as VPW2 body-part selection). Recorded, not solved.
- **0-based indexing caveat** (FILE-TABLE-CATALOGUE.md §3): repo OBJs/PNGs labeled fid N contain game file N+1. Applies to models/textures.
- The hidden 25 have **no** No Mercy models (moveset + params only, fids 0x2a6–0x2be). Big Show and Raven are NOT in the No Mercy regular roster (verified from the 99 moveset labels).

## PENDING — 1 wrestler

| # | Wrestler | Why pending |
|---|---|---|
| **#7** | Big Show | No model in hand anywhere. Present in **2K20** (CSF verified, extraction queued after 2K22) and **2K19** (batch 2 pending). Also an AEW Fight Forever route (Steam-gated, no extraction). XIX slot 019 `big` is an **unconfirmed texture-name hint only** — NOT counted as a model. No VPW2, no KoC2, No Mercy moveset-only (fid 0x2ac). |

## NONE — 1 wrestler

| # | Wrestler | Situation |
|---|---|---|
| **#2** | Raven | No model in any source, and no pending extraction covers him. Routes for a follow-up lane (from the multi-source index, all unextracted): **WCW/nWo Revenge** (N64, AKI engine — the AKI pipeline transfers directly), **ECW Hardcore Revolution** (Acclaim Attitude engine, new RE), **WWF SmackDown! Just Bring It** (PS2, Yuke's YOBJ/YANM family — XIX knowledge may transfer), Fire Pro Workshop edits. Road to WrestleMania (GBA) is 2D sprites — no 3D model. |

## LOW — 127 wrestlers (VPW2 low-poly only)

- **130 wrestlers have a VPW2 model** (all of sections 1–2: hidden 25 + remainder, including the 32 Originals). Of the 130, 3 have a better model (Vader, Andre, Taka → HIGH/MEDIUM), leaving **127 LOW-only**.
- **51 of the 127 also have a KoC2 model** (undecodable — an attire once decoded); **76 are VPW2-only**.
- VPW2 source: western-heart `muse/jp-sourcing`, `teardown/virtual-pro-wrestling-2/` — 2,470 models, 396 costumes, 130-wrestler roster. Per-wrestler file refs in the JSON: slot, id4, appearance index, moveset/params file indices. Hidden-25 head triples (face/body/hair) are in `lanes/audit-arena/pr111/vpw2-hidden25-models.json`.
- **The 32 Originals (#101–132)** are all LOW: blank CAW templates (VPW2 slots 98–129, shared appearance index 392, no real counterpart). Recorded plainly — they have no model to upgrade *to*; any upgrade is a design decision, not a sourcing one.
- VPW2 models are the keep-as-attires baseline. They are never the default where anything newer exists.

## UNDECODABLE — 344 wrestlers (KoC2 only)

- **401 wrestlers have a KoC2 model** (14/25 hidden, 38/75 remainder, 0/32 Originals, 349/349 section 3). Of those, 344 have *only* KoC2 — no VPW2, no No Mercy, no 2K.
- KoC2 source: `lanes/audit-koc2/bannon-live/assets/moves/koc2-roster.json` (363 distinct wrestlers, 429 entries with versions); ~6,413 `.mdl` files in KC2FIRE.001 (western-heart `muse/koc2`, TEARDOWN.md). Section structure mapped; vertex/face/bone layout open — needs a VIF interpreter. **Per-wrestler .mdl mapping is unmapped** — no individual file ref exists yet for any KoC2 wrestler; the JSON records the roster entry + the TEARDOWN.md pointer.
- **347 of 349 section-3 entries match the KoC2 roster verbatim** (after Shift-JIS decoding of the roster's hex-escaped names). The only 2 exceptions are **#133/#134 Mask de Panther V/W** — the canon list has a garbled "�V"/"�W" suffix (encoding glitch in the source); the roster has マスク・ド・パンサー with no suffix. They are almost certainly the same roster entry (two canon entries, one roster name); flagged for the KoC2 lane to confirm.
- **43 section-3 entries have versioned KoC2 entries** (02Ver, IWGPVer, short-hair Ver, …) — those versions are future attires once decoded.
- **38/75 for #26–100 is a lower bound.** Method: 7 direct Japanese-name matches + 31 same-real-person links via section-3 entries. A wrestler who is in KoC2 under his real Japanese name, has no section-3 entry, and has a VPW2 parody name would be missed (closing that needs a real-JP-name map for the parody entries). It does NOT affect any best pick — all 75 have a VPW2 LOW model, which outranks UNDECODABLE; it only affects attire-list completeness.
- **42 NO-SOURCE + 21 NO-SOURCE section-3 entries** (fictional KoC2 originals with no real counterpart): their KoC2 model is their only model. They are upgrade/rebuild candidates from their KoC2 appearance once the decoder lands — nothing newer exists to pull.

## Source-by-source findings

| Source | Status | Wrestlers with a model in hand |
|---|---|---|
| WWE 2K26 / 2K25 / 2K24 / 2K23 | 2K26 FitGirl v1.06 (115.7 GB) downloaded complete on VM, NOT extracted; extraction pipeline proven on fg-04; 2K25 probed healthy, paused; 2K24/2K23 queued. Disk freeze. | 0 in hand. 1 pending appearance recorded (Vader in 2K26 + 2K25, from the multi-source index only — do not guess others) |
| WWE 2K22 | bf00–bf02 extracted on VM (73 character dirs; v1.21 final build 11167313, CSF-verified); bf03–07 queued, chain paused on disk-full order. `.mdl` = JSFB-era, not yet GLB. | **4** (Vader, Andre, Jamal/Umaga, Nakamura) |
| WWE 2K20 | CSF verified (final build 4724861); extraction queued after 2K22. | 0 in hand. 1 pending (Big Show) |
| WWE 2K19 | Only staged per-wrestler GLBs are ch10002 (likely The Rock) + ch10102 (likely Stone Cold), medium confidence, UNCONFIRMED — and neither Rock nor Austin is in the 481. The "42 files" are entrance props, not wrestler models. | **0** for the 481. Big Show + Vader 2K19 models are gaps (batch 2 pending) |
| WrestleMania XIX | 1,141 CAW OBJs + 77 wrestler slots + 9,410 textures (western-heart PRs #1772/#1773/#1774). | **0 confirmed** for the 481. Only confirmed identity is slot 000 = Triple H (not in the 481). See hints below |
| WWF No Mercy | Full-ROM extraction on western-heart main (19,458 files; 3,586 AkiModels; 65 regular-roster wrestlers). | **5** entries (Andre, Taka ×2, D'Lo, Buchanan) |
| Virtual Pro Wrestling 2 | 2,470 models + 396 costumes, western-heart `muse/jp-sourcing`. | **130** |
| King of Colosseum 2 | .mdl geometry NOT decoded (needs VIF interpreter). | **401 present, 0 usable** |
| Tekken | King only (kin GLBs in game-reverse-engineering `teardown/tekken7-steam/`). | **0** — King is not a canon-list wrestler |

## WrestleMania XIX — hints, not identities

Only slot 000 = Triple H is confirmed (not in the 481). Texture-name hints exist but are **not** counted as models anywhere in this report; Mars's eye on the face contact sheets (PR #1773) is the only way to confirm them.

| Slot | Hint | Canon lead (if any) |
|---|---|---|
| 019 | `big` | Big Show (#7) — the only lead in the whole set |
| 023 | `flair` | Reference for #204 Dick Slender (Fire-Pro model of Flair) |
| 003 | `hg/nwo` | Reference for #142 Axe Dugan (Fire-Pro model of Hogan) |
| 001 / 090 | `rock` | The Rock — not in the 481 |
| 005 / 006 / 007 / 009 / 012 / 015 / 028 / 044 / 045 | `kurt`, `booker`, `rvd`, `edge`, `jeri`, `kan`, `bat`, `lce`, `rik/rikisi` | No canon-list match confirmed |
| 004 | `teiker` | Undertaker — not in the 481 |

## Identity rules (how people were matched across games)

- Matching used the bios lanes' real-person identities (`lanes/bios-numbers/`), not ring names: the same man appears in VPW2, No Mercy, KoC2, and 2K under different names (e.g. Jamal = Umaga = Edward Smith Fatu).
- **Direct entries** (KoC2 name IS the real wrestler, including parody renames like #480 WAKAゆきぐに = TAKA Michinoku) match normally. **Version variants** and **INFERRED** links (#271 Muhammad Dari→Ali, #273 Ryan Stacy→Gracie) match as direct, with the INFERRED flag carried in the JSON.
- **Fire-Pro-model entries do NOT inherit the model's model.** A fictional Spike/Fire Pro character whose documented real-life MODEL is a real wrestler is not that wrestler: #142 Axe Dugan is not Hulk Hogan, so the 2K22 Hollywood Hogan model is recorded as an upgrade *reference* for Axe Dugan, not as his best/attire. Same for #166 Kane Harlock (model: Shamrock → No Mercy), #182 Giant Roshumov (model: Andre → 2K22 + No Mercy), #194 Saber (model: Vader → 2K22), #204 Dick Slender (model: Flair → 2K22 + XIX slot 023 hint). **5 entries carry model references**; all 5 stay UNDECODABLE on their own KoC2 model.
- Same-person groups are in the JSON (`same_person_as`): e.g. #75 ↔ #480 (Taka), #5 ↔ #328 (Tenzan), #1 ↔ #473 (Izumida). Fire-Pro-model links are in `model_person_entries` (e.g. #316 → #19 Maeda).
- **Near-miss scan** (last-word surname matching against all 2K22 + No Mercy names, run after the fixes): 12 hits, all false alarms — Bart Gunn ≠ Billy Gunn; Johnny Smith ≠ Davey Boy Smith; Dragon Kid (Nobuyoshi Nakamura) ≠ Shinsuke Nakamura ≠ A-KID; Dynamite Kid ≠ A-KID; "Man" surnames (Boss Man vs Mystery Man / Curry Man); C.W. Anderson (Christopher Wright) ≠ Steven Anderson / Charles Wright / Martin Wright. No additional matches found. The scan DID catch the one real miss: #184 Jamal → Umaga.

## Unidentified models (listed separately, honestly)

- **WrestleMania XIX:** 76 of 77 slots unidentified (only slot 000 confirmed). See hints above.
- **WWE 2K19:** ch10002 (likely The Rock) + ch10102 (likely Stone Cold), medium confidence, unconfirmed; neither is in the 481.
- **No Mercy moveset 0805 "(Ho)"** (id4 2053, height 36, weight 500): UNIDENTIFIED. Weight rules out Funaki; the id table has no FUNAKI. Left unmapped — do not assign it to anyone.
- **KoC2 face parts:** per-wrestler .mdl mapping unmapped; no individual KoC2 model file can be named for any wrestler yet.
- **No Mercy faces:** exact per-wrestler face OBJ unmapped (generic "[Face] Male N" OBJs).

## Verification performed

1. **VPW2 canon-vs-roster.json:** 0 mismatches (appearance + id4, all 130 slots).
2. **M1 registry cross-check:** M1's 98 slots = canon VPW2 slots minus exactly slots 98–129 (the 32 Originals).
3. **Multi-source index cross-check:** KoC2 present 14/25 for the Hidden 25, matching PR #111 exactly.
4. **KoC2 roster verbatim check:** 347/349 section-3 entries match the decoded roster; only #133/#134 (Panther V/W, garbled suffix) differ.
5. **2K22 .mdl files confirmed on the VM** by read-only `ls` (5 files, real sizes — see HIGH table). Disk 100% full.
6. **No Mercy defs verified live via GitHub API:** Andre id4 1542, Taka id4 1545, D'Lo id4 774, Buchanan id4 1543 — moveset fids, appearance indices, costume slots all present in `work/wrestler-defs.json`.
7. **Near-miss surname scan** (2 rounds): caught #184 Umaga; all other hits false alarms.
8. **Spot-checks end-to-end (11 wrestlers):** #11 Vader, #98 Andre, #184 Jamal, #297 Nakamura (HIGH — VM files exist); #75 Taka, #205 D'Lo, #232 Buchanan, #480 Taka (MEDIUM — NM defs exist); #7 Big Show (PENDING + XIX lead); #2 Raven (NONE + routes); #1 Izumida (LOW — VPW2 slot 18, KoC2 present, NM moveset-only); #101 Original A (LOW — VPW2 slot 98, id4 0C01, blank template); #133 Panther V (UNDECODABLE — KoC2 present, no-source).
9. **Parser bugs found and fixed during this lane:** (a) birth-table parser was overwritten by a later master-part table in the same file (real_name="11" — corrupted same-person groups); fixed by bounding table parsing to its section. (b) Section-B parser ignored the clean "Real name" line and the "/" in "Jamal / Umaga"; fixed — this is what surfaced #184's HIGH match. (c) Same-person/model-person maps rebuilt on full name keys instead of birth-name-only (fixes #194 Saber → #11 Vader, #182 Roshumov → #98 Andre).

## Caveats

- **2K26–2K23 / 2K20 models are recorded as PENDING only where the sourcing lane or the multi-source index names a wrestler.** No guesses. When extraction lands, most HIGH/MEDIUM/LOW picks for WWE wrestlers will move up — the JSON is built to be re-run (update the pending lists, re-run `build_coverage.py`).
- **KoC2 #26–100 presence is a lower bound** (see UNDECODABLE section). Does not affect best picks.
- **Nakamura's 2K22 model is partial** (attire .mdl only; baseModel.mdl in bf03–07 or elsewhere).
- **No Mercy face OBJs and VPW2 body-part selection are unmapped** — the model *records* exist, but assembling a render needs the selection rules (a separate RE task).
- **2K22 .mdl files are not yet converted to GLB** — presence + file refs only, no renders.
- **VM disk is 100% full (1.7 GB free as of 2026-11-19 evening).** Nothing new can be extracted there until space is freed. This lane did read-only `ls` only and touched nothing.

## Follow-ups (for other lanes)

- **Wiring lane:** attire lists go into the roster from `model_coverage.json` once 2K26–2K23 models land. Best = `best_game`/`best_tier`; attires = every `models[]` entry with status `in_hand` / `in_repo` / `present_undecodable` (KoC2 attires activate when decoded). Originals (#101–132) have only their blank VPW2 template.
- **Upgrade lane:** 471 wrestlers need an upgrade (127 LOW + 344 UNDECODABLE). Priority order: (1) the 127 LOW — VPW2 model exists and is viewable, so the upgrade has a reference; (2) the 344 UNDECODABLE — needs the KoC2 decoder first, or a rebuild from the KoC2 appearance. The 5 model-references (Hogan/Shamrock/Andre/Vader/Flair) are the reference models for their fictional counterparts.
- **KoC2 decoder lane:** the VIF interpreter + per-wrestler .mdl mapping unlocks 401 models (344 of them have nothing else).
- **2K sourcing lane:** 2K26/2K25/2K20/2K19 extraction moves Vader (→2K26), Big Show (→2K20/2K19), and any other WWE wrestler in the 481 up to HIGH. Re-run this lane's builder after each extraction.
- **XIX lane:** confirming slot 019 (`big`) would give Big Show a MEDIUM model today — but only Mars's eye on the face contact sheets can confirm it.
- **Raven lane:** Revenge is the cheapest route to a Raven model (AKI engine, pipeline transfers).

## JSON schema (per entry)

`canon`, `identity`, `canon_name` (v2 suggestion), `real_source`, `real_source_link` (direct / firepro_model / version_variant / inferred / partial / no_source / none), `same_person_as`, `model_person_entries`, `models[]` (one per source game: `game`, `status`, `tier`, `label`, `files`, `location`, `note`), `best_game`, `best_tier`, `best_reason`, `upgrade_needed`, `needs_model`, `pending[]`, `leads[]`, `other_routes[]`, `model_references[]`, `notes[]`.
