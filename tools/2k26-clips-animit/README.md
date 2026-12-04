# tools/2k26-clips-animit — decode WWE 2K26 animation clips into playable keyframes

Plain language: a 2K26 move's animation lives in a `.clips` file as a
compressed bitstream. This folder holds the tool that turns that bitstream
into plain per-frame joint positions and rotations (JSON), plus the scripts
that pick the clips, check them, and pull more `.clips` files out of the
game archives. The decoded clips live in
`assets/moves/2k26/clips-animit/`.

## The decoder: K26Decode (AnimIT's K26 decoder + a headless harness)

`K26Decode/` is a minimal .NET 8 console app. The `K26/` sources are
vendored verbatim from **isMrSUL/AnimIT** (MIT, commit `0fb2c28`) — see
`THIRD-PARTY-NOTICES.md`. `Program.cs` is Bannon's own harness. The full
AnimIT app is a Windows GUI targeting .NET 10; this console app is the
decoder core only, so it builds and runs on Linux with the .NET 8 SDK.

Build (needs the .NET 8 SDK; `dotnet-sdk-8.0` from apt on Ubuntu 24.04):

```sh
cd tools/2k26-clips-animit/K26Decode
dotnet build -c Release
```

Run (binary at `bin/Release/net8.0/K26Decode`):

```sh
# Check a whole .clips bank decodes cleanly (exact bit consumption + finite samples):
K26Decode --clipbankcheck in.clips out.json
# Decode one single-entry .clip payload to JSON:
K26Decode --decodeclip in.clip out.json
# Decode every entry of a .clips bank, one JSON per clip + manifest.json:
K26Decode --decodebank in.clips outdir/
# Decode only the entries for the listed motion IDs (comma-separated):
K26Decode --decodebank-select in.clips outdir/ 50005,50079,50199
```

Output shape per clip (same as AnimIT's `ClipBridge.Run`, plus headers):

```json
{
  "ok": true, "clip_hash": "0E6B46B708ADA910", "motion_id": 24,
  "frames": 111, "fps": 60, "duration_s": 1.85, "tracks": 26,
  "reduced": true, "used_bits": 51666, "finite": true,
  "bones": [{ "hash": "…", "t": [[x, y, z], …], "q": [[w, x, y, z], …] }]
}
```

- `t`: translation per frame — an OFFSET from the joint's rest local
  translation, in centimetres. `q`: rotation per frame — an ABSOLUTE
  local quaternion `[w, x, y, z]` (the source stores a log-quaternion;
  the bridge converts it). See `docs/2K26-CLIPS-ANIMIT.md` for the full
  conventions (axes, rig, track families).

## Verification: fk_verify.py

`fk_verify.py <clip.json> <skeleton_ref_26.json> <out.png>` runs forward
kinematics through AnimIT's 166-joint 2K26 rest skeleton and checks:

- bone lengths stay constant across frames (rigid body check),
- the root stays on the ground plane and travels continuously,
- hips/feet heights are sane,

then renders 6 frames as 3D skeleton plots (internal eyes-on check only —
never a showcase; Mars wants move proof on a real rigged body, which is
the retargeting job's output, not this).

`skeleton_ref_26.json` is NOT vendored; fetch it from the AnimIT repo
(`app/Porter/engine/data/skeleton_ref_26.json`). Needs Python 3 + numpy +
matplotlib.

## Landing-set builder: build_landing_set.py

Selects the verified sample set from raw decoder output, rounds floats
(`t` to 4 decimals, `q` to 6 — measured worst quaternion-norm drift
6.3e-7), and writes the landed files + manifest + full decode report.
Edit its `META` table and selection rules to grow the set.

## Getting more `.clips` files: pull-animit-bf03.sh

`pull-animit-bf03.sh` (with `selection-animit-bf03.json` and
`verify-motion-ids-animit.js`) re-extracts `bakedfile03.cak` from the
FitGirl `fg-01.bin` on the Oracle VM with the proven unarc/Wine pattern,
pulls 7 easy-moves MotionArea files via Aurora's CAK helper, verifies
sizes + header motion IDs, and deletes the CAK afterwards. Adapted from
the Nakamura Kinshasa pull (`pull-kinshasa-clips.sh`), which succeeded
2026-11-20.

**It is disk-gated: it refuses to run below 5.0 GB free on the VM.**
2026-11-21 status: the gate FAILED (3.9–4.2 GB free) — the powerbomb /
suplex / clothesline files wait on VM disk relief. Do NOT run it with a
lowered gate: a failed run can strand a partial 2 GB CAK on disk.

Also recorded in the script header: the pre-downloaded CAKs under
`/data/2k/downloads/2k26/WWE 2K26/` do NOT work with this pipeline
(bf01: key unrecovered, Oodle returns 0 bytes; bf03: "could not recognize
this CAK catalog version"). Only the fg-01.bin re-extract works.

## Reproducing this lane's decode from scratch

1. Build K26Decode (above).
2. Fetch the `.clips` files from the Oracle VM
   (`/data/2k/extracted/2k26-subsets/bakedfile0{1,3}/Animation/Acts/Basic/`).
3. `--decodebank-select` each file for its target motions (the motion
   lists are in `docs/2K26-CLIPS-ANIMIT.md` and in `build_landing_set.py`).
4. `--clipbankcheck` every file (must print `ok:true`, `exactBitConsumption:true`).
5. `fk_verify.py` at least one clip per new file.
6. `build_landing_set.py` to build the landed set.
