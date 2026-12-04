# Bannon PWM haul — wired (coordinator lane B, 2026-11-22)

Wires the Pro Wrestling Mods mega-batch into the game as workspace bricks.
Owner: mhvnsnt · Repo: mhvnsnt/Bannon · Target branch: `muse/web-upgrade`
(never `main` directly). Nothing here is live until the PR merges.

## What this directory is

| File | What it is |
|---|---|
| `pwm_haul_registry.json` | The verified record: 7 haul items, 2 rebranded arenas, 3 .caks, 13 weapons, 60 clip ranges, texture notes, blocked list. Every number was recomputed from disk in this lane. |
| `BANNON_PWM_HAUL.html` | The brick (fragment): registry embedded + `getArena` / `getWeapon` / `getClipRange` / `getCakGeometry` / `getStardomProfile` accessors. Built by `build_pwm_haul_brick.py` — never hand-edit an embedded count. |
| `BANNON_PWM_HAUL.template.html` | Brick template (`/*__REGISTRY_JSON__*/` placeholder). |
| `build_pwm_haul_brick.py` | Rebuilds the brick from the registry. |
| `build_registry.py` | Rebuilds the registry from on-disk facts (GLB headers, archive sha256, .clips listings). |
| `build_dec_tex.py` | Builds `0046_safety_cone_dec_tex.glb` + `4412_large_door_dec_tex.glb` by transplanting the verified texture mapping from the `*_tex.glb` files onto the `*_dec.glb` geometry. No invented data. |
| `test_pwm_haul.cjs` | Headless harness — **270/270 passed**. `node test_pwm_haul.cjs` |
| `append_pwm_haul.py` | Idempotent append: `--check` / `--run` against an engine file. Marker `<!-- BANNON · PWM HAUL —`. |
| `BINARY_BATCH.md` | The binary batch list for the git-authed machine/VM lane (connector is text-only). |
| `README.md` | This index. |

## Headline numbers

- **Arenas:** NETFED (JCW Lunacy → NETFED, FourSided 18ft, Warehouse, GONE VIRAL, #2980f0) and PROVING GROUND (GM Construct → PROVING GROUND, FourSided 20ft, Gym, PROVE IT, #7f8c8d). Specs already exist at `bannon-gap5/arenas/netfed.json` / `proving_ground.json`; this lane added a `pwmHaul` block to each and fixed the stale "no geometry in hand" comment (the .caks ARE in hand now — opaque, not extracted).
- **Weapons:** 13/13 ship textured — 11 `*_tex.glb` + 2 new `*_dec_tex.glb`. Tris 470,729 → **321,713**. Cone 142,433 → 109,739 (topology floor), door 146,073 → 29,751. Shipped GLBs 37,217,968 B. 64 WebP on disk, 29 .mtls counted in the haul (brief said 30 — 1 unaccounted, flagged in the registry, not invented).
- **Clips:** 60 unique Tribute MotionArea ranges registered UNDECODED (GOO's 42 ⊂ Pimp 60, Pimp-only 18). Zero decoded moves claimed.
- **Extras in hand, not yet GLBs:** 3 lightsabers (.mcd/.mtls/.hkt/.dds), 2 JCW weapons + 4 CleanSuds props (propmaps only), chair variants (12 .mtls + 24 .dds).

## The rule (refuse, never invent)

Same as the choosable lane: Bannon-first, source names only in `source`
fields, WWE 2K26 content kept as extras, never deleted, never promoted.
Anything not in hand returns `{ status: 'MISSING', system, what, why }` —
.cak geometry, Stardom profiles, lightsaber GLBs, propmap-only weapons,
decoded moves. No extraction is claimed that was not done.

## What is NOT in this delivery (stated plainly)

- No .cak geometry extracted (FDIR-opaque on Linux; Windows-only route).
- No CleanSuds .cak / Stardom .arenaprofile contents (RAR5 Unsupported Method).
- No lightsaber GLBs, no decoded Tribute moves, no .hkt → Rapier colliders.
- No repo writes from this workspace — text lands via the GitHub connector
  (branch → PR → merge to `muse/web-upgrade`); binaries go via the VM lane
  per `BINARY_BATCH.md`.
- Nothing here is playable in a live match yet: the brick is a workspace
  draft + headless harness. Playable needs the VM lane (append + deploy +
  fresh `phone_play` census).

## Run the tests

```bash
python3 build_registry.py        # rebuild registry from disk facts
python3 build_pwm_haul_brick.py  # rebuild brick from registry
node test_pwm_haul.cjs           # 270 checks
```
