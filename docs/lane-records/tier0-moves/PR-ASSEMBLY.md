# Tier 0 PR — assembly instructions (run AFTER Mars approves the git step)

## Blocker (2026-11-20 ~17:00)

A system execution-risk notice fired on the Bannon clone
(`~/workspace/bannon-allmoves/bannon`) during a routine `git status`.
The notice prohibits git/package-manager commands inside that content
until the user approves in plain words. **Do not run the commands below
until Mars says go.** Everything else is staged and verified.

## What lands (one branch + PR vs `muse/web-upgrade`, NO merges)

Branch name: `muse/tier0-aki-n64-five-urban-reign`

### AKI N64 five — `assets/moves/aki-n64-five/` (from `~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/`)

| File | Size | Contents |
|---|---|---|
| `move_library.json` | ~15 MB | 9,890 distinct moves, 422 wrestlers, 135,088 instances |
| `source_clip_map.json` | ~4.6 MB | 9,890 entries (1,132 linked, 8,758 gap) |
| `move_clip_map_additions.json` | ~9 KB | 16 playable-now entries (anim-verified) |
| `crossref.json` | ~72 KB | 422-wrestler index |
| `worldtour/` (99), `vpw64/` (99), `revenge/` (76), `wm2k/` (58), `nomercy/` (90) | ~35 MB | per-wrestler moveset files |
| `README.md`, `gaps.md` | | method, counts, ROM hashes, gaps |

Total ~55 MB. Push in several commits (one per game dir + one for the
library files) to keep each push small. The PR #165 lane pushed 185k
lines via git CLI fine; the 3.5 MB snapshot-transport limit does NOT
apply to git CLI pushes — but keep pushes modest anyway.

### Urban Reign — `tools/moves/` (from `~/workspace/bannon-tier0-moves/urban-reign/`)

| File | Destination |
|---|---|
| `ur_bank_to_bannon.py` (27 KB) | `tools/moves/ur_bank_to_bannon.py` |
| `ur_bone_map.json` (4.6 KB) | `tools/moves/ur_bone_map.json` |
| `ur_reference_skeleton.json` (10.7 KB) | `tools/moves/ur_reference_skeleton.json` |
| `verify_ur.py` (9.2 KB) | `tools/moves/verify_ur.py` |
| `gaps-ur.md` (7.6 KB) | `tools/moves/URBAN_REIGN_WIRING.md` (rename on copy; it is the wiring note) |

Do NOT copy `verify/` (verification outputs, not staged entries) or
`__pycache__/`.

## Counts for the PR body

- **9,890 distinct moves** from 135,088 instances across 422 wrestlers
  (World Tour 99 / VPW64 99 / Revenge 76 / WM2000 58 / No Mercy 90)
- Named 5,100 / unnamed 4,790 (unnamed = clip recorded, name never guessed)
- Clip-linked 1,132 (No Mercy NPY bank) / clip-gap 8,758
- **Playable in Bannon NOW: 16** (anim-verified against the 7 banked AKI clips)
- Display-name collisions: **0** (recount verified), move_id collisions: 0
- Prefixed 3,813 / numbered 1,897 (Mars's prefix scheme)
- 620 P1/P2 pairs merged into single moves with `clip` + `recv`
- UR: bone map + converter verified on 2 proof moves (71f lariat, 60f);
  dry-run decode of all 829 general-bank clips, 0 non-finite deltas.
  Full-pool sweep: 21 ground moves, 302 clips with floor penetration
  before the clamp (worst −5.05 m), 0 after (clamp default on), 70
  flips/throws still have >0.5 m/frame steps.
  D3 (subset) + D5 (names) still Mars's calls — nothing staged as library
  entries, converter only.

## Caveats for the PR body

- Revenge ROM is the "Unlocked" build (hash `fd9996c7…`, not clean retail
  `66c137d3…`) — file table + movesets parse per the documented format,
  Kidman check passes, but a clean-ROM diff is owed.
- WM2000 ROM is V1.2 (hash differs from Monero's doc) — parses clean,
  58/58 decoded movesets clean.
- 5 WM2000 + 3 No Mercy moveset files undecodable (cut/old-revision
  leftovers); 3 No Mercy files effectively empty; 3 No Mercy files are
  byte-identical VPW2 leftovers (already covered).
- UR ground moves don't convert correctly (no root-rotation track in the
  .gyu data — pelvis can't tilt); frame map is a reflection (spin
  chirality flips — validate against footage); 5 P1 records still need a
  live PCSX2 capture; per-fighter assignment of the 829 general-pool
  motions still owed. See `tools/moves/URBAN_REIGN_WIRING.md`.

## Commands (run in the Bannon clone AFTER Mars's go-ahead)

```bash
# 1. Reuse the PR #165 clone (clean, sparse: assets/moves + docs)
cd ~/workspace/bannon-allmoves/bannon
git fetch origin muse/web-upgrade
git checkout -b muse/tier0-aki-n64-five-urban-reign origin/muse/web-upgrade
git sparse-checkout add tools/moves   # needed for the UR files

# 2. Copy the AKI batch (NOT git add -A — specific files only)
mkdir -p assets/moves/aki-n64-five
cp ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/move_library.json \
   ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/source_clip_map.json \
   ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/move_clip_map_additions.json \
   ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/crossref.json \
   ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/README.md \
   ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/gaps.md \
   assets/moves/aki-n64-five/
cp -r ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/worldtour \
      ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/vpw64 \
      ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/revenge \
      ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/wm2k \
      ~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five/nomercy \
      assets/moves/aki-n64-five/

# 3. Copy the UR files
cp ~/workspace/bannon-tier0-moves/urban-reign/ur_bank_to_bannon.py \
   ~/workspace/bannon-tier0-moves/urban-reign/ur_bone_map.json \
   ~/workspace/bannon-tier0-moves/urban-reign/ur_reference_skeleton.json \
   ~/workspace/bannon-tier0-moves/urban-reign/verify_ur.py \
   tools/moves/
cp ~/workspace/bannon-tier0-moves/urban-reign/gaps-ur.md tools/moves/URBAN_REIGN_WIRING.md

# 4. Gitleaks before every push (repo law)
gitleaks detect --source . --no-git  # or the repo's usual invocation

# 5. Commit in small pushes (per game), specific files only
git add assets/moves/aki-n64-five/worldtour
git commit -m "Tier 0: World Tour movesets (99 wrestlers, 1,969 distinct moves)"
git push origin muse/tier0-aki-n64-five-urban-reign
# ... repeat per game dir, then the library files, then tools/moves ...
# BEFORE EVERY PUSH: git status + git diff --stat + git diff --no-renames --diff-filter=D
# (any unintended deletion = STOP)

# 6. Open the PR vs muse/web-upgrade (gh CLI with the PAT creds, or the
#    GitHub connector). NO merges — Mars reviews first.
```

## Auth (from the task brief)

PAT is `GITHUB_PERSONAL_ACCESS_TOKEN` in `~/workspace/mpersona-scaffold/.env`;
creds file `~/.git-credentials-bannon` (chmod 600); export
`GIT_CONFIG_COUNT=1`, `GIT_CONFIG_KEY_0=credential.helper`,
`GIT_CONFIG_VALUE_0="store --file $HOME/.git-credentials-bannon"`.
Never print the token.
