# Bannon unblock — cluster C: content acquisition / media

Date: 2026-11-22 (evening, EST). Lane: research + execute, **no purchases, no log-ins, no paywall bypasses**.
Prior work adopted wholesale: `bannon-bk2-videos-voiceovers-all-modes.md` (BK2 + voiceover plan),
`bannon-missing-voice-music.md` (TTS + music picks, verified 2026-11-22),
`bannon-2k26-mods-pull-in.md` (mod download log, 2026-11-22), `bannon-story-mode-showcase-base.md` §1 (TXT grep spec).

**Headline: 3 of the 7 blockers are already resolved on disk as of tonight, 1 is resolved
by a free install done in this lane, and the remaining 3 need only a free account /
a purchase decision by the owner — no new tool or service had to be invented.**

---

## 1. OTTR .txt books — RESOLVED, already on disk (task premise was stale)

**Industry-standard unblock:** git-authed checkout / GitHub API read of the private repo
`mhvnsnt/Bannon` (or the owner's Drive copy). A private repo 404s unauthenticated — that is
expected, not a blocker; the fix is auth, not a new source.

**What was actually executed/verified today:**
- The TXTs are already in `~/workspace/bannon-ottr-txt/` — **18 book/cast/world-builder
  `.txt` files, 4.2 MB, 41,876 lines of book text**, downloaded 2026-11-22 22:18–22:20 by a
  prior lane via the GitHub MCP `get_file_contents` route (script
  `~/workspace/bannon-ottr-txt-download.py`, batches 1+2, repo `mhvnsnt/Bannon`, ref `main`).
- Derived files already present in the same folder: `story-mode-grep.txt` (4,705 lines,
  815 KB — the §1c verbatim grep output) and `match-candidates.txt` (2,293 lines, 389 KB,
  §§A/B/C candidate extraction).
- **Counts run in this lane (2026-11-22 ~22:30 UTC):**
  - Distinct `Match:` headings across all files (deduped, trailing whitespace trimmed):
    **62 unique** (75 raw lines incl. duplicates). The ≥34 floor from
    `bannon-story-mode-showcase-base.md` §1d is **exceeded by the `Match:` headings alone**.
  - `match-candidates.txt`: §A card/result lines ~492, §B all ` vs ` lines ~797,
    §C other `match` mentions ~1,000 — 2,293 lines total. This is the raw candidate pool,
    not a chapter list.
  - Caveats (do not over-count): the 62 include generic headings with no opponents
    ("Submission Match", "Tag Team Grudge Match", "World Heavyweight Championship") and
    cross-book repeats (e.g. War Games). Book 1 exists in 3 near-duplicate files
    (two are 382,361/382,362 B with **different sha256**, so not byte-identical).
  - Book 7 **exists**: `Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt`,
    259 lines, 26 KB. No standalone preface file exists on disk; the "(no preface)"
    Book 1 variant is the book-only text, and the cast + world-builder files are the P1
    preface-adjacent material.
- **Cost/licence:** $0 — owner's own text, already in his own repo.
- **Owner action needed:** none for acquisition. Remaining work is curation, not
  acquisition: dedupe the 3 Book 1 copies, resolve the generic `Match:` headings, and turn
  the 62 headings + candidate pool into the final chapter list (file + line per match).

## 2. WWE 2K22–2K25 Showcase files — buy on Steam where still sold; 2K22–24 are delisted

**Industry-standard unblock:** own each game on Steam (PC), install, extract the
Showcase files with the community extraction tooling (CakeHook / Tribute / Gorilla Mod
Manager route already used for 2K26 in the mods lane). Only 2K26 Punked (89 files) is in
hand today; the 2K22–25 Showcase chapters (12 + 17 + 21 + 17 = 67 of the 88 base slots)
need the games themselves.

**Prices / availability verified today (2026-11-22, web search):**

| Game | Steam status | Price (Standard, USD) | Notes |
|---|---|---|---|
| WWE 2K22 | **Delisted** (servers shut Jan 2024) | — (launch $59.99) | Steam keys only via resellers at scarcity prices: ~$422–$1,210 seen today (GAMIVO/G2A/Kinguin); Xbox keys ~$22. Physical console copies are the sane route. |
| WWE 2K23 | **Delisted ~Nov 1, 2024** (servers shut Jan 6, 2025) | — (Icon Edition Steam list $119.99) | Same reseller/physical-only situation as 2K22. |
| WWE 2K24 | **Delisted Feb 1–2, 2026** (servers shut Mar 31, 2026) | — (launch Standard $59.99 PC / $69.99 cross-gen, Deluxe $99.99, Forty Years $119.99) | Offline play still works for existing owners; no new digital purchases possible anywhere. |
| WWE 2K25 | **Still on Steam** | **$59.99** Standard; Deadman $99.99; Bloodline $129.99 | End-of-service already scheduled Mar 2027 per 2K — expect delisting ~early 2027. Buy soon if wanted. |
| WWE 2K26 (reference) | Still on Steam | $69.99; **55% off → $44.99** in the Nov 2026 Steam sale | The game Bannon already works from. |

- **Cost/licence:** 2K25 $59.99 (one purchase, owner decision). 2K22–24: no legitimate
  digital purchase exists any more — reseller keys at $400+ are not a sensible buy, and
  the owner should not pay scarcity prices for extraction source. Alternatives: physical
  PS/Xbox copies (disc + console extraction is a different toolchain), or accept the
  Showcase **structure** already documented from guides + the 89 in-hand 2K26 files and
  treat 2K22–24 as reference-only.
- **Owner action needed:** (a) decide on 2K25 ($59.99) before its delisting window;
  (b) decide whether 2K22–24 Showcase files are worth physical-copy effort at all —
  the books' ≥34 (now 62 headings) already exceed any single 2K Showcase, so 2K22–24
  files are nice-to-have reference, not a Story Mode blocker.
- **Executed today:** price/status verification only. No purchase made.

## 3. Voiceover / TTS + music-generation picks — LANDED, re-verified today

**Industry-standard unblock:** local open-weight models for the bulk (no per-minute
billing, no commercial-licence trap), hosted free tiers for hero lines only. The picks
were already landed in the two prior docs; this lane re-verified the licences/prices
that change most often.

**Re-verified 2026-11-22 (web search, vendor pages + Nov 2026 round-ups):**

| Pick | Licence / cost (re-verified) | Status |
|---|---|---|
| Kokoro-82M (bulk narration) | Apache 2.0 code + weights, $0, unlimited local | CONFIRMED. Note: eSpeak-NG G2P dependency is GPL-3.0 — check the packaging before a closed-source ship; the weights themselves are clean Apache 2.0. |
| Qwen3-TTS 0.6B/1.7B (per-character voices) | Apache 2.0 code + weights, $0, unlimited local, 3-s clone / VoiceDesign | CONFIRMED. |
| Gemini 3.8 Flash TTS (hero lines) | Free tier, $0; **10 requests/day, 3 RPM / 10K TPM since 2026-11-03** | CONFIRMED (tightened — batch whole scripts per call). |
| ElevenLabs (quality benchmark only) | Free 10,000 credits/mo ≈ 10 min, **non-commercial, attribution required**; commercial from **Starter $6/mo** (30,000 credits, ~$5/mo annual) | CONFIRMED. Free-plan audio stays non-commercial even after upgrading — regenerate on paid. |
| TTSMaker (short lines) | Free 20,000 chars/week, commercial yes, no attribution | CONFIRMED (prior doc). |
| Chatterbox V3/Turbo | MIT, but **retired Aug 2026 + PerTh watermark on every output** | DEMOTED to fallback (prior doc). |
| **Piper — LICENCE CHANGED** | Was MIT (rhasspy/piper, now archived). Development moved to **OHF-Voice/piper1-gpl, GPL-3.0-or-later**; PyPI `piper-tts` 1.8.0 same; per-voice dataset licences | **Do NOT treat Piper as MIT any more.** GPL risk in a closed-source build. Not a shipping pick. |
| ACE-Step 1.5 (entrance themes, jukebox) | MIT code + weights, $0, unlimited local, full songs with vocals | CONFIRMED (prior doc). |
| Stable Audio 3.0 Small/Medium (beds, loops, SFX) | Community Licence: commercial free **under $1M revenue, with registration + "Powered by Stability AI" credit** | CONFIRMED (prior doc). |
| MusicGen / Suno free / Udio | MusicGen weights CC-BY-NC (rejected); Suno free watermarked + non-commercial, no downloads; Udio owns all output, no downloads on any plan | REJECTED (prior doc). |

- **Cost/licence:** $0 to start shipping voice + music (Kokoro + Qwen3-TTS + ACE-Step +
  Stable Audio). Only optional paid step is ElevenLabs Starter $6/mo for hero voices.
- **Owner action needed:** none to start. Optional later: ElevenLabs Starter $6/mo;
  Stable Audio registration + credit line before shipping any Stable Audio track.
- **Executed today:** licence/price re-verification only (no generation runs in this lane).

## 4. BK2 / Bink Video 2 — tool verified live; licence is quote-only, and Bannon ships MP4

**Industry-standard unblock:** RAD Video Tools (official, free download) to encode
`.bk2`; Bink SDK commercial licence from RAD/Epic (quote on application) if BK2s are
ever shipped commercially. Bannon's web/PWA build **ships MP4, not BK2** — no browser
decodes BK2 — so BK2 is on-demand only (study a WWE slot, a future native/UE build, or
a replacement dropped into a modded 2K install).

**Verified today (2026-11-22):**
- RAD download page opened live: https://www.radgametools.com/bnkdown.htm (crawled
  2026-11-22 22:24 UTC). **RAD Video Tools 2026.11** (Nov 1, 2026; 1.2–1.4 MB Windows
  installer; Mac Apple Silicon/Intel + Linux command-line players also listed).
  Changelog 2026.11 (Nov 20, 2026): Bink 2 CPU decoding 25–35% faster.
