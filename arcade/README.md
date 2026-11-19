# Universal Console

One place to play all of Mars's games from all consoles and platforms, on his
phone. Grown from the Bannon Arcade (the wrestling-games arcade), now a
26-game library: 7 Nintendo 64 games and 2 PlayStation games playable in the
browser, PS2 / Xbox 360 / PS3 games on desktop with guides, PSP (Tekken 6)
waiting on the https upgrade, and the modern Steam games listed with their
own entries.

Live at: `http://132.145.194.139/` (Oracle VM `bannon-oracle-vm`, nginx —
see Hosting below).

## How it works

- Static site, no build step: `index.html` (game select), `play.html`
  (player), `games.json` (registry), `guides/` (desktop how-tos).
- Games run in [EmulatorJS](https://emulatorjs.org) (WebAssembly Libretro
  cores, loaded from the EmulatorJS CDN). N64 games use the Mupen64Plus-Next
  core; PlayStation games use PCSX ReARMed (core `psx`), served as single
  .chd files (Tekken 3's multi-track BIN/CUE set was converted with
  `chdman`). Touch controls are built in — turn the phone sideways.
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
- **Controls:** for N64 games the play page offers four touch layouts,
  remembered on the phone — Full N64, Xbox-style, Minimal, and the
  emulator's Default. The custom layouts use EmulatorJS's own N64 input
  mapping (A=0, B=1, Z=12, C buttons on the right stick 20–23) and
  coordinate conventions, taken from the EmulatorJS source's built-in N64
  pad. Other cores (PS1, etc.) use EmulatorJS's own touch controls — the
  layout picker only appears for N64 games. A real Xbox/PlayStation
  controller over Bluetooth works too (Gamepad API; remap in the player's
  Control Settings).
- Saves live in the phone browser's own storage (EmulatorJS save states).
  Same browser, same phone, progress is there.

## The one rule: no game files in this repo

**Never commit ROMs, ISOs, or whole-game binaries.** `games.json` lists a
`rom` path per game, but that path exists only on the server (`roms/` on the
Oracle VM), never in git. Each entry records its SHA-1 and its source so the
file can be re-verified any time.

The player also has two fallbacks that need no server-side file at all:

1. **Load a game file from the phone** — a file picker on the play page
   (`.z64`, `.n64`, `.v64`, `.zip`, `.7z`, `.bin`, `.cue`, `.chd`, `.iso`,
   `.cso`).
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
| PS1 (Tekken 3, Street Fighter EX2 Plus) | Yes | PCSX ReARMed via EmulatorJS, .chd files. Tekken 3 verified booting 2026-11-19 (title screen ~2 min after START). |
| PSP (Tekken 6) | Not yet | PPSSPP needs threaded mode, which needs https. File is on the server (856 MB .iso), ready to switch on. |
| GBA / Dreamcast / more PS1 | Yes, testing | EmulatorJS cores exist; next wave is Toukon Retsuden + SmackDown 2 (PS1), Fire Pro (GBA), Giant Gram 2000 (DC). |
| PS2 (KoC2, TNA, Urban Reign, Soulcalibur II) | No | No playable-speed PS2 core runs in a phone browser. Desktop (PCSX2) — see `guides/desktop-emulators.html` (and the older per-game guides `guides/pcsx2-koc2.html`, `guides/pcsx2-tna.html`). |
| GameCube (WrestleMania XIX) | No | Same story — desktop (Dolphin) — see `guides/dolphin-xix.html`. |
| Xbox 360 (Dead or Alive 4) / PS3 (VF5, TTT2) | No | Desktop (Xenia / RPCS3) — see `guides/desktop-emulators.html`. |
| Modern PC/console (2K, Fire Pro, Wrestling Empire) | No | Play on their own platforms; stream them to the phone — see `guides/streaming.html`. |

## Hosting (Oracle VM)

Server: `bannon-oracle-vm`, Ubuntu 24.04, public IP `132.145.194.139`.
nginx serves `/var/www/arcade/` on port 80. The `roms/` location sends
`Access-Control-Allow-Origin: *` so the player page can fetch game files.
The whole site sends COOP + COEP headers (see Speed above).

Deploy (from the Muse workspace, files only — never the ROMs). SSH to the
VM only works through the sandbox HTTP CONNECT tunnel, and the workspace
files are group-only (mode 660/2770), so rsync with `--chmod` or nginx
can't read them (403/404s). No nginx reload is needed for static files.

```bash
# root files
rsync --chmod=Du+rwx,go+rx,Fu+rw,go+r -e 'ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519' \
  arcade/index.html arcade/play.html arcade/games.json ubuntu@132.145.194.139:/var/www/arcade/
# guides
rsync --chmod=Du+rwx,go+rx,Fu+rw,go+r -e 'ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519' \
  arcade/guides/*.html ubuntu@132.145.194.139:/var/www/arcade/guides/
```

Game files on the server (verify SHA-1 after any transfer):

| File | SHA-1 | Source |
|---|---|---|
| `roms/vpw2-clean.zip` (32 MB) | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` |
| `roms/vpw2-english.zip` (32 MB) | `967e5239ca44fff2271d0971d9300f27f75560ee` | archive.org item `n64patchedwrestlingroms` (S.K. Stylez / AKIClub64 English translation, Beta 3) |
| `roms/vpw2-freem.zip` (32 MB) | `2d7cfd5396c07aee566bf394537961f027e5e8e7` | archive.org item `n64patchedwrestlingroms` (freem Edition) |
| `roms/no-mercy-rev-a.zip` (32 MB) | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`) |
| `roms/wm2000.zip` (32 MB) | `d7d1fad473fef9b61fe5f8273c975ee7c603a51b` | archive.org item `n64patchedwrestlingroms` |
| `roms/revenge-unlocked.zip` (16 MB) | `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64.zip` (16 MB) | `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed` | archive.org item `n64patchedwrestlingroms` |
| `roms/tekken3.chd` (460 MB) | `a47acb930f89521226a8eb130c633d69f84aa73f` | archive.org item `tekken-3_202503` (BIN/CUE converted with chdman) |
| `roms/sfex2plus.chd` (230 MB) | `3b4aec02297db85296e5febc9dfa5ec587934854` | archive.org item `psx_sfex2p` |
| `roms/tekken6.iso` (856 MB) | `ba1c98d3b30f296c4fe03a68bb7ce51738e069d6` | archive.org item `tekken-6-usa-en-ja-fr-de-es-it-ko-ru.-7z` (PSP, waits on https) |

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

- PS1 wave done (Tekken 3, SF EX2 Plus — Tekken 3 verified booting
  2026-11-19). Next wave: GBA / Dreamcast cores (Fire Pro GBA, Giant
  Gram 2000) and the remaining PS1 games (Toukon Retsuden, SmackDown 2).
- HTTPS for the console host (free `132-145-194-139.nip.io` subdomain +
  Let's Encrypt; 443 is taken by `ttyd`, so TLS lives on port 8443).
  Unlocks threaded mode (speed) and Tekken 6 on PSP. Chrome already
  warns about the HTTP site on first visit (HTTPS-first warning) —
  another reason to do it.
- More of the catalog: No Mercy Plus, ECW mods, and the rest of the
  `n64patchedwrestlingroms` set are available to add the same way.
- The chimera-emulator-hub still points its 32 game links at private
  GitHub Pages URLs that 404 — repoint them at the console once the
  console's repo home is decided (branch + PR, per chimera's
  no-data-loss rules).
