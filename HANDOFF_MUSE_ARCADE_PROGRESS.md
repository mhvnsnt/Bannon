# Handoff: Bannon Arcade progress (Muse arcade lane)

Date: 2026-11-19. Branch: `muse/wrestling-arcade` (off main @ `6ff1f7847`).
Owner: Mars. This doc is the arcade lane's side of the handoff so BannonBot
(Grok Bot) and the other lanes can see what exists and stay out of each
other's way. Do not merge this branch without Mars's visual confirmation.

## What the arcade is

A web page (or pages) in this repo where Mars can play, on his phone, every
wrestling game being pulled into Bannon — a tribute to the games Bannon is
built from. First milestone: Virtual Pro Wrestling 2 playable in a phone
browser. Then No Mercy, then the rest in the order that makes sense.

## Status (2026-11-19)

- `arcade/` added on this branch: `index.html` (game select), `play.html`
  (EmulatorJS player), `games.json` (game registry), `README.md` (full
  docs: adding a game, hosting, what can/can't run in a browser).
- Playable now (N64 via EmulatorJS / Mupen64Plus-Next, touch controls):
  Virtual Pro Wrestling 2 and WWF No Mercy.
- Listed as desktop-only with honest reasons (no playable-speed browser
  core): King of Colosseum 2 (PS2), WrestleMania XIX (GameCube), Fire Pro
  Wrestling World, Wrestling Empire, WWE 2K series.
- Hosting: Oracle VM `bannon-oracle-vm` (132.145.194.139), nginx serving
  `/var/www/arcade/` on port 80. Live URL: `http://132.145.194.139/`.
- Verification (2026-11-19, desktop browser viewport — phone-sized layout
  and touch controls NOT yet verified in a mobile viewport; Mars's phone is
  the live check): home page loads with the game cards, play page loads with
  START GAME, VPW2 boots past the title/intro into in-ring gameplay in
  about 60 seconds from tapping START. No errors, no sign-in.

## The one rule: no game files in this repo

Never commit ROMs, ISOs, or whole-game binaries. `games.json` lists a `rom`
path per game, but that path exists only on the server (`roms/` on the
Oracle VM), never in git. Each entry records its SHA-1 and source:

| File (server-side only) | SHA-1 | Source |
|---|---|---|
| `roms/vpw2-clean.zip` — Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64, 32 MB | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` (sourced by the JP-sourcing lane; staging `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/`) |
| `roms/no-mercy-rev-a.zip` — WWF No Mercy (USA) (Rev-A).z64, 32 MB | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`; `~/workspace/no-mercy-rom/`) |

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

- English-menu VPW2 (fan translation / freem Edition roster updates —
  archive.org item above has 2021/2023/2024 freem Edition zips).
- Desktop guides for KoC2 (PCSX2) and WrestleMania XIX (Dolphin).
- HTTPS for the arcade host (needs a domain name for the VM).
