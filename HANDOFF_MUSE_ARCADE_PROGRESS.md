# Handoff: Universal Console progress (was: Bannon Arcade)

Date: 2026-11-19. Branch: `muse/wrestling-arcade` (off main @ `6ff1f7847`).
Owner: Mars. This doc is the arcade lane's side of the handoff so BannonBot
(Grok Bot) and the other lanes can see what exists and stay out of each
other's way. Do not merge this branch without Mars's visual confirmation.

## What the console is

A web page (or pages) in this repo where Mars can play, on his phone, ALL of
his games from all consoles and platforms — one universal console. It grew
from the Bannon Arcade (a tribute to the wrestling games Bannon is built
from) after Mars asked for the same thing for everything he owns: N64,
PlayStation, PS2, GameCube, Xbox 360, PS3, PSP, and his Steam games. The
wrestling arcade is still in there — it's the core of the library, not a
separate thing.

## Status (2026-11-19)

### Universal Console — step 1 (2026-11-19 ~17:10–17:30, Mars approved)

Mars's directive (~17:10): a universal console — one place to play ALL his
games from all consoles/platforms, like the Bannon Arcade but universal. He
rejected the "can't play" tiers as final ("We can figure out ways to play
all the consoles and games that you said I can't play") — the path for the
heavy consoles is streaming (his PC runs the game, his phone is the screen),
not the browser.

- Library merged: arcade 18 + cloud-console 10 = **26 games** (No Mercy and
  WrestleMania XIX were in both, so 8 new). 9 playable in the browser (7
  N64 + Tekken 3 + Street Fighter EX2 Plus on PS1), 12 desktop, 5 coming
  soon.
- New playable games: **Tekken 3** (PS1, PCSX ReARMed, single .chd
  converted from BIN/CUE with `chdman`) and **Street Fighter EX2 Plus**
  (PS1, .chd). New desktop games: Urban Reign + Soulcalibur II (PS2),
  Dead or Alive 4 (Xbox 360), Virtua Fighter 5 + Tekken Tag Tournament 2
  (PS3), all with `guides/desktop-emulators.html` (PCSX2 / Xenia / RPCS3).
  **Tekken 6** (PSP, 856 MB .iso on the server) is coming soon — PPSSPP
  needs threaded mode, which needs https.
- `play.html`: the N64 layout picker now only appears for N64 games; PS1
  (and other cores) use EmulatorJS's own touch controls. File picker
  accepts `.bin`, `.cue`, `.chd`, `.iso`, `.cso` as well as the N64
  formats.
- New guides: `guides/desktop-emulators.html` (PCSX2 / Xenia / RPCS3) and
  `guides/streaming.html` (Steam Link, Sunshine + Moonlight, Wake-on-LAN).
  The streaming guide is live; the actual install + pairing needs Mars at
  his PC (PC is off, no remote access exists — no Tailscale, no live
  tunnel).
- Sourcing per Mars's standing rule (get the files from wherever they can
  be gotten — archive.org, modding communities, repacks — don't ask, don't
  wait): the PS1/PSP files came from archive.org, nothing waited on disc
  ripping. His correction (~17:20): "U can get the actual game files other
  ways."
