# AKI/N64 + Japanese Games — Bannon Coverage Audit

**Date:** 2026-11-20 ~22:30 EST · **Auditor:** subagent (read-only; no writes, no downloads)
**Sizes:** `du --apparent-size` throughout (logical bytes — the quota counts logical).

## How "wired" was judged

- **Files in hand** = counted on disk (local workspace or Oracle VM via one read-only SSH).
- **In the repo** = verified live via the GitHub API (PR state/merged flag, branch contents). "Open" means landed on a branch but NOT on main.
- **Wired in the game** = present in a BANNON_v150.html that is actually served, with the asset files present next to it. Two builds matter and they differ:
  - **Bannon `main`** — `BANNON_v150.html` 4,158,043 B. Contains **zero** No Mercy model references and no VPW2/KoC2 content (only text mentions: "the AKI games Bannon studies"). `assets/models` on main has none of the 4 No Mercy GLBs. Main's last push per repo metadata: 2026-10-27 — all November work is on branches.
  - **Live deployed game** — `/var/www/bannon/BANNON_v150.html`, 4,365,603 B, mtime Nov 20 05:09 (web-upgrade lineage, not main). This is what Mars plays. It **does** contain the 4 No Mercy models (9 refs) and 66 `AKI_` refs, and the 4 rigged GLBs are present in deployed `assets/models/`.
  - The next deploy branch `muse/deploy-2026-11-20` does **not** exist on the remote yet (API 404 as of this audit) — HTML merge finished ~19:20, tree build holding for moving heads. So "wired" below = wired in the **live deployed build + working branch**, NOT in main. Nothing below is on main except the western-heart No Mercy extraction.
- **Arcade-playable ≠ Bannon-wired.** A game playable in the EmulatorJS arcade (or via a PCSX2 ISO download) counts as "in hand + in repo" where applicable, but its moves/models/data are NOT in Bannon's engine unless the engine actually references them. Each row says which is which.

---

## WWF No Mercy (N64, 2000)

| | |
|---|---|
| **Files in hand** | **~1.2 GB local.** `~/workspace/no-mercy-reextract/` 1.1G: `full-rom/` 535M / 14,392 files (extracted: arenas 1.8M, caw 271K, misc 515K, models 6.2M, moves 4.2M, sound 31M, textures 6.0M, ui 1.1M; 3,586 AkiModels parseable per canon sweep); `out/animations/` 25M / 5,788 files (animation bank); `mapping/MOVE-ANIM-MAP.md` (58-row move→AnimID map); `push/` 190M / 19,224 files; `work/` 90M; `repos/` 72M; `retarget-research/` 181M. `~/workspace/no-mercy-rom/` 57M: ROM `WWF No Mercy (USA) (Rev-A).z64` 33,554,432 B + zip 25,911,506 B. `~/workspace/bannon-tier0-moves/aki-n64-five/` (209M, shared with 5 other AKI games): `nomercy-anims.json`, `nomercy-decoded.json`, `nomercy-movesets-params.json`. Canon sweep: **11 book-character targets as LOW-tier AKI parts in the ROM** (Rock, Jericho, Hardys ×2, Cactus+Mankind, Chyna, Benoit, X-Pac, Billy Gunn, Road Dogg, Viscera) — parts extracted, assembly + face mapping NOT done (face→wrestler mapping needs WrestlerDefs parsing at 0x465B8). |
| **In the repo** | **western-heart, MERGED:** PR #1759 full-ROM extraction (12,409 files, +645,289/−332,906, branch `no-mercy-full-rom`) — verified on main under `teardown/wwf-no-mercy/` (animations, models, moves, arenas, caw, sound, textures, ui, file-table.csv). PR #1755 animation bank re-extract (5,781 files, merged). PR #1757 move→AnimID map for the 4 Numbered characters' signatures (1 file, merged). **Bannon, all OPEN (not merged):** PR #137 M3 No Mercy moves — 499 converted clips + 1,626-move universe (510 files, `muse/m3-nomercy-moves`); PR #127 M2 wire 2K moves to verified No Mercy anims + damage (2 files); PR #156 easy-move retarget, 20 clips (35 files); PR #152 Gore retarget fix (51 files); PR #139 K1 AKI move study, No Mercy + VPW2 (216 files). PR #87 "Add 10 WWF No Mercy wrestler models (13 GLBs)" is **closed UNMERGED** (branch `feat/no-mercy-wrestlers`). The 4 wired models live on the `muse/menu-layouts` / web-upgrade branch lineage, not main. |
| **Wired 100% in game** | **Partial — the only game in this audit with anything actually wired.** Live deployed game (`/var/www/bannon/`, Nov 20 05:09): **4 No Mercy models as default attires** — Kurt Angle (`PERK_SPANGLED_rigged.glb`), Steve Austin (`STONE_CORE_rigged.glb`), Rob Van Dam (`O_GODD_DAMME_rigged.glb`), Rhino (`WILDEBEEST_rigged.glb`), all present as rigged GLBs in deployed `assets/models/` + raw drop-ins in `assets/models/dropins/`; roster `model_sources` entries verified in the working BANNON_v150.html. **12 AKI clips playable via `move_clip_map.json`**: Angle Slam, Ankle Lock, Frog Splash, German Suplex Pin, Lou Thesz Press, Piledriver, Rolling Germans, Senton Splash, Spear, Spinebuster, Spinning Heel Kick, Stunner (46 `AKI_*` clip JSONs exist in `assets/moves/clips/` of 1,414 total; 12 are map-referenced). The 4 Numbered signature moves are mapped to clips (PR #1757) but the map itself is a doc in western-heart, not engine wiring. Arcade: No Mercy itself is **playable** in the arcade (card `no-mercy`, n64 core) — arcade-playable, separate from the Bannon wiring above. |
| **% wired** | **~5%.** Method: models 4/42 roster ≈ 10% × moves 12/4,409 move clips ≈ 0.3% × arenas/sound/UI 0% — blended, dominated by the near-zero move coverage; the 4 models + 12 clips are real but a small slice of the ROM. |
| **What's missing** | 38 of 42 roster models (incl. the 11 canon-sweep targets — assembly + face mapping undone); 4,397 of 4,409 move clips unconverted (PR #137's 499 would help, still open); arenas, sound, UI, CAW parts not in the engine; everything sits on unmerged branches — **nothing No Mercy is on Bannon main**. |

