# EmulatorJS — upstream version record

The Universal Console self-hosts EmulatorJS from the official release,
instead of loading it from EmulatorJS's CDN. The player code and emulator
cores come straight from the source project; the repo holds this record +
the pull script, and the binaries live on the server only (never in git).

- **Version:** 4.2.3 (latest release, published 2025-07-05)
- **Source:** https://github.com/EmulatorJS/EmulatorJS/releases/tag/v4.2.3
- **Release file:** `4.2.3.7z`, 303,554,683 bytes
- **SHA-256:** `07d451bc06fa3ad04ab30d9b94eb63ac34ad0babee52d60357b002bde8f3850b`
- **License:** GPL-3.0
- **Pulled:** 2026-11-19
- **Served from:** `emulatorjs/data/` on the console server (play.html's
  `CDN` constant points here; `EJS_pathtodata` is the same path)

## Prerelease on hand (not deployed)

- **Version:** 4.3.0-pre (prerelease archive, unevaluated)
- **Release file:** `4.3.0-pre.7z`, 272,494,929 bytes
- **SHA-256:** `0949d75fa5cff05c47e0431443dad6b65e2ebc5f1517cbb09f3d671236d3effd`
- **Status:** prerelease archive on local disk (`emulatorjs-upstream/v430pre/`),
  unevaluated. The blob stays off GitHub per this file's policy; this record
  notes it exists. Recorded 2026-11-23 (landing round 2, games lane).

## Verified

- The CDN's "stable" channel serves this exact release: the CDN
  `loader.js` SHA-256 (`69e0903b…87b2`) matches the release `loader.js`
  byte-for-byte. Self-hosting changes nothing about behavior — it pins
  the version and removes the CDN dependency.
- `data/version.json` in the release reads `"version": "4.2.3"`.

## Cores in this release (the ones the console uses)

| System | Core | Notes |
|---|---|---|
| Nintendo 64 | mupen64plus_next | 4 variants incl. threaded |
| PlayStation | pcsx_rearmed | 4 variants incl. threaded |
| PSP | ppsspp | **Threaded variant only** — needs https + threads, which is why Tekken 6 waits on the secure site |
| Game Boy Advance | mgba | 4 variants incl. threaded |
| Dreamcast | — | **No Dreamcast core ships in 4.2.3.** Giant Gram stays desktop-only until a Dreamcast core is sourced from elsewhere. The Dreamcast controller layout in play.html is ready for when a core exists. |

Alternatives also shipped (not currently used): mednafen_psx_hw (heavier,
more accurate PS1 core), parallel_n64 (alternative N64 core).

## Refreshing

Run `arcade/tools/pull-emulatorjs.sh` on the server — it downloads the
release, verifies size + SHA-256, and extracts `data/` into place. To move
to a newer EmulatorJS release, update VERSION/URL/SHA256/EXPECTED_SIZE in
the script, update this file, re-verify a game boots, and deploy.