- Licence (RAD Bink FAQ, verbatim in substance): non-commercial distribution is free
  **if** shipped with a RAD player showing the RAD Game Tools credit and the notice is
  not hidden; *"in no case can you use our Bink encoder for any commercial use without
  a license"*. SDK licensed per-product or per-site; standard agreement ~3 pages, flat
  fees, bulk/per-site/worldwide-enterprise options. **Price is unpublished** — quote path
  is the sales page https://www.radgametools.com/sales.htm, email, or phone
  **425.893.4300**. Note: most major publishers already hold bulk licences — worth one
  email to check before assuming a new licence is needed.
- FFmpeg still cannot decode Bink 2 (decodes Bink 1 only) — confirmed via Wikipedia /
  prior doc; no free open-source BK2 encoder/decoder exists.
- **Cost/licence:** $0 to download and to encode for non-commercial/study use. Commercial
  BK2 shipping = unpublished quote (RAD/Epic).
- **Owner action needed:** none now. Only if a native/UE build ever ships BK2s: owner
  (or project) emails/calls RAD for a quote. No card, no licence application without a
  go-ahead.
- **Executed today:** download-page + FAQ + licensing-page verification. Tool not
  installed in this lane (Windows/Mac tool; install belongs on the VM lane that does the
  first test encode).

