# STREAM 3 — Mars's Own Mick Foley Models

**Date:** 2026-11-20 ~22:26–23:25 EST (search run 2026-11-21 03:26–04:23 UTC)
**Workdir:** `~/workspace/bannon-canon-resweep/stream3/`
**Trigger:** Mars (2026-11-20 ~22:22): *"I think I had made some models for his guy at one point but I don't know if I ever uploaded them."* — "his guy" = Mick Foley (Cactus Jack / Mankind / Dude Love).

## VERDICT: NOT FOUND

Mars's own Mick Foley models were **not found in any place searched**. This is not a claim they don't exist — only that they weren't found in the places below. **The biggest unsearched place is Google Drive** (connector not connected — see §1), which is the most likely place he'd have put them.

Nothing was pulled into the workdir because nothing qualifying was found. The only Foley-named material found anywhere is already-known No Mercy ROM extraction data (textures, not models) and false positives — detailed in §2.

---

## 1. Google Drive — ❌ COULD NOT SEARCH (connector not connected)

- `hatch_gws_cli drive status` returned `not_connected` for the Google Drive connector.
- Drive could not be searched at all — no file listing, no search for foley / cactus / mankind / "dude love" / mick, no folder browsing.
- This is the **#1 remaining place to check**: if Mars made Foley models and uploaded them anywhere, his Drive (fmmg.mars@gmail.com) is the most likely spot, as .zip / .rar / .glb / .fbx / .obj / .blend files.
- His second account marquiswhitacre@gmail.com also could not be checked — the connector supports only one connected Google account.
- **Requirement:** Mars taps the Google Drive connect link (`https://agent.meta.ai/connectors/connect/google_drive`), OR a browser task searches Drive signed in as fmmg.mars@gmail.com (and marquiswhitacre@gmail.com). See "Browser / connection requirements" at the end.

## 2. His GitHub repos (mhvnsnt) — ✅ FULLY SEARCHED, no own-models

- Listed **all 185 repos** owned by mhvnsnt via the GitHub API (paginated, PAT from `~/workspace/mpersona-scaffold/.env` — never printed).
- Searched the **full file tree of each repo's default branch** via the `git/trees?recursive=1` API for `foley|cactus|mankind|dude love` (case-insensitive). GitHub code search was NOT used (known unreliable in his repos).
- Repos explicitly named in the brief were all covered: Bannon (10,398 entries, no hits beyond the false positive below), western-heart, MPersona (400 entries, no hits), money-machine-hq (1,244 entries, no hits), steam-games-list (2 entries), UnrealEngine/Lyra forks, drive-storage (189 entries, no hits — the "Drive assets mirror" repo holds no Foley files), WWE-2k-repo (9 entries — only the raw-push staging so far), wwe-wrestler-models (5,646 entries, no Foley-named hits; top level is `docs/`, `no-mercy/`, `tools/`, `wmxix/` — numbered No Mercy/WMXIX extracts, not named models), wrestling-game (10,979 entries, no hits).

### Hits found (all NOT his own models)

| Repo | What | Verdict |
|---|---|---|
| `western-heart` | 154 files under `teardown/wwf-no-mercy/textures/` (faces, portraits, icons, titantron frames, upper-body/boot textures for Cactus/Mankind/Foley) + 3 under `customization/parts/no-mercy/faces/` (`Face_Foley_1E83.png`, `Face_Male_04_Mankind_1D7A.png`, `Face_Male_05_CactusFoley_1D7C.png`) | **Already-known No Mercy ROM extraction textures** — the same program material already in hand locally. Tiny PNGs (150 B–6 KB). Not models, not his own made work. |
| `Lyra` | ~45 `*Foley*.uasset` files under `Content/Audio/` (e.g. `SFX_Footstep_BaseLayer_01.uasset`, `Lyra_FoleyStep_01.uasset`, `ATT_Foley.uasset`) | False positive — Unreal "foley" = footstep/sound-effect audio, not Mick Foley. Stock Lyra content. |
| `SMOKE-MIRROR-S-` | Same Lyra audio Foley files (LFS pointers, ~130 B each) | False positive, same as above. |
| `Bannon` | `src/engine/GimmickCompositor.cpp` / `.h` | False positive — "mick" inside "Gimmick". |
| `animation-research-library` | `films/steamboat-willie-mickey.mp4` | False positive — "mickey". |

- **Zero model files** (`.glb` / `.gltf` / `.fbx` / `.obj` / `.blend` / `.usd` / `.dae`) and **zero archives** (`.zip` / `.rar` / `.7z`) matched any Foley term in any repo.

### Truncation gaps — closed except two caveats

The tree API truncates very large repos. Three repos truncated on the first pass; two were closed by per-directory subtree sweeps (every subdir fetched without truncation):

- `western-heart` — closed: all 19 top-level dirs swept (88,273 entries), then all `teardown/` subdirs swept individually (61,900+ entries, incl. `wwf-no-mercy` 24,369 entries). All 154 hits are No Mercy textures; no model files.
- `game-reverse-engineering` — closed: all top-level dirs swept (75,815 entries), then all `teardown/` subdirs swept individually (61,900 entries, incl. `yakuza-0` 25,937). **Zero hits.**
- `UnrealEngine` (fork, `release` branch) — **UNCLOSED, low risk**: 47,766 entries returned, truncated. It is a fork of Epic's upstream engine source; Mars's Foley models essentially cannot be in engine source. Not deep-dived.
- `cape-jones` — **UNCLOSED, low risk**: 53,455 entries returned on re-fetch, truncated, zero hits in the visible portion. It is the "Cape Jones show repo (Space Ghost → CAPE JONES)", unrelated to wrestling.

