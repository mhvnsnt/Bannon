# Third-party notices — tools/2k26-clips-animit

## AnimIT — the WWE 2K26 `.clips` decoder (MIT)

The `K26Decode/K26/` directory vendors 8 C# source files verbatim from
**AnimIT** by SUL (MrSUL), repository `isMrSUL/AnimIT` (public, MIT License):

- `ClipBank.cs`, `ClipBridge.cs`, `ClipDecoder.cs`, `ChannelDescriptor.cs`,
  `Fnv1a64.cs`, `LsbBitReader.cs`, `TransformGroup.cs`, `TransformGroupReader.cs`

Provenance (verified 2026-11-21):

- Source: https://github.com/isMrSUL/AnimIT
- Commit vendored: `0fb2c28` ("Add the Discord server to the README and user guide")
- Release: AnimIT 2.1.0 (first public release)
- License: MIT — Copyright (c) 2026 MrSUL. Full license text below.
- What it is: the recovered native 2K26 clip decoder (the K26 classes are
  marked "Recovered from Downloads/Animation/AdefStudio" in the source).
  AnimIT's own notes claim 262/262 test clips exact and 392/400 retail
  clips decode (the rest are empty). This lane verified it independently:
  124/124 decoded clips consumed their bitstream exactly, all samples
  finite, all quaternions unit-norm — see `docs/2K26-CLIPS-ANIMIT.md`.

`K26Decode/Program.cs` and `K26Decode.csproj` are Bannon's own thin
headless harness around those files (new code, same MIT terms as the rest
of this repo's tooling): it adds `--clipbankcheck` (decode + finite-check
every entry), `--decodeclip` (single entry to JSON, same shape as
AnimIT's `ClipBridge.Run`), `--decodebank` (every entry to JSON) and
`--decodebank-select` (only entries whose header motion ID is listed).

The full AnimIT application (Avalonia GUI, SvR 2011 editor, Python
porter) is NOT vendored — only the 8 decoder files. The porter-side
Python (`app/Porter/engine/k26/`) was used as a reference for the
conventions (60 fps, +X left, -Y up, -Z forward, centimetres, rotations
as absolute local quaternions, translations as offsets from rest) and
for the 166-joint rest skeleton (`skeleton_ref_26.json`, used by
`fk_verify.py` — that JSON is NOT vendored; fetch it from the AnimIT
repo if you need to re-run the FK check).

MIT License text (from AnimIT's `LICENSE`, verbatim):

```
MIT License

Copyright (c) 2026 MrSUL

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## AuroraForge NT100 Animation Toolchain 2.1.14 (NOT vendored)

The VM-side extraction and catalog steps use Aurora's toolchain
(`cak-extract-plan.js`, `clips-layout.js`, `AuroraCakHelper.exe` under
Wine) — see `pull-animit-bf03.sh` and the clip-link lane's
`tools/2k26-clip-link/README.md` for URLs, hashes and VM paths. No
Aurora source is vendored here.
