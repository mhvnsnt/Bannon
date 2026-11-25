# Bannon decrypt-all — CAK UNLOCK lane: costed runbook

Date: 2026-11-23 (verification run ~08:20 EST).
Status: **NOT APPROVED, NOT STARTED.** Nothing was bought, no payment method was added, nothing was downloaded, no extraction was started. This file is the verification + the exact runbook so the owner can approve the spend.

Sources re-checked this run: `bannon-unblock-vm-prep.md` §1, `bannon-2k26-100-percent-execution.md` §7/A8, `bannon-2k26-streaming.md` §4b (Q1–Q16), `bannon-cak-mcd-extraction.md` §0, `bannon-2k26-streaming/lane-a-2k26-how.md` (per-CAK stored sizes), `bannon-100-cak-route.md`, memory (Oracle credit, owner approvals).

---

## 1. Aurora download — re-verified 2026-11-23: STILL NOT VERIFIABLE from GitHub

### GitHub release pages — both still HTTP 404 (checked again today)

- `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5a` — **HTTP 404** via `browser.open`, 2026-11-23.
- `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5` — **HTTP 404** via `browser.open`, 2026-11-23.
- Same result as the 2026-11-23 sandbox check in the runbook. That does not prove the repo is gone (it may be a fetch-side block — the fetcher rejects it upstream), but **the download step is still unverified**. No asset list and no published hash for v1.7.5a could be read from GitHub, because the release page does not load.
- Do NOT retry the same fetch expecting a different result. The check that settles it is opening the link in a real browser on the Windows host (runbook step 1).

### Patreon posts — both still LIVE (fetched 2026-11-23 13:20 UTC)

- **Aurora CAK Foundry v1.7.5** — `https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678` — LIVE, published 2026-09-02. Stands as written: standalone CAK browser/extractor/rebuilder/baker/verifier; tested on all 15 CAKs (original + v1.14) including `bakedfile100.cak`; never edits an original CAK; the user's own 2K26 install supplies Oodle, no WWE files or Oodle DLL included. **SHA-256 published: `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`** — confirmed again on the live post today. Download link on the post points to the same GitHub v1.7.5 tag URL that 404s.
- **Aurora Forge v1.7.5a Hotfix (Windows x64)** — `https://www.patreon.com/dgranletmwo/posts/aurora-forge-v1-168619427` — LIVE. Stands as written: v1.7.5 remains the original release; v1.7.5a fixes packaging issues (CAK Foundry missing documentation/third-party notices; a missing script crashed some standalone builds on launch). Ships all three deliverables: Aurora Forge (portable Windows app), Aurora CAK Foundry (standalone archive tool), Aurora Forge DDS Converter. Claims 100% extraction and filename coverage for all WWE 2K26 releases (Original, v1.14, v1.16). **No SHA-256 for v1.7.5a appears on the hotfix post** — confirmed again today. Download link points to the GitHub v1.7.5a tag URL that 404s.
- For reference only (different assets, do not use as the Foundry hash): full Aurora Forge v1.7.5 SHA `AE06262DEFC867B3B90AF33B9B1C4EC7CAC5021E1349EC9A406BF4A51D227DF0`; DDS Converter v1.7.5 SHA `DC4915713A5FACDD54EB6743A630EA7AD9FA091C96073ED526FA8A7ECC9CDEB9`.

### Fallback if GitHub still 404s on the Windows host

