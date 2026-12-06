# MDickie Android source APKs — reassembly note

The two source APKs for MDickie's Android wrestling games live here, split into
pieces because GitHub blocks single files over 100 MB. The pieces are byte-exact
splits of the original APKs — concatenating them in order reproduces the original
file bit-for-bit (SHA-256 verified below).

## Files

### Wrestling Revolution 3D — v1.750.64 (`wr3d/`)
- Package: `air.WR3DFree`
- Original: `Wrestling_Revolution_3D_1.750.64.apk` — 146,624,460 bytes
- SHA-256 (full APK): `77dbf50c1ca1dced98a001aef86f9f186e0d8c3c0533241b281462c9936cd7af`
- Pieces (split at 99,614,720 bytes / 95 MiB):
  - `Wrestling_Revolution_3D_1.750.64.apk.part01` — 99,614,720 bytes — SHA-256 `ee7c8a33d9ff9e9ef53c675a5bfd2905995dd5647a87b23de5db29860954961d`
  - `Wrestling_Revolution_3D_1.750.64.apk.part02` — 47,009,740 bytes — SHA-256 `3a8bf1362313d6de231134f6c6983402a9ca7b3360910a79645f0b088f4200df`

### Wrestling Revolution 2D — v2.150.64 (`wr2d/`)
- Package: `air.WRCareer`
- Original: `Wrestling_Revolution_2.150.64.apk` — 147,142,090 bytes
- SHA-256 (full APK): `3cc97595dc50948e727e633095acc5627b1eff24273259fd05e32b6c10ce992a`
- Pieces (split at 99,614,720 bytes / 95 MiB):
  - `Wrestling_Revolution_2.150.64.apk.part01` — 99,614,720 bytes — SHA-256 `be4e0a8d464b98ea75561716985b6656686bd69e323ad602c495c338599fa859`
  - `Wrestling_Revolution_2.150.64.apk.part02` — 47,527,370 bytes — SHA-256 `c2bf140c878241ec7dee38cb8469280646331981a39b6c952571b511aa00c98f`

## Reassembly

```sh
cat wr3d/Wrestling_Revolution_3D_1.750.64.apk.part01 \
    wr3d/Wrestling_Revolution_3D_1.750.64.apk.part02 \
    > Wrestling_Revolution_3D_1.750.64.apk

cat wr2d/Wrestling_Revolution_2.150.64.apk.part01 \
    wr2d/Wrestling_Revolution_2.150.64.apk.part02 \
    > Wrestling_Revolution_2.150.64.apk
```

Then verify with `sha256sum` against the full-APK hashes above.

## Notes

- Both games are Adobe AIR (SWF/ActionScript), not Unity — including WR3D.
  The SWF decompiles from these APKs are in `wr3d/decompiled/` and
  `wr2d/decompiled/` (see `SWF-REPORT.md`).
- WR3D v1.750.64 and WR2D v2.150.64, downloaded 2026-12-05, SHA-256 verified
  at download and again at split time.
- These are the source APKs for the MDickie reversal / move-blending work:
  the Flash games hard-cut between animations (no blending); blending only
  arrived with Unity Wrestling Empire.
