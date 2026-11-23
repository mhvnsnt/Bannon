# smackdown2-inspired-patch-1.4.rar — reassembly

Original file split into 25 MB pieces for the repo. (25 MB because the
GitHub blob API rejects ~99 MB blobs with HTTP 422 "input too large";
25 MB blobs upload fine.)

- Original: `smackdown2-inspired-patch-1.4.rar` — 140,525,568 bytes
- SHA-256 (original): `f860d08df821b7b8693767a6936fabdc76aac3b5c4e699cdc5ba7820c308c6b2`

## Pieces

| Piece | Bytes | SHA-256 |
|---|---|---|
| `smackdown2-inspired-patch-1.4.rar.part01` | 25,000,000 | `e37e53bd93350ad6d620559c5bf25f5266de4e73710243a9b672ba4f29837d27` |
| `smackdown2-inspired-patch-1.4.rar.part02` | 25,000,000 | `0d9019534a7a61fd8f5431b84f71ead291fb2b045267545a851f4501f69022a9` |
| `smackdown2-inspired-patch-1.4.rar.part03` | 25,000,000 | `abaa2516c9e73a891e64fde1a8915c525eafa110d8ea29b9207a0405caefe804` |
| `smackdown2-inspired-patch-1.4.rar.part04` | 25,000,000 | `5f63eb65a56e834848bf1a78d2423a7bbcbdd1d238e1a06857529b6a208763ba` |
| `smackdown2-inspired-patch-1.4.rar.part05` | 25,000,000 | `b4c8dfb3b1a456cd36a4c2477c4a76d834791df62ca7eb8c87c8199637ce0092` |
| `smackdown2-inspired-patch-1.4.rar.part06` | 15,525,568 | `565018710bfc378984e8e0ddf83c22e396ac666770b2a8e7d5db9f4cb26a2564` |

## Reassemble

```sh
cat smackdown2-inspired-patch-1.4.rar.part01 smackdown2-inspired-patch-1.4.rar.part02 \
    smackdown2-inspired-patch-1.4.rar.part03 smackdown2-inspired-patch-1.4.rar.part04 \
    smackdown2-inspired-patch-1.4.rar.part05 smackdown2-inspired-patch-1.4.rar.part06 \
  > smackdown2-inspired-patch-1.4.rar
sha256sum smackdown2-inspired-patch-1.4.rar
# expect f860d08df821b7b8693767a6936fabdc76aac3b5c4e699cdc5ba7820c308c6b2
```

Source: model-upgrade-sourcing lane (verify-and-complete program), SmackDown 2
inspired patch v1.4 RAR. Split 2026-11-21 by disk-clear Lane C; concatenation
verified byte-identical to the original before the local copy was cleared.
