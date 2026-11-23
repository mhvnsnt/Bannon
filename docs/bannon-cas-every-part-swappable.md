# Bannon — Every Part Swappable (CAS) — Coordinator Record
Date: 2026-11-23. Owner order 2026-11-22: every clothing item, hairstyle, every part of every model, swappable in Create-A-Wrestler parts — everyone's parts, clothes, skin, hair, tattoos, eyes, eyebrows, beard, eyelashes, eye color, teeth, everything swappable in WWE 2K26 on a custom created character — every single character, in editing and in character creation.
Status: workspace-only drafts. Nothing pushed, merged, live, or playable in-game. Headless proof only.

## Lanes
- Lane 1 (inventory): ~/workspace/bannon-cas-swappable-inventory.md (appendix; file pre-existed from Lane 3, sections preserved)
- Lane 2 (swap brick): ~/workspace/bannon-cas-swap/ — src/inventory.js, src/cas-swap.js, src/persistence.js, src/hair-joints.json, BANNON_CAS_SWAP.md, test/cas-swap.test.cjs — 27/27 tests pass
- Lane 3 (proof + landing prep): ~/workspace/bannon-cas-swap-proof.md, plus its own brick + 158-test harness in ~/workspace/bannon-cas-swap/ — 158/158 pass; hair-growth brick 21/21; CAS-parts catalog 31/31

## Verified 2K26 structure
200 CAS slots, 2,000 image slots, 60 attire layers + 40 head/body layers, two attire slots per superstar (in-ring + entrance, independent). Bannon extension: practical cap 10,000 slots per character (slots 1–200 = 2K26 base, 201+ = Bannon extension).

## Models measured (GLB, from files)
- Finn Bálor 2019: 3,551,084 B, 17 meshes, 177 joints, 0 hair joints, 71,927 tris
- Big Cass: 4,040,840 B, 14 meshes, 175 joints, 0 hair joints, 90,344 tris
- Elias: 3,706,116 B, 19 meshes, 310 joints, 134 hair joints (Hair_b00–b18), tris unmeasured
- Enzo Amore: 3,580,532 B, 20 meshes, 462 joints, 287 hair joints (Hair_b00–b157), tris unmeasured
- All four: 0 animations, 0 embedded images, same core J_/H_ skeleton, 0 morph targets in any GLB (body/face sliders have no mechanism; whole-mesh swap only)
- Totals: 70 mesh instances, 30 distinct mesh names across the 4 fighters. Named parts in CAS brick: 35 named, 20 choosable (10 Bannon hair + 10 Bannon beard; rest DLC catalogued, not in hand)
- 80 stock GLBs / 936 charIds are repo-only, 0 on disk — no stock part can be counted or swapped from here
- Mods on disk: 7.9 GB measured, contributing 0 CAS clothing or hair parts (110 files, all arenas/weapons/move packs)
- MCD staging: 307 files, 36 .mcd (8 character: 4 BaseModel + 4 Attire, one attire per model; 28 weapon/prop, 13 unique weapon types)

## Per-category results (Lane 3 proof: 12 ordered cross-character pairs among the 4 fighters + 4 data-only characters; Lane 2: 27-test engine)
| Category | Proven | Texture | Unverified | Refused | Notes |
|---|---|---|---|---|---|
| Clothing | 12/12 | — | — | 0 | Mesh transplant; 15 mesh instances in hand. Tops: Jacket Finn only, Tops Elias only, Outfit Enzo only. Bottoms 3/4 (Finn has Underwear). Shoes 4/4. Socks Enzo, kneepads/elbowpad Finn. |
| Hairstyles | 6/12 | — | — | 6/12 | Finn/Cass rig-less hair goes anywhere; Elias/Enzo rigged hair refuses everywhere else. 4 hair meshes, 1/model (Finn 9,001 verts, Cass 9,277, Elias 8,685, Enzo 7,101). 11 named (10 Bannon-original + Chun-Li Hair Buns DLC, not in hand). |
| Beard / facial hair | 0/12 | — | — | 12/12 (Lane 3) | CONFLICT — see below. 10 Bannon-original styles + 11 dye colours, data-choosable only. |
| Skin | — | 12/12 | — | — | head_color + body_color exist all 4, file-level only, UV unmeasured. M_Body 4/4 (12,699–12,767 verts), M_Head 4/4. Named skin tones: 0. |
| Hair (colour/length) | — | 3/12 | — | 9/12 | Only Enzo has hair_color.dds. 11 dye colours (data). Zero hair joints driven by any clip in hand. |
| Tattoos | 0/12 | — | — | 12/12 | Nothing in hand. SDB English mentions "tattoo" 24 times only. |
| Eyes | 12/12 | — | — | 0 | M_EYE 4/4 (626 verts except Enzo 578; 1,104 tris), eye_color texture 4/4. |
| Eyebrows | 0/12 | — | — | 12/12 | No brow mesh/node/texture; painted into head_color.dds, moves only bundled with skin. SDB mentions: 6. |
| Eyelashes | 12/12 | — | — | 0 | M_TransB_eyelash 4/4 (450–458 verts, 584 tris), eyelash_color 4/4. |
| Eye color | — | 12/12 | — | — | eye_color.dds 4/4; 0 named values. |
| Teeth | 12/12 | — | — | 0 | M_Teeth 4/4 (4,700–4,960 verts, 7,898 tris) + Tongue + MouthBag 4/4, jaw/tongue/teeth joints 4/4. |
| Face | 12/12 | — | — | 0 | M_Head 4/4; Head_Caruncle Elias+Enzo only; eyeshadow Elias only; nose piercing Enzo only. 0 morph targets. |
| Body | 12/12 | — | — | 0 | M_Body 4/4, 1 variant per model. 0 morph targets. |
| Accessories | 9/12 | — | — | 3/12 | 19 mesh instances (Finn 5, Cass 3, Elias 5, Enzo 6). All 3 refusals are Finn-as-donor (no accessory mesh). Mesh names differ per model — swaps need a name map. |
| Masks | 0/12 | — | — | 12/12 | 0 in hand; named: Vega Mask (Street Fighter DLC, not in hand). SDB "Masks %03d" format string. Data 1/4 (Maime wire mask only — book fact, no mesh). |
| Face paint | — | — | 3/12 | 9/12 | 0 named parts in hand; carrier is M_Combinations (same mesh as beard carrier), meaning unproven. SDB: 23 "face paint" mentions + "Body Paint Front/Back/Arms/Legs %03d". |
| Totals (Lane 3) | 87 PROVEN | 27 TEXTURE | 3 UNVERIFIED | 75 REFUSED | of 192 pairs. Bald (hide M_Hair) PROVEN on all 4. |