## Virtual Pro Wrestling 2 (VPW2, N64, 2000)

| | |
|---|---|
| **Files in hand** | **~460 MB local.** `~/workspace/vpw2-english-complete/` 147M / 106 files: clean ROM 32M, English-complete ROM 32M (`vpw2-english-complete.z64`), beta3 zip, tools, work. `~/workspace/grok-declined-items/lane-jp-sourcing/` 167M (`vpw2-rom/` 57M; `vpw2/` only 4 files — the teardown staging dirs are near-empty locally). `~/workspace/koc2-vpw2-moveside/` 266M total: `sources/aki/` 111M / 1,668 files, `side-by-side.json` 1.3M (the 8,482-instance move join). `~/workspace/vpw2-hidden25-renders/` 122M: 13 VPW2 hidden wrestlers as assembled OBJ+MTL + renders (see also VPW64). `bannon-tier0-moves/aki-n64-five/`: `vpw2-anims.json`, `vpw2-decoded.json`, `vpw2-movesets-params.json`. VM: arcade serves `roms/vpw2-english-complete.zip` (33,554,432 B, sha1 `3b90d3e0…`). |
| **In the repo** | **All OPEN, nothing merged on either repo.** western-heart: PR #1769 VPW2 teardown, full extraction (28,359 files, branch `muse/jp-sourcing` — `teardown/virtual-pro-wrestling-2/` verified structured: animations, models, moveset, roster, sound, text, textures, file-table.csv, FILES-SHA256.txt); PR #1784 VPW2 English completion, help screens + Royal Road Succession + credits, 634 strings (28,387 files, branch `muse/vpw2-english-complete`); PR #1785 sweep receipts (3 files). Bannon: PR #128 M1 VPW2 movesets — 98 wrestlers, 14,118 moves wired to NPY clips (104 files, `muse/m1-vpw2-movesets`); PR #165 all VPW2 + KoC2 moves into the move library — **1,515 distinct moves (560 VPW2 + 955 KoC2) from 8,482 instances, 47 wrestlers** (51 files, `muse/allmoves-vpw2-koc2`). PR #166 (Universal console: VPW2 Complete default + Plus V3 fix + cheats) also open. |
| **Wired 100% in game** | **Barely — ~5 moves, and only via shared AKI clips.** The deployed Bannon has **no** `vpw2-koc2/` dir in `assets/moves/` and **0** KoC2 / 2 VPW2 mentions in deployed BANNON_v150.html (both are comments). Per PR #165's body, 5 VPW2 moves are "playable in Bannon right now" — Ankle Lock, Frog Splash, Piledriver, Spear, Spinebuster — because same-named exact AKI clips were already banked; those are the AKI_ clips counted under No Mercy above, not VPW2-specific assets. All 560 VPW2 moves are clip-linked in PR #165 (source clips verified as NPY in western-heart) but the PR is unmerged and the clips need AKI-to-Bannon conversion to play in-engine. **Terry Funk exists as a LOW model** only as a 481-map entry (`#72 Terry Funk → Victor Fang`, VPW2 `in_repo`, PR #143 open) — source in repo, NOT converted, NOT in the game. **Arcade: VPW2 Complete English IS live and playable** (card `vpw2-english-complete`, status playable, n64 core, listed first among the 4 VPW2 cards; the other 3 — beta3 English, freem, clean JP — are also playable). Arcade-playable, NOT Bannon-wired. |
| **% wired** | **~1%.** Method: 5/560 VPW2 moves playable (via shared AKI clips, not VPW2 assets) + 0/~100 wrestler models in-engine; the 1,515-move library and 98 movesets are all on unmerged branches. |
| **What's missing** | Merge PRs #128 + #165; convert the 560 VPW2 clip links into runtime clips (AKI-to-Bannon conversion); convert Terry Funk + the 13 hidden-25 VPW2 models from OBJ to rigged GLB; merge WH PRs #1769/#1784 so the teardown + English completion are on main. 193 real-but-unnamed VPW2 moves have no library entry yet (PR #165 gaps). |

