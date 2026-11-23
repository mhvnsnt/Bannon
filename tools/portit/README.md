# PortIT — source (isMrSUL)

Character porter that reads WWE 2K19–2K26 wrestlers (and AEW Fight Forever)
and ports them to WWE SmackDown vs. Raw 2011 (PC port). For Bannon, the value
is its **2K26 reader stack**: it reads `bakedfile*.cak` directly
(`BakeIT.Core`) and parses `.mcd` models (`app/EngineNet/Readers/Mcd.cs`),
listing 2K26 wrestlers/attires as `.mcd` paths — a second, independent CAK +
`.mcd` reader alongside AuroraForge and Bannon's own `mcd.py`.

- **Version:** `main` branch, pushed 2026-11-19 (tarball snapshot; latest
  release v1.4.1, 2026-11-19).
- **Source:** https://github.com/isMrSUL/PortIT
- **License:** see `LICENSE` inside the tarball.
- **Status in this project:** NEW — no PortIT copy existed anywhere in the
  workspace before this landing.

## What's in this folder

| File | What it is |
|---|---|
| `PortIT-main.tar.gz` | Full source tarball (234 entries, 201 files). |
| `PortIT-main.tar.gz.sha256` | SHA-256 of the tarball. |
| `CONTENTS.txt` | Full file listing of the tarball. |

**Verified hash:** `55df6fdf0c0b2bf8d8395027dd5f9347fbb4c4e5ce43d82ec8d2a1c339a1ca03`
(1,547,259 bytes.)

Key paths inside: `app/Core/CakeSource.cs`, `app/Engine/cake/BakeIT.Core.dll`,
`app/EngineNet/Readers/Mcd.cs`, `app/Engine/portit/source_2k.py`,
`app/Engine/k26/*.py` (2K26 model pipeline: `port_2k.py`, `rock_fbx.py`,
`full_port.py`, `k26_face.py`, …), `docs/USER_GUIDE.md`.

## Build / use

- **Windows app:** Avalonia C# app (`app/PortIT.csproj`, `app/EngineNet/`,
  `app/EngineNet.Check/`). Needs the .NET SDK; release builds ship
  self-contained. Prebuilt release (link-only, 45.40 MB):
  https://github.com/isMrSUL/PortIT/releases/download/v1.4.1/PortIT-1.4.1-win-x64.zip
- **Python engine:** the `app/Engine/k26/*.py` files are plain Python 3.
  All of PortIT's Python files (together with AnimIT's, 93 files total)
  pass `python3 -m compileall` on Linux — syntax-verified, not executed
  end-to-end (they expect the C# host + game files).

## Verification (this project, 2026-11-22)

- Tarball SHA-256 verified against the hunt manifest.
- Entry count matches the repo tree (234 entries / 201 files).
- Key reader files spot-checked present inside the tarball.
- The C# app was **not** built here (no .NET SDK on the VM); the Windows
  release binary was **not** downloaded (link-only by disk policy).
- Nothing in this tool was executed end-to-end against a real CAK — the
  Bannon lanes using it should run it against a known-good CAK first.
