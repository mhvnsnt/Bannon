# Wrestling Empire 1.8.1 vs 1.8.0 — DIFF REPORT

**Lane:** mdickie-181-diff, spawned 2026-12-04 14:48. Workdir: `~/workspace/mdickie-181-diff/`
**Baseline:** v1.8.0 full C# decompile (Steam Mono build), `~/workspace/godwithin-we-devilwithin/sources/we-decompile/decompiled/Assembly-CSharp/` — 89 `.cs` files, 212,784 lines, ilspycmd 8.2.
**Target file:** `~/workspace/browser_downloads/sess-606233898/browser-download-20261204T204648.467952183Z-0-Wrestling_Empire_1.8.1_APKPure.xapk` — 370,164,212 bytes, SHA256 `e64b834c6cdb1e5f369d3c34ac83f8bdaeddb43c7adc128fa3b3910428cdd6e3`, manifest version_name 1.8.1 / version_code 88 / package `com.MDickie.WrestlingEmpire`. (Copy held in this workdir as `we-181.xapk`.)

## VERDICT — the line-level diff cannot be done from this file

**The 1.8.1 Android build is IL2CPP, not Mono. There is no `Assembly-CSharp.dll` in it.** The task as specified (decompile the DLL with ilspycmd, diff the line refs) is impossible from this file, and this lane stopped at that finding per its brief — no alternative method was improvised.

This does not mean 1.8.1 changed the systems, and it does not mean it didn't. It means the evidence needed to answer is not in this file in a readable form. Everything in §2 below is what could still be established without method bodies; everything in §3 is what remains unverified.

## 1. Proof the build is IL2CPP (and no DLL exists anywhere in the package)

Full inventory of the XAPK (a zip; unpacked to `xapk/`):

| Part | Size | Contents relevant here |
|---|---|---|
| `com.MDickie.WrestlingEmpire.apk` (base) | 114,542,469 | Unity player + `assets/bin/Data/Managed/Metadata/global-metadata.dat` (7,430,052 bytes). `Managed/` contains ONLY `Metadata/` and `Resources/` — **no DLLs**. No `lib/` dir at all. |
| `config.arm64_v8a.apk` (split) | 25,892,046 | `lib/arm64-v8a/libil2cpp.so` (**55,050,088 bytes**), `libunity.so` (21,744,112), ad/analytics native libs. No managed code. |
| `UnityDataAssetPack.apk` (split) | 229,725,538 | `assets/bin/Data/datapack.unity3d`, `resources.resource`, `costumes`, `music`, `sound`, `sprites`, `world`. **Zero `.dll` / `Managed` entries** (grep count 0). |
| `manifest.json` | 3,553 | version_name 1.8.1, version_code 88, `com.MDickie.WrestlingEmpire`, split_configs `UnityDataAssetPack` + `config.arm64_v8a`. |

Searches run across all three APKs (extracted): `find . -iname "*Assembly-CSharp*"` → nothing. `find . -iname "*il2cpp*"` in the base APK → nothing (it lives in the config split). `unzip -l` greps for `Managed|il2cpp|\.dll` in the data pack → nothing.

**Engine version (from `libunity.so` strings): Unity 6000.3.25f1** (Unity 6.3). Metadata header: magic `af 1b b1 fa`, format version `0x27` = 39. `boot.config` build-guid `324e801f413f4e45953f14981bad2dbb`.

Note the asymmetry this creates: the 1.8.0 baseline is the **Steam Mono build** (managed DLL, decompilable); the 1.8.1 file in hand is the **mobile IL2CPP build** (native code). Even a perfect native analysis would be comparing two different build pipelines, not two revisions of the same artifact.

## 2. What could still be established from this file (string/metadata presence only)

IL2CPP keeps all C# type/method/field names and all string literals in `global-metadata.dat`; the native code is in `libil2cpp.so`. Presence of a string proves the literal is compiled into the build (and therefore the code path that references it exists in some form). **It does NOT prove the numbers in that code are unchanged.** Every item below is presence evidence, not a numeric diff.

### 2.1 The obfuscation map changed between 1.8.0 and 1.8.1

All 15 of the 1.8.0 obfuscated identifiers checked return **0 hits** in both `global-metadata.dat` and `libil2cpp.so`:

`DFOGOCNBECG`, `FEACEIIIAHK`, `GOIDLMAMLJI`, `NPOCCMLMFCL`, `PLIFAHLHEJJ`, `JOMGNBHDNBB`, `MBLIOKEDHHB`, `NEGAFEHECNL`, `DDIJBPJLEBF`, `NNEMALOMALN`, `NIMHPNKOPAE`, `KGJJNOHHNOK`, `NGBACNKEJJJ`, `PDECNBJMEIL`, `HNFHLLJOFKI`.

