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

### Fix-order batch (2026-11-19 ~17:40–19:30, Mars's fix order)

Mars's three questions (~17:40) became the fix order (~17:41): (1) Japanese
games load in English BY DEFAULT; (2) ALL games play full speed with full
sound and no lag on a phone — fix performance, don't just report it; (3)
per-console controller layouts swappable DURING gameplay and in settings.
Later the same day he added: cheats pre-loaded and tap-to-toggle (~17:45),
modded ROMs as first-class entries with No Mercy mods first (~17:42), 100%
speed for every game + upstream emulator code pulled straight from the
source (~18:16), and English versions BUILT in-house for any Japanese game
that has none (~18:10, ~19:05, ~19:08).

- **Performance measured (harness, desktop browser viewport — phone likely
  worse):** PS1 set (17:41–18:11): both games ~55–60% of full speed,
  uniformly slow — Tekken 3 ~36 fps in fights, SF EX2 Plus ~33–37 fps.
  N64 set (17:41–18:46): VPW2 English FULL SPEED (100%); No Mercy ~65%
  (froze once, reload fixed it); WrestleMania 2000 ~65–68%; VPW2 Japanese
  ~60–70%; Revenge Unlocked, VPW2 Freem and VPW64 never reached the ring
  (retest after threads — if they still stall, that's an input problem,
  not just speed). Sound initialized without errors everywhere (quality
  unassessed — the test browser can't hear).
- **Controller layout switcher (built, deployed, verified live on Tekken
  3):** per-core layouts in `play.html` — N64 (4), PlayStation (4, incl. a
  full DualShock layout with L1/L2/R1/R2, which EmulatorJS's own PS1 pad
  lacks entirely), PSP (3), GameBoy (3), Dreamcast (3). Picked in settings,
  remembered per console, switchable mid-game with the 🎮 Layout button
  (restarts the game with `&autostart=1`; save first). Input values
  verified against the EmulatorJS source and the PSX control values.
  GameCube has no layout — there is no browser GameCube core, so its layout
  lives in Dolphin/streaming.
- **English by default:** library reordered English-first. VPW64 English
  (Star Trinket v1.77 beta) downloaded, SHA-1 verified, added as the
  default VPW64 card, boots to an English title screen (verified live).
  Translation research: KoC2 has NO English patch anywhere (confirmed by
  three sources); Toukon Retsuden TR1 none, TR2 has an active WIP thread;
  Giant Gram 2000 has a near-complete v1.0 English patch ready for the DC
  wave. **Build-English-versions program:** KoC2 — the patch pipeline is
  PROVEN (LZSS encoder, container rebuild byte-identical, string-table
  rebuild with offset recomputation, streaming ISO patcher; tools on
  western-heart `muse/koc2` commit `9d84de38`), main text 4,018/4,021
  translated, move-name table found (3,022 entries, ~1,000 left), then
  wrestler data, patched build + boot test with a sourced PS2 BIOS (Mars's
  decision ~18:57: source the BIOS, don't dump his own PS2). **VPW2
  completion DONE 2026-11-19 ~20:28:** 634 strings (all help screens, all
  of Royal Road Succession incl. the bulletin board, credits, move names),
  built from Beta 3, structurally verified, tools + tables pushed to
  western-heart `muse/vpw2-english-complete` (`adfeae4c`, Mars approved);
  patched ROM live as the default VPW2 entry (`vpw2-english-complete`),
  boot-verified (title screen + attract demo, twice). Toukon TR1 lane
  (build from scratch) started ~19:09, still running. Method bar: proper
  localization tooling, text extraction/reinsertion, font handling, QA
  against the real game.
- **Mods:** No Mercy Plus V3 + No Mercy — Unlocked sourced from archive.org
  (SHA-1s verified), live as cards. **Plus V3 BOOTS on parallel_n64**
  (verified live 2026-11-19 ~20:35 — title screen reached; minor intro
  graphics glitches on that core). Root cause found by reading the core
  source: mupen64plus_next's cart-ROM buffer is fixed at
  `CART_ROM_MAX_SIZE = 0x4000000` (64 MB) and `open_rom()` memcpys the
  whole ROM into it; Plus V3 is 68,203,420 B, ~1 MB over, overflowing into
  the adjacent RSP region. Native RetroArch works because its 512 MB
  "full" mem-base allocation succeeds (15 GB RAM on the VM); the browser's
  WASM heap starts at 512 MB total, so the allocation fails and it falls
  back to the packed layout where the 64 MB region is exact. parallel_n64
  allocates the ROM buffer at the exact ROM size (`malloc(size)`), so no
  overflow is possible. `play.html` maps alternate cores back to their
  console for layouts and cheats (`systemFor`). No Mercy Unlocked BOOTS
  (logos + intro verified live 2026-11-19 ~19:34; title screen not yet
  observed — the intro plays very slowly without threads).
- **Cheats (done + verified):** `cheats/n64.json` (7,999 codes, 10 games) +
  `cheats/psx.json` (166 codes, 2 games) from the libretro cheat database.
  First wiring (`EJS_cheatPath`) did nothing — EmulatorJS 4.2.3 has NO
  cheatPath code; 4.2.3 takes cheats as an `EJS_cheats` list. Fix deployed
  + verified live 2026-11-19 ~19:10: No Mercy lists ~2,096 codes, Tekken 3
  lists 92, toggling one on works. Texture packs are NOT supported by
  EmulatorJS in the browser (desktop Mupen64Plus/GLideN64 feature only).
- **Upstream player self-hosted:** EmulatorJS v4.2.3 (latest official
  release, 2025-07-05) pulled, SHA-256 verified, deployed to
  `emulatorjs/data/` via `tools/pull-emulatorjs.sh`; the CDN "stable"
  channel serves byte-for-byte the same release. Recorded in
  `emulatorjs/VERSION.md`. Cores in 4.2.3: mupen64plus_next, pcsx_rearmed,
  mgba, ppsspp (threaded-only — Tekken 6 needs https+threads); **no
  Dreamcast core**. `EJS_threads` stays false until https lands.
- **HTTPS (VM-side done, blocked at the OCI cloud firewall):** Let's
  Encrypt cert issued for `132-145-194-139.nip.io` (expires 2027-02-17),
  nginx TLS vhost on 8443 serving locally (curl 127.0.0.1:8443 = 200), VM
  iptables open + saved. The OCI security list (VCN) still drops 8443 —
  the rule has to be added in the Oracle console. PARKED 2026-11-19 ~20:14
  at Mars's direction (Bannon is the focus, no Authenticator code right
  now) — the sign-in browser task was closed; resume only when he says so.
  Port 443 is NOT an alternative (ttyd owns it).
- **Fast-forward / slow-motion toggle (built + deployed + verified):** ⏩ FF
  and 🐢 Slow buttons in the top bar while playing — TOGGLE, tap once and
  it stays on until tapped again (Mars ~19:05: the old buttons were
  momentary, so the game slowed down the moment he let go). Calls the
  emulator's own latched speed controls; exclusive (one on turns the other
  off). Verified live 2026-11-19 ~20:37: both latch on/off hands-free
  (button turns red, in-game "Fast-Forward." / "Slow-Motion." indicator
  appears). In-ring timer measurements were waived — the test browser
  can't send keyboard input to the emulator.
