# RESUME — PR #2b (bf01 full-set extension)

PR #343 (part 1) + PR #350 (part 2a interim) are MERGED. This file is the
exact resume path for PR #2b. Everything is scripted; no new research
needed.

## State

- `pull-arena-bf01.sh` is running on the Oracle VM under nohup (pid
  1188216, started 2026-11-22 14:48 UTC). Log:
  `/data/2k/extracted/arena-bf01-pull.log`. It re-extracts
  `bakedfile01.cak` from fg-01.bin (GameDrive bf01 CAK does NOT work —
  key unrecovered, 0-byte decompress), pulls 189 ArenaDefs + 183
  PostProcess into `/data/2k/extracted/2k26-subsets/bakedfile01/
  Environment/`, verifies with `cak-verify.js`, deletes the CAK.
- SSH to the VM has been DOWN since ~10:14 EST 2026-11-22 (TCP connects,
  no SSH banner). The pull keeps running regardless. Worst case the wine
  `timeout 7200` fires 16:48 UTC and phases 3-7 run after that.

## Steps (when SSH recovers)

1. Check the pull finished clean:
   `tail -30 /data/2k/extracted/arena-bf01-pull.log` — want
   `size verification passed for arenadefs: 189/189`,
   `size verification passed for postprocess: 183/183`, `DONE`.
   Counts: `ls /data/2k/extracted/2k26-subsets/bakedfile01/Environment/
   ArenaDefs/ | wc -l` (= 189),
   `.../PostProcess/ | wc -l` (= 183).
   If it FAILED, read the log; the CAK is kept on verify failure for
   re-pull. Do NOT re-run unarc while another unarc job runs (pgrep).
2. Rsync the extracts down (NOTE: `-a` fails chown here — use `-rlt
   --no-owner --no-group`):
   ```
   rsync -rlt --no-owner --no-group --chmod=Du+rwx,go+rx,Fu+rw,go+r \
     -e "ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519" \
     ubuntu@132.145.194.139:/data/2k/extracted/2k26-subsets/bakedfile01/Environment/ \
     sources/bf01/Environment/
   ```
   (~320 KB total.)
3. Walk the bf01 files:
   ```
   mkdir -p decoded/raw-defs-bf01 decoded/raw-pp-bf01
   for f in sources/bf01/Environment/ArenaDefs/*.jsfb; do
     n=$(basename "$f" .jsfb)
     node tools/jsfb-walk.js "$f" "decoded/raw-defs-bf01/ArenaDef_$n.json"
   done
   for f in sources/bf01/Environment/PostProcess/*.jsfb; do
     n=$(basename "$f" .jsfb)
     node tools/jsfb-walk.js "$f" "decoded/raw-pp-bf01/$n.json"
   done
   ```
   (The defs builder globs `decoded/raw-defs-bf01/ArenaDef_*.json`;
   the PP builder globs `decoded/raw-pp-bf01/PostProcess_*.json`.)
4. Regenerate compactions + resolved defs:
   ```
   python3 build_compact.py
   python3 tools/build_arena_defs_full.py
   ```
   Expect: defs-raw count 197 (bf03_main 32, bf01_main 165),
   postprocess count 199 (bf03 116 + bf01 83 new... verify),
   resolved `stage/assets/data/wwe2k26-arena-definitions.json` 197
   arenas with join stats printed.
5. Update the two docs' numbers (2a -> 2b full set):
   `stage/docs/2K26-ARENA-CROWD-DATA.md` (the "PR #2b" section) and
   `stage/docs/2K26-ARENA-CROWD-HANDOFF.md` (header + arenas table).
   Fill in the join stats in `msg-pr2.txt` (replace STATS_TBD).
6. Land with `tools/land_pr.py` (branch `muse/2k26-arena-crowd-data-2b`,
   message `msg-pr2.txt`), files:
   - `assets/reference/wwe2k26/arenas/wwe2k26-arena-definitions-raw.json`
   - `assets/reference/wwe2k26/arenas/wwe2k26-arena-postprocess.json`
   - `assets/data/wwe2k26-arena-definitions.json` (UPDATE to lane (f)'s
     file — verify its base SHA at push time per the #309 rule; the
     lander fetches the live head, and the file is only touched by
     this program, but re-check anyway)
   - `docs/2K26-ARENA-CROWD-DATA.md`
   - `docs/2K26-ARENA-CROWD-HANDOFF.md`
   Output: `landing-2b.json`.
7. Create the PR vs `muse/web-upgrade`, wait for mergeable=true,
   merge via endpoint PUT (retry once on 502), verify head moved.
8. Clear staging: delete `decoded/raw-defs-bf01/`, `decoded/raw-pp-bf01/`,
   `decoded/dumps-arenaDefs/` after the merge (all reproducible).
   Update `BLOCKED.md` (item 0 resolved) + the coordinator INVENTORY.
   Report PR # + merge SHA to the coordinator.

## If the VM pull died

- Re-run: scp `pull-arena-bf01.sh` + the two selection JSONs (regenerate
  from the bf01 catalog if /tmp copies are gone — the generator snippet
  is in the lane's shell history; or re-derive: all
  `Environment/ArenaDefs/ArenaDefinition_*.jsfb` + all
  `Environment/PostProcess/PostProcess_*.jsfb` names from
  `bakedfile01-catalog.json.gz`) to `/data/2k/extracted/` and launch
  with nohup as the script header describes. The script is idempotent
  (skips unarc if the CAK already exists at exact size; clears the old
  req dirs).
- VM disk gate is 7.5 GB free; the VM had 23-24 GB free at last check.
