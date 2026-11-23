# Bannon — decrypt ALL of it, and wire it up

- Date: 2026-11-23. Coordinator synthesis of four lanes + the gap hunt. Living record — update it when a batch lands or a blocker clears; do not let it go stale.
- Owner direction (2026-11-23): get it ALL decrypted and wired up how it needs to be so the game can be fixed.
- Owner redirect (2026-11-23 09:21 EST): already-done FIRST. For every missing decode/extraction, the first route is finding it already done (community sources, mods, repos) — free only, no paywalls, no piracy, no buying. Only decode from scratch when no already-done source exists, and record which route each item took. Do not redo work someone already did.
- Owner callout (2026-11-23 09:43 EST): lanes kept saying "missing" for things already in hand. The spinebuster was decoded and sitting there, 19 clips sat in the repo since PR #231, the AnimIT linkage file was on main all along. NOTHING gets labeled missing / gated / blocked anymore without hunting the already-done source first. Every gap left standing carries its exact file + location + unlock step — no vague labels.

## 0. How to read this record

- **Sections behind it** (read these for the detail; this file is the synthesis):
  - `bannon-decrypt-all/inventory.md` — the counted inventory (2026-11-23 13:27 UTC snapshot).
  - `bannon-decrypt-all/community.md` — the 2K26 community pull (AuroraForge, menu packs, anim packs).
  - `bannon-decrypt-all/local-decodes.md` — the in-sandbox decode runs (banks, loose clips, port packs).
  - `bannon-decrypt-all/cak-unlock.md` — the costed Aurora/Windows runbook.
  - `bannon-decrypt-all/gap-hunt.md` — the gap-by-gap verdicts (FOUND ALREADY DONE vs NOT IN HAND with exact blocker).
- **"Decoded" is not "wired" and not "live."** A batch counts as done only when it is merged AND appended AND phone-verified. Everything in §3 is workspace-prepared until it rides the merge route.
- **Numbers here are snapshots with timestamps.** The decode runs were still moving while lanes counted; where two lanes disagree, the later timestamp wins and the disagreement is flagged.

## 1. Inventory — headline numbers vs the 2026-11-22 baseline

Baseline (execution record, 2026-11-22 ~13:45 ET): 52,119 files / 60.71 GB mapped (38.5%), ≤1.8% extracted, ~0.2% decoded, 0/28 systems at score 2, 169 clips decoded, ~0.36 GB decoded total.

| Measure | Baseline | Now (2026-11-23) | How verified |
|---|---|---|---|
| Mapped (2K26 whole game) | 52,119 files / 60.71 GB, 38.5% | **Unchanged — carried, NOT re-audited** (no local copy of the coverage doc) | Carried from `docs/2K26-COVERAGE.md` v1.06 |
| Extracted | ≤1.8% | **Unchanged — carried, NOT re-audited** | Carried |
| Decoded (2K26 clips) | 169 clips, ~0.36 GB | **15,942 unique valid 2K26 motion clips on disk, 19 GB** — 78/78 MotionArea banks decoded (20,010 decoded files this run, 11,819 new clips landed, 0 real failures), post-hoc independent re-verification 15,942 checked / 15,942 passed / 0 failed, worst quaternion error 4.44e-16. NOTE: the decode manifest credits 15,179 — its counter is 763 low; the disk is the truth. | Counted on disk + independent re-verification (local-decodes lane, final) |
| Decoded (strings) | Sdb "0 decoded, encrypted" | **FALSE — 714,104 strings decoded**, ENG file 8,548,195 B, 112,310 keys, sha `49b46193…`, verified on disk and matching the repo manifest | Inventory lane, file check |
| Structure (systems ≥ score 1) | 12/28 | **17/28 — baseline was a miscount, corrected** | Inventory lane |
| Appended / live (engine bricks) | 0% | **Not 0% — 8 of 23 append bricks already live** (ring kit + chop + 6 more) | Merge-prep contradiction settle |
| Systems at score 2 (values decoded + wired + playable) | 0/28 | **0/28 — unchanged. This is still the weak side.** | Inventory lane |
| Clips proven to play in a real match | 1 (chop, motion 4662) | **1 — unchanged** | Live build state |
| Tier 0 (bf02) | "All 8 files done" | **7 of 8** — CharProfileTable was deliberately never re-decoded; its output lives only in the VM workdir | Inventory lane |
| MotionArea banks | 49/78 done | **78/78 DONE** (completed after the inventory snapshot; see §3) | Gap-hunt manifest read |
| Loose .clip files | "974 pending" | **Wrong label — 974 is the already-decoded MotionArea stock-clips manifest row count. Actually pending was 1,232 files / 227 moves — now DONE, 0 failed** | Local-decodes lane |
| Port packs | 1,221 entries → 1,207 JSONs | **Verified exactly. Converted to Bannon shape: 996 converted, 211 refused (correct fail-closed, non-body tracks), 0 other failures** | Local-decodes lane + independent sibling run, byte-identical |
| VPW2 | 6,291 converted | **Verified: 6,291 + 1 extra receiver file. IK retarget build PROVEN — a sibling lane built it today (23 clips, 0 refused). Remaining step is running the retargeter over all 6,291 clips; inputs are already v3.2 on disk (sampled 40/40 with v3.2 labels), no re-conversion needed.** | Inventory + local-decodes lanes (final) |
| Merged clip manifest | 234 rows / 232 unique hashes | **Verified: sha matches, all rows point at files** | Inventory + merge-prep lanes |
| "49 failed clips" | 49 failed | **Spurious — zero real clip failures. All 49 are the per-bank `manifest.json` artifact** | Local-decodes lane |