## Beard — the conflict, reconciled
- Lane 1 (re-measured, 247 workspace GLBs, 0 hits for beard/mustache/goatee names): beard geometry IS present on all 4 models as M_Combinations, the front-face chin-to-brow overlay — Finn 5,932 verts / 3,114 tris, Cass 4,650 / 2,672, Elias 3,988 / 3,059, Enzo 4,647 / 4,601. No mesh/node is literally named beard. The old "no beard mesh" claim is retired.
- Lane 2: no M_Beard mesh on any model — correct as a name, consistent with Lane 1.
- Lane 3: 0/12 beard swaps proven, refused as geometry (no beard mesh/node/texture) — this contradicts Lane 1's M_Combinations finding; Lane 1 explicitly recorded the disagreement.
- Reconciliation: M_Combinations geometry EXISTS and is the beard/face-paint carrier, but geometry alone cannot tell beard from face paint — the combinations_color texture check is still open (Finn/Cass Combinations is J_Head-driven; Elias/Enzo versions weighted only to the static vector root). So: beard is swappable as a DATA style (10 Bannon styles, choosable) and as a whole M_Combinations mesh transplant is unproven — do NOT claim beard mesh swaps proven until the texture check + a render eye-check confirm which Combinations texture is beard vs face paint. Big Cass beard on Enzo is NOT proven.

## Cross-character named results
- REFUSED: Elias hair on Finn/Cass (132/132 strand joints missing), Elias hair on Enzo (108/132 missing), Enzo hair on Finn/Cass (277/278), Enzo hair on Elias (258/278). Rigged hair works only on its own model.
- PROVEN: Finn hair to Elias/Enzo, Cass hair to Finn/Enzo, Elias tops to Finn, Finn jacket to Elias, Cass bottoms to Finn, Enzo outfit/socks/shoes to Finn/Cass, Enzo pierce to Finn, Elias eyes/teeth to Cass, Finn head to Enzo, Cass body to Finn. A 4-source outfit on Elias (Elias tops + Cass bottoms + Finn shoes + Enzo combinations) coexists.
- Lane 2 engine: shared-slot parts swap freely; material params (skin tone, two-tone hair colour, eye colour) work on all 4; eye colour composes with an eyes mesh swap.

## Book-named + custom (data layer only, no models)
Bannon/Marquis Deshaun Whitacre (Bannon is his persona, not a separate body), Finxsse (AWE Asset, Street Avenger), Maime (Book 5 Level 99, wire mask, Team Resistance, runs Core Unlocked pirate feed; also the inner voice, part of Marquis) — hairstyle/beard/clothing assignments DATA-ok; every mesh request REFUSED "no model in hand"; tattoos/eyebrows refused even in data. 86 book-named people total (names only, not enumerated). Custom characters: mesh parts refuse MISSING_MESH (no source mesh; author geometry in CAS first); material params only.

## Swap engine rules (Lane 2, 27/27)
- Conflicts never silently overwrite: occupied layer refuses LAYER_OCCUPIED; bald vs hairstyle, mask vs face paint (faceOverlay group), beard vs clean-shaven refuse CONFLICT; replace:true resolves and names the replaced part. 61st attire layer refuses LAYER_FULL (60/60). Mask/face-paint, beard/clean-shaven, 61-layer fill proven with labelled test-fixture parts only (no real geometry exists there).
- Persistence proven both ways: Story/Career/Universe apply → reload from disk → part present; Exhibition apply → visible in overlay → endSession → durable file byte-identical, reload shows no trace, earlier Story change survives.
- One real bug caught and fixed: O(n²) roster-size check that made the 10,000-cap test crawl (now a stored counter).

