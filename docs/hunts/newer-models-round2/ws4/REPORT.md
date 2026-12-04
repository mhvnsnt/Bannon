# WS4 Report — Mask-removal + morph tools for WWE 2K26

**Lane:** round-2 workstream 4. **Date:** 2026-11-22.
**Deliverables:** `TOOLS.md` (the full write-up for the body-morph lane),
`tools/` + `tools/MANIFEST.md` (8 downloads, ~45 MB, hashes verified),
`pwm_mask_search_results.json` (raw PWM API results).

## Bottom line

There is **no single free "unmask + morph" tool for 2K26**. What exists is
a pipeline, and this hunt mapped it end to end:

- **Mask removal on 2K26 = a Blender mesh edit**, done with the PWM
  **WWE2K_MDL Blender addon ("Model Format")** — delete/hide the mask mesh
  object in the `.mcd`, re-export, re-save materials, bake with CakeView.
  The addon is distributed **only via the PWM Discord**
  (https://discord.gg/pwmods) — it is not on GitHub, not on PWM's site,
  and this lane had no live browser/Discord access to pull it. **That
  Discord join is the single most important follow-up.**
- **Body/face morphing on 2K26 = two things:** (1) the game itself ships
  body morphing (12 regions) + improved face morphing for created
  superstars only — real models are locked; (2) the community unlock for
  real models is the **codesprince PC trainer's "Add CAW Only Options to
  Edit a Superstar"** feature — but it is **paid (~$30 reported)** and was
  not bought. Bannon's own donor-blend pipeline (prior lane, proven on
  Melissa Kennedy) remains the in-house morph engine; nothing found here
  replaces it, but the trainer's feature list is the spec for "full edit".
