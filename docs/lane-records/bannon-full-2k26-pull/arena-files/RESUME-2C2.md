# RESUME — PR #2c-2: bf01 Environment remainder (149 files)

## What is queued (already staged on the VM — nothing to re-upload)

- `/data/2k/extracted/pull-arena-bf01b.sh` — second fg-01 re-extract
  (same proven pattern as pull-arena-bf01.sh; `timeout 1800` on unarc)
- `/data/2k/extracted/sel-bf01-env-rest.json` — 149 files:
  CAA_ArenaDefs 15 + Arena_Common + ColorOverrides +
  GameAreaCollisions 21 + EnvironmentSetup 2 + ParticleSet 2 +
  Match_Types/Inferno 1 + PropsSet 106 (~190 KB total)

## Launch (only when NO unarc job is running)

```sh
ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 ubuntu@132.145.194.139
pgrep -af unarc_cmd.exe   # MUST be empty — never two unarc jobs
nohup bash /data/2k/extracted/pull-arena-bf01b.sh > /data/2k/extracted/arena-bf01b-pull.log 2>&1 &
```

The audio lane is working through fg-03 batches (27 .pck files staged
2026-11-22 ~12:20 EST); batch B (lines_2.pck + music_5.pck) was still
running at last check. Poll `pgrep -af unarc_cmd.exe` between batches.

## After the pull finishes (script self-verifies via cak-verify.js)

1. rsync to the workdir (ABSOLUTE key path, `-rlt --no-owner --no-group`):
   `rsync -rlt --no-owner --no-group -e "ssh -o ProxyCommand='nc -X connect -x 198.19.0.1:3128 %h %p' -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519" ubuntu@132.145.194.139:/data/2k/extracted/2k26/Environment/ sources/bf01/Environment/ --include='CAA_ArenaDefs/**' ...`
   (or rsync the whole Environment dir — the script leaves only the
   selected files; check the log for the exact dest dir)
2. Walk the new jsfb files into `decoded/raw-env-bf01/` with
   `tools/jsfb-walk.js` (skip-if-exists loop; run in background).
3. Extend `build_compact.py`:
   - `build_propsets()` ALREADY reads `decoded/raw-ps-bf01/` — walk the
     106 bf01 PropsSets THERE (filenames `Environment_PropsSet_<name>.json`).
     bf03 wins on overlap; bf01 versions kept when they differ.
   - Add builders for CAA_ArenaDefs (15 templates), GameAreaCollisions
     (21), EnvironmentSetup (2), ParticleSet (2), ColorOverrides,
     Arena_Common. Inferno: compare bf01 copy against the bf03 one
     already landed; add a `bf01_version` note if it differs.
   - Reuse the walk + `scal`/`vec3`/`pp_scal`/`compact_value` helpers.
4. Regenerate stage, update docs (2K26-ARENA-CROWD-DATA.md +
   2K26-ARENA-CROWD-HANDOFF.md), land via `tools/land_pr.py` with a
   `msg-pr2c2.txt` (branch `muse/2k26-arena-crowd-data-2c2`), create
   PR vs `muse/web-upgrade`, verify mergeable, merge via endpoint PUT.
5. Clean the walk dirs after merging (all reproducible from sources/).

## State at handoff (2026-11-22 ~12:20 EST)

- Merged: PR #343 (b91f33bf), #350 (2bc4c15c), #360 (ee4dbca1),
  #361 (68c0802c). Head at 68c0802c after #361.
- `decoded/raw-defs-bf01/`, `decoded/raw-pp-bf01/`,
  `decoded/dumps-arenaDefs/` deleted after landing (reproducible).
- `decoded/raw-ps-bf03/` KEPT (build_compact.py re-reads it for the
  propsets merge); `sources/bf01/` + `sources/bf03/` kept (small).
- The `build_compact.py` entrance-lists + CAS-screens builders now
  SKIP gracefully (their raw walks were deleted after landing in #343).
