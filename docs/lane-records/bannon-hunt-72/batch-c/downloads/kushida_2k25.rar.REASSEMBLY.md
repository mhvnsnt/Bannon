# Reassembly note — `kushida_2k25.rar`

- **Original file:** `kushida_2k25.rar`
- **Original size:** 108231979 bytes
- **Original SHA-256:** `904b281674ed9a59fbc98bb0e24cd08038f3bb98c2e6286e7428b19a67a094c5`
- **Source (local, pre-landing):** `workspace/bannon-hunt-72/batch-c/downloads/kushida_2k25.rar`
- **Split:** 2 pieces of <=99,000,000 bytes, named `kushida_2k25.rar.partNNN` (zero-padded, `part000` first)

## Pieces

- `kushida_2k25.rar.part000` — 99000000 bytes — SHA-256 `bd13f2c8b9fdebd8b225d48a174377c2c85c9b6bf3df05dcf8edeb312db113fd`
- `kushida_2k25.rar.part001` — 9231979 bytes — SHA-256 `f7a68e32d69d29811ad554e442c3d85c862ff451712896460024604a74f16997`

## Reassemble

```sh
cat "kushida_2k25.rar".part* > "kushida_2k25.rar"
sha256sum "kushida_2k25.rar"  # must equal 904b281674ed9a59fbc98bb0e24cd08038f3bb98c2e6286e7428b19a67a094c5
```

Concatenating the pieces in numeric order reproduces the original byte-for-byte.

Landed by Sweep 6 L3 (big files), 2026-11-24, branch `muse/sweep6-land-big-hunt72`.