## SDB / repo-side CAS counts
- SDB: 714,104 strings total; English file downloaded live by Lane 1 (112,310 keys, 8,548,195 B, kept as bannon-cas-sdb-eng.json) — keyword hits are string mentions, not part counts: hair 71, beard 7, mustache 14, tattoo 24, face paint 23, mask 105, attire 328, hairstyle 0.
- Largest verified 2K26 CAS counts, repo-side, counts only with no per-category split: Island decode Available 1,617 / Purchasable 1,096 / Rewards 122 / DLC 2; OrionRewards 861 rows, type 8 CAS-part join 113/113.
- Only 1 of 83 CAS screens parsed (CAS_Screens.jsfb, 332 strings); 82 unparsed — per-category 2K26 totals do not exist in any public source or decoded table in hand.
- Named but not in hand: 7 Street Fighter DLC pieces (Ryu Top/Pants, Bison Top/Pants/Cape/Boots, Chun-Li Dress/Boots), Akuma Neckbeads, Chun-Li Wristbands, one unnamed Ringside Pass Season 6 part, Vega Mask, Chun-Li Hair Buns.

## Corrections found
- The parallel CAS-parts lane's MODEL_SLOTS table is wrong in 4 places against the GLBs (gives Finn, Cass, Enzo tops they do not have, among others) — swap logic must use the GLB matrix, not that table. Lane 3 uses the corrected table.
- Lane 3's first draft had a duplicate-`missing` function collision making every refusal return the missing-map; caught by tests (42 failures) and fixed (158/158). The hair-growth brick has the same latent collision (untriggered — refusals go through fail()); Lane 3 did not edit another lane's file.
- The hair lane's claim that beard is painted in head_color.dds (eye-checked) with 5 verified 2K26 facial-hair categories was NOT verified by Lane 3 — recorded as their claim, not Lane 3's.

## Landing plan (Lane 3; NO push/merge attempted)
- Branch `muse/cas-swap-proof` (collision NOT verifiable from here — list_branches is not in the connector's read-only set; git-authed lane must check with git ls-remote). PR target: base `muse/web-upgrade` in mhvnsnt/Bannon (freshest read-only anchor: PR #406 base sha 236f5ff6380e88e2182bfbd9939b2bef39512399, 2026-11-23).
- Repo search: 0 results for BANNON_CAS_SWAP / bannon-cas-parts / BANNON_HAIR_GROWTH — none landed; no open PR/issue matches "cas swap".
- Batch A text (~180 KB): Lane 3 brick + test, inventory md, proof md, plus parallel lane's src/test/md files.
- Batch B binaries (git-authed machine only): 4 fighter GLBs 15,078,128 B total; 55 colour DDS files 75,418,556 B; optional 4 textured GLBs 27,013,784 B. Do NOT land the ~376 MB mcd-stage port dirs or the full 122-file ~298 MB DDS sets.
- Git-authed lane must: CHECKPOINT first, run both test suites, secrets-grep, add binary dirs to BOTH deploy lists, open the PR without merging (merge coordinator owns sequencing).
- No PR numbers — nothing landed yet.

## What is playable now
Headless only, nothing live or in-game. The brick answers PROVEN/TEXTURE/DATA/UNVERIFIED/REFUSED for any category, character, and donor→recipient pair. No swapped character has been rendered or played; no CAS picker exists.

## Still blocked (exact blockers)
1. Rigged hair cannot move between models — Elias needs 132 strand joints, Enzo 277; Finn/Cass have zero; rigs share only 20–24 strand names. Needs authored hair joints, a re-rig, or the unrigged fallback (hair shape rigid to the head, strands frozen).
2. Beard, tattoos, masks, eyebrows, face paint have no proven swappable geometry — beard carrier M_Combinations exists but beard-vs-face-paint texture check is open; no tattoo file, no mask mesh, no brow part. Needs source assets or part-table decodes (82/83 CAS screens unparsed).
3. Body/face sliders have no mechanism — 0 morph targets in any GLB.
4. No model exists for Bannon/Marquis, Finxsse, Maime, or any custom character — names + data only.
5. Texture swaps are file-level only — UV compatibility unmeasured.
6. Nothing rendered or playable — needs brick reconciliation, landing, CAS picker wiring, Blender/phone eye-checks.
7. TWO swap engines exist in ~/workspace/bannon-cas-swap/ and disagree on two rules (rigged hair: refuse vs unrigged fallback; clothing: transplant-ADD vs shared-slot strict) — one engine rule must be picked before landing; landing both unreconciled ships contradictory answers.
8. No separable 2K26 CAS part library is in hand — the 4 models are baked per-model GLBs, so most clothing refuses cross-model in the strict engine and true "any clothing on anyone" needs real CAS part assets or a refit step (neither invented here); 5 categories inventory-empty; no render/fit check (a passing swap means geometry exists and layers are legal, not that it looks right).
