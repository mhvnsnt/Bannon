# Reassembly — wwe2k19-entrance-pack.tar.gz

Split into 8 pieces of 25,000,000 bytes (last piece shorter) because the GitHub blob API rejects ~99 MB blobs.

```sh
cat wwe2k19-entrance-pack.tar.gz.part* > wwe2k19-entrance-pack.tar.gz
sha256sum -c wwe2k19-entrance-pack.tar.gz.PIECES.sha256
```

Pieces: 8 · total bytes: 175112192 · original size: 175112192
Verify: `sha256sum -c` checks every piece AND the reassembled file (last line of the .PIECES.sha256 file).
