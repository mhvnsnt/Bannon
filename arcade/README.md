# Bannon Arcade

A tribute arcade: play the wrestling games Bannon is built from, in a phone
browser. Virtual Pro Wrestling 2 first, then No Mercy, then the rest.

Live at: `http://132.145.194.139/` (Oracle VM `bannon-oracle-vm`, nginx —
see Hosting below).

## How it works

- Static site, no build step: `index.html` (game select), `play.html`
  (player), `games.json` (registry).
- Games run in [EmulatorJS](https://emulatorjs.org) (WebAssembly Libretro
  cores, loaded from the EmulatorJS CDN). N64 games use the Mupen64Plus-Next
  core. Touch controls are built in — turn the phone sideways.
- Saves live in the phone browser's own storage (EmulatorJS save states).
  Same browser, same phone, progress is there.

## The one rule: no game files in this repo

**Never commit ROMs, ISOs, or whole-game binaries.** `games.json` lists a
`rom` path per game, but that path exists only on the server (`roms/` on the
Oracle VM), never in git. Each entry records its SHA-1 and its source so the
file can be re-verified any time.

The player also has two fallbacks that need no server-side file at all:

1. **Load a game file from the phone** — a file picker on the play page
   (`.z64`, `.n64`, `.v64`, `.zip`, `.7z`).
2. **`?rom=` URL override** — `play.html?game=vpw2&rom=<url>` loads a game
   from any URL that serves the file with CORS headers.

## Adding a game

1. Add an entry to `games.json` (`id`, `title`, `subtitle`, `system`,
   `core`, `status`, `rom`, `romSha1`, `source`, `blurb`).
2. Put the zipped game file on the server under `roms/` and verify its
   SHA-1 matches the registry.
3. `status` is `playable` (runs in the browser), `desktop` (needs a real
   computer — PS2/GameCube/modern games), or `coming-soon`.

## What can and can't run in a browser

| System | In-browser? | Notes |
|---|---|---|
| N64 (VPW2, No Mercy) | Yes | Mupen64Plus-Next via EmulatorJS. |
| SNES / GBA / PS1 | Yes | EmulatorJS cores exist; add when a game is wanted. |
| PS2 (King of Colosseum 2) | No | No playable-speed PS2 core runs in a phone browser. Desktop (PCSX2) for now; server-side streaming is a later phase, not promised. |
| GameCube (WrestleMania XIX) | No | Same story — desktop (Dolphin) for now. |
| Modern PC/console (2K, Fire Pro, Wrestling Empire) | No | Play on their own platforms. Bannon pulls their parts instead. |

## Hosting (Oracle VM)

Server: `bannon-oracle-vm`, Ubuntu 24.04, public IP `132.145.194.139`.
nginx serves `/var/www/arcade/` on port 80. The `roms/` location sends
`Access-Control-Allow-Origin: *` so the player page can fetch game files.

Deploy (from this repo, files only — never the ROMs):

```bash
# copy arcade/ to the server, then on the server:
sudo cp -r arcade/* /var/www/arcade/
sudo nginx -t && sudo systemctl reload nginx
```

Game files on the server (verify SHA-1 after any transfer):

| File | SHA-1 | Source |
|---|---|---|
| `roms/vpw2-clean.zip` (contains `Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64`, 32 MB) | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` |
| `roms/no-mercy-rev-a.zip` (contains `WWF No Mercy (USA) (Rev-A).z64`, 32 MB) | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`) |

SSH to the VM only works through the sandbox HTTP CONNECT tunnel
(see `AGENTS.md` in the Muse workspace).

## Relationship to GAME-Emulator

`GAME-Emulator/` (repo root) is the desktop intake/library manager: it
imports game files you are authorized to use into a local content-addressed
library and can hand a file off to an installed RetroArch. The arcade is
the other half — the phone web player. Both follow the same rule: no game
files in the repo, import/play only files you are authorized to use.

## Follow-ups

- English-menu VPW2: the fan translation / freem Edition roster updates
  (archive.org item above has 2021/2023/2024 freem Edition zips) — evaluate
  as an alternate `rom` for the VPW2 entry.
- Desktop guides for KoC2 (PCSX2) and WrestleMania XIX (Dolphin).
- HTTPS for the arcade host (needs a domain name for the VM).
