# Bannon — Unblock EVERYTHING: industry-standard / commercial-source unblock per blocker

Date: 2026-11-22. Owner instruction: "Everything that's blocked, find a way to get it unblocked. Find the top level industry standard or commercial source way to get it unblocked."
Coordinator verification today: VM `http://132.145.194.139/bannon/BANNON_v150.html` → HTTP 200, 5,614,597 B (re-verified by coordinator and by clusters A and B). `gh` installed, not logged in. No `oci` / `wine` / `gltf-transform` pre-installed in this sandbox.
Lane records: [bannon-unblock-cluster-a-access-repo.md](sandbox://workspace/bannon-unblock-cluster-a-access-repo.md) · [bannon-unblock-cluster-b-extraction.md](sandbox://workspace/bannon-unblock-cluster-b-extraction.md) · [bannon-unblock-cluster-c-content.md](sandbox://workspace/bannon-unblock-cluster-c-content.md)
**$0 spent in this run. Nothing bought, no credentials created, no paywall bypassed, no merges/force-pushes, no mod-pack executables run.**

## Headline: several "blocked" items were already resolved

| Item | Status now |
|---|---|
| PR #391 rings wiring | **MERGED 2026-11-22 22:23:35Z, commit `39413de`** — new web-upgrade head, not `2ce41ce0` |
| PR #389 rings (duplicate) | **CLOSED unmerged 22:24:42Z** (dirty, superseded by #391) |
| Oracle VM | **UP, no restore needed** — HTTP 200, build current (Last-Modified 2026-11-22 16:49:46 GMT) |
| OTTR .txt files | **RESOLVED, already on disk** — `~/workspace/bannon-ottr-txt/`, 18 TXTs, 4.2 MB, 41,876 lines; **62 distinct `Match:` headings** (75 raw incl. duplicates) — exceeds the ≥34 floor; Book 7 exists (259 lines); no standalone preface file; Book 1 in 3 near-duplicate files |
| ERAS 2K26 | **COMPLETE** — now 1,588,452,459 B (was 533 MB truncated); `unrar lb` lists 28 entries; extracted copy at `bannon-mods/extracted/eras-2k26-b4g/` |
| 2K19 texture embed | **DONE** (cluster B re-parse: 729/775 meshes textured in `glb-arena-textured/`, 46 unmapped got documented fallback textures, renders in `renders-2k19/`). Earlier report said 781/866 meshes — **denominator discrepancy, flag for spot-check, do not quote either as final.** Remaining: 46 unmapped meshes need a VM re-harvest or fallback decision; spot-check whether normal/emissive maps made it into the 8 arena GLBs (only base-colour confirmed in the rings lane). Stop listing this as blocked. |
| Voiceover/TTS + music picks | **Already landed, licences re-verified** (see §C3) |
| OG Elimination Chamber | **CONFIRMED DEAD, replacement in hand** — Rev Arenas Free Pack #1 includes Elimination Chamber 2026 (532 MB .cak) |

## A. Access / repo / build

### A1. Oracle VM access (OCI)
- **Verified:** VM UP (see above); HTTPS fails, HTTP only. No `oci` CLI, no `~/.oci`, no VM SSH key/known-hosts in sandbox. SSH from this sandbox is **blocked by the sandbox egress proxy** (reset by 198.19.0.1:3128), not necessarily by the VM.
- **Industry-standard unblock:** OCI Console → Compute → Instances → Actions → Start (docs.oracle.com); `pip install oci-cli` (wheel 3.96.3 verified downloadable) + `oci setup config` with an API key from User Settings → API Keys; SSH via **OCI Bastion (free)** or direct SSH / serial console.
- **Cost:** $0 (Always Free). **$300 credit: unverified, unspent, $0 spent.**
- **Owner action:** run VM-side work from the machine holding the VM key, or create an API key / share the key via Secure Vault — never in chat. Sandbox SSH alone cannot unblock this sandbox.

### A2. Git auth (`gh` not logged in)
- **Verified:** `gh` 2.102.0 installed, not logged in; GitHub connector connected as `mhvnsnt` (id 197314870) — proves identity but cannot run git/rebase or push binaries.
- **Industry-standard unblock:** fine-grained PAT (Settings → Developer settings → Fine-grained tokens; repo `Bannon` only; Contents + Pull requests read/write; 90-day expiry) + `gh auth login --with-token && gh auth setup-git`. Classic fallback scopes: `repo` + `workflow`. Deploy key is the least-privilege git-only alternative.
- **Cost:** $0. **Owner action:** create the PAT in the browser (no API can mint one) on the VM/owner machine. (A GitHub sign-in browser task is still waiting on the user.)

### A3. Merge queue / PR conflicts
- **Verified:** 27 open PRs; #387 open, mergeable_state **unknown** (not "clean"), 18+/2-, 2 files — closest to mergeable; #388 unknown, 47,714+; #198 unknown, 6,737+/1,309-; #148/#147/#130 stacked on non-web-upgrade bases (`muse/k2-2k-move-study`, `muse/w5-northstars-wiring`).
- **Industry-standard unblock:** GitHub's **native merge queue is NOT available** — private repo under a personal account (needs Enterprise Cloud org). Use the manual ordered queue (#387 → #388 → #198 → #148 → #130 → #147, Mars review each) or **Mergify free (≤5 users)** / Trunk free as a $0 third-party queue. Conflicts: PR-page Update branch / Update-with-rebase, or local `git rebase origin/muse/web-upgrade` + `push --force-with-lease` (never bare `--force`). `.gitattributes` already has the `merge=union` fix for the log file.
- **Cost:** $0. **Owner action:** Mars review of each queue PR; the queue order above.

### A4. A3 append + phone_play census
- **Verified:** exact commands recovered verbatim from `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md` (PR #394 branch): checkout web-upgrade → A1 Tier-0 bf02 decodes → A3 on branch `muse/append-2k26-bricks` (CHECKPOINT first, 3 scripts in order, grep-count + harness gates, PR vs web-upgrade) → `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html` (baseline 617,185 tris / 77 skinned / 75 shader programs).
- **Gap found:** the 3 A3 script names are **not in the repo** (live only in workspace run sheets) — must be supplied, not guessed.
- **Cost:** $0. **Owner action:** a VM run + those 3 script names.

### A5. GLB / binary git pushes
- **Verified:** no LFS configured (`.gitattributes` has only `merge=union`); 7 ring GLBs ~1.2 MB with exact `cp`/`git add`/commit/push commands in #389's body — but **#389's branch is closed, so the commands must be re-targeted** to a fresh branch off head `39413de`.
- **Industry-standard unblock:** plain git for the small GLBs (rings ~1.2 MB, weapons 24.5 MB) — under GitHub's 100 MB/file block; **Git LFS** (free: 10 GiB storage/bandwidth, 2 GB/file) only if versioned large binaries are wanted (`apt install git-lfs`, `git lfs track "*.glb"`); **GitHub Releases** (2 GB/file) for distribution. **TNA 3.5 GB rar (#382) must NOT go through git** — Release-split or VM-hosted.
- **Cost:** $0. **Owner action:** confirm TNA route + Face Club textured-GLB overwrite.

### A6. Hidden systems 16× score-0 / 12× score-1 → score 2
- **Verified** in `HIDDEN_SYSTEMS_CATALOGUE.md` (PR #394 branch, 87 KB): A1 Tier-0 bf02 (+5 systems to 2), A3 = 30 MyGM tables decode; "merged ≠ live is the biggest blocker." Same VM runbook as A4; Aurora CAK Foundry for `.cak`, `unrar` first for RARv5, never extract to `/tmp`.
- **Cost:** $0. **Owner action:** the A4 VM run.

### A7. web-upgrade → main sync + deploy
- Standard flow: sync PR (or merge) web-upgrade → main after append + census pass, then `tools/hosting/build_deploy_tree.py` + `deploy.sh` to `/var/www/bannon/`, re-census live. **Cost $0. Owner action:** Mars review of the sync PR.

## B. Game-file extraction / conversion

### B1. .cak extraction (7× FDIR + 1× RVFREE01) — still blocked, new fact
- **Verified today:** all 8 headers re-read (FDIR `09 09 00 81`, Rev `RVFREE01 01 00 00 00 60…`), payload entropy ≈7.95 bits/byte, only legible string is the `Created Using ArenaFX addon` tag. No Linux-side listing possible. 8 packs already extracted to `~/workspace/bannon-cak-extracted/` (1.3 GB); 16 `.arenaprofile` files registered/parsed.
- **Industry-standard unblock:** **Aurora CAK Foundry v1.7.5** (free, Patreon post; needs owner's 2K26 install for Oodle — game is 142 GB per SteamDB). QuickBMS (v0.12.0, free/GPL, 2,900+ formats) is **not** a substitute — no FDIR/RVFREE01 BMS script exists.
- **New blocker: the official GitHub release URL returns HTTP 404 today** (verified by fetch). Patreon post: https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678, SHA-256 `9616EFF6…` (per post, unverified — no file in hand). Discord: `discord.gg/pBuHF4mugQ`.
- **Windows host (verified pricing):** Azure **B2s Windows $0.0496/hr (~$36/mo if left on; a few dollars for a weekend)**, B2ms $0.0912/hr, B4ms $0.182/hr. **"Oracle Always Free Windows" does not exist** — A1 ARM has no Windows image; Windows licence on Oracle is $0.092/OCPU-hr ($67.16/mo/OCPU). Wine 9.0 is in Ubuntu repos but uninstalled/unproven — do not make it the plan.
- **Owner action:** fetch Aurora from Patreon/Discord + verify SHA; provide a Windows host + 2K26 install (or its Oodle DLL) — Azure B2s or $300 Oracle credit.

### B2. .mcd → GLB (796 props, bakedfile01 on VM)
- **Verified:** `tools/mcd2glb/mcd.py` + `mcd2glb.py` + `mcd2glb_dup.py` all compile today; 0 `.mcd` files locally (re-confirmed); 823 entries/809 props in `bakedfile01` listing; 10 unconverted variant blobs already in local mod zips. VM is UP but this sandbox has **no SSH path**.
- **Industry-standard unblock:** logistical, not a tool gap — run the converter **on the VM** (fastest) or pull the `.mcd`s down; use `mcd2glb_dup.py` (stock tool silently drops dup-named meshes — it dropped the casket's 45k-tri main mesh).
- **Owner action:** provide VM SSH access or have the VM agent run the conversion and return GLBs.

### B3. Decimation — UNBLOCKED, proven today
- glTF-Transform **4.5.1** (free, Apache-2.0; `simplify` = meshoptimizer, MIT) installed via npm and tested on copies. Blender **5.0.1** headless Decimate also verified.
- **4412 door: 146,073 → 29,751 tris (−80%), 6.85 → 1.62 MB** via `weld` → `simplify --ratio 0.10 --error 0.01`. Adopt as default recipe (weld first — it halved 0046's file at identical tri count).
- **0046 cone: meshoptimizer stalls at ~109k tris** regardless of ratio/error (error-limited dense detail); **Blender Decimate ratio 0.2 → 70,719 tris, 2.70 MB**, skin preserved. Needs an eyeball check before shipping.
- **Correction: Simplygon's free <$100k tier was discontinued 2024-03-31** (now ~$5,350–$30k/yr) — use **InstaLOD Pioneer (free, <$100k revenue/funding, attribution, Win/macOS/Linux)** as the commercial-grade fallback instead. Pip `meshoptimizer` has no wheel — don't chase it.
- **Owner action:** none to unblock; only confirm a tri budget per prop (proposed ≤~30k/weapon, not yet an owner decision).

### B4. TNA PHM (12 of 14 files left) — a rerun, not research
- 14 PHM files local (7 level + 7 turnbuckle); only ORLANDO decoded → `tna_sixsided_ring.glb` 1,482 tris (re-parsed today). Builder `work/build_tna_ring.py` exists; Ghidra MIPS64 ELF work already done. Unblock = run the ORLANDO pattern across the other 6 venues. **Owner action: none.**

### B5. Face Club GS part-1 decoder — more built than the brief said
- `faceclub_arena.glb` re-parsed: 7,719 tris, 384 textured, 7,335 vertex-colour-only — matches brief. But `work/gs/` already has `parse_uploads.py` (GIF BITBLTBUF/TRX replay), `uploads.json` (full upload list), and two swizzle solvers. Still missing: replay into GS memory, unswizzle PSMCT32/PSMT8/PSMT4, CLUTs, PNG output + wiring. Reference implementation: **PCSX2 `GSLocalMemory`** (free, GPL). **Owner action: none.**

### B6. .dds → WebP — proven today
- Pillow 10.2.0 opened a 699 KB DDS (1024²) and wrote 127 KB WebP (−81%). 241 `.dds` in workspace. texconv (Microsoft, MIT, Windows) / AMD Compressonator (MIT, cross-platform) are the standard alternatives. **Owner action: none.**

### B7. Havok .hkt → Rapier — no files
- 0 `.hkt`/`.hkx` in workspace; no verified off-the-shelf converter exists (route would be Havok SDK/`hkxcmd`, commercial, then custom Rapier mapping). Nothing to execute; don't promise it until a real `.hkt` is in hand.

### B8. Tier 0 / Sdb re-runs
- **Already done on main** (per everything-wired-100): A1 Tier 0 decodes done 2026-11-20 (`docs/2K26-PULL-TIERS.md`, all 8 bf02 files); Sdb decode done 2026-11-21 (`docs/2K26-SDB-DECODED.md`, PR #227, AuroraForge 2.2.25, 714,104 strings). What remains is wiring (A4/A6), not re-decoding. Re-running here is impossible (inputs on VM) **and unnecessary**.

## C. Content acquisition / media

### C1. OTTR .txt — RESOLVED (see headline)
- Unblock was a git-authed checkout / GitHub API read of the private repo (404 unauthenticated is expected, not a blocker). Already executed via `bannon-ottr-txt-download.py`. **Cost $0. Owner action: none** for acquisition; remaining work is curating the 62 headings into the final chapter list.

### C2. WWE 2K22–25 Showcase files — Steam purchase, but 2K22–24 are delisted
- **Verified today:** 2K22 delisted (servers Jan 2024) — Steam keys only via resellers at ~$422–$1,210 scarcity prices, Xbox ~$22; 2K23 delisted ~Nov 1, 2024 (servers Jan 6, 2025); 2K24 delisted Feb 1–2, 2026 (servers Mar 31, 2026); **2K25 still on Steam, $59.99** Standard ($99.99 Deadman, $129.99 Bloodline), end-of-service scheduled Mar 2027; 2K26 $69.99, on sale $44.99.
- **Cost:** 2K25 $59.99. **Owner action:** buy 2K25 before its ~early-2027 delisting; do NOT pay $400+ reseller keys for 2K22–24 — physical copies or skip (books' 62 headings already exceed any single 2K Showcase). No purchase made.

### C3. Voiceover / TTS + music — picks already landed, licences re-verified today
- Kokoro-82M Apache 2.0 ($0, unlimited); Qwen3-TTS Apache 2.0 ($0); Gemini Flash TTS free tier tightened to 10 requests/day; ElevenLabs Free 10k credits/mo non-commercial, commercial from Starter **$6/mo**; ACE-Step 1.5 MIT; Stable Audio Community Licence <$1M + registration/credit; MusicGen/Suno-free/Udio rejected.
- **New finding: Piper's licence changed — rhasspy/piper is archived (was MIT); development is now OHF-Voice/piper1-gpl, GPL-3.0-or-later — do not treat Piper as MIT.**
- **Cost:** $0 to start. **Owner action:** none; optional ElevenLabs Starter $6/mo later.

### C4. BK2 / Bink 2 — tool verified live; licence is quote-only; Bannon ships MP4
- **Verified today:** download page opened live (radgametools.com/bnkdown.htm, crawled 22:24 UTC) — **RAD Video Tools 2026.11** (Nov 1, 2026, 1.2–1.4 MB). FAQ verbatim: non-commercial distribution free with RAD player credit; *"in no case can you use our Bink encoder for any commercial use without a license."* Price unpublished — quote via sales.htm / email / **425.893.4300**; per-product/per-site flat fees. FFmpeg still cannot decode Bink 2.
- **Cost:** $0 to download/encode for study. **Owner action:** none now; RAD quote only if a native/UE build ever ships BK2s.

### C5. Sketchfab MMA Octagon — model + licence verified live; download needs a free account
- **Verified today (page opened live):** "MMA Octagon" by wesamtufail, https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588 — **CC Attribution, 3.7k tris, 1.9k verts**, 2,950 downloads, published Jul 29, 2023.
- **Industry-standard unblock:** free Sketchfab account → Download API (`GET /v3/models/{uid}/download`, OAuth Bearer; free account suffices; new accounts use Epic Games auth since Dec 11, 2025) or page download button.
- **Cost:** $0 + CC-BY attribution. **Owner action:** free Sketchfab/Epic account + API token, or delegate to a browser lane with the login (generic subagents can't sign in). No download executed — needs auth; no workaround attempted.

### C6. ERAS / OG Chamber / DUST / Mega packs
- **ERAS 2K26 — COMPLETE** (see headline). $0, no action.
- **OG Elimination Chamber — CONFIRMED DEAD** (1,652 B Drive 404 HTML, re-checked today); replacement already in hand: Rev Arenas Free Pack #1 includes Elimination Chamber 2026. $0, no action.
- **DUST Weapons Pack — FREE post verified** (patreon.com/smashz/posts/dust-weapons-wwe-161366364, $0, Unreal Table / Dominik's Hammer / Flash Grenade / Attitude Era Ladder). Correction: the mods lane's PAID-LIST-ONLY label for DUST is stale. Remaining step is a **free Patreon account sign-in** for the attachment — owner action or browser-lane delegation.
- **Mega packs — client installed in this lane:** downloaded official Ubuntu 24.04 `.deb` from mega.nz/cmd and installed **MEGA CMD 2.7.1** (`mega-cmd`/`mega-get` present, `mega-get --help` confirmed public-link downloads). Queued folder keys on file (gm_construct `rnYiERZL`, JCW `kgthxKSD`, Chair Variants `XrARhAhL`, Tribute `onl2FJbL`/`ZmMx3JLa`, etc.) but full `mega.nz/folder/<id>#<key>` URLs still needed from PWM listings — next step is a browser lane to fetch them, then `mega-get`. $0, no owner action for the client.

### C7. 2K19 texture embed "safeguard hold"
- No "safeguard" text exists in `bannon-100-a1-sdb-textures.md` or the 2K19 hunt doc; the file marks the embed **DONE**. Treat as already done (see headline, with the count discrepancy flagged).

## Consolidated owner-action checklist (the only things that actually need the owner)

1. **VM SSH / PAT** — create a fine-grained PAT in the browser (or share the VM key via Secure Vault, never in chat) so a git-authed machine can run the A3 append, census, and binary pushes. $0.
2. **3 A3 script names** — the three append scripts are not in the repo; supply them (or point to the workspace run sheet that names them). $0.
3. **Aurora binary** — fetch from Patreon/Discord (GitHub release 404s), verify SHA `9616EFF6…`. $0.
4. **Windows host + 2K26 install for Aurora** — Azure B2s Windows $0.0496/hr (a few dollars for a weekend) is the recommended route; $300 Oracle credit is an alternative, but Oracle has no Always Free Windows image. Do NOT buy 2K26 again if the owner already owns it on Steam/PC.
5. **2K25 on Steam, $59.99** — buy before its ~early-2027 delisting if 2K25 Showcase files are wanted; skip 2K22–24 reseller keys ($422–$1,210).
6. **Sketchfab/Epic free account + API token** (or browser-lane delegation) for the MMA Octagon; **free Patreon sign-in** for the DUST pack. $0.
7. **Mars review** of the merge queue (#387 → #388 → #198 → #148 → #130 → #147) and of the web-upgrade→main sync PR. (Note: #391 is already merged, #389 already closed — do not re-ask those.)
8. **Decisions, not purchases:** TNA 3.5 GB hosting route (Release-split vs VM-hosted, not git); Face Club textured-GLB overwrite confirmation; per-prop tri budget (proposed ≤~30k/weapon).

## What is still genuinely blocked (after all of the above)

- **.cak internals** — until Aurora runs on Windows with a 2K26 install (items 3–4 above). No Linux tool can list FDIR/RVFREE01 payloads.
- **796 .mcd → GLB batch** — until a VM SSH path exists (item 1). Converter, decimation, and .dds→WebP are all proven and ready.
- **A3 append / census / binary pushes / hidden-systems score 2** — until a git-authed machine + the 3 script names (items 1–2).
- **2K22–24 Showcase files** — delisted; only via physical copies or skipping (item 5).
- **Sketchfab Octagon + DUST attachments** — until a free account sign-in (item 6).
- **BK2 commercial shipping** — quote-only licence from RAD/Epic; web build does not need it.

## Caveats
- `/tmp` is a 512 MB tmpfs — it filled to 100% mid-test in cluster B; do not use `/tmp` for GLB work.
- Cluster B's Blender 0046 output contains a stray 16-tri Icosphere from factory settings — delete default objects before import in the production script.
- Aurora SHA and Azure/Oracle prices are as retrieved 2026-11-22; re-confirm before spending.
- Cluster A recorded one failed exec (exit 1) in its lane; its findings were still delivered in full — treat the VM/merge-queue numbers above as verified by its other checks, not by that one call.
