# Reassembly note — `tiffany_2k22`

- **Original file:** `tiffany_2k22`
- **Original size:** 127303967 bytes
- **Original SHA-256:** `70dc1f4819ca424eb8cfd9eb66e497157ebd1ed15db892b0c6f6997d45a62134`
- **Source (local, pre-landing):** `workspace/bannon-hunt-72/batch-d1/downloads/tiffany_2k22`
- **Split:** 2 pieces of <=99,000,000 bytes, named `tiffany_2k22.partNNN` (zero-padded, `part000` first)

## Pieces

- `tiffany_2k22.part000` — 99000000 bytes — SHA-256 `ae2f98a00a211488721206614a4fc1d4ff1cf47a6077770a873422a4700f7d79`
- `tiffany_2k22.part001` — 28303967 bytes — SHA-256 `ef33cc34da51d61b2d3d878153cfc1c3a670efe6d90eeb1c8dd008912357f75b`

## Reassemble

```sh
cat "tiffany_2k22".part* > "tiffany_2k22"
sha256sum "tiffany_2k22"  # must equal 70dc1f4819ca424eb8cfd9eb66e497157ebd1ed15db892b0c6f6997d45a62134
```

Concatenating the pieces in numeric order reproduces the original byte-for-byte.

Landed by Sweep 6 L3 (big files), 2026-11-24, branch `muse/sweep6-land-big-hunt72`.
