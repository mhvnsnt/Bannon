# reference/cannon-es — the literal WH physics layer (NOT landed)

This directory holds the WH physics layer exactly as WH ships it, for
reference and for a future lane if the parent overrules the Rapier
port decision. **Nothing in here is loaded by the Bannon build.**

## Why it is reference-only

Bannon already runs Rapier 0.14 (shared world `window.__bpw`, stepped
by `BPHYS.step`, with `BANNON_ACTIVERAGDOLL`'s twin-body active
ragdoll on top). Landing cannon-es as well would mean a second physics
engine, a second world, and a second ground plane in the same build —
two solvers double-driving the same props. The pull-in lane therefore
landed `src/modules/BANNON_WH_PROPS.js`: a Rapier-backed port of WH's
`physics.js` with the same public API (`addProp`, `loadArenaProps`,
`blast`, `debris`, `koTumble`, `step`) and the same semantics and
defaults, driving the shared Rapier world.

If the parent overrules this and wants the literal cannon-es form,
the port is a drop-in replacement target: `BANNON_WH_PROPS` exposes
the same method names, so callers do not change — only the module
body and the loader below change.

## Contents

- `cannon-es.js` — the cannon-es 0.20.0 ESM build, unmodified, MIT
  (pmndrs/cannon-es). Vendored by WH at
  `game/vendor/cannon-es/cannon-es.js`.
- `ATTRIBUTION.md`, `LICENSE` — WH's attribution note + the MIT
  license text, verbatim.
- `../wh-physics.js` — WH's `game/js/physics.js` (`WHPhysics` class),
  verbatim: the cannon-es world, prop bodies, debris, KO tumble.

## Blob-import recipe (for a future literal-vendor lane)

The single-file Bannon build has no module loader and no import map,
so cannon-es cannot be `import`ed by specifier. The WH-compatible way
to load it in the single-file build is a Blob URL:

```js
// 1. Paste the contents of cannon-es.js into a string (or fetch it
//    from assets/vendor/cannon-es.js at runtime — same file).
// 2. Create a module from it:
const url = URL.createObjectURL(
  new Blob([CANNON_ES_SOURCE], { type: 'text/javascript' }));
const C = await import(url); // the cannon-es namespace
// 3. Hand C to WHPhysics (reference/wh-physics.js, adapted to take
//    the namespace instead of import('cannon-es')):
const phys = new WHPhysics();
await phys.init(scene, { cannon: C });
```

Notes:

- The Blob URL must be revoked after import (`URL.revokeObjectURL`)
  once the module graph has loaded — or kept for the session; it costs
  one object URL, not a second copy of the source.
- `WHPhysics.init` in the reference file calls
  `loadCannon()` → `import('cannon-es')`, which only resolves with an
  import map. The adapting lane must thread the namespace through
  (an `opts.cannon` parameter is the smallest change).
- WH's `WHPhysics.step` steps its OWN world — that stays correct in
  the literal form (cannon-es is a separate world from Rapier), but
  the lane must then decide which props live in which engine and make
  sure no prop is registered in both.
- `WHPhysics` is visuals-only in WH (arena props, debris, KO tumble);
  combat must never read its state. That scope line survives any
  literal landing.
