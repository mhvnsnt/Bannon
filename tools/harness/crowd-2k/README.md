# BANNON_CROWD_2K standalone harness

Exercises the `BANNON_CROWD_2K` brick byte-for-byte as it runs in the game,
without the full engine: stubs the exact globals the brick touches
(`scene`/`camera`/`arenaGroup`/`ARENAS`/`arenaIdx`/`buildArena`/
`updateArenaAnim`/`crowdReaction`/`Crowd`/`BANNON_KAYKIT`) and loads the real
2K19 bowl GLBs. The "before" crowd is a from-parameters reimplementation of
the engine's v152 instanced box crowd (band bounds/counts read from
`BANNON_v150.html`); it is NOT copied engine code.

## Run

```sh
cd tools/harness/crowd-2k
# bowl GLBs (already in the repo via PR #141) — copy or symlink them here:
mkdir -p assets lib
cp ../../../assets/reference/wwe2k19/glb/arenas/arstadium00029.glb assets/
cp ../../../assets/reference/wwe2k19/glb/arenas/arstadium00011.glb assets/
# three r128 + GLTFLoader (same versions the engine uses):
cp ../../../assets/lib/three.min.js lib/ 2>/dev/null || true  # see note below
BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
  NODE_PATH=$HOME/workspace/.pw-tmp/node_modules node capture_standalone.cjs
```

`capture_standalone.cjs` assembles `standalone.html` from
`standalone_template.html` + the brick (read from the repo's
`BANNON_v150.html` — it extracts the brick between the `<!-- BANNON · 2K
CROWD` marker and `</script>`), serves it, and captures the shot list into
`docs/crowd/evidence/` plus `metrics.json`.

Note: `lib/three.min.js` and `lib/GLTFLoader.js` are NOT in this directory —
they live in the crowd lane's workdir harness (`harness/lib/`). Use the
engine's own three r128 build + GLTFLoader; the harness needs exactly the
versions the game ships.

## Shots

`before-*` (KayKit mode: old box crowd + the fixed -Z corridor) vs `after-*`
(2K crowd default). Cameras: `wide` | `close` | `ringside` | `high` |
`entrance` (from the stage, down the ramp) | `ramp` (from the ring, up the
ramp). The entrance/ramp shots are the layout proof: the entrance way must
read clear. Each shot also records a deterministic ramp check — fans in the
entrance corridor must be 0 (`rampOn`, `oldRampOn` in `metrics.json`).

## What it proves (and what it doesn't)

Proves: the exact brick bytes build a crowd on the real bowl, the fan
counts / draw calls / triangles per quality, and the ramp stays clear.
Does NOT prove the in-game integration — that's
`tools/harness/crowd_2k_capture.cjs` (boots the real game).
