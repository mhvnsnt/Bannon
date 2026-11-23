# AnimIT — source (isMrSUL)

Animation splicer / porter: splice, edit and save moves for WWE SmackDown
vs. Raw 2011, and port moves from HCTP (PS2), WWE 2K26 (PC) and AEW Fight
Forever (PS4). Reads 2K26 CAKs (`app/Core/K26/CakeBridge.cs`,
`app/Porter/cake/BakeIT.Core.dll`); the 2K26 animation-porting engine lives
in `app/Porter/engine/k26/` (`k26.py`, `port_k26.py`, `clip_decode.py`,
`frames11.py`, `retarget.py`).

- **Version:** `main` branch, pushed 2026-11-14 (tarball snapshot; release
  v2.1.0, 2026-11-06).
- **Source:** https://github.com/isMrSUL/AnimIT
- **License:** see `LICENSE` inside the tarball.
- **Status in this project:** already used by Bannon lanes
  (`bannon-decrypted/clips-animit/`, AnimIT maps). Landed here for version
  pinning and so both repos hold the same snapshot.

## What's in this folder

| File | What it is |
|---|---|
| `AnimIT-main.tar.gz` | Full source tarball (138 entries, 116 files). |
| `AnimIT-main.tar.gz.sha256` | SHA-256 of the tarball. |
| `CONTENTS.txt` | Full file listing of the tarball. |

**Verified hash:** `e48b7b0fa80481bfaed0e4ed9743cbc0e1d9fca8557cc46dabbf904dd59f1492`
(1,171,568 bytes.)

Docs inside: `docs/PORTING_GUIDE.md` (HCTP / 2K26 / AEW porting),
`docs/BUILDING.md`, `CHANGELOG.md`.

## Build / use

- **Windows app:** Avalonia C# app (`app/AnimIT.csproj`). Needs the .NET
  SDK; release builds ship self-contained with the .NET runtime and a small
  Python for the porter. Prebuilt release (link-only, 74.90 MB):
  https://github.com/isMrSUL/AnimIT/releases/download/v2.1.0/AnimIT-2.1.0-win-x64.zip
- **Python engine:** the `app/Porter/engine/k26/*.py` files are plain
  Python 3. All of AnimIT's Python files (together with PortIT's, 93 files
  total) pass `python3 -m compileall` on Linux — syntax-verified, not
  executed end-to-end.

## Verification (this project, 2026-11-22)

- Tarball SHA-256 verified against the hunt manifest.
- Entry count matches the repo tree (138 entries / 116 files).
- The C# app was **not** built here (no .NET SDK on the VM); the Windows
  release binary was **not** downloaded (link-only by disk policy).
