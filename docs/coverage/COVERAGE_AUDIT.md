# Bannon Coverage Audit — what percentage of everything is wired up?

**Date:** 2026-11-20 ~21:10–23:30 EST (snapshot — lanes are actively working; numbers will move)
**Auditor:** coverage-audit coordinator + 5 audit lanes (read-only; no repo writes, no downloads)
**Question (Mars, 2026-11-20 ~21:04, asked twice):** "what percentage of everything — all the files, all the different games I've mentioned, all the source files — do we have wired up 100% in this game, and from where we are to 100% completion?"

## Headline

**~8% wired up overall.** That is the mean of 45 per-game content-surface scores
(each game = one unit, scored on how much of its full pull is actually working
in Bannon's engine). It is an estimate built from per-game evidence, not a guess
— the full table is below, and every game's number has a method line behind it.

Two harder numbers bound it:

- **~0.3% of source files are literally loaded by the engine** — 522 source-game
  files (322 MDickie world GLBs + 96 Tekken 7 clip JSONs + 54 Tekken 5 Devil
  Within clip JSONs + 4 No Mercy GLBs + 46 AKI clip JSONs) out of ~195,000
  files in hand. This is the strict floor. It is low because most wiring so
  far is Bannon-original systems *modeled on* the games (grip physics, Shot
  Caller, balance controllers), not source files dropped into the engine.
- **1 of 88 Steam games wired (partial)** — Wrestling Empire only. 7 more are
  in a repo, 2 are tooling-only, 78 have not started.

**The single biggest finding is not a sourcing gap — it is a merge gap.**
Most of the work that would raise the percentage is DONE and sitting on open,
unmerged branches (~40 PRs). Merging what already exists is worth more than any
new extraction. The second finding: the game Mars plays comes from the
`muse/web-upgrade` branch lineage, NOT `main` — main's engine file (Oct 27)
contains zero No Mercy content and none of the November work.

## Method

- **"Wired 100%"** = the game's content or systems are actually working in
  Bannon's playable web engine (`BANNON_v150.html` on `muse/web-upgrade` @
  `2bf2c80e`, 4,319,578 B, blob-verified against GitHub). A brick present in
  that file, or a mechanic live in it. Open-PR content counts as **0% wired** —
  it is not in the game the player gets. "Studied for a research doc" is NOT
  wired. Arcade-playable (a game running in the emulator arcade) is NOT
  Bannon-wired — it is recorded separately.
- **Per-game %** = the audit lane's judgment of that game's full pull (files →
  repo → working in engine) actually live, with a method line per game in the
  lane reports. These are content-surface scores, not file fractions.
- **Overall ~8%** = simple mean of the 45 per-game scores (381 / 45 = 8.5%).
- **In-hand file counts** measured with `du --apparent-size` (logical bytes)
  and file counts on disk + the Oracle VM; repo state verified live via the
  GitHub API (PR states, branch existence, tree/blob SHAs).
- **Caveat that matters:** Mars reported the web game unplayable on his phone
  (Nov 20). These %s are code-presence scores, NOT live-play-verified. No
  per-brick runtime verification log exists (the Nov 20 gate run was blocked
  by an execution-risk flag). If a brick is present but the game doesn't play,
  the honest number is lower.

## Per-game table