## Virtual Pro Wrestling 64 (VPW64, N64, 1997)

| | |
|---|---|
| **Files in hand** | **More than expected — the task's "likely little/nothing" is wrong.** `~/workspace/vpw2-hidden25-renders/vpw64/` — 1,515 files: ROM `Virtual Pro Wrestling 64 (Japan).z64` 16,777,216 B (SHA-1 `f9e9fa2e…`); **539 models parsed** (`models/` + manifest); `roster_vpw64.json`; `targets.json`; textures (Ci4/Ci8 decoded PNGs); **12 wrestlers assembled as OBJ+MTL** (Onita, Shinzaki, Tenzan, Tenryu, Brody, Yamazaki, Chono, Hashimoto, Maeda, Hayabusa, Mil Mascaras, Sasuke — the 12 who are in VPW64 but NOT in VPW2); renders in `~/workspace/showcase/hidden-25-models/` (incl. `vpw64-twelve-grid.jpg`); tools `vpw64ft.py`, `parse_vpw64.py`, `extract_textures_vpw64.py`, `assemble_vpw64.py`, `build_wrestler_vpw64.py`. `bannon-tier0-moves/aki-n64-five/`: `vpw64-anims.json`, `vpw64-movesets-params.json`, `vpw64-twinmap.json` (movesets + anims decoded). |
| **In the repo** | **ZERO.** GitHub search for `vpw64` PRs returns 0 in both mhvnsnt/Bannon and mhvnsnt/western-heart. No branch, no PR, nothing on main. |
| **Wired 100% in game** | **0%.** No VPW64 wrestler name, model, or move appears in BANNON_v150.html (grep for akiyama/kawada/onita/hayabusa etc.: 0 hits). Not in the arcade either (no VPW64 card in games.json). |
| **% wired** | **0%.** Method: 0 models + 0 moves in-engine out of 12 assembled wrestlers + full moveset/anims decode in hand. |
| **What's missing** | Everything downstream: no repo landing at all (first PR needed), OBJ→GLB + rigging for the 12, moveset/anims wiring. The raw material is the most complete of any game here relative to its size — it just never left the workdir. |

## King of Colosseum II (KoC2, PS2, 2004)