1. The Patreon posts above (free posts; the tool itself is free per the author).
2. Author Discord: `discord.gg/pBuHF4mugQ` (listed on the author's posts).
3. **Do NOT hunt for a mirror or a cracked copy.** If neither the GitHub release nor the author channels produce the file, the run stops and the blocker is reported — no third-party re-upload is acceptable.

### Hash check (mandatory, at download time)

- Download **v1.7.5a** (hotfix), the standalone Aurora CAK Foundry asset.
- Verify the file hash against the hash published **on the release page** at download time.
- **v1.7.5a has no published hash anywhere found** — it must be read off the release page if/when it loads, or confirmed through the author. **Do NOT verify the v1.7.5a file against the v1.7.5 hash `9616EFF6…`** — that hash is for v1.7.5 only and a match/mismatch against it proves nothing about v1.7.5a.
- If no v1.7.5a hash can be established, fall back to downloading v1.7.5 and verifying it against `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`, and record that the hotfix fixes were not taken.

---

## 2. Host + cost — Azure B2s Windows, price re-verified

### Host

- **Azure B2s, Windows, East US, pay-as-you-go: $0.0496/hr.** 2 vCPU / 4 GB RAM (burstable B-series).
- Price **VERIFIED** 2026-11-23 — not from Microsoft's own pricing page (it loads its tables in the browser and could not be read as text), but from five independent sources that all cite Microsoft's Retail Prices API and all agree: Linux $0.0416/hr, **Windows $0.0496/hr** (the $0.008/hr Windows licence uplift). Sources: apps4rent (Nov 2026 list prices), azurehub (data updated 2026-11-23), lucidity.cloud, economize.cloud (as of 2026-09-03), devzero.io (updated 2026-11-22). The runbook's $0.0496/hr stands.
- **Compute only.** The $0.0496/hr does NOT include the managed disk, storage transactions, or egress. Disk cost must be read at provisioning time and is not guessed here.
- **Disk the run needs (not in the hourly rate):** the owner's 2K26 install is ~114 GB (SteamDB depot 3717071) and each CAK needs its own working room (see §4). A B2s default OS disk (~30 GB) cannot hold this — an attached data disk is required. Its size and monthly cost are set at provisioning; the owner approves the disk charge shown there before the disk is created.
- **RAM warning:** 4 GB RAM is thin for a Windows GUI tool extracting 12–22 GB archives. The B2s recommendation is the runbook's, but Aurora's RAM need on these CAKs is unproven. If B2s proves too small, the next size up is B2ms Windows at $0.0912/hr (apps4rent) — that doubles the compute numbers below and they stay tiny (pure extract $0.21, 24 h $2.19).

### Oracle $300 credit — checked through records only, no login

- Status from memory/workspace records (2026-11-22): **unverified and unspent — $0 spent, nothing bought/started/stopped.** The balance can only be checked after the account holder signs in to the Oracle Cloud console. No login was attempted here, per the task.
- Owner said yes on 2026-11-22 to using **some** of the $300 credit if needed (not all of it), and to restoring Oracle VM access if it costs nothing.
- **The Oracle credit cannot pay for this run:** "Oracle Always Free Windows" does not exist (recorded 2026-11-22), so there is no free Windows host on Oracle. The Azure B2s spend below is separate, out-of-pocket money on whatever Azure account/payment method is used. No payment method is to be added without the owner's explicit say-so — that is part of the decision in §6.
- Note: the owner also asked on 2026-11-23 for a **FREE host server** holding the full game + phone app + playable website. This Azure run is **not** free — it is cheap, but it is a paid host. That tension is the owner's call (see §6).

### Cost math (rate $0.0496/hr, compute only)

Proven time figure: **`unarc` path, 17 minutes for bf03** (recorded in the execution doc §A8). That is the only measured per-CAK extraction time in hand. Aurora's per-CAK time is **unpublished** — 17 min/CAK is used below as a planning estimate, flagged wherever it appears.

| Item | Time | Compute cost |
|---|---|---|
| One CAK at the proven 17-min rate | 17 min | **$0.014** |
| Pure extraction, 8 CAKs × 17 min | 136 min ≈ 2.27 h | **≈ $0.11** |
| Realistic work session (setup, download, hash check, disk prep, TOC reads, transfers) | 8 h host uptime | **$0.40** |
| Host left running a full day | 24 h | **$1.19** |
| Host left running a full weekend | 48 h | **$2.38** |
| Same run on B2ms Windows ($0.0912/hr), if B2s proves too small | 2.27 h / 24 h | $0.21 / $2.19 |

**The number for the decision: approve up to $2.38 of compute (48-hour ceiling) + the data-disk charge shown at provisioning.** The pure extraction itself is about eleven cents; the money is in how long the host stays up, and the disk is billed separately. Nothing in this run costs hundreds — but it is not $0, and it is not covered by the Oracle credit.

---

## 3. Execution-risk hold — STILL IN FORCE, approval still needed

### What the hold is

- Recorded in `bannon-cak-mcd-extraction.md` §0 (2026-11-22) and repeated in `bannon-unblock-vm-prep.md` §1: a tool result in that session **failed an execution-risk check** (system safeguard notice on an `exec` result that inventoried the workspace/SDK trees). The safeguard says: do not run, clone, check out, extract, unpack, apply, install, build, test, import, load or source the flagged content; if a prohibited action is necessary, explain the failure and ask the user in plain words whether to go ahead, and wait.
- That lane **stopped the extract/run portion and did read-only inventory only**. The parent task at the time quoted an owner go-ahead ("go get the actual versions of everything and go get everything done", 2026-11-22) and instructed not to stop on that check again. The lane recorded those two instructions as **in conflict**, and that a quoted go-ahead in a handoff does not override the safeguard in-session — so it stopped.
- Memory confirms the pattern repeated: fresh execution-risk checks fired **after** the owner's 2026-11-22 13:32 ET approval, which covered only the earlier check; "fresh execution-risk go-ahead per batch still required" (recorded as open item U13, 2026-11-22). A later lane did act on an owner go-ahead to extract 8 of 10 mod packs (outer zip extraction only, 2026-11-22) — but **the inner `.cak` extraction on Windows was never done, and no record anywhere clears the hold for it**.

### Current status (checked 2026-11-23)

- **NOT CLEARED.** No workspace record or memory entry since 2026-11-22 records the hold as lifted for CAK extraction/run work.
- The owner's general directions since then — "get it all decrypted" (2026-11-23) and "get everything wired 100%" — **do NOT clear it**. The task for this lane says so explicitly, and the hold's own record says a quoted go-ahead in a handoff does not override the safeguard. Do not treat them as clearance.

### Approval still needed, and from whom

- **From the owner (Marquis) himself, in plain words, covering this CAK run specifically** — not a relayed quote, not a subagent handoff, not the general "decrypt everything" direction.
- **Channel:** the owner's standing rule (2026-11-23) is that **ALL decisions about Bannon happen in the Bannon side chat, NOT the main chat** (main chat is only where GitHub approval cards show up). The older records say "main chat" for the weapons-embed confirmation; the owner's newer rule puts Bannon decisions in the Bannon chat. So the go-ahead belongs in the **Bannon side chat**, in the owner's own words.
- **What the approval must cover (all three, in one plain-words answer):**
  1. Go ahead and run/extract the flagged CAK content on the Windows host (the execution-risk clearance for this run).
  2. The spend: up to **$2.38** compute (48-hour ceiling) + the data-disk charge shown at provisioning.
  3. The source of the CAK files (see §5): the owner's Steam install on the host, or community already-extracted files instead.
- Until that approval exists, **no extraction starts**. This lane did not start it.

---

## 4. The runbook — exact steps, CAK order, disk, time

### Scope of this run

- **In scope:** the 7 unknown Steam CAKs (bf51/56/57/60/61/80/100 — 95.94 GB stored, 87.6% of all CAK stored bytes) + the 15th Steam CAK (~12 GB, number/contents not public). Total in-scope stored bytes: **~107.94 GB**.
- **Out of scope for this run** (separate Aurora jobs on the same host once it exists, or separate lanes): bf01/bf03/bf02/bf90/bf00 extraction and decode — see §7 for which questions those answer.

### Per-CAK table

Stored sizes from `lane-a-2k26-how.md` (docs/2K26-COVERAGE.md v1.06). Expanded sizes are **estimates**: known CAKs expand at 2.68×–3.68× stored (measured); that ratio is **not proven** for these seven, so the expanded column is a planning range, not a promise. Time is the 17-min proven `unarc`/bf03 figure used as a planning estimate for Aurora — **not** a measured Aurora time.

| # | CAK | Stored | Expanded (est. 2.68–3.68×) | Free disk needed for this CAK | Time (est.) | Compute (est.) |
|---|---|---|---|---|---|---|
| 1 | `bakedfile80.cak` | 9,752,997,791 B (9.75 GB) | ~26–36 GB | CAK file + expanded footprint; see note | ~17 min | $0.014 |
| 2 | `bakedfile57.cak` | 12,851,758,188 B (12.85 GB) | ~34–47 GB | same | ~17 min | $0.014 |
| 3 | `bakedfile56.cak` | 12,882,660,157 B (12.88 GB) | ~35–47 GB | same | ~17 min | $0.014 |
| 4 | `bakedfile51.cak` | 12,886,159,034 B (12.89 GB) | ~35–47 GB | same | ~17 min | $0.014 |
| 5 | `bakedfile60.cak` | 12,886,739,214 B (12.89 GB) | ~35–47 GB | same | ~17 min | $0.014 |
| 6 | `bakedfile61.cak` | 12,991,547,947 B (12.99 GB) | ~35–48 GB | same | ~17 min | $0.014 |
| 7 | `bakedfile100.cak` | 21,687,134,664 B (21.69 GB) | ~58–80 GB | same | ~17 min | $0.014 |
| 8 | 15th Steam CAK | ~12 GB (number/contents not public) | ~32–44 GB (est.) | same | ~17 min (unproven) | $0.014 |
| | **Total** | **~107.94 GB stored** | **~290–396 GB if all held at once — do NOT hold them all** | | **~136 min** | **≈ $0.11** |

**Disk note — read this before starting a CAK:** the plan's recorded figure is **13–22 GB free per CAK, one at a time**. That figure matches the size of one CAK file at a time (9.75–21.69 GB) plus TOC-read working room, with the CAK deleted after the TOC read. A **full** Aurora extraction of one CAK needs the expanded footprint in the table above (up to ~80 GB for bf100) free at once. The VM lane must check free disk against the **expanded** figure before starting each CAK, not the 13–22 GB figure, unless the run is TOC-read-only for that CAK. If disk is short, extract only the needed files/folders for that CAK (or TOC-read only), then delete the CAK before the next one. Never hold all eight expanded at once (~290–396 GB).

**Order note — this order is a proposal, not a recorded cage order:** the recorded cage order in `docs/2K26-COVERAGE.md` / the runbook covers the **mod** CAKs (Rev Chamber → HIAC → TLC → WM42 / WM20 / WM30 → Colosseum → Eras → JCW → gm_construct → CleanSuds, already extracted). For the Steam unknowns the record only says "one at a time". The order above is smallest-first, with bf100 last because of the overlay rule (higher-numbered CAK wins for the same path; "100 updates 61" — so extract bf61 before bf100, and treat bf100's copy as the winner on overlap). The 15th CAK goes last because its number is unknown; if it turns out to be a patch CAK it overlays the others. Community identification first (PortIT `CakeSource.cs`) before extracting, per the execution doc.

### Steps (on the Windows host, after approval in §3)

1. Provision Azure B2s Windows (East US, pay-as-you-go, $0.0496/hr) + attached data disk sized for the install + one CAK's expanded footprint. Record the disk size and its charge. **Deallocate (not just stop) the VM when the run ends so billing stops.**
2. Get the CAK files onto the host per the approved source (§5). Confirm Oodle is present from the 2K26 install (Aurora includes no Oodle DLL).
3. In a real browser on the host, open the v1.7.5a GitHub release link from the Patreon post. If it still 404s there, the repo is private/renamed/removed — fall back to the Patreon post / author Discord (§1). **Do NOT hunt for a mirror or a cracked copy.**
4. Download **v1.7.5a** (hotfix), the standalone Aurora CAK Foundry asset. Verify the hash per §1 (v1.7.5a hash must come from the release page or the author; never use the v1.7.5 hash for the v1.7.5a file).
5. Run the standalone Foundry (no full Aurora Forge install needed). Point it at the 2K26 install so it can use the install's Oodle.
6. Extract **one CAK at a time** in the §4 order: Aurora extract → TOC-read (`tools/2k26-coverage/catcak.js`) → record the catalogue → pull only the files the lanes need → delete the CAK (and its expanded output once the needed files are copied off) → check disk → next CAK.
7. Never commit raw `.cak` files. Land catalogues + extracted files via branch → PR (CHECKPOINT.md first, no direct main pushes, no force).
8. After the last CAK: deallocate the VM, record total hours × $0.0496 + disk charge, and report the actual spend against the $2.38 ceiling.

### What this run does NOT do

- Does not buy anything, does not add a payment method, does not download paid content, does not bypass a paywall, does not start an extraction before approval.
- Does not hand-roll CAK parsing — community CAK readers only (Aurora CAK Foundry, BakeIT.Core).
- Does not touch the mod CAKs (those follow the recorded mod cage order on the same host if the owner approves that as a separate step).

---

## 5. Source conflict the owner must settle

Two owner directions point at different sources for the CAK contents:

- **Runbook route (older):** the owner's own WWE 2K26 Steam install on the Windows host supplies both the CAKs and Oodle. Install ~114 GB (SteamDB depot 3717071).
- **Owner correction, 2026-11-23 08:13 EST (newer):** do **NOT** get the files from his Steam install — that would mean starting over. Get the **already-decrypted / already-extracted files from community sources** (repos / mod sites), quicker because they are already decrypted and extracted. Free only, no paywalls, no game piracy. His Steam ownership is logged in the repos. A lane is already running (08:13 EST) to find + pull already-extracted 2K23 files (menu files first) from community sources.

This runbook costs the Windows + Aurora route as tasked. If the community already-extracted files cover the 7 unknown CAKs, the Aurora extraction shrinks to verification only (or disappears) and the host time/disk fall with it. **The approval in §3 must say which source to use.** Do not assume the Steam-install route from the runbook overrides the owner's newer correction, and do not assume the correction kills the Aurora route either — the owner decides.

---

## 6. The decision the owner must make

In the **Bannon side chat**, in his own plain words, the owner is asked to approve or decline:

1. **Run the CAK unlock on an Azure B2s Windows host** (execution-risk clearance for this run).
2. **Spend up to $2.38 of compute** (48-hour ceiling at $0.0496/hr; pure extraction ≈ $0.11, an 8-hour session $0.40, a full day $1.19) **plus the data-disk charge shown at provisioning** (read at that moment, not guessed here). This spend is **not** covered by the Oracle $300 credit and is **not** free.
3. **Source:** owner's Steam install on the host, or community already-extracted files instead (see §5).

If he approves, the run proceeds per §4 and the actual spend is reported back against the $2.38 ceiling. If he declines or picks the community-files route first, this run does not start and the Aurora download stays unverified until a real browser on a Windows host can open the GitHub release page.

---

## 7. The 16 blocked questions (streaming doc §4b) — which CAK holds each answer

**Honest scope correction:** this run (7 unknown CAKs + 15th) does **not** answer all 16. It directly answers **Q7, Q12, Q14**, and partly **Q2 and Q9**. The other 11 need bf01/bf02/bf03/bf90/bf00 work or a runtime trace on a Windows install — extraction of the 7 unknowns does not touch them. They are listed here so the owner sees what this run does and does not buy.

| # | Question | File/table that would answer it | CAK that holds it | Answered by this run? |
|---|---|---|---|---|
| Q1 | What loads at boot, and in what order? | `WWE2K26.exe` + 11 DLLs (886,473,868 B) — needs decompilation/disassembly or a runtime trace. No data file describes boot order. | None (exe/DLLs, loose) | **No** — runtime trace, not extraction |
| Q2 | Does character select load only the picked fighters, or preload the roster? What does one fighter's load cost? | `CharProfileTable.jsfb` (bf02, 14,999 records — extracted, on the VM workdir, needs a VM decode run) + `Characters/<id>/` BaseModel folders + bf51/bf80/bf61/bf100 texture catalogues | bf02 + **bf51/bf80/bf61/bf100** | **Partly** — texture CAKs are in scope; CharProfileTable decode is a separate VM job |
| Q3 | What loads at match start vs earlier (arena, fighters, referee, commentary, rules)? | `Arena/` files (3,198 files, 0 decoded) + `MatchCreatorTables.jsfb` (decoded — rules known, timing not) + runtime observation | bf01/bf03 (known CAKs) | **No** — needs bf01/bf03 decode + runtime trace |
| Q4 | Live menu: what stays resident, what loads on entering a match? (2K23 + 2K26) | `SmartMenu_Screens.jsfb` (39,560 B, catalogued, unparsed) + 2K23's equivalent menu files | bf01 + 2K23 files (menu lane) | **No** — bf01 decode + menu-lane 2K23 work |
| Q5 | What are the hide/culling rules — what gets hidden, when? | `HideCtrlData` (6.8 MB, catalogued, not extracted) | bf01 | **No** — needs bf01 Aurora extraction (separate job on the same host) |
| Q6 | Camera / frustum culling — what is drawn vs culled per camera? | `director2_wwe.iff` (1.78 MB, catalogued, not extracted) | bf01 | **No** — needs bf01 extraction + decode |
| Q7 | Does the engine stream texture mips on demand, and what are the mip-switch distances? | Hi-res texture CAKs + texture streaming tables (mips proven in format: 11 levels at 1024²; runtime behaviour unproven) | **bf51/bf80** | **Yes — in scope** (plus a runtime trace for the behaviour half) |
| Q8 | When are shaders compiled — boot, match load, or first use? | No shader files identified in any known catalogue; answer lives in exe/DLLs or an uncatalogued shader cache | None identified | **No** — exe analysis or runtime trace |
| Q9 | What are the LOD switch distances for characters, crowd, arenas? | LOD levels exist in `.mcd` (lodCount=4 characters, 6 crowd sections); distance table likely in `audience_crowd` `.jsfb` (111 files, undecoded) or engine code; crowd geometry is in the unmapped CAKs (C-5) | Unknown CAKs (crowd geometry) + bf01/bf03 (crowd/arena `.jsfb`) | **Partly** — this run may surface the crowd geometry; the distance table needs decode +/− exe analysis |
| Q10 | When is a clip bank opened — match start, moveset load, or move input? | `.clips` banks are in hand (78 banks, 25,454 entries) + `animit-coverage.json` (11,372 rows) — the *trigger* is runtime behaviour, not file data | None (banks already held) | **No** — runtime trace |
| Q11 | When does audio stream — which `.pck` bank loads for entrances, commentary, crowd, match? | `MusicList.jsfb` (64,392 B, missing) + 90 loose `.pck` banks (27.36 GB, 0 decoded) | bf01 (MusicList) + loose `.pck` | **No** — needs bf01 extraction + `.pck` decoder |
| Q12 | What does one full-quality character cost, and which CAKs does it span? | The bf51/56/57/60/61/80/100 catalogues (texture tiers bf51/bf80 hi-res, bf61/bf100 smaller — community-identified only) | **bf51/56/57/60/61/80/100** | **Yes — this is the core question this run answers** |
| Q13 | When do entrance staging, titantron videos, victory scenes load? | `EntranceListData.jsfb` / `SuperStarTronSetup.jsfb` / `VictoryListData.jsfb` (decoded — assignments known, timing not) + bf90 `.bk2` videos (219 files, 5.45 GB, 0 extracted) | bf90 (known CAK) | **No** — needs bf90 extraction + transcode + runtime observation |
| Q14 | What is in the 15th Steam CAK (~12 GB, post-v1.06)? | Unknown — number and contents not public (SteamDB depot 3717071) | **The 15th CAK itself** | **Yes — in scope** |
| Q15 | What is `streaming_install.pck` (bf00, 590,559,426 B) — what streams, in what order, what is playable first? | The `.pck` itself (never extracted) + installer manifest | bf00 | **No** — needs bf00 payload extraction |
| Q16 | How are the 3,198 `Arena/` files used at load — which tables drive arena geometry vs props vs lighting? | `Arena/` `.jsfb` tables (2,842 files, 0 decoded) + `Props/` `.mcd` geometry (4,992-file listing in hand, `.mcd` files inside bf01) | bf01/bf03 | **No** — needs bf01 extraction + `.jsfb` decode + `.mcd`→GLB |

**Tally:** directly answered by this run: Q7, Q12, Q14 (3). Partly answered: Q2, Q9 (2). Not answered by this run: Q1, Q3, Q4, Q5, Q6, Q8, Q10, Q11, Q13, Q15, Q16 (11). Of those 11, Q5, Q6, Q11, Q16 need a bf01 extraction that could ride on the same Windows host as a follow-on job once Aurora is proven working — but that is a separate approval, not folded into this run's cost.

---

## 8. Verification log (this run, 2026-11-23)

- GitHub `.../releases/tag/v1.7.5a` → HTTP 404 (`browser.open`).
- GitHub `.../releases/tag/v1.7.5` → HTTP 404 (`browser.open`).
- Patreon CAK Foundry v1.7.5 post → LIVE, fetched 2026-11-23 13:20 UTC; SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748` confirmed.
- Patreon v1.7.5a hotfix post → LIVE, fetched 2026-11-23 13:20 UTC; no v1.7.5a SHA-256 on the post.
- Azure B2s Windows $0.0496/hr → verified via five secondary sources citing Microsoft's Retail Prices API (apps4rent, azurehub, lucidity.cloud, economize.cloud, devzero.io); Microsoft's own pricing page not readable as text.
- Oracle $300 credit → records only: unverified, unspent, $0 spent; checkable only by account-holder console sign-in (not attempted).
- Execution-risk hold → still in force; no clearance record found in workspace or memory.
- No repo writes, no pushes, no merges, no purchases made in this lane.
