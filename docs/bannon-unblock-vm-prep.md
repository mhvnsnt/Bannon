# Bannon — VM / git-authed blockers prep (2026-11-23)

Prep only. Nothing here was fixed by faking it, nothing was bought, no paywall was bypassed, no browser login was attempted. Each item states what is prepped, what is still blocked, the exact blocker, and the exact next step on a git-authed / Windows-host machine.

Checked 2026-11-23 ~02:15 EST from the sandbox. GitHub reads via the connected GitHub MCP (`list_pull_requests`, `pull_request_read` method `get`); `gh` CLI is NOT authed in the sandbox (`gh auth status`: not logged into any GitHub hosts).

---

## 1. .cak extraction — Aurora CAK Foundry v1.7.5 — PREPPED, download NOT verified

### Availability check (public pages, fetch only, 2026-11-23)

- **Patreon post LIVE:** "Aurora CAK Foundry v1.7.5 — standalone WWE 2K26 CAK extractor and baker", Dgran98 SPW/MWO Original, published 2026-09-02. Says: standalone version of Aurora Forge's WWE 2K26 `.cak` browser, extractor, rebuilder, baker, verifier; no need for the full Aurora Forge app. Tested on all 15 CAKs from the original WWE 2K26 release and v1.14, including `bakedfile100.cak`. Real stored and Oodle-compressed extraction passed on both tested installations. Never edits an original game CAK. The user's own WWE 2K26 installation supplies Oodle; **no WWE files or Oodle DLL are included**. SHA-256 published on the post: `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`.
- **Hotfix exists — use it instead:** "Aurora Forge v1.7.5a Hotfix (Windows x64)", Patreon post also LIVE. v1.7.5 remains the originally published version; v1.7.5a corrects packaging issues (CAK Foundry was missing required documentation and third-party notices; a missing script caused some standalone builds to crash on launch). Hotfix ships all three deliverables: Aurora Forge (portable Windows app), Aurora CAK Foundry (standalone archive tool), Aurora Forge DDS Converter. Verified coverage claimed: 100% extraction and filename coverage for all WWE 2K26 releases (Original, v1.14, v1.16). **No SHA-256 for v1.7.5a was on the hotfix post — verify against the release page at download time.**
- **GitHub download URL NOT verifiable from this sandbox:** both Patreon posts link the download to `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5` (and `/v1.7.5a`). Fetching the repo root AND both release-tag URLs returned **HTTP 404** from the sandbox fetcher on 2026-11-23. That does not prove the repo is gone (it may be a fetch-side block), but the download step is **unverified**. Discord for the author is listed on the older post: `discord.gg/pBuHF4mugQ`.
- Licence not verified — treat Aurora as a tool to run, not code to vendor. Free per the author ("I made the CAK extractor after finding out that PWM was charging for basic archive extraction… Aurora Forge's extractor is free").
- Standing flag from the earlier lane (`bannon-cak-mcd-extraction.md` §0): an execution-risk check fired in that session on extraction/run work; that lane stopped at read-only inventory. The VM run below still needs the owner's plain-words go-ahead through the proper approval channel if that hold is still in force — do not assume the handoff quote alone clears it.

### Exact Windows-host runbook (owner's 2K26 install + Oodle)

1. On the Windows host with the owner's WWE 2K26 Steam install (15 CAKs, ~114 GB per SteamDB depot 3717071): open the GitHub release link from the Patreon post in a real browser. If it still 404s there, the repo is private/renamed/removed — fall back to the Patreon post / author Discord; do NOT hunt for a mirror or a cracked copy.
2. Download **v1.7.5a** (hotfix) — the standalone Aurora CAK Foundry asset. Verify the file hash against the hash published on the release page (v1.7.5 hash `9616EFF6…` above is for v1.7.5 only).
3. Run the standalone Foundry (no full Aurora Forge install needed). Point it at the owner's 2K26 install so it can use the install's Oodle; nothing else needs installing.
4. Extract in cage order (per `docs/2K26-COVERAGE.md` in `mhvnsnt/Bannon`): Rev Chamber → HIAC → TLC → WM42 / WM20 / WM30 → Colosseum → Eras (only after the ERAS archive test in §5 passes) → JCW → gm_construct → CleanSuds (already extracted — see below, no re-extract needed).
5. Convert YOBJ→GLB, texture from real sources (2K26 embedded first), re-skin ALL branding to Bannon canon (no WWE/AAA/IMPACT branding stays), land GLBs + compact JSON only via branch → PR. **Never commit raw `.cak` files.**

