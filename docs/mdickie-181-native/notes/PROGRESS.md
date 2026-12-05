# Native analysis — PROGRESS

## 2026-12-04 ~21:00 — setup
- Read DIFF-REPORT.md + newest-pull REPORT.md. 1.8.0 reference numbers captured in
  `notes/ref-180.md` (to be written from REPORT.md §2-§5).
- Inputs in workdir: `libil2cpp.so` (55,050,088), `global-metadata.dat` (7,430,052).
  Unity 6000.3.25f1, metadata v39.
- Toolchain state: no java/dotnet/ghidra/Il2CppDumper on VM at start.
  - capstone 5.0.7 installed (venv).
  - dotnet 8.0.34 runtime installed (~/.dotnet).
- Parallel dump lane workdir `~/workspace/mdickie-181-dump/` does NOT exist yet (checked
  21:00) — proceeding with own dump pass per brief.

## Tooling findings (v39 is the blocker everywhere)
- Il2CppDumper v6.7.46 (latest release): `ERROR: Metadata file supplied is not a
  supported version[39]` — master caps at v31.
- Hex-patch test (version 39 -> 31): parse fails at Metadata.cs:102
  (ToDictionary) — v39 header/table layout differs from v31, not just the number.
- Cpp2IL latest release 2022.0.7 — too old for v39. LibCpp2IL is a dir inside the
  Cpp2IL repo (no separate repo); Cpp2IL repo default branch has current code but
  releases are stale.
- GitHub search found v39-capable forks:
  - `xy0-dev/Il2cppDumper_v39` — "Updated to il2cpp metadata v39", source only.
  - `Universy-oficial/IL2CPP-DUMPER-2.0` — Android APK only, not usable here.
- git clone over https FAILS in this sandbox (proxy asks for credentials);
  use codeload tarballs via curl instead.
- dotnet SDK 8.0 install RUNNING (backgrounded 21:0x) to build the v39 fork.

## Next
1. Build xy0-dev Il2CppDumper fork -> run dump -> dump.cs + method addresses.
2. Disassemble target methods (capstone helper `dis.py`, literal-pool float
   resolution) and recover (a)-(g) numbers vs 1.8.0 refs.
3. Ghidra only if control flow (parry tables) resists capstone reading.
