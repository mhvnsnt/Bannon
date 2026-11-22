# CakeView v1.0.0.52224 ("CakeView 26") — PWM Mods

The standard CAK browser / baker + Material Editor (`.mtls` open/save) for
WWE 2K modding. Browses CAK archives, bakes mod CAKs, and edits materials —
the tool the Backporter lane needs for its manual finishing steps
(MaterialEditor.exe) and the model lanes need for `.mtls` work.

- **Version:** v1.0.0.52224.
- **Source:** free copy on archive.org (normally Patreon-gated via PWM):
  https://archive.org/details/cakeview-release-v-1.0.0.52224
- **Upstream:** PWM Mods (prowrestlingmods.io) / PWMods Patreon.

## What's in this folder

| File | What it is |
|---|---|
| `Cakeview-release-v1.0.0.52224.zip.part00` … `.part02` | The release zip (25,563,736 bytes), split into 3 pieces. Reassemble with `cat Cakeview-release-v1.0.0.52224.zip.part* > Cakeview-release-v1.0.0.52224.zip`, then verify against the `.sha256` sidecar. |
| `Cakeview-release-v1.0.0.52224.zip.sha256` | SHA-256 of the reassembled zip. |
| `CONTENTS.txt` | Full file listing of the zip (76 entries). |

**Verified hashes (reassembled zip):**
- SHA-256: `ea28fc438f6646e3b91c0e8636fc68cce8cadab98f5a3a57735cb65341a19f0a`
- MD5: `11336d03251fb3f7949b0f7fe2da24c5` (matches the archive.org item
  metadata exactly; size 25,563,736 bytes matches too)

Contents (76 entries, 65 MB uncompressed): `CakeView.exe`,
`MaterialEditor.exe`, Qt5 DLLs, `oo2core_9_win64.dll`,
`material_templates.json`, plus Qt plugin folders.

## Use

Windows-only (Qt5 desktop app + `oo2core_9_win64.dll`). Unzip anywhere
and run `CakeView.exe` (CAK browser/baker) or `MaterialEditor.exe`
(`.mtls` editing). No install step.

## Verification (this project, 2026-11-22)

- Downloaded from archive.org to the project VM; MD5 + size verified
  against the archive.org item metadata.
- Zip listing verified: 76 entries, `CakeView.exe` + `MaterialEditor.exe`
  + `oo2core_9_win64.dll` present.
- The app is Windows-only — **not executed** on this Linux VM; hash +
  contents verified only.

## Related (link-only, not landed)

- **CakeView v1.14.1** (255.6 MB, 488 entries incl. a 220-file `tools/`
  dir + `logs/bake-report.tsv`) — same archive.org source family:
  https://archive.org/details/cakewview-1.14.1
  (note the uploader's typo: `cakewview`). Not downloaded (disk policy);
  the v1.0.0.52224 build above is the current "CakeView 26" line.
- **CakeHook** (runtime loader, dinput8.dll plugin host) — free version
  exists per PWM mod pages; latest via PWM Patreon. Not landed (no free
  direct download confirmed).
- **Gorilla Model Formatter 1.1.2** (converts 2K25/2K24 wrestlers → 2K26;
  requires CakeView.exe) — free Patreon public post:
  https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636
  Not downloaded (Patreon attachment; needs a browser visit).
