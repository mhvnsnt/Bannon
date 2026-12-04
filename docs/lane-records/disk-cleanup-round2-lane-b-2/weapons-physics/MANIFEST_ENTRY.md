# Manifest entry (for the parent assembler)

Merge into `src/modules/manifest.json` (currently lists only `editor.js`).
Load order matters: the movement brick first (base layer), then the active
ragdoll brick (physics layer on top).

```json
{
  "modules": [
    "editor.js",
    "BANNON_MOVEMENT.js",
    "BANNON_ACTIVERAGDOLL.js"
  ]
}
```

(Adjust to the manifest's actual schema at assembly time — verify against
`src/modules/manifest.json` on the target branch. If the schema is a bare
array, append the two filenames in the same order.)

## Payload → repo path map

| Payload path | Repo path |
|---|---|
| `payload/src/modules/BANNON_ACTIVERAGDOLL.js` | `src/modules/BANNON_ACTIVERAGDOLL.js` |
| `payload/src/modules/BANNON_MOVEMENT.js` | `src/modules/BANNON_MOVEMENT.js` |
| `payload/docs/physics/PHYSICS_API.md` | `docs/physics/PHYSICS_API.md` |
| `payload/docs/physics/EUPHORIA_EVIDENCE.md` | `docs/physics/EUPHORIA_EVIDENCE.md` |

## Assembly notes

- Both bricks are MODULE FORM (no `<script>` tags) — spliced raw by
  `node scripts/build_web.cjs` at `<!--@BANNON_MODULES@-->`. Do NOT
  hand-edit `BANNON_v150.html` (build output).
- The movement brick v1.0.9 REPLACES the v1.0.8 brick wherever it lands
  (the v1.0.8 brick was injected before `</html>` via `inject-brick.cjs`
  in the movement lane's test overlay; in the repo it belongs in
  `src/modules/` per the build). Do not land both versions.
- `BANNON_ACTIVERAGDOLL.js` must NOT be loaded without
  `BANNON_MOVEMENT.js` v1.0.9: v1.0.8's `impulseBalance`/`rootFeedforward`/
  `footPin`/`installStepARWrap` would fight the motor drive (v1.0.8's
  stepAR wrap would re-wrap the replaced stepAR; its impulse layers
  setLinvel the same bodies the motors drive).
- `scripts/build_web.cjs` EXISTS at HEAD on `muse/web-upgrade` (verified
  via `git ls-tree`) even though it is absent from the movement lane's
  sparse `fix/repo` worktree.
- Discrepancy for the parent: PR #190/#196/#201 bricks were APPENDED
  before `</html>` (commit `57f35c0a`), not placed in `src/modules/`,
  despite the build script existing. This lane followed the task's
  explicit instruction (modules). If the parent assembles via the append
  pattern instead, add a `<script>` wrapper around each brick file at
  assembly time — both bricks are safe in either placement (engine globals
  are read defensively; LIFTPHYS is read lazily per frame).
