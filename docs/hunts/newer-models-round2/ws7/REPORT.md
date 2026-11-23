# WS7 — NEW CHARACTERS Hunt: Report

**Workstream 7 of the round-2 newer-models hunt. Date: 2026-11-22.**
**Scope:** Mars's 2026-11-22 ~09:53 expansion — characters NOT in the 209 survey:
Manik + Suicide (one character), Drago, Mil Muertes + Ricky Banderas (one man),
John Morrison. Free mods only, most recent first, multiple versions each.
**Companion file:** `version-catalog.csv` (one row per version).
**Manifest:** `~/workspace/joemashups-pull/WS7-2026-11-22.sha256`.

## Bottom line

| Person | Character-model versions found | Free + downloaded | Gated | Does not exist |
|---|---|---|---|---|
| Manik / Suicide (ONE character) | 3 Suicide models (2K19 ×2 attires, 2K22 + 2K23 TNA-game ports) | 3 | 0 | Manik (dedicated mod) |
| Drago | 0 | 0 | 0 | **everything — no 2K mod at all** |
| Mil Muertes / Ricky Banderas (ONE man) | 1 Mil Muertes model (2K19) | 1 | 0 | Ricky Banderas (unmasked) |
| John Morrison | 7 models + 1 attire retexture (2K19–2K25) | 7 + 1 | 0 | Johnny Mundo (dedicated mod) |
| **Total** | **11 model versions + 1 retexture** | **11 + 1** | **0** | **3 named gaps** |

Plus presentation data: 5 GFX packs downloaded (Suicide 2K19 + 2K24 + 2K25, Mil Muertes
2K19, Morrison 2K19), 1 entrance theme (Johnny Elite), and the Morrison 2K25 port's
built-in moveset + full entrance extras. **Zero Patreon-gated versions found for any
of the four** — everything that exists as a mod is free; the gaps are things nobody
ever made.

## The pairings (Mars's explicit orders)

### Manik + Suicide = ONE character, different attires
Confirmed by the sources themselves: Manik IS the Suicide gimmick renamed —
Perkins is the only man to wrestle as Manik, using "a slightly altered version of the
Suicide costume and mask" (Wikipedia, Suicide (wrestling)). The Suicide models in hand
(2K19 2-attire pack with Suicide + Suicide X; the TNA-game port in 2K22/2K23) are the
base for BOTH personas — the Manik look is a recolor/retexture build on the Suicide
model, not a separate hunt. No dedicated Manik mod exists anywhere (PWM "Manik" = 1
hit, a GFX pack tagged "manik"). **Bannon side:** wire Suicide 2K19 as the front
attire, Suicide X + TNA-game port as alternates, build the Manik recolor as a
further attire on the same character.

### Mil Muertes + Ricky Banderas = ONE man, masked + unmasked
Gilbert Cosme: Ricky Banderas in IWA Puerto Rico, El Mesías in AAA, Judas Mesias in
TNA, Mil Muertes in Lucha Underground / King Muertes in MLW. The ONLY model in
existence is the masked Mil Muertes (2K19, Refat). No unmasked Banderas mod exists
(PWM "Ricky Banderas" = 0 results; "Mesias" = only the Mil Muertes GFX). **Bannon
side:** the unmasked version is a mask-removal / face build on the Mil Muertes model
(the round-2 mask-removal + body/face morph tools exist for exactly this), or a
2K26 CAS build.

## Per-person detail

### Manik / Suicide — 3 models, all free, all downloaded
- **Suicide 2 Attire Pack, 2K19 (MopeLovesAsians)** — ch24102 Suicide + ch24112
  Suicide X .pac. Hash verified against the MediaFire API. No moveset/entrance files.
- **Suicide TNA-game port, 2K22 (Reave)** — from 2K22 Character Pack 2. Slot 190.
  The actual TNA Impact! (2008) game model. baseModel and attire .mdl are
  byte-identical (single-piece mesh). No moveset/entrance files.
- **Suicide TNA-game port, 2K23 (Reave)** — from 2K23 Character Pack 1. Same model,
  2K23-native, slot 318. Extracted from the 350.7 MB pack (pack deleted after).
- **GFX:** all three eras downloaded — Suicide TNA GFX 2K19 (RhapsoTheSeer, .bk2
  trons), Suicide TNA GFX 2K24 (RhapsoTheSeer), Suicide GFX 2K25 (BMT, Tribute
  .mp4 trons).
- **Stock:** the performer TJP is in WWE 2K18 (base) + 2K19 (base, 205 Live) as
  himself, unmasked — a stock face/body source. Suicide himself was created for the
  TNA Impact! 2008 game (story protagonist, unlockable). Neither persona was ever in
  a WWE game.
- **Moveset/entrance:** none of the Suicide mods carry a moveset. Entrance
  presentation comes from the GFX packs (trons; no theme music file in any of them).

