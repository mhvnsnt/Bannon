# Registry wired + rings merged — plain-words record (2026-11-22)

Owner instruction: the registry file goes into the game, all 819 hidden
props get used, none of it stays hidden. The rings work was already
approved — no re-review, no re-asking.

## 1. Where the registry goes — how 2K does it

In plain words: in 2K, every prop lives in its own folder with four things
— the shape (`.mcd` file), the paint/materials (`.mtls`), a little settings
file for that prop (`PropConfig.jsfb`, 252 of the 819 have one), and the
textures + the collision shape (`.dds` / `.hkt`, 533 have collision).
The game then puts the props on a shelf (the Create-An-Arena pick list),
and each arena has 128 empty spots where you can place a prop (that is
what a PropsSet is — 88 of those spot-lists were already decoded). An
arena's profile file has numbered slots for parts (309 different part
numbers, 103 of 222 slots empty — free places to attach things).

Bannon does it the same way, in its own files:
- **The list** — `tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json`
  (819 props). This is the file the owner said goes into the game.
- **The shelf** — `src/data/arena_parts_2k.ts` is the shelf the creator
  reads. The new picker brick reads the list and shows it.
- **The picker** — `tools/hidden-assets/BANNON_HIDDEN_PROPS_PICKER.html`.
  It shows all 819 props by kind, lets you search, and places a prop
  into one of the 128 spots. A prop with no finished 3D file yet is shown
  as "needs conversion" and skipped — the game never crashes or shows a
  missing-file error because of it.
- **The spots** — `tools/hidden-assets/BANNON_PROPS_SET.json`. The
  128-spot template every new arena starts from: spots 0–19 already
  filled with the best hidden props (steps at the measured 2K26 default,
  +304.4, 0, ±304.4 cm; announce table; ring bell; light rig; pyro;
  seating bowl; steel cage; WarGames cage; Chamber; Hell in a Cell;
  ambulance; truck; arcade machine; belt pedestal; urn; tube man; crowd
  sign), spots 20–127 empty for the creator to fill from the list.
- **The map** — `tools/hidden-assets/BANNON_HIDDEN_PROPS_WIRED.json`.
  Every prop got a job: arena prop 114, weapon 111, cage/structure 32,
  backstage/Island/Story dressing 116, crowd/signage 19, and 427
  "unknown" props got NO job assigned — their names lie (4124 is called
  Clown Horn but is the icepick, 4128 is called Juggling Pin but is the
  crowbar), so they stay library-only until their 3D file is actually
  seen. Do not guess from the name.
- **The 3D files** — `assets/props/2k26/<prop>.glb`. That folder has to be
  added to BOTH deploy lists (`build_deploy_tree.py` WHOLE_DIRS and
  `bundle_apk_assets.cjs`) when the first 3D files land, or they will not
  load on the phone. That step needs a git push from a machine with git —
  it is not in this text-only PR.

What is usable right now: 12 weapon 3D files are already converted in
the workspace (table, safety cone, kendo stick, icepick, clown shoe,
crowbar, Royal Rumble chair, large door, guitar, casket, thumbtack,
thumbtacks pouch). The 13th, the microphone, has no folder in this list
— it came from the weapons lane, not from the 2K prop folders.
What is not: 797 props still need their shape converted
(`tools/mcd2glb/mcd.py`, VM job — no shape files exist in this workspace;
they live inside bakedfile01 on the Oracle VM). 10 props have no shape
at all, only collision — they are collision-only, not things you can see.

Checks run here: registry IDs match the wired map 1-to-1 (819/819),
PropsSet has 128 points with 20 placed, picker JavaScript passes
`node --check`.

## 2. The rings package — MERGED

- **PR #391 — MERGED 2026-11-22 22:23:35 UTC**, merge commit
  `39413de49b265ed8f87f12200e6404180a58c021`, into `muse/web-upgrade`.
  It had zero reviews and an "unstable" check state, and the merge went
  through anyway under the owner's instruction: he already approved the
  work and does not need to review it again.
- **What "Mars review" actually is, in plain words:** Mars is the
  owner's own GitHub account (the commits are signed
  `mhvnsnt`, email `fmmg.mars@gmail.com`). So "Mars reviews it" always
  meant "the owner looks at it" — and the owner already said yes. There
  is no second person waiting to check it.
- **PR #389 — CLOSED** as superseded by #391 (same rings work, older
  base), with a comment saying so. It was the near-duplicate; #391 is
  the fresher cut.
- **PR #395 — OPEN** (the registry wiring from §1):
  https://github.com/mhvnsnt/Bannon/pull/395 — branch
  `muse/hidden-props-registry-wired` → `muse/web-upgrade`, 1 commit
  `13f4a8e07486f9a47b3acd51442e013202dd9782`, 6 files (+762,731 bytes
  total, registry 399,048 B). It is not merged yet — it was just opened
  in this run. It can be merged the same way #391 was, under the same
  owner instruction.
- **Still NOT in the game yet (VM jobs):** the 7 ring 3D files (~1.2 MB)
  were never in #391 — they need a git push from a machine with git.
  The `BANNON_RING_NSIDED.html` append into `BANNON_v150.html` and the
  fresh `phone_play` census are also still VM jobs. So the rings code is
  merged, but the rings are not on the playable build until those run.
  Same for the registry: the list and picker are in PR #395, but no prop
  3D file is in the repo yet, so nothing new shows up in the game until
  the conversions + git pushes happen.

## Files

- [bannon-registry-wired/BANNON_HIDDEN_PROPS_WIRED.json](sandbox://workspace/bannon-registry-wired/BANNON_HIDDEN_PROPS_WIRED.json)
- [bannon-registry-wired/BANNON_HIDDEN_PROPS_PICKER.html](sandbox://workspace/bannon-registry-wired/BANNON_HIDDEN_PROPS_PICKER.html)
- [bannon-registry-wired/BANNON_PROPS_SET.json](sandbox://workspace/bannon-registry-wired/BANNON_PROPS_SET.json)
- [bannon-registry-wired/HANDOFF_REGISTRY_WIRED_2026-11-22.md](sandbox://workspace/bannon-registry-wired/HANDOFF_REGISTRY_WIRED_2026-11-22.md)
- [bannon-wiring-hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json](sandbox://workspace/bannon-wiring-hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json) (source list, 819 props)
- PR #395: https://github.com/mhvnsnt/Bannon/pull/395
- PR #391 (merged): https://github.com/mhvnsnt/Bannon/pull/391