### Mod .caks awaiting Aurora (all on disk in `~/workspace/bannon-mods/`)

| # | .cak | Size (B) | Archive on disk |
|---|---|---|---|
| 1 | `Rev_Free_Pack_2026.cak` (Elimination Chamber 2026 / Raw / SmackDown 2026) | 532,799,912 | `arenas-free-pack-1-rev.zip` (533,574,431 B) |
| 2 | `RedWolf_5_HIAC09.cak` (Hell in a Cell 2009) | 75,634,723 | `hell-in-a-cell-2009.zip` (74,763,444 B) |
| 3 | `TLC2009_SEs.cak` (TLC 2009) | 148,970,023 | `tlc-2009-ses.zip` (126,555,759 B; RAR v5 despite `.zip` name) |
| 4 | `WRESTLEMANIA_42_MF.cak` | 239,209,480 | `wrestlemania-42-heisenfick.zip` (214,167,658 B; RAR v5) |
| 5 | `BITW_WM20.cak` (WrestleMania 20) | 94,008,179 | `wrestlemania-20.zip` (89,482,457 B; RAR v5) |
| 6 | `RedWolf_1_WrestleMania30.cak` | 23,220,852 | `wrestlemania-30.zip` (23,156,666 B; true ZIP) |
| 7 | `fbx_Colosseum_Flat.cak` (The Colosseum) | 277,716,278 | `the-colosseum-xeno.zip` (262,617,017 B; true ZIP). Note: the mods pull-in doc lists 277,718,620 B for the same member — 2,342 B discrepancy, re-list on the VM and take the listing value. |
| 8 | `ERAS.cak` (ERAS 2K26, 10+ arenas) | 1,971,545,607 stored / 1,588,441,548 compressed | `eras-2k26-b4g.zip` — see §5, now complete |
| + | `T-MAX_ARENAS_JCW_and_KAOS.cak` (JCW Lunacy + KAOS) | 2,235,624,485 | `mega-batch-2026-11-22/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip` (2,154,564,170 B; verified by `unzip -l` 2026-11-23). Owner call 2026-11-22: KAOS arena is included, do not drop it, ship as a separate arena. |
| + | `gm_construct.cak` | 24,461,278 | `mega-batch-2026-11-22/gm_construct_2k26.zip` (23,974,377 B; verified by `unzip -l` 2026-11-23) |
| done | `CleanSuds.cak` (CleanSuds Stardom Arena Pack #1) | 1,191,773,228 | **Already extracted** — `bannon-2k26-extract-batch/mega-rars/CleanSuds.cak` (also `pwm-scratch/inventory/CleanSuds.cak`). Size matches the `CleanSuds - 7.rar` member exactly. No re-extract needed. |

**Still blocked:** the Aurora download itself (GitHub 404 from sandbox fetch — needs a real-browser check on the Windows host) + the standing execution-risk confirmation. **Next step:** on the Windows host, open the v1.7.5a GitHub release link in a real browser, download, verify hash, then run step 4 above.

---

## 2. Announce table measurement — PREPPED, measurement still VM-only

### Exact .mcd files (all inside `bakedfile01`, `[01]` in the listing)

Source listing: `~/workspace/bannon-2k26-announce-table/extract_props.txt` (4,992 files, repo copy at `tools/2k26-everything-sweep/extracts/extract_props.txt` on main). The `.mcd` files themselves are **not in the repo and not in this workspace** — only the listing.

| Prop | .mcd | Size (B) | PropConfig | Notes |
|---|---|---|---|---|
| `Props/0006_Announcer_Table/` | `0006_Announcer_Table.mcd` | 534,088 | 1,120 B | Base table. Textures `ji_desk_*`, `ji_bl_*`, `ji_meta_*`, `ji_obj_*` (colour + nrm .dds). Havok `1060.hkt` / `1060_b.hkt` / `1060_b_v2019.hkt` |
| `Props/0007_Announcer_Table_Cover/` | `0007_Announcer_Table_Cover.mcd` | 112,928 | 1,072 B | **Cover is a separate mesh** — the logo face is the cover, not the table body. Textures `ji_top_*`, `ji_mon_*`. Havok `1070.hkt` / `1070_v2019.hkt` |
| `Props/4407_AT_22/` | `4407_AT_22.mcd` | 626,776 | 1,444 B | '22 table (bigger file than 0006 — different model) |
| `Props/4408_AT_Cover_22/` | `4408_AT_Cover_22.mcd` | 31,448 | 1,068 B | '22 cover. `ji_top_color.dds` 699,080 B here vs 174,776 B on 0007 — different texture size |
| `Props/4409_AT_Monitor_22/` | `4409_AT_Monitor_22.mcd` | 81,684 | 988 B | '22 monitor. The '22 set is table + cover + monitor |
| (extra) `Props/4400_Announcer_Table_19/` | `4400_Announcer_Table_19.mcd` | 533,788 | 1,160 B | 2019-style variant, same texture set as 0006 |

### Exact Windows-host measure step

```sh
# (a) Extract bakedfile01 with Aurora CAK Foundry (§1), pull the 5 .mcd files above
#     + their 0006_PropConfig.jsfb / 0007_PropConfig.jsfb / 4407_PropConfig.jsfb etc.
# (b) Convert with the repo's own tool (verified .mcd v4 parser; the MDL! header
#     carries a 6-float bbox, readable before full conversion):
#     python3 tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb
#     (same tool that made the 17 ring-kit GLBs)
# (c) Measure the GLB AABB, same method as docs/2K26-SCALE.md (GLB units are metres):
#     python3 tools/scale/measure_glb.py <file>.glb
# (d) Decode the PropConfigs (may carry scale/placement):
#     node tools/2k26-pull-tiers/jsfb-walk.js Props/0006_Announcer_Table/0006_PropConfig.jsfb
#     node tools/2k26-pull-tiers/jsfb-walk.js Props/0007_Announcer_Table_Cover/0007_PropConfig.jsfb
# (e) Read the cover DDS headers for true texture px (bytes 12-16 = height/width):
#     python3 -c "import struct; d=open('ji_top_color.dds','rb').read(32); print(struct.unpack('<II', d[12:20]))"
#     Do NOT derive px from file size: 174,776 B does not resolve to a clean DXT dimension.
# (f) Per-arena placement/count: assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json
#     on muse/web-upgrade (1,066,622 B, SHA d7ddd2ca…, head 94bc8a30) holds all 88 PropsSets —
#     grep it on a checkout for Prop 6/7 placements per arena.
```

### What the current number is — Bannon slot default, NOT a 2K26 measurement

**240 × 75 × 76 cm is the live Bannon slot default everywhere** (`unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp`, `BuildRingside`: `FVector(240.f, 75.f, 76.f)`; `FBannonArenaPart.SizeCm = 0` means "use the slot default" and every arena JSON leaves it 0). No citation in the builder code: it is a Bannon-authored slot default, not a measurement of the 2K26 mesh. **Do not quote it as "2K26 mesh measured" until the step above runs.** Keep using it as the default until then. Canvas 1024×256 (4:1) is confirmed and unchanged.

**Still blocked:** the `.mcd` files live only inside `bakedfile01` on the owner's 2K26 install. **Next step:** Aurora-extract `bakedfile01` on the Windows host (§1), then run (b)–(f) above.

---

## 3. Eight-sided ring — Sketchfab MMA Octagon — PREPPED, download still needs a live browser login

### Page verified live (fetched 2026-11-23)

- **MMA Octagon by wesamtufail** — https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588
- **Live, CC Attribution (CC-BY).** Triangles **3.7k**, Vertices **1.9k**. Published Jul 29, 2023. "a simple mma octagon I made in blender". Counts at fetch: 2,950 downloads / 11,032 views / 55 likes (earlier lane recorded 2,676 / 10.5k — counts have moved, model is the same). Tags: mma, octagon, ufc, fighting-game, gameasset, gameready, ufc-cage.
- No eight-sided **wrestling ring** mod exists anywhere found (PWM search 0 results) — this MMA cage is the correct real source to adapt, not a hand-built cage. The current `eightsided_ring.glb` / `eightsided_cage.glb` in the repo are hand-built stand-ins (1,140 / 660 tris).

### Exact live-browser download steps (NOT attempted here — no login was tried)

1. In a live browser, create/sign in to a **free Sketchfab account** (download requires login; the model itself is free, CC-BY).
2. Open the model page above.
3. Click **Download 3D Model** and choose **glTF (.glb)** — Sketchfab's free download format (the page also lists USDZ/FBX options in the download menu; take glTF/GLB for Bannon).
4. Save the `.glb` + textures to `~/workspace/bannon-mods/octagon-alternatives/` (or the VM equivalent) and record the downloaded file's size + hash.
5. Attribute wesamtufail / CC-BY in the asset record (licence requires attribution).

### Adaptation spec (recorded, not yet applied — needs the download first)

- Rescale to **UFC 30 ft / 9.144 m corner-to-corner** (side 3.499 m).
- Fence to **1.753 m** (Bannon spec in `octagon.json`, closest to UFC regulation 5'6" = 1.676 m). The stand-in currently uses 2.40 m — **do not keep 2.40 m**; rescale the fence panels from 2.40 m to 1.753 m at adaptation time.
- **OCTAGON canon reskin** — re-skin all branding to Bannon canon (no UFC/WWE branding stays).
- Mat top 1.067 m (2K26, already in the stand-in) if the cage is adapted as a ring; the eight-sided roped ring stays hand-built until a real roped source appears.

**Still blocked:** free Sketchfab login + download, which needs a live browser (this sandbox cannot do it). **Next step:** parent/live-browser lane signs in with a free Sketchfab account, downloads the glTF/GLB, then the VM lane rescales (9.144 m, fence 1.753 m) and reskins to OCTAGON canon.

---

## 4. Weapons .mtls embed — ⚠️ FLAGGED — DO NOT DO, needs owner's fresh plain-words confirmation in main chat

**Do NOT relay this through a subagent. Do NOT do the embed. This section records the embed-ready state only.**

- The embed is a **write operation on shipped GLBs** (embedding WebP textures into the 13 weapon GLBs per their `.mtls` material files). A prior lane records that such writes require the **owner's fresh plain-words confirmation in the main chat** (not relayed through a subagent), and an execution-risk check has fired on this work before. No confirmation has been received. **Nothing was embedded in this lane.**
- **Embed-ready state, verified on disk 2026-11-23:**
  - 13/13 weapon GLBs converted and verified (`~/workspace/bannon-weapons-glb/glb/`, 20,543,216 B total). All 13 currently ship **untextured: 0 embedded images, exactly 1 material each**.
  - Decimated versions (list4 lane, `@gltf-transform/cli` 4.5.1, `weld` + `simplify --ratio 0.1 --error 0.01`): safety cone **0046: 142,433 → 109,739 tris** (−23%), large door **4412: 146,073 → 29,751 tris** (−80%). **Weapons total with dec versions: 470,729 → 321,713 tris.**
  - **64 WebP** textures on disk in `~/workspace/bannon-weapons-glb/webp/` (35,655,744 B, converted from 151,271,892 B DDS) — covering all 13 props.
  - **30 .mtls** files on disk in `~/workspace/bannon-list3-work/mcd-stage/` covering the 13 props (verified by count 2026-11-23; 58 `.mtls` total in the workspace including Chair Variants duplicates and character attire files — the weapons 30 are the staged set).
  - Cone floor diagnosed: the cone is 5,897 disconnected components, so ~109,739 is the topology-preserving floor. Owner call 2026-11-22 (MEMORY.md): **cone weapon — retopologize to work on mobile/PWA**. The aggressive 19,783-tri pass broke the silhouette (bbox z-min −0.421 → −0.267, −15.4 cm) and was rejected. Manual retopo or acceptance at 109,739 tris is the open call — flag for the `phone_play` census.
- **Exact next step (after the owner confirms in main chat, in plain words):** embed WebP per `.mtls` into **new GLB copies** (originals untouched), re-parse to confirm images > 0, re-render and eye-check none grey, then wire onto the 10 `BANNON_WEAPONS` entries + VM git-push of the GLBs (binaries, ~20.5 MB — a text push cannot carry them) + append + `phone_play`.

---

## 5. ERAS — COMPLETE (size + hash exact)

File: `~/workspace/bannon-mods/eras-2k26-b4g.zip`

| Check | Expected | Actual (2026-11-23) | Result |
|---|---|---|---|
| Size | 1,588,452,459 B | **1,588,452,459 B** (`stat`) | ✅ exact |
| SHA-256 | `b7117bcf…` | **`b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`** | ✅ prefix matches |
| Archive listing | 26 files | `7z l`: 26 files, 2 folders, 1,971,559,215 B uncompressed; `ERAS.cak` 1,971,545,607 B stored / 1,588,441,548 B compressed; `bsdtar -tf` lists all 26 entries, exit 0 | ✅ structurally complete |
| Contents | 24 `.arenaprofile` + `ERAS.cak` + `.sharesdb` | 24 arena profiles (Boston Garden 88, Collision in Korea 95, Raw 93, WCW Bash at the Beach 95, Halloween Havoc 98/99, WCW MGM, Saturday Night 94/95, Starrcade 93, World War 3, WM 1–12) + `ERAS '26 V4_20260705.sharesdb` | ✅ |

**Verdict: COMPLETE — no resume needed.** The earlier "PULLED-PARTIAL / Unexpected end of archive" state is closed: the resume finished (log `eras-resume-2026-11-22.log` shows the `curl -C -` resume from byte 533,102,592 to 100%), and the old listing's "Physical Size 1,588,452,261" vs the current 1,588,452,459 was the 198-byte truncation gap, now closed.

**One caveat:** this sandbox's p7zip `7z t` reports "Unsupported Method" on all 26 items — that is this build's RAR5 codec gap, not truncation (there is no longer any "Unexpected end of archive"). Final decompression proof is still owed on the VM with `unrar` / `7zz` before the §1 extraction step runs. Do not treat the sandbox `7z t` output as a failure of the file.

---

## 6. /tmp 99–100% full — FIXED (now 2% used)

**Before:** 512 MB tmpfs, 100% used, 204 KB free. Largest entry was `/tmp/rartest` at 492 MB.

**What was done:**
- `/tmp/rartest` (492 MB) — **deleted after verification**: every file in it byte-size-matched a copy already in the workspace at `~/workspace/bannon-2k26-extract-batch/mega-rars/` — `CleanSuds.cak` 1,191,773,228 B, 7 `.arenaprofile` files (STARDOM ×6 + NXT Spring Breakin' Beach), 4 `Arena Props/*.propmaps`, `Instructions.txt`. The `/tmp` copy was a pure duplicate (the `.cak` there was sparse: 1,191,773,228 B apparent, ~492 MB on disk). Nothing was lost; the extracted CleanSuds `.cak` still exists in the workspace in two places (`bannon-2k26-extract-batch/mega-rars/CleanSuds.cak` and `pwm-scratch/inventory/CleanSuds.cak`).
- `/tmp/bannon-sync-sim` (12 MB: `BANNON_v150.html` + `.src.html` + `append_bricks_choosable.py` + `tools/bricks-2k26/`) and `/tmp/spike-diag*` (2.8 MB diagnostic PNGs) + `/tmp/pb`, `/tmp/pb2` (~0.9 MB) — **moved, not deleted**, to `~/workspace/bannon-unblock-scratch/tmp-rescue/`.
- `/tmp/jarvis-tool-output-*.txt` (~4 MB, regenerable tool-output dumps) — **deleted**.
- Left in place: small scratch `.txt`/`.json` files (`decoded_movesets.json` 7.5 MB, handoff JSONs, `bankcheck-*.json`, playwright profiles) — ~9.5 MB total, harmless.

**After:** `/tmp` 9.5 MB used / 503 MB avail, **2%**. Workspace disk is healthy separately (`/home/hatch` 150 GB, 107 GB avail) — `/tmp` is its own 512 MB tmpfs, which is why it filled while the workspace had room. Lesson recorded in the Mega-batch manifest: write scratch to `~/workspace/pwm-scratch/`, not `/tmp`.

---

## 7. Open PRs — state recorded from repo reads (GitHub MCP, 2026-11-23)

**Correction to the brief:** PR **#406 is NOT open/unstable — it is MERGED** (2026-11-23T01:41:51Z). "Arena parts from 2K26: real announce desk, bells, pedestal, entrance, lighting", base `muse/web-upgrade`, head `muse/arena-parts-2k26-g6`. No action.

**Caveats on mergeability:** the API returns `mergeable: null` for every open PR below (GitHub had not freshly computed it at read time) — `mergeable_state` is the usable signal. `get_check_runs` returns **403 "Resource not accessible by integration"** for this repo via the MCP, so CI status cannot be verified from the sandbox. Every open PR below therefore needs a git-authed checkout to settle mergeable/conflicts: `gh pr checkout N && git fetch && git rebase <base> && gh pr view N --json mergeable,mergeStateStatus`.

| PR | Title | State | Base → Head (SHAs) | Size | mergeable_state | Decision needed on a git-authed machine |
|---|---|---|---|---|---|---|
| #407 | 16-influence skins: lossless JOINTS_0..3 converter + gate A11, re-convert cactus | open, not draft | `muse/web-upgrade` (236f5ff6380e) → `muse/16-influence-reconvert` (b0d27246757c) | 1 commit, +9,082/−144, 11 files; created 2026-11-23T01:06:10Z | **unknown** | Compute mergeable; if behind current `web-upgrade`, rebase head onto it and re-check. Newest PR of the set — check CI once rebased. |
| #382 | VM sweep: TNA Impact PS2 (3.5GB rar, split) — DRAFT, pieces pending VM git push | **open, DRAFT** | `muse/web-upgrade` (94bc8a30a7cf) → `muse/tna-impact-ps2` (0949107f8551) | 1 commit, +175, 6 files; updated 2026-11-22T20:22:01Z | **unknown** | **Stays draft.** First land the TNA pieces via VM git push in 100 MB pieces (owner call 2026-11-22: TNA 3.5 GB onto GitHub in pieces, VM-hosted / Release-split, owner does not care which), then mark ready and rebase onto current `web-upgrade`. |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods wired in, fully textured, render-fixed | open, not draft | `muse/web-upgrade` (**2bf2c80ef784 — old**) → `muse/joemashups-2k26` (5a4c89fe0c22) | 3 commits, +6,737/−1,309, 49 files; updated 2026-11-21T11:13:57Z | **unknown** ("dirty" in the brief is **not confirmed** by the API — `mergeable` is null, not false) | **Rebase required:** base sha 2bf2c80e predates current `web-upgrade` (236f5ff6 per #407). Checkout, `git rebase muse/web-upgrade`, resolve conflicts if any, then re-check `mergeable` — that settles dirty vs clean. |
| #130 | M5: move-execution seam — wired moves play with Bannon physics | open, not draft | `muse/w5-northstars-wiring` (7c2bc81c4237) → `muse/m5-physics-seam` (0a3ab68ae43e) | 3 commits, +1,780/−7, 14 files; updated 2026-11-19T23:26:05Z | **unstable** (mergeable but checks failing) | **Stacked on #117** (base is a non-main branch). Merge #117 first, rebase #130 onto it, fix the failing checks (unreadable via MCP — 403), **Mars reviews first**, then merge. This is the seam that turns a playable clip into a fought move. |
| #147 | Side-by-side move viewer (rigged bodies) + Gore method proof | open, not draft | `muse/k2-2k-move-study` (1e4898e73cd4) → `muse/side-by-side-viewer` (770b19f8ede7) | 1 commit, +7,534, 15 files; updated 2026-11-21T18:14:38Z | **unstable** (mergeable but checks failing) | **Stacks on #142.** Merge #142 first, rebase, fix failing checks, **Mars reviews first**, then merge. This is the verification gate: no move ships until its Bannon side plays full-length against its source clip. |
| #148 | ik/2k: J_Hips root motion decoded — 138 PARTIAL moves to FULL | open, not draft | `muse/k2-2k-move-study` (1e4898e73cd4) → `muse/jhips-root-motion` (0fac5cd8ff16) | 1 commit, +40,103/−967, 138 files; updated 2026-11-21T18:14:42Z | **unstable** (mergeable but checks failing) | Rebase onto current `muse/k2-2k-move-study`, fix failing checks, **Mars reviews first**, then merge. 2K19 root-motion method; the 2K26 equivalent wiring does not exist yet as a PR. |

**Merge order implied by the stacks:** #117 → #130; #142 → #147; #148 alongside (same base as #147). #198 and #407 rebase onto current `muse/web-upgrade` independently. #382 stays draft until the TNA VM push lands. Nothing here was merged, rebased, or pushed from the sandbox — `gh` is not authed here and no write was attempted.

---

## Scratch / evidence kept

- `~/workspace/bannon-unblock-scratch/prs-open.json`, `prs-closed.json`, `pr-407.json`, `pr-382.json`, `pr-198.json`, `pr-130.json`, `pr-147.json`, `pr-148.json` — raw GitHub MCP reads for §7.
- `~/workspace/bannon-unblock-scratch/tmp-rescue/` — the `/tmp` dirs moved off tmpfs in §6 (`bannon-sync-sim`, `spike-diag*`, `pb`, `pb2`).

## Sources consulted

- `bannon-cak-mcd-extraction.md` (§1 .cak inventory, §0 execution-risk hold), `bannon-2k26-mods-pull-in.md` (§0/§2/§9), `bannon-mods/mega-batch-2026-11-22/MANIFEST.md` (Mega batch, JCW + gm_construct), `bannon-2k26-announce-table/announce-table-measurements.md` + `extract_props.txt`, `bannon-weapons-glb/INVENTORY.md`, `bannon-list4-mcd-tier0-done.md`, `bannon-fix-all-blockers.md` (§e weapons embed), `bannon-rings-6-8/REAL_SOURCES.md` (§4–§5 octagon), `bannon-animations-plan.md` (§2a–2c PR stacks, Mars-review gates).
- Public web, fetch only: Patreon Aurora CAK Foundry v1.7.5 post, Aurora Forge v1.7.5a hotfix post, Sketchfab MMA Octagon page (wesamtufail). GitHub Aurora repo/releases returned HTTP 404 to the sandbox fetcher — see §1.
