# Wrestling Empire: modding + save format (for extraction doc §3)

Lane W3, 2026-11-19. Summarised in our own words from the game's own
documentation, banked in game-reverse-engineering
(`teardown/wrestling-empire/docs/`): the v1.8.0 instruction manual and the two
modding guides (Creator + User). Nothing here is copied verbatim; page facts
are paraphrased. The decompile facts this connects to live in
`docs/MDICKIE_STEAM_EXTRACTION.md` and `docs/MDICKIE_UE_MAP.md`.

## 1. The two kinds of mod

Wrestling Empire mods split into two kinds, and the split matters for what
Bannon can learn from each:

- **Code mods** change the game's behaviour. They are built on the BepInEx
  plugin framework (C#, with the Harmony patching library) and ship as a DLL
  dropped into the game's `BepInEx\plugins\Manual` folder. Writing one means
  reading the game's obfuscated code, which is why the creator guide points at
  the BepInEx docs, the Harmony docs, and a template mod project rather than
  teaching it directly.
- **Content mods** add or replace assets — costumes, faces, entrance themes,
  characters — without code. They are plain structured files loaded by WECCL
  (the Wrestling Empire Custom Content Loader), which is itself a code mod:
  a BepInEx plugin that teaches the game to load outside content.

The practical consequence for extraction work: **WECCL is the seam**. Anything
a content mod can add or override is a file format the game reads at runtime,
which is exactly the surface Bannon's extraction tooling needs to understand.

## 2. Content-mod layout (WECCL)

A content mod is two folders under the Manual plugins folder:

- `Assets/` — new content. Any audio file placed here becomes a new entrance
  theme; faces go in subfolders by gender (e.g. `face_male/`).
- `Overrides/` — replacements for shipped assets, named after the asset they
  replace (promotion logos, theme music).

The full per-feature file layout is documented in WECCL's own online docs
(ingoh.net/weccl/docs); the creator guide defers to it rather than repeating
it. When Bannon's extraction doc needs the exact override filenames, that
WECCL documentation is the next source to pull — it was not in the banked
PDFs.

## 3. Publishing (Steam Workshop)

Mods reach players through the Steam Workshop (app 1620340). The game ships a
bundled uploader, launched from the mod launcher. A published mod folder has a
required icon image (256x256 suggested) at its root and a `plugins/` folder
holding the Assets/Overrides (or the DLL, for a code mod). Two rules the guide
stresses:

- **Bump the version number on every update**, or subscribers never receive
  the update automatically.
- **Content mods must declare WECCL as a required Workshop item**, so
  subscribers get the loader along with the content.

Mods can also be installed by hand from outside the Workshop (Thunderstore is
named): download the zip, copy its `plugins/` contents into
`BepInEx\plugins\Manual`. Running the game once with mods enabled creates the
folders the manual install needs.

## 4. Save files

The save is a single binary file, `Save.bytes`, in the platform's
Unity persistent-data folder:

- PC: `[User]\AppData\LocalLow\MDickie\Wrestling Empire\Save.bytes`
- Android: `InternalStorage/Android/data/com.MDickie.WrestlingEmpire/files/Save.bytes`
- Switch: through the system Data Management save transfer (no direct path)

Steam can back the save up to its cloud for use across devices. WECCL, from
version 1.7, keeps modded play separate: it writes a second file,
`ModdedSave.bytes`, alongside the vanilla save, and creates its own automatic
backups (which the user guide says to treat as a last resort only). Modded
saves that reference custom content do not load in the unmodded game, and
removing a mod whose content is still assigned to characters in a save breaks
things — the save stores references into the modded content, not copies of it.

For Bannon's extraction work this means: **the save is the ground truth for
per-wrestler data** (the decompile's Atlas/World/Progress classes describe
what the save holds — owners, fans, likes, rosters, title histories — and the
save is where those values live for a real universe). The byte layout itself
is not documented in these PDFs; it has to come from the decompile's
save/load code or from parsing a real `Save.bytes`.

## 5. Configuration + troubleshooting (what breaks, and how it shows)

- Code-mod settings live as text files under `BepInEx\config`, editable in
  any text editor, and some are also changeable from the game's options.
- Mods only load when the game is started from its modded executable (Steam
  offers the modded launch when Workshop mods are subscribed). A console log
  appears at launch; a healthy mod prints that it is loading, with no errors
  after it.
- Two failure signatures the guide names: a type-load error means the mod was
  built for a different game version (update or remove it); an index-out-of-
  range error inside the save code means the save data itself is broken
  (restore a backup). Both are useful diagnostics when Bannon's own tooling
  touches WE saves or mod files: a save that fails to parse is a broken save,
  not a broken parser, until proven otherwise.

## 6. The territory rules the Manual states (Atlas grounding)

The Manual's Territories and Invasions sections state the seize rules the
Atlas implements (native `bannon_atlas.h`, UE promotion manager):

- **Seize by show:** travel to a neighbouring territory and set an attendance
  record there, and the territory becomes yours. Travel is neighbour-only
  (charter a flight from a territory you own to one next to it), which is why
  Bannon's seize check requires a border.
- **Seize by war:** invading a rival territory can trigger an inter-
  promotional war — a 6-match showdown in which the relevant champions are
  automatically put forward. The winning brand seizes the territory
  regardless of attendance. Entertainment stops being the goal; every
  wrestler fights to win, and each win raises the winner's profile while
  damaging the loser's.
- **Territory pressure:** each region has likes and dislikes that reward
  adapting your style; some regions pay better than others; every wrestler
  has a home territory where they are more welcome. Invading successfully
  improves your show's ratings and damages the rival's — but a brand's
  following slowly wanes if it never revisits its own territories, and
  holding many territories costs more to maintain (weekly expenses scale
  with territory count). Spreading too thin weakens the brand on every front.
- **Attendance model:** only half a territory's fans turn up on reputation
  (company + champion) alone; the rest is earned segment by segment through
  the show, scaled by how entertaining each segment was, who was in it, and
  the reach of the company and its champion. Talent are paid per appearance
  (full fee per match wrestled, half for a manager/referee appearance).

Two of those are NOT yet modelled in Bannon and are follow-ups, not gaps in
this lane: fan decay for neglected territories, and territory-count-scaled
weekly expenses. The record-seeding (a territory's attendance record starts
at its fan count) is Bannon-original — the banked Atlas.cs carries no record
array — and is the first thing to re-check when the un-pulled match-engine
files land (see `docs/MDICKIE_STEAM_EXTRACTION.md` §2).

## 7. Sources

- `Manual.pdf` — Wrestling Empire v1.8.0 instruction manual (Save Data,
  Territories, Invasions sections; changelog notes on the modded launcher,
  Steam Cloud saves, and the .NET 6 runtime the Workshop uploader needs).
- `Modding Guide (Creator).pdf` — code vs content mods, BepInEx/WECCL,
  folder layout, Workshop upload rules.
- `Modding Guide (User).pdf` — Workshop install, manual install, save
  backup (`Save.bytes` / `ModdedSave.bytes`), config, troubleshooting.

All three banked in game-reverse-engineering,
`teardown/wrestling-empire/docs/`. The WECCL online documentation
(ingoh.net/weccl/docs) and the BepInEx/Harmony docs are the next pulls for
exact override filenames and plugin API detail.