- **Batch verification (2026-11-19 ~18:53–19:01):** home page exactly 29
  cards, English-first order correct; Tekken 3 layout picker + mid-game
  switch works; VPW64 English boots in English. Cheats empty at first
  (fixed + re-verified, see above); Plus V3 won't boot (fixed since, see
  Mods above).
- **Library now: 30 games, 13 playable** (11 N64 + 2 PS1), 12 desktop, 5
  coming soon. The vpw2-freem.zip SHA-1 recorded earlier was a truncated
  copy — corrected 2026-11-19 ~19:30 to the verified live value
  `a394e590ccf9eda965408c23dc98d6bb0bf8ec40` (games.json + both docs).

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
| `roms/vpw2-english-complete.zip` — vpw2-english-complete.z64, 32 MB | `3b90d3e03649e9159326390bcb804dcf2fcdd6dd` | Built by Muse from Beta 3 (634 strings: help screens, Royal Road Succession, credits, move names; inner .z64 SHA-1 `303c699157e8489c7f9eae47503f2b7427113606`; tools + tables in western-heart branch `muse/vpw2-english-complete`) |
| `roms/vpw2-freem.zip` — Virtual Pro Wrestling 2 - Freem Edition.z64, 32 MB | `a394e590ccf9eda965408c23dc98d6bb0bf8ec40` | archive.org item `n64patchedwrestlingroms` (freem Edition) |
| `roms/no-mercy-rev-a.zip` — WWF No Mercy (USA) (Rev-A).z64, 32 MB | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`; `~/workspace/no-mercy-rom/`) |
| `roms/no-mercy-plus-v3.zip` — WWF No Mercy Plus V3.z64, 68 MB | `bd77a5f1018bd7fdf6c67e08e49fc19ee75c6a91` | archive.org item `n64patchedwrestlingroms` (No Mercy Plus V3 mod) |
| `roms/no-mercy-unlocked.zip` — WWF No Mercy (Unlocked).z64, 32 MB | `75e4918de85577d4e420fcfacbb6c0d24050c1f5` | archive.org item `n64patchedwrestlingroms` (No Mercy — Unlocked) |
| `roms/wm2000.zip` — WWF WrestleMania 2000 (U) (V1.2).z64, 32 MB | `d7d1fad473fef9b61fe5f8273c975ee7c603a51b` | archive.org item `n64patchedwrestlingroms` |
| `roms/revenge-unlocked.zip` — WCW-nWo Revenge (Unlocked).z64, 16 MB | `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64.zip` — Virtual Pro Wrestling 64 (Japan).z64, 16 MB | `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64-english.zip` — Virtual Pro Wrestling 64 (Japan) [T-En by Star Trinket Translations v1.77 beta].z64, 16 MB | `71b837be3054f7e4ca53b9acc9189b3944af16c6` | archive.org item `Retroplay-En-ROMs-2025` (Star Trinket Translations, v1.77 beta) |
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

- **HTTPS → threads → 100% speed:** cert issued, nginx TLS on 8443 live
  locally; the last step is the OCI security-list rule for port 8443.
  PARKED 2026-11-19 ~20:14 at Mars's direction (Bannon is the focus, no
  Authenticator code right now). Once open: verify the https site, flip
  `EJS_threads` to true, re-measure every playable game (bar: 100%), then
  Tekken 6 (PSP) becomes playable. If threads alone don't get a game to
  100%, core settings / core choice per game is next.
- **English versions (in progress):** KoC2 (translation nearly done,
  patched build + boot test next), Toukon Retsuden (built from scratch —
  no patch exists anywhere). VPW2 is DONE (Complete English version live
  as the default VPW2 entry). Every Japanese game loads in English by
  default when done.
- **Plus V3 on parallel_n64:** fixed 2026-11-19 (boots to the title
  screen). Still to check on a phone: pressing Start past the title screen
  (Enter didn't advance it in the desktop test browser — the test browser
  can't send input to the emulator, so this is unverified, not broken) and
  the minor intro graphics glitches on this core.
- **GBA / Dreamcast wave:** Fire Pro (GBA) needs its file added; Giant Gram
  2000 needs a Dreamcast core sourced from elsewhere (none in EmulatorJS
  4.2.3) plus its v1.0 English patch applied.
- Streaming install + pairing needs Mars at his PC (guide is live at
  `guides/streaming.html`). GPU VM host (RunPod/Vast.ai ~$0.35–0.50/hr)
  only after Mars answers the spending question; Oracle A10 quota still 0.
- More of the catalog: AJPW64 (Beta 3), PRIDE Never Die, VPW Salvo, ECW
  mods, and the rest of the `n64patchedwrestlingroms` set are available to
  add the same way.
- The chimera-emulator-hub still points its 32 game links at private
  GitHub Pages URLs that 404 — repoint them at the console once the
  console's repo home is decided (branch + PR, per chimera's
  no-data-loss rules).
