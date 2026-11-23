# theory_attire01_rigged_plain — full-fidelity rigged Theory (split)

`theory_attire01_rigged_plain.glb` (88,830,796 bytes) is the rigged
Austin Theory attire-01 model from the upgrade-theory-renders lane — a
plain (uncompressed) rigged variant. The repo already carries
`theory_attire01_rigged.glb` (compressed); this plain variant's bytes
were verified NOT in the repo (blobcheck, sweep-5 held-items lane) and
are the only copy of this variant.

## Reassembly

Split into 5 parts (each ≤ 25 MB) because the landing lane caps single
blobs at 25 MB:

```sh
cat theory_attire01_rigged_plain.glb.part01 \
    theory_attire01_rigged_plain.glb.part02 \
    theory_attire01_rigged_plain.glb.part03 \
    theory_attire01_rigged_plain.glb.part04 \
    theory_attire01_rigged_plain.glb.part05 \
    > theory_attire01_rigged_plain.glb
sha256sum theory_attire01_rigged_plain.glb
# expect: d28a8c753fd53278c9b3204979ec0c8b775b9d1ae52c62cb4ab595d81b831d4c
```

Part sizes: 20971520 / 20971520 / 20971520 / 20971520 / 4952216 bytes.
Reassembly was verified byte-identical before landing.

## Provenance

- Source: `~/workspace/bannon-upgrade-theory-renders/theory_attire01_rigged_plain.glb`
- Landed: sweep-5 held-items lane, 2026-11-23, PR vs `muse/web-upgrade`.
