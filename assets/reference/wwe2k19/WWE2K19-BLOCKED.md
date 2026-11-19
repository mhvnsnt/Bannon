# WWE 2K19 — UNBLOCKED (W4 lane, 2026-11-19)

Staged 2026-11-19 by the wrestling full-pull wiring lane. Two YOBJ
character directories + 5 CAW part sets + the full index, from the
western-heart 2K19 teardown (batch 1, Steam app 817130, owner license).

**Update 2026-11-19 (W4 lane): the three blockers below are now
resolved (blocker 3 partially).** The 6 staged YOBJs are converted
to GLBs in `glb/` (see `glb/README.md`), 42 entrance props are
converted, and a YANM-animated GLB is Blender-validated. The
toolchain lives in western-heart `tools/wwe/` (PR #1775).
Nothing here is wired into the game yet — the GLBs are converted
reference assets, not gameplay models.

## What's here

| Path | What it is |
|---|---|
| `extracted/ch/ch10002/`, `extracted/ch/ch10102/` | 2 character dirs: 6 YOBJ models (incl. 19.1 / 19.3 MB mains), 25 `.bin` sub-blocks (mostly motion data), 1 `.onet`. |
| `extracted/edit/ch/` (5 dirs) | 5 CNPC + 5 CNCT (CAW part data). |
| `glb/` | Converted GLBs: 6 staged character models + 1 animated validation GLB + 42 entrance props. See `glb/README.md`. |
| `INDEX.csv` (1,673 rows) | Full index: 597 DDS textures + 1,000 motion `.bin` + 34 body/head/hair blobs are INDEXED ONLY, not staged. |
| `FILES-SHA256.txt`, `SOURCE-SHA256.txt` | Verification hashes (every file + source PACs). |
| `PULL.md`, `README.md`, `batch1.txt` | Pull notes + the DepotDownloader filelist (42 PACs). |
| `batch2-arena.txt` | DepotDownloader filelist for batch 2 + the arena tree (W4 lane) — `pac/arena/`, `pac/ch/`, `pac/prop/`, `pac/audio/assetconv_p30.pac`, `misc01_start.pac`, `misc04_arena.pac`, `movies/titantron/`, create-mode pacs. Handed to the parent for the Steam run. |

## Blockers — status (2026-11-19)

1. **The PAC toolchain is missing.** RESOLVED — `pac_unpack.py`
   was in western-heart `tools/wwe/` all along (merged as PR
   #1763); the audit's claim was stale. HSPC/SHDC/ZLIB/OODL/BPE
   all work (moves pack 66 PACs -> 217,901 files, 0 errors;
   entrance pack 920 PACs -> 22,069 files, 0 errors).
2. **No YOBJ→glTF converter exists.** RESOLVED —
   `yobj_to_gltf.py` v2 in western-heart `tools/wwe/` (PR #1775):
   true bind pose (rest orientations + offsets), full inverse
   bind matrices, morph-bone proximity parenting. The 6 staged
   YOBJs + 42 props are converted (see `glb/`).
3. **No YANM decode for the motion `.bin` blocks.**
   PARTIALLY RESOLVED — frame counts (dt sums) + Part A
   rotation tracks are decoded and Blender-validated
   (`yanm_decode.py`, `yanm_to_gltf.py`, western-heart PR #1775).
   Still open: Part B values, J_Hips Part B root motion, and
   the knee (StartingID 0x0001) blocks — animation is Part A
   rotations only, in place, straight knees. See western-heart
   `tools/wwe/docs/YOBJ-YANM.md` § Still open.

## The characters — assessed identification (medium confidence)

- **ch10002 — likely The Rock.** Bald (no hair mesh), no beard
  mesh, tattoo-like black markings on the torso/arms in the
  untextured render. 23 sub-objects.
- **ch10102 — likely Stone Cold Steve Austin.** Bald head BUT
  has a `yCS_hair` mesh whose bounds place it on the FRONT of
  the lower face (a beard/goatee mesh, not head hair). 27
  sub-objects, more gear.

Supporting (weak) evidence: a WWE 2K22 slot-ID sheet lists
slot 100 = The Rock, 101 = Stone Cold, and the ch IDs 10002 /
10102 fit a (slot, 02-variant) pattern. BUT the sheet is for
2K22, not 2K19, and the correspondence is inferred, not proven.
No 2K19-specific ch-ID list was found. The untextured T-pose
renders of both look like generic bald muscular men and cannot
distinguish them. **The face DDS textures (not yet extracted)
would be definitive — confirm from textures when batch 2 lands
before treating these IDs as fact.**

## Repo rule — resolved

The 2K19 README says "Raw game files → PRIVATE repo." Bannon IS private
(verified via the GitHub API 2026-11-19 — earlier notes calling it public
were wrong), so staging these extracts here complies with the README's
own rule. The blockers above are technical, not policy.
