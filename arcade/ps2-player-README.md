# PS2 player — HTTPS stopgap (Render static site)

The PlayStation 2 player (`play-ps2.html`, Play! emulator) needs
SharedArrayBuffer, which only works on HTTPS with cross-origin isolation
(COOP + COEP headers). The arcade itself is plain HTTP until the Oracle
cloud firewall rule for port 8443 lands, so this directory is deployed
as a standalone HTTPS static site on Render as a stopgap. The arcade's
own HTTPS (8443) remains the long-term path — this site is not wired
into the arcade, it's just a link Mars can play from today.

## What's here

- `play-ps2.html` — the player page. Byte-identical to the live file on
  the Oracle VM (`/var/www/arcade/play-ps2.html`), which streams the
  KoC2 ISOs from the western-heart repo (`muse/koc2-raw`) in <=100MB
  pieces. `?game=koc2` (English, default) or `?game=koc2hybrid`.
- `play/Play.js` + `play/LICENSE.txt` — the Play! emulator build
  (Jean-Philip Desjardins, BSD-style licence).
- `play/Play.wasm.b64.00/01/02` — the Play! WASM binary, base64-split
  into three text chunks because the GitHub connector can't push binary
  files. Rebuilt at deploy time by `play/decode-wasm.sh`, which checks
  the SHA-256 against the known-good build.
- `play/decode-wasm.sh` — the build step (see below).

The games themselves are NOT hosted here — they stream from
`raw.githubusercontent.com` (HTTPS, CORS `*`), so there's nothing big
to deploy.

## Render setup (dashboard, one time)

- New → Static Site → repo `mhvnsnt/Bannon`, branch
  `muse/wrestling-arcade`
- Root Directory: `arcade`
- Build Command: `bash play/decode-wasm.sh`
- Publish Directory: `.`
- Headers (both on `/*`):
  - `Cross-Origin-Opener-Policy: same-origin`
  - `Cross-Origin-Embedder-Policy: require-corp`
- The site gets `https://<name>.onrender.com`; the player link is
  `https://<name>.onrender.com/play-ps2.html?game=koc2`

Static sites don't sleep, so the link stays warm. Render auto-deploys
on every push to the branch.

## Updating

If the VM's player changes, re-pull `/var/www/arcade/play-ps2.html`
(and `play/` if the emulator build changed) and push the new files
here. If `Play.wasm` itself changes, re-chunk it (`base64 -w0` +
`split -n 3`) and update the SHA-256 in `play/decode-wasm.sh`.
