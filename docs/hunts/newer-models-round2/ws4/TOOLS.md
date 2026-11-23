# Mask removal + body/face morph tools for WWE 2K26

**For:** the Bannon-side body-morph lane, building era attires on 2K26 stock
models (2004 Vader gear on stock Vader 337, young short-haired Nakamura on
2K26 Nakamura, Black Tiger on 2K26 Eddie Guerrero, unmasked versions
generally — incl. Mil Muertes / Ricky Banderas, masked + unmasked).

**Date:** 2026-11-22. **Hunt:** GitHub first (repos + releases), then PWM
(site + API + wiki), GameBanana/Nexus, YouTube, Discords (public listings
only — no live browser in this lane, so Discord/Patreon-gated items are
recorded as leads with invite links).

**How to read the labels:** `VERIFIED ON DISK` = the file is in `tools/`
with size + SHA-256 in `tools/MANIFEST.md`. `PAGE SEEN` = I read the source
page/post/README text, but did not download or run it. `DESCRIBED` = only
secondhand descriptions found (forum posts, video descriptions). `PAID` =
costs money — documented, never bought, per the free-only rule.

**Downloads in this workdir:** `tools/` (8 files, ~45 MB) + manifest.
`pwm_mask_search_results.json` holds the raw PWM API search results.

---

## 0. Read this first: "mask" means three different things

In WWE 2K modding, "mask" is overloaded, and the tools split along those
lines:

1. **Face mask as an attire part** (luchador mask, Vader's mastodon mask,
   Kane's mask). Removing it = editing the character's model files to delete
   or hide that mesh. This is the Mars ask. There is **no one-click
   "unmask" tool for 2K26** — it is a Blender mesh edit (see §3) or a
   per-character mod someone already made (see §9).
2. **Hide/clipping masks** (`.hpl` files, `00CE.BIN` "masking" data). Data
   that tells the game which body areas are hidden under attire so skin
   doesn't clip through tights. The old-gen **CE Editor** edits this; the
   Backporter generates placeholder `.hpl` files. NOT face masks.
3. **In-game removable masks.** A few 2K26 characters have a scripted
   mask/trouser removal: hold R2/RT + Down on the D-pad (Psycho Clown's
   outer mask, Angel Garza's trousers). A gameplay easter egg, not a tool —
   and it only works for the handful of characters 2K scripted it for.

## 0b. The actual 2K26 workflow (how mask removal + morphing is done)

Nobody in the community does this with a single tool. The working pipeline,
pieced together from the PWM wiki, the Backporter README, the pastebin
porter notes, and tutorial descriptions, is:

```
1. EXTRACT   CAK archive -> character folder (.mcd model, .mtls materials,
             .dds textures, .hpl hide mask, .ycl)
             Tool: CakeView (free tier) or Aurora CAK Foundry (see §1-2)
2. EDIT      Import .mcd into Blender with the PWM WWE2K_MDL addon
             ("Model Format" / MDL Tools menu):
               - MASK REMOVAL: delete or hide the mask mesh object, export
               - BODY MORPH: sculpt / shape-key the body mesh, or port a
                 morphed body from another model; re-export
               - FACE MORPH: sculpt the head mesh, or swap in a face
                 texture (see §10)
             Tool: PWM Blender Tools (§3) — Discord-distributed
3. FIX UP    Re-save .mtls in MaterialEditor.exe (CakeView's Material
             Editor) so @ref texture hashes populate; re-export .ycl in
             the right game version if crossing versions
4. BAKE      Bake the character folder back into a CAK with CakeView
             (silent baking / directory watcher) or TRIBUTE/Discovery
5. INSTALL   Drop the baked CAK in the _mods/Mods folder; CakeHook (or
             TRIBUTE/Discovery's hook) loads it in game
6. MANAGE    Gorilla Mod Manager 26 (§6) to switch mod sets on/off
```

The in-game Creation Suite (§4) is the OTHER route: 2K26 itself now ships
body morphing + improved face morphing for created superstars, and the
codesprince trainer (§7) unlocks those CAW-only options onto real
superstars. For Bannon's purposes (building attires on stock models as
GLBs), the Blender route is the one that produces editable geometry; the
in-game route produces save-file characters, not model files.

---

## 1. Aurora Forge + Aurora CAK Foundry — ⚠️ FREE but download currently DEAD

**What it does:** The flagship free, portable Windows workspace for WWE
2K26 modding. One app bundling: archive tools (CAK browse/extract/rebuild/
bake/verify), project organization, DDS ↔ PNG conversion (incl. bulk),
Mod File Inspector, Character Viewer, Face Calibration, Attire / Tattoo /
Luchador Mask preparation workflows, and 25 searchable beginner tutorials
(characters, textures, masks, tattoos, clothing, arenas, entrance music,
CakeView, CakeHook, Tribute, DDS, file inspection, installation,
troubleshooting) plus beginner explainers for MCD, MTLS, JMTL, YCL and DDS
files. The standalone **Aurora CAK Foundry** is the `.cak` browser,
extractor, rebuilder, baker and verifier: derives the filename-dependent
FDIR v9.9 key, writes protected payloads + game-style catalog metadata,
handles `_textures.tdb`, reopens finished CAKs to byte-verify every payload.
**Target:** WWE 2K26 (original release, v1.14, v1.16 — "100% extraction and
filename coverage" claimed for all 15 CAKs in each). Also has standalone
tools for WWE 2K19 PAC exploration/rebuilding and WWE 2K20 CAK work.
**Install:** download ZIP, extract, run `Aurora Forge.exe` — no Node/npm/
Electron install needed. Needs the user's own 2K26 install to supply Oodle
(no Oodle DLL or WWE files included). GPL-3.0 (CAK Foundry, per a prior
lane's note).

**⚠️ STATUS 2026-11-22 — DOWNLOAD DEAD, read carefully.** The GitHub repo
`davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` returns **404** via the
GitHub API, via git, and via web fetch (checked three ways this lane; a
prior lane also got 404 on 2026-11-20). The Patreon posts link ONLY to that
GitHub releases URL — there is no Patreon attachment. So as of today there
is **no public download** for v1.7.5 / v1.7.5a. **Recovery path:** a prior
Bannon lane recorded that Aurora CAK Foundry source is already on the
Oracle VM — ask the parent/coordinator to pull that copy. Alternatively
contact the author (Patreon `dgranletmwo`, Discord
`https://discord.gg/pBuHF4mugQ`) — he may have moved or privatized the repo.

**Published hashes (from the Patreon posts, for verifying any recovered
copy):** v1.7.5 app SHA-256
`AE06262DEFC867B3B90AF33B9B1C4EC7CAC5021E1349EC9A406BF4A51D227DF0`;
CAK Foundry v1.7.5 SHA-256
`9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`.

**Source links (PAGE SEEN):**
- https://www.patreon.com/dgranletmwo/posts/aurora-forge-v1-168374283 (v1.7.5)
- https://www.patreon.com/dgranletmwo/posts/aurora-forge-v1-168619427 (v1.7.5a)
- https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678 (CAK Foundry)
- https://www.patreon.com/dgranletmwo/posts/aurora-forge-now-166341257 (free CAK extractor announcement — notes PWM charged for basic archive extraction, which is why he made his free)
- https://www.patreon.com/dgranletmwo/posts/1-6-major-164828452 (v1.6.0a)
- Discord: https://discord.gg/pBuHF4mugQ

**Limits:** no direct model/mesh editing — it is the archive + texture +
workflow layer around the real editing (Blender). The CAK baker is
"Experimental/Research"-labelled in places; v1.7.5's baker is tested on the
15 CAKs of the original + v1.14 releases. The DataCtrlLink Workshop does
fail-closed exact-build compatibility checks.

## 2. CakeView 26 + CakeHook (PWM) — FREE public tier, Patreon login to download

**What it does:** PWM's official 2K26 toolset. **CakeView** = shader-enabled
3D model viewer, in-app BK2 player, quick app launcher / weapon wheel,
directory watcher + silent baking, "Always Alive Cak" fast bake, MTLs
viewer, cloud software updates, CAS-content thumbnail scrolling, and a
**Material Editor** (open `basemodel.mtls` / `attire.mtls`, re-save — this
is the documented fix for the shiny/black texture bug and the step that
populates `@ref` texture hashes). Opens files from WWE 2K20–2K26.
**CakeHook** = the in-game hook: 60 FPS + mod enabling (drop `dinput8.dll`
+ `Plugins` folder into the 2K26 directory).
**Target:** WWE 2K26 primarily; file support back to 2K20.
**Price/access:** the Patreon post is **$0** (Price: 0 USD, published
2026-04-28). "Public Access is baking, File Exploration and there are no
gates for older games" — full functionality unlocks via Settings → Patreon
tab (paid). So **baking + file exploration are free**; the 3D viewer and
other features are Patreon-gated. **Download is a Patreon attachment — a
(free) Patreon account + login is required, which this lane could not
complete without a browser. Lead for the parent: have a browser agent grab
it with a free Patreon login.**
**Install:** per the post — drop CakeHook files (dinput8 + Plugins) in the
WWE 2K26 directory; CakeView is a standalone app. Mods go in
`WWE 2K26\Mods\Baked\Create\CAS\` (for CAS parts) and are baked with
CakeView. Current versions referenced by mods: CakeHook 3.0.2 (with a note
to use the 3.0.1 dinput8.dll), tested against game patch 1.20.
**Source links (PAGE SEEN):**
- https://www.patreon.com/PWMods/posts/cakeview-26-156735503
- https://prowrestlingmods.io (mod host; mods themselves are free, account
  via Steam login)
- PWM Discord: https://discord.gg/pwmods (also seen as
  https://discord.gg/ctUmSTueV3 in a community index)

**Limits:** closed source, no public repo (GitHub search for "cakeview"
returns nothing related). The free tier does not include the full 3D model
viewer. Game updates break CakeHook until PWM updates it (mods warn to use
matching versions; offline only for hook-based mods).

## 3. PWM Blender Tools / WWE2K_MDL addon ("Model Format") — THE core tool, Discord-distributed

**What it does:** The Blender addon that imports/exports WWE 2K `.mcd`
models (2K20+ format; `.mdl` in older games). This is the tool that
actually performs mask removal (delete/hide the mask mesh, re-export) and
body/face morphing (sculpt/shape-key in Blender, re-export) on 2K26
models. It adds an **MDL Tools** menu in Blender, including **Porting
Tools** (Port All / Simple Port) for cross-version ports. The Backporter
README documents its behavior precisely: its cross-version auto-redirect
detects a real target-version armature and rebinds meshes onto it; it has
a **confirmed bug wiring some attire-material texture pointers to the
wrong table entries** (the Backporter works around it by rebuilding attire
materials from templates); hair needs a weight transfer from the base
skeleton to show up in game properly after some ports.
**Target:** WWE 2K26 (current version); the addon family goes back to 2K22
(the PWM wiki lists "WWE 2K22 & 2K23 MDL Model Scripts" by HanleysFramer).
**Access:** **distributed through the PWM Discord, not on PWM's site, not
on GitHub** (confirmed by this hunt and the prior body-morph lane). The
CakeView post said "Blender Addon is in it's final tests today/tonight and
will follow afterwards" (April 2026) — it has since shipped via Discord.
**Lead for the parent: join https://discord.gg/pwmods and look for the
Blender addon / "Model Format" release channel.** Whether the current
addon build is free or Patreon-gated inside the Discord could not be
verified from outside — the PWM Discord has a `#Official-Patreon-Releases`
channel for subscriber downloads, but the addon was announced alongside
the free CakeView post, so it may be public. Verify on join.
**Install (from the Backporter README + porter notes):** install the addon
in Blender (Edit → Preferences → Add-ons, tick it on); Blender 5.1.0 used
by the porter author, works on older versions too; the Backporter needs
"any recent version your WWE2K_MDL addon supports."
**How mask removal works with it (the technique, from the PWM wiki +
porter notes + old-gen workflow):** extract the character's `.mcd` files
(CakeView/Aurora) → import `basemodel.mcd` + attire `.mcd` into Blender →
the mask is a separate mesh object (or part of the head/attire mesh) →
delete it, or hide it / unrender it → export `.mcd` → re-save `.mtls` in
MaterialEditor → bake with CakeView → test in game. For a character whose
mask is fused into the head mesh (no separate object), removal means
deleting those faces and either exposing the head mesh underneath (stock
models usually DO have a full head under the mask — e.g. Kane, Rey) or
grafting a donor head. Note the 2K20-era in-game glitch (randomize mask →
equip headgear → mask deletes) is NOT a 2K26 tool and misbehaves on
entrances; don't rely on it.
**Limits:** closed distribution; version-locked to Blender versions the
addon supports; the material-export bug above; hair physics/weights need
manual fixing after ports; no public docs outside the Discord + scattered
tutorials.

**Related, VERIFIED ON DISK:** `tools/pwm-porting-script-2k25-to-2k26.txt`
— community usage notes (Pastebin) for a Blender porter script that uses
these tools: **Port All** (pick a 2K26 base-model skeleton, it scans a
2K25 characters folder and converts everything, renaming attire files to
`Attire` / folder to `Default_Attire`) and **Simple Port** (one person at
a time: open 2K26 base model → open 2K25 model → Base Model Port → export
`.mcd` → import 2K25 attire → Attire Model Port → Export Attire & Auto
Rename). Caveat in the notes: "this is all trial and error, really."
Source: https://pastebin.com/eMTfjbVE

## 4. In-game WWE 2K26 Creation Suite — body + face morphing (official, no tool needed)

**What it does:** 2K26 itself added **body morphing** to Create-a-Superstar
(chest, upper/lower arms, stomach, back, shoulders, neck, buttocks, legs —
12 regions; 40+ body templates as starting points) and an **improved face
morphing interface**, plus two-tone hair blending, 200 CAW slots, 60 attire
layers + 40 head/body layers, 2,000 image slots. This is the source of the
real 2K26 morph data: the prior Bannon body-morph lane found the 12 regions
in `Body_Morph/` (pointer files) + `CASBodyAdjustments.jsfb` (8,850 records
of adjustment data, not yet decoded into per-region deltas) and proved
shared body topology between models (Stephanie ↔ Chyna), which is how
Bannon's own donor-blend morphs work.
**Limits (the catch):** morphing applies **only to created superstars** —
real in-game models are locked and cannot be reshaped in the vanilla game.
That lock is exactly what the codesprince trainer (§7) and the old
Cheat Engine attire-bypass (§8) attack. For Bannon, the in-game suite is a
reference + a data source (the `.jsfb` morph data), not the build tool —
Bannon's own `blend_bodies.py` / `swap_part.py` pipeline (see
`~/workspace/bannon-body-morphs/`) is the in-house equivalent and is already
proven.
**Sources (PAGE SEEN):**
- https://2k.com/games/wwe-2k/wwe-2k26/ringside-report/universe-and-community-creations/#creations
- https://www.operationsports.com/wwe-2k26-creation-suite-upgrades-add-body-morphing-and-60-layer-attires/
- https://2k.com/games/wwe-2k/wwe-2k26/ ("deeper body and face morphing tools")

## 5. Gorilla Model Formatter 1.1.2 — FREE, 2K25/2K24 → 2K26 model converter

**What it does:** One-click converter: pick a 2K25 (or 2K24) wrestler-mod
folder, press Convert, bake. Converts the wrestler model, skeleton and skin
weights to the 2K26 format, rebuilds materials, **carries over the hide
masks**, converts hair physics so hair swings and collides. No Blender
needed; source files are never changed.
**Target:** WWE 2K25/2K24 mods → WWE 2K26.
**Install/requirements:** needs **CakeView** (first run asks you to select
`CakeView.exe`). Windows.
**Access:** FREE Patreon post (v1.1.2 hotfix, 14 Oct 2026) — but the
download is a Patreon attachment, so a (free) Patreon login is needed.
**Lead for the parent** (same browser-agent grab as CakeView).
**Limits:** cloth pieces with their own data files, and physics files from
games older than 2K25, don't convert yet; custom base models without a
normal head and body are reported as not converted.
**Source links (PAGE SEEN):**
- https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636
- Gorilla Discord: https://discord.gg/e9r6WPMsSF

## 6. Gorilla Mod Manager 26 v2.0.18 — FREE, VERIFIED ON DISK

**What it does:** Free Windows tool for managing 2K26 PC mods. Manages
only the CAK mods you explicitly choose; organizes them into Main Game /
Clean / Recording / Mod Test profiles; switches setups without manual CAK
moving; turns individual mods ON/OFF; saves/restores a Last Working Profile;
"Mod Doctor" narrows down problem mods; pauses mod changes while 2K26 is
running; leaves unmanaged mods untouched. Workflow: open Gorilla before
2K26, choose/switch profile, play. It self-updates (v2.0.16+).
**Target:** WWE 2K26 (CAK mods).
**Install:** unzip, run the exe. No CakeView needed for managing (baking
still needs CakeView/TRIBUTE/Discovery).
**File:** `tools/gorilla-mod-manager-2k26-v2.0.18.zip` (21,950,891 bytes,
SHA-256 in MANIFEST.md). Archive verified: contains `Gorilla Mod Manager
26.exe` (23,587,328 bytes) + `GorillaReader.dll` + README.txt. Not run
(Linux VM).
**Source:** https://github.com/creeeper11111/gorilla-wwe-2k26-mod-manager
(release v2.0.18, 2026-11-17). Support: https://www.patreon.com/c/GorillaModding,
Discord https://discord.gg/e9r6WPMsSF
**Limits:** a manager, not an editor — it does not create or modify models.

**Sibling free Gorilla tool (not downloaded — Patreon attachment):**
GORILLA FINDER v1.0 (Price: 0 USD, 2026-10-30) — in-game search bar
(Ctrl+Space) for Moves, Entrances, Victories, Superstar. Nice-to-have, not
morph-related. https://www.patreon.com/GorillaModding/posts/173889931

## 7. codesprince WWE 2K26 PC Trainer (KG971_Dev) — PAID (~$30 reported), the CAW-unlock

**What it does:** A memory trainer for 2K26 PC (Steam x64) that includes
the closest thing to a shipped "morphs on real models" unlock:
- **"Add CAW Only Options to Edit a Superstar" [NEW]** — enables CAW-only
  options on in-game models, e.g. add hair to Austin or Roxanne Perez.
  **Savable.**
- **"Edit a Superstar Modifiers"** — edit characters the game normally
  locks (Cathy Kelley, Victoria D'Errico, etc.). **Savable** (not DLC you
  don't own).
- **CAW Layers Editor [NEW, from 1.09]** — add more than one of the same
  item type; mod materials for more items; bypass restricted entrance-only
  items onto ring outfits; bypass clipping items (force incompatible
  hair/jacket combos); **edit WWE Superstars' items, add Facial Hair and
  custom images on body/face**; export/import layers; mod colors, locations,
  shine; bypass the max item-points limit. Advanced users only — crashes
  if misused; back up the save (`remote` folder + `remotecache.vdf`).
- Also: height modifiers (CAWs + Superstars, auto-loads on launch), gender
  modifiers, unlock NPCs + auto save/load of NPC edits, Unlock Everything
  (not savable), entrance/victory editors, "Offline" Logo Injector,
  2-attire render hack, match/MyGM/Story Maker modifiers.
**Target:** WWE 2K26 PC/Steam (x64). Offline use recommended; online use
at your own risk (ban risk for memory editors; Denuvo-era game).
**Price/access: PAID — documented, NOT bought.** Shop comments confirm
purchases ("I bought the trainer, im waiting for it to be delivered", "i
just purchased the trainer") and one commenter quotes **30 USD** ("Porque
es tan caro???? 30 USD"). The trainer is delivered by email after purchase
("there is a tutorial sent when purchasing a trainer"). Price not verified
on the product page itself — treat ~$30 as reported, not confirmed.
**Why it matters anyway:** it proves the CAW-options-on-real-models unlock
is a *memory-edit* problem with a known, shippable solution, and its
feature list is the spec for what "full edit" means in 2K26. If Mars ever
authorizes the spend, this is the one paid tool most on-point for the
morph lane. Note the 2K19-era free equivalent was a Cheat Engine table
(§8) — no free 2K26 equivalent was found.
**Source links (PAGE SEEN):**
- https://codesprince.com/2026/03/19/pc-trainer-for-wwe26/ (full feature list)
- http://codesprince.com/shop/61/ (shop; purchase comments)
- Author on X: https://x.com/kg971_dev

## 8. Cheat Engine tables — free, but 2K26 coverage is thin

- **WWE 2K19 — "Bypassing Attire Restrictions with Cheat Engine" (Steam
  guide, free).** A CE script + table that lets you equip any item in CAW,
  bypassing item-conflict restrictions (the mask/headgear class of
  restrictions). Method: VEH debugger, attach to game, activate scanner in
  CAW, change attires to capture addresses, edit values. December 2025
  notice: the author is fixing scanner issues. 2K19 only — the technique
  does not transfer to 2K26 directly (different build, Denuvo).
  Source: https://steamcommunity.com/sharedfiles/filedetails/?id=2521304986
- **WWE 2K26 — `Send_WWE2K26.CT`** (by "Send"): unlimited MyRISE attribute
  points only. No CAW/attire unlock in it. Compatibility with later patches
  not established; players report anti-cheat interference. No download link
  verified this lane. Mentioned at https://www.cheats.co/game/wwe-2k26
- **2K20-era in-game glitch (not a tool):** randomize mask → equip headgear
  → game says you can't have both → mask deletes → remove headgear, mask
  stays off. Works for some characters (Kane, Mankind, Kalisto); Mankind's
  mask returns during entrances and hair unclips. GameFAQs thread:
  https://gamefaqs.gamespot.com/boards/270485-wwe-2k20/78112940
- **Denuvo note:** 2K26 ships Denuvo Anti-Tamper; exe-level tampering
  (memory editors, CE tables, trainers) is the category Denuvo targets,
  while file-based `.pac`/CAK mods via CakeHook-style injection are
  generally unaffected. That is why the file-based Blender route (§3) is
  the durable one and memory tools are version-fragile.

## 9. WWE2K26 Backporter (2K26 → 2K25) — FREE, VERIFIED ON DISK

**What it does:** Windows desktop app (Python + Tkinter, also shipped as a
standalone exe) that converts a 2K26 custom character mod folder into a
2K25 one: real skeleton rebinding via **headless Blender** (imports a real
unmodified 2K25 `baseModel.mcd` alongside the 2K26 source; the WWE2K_MDL
addon's cross-version auto-redirect rebinds the mesh), **hair-bone-chain
grafting** (so hair animates instead of going rigid), BaseModel materials
from a bundled generic 2K25 template (fixes a known head/eye_l/mouthbag
wrong-shader-type bug), attire materials rebuilt from known-good templates
(works around the WWE2K_MDL texture-pointer bug), multi-attire support,
folder renaming to 2K25 conventions, placeholder `.hpl` mask generation.
Confirmed working in-game across multiple real characters.
**Target:** WWE 2K26 → WWE 2K25 (backport direction — opposite of the
Gorilla formatter).
**Install/requirements:** Python 3.9+ on Windows (Tkinter; stdlib only, no
pip installs) OR just run the exe; Blender with WWE2K_MDL enabled;
MaterialEditor.exe + a `.ycl` editor for the two manual finishing steps
(re-export `.ycl` as 2K25; re-save `attire.mtls` + `basemodel.mtls`
alternating until `@ref` hashes populate — the files must sit under a path
containing a recognized game-folder name like `Characters`).
**Why it's in this hunt:** (a) it's the best *documented* worked example
of the WWE2K_MDL Blender workflow — its 161 KB
`blender_headless_convert.py` + 66 KB README show exactly how to drive the
addon headless, graft hair bones, and rebuild materials; (b) the direction
is reversible in principle — the same headless-Blender rebind pattern is
what a 2K25→2K26 or cross-version morph pipeline would use.
**Limits (from its README):** arms/shoulders/neck muscle bones
(Pec/Lat/Delt/Neck subdivisions) aren't remapped (dropped weight — that
mesh stays rigid at bind pose); no automatic clipping mask without a source
`.hpl` (legs may clip through tights until a real `.hpl` is hand-built in
Blender); texture-filename mismatches can pull a donor's texture; 3+
attires collide on the `_Alt_Attire` suffix; the `@ref` resave step is
mandatory and can take several passes.
**Files:** `tools/WWE2K26-Backporter.exe` (16,212,808 bytes) and
`tools/WWE2K26-Backporter-source-main.zip` (3,458,230 bytes). Exe verified
as PE32+ x64 GUI; source zip verified (full tree listed).
**Source:** https://github.com/detourneme/WWE2k26-Backporter (release
"latest", 2026-10-22).

## 10. Face / texture tools (face morphing's other half)

Face morphing in 2K26 is two things: mesh (Blender sculpt, §3) and texture
(the face texture carries most of the likeness). Texture-side tools:

- **Aurora Pipeline Studio (Dgran98)** — portable Windows workflow app for
  2K26 texture generation: **Luchador Mask Studio** (mask textures:
  `mask_color.png` / `mask_mask1.png` / `mask_nrm.png`, JSON mapping
  profiles with front safe area / eye surrounds / cheek-jaw flow / rear
  seam / crown zones, 6-view approximate preview), **Face Texture
  Studio**, **Tattoo Texture Builder** (`main_tattoo.png` /
  `design_mask.png` / `design_blur.png`). Organizes prompts, mapping
  profiles, previews, export handoff packs. NOT a DDS converter, NOT a
  renderer, NOT a Photoshop replacement — the workflow layer. Access:
  Patreon `dgranletmwo` (same author as Aurora Forge; download terms not
  verified this lane). Source: https://www.patreon.com/cw/dgranletmwo
  (PAGE SEEN).
- **WWE 2K26 Women's Gear Texture Builder — FREE, VERIFIED ON DISK.**
  Single-file static HTML app: per-muscle definition overlay, gear
  patterns, seam guides, export packs. Open in a browser, no install.
  File: `tools/wwe2k26-texture-builder-main.zip`
  (`wwe2k26_skin_builder_v5.html`, 46 KB). Source:
  https://github.com/robzilla79/wwe2k26-texture-builder (PAGE SEEN +
  downloaded).
- **Render-Maker.wwe.dev — FREE, VERIFIED ON DISK.** Custom render maker
  for 2K25–2K26, single-file HTML app (`RenderMaker6.html`). For character
  select-screen renders, not morphing — adjacent. File:
  `tools/Render-Maker-wwe-dev-main.zip`. Source:
  https://github.com/rinkv11-oss/Render-Maker.wwe.dev
- **LeeValentineXo face fixes (2K26, Patreon)** — Lip Gloss + Nostril Fix
  mods (the Nostril Fix covers discolored inner nostrils that appear with
  Face Photo Capture textures on CAWs). Install: CakeView/CakeHook, place
  under `Mods\Baked\Create\CAS\`, bake the Create folder. Shows the
  Face Photo Capture texture pipeline is live in the community.
  Source: https://www.patreon.com/LeeValentineXo/posts/update-wwe-2k26-166537869
- **Face Photo Capture / face-scan importing** — 2K26 supports face-scan
  importing for MySUPERSTAR; community face textures are built in
  Photoshop + DDS conversion (Aurora Forge's DDS converter covers the
  conversion step). No standalone free face-morph mesh tool was found.
- **In-game face morphing** — see §4 (improved interface in 2K26; patch
  1.10 fixed face morphing resetting after a slider adjustment).

## 11. Older-generation tools (2K19 and earlier — NOT 2K26, but the technique lineage)

These are the tools the old-gen mask-removal workflow was built on. They
do **not** work on 2K26's `.mcd`/CAK files, but the *technique* (unrender
the mask object) is the same idea the Blender route implements for 2K26.

- **ARC — Multipurpose I/O Tool (2KM ARC, dotGrx) — FREE, MIT,
  VERIFIED ON DISK.** Recursive archive I/O for WWE 2K games:
  one-click file injection (OODLE/ZLIB), archive
  deserialization/preview, mass batch deserialization, creating new
  archives from scratch, texture preview inside archives, drag-and-drop,
  last-gen archives supported. Handles PAC / texture / muscle / **mask**
  archives. File: `tools/ARC-Multipurpose-IO-Tool-1.8.4.1.rar` (4,966,932
  bytes; contains `ARC.exe`, Oodle `oo2core_6_win64.dll`, `texconv.exe`).
  Last updated 2022-04-13; release 1.8.4.1 (2021-09-08). 2K22-era and
  earlier — **not a 2K26 CAK tool**. Source:
  https://github.com/dotGrx/ARC--Multipurpose-I-O-Tool
- **CakeTools AlphaPreview (San847) — FREE, VERIFIED ON DISK.** Preview
  repo of CakeTools, a Qt GUI app for modding Visual Concepts/Yuke's
  files, starting with WWE 2K20. NOTE: the repo contains only a README +
  four sample 2K20 CAKs — no full source or binary. Historical interest
  only. File: `tools/CakeTools-AlphaPreview-master.zip`. Source:
  https://github.com/San847/CakeTools-AlphaPreview (fork
  `nothanley/CakeTools-AlphaPreview`, "CakeTools for WWE 2K20", updated
  2024-03-30, not downloaded).
- **reShape (Grix) — FREE, deprecated.** Barebones model editor for 2K
  games: import/export models, shader customization, **unrendering of
  unwanted objects** — the old-gen mask-removal primitive. Development
  ceased. Listed on the PWM wiki; no download link captured on the wiki
  page (page text only). https://prowrestlingmods.io/wiki/tools-scripts/model-object
- **X-Rey (tekken57) — PAID (commercial, per-game-year license).** View,
  export and import yobj + mdl model formats; inject facial animations;
  manipulate shaders; unrender unwanted objects; custom yobj objects
  (Ctrl+P); functions to set facial animations to neutral (2K18+); custom
  mesh import (beta, static objects + head meshes). X-Rey 4.x is the
  current line; "I create a new version of X-Packer and X-rey when a new
  WWE game is released, this requires a separate license." Contact for
  purchase via the Smacktalks thread. Smacktalks workflow note: for
  unrendering, use X-Rey's "turn off" feature, *not* the Anatomizer
  feature. (DESCRIBED — Smacktalks threads.)
- **Anatomizer — FREE (2K17-era).** Unrender model objects inside yobj
  files. Superseded in practice by X-Rey's turn-off feature.
- **X-Packer (tekken57) — PAID.** Extract/inject pac/pach/hspc/sdhc +
  texture archives. Per-year license like X-Rey.
- **PacEditor / PacTool — FREE (2K17-era).** Extract/inject pac/pach/hspc/
  sdhc (+ texture archives for PacTool). Smacktalks downloads.
- **CE Editor (Pozzum, PerfectPlex, Tekken57, AznBlusuazn) — FREE
  (2K17-era).** Edits **masking (hidden-area) information** in uncompressed
  `00CE.BIN` files; can import custom mask data from the mask export
  script. Companion: **Masking Display Import** (Tekken57) displays the
  masking info. This is hide-mask data, not face masks (§0).
- **YOBJ 3ds Max Importer (Xentax, Tekken57).** Import YOBJ/JBOY models
  into 3ds Max with correct bone weights. **Skeleton Tools (Grix):**
  reposition bones to match a custom armature; export skeletons to a
  YOBJ/JBOY-injection-compatible format.
- **Data Editor (Smacktalks, 2K17-era).** Create/edit `.moveset`, `.pofo`,
  `.team_info`, `.attire_names`; unlock alternate attires. No 2K26-era
  equivalent found — 2K26 data lives in `.jsfb` tables now.
- **WrestleMINUS for 2K20** — GitHub tool, read-only for 2K20 files.
  Mentioned on Smacktalks; not pursued (2K20-only, read-only).
- **Smacktalks index:** https://smacktalks.org/forums/topic/67375-info-thread-mod-index-pofomoveset-repo-tools-resources-and-tutorials/
  (2K17-era tools index; downloads are forum-gated).

## 12. Installers / ecosystems (how mods get into the game)

- **TRIBUTE 26 — PAID.** The other big installer: fully automates adding
  content (Create Character Wizard, bake, install). v1.0.0 shown April
  2026 with one-time browser activation. Patreon: `patreon.com/tribute2k`;
  Discord server id 1255082425600442438 (official TRIBUTE server, listed
  on discord.com). TRIBUTE 2.3 (for 2K24) is listed on PWM with 3,097
  downloads. Tutorials: zeepybee's "WWE 2K26 Character Mods & Alternate
  Attires Tutorial (TRIBUTE 26 Full Guide + Crash Fix)" —
  https://www.youtube.com/watch?v=acxyQfZAqDU (PAGE SEEN).
- **Discovery (dotDiscovery) / Meta 13 — mod platform + installer.**
  Hosts mods at `discovery.onl/<creator>/<id>`; its bake tool is "Meta
  13" (a zeepybee tutorial notes a shiny/black texture bug from Meta 13's
  Bake option, fixed by re-saving `.mtls` in CakeView's Material Editor).
  Patreon: `patreon.com/dotdiscovery`. Works alongside TRIBUTE (Gorilla
  tools support both). Free/paid tiers not verified this lane.
- **2KDAY (Whop) — PAID ($19.99 Premium Access).** Pre-built modded 2K26
  setup + tools/plugins. Not a tool source; skip.
- **Nexus Mods (WWE 2K26 section)** — a handful of files only (ReShade
  preset, VRAM bypass). No model/morph tools. GameBanana: no 2K26 modding
  presence found.

## 13. Adjacent tools found (not core, recorded for completeness)

- **MusicListEditor** (FangDWe, updated 2026-11-17; also
  james-wallace-ghub, 2K23/2K24) — editor for the `MusicList.jsfb` music
  loop table. Audio only. GitHub, no releases; source not downloaded.
  https://github.com/FangDWe/MusicListEditor
- **GFX Converter Tools [2K25]** (HotavioH, PWM, 9,232 downloads, cat:
  tool) — GFX/image conversion. Not downloaded.
- **Sound Factory / Discovery Audio Editor** — 2K26 custom entrance-music
  tools (replace audio files). Mentioned in guides; not verified.
- **First-Person Camera mod** (TheAceThatRunsThePlace, PWM, 2K26, 1,177
  downloads) — CakeHook plugin; useful as a *verification* tool (see your
  unmasked/morphed model from the wrestler's POV). Not downloaded.
- **WWE 2K26 VRAM Bypass** (imFrankenstein, Nexus) — bypasses the 6 GB
  VRAM startup check. Hardware workaround, not morphing.
- **WWE-2K26-Workbench** (Powderfufilter, GitHub) — config/optimization
  toolkit; its download link is **dead** ("currently unavailable") and the
  README reads generic/AI-written. Not downloaded, not recommended.

## 14. Discord leads (public invites found; not joined — no live browser)

| Server | Invite / link | Why |
|---|---|---|
| Pro Wrestling Mods (PWM) — official | https://discord.gg/pwmods | **Blender Tools / WWE2K_MDL addon distribution**; `#Official-Patreon-Releases`; modding help. THE first join. |
| PWM (alt invite from community index) | https://discord.gg/ctUmSTueV3 | Same community, alternate invite. |
| Aurora Forge (Dgran98) | https://discord.gg/pBuHF4mugQ | Aurora Forge support; ask about the dead GitHub repo + CAK Foundry. |
| GORILLA Modding Tools | https://discord.gg/e9r6WPMsSF | Gorilla Model Formatter / Mod Manager / Studio support; free + paid channels. |
| TRIBUTE (official) | discord server id `1255082425600442438` (listed at discord.com/servers/1255082425600442438) | TRIBUTE 26 tools + exclusive mods. |
| Smacktalks | via smacktalks.org (official server, invite on site) | Old-gen tools (X-Rey, PacEditor, Anatomizer) + wiki. |
| WWEGames (official 2K) | (official Discord, no invite captured) | Where 2K dev Cornell G revealed the body morphing; community creations discussion. |

## 15. YouTube / video tutorial leads

- zeepybee — "WWE 2K26 Character Mods & Alternate Attires Tutorial
  (TRIBUTE 26 Full Guide + Crash Fix)": https://www.youtube.com/watch?v=acxyQfZAqDU
- zeepybee — "WWE 2K26 FULL MODDING GUIDE! Install Belts, GFX, Music,
  Arenas & Ring Announcers" (TRIBUTE, CakeView, SoundFactory, Wwise);
  "WWE 2K26 Modding Tutorial: CakeHook + Tribute 26 + Cakeview (Hidden
  Arenas, Props & Entrances!)"; "How to Add Character and Alternate Attire
  Mods in WWE 2K26 | Meta 13" (channel id UCunKDHM7X0hQqM_ac5jZ6xw).
  Video pages not opened this lane — titles/descriptions seen via search.
- New Legacy Inc — "The Game Has Changed... (WWE 2K26 Mod Highlights)"
  (Tribute Modding team shout-out): https://www.youtube.com/watch?v=JA4dvnumlPk
- X21 — "10 WWE 2K26 Mods That Make 2K Look BAD!":
  https://www.youtube.com/watch?v=nQOI3X5n2Sk

## 16. What the PWM API search found (2026-11-22, raw in `pwm_mask_search_results.json`)

PWM's own search (list endpoint, `search=` param) — same method as the
prior body-morph lane:

| Query | Hits | Relevant |
|---|---|---|
| `mask` | 90 | Per-character mods, no tool. Notable: "Rey Mysterio 2k26 ported to 25, no mask" (njdestroyer, 2K25); "Jacob Fatu WM41 Attire With mask & No mask" (PIX2, 2K25, 507 dl); "Great Muta's Mask" (HADES2K, 2K25, misc); "El Grande Americano (Mask fixed)" (Breezus, 2K25); "Juan Cena / John Cena Lucha Mask" (LazyLobster, 2K25, 1,125 dl). |
| `unmask` / `unmasked` | 6 each | ALL Kane packs (2K22/23/24 + universal): SES_HEAD's "KANE PACK (UNMASKED)" 2K24 (668 dl), zeepybee's KANE PACK 2K23 (1,039 dl) + KANE 6-ATTIRE PACK 2K22 (977 dl). No 2K26 unmask mod, no unmask tool. |
| `Blender Tools` | 1 | Irrelevant arena mod. The addon is NOT on PWM. |
| `Model Format` | 0 | — |
| `tools` | 250 | Mostly noise; real tools: GFX Converter Tools [2K25] (9,232 dl), TRIBUTE 2.3 for 2K24 (3,097 dl). |
| `face morph` | 0 | — |
| `morph` (prior lane) | 7 | All irrelevant (Power Rangers "Morphin", Xenomorph). |

**Conclusion from PWM:** mask removal exists only as *per-character mods*
(someone already unmasked that wrestler by hand). There is no mask-removal
*tool* and no morph *tool* listed on PWM. The tooling lives in Discord
(Blender addon), Patreon (CakeView, Gorilla Formatter, trainer), and
GitHub (the downloads in `tools/`).

## 17. GitHub search log (for the record)

API searches run 2026-11-22 (unauthenticated): `wwe2k` (66 repos — top
hits all 2K14–2K17 recomp projects, matching the prior lane),
`wwe 2k26` (21), `wwe2k26` (8), `cakeview` (11, none WWE-related),
`caketools` (14 — San847 + nothanley previews are the real ones),
`ARC Multipurpose` (dotGrx found), `MusicListEditor` (2 repos).
`wwe 2k morph`: 0 repos (prior lane; consistent with this hunt).
`AuroraForge_WWE_PC-Game_Modding_Tool`: 404 via API + git + web.
No GitHub repo exists for CakeView, TRIBUTE, the PWM Blender Tools, or any
mask-removal/morph tool — those are all closed/Patreon/Discord distributed.
