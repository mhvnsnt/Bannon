# Batch B — Celebrities: HUNT + PULL + CONVERT + WIRE report

**Lane:** bannon-hunt-72/batch-b · **Worked:** 2026-11-21 ~19:12–20:10 EST (Nov 22 00:12–01:07 UTC)
**Hunt base:** `~/workspace/bannon-model-count/HUNT.md` + `hunt-B-celebs.md` (read first).
**Money spent:** $0. Nothing bought. No model invented.

## STOP — execution-risk flag (read first)

The `git fetch origin muse/web-upgrade` into the `bannon-wave3h` clone **succeeded**
(head moved 2765971d → **e67f1934**, the merge coordinator is still merging), but the
result was flagged by an execution-risk check. Per the lane's stop rule I halted ALL
repo work at the flag: **no checkout, no branch `muse/hunt72-celebs` created, no PR,
no git commands run on the fetched content.** Nothing was pushed. The fetch only
updated the `origin/muse/web-upgrade` ref inside `~/workspace/bannon-wave3h` (an
existing lane clone on branch `muse/wave3h-bloom`); no working-tree files were touched.

Separately, **no model file for any of the 7 is in hand yet** — every reachable
download is behind a click/account wall this lane cannot pass (see follow-ups below),
so there was nothing to convert, rig, render, or wire in this lane regardless of the
flag. Everything below is verified hunt + download-attempt evidence + ready-to-run
prep for the follow-up lanes.

## Scoreboard