| | |
|---|---|
| **Files in hand** | **~28 GB local + ~11 GB on VM.** `~/workspace/grok-declined-items/lane-koc2/` 13G: `extract/` 12G / **49,269 files** (full extraction), `iso/` 1.7G (7z + download log; original ISO 4,593,778,688 B, sha256 `7daa1f8c…`). `~/workspace/koc2-english/` 15G (arcade side's workdir — read-only, untouched): `work/` 15G, `pcsx2/` 325M (incl. verified boot screenshots), `data/` 3.2M, `sources/` 6.3M, `tools/` 599K. `koc2-vpw2-moveside/sources/koc2/` 28M / 171 files. **VM:** `/home/ubuntu/koc2-english/` 8.6G — English ISO + Hybrid JP/EN ISO, **4,593,778,688 B each** (English Nov 20 12:11, Hybrid Nov 20 17:50, hybrid SHA-256 `45193305…`); `/data/koc2/` 2.6G (kc2fire000/001/afs/mvs archives + manifests). **Translation (verified in WORKLOG): 4,018/4,021 master strings, 3,019/3,022 move names, 1,733/1,733 WrestlerData fields.** Hybrid boot-verified in PCSX2 in BOTH modes (EN mode: full menus/roster/HUD English; JP mode: faithful to the 2004 original). kactusken's fan patch v0.1 (Oct 17, 2026) predates ours — noted, not re-litigated here. |
| **In the repo** | **western-heart, OPEN:** PR #1770 KoC2 teardown (branch `muse/koc2`) — title says 49,214 files but the PR itself has **354 changed files** (+365,722), i.e. the extraction is NOT fully landed as files; tools + pipeline docs pushed to the branch (commit `9d84de38`). **Bannon, OPEN:** PR #165 includes the 955 KoC2 moves as catalog entries (gap-marked, no clips). Nothing KoC2 is merged on either main. |
| **Wired 100% in game** | **0% in Bannon's engine.** Deployed BANNON_v150.html: **0** KoC2 mentions; no KoC2 models, no KoC2 clips, no KoC2 moveset data in the live game. The blocker is real and documented: KoC2's MVS motion format has no public doc/decoder (16,660 motion files exist; file 01999's move-group table is the known link; pre-made-parts check found no public decoder). **Arcade-side, KoC2 is the furthest along of any game here — but it is NOT Bannon-wired:** the English + hybrid ISOs are live on the VM (served under `http://132.145.194.139/koc2/`), arcade card status is `desktop` (PCSX2 guide, not browser-playable). Playable on PC via PCSX2 ≠ in Bannon's engine. |
| **% wired** | **0%.** Method: 0/955 KoC2 moves playable in-engine (catalog entries only, unmerged PR), 0/~200 wrestler models, 0 clips — the MVS decode gap blocks all motion content. |
| **What's missing** | MVS bitstream RE (the one hard blocker); merge PR #1770 (and reconcile the 354-files vs 49,214-files gap); merge PR #165's KoC2 catalog; model extraction + conversion (no KoC2 model work found anywhere); the other 108 KoC2 wrestlers beyond the 44 in PR #165 + variant movesets. |

## Toukon Retsuden / Fighting Spirit Legends (PS1, 1995)

| | |
|---|---|
| **Files in hand** | **Local: 5.7 MB only** — `~/workspace/toukon-english/` (tools, docs incl. `faq-wbaker.txt`, proof-shots, BROWSER-QUEUE.md, WORKLOG.md; `data/` is empty). **VM: 1,023 MB** — `/home/ubuntu/toukon-english/`: **`tr1-fullen.chd` 372,039,105 B** (full English v6, file SHA-1 `6e2b31dc…`, chdman verify PASSED), hybrid CUE + track BIN + dummy-audio. |
| **In the repo** | **western-heart, OPEN:** PR #1783 Toukon Retsuden English — partial patch tools + docs, lane 1 (35 files, branch `muse/toukon-english`). The full-English v6 CHD itself is NOT in any repo (VM-only, served in place by nginx). Arcade `games.json`: repo branch (`muse/wrestling-arcade`, Bannon repo) still lists toukon as `coming_soon`; the **deployed** games.json on the VM was flipped to `playable` (provisional test flip, VM-only) with `toukon-hybrid` added as `coming_soon`. |
| **Wired 100% in game** | **0% in Bannon's engine.** No Toukon content (moves, models, data) exists in Bannon at all — 1 text mention in the working HTML (a comment), 0 in the deployed game. **Arcade status: provisionally playable, NOT yet verified** — the card is flipped live and the CHD serves correctly (ranged SHA checks pass), but the live browser play test (boot → title → match in PCSX ReARMed) is still pending and needs a browser agent; on FAIL the flip reverts. So even the arcade claim is "flipped, awaiting test", not "verified playable". |
| **% wired** | **0%.** Method: 0 moves/models/data in-engine; arcade side is one untested flip away from playable. |
| **What's missing** | The live browser test (parent/browser lane owns it); commit the games.json flip to the repo branch on PASS; any Bannon-engine work at all (no moveset/model extraction from Toukon exists — nothing to wire yet). |

## Fire Pro Wrestling (World, PC / series)

| | |
|---|---|
| **Files in hand** | **The full game is on the VM; almost nothing local.** **VM:** `/data/alt-sources/firepro/` **4.8G / 7,771 files** — `Fire.Pro.Wrestling.World.v2.15.2` (full game + install tutorial/README). **Local:** only notes — `~/workspace/wrestling-full-pull/other-games/notes/gre-firepro/` (186K): `INDEX-data.csv` (2,886 rows), `INDEX-decompiled.csv` (1,793 rows), `PULL.md` recording a 2026-10-23 DepotDownloader pull (Steam app 564230, depot 564231) + ilspycmd 8.2 decompile of **1,792 C# files** (CPU AI, match logic, edit mode, move craft). **The decompile itself is NOT in the workspace** — only the indexes survive locally; its current location is unknown (not found in the searched workdirs; possibly on the VM or deleted). Steam app ID 564230 verified via Steam's API (per MEMORY). |
| **In the repo** | **Effectively nothing.** western-heart `teardown/firepro/` contains only a 1,922-byte README.md (same on main and on `muse/jp-sourcing`). PRs mentioning Fire Pro (#913 RE battle plan, #878 pull structure, #1052 Steam pull packs) are plans/docs, all closed, no game content. No Bannon PRs. Arcade cards exist (`firepro` status `desktop`, `firepro-gba` `coming_soon`) — placeholders with no ROM. |
| **Wired 100% in game** | **0%.** The only Fire Pro mention in BANNON_v150.html is a benchmark comment ("2K26/FirePro/KoC move depth"). No Fire Pro moves, models, AI, or data in the engine. |
| **% wired** | **0%.** Method: 0 content in-engine; the game binary + (lost?) decompile are raw material only. |
| **What's missing** | Locate or redo the 1,792-file C# decompile; decide what Fire Pro contributes (its AI/logic design is the obvious value — it is a 2D game, so per Mars's rule it contributes data/movesets/logic/params, not sprites); land anything at all in a repo; wire the chosen systems. |

---

## Group summary

| Game | In hand | In repo | Wired in Bannon | % wired |
|---|---|---|---|---|
| No Mercy | ~1.2 GB, full ROM + bank + map | WH merged (#1759/#1755/#1757); Bannon all open | 4 models + 12 clips (live build only) | ~5% |
| VPW2 | ~460 MB, ROMs + teardown + moves | All open (#1769/#1784 WH; #128/#165 Bannon) | 5 moves via shared AKI clips; 0 models | ~1% |
| VPW64 | 1,515 files, 12 assembled wrestlers + movesets | **Nothing — 0 PRs** | 0 | 0% |
| KoC2 | ~28 GB local + ~11 GB VM, ISOs live | Open (#1770 WH, 354 files; #165 Bannon catalog) | 0 (MVS undecodable) | 0% |
| Toukon | 5.7 MB local + 1 GB VM (CHD) | Open (#1783 WH, 35 files) | 0 (arcade flip untested) | 0% |
| Fire Pro | 4.8 GB VM (full game) + indexes local | README only | 0 | 0% |

**Overall % wired: ~1%.** Method: content-weighted across the six games — only No Mercy has anything playable in the engine (4 models, 12 clips), and it is ~5% of its own content; the other five are at or near zero in-engine despite very large in-hand holdings (notably KoC2's 49k-file extraction + live English ISOs and VPW2's 1,515-move library).

**Single biggest gap: the merge gap, not the extraction gap.** The material is overwhelmingly *in hand* (tens of GB, full extractions, verified English versions) and largely *on branches* — but almost nothing is on either repo's `main`, and Bannon's `main` contains zero AKI/JP content at all. The live game gets its No Mercy content from an unmerged branch lineage, and the next deploy branch doesn't exist on the remote yet. Concretely: 10+ open PRs (#128, #137, #165, #127, #152, #156, #1769, #1770, #1783, #1784) hold the VPW2/KoC2/No Mercy content; merging them (Mars's visual check permitting) is worth more than any new extraction. Second gap, technical: KoC2's MVS motion format has no decoder, which alone blocks all 955 KoC2 moves from ever playing in-engine.

## Notes / caveats

- VPW64 was expected to be empty and wasn't — 12 assembled wrestlers + full moveset/anims decode sit in `~/workspace/vpw2-hidden25-renders/vpw64/` with zero repo presence. Easiest new win in the group.
- Fire Pro's 1,792-file decompile is recorded (PULL.md + indexes) but its files were not found locally; treat as "location unknown" until re-verified, not as in-hand.
- PR #1770's title (49,214 files) vs its actual 354 changed files needs reconciling before anyone claims the KoC2 teardown is "landed".
- Toukon's arcade "playable" status is a provisional VM-only flip awaiting a live browser test — do not report it as verified playable yet.
- Live-page checks via `browser.open` were blocked (VM IP blocked by policy); VM-side state was verified instead via one read-only SSH (deployed games.json + deployed BANNON_v150.html + file sizes).