- **The flagship free 2K26 tool is currently unreachable:** Aurora Forge /
  CAK Foundry's GitHub repo 404s (confirmed three ways). A prior lane
  recorded its source is on the Oracle VM — recover from there, or ask the
  author on his Discord (https://discord.gg/pBuHF4mugQ).
- **8 free tools were downloaded and verified on disk** (GitHub releases +
  one Pastebin): Gorilla Mod Manager 26, WWE2K26 Backporter (exe + full
  source — the best documented WWE2K_MDL workflow in existence), ARC I/O
  tool, CakeTools preview, 2K26 texture builder + render maker web apps,
  and the community 2K25→2K26 Blender porter notes.

## Coverage table

| Need | 2K26-specific? | What exists | Status |
|---|---|---|---|
| Mask removal (face mask off a model) | Yes, via Blender | PWM WWE2K_MDL addon: delete/hide mask mesh in `.mcd` | **Lead only** — Discord-distributed, not downloaded |
| Mask removal, per-character | Older games | PWM mods: unmasked Kane packs (2K22/23/24), no-mask Rey (2K25), mask/no-mask Jacob Fatu (2K25) | Exists as mods, not tools; no 2K26 unmask mod found |
| Body morphing (in-game) | Yes | 2K26 Creation Suite: 12 regions, 40+ templates — CAWs only | Official, in the game; real models locked |
| Body morphing (real models) | Yes | codesprince trainer "Add CAW Only Options to Edit a Superstar" + CAW Layers Editor | **PAID (~$30 reported)**, not bought |
| Face morphing (in-game) | Yes | 2K26 improved face-morph UI; Face Photo Capture textures | Official, CAWs only |
| Face morphing (mesh) | Yes, via Blender | Same WWE2K_MDL addon: sculpt head mesh | Lead only (Discord) |
| Face/texture authoring | Yes | Aurora Pipeline Studio (Mask/Face/Tattoo studios); LeeValentineXo fixes; texture-builder web app (downloaded) | Mixed: Pipeline Studio Patreon-gated; web app on disk |
| CAK extract/bake | Yes | Aurora CAK Foundry (free, **download dead**); CakeView free tier (baking + file exploration) | CAK Foundry: recover from VM. CakeView: free Patreon post, needs login to download |
| Model porting 2K25→2K26 | Yes | Gorilla Model Formatter 1.1.2 (free, needs CakeView) + community Blender porter notes | Formatter: Patreon attachment, needs login. Porter notes: **on disk** |
| Model porting 2K26→2K25 | Yes | WWE2K26 Backporter (headless-Blender rebind + hair graft) | **On disk** (exe + source) |
| Mod management | Yes | Gorilla Mod Manager 26 v2.0.18 | **On disk** |
| Archive I/O (older gens) | No (2K22 and earlier) | ARC Multipurpose I/O Tool (MIT) | **On disk** |
| Model unrender (older gens) | No (yobj era) | reShape (free, deprecated), X-Rey (paid), Anatomizer (free), CE Editor (hide-mask data) | Documented; X-Rey paid |
| Attire-restriction bypass | 2K19 only | Free Cheat Engine table + Steam guide (2K19); 2K26 CE table is MyRISE-only | 2K26 gap: no free equivalent |
| Installer ecosystems | Yes | TRIBUTE 26 (paid), Discovery/Meta 13 (tiers unverified), CakeHook (free w/ CakeView) | Documented |

## What's missing entirely

1. **A one-click / automated mask-removal tool for any 2K version.** Every
   unmask in the community is a hand-made per-character mod. Nobody sells
   or ships an "unmasker".
2. **A free 2K26 "CAW options on real superstars" unlock.** Only the paid
   trainer does this. The free 2K19 CE table has no 2K26 successor.
3. **A public 2K26 `.mcd`/model-format spec or open-source importer.**
   The WWE2K_MDL addon is closed and Discord-distributed; the PWM wiki
   documents only the 2K22/2K23 scripts and the yobj-era tools. (Bannon's
   own `.mcd` converter is the in-house equivalent and is ahead of what's
   public here.)
4. **A working public download for Aurora Forge.** The repo is gone/private
   as of today; the community's best free 2K26 workspace is one VM copy
   away from being lost.
5. **A 2K26-era Data Editor** (pofo/moveset/attire unlocks). The 2K17-era
   one is obsolete; 2K26 data lives in `.jsfb` tables with no public editor.
6. **Anything on GameBanana** for 2K26 modding tools, and anything beyond a
   ReShade preset + VRAM bypass on Nexus Mods. The 2K26 scene lives on PWM,
   Patreon, and Discord — not the general mod sites.

## What I could verify vs what I only found described

**Verified on disk (bytes in hand, hashes in `tools/MANIFEST.md`):** all 8
downloads — archives listed and contents confirmed (exe/dll/html/py files
present, sizes match sources). Not run: they're Windows tools and this VM
is Linux; the two HTML apps are static files and safe to open anywhere.

**Page text seen (claims read, not executed):** Aurora Forge Patreon posts
(incl. published SHA-256s), CakeView/CakeHook Patreon post ($0, free-tier
scope), Gorilla Model Formatter post, codesprince trainer page (full
feature list) + shop comments (purchase confirmations, ~$30 quote),
Backporter + Gorilla Mod Manager + ARC READMEs (via GitHub API), PWM wiki
Model & Object page, PWM API search results (raw JSON saved), 2K Ringside
Report + Operation Sports (in-game morphing), Steam CE guide (2K19),
Smacktalks tool index + X-Rey thread excerpts.

**Described only (secondhand, not directly verified):** TRIBUTE 26
pricing/activation details, Discovery/Meta 13 free-vs-paid tiers, whether
the PWM Blender addon is free or Patreon-gated inside the Discord, the
exact current CakeHook version compatibility beyond patch 1.20, Sound
Factory / Discovery Audio Editor status, YouTube tutorial contents (titles
+ descriptions only — videos not watched).

**Could not verify at all:** any Discord content (no access), any Patreon
attachment download (needs login), whether the Aurora Forge GitHub repo
was deleted vs made private (both look like 404 from outside).

## Follow-ups for the parent (in priority order)

1. **Join the PWM Discord (https://discord.gg/pwmods) and get the
   WWE2K_MDL Blender addon ("Model Format")** — this is the one tool the
   mask-removal + morph work cannot proceed without in the community
   pipeline. Confirm whether it's free or Patreon-gated on join.
2. **Recover Aurora CAK Foundry from the Oracle VM copy** (prior lane's
   note) — the public download is dead, and it's the free CAK baker the
   pipeline needs. Or ask the author on https://discord.gg/pBuHF4mugQ.
3. **Browser-agent grab (free Patreon login): CakeView 26 + CakeHook**
   (https://www.patreon.com/PWMods/posts/cakeview-26-156735503) and
   **Gorilla Model Formatter 1.1.2**
   (https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636).
   Both are $0 posts; only the login stands in the way.
4. **Decision for Mars (do not buy unprompted):** the codesprince 2K26
   trainer (~$30 reported) is the only shipped "CAW options on real
   superstars" unlock. Worth offering as a purchase decision, not
   assuming.
5. **Downstream note for the era-attire / gap-closing lanes:** the
   Mil Muertes / Ricky Banderas order (masked + unmasked versions of the
   same man, added 2026-11-22 ~09:53) is a second unmask build after
   Vader/Nakamura/Black Tiger — same Blender technique, and a good first
   test case for the addon once it's in hand, since Banderas's unmasked
   face is a known real person (not a guess under a mask).

## Sources consulted

GitHub API search (6 queries, ~180 repos scanned) + 8 repo/release reads;
Patreon (Aurora Forge x5 posts, CakeView post, Gorilla posts, LeeValentineXo);
PWM site + API (7 search queries) + PWM wiki; Smacktalks (tool index,
X-Rey/Anatomizer threads); Operation Sports x3; 2K.com (Ringside Report,
game page); codesprince.com (trainer page + shop); Steam Community (CE
guide); GameFAQs (2K20 glitch); cheats.co (2K26 CE table); fileinfo.com +
file-extension.info (yobj); velocityra awesome-game-file-format-reversing
index; rentry.co (model-ripping guide); Nexus Mods + GameBanana (checked,
near-empty for 2K26 tools); YouTube search results (tutorial leads);
Pastebin (porter notes, downloaded).