- Verification (2026-11-19 ~17:27–17:30, desktop browser viewport — phone
  layout/touch NOT verified by us; Mars's phone is the live check): home
  page loads with exactly 26 cards; Tekken 3 boots (intro cinematic ~60s
  after START, title screen ~2 min, no error screen); no layout picker on
  the PS1 play page (correct); Urban Reign card links to the desktop guide
  with all three emulator sections. Chrome shows an HTTPS-first warning on
  first visit (site is http-only) — clicking "Continue to site" loads it
  normally; another reason the https upgrade matters.

### Bannon Arcade v1 + v2 (earlier 2026-11-19)

- `arcade/` added on this branch: `index.html` (game select), `play.html`
  (EmulatorJS player), `games.json` (game registry), `README.md` (full
  docs: adding a game, hosting, what can/can't run in a browser),
  `guides/` (desktop how-tos for KoC2 + XIX).
- Playable now (N64 via EmulatorJS / Mupen64Plus-Next, standard mode —
  threads off until https, four touch layouts): Virtual Pro Wrestling 2 (clean Japanese, English
  fan translation Beta 3, Freem Edition), WWF No Mercy, WWF WrestleMania
  2000, WCW/nWo Revenge (Unlocked), Virtual Pro Wrestling 64.
- Listed as desktop-only with honest reasons (no playable-speed browser
  core) and step-by-step PC guides: King of Colosseum 2 (PS2, PCSX2),
  WrestleMania XIX (GameCube, Dolphin). Fire Pro Wrestling World,
  Wrestling Empire, WWE 2K series listed as play-on-their-own-platforms.
- Coming soon (cores being tested): Toukon Retsuden + WWF SmackDown! 2
  (PS1), Fire Pro Wrestling (GBA), Giant Gram 2000 (Dreamcast).
- Hosting: Oracle VM `bannon-oracle-vm` (132.145.194.139), nginx serving
  `/var/www/arcade/` on port 80, COOP + COEP headers in place for threaded
  mode (threads OFF until the site is on https — verified 2026-11-19 that
  threads under http break booting entirely).
  Live URL: `http://132.145.194.139/`.
- Verification (2026-11-19, desktop browser viewport — phone-sized layout
  and touch controls NOT yet verified in a mobile viewport; Mars's phone is
  the live check): home page loads with the game cards, play page loads with
  START GAME, VPW2 boots past the title/intro into in-ring gameplay in
  about 60 seconds from tapping START. No errors, no sign-in. The v2
  rebuild (layouts, English VPW2, new games) is verified
  the same way before it is reported — see the Bannon Arcade side chat.
  NOTE 2026-11-19: the first v2 verification FAILED — threaded mode broke
  booting ("Error for site owner") because SharedArrayBuffer needs a secure
  (https) origin and the arcade is http-only. Threads were turned off and
  the fix is being re-verified; https setup is the follow-up that unlocks
  threaded mode for real.

## The one rule: no game files in this repo

Never commit ROMs, ISOs, or whole-game binaries. `games.json` lists a `rom`
path per game, but that path exists only on the server (`roms/` on the
Oracle VM), never in git. Each entry records its SHA-1 and source:

| File (server-side only) | SHA-1 | Source |
|---|---|---|
| `roms/vpw2-clean.zip` — Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64, 32 MB | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` (sourced by the JP-sourcing lane; staging `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/`) |
| `roms/vpw2-english.zip` — Virtual Pro Wrestling 2 - Oudou Keishou (Japan)(English Patch).z64, 32 MB | `967e5239ca44fff2271d0971d9300f27f75560ee` | archive.org item `n64patchedwrestlingroms` (S.K. Stylez / AKIClub64 English translation, Beta 3) |
| `roms/vpw2-freem.zip` — Virtual Pro Wrestling 2 - Freem Edition.z64, 32 MB | `2d7cfd5396c07aee566bf394537961f027e5e8e7` | archive.org item `n64patchedwrestlingroms` (freem Edition) |
| `roms/no-mercy-rev-a.zip` — WWF No Mercy (USA) (Rev-A).z64, 32 MB | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`; `~/workspace/no-mercy-rom/`) |
| `roms/wm2000.zip` — WWF WrestleMania 2000 (U) (V1.2).z64, 32 MB | `d7d1fad473fef9b61fe5f8273c975ee7c603a51b` | archive.org item `n64patchedwrestlingroms` |
| `roms/revenge-unlocked.zip` — WCW-nWo Revenge (Unlocked).z64, 16 MB | `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64.zip` — Virtual Pro Wrestling 64 (Japan).z64, 16 MB | `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed` | archive.org item `n64patchedwrestlingroms` |
| `roms/tekken3.chd` — Tekken 3 (USA).chd, 460 MB | `a47acb930f89521226a8eb130c633d69f84aa73f` | archive.org item `tekken-3_202503` (BIN/CUE converted with chdman) |
| `roms/sfex2plus.chd` — Street Fighter EX2 Plus (USA).chd, 230 MB | `3b4aec02297db85296e5febc9dfa5ec587934854` | archive.org item `psx_sfex2p` |
| `roms/tekken6.iso` — Tekken 6 (USA).iso, 856 MB | `ba1c98d3b30f296c4fe03a68bb7ce51738e069d6` | archive.org item `tekken-6-usa-en-ja-fr-de-es-it-ko-ru.-7z` (PSP, waits on https) |

The player also supports loading a game file from the phone (file picker)
and a `?rom=` URL override, so it works with no server-side file at all.

## Relationship to the other lanes

- **BannonBot / Unreal migration:** no overlap. The arcade is a static
  `arcade/` directory; it does not touch `unreal/`, `src/`, or the web
  engine. The target engine stays UE5 + Lyra, mobile-first; the Three.js
  build stays legacy.
- **GAME-Emulator (`GAME-Emulator/`, merged to main in PR #45):** the
  desktop intake/library manager. The arcade is the phone web player half.
  Same rule (no game files in the repo), different surface.
- **Grok-declined-items coordinator lanes:** the arcade reuses their
  sourcing (VPW2 ROM from lane D, KoC2 ISO sourced by lane E) and does not
  re-source anything. The coordinator's integration branch
  (`muse/owner-source-integration`) did not exist yet at this writing, and
  its companion handoff doc was not in the repo yet — this doc does not
  cover that lane; see `COORDINATOR.md` in the coordinator's staging area.
- **Owner handoff (`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`):**
  the arcade is a separate owner request (Bannon Arcade side chat), not one
  of the three declined items. Note the owner handoff doc's "current state"
  section is now stale: PRs #95 and #96 are merged, and #98–#101 have
  merged since (UE5.8 Phase 1, struggle/botch lifts, character import,
  presentation standard). Open PRs: 0 as of this writing.

## What still needs Mars

- Visual confirmation of the arcade before this branch merges to main.
- The Oracle VM SSH step and the GitHub push each show him an approval
  card; both were approved for this delivery.

## Follow-ups

- PS1 wave done (Tekken 3, SF EX2 Plus — Tekken 3 verified booting
  2026-11-19). Next wave: GBA / Dreamcast cores (Fire Pro GBA, Giant
  Gram 2000) and the remaining PS1 games (Toukon Retsuden, SmackDown 2).
- HTTPS for the console host (free `132-145-194-139.nip.io` subdomain +
  Let's Encrypt; 443 is taken by `ttyd`, so TLS lives on port 8443).
  Unlocks threaded mode (speed) and Tekken 6 on PSP.
- Streaming install + pairing needs Mars at his PC (guide is live at
  `guides/streaming.html`). GPU VM host (RunPod/Vast.ai ~$0.35–0.50/hr)
  only after Mars answers the spending question; Oracle A10 quota still 0.
- More of the catalog: No Mercy Plus, ECW mods, and the rest of the
  `n64patchedwrestlingroms` set are available to add the same way.
- The chimera-emulator-hub still points its 32 game links at private
  GitHub Pages URLs that 404 — repoint them at the console once the
  console's repo home is decided (branch + PR, per chimera's
  no-data-loss rules).