This matches the known behaviour recorded in the 1.8.0 lane (WECCL: obfuscation changes every update, MDickie releases a new deobfuscation map per version). Consequence: **the 1.8.0 line refs have no counterpart names in 1.8.1.** Any future cross-version matching must be done by structure (method shape, string references, call graph), not by name.

### 2.2 The blend driver exists in 1.8.1 (presence only)

- `"stuck on same frame"` — 1 hit in `global-metadata.dat`, 0 in `libil2cpp.so`. This is the watchdog log string from inside the per-frame driver (`DFOGOCNBECG.cs:33141-33155` in 1.8.0: if anim 50 sits on the same frame for > 200 frames, log and reset). The string surviving means the driver method still contains that branch.
- `"CrossFade"` — 11 hits in `global-metadata.dat` (method-name references; Unity's own animation module also references it, so this count alone is not game-specific).
- `"Animator"` — 40 hits; `"Character"` — 274 hits (type name not obfuscated in either version).

What this does NOT establish: the blend duration formula (average of two clips' per-frame normalized lengths × rate × decaying 1.5→0.5 weight, framerate compensation), the phase-matching, or any of the constants. Those live in native code.

### 2.3 The finisher-state tutorial text is verbatim in 1.8.1

- `"ANY move you trigger"` — 1 hit; `"cannot be countered"` — 1 hit; `"adrenaline"` — 4 hits; `"finisher"` — 5 hits. The tutorial sentence from 1.8.0 (`NEGAFEHECNL.cs:6897`: "In that state, ANY move you trigger will be your finisher — which is especially powerful and cannot be countered") is present as string literals. The finisher-as-state design is still described the same way to the player. Whether the underlying flag (`PLIFAHLHEJJ` in 1.8.0) is set/cleared the same way is NOT established — its setter was already untraced in 1.8.0, and the identifier is gone in 1.8.1.

### 2.4 The 1.8.1 changelog feature is present (presence only)

- `"Sudden Death!"` — 1 hit (with neighbours in the string table including "Sudden death with Suicide Dive", i.e. match-type/stipulation labels). `"Most Falls Wins"` — 1 hit; `"Most Falls"` — 1 hit. The Sudden Death for tied Most Falls Wins matches feature's strings are compiled into the game code (ad SDKs live in separate `.so`/`.dex` files, not in `global-metadata.dat`, so these are game strings). Where in the code it lives, and whether it touches grapple/reversal code at all: NOT established.

### 2.5 Already-done search, re-checked

Web search 2026-12-04 for a public 1.8.1 decompile: no hits — only generic decompiler guides (ILSpy/dotPeek docs, Unity APK decompiler explainers). Matches the 1.8.0 lane's 2026-12-04 14:17 search (mods only). No public 1.8.1 decompile exists to build from.

## 3. Per-item verdicts (a)–(g)

| Item | Verdict | Evidence |
|---|---|---|
| (a) Blend driver — `FEACEIIIAHK`, CrossFade call, phase-match, duration formula (avg per-frame normalized lengths × rate × 1.5→0.5 weight, framerate compensation) | **NOT VERIFIABLE FROM THIS FILE.** Presence only: watchdog string + `CrossFade` references exist (§2.2). No number confirmed or refuted. | §2.1 (identifier gone), §2.2 |
| (b) Counter gate — `GOIDLMAMLJI`, num2 = 150 − agility, size/weight ratio, momentum ×2 / ÷2 for lifts, difficulty, grounded ÷10, weapons ×5 | **NOT VERIFIABLE FROM THIS FILE.** No presence check can reach these numbers; no identifier survives. The changelog's "improved AI / balancing" is exactly the kind of change that would live here — unconfirmed either way. | §2.1 |
| (c) Parry/counter tables — classes 10/13/5/7 → 49–52; −1..−5 direct; per-class pick lists; hold dispatch; −5 answers (311 German / 332 Release German / 315 Back Suplex) | **NOT VERIFIABLE FROM THIS FILE.** Move-id tables are data inside native code; no identifier survives. | §2.1 |
| (d) Tug-of-war / failure — momentum push +1 frame, Vertebreaker 1-in-7 rewind, rewind targets (21 / 28–35 / `NIIEGJGDAAM`), sync-block rewind 2 frames/update, 201/301 → 306/303 nip-ups | **NOT VERIFIABLE FROM THIS FILE.** | §2.1 |
| (e) Finisher state — `PLIFAHLHEJJ` setter (untraced in 1.8.0) | **NOT VERIFIABLE FROM THIS FILE.** Tutorial text verbatim (§2.3) confirms the design is still presented the same way; the setter is still untraced in both versions. | §2.3 |
| (f) Mutual-fall trigger — the 1.8.0 honest gap (both wrestlers just fall down out of a lift) | **STILL NOT FOUND.** Nothing in this file answers it. The 1.8.0 candidates stand as before: rewind-break (both down, both nip up) is the leading candidate, double-grapple (613 Clinch / 217 Test Of Strength) and Double KO are separate mechanisms. **Do not present the rewind-break as the confirmed answer.** | §2 (no method bodies available to search) |
| (g) Changelog items — Sudden Death (tied Most Falls Wins); van breaks properly; Android compatibility; ads | **PARTIAL — presence only.** Sudden Death + Most Falls Wins strings confirmed in game code (§2.4). Van / Android-compat / ads: not checked at string level (van is too generic a string to be meaningful; ads live in the ad SDK `.so` files, not in the game metadata). None of these is shown to touch grapple/reversal code. | §2.4 |

**Bottom line for the coordinator:** the 1.8.0 findings in `~/workspace/mdickie-newest-pull/REPORT.md` §2–§5 remain the best code-level evidence available. Nothing in this file contradicts them; nothing in this file confirms the numbers survived into 1.8.1. Treat the 1.8.0 numbers as the working model with an open verification, not as confirmed-unchanged.

## 4. Exact next steps (in order of cost)

1. **Il2CppDumper / Cpp2IL dump pass (cheap-ish, structure only).** Feed `libil2cpp.so` + `global-metadata.dat` (both extracted in this workdir under `il2cpp/`) to Il2CppDumper or Cpp2IL to produce `dump.cs` — the full 1.8.1 type/method/field inventory with signatures and the method→native-address map. This yields the NEW obfuscated names and lets the 1.8.0 methods be matched structurally (e.g. the class holding an `Animator` field + the "stuck on same frame" string reference = the blend-driver class). It does **NOT** yield method bodies, so it cannot answer (a)–(d) numerically. **Blockers on this VM:** no `dotnet` on PATH, no `/usr/share/dotnet`, no `~/.dotnet/dotnet` binary (only first-use sentinel files remain in `~/.dotnet`); no Il2CppDumper/Cpp2IL anywhere in the workspace. Needs a dotnet runtime install + tool download. **Caveat:** metadata format version 39 / Unity 6000.3 — check tool support for Unity 6 before running (Il2CppDumper's newer releases and Cpp2IL both claim Unity 6 support, but verify against this exact build).
2. **Native analysis of `libil2cpp.so` (the only route to the numbers from this file; large job).** With the dump's method→address map, disassemble the mapped methods (Ghidra/IDA) and read the constants out of the ARM64 code: the gate formula, the rewind probabilities, the blend weight decay. Cross-version method matching is structural (string xrefs + call graph + signature shape), since names changed. Estimate: a dedicated lane, not a quick pass.
3. **Wait for a Mono build of 1.8.1 (the only route to a line-level diff like the 1.8.0 one).** Steam is still 1.8.0 as of the last check (2026-12-04); iOS builds are IL2CPP too. If a future Steam 1.8.1 (or any Mono) build ships, the 1.8.0 method applies directly: ilspycmd → diff `DFOGOCNBECG.cs` / `MBLIOKEDHHB.cs` / `NAEEIFNFBBO.cs` by structure.

## 5. Files in this workdir

- `DIFF-REPORT.md` — this report.
- `we-181.xapk` — copy of the verified 1.8.1 XAPK (370,164,212 bytes, SHA256 `e64b834c…`).
- `xapk/` — unpacked XAPK (base APK, `config.arm64_v8a.apk`, `UnityDataAssetPack.apk`).
- `xapk/base-apk/` — extracted base APK (Unity player, `global-metadata.dat`, `ScriptingAssemblies.json`, `boot.config`).
- `il2cpp/libil2cpp.so` — 55,050,088 bytes; `il2cpp/global-metadata.dat` — 7,430,052 bytes; `il2cpp/libunity.so` — 21,744,112 bytes.
- No PR, no merge, no push made. No MDickie code copied verbatim; only short string literals quoted (a few words each) to pin presence.

## 6. Rules observed

- Search-first: re-checked GitHub/community for a public 1.8.1 decompile (§2.5) — none exists; built from the held 1.8.0 decompile + the verified APK in hand.
- Verified before claiming absence: the "no Assembly-CSharp.dll" claim rests on full listings of all three APKs + `find` across the extracted trees, not on a report.
- Stopped at the specified branch: per the brief, the IL2CPP finding ends the as-specified diff; the alternative routes are named in §4, not improvised here.
- Study/teardown only; no Steam sign-in; no logins from Mars.