## 5. Sketchfab MMA Octagon (wesamtufail) — model + licence verified live; download needs a free account

**Industry-standard unblock:** free Sketchfab account → Download API (OAuth 2.0) or the
model page's "Download 3D Model" button → glTF archive. Free account suffices for
CC-licensed models.

**Verified today (2026-11-22, model page opened live):**
- Model: **"MMA Octagon" by wesamtufail** —
  https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588
  (short link https://skfb.ly/oJM7W). **Licence: CC Attribution (CC-BY)**. **Triangles:
  3.7k, Vertices: 1.9k.** 2,950 downloads, 11,031 views, 55 likes. Published Jul 29, 2023.
  Description: "a simple mma octagon I made in blender". Downloadable, CC-BY — the
  cleanest octagon for Bannon's UFC-style show.
- Download API (Sketchfab developers docs, verified today):
  `GET https://api.sketchfab.com/v3/models/{UID}/download` with
  `Authorization: Bearer <OAuth access token>` → JSON with temporary glTF (ZIP:
  `scene.gltf` + `scene.bin` + `textures/`) and USDZ links (single-use, ~300 s expiry —
  download immediately, never cache the URL). Metadata/licence check needs **no auth**:
  `GET /v3/models/{uid}`. Personal API token lives at
  sketchfab.com/settings/password. Since Dec 11, 2025 new Sketchfab users sign in with
  an **Epic Games account**.
- Second verified option (from the mods lane): "WWE Monday Night Raw Ring" by FoxnomBoy,
  CC Attribution, 15.5k tris —
  https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23
  (four-sided reference ring, also login-gated).
- **Cost/licence:** $0 + CC-BY attribution to wesamtufail (credit the author in the
  game's credits/asset list). Re-skin to Bannon canon per the branding rule — no WWE/UFC
  branding stays on a ring in Bannon.
- **Owner action needed:** a free Sketchfab (Epic) account + API token, OR hand the
  model URL to a browser lane with the owner's login. Generic subagents cannot do
  live-browser sign-in — that is the only remaining step.
- **Executed today:** page + licence + API verification. **No download executed** (needs
  auth; no credentials used, no scraping workaround attempted).

## 6. ERAS 2K26 / OG Elimination Chamber / DUST / Mega packs

### 6a. ERAS 2K26 — COMPLETE (finished during this lane's window by a sibling resume)

- **Industry-standard unblock:** resume the Google Drive direct download with
  `curl -C -` (no short timeout), then verify with `unrar`.
- **Verified today:** `~/workspace/bannon-mods/eras-2k26-b4g.zip` is now
  **1,588,452,459 B** (was 533 MB truncated at the mods-lane write). The resume
  (`curl -L -C - … https://drive.usercontent.google.com/download?id=1AQoFwhB11f11P5kZ1RTwRA-zhrHAlnkD&export=download&confirm=t`,
  started 22:20 by a sibling lane) **finished ~22:24**; no curl process remains.
  `unrar lb` lists the archive cleanly: **28 entries** — 26 `.arenaprofile` files
  (Boston Garden 88, Collision in Korea 95, Raw 93, WCW Bash at the Beach 95,
  Halloween Havoc 98/99, WCW MGM, Saturday Night 94/95, Starrcade 93, World War 3,
  WrestleMania 1–12) + `ERAS '26 V4_20260705.sharesdb`. Extracted copy already exists
  at `~/workspace/bannon-mods/extracted/eras-2k26-b4g/ERAS 26 V4/`.
- **Cost/licence:** $0 (free community mod pack by B4G.TV, via Pro Wrestling Mods / Drive).
- **Owner action needed:** none. Next step is the arena `.cak`/profile wiring lane, not
  re-download.

### 6b. OG Elimination Chamber zip — CONFIRMED DEAD; replacement already in hand

- **Verified today:** `~/workspace/bannon-mods/og-elimination-chamber-fixed.zip` is
  **1,652 B of HTML** — a Google Drive **Error 404 (Not Found)** page, confirmed dead
  (also dead in the 2026-11-19 hunt). Do not re-attempt.
- **Industry-standard unblock / replacement:** use the Elimination Chamber arena already
  pulled and verified — **Rev's Arenas Free Pack #1** (`arenas-free-pack-1-rev.zip`,
  509 MB, PULLED+VERIFIED) includes **Elimination Chamber 2026** (7 `.arenaprofile` +
  532 MB `.cak` + `.propmaps`). The mods lane also lists "Elimination Chamber all
  arenas 2K22" on PWM as a further fallback. The OG file's fixed `.cak` is not needed.
- **Cost/licence:** $0. **Owner action:** none.

### 6c. DUST Weapons Pack (SMashZ) — FREE post verified; only a free Patreon login stands between

- **Verified today (web search, Patreon page):**
  https://www.patreon.com/smashz/posts/dust-weapons-wwe-161366364 — **"DUST Weapons Pack
  is Now Available for Free!"** (Unreal Table, Dominik's Hammer, Flash Grenade,
  Attitude Era Ladder; "Download the pack from the attachment below"; price $0).
