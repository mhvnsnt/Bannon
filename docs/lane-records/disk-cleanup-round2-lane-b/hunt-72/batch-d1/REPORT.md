# Batch D1 — HUNT + PULL Report (18 book-original moveset characters)

**Lane:** bannon-hunt-72/batch-d1 · **Date:** 2026-11-21 ~19:15–21:20 EST
**Workdir:** `~/workspace/bannon-hunt-72/batch-d1/`
**Downloads:** `~/workspace/bannon-hunt-72/batch-d1/downloads/` (18 files, ~1.08 GB, all size+hash verified, all contents listed)
**Manifest:** `downloads/SHA256SUMS.txt` · **PWM data:** `pwm_search_results.json`, `pwm_details.json`, `pwm_search_indie.json`

## ⚠️ STATUS: HUNT + PULL COMPLETE — CONVERT/WIRE/RENDER/PR BLOCKED

An **execution-risk flag** was raised on the `git fetch origin muse/web-upgrade` result
(~19:20 EST). Per task rules I stopped at the flag: **no clone/checkout/convert/wire/
render/gate/PR work was done**. Everything below is hunt + pull + on-disk verification,
ready for a resume lane once the flag is cleared (parent to confirm go-ahead with Mars).

Base at flag time: `muse/web-upgrade` head `2765971d` (verified via `git ls-remote`).
NOTE: MEMORY.md now records web-upgrade head `1d016530` (#259 merged during this window)
— the resume lane must re-check the head before branching `muse/hunt72-d1`.

## Mars rulings applied

- **481 CONFIRMED (~19:19):** all 481 canon names confirmed — HUNT.md caveat 3 is stale.
  All 9 D1 FIND-first matches (Ford/Cena, Akon/Jamal, Saito/Yamazaki, Arashi/Ohtani,
  Heath/Johnny Smith, Ghost/Hashif Khan, Great White North/Nakanishi, Hardcore Harry/
  Sasaki, Finance Demon/Fugo) are now Mars-confirmed. Style+look check at wiring still owed.
- **INDIE STAND-IN RULE (~20:09):** nobody stays procedural; closest indie wrestler with a
  2K26/25/24 mod gets attached. Applied to all 9 MAKE characters (see below).
- **No Daz builds:** Batch B verified no Daz/Genesis files exist anywhere in the workspace —
  Daz work is blocked until Mars pulls Genesis content. Donor-blend (PR #268) is the fallback.
- **Sheamus STILL off-limits** for Celtic Fury — never hunted.

## Per-character status

| # | Character | Route | Status |
|---|---|---|---|
| 1 | JOHN_FORD | FIND (Cena variant) | READY TO BUILD — JOHN_CENA model in game; needs Ford head (grown crew cut + beard/stubble) + Marine-era attire variant. No download needed. |
| 2 | AKON_WARRIOR | FIND | ✅ **Umaga 2K22→2K26 mod IN HAND** (Umaga = Jamal the person, same Samoan power striker). KoC2 `jamal.glb` fallback verified on disk. |
| 3 | KENJI_SAITO | VPW2 Yamazaki | VPW2 "in_repo" per mapping_481 — **assembled model file NOT verified** (see §VPW2). 2K mod hunt: PWM 0, web 0. MAKE fallback RONIN→SCIMITAR. |
| 4 | HIKARU_ARASHI | VPW2 Ohtani | Same as Saito. 2K mod hunt: PWM 0, web 0 (CAWs.ws moveset data only). MAKE fallback AJ_STYLES→RICOCHET. |
| 5 | HEATH_BROKER | VPW2 Johnny Smith | Same as Saito. 2K mod hunt: PWM 0, web 0. MAKE fallback JERICHO→NEMETH; Vince-suit donor in hand. |
| 6 | GHOST_OF_LAHORE | KoC2 GLB | ✅ `hashif-khan.glb` verified on disk (296,488 B). Needs pipeline verify + wire. |
| 7 | GREAT_WHITE_NORTH | KoC2 GLB | ✅ `manabu-nakanishi.glb` verified (294,008 B). Nakanishi 2K hunt: PWM 0, web 0 (Fire Pro 2D only). |
| 8 | HARDCORE_HARRY | KoC2 GLB | ✅ `yoshihito-sasaki.glb` verified (294,472 B). Y. Sasaki 2K hunt: PWM 0, web 0 (only Kensuke Sasaki Dimma mod — different person). |
| 9 | FINANCE_DEMON | KoC2 + 2K upgrade | ✅ **Chono 2K23 mod IN HAND** (the hunt's named alternate, suited + glasses) + `fugo-2-yumeji.glb` fallback verified (294,844 B). |
| 10 | ASTRID | Indie/lookalike | ✅ **3 blonde female lookalikes IN HAND**: Maryse 2K26, Stacy Keibler 2K22, Tiffany Stratton 2K22. No fitting indie blonde model exists (Masha/Megan GFX-only). |
| 11 | AUDITOR_PRIME | Indie/suit+mask | ✅ **Suited-man donors IN HAND**: Vince '98 Suit 2K26 + Miz '26 2K26. No masked-suit mod exists anywhere — donor-blend suit body + El Grande Americano mask (PR #268), matched set with Second. |
| 12 | AUDITOR_SECOND | (matched set) | Same as Prime — hooded-mask variant. |
| 13 | CELTIC_FURY | Indie Scot | ✅ **3 candidates IN HAND**: Joe Hendry 2K26, Wolfgang 2K19, Drew McIntyre Kilt '20 2K19. No Sheamus hunted. |
| 14 | CHIP | Indie showman | ✅ **Donors IN HAND**: Miz '26 2K26 (sharp-dressed showman, best fit), Effy 2K19, Danhausen 2K26. Matched set with Dice. |
| 15 | DICE | Indie showman | Same as Chip — Miz '26 base, flashier variant. |
| 16 | GENERAL_VANCE | Military | ✅ **General Hugh G. Rection 2K25 .mcd IN HAND** (Misfits in Action pack) + ATLAS_VANCE donor-blend for family resemblance. Kurt Angle GM 2K19 FAILED (Mega dead). |
| 17 | LADY_RHIANNON | British female | ✅ **2 candidates IN HAND**: Paige Port 2K22 (British, .mdl) + Maryse 2K26 (regal blonde). Xia Brookside 2K26 was MISLABELED (contains Joe Hendry, no Xia). |
| 18 | LION_OF_PUNJAB | Turbaned power | ✅ **3 candidates IN HAND**: Jinder Mahal '23 2K22, Jinder Mahal '21 2K19, Veer Mahaan 2K26 (4 variants). |

**Score: 15 of 18 have a real model in hand (2K mod or KoC2 GLB).**
The 3 without a verified file are the VPW2 trio (Saito/Arashi/Heath — VPW2 assembly owed,
no 2K mod exists). John Ford needs a variant build, not a pull.

## Download manifest (all verified on disk: size + SHA-256 + contents listed)

| File | Target | Source | Size (B) | SHA-256 (first 16) | Contents confirmed |
|---|---|---|---|---|---|
| `umaga_2k26` | AKON_WARRIOR | PWM foste244, Mega | 28,082,940 | `47c9fa7dc88df776…` | 967_Umaga baseModel.mcd + 947_Attire.mcd (note: attire file numbered 947 inside 967 folder — port quirk) |
| `umaga_green_2k22` | AKON (backup) | PWM Breezus, Mega | 8,389,568 | `bcda77ed0be8beb6…` | ⚠️ TEXTURES ONLY (tights color+nrm, 2 files) — NOT a model |
| `chono_2k23` | FINANCE_DEMON | PWM tkn57, Mega | 28,054,074 | `f78838aaa3cb5e0a…` | 486_Masahiro_Chono baseModel.mdl + attire .mdl, jacket + glasses textures |
| `jinder_2k22` | LION_OF_PUNJAB | PWM red, Mega | 2,649,295 | `6417d2f8b7d928e7…` | 318_Jinder_Mahal_2019 318_Attire.mdl + head_color |
| `jinder_2k19_joe` | LION (backup) | PWM Joe, Drive | 39,799,671 | `c46534c370d46254…` | ch31802.pac + ch31804.pac |
| `veer_2k26` | LION (backup) | PWM DerEnno, Drive | 204,280,690 | `a8fbfe55f126e16e…` | 4 Veer variants (2K23/2K24 × facepaint/no), each baseModel.mcd + attire .mcd |
| `drew_kilt_2k19` | CELTIC_FURY | PWM Joe, Drive | 58,539,368 | `3dda003e7ba3acec…` | ch27802.pac + ch27804.pac (Drew McIntyre Kilt '20) |
| `wolfgang_2k19` | CELTIC_FURY | PWM Joe, Mega | 44,837,971 | `f78ea3a44c2a941a…` | ch33502.pac + ch33504.pac |
| `xia_2k26` | CELTIC_FURY | PWM JackCrimsonCAWs, Drive | 32,395,217 | `6b89517cb206b0f0…` | ⚠️ MISLABELED: contains **Joe Hendry 2K26** (slot 1500, baseModel.mcd + Attire.mcd), NO Xia Brookside |
| `stacy_2k22` | ASTRID | PWM rahmanrefat16, Mega | 10,414,059 | `301370ba79c7f272…` | 974_Stacy_Keibler baseModel.mdl + attire .mdl |
| `maryse_kelly_2k26` | ASTRID/RHIANNON | PWM Antcorex, Mega | 91,165,781 | `d3e9c5107a75028a…` | Maryse Raw 09 (291_Attire.mcd) + Kelly Kelly Raw 09 (.mcd); zip-test "failure" is only a unicode-❤️ readme filename warning, all entries OK |
| `tiffany_2k22` | ASTRID (backup) | PWM Joe, Drive | 127,303,967 | `70dc1f4819ca424e…` | 611_Becky_Lynch_2019 baseModel.mdl + attire .mdl (Tiffany port on Becky base) |
| `paige_port_2k22` | LADY_RHIANNON | PWM Robert, Drive | 21,702,074 | `0b0fa27651e2f810…` | 815_Mia_Yim_2019 815_Attire.mdl (Paige port on Mia Yim base) |
| `vince98_suit` | AUDITORS/CHIP/DICE | PWM Jeb, Mega | 28,229,356 | `4be117c0a1a7d5bad…` | 173_Attire.mcd + jacket/bottoms/hair textures (Vince McMahon '98 Suit, 2K26) |
| `miz_26` | CHIP/DICE/AUDITORS | PWM Breezus, Mega | 110,541,316 | `989eb2f0484a91dd…` | 218_The_Miz_2026 218_Attire.mcd (2 variants) |
| `effy_2k19` | CHIP/DICE | PWM Grix, Mega | 25,440,432 | `458fcf5787624a4b…` | ch34702.pac |
| `danhausen_2k26` | CHIP/DICE | PWM Breezus, Mega | 75,860,243 | `511085a6b83584a6…` | 104_Danhausen_BACKLASH 104_Attire.mcd |
| `misfits_2k25` | GENERAL_VANCE | PWM Willywardorion, Mega | 172,922,344 | `e392f4f72751338f…` | 4 models: Cpl. Cajun 165, Lt. Loco 166, Sgt. AWOL 167, **GENERAL HUGH G. RECTION 168** — each baseModel.mcd + attire .mcd |

Full hashes: `downloads/SHA256SUMS.txt`. Source URLs: `pwm_details.json` (+ Jinder tokens resolved in-session; see §Links).

### KoC2 GLBs verified on disk (pre-existing, `~/workspace/creator-koc2-renders/glb/`)

| File | Size (B) | SHA-256 |
|---|---|---|
| `jamal.glb` (Akon fallback) | 298,480 | `1100ea6ea6515c7c65a6a956b88192626eac127eb7aa170a7c610b026208bf83` |
| `hashif-khan.glb` (Ghost) | 296,488 | `2f935b4f6ef43edd4c67922854e2b898c9d63420a9d6942b94c32af9d9ac4fbb` |
| `manabu-nakanishi.glb` (GWN) | 294,008 | `77411092a34270bf3575271be0bea08c45f4b6e54ee0e925fb7841c4acd6c9d8` |
| `yoshihito-sasaki.glb` (Harry) | 294,472 | `e01a1db60a0d5b1083fcae27396cba44c6fdb3a7e9b2ad3b4e4743bbc00b2681` |
| `fugo-2-yumeji.glb` (Finance fallback) | 294,844 | `55f174c0ecb1d13903f7f9700d696e0369b2fe4fa1e19a127c0c7692a12071db` |

KoC2 proportion defect was FIXED ~18:44 (render-driver bug, not geometry) — still verify
proportions on wiring per task rules.

## 481 matches — verified vs MAKE

- **Confirmed by Mars (all 9):** Ford/Cena, Akon/Jamal, Saito/Yamazaki, Arashi/Ohtani,
  Heath/Johnny Smith, Ghost/Hashif Khan, Great White North/Nakanishi, Hardcore Harry/
  Sasaki, Finance Demon/Fugo.
- **Style+look verification at wiring:** still owed for all (blocked by flag). Notes for the
  resume lane: Umaga IS Jamal (same man — no likeness gap); Chono fits Finance Demon
  (veteran black-clad corporate heel, jacket + glasses in the mod); Jinder/Veer fit Lion
  of Punjab (turbaned Punjabi powerhouse — Jinder wears the turban); Hendry/Wolfgang/Drew
  fit Celtic Fury (Scottish brawlers; Drew has the kilt); Rection fits General Vance
  (military general in fatigues); Paige is British (Rhiannon) but goth, not regal —
  Maryse is the more regal read; Stacy/Maryse/Tiffany are all blonde (Astrid) with Maryse
  the iciest/elegant read.
- **Treated as MAKE (donor-blend, PR #268):** Auditors (no masked-suit mod exists),
  Chip/Dice (Miz/Effy/Danhausen donors in hand — attach vs blend is the resume lane's call
  per the indie rule; Miz '26 is the cleanest attach), John Ford (Cena variant build),
  Saito/Arashi/Heath (only if VPW2 assembly fails).

## Genuinely not found anywhere (everything checked)

1. **2K22 Jamal file** ("WWE 2K22:in_hand" per mapping_481): NOT on disk — checked pwm-free/
   (89 entries, no Jamal), 2K22 sources, stock audit (char 1301 Jamal = NOT-LOCATED, no
   .mcd), workspace-wide find. **Superseded:** Umaga 2K22→2K26 mod (same person) is in hand.
2. **2K mods for Yamazaki / Ohtani / Johnny Smith / Nakanishi / Yoshihito Sasaki:**
   PWM API search = 0 hits each; web search = 0 (only Fire Pro Workshop edits — 2D sprites,
   unusable as 3D models — and a CAWs.ws SvR moveset for Ohtani, data only). One alternate
   3D source exists for Yamazaki + Nakanishi: the No Mercy ROM mod "WWF vs. the World v2.5"
   (oldskoolreunion.com) includes both in its roster — whole-mod download, not pulled.
   Kensuke Sasaki Dimma 2K19 mod exists but is a DIFFERENT person (not Yoshihito).
3. **Masked corporate-man / suit-mask mod** (Auditors): PWM "suit" search (95 hits) yielded
   only suited real wrestlers (Vince, Miz, Solo, Mr. Fuji) and no masked+suited man;
   La Parka 2K25 exists but is a luchador skeleton suit (wrong read, not pulled);
   AreZ/Aramis (indie masked) = 0 on PWM.
4. **Indie blonde female model** (Astrid): Masha Slamovich + Megan Bayne = GFX-only on PWM;
   Hyan / Alice Crowley / Dani Luna / Jody Threat = 0. (Lookalike route covers it.)
5. **Kurt Angle – General Manager 2K19** (red): Mega API error -16, file likely removed.
   (Moot — Vince suit + Rection cover the need.)
6. **Sgt Slaughter model:** PWM = menu renders only, no model.
7. **Military-general model besides Rection:** PWM "Military" = 0; "Rection" = Misfits pack only.
8. **Joe Hendry PACK 2K24** (Guyanese King, dl:1373): download is a **Drive folder**
   (https://drive.google.com/drive/folders/1zq5MTiSa_T_kVDyyqbH8eigJSsMhozO9) — not pulled;
   moot, the mislabeled "Xia" entry delivered a Hendry 2K26 model anyway.
9. **Isla Dawn ROH '26 2K26** (DivaDash2026): download is a **Drive folder** — not pulled;
   weak fit for Rhiannon (witch gimmick) anyway.
10. **Umaga 2K19 (CaW Life):** MediaFire link, not fetched (2K26 + 2K22 Umaga already in hand).

## VPW2 trio — open verification for the resume lane

mapping_481 claims Yamazaki (#16), Ohtani (#24), Johnny Smith (#39) are
"Virtual Pro Wrestling 2:in_repo". I could NOT verify an assembled model file:
- No `*yamazaki*` / `*ohtani*` / `*johnny*smith*` files in the wave3h clone (sparse
  checkout — `assets/models/` holds only `2k26/`); no `.obj` files at all in that clone;
  `model_sources.json` (67 chars, wave3h-bloom snapshot) has 0 VPW2 entries.
- GitHub code search confirms Yamazaki/Ohtani exist in-repo as **moveset data + docs**
  (`moveset-creator/app/data/wrestlers/kazuo-yamazaki.json`, etc.) — not as model files.
- Likely state: VPW2 *parts* (mesh pool) are in the repo but the three need an **assembly
  job** like CHAINMAIL's (VPW2 parts in repo, not assembled). The resume lane must check
  the web-upgrade tree (via API, not a local sparse clone) for assembled VPW2 GLBs/OBJs
  before counting the trio as FIND.
- No Mercy "WWF vs. the World v2.5" is a fallback 3D source for Yamazaki (and Nakanishi).

## Download source links (PWM /mod/ URLs, all resolved 2026-11-21)

- Umaga 2K22→2K26 (foste244): https://mega.nz/file/SvJDADKB#FGU4yMafdX6VNev0HxX7p6wmAiQo_FC6-lF_PW_Pgjg
- Umaga Green attire 2K22 (Breezus): https://mega.nz/file/M9Z2nZwb#anyqqV-DyMNBJ6DdDbJc7RuZrQVAFoB1fukDRO2kG90
- Masahiro Chono 2K23 (tkn57): https://mega.nz/file/ZwsByaJb#1I3Ho-h-JJL1d3yR5JEnbNXRrGvtY-JJDwQkpIn14SA
- Jinder Mahal '23 2K22 (red): https://mega.nz/file/ffADGLIA#RsaEtFd029ACCu4ciYZsBUheUaN8tAX6afOC3tf17gc
- Jinder Mahal '21 2K19 (Joe): https://drive.google.com/file/d/1tNfZ7bMccScKX1s1CE1LtGy6f4Lal0nl/view
- Veer Mahaan 2K26 Port (DerEnno): https://drive.google.com/file/d/1Uz6zc9yUc9vCsj8MpX_nK92vJHL_KnhR/view
- Drew McIntyre Kilt '20 2K19 (Joe): https://drive.google.com/file/d/11ObwSvc-5y-EErJs4fe6P5OyHK-nbS4G/view
- Wolfgang 2K19 (Joe): https://mega.nz/file/tG53CBSY#51Dtd7FJdgLUEM51j5JdAd-H6RVxtt3qSXhwf_VQk_I
- "Xia Brookside" (= Joe Hendry) 2K26 (JackCrimsonCAWs): https://drive.google.com/file/d/1LoPCJq4Wmen-2yUo2Oue3n7oHcd9Gj1C/view
- Stacy Keibler 2K22 (rahmanrefat16): https://mega.nz/file/kkRWTJZT#fSDFZBYOBan0Zhj7HIgRatuiBo9rCYC9rSd4itBIV34
- Maryse & Kelly RAW 09 Pack 2K26 (Antcorex): https://mega.nz/file/9oFSQYRQ#YUNsMDFNqsw13Wk0lJr3PTQ605iUKuPg82-iisLqQ8w
- Tiffany Stratton 2K22 (Joe): https://drive.google.com/file/d/1FMli20jUmIlz0CrRUit0vHz0a-ArQhxP/view
- PAIGE PORT 2K22 (Robert): https://drive.google.com/file/d/1EN85sta4wixVYfuV-UNZ6Qw4sI0cEX-g/view
- Vince McMahon '98 (Suit) 2K26 (Jeb): https://mega.nz/file/nxxDXQgT#27WtwGbnVVPDMAuxORVw8IC_2LskRiBsaC9X9JhvSM0
- The Miz '26 2K26 (Breezus): https://mega.nz/file/QtRCiS5L#3VFjKwUrKAxukZTbkosWD1Vf8LGJTvivKKO9bw6OR7A
- Effy 2K19 (Grix): https://mega.nz/file/ht9y2KQQ#F6PLRRAOJfk1qbKNcp7GBv17Uvv_qobvtiGw1zPJiEc
- Danhausen BACKLASH '26 2K26 (Breezus): https://mega.nz/file/Qs4nxZiA#jPxucwozUxUzFoImKftn6DOGbVldiwsIRcXh0DwGIFA
- MISFITS IN ACTION 2K25 (Willywardorion): https://mega.nz/file/MpsgSYDa#CFfC6LpxBXKB87D5T32Fi65HwH_vj37YT8so_oSM4dE
- FAILED: Kurt Angle – General Manager 2K19 (red): https://mega.nz/file/WdIlxC6S#R-TlSeEx7TKD9xMfNVk-Ib-dONyYCHzNn7D9AmWGXFs (API -16)

## Resume-lane handoff (once the flag clears)

1. Re-check `muse/web-upgrade` head (was `2765971d` at flag; MEMORY.md says `1d016530` now).
   Branch `muse/hunt72-d1` from current head. PR vs `muse/web-upgrade`.
2. Fixed converter ONLY (PR #264 + wave 3h BONE-variant fix; canonical converter in repo
   `tools/` + branch `muse/2k-skinning-fix`; recipes in
   `~/workspace/joemashups-convert-wave3h/REPORT.md`). Do NOT fork a second converter.
3. Convert order (2K-quality first): Umaga 2K26 → Akon; Chono 2K23 → Finance Demon;
   Hendry 2K26 → Celtic Fury; Miz '26 → Chip/Dice base; Vince suit → Auditors (+ El Grande
   mask blend); Rection → General Vance (+ Atlas blend); Maryse 2K26 → Astrid;
   Paige 2K22 → Rhiannon; Jinder '23 → Lion of Punjab.
4. KoC2 GLBs: pipeline-verify + wire Ghost (hashif-khan), GWN (nakanishi), Harry
   (y. sasaki); Jamal + Fugo as fallbacks. Verify proportions (head-fix landed, still check).
5. VPW2 trio: verify assembled-model location on web-upgrade tree first (see §VPW2);
   if parts-only, assembly job or MAKE fallback.
6. John Ford: Cena-variant build (head + attire) on the existing JOHN_CENA model.
7. Gates incl. A7 (skin-complete). Posed renders for every model, look-checked before landing.
   Gitleaks before push. NO-SPARSE-COMMIT (verify tree vs branch tree SHA; never `git add -A`).
   No force-push/rebase of pushed work. Verify every blob on origin.
8. Disk: downloads are ~1.08 GB in this workdir; clean up staging promptly after conversion
   (workspace headroom was ~15 GB at 20:55 and shrinking ~1 GB/hr across lanes).
9. `umaga_green_2k22` is textures-only — do NOT treat as a model. `xia_2k26` is Joe Hendry,
   not Xia Brookside. `tiffany_2k22` sits on a Becky Lynch base; `paige_port_2k22` on a
   Mia Yim base. `veer_2k26` is 204 MB with 4 variants — convert ONE variant.
10. Nothing was bought. No PR was created. No files were pushed.

## Files in this workdir

- `REPORT.md` — this file
- `downloads/` — 18 verified downloads + `SHA256SUMS.txt`
- `pwm_search.py`, `pwm_search_results.json` — PWM round 1 (22 queries)
- `pwm_details.py`, `pwm_details.json` — /mod/ URL resolution (15 mods)
- `pwm_search_indie.json` — PWM round 2/3 (indie + suit + military searches)
- `rar_list.js` — RAR content lister (node-unrar-js, headers only, no extraction)
