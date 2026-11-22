# VCModel — key files (PWMods)

C++ library for `.mdl` / `.mcd` containers (legacy + modern WWE 2K formats).
For Bannon the landed value is the **format table**: `meshtags.h` carries
the magic numbers and MDL version constants the whole project uses to
identify model files (2K26 = MDL v2.15 / `0x2F`, 2K25 = v2.9 / `0x29`,
down to 2K20). It was used to verify the Backporter's `baseModel.mcd`
(`../backporter/`).

- **Source:** https://github.com/PWMods/VCModel (branch `Experimental`)
- **License:** see the upstream repo.

## What's in this folder

| File | What it is |
|---|---|
| `meshtags.h` (835 B) | Magic/version table: `MCD_MAGIC 0x2144434D`, `MDL_MAGIC`, `CTG_MAGIC`, `MDL_VERSION_2_15 = 0x2F` (2K26), `MDL_VERSION_2_9 = 0x29` (2K25), … |
| `main.cpp` (1,839 B) | Upstream demo/test main (loads a `.mcd` via the library). Needs the full tree to build. |
| `VCModel.sln` (3,187 B) | Visual Studio solution for the full project. |

**Verified hashes** (hunt manifest): meshtags.h
`b4bcdb5d343f8f768e9a5279c745fb5ced135c8027553d2005b2829c656c816c`,
main.cpp `d5a44f2a5b61e7d1e6c63525fc08a1afe7243c0cd94fa48041b7da66845a9001`,
VCModel.sln `43a824b1f3c5691f2df130bc22aea971bb3aff3ed7482949e75b9ff14c44b0f9`.

## What's NOT here (link-only)

The full tree is 99.92 MB — 97.6 MB of it two prebuilt libraries
(`VCModel.lib` 62.78 MB + `VCModel-d.lib` 34.82 MB) under
`LIBRARY_BUILDS_OUT/` on branch `Experimental`. Only the three key files
above were pulled (disk policy). Clone the repo for the full library:

```
git clone --branch Experimental https://github.com/PWMods/VCModel.git
```

## Verification (this project, 2026-11-22)

- All three files SHA-256 verified against the hunt manifest.
- `meshtags.h` passes `g++ -fsyntax-only` on Linux.
- `main.cpp` does **not** build standalone — it includes `<VCModel>` plus
  `dll/interfaceskinmodel.h`, `materialgen.h`, `wavefront.h`,
  `model_utils.h`, which live in the full tree. It is landed as a usage
  reference, not a buildable unit.