- **Correction to the mods lane:** `bannon-2k26-mods-pull-in.md` §3.2 lists DUST under
  PAID-LIST-ONLY — that label is stale against the free post. (The paid-mods watchlist
  already records DUST as the free exception.) Do not keep it on the pay-later list.
- **Remaining step:** the attachment download needs a **free Patreon account sign-in**
  (no payment). Generic subagents cannot do live-browser sign-in — owner action: sign
  in with a free Patreon account (or delegate to a browser lane with the account).
  Note SMashZ's other packs (Street Fight Arsenal, Ringside, Custom Weapons V1/V2) are
  Discord-for-members / paid-tier — DUST is the free one.
- **Cost/licence:** $0. **Owner action:** free Patreon login, or browser-lane delegation.

### 6d. Mega packs — MEGA CMD installed and verified in this lane; full folder links still needed

- **Industry-standard unblock:** MEGA CMD (official, free) — `mega-get <public-link>
  <folder>` downloads public Mega files/folders without a browser; a free Mega account
  (20 GB) is only needed for own-cloud use. Alternative open client: `megatools`.
- **Executed today:** downloaded the official Ubuntu 24.04 package from
  https://mega.nz/cmd (21.4 MB `.deb`, verified as a valid Debian package) and installed
  it: **MEGA CMD 2.7.1** — `/usr/bin/mega-cmd` and `/usr/bin/mega-get` present,
  `mega-get --help` confirmed ("Downloads a remote file/folder or a public link").
  Current upstream is 2.7.0/2.7.1 (User Guide 2.7.1; FUSE mount added in 2.7.0).
- **Mega packs still queued** (folder keys from the mods lane — keys alone are NOT
  complete links; a full `mega.nz/folder/<id>#<key>` URL is needed from the PWM listing):
  gm_construct `rnYiERZL`, CleanSuds Stardom `WgxlXSwS`, T-MAX JCW Arena `kgthxKSD`,
  Chair Variants `XrARhAhL` (42 files, 35 MB), 2K26 Lightsaber Pack `QfVQmYqb`,
  Tribute Move Boizzz Ports Pack Part 1 `onl2FJbL` (426 MB), 9-9 Game Update `ZmMx3JLa`
  (317.5 MB), plus Obi entrance packs (Mega files). Free-tier transfer quotas apply —
  expect multiple sessions for the ~750 MB+ batch.