| Game | Files in hand | In the repo | Wired 100% in game | % wired |
|---|---|---|---|---|
| **WWE 2K26** | 118.8 GB raw; 5 CAK catalogs (51,899 files / 50.92 GB); 120 GLBs; full lanes | Raw push 5–7% by bytes; 8 open PRs; 4 streams local-only (branches 404) | Style/parity only (controls/HUD/entrance order from merged #96/#102/#106). Zero 2K26 data live. | ~10% |
| **WWE 2K25** | ~0 (0.4% repack + 1 unextracted Andre Chase mod) | Nothing | Nothing | 0% |
| **WWE 2K24** | 3 retro Orton mod attires, converted + verified | Nothing | Nothing | 0% |
| **WWE 2K23** | 1 unextracted mod (Perry Saturn, 75 MB) | Nothing | Nothing | 0% |
| **WWE 2K22** | 4 `.mdl` models on VM (Vader, Andre, Jamal, Nakamura partial) | Nothing (map refs only) | Nothing | 0% |
| **WWE 2K20** | None (34 PACs located, never downloaded) | Nothing | Nothing | 0% |
| **WWE 2K19** | 163-PAC arena index + 8 GLBs + 175-move IK study + PAC toolchain | 6 open PRs | 4 Unreal venue defs only; 0 in web game | ~5% |
| **JOEMASHUPS / community mods** | 31 verified textured GLBs (19 chars) + 3 unconverted mods | Nothing — no PR exists (payload staged) | Nothing | 0% |
| **WWF No Mercy** | ~1.2 GB: full ROM + 5,788-clip bank + 58-row AnimID map; 11 canon targets as LOW parts | WH merged #1759/#1755/#1757; Bannon all open (#137, #127, #156, #152) | 4 models + 12 clips (live deployed build only, not main) | ~5% |
| **Virtual Pro Wrestling 2** | ~460 MB: ROMs, teardown, 1,515-move join | All open (WH #1769/#1784; Bannon #128/#165) | 5 moves via shared AKI clips; 0 models. English Complete playable in arcade (not Bannon-wired) | ~1% |
| **Virtual Pro Wrestling 64** | 1,515 files: ROM, 539 models parsed, 12 wrestlers assembled as OBJ + movesets/anims decoded | Nothing — 0 PRs in either repo | Nothing (not even in arcade) | 0% |
| **King of Colosseum II** | ~28 GB local + ~11 GB VM; English + Hybrid ISOs live; 4,018/4,021 strings, 3,019/3,022 move names translated | Open (WH #1770, 354 files; Bannon #165 catalog only) | 0 — MVS motion format has no decoder | 0% |
| **Toukon Retsuden** | 5.7 MB local + 1 GB VM; tr1-fullen.chd 372 MB, chdman-verified | Open (WH #1783, 35 files) | 0 in Bannon. Arcade flip to playable is provisional, live test pending | 0% |
| **Fire Pro Wrestling** | Full game on VM: 4.8 GB / 7,771 files; local only indexes + PULL.md (1,792-file C# decompile location unknown) | README only (1,922 B) | 0 | 0% |
| **Wrestling Empire v1.8.0** | Full v1.8.0 decompile (86 .cs, 212,870 lines, 43 classes identified); 322 MDickie GLBs | Decompile in game-reverse-engineering; Bannon PRs #119/#120/#140/#181/#182/#186 all open | LIFE/UNIVERSE/LEGACY/GODWITHIN/WORLD bricks live; v1.8.0 deltas (zones, vehicles, houses, clauses, gauge, camType) all in open PRs. `nearestNPC` bug live: TALK/BRAWL buttons dead until #186 merges | ~55% |
| **Hard Time (2007)** | 18 `.bb` files (798 KB); HT3 catalog + 137 GLBs | No 2007 files in repo; theme/layout in open #181/#182 | 2007 systems 0%; HT3 world assets (JAIL/CITY) wired | ~15% |
| **28-game MDickie Blitz3D source** | 436 `.bb` files, ~614K lines (44.9 MB) | 0 `.bb` in repo (old policy, predates Mars's rule change); 16 wm2008ce ASTs + 191-move catalog | wm2008ce partially; other 27 games studied-only | ~10% |
| **Tekken 5 / Devil Within** | No ISO. Recomp docs + Tekken5_Tools + full content doc (30 mobs, 5 stages, 40 Evil Symbols) | Pantera 54 DW moves + 54 clips on web-upgrade; mode in open PR #186 | Pantera's 54 DW moves animate; mode PR-only; models ISO-blocked | ~35% |
| **Tekken 7** | 9,550 files in GRE (216 GLB models, 1,138 textures, all-characters motbin JSONs) | King movesets on web-upgrade (Pantera + Yukihyō, 166 moves each, 96 clips, 100% coverage); 216 GLBs NOT in Bannon repo | King's moveset animates for 2 wrestlers; 0 models wired; stages/UI unmerged | ~40% |
| **Tekken 8** | 2 ninja mods just landed (24.8 KB zip = redirectors only, no mesh; 147 MB Yoshimitsu RAR unextracted) | T8 moves data-only (82 moves, 0 clips) | 0 as models. No UE5 `.pak`→GLB pipeline exists anywhere | ~5% |
| **Urban Reign (+ Redux)** | WH teardown 3,981 files / 1.49 GB (72 GLBs, 829 clips, 484 named moves, 7 stages); converter built, 829 clips decode clean | Staged on web-upgrade (commit e1f55d52, 156,829 additions); Tier 0 push still blocked (branch 404) | Nothing wired — 0 references in the engine | ~5% |
| **Gang Beasts** | VM full install 1.28 GB; 4 MB / 1,436-file decompile extract survives locally | Study landed; PR #173 + #144 open | Brick 78 (active grip tension) live; grab/KO vocabulary in open PRs | ~35% |
| **Human Fall Flat** | VM 2.23 GB (54% partial per S5 doc, unverified); no local decompile tree | Study landed; PR #173 + #144 open | Brick 92 (grip decay) live; balance controller in open PRs | ~30% |
| **Toribash** | VM 388 MB | Nothing (no docs, no PRs) | Bricks 71 + 83 live (slam injection, joint hardening); zero game content | ~25% |
| **Toribash Next** | Nothing (empty placeholder dir on VM) | Nothing | Nothing | 0% |
| **Party Animals** | Nothing (not owned) | Nothing | Nothing | 0% |
| **AEW Fight Forever** | Nothing (not owned) | Nothing | Nothing (2 comments only) | 0% |
| **Action Arcade Wrestling** | Nothing (not owned) | Nothing | Nothing | 0% |
| **RetroMania** | Nothing (not owned) | Nothing | Nothing | 0% |
| **Wrestle Bounce** | Nothing (not owned) | Nothing | Nothing | 0% |
| **TNA iMPACT! (2008)** | Nothing (not owned) | Nothing | Nothing | 0% |
| **Drunken Wrestlers 2** | Nothing (owned on Steam, 7.5 hrs — empty placeholder dir) | Nothing | Nothing | 0% |
| **Pro Wrestling X** | Nothing (owned on Steam, 55 min — empty placeholder dir) | Nothing | Nothing | 0% |
| **Overgrowth** | VM 7.96 GB (largest alt-source) | Nothing | 4 bricks live (58/70/82/124 — stability/feel); zero content | ~30% |
| **Neckbreaker** | No game files exist (unreleased); 261 MB research (frames/audio) | Deep-dive landed; PRs #167/#180/#144 open | Design DNA partially live (active ragdoll, overexertion gate); no files to wire | ~25% |
| **Ultra Violence Pro Wrestling** | No game files exist (cancelled May 2026); 1.2 GB research (audio/transcripts/design doc) | Deep-dive landed; PRs #123/#167/#180 open | BANNON_SHOTCALLER live (7 spots) — the only signature mechanic actually working | ~40% |
| **Casual Pro** | VM 815 KB (docs only); study doc landed | Study landed; PR #144 open | Nothing wired — studied only | ~10% |
| **TRAUMA** | VM 1.21 GB raw | Nothing | Nothing (the 46 "trauma" hits are the English word) | 0% |
| **Skyrim** | Tooling/docs only: 43 MB / 672 files (xEdit, 13 UESP docs, nif.xml, BAE, BA2 spec). No game files | None (0 PRs) | 0. God Within mode is MDickie-derived, not Bethesda. Baseline for Mars's Bethesda-save order | 0% |
| **Fallout (series)** | Tooling only (xEdit FO3/FNV/FO4/FO76 defs, BA2 spec). No game files | None | 0 | 0% |
| **GTA V** | 2 peds in hand (Jay-Z head-only 1.1 MB; Kanye full ped 27.6 MB), unconverted | Docs only (PR #183 build queue) | 0. No Sollumz, no Blender, no `.ydd`→GLB ever run here | 0% |
| **GTA VI** | Nothing (console-only, no PC/tools — Kodak NPC unpullable) | None (PR #183 explicitly excludes it) | 0 | 0% |
| **Shadow of War** | No files anywhere (owned, 6.9 hrs, never pulled) | Nemesis-inspired header in open PR #149 only (native, unmerged) | 0 in web engine | 0% |
| **Yakuza 0** | Big teardown IN HAND in GRE: 24,106 files / ~846 MB (battle params, Kiryu+Majima GMT movesets, heat-action tables) | Landed in game-reverse-engineering; 0 Bannon PRs | 0. Heat actions → Spirit Actions untouched | 0% |
| **Red Faction: Guerrilla** | Nothing (owned twice, never pulled) | None | 0 (destructible barricades are Bannon-original) | 0% |

**Mean: 381 / 45 = ~8.5% → ~8%.**

## Group summaries

| Group | Games | Mean % wired | Headline |
|---|---|---|---|
| WWE 2K series | 8 | ~5% | 2K26 is ~10% (style only, zero data live); everything else 0–5%. The work exists on open PRs + local staging. |
| AKI/N64 + Japanese | 6 | ~1% | Huge in-hand holdings (KoC2 49k files, VPW2 28k, No Mercy full ROM) but ~nothing in the engine. No Mercy is the only game with anything wired. |
| Brawlers + indies | 18 | ~11% | Physics-feel bricks live for 4 games + Shot Caller; 9 games at 0% with nothing in hand. |
| MDickie + Tekken | 6 | ~27% | Highest group — WE systems live, Tekken movesets animate. Held back by open PRs + the Tekken 5 ISO gap. |
| Bethesda + GTA + systems | 7 | 0% | Nothing wired. Yakuza 0's 24k-file teardown is the biggest ready-to-wire asset in the whole audit. |

## Steam library — 88 games

1 wired partial (Wrestling Empire), 7 in repo (Fire Pro, Gang Beasts, Yakuza
Kiwami, Nioh, WWE 2K19, TEKKEN 7, Yakuza 0), 2 tooling-only (Skyrim SE,
Fallout 3), **78 not started**. Of the 9 named picks (6 full-pull + 3
systems), only 2 are in hand (TEKKEN 7, Yakuza 0) and 0 are wired.

## Top 10 gaps (by size / impact)

1. **The merge gap — the biggest gap in the whole audit.** ~40 open PRs hold
   most of the wired-ready work: 2K26's 8 PRs, WE #119/#120/#140/#181/#182/
   #186, VPW2/KoC2/No Mercy PRs (#128, #137, #165, #1769, #1770, #1783,
   #1784), movement #173, physics #144, UVPW #123, exertion #160–163, and
   the JOEMASHUPS payload (31 verified GLBs) with NO PR at all. Merging
   what exists is worth more than any new extraction.
2. **2K26: 8 of 14 CAKs uncatalogued** (51, 56, 57, 60, 61, 80, 90, 100 —
   contents unknown); raw push only 5–7% by bytes (~54 batches remain for
   the FitGirl bins); 4 staged streams (models/CAW/arenas/movesets) are
   local-only, branches 404.
3. **KoC2's MVS motion format has no decoder** — blocks all 955 KoC2 moves
   from ever playing in-engine. (Community-cracked rule: check the modding
   community first — Mars 2026-11-20 ~22:13.)
4. **Yakuza 0: 24,106 files / ~846 MB in hand, 0% wired** — including the
   exact heat-action tables Bannon wants for Spirit Actions. Pure wiring
   gap, sourcing done.
5. **No Tekken 5 ISO** — blocks all real Devil Within models and motions.
   Mars's own disc/ISO (SLUS-21059) is the only route; asked, unanswered.
6. **No Tekken 8 UE5 `.pak`→GLB pipeline** — gates both Trap Shinobi ninja
   mods. The T7 pipeline is UE4-only; no repak/umodel/FModel tooling is in
   the workspace. (Conversion lane just started.)
7. **No GTA V `.ydd`→GLB pipeline** — 2 peds in hand, no Blender, no
   Sollumz, no conversion ever run here.
8. **VPW64: 12 assembled wrestlers + full moveset/anims decode, 0 PRs** —
   the easiest new win in the audit. Raw material is complete; it never
   left the workdir.
9. **Alt-sources push not started: ~13.1 GB in hand, out of the repo**
   (Overgrowth 7.96 + HFF 2.23 + Gang Beasts 1.28 + TRAUMA 1.21 +
   Toribash 0.39 GB), sequenced behind the raw 2K push.
10. **9 brawler/indie games at 0% with nothing in hand** — Party Animals,
    AEW Fight Forever, Action Arcade Wrestling, RetroMania, Wrestle Bounce,
    TNA iMPACT! (2008) not owned at all; Drunken Wrestlers 2, Pro
    Wrestling X, Toribash Next owned on Steam but sitting as EMPTY
    placeholder dirs on the VM (a single Steam download each moves them
    from 0% to "in hand").

## Caveats and flags

- **Main vs web-upgrade:** the game Mars plays comes from the
  `muse/web-upgrade` lineage, not `main`. Main's engine file (4,158,043 B,
  last push Oct 27) has zero No Mercy content and none of the November
  work. `moveset_sources.json` + all baked clips live only on
  `muse/web-upgrade` — the engine's CDN fallback points at `main` and
  404s, so the game only works served from a `web-upgrade` checkout.
- **No live-play verification:** Mars reported the game unplayable on his
  phone. All %s are code-presence scores. No per-brick runtime
  verification log exists.
- **Live bug:** `nearestNPC` is not exported on web-upgrade, so God
  Within's TALK (QUEST) and BRAWL buttons silently do nothing. PR #186
  fixes it; unmerged.
- **Record corrections:** `STEAM_LIBRARY.md` claims TRAUMA, Toribash, and
  Toribash Next were "already being pulled" — zero evidence found (no
  dirs, teardowns, or PRs). PR #1770's title says 49,214 files but the PR
  has only 354 changed files — needs reconciling. INVENTORY.md claimed
  Skyrim isn't in the Steam list — it is (#3 by playtime, 77.4 hrs).
- **Toukon's arcade "playable"** is a provisional VM-only flip awaiting a
  live browser test — do not report as verified playable yet.
- **Fire Pro's 1,792-file C# decompile** is recorded in PULL.md + indexes
  but its files weren't found locally — location unknown, not counted
  as in-hand.
- **Numbers are moving:** the bolt-in coordinator is actively pulling
  Tier-0 bf02 tables; the Tekken conversion lane just started; the deploy
  coordinator is merging the WE theme/layout heads. Re-run this audit
  after the next merge wave.

## Evidence index

Lane reports (all in `~/workspace/bannon-coverage-audit/`):
- `coverage-2k.md` — WWE 2K series (2K26 numbers reused from the bolt-in
  coordinator's sweep doc, not redone)
- `coverage-aki-jp.md` — AKI/N64 + Japanese
- `coverage-mdickie-tekken.md` — MDickie + Tekken
- `coverage-brawlers-indies.md` — other fighters/brawlers + indies
- `coverage-bethesda-gta-steam.md` — Bethesda + GTA + systems + Steam library

Engine verified: `BANNON_v150.html` on `muse/web-upgrade` @ `2bf2c80e`
(4,319,578 B, blob SHA `593e7966…` matches GitHub). Repo state verified live
via the GitHub API (PR states, branch existence, tree/blob SHAs). Sizes via
`du --apparent-size`.
