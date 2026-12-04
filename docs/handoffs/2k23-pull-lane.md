# Handoff — 2K23 pull lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner correction 2026-11-23 08:13 EST: do NOT get 2K23 files from his
Steam install — that means starting over. Get the ALREADY-decrypted/extracted
files from elsewhere (community sources / repos / mod sites). Free only, no
paywalls, no game piracy. His Steam ownership is logged in the repos.

## What this lane did
- Pulled what exists in public: 19 files, 94 MB, staged at
  `~/workspace/bannon-2k23-pulled/` with a manifest.
- One real model file: `models/ch10002.pac` (36,608,000 B, from a SmackTalks Mega
  link) — verified a genuine 2K23 container (EPK8 header, PACH table, ZLIB inner
  files, readable `Hair_b00*` mesh names), sha256 `bf5eddeb…`. Wrestler identity
  NOT verified — the model lane must open it with CakeTools/ARC Tool to confirm
  the name.
- Data: six 712-byte `.pofo` files (The Rock, Roman Reigns 368, Becky Lynch 611,
  Charlotte 612, Omos 975, + blank template) + a 5-sheet value-lookup spreadsheet;
  `WWE2K23_SuperPofo_Full_CheatEngine.ct` (459,267 B); `pofo-data-values.csv`
  (554-row wrestler ID/slot/name table).
- Tools (free, verified releases): CakeTools v0.977a (55.1 MB), 2KM ARC v1.8.4.1
  (4.97 MB, MIT), MusOTron (266 KB, BSD-3). NOTE: the clips lane later found
  v0.977a is a 2021 build, NOT a verified 2K23 tool — do not call it one.
- Reference docs written: menu structure reference + full John Cena Showcase
  reference (all 14 matches + 3 bonus, every objective, every unlock).
- **Headline finding: no extracted 2K23 menu files, Showcase files, animation
  clips, or texture sheets exist anywhere public.** Everything in 2K23 lives inside
  `bakedfile*.cak` archives; modders share only individual mods. The `animations/`
  and `textures/` folders are empty — a real finding, not a failure to look.
- Two repo-reported items whose files could NOT be located on disk: the Perry
  Saturn 2K23 mod (78,449,271 B, SHA on record) and the Hawk 2K23 attire (open
  PR #342) — treat both as reported, not in hand.

## What is landed vs what is still workspace-only
- NOTHING from this lane is in the repo yet. All 19 files are workspace-only at
  `~/workspace/bannon-2k23-pulled/` (94 MB, mostly the 36.6 MB `.pac` + the 55.1 MB
  CakeTools release). Binaries cannot go through the text-only connector.
- Route for the files: the `.pac` model + tools go via GitHub Release / LFS or the
  merge-runner workflow fetching from TerraBox/TorBox — the parent decides; the
  manifest (`MANIFEST.md`) lists every file with size and sha256.
- The two reference docs (menu + Showcase) are text — staged as docs by the
  land-everything sweep.
- **Still gated (needs an owner decision, do not re-ask casually):** real 2K23
  menu/Showcase files + animation clips + texture sheets only exist inside a 2K23
  install's `.cak` files. No other source for them exists. The owner has to revisit
  the Steam-install question before that work can happen.
- Sources needing a browser/login step (exact URLs in the manifest, not pulled):
  PWM (free account — Baron Corbin '23, Roman Reigns WM39 character PACs), PWM
  Patreon CakeTools v1.03, Nexus Mods (Bray Wyatt PAC), DeviantArt DexPac (rigged
  Roman Reigns + Kurt Angle Blender models), a GTA V conversion of 2K23 Cody
  Rhodes (download link failed — needs a live browser), Steam Workshop 2K23
  menu-background video (video only).

## Next step
Parent routes the 19 staged files (Release/LFS or runner fetch). Highest-value
browser step next: CakeTools v1.03 + PWM login to pull 2–3 named character PACs.
Then the owner decision on the Steam-install question for the real menu/Showcase
files.

## Owner rules that apply
- Free only. No paywalls, no buying, no game piracy. Do not buy CakeTools v1.03
  (PWM Patreon) — free route only.
- Never touch his Steam install unless he says so — that route means starting over.
- If something is not in hand, say exactly what file, where it lives, and what
  opens it — no vague "blocked" labels (owner callout 2026-11-23 09:43 EST).
