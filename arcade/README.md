# Universal Console

One place to play all of Mars's games from all consoles and platforms, on his
phone. Grown from the Bannon Arcade (the wrestling-games arcade), now a
29-game library: 11 Nintendo 64 games and 2 PlayStation games playable in the
browser (13 playable), 12 desktop games with guides, 5 coming soon, and the
modern Steam games listed with their own entries.

Live at: `http://132.145.194.139/` (Oracle VM `bannon-oracle-vm`, nginx —
see Hosting below).

## How it works

- Static site, no build step: `index.html` (game select), `play.html`
  (player), `games.json` (registry), `guides/` (desktop how-tos),
  `cheats/` (pre-loaded cheat codes), `emulatorjs/` (the player itself),
  `tools/` (player setup script).
- Games run in [EmulatorJS](https://emulatorjs.org) v4.2.3 (WebAssembly
  Libretro cores), **self-hosted** under `emulatorjs/data/` — pulled
  straight from the official release by `tools/pull-emulatorjs.sh` (verifies
  the release size + SHA-256) and recorded in `emulatorjs/VERSION.md`. The
  official CDN serves byte-for-byte the same release, so self-hosting
  changes nothing about how games play — it pins the version and removes
  the CDN dependency. N64 games use the Mupen64Plus-Next core, except No
  Mercy Plus V3, which runs on parallel_n64 (its 68 MB ROM overflows
  Mupen64Plus-Next's fixed 64 MB cart-ROM buffer; parallel_n64 allocates
  the ROM buffer at the exact ROM size — see Mods). PlayStation
  games use PCSX ReARMed (core `psx`), served as single .chd files (Tekken
  3's multi-track BIN/CUE set was converted with `chdman`). Touch controls
  are built in — turn the phone sideways.
- **Speed:** threaded mode (`EJS_threads = true`) is OFF until the site is
  on https — threads need `SharedArrayBuffer`, which needs a secure origin,
  and the console is http-only for now. Turning threads on under http breaks
  booting entirely (verified 2026-11-19: EmulatorJS "Error for site owner").
  Measured speed without threads (2026-11-19, desktop browser — a phone is
  likely slower): PS1 games run ~55–60% of full speed (Tekken 3 ~36 fps in
  fights, SF EX2 Plus ~33–37 fps, target 60); N64 is mixed — VPW2 English
  runs full speed, No Mercy ~65%, WrestleMania 2000 ~65–68%, VPW2 Japanese
  ~60–70%, and three games (Revenge Unlocked, VPW2 Freem, VPW64) never
  reached the ring in testing. The bar is 100% for every game; https +
  threads is the first fix, then core settings / core choice per game.
  The isolation headers are already in place for when https lands, so nginx
  sends `Cross-Origin-Opener-Policy: same-origin` +
  `Cross-Origin-Embedder-Policy: require-corp` on the whole site. Cover art
  is served from the same origin (`covers/`) — no cross-origin images, or
  COEP blocks them. EmulatorJS also caches cores and game files after the
  first load, so the second start is much faster.
- **Fast forward / slow motion:** the play page has ⏩ FF and 🐢 Slow buttons
  in the top bar while a game runs. They TOGGLE — tap once and it stays on
  until tapped again (they call the emulator's own latched speed controls).
  A workaround until every game hits 100% on its own.
- **Controls:** per-console touch layouts, picked in settings and
  switchable mid-game with the 🎮 Layout button (switching restarts the
  game, so save first — the emulator's Save State in the ☰ menu). Layouts
  are remembered per console. N64: Full N64 / Xbox-style / Minimal /
  Default. PlayStation: PlayStation (full DualShock with L1/L2/R1/R2 —
  the emulator's own PS1 pad has no shoulder buttons at all) / Xbox-style /
  Minimal / Default. PSP, GameBoy and Dreamcast layouts are ready for when
  those cores go live. The custom layouts use EmulatorJS's own input
  mapping (verified against the EmulatorJS source's built-in pads and, for
  PS1, the PSX control values). A real Xbox/PlayStation controller over
  Bluetooth works too (Gamepad API; remap in the player's Control
  Settings).
- **Cheats:** every playable game has its cheat codes pre-loaded — open the
  emulator menu (☰) during play, tap Cheats, and switch codes on or off;
  nothing to type. Codes live in `cheats/n64.json` (7,999 codes across 10
  games) and `cheats/psx.json` (166 codes, 2 games), converted from the
  libretro cheat database, and are handed to the player as `EJS_cheats`
  (EmulatorJS 4.2.3 takes cheats as a list — the `EJS_cheatPath` setting in
  the docs belongs to a newer unreleased version and does nothing here).
  Verified live 2026-11-19: No Mercy's menu lists ~2,096 codes, Tekken 3
  lists 92, toggling one on works.
- **Mods:** patched/modded ROMs are first-class entries. Live now: WWF No
  Mercy Plus V3 and WWF No Mercy — Unlocked (Unlocked boots to the logos
  and intro, verified live 2026-11-19). Plus V3 boots on parallel_n64
  (verified live 2026-11-19 — title screen reached; minor intro graphics
  glitches on that core): its 68 MB ROM overflows Mupen64Plus-Next's fixed
  64 MB cart-ROM buffer (`CART_ROM_MAX_SIZE = 0x4000000` in the core's
  `memory.h`; the browser falls back to the packed memory layout because
  its 512 MB heap can't take the core's 512 MB full allocation, while the
  native core on the server gets the full layout and runs it fine).
  `play.html` maps alternate cores back to their console for layouts and
  cheats (`systemFor`), so Plus V3 keeps the N64 layouts and the No Mercy
  cheat list.
- **English by default:** every Japanese game loads its English version
  first. VPW2 English (Complete) is the default VPW2 entry — built from
  the Beta 3 translation with the help screens, all of Royal Road
  Succession, the credits and the remaining move names translated in-house
  (634 strings; tools + tables in western-heart branch
  `muse/vpw2-english-complete`); Beta 3 stays as the second card. VPW64
  English (Star Trinket v1.77 beta) is live; KoC2 and Toukon Retsuden are
  being translated in-house (see Follow-ups). The VPW2 title logo is still
  Japanese katakana — it's artwork baked into the game, not text, and the
  translation doesn't redraw it (same for Beta 3).
- Saves live in the phone browser's own storage (EmulatorJS save states).
  Same browser, same phone, progress is there.

## The one rule: no game files in this repo

**Never commit ROMs, ISOs, or whole-game binaries.** `games.json` lists a
`rom` path per game, but that path exists only on the server (`roms/` on the
Oracle VM), never in git. Each entry records its SHA-1 and its source so the
file can be re-verified any time. The 290 MB EmulatorJS distribution itself
also lives server-side only (the repo keeps the pull script + version
record, not the binaries).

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
4. If it's a Japanese game, the English version is the default entry — the
   Japanese original stays as a separate card after it.

## What can and can't run in a browser

| System | In-browser? | Notes |
|---|---|---|
| N64 (VPW2 ×3, No Mercy ×3 incl. mods, WM2000, Revenge, VPW64 ×2) | Yes | Mupen64Plus-Next via EmulatorJS, standard mode (threads off until https). |
| PS1 (Tekken 3, Street Fighter EX2 Plus) | Yes | PCSX ReARMed via EmulatorJS, .chd files. Both verified booting + reaching fights 2026-11-19. |
| PSP (Tekken 6) | Not yet | PPSSPP is threaded-only, which needs https. File is on the server (856 MB .iso), ready to switch on. |
| GBA (Fire Pro) | Yes, testing | mGBA core ships in 4.2.3; game file not yet added. |
| Dreamcast (Giant Gram 2000) | Not yet | **No Dreamcast core ships in EmulatorJS 4.2.3** — a flycast core has to be sourced from elsewhere before the DC wave can land. A near-complete English patch (v1.0) already exists for Giant Gram. |
| PS1 (Toukon Retsuden, SmackDown 2) | Yes, testing | Toukon is Japan-only with no English patch — we're building the English version ourselves. |
| PS2 (KoC2, TNA, Urban Reign, Soulcalibur II) | No | No playable-speed PS2 core runs in a phone browser. Desktop (PCSX2) — see `guides/desktop-emulators.html` (and the older per-game guides `guides/pcsx2-koc2.html`, `guides/pcsx2-tna.html`). |
| GameCube (WrestleMania XIX) | No | Same story — desktop (Dolphin) — see `guides/dolphin-xix.html`. |
| Xbox 360 (Dead or Alive 4) / PS3 (VF5, TTT2) | No | Desktop (Xenia / RPCS3) — see `guides/desktop-emulators.html`. |
| Modern PC/console (2K, Fire Pro, Wrestling Empire) | No | Play on their own platforms; stream them to the phone — see `guides/streaming.html`. |

## Hosting (Oracle VM)

Server: `bannon-oracle-vm`, Ubuntu 24.04, public IP `132.145.194.139`.
nginx serves `/var/www/arcade/` on port 80. The `roms/` location sends
`Access-Control-Allow-Origin: *` so the player page can fetch game files.
The whole site sends COOP + COEP headers (see Speed above).

**HTTPS (in progress):** a Let's Encrypt certificate is already issued for
`132-145-194-139.nip.io` (expires 2027-02-17) and nginx serves it on port
8443 locally, but the OCI cloud security list still blocks 8443 from the
outside — the rule has to be added in the Oracle console (in progress).
Once it's open: verify the https site, flip `EJS_threads` to true in
`play.html`, re-verify speed per game, and Tekken 6 (PSP) becomes playable.

Deploy (from the Muse workspace, files only — never the ROMs). SSH to the
VM only works through the sandbox HTTP CONNECT tunnel, and the workspace
files are group-only (mode 660/2770), so rsync with `--chmod` or nginx
can't read them (403/404s). No nginx reload is needed for static files.

```bash
# root files
rsync --chmod=Du+rwx,go+rx,Fu+rw,go+r -e 'ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519' \
  arcade/index.html arcade/play.html arcade/games.json ubuntu@132.145.194.139:/var/www/arcade/
# guides + cheats
rsync --chmod=Du+rwx,go+rx,Fu+rw,go+r -e 'ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519' \
  arcade/guides/*.html ubuntu@132.145.194.139:/var/www/arcade/guides/
rsync --chmod=Du+rwx,go+rx,Fu+rw,go+r -e 'ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519' \
  arcade/cheats/*.json ubuntu@132.145.194.139:/var/www/arcade/cheats/
```

Game files on the server (verify SHA-1 after any transfer):

| File | SHA-1 | Source |
|---|---|---|
| `roms/vpw2-clean.zip` (32 MB) | `82dd25a044689eab57ab362fe10c0da6388c217a` | archive.org item `virtual-pro-wrestling-2-freem-edition-20210128` |
| `roms/vpw2-english.zip` (32 MB) | `967e5239ca44fff2271d0971d9300f27f75560ee` | archive.org item `n64patchedwrestlingroms` (S.K. Stylez / AKIClub64 English translation, Beta 3) |
| `roms/vpw2-english-complete.zip` (26 MB) | `3b90d3e03649e9159326390bcb804dcf2fcdd6dd` | Built by Muse from Beta 3 (634 strings: help screens, Royal Road Succession, credits, move names; inner .z64 SHA-1 `303c699157e8489c7f9eae47503f2b7427113606`) |
| `roms/vpw2-freem.zip` (32 MB) | `a394e590ccf9eda965408c23dc98d6bb0bf8ec40` | archive.org item `n64patchedwrestlingroms` (freem Edition) |
| `roms/no-mercy-rev-a.zip` (32 MB) | `91cee3d096f4a76644d8b35b9aead6448909abd1` | Local verified dump (CRC32 `BACEEA13`) |
| `roms/no-mercy-plus-v3.zip` (50 MB) | `bd77a5f1018bd7fdf6c67e08e49fc19ee75c6a91` | archive.org item `n64patchedwrestlingroms` (No Mercy Plus V3 mod; inner .z64 is 68 MB) |
| `roms/no-mercy-unlocked.zip` (26 MB) | `75e4918de85577d4e420fcfacbb6c0d24050c1f5` | archive.org item `n64patchedwrestlingroms` (No Mercy — Unlocked) |
| `roms/wm2000.zip` (32 MB) | `d7d1fad473fef9b61fe5f8273c975ee7c603a51b` | archive.org item `n64patchedwrestlingroms` |
| `roms/revenge-unlocked.zip` (16 MB) | `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64.zip` (16 MB) | `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed` | archive.org item `n64patchedwrestlingroms` |
| `roms/vpw64-english.zip` (16 MB) | `71b837be3054f7e4ca53b9acc9189b3944af16c6` | archive.org item `Retroplay-En-ROMs-2025` (Star Trinket Translations, v1.77 beta) |
| `roms/tekken3.chd` (460 MB) | `a47acb930f89521226a8eb130c633d69f84aa73f` | archive.org item `tekken-3_202503` (BIN/CUE converted with chdman) |
| `roms/sfex2plus.chd` (230 MB) | `3b4aec02297db85296e5febc9dfa5ec587934854` | archive.org item `psx_sfex2p` |
| `roms/tekken6.iso` (856 MB) | `ba1c98d3b30f296c4fe03a68bb7ce51738e069d6` | archive.org item `tekken-6-usa-en-ja-fr-de-es-it-ko-ru.-7z` (PSP, waits on https) |

Cover art on the server (same-origin, under `covers/`): `vpw2.jpg`,
`vpw2-english.jpg`, `vpw2-freem.jpg` (archive.org thumbnails).

SSH to the VM only works through the sandbox HTTP CONNECT tunnel
(see `AGENTS.md` in the Muse workspace). The VM's iptables REJECTs
everything except SSH by default — ports 80/443/8443 were opened and saved
with `netfilter-persistent`. Port 443 is owned by `ttyd` (another lane's
web terminal); the console's TLS lives on port 8443.

## Relationship to GAME-Emulator

`GAME-Emulator/` (repo root) is the desktop intake/library manager: it
imports game files you are authorized to use into a local content-addressed
library and can hand a file off to an installed RetroArch. The arcade is
the other half — the phone web player. Both follow the same rule: no game
files in the repo, import/play only files you are authorized to use.

## Follow-ups

- **HTTPS → threads → 100% speed:** the last step is the OCI security-list
  rule for port 8443. Once it's open: verify the https site, flip
  `EJS_threads` to true, re-measure every playable game (bar: 100%), then
  Tekken 6 (PSP) becomes playable. If threads alone don't get a game to
  100%, core settings / core choice per game is next.
- **English versions (in progress):** KoC2 (translation nearly done, patched
  build + boot test next), Toukon Retsuden (built from scratch — no patch
  exists anywhere). VPW2 is DONE (Complete English version live as the
  default VPW2 entry). Every Japanese game loads in English by default
  when done.
- **Plus V3 on parallel_n64:** fixed 2026-11-19 (boots to the title screen).
  Two things still to check on a phone: pressing Start past the title
  screen (Enter didn't advance it in the desktop test browser — the test
  browser can't send input to the emulator, so this is unverified, not
  broken) and the minor intro graphics glitches on this core.
- **GBA / Dreamcast wave:** Fire Pro (GBA) needs its file added; Giant Gram
  2000 needs a Dreamcast core sourced from elsewhere (none in 4.2.3) plus
  its v1.0 English patch applied.
- **More of the catalog:** AJPW64 (Beta 3), PRIDE Never Die, VPW Salvo, ECW
  mods, and the rest of the `n64patchedwrestlingroms` set are available to
  add the same way.
- The chimera-emulator-hub still points its 32 game links at private
  GitHub Pages URLs that 404 — repoint them at the console once the
  console's repo home is decided (branch + PR, per chimera's
  no-data-loss rules).