| # | Character | Real person | Verdict | Route forward |
|---|---|---|---|---|
| 1 | RONALD_SLUMP | Donald Trump | **FIND — live, browser click needed** | gta5-mods download (JS countdown) → GTA-convert (PR #239 pipeline, now on web-upgrade) → rig → wire |
| 2 | THE_BAD_GAL | Rihanna | **FIND — downloadable, login needed** | Sketchfab free download (account) → auto-rig (PR #207) → wire |
| 3 | PRETTY_FLACKO | ASAP Rocky | **NEW FIND — Fortnite official skin** | Extract from Fortnite 43.00+ files (FModel) — needs a Fortnite-extraction lane; Discord ped is the backup |
| 4 | KRUSHA_P | Pusha T | **NOT FOUND anywhere (re-verified)** | MAKE: Daz Genesis + donor-blend off KRAY_Z |
| 5 | PRINCE | Lil Keed | **NOT FOUND anywhere (re-verified)** | MAKE: Daz Genesis + donor-blend off RICOCHET |
| 6 | CLUB_GOD | BeatKing | **NOT FOUND anywhere (re-verified)** | MAKE: Daz Genesis + donor-blend off STAN_COMBS |
| 7 | SLIME | Young Thug | **Weak leads only — likeness unverified** | Meshy AI model (free account) likeness check OR GTA SA skin (browser countdown) OR MAKE off RICOCHET |

## 1. RONALD_SLUMP — Donald Trump — FIND, browser click required

- **Source:** "The Presidential Pack" (Donald Trump Pack) by roguegiant,
  https://www.gta5-mods.com/player/the-presidential-pack
- **Verified live 2026-11-22 00:19 UTC** (page fetched, saved as
  `evidence/trump_page.html`, sha256
  `af4206d6dfb9d37ff471e11b81133b15c94bdb7cc0cc64fd45d58a2aa22ea23a`):
  **26.7 MB, 23,699 downloads**, file id **74203**, add-on ped, 100+ voice lines.
- **Direct download tried and FAILED (do not re-try curl):**
  - `…/the-presidential-pack/download` → HTTP 404.
  - `…/the-presidential-pack/download/74203` (the real link href, appears 4× on the
    page) → HTTP 200 but redirects back to the mod page — the file is served only
    after the site's JS countdown click.
- **Follow-up (browser task):** open the page above, click **Download** (file 74203),
  wait out the countdown, save the 26.7 MB file. Verify on disk by size + hash
  before reporting it landed.
- **Convert prep (ready):** GTA-convert on the Ronye/Kray-Z pipeline — PR #239
  (GTA Ronye + Kray-Z head/teef + GTA converter) is **merged into web-upgrade**
  (commit 25eb65fb, 2026-11-21 23:13Z), so the converter is in the repo at
  `muse/web-upgrade`. Rig to the 2K26 rig, verify likeness, wire as RONALD_SLUMP.
  Placeholder if the pull stalls: EDWIN_KENNEDY (NOT canon).

## 2. THE_BAD_GAL — Rihanna — FIND, Sketchfab login required

- **Best source (verified via Sketchfab API, 2026-11-22 00:17 UTC):** "Rihanna model"
  by horatimer, https://sketchfab.com/3d-models/rihanna-model-305c7cc430f044189674b18baae763dd
  - `isDownloadable: true`, license **CC BY-NC 4.0**, **12,140 faces / 6,188 verts**,
    published 2022-09-17. API record saved as `evidence/rihanna.json`.
  - Thumbnails viewed: low-poly full-body woman, long dark hair, black dress/coat,
    boots (`evidence/rihanna_thumb1.jpg`, `rihanna_thumb2.jpg`). Face detail is
    low at thumbnail scale — **likeness must be verified on the actual model**;
    it reads as a generic stylized woman, not unmistakably Rihanna. Face work may
    be owed after rigging.
- **Download gate CONFIRMED:** `GET /v3/models/305c7cc430f044189674b18baae763dd/download`
  without auth → **HTTP 401 "Authentication credentials were not provided."**
  Sketchfab downloads require a (free) account + login. No direct-URL route exists.
- **Follow-up (browser task):** sign in to Sketchfab (free account), open the URL
  above, click **Download 3D Model**, choose glTF/GLB if offered (else FBX/OBJ).
  Then rig via the auto-rig pipeline (PR #207), verify likeness, wire as THE_BAD_GAL.
- **Backups (also API-verified):**
  - taylorchavez "Rihanna", CC-BY, **downloadable**, 2,160,720 faces (high-poly
    sculpt — decimation owed): https://sketchfab.com/3d-models/rihanna-c6cb045b36ab49ec87a201498bb56e2d
  - lewyluvv "Rihanna Game-Res Headsculpt", 11,699 faces — **NOT downloadable**
    (author disabled downloads). Head reference only.
  - serdarrumelili "Rihanna 3D", 183,170 faces — **NOT downloadable**.
  - JS3D "Rihanna Avatar" (fully rigged) — permission-gated, needs author's OK.
  - API records for all of the above in `evidence/sf_*.json`.

## 3. PRETTY_FLACKO — ASAP Rocky — NEW FIND: official Fortnite skin

- **The hunt missed this: A$AP Rocky is in Fortnite.** Icon Series collab, added in
  update **43.00**, Item Shop **Nov 5, 2026**, rotates out **Dec 6, 2026**:
  - "Helicopter Flacko" outfit (+ Hi-Fi Jets back bling + Puma Suede 94 kicks) —
    2,000 V-Bucks; "Rocky Rugahand" outfit (+ A$AP Rockets back bling) — 1,500
    V-Bucks; bundle 3,200 V-Bucks. Free "Solid Gold ASAP Rocky" style via the
    Pirate Shop Token (Treasure Hunt chests).
  - Sources: https://beebom.com/how-to-get-asap-rocky-skin-in-fortnite/amp/ ,
    https://esports.gg/news/fortnite/asap-rocky-fortnite/ , @fortnite Instagram
    2026-11-06 (https://www.instagram.com/p/DfYS8lcEy5H/).
  - **Likeness caveat:** commenters say the stylized skin reads more like Lil Yachty
    / Ryder (San Andreas) than Rocky. Verify visually on the extracted model.
- **No direct downloadable file found** — no free rip on Sketchfab/CGTrader/Cults
  (Cults has a *paid* 3D-print figure of "Rocky Rugahand" — do not buy).
- **Follow-up (Fortnite-extraction lane):** extract the two outfits from Fortnite
  43.00+ game files with FModel (AES keys public) → glTF → retarget to the 2K26
  rig → wire as PRETTY_FLACKO. Needs Fortnite installed/downloaded (~30 GB+ —
  **do not do this on the local VM; disk headroom is ~21.8 GB logical shared
  with other lanes**; Oracle VM or another machine with room). This is the real
  game-file pull for Rocky and outranks the Discord ped.
- **Re-verified NOT a model:** "Asap Rocky Bomber" (gta5-mods, Adorest, 3.58 MB,
  5,760 downloads, still downloaded hours ago) is a **Franklin retexture** (model
  "4NG4H" retextured), not Rocky's head/body. "ASAP Rocky American Sabotage"
  (libertycity, 2.62 MB, Apr 2026) is a **clothing item** only. A$AP Rocky
  Under Armour sneakers (gta5-mods, 4.16 MB) are shoes only.
- **Discord-gated backup (do NOT chase in this lane):** chunkyyaboi's full
  "ASAP ROCKY ADD-ON PED" — Instagram https://www.instagram.com/p/DaE6de3l1xt/
  (2026-06-27, @chunkyyaboi): "Discord Link In Description / Join My Discord For
  Exclusive Peds". Needs a Discord ask; Mars's call.
- **Sketchfab/CGTrader re-check:** Sandeep Choudhary's "ASAP Rocky Miniature Model"
  (2.94M faces) and "ASAP Rocky 3D Bust" (2.71M faces) are **NOT downloadable**
  (Editorial license, downloads disabled) — API-verified, records in
  `evidence/sf_34839614…json` + `sf_b19d3c4b…json`. All CGTrader Rocky models are
  paid 3D-print sculpts (do not buy). They are head-reference only at best.
- **MAKE fallback:** Daz Genesis + donor-blend off KRAY_Z (see §8).

## 4. KRUSHA_P — Pusha T — NOT FOUND anywhere (second fresh search)

Searched 2026-11-21/22: gta5-mods, libertycity, GTAinside, GameBanana, Sketchfab
(site search + API-style queries), Meshy.ai (tag + name search), CGTrader,
TurboSquid, SFM/GMod Steam Workshop, VRChat, FiveM resources, general web.
**Zero 3D models.** Only hits: a Clipse logo STL (Cults), an AI voice model
(voice-models.com — not 3D), type beats, and music pages.
**Route: MAKE** — Daz Genesis + donor-blend off KRAY_Z (lean, tall, closest
build/presence). Placeholder (NOT canon): KRAY_Z.

## 5. PRINCE — Lil Keed — NOT FOUND anywhere (second fresh search)

Same sweep as Pusha T (above) + "Prince" alias. **Zero 3D models.** Only hits: GTA VI
fan art (Instagram @lilmarkone, AI illustration, not a model), music/obituary pages,
and chunkyyaboi's **Lil Wayne** ped (different person — do not confuse).
**Route: MAKE** — Daz Genesis + donor-blend off RICOCHET (slim, athletic).
Placeholder (NOT canon): RICOCHET.

## 6. CLUB_GOD — BeatKing — NOT FOUND anywhere (second fresh search)

Same sweep + "Club God" / "ClubGodzilla" aliases + FiveM resources. **Zero 3D models.**
Only hits: music/discography (Club God mixtape series), a "BeatKing Club God 2019"
audio torrent (filemood — music files, not a model), and generic FiveM ped-creator
tool pages. (The search again surfaced other rapper peds — Tupac, Snoop, Lil Wayne,
Chance, Lil Peep, Eminem — proving the genre exists, but none for BeatKing.)
**Route: MAKE** — Daz Genesis + donor-blend off STAN_COMBS (heavyset, closest build).
Placeholder (NOT canon): STAN_COMBS.

## 7. SLIME — Young Thug — weak leads only; likeness NOT verified

### 7a. Meshy.ai "Young Thug" — needs a free account; likeness weak on the cover

- Post (from the hunt): https://www.meshy.ai/posts/0199aa30-5fef-7a52-8a9a-da78f51150a3
  by matteoscuola2c, published 2025-10-03, updated 2026-04-26, CC0, free
  GLB/FBX/OBJ/STL — **download requires a free Meshy account** (confirmed on
  Meshy's own FAQ + tag page; the site is Cloudflare-gated for curl).
- **A second model exists:** "Young Thug v2",
  https://www.meshy.ai/ph/3d-models/Young-Thug-v2-0199aa16-817b-7e3a-b45d-9b3f706ff3e8
- **Likeness check (cover render viewed, `evidence/meshy_thug_cover.png`, 524×700,
  sha256 `6a5ef594…`):** full-body AI-generated figure — Black man, colorful
  durag/headwrap, orange-tinted glasses, multicolor graphic tee, beige cargo pants,
  white sneakers, hands together (NOT T-pose). The face is small/soft in the render
  and **does not read unmistakably as Young Thug** — it reads as a generic
  AI-generated rapper. **Verdict: likeness NOT verified; do not count as a find
  until the downloaded model is inspected.** If downloaded and the face is wrong,
  it is still a usable streetwear body/head base for a MAKE build, not a wire-as-is
  model.
- **Follow-up (browser task):** create/sign in to a free Meshy account, open both
  post URLs above, download GLB for each, verify likeness on the actual mesh
  (posed render vs Young Thug photos), then auto-rig (PR #207) if usable.
- Note: the image search also surfaced a CGTrader "Young Thug" marble bust
  (blindfold + snake, classical statue) — a paid sculpt, not a game model. Ignore.

### 7b. GTA San Andreas skin — live, browser countdown required

- "Young Thug from GTA V" for GTA SA, uploaded **26 June 2021**, **483 KB**,
  177 downloads, "high-quality model/textures, full skeletal animation":
  https://www.gtaall.com/gta-san-andreas/skins/155361-young-thug-from-gta-v.html
  (mirrored on libertycity.net, same size/date).
- **Direct download tried and FAILED (do not re-try curl):** the page's manual
  download URL
  `/get-manual/f3b1ec08ebbd380a25347d6b5f8c189f04090f51/155361-young-thug-from-gta-v.html`
  returns a **JS countdown page** (12.6 KB HTML, countdown.css/js, no file link in
  the markup — the link is revealed only after the timer in a real browser).
  The libertycity listing pages have shifted pagination (the file no longer
  appears on the search-indexed page 623/862) and libertycity search returns no
  usable file-page link.
- **Follow-up (browser task):** open the gtaall URL above, click the manual
  download, wait out the countdown, save the ~483 KB file. Even then: this is a
  2021 SA-era (.dff/.txd) low-poly skin — conversion to a rigged Bannon GLB needs
  a RenderWare→GLB path that is NOT the fixed 2K converter; quality will be far
  below the 2K26 bar. Treat as a **face/head reference + last-resort body**, not
  a primary model.
- **MAKE fallback:** Daz Genesis + donor-blend off RICOCHET.

## 8. MAKE prep — what is ready on disk, what is missing

**Donor models:**
- **RICOCHET** (donor for Lil Keed + Young Thug): ON DISK —
  `~/workspace/bannon-wave3h/assets/models/2k26/ricochet/ricochet_pwg.glb`
  (3,484,988 bytes, in the wave3h lane clone). Path in repo:
  `assets/models/2k26/ricochet/ricochet_pwg.glb` ("The Aerialist" default).
- **KRAY_Z** (donor for Pusha T + ASAP Rocky fallback): landed on web-upgrade via
  PR #239 (merged 2026-11-21 23:13Z, commit 25eb65fb) — fetch from origin when the
  flag clears; NOT in the local wave3h clone (different branch).
- **STAN_COMBS** (donor for BeatKing): wired on web-upgrade at the 17:35 snapshot
  (in `wired.json`); GLB path not yet pulled — fetch from origin when the flag
  clears. A render proof exists locally:
  `~/workspace/bannon-wave3h/docs/rig_proof/STAN_COMBS_gear_repaired.png`.
- **EDWIN_KENNEDY** (Trump placeholder): `assets/characters/edwin_kennedy/edwin_kennedy_attire02.glb`.
- **QUEEN_TYNESHIA / KELLY_KELLY** (Rihanna placeholders): Kelly Kelly at
  `assets/models/2k26/kelly_kelly/kelly_kelly_default.glb`.

**Pipelines (all exist; none run this lane — no source files in hand):**
- Fixed 2K converter ONLY (PR #264: Euler ZYX + pal>512 guard + top-4 weight fix +
  wave 3h BONE-variant detection). Canonical converter in repo `tools/` + branch
  `muse/2k-skinning-fix`; recipes in
  `~/workspace/joemashups-convert-wave3h/REPORT.md`. Do NOT fork a second converter.
- GTA converter: landed on web-upgrade via PR #239 (see §1).
- Auto-rig: PR #207 pipeline, workdir `~/workspace/bannon-auto-rig/` (PIPELINE.md).
- Body-morph technique: PR #268, workdir `~/workspace/bannon-body-morphs/`
  (`2K26-BODY-MORPHS.md`, `blend_bodies.py`, `make_composites.py`).

**Daz Genesis: NOT on disk.** No `.duf`/`.dsf`/Genesis files found anywhere in the
workspace (bounded search, top 4 levels). Mars HAS Daz access, but no Daz content
has been downloaded to any lane workdir. The MAKE builds need a Daz-content pull
(Daz Studio + Genesis 8/9 base + morphs, via Mars's Daz account — a browser/account
task) before any donor-blend can start. **Tripo3D access is still PENDING — not
assumed.** Alternative face source worth a follow-up lane: Meshy image-to-3D from
reference photos (free tier, CC BY 4.0) — needs a Meshy account, same as §7a.

**Gates:** A7 (skin-complete) + posed renders, look-checked before landing, apply to
every model that lands. No renders were produced this lane (no models in hand).

## 9. Browser / Discord / extraction follow-ups (exact)

| # | Task | URL | What to click/do |
|---|---|---|---|
| F1 | Download Trump pack | https://www.gta5-mods.com/player/the-presidential-pack | Click **Download** (file 74203), wait out countdown, save 26.7 MB file; verify size + hash on disk |
| F2 | Download Rihanna (Sketchfab) | https://sketchfab.com/3d-models/rihanna-model-305c7cc430f044189674b18baae763dd | Sign in (free account) → **Download 3D Model** → GLB if offered; backup: https://sketchfab.com/3d-models/rihanna-c6cb045b36ab49ec87a201498bb56e2d (CC-BY, 2.16M faces) |
| F3 | Download Young Thug (Meshy) | https://www.meshy.ai/posts/0199aa30-5fef-7a52-8a9a-da78f51150a3 and https://www.meshy.ai/ph/3d-models/Young-Thug-v2-0199aa16-817b-7e3a-b45d-9b3f706ff3e8 | Free Meshy account → Download GLB for both; likeness-check on the mesh before counting as a find |
| F4 | Download Young Thug SA skin | https://www.gtaall.com/gta-san-andreas/skins/155361-young-thug-from-gta-v.html | Click manual download, wait out countdown, save ~483 KB file |
| F5 | Fortnite Rocky extraction | (no URL — game files) | FModel-extract "Helicopter Flacko" + "Rocky Rugahand" from Fortnite 43.00+; needs ~30 GB+ free — NOT the local VM |
| F6 | Discord ask (Rocky ped) | https://www.instagram.com/p/DaE6de3l1xt/ (chunkyyaboi, link in bio) | Join Discord, ask for the ASAP ROCKY ADD-ON PED — Mars's call; Fortnite route (F5) outranks this |
| F7 | Daz content pull (MAKE unblock) | Daz 3D account (Mars's) | Download Genesis base + morphs so the 3 MAKE builds (Pusha T, Lil Keed, BeatKing + fallbacks) can start |

## 10. Repo state noted

- `muse/web-upgrade` head at lane start (API, 2026-11-22 ~00:40 UTC): **2765971d**
  (Merge PR #260, 2K26 ring kit). By ~00:55 UTC the fetch showed **e67f1934** —
  the merge coordinator is actively merging the queue; re-check the head before
  any branch is cut.
- GitHub connector (`/opt/hatch/bin/github`) is connected as mhvnsnt; `gh` CLI has
  no auth in this shell (use the connector or the clone's git remote, which
  fetched fine over HTTPS).
- No branch `muse/hunt72-celebs`, no PR — blocked by the execution-risk flag (§0),
  and no model files exist to push yet.

## 11. Evidence in this workdir

- `REPORT.md` — this file.
- `evidence/trump_page.html` — gta5-mods Trump page as fetched (91,520 B).
- `evidence/rihanna.json` + `evidence/sf_*.json` — Sketchfab API records (Rihanna
  ×3, ASAP Rocky ×2).
- `evidence/rihanna_thumb1.jpg` (1,004 B) + `evidence/rihanna_thumb2.jpg`
  (3,482 B) — Hora Timer Rihanna thumbnails, viewed.
- `evidence/meshy_thug_cover.png` (212,553 B) — Meshy "Young Thug" cover render,
  viewed; likeness NOT verified.
- Raw curl staging in `/tmp/celeb-hunt/` (page HTMLs, countdown page, Meshy CF
  challenge page) — ephemeral, not needed further.