### Evidence files (in this workdir)

- `repos.jsonl` — all 185 repos (name, branch, size, description)
- `tree_notes.txt` / `tree_hits.txt` — per-repo entry counts + all raw hits
- `wh_deep_notes.txt` / `wh_deep_hits.txt` — western-heart per-dir sweep
- `wh_teardown_notes.txt` / `wh_teardown_hits.txt` — western-heart/teardown per-subdir sweep (154 hits)
- `gre_deep_notes.txt` / `gre_teardown_notes.txt` — game-reverse-engineering sweeps (0 hits)
- `search_github_trees.sh`, `resume_github_trees.sh`, `wh_deep.sh`, `wh_teardown.sh`, `gre_deep.sh`, `gre_teardown.sh` — the scripts used

## 3. Steam Workshop — ✅ CHECKED, vil3m has ZERO uploads

- Mars's Steam profile is `M` (vil3m, Steam ID 76561198405039484). His Workshop page (https://steamcommunity.com/profiles/76561198405039484/myworkshopfiles/) says verbatim: **"No matching files were found for M."**
- The Mick Foley item that web search surfaced (Fire Pro Wrestling World, https://steamcommunity.com/sharedfiles/filedetails/?id=1128840696, 17 KB, 4 attires: Mick Foley / Dude Love / Cactus Jack / Mankind) is by **Avinashhh**, posted Sep 5, 2017 — not Mars, and a Fire Pro edit (moveset/logic), not a 3D model.
- The "WRESSSLERS" collection containing it (id 1433326505) does not mention vil3m anywhere.

## 4. Pro Wrestling Mods — ✅ CHECKED, "M" has ZERO uploads

- Mars's PWM member page (https://prowrestlingmods.io/members/76561198405039484): **"M — joined 5 years ago — Uploads 0, Downloads 0, Views 0 — No uploads yet. This member has not shared any mods."**
- Foley mods found on PWM are by other people (and are Hunt A's territory, not his own models):
  - Cactus Jack '00 (https://prowrestlingmods.io/file/3191d322c1daa0ecc9b2f6b014866af3) — by **MopeLovesAsians**
  - Dude Love 4 Pack (https://www.prowrestlingmods.io/file/f0d5ac5e80bf7be7bcca7725c91fd62e) — by **Tricky McGee** (2021, per his SmackTalks mod mall)
- Web search `site:prowrestlingmods.io vil3m OR mhvnsnt foley cactus mankind`: no results.

## 5. GameBanana — ✅ SEARCHED, no uploads found

- Web searches for `vil3m` / `mhvnsnt` on gamebanana.com returned no uploads by either name. (The vil3m hits that exist are Brawl Stars / Clash Royale / FUTBIN player profiles, not mod uploads.)

## 6. itch.io — ✅ CHECKED, no Foley models

- https://mhvnsnt.itch.io/ lists exactly 5 projects, all his: Bush font pack ($7), Block Burner font pack ($7), Trippy Drippy Wizard font pack ($7), Trippy Drippy Wizard font ($19), Concrete Dragon ($4.99). No Foley models, no model packs.

## 7. Ko-fi — ✅ CHECKED, no Foley models

- https://ko-fi.com/concretedragon is a tip jar for Concrete Dragon (goal: "$200 — Next character pack", 0%) with a Commissions section showing no items. No shop items, no Foley models.

## 8. Anywhere else — ✅ SEARCHED

- **Nexus Mods:** "Faces of Foley - Cactus Jack and Mankind" (AEW: Fight Forever, https://www.nexusmods.com/aewfightforever/mods/121) is by **THEEKnite**, July 2023 — not Mars.
- **SmackTalks:** web search for vil3m / mhvnsnt on smacktalks.org returned no hits.
- **General web:** searches for `vil3m` + Foley/Cactus/Mankind and `mhvnsnt` + Foley/Cactus/Mankind returned no own-model uploads (only the Avinashhh Fire Pro item, toys/figures, wikis, and news).

## What this means

- Every public upload surface tied to Mars's usernames (vil3m / mhvnsnt / "M") was checked and holds **no Foley models by him**: 0 Steam Workshop uploads, 0 PWM uploads, nothing on GameBanana / itch.io / ko-fi / Nexus / SmackTalks, nothing in any of his 185 GitHub repos.
- The only Foley material in his repos is the No Mercy ROM extraction program's textures (western-heart), which the brief already counts as in-hand legacy parts — not models he made.
- If the models exist, the most likely remaining places are **(a) Google Drive (unsearched — connector not connected)**, (b) a local-only copy on a machine/drive not in this workspace, or (c) an upload under a username not tied to vil3m/mhvnsnt/"M". Mars's own words ("I don't know if I ever uploaded them") fit (b) — they may never have left his machine.

## Browser / connection requirements (for the coordinator)

1. **Google Drive search (HIGH PRIORITY):** The Drive connector is `not_connected`. Either Mars connects it (connect link: https://agent.meta.ai/connectors/connect/google_drive — user step, cannot be done by an agent), or a browser task signs in to Drive as fmmg.mars@gmail.com and searches `foley`, `cactus`, `mankind`, `dude love`, `mick`, plus browses mod/model folders for .zip/.rar/.glb/.fbx/.obj/.blend files. Also check the second account marquiswhitacre@gmail.com if reachable (connector supports one account only).
2. **GameBanana member check (LOW):** search found nothing, but a browser task could check GameBanana's member search directly for vil3m / mhvnsnt to be thorough.
3. No other browser work is needed — PWM, Steam Workshop, itch.io, ko-fi, and Nexus were all verified via public pages without sign-in.
