# Part B — KoC2 GLBs wired into the moveset creator's 3D preview

Done 2026-11-21 ~16:30 EST. Live at http://132.145.194.139/moveset/.

## What changed (live)

- `models/koc2/<id>.glb` — all 155 rigged KoC2 GLBs deployed (44 MB).
- `app.js` (3087 → 3214 lines, node --check OK) patched from the live
  v9.1 + renders file:
  - `KOC2_MODELS` map (155 ids, generated from glb/ filenames).
  - Detail strip MODEL line: `KOC2 3D MODEL` when the selected wrestler
    has a GLB, `NO 3D MODEL YET` when not. Updates on selection change
    (renderRoster rebuilds it from `state.rosterSel`).
  - `setRingModel()` now shows the selected wrestler's KoC2 GLB
    (`displayKoc2Id()`), cached per id, same fitObject(2.3) + seating
    (x +0.5, z +1.0, y = base + matY()). Bannon loads in the background
    via `ensureBannonModel()` so previews stay instant. Fallback to
    Bannon when no GLB / load failure / practice view.
  - Preview swap (the safe approach, implemented, not the fallback):
    `begin()` sets `previewSwap` and re-seats Bannon for playback;
    `stopPreview()` restores the KoC2 display model. Clips only ever
    drive the Bannon Mixamo skeleton; the KoC2 rig is display-only.
  - Ring-switch re-seats cached KoC2 models too.

## Facing (measured, not assumed)

KoC2 GLBs face **+Z** in glTF space (nose/toe-box on +Z from mesh
vertices; chest/hip extents agree; Blender render camera was on -Y =
front). The creator camera sits at +Z, so rotation 0 faces the camera.
No faceTarget/rotation needed — confirmed by screenshot (zoom3: chest
and knees face the camera). Bannon still faces +X as before.

## Verification (Playwright Chromium, 390x844, live site via SSH tunnel)

9/10 checks passed; the 1 fail is explained, not a defect (see below).

- (a) Nakamura roster: MODEL line `KOC2 3D MODEL` — PASS + screenshot.
- (b) Nakamura edit view: modelGroup child IS the Nakamura KoC2 GLB,
  position [0.5, 1.07, 1.0], feet on the mat, facing camera — PASS.
- (c) Vader roster: `NO 3D MODEL YET`; edit view shows Bannon, zero
  KoC2 load attempted — PASS.
- (d1) Real tap on FLYING SHINING TRIANGLE: pending chip
  `NO PREVIEW CLIP YET — ANIMATION FIX IN PROGRESS`, KoC2 untouched —
  PASS. No clips exist yet (no data/previews/ dir on the server).
- (d2) Stubbed-clip swap test (clip object injected into previewCache;
  the swap code path is the production path): begin() swaps display to
  Bannon + `PREVIEWING` chip; stopPreview() restores KoC2 — PASS, both
  screenshot.
- The "no JS page errors" FAIL = 2 console 404 lines, both explained
  via the nginx log: `/favicon.ico` (pre-existing, every page load)
  and the expected preview-clip 404. Zero JS exceptions (no pageerror
  events). No other failed requests.

## Files in this dir

- `app.js.live` — the pre-patch live file (backup).
- `app.js` — the patched file now live on the server.
- `patch_app.py` — the patcher (exact-match replacements, asserted).
- `verify_live.js` — the Playwright harness (runs against an SSH
  tunnel on 127.0.0.1:18080; direct browser egress is proxy-blocked
  and Chrome 159 auto-upgrades the bare-IP http URL to https).
- `verify/*.png` — screenshots (a/b/c/d + zoom crops).

## Follow-ups for the parent (not done here)

- `index.html` still pins `app.js?v=9` and nginx sends no
  Cache-Control, so returning visitors may hold a stale cached app.js
  for a while. A `?v=` bump (index.html) belongs with the parent's PR
  sequencing, not a lone lane edit.
- `/favicon.ico` 404s on every page load (pre-existing).
- No PR made per instructions; parent handles sequencing.
- Real-clip playback on the swapped Bannon body still awaits the
  preview-clips lane (first real clip will exercise the same begin()
  path the stubbed test already proved).
