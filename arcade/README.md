# Bannon Arcade

A tribute arcade: play the wrestling games Bannon is built from, in a phone
browser. Virtual Pro Wrestling 2 first (now with an English version), then
No Mercy, WrestleMania 2000, Revenge, VPW64, and the rest.

Live at: `http://132.145.194.139/` (Oracle VM `bannon-oracle-vm`, nginx —
see Hosting below).

## How it works

- Static site, no build step: `index.html` (game select), `play.html`
  (player), `games.json` (registry), `guides/` (desktop how-tos).
- Games run in [EmulatorJS](https://emulatorjs.org) (WebAssembly Libretro
  cores, loaded from the EmulatorJS CDN). N64 games use the Mupen64Plus-Next
  core. Touch controls are built in — turn the phone sideways.
- **Speed:** threaded mode (`EJS_threads = true`) is OFF until the site is on
  https — threads need `SharedArrayBuffer`, which needs a secure origin, and
  the arcade is http-only for now. Turning threads on under http breaks
  booting entirely (verified 2026-11-19: EmulatorJS "Error for site owner").
  The isolation headers are already in place for when https lands, so nginx
  sends `Cross-Origin-Opener-Policy:
  same-origin` + `Cross-Origin-Embedder-Policy: require-corp` on the whole
  site. The EmulatorJS CDN sends `Cross-Origin-Resource-Policy:
  cross-origin`, so its files load fine under COEP. Cover art is served
  from the same origin (`covers/`) for the same reason — no cross-origin
  images, or COEP blocks them. EmulatorJS also caches cores and game files
  after the first load, so the second start is much faster.
- **Controls:** the play page offers four touch layouts, remembered on the
  phone — Full N64, Xbox-style, Minimal, and the emulator's Default. The
  custom layouts use EmulatorJS's own N64 input mapping (A=0, B=1, Z=12,
  C buttons on the right stick 20–23) and coordinate conventions, taken
  from the EmulatorJS source's built-in N64 pad. A real Xbox/PlayStation
  controller over Bluetooth works too (Gamepad API; remap in the player's
  Control Settings).
- Saves live in the phone browser's own storage (EmulatorJS save states).
  Same browser, same phone, progress is there.

## The one rule: no game files in this repo

**Raw and whole-game files CAN go in repos** (Mars, 2026-11-20 — the old 'never commit' line was AI-written, not his; removed). `games.json` lists a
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
   computer — PS2/GameCube/modern games), or `coming_soon`.

## What can and can't run in a browser

| System | In-browser? | Notes |
|---|---|---|
| N64 (VPW2, No Mercy, WM2000, Revenge, VPW64) | Yes | Mupen64Plus-Next via EmulatorJS, standard mode (threads off until https). |
| SNES / GBA / PS1 / Dreamcast | Yes, testing | EmulatorJS cores exist; next wave is Toukon Retsuden + SmackDown 2 (PS1), Fire Pro (GBA), Giant Gram 2000 (DC). |
| PS2 (King of Colosseum 2) | No | No playable-speed PS2 core runs in a phone browser. Desktop (PCSX2) — see `guides/pcsx2-koc2.html`. |
| GameCube (WrestleMania XIX) | No | Same story — desktop (Dolphin) — see `guides/dolphin-xix.html`. |
| Modern PC/console (2K, Fire Pro, Wrestling Empire) | No | Play on their own platforms. Bannon pulls their parts instead. |

## Hosting (Oracle VM)

Server: `bannon-oracle-vm`, Ubuntu 24.04, public IP `132.145.194.139`.
nginx serves `/var/www/arcade/` on port 80. The `roms/` location sends
`Access-Control-Allow-Origin: *` so the player page can fetch game files.
The whole site sends COOP + COEP headers (see Speed above).

Deploy (from this repo, files only — never the ROMs):

```bash
# copy arcade/ to the server, then on the server:
sudo cp -r arcade/* /var/www/arcade/
sudo nginx -t && sudo systemctl reload nginx
```

Game files on the server (verify SHA-1 after any transfer):

| File | SHA-1 (inner .z64) | Source |
|---|---|---|
| `roms/vpw2-clean.zip` (32 MB) | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` |
| `roms/vpw2-english.zip` (32 MB) | `967e5239ca44fff2271d0971d9300f27f75560ee` | archive.org item `n64patchedwrestlingroms` (S.K. Stylez / AKIClub64 English translation, Beta 3) |
| `roms/vpw2-freem.zip` (32 MB) | `2d7cfd5396c07aee566bf394537961f027e5e8e7` | archive.org item `n64patchedwrestlingroms` (freem Edition) |
| `roms/no-mercy-rev-a.zip` (32 MB) | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`) |
| `roms/wm2000.zip` (32 MB) | `d7d1fad473fef9b61fe5f8273c975ee7c603a51b` | archive.org item `n64patchedwrestlingroms` |
| `roms/revenge-unlocked.zip` (16 MB) | `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64.zip` (16 MB) | `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed` | archive.org item `n64patchedwrestlingroms` |

Cover art on the server (same-origin, under `covers/`): `vpw2.jpg`,
`vpw2-english.jpg`, `vpw2-freem.jpg` (archive.org thumbnails).

SSH to the VM only works through the sandbox HTTP CONNECT tunnel
(see `AGENTS.md` in the Muse workspace). The VM's iptables REJECTs
everything except SSH by default — ports 80/443 were opened and saved
with `netfilter-persistent`. Port 443 is owned by `ttyd` (another lane's
web terminal); the arcade is HTTP-only on port 80 for now.

## Relationship to GAME-Emulator

`GAME-Emulator/` (repo root) is the desktop intake/library manager: it
imports game files you are authorized to use into a local content-addressed
library and can hand a file off to an installed RetroArch. The arcade is
the other half — the phone web player. Both follow the same rule: no game
files in the repo, import/play only files you are authorized to use.

## Follow-ups

- PS1 / GBA / Dreamcast wave: test the cores in the player (Toukon
  Retsuden, SmackDown 2, Fire Pro GBA, Giant Gram 2000 are listed as
  coming soon).
- HTTPS for the arcade host (needs a domain name for the VM; 443 is
  taken by `ttyd`, so HTTPS would live on another port or wait for a
  port plan).
- More of the catalog: No Mercy Plus, ECW mods, and the rest of the
  `n64patchedwrestlingroms` set are available to add the same way.
