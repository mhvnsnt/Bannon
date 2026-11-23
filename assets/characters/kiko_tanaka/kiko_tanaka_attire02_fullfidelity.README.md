# kiko_tanaka_attire02 — full-fidelity (meshopt-decompressed) original

The repo's `kiko_tanaka_attire02.glb` (26.9 MB) is the meshopt-compressed
version wired as KIKO_TANAKA's default. This file is the **decompressed
full-fidelity original** (76,809,596 bytes) produced by the tripo-wireup-2
lane (`decompress_meshopt.py`, 2026-11-22) from that same model — the only
copy on disk was in `~/workspace/bannon-tripo-wireup-2/decomp/` and was
held back by disk-cleanup round 3 pending investigation.

## Reassembly

The file is split into 4 parts (each ≤ 25 MB) because the landing lane
caps single blobs at 25 MB:

| Part | Bytes | SHA-256 |
|---|---|---|
| `kiko_tanaka_attire02_fullfidelity.glb.part01` | 20971520 | a176badee62a45f6… |
| `kiko_tanaka_attire02_fullfidelity.glb.part02` | 20971520 | 9166a71c54036ad2… |
| `kiko_tanaka_attire02_fullfidelity.glb.part03` | 20971520 | b72b23444547dc43… |
| `kiko_tanaka_attire02_fullfidelity.glb.part04` | 13895036 | abde1c454f63ab0f… |

```sh
cat kiko_tanaka_attire02_fullfidelity.glb.part01 \
    kiko_tanaka_attire02_fullfidelity.glb.part02 \
    kiko_tanaka_attire02_fullfidelity.glb.part03 \
    kiko_tanaka_attire02_fullfidelity.glb.part04 \
    > kiko_tanaka_attire02_fullfidelity.glb
sha256sum kiko_tanaka_attire02_fullfidelity.glb
# expect: 23d870d0ef0d423f1843fc46116cd76f6805261e71b25f80bc04270fa2bf8293
```

Full part SHA-256s are in the sweep-5 held-landing report
(`docs/lane-records/sweep5-held-landing/HELD-REPORT.md`).
Reassembly was verified byte-identical before landing.

## Provenance

- Source: `~/workspace/bannon-tripo-wireup-2/decomp/kiko_tanaka_attire02.glb`
- Lane: tripo-wireup-2 (REPORT.md: KIKO attire02 front PASS, T-pose,
  58-joint MIXAMO_MAP 58/58).
- Landed: sweep-5 held-items lane, 2026-11-23, PR vs `muse/web-upgrade`.
