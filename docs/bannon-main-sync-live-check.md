# Bannon hosted build — live check (read-only)

Checked: 2026-11-23 01:20–01:22 UTC (2026-11-22 20:20–20:22 EST) from this sandbox via curl.
Server: nginx/1.24.0 (Ubuntu) at 132.145.194.139. No deploy, no writes.

## Verdict
**Reachable.** The hosted build IS reachable from this sandbox — HTTP 200 on the main page and on the assets that exist. The prior "HTTP 000 / timeout / policy-blocked" reports do NOT reproduce from here right now. The page matches the earlier "200 / 5,614,597 B / Last-Modified 2026-11-22 16:49:46 GMT" report exactly.

## 1. BANNON_v150.html
- URL: http://132.145.194.139/bannon/BANNON_v150.html
- Status: **HTTP 200**
- Size: 5,614,597 B (Content-Length 5614597, matches downloaded file)
- Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT
- ETag: "6b031d2a-55ac05"
- SHA-256 (full download): cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c
- Content-Type: text/html

## 2. Tier 0 JSON
No file named `tier0.json` exists at either guessed path; the word "tier0"/"Tier0"/"TIER0" appears **0 times** in the served HTML. The served HTML instead references these creation-suite JSONs under `assets/creation/`, all live:
- `assets/data/wwe2k26-tier0/tier0.json` — **404** (162 B nginx error page)
- `assets/creation/tier0.json` — **404**
- `assets/creation/wwe2k26-tier0.json` — **404**
- `assets/data/wwe2k26-tier0.json` — **404**
- `assets/data/wwe2k26-tier0/tier0-manifest.json` — **404**
- `assets/creation/wwe2k26-caw-catalog.json` — **200**, 31,404 B, SHA-256 3df8320943f0c0b46aeacd76ca2ad3498eaab76966d873985602edde5562059e
- `assets/creation/wwe2k26-caw-parts.json` — **200**, 2,286,759 B, Last-Modified Sun, 22 Nov 2026 16:48:15 GMT, ETag "6b031ccf-22e4a7", SHA-256 9c1117520821c697fa1aae99661d661c6ac0b9d26ae20c507f26c56621abb148
- `assets/creation/wwe2k26-creation-suite-extended.json` — **200**, 7,722 B
- `assets/creation/wwe2k26-championship-registry.json` — **200**, 20,460 B
- Also referenced in HTML: `assets/creation/wwe2k26-caw-part-names.json`, `assets/creation/wwe2k26-entrance-registry.json` (not individually fetched)

So: Tier 0 content appears to live under the `wwe2k26-*` creation files, not under any `tier0` path. If a "Tier 0" brick is expected, its marker/name does not appear in the served page.

## 3. Clips manifest + CDG2 clip
- `assets/moves/2k26/clips-animit/clips-manifest.json` — **200**, 35,662 B, Last-Modified Sun, 22 Nov 2026 16:49:11 GMT, ETag "6b031d07-8b4e", SHA-256 5cf910dcde5c5349f1b5e5586d5976c57589677971fb8a1956505f214d787f9d
  - Manifest format: "bannon-2k26-decoded-clips v1 (AnimIT ClipBridge JSON shape…)"; game WWE 2K26 v1.06; decoder isMrSUL/AnimIT K26 ClipDecoder @ 0fb2c28.
  - Declares 97 clips, 71,066,320 total bytes; 97 entries parsed.
- `assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json` — **404**. The hash `3F4D42E950B75DE4` appears **0 times** in the manifest. It is not one of the 97 landed clips (first hashes: 5CD13FDCA555CD75, 0E6B46B708ADA910, 598AD772B9EAD7EF, …).
- Spot-check of a real manifest entry: `5CD13FDCA555CD75.json` — **200**, 61,743 B (matches manifest `bytes` field).
- Chop clip `17926A6CD2694320.json` (motion_id 4662, "Reach - Chop", 138 frames, 479,180 B per manifest) — **200**, 479,180 B, Last-Modified Sun, 22 Nov 2026 16:49:11 GMT, ETag "6b031d07-74fcc", SHA-256 19a6878ae4bff191784fd1f74ed7e8cbd57c6be2aebda39b23d50240aa86f6f1.

## 4. Brick markers in served HTML (grep of full 5,614,597 B download)
- `BANNON_BRAWL_ARENAS` — **ABSENT (0)**
- `BANNON_CHOOSABLE_2K26` — **ABSENT (0)**
- `CAW-INFINITE` / `caw-infinite` — **ABSENT (0)**
- `BANNON_2K26_TIER0` — **ABSENT (0)**
- `BANNON_CLIPS2K26` — **PRESENT (6 occurrences)** — brick `BANNON_CLIPS2K26 v1.0.0`, comment "BANNON · 2K26 CLIPS (decoded AnimIT motion clips — lookup brick, 2026-11-21)", "PR #231: 97 clips landed, 26 motions, 71.1 MB". The HTML fetches `assets/moves/2k26/clips-animit/clips-manifest.json`.
- `tier0` / `Tier0` / `TIER0` (any case) — **ABSENT (0)**

## 5. Ring kit + chop in served HTML
- **Ring kit: PRESENT.** `BANNON_RING_2K` brick (7 occurrences of the string), comment: "BANNON_RING_2K — the REAL WWE 2K26 ring kit as the default ring … Loads the real 2K26 ring-kit GLBs (converted from bakedfile01.cak, re-textured from the CAK's own .dds files) as the default ring in every arena." Also `ring-kit` (1), `BANNON_RINGRULES` present. `ringKit`/`RING_KIT`/`steelSteps` literal strings: absent (0) — the steps marker is not in the page under those names.
- **Chop: PRESENT (by name + hash, not by numeric id).** The literal `4662` appears **0 times** in the HTML, but the chop is wired by hash: `var STANCE = '17926A6CD2694320', STRIKE = '17926A6CD2694320';` and a comment: "locomotion states hold a REAL 2K26 stance (frame 0 of the decoded 2K26 'Reach - Chop'…), and an attack plays the 2K26 strike." The string `chop` appears 24 times (mostly move names / "knife-edge chop" etc.); `Reach - Chop` appears 1 time. The manifest confirms motion_id 4662 = "Reach - Chop" = hash 17926A6CD2694320, and that file serves 200 (see §3).
- `BANNON` appears 2,599 times overall in the page.

## Notes / caveats
- Fetched copies were kept in /tmp only and deleted after hashing; /tmp was already 99–100% full (512 MB tmpfs) before this check, which caused one transient curl write failure (caw-parts.json download, error 23) — retried via streaming SHA, which succeeded. The full /tmp did not affect any status/size result.
- Only the URLs above were probed; no other tier0 filename variants were exhaustively enumerated. The 404s are for the exact guessed paths listed.
- This check confirms reachability and served content only; it does not execute the page in a browser (no JS runtime verification that the bricks actually load/run client-side).