### Drago — NOTHING. No 2K mod exists.
- PWM "Drago" = 50 hits, every one a false positive: Dragon Lee (×7), reDRagon /
  Kyle O'Reilly (×6), Dragon Ball Z characters and arenas (×6), Super Dragon (×3),
  Ultimo Dragon, RVD "dragon" attires, Bryan Danielson "American Dragon".
- The Extreme Invitational Pack (2K26) matched on its "Super Dragon" tag — contents
  verified by zip listing: Brain Damage, Mike Awesome, Sabu, Sawyer Wreck,
  Super Dragon, Trent Acid. No Drago.
- Web search (GameBanana, Nexus, SmackTalks, YouTube, general): no 2K Drago mod
  anywhere. Only Fire Pro Workshop 2D edits (whipt1's blue/green Drago) — not models.
- **Stock:** none. Drago (Víctor Soto) never worked for WWE; no video-game
  appearances at all (Wikipedia career: AAA / Lucha Underground / PWG only).
- **Route:** BUILD. 2K26 CAS fallback (Mars's standing rule for the unfindable) or
  Tripo. The Fire Pro edits are reference only.

### Mil Muertes / Ricky Banderas — 1 model, free, downloaded
- **Mil Muertes, 2K19 (rahmanrefat16 / Refat)** — ch49902.pac, extracted from the
  WWE 2K19 Mod Pack (PWM id 9601, 16 characters). The pack's 277 MB 7z was deleted
  after extraction (disk quota) — the MediaFire source is still live and recorded
  in the catalog if another lane wants the other 15 characters (Abyss already in
  hand; Daniels, Shibata, Kawada, Sullivan among them).
- **Mil Muertes GFX, 2K19 (RhapsoTheSeer)** — full entrance: titan/apron/ramp/mini/
  wall .bk2 + "Death Is Here" theme .wem. The only entrance music in this hunt
  outside the Morrison 2K25 port.
- **Ricky Banderas (unmasked): does not exist as a mod.** Build route (see pairings).
- **Stock:** none anywhere. Not in any WWE game, and NOT in TNA Impact! 2008
  (verified against the full roster list — no Judas Mesias/Banderas).
- **Moveset:** none carried by the mod. Entrance: yes, via the GFX pack.

### John Morrison — 7 models + 1 retexture, all free, all downloaded
Most recent first:
1. **2K25 port (Rhaziel)** — 2K22 model, slot 910. **The richest mod in this hunt:**
   `.moveset25` moveset file + 2021–22 Titantron .wem + titantron .bk2 + apron/
   banner/stage + ring-announcer .wem set + render. Fixed beard anim, belt spin, APs.
2. **'09 (NicolasSync), 2K25** — slot 910 alt attire + baseModel (fur-jacket era).
3. **2K24 port (Foltzyyy)** — slot 136. Same 2K22 model, 2K24-native.
4. **2K23 port (JJ2001)** — slot 610 (AJ Styles folder name, author's leftover).
   Face anims.
5. **Johnny Elite AEW Debut (Jebuscrisps), 2K22** — Owen Hart Tournament look.
   **Attire textures ONLY** (4 .dds): no .mdl/.mcd — it retextures the stock 2K22
   Morrison base (slot 910). MEGA folder verified complete (7 nodes, all files GOT).
6. **'21 (JOEMASHUPS), 2K19** — 3 .pac attires incl. tied-hair variant.
7. **Johnny Nitro SvR08 port (rahmanrefat16), 2K19** — ch51102.pac, direct port
   from SmackDown vs Raw 2008. Earliest era in hand. Face anims.
8. **Johnny Elite entrance theme (JB-WAN), 2K22** — .wem theme file.
- **Not downloaded:** '20 (JOEMASHUPS) — source is a j.gs → Linkvertise click-wall,
  superseded by the author's '21 in hand. Morrison Graphics Pack (SeeFusion) — old
  MEGA folder link, superseded by the 2K25 port's extras + the whstlsj GFX in hand.
- **Johnny Mundo (Lucha Underground): no dedicated mod exists** (PWM "Johnny Mundo"
  = 0). Closest: Johnny Elite (same man, AEW era). A Mundo look is a build on the
  Morrison model.
- **Stock: WWE 2K22 BASE roster** — confirmed by workstream 1 (full roster read).
  Slot 910. File recovery is a separate route; never claimed in-hand. Also stock in
  SvR08 (as Johnny Nitro), SvR09/10/11, WWE '12.
- **Moveset/entrance:** the 2K25 port carries both (only moveset file in this hunt).
  All other versions are models only; entrance presentation comes from the 2K25
  port's extras + the Johnny Elite theme.

## Not downloaded (verified, deliberately skipped)
| What | Source | Why skipped |
|---|---|---|
| John Morrison '20 (JOEMASHUPS) | PWM id 1061, j.gs → Linkvertise | Click-wall, no direct file; superseded by the author's '21 in hand |
| John Morrison Graphics Pack (SeeFusion) | PWM id 1140, old MEGA folder link | Superseded by the 2K25 port's extras + whstlsj GFX in hand |
| Suicide GFX inside Commission Catch-Up Pack Vol. 2 (BigStutterr) | PWM id 13751, MEGA folder | 16-character GFX pack; standalone Suicide 2K25 GFX already in hand |
| Other characters in the two Reave packs + the 2K19 Mod Pack | PWM ids 7089, 9363, 9601 | Unrelated characters (Joel, Bane, Green Ranger, Abyss, Daniels, Shibata, etc.) — other lanes' scope; extract-only policy (disk) |

Everything else verified free is in hand. No deferred downloads remain.

## What does NOT exist (verified, not assumed)
- **Manik** dedicated character mod — nobody ever made one.
- **Drago** 2K character mod of any kind — nobody ever made one.
- **Ricky Banderas** unmasked mod — nobody ever made one.
- **Johnny Mundo** dedicated mod — nobody ever made one.
- **Stock appearances:** Morrison is the only one of the four with any WWE-game stock
  model (2K22 base + the SvR/WWE '12 era). TJP has 2K18/2K19 stock as himself.
  Drago and Mil Muertes/Banderas have no stock model in any game, WWE or otherwise.

## CAW / non-model leads (recorded, NEVER counted as wins)
Per the WS2 CAW rule: Community Creations are in-game creation data, not extractable
rigged meshes. Fire Pro edits are 2D sprites. Wrestling Empire edits are param/texture
edits on generic blocky bodies. All recorded as leads in the CSV only:
- Drago: Fire Pro Workshop (whipt1, blue + green).
- Suicide: Fire Pro Workshop (GreatnessGD TNA iMPACT! pack, 4 attires + moveset).
- Mil Muertes: Wrestling Empire Workshop (Shadow Master #417); Scribd 2K19 CAW slot
  list slot 03 (via WS2).
- Morrison/Mundo: in-game Community Creations exist (incl. a "Lucha Underground
  WWE 2K26 universe mode" YouTube showcase) — creation data, not mod files.

## Downloads in pwm-free/ (this workstream)
17 new entries (133 → 150 from this lane; dir total 160 at time of writing — other
round-2 lanes added concurrently): 10 character archives/dirs, 1 retexture dir,
5 GFX archives, 1 entrance-theme file. Total 841,032 KB apparent (~821 MB). All
verified: archive integrity (unzip -t / unrar t / 7z t, no errors) + SHA-256
(manifest re-checked with `sha256sum -c`, 38 files, all OK); the three MediaFire
files also match the MediaFire API's authoritative hashes byte-for-byte.

## Method + tool notes
- **PWM API** (`api.prowrestlingmods.io`, token re-fetched from the homepage Nuxt
  config): searches for Manik, Suicide, Drago, Mil Muertes, Ricky Banderas, Mesias,
  John Morrison, Johnny Mundo, Johnny Nitro, TJ Perkins, Perkins. Full JSON saved in
  this workdir (`pwm_*.json`).
- **Web:** GameBanana / Nexus / SmackTalks / YouTube / general search for each name;
  Wikipedia + roster lists for the stock cross-checks; Extreme Invitational Pack zip
  listing for the Drago check.
- **Cross-checks:** WS1 (Morrison 2K22 base roster), WS2 Appendix B (all four —
  independent verification matched WS2 on every point; this lane additionally found
  Johnny Nitro SvR08 + the Linkvertise-walled Morrison '20).
- **MediaFire:** direct-download tokens go stale in ~15 min (stale token = Cloudflare
  "Just a moment" page). Fix: fetch the file page fresh, extract the token, download
  immediately with the page's cookies + Referer. MediaFire's public API
  (`file/get_info.php`, no auth for public files) returns the authoritative SHA-256 —
  used to verify all three MediaFire downloads.
- **MEGA:** mega.py downloads to a temp file in /tmp by default — /tmp is a 512 MB
  tmpfs and the 350 MB Pack 1 filled it (Errno 28), which first looked like a
  workspace-quota failure. Fix: set TMPDIR to the staging dir, or use megadl (direct
  to destination). megadl STALLED at 130 MB on Pack 1 (12 min, zero progress) —
  killed and retried with mega.py + TMPDIR, which completed (367,751,733 bytes,
  exact match). Lesson: a stalled MEGA transfer shows no error; watch the temp-file
  size. Also: pkill patterns must not appear literally elsewhere in the same command
  — one pkill self-terminated its own shell this lane (AGENTS.md bracket rule).
- **Disk:** the 277 MB 2K19 Mod Pack 7z was deleted after extracting the 13 MB Mil
  Muertes files — the pack's other 15 characters are other lanes' scope and the
  source link stays live. Same extract-only treatment for the Reave packs (Suicide
  only; the rest is unrelated characters).
- **No repo pushes, no merges, no game wiring** — survey + downloads + report only,
  per the brief. Nothing bought, no Patreon touched.