### Baseline claims this record corrects (do not quote the old versions)
- "No spinebuster clip" — FALSE. Four verified spinebuster clips decoded on disk (`2861105D5F534E81` One-Handed Spinebuster 1, `226D6B4F2643BFB2` Military Press Spinebuster, `FA595D230BE11537` Spinebuster 13, `38542F269BF371A6` Spinebuster 15 — all bank `MotionArea_50375_50990.clips`, bf03). Linkage lists 37 spinebuster-named moves.
- "AnimIT linkage file missing / root blocker" — FALSE as a file claim. `move-clip-linkage.json` is on **main** (PR #231 v3 set: `assets/moves/2k26/move-clip-linkage.json`, `linkage-index.json`, `nonmove-motion-clips.json`, `clip-catalog.json`) and in the workspace (3,500,441 B, 8,167 move-id keys, 83% named). What is genuinely open is the **name join for the 1,375 all-TBD moves (17%)** and the motion-id→move-name join for newly decoded banks — not the file itself.
- "19 clips sat in the repo since PR #231" — does not match any PR #231 count. PR #231 landed **169 decoded / 97 landed** (124 + 45 follow-up). Do not quote 19.
- "29 banks remaining" — stale. Banks finished during this run (78/78).
- "974 pending loose clips" — wrong label (see table).

## 2. Routes — already-done first, with status

| Route | Status | What it delivered / what it cannot deliver |
|---|---|---|
| **A. Community already-extracted (2K26)** | DONE (2026-11-23) — haul in `~/workspace/bannon-2k26-pulled/` (1.2 GB) + `MANIFEST.md` | AuroraForge NT100 v2.2.25 source + Linux build (checksums matched); 2 menu makeover packs (AEW, Monday Night Wars — real extracted 2K26 menu art, hundreds of pictures + 1 intro video); 5 anim packs (Kane, Goldberg, Batista, Brock Lesnar entrances + F5; Elias performance pack + 2 character models + the only menu screen files in the haul); 111 new 2K26 move names + categories (published article, cross-check). Sources: PWM (public listings, free Mega/Drive links), AuroraForge GitHub releases page. SmackTalks = 2K19-era tools only; Nexus = barely anything for 2K26. Paid stuff skipped (CakeView, Tribute, Gorilla tools, paid mod pack); full modded-game YouTube download skipped (game copy, not extracted files). |
| **B. Community already-extracted (2K23)** | RUNNING (sibling lane, menu files first) | Coordinate, don't duplicate. This record covers 2K26; the 2K23 lane owns 2K23. |
| **C. In-sandbox decodes (K26Decode)** | DONE for banks + loose clips + port-pack conversion (see §3) | The only already-decoded 2K26 clip JSONs in existence are the ones this and prior lanes produced — the already-done check found no public source of decoded MotionArea JSONs (web searches: game stores, reels, unrelated Pastebin; no GitHub repo with decoded 2K26 clips). |
| **D. CAK unlock (Aurora on Windows)** | PREPPED, NOT RUN — blocked on two things (§5) | Answers only some questions (see §5). The fallback for items with no already-done source. |
| **E. TerraBox / TorBox** | TerraBox signed in (fmmg.mars@gmail.com, Premium+) — **NOT YET LISTED**. TorBox checked: holds exactly one torrent (Cartoon Network documents) — nothing Bannon. | Browser requirement (§6): list the TerraBox account and check for the five bank filenames, any low bank, any referee .mcd, any 2K23 PAC, the exe. Records say nothing has been uploaded to TerraBox yet. |
| **F. VM (Oracle game server)** | Records only — paths NOT yet verified from here | Browser/VM requirement (§6): verify bf02 extraction dir, bf03 extraction dir, movesets output workdir. |
| **G. Merge route (PR #424)** | IN PROGRESS — Buckets A + C pushed; B files + model_sources.json + workflow file still to go | The only way finished batches reach the live game. See §4. |

### AuroraForge vs Aurora CAK Foundry — do not conflate them
Two different tools, different authors. **AuroraForge NT100 v2.2.25** — free, public GitHub releases page WORKS, source + Linux build pulled and checksums matched (community lane). **Aurora CAK Foundry v1.7.5 / v1.7.5a** (Dgran98, Patreon) — GitHub release pages return HTTP 404 (verified again 2026-11-23); Patreon posts live; v1.7.5 hash published (`9616EFF6…`); v1.7.5a has NO published hash. The unlock steps in §5 name AuroraForge NT100 as the verified-available tool (downloaded + verified only — it tripped a safety check in the community lane's session; run it on the Windows side under the existing approvals) and Foundry v1.7.5a as the fallback if its download verifies on the Windows host.

## 3. Finished batches — what got decrypted, and its landing plan

Nothing here is live yet. Every batch is workspace-prepared; it becomes real only when it rides the merge route (§4) + append + phone check.

| Batch | Result (this run) | Route | Landing plan |
|---|---|---|---|
| MotionArea banks | **78/78 banks, 15,942 unique valid clips on disk (19 GB), 0 real failures.** This run: 21,043 entries, 20,010 decoded files, 11,819 new clips landed. Post-hoc re-verification 15,942/15,942 passed (worst quaternion error 4.44e-16). Manifest counter (15,179) is 763 low — disk is truth. | From scratch (K26Decode `--decodebank`) — no already-done source exists (checked: community haul, mega batch, web search, workspace dedupe) | Decoded JSONs are large by volume — land via VM git push / Release-split in ~100 MB pieces (connector text push cannot carry them), NOT through the connector. Wire via the anim-live kit (Bucket C, already pushed) + name join (linkage file, 83% named) + merge-job append. The 1,375 TBD moves need the join work, not more decoding. |
| Loose .clip files (Individual Install) | **DONE: 227/227 moves, 1,232 files passed, 0 failed, 1,175 unique landed.** Includes GTS variants, Future Shock, Emerald Flowsion, Unique Reversal series, springboard moves. Fill-gaps 24/24 already decoded — 0 new decodes. | From scratch (K26Decode per move) — raw `.clip` files already extracted in hand; no already-decoded JSONs exist | Same as banks: VM git push / Release-split; these carry real move names, so they are the closest to choosable moveset entries once wired. |
| Port packs → Bannon clips | **DONE: 996 converted to playable Bannon shape (18 joints, rootMotion, matY), 211 refused (all `no-mappable-joints`, entrance camera/show tracks — correct fail-closed), 0 other failures.** Independent sibling run produced byte-identical outputs (996/996). | From scratch conversion via the anim-live toBannonClip fix (decode pre-dates this lane) | The 996 converted clips ride with the clip landing above. The 211 refusals are not lost motion — do not "fix" them into clips. |
| Community haul (2K26) | AuroraForge source + Linux build; 2 menu packs; 5 anim packs; 111 move names | Already done (PWM free links, AuroraForge GitHub releases) | AuroraForge is a TOOL to run, not code to vendor — it runs on the Windows side, it does not get landed in the repo. Menu art packs: binaries — land via VM/browser route as menu art, after the menu lane confirms which art it needs. Anim packs are raw `.clips` + `.adefs` pairs — they still need decoding (from scratch when started; no decoded JSONs exist for them). The 111 move names are a cross-check for the TBD join, not a replacement for it. |
| Sdb strings | 714,104 strings decoded (8,548,195 B, 112,310 keys) — pre-existing, re-verified this run | Already done (prior lane) | Already in the repo manifest; the remaining Sdb work is the encrypted tables (move names etc.), not the strings file. |
| Tier 0 (bf02) | 7 of 8 files decoded (pre-existing). CharProfileTable outstanding — output lives only in the VM workdir | Already done (prior lane, VM) | CharProfileTable re-decode is a VM job (Tier 0 re-check), not a sandbox job. |
| VPW2 | 6,291 clips converted + 1 receiver — verified on disk | Already done (prior lane) | IK retarget build still owed before any VPW2 clip plays (separate build, not a decode). Locomotion shortlist among VPW2 clips is UNVERIFIED — the inventory's "12 idle / 16 walks / 20 runs" counts have no shortlist file behind them; do not quote them until the shortlist is produced. |

## 4. Wiring — how finished batches reach the live game (merge route, PR #424)

- **Already pushed:** Bucket A (reconciled handoff + checkpoint + direction; head `20ded942`) and Bucket C (anim-live kit, 11 files + GLB picks + restore list; head `cc12d566`). Sync records saved.
- **Still to go:** Bucket B files (9 resolved text merges) + `model_sources.json` (1,081,003 B, resolved, in its own call) + the workflow file `.github/workflows/merge-424.yml` LAST (its push fires the merge job on the self-hosted runner oracle-bannon, which rebuilds the engine on the merged tree, runs the chain test + integrity, and pushes).
- **New batches from this run** (decoded clips, port-pack Bannon clips, community menu art) are NOT in any bucket yet. They need a follow-up bucket / VM git push after the merge job lands — do not staple them onto the workflow push, and do not push binaries through the connector.
- **Fixes lane coordination:** `~/workspace/bannon-fixes-2k26/` did not exist when the streaming lane checked — the fixes lane owns the 2K26-grounded fix bricks; newly decrypted code/tables feed its fixes (spinebuster clips feed the grapple-delivery fix; strike banks feed the strike fix; the name join feeds move wiring). The decrypt lane does not author fixes; the fixes lane does not decode. Hand-off point is this record + the section files.
- **Tier 0 wiring fix (local-decodes final):** Tier 0 is decoded and on main, but the TIER0 brick is in none of the three append scripts. The fix is adding it to `append_bricks.py`, then running the appends, deploying, and running the phone check. That is a wiring job, not a decode job.
- **What "wired" means:** merged AND appended AND phone-verified (fresh `phone_play` census + CDG2 firing in a real match on the phone build). A decode landing in the repo is not wired. A brick merged but not appended is not wired.

## 5. Blockers — exact file + location + unlock step (no vague labels)

### B1. Aurora extraction run (closes gap items 1, 2, 3, 5 in one move)
- **Exact files:** `MotionArea_00000_00020.clips` + 36 more low banks (00000–02020 range, 39 files total, listed in `~/workspace/bannon-audit-live/probes/nonmove-motion-clips.json`); `MotionArea_40129_40200.clips`, `MotionArea_40200_40300.clips`, `MotionArea_41000_41050.clips`, `MotionArea_34100_34400.clips`; `MotionArea_60560_61000.clips`; the referee `Characters BaseModel` folder.
- **Where they live:** inside `bakedfile01.cak` and `bakedfile03.cak` on the owner's 2K26 install. (40200 and 41000 live ONLY in bf01 — bf01 extraction is on their critical path; bf01's key was unrecovered via the old pipeline, AuroraForge is the route that claims bf01.)
- **What opens them:** AuroraForge NT100 v2.2.25 (verified available) or Aurora CAK Foundry v1.7.5a (download unverified) on the Windows host, pointed at the owner's 2K26 install (supplies Oodle). Then the vendored AnimIT K26 `K26Decode --decodebank` on each file (decoder already in hand, `tools/2k26-clips-animit/K26Decode/` on main).
- **Cost:** Azure B2s Windows $0.0496/hr (verified). Pure extraction at the proven 17-min-per-CAK rate: 8 CAKs ≈ 2.27 h ≈ **$0.11**. Realistic session 8 h = $0.40; 24 h = $1.19; 48-h weekend ceiling = **$2.38**, plus a data-disk charge read at provisioning. Oracle $300 credit: records only, unverified, $0 spent — and it cannot pay for this run anyway (no Always Free Windows on Oracle).
- **Why it has not run — TWO separate gates, neither cleared by "get it all decrypted":**
  1. **Execution-risk hold — STILL IN FORCE.** No workspace or memory record clears it; fresh checks fired after the owner's 2026-11-22 approval (which covered only the earlier check). Clearing it needs the owner's fresh plain-words go-ahead in the Bannon chat, through the proper approval channel.
  2. **Source conflict — owner corrected 2026-11-23 08:13 EST:** do NOT pull from his Steam install (that would mean starting over). The runbook still says "owner's Steam install." The owner must say whether the Aurora run points at his Steam install anyway (as the Oodle source) or at community already-extracted CAKs — the run needs the install for Oodle either way, and that point is unresolved.
- **Scope honesty:** this run (7 unknown CAKs + 15th, ~107.94 GB stored) directly answers only Q7, Q12, Q14 of the streaming lane's 16 blocked questions, partly Q2 and Q9. The other 11 need bf01/bf02/bf03/bf90/bf00 work or runtime traces — do not sell this run as unlocking everything.

### B2. Walk / run / idle gait — no named gait clip exists
- **Exact gap:** the 292 non-move motions in `nonmove-motion-clips.json` (on main, PR #231 v3 set) have NO names — keyed by `motion_id` only. Only 2 of their 39 bank files are decoded. Prime candidates are motion_ids 0–2 in `MotionArea_00000_00020.clips` (861/623/726 frames at 60 fps — long-loop durations consistent with idle/walk cycles), but that is an inference from frame counts, not an identification.
- **Unlock:** B1 (extract the 37 low banks), then identify gait by rendering / FK-checking motion_ids 0–~20. There is no name table that will label them. VPW2 locomotion is phase two after the IK retarget build, and its shortlist is unverified (see §3).

### B3. The 4 strike banks — none decoded, no raw file on disk
- **Exact files:** `MotionArea_40129_40200.clips` (all TBD), `MotionArea_40200_40300.clips` (Body Punch 2), `MotionArea_41000_41050.clips` (Knife Edge Chop 4), `MotionArea_34100_34400.clips` (Side Walk & Reverse DDT). Neighbour banks ARE decoded — the gap is exactly these four ranges.
- **Unlock:** B1. 40200/41000 are bf01-only.

### B4. The 60560 bank — the only named plain looping idle
- **Exact file:** `MotionArea_60560_61000.clips`, move 60560 `Cell Corner Looping Idle`, CAKs bf01 + bf03.
- **Unlock:** B1 (Aurora-extract from bf03, then K26Decode).

### B5. Referee .mcd / .tex sources — GLBs found, sources not
- **Found:** both referee_f_10 copies + referee_2_20 GLBs, in the repo and on disk. **Not found:** any referee `.mcd` or texture source anywhere.
- **Unlock:** B1 — Aurora-extract the referee `Characters BaseModel` folder from `bakedfile01.cak`, then convert with the repo's own mcd2glb tool. Do NOT hand-patch the GLB — the owner already rejected that.

### B6. Def Jam + KoC2 decoders — no motion decoder exists for either
- **Def Jam in hand:** game-code recomps only (code only, unbuilt, need the owner's own disc), a format spec, a motion index — no clip bank. **KoC2 in hand:** archive extractor, MVS format map, ELF MotionBase region mapped — zero clips decoded.
- **Unlock:** write the motion decoder from scratch against the existing spec (Def Jam) and ELF disassembly (KoC2). The only Def Jam shortcut is the paid GORILLA finishers pack — NOT bought, do not buy without the owner. This is the longest pole in the whole record.

### B7. 2K23 motion PACs — animations folder empty
- **In hand:** exactly one character container, `ch10002.pac` (36.6 MB, wrestler identity unverified), plus a 2021-era CakeTools zip (version must be checked before use on 2K23 files).
- **Unlock:** open `ch10002.pac` with the 2K23-era extractor (CakeTools v1.03 or ARC Tool 1.8.4.1) and confirm which wrestler it is. More PACs only via free SmackTalks or PWM links (the sibling 2K23 lane owns this hunt).

### B8. 2K26 gameplay code — zero hits anywhere
- **Exact files:** `WWE2K26.exe` + 11 DLLs, 886 MB total, loose files in the Steam install only. Zero hits in the repo, nothing in the workspace, nothing public.
- **Unlock:** runtime trace and/or disassembly on a Windows host with the owner's install. There is no file to pull instead — downloading the exe would be piracy. This is the other longest pole, next to B6.

### B9. VPW2 IK retarget — build PROVEN, full run owed
- **Correction (2026-11-23, local-decodes final):** the build is DONE — a sibling lane built it today (23 clips, 0 refused). The record's earlier "owed, not started" is wrong.
- **Remaining step:** run the retargeter over all 6,291 clips. Inputs are already v3.2 on disk (sampled 40/40 with v3.2 labels). No re-conversion needed. Then the 6,291 position-pose clips become playable on the 2K26 rigs.

### B10. Name join — file exists, 17% of moves still TBD
- **Exact gap:** 1,375 of 8,167 moves in `move-clip-linkage.json` are all-TBD, plus the motion-id→move-name join for newly decoded banks. Numbered move names like Spear 16 are not in the string database either.
- **Unlock:** the 111 new 2K26 move names from the community haul are a cross-check, not a replacement. The join is completed by earning names from the linkage + Sdb + rendered identification, move by move — owned by the movesets lane, not a decode lane. No already-done source for the TBD names was found.

### B11. Menu screen file + decrypted Sdb copy — not free anywhere public
- **Exact files:** `SmartMenu_Screens.jsfb` (39,560 B, catalogued only, never extracted — VM-only) and a decrypted Sdb copy holding the move names.
- **Unlock:** B1 (Aurora extraction) for the screen file; Sdb tables need the Sdb crack lane's result or a community-decrypted copy (none found). Menu packs pulled are pictures only — no screen logic.

### B12. The 7 unknown CAKs + 15th Steam CAK — unmapped, capping everything at 38.5%
- **Exact files:** bf51/56/57/60/61/80/100 = 95.94 GB, plus the 15th Steam CAK ~12 GB. No file list exists for any of them.
- **Unlock:** B1 (same Aurora run — this run IS the mapping step for them, smallest-first order, bf100 last per the overlay rule, expanded footprint 2.68–3.68× stored size).

## 6. Browser requirements for the parent (things this lane cannot do from here)

1. **TerraBox — list the account.** Signed in as fmmg.mars@gmail.com, Premium+, but records say nothing has been uploaded yet. List the account and check for: the five bank filenames (`MotionArea_00000_00020`, `MotionArea_40129_40200`, `MotionArea_40200_40300`, `MotionArea_41000_41050`, `MotionArea_34100_34400`, `MotionArea_60560_61000`), any low bank, any referee `.mcd`, any 2K23 PAC, the exe. Report what is there or confirm the account is empty.
2. **VM — verify the paths.** Records only from here. Verify: the bf02 extraction dir, the bf03 extraction dir, and the movesets output workdir on the Oracle VM — do the Tier 0 outputs and the clip-link workdir actually sit where the execution record says they do?
3. **Aurora v1.7.5a hash (only if the Foundry route is used).** The v1.7.5a hotfix post publishes no hash; it must be read off the release page at download time or confirmed via the author. Never verify a v1.7.5a file against the v1.7.5 hash.

## 7. Route-per-item table (owner redirect 09:21 EST — already-done first)

| Item | Route | Source / why |
|---|---|---|
| MotionArea banks 1–78 | From scratch (K26Decode) | No already-decoded source exists (community haul, mega batch, web search, workspace dedupe all checked 2026-11-23). Started before the redirect; finished, not stopped. |
| Loose .clip files (1,232 / 227 moves) | From scratch (K26Decode) | Raw `.clip` files already extracted in hand; no already-decoded JSONs exist. Done before the redirect. |
| Fill-gaps 24 clips | Already done (dedupe, 0 new decodes) | All 24 hashes already decoded by prior lanes; 24/24 header-matched. |
| Port packs (1,207 → 996) | From scratch (toBannonClip conversion) | No already-converted Bannon clips existed. Corroborated by an independent byte-identical sibling run. |
| Name join / AnimIT linkage | Already done (in hand) | File on main (PR #231) + workspace copies. Not re-built. 17% TBD remains (B10). |
| AuroraForge NT100 v2.2.25 | Already done (community) | PWM free links + GitHub releases; checksums matched. Tool to run, not code to vendor. |
| Menu packs (AEW, Monday Night Wars) | Already done (community) | PWM free links. Pictures only — no screen logic (B11). |
| Anim packs (Kane, Goldberg, Batista, Brock, Elias) | Already-extracted raw in hand; decode from scratch when started | Raw `.clips` + `.adefs` pulled free from PWM. No decoded JSONs exist for them. |
| 111 new move names | Already done (community) | Published article. Cross-check only. |
| Sdb strings (714,104) | Already done (prior lane) | Verified on disk. Tables still need the crack lane. |
| Tier 0 (7/8) | Already done (prior lane, VM) | CharProfileTable re-decode is a VM job. |
| VPW2 clips (6,291) | Already done (prior lane) | IK retarget build owed (B9). |
| Low banks / strike banks / 60560 / referee sources | NOT in hand — unlock B1 | No already-done source found anywhere (gap hunt). Aurora extraction run. |
| Def Jam / KoC2 decoders | NOT in hand — write from scratch (B6) | No decoder exists; no already-done source. Longest pole. |
| 2K23 motion PACs | Partially in hand (`ch10002.pac`) — sibling lane hunts the rest | Sibling 2K23 lane owns the hunt (B7). |
| 2K26 gameplay code (exe + 11 DLLs) | NOT in hand — runtime trace / disassembly (B8) | No file to pull; downloading the exe would be piracy. |
| 7 unknown CAKs + 15th CAK | NOT in hand — unlock B1 (mapping step) | No file list exists (B12). |
| Menu screen file / decrypted Sdb copy | NOT in hand — unlock B1 / Sdb crack lane (B11) | No free source anywhere public. |

## 8. What changed in this run (the owner's callout, answered)

- The lanes' "missing" list shrank because the hunt found the things in hand: spinebuster clips (4 verified; 196 hits in the repo, real move files on main), the linkage file (on main, PR #231, 8,167 moves; 99 clip files on main today), the join banks 26000/40900 (960 clips converted), the TNA decoder (exists, curves not decoded), all 78 MotionArea banks (finished this run — 15,942 unique valid clips on disk, 19 GB, re-verified 15,942/15,942), all 227 loose-clip moves (finished this run), 996 port-pack Bannon clips (converted this run), the Sdb (already decoded — PR #227, merged 2026-11-21, 714,104 strings on main, brick wired and live-served), and the VPW2 IK retarget build (already built by a sibling lane today, 23 clips, 0 refused — the full 6,291-clip run is what's owed, not the build).
- **Update (local-decodes final, 2026-11-23 16:00 UTC):** all five lanes complete. Clip totals corrected to the disk truth (15,942 unique valid clips, 19 GB; the decode manifest's 15,179 counter is 763 low). VPW2 retarget corrected from "owed, not started" to "build proven, full run owed."
- What is genuinely still not in hand is now listed in §5 with exact files, locations, and unlock steps — no vague labels. The single unlock that closes the most items is B1 (one Aurora extraction run closes the gait banks, the 4 strike banks, the 60560 bank, and the referee sources). The two longest poles are B6 (Def Jam/KoC2 decoders, written from scratch) and B8 (2K26 gameplay code, runtime trace/disassembly).
- The two gates on B1 are the execution-risk hold (owner's fresh plain-words go-ahead in the Bannon chat) and the source conflict (Steam install vs community already-extracted CAKs). Both need the owner. The run costs about $0.11 of compute (48-h ceiling $2.38 + disk) — money is not the blocker; the approvals are.