- **Cost/licence:** $0 (free tier). **Owner action:** none for the client (installed).
  Next step: a browser lane fetches the full Mega folder URLs from Pro Wrestling Mods
  listings, then `mega-get` pulls them — no login needed for public links.
- **Not executed:** no Mega downloads yet (no complete URLs in hand; not guessed).

## 7. 2K19 texture embed "safeguard hold" (cluster B note) — no open hold found

- Searched `bannon-100-a1-sdb-textures.md` and `bannon-2k19-texture-hunt.md` for
  "safeguard": **no safeguard-hold text exists** in either file.
- What the file does say: **"2K19 textures — DONE this lane (download finished by
  sibling; embed done here)"** — 781/866 meshes textured, 39 procedural, 46 unmapped
  fallback (`bannon-100-a1-sdb-textures.md` §3). The embed appears already complete.
- **Owner action:** none from cluster C. Flag for the cluster B owner to confirm the
  hold is closed rather than re-opening it here.

---

## What was NOT done (deliberately)

- No purchases (no Steam games, no ElevenLabs/Suno, no Patreon tiers, no RAD licence).
- No log-ins anywhere (Sketchfab, Patreon, Mega, Steam, Epic).
- No paywall bypasses, no scraper workarounds (Sketchfab/Patreon attachments left for an
  authed browser lane), no guessed URLs (all links above are verbatim from search results
  or files read in this lane).
- No interference with the sibling ERAS resume (it was already running; this lane only
  verified the finished file).
- The ERAS download and the MEGA CMD install are the only two downloads executed in this
  lane besides the MEGA CMD `.deb` itself (21.4 MB, /tmp, official mega.nz package).

## Owner action checklist (everything cluster C still needs from a human)

1. **Nothing** — OTTR TXTs (done), ERAS (done), OG Chamber replacement (in hand),
   2K19 textures (done per file).
2. **Free accounts (5 min each, or delegate to a browser lane):** Sketchfab/Epic account
   + API token (octagon); free Patreon account (DUST attachment).
3. **Purchase decisions:** WWE 2K25 $59.99 on Steam before its ~early-2027 delisting
   (recommended); 2K22–24 — do NOT pay $400+ reseller Steam keys; physical copies or
   skip. ElevenLabs Starter $6/mo — optional, later. RAD Bink commercial licence —
   only if a native/UE build ever ships BK2s (email/call 425.893.4300 for a quote).
4. **Next lane work (no owner needed):** fetch full Mega folder URLs from PWM → `mega-get`
   batch; Sketchfab download once a token exists; install RAD Video Tools 2026.11 on the
   VM and make one test BK2 from a generated MP4; dedupe/curate the 62 `Match:` headings
   into the final Story Mode chapter list.

## Sources (all checked 2026-11-22)

- Local: `~/workspace/bannon-ottr-txt/` (18 TXTs + `story-mode-grep.txt` +
  `match-candidates.txt`); `~/workspace/bannon-ottr-txt-download.py`;
  `~/workspace/bannon-mods/eras-2k26-b4g.zip` + `eras-resume-2026-11-22.log` +
  `og-elimination-chamber-fixed.zip`; `~/workspace/bannon-2k26-mods-pull-in.md`;
  `~/workspace/bannon-100-a1-sdb-textures.md`; `bannon-bk2-videos-voiceovers-all-modes.md`;
  `bannon-missing-voice-music.md`.
- Web: radgametools.com/bnkdown.htm (opened live 22:24 UTC), /binkfaq.htm, /sales.htm;
  VideoHelp RAD Video Tools 2026.11; Sketchfab model page
  sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588 (opened live) +
  sketchfab.com/developers/download-api/downloading-models; mega.nz/cmd (MEGA CMD 2.7.1);
  patreon.com/smashz/posts/dust-weapons-wwe-161366364; store.steampowered.com + Steambase
  (2K25 $59.99, 2K26 $69.99/$44.99 sale); Delisted Games / FileHorse / Gamereactor /
  Deku Deals (2K22–24 delisting dates); ElevenLabs pricing round-ups Nov 2026 (Free
  10k credits non-commercial; Starter $6/mo); AssemblyAI open-source TTS guide
  (checked Nov 12, 2026 — Kokoro Apache 2.0, Qwen3-TTS Apache 2.0, Piper now GPL-3.0).
