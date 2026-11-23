# HUNT BATCH A — real wrestlers missing models (12)

**Lane:** bannon-model-count · **Hunted:** 2026-11-21 ~17:45–18:45 EST · **Sources checked:** COUNT.md + stock audit (PR #234 workdir), pwm-free/ (88 entries — NONE of the 12 present), Bannon repo `muse/web-upgrade` tree (via `git ls-tree`), KoC2 renders lane GLBs, VPW2 in-repo dump, No Mercy mesh-pool index, PWM API (live, via the direct-downloads lane's established API route), web search, GitHub (wwe-wrestler-models manifest via MCP).

## Read this first — stock correction

COUNT.md says Billy Gunn is a "stock pull." True as **roster** coverage, but the stock audit's own doc states: **model status for ALL 43 stock charIds is NOT-LOCATED** — not one .mcd is in any catalog we hold. The .mcd pull for Billy Gunn, X-Pac/Syxx, Fenix and D'Lo all depends on the FitGirl Tier 4 CAKs (bf51/bf100 still queued behind disk expansion + DODI; gap audit: "894 stock wrestler models unlocated"). **The mod routes below are the fastest real path; stock is the later upgrade.** Do not present stock as in-hand.

## Scoreboard

| # | Character | Real person | Route | Verdict | Confidence |
|---|---|---|---|---|---|
| 1 | ASS_MAN_BILLY | Billy Gunn | 1 FIND (mod) | Grix 2K19 AEW mod, MediaFire 200; stock .mcd not located | Medium-high |
| 2 | CRUX | Christian | 1 FIND (mod) | JOEMASHUPS 2K22 mod, Drive link VERIFIED ALIVE | HIGH |
| 3 | THE_PHOENIX | Rey Fenix | 1 FIND (mod, off-PWM) | JOEMASHUPS + Dabas 2K25 mods exist, not on PWM — Discord/Linktree follow-up; stock blocked on Tier 4 CAKs | Medium |
| 4 | X_KID | X-Pac | 1 FIND (mod) | 4 live Syxx/X-Pac/Kid mods found (prior lane missed them via "Syxx" search) | HIGH |
| 5 | VINCE_M | Vince McMahon | 1 FIND (mod) | THREE 2K26 mods by Jeb; '98 Drive link VERIFIED ALIVE | HIGH |
| 6 | CAPTAIN_UNITY | D'Lo Brown | 1 FIND (mod) | 2K25 3-attire mod, Drive link VERIFIED ALIVE; No Mercy claim NOT verified at part level | HIGH |
| 7 | CHAINMAIL | Atsushi Onita | 1 FIND (VPW2, unassembled) | VPW2 parts in repo, not assembled; NO 2K mod exists | Medium |
| 8 | COLD_FROST | Hiroshi Hase | 1 FIND (KoC2 GLB in hand) | Rigged GLB exists + textured version; proportion-defect caveat | Medium-high |
| 9 | GRIXF | Jinsei Shinzaki | 1 FIND (mod) | 2K19 "Hakushi" mod (Mega, untested) + VPW2 parts | Medium-high |
| 10 | MACHINE_TIGER | Toshiaki Kawada | 1 FIND (3 sources) | KoC2 GLB + VPW2 assembled OBJ + 2K19 mod (Drive VERIFIED ALIVE) | HIGH |
| 11 | AGENT_CANUCK | Gedo | 1 FIND (KoC2 GLB + mod) | "Undecodable" label now OUTDATED — GLB exists + 2K19 mod (Drive VERIFIED ALIVE) | HIGH |
| 12 | CHIEF_RED_CLOUD | Eiji Nakota | 1 FIND (KoC2, build owed) | In KoC2 roster (verified) but no GLB built yet — run the cracked pipeline | Medium |

**Nothing bought. No model invented. No placeholders needed for 11 of 12** (Nakota is the only one with no file in hand yet, and his source is confirmed present in KoC2).

---

## 1. ASS_MAN_BILLY — Billy Gunn

- **Stock (verified):** 2K26 slot **317 Billy Gunn 99 `BILLY_GUNN_99`** [2025] — roster-confirmed, `.mcd` NOT-LOCATED. Also 2K25 stock as DLC (Attitude Era Superstars Pack: Mark Henry, Billy Gunn, Road Dogg, Victoria, D'Lo Brown — Steam) — but **no 2K25 game files are in hand** anywhere in the workspace.
- **Dead mod (verified, don't re-chase):** "Billy Gunn" by Member 4122, 2K22, 475 dl — Mega folder `0iAjxJbC` contains ZERO files (6 folders only). Confirmed by the direct-downloads lane (MANIFEST.md) and re-verified from its saved Mega JSON (`mega_folder_billy_gunn.json`: every entry `t:1` = folder, no files).
- **Live lead:** **"Billy Gunn - AEW" by Grix, 2K19, 1,319 dl** — MediaFire `Billy_Gunn_-_Bannock.rar`, page returns HTTP 200 (2026-11-21 check; download not tested). PWM file `256466d3db9fdd97d9131d0f5c694e0f`.
- **Other leads:** Grix 2K22 mod ported to 2K24 in the Discovery Discord (noted on the Billy Gunn GFX page, PWM `086aecf4423bc5fbcbc01b4b17fceab4`); Banshee 2K26 Billy Gunn showcased on Instagram 2026-11-02 (no download link found).
- **Next step:** download-test the Grix MediaFire file; if dead, stock .mcd via FitGirl Tier 4 CAKs is the fallback.

## 2. CRUX — Christian

- **Stock (verified):** NOT in 2K26 (stock audit: "Crux — AEW; not in 2K26"). No stock route.
- **BEST: "Christian Cage" by Joe, 2K22, 2,126 dl** — PWM file `a4904c6e4a5492fe1d7543599ff6527c`. Drive link **VERIFIED ALIVE** (title returned: `Christian Cage 2K22 By JOEMASHUPS.rar`) — https://drive.google.com/file/d/1tSQpYj9fNhDQoxD3DBOHu1yRCedp-Ews/view — JOEMASHUPS-made, same author as the project's main pull.
- **Backup: "Christian Cage" by gg, 2K22, 1,377 dl** — PWM file `25a6ec949f5b706b76ce64ad4214b540`. Drive link **VERIFIED ALIVE** (`Christian Cage by Kakalvin.rar`) — https://drive.google.com/file/d/15S2Em-17HyF4hSVOsr9OjieOabyQqvv7/view
- **Other leads:** Breezus 2K19 mods ("Christian Cage All Out '21", "Christian '20", bit.ly links on smacktalks); Discovery 2K25 mod (Patreon post — "join the Discovery Discord to download"); SEHARA GAMING 2K26 mod showcased on Instagram 2026-06-18 (no link). CAWs (IconicCaws 2K24, Valoween 2K25) are in-game creations, NOT extractable 3D models — not usable.
- **Next step:** pull the JOEMASHUPS 2K22 Drive file into pwm-free/ + conversion queue.

## 3. THE_PHOENIX — Rey Fenix

- **Stock (verified, still blocked):** 2K26 slot **1453 Rey Fenix `REY_FENIX`** [2026], `.mcd` NOT-LOCATED. FENIX_SEARCH.md: searched 5 CAK catalogs + bf90 probe + all extracted subsets — entrance/pyro/portrait/nameplate exist, character `.mcd` lives in full bf02 or Tier 4 CAKs (51/56/57/60/61/80/100) inside the FitGirl bins. FitGirl unpack lane is progressing (bf02 done, bf50 running, bf01 next; bf51/bf100 manual post-expansion).
- **PWM (verified via API):** NO character mod on PWM — 7 hits, all GFX/nameplate/arena. Do not re-search PWM for Fenix.
- **Live leads (off-PWM):** the modded-2K25 credits list (https://pastebin.com/qSiCAccB) credits **JOEMASHUPS** AND **Dabas Gaming Station** with 2K25 Rey Fenix character mods. JOEMASHUPS: https://linktr.ee/JoeMashups (Discord distribution). Dabas: Patreon (https://www.patreon.com/c/user/about?u=77426245) — check free availability, do NOT pay. Also "WrestlePalooza mod by From Parts Unknown" includes a Fenix (Lucha Joe showcase, 2026-05-04).
- **Next step:** Discord/Linktree follow-up for the JOEMASHUPS 2K25 Fenix mod (needs a browser/Discord-capable lane — I can't reach Discord from here). Stock via FitGirl bf51/bf100 is the parallel path.

## 4. X_KID — X-Pac

- **Stock (verified):** 2K26 ONLY as **Syxx 459 `SYXX`** [2025] + GM-name-only slot 314 "X-Pac" — `.mcd` NOT-LOCATED for both. ALSO in **2K25 stock base roster** (unlockable, confirmed by multiple roster lists) — no 2K25 game files in hand.
- **Dead mod (verified, don't re-chase):** "X-PAC 6-PACK" by Tricky McGee, 2K19, 983 dl — Mega folder `Ap1AzCTJ` contains ZERO files (37 folders only). Confirmed by the direct-downloads lane + its saved Mega JSON.
- **NEW — prior lane missed these** (its note said "Sean Waltman / 1-2-3 Kid not fully ruled out"; the "Syxx" search closes it):
  - **"Syxx Superbrawl 7" by j_m_s, 2K25, 241 dl** — PWM `f143fdf1e0b083cd30f9ba9d308f7b0b`, Mega single file (untested).
  - **"X PAC 2022" by D3AD1YC4, 2K22, 373 dl** — PWM `f8681357236667ec48b843f3bb9bfd98`, Google Drive folder.
  - **"Syxx Pac" by High-A-Licious, 2K19, 269 dl** — PWM `f71875fc4fe5cc05b09e4ec4c49f9826`, Mega single file (untested).
  - **"1-2-3 Kid '94" by Just Not, 2K19, 301 dl** — PWM `acafad5a5b4356e5ab540b5b0a67b19a`, Mega single file (untested). Same person, earlier gimmick — valid later attire.
  - "Sean Waltman" search: 0 character mods.
- **Next step:** download-test the four (2K25 Syxx first — newest game, then X PAC 2022 Drive folder).

## 5. VINCE_M — The Chairman (Vince McMahon)

- **Stock (verified):** NOT in 2K26. Vince WAS playable stock in **WWE 2K23** (Eurogamer, https://www.eurogamer.net/vince-mcmahon-playable-in-wwe-2k23) — a 2K23 stock pull is a theoretical route if 2K23 files ever land, but the mods below are faster.
- **BEST: THREE 2K26 character mods by Jeb on PWM (Aug–Sept 2026):**
  - **"Vince McMahon '98" — 427 dl**, PWM `20260809050917681`. Drive link **VERIFIED ALIVE** (title: `Vince McMahon 1998 tank top.zip`) — https://drive.google.com/file/d/18EnoK9-1iIWwazFJZieLWz0bwEzaqkrI/view
  - "Vince McMahon '98 (Suit)" — 381 dl, PWM `20260809124315466`, Mega single file (untested).
  - "Vince McMahon 1980s Announcer" — 57 dl, PWM `20260927141935378`, Mega single file (untested).
- **Backups:** "Vince Mcmahon" 2K24 by emma15idowu (594 dl); "Vince McMahon - 2K16 Port" 2K23 by JJ2001 (498 dl); "Vince McMahon '01 2K20 Port" 2K23 by VinceWWF316 (185 dl); "Vince McMahon '00" 2K19 by Joe (1,204 dl); ECW Durag Vince 2K23 by jimmyc12322 (443 dl). A 2K25 Vince mod also exists (Facebook showcase, "MOD 2025" — debated CAW vs modded 2K23 asset; no link found).
- **Next step:** pull Jeb's '98 2K26 Drive file; '98 Suit as the second attire.

## 6. CAPTAIN_UNITY — D'Lo Brown

- **Stock (verified — NEW vs COUNT.md):** D'Lo IS in 2K26 stock: char **1328 DLO_BROWN** [2025], has moveset + titantron — `.mcd` NOT-IN-CATALOGUED-CAKS (same as all stock). Also 2K25 DLC stock (Attitude Era Pack, see #1).
- **No Mercy claim — NOT verified at part level:** COUNT.md says "No Mercy model IN REPO (MEDIUM tier)." What I verified: the mesh-pool index (`assets/creation/nomercy-mesh-pool-index.json`, Bannon repo) contains NO D'Lo label — the only "Brown" hits are "Brown Box In Locker" / "Brown Container On Chest" (backstage props). Meshes live in `mhvnsnt/wwe-wrestler-models` (private; manifest fetched via GitHub MCP — same unlabeled index). D'Lo is a No Mercy roster character so his parts are in the pool, but they sit among **2,421 unlabeled entries** — identification + assembly + rig is open work. Treat "No Mercy in repo" as "parts present, unidentified," not a usable model.
- **BEST mod: "D'Lo Brown" 2K25, 3 attires (default + Judgement Day 98 + No Way Out 98), 605 dl** — PWM `68268be6c6088778bc46703e465ee98f`. Drive link **VERIFIED ALIVE** (title: `D'lo Brown Attires.zip`) — https://drive.google.com/file/d/1VrAsWCDzODDyXm6CvNq0mjZJIwL4zRxq/view — note: the PWM API search does NOT surface this file (index quirk); the /mod/ endpoint confirms it.
- **Backups:** "D'Lo Brown V2" 2K19 by sixZzRipZz (769 dl, PWM `f01c3ea39ef2858f898a5a3075969d7b`); "D'Lo Brown '99" 2K19 by sixZzRipZz (596 dl).
- **Next step:** pull the 2K25 3-attire Drive file; the No Mercy route is now moot unless the 2K25 file fails.

## 7. CHAINMAIL — Atsushi Onita

- **VPW2 (verified):** the full VPW2 model dump IS in the Bannon repo (`assets/reference/vpw2/models/` — numbered `model_XXXX.obj` parts by body section + `model_headers.json`), so Onita's parts are in there. BUT he is **NOT among the 7 assembled OBJs** (`assets/reference/vpw2/assembled/` = akiyama, izumida, kawada, kobashi, misawa, taue, vader only). Work owed: identify his part IDs + assemble + rig + convert to GLB — VPW2 converter, arcade side owns it.
- **2K mod (verified via PWM API):** NONE — 2 hits, both GFX only. Web search found no 2K character mod either (only CAWs and a Shut Your Mouth PS2 save with CAWs — in-game creations, not extractable models).
- **Other-game note:** Onita is a hidden character in WCW vs The World ("Puchteca") — same AKI family as VPW2, lower value than the VPW2 route.
- **Next step:** VPW2 assembly job for Onita (arcade side). No mod fallback exists — if VPW2 assembly stalls, route 2 is make (body-morph/Tripo3D).

## 8. COLD_FROST — Hiroshi Hase

- **KoC2 GLB IN HAND (verified):** `~/workspace/creator-koc2-renders/glb/hiroshi-hase.glb` — 291,052 B, valid GLB (magic OK), 1 skin, **55 joints**, 1 mesh. Textured version also exists in `glb_tex/hiroshi-hase.glb`. Built 2026-11-21 by the creator-KoC2-renders lane.
- **CAVEAT — proportion defect:** Mars flagged (2026-11-21 ~18:09) that the KoC2 renders have super-small heads and squashed torsos (Nakamura). I eye-checked the Kawada + Gedo full-body renders — the same defect is visible (small head, compressed torso, steep sloped shoulders). Hase's headshot looks fine but the full body needs the KoC2 lane's audit/fix before this GLB is wired as final. Do NOT wire as-is.
- **2K mod (verified via PWM API):** NONE — 0 hits for "Hiroshi Hase."
- **VPW2:** parts in repo (unassembled, same as Onita); KoC2 also lists him present-undecodable in links_481.json — that label is now outdated (see GLB above).
- **Next step:** wait for the KoC2 proportion fix, then wire `hiroshi-hase.glb` (textured). VPW2 assembly is the backup.

## 9. GRIXF — Jinsei Shinzaki

- **2K mod: "Jinsei Shinzaki \"Hakushi\"" by High-A-Licious, 2K19, 228 dl** — PWM `de283af97ae12171a6020db86876f51c`, Mega single file (untested): https://mega.nz/file/2CAmFbTa#ad-jTn2y1Acnz9a2Qwu0opbpDaKz-Wquu333cwj-XUA
- **VPW2 (verified):** parts in repo (unassembled, same as Onita). Shinzaki is NOT in KoC2 (no KoC2 GLB, no KoC2 roster entry found).
- **Other:** Mr.AG's smacktalks CAW thread includes Shinzaki (CAW — not an extractable model).
- **Next step:** download-test the 2K19 Mega file; VPW2 assembly is the backup.

## 10. MACHINE_TIGER — Toshiaki Kawada

- **THREE independent sources — best-covered character in this batch:**
  1. **KoC2 GLB IN HAND:** `~/workspace/creator-koc2-renders/glb/toshiaki-kawada.glb` — 292,740 B, valid GLB, 55 joints. Same proportion-defect caveat as Hase (visible in his full-body render: small head, compressed torso). No textured version in `glb_tex/` yet (full-color batch still running).
  2. **VPW2 assembled OBJ IN REPO (verified on web-upgrade):** `assets/reference/vpw2/assembled/kawada.obj` + `kawada.mtl` — the only one of the four VPW2-linked characters with an assembled model already. Needs rig + GLB conversion.
  3. **2K19 mod: "TOSHIAKI KAWADA - DIMMA" by Dimma, 96 dl** — PWM `9d255628014ffeffc498dde9a2082eee`. Drive link **VERIFIED ALIVE** (title: `toshiaki_kawada_-_Dimma.rar`) — https://drive.google.com/file/d/1UNvPBsCiCP1J90kLYFOWwZXx5NUdOycB/view
- **Next step:** pull the Dimma 2K19 mod (fastest clean 2K model); VPW2 assembled OBJ as the second source; KoC2 GLB after the proportion fix.

## 11. AGENT_CANUCK — Gedo

- **"Undecodable" label is OUTDATED — KoC2 GLB IN HAND:** `~/workspace/creator-koc2-renders/glb/gedo.glb` — 291,592 B, valid GLB, 55 joints. Textured version exists in `glb_tex/gedo.glb`. Same proportion-defect caveat as Hase/Kawada (visible in his full-body render).
- **2K19 mod: "GEDO - DIMMA" by Dimma, 60 dl** — PWM `9843e51a3c733d1b9e8fdcbbbf715c99`. Drive link **VERIFIED ALIVE** (title: `gedo - dimma.rar`) — https://drive.google.com/file/d/1h-q1ANwYfCL_U4W245Zk3cdOPTw-D6y0/view
- **KoC2 moves also in repo:** `assets/moves/vpw2-koc2/koc2/gedo.json` (moveset data exists).
- **Next step:** pull the Dimma 2K19 mod; KoC2 GLB after the proportion fix. Either one fills him.

## 12. CHIEF_RED_CLOUD — Eiji Nakota

- **KoC2 presence VERIFIED:** エイジ・ナコタ / "Eiji Nakota" is in the KoC2 roster (`~/workspace/koc2-english/data/koc2-roster-romanized.json`, 363 entries). He is **NOT** among the 155 rigged GLBs the creator-KoC2-renders lane built — because he isn't in the 209 moveset roster, the lane never built him. No GLB exists yet.
- **2K mod (verified via PWM API):** NONE — 0 hits for "Eiji Nakota." No web hits for a Nakota mod either.
- **Route:** run the (now cracked) KoC2 pipeline for his rosterdb entry — face_id/body_file lookup, then the same `download_mdl.py` + `assemble_all.py` path the 155 used. KoC2 lane owns it. This is a build job, not a hunt — the source is confirmed present.
- **Fallback if the KoC2 build stalls:** make (Tripo3D/Daz/body-morph) or a clearly-labeled NOT-canon placeholder (same body type/look). Placeholder is last resort only.
- **Next step:** hand Nakota's KoC2 ID lookup + GLB build to the KoC2 lane.

---

## Download-ready links (verified alive 2026-11-21 — Drive titles returned, no deleted markers)

| Character | File | Link |
|---|---|---|
| Christian | Christian Cage 2K22 By JOEMASHUPS.rar | https://drive.google.com/file/d/1tSQpYj9fNhDQoxD3DBOHu1yRCedp-Ews/view |
| Christian (alt) | Christian Cage by Kakalvin.rar | https://drive.google.com/file/d/15S2Em-17HyF4hSVOsr9OjieOabyQqvv7/view |
| Vince '98 | Vince McMahon 1998 tank top.zip | https://drive.google.com/file/d/18EnoK9-1iIWwazFJZieLWz0bwEzaqkrI/view |
| D'Lo | D'lo Brown Attires.zip (3 attires) | https://drive.google.com/file/d/1VrAsWCDzODDyXm6CvNq0mjZJIwL4zRxq/view |
| Kawada | toshiaki_kawada_-_Dimma.rar | https://drive.google.com/file/d/1UNvPBsCiCP1J90kLYFOWwZXx5NUdOycB/view |
| Gedo | gedo - dimma.rar | https://drive.google.com/file/d/1h-q1ANwYfCL_U4W245Zk3cdOPTw-D6y0/view |

## Needs a download test (link exists, liveness untested)

- Billy Gunn Grix 2K19 — MediaFire page HTTP 200: https://www.mediafire.com/file/r4dfgvulamxhe1m/Billy_Gunn_-_Bannock.rar/file
- X-Pac "X PAC 2022" 2K22 — Drive folder: https://drive.google.com/drive/folders/1Dr1Qq4saSpG6Z-WiVspnKy0w0XOSIc3l
- X-Pac Syxx 2K25 / Syxx Pac 2K19 / 1-2-3 Kid '94 — Mega single files (tokens in §4)
- Vince '98 Suit / 1980s Announcer — Mega single files (tokens in §5)
- Shinzaki Hakushi 2K19 — Mega single file (§9)

## Needs a browser/Discord-capable lane (I can't reach these)

- JOEMASHUPS 2K25 Rey Fenix mod — via https://linktr.ee/JoeMashups / Discovery Discord (credited at https://pastebin.com/qSiCAccB)
- Dabas 2K25 Rey Fenix mod — Patreon; check free availability, do NOT pay
- Discovery 2K25 Christian Cage mod (Patreon/Discord) — backup only; the 2K22 JOEMASHUPS mod is already in hand

## Corrections to COUNT.md / prior lanes

1. **D'Lo Brown IS in 2K26 stock** (char 1328 `DLO_BROWN`, moveset + titantron) — COUNT.md's "stock check" is now answered: yes, but `.mcd` not located.
2. **Gedo is NOT undecodable anymore** — rigged KoC2 GLB exists (55 joints, verified valid). Same for Hase and Kawada (KoC2 GLBs in hand).
3. **The "No Mercy model IN REPO" for D'Lo is unproven at part level** — no D'Lo label in the mesh-pool index; parts unidentified among 2,421 unlabeled entries.
4. **X-Pac has live mods after all** — the prior lane's "dead" verdict covered only the 6-pack; the "Syxx" search finds 3 more + a 1-2-3 Kid '94.
5. **Billy Gunn's 2K22 mod is confirmed dead** (Mega JSON re-verified: folders only, 0 files) — but the Grix 2K19 AEW mod is a live lead.
6. **KoC2 GLBs carry the proportion defect** Mars flagged on Nakamura (~18:09) — visible in the Kawada/Gedo full-body renders. Don't wire Gedo/Hase/Kawada KoC2 GLBs as final until the KoC2 lane's audit/fix lands.
