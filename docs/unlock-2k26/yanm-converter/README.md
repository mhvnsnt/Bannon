# YANM → Bannon converter

## What this is

`yanm_to_bannon.py` converts WWE 2K19 YANM animation clips into Bannon's
converted-clip JSON format — the same schema as the 2K26 previews in
`bannon-moveset-preview/stages/stage5/deploy/previews/2k26_*.json`
(`move`, `fps: 60`, `duration`, `loop`, `performers[].tracks` with
`{t, q}` quaternion keys, `{t, p, q}` on the Hips track, `_retarget`).

`check_converted.py` validates converted files against that schema
(top-level keys, key shapes, unit quats, ascending times, first key at
t=0, Hips carries p, `_retarget` completeness), optionally comparing
key shapes against a real 2K26 preview file.

## Status: BUILT and TESTED on real YANM data (2026-12-05)

- **12/12 converted sections pass validation** against a real 2K26
  preview (`2k19_C352_s0/s1`, `2k19_C353_s0/s1`, `2k19_C357_s0/s1`,
  `2k19_C35C_s0–s3`, `2k19_C35D_s0/s1` in `converted/`).
- Frame-count agreement **19/19 or 20/20 parts on every section**
  (dt sums + vector cross-check + root-motion dt sum all agree).
- 18 joint tracks per clip (23-bone standard clips); Hips carries
  decoded root motion (e.g. C352_s0: 3.88 m travel over 4.42 s).
- Elbow flag fix + leg-twist fix applied and counted in `_retarget.stats`.

## Usage

```bash
# single .yanm section, or a .bin motion wrapper (1+ sections inside)
python3 yanm_to_bannon.py <clip.yanm | motion.bin>... --out converted/

# re-run the whole test set + validation (needs /tmp/yanm-samples/*.bin)
python3 yanm_to_bannon.py --self-test

# validate on its own (optionally against a real preview for key shapes)
python3 check_converted.py --preview <2k26 preview json> converted/*.json
```

Inputs are read, never modified. No repo code is imported or executed:
the converter is an original stdlib-only implementation of the documented
YANM format (see "Decode basis" in the module docstring).

## Where the YANM source data lives

The brief said "no YANM source files are known to be held anywhere".
That is now **false** — the data was in the project's own third repo:

- **mhvnsnt/western-heart** `teardown/wwe2k19/extracted/ingame/motion/`
  holds the 2K19 motion blobs (1,000 `.bin` files, 22.4 MB). Each `.bin`
  is a small wrapper (192-byte-ish header) holding 1–4 YANM sections.
  Samples used here were fetched read-only via the GitHub API
  (contents endpoint + raw Accept header, no clone).
- **mhvnsnt/Bannon** `tools/2k19-pac/` holds the catalogs indexing the
  full 2K19 unpack: `yanm-catalog-moves.json` (18,862 clips),
  `yanm-catalog-entrance.json` (13,837 clips), plus unpack logs. The
  unpacked `.yanm` files themselves are NOT in git by design
  ("game binaries, never in git" — see that dir's README).
- **mhvnsnt/western-heart** `tools/wwe/` holds the validated decode chain
  this converter's semantics come from: `yanm.py` (structure),
  `yanm_decode.py` (keyframe values, validated 197/200 clips),
  `yanm_root.py` (root motion), `yanm_to_gltf.py` (YANM+YOBJ → glTF),
  `pac_unpack.py`, `catalog_yanm.py`.

## What v1 does NOT do (honest limits, all recorded in `_retarget`)

- **Rest pose NOT composed.** Tracks carry R_anim only. Compose with the
  target rig's rest pose in the retarget layer (`tools/animation_bridge`)
  before play. Do not judge the pose from v1 output alone.
- **No knee bend.** Knee data lives in undeciphered StartingID 0x0001
  blocks — knee tracks are absent.
- **Non-hips Part B tracks not applied** (meaning still open).
- **No finger tracks** (62-bone entrance clips; F0–F3 → Mixamo mapping
  unvalidated).
- **60 fps assumed** (2K19 simulation rate).
- **Frame map assumed** same G = diag(1,-1,-1) + cm→m as the 2K26 path;
  in-engine verification owed.
- **Section pairing unknown.** A `.bin`'s sections come in pairs with
  identical frame counts (presumably the two performers of one move),
  but the wrapper records no attacker/receiver roles — each section is
  emitted as one `performer`. Pairing is follow-up work.
- **No in-game validation yet.** Correctness so far is structural
  (dt-sum agreement, quat norms, schema match). The engine test is owed.

## Still missing for Lane 3's actual goal

The converter exists now, but the **2K20/2K18 clips for the 14 removed
moves are still not in hand** — the data above is 2K19 motion, not 2K20
or 2K18. See FINDINGS.md §6 for the acquisition routes. Note also:
**WWE 2K24 was delisted 2026-02-02** (Steam store page, fetched
2026-12-06) — the "2K24 still sold" line in the brief is out of date,
so the 2K24 extraction path is owner-install-only too.
